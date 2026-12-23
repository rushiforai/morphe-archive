package app.template.extension.niagara;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;


import app.template.extension.bridge.BridgeConstants;
import app.template.extension.bridge.BridgeLog;

/** Receives the broadcast the patched WeatherMaster sends after it refreshed its weather. */
public class WeatherUpdateReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        BridgeLog.init(context);
        BridgeLog.log("broadcast received");
        if (intent == null || !BridgeConstants.ACTION_WEATHER_UPDATED.equals(intent.getAction())) {
            return;
        }
        // The broadcast carries no data and the pull is verified by WeatherMaster's service,
        // so a spoofed sender can at most cause one refresh. Where the sender is known, check it.
        if (Build.VERSION.SDK_INT >= 34) {
            String sender = getSentFromPackage();
            if (sender != null && !isWeatherMaster(sender)) {
                return;
            }
        }
        final PendingResult pending = goAsync();
        NiagaraWeatherBridge.onWeatherBroadcast(context, pending::finish);
    }

    private static boolean isWeatherMaster(String packageName) {
        for (String candidate : BridgeConstants.WEATHERMASTER_PACKAGES) {
            if (candidate.equals(packageName)) {
                return true;
            }
        }
        return false;
    }
}
