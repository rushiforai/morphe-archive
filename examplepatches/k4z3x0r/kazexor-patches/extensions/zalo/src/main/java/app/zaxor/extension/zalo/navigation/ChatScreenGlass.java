/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.navigation;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.VectorDrawable;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.view.WindowManager;
import android.widget.AbsListView;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import app.zaxor.extension.zalo.appearance.ChatTextColor;
import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.navigation.LiquidGlassNav.GlassConfig;
import app.zaxor.extension.zalo.navigation.liquidglass.LiquidGlassView;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import app.zaxor.extension.zalo.shared.ZaloEnv;
import app.zaxor.extension.zalo.ui.ZaloUi;

/**
 * Full iOS 26 Liquid Glass surface engine for Zalo's Chat screen header & composer bar (3-piece
 * floating capsule {@link GlassStrip}), Global Search screen ({@link SearchScreenGlass}),
 * Main top bar status sync, Inbox filter bar fallback, and Zaxor Glass dialogs.
 *
 * <p>On Android 12+ (API 31+), the chat header and composer each receive a 3-piece live GPU
 * {@link GlassStrip} (left circular glass button + center refractive pill + right circular glass
 * button) sampling the live scrolling chat message list via nearest-edge clamping, while older
 * API levels or non-standard layouts gracefully fall back to a multi-layer specular
 * {@link LiquidGlassSurfaceDrawable}.
 *
 * <p>When the Chat screen's header and composer are styled directly instead of with the glass
 * strips (below Android 12, or when the strips cannot be installed, for example when Zalo's view
 * ids do not resolve: a Clone package build keeps {@code com.zing.zalo} as its resource package,
 * and {@code find} looks ids up under {@code getPackageName()}), this class sets no elevation on
 * them. The composer is a direct child of Zalo's {@code ChatFrameLayout}, which inserts its
 * children by a fixed ranking of their ids: the compose panel with the gallery picker, the in-chat
 * search bar and some banners rank after the composer, and the bottom search toolbar is added
 * after it when a search starts. Android draws a child with a higher elevation above its siblings
 * with a lower one, whatever that order says, so a raised composer stayed on top of the
 * full-screen gallery. The header sits in a wrapper of its own, and Zalo gives it its own elevation
 * there, which this class leaves alone.
 */
public final class ChatScreenGlass {
    private static final String TAG = "ChatScreenGlass";
    private static final String TAG_GLASS_UNDERLAY = "zaxor-chat-glass-underlay";
    static final String TAG_CHAT_HEADER_GLASS = "zaxor_chat_header_glass";
    static final String TAG_CHAT_COMPOSER_GLASS = "zaxor_chat_composer_glass";
    static final String TAG_SEARCH_PAGE_GLASS = "zaxor_search_page_glass";
    private static final String CHAT_ACTION_BUTTON_CLASS = "com.zing.zalo.ui.chat.actionbar.ChatViewActionBarButton";

    /**
     * Pure safe horizontal inset calculator for rounded pill/horizontal bars (ZALO-NEW-09):
     * ensures text never overflows past the rounded left/right arcs on narrow or Mini-Chat bubble widths.
     */
    public static int computeSafePillHorizontalPaddingPx(int pillHeightPx, float density) {
        float safeDensity = density > 0f ? density : 1f;
        int minPad = Math.round(10f * safeDensity);
        int maxPad = Math.round(22f * safeDensity);
        if (pillHeightPx <= 0) return minPad;
        int radiusInset = Math.round((pillHeightPx / 2f) * 0.42f);
        return Math.max(minPad, Math.min(maxPad, radiusInset));
    }

    /**
     * Pure max-width clamp for header/bar text inside a rounded horizontal pill (ZALO-NEW-09):
     * prevents Vietnamese labels from extending outside the rounded trailing arc in narrow/bubble windows.
     */
    public static int computeClampedHeaderTextMaxWidthPx(int pillRightPx, int textLeftPx, int endInsetPx) {
        int available = pillRightPx - textLeftPx - Math.max(0, endInsetPx);
        return Math.max(0, available);
    }

    /** Minimum horizontal breathing room between the middle glass pill's left rim and chat header text. */
    static final int HEADER_TITLE_START_INSET_DP = 14;
    static final int HEADER_TITLE_MAX_EXTRA_DP = 24;

    private static final Object LOCK = new Object();
    private static final WeakHashMap<View, SurfaceRecord> SURFACES = new WeakHashMap<>();
    private static final WeakHashMap<View, Boolean> CHAT_ROOTS = new WeakHashMap<>();
    private static final WeakHashMap<View, Boolean> CHAT_ATTACH_LISTENERS = new WeakHashMap<>();
    private static final WeakHashMap<ViewGroup, Boolean> CHAT_LISTS = new WeakHashMap<>();

    private ChatScreenGlass() { }

    public static boolean isChatScreenGlassEnabled(Context context) {
        return ZaxorPrefs.bool(context, ZaxorPrefs.CHAT_SCREEN_GLASS, true)
            && LiquidGlassNav.isEnabled(context);
    }

    public static boolean isSoftBlurEnabled(Context context) {
        return ZaxorPrefs.bool(context, ZaxorPrefs.LIQUID_GLASS_SOFT_BLUR, false);
    }

    public static boolean isStatusBarGlassEnabled(Context context) {
        return ZaxorPrefs.bool(context, ZaxorPrefs.LIQUID_GLASS_STATUS_BAR, true)
            && isChatScreenGlassEnabled(context);
    }

    /** Pure translucent surface color helper for unit tests and glass header/composer surfaces. */
    public static int resolveSurfaceColor(boolean dark, boolean softBlur) {
        if (dark) {
            return softBlur ? 0xC4161A22 : 0xD912161E;
        }
        return softBlur ? 0xCCF7F9FC : 0xE2FFFFFF;
    }

    /**
     * Pure GlassConfig-aware translucent surface color: maps the user's Liquid Glass tint slider
     * (0..80%) into a legible frosted surface alpha while preserving Soft Blur transparency.
     */
    public static int resolveSurfaceColor(boolean dark, boolean softBlur, GlassConfig config) {
        if (config == null) return resolveSurfaceColor(dark, softBlur);
        int baseRgb = dark ? (softBlur ? 0x161A22 : 0x12161E) : (softBlur ? 0xF7F9FC : 0xFFFFFF);
        int pct = dark ? config.tintDark : config.tintLight;
        int minAlpha = softBlur ? (dark ? 0x9E : 0xAE) : (dark ? 0xB8 : 0xC6);
        int maxAlpha = softBlur ? (dark ? 0xD8 : 0xE2) : (dark ? 0xEC : 0xF2);
        int clampedPct = Math.max(0, Math.min(GlassConfig.MAX_TINT, pct));
        int alpha = minAlpha + Math.round((maxAlpha - minAlpha) * (clampedPct / (float) GlassConfig.MAX_TINT));
        return (alpha << 24) | baseRgb;
    }

    /** Pure hairline stroke color helper for unit tests and glass borders. */
    public static int resolveHairlineColor(boolean dark, boolean softBlur) {
        if (dark) {
            return softBlur ? 0x2EFFFFFF : 0x20FFFFFF;
        }
        return softBlur ? 0x24000000 : 0x16000000;
    }

    /** Pure top specular rim highlight color for Liquid Glass sheen. */
    public static int resolveSpecularTopColor(boolean dark, boolean softBlur) {
        if (dark) {
            return softBlur ? 0x30FFFFFF : 0x24FFFFFF;
        }
        return softBlur ? 0x78FFFFFF : 0x5CFFFFFF;
    }

    /** Pure dialog blur radius (dp) for Android 12+ Window background & behind blur. */
    public static int resolveWindowBlurRadiusDp(GlassConfig config, boolean softBlur) {
        int base = config != null ? config.blurDp : GlassConfig.DEFAULT_BLUR_DP;
        int scaled = 12 + (base * 2) + (softBlur ? 4 : 0);
        return Math.max(10, Math.min(28, scaled));
    }

    /**
     * Pure horizontal pill bounds helper for the 3-piece composer strip (exposed for unit tests).
     * Returns {@code [left, right]} in strip coordinates.
     */
    public static int[] computeComposerPillBounds(int leftCenterX, int rightCenterX, int circleDiameter, int gapPx) {
        int half = circleDiameter / 2;
        int left = leftCenterX + half + gapPx + 3;
        int right = rightCenterX - half - gapPx - 3;
        return new int[] { left, Math.max(left, right) };
    }

    /**
     * Pure start-inset calculator for the chat header title/subtitle inside the 3-piece Liquid Glass
     * middle capsule so text never overlaps or clips against the left curved glass border.
     */
    public static int computeHeaderTitleExtraStartPx(int pillLeft, int contentBaseLeft, int minInsetPx, int maxExtraPx) {
        int desiredLeft = pillLeft + Math.max(0, minInsetPx);
        int needed = desiredLeft - contentBaseLeft;
        if (needed <= 0) return 0;
        return Math.min(needed, Math.max(0, maxExtraPx));
    }

    /**
     * Pure rightmost-action selector (exposed for unit tests): chooses the candidate with the largest
     * right edge ({@code left + width}) that lies in the right half of the container, avoiding false
     * hits on intermediate header slots or misplaced trailing placeholders.
     */
    public static int selectRightmostActionIndex(int[] lefts, int[] widths, int containerLeft, int containerWidth) {
        if (lefts == null || widths == null || lefts.length == 0 || lefts.length != widths.length) return -1;
        int minRight = containerWidth > 0 ? containerLeft + containerWidth / 2 : Integer.MIN_VALUE;
        int bestIdx = -1;
        int bestRight = Integer.MIN_VALUE;
        for (int i = 0; i < lefts.length; i++) {
            if (widths[i] <= 0) continue;
            int right = lefts[i] + widths[i];
            if (right > minRight && right > bestRight) {
                bestRight = right;
                bestIdx = i;
            }
        }
        return bestIdx;
    }

    /** Creates a multi-layer specular Liquid Glass drawable usable on bars, chips, and sheets. */
    public static Drawable createSurfaceDrawable(Context context, boolean dark, boolean softBlur,
            GlassConfig config, float cornerRadiusDp, boolean highLegibility) {
        int surfaceColor = resolveSurfaceColor(dark, softBlur, config);
        if (highLegibility) {
            int minA = dark ? 0xDC : 0xE8;
            int a = Math.max(minA, Color.alpha(surfaceColor));
            surfaceColor = (a << 24) | (surfaceColor & 0x00FFFFFF);
        }
        int hairlineColor = resolveHairlineColor(dark, softBlur);
        int specularTop = resolveSpecularTopColor(dark, softBlur);
        int dispersionPct = config != null ? config.dispersion : GlassConfig.DEFAULT_DISPERSION;
        float radiusPx = cornerRadiusDp > 0f ? ZaloUi.px(context, cornerRadiusDp) : 0f;
        float strokePx = Math.max(1f, ZaloUi.px(context, 0.9f));
        return new LiquidGlassSurfaceDrawable(surfaceColor, hairlineColor, specularTop,
            dispersionPct, radiusPx, strokePx, dark);
    }

    /**
     * Applies glossy Liquid Glass styling and Android 12+ hardware window blur-behind to a Zaxor
     * dialog container while preserving crisp readability on every Android version.
     */
    public static void applyDialogGlass(Dialog dialog, View box, Context context, boolean dark) {
        if (dialog == null || box == null || context == null) return;
        if (!LiquidGlassNav.isEnabled(context)) return;
        try {
            GlassConfig config = GlassConfig.fromPrefs(context);
            boolean softBlur = isSoftBlurEnabled(context);
            box.setBackground(createSurfaceDrawable(context, dark, softBlur, config, 18f, true));
            if (Build.VERSION.SDK_INT >= 21) {
                box.setClipToOutline(true);
                box.setElevation(ZaloUi.px(context, 10));
            }
            Window window = dialog.getWindow();
            if (window != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                int blurPx = ZaloUi.px(context, resolveWindowBlurRadiusDp(config, softBlur));
                try {
                    window.addFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND);
                    WindowManager.LayoutParams lp = window.getAttributes();
                    if (lp != null) {
                        lp.setBlurBehindRadius(blurPx);
                        window.setAttributes(lp);
                    }
                    window.setBackgroundBlurRadius(blurPx);
                } catch (RuntimeException | LinkageError ignored) {
                    // OEM disabled cross-window hardware blur; specular drawable still renders cleanly.
                }
            }
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.CHAT_SCREEN_GLASS, TAG, "applyDialogGlass failed", failure);
        }
    }

    /** Hooked on {@code ChatView.o5} root view return. */
    public static void attachChat(View root) {
        if (root == null) return;
        try {
            Context context = root.getContext();
            ChatBubbleGlass.onChatHook();
            ChatTextColor.syncFromPrefs(context);
            boolean needListener;
            synchronized (LOCK) {
                CHAT_ROOTS.put(root, Boolean.TRUE);
                needListener = !CHAT_ATTACH_LISTENERS.containsKey(root);
                if (needListener) {
                    CHAT_ATTACH_LISTENERS.put(root, Boolean.TRUE);
                }
            }
            if (needListener) {
                // Deferred attachment (e.g. Mini Chat / HostFrameLayout or Fragment transitions) often
                // returns from ChatView.o5 before root.isAttachedToWindow() is true; run styleChatRoot
                // synchronously on attach so Frame 0 never flashes a raw dark header bar (#78, #115).
                root.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
                    @Override public void onViewAttachedToWindow(View v) {
                        styleChatRoot(v);
                    }

                    @Override public void onViewDetachedFromWindow(View v) { }
                });
            }
            if (root.isAttachedToWindow()) {
                styleChatRoot(root);
            }
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.CHAT_SCREEN_GLASS, TAG, "attachChat failed", failure);
        }
    }

    /** Hooked on {@code SearchGlobalView.o5} & {@code GlobalSearchViewV3.o5} root view return. */
    public static void attachSearch(View root) {
        if (root == null) return;
        try {
            Context context = root.getContext();
            if (!isChatScreenGlassEnabled(context)) return;
            root.post(() -> {
                if (!root.isAttachedToWindow()) return;
                if (!SearchScreenGlass.attach(root)) {
                    styleSearchRoot(root);
                }
            });
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.CHAT_SCREEN_GLASS, TAG, "attachSearch failed", failure);
        }
    }

    /** Called by {@link LiquidGlassNav} to keep the main status bar transparent & themed. */
    public static void attachMainTopBar(View mainFrame, View pager) {
        if (mainFrame == null) return;
        try {
            Context context = mainFrame.getContext();
            if (!isChatScreenGlassEnabled(context)) return;
            mainFrame.post(() -> {
                if (!mainFrame.isAttachedToWindow()) return;
                if (mainFrame.findViewWithTag(LiquidGlassNav.TAG_SEARCH_GLASS) == null) {
                    View actionBar = findViewByClassSuffix(mainFrame, "ZdsActionBar");
                    if (actionBar != null) {
                        applyGlassToTarget(actionBar, pager, false, true);
                    }
                }
                applyTransparentStatusBar(mainFrame);
            });
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.CHAT_SCREEN_GLASS, TAG, "attachMainTopBar failed", failure);
        }
    }

    /** Live-refreshes every active glass surface, glass chat bubbles, and status bar after settings changes. */
    public static void refreshAll(Context context) {
        if (context == null) return;
        ChatTextColor.syncFromPrefs(context);
        List<SurfaceRecord> snapshot = new ArrayList<>();
        List<View> chatRoots = new ArrayList<>();
        List<ViewGroup> chatLists = new ArrayList<>();
        synchronized (LOCK) {
            for (SurfaceRecord record : SURFACES.values()) {
                if (record != null && record.target.get() != null) {
                    snapshot.add(record);
                }
            }
            for (View root : CHAT_ROOTS.keySet()) {
                if (root != null) chatRoots.add(root);
            }
            for (ViewGroup vg : CHAT_LISTS.keySet()) {
                if (vg != null) chatLists.add(vg);
            }
        }
        Handler main = new Handler(Looper.getMainLooper());
        main.post(() -> {
            ChatTextColor.syncFromPrefs(context);
            boolean enabled = isChatScreenGlassEnabled(context);
            if (!isStatusBarGlassEnabled(context)) GlassStatusBar.restoreAll();
            boolean bubbleOn = ChatBubbleGlass.isEnabled(context);
            for (SurfaceRecord record : snapshot) {
                View target = record.target.get();
                if (target == null || !target.isAttachedToWindow()) continue;
                try {
                    if (!enabled) {
                        revertSurface(target, record);
                    } else {
                        View backdrop = record.backdrop != null ? record.backdrop.get() : null;
                        applyGlassToTarget(target, backdrop, record.rounded, record.raised);
                        applyTransparentStatusBar(target);
                    }
                } catch (Throwable failure) {
                    ZaxorLog.swallowedOnce(Patch.CHAT_SCREEN_GLASS, TAG, "refreshAll surface failed", failure);
                }
            }
            for (View root : chatRoots) {
                if (root == null || !root.isAttachedToWindow()) continue;
                View scroller = resolveChatScroller(root);
                if (scroller instanceof ViewGroup) {
                    boolean added;
                    synchronized (LOCK) {
                        added = !CHAT_LISTS.containsKey(scroller);
                    }
                    if (added) {
                        attachBubbleGlassObserver((ViewGroup) scroller);
                        if (!chatLists.contains(scroller)) {
                            chatLists.add((ViewGroup) scroller);
                        }
                    }
                }
                if (enabled && snapshot.isEmpty()) {
                    styleChatRoot(root);
                }
            }
            for (ViewGroup list : chatLists) {
                if (list == null || !list.isAttachedToWindow()) continue;
                if (bubbleOn) {
                    ChatBubbleGlass.apply(list, ZaloUi.isDarkMode(list.getContext(), list));
                } else {
                    ChatBubbleGlass.restore(list);
                }
            }
        });
    }

    /**
     * Applies a flicker-free transparent status bar matching the active Light/Dark theme
     * when Liquid Glass is enabled, eliminating solid-bar seams above glass headers.
     */
    public static void applyTransparentStatusBar(View anchor) {
        if (anchor == null || !anchor.isAttachedToWindow() || !anchor.isShown() || !anchor.hasWindowFocus()) return;
        Context context = anchor.getContext();
        boolean enabled = isStatusBarGlassEnabled(context);
        Activity activity = ZaloEnv.activityOf(context);
        if (activity == null || activity.isFinishing()) return;
        Window window = activity.getWindow();
        if (window == null || anchor.getWindowToken() != window.getDecorView().getWindowToken()) return;
        try {
            if (enabled) GlassStatusBar.apply(window, anchor, !ZaloUi.isDarkMode(context, anchor));
            else GlassStatusBar.restore(window);
        } catch (RuntimeException | LinkageError ignored) { }
    }

    // ==================== shared view helpers (package-private for SearchScreenGlass) ====================

    static View find(View root, String idName) {
        if (root == null || idName == null) return null;
        String pkg = root.getContext().getPackageName();
        int id = root.getResources().getIdentifier(idName, "id", pkg);
        if (id == 0 && !"com.zing.zalo".equals(pkg)) {
            id = root.getResources().getIdentifier(idName, "id", "com.zing.zalo");
        }
        return id == 0 ? null : root.findViewById(id);
    }

    static void clearBackground(View view) {
        if (view == null || view.getBackground() == null) return;
        int l = view.getPaddingLeft();
        int t = view.getPaddingTop();
        int r = view.getPaddingRight();
        int b = view.getPaddingBottom();
        view.setBackground(null);
        view.setPadding(l, t, r, b);
    }

    static View headerButton(View header, String methodName) {
        if (header == null || methodName == null) return null;
        try {
            Method method = header.getClass().getMethod(methodName);
            Object result = method.invoke(header);
            return result instanceof View ? (View) result : null;
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            return null;
        }
    }

    // ==================== 3-piece Chat Screen GlassStrip ====================

    private static View resolveChatScroller(View root) {
        View chatList = find(root, "chatlinelist");
        return chatList != null ? chatList : findFirstScroller(root);
    }

    private static void styleChatRoot(View root) {
        if (root == null || !root.isAttachedToWindow()) return;
        Context context = root.getContext();
        ChatTextColor.syncFromPrefs(context);
        View scroller = resolveChatScroller(root);
        // Bubbles have their own switch and must not depend on optional chrome setup succeeding.
        if (scroller instanceof ViewGroup) {
            attachBubbleGlassObserver((ViewGroup) scroller);
        }
        if (isChatScreenGlassEnabled(context)) {
            boolean stripInstalled = installChatGlassStrips(root, scroller);
            if (!stripInstalled) {
                View actionBar = find(root, "zds_action_bar");
                if (actionBar == null) actionBar = findViewByClassSuffix(root, "ZdsActionBar");
                View composer = find(root, "chat_input_bar_container");
                if (composer == null) composer = findViewByClassSuffix(root, "ChatInputBar");
                if (actionBar != null) {
                    View backdrop = isValidBackdrop(actionBar, scroller) ? scroller : null;
                    applyGlassToTarget(actionBar, backdrop, false, false);
                }
                if (composer != null) {
                    View backdrop = isValidBackdrop(composer, scroller) ? scroller : null;
                    applyGlassToTarget(composer, backdrop, true, false);
                }
            }
            applyTransparentStatusBar(root);
        }
    }

    private static boolean installChatGlassStrips(View root, View scroller) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S || scroller == null) return false;
        View header = find(root, "zds_action_bar");
        if (header == null) header = findViewByClassSuffix(root, "ZdsActionBar");
        View composerView = find(root, "chat_input_bar_container");
        if (header == null || !(header.getParent() instanceof ViewGroup) || !(composerView instanceof FrameLayout)) {
            return false;
        }
        ViewGroup headerParent = (ViewGroup) header.getParent();
        if (!(headerParent instanceof FrameLayout) && !(headerParent instanceof RelativeLayout)) {
            return false;
        }
        if (!isValidBackdrop(header, scroller) || !isValidBackdrop(composerView, scroller)) {
            return false;
        }
        if (headerParent.findViewWithTag(TAG_CHAT_HEADER_GLASS) != null) {
            return true;
        }

        final View emojiBtn = find(composerView, "new_chat_input_btn_chat_emoji");
        final View galleryBtn = find(composerView, "new_chat_input_btn_show_gallery");
        final View sendBtn = find(composerView, "new_chat_input_btn_chat_send");
        final View inputView = find(composerView, "chatinput_text");
        if (emojiBtn == null || inputView == null || (galleryBtn == null && sendBtn == null)) {
            return false;
        }

        final FrameLayout composerHost = (FrameLayout) composerView;
        final SearchScreenGlass.SearchBackgrounds glassBackgrounds = new SearchScreenGlass.SearchBackgrounds();
        final SearchScreenGlass.SearchTextColors editorColors = new SearchScreenGlass.SearchTextColors();
        final GlassStrip headerStrip = new GlassStrip(headerParent, scroller, TAG_CHAT_HEADER_GLASS);
        final GlassStrip composerStrip = new GlassStrip(composerHost, scroller, TAG_CHAT_COMPOSER_GLASS);
        final ComposerEditorStyle editorStyle = new ComposerEditorStyle(
            inputView instanceof TextView ? (TextView) inputView : null, scroller);
        final ComposerActionStyle actionStyle = new ComposerActionStyle();

        final View attachBtn = find(composerView, "new_chat_input_btn_attach");
        final View voiceBtn = find(composerView, "new_chat_input_btn_show_voice");
        final View headerRef = header;
        final View initialBack = headerButton(header, "getLeadingButton");
        final View initialTitle = headerButton(header, "getMiddleTitleItem");
        final View initialSubtitle = headerButton(header, "getMiddleSubTitleItem");
        final float density = composerView.getResources().getDisplayMetrics().density;
        final HeaderGlassStyle headerStyle = new HeaderGlassStyle();
        final WeakHashMap<View, int[]> headerStartPaddings = new WeakHashMap<>();
        final int[] actionBtnLoc = new int[2];
        final int[] titleLoc = new int[2];

        final ViewTreeObserver.OnPreDrawListener preDraw = () -> {
            Context ctx = root.getContext();
            if (!isChatScreenGlassEnabled(ctx)) {
                headerStrip.hide();
                composerStrip.hide();
                glassBackgrounds.restore();
                editorColors.restore();
                editorStyle.restore();
                actionStyle.restore();
                headerStyle.restore();
                restoreHeaderStartPaddings(headerStartPaddings);
                return true;
            }
            boolean dark = ZaloUi.isDarkMode(ctx, root);
            View backBtn = initialBack != null && initialBack.isShown()
                ? initialBack : headerButton(headerRef, "getLeadingButton");
            View title = initialTitle != null && initialTitle.isShown()
                ? initialTitle : headerButton(headerRef, "getMiddleTitleItem");
            View subtitle = initialSubtitle != null && initialSubtitle.isShown()
                ? initialSubtitle : headerButton(headerRef, "getMiddleSubTitleItem");
            View rightHeaderBtn = findHeaderRightButton(headerRef, backBtn, title, subtitle);

            if (headerRef.isShown() && headerRef.getWidth() > 0 && headerRef.getHeight() > 0) {
                headerStrip.header(backBtn, title, rightHeaderBtn);
                if (backBtn != null && backBtn.isShown() && headerStrip.hasCenterPill()) {
                    alignHeaderTitleInset(
                        headerRef, backBtn, rightHeaderBtn, title, subtitle,
                        headerStrip.centerPillLeftInWindow(), density, headerStartPaddings, titleLoc);
                }
                glassBackgrounds.clear(headerRef);
                glassBackgrounds.clear(headerParent);
                if (root.hasWindowFocus()) {
                    LiquidGlassNav.applySearchStatusBar(headerRef);
                }
                if (!dark) {
                    headerStyle.title(title, density, false);
                    headerStyle.title(subtitle, density, true);
                    tintHeaderActionControls(headerRef, backBtn, title, subtitle,
                        LiquidGlassNav.resolveAccentColor(false), headerStyle);
                } else {
                    headerStyle.restore();
                }
            } else {
                headerStrip.hide();
                headerStyle.restore();
                restoreHeaderStartPaddings(headerStartPaddings);
            }

            if (inputView.isShown() && emojiBtn.isShown() && inputView.getHeight() > 0) {
                View richTextBtn = composerHost.findViewWithTag("zaxor_rich_text_aa");
                View rightAction = pickActiveRightAction(sendBtn, galleryBtn, voiceBtn, attachBtn, actionBtnLoc, actionStyle);
                if (rightAction != null && rightAction.isShown() && rightAction.getWidth() > 0) {
                    editorStyle.apply();
                    actionStyle.compact(attachBtn, richTextBtn, voiceBtn, galleryBtn, sendBtn);
                    alignRightActionSymmetrically(composerStrip, emojiBtn, rightAction, density, actionBtnLoc, actionStyle);
                    composerStrip.composer(emojiBtn, inputView, rightAction);
                    glassBackgrounds.clear(composerHost);
                    clearComposerSeparator(composerHost, glassBackgrounds);
                    if (!dark && inputView instanceof TextView) {
                        TextView tv = (TextView) inputView;
                        if (isPaleColor(tv.getCurrentTextColor())) {
                            editorColors.setText(tv, LiquidGlassNav.LIGHT_HEADER_INK);
                        }
                        if (isPaleColor(tv.getCurrentHintTextColor())) {
                            editorColors.setHint(tv, LiquidGlassNav.LIGHT_HEADER_HINT);
                        }
                    } else if (dark) {
                        editorColors.restore();
                    }
                    if (composerHost.getParent() instanceof FrameLayout) {
                        FrameLayout outer = (FrameLayout) composerHost.getParent();
                        if (outer.getChildCount() == 1) {
                            glassBackgrounds.clear(outer);
                        }
                    }
                    View walk = inputView;
                    while (walk != null && walk != composerHost) {
                        glassBackgrounds.clear(walk);
                        ViewParent p = walk.getParent();
                        walk = p instanceof View ? (View) p : null;
                    }
                } else {
                    composerStrip.hide();
                    editorStyle.restore();
                    actionStyle.restore();
                }
            } else {
                composerStrip.hide();
                editorStyle.restore();
                actionStyle.restore();
            }
            return true;
        };

        root.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override public void onViewAttachedToWindow(View v) {
                ViewTreeObserver vto = v.getViewTreeObserver();
                if (vto != null && vto.isAlive()) {
                    vto.removeOnPreDrawListener(preDraw);
                    vto.addOnPreDrawListener(preDraw);
                }
            }

            @Override public void onViewDetachedFromWindow(View v) {
                glassBackgrounds.restore();
                editorColors.restore();
                editorStyle.restore();
                actionStyle.restore();
                headerStyle.restore();
                restoreHeaderStartPaddings(headerStartPaddings);
                ViewTreeObserver vto = v.getViewTreeObserver();
                if (vto != null && vto.isAlive()) {
                    vto.removeOnPreDrawListener(preDraw);
                }
            }
        });
        if (root.isAttachedToWindow()) {
            ViewTreeObserver vto = root.getViewTreeObserver();
            if (vto != null && vto.isAlive()) {
                vto.addOnPreDrawListener(preDraw);
            }
        }
        return true;
    }

    static final class ComposerEditorStyle {
        private final TextView editor;
        private final View scroller;
        private int stockOverscroll = -1;
        private boolean stockRelative;
        private int stockStart;
        private int stockEnd;
        private int appliedStart;
        private int appliedEnd;
        private int requestedStart;
        private int requestedEnd;
        private boolean hasPadding;
        private int appliedDirection;

        ComposerEditorStyle(TextView editor, View scroller) {
            this.editor = editor;
            this.scroller = scroller;
        }

        void apply() {
            if (scroller.getOverScrollMode() != View.OVER_SCROLL_NEVER) {
                stockOverscroll = scroller.getOverScrollMode();
                scroller.setOverScrollMode(View.OVER_SCROLL_NEVER);
            }
            if (editor == null) return;
            int direction = editor.getLayoutDirection();
            if (hasPadding && direction != appliedDirection && !stockRelative) {
                int previousStart = stockStart;
                stockStart = stockEnd;
                stockEnd = previousStart;
            }
            int start = editor.getPaddingStart();
            int end = editor.getPaddingEnd();
            boolean maintain = hasPadding && editor.isPaddingRelative();
            if (!maintain) stockRelative = editor.isPaddingRelative();
            if (!maintain || start != appliedStart) stockStart = start;
            if (!maintain || end != appliedEnd) stockEnd = end;
            float density = editor.getResources().getDisplayMetrics().density;
            int safe = computeSafePillHorizontalPaddingPx(editor.getHeight(), density);
            int insetStart = stockStart + Math.max(Math.round(9f * density) + 8, safe);
            int insetEnd = stockEnd + Math.max(Math.round(8f * density), safe);
            if (!maintain || start != appliedStart || end != appliedEnd
                    || insetStart != requestedStart || insetEnd != requestedEnd) {
                editor.setPaddingRelative(insetStart, editor.getPaddingTop(), insetEnd, editor.getPaddingBottom());
                requestedStart = insetStart;
                requestedEnd = insetEnd;
                appliedStart = editor.getPaddingStart();
                appliedEnd = editor.getPaddingEnd();
            }
            hasPadding = true;
            appliedDirection = direction;
        }

        void restore() {
            if (stockOverscroll != -1 && scroller.getOverScrollMode() == View.OVER_SCROLL_NEVER)
                scroller.setOverScrollMode(stockOverscroll);
            stockOverscroll = -1;
            if (editor == null) return;
            if (hasPadding && editor.isPaddingRelative()) {
                int currentStart = editor.getPaddingStart();
                int currentEnd = editor.getPaddingEnd();
                if (currentStart == appliedStart || currentEnd == appliedEnd) {
                    boolean rtl = editor.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;
                    boolean flipped = editor.getLayoutDirection() != appliedDirection;
                    int start = currentStart == appliedStart ? (!stockRelative && flipped ? stockEnd : stockStart) : currentStart;
                    int end = currentEnd == appliedEnd ? (!stockRelative && flipped ? stockStart : stockEnd) : currentEnd;
                    int top = editor.getPaddingTop();
                    int bottom = editor.getPaddingBottom();
                    if (stockRelative || currentStart != appliedStart || currentEnd != appliedEnd)
                        editor.setPaddingRelative(start, top, end, bottom);
                    else
                        editor.setPadding(rtl ? end : start, top, rtl ? start : end, bottom);
                }
            }
            hasPadding = false;
        }
    }

    static final class ComposerActionStyle {
        private static final class Width {
            final LinearLayout.LayoutParams params;
            final int original;
            final int compact;

            Width(LinearLayout.LayoutParams params, int original, int compact) {
                this.params = params;
                this.original = original;
                this.compact = compact;
            }
        }

        private final WeakHashMap<View, Width> widths = new WeakHashMap<>();
        private View shifted;
        private float originalTranslation;
        private float appliedTranslation;
        private int appliedOffset;

        void compact(View... views) {
            for (var entries = widths.entrySet().iterator(); entries.hasNext();) {
                Map.Entry<View, Width> entry = entries.next();
                View previous = entry.getKey();
                boolean retained = false;
                for (View current : views) {
                    if (current == previous) { retained = true; break; }
                }
                if (!retained) {
                    restoreWidth(previous, entry.getValue());
                    entries.remove();
                }
            }
            for (View view : views) {
                if (view == null || !(view.getLayoutParams() instanceof LinearLayout.LayoutParams params)) continue;
                int compact = Math.round(40f * view.getResources().getDisplayMetrics().density);
                // Zalo pads the mic wider than the others; narrowing past the padding shrinks its icon.
                if (view instanceof android.widget.ImageView image && image.getDrawable() != null) {
                    compact = Math.max(compact, view.getPaddingLeft() + view.getPaddingRight()
                        + image.getDrawable().getIntrinsicWidth());
                }
                Width previous = widths.get(view);
                boolean owned = previous != null && previous.params == params && previous.compact == params.width;
                if (params.width == compact) {
                    if (!owned) widths.remove(view);
                    continue;
                }
                widths.put(view, new Width(params, owned ? previous.original : params.width, compact));
                params.width = compact;
                view.setLayoutParams(params);
            }
        }

        int offset(View view) {
            return view != null && view == shifted && view.getTranslationX() == appliedTranslation
                ? appliedOffset : 0;
        }

        void shift(View view, int offset) {
            if (shifted != view || offset == 0) restoreTranslation();
            if (view == null || offset == 0) return;
            if (offset(view) == 0) originalTranslation = view.getTranslationX();
            float next = originalTranslation + offset;
            if (view.getTranslationX() != next) view.setTranslationX(next);
            shifted = view;
            appliedTranslation = next;
            appliedOffset = offset;
        }

        private void restoreTranslation() {
            if (shifted != null && offset(shifted) != 0) shifted.setTranslationX(originalTranslation);
            shifted = null;
            appliedOffset = 0;
        }

        void restore() {
            restoreTranslation();
            for (Map.Entry<View, Width> entry : widths.entrySet()) {
                restoreWidth(entry.getKey(), entry.getValue());
            }
            widths.clear();
        }

        private static void restoreWidth(View view, Width width) {
            if (view != null && view.getLayoutParams() == width.params && width.params.width == width.compact) {
                width.params.width = width.original;
                view.setLayoutParams(width.params);
            }
        }
    }

    /** Pure symmetric shift calculation for the trailing composer icon (unit-tested). */
    public static int computeSymmetricRightShift(
            int containerWidth, int leftCenterX, int rawRightCenterX, int maxShiftPx) {
        if (containerWidth <= 0 || leftCenterX <= 0 || rawRightCenterX <= 0 || maxShiftPx <= 0) return 0;
        int targetRightCenterX = containerWidth - leftCenterX;
        int shift = targetRightCenterX - rawRightCenterX;
        if (shift <= 1) return 0;
        return Math.min(shift, maxShiftPx);
    }

    private static void alignRightActionSymmetrically(
            View container, View leftBtn, View rightBtn, float density, int[] loc, ComposerActionStyle style) {
        int containerWidth = container.getWidth();
        if (containerWidth <= 0) {
            style.shift(null, 0);
            return;
        }
        container.getLocationInWindow(loc);
        int originX = loc[0];
        leftBtn.getLocationInWindow(loc);
        int leftCenterX = (loc[0] - originX) + leftBtn.getWidth() / 2;
        rightBtn.getLocationInWindow(loc);
        int rawRightCenterX = (loc[0] - originX) + rightBtn.getWidth() / 2 - style.offset(rightBtn);
        int shift = computeSymmetricRightShift(
                containerWidth, leftCenterX, rawRightCenterX, Math.round(36f * density));
        style.shift(rightBtn, shift);
    }

    private static View pickActiveRightAction(
            View sendBtn, View galleryBtn, View voiceBtn, View attachBtn, int[] loc, ComposerActionStyle style) {
        if (sendBtn != null && sendBtn.isShown() && sendBtn.getWidth() > 0) return sendBtn;
        View[] candidates = new View[] { galleryBtn, voiceBtn, attachBtn };
        View rightmost = null;
        int bestRight = Integer.MIN_VALUE;
        for (View v : candidates) {
            if (v == null || !v.isShown() || v.getWidth() <= 0) continue;
            v.getLocationInWindow(loc);
            int right = loc[0] + v.getWidth() - style.offset(v);
            if (right > bestRight) {
                bestRight = right;
                rightmost = v;
            }
        }
        return rightmost;
    }

    /**
     * Resolves the true rightmost visible trailing action button in Zalo's chat {@code ZdsActionBar}
     * without stopping early on an intermediate {@code getTrailingButton()} slot.
     */
    private static View findHeaderRightButton(View header, View backBtn, View title, View subtitle) {
        if (header == null || !header.isShown() || header.getWidth() <= 0) return null;
        int[] headerLoc = new int[2];
        header.getLocationInWindow(headerLoc);
        int headerLeft = headerLoc[0];
        int headerWidth = header.getWidth();
        View titleContainer = resolveTitleContainer(header, backBtn, title, subtitle);

        List<View> candidates = new ArrayList<>(8);
        View trailing = headerButton(header, "getTrailingButton");
        if (trailing != null && trailing.isShown() && trailing.getWidth() > 0
                && trailing != backBtn && trailing != title && trailing != subtitle) {
            candidates.add(trailing);
        }
        if (header instanceof ViewGroup) {
            collectHeaderRightCandidates((ViewGroup) header, backBtn, title, subtitle, titleContainer, candidates);
        }
        if (candidates.isEmpty()) return null;

        int n = candidates.size();
        int[] lefts = new int[n];
        int[] widths = new int[n];
        int[] loc = new int[2];
        for (int i = 0; i < n; i++) {
            View c = candidates.get(i);
            c.getLocationInWindow(loc);
            lefts[i] = loc[0];
            widths[i] = c.getWidth();
        }
        int best = selectRightmostActionIndex(lefts, widths, headerLeft, headerWidth);
        return best >= 0 ? candidates.get(best) : candidates.get(0);
    }

    private static void collectHeaderRightCandidates(
            ViewGroup group,
            View backBtn,
            View title,
            View subtitle,
            View titleContainer,
            List<View> out
    ) {
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (!child.isShown() || child.getWidth() <= 0 || child instanceof LiquidGlassView) continue;
            if (child == backBtn || child == title || child == subtitle || child == titleContainer) continue;
            if (CHAT_ACTION_BUTTON_CLASS.equals(child.getClass().getName())) {
                out.add(child);
                continue;
            }
            if (child instanceof ViewGroup) {
                ViewGroup vg = (ViewGroup) child;
                if (vg.getChildCount() == 0 && vg.isClickable()) {
                    out.add(vg);
                } else {
                    collectHeaderRightCandidates(vg, backBtn, title, subtitle, titleContainer, out);
                }
            } else if (child instanceof ImageView || (child instanceof TextView && child.isClickable())) {
                out.add(child);
            }
        }
    }

    private static View resolveTitleContainer(View headerRef, View backBtn, View title, View subtitle) {
        if (title == null) return null;
        View cur = title;
        while (cur.getParent() instanceof ViewGroup && cur.getParent() != headerRef) {
            ViewGroup p = (ViewGroup) cur.getParent();
            if (backBtn != null && isAncestorOf(p, backBtn)) break;
            if (containsChatActionButton(p)) break;
            cur = p;
        }
        return cur != title ? cur : null;
    }

    private static boolean containsChatActionButton(ViewGroup group) {
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (CHAT_ACTION_BUTTON_CLASS.equals(child.getClass().getName())) return true;
            if (child instanceof ViewGroup && containsChatActionButton((ViewGroup) child)) return true;
        }
        return false;
    }

    private static boolean isPaleColor(int argb) {
        int r = (argb >> 16) & 0xFF;
        int g = (argb >> 8) & 0xFF;
        int b = argb & 0xFF;
        return (r * 299 + g * 587 + b * 114) / 1000 > 180;
    }

    static final class HeaderGlassStyle {
        private static final class Shadow {
            final float radius, dx, dy;
            final int color;

            Shadow(float radius, float dx, float dy, int color) {
                this.radius = radius;
                this.dx = dx;
                this.dy = dy;
                this.color = color;
            }

            static Shadow read(TextView view) {
                return new Shadow(view.getShadowRadius(), view.getShadowDx(), view.getShadowDy(), view.getShadowColor());
            }

            boolean matches(TextView view) {
                return radius == view.getShadowRadius() && dx == view.getShadowDx()
                    && dy == view.getShadowDy() && color == view.getShadowColor();
            }

            void apply(TextView view) { view.setShadowLayer(radius, dx, dy, color); }
        }

        private static final class Applied<T> {
            final T original, value;
            final int color;

            Applied(T original, T value, int color) {
                this.original = original;
                this.value = value;
                this.color = color;
            }
        }
        private final SearchScreenGlass.SearchTextColors titleColors = new SearchScreenGlass.SearchTextColors();
        private final WeakHashMap<TextView, Applied<Shadow>> shadows = new WeakHashMap<>();
        private final WeakHashMap<TextView, Applied<ColorStateList>> compoundTints = new WeakHashMap<>();
        private final WeakHashMap<ImageView, Applied<ColorFilter>> imageFilters = new WeakHashMap<>();
        private final WeakHashMap<Drawable, Applied<ColorFilter>> drawableFilters = new WeakHashMap<>();

        void title(View view, float density, boolean muted) {
            if (!(view instanceof TextView text)) return;
            int ink = muted ? LiquidGlassNav.LIGHT_HEADER_HINT : LiquidGlassNav.LIGHT_HEADER_INK;
            if (text.getCurrentTextColor() != ink) titleColors.setText(text, ink);
            Shadow target = new Shadow(Math.max(1f, density * 0.75f), 0f, 0f, 0xAAFFFFFF);
            if (target.matches(text)) return;
            Applied<Shadow> previous = shadows.get(text);
            Shadow original = previous != null && previous.value.matches(text) ? previous.original : Shadow.read(text);
            target.apply(text);
            shadows.put(text, new Applied<>(original, Shadow.read(text), target.color));
        }

        void tint(TextView view, int color) {
            ColorStateList current = view.getCompoundDrawableTintList();
            Applied<ColorStateList> prior = compoundTints.get(view);
            boolean owned = prior != null && current == prior.value;
            if (owned && prior.color == color) return;
            view.setCompoundDrawableTintList(ColorStateList.valueOf(color));
            compoundTints.put(view, new Applied<>(owned ? prior.original : current,
                view.getCompoundDrawableTintList(), color));
        }

        void tint(ImageView view, int color) {
            if (view.getDrawable() == null) return;
            ColorFilter current = view.getColorFilter();
            Applied<ColorFilter> prior = imageFilters.get(view);
            boolean owned = prior != null && current == prior.value;
            if (owned && prior.color == color) return;
            view.setColorFilter(new PorterDuffColorFilter(color, PorterDuff.Mode.SRC_IN));
            if (view.getColorFilter() != current)
                imageFilters.put(view, new Applied<>(owned ? prior.original : current, view.getColorFilter(), color));
        }

        void tint(Drawable icon, int color) {
            // Unknown wrappers may accept a filter but not expose it for read-back.
            if (icon.getClass() != BitmapDrawable.class && icon.getClass() != VectorDrawable.class) return;
            ColorFilter current = icon.getColorFilter();
            Applied<ColorFilter> prior = drawableFilters.get(icon);
            boolean owned = prior != null && current == prior.value;
            if (owned && prior.color == color) return;
            icon.setColorFilter(new PorterDuffColorFilter(color, PorterDuff.Mode.SRC_IN));
            if (icon.getColorFilter() != current)
                drawableFilters.put(icon, new Applied<>(owned ? prior.original : current, icon.getColorFilter(), color));
        }

        void restore() {
            titleColors.restore();
            shadows.forEach((view, state) -> {
                if (view != null && state.value.matches(view)) state.original.apply(view);
            });
            compoundTints.forEach((view, state) -> {
                if (view != null && view.getCompoundDrawableTintList() == state.value)
                    view.setCompoundDrawableTintList(state.original);
            });
            imageFilters.forEach((view, state) -> {
                if (view != null && view.getColorFilter() == state.value) view.setColorFilter(state.original);
            });
            drawableFilters.forEach((icon, state) -> {
                if (icon != null && icon.getColorFilter() == state.value) icon.setColorFilter(state.original);
            });
            shadows.clear();
            compoundTints.clear();
            imageFilters.clear();
            drawableFilters.clear();
        }
    }

    /**
     * Tints monochrome navigation & trailing action icons in the chat header for Light Mode while
     * strictly skipping the middle title/avatar container (preserving user avatars & verified badges).
     */
    private static void tintHeaderActionControls(
            View headerRef,
            View backBtn,
            View title,
            View subtitle,
            int color,
            HeaderGlassStyle style
    ) {
        if (backBtn != null) {
            tintHeaderActionLeaf(backBtn, color, style);
        }
        if (!(headerRef instanceof ViewGroup)) return;
        View titleContainer = resolveTitleContainer(headerRef, backBtn, title, subtitle);
        tintHeaderActionsWalk((ViewGroup) headerRef, backBtn, title, subtitle, titleContainer, color, style);
    }

    private static void tintHeaderActionsWalk(
            ViewGroup group,
            View backBtn,
            View title,
            View subtitle,
            View titleContainer,
            int color,
            HeaderGlassStyle style
    ) {
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (child instanceof LiquidGlassView || child == title || child == subtitle || child == titleContainer) {
                continue;
            }
            if (child == backBtn) {
                tintHeaderActionLeaf(child, color, style);
                continue;
            }
            if (CHAT_ACTION_BUTTON_CLASS.equals(child.getClass().getName())) {
                tintChatIcon(child, color, style);
                continue;
            }
            if (child instanceof ViewGroup) {
                tintHeaderActionsWalk((ViewGroup) child, backBtn, title, subtitle, titleContainer, color, style);
            } else {
                tintHeaderActionLeaf(child, color, style);
            }
        }
    }

    private static void tintHeaderActionLeaf(View view, int color, HeaderGlassStyle style) {
        if (view == null || view instanceof LiquidGlassView) return;
        if (CHAT_ACTION_BUTTON_CLASS.equals(view.getClass().getName())) {
            tintChatIcon(view, color, style);
            return;
        }
        if (view instanceof ImageView image) style.tint(image, color);
        else if (view instanceof TextView text) style.tint(text, color);
    }

    static boolean isDedicatedHeaderMiddleContainer(View candidate, View headerRoot, View backBtn, View rightBtn) {
        if (!(candidate instanceof ViewGroup) || candidate == headerRoot) return false;
        if (candidate == backBtn || candidate == rightBtn) return false;
        if (backBtn != null && isAncestorOf(candidate, backBtn)) return false;
        if (rightBtn != null && isAncestorOf(candidate, rightBtn)) return false;
        return true;
    }

    static void alignHeaderTitleInset(
            View headerRef,
            View backBtn,
            View rightBtn,
            View title,
            View subtitle,
            int pillLeftInWindow,
            float density,
            WeakHashMap<View, int[]> paddedState,
            int[] scratchLoc
    ) {
        if (headerRef == null || title == null || !title.isShown() || title.getWidth() <= 0) return;
        if (headerRef.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL) return;

        int minInsetPx = Math.round(HEADER_TITLE_START_INSET_DP * density);
        int maxExtraCapPx = Math.round(HEADER_TITLE_MAX_EXTRA_DP * density);

        ViewParent tp = title.getParent();
        View container = (tp instanceof View && isDedicatedHeaderMiddleContainer((View) tp, headerRef, backBtn, rightBtn))
            ? (View) tp
            : null;
        if (container != null) {
            applyHeaderStartPadding(container, title, pillLeftInWindow, minInsetPx, maxExtraCapPx, paddedState, scratchLoc);
            if (subtitle != null && subtitle.isShown() && subtitle.getWidth() > 0
                    && subtitle != container && !isAncestorOf(container, subtitle)) {
                applyHeaderStartPadding(subtitle, subtitle, pillLeftInWindow, minInsetPx, maxExtraCapPx, paddedState, scratchLoc);
            }
        } else {
            applyHeaderStartPadding(title, title, pillLeftInWindow, minInsetPx, maxExtraCapPx, paddedState, scratchLoc);
            if (subtitle != null && subtitle.isShown() && subtitle.getWidth() > 0 && subtitle != title) {
                applyHeaderStartPadding(subtitle, subtitle, pillLeftInWindow, minInsetPx, maxExtraCapPx, paddedState, scratchLoc);
            }
        }

        // ZALO-NEW-09: clamp overflowing title/subtitle maxWidth inside the rounded horizontal bar bounds
        // so long names never extend past the trailing rounded edge (including narrow Mini Chat bubbles).
        int endInsetPx = Math.round(12f * density);
        int barRightPx;
        if (rightBtn != null && rightBtn.isShown() && rightBtn.getWidth() > 0) {
            rightBtn.getLocationInWindow(scratchLoc);
            barRightPx = scratchLoc[0] - Math.round(6f * density);
        } else {
            headerRef.getLocationInWindow(scratchLoc);
            barRightPx = scratchLoc[0] + headerRef.getWidth() - endInsetPx;
        }
        for (View textCandidate : new View[] { title, subtitle }) {
            if (textCandidate instanceof TextView && textCandidate.isShown()) {
                TextView tv = (TextView) textCandidate;
                tv.getLocationInWindow(scratchLoc);
                int clampedMax = computeClampedHeaderTextMaxWidthPx(barRightPx, scratchLoc[0], endInsetPx);
                if (clampedMax >= Math.round(48f * density) && tv.getWidth() > clampedMax) {
                    tv.setMaxWidth(clampedMax);
                    tv.setEllipsize(android.text.TextUtils.TruncateAt.END);
                }
            }
        }
    }

    private static void applyHeaderStartPadding(
            View target,
            View textAnchor,
            int pillLeftInWindow,
            int minInsetPx,
            int maxExtraCapPx,
            WeakHashMap<View, int[]> paddedState,
            int[] scratchLoc
    ) {
        if (target != textAnchor && target.isLayoutRequested()) return;
        int curStart = target.getPaddingStart();
        int[] state = paddedState.get(target);
        boolean matchesApplied = state != null && curStart == state[1];
        int baseStart = matchesApplied ? state[0] : curStart;
        int appliedExtra = matchesApplied ? (state[1] - state[0]) : 0;

        textAnchor.getLocationInWindow(scratchLoc);
        int contentBaseLeft = scratchLoc[0] + textAnchor.getPaddingStart() - appliedExtra;
        int widthCap = target.getWidth() > 0
            ? Math.max(minInsetPx, target.getWidth() / 4)
            : maxExtraCapPx;
        int maxExtraPx = Math.min(maxExtraCapPx, widthCap);
        int extra = computeHeaderTitleExtraStartPx(pillLeftInWindow, contentBaseLeft, minInsetPx, maxExtraPx);
        int wantedStart = baseStart + extra;

        paddedState.put(target, new int[] { baseStart, wantedStart });
        if (curStart != wantedStart) {
            target.setPaddingRelative(
                wantedStart,
                target.getPaddingTop(),
                target.getPaddingEnd(),
                target.getPaddingBottom());
        }
    }

    static void restoreHeaderStartPaddings(WeakHashMap<View, int[]> paddedState) {
        if (paddedState.isEmpty()) return;
        for (java.util.Map.Entry<View, int[]> entry : new ArrayList<>(paddedState.entrySet())) {
            View v = entry.getKey();
            int[] state = entry.getValue();
            if (v != null && state != null && v.getPaddingStart() == state[1] && state[0] != state[1]) {
                v.setPaddingRelative(state[0], v.getPaddingTop(), v.getPaddingEnd(), v.getPaddingBottom());
            }
        }
        paddedState.clear();
    }

    private static boolean tintChatIcon(View view, int color, HeaderGlassStyle style) {
        if (view == null || !CHAT_ACTION_BUTTON_CLASS.equals(view.getClass().getName())) {
            return false;
        }
        try {
            Method getIcon = view.getClass().getDeclaredMethod("getIcon");
            getIcon.setAccessible(true);
            Object icon = getIcon.invoke(view);
            if (!(icon instanceof Drawable drawable) || drawable.getCallback() != view) return false;
            style.tint(drawable, color);
            return true;
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            return false;
        }
    }

    private static void clearComposerSeparator(FrameLayout composer, SearchScreenGlass.SearchBackgrounds backgrounds) {
        for (int i = 0; i < composer.getChildCount(); i++) {
            View child = composer.getChildAt(i);
            ViewGroup.LayoutParams lp = child.getLayoutParams();
            if (child.getClass() == View.class && lp != null
                    && lp.width == ViewGroup.LayoutParams.MATCH_PARENT && lp.height == 1) {
                backgrounds.clear(child);
            }
        }
    }

    /**
     * 3-piece floating Liquid Glass overlay (left circle + center capsule + right circle) added at
     * index 0 behind a header, composer, or global search bar. Each piece refracts live scrolling
     * content beneath via nearest-edge clamping and synchronises live with {@link LiquidGlassNav}.
     */
    static final class GlassStrip extends FrameLayout {
        private final LiquidGlassView[] pieces = new LiquidGlassView[3];
        private final int[] origin = new int[2];
        private final int[] position = new int[2];

        GlassStrip(ViewGroup parent, View backdropSource, String tag) {
            super(parent.getContext());
            setTag(tag);
            setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
            boolean dark = ZaloUi.isDarkMode(getContext(), parent);
            for (int i = 0; i < pieces.length; i++) {
                LiquidGlassView piece = new LiquidGlassView(getContext());
                piece.setBackdropSource(backdropSource);
                piece.setSampleBelowSource(false);
                piece.setSampleNearestSourceEdge(false);
                piece.setDynamicBackground(true);
                piece.setCornerRadius(dp(24));
                piece.setVisibility(View.INVISIBLE);
                pieces[i] = piece;
                addView(piece, new FrameLayout.LayoutParams(0, 0));
                LiquidGlassNav.registerHeader(piece);
                ChatGlassFinish.install(piece, Float.MAX_VALUE);
                if (!ChatScreenGlass.isSoftBlurEnabled(getContext())) {
                    piece.setForeground(LiquidGlassNav.createCrystalRimDrawable(dark, i != 1));
                }
            }
            ViewGroup.LayoutParams lp = parent instanceof RelativeLayout
                ? new RelativeLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
                : new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
            parent.addView(this, 0, lp);
        }

        @Override
        protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
            // Pieces are positioned explicitly on pre-draw so parent layout passes never reset them.
        }

        void header(View back, View titleAnchor, View rightBtn) {
            getLocationInWindow(origin);
            int circleSize = dp(40);
            circle(0, back, circleSize);
            circle(2, rightBtn, circleSize);
            if (titleAnchor == null || !titleAnchor.isShown() || rightBtn == null || !rightBtn.isShown()
                    || !(rightBtn.getParent() instanceof ViewGroup)) {
                place(1, 0, 0, 0, 0);
                return;
            }
            titleAnchor.getLocationInWindow(position);
            int left = Math.max(dp(8), (position[0] - origin[0]) - dp(HEADER_TITLE_START_INSET_DP));
            rightBtn.getLocationInWindow(position);
            int rightBtnLeft = position[0] - origin[0];
            int centerY = (position[1] - origin[1]) + rightBtn.getHeight() / 2;
            int gap = dp(5);
            int right = pieces[2].getLeft() - gap;
            if (back != null && back.isShown()) {
                left = pieces[0].getRight() + gap;
            }
            ViewGroup actionGroup = (ViewGroup) rightBtn.getParent();
            for (int i = 0; i < actionGroup.getChildCount(); i++) {
                View sibling = actionGroup.getChildAt(i);
                if (sibling == rightBtn || !sibling.isShown() || sibling.getWidth() == 0) continue;
                sibling.getLocationInWindow(position);
                int sibCenterX = (position[0] - origin[0]) + sibling.getWidth() / 2;
                if (sibCenterX >= left && sibCenterX < rightBtnLeft) {
                    centerY = (position[1] - origin[1]) + sibling.getHeight() / 2;
                    break;
                }
            }
            int pillHeight = Math.max(circleSize, dp(42));
            place(1, left, centerY - pillHeight / 2, right - left, pillHeight);
        }

        void composer(View leftBtn, View input, View rightBtn) {
            getLocationInWindow(origin);
            leftBtn.getLocationInWindow(position);
            int leftCenterX = (position[0] - origin[0]) + leftBtn.getWidth() / 2;
            int leftCenterY = (position[1] - origin[1]) + leftBtn.getHeight() / 2;

            rightBtn.getLocationInWindow(position);
            int rightCenterX = (position[0] - origin[0]) + rightBtn.getWidth() / 2;
            int rightCenterY = (position[1] - origin[1]) + rightBtn.getHeight() / 2;

            int circleSize = Math.min(dp(38), Math.min(leftBtn.getWidth(), rightBtn.getWidth()));
            int baseHeight = dp(36);
            if (input instanceof TextView && ((TextView) input).getLineCount() > 1) {
                baseHeight = Math.max(baseHeight, input.getHeight());
            }
            int pillHeight = baseHeight + 4;
            input.getLocationInWindow(position);
            int pillTop = (position[1] - origin[1]) + (input.getHeight() - pillHeight) / 2;

            int half = circleSize / 2;
            int[] bounds = computeComposerPillBounds(leftCenterX, rightCenterX, circleSize, dp(4));
            place(0, leftCenterX - half, leftCenterY - half, circleSize, circleSize);
            place(1, bounds[0], pillTop, bounds[1] - bounds[0], pillHeight);
            place(2, rightCenterX - half, rightCenterY - half, circleSize, circleSize);
        }

        void search(View back, View input, View qr) {
            getLocationInWindow(origin);
            int diameter = dp(36) + 4;
            input.getLocationInWindow(position);
            int pillLeft = position[0] - origin[0];
            int pillCenterY = (position[1] - origin[1]) + input.getHeight() / 2;
            int pillWidth = input.getWidth();

            if (back != null && qr != null && back.isShown() && qr.isShown()
                    && back.getWidth() > 0 && qr.getWidth() > 0) {
                back.getLocationInWindow(position);
                int backCenterX = (position[0] - origin[0]) + back.getWidth() / 2;
                int backCenterY = (position[1] - origin[1]) + back.getHeight() / 2;
                qr.getLocationInWindow(position);
                int qrCenterX = (position[0] - origin[0]) + qr.getWidth() / 2;
                int qrCenterY = (position[1] - origin[1]) + qr.getHeight() / 2;

                int gap = dp(5);
                int available = (qrCenterX - backCenterX) - diameter - gap * 2;
                if (available > 0) {
                    pillWidth = Math.min(pillWidth, available);
                    int centeredLeft = (backCenterX + qrCenterX - pillWidth) / 2;
                    int centeredY = (backCenterY + qrCenterY) / 2;
                    float wantTx = centeredLeft - (pillLeft - Math.round(input.getTranslationX()));
                    float wantTy = centeredY - (pillCenterY - Math.round(input.getTranslationY()));
                    if (input.getTranslationX() != wantTx) input.setTranslationX(wantTx);
                    if (input.getTranslationY() != wantTy) input.setTranslationY(wantTy);
                    pillLeft = centeredLeft;
                    pillCenterY = centeredY;
                }
            }
            place(1, pillLeft, pillCenterY - diameter / 2, pillWidth, diameter);
            circle(0, back, diameter);
            circle(2, qr, diameter);
        }

        void hide() {
            for (LiquidGlassView piece : pieces) {
                if (piece.getVisibility() != View.INVISIBLE) {
                    piece.setVisibility(View.INVISIBLE);
                }
            }
        }

        boolean hasCenterPill() {
            return pieces[1].getVisibility() == View.VISIBLE && pieces[1].getWidth() > 0;
        }

        int centerPillLeftInWindow() {
            return origin[0] + pieces[1].getLeft();
        }

        private void circle(int index, View anchor, int diameter) {
            if (anchor == null || !anchor.isShown() || anchor.getWidth() == 0) {
                place(index, 0, 0, 0, 0);
                return;
            }
            anchor.getLocationInWindow(position);
            int x = (position[0] - origin[0]) + (anchor.getWidth() - diameter) / 2;
            int y = (position[1] - origin[1]) + (anchor.getHeight() - diameter) / 2;
            place(index, x, y, diameter, diameter);
        }

        private void place(int index, int x, int y, int width, int height) {
            LiquidGlassView piece = pieces[index];
            if (width <= 0 || height <= 0) {
                if (piece.getVisibility() != View.INVISIBLE) {
                    piece.setVisibility(View.INVISIBLE);
                }
                return;
            }
            if (piece.getVisibility() != View.VISIBLE) {
                piece.setVisibility(View.VISIBLE);
            }
            if (piece.getLeft() == x && piece.getTop() == y
                    && piece.getWidth() == width && piece.getHeight() == height
                    && piece.getMeasuredWidth() == width && piece.getMeasuredHeight() == height) {
                return;
            }
            float radius = height / 2f;
            piece.setCornerRadius(radius);
            if (piece.getForeground() instanceof GradientDrawable) {
                ((GradientDrawable) piece.getForeground()).setCornerRadius(radius);
            }
            piece.measure(
                MeasureSpec.makeMeasureSpec(width, MeasureSpec.EXACTLY),
                MeasureSpec.makeMeasureSpec(height, MeasureSpec.EXACTLY));
            piece.layout(x, y, x + width, y + height);
        }

        private int dp(int value) {
            return Math.round(value * getResources().getDisplayMetrics().density);
        }
    }

    // ==================== bubble glass + fallback surfaces ====================

    private static void attachBubbleGlassObserver(ViewGroup messageList) {
        if (messageList == null) return;
        boolean newlyRegistered;
        synchronized (LOCK) {
            newlyRegistered = !CHAT_LISTS.containsKey(messageList);
            CHAT_LISTS.put(messageList, Boolean.TRUE);
        }
        Context context = messageList.getContext();
        if (ChatBubbleGlass.isEnabled(context)) {
            ChatBubbleGlass.apply(messageList, ZaloUi.isDarkMode(context, messageList));
        } else {
            ChatBubbleGlass.restore(messageList);
        }
        if (!newlyRegistered) return;
        final boolean[] lastApplied = new boolean[] { ChatBubbleGlass.isEnabled(context) };
        Runnable pass = () -> {
            if (!messageList.isAttachedToWindow()) return;
            Context ctx = messageList.getContext();
            boolean on = ChatBubbleGlass.isEnabled(ctx);
            if (on) {
                lastApplied[0] = true;
                ChatBubbleGlass.apply(messageList, ZaloUi.isDarkMode(ctx, messageList));
            } else if (lastApplied[0]) {
                lastApplied[0] = false;
                ChatBubbleGlass.restore(messageList);
            }
        };
        messageList.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or, ob) -> {
            if (ChatBubbleGlass.isEnabled(v.getContext()) || lastApplied[0]) {
                v.post(pass);
            }
        });
        final ViewTreeObserver.OnScrollChangedListener scrollObserver = () -> {
            if (ChatBubbleGlass.isEnabled(messageList.getContext()) || lastApplied[0]) {
                pass.run();
            }
        };
        ViewTreeObserver vto = messageList.getViewTreeObserver();
        if (vto != null && vto.isAlive()) {
            vto.addOnScrollChangedListener(scrollObserver);
        }
        messageList.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override public void onViewAttachedToWindow(View v) {
                ViewTreeObserver cur = v.getViewTreeObserver();
                if (cur != null && cur.isAlive()) {
                    cur.removeOnScrollChangedListener(scrollObserver);
                    cur.addOnScrollChangedListener(scrollObserver);
                }
                v.post(pass);
            }

            @Override public void onViewDetachedFromWindow(View v) {
                ViewTreeObserver cur = v.getViewTreeObserver();
                if (cur != null && cur.isAlive()) cur.removeOnScrollChangedListener(scrollObserver);
            }
        });
    }

    private static void styleSearchRoot(View root) {
        if (root == null || !root.isAttachedToWindow()) return;
        View bar = find(root, "search_bar_container");
        if (bar == null) bar = findViewByClassSuffix(root, "ZdsActionBar");
        if (bar != null) {
            View scroller = findFirstScroller(root);
            View backdrop = isValidBackdrop(bar, scroller) ? scroller : null;
            applyGlassToTarget(bar, backdrop, true, true);
        }
    }

    private static void applyGlassToTarget(View target, View backdropSource, boolean rounded,
            boolean raised) {
        if (target == null) return;
        Context context = target.getContext();
        if (context == null) return;
        boolean dark = ZaloUi.isDarkMode(context, target);
        boolean softBlur = isSoftBlurEnabled(context);
        GlassConfig config = GlassConfig.fromPrefs(context);

        SurfaceRecord record;
        synchronized (LOCK) {
            record = SURFACES.get(target);
            if (record == null) {
                record = new SurfaceRecord(target, backdropSource, target.getBackground(), rounded, raised);
                SURFACES.put(target, record);
            } else if (backdropSource != null && (record.backdrop == null || record.backdrop.get() == null)) {
                record.backdrop = new WeakReference<>(backdropSource);
            }
        }

        if (LiquidGlassNav.isAndroid18M3Style(context)) {
            removeUnderlayIfPresent(target);
            float cornerDp = rounded ? 24f : 0f;
            android.graphics.drawable.GradientDrawable m3Bg = new android.graphics.drawable.GradientDrawable();
            m3Bg.setCornerRadius(ZaloUi.px(context, cornerDp));
            if (rounded) {
                m3Bg.setColor(dark ? 0xFF1B212C : 0xFFE9EFF9);
                m3Bg.setStroke(Math.max(1, ZaloUi.px(context, 1)), dark ? 0xFF303A4B : 0xFFCDD9EB);
            } else {
                m3Bg.setColor(dark ? 0xFF141922 : 0xFFF2F6FC);
            }
            target.setBackground(m3Bg);
            if (raised && Build.VERSION.SDK_INT >= 21) {
                target.setElevation(ZaloUi.px(context, 4));
            }
            return;
        }

        boolean canUseLiveUnderlay = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
            && (target instanceof FrameLayout || target instanceof RelativeLayout)
            && isValidBackdrop(target, backdropSource);

        if (canUseLiveUnderlay) {
            ViewGroup vg = (ViewGroup) target;
            LiquidGlassView underlay = findUnderlay(vg);
            if (underlay == null) {
                underlay = new LiquidGlassView(context);
                underlay.setTag(TAG_GLASS_UNDERLAY);
                underlay.setClickable(false);
                underlay.setFocusable(false);
                underlay.setPressEffect(false);
                underlay.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
                ViewGroup.LayoutParams lp = target instanceof RelativeLayout
                    ? buildRelativeMatchParams()
                    : new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
                vg.addView(underlay, 0, lp);
                ChatGlassFinish.install(underlay, rounded ? ZaloUi.px(context, 18) : 0f);
            }
            underlay.setCornerRadius(rounded ? ZaloUi.px(context, 18) : 0f);
            underlay.setBackdropSource(backdropSource);
            underlay.setSampleBelowSource(false);
            underlay.setSampleNearestSourceEdge(false);
            underlay.setBackdropBaseColor(dark ? LiquidGlassNav.DARK_GLASS_BASE_COLOR : LiquidGlassNav.LIGHT_GLASS_BASE_COLOR);
            underlay.setDynamicBackground(true);
            LiquidGlassNav.styleSurface(underlay, context, dark, softBlur);
            target.setBackground(null);
            if (raised && Build.VERSION.SDK_INT >= 21) {
                target.setElevation(ZaloUi.px(context, softBlur ? 6 : 3));
            }
            return;
        }

        // Fallback: multi-layer specular Liquid Glass drawable synced to user's GlassConfig.
        removeUnderlayIfPresent(target);
        Drawable surface = createSurfaceDrawable(context, dark, softBlur, config, rounded ? 18f : 0f, false);
        target.setBackground(surface);
        if (raised && Build.VERSION.SDK_INT >= 21) {
            target.setElevation(ZaloUi.px(context, softBlur ? 6 : 3));
        }
    }

    private static void revertSurface(View target, SurfaceRecord record) {
        removeUnderlayIfPresent(target);
        target.setBackground(record.originalBackground);
        // Only restore elevation on surfaces whose elevation the glass changed.
        if (record.raised && Build.VERSION.SDK_INT >= 21) {
            target.setElevation(record.originalElevation);
        }
    }

    private static LiquidGlassView findUnderlay(ViewGroup parent) {
        for (int i = 0; i < parent.getChildCount(); i++) {
            View child = parent.getChildAt(i);
            if (child instanceof LiquidGlassView && TAG_GLASS_UNDERLAY.equals(child.getTag())) {
                return (LiquidGlassView) child;
            }
        }
        return null;
    }

    private static void removeUnderlayIfPresent(View target) {
        if (!(target instanceof ViewGroup)) return;
        ViewGroup vg = (ViewGroup) target;
        LiquidGlassView existing = findUnderlay(vg);
        if (existing != null) {
            ChatGlassFinish.remove(existing);
            existing.setBackdropSource(null);
            vg.removeView(existing);
        }
    }

    private static RelativeLayout.LayoutParams buildRelativeMatchParams() {
        RelativeLayout.LayoutParams rlp = new RelativeLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        rlp.addRule(RelativeLayout.ALIGN_PARENT_TOP);
        rlp.addRule(RelativeLayout.ALIGN_PARENT_BOTTOM);
        rlp.addRule(RelativeLayout.ALIGN_PARENT_START);
        rlp.addRule(RelativeLayout.ALIGN_PARENT_END);
        return rlp;
    }

    /** Ensures backdropSource is neither an ancestor nor descendant of target (prevents draw loops). */
    static boolean isValidBackdrop(View target, View backdropSource) {
        if (target == null || backdropSource == null || target == backdropSource) return false;
        return !isAncestorOf(backdropSource, target) && !isAncestorOf(target, backdropSource);
    }

    private static boolean isAncestorOf(View maybeAncestor, View node) {
        ViewParent cur = node.getParent();
        while (cur != null) {
            if (cur == maybeAncestor) return true;
            cur = cur.getParent();
        }
        return false;
    }

    private static View findFirstScroller(View node) {
        if (node == null) return null;
        if (isScrollableView(node)) return node;
        if (node instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) node;
            for (int i = 0; i < vg.getChildCount(); i++) {
                View hit = findFirstScroller(vg.getChildAt(i));
                if (hit != null) return hit;
            }
        }
        return null;
    }

    private static boolean isScrollableView(View view) {
        if (view instanceof AbsListView || view instanceof ScrollView) return true;
        for (Class<?> c = view.getClass(); c != null && c != View.class; c = c.getSuperclass()) {
            String name = c.getName();
            if ("androidx.recyclerview.widget.RecyclerView".equals(name)
                    || "androidx.core.widget.NestedScrollView".equals(name)) {
                return true;
            }
        }
        return false;
    }

    private static View findViewByClassSuffix(View node, String suffix) {
        if (node == null) return null;
        if (node.getClass().getName().endsWith(suffix)) return node;
        if (node instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) node;
            for (int i = 0; i < vg.getChildCount(); i++) {
                View hit = findViewByClassSuffix(vg.getChildAt(i), suffix);
                if (hit != null) return hit;
            }
        }
        return null;
    }

    private static final class SurfaceRecord {
        final WeakReference<View> target;
        WeakReference<View> backdrop;
        final Drawable originalBackground;
        final float originalElevation;
        final boolean rounded;
        final boolean raised;

        SurfaceRecord(View target, View backdrop, Drawable originalBackground, boolean rounded,
                boolean raised) {
            this.target = new WeakReference<>(target);
            this.backdrop = backdrop != null ? new WeakReference<>(backdrop) : null;
            this.originalBackground = originalBackground;
            this.originalElevation = target.getElevation();
            this.rounded = rounded;
            this.raised = raised;
        }
    }

    /**
     * Multi-layer specular glass drawable: translucent tint + top bevel light sheen + subtle
     * chromatic dispersion rim + crisp 1dp border. Zero allocations on draw after bounds layout.
     */
    static final class LiquidGlassSurfaceDrawable extends Drawable {
        private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint sheenPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint topHighlightPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF fillRect = new RectF();
        private final RectF strokeRect = new RectF();
        private final int specularTopColor;
        private final int dispersionPct;
        private final float cornerRadius;
        private final float strokeWidth;
        private final boolean dark;

        LiquidGlassSurfaceDrawable(int surfaceColor, int hairlineColor, int specularTopColor,
                int dispersionPct, float cornerRadius, float strokeWidth, boolean dark) {
            this.specularTopColor = specularTopColor;
            this.dispersionPct = Math.max(0, Math.min(100, dispersionPct));
            this.cornerRadius = Math.max(0f, cornerRadius);
            this.strokeWidth = Math.max(1f, strokeWidth);
            this.dark = dark;

            fillPaint.setStyle(Paint.Style.FILL);
            fillPaint.setColor(surfaceColor);

            sheenPaint.setStyle(Paint.Style.FILL);

            borderPaint.setStyle(Paint.Style.STROKE);
            borderPaint.setStrokeWidth(this.strokeWidth);
            borderPaint.setColor(hairlineColor);

            topHighlightPaint.setStyle(Paint.Style.STROKE);
            topHighlightPaint.setStrokeWidth(this.strokeWidth);
        }

        @Override
        protected void onBoundsChange(Rect bounds) {
            super.onBoundsChange(bounds);
            fillRect.set(bounds);
            float inset = strokeWidth * 0.5f;
            strokeRect.set(bounds.left + inset, bounds.top + inset,
                bounds.right - inset, bounds.bottom - inset);
            if (bounds.height() > 0) {
                int midTint = 0x00FFFFFF;
                int bottomTint = dispersionPct > 15
                    ? ((Math.round((dark ? 0x16 : 0x10) * (dispersionPct / 100f)) << 24) | (dark ? 0x60A5FA : 0x38BDF8))
                    : 0x00000000;
                sheenPaint.setShader(new LinearGradient(
                    bounds.left, bounds.top, bounds.left, bounds.bottom,
                    new int[] { specularTopColor, midTint, bottomTint },
                    new float[] { 0f, 0.42f, 1f },
                    Shader.TileMode.CLAMP));
                int topEdge = dark ? 0x42FFFFFF : 0x90FFFFFF;
                topHighlightPaint.setShader(new LinearGradient(
                    bounds.left, bounds.top, bounds.right, bounds.bottom,
                    new int[] { topEdge, 0x00FFFFFF, topEdge & 0x22FFFFFF },
                    new float[] { 0f, 0.5f, 1f },
                    Shader.TileMode.CLAMP));
            }
        }

        @Override
        public void draw(Canvas canvas) {
            if (fillRect.isEmpty()) return;
            float r = Math.min(cornerRadius, Math.min(fillRect.width(), fillRect.height()) * 0.5f);
            float sr = Math.max(0f, r - strokeWidth * 0.5f);
            if (r > 0f) {
                canvas.drawRoundRect(fillRect, r, r, fillPaint);
                canvas.drawRoundRect(fillRect, r, r, sheenPaint);
                canvas.drawRoundRect(strokeRect, sr, sr, borderPaint);
                canvas.drawRoundRect(strokeRect, sr, sr, topHighlightPaint);
            } else {
                canvas.drawRect(fillRect, fillPaint);
                canvas.drawRect(fillRect, sheenPaint);
                canvas.drawLine(strokeRect.left, strokeRect.top, strokeRect.right, strokeRect.top, topHighlightPaint);
                canvas.drawLine(strokeRect.left, strokeRect.bottom, strokeRect.right, strokeRect.bottom, borderPaint);
            }
        }

        @Override
        public void setAlpha(int alpha) {
            fillPaint.setAlpha(alpha);
            sheenPaint.setAlpha(alpha);
            borderPaint.setAlpha(alpha);
            topHighlightPaint.setAlpha(alpha);
            invalidateSelf();
        }

        @Override
        public void setColorFilter(ColorFilter colorFilter) {
            fillPaint.setColorFilter(colorFilter);
            sheenPaint.setColorFilter(colorFilter);
            invalidateSelf();
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }
}
