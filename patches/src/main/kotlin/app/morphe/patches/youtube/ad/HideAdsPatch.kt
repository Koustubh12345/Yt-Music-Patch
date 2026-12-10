/*
 * Extracted from Morphe patches v2.5.0 (MorpheApp/morphe-patches, GPL-3.0),
 * file ad/HideAdsPatch.kt.
 *
 * Only the declarations that the YouTube Music patch set imports are kept.
 * The YouTube patch registrations that live in the original file are
 * intentionally not included, so this bundle contains no YouTube patches.
 */

package app.morphe.patches.youtube.ad

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

/**
 * Inject a call to a method that hides a view.
 *
 * @param moveIndex The index of MOVE_RESULT_OBJECT.
 * @param classDescriptor The descriptor of the class that contains the method.
 * @param targetMethod The name of the method to call.
 */
internal fun MutableMethod.injectHideViewCall(
    moveIndex: Int,
    classDescriptor: String,
    targetMethod: String,
) = injectHideViewCall(
    moveIndex + 1,
    getInstruction<OneRegisterInstruction>(moveIndex).registerA,
    classDescriptor,
    targetMethod
)

/**
 * Inject a call to a method that hides a view.
 *
 * @param insertIndex The index to insert the call at.
 * @param viewRegister The register of the view to hide.
 * @param classDescriptor The descriptor of the class that contains the method.
 * @param targetMethod The name of the method to call.
 */
internal fun MutableMethod.injectHideViewCall(
    insertIndex: Int,
    viewRegister: Int,
    classDescriptor: String,
    targetMethod: String,
) = addInstruction(
    insertIndex,
    "invoke-static { v$viewRegister }, $classDescriptor->$targetMethod(Landroid/view/View;)V",
)
