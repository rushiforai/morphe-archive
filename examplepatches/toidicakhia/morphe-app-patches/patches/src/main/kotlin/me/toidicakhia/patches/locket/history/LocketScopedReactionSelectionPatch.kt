package me.toidicakhia.patches.locket.history

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.matchSingle
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import me.toidicakhia.patches.locket.LocketCategories
import me.toidicakhia.patches.locket.LocketHistoryViewerLayoutFingerprint
import me.toidicakhia.patches.locket.LocketMainApplicationOnCreateFingerprint
import me.toidicakhia.patches.locket.extra.locketExtraMenuPatch
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private object ScopedReactionSingleCallbackFingerprint : Fingerprint(
    definingClass = "Lqd;",
    name = "e",
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;", "D", "Z", "Ljava/lang/String;"),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
)

private const val REACTIONS = "Lme/toidicakhia/extension/locket/reactions/ScopedReactionNativeBridge;"

/** Substitutes only qd.e's explicit emoji argument; native sending and its guards stay unchanged. */
val locketScopedReactionSelectionPatch = patch(
    name = "Reactions by friend & Locket",
    description = "Per-Locket and per-friend choose-as-you-tap reaction preferences. No automatic sending.",
    default = false,
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.HISTORY)
    dependsOn(locketExtraMenuPatch)
    extendWith("extensions/extension.mpe")

    execute {
        val application = LocketMainApplicationOnCreateFingerprint.matchSingle().method
        val superCall = application.instructions.indexOfFirst {
            (it as? ReferenceInstruction)?.reference?.toString() ==
                "Landroid/app/Application;->onCreate()V"
        }
        application.addInstruction(superCall + 1,
            "invoke-static {p0}, $REACTIONS->initialize(Landroid/content/Context;)V")

        val viewer = LocketHistoryViewerLayoutFingerprint.matchSingle().method
        val instructions = viewer.instructions.toList()
        val reads = instructions.indices.filter {
            instructions[it].opcode == Opcode.IGET_OBJECT &&
                (instructions[it] as? ReferenceInstruction)?.reference?.toString() == "Lno7;->B0:Lhm7;"
        }
        val moment = reads.singleOrNull()?.let { instructions[it] as OneRegisterInstruction }
            ?: throw PatchException("Expected one exact active History moment read")
        viewer.addInstruction(reads.single() + 1,
            "invoke-static {v${moment.registerA}}, $REACTIONS->onActiveMomentComposed(Ljava/lang/Object;)V")

        val single = ScopedReactionSingleCallbackFingerprint.matchSingle().method
        val allocation = single.instructions.indexOfFirst {
            it.opcode == Opcode.NEW_INSTANCE &&
                (it as? ReferenceInstruction)?.reference?.toString() == "Lnd;"
        }
        if (allocation < 0) throw PatchException("Expected stock nd construction after qd.e guards")
        single.addInstructions(allocation, """
            invoke-static {p1, p2}, $REACTIONS->selectForExplicitMoment(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;
            move-result-object p2
        """.trimIndent())
    }
}
