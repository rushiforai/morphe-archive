// patches/src/main/kotlin/me/toidicakhia/patches/w3schools/misc/theme/AmoledDarkThemePatch.kt
package me.toidicakhia.patches.w3schools.misc.theme

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.rawResourcePatch
import app.morphe.patcher.patch.stringOption
import me.toidicakhia.patches.w3schools.misc.pairip.pairipLicenseBypassPatch
import me.toidicakhia.patches.w3schools.shared.AkiraChoiceSpec
import me.toidicakhia.patches.w3schools.shared.AkiraRuntime
import me.toidicakhia.patches.w3schools.shared.AkiraSubOptionSpec
import me.toidicakhia.patches.w3schools.shared.AkiraToggleSpec
import me.toidicakhia.patches.w3schools.shared.ChunkRule
import me.toidicakhia.patches.w3schools.shared.Constants.CATEGORY_INTERFACE
import me.toidicakhia.patches.w3schools.shared.Constants.COMPATIBILITY_W3SCHOOLS
import me.toidicakhia.patches.w3schools.shared.Constants.IDENT
import me.toidicakhia.patches.w3schools.shared.CssWorkspace
import me.toidicakhia.patches.w3schools.shared.JsChunkWorkspace
import me.toidicakhia.patches.w3schools.shared.jsChunkWorkspacePatch
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

private const val PATCH_NAME = "AMOLED dark theme"
private const val AMOLED_SELECTOR = "html.dark.akira-amoled"
private const val MIN_EXPECTED_AMOLED_VARS = 20

internal data class DarkThemePalette(
    val id: String,
    val label: String,
    val className: String,
    val baseHex: String,
    val backgroundHsl: String,
    val tintHueDeg: Double?,
    val tintSatPct: Double?,
    val baseL: Double,
    val minL: Double,
    val maxL: Double,
    val elevationScale: Double,
) {
    val selector: String get() = "html.dark.$className"
}

internal val DARK_THEME_PALETTES = listOf(
    DarkThemePalette(
        id = "amoled",
        label = "AMOLED Black",
        className = "akira-amoled",
        baseHex = "#000000",
        backgroundHsl = "0 0% 0%",
        tintHueDeg = null,
        tintSatPct = null,
        baseL = 0.0,
        minL = 0.0,
        maxL = 0.12,
        elevationScale = 0.25,
    ),
    DarkThemePalette(
        id = "midnight",
        label = "Midnight Navy",
        className = "akira-theme-midnight",
        baseHex = "#0b1120",
        backgroundHsl = "222 47% 8%",
        tintHueDeg = 222.0,
        tintSatPct = 47.0,
        baseL = 0.085,
        minL = 0.07,
        maxL = 0.22,
        elevationScale = 0.55,
    ),
    DarkThemePalette(
        id = "nord",
        label = "Nord",
        className = "akira-theme-nord",
        baseHex = "#2e3440",
        backgroundHsl = "220 16% 22%",
        tintHueDeg = 220.0,
        tintSatPct = 16.0,
        baseL = 0.22,
        minL = 0.19,
        maxL = 0.33,
        elevationScale = 0.45,
    ),
    DarkThemePalette(
        id = "catppuccin",
        label = "Catppuccin",
        className = "akira-theme-catppuccin",
        baseHex = "#1e1e2e",
        backgroundHsl = "240 21% 15%",
        tintHueDeg = 240.0,
        tintSatPct = 21.0,
        baseL = 0.15,
        minL = 0.12,
        maxL = 0.28,
        elevationScale = 0.50,
    ),
    DarkThemePalette(
        id = "gruvbox",
        label = "Gruvbox",
        className = "akira-theme-gruvbox",
        baseHex = "#1d2021",
        backgroundHsl = "195 6% 12%",
        tintHueDeg = 24.0,
        tintSatPct = 7.0,
        baseL = 0.145,
        minL = 0.11,
        maxL = 0.27,
        elevationScale = 0.50,
    ),
)

internal val VALID_DARK_PALETTES: Set<String> = DARK_THEME_PALETTES.map { it.id }.toSet()

internal fun isValidDarkPalette(value: String?): Boolean =
    value?.trim() in VALID_DARK_PALETTES

private fun resolvePalette(id: String): DarkThemePalette =
    DARK_THEME_PALETTES.firstOrNull { it.id == id } ?: DARK_THEME_PALETTES.first()

private val STATUS_BAR_DARK_COLOR_REGEX = Regex(
    """(function ($IDENT)\(($IDENT)\)\{($IDENT)=\{dark:\3,color:\3\?)"#2c2c2c"(:"#ffffff"\},($IDENT)\(\))(\})""",
)

internal fun amoledBootstrapSnippet(defaultPalette: String = "amoled"): String {
    val safeDefault = resolvePalette(defaultPalette).id
    val escapedDefault = AkiraRuntime.jsEscape(safeDefault)
    val paletteMapJs = DARK_THEME_PALETTES.joinToString(prefix = "{", postfix = "}") {
        "${it.id}:[\"${it.className}\",\"${it.baseHex}\"]"
    }
    return """let a=globalThis.${AkiraRuntime.HELPER_GLOBAL},m=$paletteMapJs,cs=Object.values(m).map(x=>x[0]),mo=null,ls=null,f=()=>{let el=document.documentElement,cl=el?.classList;if(!cl)return;let tc=document.head?.querySelector?.('meta[name="theme-color"]'),on=!!a?.g("${AkiraRuntime.KEY_AMOLED_DARK_THEME}",!0),p=on?(a?.v("${AkiraRuntime.SUBKEY_AMOLED_PALETTE}","$escapedDefault")||"$escapedDefault"):"",t=on?(Object.prototype.hasOwnProperty.call(m,p)?m[p]:m.$safeDefault):null,w=t?t[0]:null;try{for(let x of cs)x!==w&&cl.contains(x)&&cl.remove(x);w&&!cl.contains(w)&&cl.add(w)}finally{mo?.takeRecords?.()}if(t&&cl.contains("dark")){if(tc){tc.dataset&&(tc.dataset.akiraOrig??=tc.content),tc.content=t[1],ls=t[1]}return}if(tc&&void 0!==tc.dataset?.akiraOrig){(null===ls||tc.content===ls)&&(tc.content=tc.dataset.akiraOrig),delete tc.dataset.akiraOrig}ls=null},o=()=>{f();let el=document.documentElement;!mo&&el&&globalThis.MutationObserver&&(mo=new MutationObserver(f),mo.observe(el,{attributes:!0,attributeFilter:["class"]}))};${AkiraRuntime.domReadyCall("o")},a?.sub(f)"""
}

internal val AMOLED_BOOTSTRAP_SNIPPET: String = amoledBootstrapSnippet("amoled")

internal fun amoledDarkThemeToggle(defaultPalette: String = "amoled"): AkiraToggleSpec {
    val safeDefault = resolvePalette(defaultPalette).id
    return AkiraToggleSpec(
        key = AkiraRuntime.KEY_AMOLED_DARK_THEME,
        title = "AMOLED dark theme",
        description = "Replace dark charcoal surfaces with true AMOLED black or curated dark palettes",
        category = CATEGORY_INTERFACE,
        defaultEnabled = true,
        subOptions = listOf(
            AkiraSubOptionSpec(
                key = AkiraRuntime.SUBKEY_AMOLED_PALETTE,
                title = "Theme preset",
                defaultValue = safeDefault,
                choices = DARK_THEME_PALETTES.map { AkiraChoiceSpec(it.label, it.id) },
            ),
        ),
    )
}

internal val AMOLED_DARK_THEME_TOGGLE: AkiraToggleSpec = amoledDarkThemeToggle("amoled")

private object AmoledCssGenerator {
    val darkBlockRegex = Regex("""\.dark\{([^}]+)\}""")
    val hexColorRegex = Regex("""^#([0-9a-fA-F]{3}|[0-9a-fA-F]{6})$""")
    val hslTripletRegex = Regex("""^(\d+(?:\.\d+)?)\s+(\d+(?:\.\d+)?)%\s+(\d+(?:\.\d+)?)%$""")

    val preservedNameTokens = listOf(
        "-text",
        "-ink",
        "-foreground",
        "-icon",
        "-shadow",
        "-border",
        "-outline",
        "-ring",
        "-thumb",
    )

    fun remapNeutralHexIfEligible(raw: String, palette: DarkThemePalette): String? {
        val hexMatch = hexColorRegex.matchEntire(raw) ?: return null
        val digits = hexMatch.groupValues[1]
        val (r, g, b) = if (digits.length == 3) {
            Triple(
                digits.substring(0, 1).repeat(2).toInt(16),
                digits.substring(1, 2).repeat(2).toInt(16),
                digits.substring(2, 3).repeat(2).toInt(16),
            )
        } else {
            Triple(
                digits.substring(0, 2).toInt(16),
                digits.substring(2, 4).toInt(16),
                digits.substring(4, 6).toInt(16),
            )
        }

        val rf = r / 255.0
        val gf = g / 255.0
        val bf = b / 255.0
        val max = maxOf(rf, gf, bf)
        val min = minOf(rf, gf, bf)
        val l = (max + min) / 2.0
        if (l !in 0.03..0.35) return null

        val delta = max - min
        val s = if (delta == 0.0) 0.0 else delta / (1.0 - abs(2.0 * l - 1.0))
        if (s >= 0.12) return null

        val h = when {
            delta == 0.0 -> 0.0
            max == rf -> {
                var seg = (gf - bf) / delta
                if (seg < 0.0) seg += 6.0
                seg / 6.0
            }
            max == gf -> (((bf - rf) / delta) + 2.0) / 6.0
            else -> (((rf - gf) / delta) + 4.0) / 6.0
        }

        val (outH, outS, outL) = if (palette.tintHueDeg == null || palette.tintSatPct == null) {
            Triple(h, s, l * palette.elevationScale)
        } else {
            val mappedL = (palette.baseL + (l - 0.12) * palette.elevationScale).coerceIn(palette.minL, palette.maxL)
            Triple(palette.tintHueDeg / 360.0, palette.tintSatPct / 100.0, mappedL)
        }

        val (nr, ng, nb) = hslToRgb(outH, outS, outL)
        return String.format(Locale.US, "#%02x%02x%02x", nr, ng, nb)
    }

    fun remapNeutralHslTripletIfEligible(raw: String, palette: DarkThemePalette): String? {
        val match = hslTripletRegex.matchEntire(raw) ?: return null
        val hRaw = match.groupValues[1]
        val sRaw = match.groupValues[2]
        val s = sRaw.toDoubleOrNull() ?: return null
        val l = match.groupValues[3].toDoubleOrNull() ?: return null
        if (s > 12.0 || l !in 3.0..35.0) return null

        return if (palette.tintHueDeg == null || palette.tintSatPct == null) {
            val scaledL = formatPercent(l * palette.elevationScale)
            "$hRaw $sRaw% $scaledL%"
        } else {
            val mappedL = (palette.baseL + (l / 100.0 - 0.12) * palette.elevationScale)
                .coerceIn(palette.minL, palette.maxL) * 100.0
            "${formatPercent(palette.tintHueDeg)} ${formatPercent(palette.tintSatPct)}% ${formatPercent(mappedL)}%"
        }
    }

    private fun formatPercent(value: Double): String =
        String.format(Locale.US, "%.2f", value).trimEnd('0').trimEnd('.')

    private fun hslToRgb(h: Double, s: Double, l: Double): Triple<Int, Int, Int> {
        if (s == 0.0) {
            val v = (l * 255.0).roundToInt().coerceIn(0, 255)
            return Triple(v, v, v)
        }
        val q = if (l < 0.5) l * (1.0 + s) else l + s - l * s
        val p = 2.0 * l - q
        val r = (hueToRgb(p, q, h + 1.0 / 3.0) * 255.0).roundToInt().coerceIn(0, 255)
        val g = (hueToRgb(p, q, h) * 255.0).roundToInt().coerceIn(0, 255)
        val b = (hueToRgb(p, q, h - 1.0 / 3.0) * 255.0).roundToInt().coerceIn(0, 255)
        return Triple(r, g, b)
    }

    private fun hueToRgb(p: Double, q: Double, rawT: Double): Double {
        var t = rawT
        if (t < 0.0) t += 1.0
        if (t > 1.0) t -= 1.0
        return when {
            t < 1.0 / 6.0 -> p + (q - p) * 6.0 * t
            t < 1.0 / 2.0 -> q
            t < 2.0 / 3.0 -> p + (q - p) * (2.0 / 3.0 - t) * 6.0
            else -> p
        }
    }
}

internal fun generatePaletteCssOverride(
    cssTexts: Iterable<String>,
    palette: DarkThemePalette,
): String {
    val overrides = LinkedHashMap<String, String>()
    overrides["--background"] = palette.backgroundHsl
    overrides["--base-background"] = palette.baseHex
    overrides["--clash-bg"] = palette.baseHex

    val explicitKeys = overrides.keys.toSet()

    for (css in cssTexts) {
        for (block in AmoledCssGenerator.darkBlockRegex.findAll(css)) {
            val declarations = block.groupValues[1].split(';')
            for (rawDecl in declarations) {
                val colonIdx = rawDecl.indexOf(':')
                if (colonIdx <= 0) continue
                val propName = rawDecl.substring(0, colonIdx).trim()
                if (!propName.startsWith("--") || propName in explicitKeys) continue
                if (AmoledCssGenerator.preservedNameTokens.any { propName.contains(it) }) continue

                val propVal = rawDecl.substring(colonIdx + 1).trim()
                val remapped = AmoledCssGenerator.remapNeutralHexIfEligible(propVal, palette)
                    ?: AmoledCssGenerator.remapNeutralHslTripletIfEligible(propVal, palette)
                    ?: continue
                overrides[propName] = remapped
            }
        }
    }

    val body = overrides.entries.joinToString(";") { (k, v) -> "$k:$v" }
    return "${palette.selector}{color-scheme:dark;$body}"
}

internal fun generateAmoledCssOverride(cssTexts: Iterable<String>): String =
    generatePaletteCssOverride(cssTexts, resolvePalette("amoled"))

internal fun generateDarkThemeCssOverrides(cssTexts: Iterable<String>): String =
    DARK_THEME_PALETTES.joinToString("") { palette ->
        generatePaletteCssOverride(cssTexts, palette)
    }

internal fun amoledStatusBarRules(defaultPalette: String = "amoled"): List<ChunkRule> {
    val resolved = resolvePalette(defaultPalette)
    val enabledCheck = AkiraRuntime.enabledExpr(
        AkiraRuntime.KEY_AMOLED_DARK_THEME,
        defaultEnabled = true,
    )
    val paletteExpr = AkiraRuntime.stringExpr(
        AkiraRuntime.SUBKEY_AMOLED_PALETTE,
        resolved.id,
    )
    val colorMapJs = DARK_THEME_PALETTES.joinToString(prefix = "{", postfix = "}") {
        "${it.id}:\"${it.baseHex}\""
    }
    return listOf(
        ChunkRule(
            id = "AmoledDarkTheme.statusBarColor",
            prefilter = { it.contains("StatusBar") && it.contains("\"#2c2c2c\"") },
            regex = STATUS_BAR_DARK_COLOR_REGEX,
            ownerPatch = PATCH_NAME,
            transform = { match ->
                val fnName = match.groupValues[2]
                val stateVar = match.groupValues[4]
                val colorExpr =
                    """($enabledCheck?((m,p)=>Object.prototype.hasOwnProperty.call(m,p)?m[p]:"${resolved.baseHex}")($colorMapJs,$paletteExpr):"#2c2c2c")"""
                val subHook =
                    """;$fnName.__a||globalThis.${AkiraRuntime.HELPER_GLOBAL}?.sub&&($fnName.__a=globalThis.${AkiraRuntime.HELPER_GLOBAL}.sub(()=>$fnName($stateVar.dark)))"""
                "${match.groupValues[1]}$colorExpr${match.groupValues[5]}$subHook${match.groupValues[7]}"
            },
        ),
    )
}

@Suppress("unused")
val amoledDarkThemePatch = rawResourcePatch(
    name = PATCH_NAME,
    description = "Replaces dark-mode charcoal surfaces with true #000000 AMOLED black or curated dark palettes (Midnight Navy, Nord, Catppuccin Mocha, Gruvbox Dark) and live-syncs the native status bar color with zero reload.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_W3SCHOOLS)
    category(CATEGORY_INTERFACE)

    val defaultPalette by stringOption(
        key = "defaultPalette",
        default = "amoled",
        values = mapOf(
            "AMOLED Black (#000000)" to "amoled",
            "Midnight Navy (#0b1120)" to "midnight",
            "Nord (#2e3440)" to "nord",
            "Catppuccin Mocha (#1e1e2e)" to "catppuccin",
            "Gruvbox Dark (#1d2021)" to "gruvbox",
        ),
        title = "Default dark palette",
        description = "Initial dark theme preset when Dark mode is active (can also be switched live in Settings -> W3Schools patches).",
        validator = { isValidDarkPalette(it) },
    )

    dependsOn(pairipLicenseBypassPatch, jsChunkWorkspacePatch)

    execute {
        val resolvedPalette = defaultPalette?.trim()?.takeIf { it in VALID_DARK_PALETTES } ?: "amoled"

        val cssByEntry = CssWorkspace.readAllCssChunks(this)
        val primaryEntry = CssWorkspace.findPrimaryStylesheetEntry(cssByEntry)

        val amoledRule = generateAmoledCssOverride(cssByEntry.values)
        val propertyCount = amoledRule.count { it == ';' } + 1
        if (propertyCount < MIN_EXPECTED_AMOLED_VARS) {
            throw PatchException(
                "AMOLED CSS generator remapped only $propertyCount dark-mode properties (expected >= $MIN_EXPECTED_AMOLED_VARS).",
            )
        }

        val allOverrideRules = generateDarkThemeCssOverrides(cssByEntry.values)
        val primaryCss = cssByEntry.getValue(primaryEntry)
        if (!primaryCss.contains("$AMOLED_SELECTOR{")) {
            get(primaryEntry).writeText(primaryCss + allOverrideRules)
        }

        JsChunkWorkspace.registerToggle(amoledDarkThemeToggle(resolvedPalette))
        JsChunkWorkspace.registerBootstrapSnippet("amoledDarkTheme", amoledBootstrapSnippet(resolvedPalette))
        JsChunkWorkspace.registerRules(PATCH_NAME, amoledStatusBarRules(resolvedPalette))
    }
}
