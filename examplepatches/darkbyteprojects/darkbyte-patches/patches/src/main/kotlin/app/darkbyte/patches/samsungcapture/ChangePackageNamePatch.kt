/*
 * Prior work by bearinmindcat
 * https://github.com/bearinmindcat/morphe-patches
 * Modified for DarkBytePatches structure.
 */
package app.darkbyte.patches.samsungcapture

import app.darkbyte.patches.samsung.rewriteStringLiterals
import app.darkbyte.patches.shared.Constants.SAMSUNG_CAPTURE_COMPATIBILITY
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.patch.stringOption
import org.w3c.dom.Document
import org.w3c.dom.Element

private const val STOCK_PACKAGE = "com.samsung.android.app.smartcapture"

private val log = java.util.logging.Logger.getLogger("SamsungCapture")

private fun Document.elements(tag: String): List<Element> =
    getElementsByTagName(tag).let { list -> (0 until list.length).map { list.item(it) as Element } }

private val renamed = mutableMapOf<String, String>()

@Suppress("unused")
val changePackageNamePatch = patch(
    name = "Change package name",
    description = "Installs next to Samsung's own Samsung Capture on Galaxy phones (One UI Core).",
    default = false,
) {
    compatibleWith(SAMSUNG_CAPTURE_COMPATIBILITY)

    val packageName = stringOption(
        key = "packageName",
        default = "app.darkbyte.smartcapture",
        title = "Package name",
        description = "Must be a valid Android package name.",
        required = true,
    ) {
        it != null && it != STOCK_PACKAGE && it.matches(Regex("^[a-zA-Z][a-zA-Z0-9_]*(\\.[a-zA-Z][a-zA-Z0-9_]*)+$"))
    }

    dependsOn(
        enableNonOneUiPatch,
        patch(description = "Moves the manifest to the new package name.") {
            execute {
                val old = STOCK_PACKAGE
                val new = packageName.value!!
                fun under(value: String) = value == old || value.startsWith("$old.")
                fun moved(value: String) = if (under(value)) new + value.substring(old.length) else "$new.$value"
                renamed.clear()
                renamed[old] = new
                var authorities = 0
                var permissions = 0

                document("AndroidManifest.xml").use { manifest ->
                    val root = manifest.documentElement
                    if (root.getAttribute("package") != old) throw PatchException("not Samsung capture's manifest")
                    root.setAttribute("package", new)

                    val own = manifest.elements("permission").map { it.getAttribute("android:name") }.toSet()
                    for (element in manifest.elements("permission") + manifest.elements("uses-permission")) {
                        val name = element.getAttribute("android:name")
                        if (name !in own) continue
                        element.setAttribute("android:name", moved(name))
                        renamed[name] = moved(name)
                        if (element.tagName == "permission") permissions++
                    }
                    for (element in manifest.elements("*")) {
                        for (attribute in listOf("android:permission", "android:readPermission", "android:writePermission")) {
                            val value = element.getAttribute(attribute)
                            if (value in own) element.setAttribute(attribute, moved(value))
                        }
                        if (element.getAttribute("android:process") == old) element.setAttribute("android:process", new)
                    }

                    val application = manifest.elements("application").single()
                    for (provider in manifest.elements("provider").filter { it.parentNode == application }) {
                        val list = provider.getAttribute("android:authorities").split(';')
                        val moved = list.map(::moved)
                        list.zip(moved).filter { (a, b) -> a != b }.forEach { (a, b) -> renamed[a] = b; authorities++ }
                        provider.setAttribute("android:authorities", moved.joinToString(";"))
                    }
                }

                resourceFile("res/xml/darkbyte_shortcuts.xml").apply {
                    if (!exists()) throw PatchException("launcher shortcuts not found")
                    writeText(readText().replace("android:targetPackage=\"$old\"", "android:targetPackage=\"$new\""))
                }

                log.info("Package rename: $authorities authorities, $permissions permissions")
                if (authorities < 12 || permissions < 12) {
                    throw PatchException("package rename found $authorities authorities and $permissions permissions")
                }
            }
        },
    )

    execute {
        val old = STOCK_PACKAGE
        val new = renamed.getValue(old)
        fun rename(s: String): String? {
            renamed[s]?.let { return it }
            if (s.startsWith("$old:")) return new + s.substring(old.length)
            if (s.startsWith("android.resource://$old/")) return "android.resource://$new/" + s.substring("android.resource://$old/".length)
            if (s.startsWith("content://")) {
                val rest = s.removePrefix("content://")
                val hit = renamed.keys.filter { rest == it || rest.startsWith("$it/") }.maxByOrNull { it.length } ?: return null
                return "content://" + renamed.getValue(hit) + rest.substring(hit.length)
            }
            return null
        }

        val literals = rewriteStringLiterals(::rename)
        log.info("Package rename: $literals literals moved")
        if (literals < 10) throw PatchException("only $literals package, authority and permission literals found")
    }
}