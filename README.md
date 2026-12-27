<div align="center">

<img src="docs/app-icon-v2.2.png" alt="Prudhvi Ludo v2.2 App Icon" width="128" />

# 👑 Prudhvi Ludo

**A vibrant, 100% offline Android Ludo & board-game hub built in Kotlin & Jetpack Compose — featuring Computer (vs. AI), 2–6P Pass N Play, Snakes & Ladders, 8-slot offline Tournaments, customization (themes, dice, tokens, pets), Spin Wheel, Daily Quests, Season Pass, 15 languages, top-right window controls, and R8-optimized signed releases.**

[![Latest Release](https://img.shields.io/github/v/release/rockstar-prudhviraj/PrudhviLudo?style=for-the-badge&color=FFD54F&labelColor=0A2463&logo=android)](https://github.com/rockstar-prudhviraj/PrudhviLudo/releases/latest)
[![Platform](https://img.shields.io/badge/Android-7.0%2B%20(API%2024%2B)-00E676?style=for-the-badge&labelColor=0A2463&logo=android)](https://github.com/rockstar-prudhviraj/PrudhviLudo/releases/download/v2.2/PrudhviLudo-v2.2.apk)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.2-AA00FF?style=for-the-badge&labelColor=0A2463&logo=kotlin)](https://kotlinlang.org/)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-2979FF?style=for-the-badge&labelColor=0A2463&logo=jetpackcompose)](https://developer.android.com/compose)
[![Stars](https://img.shields.io/github/stars/rockstar-prudhviraj/PrudhviLudo?style=for-the-badge&color=FF4081&labelColor=0A2463)](https://github.com/rockstar-prudhviraj/PrudhviLudo/stargazers)

<br/>

<a href="https://github.com/rockstar-prudhviraj/PrudhviLudo/releases/download/v2.2/PrudhviLudo-v2.2.apk">
  <img src="https://img.shields.io/badge/⬇%20DOWNLOAD%20SIGNED%20APK-v2.2%20(1.7%20MB)-FF1744?style=for-the-badge" alt="Download Signed APK v2.2"/>
</a>

<br/><br/>

<img src="docs/home-hub-v2.2.png" alt="Prudhvi Ludo v2.2 Home Hub" width="320" />

<br/><br/>

<img src="docs/snakes-v2.1.png" alt="Snakes & Ladders — Classic 100, Jungle Rapids & Royal Palace" width="760" />

</div>

---

## ✨ Features

- **👑 Royal `v2.2` Redesign & New Adaptive Icon** — Crisp layered launcher emblem (adaptive vectors + monochrome Android 13+ themed icon + regenerated `mdpi`–`xxxhdpi` WebP icons) and refreshed Home Hub with glowing crown medallion, high-contrast mode badge pills (`AI`, `2–6P`, `1–100`, `8-SLOT`), upgraded economy pills, and floating bottom navigation dock
- **🪟 Top-Right Window Controls & Multi-Window Resize** — Compact royal utility bar (`—` Minimize, `□` / `◱` Immersive Fullscreen toggle, `✕` Close) pinned across **every screen** (including active Ludo & Snakes matches), plus explicit `android:resizeableActivity="true"` for split-screen / freeform / desktop window resizing
- **🤖 Computer (vs. AI)** — Offline solo mode (2–4P) with **Classic** and **Rush** pacing, token color picker, and theme selector
- **👥 Pass N Play (2 to 6 Players)** — Local multiplayer with **Classic / Team Up / Quick** options, custom player names, and per-seat Human/Bot toggles
- **🐍 Snakes & Ladders** — Unique numbered 10×10 board (`1–100` serpentine order) with jump badges (`↑` / `↓`), milestone frames (`25/50/75`), crown `100` tile, tapered S-curve snakes, layered ladders, 3 signature themes (**Classic 100**, **Jungle Rapids**, **Royal Palace**), smart token grouping, 2–4P, AI or local play, and Start/Stop controls
- **🏆 Offline 8-Slot Tournaments** — Quarterfinal → Semifinal → Grand Final knockout bracket against bots (play live or simulate)
- **🎒 Inventory & Collection** — 7 Board Themes (Classic, Nature, Egypt, Disco, Candy, Pinball, Taj Mahal), 6 Dice Skins, 5 Token Designs, and 6 Companion Pets
- **🛍 Store & Events (Offline)** — Coins & Diamonds economy, daily free chest, Featured Bundles, Daily Lucky Spin Wheel, Daily Quests, and Monthly Season Pass
- **≡ In-Match Menu & Save/Resume** — Sound, Music, Vibration/haptics toggles, Save Game & Resume from Home, Restart, Exit confirmation, and Quick Rules (`i`)
- **🌐 Global Settings & 15 Languages** — Localized hub labels across English, Hindi, Telugu, Tamil, Bengali, Marathi, Gujarati, Kannada, Malayalam, Arabic, French, German, Spanish, Italian, and Indonesian
- **🎵 Hardened Zero-Asset Audio** — Bounded SFX executor (`AudioTrack` state & min-buffer guarded) + seamless looping background music with safe sample-rate re-synthesis (`22050 ↔ 44100 Hz`) that auto-pauses when backgrounded
- **⚡ 100% Offline & Zero Permissions** — No ads, no accounts, no chat, no internet required — works on **Android 7.0+ (API 24+)**

---

## 📜 Custom House Rules

| Rule | How It Works |
| :--- | :--- |
| **Players & Tokens** | 2–6 players, **5 tokens** per player on a 52-square clockwise loop + 5-square home path |
| **Unlocking** | Roll a **5** or **6** to move a token out of the yard |
| **Bonus Rolls** | Rolling a **6** grants **+2 extra rolls**; capturing an opponent grants **+2 extra rolls**; reaching Home grants **0 extra rolls** |
| **Four 6s Rule** | Rolling **four 6s in a row** cancels the turn and passes to the next player |
| **Safe Squares & Captures** | **10 safe squares** (colored starts + stars) protect tokens; landing on an opponent elsewhere sends them back to the yard |
| **Exact Finish** | Must roll the exact number to enter center Home (progress `56`); first to finish all 5 tokens wins |

---

## 📲 Download & Install (Signed Release)

1. Download **[PrudhviLudo-v2.2.apk](https://github.com/rockstar-prudhviraj/PrudhviLudo/releases/download/v2.2/PrudhviLudo-v2.2.apk)** (`1.37 MB` R8-optimized signed release APK) from the [Releases page](https://github.com/rockstar-prudhviraj/PrudhviLudo/releases/tag/v2.2).
2. **Upgrading from `v2.1` or earlier?** Because `v2.2` is the first release signed with a dedicated **25-year RSA-2048 release keystore** (instead of the Android debug key), **uninstall the older version once** before installing `v2.2`. All future releases (`v2.3+`) will upgrade in-place cleanly!
3. Open the APK on your Android device (Android 7.0 / API 24 or higher), allow **"Install unknown apps"** if prompted, and tap **Install**.

*(Package ID: `com.prudhviraj.prudhviludo` • Version `2.2` / `versionCode 7` • APK Signature Scheme v2 verified)*
- **APK SHA-256:** `9C48F93C756362FB2AA5C22303F37653582846033BDF2F69B0689F17F6BD2AAD`
- **Signing Cert SHA-256:** `5934d42e04d1300ce8667d0a0370b258cfcfbc975a81af57fa3816dca4753956`

---

## ✅ What's New in v2.2 (Stable Release)

- **New Royal App Icon** (closes [#3](https://github.com/rockstar-prudhviraj/PrudhviLudo/issues/3)): Layered vector adaptive icon, Android 13+ monochrome themed icon, and crisp regenerated `mdpi`–`xxxhdpi` WebP launcher icons.
- **Refreshed Home Hub UI** (closes [#3](https://github.com/rockstar-prudhviraj/PrudhviLudo/issues/3)): Upgraded hero banner, glowing crown emblem medallion, high-contrast corner mode badges (`AI`, `2–6P`, `1–100`, `8-SLOT`), accent-rimmed economy pills, and elevated floating bottom nav dock — visually linted for contrast, touch targets, and font-scale safety.
- **Top-Right Window Controls & Multi-Window Resize** (closes [#4](https://github.com/rockstar-prudhviraj/PrudhviLudo/issues/4)): Persistent **Minimize (`—`)**, **Fullscreen (`□` / `◱`)**, and **Close (`✕`)** controls shown on **every screen including live Ludo matches** (without duplicate top/bottom insets), plus explicit `android:resizeableActivity="true"` for split-screen and freeform resizing.
- **Stability & Long-Term Hardening:**
  - **Permanent Fix for Release Startup Crash ("keeps stopping"):** Replaced experimental AGP 9.5 `packageScope` R8 mode with full R8 optimization + `app/src/main/keepRules/custom-rules.keep` (`-dontrepackage` + enum & entry-point keep rules), fixing `IllegalAccessError` inside `androidx.startup.InitializationProvider` and **verified live on Android emulator** (`1.37 MB`, down from `1.71 MB`).
  - Fixed `LudoMusicPlayer` sample-rate tracking so Bluetooth/headset route changes switching `44100 Hz → 22050 Hz` cleanly re-synthesize the loop at correct pitch and speed.
  - Tightened `AppPersistence.decodeSavedMatch()` to require exact expected token counts and unique `(color, id)` pairs so corrupted saves never produce invalid board states.

---

## 🛠 Tech Stack & Architecture

- **Language:** Kotlin 2.2
- **UI:** Jetpack Compose + Material 3 + custom `Canvas` board, 3D dice, particles & rainbow shaders
- **State:** `ViewModel` + `StateFlow` + Coroutines
- **Audio:** Pure PCM synthesis with Android `AudioTrack` (`LudoSoundManager` & `LudoMusicPlayer`)
- **Build:** Gradle (Kotlin DSL), `minSdk 24`, `compileSdk 37`, R8-optimized release signing (`keystore.properties`, git-ignored)

---

## 🚀 Build from Source

```bash
git clone https://github.com/rockstar-prudhviraj/PrudhviLudo.git
cd PrudhviLudo
./gradlew :app:assembleDebug
```

For a signed release APK or Google Play bundle (`.aab`), copy `keystore.properties.example` to `keystore.properties` (git-ignored), fill in your private keystore details, and run:

```bash
./gradlew :app:assembleRelease
./gradlew :app:bundleRelease
```

---

## 💻 Looking for Windows?

Check out the companion desktop repository: **[rockstar-prudhviraj/PrudhviLudo-Windows](https://github.com/rockstar-prudhviraj/PrudhviLudo-Windows)** (`v2.2` portable `.exe` with matching new icon, refreshed UI, and custom top-right window controls).

---

## 🔒 Privacy Policy

**Prudhvi Ludo** is 100% offline with zero permissions and no data collection. Read the full [Privacy Policy](PRIVACY_POLICY.md).

---

## ⭐ Support & Feedback

Enjoyed **Prudhvi Ludo**? Drop a **⭐ Star** on the repo or open an **[Issue](https://github.com/rockstar-prudhviraj/PrudhviLudo/issues)** with ideas for future updates!

Made by [@rockstar-prudhviraj](https://github.com/rockstar-prudhviraj)
