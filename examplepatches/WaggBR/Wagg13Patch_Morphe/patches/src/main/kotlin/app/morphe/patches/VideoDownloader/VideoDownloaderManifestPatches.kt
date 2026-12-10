/*
 * Copyright (C) 2026 Wagg13
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * Portados de FTL-Patches (VideoDownLoader/SkipSplash.kt, RemoveBrowserRegistrationPatch.kt,
 * DisableDownloadHandlerPatch.kt; GPL-3.0, repositório removido do GitHub). Estrutura do
 * AndroidManifest conferida no 2.7.9 (decodificado do base.apk).
 */
package app.morphe.patches.videodownloader

import app.morphe.patcher.patch.resourcePatch
import org.w3c.dom.Element

private const val MAIN_TABS_ACTIVITY = "video.downloader.videodownloader.activity.MainTabsActivity"
private const val BROWSER_DOWNLOADER_ACTIVITY =
    "video.downloader.videodownloader.five.activity.BrowserDownloaderActivity"

private fun Element.childElements(tag: String): List<Element> {
    val nodes = getElementsByTagName(tag)
    return (0 until nodes.length).mapNotNull { nodes.item(it) as? Element }
}

private fun Element.hasAttr(tag: String, attr: String, value: String) =
    childElements(tag).any { it.getAttribute(attr) == value }

private fun Element.isBareHttp(): Boolean = childElements("data").any {
    val scheme = it.getAttribute("android:scheme")
    scheme == "http" || scheme == "https"
}

private fun Element.removeHttpData() {
    childElements("data").forEach {
        val scheme = it.getAttribute("android:scheme")
        if (scheme == "http" || scheme == "https") removeChild(it)
    }
}

// No 2.7.9 o launcher é MainActivity (a splash: mostra "XDownloader", espera o config remoto
// e o anúncio de abertura e depois abre MainTabsActivity). O FTL renomeava o launcher para
// MainTabsActivity, o que deixa DOIS <activity> com o mesmo nome (o Android descarta o
// segundo e MainTabsActivity perderia tema, launchMode e filtros de VIEW). Aqui o filtro
// MAIN/LAUNCHER é MOVIDO para o <activity> MainTabsActivity que já existe; MainActivity
// continua declarada, só deixa de ser a porta de entrada.
@Suppress("unused")
val videoDownloaderSkipSplashPatch = resourcePatch(
    name = "Video Downloader Skip splash screen",
    description = "Skips the splash screen so the app opens directly to the main screen.",
    default = false,
) {
    compatibleWith(VIDEODOWNLOADER_COMPATIBILITY)

    dependsOn(videoDownloaderSpoofSignaturePatch)

    execute {
        document("AndroidManifest.xml").use { document ->
            val activities = document.documentElement.childElements("activity")
            val mainTabs = activities.firstOrNull { it.getAttribute("android:name") == MAIN_TABS_ACTIVITY }
                ?: return@use

            val launcherFilter = activities
                .filter { it !== mainTabs }
                .flatMap { activity -> activity.childElements("intent-filter") }
                .firstOrNull { filter ->
                    filter.hasAttr("action", "android:name", "android.intent.action.MAIN") &&
                        filter.hasAttr("category", "android:name", "android.intent.category.LAUNCHER")
                }
                ?: return@use

            mainTabs.appendChild(launcherFilter) // move o nó (sai do MainActivity)
        }
    }
}

@Suppress("unused")
val videoDownloaderRemoveBrowserRegistrationPatch = resourcePatch(
    name = "Video Downloader Remove from default browser list",
    description = "Stops this app appearing in Android's default-browser / 'open with' list for web links.",
    default = false,
) {
    compatibleWith(VIDEODOWNLOADER_COMPATIBILITY)

    dependsOn(videoDownloaderSpoofSignaturePatch)

    execute {
        document("AndroidManifest.xml").use { document ->
            val activity = document.documentElement.childElements("activity")
                .firstOrNull { it.getAttribute("android:name") == MAIN_TABS_ACTIVITY }
                ?: return@use

            // 2.7.9: o primeiro filtro sem mimeType e com http/https é o VIEW com
            // http/https/about/javascript.
            val filter = activity.childElements("intent-filter").firstOrNull { f ->
                val data = f.childElements("data")
                data.none { it.getAttribute("android:mimeType").isNotEmpty() } && f.isBareHttp()
            } ?: return@use

            filter.removeHttpData()
        }
    }
}

@Suppress("unused")
val videoDownloaderDisableDownloadHandlerPatch = resourcePatch(
    name = "Video Downloader Disable downloader from download menu",
    description = "Stops this app offering itself in Android's 'Download file with' list for web downloads.",
    default = false,
) {
    compatibleWith(VIDEODOWNLOADER_COMPATIBILITY)

    dependsOn(videoDownloaderSpoofSignaturePatch)

    execute {
        document("AndroidManifest.xml").use { document ->
            val activity = document.documentElement.childElements("activity")
                .firstOrNull { it.getAttribute("android:name") == BROWSER_DOWNLOADER_ACTIVITY }
                ?: return@use

            // 2.7.9: o primeiro filtro (http/https/ftp/sftp + image/video/audio/application/text).
            val filter = activity.childElements("intent-filter").firstOrNull { f ->
                val data = f.childElements("data")
                data.any { it.getAttribute("android:mimeType").isNotEmpty() } &&
                    data.none { it.getAttribute("android:pathPattern").isNotEmpty() } &&
                    f.isBareHttp()
            } ?: return@use

            filter.removeHttpData()
        }
    }
}
