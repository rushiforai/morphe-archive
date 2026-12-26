package app.jumpjump.extension;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ShortcutInfo;
import android.content.pm.ShortcutManager;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.Icon;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.util.TypedValue;
import android.view.ActionMode;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.Menu;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.view.PixelCopy;
import android.view.SearchEvent;
import android.view.SurfaceView;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityEvent;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.util.Arrays;
import java.util.Locale;

@SuppressWarnings("unused")
public final class ModChangelogSplash {

    public static final String REPO_URL = "https://github.com/NaxonM/morphe-jumpjump-patches";
    public static final String ACTION_SHOW_MOD_INFO = "app.jumpjump.action.SHOW_MOD_INFO";
    private static final String PREFS_NAME = "morphe_mod_splash";
    private static final String KEY_HIDE = "hide_splash_v365";
    private static final String BADGE_TAG = "jj_mod_badge_overlay";

    // JumpJump-native centered modal palette
    private static final int COL_SCRIM = 0xCC06080D;
    private static final int COL_DIALOG_BG = 0xFF14161D;
    private static final int COL_DIALOG_BORDER = 0xFF242834;
    private static final int COL_DIVIDER = 0xFF1E222D;
    private static final int COL_SURFACE_ALT = 0xFF1C202B;
    private static final int COL_BORDER = 0xFF2B3140;
    private static final int COL_PILL_BG = 0xE6131824;
    private static final int COL_PILL_BORDER = 0xFF2A354D;

    private static final int COL_TEXT_PRIMARY = 0xFFF4F6FA;
    private static final int COL_TEXT_SECONDARY = 0xFF939CAE;
    private static final int COL_TEXT_MUTED = 0xFF6B7385;

    private static final int COL_BRAND = 0xFF4F7CFF;
    private static final int COL_CYAN = 0xFF22D3EE;
    private static final int COL_UPDATE_BG = 0xFF102A1E;
    private static final int COL_UPDATE_BORDER = 0xFF22C55E;
    private static final int COL_UPDATE_TEXT = 0xFF4ADE80;
    private static final int COL_TOGGLE_ON_BG = 0xFF1A2D50;
    private static final int COL_TOGGLE_ON_BORDER = 0xFF4F7CFF;
    private static final int COL_TOGGLE_OFF_BG = 0xFF1D212C;
    private static final int COL_TOGGLE_OFF_BORDER = 0xFF2D3343;

    private static volatile boolean shownInProcess = false;
    private static WeakReference<Dialog> activeDialogRef = null;
    private static WeakReference<View> badgePillRef = null;
    private static WeakReference<GradientDrawable> badgePillBgRef = null;
    private static WeakReference<View> badgeDotRef = null;
    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());
    private static Runnable pendingCheckRunnable = null;
    private static Boolean lastOnHome = null;

    private ModChangelogSplash() {
    }

    public static void showIfNeeded(final Activity activity) {
        if (activity == null) {
            return;
        }
        try {
            registerShortcuts(activity);
            if (isShowInfoIntent(activity.getIntent())) {
                attachBadgeOverlay(activity, true);
                shownInProcess = true;
                postDialog(activity, true);
                return;
            }
            if (shownInProcess) {
                attachBadgeOverlay(activity, false);
                return;
            }
            final SharedPreferences prefs = activity.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
            if (prefs.getBoolean(KEY_HIDE, false)) {
                attachBadgeOverlay(activity, false);
                PatchUpdateChecker.checkAndPromptOnLaunch(activity);
                return;
            }
            attachBadgeOverlay(activity, true);
            shownInProcess = true;
            postDialog(activity, false);
        } catch (Throwable t) {
            Log.e("JJ_SPLASH", "showIfNeeded error", t);
        }
    }

    public static void handleNewIntent(final Activity activity, final Intent intent) {
        if (activity == null || !isShowInfoIntent(intent)) {
            return;
        }
        try {
            shownInProcess = true;
            postDialog(activity, true);
        } catch (Throwable t) {
            Log.e("JJ_SPLASH", "handleNewIntent error", t);
        }
    }

    private static boolean isShowInfoIntent(Intent intent) {
        return intent != null && ACTION_SHOW_MOD_INFO.equals(intent.getAction());
    }

    private static void attachBadgeOverlay(final Activity activity, final boolean willShowDialog) {
        final Window window = activity.getWindow();
        if (window == null) {
            return;
        }
        installWindowObserver(activity, window);
        View decor = window.getDecorView();
        if (decor == null) {
            return;
        }
        decor.post(new Runnable() {
            @Override
            public void run() {
                try {
                    if (activity.isFinishing() || activity.isDestroyed()) {
                        return;
                    }
                    ViewGroup content = activity.findViewById(android.R.id.content);
                    if (content == null || content.findViewWithTag(BADGE_TAG) != null) {
                        return;
                    }

                    LinearLayout pill = new LinearLayout(activity);
                    pill.setTag(BADGE_TAG);
                    pill.setOrientation(LinearLayout.HORIZONTAL);
                    pill.setGravity(Gravity.CENTER_VERTICAL);
                    pill.setContentDescription("Mod Info & Updates");
                    pill.setClickable(true);
                    pill.setFocusable(true);
                    pill.setVisibility(View.GONE);
                    pill.setAlpha(0f);
                    pill.setPadding(dp(activity, 10), dp(activity, 4), dp(activity, 9), dp(activity, 4));
                    GradientDrawable pillBg = new GradientDrawable();
                    pillBg.setColor(COL_PILL_BG);
                    pillBg.setCornerRadius(dp(activity, 999));
                    pillBg.setStroke(dp(activity, 1), COL_PILL_BORDER);
                    pill.setBackground(pillBg);

                    TextView label = new TextView(activity);
                    label.setText("MOD");
                    label.setTextColor(COL_TEXT_PRIMARY);
                    label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10f);
                    label.setTypeface(Typeface.DEFAULT_BOLD);
                    label.setLetterSpacing(0.08f);
                    pill.addView(label);

                    View dot = new View(activity);
                    GradientDrawable dotBg = new GradientDrawable();
                    dotBg.setShape(GradientDrawable.OVAL);
                    dotBg.setColor(COL_CYAN);
                    dot.setBackground(dotBg);
                    LinearLayout.LayoutParams dotLp = new LinearLayout.LayoutParams(dp(activity, 6), dp(activity, 6));
                    dotLp.leftMargin = dp(activity, 6);
                    pill.addView(dot, dotLp);

                    badgePillRef = new WeakReference<View>(pill);
                    badgePillBgRef = new WeakReference<GradientDrawable>(pillBg);
                    badgeDotRef = new WeakReference<View>(dot);

                    pill.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            postDialog(activity, true);
                        }
                    });

                    int statusH = sysDimen(activity, "status_bar_height", 28);
                    FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                            ViewGroup.LayoutParams.WRAP_CONTENT, dp(activity, 27), Gravity.TOP | Gravity.END);
                    lp.topMargin = statusH + dp(activity, 28);
                    lp.rightMargin = dp(activity, 56);
                    content.addView(pill, lp);
                    pill.bringToFront();

                    if (!willShowDialog) {
                        PatchUpdateChecker.checkInBackground(activity, false, new PatchUpdateChecker.Callback() {
                            @Override
                            public void onResult(boolean hasUpdate, String latestVersion, String releaseUrl, String statusKey) {
                                updatePillIndicator(activity, hasUpdate);
                            }
                        });
                    }

                    scheduleHomeCheck(activity, 900L);
                    scheduleHomeCheck(activity, 2400L);
                    Log.i("JJ_SPLASH", "Attached Home-only MOD pill");
                } catch (Throwable t) {
                    Log.e("JJ_SPLASH", "attachBadgeOverlay error", t);
                }
            }
        });
    }

    private static void installWindowObserver(final Activity activity, final Window window) {
        final Window.Callback orig = window.getCallback();
        if (orig instanceof HomeCheckCallback) {
            return;
        }
        window.setCallback(new HomeCheckCallback(orig, activity));
    }

    private static void scheduleHomeCheck(final Activity activity, long delayMs) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            setBadgePillVisible(true);
            return;
        }
        if (pendingCheckRunnable != null) {
            MAIN_HANDLER.removeCallbacks(pendingCheckRunnable);
        }
        pendingCheckRunnable = new Runnable() {
            @Override
            public void run() {
                checkIfOnHomeScreen(activity);
            }
        };
        MAIN_HANDLER.postDelayed(pendingCheckRunnable, delayMs);
    }

    private static void checkIfOnHomeScreen(final Activity activity) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            return;
        }
        try {
            if (activity.isFinishing() || activity.isDestroyed()) {
                return;
            }
            if (activeDialogRef != null) {
                Dialog d = activeDialogRef.get();
                if (d != null && d.isShowing()) {
                    return;
                }
            }
            Window window = activity.getWindow();
            if (window == null) {
                return;
            }
            View decor = window.getDecorView();
            if (decor == null || decor.getWidth() <= 0 || decor.getHeight() <= 0) {
                return;
            }
            SurfaceView sv = findSurfaceView(decor);
            int w = (sv != null && sv.getWidth() > 0) ? sv.getWidth() : decor.getWidth();
            int h = (sv != null && sv.getHeight() > 0) ? sv.getHeight() : decor.getHeight();
            Rect src = new Rect(
                    (int) (w * 0.20f),
                    (int) (h * 0.12f),
                    (int) (w * 0.80f),
                    (int) (h * 0.29f)
            );
            final Bitmap bmp = Bitmap.createBitmap(96, 64, Bitmap.Config.ARGB_8888);
            PixelCopy.OnPixelCopyFinishedListener listener = new PixelCopy.OnPixelCopyFinishedListener() {
                @Override
                public void onPixelCopyFinished(int copyResult) {
                    try {
                        if (copyResult != PixelCopy.SUCCESS) {
                            return;
                        }
                        int upperDark = 0, upperTotal = 0;
                        int logoBlue = 0, logoTotal = 0;
                        int lowerDark = 0, lowerTotal = 0;
                        int[] pixels = new int[96 * 64];
                        bmp.getPixels(pixels, 0, 96, 0, 0, 96, 64);

                        for (int y = 0; y < 64; y++) {
                            int rowOff = y * 96;
                            for (int x = 0; x < 96; x++) {
                                int c = pixels[rowOff + x];
                                int r = (c >> 16) & 0xFF;
                                int g = (c >> 8) & 0xFF;
                                int b = c & 0xFF;
                                boolean isDark = r < 42 && g < 42 && b < 48;
                                boolean isJumpBlue = b >= 165 && (b - r) >= 65 && g >= 90 && r <= 145;
                                if (y < 14) {
                                    upperTotal++;
                                    if (isDark) upperDark++;
                                } else if (y >= 18 && y < 46) {
                                    logoTotal++;
                                    if (isJumpBlue) logoBlue++;
                                } else if (y >= 50) {
                                    lowerTotal++;
                                    if (isDark) lowerDark++;
                                }
                            }
                        }

                        float uRatio = upperTotal > 0 ? (float) upperDark / upperTotal : 0f;
                        float lRatio = logoTotal > 0 ? (float) logoBlue / logoTotal : 0f;
                        float dRatio = lowerTotal > 0 ? (float) lowerDark / lowerTotal : 0f;
                        boolean onHome = uRatio >= 0.60f && lRatio >= 0.08f && lRatio <= 0.65f && dRatio >= 0.80f;

                        if (lastOnHome == null || lastOnHome != onHome) {
                            lastOnHome = onHome;
                            Log.i("JJ_SPLASH", "Home check: onHome=" + onHome
                                    + " upperDark=" + uRatio + " logoBlue=" + lRatio + " lowerDark=" + dRatio);
                        }
                        setBadgePillVisible(onHome);
                    } finally {
                        bmp.recycle();
                    }
                }
            };
            if (sv != null && sv.getHolder() != null && sv.getHolder().getSurface() != null
                    && sv.getHolder().getSurface().isValid()) {
                PixelCopy.request(sv, src, bmp, listener, MAIN_HANDLER);
            } else {
                PixelCopy.request(window, src, bmp, listener, MAIN_HANDLER);
            }
        } catch (Throwable t) {
            Log.e("JJ_SPLASH", "checkIfOnHomeScreen error", t);
        }
    }

    private static SurfaceView findSurfaceView(View root) {
        if (root instanceof SurfaceView) {
            return (SurfaceView) root;
        }
        if (root instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) root;
            for (int i = 0; i < vg.getChildCount(); i++) {
                SurfaceView found = findSurfaceView(vg.getChildAt(i));
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    private static void setBadgePillVisible(final boolean visible) {
        if (badgePillRef == null) {
            return;
        }
        final View pill = badgePillRef.get();
        if (pill == null) {
            return;
        }
        if (visible) {
            if (pill.getVisibility() != View.VISIBLE) {
                pill.setAlpha(0f);
                pill.setVisibility(View.VISIBLE);
                pill.animate().alpha(1f).setDuration(160L).start();
            }
        } else {
            if (pill.getVisibility() == View.VISIBLE) {
                pill.animate().alpha(0f).setDuration(120L).withEndAction(new Runnable() {
                    @Override
                    public void run() {
                        pill.setVisibility(View.GONE);
                    }
                }).start();
            }
        }
    }

    private static void updatePillIndicator(Context ctx, boolean hasUpdate) {
        if (badgeDotRef != null) {
            View dot = badgeDotRef.get();
            if (dot != null) {
                GradientDrawable bg = new GradientDrawable();
                bg.setShape(GradientDrawable.OVAL);
                bg.setColor(hasUpdate ? COL_UPDATE_BORDER : COL_CYAN);
                dot.setBackground(bg);
            }
        }
        if (badgePillBgRef != null) {
            GradientDrawable pillBg = badgePillBgRef.get();
            if (pillBg != null) {
                pillBg.setColor(hasUpdate ? COL_UPDATE_BG : COL_PILL_BG);
                pillBg.setStroke(dp(ctx, 1), hasUpdate ? COL_UPDATE_BORDER : COL_PILL_BORDER);
            }
        }
    }

    private static final class HomeCheckCallback implements Window.Callback {
        private final Window.Callback wrapped;
        private final WeakReference<Activity> activityRef;

        HomeCheckCallback(Window.Callback wrapped, Activity activity) {
            this.wrapped = wrapped;
            this.activityRef = new WeakReference<Activity>(activity);
        }

        private void triggerCheck(long delayMs) {
            Activity a = activityRef.get();
            if (a != null) {
                scheduleHomeCheck(a, delayMs);
            }
        }

        @Override
        public boolean dispatchKeyEvent(KeyEvent event) {
            boolean res = wrapped != null && wrapped.dispatchKeyEvent(event);
            if (event != null && event.getAction() == KeyEvent.ACTION_UP
                    && event.getKeyCode() == KeyEvent.KEYCODE_BACK) {
                triggerCheck(350L);
            }
            return res;
        }

        @Override
        public boolean dispatchTouchEvent(MotionEvent event) {
            boolean res = wrapped != null && wrapped.dispatchTouchEvent(event);
            if (event != null && event.getActionMasked() == MotionEvent.ACTION_UP) {
                triggerCheck(320L);
            }
            return res;
        }

        @Override public boolean dispatchKeyShortcutEvent(KeyEvent event) { return wrapped != null && wrapped.dispatchKeyShortcutEvent(event); }
        @Override public boolean dispatchTrackballEvent(MotionEvent event) { return wrapped != null && wrapped.dispatchTrackballEvent(event); }
        @Override public boolean dispatchGenericMotionEvent(MotionEvent event) { return wrapped != null && wrapped.dispatchGenericMotionEvent(event); }
        @Override public boolean dispatchPopulateAccessibilityEvent(AccessibilityEvent event) { return wrapped != null && wrapped.dispatchPopulateAccessibilityEvent(event); }
        @Override public View onCreatePanelView(int featureId) { return wrapped != null ? wrapped.onCreatePanelView(featureId) : null; }
        @Override public boolean onCreatePanelMenu(int featureId, Menu menu) { return wrapped != null && wrapped.onCreatePanelMenu(featureId, menu); }
        @Override public boolean onPreparePanel(int featureId, View view, Menu menu) { return wrapped != null && wrapped.onPreparePanel(featureId, view, menu); }
        @Override public boolean onMenuOpened(int featureId, Menu menu) { return wrapped != null && wrapped.onMenuOpened(featureId, menu); }
        @Override public boolean onMenuItemSelected(int featureId, MenuItem item) { return wrapped != null && wrapped.onMenuItemSelected(featureId, item); }
        @Override public void onWindowAttributesChanged(WindowManager.LayoutParams attrs) { if (wrapped != null) wrapped.onWindowAttributesChanged(attrs); }
        @Override public void onContentChanged() { if (wrapped != null) wrapped.onContentChanged(); }
        @Override
        public void onWindowFocusChanged(boolean hasFocus) {
            if (wrapped != null) wrapped.onWindowFocusChanged(hasFocus);
            if (hasFocus) {
                triggerCheck(300L);
            }
        }
        @Override public void onAttachedToWindow() { if (wrapped != null) wrapped.onAttachedToWindow(); }
        @Override public void onDetachedFromWindow() { if (wrapped != null) wrapped.onDetachedFromWindow(); }
        @Override public void onPanelClosed(int featureId, Menu menu) { if (wrapped != null) wrapped.onPanelClosed(featureId, menu); }
        @Override public boolean onSearchRequested() { return wrapped != null && wrapped.onSearchRequested(); }
        @Override public boolean onSearchRequested(SearchEvent searchEvent) { return wrapped != null && wrapped.onSearchRequested(searchEvent); }
        @Override public ActionMode onWindowStartingActionMode(ActionMode.Callback callback) { return wrapped != null ? wrapped.onWindowStartingActionMode(callback) : null; }
        @Override public ActionMode onWindowStartingActionMode(ActionMode.Callback callback, int type) { return wrapped != null ? wrapped.onWindowStartingActionMode(callback, type) : null; }
        @Override public void onActionModeStarted(ActionMode mode) { if (wrapped != null) wrapped.onActionModeStarted(mode); }
        @Override public void onActionModeFinished(ActionMode mode) { if (wrapped != null) wrapped.onActionModeFinished(mode); }
    }

    private static void postDialog(final Activity activity, final boolean forced) {
        final SharedPreferences prefs = activity.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        Window window = activity.getWindow();
        if (window == null) {
            return;
        }
        View decor = window.getDecorView();
        if (decor == null) {
            return;
        }
        decor.postDelayed(new Runnable() {
            @Override
            public void run() {
                try {
                    if (activity.isFinishing() || activity.isDestroyed()) {
                        return;
                    }
                    showDialog(activity, prefs, forced);
                } catch (Throwable t) {
                    Log.e("JJ_SPLASH", "Failed to show centered Mod Info dialog", t);
                }
            }
        }, forced ? 80L : 280L);
    }

    private static void registerShortcuts(Activity activity) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.N_MR1) {
            return;
        }
        try {
            ShortcutManager sm = activity.getSystemService(ShortcutManager.class);
            if (sm == null) {
                return;
            }
            String lang = currentLang(activity);
            boolean isFa = "fa".equals(lang);
            boolean isAr = "ar".equals(lang);

            Intent infoIntent = new Intent(activity, activity.getClass());
            infoIntent.setAction(ACTION_SHOW_MOD_INFO);
            infoIntent.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP | Intent.FLAG_ACTIVITY_CLEAR_TOP);
            ShortcutInfo infoShortcut = new ShortcutInfo.Builder(activity, "mod_info")
                    .setShortLabel(isFa ? "اطلاعات مود" : (isAr ? "معلومات المعدّل" : "Mod Info"))
                    .setLongLabel(isFa ? "نمایش تغییرات و بررسی آپدیت" : (isAr ? "عرض التغييرات والتحديثات" : "View Changelog & Updates"))
                    .setIcon(Icon.createWithResource(activity, android.R.drawable.ic_menu_info_details))
                    .setIntent(infoIntent)
                    .build();

            Intent repoIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(REPO_URL));
            ShortcutInfo repoShortcut = new ShortcutInfo.Builder(activity, "patch_repo")
                    .setShortLabel(isFa ? "ریپوی پچ" : (isAr ? "مستودع الباتش" : "GitHub Repo"))
                    .setLongLabel(isFa ? "باز کردن ریپوی پچ در گیت‌هاب" : (isAr ? "فتح مستودع الباتش" : "Open Patch Repository"))
                    .setIcon(Icon.createWithResource(activity, android.R.drawable.ic_menu_compass))
                    .setIntent(repoIntent)
                    .build();

            sm.setDynamicShortcuts(Arrays.asList(infoShortcut, repoShortcut));
        } catch (Throwable t) {
            Log.e("JJ_SPLASH", "registerShortcuts error", t);
        }
    }

    private static String currentLang(Context ctx) {
        try {
            if (ctx != null && Build.VERSION.SDK_INT >= 33) {
                String appLang = Api33LocaleHelper.getAppLanguage(ctx);
                if (appLang != null) {
                    return appLang;
                }
            }
            if (ctx != null) {
                Locale loc = ctx.getResources().getConfiguration().getLocales().get(0);
                if (loc != null && loc.getLanguage() != null) {
                    return loc.getLanguage().toLowerCase(Locale.US);
                }
            }
        } catch (Throwable ignored) {
        }
        String lang = Locale.getDefault().getLanguage();
        return lang == null ? "en" : lang.toLowerCase(Locale.US);
    }

    private static final class Api33LocaleHelper {
        private Api33LocaleHelper() {
        }

        static String getAppLanguage(Context ctx) {
            android.app.LocaleManager lm = ctx.getSystemService(android.app.LocaleManager.class);
            if (lm != null && !lm.getApplicationLocales().isEmpty()) {
                Locale loc = lm.getApplicationLocales().get(0);
                if (loc != null && loc.getLanguage() != null) {
                    return loc.getLanguage().toLowerCase(Locale.US);
                }
            }
            return null;
        }
    }

    private static int sysDimen(Context ctx, String name, int fallbackDp) {
        int id = ctx.getResources().getIdentifier(name, "dimen", "android");
        if (id > 0) {
            return ctx.getResources().getDimensionPixelSize(id);
        }
        return dp(ctx, fallbackDp);
    }

    private static void showDialog(final Activity activity, final SharedPreferences prefs, boolean forced) {
        if (activeDialogRef != null) {
            Dialog existing = activeDialogRef.get();
            if (existing != null && existing.isShowing()) {
                return;
            }
        }
        final String lang = currentLang(activity);
        final boolean isRtl = "fa".equals(lang) || "ar".equals(lang);
        final LocalizedCopy copy = copyFor(lang);

        final Dialog dialog = new Dialog(activity);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setCancelable(true);
        dialog.setCanceledOnTouchOutside(true);

        // Full-screen dim scrim
        FrameLayout scrim = new FrameLayout(activity);
        scrim.setBackgroundColor(COL_SCRIM);
        scrim.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
            }
        });

        // Centered modal dialog (no fake drag handle, no nested boxes)
        LinearLayout modal = new LinearLayout(activity);
        modal.setOrientation(LinearLayout.VERTICAL);
        modal.setClickable(true);
        if (isRtl) {
            modal.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
            modal.setTextDirection(View.TEXT_DIRECTION_RTL);
        } else {
            modal.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
            modal.setTextDirection(View.TEXT_DIRECTION_LTR);
        }
        GradientDrawable modalBg = new GradientDrawable();
        modalBg.setColor(COL_DIALOG_BG);
        modalBg.setCornerRadius(dp(activity, 24));
        modalBg.setStroke(dp(activity, 1), COL_DIALOG_BORDER);
        modal.setBackground(modalBg);
        modal.setPadding(dp(activity, 20), dp(activity, 20), dp(activity, 20), dp(activity, 18));

        // Top row: brand accent dot + JumpJump + close button
        LinearLayout topRow = new LinearLayout(activity);
        topRow.setOrientation(LinearLayout.HORIZONTAL);
        topRow.setGravity(Gravity.CENTER_VERTICAL);

        View accentDot = new View(activity);
        GradientDrawable dotBg = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{COL_BRAND, COL_CYAN}
        );
        dotBg.setShape(GradientDrawable.OVAL);
        accentDot.setBackground(dotBg);
        LinearLayout.LayoutParams dotLp = new LinearLayout.LayoutParams(dp(activity, 10), dp(activity, 10));
        dotLp.setMarginEnd(dp(activity, 9));
        topRow.addView(accentDot, dotLp);

        TextView title = new TextView(activity);
        title.setText("JumpJump");
        title.setTextColor(COL_TEXT_PRIMARY);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 19);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setGravity(isRtl ? Gravity.RIGHT : Gravity.LEFT);
        topRow.addView(title, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView closeBtn = new TextView(activity);
        closeBtn.setText("\u2715");
        closeBtn.setTextColor(COL_TEXT_SECONDARY);
        closeBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        closeBtn.setGravity(Gravity.CENTER);
        closeBtn.setContentDescription("Close");
        GradientDrawable closeBg = new GradientDrawable();
        closeBg.setShape(GradientDrawable.OVAL);
        closeBg.setColor(COL_SURFACE_ALT);
        closeBtn.setBackground(closeBg);
        closeBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
            }
        });
        topRow.addView(closeBtn, new LinearLayout.LayoutParams(dp(activity, 30), dp(activity, 30)));
        modal.addView(topRow, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // Inline version + live update status line (tappable)
        final TextView statusLine = new TextView(activity);
        statusLine.setText(copy.metaBase + "  ·  " + copy.statusChecking);
        statusLine.setTextColor(COL_TEXT_MUTED);
        statusLine.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.2f);
        statusLine.setGravity(isRtl ? Gravity.RIGHT : Gravity.LEFT);
        LinearLayout.LayoutParams statusLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        statusLp.topMargin = dp(activity, 4);
        statusLp.bottomMargin = dp(activity, 14);
        modal.addView(statusLine, statusLp);

        final String[] updateUrlHolder = new String[]{REPO_URL + "/releases"};
        final boolean[] hasUpdateHolder = new boolean[]{false};
        final PatchUpdateChecker.Callback updateCb = new PatchUpdateChecker.Callback() {
            @Override
            public void onResult(boolean hasUpdate, String latestVersion, String releaseUrl, String statusKey) {
                updatePillIndicator(activity, hasUpdate);
                hasUpdateHolder[0] = hasUpdate;
                updateUrlHolder[0] = (releaseUrl != null && !releaseUrl.isEmpty()) ? releaseUrl : (REPO_URL + "/releases");
                if (hasUpdate) {
                    statusLine.setText(copy.metaBase + "  ·  " + copy.statusUpdate.replace("{v}", latestVersion));
                    statusLine.setTextColor(COL_UPDATE_TEXT);
                } else if ("up_to_date".equals(statusKey) || "no_release".equals(statusKey)) {
                    statusLine.setText(copy.metaBase + "  ·  " + copy.statusLatest);
                    statusLine.setTextColor(COL_TEXT_SECONDARY);
                } else {
                    statusLine.setText(copy.metaBase + "  ·  " + copy.statusRetry);
                    statusLine.setTextColor(COL_TEXT_MUTED);
                }
            }
        };
        statusLine.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (hasUpdateHolder[0]) {
                    PatchUpdateChecker.openMorpheOrReleases(activity, updateUrlHolder[0]);
                } else {
                    statusLine.setText(copy.metaBase + "  ·  " + copy.statusChecking);
                    PatchUpdateChecker.checkInBackground(activity, true, updateCb);
                }
            }
        });
        PatchUpdateChecker.checkInBackground(activity, forced, updateCb);

        // Top hairline divider
        modal.addView(buildDivider(activity));

        // 4 concise editorial rows (flat, spacious, no boxes-inside-boxes)
        for (int i = 0; i < copy.items.length; i++) {
            String[] item = copy.items[i];
            modal.addView(buildSummaryRow(activity, item[0], item[1], isRtl));
            modal.addView(buildDivider(activity));
        }

        // Quiet inline launch toggle
        final boolean[] showOnLaunchHolder = new boolean[]{!prefs.getBoolean(KEY_HIDE, false)};
        LinearLayout toggleRow = new LinearLayout(activity);
        toggleRow.setOrientation(LinearLayout.HORIZONTAL);
        toggleRow.setGravity(Gravity.CENTER_VERTICAL);
        toggleRow.setPadding(0, dp(activity, 12), 0, dp(activity, 14));

        TextView toggleLabel = new TextView(activity);
        toggleLabel.setText(copy.showOnLaunch);
        toggleLabel.setTextColor(COL_TEXT_SECONDARY);
        toggleLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        toggleLabel.setGravity(isRtl ? Gravity.RIGHT : Gravity.LEFT);
        toggleRow.addView(toggleLabel, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        final TextView toggleBadge = new TextView(activity);
        toggleBadge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        toggleBadge.setTypeface(Typeface.DEFAULT_BOLD);
        toggleBadge.setPadding(dp(activity, 10), dp(activity, 3), dp(activity, 10), dp(activity, 3));
        final GradientDrawable toggleBg = new GradientDrawable();
        toggleBg.setCornerRadius(dp(activity, 999));
        toggleBadge.setBackground(toggleBg);
        applyToggleStyle(activity, toggleBadge, toggleBg, showOnLaunchHolder[0], copy);
        LinearLayout.LayoutParams tbLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tbLp.setMarginStart(dp(activity, 10));
        toggleRow.addView(toggleBadge, tbLp);

        toggleRow.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showOnLaunchHolder[0] = !showOnLaunchHolder[0];
                applyToggleStyle(activity, toggleBadge, toggleBg, showOnLaunchHolder[0], copy);
            }
        });
        modal.addView(toggleRow, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // Footer actions: subtle GitHub link button + solid JumpJump-blue OK button
        LinearLayout actions = new LinearLayout(activity);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams actionsLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(activity, 44));

        Button repoBtn = new Button(activity);
        repoBtn.setText(copy.repoLabel);
        repoBtn.setTextColor(COL_TEXT_SECONDARY);
        repoBtn.setAllCaps(false);
        repoBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        repoBtn.setTypeface(Typeface.DEFAULT_BOLD);
        repoBtn.setStateListAnimator(null);
        repoBtn.setPadding(0, 0, 0, 0);
        GradientDrawable repoBg = new GradientDrawable();
        repoBg.setColor(COL_SURFACE_ALT);
        repoBg.setCornerRadius(dp(activity, 12));
        repoBg.setStroke(dp(activity, 1), COL_BORDER);
        repoBtn.setBackground(repoBg);
        repoBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    activity.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(REPO_URL)));
                } catch (Throwable t) {
                    Log.e("JJ_SPLASH", "Failed to open repo URL", t);
                }
            }
        });
        LinearLayout.LayoutParams repoLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 0.8f);
        repoLp.setMarginEnd(dp(activity, 10));
        actions.addView(repoBtn, repoLp);

        Button okBtn = new Button(activity);
        okBtn.setText(copy.okLabel);
        okBtn.setTextColor(Color.WHITE);
        okBtn.setAllCaps(false);
        okBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        okBtn.setTypeface(Typeface.DEFAULT_BOLD);
        okBtn.setStateListAnimator(null);
        okBtn.setPadding(0, 0, 0, 0);
        GradientDrawable okBg = new GradientDrawable();
        okBg.setColor(COL_BRAND);
        okBg.setCornerRadius(dp(activity, 12));
        okBtn.setBackground(okBg);
        okBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
            }
        });
        LinearLayout.LayoutParams okLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1.2f);
        actions.addView(okBtn, okLp);

        modal.addView(actions, actionsLp);

        int screenW = activity.getResources().getDisplayMetrics().widthPixels;
        int modalW = Math.min(screenW - dp(activity, 40), dp(activity, 360));
        FrameLayout.LayoutParams modalLp = new FrameLayout.LayoutParams(
                modalW, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER);
        scrim.addView(modal, modalLp);

        dialog.setOnDismissListener(new DialogInterface.OnDismissListener() {
            @Override
            public void onDismiss(DialogInterface d) {
                try {
                    prefs.edit().putBoolean(KEY_HIDE, !showOnLaunchHolder[0]).apply();
                } catch (Throwable ignored) {
                }
                if (activeDialogRef != null && activeDialogRef.get() == d) {
                    activeDialogRef = null;
                }
                scheduleHomeCheck(activity, 200L);
            }
        });

        dialog.setContentView(scrim);
        Window dw = dialog.getWindow();
        if (dw != null) {
            dw.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            dw.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
            dw.addFlags(WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN);
        }

        // Crisp centered scale + fade entrance
        modal.setScaleX(0.94f);
        modal.setScaleY(0.94f);
        modal.setAlpha(0f);
        activeDialogRef = new WeakReference<Dialog>(dialog);
        dialog.show();
        modal.animate().scaleX(1f).scaleY(1f).alpha(1f).setDuration(180L).start();
        Log.i("JJ_SPLASH", "Displayed centered Mod Info dialog for lang=" + lang + " forced=" + forced);
    }

    private static View buildDivider(Context ctx) {
        View div = new View(ctx);
        div.setBackgroundColor(COL_DIVIDER);
        div.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(ctx, 1)));
        return div;
    }

    private static View buildSummaryRow(Context ctx, String titleText, String detailText, boolean isRtl) {
        LinearLayout row = new LinearLayout(ctx);
        row.setOrientation(LinearLayout.VERTICAL);
        row.setPadding(0, dp(ctx, 11), 0, dp(ctx, 11));

        int align = isRtl ? Gravity.RIGHT : Gravity.LEFT;
        TextView t = new TextView(ctx);
        t.setText(titleText);
        t.setTextColor(COL_TEXT_PRIMARY);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setGravity(align);
        row.addView(t);

        TextView d = new TextView(ctx);
        d.setText(detailText);
        d.setTextColor(COL_TEXT_SECONDARY);
        d.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.8f);
        d.setLineSpacing(0f, 1.15f);
        d.setGravity(align);
        d.setPadding(0, dp(ctx, 2), 0, 0);
        row.addView(d);

        return row;
    }

    private static void applyToggleStyle(
            Context ctx, TextView badge, GradientDrawable bg, boolean enabled, LocalizedCopy copy
    ) {
        badge.setText(enabled ? copy.toggleOn : copy.toggleOff);
        badge.setTextColor(enabled ? COL_CYAN : COL_TEXT_MUTED);
        bg.setColor(enabled ? COL_TOGGLE_ON_BG : COL_TOGGLE_OFF_BG);
        bg.setStroke(dp(ctx, 1), enabled ? COL_TOGGLE_ON_BORDER : COL_TOGGLE_OFF_BORDER);
    }

    private static int dp(Context ctx, int value) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, value, ctx.getResources().getDisplayMetrics()));
    }

    private static final class LocalizedCopy {
        final String metaBase;
        final String statusChecking;
        final String statusLatest;
        final String statusUpdate;
        final String statusRetry;
        final String showOnLaunch;
        final String toggleOn;
        final String toggleOff;
        final String repoLabel;
        final String okLabel;
        final String[][] items;

        LocalizedCopy(
                String metaBase, String statusChecking, String statusLatest, String statusUpdate, String statusRetry,
                String showOnLaunch, String toggleOn, String toggleOff,
                String repoLabel, String okLabel, String[][] items
        ) {
            this.metaBase = metaBase;
            this.statusChecking = statusChecking;
            this.statusLatest = statusLatest;
            this.statusUpdate = statusUpdate;
            this.statusRetry = statusRetry;
            this.showOnLaunch = showOnLaunch;
            this.toggleOn = toggleOn;
            this.toggleOff = toggleOff;
            this.repoLabel = repoLabel;
            this.okLabel = okLabel;
            this.items = items;
        }
    }

    private static LocalizedCopy copyFor(String lang) {
        if ("fa".equals(lang)) {
            return new LocalizedCopy(
                    "3.6.5  ·  پچ v" + PatchUpdateChecker.PATCH_VERSION,
                    "در حال بررسی…",
                    "به‌روز",
                    "آپدیت v{v} در Morphe",
                    "تلاش مجدد",
                    "نمایش در شروع برنامه",
                    "روشن",
                    "خاموش",
                    "GitHub ↗",
                    "تایید",
                    new String[][]{
                            {"سبک و بدون تبلیغ (~۲۶ مگابایت کمتر)", "SDK تبلیغات، تله‌متری و فایل‌های اضافی حذف شدند."},
                            {"بدون محدودیت زمانی و بنر", "تایمر ۹۰ دقیقه‌ای و پاپ‌آپ‌های VIP غیرفعال شدند."},
                            {"فقط سرورهای رایگان", "۵۲ سرور قفل‌شده VIP مخفی و ۱۳ گروه رایگان حفظ شدند."},
                            {"DNS، بای‌پس و کاشی سریع", "DNS دلخواه، عبور LAN، ۴۸ اپ ایرانی و کاشی J."}
                    }
            );
        }
        if ("ar".equals(lang)) {
            return new LocalizedCopy(
                    "3.6.5  ·  الباتش v" + PatchUpdateChecker.PATCH_VERSION,
                    "جاري التحقق…",
                    "محدث",
                    "تحديث v{v} في Morphe",
                    "إعادة المحاولة",
                    "إظهار عند التشغيل",
                    "مفعّل",
                    "متوقف",
                    "GitHub ↗",
                    "حسناً",
                    new String[][]{
                            {"أخف وبلا إعلانات (~26 ميجابايت أقل)", "تمت إزالة الإعلانات والتتبع والملفات غير المستخدمة."},
                            {"بلا قيود زمنية أو بنرات", "تعطيل مؤقت 90 دقيقة ونوافذ VIP الترويجية."},
                            {"الخوادم المجانية فقط", "إخفاء 52 خادم VIP مقفل وإبقاء 13 مجموعة مجانية."},
                            {"DNS واستثناءات وزر سريع", "DNS مخصص، تجاوز LAN، 48 تطبيقاً وزر J."}
                    }
            );
        }
        if ("ru".equals(lang)) {
            return new LocalizedCopy(
                    "3.6.5  ·  Патч v" + PatchUpdateChecker.PATCH_VERSION,
                    "Проверка…",
                    "Актуален",
                    "Обновление v{v} в Morphe",
                    "Повторить",
                    "Показывать при запуске",
                    "ВКЛ",
                    "ВЫКЛ",
                    "GitHub ↗",
                    "Готово",
                    new String[][]{
                            {"Без рекламы (~26 МБ легче)", "Удалены рекламные SDK, телеметрия и лишние файлы."},
                            {"Без лимита и баннеров", "Отключён 90-минутный таймер и промо VIP."},
                            {"Только бесплатные серверы", "Скрыты 52 VIP-сервера, оставлены 13 бесплатных групп."},
                            {"DNS, обход и плитка J", "Настраиваемый DNS, обход LAN, 48 приложений и плитка J."}
                    }
            );
        }
        if ("tr".equals(lang)) {
            return new LocalizedCopy(
                    "3.6.5  ·  Yama v" + PatchUpdateChecker.PATCH_VERSION,
                    "Kontrol…",
                    "Güncel",
                    "Morphe'da v{v}",
                    "Tekrar dene",
                    "Açılışta göster",
                    "AÇIK",
                    "KAPALI",
                    "GitHub ↗",
                    "Tamam",
                    new String[][]{
                            {"Reklamsız (~26 MB hafif)", "Reklam SDK'ları, takip ve gereksiz dosyalar kaldırıldı."},
                            {"Süre sınırı ve banner yok", "90 dakikalık kesinti ve VIP uyarıları kapatıldı."},
                            {"Sadece ücretsiz sunucular", "52 kilitli VIP sunucu gizlendi, 13 ücretsiz grup kaldı."},
                            {"DNS, bypass ve Hızlı Kutu", "Özel DNS, LAN bypass, 48 uygulama ve J kutucuğu."}
                    }
            );
        }
        if ("zh".equals(lang)) {
            return new LocalizedCopy(
                    "3.6.5  ·  补丁 v" + PatchUpdateChecker.PATCH_VERSION,
                    "检查中…",
                    "已是最新",
                    "Morphe 有新版本 v{v}",
                    "重试",
                    "启动时显示",
                    "开启",
                    "关闭",
                    "GitHub ↗",
                    "确定",
                    new String[][]{
                            {"精简无广告（减少约 26 MB）", "移除广告 SDK、遥测与冗余资源。"},
                            {"无时长限制与弹窗", "禁用 90 分钟断开计时及 VIP 横幅提示。"},
                            {"仅显示免费服务器", "隐藏 52 个不可选 VIP 节点，保留 13 个免费分组。"},
                            {"DNS、分流与快捷磁贴", "自定义 DNS、局域网直连、48 个绕过应用与 J 磁贴。"}
                    }
            );
        }
        return new LocalizedCopy(
                "3.6.5  ·  Patch v" + PatchUpdateChecker.PATCH_VERSION,
                "Checking…",
                "Up to date",
                "Update v{v} in Morphe",
                "Retry",
                "Show on launch",
                "ON",
                "OFF",
                "GitHub ↗",
                "Done",
                new String[][]{
                        {"Ad-free & lighter (~26 MB smaller)", "Ad SDKs, trackers, and unused libs removed."},
                        {"No timeout or banners", "90-minute cutoff and VIP prompts disabled."},
                        {"Free servers only", "52 locked VIP entries hidden; 13 free groups kept."},
                        {"DNS, LAN bypass & Quick Tile", "Custom DNS, unmetered tunnel, LAN + 48 Iran bypass apps, and J tile."}
                }
        );
    }
}
