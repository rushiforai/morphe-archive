package app.bin0culars.patches.reddit.layout.tabletgrid

import app.bin0culars.patches.reddit.misc.settings.BinocularsModsChoice
import app.bin0culars.patches.reddit.misc.settings.BinocularsModsGroup.FEED_LAYOUT
import app.bin0culars.patches.reddit.misc.settings.BinocularsModsSection
import app.bin0culars.patches.reddit.misc.settings.BinocularsModsSection.FEED
import app.bin0culars.patches.reddit.misc.settings.BinocularsModsSetting
import app.bin0culars.patches.reddit.misc.settings.addBinocularsModsSetting
import app.bin0culars.patches.reddit.misc.settings.binocularsModsSettingsPatch
import app.bin0culars.patches.reddit.shared.Constants.COMPATIBILITY_REDDIT
import app.bin0culars.patches.reddit.shared.PatchCategory
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val EXTENSION_CLASS = "Lapp/bin0culars/extension/reddit/TabletGridFeedPatch;"

private fun fillBridge(name: String, smali: String) {
    Fingerprint(definingClass = EXTENSION_CLASS, name = name).method.addInstructions(0, smali)
}

private fun paramRegisterWidth(type: String): Int =
    if (type == "J" || type == "D") 2 else 1

@Suppress("unused")
val tabletGridFeedPatch =
    patch(
        name = "Tablet grid feed",
        description = "Shows the feed as a grid with 2 or 3 columns on tablets and other wide screens. Phones are unchanged.",
        default = true,
    ) {
        compatibleWith(COMPATIBILITY_REDDIT)
        category(PatchCategory.FEED)

        dependsOn(binocularsModsSettingsPatch)

        extendWith("extensions/extension.mpe")

        execute {
            addBinocularsModsSetting(
                BinocularsModsSetting(
                    key = "tablet_grid_feed",
                    section = FEED,
                    title = "Tablet grid feed",
                    summary =
                    "Shows Home, Popular and community feeds as a 2–3 column grid on tablets and other wide screens. Phones are unchanged.",
                    aiHint = "Arrange posts in multi-column masonry cards on wide displays instead of one strip",
                    default = true,
                    group = FEED_LAYOUT,
                ),
            )
            addBinocularsModsSetting(
                BinocularsModsSetting(
                    key = "tablet_grid_columns",
                    section = BinocularsModsSection.FEED,
                    title = "Grid columns",
                    summary = "Auto uses 2 columns on smaller tablets and 3 on wider screens.",
                    aiHint = "How many side-by-side post columns appear on wide displays",
                    parentKey = "tablet_grid_feed",
                    choices = listOf(
                        BinocularsModsChoice("auto", "Auto"),
                        BinocularsModsChoice("two", "2 columns"),
                        BinocularsModsChoice("three", "3 columns"),
                    ),
                    defaultChoice = "auto",
                    group = FEED_LAYOUT,
                ),
            )

            val cellsClass = StaggeredCellsFingerprint.classDef
            val calculateCellsMethod =
                cellsClass.methods.firstOrNull { method ->
                    method.returnType == "[I" &&
                        method.parameterTypes.map { it.toString() } == listOf("I", "I")
                } ?: throw PatchException("Could not find (II)[I method in ${cellsClass.type}")

            val implementation =
                calculateCellsMethod.implementation
                    ?: throw PatchException("Method ${calculateCellsMethod.name} has no implementation")
            val p0 = implementation.registerCount - 3
            val p1 = implementation.registerCount - 2

            val matchingIndices = mutableListOf<Pair<Int, Int>>()
            calculateCellsMethod.instructions.forEachIndexed { index, instruction ->
                if (instruction.opcode == Opcode.IGET) {
                    val twoReg = instruction as? TwoRegisterInstruction
                    val fieldRef = (instruction as? ReferenceInstruction)?.reference as? FieldReference
                    val isCountField = fieldRef != null && fieldRef.definingClass == cellsClass.type && fieldRef.type == "I"
                    if (twoReg != null && isCountField && twoReg.registerB == p0) {
                        matchingIndices.add(index to twoReg.registerA)
                    }
                }
            }

            if (matchingIndices.isEmpty()) {
                throw PatchException("Could not find iget vX, p0, ${cellsClass.type}->...:I in ${calculateCellsMethod.name}")
            }

            for ((matchIndex, registerX) in matchingIndices.reversed()) {
                val invokeInstruction =
                    if (registerX > 15 || p1 > 15) {
                        if (registerX == p1 + 1) {
                            "invoke-static/range { p1 .. v$registerX }, $EXTENSION_CLASS->columnsForWidth(II)I"
                        } else {
                            "invoke-static {p1, v$registerX}, $EXTENSION_CLASS->columnsForWidth(II)I"
                        }
                    } else {
                        "invoke-static {p1, v$registerX}, $EXTENSION_CLASS->columnsForWidth(II)I"
                    }

                calculateCellsMethod.addInstructions(
                    matchIndex + 1,
                    """
                        $invokeInstruction
                        move-result v$registerX
                    """,
                )
            }

            val masonryMethod = MasonryFeedFingerprint.method
            val masonryParams = masonryMethod.parameterTypes.map { it.toString() }

            val listParams = ListFeedFingerprint.method.parameterTypes.map { it.toString() }
            val stateIndex = firstParameterIndex(listParams, masonryParams[0])
            val sinkIndex = firstParameterIndex(listParams, masonryParams[1])
            val f1Index = firstParameterIndex(listParams, "Lkotlin/jvm/functions/Function1;")
            val modifierIndex = firstParameterIndex(listParams, masonryParams[3])
            val feedTypeIndex = firstParameterIndex(listParams, "Lcom/reddit/feeds/data/FeedType;")
            val headerIndex = firstParameterIndex(listParams, "Lkotlin/jvm/functions/Function2;")
            val headerPos = masonryParams.indexOf("Lkotlin/jvm/functions/Function2;")
            val stateSlotIndex = firstParameterIndex(listParams, masonryParams[headerPos - 1])
            val composerIndex = firstParameterIndex(listParams, masonryParams[headerPos + 1])
            val topInsetIndex = firstParameterIndex(listParams, "F")

            val originalFirstInstruction = ListFeedFingerprint.method.instructions.first()
            ListFeedFingerprint.method.addInstructionsWithLabels(
                0,
                """
                    move-object/from16 v0, p$stateIndex
                    move-object/from16 v1, p$sinkIndex
                    move-object/from16 v2, p$f1Index
                    move-object/from16 v3, p$modifierIndex
                    move-object/from16 v4, p$feedTypeIndex
                    move-object/from16 v5, p$headerIndex
                    move-object/from16 v6, p$stateSlotIndex
                    move-object/from16 v7, p$composerIndex
                    move/from16 v8, p$topInsetIndex
                    invoke-static/range {v0 .. v8}, $EXTENSION_CLASS->masonryFeed(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;F)Z
                    move-result v0
                    if-eqz v0, :continue
                    return-void
                """,
                ExternalLabel("continue", originalFirstInstruction),
            )

            val hasFullSpan = masonryParams.size == 14
            val shift =
                if (hasFullSpan) {
                    ""
                } else {
                    """
                        move-object p8, p9
                        move-object p9, p10
                        move-object p10, p11
                        move p11, p12
                    """
                }
            val casts =
                masonryParams.withIndex()
                    .filter { (_, type) -> type.startsWith("L") }
                    .joinToString("\n") { (index, type) -> "check-cast p$index, $type" }

            fillBridge(
                "callMasonry",
                """
                    $shift
                    $casts
                    invoke-static/range {p0 .. p${masonryParams.size - 1}}, $masonryMethod
                    return-void
                """,
            )

            val paddingType = masonryParams[4]
            val paddingClass = classDefBy(paddingType)
            val hasPaddingConstructor =
                paddingClass.methods.any { method ->
                    method.name == "<init>" &&
                        method.parameterTypes.map { it.toString() } == listOf("F", "F", "F", "F")
                }
            if (!hasPaddingConstructor) {
                throw PatchException("Could not find (FFFF)V constructor in $paddingType")
            }

            fillBridge(
                "newPadding",
                """
                    new-instance p4, $paddingType
                    invoke-direct {p4, p0, p1, p2, p3}, $paddingType-><init>(FFFF)V
                    return-object p4
                """,
            )

            val searchCallMatch = SearchMasonryCallFingerprint.instructionMatches.last()
            val searchMethodInstructions = SearchMasonryCallFingerprint.method.instructions

            val footerField =
                searchMethodInstructions
                    .take(searchCallMatch.index)
                    .findLast { instruction ->
                        instruction.opcode == Opcode.SGET_OBJECT &&
                            ((instruction as? ReferenceInstruction)?.reference as? FieldReference)?.type?.toString() ==
                            "Landroidx/compose/runtime/internal/a;"
                    }?.let { (it as ReferenceInstruction).reference as FieldReference }
                    ?: throw PatchException("Could not find footer field before masonry method call in SearchMasonryCallFingerprint")

            fillBridge(
                "footer",
                """
                    sget-object p0, ${footerField.definingClass}->${footerField.name}:${footerField.type}
                    return-object p0
                """,
            )

            val interopMethod = NestedScrollInteropFingerprint.method
            fillBridge(
                "interopConnection",
                """
                    const/4 p1, 0x0
                    const/4 p2, 0x1
                    check-cast p0, ${interopMethod.parameterTypes[1]}
                    invoke-static {p1, p0, p2}, $interopMethod
                    move-result-object p0
                    return-object p0
                """,
            )

            val gridMethod = GridScrollConnectionFingerprint.method
            val gridClass = GridScrollConnectionFingerprint.classDef
            val gridInstructions = gridMethod.instructions

            val callIndex =
                gridInstructions.indexOfFirst { instruction ->
                    if (instruction.opcode != Opcode.INVOKE_STATIC_RANGE) {
                        return@indexOfFirst false
                    }
                    val ref = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                    ref != null &&
                        ref.definingClass.startsWith("Lcom/reddit/feeds/ui/composables/feed/") &&
                        ref.parameterTypes.getOrNull(2)?.toString() == "Landroidx/compose/foundation/lazy/b;"
                }
            if (callIndex == -1) {
                throw PatchException("Could not find feed scroll connection call in GridScrollConnectionFingerprint")
            }

            val callInstruction = gridInstructions[callIndex]
            val rangeInstruction =
                callInstruction as? RegisterRangeInstruction
                    ?: throw PatchException("Feed scroll connection call is not a RegisterRangeInstruction")
            val rangeStart = rangeInstruction.startRegister
            val callRef =
                (callInstruction as? ReferenceInstruction)?.reference as? MethodReference
                    ?: throw PatchException("Feed scroll connection call has no MethodReference")
            val parentType =
                callRef.parameterTypes.getOrNull(3)?.toString()
                    ?: throw PatchException("Feed scroll connection call has no parameterTypes[3]")

            val parentRegister = rangeStart + 3
            val composerRegister = rangeStart + 5
            val maskRegister = rangeStart + rangeInstruction.registerCount - 1

            val sinkCtor =
                gridClass.methods.firstOrNull { ctor ->
                    ctor.name == "<init>" &&
                        ctor.parameterTypes.any { it.toString() == STAGGERED_GRID_STATE_TYPE }
                } ?: throw PatchException("Could not find grid constructor in ${gridClass.type}")
            val sinkCtorParams = sinkCtor.parameterTypes.map { it.toString() }
            val sinkParamIndex = sinkCtorParams.indexOfFirst { it == masonryParams[1] }
            if (sinkParamIndex == -1) {
                throw PatchException("Could not find sink parameter of type ${masonryParams[1]} in ${gridClass.type}.<init>")
            }
            val sinkCtorImpl =
                sinkCtor.implementation
                    ?: throw PatchException("Grid constructor in ${gridClass.type} has no implementation")
            val totalParamRegs = 1 + sinkCtorParams.sumOf { paramRegisterWidth(it) }
            val p0Reg = sinkCtorImpl.registerCount - totalParamRegs
            val sinkParamReg = p0Reg + 1 + sinkCtorParams.take(sinkParamIndex).sumOf { paramRegisterWidth(it) }
            val sinkField =
                sinkCtorImpl.instructions.firstNotNullOfOrNull { instruction ->
                    if (instruction.opcode != Opcode.IPUT_OBJECT) {
                        return@firstNotNullOfOrNull null
                    }
                    val twoReg = instruction as? TwoRegisterInstruction ?: return@firstNotNullOfOrNull null
                    val fieldRef = (instruction as? ReferenceInstruction)?.reference as? FieldReference
                        ?: return@firstNotNullOfOrNull null
                    if (twoReg.registerA == sinkParamReg &&
                        twoReg.registerB == p0Reg &&
                        fieldRef.definingClass == gridClass.type
                    ) {
                        fieldRef
                    } else {
                        null
                    }
                } ?: throw PatchException("Could not find iput-object for sink parameter p${sinkParamIndex + 1} in ${gridClass.type}.<init>")

            if (parentRegister > 15 || composerRegister > 15) {
                throw PatchException(
                    "Register out of range for gridParentConnection: parent=$parentRegister, composer=$composerRegister",
                )
            }

            val sinkFieldRef = "${sinkField.definingClass}->${sinkField.name}:${sinkField.type}"
            gridMethod.addInstructions(
                callIndex,
                """
                    move-object/from16 v$parentRegister, p0
                    iget-object v$parentRegister, v$parentRegister, $sinkFieldRef
                    invoke-static {v$parentRegister, v$composerRegister}, $EXTENSION_CLASS->gridParentConnection(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                    move-result-object v$parentRegister
                    check-cast v$parentRegister, $parentType
                    and-int/lit8 v$maskRegister, v$maskRegister, -0x9
                """,
            )
        }
    }
