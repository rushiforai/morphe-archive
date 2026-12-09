// extensions/deezer/src/main/java/app/zaxor/extension/deezer/DeezerHooks.java
package app.zaxor.extension.deezer;

@SuppressWarnings("unused")
public final class DeezerHooks {
    private static volatile String activeSessionBearer = null;

    private DeezerHooks() {}

    public static boolean isDisableTrackingActive() {
        return DeezerSettings.isFeatureActive(DeezerPatchFeature.DISABLE_TRACKING);
    }

    public static boolean isDisableScreenshotDetectionActive() {
        return DeezerSettings.isFeatureActive(DeezerPatchFeature.DISABLE_SCREENSHOT_DETECTION);
    }

    public static boolean isUnisonBridgeActive() {
        return DeezerSettings.isFeatureActive(DeezerPatchFeature.UNISON_BRIDGE);
    }

    public static void onAuthorizationHeader(String header) {
        if (!isUnisonBridgeActive()) {
            activeSessionBearer = null;
            return;
        }
        if (header != null && header.startsWith("Bearer ")) {
            activeSessionBearer = header;
        }
    }

    public static boolean hasActiveBridgeSession() {
        return isUnisonBridgeActive() && activeSessionBearer != null;
    }

    public static void clearBridgeSession() {
        activeSessionBearer = null;
    }
}
