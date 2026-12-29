package hooman.morphe.patches.swiftkey.misc.branding

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import hooman.morphe.patches.swiftkey.swiftKeyCompatibility
import org.w3c.dom.Element
import java.io.File
import java.util.zip.ZipInputStream

private const val KEYBOARD_SERVICE = "com.touchtype.KeyboardService"

private val iconVariantOption = stringOption(
    key = "iconVariant",
    default = "auto",
    title = "Icon variant",
    description = "Icon style to apply: 'auto' (Beta badge for .beta packages, Release otherwise), 'release', or 'beta'.",
    required = true,
) { value ->
    value != null && value in setOf("auto", "release", "beta")
}

private val appNameOption = stringOption(
    key = "appName",
    default = "auto",
    title = "App name",
    description = "Launcher and keyboard picker name. Use 'auto' for 'SwiftKey Reborn' / 'SwiftKey Reborn Beta', or enter a custom name.",
    required = true,
) { value ->
    !value.isNullOrBlank()
}

private val rebornBrandingResourcesPatch = resourcePatch(
    description = "Replaces SwiftKey launcher icon and app label with SwiftKey Reborn branding.",
) {
    compatibleWith(swiftKeyCompatibility)

    execute {
        var pkg = ""
        val iconChoice = iconVariantOption.value ?: "auto"
        val nameChoice = appNameOption.value ?: "auto"

        document("AndroidManifest.xml").use { document ->
            val manifest = document.documentElement
            pkg = manifest.getAttribute("package")
            val isBeta = pkg.endsWith(".beta")
            val targetLabel = if (nameChoice == "auto") {
                if (isBeta) "SwiftKey Reborn Beta" else "SwiftKey Reborn"
            } else {
                nameChoice
            }

            val application = document.getElementsByTagName("application").item(0) as? Element
            val origAppLabel = application?.getAttribute("android:label") ?: ""
            if (application != null && (origAppLabel.startsWith("@") || origAppLabel.contains("Microsoft SwiftKey"))) {
                application.setAttribute("android:label", targetLabel)
            }

            val services = document.getElementsByTagName("service")
            for (i in 0 until services.length) {
                val svc = services.item(i) as Element
                if (svc.getAttribute("android:name") == KEYBOARD_SERVICE) {
                    val cur = svc.getAttribute("android:label")
                    if (cur.isEmpty() || cur.startsWith("@") || cur.contains("Microsoft SwiftKey")) {
                        svc.setAttribute("android:label", targetLabel)
                    }
                }
            }

            if (origAppLabel.startsWith("@")) {
                for (tag in listOf("activity", "activity-alias")) {
                    val nodes = document.getElementsByTagName(tag)
                    for (i in 0 until nodes.length) {
                        val el = nodes.item(i) as Element
                        if (el.getAttribute("android:label") == origAppLabel) {
                            el.setAttribute("android:label", targetLabel)
                        }
                    }
                }
            }
        }

        val variant = when (iconChoice) {
            "release", "beta" -> iconChoice
            else -> if (pkg.endsWith(".beta")) "beta" else "release"
        }

        // Remove stock launcher_icon.webp / .png across densities to prevent duplicate resource errors.
        val densities = listOf("mdpi", "hdpi", "xhdpi", "xxhdpi", "xxxhdpi")
        for (dpi in densities) {
            for (dirName in listOf("res/mipmap-$dpi", "res/mipmap-$dpi-v4")) {
                for (fileName in listOf("launcher_icon.webp", "launcher_icon.png")) {
                    val existing = get("$dirName/$fileName")
                    if (existing.exists()) {
                        existing.delete()
                    }
                }
            }
        }

        val cl = object {}.javaClass.classLoader
        val stream = cl.getResourceAsStream("swiftkey/reborn-icons.zip")
            ?: error("Missing bundled Reborn icons archive: swiftkey/reborn-icons.zip")
        val prefix = "$variant/"
        ZipInputStream(stream).use { zip ->
            var entry = zip.nextEntry
            while (entry != null) {
                val name = entry.name
                if (!entry.isDirectory && name.startsWith(prefix)) {
                    val rel = name.removePrefix(prefix)
                    val outFile: File = get("res/$rel")
                    outFile.parentFile?.mkdirs()
                    outFile.outputStream().use { out -> zip.copyTo(out) }
                }
                zip.closeEntry()
                entry = zip.nextEntry
            }
        }

        val bgDrawable = get("res/drawable/reborn_icon_bg.xml")
        bgDrawable.parentFile?.mkdirs()
        bgDrawable.writeText(
            """
            <?xml version="1.0" encoding="utf-8"?>
            <shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="rectangle">
                <solid android:color="#F4F8FF" />
            </shape>
            """.trimIndent() + "\n",
        )

        val adaptiveXml = """
            <?xml version="1.0" encoding="utf-8"?>
            <adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">
                <background android:drawable="@drawable/reborn_icon_bg" />
                <foreground android:drawable="@mipmap/reborn_icon_foreground" />
            </adaptive-icon>
        """.trimIndent() + "\n"

        val launcherXml = get("res/mipmap-anydpi-v26/launcher_icon.xml")
        launcherXml.parentFile?.mkdirs()
        launcherXml.writeText(adaptiveXml)
    }
}

@Suppress("unused")
val swiftKeyRebornBrandingPatch = bytecodePatch(
    name = "SwiftKey Reborn branding",
    description = "Replaces the app icon and launcher/keyboard name with SwiftKey Reborn (automatically applies the Beta badge icon for SwiftKey Beta).",
    default = true,
) {
    compatibleWith(swiftKeyCompatibility)
    iconVariantOption()
    appNameOption()
    dependsOn(rebornBrandingResourcesPatch)
    execute {}
}
