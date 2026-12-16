package dev.vtsal.blinkitlit.patches

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.SupportedAbi
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import org.w3c.dom.Element

private const val NS = "http://schemas.android.com/apk/res/android"
private val target = Compatibility(
    name = "Blinkit Lit", packageName = "com.grofers.customerapp.lit",
    apkFileType = ApkFileType.APK, appIconColor = 0xF8CB46,
    targets = listOf(AppTarget(version = "18.43.0",
        versionCodes = mapOf(SupportedAbi.ARM64_V8A to 280180430), isExperimental = false))
)
// All icon choices are made in the in-app gallery. Never recolor or replace
// official launcher resources at patch time.
@Suppress("unused")
val customAppIcon = patch(
    name = "Custom app icon (Lit)",
    description = "Choose a launcher icon in Patches Settings. Keeps the original icon by default.",
    default = true
) {
    compatibleWith(target)
    dependsOn(inAppIconPicker)
    execute {
        document("AndroidManifest.xml").use { markInstalled(it, "icon") }
    }
}

@Suppress("unused")
val themedAppIcon = patch(
    name = "Complete themed app icon support (Lit)",
    description = "Adds support for themed launcher icons.",
    default = true
) {
    compatibleWith(target)
    execute {
        document("AndroidManifest.xml").use { markInstalled(it, "themed_icon") }
        listOf("ic_launcher_hfs", "ic_launcher_hfs_round").forEach { name ->
            document("res/mipmap-anydpi-v26/$name.xml").use { doc ->
                val icon = doc.documentElement
                check(icon.tagName == "adaptive-icon")
                if (icon.getElementsByTagName("monochrome").length == 0) {
                    val mono = doc.createElement("monochrome")
                    mono.setAttributeNS(NS, "android:drawable", "@drawable/ic_launcher_monochrome")
                    icon.appendChild(mono)
                }
            }
        }
    }
}
