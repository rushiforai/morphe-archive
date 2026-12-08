package app.czyeru.patches.simpletimetracker

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import app.czyeru.patches.shared.Constants.COMPATIBILITY_SIMPLE_TIME_TRACKER
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import org.w3c.dom.Element

private val HEX_COLOR = Regex("#[0-9A-Fa-f]{6}")
private const val DEFAULT_DARKEN_BITS = 0x3f4ccccd // 0.8f

private fun amoledBytecodePatch(dimmingOption: () -> String?) = bytecodePatch {
    execute {
        // 1. Make edge-to-edge navigation bar dark scrim pure black instead of argb(128, 27, 27, 27).
        ThemeManagerClinitFingerprint.method.apply {
            val rgbIndex = instructions.indexOfFirst {
                it.opcode == Opcode.CONST_16 && (it as NarrowLiteralInstruction).narrowLiteral == 0x1b
            }
            if (rgbIndex < 0) throw PatchException("ThemeManager DefaultDarkScrim RGB literal 0x1b not found.")
            val reg = (instructions[rgbIndex] as OneRegisterInstruction).registerA
            replaceInstruction(rgbIndex, "const/16 v$reg, 0x0")
        }

        // 2. Tune activity card HSV brightness factor in dark mode.
        val factor = (dimmingOption() ?: "0.8").toFloatOrNull()
            ?: throw PatchException("Invalid card brightness factor.")
        if (factor !in 0.2f..1.0f) {
            throw PatchException("Card brightness factor must be between 0.2 and 1.0, got $factor.")
        }
        val bits = java.lang.Float.floatToRawIntBits(factor)
        if (bits != DEFAULT_DARKEN_BITS) {
            DarkenColorByFactorFingerprint.method.apply {
                val factorIndex = instructions.indexOfFirst {
                    (it.opcode == Opcode.CONST || it.opcode == Opcode.CONST_HIGH16) &&
                        (it as NarrowLiteralInstruction).narrowLiteral == DEFAULT_DARKEN_BITS
                }
                if (factorIndex < 0) throw PatchException("ColorUtils.darkenColorByFactor 0.8f literal not found.")
                val reg = (instructions[factorIndex] as OneRegisterInstruction).registerA
                replaceInstruction(factorIndex, "const v$reg, 0x${Integer.toHexString(bits)}")
            }
        }
    }
}

@Suppress("unused")
val amoledThemePatch = resourcePatch(
    name = "AMOLED dark theme",
    description = "Replaces dark-mode grey backgrounds, dialogs, bottom sheets, and system bar scrims " +
        "with true AMOLED black.",
    default = true
) {
    compatibleWith(COMPATIBILITY_SIMPLE_TIME_TRACKER)

    val surfaceColor by stringOption(
        key = "surfaceColor",
        default = "#000000",
        values = mapOf(
            "Pure black (#000000)" to "#000000",
            "Subtle cards & sheets (#0A0A0A)" to "#0A0A0A",
        ),
        title = "Card and dialog surface color",
        description = "Color for dark-mode cards, dialogs, and bottom sheets over the #000000 background.",
        required = true,
        validator = { it != null && HEX_COLOR.matches(it) }
    )

    val cardDimming by stringOption(
        key = "cardDimming",
        default = "0.8",
        values = mapOf(
            "Default (80%)" to "0.8",
            "Vibrant full brightness (100%)" to "1.0",
            "Deep OLED (65%)" to "0.65",
        ),
        title = "Activity card brightness in dark mode",
        description = "Brightness multiplier applied to activity card colors when dark mode is active.",
        required = true,
        validator = { it?.toFloatOrNull()?.let { f -> f in 0.2f..1.0f } == true }
    )

    dependsOn(amoledBytecodePatch { cardDimming })

    execute {
        val surface = (surfaceColor ?: "#000000").uppercase()
        val replacements = mapOf(
            "grey_950" to "#FF000000",
            "grey_925" to "#FF000000",
            "colorPrimaryDark" to "#FF000000",
            "grey_900" to "#FF${surface.removePrefix("#")}",
        )

        var updated = 0
        document("res/values/colors.xml").use { doc ->
            val nodes = doc.getElementsByTagName("color")
            for (i in 0 until nodes.length) {
                val el = nodes.item(i) as? Element ?: continue
                val target = replacements[el.getAttribute("name")] ?: continue
                el.textContent = target
                updated++
            }
        }
        if (updated < replacements.size) {
            throw PatchException("Expected ${replacements.size} dark palette entries in colors.xml, found $updated.")
        }

        // Keep dropdown popups distinguishable against a pure black screen.
        val popupPath = "res/drawable/bg_spinner_popup_dark.xml"
        if (get(popupPath, false).exists()) {
            document(popupPath).use { doc ->
                val shape = doc.documentElement ?: return@use
                val solids = shape.getElementsByTagName("solid")
                for (i in 0 until solids.length) {
                    (solids.item(i) as? Element)?.setAttribute("android:color", "@color/colorDialogBackgroundDark")
                }
                if (shape.getElementsByTagName("stroke").length == 0) {
                    val stroke = doc.createElement("stroke")
                    stroke.setAttribute("android:width", "1dp")
                    stroke.setAttribute("android:color", "@color/inputFieldBorderDark")
                    shape.appendChild(stroke)
                }
            }
        }
    }
}
