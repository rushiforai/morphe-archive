package app.template.extension;

import android.app.Activity;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.lang.reflect.Method;
import java.util.Locale;

/**
 * Touch lock for the player: the controls hide at once, any tap shows a small "tap to unlock" pill
 * for a moment, and unlocking brings the controls back at once.
 */
@SuppressWarnings("unused")
public final class PlayerLock {
    private static final long PILL_VISIBLE_MS = 2000L;
    private static final int MAX_ATTEMPTS = 30;
    private static final int ACCENT = 0xFF9D7BFF;
    private static final String CONTROLLER_CLASS = "CinemanaPlayerControllerView";

    private PlayerLock() {
    }

    /** Called when the player screen resumes. Finds the lock button and wires it. */
    public static void attach(final Activity activity) {
        tryAttach(activity, 0);
    }

    private static void tryAttach(final Activity activity, final int attempt) {
        if(activity==null||activity.isFinishing()||activity.isDestroyed())return;
        try {
            int id = activity.getResources().getIdentifier("player_lock", "id", activity.getPackageName());
            View button = id == 0 ? null : activity.findViewById(id);
            if (button instanceof ImageView) {
                ImageView image = (ImageView) button;
                image.setImageDrawable(new LockIcon(false, Color.WHITE));
                image.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        lock(activity, v);
                    }
                });
                Appearance85.optional(image,Preferences84.Option.SHOW_LOCK);
                return;
            }
        } catch (Exception ignored) {
        }
        if (attempt < MAX_ATTEMPTS) {
            final java.lang.ref.WeakReference<Activity> pending = new java.lang.ref.WeakReference<>(activity);
            new Handler(Looper.getMainLooper()).postDelayed(() -> tryAttach(pending.get(), attempt + 1), 250L);
        }
    }

    // ---------------------------------------------------------------- locking

    private static void lock(final Activity activity, View button) {
        try {
            final View controller = findController(button);

            final FrameLayout overlay = new FrameLayout(activity);
            overlay.setClickable(true);

            final LinearLayout pill = buildPill(activity);
            pill.setAlpha(0f);
            pill.setVisibility(View.GONE);
            FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                    Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
            params.bottomMargin = dp(activity, 32f);
            overlay.addView(pill, params);

            final Handler handler = new Handler(Looper.getMainLooper());

            final Runnable hidePill = new Runnable() {
                @Override
                public void run() {
                    pill.animate().alpha(0f).setDuration(Appearance85.duration(150L)).withEndAction(new Runnable() {
                        @Override
                        public void run() {
                            pill.setVisibility(View.GONE);
                        }
                    }).start();
                }
            };

            final Runnable showPill = new Runnable() {
                @Override
                public void run() {
                    pill.animate().cancel();
                    pill.setVisibility(View.VISIBLE);
                    pill.animate().alpha(1f).setDuration(Appearance85.duration(150L)).start();
                    handler.removeCallbacks(hidePill);
                    handler.postDelayed(hidePill, PILL_VISIBLE_MS);
                }
            };

            // While locked, any tap only shows the unlock pill for a moment.
            overlay.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    showPill.run();
                }
            });

            pill.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    handler.removeCallbacks(hidePill);
                    ViewGroup parent = (ViewGroup) overlay.getParent();
                    if (parent != null) parent.removeView(overlay);
                    showControls(controller);
                }
            });

            overlay.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
                @Override public void onViewAttachedToWindow(View v) {}
                @Override public void onViewDetachedFromWindow(View v) {
                    handler.removeCallbacks(hidePill);
                    pill.animate().cancel();
                }
            });
            hideControls(controller);
            activity.addContentView(overlay, new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            showPill.run();
        } catch (Exception ignored) {
        }
    }

    private static View findController(View start) {
        View view = start;
        while (view != null) {
            if (CONTROLLER_CLASS.equals(view.getClass().getSimpleName())) return view;
            ViewParent parent = view.getParent();
            view = parent instanceof View ? (View) parent : null;
        }
        return null;
    }

    private static void hideControls(View controller) {
        if (controller == null) return;
        controller.animate().cancel();
        controller.setAlpha(0f);
        controller.setVisibility(View.GONE);
    }

    private static void showControls(View controller) {
        if (controller == null) return;
        controller.animate().cancel();
        controller.setVisibility(View.VISIBLE);
        controller.setAlpha(0f);
        controller.animate().alpha(1f).setDuration(Appearance85.duration(180L)).start();
        restartAutoHide(controller);
    }

    /** The controller has a method that restarts its own auto-hide countdown. */
    private static void restartAutoHide(View controller) {
        try {
            Method method = controller.getClass().getDeclaredMethod("D");
            method.setAccessible(true);
            method.invoke(controller);
        } catch (Throwable ignored) {
        }
    }

    // ---------------------------------------------------------------- unlock pill

    private static LinearLayout buildPill(Activity activity) {
        LinearLayout pill = new LinearLayout(activity);
        pill.setOrientation(LinearLayout.HORIZONTAL);
        pill.setGravity(Gravity.CENTER_VERTICAL);
        pill.setPadding(dp(activity, 18f), dp(activity, 10f), dp(activity, 18f), dp(activity, 10f));

        float density = activity.getResources().getDisplayMetrics().density;
        GradientDrawable background = new GradientDrawable();
        background.setColor(0xCC15151C);
        background.setCornerRadius(dp(activity, 20f));
        background.setStroke(Math.max(1, Math.round(0.75f * density)), 0x24FFFFFF);
        pill.setBackground(background);
        pill.setElevation(dp(activity, 6f));

        ImageView icon = new ImageView(activity);
        icon.setImageDrawable(new LockIcon(true, Appearance85.playerAccent(ACCENT)));
        pill.addView(icon, new LinearLayout.LayoutParams(dp(activity, 18f), dp(activity, 18f)));

        TextView label = new TextView(activity);
        boolean arabic = "ar".equals(Locale.getDefault().getLanguage());
        label.setText(arabic
                ? "\u0627\u0636\u063A\u0637 \u0644\u0641\u062A\u062D \u0627\u0644\u0642\u0641\u0644"
                : "Tap to unlock");
        label.setTextColor(Color.WHITE);
        label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        label.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        LinearLayout.LayoutParams labelParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        labelParams.setMarginStart(dp(activity, 8f));
        pill.addView(label, labelParams);

        return pill;
    }

    private static int dp(Activity activity, float value) {
        return (int) (value * activity.getResources().getDisplayMetrics().density + 0.5f);
    }

    /** A padlock, closed or open, drawn in code so no resource files are needed. */
    private static final class LockIcon extends Drawable {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final boolean open;

        LockIcon(boolean open, int color) {
            this.open = open;
            paint.setColor(color);
        }

        @Override
        public void draw(Canvas canvas) {
            float s = Math.min(getBounds().width(), getBounds().height());
            float cx = getBounds().exactCenterX();
            float cy = getBounds().exactCenterY();

            float bodyW = s * 0.64f;
            float bodyH = s * 0.44f;
            float bodyLeft = cx - bodyW / 2f;
            float bodyTop = cy - bodyH / 2f + s * 0.14f;

            paint.setStyle(Paint.Style.FILL);
            canvas.drawRoundRect(new RectF(bodyLeft, bodyTop, bodyLeft + bodyW, bodyTop + bodyH),
                    s * 0.07f, s * 0.07f, paint);

            float r = bodyW * 0.30f;
            float arcTop = bodyTop - r * 1.4f;
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(s * 0.10f);
            paint.setStrokeCap(Paint.Cap.ROUND);

            Path path = new Path();
            path.moveTo(cx - r, bodyTop);
            path.lineTo(cx - r, arcTop + r);
            path.arcTo(new RectF(cx - r, arcTop, cx + r, arcTop + 2f * r), 180f, 180f);
            path.lineTo(cx + r, open ? bodyTop - r * 0.9f : bodyTop);
            canvas.drawPath(path, paint);
        }

        @Override
        public void setAlpha(int alpha) {
            paint.setAlpha(alpha);
        }

        @Override
        public void setColorFilter(ColorFilter colorFilter) {
            paint.setColorFilter(colorFilter);
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }
}
