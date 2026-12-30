package app.template.extension.truecaller.glass;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The Preset row of the Navigation bar page. A preset sets every look value of the page (glass,
 * shape, labels and size; not the Selection switches) to its own values and the rest to their
 * defaults. Only "My preset" is stored; the row shows the preset the current values match, or
 * Custom, so it stays right however the values were changed.
 */
enum GlassPreset {

    /** The look as shipped: every value at its default. */
    DEFAULT("Default"),

    /** Frosted, lighter and shinier glass, close to the iOS tab bar. */
    IOS("iOS",
            GlassSetting.BLUR_RADIUS, "19",
            GlassSetting.OPACITY, "45",
            GlassSetting.REFRACTION, "30",
            GlassSetting.SHINE, "70",
            GlassSetting.GRAIN, "10",
            FloatingBarSetting.WIDTH, "40",
            FloatingBarSetting.BOTTOM_MARGIN, "8"),

    /** Glass that shows more of the page. */
    CLEAR("Clear",
            GlassSetting.OPACITY, "20"),

    /** A solid bar in the app's colour, without blur. */
    SOLID("Solid",
            GlassSetting.OPACITY, "100",
            GlassChoice.STYLE, GlassChoice.TINTED),

    /**
     * Material 3 style (2026-12-19): a flat, opaque tonal bar with fully round ends and the pill selection, no
     * blur, refraction or border. Cheaper to draw than glass.
     */
    MATERIAL("Material",
            GlassSetting.OPACITY, "100",
            GlassSetting.REFRACTION, "0",
            GlassChoice.STYLE, GlassChoice.TINTED,
            GlassChoice.ROUND_ENDS, GlassChoice.ROUND,
            FloatingBarSetting.EDGE, "0");

    static final String CUSTOM_TITLE = "Custom";

    static final String MY_PRESET_TITLE = "My preset";

    private static final String MY_PRESET_SUFFIX = "my_preset";

    private static final char PAIR_SEPARATOR = ';';

    private static final char VALUE_SEPARATOR = '=';

    private final String title;

    /** Keys and values this preset sets; every other look value is its default. */
    private final Map<String, String> changes = new LinkedHashMap<>();

    GlassPreset(String title, Object... changes) {
        this.title = title;
        for (int index = 0; index + 1 < changes.length; index += 2) {
            this.changes.put(keyOf(changes[index]), String.valueOf(changes[index + 1]));
        }
    }

    String title() {
        return this.title;
    }

    /** Every look value of this preset, by key. */
    Map<String, String> look() {
        final Map<String, String> values = defaults();
        values.putAll(this.changes);
        return values;
    }

    /** One look value of the page: its key, default and saved value as text. */
    interface Entry {
        String key();

        String defaultValue();

        String read(Context context);

        void write(Context context, String value);
    }

    /** The look values a preset sets, in page order. */
    static List<Entry> entries() {
        final List<Entry> entries = new ArrayList<>();
        entries.add(choice(GlassChoice.STYLE));
        entries.add(choice(GlassChoice.TINT));
        for (GlassSetting slider : GlassSetting.values()) {
            entries.add(slider(slider));
        }
        entries.add(slider(FloatingBarSetting.EDGE));
        entries.add(choice(GlassChoice.ROUND_ENDS));
        entries.add(new Entry() {
            @Override
            public String key() {
                return LabelsSetting.key();
            }

            @Override
            public String defaultValue() {
                return LabelsMode.of(GlassConfig.SHOW_LABELS).saved;
            }

            @Override
            public String read(Context context) {
                return LabelsSetting.mode(context).saved;
            }

            @Override
            public void write(Context context, String value) {
                LabelsSetting.setMode(context, LabelsMode.parse(value));
            }
        });
        for (FloatingBarSetting slider : FloatingBarSetting.sizeSettings()) {
            entries.add(slider(slider));
        }
        return entries;
    }

    /** Every look value at its default, by key. */
    static Map<String, String> defaults() {
        final Map<String, String> values = new LinkedHashMap<>();
        for (Entry entry : entries()) {
            values.put(entry.key(), entry.defaultValue());
        }
        return values;
    }

    /** The current look values, by key. */
    static Map<String, String> current(Context context) {
        final Map<String, String> values = new LinkedHashMap<>();
        for (Entry entry : entries()) {
            values.put(entry.key(), entry.read(context));
        }
        return values;
    }

    /** Saves the given values; a look value missing from them goes back to its default. */
    static void apply(Context context, Map<String, String> values) {
        for (Entry entry : entries()) {
            final String value = values.get(entry.key());
            entry.write(context, value != null ? value : entry.defaultValue());
        }
    }

    void apply(Context context) {
        apply(context, look());
    }

    /** Whether the values (missing ones count as defaults) are those of the preset values. */
    static boolean same(Map<String, String> current, Map<String, String> preset) {
        for (Map.Entry<String, String> value : defaults().entrySet()) {
            final String expected = preset.containsKey(value.getKey()) ? preset.get(value.getKey()) : value.getValue();
            final String actual = current.containsKey(value.getKey()) ? current.get(value.getKey()) : value.getValue();
            if (!expected.equals(actual)) {
                return false;
            }
        }
        return true;
    }

    /** The preset the values match, or null (Custom). */
    static GlassPreset matching(Map<String, String> current) {
        for (GlassPreset preset : values()) {
            if (same(current, preset.look())) {
                return preset;
            }
        }
        return null;
    }

    /** What the Preset row shows: the matching preset, My preset or Custom. */
    static String summary(Map<String, String> current, Map<String, String> myPreset) {
        final GlassPreset preset = matching(current);
        if (preset != null) {
            return preset.title;
        }
        return (myPreset != null && same(current, myPreset)) ? MY_PRESET_TITLE : CUSTOM_TITLE;
    }

    static String summary(Context context) {
        return summary(current(context), myPreset(context));
    }

    // My preset: the saved look values as "key=value;key=value".

    static String myPresetKey() {
        return FloatingBarSetting.KEY_PREFIX + MY_PRESET_SUFFIX;
    }

    static String encode(Map<String, String> values) {
        final StringBuilder text = new StringBuilder();
        for (Map.Entry<String, String> value : values.entrySet()) {
            if (text.length() > 0) {
                text.append(PAIR_SEPARATOR);
            }
            text.append(value.getKey()).append(VALUE_SEPARATOR).append(value.getValue());
        }
        return text.toString();
    }

    /** The values of an encoded preset, or null when there is none; unknown keys are dropped. */
    static Map<String, String> decode(String text) {
        if (text == null || text.isEmpty()) {
            return null;
        }
        final Map<String, String> known = defaults();
        final Map<String, String> values = new LinkedHashMap<>();
        for (String pair : text.split(String.valueOf(PAIR_SEPARATOR))) {
            final int separator = pair.indexOf(VALUE_SEPARATOR);
            if (separator <= 0) {
                continue;
            }
            final String key = pair.substring(0, separator);
            if (known.containsKey(key)) {
                values.put(key, pair.substring(separator + 1));
            }
        }
        return values.isEmpty() ? null : values;
    }

    /** The saved My preset, or null when none is saved. */
    static Map<String, String> myPreset(Context context) {
        final SharedPreferences preferences = FloatingBarSetting.preferences(context);
        if (preferences == null) {
            return null;
        }
        try {
            return decode(preferences.getString(myPresetKey(), null));
        } catch (ClassCastException wrongType) {
            return null;
        }
    }

    /** Saves the current look as My preset. */
    static void saveMyPreset(Context context) {
        final SharedPreferences preferences = FloatingBarSetting.preferences(context);
        if (preferences != null) {
            preferences.edit().putString(myPresetKey(), encode(current(context))).commit();
        }
    }

    static void removeMyPreset(Context context) {
        final SharedPreferences preferences = FloatingBarSetting.preferences(context);
        if (preferences != null) {
            preferences.edit().remove(myPresetKey()).commit();
        }
    }

    private static String keyOf(Object setting) {
        if (setting instanceof SliderSetting slider) {
            return slider.key();
        }
        if (setting instanceof GlassChoice choice) {
            return choice.key();
        }
        throw new IllegalArgumentException("Not a look setting: " + setting);
    }

    private static Entry slider(SliderSetting slider) {
        return new Entry() {
            @Override
            public String key() {
                return slider.key();
            }

            @Override
            public String defaultValue() {
                return String.valueOf(slider.defaultValue());
            }

            @Override
            public String read(Context context) {
                return String.valueOf(slider.read(context));
            }

            @Override
            public void write(Context context, String value) {
                try {
                    slider.write(context, Integer.parseInt(value.trim()));
                } catch (NumberFormatException notANumber) {
                    slider.write(context, slider.defaultValue());
                }
            }
        };
    }

    private static Entry choice(GlassChoice choice) {
        return new Entry() {
            @Override
            public String key() {
                return choice.key();
            }

            @Override
            public String defaultValue() {
                return choice.defaultValue();
            }

            @Override
            public String read(Context context) {
                return choice.read(context);
            }

            @Override
            public void write(Context context, String value) {
                choice.write(context, choice.indexOf(value) >= 0 ? value : choice.defaultValue());
            }
        };
    }

    /**
     * The presets the Preset dialog lists. Where the bar is drawn solid (GlassUnits.drawsSolid) iOS and Clear
     * are left out, as they need the blur, and so is Solid, which is the default look there.
     */
    static List<GlassPreset> offered() {
        return GlassUnits.drawsSolid() ? Arrays.asList(DEFAULT, MATERIAL) : Arrays.asList(values());
    }

    /** The preset titles in the order the Preset dialog lists them. */
    static List<String> titles() {
        final List<String> titles = new ArrayList<>();
        for (GlassPreset preset : offered()) {
            titles.add(preset.title);
        }
        return titles;
    }

}
