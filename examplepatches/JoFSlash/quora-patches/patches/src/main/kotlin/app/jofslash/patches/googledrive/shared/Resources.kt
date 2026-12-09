package app.jofslash.patches.googledrive.shared

import app.morphe.patcher.patch.PatchException
import org.w3c.dom.Document
import org.w3c.dom.Element

internal fun Document.elements(): List<Element> =
    getElementsByTagName("*").let { all -> (0 until all.length).map { all.item(it) as Element } }

/**
 * Moves the layout's views with these ids into a parent that is gone. The app looks the views up and
 * shows them itself, so they have to stay in the layout.
 */
internal fun Document.hideViews(vararg names: String) = names.forEach { name ->
    val view = elements().singleOrNull { it.getAttribute("android:id").substringAfter('/') == name }
        ?: throw PatchException("Couldn't find $name in the layout")
    val parent = createElement("FrameLayout").apply {
        setAttribute("android:visibility", "gone")
        setAttribute("android:layout_width", "wrap_content")
        setAttribute("android:layout_height", "wrap_content")
    }
    view.parentNode.replaceChild(parent, view)
    parent.appendChild(view)
}
