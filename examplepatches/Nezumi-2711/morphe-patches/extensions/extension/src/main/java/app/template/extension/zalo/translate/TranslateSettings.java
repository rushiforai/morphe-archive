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

/** What the user chose: the switch and language (with the other options), and the chats and hidden messages (this phone only). */
public final class TranslateSettings {
    private TranslateSettings() { }

    static final Patch PATCH = Patch.TRANSLATE_MESSAGES_WITH_GOOGLE;
    private static final String LOCAL = "nezumi_translate";
    private static final String CHATS = "chats";
    private static final String CONSENTED = "consented";
    private static final String HIDDEN = "hidden";
    private static final int MAX_HIDDEN = 500;

    /** The languages Zalo offers. */
    public static final String[] LANGUAGES = { "vi", "en", "ar", "cs", "de", "es", "fr", "hi", "id", "ja", "km", "ko", "lo",
        "ms", "nl", "pl", "ru", "sv", "th", "tl", "zh-Hans", "zh-Hant" };

    static boolean isOn(Context context) {
        return NezumiPrefs.bool(context, NezumiPrefs.TRANSLATE_WITH_GOOGLE, false);
    }

    /** The language to translate into: the user's choice, else the app language. */
    public static String target(Context context) {
        String chosen = NezumiPrefs.of(context).getString(NezumiPrefs.TRANSLATE_LANGUAGE, null);
        if (chosen != null && Arrays.asList(LANGUAGES).contains(chosen)) return chosen;
        return ZaloEnv.isVietnamese(PATCH, context) ? "vi" : "en";
    }

    public static String languageName(String language, boolean vietnamese) {
        return Locale.forLanguageTag(language).getDisplayName(vietnamese ? new Locale("vi") : Locale.ENGLISH);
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
