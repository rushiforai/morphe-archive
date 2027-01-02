package app.nogoogle.gboard.voice;

import app.nogoogle.gboard.KeyboardExtras;
import app.nogoogle.gboard.NoGoogleSettings;

import java.io.File;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/**
 * An engine or a Whisper model of its own for each keyboard language (No-Google settings → Voice typing → Engine per language).
 * A language's setting is empty for the main one, or an engine, for Whisper with the model after it.
 */
public final class VoiceLanguages {
    public static final String WHISPER = "whisper:"; // "auto" or the model's file name after it

    private VoiceLanguages() {
    }

    /** The languages of the installed keyboards, by their code: English (US) and English (UK) are one. */
    public static Map<String, Locale> installed() {
        Map<String, Locale> found = new LinkedHashMap<>();
        for (String tag : KeyboardExtras.languages()) {
            String code = code(Locale.forLanguageTag(tag));
            if (!code.isEmpty()) found.putIfAbsent(code, new Locale(code));
        }
        return found;
    }

    public static String setting(String code) {
        return NoGoogleSettings.VOICE_LANGUAGE_PREFIX + code;
    }

    /** Hebrew, Indonesian and Yiddish have an old and a new code. */
    static String code(Locale language) {
        String code = language == null ? "" : language.getLanguage();
        switch (code) {
            case "iw": return "he";
            case "in": return "id";
            case "ji": return "yi";
            default: return code;
        }
    }

    /** One of the values of NoGoogleSettings.VOICE_ENGINE. */
    static String engine(Locale language) {
        String own = own(language);
        if (own.isEmpty()) return NoGoogleSettings.str(NoGoogleSettings.VOICE_ENGINE);
        return own.startsWith(WHISPER) ? "whisper" : own;
    }

    /** The Whisper model for this language, or null when none is installed. */
    static File model(Locale language) {
        String own = own(language);
        if (!own.startsWith(WHISPER)) return Models.mainModel();
        File chosen = Models.byName(own.substring(WHISPER.length()));
        return chosen != null ? chosen : Models.automatic();
    }

    /** The language's own setting, or "" when it follows the main one, as it does once its model is gone. */
    private static String own(Locale language) {
        String own = NoGoogleSettings.str(setting(code(language)));
        String model = own.startsWith(WHISPER) ? own.substring(WHISPER.length()) : "auto";
        return model.equals("auto") || Models.byName(model) != null ? own : "";
    }
}
