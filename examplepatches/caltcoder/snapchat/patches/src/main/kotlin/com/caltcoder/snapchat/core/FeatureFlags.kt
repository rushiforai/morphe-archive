package com.caltcoder.snapchat.core

import app.morphe.patcher.patch.resourcePatch
import com.caltcoder.snapchat.SNAPCHAT
import org.w3c.dom.Element

internal const val FEATURES = "Lcom/caltcoder/snapchat/Features;"

// Dependency of a toggleable patch: tells the settings screen to show its switch.
fun featureFlagPatch(key: String) = resourcePatch {
    compatibleWith(SNAPCHAT)
    execute {
        document("AndroidManifest.xml").use { manifest ->
            val app = manifest.getElementsByTagName("application").item(0) as Element
            val meta = manifest.createElement("meta-data")
            meta.setAttribute("android:name", "com.caltcoder.snapchat.feature.$key")
            meta.setAttribute("android:value", "true")
            app.appendChild(meta)
        }
    }
}
