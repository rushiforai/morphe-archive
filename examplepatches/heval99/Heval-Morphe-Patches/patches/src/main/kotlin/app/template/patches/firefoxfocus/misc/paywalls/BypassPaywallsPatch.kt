package app.template.patches.firefoxfocus.misc.paywalls

import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.firefoxfocus.misc.aboutconfig.GeckoRuntimeCreateFingerprint
import app.template.patches.shared.Constants.COMPATIBILITY_FIREFOX_FOCUS
import app.template.patches.shared.misc.paywalls.installPaywallExtension
import app.template.patches.shared.misc.paywalls.paywallAssetsPatch

private const val EXTENSION = "Lapp/template/extension/firefoxfocus/PaywallBypass;"

/**
 * Firefox Focus uses the same GeckoView built-in-extension support: WebExtensionController.ensureBuiltIn()
 * loads the bundled Bypass Paywalls Clean WebExtension (MIT, see NOTICE) from the APK's assets without
 * an AMO signature. Focus tabs are private; GeckoView built-in extensions are allowed there (Focus's
 * add-on support skips built-ins for the private-browsing grant). The helper installs it from
 * GeckoRuntime.create; a failure can only log, never stop Focus from starting.
 */
@Suppress("unused")
val bypassPaywallsPatch = bytecodePatch(
    name = "Bypass paywalls",
    description = "Bypasses paywalls on supported news websites (Bypass Paywalls Clean by magnolia1234).",
    default = false,
) {
    compatibleWith(COMPATIBILITY_FIREFOX_FOCUS)
    dependsOn(paywallAssetsPatch(COMPATIBILITY_FIREFOX_FOCUS))
    extendWith("extensions/firefoxfocus.mpe")

    execute {
        installPaywallExtension(GeckoRuntimeCreateFingerprint.method, EXTENSION)
    }
}
