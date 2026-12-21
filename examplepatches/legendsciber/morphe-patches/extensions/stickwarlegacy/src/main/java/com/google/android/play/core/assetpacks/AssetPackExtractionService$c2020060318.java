package com.google.android.play.core.assetpacks;

import android.app.Service;
import android.content.Context;
import app.morphe.extension.stickwarlegacy.PairIpBridge;

/** Recreated PairIP callback holder for Play Asset Delivery AssetPackExtractionService.onCreate. */
public abstract class AssetPackExtractionService$c2020060318 extends Service {
    private static final String HOLDER = "com.google.android.play.core.assetpacks.AssetPackExtractionService";

    public static final void onCreate(AssetPackExtractionService service) {
        PairIpBridge.callStatic(HOLDER, "onCreate$vcts4E2m", service);
        Context context = (Context) PairIpBridge.callStatic(
                HOLDER, "getApplicationContext$cgmhg9rb", service);
        Object extraction = PairIpBridge.callStatic(
                "com.google.android.play.core.assetpacks.d", "a", context);
        PairIpBridge.callStatic(HOLDER, "b$rgyWn18Y", extraction, service);
    }
}
