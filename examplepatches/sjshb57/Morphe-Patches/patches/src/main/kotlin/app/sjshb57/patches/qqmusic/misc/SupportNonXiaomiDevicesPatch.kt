package app.sjshb57.patches.qqmusic.misc

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.sjshb57.patches.shared.compat.AppCompatibilities

@Suppress("unused")
val supportNonXiaomiDevicesPatch = patch(
    name = "Support Non-Xiaomi Devices",
    description = "Makes the Xiaomi Cloud system library optional to allow installation on non-Xiaomi devices.",
    default = true
) {
    compatibleWith(AppCompatibilities.MI_MUSIC)
    category("Misc")

    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            manifest.root.children("application").single()
                .children("uses-library")
                .filter { it.attribute("android:name") == "micloud-sdk" }
                .forEach { it.setAttribute("android:required", "false") }
        }
    }
}
