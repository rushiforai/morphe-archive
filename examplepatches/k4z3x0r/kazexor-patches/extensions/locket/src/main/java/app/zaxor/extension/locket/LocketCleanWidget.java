/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketCleanWidget.java
// Java / Android API 26+ / Minimalist Home-Screen Widget overlay customizer (captions, sender badge, counters, frame)

package app.zaxor.extension.locket;

import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.res.Resources;
import android.view.View;
import android.widget.RemoteViews;

/**
 * Customizes Locket's home-screen {@link RemoteViews} immediately before
 * {@code AppWidgetManager.updateAppWidget(int, RemoteViews)} so users can selectively hide
 * captions, sender avatar pills, unread/streak badges, or decorative frames for a minimalist
 * photo-first widget.
 *
 * <p>Resolves every widget view ID dynamically via {@link Resources#getIdentifier} once per process
 * (zero hardcoded R-id integers) so the hook survives resource renumbering across Locket builds.
 */
@SuppressWarnings("unused")
public final class LocketCleanWidget {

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

    private static final Object ID_CACHE_LOCK = new Object();
    private static String cachedPackageName;
    private static int[] cachedCaptionIds;
    private static int[] cachedSenderAvatarIds;
    private static int[] cachedBadgeIds;
    private static int[] cachedFrameIds;

    private LocketCleanWidget() {
    }

    /**
     * Hooked right before leaf {@code RemoteViews} returns in Native 2.2.3+'s widget renderer
     * (prior to API 31+ wrapping leaves in {@code new RemoteViews(Map<SizeF, RemoteViews>)}),
     * avoiding {@link UnsupportedOperationException} on Android 12–17 sized RemoteViews.
     */
    public static void applyLeafRemoteViews(RemoteViews views) {
        if (views == null) {
            return;
        }
        Context ctx = LocketPatchesSettings.getAppContext();
        if (ctx != null) {
            apply(ctx, views);
        }
    }

    /**
     * Fallback static bridge invoked in place of {@code AppWidgetManager.updateAppWidget(int, RemoteViews)}
     * when the leaf renderer fingerprint is absent.
     */
    public static void updateAppWidget(AppWidgetManager manager, int appWidgetId, RemoteViews views) {
        applyLeafRemoteViews(views);
        if (manager != null) {
            manager.updateAppWidget(appWidgetId, views);
        }
    }

    /**
     * Hooked right before {@code AppWidgetManager.updateAppWidget(int, RemoteViews)} in Locket's
     * widget render pipeline. Live-hides configured overlay groups on {@code views}.
     */
    public static void apply(Context context, RemoteViews views) {
        if (context == null || views == null) {
            return;
        }
        LocketPatchesSettings.init(context);
        boolean cleanActive = LocketPatchesSettings.isApplied(LocketPatchFeature.CLEAN_MINIMAL_WIDGET)
                && LocketPatchesSettings.isActive(LocketPatchFeature.CLEAN_MINIMAL_WIDGET);
        if (cleanActive) {
            try {
                Resources res = context.getResources();
                String pkg = context.getPackageName();
                if (res != null && pkg != null) {
                    ensureResolvedIds(res, pkg);
                    int hiddenCount = 0;
                    if (LocketPatchesSettings.getOptionBoolean(LocketPatchOption.WIDGET_HIDE_CAPTIONS)) {
                        hiddenCount += hideViewIds(views, cachedCaptionIds);
                    }
                    if (LocketPatchesSettings.getOptionBoolean(LocketPatchOption.WIDGET_HIDE_SENDER_AVATAR)) {
                        hiddenCount += hideViewIds(views, cachedSenderAvatarIds);
                    }
                    if (LocketPatchesSettings.getOptionBoolean(LocketPatchOption.WIDGET_HIDE_BADGES)) {
                        hiddenCount += hideViewIds(views, cachedBadgeIds);
                    }
                    if (LocketPatchesSettings.getOptionBoolean(LocketPatchOption.WIDGET_HIDE_FRAME)) {
                        hiddenCount += hideViewIds(views, cachedFrameIds);
                    }
                    LocketPatchesLogger.debug("CleanWidget", "Applied minimalist widget mask (hiddenViews=" + hiddenCount + ")");
                }
            } catch (Throwable ex) {
                LocketPatchesLogger.warn("CleanWidget", "Failed applying widget mask: " + ex.getMessage());
            }
        }
        LocketVipWidgetEngine.applyToWidget(context, views);
    }

    /** Broadcasts an immediate widget update so live toggle changes appear on the home screen right away. */
    public static void requestWidgetRefresh(Context context) {
        if (context == null || (!LocketPatchesSettings.isApplied(LocketPatchFeature.CLEAN_MINIMAL_WIDGET)
                && !LocketPatchesSettings.isApplied(LocketPatchFeature.VIP_WIDGET_STUDIO)
                && !LocketPatchesSettings.isApplied(LocketPatchFeature.WIDGET_PRO_ENCRYPTED_BACKUP)
                && !LocketWave14ApexEngine.hasAnyWave14WidgetStyling())) {
            return;
        }
        try {
            Context app = context.getApplicationContext();
            Context target = app != null ? app : context;
            AppWidgetManager mgr = AppWidgetManager.getInstance(target);
            if (mgr == null) {
                return;
            }
            ComponentName cn = new ComponentName(target.getPackageName(), "com.locket.Locket.Widget");
            int[] ids = mgr.getAppWidgetIds(cn);
            if (ids == null || ids.length == 0) {
                return;
            }
            Intent intent = new Intent(AppWidgetManager.ACTION_APPWIDGET_UPDATE);
            intent.setComponent(cn);
            intent.putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids);
            target.sendBroadcast(intent);
            LocketPatchesLogger.info("CleanWidget", "Triggered live refresh for " + ids.length + " widget(s)");
        } catch (Throwable ex) {
            LocketPatchesLogger.warn("CleanWidget", "Widget refresh broadcast skipped: " + ex.getMessage());
        }
    }

    private static void ensureResolvedIds(Resources res, String pkg) {
        synchronized (ID_CACHE_LOCK) {
            if (pkg.equals(cachedPackageName) && cachedCaptionIds != null) {
                return;
            }
            cachedCaptionIds = resolveIds(res, pkg, CAPTION_VIEW_NAMES);
            cachedSenderAvatarIds = resolveIds(res, pkg, SENDER_AVATAR_VIEW_NAMES);
            cachedBadgeIds = resolveIds(res, pkg, BADGE_VIEW_NAMES);
            cachedFrameIds = resolveIds(res, pkg, FRAME_VIEW_NAMES);
            cachedPackageName = pkg;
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
