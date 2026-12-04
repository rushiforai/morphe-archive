package app.smartlife.patches.smartlife.layout.navigation

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.smartlife.patches.smartlife.misc.fix.signature.spoofSignaturePatch
import app.smartlife.patches.smartlife.shared.Constants.COMPATIBILITY_SMARTLIFE
import app.smartlife.patches.smartlife.shared.localRegisterCount
import app.smartlife.patches.smartlife.shared.logInfo
import app.smartlife.patches.smartlife.shared.logWarning
import app.smartlife.patches.smartlife.shared.matchAllLogged
import app.smartlife.patches.smartlife.shared.settings.PATCH_LIQUID_GLASS
import app.smartlife.patches.smartlife.shared.settings.appliedPatchesPatch
import app.smartlife.patches.smartlife.shared.settings.markPatchApplied
import app.smartlife.patches.smartlife.shared.signature
import org.w3c.dom.Element

/** The home tab layout: ThingFragmentTabHost > FrameLayout > [tabcontent, divider, TabWidget]. */
private const val TAB_LAYOUT = "res/layout/appshell_activity_multi_page_ex.xml"
private const val TAB_CONTENT_ID = "@android:id/tabcontent"
private const val BACKDROP_LAYOUT = "app.smartlife.extension.glass.GlassBackdropLayout"

private const val LIQUID_GLASS = "Lapp/smartlife/extension/glass/LiquidGlass;"

/**
 * Keeps the home theme engine off the views the glass bar manages. Otherwise it puts the bar's
 * height, background and the tab content's bottom margin back on every pre-draw, and the glass
 * layout ends up fighting it (labels cut off, pages stopping above the bar).
 *
 * Optional: if an app version no longer has this method, the hook is skipped with a warning
 * instead of failing the patch. The glass layout still sets the margin back on every layout
 * pass, and pauses for a moment if the theme engine keeps undoing it.
 */
private val liquidGlassThemePatch = bytecodePatch {
    execute {
        val matches = matchAllLogged(HomeThemeApplyFingerprint, "Home theme registration", expectUnique = true)
        if (matches.isEmpty()) {
            logWarning(
                "Liquid glass navigation bar: HomeThemeService.applyTheme not found (app version may " +
                    "differ); the home theme may reset the bar's height and the page margin",
            )
            return@execute
        }
        for (match in matches) {
            val method = match.method
            if (localRegisterCount(method) < 1) {
                logWarning("Liquid glass navigation bar: no free register in ${method.signature}; theme hook skipped")
                continue
            }
            method.addInstructionsWithLabels(
                0,
                """
                    invoke-static { p1, p2 }, $LIQUID_GLASS->skipTheme(Landroid/view/View;Ljava/lang/String;)Z
                    move-result v0
                    if-eqz v0, :apply_theme
                    return-void
                    :apply_theme
                    nop
                """,
            )
            logInfo("Home theme registration hooked: ${method.signature}")
        }
    }
}

@Suppress("unused")
val liquidGlassNavigationBarPatch = resourcePatch(
    name = "Liquid glass navigation bar",
    description = "Turns the bottom navigation bar into a floating glass capsule with an animated " +
        "selection lens that you can drag between tabs. The screen behind it is refracted on " +
        "Android 13 and newer; older versions get a translucent capsule. It can be switched off " +
        "in the in-app \"SmartLife Patches\" settings screen.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SMARTLIFE)

    // Provides the extension (GlassBackdropLayout and the settings) and the app context.
    dependsOn(spoofSignaturePatch, liquidGlassThemePatch, appliedPatchesPatch)

    execute {
        if (!get(TAB_LAYOUT).exists()) {
            logWarning("Liquid glass navigation bar: $TAB_LAYOUT not found (app version may differ); skipped")
            return@execute
        }
        var replaced = false
        document(TAB_LAYOUT).use { document ->
            val elements = document.getElementsByTagName("*")
            for (index in 0 until elements.length) {
                val element = elements.item(index) as? Element ?: continue
                if (element.getAttribute("android:id") != TAB_CONTENT_ID) continue
                if (element.tagName != "FrameLayout") {
                    logWarning("Liquid glass navigation bar: tab content is a ${element.tagName}, not a FrameLayout; skipped")
                    return@use
                }
                // The app keeps finding it by @android:id/tabcontent, and the replacement is a
                // FrameLayout, so TabHost.setup() and the fragment transactions are unchanged.
                document.renameNode(element, element.namespaceURI, BACKDROP_LAYOUT)
                replaced = true
                break
            }
        }
        if (replaced) {
            logInfo("Liquid glass navigation bar: tab content in $TAB_LAYOUT replaced with $BACKDROP_LAYOUT")
            markPatchApplied(PATCH_LIQUID_GLASS)
        } else {
            logWarning("Liquid glass navigation bar: no $TAB_CONTENT_ID in $TAB_LAYOUT; skipped")
        }
    }
}
