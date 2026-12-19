package app.spicetify.extension.spotify.ads;

import app.spicetify.extension.spotify.settings.PatchSettings;

/** Decides which of Spotify's ad slot requests the "Block ad slot requests" patch skips. */
public final class AdSlots {
    private AdSlots() {}

    /**
     * The only slots this patch answers. They are the ones whose callers were traced in Spotify 9.2.4.2644
     * (app-open, preroll and marquee). Every other slot, such as the Home and podcast page slots, runs normally,
     * because blocking them left Home showing "Something went wrong".
     */
    private static final String[] BLOCKED_SLOTS = {"app-open", "preroll", "marquee"};

    /**
     * True when Spotify should be told there is no ad for this request instead of asking its ad service.
     * "now" shows an ad in the slot and "fetch" prepares one. Any other action, including "clear" and "clear_all",
     * runs normally so Spotify can still empty its slots. A null or empty slot or a null action runs normally too.
     * Before settings are initialized this returns false, so Spotify behaves as if the patch were not installed.
     */
    public static boolean suppress(String slot, String action) {
        return shouldBlock(slot, action) && PatchSettings.blockAdSlotsEnabled();
    }

    /** Like {@link #suppress}, for the standalone patch, which has no settings switch and is always on. */
    public static boolean suppressAlways(String slot, String action) {
        return shouldBlock(slot, action);
    }

    private static boolean shouldBlock(String slot, String action) {
        if (slot == null || slot.isEmpty() || action == null) return false;
        if (!"now".equals(action) && !"fetch".equals(action)) return false;
        for (String blocked : BLOCKED_SLOTS) {
            if (blocked.equals(slot)) return true;
        }
        return false;
    }
}
