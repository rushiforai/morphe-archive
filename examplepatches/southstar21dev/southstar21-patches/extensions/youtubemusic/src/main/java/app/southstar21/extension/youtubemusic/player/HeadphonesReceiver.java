package app.southstar21.extension.youtubemusic.player;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;

import app.southstar21.extension.youtubemusic.YouTubeMusicHooks;
import app.southstar21.extension.youtubemusic.settings.Settings;

/**
 * Told by Android when Bluetooth headphones, a speaker or a car connect, for {@link AutoPlay}. In the
 * manifest, but off until its switch is on. Only Android may send these actions.
 */
public final class HeadphonesReceiver extends BroadcastReceiver {
    private static final String A2DP = "android.bluetooth.a2dp.profile.action.CONNECTION_STATE_CHANGED";
    private static final String LE_AUDIO = "android.bluetooth.action.LE_AUDIO_CONNECTION_STATE_CHANGED";
    private static final String STATE = "android.bluetooth.profile.extra.STATE";
    private static final int CONNECTED = 2;
    /** A receiver has 10 seconds in all. */
    private static final long WAIT_MS = 8000;

    @Override
    public void onReceive(Context context, Intent intent) {
        try {
            String action = intent == null ? null : intent.getAction();
            if (!A2DP.equals(action) && !LE_AUDIO.equals(action)) return;
            if (intent.getIntExtra(STATE, 0) != CONNECTED) return;
            Context app = context.getApplicationContext();
            Settings.init(app);
            if (!PlayerTweaksPatch.isIncluded() || !Settings.autoPlayBluetooth()) return;
            PendingResult result = goAsync();
            AutoPlay.onBluetooth(app, WAIT_MS, result::finish);
        } catch (Throwable t) {
            Log.e(YouTubeMusicHooks.TAG, "Auto play", t);
        }
    }
}
