/*
 * Original patch for this bundle, 2026.
 *
 * The manifest-flag and permission-removal approach is shared with the FolderSync "Disable
 * tracking" and Nova Launcher "Disable telemetry" patches in this repository.
 */

package dev.hyzor.patches.trakt.tracking

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import com.android.tools.smali.dexlib2.Opcode
import dev.hyzor.patches.trakt.shared.Constants.CRASHLYTICS_COLLECTION_GETTER
import dev.hyzor.patches.trakt.shared.Constants.CRASHLYTICS_PREFS
import dev.hyzor.patches.trakt.shared.Constants.FIREBASE_ANALYTICS

/**
 * `FirebaseAnalytics.logEvent(String, Bundle)V` — the one method every analytics event in the
 * app goes through.
 *
 * The generated tracker classes plus the queued `HalSendWorker` flush all end here.
 * Hooking the SDK method instead of each tracker means one instruction covers events that
 * do not exist yet.
 *
 * R8 renames the SDK's own methods along with the app's (`a(String, Bundle)V` in 3.34.1), so
 * the fingerprint deliberately omits the method name and pins the class plus the argument
 * shape. `logEvent(String, Bundle)` is the only `(String, Bundle)V` method on the class, so a
 * future overload fails the apply under `--validate` rather than patching the wrong one.
 */
object FirebaseLogEventFingerprint : Fingerprint(
    definingClass = FIREBASE_ANALYTICS,
    returnType = "V",
    parameters = listOf(
        "Ljava/lang/String;",
        "Landroid/os/Bundle;",
    ),
)

/**
 * `i33.p()Z` — Crashlytics' `isCollectionEnabled()`, the flag every collection decision reads
 * (`c23.p()Z` in 3.32.0, `m13.p()Z` in 3.31.0; each letter is a different class in the next
 * build).
 *
 * The manifest flag alone is not enough here: `TraktApplication.onCreate` calls
 * `FirebaseCrashlytics.setCrashlyticsCollectionEnabled(true)` (inlined, so there is no call to
 * hook), which sets this manager's in-memory override to `true` and rewrites the
 * `firebase_crashlytics_collection_enabled` preference — overriding the manifest value on the
 * next start too. Forcing the getter itself to `false` is one instruction that no runtime
 * override can undo.
 *
 * The method reads the `i` field (the `Boolean` override, typed `Object` in 3.34.1's merged
 * class) in every variant, which distinguishes it from the class's other `Z` getters; `p` is
 * R8 output and moves with the SDK, like `FirebaseAnalytics`'s `logEvent` above. The getter
 * also logs through `r(Z)` ("Crashlytics automatic data collection …"), which is what makes
 * `i33.p()` identifiable even though 3.34.1's `i33` is an R8-merged class.
 */
object CrashlyticsCollectionFingerprint : Fingerprint(
    definingClass = CRASHLYTICS_PREFS,
    name = CRASHLYTICS_COLLECTION_GETTER,
    returnType = "Z",
    parameters = emptyList(),
    filters = listOf(
        fieldAccess(
            opcode = Opcode.IGET_OBJECT,
            definingClass = CRASHLYTICS_PREFS,
            name = "i",
        ),
    ),
)
