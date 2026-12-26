package com.caltcoder.snapchat.core

import com.caltcoder.snapchat.snapResourcePatch
import org.w3c.dom.Element

private const val ACTIVITY = "com.caltcoder.snapchat.SettingsActivity"

val settingsPatch = snapResourcePatch(
    name = "Patch settings",
    description = "Adds a screen to configure patches without re-patching, accessible via top of Snapchat Settings.",
) {
    execute {
        document("AndroidManifest.xml").use { manifest ->
            val app = manifest.getElementsByTagName("application").item(0) as Element

            val meta = manifest.createElement("meta-data")
            meta.setAttribute("android:name", "com.caltcoder.snapchat.settings")
            meta.setAttribute("android:value", "true")
            app.appendChild(meta)

            val activity = manifest.createElement("activity")
            activity.setAttribute("android:name", ACTIVITY)
            activity.setAttribute("android:exported", "false")
            activity.setAttribute("android:taskAffinity", "com.caltcoder.snapchat.settings")
            activity.setAttribute("android:theme", "@android:style/Theme.Material.Light.NoActionBar")
            app.appendChild(activity)
        }
    }
}
