package app.rimixyz.patches.mytherapy

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.rimixyz.patches.shared.Constants.COMPATIBILITY_MYTHERAPY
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
 * Patch unificado de privacidade e telemetria para o MyTherapy 4.18.3.
 *
 * Reúne em um único patch todas as proteções de privacidade e bloqueio de rastreamento:
 *  - Analytics interno (`HasAnalyticsConsentUseCaseImpl.invoke`): retorna sempre `false`,
 *    impedindo o envio de eventos em `TrackEventUseCaseImpl` mesmo se houve aceite prévio.
 *  - Firebase Analytics: adiciona `firebase_analytics_collection_deactivated=true` no manifesto,
 *    mantendo FCM (push) e Remote Config intactos.
 *  - AppsFlyer: transforma `StartAppsFlyerSdkUseCase.invoke` em no-op.
 *  - Sentry: transforma `AndroidSentryInitializer.initialize` em no-op.
 *  - Identificador publicitário: remove `AD_ID` e `ACCESS_ADSERVICES_AD_ID` do manifesto.
 */
@Suppress("unused")
val disableAnalyticsAndTrackingInMyTherapyPatch = patch(
    name = "Disable analytics and tracking",
    description = "Disables Firebase Analytics, AppsFlyer attribution, Sentry diagnostics, internal analytics tracking, and removes Advertising ID permissions.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MYTHERAPY)

    execute {
        verifyTarget(COMPATIBILITY_MYTHERAPY)

        // 1. Corta consentimento interno de analytics (TrackEventUseCaseImpl interpreta false como não enviar).
        HasAnalyticsConsentFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                invoke-static {v0}, Lkotlin/coroutines/jvm/internal/Boxing;->boxBoolean(Z)Ljava/lang/Boolean;
                move-result-object v0
                return-object v0
            """.trimIndent(),
        )

        // 2. Neutraliza AppsFlyer e Sentry.
        StartAppsFlyerFingerprint.noOpVoid()
        SentryInitializeFingerprint.noOpVoid()

        // 3. Desativa Firebase Analytics e remove permissões de Advertising ID no AndroidManifest.xml.
        hardenManifestPrivacy(
            patchLabel = "Disable analytics and tracking",
            metaData = PRIVACY_META_DATA,
            removePermissions = ADVERTISING_ID_PERMISSIONS,
            requireAllPermissionsPresent = true,
        )
    }
}
