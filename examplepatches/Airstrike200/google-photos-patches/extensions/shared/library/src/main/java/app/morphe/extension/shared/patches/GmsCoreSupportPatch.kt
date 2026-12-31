package app.morphe.extension.shared.patches

import android.app.Activity
import android.app.SearchManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import app.morphe.extension.shared.Logger
import app.morphe.extension.shared.Utils
import kotlin.system.exitProcess

/** Sends the user to install GmsCore (MicroG) when the patched app cannot find it. */
@Suppress("FunctionOnlyReturningConstant") // the patch replaces these bodies
object GmsCoreSupportPatch {
    // Morphe MicroG 8.0 and later. Version 7 and older used "app.revanced".
    private const val MORPHE_VENDOR = "app.morphe"
    private const val MICROG_DOWNLOAD_URL = "https://morphe.software/microg"

    /** Where the user gets GmsCore: a download page, or a web search for the package. */
    private sealed interface GmsCoreSource {
        data class Link(val url: String) : GmsCoreSource

        data class Search(val query: String) : GmsCoreSource
    }

    @JvmStatic fun isPatchIncluded(): Boolean = false

    /** Injection point: the main activity's onCreate. */
    @JvmStatic
    fun checkGmsCore(activity: Activity) {
        runCatching {
                if (isInstalled(activity, gmsCorePackage())) return
                Logger.printInfo { "GmsCore was not found" }
                Utils.showToastLong(
                    "This version needs MicroG 8 or newer. Install it, then open Photos again."
                )
                open(activity, sourceFor(getGmsCoreVendorGroupId()))
            }
            .onFailure { Logger.printException({ "checkGmsCore failure" }, it) }
    }

    // Fingerprinted by the patch, which needs it private and static, to set the original
    // package name; nothing in the extension reads it.
    @JvmStatic @Suppress("UnusedPrivateMember") private fun getOriginalPackageName(): String? = null

    // Fingerprinted by the patch (private and static) to set the GmsCore vendor.
    @JvmStatic private fun getGmsCoreVendorGroupId(): String = MORPHE_VENDOR

    /** The type of the accounts MicroG adds. */
    @JvmStatic fun accountType(): String = getGmsCoreVendorGroupId()

    /** The package name of the MicroG this app was patched for. */
    @JvmStatic fun gmsCorePackage(): String = "${getGmsCoreVendorGroupId()}.android.gms"

    private fun sourceFor(vendor: String): GmsCoreSource =
        if (vendor == MORPHE_VENDOR) {
            GmsCoreSource.Link(MICROG_DOWNLOAD_URL)
        } else {
            GmsCoreSource.Search("$vendor.android.gms")
        }

    @Suppress("DEPRECATION") // the flags overload is the only one before API 33
    private fun isInstalled(context: Context, packageName: String): Boolean =
        try {
            context.packageManager.getPackageInfo(packageName, 0)
            true
        } catch (_: PackageManager.NameNotFoundException) {
            false
        }

    // Exits afterwards: without GmsCore the app cannot work and would only keep failing.
    private fun open(activity: Activity, source: GmsCoreSource) {
        Logger.printInfo { "Opening GmsCore source: $source" }
        val intent =
            when (source) {
                is GmsCoreSource.Link -> Intent(Intent.ACTION_VIEW, Uri.parse(source.url))
                is GmsCoreSource.Search ->
                    Intent(Intent.ACTION_WEB_SEARCH).putExtra(SearchManager.QUERY, source.query)
            }
        activity.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        exitProcess(0)
    }
}
