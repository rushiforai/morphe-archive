package app.template.extension.zalo.privacy;

import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.settings.NezumiPrefs;
import app.template.extension.zalo.settings.RestartPrompt;
import app.template.extension.zalo.shared.ZaloEnv;

/** "Block telemetry": Zalo's usage tracking and Crashlytics reports. Decided once per process, so a change needs a restart. */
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

    private static final class Startup {
        static final boolean BLOCKED =
            NezumiPrefs.bool(ZaloEnv.appContext(Patch.BLOCK_TELEMETRY), NezumiPrefs.BLOCK_TELEMETRY, true);

        static {
            RestartPrompt.track(NezumiPrefs.BLOCK_TELEMETRY, BLOCKED);
        }
    }
}
