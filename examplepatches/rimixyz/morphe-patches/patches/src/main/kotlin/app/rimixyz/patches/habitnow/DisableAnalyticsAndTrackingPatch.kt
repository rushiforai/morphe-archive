package app.rimixyz.patches.habitnow

import app.morphe.patcher.patch.patch
import app.rimixyz.patches.shared.Constants.COMPATIBILITY_HABITNOW
import app.rimixyz.patches.shared.FIREBASE_ANALYTICS_DEACTIVATED_KEY
import app.rimixyz.patches.shared.FIREBASE_CRASHLYTICS_ENABLED_KEY
import app.rimixyz.patches.shared.PERM_ADSERVICES_AD_ID
import app.rimixyz.patches.shared.PERM_ADSERVICES_ATTRIBUTION
import app.rimixyz.patches.shared.PERM_GMS_AD_ID
import app.rimixyz.patches.shared.hardenManifestPrivacy
import app.rimixyz.patches.shared.verifyTarget

private val PRIVACY_META_DATA = mapOf(
    FIREBASE_ANALYTICS_DEACTIVATED_KEY to "true",
    FIREBASE_CRASHLYTICS_ENABLED_KEY to "false",
)

private val ADVERTISING_ID_PERMISSIONS = setOf(
    PERM_GMS_AD_ID,
    PERM_ADSERVICES_AD_ID,
    PERM_ADSERVICES_ATTRIBUTION,
)

/**
 * Patch unificado de privacidade e telemetria do HabitNow 2.5.5.
 *
 * O APK não contém SDK de anúncios: as permissões de ID publicitário são o
 * único vestígio publicitário e são removidas aqui como endurecimento de
 * privacidade, não como remoção de anúncios.
 *
 * A telemetria é desligada no manifesto, usando as chaves oficiais do Firebase
 * já presentes no arquivo: `firebase_analytics_collection_deactivated` passa
 * a `true` e `firebase_crashlytics_collection_enabled` passa a `false`. Isso
 * cobre todos os eventos GA4 (compra, tela, notificação, sign-out, banner de
 * premium etc.) sem tocar nas classes ofuscadas do SDK.
 *
 * Firebase Auth, Storage e Billing são preservados: são usados por conta,
 * backup e compra, e não são coleta de analytics.
 */
@Suppress("unused")
val disableAnalyticsAndTrackingInHabitNowPatch = patch(
    name = "Disable analytics and tracking",
    description = "Disables Firebase Analytics and Crashlytics collection and removes advertising ID permissions.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_HABITNOW)

    execute {
        verifyTarget(COMPATIBILITY_HABITNOW)

        hardenManifestPrivacy(
            patchLabel = "Disable analytics and tracking",
            metaData = PRIVACY_META_DATA,
            removePermissions = ADVERTISING_ID_PERMISSIONS,
        )
    }
}
