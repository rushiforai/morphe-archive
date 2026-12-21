package androidx.test.core.app;

import android.app.Activity;
import android.content.IntentFilter;
import android.os.Build;
import android.os.Bundle;
import app.morphe.extension.stickwarlegacy.PairIpBridge;

/** Recreated PairIP callback holder for InstrumentationActivityInvoker.EmptyFloatingActivity.onCreate. */
public abstract class InstrumentationActivityInvoker$EmptyFloatingActivity$c2020060317 extends Activity {
    private static final String HOLDER =
            "androidx.test.core.app.InstrumentationActivityInvoker$EmptyFloatingActivity";

    public static final void onCreate(
            InstrumentationActivityInvoker$EmptyFloatingActivity activity,
            Bundle savedInstanceState) {
        PairIpBridge.callStatic(HOLDER, "onCreate$7oFyoXyU", activity, savedInstanceState);
        IntentFilter filter = new IntentFilter(
                "androidx.test.core.app.InstrumentationActivityInvoker.FINISH_EMPTY_ACTIVITIES");
        Object receiver = PairIpBridge.getField(activity, "a");
        if (Build.VERSION.SDK_INT >= 33) {
            PairIpBridge.callStatic("v0", "t", activity, receiver, filter);
        } else {
            PairIpBridge.callStatic(HOLDER, "registerReceiver$53nd6Iio", activity, receiver, filter);
        }
        PairIpBridge.callStatic(HOLDER, "overridePendingTransition$q4Oxebud", activity, 0, 0);
    }
}
