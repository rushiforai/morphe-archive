package com.anime.witcher.patches

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import org.w3c.dom.Element

/** Stops the original ad loaders and their manifest-driven initialization. */
@Suppress("unused")
val disableOriginalAdsPatch = resourcePatch(
    name = "Disable original ads",
    description = "Stops the stock ad loaders and AppLovin initialization. Does not affect the optional Start.io banner.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_ANIME_WITCHER)
    dependsOn(bytecodePatch {
        execute {
            val entryPoints = listOf(
                "ApplicationClass" to "initApplovinAds",
                "HomeActivity" to "loadAd",
                "HomeActivity" to "loadApplovinAd",
                "activites/AnimeDetailsActivity" to "loadAd",
                "activites/AnimeDetailsActivity" to "loadApplovinAd",
                "activites/ServersActivity" to "loadAd",
                "activites/ServersActivity" to "loadApplovinAd",
                "activites/ServersActivity" to "initApplovinRewardedAd",
                "activites/ServersActivity" to "loadApplovinRewardedAd",
                "activites/manga/MangaReaderActivity" to "loadAd",
                "activites/manga/MangaReaderActivity" to "loadApplovinAd",
            )
            entryPoints.forEach { (owner, methodName) ->
                Fingerprint(
                    definingClass = "Lcom/anime/witcher/$owner;",
                    name = methodName,
                    parameters = emptyList(),
                    returnType = "V",
                ).method.addInstruction(0, "return-void")
            }
        }
    })

    execute {
        document("AndroidManifest.xml").use { document ->
            val application = document.getElementsByTagName("application").item(0) as Element
            val originalInitializers = setOf(
                "com.applovin.sdk.AppLovinInitProvider",
                "com.google.android.gms.ads.MobileAdsInitProvider",
                "com.google.android.gms.ads.APPLICATION_ID",
            )
            (application.childNodes.length - 1 downTo 0).forEach { index ->
                val child = application.childNodes.item(index) as? Element ?: return@forEach
                if (child.tagName in setOf("provider", "meta-data") &&
                    child.getAttribute("android:name") in originalInitializers
                ) {
                    application.removeChild(child)
                }
            }
        }
    }
}
