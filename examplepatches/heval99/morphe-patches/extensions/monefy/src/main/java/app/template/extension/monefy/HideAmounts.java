package app.template.extension.monefy;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * "Hide amounts until tapped": every amount the app shows starts as dots; a tap in the empty centre of the chart
 * shows or hides them all, and they are hidden again when the app is left. The views hold only the dots while hidden, so
 * a screen reader cannot read an amount out either. Main thread only.
 */
@SuppressWarnings("unused")
public final class HideAmounts {
    private static final Map<TextView, AmountText> AMOUNTS = new WeakHashMap<>();
    private static final CentreTap TAP = new CentreTap();

    private static boolean hidden = true;
    private static boolean watching;

    private HideAmounts() {
    }

    /** The text for an amount view, called right before the app sets it. {@code parts}: title, separator, amount. */
    public static CharSequence text(TextView view, CharSequence[] parts, CharSequence joined) {
        AmountText amount = AmountText.of(parts, joined);
        if (amount == null) {
            AMOUNTS.remove(view);
            return joined;
        }
        AMOUNTS.put(view, amount);
        watch(view.getContext().getApplicationContext());
        return amount.text(hidden);
    }

    /** Every touch on the chart, before the app handles it. {@code onSlice}: it hits a slice of the ring. */
    public static void touch(ViewGroup chart, MotionEvent event, boolean onSlice) {
        if (TAP.touch(event.getAction(), !onSlice && inCentre(chart, event.getX(), event.getY()))) set(!hidden);
    }

    /** Hides the amounts again when the app is left; going to another of its screens keeps them shown. */
    private static void watch(Context application) {
        if (watching || !(application instanceof Application)) return;
        watching = true;
        Foreground foreground = new Foreground();
        ((Application) application).registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override
            public void onActivityResumed(Activity activity) {
                foreground.resumed(activity);
            }

            @Override
            public void onActivityPaused(Activity activity) {
                foreground.paused(activity);
            }

            @Override
            public void onActivityStopped(Activity activity) {
                if (foreground.leftOnStop(activity.isChangingConfigurations())) set(true);
            }

            @Override
            public void onActivityCreated(Activity activity, Bundle state) {
            }

            @Override
            public void onActivityStarted(Activity activity) {
            }

            @Override
            public void onActivitySaveInstanceState(Activity activity, Bundle state) {
            }

            @Override
            public void onActivityDestroyed(Activity activity) {
            }
        });
    }

    private static void set(boolean hide) {
        if (hidden == hide) return;
        hidden = hide;
        for (Map.Entry<TextView, AmountText> entry : AMOUNTS.entrySet()) {
            TextView view = entry.getKey();
            if (view != null) view.setText(entry.getValue().text(hide));
        }
    }

    /** The totals in the centre are the chart's only child layouts, both as large as the hole of the ring. */
    private static boolean inCentre(ViewGroup chart, float x, float y) {
        for (int i = 0; i < chart.getChildCount(); i++) {
            View child = chart.getChildAt(i);
            if (child instanceof ViewGroup && x >= child.getLeft() && x < child.getRight()
                    && y >= child.getTop() && y < child.getBottom()) return true;
        }
        return false;
    }
}
