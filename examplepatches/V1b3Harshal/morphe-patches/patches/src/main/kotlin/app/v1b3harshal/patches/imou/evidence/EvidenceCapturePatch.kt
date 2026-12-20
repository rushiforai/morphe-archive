package app.v1b3harshal.patches.imou.evidence

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import app.v1b3harshal.patches.imou.shared.Constants.COMPATIBILITY_IMOU
import app.v1b3harshal.patches.imou.shared.mutableImouMethod
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction

/**
 * Preserves raw .dav parts before LCMediaMp4CombineManager consumes them and
 * wires the DUMP-protected probe/capture trigger into the stock WorkManager
 * DiagnosticsReceiver (visible to PackageManager under Morphe mounts).
 */
@Suppress("unused")
val imouEvidenceCapturePatch = bytecodePatch(
    name = "Capture raw .dav evidence",
    description = "Captures raw .dav parts and manifests before MP4 combine and exposes "
        + "the root-only ACTION_PROBE/ACTION_CAPTURE trigger in Imou Life 10.10.0.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_IMOU)
    extendWith("extensions/imou-evidence.mpe")

    execute {
        // Hook worker c.x() immediately before combineMp4Files(getSaveFilePath()).
        val worker = mutableImouMethod(
            "Lcom/android/lc/download/api/work/c;",
            "x",
            "",
            "V",
        )
        val combine = "Lcom/lc/lcsdk/transcode/LCMediaMp4CombineManager;->combineMp4Files(Ljava/lang/String;)V"
        val savePath = "Lcom/android/lc/download/api/entity/LCDownloadTask;->getSaveFilePath()Ljava/lang/String;"
        val taskField = "Lcom/android/lc/download/api/work/c;->b:Lcom/android/lc/download/api/entity/LCDownloadTask;"
        val instructions = worker.implementation!!.instructions
        val combineIndex = instructions.indexOfFirst { insn ->
            insn is ReferenceInstruction && insn.reference.toString() == combine
        }
        check(combineIndex >= 0) { "Imou combineMp4Files call not found" }
        val saveIndex = (0 until combineIndex).lastOrNull { index ->
            val insn = instructions[index]
            insn is ReferenceInstruction && insn.reference.toString() == savePath
        }
        check(saveIndex != null) { "Imou getSaveFilePath call not found" }
        // Insert before the task-field load, not after getSaveFilePath's result:
        // the original code keeps the save path in v0 for combineMp4Files.
        val loadIndex = (0..saveIndex).lastOrNull { index ->
            val insn = instructions[index]
            insn is ReferenceInstruction && insn.reference.toString() == taskField
        }
        check(loadIndex != null) { "Imou download task field load not found" }
        worker.addInstructions(
            loadIndex,
            """
                invoke-static {}, LFb/c;->b()Landroid/content/Context;
                move-result-object v0
                iget-object v1, p0, Lcom/android/lc/download/api/work/c;->b:Lcom/android/lc/download/api/entity/LCDownloadTask;
                invoke-static {v0, v1}, Lcom/mm/android/evidence/EvidenceKeeper;->capture(Landroid/content/Context;Ljava/lang/Object;)Ljava/lang/String;
                move-result-object v0
            """.trimIndent(),
        )

        // Route evidence actions through the stock DUMP-protected receiver.
        val diagnostics = mutableImouMethod(
            "Landroidx/work/impl/diagnostics/DiagnosticsReceiver;",
            "onReceive",
            "Landroid/content/Context;Landroid/content/Intent;",
            "V",
        )
        diagnostics.addInstructionsWithLabels(
            0,
            """
                invoke-static {p0, p1, p2}, Lcom/mm/android/evidence/EvidenceTriggerReceiver;->handleBroadcast(Landroid/content/BroadcastReceiver;Landroid/content/Context;Landroid/content/Intent;)Z
                move-result v0
                if-eqz v0, :orig
                return-void
            """.trimIndent(),
            ExternalLabel("orig", diagnostics.getInstruction(0)),
        )
    }
}
