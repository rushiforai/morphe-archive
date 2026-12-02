package app.glassworks.patches.tidal.artist

import app.glassworks.patches.shared.argumentRegister
import app.glassworks.patches.shared.insertBeforeKeepingLabels
import app.glassworks.patches.shared.returnEarly
import app.glassworks.patches.tidal.settings.settingsPatch
import app.glassworks.patches.tidal.shared.Constants.COMPATIBILITY_TIDAL
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val HOOK = "Lapp/glassworks/extension/tidal/artist/ArtistPageHook;"
private const val MODIFIER = "Landroidx/compose/ui/Modifier;"
private const val ARRANGEMENT = "Landroidx/compose/foundation/layout/Arrangement;"
private const val ALIGNMENT_HORIZONTAL = "Landroidx/compose/ui/Alignment\$Horizontal;"
private const val ARRANGEMENT_HORIZONTAL = "Landroidx/compose/foundation/layout/Arrangement\$Horizontal;"
private const val ARRANGEMENT_BOTH = "Landroidx/compose/foundation/layout/Arrangement\$HorizontalOrVertical;"

@Suppress("unused")
val artistPagePatch = bytecodePatch(
    name = "Artist pages",
    description = "Restyles artist pages: the name and buttons centred, Play in the middle with glass " +
        "Follow and Share buttons, a page color from the artist photo, and the All, Music and About tabs " +
        "as centred chips. Change it in Settings > Glassworks > Artist pages.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TIDAL)

    dependsOn(settingsPatch)

    extendWith("extensions/tidal.mpe")

    execute {
        ArtistPageFeatureFingerprint.method.returnEarly(true)

        // The tab row emits nothing while the tabs are hidden. It returns before starting its
        // restart group, which leaves the caller's composition groups balanced.
        ProfileTabsRowFingerprint.method.addInstructions(
            0,
            """
                invoke-static {}, $HOOK->showTabs()Z
                move-result v0
                if-nez v0, :show
                return-void
                :show
                nop
            """,
        )

        // The tabs: centred. The call to TIDAL's tabs (Square's MarketPagingTabs,
        // through an obfuscated facade) takes the Modifier as its 4th argument.
        ProfileTabsRowContentFingerprint.method.apply {
            // The tabs' style (a copy of Market's paging tabs style: 12 arguments, the style itself
            // first) becomes chips like those on TIDAL's Home.
            val styleCopies = invokeIndices { reference ->
                reference.parameterTypes.size == 12 && reference.parameterTypes[0].toString() == reference.returnType
            }
            if (styleCopies.size != 1) throw PatchException("Expected 1 tabs style copy, found ${styleCopies.size}")
            styleCopies.reversed().forEach { index ->
                val reference = (getInstruction(index) as ReferenceInstruction).reference as MethodReference
                wrapResult(index, "tabsStyle", reference.returnType)
            }

            val tabsCalls = invokeIndices { reference ->
                reference.returnType == "V" && reference.parameterTypes.size >= 8 &&
                    reference.parameterTypes[0].toString() == "I" &&
                    reference.parameterTypes[1].toString() == "Ljava/util/List;" &&
                    reference.parameterTypes[3].toString() == MODIFIER
            }
            if (tabsCalls.isEmpty()) throw PatchException("No tabs call in the ProfileTabsRow composable")
            tabsCalls.reversed().forEach { index ->
                val register = argumentRegister(index, argumentIndex = 3)
                insertBeforeKeepingLabels(
                    index,
                    """
                        invoke-static/range { v$register .. v$register }, $HOOK->tabsModifier($MODIFIER)$MODIFIER
                        move-result-object v$register
                    """,
                )
            }
        }

        // Each tab (Market's Tab composable, used by all of TIDAL's tab rows; only the artist
        // page's chip tabs change): the unselected chips get a glass background.
        MarketTabFingerprint.method.apply {
            val clips = invokeIndices { it.definingClass == "Landroidx/compose/ui/draw/ClipKt;" && it.name == "clip" }
            if (clips.isEmpty()) throw PatchException("No clip in Market's Tab composable")
            clips.reversed().forEach { index -> wrapResult(index, "tabModifier", MODIFIER) }
            // Its 1st parameter says whether the tab is selected, its 4th is the tab style.
            addInstructions(
                0,
                """
                    move/from16 v0, p0
                    move-object/from16 v1, p3
                    invoke-static { v0, v1 }, $HOOK->beginTab(ZLjava/lang/Object;)V
                """,
            )
        }

        // A chip's label, moved down to look centred (it is wrapContentSize()d inside the tab).
        MarketTabTextFingerprint.method.apply {
            val wraps = invokeIndices {
                it.definingClass == SIZE_KT && it.name.startsWith("wrapContentSize")
            }
            if (wraps.isEmpty()) throw PatchException("No wrapContentSize in Market's Tab label")
            wraps.reversed().forEach { index -> wrapResult(index, "tabTextModifier", MODIFIER) }
        }

        // Name and fan count: full width, and centred instead of aligned to the start.
        ProfileInfoDetailsFingerprint.method.apply {
            invokeIndices { it.definingClass == ARRANGEMENT && it.name == "getStart" }
                .reversed()
                .forEach { index -> wrapResult(index, "infoRowArrangement", ARRANGEMENT_HORIZONTAL) }

            invokeIndices {
                it.definingClass == "Landroidx/compose/foundation/layout/ColumnKt;" &&
                    it.name == "columnMeasurePolicy"
            }.reversed().forEach { index ->
                val register = argumentRegister(index, argumentIndex = 1)
                insertBeforeKeepingLabels(
                    index,
                    """
                        invoke-static/range { v$register .. v$register }, $HOOK->infoAlignment($ALIGNMENT_HORIZONTAL)$ALIGNMENT_HORIZONTAL
                        move-result-object v$register
                    """,
                )
            }

            addInstructions(
                0,
                """
                    invoke-static/range { p0 .. p0 }, $HOOK->infoModifier($MODIFIER)$MODIFIER
                    move-result-object p0
                """,
            )
        }

        // The main link line: only as wide as its text, so it is centred.
        MainLinkFingerprint.method.apply {
            val fills = invokeIndices {
                it.definingClass == "Landroidx/compose/foundation/layout/SizeKt;" && it.name.startsWith("fillMaxWidth")
            }
            if (fills.isEmpty()) throw PatchException("No fillMaxWidth in the MainLink composable")
            fills.reversed().forEach { index -> wrapResult(index, "mainLinkWidth", MODIFIER) }
        }

        // The page color from the artist photo, through TIDAL's own page theme.
        ProfileHeaderViewFingerprint.method.apply {
            // The photo's gradient is drawn with Multiply for pages without a color of their own,
            // and SrcOver for pages with one. Photo-colored pages get SrcOver too, so the photo
            // fades into the color instead of ending at an edge.
            invokeIndices {
                it.definingClass == "Landroidx/compose/ui/graphics/Brush\$Companion;" &&
                    it.name.startsWith("verticalGradient")
            }.reversed().forEach { index ->
                val result = getInstruction(index + 1)
                if (result.opcode != Opcode.MOVE_RESULT_OBJECT) return@forEach
                val register = (result as OneRegisterInstruction).registerA
                addInstructions(
                    index + 2,
                    """
                        invoke-static/range { v$register .. v$register }, $HOOK->headerGradient(Landroidx/compose/ui/graphics/Brush;)Landroidx/compose/ui/graphics/Brush;
                        move-result-object v$register
                    """,
                )
            }
            val multiply = invokeIndices {
                it.definingClass == "Landroidx/compose/ui/graphics/BlendMode\$Companion;" &&
                    it.name.startsWith("getMultiply")
            }
            if (multiply.isEmpty()) throw PatchException("No Multiply blend in the ProfileHeaderView composable")
            multiply.reversed().forEach { index ->
                val result = getInstruction(index + 1)
                if (result.opcode != Opcode.MOVE_RESULT) {
                    throw PatchException("No result for the Multiply blend in the ProfileHeaderView composable")
                }
                val register = (result as OneRegisterInstruction).registerA
                addInstructions(
                    index + 2,
                    """
                        invoke-static/range { v$register .. v$register }, $HOOK->headerBlend(I)I
                        move-result v$register
                    """,
                )
            }
            addInstructions(
                0,
                "invoke-static/range { p0 .. p0 }, $HOOK->header(Ljava/lang/Object;)V",
            )
        }
        ProfilePageThemeFingerprint.method.apply {
            val colorsType = parameterTypes[0].toString()
            addInstructions(
                0,
                """
                    invoke-static/range { p0 .. p0 }, $HOOK->pageColors(Ljava/lang/Object;)Ljava/lang/Object;
                    move-result-object p0
                    check-cast p0, $colorsType
                """,
            )
        }

        // No tab row item while the tabs are hidden: the list builder sees one tab at most, so
        // the list's spacing is not added on both sides of an empty item.
        ProfileListContentFingerprint.method.apply {
            val sizeCall = invokeIndices { it.definingClass == "Ljava/util/List;" && it.name == "size" }.firstOrNull()
                ?: throw PatchException("No tab count in the profile list builder")
            val result = getInstruction(sizeCall + 1)
            if (result.opcode != Opcode.MOVE_RESULT) throw PatchException("No result for the tab count")
            val register = (result as OneRegisterInstruction).registerA
            addInstructions(
                sizeCall + 2,
                """
                    invoke-static/range { v$register .. v$register }, $HOOK->tabCount(I)I
                    move-result v$register
                """,
            )
        }

        // Bigger round buttons and icons.
        CircularActionFingerprint.method.hookFloatArgument(
            { it.definingClass == SIZE_KT && it.name.startsWith("size-") },
            "circularActionSize",
        )
        CircularActionContentFingerprint.method.hookFloatArgument(
            { it.definingClass == SIZE_KT && it.name.startsWith("size-") },
            "circularActionIconSize",
        )

        // Buttons: centred, with Play in the middle.
        RefreshedActionsFingerprint.method.apply {
            // Keeps TIDAL's row height in the layout while the bigger buttons overflow it.
            addInstructions(
                0,
                """
                    invoke-static/range { p0 .. p0 }, $HOOK->actionsModifier($MODIFIER)$MODIFIER
                    move-result-object p0
                """,
            )
            val spacedBy = invokeIndices { it.definingClass == ARRANGEMENT && it.name.startsWith("spacedBy") }
            if (spacedBy.isEmpty()) throw PatchException("No spacing in the RefreshedActions composable")
            spacedBy.reversed().forEach { index ->
                wrapResult(index, "actionsArrangement", ARRANGEMENT_BOTH)
            }
        }

        // Each round button: glass for the ones other than Play.
        CircularActionFingerprint.method.apply {
            invokeIndices {
                it.definingClass == "Landroidx/compose/material3/ButtonDefaults;" && it.name.startsWith("buttonColors")
            }.reversed().forEach { index ->
                val instruction = getInstruction(index) as? RegisterRangeInstruction
                    ?: throw PatchException("Unexpected buttonColors call in the CircularAction composable")
                // The receiver (ButtonDefaults) comes first; the container color is the long after it.
                val color = instruction.startRegister + 1
                insertBeforeKeepingLabels(
                    index,
                    """
                        invoke-static/range { v$color .. v${color + 1} }, $HOOK->circularActionContainer(J)J
                        move-result-wide v$color
                    """,
                )
            }

            val clips = invokeIndices { it.definingClass == "Landroidx/compose/ui/draw/ClipKt;" && it.name == "clip" }
            if (clips.isEmpty()) throw PatchException("No clip in the CircularAction composable")
            clips.reversed().forEach { index -> wrapResult(index, "circularActionModifier", MODIFIER) }

            // The 4th parameter says whether this is the primary (Play) button. The parameters
            // are all single-width, so it is p3.
            addInstructions(
                0,
                """
                    invoke-static/range { p3 .. p3 }, $HOOK->beginCircularAction(Z)V
                """,
            )
        }
    }
}

private const val SIZE_KT = "Landroidx/compose/foundation/layout/SizeKt;"

/**
 * Passes the float argument (the 2nd, after the Modifier) of each call matching [predicate] through
 * [hook] (float to float) before the call.
 */
private fun MutableMethod.hookFloatArgument(predicate: (MethodReference) -> Boolean, hook: String) {
    val calls = invokeIndices(predicate)
    if (calls.isEmpty()) throw PatchException("No call for $hook in ${this.name}")
    calls.reversed().forEach { index ->
        val register = argumentRegister(index, argumentIndex = 1)
        insertBeforeKeepingLabels(
            index,
            """
                invoke-static/range { v$register .. v$register }, $HOOK->$hook(F)F
                move-result v$register
            """,
        )
    }
}

/** Indices of invoke instructions whose method reference matches [predicate]. */
private fun MutableMethod.invokeIndices(predicate: (MethodReference) -> Boolean): List<Int> =
    instructions.withIndex().filter { (_, instruction) ->
        instruction.opcode.name.startsWith("invoke-") &&
            ((instruction as ReferenceInstruction).reference as? MethodReference)?.let(predicate) == true
    }.map { (index, _) -> index }

/**
 * Passes the object result of the call at [index] through [hook] (taking and returning Object) and
 * casts it back to [type]. The call must be followed by its move-result-object.
 */
private fun MutableMethod.wrapResult(index: Int, hook: String, type: String) {
    val resultIndex = index + 1
    val result = getInstruction(resultIndex)
    if (result.opcode != Opcode.MOVE_RESULT_OBJECT) {
        throw PatchException("No result for the call at $index in ${this.name}")
    }
    val register = (result as OneRegisterInstruction).registerA
    val returnType = if (type == MODIFIER) MODIFIER else "Ljava/lang/Object;"
    val parameterType = returnType
    val cast = if (type == MODIFIER) "" else "check-cast v$register, $type"
    addInstructions(
        resultIndex + 1,
        """
            invoke-static/range { v$register .. v$register }, $HOOK->$hook($parameterType)$returnType
            move-result-object v$register
            $cast
        """,
    )
}
