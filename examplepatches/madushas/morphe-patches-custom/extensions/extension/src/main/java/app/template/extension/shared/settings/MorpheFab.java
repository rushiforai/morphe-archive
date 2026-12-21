package app.template.extension.shared.settings;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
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
     * Attach an always-visible FAB to the activity's content root when it is a known
     * native settings screen. Idempotent per host activity.
     */
    public static FrameLayout attach(Activity activity, int accentColor,
                                     String targetActivityClassName) {
        if (activity == null) return null;
        try {
            View existing = activity.getWindow().getDecorView().findViewWithTag(TAG);
            if (existing instanceof FrameLayout) {
                existing.setVisibility(View.VISIBLE);
                return (FrameLayout) existing;
            }
            ViewGroup content = activity.findViewById(android.R.id.content);
            if (content == null) return null;
            FrameLayout fab = create(activity, accentColor, targetActivityClassName);
            FrameLayout.LayoutParams params = fabParams(activity);
            content.addView(fab, params);
            return fab;
        } catch (Throwable ignored) {
            return null;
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
