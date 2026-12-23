package com.google.android.gms.auth.api.signin;

import android.app.Service;
import android.content.Intent;
import android.os.IBinder;
import android.util.Log;
import app.morphe.extension.daysbygone.PairIpBridge;

/** Recreated PairIP callback holder for RevocationBoundService.onBind. */
public abstract class RevocationBoundService$c2020060317 extends Service {
    private static final String HOLDER =
            "com.google.android.gms.auth.api.signin.RevocationBoundService";
    private static final String TAG = "RevocationService";

    public static IBinder onBind(RevocationBoundService service, Intent intent) {
        String disconnect =
                "com.google.android.gms.auth.api.signin.RevocationBoundService.disconnect";
        Object action = PairIpBridge.callStatic(HOLDER, "getAction$z9LTkmqM", intent);
        boolean isDisconnect = (Boolean) PairIpBridge.callStatic(
                HOLDER, "equals$njqA3XeF", disconnect, action);
        if (isDisconnect) {
            String clear =
                    "com.google.android.gms.auth.api.signin.RevocationBoundService.clearClientState";
            Object clearAction = PairIpBridge.callStatic(
                    HOLDER, "getAction$TAwy8r0z", intent);
            boolean isClear = (Boolean) PairIpBridge.callStatic(
                    HOLDER, "equals$5vHnAblV", clear, clearAction);
            if (!isClear) {
                Object otherAction = PairIpBridge.callStatic(
                        HOLDER, "getAction$22bVqQaQ", intent);
                String actionText = String.valueOf(otherAction);
                int length = (Integer) PairIpBridge.callStatic(
                        HOLDER, "length$pIg0kdSw", actionText);
                String prefix = "Unknown action sent to RevocationBoundService: ";
                String message = length != 0
                        ? (String) PairIpBridge.callStatic(
                                HOLDER, "concat$XhOA5xgY", prefix, actionText)
                        : new String(prefix);
                Log.w(TAG, message);
                return null;
            }
        }
        if (Log.isLoggable(TAG, Log.VERBOSE)) {
            Object actionValue = PairIpBridge.callStatic(
                    HOLDER, "getAction$ZB72UJHT", intent);
            String actionText = String.valueOf(actionValue);
            int length = (Integer) PairIpBridge.callStatic(
                    HOLDER, "length$SDK7kaJn", actionText);
            String prefix = "RevocationBoundService handling ";
            String message = length != 0
                    ? (String) PairIpBridge.callStatic(
                            HOLDER, "concat$1G5v6B3K", prefix, actionText)
                    : new String(prefix);
            Log.v(TAG, message);
        }
        return (IBinder) PairIpBridge.newInstance(
                "com.google.android.gms.auth.api.signin.internal.zzw", service);
    }
}
