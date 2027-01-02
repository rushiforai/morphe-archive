package dev.electroundead.gboardvoice.tts;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/**
 * Handles Stop and live speed-cycle actions from the compact TTS playback notification.
 */
public final class TtsControlReceiver extends BroadcastReceiver {
    public static final String ACTION_STOP = "dev.electroundead.gboardvoice.tts.ACTION_STOP";
    public static final String ACTION_CYCLE_SPEED = "dev.electroundead.gboardvoice.tts.ACTION_CYCLE_SPEED";
    public static final String ACTION_SPEED_DOWN = "dev.electroundead.gboardvoice.tts.ACTION_SPEED_DOWN";
    public static final String ACTION_SPEED_UP = "dev.electroundead.gboardvoice.tts.ACTION_SPEED_UP";
    static final int NOTIF_SPEED_STEP_PERCENT = 25;

    @Override
    public void onReceive(Context context, Intent intent) {
        if (context == null || intent == null) return;
        String action = intent.getAction();
        if (ACTION_STOP.equals(action)) {
            TtsBridge.stop();
        } else if (ACTION_SPEED_DOWN.equals(action)) {
            TtsBridge.stepSpeedAndRestart(context, -NOTIF_SPEED_STEP_PERCENT);
        } else if (ACTION_SPEED_UP.equals(action)) {
            TtsBridge.stepSpeedAndRestart(context, NOTIF_SPEED_STEP_PERCENT);
        } else if (ACTION_CYCLE_SPEED.equals(action)) {
            TtsBridge.cycleSpeedAndRestart(context);
        }
    }
}
