package app.morphe.extension.syncforreddit.translate;

import java.util.Locale;

/**
 * The language a translation service says it found, where the phone could not tell.
 *
 * <p>The phone tells a comment's language with ML Kit's language identification, which Google
 * Play services downloads the first time it is asked for. A phone without Play services, or one
 * that cannot reach it, never gets it, and every comment was then left alone as being in no
 * language at all. DeepL and Google Cloud both work the language out themselves when none is
 * sent, and say what they found, so a translation through either goes ahead without one and the
 * line under the author names what the service found. Kept per thread, since each translation
 * runs on one of its own.
 */
final class Detected {
    private static final ThreadLocal<String> heard = new ThreadLocal<>();

    private Detected() {
    }

    /** Notes the language a service says the text it was handed is in. */
    static void heard(String language) {
        if (language == null || language.isEmpty()) return;
        heard.set(language.toLowerCase(Locale.ROOT));
    }

    /** @return What was last heard on this thread, forgetting it, or null where nothing was. */
    static String take() {
        String said = heard.get();
        heard.remove();
        return said;
    }

    /** @return Whether this service can be handed text in a language nobody has named. */
    static boolean serviceCanTell(String service) {
        return TranslationSettings.DEEPL.equals(service)
                || TranslationSettings.GOOGLE.equals(service);
    }
}
