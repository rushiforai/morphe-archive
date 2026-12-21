package androidx.test.core.app;

import android.app.Activity;
import app.morphe.extension.stickwarlegacy.PairIpBridge;

/** Recreated PairIP callback holder for InstrumentationActivityInvoker.EmptyFloatingActivity.onDestroy. */
public abstract class InstrumentationActivityInvoker$EmptyFloatingActivity$c2020060318 extends Activity {
    private static final String HOLDER =
            "androidx.test.core.app.InstrumentationActivityInvoker$EmptyFloatingActivity";

    public static final void onDestroy(InstrumentationActivityInvoker$EmptyFloatingActivity activity) {
        PairIpBridge.callStatic(HOLDER, "onDestroy$5YpqwWde", activity);
        PairIpBridge.callStatic(
                HOLDER, "unregisterReceiver$yhIn52Pp", activity, PairIpBridge.getField(activity, "a"));
    }
}
