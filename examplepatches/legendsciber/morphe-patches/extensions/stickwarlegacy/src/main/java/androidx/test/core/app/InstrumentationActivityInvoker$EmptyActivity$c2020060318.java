package androidx.test.core.app;

import android.app.Activity;
import app.morphe.extension.stickwarlegacy.PairIpBridge;

/** Recreated PairIP callback holder for InstrumentationActivityInvoker.EmptyActivity.onDestroy. */
public abstract class InstrumentationActivityInvoker$EmptyActivity$c2020060318 extends Activity {
    private static final String HOLDER =
            "androidx.test.core.app.InstrumentationActivityInvoker$EmptyActivity";

    public static final void onDestroy(InstrumentationActivityInvoker$EmptyActivity activity) {
        PairIpBridge.callStatic(HOLDER, "onDestroy$czFYs4Ln", activity);
        PairIpBridge.callStatic(
                HOLDER, "unregisterReceiver$Y40gzVrb", activity, PairIpBridge.getField(activity, "a"));
    }
}
