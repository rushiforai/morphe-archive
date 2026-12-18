package me.toidicakhia.extension.locket.captions;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import android.content.SharedPreferences;
import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import me.toidicakhia.extension.locket.LocketRuntime;
import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.settings.LocketPreferences;

class LocketCaptionPresetsTest {

    private InMemorySharedPreferences prefs;

    @BeforeEach
    void setUp() throws Exception {
        prefs = new InMemorySharedPreferences();
        resetState(prefs);
    }

    @AfterEach
    void tearDown() throws Exception {
        resetState(null);
    }

    @Test
    void testParseSerializeRoundTrip2StopAnd3Stop() {
        String spec = "\u2615|Coffee run|#FF512F|#F09819;"
                + "\u2728|Aurora nights|#00C6FF|#F107A3|#7B2FF7;"
                + "\uD83D\uDD25|Custom ink|#FFFFFF|#DBDBDB||#101010E6;"
                + "|Text only|#112233|#445566";

        List<LocketCaptionPresets.CustomCard> parsed = LocketCaptionPresets.parseCustomCards(spec);
        assertEquals(4, parsed.size());

        LocketCaptionPresets.CustomCard c0 = parsed.get(0);
        assertEquals("\u2615", c0.emoji);
        assertEquals("Coffee run", c0.text);
        assertEquals("#FF512F", c0.fromHex);
        assertEquals("", c0.midHex);
        assertEquals("#F09819", c0.toHex);
        assertEquals(LocketCaptionPresets.DEFAULT_TEXT_COLOR, c0.textColorHex);
        assertTrue(c0.hasEmoji());
        assertEquals(2, c0.toGradientColors().length);

        LocketCaptionPresets.CustomCard c1 = parsed.get(1);
        assertEquals("#7B2FF7", c1.midHex);
        assertEquals(3, c1.toGradientColors().length);

        LocketCaptionPresets.CustomCard c2 = parsed.get(2);
        assertEquals("", c2.midHex);
        assertEquals("#101010E6", c2.textColorHex);

        LocketCaptionPresets.CustomCard c3 = parsed.get(3);
        assertEquals("", c3.emoji);
        assertFalse(c3.hasEmoji());
        assertEquals("Text only", c3.text);

        String serialized = LocketCaptionPresets.serializeCustomCards(parsed);
        List<LocketCaptionPresets.CustomCard> roundTripped =
                LocketCaptionPresets.parseCustomCards(serialized);
        assertEquals(4, roundTripped.size());
        assertEquals(c0.text, roundTripped.get(0).text);
        assertEquals(c1.midHex, roundTripped.get(1).midHex);
        assertEquals(c2.textColorHex, roundTripped.get(2).textColorHex);
        assertFalse(roundTripped.get(3).hasEmoji());

        // Verify 48-char text truncation and 12-code-unit emoji truncation without splitting surrogates
        String longEmoji = "\uD83D\uDD25\uD83D\uDD25\uD83D\uDD25\uD83D\uDD25"
                + "\uD83D\uDD25\uD83D\uDD25\uD83D\uDD25"; // 7 * 2 = 14 code units
        String longText = "01234567890123456789012345678901234567890123456789EXTRA"; // 55 chars
        LocketCaptionPresets.CustomCard truncated = new LocketCaptionPresets.CustomCard(
                longEmoji, longText, "#111111", "", "#222222", LocketCaptionPresets.DEFAULT_TEXT_COLOR
        );
        assertEquals(LocketCaptionPresets.MAX_EMOJI_LENGTH, truncated.emoji.length());
        assertEquals(LocketCaptionPresets.MAX_TEXT_LENGTH, truncated.text.length());

        // Verify 16-card cap on both parse and serialize
        List<LocketCaptionPresets.CustomCard> twenty = new ArrayList<>();
        StringBuilder twentySpec = new StringBuilder();
        for (int i = 0; i < 20; i++) {
            twenty.add(new LocketCaptionPresets.CustomCard(
                    "\u2728", "Card " + i, "#112233", "#445566"));
            if (i > 0) {
                twentySpec.append(';');
            }
            twentySpec.append("\u2728|Card ").append(i).append("|#112233|#445566");
        }
        assertEquals(LocketCaptionPresets.MAX_CUSTOM_CARDS,
                LocketCaptionPresets.parseCustomCards(twentySpec.toString()).size());
        assertEquals(LocketCaptionPresets.MAX_CUSTOM_CARDS,
                LocketCaptionPresets.parseCustomCards(
                        LocketCaptionPresets.serializeCustomCards(twenty)).size());

        // Verify invalid hex fallbacks in parseCustomCards
        List<LocketCaptionPresets.CustomCard> invalidHexCards =
                LocketCaptionPresets.parseCustomCards("\u2728|Fallback|bad1|bad2|bad3|bad4");
        assertEquals(1, invalidHexCards.size());
        assertEquals("#232526", invalidHexCards.get(0).fromHex);
        assertEquals("#414345", invalidHexCards.get(0).toHex);
        assertEquals("", invalidHexCards.get(0).midHex);
        assertEquals(LocketCaptionPresets.DEFAULT_TEXT_COLOR, invalidHexCards.get(0).textColorHex);

        // Verify patch-time + user-saved merge order
        LocketCaptionPresets.setPatchCustomPresets("\u2615|Patch card|#111111|#222222");
        String effective = LocketCaptionPresets.resolveEffectiveCustomPresets(
                "\u2728|User card|#333333|#444444");
        List<LocketCaptionPresets.CustomCard> merged = LocketCaptionPresets.parseCustomCards(effective);
        assertEquals(2, merged.size());
        assertEquals("User card", merged.get(0).text);
        assertEquals("Patch card", merged.get(1).text);
    }

    @Test
    void testCssColorParserAndWcagAutoContrast() {
        assertEquals(0xE6FFFFFF, LocketCaptionPresets.parseCssColorInt("#FFFFFFE6", 0));
        assertEquals(0xFFFF512F, LocketCaptionPresets.parseCssColorInt("#FF512F", 0));
        assertEquals(0x12345678, LocketCaptionPresets.parseCssColorInt("not-a-color", 0x12345678));
        assertEquals(0x12345678, LocketCaptionPresets.parseCssColorInt("#12345", 0x12345678));
        assertEquals(0x12345678, LocketCaptionPresets.parseCssColorInt(null, 0x12345678));

        assertEquals(
                LocketCaptionPresets.AUTO_DARK_TEXT_COLOR,
                LocketCaptionPresets.pickAutoTextColor("#FFFFFF", "", "#DBDBDB")
        );
        assertEquals(
                LocketCaptionPresets.DEFAULT_TEXT_COLOR,
                LocketCaptionPresets.pickAutoTextColor("#0B0F1A", "", "#243B55")
        );
    }

    @Test
    void testBuildCustomSectionAndCatalogMergeIdempotency() throws Exception {
        assertNull(LocketCaptionPresets.buildCustomSection(""));
        assertNull(LocketCaptionPresets.buildCustomSection("   "));

        String threeStopSpec = "\u2728|Aurora|#00C6FF|#F107A3|#7B2FF7|#FFFFFFE6;"
                + "|Plain text|#FFFFFF|#DBDBDB||#101010E6";
        JSONObject section = LocketCaptionPresets.buildCustomSection(threeStopSpec);
        assertNotNull(section);
        assertEquals(LocketCaptionPresets.CUSTOM_SECTION_TITLE, section.getString("section"));

        JSONArray items = section.getJSONArray("items");
        assertEquals(2, items.length());

        JSONObject item0 = items.getJSONObject(0);
        assertEquals("caption:custom_0", item0.getString("overlay_id"));
        assertEquals("remote", item0.getString("source"));
        JSONObject caption0 = item0.getJSONObject("caption");
        assertEquals("static_content", caption0.getString("type"));
        assertEquals(1, caption0.getInt("max_lines"));
        assertEquals("Aurora", caption0.getString("text"));
        assertEquals("#FFFFFFE6", caption0.getString("text_color"));
        JSONArray colors0 = caption0.getJSONObject("background").getJSONArray("colors");
        assertEquals(3, colors0.length());
        assertEquals("#00C6FF", colors0.getString(0));
        assertEquals("#7B2FF7", colors0.getString(1));
        assertEquals("#F107A3", colors0.getString(2));
        assertEquals("\u2728", caption0.getJSONObject("icon").getString("data"));
        assertEquals("emoji", caption0.getJSONObject("icon").getString("type"));

        JSONObject item1 = items.getJSONObject(1);
        assertEquals("caption:custom_1", item1.getString("overlay_id"));
        assertFalse(item1.getJSONObject("caption").has("icon"));

        // Verify removeSectionByTitle strips only the target section
        JSONArray baseCatalog = new JSONArray()
                .put(new JSONObject().put("section", "General").put("items", new JSONArray()))
                .put(section);
        JSONArray stripped = LocketCaptionPresets.removeSectionByTitle(
                baseCatalog, LocketCaptionPresets.CUSTOM_SECTION_TITLE);
        assertEquals(1, stripped.length());
        assertEquals("General", stripped.getJSONObject(0).getString("section"));

        // Verify LocketRuntime.addOverlayItemsConfigConstant idempotency on repeated calls
        LocketSettings.markCustomCaptionsStudioPatchApplied();
        LocketSettings.markPresetCaptionsPatchApplied();
        prefs.edit().putString(LocketSettings.CUSTOM_CAPTIONS_SPEC.key(), threeStopSpec).apply();

        Map<String, String> values = new HashMap<>();
        values.put("overlay_items", "[{\"section\":\"General\",\"items\":[]}]");

        LocketRuntime.addOverlayItemsConfigConstant(values);
        LocketRuntime.addOverlayItemsConfigConstant(values);

        JSONArray merged = new JSONArray(values.get("overlay_items"));
        int generalCount = 0;
        int ideasCount = 0;
        int customCount = 0;
        for (int i = 0; i < merged.length(); i++) {
            String title = merged.getJSONObject(i).getString("section");
            if ("General".equals(title)) {
                generalCount++;
            } else if ("\u2728 Ideas".equals(title)) {
                ideasCount++;
            } else if (LocketCaptionPresets.CUSTOM_SECTION_TITLE.equals(title)) {
                customCount++;
            }
        }
        assertEquals(1, generalCount);
        assertEquals(1, ideasCount);
        assertEquals(1, customCount);

        // Verify disabled studio strips stale custom section when another caption patch runs
        prefs.edit().putBoolean(LocketSettings.CUSTOM_CAPTIONS_STUDIO.key(), false).apply();
        LocketRuntime.addOverlayItemsConfigConstant(values);
        JSONArray afterDisable = new JSONArray(values.get("overlay_items"));
        int customAfterDisable = 0;
        for (int i = 0; i < afterDisable.length(); i++) {
            if (LocketCaptionPresets.CUSTOM_SECTION_TITLE.equals(
                    afterDisable.getJSONObject(i).getString("section"))) {
                customAfterDisable++;
            }
        }
        assertEquals(0, customAfterDisable);

        // Verify pause mode leaves overlay_items completely untouched
        prefs.edit()
                .putBoolean(LocketSettings.CUSTOM_CAPTIONS_STUDIO.key(), true)
                .putBoolean(LocketSettings.PAUSED.key(), true)
                .apply();
        Map<String, String> pausedValues = new HashMap<>();
        pausedValues.put("overlay_items", "[{\"section\":\"General\",\"items\":[]}]");
        LocketRuntime.addOverlayItemsConfigConstant(pausedValues);
        assertEquals("[{\"section\":\"General\",\"items\":[]}]", pausedValues.get("overlay_items"));
    }

    private static void resetState(SharedPreferences mockPrefs) throws Exception {
        LocketCaptionPresets.setPatchCustomPresets("");
        setStaticField("appContext", null);
        setStaticField("cachedPreferences", mockPrefs);
        LocketSettings.unmarkApplied("presetCaptions");
        LocketSettings.unmarkApplied("keepHolidayCaptions");
        LocketSettings.unmarkApplied("customCaptionsStudio");
    }

    private static void setStaticField(String name, Object value) throws Exception {
        Field field = LocketPreferences.class.getDeclaredField(name);
        field.setAccessible(true);
        field.set(null, value);
    }

    private static final class InMemorySharedPreferences implements SharedPreferences {
        private final Map<String, Object> values = new HashMap<>();

        @Override
        public Map<String, ?> getAll() {
            return new HashMap<>(values);
        }

        @Override
        public String getString(String key, String defValue) {
            Object v = values.get(key);
            return v instanceof String ? (String) v : defValue;
        }

        @Override
        @SuppressWarnings("unchecked")
        public Set<String> getStringSet(String key, Set<String> defValues) {
            Object v = values.get(key);
            return v instanceof Set ? new HashSet<>((Set<String>) v) : defValues;
        }

        @Override
        public int getInt(String key, int defValue) {
            Object v = values.get(key);
            return v instanceof Integer ? (Integer) v : defValue;
        }

        @Override
        public long getLong(String key, long defValue) {
            Object v = values.get(key);
            return v instanceof Long ? (Long) v : defValue;
        }

        @Override
        public float getFloat(String key, float defValue) {
            Object v = values.get(key);
            return v instanceof Float ? (Float) v : defValue;
        }

        @Override
        public boolean getBoolean(String key, boolean defValue) {
            Object v = values.get(key);
            return v instanceof Boolean ? (Boolean) v : defValue;
        }

        @Override
        public boolean contains(String key) {
            return values.containsKey(key);
        }

        @Override
        public Editor edit() {
            return new InMemoryEditor(values);
        }

        @Override
        public void registerOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener l) {
        }

        @Override
        public void unregisterOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener l) {
        }
    }

    private static final class InMemoryEditor implements SharedPreferences.Editor {
        private final Map<String, Object> target;
        private final Map<String, Object> staged = new HashMap<>();
        private final Set<String> removals = new HashSet<>();
        private boolean clear;

        InMemoryEditor(Map<String, Object> target) {
            this.target = target;
        }

        @Override
        public SharedPreferences.Editor putString(String key, String value) {
            if (value == null) {
                removals.add(key);
            } else {
                staged.put(key, value);
                removals.remove(key);
            }
            return this;
        }

        @Override
        public SharedPreferences.Editor putStringSet(String key, Set<String> values) {
            if (values == null) {
                removals.add(key);
            } else {
                staged.put(key, new HashSet<>(values));
                removals.remove(key);
            }
            return this;
        }

        @Override
        public SharedPreferences.Editor putInt(String key, int value) {
            staged.put(key, value);
            removals.remove(key);
            return this;
        }

        @Override
        public SharedPreferences.Editor putLong(String key, long value) {
            staged.put(key, value);
            removals.remove(key);
            return this;
        }

        @Override
        public SharedPreferences.Editor putFloat(String key, float value) {
            staged.put(key, value);
            removals.remove(key);
            return this;
        }

        @Override
        public SharedPreferences.Editor putBoolean(String key, boolean value) {
            staged.put(key, value);
            removals.remove(key);
            return this;
        }

        @Override
        public SharedPreferences.Editor remove(String key) {
            removals.add(key);
            staged.remove(key);
            return this;
        }

        @Override
        public SharedPreferences.Editor clear() {
            clear = true;
            return this;
        }

        @Override
        public boolean commit() {
            apply();
            return true;
        }

        @Override
        public void apply() {
            if (clear) {
                target.clear();
            }
            for (String key : removals) {
                target.remove(key);
            }
            target.putAll(staged);
        }
    }
}
