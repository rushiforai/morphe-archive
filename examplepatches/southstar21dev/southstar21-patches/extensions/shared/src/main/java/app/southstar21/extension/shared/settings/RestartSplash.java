package app.southstar21.extension.shared.settings;

import android.app.Activity;
import android.app.Dialog;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.animation.PathInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * Before the app restarts: a full screen with the southstar21.dev logo, "Applying changes" (or
 * "Restarting" when nothing changed) and
 * a thin line filling up, then the restart.
 */
public final class RestartSplash {
    private static final long FADE_MS = 280;
    private static final long FILL_MS = 900;
    private static final PathInterpolator FILL = new PathInterpolator(0.45f, 0f, 0.25f, 1f);

    /** What differs between the apps: their theme, their logo and how they restart. */
    public interface Host {
        /** Whether the splash is dark, like the app's own screens. */
        boolean dark(Activity activity);

        /** The southstar21.dev logo, in the logo kit's proportions (see {@link #LOGO_HEIGHT}). */
        Drawable logo(boolean dark);

        void restartApp(Activity activity);
    }

    /** The logo kit's wordmark height and the room it keeps above and below, in its own units. */
    private static final float LOGO_HEIGHT = 111.66f, LOGO_PAD_TOP = 20f, LOGO_PAD_BOTTOM = 30f;

    private RestartSplash() {
    }

    /** Shows the splash, then restarts the app. If the splash can't show, restarts at once. */
    public static void restart(Activity activity, Host host) {
        restart(activity, host, true);
    }

    /**
     * As above; {@code applying} is false for a restart with no change waiting, which then says
     * "Restarting" and "Restarted" rather than that changes are applied.
     */
    public static void restart(Activity activity, Host host, boolean applying) {
        try {
            show(activity, host, applying);
        } catch (Throwable t) {
            Log.e("southstar21", "Restart splash failed", t);
            host.restartApp(activity);
        }
    }

    private static final String PREFERENCES = "southstar21_restart";
    private static final String KEY_AT = "splash_at";
    private static final String KEY_PLAIN = "splash_plain";
    /** How long after the restart the reopened app still counts as the same restart. */
    private static final long CARRY_MS = 20_000;

    /** The splash's views, built the same before the restart and after it. */
    private static final class Screen {
        final FrameLayout root;
        final ImageView logo;
        final TextView label;
        final Line line;

        Screen(Activity activity, Host host, boolean applying) {
            float density = activity.getResources().getDisplayMetrics().density;
            boolean dark = host.dark(activity);
            Fluid.Palette p = new Fluid.Palette(dark);
            root = new FrameLayout(activity);
            root.setBackgroundColor(p.bg);
            LinearLayout column = new LinearLayout(activity);
            column.setOrientation(LinearLayout.VERTICAL);
            column.setGravity(Gravity.CENTER_HORIZONTAL);

            logo = new ImageView(activity);
            logo.setImageDrawable(host.logo(dark));
            logo.setScaleType(ImageView.ScaleType.FIT_CENTER);
            logo.setContentDescription(Tr.t("southstar21.dev"));
            float unit = 40 * density / LOGO_HEIGHT;
            LinearLayout.LayoutParams logoLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                    Math.round((LOGO_HEIGHT + LOGO_PAD_TOP + LOGO_PAD_BOTTOM) * unit));
            logoLp.leftMargin = logoLp.rightMargin = Dims.dp(density, 40);
            column.addView(logo, logoLp);

            label = new TextView(activity);
            label.setText(Tr.t(applying ? "Applying changes" : "Restarting"));
            label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
            label.setTypeface(Fluid.MEDIUM);
            label.setTextColor(p.sub);
            label.setGravity(Gravity.CENTER);
            LinearLayout.LayoutParams labelLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            labelLp.topMargin = Dims.dp(density, 18);
            column.addView(label, labelLp);

            line = new Line(activity, p);
            LinearLayout.LayoutParams lineLp = new LinearLayout.LayoutParams(Dims.dp(density, 150),
                    Dims.dp(density, 6));
            lineLp.topMargin = Dims.dp(density, 16);
            column.addView(line, lineLp);

            root.addView(column, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER));
        }
    }

    private static void show(Activity activity, Host host, boolean applying) {
        boolean dark = host.dark(activity);
        Dialog dialog = new Dialog(activity, dark
                ? android.R.style.Theme_DeviceDefault_NoActionBar
                : android.R.style.Theme_DeviceDefault_Light_NoActionBar) {
            @Override
            public void onBackPressed() {
                // It's restarting: nothing to go back to.
            }
        };
        dialog.setCancelable(false);
        Screen screen = new Screen(activity, host, applying);
        FrameLayout root = screen.root;
        ImageView logo = screen.logo;
        TextView label = screen.label;
        Line line = screen.line;
        dialog.setContentView(Dims.inMenuDirection(root));
        Window window = dialog.getWindow();
        if (window != null) {
            window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            window.setStatusBarColor(Color.TRANSPARENT);
            window.setNavigationBarColor(Color.TRANSPARENT);
            window.setWindowAnimations(0);
        }

        // The screen fades in, the logo rises into place, then the line fills.
        float density = activity.getResources().getDisplayMetrics().density;
        root.setAlpha(0f);
        logo.setTranslationY(10 * density);
        logo.setAlpha(0f);
        label.setAlpha(0f);
        line.setAlpha(0f);
        dialog.show();
        root.animate().alpha(1f).setDuration(FADE_MS).setInterpolator(Motion.EASE).start();
        logo.animate().alpha(1f).translationY(0f).setStartDelay(60).setDuration(520).setInterpolator(Motion.EASE).start();
        label.animate().alpha(1f).setStartDelay(200).setDuration(Motion.STANDARD).start();
        line.animate().alpha(1f).setStartDelay(200).setDuration(Motion.STANDARD).start();
        android.animation.ValueAnimator fill = android.animation.ValueAnimator.ofFloat(0f, 1f);
        fill.setStartDelay(FADE_MS);
        fill.setDuration(FILL_MS);
        fill.setInterpolator(FILL);
        fill.addUpdateListener(a -> line.set((float) a.getAnimatedValue()));
        fill.addListener(new android.animation.AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(android.animation.Animator animation) {
                // Tells the reopened app to pick the splash up where it ends here.
                activity.getSharedPreferences(PREFERENCES, android.content.Context.MODE_PRIVATE).edit()
                        .putLong(KEY_AT, System.currentTimeMillis()).putBoolean(KEY_PLAIN, !applying).commit();
                // A beat on the full line, then the restart.
                root.postDelayed(() -> host.restartApp(activity), 120);
            }
        });
        fill.start();
    }

    /**
     * Right after a restart from the splash, before the app's first frame: the same screen, line
     * full, over the app. It says the changes are applied, then fades away to show the app.
     */
    public static void continueAfterRestart(Activity activity, Host host) {
        try {
            android.content.SharedPreferences prefs =
                    activity.getSharedPreferences(PREFERENCES, android.content.Context.MODE_PRIVATE);
            long at = prefs.getLong(KEY_AT, 0);
            if (at == 0) return;
            boolean plain = prefs.getBoolean(KEY_PLAIN, false);
            prefs.edit().remove(KEY_AT).remove(KEY_PLAIN).apply();
            long since = System.currentTimeMillis() - at;
            if (since < 0 || since > CARRY_MS) return;
            if (!(activity.getWindow().getDecorView() instanceof ViewGroup)) return;
            ViewGroup decor = (ViewGroup) activity.getWindow().getDecorView();

            Screen screen = new Screen(activity, host, !plain);
            screen.line.set(1f);
            screen.root.setClickable(true); // Touches wait until it's gone.
            screen.root.setElevation(1000f);
            decor.addView(screen.root, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT));

            // Once the app is drawing: "Changes applied" in green, then the screen fades out.
            int green = host.dark(activity) ? SystemColors.GREEN : SystemColors.GREEN_LIGHT;
            screen.root.postDelayed(() -> {
                screen.label.animate().alpha(0f).setDuration(140).withEndAction(() -> {
                    screen.label.setText(Tr.t(plain ? "Restarted" : "Changes applied"));
                    screen.label.setTextColor(green);
                    screen.label.animate().alpha(1f).setDuration(Motion.SHORT).start();
                }).start();
                screen.line.turn(green);
            }, 350);
            screen.root.postDelayed(() -> screen.root.animate().alpha(0f).setDuration(Motion.SLOW).setInterpolator(Motion.EASE)
                    .withEndAction(() -> decor.removeView(screen.root)).start(), 1300);
        } catch (Throwable t) {
            Log.e("southstar21", "Restart splash after restart failed", t);
        }
    }

    /** A rounded track and how far it's filled, in the accent. */
    private static final class Line extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF rect = new RectF();
        private final android.graphics.Path path = new android.graphics.Path();
        private final int track;
        private int ink;
        private float progress;

        Line(android.content.Context context, Fluid.Palette p) {
            super(context);
            track = p.dark ? p.track : SystemColors.TRACK_LIGHT;
            ink = p.accent;
        }

        /** Fades the filled part to {@code color}. */
        void turn(int color) {
            android.animation.ValueAnimator a = android.animation.ValueAnimator.ofArgb(ink, color);
            a.setDuration(Motion.LONG);
            a.addUpdateListener(v -> {
                ink = (int) v.getAnimatedValue();
                invalidate();
            });
            a.start();
        }

        void set(float f) {
            progress = f;
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float h = getHeight(), r = h / 2f;
            rect.set(0, 0, getWidth(), h);
            paint.setColor(track);
            canvas.drawRoundRect(rect, r, r, paint);
            // Like the menu's sliders: the fill ends in a straight edge, cut to the track's round ends.
            path.reset();
            path.addRoundRect(rect, r, r, android.graphics.Path.Direction.CW);
            int save = canvas.save();
            canvas.clipPath(path);
            paint.setColor(ink);
            canvas.drawRect(0, 0, getWidth() * progress, h, paint);
            canvas.restoreToCount(save);
        }
    }
}
