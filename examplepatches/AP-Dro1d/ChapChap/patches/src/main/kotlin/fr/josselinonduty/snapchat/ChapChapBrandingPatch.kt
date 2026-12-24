package fr.josselinonduty.snapchat

import app.morphe.patcher.patch.ResourcePatchContext
import app.morphe.patcher.patch.resourceXml
import java.io.File
import java.util.Base64

private const val CHAPCHAP_ICON_NAME = "ic_chapchap_app"

private fun ResourcePatchContext.writeBrandingText(path: String, text: String) {
    get(path, false).apply {
        parentFile?.mkdirs()
        writeText(text)
    }
}

private fun ResourcePatchContext.writeBrandingBytes(path: String, bytes: ByteArray) {
    get(path, false).apply {
        parentFile?.mkdirs()
        writeBytes(bytes)
    }
}

private fun ResourcePatchContext.addBrandingColor(name: String, color: String) {
    val colors = get("res/values/colors.xml", false)
    if (!colors.exists()) {
        colors.apply {
            parentFile?.mkdirs()
            writeText("<?xml version=\"1.0\" encoding=\"utf-8\"?>\n<resources>\n</resources>\n")
        }
    }
    document("res/values/colors.xml").use { doc ->
        val existing = doc.getElementsByTagName("color")
        for (i in 0 until existing.length) {
            val el = existing.item(i) as org.w3c.dom.Element
            if (el.getAttribute("name") == name) {
                el.textContent = color
                return@use
            }
        }
        val element = doc.createElement("color")
        element.setAttribute("name", name)
        element.textContent = color
        doc.documentElement.appendChild(element)
    }
}

/**
 * ChapChap branding: replaces the patched app's launcher icon with the ChapChap yellow ghost icon
 * and injects runtime PNG assets (login logo replacement + linear mark for the login button).
 */
val chapchapBrandingPatch = snapResourcePatch(
    name = "ChapChap branding",
    description = "Safe: Replaces Snapchat launcher icon with the ChapChap yellow ghost icon and injects login branding assets",
    default = true,
) {
    execute {
        // Ensure resource workspace is decoded/bookkept before adding new files.
        resourceXml("AndroidManifest.xml").use { }

        val appIcon = Base64.getDecoder().decode(ChapChapBrandingAssets.APP_ICON_B64)
        val loginLogo = Base64.getDecoder().decode(ChapChapBrandingAssets.LOGIN_LOGO_B64)
        val loginMark = Base64.getDecoder().decode(ChapChapBrandingAssets.LOGIN_MARK_B64)

        writeBrandingBytes("res/drawable-nodpi/chapchap_app_icon.png", appIcon)
        addBrandingColor("chapchap_icon_bg", "#FFFC00")
        writeBrandingText(
            "res/drawable-anydpi-v26/chapchap_app_icon_foreground.xml",
            "<?xml version=\"1.0\" encoding=\"utf-8\"?>\n<bitmap xmlns:android=\"http://schemas.android.com/apk/res/android\" android:src=\"@drawable/chapchap_app_icon\" android:gravity=\"fill\" />\n",
        )
        writeBrandingText(
            "res/mipmap-anydpi/$CHAPCHAP_ICON_NAME.xml",
            "<?xml version=\"1.0\" encoding=\"utf-8\"?>\n<bitmap xmlns:android=\"http://schemas.android.com/apk/res/android\" android:src=\"@drawable/chapchap_app_icon\" android:gravity=\"fill\" />\n",
        )
        writeBrandingText(
            "res/mipmap-anydpi-v26/$CHAPCHAP_ICON_NAME.xml",
            "<?xml version=\"1.0\" encoding=\"utf-8\"?>\n<adaptive-icon xmlns:android=\"http://schemas.android.com/apk/res/android\">\n" +
                "    <background android:drawable=\"@color/chapchap_icon_bg\" />\n" +
                "    <foreground android:drawable=\"@drawable/chapchap_app_icon_foreground\" />\n" +
                "</adaptive-icon>\n",
        )

        document("AndroidManifest.xml").use { doc ->
            val app = doc.getElementsByTagName("application").item(0) as org.w3c.dom.Element
            app.setAttribute("android:icon", "@mipmap/$CHAPCHAP_ICON_NAME")
            app.setAttribute("android:roundIcon", "@mipmap/$CHAPCHAP_ICON_NAME")
            // Snapchat's launcher activities are <activity-alias> entries (BlackPantherAlias,
            // ChromeDripAlias, seasonal aliases...) that each override android:icon with a stock
            // Snapchat mipmap. Android 12+ derives the system splash-screen icon from the launched
            // activity's icon, so the aliases must point at the ChapChap icon too or the boot screen
            // shows the Snapchat ghost regardless of windowBackground.
            var aliasCount = 0
            val aliases = doc.getElementsByTagName("activity-alias")
            for (i in 0 until aliases.length) {
                val alias = aliases.item(i) as org.w3c.dom.Element
                alias.setAttribute("android:icon", "@mipmap/$CHAPCHAP_ICON_NAME")
                alias.setAttribute("android:roundIcon", "@mipmap/$CHAPCHAP_ICON_NAME")
                aliasCount++
            }
            println("ChapChapBranding: launcher alias icons -> $CHAPCHAP_ICON_NAME count=$aliasCount")
        }

        // Runtime-drawn login assets go into the APK root workspace assets/ (same path the Valdi host asset uses).
        val coderField = ResourcePatchContext::class.java.getDeclaredField("resourceCoder")
        coderField.isAccessible = true
        val coder = coderField.get(this)
        val rootField = coder.javaClass.getDeclaredField("otherResourcesRootDirectory")
        rootField.isAccessible = true
        val otherRoot = rootField.get(coder) as File
        val assets = File(otherRoot, "assets")
        assets.mkdirs()
        File(assets, "chapchap_app_icon.png").writeBytes(appIcon)
        File(assets, "chapchap_login_logo.png").writeBytes(loginLogo)
        File(assets, "chapchap_login_mark.png").writeBytes(loginMark)
        println("ChapChapBranding: icon=${appIcon.size}B loginLogo=${loginLogo.size}B loginMark=${loginMark.size}B -> $otherRoot")

        // Official boot screen: replace the theme's windowBackground drawable (0x7f080af4) with our splash PNG
        // when that resource exists in this Snapchat build (14.37.0.56). Older 14.33 builds keep their stock drawable.
        var hasSplashResource = false
        try {
            document("res/values/public.xml").use { pub ->
                val entries = pub.getElementsByTagName("public")
                for (i in 0 until entries.length) {
                    val el = entries.item(i) as org.w3c.dom.Element
                    if (el.getAttribute("type") == "drawable" && el.getAttribute("id") == "0x7f080af4") {
                        hasSplashResource = true
                        break
                    }
                }
            }
        } catch (t: Throwable) {
            println("ChapChapBranding: splash resource lookup failed: " + t)
        }
        if (hasSplashResource) {
            val splashBg = Base64.getDecoder().decode(ChapChapSplashAsset.SPLASH_BG_B64)
            writeBrandingBytes("res/drawable/drawable_0x7f080af4.png", splashBg)
            println("ChapChapBranding: boot splash windowBackground drawable_0x7f080af4 replaced (" + splashBg.size + "B)")
        } else {
            println("ChapChapBranding: boot splash drawable_0x7f080af4 not in this build; skipped")
        }
    }
}
