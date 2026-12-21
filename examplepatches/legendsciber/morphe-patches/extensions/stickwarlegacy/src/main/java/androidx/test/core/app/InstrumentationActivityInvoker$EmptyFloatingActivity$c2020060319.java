package androidx.test.core.app;

import android.app.Activity;
import android.content.Intent;
import app.morphe.extension.stickwarlegacy.PairIpBridge;

/** Recreated PairIP callback holder for InstrumentationActivityInvoker.EmptyFloatingActivity.onResume. */
public abstract class InstrumentationActivityInvoker$EmptyFloatingActivity$c2020060319 extends Activity {
    private static final String HOLDER =
            "androidx.test.core.app.InstrumentationActivityInvoker$EmptyFloatingActivity";

    public static final void onResume(InstrumentationActivityInvoker$EmptyFloatingActivity activity) {
        PairIpBridge.callStatic(HOLDER, "onResume$XS5jiwSR", activity);
        PairIpBridge.callStatic(
                HOLDER,
                "sendBroadcast$SasOSO1d",
                activity,
                new Intent("androidx.test.core.app.InstrumentationActivityInvoker.EMPTY_FLOATING_ACTIVITY_RESUMED"));
    }
}
