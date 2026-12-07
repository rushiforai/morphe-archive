// patches/src/main/kotlin/app/zaxor/patches/spotify/ui/CustomThemePalettePatch.kt
// Kotlin / Morphe Patcher 2.7 / Pitch-black AMOLED + 6 curated dark palettes across XML resources & Compose literals
// Derived from pablobaro/pablobaro-morphe-patches (GPL-3.0), expanded with curated studio palettes.

package app.zaxor.patches.spotify.ui

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import app.zaxor.patches.spotify.settings.spotifySettingsMenuPatch
import app.zaxor.patches.spotify.shared.SpotifyConstants.CATEGORY_INTERFACE
import app.zaxor.patches.spotify.shared.SpotifyConstants.COMPATIBILITY_SPOTIFY
import app.zaxor.patches.spotify.shared.SpotifyConstants.EXTENSION_FILE
import app.zaxor.patches.spotify.shared.SpotifyConstants.EXTENSION_PREFIX
import app.zaxor.patches.spotify.shared.SpotifyFeatureId
import app.zaxor.patches.spotify.shared.markSpotifyFeatureApplied
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import org.w3c.dom.Element

private val HEX_COLOR_REGEX = Regex("^#([0-9a-fA-F]{6}|[0-9a-fA-F]{8})$")

private data class PalettePreset(
    val bg: String,
    val bgSecondary: String,
    val accent: String,
    val accentPressed: String,
)

private val CURATED_PALETTES = mapOf(
    "amoled" to PalettePreset("#FF000000", "#FF121212", "#FF1ED760", "#FF1ABC54"),
    "catppuccin" to PalettePreset("#FF1E1E2E", "#FF313244", "#FFA6E3A1", "#FF94E2D5"),
    "nord" to PalettePreset("#FF2E3440", "#FF3B4252", "#FF88C0D0", "#FF81A1C1"),
    "dracula" to PalettePreset("#FF282A36", "#FF343746", "#FF50FA7B", "#FFBD93F9"),
    "tokyo" to PalettePreset("#FF1A1B26", "#FF24283B", "#FF7AA2F7", "#FFBB9AF7"),
    "ocean" to PalettePreset("#FF0B1520", "#FF132233", "#FF2DD4BF", "#FF38BDF8"),
    "aura_olive" to PalettePreset("#FF181F1A", "#FF222B24", "#FFC2D88E", "#FFA3BA70"),
)

private fun parseArgb(hex: String): Int {
    val clean = hex.removePrefix("#")
    val v = clean.toLong(16).toInt()
    return if (clean.length == 6) v or 0xFF000000.toInt() else v
}

private fun fmtArgb(c: Int) = "#%08X".format(c)

private data class ColorMatch(val argb: Int, val shiftedComposeULong: Boolean)

private fun Instruction.colorLiteralOrNull(): ColorMatch? = when (opcode) {
    Opcode.CONST -> ColorMatch((this as NarrowLiteralInstruction).narrowLiteral, false)
    Opcode.CONST_WIDE -> {
        val raw = (this as WideLiteralInstruction).wideLiteral
        when {
            raw in 0L..0xFFFFFFFFL -> ColorMatch(raw.toInt(), false)
            (raw and 0xFFFFFFFFL) == 0L && (raw ushr 32) != 0L -> ColorMatch((raw ushr 32).toInt(), true)
            else -> null
        }
    }
    else -> null
}

@Suppress("unused")
val customThemePalettePatch = bytecodePatch(
    name = "Custom AMOLED & curated dark palettes",
    description = "Applies pure-black AMOLED (#000000) or 6 curated dark studio palettes (Catppuccin, Nord, Dracula, Tokyo Night, Midnight Ocean, AURA Olive) across resources and Compose UI (opt-in).",
    default = false,
) {
    compatibleWith(COMPATIBILITY_SPOTIFY)
    category(CATEGORY_INTERFACE)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    val paletteOption by stringOption(
        key = "palette",
        default = "amoled",
        values = mapOf(
            "AMOLED Pitch Black" to "amoled",
            "Catppuccin Mocha" to "catppuccin",
            "Nord Polar Night" to "nord",
            "Dracula Night" to "dracula",
            "Tokyo Night" to "tokyo",
            "Midnight Ocean" to "ocean",
            "AURA Olive" to "aura_olive",
        ),
        title = "Dark theme palette",
        description = "Curated dark palette applied to Spotify backgrounds, surfaces, and accents.",
        required = true,
    ) { it in CURATED_PALETTES }

    val customAccentOption by stringOption(
        key = "accentColor",
        default = "",
        title = "Custom accent hex (optional)",
        description = "Optional #RRGGBB or #AARRGGBB override for buttons & highlights (leave blank to use palette accent).",
        required = false,
    ) { it.isNullOrEmpty() || HEX_COLOR_REGEX.matches(it) }

    fun resolveMap(): Map<Int, Int> {
        val preset = CURATED_PALETTES[paletteOption] ?: CURATED_PALETTES.getValue("amoled")
        val bg = parseArgb(preset.bg)
        val sec = parseArgb(preset.bgSecondary)
        val acc = if (!customAccentOption.isNullOrBlank()) parseArgb(customAccentOption!!) else parseArgb(preset.accent)
        val accP = if (!customAccentOption.isNullOrBlank()) acc else parseArgb(preset.accentPressed)
        return mapOf(
            0x121212 to bg,
            0x181818 to bg,
            0x1F1F1F to sec,
            0x1ED760 to acc,
            0x1ABC54 to accP,
        )
    }

    dependsOn(
        resourcePatch {
            execute {
                val map = resolveMap()
                document("res/values/colors.xml").use { doc ->
                    val nodes = doc.getElementsByTagName("color")
                    for (i in 0 until nodes.length) {
                        val el = nodes.item(i) as? Element ?: continue
                        val raw = el.textContent.trim()
                        if (!HEX_COLOR_REGEX.matches(raw)) continue
                        val orig = parseArgb(raw)
                        val repl = map[orig and 0x00FFFFFF] ?: continue
                        val alpha = orig and 0xFF000000.toInt()
                        val merged = if (alpha == 0xFF000000.toInt()) repl else (alpha or (repl and 0x00FFFFFF))
                        el.textContent = fmtArgb(merged)
                    }
                }
            }
        },
    )

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.CUSTOM_THEME_PALETTE)
        val map = resolveMap()
        val targets = mutableListOf<ClassDef>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            val has = cls.methods.any { m ->
                m.implementation?.instructions?.any { ins ->
                    val mColor = ins.colorLiteralOrNull()
                    mColor != null && (mColor.argb and 0xFF000000.toInt()) == 0xFF000000.toInt() &&
                        map.containsKey(mColor.argb and 0x00FFFFFF)
                } == true
            }
            if (has) targets += cls
        }
        for (cls in targets) {
            for (m in mutableClassDefBy(cls).methods) {
                val insns = m.implementation?.instructions?.toList() ?: continue
                for (i in insns.indices) {
                    val ins = insns[i]
                    val mColor = ins.colorLiteralOrNull() ?: continue
                    val c = mColor.argb
                    if ((c and 0xFF000000.toInt()) != 0xFF000000.toInt()) continue
                    val repl = map[c and 0x00FFFFFF] ?: continue
                    if (repl == c) continue
                    val reg = (ins as OneRegisterInstruction).registerA
                    val smali = if (ins.opcode == Opcode.CONST) {
                        "const v$reg, $repl"
                    } else if (mColor.shiftedComposeULong) {
                        "const-wide v$reg, ${repl.toLong() shl 32}L"
                    } else {
                        "const-wide v$reg, ${repl.toLong() and 0xFFFFFFFFL}L"
                    }
                    m.replaceInstruction(i, smali)
                }
            }
        }
    }
}
