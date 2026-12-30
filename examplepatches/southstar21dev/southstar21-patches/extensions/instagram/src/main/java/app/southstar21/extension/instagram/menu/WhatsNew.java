package app.southstar21.extension.instagram.menu;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.PixelCopy;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import app.southstar21.extension.shared.settings.BottomSheet;
import app.southstar21.extension.shared.settings.Dims;
import app.southstar21.extension.shared.settings.Fluid;
import app.southstar21.extension.shared.settings.Motion;
import app.southstar21.extension.shared.settings.SystemColors;
import java.util.List;
import app.southstar21.extension.instagram.ui.Logo;
import app.southstar21.extension.instagram.ui.PatchIcons;
import app.southstar21.extension.instagram.menu.Changelog;
import app.southstar21.extension.instagram.menu.ProfileSettingsButton;
import app.southstar21.extension.instagram.menu.SettingsMenu;
import app.southstar21.extension.instagram.menu.WhatsNew;
import app.southstar21.extension.instagram.settings.BooleanSetting;
import app.southstar21.extension.instagram.settings.Settings;
import app.southstar21.extension.shared.settings.Tr;

/**
 * Once, on the first launch after the patches are installed: thanks, and where the settings
 * are, over a blurred Instagram. After every update of the patches: a banner at the top with
 * what changed since the version before, unless that's switched off in the menu.
 */
public final class WhatsNew {
    private static final String TAG = app.southstar21.extension.instagram.InstagramHooks.TAG;
    private static final String KEY_SEEN = "whats_new_seen_version";
    /** The style picked at the first start took a restart: the welcome comes after it. */
    private static final String KEY_WELCOME_AFTER_RESTART = "welcome_after_restart";
    private static final int ACCENT = 0xFF4F5BD5;

    public static final BooleanSetting SHOW = new BooleanSetting("show_whats_new",
            "Show what's new after updates", "A banner with the changes, once per update.", false, true);

    private static boolean checked;

    private WhatsNew() {
    }

    /** From the main activity's first focus: the welcome, the banner or nothing. */
    public static void onLaunch(Activity activity) {
        if (checked) return;
        checked = true;
        try {
            SharedPreferences prefs = Settings.stateOrNull();
            if (prefs == null) return;
            View decor = activity.getWindow().getDecorView();
            if (prefs.getBoolean(KEY_WELCOME_AFTER_RESTART, false)) {
                prefs.edit().remove(KEY_WELCOME_AFTER_RESTART).apply();
                decor.postDelayed(() -> {
                    if (!activity.isFinishing()) showWelcome(activity);
                }, 1200);
                return;
            }
            String now = Changelog.installed();
            String seen = prefs.getString(KEY_SEEN, null);
            if (seen != null && Changelog.compare(seen, now) >= 0) return;
            prefs.edit().putString(KEY_SEEN, now).apply();
            if (seen == null && freshInstall(activity)) {
                decor.postDelayed(() -> {
                    if (activity.isFinishing()) return;
                    // First how Instagram should look, then where the settings are.
                    if (StylePages.available()) {
                        StylePicker.show(activity, () -> showWelcome(activity),
                                () -> prefs.edit().putBoolean(KEY_WELCOME_AFTER_RESTART, true).commit());
                    } else {
                        showWelcome(activity);
                    }
                }, 1200);
                return;
            }
            if (!SHOW.get()) return;
            List<Changelog.Section> changes = Changelog.since(seen);
            if (changes.isEmpty()) return;
            decor.postDelayed(() -> {
                if (!activity.isFinishing()) showBanner(activity, changes);
            }, 1400);
        } catch (Throwable t) {
            Log.e(TAG, "What's new failed", t);
        }
    }

    /** Installed, never updated: Instagram (patched) was put on the phone with these patches. */
    private static boolean freshInstall(Activity activity) {
        try {
            PackageInfo info = activity.getPackageManager().getPackageInfo(activity.getPackageName(), 0);
            return info.lastUpdateTime - info.firstInstallTime < 60_000;
        } catch (Exception e) {
            return false;
        }
    }

    // region Welcome

    private static boolean dark(Activity activity) {
        int mode = activity.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        return mode == Configuration.UI_MODE_NIGHT_YES;
    }

    private static int dp(Activity activity, float v) {
        return Dims.dp(activity, v);
    }

    private static TextView text(Activity activity, String value, float sp, int color, boolean bold) {
        TextView t = new TextView(activity);
        t.setText(Tr.t(value));
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        return t;
    }

    /** Dips a little while held and eases back, never past its size. */
    private static void pressable(View view) {
        Fluid.press(view, 0.96f, 0.96f);
    }

    private static GradientDrawable round(int color, float radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(radius);
        return d;
    }

    /** Thanks, and where the settings are, on a card over a blurred Instagram. */
    public static void showWelcome(Activity activity) {
        showWelcome(activity, activity.getWindow());
    }

    /**
     * Like {@link #showWelcome(Activity)}, over {@code behind} (the settings menu, when it's
     * replayed from there). The blur is drawn from a picture of that window rather than asked of
     * the system, which many phones (Samsung's among them) have switched off for apps.
     */
    public static void showWelcome(Activity activity, Window behind) {
        showWelcome(activity, behind, null);
    }

    /**
     * Like {@link #showWelcome(Activity, Window)}; {@code closeBehind} closes what it's over (the
     * menu) and runs what it's given once that's gone, so "Show me" points at the button on the
     * profile itself, not under a menu that's still open.
     */
    public static void showWelcome(Activity activity, Window behind, java.util.function.Consumer<Runnable> closeBehind) {
        app.southstar21.extension.instagram.settings.MenuLanguage.apply(activity);
        View decor = behind != null ? behind.getDecorView() : null;
        if (Build.VERSION.SDK_INT < 31 || decor == null || decor.getWidth() == 0 || decor.getHeight() == 0) {
            buildWelcome(activity, null, null, closeBehind);
            return;
        }
        Bitmap shot = Bitmap.createBitmap(decor.getWidth(), decor.getHeight(), Bitmap.Config.ARGB_8888);
        try {
            PixelCopy.request(behind, shot, result -> {
                if (activity.isFinishing()) return;
                buildWelcome(activity, result == PixelCopy.SUCCESS ? shot : null, decor, closeBehind);
            }, new Handler(Looper.getMainLooper()));
        } catch (Throwable t) {
            buildWelcome(activity, null, null, closeBehind);
        }
    }

    private static void buildWelcome(Activity activity, Bitmap shot, View shotOf,
                                     java.util.function.Consumer<Runnable> closeBehind) {
        Fluid.Palette p = Fluid.Palette.of(activity);
        boolean dark = p.dark;
        int textPrimary = p.text;
        int textSecondary = p.sub;
        int inset = dark ? SystemColors.TRACK_DARK : p.bg;

        Dialog dialog = new Dialog(activity, dark
                ? android.R.style.Theme_DeviceDefault_NoActionBar
                : android.R.style.Theme_DeviceDefault_Light_NoActionBar);
        FrameLayout root = new FrameLayout(activity);
        root.setOnClickListener(v -> dialog.dismiss());
        // The screen behind, blurred and dimmed, under the card.
        View backdrop = null;
        if (shot != null) {
            FrameLayout behind = new FrameLayout(activity);
            ImageView blurred = new ImageView(activity);
            blurred.setImageBitmap(shot);
            blurred.setScaleType(ImageView.ScaleType.MATRIX);
            float r = dp(activity, 24);
            blurred.setRenderEffect(android.graphics.RenderEffect.createBlurEffect(r, r,
                    android.graphics.Shader.TileMode.CLAMP));
            behind.addView(blurred, new FrameLayout.LayoutParams(shot.getWidth(), shot.getHeight()));
            View dim = new View(activity);
            dim.setBackgroundColor(dark ? 0x73000000 : 0x47000000);
            behind.addView(dim, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT));
            root.addView(behind, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT));
            backdrop = behind;
            behind.setAlpha(0f);
            // Lines the picture up with the screen, wherever this window starts on it.
            root.post(() -> {
                int[] rootAt = new int[2], shotAt = new int[2];
                root.getLocationOnScreen(rootAt);
                shotOf.getLocationOnScreen(shotAt);
                blurred.setTranslationX(shotAt[0] - rootAt[0]);
                blurred.setTranslationY(shotAt[1] - rootAt[1]);
                behind.animate().alpha(1f).setDuration(Motion.STANDARD).setInterpolator(Motion.EASE).start();
            });
        }

        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setClickable(true);
        card.setBackground(Fluid.card(activity, p, 32));
        card.setElevation(dp(activity, 18));
        card.setPadding(dp(activity, 20), dp(activity, 24), dp(activity, 20), dp(activity, 16));

        ImageView logo = new ImageView(activity);
        logo.setImageDrawable(new Logo(dark));
        logo.setScaleType(ImageView.ScaleType.FIT_CENTER);
        logo.setContentDescription(Tr.t("southstar21.dev"));
        float unit = dp(activity, 28) / Logo.HEIGHT;
        card.addView(logo, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                Math.round((Logo.HEIGHT + Logo.PAD_TOP + Logo.PAD_BOTTOM) * unit)));

        TextView title = text(activity, "Thanks for installing my patches!", 24, textPrimary, true);
        title.setTypeface(Fluid.BOLD);
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, dp(activity, 10), 0, 0);
        card.addView(title);
        TextView body = text(activity, "Here's where the settings are:", 15, textSecondary, false);
        body.setGravity(Gravity.CENTER);
        body.setPadding(0, dp(activity, 8), 0, 0);
        card.addView(body);

        // A small copy of the profile's top bar, the settings button ringed, and the two steps.
        LinearLayout guide = new LinearLayout(activity);
        guide.setOrientation(LinearLayout.VERTICAL);
        guide.setBackground(round(inset, dp(activity, 22)));
        guide.setPadding(dp(activity, 10), dp(activity, 12), dp(activity, 10), dp(activity, 14));
        guide.addView(new ProfileBar(activity, dark), new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                dp(activity, 52)));
        guide.addView(step(activity, "1", "Open your profile tab", null, textSecondary, 12));
        guide.addView(step(activity, "2", "Tap", "at the top right", textSecondary, 8));
        LinearLayout.LayoutParams guideLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        guideLp.topMargin = dp(activity, 18);
        card.addView(guide, guideLp);

        LinearLayout buttons = new LinearLayout(activity);
        TextView later = BottomSheet.plain(activity, p, "Later", dialog::dismiss);
        buttons.addView(later, new LinearLayout.LayoutParams(0, dp(activity, 52), 1f));
        TextView show = Fluid.button(activity, p, "Show me", true, () -> {
            dialog.dismiss();
            if (closeBehind != null) closeBehind.accept(() -> showMe(activity));
            else showMe(activity);
        });
        LinearLayout.LayoutParams showLp = new LinearLayout.LayoutParams(0, dp(activity, 52), 1.4f);
        showLp.setMarginStart(dp(activity, 10));
        buttons.addView(show, showLp);
        LinearLayout.LayoutParams buttonsLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        buttonsLp.topMargin = dp(activity, 18);
        card.addView(buttons, buttonsLp);

        int width = Math.min(activity.getResources().getDisplayMetrics().widthPixels - dp(activity, 36), dp(activity, 380));
        root.addView(card, new FrameLayout.LayoutParams(width, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER));
        Fluid.mirrorText(root);
        dialog.setContentView(app.southstar21.extension.shared.settings.Dims.inMenuDirection(root));
        Window window = dialog.getWindow();
        if (window != null) {
            window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            window.setStatusBarColor(Color.TRANSPARENT);
            window.setNavigationBarColor(Color.TRANSPARENT);
            window.setWindowAnimations(0);
            if (backdrop == null) {
                // No picture to blur: a plain dim.
                window.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
                window.setDimAmount(dark ? 0.45f : 0.28f);
            }
        }
        // Rises a little into place as it fades in; it never grows past its size.
        card.setAlpha(0f);
        card.setTranslationY(dp(activity, 28));
        card.setScaleX(0.97f);
        card.setScaleY(0.97f);
        BottomSheet.dismissWithActivity(activity, dialog);
        dialog.show();
        card.animate().alpha(1f).translationY(0f).scaleX(1f).scaleY(1f).setDuration(460).setInterpolator(Motion.SPRING).start();
    }

    /** "1  Open your profile tab", or "2  Tap [the button] at the top right". */
    private static View step(Activity activity, String number, String before, String after, int color, int top) {
        LinearLayout row = new LinearLayout(activity);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(activity, 6), dp(activity, top), dp(activity, 6), 0);
        TextView n = text(activity, number, 12, Color.WHITE, true);
        n.setTypeface(Fluid.BOLD);
        n.setGravity(Gravity.CENTER);
        n.setBackground(round(ACCENT, dp(activity, 11)));
        row.addView(n, new LinearLayout.LayoutParams(dp(activity, 22), dp(activity, 22)));
        TextView a = text(activity, before, 14, color, false);
        a.setPaddingRelative(dp(activity, 8), 0, 0, 0);
        row.addView(a);
        if (after != null) {
            SlidersIcon icon = new SlidersIcon(activity, color);
            LinearLayout.LayoutParams iconLp = new LinearLayout.LayoutParams(dp(activity, 20), dp(activity, 20));
            iconLp.leftMargin = iconLp.rightMargin = dp(activity, 4);
            row.addView(icon, iconLp);
            row.addView(text(activity, after, 14, color, false));
        }
        return row;
    }

    /** How long a banner stays: at least {@code base}, longer when the system's accessibility timeout says so. */
    private static int readingTime(Activity activity, int base) {
        if (Build.VERSION.SDK_INT >= 29) {
            android.view.accessibility.AccessibilityManager am = (android.view.accessibility.AccessibilityManager)
                    activity.getSystemService(Context.ACCESSIBILITY_SERVICE);
            if (am != null) {
                return Math.max(base, am.getRecommendedTimeoutMillis(base,
                        android.view.accessibility.AccessibilityManager.FLAG_CONTENT_TEXT
                                | android.view.accessibility.AccessibilityManager.FLAG_CONTENT_CONTROLS));
            }
        }
        return base;
    }

    /** The settings button's icon: three sliders, like the one on the profile. */
    private static final class SlidersIcon extends View {
        private final Paint line = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint knob = new Paint(Paint.ANTI_ALIAS_FLAG);

        SlidersIcon(Activity activity, int color) {
            super(activity);
            float d = activity.getResources().getDisplayMetrics().density;
            line.setStyle(Paint.Style.STROKE);
            line.setStrokeCap(Paint.Cap.ROUND);
            line.setStrokeWidth(1.8f * d);
            line.setColor(color);
            knob.setStyle(Paint.Style.STROKE);
            knob.setStrokeWidth(1.8f * d);
            knob.setColor(color);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float s = Math.min(getWidth(), getHeight());
            float ox = (getWidth() - s) / 2f, oy = (getHeight() - s) / 2f;
            drawSliders(canvas, ox, oy, s, line, knob, null);
        }
    }

    /**
     * The settings button's three lines with a knob on each, as {@link ProfileSettingsButton}
     * draws them, in a {@code size} square at {@code left}, {@code top}. {@code fill} clears
     * behind the knobs (transparent for none).
     */
    static void drawSliders(Canvas canvas, float left, float top, float size, Paint line, Paint knob, Paint fill) {
        float u = size / 24f, r = 2.6f * u;
        float[] rows = {0.22f, 0.5f, 0.78f};
        float[] knobs = {0.68f, 0.32f, 0.58f};
        for (int i = 0; i < rows.length; i++) {
            float y = top + size * rows[i];
            float kx = left + size * knobs[i];
            canvas.drawLine(left + 2 * u, y, kx - r, y, line);
            canvas.drawLine(kx + r, y, left + size - 2 * u, y, line);
            if (fill != null) canvas.drawCircle(kx, y, r, fill);
            canvas.drawCircle(kx, y, r, knob);
        }
    }

    /** A profile's top bar in small: a name, then the settings button, ringed, and two more. */
    private static final class ProfileBar extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();
        private final RectF rect = new RectF();
        private final boolean dark;
        private final float d;
        private final long start = System.nanoTime();

        ProfileBar(Activity activity, boolean dark) {
            super(activity);
            this.dark = dark;
            d = activity.getResources().getDisplayMetrics().density;
            setContentDescription(Tr.t("The settings button is at the top right of your profile"));
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float w = getWidth(), h = getHeight(), cy = h / 2f;
            int ink = dark ? Color.WHITE : Color.BLACK;
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(dark ? 0xFF000000 : Color.WHITE);
            rect.set(0, 0, w, h);
            canvas.drawRoundRect(rect, 14 * d, 14 * d, paint);
            // The username, as a bar: whoever's it is, after the new post "+" at the left.
            paint.setColor(dark ? 0xFF3A3A3C : 0xFFD1D1D6);
            rect.set(44 * d, cy - 6 * d, 44 * d + Math.min(96 * d, w * 0.3f), cy + 6 * d);
            canvas.drawRoundRect(rect, 6 * d, 6 * d, paint);

            float step = 40 * d, right = w - 8 * d;
            float menuX = right - step / 2f, threadsX = menuX - step, settingsX = threadsX - step;
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(2 * d);
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setColor(ink);
            // As on the profile: "+" at the left; at the right the settings button, a round
            // button and the menu lines.
            float addX = 22 * d;
            canvas.drawLine(addX, cy - 8 * d, addX, cy + 8 * d, paint);
            canvas.drawLine(addX - 8 * d, cy, addX + 8 * d, cy, paint);
            canvas.drawCircle(threadsX, cy, 9 * d, paint);
            for (int i = -1; i <= 1; i++) canvas.drawLine(menuX - 9 * d, cy + i * 6 * d, menuX + 9 * d, cy + i * 6 * d, paint);
            // The settings button, as it's drawn on the profile.
            float icon = 22 * d;
            drawSliders(canvas, settingsX - icon / 2f, cy - icon / 2f, icon, paint, paint, null);
            // A blue ring round it, and one pulsing out of it.
            float t = ((System.nanoTime() - start) / 1e6f % 1600f) / 1600f;
            paint.setColor(ACCENT);
            paint.setStrokeWidth(2.5f * d);
            canvas.drawCircle(settingsX, cy, 17 * d, paint);
            paint.setAlpha(Math.round(255 * (1 - t)));
            canvas.drawCircle(settingsX, cy, (17 + 9 * t) * d, paint);
            paint.setAlpha(255);
            postInvalidateOnAnimation();
        }
    }

    // endregion

    // region Show me

    /** Goes to the profile and spotlights the real settings button; else just opens the menu. */
    private static void showMe(Activity activity) {
        app.southstar21.extension.instagram.settings.MenuLanguage.apply(activity);
        int tabId = activity.getResources().getIdentifier("profile_tab", "id", activity.getPackageName());
        View tab = tabId != 0 ? activity.findViewById(tabId) : null;
        if (tab != null) tab.performClick();
        Handler handler = new Handler(Looper.getMainLooper());
        long until = System.currentTimeMillis() + 3000;
        Runnable look = new Runnable() {
            @Override
            public void run() {
                View button = findButton(activity.getWindow().getDecorView());
                if (button != null && button.isShown() && button.getWidth() > 0) {
                    // A moment for the profile to finish drawing, for the picture behind.
                    handler.postDelayed(() -> spotlight(activity, button), 250);
                } else if (System.currentTimeMillis() < until) {
                    handler.postDelayed(this, 150);
                } else {
                    SettingsMenu.show(activity);
                }
            }
        };
        handler.postDelayed(look, 250);
    }

    private static View findButton(View view) {
        if (view instanceof ProfileSettingsButton && view.isShown()) return view;
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                View found = findButton(group.getChildAt(i));
                if (found != null) return found;
            }
        }
        return null;
    }

    /**
     * The profile, blurred and dimmed, but for a clear circle round the settings button with a
     * ring pulsing out of it, and a bubble under it saying what it is.
     */
    private static void spotlight(Activity activity, View button) {
        Window app = activity.getWindow();
        View decor = app.getDecorView();
        if (decor.getWidth() == 0) {
            SettingsMenu.show(activity, button);
            return;
        }
        Bitmap shot = Bitmap.createBitmap(decor.getWidth(), decor.getHeight(), Bitmap.Config.ARGB_8888);
        try {
            PixelCopy.request(app, shot, result -> {
                if (result == PixelCopy.SUCCESS && !activity.isFinishing()) showSpotlight(activity, button, shot);
                else SettingsMenu.show(activity, button);
            }, new Handler(Looper.getMainLooper()));
        } catch (Throwable t) {
            SettingsMenu.show(activity, button);
        }
    }

    private static void showSpotlight(Activity activity, View button, Bitmap shot) {
        Dialog dialog = new Dialog(activity, android.R.style.Theme_DeviceDefault_NoActionBar);
        FrameLayout root = new FrameLayout(activity);

        ImageView blurred = new ImageView(activity);
        blurred.setImageBitmap(shot);
        blurred.setScaleType(ImageView.ScaleType.MATRIX);
        if (Build.VERSION.SDK_INT >= 31) {
            float r = dp(activity, 14);
            blurred.setRenderEffect(android.graphics.RenderEffect.createBlurEffect(r, r,
                    android.graphics.Shader.TileMode.CLAMP));
        }
        root.addView(blurred, new FrameLayout.LayoutParams(shot.getWidth(), shot.getHeight()));
        Hole hole = new Hole(activity, shot);
        root.addView(hole, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));
        // The dim and the circle never change: kept as a picture, only the pulse draws again.
        hole.setLayerType(View.LAYER_TYPE_HARDWARE, null);
        Pulse pulse = new Pulse(activity);
        root.addView(pulse, new FrameLayout.LayoutParams(0, 0));

        // The bubble: what it is, and Got it.
        LinearLayout bubble = new LinearLayout(activity);
        bubble.setOrientation(LinearLayout.VERTICAL);
        bubble.setClickable(true);
        Fluid.Palette p = Fluid.Palette.of(activity);
        bubble.setBackground(Fluid.card(activity, p, 24));
        bubble.setElevation(dp(activity, 16));
        bubble.setPaddingRelative(dp(activity, 18), dp(activity, 16), dp(activity, 16), dp(activity, 12));
        TextView here = text(activity, "Your settings are here", 16, p.text, true);
        here.setTypeface(Fluid.BOLD);
        bubble.addView(here);
        TextView say = text(activity, "Every patch, its options and the Glass garage. Tap it any time.", 14,
                p.sub, false);
        say.setPadding(0, dp(activity, 4), 0, 0);
        bubble.addView(say);
        TextView ok = Fluid.button(activity, p, "Got it", true, dialog::dismiss);
        ok.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        ok.setPadding(dp(activity, 20), 0, dp(activity, 20), 0);
        LinearLayout.LayoutParams okLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(activity, 40));
        okLp.gravity = Gravity.END;
        okLp.topMargin = dp(activity, 10);
        bubble.addView(ok, okLp);
        int bubbleW = Math.min(dp(activity, 260), activity.getResources().getDisplayMetrics().widthPixels - dp(activity, 32));
        root.addView(bubble, new FrameLayout.LayoutParams(bubbleW, ViewGroup.LayoutParams.WRAP_CONTENT));

        root.setOnTouchListener((v, e) -> {
            if (e.getActionMasked() != MotionEvent.ACTION_UP) return true;
            dialog.dismiss();
            // A tap on the button itself opens the menu, as it would.
            if (hole.contains(e.getX(), e.getY())) SettingsMenu.show(activity, button);
            return true;
        });

        dialog.setContentView(app.southstar21.extension.shared.settings.Dims.inMenuDirection(root));
        Window window = dialog.getWindow();
        if (window != null) {
            window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            window.setStatusBarColor(Color.TRANSPARENT);
            window.setNavigationBarColor(Color.TRANSPARENT);
            window.setWindowAnimations(0);
        }
        root.setAlpha(0f);
        BottomSheet.dismissWithActivity(activity, dialog);
        dialog.show();
        root.post(() -> {
            // Lines the picture up with the screen, wherever this window starts on it.
            int[] rootAt = new int[2], decorAt = new int[2], at = new int[2];
            root.getLocationOnScreen(rootAt);
            activity.getWindow().getDecorView().getLocationOnScreen(decorAt);
            button.getLocationOnScreen(at);
            float dx = decorAt[0] - rootAt[0], dy = decorAt[1] - rootAt[1];
            blurred.setTranslationX(dx);
            blurred.setTranslationY(dy);
            float cx = at[0] - rootAt[0] + button.getWidth() / 2f, cy = at[1] - rootAt[1] + button.getHeight() / 2f;
            hole.place(cx, cy, dp(activity, 30), dx, dy);
            pulse.place(cx, cy, dp(activity, 30));
            float bx = Math.max(dp(activity, 16), Math.min(root.getWidth() - bubbleW - dp(activity, 16), cx - bubbleW * 0.62f));
            bubble.setTranslationX(bx);
            bubble.setTranslationY(cy + dp(activity, 46));
            bubble.setPivotX(cx - bx);
            bubble.setPivotY(0);
            bubble.setScaleX(0.94f);
            bubble.setScaleY(0.94f);
            bubble.setAlpha(0f);
            root.animate().alpha(1f).setDuration(240).start();
            bubble.animate().alpha(1f).scaleX(1f).scaleY(1f).setStartDelay(120).setDuration(380).setInterpolator(Motion.SPRING).start();
        });
    }

    /** The dim over the blurred picture, with a clear circle of the sharp one and its ring. */
    private static final class Hole extends View {
        private final Bitmap shot;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path circle = new Path();
        private final float d;
        private float cx = -1000, cy = -1000, r, dx, dy;

        Hole(Activity activity, Bitmap shot) {
            super(activity);
            this.shot = shot;
            d = activity.getResources().getDisplayMetrics().density;
        }

        void place(float cx, float cy, float r, float dx, float dy) {
            this.cx = cx;
            this.cy = cy;
            this.r = r;
            this.dx = dx;
            this.dy = dy;
            invalidate();
        }

        boolean contains(float x, float y) {
            float ax = x - cx, ay = y - cy;
            return ax * ax + ay * ay <= r * r;
        }

        @Override
        protected void onDraw(Canvas canvas) {
            circle.reset();
            circle.addCircle(cx, cy, r, Path.Direction.CW);
            // The dim everywhere but the circle.
            canvas.save();
            canvas.clipOutPath(circle);
            canvas.drawColor(0x61000000);
            canvas.restore();
            // The button as it is, sharp, in the circle.
            canvas.save();
            canvas.clipPath(circle);
            canvas.drawBitmap(shot, dx, dy, null);
            canvas.restore();
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(3 * d);
            paint.setColor(Color.WHITE);
            canvas.drawCircle(cx, cy, r, paint);
        }
    }

    /** The ring pulsing out of the spotlight's circle, in a small view of its own (see Hole). */
    private static final class Pulse extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final float d;
        private final long start = System.nanoTime();
        private float r;

        Pulse(Activity activity) {
            super(activity);
            d = activity.getResources().getDisplayMetrics().density;
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(3 * d);
            paint.setColor(Color.WHITE);
        }

        /** Centers it on ({@code cx}, {@code cy}), with room for the ring at its widest and its stroke. */
        void place(float cx, float cy, float r) {
            this.r = r;
            int size = (int) Math.ceil(2 * (r + 14 * d + 3 * d));
            ViewGroup.LayoutParams lp = getLayoutParams();
            lp.width = lp.height = size;
            setLayoutParams(lp);
            setTranslationX(cx - size / 2f);
            setTranslationY(cy - size / 2f);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            if (r <= 0f) return;
            float t = ((System.nanoTime() - start) / 1e6f % 1600f) / 1600f;
            paint.setAlpha(Math.round(230 * (1 - t)));
            canvas.drawCircle(getWidth() / 2f, getHeight() / 2f, r + 14 * d * t, paint);
            postInvalidateOnAnimation();
        }
    }

    // endregion

    // region Banner

    /** Slides down from the top with what changed; swipe it up or tap the X to close it. */
    static void showBanner(Activity activity, List<Changelog.Section> changes) {
        app.southstar21.extension.instagram.settings.MenuLanguage.apply(activity);
        if (!(activity.getWindow().getDecorView() instanceof ViewGroup)) return;
        ViewGroup decor = (ViewGroup) activity.getWindow().getDecorView();
        Fluid.Palette p = Fluid.Palette.of(activity);
        int count = 0;
        for (Changelog.Section s : changes) count += s.items.size();

        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setClickable(true);
        card.setBackground(Fluid.card(activity, p, 28));
        card.setElevation(dp(activity, 14));
        card.setPaddingRelative(dp(activity, 16), dp(activity, 14), dp(activity, 14), dp(activity, 8));

        LinearLayout head = new LinearLayout(activity);
        head.setGravity(Gravity.CENTER_VERTICAL);
        TextView tile = Fluid.text(activity, "21", 15, Color.WHITE, Fluid.BOLD);
        tile.setGravity(Gravity.CENTER);
        tile.setBackground(round(p.accent, dp(activity, 12)));
        head.addView(tile, new LinearLayout.LayoutParams(dp(activity, 40), dp(activity, 40)));
        LinearLayout names = new LinearLayout(activity);
        names.setOrientation(LinearLayout.VERTICAL);
        names.setPaddingRelative(dp(activity, 12), 0, dp(activity, 8), 0);
        TextView updated = Fluid.text(activity, Tr.f("Updated to v%s", Changelog.installed()), 16, p.text, Fluid.BOLD);
        updated.setSingleLine(true);
        updated.setEllipsize(TextUtils.TruncateAt.END);
        names.addView(updated);
        TextView sub = Fluid.text(activity, Tr.n(count, "southstar21 Patches, 1 change", "southstar21 Patches, %s changes"), 13,
                p.sub, Typeface.DEFAULT);
        sub.setPadding(0, dp(activity, 3), 0, 0);
        names.addView(sub);
        head.addView(names, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        // The kit's line X, not a font's character.
        FrameLayout close = new FrameLayout(activity);
        ImageView closeX = new ImageView(activity);
        closeX.setImageDrawable(PatchIcons.line("close", p.sub, activity.getResources().getDisplayMetrics().density, 16));
        close.addView(closeX, new FrameLayout.LayoutParams(dp(activity, 16), dp(activity, 16), Gravity.CENTER));
        close.setBackground(Fluid.pill(p.idle));
        close.setContentDescription(Tr.t("Close"));
        close.setClickable(true);
        head.addView(close, new LinearLayout.LayoutParams(dp(activity, 32), dp(activity, 32)));
        Fluid.reach(close);
        card.addView(head);

        LinearLayout list = new LinearLayout(activity);
        list.setOrientation(LinearLayout.VERTICAL);
        list.setPaddingRelative(0, dp(activity, 4), dp(activity, 2), 0);
        for (Changelog.Section s : changes) {
            list.addView(kindLabel(activity, p, s.kind));
            for (String item : s.items) list.addView(item(activity, p, item));
        }
        TextView all = Fluid.text(activity, "Full changelog", 15, p.accentInk, Fluid.BOLD);
        all.setGravity(Gravity.CENTER);
        all.setBackground(Fluid.pill(p.dark ? SystemColors.TRACK_DARK : SystemColors.TRACK_LIGHT));
        all.setClickable(true);
        Fluid.press(all, 0.97f, 0.94f);
        LinearLayout.LayoutParams allLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(activity, 44));
        allLp.topMargin = dp(activity, 14);
        allLp.bottomMargin = dp(activity, 4);
        list.addView(all, allLp);
        ScrollView scroll = new ScrollView(activity);
        scroll.setVerticalScrollBarEnabled(false);
        scroll.setOverScrollMode(View.OVER_SCROLL_NEVER);
        // Lines scrolling under the header fade out rather than being cut.
        scroll.setVerticalFadingEdgeEnabled(true);
        scroll.setFadingEdgeLength(dp(activity, 18));
        scroll.addView(list);
        int maxList = Math.round(activity.getResources().getDisplayMetrics().heightPixels * 0.42f);
        card.addView(scroll, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        scroll.post(() -> {
            if (scroll.getHeight() > maxList) {
                scroll.getLayoutParams().height = maxList;
                scroll.requestLayout();
            }
        });
        View handle = new View(activity);
        handle.setBackground(Fluid.pill(p.off));
        LinearLayout.LayoutParams handleLp = new LinearLayout.LayoutParams(dp(activity, 36), dp(activity, 5));
        handleLp.gravity = Gravity.CENTER_HORIZONTAL;
        handleLp.topMargin = dp(activity, 8);
        card.addView(handle, handleLp);

        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP);
        lp.leftMargin = lp.rightMargin = dp(activity, 8);
        int top = 0;
        if (decor.getRootWindowInsets() != null) {
            top = decor.getRootWindowInsets().getSystemWindowInsetTop();
        }
        lp.topMargin = top + dp(activity, 6);
        decor.addView(card, lp);

        Handler handler = new Handler(Looper.getMainLooper());
        boolean[] gone = {false};
        // Up and out of sight, its shadow too.
        float away = dp(activity, 24);
        Runnable dismiss = () -> {
            if (gone[0]) return;
            gone[0] = true;
            handler.removeCallbacksAndMessages(null);
            card.animate().translationY(-card.getHeight() - lp.topMargin - away).setDuration(280)
                    .setInterpolator(Motion.EASE).withEndAction(() -> decor.removeView(card)).start();
        };
        close.setOnClickListener(v -> dismiss.run());
        all.setOnClickListener(v -> {
            dismiss.run();
            SettingsMenu.showChangelog(activity);
        });
        // Closes by itself after a while, unless it's being read (touched or scrolled).
        handler.postDelayed(dismiss, readingTime(activity, 15_000));
        scroll.setOnScrollChangeListener((v, x, y, oldX, oldY) -> handler.removeCallbacksAndMessages(null));

        // Swipe up to close: the card follows the finger up, and eases back if let go early.
        float[] downY = {0};
        boolean[] dragging = {false};
        View.OnTouchListener swipe = (v, e) -> {
            handler.removeCallbacksAndMessages(null);
            switch (e.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    downY[0] = e.getRawY();
                    dragging[0] = false;
                    if (v == close) close.animate().scaleX(0.92f).scaleY(0.92f).setDuration(Motion.FAST).start();
                    return v == card;
                case MotionEvent.ACTION_MOVE: {
                    float dy = e.getRawY() - downY[0];
                    if (!dragging[0] && dy < -dp(activity, 8)) dragging[0] = true;
                    if (dragging[0]) {
                        card.setTranslationY(Math.min(0, dy));
                        return true;
                    }
                    return v == card;
                }
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    if (v == close) close.animate().scaleX(1f).scaleY(1f).setDuration(Motion.STANDARD).setInterpolator(Motion.EASE).start();
                    if (dragging[0]) {
                        if (card.getTranslationY() < -dp(activity, 40)) dismiss.run();
                        else card.animate().translationY(0).setDuration(Motion.STANDARD).setInterpolator(Motion.SPRING).start();
                        dragging[0] = false;
                        return true;
                    }
                    return v == card;
                default:
                    return false;
            }
        };
        card.setOnTouchListener(swipe);
        head.setOnTouchListener(swipe);
        close.setOnTouchListener(swipe);

        card.setTranslationY(-dp(activity, 200));
        card.setAlpha(0f);
        card.post(() -> {
            card.setTranslationY(-card.getHeight() - lp.topMargin - away);
            card.setAlpha(1f);
            card.animate().translationY(0).setDuration(520).setInterpolator(Motion.SPRING).start();
        });
    }

    /** "New", "Improved" or "Fixed", small and in its color, over a kind's changes. */
    static TextView kindLabel(Activity activity, Fluid.Palette p, String kind) {
        TextView label = Fluid.text(activity, Changelog.label(kind), 13, kindColor(kind, p.dark), Fluid.BOLD);
        label.setPadding(0, dp(activity, 14), 0, dp(activity, 3));
        return label;
    }

    /** One change: a small grey dot, then what changed. */
    static View item(Activity activity, Fluid.Palette p, String text) {
        LinearLayout row = new LinearLayout(activity);
        row.setPadding(0, dp(activity, 4), 0, dp(activity, 4));
        View dot = new View(activity);
        dot.setBackground(Fluid.pill(p.dark ? SystemColors.CHEVRON_ON_DARK : p.off));
        LinearLayout.LayoutParams dotLp = new LinearLayout.LayoutParams(dp(activity, 6), dp(activity, 6));
        dotLp.topMargin = dp(activity, 7);
        dotLp.setMarginEnd(dp(activity, 10));
        row.addView(dot, dotLp);
        TextView words = Fluid.text(activity, text, 14, p.text, Typeface.DEFAULT);
        words.setLineSpacing(0f, 1.25f);
        row.addView(words, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        return row;
    }

    /**
     * A version's card for the changelog page: its name, an Installed badge on the one that's
     * installed, its date, then its changes by kind. The card's margins are left to the page.
     */
    public static LinearLayout releaseCard(Activity activity, Fluid.Palette p, Changelog.Version version) {
        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(Fluid.card(activity, p, 24));
        card.setPadding(dp(activity, 20), dp(activity, 16), dp(activity, 20), dp(activity, 12));
        LinearLayout head = new LinearLayout(activity);
        head.setGravity(Gravity.CENTER_VERTICAL);
        head.addView(Fluid.text(activity, "v" + version.name, 18, p.text, Fluid.BOLD),
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        if (version.name.equals(Changelog.installed())) {
            TextView badge = Fluid.text(activity, "Installed", 12, p.accentInk, Fluid.BOLD);
            badge.setBackground(Fluid.pill((p.accent & 0x00FFFFFF) | (p.dark ? 0x33000000 : 0x1F000000)));
            badge.setPadding(dp(activity, 9), dp(activity, 4), dp(activity, 9), dp(activity, 4));
            head.addView(badge);
        }
        card.addView(head);
        TextView date = Fluid.text(activity, longDate(version.date), 12, p.sub, Typeface.DEFAULT);
        date.setPadding(0, dp(activity, 4), 0, 0);
        card.addView(date);
        // New, Improved, Fixed: the order the banner uses, whatever the release notes list first.
        for (String kind : new String[] {Changelog.NEW, Changelog.BETTER, Changelog.FIX}) {
            for (Changelog.Section section : version.sections) {
                boolean other = !Changelog.NEW.equals(section.kind) && !Changelog.FIX.equals(section.kind);
                if (!kind.equals(section.kind) && !(other && Changelog.BETTER.equals(kind))) continue;
                card.addView(kindLabel(activity, p, section.kind));
                for (String item : section.items) card.addView(item(activity, p, item));
            }
        }
        return card;
    }

    private static int kindColor(String kind, boolean dark) {
        if (Changelog.NEW.equals(kind)) return dark ? SystemColors.GREEN : 0xFF218739;
        if (Changelog.FIX.equals(kind)) return dark ? 0xFFFF6961 : 0xFFD92D20;
        return dark ? 0xFF9BA3F5 : ACCENT;
    }

    // endregion

    /** A version's date as "4 Dec 2026", the way dates read across the menu, or as written if it won't parse. */
    static String longDate(String date) {
        if (TextUtils.isEmpty(date)) return "";
        try {
            java.text.SimpleDateFormat in = new java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US);
            return new java.text.SimpleDateFormat("d MMM yyyy", Tr.locale()).format(in.parse(date));
        } catch (Exception e) {
            return date;
        }
    }
}
