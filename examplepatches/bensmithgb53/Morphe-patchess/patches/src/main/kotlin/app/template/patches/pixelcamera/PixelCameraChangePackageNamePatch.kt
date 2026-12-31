package app.template.patches.pixelcamera

import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.template.patches.shared.Constants.COMPATIBILITY_PIXEL_CAMERA
import org.w3c.dom.Element

private const val ORIGINAL_PACKAGE = "com.google.android.GoogleCamera"
private const val SPECIAL_TYPES_AUTHORITY = "com.google.android.apps.camera.specialtypes.SpecialTypesProvider"

@Suppress("unused")
val pixelCameraChangePackageNamePatch = patch(
    name = "Change package name",
    description = "Changes the package name and provider authorities so Pixel Camera can be installed alongside the system Pixel Camera app.",
    default = true
) {
    compatibleWith(COMPATIBILITY_PIXEL_CAMERA)

    val packageNameOption = stringOption(
        key = "packageName",
        default = "$ORIGINAL_PACKAGE.mod",
        title = "Package name",
        description = "Package name to use when installing alongside the preinstalled system Pixel Camera."
    )

    execute {
        val newPackage = packageNameOption.value!!.trim()
        require(newPackage.isNotEmpty() && newPackage != ORIGINAL_PACKAGE) {
            "New package name must be non-empty and different from $ORIGINAL_PACKAGE"
        }

        document("AndroidManifest.xml").use { doc ->
            val manifest = doc.documentElement
            manifest.setAttribute("package", newPackage)

            fun rewriteElement(el: Element) {
                val attrs = el.attributes
                for (i in 0 until attrs.length) {
                    val attr = attrs.item(i)
                    val value = attr.nodeValue ?: continue
                    if (value.contains(ORIGINAL_PACKAGE) && !value.startsWith(newPackage)) {
                        attr.nodeValue = value.replace(ORIGINAL_PACKAGE, newPackage)
                    } else if (value == SPECIAL_TYPES_AUTHORITY) {
                        attr.nodeValue = "$SPECIAL_TYPES_AUTHORITY.mod"
                    }
                }
                val children = el.childNodes
                for (i in 0 until children.length) {
                    val child = children.item(i)
                    if (child is Element) {
                        rewriteElement(child)
                    }
                }
            }

            rewriteElement(manifest)
        }
    }
}
