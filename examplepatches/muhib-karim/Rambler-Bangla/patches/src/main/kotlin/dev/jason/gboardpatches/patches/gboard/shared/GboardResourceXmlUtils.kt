package dev.jason.gboardpatches.patches.gboard.shared

import app.morphe.patcher.patch.ResourcePatchContext
import kotlin.text.Charsets.UTF_8
import org.w3c.dom.*

internal const val ANDROID_NS = "http://schemas.android.com/apk/res/android"

internal fun ResourcePatchContext.copyIndexedBundledAssets(resourceRoot: String, targetRoot: String, label: String) {
    val loader = object {}.javaClass.classLoader; val indexPath = "$resourceRoot/index.txt"
    val indexed = loader.getResourceAsStream(indexPath)?.bufferedReader(UTF_8)?.use { r ->
        r.lineSequence().map { it.trim() }.filter { it.isNotEmpty() && !it.startsWith("#") }.toList()
    } ?: error("$label asset index \"$indexPath\" not found")
    check(indexed.isNotEmpty()) { "$label asset index \"$indexPath\" does not list any assets" }
    indexed.forEach { rel ->
        val resPath = "$resourceRoot/$rel"
        val bytes = loader.getResourceAsStream(resPath)?.use { it.readBytes() } ?: error("$label asset resource \"$resPath\" not found")
        this["$targetRoot/$rel", false].apply { parentFile?.mkdirs(); outputStream().use { it.write(bytes) } }
    }
}

internal fun Document.findSoftkeyTemplate(id: String) =
    getElementsByTagName("softkey_template").elements().firstOrNull { it.getAttribute("id") == id } ?: error("Could not find softkey_template with id $id")

internal fun Document.findSoftkeyList(templateId: String) =
    getElementsByTagName("softkey_list").elements().firstOrNull { it.getAttribute("template_id") == templateId } ?: error("Could not find softkey_list with template_id $templateId")

internal fun ensureTemplateAction(templateElement: Element, type: String, data: String, popupLabel: String) {
    val action = templateElement.childElements("action").firstOrNull { it.getAttribute("type") == type }
        ?: templateElement.ownerDocument.createElement("action").also { created ->
            templateElement.childElements("action").firstOrNull { it.getAttribute("type") == "LONG_PRESS" }
                ?.let { templateElement.insertBefore(created, it) } ?: templateElement.appendChild(created)
        }
    action.setAttribute("type", type); action.setAttribute("data", data); action.setAttribute("intention", "COMMIT")
    action.setAttribute("keycode", "PLAIN_TEXT"); action.setAttribute("popup_label", popupLabel)
}

internal fun setFooterLabelValue(templateElement: Element, location: String, value: String) {
    val label = templateElement.childElements("label").firstOrNull { it.getAttribute("location") == location }
        ?: templateElement.ownerDocument.createElement("label").also(templateElement::appendChild)
    label.setAttribute("location", location); label.setAttribute("value", value)
}

internal fun Node.insertAfter(newNode: Node, referenceNode: Node) {
    val parent = if (nodeType == Node.DOCUMENT_NODE) (this as Document).documentElement else this
    referenceNode.nextSibling?.let { parent.insertBefore(newNode, it) } ?: parent.appendChild(newNode)
}

internal fun NodeList.elements(): Sequence<Element> = (0 until length).asSequence().mapNotNull { item(it) as? Element }
internal fun Element.childElements(tagName: String? = null) = childNodes.elements().filter { tagName == null || it.tagName == tagName }
