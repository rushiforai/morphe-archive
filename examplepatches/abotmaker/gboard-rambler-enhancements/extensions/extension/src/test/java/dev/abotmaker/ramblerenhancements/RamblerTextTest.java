package dev.abotmaker.ramblerenhancements;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.content.res.Configuration;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.ConscryptMode;

import java.io.File;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

import javax.xml.parsers.DocumentBuilderFactory;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33, manifest = Config.NONE)
@ConscryptMode(ConscryptMode.Mode.OFF)
public final class RamblerTextTest {
    @After
    public void tearDown() {
        Context app = RuntimeEnvironment.getApplication();
        RamblerEnhancementsSettings.writeUiLanguage(app, RamblerEnhancementsSettings.UI_LANGUAGE_SYSTEM);
        RamblerWaveformRuntime.clearForTesting();
        RamblerFlagRuntime.clearForTesting();
        RamblerPreferenceLauncher.clearForTesting();
        RamblerPatchesHostBridge.clearForTesting();
        RamblerCustomInstructionRules.clearForTesting();
        RamblerTextPipeline.clearForTesting();
        RamblerDictationStats.clearForTesting();
    }

    @Test
    public void everyGeneratedStringAndPluralExistsInEnglishCatalog() throws Exception {
        int stringCount = 0;
        for (Field field : R.string.class.getDeclaredFields()) {
            if (!Modifier.isStatic(field.getModifiers()) || field.getType() != int.class) {
                continue;
            }
            if (!field.getName().startsWith("rambler_")) {
                continue;
            }
            int resId = field.getInt(null);
            String value = RamblerText.getInLanguage(resId, RamblerText.LANGUAGE_ENGLISH);
            assertNotNull("Missing English catalog entry for R.string." + field.getName(), value);
            assertFalse("Empty English catalog entry for R.string." + field.getName(), value.isEmpty());
            stringCount++;
        }
        assertTrue("Expected at least 500 extracted rambler_* strings, got " + stringCount, stringCount >= 500);

        int pluralCount = 0;
        for (Field field : R.plurals.class.getDeclaredFields()) {
            if (!Modifier.isStatic(field.getModifiers()) || field.getType() != int.class) {
                continue;
            }
            if (!field.getName().startsWith("rambler_")) {
                continue;
            }
            int resId = field.getInt(null);
            String one = RamblerTextCatalog.quantityTemplate(resId, RamblerText.LANGUAGE_ENGLISH, "one");
            String other = RamblerTextCatalog.quantityTemplate(resId, RamblerText.LANGUAGE_ENGLISH, "other");
            assertNotNull("Missing English plural 'one' for R.plurals." + field.getName(), one);
            assertNotNull("Missing English plural 'other' for R.plurals." + field.getName(), other);
            pluralCount++;
        }
        assertTrue("Expected at least 15 rambler_* plurals, got " + pluralCount, pluralCount >= 15);
    }

    @Test
    public void traditionalChineseResolvesAndFallsBackToEnglishForPartialTranslations() {
        List<String> tags = Arrays.asList(RamblerText.supportedLanguageTags());
        assertTrue("English must always be supported", tags.contains("en"));
        assertTrue("zh-Hant bundle should be supported", tags.contains("zh-Hant"));

        assertEquals("這些設定的語言", RamblerText.getInLanguage(R.string.rambler_ui_language_title, "zh-Hant"));
        assertEquals("這些設定的語言", RamblerText.getInLanguage(R.string.rambler_ui_language_title, "zh-TW"));
        assertEquals("這些設定的語言", RamblerText.getInLanguage(R.string.rambler_ui_language_title, "zh-HK"));

        // Key omitted from partial zh-Hant translation falls back to English automatically.
        assertEquals(
                "Cancel",
                RamblerText.getInLanguage(R.string.rambler_common_cancel, "zh-Hant"));
    }

    @Test
    public void slavicAndGeneralPluralCategoryRulesMatchCldr() {
        // Russian & Ukrainian: 1, 21, 101 -> one; 2-4, 22-24 -> few; 0, 5-20, 25, 111-114 -> many
        for (String lang : new String[]{"ru", "uk", "be"}) {
            assertEquals(lang + " 1", "one", RamblerText.fallbackPluralCategory(lang, 1));
            assertEquals(lang + " 21", "one", RamblerText.fallbackPluralCategory(lang, 21));
            assertEquals(lang + " 101", "one", RamblerText.fallbackPluralCategory(lang, 101));

            assertEquals(lang + " 2", "few", RamblerText.fallbackPluralCategory(lang, 2));
            assertEquals(lang + " 3", "few", RamblerText.fallbackPluralCategory(lang, 3));
            assertEquals(lang + " 4", "few", RamblerText.fallbackPluralCategory(lang, 4));
            assertEquals(lang + " 22", "few", RamblerText.fallbackPluralCategory(lang, 22));
            assertEquals(lang + " 24", "few", RamblerText.fallbackPluralCategory(lang, 24));

            assertEquals(lang + " 0", "many", RamblerText.fallbackPluralCategory(lang, 0));
            assertEquals(lang + " 5", "many", RamblerText.fallbackPluralCategory(lang, 5));
            assertEquals(lang + " 11", "many", RamblerText.fallbackPluralCategory(lang, 11));
            assertEquals(lang + " 12", "many", RamblerText.fallbackPluralCategory(lang, 12));
            assertEquals(lang + " 14", "many", RamblerText.fallbackPluralCategory(lang, 14));
            assertEquals(lang + " 25", "many", RamblerText.fallbackPluralCategory(lang, 25));
            assertEquals(lang + " 111", "many", RamblerText.fallbackPluralCategory(lang, 111));
            assertEquals(lang + " 112", "many", RamblerText.fallbackPluralCategory(lang, 112));
        }

        // Polish: only 1 is one (21 is many), 2-4 / 22-24 are few
        assertEquals("one", RamblerText.fallbackPluralCategory("pl", 1));
        assertEquals("few", RamblerText.fallbackPluralCategory("pl", 2));
        assertEquals("few", RamblerText.fallbackPluralCategory("pl", 22));
        assertEquals("many", RamblerText.fallbackPluralCategory("pl", 5));
        assertEquals("many", RamblerText.fallbackPluralCategory("pl", 21));

        // East Asian languages use "other"
        assertEquals("other", RamblerText.fallbackPluralCategory("zh-Hant", 1));
        assertEquals("other", RamblerText.fallbackPluralCategory("ja", 1));

        // English: 1 -> one, 0/2/5 -> other
        assertEquals("one", RamblerText.pluralCategory("en", 1));
        assertEquals("other", RamblerText.pluralCategory("en", 0));
        assertEquals("other", RamblerText.pluralCategory("en", 2));
        assertEquals("1 word", RamblerText.quantityInLanguage(R.plurals.rambler_count_word, "en", 1, 1));
        assertEquals("5 words", RamblerText.quantityInLanguage(R.plurals.rambler_count_word, "en", 5, 5));
    }

    @Test
    public void uiLanguagePreferencePersistsAndRoundTripsInBackupJson() {
        Context app = RuntimeEnvironment.getApplication();
        assertEquals(
                RamblerEnhancementsSettings.UI_LANGUAGE_SYSTEM,
                RamblerEnhancementsSettings.readUiLanguage(app));

        assertTrue(RamblerEnhancementsSettings.writeUiLanguage(app, "zh-Hant"));
        assertEquals("zh-Hant", RamblerEnhancementsSettings.readUiLanguage(app));
        assertEquals("zh-Hant", RamblerText.resolveLanguageTag(app));
        assertEquals("這些設定的語言", RamblerText.get(app, R.string.rambler_ui_language_title));

        // Export backup while set to zh-Hant, switch back to system, then import and verify restoration
        String json = RamblerBackupManager.exportJson(app);
        assertTrue("Backup JSON should include uiLanguage", json.contains("\"uiLanguage\":\"zh-Hant\"")
                || json.contains("\"uiLanguage\": \"zh-Hant\""));

        RamblerEnhancementsSettings.writeUiLanguage(app, RamblerEnhancementsSettings.UI_LANGUAGE_SYSTEM);
        assertEquals(
                RamblerEnhancementsSettings.UI_LANGUAGE_SYSTEM,
                RamblerEnhancementsSettings.readUiLanguage(app));

        RamblerBackupManager.ImportResult result = RamblerBackupManager.importJson(app, json);
        assertTrue("Backup import should succeed", result.success);
        assertEquals("zh-Hant", RamblerEnhancementsSettings.readUiLanguage(app));
    }

    @Test
    public void systemLocaleResolutionMatchesSupportedLocale() {
        Context base = RuntimeEnvironment.getApplication();
        RamblerEnhancementsSettings.writeUiLanguage(base, RamblerEnhancementsSettings.UI_LANGUAGE_SYSTEM);

        Configuration twConfig = new Configuration(base.getResources().getConfiguration());
        twConfig.setLocale(Locale.TAIWAN);
        Context twContext = base.createConfigurationContext(twConfig);
        assertEquals("zh-Hant", RamblerText.resolveSystemLanguageTag(twContext));
        assertEquals("繁體中文", RamblerText.displayNameForLanguageTag(twContext, "zh-Hant"));

        Configuration deConfig = new Configuration(base.getResources().getConfiguration());
        deConfig.setLocale(Locale.GERMANY);
        Context deContext = base.createConfigurationContext(deConfig);
        // Unsupported locale falls back cleanly to English
        assertEquals("en", RamblerText.resolveSystemLanguageTag(deContext));
    }

    @Test
    public void hubExposesUiLanguageRowAndSearchIndexMatchesIt() {
        Context app = RuntimeEnvironment.getApplication();
        assertTrue(RamblerSettingsCatalog.filterSettings(app, "language").stream()
                .anyMatch(item -> RamblerSettingsCatalog.KEY_UI_LANGUAGE.equals(item.key)));

        ActivityController<RamblerEnhancementsActivity> ctrl =
                Robolectric.buildActivity(RamblerEnhancementsActivity.class).setup();
        RamblerEnhancementsActivity hub = ctrl.get();

        View langRow = hub.findRegisteredRowForTesting(RamblerSettingsCatalog.KEY_UI_LANGUAGE);
        assertNotNull("Hub should register ui_language row", langRow);
        LinearLayout content = hub.getContentContainerForTesting();
        assertNotNull(content.findViewWithTag("hub_ui_language_row"));
        ctrl.pause().stop().destroy();

        // When UI language override is zh-Hant, Hub renders translated UI language title
        RamblerEnhancementsSettings.writeUiLanguage(app, "zh-Hant");
        ActivityController<RamblerEnhancementsActivity> zhCtrl =
                Robolectric.buildActivity(RamblerEnhancementsActivity.class).setup();
        RamblerEnhancementsActivity zhHub = zhCtrl.get();
        View zhLangRow = zhHub.getContentContainerForTesting().findViewWithTag("hub_ui_language_row");
        assertNotNull(zhLangRow);
        assertTrue(
                "Hub UI language row should display Traditional Chinese title",
                containsText(zhLangRow, "這些設定的語言"));
        zhCtrl.pause().stop().destroy();
    }

    @Test
    public void fullLocalesStayInSyncWithEnglishSourceAndNoOrphanKeys() throws Exception {
        File settingsTextDir = findSettingsTextDir();
        assertNotNull("Could not locate src/main/settings-text directory", settingsTextDir);

        File englishFile = new File(settingsTextDir, "values/rambler_settings_strings.xml");
        assertTrue("Missing English settings text file: " + englishFile, englishFile.isFile());

        ParsedXmlStrings english = parseXmlStrings(englishFile);
        assertTrue("Expected at least 500 English strings", english.strings.size() >= 500);
        assertTrue("Expected at least 15 English plurals", english.plurals.size() >= 15);

        Set<String> fullLocales = new LinkedHashSet<String>(Arrays.asList("values-ru", "values-uk"));
        File[] localeDirs = settingsTextDir.listFiles();
        assertNotNull(localeDirs);
        Arrays.sort(localeDirs);

        Set<String> checkedFullLocales = new LinkedHashSet<String>();
        for (File dir : localeDirs) {
            if (!dir.isDirectory() || !dir.getName().startsWith("values-")) {
                continue;
            }
            File xml = new File(dir, "rambler_settings_strings.xml");
            if (!xml.isFile()) {
                continue;
            }
            String localeName = dir.getName();
            ParsedXmlStrings localized = parseXmlStrings(xml);

            Set<String> orphanStrings = new TreeSet<String>(localized.strings.keySet());
            orphanStrings.removeAll(english.strings.keySet());
            assertTrue(
                    localeName + " has orphan <string> keys not in values/: " + orphanStrings,
                    orphanStrings.isEmpty());

            Set<String> orphanPlurals = new TreeSet<String>(localized.plurals.keySet());
            orphanPlurals.removeAll(english.plurals.keySet());
            assertTrue(
                    localeName + " has orphan <plurals> keys not in values/: " + orphanPlurals,
                    orphanPlurals.isEmpty());

            for (Map.Entry<String, String> entry : localized.strings.entrySet()) {
                assertFalse(
                        localeName + " has empty <string name=\"" + entry.getKey() + "\">",
                        entry.getValue().trim().isEmpty());
            }

            if (fullLocales.contains(localeName)) {
                checkedFullLocales.add(localeName);
                Set<String> missingStrings = new TreeSet<String>(english.strings.keySet());
                missingStrings.removeAll(localized.strings.keySet());
                assertTrue(
                        localeName + " is missing <string> translations: " + missingStrings,
                        missingStrings.isEmpty());

                Set<String> missingPlurals = new TreeSet<String>(english.plurals.keySet());
                missingPlurals.removeAll(localized.plurals.keySet());
                assertTrue(
                        localeName + " is missing <plurals> translations: " + missingPlurals,
                        missingPlurals.isEmpty());
            }
        }
        assertEquals("Expected all full locales to be present", fullLocales, checkedFullLocales);
    }

    private static final class ParsedXmlStrings {
        final Map<String, String> strings = new LinkedHashMap<String, String>();
        final Map<String, Set<String>> plurals = new LinkedHashMap<String, Set<String>>();
    }

    private static File findSettingsTextDir() {
        File[] candidates = new File[]{
                new File("src/main/settings-text"),
                new File("extensions/extension/src/main/settings-text"),
        };
        for (File candidate : candidates) {
            if (candidate.isDirectory()) {
                return candidate;
            }
        }
        return null;
    }

    private static ParsedXmlStrings parseXmlStrings(File file) throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        Document doc = factory.newDocumentBuilder().parse(file);
        Element root = doc.getDocumentElement();
        ParsedXmlStrings parsed = new ParsedXmlStrings();
        NodeList children = root.getChildNodes();
        for (int i = 0; i < children.getLength(); i++) {
            Node node = children.item(i);
            if (node.getNodeType() != Node.ELEMENT_NODE) {
                continue;
            }
            Element el = (Element) node;
            String tag = el.getNodeName();
            String name = el.getAttribute("name");
            if ("string".equals(tag)) {
                parsed.strings.put(name, el.getTextContent());
            } else if ("plurals".equals(tag)) {
                Set<String> quantities = new LinkedHashSet<String>();
                NodeList items = el.getChildNodes();
                for (int j = 0; j < items.getLength(); j++) {
                    Node item = items.item(j);
                    if (item.getNodeType() == Node.ELEMENT_NODE && "item".equals(item.getNodeName())) {
                        quantities.add(((Element) item).getAttribute("quantity"));
                    }
                }
                parsed.plurals.put(name, quantities);
            }
        }
        return parsed;
    }

    private static boolean containsText(View view, String expected) {
        if (view instanceof TextView) {
            CharSequence text = ((TextView) view).getText();
            if (text != null && text.toString().contains(expected)) {
                return true;
            }
        }
        if (view instanceof android.view.ViewGroup) {
            android.view.ViewGroup group = (android.view.ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                if (containsText(group.getChildAt(i), expected)) {
                    return true;
                }
            }
        }
        return false;
    }
}
