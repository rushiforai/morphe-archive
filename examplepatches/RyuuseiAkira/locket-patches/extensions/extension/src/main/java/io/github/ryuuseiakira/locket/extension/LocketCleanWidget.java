// extensions/extension/src/main/java/io/github/ryuuseiakira/locket/extension/LocketCleanWidget.java
// Java / Android API 26+ / Minimalist Home-Screen Widget customizer & live Widget Privacy Blur
//
// Upstream inspiration & attribution (GPL-3.0):
// - k4z3x0r/kazexor-patches (AppWidgetManager.updateAppWidget RemoteViews cleaner & Widget Privacy Blur concept)

package io.github.ryuuseiakira.locket.extension;

import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProviderInfo;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.os.Build;
import android.view.View;
import android.widget.RemoteViews;

import java.util.List;

/**
 * Customizes Locket's home-screen {@link RemoteViews} immediately before
 * {@code AppWidgetManager.updateAppWidget(int, RemoteViews)} and blurs the live widget photo
 * bitmap ({@code locket_image_view}) when Widget Privacy Blur is enabled.
 *
 * <p>Resolves every widget view ID dynamically via {@link Resources#getIdentifier} once per process
 * (zero hardcoded R-id integers) so the hooks survive resource renumbering across Locket builds.
 */
@SuppressWarnings("unused")
public final class LocketCleanWidget {

    static final String PHOTO_IMAGE_VIEW_NAME = "locket_image_view";

    static final String[] CAPTION_VIEW_NAMES = {
            "locket_caption_view",
            "locket_overlay_text_view",
            "locket_overlay_gradient_bg_view",
            "locket_music_caption_view",
            "locket_location_caption_view",
            "locket_weather_caption_view",
            "locket_link_caption_view",
            "locket_review_caption_view",
            "locket_review_caption_view_lg",
            "locket_review_caption_view_md",
            "locket_review_caption_view_sm",
            "locket_streak_caption_view",
    };

    static final String[] SENDER_AVATAR_VIEW_NAMES = {
            "locket_profile_view",
    };

    static final String[] BADGE_VIEW_NAMES = {
            "locket_missed_moments_badge",
            "locket_missed_moments_badge_max",
            "locket_streak_frame",
    };

    static final String[] FRAME_VIEW_NAMES = {
            "locket_frame",
            "locket_frame_view",
            "locket_remote_frame",
            "locket_remote_frame_above",
    };

    private static final class ResolvedWidgetIds {
        final String packageName;
        final int photoImageViewId;
        final int[] captionIds;
        final int[] senderAvatarIds;
        final int[] badgeIds;
        final int[] frameIds;

        ResolvedWidgetIds(
                String packageName,
                int photoImageViewId,
                int[] captionIds,
                int[] senderAvatarIds,
                int[] badgeIds,
                int[] frameIds
        ) {
            this.packageName = packageName;
            this.photoImageViewId = photoImageViewId;
            this.captionIds = captionIds;
            this.senderAvatarIds = senderAvatarIds;
            this.badgeIds = badgeIds;
            this.frameIds = frameIds;
        }
    }

    private static final Object ID_CACHE_LOCK = new Object();
    private static volatile ResolvedWidgetIds cachedIds;
    private static volatile Context primedContext;

    private LocketCleanWidget() {
    }

    /** Called at widget renderer entry so cold background updates have initialized settings & IDs. */
    public static void primeContext(Context context) {
        if (context == null) {
            return;
        }
        Context app = context.getApplicationContext();
        primedContext = app != null ? app : context;
        LocketPatchesSettings.init(primedContext);
    }

    static boolean isPrivacyBlurActive() {
        return !LocketPatchesSettings.isPaused()
                && LocketPatchesSettings.isApplied(LocketPatchFeature.CLEAN_MINIMAL_WIDGET)
                && LocketPatchesSettings.getOptionBoolean(LocketPatchOption.WIDGET_PRIVACY_BLUR);
    }

    /**
     * Hooked right before {@code RemoteViews.setImageViewBitmap(int, Bitmap)} in Locket's widget
     * renderer. When Widget Privacy Blur is active and {@code viewId} targets the main widget photo
     * ({@code locket_image_view}), returns a fast frosted-blurred copy (never recycling {@code source}).
     */
    public static Bitmap maybeBlurBitmap(int viewId, Bitmap source) {
        if (source == null || source.isRecycled()) {
            return source;
        }
        Context ctx = primedContext != null ? primedContext : LocketPatchesSettings.getAppContext();
        if (ctx == null) {
            return source;
        }
        LocketPatchesSettings.init(ctx);
        if (!isPrivacyBlurActive()) {
            return source;
        }
        try {
            Resources res = ctx.getResources();
            String pkg = ctx.getPackageName();
            if (res == null || pkg == null) {
                return source;
            }
            ResolvedWidgetIds ids = ensureResolvedIds(res, pkg);
            if (ids.photoImageViewId == 0 || viewId != ids.photoImageViewId) {
                return source;
            }
        } catch (Throwable ignored) {
            return source;
        }
        int strength = LocketPatchesSettings.getOptionInt(LocketPatchOption.WIDGET_BLUR_STRENGTH);
        try {
            Bitmap blurred = blurBitmapForWidget(source, strength);
            return blurred != null ? blurred : source;
        } catch (Throwable t) {
            LocketPatchesLogger.warn("CleanWidget", "Widget bitmap blur skipped: " + t.getMessage());
            return source;
        }
    }

    /**
     * Hooked right before {@code AppWidgetManager.updateAppWidget(int, RemoteViews)} in Locket's
     * widget render pipeline. Live-hides configured overlay groups on {@code views}, and
     * automatically hides captions + sender avatar while Widget Privacy Blur is ON.
     */
    public static void apply(Context context, RemoteViews views) {
        if (context == null || views == null) {
            return;
        }
        primeContext(context);
        boolean minimalActive = !LocketPatchesSettings.isPaused()
                && LocketPatchesSettings.isApplied(LocketPatchFeature.CLEAN_MINIMAL_WIDGET)
                && LocketPatchesSettings.isActive(LocketPatchFeature.CLEAN_MINIMAL_WIDGET);
        boolean blurActive = isPrivacyBlurActive();
        if (!minimalActive && !blurActive) {
            return;
        }
        try {
            Resources res = context.getResources();
            String pkg = context.getPackageName();
            if (res == null || pkg == null) {
                return;
            }
            ResolvedWidgetIds resolved = ensureResolvedIds(res, pkg);
            int hiddenCount = 0;
            if (blurActive || (minimalActive && LocketPatchesSettings.getOptionBoolean(LocketPatchOption.WIDGET_HIDE_CAPTIONS))) {
                hiddenCount += hideViewIds(views, resolved.captionIds);
            }
            if (blurActive || (minimalActive && LocketPatchesSettings.getOptionBoolean(LocketPatchOption.WIDGET_HIDE_SENDER_AVATAR))) {
                hiddenCount += hideViewIds(views, resolved.senderAvatarIds);
            }
            if (minimalActive && LocketPatchesSettings.getOptionBoolean(LocketPatchOption.WIDGET_HIDE_BADGES)) {
                hiddenCount += hideViewIds(views, resolved.badgeIds);
            }
            if (minimalActive && LocketPatchesSettings.getOptionBoolean(LocketPatchOption.WIDGET_HIDE_FRAME)) {
                hiddenCount += hideViewIds(views, resolved.frameIds);
            }
            LocketPatchesLogger.debug("CleanWidget", "Applied widget mask (hiddenViews=" + hiddenCount
                    + ", privacyBlur=" + blurActive + ")");
        } catch (Throwable ex) {
            LocketPatchesLogger.warn("CleanWidget", "Failed applying widget mask: " + ex.getMessage());
        }
    }

    /** Broadcasts an immediate widget update so live toggle changes appear on the home screen right away. */
    public static void requestWidgetRefresh(Context context) {
        if (context == null || !LocketPatchesSettings.isApplied(LocketPatchFeature.CLEAN_MINIMAL_WIDGET)) {
            return;
        }
        try {
            Context app = context.getApplicationContext();
            Context target = app != null ? app : context;
            AppWidgetManager mgr = AppWidgetManager.getInstance(target);
            if (mgr == null) {
                return;
            }
            String pkg = target.getPackageName();
            int refreshedCount = 0;
            List<AppWidgetProviderInfo> providers = mgr.getInstalledProvidersForPackage(pkg, null);
            if (providers != null && !providers.isEmpty()) {
                for (AppWidgetProviderInfo info : providers) {
                    if (info == null || info.provider == null) {
                        continue;
                    }
                    int[] ids = mgr.getAppWidgetIds(info.provider);
                    if (ids != null && ids.length > 0) {
                        sendUpdateBroadcast(target, info.provider, ids);
                        refreshedCount += ids.length;
                    }
                }
            }
            if (refreshedCount == 0) {
                ComponentName cn = new ComponentName(pkg, "com.locket.Locket.Widget");
                int[] ids = mgr.getAppWidgetIds(cn);
                if (ids != null && ids.length > 0) {
                    sendUpdateBroadcast(target, cn, ids);
                    refreshedCount += ids.length;
                }
            }
            if (refreshedCount > 0) {
                LocketPatchesLogger.info("CleanWidget", "Triggered live refresh for " + refreshedCount + " widget(s)");
            }
        } catch (Throwable ex) {
            LocketPatchesLogger.warn("CleanWidget", "Widget refresh broadcast skipped: " + ex.getMessage());
        }
    }

    /**
     * Pure-Java API 26–35 frosted privacy blur: downscales to a compact working grid, runs 2-pass
     * separable box blur, upscales smoothly under the RemoteViews Binder IPC limit, and adds a
     * subtle dark frosted scrim.
     */
    static Bitmap blurBitmapForWidget(Bitmap source, int strengthPct) {
        int srcW = source.getWidth();
        int srcH = source.getHeight();
        if (srcW < 4 || srcH < 4) {
            return source;
        }
        int clamped = Math.max(20, Math.min(100, strengthPct));
        int workMaxDim = clamped >= 90 ? 72 : (clamped >= 60 ? 96 : 128);
        int radius = clamped >= 90 ? 10 : (clamped >= 60 ? 7 : 4);

        float scale = Math.min(1.0f, (float) workMaxDim / (float) Math.max(srcW, srcH));
        int workW = Math.max(8, Math.round(srcW * scale));
        int workH = Math.max(8, Math.round(srcH * scale));

        Bitmap softwareCopy = null;
        Bitmap scaleInput = source;
        if (Build.VERSION.SDK_INT >= 26 && source.getConfig() == Bitmap.Config.HARDWARE) {
            softwareCopy = source.copy(Bitmap.Config.ARGB_8888, false);
            if (softwareCopy == null) {
                return source;
            }
            scaleInput = softwareCopy;
        }

        Bitmap small = null;
        Bitmap mutable;
        try {
            small = Bitmap.createScaledBitmap(scaleInput, workW, workH, true);
            mutable = small.copy(Bitmap.Config.ARGB_8888, true);
        } finally {
            if (small != null && small != source && small != softwareCopy) {
                small.recycle();
            }
            if (softwareCopy != null && softwareCopy != source) {
                softwareCopy.recycle();
            }
        }
        if (mutable == null) {
            return source;
        }

        Bitmap out = null;
        boolean returnedOut = false;
        try {
            int[] pixels = new int[workW * workH];
            int[] scratch = new int[workW * workH];
            mutable.getPixels(pixels, 0, workW, 0, 0, workW, workH);
            boxBlurPass(pixels, scratch, workW, workH, radius);
            boxBlurPass(pixels, scratch, workW, workH, radius);
            mutable.setPixels(pixels, 0, workW, 0, 0, workW, workH);

            int outMaxDim = Math.min(360, Math.max(srcW, srcH));
            float outScale = Math.min(1.0f, (float) outMaxDim / (float) Math.max(srcW, srcH));
            int outW = Math.max(workW, Math.round(srcW * outScale));
            int outH = Math.max(workH, Math.round(srcH * outScale));
            out = Bitmap.createScaledBitmap(mutable, outW, outH, true);
            if (out != mutable) {
                mutable.recycle();
                mutable = null;
            }
            if (!out.isMutable()) {
                Bitmap copy = out.copy(Bitmap.Config.ARGB_8888, true);
                if (out != source) {
                    out.recycle();
                }
                if (copy == null) {
                    out = null;
                    return source;
                }
                out = copy;
                mutable = null;
            }
            Canvas canvas = new Canvas(out);
            int scrimAlpha = 48 + Math.round((clamped / 100.0f) * 64.0f);
            canvas.drawColor((scrimAlpha << 24) | 0x00101014);
            returnedOut = true;
            return out;
        } finally {
            if (mutable != null && mutable != out && mutable != source && !mutable.isRecycled()) {
                mutable.recycle();
            }
            if (!returnedOut && out != null && out != source && !out.isRecycled()) {
                out.recycle();
            }
        }
    }

    private static void boxBlurPass(int[] src, int[] tmp, int w, int h, int radius) {
        int r = Math.max(1, Math.min(radius, Math.min(w, h) - 1));
        int div = r * 2 + 1;

        // Horizontal pass: src -> tmp
        for (int y = 0; y < h; y++) {
            int row = y * w;
            int rSum = 0;
            int gSum = 0;
            int bSum = 0;
            for (int i = -r; i <= r; i++) {
                int c = src[row + clampIdx(i, w)];
                rSum += (c >> 16) & 0xFF;
                gSum += (c >> 8) & 0xFF;
                bSum += c & 0xFF;
            }
            for (int x = 0; x < w; x++) {
                int alpha = src[row + x] & 0xFF000000;
                tmp[row + x] = alpha | ((rSum / div) << 16) | ((gSum / div) << 8) | (bSum / div);
                int addC = src[row + clampIdx(x + r + 1, w)];
                int subC = src[row + clampIdx(x - r, w)];
                rSum += ((addC >> 16) & 0xFF) - ((subC >> 16) & 0xFF);
                gSum += ((addC >> 8) & 0xFF) - ((subC >> 8) & 0xFF);
                bSum += (addC & 0xFF) - (subC & 0xFF);
            }
        }

        // Vertical pass: tmp -> src
        for (int x = 0; x < w; x++) {
            int rSum = 0;
            int gSum = 0;
            int bSum = 0;
            for (int i = -r; i <= r; i++) {
                int c = tmp[clampIdx(i, h) * w + x];
                rSum += (c >> 16) & 0xFF;
                gSum += (c >> 8) & 0xFF;
                bSum += c & 0xFF;
            }
            for (int y = 0; y < h; y++) {
                int idx = y * w + x;
                int alpha = tmp[idx] & 0xFF000000;
                src[idx] = alpha | ((rSum / div) << 16) | ((gSum / div) << 8) | (bSum / div);
                int addC = tmp[clampIdx(y + r + 1, h) * w + x];
                int subC = tmp[clampIdx(y - r, h) * w + x];
                rSum += ((addC >> 16) & 0xFF) - ((subC >> 16) & 0xFF);
                gSum += ((addC >> 8) & 0xFF) - ((subC >> 8) & 0xFF);
                bSum += (addC & 0xFF) - (subC & 0xFF);
            }
        }
    }

    private static int clampIdx(int idx, int size) {
        if (idx < 0) {
            return 0;
        }
        return idx >= size ? size - 1 : idx;
    }

    private static void sendUpdateBroadcast(Context target, ComponentName component, int[] ids) {
        Intent intent = new Intent(AppWidgetManager.ACTION_APPWIDGET_UPDATE);
        intent.setComponent(component);
        intent.setPackage(target.getPackageName());
        intent.putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids);
        target.sendBroadcast(intent);
    }

    private static ResolvedWidgetIds ensureResolvedIds(Resources res, String pkg) {
        ResolvedWidgetIds current = cachedIds;
        if (current != null && pkg.equals(current.packageName)) {
            return current;
        }
        synchronized (ID_CACHE_LOCK) {
            current = cachedIds;
            if (current != null && pkg.equals(current.packageName)) {
                return current;
            }
            int photoId = res.getIdentifier(PHOTO_IMAGE_VIEW_NAME, "id", pkg);
            ResolvedWidgetIds next = new ResolvedWidgetIds(
                    pkg,
                    photoId,
                    resolveIds(res, pkg, CAPTION_VIEW_NAMES),
                    resolveIds(res, pkg, SENDER_AVATAR_VIEW_NAMES),
                    resolveIds(res, pkg, BADGE_VIEW_NAMES),
                    resolveIds(res, pkg, FRAME_VIEW_NAMES)
            );
            cachedIds = next;
            return next;
        }
    }

    private static int[] resolveIds(Resources res, String pkg, String[] names) {
        int[] raw = new int[names.length];
        int count = 0;
        for (String name : names) {
            int id = res.getIdentifier(name, "id", pkg);
            if (id != 0) {
                raw[count++] = id;
            }
        }
        int[] out = new int[count];
        System.arraycopy(raw, 0, out, 0, count);
        return out;
    }

    private static int hideViewIds(RemoteViews views, int[] ids) {
        if (ids == null) {
            return 0;
        }
        int count = 0;
        for (int id : ids) {
            if (id != 0) {
                views.setViewVisibility(id, View.GONE);
                count++;
            }
        }
        return count;
    }
}
