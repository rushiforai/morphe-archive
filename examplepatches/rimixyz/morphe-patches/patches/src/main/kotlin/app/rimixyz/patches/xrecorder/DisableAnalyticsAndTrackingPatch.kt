package app.rimixyz.patches.xrecorder

import app.morphe.patcher.patch.patch
import app.rimixyz.patches.shared.Constants.COMPATIBILITY_XRECORDER
import app.rimixyz.patches.shared.FIREBASE_ANALYTICS_DEACTIVATED_KEY
import app.rimixyz.patches.shared.FIREBASE_CRASHLYTICS_ENABLED_KEY
import app.rimixyz.patches.shared.PERM_ADSERVICES_AD_ID
import app.rimixyz.patches.shared.PERM_ADSERVICES_ATTRIBUTION
import app.rimixyz.patches.shared.PERM_ADSERVICES_TOPICS
import app.rimixyz.patches.shared.PERM_GMS_AD_ID
import app.rimixyz.patches.shared.hardenManifestPrivacy
import app.rimixyz.patches.shared.noOpVoid
import app.rimixyz.patches.shared.verifyTarget

private val PRIVACY_META_DATA = mapOf(
    FIREBASE_ANALYTICS_DEACTIVATED_KEY to "true",
    FIREBASE_CRASHLYTICS_ENABLED_KEY to "false",
)

private val ADVERTISING_ID_PERMISSIONS = setOf(
    PERM_GMS_AD_ID,
    PERM_ADSERVICES_AD_ID,
    PERM_ADSERVICES_ATTRIBUTION,
    PERM_ADSERVICES_TOPICS,
)

/**
 * Corta telemetria do XRecorder 2.5.6.1:
 *  - manifest: desativa Firebase Analytics e Crashlytics pelas chaves oficiais
 *    e remove permissões de ID publicitário;
 *  - `n12.j`: não registra userSample nem chama FirebaseAnalytics.c;
 *  - `n12.n` e `n12.m`: não emitem logEvent (eventos ProClick, IAP e PV passam por aqui);
 *  - `x8.f`: não envia exceções ao Crashlytics.
 *
 * Firebase Billing, Firebase Auth e Google Play Services são preservados.
 * Remote Config fica em patch separado (Disable remote config).
 */
@Suppress("unused")
val disableTrackingInXRecorderPatch = patch(
    name = "Disable analytics and tracking",
    description = "Disables Firebase Analytics, Crashlytics, and advertising ID permissions.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_XRECORDER)

    execute {
        verifyTarget(COMPATIBILITY_XRECORDER)

        hardenManifestPrivacy(
            patchLabel = "Disable analytics and tracking",
            metaData = PRIVACY_META_DATA,
            removePermissions = ADVERTISING_ID_PERMISSIONS,
        )

        AnalyticsInitFingerprint.noOpVoid()
        AnalyticsEventFingerprint.noOpVoid()
        AnalyticsBundleEventFingerprint.noOpVoid()
        CrashlyticsFingerprint.noOpVoid()
    }
}
