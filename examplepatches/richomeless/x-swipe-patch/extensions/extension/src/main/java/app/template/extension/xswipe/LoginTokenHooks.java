package app.template.extension.xswipe;

import android.app.Activity;
import android.app.Application;
import android.content.Intent;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.widget.FrameLayout;
import android.widget.TextView;

/**
 * Entry points for the login token screen without a launcher icon:
 * an "Import login token" link docked under the sign-in screen. Export lives
 * in Piko's settings.
 */
public final class LoginTokenHooks {
    private LoginTokenHooks() { }

    private static final String TAG = "xswipe-login-token-button";

    public static void install(Application app) {
        app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override public void onActivityCreated(Activity a, Bundle b) { }
            @Override public void onActivityStarted(Activity a) { }
            @Override public void onActivityPaused(Activity a) { }
            @Override public void onActivityStopped(Activity a) { }
            @Override public void onActivitySaveInstanceState(Activity a, Bundle b) { }
            @Override public void onActivityDestroyed(Activity a) { }

            @Override
            public void onActivityResumed(Activity activity) {
                try {
                    if (activity instanceof LoginTokenActivity) return;
                    String name = activity.getClass().getName();
                    if (name.endsWith("SettingsActivity")) return;
                    View decor = activity.getWindow().getDecorView();
                    for (int delay = 400; delay <= 60000; delay += 800) {
                        decor.postDelayed(() -> scanForLogin(activity), delay);
                    }
                } catch (Throwable ignored) { }
            }
        });
    }

    @android.annotation.SuppressLint("MissingPermission")
    private static void scanForLogin(Activity activity) {
        try {
            if (activity.isFinishing() || activity.isDestroyed()) return;
            View decor = activity.getWindow().getDecorView();
            android.accounts.AccountManager am = android.accounts.AccountManager.get(activity);
            boolean signedIn = am.getAccountsByType(activity.getPackageName() + ".auth.login").length > 0;
            // Compose text is not in the view tree, but it is in the accessibility tree.
            // Only the sign-in landing screen ("Continue with Phone") gets the pill;
            // entering the normal username flow removes it.
            // Entering the normal username flow opens the keyboard; the landing
            // screen has none. Fixed pill on the landing, gone with the keyboard.
            android.graphics.Rect frame = new android.graphics.Rect();
            decor.getWindowVisibleDisplayFrame(frame);
            boolean keyboardOpen = frame.height() < decor.getHeight() * 0.75;
            boolean landing = !signedIn && !keyboardOpen;
            ViewGroup content = activity.findViewById(android.R.id.content);
            if (content == null) return;
            if (landing) {
                dock(activity, content);
            } else {
                undock(content);
            }
        } catch (Throwable ignored) { }
    }

    /**
     * Puts the import link in its own strip under the sign-in page. The page is
     * shrunk by the strip's height, so nothing floats over it or gets covered.
     * The page itself is server-driven, so this works on the view level.
     */
    private static void dock(Activity activity, ViewGroup content) {
        View bar = content.findViewWithTag(TAG);
        View page = null;
        for (int i = 0; i < content.getChildCount(); i++) {
            if (content.getChildAt(i) != bar) {
                page = content.getChildAt(i);
                break;
            }
        }
        if (page == null) return;

        float density = activity.getResources().getDisplayMetrics().density;
        int height = (int) (48 * density);
        boolean dark = (activity.getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;

        // Edge-to-edge: the content reaches under the navigation bar, so lift the strip above it.
        View decor = activity.getWindow().getDecorView();
        WindowInsets insets = decor.getRootWindowInsets();
        int[] location = new int[2];
        content.getLocationInWindow(location);
        int underNav = insets == null ? 0 : Math.max(0, location[1] + content.getHeight()
                - (decor.getHeight() - insets.getStableInsetBottom()));

        if (bar == null) {
            TextView link = new TextView(activity);
            link.setTag(TAG);
            link.setText("Import login token");
            link.setTextSize(15);
            link.setTypeface(Typeface.DEFAULT_BOLD);
            link.setGravity(Gravity.CENTER);
            link.setTextColor(Color.rgb(29, 155, 240));
            link.setOnClickListener(v -> {
                Intent intent = new Intent(activity, LoginTokenActivity.class);
                intent.putExtra("mode", "import");
                activity.startActivity(intent);
            });
            content.setBackgroundColor(dark ? Color.BLACK : Color.WHITE);
            content.addView(link, new FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT, height, Gravity.BOTTOM));
            bar = link;
        }
        setBottomMargin(bar, underNav);
        setBottomMargin(page, height);
    }

    private static void undock(ViewGroup content) {
        View bar = content.findViewWithTag(TAG);
        if (bar == null) return;
        content.removeView(bar);
        for (int i = 0; i < content.getChildCount(); i++) {
            setBottomMargin(content.getChildAt(i), 0);
        }
    }

    private static void setBottomMargin(View view, int margin) {
        ViewGroup.LayoutParams params = view.getLayoutParams();
        if (!(params instanceof ViewGroup.MarginLayoutParams)) return;
        ViewGroup.MarginLayoutParams margins = (ViewGroup.MarginLayoutParams) params;
        if (margins.bottomMargin == margin) return;
        margins.bottomMargin = margin;
        view.setLayoutParams(margins);
    }
}
