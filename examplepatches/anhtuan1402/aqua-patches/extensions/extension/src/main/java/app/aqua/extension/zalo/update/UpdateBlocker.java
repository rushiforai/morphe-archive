package app.aqua.extension.zalo.update;

import app.aqua.extension.zalo.settings.AquaPrefs;
import app.aqua.extension.zalo.shared.ZaloEnv;

/** Blocks Zalo's built-in app update prompts and update notifications when enabled. */
@SuppressWarnings("unused")
public final class UpdateBlocker {
    private UpdateBlocker() { }

    public static boolean isUpdatePopupDisabled() {
        return AquaPrefs.bool(
            ZaloEnv.appContext(),
            AquaPrefs.DISABLE_UPDATE_POPUPS,
            AquaPrefs.DEFAULT_DISABLE_UPDATE_POPUPS
        );
    }

    /** Returns null to skip Play Core in-app update check when update blocking is active. */
    public static Object filterAppUpdateManager(Object manager) {
        return isUpdatePopupDisabled() ? null : manager;
    }
}
