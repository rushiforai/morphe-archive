// extensions/remini/src/main/java/app/zaxor/extension/remini/ReminiHooks.java
package app.zaxor.extension.remini;

import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

@SuppressWarnings("unused")
public final class ReminiHooks {
    private ReminiHooks() {}

    public static boolean isDisableAdsActive() {
        return ReminiSettings.isFeatureActive(ReminiPatchFeature.DISABLE_ADS_MEDIATION);
    }

    public static boolean isDisableTelemetryActive() {
        return ReminiSettings.isFeatureActive(ReminiPatchFeature.DISABLE_TELEMETRY);
    }

    public static boolean isDisableScreenshotDetectionActive() {
        return ReminiSettings.isFeatureActive(ReminiPatchFeature.DISABLE_SCREENSHOT_DETECTION);
    }
}
