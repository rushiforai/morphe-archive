package app.morphe.extension.swiftkey;

import org.junit.After;
import org.junit.Test;
import java.util.Locale;
import static org.junit.Assert.assertEquals;

public class I18nTest {
    private final Locale defaultLocale = Locale.getDefault();

    @After public void restoreLocale() {
        Locale.setDefault(defaultLocale);
    }

    @Test public void russianUkrainianAndBelarusianKeepRussian() {
        assertEquals("ru", I18n.uiLanguage("ru"));
        assertEquals("ru", I18n.uiLanguage("uk"));
        assertEquals("ru", I18n.uiLanguage("be"));
    }

    @Test public void spanishGetsSpanishAndEverythingElseEnglish() {
        assertEquals("es", I18n.uiLanguage("es"));
        assertEquals("en", I18n.uiLanguage("en"));
        assertEquals("en", I18n.uiLanguage("de"));
        assertEquals("en", I18n.uiLanguage(""));
    }

    @Test public void trPicksTheDeviceLanguage() {
        Locale.setDefault(new Locale("ru", "RU"));
        assertEquals("ru", I18n.tr("ru", "en", "es"));
        Locale.setDefault(new Locale("es", "MX"));
        assertEquals("es", I18n.tr("ru", "en", "es"));
        Locale.setDefault(Locale.FRANCE);
        assertEquals("en", I18n.tr("ru", "en", "es"));
    }
}
