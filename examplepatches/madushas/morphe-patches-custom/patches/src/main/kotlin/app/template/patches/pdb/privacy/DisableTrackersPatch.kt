package app.template.patches.pdb.privacy

import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.template.patches.pdb.PdbAnchors
import app.template.patches.pdb.applyPdbTrackerDisables
import app.template.patches.shared.Constants.PDB_COMPATIBILITY
import app.template.patches.shared.enablePhaseAiStatus
import app.template.patches.shared.patchLog

/**
 * Removes third-party telemetry at the manifest layer while keeping features:
 *
 *  - Google Analytics for Firebase measurement receiver/service/job service:
 *    `android:enabled=false`.
 *  - Yandex AppMetrica telemetry service/provider: disabled. AppMetrica is only
 *    used by the ad/Varioqub modules here; Pdb's own code has no direct calls.
 *  - Firebase Analytics/Perf/Crashlytics/In-App Messaging keep their components
 *    (Pdb calls FirebaseCrashlytics at startup, so deleting the registrars
 *    would crash) but their documented collection opt-out meta-data is set to
 *    false. Sessions still initialise but stop uploading once Analytics is off.
 *  - AD_ID / AdServices / install-referrer ad-identifier permissions are removed.
 *
 * Deliberately kept: FirebaseInitProvider, Firebase Messaging receiver/service
 * and DataTransport (push notifications are a real feature), and Pdb's own
 * backend endpoints. Pdb's own metrics uploads are stopped by the separate
 * "Disable first-party analytics" bytecode patch.
 */
@Suppress("unused")
val pdbDisableTrackersPatch = patch(
    name = "Disable third-party trackers",
    description = "Disables Google Analytics measurement and Yandex AppMetrica components, " +
        "turns off Firebase Analytics/Performance/Crashlytics/In-App Messaging collection via " +
        "official opt-out flags, and removes AD_ID/AdServices/install-referrer permissions. " +
        "Firebase Messaging and Pdb's own account/chat endpoints stay intact.",
    default = true,
) {
    category("Privacy")
    compatibleWith(PDB_COMPATIBILITY)
    extendWith("extensions/extension.mpe")

    execute {
        enablePhaseAiStatus("${PdbAnchors.EXTENSION_PREFIX}PdbSettingsStatus;", "trackers")
        var handled = emptyList<String>()
        document("AndroidManifest.xml").use { doc ->
            handled = applyPdbTrackerDisables(doc)
        }
        val missing = PdbAnchors.TRACKER_COMPONENTS.filterNot { it in handled }
        if (missing.isNotEmpty()) {
            throw IllegalStateException(
                "Pdb tracker components not found: ${missing.joinToString()} — re-audit the 2.145.0 manifest",
            )
        }
        patchLog("Pdb Disable third-party trackers: ${handled.size} manifest entries updated")
    }
}
