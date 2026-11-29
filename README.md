# ivluca patches

[![License: GPL v3](https://img.shields.io/badge/License-GPLv3-blue.svg)](https://www.gnu.org/licenses/gpl-3.0)
[![Built for Morphe](https://img.shields.io/badge/Built%20for-Morphe-1E5AA8?style=flat-square)](https://morphe.software)

Morphe patches for **Google Maps** focusing on de-Googling, privacy enhancements, UI cleanups, and microG-RE support.

The patched app installs as **Maps** (`org.google.android.apps.gmaps`) alongside the stock app.

---

## Installation

1. Install **[Morphe Manager](https://morphe.software)**.
2. [Add this repository to Morphe Manager](https://morphe.software/add-source?github=ivluca/maps-morphe-patches) (or add `ivluca/maps-morphe-patches` manually under Sources).
3. Select **Google Maps**, choose desired patches, and patch the APK.

> **Supported version:** Google Maps `26.44.06.1006895251` (APKM, minSdk 29).

---

## Patches

| Patch | Description |
|---|---|
| **Account sheet cleanup** | Keeps account sheet open after visiting Settings; removes unnecessary clutter |
| **Add microG-RE support** | Enables Google account login via microG-RE / GmsCore |
| **Better offline maps** | Removes area size limit and outlines downloaded regions on the map |
| **Block review prompts** | Blocks place review reminders, 'Rate and review' notifications, and post-visit review nudges |
| **Bypass Play Services checks** | Allows Maps to run re-signed without Google Play Services |
| **Change app name** | Sets custom launcher & in-app name (Maps) |
| **Change package name** | Uses custom package name to install alongside stock Google Maps |
| **Customization screen** | Adds an in-app menu in Settings to toggle patches on/off |
| **Hide ads and clutter** | Hides promoted pins, sponsored results, Gemini AI summaries, and clutter tabs |
| **Hide voice and lens buttons** | Hides Voice Search (Microphone) and Google Lens buttons on the search bar |
| **Legacy icon** | Restores the classic multicolor map pin icon |
| **Map region** | Allows picking a custom country region for map labels and borders |
| **Remove permissions** | Removes background location, tracking, and non-essential permissions |
| **Remove sign-in prompts** | Suppresses intrusive sign-in popups and prompts |
| **Remove telemetry** | Blocks Firebase Analytics, crash logging, and Google tracking pings |
| **Review counts in navigation search** | Displays review count alongside ratings during navigation search |
| **Support deep links** | Removes autoVerify to allow opening map links (maps.google.com, goo.gl) by default, and adds comgooglemaps scheme support |
| **Trim account menu** | Removes Timeline, Location sharing, and data items from account menu |
| **Trim navigation tabs** | Hides Contribute and Merchant tabs from the bottom navigation bar |
| **Trim saved tab** | Removes recent clutter and shortcuts, keeping only your lists |
| **Trim search chips** | Removes unwanted category chips (Restaurants, Hotels, Attractions, Bars, EV Charging, Museums), keeping Coffee, Gas, Groceries, Parks, Pharmacies, and ATMs |
| **Zoom controls in navigation** | Adds +, −, and reset zoom buttons during turn-by-turn navigation |

---

## Building

```bash
./gradlew :patches:buildAndroid
```

The compiled patch bundle (`.mpp`) will be output to `patches/build/libs/`. Building requires a GitHub token with package read permissions (`GITHUB_TOKEN` or `gpr.user`/`gpr.key`).
