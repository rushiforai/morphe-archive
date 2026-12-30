/*
 * Copyright (C) 2026 piko <https://github.com/crimera/piko>
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */

package app.crimera.patches.instagram.misc.removeEmptyBottomSpace

import app.crimera.patches.instagram.misc.settings.settingsPatch
import app.crimera.patches.instagram.utils.Constants.COMPATIBILITY_INSTAGRAM
import app.crimera.patches.instagram.utils.Constants.PREF_DESCRIPTOR
import app.crimera.patches.instagram.utils.enableSettings
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import app.morphe.patcher.util.registersUsed
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

internal object NavigationBarAdjusterFingerprint : Fingerprint(
    strings = listOf("config_showNavigationBar", "_hasNavigationBar_notFound"),
    filters = listOf(
        opcode(Opcode.IF_GTZ),
        fieldAccess(opcode = Opcode.SGET_BOOLEAN, location = MatchAfterImmediately()),
        string("android"),
        // Navigation bar size.
        fieldAccess(opcode = Opcode.SPUT),
    ),
)

internal object NavigationBarHeight459Fingerprint : Fingerprint(
    parameters = listOf("Landroid/app/Activity;", "I", "I", "I"),
    returnType = "I",
    strings = listOf("config_showNavigationBar", "_hasNavigationBar_notFound"),
    filters = listOf(
        methodCall(opcode = Opcode.INVOKE_STATIC, parameters = listOf("Landroid/content/Context;"), returnType = "I"),
        opcode(Opcode.MOVE_RESULT, MatchAfterImmediately()),
    ),
)

// Thanks to MyInsta
@Suppress("unused")
val removeEmptyBottomSpacePatch =
    patch(
        name = "Remove empty bottom space",
        description = "Removes empty space below bottom navigation bar",
    ) {
        dependsOn(settingsPatch)
        compatibleWith(COMPATIBILITY_INSTAGRAM)

        execute {
            val legacyMatch = NavigationBarAdjusterFingerprint.matchOrNull()
            if (legacyMatch != null) {
                legacyMatch.method.apply {
                    val index = legacyMatch.instructionMatches.first().index
                    val freeRegister = getInstruction<OneRegisterInstruction>(index + 1).registerA
                    val firstSPutIndexAfterStr = legacyMatch.instructionMatches.last().index

                    addInstructions(
                        index + 1,
                        """
                        invoke-static {}, $PREF_DESCRIPTOR->removeEmptyBottomSpace()Z
                        move-result v$freeRegister
                        if-nez v$freeRegister, :piko
                        """.trimIndent(),
                        ExternalLabel("piko", getInstruction(firstSPutIndexAfterStr)),
                    )
                }
            } else {
                val modernMatch = NavigationBarHeight459Fingerprint.match()
                val moveResult = modernMatch.instructionMatches.last()
                val register = moveResult.instruction.registersUsed.single()
                modernMatch.method.addInstructionsAtControlFlowLabel(
                    moveResult.index + 1,
                    """
                    invoke-static {}, $PREF_DESCRIPTOR->removeEmptyBottomSpace()Z
                    move-result t0
                    if-eqz t0, :piko_keep_nav_height
                    const/4 v$register, 0x0
                    :piko_keep_nav_height
                    nop
                    """.trimIndent(),
                )
            }
            enableSettings("removeEmptyBottomSpace")
        }
    }
