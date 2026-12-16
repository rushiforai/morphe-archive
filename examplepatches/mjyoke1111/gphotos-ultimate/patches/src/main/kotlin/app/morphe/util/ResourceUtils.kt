/*
 * Copyright 2025 Morphe (https://github.com/MorpheApp/morphe-patches)
 * Hard forked from ReVanced (https://gitlab.com/ReVanced/revanced-patches).
 * Licensed under GNU GPLv3 with Additional Terms under Section 7 (see NOTICE).
 * Section 7b attribution satisfied by retaining this comment block.
 */
package app.morphe.util

import app.morphe.patcher.patch.ResourcePatchContext
import app.morphe.patcher.util.Document
import org.w3c.dom.*
import java.io.InputStream
import java.nio.file.*

private val classLoader = object {}.javaClass.classLoader

fun NodeList.asSequence() = (0 until length).asSequence().map { item(it) }

@Suppress("UNCHECKED_CAST")
fun Node.childElementsSequence() = childNodes.asSequence().filter { it.nodeType == Node.ELEMENT_NODE } as Sequence<Element>

fun ResourcePatchContext.copyResources(sourceResourceDirectory: String, vararg resources: ResourceGroup) {
    val target = this["res", false]
    for (group in resources) {
        group.resources.forEach { res ->
            Files.createDirectories(target.resolve(group.resourceDirectoryName).toPath())
            val rel = "${group.resourceDirectoryName}/$res"
            val stream = inputStreamFromBundledResource(sourceResourceDirectory, rel)
                ?: throw IllegalArgumentException("Could not find resource: $rel in directory: $sourceResourceDirectory")
            stream.use { Files.copy(it, target.resolve(rel).toPath(), StandardCopyOption.REPLACE_EXISTING) }
        }
    }
}

internal fun inputStreamFromBundledResource(sourceResourceDirectory: String, resourceFile: String): InputStream? =
    classLoader.getResourceAsStream("$sourceResourceDirectory/$resourceFile")

class ResourceGroup(val resourceDirectoryName: String, vararg val resources: String)

internal fun Document.getNode(tagName: String) = getElementsByTagName(tagName).item(0)

internal fun Node.adoptChild(tagName: String, block: Element.() -> Unit) {
    val child = ownerDocument.createElement(tagName)
    child.block()
    appendChild(child)
}
