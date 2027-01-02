package app.mapsvoice.extension;

import android.content.Context;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.speech.tts.UtteranceProgressListener;
import android.speech.tts.Voice;

import java.io.File;
import java.util.Locale;
import java.util.Set;

/**
 * Maps' text-to-speech client. The patch turns Maps' {@code new TextToSpeech(...)} into
 * {@code new VoiceEngineTts(...)} with the same arguments. This is a plain {@link TextToSpeech} that:
 * <ul>
 * <li>binds the chosen engine ({@link VoiceEngine#engineFor});</li>
 * <li>answers Maps' language check with the closest language the engine has, where the engine refuses Maps' own:
 * Maps 26.10 asks {@link #isLanguageAvailable} and {@link #setLanguage} once after start-up and gives up its device
 * voice on a refusal;</li>
 * <li>counts the prompts the engine makes ({@link #synthesizeToFile}, followed through Maps' progress listener).</li>
 * </ul>
 */
@SuppressWarnings("unused")
public class VoiceEngineTts extends TextToSpeech {

    /** Replaces {@code TextToSpeech(Context, OnInitListener)}: the system default engine, as Maps asked. */
    public VoiceEngineTts(Context context, OnInitListener listener) {
        super(context, VoiceEngine.watchInit(listener));
    }

    /** Replaces {@code TextToSpeech(Context, OnInitListener, String)}. */
    public VoiceEngineTts(Context context, OnInitListener listener, String engine) {
        super(context, VoiceEngine.watchInit(listener), VoiceEngine.engineFor(engine));
    }

    @Override
    public int setLanguage(Locale locale) {
        int result = super.setLanguage(locale);
        String fallback = usable(result) || !VoiceEngine.redirecting() ? null : fallBack(locale);
        VoiceEngine.onLanguage(String.valueOf(locale), result, fallback);
        return fallback != null ? LANG_AVAILABLE : result;
    }

    @Override
    public int isLanguageAvailable(Locale locale) {
        int result = super.isLanguageAvailable(locale);
        if (usable(result) || !VoiceEngine.redirecting() || locale == null) return result;
        // Answered as setLanguage will: the same language elsewhere, or the engine's own voice.
        boolean language = !locale.getLanguage().isEmpty()
                && usable(super.isLanguageAvailable(new Locale(locale.getLanguage())));
        return language || getDefaultVoice() != null ? LANG_AVAILABLE : result;
    }

    @Override
    public int synthesizeToFile(CharSequence text, Bundle params, File file, String utteranceId) {
        VoiceEngine.onMaking(utteranceId);
        int result = super.synthesizeToFile(text, params, file, utteranceId);
        VoiceEngine.onPrompt(utteranceId, result);
        return result;
    }

    @Override
    public int setOnUtteranceProgressListener(UtteranceProgressListener listener) {
        return super.setOnUtteranceProgressListener(VoiceEngine.watchProgress(listener));
    }

    private static boolean usable(int result) {
        return result == LANG_AVAILABLE || result == LANG_COUNTRY_AVAILABLE || result == LANG_COUNTRY_VAR_AVAILABLE;
    }

    /** The closest the engine has: the same language in another country, then its default voice. Null if nothing. */
    private String fallBack(Locale asked) {
        try {
            if (asked != null && !asked.getLanguage().isEmpty()) {
                Locale language = new Locale(asked.getLanguage());
                if (usable(super.setLanguage(language))) return language.toString();
                Set<Voice> voices = getVoices();
                if (voices != null) {
                    for (Voice voice : voices) {
                        Locale locale = voice.getLocale();
                        Set<String> features = voice.getFeatures();
                        if (locale != null && asked.getLanguage().equals(locale.getLanguage())
                                && (features == null || !features.contains(Engine.KEY_FEATURE_NOT_INSTALLED))
                                && setVoice(voice) == SUCCESS) {
                            return voice.getName();
                        }
                    }
                }
            }
            Voice standard = getDefaultVoice();
            if (standard != null && setVoice(standard) == SUCCESS) return "its default voice " + standard.getName();
        } catch (Throwable ignored) {
        }
        return null;
    }
}
