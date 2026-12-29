package dev.materialtidal.patches.tidal.theme.materialyou

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.resourceFile
import org.w3c.dom.Document
import org.w3c.dom.Element

/**
 * Shared option handoff so [dev.materialtidal.patches.tidal.theme.systemtheme.systemThemeModePatch]
 * can preserve the selected AMOLED pure-black preference when updating Light/System splash colors.
 */
internal var lastAmoledPureBlackOption: Boolean = false

/**
 * Updates cold-start splash screen resources (`AppTheme.Launcher`, `ic_tidal_logo_splash.xml`,
 * `splash_screen.xml`, `launcher_activity_view.xml`, `values/colors.xml`, and
 * `values-night/colors.xml`) using Android 12+ Material You Monet system colors matching the
 * configured Light / Dark / System / AMOLED theme mode.
 */
internal fun applyMaterialYouSplashResources(
    amoledPureBlack: Boolean,
    themeMode: String,
) {
    val darkBg = if (amoledPureBlack) "@android:color/black" else "@android:color/system_neutral1_900"
    val darkIcon = "@android:color/system_accent1_200"
    val lightBg = "@android:color/system_neutral1_10"
    val lightIcon = "@android:color/system_accent1_600"

    val (dayBg, dayIcon, nightBg, nightIcon) = when (themeMode) {
        "light" -> SplashColors(lightBg, lightIcon, lightBg, lightIcon)
        "dark" -> SplashColors(darkBg, darkIcon, darkBg, darkIcon)
        else -> SplashColors(lightBg, lightIcon, darkBg, darkIcon) // "system"
    }

    upsertSplashColors("res/values/colors.xml", dayBg, dayIcon)
    upsertSplashColors("res/values-night/colors.xml", nightBg, nightIcon)

    val androidNs = "http://schemas.android.com/apk/res/android"

    // 1. Update AppTheme.Launcher windowSplashScreenBackground -> @color/mt_splash_bg
    document("res/values/styles.xml").use { doc ->
        val styles = doc.getElementsByTagName("style")
        var launcherStyle: Element? = null
        for (i in 0 until styles.length) {
            val el = styles.item(i) as? Element ?: continue
            if (el.getAttribute("name") == "AppTheme.Launcher") {
                launcherStyle = el
                break
            }
        }
        val target = launcherStyle
            ?: throw PatchException("Could not find style/AppTheme.Launcher in res/values/styles.xml")

        setStyleItem(doc, target, "windowSplashScreenBackground", "@color/mt_splash_bg")
        setStyleItem(doc, target, "android:windowSplashScreenBackground", "@color/mt_splash_bg")
        setStyleItem(doc, target, "windowSplashScreenAnimatedIcon", "@drawable/ic_tidal_logo_splash")
        setStyleItem(doc, target, "android:windowSplashScreenAnimatedIcon", "@drawable/ic_tidal_logo_splash")
    }

    // 2. Tint splash logo vector path -> @color/mt_splash_icon
    document("res/drawable/ic_tidal_logo_splash.xml").use { doc ->
        val paths = doc.getElementsByTagName("path")
        for (i in 0 until paths.length) {
            val p = paths.item(i) as? Element ?: continue
            p.setAttributeNS(androidNs, "android:fillColor", "@color/mt_splash_icon")
        }
    }

    // 3. Update legacy splash_screen layer-list background item -> @color/mt_splash_bg
    val splashDrawable = resourceFile("res/drawable-v23/splash_screen.xml", copy = false)
    if (splashDrawable.isFile) {
        document("res/drawable-v23/splash_screen.xml").use { doc ->
            val items = doc.getElementsByTagName("item")
            if (items.length > 0) {
                val first = items.item(0) as? Element
                first?.setAttributeNS(androidNs, "android:drawable", "@color/mt_splash_bg")
            }
        }
    }

    // 4. Update launcher_activity_view root FrameLayout background -> @color/mt_splash_bg
    val launcherLayout = resourceFile("res/layout/launcher_activity_view.xml", copy = false)
    if (launcherLayout.isFile) {
        document("res/layout/launcher_activity_view.xml").use { doc ->
            doc.documentElement?.setAttributeNS(androidNs, "android:background", "@color/mt_splash_bg")
        }
    }
}

private data class SplashColors(
    val dayBg: String,
    val dayIcon: String,
    val nightBg: String,
    val nightIcon: String,
)

private fun upsertSplashColors(
    path: String,
    bgRef: String,
    iconRef: String,
) {
    val file = resourceFile(path, copy = false)
    if (!file.isFile) {
        file.parentFile?.mkdirs()
        file.writeText(
            """
            <?xml version="1.0" encoding="utf-8"?>
            <resources>
                <color name="mt_splash_bg">$bgRef</color>
                <color name="mt_splash_icon">$iconRef</color>
            </resources>
            """.trimIndent() + "\n",
            Charsets.UTF_8,
        )
        return
    }
    document(path).use { doc ->
        val root = doc.documentElement
            ?: throw PatchException("Missing root <resources> in $path")
        setColorItem(doc, root, "mt_splash_bg", bgRef)
        setColorItem(doc, root, "mt_splash_icon", iconRef)
    }
}

private fun setColorItem(doc: Document, root: Element, name: String, value: String) {
    val colors = root.getElementsByTagName("color")
    for (i in 0 until colors.length) {
        val el = colors.item(i) as? Element ?: continue
        if (el.getAttribute("name") == name) {
            el.textContent = value
            return
        }
    }
    val el = doc.createElement("color")
    el.setAttribute("name", name)
    el.textContent = value
    root.appendChild(el)
}

private fun setStyleItem(doc: Document, styleEl: Element, name: String, value: String) {
    val items = styleEl.getElementsByTagName("item")
    for (i in 0 until items.length) {
        val el = items.item(i) as? Element ?: continue
        if (el.getAttribute("name") == name) {
            el.textContent = value
            return
        }
    }
    val el = doc.createElement("item")
    el.setAttribute("name", name)
    el.textContent = value
    styleEl.appendChild(el)
}
