package app.template.patches.firefox.layout

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.smali.ExternalLabel
import app.template.patches.firefox.shared.concreteMethod
import app.template.patches.firefox.shared.fieldRef
import app.template.patches.firefox.shared.insns
import app.template.patches.firefox.shared.methodRef
import app.template.patches.firefox.shared.readClass
import app.template.patches.firefox.shared.smali
import app.template.patches.firefox.shared.typeRef
import app.template.patches.shared.Constants.COMPATIBILITY_FIREFOX
import app.template.patches.shared.addInstructionsAtControlFlowLabelChecked
import app.template.patches.shared.addInstructionsChecked
import app.template.patches.shared.addInstructionsWithLabelsChecked
import app.template.patches.shared.requireNoBranchTargetAt
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

private const val CUSTOMIZATION = "Lorg/mozilla/fenix/settings/CustomizationFragment;"
private const val STATUS = "Lorg/mozilla/fenix/settings/CustomizationFragment\$DynamicFeaturesStatus;"
private const val SETTINGS = "Lorg/mozilla/fenix/utils/Settings;"
private const val RADIO = "Lorg/mozilla/fenix/settings/RadioButtonPreference;"
private const val PREF = "Landroidx/preference/Preference;"
private const val BOOLEAN_PREF = "Lmozilla/components/support/ktx/android/content/BooleanPreference;"
private const val FIREFOX_THEME = "Lorg/mozilla/fenix/theme/FirefoxThemeKt;"
private const val THEME = "Lmozilla/components/compose/base/theme/Theme;"
private const val COMPOSER = "Landroidx/compose/runtime/Composer;"
private const val APPLICATION = "Lorg/mozilla/fenix/FenixApplication;"
private const val COMPONENTS = "Lorg/mozilla/fenix/components/Components;"
private const val HOME_FRAGMENT = "Lorg/mozilla/fenix/home/HomeFragment;"
private const val HOME_ACTIVITY = "Lorg/mozilla/fenix/HomeActivity;"
private const val MODE_MANAGER = "Lorg/mozilla/fenix/browser/browsingmode/BrowsingModeManager;"
private const val MODE = "Lorg/mozilla/fenix/browser/browsingmode/BrowsingMode;"
private const val VIEW = "Landroid/view/View;"
private const val LOCAL_CONTEXT =
    "Landroidx/compose/ui/platform/AndroidCompositionLocals_androidKt;" +
        "->LocalContext:Landroidx/compose/runtime/StaticProvidableCompositionLocal;"

// Native Firefox already supplies its Compose OLED theme. These small Android View adapters
// share a resource table because their extension DEX files can be installed independently.
// Main text and surfaces follow Acorn/Nova Black/Gray20/Gray80; supporting tones are chosen
// for legible secondary text and card/selected-state separation on those black surfaces.
private val oledPanelColorsPatch = resourcePatch {
    execute {
        val tokens = mapOf(
            "surface" to "#000000",
            "surface_container_low" to "#171519",
            "surface_container_highest" to "#252428",
            "surface_container_selected" to "#3E2976",
            "on_surface" to "#D6D5DA",
            "on_surface_variant" to "#A6A4A9",
            "outline_variant" to "#312F33",
        )
        document("res/values/colors.xml").use { colors ->
            val root = colors.documentElement
            for ((role, value) in tokens) {
                val name = "morphe_firefox_oled_$role"
                val existing = root.getElementsByTagName("color")
                if ((0 until existing.length).any {
                    (existing.item(it) as? org.w3c.dom.Element)?.getAttribute("name") == name
                }) throw PatchException("Firefox OLED color already exists: $name")
                val node = colors.createElement("color")
                node.setAttribute("name", name)
                node.textContent = value
                root.appendChild(node)
            }
        }
    }
}

@Suppress("unused")
val enableNativeOledThemePatch = bytecodePatch(
    name = "Enable native OLED theme",
    description = "Shows Firefox’s built-in darkest OLED theme in Customize. Makes the normal homepage backdrop and optional panels black when selected, preserving wallpapers and other themes.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_FIREFOX)
    dependsOn(oledPanelColorsPatch)

    execute {
        val setup = concreteMethod(CUSTOMIZATION, "setupPreferences", listOf(STATUS))
        if (setup.returnType != "V") throw PatchException("Firefox customization setup changed")
        val code = setup.insns()

        // In the pinned APK R8 inlined getEnableOledTheme into the existing OLED radio preference
        // setup. Tie the patch to that specific radio field and its exact visibility argument, not
        // to the global preference system, user theme selection, or the feature-gated palette.
        val settingRead = code.indices.singleOrNull { i ->
            code[i].opcode == Opcode.IGET_OBJECT &&
                code[i].fieldRef()?.smali() == "$SETTINGS->enableOledTheme\$delegate:$BOOLEAN_PREF"
        } ?: throw PatchException("Firefox OLED visibility setting read missing or ambiguous")
        val radioWrite = code.getOrNull(settingRead - 1) as? TwoRegisterInstruction
        if (radioWrite?.opcode != Opcode.IPUT_OBJECT ||
            code[settingRead - 1].fieldRef()?.smali() != "$CUSTOMIZATION->radioDarkestTheme:$RADIO")
            throw PatchException("Firefox OLED radio preference construction changed")

        val gate = (settingRead + 1 until minOf(settingRead + 16, code.size)).singleOrNull { i ->
            val setter = code[i] as? FiveRegisterInstruction
            val result = code[i - 1] as? OneRegisterInstruction
            val unbox = code.getOrNull(i - 2) as? FiveRegisterInstruction
            val arg = setter?.registerD
            setter?.opcode == Opcode.INVOKE_VIRTUAL && setter.registerCount == 2 &&
                setter.registerC == radioWrite.registerA && arg != null && arg in 0..15 &&
                code[i].methodRef()?.smali() == "$PREF->setVisible(Z)V" &&
                result?.opcode == Opcode.MOVE_RESULT && result.registerA == arg &&
                unbox?.opcode == Opcode.INVOKE_VIRTUAL && unbox.registerCount == 1 &&
                code[i - 2].methodRef()?.smali() == "Ljava/lang/Boolean;->booleanValue()Z" &&
                code.subList(settingRead, i).any { it.methodRef()?.smali() ==
                    "$BOOLEAN_PREF->getValue(Ljava/lang/Object;Lkotlin/reflect/KProperty;)Ljava/lang/Object;" }
        } ?: throw PatchException("Firefox OLED radio visibility setter missing or ambiguous")

        val value = (code[gate] as FiveRegisterInstruction).registerD
        setup.requireNoBranchTargetAt(gate, "exposing Firefox’s native OLED radio option")
        setup.addInstructionsChecked(gate, "const/4 v$value, 0x1")

        // The release APK persists OLED and sets Android night mode, but its normal Compose
        // providers return Dark instead. The actual OLED branch still exists in FirefoxTheme,
        // along with the enum value (R8 removed only its static field). Select that native
        // palette at the common entry point, including callers that explicitly pass Dark.
        // Leave Light, Private, previews and the user's wallpaper choice alone.
        val themes = readClass(THEME)
        if (themes.fields.none { it.name == "Dark" && it.type == THEME } ||
            themes.methods.singleOrNull { it.name == "<clinit>" }?.insns()?.none {
                ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == "Oled"
            } != false)
            throw PatchException("Firefox's native OLED theme value is missing")
        val render = concreteMethod(FIREFOX_THEME, "FirefoxTheme",
            listOf(THEME, "Landroidx/compose/runtime/internal/ComposableLambdaImpl;", COMPOSER, "I", "I"))
        val rendering = render.insns()
        val endDefaults = rendering.indices.singleOrNull { i ->
            rendering[i].opcode == Opcode.INVOKE_VIRTUAL && rendering[i].methodRef()?.smali() ==
                "Landroidx/compose/runtime/GapComposer;->endDefaults()V" &&
                rendering.getOrNull(i + 1)?.methodRef()?.smali() == "Ljava/lang/Enum;->ordinal()I"
        } ?: throw PatchException("Firefox theme selection point changed")
        val ordinal = endDefaults + 1
        val themeRegister = (rendering[ordinal] as FiveRegisterInstruction).registerC
        val composerRegister = (rendering[endDefaults] as FiveRegisterInstruction).registerC
        val firstScratch = rendering.getOrNull(ordinal + 1) as? OneRegisterInstruction
        val secondScratch = rendering.getOrNull(ordinal + 2) as? OneRegisterInstruction
        if (firstScratch?.opcode != Opcode.MOVE_RESULT || secondScratch?.opcode != Opcode.CONST_4)
            throw PatchException("Firefox theme scratch registers changed")
        val a = firstScratch.registerA
        val b = secondScratch.registerA
        val regs = listOf(themeRegister, composerRegister, a, b)
        if (regs.any { it !in 0..15 } || regs.toSet().size != regs.size)
            throw PatchException("Firefox theme registers overlap")
        render.requireNoBranchTargetAt(ordinal, "selecting Firefox’s native OLED palette")
        render.addInstructionsWithLabelsChecked(
            ordinal,
            """
                sget-object v$a, $THEME->Dark:$THEME
                if-ne v$themeRegister, v$a, :stock_theme
                sget-object v$a, $LOCAL_CONTEXT
                invoke-interface {v$composerRegister, v$a}, $COMPOSER->consume(Landroidx/compose/runtime/ProvidableCompositionLocal;)Ljava/lang/Object;
                move-result-object v$a
                check-cast v$a, Landroid/content/Context;
                invoke-virtual {v$a}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;
                move-result-object v$a
                instance-of v$b, v$a, $APPLICATION
                if-eqz v$b, :stock_theme
                check-cast v$a, $APPLICATION
                invoke-virtual {v$a}, $APPLICATION->getComponents()$COMPONENTS
                move-result-object v$a
                invoke-virtual {v$a}, $COMPONENTS->getSettings()$SETTINGS
                move-result-object v$a
                invoke-virtual {v$a}, $SETTINGS->getShouldUseOledTheme()Z
                move-result v$a
                if-eqz v$a, :stock_theme
                const-class v$a, $THEME
                const-string v$b, "Oled"
                invoke-static {v$a, v$b}, Ljava/lang/Enum;->valueOf(Ljava/lang/Class;Ljava/lang/String;)Ljava/lang/Enum;
                move-result-object v$themeRegister
                check-cast v$themeRegister, $THEME
            """,
            ExternalLabel("stock_theme", render.implementation!!.instructions[ordinal]),
        )

        // The home Scaffold is transparent; the plain/Default wallpaper draws no bitmap, so
        // the stock Android window shows through as dark Gray75 (#1d1b1f) even when Compose
        // correctly chooses OLED. Color only this screen's underlay. Custom/gradient wallpapers
        // are drawn on top and receive no patch. No app, browser-page or other Activity changes.
        val home = concreteMethod(HOME_FRAGMENT, "onCreateView", listOf(
            "Landroid/view/LayoutInflater;", "Landroid/view/ViewGroup;", "Landroid/os/Bundle;",
        ))
        val homeCode = home.insns()
        val homeReturn = homeCode.indices.singleOrNull { homeCode[it].opcode == Opcode.RETURN_OBJECT }
            ?: throw PatchException("Firefox homepage root return changed")
        val root = (homeCode[homeReturn] as OneRegisterInstruction).registerA
        if (home.returnType != VIEW || root !in 2..15 ||
            (home.implementation?.registerCount ?: 0) < 6 ||
            homeCode.none { it.opcode == Opcode.NEW_INSTANCE && it.typeRef() ==
                "Lorg/mozilla/fenix/browser/SwipeGestureLayout;" } ||
            homeCode.none { it.methodRef()?.smali() ==
                "$HOME_ACTIVITY->getBrowsingModeManager()$MODE_MANAGER" })
            throw PatchException("Firefox homepage root view changed")
        home.addInstructionsAtControlFlowLabelChecked(homeReturn, """
            invoke-virtual {v$root}, $VIEW->getContext()Landroid/content/Context;
            move-result-object v0
            instance-of v1, v0, $HOME_ACTIVITY
            if-eqz v1, :return_home
            check-cast v0, $HOME_ACTIVITY
            invoke-virtual {v0}, $HOME_ACTIVITY->getBrowsingModeManager()$MODE_MANAGER
            move-result-object v1
            invoke-interface {v1}, $MODE_MANAGER->getMode()$MODE
            move-result-object v1
            sget-object v0, $MODE->Normal:$MODE
            if-ne v0, v1, :return_home
            invoke-virtual {v$root}, $VIEW->getContext()Landroid/content/Context;
            move-result-object v0
            invoke-static {v0}, Lorg/mozilla/fenix/ext/ContextKt;->getApplication(Landroid/content/Context;)$APPLICATION
            move-result-object v0
            invoke-virtual {v0}, $APPLICATION->getComponents()$COMPONENTS
            move-result-object v0
            invoke-virtual {v0}, $COMPONENTS->getSettings()$SETTINGS
            move-result-object v0
            invoke-virtual {v0}, $SETTINGS->getShouldUseOledTheme()Z
            move-result v0
            if-eqz v0, :return_home
            const v0, -0x1000000
            invoke-virtual {v$root, v0}, $VIEW->setBackgroundColor(I)V
            :return_home
            nop
        """)
    }
}
