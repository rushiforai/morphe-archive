package hdgenie.patches.homedepot

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

internal object Constants {
    const val EXTENSION = "extensions/homedepot.mpe"
    const val ITEM_PAGE = "Lhdgenie/extension/homedepot/ItemPage;"

    const val START_PAGE = "Lhdgenie/extension/homedepot/StartPage;"

    /** Where the startup animation is put in the app, and where the patches keep it. */
    const val STARTUP_ASSET = "assets/hdgenie/startup.mp4"
    const val STARTUP_RESOURCE = "/homedepot/startup.mp4"

    const val FAST_ITEM_PAGE = "Lhdgenie/extension/homedepot/FastItemPage;"

    const val FAST_SEARCH_PAGE = "Lhdgenie/extension/homedepot/FastSearchPage;"

    /** Marks developer mode for the extension: with it, page scripts are read from the repository. */
    const val LIVE_ASSET = "assets/hdgenie/live"

    const val NAV_BAR = "Lhdgenie/extension/homedepot/NavBar;"

    const val WEB_ITEM_PAGE = "Lhdgenie/extension/homedepot/WebItemPage;"

    /** The app's two WebViewClients. Both names are kept by the app. */
    val WEB_CLIENTS = listOf(
        "Lcom/thehomedepot/webviewcore/clients/THDWebviewModuleClient;",
        "Lcom/thehomedepot/core/webviews/THDWebViewClient;",
    )

    /** A page of server-driven components. Its name is kept by the app, so it is not obfuscated. */
    const val SDUI_PAGE = "Lcom/thehomedepot/kmpgraphql/api/model/SDUIComponent\$Page;"

    val HOME_DEPOT = Compatibility(
        name = "The Home Depot",
        packageName = "com.thehomedepot",
        apkFileType = ApkFileType.APKS,
        appIconColor = 0xF96302,
        targets = listOf(
            AppTarget(version = "8.2.8"),
            // The patches use no obfuscated names, so other versions are expected to work.
            AppTarget(version = null, isExperimental = true),
        ),
    )
}
