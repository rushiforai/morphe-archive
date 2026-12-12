package semicoloncolonel.mobilestream.extension.economist;

import android.util.Log;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/**
 * The Economist's remote flags, as the patches answer them.
 *
 * The patches call into this class at the top of the app's flag readers with
 * the flag's server name. A listed flag reads as off (or, for a text flag, as
 * the value given here); every other flag is read as usual.
 *
 * Everything is decided on-device; nothing is sent anywhere by this class.
 */
@SuppressWarnings("unused")
public final class EconomistFlags {
    private static final String TAG = "MSP-Economist";

    private static final Set<String> logged = Collections.synchronizedSet(new HashSet<>());

    private EconomistFlags() {
    }

    private static boolean off(Set<String> flags, String id) {
        if (id == null || !flags.contains(id)) {
            return false;
        }
        if (logged.add(id)) {
            Log.i(TAG, "turned off " + id);
        }
        return true;
    }

    // The ad slots in the feeds, articles, Topics, The World in Brief, The
    // Weekly edition, and video; the Google Mobile Ads start-up; sponsor
    // branding; and DoubleVerify ad measurement. The tablet interscroller flag
    // is a "blocked" flag, so it is left alone.
    private static final Set<String> AD_FLAGS = new HashSet<>(Arrays.asList(
            "ads_articles_enabled",
            "ads_home_enabled",
            "ads_home2_enabled",
            "ads_play_home_enabled",
            "ads_topics_enabled",
            "ads_twib_enabled",
            "ads_weekly_interstitials_enabled",
            "ads_weekly_swiping_enabled",
            "ads_video_enabled",
            "ads_nexd_interscroller_enabled",
            "multiple_ads_enabled",
            "ads_gam_init_enabled",
            "ads_gam_sponsorship_enabled",
            "insider_sponsorship_enabled",
            "dv_enabled",
            "ads_dv_twib_enabled",
            "ads_dv_bff_enabled"));

    /** Skip ads. */
    public static boolean adOff(String id) {
        return off(AD_FLAGS, id);
    }

    // Tealium, Google Analytics, BlueConic, Airship event analytics,
    // Brightcove video analytics, Permutive audience targeting, and the
    // New Relic ad, WebView, and load-time monitors.
    private static final Set<String> TRACKING_FLAGS = new HashSet<>(Arrays.asList(
            "analytics_tealium_enabled",
            "analytics_ga_enabled",
            "blueconic_enabled",
            "analytics_airship_enabled",
            "analytics_brightcove_enabled",
            "permutive_enabled",
            "ads_observability_enabled",
            "eng_ads_1x1_nr_logging_enabled",
            "android_webview_nr_monitor_enable",
            "eng_article_load_metrics_enabled",
            "eng_home_startup_metrics_enabled"));

    /** Block analytics & tracking. */
    public static boolean trackingOff(String id) {
        return off(TRACKING_FLAGS, id);
    }

    // AI article summaries and the tooltip that introduces them.
    private static final Set<String> AI_FLAGS = new HashSet<>(Arrays.asList(
            "ai_article_summaries_enabled",
            "ai_summary_tooltip_enabled"));

    /** Disable AI. */
    public static boolean aiOff(String id) {
        return off(AI_FLAGS, id);
    }

    /**
     * Hide prompts and pop-ups, update prompt: "app_update" lists the versions
     * that get an update prompt. An empty list matches no version.
     */
    public static String updatePromptValue(String id) {
        if (!"app_update".equals(id)) {
            return null;
        }
        if (logged.add(id)) {
            Log.i(TAG, "emptied " + id);
        }
        return "[]";
    }
}
