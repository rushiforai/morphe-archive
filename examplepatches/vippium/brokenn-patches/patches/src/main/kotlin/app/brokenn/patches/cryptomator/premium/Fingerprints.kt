package app.brokenn.patches.cryptomator.premium

import app.morphe.patcher.Fingerprint

internal object LicencePaidFingerprint : Fingerprint(
    definingClass = "Lorg/cryptomator/presentation/licensing/LicenseEnforcer;",
    name = "hasPaidLicense",
    parameters = listOf(),
    returnType = "Z",
)

internal object LicenceWriteAccessFingerprint : Fingerprint(
    definingClass = "Lorg/cryptomator/presentation/licensing/LicenseEnforcer;",
    name = "hasWriteAccess",
    parameters = listOf(),
    returnType = "Z",
)

internal object LicenceVaultWriteAccessFingerprint : Fingerprint(
    definingClass = "Lorg/cryptomator/presentation/licensing/LicenseEnforcer;",
    name = "hasWriteAccessForVault",
    parameters = listOf("Lorg/cryptomator/presentation/model/VaultModel;"),
    returnType = "Z",
)

internal object LicencePeekVaultWriteAccessFingerprint : Fingerprint(
    definingClass = "Lorg/cryptomator/presentation/licensing/LicenseEnforcer;",
    name = "peekWriteAccessForVault",
    parameters = listOf("Lorg/cryptomator/presentation/model/VaultModel;"),
    returnType = "Z",
)

internal object WelcomeFlowFingerprint : Fingerprint(
    definingClass = "Lorg/cryptomator/util/SharedPreferencesHandler;",
    name = "hasCompletedWelcomeFlow",
    parameters = listOf(),
    returnType = "Z",
)
