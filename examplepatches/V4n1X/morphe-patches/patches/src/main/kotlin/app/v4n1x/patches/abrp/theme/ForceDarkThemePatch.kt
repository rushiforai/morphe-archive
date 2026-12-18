package app.v4n1x.patches.abrp.theme

import app.morphe.patcher.patch.resourcePatch
import app.v4n1x.patches.abrp.shared.Constants.ABRP_8_0_3
import app.v4n1x.patches.abrp.shared.Constants.ABRP_8_0_3_VERSION_CODE
import app.v4n1x.patches.abrp.shared.Constants.COMPATIBILITY_ABRP
import app.v4n1x.patches.abrp.shared.HERMES_BUNDLE_PATH
import app.v4n1x.patches.abrp.shared.hexToByteArray
import app.v4n1x.patches.abrp.shared.patchHermesBundle
import app.v4n1x.patches.abrp.shared.replaceExactlyOne
import app.v4n1x.patches.abrp.shared.returnTruePadded
import app.v4n1x.patches.abrp.updates.disableExpoOtaPatch

/**
 * The 67-byte result function of `isDarkModeSelector` in ABRP 8.0.3. It maps the
 * `displayMode` setting ("dark", "light", "automatic", "system") and the current
 * system color scheme / map theme flags to a boolean.
 */
private val DARK_MODE_RESULT = (
    "89030190024a82d438020390014882d42c010390012917d41901039001a884d408010393007600" +
        "890103170001027600890102b1060189010476019600760095007600"
    ).hexToByteArray()

private fun ByteArray.patchDarkMode() {
    replaceExactlyOne(
        DARK_MODE_RESULT,
        returnTruePadded(DARK_MODE_RESULT.size),
        "isDarkModeSelector result function",
    )
}

internal fun patchDarkThemeBundle(input: ByteArray, version: String): ByteArray {
    check(version == ABRP_8_0_3) { "Unsupported ABRP version: $version" }
    return patchHermesBundle(input) { patchDarkMode() }
}

/**
 * Optional cosmetic patch: forcing `isDarkModeSelector` to true makes the React Native
 * UI use its dark palette and the map selectors use their dark style even when the
 * persisted Appearance setting is "Device settings" on a light system. It does not
 * change the selected map type, screen brightness or the AMOLED palette.
 */
@Suppress("unused")
val forceDarkThemePatch = resourcePatch(
    name = "Force dark theme",
    description = "Forces ABRP's isDarkModeSelector to true in the embedded Hermes bundle so the app uses " +
        "its dark UI palette and dark map styling regardless of the Appearance setting. Cosmetic and optional.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_ABRP)
    dependsOn(disableExpoOtaPatch)

    execute {
        check(packageMetadata.packageName == "com.iternio.abrpapp" &&
            packageMetadata.versionName == ABRP_8_0_3 &&
            packageMetadata.versionCode == ABRP_8_0_3_VERSION_CODE) {
            "This patch requires the original ABRP $ABRP_8_0_3 APKM (com.iternio.abrpapp, version code $ABRP_8_0_3_VERSION_CODE)."
        }
        val bundle = get(HERMES_BUNDLE_PATH)
        check(bundle.isFile) { "ABRP Hermes bundle not found: $HERMES_BUNDLE_PATH" }
        bundle.writeBytes(patchDarkThemeBundle(bundle.readBytes(), packageMetadata.versionName))
    }
}
