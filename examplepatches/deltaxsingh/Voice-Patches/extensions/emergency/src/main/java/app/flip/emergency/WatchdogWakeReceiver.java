package app.flip.emergency;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Process;
import android.util.Log;

/**
 * Minimal explicit receiver invoked by Native Watchdog v3 as a fallback wake mechanism
 * after unstopping a force-stopped package if content-provider ping did not start a process.
 */
public class WatchdogWakeReceiver extends BroadcastReceiver {
    private static final String TAG = "MorpheWatchdog";

    @Override
    public void onReceive(Context context, Intent intent) {
        CallReliabilityManager.init(context);
        Log.w(TAG, "WatchdogWakeReceiver woke process (pid=" + Process.myPid() + ")");
    }
}
