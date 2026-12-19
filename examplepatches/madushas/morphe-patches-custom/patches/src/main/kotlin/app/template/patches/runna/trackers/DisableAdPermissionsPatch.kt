package app.template.patches.runna.trackers

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.template.patches.runna.shared.Constants.COMPATIBILITY_RUNNA
import org.w3c.dom.Document
import org.w3c.dom.Element

/**
 * Advertising identifiers the manifest requests; removing them makes Play services
 * hand back a zeroed advertising ID (hushgram's standard debloat step).
 *
 * Fail-closed on purpose: if a future build drops or renames one of these entries the
 * patch must stop loudly instead of silently debloating half a manifest.
 */
private val AD_PERMISSIONS = listOf(
    "com.google.android.gms.permission.AD_ID",
    "android.permission.ACCESS_ADSERVICES_AD_ID",
    "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
    "android.permission.ACCESS_ADSERVICES_CUSTOM_AUDIENCE",
    "android.permission.ACCESS_ADSERVICES_TOPICS",
)

@Suppress("unused")
val removeAdIdentifierPermissionsPatch = patch(
    name = "Remove advertising identifier permissions",
    description = "Strips the AD_ID and ACCESS_ADSERVICES_* permissions from the manifest " +
        "so Play services returns a zeroed advertising ID. Works as soon as you patch it " +
        "in, with no switch.",
    default = true,
) {
    category("Privacy")
    compatibleWith(COMPATIBILITY_RUNNA)

    execute {
        document("AndroidManifest.xml").use(::removeAdPermissions)
    }
}

internal fun removeAdPermissions(doc: Document) {
    val manifest = doc.getElementsByTagName("manifest").item(0) as Element
    val nodes = manifest.getElementsByTagName("uses-permission")
    val victims = (0 until nodes.length)
        .mapNotNull { nodes.item(it) as? Element }
        .filter { it.getAttribute("android:name") in AD_PERMISSIONS }
    if (victims.size != AD_PERMISSIONS.size) {
        val found = victims.map { it.getAttribute("android:name") }
        throw PatchException(
            "Ad permissions: expected ${AD_PERMISSIONS.size} uses-permission entries, " +
                "found ${victims.size} ($found) — manifest layout changed, re-audit.",
        )
    }
    for (v in victims) {
        (v.parentNode as? Element ?: continue).removeChild(v)
    }
}
