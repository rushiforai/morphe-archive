package local.moovit.misc.permissions

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import local.moovit.MOOVIT_COMPATIBILITY
import local.moovit.asSequence
import local.moovit.getNode
import org.w3c.dom.Element

@Suppress("unused")
val renameMoovitPermissionsPatch = patch(
    name = "Rename Moovit permissions",
    description = "Renames Moovit's package-scoped permissions when the package name is changed.",
    default = true,
) {
    compatibleWith(MOOVIT_COMPATIBILITY)

    dependsOn(changePackageNamePatch)

    execute {
        document("AndroidManifest.xml").use { document ->
            val manifest = document.getNode("manifest") as Element
            val originalPackageName = manifest.getAttribute("package")
            val newPackageName = packageNameOption.value!!
            val originalPermissionPrefix = "$originalPackageName.permission."
            val newPermissionPrefix = "$newPackageName.permission."
            val originalDynamicReceiverPermission = "$originalPackageName.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION"
            val newDynamicReceiverPermission = "$newPackageName.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION"
            val originalProviderAuthorityPrefix = "$originalPackageName."
            val newProviderAuthorityPrefix = "$newPackageName."
            // The package patch finalizer handles these authorities when its option is enabled.
            val renamePackageAuthorities = updateProvidersOption.value != true
            val permissionAttributes = setOf(
                "android:name",
                "android:permission",
                "android:readPermission",
                "android:writePermission",
            )
            var replacements = 0

            document.getElementsByTagName("*").asSequence()
                .map { it as Element }
                .forEach { element ->
                    permissionAttributes.forEach attributeLoop@{ attribute ->
                        if (!element.hasAttribute(attribute)) return@attributeLoop

                        val value = element.getAttribute(attribute)
                        val newValue = when {
                            value.startsWith(originalPermissionPrefix) -> {
                                value.replace(originalPermissionPrefix, newPermissionPrefix)
                            }
                            value == originalDynamicReceiverPermission -> newDynamicReceiverPermission
                            else -> return@attributeLoop
                        }

                        element.setAttribute(attribute, newValue)
                        replacements++
                    }
                }

            document.getElementsByTagName("provider").asSequence()
                .map { it as Element }
                .forEach { provider ->
                    val authorities = provider.getAttribute("android:authorities")
                    if (authorities.isEmpty()) return@forEach

                    val newAuthorities = authorities
                        .split(";")
                        .joinToString(";") { authority ->
                            when {
                                renamePackageAuthorities && authority.startsWith(originalProviderAuthorityPrefix) -> {
                                    authority.replaceFirst(originalProviderAuthorityPrefix, newProviderAuthorityPrefix)
                                }
                                authority.startsWith("com.facebook.app.FacebookContentProvider") -> {
                                    "$authority.$newPackageName"
                                }
                                else -> authority
                            }
                        }

                    if (newAuthorities == authorities) return@forEach

                    provider.setAttribute("android:authorities", newAuthorities)
                    replacements++
                }

            if (replacements == 0) {
                throw PatchException("Could not find Moovit manifest entries to rename")
            }
        }
    }
}
