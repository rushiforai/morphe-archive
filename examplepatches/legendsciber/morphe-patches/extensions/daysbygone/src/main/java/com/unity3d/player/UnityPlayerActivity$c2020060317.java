package com.unity3d.player;

import android.app.Activity;
import android.os.Bundle;
import app.morphe.extension.daysbygone.PairIpBridge;

/** Recreated PairIP callback holder for UnityPlayerActivity.onCreate. */
public abstract class UnityPlayerActivity$c2020060317 extends Activity {
    private static final String HOLDER = "com.unity3d.player.UnityPlayerActivity";

    public static void onCreate(UnityPlayerActivity activity, Bundle savedInstanceState) {
        PairIpBridge.callStatic(HOLDER, "requestWindowFeature$J1oMqPiX", activity, 1);
        PairIpBridge.callStatic(HOLDER, "onCreate$C6dUx2XP", activity, savedInstanceState);
        Object intent = PairIpBridge.callStatic(HOLDER, "getIntent$WVMGwMp8", activity);
        String commandLine = (String) PairIpBridge.callStatic(
                HOLDER, "getStringExtra$6Di8ysoy", intent, "unity");
        commandLine = (String) PairIpBridge.callStatic(
                HOLDER, "updateUnityCommandLineArguments$Wj6ZEMRS", activity, commandLine);
        Object currentIntent = PairIpBridge.callStatic(HOLDER, "getIntent$PPo9SCWX", activity);
        PairIpBridge.callStatic(HOLDER, "putExtra$PKusY1s2", currentIntent, "unity", commandLine);
        Object player = PairIpBridge.newInstance(
                "com.unity3d.player.UnityPlayer", activity, activity);
        PairIpBridge.setField(activity, "mUnityPlayer", player);
        PairIpBridge.callStatic(HOLDER, "setContentView$Uz50dctS", activity, player);
        Object installedPlayer = PairIpBridge.getField(activity, "mUnityPlayer");
        PairIpBridge.callStatic(HOLDER, "requestFocus$7qSLk9rY", installedPlayer);
    }
}
