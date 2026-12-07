// extensions/extension/src/main/java/io/github/ryuuseiakira/locket/extension/LocketCleanWidget.java
// Java / Android API 26+ / Minimalist Home-Screen Widget overlay customizer (captions, sender badge, counters, frame)

package io.github.ryuuseiakira.locket.extension;

import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProviderInfo;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.res.Resources;
import android.view.View;
import android.widget.RemoteViews;

import java.util.List;

/**
 * Customizes Locket's home-screen {@link RemoteViews} immediately before
 * {@code AppWidgetManager.updateAppWidget(int, RemoteViews)} so users can selectively hide
 * captions, sender avatar pills, unread/streak badges, or decorative frames for a minimalist
 * photo-first widget.
 *
 * <p>Resolves every widget view ID dynamically via {@link Resources#getIdentifier} once per process
 * (zero hardcoded R-id integers) so the hook survives resource renumbering across Locket builds.
 *
 * <p>Adapted from {@code k4z3x0r/kazexor-patches} (GPL-3.0).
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

    private static final class ResolvedWidgetIds {
        final String packageName;
        final int[] captionIds;
        final int[] senderAvatarIds;
        final int[] badgeIds;
        final int[] frameIds;

        ResolvedWidgetIds(
                String packageName,
                int[] captionIds,
                int[] senderAvatarIds,
                int[] badgeIds,
                int[] frameIds
        ) {
            this.packageName = packageName;
            this.captionIds = captionIds;
            this.senderAvatarIds = senderAvatarIds;
            this.badgeIds = badgeIds;
            this.frameIds = frameIds;
        }
    }

    private static final Object ID_CACHE_LOCK = new Object();
    private static volatile ResolvedWidgetIds cachedIds;

    private LocketCleanWidget() {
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
        if (!LocketPatchesSettings.isApplied(LocketPatchFeature.CLEAN_MINIMAL_WIDGET)
                || !LocketPatchesSettings.isActive(LocketPatchFeature.CLEAN_MINIMAL_WIDGET)) {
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
            if (LocketPatchesSettings.getOptionBoolean(LocketPatchOption.WIDGET_HIDE_CAPTIONS)) {
                hiddenCount += hideViewIds(views, resolved.captionIds);
            }
            if (LocketPatchesSettings.getOptionBoolean(LocketPatchOption.WIDGET_HIDE_SENDER_AVATAR)) {
                hiddenCount += hideViewIds(views, resolved.senderAvatarIds);
            }
            if (LocketPatchesSettings.getOptionBoolean(LocketPatchOption.WIDGET_HIDE_BADGES)) {
                hiddenCount += hideViewIds(views, resolved.badgeIds);
            }
            if (LocketPatchesSettings.getOptionBoolean(LocketPatchOption.WIDGET_HIDE_FRAME)) {
                hiddenCount += hideViewIds(views, resolved.frameIds);
            }
            LocketPatchesLogger.debug("CleanWidget", "Applied minimalist widget mask (hiddenViews=" + hiddenCount + ")");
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
            ResolvedWidgetIds next = new ResolvedWidgetIds(
                    pkg,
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
