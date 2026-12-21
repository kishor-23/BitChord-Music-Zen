# BitChord Music Zen

**A calm, distraction-free desktop music experience powered by YouTube Music.**

**BitChord Music Zen** is a personalized fork/continuation of [BitChord Desktop Revived](https://github.com/Bntagaaa/BitChord-Desktop-Revived) (originally created by [@kushagrasinghx](https://github.com/kushagrasinghx)), focused on a quiet, curated Home & New feed and clean Windows desktop behavior.

![Platforms](https://img.shields.io/badge/platforms-Windows%20%7C%20Linux-6677AA?style=flat-square)
[![GPL-3.0](https://img.shields.io/badge/license-GPL--3.0-555555?style=flat-square)](LICENSE)

---

## ✨ What's New in BitChord Music Zen

- **Zen Mode (Home screen)** — One-click calm Home view in **Settings → Content Preferences** that strips Music Videos, raw Trending clutter, generic New Releases, and Find Your Mood while keeping your personal **Top Picks for You**, **Recents**, mixes, and preferred language shelves.
- **Preferred Music Languages & India Trending** — Pick your preferred music languages (`Hindi`, `Tamil`, `Telugu`, `Malayalam`, `Kannada`, `Punjabi`, `Bengali`, `Marathi`, `English`, or `Auto`) in **Settings → Content Preferences** to power curated **`<Language> Recommendations`**, **`New <Language> Albums & Singles`**, **`Trending in India · <Language>`**, and mood stations across both **Home** and **New**.
- **Clean Windows Desktop Behavior** — Fixed duplicate Minimize/Maximize/Close buttons when native caption DLLs are omitted, added clean process termination on Close (`X`), and styled the Picture-in-Picture window with a black Windows title bar.
- **Standalone Windows Launcher & Installer** — Run directly via `BitChord.exe`, `BitChord.bat`, or install with `BitChord-1.8.29.exe` without opening a terminal or Gradle.

---

## 🎵 Core Features

- **Refined Interface** — Frosted glass surfaces, adaptive artwork blur, dynamic theme colors, smooth animations, and light/dark modes.
- **Immersive Playback** — Picture-in-Picture mini player, fullscreen Now Playing, synchronized/translated lyrics, Spotify Canvas, and Apple Music-inspired artist visuals.
- **All Your Music** — YouTube Music streaming, Spotify library integration, local music folder scanning, and offline downloads.
- **Audio & Integrations** — Equalizer, crossfade, playback speed, Discord Rich Presence, Last.fm / ListenBrainz scrobbling, and keyboard shortcuts (`Ctrl+K` Quick Search, `Ctrl+/` Shortcut Guide).

---

## 🚀 Quick Start (Windows)

See **[WINDOWS_SETUP_GUIDE.md](WINDOWS_SETUP_GUIDE.md)** for beginner-friendly step-by-step instructions.

### Run as a Normal Program
1. **Installer:** Run `desktopApp\build\compose\binaries\main\exe\BitChord-1.8.29.exe` (after building `:desktopApp:packageExe`).
2. **Standalone `.exe`:** Run `desktopApp\build\compose\binaries\main\app\BitChord\BitChord.exe` (after building `:desktopApp:createDistributable`), or double-click **`BitChord.bat`**.

### Build from Source (JDK 21)

```powershell
$env:JAVA_HOME = "C:\path\to\jdk-21"   # Replace with your local JDK 21 installation folder
$env:Path = "$env:JAVA_HOME\bin;" + $env:Path

# Build standalone BitChord.exe folder
.\gradlew.bat :desktopApp:createDistributable

# Build Windows installer (setup .exe)
.\gradlew.bat :desktopApp:packageExe

# Or run directly during development
.\gradlew.bat :desktopApp:run
```

On Linux:
```bash
./gradlew :desktopApp:run
```

---

## 📚 Documentation

- **[WINDOWS_SETUP_GUIDE.md](WINDOWS_SETUP_GUIDE.md)** — Beginner-friendly Windows setup, Desktop shortcut, and rebuild guide.
- **[ZEN_MODE_AND_LANGUAGE_FEED.md](ZEN_MODE_AND_LANGUAGE_FEED.md)** — How Zen Mode, Content Preferences, and Language-Based Recommendations work.
- **[YOUTUBE_MUSIC_ARCHITECTURE.md](YOUTUBE_MUSIC_ARCHITECTURE.md)** — How BitChord uses the YouTube Music Innertube API, resolves audio streams, and populates Home & New.
- **[DESKTOP.md](DESKTOP.md)** — Desktop target requirements and packaging reference.

---

## 📜 Credits & License

- **[BitChord](https://github.com/kushagrasinghx/BitChord)** — Original open-source project by [@kushagrasinghx](https://github.com/kushagrasinghx) and contributors.
- **[BitChord-Desktop-Revived](https://github.com/Bntagaaa/BitChord-Desktop-Revived)** — Community-maintained desktop fork by [@Bntagaaa](https://github.com/Bntagaaa) and contributors.
- **[BitChord-PC-Continued](https://github.com/jackychan4891/BitChord-PC-Continued)** — Maintained by [@jackychan4891](https://github.com/jackychan4891) and contributors.

Distributed under the **[GNU General Public License v3.0](LICENSE)**.

### Disclaimer
BitChord Music Zen is an **unofficial, independent project** and is not affiliated with or endorsed by **YouTube, Google, Spotify, Apple**, or their respective subsidiaries. All trademarks belong to their respective owners.
