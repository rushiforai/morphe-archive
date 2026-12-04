package app.yologurt.patches.rsexplorer.startup

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.yologurt.patches.rsexplorer.shared.Constants.COMPATIBILITY_RS_EXPLORER
import org.w3c.dom.Element

private const val DOWNLOAD_ACTIVITY = "com.edili.filemanager.module.download.RsDownloadActivity"

private fun Element.elements(tag: String) = getElementsByTagName(tag).let { list ->
    (0 until list.length).map { list.item(it) as Element }
}

/**
 * RS Downloader offers itself for http, https, ftp and sftp links to images, videos and APKs.
 * Its other entry, used by RS's own browser, is kept.
 */
@Suppress("unused")
val removeDownloaderLinksPatch = patch(
    name = "Remove RS Downloader from Open with",
    description = "Stops RS Downloader from showing up when you open web links to images, videos or APKs in other apps.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_RS_EXPLORER)
    category("Other")

    execute {
        document("AndroidManifest.xml").use { document ->
            val activity = document.documentElement.elements("activity")
                .firstOrNull { it.getAttribute("android:name") == DOWNLOAD_ACTIVITY }
                ?: throw PatchException("Could not find RS Downloader in the manifest")

            val viewFilters = activity.elements("intent-filter").filter { filter ->
                filter.elements("action").any { it.getAttribute("android:name") == "android.intent.action.VIEW" }
            }
            if (viewFilters.isEmpty()) throw PatchException("Could not find the links RS Downloader opens")
            viewFilters.forEach { activity.removeChild(it) }
        }
    }
}
