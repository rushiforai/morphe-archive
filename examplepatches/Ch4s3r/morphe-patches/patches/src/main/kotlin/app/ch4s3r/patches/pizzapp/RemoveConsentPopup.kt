package app.ch4s3r.patches.pizzapp

const val CONSENT_MODULE_EXPORT = "module.exports = consent;"

private val consentFormSuppressionOverrides =
    """
    |var resolveWithoutShowingConsentForm = function () { return Promise.resolve(); };
    |Consent.prototype.loadAndShowIfRequired = resolveWithoutShowingConsentForm;
    |Consent.prototype.showPrivacyOptionsForm = resolveWithoutShowingConsentForm;
    |Consent.prototype.requestInfoUpdate = resolveWithoutShowingConsentForm;
    |ConsentForm.prototype.show = resolveWithoutShowingConsentForm;
    |Consent.prototype.getConsentStatus = function () { return Promise.resolve(ConsentStatus.Obtained); };
    |Consent.prototype.canRequestAds = function () { return Promise.resolve(true); };
    |Consent.prototype.privacyOptionsRequirementStatus = function () { return Promise.resolve(PrivacyOptionsRequirementStatus.NotRequired); };
    |
    """.trimMargin()

fun removeConsentPopup(script: String): String =
    if (!script.contains(CONSENT_MODULE_EXPORT) || script.contains("resolveWithoutShowingConsentForm")) {
        script
    } else {
        script.replace(CONSENT_MODULE_EXPORT, consentFormSuppressionOverrides + CONSENT_MODULE_EXPORT)
    }
