package dev.jason.gboardpatches.extension.advancedvoice;
import org.junit.*;
import java.lang.reflect.Method;
import java.util.*;
import static org.junit.Assert.*;
public final class GboardOfflineSpeechLanguageFormatterTest {
    @Test public void formatsDeduplicatesAndSortsInstalledLanguageTags() throws Exception {
        assertEquals(Arrays.asList("English (United States)", "Japanese (Japan)"), format(Arrays.asList("ja-JP", "en-US", "en-US"), Locale.US));
    }
    @Test public void ignoresMissingAndUndeterminedLanguageTags() throws Exception {
        assertEquals(Collections.emptyList(), format(Arrays.asList("", "und", null), Locale.US));
    }
    @SuppressWarnings("unchecked") private static List<String> format(List<String> tags, Locale locale) throws Exception {
        try {
            Class<?> formatter = Class.forName("dev.jason.gboardpatches.extension.advancedvoice." + "GboardOfflineSpeechLanguageFormatter");
            Method method = formatter.getMethod("format", List.class, Locale.class); return (List<String>) method.invoke(null, tags, locale);
        } catch (ClassNotFoundException exception) { fail("GboardOfflineSpeechLanguageFormatter is missing"); return Collections.emptyList(); }
    }
}
