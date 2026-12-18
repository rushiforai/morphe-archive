package app.template.extension.xswipe;

import android.app.Activity;
import android.app.Application;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.TextView;

/**
 * Entry points for the login token screen without a launcher icon:
 * an "Import login token" button overlaid on the sign-in screen, and an
 * "Export login token" button overlaid on Piko's settings screen.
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
            View existing = decor.findViewWithTag(TAG);
            if (landing && existing == null) {
                addButton(activity, "Import login token", "import");
            } else if (!landing && existing != null) {
                ((ViewGroup) decor).removeView(existing);
            }
        } catch (Throwable ignored) { }
    }

    private static boolean accessibilityContains(View decor, String needle) {
        try {
            android.view.accessibility.AccessibilityNodeInfo root = decor.createAccessibilityNodeInfo();
            return nodeContains(root, needle);
        } catch (Throwable t) {
            return false;
        }
    }

    private static boolean nodeContains(android.view.accessibility.AccessibilityNodeInfo node, String needle) {
        if (node == null) return false;
        CharSequence text = node.getText();
        if (text != null && text.toString().contains(needle)) return true;
        CharSequence desc = node.getContentDescription();
        if (desc != null && desc.toString().contains(needle)) return true;
        for (int i = 0; i < node.getChildCount(); i++) {
            if (nodeContains(node.getChild(i), needle)) return true;
        }
        return false;
    }

    private static boolean containsText(View view, String needle) {
        if (view instanceof TextView) {
            CharSequence text = ((TextView) view).getText();
            if (text != null && text.toString().contains(needle)) return true;
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                if (containsText(group.getChildAt(i), needle)) return true;
            }
        }
        return false;
    }

    private static void addButton(Activity activity, String label, String mode) {
        try {
            ViewGroup decor = (ViewGroup) activity.getWindow().getDecorView();
            if (decor.findViewWithTag(TAG) != null) return;
            Button button = new Button(activity);
            button.setTag(TAG);
            button.setText(label);
            button.setAllCaps(false);
            button.setTextColor(Color.BLACK);
            button.setTextSize(16);
            android.graphics.drawable.GradientDrawable pill =
                    new android.graphics.drawable.GradientDrawable();
            pill.setColor(Color.WHITE);
            pill.setCornerRadius(100 * activity.getResources().getDisplayMetrics().density);
            button.setBackground(pill);
            float density = activity.getResources().getDisplayMetrics().density;
            FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT);
            params.gravity = Gravity.CENTER;
            params.topMargin = (int) (72 * density);
            button.setPadding((int) (28 * density), (int) (10 * density),
                    (int) (28 * density), (int) (10 * density));
            button.setOnClickListener(v -> {
                Intent intent = new Intent(activity, LoginTokenActivity.class);
                intent.putExtra("mode", mode);
                activity.startActivity(intent);
            });
            decor.addView(button, params);
        } catch (Throwable ignored) { }
    }
}
