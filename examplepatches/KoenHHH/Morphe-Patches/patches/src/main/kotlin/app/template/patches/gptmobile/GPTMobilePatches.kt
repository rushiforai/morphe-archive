package app.template.patches.gptmobile

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.stringOption
import app.template.patches.shared.isBright
import app.template.patches.shared.mix
import app.template.patches.shared.replaceColors

private val COMPATIBILITY_GPTMOBILE = Compatibility(
    name = "GPTMobile",
    packageName = "dev.chungjungsoo.gptmobile",
    description = "Open source chat client for AI models.",
    apkFileType = ApkFileType.APK,
    appIconColor = 0x1A6B51,
    targets = listOf(AppTarget(version = "0.10.0"))
)

@Suppress("unused")
val gptMobileAmoledPatch = bytecodePatch(
    name = "AMOLED Black Theme",
    description = "Makes the dark theme pure black.",
    default = true
) {
    compatibleWith(COMPATIBILITY_GPTMOBILE)

    execute {
        replaceColors(
            mapOf(
                0xFF0F1512L to 0xFF000000L, // background, surface
                0xFF0A0F0DL to 0xFF000000L,
                0xFF171D1AL to 0xFF0D0D0DL, // cards stay visible
                0xFF1B211EL to 0xFF0D0D0DL,
                0xFF252B28L to 0xFF121212L,
                0xFF303633L to 0xFF1C1C1CL,
                0xFF404944L to 0xFF2A2A2AL
            )
        )
    }
}

@Suppress("unused")
val gptMobileAccentPatch = bytecodePatch(
    name = "Accent Color",
    description = "Changes the accent color. Pick it in the patch options.",
    default = true
) {
    compatibleWith(COMPATIBILITY_GPTMOBILE)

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
        val deep = mix(accent, black, 0.8)

        val colors = mutableMapOf<Long, Long>()
        fun use(color: Long, vararg originals: Long) = originals.forEach { colors[it] = color }

        // Primary, secondary and tertiary of each role.
        use(onLight, 0xFF1A6B51L, 0xFF4C6359L, 0xFF3F6375L)
        use(accent, 0xFF8AD6B6L, 0xFFB3CCBFL, 0xFFA6CCE0L)
        use(onAccent, 0xFF003828L, 0xFF1E352CL, 0xFF0A3545L)
        use(tint, 0xFFA6F2D2L, 0xFFCEE9DBL, 0xFFC2E8FDL)
        use(shade, 0xFF00513CL, 0xFF354B41L, 0xFF264B5CL)
        use(deep, 0xFF002116L, 0xFF092017L, 0xFF001F2AL)

        replaceColors(colors)
    }
}
