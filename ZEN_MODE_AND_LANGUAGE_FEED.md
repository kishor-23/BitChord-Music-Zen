# Zen Mode, Content Preferences & Language-Based Recommendations

This document describes the **Zen Mode**, **Home/New Content Preferences**, and **Preferred Music Language** curation implemented for BitChord Desktop.

---

## 1. Why It Was Added

1. **Noisy Home & New feeds:**
   BitChord's `loadHome()` previously merged `FEmusic_new_releases` and `FEmusic_explore` unconditionally onto Home (`HOME_SUPPLEMENT_BROWSE_IDS`), adding unfiltered `Music videos` (including clickbait thumbnails), generic `Albums & singles`, and raw `Trending` charts.
2. **Unwanted regional/Bhojpuri & random Hindi spam:**
   `Innertube.kt` sends `gl = "US"` in the `WEB_REMIX` context while Indian IP geolocation drives `FEmusic_explore`'s raw `Trending` chart—mixing viral Bhojpuri uploads, `#Video` promos, and teasers into Home and New regardless of the listener's preferred languages (such as Tamil or Hindi hits). Meanwhile, `TopPicks.regionHints()` hardcoded generic `"IN"` hints (`bollywood`, `hindi`, `punjabi`, `desi`) without a user language choice.

---

## 2. How Zen Mode & Content Preferences Work

All toggles and language selections live under **Settings → Content Preferences** ([`DesktopContentPreferences.kt`](desktopApp/src/main/kotlin/com/music/bitchord/desktop/DesktopContentPreferences.kt)) and persist via `DesktopPersistence`:

| Setting | Preference Key | Default | What It Does |
|---|---|---|---|
| **Zen Mode (Home screen)** | `content_zen_mode` | `false` | Keeps Home calm & minimal: hides `Music videos` (and video items in mixed shelves), raw `Trending` / `Charts`, `Albums & singles` / `New albums & singles`, `Moods & genres`, and `Find Your Mood`. Keeps **Top Picks for You**, **Recents**, personal mixes, and your preferred language shelves. |
| **Preferred music languages** | `content_preferred_languages` | `""` (Auto) | Multi-select chips (`Auto (All)`, `Hindi`, `Tamil`, `Telugu`, `Malayalam`, `Kannada`, `Punjabi`, `Bengali`, `Marathi`, `English`). |
| **Trending in India (preferred languages)** | `content_india_language_trending` | `true` | Shown when 1+ languages are selected; replaces YouTube's unfiltered raw `Trending` on **Home** & **New** with curated **`Trending in India · <Language>`** hits. |
| **Hide videos from Home** | `content_hide_home_videos` | `false` | Strips video shelves and video items on Home & New (overridden ON while Zen Mode is enabled). |
| **Hide generic Trending from Home** | `content_hide_home_trending` | `false` | Hides YouTube's raw `Trending` / `Charts` list on Home & New (overridden ON while Zen Mode is enabled). |
| **Hide New Releases from Home** | `content_hide_home_new_releases` | `false` | Hides generic `Albums & singles` / `New albums & singles` / `Moods & genres` on Home & New (overridden ON while Zen Mode is enabled). |
| **Hide Recents / Top Picks / Find Your Mood** | `content_hide_recents`, `content_hide_top_picks`, `content_hide_home_moods` | `false` | Individual visibility toggles for those Home sections. |

---

## 3. How Language Recommendations & India Trending Are Built

Implemented in [`DesktopLanguageRecommendations.kt`](desktopApp/src/main/kotlin/com/music/bitchord/desktop/DesktopLanguageRecommendations.kt):

### Home Screen Shelves (`loadShelves`)
When one or more `DesktopMusicLanguage` entries are selected:
1. **`<Language> Recommendations`** (`ShelfLayout.LIST`):
   - Queries YouTube Music playlists (`SearchFilter.PLAYLISTS`) for each selected language's `recommendationQueries` (e.g., `"Latest Hindi Hit Songs"`, `"Best Kollywood Tamil Hits"`) and resolves studio audio tracks via `YtMusicRepository.playlistAsAudio` (with `browseSongs` and `SearchFilter.SONGS` fallbacks).
2. **`Trending in India · <Language>`** (`ShelfLayout.LIST`, when `Trending in India` is enabled):
   - Fetches curated India Trending tracks for each selected language (`indiaTrendingQueries`, e.g., `"Top Hindi Songs India Trending"`).
3. **Placement:**
   - `DesktopHomeFeedPolicy.insertLanguageShelves(...)` places these shelves right below **`Recents` / `Recently played`** (or at the top if Recents is hidden/absent).

### New Page Shelves (`loadNewPageShelves`)
When visiting the **New** tab (`loadNew()` in [`DesktopApp.kt`](desktopApp/src/main/kotlin/com/music/bitchord/desktop/DesktopApp.kt)):
1. **`New <Language> Albums & Singles`** (`ShelfLayout.CARDS`):
   - Queries `SearchFilter.ALBUMS` using each language's `albumQueries` so `New` displays language-matched albums & singles instead of unrelated global releases.
2. **`Trending in India · <Language>`** (`ShelfLayout.LIST`, rendered by `NewTrendingShelf`) and **`<Language> Recommendations`**.
3. `DesktopHomeFeedPolicy.filterNewPageShelves(...)` suppresses YouTube's generic `New albums & singles` and raw `Trending` whenever curated language shelves are active.

### Multi-Language Balancing & Noise Filtering
- **Interleaving & Deduplication:** `interleaveDistinctSongs` and `interleaveDistinctBrowseItems` round-robin across selected languages and deduplicate by ID and normalized title/artist so no single language dominates.
- **Spam/Promo Filtering:** `DesktopHomeFeedPolicy.isNoisyTitle(...)` drops entries containing `"title announcement"`, `"teaser"`, `"trailer"`, `"(promo)"`, `"reaction video"`, `"#video"`, `"#short"`, or `"shorts"`.
- **Caching & Refresh:** Results are cached in memory for 20 minutes and cleared on manual Retry/Refresh (`clearCache()`). Changing language preferences automatically reloads **Home** (when returning from Settings) and **New** (`lastLoadedNewLanguageKey`).
- **Mood Station Steering (`TopPicks.kt`):** `TopPicks.build` and `TopPicks.moodStation` receive `DesktopContentPreferences.moodHints()`, and `TopPicks.moodPick` uses those explicit language hints exclusively instead of mixing in unrelated `regionHints()`.

---

## 4. Files & Tests

- [`desktopApp/src/main/kotlin/com/music/bitchord/desktop/DesktopContentPreferences.kt`](desktopApp/src/main/kotlin/com/music/bitchord/desktop/DesktopContentPreferences.kt) — Preferences state, `DesktopMusicLanguage`, and Settings UI rows.
- [`desktopApp/src/main/kotlin/com/music/bitchord/desktop/DesktopHomeFeedPolicy.kt`](desktopApp/src/main/kotlin/com/music/bitchord/desktop/DesktopHomeFeedPolicy.kt) — `HomeFeedFilterConfig`, Zen Mode / Home / New filtering, noisy-title filtering, and shelf ordering.
- [`desktopApp/src/main/kotlin/com/music/bitchord/desktop/DesktopLanguageRecommendations.kt`](desktopApp/src/main/kotlin/com/music/bitchord/desktop/DesktopLanguageRecommendations.kt) — Curated playlist/song/album fetcher, interleaving, and 20-minute cache.
- [`desktopApp/src/main/kotlin/com/music/bitchord/desktop/DesktopApp.kt`](desktopApp/src/main/kotlin/com/music/bitchord/desktop/DesktopApp.kt) — Wires Zen Mode, feed policy, and language shelves into `loadHome()`, `loadNew()`, `HomeScreen`, `DesktopNewPage`, and `TopPicks`.
- [`shared/src/jvmSharedMain/kotlin/com/music/bitchord/data/TopPicks.kt`](shared/src/jvmSharedMain/kotlin/com/music/bitchord/data/TopPicks.kt) — Exclusive use of `local.genres` when provided.
- [`desktopApp/src/test/kotlin/com/music/bitchord/desktop/DesktopHomeFeedPolicyTest.kt`](desktopApp/src/test/kotlin/com/music/bitchord/desktop/DesktopHomeFeedPolicyTest.kt) — Unit tests covering Zen Mode filtering, raw Trending replacement, New page filtering, shelf placement, noisy-title filtering, and language CSV/interleaving.
