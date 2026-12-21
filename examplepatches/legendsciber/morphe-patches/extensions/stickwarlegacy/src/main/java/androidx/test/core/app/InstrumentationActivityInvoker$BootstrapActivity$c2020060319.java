package androidx.test.core.app;

import android.app.Activity;
import android.app.PendingIntent;
import android.content.Intent;
import android.content.IntentSender;
import android.os.Bundle;
import android.util.Log;
import app.morphe.extension.stickwarlegacy.PairIpBridge;

/** Recreated PairIP callback holder for InstrumentationActivityInvoker.BootstrapActivity.onResume. */
public abstract class InstrumentationActivityInvoker$BootstrapActivity$c2020060319 extends Activity {
    private static final String HOLDER =
            "androidx.test.core.app.InstrumentationActivityInvoker$BootstrapActivity";

    public static final void onResume(InstrumentationActivityInvoker$BootstrapActivity activity)
            throws Exception {
        PairIpBridge.callStatic(HOLDER, "onResume$rb9viWPz", activity);
        if ((Boolean) PairIpBridge.getField(activity, "b")) {
            return;
        }
        PairIpBridge.setField(activity, "b", true);
        Intent intent = (Intent) PairIpBridge.callStatic(HOLDER, "getIntent$4fAlt98K", activity);
        PendingIntent pendingIntent = (PendingIntent) PairIpBridge.callStatic(
                HOLDER, "getParcelableExtra$BmILUCJU", intent,
                "androidx.test.core.app.InstrumentationActivityInvoker.START_TARGET_ACTIVITY_INTENT_KEY");
        Intent activityIntent = (Intent) PairIpBridge.callStatic(HOLDER, "getIntent$F70418Qm", activity);
        Bundle options = (Bundle) PairIpBridge.callStatic(
                HOLDER, "getBundleExtra$UeRErunO", activityIntent,
                "androidx.test.core.app.InstrumentationActivityInvoker.TARGET_ACTIVITY_OPTIONS_BUNDLE_KEY");
        try {
            if (options != null) {
                IntentSender sender = (IntentSender) PairIpBridge.callStaticThrowing(
                        HOLDER, "getIntentSender$Ut9euMrw", pendingIntent);
                PairIpBridge.callStaticThrowing(
                        HOLDER,
                        "startIntentSenderForResult$bbuqae6t",
                        activity,
                        sender,
                        0,
                        null,
                        0,
                        0,
                        0x10000000,
                        options);
            } else {
                IntentSender sender = (IntentSender) PairIpBridge.callStaticThrowing(
                        HOLDER, "getIntentSender$jMhtPQqk", pendingIntent);
                PairIpBridge.callStaticThrowing(
                        HOLDER,
                        "startIntentSenderForResult$ca397nUr",
                        activity,
                        sender,
                        0,
                        null,
                        0,
                        0,
                        0x10000000);
            }
        } catch (IntentSender.SendIntentException e) {
            Log.e(HOLDER, "Failed to start target activity.", e);
            PairIpBridge.callStatic("t30", "p", e);
        }
    }
}
