package app.czyeru.patches.tasks.misc.branding

import app.czyeru.patches.shared.Constants.COMPATIBILITY_TASKS
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import org.w3c.dom.Document
import org.w3c.dom.Element
import org.w3c.dom.NodeList

/** Longer than any launcher shows on one line, and long enough for any name a person picks. */
private const val MAX_APP_NAME = 50

@Suppress("unused")
val changeAppNamePatch = resourcePatch(
    name = "Change app name",
    description = "Shows a name you choose under the app icon, so the patched Tasks.org is easy " +
        "to tell apart from another copy. Inside the app it still says Tasks.org.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_TASKS)

    val appName by stringOption(
        key = "appName",
        default = "Tasks.org",
        title = "App name",
        description = "The name shown under the app icon, up to $MAX_APP_NAME characters.",
        required = true,
    )

    execute {
        // Checked before the manifest is opened, so a refused name changes nothing.
        val name = checkedAppName(appName)
        document("AndroidManifest.xml").use { manifest ->
            val application = manifest.application("Change app name")
            application.setAttribute("android:label", name)
            // The launcher aliases have no label of their own today; a later build that gave one
            // its own label would keep showing it, so each is labeled too.
            manifest.launcherEntries("Change app name").forEach { it.setAttribute("android:label", name) }
        }
    }
}

private fun checkedAppName(raw: String?): String {
    val name = raw?.trim().orEmpty()
    if (name.isEmpty()) throw PatchException("Change app name: type the name to show in this patch's options.")
    // Android reads a label that starts with either as a resource reference, not as text.
    if (name.startsWith("@") || name.startsWith("?")) {
        throw PatchException("Change app name: the name can't start with @ or ?.")
    }
    if (name.length > MAX_APP_NAME) {
        throw PatchException("Change app name: the name is ${name.length} characters, and the limit is $MAX_APP_NAME.")
    }
    return name
}

internal fun Document.application(patch: String): Element =
    getElementsByTagName("application").item(0) as? Element
        ?: throw PatchException("$patch: the manifest has no application element.")

/** Every activity or activity-alias the launcher lists (Tasks has one alias per icon color). */
internal fun Document.launcherEntries(patch: String): List<Element> {
    val entries = (getElementsByTagName("activity").elements() + getElementsByTagName("activity-alias").elements())
        .filter { it.isLauncherEntry() }
    if (entries.isEmpty()) throw PatchException("$patch: the manifest has no launcher entry.")
    return entries
}

private fun Element.isLauncherEntry(): Boolean =
    getElementsByTagName("intent-filter").elements().any { filter ->
        "android.intent.action.MAIN" in filter.getElementsByTagName("action").names() &&
            "android.intent.category.LAUNCHER" in filter.getElementsByTagName("category").names()
    }

internal fun NodeList.elements(): List<Element> = (0 until length).mapNotNull { item(it) as? Element }

private fun NodeList.names(): Set<String> = elements().mapTo(mutableSetOf()) { it.getAttribute("android:name") }
