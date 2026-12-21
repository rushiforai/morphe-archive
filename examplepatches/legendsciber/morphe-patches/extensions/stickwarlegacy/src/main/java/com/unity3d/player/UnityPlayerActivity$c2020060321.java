package com.unity3d.player;

import android.app.Activity;
import app.morphe.extension.stickwarlegacy.PairIpBridge;

/** Recreated PairIP callback holder for UnityPlayerActivity.onStart. */
public abstract class UnityPlayerActivity$c2020060321 extends Activity {
    private static final String HOLDER = "com.unity3d.player.UnityPlayerActivity";

    public static void onStart(UnityPlayerActivity activity) {
        PairIpBridge.callStatic(HOLDER, "onStart$pk3mXokS", activity);
        Object player = PairIpBridge.getField(activity, "mUnityPlayer");
        PairIpBridge.callStatic(HOLDER, "onStart$wliEbcJ8", player);
    }
}
