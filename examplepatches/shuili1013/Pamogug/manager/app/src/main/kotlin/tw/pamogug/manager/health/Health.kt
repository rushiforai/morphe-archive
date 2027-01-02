package tw.pamogug.manager.health

import androidx.annotation.StringRes
import tw.pamogug.core.Packages
import tw.pamogug.manager.R
import tw.pamogug.manager.install.AppRecord
import tw.pamogug.manager.install.InstallSource
import tw.pamogug.manager.microg.MICROG
import tw.pamogug.manager.microg.Microg

enum class Status { OK, WARNING, PROBLEM, UNKNOWN }

enum class Fix(@param:StringRes val label: Int) {
    PATCH(R.string.fix_patch), REINSTALL(R.string.fix_reinstall),
    /** Several buttons, see MicrogActions. */
    MICROG(R.string.fix_microg),
    ENABLE_MAPS(R.string.fix_app_info), PERMISSION(R.string.fix_permission), LINKS(R.string.fix_links),
    ANDROID_AUTO(R.string.fix_android_auto),
}

data class Message(@param:StringRes val id: Int, val args: List<String>) {
    constructor(@StringRes id: Int, vararg args: String) : this(id, args.toList())
}

data class Check(
    @param:StringRes val title: Int,
    val status: Status,
    val detail: Message,
    val fix: Fix? = null,
    /** The apps that have to give up a link before [fix] can work. */
    val linkOwners: List<LinkTarget.App> = emptyList(),
    /** To be run on a computer, or by Shizuku. */
    val command: String? = null,
)

/** Which app Android opens a link with. */
sealed interface LinkTarget {
    data class App(val packageName: String, val label: String, val browser: Boolean = false) : LinkTarget
    data object Asks : LinkTarget
    data object Unknown : LinkTarget
}

const val SHORT_LINK_HOST = "maps.app.goo.gl"
private val LINK_HOSTS = listOf("www.google.com", "google.com", "goo.gl", SHORT_LINK_HOST)

/**
 * What gives the patched Maps the links where Android refuses the choice in the settings: there an app cannot be
 * chosen for a host that another one is verified for, but the shell may approve it beside that one. Only hosts Maps
 * declares with autoVerify are taken, maps.app.goo.gl among them since "Open maps.app.goo.gl links" does so.
 */
val LINK_ARGUMENTS = listOf("pm", "set-app-links", "--package", Packages.PATCHED_MAPS, "STATE_APPROVED") + LINK_HOSTS

/** The same for a computer. */
val LINK_COMMAND = "adb shell " + LINK_ARGUMENTS.joinToString(" ")

/** What the phone says of the links after [LINK_ARGUMENTS] have been run. */
enum class LinksNow(@param:StringRes val said: Int) {
    ALL(R.string.links_done),
    /** Maps was patched before it declared maps.app.goo.gl so that it can be approved. */
    NOT_SHORT(R.string.links_not_short),
    NONE(R.string.links_failed);

    companion object {
        /** [approved]: the hosts that the patched Maps is verified for. */
        fun of(approved: Collection<String>) = when {
            LINK_HOSTS.all { it in approved } -> ALL
            LINK_HOSTS.all { it in approved || it == SHORT_LINK_HOST } -> NOT_SHORT
            else -> NONE
        }
    }
}

/** Whether an app with these [verified] hosts, wildcards among them, is verified for [host]. */
fun holds(verified: Collection<String>, host: String) =
    verified.any { it == host || it.startsWith("*.") && host.endsWith(it.drop(1)) }

enum class LocationAccess { PRECISE, APPROXIMATE, NONE }

/** What the phone says, gathered by [HealthProbe] and judged by [checks]. */
data class HealthFacts(
    val maps: AppRecord?,
    val source: InstallSource?,
    /** Whether that is what this app's own installation led to, so that another one would not help. */
    val sourceIgnored: Boolean,
    val microg: Microg,
    val location: LocationAccess?,
    val shortLink: LinkTarget,
    val mapsLink: LinkTarget,
    val androidAuto: AppRecord?,
    /** The other apps verified for the host of each link. */
    val shortLinkHolders: List<LinkTarget.App> = emptyList(),
    val mapsLinkHolders: List<LinkTarget.App> = emptyList(),
    /** Maps was patched with other patches than those in this app. */
    val outdated: Boolean = false,
)

fun checks(facts: HealthFacts): List<Check> {
    val maps = facts.maps
    fun needsMaps(@StringRes title: Int, check: () -> Check) =
        if (maps == null) Check(title, Status.UNKNOWN, Message(R.string.check_needs_maps)) else check()

    return listOf(
        when {
            maps == null -> Check(R.string.check_maps, Status.PROBLEM, Message(R.string.check_maps_missing), Fix.PATCH)
            !maps.enabled -> Check(R.string.check_maps, Status.PROBLEM, Message(R.string.check_disabled, maps.versionName), Fix.ENABLE_MAPS)
            facts.outdated -> Check(R.string.check_maps, Status.WARNING, Message(R.string.check_maps_old, maps.versionName), Fix.PATCH)
            else -> Check(R.string.check_maps, Status.OK, Message(R.string.check_version, maps.versionName))
        },
        needsMaps(R.string.check_source) { sourceCheck(facts.source, facts.sourceIgnored) },
        microgCheck(facts.microg),
        needsMaps(R.string.check_location) {
            when (facts.location) {
                LocationAccess.PRECISE -> Check(R.string.check_location, Status.OK, Message(R.string.check_location_ok))
                LocationAccess.APPROXIMATE ->
                    Check(R.string.check_location, Status.WARNING, Message(R.string.check_location_rough), Fix.PERMISSION)
                LocationAccess.NONE ->
                    Check(R.string.check_location, Status.PROBLEM, Message(R.string.check_location_none), Fix.PERMISSION)
                null -> Check(R.string.check_location, Status.UNKNOWN, Message(R.string.check_unknown), Fix.PERMISSION)
            }
        },
        needsMaps(R.string.check_link_short) { linkCheck(R.string.check_link_short, facts.shortLink, facts.shortLinkHolders, byHand = true) },
        needsMaps(R.string.check_link_maps) { linkCheck(R.string.check_link_maps, facts.mapsLink, facts.mapsLinkHolders, byHand = false) },
        androidAutoCheck(facts.androidAuto),
    )
}

private fun sourceCheck(source: InstallSource?, ignored: Boolean): Check {
    if (source == null) return Check(R.string.check_source, Status.UNKNOWN, Message(R.string.check_unknown))
    // Android hides apps this one may not see, and records none for some; neither can be one of the two accepted.
    val names = arrayOf(source.initiating ?: "—", source.installing ?: "—")
    return if (source.acceptedByAndroidAuto) Check(R.string.check_source, Status.OK, Message(R.string.check_source_ok, *names))
    else if (ignored) Check(R.string.check_source, Status.PROBLEM, Message(R.string.check_source_ignored, *names))
    else Check(R.string.check_source, Status.PROBLEM, Message(R.string.check_source_bad, *names), Fix.REINSTALL)
}

private fun microgCheck(found: Microg): Check {
    val title = R.string.check_microg
    return when (found) {
        is Microg.Current -> Check(title, Status.OK, Message(R.string.check_microg_ok, found.app.versionName), Fix.MICROG)
        is Microg.Older -> Check(title, Status.OK, Message(R.string.check_microg_7, found.app.versionName), Fix.MICROG)
        is Microg.Both -> Check(title, Status.WARNING, Message(R.string.check_microg_both, found.app.versionName, found.older.versionName), Fix.MICROG)
        is Microg.Outdated -> Check(title, Status.WARNING, Message(R.string.check_microg_old, found.app.versionName, MICROG.versionName), Fix.MICROG)
        is Microg.Foreign -> Check(title, Status.WARNING, Message(R.string.check_microg_foreign, found.app.versionName), Fix.MICROG)
        is Microg.Disabled -> Check(title, Status.PROBLEM, Message(R.string.check_disabled, found.app.versionName), Fix.MICROG)
        Microg.Missing -> Check(title, Status.PROBLEM, Message(R.string.check_microg_missing), Fix.MICROG)
    }
}

/**
 * [byHand]: whether to tell how the [holders] can be made to give up the link. For maps.app.goo.gl that is Play services
 * alone; www.google.com is held by the Google app, Calendar and more, which would all lose their links.
 */
private fun linkCheck(@StringRes title: Int, target: LinkTarget, holders: List<LinkTarget.App>, byHand: Boolean): Check {
    if (target == LinkTarget.Unknown) return Check(title, Status.UNKNOWN, Message(R.string.check_unknown), Fix.LINKS)
    if (target is LinkTarget.App && target.packageName == Packages.PATCHED_MAPS) return Check(title, Status.OK, Message(R.string.check_link_ok))
    val status = if (target == LinkTarget.Asks) Status.WARNING else Status.PROBLEM
    val names = holders.joinToString(" / ") { it.label }
    return when {
        holders.isEmpty() -> Check(
            title, status,
            if (target is LinkTarget.App) Message(R.string.check_link_free, target.label) else Message(R.string.check_link_asks),
            Fix.LINKS, command = LINK_COMMAND,
        )
        byHand -> Check(title, status, Message(R.string.check_link_held_short, names), Fix.LINKS, holders, LINK_COMMAND)
        else -> Check(title, status, Message(R.string.check_link_held, names), command = LINK_COMMAND)
    }
}

private fun androidAutoCheck(app: AppRecord?): Check {
    val title = R.string.check_android_auto
    return when {
        app == null -> Check(title, Status.PROBLEM, Message(R.string.check_android_auto_missing), Fix.ANDROID_AUTO)
        !app.enabled -> Check(title, Status.PROBLEM, Message(R.string.check_disabled, app.versionName), Fix.ANDROID_AUTO)
        // Phones ship with an empty placeholder that the Play Store replaces.
        "stub" in app.versionName -> Check(title, Status.PROBLEM, Message(R.string.check_android_auto_stub, app.versionName), Fix.ANDROID_AUTO)
        app.versionName.startsWith("$RULE_READ_FROM.") -> Check(title, Status.OK, Message(R.string.check_version, app.versionName))
        else -> Check(title, Status.OK, Message(R.string.check_android_auto_other, app.versionName, RULE_READ_FROM))
    }
}

/** The Android Auto release whose install source rule this app repeats. */
const val RULE_READ_FROM = "18.3"
