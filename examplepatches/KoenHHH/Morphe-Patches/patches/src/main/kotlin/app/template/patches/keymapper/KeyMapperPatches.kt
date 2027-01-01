package app.template.patches.keymapper

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.stringOption
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction

private val COMPATIBILITY_KEYMAPPER = Compatibility(
    name = "Key Mapper",
    packageName = "io.github.sds100.keymapper",
    description = "Open source key remapper.",
    apkFileType = ApkFileType.APK,
    appIconColor = 0x415F91,
    targets = listOf(AppTarget(version = "4.7.3-foss"))
)

// Key Mapper creates all its theme colors in one static initializer. The error colors
// identify it, because neither patch changes those.
private object ThemeColorsFingerprint : Fingerprint(
    name = "<clinit>",
    custom = { method, _ ->
        val literals = method.implementation?.instructions
            ?.mapNotNull { (it as? WideLiteralInstruction)?.wideLiteral }
            ?.toSet() ?: emptySet()
        0xFFBA1A1AL in literals && 0xFFFFB4ABL in literals
    }
)

/** Replaces color constants, keyed by their original ARGB value. */
private fun replaceColors(colors: Map<Long, Long>) {
    val method = ThemeColorsFingerprint.method
    method.implementation!!.instructions.toList().forEachIndexed { index, instruction ->
        val original = (instruction as? WideLiteralInstruction)?.wideLiteral ?: return@forEachIndexed
        val color = colors[original] ?: return@forEachIndexed
        val register = (instruction as OneRegisterInstruction).registerA
        method.replaceInstruction(index, "const-wide v$register, 0x${color.toString(16)}L")
    }
}

@Suppress("unused")
val keyMapperAmoledPatch = bytecodePatch(
    name = "AMOLED Black Theme",
    description = "Makes the dark theme pure black.",
    default = true
) {
    compatibleWith(COMPATIBILITY_KEYMAPPER)

    execute {
        replaceColors(
            mapOf(
                0xFF111318L to 0xFF000000L, // background, surface
                0xFF0C0E13L to 0xFF000000L,
                0xFF1D2024L to 0xFF000000L, // bars
                0xFF191C20L to 0xFF0D0D0DL,
                0xFF282A2FL to 0xFF121212L, // dialogs and cards stay visible
                0xFF33353AL to 0xFF1C1C1CL
            )
        )
    }
}

/** Blends two colors; amount 0 gives [from], 1 gives [to]. */
private fun mix(from: Long, to: Long, amount: Double): Long {
    var result = 0xFF000000L
    for (shift in intArrayOf(16, 8, 0)) {
        val a = (from shr shift) and 0xFF
        val b = (to shr shift) and 0xFF
        result = result or ((a + (b - a) * amount).toLong() shl shift)
    }
    return result
}

private fun isBright(color: Long) =
    0.299 * ((color shr 16) and 0xFF) + 0.587 * ((color shr 8) and 0xFF) + 0.114 * (color and 0xFF) > 150

@Suppress("unused")
val keyMapperAccentPatch = bytecodePatch(
    name = "Accent Color",
    description = "Changes the accent color. Pick it in the patch options.",
    default = true
) {
    compatibleWith(COMPATIBILITY_KEYMAPPER)

    val accentColor by stringOption(
        key = "accentColor",
        default = "#E91E63",
        values = mapOf(
            "Pink" to "#E91E63",
            "Red" to "#F44336",
            "Orange" to "#FF9800",
            "Green" to "#4CAF50",
            "Blue" to "#2196F3",
            "Purple" to "#9C27B0"
        ),
        title = "Accent color",
        description = "A hex color such as #E91E63.",
        required = true,
        validator = { it != null && Regex("#?[0-9a-fA-F]{6}").matches(it) }
    )

    execute {
        val black = 0xFF000000L
        val white = 0xFFFFFFFFL
        val accent = black or accentColor!!.removePrefix("#").toLong(16)
        // Darken bright colors for the light theme, so they stay readable on white.
        val onLight = if (isBright(accent)) mix(accent, black, 0.35) else accent
        val onAccent = if (isBright(accent)) black else white
        val tint = mix(accent, white, 0.75)
        val shade = mix(accent, black, 0.55)

        val colors = mutableMapOf<Long, Long>()
        fun use(color: Long, vararg originals: Long) = originals.forEach { colors[it] = color }

        // Primary, secondary and tertiary of each role.
        use(onLight, 0xFF415F91L, 0xFF565F71L, 0xFF705575L)
        use(accent, 0xFFAAC7FFL, 0xFFBEC6DCL, 0xFFDCBCE0L)
        use(onAccent, 0xFF0A305FL, 0xFF283141L, 0xFF3F2844L)
        use(tint, 0xFFD6E3FFL, 0xFFDAE2F9L, 0xFFFAD8FDL)
        use(shade, 0xFF274777L, 0xFF3E4759L, 0xFF573E5CL)
        use(mix(accent, white, 0.65), 0xFFC4D6FFL)
        use(mix(accent, black, 0.65), 0xFF2A3C5AL)

        replaceColors(colors)
    }
}
