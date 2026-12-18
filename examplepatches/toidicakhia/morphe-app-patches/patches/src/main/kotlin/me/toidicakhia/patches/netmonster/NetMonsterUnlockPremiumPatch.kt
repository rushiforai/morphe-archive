package me.toidicakhia.patches.netmonster

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11n
import me.toidicakhia.patches.shared.Constants.NETMONSTER_COMPATIBILITY

@Suppress("unused")
val netMonsterUnlockPremiumPatch = bytecodePatch(
    name = "Unlock Premium",
    description = "Unlocks all premium features.",
    default = true
) {
    compatibleWith(NETMONSTER_COMPATIBILITY)

    // The repacked app only starts with the PairIP license check bypassed,
    // so premium unlock always pulls it in.
    dependsOn(netMonsterBypassPairIpPatch)

    execute {
        // ── isPremium flow → always emit true ────────────────────────────────
        // ebgn.emit() maps the Adapty subscription list to Boolean. Its first
        // const/4 initializes the result to false; forcing it to true makes the
        // StateFlow premium even when the subscription list is empty.
        SubscriptionActiveFlowFingerprint.match().method.apply {
            val methodImplementation = implementation
                ?: throw PatchException("Subscription flow collector has no implementation")
            val index = methodImplementation.instructions.indexOfFirst {
                (it as? BuilderInstruction11n)?.narrowLiteral == 0
            }
            if (index == -1) {
                throw PatchException("Could not find premium flag initializer")
            }
            val instruction = methodImplementation.instructions[index] as BuilderInstruction11n
            replaceInstruction(
                index,
                BuilderInstruction11n(Opcode.CONST_4, instruction.registerA, 1)
            )
        }

        // ── Settings "Active/Inactive" display ───────────────────────────────
        // More screen renders "Active till ..." only when the expiry is non-null.
        // Inject a far-future date when the subscription list is empty.
        SubscriptionExpiryDisplayFingerprint.match().method.addInstructions(
            0,
            """
            move-object/from16 v2, p0
            if-nez v2, :skip_expiry
            sget-object v0, Ljava/time/ZoneOffset;->UTC:Ljava/time/ZoneOffset;
            invoke-static {v0}, Ljava/time/OffsetDateTime;->now(Ljava/time/ZoneId;)Ljava/time/OffsetDateTime;
            move-result-object v2
            const-wide/16 v0, 0x32
            invoke-virtual {v2, v0, v1}, Ljava/time/OffsetDateTime;->plusYears(J)Ljava/time/OffsetDateTime;
            move-result-object v2
            move-object/from16 p0, v2
            :skip_expiry
            """.trimIndent()
        )
    }
}
