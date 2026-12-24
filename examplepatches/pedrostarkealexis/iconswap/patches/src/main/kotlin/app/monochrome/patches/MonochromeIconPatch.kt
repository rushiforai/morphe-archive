/*
 * Copyright 2026 Monochrome Icon Patches
 *
 * Universal Morphe patch that converts an app's adaptive launcher icon into a
 * black-and-white Material You style icon (white background, black glyph).
 */

package app.monochrome.patches

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.listDecodableFiles
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.xml.ResourceXml
import app.morphe.patcher.xml.XmlElement
import java.util.logging.Logger

private val logger = Logger.getLogger("app.morphe.patches.MonochromeIconPatch")

private const val WHITE_BACKGROUND = "@android:color/white"
private const val BLACK = "#FF000000"
private const val MONOCHROME_PREFIX = "morphe_monochrome_"
private const val ANDROID_NS = "http://schemas.android.com/apk/res/android"

private val RESOURCE_REFERENCE = Regex("^@([a-z][a-z0-9_]*)/([A-Za-z0-9_.]+)$")

private fun pluralResourceType(type: String): String =
    if (type.endsWith("s")) type else "${type}s"

/**
 * Resolves resource value aliases of a reference, such as
 * `<mipmap name="photos_launcher">@mipmap/photos_launchericon_release_adaptive</mipmap>`
 * (or `<item type="mipmap" name="...">`) declared in the `mipmaps.xml` values files.
 */
private fun resolveAliasTargets(reference: ResourceReference): List<ResourceReference> {
    val valuesPaths = listDecodableFiles("res/values*/${pluralResourceType(reference.type)}.xml")
    if (valuesPaths.isEmpty()) return emptyList()

    val targets = mutableListOf<ResourceReference>()
    for (path in valuesPaths) {
        resourceXml(path).use { xml ->
            for (element in xml.root.elements()) {
                val name = element.attribute("name") ?: continue
                if (name != reference.name) continue
                val matchesType = when (element.tag) {
                    reference.type -> true
                    "item" -> element.attribute("type") == reference.type
                    else -> false
                }
                if (!matchesType) continue

                val target = ResourceReference.parse(element.text?.trim()) ?: continue
                targets += target
            }
        }
    }
    return targets.distinctBy { it.key }
}

/**
 * Collects [references] and every resource value alias they resolve to, following alias chains and
 * skipping cycles.
 */
private fun expandAliasReferences(references: List<ResourceReference>): List<ResourceReference> {
    val expanded = mutableListOf<ResourceReference>()
    val seen = mutableSetOf<String>()
    val pending = ArrayDeque(references)
    while (pending.isNotEmpty()) {
        val reference = pending.removeFirst()
        if (!seen.add(reference.key)) continue
        expanded += reference
        resolveAliasTargets(reference).forEach { target ->
            if (target.key !in seen) pending.addLast(target)
        }
    }
    return expanded
}

private val COLOR_ATTRIBUTES = listOf(
    "android:fillColor",
    "android:strokeColor",
    "android:color",
    "android:tint",
    "android:startColor",
    "android:centerColor",
    "android:endColor",
)

internal data class ResourceReference(val type: String, val name: String) {
    val key: String get() = "$type/$name"

    fun newDrawableName(): String = "$MONOCHROME_PREFIX${type}_$name"

    companion object {
        fun parse(value: String?): ResourceReference? {
            val match = RESOURCE_REFERENCE.matchEntire(value ?: return null) ?: return null
            return ResourceReference(match.groupValues[1], match.groupValues[2])
        }
    }
}

/**
 * Creates black-tinted copies of drawables referenced by the monochrome / foreground layer.
 *
 * Vector and bitmap XML drawables are copied with `android:tint="#FF000000"`, raster drawables get
 * a `<bitmap android:tint="#FF000000">` wrapper and other XML drawables (layer-list, shape, ...)
 * have their colors rewritten to black. Copies keep the qualifier directory of the original.
 */
private class MonochromeResourceFactory {
    private val created = mutableMapOf<String, String>()
    private val inProgress = mutableSetOf<String>()

    /**
     * @return The reference of the black-tinted copy, or null if the reference cannot be converted.
     */
    fun monochromize(referenceValue: String?): String? {
        val reference = ResourceReference.parse(referenceValue) ?: return null
        if (reference.type != "drawable" && reference.type != "mipmap") return null
        if (reference.name.startsWith(MONOCHROME_PREFIX)) return null

        created[reference.key]?.let { return it }
        if (!inProgress.add(reference.key)) return null

        try {
            val newName = reference.newDrawableName()
            val xmlPaths = listDecodableFiles("res/${reference.type}*/${reference.name}.xml")

            val newReference = if (xmlPaths.isNotEmpty()) {
                for (sourcePath in xmlPaths) {
                    val targetPath = copyTargetPath(sourcePath, reference.type, newName)
                    copyAndTintXml(sourcePath, targetPath)
                }
                "@drawable/$newName"
            } else {
                val aliasReferences = resolveAliasTargets(reference)
                val monochromizedAliases = aliasReferences
                    .mapNotNull { target -> monochromize("@${target.type}/${target.name}") }
                    .distinct()
                if (monochromizedAliases.size == 1) {
                    monochromizedAliases.single()
                } else {
                    createBitmapWrapper(reference, newName)
                    "@drawable/$newName"
                }
            }

            created[reference.key] = newReference
            return newReference
        } finally {
            inProgress.remove(reference.key)
        }
    }

    /**
     * Keeps the configuration qualifiers of [sourcePath] but places the copy under `res/drawable`, since
     * that is the type the new reference uses. XML copies of `mipmap` resources would otherwise end up in
     * a `res/mipmap*` directory that `@drawable/...` cannot see.
     */
    private fun copyTargetPath(sourcePath: String, sourceType: String, newName: String): String {
        val directory = sourcePath.substringBeforeLast('/')
        val prefix = "res/$sourceType"
        val qualifiers = if (directory.startsWith(prefix)) directory.removePrefix(prefix) else ""
        return "res/drawable$qualifiers/$newName.xml"
    }

    private fun copyAndTintXml(sourcePath: String, targetPath: String) {
        resourceXml(sourcePath).use { source ->
            val rootTag = source.root.tag
            val targetFile = resourceFile(targetPath, false)
            targetFile.parentFile.mkdirs()
            targetFile.writeText(
                "<?xml version=\"1.0\" encoding=\"utf-8\"?>\n" +
                    "<$rootTag xmlns:android=\"$ANDROID_NS\"/>\n"
            )

            resourceXml(targetPath).use { target ->
                target.root.copyAttributesFrom(source.root)
                source.root.children.forEach { target.root.appendCopy(it) }

                when (rootTag) {
                    "vector", "bitmap" -> target.root.setAttribute("android:tint", BLACK)
                    else -> forceBlack(target.root)
                }
            }
        }
    }

    private fun forceBlack(root: XmlElement) {
        for (element in root.elements()) {
            if (element.tag == "vector" || element.tag == "bitmap") {
                element.setAttribute("android:tint", BLACK)
            }
            for (attributeName in COLOR_ATTRIBUTES) {
                if (element.hasAttribute(attributeName)) {
                    element.setAttribute(attributeName, BLACK)
                }
            }
            val drawable = element.attribute("android:drawable")
            if (drawable != null && drawable.startsWith("@")) {
                monochromize(drawable)?.let { element.setAttribute("android:drawable", it) }
            }
        }
    }

    private fun createBitmapWrapper(reference: ResourceReference, newName: String) {
        val target = resourceFile("res/drawable/$newName.xml", false)
        target.parentFile.mkdirs()
        target.writeText(
            "<?xml version=\"1.0\" encoding=\"utf-8\"?>\n" +
                "<bitmap xmlns:android=\"$ANDROID_NS\" " +
                "android:src=\"@${reference.type}/${reference.name}\" " +
                "android:tint=\"$BLACK\"/>\n"
        )
    }
}

private fun isLauncherComponent(element: XmlElement): Boolean =
    element.children("intent-filter").any { filter ->
        filter.children("category").any {
            it.attribute("android:name") == "android.intent.category.LAUNCHER"
        }
    }

private fun collectLauncherIconReferences(manifest: ResourceXml): List<String> {
    val references = mutableListOf<String>()

    fun addIconAttributes(element: XmlElement) {
        for (attributeName in listOf("android:icon", "android:roundIcon")) {
            element.attribute(attributeName)?.let(references::add)
        }
    }

    val application = manifest.elements("application").firstOrNull()
        ?: throw PatchException("AndroidManifest.xml has no <application> element")

    addIconAttributes(application)
    manifest.elements("activity").forEach { activity ->
        if (isLauncherComponent(activity)) addIconAttributes(activity)
    }
    manifest.elements("activity-alias").forEach { alias ->
        if (isLauncherComponent(alias)) addIconAttributes(alias)
    }

    return references
}

/**
 * Converts one adaptive-icon XML file in place.
 *
 * The background is replaced with opaque white and the foreground with a black-tinted copy of the
 * monochrome layer (or of the foreground layer when the app has no monochrome layer).
 */
private fun convertAdaptiveIcon(path: String, factory: MonochromeResourceFactory): Boolean {
    resourceXml(path).use { icon ->
        if (icon.root.tag != "adaptive-icon") return false

        val foreground = icon.root.children("foreground").firstOrNull()
        val monochrome = icon.root.children("monochrome").firstOrNull()
        val sourceReference = monochrome?.attribute("android:drawable")
            ?: foreground?.attribute("android:drawable")
            ?: return false

        val blackReference = factory.monochromize(sourceReference) ?: return false

        val background = icon.root.children("background").firstOrNull()
            ?: icon.root.insertChild(0, "background")
        background.removeChildren()
        background.setAttribute("android:drawable", WHITE_BACKGROUND)

        val newForeground = foreground ?: icon.root.appendChild("foreground")
        newForeground.removeChildren()
        newForeground.setAttribute("android:drawable", blackReference)

        return true
    }
}

val monochromeIconPatch = patch(
    name = "Monochrome icon",
    description = "Turns the launcher icon of the app into a black-and-white Material You style icon: " +
        "white background with the app's monochrome glyph (or foreground icon when no monochrome " +
        "layer exists) in black. Works with any app that uses an adaptive launcher icon.",
    default = false,
) {
    execute {
        val iconReferences = mutableListOf<String>()
        resourceXml("AndroidManifest.xml").use { manifest ->
            iconReferences += collectLauncherIconReferences(manifest)
        }

        val parsedReferences = expandAliasReferences(
            iconReferences
                .mapNotNull(ResourceReference::parse)
                .filter { it.type != "android" }
                .distinctBy { it.key }
        )

        val factory = MonochromeResourceFactory()
        val processedFiles = mutableSetOf<String>()
        val convertedFiles = mutableListOf<String>()

        for (reference in parsedReferences) {
            val iconPaths = listDecodableFiles("res/${reference.type}*/${reference.name}.xml")
            for (path in iconPaths) {
                if (!processedFiles.add(path)) continue
                if (convertAdaptiveIcon(path, factory)) {
                    convertedFiles += path
                    logger.info("Converted launcher icon: $path")
                }
            }
        }

        if (convertedFiles.isEmpty()) {
            val checked = parsedReferences.joinToString { "@${it.type}/${it.name}" }
            throw PatchException(
                "No adaptive launcher icon with a monochrome or foreground layer was found" +
                    if (checked.isNotEmpty()) " (checked: $checked)" else ""
            )
        }

        logger.info("Monochrome icon: converted ${convertedFiles.size} launcher icon file(s)")
    }
}
