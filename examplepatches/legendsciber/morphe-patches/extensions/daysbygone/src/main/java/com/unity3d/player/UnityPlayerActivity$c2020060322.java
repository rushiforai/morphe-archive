package com.unity3d.player;

import android.app.Activity;
import app.morphe.extension.daysbygone.PairIpBridge;

/** Recreated PairIP callback holder for UnityPlayerActivity.onStop. */
public abstract class UnityPlayerActivity$c2020060322 extends Activity {
    private static final String HOLDER = "com.unity3d.player.UnityPlayerActivity";

    public static void onStop(UnityPlayerActivity activity) {
        PairIpBridge.callStatic(HOLDER, "onStop$ENdZB57b", activity);
        Object player = PairIpBridge.getField(activity, "mUnityPlayer");
        PairIpBridge.callStatic(HOLDER, "onStop$Ui4Y1tal", player);
    }
}
