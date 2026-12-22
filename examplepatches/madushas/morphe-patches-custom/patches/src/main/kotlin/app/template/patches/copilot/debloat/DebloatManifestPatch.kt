package app.template.patches.copilot.debloat

import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.COPILOT_COMPATIBILITY
import org.w3c.dom.Document
import org.w3c.dom.Element

internal val COPILOT_DEBLOAT_COMPONENTS = setOf(
    // Release-only Compose preview tooling, exported with no permission.
    "androidx.compose.ui.tooling.PreviewActivity",
)

/** Disables release-only Compose preview tooling shipped in the Copilot manifest. */
@Suppress("unused")
val copilotDebloatPatch = patch(
    name = "Debloat manifest",
    description = "Disables the exported Compose preview tooling activity in the manifest. " +
        "Keeps Copilot document, Lens, Teams, Intune and accounting components untouched.",
    default = true,
) {
    category("Debloat")
    compatibleWith(COPILOT_COMPATIBILITY)

    execute {
        document("AndroidManifest.xml").use(::applyCopilotDebloatManifest)
    }
}

internal fun applyCopilotDebloatManifest(document: Document) {
    val elements = document.getElementsByTagName("*")
    for (i in 0 until elements.length) {
        val element = elements.item(i) as? Element ?: continue
        if (element.getAttribute("android:name") in COPILOT_DEBLOAT_COMPONENTS) {
            element.setAttribute("android:enabled", "false")
            if (element.getAttribute("android:exported").isNotEmpty()) {
                element.setAttribute("android:exported", "false")
            }
        }
    }
}
