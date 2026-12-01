package app.spicetify.extension.spotify.extensions;

import android.content.Context;
import android.util.Log;

/** Android port of Spicetify's Auto Skip Explicit (Christian Spotify) extension. */
public final class AutoSkipExplicit {
    private static final PlayerBridge.StateListener LISTENER = AutoSkipExplicit::onState;
    private static String lastHandledTrackUid;

    private AutoSkipExplicit() {}

    static void register() {
        Extensions.onSwitch(Extensions.AUTO_SKIP_EXPLICIT, AutoSkipExplicit::onSwitch);
    }

    private static void onSwitch(Context context, boolean on) {
        if (!on) {
            PlayerBridge.removeStateListener(LISTENER);
            synchronized (AutoSkipExplicit.class) {
                lastHandledTrackUid = null;
            }
            return;
        }
        if (!Extensions.isOn(context, Extensions.AUTO_SKIP_EXPLICIT)) return;
        PlayerBridge.addStateListener(LISTENER);
        Esperanto.PlayerState state = PlayerBridge.lastState();
        if (state != null) onState(state);
    }

    /** Called on the player bridge thread. */
    private static void onState(Esperanto.PlayerState state) {
        try {
            handle(state);
        } catch (Throwable e) {
            Log.w("Spicetify", "Auto Skip Explicit couldn't process a player state", e);
        }
    }

    private static synchronized void handle(Esperanto.PlayerState state) {
        if (state == null || state.trackUid == null) return;
        Context context = Extensions.appContext();
        if (context == null || !Extensions.isOn(context, Extensions.AUTO_SKIP_EXPLICIT)) return;
        if (state.trackUid.equals(lastHandledTrackUid)) return;
        lastHandledTrackUid = state.trackUid;
        if (!state.explicit) return;

        PlayerBridge.call(Esperanto.CONTEXT_PLAYER, "SkipNext", Esperanto.skipNext(), new PlayerBridge.Result() {
            @Override
            public void done(byte[] body) {
                try {
                    int error = Esperanto.parseResult(body);
                    Extensions.status(Extensions.AUTO_SKIP_EXPLICIT,
                            error == Esperanto.FORBIDDEN ? "Spotify refused the skip" : "Skipped an explicit track");
                } catch (Throwable e) {
                    Log.w("Spicetify", "Auto Skip Explicit couldn't read the skip result", e);
                }
            }

            @Override
            public void failed(String reason) {
                Extensions.status(Extensions.AUTO_SKIP_EXPLICIT, "Couldn't skip: " + reason);
            }
        });
    }
}
