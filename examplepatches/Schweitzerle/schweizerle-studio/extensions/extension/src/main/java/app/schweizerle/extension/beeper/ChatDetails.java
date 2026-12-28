package app.schweizerle.extension.beeper;

import android.content.SharedPreferences;

/** Which small elements of a chat the patches draw: reactions, typing, replies, links, voice, long press. */
public final class ChatDetails {
    public static final String ORIGINAL = "original";

    private static String reactions, typing, line, voice;
    private static boolean links, veil, loaded;

    private ChatDetails() {
    }

    static void resetSettings() {
        loaded = false;
        Reactions.reset();
        ToneNodes.clear();
    }

    /** False where the elements stay as Beeper draws them because they cannot be drawn here. */
    private static boolean load() {
        if (loaded) return true;
        SharedPreferences p = PatchSettings.preferences();
        if (p == null || !LiveNode.SUPPORTED) return false;
        reactions = p.getString(PatchSettings.KEY_REACTIONS, Reactions.GLASS);
        typing = p.getString(PatchSettings.KEY_TYPING, TypingDrops.DROPS);
        line = p.getString(PatchSettings.KEY_REPLY_LINE, ReplyLine.LIGHT);
        voice = p.getString(PatchSettings.KEY_VOICE, VoiceWave.TIDE);
        links = p.getBoolean(PatchSettings.KEY_LINKS, true);
        veil = p.getBoolean(PatchSettings.KEY_VEIL, true);
        loaded = true;
        return true;
    }

    static String reactions() {
        return load() ? reactions : ORIGINAL;
    }

    static String typing() {
        return load() ? typing : ORIGINAL;
    }

    static String line() {
        return load() ? line : ORIGINAL;
    }

    static String voice() {
        return load() ? voice : ORIGINAL;
    }

    static boolean hasGlassLinks() {
        return load() && links;
    }

    static boolean hasVeil() {
        return load() && veil;
    }
}
