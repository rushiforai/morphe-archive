package app.bin0culars.patches.reddit.layout.glassnav

import app.bin0culars.patches.reddit.misc.settings.BinocularsModsChoice
import app.bin0culars.patches.reddit.misc.settings.BinocularsModsGroup.NAV_LOOK
import app.bin0culars.patches.reddit.misc.settings.BinocularsModsGroup.NAV_SEARCH_TABS
import app.bin0culars.patches.reddit.misc.settings.BinocularsModsGroup.NAV_SIZE
import app.bin0culars.patches.reddit.misc.settings.BinocularsModsSection.NAVIGATION
import app.bin0culars.patches.reddit.misc.settings.BinocularsModsSetting
import app.bin0culars.patches.reddit.misc.settings.BinocularsModsSlider
import app.bin0culars.patches.reddit.misc.settings.addBinocularsModsSetting
import app.bin0culars.patches.reddit.misc.settings.addBinocularsModsString
import app.bin0culars.patches.reddit.misc.settings.binocularsModsSettingsPatch
import app.bin0culars.patches.reddit.shared.Constants.COMPATIBILITY_REDDIT
import app.bin0culars.patches.reddit.shared.PatchCategory
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.registersUsed
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

@Suppress("unused")
val glassNavigationPatch =
    patch(
        name = "Customize navigation bar",
        description = "Restyles the bottom navigation bar (the side rail on tablets): floating glass, solid or ready-made templates, " +
            "plus a search button and Home tabs in the top bar. Turn it on in Settings → bin0culars mods → Navigation bar.",
        default = true,
    ) {
        compatibleWith(COMPATIBILITY_REDDIT)
        category(PatchCategory.NAVIGATION)
        dependsOn(binocularsModsSettingsPatch)
        extendWith("extensions/extension.mpe")

        execute {
            addBinocularsModsSetting(
                BinocularsModsSetting(
                    key = "glass_navigation_template",
                    section = NAVIGATION,
                    title = "Template",
                    summary = "Sets everything below to a ready-made look. " +
                        "Change any of them afterwards and this switches to Custom.",
                    aiHint = "Apply a one-tap visual preset like iOS Liquid Glass or Material 3",
                    choices = listOf(
                        BinocularsModsChoice("custom", "Custom"),
                        BinocularsModsChoice("reddit", "Reddit default"),
                        BinocularsModsChoice("ios", "iOS Liquid Glass"),
                        BinocularsModsChoice("material", "Material 3"),
                        BinocularsModsChoice("oneui", "One UI"),
                        BinocularsModsChoice("coloros", "ColorOS"),
                        BinocularsModsChoice("harmonyos", "HarmonyOS"),
                        BinocularsModsChoice("mine", "My template"),
                    ),
                    defaultChoice = "custom",
                ),
            )
            addBinocularsModsString("bin0culars_glass_navigation_template_save", "Save as My template")
            addBinocularsModsString("bin0culars_glass_navigation_template_remove", "Remove My template")
            addBinocularsModsString("bin0culars_glass_navigation_template_saved", "Saved as My template")
            addBinocularsModsString("bin0culars_glass_navigation_template_removed", "My template removed")
            addBinocularsModsSetting(
                BinocularsModsSetting(
                    key = "glass_navigation",
                    section = NAVIGATION,
                    title = "Custom bar style",
                    summary = "Floating bar with the feed scrolling underneath it. " +
                        "On tablets the side rail gets the same look. " +
                        "To stop it hiding while you scroll, turn on Keep bar visible while scrolling.",
                    aiHint = "Turn the bottom bar into a floating glass pill with customizable looks",
                    default = false,
                ),
            )
            addBinocularsModsSetting(
                BinocularsModsSetting(
                    key = "glass_navigation_tint",
                    section = NAVIGATION,
                    parentKey = "glass_navigation",
                    title = "Colour",
                    summary = "Auto follows Reddit's light or dark theme.",
                    aiHint = "Force the bottom pill background to stay bright or dark",
                    choices = listOf(
                        BinocularsModsChoice("auto", "Auto"),
                        BinocularsModsChoice("light", "Light"),
                        BinocularsModsChoice("dark", "Dark"),
                    ),
                    defaultChoice = "auto",
                    group = NAV_LOOK,
                ),
            )
            addBinocularsModsSetting(
                BinocularsModsSetting(
                    key = "glass_navigation_style",
                    section = NAVIGATION,
                    parentKey = "glass_navigation",
                    title = "Effect",
                    summary = "Tinted is a plain see-through colour. Frosted blurs what's behind the bar and adds a light edge (Android 14 and newer; older versions use Tinted).",
                    aiHint = "Switch between plain translucent tint and blurred frosted glass",
                    choices = listOf(
                        BinocularsModsChoice("tinted", "Tinted"),
                        BinocularsModsChoice("frosted", "Frosted"),
                    ),
                    defaultChoice = "tinted",
                    group = NAV_LOOK,
                ),
            )
            addBinocularsModsSetting(
                BinocularsModsSetting(
                    key = "glass_navigation_blur",
                    section = NAVIGATION,
                    parentKey = "glass_navigation",
                    title = "Blur",
                    summary = "Frosted only. How strongly the bar blurs what's behind it.",
                    aiHint = "How hazy or smeared the content looks behind frosted glass",
                    slider = BinocularsModsSlider(
                        min = 0,
                        max = 100,
                        step = 10,
                        unit = "%",
                        default = 60,
                    ),
                    group = NAV_LOOK,
                ),
            )
            addBinocularsModsSetting(
                BinocularsModsSetting(
                    key = "glass_navigation_shine",
                    section = NAVIGATION,
                    parentKey = "glass_navigation",
                    title = "Shine",
                    summary = "Light catching the edge of the glass, brighter at the corners, with a soft glow along the top. 0 turns it off.",
                    aiHint = "How bright the specular rim highlight shines around the pill border",
                    slider = BinocularsModsSlider(
                        min = 0,
                        max = 100,
                        step = 10,
                        unit = "%",
                        default = 0,
                    ),
                    group = NAV_LOOK,
                ),
            )
            addBinocularsModsSetting(
                BinocularsModsSetting(
                    key = "glass_navigation_readability",
                    section = NAVIGATION,
                    parentKey = "glass_navigation",
                    title = "Readability",
                    summary = "Frosted only. Evens out very bright or very dark content behind the glass so icons and labels stay clear.",
                    aiHint = "How much harsh background contrast is softened so tab icons stay legible",
                    slider = BinocularsModsSlider(
                        min = 0,
                        max = 100,
                        step = 10,
                        unit = "%",
                        default = 0,
                    ),
                    group = NAV_LOOK,
                ),
            )
            addBinocularsModsSetting(
                BinocularsModsSetting(
                    key = "glass_navigation_grain",
                    section = NAVIGATION,
                    parentKey = "glass_navigation",
                    title = "Grain",
                    summary = "Fine grain over the glass, like frosted acrylic. Also hides colour banding in strong blur.",
                    aiHint = "How much subtle matte noise texture sits over the translucent surface",
                    slider = BinocularsModsSlider(
                        min = 0,
                        max = 100,
                        step = 10,
                        unit = "%",
                        default = 0,
                    ),
                    group = NAV_LOOK,
                ),
            )
            addBinocularsModsSetting(
                BinocularsModsSetting(
                    key = "glass_navigation_refraction",
                    section = NAVIGATION,
                    parentKey = "glass_navigation",
                    title = "Refraction",
                    summary = "Frosted only. The glass bends what's behind its edges like a lens. 0 turns it off.",
                    aiHint = "How strongly the curved border warps and magnifies pixels underneath",
                    slider = BinocularsModsSlider(
                        min = 0,
                        max = 100,
                        step = 10,
                        unit = "%",
                        default = 0,
                    ),
                    group = NAV_LOOK,
                ),
            )
            addBinocularsModsSetting(
                BinocularsModsSetting(
                    key = "glass_navigation_sliding_pill",
                    section = NAVIGATION,
                    parentKey = "glass_navigation",
                    title = "Sliding selection",
                    summary = "The selected-tab highlight slides to the new tab. Phone bar only.",
                    aiHint = "Animate the active tab indicator gliding smoothly when switching screens",
                    default = false,
                    group = NAV_LOOK,
                ),
            )
            addBinocularsModsSetting(
                BinocularsModsSetting(
                    key = "glass_navigation_strength",
                    section = NAVIGATION,
                    parentKey = "glass_navigation",
                    title = "Contrast",
                    summary = "How clearly the bar stands out from the page. " +
                        "Balanced adds a thin outline and a soft shadow; Solid makes the bar more opaque too.",
                    aiHint = "Pick how visible the pill border, drop shadow and backing are",
                    choices = listOf(
                        BinocularsModsChoice("clear", "Clear"),
                        BinocularsModsChoice("balanced", "Balanced"),
                        BinocularsModsChoice("solid", "Solid"),
                    ),
                    defaultChoice = "balanced",
                    group = NAV_LOOK,
                ),
            )
            addBinocularsModsSetting(
                BinocularsModsSetting(
                    key = "glass_navigation_opacity_percent",
                    section = NAVIGATION,
                    parentKey = "glass_navigation",
                    title = "Opacity",
                    summary = "How solid the bar is. Lower shows more of the page behind it.",
                    aiHint = "How see-through or solid the bottom pill background appears",
                    slider = BinocularsModsSlider(
                        min = 0,
                        max = 100,
                        step = 5,
                        unit = "%",
                        default = 70,
                    ),
                    group = NAV_LOOK,
                ),
            )
            addBinocularsModsSetting(
                BinocularsModsSetting(
                    key = "glass_navigation_round",
                    section = NAVIGATION,
                    parentKey = "glass_navigation",
                    title = "Round ends",
                    summary = "Fully round ends. Off gives the bar softly rounded corners.",
                    aiHint = "Shape the floating bar as a full capsule or a rounded rectangle",
                    default = true,
                    group = NAV_LOOK,
                ),
            )
            addBinocularsModsSetting(
                BinocularsModsSetting(
                    key = "glass_navigation_label_mode",
                    section = NAVIGATION,
                    parentKey = "glass_navigation",
                    title = "Labels",
                    summary = "Which tabs show their name. Selected only shows it under the open tab, Selected, beside icon puts it next to the icon in a wider tab. Lower Height for a slimmer bar.",
                    aiHint = "Show or hide text captions under or beside bottom icons",
                    choices = listOf(
                        BinocularsModsChoice("always", "Always"),
                        BinocularsModsChoice("selected", "Selected only"),
                        BinocularsModsChoice("selected_inline", "Selected, beside icon"),
                        BinocularsModsChoice("never", "Never"),
                    ),
                    defaultChoice = "always",
                    group = NAV_LOOK,
                ),
            )
            addBinocularsModsSetting(
                BinocularsModsSetting(
                    key = "glass_navigation_height",
                    section = NAVIGATION,
                    parentKey = "glass_navigation",
                    title = "Height",
                    summary = "Phone only. Makes the bar taller or shorter around the buttons.",
                    aiHint = "How thick or slim the floating bottom bar looks vertically",
                    slider = BinocularsModsSlider(
                        min = 70,
                        max = 150,
                        step = 5,
                        unit = "%",
                        default = 100,
                    ),
                    group = NAV_SIZE,
                ),
            )
            addBinocularsModsSetting(
                BinocularsModsSetting(
                    key = "glass_navigation_width",
                    section = NAVIGATION,
                    parentKey = "glass_navigation",
                    title = "Width",
                    summary = "Phone only. Narrows the bar and its buttons towards the middle of the screen.",
                    aiHint = "How wide the floating bottom bar stretches horizontally across phones",
                    slider = BinocularsModsSlider(
                        min = 50,
                        max = 100,
                        step = 5,
                        unit = "%",
                        default = 100,
                    ),
                    group = NAV_SIZE,
                ),
            )
            addBinocularsModsSetting(
                BinocularsModsSetting(
                    key = "glass_navigation_lift_dp",
                    section = NAVIGATION,
                    parentKey = "glass_navigation",
                    title = "Distance from bottom",
                    summary = "Phone only. Lifts the bar up from the bottom edge of the screen.",
                    aiHint = "How high the floating pill hovers above the lower screen edge",
                    slider = BinocularsModsSlider(
                        min = 0,
                        max = 32,
                        step = 4,
                        unit = "dp",
                        default = 0,
                    ),
                    group = NAV_SIZE,
                ),
            )
            addBinocularsModsSetting(
                BinocularsModsSetting(
                    key = "glass_navigation_search",
                    section = NAVIGATION,
                    parentKey = "glass_navigation",
                    title = "Search button and Home tabs",
                    summary = "Moves search into a round button next to the bar (under the side rail on tablets) and the Home tabs into the top bar. " +
                        "The menu and avatar float as small circles over the feed. " +
                        "To put Search inside the bar instead, add it in Edit navigation bar.",
                    aiHint = "Float a circular magnifying glass button beside the bar and dock tabs above",
                    default = false,
                    group = NAV_SEARCH_TABS,
                ),
            )
            addBinocularsModsSetting(
                BinocularsModsSetting(
                    key = "glass_navigation_search_side",
                    section = NAVIGATION,
                    parentKey = "glass_navigation_search",
                    title = "Search button side",
                    summary = "Which side of the bar the round search button sits on. Phones only; on tablets it stays under the side rail.",
                    aiHint = "Put the floating search button on the left or right of the navigation bar",
                    choices = listOf(
                        BinocularsModsChoice("right", "Right"),
                        BinocularsModsChoice("left", "Left"),
                    ),
                    defaultChoice = "right",
                    group = NAV_SEARCH_TABS,
                ),
            )

            val bottomNavBarMethod = BottomNavBarFingerprint.method
            val bottomNavIndex = BottomNavBarFingerprint.instructionMatches.first().index

            val (drawBehindIndex, drawBehindRef) = findDrawBehind(bottomNavBarMethod, bottomNavIndex)
            val drawBehindInst = bottomNavBarMethod.instructions[drawBehindIndex]
            val vF = (drawBehindInst as? FiveRegisterInstruction)?.registerD
                ?: drawBehindInst.registersUsed.getOrNull(1)
                    .orThrow("Could not find 2nd argument of drawBehind")

            val (surfaceIndex, surfaceInst) = findSurfaceCall(bottomNavBarMethod, bottomNavIndex)
            val vElevation = surfaceInst.startRegister + 2
            val rColor = surfaceInst.startRegister + 3
            val rColorHigh = surfaceInst.startRegister + 4

            val lambdaType = findLambdaClassType(bottomNavBarMethod, drawBehindIndex, vF)
            val scopeRefs = findScopeRefs(lambdaType)

            val paddingRef = findPaddingRef()
            fillPlaceholders(scopeRefs, paddingRef)

            val themeRefs = findThemeRefs(bottomNavBarMethod, surfaceIndex)

            hookBarSurface(
                bottomNavBarMethod,
                surfaceIndex,
                vElevation,
                rColor,
                rColorHigh,
            )
            hookBarModifier(bottomNavBarMethod, bottomNavIndex)
            hookBarRowHeight(BottomNavRowHeightFingerprint, 1)
            hookNavRowModifier(BottomNavRowHeightFingerprint)
            hookBarRowHeight(BottomNavBarHeightFingerprint, 0)
            hookBarDraw(
                bottomNavBarMethod,
                drawBehindIndex,
                vF,
            )

            hookSideNavRail(SideNavRailFingerprint.method, drawBehindRef.toSmali(), themeRefs)

            hookNavScreenContentState()

            hookBottomNavBackdrop()

            hookBottomNavStrip(themeRefs)

            hookGlassBlur(drawBehindRef)

            hookNavLabels()

            hookNavPill()

            hookNavInlineLabel()

            hookGlassSearch()
        }
    }

private fun findWidthIndex(method: MutableMethod, literalIndex: Int): Int =
    ((literalIndex + 1) until method.instructions.size).firstOrNull { i ->
        val inst = method.instructions[i]
        val isStatic = inst.opcode == Opcode.INVOKE_STATIC
        val ref = (inst as? ReferenceInstruction)?.reference as? MethodReference
        isStatic && ref != null && isObjectReturningCall(ref, "F")
    }.orThrow("Could not find width instruction after literal")

private fun getTargetRegister(
    instruction: Instruction?,
    expectedOpcode: Opcode,
    description: String,
): Int {
    val inst = instruction.orThrow("Missing $description instruction")
    if (inst.opcode != expectedOpcode) {
        throw PatchException("Expected $expectedOpcode for $description, found ${inst.opcode}")
    }
    return (inst as? OneRegisterInstruction)?.registerA
        .orThrow("Could not read register from $description")
}

private fun hookBarSurface(
    method: MutableMethod,
    surfaceIndex: Int,
    vElevation: Int,
    rColor: Int,
    rColorHigh: Int,
) {
    val barElevationSmali = if (vElevation > 15) {
        """
            invoke-static/range { v$vElevation .. v$vElevation }, $EXTENSION_CLASS->barElevation(F)F
            move-result v$vElevation
        """.trimIndent()
    } else {
        """
            invoke-static { v$vElevation }, $EXTENSION_CLASS->barElevation(F)F
            move-result v$vElevation
        """.trimIndent()
    }

    val barColorSmali = if (rColor > 15 || rColorHigh > 15) {
        """
            invoke-static/range { v$rColor .. v$rColorHigh }, $EXTENSION_CLASS->barColor(J)J
            move-result-wide v$rColor
        """.trimIndent()
    } else {
        """
            invoke-static { v$rColor, v$rColorHigh }, $EXTENSION_CLASS->barColor(J)J
            move-result-wide v$rColor
        """.trimIndent()
    }

    val surfaceSmali = """
        $barElevationSmali
        $barColorSmali
    """.trimIndent()
    method.addInstructions(surfaceIndex, surfaceSmali)
}

private fun hookBarDraw(
    method: MutableMethod,
    drawBehindIndex: Int,
    vF: Int,
) {
    val barDrawSmali = if (vF > 15) {
        """
            invoke-static/range { v$vF .. v$vF }, $EXTENSION_CLASS->barDraw(Lkotlin/jvm/functions/Function1;)Lkotlin/jvm/functions/Function1;
            move-result-object v$vF
        """.trimIndent()
    } else {
        """
            invoke-static { v$vF }, $EXTENSION_CLASS->barDraw(Lkotlin/jvm/functions/Function1;)Lkotlin/jvm/functions/Function1;
            move-result-object v$vF
        """.trimIndent()
    }
    method.addInstructions(drawBehindIndex, barDrawSmali)
}

private fun isRailBoxCall(inst: Instruction, composerType: String): Boolean {
    val params = ((inst as? ReferenceInstruction)?.reference as? MethodReference)?.parameterTypes
    return inst.opcode == Opcode.INVOKE_STATIC_RANGE &&
        params != null && params.size == 7 &&
        params[4].toString() == composerType &&
        params[5].toString() == "I" && params[6].toString() == "I"
}

private fun findRailBoxCall(
    method: MutableMethod,
    widthIndex: Int,
    composerType: String,
): Pair<Int, RegisterRangeInstruction> {
    val idx = ((widthIndex + 1) until method.instructions.size).firstOrNull { i ->
        isRailBoxCall(method.instructions[i], composerType)
    }.orThrow("Could not find Box INVOKE_STATIC_RANGE after widthIndex")
    val inst = (method.instructions[idx] as? RegisterRangeInstruction)
        .orThrow("Box call at $idx is not RegisterRangeInstruction")
    return idx to inst
}

private fun verifyRailScratchRegisters(
    method: MutableMethod,
    boxCallIndex: Int,
    b: Int,
) {
    val checkStart = maxOf(0, boxCallIndex - 12)
    val preBoxInstructions = method.instructions.subList(checkStart, boxCallIndex)
    val writtenRegisters = preBoxInstructions
        .filter { it is OneRegisterInstruction && it.opcode.setsRegister() }
        .map { (it as OneRegisterInstruction).registerA }
        .toSet()

    val hasB1 = b + 1 in writtenRegisters
    val hasB2 = b + 2 in writtenRegisters
    val hasB3 = b + 3 in writtenRegisters
    if (!hasB1 || !hasB2 || !hasB3) {
        throw PatchException(
            "Registers ${b + 1}, ${b + 2}, or ${b + 3} not written in 12 instructions before Box call",
        )
    }
}

private fun hookSideNavRail(
    method: MutableMethod,
    drawBehindRefStr: String,
    themeRefs: ThemeRefs,
) {
    val literalIndex = SideNavRailFingerprint.instructionMatches.first().index
    val widthIndex = findWidthIndex(method, literalIndex)
    val vM = getTargetRegister(
        method.instructions.getOrNull(widthIndex + 1),
        Opcode.MOVE_RESULT_OBJECT,
        "width move-result",
    )
    val vT = getTargetRegister(
        method.instructions.getOrNull(widthIndex + 2),
        Opcode.SGET_OBJECT,
        "scratch sget",
    )

    val composerType = method.parameterTypes[5].toString()
    val (boxCallIndex, boxCallInst) = findRailBoxCall(method, widthIndex, composerType)
    val b = boxCallInst.startRegister
    verifyRailScratchRegisters(method, boxCallIndex, b)

    val railSmali = """
        invoke-static/range { p1 .. p1 }, $EXTENSION_CLASS->railTabs(Ljava/lang/Object;)V
        invoke-static { }, $EXTENSION_CLASS->railDraw()Lkotlin/jvm/functions/Function1;
        move-result-object v$vT
        invoke-static { v$vM, v$vT }, $drawBehindRefStr
        move-result-object v$vM
        sget-object v${b + 1}, ${themeRefs.localFieldRef}
        invoke-virtual { v${b + 4}, v${b + 1} }, ${themeRefs.composerGetRef}
        move-result-object v${b + 1}
        check-cast v${b + 1}, ${themeRefs.themeType}
        iget-object v${b + 1}, v${b + 1}, ${themeRefs.colorsFieldRef}
        invoke-virtual { v${b + 1} }, ${themeRefs.bgColorRef}
        move-result-wide v${b + 2}
        invoke-static { v${b + 2}, v${b + 3} }, $EXTENSION_CLASS->railThemeColor(J)V
    """.trimIndent()

    method.addInstructions(widthIndex + 2, railSmali)
}

private fun hookNavScreenContentState() {
    val stateClass = NavScreenContentStateToStringFingerprint.classDefOrNull ?: return
    val constructorMethod = stateClass.methods.firstOrNull { it.isNavScreenContentStateInit() }
        .orThrow("Could not find NavScreenContentState constructor")
    val smali = """
        invoke-static { p2 }, $EXTENSION_CLASS->padContentForBottomNav(Z)Z
        move-result p2
    """.trimIndent()
    constructorMethod.addInstructions(0, smali)
}

private fun hookBottomNavBackdrop() {
    val (method, bgIndex) = findBottomNavBackdrop()
    val bgInst = method.instructions[bgIndex] as? FiveRegisterInstruction
        ?: throw PatchException("Backdrop instruction at $bgIndex is not FiveRegisterInstruction")
    val vD = bgInst.registerD
    val vE = bgInst.registerE

    val smali = if (vD > 15 || vE > 15) {
        """
            invoke-static/range { v$vD .. v$vE }, $EXTENSION_CLASS->barBackdrop(J)J
            move-result-wide v$vD
        """.trimIndent()
    } else {
        """
            invoke-static { v$vD, v$vE }, $EXTENSION_CLASS->barBackdrop(J)J
            move-result-wide v$vD
        """.trimIndent()
    }
    method.addInstructions(bgIndex, smali)
}
