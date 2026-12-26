package dev.androidtv.patches.whatsapp.banner

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.patch.resourceXml
import dev.androidtv.patches.whatsapp.shared.Constants

/**
 * Show WhatsApp in the Android TV launcher with the WhatsApp logo banner.
 *
 * WhatsApp is a phone app: its main activity has no `LEANBACK_LAUNCHER` category, and the APK has no
 * `android:banner`, so it is not listed in the Android TV launcher (or would have a blank tile).
 * This patch adds a 320x180 WhatsApp logo banner drawable, sets `android:banner` on `<application>`
 * and the main activity, and adds the `LEANBACK_LAUNCHER` category to the main launcher intent
 * filter. App code is unchanged.
 *
 * The patch is intentionally limited to WhatsApp 2.27.1.71 (version code 270107149). See
 * `docs/patches/whatsapp/tv-banner.md` for details.
 */
@Suppress("unused")
val whatsAppBannerPatch = patch(
    name = "Show WhatsApp banner on Android TV",
    description = "Adds a WhatsApp logo TV banner and Android TV launcher entry so WhatsApp appears on the Android TV home screen with its banner.",
    default = true,
) {
    compatibleWith(Constants.COMPATIBILITY)

    execute {
        val banner = object {}.javaClass.classLoader
            .getResourceAsStream("whatsapp/whatsapp_tv_banner.png")
            ?: throw PatchException("Bundled WhatsApp TV banner image is missing")

        resourceFile("res/drawable-xhdpi/whatsapp_tv_banner.png", copy = false).apply {
            parentFile.mkdirs()
            banner.use { writeBytes(it.readBytes()) }
        }

        resourceXml("AndroidManifest.xml").use { manifest ->
            val application = manifest.root.children("application").firstOrNull()
                ?: throw PatchException("AndroidManifest.xml has no <application> element")
            application.setAttribute("android:banner", "@drawable/whatsapp_tv_banner")

            val mainActivity = manifest.elements("activity")
                .firstOrNull { it.attribute("android:name") == "com.whatsapp.Main" }
                ?: throw PatchException("AndroidManifest.xml has no com.whatsapp.Main activity")
            mainActivity.setAttribute("android:banner", "@drawable/whatsapp_tv_banner")

            val launcherFilter = mainActivity.children("intent-filter")
                .firstOrNull { filter ->
                    filter.children("category").any { it.attribute("android:name") == "android.intent.category.LAUNCHER" }
                }
                ?: throw PatchException("com.whatsapp.Main has no LAUNCHER intent filter")

            if (launcherFilter.children("category").none {
                    it.attribute("android:name") == "android.intent.category.LEANBACK_LAUNCHER"
                }
            ) {
                launcherFilter.appendChild("category") {
                    setAttribute("android:name", "android.intent.category.LEANBACK_LAUNCHER")
                }
            }
        }
    }
}
