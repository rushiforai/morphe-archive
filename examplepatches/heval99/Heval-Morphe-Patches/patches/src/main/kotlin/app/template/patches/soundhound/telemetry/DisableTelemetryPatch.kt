package app.template.patches.soundhound.telemetry

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_SOUNDHOUND
import app.template.patches.shared.addInstructionsChecked
import app.template.patches.shared.isMoveResult
import app.template.patches.shared.misc.telemetry.forceFirebaseManifestSwitches
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

@Suppress("unused")
val disableTelemetryPatch = bytecodePatch(
    name = "Disable telemetry",
    description = "Turns off analytics, crash reporting and tracking."
) {
    compatibleWith(COMPATIBILITY_SOUNDHOUND)

    execute {
        // 1. Firebase Analytics, Crashlytics and Sessions, as the values the SDKs read from the
        // manifest. Messaging (push) is left alone; the app bundles no Firebase Performance.
        forceFirebaseManifestSwitches(
            app = "SoundHound",
            analytics = true,
            crashlytics = true,
            sessions = true,
            performance = false,
        )

        // 2. First-party event logger: no event is queued, so neither the log files nor the
        // Localytics forwarder get any. addLogToQueue stays stock: the logger thread also runs
        // the session sequence bookkeeping through it.
        LoggerBaseLogFingerprint.method.returnEarly()

        // 3. Log file uploader: each queued file counts as sent, so it is deleted unsent and the
        // logger service gets its normal success notice (a failure would schedule retries).
        FileUploaderUploadFileFingerprint.method.returnEarly(true)

        // 4. LoggerMgr's Localytics profile-attribute helpers do nothing (permissions, partner apps,
        // revenue, account state). Two other writers (preferred media provider, play count) still reach
        // Localytics, and the SDK itself keeps running because it delivers the app's push notifications.
        SetLLProfileAttributeStringFingerprint.method.returnEarly()
        SetLLProfileAttributeLongFingerprint.method.returnEarly()

        // 5. Partner-app check: the server's partner list reads as empty, so no installed
        // package is probed or recorded, and the "partners" report is not sent. The rest of the
        // update check (update response, ads flag, LTV settings) stays stock.
        UpdatePartnersFingerprint.method.addInstructionsChecked(
            0,
            """
                invoke-static {}, Ljava/util/Collections;->emptyList()Ljava/util/List;
                move-result-object v0
                return-object v0
            """,
        )
        val update = PartnersUploadFingerprint.method
        val upload = PartnersUploadFingerprint.instructionMatches[1].index
        val instructions = update.implementation!!.instructions.toList()
        val call = instructions[upload]
        val target = (call as? ReferenceInstruction)?.reference as? MethodReference
        if (call.opcode != Opcode.INVOKE_INTERFACE || target?.name != "makeRequest") {
            throw PatchException("Disable telemetry: the \"partners\" report in ${update.definingClass}->update is not an interface makeRequest call")
        }
        if (instructions.getOrNull(upload + 1)?.opcode?.isMoveResult == true) {
            throw PatchException("Disable telemetry: ${update.definingClass}->update now uses the \"partners\" report result")
        }
        // The call's result is unused; without it the retry loop falls through to its exit.
        update.replaceInstruction(upload, "nop")

        // 6. Facebook SDK (sign-in only): no automatic app events and no advertiser id.
        FacebookAutoLogEventsFingerprint.method.returnEarly(false)
        FacebookAdvertiserIdFingerprint.method.returnEarly(false)
    }
}
