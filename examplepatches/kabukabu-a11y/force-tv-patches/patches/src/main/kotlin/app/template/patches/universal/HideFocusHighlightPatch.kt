package app.template.patches.universal

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.ResourcePatchContext
import app.morphe.patcher.patch.resourcePatch
import org.w3c.dom.Document
import org.w3c.dom.Element
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory
import javax.xml.transform.OutputKeys
import javax.xml.transform.TransformerFactory
import javax.xml.transform.dom.DOMSource
import javax.xml.transform.stream.StreamResult

private const val ANDROID_NAMESPACE = "http://schemas.android.com/apk/res/android"
private const val FOCUS_HIGHLIGHT_ITEM = "android:defaultFocusHighlightEnabled"

private fun readXml(file: File): Document {
    val factory = DocumentBuilderFactory.newInstance()
    factory.isNamespaceAware = true
    return factory.newDocumentBuilder().parse(file)
}

private fun saveXml(file: File, document: Document) {
    val transformer = TransformerFactory.newInstance().newTransformer()
    transformer.setOutputProperty(OutputKeys.ENCODING, "UTF-8")
    transformer.setOutputProperty(OutputKeys.INDENT, "no")
    file.outputStream().use { output ->
        transformer.transform(DOMSource(document), StreamResult(output))
    }
}

/**
 * Turns off Android's default focus highlight in every theme the app
 * declares for its <application> and activities.
 *
 * Since Android 8 the framework draws a translucent yellow-green box
 * around a focused view that has no focus style of its own. Real TV
 * builds disable it system-wide (config_useDefaultFocusHighlight=false),
 * but phones and tablets such as Pixel keep it on, so an app forced
 * into its TV interface shows the box around whatever has D-pad focus
 * (for Flutter apps, around the whole screen). Without root the system
 * setting cannot change, so the per-theme attribute
 * android:defaultFocusHighlightEnabled=false is added instead, which
 * every view in that theme inherits. Focus styles the app draws itself
 * are unchanged.
 */
private fun ResourcePatchContext.disableDefaultFocusHighlight() {
    val manifest = readXml(get("AndroidManifest.xml"))

    val themeNames = linkedSetOf<String>()
    for (tag in listOf("application", "activity", "activity-alias")) {
        val nodes = manifest.getElementsByTagName(tag)
        for (i in 0 until nodes.length) {
            val element = nodes.item(i) as Element
            var theme = element.getAttributeNS(ANDROID_NAMESPACE, "theme")
            if (theme.isEmpty()) theme = element.getAttribute("android:theme")
            if (theme.startsWith("@style/")) themeNames += theme.removePrefix("@style/")
        }
    }
    if (themeNames.isEmpty()) {
        throw PatchException("This app declares no theme of its own in AndroidManifest.xml, so there is no theme to change")
    }

    val stylesFile = get("res/values/styles.xml")
    if (!stylesFile.exists()) throw PatchException("res/values/styles.xml was not found")
    val styles = readXml(stylesFile)

    var matched = 0
    val nodes = styles.getElementsByTagName("style")
    for (i in 0 until nodes.length) {
        val style = nodes.item(i) as Element
        if (style.getAttribute("name") !in themeNames) continue
        matched++

        var existing: Element? = null
        val items = style.getElementsByTagName("item")
        for (j in 0 until items.length) {
            val item = items.item(j) as Element
            if (item.getAttribute("name") == FOCUS_HIGHLIGHT_ITEM) existing = item
        }
        if (existing != null) {
            existing.textContent = "false"
        } else {
            val item = styles.createElement("item")
            item.setAttribute("name", FOCUS_HIGHLIGHT_ITEM)
            item.textContent = "false"
            style.appendChild(item)
        }
    }
    if (matched == 0) {
        throw PatchException(
            "The app's theme(s) ${themeNames.joinToString()} were not found in res/values/styles.xml"
        )
    }
    saveXml(stylesFile, styles)
}

/** Shared, unnamed step so other patches (e.g. Zangetsu's) can depend on it. */
internal val disableFocusHighlightResourcePatch = resourcePatch {
    execute { disableDefaultFocusHighlight() }
}

@Suppress("unused")
val hideFocusHighlightPatch = resourcePatch(
    name = "Hide focus highlight",
    description = "Universal: hides the yellow-green box Android draws around the focused view on phones and tablets (real TVs turn it off). Use together with a Force TV patch. Focus styles the app draws itself are unchanged.",
    default = false
) {
    dependsOn(disableFocusHighlightResourcePatch)
}
