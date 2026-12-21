package fr.josselinonduty.snapchat.core

import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.resourceXml
import fr.josselinonduty.snapchat.SNAPCHAT

internal const val FEATURES = "Lfr/josselinonduty/snapchat/Features;"

// Hidden dependency of a toggleable patch: tells the settings screen to show its switch.
fun featureFlagPatch(key: String) = resourcePatch {
    compatibleWith(SNAPCHAT)
    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            manifest.elements("application").first().appendChild("meta-data") {
                setAttribute("android:name", "fr.josselinonduty.snapchat.feature.$key")
                setAttribute("android:value", "true")
            }
        }
    }
}
