/*
 * Extracted from Morphe patches v2.5.0 (MorpheApp/morphe-patches, GPL-3.0),
 * file misc/settings/SettingsPatch.kt.
 *
 * Only the declarations that the YouTube Music patch set imports are kept.
 * The YouTube patch registrations that live in the original file are
 * intentionally not included, so this bundle contains no YouTube patches.
 */

package app.morphe.patches.youtube.misc.settings

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.util.addMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.util.MethodUtil

private const val BASE_ACTIVITY_HOOK_CLASS = "Lapp/morphe/extension/shared/settings/BaseActivityHook;"

/**
 * Modifies the activity to show Morphe settings instead of its original purpose.
 */
internal fun modifyActivityForSettingsInjection(
    activityOnCreateFingerprint: Fingerprint,
    extensionClassType: String,
    isYouTubeMusic: Boolean
) {
    val activityOnCreateClass = activityOnCreateFingerprint.classDef
    val activityOnCreateMethod = activityOnCreateFingerprint.method

    // Modify Activity and remove all existing layout code.
    // Must modify an existing activity and cannot add a new activity to the manifest,
    // as that fails for root installations.
    activityOnCreateMethod.addInstructions(
        0,
        """
            invoke-super { p0, p1 }, ${activityOnCreateClass.superclass}->onCreate(Landroid/os/Bundle;)V
            invoke-static { p0 }, $extensionClassType->initialize(Landroid/app/Activity;)V
            return-void
        """
    )

    // Remove other methods as they will break as the onCreate method is modified above.
    activityOnCreateClass.apply {
        methods.removeIf { it != activityOnCreateMethod && !MethodUtil.isConstructor(it) }
    }

    // Override base context to allow using Morphe specific settings.
    activityOnCreateClass.addMethod(
        name = "attachBaseContext",
        accessFlags = listOf(AccessFlags.PROTECTED),
        parameters = listOf("Landroid/content/Context;"),
        smali = """
            invoke-static { p1 }, $BASE_ACTIVITY_HOOK_CLASS->getAttachBaseContext(Landroid/content/Context;)Landroid/content/Context;
            move-result-object p1
            invoke-super { p0, p1 }, ${activityOnCreateClass.superclass}->attachBaseContext(Landroid/content/Context;)V
            return-void
        """
    )

    // Override finish() to intercept back gesture, and to show the restart dialog if needed.
    // Slightly different hooks are needed, otherwise the back button can behave wrong.
    val extensionMethodName = if (isYouTubeMusic) "handleFinish" else "handleBackPress"
    val invokeFinishOpcode = if (isYouTubeMusic) "invoke-super" else "invoke-virtual"

    activityOnCreateClass.addMethod(
        name = if (isYouTubeMusic) "finish" else "onBackPressed",
        smali = """
            invoke-static { p0 }, $extensionClassType->$extensionMethodName(Landroid/app/Activity;)Z
            move-result v0
            if-nez v0, :handled
            $invokeFinishOpcode { p0 }, Landroid/app/Activity;->finish()V
            :handled
            return-void
        """
    )
}
