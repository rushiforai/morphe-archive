package app.ra1nify.f4t.extension.twitter;

import app.ra1nify.f4t.extension.twitter.backend.BackendTypes;
import app.ra1nify.f4t.extension.twitter.backend.HarpyBackend;

import java.util.Locale;

/**
 * Tweet translation entrypoint: provider preference only. All network work goes
 * through the backend facade: Google text translation (translateText) or the
 * stock X post translation (translateTweet), selected by the translateProvider pref.
 */
final class Translator {

    static final String PREF_PROVIDER = "translateProvider";
    static final String PROVIDER_GOOGLE = "google";
    static final String PROVIDER_TWITTER = "twitter";

    private Translator() {
    }

    static String getProvider() {
        try {
            android.content.Context ctx = HarpyAccount.getAppContext();
            if (ctx != null) {
                String saved = ctx.getSharedPreferences("f4t_harpy",
                                android.content.Context.MODE_PRIVATE)
                        .getString(PREF_PROVIDER, PROVIDER_GOOGLE);
                if (PROVIDER_TWITTER.equals(saved)) {
                    return PROVIDER_TWITTER;
                }
            }
        } catch (Throwable ignored) {
        }
        return PROVIDER_GOOGLE;
    }

    static void fetch(final long tweetId,
                      final BackendTypes.Callback<BackendTypes.TranslationResult> callback) {
        fetch(tweetId, null, callback);
    }

    static void fetch(final long tweetId, final String fallbackText,
                      final BackendTypes.Callback<BackendTypes.TranslationResult> callback) {
        if (callback == null) return;
        final boolean hasText = fallbackText != null && !fallbackText.trim().isEmpty();
        if (!HarpyBackend.isInstalled()) {
            callback.onError(BackendTypes.Error.of(
                    BackendTypes.ErrorKind.UNKNOWN, "translation unavailable"));
            return;
        }
        if (PROVIDER_GOOGLE.equals(getProvider()) && hasText) {
            translateText(fallbackText, callback);
            return;
        }
        if (tweetId <= 0L) {
            if (hasText) {
                translateText(fallbackText, callback);
            } else {
                callback.onError(BackendTypes.Error.of(
                        BackendTypes.ErrorKind.UNKNOWN, "translation unavailable"));
            }
            return;
        }
        HarpyBackend.get().tweets().translateTweet(tweetId, resolveLanguageCode(),
                new BackendTypes.Callback<BackendTypes.TranslationResult>() {
                    @Override
                    public void onSuccess(BackendTypes.TranslationResult result) {
                        if (result != null && result.text != null
                                && !result.text.trim().isEmpty()) {
                            callback.onSuccess(result);
                            return;
                        }
                        if (hasText) {
                            translateText(fallbackText, callback);
                        } else {
                            callback.onError(BackendTypes.Error.of(
                                    BackendTypes.ErrorKind.UNKNOWN, "translation unavailable"));
                        }
                    }

                    @Override
                    public void onError(BackendTypes.Error error) {
                        if (hasText) {
                            translateText(fallbackText, callback);
                        } else {
                            callback.onError(error);
                        }
                    }
                });
    }

    static void translateText(final String text,
                              final BackendTypes.Callback<BackendTypes.TranslationResult> callback) {
        if (callback == null) return;
        if (text == null || text.trim().isEmpty() || !HarpyBackend.isInstalled()) {
            callback.onError(BackendTypes.Error.of(
                    BackendTypes.ErrorKind.UNKNOWN, "translation unavailable"));
            return;
        }
        HarpyBackend.get().tweets().translateText(text, resolveLanguageCode(), callback);
    }

    private static String resolveLanguageCode() {
        try {
            android.content.Context ctx = HarpyAccount.getAppContext();
            if (ctx != null) {
                String saved = ctx.getSharedPreferences("f4t_harpy",
                                android.content.Context.MODE_PRIVATE)
                        .getString("translateLanguage", "System");
                if (saved != null && !saved.isEmpty() && !"System".equalsIgnoreCase(saved)) {
                    return normalizeBcp47(saved);
                }
            }
        } catch (Throwable ignored) {
        }
        String configured = HarpyI18n.getConfiguredLang();
        if (configured != null && !HarpyI18n.LANG_SYSTEM.equalsIgnoreCase(configured)) {
            return normalizeBcp47(HarpyI18n.getResolvedLang());
        }
        Locale def = Locale.getDefault();
        if (def == null) return "en";
        String lang = def.getLanguage();
        if ("zh".equalsIgnoreCase(lang)) {
            String script = def.getScript();
            String country = def.getCountry();
            boolean traditional = "Hant".equalsIgnoreCase(script)
                    || ((script == null || script.isEmpty())
                    && ("TW".equalsIgnoreCase(country)
                    || "HK".equalsIgnoreCase(country)
                    || "MO".equalsIgnoreCase(country)));
            return traditional ? "zh-TW" : "zh-CN";
        }
        String tag = def.toLanguageTag();
        if (tag != null && !tag.isEmpty() && !"und".equalsIgnoreCase(tag)) {
            return tag;
        }
        return lang != null && !lang.isEmpty() ? lang : "en";
    }

    private static String normalizeBcp47(String raw) {
        if (raw == null || raw.trim().isEmpty()) return "en";
        String tag = raw.trim().replace('_', '-');
        String lower = tag.toLowerCase(Locale.ROOT);
        if (lower.startsWith("zh-tw") || lower.startsWith("zh-hk")
                || lower.startsWith("zh-mo") || lower.contains("hant")) {
            return "zh-TW";
        }
        if (lower.startsWith("zh")) {
            return "zh-CN";
        }
        return tag;
    }
}
