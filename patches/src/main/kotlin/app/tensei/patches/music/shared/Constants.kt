package app.tensei.patches.music.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.SupportedAbi

object Constants {
    /**
     * Stock YouTube Music 9.30.53 only.
     *
     * These patches do not work stand-alone: they tune the glass engine that
     * Morphe's official "Navigation bar" patch adds, so the official Morphe
     * patches must be applied in the same patching session with the
     * "Navigation bar" patch selected.
     */
    val COMPATIBILITY_YOUTUBE_MUSIC = Compatibility(
        name = "YouTube Music",
        packageName = "com.google.android.apps.youtube.music",
        apkFileType = ApkFileType.APK,
        // YouTube Music brand red, shown as the app icon tint in Morphe Manager.
        appIconColor = 0xFF0000,
        targets = listOf(
            AppTarget(
                version = "9.30.53",
                versionCodes = mapOf(
                    SupportedAbi.ARM64_V8A to 93053240,
                ),
            ),
        ),
    )
}
