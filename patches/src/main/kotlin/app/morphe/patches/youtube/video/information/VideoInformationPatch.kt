/*
 * Extracted from Morphe patches v2.5.0 (MorpheApp/morphe-patches, GPL-3.0),
 * file video/information/VideoInformationPatch.kt.
 *
 * Only the declarations that the YouTube Music patch set imports are kept.
 * The YouTube patch registrations that live in the original file are
 * intentionally not included, so this bundle contains no YouTube patches.
 */

package app.morphe.patches.youtube.video.information

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.util.addPatchInterface
import app.morphe.patches.shared.misc.videoinformation.ExoPlayerImplConstructorFingerprint
import app.morphe.patches.shared.misc.videoinformation.PlaybackParametersSetterFingerprint
import app.morphe.patches.shared.misc.videoinformation.PlaybackParametersToStringFingerprint
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

internal const val EXTENSION_EXOPLAYER_INTERFACE =
    "Lapp/morphe/extension/shared/patches/ExoPlayerInterface;"

internal fun addExoPlayerHooks(extensionClass: String) {
    val playbackParametersType = PlaybackParametersToStringFingerprint.classDef.type

    // The PlaybackParameters primary constructor with 2 arguments (speed, pitch).
    val playbackParametersConstructorReference = "$playbackParametersType-><init>(FF)V"

    // The toString() method reads the speed field before the pitch field.
    val playbackParametersSpeedField: FieldReference
    val playbackParametersPitchField: FieldReference
    PlaybackParametersToStringFingerprint.instructionMatches.let {
        playbackParametersSpeedField = it.first().fieldReference
        playbackParametersPitchField = it.last().fieldReference
    }

    val setPlaybackParametersMethod = PlaybackParametersSetterFingerprint.method

    // A reference to the setPlaybackParameters implementation, to call from the helper method.
    val setPlaybackParametersReference = "${setPlaybackParametersMethod.definingClass}->" +
            "${setPlaybackParametersMethod.name}($playbackParametersType)V"

    // Every speed the app sets passes through here, including when a new track loads.
    // Need to construct new PlaybackParameters instance as it has final fields.
    setPlaybackParametersMethod.addInstructions(
        0,
        """
            iget v0, p1, $playbackParametersSpeedField
            iget v1, p1, $playbackParametersPitchField
            invoke-static { v0, v1 }, $extensionClass->overridePlaybackPitch(FF)F
            move-result v1
            invoke-static { v0 }, $extensionClass->overridePlaybackSpeed(F)F
            move-result v0
            new-instance p1, $playbackParametersType
            invoke-direct { p1, v0, v1 }, $playbackParametersConstructorReference
        """
    )

    // Capture each ExoPlayerImpl instance at its constructor.
    // More than one instance can be active at the same time, such as when crossfading.
    ExoPlayerImplConstructorFingerprint.matchAll().forEach {
        val firstInstructionMatch = it.instructionMatches.first()
        val register = firstInstructionMatch.getInstruction<FiveRegisterInstruction>().registerC
        it.method.addInstruction(
            firstInstructionMatch.index + 1,
            "invoke-static { v$register }, $extensionClass->" +
                    "initializeExoPlayer($EXTENSION_EXOPLAYER_INTERFACE)V"
        )
    }

    PlaybackParametersSetterFingerprint.classDef.apply {
        // Add interface and helper method to allow extension code
        // to directly set the ExoPlayer playback parameters.

        addPatchInterface(
            EXTENSION_EXOPLAYER_INTERFACE,
            "patch_setPlaybackParameters",
            """
                new-instance v0, $playbackParametersType
                invoke-direct { v0, p1, p2 }, $playbackParametersConstructorReference
                invoke-virtual { p0, v0 }, $setPlaybackParametersReference
                return-void
            """
        )
    }
}
