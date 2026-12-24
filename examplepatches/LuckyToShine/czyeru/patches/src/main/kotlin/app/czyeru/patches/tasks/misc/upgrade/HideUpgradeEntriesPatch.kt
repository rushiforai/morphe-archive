package app.czyeru.patches.tasks.misc.upgrade

import app.czyeru.patches.shared.Constants.COMPATIBILITY_TASKS
import app.czyeru.util.addInstructionsWithLabels
import app.czyeru.util.getReference
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction30t
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

@Suppress("unused")
val hideUpgradeEntriesPatch = bytecodePatch(
    name = "Hide upgrade entries",
    description = "Hides the Upgrade card at the top of Settings and the donate banner in the task list. " +
        "Paid features stay locked; the account and subscription cards still show.",
    default = true
) {
    compatibleWith(COMPATIBILITY_TASKS)

    execute {
        // Settings: treat ProCardState.Upgrade as no card. The composable already skips a null state.
        MainSettingsScreenFingerprint.method.apply {
            addInstructionsWithLabels(
                0,
                """
                    sget-object v0, $PRO_CARD_STATE_UPGRADE->INSTANCE:$PRO_CARD_STATE_UPGRADE
                    move-object/from16 v1, p1
                    if-ne v1, v0, :keep
                    const/4 v0, 0x0
                    move-object/from16 p1, v0
                """,
                ExternalLabel("keep", getInstruction(0))
            )
        }

        BegForMoneyBannerFingerprint.method.skipBannerBranch(BANNER_BEG_FOR_MONEY)
    }
}

/**
 * Turns `sget-object vX, <banner>->INSTANCE; goto :pick` in the task list's banner `when` into a jump to the
 * next condition, so the banners after it are still checked. Also used by "Hide what's new".
 */
internal fun MutableMethod.skipBannerBranch(banner: String) {
    val bannerIndex = instructions.indexOfFirst { insn ->
        insn.opcode == Opcode.SGET_OBJECT &&
            insn.getReference<FieldReference>()?.let { it.definingClass == banner && it.name == "INSTANCE" } == true
    }
    if (bannerIndex < 0) throw PatchException("Banner $banner not found in the task list's banner choice.")

    val pick = instructions.getOrNull(bannerIndex + 1)
    if (pick == null || pick.opcode !in setOf(Opcode.GOTO, Opcode.GOTO_16, Opcode.GOTO_32)) {
        throw PatchException("Banner $banner is not followed by a jump; the banner choice has changed.")
    }

    // The instruction after the jump is where the next condition starts.
    replaceInstruction(bannerIndex, BuilderInstruction30t(Opcode.GOTO_32, implementation!!.newLabelForIndex(bannerIndex + 2)))
}
