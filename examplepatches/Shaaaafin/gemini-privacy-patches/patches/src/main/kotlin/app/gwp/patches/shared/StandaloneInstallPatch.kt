package app.gwp.patches.shared

import app.gwp.patches.shared.Constants.GEMINI_PACKAGE
import app.gwp.patches.shared.Constants.GOOGLE_PACKAGE
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceIds
import app.morphe.patcher.patch.listDecodableFiles
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.resource.ResourceType
import org.w3c.dom.Element
import java.nio.ByteBuffer
import java.nio.ByteOrder

private const val ANDROID_NS = "http://schemas.android.com/apk/res/android"

/** Walks direct children of an Android binary resource-table chunk. */
private fun ByteBuffer.childChunks(parent: Int): Sequence<Int> = sequence {
    val headerSize = getShort(parent + 2).toInt() and 0xffff
    val parentSize = getInt(parent + 4)
    if (headerSize < 8 || parentSize < headerSize || parentSize > limit() - parent) return@sequence
    val end = parent + parentSize
    var offset = parent + headerSize
    while (offset <= end - 8) {
        val size = getInt(offset + 4)
        val childHeader = getShort(offset + 2).toInt() and 0xffff
        if (childHeader < 8 || size < childHeader || size > end - offset) return@sequence
        yield(offset)
        offset += size
    }
}

/** Android also requires the entry index to be inside its resource type specification. */
private fun hasValidResourceIndex(id: Long): Boolean {
    val table = ByteBuffer.wrap(resourceFile("resources.arsc").readBytes()).order(ByteOrder.LITTLE_ENDIAN)
    if (table.limit() < 12 || table.getShort(0).toInt() != 0x0002) return false
    val pkg = table.childChunks(0).firstOrNull { offset ->
        table.getShort(offset).toInt() == 0x0200 && (table.getShort(offset + 2).toInt() and 0xffff) >= 12 &&
            table.getInt(offset + 8) == (id shr 24).toInt()
    } ?: return false
    val typeIdOffset = if ((table.getShort(pkg + 2).toInt() and 0xffff) >= 288) table.getInt(pkg + 284) else 0
    val type = ((id shr 16).toInt() and 0xff) - typeIdOffset
    val entry = id.toInt() and 0xffff
    val spec = table.childChunks(pkg).firstOrNull { offset ->
        table.getShort(offset).toInt() == 0x0202 && (table.getShort(offset + 2).toInt() and 0xffff) >= 16 &&
            (table.get(offset + 8).toInt() and 0xff) == type
    } ?: return false
    return entry < table.getInt(spec + 12)
}

/**
 * Internal: accepts monolithic or merged APKs. Required split declarations on an unmerged base APK are
 * an error because removing them can produce an installable app with missing resources.
 */
internal val standaloneInstallPatch = patch {
    execute {
        document("AndroidManifest.xml").use { document ->
            val manifest = document.documentElement
            val metaData = document.getElementsByTagName("meta-data")
            val splitMetadata = (0 until metaData.length).map { metaData.item(it) as Element }.filter {
                val name = it.getAttributeNS(ANDROID_NS, "name").ifEmpty { it.getAttribute("android:name") }
                name == "com.android.vending.splits.required" || name == "com.android.vending.splits"
            }
            val requiredTypes = manifest.getAttributeNS(ANDROID_NS, "requiredSplitTypes")
                .ifEmpty { manifest.getAttribute("android:requiredSplitTypes") }
                .ifEmpty { manifest.getAttribute("requiredSplitTypes") }
            val requiredMetadata = splitMetadata.any { entry ->
                val name = entry.getAttributeNS(ANDROID_NS, "name").ifEmpty { entry.getAttribute("android:name") }
                val value = entry.getAttributeNS(ANDROID_NS, "value").ifEmpty { entry.getAttribute("android:value") }
                name == "com.android.vending.splits.required" && value != "false"
            }
            if (requiredTypes.isNotEmpty() || requiredMetadata) {
                throw PatchException("This APK requires split resources. Use the full APKM/XAPK bundle or a complete APK.")
            }
            listOf("requiredSplitTypes", "splitTypes").forEach { name ->
                manifest.removeAttributeNS(ANDROID_NS, name)
                manifest.removeAttribute("android:$name")
                manifest.removeAttribute(name)
            }
            splitMetadata.forEach { it.parentNode.removeChild(it) }
        }
        // An incomplete bundle can be merged even when the density resource is missing. The Google
        // account splash and Gemini launcher load these resources directly, so require their presence.
        val icon = when (packageMetadata.packageName) {
            GOOGLE_PACKAGE -> ResourceType.DRAWABLE to "product_logo_gemini_2026_color_90"
            GEMINI_PACKAGE -> ResourceType.MIPMAP to "ic_bard"
            else -> return@execute
        }
        val resourceId = resourceIds.getOrNull(icon.first, icon.second)
        if (resourceId == null || !hasValidResourceIndex(resourceId) ||
            listDecodableFiles("res/${icon.first.value}*/${icon.second}.*").isEmpty()) {
            throw PatchException("Required resource ${icon.second} is missing. Supply the complete APK bundle with density resources.")
        }
    }
}
