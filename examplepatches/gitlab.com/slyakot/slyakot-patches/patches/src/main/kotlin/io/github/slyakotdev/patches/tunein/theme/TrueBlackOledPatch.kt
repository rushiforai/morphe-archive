package io.github.slyakotdev.patches.tunein.theme

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstructions
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.patch.resourceXml
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import io.github.slyakotdev.patches.tunein.misc.PatchSetting
import io.github.slyakotdev.patches.tunein.misc.addPatchSwitch
import io.github.slyakotdev.patches.tunein.misc.patchSettingsPatch
import io.github.slyakotdev.patches.tunein.pro.AppThemeGetThemeFingerprint
import io.github.slyakotdev.patches.tunein.pro.AppThemeGetThemeFingerprint43
import io.github.slyakotdev.patches.tunein.shared.Constants.COMPATIBILITY_TUNEIN

/**
 * Night-theme background tokens that are repointed to pure black.
 *
 * In 40.0 the night palette in `res/values-night/colors.xml` aliases these semantically
 * named colors to `@color/color1` (#1c203c, dark navy): `background` feeds the theme's
 * `android:windowBackground`, `default_toolbar_color` the status/action bars,
 * `bottom_nav_background` the bottom navigation bar, and `surface_color` /
 * `mini_player_background` the main surfaces and mini player. Text/icon colors and the
 * elevated `color2` card surfaces are left untouched so content keeps its separation
 * from the true-black background.
 */
private val TRUE_BLACK_NIGHT_COLORS = listOf(
    "background",
    "bottom_nav_background",
    "surface_color",
    "default_toolbar_color",
    "mini_player_background",
)

@Suppress("unused")
val trueBlackOledPatch = patch(
    name = "True black OLED",
    description = "Uses pure black (#000000) for TuneIn's dark-theme background, toolbar, " +
        "bottom navigation bar, surfaces and splash screen instead of dark navy, and " +
        "defaults Display to follow the device's Light/Dark setting (still configurable in Settings). " +
        "Settings → Patch settings has a switch back to the original dark navy.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TUNEIN)

    dependsOn(patchSettingsPatch)

    execute {
        // TuneIn's own night colors, kept for the "True black OLED" switch.
        val originalColors = mutableMapOf<String, String>()

        resourceXml("res/values-night/colors.xml").use { colors ->
            val colorElements = colors.elements("color").associateBy { it.attribute("name") }

            TRUE_BLACK_NIGHT_COLORS.forEach { name ->
                val element = colorElements[name]
                if (element == null) {
                    // 43.0.1 dropped bottom_nav_background from the night palette.
                    if (name == "bottom_nav_background") return@forEach
                    error("Could not locate night color $name in values-night/colors.xml")
                }
                originalColors[name] = element.text
                element.text = "#000000"
            }

            // The splash theme uses @color/ink (#1c203c in the shared palette). Add a
            // night-only override so the dark-mode splash is pure black too, without
            // affecting the light-mode splash.
            if ("ink" !in colorElements) {
                originalColors["ink"] = "@color/color1"
                colors.root.appendChild("color") {
                    setAttribute("name", "ink")
                    text = "#000000"
                }
            }
        }

        // No phone reports the "wheel" navigation type, so these are used only when
        // TuneInSettings.applyPalette selects it because the switch is off.
        resourceFile("res/values-night-wheel/colors.xml").apply {
            parentFile.mkdirs()
            writeText(
                originalColors.entries.joinToString(
                    separator = "\n",
                    prefix = "<?xml version=\"1.0\" encoding=\"utf-8\"?>\n<resources>\n",
                    postfix = "\n</resources>\n",
                ) { (name, value) -> "    <color name=\"$name\">$value</color>" },
            )
        }
        mutableClassDefBy("Landroidx/appcompat/app/AppCompatActivity;").methods.single {
            it.name == "attachBaseContext" &&
                it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/content/Context;")
        }.apply {
            val returnIndex = implementation!!.instructions.toList()
                .indexOfLast { it.opcode == Opcode.RETURN_VOID }
            check(returnIndex >= 0) { "Could not locate the end of AppCompatActivity.attachBaseContext" }
            addInstructions(
                returnIndex,
                "invoke-static {p0}, Lio/github/slyakotdev/extension/tunein/TuneInSettings;->applyPalette(Landroid/app/Activity;)V",
            )
        }
        addPatchSwitch(
            setting = PatchSetting.TRUE_BLACK,
            title = "True black OLED",
            summary = "Use pure black in the dark theme. Turn off for TuneIn's original dark navy",
            defaultValue = true,
        )

        // Default TuneIn's Display theme to USE_SYSTEM ("Use Device Settings") instead of
        // hardcoded LIGHT, so dark-mode Android phones see True Black OLED immediately on
        // first launch while explicit Light/Dark/System choices in Settings keep working.
        AppThemeGetThemeFingerprint.matchOrNull()?.method?.apply {
            val instructions = implementation!!.instructions.toList()
            val lightEnumIndex = instructions.indexOfFirst {
                it.opcode == Opcode.SGET_OBJECT &&
                    (it as? ReferenceInstruction)?.reference?.toString() == "Lft/g;->LIGHT:Lft/g;"
            }
            check(lightEnumIndex >= 0) { "Could not locate default LIGHT theme constant in getTheme()" }
            val reg = (instructions[lightEnumIndex] as OneRegisterInstruction).registerA
            replaceInstructions(lightEnumIndex, "sget-object v$reg, Lft/g;->USE_SYSTEM:Lft/g;")
        }
        // 43.0.1 inlines the enum's value, so the stored default is the string "light".
        AppThemeGetThemeFingerprint43.matchOrNull()?.method?.apply {
            val instructions = implementation!!.instructions.toList()
            val lightStringIndex = instructions.indexOfFirst {
                it.opcode == Opcode.CONST_STRING &&
                    (it as? ReferenceInstruction)?.reference?.toString() == "light"
            }
            check(lightStringIndex >= 0) { "Could not locate the default \"light\" theme in 43 getTheme()" }
            val reg = (instructions[lightStringIndex] as OneRegisterInstruction).registerA
            replaceInstructions(lightStringIndex, "const-string v$reg, \"use_system\"")
        }
    }
}
