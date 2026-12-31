package app.template.extension.zalo.privacy;

import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.settings.NezumiPrefs;
import app.template.extension.zalo.settings.RestartPrompt;
import app.template.extension.zalo.shared.ZaloEnv;

/**
 * "Block telemetry": Zalo's usage tracking and Crashlytics reports, and, with a switch of its own, ad requests, log
 * uploads and quality reports. Both are decided once per process, so a change needs a restart.
 */
@SuppressWarnings("unused")
public final class Telemetry {
    private Telemetry() { }

    public static boolean isBlocked() {
        return Startup.BLOCKED;
    }

    /** The value for Crashlytics' own on/off setting, which it remembers across restarts. */
    public static boolean sendCrashReports(boolean original) {
        return original && !isBlocked();
    }

    public static boolean areEndpointsBlocked() {
        return Startup.ENDPOINTS_BLOCKED;
    }

    /** The value for the native socket's own on/off setting of its report. */
    public static int networkReport(int original) {
        return areEndpointsBlocked() ? 0 : original;
    }

    private static final class Startup {
        static final boolean BLOCKED =
            NezumiPrefs.bool(ZaloEnv.appContext(Patch.BLOCK_TELEMETRY), NezumiPrefs.BLOCK_TELEMETRY, true);
        static final boolean ENDPOINTS_BLOCKED =
            NezumiPrefs.bool(ZaloEnv.appContext(Patch.BLOCK_TELEMETRY), NezumiPrefs.BLOCK_AD_LOG_ENDPOINTS, false);

        static {
            RestartPrompt.track(NezumiPrefs.BLOCK_TELEMETRY, BLOCKED);
            RestartPrompt.track(NezumiPrefs.BLOCK_AD_LOG_ENDPOINTS, ENDPOINTS_BLOCKED);
        }
    }
}
