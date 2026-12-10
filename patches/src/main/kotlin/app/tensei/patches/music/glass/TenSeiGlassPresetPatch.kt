package app.tensei.patches.music.glass

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.util.findFreeRegister
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.registersUsed
import app.morphe.patcher.util.writeRegister
import app.morphe.patches.music.layout.buttons.navigation.navigationBarPatch
import app.tensei.patches.music.shared.Constants.COMPATIBILITY_YOUTUBE_MUSIC
import app.tensei.patches.music.shared.Constants.COMPATIBILITY_YOUTUBE_MUSIC_MORPHE
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val SETTINGS_CLASS = "Lapp/morphe/extension/music/settings/Settings;"
private const val BOOLEAN_SETTING_CLASS = "Lapp/morphe/extension/shared/settings/BooleanSetting;"
private const val INTEGER_SETTING_CLASS = "Lapp/morphe/extension/shared/settings/IntegerSetting;"
private const val NAVIGATION_BAR_CLASS = "Lapp/morphe/extension/music/patches/MusicGlassNavigationBar;"
private const val MINIPLAYER_CLASS = "Lapp/morphe/extension/music/patches/MusicGlassMiniplayer;"
private const val CAPSULE_HOST_CLASS =
    "Lapp/morphe/extension/music/patches/MusicGlassNavigationBar\$CapsuleHost;"
private const val CAPSULE_DRAWABLE_CLASS = "Lapp/morphe/extension/shared/ui/glass/GlassCapsuleDrawable;"
private const val DIM_CLASS = "Lapp/morphe/extension/shared/ui/Dim;"

private const val MISSING_OFFICIAL_PATCH =
    "The glass engine classes created by the \"Navigation bar\" patch were not found in this APK. " +
        "On a stock app this means the \"Navigation bar\" patch from this bundle did not run - " +
        "enable it and patch again. On an already Morphe-patched app it means that build was " +
        "patched without the navigation bar patches, so there is no glass engine to tune."

private const val GLASS_PRESET_DESCRIPTION =
    "Turns on Morphe's floating glass navigation bar and miniplayer with TenSei's " +
        "tuned preset: bigger aligned bar, slim miniplayer, bold sliding selected-tab oval, " +
        "lighter blur and no tab ripple. Applied on top of the \"Navigation bar\" patch."

private fun applyGlassPreset() {
    // Guard: if the glass engine classes are somehow absent, fail loudly
    // instead of silently doing nothing.
    for (type in listOf(
        SETTINGS_CLASS,
        NAVIGATION_BAR_CLASS,
        MINIPLAYER_CLASS,
        CAPSULE_HOST_CLASS,
        CAPSULE_DRAWABLE_CLASS,
    )) {
        classDefByOrNull(type) ?: throw PatchException(MISSING_OFFICIAL_PATCH)
    }

    setSettingsDefaults()
    setNavigationBarConstants()
    setIndicatorAlpha()
    fixSelectedTabView()
    setResourceTweaks()
}

/**
 * The preset for a stock YouTube Music APK. The Navigation bar patch ships
 * in this same bundle, so this is a real same-bundle dependency: it runs
 * first and creates the glass engine classes this preset tunes.
 */
@Suppress("unused")
val tenSeiGlassPresetPatch = patch(
    name = "TenSei glass preset",
    description = GLASS_PRESET_DESCRIPTION,
    default = true,
) {
    dependsOn(navigationBarPatch)

    compatibleWith(COMPATIBILITY_YOUTUBE_MUSIC)

    execute {
        applyGlassPreset()
    }
}

/**
 * The same preset for an already Morphe-patched YouTube Music APK (the
 * patched app carries Morphe's package name). No dependency here on
 * purpose: the glass engine already exists in that APK, and Morphe's own
 * patches refuse to run on an already patched APK, so depending on the
 * Navigation bar patch would make this variant fail before it starts.
 * The guard in [applyGlassPreset] is the safety net instead. Only one of
 * the two variants is ever offered for a given APK, because their
 * compatibility declarations cover different package names.
 */
@Suppress("unused")
val tenSeiGlassPresetMorphePatch = patch(
    name = "TenSei glass preset",
    description = GLASS_PRESET_DESCRIPTION,
    default = true,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_MUSIC_MORPHE)

    execute {
        applyGlassPreset()
    }
}

// region Settings defaults

private data class SettingDefault(val fieldName: String, val settingClass: String, val intValue: Int)

private val BOOLEAN_DEFAULTS = listOf(
    "NAVIGATION_BAR_GLASS",
    "MINIPLAYER_GLASS",
)

private val INTEGER_DEFAULTS = listOf(
    SettingDefault("NAVIGATION_BAR_GLASS_HEIGHT", INTEGER_SETTING_CLASS, 120),
    SettingDefault("NAVIGATION_BAR_GLASS_WIDTH", INTEGER_SETTING_CLASS, 95),
    SettingDefault("NAVIGATION_BAR_GLASS_BUTTON_SPACING", INTEGER_SETTING_CLASS, 96),
    SettingDefault("NAVIGATION_BAR_GLASS_RIM", INTEGER_SETTING_CLASS, 85),
    SettingDefault("NAVIGATION_BAR_GLASS_BLUR", INTEGER_SETTING_CLASS, 12),
    SettingDefault("MINIPLAYER_GLASS_BLUR", INTEGER_SETTING_CLASS, 10),
    SettingDefault("MINIPLAYER_GLASS_CORNER_RADIUS", INTEGER_SETTING_CLASS, 32),
    SettingDefault("MINIPLAYER_GLASS_ARTWORK_PADDING", INTEGER_SETTING_CLASS, 11),
)

private fun setSettingsDefaults() {
    val settings = mutableClassDefBy(SETTINGS_CLASS)
    val clinit = settings.methods.firstOrNull { it.name == "<clinit>" }
        ?: throw PatchException("Could not find <clinit> in Morphe's Settings class.")

    // Locate every constructor call up front, then edit from the last one to the
    // first so earlier instruction indexes stay valid while instructions are inserted.
    data class Edit(val fieldName: String, val settingClass: String, val value: Int?)

    val edits = ArrayList<Edit>()
    for (field in BOOLEAN_DEFAULTS) edits += Edit(field, BOOLEAN_SETTING_CLASS, null)
    for (def in INTEGER_DEFAULTS) edits += Edit(def.fieldName, def.settingClass, def.intValue)

    val located = edits.map { edit ->
        val (invokeIndex, defaultRegister) = locateSettingConstructor(clinit, edit.fieldName, edit.settingClass)
        Triple(edit, invokeIndex, defaultRegister)
    }.sortedByDescending { it.second }

    for ((edit, invokeIndex, defaultRegister) in located) {
        val saveRegister = clinit.findFreeRegister(
            invokeIndex,
            *clinit.instructions[invokeIndex].registersUsed.toIntArray(),
        )
        if (edit.value == null) {
            // Boolean default: save the (possibly shared) register, load TRUE, restore after.
            clinit.addInstructions(
                invokeIndex,
                """
                    ${moveObject(saveRegister, defaultRegister)}
                    sget-object v$defaultRegister, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
                """.trimIndent(),
            )
            clinit.addInstructions(invokeIndex + 3, moveObject(defaultRegister, saveRegister))
        } else {
            // Integer default: save the (possibly shared) register, load a fresh
            // Integer with the new value, restore after. The original register may be
            // shared with other settings (for example the stock blur default shares
            // its Integer with the opacity default), so it must be restored.
            val valueOf = if (defaultRegister < 16) {
                "invoke-static { v$defaultRegister }, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;"
            } else {
                "invoke-static/range { v$defaultRegister .. v$defaultRegister }, " +
                    "Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;"
            }
            clinit.addInstructions(
                invokeIndex,
                """
                    ${moveObject(saveRegister, defaultRegister)}
                    const/16 v$defaultRegister, ${edit.value}
                    $valueOf
                    move-result-object v$defaultRegister
                """.trimIndent(),
            )
            clinit.addInstructions(invokeIndex + 5, moveObject(defaultRegister, saveRegister))
        }
    }
}

private fun moveObject(destination: Int, source: Int): String =
    if (destination < 16 && source < 16) {
        "move-object v$destination, v$source"
    } else {
        "move-object/from16 v$destination, v$source"
    }

/**
 * Finds the constructor invocation that creates the setting stored into [fieldName].
 * Anchored on the field assignment (a stable Morphe source-level name), then walks
 * back to the constructor call whose instance register is the stored register.
 *
 * @return The instruction index of the constructor invoke and the register holding
 * the default value (the third invoke register: instance, key, default, ...).
 */
private fun locateSettingConstructor(
    clinit: MutableMethod,
    fieldName: String,
    settingClass: String,
): Pair<Int, Int> {
    val instructions = clinit.instructions
    val sputIndex = instructions.indexOfFirst { instruction ->
        instruction.opcode == Opcode.SPUT_OBJECT &&
            (instruction as? ReferenceInstruction)?.reference.let { reference ->
                reference is FieldReference && reference.name == fieldName && reference.type == settingClass
            }
    }
    if (sputIndex < 0) {
        throw PatchException("Could not find the Morphe setting field $fieldName.")
    }
    val instanceRegister = instructions[sputIndex].registersUsed.first()
    for (index in sputIndex - 1 downTo 0) {
        val instruction = instructions[index]
        if (instruction !is ReferenceInstruction) continue
        val reference = instruction.reference
        if (reference is MethodReference &&
            reference.name == "<init>" &&
            reference.definingClass == settingClass &&
            (instruction.opcode == Opcode.INVOKE_DIRECT || instruction.opcode == Opcode.INVOKE_DIRECT_RANGE)
        ) {
            val registers = instruction.registersUsed
            if (registers.size >= 3 && registers[0] == instanceRegister) {
                return index to registers[2]
            }
        }
    }
    throw PatchException("Could not find the constructor for the Morphe setting $fieldName.")
}

// endregion

// region MusicGlassNavigationBar constants and invalidate

private fun setNavigationBarConstants() {
    val navigationBar = mutableClassDefBy(NAVIGATION_BAR_CLASS)
    val clinit = navigationBar.methods.firstOrNull { it.name == "<clinit>" }
        ?: throw PatchException("Could not find <clinit> in MusicGlassNavigationBar.")

    setIntConstant(clinit, "FLOATING_ROOM") { register -> "sget v$register, ${DIM_CLASS}->dp20:I" }
    setIntConstant(clinit, "MAX_SYSTEM_ROOM_OVERLAP") { register ->
        // const/4 only reaches v15, so wider registers need const/16.
        if (register < 16) "const/4 v$register, 0x0" else "const/16 v$register, 0x0"
    }
    setIntConstant(clinit, "TOP_ROOM") { register -> "sget v$register, ${DIM_CLASS}->dp12:I" }

    // After the miniplayer is located for a newly created tab, refresh the pivot bar
    // and the glass drawable so the selected-tab oval is drawn from a fresh start.
    val navigationTabCreated = navigationBar.methods.firstOrNull { it.name == "navigationTabCreated" }
        ?: throw PatchException("Could not find navigationTabCreated in MusicGlassNavigationBar.")
    val findMiniplayerIndex = navigationTabCreated.instructions.indexOfFirst { instruction ->
        (instruction as? ReferenceInstruction)?.reference.let { reference ->
            reference is MethodReference &&
                reference.name == "findMiniplayer" &&
                reference.definingClass == MINIPLAYER_CLASS
        }
    }
    if (findMiniplayerIndex < 0) {
        throw PatchException("Could not find the findMiniplayer call in navigationTabCreated.")
    }
    navigationTabCreated.addInstructions(
        findMiniplayerIndex + 1,
        """
            invoke-virtual { p0 }, Landroid/view/View;->invalidate()V
            sget-object t0, $NAVIGATION_BAR_CLASS->currentGlass:Ljava/lang/ref/WeakReference;
            invoke-virtual { t0 }, Ljava/lang/ref/Reference;->get()Ljava/lang/Object;
            move-result-object t0
            if-eqz t0, :tensei_nav_invalidate_done
            check-cast t0, $CAPSULE_DRAWABLE_CLASS
            invoke-virtual { t0 }, Landroid/graphics/drawable/Drawable;->invalidateSelf()V
            :tensei_nav_invalidate_done
            nop
        """.trimIndent(),
    )
}

private fun setIntConstant(clinit: MutableMethod, fieldName: String, load: (Int) -> String) {
    val instructions = clinit.instructions
    val sputIndex = instructions.indexOfFirst { instruction ->
        instruction.opcode == Opcode.SPUT &&
            (instruction as? ReferenceInstruction)?.reference.let { reference ->
                reference is FieldReference && reference.name == fieldName &&
                    reference.definingClass == NAVIGATION_BAR_CLASS
            }
    }
    if (sputIndex < 0) {
        throw PatchException("Could not find the $fieldName constant in MusicGlassNavigationBar.")
    }
    val register = instructions[sputIndex].registersUsed.first()
    for (index in sputIndex - 1 downTo 0) {
        val instruction = instructions[index]
        if (instruction.writeRegister != register) continue
        val isDimLoad = (instruction as? ReferenceInstruction)?.reference.let { reference ->
            reference is FieldReference && reference.definingClass == DIM_CLASS
        }
        if (!isDimLoad && instruction !is NarrowLiteralInstruction) {
            throw PatchException(
                "Unexpected instruction loading $fieldName in MusicGlassNavigationBar; refusing to guess.",
            )
        }
        clinit.replaceInstruction(index, load(register))
        return
    }
    throw PatchException("Could not find the instruction loading $fieldName in MusicGlassNavigationBar.")
}

// endregion

// region GlassCapsuleDrawable indicator alpha

private fun setIndicatorAlpha() {
    val drawable = mutableClassDefBy(CAPSULE_DRAWABLE_CLASS)
    val updateStyle = drawable.methods.firstOrNull { it.name == "updateStyle" }
        ?: throw PatchException("Could not find updateStyle in GlassCapsuleDrawable.")
    // 0.15f and 0.35f as raw float bits.
    val oldBits = 0x3E19999A
    val matches = updateStyle.instructions.withIndex().filter { (_, instruction) ->
        instruction is NarrowLiteralInstruction && instruction.narrowLiteral == oldBits
    }
    if (matches.size != 1) {
        throw PatchException(
            "Expected exactly one 0.15f indicator alpha in GlassCapsuleDrawable.updateStyle, " +
                "found ${matches.size}.",
        )
    }
    val (index, instruction) = matches.single()
    val register = instruction.writeRegister
        ?: throw PatchException("Could not read the register of the indicator alpha constant.")
    updateStyle.replaceInstruction(index, "const v$register, 0x3eb33333")
}

// endregion

// region CapsuleHost selected tab

private fun fixSelectedTabView() {
    val host = mutableClassDefBy(CAPSULE_HOST_CLASS)
    val method = host.methods.firstOrNull {
        it.name == "getSelectedTabView" && it.returnType == "Landroid/view/View;"
    } ?: throw PatchException("Could not find getSelectedTabView in the glass CapsuleHost.")

    // A complete replacement implementation is prepended: every path returns, so the
    // stock body below it (with its hide-indicator gate and its reliance on the
    // TabLayout selection state, which is unset on a fresh start) is never reached.
    // Resolution order: the tab the engine considers selected, then the TabLayout's
    // selected position, then the first tab.
    method.addInstructions(
        0,
        """
            iget-object t0, p0, $CAPSULE_HOST_CLASS->pivotBar:Landroid/view/ViewGroup;
            invoke-static { t0 }, $NAVIGATION_BAR_CLASS->-${'$'}${'$'}Nest${'$'}smgetTabs(Landroid/view/ViewGroup;)Landroid/view/ViewGroup;
            move-result-object t0
            if-eqz t0, :tensei_selected_null
            invoke-static { t0 }, $NAVIGATION_BAR_CLASS->-${'$'}${'$'}Nest${'$'}smgetSelectedTab(Landroid/view/ViewGroup;)Landroid/view/View;
            move-result-object t1
            if-eqz t1, :tensei_selected_fallback
            return-object t1
            :tensei_selected_fallback
            iget-object t1, p0, $CAPSULE_HOST_CLASS->pivotBar:Landroid/view/ViewGroup;
            instance-of t2, t1, Lcom/google/android/material/tabs/TabLayout;
            if-eqz t2, :tensei_selected_first
            check-cast t1, Lcom/google/android/material/tabs/TabLayout;
            invoke-virtual { t1 }, Lcom/google/android/material/tabs/TabLayout;->a()I
            move-result t1
            if-ltz t1, :tensei_selected_first
            invoke-virtual { t0 }, Landroid/view/ViewGroup;->getChildCount()I
            move-result t2
            if-ge t1, t2, :tensei_selected_first
            invoke-virtual { t0, t1 }, Landroid/view/ViewGroup;->getChildAt(I)Landroid/view/View;
            move-result-object t0
            return-object t0
            :tensei_selected_first
            invoke-virtual { t0 }, Landroid/view/ViewGroup;->getChildCount()I
            move-result t1
            if-lez t1, :tensei_selected_null
            const/4 t1, 0x0
            invoke-virtual { t0, t1 }, Landroid/view/ViewGroup;->getChildAt(I)Landroid/view/View;
            move-result-object t0
            return-object t0
            :tensei_selected_null
            const/4 t0, 0x0
            return-object t0
        """.trimIndent(),
    )
}

// endregion

// region Resources

private fun setResourceTweaks() {
    // Pivot bar: no tab ripple (the stock unbounded ripple draws a big white
    // circle behind the selected tab on press and hold).
    resourceXml("res/layout/pivot_bar.xml").use { document ->
        val tabLayout = document.root
        val rippleAttribute = tabLayout.attributeNames.firstOrNull { it.endsWith("tabUnboundedRipple") }
            ?: throw PatchException("Could not find tabUnboundedRipple in pivot_bar.xml.")
        val prefix = rippleAttribute.removeSuffix("tabUnboundedRipple")
        tabLayout.setAttribute(rippleAttribute, "false")
        tabLayout.setAttribute(prefix + "tabRippleColor", "@android:color/transparent")
    }

    // Miniplayer: slim 54dp row, floating with 20dp side margins, and the
    // watch-fragment spacer shrunk so the title text starts right after the artwork.
    resourceXml("res/values/dimens.xml").use { document ->
        document.resource("mini_player_height").text = "54.0dip"
    }
    resourceXml("res/layout/watch_while_layout.xml").use { document ->
        val miniPlayer = document.elementByAttribute("android:id", "@id/mini_player")
        miniPlayer.setAttribute("android:layout_marginStart", "20.0dip")
        miniPlayer.setAttribute("android:layout_marginEnd", "20.0dip")
        val spacer = document.elementByAttribute("android:id", "@id/mini_player_watch_fragment_spacer")
        spacer.setAttribute("android:layout_marginEnd", "2.0dip")
    }
}

// endregion
