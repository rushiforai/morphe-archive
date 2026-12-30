package app.ch4s3r.patches.pizzapp

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class RemoveConsentPopupTest {
    private val consentModule =
        """
        var ConsentStatus;
        (function (ConsentStatus) { ConsentStatus[ConsentStatus["Obtained"] = 3] = "Obtained"; })(ConsentStatus || (ConsentStatus = {}));
        var Consent = (function () {
            function Consent() {}
            Consent.prototype.loadAndShowIfRequired = function () { return execAsync("loadAndShowIfRequired"); };
            return Consent;
        }());
        var consent = new Consent();
        module.exports = consent;
        """.trimIndent()

    @Test
    fun `overrides the consent form methods before the module is exported`() {
        val patched = removeConsentPopup(consentModule)

        val overridePosition = patched.indexOf("Consent.prototype.loadAndShowIfRequired = resolveWithoutShowingConsentForm")
        val exportPosition = patched.indexOf("module.exports = consent;")
        assertTrue(overridePosition in 0 until exportPosition)
        assertTrue(patched.contains("Consent.prototype.showPrivacyOptionsForm = resolveWithoutShowingConsentForm"))
        assertTrue(patched.contains("ConsentForm.prototype.show = resolveWithoutShowingConsentForm"))
        assertTrue(patched.contains("return Promise.resolve(ConsentStatus.Obtained)"))
    }

    @Test
    fun `leaves a script without the consent module export unchanged`() {
        val unrelatedScript = "var x = new Consent(); return x;"

        assertEquals(unrelatedScript, removeConsentPopup(unrelatedScript))
    }

    @Test
    fun `does not inject the overrides twice when applied to an already patched script`() {
        val patchedOnce = removeConsentPopup(consentModule)

        assertEquals(patchedOnce, removeConsentPopup(patchedOnce))
    }
}
