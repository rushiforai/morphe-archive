package app.bin0culars.patches.reddit.layout.feedcards

import app.bin0culars.patches.reddit.layout.autoscroll.MainActivityResumeFingerprint
import app.bin0culars.patches.reddit.layout.glassnav.fillBridge
import app.bin0culars.patches.reddit.layout.glassnav.toSmali
import app.bin0culars.patches.reddit.misc.settings.BinocularsModsGroup.FEED_LAYOUT
import app.bin0culars.patches.reddit.misc.settings.BinocularsModsSection.FEED
import app.bin0culars.patches.reddit.misc.settings.BinocularsModsSetting
import app.bin0culars.patches.reddit.misc.settings.BinocularsModsSlider
import app.bin0culars.patches.reddit.misc.settings.addBinocularsModsSetting
import app.bin0culars.patches.reddit.misc.settings.binocularsModsSettingsPatch
import app.bin0culars.patches.reddit.shared.Constants.COMPATIBILITY_REDDIT
import app.bin0culars.patches.reddit.shared.PatchCategory
import app.morphe.patcher.Match
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.registersUsed
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

@Suppress("unused")
val feedCardsPatch = patch(
    name = "Rounded post cards",
    description = "Adds an option to show feed posts as rounded cards with space between them.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_REDDIT)
    category(PatchCategory.FEED)
    dependsOn(binocularsModsSettingsPatch)
    extendWith("extensions/extension.mpe")

    execute {
        addFeedCardsSettings()
        hookPostUnit()
        hookDivider()
        hookBridges()
        hookStackBridges()
        hookStackBlurBridges()
        hookFeedSpacing()
        MainActivityResumeFingerprint.method.addInstructions(
            0,
            "invoke-static { p0 }, $EXTENSION_CLASS->onActivityResumed(Landroid/app/Activity;)V",
        )
    }
}

private fun addFeedCardsSettings() {
    addBinocularsModsSetting(
        BinocularsModsSetting(
            key = "feed_cards",
            section = FEED,
            group = FEED_LAYOUT,
            title = "Rounded post cards",
            summary = "Shows each post as a rounded card with a little space around it.",
            aiHint = "Turn feed posts into separate rounded cards instead of a flat list with divider lines",
            default = false,
            restartRequired = true,
        ),
    )
    addBinocularsModsSetting(
        BinocularsModsSetting(
            key = "feed_cards_corner",
            section = FEED,
            group = FEED_LAYOUT,
            parentKey = "feed_cards",
            title = "Corner roundness",
            summary = "How round the card corners are. 0 gives square cards.",
            aiHint = "How rounded the corners of feed post cards appear",
            slider = BinocularsModsSlider(min = 0, max = 28, step = 2, unit = "dp", default = 16),
            restartRequired = true,
        ),
    )
    addBinocularsModsSetting(
        BinocularsModsSetting(
            key = "feed_cards_spacing",
            section = FEED,
            group = FEED_LAYOUT,
            parentKey = "feed_cards",
            title = "Card spacing",
            summary = "Space around each card.",
            aiHint = "Margin and gap around each feed post card",
            slider = BinocularsModsSlider(min = 0, max = 16, step = 2, unit = "dp", default = 8),
            restartRequired = true,
        ),
    )
    addStackedCardsSettings()
}

private fun addStackedCardsSettings() {
    addBinocularsModsSetting(
        BinocularsModsSetting(
            key = "feed_cards_stacked",
            section = FEED,
            group = FEED_LAYOUT,
            parentKey = "feed_cards",
            title = "Stacked cards",
            summary = "Each card slides a little over the one above it with a soft shadow, " +
                "and shrinks slightly as it scrolls away.",
            aiHint = "Overlap feed post cards like a stack, with a shadow and a shrink effect when scrolling",
            default = false,
            restartRequired = true,
        ),
    )
    addBinocularsModsSetting(
        BinocularsModsSetting(
            key = "feed_cards_stack_count",
            section = FEED,
            group = FEED_LAYOUT,
            parentKey = "feed_cards_stacked",
            title = "Cards in the stack",
            summary = "How many upcoming posts pile up above the bottom bar.",
            aiHint = "Number of upcoming post cards shown in the stacked-cards deck at the bottom of the feed",
            slider = BinocularsModsSlider(min = 1, max = 5, step = 1, unit = "", default = 3),
            restartRequired = true,
        ),
    )
    addBinocularsModsSetting(
        BinocularsModsSetting(
            key = "feed_cards_stack_dim",
            section = FEED,
            group = FEED_LAYOUT,
            parentKey = "feed_cards_stacked",
            title = "Stack dimming",
            summary = "How much cards in the stack fade into the background. 0 turns it off.",
            aiHint = "Fade or dim the upcoming post cards in the stacked-cards deck so the post in view stands out",
            slider = BinocularsModsSlider(min = 0, max = 80, step = 5, unit = "%", default = 40),
            restartRequired = true,
        ),
    )
    addBinocularsModsSetting(
        BinocularsModsSetting(
            key = "feed_cards_stack_blur",
            section = FEED,
            group = FEED_LAYOUT,
            parentKey = "feed_cards_stacked",
            title = "Stack blur",
            summary = "How much cards in the stack are blurred. 0 turns it off. Needs Android 12 or newer.",
            aiHint = "Blur the upcoming post cards in the stacked-cards deck so the post in view stands out",
            slider = BinocularsModsSlider(min = 0, max = 8, step = 1, unit = "dp", default = 0),
            restartRequired = true,
        ),
    )
}

private fun hookPostUnit() {
    val matches = FeedPostUnitFingerprint.matchAll()
    if (matches.isEmpty()) {
        throw PatchException("FeedPostUnitFingerprint did not match any methods.")
    }
    matches.forEach(::hookPostUnitMatch)
}

private fun hookPostUnitMatch(match: Match) {
    val method = match.method
    val bgMatch = match.instructionMatches[1]
    val wtjMatch = match.instructionMatches[2]
    val i1 = wtjMatch.index
    val i2 = bgMatch.index
    if (i1 >= i2) {
        throw PatchException("Expected outer modifier call before background call in FeedPostUnitFingerprint")
    }

    val bgRef = bgMatch.methodReference
    val modifierType = bgRef.parameterTypes[0].toString()
    val shapeType = bgRef.parameterTypes[2].toString()
    val returnType = bgRef.returnType

    val outerModReg = wtjMatch.instruction.registersUsed.last()
    val bgRegs = bgMatch.instruction.registersUsed
    val colorLowReg = bgRegs[1]
    val shapeReg = bgRegs[3]

    val moveResultIdx = i2 + 1
    val moveResultInst = method.instructions.getOrNull(moveResultIdx)
    if (moveResultInst?.opcode != Opcode.MOVE_RESULT_OBJECT) {
        throw PatchException("Expected move-result-object after background call")
    }
    val cardModReg = (moveResultInst as OneRegisterInstruction).registerA

    // Insert from highest index down so earlier indices remain valid.
    insertClip(method, moveResultIdx + 1, cardModReg, returnType)
    insertShapeAndColor(method, i2, shapeReg, shapeType, colorLowReg)
    insertOuterModifier(method, i1, outerModReg, modifierType)
}

private fun insertClip(method: MutableMethod, index: Int, reg: Int, type: String) {
    method.addInstructions(
        index,
        """
            invoke-static/range { v$reg .. v$reg }, $EXTENSION_CLASS->clipCard(Ljava/lang/Object;)Ljava/lang/Object;
            move-result-object v$reg
            check-cast v$reg, $type
        """.trimIndent(),
    )
}

private fun insertShapeAndColor(
    method: MutableMethod,
    index: Int,
    shapeReg: Int,
    shapeType: String,
    colorLowReg: Int,
) {
    method.addInstructions(
        index,
        """
            invoke-static/range { v$shapeReg .. v$shapeReg }, $EXTENSION_CLASS->cardShape(Ljava/lang/Object;)Ljava/lang/Object;
            move-result-object v$shapeReg
            check-cast v$shapeReg, $shapeType
            invoke-static/range { v$colorLowReg .. v${colorLowReg + 1} }, $EXTENSION_CLASS->cardColor(J)J
            move-result-wide v$colorLowReg
        """.trimIndent(),
    )
}

private fun insertOuterModifier(method: MutableMethod, index: Int, reg: Int, type: String) {
    method.addInstructions(
        index,
        """
            invoke-static/range { v$reg .. v$reg }, $EXTENSION_CLASS->outerModifier(Ljava/lang/Object;)Ljava/lang/Object;
            move-result-object v$reg
            check-cast v$reg, $type
        """.trimIndent(),
    )
}

private fun hookDivider() {
    val method = FeedDividerFingerprint.method
    val impl = method.implementation
        ?: throw PatchException("FeedDividerFingerprint method has no implementation")
    val paramRegs = method.parameterTypes.sumOf {
        if (it.toString() == "J" || it.toString() == "D") 2 else 1
    }
    val locals = impl.registerCount - paramRegs
    if (locals < 1) {
        throw PatchException("Divider method has no free register")
    }
    val show = method.getInstruction(0)
    method.addInstructionsWithLabels(
        0,
        """
            invoke-static {}, $EXTENSION_CLASS->hideDivider()Z
            move-result v0
            if-eqz v0, :show
            return-void
        """.trimIndent(),
        ExternalLabel("show", show),
    )
}

private fun hookBridges() {
    val lambdaMatch = FeedItemLambdaFingerprint.match()
    val shapeRef = lambdaMatch.instructionMatches[0].methodReference
    val clipRef = lambdaMatch.instructionMatches[2].methodReference
    val paddingRef = PaddingHelperFingerprint.method
    val paddingSmali =
        "${paddingRef.definingClass}->${paddingRef.name}(${paddingRef.parameterTypes.joinToString("")})${paddingRef.returnType}"

    fillBridge(
        "roundedShape",
        """
            invoke-static { p0, p0, p0, p0, p1 }, ${shapeRef.toSmali()}
            move-result-object p0
            return-object p0
        """,
        extensionClass = EXTENSION_CLASS,
    )
    fillBridge(
        "clip",
        """
            check-cast p0, ${clipRef.parameterTypes[0]}
            check-cast p1, ${clipRef.parameterTypes[1]}
            invoke-static { p0, p1 }, ${clipRef.toSmali()}
            move-result-object p0
            return-object p0
        """,
        extensionClass = EXTENSION_CLASS,
    )
    fillBridge(
        "padding",
        """
            check-cast p0, ${paddingRef.parameterTypes[0]}
            invoke-static { p0, p1, p2 }, $paddingSmali
            move-result-object p0
            return-object p0
        """,
        extensionClass = EXTENSION_CLASS,
    )
}
