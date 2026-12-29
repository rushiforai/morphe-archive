package app.template.patches.shared

import app.morphe.patcher.patch.PatchException
import org.w3c.dom.Document
import org.w3c.dom.Element

internal const val HOST_MORPHE_SETTINGS_ACTIVITY =
    "app.template.extension.shared.settings.HostMorpheSettingsActivity"
internal const val MORPHE_MENU_PROVIDER =
    "app.template.extension.shared.settings.MorpheMenuProvider"

/**
 * Registers the shared native-themed Morphe settings screen and the startup provider
 * that publishes the launcher long-press shortcut and attaches the Morphe "M" FAB only
 * on host native settings surfaces, never on main/home screens. Idempotent, so it can
 * be called from resource patches that also update the manifest.
 */
internal fun installMorpheMenuManifest(
    doc: Document,
    settingsActivity: String = HOST_MORPHE_SETTINGS_ACTIVITY,
    menuProvider: String = MORPHE_MENU_PROVIDER,
    activityExported: String = "false",
) {
    val manifest = doc.documentElement ?: throw PatchException("Manifest document has no root")
    val application = doc.getElementsByTagName("application").item(0) as? Element
        ?: throw PatchException("Manifest has no <application> element")
    val packageName = manifest.getAttribute("package").takeIf { it.isNotBlank() }
        ?: throw PatchException("Manifest has no package attribute")

    val activities = doc.getElementsByTagName("activity")
    val activityPresent = (0 until activities.length).any {
        (activities.item(it) as? Element)
            ?.getAttribute("android:name") == settingsActivity
    }
    if (!activityPresent) {
        val activity = doc.createElement("activity")
        activity.setAttribute("android:name", settingsActivity)
        activity.setAttribute("android:label", "Morphe settings")
        activity.setAttribute("android:exported", activityExported)
        application.appendChild(activity)
    }

    val providers = doc.getElementsByTagName("provider")
    val providerPresent = (0 until providers.length).any {
        (providers.item(it) as? Element)
            ?.getAttribute("android:name") == menuProvider
    }
    if (!providerPresent) {
        val provider = doc.createElement("provider")
        provider.setAttribute("android:name", menuProvider)
        provider.setAttribute("android:authorities", "$packageName.morphe.menu")
        provider.setAttribute("android:exported", "false")
        provider.setAttribute("android:initOrder", "100")
        application.appendChild(provider)
    }
}
