package com.discord.socialsdk;

import android.app.Activity;
import android.content.Intent;
import app.morphe.extension.stickwarlegacy.PairIpBridge;

/** Recreated PairIP callback holder for Discord AuthenticationActivity.onResume. */
public abstract class AuthenticationActivity$c2020060318 extends Activity {
    private static final String HOLDER = "com.discord.socialsdk.AuthenticationActivity";

    public static void onResume(AuthenticationActivity activity) {
        PairIpBridge.callStatic(HOLDER, "onResume$VZoLejNj", activity);
        Intent intent = (Intent) PairIpBridge.callStatic(HOLDER, "getIntent$PVsDxJmC", activity);
        boolean handled = (Boolean) PairIpBridge.callStatic(
                HOLDER, "handleIntentReceived$izZXgL2y", activity, intent);
        if (handled) {
            PairIpBridge.callStatic(HOLDER, "finish$8Av29KpZ", activity);
            return;
        }
        if (!(Boolean) PairIpBridge.getField(activity, "hasResumedBefore")) {
            PairIpBridge.setField(activity, "hasResumedBefore", true);
            return;
        }
        PairIpBridge.callStatic(HOLDER, "finish$FjkxXaS2", activity);
    }
}
