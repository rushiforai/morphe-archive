package io.github.matthewriley05.machu.patches.snowmountainwallpaper

import app.morphe.patcher.patch.resourcePatch
import org.w3c.dom.Element

/**
 * Resource changes for the AOSP build. This patch is an unnamed dependency of
 * `snowmountainSuperWallpaperPatch`, so it is applied with the main patch but is
 * not listed separately.
 */
@Suppress("unused")
internal val snowmountainSuperWallpaperResourcePatch = resourcePatch {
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
                    name.endsWith("SnowmountainPreviewSuperWallpaper") ->
                        service.parentNode.removeChild(service)

                    // Official APK uses untranslated Chinese label in default locale.
                    name.endsWith(".SnowmountainSuperWallpaper") ->
                        service.setAttribute("android:label", "Snow Mountain")
                }
            }
        }
    }
}
