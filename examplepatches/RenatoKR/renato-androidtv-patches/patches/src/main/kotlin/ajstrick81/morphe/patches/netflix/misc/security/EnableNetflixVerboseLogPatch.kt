package ajstrick81.morphe.patches.netflix.misc.security

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import ajstrick81.morphe.patches.netflix.shared.Constants
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction

// ─────────────────────────────────────────────────────────────────────────────
// Enable Netflix's internal Log.d/i/v output (RECON ONLY, default OFF).
//
// com.netflix.mediaclient.Log gates every d/i/v call on two static booleans
// (INotificationSideChannel = isLoggable, cancelAll) plus a level int. In
// release builds INotificationSideChannel stays false, so startup-flow logs
// ("Init service attempt", "serviceAttach", "gibbonStartup", ...) never reach
// logcat. This patch flips both booleans to true right after the <clinit>
// sput that assigns cancelAll, making the whole startup flow visible in
// logcat for emulator/device recon. Ungated Log.w/e variants are unaffected.
// ─────────────────────────────────────────────────────────────────────────────
@Suppress("unused")
val enableNetflixVerboseLogPatch = bytecodePatch(
    name = "Enable Netflix verbose log (recon)",
    description = "Forces Netflix Log d/i/v on so startup-flow logs reach logcat. Recon only.",
    default = false,
) {
    compatibleWith(Constants.COMPATIBILITY)

    execute {
        // Anchor generically on sput-boolean writes to Log's boolean fields
        // in <clinit> (field names re-minify per build — cancelAll is gone
        // on 29005). Force every such field true after the last sput.
        // Recon-only: skip quietly when nothing matches.
        val clinit = LogClinitFingerprint.methodOrNull
        if (clinit == null) {
            println("enableNetflixVerboseLogPatch: Log.<clinit> not found, skipped")
        } else {
            val insns = clinit.implementation!!.instructions
            val boolFields = mutableListOf<String>()
            var lastSput = -1
            insns.forEachIndexed { idx, insn ->
                if (insn.opcode.name == "sput-boolean") {
                    val ref = (insn as? ReferenceInstruction)?.reference?.toString()
                    if (ref != null && ref.contains("Log;->") && ref.endsWith(":Z")) {
                        if (ref !in boolFields) boolFields += ref
                        lastSput = idx
                    }
                }
            }
            if (lastSput < 0 || boolFields.isEmpty()) {
                println("enableNetflixVerboseLogPatch: no Log boolean sput in <clinit> (field drift), skipped")
            } else {
                val smali = buildString {
                    append("const/4 v0, 0x1\n")
                    boolFields.forEachIndexed { i, f ->
                        append("sput-boolean v0, $f")
                        if (i < boolFields.size - 1) append("\n")
                    }
                }
                clinit.addInstructions(lastSput + 1, smali)
                println("enableNetflixVerboseLogPatch: Log gates forced on ($boolFields) after sput index $lastSput")
            }
        }
    }
}
