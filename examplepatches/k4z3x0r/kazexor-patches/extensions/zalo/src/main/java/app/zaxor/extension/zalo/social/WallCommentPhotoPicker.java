/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.social;

import android.app.Activity;
import android.app.Fragment;
import android.app.FragmentManager;
import android.content.ClipData;
import android.content.ComponentName;
import android.content.ContentResolver;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ProviderInfo;
import android.content.pm.ResolveInfo;
import android.content.res.Configuration;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Process;
import android.provider.MediaStore;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.Toast;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.lang.ref.WeakReference;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import app.zaxor.extension.zalo.buglog.Hits;
import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import app.zaxor.extension.zalo.shared.ZaloEnv;
import app.zaxor.extension.zalo.shared.ZaloReflectCache;
import app.zaxor.extension.zalo.ui.ZaloUi;

/**
 * Adds a high-contrast, theme-adaptive Google Photos / Android System Photo Picker button next to
 * Zalo's default gallery icon across all Timeline, Personal Profile comment, and New Wall Post
 * surfaces (GitHub Issue #20):
 * <ul>
 *   <li>{@code QuickCommentView} — quick comment sheet on Timeline &amp; Wall posts</li>
 *   <li>{@code FeedDetailsView} — post detail comments on Wall &amp; Personal Profile pages</li>
 *   <li>{@code ImageCommentView} — full-screen photo/album comments on Wall &amp; Profile pages</li>
 *   <li>{@code UpdateStatusView} — creating new Wall posts (multi-photo selection supported)</li>
 * </ul>
 */
public final class WallCommentPhotoPicker {
    private static final String TAG = "WallCommentPhotoPicker";
    private static final String BUTTON_TAG = "zaxor_wall_gphotos_btn";
    private static final String FRAGMENT_TAG = "zaxor_wall_gphotos_picker_frag";
    private static final String TEMP_PREFIX = "zaxor_wall_cmt_";
    private static final String ARG_SURFACE_MODE = "zaxor_surface_mode";
    private static final String ARG_ALLOW_MULTIPLE = "zaxor_allow_multiple";

    static final int SURFACE_QUICK_COMMENT = 1;
    static final int SURFACE_FEED_DETAIL = 2;
    static final int SURFACE_IMAGE_COMMENT = 3;
    static final int SURFACE_STATUS_COMPOSER = 4;
    private static final int SURFACE_COUNT = 5;

    static final int MAX_POST_PHOTOS = 9;
    private static final int REQUEST_CODE_PICK_PHOTO = 11118;
    private static final long MAX_COPY_BYTES = 20L * 1024L * 1024L;
    private static final long STALE_TEMP_AGE_MS = 60L * 60L * 1000L;

    private static final String STOCK_PHOTOS_PKG = "com.google.android.apps.photos";
    private static final String MORPHE_PHOTOS_PKG = "app.morphe.android.apps.photos";
    private static final String ZALO_MEDIA_ITEM_CLASS = "com.zing.zalo.data.mediapicker.model.MediaItem";

    // Official Google Photos 4-color pinwheel palette
    static final int PINWHEEL_RED = 0xFFEA4335;
    static final int PINWHEEL_YELLOW = 0xFFFBBC05;
    static final int PINWHEEL_GREEN = 0xFF34A853;
    static final int PINWHEEL_BLUE = 0xFF4285F4;

    private static final ExecutorService COPY_EXECUTOR = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "zaxor-wall-photo-copy");
        t.setDaemon(true);
        return t;
    });
    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());

    private static final class PendingAttachment {
        final int surfaceMode;
        final WeakReference<Object> hostView;
        final WeakReference<View> rootView;

        PendingAttachment(int surfaceMode, Object hostView, View rootView) {
            this.surfaceMode = surfaceMode;
            this.hostView = new WeakReference<>(hostView);
            this.rootView = new WeakReference<>(rootView);
        }
    }

    /** Theme-adaptive badge colors guaranteeing >= 4.5:1 visibility in Light, Dark, AMOLED, and Custom themes. */
    static final class BadgePalette {
        final int badgeFillColor;
        final int borderColor;
        final int outerHaloColor;

        BadgePalette(int badgeFillColor, int borderColor, int outerHaloColor) {
            this.badgeFillColor = badgeFillColor;
            this.borderColor = borderColor;
            this.outerHaloColor = outerHaloColor;
        }
    }

    private static final int MAX_PENDING_DEPTH = 8;
    private static final ThreadLocal<Deque<PendingAttachment>> PENDING_QUICK_COMMENT = new ThreadLocal<>();
    private static final ThreadLocal<Deque<PendingAttachment>> PENDING_FEED_DETAIL = new ThreadLocal<>();
    private static final ThreadLocal<Deque<PendingAttachment>> PENDING_IMAGE_COMMENT = new ThreadLocal<>();
    private static final ThreadLocal<Deque<PendingAttachment>> PENDING_STATUS_COMPOSER = new ThreadLocal<>();

    // UI-thread only. Rebinding a recycled picker invalidates its previous owner.
    private static final java.util.WeakHashMap<View, WeakReference<Object>> PICKER_OWNERS =
            new java.util.WeakHashMap<>();

    private WallCommentPhotoPicker() { }

    // -------------------------------------------------------------------------
    // Entry-capture + zero-argument exit hooks (immune to D8 p0/p1 register reuse — Issue #22)
    // -------------------------------------------------------------------------

    /**
     * Hooked at index 0 of {@code QuickCommentView.R6(LinearLayout)} before D8/R8 reuses
     * {@code p0}/{@code p1} registers for unrelated local variables.
     */
    public static void rememberCommentRoot(Object quickCommentView, LinearLayout root) {
        pushPending(PENDING_QUICK_COMMENT, SURFACE_QUICK_COMMENT, quickCommentView, root, true);
    }

    /** Zero-argument hook invoked at every {@code return-void} of {@code QuickCommentView.R6(LinearLayout)}. */
    public static void attachPending() {
        popAndAttach(PENDING_QUICK_COMMENT);
    }

    /** Hooked at index 0 of {@code FeedDetailsView.x7(View)} (Wall post details &amp; Personal Profile comments). */
    public static void rememberDetailRoot(Object feedDetailsView, View root) {
        pushPending(PENDING_FEED_DETAIL, SURFACE_FEED_DETAIL, feedDetailsView, root, true);
    }

    /** Zero-argument hook invoked at every {@code return-void} of {@code FeedDetailsView.x7(View)}. */
    public static void attachPendingDetail() {
        popAndAttach(PENDING_FEED_DETAIL);
    }

    /** Hooked at index 0 of {@code ImageCommentView.x7(View)} (Photo/Album comments on Wall &amp; Profile). */
    public static void rememberImageCommentRoot(Object imageCommentView, View root) {
        pushPending(PENDING_IMAGE_COMMENT, SURFACE_IMAGE_COMMENT, imageCommentView, root, true);
    }

    /** Zero-argument hook invoked at every {@code return-void} of {@code ImageCommentView.x7(View)}. */
    public static void attachPendingImageComment() {
        popAndAttach(PENDING_IMAGE_COMMENT);
    }

    /** Hooked at index 0 of {@code UpdateStatusView.f8()} (Create New Wall Post on Timeline &amp; Profile). */
    public static void rememberStatusComposer(Object updateStatusView) {
        pushPending(PENDING_STATUS_COMPOSER, SURFACE_STATUS_COMPOSER, updateStatusView, null, false);
    }

    /** Zero-argument hook invoked at every {@code return-void} of {@code UpdateStatusView.f8()}. */
    public static void attachPendingStatusComposer() {
        popAndAttach(PENDING_STATUS_COMPOSER);
    }

    private static void pushPending(
            ThreadLocal<Deque<PendingAttachment>> tl,
            int surfaceMode,
            Object hostView,
            View rootView,
            boolean requireRoot
    ) {
        if (hostView == null || (requireRoot && rootView == null)) {
            return;
        }
        Deque<PendingAttachment> stack = tl.get();
        if (stack == null) {
            stack = new ArrayDeque<>(2);
            tl.set(stack);
        }
        while (stack.size() >= MAX_PENDING_DEPTH) {
            stack.removeLast();
        }
        stack.push(new PendingAttachment(surfaceMode, hostView, rootView));
    }

    private static void popAndAttach(ThreadLocal<Deque<PendingAttachment>> tl) {
        Deque<PendingAttachment> stack = tl.get();
        if (stack == null || stack.isEmpty()) {
            tl.remove();
            return;
        }
        PendingAttachment pending = stack.pop();
        if (stack.isEmpty()) {
            tl.remove();
        }
        if (pending == null) return;
        Object host = pending.hostView.get();
        if (host == null) return;
        if (pending.surfaceMode == SURFACE_STATUS_COMPOSER) {
            attachToStatusComposer(host);
        } else {
            View root = pending.rootView.get();
            if (root != null) {
                attachToCommentSurface(pending.surfaceMode, host, root);
            }
        }
    }

    static int pendingRootDepthForTest() {
        return stackDepth(PENDING_QUICK_COMMENT);
    }

    static int pendingSurfaceDepthForTest(int surfaceMode) {
        switch (surfaceMode) {
            case SURFACE_QUICK_COMMENT: return stackDepth(PENDING_QUICK_COMMENT);
            case SURFACE_FEED_DETAIL: return stackDepth(PENDING_FEED_DETAIL);
            case SURFACE_IMAGE_COMMENT: return stackDepth(PENDING_IMAGE_COMMENT);
            case SURFACE_STATUS_COMPOSER: return stackDepth(PENDING_STATUS_COMPOSER);
            default: return 0;
        }
    }

    private static int stackDepth(ThreadLocal<Deque<PendingAttachment>> tl) {
        Deque<PendingAttachment> stack = tl.get();
        return stack == null ? 0 : stack.size();
    }

    // -------------------------------------------------------------------------
    // Patch-time baked metadata stubs (populated structurally by WallCommentGooglePhotosPatch.kt)
    // -------------------------------------------------------------------------

    /** Replaced at patch time with {@code QuickCommentView}'s presenter field name. */
    public static String bakedPresenterFieldName() {
        return "";
    }

    /** Replaced at patch time with {@code QuickCommentView} presenter's {@code (ArrayList)V} media callback name. */
    public static String bakedPresenterOnMediaMethodName() {
        return "";
    }

    /** Replaced at patch time with {@code FeedDetailsView}'s presenter field name. */
    public static String bakedDetailPresenterFieldName() {
        return "";
    }

    /** Replaced at patch time with {@code FeedDetailsView} presenter's {@code (ArrayList)V} media callback name. */
    public static String bakedDetailPresenterOnMediaMethodName() {
        return "";
    }

    /** Replaced at patch time with {@code ImageCommentView}'s presenter field name. */
    public static String bakedImagePresenterFieldName() {
        return "";
    }

    /** Replaced at patch time with {@code ImageCommentView} presenter's {@code (ArrayList)V} media callback name. */
    public static String bakedImagePresenterOnMediaMethodName() {
        return "";
    }

    /** Replaced at patch time with {@code UpdateStatusView}'s root {@code View} field name. */
    public static String bakedStatusRootViewFieldName() {
        return "";
    }

    /** Replaced at patch time with {@code UpdateStatusView}'s {@code btn_post_attach_photo} field name. */
    public static String bakedStatusAttachPhotoFieldName() {
        return "";
    }

    /** Replaced at patch time with {@code UpdateStatusView}'s selected-photos {@code ArrayList} field name. */
    public static String bakedStatusSelectedPhotosFieldName() {
        return "";
    }

    /** Replaced at patch time with {@code UpdateStatusView}'s {@code (ArrayList, ArrayList)V} photo-update method name. */
    public static String bakedStatusOnMediaMethodName() {
        return "";
    }

    /** Checks whether Wall / Profile / Post Google Photos Picker is enabled in Zaxor Settings. */
    public static boolean isEnabled(Context context) {
        if (context == null) return false;
        return ZaxorPrefs.bool(context, ZaxorPrefs.WALL_COMMENT_GOOGLE_PHOTOS, false);
    }

    // -------------------------------------------------------------------------
    // UI Attachment & Theme-Adaptive High-Contrast Google Photos Pinwheel Icon
    // -------------------------------------------------------------------------

    /** Kept for backward compatibility; delegates to the unified multi-surface attacher. */
    public static void attachToQuickCommentView(Object quickCommentView, LinearLayout root) {
        attachToCommentSurface(SURFACE_QUICK_COMMENT, quickCommentView, root);
    }

    private static void attachToCommentSurface(int surfaceMode, Object hostView, View root) {
        if (hostView == null || root == null) return;
        Context ctx = root.getContext();
        if (ctx == null || !isEnabled(ctx)) return;

        try {
            int btnGalleryId = ctx.getResources().getIdentifier("btnGallery", "id", ctx.getPackageName());
            if (btnGalleryId == 0) return;
            View btnGallery = root.findViewById(btnGalleryId);
            if (btnGallery == null) return;
            attachPickerButtonNextTo(surfaceMode, hostView, btnGallery, false);
        } catch (Throwable error) {
            ZaxorLog.swallowedOnce(Patch.WALL_COMMENT_GOOGLE_PHOTOS_PICKER, TAG,
                    "attachToCommentSurface(" + surfaceMode + ") failed", error);
        }
    }

    private static void attachToStatusComposer(Object statusView) {
        if (statusView == null) return;

        try {
            View anchor = null;
            String attachFieldName = bakedStatusAttachPhotoFieldName();
            if (!attachFieldName.isEmpty()) {
                Field f = findDeclaredField(statusView.getClass(), attachFieldName);
                if (f != null) {
                    f.setAccessible(true);
                    Object v = f.get(statusView);
                    if (v instanceof View) {
                        anchor = (View) v;
                    }
                }
            }
            if (anchor == null) {
                String rootFieldName = bakedStatusRootViewFieldName();
                if (!rootFieldName.isEmpty()) {
                    Field rf = findDeclaredField(statusView.getClass(), rootFieldName);
                    if (rf != null) {
                        rf.setAccessible(true);
                        Object rv = rf.get(statusView);
                        if (rv instanceof View) {
                            View root = (View) rv;
                            Context ctx = root.getContext();
                            if (ctx != null) {
                                int id = ctx.getResources().getIdentifier(
                                        "btn_post_attach_photo", "id", ctx.getPackageName());
                                if (id != 0) {
                                    anchor = root.findViewById(id);
                                }
                            }
                        }
                    }
                }
            }
            if (anchor == null) return;
            Context ctx = anchor.getContext();
            if (ctx == null || !isEnabled(ctx)) return;
            attachPickerButtonNextTo(SURFACE_STATUS_COMPOSER, statusView, anchor, true);
        } catch (Throwable error) {
            ZaxorLog.swallowedOnce(Patch.WALL_COMMENT_GOOGLE_PHOTOS_PICKER, TAG,
                    "attachToStatusComposer failed", error);
        }
    }

    private static void attachPickerButtonNextTo(
            int surfaceMode,
            Object hostView,
            View anchorButton,
            boolean allowMultiple
    ) {
        if (anchorButton == null) return;
        Context ctx = anchorButton.getContext();
        if (ctx == null) return;
        ViewParent rawParent = anchorButton.getParent();
        if (!(rawParent instanceof ViewGroup)) return;
        ViewGroup parent = (ViewGroup) rawParent;

        final WeakReference<Object> hostRef = new WeakReference<>(hostView);
        PICKER_OWNERS.put(anchorButton, hostRef);
        View existing = parent.findViewWithTag(BUTTON_TAG);
        if (existing instanceof ImageView) {
            // Rebind click listener and refresh theme contrast on layout rebuilds
            ImageView existingBtn = (ImageView) existing;
            existingBtn.setImageDrawable(buildPhotosBadgeDrawable(ctx, anchorButton));
            existingBtn.setOnClickListener(v -> {
                launchPickerForSurface(surfaceMode, anchorButton, hostRef, allowMultiple);
            });
            anchorButton.setOnLongClickListener(v ->
                    launchPickerForSurface(surfaceMode, anchorButton, hostRef, allowMultiple));
            return;
        }

        float density = ctx.getResources().getDisplayMetrics().density;
        int padPx = Math.max(2, Math.round(4f * density));

        ImageView photosBtn = new ImageView(ctx);
        photosBtn.setTag(BUTTON_TAG);
        photosBtn.setClickable(true);
        photosBtn.setFocusable(true);
        photosBtn.setScaleType(ImageView.ScaleType.FIT_CENTER);
        photosBtn.setPadding(padPx, padPx, padPx, padPx);

        boolean vi = ZaloEnv.isVietnamese(Patch.WALL_COMMENT_GOOGLE_PHOTOS_PICKER, ctx);
        if (allowMultiple) {
            photosBtn.setContentDescription(vi
                    ? "Chọn ảnh đăng bài từ Google Photos"
                    : "Pick post photos from Google Photos");
        } else {
            photosBtn.setContentDescription(vi
                    ? "Chọn ảnh bình luận từ Google Photos"
                    : "Pick comment photo from Google Photos");
        }

        photosBtn.setImageDrawable(buildPhotosBadgeDrawable(ctx, anchorButton));
        photosBtn.setOnTouchListener((v, event) -> {
            if (event != null) {
                int action = event.getActionMasked();
                if (action == MotionEvent.ACTION_DOWN) {
                    v.setAlpha(0.72f);
                } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                    v.setAlpha(1.0f);
                }
            }
            return false;
        });

        ViewGroup.LayoutParams origLp = anchorButton.getLayoutParams();
        ViewGroup.LayoutParams newLp = buildSiblingLayoutParams(ctx, parent, anchorButton, origLp);
        int insertIndex = Math.max(0, parent.indexOfChild(anchorButton) + 1);
        parent.addView(photosBtn, insertIndex, newLp);

        photosBtn.setOnClickListener(v -> {
            launchPickerForSurface(surfaceMode, anchorButton, hostRef, allowMultiple);
        });
        anchorButton.setOnLongClickListener(v ->
                launchPickerForSurface(surfaceMode, anchorButton, hostRef, allowMultiple));

        Hits.wallCommentGooglePhotosPicker();
    }

    private static ViewGroup.LayoutParams buildSiblingLayoutParams(
            Context ctx,
            ViewGroup parent,
            View anchor,
            ViewGroup.LayoutParams orig
    ) {
        float density = ctx.getResources().getDisplayMetrics().density;
        int minPx = Math.round(36f * density);
        int maxPx = Math.round(44f * density);
        int defaultPx = Math.round(38f * density);
        int sideMargin = Math.round(3f * density);

        int targetW = clampSize(orig != null ? orig.width : -1, minPx, maxPx, defaultPx);
        int targetH = clampSize(orig != null ? orig.height : -1, minPx, maxPx, defaultPx);

        if (parent instanceof LinearLayout) {
            LinearLayout.LayoutParams dst;
            if (orig instanceof LinearLayout.LayoutParams) {
                LinearLayout.LayoutParams src = (LinearLayout.LayoutParams) orig;
                if (src.width == 0 && src.weight > 0f) {
                    // Equal-weight horizontal toolbar (e.g. UpdateStatusView bottom bar)
                    dst = new LinearLayout.LayoutParams(0, targetH, src.weight);
                } else {
                    dst = new LinearLayout.LayoutParams(targetW, targetH);
                }
                dst.gravity = src.gravity != -1 ? src.gravity : Gravity.CENTER_VERTICAL;
                dst.setMargins(
                        Math.max(sideMargin, src.leftMargin),
                        src.topMargin,
                        Math.max(sideMargin, src.rightMargin),
                        src.bottomMargin
                );
            } else {
                dst = new LinearLayout.LayoutParams(targetW, targetH);
                dst.gravity = Gravity.CENTER_VERTICAL;
                dst.setMargins(sideMargin, 0, sideMargin, 0);
            }
            return dst;
        }

        if (parent instanceof RelativeLayout && orig instanceof RelativeLayout.LayoutParams) {
            RelativeLayout.LayoutParams dst = new RelativeLayout.LayoutParams(targetW, targetH);
            if (anchor.getId() != View.NO_ID) {
                dst.addRule(RelativeLayout.END_OF, anchor.getId());
                dst.addRule(RelativeLayout.RIGHT_OF, anchor.getId());
                dst.addRule(RelativeLayout.ALIGN_TOP, anchor.getId());
                dst.addRule(RelativeLayout.ALIGN_BOTTOM, anchor.getId());
            } else {
                dst.addRule(RelativeLayout.CENTER_VERTICAL);
            }
            dst.setMargins(sideMargin, 0, sideMargin, 0);
            return dst;
        }

        if (orig instanceof ViewGroup.MarginLayoutParams) {
            ViewGroup.MarginLayoutParams src = (ViewGroup.MarginLayoutParams) orig;
            ViewGroup.MarginLayoutParams dst = new ViewGroup.MarginLayoutParams(targetW, targetH);
            dst.setMargins(
                    Math.max(sideMargin, src.leftMargin),
                    src.topMargin,
                    Math.max(sideMargin, src.rightMargin),
                    src.bottomMargin
            );
            return dst;
        }
        return new ViewGroup.LayoutParams(targetW, targetH);
    }

    private static int clampSize(int rawPx, int minPx, int maxPx, int defaultPx) {
        if (rawPx <= 0) return defaultPx;
        return Math.max(minPx, Math.min(maxPx, rawPx));
    }

    /**
     * Computes WCAG 2.1 relative luminance in {@code [0.0, 1.0]} for an ARGB color.
     */
    static double computeRelativeLuminance(int argb) {
        double r = linearizeChannel(((argb >> 16) & 0xFF) / 255.0);
        double g = linearizeChannel(((argb >> 8) & 0xFF) / 255.0);
        double b = linearizeChannel((argb & 0xFF) / 255.0);
        return 0.2126 * r + 0.7152 * g + 0.0722 * b;
    }

    private static double linearizeChannel(double c) {
        return c <= 0.03928 ? (c / 12.92) : Math.pow((c + 0.055) / 1.055, 2.4);
    }

    /** Computes WCAG 2.1 contrast ratio in {@code [1.0, 21.0]} between two opaque ARGB colors. */
    static double computeContrastRatio(int colorA, int colorB) {
        double l1 = computeRelativeLuminance(colorA);
        double l2 = computeRelativeLuminance(colorB);
        double lighter = Math.max(l1, l2);
        double darker = Math.min(l1, l2);
        return (lighter + 0.05) / (darker + 0.05);
    }

    /** Returns {@code true} when an opaque/semi-opaque background color is dark enough for dark-mode styling. */
    static boolean isDarkColor(int argb) {
        return computeRelativeLuminance(argb) < 0.42;
    }

    /**
     * Selects a high-contrast circular badge palette for the 4-color Google Photos pinwheel:
     * <ul>
     *   <li>Dark / AMOLED / dark custom bars: solid pure white disc ({@code #FFFFFF}) with luminous halo ring
     *       (21:1 contrast on AMOLED {@code #000000}, 18.7:1 on Dark {@code #121212}).</li>
     *   <li>Light / light custom bars: solid white disc with crisp slate border ({@code #70757A}) so the
     *       button edge and 4-color pinwheel stand out cleanly against white/light composer surfaces.</li>
     * </ul>
     */
    static BadgePalette resolveBadgePalette(boolean darkSurface) {
        if (darkSurface) {
            return new BadgePalette(0xFFFFFFFF, 0xFFE2E8F0, 0x55FFFFFF);
        }
        return new BadgePalette(0xFFFFFFFF, 0xFF70757A, 0x1A000000);
    }

    static boolean isDarkSurface(Context ctx, View anchorView) {
        // 1. Inspect explicit background ColorDrawable on anchor and ancestors (handles AMOLED & Custom themes)
        View cur = anchorView;
        int depth = 0;
        while (cur != null && depth++ < 6) {
            Drawable bg = cur.getBackground();
            if (bg instanceof ColorDrawable) {
                int color = ((ColorDrawable) bg).getColor();
                int alpha = (color >>> 24) & 0xFF;
                if (alpha >= 128) {
                    return isDarkColor(color);
                }
            }
            ViewParent p = cur.getParent();
            cur = (p instanceof View) ? (View) p : null;
        }

        // 2. Inspect Zalo's internal dark/AMOLED theme & Android night mode configuration
        if (ctx != null) {
            try {
                if (ZaloUi.isDarkMode(ctx, anchorView)) {
                    return true;
                }
            } catch (Throwable ignored) { }

            try {
                int uiMode = ctx.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
                if (uiMode == Configuration.UI_MODE_NIGHT_YES) {
                    return true;
                }
            } catch (Throwable ignored) { }

            // 3. Inspect active theme colorBackground attribute (catches Zalo internal dark/AMOLED themes)
            try {
                TypedArray ta = ctx.obtainStyledAttributes(new int[] { android.R.attr.colorBackground });
                try {
                    int bgColor = ta.getColor(0, 0);
                    if (((bgColor >>> 24) & 0xFF) >= 128) {
                        return isDarkColor(bgColor);
                    }
                } finally {
                    ta.recycle();
                }
            } catch (Throwable ignored) { }
        }
        return false;
    }

    /** High-contrast tint for the fallback gallery icon on dark/AMOLED vs light comment bars (#20). */
    static int resolveFallbackTintColor(boolean darkSurface) {
        return darkSurface ? 0xFFF4F7FF : 0xFF1F2937;
    }

    /** Subtle circular badge fill so Google Photos / fallback icon stays unmistakable on black AMOLED (#20). */
    static int resolveBackdropFillColor(boolean darkSurface) {
        return darkSurface ? 0x2EFFFFFF : 0x14000000;
    }

    /** Subtle 1dp circular badge outline for dark/AMOLED vs light comment bars (#20). */
    static int resolveBackdropStrokeColor(boolean darkSurface) {
        return darkSurface ? 0x59FFFFFF : 0x26000000;
    }

    private static Drawable buildPhotosBadgeDrawable(Context ctx, View anchorView) {
        boolean dark = isDarkSurface(ctx, anchorView);
        float density = ctx != null ? ctx.getResources().getDisplayMetrics().density : 3f;
        return new GooglePhotosBadgeDrawable(resolveBadgePalette(dark), density);
    }

    /**
     * Resolution-independent 4-color Google Photos pinwheel inside a high-contrast circular badge.
     * Eliminates monochrome/themed launcher icon invisibility in Dark, AMOLED, and Custom themes.
     */
    private static final class GooglePhotosBadgeDrawable extends Drawable {
        private final BadgePalette palette;
        private final float density;
        private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint haloPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint petalPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path petalPath = new Path();
        private final RectF arcRect = new RectF();
        private int currentAlpha = 255;

        GooglePhotosBadgeDrawable(BadgePalette palette, float density) {
            this.palette = palette;
            this.density = Math.max(1f, density);

            fillPaint.setStyle(Paint.Style.FILL);
            fillPaint.setColor(palette.badgeFillColor);

            borderPaint.setStyle(Paint.Style.STROKE);
            borderPaint.setColor(palette.borderColor);
            borderPaint.setStrokeWidth(Math.max(1.2f, 1.25f * this.density));

            haloPaint.setStyle(Paint.Style.STROKE);
            haloPaint.setColor(palette.outerHaloColor);
            haloPaint.setStrokeWidth(Math.max(1.5f, 1.6f * this.density));

            petalPaint.setStyle(Paint.Style.FILL);
        }

        @Override
        public void draw(Canvas canvas) {
            Rect b = getBounds();
            if (b.isEmpty()) return;
            float cx = b.exactCenterX();
            float cy = b.exactCenterY();
            float half = Math.min(b.width(), b.height()) * 0.5f;
            float strokeInset = haloPaint.getStrokeWidth() * 0.6f;
            float badgeR = Math.max(2f, half - strokeInset);

            // Outer contrast halo + crisp circular badge disc + hairline border
            canvas.drawCircle(cx, cy, badgeR, haloPaint);
            canvas.drawCircle(cx, cy, badgeR - (0.4f * density), fillPaint);
            canvas.drawCircle(cx, cy, badgeR - (0.6f * density), borderPaint);

            // Draw the 4 semicircular Google Photos pinwheel petals around (cx, cy)
            float arm = badgeR * 0.62f;
            float halfArm = arm * 0.5f;

            // Top petal (Red, semicircle extending upward along the top-right quadrant)
            drawSemicirclePetal(canvas, PINWHEEL_RED, cx - halfArm, cy - arm, cx + halfArm, cy, -90f, 180f);
            // Right petal (Yellow, semicircle extending rightward along the bottom-right quadrant)
            drawSemicirclePetal(canvas, PINWHEEL_YELLOW, cx, cy - halfArm, cx + arm, cy + halfArm, 0f, 180f);
            // Bottom petal (Green, semicircle extending downward along the bottom-left quadrant)
            drawSemicirclePetal(canvas, PINWHEEL_GREEN, cx - halfArm, cy, cx + halfArm, cy + arm, 90f, 180f);
            // Left petal (Blue, semicircle extending leftward along the top-left quadrant)
            drawSemicirclePetal(canvas, PINWHEEL_BLUE, cx - arm, cy - halfArm, cx, cy + halfArm, 180f, 180f);
        }

        private void drawSemicirclePetal(
                Canvas canvas,
                int color,
                float left,
                float top,
                float right,
                float bottom,
                float startAngle,
                float sweepAngle
        ) {
            petalPaint.setColor(color);
            petalPaint.setAlpha(currentAlpha);
            petalPath.reset();
            arcRect.set(left, top, right, bottom);
            petalPath.arcTo(arcRect, startAngle, sweepAngle, true);
            petalPath.close();
            canvas.drawPath(petalPath, petalPaint);
        }

        @Override
        public int getIntrinsicWidth() {
            return Math.round(30f * density);
        }

        @Override
        public int getIntrinsicHeight() {
            return Math.round(30f * density);
        }

        @Override
        public void setAlpha(int alpha) {
            currentAlpha = Math.max(0, Math.min(255, alpha));
            fillPaint.setAlpha(currentAlpha);
            borderPaint.setAlpha(currentAlpha);
            haloPaint.setAlpha(Math.min(currentAlpha, (palette.outerHaloColor >>> 24) & 0xFF));
            invalidateSelf();
        }

        @Override
        public void setColorFilter(ColorFilter colorFilter) {
            fillPaint.setColorFilter(colorFilter);
            borderPaint.setColorFilter(colorFilter);
            petalPaint.setColorFilter(colorFilter);
            invalidateSelf();
        }

        @Override
        @SuppressWarnings("deprecation")
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }

    // -------------------------------------------------------------------------
    // Picker Intent Builder & Lifecycle-Safe Launch
    // -------------------------------------------------------------------------

    static String selectPickerAction(int sdkInt, boolean hasGooglePhotos) {
        if (hasGooglePhotos) return Intent.ACTION_GET_CONTENT;
        if (sdkInt >= 33) return MediaStore.ACTION_PICK_IMAGES;
        return Intent.ACTION_CHOOSER;
    }

    /** Builds the best single-photo Intent (kept for backward compatibility &amp; unit tests). */
    static Intent buildPickerIntent(Context ctx, int sdkInt) {
        return buildPickerIntent(ctx, sdkInt, false);
    }

    /**
     * Builds the best available cloud-capable photo picker Intent:
     * Google Photos directly if installed, else Android 13+ System Photo Picker
     * ({@code ACTION_PICK_IMAGES}), else standard {@code ACTION_GET_CONTENT} chooser.
     * Always grants {@link Intent#FLAG_GRANT_READ_URI_PERMISSION} and enables multi-select for posts.
     */
    static Intent buildPickerIntent(Context ctx, int sdkInt, boolean allowMultiple) {
        if (ctx != null) {
            PackageManager pm = ctx.getPackageManager();
            if (pm != null) {
                for (String pkg : new String[] { STOCK_PHOTOS_PKG, MORPHE_PHOTOS_PKG }) {
                    try {
                        if (pm.getPackageInfo(pkg, 0) != null) {
                            Intent gp = new Intent(Intent.ACTION_GET_CONTENT);
                            gp.setType("image/*");
                            gp.addCategory(Intent.CATEGORY_OPENABLE);
                            gp.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                            if (allowMultiple) {
                                gp.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
                            }
                            List<ResolveInfo> resolved = pm.queryIntentActivities(gp, 0);
                            if (resolved != null) {
                                for (ResolveInfo ri : resolved) {
                                    if (ri != null && ri.activityInfo != null
                                            && pkg.equals(ri.activityInfo.packageName)) {
                                        gp.setComponent(new ComponentName(pkg, ri.activityInfo.name));
                                        return gp;
                                    }
                                }
                            }
                        }
                    } catch (Throwable ignored) { }
                }
            }
        }
        if (sdkInt >= 33) {
            Intent pickImages = new Intent(MediaStore.ACTION_PICK_IMAGES);
            pickImages.setType("image/*");
            pickImages.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            if (allowMultiple) {
                int maxPick = MAX_POST_PHOTOS;
                try {
                    if (Build.VERSION.SDK_INT >= 33) {
                        maxPick = Math.min(MAX_POST_PHOTOS, Api33MediaStore.getMaxPickLimit());
                    }
                } catch (Throwable ignored) { }
                if (maxPick >= 2) {
                    pickImages.putExtra(MediaStore.EXTRA_PICK_IMAGES_MAX, maxPick);
                }
            }
            return pickImages;
        }
        Intent fallback = new Intent(Intent.ACTION_GET_CONTENT);
        fallback.setType("image/*");
        fallback.addCategory(Intent.CATEGORY_OPENABLE);
        fallback.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        if (allowMultiple) {
            fallback.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
        }
        boolean vi = ctx != null && ZaloEnv.isVietnamese(Patch.WALL_COMMENT_GOOGLE_PHOTOS_PICKER, ctx);
        String chooserTitle = allowMultiple
                ? (vi ? "Chọn ảnh đăng bài" : "Choose post photos")
                : (vi ? "Chọn ảnh bình luận" : "Choose comment photo");
        Intent chooser = Intent.createChooser(fallback, chooserTitle);
        chooser.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        return chooser;
    }

    private static final class Api33MediaStore {
        static int getMaxPickLimit() {
            return MediaStore.getPickImagesMaxLimit();
        }
    }

    /** Launches single-photo picker for {@code QuickCommentView} (backward-compatible entrypoint). */
    public static void launchPicker(Object quickCommentView, Context context) {
        if (!(quickCommentView instanceof View)) return;
        View anchor = (View) quickCommentView;
        if (unwrapActivity(context) != unwrapActivity(anchor.getContext())) return;
        WeakReference<Object> owner = new WeakReference<>(quickCommentView);
        PICKER_OWNERS.put(anchor, owner);
        launchPickerForSurface(SURFACE_QUICK_COMMENT, anchor, owner, false);
    }

    @SuppressWarnings("deprecation")
    private static boolean launchPickerForSurface(int surfaceMode, View anchor,
            WeakReference<Object> owner, boolean allowMultiple) {
        Activity activity = unwrapActivity(anchor.getContext());
        if (activity == null || surfaceMode <= 0 || surfaceMode >= SURFACE_COUNT) return false;
        PickerTarget target = new PickerTarget(activity, anchor, owner, surfaceMode);
        if (target.resolve() == null) return false;
        FragmentManager fm = null;
        WallCommentPickerFragment frag = null;
        try {
            fm = activity.getFragmentManager();
            Fragment existing = fm.findFragmentByTag(FRAGMENT_TAG);
            if (existing != null) return false;
            frag = WallCommentPickerFragment.newInstance(surfaceMode, allowMultiple);
            frag.target = target;
            fm.beginTransaction().add(frag, FRAGMENT_TAG).commitAllowingStateLoss();
            fm.executePendingTransactions();
            Intent intent = buildPickerIntent(activity, Build.VERSION.SDK_INT, allowMultiple);
            frag.startActivityForResult(intent, REQUEST_CODE_PICK_PHOTO);
            return true;
        } catch (Throwable error) {
            if (fm != null && frag != null) {
                try {
                    fm.beginTransaction().remove(frag).commitAllowingStateLoss();
                } catch (Throwable ignored) { }
            }
            ZaxorLog.w(Patch.WALL_COMMENT_GOOGLE_PHOTOS_PICKER, TAG, "launchPickerForSurface failed", error);
            boolean vi = ZaloEnv.isVietnamese(Patch.WALL_COMMENT_GOOGLE_PHOTOS_PICKER, activity);
            Toast.makeText(activity,
                    vi ? "Không thể mở trình chọn ảnh." : "Could not open photo picker.",
                    Toast.LENGTH_SHORT).show();
            return false;
        }
    }

    static boolean samePickerOwner(Object requested, Object current, String account, String activeAccount) {
        return sameBinding(requested, current) && account != null && !account.isEmpty()
                && !"0".equals(account) && !"default".equals(account) && account.equals(activeAccount);
    }

    static boolean sameBinding(Object expected, Object current) {
        return expected != null && expected == current;
    }

    private static Object deliveryOwner(int surface, Object host) {
        if (host == null) return null;
        if (surface == SURFACE_STATUS_COMPOSER) return host;
        String name = switch (surface) {
            case SURFACE_QUICK_COMMENT -> bakedPresenterFieldName();
            case SURFACE_FEED_DETAIL -> bakedDetailPresenterFieldName();
            case SURFACE_IMAGE_COMMENT -> bakedImagePresenterFieldName();
            default -> "";
        };
        if (name.isEmpty()) return null;
        try {
            Field field = findDeclaredField(host.getClass(), name);
            if (field == null || java.lang.reflect.Modifier.isStatic(field.getModifiers())) return null;
            field.setAccessible(true);
            return field.get(host);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError unavailable) {
            return null;
        }
    }

    private static final class PickerTarget {
        final WeakReference<Activity> activity;
        final WeakReference<View> anchor;
        final WeakReference<Object> owner;
        final WeakReference<Object> receiver;
        final String account;
        final int surface;

        PickerTarget(Activity activity, View anchor, WeakReference<Object> owner, int surface) {
            this.activity = new WeakReference<>(activity);
            this.anchor = new WeakReference<>(anchor);
            this.owner = owner;
            this.surface = surface;
            receiver = new WeakReference<>(deliveryOwner(surface, owner.get()));
            account = ZaloEnv.currentAccount(Patch.WALL_COMMENT_GOOGLE_PHOTOS_PICKER);
        }

        Object resolve() {
            Activity a = activity.get();
            View v = anchor.get();
            if (a == null || v == null || a.isFinishing() || a.isDestroyed() || !v.isAttachedToWindow()
                    || unwrapActivity(v.getContext()) != a || !isEnabled(a)) return null;
            String active = ZaloEnv.currentAccount(Patch.WALL_COMMENT_GOOGLE_PHOTOS_PICKER);
            Object expected = receiver.get();
            return samePickerOwner(owner, PICKER_OWNERS.get(v), account, active)
                && sameBinding(expected, deliveryOwner(surface, owner.get())) ? expected : null;
        }
    }

    private static Activity unwrapActivity(Context context) {
        Context cur = context;
        int depth = 0;
        while (cur instanceof ContextWrapper && depth++ < 12) {
            if (cur instanceof Activity) return (Activity) cur;
            cur = ((ContextWrapper) cur).getBaseContext();
        }
        return cur instanceof Activity ? (Activity) cur : null;
    }

    // -------------------------------------------------------------------------
    // URI Security, Image Validation, Cloud-Stream Copy & Temp Cleanup
    // -------------------------------------------------------------------------

    static boolean isAllowedContentUri(Uri uri) {
        if (uri == null || !"content".equalsIgnoreCase(uri.getScheme())) return false;
        String auth = uri.getAuthority();
        return auth != null && !auth.trim().isEmpty();
    }

    static boolean isOwnAuthority(String authority, String ownPackage) {
        if (authority == null || authority.trim().isEmpty()) return true;
        if (ownPackage == null || ownPackage.isEmpty()) return false;
        String lowAuth = authority.trim().toLowerCase(Locale.ROOT);
        String lowPkg = ownPackage.trim().toLowerCase(Locale.ROOT);
        return lowAuth.equals(lowPkg) || lowAuth.startsWith(lowPkg + ".");
    }

    static boolean hasAllowedImageMagicBytes(byte[] head, int len) {
        return isValidImageHeader(head, len);
    }

    /**
     * Confused-deputy defense: rejects {@code content://} URIs backed by our own UID/package
     * so a malicious chooser target on API 26-32 cannot reflect Zalo's private FileProvider files.
     */
    static boolean isOwnProviderUri(Context appContext, Uri uri) {
        if (appContext == null || uri == null) return true;
        if (uri.getUserInfo() != null) return true;
        String authority = uri.getAuthority();
        if (authority == null || authority.isEmpty()) return true;
        int atIdx = authority.lastIndexOf('@');
        if (atIdx >= 0) {
            authority = authority.substring(atIdx + 1);
        }
        if (authority.isEmpty()) return true;
        String authLower = authority.toLowerCase(Locale.ROOT);
        String ownPkg = appContext.getPackageName();
        if (ownPkg != null && !ownPkg.isEmpty()) {
            String ownLower = ownPkg.toLowerCase(Locale.ROOT);
            if (authLower.equals(ownLower) || authLower.startsWith(ownLower + ".")) {
                return true;
            }
        }
        try {
            PackageManager pm = appContext.getPackageManager();
            if (pm != null) {
                ProviderInfo pi = pm.resolveContentProvider(authority, 0);
                if (pi != null && pi.applicationInfo != null && pi.applicationInfo.uid == Process.myUid()) {
                    return true;
                }
            }
        } catch (Throwable ignored) { }
        return false;
    }

    /**
     * Validates real image file magic bytes (JPEG, PNG, GIF, WEBP, HEIF/HEIC/AVIF still-image brands)
     * so non-image payloads cannot bypass validation when {@code ContentResolver.getType()} returns null.
     */
    static boolean isValidImageHeader(byte[] header, int len) {
        if (header == null || len < 4) return false;
        // JPEG: FF D8 FF
        if ((header[0] & 0xFF) == 0xFF && (header[1] & 0xFF) == 0xD8 && (header[2] & 0xFF) == 0xFF) {
            return true;
        }
        // PNG: 89 50 4E 47 (accept 4-byte or full 8-byte header)
        if ((header[0] & 0xFF) == 0x89 && header[1] == 'P' && header[2] == 'N' && header[3] == 'G') {
            if (len < 8) return true;
            return header[4] == 0x0D && header[5] == 0x0A && header[6] == 0x1A && header[7] == 0x0A;
        }
        // GIF87a / GIF89a
        if (len >= 6
                && header[0] == 'G' && header[1] == 'I' && header[2] == 'F' && header[3] == '8'
                && (header[4] == '7' || header[4] == '9') && header[5] == 'a') {
            return true;
        }
        // WEBP: RIFF....WEBP
        if (len >= 12
                && header[0] == 'R' && header[1] == 'I' && header[2] == 'F' && header[3] == 'F'
                && header[8] == 'W' && header[9] == 'E' && header[10] == 'B' && header[11] == 'P') {
            return true;
        }
        // ISO BMFF still-image brands (HEIF/HEIC/AVIF): ....ftyp + image major brand (reject MP4 video containers)
        if (len >= 12
                && header[4] == 'f' && header[5] == 't' && header[6] == 'y' && header[7] == 'p') {
            String brand = new String(new char[]{
                    (char) (header[8] & 0xFF),
                    (char) (header[9] & 0xFF),
                    (char) (header[10] & 0xFF),
                    (char) (header[11] & 0xFF),
            });
            return "heic".equals(brand) || "heix".equals(brand) || "hevc".equals(brand)
                    || "hevx".equals(brand) || "mif1".equals(brand) || "msf1".equals(brand)
                    || "avif".equals(brand) || "avis".equals(brand);
        }
        return false;
    }

    static Uri extractSelectedUri(Intent data) {
        List<Uri> uris = extractSelectedUris(data, false);
        return uris.isEmpty() ? null : uris.get(0);
    }

    static List<Uri> extractSelectedUris(Intent data, boolean allowMultiple) {
        if (data == null) return Collections.emptyList();
        int limit = allowMultiple ? MAX_POST_PHOTOS : 1;
        Set<Uri> out = new LinkedHashSet<>();

        ClipData clip = data.getClipData();
        if (clip != null && clip.getItemCount() > 0) {
            int count = clip.getItemCount();
            for (int i = 0; i < count && out.size() < limit; i++) {
                ClipData.Item item = clip.getItemAt(i);
                Uri clipUri = item != null ? item.getUri() : null;
                if (isAllowedContentUri(clipUri)) {
                    out.add(clipUri);
                }
            }
        }
        if (out.isEmpty()) {
            Uri direct = data.getData();
            if (isAllowedContentUri(direct)) {
                out.add(direct);
            }
        }
        return out.isEmpty() ? Collections.emptyList() : new ArrayList<>(out);
    }

    static String resolveExtension(String mimeType) {
        if (mimeType == null) return ".jpg";
        String lower = mimeType.toLowerCase(Locale.ROOT);
        if (lower.contains("png")) return ".png";
        if (lower.contains("webp")) return ".webp";
        if (lower.contains("gif")) return ".gif";
        if (lower.contains("heic") || lower.contains("heif")) return ".heic";
        if (lower.contains("avif")) return ".avif";
        return ".jpg";
    }

    static void cleanupStaleTempFiles(File cacheDir, long nowMs) {
        if (cacheDir == null || !cacheDir.isDirectory()) return;
        File[] files = cacheDir.listFiles();
        if (files == null) return;
        for (File f : files) {
            if (f == null || !f.getName().startsWith(TEMP_PREFIX)) continue;
            try {
                if (Files.isSymbolicLink(f.toPath())) continue;
            } catch (Throwable ignored) { continue; }
            if (f.isFile() && (nowMs - f.lastModified()) > STALE_TEMP_AGE_MS) {
                //noinspection ResultOfMethodCallIgnored
                f.delete();
            }
        }
    }

    private static void importSelectedUris(Context appContext, List<Uri> uris, PickerTarget target) {
        if (appContext == null || uris == null || uris.isEmpty()) return;
        final List<Uri> safeBatch = new ArrayList<>(uris.size());
        for (Uri uri : uris) {
            if (!isAllowedContentUri(uri)) continue;
            if (isOwnProviderUri(appContext, uri)) {
                ZaxorLog.w(Patch.WALL_COMMENT_GOOGLE_PHOTOS_PICKER, TAG,
                        "Rejected own-provider content URI from external photo picker");
                continue;
            }
            safeBatch.add(uri);
        }
        if (safeBatch.isEmpty()) return;

        COPY_EXECUTOR.execute(() -> {
            File cacheDir = appContext.getCacheDir();
            cleanupStaleTempFiles(cacheDir, System.currentTimeMillis());

            ContentResolver cr = appContext.getContentResolver();
            ArrayList<String> copiedPaths = new ArrayList<>(safeBatch.size());
            for (Uri uri : safeBatch) {
                String path = copySingleVerifiedImage(cr, cacheDir, uri);
                if (path != null) {
                    copiedPaths.add(path);
                }
            }
            if (copiedPaths.isEmpty()) {
                MAIN_HANDLER.post(() -> {
                    boolean vi = ZaloEnv.isVietnamese(Patch.WALL_COMMENT_GOOGLE_PHOTOS_PICKER, appContext);
                    Toast.makeText(appContext,
                            vi ? "Không thể tải ảnh đã chọn (định dạng không hỗ trợ hoặc quá 20MB)."
                                    : "Could not import selected photo (unsupported format or over 20 MB).",
                            Toast.LENGTH_SHORT).show();
                });
                return;
            }
            MAIN_HANDLER.post(() -> {
                Object receiver = target.resolve();
                if (receiver == null) {
                    COPY_EXECUTOR.execute(() -> {
                        for (String path : copiedPaths) new File(path).delete();
                    });
                    return;
                }
                deliverMediaPaths(target.surface, receiver, copiedPaths);
            });
        });
    }

    private static String copySingleVerifiedImage(ContentResolver cr, File cacheDir, Uri uri) {
        String mime = null;
        try {
            mime = cr.getType(uri);
        } catch (Throwable ignored) { }
        if (mime != null && !mime.toLowerCase(Locale.ROOT).startsWith("image/")) {
            ZaxorLog.w(Patch.WALL_COMMENT_GOOGLE_PHOTOS_PICKER, TAG,
                    "Rejected non-image MIME type from photo picker: " + mime);
            return null;
        }
        File outFile;
        try {
            outFile = File.createTempFile(TEMP_PREFIX, resolveExtension(mime), cacheDir);
        } catch (Throwable error) {
            ZaxorLog.w(Patch.WALL_COMMENT_GOOGLE_PHOTOS_PICKER, TAG, "Failed to allocate temp photo file", error);
            return null;
        }

        long total = 0;
        byte[] header = new byte[16];
        int headerLen = 0;
        try (InputStream in = cr.openInputStream(uri);
             FileOutputStream out = new FileOutputStream(outFile)) {
            if (in == null) {
                //noinspection ResultOfMethodCallIgnored
                outFile.delete();
                return null;
            }
            byte[] buf = new byte[16384];
            int n;
            while ((n = in.read(buf)) != -1) {
                if (headerLen < header.length) {
                    int take = Math.min(header.length - headerLen, n);
                    System.arraycopy(buf, 0, header, headerLen, take);
                    headerLen += take;
                }
                total += n;
                if (total > MAX_COPY_BYTES) {
                    throw new IllegalStateException("Selected image exceeds 20 MB safety cap");
                }
                out.write(buf, 0, n);
            }
            if (total <= 0 || !isValidImageHeader(header, headerLen)) {
                throw new IllegalStateException("Selected file failed image magic-byte validation");
            }
            out.flush();
            return outFile.getAbsolutePath();
        } catch (Throwable error) {
            //noinspection ResultOfMethodCallIgnored
            outFile.delete();
            ZaxorLog.w(Patch.WALL_COMMENT_GOOGLE_PHOTOS_PICKER, TAG, "Failed to copy picked photo", error);
            return null;
        }
    }

    // -------------------------------------------------------------------------
    // Multi-Surface Delivery (Comments + New Wall Posts)
    // -------------------------------------------------------------------------

    private static void deliverMediaPaths(int surfaceMode, Object receiver, List<String> localPaths) {
        if (localPaths == null || localPaths.isEmpty()) return;
        if (surfaceMode <= 0 || surfaceMode >= SURFACE_COUNT) return;
        if (receiver == null) return;

        if (surfaceMode == SURFACE_STATUS_COMPOSER) {
            deliverMediaPathsToStatusComposer(receiver, localPaths);
        } else {
            deliverMediaPathToCommentPresenter(surfaceMode, receiver, localPaths.get(0));
        }
    }

    private static void deliverMediaPathToCommentPresenter(int surfaceMode, Object presenter, String localPath) {
        if (presenter == null || localPath == null || localPath.isEmpty()) return;

        final String methodName;
        switch (surfaceMode) {
            case SURFACE_QUICK_COMMENT:
                methodName = bakedPresenterOnMediaMethodName();
                break;
            case SURFACE_FEED_DETAIL:
                methodName = bakedDetailPresenterOnMediaMethodName();
                break;
            case SURFACE_IMAGE_COMMENT:
                methodName = bakedImagePresenterOnMediaMethodName();
                break;
            default:
                return;
        }
        if (methodName.isEmpty()) {
            ZaxorLog.w(Patch.WALL_COMMENT_GOOGLE_PHOTOS_PICKER, TAG,
                    "Missing baked presenter metadata for surface=" + surfaceMode);
            return;
        }
        try {
            Object mediaItem = constructZaloMediaItem(presenter.getClass().getClassLoader(), localPath);
            ArrayList<Object> items = new ArrayList<>(1);
            items.add(mediaItem);

            Method cb = findMediaCallbackMethod(presenter.getClass(), methodName);
            if (cb == null) return;
            cb.setAccessible(true);
            cb.invoke(presenter, items);
        } catch (Throwable error) {
            ZaxorLog.w(Patch.WALL_COMMENT_GOOGLE_PHOTOS_PICKER, TAG,
                    "Failed to deliver picked photo to comment surface=" + surfaceMode, error);
        }
    }

    private static void deliverMediaPathsToStatusComposer(Object statusView, List<String> localPaths) {
        String onMediaMethod = bakedStatusOnMediaMethodName();
        String selectedFieldName = bakedStatusSelectedPhotosFieldName();
        if (onMediaMethod.isEmpty()) {
            ZaxorLog.w(Patch.WALL_COMMENT_GOOGLE_PHOTOS_PICKER, TAG,
                    "Missing baked UpdateStatusView photo callback metadata");
            return;
        }
        try {
            ClassLoader cl = statusView.getClass().getClassLoader();
            List<Object> newItems = new ArrayList<>(localPaths.size());
            for (String path : localPaths) {
                if (path != null && !path.isEmpty()) {
                    newItems.add(constructZaloMediaItem(cl, path));
                }
            }
            if (newItems.isEmpty()) return;

            List<Object> existingItems = null;
            if (!selectedFieldName.isEmpty()) {
                Field ef = findDeclaredField(statusView.getClass(), selectedFieldName);
                if (ef != null) {
                    ef.setAccessible(true);
                    Object cur = ef.get(statusView);
                    if (cur instanceof List) {
                        @SuppressWarnings("unchecked")
                        List<Object> cast = (List<Object>) cur;
                        existingItems = cast;
                    }
                }
            }

            ArrayList<Object> merged = mergePostMediaItems(existingItems, newItems);
            Method cb = findTwoArrayListCallbackMethod(statusView.getClass(), onMediaMethod);
            if (cb == null) return;
            cb.setAccessible(true);
            cb.invoke(statusView, merged, new ArrayList<>());
        } catch (Throwable error) {
            ZaxorLog.w(Patch.WALL_COMMENT_GOOGLE_PHOTOS_PICKER, TAG,
                    "Failed to deliver picked photos to UpdateStatusView", error);
        }
    }

    /**
     * Merges already-attached post photos with newly picked photos without losing existing selections
     * and avoiding duplicate item references.
     */
    static ArrayList<Object> mergePostMediaItems(List<?> existing, List<?> added) {
        ArrayList<Object> merged = new ArrayList<>();
        if (existing != null) {
            for (Object item : existing) {
                if (item != null) merged.add(item);
            }
        }
        if (added != null) {
            for (Object item : added) {
                if (item != null && !merged.contains(item)) {
                    merged.add(item);
                }
            }
        }
        return merged;
    }

    private static Object constructZaloMediaItem(ClassLoader classLoader, String localPath) throws Exception {
        Class<?> mediaItemClass = ZaloReflectCache.findClass(classLoader, ZALO_MEDIA_ITEM_CLASS);
        Constructor<?> ctor = ZaloReflectCache.findConstructor(mediaItemClass, String.class);
        if (ctor == null) throw new ClassNotFoundException(ZALO_MEDIA_ITEM_CLASS);
        return ctor.newInstance(localPath);
    }

    private static Field findDeclaredField(Class<?> cls, String name) {
        return ZaloReflectCache.findField(cls, name);
    }

    static Method findMediaCallbackMethod(Class<?> cls, String name) {
        Method m = ZaloReflectCache.findMethod(cls, name, ArrayList.class);
        if (m != null) return m;
        m = ZaloReflectCache.findMethod(cls, name, List.class);
        if (m != null) return m;
        m = ZaloReflectCache.findPublicMethod(cls, name, ArrayList.class);
        if (m != null) return m;
        return ZaloReflectCache.findPublicMethod(cls, name, List.class);
    }

    static Method findTwoArrayListCallbackMethod(Class<?> cls, String name) {
        Method m = ZaloReflectCache.findMethod(cls, name, ArrayList.class, ArrayList.class);
        if (m != null) return m;
        return ZaloReflectCache.findMethod(cls, name, List.class, List.class);
    }

    @SuppressWarnings("deprecation")
    public static final class WallCommentPickerFragment extends Fragment {
        private int surfaceMode = SURFACE_QUICK_COMMENT;
        private boolean allowMultiple = false;
        private PickerTarget target;

        static WallCommentPickerFragment newInstance(int surfaceMode, boolean allowMultiple) {
            WallCommentPickerFragment f = new WallCommentPickerFragment();
            Bundle args = new Bundle();
            args.putInt(ARG_SURFACE_MODE, surfaceMode);
            args.putBoolean(ARG_ALLOW_MULTIPLE, allowMultiple);
            f.setArguments(args);
            return f;
        }

        @Override
        public void onCreate(Bundle savedInstanceState) {
            super.onCreate(savedInstanceState);
            Bundle src = savedInstanceState != null ? savedInstanceState : getArguments();
            if (src != null) {
                surfaceMode = src.getInt(ARG_SURFACE_MODE, SURFACE_QUICK_COMMENT);
                allowMultiple = src.getBoolean(ARG_ALLOW_MULTIPLE, false);
            }
        }

        @Override
        public void onSaveInstanceState(Bundle outState) {
            super.onSaveInstanceState(outState);
            if (outState != null) {
                outState.putInt(ARG_SURFACE_MODE, surfaceMode);
                outState.putBoolean(ARG_ALLOW_MULTIPLE, allowMultiple);
            }
        }

        @Override
        public void onActivityResult(int requestCode, int resultCode, Intent data) {
            super.onActivityResult(requestCode, resultCode, data);
            if (requestCode != REQUEST_CODE_PICK_PHOTO) return;
            Activity act = getActivity();
            PickerTarget requested = target;
            target = null;
            try {
                if (resultCode == Activity.RESULT_OK && act != null && requested != null &&
                        requested.activity.get() == act && requested.resolve() != null) {
                    List<Uri> uris = extractSelectedUris(data, allowMultiple);
                    if (!uris.isEmpty()) {
                        importSelectedUris(act.getApplicationContext(), uris, requested);
                    }
                }
                // User cancellation (RESULT_CANCELED) or empty result exits cleanly without errors or temp files.
            } finally {
                try {
                    if (act != null && !act.isFinishing() && !act.isDestroyed()) {
                        act.getFragmentManager().beginTransaction().remove(this).commitAllowingStateLoss();
                    }
                } catch (Throwable ignored) { }
            }
        }
    }
}
