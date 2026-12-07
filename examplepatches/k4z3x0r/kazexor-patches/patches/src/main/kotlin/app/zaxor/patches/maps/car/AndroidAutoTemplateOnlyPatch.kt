package app.zaxor.patches.maps.car

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import app.zaxor.patches.maps.shared.Constants.COMPATIBILITY_MAPS
import org.w3c.dom.Element

private const val ANDROID_NS = "http://schemas.android.com/apk/res/android"

/**
 * Declares patched Maps strictly as an Android Auto Car App Library `template` navigation app,
 * stripping legacy Google-private `CATEGORY_PROJECTION` filters and non-template capabilities
 * that can cause certain head units to fall back to messaging ("No new messages during this drive").
 * Based on shuili1013/Maps-AA-AnyMode-Morphe (GPL-3.0). Opt-in (default = false).
 */
@Suppress("unused")
val androidAutoTemplateOnlyPatch = resourcePatch(
    name = "Android Auto template-only app",
    description = "Optional: declares Maps strictly as an Android Auto navigation (template) app and removes " +
        "legacy projection intent filters that can cause some head units to fall back to messaging.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    dependsOn(nativeCarNavigationPatch)

    execute {
        var descriptor: String? = null

        document("AndroidManifest.xml").use { doc ->
            fun elements(tag: String) = doc.getElementsByTagName(tag).let { nodes ->
                (0 until nodes.length).map { nodes.item(it) as Element }
            }
            val application = doc.getElementsByTagName("application").item(0) as Element
            descriptor = elements("meta-data").singleOrNull {
                it.parentNode == application &&
                    it.getAttributeNS(ANDROID_NS, "name") == "com.google.android.gms.car.application"
            }?.getAttributeNS(ANDROID_NS, "resource")
                ?.takeIf { it.startsWith("@xml/") }?.removePrefix("@xml/")
                ?: throw PatchException("Maps' Android Auto descriptor meta-data not found")

            for (service in elements("service")) {
                val filters = service.getElementsByTagName("intent-filter").let { nodes ->
                    (0 until nodes.length).map { nodes.item(it) as Element }
                }
                for (filter in filters) {
                    val categories = filter.getElementsByTagName("category")
                    val isProjection = (0 until categories.length).any {
                        (categories.item(it) as Element).getAttributeNS(ANDROID_NS, "name")
                            .startsWith("com.google.android.gms.car.category.CATEGORY_PROJECTION")
                    }
                    if (isProjection) service.removeChild(filter)
                }
            }
        }

        document("res/xml/$descriptor.xml").use { doc ->
            val root = doc.documentElement
            val uses = doc.getElementsByTagName("uses").let { nodes ->
                (0 until nodes.length).map { nodes.item(it) as Element }
            }
            if (uses.isEmpty()) throw PatchException("Maps' Android Auto descriptor has no capabilities")
            val removed = uses.filter { it.getAttribute("name") != "template" }
            if (removed.size == uses.size) {
                throw PatchException("Maps declares no template capability; select Native navigation for any Android Auto host")
            }
            removed.forEach(root::removeChild)
        }
    }
}
