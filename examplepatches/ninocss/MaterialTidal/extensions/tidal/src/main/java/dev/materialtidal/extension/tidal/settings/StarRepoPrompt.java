package dev.materialtidal.extension.tidal.settings;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.ViewGroup;
import android.view.Window;
import android.view.animation.PathInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.util.Locale;

import dev.materialtidal.extension.tidal.settings.PatchSettingsWidgets.Palette;

import static dev.materialtidal.extension.tidal.settings.PatchSettingsWidgets.createRoundedDrawable;
import static dev.materialtidal.extension.tidal.settings.PatchSettingsWidgets.dp;
import static dev.materialtidal.extension.tidal.settings.PatchSettingsWidgets.dpf;
import static dev.materialtidal.extension.tidal.settings.PatchSettingsWidgets.withAlpha;
import static dev.materialtidal.extension.tidal.settings.PatchSettingsWidgets.wrapRipple;

/**
 * One-time dismissible Material 3 Expressive in-app prompt asking users to star
 * the MaterialTidal GitHub repository.
 *
 * <p>Uses its own {@link SharedPreferences} file ({@code materialtidal_prompts}) so
 * resetting patch options inside Settings does not re-enable a permanently dismissed prompt.
 */
@SuppressWarnings("unused")
public final class StarRepoPrompt {

    private static final String TAG = "MaterialTidalStarPrompt";
    private static final String REPO_URL = "https://github.com/ninocss/MaterialTidal";
    private static final String REPO_DISPLAY = "github.com/ninocss/MaterialTidal";
    private static final String MAIN_ACTIVITY_CLASS = "com.aspiro.wamp.MainActivity";

    private static final String PREFS_NAME = "materialtidal_prompts";
    private static final String KEY_DISMISSED = "star_repo_dismissed";
    private static final long SHOW_DELAY_MS = 2500L;

    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());

    private static volatile boolean shownThisSession;
    private static volatile WeakReference<Dialog> activeDialogRef = new WeakReference<>(null);
    private static Runnable pendingShowRunnable;
    private static WeakReference<Activity> pendingActivityRef = new WeakReference<>(null);

    private StarRepoPrompt() {
    }

    /**
     * Schedules the prompt to appear shortly after {@code MainActivity} resumes if it has not
     * already been shown in this process or permanently dismissed by the user.
     */
    public static void maybeShow(Activity activity) {
        if (activity == null || shownThisSession) {
            return;
        }
        if (!MAIN_ACTIVITY_CLASS.equals(activity.getClass().getName())) {
            return;
        }
        if (Store.isDismissed(activity)) {
            return;
        }
        Dialog existing = activeDialogRef.get();
        if (existing != null && existing.isShowing()) {
            return;
        }

        cancelPending();
        final WeakReference<Activity> actRef = new WeakReference<>(activity);
        pendingActivityRef = actRef;
        pendingShowRunnable = () -> {
            pendingShowRunnable = null;
            pendingActivityRef = new WeakReference<>(null);

            Activity act = actRef.get();
            if (act == null || act.isFinishing() || act.isDestroyed()) {
                return;
            }
            if (shownThisSession || Store.isDismissed(act)) {
                return;
            }
            Dialog showing = activeDialogRef.get();
            if (showing != null && showing.isShowing()) {
                return;
            }
            showDialog(act);
        };
        MAIN_HANDLER.postDelayed(pendingShowRunnable, SHOW_DELAY_MS);
    }

    /**
     * Cancels a delayed prompt if the tracked {@code Activity} pauses or is destroyed before
     * the prompt actually appears.
     */
    public static void onActivityPausedOrDestroyed(Activity activity) {
        if (activity == null) {
            return;
        }
        Activity pendingAct = pendingActivityRef.get();
        if (pendingAct == activity) {
            cancelPending();
        }
        if (activity.isFinishing() || activity.isDestroyed()) {
            Dialog d = activeDialogRef.get();
            if (d != null && d.isShowing() && d.getOwnerActivity() == activity) {
                try {
                    d.dismiss();
                } catch (Throwable ignored) {
                }
                activeDialogRef = new WeakReference<>(null);
            }
        }
    }

    private static void cancelPending() {
        if (pendingShowRunnable != null) {
            MAIN_HANDLER.removeCallbacks(pendingShowRunnable);
            pendingShowRunnable = null;
        }
        pendingActivityRef = new WeakReference<>(null);
    }

    private static void showDialog(Activity activity) {
        try {
            final Dialog dialog = new Dialog(activity);
            dialog.setOwnerActivity(activity);
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            dialog.setCancelable(true);
            dialog.setCanceledOnTouchOutside(true);

            Context ctx = dialog.getContext();
            float density = ctx.getResources().getDisplayMetrics().density;
            if (density <= 0f) {
                density = 1f;
            }
            Palette palette = new Palette(ctx);
            boolean de = isGermanLocale();

            LinearLayout card = new LinearLayout(ctx);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setGravity(Gravity.CENTER_HORIZONTAL);
            card.setPadding(dp(density, 24f), dp(density, 24f), dp(density, 24f), dp(density, 20f));
            card.setBackground(createRoundedDrawable(
                    palette.surfaceContainer,
                    withAlpha(palette.outlineVar, 0x80),
                    dpf(density, 28f),
                    dpf(density, 1f)
            ));

            // Tonal star badge
            int badgeSize = dp(density, 52f);
            int iconSize = dp(density, 26f);
            FrameLayout badge = new FrameLayout(ctx);
            badge.setBackground(createRoundedDrawable(
                    palette.primaryContainer,
                    0,
                    dpf(density, 18f),
                    0f
            ));
            ImageView starIcon = new ImageView(ctx);
            starIcon.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
            starIcon.setImageDrawable(PatchSettingsIcons.create(
                    PatchSettingsIcons.ICON_STAR,
                    iconSize,
                    palette.onPrimaryContainer
            ));
            badge.addView(starIcon, new FrameLayout.LayoutParams(iconSize, iconSize, Gravity.CENTER));
            LinearLayout.LayoutParams badgeLp = new LinearLayout.LayoutParams(badgeSize, badgeSize);
            badgeLp.bottomMargin = dp(density, 16f);
            card.addView(badge, badgeLp);

            // Title
            TextView titleTv = new TextView(ctx);
            titleTv.setText(de ? "Gef\u00e4llt dir MaterialTidal?" : "Enjoying MaterialTidal?");
            titleTv.setTextColor(palette.onSurface);
            titleTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20f);
            titleTv.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
            titleTv.setGravity(Gravity.CENTER);
            LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
            titleLp.bottomMargin = dp(density, 8f);
            card.addView(titleTv, titleLp);

            // Body
            TextView msgTv = new TextView(ctx);
            msgTv.setText(de
                    ? "Wenn dir die Patches gefallen, gib dem Repo gerne einen Stern auf GitHub."
                    : "If you enjoy these patches, please consider starring the repo on GitHub.");
            msgTv.setTextColor(palette.onSurfaceVar);
            msgTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
            msgTv.setLineSpacing(0f, 1.3f);
            msgTv.setGravity(Gravity.CENTER);
            LinearLayout.LayoutParams msgLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
            msgLp.bottomMargin = dp(density, 6f);
            card.addView(msgTv, msgLp);

            // Repository URL label
            TextView repoTv = new TextView(ctx);
            repoTv.setText(REPO_DISPLAY);
            repoTv.setTextColor(palette.primary);
            repoTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
            repoTv.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            repoTv.setGravity(Gravity.CENTER);
            LinearLayout.LayoutParams repoLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
            repoLp.bottomMargin = dp(density, 20f);
            card.addView(repoTv, repoLp);

            // Primary "Star" pill button with leading star glyph
            LinearLayout starBtn = new LinearLayout(ctx);
            starBtn.setOrientation(LinearLayout.HORIZONTAL);
            starBtn.setGravity(Gravity.CENTER);
            starBtn.setPadding(dp(density, 18f), dp(density, 13f), dp(density, 18f), dp(density, 13f));
            GradientDrawable starBg = createRoundedDrawable(palette.primary, 0, dpf(density, 100f), 0f);
            starBtn.setBackground(wrapRipple(starBg, palette.onPrimary, dpf(density, 100f)));
            starBtn.setClickable(true);
            starBtn.setFocusable(true);

            int btnIconSize = dp(density, 18f);
            ImageView btnStarIcon = new ImageView(ctx);
            btnStarIcon.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
            btnStarIcon.setImageDrawable(PatchSettingsIcons.create(
                    PatchSettingsIcons.ICON_STAR,
                    btnIconSize,
                    palette.onPrimary
            ));
            LinearLayout.LayoutParams btnIconLp = new LinearLayout.LayoutParams(btnIconSize, btnIconSize);
            btnIconLp.setMarginEnd(dp(density, 8f));
            starBtn.addView(btnStarIcon, btnIconLp);

            TextView starLabel = new TextView(ctx);
            starLabel.setText("Star");
            starLabel.setTextColor(palette.onPrimary);
            starLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
            starLabel.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
            starBtn.addView(starLabel);

            starBtn.setOnClickListener(v -> {
                v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                Store.setDismissed(activity);
                dialog.dismiss();
                openRepo(activity);
            });
            LinearLayout.LayoutParams starBtnLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
            starBtnLp.bottomMargin = dp(density, 8f);
            card.addView(starBtn, starBtnLp);

            // Secondary "Don't show again" pill button
            TextView dismissBtn = new TextView(ctx);
            dismissBtn.setText("Don't show again");
            dismissBtn.setGravity(Gravity.CENTER);
            dismissBtn.setTextColor(palette.onSurfaceVar);
            dismissBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
            dismissBtn.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
            dismissBtn.setPadding(dp(density, 18f), dp(density, 12f), dp(density, 18f), dp(density, 12f));
            GradientDrawable dismissBg = createRoundedDrawable(palette.surfaceHigh, 0, dpf(density, 100f), 0f);
            dismissBtn.setBackground(wrapRipple(dismissBg, palette.primary, dpf(density, 100f)));
            dismissBtn.setClickable(true);
            dismissBtn.setFocusable(true);
            dismissBtn.setOnClickListener(v -> {
                v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                Store.setDismissed(activity);
                dialog.dismiss();
            });
            card.addView(dismissBtn, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            ));

            dialog.setOnDismissListener(d -> {
                if (activeDialogRef.get() == d) {
                    activeDialogRef = new WeakReference<>(null);
                }
            });

            dialog.setContentView(card);
            Window w = dialog.getWindow();
            if (w != null) {
                w.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
                int widthPx = Math.min(
                        ctx.getResources().getDisplayMetrics().widthPixels - dp(density, 40f),
                        dp(density, 380f)
                );
                w.setLayout(widthPx, ViewGroup.LayoutParams.WRAP_CONTENT);
            }

            card.setAlpha(0f);
            card.setScaleX(0.94f);
            card.setScaleY(0.94f);

            dialog.show();
            shownThisSession = true;
            activeDialogRef = new WeakReference<>(dialog);

            card.animate()
                    .alpha(1f)
                    .scaleX(1f)
                    .scaleY(1f)
                    .setDuration(220L)
                    .setInterpolator(new PathInterpolator(0.05f, 0.7f, 0.1f, 1.0f))
                    .start();
        } catch (Throwable t) {
            Log.w(TAG, "Failed to show star repo prompt", t);
        }
    }

    private static void openRepo(Context context) {
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(REPO_URL));
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
        } catch (Throwable t) {
            Log.w(TAG, "Failed to open repository URL: " + REPO_URL, t);
        }
    }

    private static boolean isGermanLocale() {
        try {
            String lang = Locale.getDefault().getLanguage();
            return lang != null && lang.toLowerCase(Locale.ROOT).startsWith("de");
        } catch (Throwable ignored) {
            return false;
        }
    }

    /**
     * Isolates {@link SharedPreferences} access so class initialization remains safe on JVM.
     */
    private static final class Store {
        static boolean isDismissed(Context context) {
            try {
                Context appCtx = context.getApplicationContext();
                if (appCtx == null) {
                    appCtx = context;
                }
                SharedPreferences sp = appCtx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
                return sp.getBoolean(KEY_DISMISSED, false);
            } catch (Throwable ignored) {
                return false;
            }
        }

        static void setDismissed(Context context) {
            try {
                Context appCtx = context.getApplicationContext();
                if (appCtx == null) {
                    appCtx = context;
                }
                SharedPreferences sp = appCtx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
                sp.edit().putBoolean(KEY_DISMISSED, true).apply();
            } catch (Throwable ignored) {
            }
        }
    }
}
