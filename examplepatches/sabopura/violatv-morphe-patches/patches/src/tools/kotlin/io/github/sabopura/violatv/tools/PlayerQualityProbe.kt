package io.github.sabopura.violatv.tools

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.string
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

/** The Android player's choice of a quality by name. */
private object PlayerQualityProbeByName : Fingerprint(
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Z"),
    filters = listOf(
        string("auto"),
        methodCall(definingClass = "Lcom/amazonaws/ivs/player/Player;", name = "getQualities"),
        methodCall(definingClass = "Lcom/amazonaws/ivs/player/Quality;", name = "getName"),
    ),
)

/** The player's read of the quality saved for a kind of video. */
private object PlayerQualityProbeSaved : Fingerprint(
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
    filters = listOf(string("auto"), string("video_quality"), methodCall(definingClass = "Ljava/lang/String;", name = "concat")),
)

/**
 * Only in the gates' measurements (it never ships): logs, under the tag ViolaTVProbe, each name the
 * Android player is asked to pick a quality by, and each saved quality the player reads, so a
 * measurement can tell which quality D1 starts at.
 */
@Suppress("unused")
val playerQualityProbePatch = bytecodePatch(name = "ViolaTV gates: log player quality", default = false) {
    execute {
        val method = PlayerQualityProbeByName.match().method
        method.addInstructionsWithLabels(
            0,
            """
                if-eqz p1, :violatv_probe_done
                const-string v0, "ViolaTVProbe quality"
                invoke-static {v0, p1}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I
            """,
            ExternalLabel("violatv_probe_done", method.getInstruction(0)),
        )
        val saved = PlayerQualityProbeSaved.match().method
        val returns = saved.implementation!!.instructions.withIndex().filter { it.value.opcode == Opcode.RETURN_OBJECT }.map { it.index }
        for (at in listOf(returns.last())) {
            val value = (saved.getInstruction(at) as OneRegisterInstruction).registerA
            saved.addInstructions(
                at,
                """
                    const-string v1, "ViolaTVProbe saved"
                    invoke-static {v1, v$value}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I
                """,
            )
        }
    }
}
