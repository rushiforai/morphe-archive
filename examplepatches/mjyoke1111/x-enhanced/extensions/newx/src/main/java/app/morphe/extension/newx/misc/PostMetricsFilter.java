package app.morphe.extension.newx.misc;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.Collections;
import java.util.Set;

import app.morphe.extension.crimera.settings.SettingsRegistry;

/**
 * Hides engagement counts for user-selected post metrics (replies, reposts, likes, bookmarks, and
 * views) across timeline inline action bars and post detail headers while leaving all action
 * buttons interactive.
 */
@SuppressWarnings("unused")
public final class PostMetricsFilter {
    private PostMetricsFilter() {}

    /**
     * Maps toggled/variant {@code PostActionType} enum names onto their canonical setting keys.
     */
    @Nullable
    public static String canonicalMetricKey(@Nullable String actionName) {
        if (actionName == null) {
            return null;
        }
        switch (actionName) {
            case "Unfavorite":
                return "Favorite";
            case "UndoRetweet":
                return "Retweet";
            case "AddToBookmarks":
            case "RemoveFromBookmarks":
                return "AddRemoveBookmarks";
            case "UndoDislike":
                return "Dislike";
            default:
                return actionName;
        }
    }

    public static boolean shouldHideMetric(
            @Nullable String actionName,
            @Nullable Set<String> hiddenMetrics
    ) {
        if (hiddenMetrics == null || hiddenMetrics.isEmpty()) {
            return false;
        }
        String canonical = canonicalMetricKey(actionName);
        return canonical != null && hiddenMetrics.contains(canonical);
    }

    @Nullable
    public static Long filterCount(
            @Nullable String actionName,
            @Nullable Long count,
            @Nullable Set<String> hiddenMetrics
    ) {
        if (count == null) {
            return null;
        }
        return shouldHideMetric(actionName, hiddenMetrics) ? null : count;
    }

    @Nullable
    public static String filterFormattedCount(
            @Nullable String actionName,
            @Nullable String formattedCount,
            @Nullable Set<String> hiddenMetrics
    ) {
        if (formattedCount == null) {
            return null;
        }
        return shouldHideMetric(actionName, hiddenMetrics) ? null : formattedCount;
    }

    public static boolean shouldHideActionTypes(
            @Nullable Object[] actionTypes,
            @Nullable Set<String> hiddenMetrics
    ) {
        if (actionTypes == null || hiddenMetrics == null || hiddenMetrics.isEmpty()) {
            return false;
        }
        for (Object actionType : actionTypes) {
            if (shouldHideMetric(enumNameOrNull(actionType), hiddenMetrics)) {
                return true;
            }
        }
        return false;
    }

    @Nullable
    public static Long filterInlineActionCount(@Nullable Object actionType, @Nullable Long count) {
        if (count == null) {
            return null;
        }
        return filterCount(enumNameOrNull(actionType), count, readHiddenMetrics());
    }

    @Nullable
    public static String filterInlineActionLabel(
            @Nullable Object actionType,
            @Nullable String formattedCount
    ) {
        if (formattedCount == null) {
            return null;
        }
        return filterFormattedCount(enumNameOrNull(actionType), formattedCount, readHiddenMetrics());
    }

    @Nullable
    public static Long filterInlineActionEntryCount(@Nullable Object inlineActionEntry) {
        if (inlineActionEntry == null) {
            return null;
        }
        Long count = entryCountOf(inlineActionEntry);
        if (count == null) {
            return null;
        }
        String actionName = actionTypeNameOf(inlineActionEntry);
        return filterCount(actionName, count, readHiddenMetrics());
    }

    public static boolean shouldHidePostDetailStat(@Nullable Object[] actionTypes) {
        return shouldHideActionTypes(actionTypes, readHiddenMetrics());
    }

    @Nullable
    public static Long filterViewCount(@Nullable Long viewCount) {
        if (viewCount == null) {
            return null;
        }
        return filterCount("ViewCount", viewCount, readHiddenMetrics());
    }

    /** Patched at build time to read {@code InlineActionEntry.actionType.name()}. */
    @Nullable
    public static String actionTypeNameOf(@Nullable Object inlineActionEntry) {
        return null;
    }

    /** Patched at build time to read {@code InlineActionEntry.count}. */
    @Nullable
    public static Long entryCountOf(@Nullable Object inlineActionEntry) {
        return null;
    }

    @NonNull
    private static Set<String> readHiddenMetrics() {
        Set<String> configured =
                SettingsRegistry.getStringSetOrDefault(
                        "newx.post_actions_media.hidden_post_metrics",
                        Collections.<String>emptySet()
                );
        return configured != null ? configured : Collections.<String>emptySet();
    }

    @Nullable
    private static String enumNameOrNull(@Nullable Object maybeEnum) {
        return maybeEnum instanceof Enum<?> ? ((Enum<?>) maybeEnum).name() : null;
    }
}
