package app.amazon.patches

import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.patch.resourcePatch
import org.w3c.dom.Element

private const val AMAZON_PACKAGE = "com.amazon.mShop.android.shopping"
private const val AMAZON_VERSION = "32.21.0.100"
private const val AMAZON_VERSION_CODE = "1243270506"

private val amazonCompatibility = Compatibility(
    name = "Amazon Shopping",
    packageName = AMAZON_PACKAGE,
    appIconColor = 0xFF9900,
    targets = listOf(
        AppTarget(
            version = AMAZON_VERSION,
            versionCode = AMAZON_VERSION_CODE.toInt(),
            isExperimental = false,
            minSdk = 31,
        ),
    ),
)

private fun guardAmazonVersion(target: String) {
    if (packageMetadata.packageName != AMAZON_PACKAGE ||
        packageMetadata.versionName != AMAZON_VERSION ||
        packageMetadata.versionCode != AMAZON_VERSION_CODE
    ) {
        throw PatchException(
            "$target supports only Amazon Shopping $AMAZON_VERSION (version code $AMAZON_VERSION_CODE).",
        )
    }
}

// Amazon apps declare identical permission names, which blocks installing more
// than one of them. This patch namespaces the declared permissions and rewrites
// every in-manifest reference. Ported from rushiforai/morphe-patches
// (32.19.0.100) to 32.21.0.100.

private val PERMISSION_DECLARATION_TAGS = listOf(
    "permission",
    "permission-group",
    "permission-tree",
)

private val PERMISSION_REFERENCE_TAGS = listOf(
    "uses-permission",
    "uses-permission-sdk-23",
    "uses-permission-sdk-m",
)

private val PERMISSION_REFERENCE_ATTRIBUTES = listOf(
    "android:permission",
    "android:readPermission",
    "android:writePermission",
)

@Suppress("unused")
val amazonFixDuplicatePermissionsPatch = resourcePatch(
    name = "Fix Amazon manifest conflicts",
    description = "Updates shared Amazon permissions so other Amazon apps can coexist.",
    default = true,
) {
    compatibleWith(amazonCompatibility)

    execute {
        guardAmazonVersion("Fix Amazon manifest conflicts")

        document("AndroidManifest.xml").use { document ->
            val manifest = document.documentElement
            val packageName = manifest.getAttribute("package")
            val uniquePrefix = "$packageName.morphe"
            val permissionRenames = linkedMapOf<String, String>()

            PERMISSION_DECLARATION_TAGS.forEach { tag ->
                val nodes = document.getElementsByTagName(tag)
                for (i in 0 until nodes.length) {
                    val node = nodes.item(i) as Element
                    val oldName = node.getAttribute("android:name")
                    if (oldName.isBlank() || oldName.startsWith("$uniquePrefix.")) continue

                    val newName = "$uniquePrefix.$oldName"
                    node.setAttribute("android:name", newName)
                    permissionRenames[oldName] = newName
                }
            }

            PERMISSION_REFERENCE_TAGS.forEach { tag ->
                val nodes = document.getElementsByTagName(tag)
                for (i in 0 until nodes.length) {
                    val node = nodes.item(i) as Element
                    val newName = permissionRenames[node.getAttribute("android:name")] ?: continue
                    node.setAttribute("android:name", newName)
                }
            }

            val allNodes = document.getElementsByTagName("*")
            for (i in 0 until allNodes.length) {
                val node = allNodes.item(i) as Element

                PERMISSION_REFERENCE_ATTRIBUTES.forEach { attribute ->
                    val newName = permissionRenames[node.getAttribute(attribute)] ?: return@forEach
                    node.setAttribute(attribute, newName)
                }
            }
        }
    }
}
