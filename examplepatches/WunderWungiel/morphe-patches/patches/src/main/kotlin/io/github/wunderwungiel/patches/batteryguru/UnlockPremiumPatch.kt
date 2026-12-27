package io.github.wunderwungiel.patches.batteryguru

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import com.android.tools.smali.dexlib2.Opcode

/**
 * The screens, the ad gate and the always-on display observe one flag. This publishes it as true, also once at startup,
 * because nothing publishes it when Play billing never connects. Purchases and stored data stay as they are.
 */
@Suppress("unused")
val unlockPremiumPatch = patch(
    name = "Unlock premium",
    description = "Unlocks Battery Guru Premium, which also removes ads.",
    default = true,
) {
    compatibleWith(BatteryGuruBuild.compatibility)
    dependsOn(analyzedBuildCheck)

    execute {
        val publish = PublishPremiumFingerprint.method
        publish.addInstructions(0, "sget-object p1, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;")

        val constructor = BillingConstructorFingerprint.method
        val returns = constructor.instructions.withIndex().filter { it.value.opcode == Opcode.RETURN_VOID }
        // From the end, so that the earlier indices stay valid.
        returns.map { it.index }.asReversed().forEach { index ->
            constructor.addInstructionsAtControlFlowLabel(
                index,
                """
                    const/4 v0, 0x0
                    invoke-virtual { p0, v0 }, ${publish.definingClass}->${publish.name}(Ljava/lang/Boolean;)V
                """,
            )
        }
    }
}
