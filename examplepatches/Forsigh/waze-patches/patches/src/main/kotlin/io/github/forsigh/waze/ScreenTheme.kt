package io.github.forsigh.waze

import app.morphe.patcher.patch.ResourcePatchContext
import org.w3c.dom.Element

private const val SCREEN_STYLE = "Forsigh.Screen"

/**
 * The theme of the full-screen pages the patches add (Forsigh settings, driving assistant, stops).
 *
 * Waze decides it is in the background as soon as none of its own activities is started, and its
 * native layer then closes the app after its background timeout (`POWER_BACKGROUND_TIMEOUT_MS`).
 * Our pages are plain activities, so with an opaque theme they stop `MainActivity` and Waze closed
 * itself while someone was reading the settings. A translucent window keeps `MainActivity` started
 * underneath, so Waze stays in the foreground; the page still draws the theme's opaque background,
 * so nothing changes on screen.
 *
 * Returns the reference to put in `android:theme`. Safe to call from several patches.
 */
internal fun ResourcePatchContext.screenTheme(): String {
    val styles = document("res/values/styles.xml")
    styles.use {
        val root = styles.documentElement
        val existing = root.getElementsByTagName("style")
        for (i in 0 until existing.length) {
            if ((existing.item(i) as Element).getAttribute("name") == SCREEN_STYLE) return "@style/$SCREEN_STYLE"
        }
        root.appendChild(styles.createElement("style").apply {
            setAttribute("name", SCREEN_STYLE)
            setAttribute("parent", "@android:style/Theme.DeviceDefault.NoActionBar")
            appendChild(styles.createElement("item").apply {
                setAttribute("name", "android:windowIsTranslucent")
                textContent = "true"
            })
        })
    }
    return "@style/$SCREEN_STYLE"
}
