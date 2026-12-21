package androidx.test.core.app;

import android.app.Activity;
import app.morphe.extension.stickwarlegacy.PairIpBridge;

/** Recreated PairIP callback holder for InstrumentationActivityInvoker.BootstrapActivity.onDestroy. */
public abstract class InstrumentationActivityInvoker$BootstrapActivity$c2020060318 extends Activity {
    private static final String HOLDER =
            "androidx.test.core.app.InstrumentationActivityInvoker$BootstrapActivity";

    public static final void onDestroy(InstrumentationActivityInvoker$BootstrapActivity activity) {
        PairIpBridge.callStatic(HOLDER, "onDestroy$mGyb1Sea", activity);
        PairIpBridge.callStatic(
                HOLDER, "unregisterReceiver$iHi2BHGM", activity, PairIpBridge.getField(activity, "a"));
    }
}
