package com.unity3d.player;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import app.morphe.extension.stickwarlegacy.PairIpBridge;

/** Recreated PairIP callback holder for UnityPlayerActivity.onCreate. */
public abstract class UnityPlayerActivity$c2020060317 extends Activity {
    private static final String HOLDER = "com.unity3d.player.UnityPlayerActivity";

    public static void onCreate(UnityPlayerActivity activity, Bundle savedInstanceState) {
        PairIpBridge.callStatic(HOLDER, "requestWindowFeature$ERHF1UP5", activity, 1);
        PairIpBridge.callStatic(HOLDER, "onCreate$CjcJr1lj", activity, savedInstanceState);
        Intent intent = (Intent) PairIpBridge.callStatic(HOLDER, "getIntent$6iUOInjT", activity);
        String commandLine = (String) PairIpBridge.callStatic(
                HOLDER, "getStringExtra$CEbv0A1e", intent, "unity");
        commandLine = (String) PairIpBridge.callStatic(
                HOLDER, "updateUnityCommandLineArguments$nWbOyr73", activity, commandLine);
        Intent launchIntent = (Intent) PairIpBridge.callStatic(HOLDER, "getIntent$Ioogdg6e", activity);
        PairIpBridge.callStatic(HOLDER, "putExtra$4wDqzSUn", launchIntent, "unity", commandLine);
        Object player = PairIpBridge.newInstance(
                "com.unity3d.player.UnityPlayerForActivityOrService", activity, activity);
        PairIpBridge.setField(activity, "mUnityPlayer", player);
        Object frameLayout = PairIpBridge.callStatic(HOLDER, "getFrameLayout$LQ7Vl3KK", player);
        PairIpBridge.callStatic(HOLDER, "setContentView$Hm8E4M9e", activity, frameLayout);
        Object currentPlayer = PairIpBridge.getField(activity, "mUnityPlayer");
        Object currentFrameLayout = PairIpBridge.callStatic(
                HOLDER, "getFrameLayout$2hlEE1on", currentPlayer);
        PairIpBridge.callStatic(HOLDER, "requestFocus$6u7K1BDt", currentFrameLayout);
    }
}
