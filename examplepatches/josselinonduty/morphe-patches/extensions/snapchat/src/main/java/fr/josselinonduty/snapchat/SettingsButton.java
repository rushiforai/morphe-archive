package fr.josselinonduty.snapchat;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.os.SystemClock;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.FrameLayout;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;
import java.util.WeakHashMap;

/**
 * Puts a "Patch settings" button at the top of Snapchat's Settings, above "My Account".
 *
 * <p>That screen is drawn by Valdi from a compiled script, so there is no layout to patch. The
 * rows are moved down to make room, and the button is laid over that room from outside the Valdi
 * tree, which handles touches its own way.
 */
final class SettingsButton
        implements Application.ActivityLifecycleCallbacks, ViewTreeObserver.OnPreDrawListener {
    private static final String TAG = "PatchSettings";
    private static final String META_ENABLED = "fr.josselinonduty.snapchat.settings";
    private static final String SCREEN = "com.snap.modules.settings.RootSettingsComponent";
    private static final long SCAN_INTERVAL_MS = 300;

    private final WeakHashMap<Activity, View> watched = new WeakHashMap<>();
    private final List<View> moved = new ArrayList<>();
    private final int[] location = new int[2];
    private View root;
    private View screen;
    private FrameLayout overlay;
    private TextView button;
    private long lastScan;
    private boolean scanScheduled;
    private boolean failed;

    static void register(Application app) {
        app.registerActivityLifecycleCallbacks(new SettingsButton());
    }

    @Override
    public void onActivityResumed(Activity activity) {
        if (failed || !enabled(activity)) return;
        View decor = activity.getWindow().getDecorView();
        root = decor;
        if (watched.put(activity, decor) == null) {
            decor.getViewTreeObserver().addOnPreDrawListener(this);
        }
    }

    @Override
    public void onActivityDestroyed(Activity activity) {
        View decor = watched.remove(activity);
        if (decor == null) return;
        decor.getViewTreeObserver().removeOnPreDrawListener(this);
        if (decor == root) {
            detach();
            screen = null;
            root = null;
        }
    }

    @Override
    public boolean onPreDraw() {
        try {
            update();
        } catch (RuntimeException error) {
            Log.e(TAG, "button disabled", error);
            failed = true;
        }
        return true;
    }

    private void update() {
        if (failed || root == null) return;
        if (screen != null && !screen.isAttachedToWindow()) {
            detach();
            screen = null;
        }
        if (screen == null) {
            long now = SystemClock.uptimeMillis();
            if (now - lastScan < SCAN_INTERVAL_MS) {
                scanLater();
                return;
            }
            lastScan = now;
            screen = find(root, SCREEN);
        }
        if (screen != null) place();
    }

    /** The screen may appear in the last frame drawn for a while, so ask for one more. */
    private void scanLater() {
        if (scanScheduled) return;
        scanScheduled = true;
        View decor = root;
        decor.postDelayed(() -> {
            scanScheduled = false;
            decor.invalidate();
        }, SCAN_INTERVAL_MS);
    }

    private void place() {
        View scroll = find(screen, "com.snap.valdi.views.ValdiScrollView");
        if (!(scroll instanceof ViewGroup) || ((ViewGroup) scroll).getChildCount() == 0
                || !(((ViewGroup) scroll).getChildAt(0) instanceof ViewGroup)
                || !(screen.getParent() instanceof FrameLayout)) {
            return;
        }
        ViewGroup content = (ViewGroup) ((ViewGroup) scroll).getChildAt(0);
        FrameLayout host = (FrameLayout) screen.getParent();
        Context context = host.getContext();

        int margin = Style.dp(context, 16);
        int height = Style.dp(context, 56);
        int gap = Style.dp(context, 12);

        if (overlay != null && overlay.getParent() != host) detach();
        if (overlay == null) {
            overlay = new FrameLayout(context);
            button = create(context);
            FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, height);
            params.leftMargin = margin;
            params.rightMargin = margin;
            overlay.addView(button, params);
            host.addView(overlay, new FrameLayout.LayoutParams(0, 0));
            Log.i(TAG, "button added");
        }

        // Keep the overlay exactly over the list, so the button is clipped where the rows are.
        scroll.getLocationInWindow(location);
        int scrollX = location[0];
        int scrollY = location[1];
        host.getLocationInWindow(location);
        FrameLayout.LayoutParams params = (FrameLayout.LayoutParams) overlay.getLayoutParams();
        int left = scrollX - location[0];
        int top = scrollY - location[1];
        if (params.leftMargin != left || params.topMargin != top
                || params.width != scroll.getWidth() || params.height != scroll.getHeight()) {
            params.leftMargin = left;
            params.topMargin = top;
            params.width = scroll.getWidth();
            params.height = scroll.getHeight();
            overlay.setLayoutParams(params);
        }

        content.getLocationInWindow(location);
        float offset = location[1] - scrollY + gap;
        if (button.getTranslationY() != offset) button.setTranslationY(offset);
        overlay.setVisibility(scroll.isShown() ? View.VISIBLE : View.GONE);

        float shift = height + gap;
        for (int i = 0; i < content.getChildCount(); i++) {
            View child = content.getChildAt(i);
            if (child.getTranslationY() != shift) child.setTranslationY(shift);
            if (!moved.contains(child)) moved.add(child);
        }
    }

    private void detach() {
        for (View view : moved) view.setTranslationY(0);
        moved.clear();
        if (overlay != null && overlay.getParent() instanceof ViewGroup) {
            ((ViewGroup) overlay.getParent()).removeView(overlay);
        }
        overlay = null;
        button = null;
    }

    private static TextView create(Context context) {
        TextView view = new TextView(context);
        view.setText("Patch settings");
        view.setTextColor(0xFF000000);
        view.setTextSize(18);
        view.setGravity(Gravity.CENTER);
        view.setIncludeFontPadding(false);
        Style.font(view, Style.BOLD);
        view.setBackground(Style.pill(Style.YELLOW, Style.dp(context, 28)));
        view.setOnClickListener(v -> v.getContext()
                .startActivity(new Intent(v.getContext(), SettingsActivity.class)));
        return view;
    }

    private static View find(View view, String className) {
        if (view.getVisibility() != View.VISIBLE) return null;
        if (view.getClass().getName().equals(className)) return view;
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                View found = find(group.getChildAt(i), className);
                if (found != null) return found;
            }
        }
        return null;
    }

    private static boolean enabled(Activity activity) {
        try {
            ApplicationInfo info = activity.getPackageManager()
                    .getApplicationInfo(activity.getPackageName(), PackageManager.GET_META_DATA);
            return info.metaData != null && info.metaData.getBoolean(META_ENABLED, false);
        } catch (PackageManager.NameNotFoundException impossible) {
            return false;
        }
    }

    @Override public void onActivityCreated(Activity activity, Bundle state) {}
    @Override public void onActivityStarted(Activity activity) {}
    @Override public void onActivityPaused(Activity activity) {}
    @Override public void onActivityStopped(Activity activity) {}
    @Override public void onActivitySaveInstanceState(Activity activity, Bundle state) {}
}
