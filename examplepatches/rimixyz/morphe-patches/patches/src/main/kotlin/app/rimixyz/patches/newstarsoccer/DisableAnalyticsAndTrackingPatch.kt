package app.rimixyz.patches.newstarsoccer

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.rimixyz.patches.shared.Constants.COMPATIBILITY_NEWSTARSOCCER
import app.rimixyz.patches.shared.FIREBASE_ANALYTICS_DEACTIVATED_KEY
import app.rimixyz.patches.shared.PERM_ADSERVICES_AD_ID
import app.rimixyz.patches.shared.PERM_GMS_AD_ID
import app.rimixyz.patches.shared.hardenManifestPrivacy
import app.rimixyz.patches.shared.noOpVoid
import app.rimixyz.patches.shared.verifyTarget

private val PRIVACY_META_DATA = mapOf(
    FIREBASE_ANALYTICS_DEACTIVATED_KEY to "true",
)

private val ADVERTISING_ID_PERMISSIONS = setOf(
    PERM_GMS_AD_ID,
    PERM_ADSERVICES_AD_ID,
)

/**
 * Patch unificado de privacidade e telemetria para o New Star Soccer 4.34.
 *
 * Reúne em um único patch:
 *  - Firebase Analytics: adiciona `firebase_analytics_collection_deactivated=true` no manifesto.
 *  - Identificador publicitário: remove `AD_ID` e `ACCESS_ADSERVICES_AD_ID` do manifesto.
 *  - Flurry Analytics: neutraliza `BBFlurry.onStartSession`.
 *  - Flurry startup measurement: neutraliza `FlurryContentProvider.onCreate` e `query` (retorna
 *    `null` com segurança sem remover o componente do manifesto).
 */
@Suppress("unused")
val disableAnalyticsAndTrackingInNssPatch = patch(
    name = "Disable analytics and tracking",
    description = "Disables Firebase Analytics, Flurry analytics and startup measurement, and removes Advertising ID permissions.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_NEWSTARSOCCER)

    execute {
        verifyTarget(COMPATIBILITY_NEWSTARSOCCER)

        // 1. Flurry analytics session.
        FlurrySessionStartFingerprint.noOpVoid()

        // 2. Flurry startup measurement provider (onCreate -> true, query -> null).
        FlurryProviderOnCreateFingerprint.method.addInstructions(
            0,
            """
                const/4 v3, 0x1
                return v3
            """.trimIndent(),
        )
        FlurryProviderQueryFingerprint.method.addInstructions(
            0,
            """
                const/4 v1, 0x0
                return-object v1
            """.trimIndent(),
        )

        // 3. Firebase Analytics flag + remoção das permissões AD_ID no AndroidManifest.xml.
        hardenManifestPrivacy(
            patchLabel = "Disable analytics and tracking",
            metaData = PRIVACY_META_DATA,
            removePermissions = ADVERTISING_ID_PERMISSIONS,
            requireAnyPermissionPresent = true,
        )
    }
}
