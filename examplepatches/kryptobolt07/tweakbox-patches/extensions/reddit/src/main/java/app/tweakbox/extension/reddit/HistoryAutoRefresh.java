package app.tweakbox.extension.reddit;

import android.util.Log;

import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Tracks confirmed signed-in post visits so the native own-profile History tab (RECENT sort only)
 * automatically refreshes when shown again after a visit, including when pre-composed offscreen.
 */
@SuppressWarnings("unused")
public final class HistoryAutoRefresh {
    private static final String TAG = "TweakboxRecover";

    private static final AtomicLong VISIT_SEQ = new AtomicLong();
    private static volatile long lastHistoryLoadSeq;
    private static final Map<Object, Long> SEEN =
            Collections.synchronizedMap(new WeakHashMap<>());
    private static volatile Boolean enabledForTest;

    private HistoryAutoRefresh() {}

    static boolean enabled() {
        final Boolean override = enabledForTest;
        return override != null ? override : ExtraFeatures.read(ExtraFeatures.AUTO_REFRESH_HISTORY);
    }

    /** Records a confirmed, signed-in, non-incognito, non-promoted post visit. */
    public static void recordVisit() {
        if (!enabled()) return;
        VISIT_SEQ.incrementAndGet();
    }

    /** Reddit's full-screen viewer skips posts it already marked, so reopening one would leave it at its old place. */
    public static boolean alreadyRead(boolean reddit) {
        return reddit && !enabled();
    }

    /**
     * Records a page-1 load of the native History feed so an offscreen pre-composed History tab
     * knows which visit sequence was already loaded before it first becomes visible.
     */
    public static void markLoaded(Object dataSource, Object sortType) {
        if (!enabled()) return;
        if (dataSource != null && OwnProfileLists.isPinnedDataSource(dataSource)) return;
        if (!(sortType instanceof Enum) || !"RECENT".equals(((Enum<?>) sortType).name())) return;
        lastHistoryLoadSeq = VISIT_SEQ.get();
    }

    /** Returns true if a visible feed ViewModel should dispatch an automatic History refresh now. */
    public static boolean shouldRefresh(
            Object viewModel,
            Object sortProvider,
            Object feedType,
            String sortName,
            boolean firstFetchCompleted
    ) {
        try {
            if (!enabled()) return false;
            if (viewModel == null || !(feedType instanceof Enum)
                    || !"HISTORY".equals(((Enum<?>) feedType).name())) {
                return false;
            }
            if (OwnProfileLists.isPinnedSortProvider(sortProvider)) return false;
            if (!"RECENT".equals(sortName)) return false;
            final long current = VISIT_SEQ.get();
            if (!firstFetchCompleted) {
                SEEN.put(viewModel, current);
                return false;
            }
            final Long seen = SEEN.get(viewModel);
            final long baseline = seen != null ? seen : lastHistoryLoadSeq;
            SEEN.put(viewModel, current);
            return current > baseline;
        } catch (RuntimeException failure) {
            Log.w(TAG, "History auto-refresh check failed", failure);
            return false;
        }
    }

    /** Patch-replaced bridge invoked when a feed ViewModel becomes visible. */
    public static void onFeedVisible(Object viewModel) {}

    /** Clears all tracked visit state (called on account switch or session reset). */
    static void reset() {
        SEEN.clear();
        VISIT_SEQ.set(0L);
        lastHistoryLoadSeq = 0L;
    }

    static void setEnabledForTest(Boolean value) {
        enabledForTest = value;
    }
}
