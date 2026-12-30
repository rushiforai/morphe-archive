package app.morphe.extension.newx.timeline;

import android.content.Intent;
import android.net.Uri;

import app.morphe.extension.crimera.settings.SettingsRegistry;
import app.morphe.extension.newx.settings.NewXLogger;

import java.util.List;
import java.util.Locale;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;

public final class TimelineRefreshGate {
    private static final long PENDING_REFRESH_TIMEOUT_NANOS = TimeUnit.SECONDS.toNanos(15L);
    private static final String DISABLE_REFRESH_SETTING = "newx.timeline.disable_refresh";

    /** Return codes for {@link #timelineSuppressionMode(Enum)}. */
    public static final int SUPPRESSION_NONE = 0;
    public static final int SUPPRESSION_ALWAYS = 1;
    public static final int SUPPRESSION_FOR_YOU = 2;
    public static final int SUPPRESSION_DEVICE_FOLLOW = -1;

    private static final AtomicLong pendingPostDeepLinkDeadline = new AtomicLong();
    private static final AtomicLong pendingForYouFilterRefreshDeadline = new AtomicLong();

    private TimelineRefreshGate() {
    }

    public static void markPostDeepLink(Intent intent) {
        if (!isPostDeepLink(intent)) return;

        setDeadline(pendingPostDeepLinkDeadline);
    }

    public static boolean isPostDeepLinkPending() {
        return isPending(pendingPostDeepLinkDeadline);
    }

    public static boolean isPostDeepLinkPending(Enum<?> timeline) {
        return isPostDetailTimeline(timeline) && isPending(pendingPostDeepLinkDeadline);
    }

    public static boolean consumePostDeepLink() {
        return consume(pendingPostDeepLinkDeadline);
    }

    public static boolean consumePostDeepLink(Enum<?> timeline) {
        return isPostDetailTimeline(timeline) && consume(pendingPostDeepLinkDeadline);
    }

    public static void markForYouFilterRefresh() {
        setDeadline(pendingForYouFilterRefreshDeadline);
    }

    public static boolean isForYouFilterRefreshPending() {
        return isPending(pendingForYouFilterRefreshDeadline);
    }

    public static boolean isForYouFilterRefreshPending(Enum<?> timeline) {
        return isForYouTimeline(timeline) && isPending(pendingForYouFilterRefreshDeadline);
    }

    public static boolean consumeForYouFilterRefresh() {
        return consume(pendingForYouFilterRefreshDeadline);
    }

    public static boolean consumeForYouFilterRefresh(Enum<?> timeline) {
        return isForYouTimeline(timeline) && consume(pendingForYouFilterRefreshDeadline);
    }

    /**
     * Classifies whether automatic refresh suppression applies to the given URT timeline enum.
     * Matches the allowlist enforced by {@code DisableTimelineRefreshPatch}: home timelines,
     * pinnable per-id timelines, and (conditionally on identity) {@code DEVICE_FOLLOW}.
     * Notifications, profiles, search, bookmarks, explore, and post detail return
     * {@link #SUPPRESSION_NONE}.
     */
    public static int timelineSuppressionMode(Enum<?> timeline) {
        if (timeline == null) return SUPPRESSION_NONE;
        return timelineSuppressionModeByName(timeline.name());
    }

    static int timelineSuppressionModeByName(String timelineName) {
        if (timelineName == null) return SUPPRESSION_NONE;
        return switch (timelineName) {
            case "FOR_YOU" -> SUPPRESSION_FOR_YOU;
            case "FOLLOWING", "RANKED_FOLLOWING", "LIST_POSTS", "TOPIC", "COMMUNITY_DETAIL_POSTS" ->
                    SUPPRESSION_ALWAYS;
            case "DEVICE_FOLLOW" -> SUPPRESSION_DEVICE_FOLLOW;
            default -> SUPPRESSION_NONE;
        };
    }

    public static boolean isBellNotificationsIdentity(String identity) {
        return identity != null && identity.startsWith("DEVICE_FOLLOW") && identity.endsWith("_All");
    }

    /** Viewport-aware refreshes keep the cached timeline; their ClearCache would drop the rows around the restored position. */
    public static boolean shouldIgnoreClearCache(Enum<?> requestType) {
        if (requestType == null || !"VIEWPORT_AWARE_AUTO_REFRESH".equals(requestType.name())) return false;
        if (!SettingsRegistry.getBooleanOrDefault(DISABLE_REFRESH_SETTING, true)) return false;

        if (NewXLogger.isLoggingEnabled()) {
            NewXLogger.logger("NewX refresh ignore-clear-cache requestType=" + requestType.name());
        }
        return true;
    }

    public static boolean isTimelineDataEmpty(List<?> pages) {
        if (pages == null || pages.isEmpty()) return true;

        // URT exposes timeline data as pages; an empty page is still an empty initial load.
        for (Object page : pages) {
            if (page == null) continue;
            if (!(page instanceof List<?>)) return false;
            if (!((List<?>) page).isEmpty()) return false;
        }
        return true;
    }

    private static boolean isForYouTimeline(Enum<?> timeline) {
        return timeline != null && "FOR_YOU".equals(timeline.name());
    }

    private static boolean isPostDetailTimeline(Enum<?> timeline) {
        if (timeline == null) return false;
        String name = timeline.name().toUpperCase(Locale.ROOT);
        return name.contains("CONVERSATION") || name.contains("STATUS") || name.contains("POST_DETAIL");
    }

    private static boolean isPostDeepLink(Intent intent) {
        if (intent == null) return false;

        Uri data = intent.getData();
        if (data == null) return false;
        return isPostDeepLinkUriParts(data.getScheme(), data.getHost(), data.getPath());
    }

    static boolean isPostDeepLinkUriParts(String scheme, String host, String path) {
        if (path != null) {
            String lowerPath = path.toLowerCase(Locale.ROOT);
            if (lowerPath.contains("/status/") || lowerPath.contains("/statuses/")) {
                return true;
            }
        }
        if (scheme != null && host != null) {
            String lowerScheme = scheme.toLowerCase(Locale.ROOT);
            String lowerHost = host.toLowerCase(Locale.ROOT);
            if (("twitter".equals(lowerScheme) || "x".equals(lowerScheme))
                    && ("status".equals(lowerHost) || "statuses".equals(lowerHost))) {
                return true;
            }
        }
        return false;
    }

    private static void setDeadline(AtomicLong deadlineHolder) {
        long deadline = System.nanoTime() + PENDING_REFRESH_TIMEOUT_NANOS;
        deadlineHolder.set(deadline == 0L ? 1L : deadline);
    }

    private static boolean isPending(AtomicLong deadlineHolder) {
        long deadline = deadlineHolder.get();
        if (deadline == 0L) return false;
        if (deadline - System.nanoTime() > 0L) return true;

        deadlineHolder.compareAndSet(deadline, 0L);
        return false;
    }

    private static boolean consume(AtomicLong deadlineHolder) {
        while (true) {
            long deadline = deadlineHolder.get();
            if (deadline == 0L) return false;

            if (deadline - System.nanoTime() <= 0L) {
                if (deadlineHolder.compareAndSet(deadline, 0L)) {
                    return false;
                }
                continue;
            }

            if (deadlineHolder.compareAndSet(deadline, 0L)) {
                return true;
            }
        }
    }
}
