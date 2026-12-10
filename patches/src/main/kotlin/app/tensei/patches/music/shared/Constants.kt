package app.tensei.patches.music.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    /**
     * YouTube Music, all versions.
     *
     * No version is pinned. The glass preset tunes Morphe's own extension
     * classes, which the official patches create, so it does not depend on
     * the app version. The search patch anchors to stable features of the
     * search flow and fails cleanly, changing nothing, when a version
     * changes them. Developed and verified against YouTube Music 9.30.53.
     *
     * Since v1.1.0 this bundle also ships Morphe's official YouTube Music
     * patches, so the glass preset's dependency on the "Navigation bar"
     * patch is a real same-bundle dependency.
     *
     * The TenSei patches declare both package names below: the stock app
     * and the already Morphe-patched app. On the stock app the full Morphe
     * set in this bundle applies, with the glass preset on top of the
     * "Navigation bar" patch through a real same-bundle dependency. On an
     * already Morphe-patched app the glass engine already exists, so the
     * search patch and the dependency-free Morphe-build variant of the
     * glass preset apply directly on top of it (Morphe's own patches
     * refuse to run on an already patched APK, so the preset cannot
     * depend on them there). Morphe's own patches keep their stock-only
     * declaration and are not offered again on the Morphe package.
     */
    val COMPATIBILITY_YOUTUBE_MUSIC = Compatibility(
        name = "YouTube Music",
        packageName = "com.google.android.apps.youtube.music",
        apkFileType = ApkFileType.APK,
        // YouTube Music brand red, shown as the app icon tint in Morphe Manager.
        appIconColor = 0xFF0000,
        targets = listOf(
            // version = null supports the latest app version and is
            // expected to work with all other versions too.
            AppTarget(version = null),
        ),
    )

    /**
     * YouTube Music after Morphe has patched it: the patched app is
     * re-signed under Morphe's own package name. The TenSei patches work
     * there unchanged, because they only touch the app classes and the
     * Morphe extension classes, which are identical in both builds.
     * All versions, same as the stock declaration.
     */
    val COMPATIBILITY_YOUTUBE_MUSIC_MORPHE = Compatibility(
        name = "YouTube Music",
        packageName = "app.morphe.android.apps.youtube.music",
        apkFileType = ApkFileType.APK,
        appIconColor = 0xFF0000,
        targets = listOf(
            AppTarget(version = null),
        ),
    )
}
