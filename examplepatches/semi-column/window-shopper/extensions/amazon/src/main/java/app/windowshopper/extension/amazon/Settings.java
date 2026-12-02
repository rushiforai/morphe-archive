package app.windowshopper.extension.amazon;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

public final class Settings {
    public enum Feature {
        ADS(0, "Hide ads and sponsored products", "Hide identified shopping ads and sponsored product cards.", true),
        SORT(0, "Search sorting and quantity filter", "Sort loaded search products by rating count, or Amazon Now products by price and displayed quantity.", true),
        SUBCATEGORIES(0, "Hide subcategory tray", "Hide the picture shortcuts below search filters. Keep the filters and product results.", true),
        NOW_TRAY(0, "Hide Amazon Now search tray", "Hide the Amazon Now recommendations in regular search results.", true),
        CART_TRAYS(1, "Hide cart recommendation trays", "Hide identified recommendation and sponsored trays, including their empty card shells.", true),
        RUFUS_CUES(1, "Quiet Rufus proactive cues", "Stop unsolicited Rufus animations. Intentional assistant use stays available.", true),
        SCREENSHOT_SHARING(1, "Hide automatic screenshot sharing", "Keep screenshots and manual sharing without the automatic share sheet.", true),
        TAP_TO_PLAY(1, "Tap-to-play shopping videos", "Require a playback gesture on shopping web pages. Muted autoplay and native players are not covered.", true),
        RUFUS_TAB(2, "Hide Rufus tab", "Hide only the optional Tab bar shortcut, not the assistant itself.", Shopping.hideRufusTab()),
        PAY_TAB(2, "Hide Amazon Pay tab", "Hide only the optional Tab bar shortcut, not payment services.", Shopping.hidePayTab());

        final int category;
        final String title, summary;
        final boolean defaultOn;

        Feature(int category, String title, String summary, boolean defaultOn) {
            this.category = category;
            this.title = title;
            this.summary = summary;
            this.defaultOn = defaultOn;
        }

        public boolean available() {
            switch (this) {
                case ADS: return Search.hideAdsEnabled();
                case SORT: return Search.sortEnabled();
                case SUBCATEGORIES: return Search.hideSubcategoriesEnabled();
                case NOW_TRAY: return Search.hideNowTrayEnabled();
                case CART_TRAYS: return Cart.enabled();
                case RUFUS_CUES: return quietRufusAvailable();
                case SCREENSHOT_SHARING: return screenshotSharingAvailable();
                case TAP_TO_PLAY: return tapToPlayAvailable();
                case RUFUS_TAB:
                case PAY_TAB: return optionalTabsAvailable();
                default: throw new IllegalStateException("Unknown Amazon feature");
            }
        }
    }

    private static volatile SharedPreferences preferences;
    private static volatile boolean pendingChanges;

    private Settings() {}

    public static boolean quietRufusAvailable() { return false; }
    public static boolean screenshotSharingAvailable() { return false; }
    public static boolean tapToPlayAvailable() { return false; }
    public static boolean optionalTabsAvailable() { return false; }

    public static synchronized void initialize(Context context) {
        if (preferences == null) {
            preferences = context.getApplicationContext().getSharedPreferences("window_shopper_amazon", Context.MODE_PRIVATE);
        }
    }

    static boolean value(Feature feature) {
        if (preferences == null) throw new IllegalStateException("Amazon Morphe settings not initialized");
        return preferences.getBoolean(feature.name(), feature.defaultOn);
    }

    public static boolean enabled(Feature feature) {
        return feature.available() && value(feature);
    }

    static boolean save(Feature feature, boolean enabled) {
        if (preferences == null) throw new IllegalStateException("Amazon Morphe settings not initialized");
        boolean changed = value(feature) != enabled;
        boolean saved = preferences.edit().putBoolean(feature.name(), enabled).commit();
        if (!saved) Log.e("WindowShopper", "Could not persist Amazon setting: " + feature.name());
        else if (changed) pendingChanges = true;
        return saved;
    }

    static boolean pendingChanges() { return pendingChanges; }
    static void applied() { pendingChanges = false; }

    public static boolean quietRufus() { return enabled(Feature.RUFUS_CUES); }
    public static boolean hideScreenshotSharing() { return enabled(Feature.SCREENSHOT_SHARING); }
}
