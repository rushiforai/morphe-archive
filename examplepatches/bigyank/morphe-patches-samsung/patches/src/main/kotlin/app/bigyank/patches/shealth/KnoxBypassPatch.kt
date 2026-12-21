package app.bigyank.patches.shealth

import app.morphe.patcher.patch.patch
import app.bigyank.patches.shared.Constants.COMPATIBILITY_SHEALTH

/**
 * Bypass Samsung Health Knox/root/warranty/SAK integrity checks.
 *
 * Stubs stable SDK methods (KnoxAdapter, KnoxControl, SakChecker, etc.) plus
 * OOBE popup/root gates and `$this$isRooted` file checks (content-scanned dex).
 */
@Suppress("unused")
val disableKnoxIntegrityChecksPatch = patch(
    name = "Disable Knox integrity checks",
    description = "Bypass Knox, root, warranty bit, and SAK checks so Samsung Health runs on Knox-tripped devices (0x1) without root.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SHEALTH)

    execute {
        KnoxAdapterCheckKnoxCompromisedExternalFingerprint.returnNull()
        KnoxAdapterCheckKnoxCompromisedInternalFingerprint.returnZero()
        KnoxAdapterCheckKnoxInitMigConditionFingerprint.returnZero()
        KnoxAdapterIsKnoxAvailableFingerprint.returnZero()
        KnoxAdapterIsKnoxAvailableCoreFingerprint.returnZero()
        KnoxAdapterIsAksSakMandatoryFingerprint.returnZero()
        KnoxAdapterIsLicenseActivatedFingerprint.returnZero()
        KnoxAdapterShouldUseKnoxFingerprint.returnZero()
        KnoxAdapterIsSupportedTimaVersionFingerprint.returnZero()
        IcccAdapterCheckKnoxCompromisedFingerprint.returnZero()
        KnoxControlIsKnoxAvailableFingerprint.returnZero()
        KnoxControlCheckKnoxCompromisedFingerprint.returnNull()
        KnoxControlCheckWarrantyBitFingerprint.returnZero()
        IKnoxControlProxyIsKnoxAvailableFingerprint.returnZero()
        IKnoxControlProxyRequestKeyInitForKnoxFingerprint.returnZero()
        SakCheckerIsSupportedFingerprint.returnZero()
        stubObfuscatedSakCheckers()

        stubOobeKnoxGates()
    }
}
