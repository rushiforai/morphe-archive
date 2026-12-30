package app.southstar21.extension.shared.settings;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;
import java.util.Collections;
import java.util.Locale;
import java.util.Map;

import org.junit.After;
import org.junit.Test;

public class TrTest {
    @After
    public void backToEnglish() {
        Tr.use(null, "en");
    }

    @Test
    public void pickerOrderIsAlphabeticalByEnglishName() {
        java.util.List<String> order = Tr.pickerOrder();
        assertEquals(Arrays.asList("ar", "hy", "az", "bg"), order.subList(0, 4));
        assertTrue(order.indexOf("en") < order.indexOf("et"));
        assertTrue(order.indexOf("pt") < order.indexOf("pt-PT"));
        assertEquals("Turkish, Türkçe", Tr.fullName("tr"));
        assertEquals("English", Tr.fullName("en"));
        assertEquals("Portuguese (Brazil)", Tr.englishName("pt"));
        assertEquals("Portuguese (Portugal)", Tr.englishName("pt-PT"));
    }

    @Test
    public void englishIsTheKeyAndTheFallback() {
        Tr.use(null, "en");
        assertFalse(Tr.translated());
        assertEquals("Reset to defaults", Tr.t("Reset to defaults"));
        assertEquals("3 more", Tr.f("%s more", 3));
        assertNull(Tr.t((String) null));
    }

    @Test
    public void turkishComesFromTheBuiltTable() {
        Tr.use(null, "tr");
        assertTrue(Tr.translated());
        assertEquals("tr", Tr.code());
        assertEquals("Kapalı", Tr.t("Off"));
        assertEquals("3 tane daha", Tr.f("%s more", 3));
        assertEquals("1 yıldız", Tr.n(1, "1 star", "%s stars"));
        assertEquals("4 yıldız", Tr.n(4, "1 star", "%s stars"));
        // Not in the table: as it is.
        assertEquals("Someone's theme name", Tr.t("Someone's theme name"));
    }

    @Test
    public void aRegionFallsBackToItsLanguage() {
        assertEquals("tr", Tr.codeFor(Locale.forLanguageTag("tr-TR")));
        assertNull(Tr.codeFor(Locale.forLanguageTag("xx")));
    }

    @Test
    public void styledTextIsLeftAlone() {
        Tr.use(null, "tr");
        StringBuilder styled = new StringBuilder("Off");
        assertSame(styled, Tr.t((CharSequence) styled));
    }

    @Test
    public void aBrokenTranslationStillFormatsTheEnglish() {
        // A translation that lost its placeholder can't reach the table (the build drops it), but a
        // format that throws must not take the menu down either.
        assertEquals("100% sure", Tr.f("100% sure"));
    }

    @Test
    public void listsJoinWithAnd() {
        assertEquals("", Tr.list(Collections.emptyList()));
        assertEquals("a", Tr.list(Collections.singletonList("a")));
        assertEquals("a and b", Tr.list(Arrays.asList("a", "b")));
        assertEquals("a, b and c", Tr.list(Arrays.asList("a", "b", "c")));
        Tr.use(null, "tr");
        assertEquals("a, b ve c", Tr.list(Arrays.asList("a", "b", "c")));
    }

    @Test
    public void pathsTranslateWholeOrStepByStep() {
        Tr.use(null, "tr");
        assertEquals("Görünüm > Stil", Tr.path("Look > Style"));
        assertEquals("Navigation Bar > Reels camı", Tr.path("Navigation bar > Reels glass"));
    }

    @Test
    public void flagsComeFromTheRegionOrTheLanguage() {
        assertEquals("\uD83C\uDDF9\uD83C\uDDF7", Tr.flag("tr"));
        assertEquals("\uD83C\uDDEC\uD83C\uDDE7", Tr.flag("en"));
        assertEquals("\uD83C\uDDE7\uD83C\uDDF7", Tr.flag("pt-BR"));
        assertEquals("\uD83C\uDDE9\uD83C\uDDEA", Tr.flag("de"));
        assertEquals("", Tr.flag("fil"));
        assertEquals("\uD83C\uDDF5\uD83C\uDDF9", Tr.flag("pt-PT"));
        assertEquals("\uD83C\uDDE7\uD83C\uDDF7", Tr.flag("pt"));
        assertEquals("\uD83C\uDDE6\uD83C\uDDFF", Tr.flag("az"));
    }

    @Test
    public void parseReadsPairs() {
        Map<String, String> m = Tr.parse(new String[]{"a\u0001b\u0001c", "\u0001d\u0001"});
        assertEquals("b", m.get("a"));
        assertEquals("d", m.get("c"));
        assertEquals(2, m.size());
    }
}
