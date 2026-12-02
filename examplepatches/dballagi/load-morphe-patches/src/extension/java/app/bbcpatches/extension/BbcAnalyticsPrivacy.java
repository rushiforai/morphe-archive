package app.bbcpatches.extension;

import java.util.Map;

public final class BbcAnalyticsPrivacy {
    private BbcAnalyticsPrivacy() {}

    public static void configureEcho(Map<String, String> config) {
        for (String key : new String[] {
                "enabled", "auto-start", "ati.enabled", "comscore.enabled", "ukom.enabled",
                "barb.enabled", "bag.enabled", "appsflyer.enabled", "test.enabled",
                "webview_cookies_enabled", "use_ess"
        }) {
            config.put(key, "false");
        }
    }
}
