package app.template.patches.sofascore.misc.theme

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.ResourcePatchContext
import app.morphe.patcher.patch.resourcePatch
import app.template.patches.shared.Constants.COMPATIBILITY_SOFASCORE
import app.template.patches.shared.misc.theme.addColours
import app.template.patches.shared.misc.theme.lStar
import app.template.patches.shared.misc.theme.opaqueColor
import app.template.patches.shared.misc.theme.parseHex
import app.template.patches.shared.misc.theme.recolourFile
import app.template.patches.shared.misc.theme.writeNewResource
import java.util.Locale

// Material You backgrounds (2026-12-02, static only on 26.11.23, runtime NOT_RUN). Opt-in, resource only, no
// fingerprints, Android 12+ (everything goes into -v31 folders, so Android 8-11 keeps the stock colours).
// The stock surface tokens sit on Material tones, so each is mapped to the system neutral palette at the SAME CIE
// L* as stock: every contrast (text, accent, live red, home green) stays what it is in the stock app whatever the
// wallpaper, because WCAG contrast depends only on luminance and L* is a one-to-one function of it. Where the
// neutral1 tone is not the stock L* (the ladder has fixed steps) a colour state list carries `android:lStar`.
// Day:   surface_0 #edf1f6 (L* 95.0) -> neutral1_50 (tone 95); surface_1 and surface_P #ffffff -> neutral1_10 (tone
//        99: white cannot carry a tint, the page/card gap narrows from 5 to 4 L*, the elevation order stays);
//        surface_2 #80e5e9ef (50% alpha) -> neutral1_100 at lStar 92.2 and alpha 0.502.
// Night: surface_1 #171c1f (L* 9.9) -> neutral1_900 (tone 10); surface_P and primary_variant (the dark toolbar)
//        #272c32 (L* 17.8) -> neutral1_800 at lStar 17.8. surface_0 stays #000000 (black cannot be tinted) and
//        surface_2 #80000000 stays; both are only checked.
// Not touched: meaning colours, text colours, the legacy sofa*/k_* greys, the unused surface_1_0/_35/_40, the
// optional neutral_highlight, hard-coded colours in drawables and widgets.
// AMOLED black rewrites the same night surface tokens in values-night, which a night-v31 entry outranks on Android
// 12+, so the two patches are refused together, in either order, with one clear message. "Accent colours" is
// independent (disjoint tokens) and combines; both append to values-v31 and values-night-v31 (ResourceColours.kt).

private const val DAY_COLORS = "res/values/colors.xml"
private const val NIGHT_COLORS = "res/values-night/colors.xml"
private const val DAY_V31 = "res/values-v31/colors.xml"
private const val NIGHT_V31 = "res/values-night-v31/colors.xml"

/** Written only by this patch: the AMOLED black patch looks for it to refuse the combination. */
internal const val BACKGROUNDS_MARKER = "res/color-night-v31/surface_P.xml"

internal const val BACKGROUNDS_NAME = "Material You backgrounds"

internal const val BACKGROUNDS_AMOLED_CONFLICT =
    "\"$BACKGROUNDS_NAME\" and \"AMOLED black\" cannot be used together: both set the dark surface colours. Use one of them."

/** The Material tone (= CIE L*) of each `system_neutral1_<step>` this patch uses: 10 is tone 99, 50 is 95, 100 is 90, 800 is 20, 900 is 10. */
internal val NEUTRAL1_TONE_LSTAR: Map<Int, Double> = mapOf(10 to 99.0, 50 to 95.0, 100 to 90.0, 800 to 20.0, 900 to 10.0)

/**
 * One surface token: its stock value (`#rrggbb` or `#aarrggbb`), the system_neutral1 step it maps to and, when the
 * step's tone is not the stock L*, the L* the colour state list sets. The L* it ends up with is [writtenLStar].
 */
internal class SurfaceToken(val name: String, val stock: String, val night: Boolean, val step: Int, val lStar: Double? = null) {
    val stockAlpha: Int get() = stock.removePrefix("#").let { if (it.length == 8) it.substring(0, 2).toInt(16) else 0xFF }
    val stockRgb: Int get() = parseHex(stock.removePrefix("#").takeLast(6))!!
    val stockLStar: Double get() = lStar(stockRgb)
    val writtenLStar: Double get() = lStar ?: NEUTRAL1_TONE_LSTAR.getValue(step)
    val reference: String get() = "@android:color/system_neutral1_$step"

    /** A `<color>` cannot carry an alpha or an L* on a reference; a colour state list can (API 31). */
    val needsStateList: Boolean get() = lStar != null || stockAlpha != 0xFF
}

internal val DAY_SURFACES = listOf(
    SurfaceToken("surface_0", "#edf1f6", night = false, step = 50),
    SurfaceToken("surface_1", "#ffffff", night = false, step = 10),
    SurfaceToken("surface_P", "#ffffff", night = false, step = 10),
    SurfaceToken("surface_2", "#80e5e9ef", night = false, step = 100, lStar = 92.2),
)

internal val NIGHT_SURFACES = listOf(
    SurfaceToken("surface_1", "#171c1f", night = true, step = 900),
    SurfaceToken("surface_P", "#272c32", night = true, step = 800, lStar = 17.8),
    SurfaceToken("primary_variant", "#272c32", night = true, step = 800, lStar = 17.8),
)

/** Night tokens that stay as they are; only checked, so the stack of tones the patch assumes still holds. */
internal val NIGHT_KEPT = mapOf("surface_0" to "#000000", "surface_2" to "#80000000")

/** The colour state list of [token]: `android:alpha` only when the stock colour has one, `android:lStar` only when set. */
internal fun SurfaceToken.stateList(): String {
    val alpha = if (stockAlpha != 0xFF) "android:alpha=\"${"%.3f".format(Locale.ROOT, stockAlpha / 255.0)}\" " else ""
    val l = lStar?.let { " android:lStar=\"${"%.1f".format(Locale.ROOT, it)}\"" }.orEmpty()
    return "<selector xmlns:android=\"http://schemas.android.com/apk/res/android\">\n" +
        "    <item ${alpha}android:color=\"$reference\"$l />\n" +
        "</selector>\n"
}

private fun SurfaceToken.stateListPath() = "res/color${if (night) "-night" else ""}-v31/$name.xml"

/** AMOLED black's dark surface values (see AmoledBlackPatch.kt); finding one in values-night means AMOLED ran first. */
private val AMOLED_VALUES = mapOf("surface_1" to "#0a0a0a", "surface_P" to "#141414")

/** True when [nightColorsXml] already holds an AMOLED black surface value. */
internal fun hasAmoledSurfaces(nightColorsXml: String): Boolean = AMOLED_VALUES.any { (name, value) ->
    Regex("<color name=\"$name\">\\s*(#[0-9a-fA-F]+)\\s*</color>").find(nightColorsXml)
        ?.groupValues?.get(1)?.opaqueColor() == value
}

private fun ResourcePatchContext.checkStock() {
    // The AMOLED black patch may have run first: its values are in the decoded night file by now.
    decode(NIGHT_COLORS)
    if (hasAmoledSurfaces(get(NIGHT_COLORS).readText())) throw PatchException(BACKGROUNDS_AMOLED_CONFLICT)
    recolourFile(DAY_COLORS, DAY_SURFACES.associate { it.name to (it.stock to null) })
    recolourFile(NIGHT_COLORS, NIGHT_SURFACES.associate { it.name to (it.stock to null) } + NIGHT_KEPT.mapValues { it.value to null })
}

@Suppress("unused")
val materialYouBackgroundsPatch = resourcePatch(
    name = BACKGROUNDS_NAME,
    description = "Tints the backgrounds with your wallpaper colours on Android 12+.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_SOFASCORE)

    execute {
        // Every stock value is checked first (a palette rework fails the patch instead of tinting something else).
        checkStock()

        addColours(DAY_V31, DAY_SURFACES.filter { !it.needsStateList }.associate { it.name to it.reference })
        addColours(NIGHT_V31, NIGHT_SURFACES.filter { !it.needsStateList }.associate { it.name to it.reference })
        for (token in DAY_SURFACES + NIGHT_SURFACES) {
            if (token.needsStateList) writeNewResource(token.stateListPath(), token.stateList())
        }
    }
}
