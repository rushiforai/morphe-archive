/*
 * Portions based on hxreborn's morphe-patches, GPLv3:
 * https://github.com/hxreborn/morphe-patches
 *
 * Modifications copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.extension.shared;

import android.annotation.TargetApi;
import android.app.Activity;
import android.app.AppComponentFactory;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

/**
 * Opens the patch screens on mount installs. A mount install keeps the stock manifest, so Android does not know the
 * activities the patches add. Their intents then target a stock activity that is not exported, and this factory (the
 * patch makes the app's CoreComponentFactory extend it) creates the patch screen in its place.
 */
@TargetApi(Build.VERSION_CODES.P)
@SuppressWarnings("unused")
public class HostedScreens extends AppComponentFactory {

    /** Theme.Translucent.NoTitleBar, from Google sign-in. */
    private static final String TRANSLUCENT_HOST = "com.google.android.gms.auth.api.signin.internal.SignInHubActivity";

    /** The intent for a patch screen: direct when the app declares it, through its stock host otherwise. */
    public static Intent intent(Context context, Class<? extends Activity> screen) {
        Intent intent = new Intent(context, screen);
        String host = host(screen.getName());
        if (host != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.P
                && context.getPackageManager().resolveActivity(intent, 0) == null) {
            intent.setClassName(context, host).setAction(screen.getName());
        }
        return intent;
    }

    /** The stock activity that stands in for a patch screen. The patch checks that the app still has it. */
    private static String host(String screen) {
        switch (screen) {
            case "app.fakh.extension.linkedin.SettingsActivity":
                return "com.linkedin.android.shaky.FeedbackActivity";
            case "app.fakh.extension.linkedin.PostActionActivity":
                return TRANSLUCENT_HOST;
            case "app.fakh.extension.jira.FakhPatchesActivity":
                return "com.canhub.cropper.CropImageActivity";
            case "app.fakh.extension.confluence.FakhPatchesActivity":
                return "com.facebook.react.devsupport.DevSettingsActivity";
            case "app.fakh.extension.smartlife.FakhPatchesActivity":
                return "com.thingclips.smart.device.restart.TimerOptionActivity";
            case "app.fakh.extension.idn.IdnSettingsActivity":
                return "com.google.android.gms.ads.OutOfContextTestingActivity";
            case "app.fakh.extension.moovit.FakhPatchesActivity":
                return "com.braze.ui.activities.ContentCardsActivity";
            default:
                return null;
        }
    }

    @Override
    public Activity instantiateActivity(ClassLoader loader, String className, Intent intent)
            throws InstantiationException, IllegalAccessException, ClassNotFoundException {
        String screen = intent == null ? null : intent.getAction();
        if (screen != null && className.equals(host(screen))) {
            return (Activity) super.instantiateActivity(loader, screen, intent);
        }
        return super.instantiateActivity(loader, className, intent);
    }
}
