package com.facebook;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import app.morphe.extension.daysbygone.PairIpBridge;

/** Recreated PairIP callback holder for CustomTabActivity.onCreate. */
public abstract class CustomTabActivity$c2020060317 extends Activity {
    private static final String HOLDER = "com.facebook.CustomTabActivity";

    public static void onCreate(CustomTabActivity activity, Bundle savedInstanceState) {
        PairIpBridge.callStatic(HOLDER, "onCreate$6reNDEe5", activity, savedInstanceState);
        Intent intent = (Intent) PairIpBridge.newInstance(
                "android.content.Intent", activity, CustomTabMainActivity.class);
        Object action = PairIpBridge.getStaticField(HOLDER, "CUSTOM_TAB_REDIRECT_ACTION");
        PairIpBridge.callStatic(HOLDER, "setAction$jK1zBGs5", intent, action);
        Object extraUrl = PairIpBridge.getStaticField(
                "com.facebook.CustomTabMainActivity", "EXTRA_URL");
        Object currentIntent = PairIpBridge.callStatic(HOLDER, "getIntent$DcLAhuIR", activity);
        Object dataString = PairIpBridge.callStatic(
                HOLDER, "getDataString$vy56KHxa", currentIntent);
        PairIpBridge.callStatic(HOLDER, "putExtra$GfuYsPRv", intent, extraUrl, dataString);
        PairIpBridge.callStatic(HOLDER, "addFlags$gjXW6N7d", intent, 0x24000000);
        PairIpBridge.callStatic(HOLDER, "startActivityForResult$qvMZR677", activity, intent, 2);
    }
}
