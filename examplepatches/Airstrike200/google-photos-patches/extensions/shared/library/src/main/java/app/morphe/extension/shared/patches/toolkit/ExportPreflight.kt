package app.morphe.extension.shared.patches.toolkit

import app.morphe.extension.shared.patches.flags.ActionTone
import app.morphe.extension.shared.patches.toolkit.StorageScanner.MediaItem

/** A reason to ask before an export starts, with the words to ask it in. */
internal sealed class PreflightWarning(
    @JvmField val title: String,
    @JvmField val message: String,
    @JvmField val action: String,
    @JvmField val tone: ActionTone,
) {
    data object NoInternet :
        PreflightWarning(
            "No Internet Connection",
            "No active internet connection detected. You can queue this export now and it will " +
                "wait for Wi-Fi/internet, or cancel.",
            "Queue Anyway",
            ActionTone.NORMAL,
        )

    /** "Wi-Fi only" is on and the phone is not on Wi-Fi; the run starts and holds by itself. */
    data class WaitsForWifi(val link: Link) :
        PreflightWarning(
            "Waiting for Wi-Fi",
            "Wi-Fi only is on, and the phone is ${link.description}. The run is queued now and " +
                "goes ahead by itself once the phone is on Wi-Fi.",
            "Queue",
            ActionTone.NORMAL,
        )

    data class MeteredLarge(val bytes: Long) :
        PreflightWarning(
            "Large Export on Metered Network",
            "Estimated size is ${ExportText.formatBytes(bytes)} on a metered connection (mobile " +
                "data). Proceed?",
            "Proceed",
            ActionTone.NORMAL,
        )
}

/** The connection check before an export, and the size it is judged by. */
internal object ExportPreflight {
    private const val MB = 1024L * 1024L
    private const val METERED_WARN_BYTES = 500L * MB

    @JvmStatic
    fun totalBytes(items: List<MediaItem>): Long = items.sumOf { maxOf(0L, it.sizeBytes) }

    @JvmStatic
    fun needsNetwork(items: List<MediaItem>): Boolean = items.any {
        it.remoteUrl?.startsWith("https://") == true
    }

    @JvmStatic
    fun wifi(wifiOnly: Boolean, link: Link): PreflightWarning? =
        if (WifiOnly.mayDownload(wifiOnly, link)) null else PreflightWarning.WaitsForWifi(link)

    @JvmStatic
    fun network(
        needsNetwork: Boolean,
        connected: Boolean,
        metered: Boolean,
        totalBytes: Long,
    ): PreflightWarning? =
        when {
            !needsNetwork -> null
            !connected -> PreflightWarning.NoInternet
            metered && totalBytes >= METERED_WARN_BYTES -> PreflightWarning.MeteredLarge(totalBytes)
            else -> null
        }
}
