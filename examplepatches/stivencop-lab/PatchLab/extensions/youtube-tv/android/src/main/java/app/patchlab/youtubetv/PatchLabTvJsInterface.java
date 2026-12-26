package app.patchlab.youtubetv;

import android.app.Activity;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.widget.Toast;
import dev.cobalt.coat.javabridge.CobaltJavaScriptAndroidObject;
import dev.cobalt.coat.javabridge.CobaltJavaScriptInterface;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Java-to-JavaScript bridge registered on Chrobalt's JavascriptInjectorImpl as `window.PatchLabTV`.
 * Implements CobaltJavaScriptAndroidObject to match Cobalt's native bridge contract exactly.
 */
public final class PatchLabTvJsInterface implements CobaltJavaScriptAndroidObject {
    public static final String INTERFACE_NAME = "PatchLabTV";
    private static final String TAG = "PatchLabTV";
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    public static final AtomicInteger jsInjectedCount = new AtomicInteger(0);
    public static final AtomicInteger adsBlockedCount = new AtomicInteger(0);
    public static final AtomicInteger sbSkippedCount = new AtomicInteger(0);
    public static final AtomicInteger rydLoadedCount = new AtomicInteger(0);
    public static final AtomicInteger deArrowAppliedCount = new AtomicInteger(0);

    @Override
    public String getJavaScriptInterfaceName() {
        return INTERFACE_NAME;
    }

    @CobaltJavaScriptInterface
    public String getConfigJson() {
        return PatchLabTvPrefs.toConfigJson();
    }

    @CobaltJavaScriptInterface
    public void fetchSponsorBlock(String videoId) {
        PatchLabTvHttp.fetchSponsorBlockAsync(videoId);
    }

    @CobaltJavaScriptInterface
    public void fetchRyd(String videoId) {
        PatchLabTvHttp.fetchRydAsync(videoId);
    }

    @CobaltJavaScriptInterface
    public void fetchDeArrow(String videoId) {
        PatchLabTvHttp.fetchDeArrowAsync(videoId);
    }

    @CobaltJavaScriptInterface
    public void recordEvent(String kind) {
        if ("injected".equals(kind)) {
            int n = jsInjectedCount.incrementAndGet();
            Log.i(TAG, "PatchLab TV JS runtime active (injections=" + n + ")");
        } else if ("ad".equals(kind)) {
            adsBlockedCount.incrementAndGet();
        } else if ("sb".equals(kind)) {
            sbSkippedCount.incrementAndGet();
        } else if ("ryd".equals(kind)) {
            rydLoadedCount.incrementAndGet();
        } else if ("dearrow".equals(kind)) {
            deArrowAppliedCount.incrementAndGet();
        }
    }

    @CobaltJavaScriptInterface
    public void openSettings() {
        MAIN.post(new Runnable() {
            @Override
            public void run() {
                Activity act = PatchLabTvRuntime.getActiveActivity();
                if (act != null && !act.isFinishing() && !act.isDestroyed()) {
                    PatchLabTvSettingsDialog.show(act);
                }
            }
        });
    }

    @CobaltJavaScriptInterface
    public void showToast(final String message) {
        if (message == null || message.isEmpty() || !PatchLabTvPrefs.isShowToastsEnabled()) return;
        MAIN.post(new Runnable() {
            @Override
            public void run() {
                Activity act = PatchLabTvRuntime.getActiveActivity();
                if (act != null && !act.isFinishing() && !act.isDestroyed()) {
                    Toast.makeText(act, message, Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    @CobaltJavaScriptInterface
    public String getDiagnosticsJson() {
        return "{"
            + "\"injected\":" + jsInjectedCount.get() + ","
            + "\"adsBlocked\":" + adsBlockedCount.get() + ","
            + "\"sbSkipped\":" + sbSkippedCount.get() + ","
            + "\"rydLoaded\":" + rydLoadedCount.get() + ","
            + "\"deArrowApplied\":" + deArrowAppliedCount.get() + ","
            + "\"sbLookups\":" + PatchLabTvHttp.sbLookups.get() + ","
            + "\"rydLookups\":" + PatchLabTvHttp.rydLookups.get() + ","
            + "\"deArrowLookups\":" + PatchLabTvHttp.deArrowLookups.get() + ","
            + "\"codecMode\":\"" + PatchLabTvPrefs.getCodecMode() + "\","
            + "\"lowRam\":" + PatchLabTvPrefs.isEffectiveLowRam(null) + ","
            + "\"bridgeDisabled\":" + PatchLabTvPrefs.isBridgeAutoDisabled() + ","
            + "\"evalDisabled\":" + PatchLabTvPrefs.isEvalAutoDisabled() + ","
            + "\"experimental\":true,"
            + "\"hostVersion\":\"" + PatchLabTvPrefs.getHostVersion() + "\""
            + "}";
    }
}
