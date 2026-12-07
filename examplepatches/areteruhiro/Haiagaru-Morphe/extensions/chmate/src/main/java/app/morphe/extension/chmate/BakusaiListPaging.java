package app.morphe.extension.chmate;

import android.app.Activity;
import android.graphics.Rect;
import android.net.Uri;
import android.os.Bundle;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewTreeObserver;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.WeakHashMap;

/** Loads one additional Bakusai catalogue page after reaching the end of the board. */
public final class BakusaiListPaging {
    private static final WeakHashMap<Activity, ArrayList<Binding>> BOARDS = new WeakHashMap<>();

    private BakusaiListPaging() {}

    public static void bind(Object fragment, View root) {
        if (SiteBoardGateway.running() != null) root.post(() -> attach(fragment, root));
    }

    private static void attach(Object fragment, View root) {
        if (!root.isAttachedToWindow()) return;
        try {
            Activity activity = (Activity) fragment.getClass().getMethod("getActivity").invoke(fragment);
            Bundle args = (Bundle) fragment.getClass().getMethod("getArguments").invoke(fragment);
            SiteBoardGateway gateway = SiteBoardGateway.running();
            if (activity == null || gateway == null) return;
            String key = gateway.bakusaiBoardKey(args == null ? null : args.getString("_data"));
            Object bid = args == null ? null : args.get("bid");
            if (key == null && bid != null) {
                String address = Uri.decode(bid.toString());
                key = gateway.bakusaiBoardKey(address.contains("://") ? address : "http://" + address);
            }
            if (key == null && activity.getClass().getName().equals("jp.syoboi.a2chMate.activity.ThreadListActivity")
                    && activity.getIntent() != null)
                key = gateway.bakusaiBoardKey(activity.getIntent().getDataString());
            if (key == null) return;
            View list = FilterPosition.findListForBinding(root);
            if (list == null) return;
            ArrayList<Binding> bindings = BOARDS.computeIfAbsent(activity, unused -> new ArrayList<>());
            for (Binding binding : bindings) if (binding.list.get() == list) return;
            bindings.add(new Binding(fragment, activity, list, gateway, key));
        } catch (ReflectiveOperationException | RuntimeException unavailable) {
            // Native board navigation is still available if its layout cannot be bound.
        }
    }

    public static void touch(Activity activity, MotionEvent event) {
        ArrayList<Binding> bindings = BOARDS.get(activity);
        if (bindings != null) for (Binding binding : bindings) binding.touch(event);
    }

    private static final class Binding implements ViewTreeObserver.OnScrollChangedListener,
            View.OnAttachStateChangeListener {
        private final WeakReference<Object> fragment;
        private final WeakReference<Activity> activity;
        private final WeakReference<View> list;
        private final BakusaiBoardPages pages;
        private final String key;
        private final float dragThreshold;
        private final Rect hit = new Rect();
        private float downY;
        private boolean tracking;
        private boolean sent;
        private long armedUntil;

        Binding(Object fragment, Activity activity, View list, SiteBoardGateway gateway, String key) {
            this.fragment = new WeakReference<>(fragment);
            this.activity = new WeakReference<>(activity);
            this.list = new WeakReference<>(list);
            this.pages = gateway.bakusaiBoardPages;
            this.key = key;
            dragThreshold = 24 * list.getResources().getDisplayMetrics().density;
            list.addOnAttachStateChangeListener(this);
            list.getViewTreeObserver().addOnScrollChangedListener(this);
        }

        void touch(MotionEvent event) {
            View view = list.get();
            if (view == null || !view.isShown()) return;
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    armedUntil = 0;
                    sent = false;
                    downY = event.getRawY();
                    tracking = view.getGlobalVisibleRect(hit)
                            && hit.contains((int) event.getRawX(), (int) downY);
                    break;
                case MotionEvent.ACTION_MOVE:
                case MotionEvent.ACTION_UP:
                    if (tracking && !sent && downY - event.getRawY() >= dragThreshold) {
                        armedUntil = SystemClock.elapsedRealtime() + 1500;
                        if (event.getActionMasked() == MotionEvent.ACTION_UP) view.post(this::checkEnd);
                    }
                    if (event.getActionMasked() == MotionEvent.ACTION_UP) tracking = false;
                    break;
                case MotionEvent.ACTION_CANCEL:
                    tracking = false;
                    armedUntil = 0;
                    break;
                default:
                    break;
            }
        }

        @Override public void onScrollChanged() {
            checkEnd();
        }

        private void checkEnd() {
            if (sent || armedUntil <= SystemClock.elapsedRealtime()) return;
            View view = list.get();
            if (view == null || !view.isShown() || !view.hasWindowFocus()
                    || view.getHeight() <= 0 || view.canScrollVertically(1)) return;
            Object owner = fragment.get();
            if (owner == null || !pages.queueNext(key)) return;
            sent = true;
            if (!OpenTabsRefresh.refreshWatchedFragment(owner)) pages.cancelNext(key);
        }

        @Override public void onViewAttachedToWindow(View view) {}

        @Override public void onViewDetachedFromWindow(View view) {
            Activity owner = activity.get();
            ArrayList<Binding> bindings = BOARDS.get(owner);
            if (bindings != null) {
                bindings.remove(this);
                if (bindings.isEmpty()) BOARDS.remove(owner);
            }
            detach();
        }

        void detach() {
            armedUntil = 0;
            View view = list.get();
            if (view == null) return;
            view.removeOnAttachStateChangeListener(this);
            view.getViewTreeObserver().removeOnScrollChangedListener(this);
        }
    }
}
