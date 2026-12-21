package com.google.android.play.core.assetpacks;

import android.app.Service;
import android.content.Intent;
import android.os.IBinder;
import app.morphe.extension.stickwarlegacy.PairIpBridge;

/** Recreated PairIP callback holder for Play Asset Delivery AssetPackExtractionService.onBind. */
public abstract class AssetPackExtractionService$c2020060317 extends Service {
    public static final IBinder onBind(AssetPackExtractionService service, Intent intent) {
        return (IBinder) PairIpBridge.getField(service, "a");
    }
}
