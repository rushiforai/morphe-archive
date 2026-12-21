package com.unity3d.player;

import android.app.Activity;
import app.morphe.extension.stickwarlegacy.PairIpBridge;

/** Recreated PairIP callback holder for UnityPlayerActivity.onResume. */
public abstract class UnityPlayerActivity$c2020060320 extends Activity {
    private static final String HOLDER = "com.unity3d.player.UnityPlayerActivity";

    public static void onResume(UnityPlayerActivity activity) {
        PairIpBridge.callStatic(HOLDER, "onResume$xKjOaGga", activity);
        Object player = PairIpBridge.getField(activity, "mUnityPlayer");
        PairIpBridge.callStatic(HOLDER, "onResume$QiK1A1At", player);
    }
}
