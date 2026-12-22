package app.crack.patches.plugins

import app.crack.patches.palace.embedPalacePlugin
import app.crack.patches.palace.palacePatch
import app.crack.patches.shared.Constants.COMPATIBILITY_CRACK
import app.morphe.patcher.patch.patch

/**
 * Lets the user install Palace plugins in the app from a URL, without patching the APK again.
 *
 * The Palace plugin `plugin-manager` in `crack/plugins` is the screen: it reads the manifest a URL
 * names, shows it for approval, keeps the record of what is installed, and at every launch asks for
 * each manifest again and installs a new version it names. The Palace extension (`UrlPlugins`)
 * downloads a plugin's bytecode, keeps it only when it has the SHA-256 its manifest names, and runs
 * the installed plugins before Crack's bundle at every launch.
 */
@Suppress("unused")
val urlPluginsPatch = patch(
    name = "Install plugins from URLs",
    description = "Adds \"플러그인 관리\" to Settings to install auto-updating plugins from URLs. Only install trusted ones.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CRACK)

    dependsOn(palacePatch)

    execute {
        embedPalacePlugin("plugin-manager")
    }
}
