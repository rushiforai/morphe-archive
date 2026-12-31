package dev.jason.gboardpatches.extension.symbolfooter;

import android.content.Context;
import android.content.ContextWrapper;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;

import org.junit.Assert;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;

public final class GboardSymbolFooterOrderSettingsFeatureTest {
    @Test
    public void screenUsesStableRussianMorpheCopy() {
        Locale originalLocale = Locale.getDefault();
        Locale.setDefault(Locale.forLanguageTag("ru-RU"));
        try {
            InMemorySharedPreferences preferences = new InMemorySharedPreferences();
            GboardSymbolFooterOrderSettings.ensureDefaults(preferences);
            CapturingHost host = new CapturingHost(preferences);

            GboardSymbolFooterOrderSettingsFeature feature =
                    new GboardSymbolFooterOrderSettingsFeature(null);

            Assert.assertEquals("Панель эмодзи, стикеров и GIF", feature.getEntryTitle());
            Assert.assertEquals(
                    "Порядок и видимость вкладок, отключение загрузки, кнопок и подсказок скрытых GIF и стикеров.",
                    feature.getEntrySummary());

            GboardPatchesSettingsContract.Screen screen = feature.buildScreen(host);

            Assert.assertEquals(
                    Arrays.asList("Текущая конфигурация", "Поведение", "Дополнительно"),
                    sectionTitles(screen.getSections()));
            Assert.assertEquals("DetailRow",
                    screen.getSections().get(0).getItems().get(0).getClass().getSimpleName());
            Assert.assertEquals("CommandRow",
                    screen.getSections().get(1).getItems().get(0).getClass().getSimpleName());
            Assert.assertEquals("ToggleRow",
                    screen.getSections().get(1).getItems().get(1).getClass().getSimpleName());
            Assert.assertEquals(
                    dev.jason.gboardpatches.extension.disablegifsstickers
                            .GboardDisableGifsStickersSettings.PREF_KEY_ENABLED,
                    screen.getSections().get(1).getItems().get(1).getRestartKey());
            Assert.assertEquals("DangerRow",
                    screen.getSections().get(2).getItems().get(0).getClass().getSimpleName());
            Assert.assertEquals(
                    "Текущий порядок",
                    screen.getSections().get(0).getItems().get(0).getTitle().toString());
            Assert.assertTrue(
                    screen.getSections().get(0).getItems().get(0).getSummary().contains("Стикеры"));

            preferences.edit()
                    .putString(
                            GboardSymbolFooterOrderSettings.PREF_KEY_SYMBOL_FOOTER_HIDDEN,
                            GboardSymbolFooterOrderSettings.SYMBOL_FOOTER_TAB_GIF)
                    .commit();
            GboardPatchesSettingsContract.Screen screenWithHidden = feature.buildScreen(host);
            Assert.assertTrue(
                    screenWithHidden.getSections().get(0).getItems().get(0).getSummary()
                            .contains("GIF (Скрыто)"));
        } finally {
            Locale.setDefault(originalLocale);
        }
    }

    private static List<String> sectionTitles(List<GboardPatchesSettingsContract.Section> sections) {
        List<String> titles = new ArrayList<String>();
        for (GboardPatchesSettingsContract.Section section : sections) {
            titles.add(section.getTitle());
        }
        return titles;
    }

    private static final class CapturingHost extends dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsTestHost {
        private final SharedPreferences preferences;
        private final Context context;

        private CapturingHost(SharedPreferences preferences) {
            this.preferences = preferences;
            this.context = new ContextWrapper(null) {
                @Override
                public Context getApplicationContext() {
                    return this;
                }

                @Override
                public SharedPreferences getSharedPreferences(String name, int mode) {
                    return CapturingHost.this.preferences;
                }

                @Override
                public PackageManager getPackageManager() {
                    return null;
                }

                @Override
                public String getPackageName() {
                    return "dev.jason.gboardpatches.test";
                }

                @Override
                public ClassLoader getClassLoader() {
                    return CapturingHost.class.getClassLoader();
                }
            };
        }

        @Override
        public Context getContext() {
            return context;
        }

        @Override
        public void refresh() {
        }

        @Override
        public void openFeature(GboardPatchesSettingsContract.Feature feature) {
        }

        @Override
        public void showChoiceDialog(String title, String[] labels, String[] values,
                String currentValue, String customValue, Runnable customAction,
                GboardPatchesSettingsContract.StringValueConsumer valueConsumer) {
        }

        @Override
        public void showPositiveIntegerDialog(String title, String hint, int initialValue,
                GboardPatchesSettingsContract.PositiveIntegerConsumer consumer) {
        }

        @Override
        public void showTextInputDialog(String title, String hint, String initialValue,
                GboardPatchesSettingsContract.TextValueConsumer consumer) {
        }

        @Override
        public void showPreviewDialog(GboardPatchesSettingsContract.PreviewSpec previewSpec) {
        }

        @Override
        public void createTextDocument(String fileName, String mimeType, String text,
                Runnable completionAction) {
        }

        @Override
        public void openTextDocument(String[] mimeTypes,
                GboardPatchesSettingsContract.StringValueConsumer valueConsumer) {
        }
    }

    private static final class InMemorySharedPreferences implements SharedPreferences {
        private final Map<String, Object> values = new HashMap<String, Object>();

        @Override
        public Map<String, ?> getAll() {
            return Collections.unmodifiableMap(new HashMap<String, Object>(values));
        }

        @Override
        public String getString(String key, String defValue) {
            Object value = values.get(key);
            return value instanceof String ? (String) value : defValue;
        }

        @Override
        @SuppressWarnings("unchecked")
        public Set<String> getStringSet(String key, Set<String> defValues) {
            Object value = values.get(key);
            return value instanceof Set ? (Set<String>) value : defValues;
        }

        @Override
        public int getInt(String key, int defValue) {
            Object value = values.get(key);
            return value instanceof Number ? ((Number) value).intValue() : defValue;
        }

        @Override
        public long getLong(String key, long defValue) {
            Object value = values.get(key);
            return value instanceof Number ? ((Number) value).longValue() : defValue;
        }

        @Override
        public float getFloat(String key, float defValue) {
            Object value = values.get(key);
            return value instanceof Number ? ((Number) value).floatValue() : defValue;
        }

        @Override
        public boolean getBoolean(String key, boolean defValue) {
            Object value = values.get(key);
            return value instanceof Boolean ? (Boolean) value : defValue;
        }

        @Override
        public boolean contains(String key) {
            return values.containsKey(key);
        }

        @Override
        public Editor edit() {
            return new Editor() {
                private final Map<String, Object> pending = new HashMap<String, Object>();
                private boolean clearRequested;

                @Override
                public Editor putString(String key, String value) {
                    pending.put(key, value);
                    return this;
                }

                @Override
                public Editor putStringSet(String key, Set<String> values) {
                    pending.put(key, values);
                    return this;
                }

                @Override
                public Editor putInt(String key, int value) {
                    pending.put(key, value);
                    return this;
                }

                @Override
                public Editor putLong(String key, long value) {
                    pending.put(key, value);
                    return this;
                }

                @Override
                public Editor putFloat(String key, float value) {
                    pending.put(key, value);
                    return this;
                }

                @Override
                public Editor putBoolean(String key, boolean value) {
                    pending.put(key, value);
                    return this;
                }

                @Override
                public Editor remove(String key) {
                    pending.put(key, null);
                    return this;
                }

                @Override
                public Editor clear() {
                    clearRequested = true;
                    pending.clear();
                    return this;
                }

                @Override
                public boolean commit() {
                    apply();
                    return true;
                }

                @Override
                public void apply() {
                    if (clearRequested) {
                        values.clear();
                    }
                    for (Map.Entry<String, Object> entry : pending.entrySet()) {
                        if (entry.getValue() == null) {
                            values.remove(entry.getKey());
                        } else {
                            values.put(entry.getKey(), entry.getValue());
                        }
                    }
                }
            };
        }

        @Override
        public void registerOnSharedPreferenceChangeListener(
                OnSharedPreferenceChangeListener listener) {
        }

        @Override
        public void unregisterOnSharedPreferenceChangeListener(
                OnSharedPreferenceChangeListener listener) {
        }
    }
}
