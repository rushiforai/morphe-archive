// patches/src/main/kotlin/app/zaxor/patches/soundcloud/system/ChangePackageNamePatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Side-by-side package rename with permission & provider isolation
// Portions derived from Allvoid/arsound ChangePackageNamePatch (GPL-3.0).

package app.zaxor.patches.soundcloud.system

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.zaxor.patches.soundcloud.settings.soundCloudSettingsMenuPatch
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.CATEGORY_SYSTEM
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.COMPATIBILITY_SOUNDCLOUD
import app.zaxor.patches.soundcloud.shared.SoundCloudFeatureId
import app.zaxor.patches.soundcloud.shared.markSoundCloudFeatureApplied
import org.w3c.dom.Element

private val packageNameOption = stringOption(
    key = "packageName",
    default = "com.soundcloud.android.zaxor",
    title = "Package name",
    description = "Target Android package ID for side-by-side installation next to stock SoundCloud.",
    required = true,
) { it != null && it.matches(Regex("^[a-z]\\w*(\\.[a-z]\\w*)+$")) }

private val updatePermissionsOption = booleanOption(
    key = "updatePermissions",
    default = true,
    title = "Update receiver permissions",
    description = "Renames DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION to match the new package name so Android allows side-by-side install.",
)

private val updateProvidersOption = booleanOption(
    key = "updateProviders",
    default = true,
    title = "Update provider authorities",
    description = "Rewrites app ContentProvider authorities to match the new package name (pair with Fix notification cover artwork).",
)

@Suppress("unused")
val changePackageNamePatch = patch(
    name = "Change package name",
    description = "Renames the SoundCloud package ID, internal receiver permission, and ContentProvider authorities so modded SoundCloud installs alongside stock SoundCloud.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_SOUNDCLOUD)
    category(CATEGORY_SYSTEM)
    dependsOn(soundCloudSettingsMenuPatch)
    packageNameOption()
    updatePermissionsOption()
    updateProvidersOption()

    execute {
        markSoundCloudFeatureApplied(SoundCloudFeatureId.CHANGE_PACKAGE_NAME)
        val newPkg = packageNameOption.value?.trim().orEmpty()
        if (newPkg.isEmpty()) throw PatchException("Package name must not be blank.")

        document("AndroidManifest.xml").use { manifest ->
            val root = manifest.documentElement
                ?: throw PatchException("SoundCloud AndroidManifest.xml missing <manifest> root.")
            val oldPkg = root.getAttribute("package")
            if (oldPkg.isBlank() || oldPkg == newPkg) return@use

            root.setAttribute("package", newPkg)

            if (updatePermissionsOption.value != false) {
                val suffix = "DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION"
                val oldPerm = "$oldPkg.$suffix"
                val newPerm = "$newPkg.$suffix"
                listOf("permission", "uses-permission").forEach { tag ->
                    val nodes = root.getElementsByTagName(tag)
                    for (i in 0 until nodes.length) {
                        val el = nodes.item(i) as? Element ?: continue
                        if (el.getAttribute("android:name") == oldPerm) {
                            el.setAttribute("android:name", newPerm)
                        }
                    }
                }
            }

            if (updateProvidersOption.value != false) {
                val providers = root.getElementsByTagName("provider")
                for (i in 0 until providers.length) {
                    val el = providers.item(i) as? Element ?: continue
                    val auth = el.getAttribute("android:authorities")
                    if (auth.startsWith("$oldPkg.")) {
                        el.setAttribute("android:authorities", auth.replace(oldPkg, newPkg))
                    }
                }
            }
        }
    }
}
