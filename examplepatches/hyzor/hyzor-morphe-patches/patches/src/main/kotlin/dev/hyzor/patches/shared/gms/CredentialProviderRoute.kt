package dev.hyzor.patches.shared.gms

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import dev.hyzor.patches.util.returnEarly

/** `CredentialProviderPlayServicesImpl.PRE_U_MIN_GMS_APK_VERSION`. */
private const val IDENTITY_CREDENTIALS_MIN_VERSION = 252400000

/**
 * Makes `androidx.credentials` always use its Play services provider, which
 * [routePlayServicesToMicroG] points at Morphe MicroG.
 *
 * On Android 14 and newer the library prefers the system's Credential Manager. That one asks the
 * real Play services, which refuse a re-signed app (`UNREGISTERED_ON_API_CONSOLE`).
 *
 * Newer versions of the library then ask for Play services [IDENTITY_CREDENTIALS_MIN_VERSION] to
 * sign in through `identitycredentials.service.START`. MicroG 8.0.0 reports 25.50 but answers
 * Google sign-in there with "Unsupported type", so that one version check is answered no and the
 * library keeps to `identity.service.signin.START`, which works.
 *
 * Older versions, and builds where R8 merged the provider choice into `getCredential`
 * (Yahoo Finance 26.25.1), have no factory method left. There the system provider is made to
 * report itself unavailable, so the library loads the manifest's Play services provider.
 */
internal fun useCredentialProviderFromPlayServices() {
    if (CredentialProviderFactoryFingerprint.methodOrNull != null) {
        val choice = CredentialProviderFactoryFingerprint
        val factory = choice.classDef
        val providerType = choice.method.returnType
        val playServicesProvider = factory.methods.singleOrNull {
            it.returnType == providerType && it.parameterTypes.isEmpty()
        } ?: throw PatchException(
            "GmsCore support: ${factory.type} no longer has exactly one no-argument method returning " +
                "$providerType. Re-resolve CredentialProviderFactory's Play services provider.",
        )

        choice.method.addInstructions(
            0,
            """
                invoke-virtual { p0 }, ${factory.type}->${playServicesProvider.name}()$providerType
                move-result-object p0
                return-object p0
            """.trimIndent(),
        )
        CredentialProviderVersionCheckFingerprint.method.addInstructions(
            0,
            """
                const v0, $IDENTITY_CREDENTIALS_MIN_VERSION
                if-ne p1, v0, :check
                const/4 v0, 0x0
                return v0
                :check
                nop
            """.trimIndent(),
        )
        return
    }

    FrameworkCredentialProviderAvailableFingerprint.method.returnEarly(false)
    CredentialProviderVersionCheckFingerprint.methodOrNull?.addInstructions(
        0,
        """
            const v0, $IDENTITY_CREDENTIALS_MIN_VERSION
            if-ne p1, v0, :check
            const/4 v0, 0x0
            return v0
            :check
            nop
        """.trimIndent(),
    )
}
