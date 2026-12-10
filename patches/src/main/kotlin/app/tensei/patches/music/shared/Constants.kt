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
     * These patches do not work stand-alone: Morphe's official patches must
     * be applied in the same patching session, with the official
     * "Navigation bar" patch selected.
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
}
