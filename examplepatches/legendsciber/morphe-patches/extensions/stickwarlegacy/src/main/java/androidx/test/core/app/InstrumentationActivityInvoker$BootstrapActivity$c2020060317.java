package androidx.test.core.app;

import android.app.Activity;
import android.content.IntentFilter;
import android.os.Build;
import android.os.Bundle;
import app.morphe.extension.stickwarlegacy.PairIpBridge;

/** Recreated PairIP callback holder for InstrumentationActivityInvoker.BootstrapActivity.onCreate. */
public abstract class InstrumentationActivityInvoker$BootstrapActivity$c2020060317 extends Activity {
    private static final String HOLDER =
            "androidx.test.core.app.InstrumentationActivityInvoker$BootstrapActivity";

    public static final void onCreate(
            InstrumentationActivityInvoker$BootstrapActivity activity,
            Bundle savedInstanceState) {
        PairIpBridge.callStatic(HOLDER, "onCreate$1DdAzaRp", activity, savedInstanceState);
        IntentFilter filter = new IntentFilter(
                "androidx.test.core.app.InstrumentationActivityInvoker.FINISH_BOOTSTRAP_ACTIVITY");
        Object receiver = PairIpBridge.getField(activity, "a");
        if (Build.VERSION.SDK_INT >= 33) {
            PairIpBridge.callStatic("v0", "t", activity, receiver, filter);
        } else {
            PairIpBridge.callStatic(HOLDER, "registerReceiver$qHtK4HAk", activity, receiver, filter);
        }
        boolean started = savedInstanceState != null
                && (Boolean) PairIpBridge.callStatic(
                        HOLDER,
                        "getBoolean$7VA6F4qi",
                        savedInstanceState,
                        "IS_TARGET_ACTIVITY_STARTED_KEY",
                        false);
        PairIpBridge.setField(activity, "b", started);
        PairIpBridge.callStatic(HOLDER, "overridePendingTransition$ugDMJKhj", activity, 0, 0);
    }
}
