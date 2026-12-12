package app.voidhack.extension.applemusic.immersive;

import android.content.Context;
import android.content.SharedPreferences;

final class ImmersivePrefs {
    static final int[] TIMEOUTS = {0, 3000, 4000, 6000, 10000};
    final SharedPreferences store;
    final boolean enabled, artwork, crop, bars, awake, title;
    final int timeout;

    ImmersivePrefs(Context context) {
        store = context.getSharedPreferences("voidhack_immersive_player", Context.MODE_PRIVATE);
        enabled = store.getBoolean("enabled", true);
        artwork = store.getBoolean("artwork", true);
        crop = store.getBoolean("crop", false);
        bars = store.getBoolean("bars", true);
        awake = store.getBoolean("awake", true);
        title = store.getBoolean("title", false);
        timeout = store.getInt("timeout", 4000);
    }
}
