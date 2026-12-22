package app.template.patches.bing.debug

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.BING_COMPATIBILITY
import org.w3c.dom.Document
import org.w3c.dom.Element

internal const val DEBUG_ACTIVITY =
    "com.microsoft.sapphire.runtime.debug.DebugEntranceActivity"
private const val DEBUG_ALIAS = "com.microsoft.bing.morphe.DebugEntrance"

/** Adds a launcher shortcut to the feature/flight/debug UI already shipped in Bing. */
@Suppress("unused")
val bingDebugLauncherPatch = patch(
    name = "Show hidden debug tools",
    description = "Adds an optional 'Copilot Debug' launcher entry for Bing's built-in debug " +
        "activity: feature switches, experiment and flight management, endpoint overrides, " +
        "telemetry tools, mock location, build information and testing utilities. Off by default.",
    default = false,
) {
    compatibleWith(BING_COMPATIBILITY)

    execute {
        document("AndroidManifest.xml").use(::applyBingDebugLauncher)
    }
}

internal fun applyBingDebugLauncher(document: Document) {
    val activities = document.getElementsByTagName("activity")
    val debugExists = (0 until activities.length)
        .map { activities.item(it) as? Element }
        .filterNotNull()
        .any { it.getAttribute("android:name") == DEBUG_ACTIVITY }
    if (!debugExists) {
        throw PatchException("Show hidden debug tools: $DEBUG_ACTIVITY is missing")
    }

    val existingAliases = document.getElementsByTagName("activity-alias")
    val alreadyAdded = (0 until existingAliases.length)
        .map { existingAliases.item(it) as? Element }
        .filterNotNull()
        .any { it.getAttribute("android:name") == DEBUG_ALIAS }
    if (alreadyAdded) return

    val application = document.getElementsByTagName("application").item(0) as Element
    val alias = document.createElement("activity-alias")
    alias.setAttribute("android:name", DEBUG_ALIAS)
    alias.setAttribute("android:targetActivity", DEBUG_ACTIVITY)
    alias.setAttribute("android:exported", "true")
    alias.setAttribute("android:label", "Copilot Debug")

    val filter = document.createElement("intent-filter")
    val action = document.createElement("action")
    action.setAttribute("android:name", "android.intent.action.MAIN")
    filter.appendChild(action)
    val category = document.createElement("category")
    category.setAttribute("android:name", "android.intent.category.LAUNCHER")
    filter.appendChild(category)
    alias.appendChild(filter)
    application.appendChild(alias)
}
