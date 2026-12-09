package dev.vtsal.blinkit.patches

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.SupportedAbi
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import org.w3c.dom.Element

private const val NS = "http://schemas.android.com/apk/res/android"
private val target = Compatibility(
    name = "Blinkit", packageName = "com.grofers.customerapp",
    apkFileType = ApkFileType.APKM, appIconColor = 0xF8CB46,
    targets = listOf(AppTarget(version = "18.44.0",
        versionCodes = mapOf(SupportedAbi.ARM64_V8A to 280180440), isExperimental = false))
)
private val hex = Regex("#[0-9a-fA-F]{6}")

@Suppress("unused")
val customAppIcon = patch(
    name = "Custom app icon",
    description = "Choose a seasonal launcher icon or customize its colors.",
    default = false
) {
    compatibleWith(target)
    val iconStyle by stringOption(key = "iconStyle", default = "custom", title = "Icon style", required = true,
        values = mapOf("Custom colors" to "custom", "Original" to "original", "HFS" to "hfs", "Diwali" to "diwali"))
    val background by stringOption(key = "background", default = "#151515", title = "Custom background (hex)", required = true,
        validator = { it != null && hex.matches(it) })
    val foreground by stringOption(key = "foreground", default = "#F8CB46", title = "Custom logo color (hex)", required = true,
        validator = { it != null && hex.matches(it) })
    execute {
        document("AndroidManifest.xml").use { markInstalled(it, "icon") }
        val style = checkNotNull(iconStyle)
        check(style in setOf("custom", "original", "hfs", "diwali"))
        if (style == "custom") {
            listOf("background" to checkNotNull(background), "foreground" to checkNotNull(foreground)).forEach { (part, color) ->
                check(hex.matches(color))
                document("res/drawable/ic_launcher_$part.xml").use { doc ->
                    check(doc.documentElement.tagName == "vector")
                    val paths = doc.getElementsByTagName("path")
                    check(paths.length > 0)
                    (0 until paths.length).forEach { i ->
                        val p = paths.item(i) as Element
                        if (p.hasAttributeNS(NS, "fillColor")) p.setAttributeNS(NS, "android:fillColor", color)
                    }
                }
            }
        }
        val suffix = when (style) { "hfs" -> "_hfs"; "diwali" -> "_diwali"; else -> "" }
        document("AndroidManifest.xml").use { manifest ->
            val apps = manifest.getElementsByTagName("application")
            check(apps.length == 1)
            val app = apps.item(0) as Element
            val expected = setOf("com.grofers.customerapp.DEFAULT", "com.grofers.customerapp.HFS", "com.grofers.customerapp.DIWALI")
            val aliases = app.getElementsByTagName("activity-alias")
            val launchers = (0 until aliases.length).map { aliases.item(it) as Element }
                .filter { it.getAttributeNS(NS, "name") in expected }
            check(launchers.map { it.getAttributeNS(NS, "name") }.toSet() == expected)
            (listOf(app) + launchers).forEach {
                it.setAttributeNS(NS, "android:icon", "@mipmap/ic_launcher$suffix")
                it.setAttributeNS(NS, "android:roundIcon", "@mipmap/ic_launcher${suffix}_round")
            }
        }
    }
}

@Suppress("unused")
val themedAppIcon = patch(
    name = "Complete themed app icon support",
    description = "Adds missing monochrome icon layers for supported themed launchers.",
    default = false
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
