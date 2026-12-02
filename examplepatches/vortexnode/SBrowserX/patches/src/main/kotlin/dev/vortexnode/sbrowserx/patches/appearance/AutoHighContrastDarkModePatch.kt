package dev.vortexnode.sbrowserx.patches.appearance

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import dev.vortexnode.sbrowserx.patches.core.sbrowserXCorePatch
import dev.vortexnode.sbrowserx.shared.Constants.COMPATIBILITY_SBROWSER
import dev.vortexnode.sbrowserx.shared.findMethodOrThrow
import org.w3c.dom.Document
import org.w3c.dom.Element

private const val DARK_MODE_UTILS_CLASS =
    "Lcom/sec/android/app/sbrowser/common/device/DarkModeUtils;"

private fun createAutoHcSwitch(doc: Document): Element {
    val el = doc.createElement("com.sec.android.app.sbrowser.common.settings.SwitchPreferenceCustom")
    el.setAttribute("android:key", "sbrowserx_auto_high_contrast_dark")
    el.setAttribute("android:title", "Auto high contrast in dark mode")
    el.setAttribute("android:summary", "Automatically enable high contrast in dark mode and turn it off in light mode")
    el.setAttribute("android:defaultValue", "false")
    return el
}

internal val autoHighContrastDarkModeResourcePatch = resourcePatch {
    compatibleWith(COMPATIBILITY_SBROWSER)

    execute {
        document("res/xml/display_preferences.xml").use { xml ->
            val screen = xml.documentElement ?: error("Missing PreferenceScreen in display_preferences.xml")
            val autoHcSwitch = createAutoHcSwitch(xml)
            var inserted = false
            val nodes = screen.getElementsByTagName("com.sec.android.app.sbrowser.common.settings.KeyEventSwitchPreferenceCustom")
            for (i in 0 until nodes.length) {
                val item = nodes.item(i) as? Element ?: continue
                if (item.getAttribute("android:key") == "pref_high_contrast_mode") {
                    val parentCat = item.parentNode
                    if (parentCat != null) {
                        // Insert right after pref_high_contrast_mode inside the SAME PreferenceCategory card
                        parentCat.insertBefore(autoHcSwitch, item.nextSibling)
                        inserted = true
                        break
                    }
                }
            }
            if (!inserted) {
                screen.appendChild(autoHcSwitch)
            }
        }
    }
}

@Suppress("unused")
val autoHighContrastDarkModePatch = bytecodePatch(
    name = "Dark Mode: Auto High Contrast",
    description = "Adds an optional toggle under High contrast mode to automatically enable High Contrast when Dark Mode is active and turn it off in Light Mode.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_SBROWSER)
    dependsOn(sbrowserXCorePatch, autoHighContrastDarkModeResourcePatch)

    execute {
        findMethodOrThrow(
            classType = DARK_MODE_UTILS_CLASS,
            methodName = "setDefaultNightModeIfNeeded",
            parameterTypes = emptyList(),
            returnType = "V",
        ).addInstructions(
            0,
            """
                invoke-static {p0}, Ldev/vortexnode/sbrowserx/extension/SBrowserXHooks;->syncAutoHighContrastWithDarkMode(Ljava/lang/Object;)V
            """.trimIndent(),
        )
    }
}
