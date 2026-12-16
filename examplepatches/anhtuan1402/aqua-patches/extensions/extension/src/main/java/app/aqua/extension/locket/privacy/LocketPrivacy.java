package app.aqua.extension.locket.privacy;

import android.graphics.Bitmap;

import app.aqua.extension.locket.settings.LocketSettings;

/**
 * Runtime hooks for Gold badge state, share watermarks, ghost mode, and telemetry.
 */
@SuppressWarnings("unused")
public final class LocketPrivacy {

    private static final Bitmap TRANSPARENT_1X1 =
        Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888);

    private LocketPrivacy() { }

    public static Boolean goldBadgeServerValue(Boolean server, Boolean localOverride) {
        if (LocketSettings.isGoldBadgeEnabled()) {
            return Boolean.TRUE;
        }
        return server;
    }

    public static Bitmap applyShareWatermarkSetting(Bitmap watermarkBitmap) {
        if (LocketSettings.isRemoveShareWatermarkEnabled()) {
            return TRANSPARENT_1X1;
        }
        return watermarkBitmap;
    }

    public static boolean shouldBlockViewedMoment() {
        return LocketSettings.isGhostViewEnabled();
    }

    public static boolean shouldBlockGroupRead() {
        return LocketSettings.isGhostViewEnabled();
    }

    public static boolean shouldBlockTelemetry() {
        return LocketSettings.isTelemetryDisabled();
    }

    public static boolean shouldBlockSentryScreenshot() {
        return LocketSettings.isTelemetryDisabled() || LocketSettings.isScreenshotPrivacyEnabled();
    }

    public static boolean effectiveAttachScreenshot(boolean requested) {
        return !shouldBlockSentryScreenshot() && requested;
    }
}
