package app.mcpengu.patches.sbrowser

import app.mcpengu.patches.sbrowser.Constants.SAMSUNG_BROWSER
import app.morphe.patcher.patch.bytecodePatch

/**
 * Single entry point for Samsung Internet's extension support.
 *
 * Combines the SIX runtime/UI patches, the extension details and page, the Add-ons sub-menu,
 * the native Chrome Web Store install flow and the chrome.userScripts API unlock. All of the
 * component patches are internal dependencies, so enabling this patch applies the complete
 * set and nothing extra needs to be selected in the patcher UI.
 */
@Suppress("unused")
val samsungEnableExtensionsPatch = bytecodePatch(
    name = "Enable extensions",
    description =
        "Enables Samsung Browser's extension system end to end: keeps the SIX runtime on " +
            "independently of the remote config, keeps sideloaded CRX extensions installed, " +
            "opens extension options pages through the browser's own tab API, provides the " +
            "internet://extensions page and its extension details (including Allow User " +
            "Scripts, site access and file URL access), adds the Add-ons sub-menu in the " +
            "More menu, enables native Chrome Web Store install, and exposes the " +
            "chrome.userScripts extension API.",
    default = true,
) {
    compatibleWith(SAMSUNG_BROWSER)
    dependsOn(
        sharedExtensionPatch,
        addSamsungExtensionsManifestPatch,
        samsungSixOptionsNavigationPatch,
        samsungSixCrxOnlyPatch,
        samsungSixEnablePatch,
        samsungSixUserScriptsRowPatch,
        samsungSixExtensionsPagePatch,
        samsungAddonsSubMenuPatch,
        samsungNativeWebStoreInstallPatch,
        samsungUserScriptApiPatch,
    )
}
