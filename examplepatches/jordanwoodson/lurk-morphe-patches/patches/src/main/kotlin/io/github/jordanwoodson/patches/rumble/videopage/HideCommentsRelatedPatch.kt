package io.github.jordanwoodson.patches.rumble.videopage

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resourceLiteral
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction3rc
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import io.github.jordanwoodson.patches.rumble.shared.RUMBLE_INTERFACE
import io.github.jordanwoodson.patches.rumble.shared.freeRegister
import io.github.jordanwoodson.patches.rumble.shared.overwrittenNext
import io.github.jordanwoodson.patches.rumble.shared.requireNoBranchTo
import io.github.jordanwoodson.patches.rumble.shared.requireUnwritten
import io.github.jordanwoodson.patches.rumble.settings.rumbleSettings
import io.github.jordanwoodson.patches.rumble.settings.settingsPatch
import io.github.jordanwoodson.patches.rumble.shared.Constants.COMPATIBILITY_RUMBLE
import io.github.jordanwoodson.patches.rumble.shared.single
import io.github.jordanwoodson.patches.rumble.videolists.videoListsPatch
import io.github.jordanwoodson.patches.shared.Locators
import io.github.jordanwoodson.patches.shared.addInstructionsWithLabels
import io.github.jordanwoodson.patches.shared.invokeStatic
import io.github.jordanwoodson.patches.shared.replaceInstruction
import io.github.jordanwoodson.patches.shared.compose.dtoGetterFingerprint
import io.github.jordanwoodson.patches.shared.settings.Section
import io.github.jordanwoodson.patches.shared.settings.SwitchSetting
import io.github.jordanwoodson.patches.shared.settings.addInstructionsIfEnabled

private const val COMMENTS = "hide_comments"
private const val RELATED = "hide_related_videos"

// Video.areCommentsDisabled: true makes the video page leave out its Comments button, as for a video whose
// creator turned comments off.
private val CommentsDisabledFingerprint =
    dtoGetterFingerprint("Lcom/rumble/network/dto/video/Video;", "areCommentsDisabled", "Ljava/lang/Boolean;")

// The card the video page shows for an empty related list ("There is nothing to see here. Our algorithms probably
// still looking for related videos"): a lambda of the page's ComposableSingletons, with the list item's scope, the
// composer and its flags.
private val EmptyRelatedCardFingerprint = Fingerprint(
    returnType = "Lkotlin/Unit;",
    filters = listOf(
        resourceLiteral(ResourceType.STRING, "there_is_nothing_to_see_here"),
        resourceLiteral(ResourceType.STRING, "our_algorithm_still_looking_for_related_videos"),
    ),
    custom = { method, _ -> method.parameterTypes.size == 3 },
)

// The side panel that wide screens (851 dp and wider) show instead draws the same card itself, in a composable
// that takes more than a list item's three parameters.
private val SidePanelCardFingerprint = Fingerprint(
    filters = listOf(
        resourceLiteral(ResourceType.STRING, "there_is_nothing_to_see_here"),
        resourceLiteral(ResourceType.STRING, "our_algorithm_still_looking_for_related_videos"),
    ),
    custom = { method, _ -> method.parameterTypes.size != 3 },
)

private val INTERFACE_CALLS = setOf(Opcode.INVOKE_INTERFACE, Opcode.INVOKE_INTERFACE_RANGE)
private val GOTOS = setOf(Opcode.GOTO, Opcode.GOTO_16, Opcode.GOTO_32)
private val MOVES = setOf(Opcode.MOVE_OBJECT, Opcode.MOVE_OBJECT_FROM16, Opcode.MOVE_OBJECT_16)

/** The index of the instruction the branch at [index] goes to. */
private fun List<Instruction>.target(index: Int): Int? {
    val offset = (this[index] as? OffsetInstruction)?.codeOffset ?: return null
    var address = 0
    val addresses = map { instruction -> address.also { address += instruction.codeUnits } }
    return addresses.indexOf(addresses[index] + offset).takeIf { it >= 0 }
}

/**
 * Where a list builder adds the empty card: the branch taken when `Collection.isEmpty()` is true (or the list is
 * null) jumps to code that starts by making the item's key lambda, takes the card from [singletons] and ends with
 * a goto. Returns
 * the index of that branch's first instruction and of the instruction its goto leads to, or null for a method
 * that has no such branch.
 */
private fun Method.emptyCardBranch(singletons: String): Pair<Int, Int>? {
    val code = implementation?.instructions?.toList() ?: return null
    fun Instruction.called() = (this as? ReferenceInstruction)?.reference as? MethodReference
    for (index in 0 until code.size - 3) {
        if (code[index].opcode != Opcode.INVOKE_INTERFACE || code[index].called()?.toString() != "Ljava/util/Collection;->isEmpty()Z") continue
        if (code[index + 1].opcode != Opcode.MOVE_RESULT || code[index + 2].opcode != Opcode.IF_EQZ) continue
        // The compiler may move a value the branch needs into place before it jumps there.
        val jump = (index + 3..minOf(index + 5, code.size - 1)).firstOrNull { code[it].opcode !in MOVES } ?: continue
        if (code[jump].opcode !in GOTOS) continue
        val start = code.target(jump) ?: continue
        if (code[start].opcode != Opcode.NEW_INSTANCE) continue
        val end = (start until code.size).firstOrNull { code[it].opcode in GOTOS } ?: continue
        if (code.subList(start, end).none { it.opcode == Opcode.INVOKE_VIRTUAL && it.called()?.definingClass == singletons }) continue
        return start to (code.target(end) ?: continue)
    }
    return null
}

@Suppress("unused")
val hideCommentsRelatedPatch = bytecodePatch(
    name = "Hide comments and related videos",
    description = "Hides comments, related videos or both on video pages.",
) {
    compatibleWith(COMPATIBILITY_RUMBLE)
    dependsOn(settingsPatch, videoListsPatch)

    execute {
        CommentsDisabledFingerprint.single("Video.areCommentsDisabled getter").method.apply {
            Locators.record("rumble.hide_comments.comments_disabled", this)
            addInstructionsIfEnabled(
                COMMENTS,
                """
                    sget-object v0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
                    return-object v0
                """,
            )
        }

        // The related video lists (RelatedVideoData.videos, Video.related) go through the shared video list hook,
        // RumbleInterface.videos, which empties them while the switch is on.

        // Rumble's page then says that its algorithms are still looking for related videos. That card is one item
        // the page's list builder adds for an empty list; with the switch on the builder goes past it.
        val singletons = EmptyRelatedCardFingerprint.single("empty related videos card").classDef.type
        Fingerprint(custom = { method, _ -> method.emptyCardBranch(singletons) != null })
            .single("video page list builder").method.apply {
                val (start, after) = emptyCardBranch(singletons)!!
                val made = getInstruction<OneRegisterInstruction>(start)
                val type = (made as ReferenceInstruction).reference.toString()
                val free = freeRegister(start, listOf(made.registerA), "the empty related videos card")
                val past = getInstruction(after)
                // The branch's first instruction is replaced, not preceded, so that the jumps to it reach the check.
                replaceInstruction(start, invokeStatic("$RUMBLE_INTERFACE->relatedCardHidden()Z"))
                addInstructionsWithLabels(
                    start + 1,
                    """
                        move-result v$free
                        if-nez v$free, :past
                        new-instance v${made.registerA}, $type
                    """,
                    ExternalLabel("past", past),
                )
                Locators.record("rumble.hide_related_videos.list_builder", this)
            }

        // The side panel draws the card between the start and the end of a Compose group of its own
        // (startReplaceGroup(key) ... endReplaceGroup()), in straight code: the two texts, then the card. With the
        // switch on the group is left empty, which Compose allows for a group whose content differs between passes.
        val panel = SidePanelCardFingerprint.single("side panel empty related videos card")
        panel.method.apply {
            val code = implementation!!.instructions
            val title = panel.instructionMatches[0].index
            val text = panel.instructionMatches[1].index
            fun called(index: Int) = (code[index] as? ReferenceInstruction)?.reference as? MethodReference
            // stringResource(id, composer, flags) follows each text's id: its second parameter is the composer.
            val composer = (title + 1..minOf(title + 3, code.size - 1)).firstNotNullOfOrNull { index ->
                called(index)?.takeIf { it.returnType == "Ljava/lang/String;" && it.parameterTypes.size == 3 }
                    ?.parameterTypes?.get(1)?.toString()
            } ?: throw PatchException("Rumble: the side panel's card no longer reads its title as a string resource")
            fun composerCall(index: Int, parameters: List<String>) = code[index].opcode in INTERFACE_CALLS &&
                called(index)?.let {
                    it.definingClass == composer && it.returnType == "V" &&
                        it.parameterTypes.map(CharSequence::toString) == parameters
                } == true
            val group = (title downTo 0).firstOrNull { composerCall(it, listOf("I")) }
                ?: throw PatchException("Rumble: the side panel's card starts no Compose group")
            val end = (text until code.size).firstOrNull { composerCall(it, emptyList()) }
                ?: throw PatchException("Rumble: the side panel's card ends no Compose group")
            val start = group + 1
            if (end - start > 60 || code.subList(start, end).any { it is OffsetInstruction }) {
                throw PatchException("Rumble: the side panel's card is no longer straight code")
            }
            requireNoBranchTo(start, "the side panel's empty related videos card")
            // The group's end reads the composer from a register that must hold it on the short way too.
            val ended = when (val call = code[end]) {
                is Instruction35c -> call.registerC
                is Instruction3rc -> call.startRegister
                else -> throw PatchException("Rumble: unexpected end of the side panel's card")
            }
            requireUnwritten(ended, start, end, "the composer of the side panel's card")
            val free = overwrittenNext(start)
            if (free > 15) throw PatchException("Rumble: no low register before the side panel's card")
            val over = getInstruction(end)
            addInstructionsWithLabels(
                start,
                """
                    ${invokeStatic("$RUMBLE_INTERFACE->relatedCardHidden()Z")}
                    move-result v$free
                    if-nez v$free, :over
                """,
                ExternalLabel("over", over),
            )
            Locators.record("rumble.hide_related_videos.side_panel", this)
        }

        rumbleSettings.add(
            SwitchSetting(COMMENTS, "Hide comments", "The Comments button under videos, as when a creator turns " +
                "comments off.", Section.INTERFACE, default = false),
            SwitchSetting(RELATED, "Hide related videos",
                "The related videos on the video page. Autoplay next video then has nothing to play.",
                Section.INTERFACE, default = false),
        )
    }
}
