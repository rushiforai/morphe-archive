package dev.zboard.patches

import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import org.w3c.dom.Document
import org.w3c.dom.Element
import org.w3c.dom.Node

private const val ANDROID_NS = "http://schemas.android.com/apk/res/android"
private const val DEFAULT_GMS_CORE_PACKAGE = "app.revanced.android.gms"
private const val ORIGINAL_GMS_PACKAGE = "com.google.android.gms"
private const val ORIGINAL_GSF_PACKAGE = "com.google.android.gsf"
private val PACKAGE_NAME_REGEX = Regex("^[A-Za-z][A-Za-z0-9_]*(\\.[A-Za-z][A-Za-z0-9_]*)+$")

/**
 * Adds optional MicroG RE / Morphe GmsCore support so Gboard's built-in Google account sign-in
 * and Gemini features (Writing Tools, Proofread, etc.) can bind to a non-root GmsCore service
 * on the side-by-side `com.zboard.gboard` package.
 *
 * Disabled by default to preserve the 100% offline, zero-AI baseline.
 */
@Suppress("unused")
val zBoardMicroGSupportPatch = patch(
    name = "Z-Board MicroG RE Support",
    description = "Redirects Gboard's Google Play Services (GMS) references to Morphe GmsCore / microG RE for non-root Google sign-in and Gemini features. Optional (off by default).",
    default = false,
) {
    compatibleWith(Constants.COMPATIBILITY_GBOARD)

    val gmsCorePackageOption = stringOption(
        key = "gms_core_package_name",
        default = DEFAULT_GMS_CORE_PACKAGE,
        title = "GmsCore / microG RE package name",
        description = "Target GmsCore package name (default: app.revanced.android.gms for ReVanced microG RE). Use app.morphe.android.gms for Morphe GmsCore.",
    )

    execute {
        val gmsPkg = gmsCorePackageOption.value?.trim().orEmpty()
        require(PACKAGE_NAME_REGEX.matches(gmsPkg) && gmsPkg.length <= 255) {
            "Invalid GmsCore package name: '$gmsPkg'"
        }

        document("AndroidManifest.xml").use { manifestDoc ->
            val manifest = manifestDoc.documentElement

            // 1. Add Android 11+ <queries> visibility for GmsCore / microG RE.
            ensureQueriesPackage(manifestDoc, manifest, gmsPkg)

            // 2. Rewrite GMS / GSF permissions and provider references to target GmsCore package.
            if (gmsPkg != ORIGINAL_GMS_PACKAGE) {
                rewriteGmsReferences(manifestDoc, ORIGINAL_GMS_PACKAGE, gmsPkg)
                rewriteGmsReferences(manifestDoc, ORIGINAL_GSF_PACKAGE, gmsPkg.replace(".android.gms", ".android.gsf"))
            }

            // 3. Add spoofed-package metadata so Morphe GmsCore / microG RE identifies this as Gboard.
            val app = manifest.directChildElements("application").firstOrNull()
                ?: error("Missing <application> in AndroidManifest.xml")

            upsertMetaData(manifestDoc, app, "app.morphe.android.gms.SPOOFED_PACKAGE_NAME", Constants.GBOARD_PACKAGE_NAME)
            upsertMetaData(manifestDoc, app, "org.microg.gms.SPOOFED_PACKAGE_NAME", Constants.GBOARD_PACKAGE_NAME)
            upsertMetaData(manifestDoc, app, "com.zboard.extension.GMS_CORE_PACKAGE", gmsPkg)
        }
    }
}

private fun ensureQueriesPackage(doc: Document, manifest: Element, pkgName: String) {
    val queries = manifest.directChildElements("queries").firstOrNull()
        ?: doc.createElement("queries").also { manifest.appendChild(it) }

    val existing = queries.directChildElements("package")
        .any { it.getAndroidAttr("name") == pkgName }
    if (!existing) {
        val pkgEl = doc.createElement("package")
        pkgEl.setAndroidAttr("name", pkgName)
        queries.appendChild(pkgEl)
    }
}

private fun rewriteGmsReferences(doc: Document, oldPkg: String, newPkg: String) {
    val allElements = doc.getElementsByTagName("*")
    for (i in 0 until allElements.length) {
        val el = allElements.item(i) as? Element ?: continue
        when (el.tagName) {
            "uses-permission", "permission" -> {
                el.replaceAndroidAttrPrefix("name", "$oldPkg.", "$newPkg.")
            }
            "provider" -> {
                val auth = el.getAndroidAttr("authorities")
                if (!auth.isNullOrBlank()) {
                    val rewritten = auth.split(";").joinToString(";") { part ->
                        when {
                            part == oldPkg -> newPkg
                            part.startsWith("$oldPkg.") -> newPkg + part.removePrefix(oldPkg)
                            else -> part
                        }
                    }
                    if (rewritten != auth) {
                        el.setAndroidAttr("authorities", rewritten)
                    }
                }
            }
            "meta-data" -> {
                val name = el.getAndroidAttr("name")
                if (name != null && name.startsWith("$oldPkg.")) {
                    val value = el.getAndroidAttr("value")
                    if (value != null && value.startsWith("$oldPkg.")) {
                        el.setAndroidAttr("value", newPkg + value.removePrefix(oldPkg))
                    }
                }
            }
        }
    }
}

private fun upsertMetaData(doc: Document, app: Element, name: String, value: String) {
    val existing = app.directChildElements("meta-data")
        .firstOrNull { it.getAndroidAttr("name") == name }
    if (existing != null) {
        existing.setAndroidAttr("value", value)
        return
    }
    val meta = doc.createElement("meta-data")
    meta.setAndroidAttr("name", name)
    meta.setAndroidAttr("value", value)
    app.appendChild(meta)
}

private fun Element.directChildElements(tagName: String): Sequence<Element> = sequence {
    val nodes = childNodes
    for (i in 0 until nodes.length) {
        val node = nodes.item(i)
        if (node.nodeType == Node.ELEMENT_NODE && node is Element && node.tagName == tagName) {
            yield(node)
        }
    }
}

private fun Element.getAndroidAttr(localName: String): String? {
    val ns = getAttributeNS(ANDROID_NS, localName)
    if (ns.isNotBlank()) return ns
    return getAttribute("android:$localName").takeIf { it.isNotBlank() }
}

private fun Element.setAndroidAttr(localName: String, value: String) {
    setAttributeNS(ANDROID_NS, "android:$localName", value)
}

private fun Element.replaceAndroidAttrPrefix(localName: String, oldPrefix: String, newPrefix: String) {
    val value = getAndroidAttr(localName) ?: return
    if (value.startsWith(oldPrefix)) {
        setAndroidAttr(localName, newPrefix + value.removePrefix(oldPrefix))
    }
}
