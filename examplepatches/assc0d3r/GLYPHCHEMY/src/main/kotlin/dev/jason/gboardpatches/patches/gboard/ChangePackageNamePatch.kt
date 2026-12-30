package dev.jason.gboardpatches.patches.gboard

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import org.w3c.dom.Attr
import org.w3c.dom.Document
import org.w3c.dom.Element
import dev.jason.gboardpatches.patches.gboard.shared.gboardCompatibility18_8Release

internal const val GBOARD_MORPHE_PACKAGE = "app.morphe.android.inputmethod.latin"

private fun Document.elements(tag: String): List<Element> =
    getElementsByTagName(tag).let { list -> (0 until list.length).map { list.item(it) as Element } }

/** Permissions Gboard declares under its own package name. */
private val OWN_PERMISSION_SUFFIXES = listOf(
    ".DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION",
    ".pixelbundle.RECEIVER",
)

/** `<old package>` or `<old package>.<suffix>` becomes the same value under [new]. */
private fun String.renamePackagePrefix(old: String, new: String): String = when {
    this == old -> new
    startsWith("$old.") -> new + removePrefix(old)
    else -> this
}

/** Rename whichever of the known package prefixes this value carries. */
private fun String.renameAnyPackagePrefix(olds: List<String>, new: String): String {
    for (old in olds) {
        val renamed = renamePackagePrefix(old, new)
        if (renamed != this) return renamed
    }
    return this
}

/** Provider authorities hold `;`-separated names, each of them Gboard's own. */
private fun String.renameAuthorities(olds: List<String>, new: String): String =
    split(';').joinToString(";") { it.renameAnyPackagePrefix(olds, new) }

/** Phenotype registration keys, which Gboard looks up under its own package. */
private val PHENOTYPE_PREFIXES = listOf(
    "com.google.android.gms.phenotype.registration.binarypb:",
    "com.google.android.gms.phenotype.registration.xml:",
)

/** microG/GmsCore spoof metadata intentionally names the stock package it stands in for. */
private val SPOOFED_PACKAGE_META_DATA_NAMES = setOf(
    "app.morphe.android.gms.SPOOFED_PACKAGE_NAME",
    "org.microg.gms.SPOOFED_PACKAGE_NAME",
)

private fun Element.isSpoofedPackageMetaData(): Boolean {
    if (tagName != "meta-data") return false
    val name = getAttribute("android:name").ifBlank {
        getAttributeNS("http://schemas.android.com/apk/res/android", "name")
    }
    return name in SPOOFED_PACKAGE_META_DATA_NAMES
}

/** Only the permissions Gboard declares itself are renamed; framework ones are left alone. */
private fun String.renameOwnPermission(olds: List<String>, new: String): String =
    if (OWN_PERMISSION_SUFFIXES.any { suffix -> olds.any { this == it + suffix } })
        renameAnyPackagePrefix(olds, new) else this

/**
 * Installs Gboard under its own package name, beside the stock Gboard that most phones have
 * built in and signed by Google (a patched copy under the stock name cannot install there).
 *
 * Runs last, so screens other patches add are moved too. Deliberately left alone: class names,
 * intent actions and the log identifiers in Gboard's code that start with the stock package name.
 */
@Suppress("unused")
val gboardChangePackageNamePatch = resourcePatch(
    name = "Change package name",
    description = "Installs Gboard under its own package name, alongside the stock Gboard that most phones have built in. " +
        "On by default for side-by-side installs. Gboard features tied to the stock package name may work only when " +
        "the package is left alone. Enabling it may require uninstalling the built-in Gboard first, because a patched " +
        "copy is not signed with Google's key.",
    default = true,
) {
    compatibleWith(gboardCompatibility18_8Release())
    dependsOn(originalInput)

    val packageName by stringOption(
        key = "packageName",
        default = GBOARD_MORPHE_PACKAGE,
        title = "Package name",
        description = "The package name to install under. Must be a valid Android package name that differs from $GBOARD_PACKAGE.",
        required = true,
    ) {
        it != null && it != GBOARD_PACKAGE && !it.contains(GBOARD_PACKAGE) && it.length <= 150 &&
            it.matches(Regex("^[a-zA-Z][a-zA-Z0-9_]*(\\.[a-zA-Z][a-zA-Z0-9_]*)+$"))
    }

    finalize {
        val old = GBOARD_PACKAGE
        val new = packageName!!
        var olds: List<String> = emptyList()
        document("AndroidManifest.xml").use { manifest ->
            val current = manifest.documentElement.getAttribute("package")
            if (current != old && !current.startsWith("$old.")) {
                throw PatchException("Gboard package was already changed")
            }
            // Install a Copy may run before this patch and append a suffix. Rename values that
            // carry either the original or the suffixed package to the requested package.
            olds = listOf(current, old).distinct().sortedByDescending { it.length }
            val all = manifest.elements("*")
            val ownedAttrs = HashSet<Attr>()
            fun Element.rename(attribute: String, transform: (String) -> String) {
                val attr = getAttributeNode(attribute) ?: return
                val renamed = transform(attr.value)
                if (renamed != attr.value) {
                    attr.value = renamed
                    ownedAttrs.add(attr)
                }
            }
            // Prefix-based, like the reference implementation: other patches add providers,
            // receivers and hosts, so the set of values carrying the package name is not fixed.
            for (element in all) {
                element.rename("android:authorities") { it.renameAuthorities(olds, new) }
                when (element.tagName) {
                    "permission", "uses-permission" -> element.rename("android:name") { it.renameOwnPermission(olds, new) }
                    // <queries><package android:name="…"/>: packages the app may see. Patches that
                    // add Gboard's own package here are moved with it.
                    "package" -> element.rename("android:name") { value ->
                        if (olds.any { value == it || value.startsWith("$it.") })
                            value.renameAnyPackagePrefix(olds, new) else value
                    }
                    "data" -> element.rename("android:host") {
                        if (it.startsWith("deeplink."))
                            "deeplink." + it.removePrefix("deeplink.").renameAnyPackagePrefix(olds, new) else it
                    }
                    "meta-data" -> element.rename("android:name") { value ->
                        PHENOTYPE_PREFIXES.firstNotNullOfOrNull { prefix ->
                            value.takeIf { it.startsWith(prefix) }
                                ?.let { prefix + it.removePrefix(prefix).renameAnyPackagePrefix(olds, new) }
                        } ?: value
                    }
                }
                element.rename("android:permission") { it.renameOwnPermission(olds, new) }
            }
            manifest.documentElement.setAttribute("package", new)
            // Anything still naming the old package is a value no rule covers, so report it instead
            // of leaving a manifest that points at the stock app.
            val leftovers = all.flatMap { element ->
                (0 until element.attributes.length).map { element.attributes.item(it) as Attr }
            }.filter { attr ->
                val value = attr.value
                val spoofedMetadataValue = (attr.name == "android:value" || attr.localName == "value") &&
                    attr.ownerElement.isSpoofedPackageMetaData()
                !spoofedMetadataValue && olds.any {
                    value == it || value.startsWith("$it.") || value.startsWith("deeplink.$it") ||
                        PHENOTYPE_PREFIXES.any { prefix -> value == prefix + it }
                }
            }
            leftovers.take(8).forEach { attr ->
                System.err.println("CPN-DIAG leftover ${attr.ownerElement.tagName} ${attr.name}=${attr.value}")
            }
            val unexpected = leftovers.firstOrNull()
            if (unexpected != null) {
                throw PatchException("Unexpected package value ${unexpected.name}=\"${unexpected.value}\" in Gboard's manifest")
            }
        }

        // Settings screens that open Gboard's own activities by package, including ones other patches added.
        // Decoded on first use and shared with the other patches that touch res/xml*.
        System.err.println("CPN-DIAG manifest rewritten")
        decode("res/xml*")
        for (dir in this["res"].listFiles()!!.filter { it.isDirectory && (it.name == "xml" || it.name.startsWith("xml-")) }) {
            for (file in dir.listFiles()!!.filter { it.name.endsWith(".xml") }) {
                if (olds.none { "targetPackage=\"$it\"" in file.readText() }) continue
                document("res/${dir.name}/${file.name}").use { xml ->
                    for (element in xml.elements("*")) {
                        if (element.getAttribute("android:targetPackage") in olds)
                            element.setAttribute("android:targetPackage", new)
                    }
                }
            }
        }
    }
}

