package com.google.android.gms.nearby.exposurenotification;

import android.app.Service;
import android.content.Intent;
import android.os.Handler;
import android.os.IBinder;
import android.os.Messenger;
import app.morphe.extension.stickwarlegacy.PairIpBridge;

/** Recreated PairIP callback holder for Google Play services WakeUpService.onBind. */
public abstract class WakeUpService$c2020060317 extends Service {
    private static final String HOLDER =
            "com.google.android.gms.nearby.exposurenotification.WakeUpService";

    public static final IBinder onBind(WakeUpService service, Intent intent) {
        Object handler = PairIpBridge.newInstance(
                "com.google.android.gms.nearby.exposurenotification.zzr", (Object) null);
        Messenger messenger = new Messenger((Handler) handler);
        return (IBinder) PairIpBridge.callStatic(HOLDER, "getBinder$fHrp5JhQ", messenger);
    }
}
