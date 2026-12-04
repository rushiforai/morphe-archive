/*
 * Copyright 2026 smtgpm.
 * https://github.com/smtgpm/morphe-patches-smtgpm
 *
 * See the included NOTICE file for GPLv3 Section 7 terms.
 */

package app.smtgpm.patches.belote.misc.privacy

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.smtgpm.patches.belote.shared.Constants.COMPATIBILITY_BELOTE
import app.smtgpm.patches.belote.shared.resignFixPatch
import org.w3c.dom.Element

private const val ADJUST = "Lcom/adjust/sdk/Adjust;"
private const val ACTIVITY = "Lcom/gameduell/mobile/belote/plugin/BeloteActivity;"
private const val EXTENSION = "Lapp/smtgpm/extension/belote/DisableTrackingPatch;"

/** Each SDK's own manifest switch, and no advertising ID. */
private val disableTrackingManifestPatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { document ->
            val manifest = document.documentElement
            // Without these permissions the advertising ID reads as zeros for every SDK.
            val permissions = setOf("com.google.android.gms.permission.AD_ID", "android.permission.ACCESS_ADSERVICES_AD_ID")
            (0 until manifest.childNodes.length).map { manifest.childNodes.item(it) }
                .filterIsInstance<Element>()
                .filter { it.tagName == "uses-permission" && it.getAttribute("android:name") in permissions }
                .forEach { manifest.removeChild(it) }

            val application = document.getElementsByTagName("application").item(0) as Element
            val metaData = (0 until application.childNodes.length).map { application.childNodes.item(it) }
                .filterIsInstance<Element>().filter { it.tagName == "meta-data" }
            mapOf(
                // Firebase Analytics, off for good (the game only needs Firebase for push).
                "firebase_analytics_collection_deactivated" to "true",
                "google_analytics_adid_collection_enabled" to "false",
                "google_analytics_ssaid_collection_enabled" to "false",
                "google_analytics_default_allow_ad_personalization_signals" to "false",
                // Facebook SDK: no app events, no advertising ID.
                "com.facebook.sdk.AutoLogAppEventsEnabled" to "false",
                "com.facebook.sdk.AdvertiserIDCollectionEnabled" to "false",
            ).forEach { (name, value) ->
                val element = metaData.firstOrNull { it.getAttribute("android:name") == name }
                    ?: document.createElement("meta-data").also {
                        it.setAttribute("android:name", name)
                        application.appendChild(it)
                    }
                element.setAttribute("android:value", value)
            }
        }
    }
}

/**
 * Turns off the game's analytics and marketing trackers without touching what the game needs:
 * Firebase Analytics (Firebase push stays), the Facebook SDK's app events and advertising ID,
 * Adjust (install and marketing attribution: Adjust.initSdk returns at once, so the SDK never
 * starts) and Braze (marketing profile, in-app messages and marketing push: Braze.disableSdk at
 * startup; the game's own BeloteBraze checks Braze.isDisabled before every call). The advertising
 * ID permissions are removed. GameDuell's own game analytics go through its game backend and are
 * left alone. The app has no cookie consent SDK.
 */
@Suppress("unused")
val disableTrackingPatch = bytecodePatch(
    name = "Disable analytics and tracking",
    description = "Turns off Firebase Analytics, Adjust, Braze and the Facebook SDK's tracking, and hides the advertising ID.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_BELOTE)

    dependsOn(resignFixPatch, disableTrackingManifestPatch)

    extendWith("extensions/extension.mpe")

    execute {
        val adjust = mutableClassDefBy(ADJUST)
        adjust.methods.firstOrNull { it.name == "initSdk" && it.parameterTypes.size == 1 }
            ?.addInstructions(0, "return-void")
            ?: throw PatchException("Adjust.initSdk not found")

        val activity = mutableClassDefBy(ACTIVITY)
        activity.methods.firstOrNull { it.name == "onCreate" && it.parameterTypes.size == 1 }
            ?.addInstructions(0, "invoke-static { p0 }, $EXTENSION->onCreate(Landroid/app/Activity;)V")
            ?: throw PatchException("BeloteActivity.onCreate not found")
    }
}
