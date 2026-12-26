package semicoloncolonel.mobilestream.extension.nytimes.ads;

import java.util.HashMap;
import java.util.Map;

/**
 * Turns off the ads in the app's web pages: the Home feed and articles.
 *
 * The app gives each page a configuration object, and the page decides from it
 * whether to load ads. Both changes below use the page's own switches.
 */
@SuppressWarnings("unused")
public final class PageAds {
    private PageAds() {
    }

    /** The page's test switches, with the one that turns its ad slots off. */
    public static Map<String, String> disableSlots(Map<String, String> tests) {
        return with(tests, "DFP_GPT_Web_Toggle_0924", "1_block");
    }

    /** The privacy settings, with the ad setting at "no-ads". The page then never loads Google's ad script. */
    public static Map<String, String> noAds(Map<String, String> directives) {
        return with(directives, "PURR_AdConfiguration_v3", "no-ads");
    }

    private static Map<String, String> with(Map<String, String> original, String key, String value) {
        Map<String, String> result = original == null ? new HashMap<>() : new HashMap<>(original);
        result.put(key, value);
        return result;
    }
}
