package app.brokenn.patches.bluetoothwidget.shared

import org.w3c.dom.Document
import org.w3c.dom.Element

internal fun Document.hideDrawerItems(vararg ids: String) {
    val items = getElementsByTagName("item")
    for (index in 0 until items.length) {
        val item = items.item(index) as? Element ?: continue
        val itemId = item.getAttribute("android:id")
        if (ids.any { itemId.contains(it) }) item.setAttribute("android:visible", "false")
    }
}

internal const val DRAWER_MENU = "res/menu/activity_main_drawer.xml"
