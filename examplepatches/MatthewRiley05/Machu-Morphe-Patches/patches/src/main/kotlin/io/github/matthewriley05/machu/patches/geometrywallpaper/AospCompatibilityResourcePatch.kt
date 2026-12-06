package io.github.matthewriley05.machu.patches.geometrywallpaper

import app.morphe.patcher.patch.resourcePatch
import org.w3c.dom.Element

/**
 * Resource changes for the AOSP build. This patch is an unnamed dependency of
 * `geometrySuperWallpaperPatch`, so it is applied with the main patch but is not
 * listed separately.
 */
@Suppress("unused")
internal val geometrySuperWallpaperResourcePatch = resourcePatch {
    execute {
        val androidNamespace = "http://schemas.android.com/apk/res/android"

        // The official metadata requests ambient mode, which makes AOSP require
        // the signature-only AMBIENT_WALLPAPER permission.
        document("res/xml/super_wallpaper.xml").use { document ->
            document.documentElement.apply {
                setAttribute("android:thumbnail", "@drawable/home_small_preview_0")
                setAttribute("android:showMetadataInPreview", "true")
                setAttributeNS(
                    androidNamespace,
                    "android:supportsAmbientMode",
                    "false",
                )
            }
        }

        document("AndroidManifest.xml").use { document ->
            val existingServices = document.getElementsByTagName("service")
            for (index in existingServices.length - 1 downTo 0) {
                val service = existingServices.item(index) as? Element ?: continue
                val name = service.getAttribute("android:name")

                when {
                    // The MIUI preview service is a duplicate, broken entry on AOSP.
                    name.endsWith("GeometryPreviewSuperWallpaper") ->
                        service.parentNode.removeChild(service)

                    // Official APK copies Saturn's description into geometry_super_wallpaper_label.
                    name.endsWith(".GeometrySuperWallpaper") ->
                        service.setAttribute("android:label", "Geometry")
                }
            }
        }
    }
}
