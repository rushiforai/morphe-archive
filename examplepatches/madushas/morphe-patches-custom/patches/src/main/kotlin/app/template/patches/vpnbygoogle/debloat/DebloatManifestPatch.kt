package app.template.patches.vpnbygoogle.debloat

import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.WILDLIFE_COMPATIBILITY
import org.w3c.dom.Document
import org.w3c.dom.Element

internal val WILDLIFE_DEBLOAT_COMPONENTS = setOf(
    // Release-only Compose preview tooling, exported with no permission.
    "androidx.compose.ui.tooling.PreviewActivity",
    // Hidden debug-only Compose flags editor: the menu item is forced invisible and the
    // backing flags store exposes an empty, non-toggleable list.
    "com.google.android.apps.privacy.wildlife.settings.settingsui.compose.FlagsSettingsComposeActivity",
    // Diagnostic/doctor broadcast receiver and WorkManager/remotecallback diagnostics.
    "com.google.android.libraries.appdoctor.AppDoctorReceiver",
    "androidx.work.impl.diagnostics.DiagnosticsReceiver",
    "androidx.remotecallback.ProviderRelayReceiver",
)

/** Disables diagnostic and preview-only manifest components that VPN by Google never needs. */
@Suppress("unused")
val wildlifeDebloatPatch = patch(
    name = "Debloat manifest",
    description = "Disables the exported Compose preview activity, the hidden debug flags " +
        "editor, the AppDoctor diagnostic receiver, WorkManager diagnostics receiver and the " +
        "generated remotecallback relay in the manifest. Keeps the VPN service, tile, " +
        "notifications, settings and account providers.",
    default = true,
) {
    category("Debloat")
    compatibleWith(WILDLIFE_COMPATIBILITY)

    execute {
        document("AndroidManifest.xml").use(::applyWildlifeDebloatManifest)
    }
}

internal fun applyWildlifeDebloatManifest(document: Document) {
    val elements = document.getElementsByTagName("*")
    for (i in 0 until elements.length) {
        val element = elements.item(i) as? Element ?: continue
        if (element.getAttribute("android:name") in WILDLIFE_DEBLOAT_COMPONENTS) {
            element.setAttribute("android:enabled", "false")
            if (element.getAttribute("android:exported").isNotEmpty()) {
                element.setAttribute("android:exported", "false")
            }
        }
    }
}
