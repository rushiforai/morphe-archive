package local.dialer.callrecording

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import org.w3c.dom.Element

internal val clonePhone248 = resourcePatch(default = false) {
    execute {
        document("AndroidManifest.xml").use { manifest ->
            val root = manifest.documentElement
            if (root.getAttribute("package") != ORIGINAL_PHONE_PACKAGE ||
                root.getAttribute("android:sharedUserId").isNotEmpty()) {
                throw PatchException("Expected the original Google Phone package for cloning")
            }

            val providers = root.getElementsByTagName("provider")
            val changes = (0 until providers.length).mapNotNull { index ->
                val provider = providers.item(index) as Element
                val authority = provider.getAttribute("android:authorities")
                if (authority.isEmpty()) return@mapNotNull null
                if (authority.startsWith("@")) {
                    throw PatchException("Unexpected resource-backed Google Phone provider authority")
                }
                val renamed = authority.split(';').joinToString(";") { name ->
                    if (name.startsWith("$ORIGINAL_PHONE_PACKAGE.")) {
                        CLONED_PHONE_PACKAGE + name.removePrefix(ORIGINAL_PHONE_PACKAGE)
                    } else {
                        "${CLONED_PHONE_PACKAGE}_$name"
                    }
                }
                provider to renamed
            }
            if (changes.none { (provider, authority) ->
                    authority == "$CLONED_PHONE_PACKAGE.phonelookuphistory" &&
                        provider.getAttribute("android:exported") == "false"
                }) {
                throw PatchException("Expected the private Phone lookup provider")
            }

            val declarations = root.getElementsByTagName("permission")
            val customPermissions = (0 until declarations.length).map {
                (declarations.item(it) as Element).getAttribute("android:name")
            }.filter { it.startsWith("$ORIGINAL_PHONE_PACKAGE.") }.toSet()
            val elements = root.getElementsByTagName("*")
            for (index in 0 until elements.length) {
                val element = elements.item(index) as Element
                val attributes = when (element.tagName) {
                    "permission", "uses-permission", "uses-permission-sdk-23" -> listOf("android:name")
                    else -> listOf("android:permission", "android:readPermission", "android:writePermission")
                }
                for (attribute in attributes) {
                    val current = element.getAttribute(attribute)
                    if (current in customPermissions) {
                        element.setAttribute(attribute, CLONED_PHONE_PACKAGE + current.removePrefix(ORIGINAL_PHONE_PACKAGE))
                    }
                }
            }

            for ((provider, authority) in changes) {
                provider.setAttribute("android:authorities", authority)
            }
            root.setAttribute("package", CLONED_PHONE_PACKAGE)
        }
    }
}
