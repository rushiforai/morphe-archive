package fr.josselinonduty.snapchat.ui;

import android.animation.TimeAnimator;
import android.animation.ValueAnimator;
import android.app.Activity;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Outline;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.util.TypedValue;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.PixelCopy;
import android.view.SurfaceView;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.widget.FrameLayout;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import fr.josselinonduty.snapchat.Prefs;
import fr.josselinonduty.snapchat.ui.glass.GlassRim;
import fr.josselinonduty.snapchat.ui.glass.GlassSurface;
import fr.josselinonduty.snapchat.ui.glass.Spring;

/**
 * ChapChap Liquid Glass bottom navigation bar — full hxreborn/morphe-patches glass stack ported
 * for Snapchat 14.33.1.0 (GlassSurface + GlassBackdrop RenderNode blur/vibrancy + GlassLens edge
 * refraction shader + GlassRim refractive rim + spring-animated selected-tab lens bubble).
 * GPL-3.0 source reference: hxreborn/morphe-patches, extensions/shared/.../glass.
 *
 * The native tab-row LinearLayout keeps all five icon containers, badges, click and accessibility
 * handlers; this class replaces its background with the glass capsule, hides the native dark pill
 * helper view + dark action-bar backing (so underlying chats/content show around and through the
 * floating capsule), and keeps tap targets working. Runtime pref: liquid_glass_navbar (default on).
 */
public final class LiquidGlassNav {
    private static final String TAG = "ChapChapGlassNav";
    public static final String PREF_KEY = Prefs.LIQUID_GLASS_NAV;
    private static final int ID_MAP = 0x7f0b1196;
    private static final int ID_TAB_CHAT = 0x7f0b118e;
    private static final int ID_TAB_CAMERA = 0x7f0b118c;
    private static final int ID_TAB_STORIES = 0x7f0b1190;
    private static final int ID_TAB_SPOTLIGHT = 0x7f0b11a0;
    private static final int ID_CHAT_INPUT = 0x7f0b0617;
    private static final int ID_CHAT_LIST = 0x7f0b0642;
    private static final int ID_CHAT_HEADER = 0x7f0b060e;
    private static final int ID_CHAT_TITLE = 0x7f0b083b;
    private static final int ID_CAMERA_PREVIEW = 0x7f0b0bc6;
    private static final int ID_CAMERA_CAPTURE = 0x7f0b052b;
    // Snapchat 14.37 spotlight_container FrameLayout paints #FF434A54 around the Spotlight page
    // (behind the status bar scrim and in the bottom bar area). Repaint it black while glass is on.
    private static final int ID_SPOTLIGHT_CONTAINER = 0x7f0b1b61;
    private static final int SPOTLIGHT_BAR_COLOR = 0xFF000000;
    private static final Handler main = new Handler(Looper.getMainLooper());
    private static final Map<Activity, Runnable> tickers = new WeakHashMap<>();
    private static final Map<Activity, List<AppliedState>> applied = new WeakHashMap<>();
    private static final Map<View, Drawable> rememberedPageBgs = new WeakHashMap<>();

    private LiquidGlassNav() {}

    private static final class AppliedState {
        WeakReference<View> target;
        WeakReference<LiquidGlassBackground> background;
        boolean tabBar;
        int[] originalPadding = new int[4];
        final List<View> hiddenHelpers = new ArrayList<>();
        final List<View> disabledAncestors = new ArrayList<>();
        final List<View> tabsWithTouch = new ArrayList<>();
        final List<ViewGroup.LayoutParams> originalChildParams = new ArrayList<>();
        WeakReference<View> cameraPreview;
        ViewGroup.LayoutParams originalPreviewLp;
        boolean cameraAdjusted;
        WeakReference<View> cameraRoot;
        Drawable originalCameraRootBg;
        boolean cameraRootCleared;
        WeakReference<View> navigationBarBackground;
        float originalNavBgAlpha = 1f;
        boolean navBarTransparent;
        final List<View> clearedBottomViews = new ArrayList<>();
        final List<Drawable> clearedBottomDrawables = new ArrayList<>();
        final List<View> clearedPageViews = new ArrayList<>();
        final List<Drawable> clearedPageDrawables = new ArrayList<>();
        WeakReference<View> spotlightContainer;
        Drawable originalSpotlightBg;
        boolean spotlightBgChanged;
    }

    public static void attach(final Activity activity) {
        if (activity == null || activity.isFinishing()) return;
        if (activity.getClass().getName().startsWith("fr.josselinonduty.snapchat.")) return;
        synchronized (tickers) {
            if (tickers.containsKey(activity)) return;
            final Runnable tick = new Runnable() {
                @Override
                public void run() {
                    try {
                        if (activity.isFinishing() || activity.isDestroyed()) return;
                        scan(activity);
                    } catch (Throwable ignored) {
                    }
                    main.postDelayed(this, 350L);
                }
            };
            tickers.put(activity, tick);
            main.postDelayed(tick, 100L);
        }
    }

    public static void detach(Activity activity) {
        if (activity == null) return;
        Runnable r;
        synchronized (tickers) {
            r = tickers.remove(activity);
        }
        if (r != null) main.removeCallbacks(r);
        restore(activity);
    }

    private static boolean enabled() {
        try {
            return Prefs.getBool(PREF_KEY, true);
        } catch (Throwable t) {
            return true;
        }
    }

    private static void scan(Activity activity) {
        Window window = activity.getWindow();
        if (window == null) return;
        View decor = window.getDecorView();
        if (!(decor instanceof ViewGroup)) return;
        fixChatHeader(activity, decor);
        if (!enabled()) {
            restore(activity);
            return;
        }
        View map = decor.findViewById(ID_MAP);
        if (map == null) {
            try {
                int id = activity.getResources().getIdentifier("ngs_map_icon_container", "id", activity.getPackageName());
                if (id != 0) map = decor.findViewById(id);
                if (map == null) {
                    int other = activity.getResources().getIdentifier("ngs_spotlight_icon_container", "id", activity.getPackageName());
                    if (other != 0) map = decor.findViewById(other);
                }
            } catch (Throwable ignored) {
            }
        }
        if (map == null || !map.isShown() || map.getWidth() <= 0 || map.getHeight() <= 0) {
            // Keep Snapchat's native bar backing views hidden/disabled while glass is enabled;
            // re-enabling them here (e.g. while a conversation is open) restored the dark
            // iua/oua paint and left a black band around the capsule after returning to a tab.
            scanComposer(activity, window, decor);
            return;
        }
        ViewParent mapParent = map.getParent();
        if (!(mapParent instanceof ViewGroup)) return;
        final ViewGroup tabRow = (ViewGroup) mapParent;
        int maxBarHeight = dp(activity, 126f);
        if (tabRow.getWidth() <= 0 || tabRow.getHeight() <= 0 || tabRow.getHeight() > maxBarHeight) return;
        if (tabRow.getBackground() instanceof LiquidGlassBackground) {
            ensureTabState(activity, tabRow);
            return;
        }
        applyGlass(activity, window, decor, tabRow, true);
    }

    // The chat message list draws children above its top edge (clipChildren=false), which lets
    // scrolled message bubbles paint over the transparent chat header title. Clip the list to its
    // own bounds and draw the header above it so the contact/group name always stays on top.
    private static void fixChatHeader(Activity activity, View decor) {
        try {
            View list = decor.findViewById(ID_CHAT_LIST);
            if (list == null) {
                int listId = activity.getResources().getIdentifier("chat_message_list", "id", activity.getPackageName());
                if (listId != 0) list = decor.findViewById(listId);
            }
            if (list == null) return;
            if (list instanceof ViewGroup && !((ViewGroup) list).getClipChildren()) {
                ((ViewGroup) list).setClipChildren(true);
            }
            if (!list.getClipToOutline()) {
                list.setOutlineProvider(new android.view.ViewOutlineProvider() {
                    @Override
                    public void getOutline(View view, Outline outline) {
                        outline.setRect(0, 0, view.getWidth(), view.getHeight());
                    }
                });
                list.setClipToOutline(true);
                list.invalidate();
            }
            View header = decor.findViewById(ID_CHAT_HEADER);
            if (header == null) {
                View title = decor.findViewById(ID_CHAT_TITLE);
                View cur = title;
                while (cur != null && cur.getParent() instanceof ViewGroup) {
                    ViewGroup pg = (ViewGroup) cur.getParent();
                    if (pg.getParent() == list.getParent()) {
                        header = cur;
                        break;
                    }
                    cur = pg;
                }
            }
            if (header != null && header.getParent() instanceof ViewGroup) {
                ViewGroup parent = (ViewGroup) header.getParent();
                if (parent.getChildCount() > 1 && parent.getChildAt(parent.getChildCount() - 1) != header) {
                    parent.bringChildToFront(header);
                    parent.invalidate();
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private static AppliedState findState(Activity activity, View target, boolean tabBar) {
        synchronized (applied) {
            List<AppliedState> list = applied.get(activity);
            if (list == null) return null;
            for (AppliedState st : list) {
                if (st.tabBar != tabBar) continue;
                View t = st.target == null ? null : st.target.get();
                if (t == target) return st;
            }
        }
        return null;
    }

    private static void ensureTabState(Activity activity, ViewGroup tabRow) {
        AppliedState state = findState(activity, tabRow, true);
        if (state == null) {
            Drawable bgDrawable = tabRow.getBackground();
            if (bgDrawable instanceof LiquidGlassBackground) {
                // Adopt a bar whose glass drawable survived a page transition even if its
                // AppliedState was dropped; keeps native black backing neutralization active.
                state = new AppliedState();
                state.tabBar = true;
                state.originalPadding[0] = tabRow.getPaddingLeft();
                state.originalPadding[1] = tabRow.getPaddingTop();
                state.originalPadding[2] = tabRow.getPaddingRight();
                state.originalPadding[3] = tabRow.getPaddingBottom();
                state.target = new WeakReference<View>(tabRow);
                state.background = new WeakReference<>( (LiquidGlassBackground) bgDrawable);
                synchronized (applied) {
                    List<AppliedState> list = applied.get(activity);
                    if (list == null) {
                        list = new ArrayList<>();
                        applied.put(activity, list);
                    }
                    list.add(state);
                }
            } else {
                applyGlass(activity, activity == null ? null : activity.getWindow(),
                        activity == null || activity.getWindow() == null ? null : activity.getWindow().getDecorView(),
                        tabRow, true);
                return;
            }
        }
        // View hierarchy/ancestors may be reused or replaced (e.g. after returning from a chat):
        // re-hide native pill helpers and re-disable dark action-bar backing on the current chain.
        neutralizeNativeBackings(activity, tabRow, state);
        attachTabTouch(tabRow, state.background == null ? null : state.background.get(), state);
        View root = tabRow.getRootView() instanceof View ? (View) tabRow.getRootView() : null;
        if (isCameraCaptureShown(activity, root)) {
            extendCameraPreview(activity, tabRow, state);
        }
        Window win = activity.getWindow();
        if (win != null && root != null) {
            makeNavigationBarTransparent(activity, win, root, state);
        }
        if (root != null) clearBottomStripViews(activity, root, state);
        if (root != null && !isCameraCaptureShown(activity, root)) {
            neutralizeActivePageBackings(activity, root, state);
        }
        if (root != null) applySpotlightBlackBars(activity, root, state);
    }

    private static boolean isCameraCaptureShown(Activity activity, View decor) {
        if (decor == null) return false;
        View capture = decor.findViewById(ID_CAMERA_CAPTURE);
        if (capture == null) {
            int capId = activity.getResources().getIdentifier("camera_capture_button", "id", activity.getPackageName());
            if (capId != 0) capture = decor.findViewById(capId);
        }
        return capture != null && capture.isShown() && capture.getHeight() > 0;
    }

    private static void clearGlassRootBg(View decor, AppliedState state) {
        if (state.cameraRootCleared || decor == null) return;
        try {
            View preview = decor.findViewById(ID_CAMERA_PREVIEW);
            if (preview != null && preview.getParent() instanceof ViewGroup) {
                ViewGroup parent = (ViewGroup) preview.getParent();
                if (parent.getBackground() != null) {
                    state.originalCameraRootBg = parent.getBackground();
                    state.cameraRoot = new WeakReference<>(parent);
                    state.cameraRootCleared = true;
                    parent.setBackground(null);
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private static void restoreCameraRootBg(AppliedState state) {
        if (!state.cameraRootCleared) return;
        try {
            View root = state.cameraRoot == null ? null : state.cameraRoot.get();
            if (root != null) root.setBackground(state.originalCameraRootBg);
        } catch (Throwable ignored) {
        }
        state.cameraRootCleared = false;
    }

    private static boolean isTabContainer(View child) {
        if (child == null) return false;
        int id = child.getId();
        if (id == ID_MAP || id == ID_TAB_CHAT || id == ID_TAB_CAMERA
                || id == ID_TAB_STORIES || id == ID_TAB_SPOTLIGHT) return true;
        CharSequence cd = child.getContentDescription();
        if (cd != null) {
            String s = cd.toString();
            if (s.equals("Map") || s.equals("Chat") || s.equals("Camera")
                    || s.equals("Stories") || s.equals("Spotlight")) return true;
        }
        return false;
    }

    private static List<View> collectTabs(ViewGroup tabRow) {
        List<View> tabs = new ArrayList<>();
        for (int i = 0; i < tabRow.getChildCount(); i++) {
            View c = tabRow.getChildAt(i);
            if (c != null && c.getVisibility() == View.VISIBLE && isTabContainer(c)) tabs.add(c);
        }
        if (tabs.isEmpty()) {
            for (int i = 0; i < tabRow.getChildCount(); i++) {
                View c = tabRow.getChildAt(i);
                if (c instanceof ViewGroup && c.getVisibility() == View.VISIBLE) tabs.add(c);
            }
        }
        return tabs;
    }

    // Snapchat's icon views hold a zfo state holder whose boolean "e" is the selected flag.
    // Read it reflectively so the lens follows native tab changes (deck swipes, back, deep links).
    private static boolean isIconMarkedSelected(View tab) {
        return findSelectedFlag(tab, 0);
    }

    private static boolean findSelectedFlag(View v, int depth) {
        if (v == null || depth > 4) return false;
        try {
            for (Field f : v.getClass().getDeclaredFields()) {
                String holderType = f.getType().getSimpleName();
                String flagName = null;
                if (holderType.equals("zfo")) flagName = "e";       // 14.33.1.0 icon state holder
                else if (holderType.equals("wqb")) flagName = "b";   // 14.37.0.56 ContainerViewState.isSelected
                if (flagName == null) continue;
                f.setAccessible(true);
                Object holder = f.get(v);
                if (holder == null) continue;
                try {
                    Field e = holder.getClass().getDeclaredField(flagName);
                    e.setAccessible(true);
                    if (e.getType() == boolean.class) return e.getBoolean(holder);
                } catch (Throwable ignored) {
                }
            }
        } catch (Throwable ignored) {
        }
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            int n = Math.min(g.getChildCount(), 8);
            for (int i = 0; i < n; i++) {
                if (findSelectedFlag(g.getChildAt(i), depth + 1)) return true;
            }
        }
        return false;
    }

    private static void extendCameraPreview(Activity activity, View tabRow, AppliedState state) {
        if (state.cameraAdjusted) return;
        try {
            View decor = tabRow.getRootView() instanceof View ? (View) tabRow.getRootView() : null;
            if (decor == null && tabRow.getParent() instanceof View) decor = (View) tabRow.getParent();
            if (decor == null) return;
            View capture = decor.findViewById(ID_CAMERA_CAPTURE);
            if (capture == null) {
                int capId = activity.getResources().getIdentifier("camera_capture_button", "id", activity.getPackageName());
                if (capId != 0) capture = decor.findViewById(capId);
            }
            if (capture == null || !capture.isShown() || capture.getHeight() <= 0) return;
            View preview = decor.findViewById(ID_CAMERA_PREVIEW);
            if (!(preview instanceof SurfaceView)) {
                preview = null;
                if (decor instanceof ViewGroup) preview = findVisibleSurface((ViewGroup) decor, decor.getWidth(), decor.getHeight());
            }
            if (preview == null || preview.getWidth() <= 0 || preview.getHeight() <= 0) return;
            ViewParent vp = preview.getParent();
            if (!(vp instanceof ViewGroup)) return;
            ViewGroup parent = (ViewGroup) vp;
            int parentH = parent.getHeight() > 0 ? parent.getHeight() : decor.getHeight();
            int oldW = preview.getWidth();
            int oldH = preview.getHeight();
            int top = preview.getTop();
            int left = preview.getLeft();
            int newH = parentH - top;
            if (newH <= oldH + 8) return;
            float scale = newH / (float) oldH;
            int newW = Math.round(oldW * scale);
            int newLeft = left - Math.round((newW - oldW) / 2f);
            ViewGroup.LayoutParams lp = preview.getLayoutParams();
            if (!(lp instanceof FrameLayout.LayoutParams)) return;
            FrameLayout.LayoutParams original = new FrameLayout.LayoutParams((FrameLayout.LayoutParams) lp);
            FrameLayout.LayoutParams flp = (FrameLayout.LayoutParams) lp;
            flp.width = newW;
            flp.height = newH;
            flp.leftMargin = newLeft;
            flp.topMargin = top;
            flp.gravity = android.view.Gravity.TOP | android.view.Gravity.START;
            state.cameraPreview = new WeakReference<>(preview);
            state.originalPreviewLp = original;
            state.cameraAdjusted = true;
            preview.setLayoutParams(flp);
            if (parent.getBackground() != null) {
                state.originalCameraRootBg = parent.getBackground();
                state.cameraRoot = new WeakReference<>(parent);
                state.cameraRootCleared = true;
                parent.setBackground(null);
            }
            Log.i(TAG, "camera preview extended " + oldW + "x" + oldH + "@" + left + "," + top
                    + " -> " + newW + "x" + newH + "@" + newLeft + "," + top
                    + " rootBg=" + (state.cameraRootCleared ? "cleared" : "none"));
        } catch (Throwable ignored) {
        }
    }

    private static void makeNavigationBarTransparent(Activity activity, Window window, View decor, AppliedState state) {
        try {
            window.setNavigationBarColor(Color.TRANSPARENT);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                window.setNavigationBarContrastEnforced(false);
            }
            state.navBarTransparent = true;
            int navBgId = activity.getResources().getIdentifier("navigationBarBackground", "id", "android");
            if (navBgId != 0) {
                View navBg = decor.findViewById(navBgId);
                if (navBg != null) {
                    if (state.navigationBarBackground == null) {
                        state.originalNavBgAlpha = navBg.getAlpha();
                        state.navigationBarBackground = new WeakReference<>(navBg);
                    }
                    navBg.setAlpha(0f);
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private static void neutralizeActivePageBackings(Activity activity, View decor, AppliedState state) {
        try {
            View deck = findAppDeck(decor);
            if (deck == null) return;
            int[] decorLoc = new int[2];
            decor.getLocationOnScreen(decorLoc);
            int decorW = decor.getWidth();
            int decorH = decor.getHeight();
            int clearedBefore = state.clearedPageViews.size();
            if (deck instanceof ViewGroup) {
                ViewGroup dg = (ViewGroup) deck;
                for (int i = 0; i < dg.getChildCount(); i++) {
                    View page = dg.getChildAt(i);
                    if (page == null || page.getVisibility() != View.VISIBLE) continue;
                    if (page.getWidth() < decorW * 0.5f || page.getHeight() < decorH * 0.5f) continue;
                    rememberPageRootBackground(page, decorW, decorH);
                    clearBlackBottomBackgrounds(page, decorLoc, decorW, decorH, state, 0);
                }
            }
            if (state.clearedPageViews.size() != clearedBefore) {
                Log.i(TAG, "cleared page black backings=" + (state.clearedPageViews.size() - clearedBefore)
                        + " total=" + state.clearedPageViews.size());
                decor.invalidate();
            }
        } catch (Throwable ignored) {
        }
    }

    private static View findAppDeck(View v) {
        if (v == null) return null;
        if (v.getClass().getSimpleName().equals("AppDeckView")) return v;
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            int n = Math.min(g.getChildCount(), 30);
            for (int i = 0; i < n; i++) {
                View found = findAppDeck(g.getChildAt(i));
                if (found != null) return found;
            }
        }
        return null;
    }

    // Snapchat's Chat feed page root carries the theme colour (#ff220716 in light mode) on a
    // full-screen FrameLayout while on tabs, but becomes null while a conversation is opened and
    // is not restored on return, exposing the black SurfaceView behind the nav bar. Remember it
    // when visible on a tab and put it back if it turns null.
    private static void rememberPageRootBackground(View page, int decorW, int decorH) {
        if (!(page instanceof ViewGroup)) return;
        ViewGroup pg = (ViewGroup) page;
        int n = Math.min(pg.getChildCount(), 12);
        for (int i = 0; i < n; i++) {
            View child = pg.getChildAt(i);
            if (child == null || child.getWidth() < decorW * 0.9f || child.getHeight() < decorH * 0.9f) continue;
            Drawable bg = child.getBackground();
            if (bg instanceof ColorDrawable) {
                int color = ((ColorDrawable) bg).getColor();
                if (Color.alpha(color) == 255 && (color & 0x00FFFFFF) != 0) {
                    rememberedPageBgs.put(child, bg);
                }
            } else if (bg == null && rememberedPageBgs.containsKey(child)) {
                Drawable saved = rememberedPageBgs.get(child);
                child.setBackground(saved);
                Log.i(TAG, "restored page root background");
            }
        }
    }

    private static void clearBlackBottomBackgrounds(View v, int[] decorLoc, int decorW, int decorH,
            AppliedState state, int depth) {
        if (v == null || depth > 24 || state.clearedPageViews.size() > 80) return;
        try {
            if (v.getVisibility() == View.VISIBLE && v.getWidth() >= decorW * 0.8f) {
                int[] loc = new int[2];
                v.getLocationOnScreen(loc);
                int top = loc[1] - decorLoc[1];
                int bottom = top + v.getHeight();
                boolean coversBottomBand = bottom > decorH * 0.86f && top < decorH;
                Drawable bg = v.getBackground();
                if (coversBottomBand && bg instanceof ColorDrawable && !(v instanceof SurfaceView)) {
                    int color = ((ColorDrawable) bg).getColor();
                    if (color == 0xFF000000) {
                        if (!state.clearedPageViews.contains(v)) {
                            state.clearedPageViews.add(v);
                            state.clearedPageDrawables.add(bg);
                        }
                        // Snapchat may re-apply the black backing after a page transition;
                        // clear it again even if this view is already tracked.
                        v.setBackground(null);
                    }
                }
            }
            if (v instanceof ViewGroup) {
                ViewGroup g = (ViewGroup) v;
                int n = Math.min(g.getChildCount(), 50);
                for (int i = 0; i < n; i++) {
                    clearBlackBottomBackgrounds(g.getChildAt(i), decorLoc, decorW, decorH, state, depth + 1);
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private static void applySpotlightBlackBars(Activity activity, View root, AppliedState state) {
        if (activity == null || root == null || state == null) return;
        try {
            View sc = root.findViewById(ID_SPOTLIGHT_CONTAINER);
            if (sc == null) {
                int id = activity.getResources().getIdentifier("spotlight_container", "id", activity.getPackageName());
                if (id != 0) sc = root.findViewById(id);
            }
            if (sc == null) return;
            Drawable bg = sc.getBackground();
            if (bg instanceof ColorDrawable && ((ColorDrawable) bg).getColor() == SPOTLIGHT_BAR_COLOR) return;
            if (!state.spotlightBgChanged || state.spotlightContainer == null || state.spotlightContainer.get() != sc) {
                state.spotlightContainer = new WeakReference<>(sc);
                state.originalSpotlightBg = bg;
                state.spotlightBgChanged = true;
                String was = bg instanceof ColorDrawable
                        ? "#" + Integer.toHexString(((ColorDrawable) bg).getColor())
                        : String.valueOf(bg);
                Log.i(TAG, "Spotlight bars: background -> black (was " + was + ")");
            }
            sc.setBackground(new ColorDrawable(SPOTLIGHT_BAR_COLOR));
            sc.invalidate();
        } catch (Throwable ignored) {
        }
    }

    private static void clearBottomStripViews(Activity activity, View decor, AppliedState state) {
        try {
            int decorW = decor.getWidth();
            int decorH = decor.getHeight();
            if (decorW <= 0 || decorH <= 0) return;
            int[] decorLoc = new int[2];
            decor.getLocationOnScreen(decorLoc);
            int stripMinH = dp(activity, 2f);
            int stripMaxH = dp(activity, 26f);
            int cleared = clearBottomStripWalk(decor, decorLoc, decorW, decorH, stripMinH, stripMaxH, state);
            if (cleared > 0) {
                Log.i(TAG, "cleared bottom strip backing views=" + cleared);
                decor.invalidate();
            }
        } catch (Throwable ignored) {
        }
    }

    private static int clearBottomStripWalk(View v, int[] decorLoc, int decorW, int decorH, int minH, int maxH,
            AppliedState state) {
        int cleared = 0;
        if (v != null && v.getClass() == View.class && v.getVisibility() == View.VISIBLE) {
            int[] loc = new int[2];
            v.getLocationOnScreen(loc);
            int top = loc[1] - decorLoc[1];
            int h = v.getHeight();
            int w = v.getWidth();
            if (w >= decorW * 0.8f && h >= minH && h <= maxH && top + h >= decorH - 4 && top >= decorH - maxH - 12) {
                Drawable bg = v.getBackground();
                if (bg instanceof ColorDrawable) {
                    if (!state.clearedBottomViews.contains(v)) {
                        state.clearedBottomViews.add(v);
                        state.clearedBottomDrawables.add(bg);
                    }
                    // Re-clear if a page transition re-applies the backing drawable.
                    v.setBackground(null);
                    cleared++;
                }
            }
        }
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            int n = Math.min(g.getChildCount(), 80);
            for (int i = 0; i < n; i++) {
                cleared += clearBottomStripWalk(g.getChildAt(i), decorLoc, decorW, decorH, minH, maxH, state);
            }
        }
        return cleared;
    }

    private static View findVisibleSurface(ViewGroup group, int screenW, int screenH) {
        for (int i = 0; i < group.getChildCount(); i++) {
            View c = group.getChildAt(i);
            if (!c.isShown()) continue;
            if (c instanceof SurfaceView && c.getWidth() >= screenW * 0.7f && c.getHeight() >= screenH * 0.5f) return c;
            if (c instanceof ViewGroup) {
                View found = findVisibleSurface((ViewGroup) c, screenW, screenH);
                if (found != null) return found;
            }
        }
        return null;
    }

    private static void deactivateTabNeutralization(Activity activity) {
        List<AppliedState> snapshot;
        synchronized (applied) {
            List<AppliedState> list = applied.get(activity);
            if (list == null) return;
            snapshot = new ArrayList<>(list);
        }
        for (AppliedState state : snapshot) {
            if (!state.tabBar) continue;
            for (View helper : state.hiddenHelpers) {
                try {
                    if (helper.getVisibility() == View.INVISIBLE) helper.setVisibility(View.VISIBLE);
                } catch (Throwable ignored) {
                }
            }
            for (View anc : state.disabledAncestors) {
                try {
                    if (anc.willNotDraw()) anc.setWillNotDraw(false);
                    anc.invalidate();
                } catch (Throwable ignored) {
                }
            }
        }
    }

    private static void scanComposer(Activity activity, Window window, View decor) {
        View edit = null;
        try {
            int inputId = activity.getResources().getIdentifier("chat_input_text_field", "id", activity.getPackageName());
            if (inputId != 0) edit = decor.findViewById(inputId);
        } catch (Throwable ignored) {
        }
        if (edit == null) {
            // Some layouts expose the composer container directly by the known container id.
            View direct = decor.findViewById(ID_CHAT_INPUT);
            if (direct instanceof ViewGroup) {
                if (!direct.isShown() || direct.getWidth() <= 0 || direct.getHeight() <= 0) return;
                if (direct.getBackground() instanceof LiquidGlassBackground) return;
                applyGlass(activity, window, decor, (ViewGroup) direct, false);
            }
            return;
        }
        if (!edit.isShown() || edit.getWidth() <= 0 || edit.getHeight() <= 0) return;
        ViewGroup composer = null;
        ViewParent p = edit.getParent();
        int screenW = decor.getWidth();
        int maxBarH = dp(activity, 124f);
        int minBarH = dp(activity, 30f);
        for (int i = 0; i < 7 && p instanceof ViewGroup; i++) {
            ViewGroup pg = (ViewGroup) p;
            int w = pg.getWidth();
            int h = pg.getHeight();
            if (w >= screenW * 0.8f && h >= minBarH && h <= maxBarH) {
                if (pg.getId() == ID_CHAT_INPUT) {
                    composer = pg;
                    break;
                }
                if (composer == null || h > composer.getHeight()) composer = pg;
            }
            p = pg.getParent();
        }
        if (composer == null) return;
        if (composer.getBackground() instanceof LiquidGlassBackground) return;
        // Never treat a bar containing the tab-row map container as a composer.
        if (composer.findViewById(ID_MAP) != null) return;
        applyGlass(activity, window, decor, composer, false);
    }

    private static void applyGlass(Activity activity, Window window, View decor, ViewGroup target, boolean tabBar) {
        if (target == null || target.getWidth() <= 0 || target.getHeight() <= 0) return;
        if (target.getBackground() instanceof LiquidGlassBackground) return;
        View source = findSourceBehind(decor, target);
        AppliedState state = new AppliedState();
        state.tabBar = tabBar;
        state.originalPadding[0] = target.getPaddingLeft();
        state.originalPadding[1] = target.getPaddingTop();
        state.originalPadding[2] = target.getPaddingRight();
        state.originalPadding[3] = target.getPaddingBottom();

        int backdropColor = resolveBackdropColor(activity, decor);
        try {
            Log.i(TAG, "applying full hxreborn glass target=" + target.getClass().getSimpleName()
                    + (tabBar ? " (tab bar)" : " (chat composer)")
                    + " bounds=" + target.getWidth() + "x" + target.getHeight()
                    + " backdrop=#" + Integer.toHexString(backdropColor));
        } catch (Throwable ignored) {
        }

        List<View> tabs = tabBar ? collectTabs(target) : new ArrayList<>();
        LiquidGlassBackground bg = new LiquidGlassBackground(activity, window, target, source, backdropColor, tabBar, tabs);
        state.target = new WeakReference<>(target);
        state.background = new WeakReference<>(bg);
        if (tabBar) {
            extendCameraPreview(activity, target, state);
            clearGlassRootBg(decor, state);
        }
        if (tabBar) neutralizeNativeBackings(activity, target, state);
        makeNavigationBarTransparent(activity, window, decor, state);
        clearBottomStripViews(activity, decor, state);
        applySpotlightBlackBars(activity, decor, state);
        target.setBackground(bg);
        target.setPadding(state.originalPadding[0], state.originalPadding[1], state.originalPadding[2], state.originalPadding[3]);
        ViewParent tp = target.getParent();
        if (tp instanceof ViewGroup) ((ViewGroup) tp).setClipChildren(false);
        if (tabBar) attachTabTouch(target, bg, state);
        synchronized (applied) {
            List<AppliedState> list = applied.get(activity);
            if (list == null) {
                list = new ArrayList<>();
                applied.put(activity, list);
            }
            list.add(state);
        }
        bg.attach();
        try {
            decor.invalidate();
        } catch (Throwable ignored) {
        }
    }

    // Tab layout is intentionally left untouched: Snapchat's native outer tab containers already
    // place the five icons at uniform 264 px spacing centred on the screen (x=192,456,720,984,1248),
    // which is symmetric inside the 12 dp-inset capsule. Lens slots measure the actual icon views.

    private static void attachTabTouch(final ViewGroup tabRow, final LiquidGlassBackground bg, AppliedState state) {
        if (bg == null) return;
        List<View> tabs = collectTabs(tabRow);
        for (int i = 0; i < tabs.size(); i++) {
            final View tab = tabs.get(i);
            if (state.tabsWithTouch.contains(tab)) continue;
            tab.setOnTouchListener((v, event) -> {
                try {
                    if (event == null) return true;
                    int action = event.getActionMasked();
                    ViewParent parent = v.getParent();
                    if (action == MotionEvent.ACTION_DOWN) {
                        if (parent != null) parent.requestDisallowInterceptTouchEvent(true);
                        bg.touchDown(event.getRawX());
                        return true;
                    }
                    if (action == MotionEvent.ACTION_MOVE) {
                        if (parent != null) parent.requestDisallowInterceptTouchEvent(true);
                        bg.touchMove(event.getRawX());
                        return true;
                    }
                    if (action == MotionEvent.ACTION_UP) {
                        if (parent != null) parent.requestDisallowInterceptTouchEvent(false);
                        View target = bg.touchUp(event.getRawX(), false);
                        if (target != null) target.performClick();
                        return true;
                    }
                    if (action == MotionEvent.ACTION_CANCEL) {
                        if (parent != null) parent.requestDisallowInterceptTouchEvent(false);
                        bg.touchUp(event.getRawX(), true);
                        return true;
                    }
                } catch (Throwable ignored) {
                }
                return true;
            });
            state.tabsWithTouch.add(tab);
        }
    }

    private static void neutralizeNativeBackings(Activity activity, ViewGroup tabRow, AppliedState state) {
        View child = tabRow;
        ViewParent vp = tabRow.getParent();
        int levels = 0;
        int maxBand = dp(activity, 162f);
        while (vp instanceof ViewGroup && levels < 4) {
            ViewGroup pg = (ViewGroup) vp;
            if (pg.getHeight() <= 0 || pg.getWidth() <= 0) break;
            if (pg.getHeight() > maxBand || pg.getWidth() < tabRow.getWidth() * 0.85f) break;
            // Hide plain background helper sibling views (oua.b owns Snapchat's dark pill drawable).
            for (int i = 0; i < pg.getChildCount(); i++) {
                View c = pg.getChildAt(i);
                if (c == child) continue;
                if (c.getClass() == View.class && c.getBackground() != null && !c.hasOnClickListeners()) {
                    if (!state.hiddenHelpers.contains(c)) state.hiddenHelpers.add(c);
                    if (c.getVisibility() != View.INVISIBLE) c.setVisibility(View.INVISIBLE);
                }
            }
            // Disable custom action-bar backing onDraw (iua paints the black bar behind the pill)
            // and remove any background drawable; children keep drawing normally.
            int pl = pg.getPaddingLeft(), pt = pg.getPaddingTop(), pr = pg.getPaddingRight(), pb = pg.getPaddingBottom();
            if (pg.getBackground() != null) pg.setBackground(null);
            pg.setWillNotDraw(true);
            pg.setPadding(pl, pt, pr, pb);
            pg.setClipChildren(false);
            if (!state.disabledAncestors.contains(pg)) state.disabledAncestors.add(pg);
            child = pg;
            vp = pg.getParent();
            levels++;
        }
    }

    private static void logNativeHierarchy(View tabRow) {
        try {
            View cur = tabRow;
            int depth = 0;
            while (cur != null && depth < 8) {
                StringBuilder sb = new StringBuilder();
                sb.append("tree").append(depth).append(' ').append(cur.getClass().getName())
                        .append(" bounds=").append(cur.getLeft()).append(',').append(cur.getTop())
                        .append('-').append(cur.getRight()).append(',').append(cur.getBottom())
                        .append(" vis=").append(cur.getVisibility())
                        .append(" bg=").append(cur.getBackground() == null ? "null" : cur.getBackground().getClass().getSimpleName())
                        .append(" draw=").append(cur.isDirty() ? "dirty" : "clean");
                ViewParent vp = cur.getParent();
                if (vp instanceof ViewGroup) {
                    ViewGroup pg = (ViewGroup) vp;
                    sb.append(" parentChildren=").append(pg.getChildCount());
                    if (pg.getChildCount() <= 12) {
                        for (int i = 0; i < pg.getChildCount(); i++) {
                            View c = pg.getChildAt(i);
                            sb.append(" | k").append(i).append('=').append(c.getClass().getSimpleName())
                                    .append(" ").append(c.getLeft()).append(',').append(c.getTop())
                                    .append('-').append(c.getRight()).append(',').append(c.getBottom())
                                    .append(" v").append(c.getVisibility())
                                    .append(" bg=").append(c.getBackground() == null ? "null" : c.getBackground().getClass().getSimpleName())
                                    .append(c == cur ? " *" : "");
                        }
                    }
                    Log.i(TAG, sb.toString());
                    cur = pg;
                    depth++;
                } else {
                    Log.i(TAG, sb.toString());
                    break;
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private static void logTabStates(ViewGroup tabRow) {
        try {
            StringBuilder sb = new StringBuilder("tab states:");
            for (int i = 0; i < tabRow.getChildCount(); i++) {
                View tab = tabRow.getChildAt(i);
                sb.append(" #").append(i).append(' ').append(tab.getClass().getSimpleName())
                        .append(" desc=").append(tab.getContentDescription())
                        .append(" sel=").append(tab.isSelected())
                        .append(" act=").append(tab.isActivated())
                        .append(" click=").append(tab.hasOnClickListeners())
                        .append(" bounds=").append(tab.getLeft()).append(',').append(tab.getRight())
                        .append(" childSel=").append(anySelected(tab, 0));
            }
            Log.i(TAG, sb.toString());
        } catch (Throwable ignored) {
        }
    }

    private static boolean anySelected(View v, int depth) {
        if (v == null || depth > 5) return false;
        if (v.isSelected() || v.isActivated()) return true;
        try {
            int selectedAttr = android.R.attr.state_selected;
            for (int state : v.getDrawableState()) {
                if (state == selectedAttr) return true;
            }
        } catch (Throwable ignored) {
        }
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            int n = Math.min(g.getChildCount(), 30);
            for (int i = 0; i < n; i++) {
                if (anySelected(g.getChildAt(i), depth + 1)) return true;
            }
        }
        return false;
    }

    private static int detectSelectedIndex(ViewGroup tabRow) {
        for (int i = 0; i < tabRow.getChildCount(); i++) {
            View tab = tabRow.getChildAt(i);
            if (tab.getVisibility() == View.VISIBLE && anySelected(tab, 0)) return i;
        }
        return -1;
    }

    private static View findSourceBehind(View decor, View target) {
        View fallback = null;
        long fallbackArea = 0L;
        View best = null;
        long bestArea = 0L;
        View hova = null;
        View child = target;
        ViewParent parent = target.getParent();
        while (parent instanceof ViewGroup) {
            ViewGroup pg = (ViewGroup) parent;
            int n = pg.getChildCount();
            for (int i = 0; i < n; i++) {
                View c = pg.getChildAt(i);
                if (c == child || c == target || c.getVisibility() != View.VISIBLE) continue;
                if (c.getWidth() <= 0 || c.getHeight() <= 0) continue;
                if (c instanceof ViewGroup && containsView((ViewGroup) c, target)) continue;
                String cls = c.getClass().getName();
                if (cls.contains("HovaNavView")) hova = c;
                long area = (long) c.getWidth() * (long) c.getHeight();
                if (area > fallbackArea) {
                    fallbackArea = area;
                    fallback = c;
                }
                boolean deckSized = c.getWidth() >= target.getWidth() * 0.75f
                        && c.getHeight() >= target.getHeight() * 1.5f;
                if (deckSized && area > bestArea) {
                    bestArea = area;
                    best = c;
                }
            }
            if (pg == decor) break;
            child = pg;
            parent = pg.getParent();
        }
        if (hova != null) return hova;
        return best != null ? best : fallback;
    }

    private static boolean containsView(ViewGroup group, View target) {
        for (int i = 0; i < group.getChildCount(); i++) {
            View c = group.getChildAt(i);
            if (c == target) return true;
            if (c instanceof ViewGroup && containsView((ViewGroup) c, target)) return true;
        }
        return false;
    }

    private static void restore(Activity activity) {
        try {
            List<AppliedState> states;
            synchronized (applied) {
                states = applied.remove(activity);
            }
            if (states == null) return;
            for (AppliedState state : states) {
                LiquidGlassBackground bg = state.background == null ? null : state.background.get();
                View target = state.target == null ? null : state.target.get();
                if (bg != null) bg.detach();
                for (View tab : state.tabsWithTouch) {
                    try {
                        tab.setOnTouchListener(null);
                    } catch (Throwable ignored) {
                    }
                }
                for (View helper : state.hiddenHelpers) {
                    try {
                        helper.setVisibility(View.VISIBLE);
                    } catch (Throwable ignored) {
                    }
                }
                for (View anc : state.disabledAncestors) {
                    try {
                        anc.setWillNotDraw(false);
                        anc.invalidate();
                    } catch (Throwable ignored) {
                    }
                }
                if (target instanceof ViewGroup && state.originalChildParams != null) {
                    ViewGroup vg = (ViewGroup) target;
                    for (int i = 0; i < state.originalChildParams.size() && i < vg.getChildCount(); i++) {
                        ViewGroup.LayoutParams lp = state.originalChildParams.get(i);
                        if (lp != null) {
                            try {
                                vg.getChildAt(i).setLayoutParams(lp);
                            } catch (Throwable ignored) {
                            }
                        }
                    }
                }
                if (target != null) {
                    target.setBackground(null);
                    try {
                        target.setPadding(state.originalPadding[0], state.originalPadding[1],
                                state.originalPadding[2], state.originalPadding[3]);
                        target.setScaleX(1f);
                        target.setScaleY(1f);
                        target.setTranslationX(0f);
                    } catch (Throwable ignored) {
                    }
                    target.invalidate();
                }
                if (state.cameraAdjusted && state.originalPreviewLp != null && state.cameraPreview != null) {
                    View preview = state.cameraPreview.get();
                    if (preview != null) {
                        try {
                            preview.setLayoutParams(state.originalPreviewLp);
                        } catch (Throwable ignored) {
                        }
                    }
                }
                restoreCameraRootBg(state);
                if (state.spotlightBgChanged) {
                    try {
                        View sc = state.spotlightContainer == null ? null : state.spotlightContainer.get();
                        if (sc != null) sc.setBackground(state.originalSpotlightBg);
                    } catch (Throwable ignored) {
                    }
                    state.spotlightBgChanged = false;
                }
                if (state.navBarTransparent) {
                    try {
                        Window win = activity == null ? null : activity.getWindow();
                        if (win != null) {
                            win.setNavigationBarColor(Color.BLACK);
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                                win.setNavigationBarContrastEnforced(true);
                            }
                        }
                        if (state.navigationBarBackground != null) {
                            View navBg = state.navigationBarBackground.get();
                            if (navBg != null) navBg.setAlpha(state.originalNavBgAlpha);
                        }
                    } catch (Throwable ignored) {
                    }
                }
                for (int i = 0; i < state.clearedBottomViews.size(); i++) {
                    try {
                        View bv = state.clearedBottomViews.get(i);
                        if (bv != null) bv.setBackground(state.clearedBottomDrawables.get(i));
                    } catch (Throwable ignored) {
                    }
                }
                state.clearedBottomViews.clear();
                state.clearedBottomDrawables.clear();
                for (int i = 0; i < state.clearedPageViews.size(); i++) {
                    try {
                        View pv = state.clearedPageViews.get(i);
                        if (pv != null) pv.setBackground(state.clearedPageDrawables.get(i));
                    } catch (Throwable ignored) {
                    }
                }
                state.clearedPageViews.clear();
                state.clearedPageDrawables.clear();
            }
            Log.i(TAG, "glass removed; native Snapchat bar restored");
        } catch (Throwable ignored) {
        }
    }

    private static int resolveBackdropColor(Activity activity, View decor) {
        try {
            Drawable d = decor.getBackground();
            if (d instanceof ColorDrawable) {
                int col = ((ColorDrawable) d).getColor();
                if (Color.alpha(col) > 0) return col | 0xFF000000;
            }
        } catch (Throwable ignored) {
        }
        try {
            android.content.res.TypedArray ta = activity.getTheme().obtainStyledAttributes(new int[]{android.R.attr.windowBackground});
            try {
                Drawable d = ta.getDrawable(0);
                if (d instanceof ColorDrawable) {
                    int col = ((ColorDrawable) d).getColor();
                    if (Color.alpha(col) > 0) return col | 0xFF000000;
                }
            } finally {
                ta.recycle();
            }
        } catch (Throwable ignored) {
        }
        return 0xFF08090D;
    }

    private static int dp(Context c, float v) {
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, c.getResources().getDisplayMetrics()));
    }

    private static float dpF(Context c, float v) {
        return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, c.getResources().getDisplayMetrics());
    }

    /** Drawable hosting the full hxreborn GlassSurface + animated selected-tab lens bubble. */
    private static final class LiquidGlassBackground extends Drawable
            implements View.OnAttachStateChangeListener, ViewTreeObserver.OnPreDrawListener, TimeAnimator.TimeListener {
        private static final int BLUR_STRENGTH_DP = 14;
        private static final int TINT_COLOR = 0xFF0C0F17;
        private static final int TINT_ALPHA = 112;
        private static final int TINT_ALPHA_SURFACE = 96;
        private static final float LENS_INSET_DP = 4f;
        private static final float MIN_INDICATOR_ASPECT = 1.6f;
        private static final float LENS_MAGNIFICATION = 1.2f;
        private static final float PRESSED_BAR_GROWTH_DP = 8f;
        private static final float RUBBER_BAND_DP = 4f;
        private static final float ARRIVAL_WIDTH_FRACTION = 0.075f;

        private final Context context;
        private final Window window;
        private final ViewGroup bar;
        private final View source;
        private final int backdropColor;
        private final boolean tabBar;
        private final List<View> tabs;
        private final List<View> iconViews = new ArrayList<>();
        private final List<View> shiftedChildren = new ArrayList<>();
        private final List<Float> shiftedOriginalY = new ArrayList<>();
        private final GlassSurface surface;
        private final GlassRim lensRim;
        private final float insetX;
        private final float insetY;
        private final float lensInset;
        private final Paint lensInk = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path lensPath = new Path();
        private final RectF lensRect = new RectF();
        private final Handler mainHandler = new Handler(Looper.getMainLooper());
        private final Rect captureRect = new Rect();
        private final int[] barLoc = new int[2];
        private final int[] decorLoc = new int[2];
        private final Spring slideSpring = new Spring(1f, 1000f, 0.5f);
        private final Spring pressSpring = new Spring(1f, 1000f, 0.001f);
        private final Spring dragSpring = new Spring(1f, 300f, 0.5f);
        private final TimeAnimator indicatorAnimator = new TimeAnimator();
        private final int touchSlop;
        private Bitmap[] snapshots = new Bitmap[3];
        private int snapshotIndex;
        private boolean captureInFlight;
        private long nextCaptureAt;
        private boolean pixelCopyFailedLogged;
        private float[] slotCenters = new float[0];
        private float[] slotWidths = new float[0];
        private float lensTargetCenter = Float.NaN;
        private float downRawX;
        private boolean touching;
        private boolean draggingTouch;
        private int pressedIndex = -1;
        private int lastHoveredIndex = -1;
        private int selectedIndex = -1;
        private long suppressIconSyncUntil;
        private long nextSelectionCheckAt;
        private int width;
        private int height;
        private int capW;
        private int capH;
        private boolean shaped;
        private boolean listening;
        private boolean indicatorReady;
        private boolean iconDetectLogged;
        private boolean transparentBackdrop;

        LiquidGlassBackground(Context context, Window window, ViewGroup bar, View source, int backdropColor,
                boolean tabBar, List<View> tabs) {
            this.context = context;
            this.window = window;
            this.bar = bar;
            this.source = source;
            this.backdropColor = backdropColor;
            this.tabBar = tabBar;
            this.tabs = tabs;
            this.touchSlop = ViewConfiguration.get(context).getScaledTouchSlop();
            this.insetX = dpF(context, tabBar ? 12f : 4f);
            this.insetY = dpF(context, tabBar ? 4f : 3f);
            this.lensInset = dpF(context, LENS_INSET_DP);
            this.surface = new GlassSurface(context, BLUR_STRENGTH_DP, true);
            surface.setTint(new ColorDrawable(TINT_COLOR));
            surface.setTintAlpha(TINT_ALPHA);
            surface.setEdgeStrength(1f);
            surface.setBackdropColor(backdropColor);
            this.lensRim = GlassRim.create(context, dpF(context, 1f), 0x40FFFFFF, 0x70FFFFFF, 0.97f, -0.26f);
            if (lensRim != null) lensRim.setInnerShadow(0.15f, dpF(context, 8f));
            lensInk.setStyle(Paint.Style.FILL);
            lensInk.setColor(0x14FFFFFF);
            indicatorAnimator.setTimeListener(this);
            resolveIconViews();
        }

        void attach() {
            bar.addOnAttachStateChangeListener(this);
            if (bar.isAttachedToWindow()) onViewAttachedToWindow(bar);
        }

        void detach() {
            resetVisualTransforms();
            try {
                indicatorAnimator.cancel();
            } catch (Throwable ignored) {
            }
            try {
                bar.removeOnAttachStateChangeListener(this);
            } catch (Throwable ignored) {
            }
            onViewDetachedFromWindow(bar);
        }

        @Override
        public void onViewAttachedToWindow(View v) {
            nextCaptureAt = 0L;
            if (!listening) {
                listening = true;
                v.getViewTreeObserver().addOnPreDrawListener(this);
            }
            if (tabBar) syncSelection(false);
        }

        @Override
        public void onViewDetachedFromWindow(View v) {
            resetVisualTransforms();
            if (listening) {
                listening = false;
                try {
                    v.getViewTreeObserver().removeOnPreDrawListener(this);
                } catch (Throwable ignored) {
                }
            }
            try {
                indicatorAnimator.cancel();
            } catch (Throwable ignored) {
            }
        }

        private void resetVisualTransforms() {
            try {
                bar.setScaleX(1f);
                bar.setScaleY(1f);
                bar.setTranslationX(0f);
            } catch (Throwable ignored) {
            }
            for (View icon : iconViews) {
                try {
                    icon.setScaleX(1f);
                    icon.setScaleY(1f);
                } catch (Throwable ignored) {
                }
            }
            for (int i = 0; i < shiftedChildren.size(); i++) {
                try {
                    shiftedChildren.get(i).setTranslationY(shiftedOriginalY.get(i));
                } catch (Throwable ignored) {
                }
            }
            shiftedChildren.clear();
            shiftedOriginalY.clear();
        }

        private float layoutCenterYInBar(View v) {
            float y = v.getHeight() / 2f;
            View cur = v;
            int guard = 0;
            while (cur != null && cur != bar && guard++ < 8) {
                y += cur.getTop();
                ViewParent p = cur.getParent();
                cur = p instanceof View ? (View) p : null;
            }
            return y;
        }

        // Snapchat's icon containers are 225 px tall and sit top-aligned in the 233 px tab
        // row; their glyphs are laid out at y=83..203 (centre 143) which leaves them ~26 px
        // below the visual centre of a floating capsule centred in the row. Shift every child
        // (icon + badge) of each tab container by the same dy so icons are vertically centred
        // in the capsule and the lens bubble, without touching the native touch targets.
        private void centerTabContentVertically() {
            if (tabs.isEmpty() || bar.getHeight() <= 0) return;
            float targetY = bar.getHeight() / 2f;
            for (int i = 0; i < tabs.size(); i++) {
                View tab = tabs.get(i);
                View icon = i < iconViews.size() ? iconViews.get(i) : null;
                if (icon == null || icon.getHeight() <= 0 || !(tab instanceof ViewGroup)) continue;
                float iconCenterY = layoutCenterYInBar(icon);
                float dy = targetY - iconCenterY;
                if (Math.abs(dy) < 0.5f) continue;
                ViewGroup group = (ViewGroup) tab;
                int n = Math.min(group.getChildCount(), 12);
                for (int j = 0; j < n; j++) {
                    View child = group.getChildAt(j);
                    int idx = shiftedChildren.indexOf(child);
                    if (idx < 0) {
                        shiftedChildren.add(child);
                        shiftedOriginalY.add(child.getTranslationY());
                        idx = shiftedChildren.size() - 1;
                    }
                    float want = shiftedOriginalY.get(idx) + dy;
                    if (Math.abs(child.getTranslationY() - want) > 0.2f) {
                        try {
                            child.setTranslationY(want);
                        } catch (Throwable ignored) {
                        }
                    }
                }
            }
        }

        void setSelectedTab(int index, boolean animate, boolean fromTouch) {
            if (index < 0 || index >= tabs.size()) return;
            if (index == selectedIndex) return;
            int previous = selectedIndex;
            selectedIndex = index;
            updateSlots();
            lensTargetCenter = centerForIndex(index);
            if (previous < 0 || !indicatorReady || !animate || !animationsEnabled()) {
                slideSpring.jumpTo(lensTargetCenter);
                indicatorReady = true;
                try {
                    indicatorAnimator.cancel();
                } catch (Throwable ignored) {
                }
            } else {
                slideSpring.setTarget(lensTargetCenter);
                ensureAnimator();
            }
            invalidateSelf();
        }

        private boolean animationsEnabled() {
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) return ValueAnimator.areAnimatorsEnabled();
            } catch (Throwable ignored) {
            }
            return true;
        }

        private int detectIconSelection() {
            for (int i = 0; i < tabs.size(); i++) {
                if (isIconMarkedSelected(tabs.get(i))) return i;
            }
            return -1;
        }

        private void syncSelection(boolean animate) {
            int nativeSel = detectIconSelection();
            if (nativeSel < 0) nativeSel = detectSelectedIndex(bar);
            if (nativeSel >= 0) {
                if (nativeSel != selectedIndex) setSelectedTab(nativeSel, animate, false);
            } else if (selectedIndex < 0) {
                // Fallback until native selection state appears: default to Camera slot when present.
                int fallback = Math.min(2, Math.max(0, tabs.size() - 1));
                setSelectedTab(fallback, false, false);
            }
            if (!iconDetectLogged) {
                iconDetectLogged = true;
                Log.i(TAG, "tab selection init icon=" + detectIconSelection()
                        + " legacy=" + detectSelectedIndex(bar) + " chosen=" + selectedIndex);
            }
        }

        private void resolveIconViews() {
            iconViews.clear();
            if (!tabBar) return;
            for (View tab : tabs) {
                View icon = findIconView(tab, 0, tab.getWidth(), tab.getHeight());
                iconViews.add(icon);
                if (icon != null && icon.getWidth() > 0) {
                    try {
                        icon.setPivotX(icon.getWidth() / 2f);
                        icon.setPivotY(icon.getHeight() / 2f);
                    } catch (Throwable ignored) {
                    }
                }
            }
        }

        private boolean isFie0View(View v) {
            Class<?> c = v.getClass();
            while (c != null) {
                String n = c.getSimpleName();
                // 14.33.1.0 custom icon extends fie0; 14.37.0.56 icon views extend raf0 (f9k/qhn).
                if (n.equals("fie0") || n.equals("raf0") || n.equals("f9k") || n.equals("qhn")) return true;
                c = c.getSuperclass();
            }
            return false;
        }

        private View findIconView(View v, int depth, int tabW, int tabH) {
            if (v == null || depth > 6) return null;
            View best = null;
            long bestScore = 0L;
            if (depth > 0 && v.getVisibility() == View.VISIBLE) {
                int w = v.getWidth();
                int h = v.getHeight();
                if (w >= dp(context, 18f) && h >= dp(context, 18f)
                        && w <= tabW * 0.7f && h <= tabH * 0.9f) {
                    boolean customIcon = isFie0View(v);
                    boolean image = v instanceof android.widget.ImageView;
                    if (customIcon || image || v.getBackground() != null) {
                        long area = (long) w * (long) h;
                        long score = area * ((customIcon || image) ? 4L : 1L);
                        if (score > bestScore) {
                            bestScore = score;
                            best = v;
                        }
                    }
                }
            }
            if (v instanceof ViewGroup) {
                ViewGroup g = (ViewGroup) v;
                int n = Math.min(g.getChildCount(), 20);
                for (int i = 0; i < n; i++) {
                    View cand = findIconView(g.getChildAt(i), depth + 1, tabW, tabH);
                    if (cand != null) {
                        long score = (long) cand.getWidth() * (long) cand.getHeight();
                        if (isFie0View(cand) || cand instanceof android.widget.ImageView) score *= 4L;
                        if (score > bestScore) {
                            bestScore = score;
                            best = cand;
                        }
                    }
                }
            }
            return best;
        }

        private void updateSlots() {
            int count = tabs.size();
            if (count == 0) return;
            if (slotCenters.length != count) {
                slotCenters = new float[count];
                slotWidths = new float[count];
            }
            while (iconViews.size() < count) iconViews.add(null);
            for (int i = 0; i < count; i++) {
                View tab = tabs.get(i);
                float iconCenter;
                View icon = iconViews.get(i);
                if (icon != null && icon.getWidth() > 0) {
                    // Must seed the rect with the icon's own bounds, otherwise
                    // offsetDescendantRectToMyCoords transforms the empty (0,0) point and
                    // returns the icon's left edge as the "centre" (60 px off).
                    Rect r = new Rect(0, 0, icon.getWidth(), icon.getHeight());
                    bar.offsetDescendantRectToMyCoords(icon, r);
                    iconCenter = r.exactCenterX();
                } else {
                    iconCenter = (tab.getLeft() + tab.getRight()) / 2f;
                }
                slotCenters[i] = iconCenter - insetX;
            }
            // Derive bubble slot width from the actual spacing between icon centres.
            if (count >= 2) {
                float sum = 0f;
                for (int i = 1; i < count; i++) sum += Math.abs(slotCenters[i] - slotCenters[i - 1]);
                float spacing = sum / (count - 1);
                for (int i = 0; i < count; i++) slotWidths[i] = spacing;
            } else {
                for (int i = 0; i < count; i++) slotWidths[i] = Math.max(0, bar.getWidth() - 2f * insetX);
            }
            centerTabContentVertically();
        }

        private float centerForIndex(int idx) {
            if (idx < 0 || idx >= slotCenters.length) return capW / 2f;
            float c = slotCenters[idx];
            if (c <= 0f && idx < tabs.size()) {
                View child = tabs.get(idx);
                if (child != null) c = (child.getLeft() + child.getRight()) / 2f - insetX;
            }
            return c;
        }

        private float widthForIndex(int idx) {
            if (idx >= 0 && idx < slotWidths.length && slotWidths[idx] > 0f) return slotWidths[idx];
            return bar.getWidth() / (float) Math.max(1, tabs.size());
        }

        private float lensRestHalfWidth(int idx) {
            float restH = Math.max(1f, capH - 2f * lensInset);
            float radius = restH / 2f;
            float half = radius * MIN_INDICATOR_ASPECT;
            if (idx >= 0 && idx < iconViews.size()) {
                View icon = iconViews.get(idx);
                if (icon != null && icon.getWidth() > 0) {
                    float reach = icon.getWidth() / 2f + dpF(context, 8f);
                    float rise = Math.min(radius, icon.getHeight() / 2f);
                    half = Math.max(half, reach + radius - (float) Math.sqrt(Math.max(0f, radius * radius - rise * rise)));
                }
            }
            return Math.max(1f, Math.min(half, widthForIndex(idx) / 2f));
        }

        // ------------------------------------------------------------------ bar drag / tap gesture
        // 1:1 hxreborn behaviour: touching a tab slides the lens to it; dragging horizontally moves
        // the lens with the finger (with haptic ticks crossing tabs) and releasing over a different
        // tab opens it. Taps open the pressed tab; releasing back on the same tab snaps back.

        private void ensureAnimator() {
            if (!indicatorAnimator.isStarted()) {
                try {
                    indicatorAnimator.start();
                } catch (Throwable ignored) {
                }
            }
        }

        private float capsuleXForRawX(float rawX) {
            bar.getLocationOnScreen(barLoc);
            float scale = bar.getScaleX() > 0f ? bar.getScaleX() : 1f;
            return (rawX - barLoc[0]) / scale - insetX;
        }

        private float clampLensCenter(float capsuleX) {
            float half = lensRestHalfWidth(selectedIndex);
            float minC = lensInset + half;
            float maxC = capW - lensInset - half;
            if (maxC < minC) {
                minC = capW / 2f;
                maxC = capW / 2f;
            }
            return Math.max(minC, Math.min(maxC, capsuleX));
        }

        void touchDown(float rawX) {
            if (!tabBar || tabs.isEmpty()) return;
            downRawX = rawX;
            touching = true;
            draggingTouch = false;
            pressedIndex = nearestIndex(capsuleXForRawX(rawX));
            lastHoveredIndex = pressedIndex;
            if (pressedIndex >= 0) setSelectedTab(pressedIndex, true, true);
            ensureAnimator();
            invalidateSelf();
        }

        void touchMove(float rawX) {
            if (!tabBar || !touching) return;
            float dx = rawX - downRawX;
            if (!draggingTouch && Math.abs(dx) > touchSlop) draggingTouch = true;
            float targetCenter = clampLensCenter(capsuleXForRawX(rawX));
            lensTargetCenter = targetCenter;
            slideSpring.setTarget(targetCenter);
            if (draggingTouch) {
                dragSpring.jumpTo(dx);
                dragSpring.setTarget(0f);
                int hovered = nearestIndex(targetCenter);
                if (hovered >= 0 && hovered != lastHoveredIndex) {
                    lastHoveredIndex = hovered;
                    try {
                        bar.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
                    } catch (Throwable ignored) {
                    }
                }
            }
            ensureAnimator();
            invalidateSelf();
        }

        View touchUp(float rawX, boolean cancel) {
            if (!tabBar || !touching) return null;
            boolean wasDragging = draggingTouch;
            touching = false;
            draggingTouch = false;
            pressedIndex = -1;
            lastHoveredIndex = -1;
            dragSpring.setTarget(0f);
            int oldIdx = selectedIndex;
            int idx = cancel ? -1 : nearestIndex(capsuleXForRawX(rawX));
            if (cancel || idx < 0) {
                snapToSelected();
                ensureAnimator();
                return null;
            }
            if (wasDragging) {
                if (idx != oldIdx) {
                    setSelectedTab(idx, true, false);
                    suppressIconSyncUntil = android.os.SystemClock.uptimeMillis() + 350L;
                    ensureAnimator();
                    return tabs.get(idx);
                }
                snapToSelected();
                ensureAnimator();
                return null;
            }
            setSelectedTab(idx, true, false);
            suppressIconSyncUntil = android.os.SystemClock.uptimeMillis() + 350L;
            ensureAnimator();
            return tabs.get(idx);
        }

        private void snapToSelected() {
            if (selectedIndex >= 0) {
                lensTargetCenter = centerForIndex(selectedIndex);
                slideSpring.setTarget(lensTargetCenter);
                ensureAnimator();
                invalidateSelf();
            }
        }

        private int nearestIndex(float capsuleX) {
            if (slotCenters.length == 0) updateSlots();
            int best = -1;
            float bestDist = Float.MAX_VALUE;
            for (int i = 0; i < slotCenters.length && i < tabs.size(); i++) {
                View child = tabs.get(i);
                if (child.getVisibility() != View.VISIBLE) continue;
                float d = Math.abs(slotCenters[i] - capsuleX);
                if (d < bestDist) {
                    bestDist = d;
                    best = i;
                }
            }
            return best;
        }

        @Override
        public boolean onPreDraw() {
            if (!bar.isShown()) return true;
            if (tabBar) {
                updateSlots();
                long now = android.os.SystemClock.uptimeMillis();
                if (!touching && now >= suppressIconSyncUntil && now >= nextSelectionCheckAt) {
                    nextSelectionCheckAt = now + 120L;
                    int detected = detectIconSelection();
                    if (detected >= 0 && detected != selectedIndex) {
                        Log.i(TAG, "icon selection changed -> " + detected);
                        setSelectedTab(detected, true, false);
                    } else if (selectedIndex < 0) {
                        int fallback = Math.min(2, Math.max(0, tabs.size() - 1));
                        setSelectedTab(fallback, false, false);
                    } else if (indicatorReady) {
                        float target = centerForIndex(selectedIndex);
                        lensTargetCenter = target;
                        if (slideSpring.isAtRest() && Math.abs(slideSpring.value() - target) > 0.01f) {
                            slideSpring.setTarget(target);
                        }
                    }
                }
            }
            if (tabBar) {
                boolean wantTransparent = isCameraTabSelected();
                if (wantTransparent != transparentBackdrop) {
                    transparentBackdrop = wantTransparent;
                    surface.setTransparentBackdrop(wantTransparent);
                    surface.setTintAlpha(wantTransparent ? TINT_ALPHA_SURFACE : TINT_ALPHA);
                    invalidateSelf();
                }
            }
            long now = android.os.SystemClock.uptimeMillis();
            if (!transparentBackdrop && !captureInFlight && now >= nextCaptureAt && window != null) {
                requestSnapshot(now);
            }
            return true;
        }

        private boolean isCameraTabSelected() {
            if (!tabBar || selectedIndex < 0 || selectedIndex >= tabs.size()) return false;
            View tab = tabs.get(selectedIndex);
            if (tab == null) return false;
            if (tab.getId() == ID_TAB_CAMERA) return true;
            CharSequence cd = tab.getContentDescription();
            return cd != null && "Camera".contentEquals(cd);
        }

        private void requestSnapshot(long now) {
            try {
                if (capW <= 0 || capH <= 0 || snapshots[0] == null) return;
                final int targetIndex = (snapshotIndex + 1) % snapshots.length;
                final Bitmap target = snapshots[targetIndex];
                if (target == null || target.isRecycled()) return;
                captureInFlight = true;
                bar.getLocationOnScreen(barLoc);
                View decor = window.getDecorView();
                decor.getLocationOnScreen(decorLoc);
                int left = barLoc[0] - decorLoc[0] + Math.round(insetX);
                int top = barLoc[1] - decorLoc[1] + Math.round(insetY) - capH - dp(context, 14f);
                int maxLeft = Math.max(0, decor.getWidth() - capW);
                int maxTop = Math.max(0, decor.getHeight() - capH);
                left = Math.max(0, Math.min(maxLeft, left));
                top = Math.max(0, Math.min(maxTop, top));
                captureRect.set(left, top, left + capW, top + capH);
                PixelCopy.request(window, captureRect, target, result -> {
                    captureInFlight = false;
                    if (result == PixelCopy.SUCCESS) {
                        snapshotIndex = targetIndex;
                        surface.setBackdropSnapshot(target);
                        nextCaptureAt = 0L;
                        invalidateSelf();
                    } else {
                        nextCaptureAt = android.os.SystemClock.uptimeMillis() + 120L;
                        if (!pixelCopyFailedLogged) {
                            pixelCopyFailedLogged = true;
                            Log.w(TAG, "PixelCopy snapshot failed result=" + result);
                        }
                    }
                }, mainHandler);
            } catch (Throwable t) {
                captureInFlight = false;
                nextCaptureAt = android.os.SystemClock.uptimeMillis() + 120L;
                if (!pixelCopyFailedLogged) {
                    pixelCopyFailedLogged = true;
                    Log.w(TAG, "PixelCopy snapshot request failed", t);
                }
            }
        }

        private void applyVisualState() {
            if (!tabBar || tabs.isEmpty()) return;
            float press = Math.max(0f, Math.min(1f, pressSpring.value()));
            float denom = Math.max(1f, bar.getWidth());
            float scale = 1f + (dpF(context, PRESSED_BAR_GROWTH_DP) / denom) * press;
            if (Math.abs(bar.getScaleX() - scale) > 0.0005f || Math.abs(bar.getScaleY() - scale) > 0.0005f) {
                try {
                    bar.setPivotX(bar.getWidth() / 2f);
                    bar.setPivotY(bar.getHeight() / 2f);
                    bar.setScaleX(scale);
                    bar.setScaleY(scale);
                } catch (Throwable ignored) {
                }
            }
            float fraction = Math.max(-1f, Math.min(1f, dragSpring.value() / denom));
            float remaining = 1f - Math.abs(fraction);
            float shift = dpF(context, RUBBER_BAND_DP) * Math.signum(fraction) * (1f - remaining * remaining);
            if (Math.abs(bar.getTranslationX() - shift) > 0.01f) {
                try {
                    bar.setTranslationX(shift);
                } catch (Throwable ignored) {
                }
            }
            float lensCenterBar = slideSpring.value() + insetX;
            for (int i = 0; i < iconViews.size() && i < slotCenters.length; i++) {
                View icon = iconViews.get(i);
                if (icon == null || icon.getWidth() <= 0) continue;
                float iconCenterBar = slotCenters[i] + insetX;
                float centered = Math.max(0f, 1f - Math.abs(lensCenterBar - iconCenterBar)
                        / Math.max(1f, widthForIndex(i) * 0.5f));
                float mag = 1f + (LENS_MAGNIFICATION - 1f) * press * centered;
                if (Math.abs(icon.getScaleX() - mag) > 0.002f || Math.abs(icon.getScaleY() - mag) > 0.002f) {
                    try {
                        icon.setPivotX(icon.getWidth() / 2f);
                        icon.setPivotY(icon.getHeight() / 2f);
                        icon.setScaleX(mag);
                        icon.setScaleY(mag);
                    } catch (Throwable ignored) {
                    }
                }
            }
        }

        @Override
        public void onTimeUpdate(TimeAnimator animation, long totalTime, long deltaTime) {
            float seconds = Math.max(0f, Math.min(0.064f, deltaTime / 1000f));
            slideSpring.advance(seconds);
            boolean traveling = selectedIndex >= 0 && indicatorReady && !Float.isNaN(lensTargetCenter)
                    && Math.abs(lensTargetCenter - slideSpring.value())
                    > Math.max(1f, widthForIndex(selectedIndex) * ARRIVAL_WIDTH_FRACTION);
            pressSpring.setTarget((touching || traveling) ? 1f : 0f);
            pressSpring.advance(seconds);
            if (!touching) dragSpring.advance(seconds);
            applyVisualState();
            if (slideSpring.isAtRest() && pressSpring.isAtRest() && (touching || dragSpring.isAtRest())) {
                try {
                    indicatorAnimator.cancel();
                } catch (Throwable ignored) {
                }
            }
            invalidateSelf();
        }

        @Override
        protected void onBoundsChange(Rect bounds) {
            width = bounds.width();
            height = bounds.height();
            shape();
        }

        private void shape() {
            if (width <= 2f * insetX || height <= 2f * insetY) return;
            capW = Math.max(1, Math.round(width - insetX * 2f));
            capH = Math.max(1, Math.round(height - insetY * 2f));
            surface.setSize(capW, capH);
            surface.setBackdropOffset(insetX, insetY);
            if (snapshots[0] == null || snapshots[0].getWidth() != capW || snapshots[0].getHeight() != capH) {
                try {
                    snapshots = new Bitmap[]{
                            Bitmap.createBitmap(capW, capH, Bitmap.Config.ARGB_8888),
                            Bitmap.createBitmap(capW, capH, Bitmap.Config.ARGB_8888),
                            Bitmap.createBitmap(capW, capH, Bitmap.Config.ARGB_8888)};
                    snapshotIndex = 0;
                    surface.setBackdropSnapshot(null);
                } catch (Throwable ignored) {
                }
            }
            try {
                bar.setPivotX(bar.getWidth() / 2f);
                bar.setPivotY(bar.getHeight() / 2f);
            } catch (Throwable ignored) {
            }
            if (tabBar) updateSlots();
            if (tabBar && selectedIndex >= 0) {
                lensTargetCenter = centerForIndex(selectedIndex);
                if (!indicatorReady) {
                    slideSpring.jumpTo(lensTargetCenter);
                    indicatorReady = true;
                } else if (!indicatorAnimator.isStarted()) {
                    slideSpring.setTarget(lensTargetCenter);
                }
            }
            shaped = true;
        }

        @Override
        public void draw(Canvas canvas) {
            if (!shaped || capW <= 0 || capH <= 10) return;
            int save = canvas.save();
            canvas.translate(insetX, insetY);
            surface.drawBehind(canvas, source, bar);
            if (!tabBar) {
                // Full glass treatment for the chat composer / reply bar: soft inner glow + rim.
                surface.drawGlow(canvas, capW / 2f, 0.5f);
            }
            if (tabBar && selectedIndex >= 0 && indicatorReady) {
                float press = Math.max(0f, Math.min(1f, pressSpring.value()));
                float restH = Math.max(1f, capH - 2f * lensInset);
                float restHalf = lensRestHalfWidth(selectedIndex);
                float grow = 1f + 0.30f * press;
                float bubbleH = Math.min(capH - 1f, restH * grow);
                float bubbleW = Math.min(capW - 2f, restHalf * 2f * grow);
                float halfW = bubbleW / 2f;
                float centerX = Math.max(lensInset + halfW,
                        Math.min(capW - lensInset - halfW, slideSpring.value()));
                float left = centerX - halfW;
                float top = (capH - bubbleH) / 2f;
                lensRect.set(left, top, left + bubbleW, top + bubbleH);
                float radius = lensRect.height() / 2f;
                surface.drawGlow(canvas, lensRect.centerX(), 1f + 0.35f * press);
                lensPath.reset();
                lensPath.addRoundRect(lensRect, radius, radius, Path.Direction.CW);
                int lensSave = canvas.save();
                canvas.clipPath(lensPath);
                surface.drawInLens(canvas, lensRect, 1f);
                canvas.drawRoundRect(lensRect, radius, radius, lensInk);
                canvas.restoreToCount(lensSave);
                if (lensRim != null && canvas.isHardwareAccelerated()) {
                    lensRim.setInnerShadow(0.15f * (0.5f + 0.5f * press), dpF(context, 8f));
                    lensRim.draw(canvas, lensRect, radius, 0.95f);
                }
            }
            surface.drawEdge(canvas);
            canvas.restoreToCount(save);
        }

        @Override
        public void setAlpha(int alpha) {
        }

        @Override
        public void setColorFilter(ColorFilter colorFilter) {
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }
}
