# TenSei Morphe Patches

Patches for YouTube Music by TenSei (Koustubh).

## ❓ About

TenSei's preset for Morphe's floating glass look in YouTube Music, plus a
search fix:

- **TenSei glass preset** - turns on Morphe's floating glass navigation bar
  and glass miniplayer with tuned values: a bigger, aligned navigation bar,
  a slim 54dp miniplayer row, a bold sliding selected-tab oval that shows
  from a fresh start, lighter blur and no tab ripple.
- **TenSei search without keyboard** - opening search shows suggestions
  without popping up the keyboard. Tap the search box when you want to type.

### Requirements - read before patching

These patches **do not work on their own**. They tune the glass engine that
Morphe's official patches add, so in Morphe Manager you must:

1. Add **both** patch sources: the official Morphe patches and this one.
2. Select the official **"Navigation bar"** patch together with the TenSei
   patches in the same patching session.
3. Use a **stock YouTube Music** APK. All YouTube Music versions are
   supported, including the latest. The patches were developed and tested
   on version 9.30.53.

If the official Navigation bar patch is not selected, the glass preset
stops with an error telling you so, instead of silently doing nothing.

The glass engine itself (the floating glass navigation bar, miniplayer and
their settings) is made by the **Morphe** team in their official patches.
These patches only change its default settings and a few related values.

### How to use these patches

Click the button below, or manually add this repo url to Morphe Manager: https://github.com/Koustubh12345/Yt-Music-Patch

<a href="https://morphe.software/add-source?github=Koustubh12345/Yt-Music-Patch">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

## 🩹 Patches list

<!-- PATCHES_START -->

<!-- Do not modify this section by hand. The patch list is generated when release.yml creates a new release.

     This section shows one row for each app. The details of each patch are in PATCHES.md,
     which is generated at the same time. -->

#### A list of the patches will automatically be shown here after the first patches release is created.

&nbsp;

<!-- PATCHES_END -->

### 🛠️ Building locally

- Run `./gradlew buildAndroid`
- The built patches .mpp file is found in `patches/build/libs/patches-*.mpp`
- Patch the mpp file using [Morphe-Desktop](https://github.com/MorpheApp/morphe-desktop)
  like any other patch bundle.

See the [Morphe documentation](https://github.com/MorpheApp/morphe-documentation) for more information.

## 📜 License

TenSei Morphe Patches are licensed under the [GNU General Public License v3.0](LICENSE)
