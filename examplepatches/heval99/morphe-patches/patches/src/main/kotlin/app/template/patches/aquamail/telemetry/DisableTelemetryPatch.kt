package app.template.patches.aquamail.telemetry

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_AQUAMAIL
import app.template.patches.shared.addInstructionChecked
import app.template.patches.shared.misc.telemetry.forceFirebaseManifestSwitches
import app.template.patches.shared.requireNoBranchTargetAt
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val SHARED_PREFERENCES = "Landroid/content/SharedPreferences;"

/**
 * Makes every SharedPreferences.getBoolean([key], default) read in this method answer false:
 * `const/4 vX, 0x0` right after the move-result that takes the stored value. Any other use of the
 * key, or a branch target on the insert, fails the patch. Returns the number of reads forced.
 */
private fun MutableMethod.forcePrefReadsFalse(key: String): Int {
    val where = "$definingClass->$name"
    val insns = implementation!!.instructions.toList()
    val results = insns.indices.filter { index ->
        ((insns[index] as? ReferenceInstruction)?.reference as? StringReference)?.string == key
    }.map { at ->
        val keyRegister = (insns[at] as OneRegisterInstruction).registerA
        // The first instruction after the const-string that passes or replaces the key register.
        val use = (at + 1 until insns.size).firstOrNull { index ->
            val insn = insns[index]
            (insn is FiveRegisterInstruction &&
                listOf(insn.registerC, insn.registerD, insn.registerE, insn.registerF, insn.registerG)
                    .take(insn.registerCount).contains(keyRegister)) ||
                (insn.opcode.setsRegister() && (insn as? OneRegisterInstruction)?.registerA == keyRegister)
        } ?: throw PatchException("Disable telemetry (Aqua Mail): $where never uses \"$key\"")
        val call = (insns[use] as? ReferenceInstruction)?.reference as? MethodReference
        if (insns[use].opcode != Opcode.INVOKE_INTERFACE || call == null ||
            call.definingClass != SHARED_PREFERENCES || call.name != "getBoolean" ||
            (insns[use] as FiveRegisterInstruction).registerD != keyRegister
        ) {
            throw PatchException("Disable telemetry (Aqua Mail): $where uses \"$key\" outside a getBoolean read")
        }
        if (insns.getOrNull(use + 1)?.opcode != Opcode.MOVE_RESULT) {
            throw PatchException("Disable telemetry (Aqua Mail): $where does not keep the \"$key\" value")
        }
        use + 1
    }
    // From the last read backwards, so the earlier indices stay valid.
    for (moveResult in results.sortedDescending()) {
        requireNoBranchTargetAt(moveResult + 1, "the \"$key\" override")
        addInstructionChecked(
            moveResult + 1,
            "const/4 v${(insns[moveResult] as OneRegisterInstruction).registerA}, 0x0",
        )
    }
    return results.size
}

@Suppress("unused")
val disableTelemetryPatch = bytecodePatch(
    name = "Disable telemetry",
    description = "Turns off analytics, crash reporting and tracking. The app's own switches for usage statistics and crash reports then do nothing."
) {
    compatibleWith(COMPATIBILITY_AQUAMAIL)

    execute {
        // 1. Firebase Analytics, Crashlytics and Sessions, as the values the SDKs read from the
        // manifest. There is no Firebase Performance. Messaging (mail push) is left alone.
        forceFirebaseManifestSwitches(
            app = "Aqua Mail",
            analytics = true,
            crashlytics = true,
            sessions = true,
            performance = false,
        )

        // 2. The app's own privacy switches ("Send usage statistics" / "Send crash reports",
        // default on) read as off inside TrackersHelper, so the app takes its own off path at
        // startup and on every pref change: Firebase Analytics collection off, In-App Messaging
        // not started, the crash service stopped, Adjust disabled, AppsFlyer stopped (its event
        // helper then skips every event) and no automatic Firebase initialisation. The Settings
        // screen reads the keys elsewhere and still shows the stored values.
        val trackers = TrackersHelperPrefsFingerprint.matchAllOrNull().orEmpty()
        if (trackers.none { match ->
                match.method.implementation!!.instructions.any {
                    ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == TRACKERS_INIT_LOG
                }
            }
        ) {
            throw PatchException("Disable telemetry (Aqua Mail): TrackersHelper init (\"$TRACKERS_INIT_LOG\") not found")
        }
        if (trackers.map { it.classDef.type }.distinct().size != 1) {
            throw PatchException(
                "Disable telemetry (Aqua Mail): TrackersHelper pref reads span several classes: " +
                    trackers.map { "${it.classDef.type}->${it.method.name}" },
            )
        }
        trackers.forEach { match ->
            val method = match.method
            for (key in listOf(PREF_ANALYTICS, PREF_CRASH_REPORTS)) {
                if (method.forcePrefReadsFalse(key) == 0) {
                    throw PatchException("Disable telemetry (Aqua Mail): ${method.definingClass}->${method.name} has no \"$key\" read")
                }
            }
        }

        // 3. AppsFlyer is never initialised or started (step 2 only stops it after startup has
        // already started it). AppsFlyerLib.stop() works without init, and the event helper
        // checks isStopped() first.
        AppsFlyerStartFingerprint.method.returnEarly()

        // 4. Adjust is never created: startup calls Adjust.onCreate unconditionally and step 2
        // only disables it afterwards. The SDK's other statics (setEnabled, trackEvent, onResume)
        // log and return while it is not created.
        AdjustCreateFingerprint.method.returnEarly()
    }
}
