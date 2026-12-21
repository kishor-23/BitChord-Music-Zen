# How BitChord Fetches Music & Uses the YouTube Music API

This document explains how **BitChord Desktop Revived** communicates with YouTube Music's internal API, resolves audio streams for playback, and fetches/filters content on the **Home** and **New** screens.

---

## 1. High-Level Architecture

BitChord does **not** use the public YouTube Data API v3 (which has strict quotas and does not expose YouTube Music's personalized Home shelves or stream URLs). Instead, it uses YouTube Music's internal **Innertube (`youtubei/v1`)** protocol from `:shared`, consumed by `:desktopApp`:

```text
Desktop UI (DesktopApp.kt / DesktopNewPage.kt)
   │
   ├──► DesktopSearchClient.kt (Desktop facade)
   │        └──► YtMusicRepository.kt (:shared)
   │                 ├──► Innertube.kt        ──► https://music.youtube.com/youtubei/v1/*
   │                 ├──► InnertubeParser.kt  ──► Parses JSON into HomeShelf, ShelfItem, Song
   │                 └──► TopPicks.kt         ──► Builds personalized Top Picks & Mood stations
   │
   ├──► DesktopLanguageRecommendations.kt + DesktopHomeFeedPolicy.kt
   │        └──► Curates & filters Home / New shelves (Zen Mode & Preferred Languages)
   │
   └──► DesktopAudioEngine.kt
            └──► StreamResolver.kt (:shared)
                     ├── 1st: InnerTubeXResolver.kt (+ DesktopPoTokenWebView BotGuard)
                     └── 2nd: NewPipeExtractor (fallback)
```

---

## 2. How the YouTube Music API (`Innertube`) Is Used

All browse, search, library, and account calls go through [`Innertube.kt`](shared/src/jvmSharedMain/kotlin/com/music/bitchord/data/innertube/Innertube.kt).

### Request Identity & Context
Every `POST` request hits `https://music.youtube.com/youtubei/v1/<endpoint>` (`postMusic`) with:
- **Client:** `"clientName": "WEB_REMIX"`, client ID `"67"` (`X-YouTube-Client-Name: 67`), and the live web client version (`WEB_REMIX_VERSION`).
- **Visitor ID:** `visitorData` fetched once per session (`X-Goog-Visitor-Id` + `context.client.visitorData`) so YouTube Music returns consistent anonymous/session shelves.
- **Locale:** `hl` and `Accept-Language` derived from `Innertube.currentLanguage`, plus `gl` in `context.client`.

### Cookie & Brand-Channel Authentication
When you sign in via browser or WebView:
1. BitChord extracts your session cookies (`Cookie` header).
2. For each request, `sapisidHash()` computes a Google **`Authorization: SAPISIDHASH <timestamp>_<sha1>`** header from `SAPISID` (or `__Secure-3PAPISID` / `__Secure-1PAPISID`), the current Unix timestamp, and `https://music.youtube.com`.
3. `ensureSessionScope()` attaches your active Google account/brand channel identity via `X-Goog-AuthUser`, `X-Goog-PageId`, and `context.user.onBehalfOfUser` (`dataSyncId`) so your own library, history, and personalized mixes are returned.

### Key Endpoints Called
| Method in `Innertube.kt` | Endpoint | Purpose |
|---|---|---|
| `browse(browseId, params)` | `/youtubei/v1/browse` | Home (`FEmusic_home`), New/Explore (`FEmusic_explore`), New Releases (`FEmusic_new_releases`), History (`FEmusic_history`), Moods (`FEmusic_moods_and_genres`), artists, albums, playlists |
| `browseContinuation(token)` | `/youtubei/v1/browse` | Infinite scroll pagination on Home and large playlists |
| `search(query, params)` | `/youtubei/v1/search` | Filtered search (`SONGS`, `VIDEOS`, `ALBUMS`, `ARTISTS`, `PLAYLISTS`) |
| `searchTypeahead(query)` | `/youtubei/v1/search` (anonymous) | Live typeahead results without polluting account search history |
| `searchSuggestions(input)` | `/youtubei/v1/music/get_search_suggestions` | Autocomplete text suggestions |
| `next(videoId)` / `nextPlaylist(...)` | `/youtubei/v1/next` | Up-next queue, track radio (`RDAMVM...`), and audio-paired playlist playback |
| `rate` / `editPlaylist` / `pingStats` | `like`, `edit_playlist`, stats URLs | Like/dislike, playlist edits, and playback reporting |

Raw JSON responses are walked by [`InnertubeParser.kt`](shared/src/jvmSharedMain/kotlin/com/music/bitchord/data/innertube/InnertubeParser.kt) and converted into clean models (`HomeShelf`, `ShelfItem`, `Song`, `BrowseItem`, `ArtistPage`) in [`Models.kt`](shared/src/commonMain/kotlin/com/music/bitchord/data/model/Models.kt).

---

## 3. How Music Audio Streams Are Fetched & Played

Browse and search only return metadata (`videoId`, title, artist, artwork). When you play a song, [`StreamResolver.kt`](shared/src/jvmSharedMain/kotlin/com/music/bitchord/data/innertube/StreamResolver.kt) resolves a direct audio stream URL:

1. **InnerTubeX First (`InnerTubeXResolver.kt`):**
   - Uses InnerTubeX's client catalog and cipher solver (`YouTubeCipherService` / EJS solver) to decrypt signature-protected stream URLs.
   - When a client requires a BotGuard Proof-of-Origin token (`PoToken`), [`DesktopPoTokenWebView.kt`](desktopApp/src/main/kotlin/com/music/bitchord/desktop/DesktopPoTokenWebView.kt) runs BotGuard inside JavaFX WebKit to mint the token.
2. **NewPipeExtractor Fallback (`StreamResolver.newPipeStream`):**
   - If InnerTubeX cannot extract a working audio stream, BitChord falls back to NewPipeExtractor (skipping `/youtubei/v1/next` inside `OkHttpDownloader` so extraction stays fast).
3. **Stream Probe & Decoding:**
   - `StreamResolver.probe()` verifies the resolved URL actually returns media bytes before caching or handing it to [`DesktopAudioEngine.kt`](desktopApp/src/main/kotlin/com/music/bitchord/desktop/DesktopAudioEngine.kt).
   - Audio is decoded and resampled using bundled FFmpeg (`DesktopAudioDecoder.kt`) and played through the desktop audio sink.

---

## 4. How the **Home** Screen Fetches Content

When you open **Home**, `loadHome()` in [`DesktopApp.kt`](desktopApp/src/main/kotlin/com/music/bitchord/desktop/DesktopApp.kt) executes this pipeline:

1. **Instant Cache Preview:**
   - Reads `home-v1.json` (`DesktopHomeCache`) so cached shelves render immediately while live requests run.
2. **Parallel Network Requests (`coroutineScope`):**
   - **Core Home Feed:** `DesktopSearchClient.home()` → `Innertube.browse("FEmusic_home")` returns personalized shelves (`Listen again`, `Quick picks`, `Mixed for you`, etc.) plus a `continuation` token for scrolling (`loadMoreHome()`).
   - **Recents Shelf (signed-in):** `YtMusicRepository.homeRecentlyPlayed()` → `Innertube.browse("FEmusic_history")` fetches your latest played tracks and prepends **`Recents`** at the top (so it updates immediately after each song).
   - **Top Picks for You (`TopPicks.kt`):** Ranks your top artists from history, fetches their landing pages + Apple artist photos, and builds `Latest Release`, `Artist & Similar`, `Personal Station`, `Discovery Station`, and `Mood` cards (steered by your preferred languages when set).
   - **Preferred Language Shelves (`DesktopLanguageRecommendations.kt`):** If you selected languages in **Settings → Content Preferences**, it fetches:
     - **`<Language> Recommendations`** (clean audio tracks from curated language playlists)
     - **`Trending in India · <Language>`** (when *Trending in India (preferred languages)* is enabled)
     and inserts them right below `Recents`.
   - **Optional Supplements (`HOME_SUPPLEMENT_BROWSE_IDS`):** `FEmusic_new_releases` and `FEmusic_explore` are fetched **only** when needed (`DesktopHomeFeedPolicy.shouldFetchSupplementBrowseId` skips them in **Zen Mode** or when matching hide toggles are active).
3. **Deduplication & Live Filtering:**
   - `withoutRepeatsOf(...)` removes duplicate release shelves shared between `FEmusic_new_releases` and `FEmusic_explore`.
   - `DesktopHomeFeedPolicy.filterShelves(...)` applies **Zen Mode**, **Hide videos from Home**, **Hide generic Trending**, **Hide New Releases**, **Hide Recents**, and replaces raw `Trending` when language trending is active.

---

## 5. How the **New** Page Fetches Content

When you open the **New** tab, `loadNew()` in [`DesktopApp.kt`](desktopApp/src/main/kotlin/com/music/bitchord/desktop/DesktopApp.kt) feeds [`DesktopNewPage.kt`](desktopApp/src/main/kotlin/com/music/bitchord/desktop/DesktopNewPage.kt):

1. **Default Mode (`Preferred music languages = Auto`):**
   - Calls `DesktopSearchClient.homeSupplement("FEmusic_explore")` → `Innertube.browse("FEmusic_explore")`.
   - Strips podcasts/episodes and renders YouTube Music's regional `New albums & singles`, `Trending`, and `New music videos`.
2. **Preferred Languages Mode (e.g., `Hindi`, `Tamil`, etc.):**
   - Runs `DesktopLanguageRecommendations.loadNewPageShelves(...)` in parallel with `FEmusic_explore`:
     - **`New <Language> Albums & Singles`** (`SearchFilter.ALBUMS` queries filtered against promo/announcement spam)
     - **`Trending in India · <Language>`** (curated playlist/track hits filtered against `#Video` / promo clutter)
     - **`<Language> Recommendations`**
   - `DesktopHomeFeedPolicy.filterNewPageShelves(...)` replaces YouTube's unfiltered `New albums & singles` and raw `Trending` with those curated language shelves, and honors **Zen Mode** / **Hide videos** / **Hide Trending** / **Hide New Releases**.
3. **Automatic Reload on Preference Changes:**
   - Navigating to **New** automatically detects changes to **Preferred music languages** or **Trending in India (preferred languages)** and refreshes the page.
