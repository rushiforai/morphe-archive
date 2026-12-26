package app.danielthemaniel.patches.crossplay

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch

// =====================================================================================
// Dark Theme — com.nytimes.wordgame 2.39.0
//
// Where the colours actually come from (measured, after several wrong guesses + a magenta
// diagnostic): the UI is Compose; its colours are NOT resource colours (no values-night),
// NOT the ep1/ze5 theme bundle, and NOT selected via isSystemInDarkTheme. EVERY colour —
// backgrounds included — is constructed through the sRGB Color(long)/Color(int) builders:
//         jpd.g(J)J   (shl-long 32) — 1,133 call sites across 56 files
//         jpd.e(I)J   (int-to-long, shl-long 32) — 61 call sites
// Palettes like qo1 build every entry as `const-wide 0xffRRGGBB -> jpd.g`. So these two
// methods are the single chokepoint for the app's entire colour set (the diagnostic that
// painted both builders' output magenta turned every surface magenta, confirming it).
//
// This patch routes the raw 0xAARRGGBB argument of both builders through the extension
// MaterialYou.mapInt(), which inverts lightness (light bg -> dark, dark text -> light) while
// keeping hue/saturation — see the extension. Editing the two builder methods once recolours
// all ~1,200 call sites at a stroke.
//
// No init()/onCreate hook: the transform is Context-free, so it is correct even for colours
// built in a palette's <clinit> (which runs before Application.onCreate). An earlier
// Monet-ramp version needed a cached Context and so left early-built surfaces un-inverted.
//
// Register notes:
//   - jpd.g(J)J has .locals 1; the long arg is p0:p1. We remap in place before the shift.
//   - jpd.e(I)J has .locals 2; the int arg is p0.
//
// NOTE: jpd/g/e are 2.39.0 R8 names; re-find on version bumps — the static (J)J / (I)J
// methods whose body is just `shl-long 0x20` (optionally int-to-long first) returning the
// shifted value (Compose sRGB Color()).
// =====================================================================================

private const val COLOR_BUILDER = "Ljpd;"
private const val EXT = "Lapp/danielthemaniel/patches/crossplay/extension/MaterialYou;"

// androidx WindowInsetsControllerCompat impls (obfuscated, 2.39.0): amd = API 30+,
// cmd = API 31+/35. Both carry setAppearanceLightStatusBars as method A(Z)V.
private val STATUS_BAR_IMPLS = listOf("Lamd;", "Lcmd;")

@Suppress("unused")
val materialYouDarkThemePatch = patch(
    name = "Material You Dark Theme",
    description = "Recolors Crossplay dark and tinted to your wallpaper's Material You palette, by " +
        "remapping every Compose color at the two Color() builders the whole app constructs colors " +
        "through, and forces white status-bar icons to match. Requires Android 12+ for dynamic colors.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CROSSPLAY)

    // Merge the MaterialYou extension (app.danielthemaniel.patches.crossplay.extension.*).
    extendWith("extensions/crossplay.dex")

    execute {
        val builder = mutableClassDefBy(COLOR_BUILDER)

        // Color(long): remap the raw argb before it is shifted into a Compose Color.
        builder.methods
            .first {
                it.name == "g" &&
                    it.parameterTypes.size == 1 &&
                    it.parameterTypes[0] == "J" &&
                    it.returnType == "J"
            }
            .addInstructions(
                0,
                """
                invoke-static { p0, p1 }, $EXT->map(J)J
                move-result-wide p0
                """.trimIndent(),
            )

        // Color(int): remap the raw argb int.
        builder.methods
            .first {
                it.name == "e" &&
                    it.parameterTypes.size == 1 &&
                    it.parameterTypes[0] == "I" &&
                    it.returnType == "J"
            }
            .addInstructions(
                0,
                """
                invoke-static { p0 }, $EXT->mapInt(I)I
                move-result p0
                """.trimIndent(),
            )

        // Force WHITE status-bar icons. The app asks for DARK status-bar icons (it still
        // thinks it is in light mode), which are invisible on the dark theme. The androidx
        // WindowInsetsControllerCompat.setAppearanceLightStatusBars(boolean) implementation is
        // method A(Z)V on the API 30+ impl (amd) and the API 31+/35 impl (cmd, the one used on
        // this device). Forcing the argument to false always clears the light-status-bar
        // appearance bit -> light (white) icons, whatever the app requests.
        for (impl in STATUS_BAR_IMPLS) {
            runCatching {
                mutableClassDefBy(impl).methods
                    .first {
                        it.name == "A" &&
                            it.parameterTypes.size == 1 &&
                            it.parameterTypes[0] == "Z" &&
                            it.returnType == "V"
                    }
                    .addInstructions(0, "const/4 p1, 0x0")
            }
        }

        // No init() hook: the recolor is Context-free, so it is correct even for colours
        // built in a palette's <clinit> (which runs before Application.onCreate).
    }
}
