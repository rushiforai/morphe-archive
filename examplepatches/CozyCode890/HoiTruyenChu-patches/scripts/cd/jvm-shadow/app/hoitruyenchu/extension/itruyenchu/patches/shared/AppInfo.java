package app.hoitruyenchu.extension.itruyenchu.patches.shared;

/**
 * JVM test double of AppInfo, loaded before the real class (see scripts/cd/unit_tests.py).
 * Hosts point to nothing by default (connection refused at once); a test that serves the public
 * files sets {@code AppInfo.STATIC_URLS[0] = "http://127.0.0.1:<port>"}.
 */
public final class AppInfo {
    public static final int V3_0_0 = 11;
    public static final String[] STATIC_URLS = {"http://127.0.0.1:9", "http://127.0.0.1:9"};
    public static volatile int VERSION_CODE = V3_0_0;
    public static volatile String API_URL = "http://127.0.0.1:9";

    private AppInfo() {
    }

    public static int versionCode() {
        return VERSION_CODE;
    }

    public static boolean isV3() {
        return VERSION_CODE >= V3_0_0;
    }

    public static String apiUrl() {
        return API_URL;
    }

    public static String otherApiUrl() {
        return API_URL;
    }

    /** Restores the defaults between tests. */
    public static void reset() {
        STATIC_URLS[0] = "http://127.0.0.1:9";
        STATIC_URLS[1] = "http://127.0.0.1:9";
        VERSION_CODE = V3_0_0;
        API_URL = "http://127.0.0.1:9";
    }
}
