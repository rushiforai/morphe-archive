package com.unity3d.player;

import android.app.Activity;
import app.morphe.extension.daysbygone.PairIpBridge;

/** Recreated PairIP callback holder for UnityPlayerActivity.onStart. */
public abstract class UnityPlayerActivity$c2020060321 extends Activity {
    private static final String HOLDER = "com.unity3d.player.UnityPlayerActivity";

    public static void onStart(UnityPlayerActivity activity) {
        PairIpBridge.callStatic(HOLDER, "onStart$EhrvN103", activity);
        Object player = PairIpBridge.getField(activity, "mUnityPlayer");
        PairIpBridge.callStatic(HOLDER, "onStart$6r14tl40", player);
    }
}
