// Ported/adapted from Akshayykadam/Pixel-Camera (GPL-3.0): pixelcamera/clone/PixelCameraClonePatch.kt
package app.morphe.patches.pixelcamera

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourcePatch
import org.w3c.dom.Element

private const val ORIGINAL_PACKAGE = "com.google.android.GoogleCamera"
private const val CLONE_PACKAGE = "com.google.android.GoogleCameraEng"
private const val SPECIAL_TYPES_AUTHORITY = "com.google.android.apps.camera.specialtypes.SpecialTypesProvider"

/** Hidden dependency: renames package, permissions, launch host and provider authorities for the clone. */
private val pixelCameraSamsungS25UltraClonePackagePatch = resourcePatch(
    description = "Renames the package and its identifiers so the cloned app can be installed alongside the original.",
) {
    compatibleWith(COMPATIBILITY_PIXEL_CAMERA)

    execute {
        document("AndroidManifest.xml").use { manifest ->
            val root = manifest.documentElement
            check(root.getAttribute("package") == ORIGINAL_PACKAGE) {
                "Manifest package is not $ORIGINAL_PACKAGE (found: ${root.getAttribute("package")})"
            }
            root.setAttribute("package", CLONE_PACKAGE)

            // Remove legacy original-package aliases if present.
            val originalPackages = manifest.getElementsByTagName("original-package")
            for (i in originalPackages.length - 1 downTo 0) {
                (originalPackages.item(i) as? Element)?.parentNode?.removeChild(originalPackages.item(i))
            }

            // Custom permissions declared/used by the app.
            for (tag in listOf("permission", "uses-permission")) {
                val list = manifest.getElementsByTagName(tag)
                for (i in 0 until list.length) {
                    val elem = list.item(i) as? Element ?: continue
                    val name = elem.getAttribute("android:name")
                    if (name == ORIGINAL_PACKAGE || name.startsWith("$ORIGINAL_PACKAGE.")) {
                        elem.setAttribute("android:name", CLONE_PACKAGE + name.removePrefix(ORIGINAL_PACKAGE))
                    }
                }
            }

            // Deep-link launch host.
            val dataList = manifest.getElementsByTagName("data")
            for (i in 0 until dataList.length) {
                val elem = dataList.item(i) as? Element ?: continue
                if (elem.getAttribute("android:host") == ORIGINAL_PACKAGE) {
                    elem.setAttribute("android:host", CLONE_PACKAGE)
                }
            }

            // Content provider authorities (must be unique to install side by side).
            val providers = manifest.getElementsByTagName("provider")
            for (i in 0 until providers.length) {
                val provider = providers.item(i) as? Element ?: continue
                val authority = provider.getAttribute("android:authorities")
                if (authority.isEmpty()) continue
                val renamed = when {
                    authority == ORIGINAL_PACKAGE -> CLONE_PACKAGE
                    authority.startsWith("$ORIGINAL_PACKAGE.") ->
                        CLONE_PACKAGE + authority.removePrefix(ORIGINAL_PACKAGE)
                    authority == SPECIAL_TYPES_AUTHORITY ->
                        "$CLONE_PACKAGE.specialtypes.SpecialTypesProvider"
                    else -> authority
                }
                if (renamed != authority) {
                    provider.setAttribute("android:authorities", renamed)
                }
                if (authority == SPECIAL_TYPES_AUTHORITY) {
                    provider.setAttribute("android:grantUriPermissions", "true")
                }
            }

            // Remove Play Store split/stamp metadata and split attributes from the merged APK.
            val metadata = manifest.getElementsByTagName("meta-data")
            val toRemove = mutableListOf<Element>()
            for (i in 0 until metadata.length) {
                val elem = metadata.item(i) as? Element ?: continue
                val name = elem.getAttribute("android:name")
                if (name in setOf(
                        "com.android.vending.splits",
                        "com.android.vending.derived.apk.id",
                        "com.android.stamp.source",
                        "com.android.stamp.type",
                    )
                ) {
                    toRemove.add(elem)
                }
            }
            for (elem in toRemove) {
                elem.parentNode?.removeChild(elem)
            }
            root.removeAttribute("android:requiredSplitTypes")
            root.removeAttribute("android:splitTypes")
            root.removeAttribute("android:isSplitRequired")
        }
    }
}

@Suppress("unused")
val pixelCameraSamsungS25UltraStandardPatch = patch(
    name = "Pixel Cam compatibility for Samsung S25 Ultra [BETA TEST - quality not optimized] - Standard",
    description = "BETA TEST: makes Google Pixel Camera work on the Samsung Galaxy S25 Ultra. " +
        "Photos can be taken, but photo quality is not optimized yet. " +
        "This option keeps the original app identity, so it replaces the original Pixel Camera if it is installed.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PIXEL_CAMERA)

    dependsOn(
        pixelCameraAiEnhancePatch,
        pixelCameraAionPatch,
        pixelCameraAlmondPatch,
        pixelCameraArmImportPatch,
        pixelCameraCpuMergePatch,
        pixelCameraCpuOnlyPatch,
        pixelCameraFrameGuardPatch,
        pixelCameraFrameMetadataLogPatch,
        pixelCameraIspPatch,
        pixelCameraLogicalCameraPatch,
        pixelCameraMissingKeysPatch,
        pixelCameraMissingRequestKeysPatch,
        pixelCameraNativeLibrariesPatch,
        pixelCameraOpenClPatch,
        pixelCameraOpenClProbePatch,
        pixelCameraPhysicalColorsPatch,
        pixelCameraRawBuffersPatch,
        pixelCameraSamsungS25UltraCompatibilityPatch,
        pixelCameraSfSettingsPatch,
        pixelCameraSnapdragonSessionPatch,
        pixelCameraUiScalePatch,
        pixelCameraWhiteBalancePatch,
        pixelCameraZoomRatioPatch,
    )

    execute { }
}

@Suppress("unused")
val pixelCameraSamsungS25UltraClonePatch = patch(
    name = "Pixel Cam compatibility for Samsung S25 Ultra [BETA TEST - quality not optimized] - Clone",
    description = "BETA TEST: makes Google Pixel Camera work on the Samsung Galaxy S25 Ultra. " +
        "Photos can be taken, but photo quality is not optimized yet. " +
        "This option installs a cloned copy that can stay installed next to the original Pixel Camera.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_PIXEL_CAMERA)

    dependsOn(
        pixelCameraSamsungS25UltraClonePackagePatch,
        pixelCameraAiEnhancePatch,
        pixelCameraAionPatch,
        pixelCameraAlmondPatch,
        pixelCameraArmImportPatch,
        pixelCameraCpuMergePatch,
        pixelCameraCpuOnlyPatch,
        pixelCameraFrameGuardPatch,
        pixelCameraFrameMetadataLogPatch,
        pixelCameraIspPatch,
        pixelCameraLogicalCameraPatch,
        pixelCameraMissingKeysPatch,
        pixelCameraMissingRequestKeysPatch,
        pixelCameraNativeLibrariesPatch,
        pixelCameraOpenClPatch,
        pixelCameraOpenClProbePatch,
        pixelCameraPhysicalColorsPatch,
        pixelCameraRawBuffersPatch,
        pixelCameraSamsungS25UltraCompatibilityPatch,
        pixelCameraSfSettingsPatch,
        pixelCameraSnapdragonSessionPatch,
        pixelCameraUiScalePatch,
        pixelCameraWhiteBalancePatch,
        pixelCameraZoomRatioPatch,
    )

    execute { }
}
