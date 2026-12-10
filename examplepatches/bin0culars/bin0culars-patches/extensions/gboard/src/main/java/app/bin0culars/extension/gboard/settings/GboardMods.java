package app.bin0culars.extension.gboard.settings;

import android.content.Context;
import android.content.SharedPreferences;
import android.preference.PreferenceManager;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class GboardMods {

    private static final String PREFS_NAME = "bin0culars_mods";
    private static final String[] SECTION_ORDER = {
        "voice", "typing", "layout", "clipboard", "privacy", "appearance", "misc"
    };

    private static volatile Context appContext;
    private static volatile SharedPreferences cachedPrefs;
    private static volatile Registry cachedRegistry;

    private static final String SLIDER_PREF_SUFFIX = "__slider";

    public static final class FlagOverride {
        public final String name;
        public final Object value;

        FlagOverride(String name, Object value) {
            this.name = name;
            this.value = value;
        }
    }

    public static final class Slider {
        public final int min;
        public final int max;
        public final int step;
        public final int def;

        Slider(int min, int max, int step, int def) {
            this.min = min;
            this.max = max;
            this.step = step;
            this.def = def;
        }
    }

    private static final class SliderValue {
        final char type;
        final double scale;

        SliderValue(char type, double scale) {
            this.type = type;
            this.scale = scale;
        }
    }

    public static final class SettingEntry {
        public final String key;
        public final String sectionId;
        public final boolean defaultBoolean;
        public final List<FlagOverride> flags;
        public final String textPref;
        public final Slider slider;

        SettingEntry(
                String key,
                String sectionId,
                boolean defaultBoolean,
                List<FlagOverride> flags,
                String textPref,
                Slider slider) {
            this.key = key;
            this.sectionId = sectionId;
            this.defaultBoolean = defaultBoolean;
            this.flags = Collections.unmodifiableList(flags);
            this.textPref = textPref;
            this.slider = slider;
        }
    }

    private static final class FlagBinding {
        final String settingKey;
        final Object value;

        FlagBinding(String settingKey, Object value) {
            this.settingKey = settingKey;
            this.value = value;
        }
    }

    private static final class Registry {
        final List<SettingEntry> entries;
        final Map<String, SettingEntry> entryByKey;
        final Map<String, List<FlagBinding>> flagBindings;

        Registry(
                List<SettingEntry> entries,
                Map<String, SettingEntry> entryByKey,
                Map<String, List<FlagBinding>> flagBindings) {
            this.entries = Collections.unmodifiableList(entries);
            this.entryByKey = Collections.unmodifiableMap(entryByKey);
            this.flagBindings = Collections.unmodifiableMap(flagBindings);
        }
    }

    private GboardMods() {
    }

    private static String registryData() {
        // Replaced at patch time.
        return "";
    }

    private static Registry getRegistry() {
        Registry current = cachedRegistry;
        if (current != null) {
            return current;
        }
        synchronized (GboardMods.class) {
            if (cachedRegistry != null) {
                return cachedRegistry;
            }
            cachedRegistry = parseRegistry(registryData());
            return cachedRegistry;
        }
    }

    private static Registry parseRegistry(String data) {
        if (data == null || data.isEmpty()) {
            return new Registry(
                    Collections.emptyList(),
                    Collections.emptyMap(),
                    Collections.emptyMap());
        }
        List<SettingEntry> entries = new ArrayList<>();
        Map<String, SettingEntry> entryByKey = new HashMap<>();
        Map<String, List<FlagBinding>> flagBindings = new HashMap<>();

        String[] lines = data.split("\n");
        for (String line : lines) {
            if (line.isEmpty()) {
                continue;
            }
            String[] parts = line.split("\\|", -1);
            if (parts.length < 4) {
                continue;
            }
            String key = parts[0];
            String sectionId = parts[1];
            boolean defaultBoolean = "1".equals(parts[2]);
            List<FlagOverride> flags = parseFlags(parts[3]);
            if (key.isEmpty() || sectionId.isEmpty() || flags.isEmpty()) {
                continue;
            }
            String textPref = parts.length > 4 && !parts[4].isEmpty() ? parts[4] : null;
            Slider slider = parts.length > 5 ? parseSlider(parts[5]) : null;
            SettingEntry entry = new SettingEntry(key, sectionId, defaultBoolean, flags, textPref, slider);
            entries.add(entry);
            entryByKey.put(key, entry);
            for (FlagOverride flag : flags) {
                flagBindings
                        .computeIfAbsent(flag.name, ignored -> new ArrayList<>())
                        .add(new FlagBinding(key, flag.value));
            }
        }
        return new Registry(entries, entryByKey, flagBindings);
    }

    private static List<FlagOverride> parseFlags(String rawFlags) {
        if (rawFlags == null || rawFlags.isEmpty()) {
            return Collections.emptyList();
        }
        String[] tokens = rawFlags.split(";", -1);
        List<FlagOverride> flags = new ArrayList<>(tokens.length);
        for (String token : tokens) {
            int eq = token.indexOf('=');
            if (eq <= 0) {
                continue;
            }
            int colon = token.indexOf(':', eq + 1);
            if (colon <= eq + 1) {
                continue;
            }
            String flagName = token.substring(0, eq);
            String type = token.substring(eq + 1, colon);
            String rawValue = token.substring(colon + 1);
            Object parsed = parseTypedValue(type, rawValue);
            if (parsed != null) {
                flags.add(new FlagOverride(flagName, parsed));
            }
        }
        return flags;
    }

    private static Slider parseSlider(String raw) {
        if (raw == null || raw.isEmpty()) {
            return null;
        }
        String[] parts = raw.split(",", -1);
        if (parts.length != 4) {
            return null;
        }
        try {
            int min = Integer.parseInt(parts[0]);
            int max = Integer.parseInt(parts[1]);
            int step = Integer.parseInt(parts[2]);
            int def = Integer.parseInt(parts[3]);
            if (min >= max || step <= 0 || (max - min) % step != 0) {
                return null;
            }
            if (def < min || def > max || (def - min) % step != 0) {
                return null;
            }
            return new Slider(min, max, step, def);
        } catch (NumberFormatException ignored) {
            return null;
        }
    }

    private static Object parseTypedValue(String type, String rawValue) {
        try {
            switch (type) {
                case "b":
                    return "1".equals(rawValue) || "true".equalsIgnoreCase(rawValue);
                case "l":
                    return Long.valueOf(rawValue);
                case "d":
                    return Double.valueOf(rawValue);
                case "s":
                    return rawValue;
                case "vs":
                case "vl":
                case "vd": {
                    double scale = Double.parseDouble(rawValue);
                    if (Double.isNaN(scale) || Double.isInfinite(scale) || scale <= 0d) {
                        return null;
                    }
                    return new SliderValue(type.charAt(1), scale);
                }
                default:
                    return null;
            }
        } catch (NumberFormatException ignored) {
            return null;
        }
    }

    static void cacheContext(Context context) {
        if (appContext == null && context != null) {
            Context app = context.getApplicationContext();
            appContext = app != null ? app : context;
        }
    }

    private static Context getApplicationContext() {
        if (appContext != null) {
            return appContext;
        }
        try {
            Context context = (Context) Class.forName("android.app.ActivityThread")
                    .getMethod("currentApplication")
                    .invoke(null);
            if (context != null) {
                appContext = context;
            }
        } catch (Throwable ignored) {
        }
        return appContext;
    }

    private static SharedPreferences getPrefs() {
        SharedPreferences current = cachedPrefs;
        if (current != null) {
            return current;
        }
        synchronized (GboardMods.class) {
            if (cachedPrefs != null) {
                return cachedPrefs;
            }
            Context context = getApplicationContext();
            if (context == null) {
                return null;
            }
            try {
                Context storageContext = context.createDeviceProtectedStorageContext();
                if (storageContext == null) {
                    storageContext = context;
                }
                cachedPrefs = storageContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
            } catch (Throwable ignored) {
                return null;
            }
            return cachedPrefs;
        }
    }

    public static boolean isStorageReady() {
        return getPrefs() != null;
    }

    public static boolean isManagedFlag(String flagName) {
        return flagName != null && getRegistry().flagBindings.containsKey(flagName);
    }

    public static Object resolveFlagOverride(String flagName) {
        if (flagName == null || getPrefs() == null) {
            return null;
        }
        List<FlagBinding> bindings = getRegistry().flagBindings.get(flagName);
        if (bindings == null) {
            return null;
        }
        FlagBinding winner = null;
        for (FlagBinding binding : bindings) {
            if (isEnabled(binding.settingKey)) {
                winner = binding;
            }
        }
        if (winner == null) {
            return null;
        }
        if (winner.value instanceof SliderValue) {
            return resolveSliderFlag(winner.settingKey, (SliderValue) winner.value);
        }
        return winner.value;
    }

    private static Object resolveSliderFlag(String key, SliderValue sliderValue) {
        SettingEntry entry = getRegistry().entryByKey.get(key);
        if (entry == null || entry.slider == null) {
            return null;
        }
        double n = getSliderValue(key) * sliderValue.scale;
        switch (sliderValue.type) {
            case 's':
                if (Math.abs(n - Math.round(n)) < 1e-9) {
                    return Long.toString(Math.round(n));
                }
                return BigDecimal.valueOf(n)
                        .setScale(2, RoundingMode.HALF_UP)
                        .stripTrailingZeros()
                        .toPlainString();
            case 'l':
                return Long.valueOf(Math.round(n));
            case 'd':
                return Double.valueOf(n);
            default:
                return null;
        }
    }

    public static List<SettingEntry> getEntries() {
        return getRegistry().entries;
    }

    public static List<String> getOrderedSections() {
        List<SettingEntry> entries = getEntries();
        if (entries.isEmpty()) {
            return Collections.emptyList();
        }
        Set<String> present = new LinkedHashSet<>();
        for (SettingEntry entry : entries) {
            present.add(entry.sectionId);
        }
        List<String> ordered = new ArrayList<>(present.size());
        for (String sectionId : SECTION_ORDER) {
            if (present.remove(sectionId)) {
                ordered.add(sectionId);
            }
        }
        ordered.addAll(present);
        return Collections.unmodifiableList(ordered);
    }

    public static boolean isEnabled(String key) {
        SettingEntry entry = getRegistry().entryByKey.get(key);
        if (entry == null) {
            return false;
        }
        try {
            SharedPreferences prefs = getPrefs();
            if (prefs == null) {
                return entry.defaultBoolean;
            }
            return prefs.getBoolean(entry.key, entry.defaultBoolean);
        } catch (Throwable ignored) {
            return entry.defaultBoolean;
        }
    }

    public static void setEnabled(String key, boolean enabled) {
        try {
            SharedPreferences prefs = getPrefs();
            if (prefs != null) {
                prefs.edit().putBoolean(key, enabled).commit();
            }
        } catch (Throwable ignored) {
        }
    }

    public static int getSliderValue(String key) {
        SettingEntry entry = getRegistry().entryByKey.get(key);
        if (entry == null || entry.slider == null) {
            return 0;
        }
        Slider slider = entry.slider;
        try {
            SharedPreferences prefs = getPrefs();
            if (prefs == null) {
                return slider.def;
            }
            int value = prefs.getInt(entry.key + SLIDER_PREF_SUFFIX, slider.def);
            return clampSlider(slider, value);
        } catch (Throwable ignored) {
            return slider.def;
        }
    }

    public static void setSliderValue(String key, int value) {
        SettingEntry entry = getRegistry().entryByKey.get(key);
        if (entry == null || entry.slider == null) {
            return;
        }
        int clamped = clampSlider(entry.slider, value);
        try {
            SharedPreferences prefs = getPrefs();
            if (prefs != null) {
                prefs.edit().putInt(entry.key + SLIDER_PREF_SUFFIX, clamped).commit();
            }
        } catch (Throwable ignored) {
        }
    }

    private static int clampSlider(Slider slider, int value) {
        return Math.max(slider.min, Math.min(slider.max, value));
    }

    private static SharedPreferences getGboardDefaultPrefs(Context context) {
        if (context == null) {
            return null;
        }
        try {
            Context storageContext = context.isDeviceProtectedStorage()
                    ? context
                    : context.createDeviceProtectedStorageContext();
            if (storageContext == null) {
                storageContext = context;
            }
            return PreferenceManager.getDefaultSharedPreferences(storageContext);
        } catch (Throwable ignored) {
            return null;
        }
    }

    public static String getGboardText(Context context, String prefKey) {
        if (prefKey == null || prefKey.isEmpty()) {
            return "";
        }
        try {
            SharedPreferences prefs = getGboardDefaultPrefs(context);
            if (prefs == null) {
                return "";
            }
            String value = prefs.getString(prefKey, "");
            return value != null ? value : "";
        } catch (Throwable ignored) {
            return "";
        }
    }

    public static boolean setGboardText(Context context, String prefKey, String value) {
        if (prefKey == null || prefKey.isEmpty()) {
            return false;
        }
        try {
            SharedPreferences prefs = getGboardDefaultPrefs(context);
            if (prefs == null) {
                return false;
            }
            SharedPreferences.Editor editor = prefs.edit();
            if (value == null || value.isEmpty()) {
                editor.remove(prefKey);
            } else {
                editor.putString(prefKey, value);
            }
            return editor.commit();
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static String getString(Context context, String name) {
        if (context == null || name == null) {
            return "";
        }
        try {
            int id = context.getResources().getIdentifier(name, "string", context.getPackageName());
            if (id != 0) {
                return context.getString(id);
            }
        } catch (Throwable ignored) {
        }
        return "";
    }
}
