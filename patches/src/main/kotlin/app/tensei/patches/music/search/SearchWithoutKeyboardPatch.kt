package app.tensei.patches.music.search

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.cloneMutable
import app.morphe.patcher.util.registersUsed
import app.tensei.patches.music.shared.Constants.COMPATIBILITY_YOUTUBE_MUSIC
import app.tensei.patches.music.shared.Constants.COMPATIBILITY_YOUTUBE_MUSIC_MORPHE
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val TOOLBAR_CLASS =
    "Lcom/google/android/apps/youtube/music/search/ui/SearchToolbarView;"
private const val EDIT_TEXT_CLASS =
    "Lcom/google/android/apps/youtube/music/ui/text/PlainTextEditText;"

// Utility whose l(View) call shows the soft keyboard (InputMethodManager.showSoftInput).
// The class name is obfuscated in the app; it is only ever matched as a call target
// inside the anchored method below, never relied on as a class to edit.
private const val KEYBOARD_UTIL_CLASS = "Lakny;"

private const val CLONE_NAME = "activateWithoutKeyboard"

private const val UNSUPPORTED_VERSION =
    "Could not find the expected search activation code in this YouTube Music version. " +
        "The patch was not applied and nothing was changed."

/**
 * The search toolbar's "activate search" method: the one that ends by showing the
 * keyboard and requesting focus for the search box. Anchored by those two calls,
 * not by its obfuscated name.
 */
object ActivateSearchFingerprint : Fingerprint(
    definingClass = TOOLBAR_CLASS,
    returnType = "V",
    parameters = listOf(),
    filters = listOf(
        methodCall(
            definingClass = KEYBOARD_UTIL_CLASS,
            name = "l",
            parameters = listOf("Landroid/view/View;"),
            returnType = "V",
        ),
        methodCall(
            definingClass = EDIT_TEXT_CLASS,
            name = "requestFocus",
            parameters = listOf(),
            returnType = "Z",
        ),
    ),
)

@Suppress("unused")
val searchWithoutKeyboardPatch = patch(
    name = "TenSei search without keyboard",
    description = "Opening search shows suggestions without popping up the keyboard. " +
        "Tap the search box when you want to type.",
    default = true,
) {
    // Stock YouTube Music and already Morphe-patched YouTube Music.
    compatibleWith(COMPATIBILITY_YOUTUBE_MUSIC, COMPATIBILITY_YOUTUBE_MUSIC_MORPHE)

    execute {
        val toolbarDef = classDefByOrNull(TOOLBAR_CLASS)
            ?: throw PatchException(UNSUPPORTED_VERSION)
        val activateMethod = ActivateSearchFingerprint.matchOrNull(toolbarDef)?.method
            ?: throw PatchException(UNSUPPORTED_VERSION)
        val implementation = activateMethod.implementation
            ?: throw PatchException(UNSUPPORTED_VERSION)

        // The activation method ends with: show keyboard, request focus, finish setup.
        // The clone keeps everything except the first two calls. Dropping the focus
        // request matters: the toolbar's focus listener would re-run activation
        // (and the keyboard) if focus were requested.
        val instructions = implementation.instructions
        val keyboardIndex = instructions.indexOfFirst { it.isKeyboardShowCall() }
        val focusIndex = instructions.indexOfFirst { it.isRequestFocusCall() }
        if (keyboardIndex < 0 || focusIndex != keyboardIndex + 1) {
            throw PatchException(UNSUPPORTED_VERSION)
        }

        val toolbar = mutableClassDefBy(toolbarDef)
        if (toolbar.methods.any { it.name == CLONE_NAME }) {
            throw PatchException("$CLONE_NAME already exists in SearchToolbarView.")
        }
        val clone = activateMethod.cloneMutable(name = CLONE_NAME)
        // Remove from the end first so the earlier index stays valid.
        clone.removeInstruction(focusIndex)
        clone.removeInstruction(keyboardIndex)
        toolbar.methods.add(clone)

        retargetSearchFragment(activateMethod.name)
    }
}

/**
 * Points the search fragment's lifecycle calls (onCreateView / onResume) at the
 * keyboard-free clone, and removes the fragment's own extra keyboard-show call in
 * onResume. The toolbar's own tap / gesture callers keep using the stock method,
 * so tapping the search box still opens the keyboard.
 */
private fun retargetSearchFragment(activateMethodName: String) {
    val fragmentTypes = ArrayList<String>()
    classDefForEach { classDef ->
        if (classDef.type == TOOLBAR_CLASS) return@classDefForEach
        val callsActivation = classDef.methods.any { method ->
            (method.name == "onCreateView" || method.name == "onResume") &&
                method.implementation?.instructions?.any {
                    it.isActivateCall(activateMethodName)
                } == true
        }
        if (callsActivation) fragmentTypes += classDef.type
    }
    if (fragmentTypes.size != 1) {
        throw PatchException(
            "Expected exactly one search fragment, found ${fragmentTypes.size}. $UNSUPPORTED_VERSION",
        )
    }

    val fragment = mutableClassDefBy(fragmentTypes.single())
    for (methodName in listOf("onCreateView", "onResume")) {
        val method = fragment.methods.firstOrNull { it.name == methodName }
            ?: throw PatchException("Search fragment has no $methodName. $UNSUPPORTED_VERSION")
        val callIndexes = method.instructions.withIndex()
            .filter { it.value.isActivateCall(activateMethodName) }
            .map { it.index }
        if (callIndexes.isEmpty()) {
            throw PatchException("Search fragment $methodName does not activate search.")
        }
        // Replacements are one-for-one, so indexes do not shift.
        for (index in callIndexes) {
            val register = method.instructions[index].registersUsed.first()
            method.replaceInstruction(index, invokeVirtual(register, CLONE_NAME))
        }
        if (methodName == "onResume") {
            // The fragment also shows the keyboard itself after activating search.
            val firstCall = callIndexes.first()
            val keyboardIndexes = method.instructions.withIndex()
                .filter { it.index > firstCall && it.value.isKeyboardShowCall() }
                .map { it.index }
            for (index in keyboardIndexes.sortedDescending()) {
                method.removeInstruction(index)
            }
        }
    }
}

private fun invokeVirtual(register: Int, methodName: String): String =
    if (register < 16) {
        "invoke-virtual { v$register }, $TOOLBAR_CLASS->$methodName()V"
    } else {
        "invoke-virtual/range { v$register .. v$register }, $TOOLBAR_CLASS->$methodName()V"
    }

private fun com.android.tools.smali.dexlib2.iface.instruction.Instruction.isKeyboardShowCall(): Boolean =
    ((this as? ReferenceInstruction)?.reference as? MethodReference).let { reference ->
        reference != null &&
            reference.definingClass == KEYBOARD_UTIL_CLASS &&
            reference.name == "l" &&
            reference.parameterTypes.map { it.toString() } == listOf("Landroid/view/View;") &&
            reference.returnType == "V"
    }

private fun com.android.tools.smali.dexlib2.iface.instruction.Instruction.isRequestFocusCall(): Boolean =
    ((this as? ReferenceInstruction)?.reference as? MethodReference).let { reference ->
        reference != null &&
            reference.definingClass == EDIT_TEXT_CLASS &&
            reference.name == "requestFocus" &&
            reference.parameterTypes.isEmpty() &&
            reference.returnType == "Z"

    }

private fun com.android.tools.smali.dexlib2.iface.instruction.Instruction.isActivateCall(
    methodName: String,
): Boolean =
    ((this as? ReferenceInstruction)?.reference as? MethodReference).let { reference ->
        reference != null &&
            reference.definingClass == TOOLBAR_CLASS &&
            reference.name == methodName &&
            reference.parameterTypes.isEmpty() &&
            reference.returnType == "V"

    }
