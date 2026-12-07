package app.morphe.patches.mfp.misc.settings

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patches.all.misc.resources.addAppResources
import app.morphe.patches.all.misc.resources.addResourcesPatch
import app.morphe.patches.all.misc.resources.setAddResourceLocale
import app.morphe.patches.mfp.misc.extension.sharedExtensionPatch
import app.morphe.patches.mfp.misc.signin.signInOptionsPatch
import app.morphe.patches.mfp.shared.Constants.COMPATIBILITY_MFP
import app.morphe.patches.mfp.shared.Constants.LOCALES_MFP
import app.morphe.util.ResourceGroup
import app.morphe.util.copyResources
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import org.w3c.dom.Element

internal const val SETTINGS_ACTIVITY =
    "app.morphe.extension.mfp.settings.MorpheSettingsActivity"

private const val SETTINGS_THEME = "Morphe.MFP.Settings"
private const val SETTINGS_ACCENT_COLOR = "#FF0066FF"

private const val MORE_MENU_HOOK =
    "Lapp/morphe/extension/mfp/settings/MoreMenuHook;"

/**
 * Declares the Morphe settings activity, and relabels the debug-only
 * More menu item that is reused as the Morphe settings entry.
 */
private val settingsResourcePatch = resourcePatch {
    execute {
        copyResources(
            "settings",
            ResourceGroup("drawable",
                "morphe_ic_dialog_alert.xml",
                "morphe_settings_custom_checkmark.xml",
                "morphe_settings_custom_checkmark_bold.xml",
            ),
            ResourceGroup("layout",
                "morphe_custom_list_item_checked.xml"
            )
        )

        document("AndroidManifest.xml").use { document ->
            val application = document.getElementsByTagName("application").item(0) as Element

            val activity = document.createElement("activity").apply {
                setAttribute("android:name", SETTINGS_ACTIVITY)
                setAttribute("android:label", "@string/morphe_mfp_settings_label")
                setAttribute("android:exported", "false")
                setAttribute("android:theme", "@style/$SETTINGS_THEME")
            }

            application.appendChild(activity)
        }

        // Settings theme with a bright blue accent, so switches that are on stand out.
        document("res/values/styles.xml").use { document ->
            val resources = document.getElementsByTagName("resources").item(0) as Element
            val style = document.createElement("style").apply {
                setAttribute("name", SETTINGS_THEME)
                setAttribute("parent", "@android:style/Theme.DeviceDefault.DayNight")
            }
            mapOf(
                "android:colorAccent" to SETTINGS_ACCENT_COLOR,
                "android:colorControlActivated" to SETTINGS_ACCENT_COLOR,
                // The activity draws its own app bar.
                "android:windowActionBar" to "false",
                "android:windowNoTitle" to "true",
            ).forEach { (name, value) ->
                style.appendChild(document.createElement("item").apply {
                    setAttribute("name", name)
                    textContent = value
                })
            }
            resources.appendChild(style)
        }

        // The reused More menu item is titled with this string.
        document("res/values/strings.xml").use { document ->
            val strings = document.getElementsByTagName("string")
            for (i in 0 until strings.length) {
                val string = strings.item(i) as Element
                if (string.getAttribute("name") == "advanced_debugging") {
                    string.textContent = "Morphe settings"
                }
            }
        }
    }
}

val settingsPatch = bytecodePatch(
    description = "Adds Morphe settings to the More menu."
) {
    compatibleWith(COMPATIBILITY_MFP)

    dependsOn(
        sharedExtensionPatch,
        signInOptionsPatch,
        addResourcesPatch,
        settingsResourcePatch,
    )

    execute {
        setAddResourceLocale(LOCALES_MFP)
        addAppResources("shared")
        addAppResources("mfp")

        // Add the Morphe item after HELP, the last item in the More menu.
        MoreMenuItemsFingerprint.let {
            it.method.apply {
                // sget-object HELP, then invoke-interface { list, item }, List.add()
                val addIndex = it.instructionMatches.first().index + 1
                val listRegister = getInstruction<FiveRegisterInstruction>(addIndex).registerC

                addInstruction(
                    addIndex + 2,
                    "invoke-static { v$listRegister }, $MORE_MENU_HOOK->addMorpheItem(Ljava/util/List;)V"
                )
            }
        }

        // Open Morphe settings when the item is clicked.
        MoreMenuItemClickFingerprint.method.addInstructionsWithLabels(
            0,
            """
                invoke-static { p1, p2 }, $MORE_MENU_HOOK->onItemClick(Ljava/lang/Enum;Landroid/content/Context;)Z
                move-result v0
                if-eqz v0, :original
                return-void
                :original
                nop
            """
        )
    }
}
