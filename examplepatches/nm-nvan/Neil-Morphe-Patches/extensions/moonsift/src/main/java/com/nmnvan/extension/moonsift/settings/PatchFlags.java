package com.nmnvan.extension.moonsift.settings;

/**
 * Which patches were applied. Each method returns false here; the matching patch rewrites its
 * method to return true, so the settings screen and the page script only offer applied patches.
 */
@SuppressWarnings("unused")
public final class PatchFlags {

    private PatchFlags() {
    }

    public static boolean settingsMenu() {
        return false;
    }

    public static boolean cleanLinks() {
        return false;
    }

    public static boolean hideProfile() {
        return false;
    }

    public static boolean hideFeedback() {
        return false;
    }

    public static boolean reorderCollections() {
        return false;
    }

    public static boolean tileItems() {
        return false;
    }

    public static boolean darkMode() {
        return false;
    }
}
