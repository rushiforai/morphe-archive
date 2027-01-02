package tw.pamogug.manager.health

import android.Manifest.permission.ACCESS_COARSE_LOCATION
import android.Manifest.permission.ACCESS_FINE_LOCATION
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager.MATCH_DEFAULT_ONLY
import android.content.pm.PackageManager.PERMISSION_GRANTED
import android.content.pm.verify.domain.DomainVerificationManager
import android.content.pm.verify.domain.DomainVerificationUserState
import androidx.core.net.toUri
import tw.pamogug.core.Packages
import tw.pamogug.manager.install.Phone
import tw.pamogug.manager.microg.MICROG
import tw.pamogug.manager.microg.MICROG_7
import tw.pamogug.manager.microg.microgOf

class HealthProbe(private val context: Context, private val phone: Phone) {
    private val packages = context.packageManager

    /** Asks the phone; slow enough to keep off the main thread. */
    fun facts(sourceIgnored: Boolean, outdated: Boolean): HealthFacts {
        val maps = phone.installed(Packages.PATCHED_MAPS)
        val shortLink = target("https://maps.app.goo.gl/pamogug")
        val mapsLink = target("https://www.google.com/maps/place/Taipei")
        return HealthFacts(
            maps = maps,
            source = maps?.let { phone.installSource(it.packageName) },
            sourceIgnored = sourceIgnored,
            microg = microgOf(phone.installed(MICROG_7), phone.installed(MICROG.packageName)),
            location = maps?.let { location(it.packageName) },
            shortLink = shortLink,
            mapsLink = mapsLink,
            androidAuto = phone.installed(Packages.ANDROID_AUTO),
            shortLinkHolders = holders(SHORT_LINK_HOST, shortLink),
            mapsLinkHolders = holders("www.google.com", mapsLink),
            outdated = outdated,
        )
    }

    private fun location(app: String): LocationAccess {
        fun granted(permission: String) = packages.checkPermission(permission, app) == PERMISSION_GRANTED
        return when {
            granted(ACCESS_FINE_LOCATION) -> LocationAccess.PRECISE
            granted(ACCESS_COARSE_LOCATION) -> LocationAccess.APPROXIMATE
            else -> LocationAccess.NONE
        }
    }

    /**
     * The other apps because of which Android would refuse to choose the patched Maps for [host]: enabled, allowed to
     * open links and verified for it. Of those this app may not see only the one that opens it, [target], is known.
     */
    @SuppressLint("QueryPermissionsNeeded") // Those named in the manifest are meant.
    private fun holders(host: String, target: LinkTarget): List<LinkTarget.App> {
        fun verified(app: String): Boolean? = verifiedHosts(app)?.let { holds(it, host) }
        val opens = (target as? LinkTarget.App)?.takeIf { !it.browser && verified(it.packageName) == null }
        val found = packages.getInstalledApplications(0)
            .filter { it.enabled && it.packageName != Packages.PATCHED_MAPS && verified(it.packageName) == true }
            .map { LinkTarget.App(it.packageName, it.loadLabel(packages).toString()) }
            .sortedBy { it.label }
        return (found + listOfNotNull(opens)).filter { it.packageName != Packages.PATCHED_MAPS }.distinctBy { it.packageName }
    }

    /** What came of approving the links. */
    fun linksNow() = LinksNow.of(verifiedHosts(Packages.PATCHED_MAPS).orEmpty())

    /** The hosts [app] is verified for, none if it may not open links; null if Android does not say. */
    private fun verifiedHosts(app: String): Set<String>? = try {
        context.getSystemService(DomainVerificationManager::class.java)?.getDomainVerificationUserState(app)?.let { state ->
            if (!state.isLinkHandlingAllowed) emptySet()
            else state.hostToStateMap.filterValues { it == DomainVerificationUserState.DOMAIN_STATE_VERIFIED }.keys
        }
    } catch (_: Exception) {
        null
    }

    /** Who would open it. */
    private fun target(url: String): LinkTarget {
        val intent = Intent(Intent.ACTION_VIEW, url.toUri()).addCategory(Intent.CATEGORY_BROWSABLE)
        val activity = packages.resolveActivity(intent, MATCH_DEFAULT_ONLY)?.activityInfo ?: return LinkTarget.Unknown
        val browser = packages.resolveActivity(Intent(intent).setData("https://example.com/".toUri()), MATCH_DEFAULT_ONLY)
        return if (activity.packageName == "android" || activity.name.endsWith("ResolverActivity")) LinkTarget.Asks
        else LinkTarget.App(
            activity.packageName,
            activity.applicationInfo.loadLabel(packages).toString(),
            browser = activity.packageName == browser?.activityInfo?.packageName,
        )
    }
}
