package com.topgboard.voicefirst.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.ResourcePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.smali.ExternalLabel
import org.w3c.dom.Element
import org.w3c.dom.Node

private const val ANDROID_NS = "http://schemas.android.com/apk/res/android"
private const val ORIG_PKG = Constants.GBOARD_PACKAGE_NAME
private const val NEW_PKG = Constants.RENAMED_PACKAGE_NAME

private data class ManifestRename(
    val elementName: String,
    val namespaceUri: String?,
    val attributeName: String,
    val originalValue: String,
    val renamedValue: String,
)

private fun attrRename(element: String, attr: String, orig: String, renamed: String) =
    ManifestRename(element, ANDROID_NS, attr, orig, renamed)

private val MANIFEST_RENAMES = listOf(
    ManifestRename("manifest", null, "package", ORIG_PKG, NEW_PKG),
    attrRename("permission", "name", "$ORIG_PKG.pixelbundle.RECEIVER", "$NEW_PKG.pixelbundle.RECEIVER"),
    attrRename("permission", "name", "$ORIG_PKG.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION", "$NEW_PKG.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION"),
    attrRename("meta-data", "name", "com.google.android.gms.phenotype.registration.binarypb:$ORIG_PKG", "com.google.android.gms.phenotype.registration.binarypb:$NEW_PKG"),
    attrRename("meta-data", "name", "com.google.android.gms.phenotype.registration.xml:$ORIG_PKG", "com.google.android.gms.phenotype.registration.xml:$NEW_PKG"),
    attrRename("provider", "authorities", ORIG_PKG, NEW_PKG),
    attrRename("data", "host", "deeplink.$ORIG_PKG", "deeplink.$NEW_PKG"),
    attrRename("provider", "authorities", "$ORIG_PKG.clipboard_content", "$NEW_PKG.clipboard_content"),
    attrRename("provider", "authorities", "$ORIG_PKG.inputactionprovider", "$NEW_PKG.inputactionprovider"),
    attrRename("provider", "authorities", "$ORIG_PKG.swissarmyknifefileprovider", "$NEW_PKG.swissarmyknifefileprovider"),
    attrRename("provider", "authorities", "$ORIG_PKG.fileprovider", "$NEW_PKG.fileprovider"),
    attrRename("receiver", "permission", "$ORIG_PKG.pixelbundle.RECEIVER", "$NEW_PKG.pixelbundle.RECEIVER"),
    attrRename("provider", "authorities", "$ORIG_PKG.tracing", "$NEW_PKG.tracing"),
    attrRename("provider", "authorities", "$ORIG_PKG.wdb", "$NEW_PKG.wdb"),
    attrRename("provider", "authorities", "$ORIG_PKG.mlkitinitprovider", "$NEW_PKG.mlkitinitprovider"),
    attrRename("provider", "authorities", "$ORIG_PKG.androidx-startup", "$NEW_PKG.androidx-startup"),
    attrRename("provider", "authorities", "$ORIG_PKG.train.androidx-startup", "$NEW_PKG.train.androidx-startup"),
)

private val SETTINGS_XML_PATHS = listOf(
    "res/xml/settings.xml",
    "res/xml/settings_legacy.xml",
    "res/xml/setting_clipboard.xml",
)

/**
 * Allows the renamed app's own startup signature check (`SignatureUtils.a(Context, String)`)
 * to accept our own renamed package while keeping all external package verification intact.
 */
internal val selfSignatureTrustPatch = bytecodePatch(
    description = "Trust the renamed Gboard Voice package for its own startup certificate check.",
) {
    compatibleWith(Constants.COMPATIBILITY_GBOARD)

    execute {
        val sigUtilsClass = findClassByString("com/google/android/libraries/inputmethod/utils/SignatureUtils")
        val checkMethod = sigUtilsClass.findMethod("SignatureUtils.isTrusted(Context, String)Z") { m ->
            m.returnType == "Z" &&
                m.parameterTypes.map { it.toString() } == listOf("Landroid/content/Context;", "Ljava/lang/String;")
        }
        val firstInst = checkMethod.implementation!!.instructions.first()
        checkMethod.addInstructionsWithLabels(
            0,
            """
            if-eqz p0, :vf_stock_sig
            if-eqz p1, :vf_stock_sig
            invoke-virtual {p0}, Landroid/content/Context;->getPackageName()Ljava/lang/String;
            move-result-object v0
            invoke-virtual {p1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
            move-result v0
            if-eqz v0, :vf_stock_sig
            const/4 v0, 0x1
            return v0
            """.trimIndent(),
            ExternalLabel("vf_stock_sig", firstInst),
        )
    }
}

val packageRenamePatch = resourcePatch(
    name = "Package Rename",
    description = "Rename Gboard to ${Constants.RENAMED_PACKAGE_NAME} (${Constants.RENAMED_APP_LABEL}) for side-by-side non-root install.",
) {
    compatibleWith(Constants.COMPATIBILITY_GBOARD)
    dependsOn(selfSignatureTrustPatch)

    execute {
        applyManifestRename()
        rewriteSettingsIntents()
        updateAppDisplayLabel()
        sanitizeMissingSplitResources()
    }
}

context(context: ResourcePatchContext)
private fun applyManifestRename() = with(context) {
    document("AndroidManifest.xml").use { doc ->
        val manifest = doc.documentElement
        if (manifest.getAttribute("package") != ORIG_PKG) return@use

        val allElements = doc.getElementsByTagName("*")
        for (i in 0 until allElements.length) {
            val el = allElements.item(i) as? Element ?: continue
            val localName = el.localName ?: el.tagName.substringAfter(':')
            for (m in MANIFEST_RENAMES) {
                if (localName == m.elementName) {
                    val attr = if (m.namespaceUri == null) {
                        el.getAttributeNode(m.attributeName)
                    } else {
                        el.getAttributeNodeNS(m.namespaceUri, m.attributeName)
                            ?: el.getAttributeNode("android:${m.attributeName}")
                    }
                    if (attr != null && attr.value == m.originalValue) {
                        attr.value = m.renamedValue
                    }
                }
            }
            if (localName == "service") {
                val svcName = el.getAttributeNS(ANDROID_NS, "name").takeIf { it.isNotBlank() }
                    ?: el.getAttribute("android:name")
                if (svcName == "com.android.inputmethod.latin.LatinIME") {
                    el.setAttributeNS(ANDROID_NS, "android:label", "@string/ime_name")
                }
            }
        }

        // Remove split-APK metadata so the merged standalone APK installs cleanly
        listOf("requiredSplitTypes", "splitTypes").forEach { attrName ->
            if (manifest.hasAttributeNS(ANDROID_NS, attrName)) {
                manifest.removeAttributeNS(ANDROID_NS, attrName)
            }
            if (manifest.hasAttribute("android:$attrName")) {
                manifest.removeAttribute("android:$attrName")
            }
        }

        val toRemove = mutableListOf<Node>()
        for (i in 0 until manifest.childNodes.length) {
            val node = manifest.childNodes.item(i)
            if (node is Element && node.tagName == "meta-data") {
                val name = node.getAttributeNS(ANDROID_NS, "name").takeIf { it.isNotBlank() }
                    ?: node.getAttribute("android:name")
                if (name == "com.android.vending.splits.required") {
                    toRemove.add(node)
                }
            }
        }
        toRemove.forEach { manifest.removeChild(it) }
    }
}

context(context: ResourcePatchContext)
private fun rewriteSettingsIntents() = with(context) {
    for (path in SETTINGS_XML_PATHS) {
        try {
            val file = get(path, false)
            if (!file.exists()) continue
            val original = file.readText()
            val updated = original.replace("""targetPackage="$ORIG_PKG"""", """targetPackage="$NEW_PKG"""")
            if (updated != original) {
                file.writeText(updated)
            }
        } catch (_: Throwable) {
        }
    }
}

context(context: ResourcePatchContext)
private fun updateAppDisplayLabel() = with(context) {
    val label = Constants.RENAMED_APP_LABEL
    val stringTagRegex = Regex("""(<string\b[^>]*>)([^<]*)(</string>)""")
    val gboardWordRegex = Regex("""\bGboard\b(?!\s+Voice\b)""")

    val resDir = try {
        get("res")
    } catch (_: Throwable) {
        return@with
    }
    if (!resDir.exists() || !resDir.isDirectory) return@with

    val stringFiles = resDir.listFiles()
        ?.filter { it.isDirectory && (it.name == "values" || it.name.startsWith("values-en")) }
        ?.map { it.resolve("strings.xml") }
        ?.filter { it.isFile }
        .orEmpty()

    for (stringsFile in stringFiles) {
        try {
            val original = stringsFile.readText()
            val updated = stringTagRegex.replace(original) { match ->
                val open = match.groupValues[1]
                val body = match.groupValues[2]
                val close = match.groupValues[3]
                if (!body.contains("Gboard")) {
                    match.value
                } else {
                    open + gboardWordRegex.replace(body, label) + close
                }
            }
            if (updated != original) {
                stringsFile.writeText(updated)
            }
        } catch (_: Throwable) {
        }
    }
}

context(context: ResourcePatchContext)
private fun sanitizeMissingSplitResources() = with(context) {
    val resDir = try {
        get("res")
    } catch (_: Throwable) {
        return@with
    }
    if (!resDir.exists() || !resDir.isDirectory) return@with

    val xmlFiles = resDir.walkTopDown()
        .filter { it.isFile && it.extension == "xml" && it.name != "public.xml" }
        .toList()

    val hexPattern = Regex("""@0x7f08[0-9a-fA-F]{4}""")
    val missingHexRefs = mutableSetOf<String>()
    for (file in xmlFiles) {
        hexPattern.findAll(file.readText()).forEach { missingHexRefs.add(it.value) }
    }
    if (missingHexRefs.isEmpty()) return@with

    val publicFile = get("res/values/public.xml")
    val drawablesFile = get("res/values/drawables.xml")
    if (!drawablesFile.exists()) {
        drawablesFile.parentFile?.mkdirs()
        drawablesFile.writeText("<?xml version=\"1.0\" encoding=\"utf-8\"?>\n<resources>\n</resources>\n")
    }

    var publicText = publicFile.readText()
    var drawablesText = drawablesFile.readText()
    val newPublic = mutableListOf<String>()
    val newDrawables = mutableListOf<String>()
    val fallbackDrawable = if (publicText.contains("name=\"drawable_0x7f080000\"")) {
        "@drawable/drawable_0x7f080000"
    } else {
        "@null"
    }

    for (ref in missingHexRefs.sorted()) {
        val hexId = ref.substring(1).lowercase()
        val drawableName = "drawable_$hexId"
        if (!publicText.contains("id=\"$hexId\"")) {
            newPublic.add("  <public id=\"$hexId\" type=\"drawable\" name=\"$drawableName\" />")
        }
        if (!drawablesText.contains("name=\"$drawableName\"")) {
            newDrawables.add("  <drawable name=\"$drawableName\">$fallbackDrawable</drawable>")
        }
    }

    if (newPublic.isNotEmpty()) {
        val idx = publicText.lastIndexOf("</resources>")
        if (idx != -1) {
            publicText = publicText.substring(0, idx) + newPublic.joinToString("\n") + "\n</resources>" + publicText.substring(idx + 12)
            publicFile.writeText(publicText)
        }
    }
    if (newDrawables.isNotEmpty()) {
        val idx = drawablesText.lastIndexOf("</resources>")
        if (idx != -1) {
            drawablesText = drawablesText.substring(0, idx) + newDrawables.joinToString("\n") + "\n</resources>" + drawablesText.substring(idx + 12)
            drawablesFile.writeText(drawablesText)
        }
    }

    for (file in xmlFiles) {
        var content = file.readText()
        var modified = false
        for (ref in missingHexRefs) {
            if (content.contains(ref)) {
                val hexId = ref.substring(1).lowercase()
                content = content.replace(ref, "@drawable/drawable_$hexId")
                modified = true
            }
        }
        if (modified) file.writeText(content)
    }
}
