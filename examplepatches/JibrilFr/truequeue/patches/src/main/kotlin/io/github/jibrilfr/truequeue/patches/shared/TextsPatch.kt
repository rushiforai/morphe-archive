package io.github.jibrilfr.truequeue.patches.shared

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.readXml
import app.morphe.patcher.patch.resourceXml

/** The folders of the translations. English is the reference. */
private val TRANSLATIONS = listOf("values", "values-fr")

/** Adds the texts of the extension to the app. */
internal val textsPatch = patch {
    execute {
        TRANSLATIONS.forEach { folder ->
            val source = object {}.javaClass.classLoader.getResourceAsStream("truequeue/$folder/strings.xml")!!
            source.use(::readXml).use { texts ->
                // Adds the texts to those of the app, without reading them.
                resourceXml("res/$folder/strings.xml", copy = false).use { strings ->
                    texts.root.children.forEach { strings.root.appendCopy(it) }
                }
            }
        }
    }
}
