package app.template.extension.zalo.privacy;

import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.settings.NezumiPrefs;
import app.template.extension.zalo.settings.RestartPrompt;
import app.template.extension.zalo.shared.ZaloEnv;

/**
 * "Block background trackers": reports Zalo makes on its own while it runs. Zalo reads most of their settings once
 * per process, so the switch is too, and a change needs a restart.
 */
@SuppressWarnings("unused")
public final class BackgroundTrackers {
    private BackgroundTrackers() { }

    /** A server setting that turns a tracker on with 1. */
    public static int setting(int original) {
        return Startup.BLOCKED ? 0 : original;
    }

    /** A coordinate read from a photo; 0 is what Zalo reports for a photo without a location. */
    public static double photoCoordinate(double original) {
        return Startup.BLOCKED ? 0 : original;
    }

    private static final class Startup {
        static final boolean BLOCKED = NezumiPrefs.bool(ZaloEnv.appContext(Patch.BLOCK_BACKGROUND_TRACKERS),
            NezumiPrefs.BLOCK_BACKGROUND_TRACKERS, false);

        static {
            RestartPrompt.track(NezumiPrefs.BLOCK_BACKGROUND_TRACKERS, BLOCKED);
        }
    }
}
