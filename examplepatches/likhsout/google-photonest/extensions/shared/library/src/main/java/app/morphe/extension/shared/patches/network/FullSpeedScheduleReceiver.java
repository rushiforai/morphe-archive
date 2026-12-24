package app.morphe.extension.shared.patches.network;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import app.morphe.extension.shared.Logger;

/**
 * Non-exported broadcast receiver triggered at Full-Speed Network schedule window boundaries
 * ({@link FullSpeedNetworkManager#ACTION_SCHEDULE_TICK}) and timed boost expiration
 * ({@link FullSpeedNetworkManager#ACTION_TIMED_EXPIRE}).
 */
public final class FullSpeedScheduleReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        if (context == null || intent == null) return;
        String action = intent.getAction();
        if (FullSpeedNetworkManager.ACTION_STOP_NOW.equals(action)) {
            Logger.printInfo(() -> "FullSpeedScheduleReceiver: Stop Boost action triggered");
            FullSpeedNetworkManager.setEnabled(context, false);
            FullSpeedNetworkManager.clearTimedBoost(context);
            return;
        }
        if (FullSpeedNetworkManager.ACTION_SCHEDULE_TICK.equals(action)
                || FullSpeedNetworkManager.ACTION_TIMED_EXPIRE.equals(action)) {
            Logger.printDebug(() -> "FullSpeedScheduleReceiver triggered: " + action);
            FullSpeedNetworkManager.syncState(context);
        }
    }
}
