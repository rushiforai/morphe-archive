package fr.jakubiak.patches.shared

import app.morphe.patcher.xml.XmlElement

/** Appends an element with the given attributes. */
internal fun XmlElement.child(tag: String, vararg attributes: Pair<String, String>) =
    appendChild(tag) { attributes.forEach { (name, value) -> setAttribute(name, value) } }
