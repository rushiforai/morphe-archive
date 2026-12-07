package app.zen.patches

import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import org.w3c.dom.Element

private val REMOVED_PERMISSIONS = setOf(
    "com.google.android.gms.permission.AD_ID",
    "android.permission.ACCESS_ADSERVICES_AD_ID",
    "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
    "android.permission.ACCESS_ADSERVICES_TOPICS",
)

@Suppress("unused")
val cleanManifestPatch = patch(
    name = "Remove advertising ID permission",
    description = "Удаляет из AndroidManifest.xml разрешение com.google.android.gms.permission.AD_ID " +
        "(и разрешения Privacy Sandbox для рекламы, если они есть).",
    default = true,
) {
    compatibleWith(ZEN_COMPATIBILITY)

    execute {
        document("AndroidManifest.xml").use { document ->
            val nodes = document.getElementsByTagName("uses-permission")
            (nodes.length - 1 downTo 0)
                .map { nodes.item(it) as Element }
                .filter { it.getAttribute("android:name") in REMOVED_PERMISSIONS }
                .forEach { it.parentNode.removeChild(it) }
        }
    }
}
