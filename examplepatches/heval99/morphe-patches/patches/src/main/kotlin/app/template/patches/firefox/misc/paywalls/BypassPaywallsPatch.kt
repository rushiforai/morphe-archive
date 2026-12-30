package app.template.patches.firefox.misc.paywalls

import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.COMPATIBILITY_FIREFOX
import app.template.patches.shared.misc.dns.GeckoRuntimeCreateWithSettingsFingerprint
import app.template.patches.shared.misc.paywalls.installPaywallExtension
import app.template.patches.shared.misc.paywalls.paywallAssetsPatch

private const val EXTENSION = "Lapp/template/extension/firefox/PaywallBypass;"

/**
 * Firefox (Fenix) uses GeckoView's built-in-extension support: WebExtensionController.ensureBuiltIn()
 * loads the bundled Bypass Paywalls Clean WebExtension (MIT, see NOTICE) from the APK's assets without
 * an AMO signature. The helper in extensions/firefox installs it from GeckoRuntime.create; a failure
 * can only log, never stop Firefox from starting.
 */
@Suppress("unused")
val bypassPaywallsPatch = bytecodePatch(
    name = "Bypass paywalls",
    description = "Bypasses paywalls on supported news websites (Bypass Paywalls Clean by magnolia1234).",
    default = false,
) {
    compatibleWith(COMPATIBILITY_FIREFOX)
    dependsOn(paywallAssetsPatch(COMPATIBILITY_FIREFOX))
    extendWith("extensions/firefox.mpe")

    execute {
        installPaywallExtension(GeckoRuntimeCreateWithSettingsFingerprint.method, EXTENSION)
    }
}
