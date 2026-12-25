package app.template.patches.onedm

import app.morphe.patcher.patch.resourcePatch
import org.w3c.dom.Document
import org.w3c.dom.Element

private const val ANDROID_NS = "http://schemas.android.com/apk/res/android"
private const val IDM_PATCH_MARKER_META = "idm.patched.by.ginarena"
private const val IDM_SELECTION_META = "idm.patched.by.ginarena.selection.v1"

// All cards depend on this lightweight session guard, including cards that do not
// otherwise remove manifest components. Reset the state on every patching run.
internal val idmSessionPatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { manifest ->
            val root = manifest.documentElement
            val versionCode = root.getAttributeNS(ANDROID_NS, "versionCode").ifEmpty { root.getAttribute("android:versionCode") }
            if (versionCode != "30271") throw IllegalStateException("Only 1DM 21.0 build 30271 is supported; found versionCode $versionCode.")
            idmAlreadyPatched = manifest.hasIdmMarker()
            idmCurrentSelections.clear()
            val app = manifest.getElementsByTagName("application").item(0) as? Element
                ?: throw IllegalStateException("1DM manifest has no application")
            val selections = (0 until app.childNodes.length).mapNotNull { i ->
                val child = app.childNodes.item(i) as? Element ?: return@mapNotNull null
                if (child.tagName == "meta-data" && child.androidName() == IDM_SELECTION_META)
                    child.getAttributeNS(ANDROID_NS, "value") else null
            }
            if (selections.size > 1 || (idmAlreadyPatched && selections.size != 1) || (!idmAlreadyPatched && selections.isNotEmpty()))
                throw IllegalStateException("1DM previous selection is unknown; patch the stock APKM instead.")
            idmPriorSelection = selections.singleOrNull()
            app.upsertMetaData(manifest, mapOf(IDM_PATCH_MARKER_META to "true"))
        }
    }
    finalize {
        val selected = "v1:" + idmCurrentSelections.sorted().joinToString(",")
        if (idmAlreadyPatched && selected != idmPriorSelection)
            throw IllegalStateException("1DM patch selection or options changed; patch the stock APKM instead.")
        document("AndroidManifest.xml").use { manifest ->
            val app = manifest.getElementsByTagName("application").item(0) as? Element
                ?: throw IllegalStateException("1DM manifest has no application")
            app.upsertMetaData(manifest, mapOf(IDM_SELECTION_META to selected))
        }
    }
}

/** Reset from the input manifest by idmSessionPatch for each patching run. */
internal var idmAlreadyPatched = false
internal var idmPriorSelection: String? = null
internal val idmCurrentSelections = mutableSetOf<String>()

/** True when this manifest already carries [IDM_PATCH_MARKER_META] from an earlier run. */
private fun Document.hasIdmMarker(): Boolean {
    val children = (getElementsByTagName("application").item(0) as? Element)?.childNodes ?: return false
    for (i in 0 until children.length) {
        val child = children.item(i) as? Element ?: continue
        if (child.tagName == "meta-data" && child.androidName() == IDM_PATCH_MARKER_META) return true
    }
    return false
}

/** Adds or replaces the `<meta-data>` entries on this `<application>` element. */
private fun Element.upsertMetaData(doc: Document, entries: Map<String, String>) {
    entries.forEach { (name, value) ->
        val existing = (0 until childNodes.length)
            .map { childNodes.item(it) as? Element }
            .firstOrNull { it != null && it.tagName == "meta-data" && it.androidName() == name }
        val target = existing ?: run {
            val created = doc.createElement("meta-data")
            appendChild(created)
            created
        }
        target.setAttributeNS(ANDROID_NS, "android:name", name)
        target.setAttributeNS(ANDROID_NS, "android:value", value)
    }
}

private fun Document.removeByPredicate(tagName: String, predicate: (String) -> Boolean) {
    val nodes = getElementsByTagName(tagName)
    val toRemove = ArrayList<Element>()
    for (i in 0 until nodes.length) {
        val el = nodes.item(i) as? Element ?: continue
        if (predicate(el.androidName())) {
            toRemove.add(el)
        }
    }
    for (el in toRemove) {
        el.parentNode?.removeChild(el)
    }
}

private fun Element.androidName(): String =
    getAttributeNS(ANDROID_NS, "name").ifEmpty { getAttribute("android:name") }
