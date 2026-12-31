package app.template.extension.zalo.search;

import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.settings.NezumiPrefs;
import app.template.extension.zalo.shared.ZaloEnv;

/** "Hide search promotions": shortcuts Zalo adds by itself, Official Account ads and trends on the search screen. */
@SuppressWarnings("unused")
public final class SearchPromotions {
    private SearchPromotions() { }

    public static boolean isHidden() {
        return NezumiPrefs.bool(ZaloEnv.appContext(Patch.HIDE_SEARCH_PROMOTIONS), NezumiPrefs.HIDE_SEARCH_PROMOTIONS, false);
    }

    /** Zalo's Official Account ads switch; the ads are not even requested at 0. */
    public static int oaAds(int enabled) {
        return isHidden() ? 0 : enabled;
    }

    /** The JSON list of trends given to the search screen. */
    public static String trending(String json) {
        return isHidden() ? "[]" : json;
    }
}
