package app.voidhack.extension.applemusic.lyrics;

import android.content.Context;
import android.icu.text.Transliterator;
import android.os.Build;
import app.voidhack.extension.applemusic.diagnostics.PatchLog;
import app.voidhack.extension.applemusic.shared.JapaneseTokenizerBridge;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.function.UnaryOperator;

final class LrclibRomanizer {
    private static final String TAG = "AppleMusicLrclib";
    private static final int MAX_LINE_LENGTH = 1_000;
    private static final ThreadLocal<Transliterator> ANY_LATIN = new ThreadLocal<>();

    private LrclibRomanizer() {}

    static UnaryOperator<String> create(String sourceLanguage, String lyricsText) {
        if (Build.VERSION.SDK_INT < 29 || !hasNonLatinLetters(lyricsText)) return null;
        String language = sourceLanguage == null ? "" : Locale.forLanguageTag(sourceLanguage).getLanguage();
        boolean kana = hasKana(lyricsText);
        boolean japanese = language.equals("ja")
                || (!language.equals("zh") && !language.equals("ko") && kana);
        try {
            Context appContext = LrclibController.getAppContext();
            JapaneseTokenizerBridge.Provider provider = kana || (japanese && hasHan(lyricsText))
                    ? JapaneseTokenizerBridge.provider(appContext) : null;
            JapaneseTokenizerBridge.Provider tokenizer =
                    provider != null && provider.isInstalled(appContext) ? provider : null;
            Transliterator transliterator = getAnyLatinTransliterator();
            return (TimedPronunciation.Romanizer) (line, spans) ->
                    romanizeLine(line, japanese, tokenizer, transliterator, spans);
        } catch (RuntimeException error) {
            PatchLog.w(TAG, "Could not initialize lyric romanization", error);
            return null;
        }
    }

    private static Transliterator getAnyLatinTransliterator() {
        Transliterator instance = ANY_LATIN.get();
        if (instance == null) {
            instance = Transliterator.getInstance("Any-Latin");
            ANY_LATIN.set(instance);
        }
        return instance;
    }

    private static TimedPronunciation.Reading romanizeLine(
            String line, boolean japanese, JapaneseTokenizerBridge.Provider tokenizer,
            Transliterator transliterator, List<TimedPronunciation.SourceSpan> spans) {
        if (line.length() > MAX_LINE_LENGTH || !hasNonLatinLetters(line)) return null;
        try {
            String text = Normalizer.normalize(line, Normalizer.Form.NFC);
            List<TimedPronunciation.Part> parts = null;
            if (hasKana(text) || (japanese && hasHan(text))) {
                if (tokenizer != null && spans.size() > 1 && text.equals(line)) parts = new ArrayList<>();
                text = japaneseReading(text, tokenizer, parts);
                if (text == null) return null;
            }
            String romanized = transliterator.transliterate(text).trim();
            if (romanized.isEmpty() || hasNonLatinLetters(romanized)
                    || sameVisibleLatinReading(line.trim(), romanized)) return null;
            List<TimedPronunciation.Word> words = parts == null ? Collections.emptyList()
                    : TimedPronunciation.align(line, parts, spans, transliterator::transliterate, romanized);
            return new TimedPronunciation.Reading(romanized, words);
        } catch (RuntimeException error) {
            PatchLog.w(TAG, "Could not romanize a lyric line", error);
            return null;
        }
    }

    private static boolean sameVisibleLatinReading(String original, String reading) {
        if (original.length() != reading.length()) return false;
        for (int i = 0; i < original.length(); i++) {
            char source = original.charAt(i);
            if (source == reading.charAt(i)) continue;
            int twin = "АЕІЈОЅаеіјоѕ".indexOf(source);
            if (twin < 0 || "AEIJOSaeijos".charAt(twin) != reading.charAt(i)) return false;
            boolean latinBefore = i > 0 && isLatin(original.codePointBefore(i));
            boolean latinAfter = i + 1 < original.length() && isLatin(original.codePointAt(i + 1));
            if (!latinBefore && !latinAfter) return false;
        }
        return true;
    }

    private static boolean isLatin(int codePoint) {
        return Character.UnicodeScript.of(codePoint) == Character.UnicodeScript.LATIN;
    }

    private static String japaneseReading(
            String text, JapaneseTokenizerBridge.Provider tokenizer,
            List<TimedPronunciation.Part> parts) {
        if (tokenizer == null) return hasHan(text) ? null : text;
        List<JapaneseTokenizerBridge.TokenData> tokens = tokenizer.tokenize(
                LrclibController.getAppContext(), text);
        if (tokens.isEmpty()) return hasHan(text) ? null : text;
        StringBuilder reading = new StringBuilder(text.length());
        boolean previousReading = false;
        for (JapaneseTokenizerBridge.TokenData token : tokens) {
            String surface = token.surface();
            String pronunciation = token.pronunciation();
            int readingStart = reading.length();
            boolean containsHan = hasHan(surface);
            if (!containsHan && !hasKana(surface)) {
                if (previousReading && !surface.isEmpty() && Character.isLetterOrDigit(surface.codePointAt(0))) {
                    reading.append(' ');
                }
                reading.append(surface);
                previousReading = false;
            } else {
                if (pronunciation == null || pronunciation.isEmpty() || "*".equals(pronunciation)) {
                    if (containsHan) return null;
                    pronunciation = surface;
                }
                if (reading.length() > 0) {
                    int previous = reading.codePointBefore(reading.length());
                    if ("!?！？。、".indexOf(previous) >= 0
                            || (Character.isLetterOrDigit(previous) && (!previousReading || !token.joinsPreviousWord()))) {
                        reading.append(' ');
                    }
                }
                reading.append(pronunciation);
                previousReading = true;
            }
            if (parts != null) {
                parts.add(new TimedPronunciation.Part(token.start(), token.end(),
                        reading.substring(readingStart)));
            }
        }
        return reading.toString();
    }

    private static boolean hasHan(String text) {
        for (int i = 0; i < text.length(); ) {
            int cp = text.codePointAt(i);
            if (Character.UnicodeScript.of(cp) == Character.UnicodeScript.HAN) return true;
            i += Character.charCount(cp);
        }
        return false;
    }

    private static boolean hasKana(String text) {
        for (int i = 0; i < text.length(); ) {
            int cp = text.codePointAt(i);
            Character.UnicodeScript script = Character.UnicodeScript.of(cp);
            if (script == Character.UnicodeScript.HIRAGANA || script == Character.UnicodeScript.KATAKANA) return true;
            i += Character.charCount(cp);
        }
        return false;
    }

    private static boolean hasNonLatinLetters(String text) {
        if (text == null) return false;
        for (int i = 0; i < text.length(); ) {
            int cp = text.codePointAt(i);
            if (Character.isLetter(cp)) {
                Character.UnicodeScript script = Character.UnicodeScript.of(cp);
                if (script != Character.UnicodeScript.LATIN
                        && script != Character.UnicodeScript.COMMON
                        && script != Character.UnicodeScript.INHERITED) return true;
            }
            i += Character.charCount(cp);
        }
        return false;
    }
}
