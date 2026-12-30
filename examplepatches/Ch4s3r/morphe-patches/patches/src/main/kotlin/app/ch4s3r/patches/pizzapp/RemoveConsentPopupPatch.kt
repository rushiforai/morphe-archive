package app.ch4s3r.patches.pizzapp

import app.ch4s3r.patches.shared.PizzappConstants.COMPATIBILITY_PIZZAPP
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.listApkEntries
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile

private const val PLUGINS_DIRECTORY = "assets/www/plugins/"
private const val CONSENT_PLUGIN_SCRIPT_SUFFIX = "cordova-plugin-consent/www/consent.js"

@Suppress("unused")
val removeConsentPopupPatch = patch(
    name = "Remove GDPR consent popup",
    description = "Stops the Google UMP / GDPR consent dialog from appearing on launch so the app " +
        "opens straight to the menu. Reports consent as already obtained; client-side only.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PIZZAPP)

    execute {
        val consentPluginScripts = listApkEntries(PLUGINS_DIRECTORY)
            .filter { path -> path.endsWith(CONSENT_PLUGIN_SCRIPT_SUFFIX) }

        if (consentPluginScripts.isEmpty()) {
            throw PatchException("cordova-plugin-consent not found under $PLUGINS_DIRECTORY")
        }

        val suppressedFormCount = consentPluginScripts.count { path ->
            val script = resourceFile(path)
            val original = script.readText()
            val patched = removeConsentPopup(original)
            val changed = patched != original
            if (changed) script.writeText(patched)
            changed
        }

        if (suppressedFormCount == 0) {
            throw PatchException("Consent module export anchor \"$CONSENT_MODULE_EXPORT\" not found")
        }
    }
}
