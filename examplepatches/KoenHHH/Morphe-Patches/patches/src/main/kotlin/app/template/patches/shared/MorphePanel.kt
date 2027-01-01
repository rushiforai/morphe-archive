package app.template.patches.shared

import org.w3c.dom.Element
import java.io.File

internal fun Element.child(tag: String, vararg attributes: Pair<String, String>): Element {
    val element = ownerDocument.createElement(tag)
    attributes.forEach { (name, value) -> element.setAttribute(name, value) }
    appendChild(element)
    return element
}

/** Layout of the "KH Patches" section, drawn by the extension's MorphePanel. */
internal fun addPanelLayout(file: File) = file.writeText(
    """<?xml version="1.0" encoding="utf-8"?>
<app.template.extension.MorphePanel xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent"
    android:layout_height="wrap_content" />
"""
)
