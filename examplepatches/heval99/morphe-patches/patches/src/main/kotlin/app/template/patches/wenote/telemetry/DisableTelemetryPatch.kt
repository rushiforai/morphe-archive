package app.template.patches.wenote.telemetry

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.COMPATIBILITY_WENOTE
import app.template.patches.shared.addInstructionChecked
import app.template.patches.shared.misc.telemetry.forceFirebaseManifestSwitches
import app.template.patches.shared.requireNoBranchTargetAt
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

@Suppress("unused")
val disableTelemetryPatch = bytecodePatch(
    name = "Disable telemetry",
    description = "Turns off analytics and crash reporting.",
) {
    compatibleWith(COMPATIBILITY_WENOTE)

    execute {
        // 1. Firebase Analytics (and the ad ID), Crashlytics and Sessions read their manifest
        // switches as off, in the bytecode (no resource re-encode, rule 12). This also silences the
        // app's own event and user-property logger, which only forwards to Firebase Analytics.
        // Firebase Performance is not bundled; Remote Config and Messaging are left alone.
        forceFirebaseManifestSwitches(
            app = "WeNote",
            analytics = true,
            crashlytics = true,
            sessions = true,
            performance = false,
        )

        // 2. The affiliate server's app_access ping: until four pings were answered, every main
        // screen start posts the install's random unique id to a.wenote.me/app_access. The answer is
        // only counted, nothing reads it back, so this is usage reporting for the affiliate
        // program. The saved count is read as Integer.MAX_VALUE right after getInt, so the
        // "count < threshold" check fails and the ping is never queued; the stored count is not
        // changed. Left alone: the affiliate signup and claim calls (user-started) and the
        // notification.wenote.me / cloud-notification.wenote.me signups (push token registration).
        val method = AppAccessGateFingerprint.method
        val insns = method.implementation!!.instructions.toList()
        val keyAt = insns.indexOfFirst {
            ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == APP_ACCESS_COUNT_KEY
        }
        val readAt = (keyAt + 1..minOf(keyAt + 3, insns.lastIndex)).firstOrNull { index ->
            val call = (insns[index] as? ReferenceInstruction)?.reference as? MethodReference
            insns[index].opcode == Opcode.INVOKE_INTERFACE && call?.definingClass == "Landroid/content/SharedPreferences;" &&
                call.name == "getInt"
        } ?: throw PatchException("Disable telemetry: no SharedPreferences.getInt right after \"$APP_ACCESS_COUNT_KEY\"")
        val moveResult = insns.getOrNull(readAt + 1)
        if (moveResult?.opcode != Opcode.MOVE_RESULT) {
            throw PatchException("Disable telemetry: the app_access count read is not followed by move-result")
        }
        val count = (moveResult as OneRegisterInstruction).registerA
        // The count must feed a plain "count < threshold" branch (if-lt count, limit) right after,
        // otherwise a forced maximum would not mean "already sent".
        val branch = insns.subList(readAt + 2, minOf(readAt + 5, insns.size)).firstOrNull { it.opcode in BRANCH_OPCODES }
        if (branch?.opcode != Opcode.IF_LT || (branch as TwoRegisterInstruction).registerA != count) {
            throw PatchException("Disable telemetry: expected if-lt v$count after the app_access count read, found ${branch?.opcode}")
        }
        method.requireNoBranchTargetAt(readAt + 2, "Disable telemetry: app_access count")
        method.addInstructionChecked(readAt + 2, "const v$count, 0x7fffffff")
    }
}

// dexlib's Opcode.name is the smali name ("if-lt"), so branch opcodes are listed explicitly.
private val BRANCH_OPCODES = setOf(
    Opcode.IF_EQ, Opcode.IF_NE, Opcode.IF_LT, Opcode.IF_GE, Opcode.IF_GT, Opcode.IF_LE,
    Opcode.IF_EQZ, Opcode.IF_NEZ, Opcode.IF_LTZ, Opcode.IF_GEZ, Opcode.IF_GTZ, Opcode.IF_LEZ,
)
