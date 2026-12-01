package app.lchanc3.patches.jptt.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

internal object Constants {

    /** Extension classes merged into the app by [extensionHookPatch]. */
    const val EXTENSION_CONTEXT_CLASS = "Lapp/lchanc3/extension/jptt/JpttContext;"
    const val EXTENSION_PRELOAD_CLASS = "Lapp/lchanc3/extension/jptt/PreloadArticleImagesPatch;"
    const val EXTENSION_FILE_PROVIDER_CLASS = "Lapp/lchanc3/extension/jptt/FileProviderAuthorityPatch;"
    const val EXTENSION_TERMINAL_ESCAPE_CLASS = "Lapp/lchanc3/extension/jptt/TerminalEscapePatch;"
    const val EXTENSION_SEARCH_HISTORY_CLASS = "Lapp/lchanc3/extension/jptt/SearchHistoryLayoutPatch;"
    const val EXTENSION_SEARCH_HISTORY_ACTIONS_CLASS = "Lapp/lchanc3/extension/jptt/SearchHistoryActionsPatch;"
    const val EXTENSION_IMAGE_LINK_CLASS = "Lapp/lchanc3/extension/jptt/ImageLinkPatch;"
    const val EXTENSION_SETTINGS_TAB_CLASS = "Lapp/lchanc3/extension/jptt/SettingsTab;"
    const val EXTENSION_PATCH_SETTINGS_CLASS = "Lapp/lchanc3/extension/jptt/PatchSettings;"
    const val EXTENSION_RECONNECT_CLASS = "Lapp/lchanc3/extension/jptt/ReconnectPatch;"
    const val EXTENSION_LOGIN_BAN_CLASS = "Lapp/lchanc3/extension/jptt/LoginBanPatch;"
    const val EXTENSION_BOT_BLOCK_CLASS = "Lapp/lchanc3/extension/jptt/BotBlockPatch;"
    const val EXTENSION_IMAGE_MEMORY_CACHE_CLASS = "Lapp/lchanc3/extension/jptt/ImageMemoryCachePatch;"
    const val EXTENSION_IMAGE_QUALITY_CLASS = "Lapp/lchanc3/extension/jptt/ImageQualityPatch;"

    const val ARTICLE_FRAGMENT_CLASS = "Lcom/joshua/jptt/ArticleFragment;"
    const val ARTICLE_URL_TASK_CLASS = "Lcom/joshua/jptt/ArticleUrlAsyncTask;"
    const val BOARD_FRAGMENT_CLASS = "Lcom/joshua/jptt/BoardFragment;"
    const val CONTENT_PAGER_ADAPTER_CLASS = "Lcom/joshua/jptt/ContentPagerAdapter;"
    const val DB_HELPER_CLASS = "Lcom/joshua/jptt/DBHelper;"
    const val MAIN_ACTIVITY_CLASS = "Lcom/joshua/jptt/MainActivity;"
    const val PICTURE_VIEW_CLASS = "Lcom/joshua/jptt/ui/PictureView;"
    const val SETTINGS_PAGER_ADAPTER_CLASS = "Lcom/joshua/jptt/SettingsPagerAdapter;"
    const val SPLASH_ACTIVITY_CLASS = "Lcom/joshua/jptt/SplashActivity;"
    const val UTIL_CLASS = "Lcom/joshua/jptt/Util;"
    const val JSOCKET_CLASS = "Lcom/joshua/jptt/JSocket;"
    const val JSOCKET_SIMPLE_CLASS = "Lcom/joshua/jptt/JSocketSimple;"

    /** Type prefix shared by JSocket, JSocketSimple and their inner classes. */
    const val JSOCKET_CLASS_PREFIX = "Lcom/joshua/jptt/JSocket"

    /**
     * The JPTT release the patches are written and verified against: the latest
     * one, and only that. PTT keeps changing what its screens say, which breaks
     * older JPTT releases by themselves (3.9.8 fixes mail replies and thread
     * reading), and from 3.9.8 on every release renames the obfuscated libraries
     * the patches reach into, so an older release would need patches of its own.
     */
    private val VERIFIED_TARGETS = listOf(
        AppTarget(version = "3.9.8"),
    )

    /**
     * Says out loud that untested versions are worth trying: JPTT's own classes
     * keep their names, and what the patches need from its obfuscated libraries
     * is looked up by shape rather than by name, so a release that changes
     * neither still patches. One that does fails while patching, not on the
     * phone. Manager drops null versions when it collects both the
     * supported and the experimental set, so this changes nothing there; it only
     * shows up as the 🧪 column in the README.
     */
    private val UNTESTED_TARGET = AppTarget(version = null, isExperimental = true)

    /**
     * Morphe Manager builds its supported set from these version strings alone,
     * so anything not listed lands in "incompatible" and has to be patched
     * through the unsupported-version dialog. A new JPTT release replaces the one
     * in [VERIFIED_TARGETS] once every patch has been run against it.
     */
    val COMPATIBILITY_JPTT = Compatibility(
        name = "JPTT",
        packageName = "com.joshua.jptt",
        apkFileType = ApkFileType.APK,
        appIconColor = 0xFCFCFC,
        targets = VERIFIED_TARGETS + UNTESTED_TARGET,
    )
}
