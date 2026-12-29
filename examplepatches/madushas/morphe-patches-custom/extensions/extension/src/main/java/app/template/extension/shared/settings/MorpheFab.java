package app.template.extension.shared.settings;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.widget.FrameLayout;
import android.widget.TextView;

/**
 * The non-movable Morphe "M" floating action button shown bottom-right on a host
 * app's settings screen. It uses the host app's own accent colour so it reads as
 * part of that app, carries no visible label (accessibility description only), and
 * opens the Morphe settings surface.
 */
public final class MorpheFab {

    public static final String TAG = "morphe_fab";
    public static final String CONTENT_DESCRIPTION = "Morphe settings";
    public static final int SIZE_DP = 56;
    public static final int MARGIN_DP = 16;
    /** Spacious gap above the navigation bar so the FAB does not hug the screen edge. */
    public static final int BOTTOM_MARGIN_DP = 48;

    private MorpheFab() {
    }

    /** Build a circular FAB anchored to the host activity's target settings class. */
    public static FrameLayout create(final Activity activity, int accentColor,
                                     final String targetActivityClassName) {
        FrameLayout fab = new FrameLayout(activity);
        fab.setTag(TAG);
        GradientDrawable background = new GradientDrawable();
        background.setShape(GradientDrawable.OVAL);
        background.setColor(accentColor);
        fab.setBackground(background);
        fab.setElevation(dp(activity, 6));
        fab.setClickable(true);
        fab.setFocusable(true);
        fab.setContentDescription(CONTENT_DESCRIPTION);

        TextView mark = new TextView(activity);
        mark.setText("M");
        mark.setTextColor(MorpheTheme.onAccentColor(accentColor));
        mark.setTextSize(22);
        mark.setTypeface(Typeface.DEFAULT_BOLD);
        mark.setGravity(Gravity.CENTER);
        mark.setIncludeFontPadding(false);
        fab.addView(mark, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT,
                Gravity.CENTER));

        fab.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                open(activity, targetActivityClassName);
            }
        });
        return fab;
    }

    /**
     * Attach the FAB to the activity's content root only after the caller has confirmed
     * the activity is a settings surface. Never call this for a host main/home screen.
     * Idempotent per host activity.
     */
    public static FrameLayout attach(Activity activity, int accentColor,
                                     String targetActivityClassName) {
        if (activity == null) return null;
        try {
            View existing = activity.getWindow().getDecorView().findViewWithTag(TAG);
            if (existing instanceof FrameLayout) {
                existing.setVisibility(View.VISIBLE);
                applyInsets(activity, existing);
                return (FrameLayout) existing;
            }
            ViewGroup content = activity.findViewById(android.R.id.content);
            if (content == null) return null;
            FrameLayout fab = create(activity, accentColor, targetActivityClassName);
            FrameLayout.LayoutParams params = fabParams(activity);
            content.addView(fab, params);
            applyInsets(activity, fab);
            return fab;
        } catch (Throwable ignored) {
            return null;
        }
    }

    /**
     * Remove the FAB view from the activity's content/decor tree. Used when a
     * route-gated settings surface is left so no hidden placeholder remains to intercept
     * touches or retain a stale window reference.
     */
    public static void detach(Activity activity) {
        if (activity == null) return;
        try {
            ViewGroup content = activity.findViewById(android.R.id.content);
            removeTagged(content);
            View decor = activity.getWindow() != null
                    ? activity.getWindow().getDecorView() : null;
            if (decor instanceof ViewGroup) removeTagged((ViewGroup) decor);
        } catch (Throwable ignored) {
        }
    }

    private static void removeTagged(ViewGroup parent) {
        if (parent == null) return;
        for (int index = parent.getChildCount() - 1; index >= 0; index--) {
            View child = parent.getChildAt(index);
            if (child == null) continue;
            if (TAG.equals(child.getTag())) {
                parent.removeViewAt(index);
                continue;
            }
            if (child instanceof ViewGroup) removeTagged((ViewGroup) child);
        }
    }

    public static FrameLayout.LayoutParams fabParams(Context context) {
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                dp(context, SIZE_DP), dp(context, SIZE_DP),
                Gravity.BOTTOM | Gravity.END);
        params.rightMargin = dp(context, MARGIN_DP);
        params.bottomMargin = dp(context, MARGIN_DP);
        return params;
    }

    /**
     * Adds the system navigation-bar inset to the FAB's bottom/right margins so the
     * button sits above the gesture/navigation bar with a visible gap instead of
     * overlapping it on edge-to-edge hosts.
     */
    public static void applyInsets(Activity activity, View fab) {
        if (activity == null || fab == null) return;
        Runnable update = () -> {
            try {
                View decor = activity.getWindow() != null
                        ? activity.getWindow().getDecorView() : null;
                int right = 0;
                int bottom = 0;
                if (decor != null) {
                    WindowInsets insets = decor.getRootWindowInsets();
                    if (insets != null) {
                        right = insets.getSystemWindowInsetRight();
                        bottom = insets.getSystemWindowInsetBottom();
                    }
                }
                ViewGroup.LayoutParams lp = fab.getLayoutParams();
                if (lp instanceof FrameLayout.LayoutParams) {
                    FrameLayout.LayoutParams params = (FrameLayout.LayoutParams) lp;
                    params.rightMargin = dp(activity, MARGIN_DP) + Math.max(0, right);
                    params.bottomMargin = dp(activity, BOTTOM_MARGIN_DP) + Math.max(0, bottom);
                    fab.setLayoutParams(params);
                }
            } catch (Throwable ignored) {
                // Keep the base margins.
            }
        };
        try {
            fab.post(update);
        } catch (Throwable ignored) {
            // Layout may already be available; try synchronously below if needed.
        }
    }

    public static void open(Context context, String targetActivityClassName) {
        if (context == null || targetActivityClassName == null
                || targetActivityClassName.isEmpty()) {
            return;
        }
        try {
            Context app = context.getApplicationContext();
            if (app == null) app = context;
            Intent intent = new Intent(Intent.ACTION_MAIN);
            intent.setClassName(app.getPackageName(), targetActivityClassName);
            if (!(context instanceof Activity)) {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            }
            context.startActivity(intent);
        } catch (Throwable ignored) {
            // Fail open: a broken entry point must never crash the host screen.
        }
    }

    private static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }
}
