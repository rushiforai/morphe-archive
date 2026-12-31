package com.anime.witcher.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import org.w3c.dom.Element

/** Adds an independently selectable Start.io banner to the phone home screen. */
@Suppress("unused")
val startIoBannerAdsPatch = resourcePatch(
    name = "Start.io banner ads",
    description = "Adds a Start.io banner below the phone home screen. Banners never appear during playback.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_ANIME_WITCHER)
    dependsOn(bytecodePatch {
        extendWith("extensions/startio.mpe")
        execute {
            ApplicationClassOnCreateFingerprint.method.addInstructions(
                1,
                "invoke-static {p0}, Lcom/anime/witcher/startio/HomeBanner;->install(Landroid/app/Application;)V"
            )
        }
    })

    execute {
        document("AndroidManifest.xml").use { document ->
            val application = document.getElementsByTagName("application").item(0) as Element
            // The stock APK has stale metadata but no Start.io SDK. Initialize only from code.
            val metadata = application.getElementsByTagName("meta-data")
            (metadata.length - 1 downTo 0).forEach { index ->
                val node = metadata.item(index) as Element
                if (node.getAttribute("android:name") == "com.startapp.sdk.APPLICATION_ID") {
                    application.removeChild(node)
                }
            }
            application.appendChild(document.createElement("activity").apply {
                setAttribute("android:name", "com.startapp.sdk.adsbase.consent.ConsentActivity")
                setAttribute("android:exported", "false")
                setAttribute("android:configChanges", "orientation|screenSize|screenLayout|keyboardHidden")
                setAttribute("android:theme", "@android:style/Theme.Translucent")
            })
        }
    }
}
