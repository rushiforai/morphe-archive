package app.strava.patches.theme

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.ResourcePatchContext
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import app.strava.patches.shared.Constants.COMPATIBILITY_STRAVA
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderInstruction
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction31i
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction51l
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import java.io.File

// Ported from severit's Strava bundle (verified there on 480.15).

/** `<color name="…">#AARRGGBB</color>` or `#RRGGBB`, as written in decoded values files. */
private val COLOR_RESOURCE = Regex("""(<color\s+name="([^"]+)"\s*>)\s*#([0-9a-fA-F]{8}|[0-9a-fA-F]{6})\s*(</color>)""")

/** Any hex color literal in a drawable, such as `android:fillColor="#fffc5200"`. */
private val HEX_LITERAL = Regex("""#([0-9a-fA-F]{8}|[0-9a-fA-F]{6})\b""")

/** Heart-rate zones and power charts encode meaning, not branding; they keep their colors. */
private val SEMANTIC_COLOR_NAME = Regex("""(^|_)(zone|power)(_|$)""")

/** Other brands' logos that share Strava's hue (Zwift is `#F26722`). */
private val THIRD_PARTY_DRAWABLE = Regex("""zwift""")

/** `res/<dir>/<file>` for every values or drawable qualifier directory matching [dirPrefix]. */
internal fun ResourcePatchContext.resFiles(dirPrefix: String, fileName: (String) -> Boolean): List<File> =
    get("res").listFiles().orEmpty()
        .filter { it.isDirectory && it.name.startsWith(dirPrefix) }
        .flatMap { dir -> dir.listFiles().orEmpty().filter { it.isFile && fileName(it.name) } }

internal fun parseOptionColor(value: Any?, name: String): Int =
    AccentPalette.parseRgb(value as String?) ?: throw PatchException("Invalid $name: $value (expected #RRGGBB)")

private val accentResourcePatch = resourcePatch {
    execute {
        // Options live on the main patch and are set before any patch executes.
        val palette = AccentPalette(parseOptionColor(customAccentColorPatch.options["accentColor"].value, "accent color"))
        val recolorDrawables = customAccentColorPatch.options["recolorDrawables"].value == true

        var count = 0
        resFiles("values") { it == "colors.xml" }.forEach { file ->
            val original = file.readText()
            val patched = COLOR_RESOURCE.replace(original) { match ->
                val (open, name, hex, close) = match.destructured
                if (SEMANTIC_COLOR_NAME.containsMatchIn(name)) return@replace match.value
                val replacement = replaceHex(hex, palette) ?: return@replace match.value
                count++
                "$open#$replacement$close"
            }
            if (patched != original) file.writeText(patched)
        }
        if (count == 0) throw PatchException("No orange color resources found; this Strava version may use another palette.")

        if (recolorDrawables) {
            resFiles("drawable") { it.endsWith(".xml") && !THIRD_PARTY_DRAWABLE.containsMatchIn(it) }.forEach { file ->
                val original = file.readText()
                if (!original.contains('#')) return@forEach
                // By hue too: the streak flame uses gradients of off-scale oranges.
                val patched = HEX_LITERAL.replace(original) { match ->
                    replaceHex(match.groupValues[1], palette, byHue = true)?.let { "#$it" } ?: match.value
                }
                if (patched != original) file.writeText(patched)
            }
        }
    }
}

@Suppress("unused")
val customAccentColorPatch: BytecodePatch = bytecodePatch(
    name = "Custom accent color",
    description = "Replaces Strava's orange and its lighter and darker shades with a color of " +
        "your choice, in light and dark theme, including the Compose screens.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_STRAVA)
    dependsOn(accentResourcePatch)

    val accentColor by stringOption(
        key = "accentColor",
        default = "#2F7CF6",
        values = COLOR_PRESETS - STRAVA_ORANGE_PRESET,
        title = "Accent color",
        description = "Hex color (#RRGGBB) that replaces Strava's orange. Lighter and darker shades are generated from it.",
        required = true,
    ) { AccentPalette.parseRgb(it) != null }

    booleanOption(
        key = "recolorDrawables",
        default = true,
        title = "Recolor icons and badges",
        description = "Also recolor orange in vector icons, badges and map pins, including the Strava logo shown inside the app.",
    )

    execute {
        val palette = AccentPalette(parseOptionColor(accentColor, "accent color"))

        // Compose themes hard-code Color(0xFFFC5200) as `const-wide`, translucent ones as `const`.
        // Collect on the immutable classes first: making all ~94k classes mutable runs Morphe
        // Manager out of heap on a phone.
        val classes = mutableListOf<ClassDef>()
        classDefForEach { classDef ->
            if (classDef.methods.any { m -> m.implementation?.instructions?.any { replacementFor(it, palette) != null } == true }) {
                classes += classDef
            }
        }
        classes.forEach { classDef ->
            mutableClassDefBy(classDef).methods.forEach { method ->
                method.implementation?.instructions?.toList()?.forEachIndexed { index, instruction ->
                    replacementFor(instruction, palette)?.let { method.replaceInstruction(index, it) }
                }
            }
        }
        if (classes.isEmpty()) throw PatchException("No orange color literals found in code.")
    }
}

/** Hex digits (no `#`) with the RGB swapped for the accent, keeping alpha and length; null if not orange. */
private fun replaceHex(hex: String, palette: AccentPalette, byHue: Boolean = false): String? {
    val value = hex.toLong(16).toInt()
    return if (hex.length == 8) {
        (if (byHue) palette.replaceArgbByHue(value) else palette.replaceArgb(value))?.let { "%08x".format(it) }
    } else {
        (if (byHue) palette.replaceRgbByHue(value) else palette.replaceRgb(value))?.let { "%06x".format(it) }
    }
}

private fun replacementFor(instruction: Instruction, palette: AccentPalette): BuilderInstruction? = when (instruction.opcode) {
    Opcode.CONST_WIDE, Opcode.CONST_WIDE_32 -> {
        val value = (instruction as WideLiteralInstruction).wideLiteral
        if (value ushr 32 != 0L) {
            null
        } else {
            palette.replaceLiteral(value.toInt())?.let {
                BuilderInstruction51l(Opcode.CONST_WIDE, (instruction as OneRegisterInstruction).registerA, it.toLong() and 0xFFFFFFFFL)
            }
        }
    }
    Opcode.CONST -> palette.replaceLiteral((instruction as NarrowLiteralInstruction).narrowLiteral)?.let {
        BuilderInstruction31i(Opcode.CONST, (instruction as OneRegisterInstruction).registerA, it)
    }
    else -> null
}
