/*
 * Copyright 2026 HushPine contributors
 * https://github.com/SysAdminDoc/HushPine
 *
 * Built on icysymmetra/tiktok-patches-for-morphe (GPL-3.0).
 */
package app.morphe.extension.pinedrama.feedfilter;

import app.morphe.extension.pinedrama.settings.Settings;
import app.morphe.extension.shared.Logger;
import com.ss.android.ugc.aweme.feed.model.Aweme;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Short-TTL processed-list deduplication cache and verbose feed-filter probe summaries used by
 * {@link FeedItemsFilter} to skip redundant scans of unchanged feed lists and log bounded timing
 * diagnostics.
 */
final class FeedListProbeCache {
    private static final int FILTER_CALL_PROBE_AID_SAMPLE_SIZE = 5;
    private static final int FILTER_CALL_PROBE_MAX_SEEN_LISTS = 256;
    private static final int FILTER_CALL_PROBE_SLOW_MS = 8;
    private static final long FILTER_CALL_PROBE_SUMMARY_WINDOW_MS = 5000;
    private static final long PROCESSED_LIST_CACHE_TTL_MS = 250;
    private static final int PROCESSED_LIST_CACHE_MAX_SEEN_LISTS = 256;

    private static final AtomicInteger filterCallProbeCount = new AtomicInteger();
    private static final Map<Integer, ProbeSeenList> filterCallProbeSeenLists = new HashMap<>();
    private static final Map<Integer, ProcessedListState> processedListCache = new HashMap<>();
    private static final Object filterCallProbeSummaryLock = new Object();
    private static ProbeSummary filterCallProbeSummary = new ProbeSummary(System.currentTimeMillis());

    private FeedListProbeCache() {}

    static int nextCallId() {
        return filterCallProbeCount.incrementAndGet();
    }

    static void resetForTests() {
        filterCallProbeCount.set(0);
        synchronized (filterCallProbeSeenLists) {
            filterCallProbeSeenLists.clear();
        }
        synchronized (processedListCache) {
            processedListCache.clear();
        }
        synchronized (filterCallProbeSummaryLock) {
            filterCallProbeSummary = new ProbeSummary(System.currentTimeMillis());
        }
    }

    static int probeSeenListCountForTests() {
        synchronized (filterCallProbeSeenLists) {
            return filterCallProbeSeenLists.size();
        }
    }

    static int processedListCacheSizeForTests() {
        synchronized (processedListCache) {
            return processedListCache.size();
        }
    }

    static String rotateProbeSummaryForTests(long nowMs) {
        synchronized (filterCallProbeSummaryLock) {
            return rotateProbeSummaryIfReadyLocked(nowMs);
        }
    }

    static boolean shouldSkipRecentlyProcessedList(
        int listId,
        ListFingerprint fingerprint,
        String filterMask,
        int callId,
        String source,
        boolean probeEnabled
    ) {
        ProcessedListState state;
        long now = System.currentTimeMillis();
        String missReason = null;
        int skipCount = 0;

        synchronized (processedListCache) {
            state = processedListCache.get(listId);
            if (state == null) {
                missReason = "newList";
            } else if (!state.filterMask.equals(filterMask)) {
                missReason = "filterMask";
            } else if (state.fingerprint.size != fingerprint.size) {
                missReason = "size";
            } else if (!state.fingerprint.matches(fingerprint)) {
                missReason = "sample";
            } else if (now - state.processedAtMs > PROCESSED_LIST_CACHE_TTL_MS) {
                missReason = "expired";
            } else {
                state.skipCount++;
                skipCount = state.skipCount;
            }
        }

        if (missReason != null) {
            if (probeEnabled) {
                recordProbeCacheMiss(missReason);
            }
            return false;
        }

        if (probeEnabled) {
            recordProbeCacheHit(listId);
        }

        if (probeEnabled && shouldLogCacheSkip(skipCount)) {
            int skipCountFinal = skipCount;
            Logger.printInfo(() -> "[Morphe PineDrama FeedFilterProbe]"
                + " call=" + callId
                + " source=" + source
                + " list=" + listId
                + " cacheHit=true"
                + " skipCount=" + skipCountFinal
                + " size=" + fingerprint.size
                + " filters=\"" + filterMask + "\""
                + " sample=\"" + fingerprint.toSampleString() + "\"");
        }

        return true;
    }

    private static boolean shouldLogCacheSkip(int skipCount) {
        return skipCount <= 20 || skipCount % 100 == 0;
    }

    static void rememberProcessedList(int listId, ListFingerprint fingerprint, String filterMask) {
        synchronized (processedListCache) {
            if (processedListCache.size() > PROCESSED_LIST_CACHE_MAX_SEEN_LISTS) {
                processedListCache.clear();
            }

            processedListCache.put(listId, new ProcessedListState(fingerprint, filterMask, System.currentTimeMillis()));
        }
    }

    static void recordProbeCall(int listId, String filterMask) {
        synchronized (filterCallProbeSummaryLock) {
            filterCallProbeSummary.calls++;
            filterCallProbeSummary.uniqueListIds.add(listId);
            filterCallProbeSummary.lastFilterMask = filterMask;
        }
    }

    private static void recordProbeCacheHit(int listId) {
        String summary;
        synchronized (filterCallProbeSummaryLock) {
            filterCallProbeSummary.cacheHits++;
            filterCallProbeSummary.uniqueListIds.add(listId);
            summary = rotateProbeSummaryIfReadyLocked(System.currentTimeMillis());
        }
        logProbeSummary(summary);
    }

    private static void recordProbeCacheMiss(String reason) {
        synchronized (filterCallProbeSummaryLock) {
            if ("newList".equals(reason)) {
                filterCallProbeSummary.missNewList++;
            } else if ("filterMask".equals(reason)) {
                filterCallProbeSummary.missFilterMask++;
            } else if ("size".equals(reason)) {
                filterCallProbeSummary.missSize++;
            } else if ("sample".equals(reason)) {
                filterCallProbeSummary.missSample++;
            } else if ("expired".equals(reason)) {
                filterCallProbeSummary.missExpired++;
            } else {
                filterCallProbeSummary.missOther++;
            }
        }
    }

    static void recordProbeScan(int listId, int removed, long elapsedNs) {
        String summary;
        long elapsedMs = elapsedNs / 1_000_000L;
        synchronized (filterCallProbeSummaryLock) {
            filterCallProbeSummary.scans++;
            filterCallProbeSummary.removed += removed;
            filterCallProbeSummary.scanElapsedMs += elapsedMs;
            filterCallProbeSummary.maxScanMs = Math.max(filterCallProbeSummary.maxScanMs, elapsedMs);
            if (elapsedMs >= FILTER_CALL_PROBE_SLOW_MS) {
                filterCallProbeSummary.slowScans++;
            }
            filterCallProbeSummary.uniqueListIds.add(listId);
            summary = rotateProbeSummaryIfReadyLocked(System.currentTimeMillis());
        }
        logProbeSummary(summary);
    }

    private static String rotateProbeSummaryIfReadyLocked(long nowMs) {
        long windowMs = nowMs - filterCallProbeSummary.startedAtMs;
        if (windowMs < FILTER_CALL_PROBE_SUMMARY_WINDOW_MS || filterCallProbeSummary.calls == 0) {
            return null;
        }

        String summary = filterCallProbeSummary.toLogMessage(windowMs);
        filterCallProbeSummary = new ProbeSummary(nowMs);
        return summary;
    }

    private static void logProbeSummary(String summary) {
        if (summary == null) return;
        Logger.printInfo(() -> summary);
    }

    @SuppressWarnings("rawtypes")
    static String sampleAids(List list, FeedItemsFilter.AwemeExtractor extractor) {
        List snapshot = new ArrayList(list);
        StringBuilder builder = new StringBuilder();
        int sampled = 0;
        for (Object container : snapshot) {
            if (sampled >= FILTER_CALL_PROBE_AID_SAMPLE_SIZE) {
                break;
            }

            Aweme item = extractor.extract(container);
            if (item == null) {
                continue;
            }

            if (builder.length() > 0) builder.append(',');
            builder.append(item.getAid());
            sampled++;
        }
        return builder.length() == 0 ? "none" : builder.toString();
    }

    static void logFilterCallProbe(
        int callId,
        String source,
        int ownerId,
        int listId,
        int beforeSize,
        int afterSize,
        int removed,
        int rangeRejected,
        String filterMask,
        String beforeSample,
        String afterSample,
        Map<String, Integer> reasonCounts,
        String keptBefore,
        long elapsedNs
    ) {
        long elapsedMs = elapsedNs / 1_000_000L;
        ProbeSeenList seen = updateSeenList(listId, beforeSample, afterSample, beforeSize, afterSize);
        boolean interesting = seen.seenCount > 1
            || removed > 0
            || elapsedMs >= FILTER_CALL_PROBE_SLOW_MS;

        if (!interesting) return;

        String counts = reasonCounts == null || reasonCounts.isEmpty() ? "none" : reasonCounts.toString();

        Logger.printInfo(() -> "[Morphe PineDrama FeedFilterProbe]"
            + " call=" + callId
            + " source=" + source
            + " owner=" + ownerId
            + " list=" + listId
            + " seen=" + seen.seenCount
            + " previousBefore=\"" + seen.previousBeforeSample + "\""
            + " sameBefore=" + beforeSample.equals(seen.previousBeforeSample)
            + " size=" + beforeSize + "->" + afterSize
            + " removed=" + removed
            + " rangeRejected=" + rangeRejected
            + " reasons=" + counts
            + " filters=\"" + filterMask + "\""
            // What earlier reads kept, as steady/ever: ever is what Hide seen leaves alone (#172).
            + " keptBefore=" + keptBefore
            + " before=\"" + beforeSample + "\""
            + " after=\"" + afterSample + "\""
            + " elapsedMs=" + elapsedMs);
    }

    private static ProbeSeenList updateSeenList(
        int listId,
        String beforeSample,
        String afterSample,
        int beforeSize,
        int afterSize
    ) {
        synchronized (filterCallProbeSeenLists) {
            if (filterCallProbeSeenLists.size() > FILTER_CALL_PROBE_MAX_SEEN_LISTS) {
                filterCallProbeSeenLists.clear();
            }

            ProbeSeenList seen = filterCallProbeSeenLists.get(listId);
            if (seen == null) {
                seen = new ProbeSeenList();
                filterCallProbeSeenLists.put(listId, seen);
            }

            String previousBeforeSample = seen.lastBeforeSample;
            seen.seenCount++;
            seen.previousBeforeSample = previousBeforeSample == null ? "none" : previousBeforeSample;
            seen.lastBeforeSample = beforeSample;
            seen.lastAfterSample = afterSample;
            seen.lastBeforeSize = beforeSize;
            seen.lastAfterSize = afterSize;
            return seen;
        }
    }

    private static final class ProbeSeenList {
        int seenCount;
        String previousBeforeSample = "none";
        String lastBeforeSample = "none";
        String lastAfterSample = "none";
        int lastBeforeSize;
        int lastAfterSize;
    }

    private static final class ProbeSummary {
        final long startedAtMs;
        final Set<Integer> uniqueListIds = new HashSet<>();
        int calls;
        int scans;
        int cacheHits;
        int slowScans;
        int removed;
        int missNewList;
        int missFilterMask;
        int missSize;
        int missSample;
        int missExpired;
        int missOther;
        long scanElapsedMs;
        long maxScanMs;
        String lastFilterMask = "";

        ProbeSummary(long startedAtMs) {
            this.startedAtMs = startedAtMs;
        }

        String toLogMessage(long windowMs) {
            int terminalCalls = scans + cacheHits;
            double hitRate = terminalCalls == 0 ? 0 : (cacheHits * 100.0) / terminalCalls;
            double averageScanMs = scans == 0 ? 0 : scanElapsedMs / (double) scans;

            return "[Morphe PineDrama FeedFilterProbeSummary]"
                + " windowMs=" + windowMs
                + " calls=" + calls
                + " scans=" + scans
                + " cacheHits=" + cacheHits
                + " cacheHitRate=" + Math.round(hitRate * 10.0) / 10.0 + "%"
                + " removed=" + removed
                + " slowScans=" + slowScans
                + " avgScanMs=" + Math.round(averageScanMs * 10.0) / 10.0
                + " maxScanMs=" + maxScanMs
                + " uniqueLists=" + uniqueListIds.size()
                + " missNewList=" + missNewList
                + " missFilterMask=" + missFilterMask
                + " missSize=" + missSize
                + " missSample=" + missSample
                + " missExpired=" + missExpired
                + " missOther=" + missOther
                + " filters=\"" + lastFilterMask + "\"";
        }
    }

    private static final class ProcessedListState {
        final ListFingerprint fingerprint;
        final String filterMask;
        final long processedAtMs;
        int skipCount;

        ProcessedListState(ListFingerprint fingerprint, String filterMask, long processedAtMs) {
            this.fingerprint = fingerprint;
            this.filterMask = filterMask;
            this.processedAtMs = processedAtMs;
        }
    }

    static final class ListFingerprint {
        final int size;
        final int firstIdentity;
        final int middleIdentity;
        final int lastIdentity;
        final String firstAid;
        final String middleAid;
        final String lastAid;
        final long contentSignature;

        private ListFingerprint(
            int size,
            int firstIdentity,
            int middleIdentity,
            int lastIdentity,
            String firstAid,
            String middleAid,
            String lastAid,
            long contentSignature
        ) {
            this.size = size;
            this.firstIdentity = firstIdentity;
            this.middleIdentity = middleIdentity;
            this.lastIdentity = lastIdentity;
            this.firstAid = firstAid;
            this.middleAid = middleAid;
            this.lastAid = lastAid;
            this.contentSignature = contentSignature;
        }

        @SuppressWarnings("rawtypes")
        static ListFingerprint from(List list, FeedItemsFilter.AwemeExtractor extractor) {
            int size = list.size();
            if (size == 0) {
                return new ListFingerprint(0, 0, 0, 0, "", "", "", 0L);
            }

            int middleIndex = size / 2;
            int lastIndex = size - 1;
            Aweme first = extractAt(list, extractor, 0);
            Aweme middle = extractAt(list, extractor, middleIndex);
            Aweme last = extractAt(list, extractor, lastIndex);
            long contentSignature = 1125899906842597L;
            for (int index = 0; index < size; index++) {
                Aweme item = extractAt(list, extractor, index);
                contentSignature = 31L * contentSignature + identity(item);
                contentSignature = 31L * contentSignature + aid(item).hashCode();
                contentSignature = 31L * contentSignature + AdsFilter.evidenceFingerprint(item);
                // A cached Aweme can receive its anchors after the first delivery. The UI-only
                // hide option must never erase the evidence used by this independent filter.
                if (Settings.FILTER_LOCATION_VIDEOS.get())
                    contentSignature = 31L * contentSignature + (LocationBadgeFilter.hasBadge(item) ? 1 : 0);
            }

            return new ListFingerprint(
                size,
                identity(first),
                identity(middle),
                identity(last),
                aid(first),
                aid(middle),
                aid(last),
                contentSignature
            );
        }

        @SuppressWarnings("rawtypes")
        private static Aweme extractAt(List list, FeedItemsFilter.AwemeExtractor extractor, int index) {
            try {
                return extractor.extract(list.get(index));
            } catch (RuntimeException ex) {
                return null;
            }
        }

        boolean matches(ListFingerprint other) {
            return size == other.size
                && firstIdentity == other.firstIdentity
                && middleIdentity == other.middleIdentity
                && lastIdentity == other.lastIdentity
                && firstAid.equals(other.firstAid)
                && middleAid.equals(other.middleAid)
                && lastAid.equals(other.lastAid)
                && contentSignature == other.contentSignature;
        }

        String toSampleString() {
            return firstAid + "|" + middleAid + "|" + lastAid;
        }

        private static int identity(Aweme item) {
            return item == null ? 0 : System.identityHashCode(item);
        }

        private static String aid(Aweme item) {
            if (item == null) return "";
            String aid = item.getAid();
            return aid == null ? "" : aid;
        }
    }
}
