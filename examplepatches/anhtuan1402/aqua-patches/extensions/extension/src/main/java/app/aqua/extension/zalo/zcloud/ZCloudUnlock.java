package app.aqua.extension.zalo.zcloud;

import android.content.Context;

import app.aqua.extension.zalo.settings.AquaPrefs;
import app.aqua.extension.zalo.shared.ZaloEnv;

/** Runtime toggle helper for unlocking ZCloud client-side feature gates. */
public final class ZCloudUnlock {
    private ZCloudUnlock() { }

    public static boolean isEnabled() {
        Context context = ZaloEnv.appContext();
        return context == null || AquaPrefs.bool(context, AquaPrefs.UNLOCK_ZCLOUD, AquaPrefs.DEFAULT_UNLOCK_ZCLOUD);
    }
}
