package app.template.extension.extension;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;

import java.util.ArrayList;
import java.util.List;

/**
 * BYOK (Bring Your Own Key) AI configuration stored in {@link SharedPreferences}.
 * Keeps separate keys, model selections, and cached fetched model lists for Google Gemini
 * and OpenRouter so switching providers never discards the other's credentials.
 */
final class AiSettings {

    private AiSettings() {}

    enum Provider {
        GEMINI("Google Gemini"),
        OPENROUTER("OpenRouter");

        final String label;

        Provider(String label) {
            this.label = label;
        }

        static Provider parse(String name) {
            if (name == null) return GEMINI;
            try {
                return valueOf(name);
            } catch (IllegalArgumentException e) {
                return GEMINI;
            }
        }
    }

    enum ResponseMode {
        CONCISE("Concise Picks"),
        DETAILED("Detailed Verdict");

        final String label;

        ResponseMode(String label) {
            this.label = label;
        }

        static ResponseMode parse(String name) {
            if (name == null) return CONCISE;
            try {
                return valueOf(name);
            } catch (IllegalArgumentException e) {
                return CONCISE;
            }
        }
    }

    private static final String PREFS = "morphe_ai";
    private static final String K_PROVIDER = "provider";
    private static final String K_GEMINI_KEY = "gemini_key";
    private static final String K_OR_KEY = "openrouter_key";
    private static final String K_GEMINI_MODEL = "gemini_model";
    private static final String K_OR_MODEL = "openrouter_model";
    private static final String K_MODE = "response_mode";
    private static final String K_GEMINI_MODELS = "gemini_models_cache";
    private static final String K_OR_MODELS = "openrouter_models_cache";
    private static final String K_ENABLED = "ai_enabled";

    static final class Config {
        final Provider provider;
        final String geminiKey;
        final String openrouterKey;
        final String geminiModel;
        final String openrouterModel;
        final ResponseMode responseMode;
        final boolean enabled;

        Config(Provider provider, String geminiKey, String openrouterKey,
               String geminiModel, String openrouterModel, ResponseMode responseMode) {
            this(provider, geminiKey, openrouterKey, geminiModel, openrouterModel, responseMode, true);
        }

        Config(Provider provider, String geminiKey, String openrouterKey,
               String geminiModel, String openrouterModel, ResponseMode responseMode, boolean enabled) {
            this.provider = provider == null ? Provider.GEMINI : provider;
            this.geminiKey = clean(geminiKey);
            this.openrouterKey = clean(openrouterKey);
            this.geminiModel = clean(geminiModel);
            this.openrouterModel = clean(openrouterModel);
            this.responseMode = responseMode == null ? ResponseMode.CONCISE : responseMode;
            this.enabled = enabled;
        }

        String activeKey() {
            return provider == Provider.OPENROUTER ? openrouterKey : geminiKey;
        }

        String activeModel() {
            return provider == Provider.OPENROUTER ? openrouterModel : geminiModel;
        }

        boolean hasKey() {
            return !activeKey().isEmpty() && !activeModel().isEmpty();
        }

        boolean hasApiKeyOnly() {
            return !activeKey().isEmpty();
        }

        private static String clean(String s) {
            return s == null ? "" : s.trim();
        }
    }

    private static volatile Config sCached;

    static Config load(Context context) {
        if (sCached != null) return sCached;
        if (context == null) {
            return new Config(Provider.GEMINI, "", "", "", "", ResponseMode.CONCISE, false);
        }
        try {
            SharedPreferences p = context.getApplicationContext()
                .getSharedPreferences(PREFS, Context.MODE_PRIVATE);
            Config c = new Config(
                Provider.parse(p.getString(K_PROVIDER, null)),
                p.getString(K_GEMINI_KEY, ""),
                p.getString(K_OR_KEY, ""),
                p.getString(K_GEMINI_MODEL, ""),
                p.getString(K_OR_MODEL, ""),
                ResponseMode.parse(p.getString(K_MODE, null)),
                p.getBoolean(K_ENABLED, false)
            );
            sCached = c;
            return c;
        } catch (Throwable ignored) {
            return new Config(Provider.GEMINI, "", "", "", "", ResponseMode.CONCISE, false);
        }
    }

    static synchronized void save(Context context, Config config) {
        sCached = config;
        if (context == null || config == null) return;
        try {
            context.getApplicationContext()
                .getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit()
                .putString(K_PROVIDER, config.provider.name())
                .putString(K_GEMINI_KEY, config.geminiKey)
                .putString(K_OR_KEY, config.openrouterKey)
                .putString(K_GEMINI_MODEL, config.geminiModel)
                .putString(K_OR_MODEL, config.openrouterModel)
                .putString(K_MODE, config.responseMode.name())
                .putBoolean(K_ENABLED, config.enabled)
                .apply();
        } catch (Throwable ignored) {}
    }

    static List<String> cachedModels(Context context, Provider provider) {
        List<String> out = new ArrayList<>();
        if (context == null) return out;
        try {
            String key = provider == Provider.OPENROUTER ? K_OR_MODELS : K_GEMINI_MODELS;
            String raw = context.getApplicationContext()
                .getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .getString(key, null);
            if (raw == null || raw.isEmpty()) return out;
            JSONArray arr = new JSONArray(raw);
            for (int i = 0; i < arr.length(); i++) {
                String m = arr.optString(i, "").trim();
                if (!m.isEmpty()) out.add(m);
            }
        } catch (Throwable ignored) {}
        return out;
    }

    static void saveCachedModels(Context context, Provider provider, List<String> models) {
        if (context == null || models == null) return;
        try {
            String key = provider == Provider.OPENROUTER ? K_OR_MODELS : K_GEMINI_MODELS;
            JSONArray arr = new JSONArray();
            for (String m : models) {
                if (m != null && !m.trim().isEmpty()) arr.put(m.trim());
            }
            context.getApplicationContext()
                .getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit()
                .putString(key, arr.toString())
                .apply();
        } catch (Throwable ignored) {}
    }

    static boolean hasKey(Context context) {
        return load(context).hasKey();
    }

    static boolean hasApiKeyOnly(Context context) {
        return load(context).hasApiKeyOnly();
    }

    static String missingConfigMessage(Context context) {
        return missingConfigMessage(load(context));
    }

    static String missingConfigMessage(Config cfg) {
        if (cfg == null || !cfg.hasApiKeyOnly()) {
            return "Set your API key in Settings first";
        }
        if (cfg.activeModel().isEmpty()) {
            return "Select an AI model in Settings first";
        }
        return null;
    }

    static boolean isAiEnabled(Context context) {
        return load(context).enabled;
    }

    static void forTest(Config config) {
        sCached = config;
    }
}
