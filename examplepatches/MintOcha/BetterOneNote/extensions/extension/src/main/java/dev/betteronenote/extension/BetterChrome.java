package dev.betteronenote.extension;

import android.app.Activity;
import android.app.Dialog;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.InsetDrawable;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsetsController;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.PopupWindow;
import android.widget.ProgressBar;
import android.widget.TextView;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Locale;
import java.util.WeakHashMap;

/**
 * Harmonizes OneNote's native chrome (status bar, AppBar, Toolbar, clean flat sidebars,
 * floating hamburger drawer sheet, non-blocking progress pill, Dialogs, and dropdown PopupWindows).
 */
@SuppressWarnings("unused")
public final class BetterChrome {
    public static final int DARK_HEADER = 0xFF141417;
    public static final int DARK_SIDEBAR = 0xFF141417;
    public static final int LIGHT_HEADER = 0xFFF2F2F7;
    public static final int LIGHT_SIDEBAR = 0xFFF2F2F7;
    public static final String TAG_CUSTOM_TOOLBAR_VIEW = "betteronenote_custom_toolbar_view";

    private static final String[] SIDEBAR_IDS = {
        "nblist",
        "sectionlist",
        "pagelist",
        "recentPagelist",
        "searchhierarchy",
        "notesContainer"
    };

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final WeakHashMap<Activity, Boolean> appliedDarkTheme = new WeakHashMap<>();
    private static final WeakHashMap<Activity, Integer> appliedThemeVersion = new WeakHashMap<>();

    // Non-blocking floating Liquid Glass progress pill state (replaces blocking ONMProgressDialog!)
    private static LinearLayout progressPillView;
    private static TextView progressPillText;
    private static TextView progressCancelBtn;
    private static boolean progressRequireForce = false;
    private static boolean progressAllowUpdate = true;

    private BetterChrome() {}

    public static void onActivityDestroyed(Activity activity) {
        appliedDarkTheme.remove(activity);
        appliedThemeVersion.remove(activity);
        if (progressPillView != null && progressPillView.getContext() == activity) {
            removeProgressPillImmediate();
        }
    }

    /**
     * Applies studio chrome and continuously guards the top banner + native Toolbar icons
     * against OneNote resetting them back to purple/white on fragment/page transitions.
     */
    public static void applyChrome(Activity activity) {
        if (activity == null) return;
        boolean dark = BetterTheme.isDark(activity);
        int ver = BetterTheme.version();
        int headerBg = BetterTheme.headerBg(dark);
        int sidebarBg = BetterTheme.sidebarBg(dark);

        // Always enforce header banner color & native icon tinting (fast no-op when already applied;
        // catches OneNote repainting the toolbar purple or replacing menu icons after navigation).
        enforceHeaderBannerAndIcons(activity, dark, headerBg);

        Boolean prevDark = appliedDarkTheme.get(activity);
        Integer prevVer = appliedThemeVersion.get(activity);
        if (prevDark != null && prevDark == dark && prevVer != null && prevVer == ver) {
            return;
        }
        appliedDarkTheme.put(activity, dark);
        appliedThemeVersion.put(activity, ver);

        Window w = activity.getWindow();
        if (w != null) {
            w.setNavigationBarColor(sidebarBg);
            applySystemBarIconPolarity(w, BetterTheme.lightStatusBarIcons(activity, dark));
        }

        // Clean flat sidebar surface (no rounded card peeking out behind ListViews!)
        for (String idName : SIDEBAR_IDS) {
            View pane = BetterRibbon.byName(activity, idName);
            if (pane != null) {
                pane.setBackgroundColor(sidebarBg);
                polishSidebarLists(pane);
            }
        }

        // Floating rounded Liquid Glass sheet for the slide-over hamburger navigation drawer
        styleNavigationDrawer(activity, dark);
    }

    private static void enforceHeaderBannerAndIcons(Activity activity, boolean dark, int headerBg) {
        boolean hasBanner = BetterTheme.hasActiveBanner(activity);
        int statusBg = BetterTheme.statusBarBg(activity, dark);
        Window w = activity.getWindow();
        if (w != null) {
            if (w.getStatusBarColor() != statusBg) {
                w.setStatusBarColor(statusBg);
                applySystemBarIconPolarity(w, BetterTheme.lightStatusBarIcons(activity, dark));
            } else if (appliedDarkTheme.get(activity) == null) {
                applySystemBarIconPolarity(w, BetterTheme.lightStatusBarIcons(activity, dark));
            }
            // On Android 15+ edge-to-edge, statusBarColor is transparent and the status bar inset
            // reveals the decor / root background behind appbar. Match it so there's no white gap.
            View decor = w.getDecorView();
            if (decor != null) ensureSolidBackground(decor, statusBg);
        }
        View content = activity.findViewById(android.R.id.content);
        if (content != null) ensureSolidBackground(content, statusBg);

        View appbar = BetterRibbon.byName(activity, "appbar");
        View toolbar = BetterRibbon.byName(activity, "toolbar");
        View liveHeader = (appbar != null && appbar.getWidth() > 0 && appbar.getHeight() > 0) ? appbar : toolbar;
        if (liveHeader != null && liveHeader.getWidth() > 0 && liveHeader.getHeight() > 0) {
            BetterTheme.recordHeaderBounds(liveHeader.getWidth(), liveHeader.getHeight());
        }
        if (appbar != null && appbar.getParent() instanceof View) {
            ensureSolidBackground((View) appbar.getParent(), statusBg);
        }

        if (hasBanner) {
            int ver = BetterTheme.version();
            if (appbar != null) {
                Drawable cur = appbar.getBackground();
                if (!(cur instanceof BetterTheme.BannerDrawable) || ((BetterTheme.BannerDrawable) cur).version != ver) {
                    appbar.setBackground(BetterTheme.createBannerDrawable(activity));
                }
                if (appbar.getElevation() != 0f) appbar.setElevation(0f);
            }
            if (toolbar != null) {
                Drawable cur = toolbar.getBackground();
                if (!(cur instanceof BetterTheme.BannerDrawable) || ((BetterTheme.BannerDrawable) cur).version != ver) {
                    toolbar.setBackground(BetterTheme.createBannerDrawable(activity));
                }
                if (toolbar.getElevation() != 0f) toolbar.setElevation(0f);
                polishToolbarTypography(toolbar);
                tintNativeToolbar(activity, toolbar, dark);
            }
        } else {
            if (appbar != null) {
                ensureSolidBackground(appbar, headerBg);
                if (appbar.getElevation() != 0f) appbar.setElevation(0f);
            }
            if (toolbar != null) {
                ensureSolidBackground(toolbar, headerBg);
                if (toolbar.getElevation() != 0f) toolbar.setElevation(0f);
                polishToolbarTypography(toolbar);
                tintNativeToolbar(activity, toolbar, dark);
            }
        }
    }

    private static void ensureSolidBackground(View v, int color) {
        Drawable bg = v.getBackground();
        if (bg instanceof ColorDrawable && ((ColorDrawable) bg).getColor() == color) {
            return;
        }
        v.setBackgroundColor(color);
    }

    @SuppressWarnings("deprecation")
    private static void applySystemBarIconPolarity(Window w, boolean lightBars) {
        try {
            if (Build.VERSION.SDK_INT >= 30) {
                WindowInsetsController ctrl = w.getInsetsController();
                if (ctrl != null) {
                    int mask = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                        | WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
                    ctrl.setSystemBarsAppearance(lightBars ? mask : 0, mask);
                }
            } else {
                View decor = w.getDecorView();
                if (decor != null) {
                    int flags = decor.getSystemUiVisibility();
                    int lightFlags = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
                    decor.setSystemUiVisibility(lightBars ? (flags | lightFlags) : (flags & ~lightFlags));
                }
            }
        } catch (Throwable ignored) {}
    }

    /**
     * Stock OneNote expects a dark purple Toolbar in Light Mode, so its native navigation,
     * search, share, and overflow icons are hardcoded white. On our white Light Mode banner,
     * tint every native toolbar icon to OneNote purple (#7719AA) and title text to charcoal (#1C1C22).
     */
    private static void tintNativeToolbar(Activity activity, View toolbar, boolean dark) {
        if (!(toolbar instanceof ViewGroup)) return;
        int iconFg = BetterTheme.toolbarIcon(activity, dark);
        int textFg = BetterTheme.toolbarText(activity, dark);
        ColorStateList iconTint = ColorStateList.valueOf(iconFg);

        tintDrawableMethod(toolbar, "getNavigationIcon", iconFg);
        tintDrawableMethod(toolbar, "getOverflowIcon", iconFg);
        try {
            Object m = toolbar.getClass().getMethod("getMenu").invoke(toolbar);
            if (m instanceof Menu) {
                Menu menu = (Menu) m;
                for (int i = 0; i < menu.size(); i++) {
                    MenuItem item = menu.getItem(i);
                    if (item != null) {
                        if (Build.VERSION.SDK_INT >= 26) {
                            item.setIconTintList(iconTint);
                        }
                        tintDrawable(item.getIcon(), iconFg);
                        View actionView = item.getActionView();
                        if (actionView != null) {
                            tintNativeToolbarChildren(actionView, iconFg, iconTint, textFg);
                        }
                    }
                }
            }
        } catch (Throwable ignored) {}
        tintNativeToolbarChildren((ViewGroup) toolbar, iconFg, iconTint, textFg);
    }

    private static void tintDrawableMethod(View toolbar, String getter, int color) {
        try {
            Object d = toolbar.getClass().getMethod(getter).invoke(toolbar);
            if (d instanceof Drawable) {
                tintDrawable((Drawable) d, color);
            }
        } catch (Throwable ignored) {}
    }

    private static void tintDrawable(Drawable d, int color) {
        if (d == null) return;
        Drawable m = d.mutate();
        m.setTintList(null);
        m.setTint(color);
        m.setColorFilter(color, PorterDuff.Mode.SRC_IN);
    }

    private static void tintNativeToolbarChildren(View v, int iconFg, ColorStateList iconTint, int textFg) {
        if (v == null || TAG_CUSTOM_TOOLBAR_VIEW.equals(v.getTag())) return;
        if (v instanceof ImageView) {
            ImageView iv = (ImageView) v;
            iv.setImageTintList(iconTint);
            iv.setColorFilter(iconFg, PorterDuff.Mode.SRC_IN);
            tintDrawable(iv.getDrawable(), iconFg);
            return;
        }
        if (v instanceof TextView) {
            TextView tv = (TextView) v;
            if (tv.getCurrentTextColor() != textFg) {
                tv.setTextColor(textFg);
            }
            if (Build.VERSION.SDK_INT >= 23) {
                tv.setCompoundDrawableTintList(iconTint);
            }
            for (Drawable d : tv.getCompoundDrawablesRelative()) tintDrawable(d, iconFg);
            for (Drawable d : tv.getCompoundDrawables()) tintDrawable(d, iconFg);
            return;
        }
        if (v instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) v;
            for (int i = 0; i < vg.getChildCount(); i++) {
                tintNativeToolbarChildren(vg.getChildAt(i), iconFg, iconTint, textFg);
            }
        }
    }

    private static void polishToolbarTypography(View toolbar) {
        if (!(toolbar instanceof ViewGroup)) return;
        ViewGroup vg = (ViewGroup) toolbar;
        for (int i = 0; i < vg.getChildCount(); i++) {
            View c = vg.getChildAt(i);
            if (c instanceof TextView) {
                ((TextView) c).setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
            }
        }
    }

    private static void polishSidebarLists(View root) {
        if (root == null) return;
        if (root instanceof ListView) {
            ListView lv = (ListView) root;
            lv.setDivider(null);
            lv.setDividerHeight(TablePopups.dp(root.getContext(), 1));
        }
        if (root instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) root;
            for (int i = 0; i < vg.getChildCount(); i++) {
                polishSidebarLists(vg.getChildAt(i));
            }
        }
    }

    private static void styleNavigationDrawer(Activity activity, boolean dark) {
        View dl = BetterRibbon.byName(activity, "navigation_drawer_layout");
        if (dl != null) {
            try {
                Method setScrim = dl.getClass().getMethod("setScrimColor", int.class);
                setScrim.invoke(dl, dark ? 0x40000000 : 0x26000000);
            } catch (Throwable ignored) {}
        }

        View drawer = BetterRibbon.byName(activity, "nav_view");
        if (drawer == null && dl instanceof ViewGroup && ((ViewGroup) dl).getChildCount() > 1) {
            drawer = ((ViewGroup) dl).getChildAt(1);
        }
        if (drawer == null) return;

        int inset = TablePopups.dp(activity, 10);
        LiquidGlassDrawable sheet = new LiquidGlassDrawable(activity, dark, LiquidGlassDrawable.Variant.POPUP, 22f);
        drawer.setBackground(new InsetDrawable(sheet, inset, inset, inset, inset));
        drawer.setElevation(TablePopups.dp(activity, 16));
        if (drawer.getPaddingLeft() < inset) {
            drawer.setPadding(inset + TablePopups.dp(activity, 6), inset + TablePopups.dp(activity, 6), inset + TablePopups.dp(activity, 6), inset + TablePopups.dp(activity, 6));
        }
        polishDrawerChildren(drawer);
    }

    private static void polishDrawerChildren(View v) {
        if (v == null) return;
        if (v instanceof ListView) {
            ((ListView) v).setDivider(null);
        }
        if (v instanceof TextView) {
            TextView tv = (TextView) v;
            CharSequence cs = tv.getText();
            if (cs != null) {
                String low = cs.toString().trim().toLowerCase(Locale.ROOT);
                if (low.contains("send feedback") || low.contains("feedback to microsoft") || low.equals("help & feedback")) {
                    View row = (v.getParent() instanceof View && ((View) v.getParent()).getHeight() < TablePopups.dp(v.getContext(), 90))
                        ? (View) v.getParent() : v;
                    row.setVisibility(View.GONE);
                    return;
                }
            }
            tv.setTypeface(Typeface.create("sans-serif-medium", tv.getTypeface() != null ? tv.getTypeface().getStyle() : Typeface.NORMAL));
        }
        if (v instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) v;
            for (int i = 0; i < vg.getChildCount(); i++) {
                polishDrawerChildren(vg.getChildAt(i));
            }
        }
    }

    // --- Non-blocking Floating Liquid Glass Progress Pill (replaces modal ONMProgressDialog) ---
    public static boolean showProgressPill(Object dialogManager, String message, boolean nonCancelable, boolean requireForce, boolean allowUpdate) {
        Activity activity = BetterWorkspace.getTopActivity();
        if (activity == null) return false;
        View content = activity.findViewById(android.R.id.content);
        if (!(content instanceof FrameLayout)) return false;

        final boolean allowCancel = readAndClearAllowCancellation(dialogManager) || !nonCancelable;
        final String text = (message != null && !message.trim().isEmpty()) ? message.trim() : "Loading…";
        progressRequireForce = requireForce;
        progressAllowUpdate = allowUpdate;

        Runnable r = () -> {
            FrameLayout root = (FrameLayout) content;
            boolean dark = TablePopups.isDark(activity);
            int fg = BetterTheme.textPrimary(dark);
            int accent = BetterTheme.accentBright(dark);

            if (progressPillView != null && progressPillView.getParent() == root) {
                if (progressPillText != null) progressPillText.setText(text);
                if (progressCancelBtn != null) progressCancelBtn.setVisibility(allowCancel ? View.VISIBLE : View.GONE);
                progressPillView.setVisibility(View.VISIBLE);
                progressPillView.setAlpha(1f);
                return;
            }
            removeProgressPillImmediate();

            LinearLayout pill = new LinearLayout(activity);
            pill.setOrientation(LinearLayout.HORIZONTAL);
            pill.setGravity(Gravity.CENTER_VERTICAL);
            int padH = TablePopups.dp(activity, 16);
            int padV = TablePopups.dp(activity, 10);
            pill.setPadding(padH, padV, padH, padV);
            pill.setBackground(new LiquidGlassDrawable(activity, dark, LiquidGlassDrawable.Variant.POPUP, 24f));
            pill.setElevation(TablePopups.dp(activity, 12));

            ProgressBar spinner = new ProgressBar(activity, null, android.R.attr.progressBarStyleSmall);
            spinner.setIndeterminate(true);
            spinner.setIndeterminateTintList(ColorStateList.valueOf(accent));
            int spSize = TablePopups.dp(activity, 18);
            LinearLayout.LayoutParams spLp = new LinearLayout.LayoutParams(spSize, spSize);
            spLp.setMarginEnd(TablePopups.dp(activity, 10));
            pill.addView(spinner, spLp);

            TextView tv = new TextView(activity);
            tv.setText(text);
            tv.setTextColor(fg);
            tv.setTextSize(13f);
            tv.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            tv.setSingleLine(true);
            pill.addView(tv, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            TextView cancel = new TextView(activity);
            cancel.setText("×");
            cancel.setTextColor(dark ? 0xFFB0B0BE : 0xFF555562);
            cancel.setTextSize(18f);
            cancel.setGravity(Gravity.CENTER);
            cancel.setPadding(TablePopups.dp(activity, 10), 0, TablePopups.dp(activity, 2), 0);
            cancel.setVisibility(allowCancel ? View.VISIBLE : View.GONE);
            cancel.setOnClickListener(v -> {
                markCancellationRequested(dialogManager);
                removeProgressPillImmediate();
            });
            pill.addView(cancel, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            FrameLayout.LayoutParams flp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            flp.gravity = Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL;
            flp.bottomMargin = TablePopups.dp(activity, 28);
            pill.setAlpha(0f);
            root.addView(pill, flp);
            pill.animate().alpha(1f).setDuration(150L).start();

            progressPillView = pill;
            progressPillText = tv;
            progressCancelBtn = cancel;
        };
        if (Looper.myLooper() == Looper.getMainLooper()) r.run(); else MAIN.post(r);
        return true;
    }

    public static boolean updateProgressPill(String message) {
        if (progressPillView == null) return false;
        if (!progressAllowUpdate || message == null || message.trim().isEmpty()) return true;
        final String text = message.trim();
        Runnable r = () -> {
            if (progressPillText != null) progressPillText.setText(text);
        };
        if (Looper.myLooper() == Looper.getMainLooper()) r.run(); else MAIN.post(r);
        return true;
    }

    public static boolean hideProgressPill(Object dialogManager, boolean force) {
        if (progressPillView == null) return false;
        if (progressRequireForce && !force) return true;
        clearCancellationRequested(dialogManager);
        Runnable r = BetterChrome::removeProgressPillImmediate;
        if (Looper.myLooper() == Looper.getMainLooper()) r.run(); else MAIN.post(r);
        return true;
    }

    private static void removeProgressPillImmediate() {
        LinearLayout pill = progressPillView;
        progressPillView = null;
        progressPillText = null;
        progressCancelBtn = null;
        progressRequireForce = false;
        if (pill != null && pill.getParent() instanceof ViewGroup) {
            ((ViewGroup) pill.getParent()).removeView(pill);
        }
    }

    private static boolean readAndClearAllowCancellation(Object dm) {
        if (dm == null) return false;
        try {
            Field f = dm.getClass().getDeclaredField("mAllowCancellation");
            f.setAccessible(true);
            boolean v = f.getBoolean(dm);
            f.setBoolean(dm, false);
            return v;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static void markCancellationRequested(Object dm) {
        if (dm == null) return;
        try {
            Field f = dm.getClass().getDeclaredField("mIsCancellationRequested");
            f.setAccessible(true);
            f.setBoolean(dm, true);
        } catch (Throwable t) {
            android.util.Log.w("BetterOneNote", "markCancellationRequested failed", t);
        }
    }

    private static void clearCancellationRequested(Object dm) {
        if (dm == null) return;
        try {
            Field f = dm.getClass().getDeclaredField("mIsCancellationRequested");
            f.setAccessible(true);
            f.setBoolean(dm, false);
        } catch (Throwable t) {
            android.util.Log.w("BetterOneNote", "clearCancellationRequested failed", t);
        }
    }

    /**
     * Restyles OneNote's native dropdown PopupWindow content with our cohesive Liquid Glass popover card.
     */
    public static void styleNativePopup(Activity activity, PopupWindow popup) {
        if (activity == null || popup == null) return;
        try {
            View content = popup.getContentView();
            if (content == null) return;
            boolean dark = TablePopups.isDark(activity);
            int pad = TablePopups.dp(activity, 8);
            popup.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            popup.setElevation(TablePopups.dp(activity, 14));
            content.setBackground(new LiquidGlassDrawable(activity, dark, LiquidGlassDrawable.Variant.POPUP, 16f));
            content.setClipToOutline(true);
            content.setElevation(TablePopups.dp(activity, 14));
            if (content.getPaddingLeft() < pad) {
                content.setPadding(pad, pad, pad, pad);
            }
            stripOpaquePopupChildren(content, true);
        } catch (Throwable t) {
            android.util.Log.w("BetterOneNote", "styleNativePopup failed", t);
        }
    }

    private static void stripOpaquePopupChildren(View v, boolean isRoot) {
        if (v == null) return;
        if (!isRoot) {
            if (v instanceof ListView) {
                ListView lv = (ListView) v;
                lv.setBackgroundColor(Color.TRANSPARENT);
                lv.setCacheColorHint(Color.TRANSPARENT);
                lv.setDivider(null);
            } else if (v instanceof ViewGroup && v.getBackground() instanceof ColorDrawable) {
                v.setBackgroundColor(Color.TRANSPARENT);
            }
        }
        if (v instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) v;
            for (int i = 0; i < vg.getChildCount(); i++) {
                stripOpaquePopupChildren(vg.getChildAt(i), false);
            }
        }
    }

    /**
     * Hooked before Dialog.show() in OneNote UI classes to give native dialogs cohesive Liquid Glass cards.
     */
    public static void styleDialogBeforeShow(Dialog dialog) {
        if (dialog == null) return;
        try {
            Window w = dialog.getWindow();
            if (w == null) return;
            boolean dark = TablePopups.isDark(dialog.getContext());
            w.setBackgroundDrawable(new LiquidGlassDrawable(dialog.getContext(), dark, LiquidGlassDrawable.Variant.POPUP, 20f));
        } catch (Throwable t) {
            android.util.Log.w("BetterOneNote", "styleDialogBeforeShow failed", t);
        }
    }
}
