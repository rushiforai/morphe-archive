package app.blurp76.patches.discogs

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml

private const val ORIGINAL_PACKAGE = "com.discogs.app"
private const val CLONE_PACKAGE = "com.discogs_mod.app"
private const val RECEIVER_PERMISSION = "$ORIGINAL_PACKAGE.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION"

@Suppress("unused")
val cloneDiscogsPatch = patch(
    name = "Install alongside Discogs",
    description = "Changes the package name to com.discogs_mod.app.",
    default = true,
) {
    compatibleWith(discogsCompatibility)

    finalize {
        resourceXml("AndroidManifest.xml").use { manifest ->
            if (manifest.root.attribute("package") != ORIGINAL_PACKAGE) {
                throw PatchException("Unexpected Discogs package name")
            }
            val providers = manifest.elements("provider").toList()
            val authorities = providers.map { it.attribute("android:authorities").orEmpty() }
            val expectedAuthorities = setOf(
                "$ORIGINAL_PACKAGE.zendesk.support.SupportSdkStartupProvider",
                "$ORIGINAL_PACKAGE.firebaseinitprovider",
                "$ORIGINAL_PACKAGE.androidx-startup",
                "$ORIGINAL_PACKAGE.belvedere2.attachments",
            )
            if (authorities.size != expectedAuthorities.size || authorities.toSet() != expectedAuthorities) {
                throw PatchException("Unexpected Discogs provider authorities")
            }
            for (tag in listOf("permission", "uses-permission")) {
                val permission = manifest.elements(tag).filter {
                    it.attribute("android:name") == RECEIVER_PERMISSION
                }.singleOrNull() ?: throw PatchException("Missing Discogs receiver $tag")
                permission.setAttribute(
                    "android:name",
                    RECEIVER_PERMISSION.replaceFirst(ORIGINAL_PACKAGE, CLONE_PACKAGE),
                )
            }
            providers.zip(authorities).forEach { (provider, authority) ->
                provider.setAttribute("android:authorities", authority.replaceFirst(ORIGINAL_PACKAGE, CLONE_PACKAGE))
            }
            manifest.root.setAttribute("package", CLONE_PACKAGE)
        }
    }
}
