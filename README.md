<h1><img width="100" src="docs/icons/avatar.png" alt="ivluca patches" align="absmiddle"> ivluca patches</h1>

[![License: GPL v3](https://img.shields.io/badge/License-GPLv3-blue.svg)](https://www.gnu.org/licenses/gpl-3.0)
[![Built for Morphe](https://img.shields.io/badge/Built%20for-Morphe-1E5AA8?style=flat-square)](https://morphe.software)

Morphe patches for **Google Maps** only: de-Googling, privacy and UI tweaks, with microG-RE support. The patched app installs as **GMaps** (`org.google.android.apps.gmaps`) beside stock Maps.

This is a fork of [bearinmindcat/morphe-patches](https://github.com/bearinmindcat/morphe-patches), trimmed down to Google Maps. See [FORK-LOG.md](FORK-LOG.md) for what changed.

Install Morphe Manager if you have not yet: https://morphe.software

[Click here to add ivluca patches to Morphe Manager](https://morphe.software/add-source?github=ivluca/maps-morphe-patches)

Select Google Maps inside Morphe Manager, follow all instructions shown.

## Patches

**Supported version:** Google Maps 26.44.06.1006895251 (APKM, minSdk 29). Patches are pinned to this exact build because Maps is R8-obfuscated.

| Patch | Description |
|----------|----------------|
| Account sheet cleanup | Removes the "More from this app" label from the account sheet, and keeps the sheet open when you come back from Settings or Customization or tap "Your profile", instead of dropping back to the map. |
| Add microG-RE support | Builds microG Maps, a separate app that signs in to your Google account through microG-RE (MicroG-RE or ReVanced GmsCore). Not for root installs. |
| Better offline maps | Reworks the offline area picker: zooming out really selects more instead of being shrunk to Google's size cap, the box can be resized by dragging its edges and corners, a large area is split into several downloads whose true total size is shown, and areas already downloaded are drawn on the map. Can be turned off on the Customization screen. |
| Bypass Play Services checks | Makes Maps' bundled Play services signature and availability checks always pass, so it runs re-signed and with Play services disabled or absent, and lets it load tiles, search and routing by sending Google's own package and certificate in the identity headers the Maps backend checks. Where Play services or Android Auto rejects the re-signed app, Maps degrades instead of crashing. Also skips Google's "isn't Play Protect certified" page, and with no Play services at all uses Android's own Cronet so the map still loads. |
| Change app name | Sets the launcher and in-app app name. |
| Change package name | Installs alongside stock Google Maps under its own package name. On by default, because stock Maps comes built into most phones and cannot be replaced by a patched copy. |
| Customization screen | Adds a Customization row under Settings on the account sheet and at the top of Settings, with switches for the patches here that can be turned back off inside the app. |
| Hide ads and clutter | Hides promoted map pins (on the map, in search results and along a route) and "Sponsored" search results, Gemini's AI summaries ("Know before you go" and the review summary), the row of businesses under an address on its place sheet, the home tab's Explore feed, the Explore / Contribute / You tabs and the share sheet Maps opens on a screenshot. Each can be switched back on on the Customization screen. |
| Legacy icon | Uses the flat multicolour pin Maps had before the 2025 gradient icon as the launcher icon and on the screen Maps opens with. |
| Map region | Adds a Customization option to pick the country the map's names and borders are shown for. |
| Power saving mode | Brings the Pixel-only power saving mode to every phone: while driving with navigation, press the power button and Maps shows only key information such as the next turn on a black screen. Turn it on or off in Settings > Navigation > Power saving mode. Pixels that have it built in keep Google's own version unless Power saving mode is turned on in Power Saving Options, a row on the account sheet under Customization, which also has: a navigation button that opens the power saving screen without locking the phone, switching to it by itself when idle, the normal screen near turns, a speedometer on it, a lower frame rate, and its black map in navigation or all over Maps. |
| Remove permissions | Removes permissions that only serve Google-account features or Google's data collection: background location, physical activity, contacts, microphone (voice search stops working), camera (Lens and Live View stop working), car speed, advertising ID, push messages and Google services settings. Left out with Add microG-RE support, whose account features need them. |
| Remove sign-in prompts | Removes Google's sign-in prompts: the first-launch "Make it your map" page, the search screen's "Tired of typing?" card and the account sheet's "Sign in" pill. Tapping "Your profile" (or the pill, where it still shows) answers with a "Can't sign in" toast instead of nothing. With Add microG-RE support, which signs in, only the first-launch page and the card go. |
| Remove telemetry | Points the Firebase Installations and Play services compliance check-ins at an unresolvable host, turns Firebase Analytics off, stops every ad impression and click ping from being sent, and deregisters Google's logging, performance-monitoring, survey and Location History libraries and the on-device federated-learning services. With Add microG-RE support, Firebase Installations and Location History are left alone, so Timeline, account sync and push messages keep working. |
| Review counts in navigation search | Places found while navigating show their review count next to the rating. |
| Trim account menu | Removes Your Timeline, Location sharing, Your data in Maps and Help & feedback from the account sheet. Left out with Add microG-RE support, whose account features need them. |
| Zoom controls in navigation | Adds +, − and reset tiles during turn-by-turn that change the navigation zoom while the camera keeps following the car. |

## Building

```
./gradlew :patches:buildAndroid
```

The patch bundle (`.mpp`) is written to `patches/build/libs/`. Building needs a GitHub token (`gpr.user` / `gpr.key` or `GITHUB_TOKEN`) to download the Morphe plugin.
