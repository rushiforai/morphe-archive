package app.aqua.extension.zalo.zstyle;

import android.content.Context;

import app.aqua.extension.zalo.settings.AquaPrefs;
import app.aqua.extension.zalo.shared.ZaloEnv;

/** Runtime toggle helper for unlocking zStyle client-side feature gates. */
public final class ZStyleUnlock {
    private ZStyleUnlock() { }

    public static boolean isEnabled() {
        Context context = ZaloEnv.appContext();
        return context == null || AquaPrefs.bool(context, AquaPrefs.UNLOCK_ZSTYLE, AquaPrefs.DEFAULT_UNLOCK_ZSTYLE);
    }
}
