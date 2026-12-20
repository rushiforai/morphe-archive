package dev.jason.gboardpatches.patches.gboard.features.webclipboard

import app.morphe.patcher.patch.resourcePatch
import dev.jason.gboardpatches.patches.gboard.shared.*
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD
import org.w3c.dom.Document

internal val gboardWebClipboardManifestPatch = resourcePatch(description = "注入 Web Clipboard 所需 manifest components、permissions 與 tile drawable。") {
    compatibleWith(COMPATIBILITY_GBOARD); dependsOn(gboardPatchesSettingsPatch)
    finalize {
        document("AndroidManifest.xml").use(::applyGboardWebClipboardManifest)
        val resPath = "$WEB_CLIPBOARD_RESOURCE_ROOT/drawable/ic_web_clipboard_tile.xml"
        val bytes = object {}.javaClass.classLoader.getResourceAsStream(resPath)?.use { it.readBytes() } ?: error("Web Clipboard tile drawable resource \"$resPath\" not found")
        this["res/drawable/ic_web_clipboard_tile.xml", false].apply { parentFile?.mkdirs(); outputStream().use { it.write(bytes) } }
    }
}

internal fun applyGboardWebClipboardManifest(document: Document) {
    val manifest = document.documentElement
    val application = manifest.childElements("application").firstOrNull() ?: error("Could not find application element in AndroidManifest.xml")
    WEB_CLIPBOARD_PERMISSIONS.forEach { ensureManifestUsesPermission(document, manifest, it) }
    ensureManifestComponent(document, application, "activity", PATCHES_SETTINGS_ACTIVITY_CLASS).setManifestAndroidAttribute("exported", "false")
    ensureManifestComponent(document, application, "activity", TILE_PREFERENCES_ACTIVITY_CLASS).apply {
        setManifestAndroidAttribute("exported", "true"); setManifestAndroidAttribute("permission", BIND_QUICK_SETTINGS_TILE_PERMISSION)
        ensureManifestIntentFilter(document, this, ACTION_QS_TILE_PREFERENCES, CATEGORY_DEFAULT)
    }
    ensureManifestComponent(document, application, "service", CLIPBOARD_SYNC_SERVICE_CLASS).apply {
        setManifestAndroidAttribute("exported", "false"); setManifestAndroidAttribute("foregroundServiceType", "connectedDevice")
    }
    ensureManifestComponent(document, application, "service", WEB_CLIPBOARD_TILE_SERVICE_CLASS).apply {
        setManifestAndroidAttribute("exported", "true"); setManifestAndroidAttribute("label", "Web Clipboard")
        setManifestAndroidAttribute("icon", "@drawable/ic_web_clipboard_tile"); setManifestAndroidAttribute("permission", BIND_QUICK_SETTINGS_TILE_PERMISSION)
        ensureManifestIntentFilter(document, this, ACTION_QS_TILE)
        ensureManifestMetaData(document, this, "android.service.quicksettings.ACTIVE_TILE", "true")
        ensureManifestMetaData(document, this, "android.service.quicksettings.TOGGLEABLE_TILE", "true")
        ensureManifestMetaData(document, this, TILE_NAVIGATION_PATH_META_DATA, WEB_CLIPBOARD_NAVIGATION_PATH)
    }
    ensureManifestComponent(document, application, "receiver", WEB_CLIPBOARD_PACKAGE_REPLACED_RECEIVER_CLASS).apply {
        setManifestAndroidAttribute("exported", "false"); ensureManifestIntentFilter(document, this, ACTION_MY_PACKAGE_REPLACED)
    }
}

private val WEB_CLIPBOARD_PERMISSIONS = listOf(
    "android.permission.INTERNET", "android.permission.ACCESS_LOCAL_NETWORK", "android.permission.ACCESS_NETWORK_STATE",
    "android.permission.CHANGE_NETWORK_STATE", "android.permission.FOREGROUND_SERVICE", "android.permission.FOREGROUND_SERVICE_CONNECTED_DEVICE",
)
private const val PATCHES_SETTINGS_ACTIVITY_CLASS = "dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsActivity"
private const val TILE_PREFERENCES_ACTIVITY_CLASS = "dev.jason.gboardpatches.extension.settings.GboardTilePreferencesActivity"
private const val CLIPBOARD_SYNC_SERVICE_CLASS = "dev.jason.gboardpatches.extension.webclipboard.ClipboardSyncService"
private const val WEB_CLIPBOARD_TILE_SERVICE_CLASS = "dev.jason.gboardpatches.extension.webclipboard.WebClipboardTileService"
private const val WEB_CLIPBOARD_PACKAGE_REPLACED_RECEIVER_CLASS = "dev.jason.gboardpatches.extension.webclipboard.WebClipboardPackageReplacedReceiver"
private const val ACTION_QS_TILE = "android.service.quicksettings.action.QS_TILE"
private const val ACTION_QS_TILE_PREFERENCES = "android.service.quicksettings.action.QS_TILE_PREFERENCES"
private const val ACTION_MY_PACKAGE_REPLACED = "android.intent.action.MY_PACKAGE_REPLACED"
private const val CATEGORY_DEFAULT = "android.intent.category.DEFAULT"
private const val BIND_QUICK_SETTINGS_TILE_PERMISSION = "android.permission.BIND_QUICK_SETTINGS_TILE"
private const val TILE_NAVIGATION_PATH_META_DATA = "dev.jason.gboardpatches.tile.NAVIGATION_PATH"
private const val WEB_CLIPBOARD_NAVIGATION_PATH =
    "dev.jason.gboardpatches.extension.clipboard.GboardClipboardSettingsFeature;dev.jason.gboardpatches.extension.clipboard.GboardWebClipboardSettingsFeature"
private const val WEB_CLIPBOARD_RESOURCE_ROOT = "web-clipboard-res"
