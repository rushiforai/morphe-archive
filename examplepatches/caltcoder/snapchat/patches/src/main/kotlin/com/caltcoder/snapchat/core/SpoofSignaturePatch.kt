package com.caltcoder.snapchat.core

import app.morphe.patcher.patch.resourcePatch
import com.caltcoder.snapchat.SNAPCHAT
import org.w3c.dom.Element

private const val FACTORY_NAME = "com.caltcoder.snapchat.SnapAppComponentFactory"

val spoofSignaturePatch = resourcePatch(
    name = "Spoof Snapchat signature",
    description = "Required for login: makes the patched app look originally signed to Argos security.",
) {
    compatibleWith(SNAPCHAT)
    execute {
        document("AndroidManifest.xml").use { manifest ->
            val app = manifest.getElementsByTagName("application").item(0) as Element
            app.setAttribute("android:appComponentFactory", FACTORY_NAME)
        }
    }
}
