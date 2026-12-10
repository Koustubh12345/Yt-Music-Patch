# TenSei Morphe Patches

YouTube Music patches by TenSei (Koustubh) - Morphe's official YouTube Music
patches and TenSei's own patches in one bundle.

## About

This bundle contains two things:

- **Morphe's official YouTube Music patches** (taken from Morphe patches
  v2.5.0) - the full YouTube Music set, including the "Navigation bar" patch
  and the floating glass engine it creates.
- **TenSei's two patches:**
  - **TenSei glass preset** - turns on Morphe's floating glass navigation
    bar and glass miniplayer with tuned values: a bigger, aligned
    navigation bar, a slim 54dp miniplayer row, a bold sliding selected-tab
    oval that shows from a fresh start, lighter blur and no tab ripple.
  - **TenSei search without keyboard** - opening search shows suggestions
    without popping up the keyboard. Tap the search box when you want to
    type.

### How to use

Add only this one source in Morphe Manager - you do not need the official
Morphe source as well, everything is in this bundle:

1. Add this source (button below).
2. Pick a YouTube Music APK, select the patches you want, and patch. The
   glass preset automatically runs together with the "Navigation bar"
   patch, which creates the glass engine it tunes.

Click the button below, or manually add this repo url to Morphe Manager: https://github.com/Koustubh12345/Yt-Music-Patch

<a href="https://morphe.software/add-source?github=Koustubh12345/Yt-Music-Patch">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

### Which APK can I patch?

- **Stock YouTube Music** (`com.google.android.apps.youtube.music`) - the
  full bundle applies: all of Morphe's YouTube Music patches plus the two
  TenSei patches. Morphe's set declares support for versions 9.15.51,
  9.30.53 and 9.35.54, plus experimental support for 9.44.52, 9.46.55 and
  9.47.52. The TenSei patches support all versions.
- **Already Morphe-patched YouTube Music**
  (`app.morphe.android.apps.youtube.music`) - the glass engine is already
  in that APK, so the two TenSei patches are offered for it too and apply
  directly on top of the existing engine. Morphe's own patches target the
  stock app and are not offered for this package.

### Credit

The YouTube Music patches and the glass engine are by the **Morphe**
project and its contributors, from
[MorpheApp/morphe-patches](https://github.com/MorpheApp/morphe-patches)
v2.5.0, licensed under GPL-3.0. TenSei's contribution is the two patches
above and this combined bundle. This repo is not affiliated with Morphe.

## 🩹 Patches list

<!-- PATCHES_START -->
> **[v1.0.0-dev.4](https://github.com/Koustubh12345/Yt-Music-Patch/releases/tag/v1.0.0-dev.4)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`dev`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**76 patches** across **2 apps**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**YouTube Music**](PATCHES.md#youtube-music-comgoogleandroidappsyoutubemusic) | 69 | `experimental 9.47.52`, `experimental 9.46.55`, `experimental 9.44.52`, `9.35.54`, `9.30.53`, `9.15.51` | [`com.google.android.apps.youtube.music`](https://play.google.com/store/apps/details?id=com.google.android.apps.youtube.music) |
| 2 | [**YouTube Music**](PATCHES.md#youtube-music-appmorpheandroidappsyoutubemusic) | 2 | — | [`app.morphe.android.apps.youtube.music`](https://play.google.com/store/apps/details?id=app.morphe.android.apps.youtube.music) |
| 3 | [**Universal**](PATCHES.md#universal) | 5 | — | — |
<!-- PATCHES_END -->

### 🛠️ Building locally

- Run `./gradlew buildAndroid`
- The built patches .mpp file is found in `patches/build/libs/patches-*.mpp`
- Patch the mpp file using [Morphe-Desktop](https://github.com/MorpheApp/morphe-desktop)
  like any other patch bundle.

See the [Morphe documentation](https://github.com/MorpheApp/morphe-documentation) for more information.

## 📜 License

TenSei Morphe Patches are licensed under the [GNU General Public License v3.0](LICENSE)
