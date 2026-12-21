package twitchster.patches.twitch

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import twitchster.patches.twitch.Constants.HOME_LAYOUT
import twitchster.patches.twitch.Constants.TWITCH_CHECKED

private const val LIVE_QUERY = "DiscoveryFeedFollowedLiveChannels"

/** How many live channels the Following tab asks for at first: six full rows of six. Twitch asks for 10. */
private const val FIRST_PAGE = 36

private val SPACING_RULE = listOf(
    "Landroid/graphics/Rect;", "Landroid/view/View;", "Landroidx/recyclerview/widget/RecyclerView;", "I", "I", "I", "Z",
)

private fun Instruction.string() =
    if (opcode == Opcode.CONST_STRING) ((this as ReferenceInstruction).reference as StringReference).string else null

/** The call that hands an item's place and column count to one of the grid spacing rules. */
private fun Instruction.isSpacingCall() = opcode == Opcode.INVOKE_INTERFACE_RANGE &&
    (((this as ReferenceInstruction).reference as? MethodReference)?.parameterTypes?.map { it.toString() } == SPACING_RULE)

private fun Method.callsSpacingRule() = implementation?.instructions?.any { it.isSpacingCall() } == true

/**
 * The Following page is a grid of 6 units. Twitch's span rule gives offline channels, videos
 * and large live cards 6, 3 or 2 units by a stored window size, and everything else, the
 * compact live channel rows included, the full row.
 *
 * The rule looks the item up and then starts a chain of instance-of checks. Ahead of that
 * chain, a live channel (compact row or large card) now returns the units the extension
 * works out from the window's present width; other items go on to Twitch's rule.
 */
@Suppress("unused")
val liveChannelColumnsPatch = patch(
    name = "Live channels in columns",
    description = "On the Following tab, shows live channels several to a row in landscape and on wide screens " +
        "instead of one per row. The number, six to start with, is chosen in Twitchster's settings.",
) {
    compatibleWith(TWITCH_CHECKED)

    dependsOn(applicationHookPatch, classicHomePatch)

    execute {
        val page = findFollowingPage()
        val method = mutableClassDefBy(page.spanRule).methods.single { it.isSpanRule() }
        val code = method.implementation?.instructions?.toList() ?: throw PatchException("Span rule has no code")
        val checks = code.filter { it.opcode == Opcode.INSTANCE_OF }
        val first = code.indexOfFirst { it.opcode == Opcode.INSTANCE_OF }
        if (first < 0) throw PatchException("Span rule has no item type check")
        val check = code[first] as TwoRegisterInstruction
        val result = check.registerA
        val item = check.registerB
        if (result > 15 || item > 15 || result == item) throw PatchException("Span rule changed: registers")

        // The large live card, if this version's rule knows it.
        val card = checks.map { ((it as ReferenceInstruction).reference as TypeReference).type }
            .firstOrNull { it in page.activityBuilt && it != page.compactItem }
        val cardCheck = if (card == null) "" else """
            instance-of v$result, v$item, $card
            if-nez v$result, :twitchster_columns
        """

        method.addInstructionsWithLabels(
            first,
            """
                instance-of v$result, v$item, ${page.compactItem}
                if-nez v$result, :twitchster_columns
                $cardCheck
                goto :twitchster_original
                :twitchster_columns
                invoke-static {}, $HOME_LAYOUT->liveSpan()I
                move-result v$result
                return v$result
            """,
            ExternalLabel("twitchster_original", method.getInstruction(first)),
        )

        // The first request for live channels. With 10 the cards do not fill a landscape screen, so
        // there is nothing to scroll and the rest only loads, redrawing the list, after a pull.
        val queries = mutableListOf<String>()
        classDefForEach { classDef ->
            if (classDef.methods.any { m -> m.name == "name" && m.implementation?.instructions?.any { it.string() == LIVE_QUERY } == true }) {
                queries += classDef.type
            }
        }
        val query = queries.singleOrNull() ?: throw PatchException("Live channels query: ${queries.size} candidates")
        val variables = mutableClassDefBy(query).methods.singleOrNull { it.name == "serializeVariables" }
            ?: throw PatchException("Live channels query has no serializeVariables")
        val variableCode = variables.implementation?.instructions?.toList() ?: throw PatchException("serializeVariables has no code")
        val limitName = variableCode.indexOfFirst { it.string() == "limit" }
        val limit = (limitName + 1 until minOf(limitName + 8, variableCode.size)).firstOrNull {
            limitName >= 0 && (variableCode[it] as? NarrowLiteralInstruction)?.narrowLiteral == 10
        } ?: throw PatchException("Live channels query: page size not found")
        val limitRegister = (variableCode[limit] as OneRegisterInstruction).registerA
        variables.replaceInstruction(limit, "const/16 v$limitRegister, $FIRST_PAGE")

        // Twitch's grid spacing rule takes the "Live Now" title for a card, which puts the last
        // card of each row out of line. See HomeLayout.gridPosition.
        val spacers = mutableListOf<String>()
        classDefForEach { classDef ->
            if (classDef.methods.any { it.callsSpacingRule() }) spacers += classDef.type
        }
        if (spacers.isEmpty()) throw PatchException("Grid spacing rule not found")
        spacers.forEach { type ->
            mutableClassDefBy(type).methods.filter { it.callsSpacingRule() }.forEach { spacer ->
                val spacerCode = spacer.implementation!!.instructions.toList()
                spacerCode.indices.filter { spacerCode[it].isSpacingCall() }.reversed().forEach { index ->
                    // Registers in order: the rule, rect, item, list, place, columns, spacing, first row.
                    val start = (spacerCode[index] as RegisterRangeInstruction).startRegister
                    if (start + 7 > 15) throw PatchException("Grid spacing rule changed: registers")
                    val item = start + 2
                    val list = start + 3
                    val place = start + 4
                    val columns = start + 5
                    val firstRow = start + 7
                    spacer.addInstructions(
                        index,
                        """
                            invoke-static {v$list, v$place, v$columns, v$firstRow}, $HOME_LAYOUT->gridFirstRow(Landroid/view/View;IIZ)Z
                            move-result v$firstRow
                            invoke-static {v$item, v$list, v$place, v$columns}, $HOME_LAYOUT->gridPosition(Landroid/view/View;Landroid/view/View;II)I
                            move-result v$place
                        """,
                    )
                }
            }
        }

        enableFeature("enableLiveColumns")
    }
}
