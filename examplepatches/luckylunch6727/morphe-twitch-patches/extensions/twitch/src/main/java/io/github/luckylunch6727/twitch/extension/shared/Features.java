package io.github.luckylunch6727.twitch.extension.shared;

/**
 * Which feature patches were applied.
 * Each method returns false here, and the patch of the feature changes it to return true.
 * Do not inline or make these constant, the patches look the methods up by name.
 */
@SuppressWarnings("unused")
public final class Features {
    private Features() {
    }

    public static boolean hideLandscapeChat() {
        return false;
    }

    public static boolean danmaku() {
        return false;
    }

    public static boolean adblock() {
        return false;
    }

    public static boolean spoilerProtection() {
        return false;
    }
}
