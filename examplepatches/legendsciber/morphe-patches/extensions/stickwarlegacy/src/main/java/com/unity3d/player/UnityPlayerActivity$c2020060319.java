package com.unity3d.player;

import android.app.Activity;
import app.morphe.extension.stickwarlegacy.PairIpBridge;

/** Recreated PairIP callback holder for UnityPlayerActivity.onPause. */
public abstract class UnityPlayerActivity$c2020060319 extends Activity {
    private static final String HOLDER = "com.unity3d.player.UnityPlayerActivity";

    public static void onPause(UnityPlayerActivity activity) {
        PairIpBridge.callStatic(HOLDER, "onPause$Xs2g11O0", activity);
        Object player = PairIpBridge.getField(activity, "mUnityPlayer");
        PairIpBridge.callStatic(HOLDER, "onPause$n0iraU53", player);
    }
}
