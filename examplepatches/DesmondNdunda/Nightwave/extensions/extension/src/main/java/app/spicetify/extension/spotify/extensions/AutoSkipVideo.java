package app.spicetify.extension.spotify.extensions;

import android.content.Context;
import android.util.Log;

/** Android port of Spicetify's Auto Skip Video extension. */
public final class AutoSkipVideo {
    private static final PlayerBridge.StateListener LISTENER = AutoSkipVideo::onState;
    private static String lastHandledTrackUid;

    private AutoSkipVideo() {}

    static void register() {
        Extensions.onSwitch(Extensions.AUTO_SKIP_VIDEO, AutoSkipVideo::onSwitch);
    }

    private static void onSwitch(Context context, boolean on) {
        if (!on) {
            PlayerBridge.removeStateListener(LISTENER);
            synchronized (AutoSkipVideo.class) {
                lastHandledTrackUid = null;
            }
            return;
        }
        if (!Extensions.isOn(context, Extensions.AUTO_SKIP_VIDEO)) return;
        PlayerBridge.addStateListener(LISTENER);
        Esperanto.PlayerState state = PlayerBridge.lastState();
        if (state != null) onState(state);
    }

    /** Called on the player bridge thread. */
    private static void onState(Esperanto.PlayerState state) {
        try {
            handle(state);
        } catch (Throwable e) {
            Log.w("Spicetify", "Auto Skip Videos couldn't process a player state", e);
        }
    }

    private static synchronized void handle(Esperanto.PlayerState state) {
        if (state == null || state.trackUid == null || state.mediaType == null) return;
        Context context = Extensions.appContext();
        if (context == null || !Extensions.isOn(context, Extensions.AUTO_SKIP_VIDEO)) return;
        if (state.trackUid.equals(lastHandledTrackUid)) return;
        lastHandledTrackUid = state.trackUid;

        // Spotify also marks some ads as video media. Preserve them, as the desktop extension does.
        if (!"video".equals(state.mediaType) || state.advertisement) return;

        PlayerBridge.call(Esperanto.CONTEXT_PLAYER, "SkipNext", Esperanto.skipNext(), new PlayerBridge.Result() {
            @Override
            public void done(byte[] body) {
                try {
                    int error = Esperanto.parseResult(body);
                    Extensions.status(Extensions.AUTO_SKIP_VIDEO,
                            error == Esperanto.FORBIDDEN ? "Spotify refused the skip" : "Skipped a music video");
                } catch (Throwable e) {
                    Log.w("Spicetify", "Auto Skip Videos couldn't read the skip result", e);
                }
            }

            @Override
            public void failed(String reason) {
                Extensions.status(Extensions.AUTO_SKIP_VIDEO, "Couldn't skip: " + reason);
            }
        });
    }
}
