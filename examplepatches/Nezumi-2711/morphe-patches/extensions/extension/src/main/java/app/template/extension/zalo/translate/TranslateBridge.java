package app.template.extension.zalo.translate;

import android.text.TextPaint;

import java.util.List;

/**
 * Typed access to Zalo's obfuscated chat, message and language detector classes. Every body is a placeholder
 * the Translate messages with Google patch replaces with smali; the default answers make callers do nothing.
 */
final class TranslateBridge {
    private TranslateBridge() { }

    /** Conversation uid of the open chat. */
    static String chatId(Object presenter) {
        return null;
    }

    /** Message groups loaded in the open chat, oldest first; null before the first load. */
    static List<?> groups(Object presenter) {
        return null;
    }

    static List<?> messages(Object group) {
        return null;
    }

    static String threadId(Object message) {
        return null;
    }

    static String clientId(Object message) {
        return null;
    }

    static boolean isOwn(Object message) {
        return true;
    }

    /** A text message or a photo or video caption, on an Android version Zalo translates on. */
    static boolean isTranslatable(Object message) {
        return false;
    }

    /** The text Zalo would translate, or null. */
    static String text(Object message) {
        return null;
    }

    /** Whether the message has a translation, shown or hidden. */
    static boolean hasTranslation(Object message) {
        return true;
    }

    /** The extra data saved with the translation being shown, or null. */
    static String shownExtra(Object message) {
        return null;
    }

    /** Whether the user switched a translated message to its original text. */
    static boolean showsOriginal(Object message) {
        return false;
    }

    /** Saves a translation and marks it shown. */
    static void store(Object message, String source, String target, String text, String extra) { }

    /** Redraws the message. */
    static void refresh(Object message) { }

    /** Shows or removes "Translating…" on the message. */
    static void setPending(Object translator, Object message, boolean pending) { }

    /** The message a chat row shows. */
    static Object rowMessage(Object row) {
        return null;
    }

    /** Zalo's paint for the line under a translation. */
    static TextPaint footerPaint() {
        return null;
    }

    /** On-device language detection, best guess first; empty or null when the phone has no detector. */
    static List<?> detect(String text) {
        return null;
    }

    static String detectedLanguage(Object guess) {
        return null;
    }

    static float detectedConfidence(Object guess) {
        return 0;
    }

    static boolean isEndToEndEncrypted(String chatId) {
        return false;
    }
}
