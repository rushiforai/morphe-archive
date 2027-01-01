package app.template.extension.zalo.translate;

import android.content.Context;
import android.content.SharedPreferences;
import android.text.TextUtils;

import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Set;

import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.settings.NezumiPrefs;
import app.template.extension.zalo.shared.ZaloEnv;

/** What the user chose: the switch and usual language (with the other options), and the chats, their languages and hidden messages (this phone only). */
public final class TranslateSettings {
    private TranslateSettings() { }

    static final Patch PATCH = Patch.TRANSLATE_MESSAGES_WITH_GOOGLE;
    private static final String LOCAL = "nezumi_translate";
    private static final String CHATS = "chats";
    /** Followed by {@link #chatKey}: the chat's own language. */
    private static final String CHAT_LANGUAGE = "language/";
    private static final String CONSENTED = "consented";
    private static final String HIDDEN = "hidden";
    private static final int MAX_HIDDEN = 500;

    /** The languages Zalo offers. */
    public static final String[] LANGUAGES = { "vi", "en", "ar", "cs", "de", "es", "fr", "hi", "id", "ja", "km", "ko", "lo",
        "ms", "nl", "pl", "ru", "sv", "th", "tl", "zh-Hans", "zh-Hant" };

    static boolean isOn(Context context) {
        return NezumiPrefs.bool(context, NezumiPrefs.TRANSLATE_WITH_GOOGLE, false);
    }

    /** The usual language to translate into: the user's choice, else the app language. */
    public static String target(Context context) {
        return firstOffered(NezumiPrefs.of(context).getString(NezumiPrefs.TRANSLATE_LANGUAGE, null),
            ZaloEnv.isVietnamese(PATCH, context) ? "vi" : "en");
    }

    /** The language to translate this chat into: its own, else the usual one. */
    static String target(Context context, String chatId) {
        return firstOffered(chatLanguage(context, chatId), target(context));
    }

    /** {@code chosen} when it is one of {@link #LANGUAGES}, else {@code fallback}. */
    static String firstOffered(String chosen, String fallback) {
        return Arrays.asList(LANGUAGES).contains(chosen) ? chosen : fallback;
    }

    /** The chat's own language, or null when it follows the usual one. */
    static String chatLanguage(Context context, String chatId) {
        return chatId == null ? null : local(context).getString(CHAT_LANGUAGE + chatKey(chatId), null);
    }

    /** {@code language} null: follow the usual one. */
    static void setChatLanguage(Context context, String chatId, String language) {
        // Putting null removes the key.
        local(context).edit().putString(CHAT_LANGUAGE + chatKey(chatId), language).apply();
    }

    public static String languageName(String language, boolean vietnamese) {
        return Locale.forLanguageTag(language).getDisplayName(vietnamese ? new Locale("vi") : Locale.ENGLISH);
    }

    /** Names of {@link #LANGUAGES}, in the same order. */
    public static String[] languageNames(boolean vietnamese) {
        String[] names = new String[LANGUAGES.length];
        for (int index = 0; index < names.length; index++) names[index] = languageName(LANGUAGES[index], vietnamese);
        return names;
    }

    private static SharedPreferences local(Context context) {
        return context.getSharedPreferences(LOCAL, Context.MODE_PRIVATE);
    }

    private static String chatKey(String chatId) {
        return ZaloEnv.currentAccount(PATCH) + "/" + chatId;
    }

    static boolean isChatOn(Context context, String chatId) {
        return chatId != null && local(context).getStringSet(CHATS, new HashSet<>()).contains(chatKey(chatId));
    }

    static void setChatOn(Context context, String chatId, boolean on) {
        Set<String> chats = new HashSet<>(local(context).getStringSet(CHATS, new HashSet<>()));
        if (on) chats.add(chatKey(chatId));
        else chats.remove(chatKey(chatId));
        SharedPreferences.Editor editor = local(context).edit().putStringSet(CHATS, chats);
        if (on) editor.putBoolean(CONSENTED, true);
        editor.apply();
    }

    /** Whether the user has already agreed once that messages go to Google. */
    static boolean hasConsented(Context context) {
        return local(context).getBoolean(CONSENTED, false);
    }

    /** Remembers that the user hid this translation, which Zalo forgets on restart. */
    static void setHidden(Context context, String messageKey, boolean hidden) {
        Set<String> keys = hidden(context);
        if (hidden ? !keys.add(messageKey) : !keys.remove(messageKey)) return;
        if (keys.size() > MAX_HIDDEN) keys.remove(keys.iterator().next());
        local(context).edit().putString(HIDDEN, TextUtils.join("\n", keys)).apply();
    }

    static Set<String> hidden(Context context) {
        return new LinkedHashSet<>(Arrays.asList(local(context).getString(HIDDEN, "").split("\n")));
    }
}
