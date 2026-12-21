package com.unity3d.player;

import android.app.Activity;
import app.morphe.extension.stickwarlegacy.PairIpBridge;

/** Recreated PairIP callback holder for UnityPlayerActivity.onStop. */
public abstract class UnityPlayerActivity$c2020060322 extends Activity {
    private static final String HOLDER = "com.unity3d.player.UnityPlayerActivity";

    public static void onStop(UnityPlayerActivity activity) {
        PairIpBridge.callStatic(HOLDER, "onStop$iJwWFpde", activity);
        Object player = PairIpBridge.getField(activity, "mUnityPlayer");
        PairIpBridge.callStatic(HOLDER, "onStop$FAgVnK36", player);
    }
}
