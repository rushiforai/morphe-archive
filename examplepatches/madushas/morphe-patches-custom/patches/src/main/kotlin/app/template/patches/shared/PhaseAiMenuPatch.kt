package app.template.patches.shared

import app.morphe.patcher.patch.PatchException
import org.w3c.dom.Document
import org.w3c.dom.Element

internal const val PHASE_AI_INIT_PROVIDER = "app.template.extension.phaseai.PhaseAiInitProvider"

/**
 * Registers the startup provider that initializes Phase AI settings and safe mode once
 * per process, before any runtime hook reads a switch. Idempotent.
 */
internal fun installPhaseAiRuntimeProvider(doc: Document) {
    val manifest = doc.documentElement ?: throw PatchException("Manifest document has no root")
    val application = doc.getElementsByTagName("application").item(0) as? Element
        ?: throw PatchException("Manifest has no <application> element")
    val packageName = manifest.getAttribute("package").takeIf { it.isNotBlank() }
        ?: throw PatchException("Manifest has no package attribute")
    val providers = doc.getElementsByTagName("provider")
    val present = (0 until providers.length).any {
        (providers.item(it) as? Element)?.getAttribute("android:name") == PHASE_AI_INIT_PROVIDER
    }
    if (present) return
    val provider = doc.createElement("provider")
    provider.setAttribute("android:name", PHASE_AI_INIT_PROVIDER)
    provider.setAttribute("android:authorities", "$packageName.morphe.phaseai.init")
    provider.setAttribute("android:exported", "false")
    provider.setAttribute("android:initOrder", "99")
    application.appendChild(provider)
}
