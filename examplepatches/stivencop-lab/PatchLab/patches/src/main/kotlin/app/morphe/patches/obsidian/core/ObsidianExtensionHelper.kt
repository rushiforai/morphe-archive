package app.morphe.patches.obsidian.core

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.resourceFile
import com.google.gson.GsonBuilder
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import org.w3c.dom.Element
import java.io.ByteArrayInputStream
import java.io.InputStream
import java.util.Base64

private const val RESOURCE_PREFIX = "/app/morphe/patches/obsidian"
private const val ANDROID_NS = "http://schemas.android.com/apk/res/android"
internal const val FEATURES_ASSET_PATH = "assets/patchlab/features.json"

private object ObsidianResourceAnchor

internal fun obsidianExtensionDex(): InputStream {
    val raw = ObsidianResourceAnchor::class.java.getResourceAsStream("$RESOURCE_PREFIX/patchlab-obsidian-ext.dex")
    if (raw != null) {
        val bytes = raw.use { it.readBytes() }
        check(bytes.isNotEmpty()) { "Bundled Obsidian extension DEX is empty" }
        return ByteArrayInputStream(bytes)
    }
    val b64 = ObsidianResourceAnchor::class.java.getResourceAsStream("$RESOURCE_PREFIX/patchlab-obsidian-ext.dex.b64")
        ?: throw PatchException("Missing bundled Obsidian extension DEX resource")
    val decoded = Base64.getMimeDecoder().decode(b64.use { it.readBytes() })
    check(decoded.isNotEmpty()) { "Decoded Obsidian extension DEX is empty" }
    return ByteArrayInputStream(decoded)
}

internal fun copyObsidianWebAsset(fileName: String) {
    val src = ObsidianResourceAnchor::class.java.getResourceAsStream("$RESOURCE_PREFIX/web/$fileName")
        ?: throw PatchException("Missing bundled Obsidian web asset: $fileName")
    val target = resourceFile("assets/public/patchlab/$fileName", copy = true)
    target.parentFile?.mkdirs()
    src.use { input ->
        target.outputStream().use { output -> input.copyTo(output) }
    }
}

internal fun enableObsidianFeature(featureKey: String) {
    val featuresFile = resourceFile(FEATURES_ASSET_PATH, copy = true)
    featuresFile.parentFile?.mkdirs()
    val obj = if (featuresFile.isFile && featuresFile.length() > 0) {
        try {
            JsonParser.parseString(featuresFile.readText(Charsets.UTF_8)).asJsonObject
        } catch (_: Throwable) {
            JsonObject()
        }
    } else {
        JsonObject()
    }
    obj.addProperty(featureKey, true)
    val gson = GsonBuilder().setPrettyPrinting().create()
    featuresFile.writeText(gson.toJson(obj), Charsets.UTF_8)
}

internal fun rejectIncompleteSplitBaseApk() {
    document("AndroidManifest.xml").use { xml ->
        val root = xml.documentElement
        val requiredSplitTypes = root.getAttributeNS(ANDROID_NS, "requiredSplitTypes")
            .ifEmpty { root.getAttribute("android:requiredSplitTypes") }
        val isSplitRequired = root.getAttributeNS(ANDROID_NS, "isSplitRequired")
            .ifEmpty { root.getAttribute("android:isSplitRequired") }
        var splitsRequiredMeta = false
        val metas = root.getElementsByTagName("meta-data")
        for (i in 0 until metas.length) {
            val el = metas.item(i) as? Element ?: continue
            val name = el.getAttributeNS(ANDROID_NS, "name").ifEmpty { el.getAttribute("android:name") }
            val value = el.getAttributeNS(ANDROID_NS, "value").ifEmpty { el.getAttribute("android:value") }
            if (name == "com.android.vending.splits.required" && value.equals("true", ignoreCase = true)) {
                splitsRequiredMeta = true
                break
            }
        }
        val reasons = buildList {
            if (requiredSplitTypes.isNotBlank()) add("android:requiredSplitTypes=\"$requiredSplitTypes\"")
            if (isSplitRequired.equals("true", ignoreCase = true)) add("android:isSplitRequired=\"true\"")
            if (splitsRequiredMeta) add("com.android.vending.splits.required=\"true\"")
        }
        if (reasons.isNotEmpty()) {
            throw PatchException(
                "Incomplete split base APK detected (${reasons.joinToString(", ")}). " +
                    "Patching a standalone split APK omits required native libs (libfs.so/libink.so) and " +
                    "resources, causing INSTALL_FAILED_MISSING_SPLIT on install. " +
                    "Please patch the full Obsidian .xapk bundle or the universal .apk from Obsidian's official GitHub Releases.",
            )
        }
    }
}

internal fun ensureManifestPermission(permissionName: String) {
    document("AndroidManifest.xml").use { xml ->
        val root = xml.documentElement
        val existing = root.getElementsByTagName("uses-permission")
        for (i in 0 until existing.length) {
            val el = existing.item(i) as? Element ?: continue
            if (el.getAttributeNS(ANDROID_NS, "name") == permissionName || el.getAttribute("android:name") == permissionName) {
                return@use
            }
        }
        val perm = xml.createElement("uses-permission")
        perm.setAttributeNS(ANDROID_NS, "android:name", permissionName)
        root.appendChild(perm)
    }
}

internal fun ensureMainActivityIntentFilter(
    actions: List<String>,
    categories: List<String>,
    mimeTypes: List<String> = emptyList(),
) {
    document("AndroidManifest.xml").use { xml ->
        val activities = xml.documentElement.getElementsByTagName("activity")
        var mainAct: Element? = null
        for (i in 0 until activities.length) {
            val el = activities.item(i) as? Element ?: continue
            val name = el.getAttributeNS(ANDROID_NS, "name").ifEmpty { el.getAttribute("android:name") }
            if (name == "md.obsidian.MainActivity" || name.endsWith(".MainActivity")) {
                mainAct = el
                break
            }
        }
        val act = mainAct ?: return@use
        // Avoid duplicating if the primary action is already present
        val existingActions = act.getElementsByTagName("action")
        for (i in 0 until existingActions.length) {
            val a = existingActions.item(i) as? Element ?: continue
            val n = a.getAttributeNS(ANDROID_NS, "name").ifEmpty { a.getAttribute("android:name") }
            if (n == actions.firstOrNull()) return@use
        }
        val filter = xml.createElement("intent-filter")
        for (action in actions) {
            val a = xml.createElement("action")
            a.setAttributeNS(ANDROID_NS, "android:name", action)
            filter.appendChild(a)
        }
        for (cat in categories) {
            val c = xml.createElement("category")
            c.setAttributeNS(ANDROID_NS, "android:name", cat)
            filter.appendChild(c)
        }
        for (mime in mimeTypes) {
            val d = xml.createElement("data")
            d.setAttributeNS(ANDROID_NS, "android:mimeType", mime)
            filter.appendChild(d)
        }
        act.appendChild(filter)
    }
}

internal fun injectPatchLabIntoIndexHtml() {
    val indexFile = resourceFile("assets/public/index.html", copy = true)
    if (!indexFile.isFile) throw PatchException("assets/public/index.html not found in APK")
    var html = indexFile.readText(Charsets.UTF_8)
    if (!html.contains("patchlab-runtime.js")) {
        if (html.contains("</head>")) {
            html = html.replace(
                "</head>",
                "\t<link href=\"patchlab/patchlab.css\" type=\"text/css\" rel=\"stylesheet\"/>\n</head>",
            )
        }
        val appScriptRegex = Regex("""<script\b[^>]*\bsrc=["']app\.js["'][^>]*>\s*</script>""", RegexOption.IGNORE_CASE)
        val match = appScriptRegex.find(html)
        html = if (match != null) {
            val origTag = match.value
            html.replaceFirst(
                origTag,
                "<script type=\"text/javascript\" src=\"patchlab/patchlab-preboot.js\"></script>\n" +
                    "$origTag\n" +
                    "<script type=\"text/javascript\" defer src=\"patchlab/patchlab-runtime.js\"></script>",
            )
        } else {
            html.replace(
                "</body>",
                "<script type=\"text/javascript\" src=\"patchlab/patchlab-preboot.js\"></script>\n" +
                    "<script type=\"text/javascript\" defer src=\"patchlab/patchlab-runtime.js\"></script>\n</body>",
            )
        }
        indexFile.writeText(html, Charsets.UTF_8)
    }
}
