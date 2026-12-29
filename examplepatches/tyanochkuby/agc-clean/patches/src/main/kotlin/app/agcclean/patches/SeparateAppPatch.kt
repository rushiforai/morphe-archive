package app.agcclean.patches

import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import org.w3c.dom.Element

private const val PACKAGE = "com.agc.gcam96"
private const val NEW_PACKAGE = "com.agc.gcam96clean"
private const val LABEL = "Camera (Clean)"

@Suppress("unused")
val separateAppPatch = patch(
    name = "Install next to AGC",
    description = "Installs as its own app named Camera (Clean), so the original AGC can stay.",
    default = true,
) {
    compatibleWith(AGC)

    execute {
        document("AndroidManifest.xml").use { document ->
            val elements = document.getElementsByTagName("*").let { all -> List(all.length) { all.item(it) as Element } }
            elements.forEach { element ->
                List(element.attributes.length) { element.attributes.item(it) }
                    .filter { it.nodeValue == PACKAGE || it.nodeValue.startsWith("$PACKAGE.") }
                    .forEach { it.nodeValue = NEW_PACKAGE + it.nodeValue.removePrefix(PACKAGE) }
            }
            elements.single { it.tagName == "application" }.setAttribute("android:label", LABEL)
        }
    }
}
