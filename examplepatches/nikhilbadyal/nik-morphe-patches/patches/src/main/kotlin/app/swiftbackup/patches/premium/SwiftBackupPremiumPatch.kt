package app.swiftbackup.patches.premium

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.util.indexOfFirstInstructionReversedOrThrow
import app.morphe.util.returnEarly
import app.swiftbackup.patches.shared.Constants.COMPATIBILITY_SWIFTBACKUP
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

/**
 * Login-free premium: V.getA→true + auth-state root never null (offline anon seed) + schedule bridge ignores false.
 * The seed writes the null-return register itself (it moved from v1 in 5.1.0 to v0 in 5.1.1) and borrows
 * one other low register for V.INSTANCE; schedule early-return sits before monitor-enter (no deadlock).
 * See analysis/swiftbackup/notes/offline-premium.md.
 */
@Suppress("unused")
val swiftBackupPremiumPatch = bytecodePatch(
    name = "Swift Backup Premium Unlock",
    description = "Unlocks all Premium features.",
    default = true
) {
    compatibleWith(COMPATIBILITY_SWIFTBACKUP)

    execute {
        PremiumGateFingerprint.method.returnEarly(true)

        val authMethod = AuthStateRootFingerprint.method
        // LAST return-object is the null path; mint resolved at patch time (no obfuscated names hardcoded).
        val nullReturnIndex =
            authMethod.indexOfFirstInstructionReversedOrThrow(Opcode.RETURN_OBJECT)
        val mint = OfflineAnonMintFingerprint.method
        val mintRef = "${mint.definingClass}->${mint.name}()${mint.returnType}"
        val user = authMethod.getInstruction<OneRegisterInstruction>(nullReturnIndex).registerA
        val scratch = if (user == 0) 1 else 0
        // The null return is a branch target (:cond_2). Inserting before it would leave the label on the
        // return and make the seed unreachable, so replace the return in place (the label stays on index)
        // and re-emit it after the seed.
        authMethod.replaceInstruction(nullReturnIndex, "invoke-static {}, $mintRef")
        authMethod.addInstructions(nullReturnIndex + 1, """
            move-result-object v$user
            sget-object v$scratch, Lorg/swiftapps/swiftbackup/common/V;->INSTANCE:Lorg/swiftapps/swiftbackup/common/V;
            invoke-virtual {v$scratch, v$user}, Lorg/swiftapps/swiftbackup/common/V;->setNon(Lorg/swiftapps/swiftbackup/anonymous/MFirebaseUser;)V
            return-object v$user
        """.trimIndent())
        println("SwiftBackup: seeded offline anon in auth-state root via $mintRef")

        ScheduleEnableGuardFingerprint.method.addInstructionsWithLabels(0, """
            if-nez p1, :keep_enabled
            return-void
            :keep_enabled
            nop
        """.trimIndent())
        println("SwiftBackup: schedule-engine bridge now ignores false (schedule engine hardening)")
    }
}
