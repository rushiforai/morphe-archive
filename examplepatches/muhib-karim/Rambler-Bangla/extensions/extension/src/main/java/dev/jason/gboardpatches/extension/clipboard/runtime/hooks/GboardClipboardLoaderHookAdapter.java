package dev.jason.gboardpatches.extension.clipboard;

import android.content.Context;
import android.util.Log;
import java.util.*;

final class GboardClipboardLoaderHookAdapter {
    private final GboardClipboardRuntimeSupport support;
    private final GboardClipboardRetentionFeature retentionFeature;
    private final GboardClipboardMaxCountFeature maxCountFeature;

    GboardClipboardLoaderHookAdapter(GboardClipboardRuntimeSupport support, GboardClipboardRetentionFeature retentionFeature, GboardClipboardMaxCountFeature maxCountFeature) {
        this.support = support; this.retentionFeature = retentionFeature; this.maxCountFeature = maxCountFeature;
    }

    Object maybeBuildLoaderResult(Object receiver) {
        return support.runSafely("build custom clipboard loader result", () -> {
            if (receiver == null) return null;
            support.registerContextFromReceiver(receiver);
            return support.isClipboardEnabled() ? buildCustomLoaderResult(receiver) : null;
        }, null);
    }

    GboardClipboardRuntimeSupport.LoaderAssembly buildAssemblyForContext(GboardClipboardRuntimeSupport.ReflectionHandles h, Context ctx) throws Throwable {
        return (h == null || ctx == null) ? null : buildAssembly(h, ctx, System.currentTimeMillis(), support.runtimeSettings(), support.readLastVisibleTimestamp(h, ctx));
    }

    private GboardClipboardRuntimeSupport.LoaderAssembly buildAssembly(GboardClipboardRuntimeSupport.ReflectionHandles h, Context ctx, long now,
            GboardClipboardRuntimeSupport.RuntimeSettings s, long lastVisibleTs) throws Throwable {
        return assembleVisibleSections(h, ctx, splitClipSections(h, queryClips(h, ctx, retentionFeature.effectiveVisibleCutoff(now, s.clipboardTtlMs, lastVisibleTs))), s);
    }

    private ArrayList<Object> buildCustomLoaderResult(Object receiver) throws Throwable {
        GboardClipboardRuntimeSupport.ReflectionHandles h = support.reflectionHandles(receiver.getClass().getClassLoader());
        Context ctx = support.loaderContext(h, receiver);
        if (ctx == null) return null;
        long now = System.currentTimeMillis(), lastVisibleTs = support.readLastVisibleTimestamp(h, ctx);
        GboardClipboardRuntimeSupport.RuntimeSettings s = support.runtimeSettings();
        GboardClipboardRuntimeSupport.LoaderAssembly assembly = buildAssembly(h, ctx, now, s, lastVisibleTs);
        int invocation = support.loaderInvocationCount.incrementAndGet();
        if (Log.isLoggable(GboardClipboardRuntimeSupport.TAG, Log.DEBUG)) {
            long stockCutoff = Math.max(now - GboardClipboardRuntimeSupport.STOCK_CLIPBOARD_TTL_MS, lastVisibleTs);
            List<Object> stockQueryResult = queryClips(h, ctx, stockCutoff);
            GboardClipboardRuntimeSupport.ClipSections st = splitClipSections(h, stockQueryResult);
            int stockPinned = maxCountFeature.computePinnedVisibleLimit(st.pinned.size(), !st.recent.isEmpty(), GboardClipboardRuntimeSupport.STOCK_CLIPBOARD_MAX_COUNT);
            int stockRecent = maxCountFeature.computeVisibleRecentLimit(st.recent.size(), stockPinned, GboardClipboardRuntimeSupport.STOCK_CLIPBOARD_MAX_COUNT);
            support.logInfo(GboardClipboardRuntimeSupport.LOG_PREFIX + " loader#" + invocation
                    + " stockTtlMs=" + GboardClipboardRuntimeSupport.STOCK_CLIPBOARD_TTL_MS + ", stockCutoff=" + stockCutoff
                    + ", stockLastVisibleTimestamp=" + lastVisibleTs + ", stockQueryResultCount=" + stockQueryResult.size()
                    + ", stockRecentCount=" + st.recent.size() + ", stockPinnedCount=" + st.pinned.size() + ", stockSpecialCount=" + st.special.size()
                    + ", stockVisibleMax=" + GboardClipboardRuntimeSupport.STOCK_CLIPBOARD_MAX_COUNT + ", stockRecentGroupLimit=" + GboardClipboardRuntimeSupport.STOCK_CLIPBOARD_GROUP_LIMIT
                    + ", stockVisibleRecentLimit=" + stockRecent + ", stockVisiblePinnedLimit=" + stockPinned + ", stockDistinctRecentGroups=" + distinctTimestampCount(h, st.recent)
                    + ", overrideTtlMs=" + s.clipboardTtlMs + ", overrideCutoff=" + retentionFeature.effectiveVisibleCutoff(now, s.clipboardTtlMs, lastVisibleTs)
                    + ", overrideVisibleMax=" + s.clipboardMaxCount + ", overrideGroupLimit=" + s.clipboardGroupLimit
                    + ", overrideRecentCount=" + assembly.visibleRecentCount + ", overridePinnedCount=" + assembly.visiblePinnedCount
                    + ", overrideSpecialCount=" + assembly.visibleSpecialCount + ", primaryInserted=" + assembly.primaryInserted);
            support.logInfo(GboardClipboardRuntimeSupport.LOG_PREFIX + " loader#" + invocation
                    + " stockRecentSample=" + support.describeClips(h, st.recent, 0, st.recent.size(), 3)
                    + ", stockPinnedSample=" + support.describeClips(h, st.pinned, 0, st.pinned.size(), 3)
                    + ", overrideRecentSample=" + support.describeClips(h, assembly.visibleRecent, 0, assembly.visibleRecent.size(), 3));
        }
        return new ArrayList<>(assembly.result);
    }

    private GboardClipboardRuntimeSupport.LoaderAssembly assembleVisibleSections(GboardClipboardRuntimeSupport.ReflectionHandles h, Context ctx,
            GboardClipboardRuntimeSupport.ClipSections sec, GboardClipboardRuntimeSupport.RuntimeSettings s) throws Throwable {
        int pinnedLimit = maxCountFeature.computePinnedVisibleLimit(sec.pinned.size(), !sec.recent.isEmpty(), s.clipboardMaxCount);
        int recentLimit = maxCountFeature.computeVisibleRecentLimit(sec.recent.size(), pinnedLimit, s.clipboardMaxCount);
        List<Object> visibleRecent = new ArrayList<>(Math.min(sec.recent.size(), recentLimit + 1));
        for (int i = 0; i < sec.recent.size() && visibleRecent.size() < recentLimit; i++) visibleRecent.add(sec.recent.get(i));
        if (!visibleRecent.isEmpty()) support.writeLastVisibleTimestamp(h, ctx, support.clipTimestamp(h, visibleRecent.get(visibleRecent.size() - 1)));
        boolean primaryInserted = false;
        long primaryTs = support.readPrimaryTimestamp(h, ctx);
        if (primaryTs > 0L && !containsTimestamp(h, visibleRecent, primaryTs)) {
            List<Object> matches = queryBySelection(h, ctx, GboardClipboardRuntimeSupport.SELECTION_TIMESTAMP_EQUALS, Long.toString(primaryTs), null);
            if (!matches.isEmpty()) { visibleRecent.add(matches.get(0)); primaryInserted = true; }
        }
        ArrayList<Object> result = new ArrayList<>(3 + visibleRecent.size() + pinnedLimit + sec.special.size());
        result.add(h.recentHeader); result.addAll(visibleRecent);
        result.add(h.pinnedHeader); for (int i = 0; i < sec.pinned.size() && i < pinnedLimit; i++) result.add(sec.pinned.get(i));
        result.add(h.specialHeader); result.addAll(sec.special);
        return new GboardClipboardRuntimeSupport.LoaderAssembly(result, visibleRecent, Math.min(sec.pinned.size(), pinnedLimit), sec.special.size(), primaryInserted);
    }

    private List<Object> queryClips(GboardClipboardRuntimeSupport.ReflectionHandles h, Context ctx, long cutoff) throws Throwable {
        return queryBySelection(h, ctx, GboardClipboardRuntimeSupport.STOCK_SELECTION_RECENT_PINNED_SPECIAL, Long.toString(cutoff), GboardClipboardRuntimeSupport.SORT_TIMESTAMP_DESC);
    }

    @SuppressWarnings("unchecked")
    private List<Object> queryBySelection(GboardClipboardRuntimeSupport.ReflectionHandles h, Context ctx, String sel, String arg, String sortOrder) throws Throwable {
        List<Object> result = (List<Object>) h.queryClipsMethod.invoke(null, ctx, sel, new String[] { arg }, sortOrder);
        return result == null ? new ArrayList<>() : new ArrayList<>(result);
    }

    private GboardClipboardRuntimeSupport.ClipSections splitClipSections(GboardClipboardRuntimeSupport.ReflectionHandles h, List<Object> clips) throws Throwable {
        List<Object> recent = new ArrayList<>(), pinned = new ArrayList<>(), special = new ArrayList<>();
        for (Object clip : clips) {
            if (GboardClipboardRuntimeSupport.isHeaderOrNull(h, clip)) continue;
            if (support.isPinned(h, clip)) pinned.add(clip); else if (support.isSpecial(h, clip)) special.add(clip); else recent.add(clip);
        }
        return new GboardClipboardRuntimeSupport.ClipSections(recent, pinned, special);
    }

    private int distinctTimestampCount(GboardClipboardRuntimeSupport.ReflectionHandles h, List<Object> clips) throws Throwable {
        Set<Long> values = new HashSet<>(); for (Object clip : clips) values.add(support.clipTimestamp(h, clip)); return values.size();
    }

    private boolean containsTimestamp(GboardClipboardRuntimeSupport.ReflectionHandles h, List<Object> clips, long ts) throws Throwable {
        for (Object clip : clips) if (support.clipTimestamp(h, clip) == ts) return true; return false;
    }
}
