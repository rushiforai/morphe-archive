/*
 * Copyright (C) 2026 piko <https://github.com/crimera/piko>
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */

package app.crimera.patches.instagram.links.misc

import app.crimera.patches.instagram.misc.settings.settingsPatch
import app.crimera.patches.instagram.utils.Constants.COMPATIBILITY_INSTAGRAM
import app.crimera.patches.instagram.utils.Constants.PREF_CALL_DESCRIPTOR
import app.crimera.patches.instagram.utils.enableSettings
import app.crimera.patches.instagram.utils.hideFeedUfiStates
import app.crimera.patches.instagram.utils.storyBindingFingerprint
import app.crimera.patches.instagram.utils.storyComponentType
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.registersUsed
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode

@Suppress("unused")
val hideShareButtonPatch = patch(
    name = "Hide share button",
    description = "Hides the share button on posts, reels and stories",
) {
    dependsOn(settingsPatch)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        hideFeedUfiStates(
            "$PREF_CALL_DESCRIPTOR->hideFeedShareButton()Z",
            ", isShareEnabled=",
            ", shouldShowShareCountInUfi=",
        )

        val reels = Fingerprint(
            returnType = "Z",
            parameters = listOf("Lcom/instagram/clips/intf/ClipsViewerConfig;", "L", "L", "L"),
            filters = listOf(
                fieldAccess(definingClass = "Lcom/instagram/clips/intf/ClipsViewerConfig;", type = "Z", opcode = Opcode.IGET_BOOLEAN),
                literal("disable_share".hashCode()),
                methodCall(parameters = listOf("I"), returnType = "Z", location = MatchAfterImmediately()),
                literal("ig_media_sharing_disabled".hashCode()),
                methodCall(parameters = listOf("I"), returnType = "Ljava/lang/Boolean;", location = MatchAfterImmediately()),
            ),
        ).method
        // Instagram's false result selects the hidden state for both the button and count.
        reels.addInstructions(
            0,
            """
            $PREF_CALL_DESCRIPTOR->hideReelShareButton()Z
            move-result t0
            if-eqz t0, :original
            const/4 t0, 0x0
            return t0
            """.trimIndent(),
            ExternalLabel("original", reels.getInstruction(0)),
        )
        runCatching {
            val storyComponent = storyComponentType("StoryReshareButtonViewComponent")
            // The component has separate button and label visibility gates, shared by
            // both layouts. Leave its independent layout-selection boolean untouched.
            val filters = listOf(
                fieldAccess(type = "Z", opcode = Opcode.IGET_BOOLEAN),
                opcode(Opcode.IF_EQZ),
                fieldAccess(definingClass = storyComponent, opcode = Opcode.IGET_OBJECT, location = MatchAfterImmediately()),
                methodCall(name = "setVisibility", parameters = listOf("I"), returnType = "V", location = MatchAfterImmediately()),
            )
            val matches = runCatching {
                // 458: logic lives in the component class.
                storyBindingFingerprint(storyComponent, filters = filters).matchAll(1..2)
            }.getOrNull()
            if (matches != null) {
                matches.sortedByDescending { it.instructionMatches[0].index }.forEach { fingerprint ->
                    val read = fingerprint.instructionMatches[0]
                    val registers = read.instruction.registersUsed
                    val ifEqz = fingerprint.instructionMatches[1]
                    if (registers.isEmpty() || ifEqz.instruction.registersUsed != listOf(registers[0])) {
                        throw PatchException("Unexpected story share visibility branch")
                    }
                    val visible = registers[0]
                    fingerprint.method.addInstructions(
                        read.index + 1,
                        """
                        if-eqz v$visible, :original
                        $PREF_CALL_DESCRIPTOR->hideStoryShareButton()Z
                        move-result v$visible
                        xor-int/lit8 v$visible, v$visible, 0x1
                        """.trimIndent(),
                        ExternalLabel("original", fingerprint.method.getInstruction(read.index + 1)),
                    )
                }
            } else {
                // 459: central dispatcher (LX/0MJG;->A09). Boolean is inverted (true = hidden).
                val dispatcher = Fingerprint(
                    definingClass = "LX/0MJG;",
                    name = "A09",
                    returnType = "V",
                    parameters = listOf("Ljava/lang/Object;"),
                    filters = filters,
                ).matchAll(1..2)
                dispatcher.sortedByDescending { it.instructionMatches[0].index }.forEach { fingerprint ->
                    val read = fingerprint.instructionMatches[0]
                    val registers = read.instruction.registersUsed
                    val ifEqz = fingerprint.instructionMatches[1]
                    if (registers.isEmpty() || ifEqz.instruction.registersUsed != listOf(registers[0])) {
                        throw PatchException("Unexpected story share visibility branch")
                    }
                    val hidden = registers[0]
                    fingerprint.method.addInstructions(
                        read.index + 1,
                        """
                        if-eqz v$hidden, :original
                        $PREF_CALL_DESCRIPTOR->hideStoryShareButton()Z
                        move-result v$hidden
                        """.trimIndent(),
                        ExternalLabel("original", fingerprint.method.getInstruction(read.index + 1)),
                    )
                }
            }
        }
        enableSettings("hideShareButton")
    }
}
