package cv.nguoiquanli.nqlpatches.extension.soundcloud;

import android.content.Context;

import com.soundcloud.android.features.bottomsheet.track.TrackMenuItem;

/**
 * "Advanced audio settings" entry in the track bottom sheet menu.
 * Resolves its string and vector icon resource IDs by name at runtime.
 */
public final class AdvancedAudioMenuItem extends TrackMenuItem {

    private static volatile int cachedTitleId;
    private static volatile int cachedIconId;

    public AdvancedAudioMenuItem() {
        super(resolveTitleId(), resolveIconId(), true, null, null, 0x7c);
    }

    private static int resolveTitleId() {
        int id = cachedTitleId;
        if (id != 0) return id;
        id = resolve("morphe_advanced_audio_settings", "string");
        if (id == 0) return android.R.string.untitled;
        cachedTitleId = id;
        return id;
    }

    private static int resolveIconId() {
        int id = cachedIconId;
        if (id != 0) return id;
        id = resolve("morphe_advanced_audio_icon", "drawable");
        if (id == 0) id = resolve("ic_actions_behind_track", "drawable");
        if (id == 0) return android.R.drawable.ic_menu_manage;
        cachedIconId = id;
        return id;
    }

    private static int resolve(String name, String type) {
        Context ctx = cv.nguoiquanli.nqlpatches.extension.soundcloud.audio.PlaybackBridge.getAppContext();
        if (ctx == null) {
            try {
                Object app = Class.forName("android.app.ActivityThread")
                        .getMethod("currentApplication").invoke(null);
                if (app instanceof Context) {
                    ctx = (Context) app;
                }
            } catch (Exception ignored) {
            }
        }
        if (ctx == null) return 0;
        return ctx.getResources().getIdentifier(name, type, ctx.getPackageName());
    }
}
