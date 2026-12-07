package app.morphe.patches.yahoofantasy.misc.settings

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.string
import app.morphe.patches.yahoofantasy.misc.extension.sharedExtensionPatch
import app.morphe.patches.yahoofantasy.shared.Constants.COMPATIBILITY_YAHOO_FANTASY
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import org.w3c.dom.Element

private const val SETTINGS_ACTIVITY = "app.morphe.extension.yahoofantasy.settings.MorpheSettingsActivity"
private const val SETTINGS_THEME = "Morphe.YahooFantasy.Settings"
private const val SETTINGS_ROW_HOOK = "Lapp/morphe/extension/yahoofantasy/settings/SettingsRowHook;"

/**
 * The Settings screen presenter's method that builds the list of rows. It is followed by a call
 * that shows the list.
 */
internal object SettingsListFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(),
    filters = listOf(
        string("account-switcher"),
        string("profile_sidebar_onboarding_tooltip_seen"),
    ),
)

private val settingsResourcePatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { document ->
            val application = document.getElementsByTagName("application").item(0) as Element
            application.appendChild(document.createElement("activity").apply {
                setAttribute("android:name", SETTINGS_ACTIVITY)
                setAttribute("android:exported", "false")
                setAttribute("android:theme", "@style/$SETTINGS_THEME")
            })
        }

        // The activity draws its own app bar.
        document("res/values/styles.xml").use { document ->
            val resources = document.getElementsByTagName("resources").item(0) as Element
            val style = document.createElement("style").apply {
                setAttribute("name", SETTINGS_THEME)
                setAttribute("parent", "@android:style/Theme.DeviceDefault.DayNight")
            }
            mapOf(
                "android:windowActionBar" to "false",
                "android:windowNoTitle" to "true",
                // The app's purple, for the switches and the category titles.
                "android:colorAccent" to "#7D2EFF",
                "android:colorControlActivated" to "#7D2EFF",
            ).forEach { (name, value) ->
                style.appendChild(document.createElement("item").apply {
                    setAttribute("name", name)
                    textContent = value
                })
            }
            resources.appendChild(style)
        }
    }
}

val settingsPatch = bytecodePatch(
    description = "Adds Morphe settings to the app's Settings screen.",
) {
    compatibleWith(COMPATIBILITY_YAHOO_FANTASY)

    dependsOn(sharedExtensionPatch, settingsResourcePatch)

    execute {
        SettingsListFingerprint.method.apply {
            // The class of the plain rows, found from a row's constructor: (String title, Runnable onClick).
            val rowClass = instructions.firstNotNullOf { instruction ->
                ((instruction as? ReferenceInstruction)?.reference as? MethodReference)?.takeIf { ref ->
                    ref.name == "<init>" &&
                        ref.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;", "Ljava/lang/Runnable;")
                }?.definingClass
            }.let { it.substring(1, it.length - 1).replace('/', '.') }

            mutableClassDefBy(SETTINGS_ROW_HOOK).methods.first { it.name == "rowClass" }.apply {
                val index = instructions.indexOfFirst { it.opcode == Opcode.CONST_STRING }
                val register = getInstruction<OneRegisterInstruction>(index).registerA
                replaceInstruction(index, "const-string v$register, \"$rowClass\"")
            }

            // Add the row after the list is built, before the method returns.
            val returnIndex = instructions.indexOfLast { it.opcode == Opcode.RETURN_VOID }
            addInstructions(
                returnIndex,
                "invoke-static/range { p0 .. p0 }, $SETTINGS_ROW_HOOK->addMorpheRow(Ljava/lang/Object;)V"
            )
        }
    }
}
