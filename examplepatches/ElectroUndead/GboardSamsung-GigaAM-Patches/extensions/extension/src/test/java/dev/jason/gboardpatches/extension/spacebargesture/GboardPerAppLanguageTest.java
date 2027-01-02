package dev.jason.gboardpatches.extension.spacebargesture;

import android.content.Context;
import android.text.InputType;
import android.view.inputmethod.EditorInfo;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.ConscryptMode;

import java.util.LinkedHashMap;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33, manifest = Config.NONE)
@ConscryptMode(ConscryptMode.Mode.OFF)
public final class GboardPerAppLanguageTest {
    private Context context;

    @Before public void setUp() {
        context = RuntimeEnvironment.getApplication();
        GboardSpacebarGestureSettings.invalidateCache();
        GboardPerAppLanguageStore.clear(context);
        GboardPerAppLanguageStore.invalidateCache();
    }

    @After public void tearDown() {
        GboardPerAppLanguageStore.clear(context);
        GboardPerAppLanguageStore.invalidateCache();
        GboardSpacebarGestureSettings.invalidateCache();
    }

    @Test public void featureIsOffByDefaultAndPersists() {
        Assert.assertFalse(GboardSpacebarGestureSettings.DEFAULT_PER_APP_LANGUAGE_MEMORY_ENABLED);
        Assert.assertFalse(GboardSpacebarGestureSettings.readPerAppLanguageMemoryEnabled(context));
        Assert.assertTrue(
                GboardSpacebarGestureSettings.writePerAppLanguageMemoryEnabled(context, true));
        Assert.assertTrue(GboardSpacebarGestureSettings.readPerAppLanguageMemoryEnabled(context));
        Assert.assertTrue(GboardSpacebarGestureSettings.isPerAppLanguageMemoryEnabled(context));
        Assert.assertTrue(
                GboardSpacebarGestureSettings.writePerAppLanguageMemoryEnabled(context, false));
        Assert.assertFalse(GboardSpacebarGestureSettings.readPerAppLanguageMemoryEnabled(context));
    }

    @Test public void regularTextFieldsAreEligible() {
        Assert.assertTrue(GboardPerAppLanguageRuntime.isEligibleInputType(
                InputType.TYPE_CLASS_TEXT, 0));
        Assert.assertTrue(GboardPerAppLanguageRuntime.isEligibleInputType(
                InputType.TYPE_CLASS_TEXT
                        | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
                        | InputType.TYPE_TEXT_FLAG_MULTI_LINE
                        | InputType.TYPE_TEXT_FLAG_AUTO_CORRECT, 0));
        Assert.assertTrue(GboardPerAppLanguageRuntime.isEligibleInputType(
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_SHORT_MESSAGE, 0));
        Assert.assertTrue(GboardPerAppLanguageRuntime.isEligibleInputType(
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_WEB_EDIT_TEXT,
                EditorInfo.IME_ACTION_SEARCH));
    }

    @Test public void specialFieldsAreNeverEligible() {
        int[] variations = {
                InputType.TYPE_TEXT_VARIATION_PASSWORD,
                InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD,
                InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD,
                InputType.TYPE_TEXT_VARIATION_URI,
                InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS,
                InputType.TYPE_TEXT_VARIATION_WEB_EMAIL_ADDRESS,
                InputType.TYPE_TEXT_VARIATION_FILTER,
        };
        for (int variation : variations) {
            Assert.assertFalse("variation " + variation,
                    GboardPerAppLanguageRuntime.isEligibleInputType(
                            InputType.TYPE_CLASS_TEXT | variation, 0));
        }
        Assert.assertFalse(GboardPerAppLanguageRuntime.isEligibleInputType(InputType.TYPE_NULL, 0));
        Assert.assertFalse(GboardPerAppLanguageRuntime.isEligibleInputType(
                InputType.TYPE_CLASS_NUMBER, 0));
        Assert.assertFalse(GboardPerAppLanguageRuntime.isEligibleInputType(
                InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD, 0));
        Assert.assertFalse(GboardPerAppLanguageRuntime.isEligibleInputType(
                InputType.TYPE_CLASS_PHONE, 0));
        Assert.assertFalse(GboardPerAppLanguageRuntime.isEligibleInputType(
                InputType.TYPE_CLASS_DATETIME, 0));
        Assert.assertFalse(GboardPerAppLanguageRuntime.isEligibleInputType(
                InputType.TYPE_CLASS_TEXT, EditorInfo.IME_FLAG_FORCE_ASCII));
        Assert.assertFalse(GboardPerAppLanguageRuntime.isEligibleEditor(null));
    }

    @Test public void ownImeAndSystemPackagesAreIgnoredWhateverTheImeName() {
        Assert.assertTrue(GboardPerAppLanguageRuntime.isIgnoredPackage(null, "x.y"));
        Assert.assertTrue(GboardPerAppLanguageRuntime.isIgnoredPackage("  ", "x.y"));
        Assert.assertTrue(GboardPerAppLanguageRuntime.isIgnoredPackage(
                "com.google.android.inputmethod.latin", "com.google.android.inputmethod.latin"));
        Assert.assertTrue(GboardPerAppLanguageRuntime.isIgnoredPackage(
                "my.renamed.keyboard", "my.renamed.keyboard"));
        Assert.assertTrue(GboardPerAppLanguageRuntime.isIgnoredPackage("android", "x.y"));
        Assert.assertTrue(GboardPerAppLanguageRuntime.isIgnoredPackage(
                "com.android.systemui", "x.y"));
        Assert.assertFalse(GboardPerAppLanguageRuntime.isIgnoredPackage(
                "org.telegram.messenger", "my.renamed.keyboard"));
        Assert.assertFalse(GboardPerAppLanguageRuntime.isIgnoredPackage(
                "com.google.android.inputmethod.latin", "my.renamed.keyboard"));
    }

    @Test public void languageTagsNormalizeAndMatch() {
        Assert.assertEquals("en-us", GboardSpacebarLanguageNavigator.normalizeLanguageTag(" en_US "));
        Assert.assertNull(GboardSpacebarLanguageNavigator.normalizeLanguageTag("   "));
        Assert.assertNull(GboardSpacebarLanguageNavigator.normalizeLanguageTag(null));
        Assert.assertTrue(GboardSpacebarLanguageNavigator.languageTagsMatch("ru-RU", "ru_ru", true));
        Assert.assertFalse(GboardSpacebarLanguageNavigator.languageTagsMatch("en-US", "en-GB", true));
        Assert.assertTrue(GboardSpacebarLanguageNavigator.languageTagsMatch("en-US", "en-GB", false));
        Assert.assertFalse(GboardSpacebarLanguageNavigator.languageTagsMatch("uk", "ru", false));
        Assert.assertFalse(GboardSpacebarLanguageNavigator.languageTagsMatch(null, "ru", false));
    }

    @Test public void storeSerializationRoundTripsAndSkipsGarbage() {
        LinkedHashMap<String, String> map = GboardPerAppLanguageStore.parseMap(
                "org.telegram.messenger=ru-RU\nbroken\n=en\ncom.whatsapp=\ncom.android.chrome=en_US");
        Assert.assertEquals(2, map.size());
        Assert.assertEquals("ru-ru", map.get("org.telegram.messenger"));
        Assert.assertEquals("en-us", map.get("com.android.chrome"));
        String serialized = GboardPerAppLanguageStore.serializeMap(map);
        Assert.assertEquals(map, GboardPerAppLanguageStore.parseMap(serialized));
        Assert.assertEquals("", GboardPerAppLanguageStore.serializeMap(null));
        Assert.assertNull(GboardPerAppLanguageStore.sanitizeToken("a=b"));
        Assert.assertNull(GboardPerAppLanguageStore.sanitizeToken("a\nb"));
        Assert.assertEquals("a.b", GboardPerAppLanguageStore.sanitizeToken(" a.b "));
    }

    @Test public void storeEvictsLeastRecentlyUsedEntries() {
        LinkedHashMap<String, String> map = new LinkedHashMap<>(16, 0.75f, true);
        GboardPerAppLanguageStore.putWithLru(map, "a.one", "en", 2);
        GboardPerAppLanguageStore.putWithLru(map, "a.two", "ru", 2);
        map.get("a.one");
        GboardPerAppLanguageStore.putWithLru(map, "a.three", "uk", 2);
        Assert.assertEquals(2, map.size());
        Assert.assertTrue(map.containsKey("a.one"));
        Assert.assertFalse(map.containsKey("a.two"));
        Assert.assertTrue(map.containsKey("a.three"));
    }

    @Test public void storePersistsCountsAndClears() {
        Assert.assertEquals(0, GboardPerAppLanguageStore.count(context));
        GboardPerAppLanguageStore.put(context, "org.telegram.messenger", "ru-RU");
        GboardPerAppLanguageStore.put(context, "com.android.chrome", "en-US");
        GboardPerAppLanguageStore.invalidateCache();
        Assert.assertEquals(2, GboardPerAppLanguageStore.count(context));
        Assert.assertEquals("ru-ru", GboardPerAppLanguageStore.get(context, "org.telegram.messenger"));
        GboardPerAppLanguageStore.remove(context, "com.android.chrome");
        GboardPerAppLanguageStore.invalidateCache();
        Assert.assertEquals(1, GboardPerAppLanguageStore.count(context));
        GboardPerAppLanguageStore.clear(context);
        GboardPerAppLanguageStore.invalidateCache();
        Assert.assertEquals(0, GboardPerAppLanguageStore.count(context));
    }

    @Test public void perAppLanguageRowsAreRestartExempt() {
        GboardLanguageSettingsFeature feature = new GboardLanguageSettingsFeature(context);
        dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract.Screen screen =
                feature.buildScreenForState(
                        true, value -> { }, "samsung", (mode, enabled) -> { },
                        false, value -> { }, false, value -> { });
        Assert.assertEquals(3, screen.getSections().size());
        java.util.List<dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract.Row>
                perAppRows = screen.getSections().get(2).getItems();
        Assert.assertEquals(3, perAppRows.size());
        Assert.assertTrue(perAppRows.get(0).isRestartExempt());
        Assert.assertFalse(perAppRows.get(0).isRestartRequired());
        Assert.assertFalse(perAppRows.get(1).isRestartExempt());
        Assert.assertTrue(perAppRows.get(1).isRestartRequired());
        Assert.assertEquals(
                GboardSpacebarGestureSettings.PREF_KEY_PER_APP_LANGUAGE_MEMORY_ENABLED,
                perAppRows.get(1).getRestartKey());
        Assert.assertTrue(perAppRows.get(2).isRestartExempt());
        Assert.assertFalse(perAppRows.get(2).isRestartRequired());
    }
}
