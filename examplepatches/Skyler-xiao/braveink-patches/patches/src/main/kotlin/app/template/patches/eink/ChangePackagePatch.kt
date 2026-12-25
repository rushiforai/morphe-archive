package app.template.patches.eink

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import app.template.patches.shared.Constants.COMPATIBILITY_BRAVE
import org.w3c.dom.Element

private const val ORIGINAL = "com.brave.browser"
private const val NEW = "com.brave.browser.eink"

// Benennt das Paket um, damit die App NEBEN dem echten Brave läuft. Alle Vorkommen stehen im
// Manifest als Attributwerte (package, Berechtigungen, Provider-Authorities, taskAffinity);
// die Klassen heißen org.chromium.* und bleiben unverändert.
@Suppress("unused")
val changePackagePatch = resourcePatch(
    name = "Own package ID",
    description = "Changes com.brave.browser to $NEW so it installs next to the normal Brave.",
    default = true
) {
    compatibleWith(COMPATIBILITY_BRAVE)

    dependsOn(menuEntry("package"))

    execute {
        var changed = 0
        document("AndroidManifest.xml").use { doc ->
            val all = doc.getElementsByTagName("*")
            for (i in 0 until all.length) {
                val element = all.item(i) as? Element ?: continue
                val attributes = element.attributes
                for (j in 0 until attributes.length) {
                    val attribute = attributes.item(j)
                    val value = attribute.nodeValue
                    // Nur exakte Paket-Präfixe, keine Klassennamen wie org.chromium.*
                    if (value == ORIGINAL || value.startsWith("$ORIGINAL.") || value.contains(";$ORIGINAL.")) {
                        attribute.nodeValue = value.replace(ORIGINAL, NEW)
                        changed++
                    }
                }
            }
        }
        println("Package ID: rewrote $changed attributes")
        if (changed == 0) throw PatchException("No occurrence of $ORIGINAL found")
    }
}
