package com.unity3d.player;

import android.app.Activity;
import app.morphe.extension.daysbygone.PairIpBridge;

/** Recreated PairIP callback holder for UnityPlayerActivity.onResume. */
public abstract class UnityPlayerActivity$c2020060320 extends Activity {
    private static final String HOLDER = "com.unity3d.player.UnityPlayerActivity";

    public static void onResume(UnityPlayerActivity activity) {
        PairIpBridge.callStatic(HOLDER, "onResume$cxKRuUKA", activity);
        Object player = PairIpBridge.getField(activity, "mUnityPlayer");
        PairIpBridge.callStatic(HOLDER, "onResume$pWhRkyoN", player);
    }
}
