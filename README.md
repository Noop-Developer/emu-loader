# EmuLoader

> An Android emulator installer built specifically for the **AYN Thor** — browse a curated emulator list with recommended picks, download APKs from a repository, stage and install them on-device, and customize UI scaling, light/dark mode, and color themes.

[![Platform](https://img.shields.io/badge/Platform-Android-3DDC84?logo=android&logoColor=white)](#)
[![Target Device](https://img.shields.io/badge/Device-AYN%20Thor-blueviolet)](#)
[![Built With AI](https://img.shields.io/badge/Built%20With-AI-orange)](#)
[![License](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)

> [!IMPORTANT]
> # ⚠️ MADE 100% WITH AI
> **This entire app was built using AI. I have zero Kotlin experience.**
> 
> If you have a problem with AI-generated code, **you can just go away.** Nobody is forcing you to use or look at this repo.

---

## Features

- **Curated Emulator List:** View available emulators at a glance with **Recommended** tags highlighting preferred options alongside non-recommended/alternative entries.
- **Download & Install via App Staging:** Pick an emulator, pull the APK directly from a repository, and hand off to Android's package installer/app staging flow.
- **Scalable UI:** Tune interface scaling for comfortable reading and navigation on the AYN Thor.
- **Light Mode, Dark Mode & Color Themes:** Switch between **Light** and **Dark** modes and apply customizable color themes.

---

## How It Works

1. **Select an Emulator:** Open the emulator list and choose a **Recommended** or standard entry.
2. **Download APK:** EmuLoader fetches the APK package from the configured repository.
3. **Stage & Install:** The downloaded APK is prepared and launched through Android's app staging/installation prompt so you can complete setup.

---

## Appearance & Customization

| Setting | Options | Purpose |
| :--- | :--- | :--- |
| **UI Scale** | Adjustable scale factor | Adapts layout density and text size to your preference |
| **Theme Mode** | Light / Dark | Matches room lighting and display preference |
| **Color Themes** | Multiple color palettes | Customizes accent and surface styling across the app |

---

## Android Permissions & Notes

- **Internet Access:** Needed to retrieve emulator metadata and download APK files from the repository.
- **Install Unknown Apps:** Required by Android so staged APK packages can be installed from EmuLoader.
- **Local Storage:** Used for temporary APK downloads and staging files.

---

## Project Layout

```text
app/
├── src/main/
│   ├── java/              # Catalog data, APK downloader, app staging/installer, theme & scale state
│   ├── res/               # Layouts, drawables, color themes, scaling dimensions
│   └── AndroidManifest.xml
└── build.gradle.kts
