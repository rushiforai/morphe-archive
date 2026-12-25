package app.geminipatch.extension;

import android.content.Context;
import android.util.Log;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Gemini takes its further spoken languages from the account's Assistant settings, which stay empty
 * with microG. Use the languages selected in the Google app's own voice settings instead.
 */
public final class VoiceLanguages {
    private static final String SETTINGS = "voice_search_settings.pb";
    /** A few language tags. Anything larger is not the expected file. */
    private static final long MAX_SIZE = 16_384;

    private VoiceLanguages() {}

    /** [result] is Gemini's language list, or a coroutine marker while that is still loading. */
    public static Object extend(Object result) {
        if (!(result instanceof List)) return result;
        try {
            // The coroutine has no Context. Application is set before any of them can run.
            Context context = (Context) Class.forName("android.app.ActivityThread")
                    .getMethod("currentApplication").invoke(null);
            File settings = context == null ? null : new File(context.getFilesDir(), SETTINGS);
            if (settings == null || !settings.isFile() || settings.length() > MAX_SIZE) return result;
            return merge((List<?>) result, selected(Files.readAllBytes(settings.toPath())));
        } catch (IOException | ReflectiveOperationException | RuntimeException e) {
            Log.w("GeminiPatch", "Cannot read the voice languages", e);
            return result;
        }
    }

    /** Keep Gemini's order and regions. "English (US)" adds nothing to "English (UK)". */
    static List<?> merge(List<?> own, List<Locale> selected) {
        List<Object> all = new ArrayList<>(own);
        for (Locale locale : selected) {
            boolean known = locale.getLanguage().isEmpty();
            for (Object other : all) {
                if (!(other instanceof Locale)) return own;
                known |= ((Locale) other).getLanguage().equals(locale.getLanguage());
            }
            if (!known) all.add(locale);
        }
        return all.size() == own.size() ? own : all;
    }

    /** Field 1 of the settings message: the selected languages as BCP 47 tags. */
    static List<Locale> selected(byte[] message) {
        List<Locale> locales = new ArrayList<>();
        int[] at = { 0 };
        while (at[0] < message.length) {
            long tag = varint(message, at);
            switch ((int) (tag & 7)) {
                case 0: varint(message, at); break;
                case 1: at[0] += 8; break;
                case 5: at[0] += 4; break;
                case 2:
                    long length = varint(message, at);
                    if (length < 0 || length > message.length - at[0]) throw new IllegalArgumentException("Truncated voice settings");
                    if (tag >>> 3 == 1) locales.add(Locale.forLanguageTag(
                            new String(message, at[0], (int) length, StandardCharsets.UTF_8)));
                    at[0] += (int) length;
                    break;
                default: throw new IllegalArgumentException("Unexpected voice settings");
            }
        }
        return locales;
    }

    private static long varint(byte[] message, int[] at) {
        long value = 0;
        for (int shift = 0; shift < 64; shift += 7) {
            if (at[0] >= message.length) throw new IllegalArgumentException("Truncated voice settings");
            byte next = message[at[0]++];
            value |= (long) (next & 0x7f) << shift;
            if (next >= 0) return value;
        }
        throw new IllegalArgumentException("Unexpected voice settings");
    }
}
