package app.ra1nify.f4t.extension.twitter;

import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;

import app.ra1nify.f4t.extension.twitter.backend.BackendTypes;
import app.ra1nify.f4t.extension.twitter.backend.HarpyBackend;

import java.util.List;
import java.util.Locale;

/** Translation entry point using the configured provider. */
final class Translator {

    static final String PREF_PROVIDER = "translateProvider";
    static final String PROVIDER_GOOGLE = "google";
    static final String PROVIDER_MICROSOFT = "microsoft";
    static final String PROVIDER_LINGVA = "lingva";
    static final String PROVIDER_TWITTER = "twitter";
    static final String PROVIDER_SYSTEM = "system";

    private static final String ACTION_PROCESS_TEXT = "android.intent.action.PROCESS_TEXT";
    private static final String EXTRA_PROCESS_TEXT = "android.intent.extra.PROCESS_TEXT";
    private static final String EXTRA_PROCESS_TEXT_READONLY =
            "android.intent.extra.PROCESS_TEXT_READONLY";

    private Translator() {
    }

    static String getProvider() {
        try {
            Context ctx = HarpyAccount.getAppContext();
            if (ctx != null) {
                String saved = ctx.getSharedPreferences("f4t_harpy", Context.MODE_PRIVATE)
                        .getString(PREF_PROVIDER, PROVIDER_GOOGLE);
                if (PROVIDER_MICROSOFT.equals(saved)) return PROVIDER_MICROSOFT;
                if (PROVIDER_LINGVA.equals(saved)) return PROVIDER_LINGVA;
                if (PROVIDER_TWITTER.equals(saved)) return PROVIDER_TWITTER;
                if (PROVIDER_SYSTEM.equals(saved)) return PROVIDER_SYSTEM;
            }
        } catch (Throwable ignored) {
        }
        return PROVIDER_GOOGLE;
    }

    static String displayName(String provider) {
        if (PROVIDER_MICROSOFT.equals(provider)) {
            return HarpyI18n.t("settings.translate_provider_microsoft", "Microsoft (Edge)");
        }
        if (PROVIDER_LINGVA.equals(provider)) {
            return HarpyI18n.t("settings.translate_provider_lingva", "Lingva (Open-Source Proxy)");
        }
        if (PROVIDER_TWITTER.equals(provider)) {
            return HarpyI18n.t("settings.translate_provider_twitter", "X (Twitter)");
        }
        if (PROVIDER_SYSTEM.equals(provider)) {
            return HarpyI18n.t("settings.translate_provider_system", "System translator (Android)");
        }
        return HarpyI18n.t("settings.translate_provider_google", "Google Translate");
    }

    static void fetch(final long tweetId,
                      final BackendTypes.Callback<BackendTypes.TranslationResult> callback) {
        fetch(tweetId, null, callback);
    }

    static void fetch(final long tweetId, final String fallbackText,
                      final BackendTypes.Callback<BackendTypes.TranslationResult> callback) {
        if (callback == null) return;
        final boolean hasText = fallbackText != null && !fallbackText.trim().isEmpty();
        final String provider = getProvider();
        if (PROVIDER_SYSTEM.equals(provider)) {
            if (hasText && launchSystemTranslator(fallbackText)) {
                callback.onSuccess(BackendTypes.TranslationResult.external());
            } else {
                callback.onError(BackendTypes.Error.of(
                        BackendTypes.ErrorKind.UNKNOWN, "system translator unavailable"));
            }
            return;
        }
        if (!HarpyBackend.isInstalled()) {
            callback.onError(BackendTypes.Error.of(
                    BackendTypes.ErrorKind.UNKNOWN, "translation unavailable"));
            return;
        }
        if (!PROVIDER_TWITTER.equals(provider) && hasText) {
            HarpyBackend.get().tweets().translateText(
                    fallbackText, resolveLanguageCode(), provider, callback);
            return;
        }
        if (tweetId <= 0L) {
            if (hasText) {
                HarpyBackend.get().tweets().translateText(
                        fallbackText, resolveLanguageCode(), PROVIDER_GOOGLE, callback);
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
                            HarpyBackend.get().tweets().translateText(
                                    fallbackText, resolveLanguageCode(), PROVIDER_GOOGLE, callback);
                        } else {
                            callback.onError(BackendTypes.Error.of(
                                    BackendTypes.ErrorKind.UNKNOWN, "translation unavailable"));
                        }
                    }

                    @Override
                    public void onError(BackendTypes.Error error) {
                        if (hasText) {
                            HarpyBackend.get().tweets().translateText(
                                    fallbackText, resolveLanguageCode(), PROVIDER_GOOGLE, callback);
                        } else {
                            callback.onError(error);
                        }
                    }
                });
    }

    static void translateText(final String text,
                              final BackendTypes.Callback<BackendTypes.TranslationResult> callback) {
        if (callback == null) return;
        if (text == null || text.trim().isEmpty()) {
            callback.onError(BackendTypes.Error.of(
                    BackendTypes.ErrorKind.UNKNOWN, "translation unavailable"));
            return;
        }
        String provider = getProvider();
        if (PROVIDER_SYSTEM.equals(provider)) {
            if (launchSystemTranslator(text)) {
                callback.onSuccess(BackendTypes.TranslationResult.external());
            } else {
                callback.onError(BackendTypes.Error.of(
                        BackendTypes.ErrorKind.UNKNOWN, "system translator unavailable"));
            }
            return;
        }
        if (!HarpyBackend.isInstalled()) {
            callback.onError(BackendTypes.Error.of(
                    BackendTypes.ErrorKind.UNKNOWN, "translation unavailable"));
            return;
        }
        String effectiveProvider = PROVIDER_TWITTER.equals(provider) ? PROVIDER_GOOGLE : provider;
        HarpyBackend.get().tweets().translateText(
                text, resolveLanguageCode(), effectiveProvider, callback);
    }

    private static boolean launchSystemTranslator(String text) {
        Context ctx = HarpyAccount.getAppContext();
        if (ctx == null || text == null || text.trim().isEmpty()) return false;
        String title = HarpyI18n.t("settings.translate_provider_system",
                "System translator (Android)");
        try {
            Intent processIntent = new Intent(ACTION_PROCESS_TEXT);
            processIntent.setType("text/plain");
            processIntent.putExtra(EXTRA_PROCESS_TEXT, text);
            processIntent.putExtra(EXTRA_PROCESS_TEXT_READONLY, true);
            PackageManager pm = ctx.getPackageManager();
            List<ResolveInfo> handlers = pm != null ? pm.queryIntentActivities(processIntent, 0) : null;
            if (handlers != null && !handlers.isEmpty()) {
                Intent chooser = Intent.createChooser(processIntent, title);
                chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                ctx.startActivity(chooser);
                return true;
            }
        } catch (Throwable ignored) {
        }
        try {
            Intent sendIntent = new Intent(Intent.ACTION_SEND);
            sendIntent.setType("text/plain");
            sendIntent.putExtra(Intent.EXTRA_TEXT, text);
            Intent chooser = Intent.createChooser(sendIntent, title);
            chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            ctx.startActivity(chooser);
            return true;
        } catch (Throwable ignored) {
            return false;
        }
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
