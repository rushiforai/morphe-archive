package me.toidicakhia.patches.locket.gold

import app.morphe.patcher.patch.*
import me.toidicakhia.patches.locket.LocketCategories
import me.toidicakhia.patches.locket.locketMarkerPatch

private val customIconActivityPatch = patch {
    execute {
        document("AndroidManifest.xml").use { manifest ->
            manifest.getElementsByTagName("application").item(0).appendChild(
                manifest.createElement("activity").apply {
                    setAttribute("android:name", "me.toidicakhia.extension.locket.ui.LocketCustomIconActivity")
                    setAttribute("android:exported", "false")
                    setAttribute("android:theme", "@android:style/Theme.Material.Light.NoActionBar")
                })
        }
    }
}

@Suppress("unused")
val locketCustomAppIconPatch = locketMarkerPatch(
    name = "Custom app icon shortcut",
    description = "Choose an image in Locket Extra to create a home-screen shortcut with a custom icon.",
    category = LocketCategories.APPEARANCE,
    markMethod = "markCustomAppIconPatchApplied",
    default = false,
    extraDependencies = listOf(customIconActivityPatch),
)
