package dev.roa.extension.github;

import android.content.Context;
import android.util.AttributeSet;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

import app.morphe.extension.shared.Logger;

/**
 * Inyecta la categoría nativa "Roa's Patches" dentro de SettingsFragment (androidx.preference),
 * usando exactamente el mismo PreferenceScreen y SharedPreferences ("settings_preferences")
 * que GitHub Mobile. Sin botones flotantes ni barras superpuestas.
 */
@SuppressWarnings("unused")
public final class RoaNativeSettings {
    private static final String ACTION_TRENDING_SOURCE = "roa_action_trending_source";
    private static final String ACTION_TRENDING_PERIOD = "roa_action_trending_period";
    private static final String ACTION_TRENDING_LANG = "roa_action_trending_lang";
    private static final String ACTION_DEV_SETTINGS = "roa_action_dev_settings";
    private static final String ACTION_TESTING_SETTINGS = "roa_action_testing_settings";
    private static final String ACTION_COPILOT_DEBUG = "roa_action_copilot_debug";
    private static final String ACTION_MOCKED_API = "roa_action_mocked_api";

    public static void injectPreferences(Context context, Object preferenceScreen) {
        try {
            if (context == null || preferenceScreen == null) return;
            RoaSettings.init(context);

            boolean hasTrending = RoaSettings.isFeaturePatched(RoaSettings.FEATURE_TRENDING);
            boolean hasWeb = RoaSettings.isFeaturePatched(RoaSettings.FEATURE_WEB_BRIDGE);
            boolean hasPrivacy = RoaSettings.isFeaturePatched(RoaSettings.FEATURE_PRIVACY);
            boolean hasDock = RoaSettings.isFeaturePatched(RoaSettings.FEATURE_DOCK);
            boolean hasDev = RoaSettings.isFeaturePatched(RoaSettings.FEATURE_DEVTOOLS);

            if (!hasTrending && !hasWeb && !hasPrivacy && !hasDock && !hasDev) {
                return;
            }

            Class<?> prefClass = Class.forName("androidx.preference.Preference");
            Class<?> groupClass = Class.forName("androidx.preference.PreferenceGroup");
            Class<?> categoryClass = Class.forName("androidx.preference.PreferenceCategory");
            Class<?> styledCatClass = Class.forName("com.github.android.settings.preferences.StyledPreferenceCategory");
            Class<?> switchClass = Class.forName("androidx.preference.SwitchPreferenceCompat");
            Class<?> twoStateClass = Class.forName("androidx.preference.TwoStatePreference");

            Method addPref = groupClass.getMethod("F", prefClass);
            Method setKey = prefClass.getMethod("x", String.class);
            Method setTitle = prefClass.getMethod("A", String.class);
            Method setSummary = prefClass.getMethod("z", CharSequence.class);
            Method setIconSpaceOff = prefClass.getMethod("w");
            Method setChecked = twoStateClass.getMethod("F", boolean.class);
            Field layoutResField = prefClass.getField("V");

            // Divisor nativo de GitHub
            int dividerLayout = context.getResources().getIdentifier(
                    "settings_category_divider", "layout", context.getPackageName());
            if (dividerLayout != 0) {
                Constructor<?> catCtor = categoryClass.getConstructor(Context.class, AttributeSet.class);
                Object divider = catCtor.newInstance(context, null);
                layoutResField.setInt(divider, dividerLayout);
                addPref.invoke(preferenceScreen, divider);
            }

            // Categoría nativa "Roa's Patches"
            Constructor<?> styledCtor = styledCatClass.getConstructor(Context.class);
            Object category = styledCtor.newInstance(context);
            setKey.invoke(category, "key_roa_patches");
            setTitle.invoke(category, "Roa's Patches");
            setIconSpaceOff.invoke(category);
            addPref.invoke(preferenceScreen, category);

            Constructor<?> switchCtor = switchClass.getConstructor(Context.class, AttributeSet.class);
            Constructor<?> prefCtor = prefClass.getConstructor(Context.class, AttributeSet.class);

            if (hasTrending) {
                addSwitch(category, addPref, switchCtor, context, setKey, setTitle, setSummary, setIconSpaceOff, setChecked,
                        RoaSettings.FEATURE_TRENDING,
                        "Trending mejorado en Explore",
                        "Feed multi-fuente diario/semanal/mensual en Explore -> Trending",
                        RoaSettings.TRENDING_ENABLED.get());
                addAction(category, addPref, prefCtor, context, setKey, setTitle, setSummary, setIconSpaceOff,
                        ACTION_TRENDING_SOURCE,
                        "Trending · Fuente",
                        TrendingFetcher.sourceLabel(RoaSettings.TRENDING_SOURCE.get()));
                addAction(category, addPref, prefCtor, context, setKey, setTitle, setSummary, setIconSpaceOff,
                        ACTION_TRENDING_PERIOD,
                        "Trending · Periodo",
                        RoaSettings.TRENDING_PERIOD.get());
                addAction(category, addPref, prefCtor, context, setKey, setTitle, setSummary, setIconSpaceOff,
                        ACTION_TRENDING_LANG,
                        "Trending · Lenguaje",
                        RoaSettings.TRENDING_LANGUAGE.get());
            }

            if (hasWeb) {
                addSwitch(category, addPref, switchCtor, context, setKey, setTitle, setSummary, setIconSpaceOff, setChecked,
                        "roa_repo_menu_enabled",
                        "Herramientas web en repos y archivos",
                        "github.dev, Actions, Insights, DeepWiki, Star History, Blame, clone y ZIP en menú ...",
                        RoaSettings.REPO_MENU_ENABLED.get());
                addSwitch(category, addPref, switchCtor, context, setKey, setTitle, setSummary, setIconSpaceOff, setChecked,
                        RoaSettings.FEATURE_WEB_BRIDGE,
                        "WebView interno mejorado",
                        "Barra de controles y navegación interna para enlaces web",
                        RoaSettings.WEB_BRIDGE_ENABLED.get());
                addSwitch(category, addPref, switchCtor, context, setKey, setTitle, setSummary, setIconSpaceOff, setChecked,
                        "roa_web_mocha_css",
                        "CSS Catppuccin Mocha / system24",
                        "Estilos oscuros Mocha y esquinas 0px dentro del WebView",
                        RoaSettings.WEB_MOCHA_CSS.get());
                addSwitch(category, addPref, switchCtor, context, setKey, setTitle, setSummary, setIconSpaceOff, setChecked,
                        "roa_web_desktop_ua",
                        "User-Agent de escritorio",
                        "Cargar páginas del WebView en modo escritorio",
                        RoaSettings.WEB_DESKTOP_UA.get());
            }

            if (hasPrivacy) {
                addSwitch(category, addPref, switchCtor, context, setKey, setTitle, setSummary, setIconSpaceOff, setChecked,
                        RoaSettings.FEATURE_PRIVACY,
                        "Bloquear analíticas y crash reporting",
                        "Desactiva telemetría interna de GitHub Mobile",
                        RoaSettings.DISABLE_ANALYTICS.get());
            }

            if (hasDock) {
                addSwitch(category, addPref, switchCtor, context, setKey, setTitle, setSummary, setIconSpaceOff, setChecked,
                        RoaSettings.FEATURE_DOCK,
                        "Dock flotante [gh+]",
                        "Opcional: botón flotante superpuesto sobre MainActivity",
                        RoaSettings.DOCK_ENABLED.get());
                addSwitch(category, addPref, switchCtor, context, setKey, setTitle, setSummary, setIconSpaceOff, setChecked,
                        "roa_dock_compact",
                        "Iniciar dock contraído",
                        "Muestra solo [gh+] hasta expandirlo",
                        RoaSettings.DOCK_COMPACT.get());
            }

            if (hasDev) {
                addAction(category, addPref, prefCtor, context, setKey, setTitle, setSummary, setIconSpaceOff,
                        ACTION_DEV_SETTINGS,
                        "Developer Settings",
                        "Ajustes internos de desarrollo de GitHub");
                addAction(category, addPref, prefCtor, context, setKey, setTitle, setSummary, setIconSpaceOff,
                        ACTION_TESTING_SETTINGS,
                        "Testing Settings",
                        "Flags y pruebas internas de GitHub");
                addAction(category, addPref, prefCtor, context, setKey, setTitle, setSummary, setIconSpaceOff,
                        ACTION_COPILOT_DEBUG,
                        "Copilot Permission Overrides",
                        "Anulaciones de permisos de Copilot");
                addAction(category, addPref, prefCtor, context, setKey, setTitle, setSummary, setIconSpaceOff,
                        ACTION_MOCKED_API,
                        "Mocked API Responses",
                        "Respuestas simuladas de API");
            }
        } catch (Throwable ex) {
            Logger.printException(() -> "RoaNativeSettings.injectPreferences failure", ex);
        }
    }

    public static boolean onPreferenceClicked(Object prefObj) {
        try {
            if (prefObj == null) return false;
            Class<?> prefClass = Class.forName("androidx.preference.Preference");
            Field keyField = prefClass.getField("B");
            Object keyVal = keyField.get(prefObj);
            if (!(keyVal instanceof String)) return false;
            String key = (String) keyVal;
            if (!key.startsWith("roa_action_")) return false;

            Field ctxField = prefClass.getField("q");
            Context context = (Context) ctxField.get(prefObj);
            if (context == null) return false;
            RoaSettings.init(context);

            Method setSummary = prefClass.getMethod("z", CharSequence.class);
            if (ACTION_TRENDING_SOURCE.equals(key)) {
                String next = RoaSettings.nextValue(RoaSettings.TRENDING_SOURCE.get(), TrendingFetcher.SOURCES);
                RoaSettings.TRENDING_SOURCE.save(next);
                setSummary.invoke(prefObj, TrendingFetcher.sourceLabel(next));
                return true;
            }
            if (ACTION_TRENDING_PERIOD.equals(key)) {
                String next = RoaSettings.nextValue(RoaSettings.TRENDING_PERIOD.get(), TrendingFetcher.PERIODS);
                RoaSettings.TRENDING_PERIOD.save(next);
                setSummary.invoke(prefObj, next);
                return true;
            }
            if (ACTION_TRENDING_LANG.equals(key)) {
                String next = RoaSettings.nextValue(RoaSettings.TRENDING_LANGUAGE.get(), TrendingFetcher.LANGUAGES);
                RoaSettings.TRENDING_LANGUAGE.save(next);
                setSummary.invoke(prefObj, next);
                return true;
            }
            if (ACTION_DEV_SETTINGS.equals(key)) {
                GitHubNavigator.launchInternalActivity(context, "com.github.developersettings.DeveloperSettingsActivity");
                return true;
            }
            if (ACTION_TESTING_SETTINGS.equals(key)) {
                GitHubNavigator.launchInternalActivity(context, "com.github.testingsettings.TestingSettingsActivity");
                return true;
            }
            if (ACTION_COPILOT_DEBUG.equals(key)) {
                GitHubNavigator.launchInternalActivity(context, "com.github.android.settings.copilot.debug.CopilotPermissionsOverrideActivity");
                return true;
            }
            if (ACTION_MOCKED_API.equals(key)) {
                GitHubNavigator.launchInternalActivity(context, "com.github.android.settings.developersetting.mockedresponse.MockedResponseSettingActivity");
                return true;
            }
        } catch (Throwable ex) {
            Logger.printException(() -> "RoaNativeSettings.onPreferenceClicked failure", ex);
        }
        return false;
    }

    private static void addSwitch(
            Object category,
            Method addPref,
            Constructor<?> switchCtor,
            Context context,
            Method setKey,
            Method setTitle,
            Method setSummary,
            Method setIconSpaceOff,
            Method setChecked,
            String key,
            String title,
            String summary,
            boolean checked
    ) throws Exception {
        Object sw = switchCtor.newInstance(context, null);
        setKey.invoke(sw, key);
        setTitle.invoke(sw, title);
        setSummary.invoke(sw, summary);
        setIconSpaceOff.invoke(sw);
        setChecked.invoke(sw, checked);
        addPref.invoke(category, sw);
    }

    private static void addAction(
            Object category,
            Method addPref,
            Constructor<?> prefCtor,
            Context context,
            Method setKey,
            Method setTitle,
            Method setSummary,
            Method setIconSpaceOff,
            String key,
            String title,
            String summary
    ) throws Exception {
        Object pref = prefCtor.newInstance(context, null);
        setKey.invoke(pref, key);
        setTitle.invoke(pref, title);
        setSummary.invoke(pref, summary);
        setIconSpaceOff.invoke(pref);
        addPref.invoke(category, pref);
    }

    private RoaNativeSettings() {
    }
}
