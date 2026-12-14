import app.template.patches.shared.misc.theme.contrast
import app.template.patches.shared.misc.theme.contrastOfLuminance
import app.template.patches.shared.misc.theme.lStar
import app.template.patches.shared.misc.theme.luminanceOfLStar
import app.template.patches.shared.misc.theme.luminance
import app.template.patches.sofascore.misc.theme.BACKGROUNDS_MARKER
import app.template.patches.sofascore.misc.theme.DARK_STYLE_BLACK
import app.template.patches.sofascore.misc.theme.DARK_STYLE_TINTED
import app.template.patches.sofascore.misc.theme.nightKept
import app.template.patches.sofascore.misc.theme.nightSurfaces
import app.template.patches.sofascore.misc.theme.DAY_SURFACES
import app.template.patches.sofascore.misc.theme.NEUTRAL1_TONE_LSTAR
import app.template.patches.sofascore.misc.theme.NIGHT_KEPT
import app.template.patches.sofascore.misc.theme.NIGHT_SURFACES
import app.template.patches.sofascore.misc.theme.SurfaceToken
import app.template.patches.sofascore.misc.theme.hasAmoledSurfaces
import app.template.patches.sofascore.misc.theme.stateList
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import kotlin.math.abs

/** The tone matching of the Sofascore "Material You backgrounds" patch (no APK needed). */
class MaterialYouBackgroundsTest {

    private val all = DAY_SURFACES + NIGHT_SURFACES

    /** Stock foregrounds that must keep their contrast: opaque text, accent, live red and home green, per mode. */
    private val dayForegrounds = mapOf("n_lv_1" to 0x222226, "primary_default" to 0x374DF5, "live" to 0xCB1818, "home_primary" to 0x0BB32A)
    private val nightForegrounds = mapOf("n_lv_1" to 0xECEDEF, "primary_default" to 0x7A84FF, "live" to 0xE73B3B, "home_primary" to 0x46C252)

    private fun SurfaceToken.isWhite() = stockLStar > 99.9

    @Test
    fun `L star helpers match the CIE reference values`() {
        assertEquals(100.0, lStar(0xFFFFFF), 0.001)
        assertEquals(0.0, lStar(0x000000), 0.001)
        assertEquals(94.98, lStar(0xEDF1F6), 0.01)
        assertEquals(17.75, lStar(0x272C32), 0.01)
        for (l in listOf(5.0, 17.8, 50.0, 92.2, 99.0)) assertEquals(l, lStar(grey(l)), 0.4, "grey $l")
        assertEquals(luminance(0x808080), luminanceOfLStar(lStar(0x808080)), 1e-9)
    }

    private fun grey(l: Double): Int {
        val y = luminanceOfLStar(l)
        val c = if (y <= 0.0031308) 12.92 * y else 1.055 * Math.pow(y, 1 / 2.4) - 0.055
        val v = Math.round(c * 255).toInt()
        return (v shl 16) or (v shl 8) or v
    }

    @Test
    fun `every written L star is the stock L star`() {
        for (token in all) {
            val written = token.writtenLStar
            when {
                // Colour state lists carry the stock L* itself.
                token.lStar != null -> assertEquals(token.stockLStar, written, 0.1, "${token.name} (night=${token.night}) lStar")
                // A plain reference takes the tone of its step: exact tone, within 0.15 of the stock L*.
                !token.isWhite() -> assertEquals(token.stockLStar, written, 0.15, "${token.name} (night=${token.night}) tone")
                // White cannot carry a tint: tone 99 is the lightest step that can.
                else -> assertEquals(99.0, written, 0.0, "${token.name} white maps to tone 99")
            }
            assertTrue(token.step in NEUTRAL1_TONE_LSTAR, "${token.name} uses an unknown step ${token.step}")
        }
    }

    @Test
    fun `contrast against the stock foregrounds is preserved`() {
        for (token in all.filter { it.stockAlpha == 0xFF && it.name != "primary_variant" }) {
            val foregrounds = if (token.night) nightForegrounds else dayForegrounds
            for ((name, rgb) in foregrounds) {
                val stock = contrast(rgb, token.stockRgb)
                val written = contrastOfLuminance(luminance(rgb), luminanceOfLStar(token.writtenLStar))
                // Equal L* means equal luminance, so equal contrast; the plain tones are up to 0.15 L* off (about
                // 0.2 percent), and white (tone 99) loses about 2.5 percent against the stock white.
                val tolerance = if (token.isWhite()) 0.03 else 0.005
                assertTrue(abs(written - stock) / stock <= tolerance, "${token.name} (night=${token.night}) vs $name: stock $stock, written $written")
                if (stock >= 4.5) assertTrue(written >= 4.5, "${token.name} vs $name falls below 4.5:1 ($written)")
            }
        }
    }

    @Test
    fun `the state list tokens keep the contrast to 0_02`() {
        for (token in all.filter { it.lStar != null && it.stockAlpha == 0xFF }) {
            val foregrounds = if (token.night) nightForegrounds else dayForegrounds
            for ((name, rgb) in foregrounds) {
                val stock = contrast(rgb, token.stockRgb)
                val written = contrastOfLuminance(luminance(rgb), luminanceOfLStar(token.writtenLStar))
                assertEquals(stock, written, 0.02, "${token.name} vs $name")
            }
        }
    }

    @Test
    fun `the elevation order is kept`() {
        fun day(name: String) = DAY_SURFACES.single { it.name == name }.writtenLStar
        fun night(name: String) = NIGHT_SURFACES.single { it.name == name }.writtenLStar
        assertTrue(day("surface_0") < day("surface_1"), "day page below cards")
        assertTrue(day("surface_1") <= day("surface_P"), "day cards at or below elevated surfaces")
        assertTrue(day("surface_1") - day("surface_0") >= 3.9, "day page/card gap stays visible (4 L*)")
        // Night: the page background stays #000000 (L* 0), cards tone 10, elevated surfaces and the toolbar 17.8.
        assertEquals(0.0, lStar(0x000000), 0.0)
        assertEquals("#000000", NIGHT_KEPT.getValue("surface_0"))
        assertTrue(0.0 < night("surface_1") && night("surface_1") < night("surface_P"), "night page < cards < elevated")
        assertEquals(night("surface_P"), night("primary_variant"), 0.0)
    }

    @Test
    fun `golden colour state lists`() {
        val head = "<selector xmlns:android=\"http://schemas.android.com/apk/res/android\">\n"
        assertEquals(
            head + "    <item android:alpha=\"0.502\" android:color=\"@android:color/system_neutral1_100\" android:lStar=\"92.2\" />\n</selector>\n",
            DAY_SURFACES.single { it.name == "surface_2" }.stateList(),
        )
        assertEquals(
            head + "    <item android:color=\"@android:color/system_neutral1_800\" android:lStar=\"17.8\" />\n</selector>\n",
            NIGHT_SURFACES.single { it.name == "surface_P" }.stateList(),
        )
        assertEquals(
            NIGHT_SURFACES.single { it.name == "surface_P" }.stateList(),
            NIGHT_SURFACES.single { it.name == "primary_variant" }.stateList(),
        )
        assertEquals(
            listOf("surface_0" to "@android:color/system_neutral1_50", "surface_1" to "@android:color/system_neutral1_10", "surface_P" to "@android:color/system_neutral1_10"),
            DAY_SURFACES.filter { !it.needsStateList }.map { it.name to it.reference },
        )
        assertEquals(listOf("surface_1" to "@android:color/system_neutral1_900"), NIGHT_SURFACES.filter { !it.needsStateList }.map { it.name to it.reference })
    }

    @Test
    fun `tinted page mapping and its marker`() {
        val tinted = nightSurfaces(DARK_STYLE_TINTED).associateBy { it.name }
        assertEquals("@android:color/system_neutral1_900", tinted.getValue("surface_0").reference)
        assertEquals("@android:color/system_neutral2_800", tinted.getValue("surface_1").reference)
        assertEquals("@android:color/system_neutral2_700", tinted.getValue("surface_P").reference)
        assertEquals("@android:color/system_neutral1_900", tinted.getValue("primary_variant").reference)
        assertEquals(20.0, tinted.getValue("surface_1").writtenLStar, 0.0)
        // surface_P is a state list in both styles so the AMOLED marker file is written; the others are plain references.
        assertTrue(tinted.getValue("surface_P").needsStateList)
        assertEquals("surface_P", BACKGROUNDS_MARKER.substringAfterLast('/').removeSuffix(".xml"))
        assertEquals(
            "<selector xmlns:android=\"http://schemas.android.com/apk/res/android\">\n    <item android:color=\"@android:color/system_neutral2_700\" />\n</selector>\n",
            tinted.getValue("surface_P").stateList(),
        )
        assertEquals(listOf("surface_0", "surface_1", "primary_variant"), tinted.values.filter { !it.needsStateList }.map { it.name })
        assertEquals(mapOf("surface_2" to "#80000000"), nightKept(DARK_STYLE_TINTED))
        assertEquals(NIGHT_SURFACES, nightSurfaces(DARK_STYLE_BLACK))
        assertEquals(NIGHT_KEPT, nightKept(DARK_STYLE_BLACK))
        // The page is darker than the cards, as in the stock stack; the toolbar equals the page.
        assertTrue(tinted.getValue("surface_0").writtenLStar < tinted.getValue("surface_1").writtenLStar)
        assertEquals(tinted.getValue("surface_0").writtenLStar, tinted.getValue("primary_variant").writtenLStar, 0.0)
        // Tinted cards are lighter than stock, so contrast drops; pin the known numbers (see the 2026-12-05 report).
        val live = 0xE73B3B
        val onCard = contrastOfLuminance(luminance(live), luminanceOfLStar(20.0))
        assertTrue(onCard in 3.1..3.3, "live red on tone 20: $onCard")
        val onPage = contrastOfLuminance(luminance(0xECEDEF), luminanceOfLStar(10.0))
        assertTrue(onPage in 14.5..14.8, "primary text on tone 10: $onPage")
    }

    @Test
    fun `AMOLED black surfaces are recognised`() {
        val stock = "<resources>\n<color name=\"surface_1\">#171c1f</color>\n<color name=\"surface_P\">#272c32</color>\n</resources>"
        val amoled = "<resources>\n<color name=\"surface_1\">#0a0a0a</color>\n<color name=\"surface_P\">#141414</color>\n</resources>"
        assertFalse(hasAmoledSurfaces(stock))
        assertTrue(hasAmoledSurfaces(amoled))
        assertTrue(hasAmoledSurfaces("<color name=\"surface_P\"> #ff141414 </color>"))
    }
}
