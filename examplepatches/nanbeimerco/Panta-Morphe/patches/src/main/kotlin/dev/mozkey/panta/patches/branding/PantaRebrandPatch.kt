package dev.mozkey.panta.patches.branding

import com.akshaykadam.pixelboard.patches.gboard.shared.ANDROID_NS
import com.akshaykadam.pixelboard.patches.gboard.shared.GBOARD_SETTINGS_XML_PATHS
import com.akshaykadam.pixelboard.patches.gboard.shared.elements
import com.akshaykadam.pixelboard.patches.gboard.shared.manifestAndroidAttribute
import com.akshaykadam.pixelboard.patches.gboard.shared.removeManifestAndroidAttribute
import com.akshaykadam.pixelboard.patches.shared.Constants.COMPATIBILITY_GBOARD
import com.akshaykadam.pixelboard.patches.shared.PatchBuildInfo
import com.akshaykadam.pixelboard.patches.shared.ResourcePatchContext
import com.akshaykadam.pixelboard.patches.shared.resourcePatch
import java.io.File
import org.w3c.dom.Attr
import org.w3c.dom.Document

private const val BRAND_NAME = "Panta"

private val DENSITY_SIZES = listOf(
    "mdpi" to 108,
    "hdpi" to 162,
    "xhdpi" to 216,
    "xxhdpi" to 324,
    "xxxhdpi" to 432,
)

internal val pantaRebrandResourcePatch = resourcePatch(
    description = "Apply Panta launcher icon and user-visible Panta branding.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    finalize {
        applyPantaIcons()
        rebrandManifestAndSettings()
        rebrandStringResources()
    }
}

context(context: ResourcePatchContext)
private fun applyPantaIcons() = with(context) {
    val resDir = runCatching { get("res") }.getOrNull() ?: return@with
    if (!resDir.isDirectory) return@with

    val cl = object {}.javaClass.classLoader

    // 1. Replace adaptive-icon XML files with resolution-independent vector adaptive icon.
    val rawAdaptiveBytes = cl.getResourceAsStream("panta/icons/drawable/panta_ic_adaptive.xml")
        ?.use { it.readBytes() }
    val adaptiveBytes = if (rawAdaptiveBytes != null && PatchBuildInfo.DEBUG) {
        String(rawAdaptiveBytes, Charsets.UTF_8)
            .replace("#FF1C3177", "#FFC2203A", ignoreCase = true)
            .toByteArray(Charsets.UTF_8)
    } else {
        rawAdaptiveBytes
    }
    val monochromeBytes = cl.getResourceAsStream("panta/icons/drawable/panta_ic_monochrome.xml")
        ?.use { it.readBytes() }

    val monochromeTargets = mutableSetOf<String>()
    val mipmapDirs = resDir.listFiles { f -> f.isDirectory && f.name.startsWith("mipmap") } ?: emptyArray()
    for (mipmapDir in mipmapDirs) {
        val xmlFiles = mipmapDir.listFiles { f -> f.isFile && f.extension == "xml" } ?: emptyArray()
        for (xmlFile in xmlFiles) {
            val content = xmlFile.readText()
            if (!content.contains("<adaptive-icon")) continue
            Regex("""<monochrome[^>]*android:drawable="@drawable/([^"]+)"""")
                .findAll(content)
                .forEach { m -> monochromeTargets.add("${m.groupValues[1]}.xml") }
            if (adaptiveBytes != null && adaptiveBytes.isNotEmpty()) {
                xmlFile.writeBytes(adaptiveBytes)
            }
        }
    }

    // 2. Replace legacy density mipmap background/foreground webps only where they already exist
    //    (keeps split .apkm bundles with a subset of densities clean and safe).
    for ((density, px) in DENSITY_SIZES) {
        val bgTarget = File(resDir, "mipmap-$density/mipmap_0x7f110001.webp")
        if (bgTarget.isFile) {
            copyIconResource(cl, "panta/icons/mipmaps/bg_$px.webp", bgTarget)
        }
        val fgTarget = File(resDir, "mipmap-$density/mipmap_0x7f110002.webp")
        if (fgTarget.isFile) {
            copyIconResource(cl, "panta/icons/mipmaps/fg_$px.webp", fgTarget)
        }
    }

    // 3. Replace monochrome vector drawables discovered from <adaptive-icon> for Material You themed icons.
    if (monochromeBytes != null && monochromeBytes.isNotEmpty()) {
        for (targetName in monochromeTargets) {
            val monoTarget = File(resDir, "drawable/$targetName")
            if (monoTarget.isFile) {
                monoTarget.writeBytes(monochromeBytes)
            }
        }
    }
}

private fun copyIconResource(cl: ClassLoader, resourcePath: String, target: File) {
    val stream = cl.getResourceAsStream(resourcePath) ?: return
    target.parentFile?.mkdirs()
    stream.use { input ->
        target.outputStream().use { output -> input.copyTo(output) }
    }
}

context(context: ResourcePatchContext)
private fun rebrandManifestAndSettings() = with(context) {
    document("AndroidManifest.xml").use { manifestDoc ->
        rebrandDocumentAttributes(manifestDoc, setOf("label"))
        showLauncherIconFromInstall(manifestDoc)
    }
    GBOARD_SETTINGS_XML_PATHS.forEach { path ->
        runCatching {
            document(path).use { doc ->
                rebrandDocumentAttributes(doc, setOf("title"))
            }
        }
    }
}

/**
 * Gboard ships its launcher entry disabled and turns it on only once the keyboard has run,
 * so a fresh install showed no app icon until the keyboard was enabled in the system
 * settings. Enabled from the start; "Show in app list" still hides it.
 */
internal fun showLauncherIconFromInstall(doc: Document): Boolean {
    var changed = false
    doc.getElementsByTagName("activity").elements().forEach { activity ->
        val name = activity.manifestAndroidAttribute("name") ?: return@forEach
        if (!name.endsWith(".launcher.LauncherActivity")) return@forEach
        // Decoded, the value is a resource (@bool/show_launcher_icon), not "false": whatever
        // it is, the entry is enabled.
        val enabled = activity.manifestAndroidAttribute("enabled") ?: return@forEach
        if (enabled != "true") {
            activity.removeManifestAndroidAttribute("enabled")
            changed = true
        }
    }
    return changed
}

internal fun rebrandDocumentAttributes(doc: Document, attributeNames: Set<String>) {
    doc.getElementsByTagName("*").elements().forEach { element ->
        val attrs = element.attributes ?: return@forEach
        for (i in 0 until attrs.length) {
            val attr = attrs.item(i) as? Attr ?: continue
            val local = attr.localName ?: attr.nodeName.substringAfter(':')
            if (local !in attributeNames) continue
            val isAndroid = attr.namespaceURI == ANDROID_NS || attr.nodeName.startsWith("android:")
            if (!isAndroid) continue
            val updated = rebrandLabelText(attr.value)
            if (updated != null) {
                attr.value = updated
            }
        }
    }
}

context(context: ResourcePatchContext)
private fun rebrandStringResources() = with(context) {
    val resDir = runCatching { get("res") }.getOrNull() ?: return@with
    if (!resDir.isDirectory) return@with
    resDir.walkTopDown()
        .filter { it.isFile && it.name == "strings.xml" }
        .forEach { file ->
            val original = file.readText()
            val updated = rebrandLabelText(original)
            if (updated != null && updated != original) {
                file.writeText(updated)
            }
        }
}

internal const val GLIDE_NOTE_JA = "文字から文字へ指を滑らせる（日本語キーボードでは適用されません）"
internal const val GLIDE_SUMMARY_JA = "文字から文字へ指を滑らせる"

internal fun rebrandLabelText(text: String?): String? {
    if (text == null) return null
    val replaced = text
        .replace("PixelBoard Mozkey", BRAND_NAME)
        .replace("PixelBoard-Mozkey", BRAND_NAME)
        .replace("PixelBoard", BRAND_NAME)
        // Mozkey glides on the Japanese QWERTY keys (Glide.java): drop Gboard's note.
        .replace(GLIDE_NOTE_JA, GLIDE_SUMMARY_JA)
    return if (replaced == text) null else replaced
}
