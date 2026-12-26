package com.caltcoder.snapchat.core

import com.caltcoder.snapchat.snapResourcePatch
import org.w3c.dom.Element

private const val FLAG = "com.caltcoder.snapchat.disclaimer"

val disclaimerPatch = snapResourcePatch(
    name = "Show disclaimer",
    description = "Shows a one-time warning on first launch that Snapchat may lock modified clients.",
) {
    execute {
        document("AndroidManifest.xml").use { manifest ->
            val app = manifest.getElementsByTagName("application").item(0) as Element
            val meta = manifest.createElement("meta-data")
            meta.setAttribute("android:name", FLAG)
            meta.setAttribute("android:value", "true")
            app.appendChild(meta)
        }
    }
}
