package androidx.test.core.app;

import android.app.Activity;
import android.content.Intent;
import app.morphe.extension.stickwarlegacy.PairIpBridge;

/** Recreated PairIP callback holder for InstrumentationActivityInvoker.EmptyActivity.onResume. */
public abstract class InstrumentationActivityInvoker$EmptyActivity$c2020060319 extends Activity {
    private static final String HOLDER =
            "androidx.test.core.app.InstrumentationActivityInvoker$EmptyActivity";

    public static final void onResume(InstrumentationActivityInvoker$EmptyActivity activity) {
        PairIpBridge.callStatic(HOLDER, "onResume$dPI9BiAo", activity);
        PairIpBridge.callStatic(
                HOLDER,
                "sendBroadcast$Ib2FZ16j",
                activity,
                new Intent("androidx.test.core.app.InstrumentationActivityInvoker.EMPTY_ACTIVITY_RESUMED"));
    }
}
