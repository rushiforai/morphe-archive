package com.discord.socialsdk;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import app.morphe.extension.stickwarlegacy.PairIpBridge;

/** Recreated PairIP callback holder for Discord AuthenticationActivity.onCreate. */
public abstract class AuthenticationActivity$c2020060317 extends Activity {
    private static final String HOLDER = "com.discord.socialsdk.AuthenticationActivity";

    public static void onCreate(AuthenticationActivity activity, Bundle savedInstanceState)
            throws Exception {
        Window window = (Window) PairIpBridge.callStatic(HOLDER, "getWindow$hEExAThe", activity);
        View decorView = (View) PairIpBridge.callStatic(HOLDER, "getDecorView$OkCLO1pc", window);
        PairIpBridge.callStatic("lh2", "j", window);
        Object callback = PairIpBridge.newInstance("qs2", decorView);
        // The APK's minSdk is 32, so WindowInsetsCompat always uses its API 30+ controller.
        Object insetsController = PairIpBridge.newInstance("androidx.core.view.d", window, callback);
        int systemBars = (Integer) PairIpBridge.callStatic(
                "androidx.core.view.WindowInsetsCompat$Type", "systemBars");
        PairIpBridge.callStatic(HOLDER, "g$c0ugzlh0", insetsController, systemBars);
        PairIpBridge.callStatic(HOLDER, "j$fh8wEaxy", insetsController);
        // The APK's minSdk is 32, so the API 28+ layout-params path is always taken.
        WindowManager.LayoutParams attributes = (WindowManager.LayoutParams) PairIpBridge.callStatic(
                HOLDER, "getAttributes$mPP4frHY", window);
        PairIpBridge.callStatic("q0", "p", attributes);
        PairIpBridge.callStatic(HOLDER, "onCreate$FIM7iv1A", activity, savedInstanceState);

        boolean restoredState = false;
        if (savedInstanceState != null) {
            boolean hasResumedBefore = (Boolean) PairIpBridge.callStatic(
                    HOLDER, "getBoolean$taK2HYhh", savedInstanceState, "has-resumed-before", false);
            PairIpBridge.setField(activity, "hasResumedBefore", hasResumedBefore);
            boolean completed = (Boolean) PairIpBridge.callStatic(
                    HOLDER, "getBoolean$meOsfCJo", savedInstanceState, "completed", false);
            PairIpBridge.setField(activity, "completed", completed);
            restoredState = true;
        }
        PairIpBridge.setField(
                activity, "nativeCallback", PairIpBridge.getStaticField(HOLDER, "currentCallback"));
        if ((Boolean) PairIpBridge.getField(activity, "completed")) {
            PairIpBridge.callStatic(HOLDER, "finish$kPOUvZiP", activity);
            return;
        }
        if (restoredState) {
            return;
        }

        Uri data = (Uri) PairIpBridge.callStatic(
                HOLDER,
                "getData$Hk9U2R5V",
                PairIpBridge.callStatic(HOLDER, "getIntent$f4Do6PDr", activity));
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, data);
            String dataString = (String) PairIpBridge.callStaticThrowing(
                    HOLDER, "toString$vUnskhbs", data);
            if ((Boolean) PairIpBridge.callStaticThrowing(
                    HOLDER,
                    "startsWith$F7c8nWOn",
                    dataString,
                    "https://discord.com/oauth2/authorize")) {
                String replaced = (String) PairIpBridge.callStaticThrowing(
                        HOLDER,
                        "replace$MeWilvJC",
                        PairIpBridge.callStaticThrowing(HOLDER, "toString$cSXoyQrr", data),
                        "https://discord.com",
                        "discord://action");
                PairIpBridge.callStaticThrowing(
                        HOLDER, "setData$sZlQknrE", intent, Uri.parse(replaced));
            }
            PairIpBridge.callStaticThrowing(HOLDER, "startActivity$pqSzdela", activity, intent);
            return;
        } catch (ActivityNotFoundException e) {
            boolean customLaunchSucceeded = (Boolean) PairIpBridge.callStaticThrowing(
                    HOLDER, "launch$of5y4538", activity, data);
            if (customLaunchSucceeded) {
                return;
            }
            try {
                PairIpBridge.callStaticThrowing(
                        HOLDER,
                        "startActivity$yvpKmNDn",
                        activity,
                        new Intent(Intent.ACTION_VIEW, data));
                return;
            } catch (ActivityNotFoundException fallbackError) {
                Log.e(
                        "AuthenticationActivity",
                        "No activity found to handle the authorization intent",
                        fallbackError);
                PairIpBridge.callStaticThrowing(
                        HOLDER,
                        "onAuthorizationComplete$L41XKDAA",
                        activity,
                        "no_browser_available",
                        "",
                        "");
                PairIpBridge.setField(activity, "completed", true);
                PairIpBridge.callStaticThrowing(HOLDER, "finish$lI7ka4Jc", activity);
            }
        }
    }
}
