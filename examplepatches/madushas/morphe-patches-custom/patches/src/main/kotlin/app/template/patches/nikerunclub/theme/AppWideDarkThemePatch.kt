package app.template.patches.nikerunclub.theme

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.decode
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.NIKE_RUN_CLUB_COMPATIBILITY
import org.w3c.dom.Element



/**
 * Extends the dark theme to NRC's **View-based** screens.
 *
 * `Enable dark mode` forces `DefaultDesignManager.useDarkMode()`, which only the
 * **Compose** design providers consume — that is why, after that patch alone, the
 * settings lists render dark while the app shell (top bar, toolbar screens, launch
 * theme) stays light: every Activity declares `@style/AppTheme` (or a variant), and
 * `AppTheme` is a bare alias of `OneNikeLightTheme`:
 *
 *     <style name="AppTheme" parent="@style/OneNikeLightTheme" />
 *
 * Nike nevertheless ships a complete View-side dark theme — `OneNikeDarkTheme`
 * (MaterialComponents dark-based, full `Nike*Color` attr mapping to the One Nike
 * dark palette, `themeName=OneNikeDarkTheme`) — which is unreachable because the
 * remote `allowDarkMode` flag that would activate it is off in the shipping build.
 *
 * This patch makes the light alias BE the dark theme: every `<item>` of
 * `OneNikeDarkTheme` (and its parent) is copied into `OneNikeLightTheme`, so every
 * style that inherits it — `AppTheme`, all `AppTheme.*` variants,
 * `PreferenceScreenStyle`, `AhpLightTheme`, … — renders with Nike's own dark
 * palette. No bytecode anchors, no hardcoded color values: the patch fails closed
 * if either style is missing, and a future Nike build that reworks the theme
 * definitions fails loudly instead of half-applying.
 *
 * Known scope: screens themed by the separate MemberHome subsystem
 * (`Base.Theme.MemberHome*`) and the music player (`MusicApp`) do not inherit
 * `OneNikeLightTheme` and keep their own look.
 */
@Suppress("unused")
val nikeAppWideDarkThemePatch = patch(
    name = "Enable app-wide dark theme",
    description = "Extends Nike Run Club's dark theme to the View-based screens " +
        "(top bar, toolbars, settings shell) by pointing the light theme alias at " +
        "Nike's own shipped dark theme. Pairs with 'Enable dark mode', which covers " +
        "the Compose surface.",
    default = true,
) {
    compatibleWith(NIKE_RUN_CLUB_COMPATIBILITY)
    category("Theme")

    execute {
        document("res/values/styles.xml").use { doc ->
            // Decoded values XML uses BARE attribute names (name=, parent=) — unlike
            // AndroidManifest.xml, which keeps the android: prefix. Read both to be
            // decoder-agnostic.
            fun styleName(el: Element): String =
                el.getAttribute("name").ifBlank { el.getAttribute("android:name") }

            val styles = doc.getElementsByTagName("style")
            var dark: Element? = null
            var light: Element? = null
            for (i in 0 until styles.length) {
                val el = styles.item(i) as? Element ?: continue
                when (styleName(el)) {
                    "OneNikeDarkTheme" -> dark = el
                    "OneNikeLightTheme" -> light = el
                }
            }
            dark ?: throw PatchException("OneNikeDarkTheme style not found in styles.xml")
            light ?: throw PatchException("OneNikeLightTheme style not found in styles.xml")

            // Drop every item the light theme defines itself, then inherit the dark
            // body wholesale (attributes carry the whole One Nike dark palette).
            val lightItems = light.getElementsByTagName("item")
            var removed = 0
            while (lightItems.length > 0) {
                light.removeChild(lightItems.item(0))
                removed++
            }

            val darkItems = dark.getElementsByTagName("item")
            val darkCount = darkItems.length
            var copied = 0
            for (i in 0 until darkCount) {
                // Cloning does not detach the source node, so dark's live list keeps its
                // order — index the clone source, never item(0).
                val item = darkItems.item(i) as? Element ?: continue
                // KEEP the light theme's own identity string: Nike's design manager and
                // the obfuscated client config key on `themeName`, and a View theme that
                // claims OneNikeDarkTheme while the config still says light sends the
                // startup flow into a PlansActivity launch loop (device-proven: 12 stacked
                // PlansActivity records, then a silent process kill at ~40s).
                if (item.getAttribute("name").ifBlank { item.getAttribute("android:name") } == "themeName") {
                    continue
                }
                light.appendChild(item.cloneNode(true))
                copied++
            }

            // Restore the identity string the app's flow expects.
            val themeNameItem = doc.createElement("item")
            themeNameItem.setAttribute("name", "themeName")
            themeNameItem.textContent = "OneNikeLightTheme"
            light.appendChild(themeNameItem)

            val darkParent = dark.getAttribute("parent").ifBlank { dark.getAttribute("android:parent") }
                .takeIf { it.isNotBlank() }
                ?: throw PatchException("OneNikeDarkTheme has no parent attribute")
            light.setAttribute("parent", darkParent)

            println(
                "NRC app-wide dark theme: OneNikeLightTheme now renders OneNikeDarkTheme " +
                    "($removed light item(s) replaced by $copied dark item(s); themeName kept " +
                    "as OneNikeLightTheme)."
            )
        }
    }
}
