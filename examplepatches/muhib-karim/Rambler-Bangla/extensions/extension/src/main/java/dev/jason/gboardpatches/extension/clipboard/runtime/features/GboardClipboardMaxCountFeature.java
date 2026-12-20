package dev.jason.gboardpatches.extension.clipboard;

import java.util.*;

final class GboardClipboardMaxCountFeature {
    private final GboardClipboardRuntimeSupport support;
    GboardClipboardMaxCountFeature(GboardClipboardRuntimeSupport support) { this.support = support; }

    int computePinnedVisibleLimit(int pinnedCount, boolean hasRecent, int visibleMaxCount) {
        return support.runSafely("compute clipboard pinned visible limit", () -> visibleMaxCount < 0 ? pinnedCount
                : (pinnedCount >= visibleMaxCount ? Math.max(0, visibleMaxCount - (hasRecent ? 1 : 0)) : pinnedCount), Math.max(0, pinnedCount));
    }

    int computeVisibleRecentLimit(int recentCount, int pinnedVisibleLimit, int visibleMaxCount) {
        return support.runSafely("compute clipboard recent visible limit", () -> visibleMaxCount < 0 ? recentCount
                : Math.min(recentCount, Math.max(0, visibleMaxCount - pinnedVisibleLimit)), Math.max(0, recentCount));
    }

    int computeRetainedUnpinnedCount(int configuredMaxCount, int pinnedCount, int unpinnedCount) {
        return support.runSafely("compute retained clipboard unpinned count", () -> configuredMaxCount < 0 ? unpinnedCount
                : (pinnedCount >= configuredMaxCount ? (unpinnedCount > 0 ? 1 : 0) : Math.max(0, configuredMaxCount - pinnedCount)), Math.max(0, unpinnedCount));
    }

    int computeAdapterRecentLimit(GboardClipboardRuntimeSupport.ReflectionHandles handles, List<Object> items,
            int recentCount, int maxRecentCount, int maxGroupCount) {
        return support.runSafely("compute clipboard adapter recent limit", () ->
                computeAdapterRecentLimitUnsafe(handles, items, recentCount, maxRecentCount, maxGroupCount), Math.max(0, recentCount));
    }

    private int computeAdapterRecentLimitUnsafe(GboardClipboardRuntimeSupport.ReflectionHandles handles, List<Object> items,
            int recentCount, int maxRecentCount, int maxGroupCount) throws Throwable {
        if (maxRecentCount < 0) {
            if (maxGroupCount == Integer.MAX_VALUE) return recentCount;
            maxRecentCount = recentCount;
        }
        Set<Long> groups = new HashSet<>();
        if (recentCount <= maxRecentCount) {
            for (int i = 1; i <= recentCount && i < items.size(); i++) {
                groups.add(support.clipTimestamp(handles, items.get(i)));
                if (groups.size() > maxGroupCount) return i - 1;
            }
            return recentCount;
        }
        int allowedCount = maxRecentCount;
        for (int i = 1; i < items.size() && i <= recentCount && allowedCount > 0; i++) {
            groups.add(support.clipTimestamp(handles, items.get(i)));
            if (groups.size() > maxGroupCount) return i - 1;
            allowedCount = i;
        }
        return Math.min(maxRecentCount, allowedCount);
    }
}
