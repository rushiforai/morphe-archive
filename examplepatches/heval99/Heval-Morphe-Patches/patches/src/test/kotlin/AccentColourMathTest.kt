import app.template.patches.sofascore.misc.theme.ACCENT_TOKENS
import app.template.patches.shared.misc.theme.CLUB_COLOURS
import app.template.patches.shared.misc.theme.DAY_SURFACE
import app.template.patches.sofascore.misc.theme.MATERIAL_YOU_NIGHT_TONE
import app.template.patches.shared.misc.theme.MIN_CONTRAST
import app.template.patches.shared.misc.theme.MIN_LABEL_CONTRAST
import app.template.patches.shared.misc.theme.NIGHT_LABEL
import app.template.patches.shared.misc.theme.NIGHT_SURFACE
import app.template.patches.shared.misc.theme.accent
import app.template.patches.sofascore.misc.theme.accentForScheme
import app.template.patches.shared.misc.theme.argb
import app.template.patches.shared.misc.theme.contrast
import app.template.patches.sofascore.misc.theme.dayValue
import app.template.patches.shared.misc.theme.deriveAccent
import app.template.patches.shared.misc.theme.fromHsl
import app.template.patches.shared.misc.theme.hex
import app.template.patches.sofascore.misc.theme.nightValue
import app.template.patches.shared.misc.theme.parseHex
import app.template.patches.shared.misc.theme.toHsl
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/** The colour math and the club table of the Sofascore "Accent colours" patch (no APK needed). */
class AccentColourMathTest {

    private fun club(name: String) = CLUB_COLOURS.single { it.name == name }

    @Test
    fun `hex parsing accepts exactly six digits`() {
        assertEquals(0x2E7D32, parseHex("#2E7D32"))
        assertEquals(0x2E7D32, parseHex(" 2e7d32 "))
        for (bad in listOf(null, "", "#fff", "#12345", "#1234567", "#GG0000", "red", "#2E7D32FF")) {
            assertNull(parseHex(bad), "$bad")
        }
    }

    @Test
    fun `contrast matches the WCAG reference values`() {
        assertEquals(21.0, contrast(0x000000, 0xFFFFFF), 0.001)
        assertEquals(1.0, contrast(0x808080, 0x808080), 0.001)
    }

    @Test
    fun `HSL round trip keeps a colour`() {
        for (rgb in listOf(0xEF0107, 0x132257, 0x6CABDD, 0x808080, 0x000000, 0xFFFFFF)) {
            val back = fromHsl(toHsl(rgb))
            assertEquals(rgb, back, "${hex(rgb)} -> ${hex(back)}")
        }
    }

    @Test
    fun `every club accent is readable in both modes`() {
        for (club in CLUB_COLOURS) {
            val accent = club.accent()
            assertTrue(contrast(accent.day, DAY_SURFACE) >= MIN_CONTRAST, "${club.name} day ${hex(accent.day)}")
            // The night accent must read on the surface AND keep the label on it readable.
            assertTrue(contrast(accent.night, NIGHT_SURFACE) >= MIN_CONTRAST, "${club.name} night ${hex(accent.night)}")
            assertTrue(contrast(accent.night, NIGHT_LABEL) >= MIN_LABEL_CONTRAST, "${club.name} night label ${hex(accent.night)}")
        }
    }

    @Test
    fun `the table has the sixteen clubs, valid hex, one line each`() {
        assertEquals(16, CLUB_COLOURS.size)
        assertEquals(16, CLUB_COLOURS.map { it.name }.toSet().size)
        for (club in CLUB_COLOURS) {
            assertTrue(parseHex(club.primary) != null, "${club.name} primary")
            assertTrue(club.secondary == null || parseHex(club.secondary) != null, "${club.name} secondary")
        }
        assertEquals("#010E80", club("Inter").primary)
        assertEquals("#8E1F2F", club("Roma").primary)
    }

    @Test
    fun `a readable primary is not changed`() {
        // Liverpool red passes on the day surface as it is; its night accent is lighter.
        val liverpool = club("Liverpool").accent()
        assertEquals(0xC8102E, liverpool.day)
        assertTrue(toHsl(liverpool.night).l > toHsl(0xC8102E).l)
        assertEquals(toHsl(0xC8102E).h, toHsl(liverpool.night).h, 3.0)
    }

    @Test
    fun `black stays black by day and becomes light grey at night`() {
        val juventus = club("Juventus").accent()
        assertEquals(0x000000, juventus.day)
        val night = juventus.night
        assertTrue((night shr 16) == (night shr 8 and 0xFF) && (night shr 8 and 0xFF) == (night and 0xFF), "grey: ${hex(night)}")
        assertTrue((night and 0xFF) in 0x90..0xB0, "light grey, not white: ${hex(night)}")
        // Newcastle's near-black primary also stays on the primary (both colours are neutral).
        val newcastle = club("Newcastle").accent()
        assertEquals(0x241F20, newcastle.day)
        assertTrue(toHsl(newcastle.night).l > 0.5)
    }

    @Test
    fun `navy becomes a readable light blue at night`() {
        for (name in listOf("Tottenham", "Inter")) {
            val accent = club(name).accent()
            val hsl = toHsl(accent.night)
            assertTrue(hsl.l > 0.5 && hsl.s > 0.5, "$name night ${hex(accent.night)}")
            assertTrue((accent.night and 0xFF) > (accent.night shr 16), "$name night ${hex(accent.night)} is blue")
        }
    }

    @Test
    fun `a light primary is darkened by day`() {
        val city = club("Manchester City").accent()
        assertTrue(toHsl(city.day).l < toHsl(0x6CABDD).l)
        // #6CABDD reads on the surface but gives the label only 2.4:1, so it is darkened at night too.
        assertTrue(contrast(0x6CABDD, NIGHT_LABEL) < MIN_LABEL_CONTRAST)
        assertTrue(toHsl(city.night).l < toHsl(0x6CABDD).l)
    }

    @Test
    fun `a neutral primary uses a colourful secondary, two neutrals stay monochrome`() {
        assertEquals(deriveAccent(0x2E7D32), deriveAccent(0x000000, 0x2E7D32))
        assertEquals(deriveAccent(0x000000), deriveAccent(0x000000, 0xFFFFFF))
        assertEquals(deriveAccent(0x2E7D32), deriveAccent(0x2E7D32, 0xFF0000)) // a colourful primary wins
    }

    @Test
    fun `the day variant is darker than the day accent`() {
        val accent = club("Arsenal").accent()
        assertTrue(toHsl(accent.dayVariant).l < toHsl(accent.day).l)
    }

    @Test
    fun `custom colours are validated and derived`() {
        assertThrows(Exception::class.java) { accentForScheme("Custom colour", "banana") }
        assertThrows(Exception::class.java) { accentForScheme("Custom colour", null) }
        assertThrows(Exception::class.java) { accentForScheme("Nowhere United", null) }
        assertNull(accentForScheme("Material You (Android 12+)", null))
        assertEquals(deriveAccent(0xFF0000), accentForScheme("Custom colour", "#ff0000"))
        // Pure red does not reach 4.5:1 on the day surface, so the day accent is darker.
        assertTrue(toHsl(accentForScheme("Custom colour", "#FF0000")!!.day).l < 0.5)
    }

    @Test
    fun `tokens keep their stock alpha`() {
        val accent = club("Chelsea").accent()
        val byName = ACCENT_TOKENS.associateBy { it.name }
        assertEquals(argb(0x1A, accent.day).let { it }, byName.getValue("primary_default_10").dayValue(accent))
        assertEquals(argb(0x1A, accent.night), byName.getValue("primary_default_10").nightValue(accent))
        assertEquals(argb(0x26, accent.day), byName.getValue("primary_highlight").dayValue(accent))
        assertEquals(argb(0x40, accent.night), byName.getValue("primary_highlight").nightValue(accent))
        assertEquals(argb(0x00, accent.day), byName.getValue("primary_default_0").dayValue(accent))
        assertNull(byName.getValue("primary_default_0").nightValue(accent))
        assertNull(byName.getValue("primary_variant").nightValue(accent)) // the night grey is not an accent
        assertEquals(hex(accent.dayVariant), byName.getValue("primary_variant").dayValue(accent))
        assertEquals(hex(accent.day), byName.getValue("primary_default").dayValue(accent))
    }

    @Test
    fun `golden values pin the rule`() {
        fun check(name: String, accent: app.template.patches.shared.misc.theme.Accent, day: Int, night: Int) {
            assertEquals(hex(day), hex(accent.day), "$name day")
            assertEquals(hex(night), hex(accent.night), "$name night")
        }
        // Computed independently with a second implementation (a Python script with its own WCAG and HSL code).
        check("Chelsea", club("Chelsea").accent(), 0x034694, 0x3A93FB)
        check("Liverpool", club("Liverpool").accent(), 0xC8102E, 0xF26078)
        check("Manchester City", club("Manchester City").accent(), 0x2871AC, 0x4B98D5)
        check("Custom #FF8800", deriveAccent(0xFF8800), 0xA65800, 0xDF7700)
        check("Custom #FFFF00", deriveAccent(0xFFFF00), 0x707000, 0x989800)
        check("Juventus", club("Juventus").accent(), 0x000000, 0x929292)
        check("Newcastle", club("Newcastle").accent(), 0x241F20, 0x9E8E91)
        check("Tottenham", club("Tottenham").accent(), 0x132257, 0x768EE1)
        check("Inter", club("Inter").accent(), 0x010E80, 0x7A88FE)
        // White comes down to the same light grey black comes up to.
        assertEquals(0x929292, deriveAccent(0xFFFFFF).night)
        // A hue where no lightness meets both night targets (the documented best-compromise fallback): found by a
        // second implementation (surface 4.579:1, label 2.998:1, i.e. the label a hair under 3.0).
        assertEquals(hex(0xA29500), hex(deriveAccent(0xFFEA00).night), "yellow-green fallback night")
    }

    @Test
    fun `the Material You night tone is 400`() {
        assertEquals(400, MATERIAL_YOU_NIGHT_TONE)
        // The framework's default palette (android-35 data/res/values/colors.xml): tone 400 #7A90C8 keeps the label
        // readable (3.1:1) and reads 4.46:1 on the night surface (the accepted compromise); tone 200 #B0C6FF gave the label 1.7:1.
        assertTrue(contrast(0x7A90C8, NIGHT_LABEL) >= MIN_LABEL_CONTRAST)
        assertTrue(contrast(0x7A90C8, NIGHT_SURFACE) in 4.4..4.5)
        assertTrue(contrast(0xB0C6FF, NIGHT_LABEL) < 2.0)
    }

    @Test
    fun `FotMob surfaces give black-label night accents`() {
        // Independent golden values (WCAG, 0.5% day steps, 0.25% night grid) for FotMob: day vs #e8e8e8, night vs #333333 and a black label.
        val surfaces = app.template.patches.shared.misc.theme.AccentSurfaces(day = 0xE8E8E8, night = 0x333333, nightLabel = 0x000000, minLabelContrast = 4.5)
        val chelsea = club("Chelsea").accent(surfaces)
        assertEquals("#034694", hex(chelsea.day))
        assertEquals("#4b9dfb", hex(chelsea.night))
        val custom = deriveAccent(parseHex("#2E7D32")!!, surfaces = surfaces)
        assertEquals("#2c7730", hex(custom.day))
        assertEquals("#41b046", hex(custom.night))
        assertTrue(contrast(chelsea.night, 0x333333) >= 4.5 && contrast(chelsea.night, 0x000000) >= 4.5)
    }

    @Test
    fun `FotMob night variant is dimmer but readable and its errors are loud`() {
        val surfaces = app.template.patches.shared.misc.theme.AccentSurfaces(day = 0xE8E8E8, night = 0x333333, nightLabel = 0x000000, minLabelContrast = 4.5)
        // Golden values (80% lightness, raised until 3:1 on #333333), computed outside this code base.
        assertEquals("#0b7afa", hex(app.template.patches.shared.misc.theme.nightVariant(0x4B9DFB, surfaces)))
        assertEquals("#348d38", hex(app.template.patches.shared.misc.theme.nightVariant(0x41B046, surfaces)))
        for (club in CLUB_COLOURS) {
            val accent = club.accent(surfaces)
            val variant = app.template.patches.shared.misc.theme.nightVariant(accent.night, surfaces)
            assertTrue(contrast(variant, 0x333333) >= 2.95, "${club.name} variant on the night surface")
            assertTrue(contrast(variant, 0x000000) >= 4.5, "${club.name} variant under a black label")
            assertTrue(variant != accent.night, "${club.name}: variant differs from the night accent")
        }
        val patchException = app.morphe.patcher.patch.PatchException::class.java
        assertThrows(patchException) { app.template.patches.fotmob.misc.theme.accentForScheme("Nowhere FC", null) }
        assertThrows(patchException) { app.template.patches.fotmob.misc.theme.accentForScheme("Custom colour", "green") }
        assertThrows(patchException) { app.template.patches.fotmob.misc.theme.accentForScheme("Custom colour", null) }
        assertThrows(patchException) { app.template.patches.fotmob.misc.theme.accentForScheme("Material You (Android 12+)", null) }
    }
}
