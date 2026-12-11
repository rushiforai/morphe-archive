package dev.jason.gboardpatches.extension.japaneseconversion;

import android.content.Context;
import android.util.Log;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;

/**
 * Reorders Mozc's candidates with zenz: the first {@link #MAX_CANDIDATES} are scored for the
 * composing reading after the text before the cursor, and the best one moves to the front when it
 * clearly beats Mozc's choice ({@link ZenzRerankPolicy}). Scoring runs on a background thread; the
 * row is rendered again when the scores arrive.
 */
final class GboardZenzReranker implements CandidateTransformer {
    static final int MAX_CANDIDATES = 8;
    private static final int CONTEXT_LOOKBACK = 64;
    private static final int CACHE_SIZE = 32;

    private static final GboardZenzReranker INSTANCE =
            new GboardZenzReranker(GboardZenzScorer.instance(), new ZenzRerankPolicy(ZenzRerankPolicy.DEFAULT_MARGIN));

    private final CandidateScorer scorer;
    private final ZenzRerankPolicy policy;
    private final ExecutorService worker = Executors.newSingleThreadExecutor(new WorkerThreads());
    private final Map<String, float[]> cache = new LinkedHashMap<String, float[]>(16, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, float[]> eldest) {
            return size() > CACHE_SIZE;
        }
    };
    /** Key of the newest request; older results are kept but do not trigger a re-render. */
    private volatile String latestKey;
    private String pendingKey;

    GboardZenzReranker(CandidateScorer scorer, ZenzRerankPolicy policy) {
        this.scorer = scorer;
        this.policy = policy;
    }

    static GboardZenzReranker instance() {
        return INSTANCE;
    }

    @Override
    public List<Object> transform(CandidateRender render, List<Object> candidates) {
        if (render.ime == null || candidates.size() < 2) {
            return candidates;
        }
        Context context = GboardJapaneseImeAccess.context(render.ime);
        if (context == null || !GboardJapaneseConversionSettings.current(context).zenz) {
            return candidates;
        }
        String composing;
        String beforeCursor;
        try {
            composing = GboardJapaneseImeAccess.composing(render.ime);
            // The fetched text includes the composition, so ask for it on top of the context window;
            // otherwise a long composition fills the window and its tail is taken for context.
            beforeCursor = GboardJapaneseImeAccess.textBeforeCursor(
                    render.ime, CONTEXT_LOOKBACK + composing.length());
        } catch (ReflectiveOperationException failure) {
            return candidates;
        }
        String reading = GboardLiveConversion.readingOf(composing);
        if (!ZenzPrompt.isReading(reading)) {
            return candidates;
        }
        String leftContext = ZenzPrompt.leftContext(beforeCursor, composing);
        List<Integer> positions = new ArrayList<Integer>();
        List<String> texts = new ArrayList<String>();
        for (int i = 0; i < candidates.size() && texts.size() < MAX_CANDIDATES; i++) {
            String text = GboardJapaneseImeAccess.candidateText(candidates.get(i));
            if (text == null || text.isEmpty()
                    || !GboardJapaneseImeAccess.convertsReading(candidates.get(i), reading)) {
                continue;
            }
            positions.add(i);
            texts.add(text);
        }
        if (texts.size() < 2) {
            return candidates;
        }
        String key = leftContext + '\u0000' + reading + '\u0000' + String.join("\u0001", texts);
        latestKey = key;
        float[] scores;
        synchronized (cache) {
            scores = cache.get(key);
        }
        if (scores == null) {
            schedule(applicationContext(context), key, leftContext, reading, texts);
            return candidates;
        }
        int promoted = policy.promote(scores);
        if (promoted < 0) {
            return candidates;
        }
        List<Object> reordered = new ArrayList<Object>(candidates);
        Object moved = reordered.remove((int) positions.get(promoted));
        reordered.add(positions.get(0), moved);
        return reordered;
    }

    private static Context applicationContext(Context context) {
        Context application = context.getApplicationContext();
        return application != null ? application : context;
    }

    private synchronized void schedule(Context context, String key, String leftContext, String reading,
            List<String> texts) {
        if (key.equals(pendingKey)) {
            return;
        }
        pendingKey = key;
        worker.execute(new Score(context, key, leftContext, reading, new ArrayList<String>(texts)));
    }

    private final class Score implements Runnable {
        private final Context context;
        private final String key;
        private final String leftContext;
        private final String reading;
        private final List<String> texts;

        Score(Context context, String key, String leftContext, String reading, List<String> texts) {
            this.context = context;
            this.key = key;
            this.leftContext = leftContext;
            this.reading = reading;
            this.texts = texts;
        }

        @Override
        public void run() {
            // A newer request replaced this one before it started: skip the stale work.
            if (!key.equals(latestKey)) {
                clearPending(key);
                return;
            }
            float[] scores = null;
            long start = System.nanoTime();
            try {
                scores = scorer.score(context, leftContext, reading, texts);
            } catch (Throwable failure) {
                Log.w(GboardJapaneseCandidatePipeline.TAG, "zenz: scoring failed", failure);
            }
            clearPending(key);
            if (scores == null || scores.length != texts.size()) {
                return;
            }
            synchronized (cache) {
                cache.put(key, scores);
            }
            Log.i(GboardJapaneseCandidatePipeline.TAG, "zenz: scored " + texts.size() + " candidates in "
                    + (System.nanoTime() - start) / 1_000_000L + " ms");
            if (key.equals(latestKey) && policy.promote(scores) >= 0) {
                GboardJapaneseCandidatePipeline.instance().requestRender();
            }
        }
    }

    private synchronized void clearPending(String key) {
        if (key.equals(pendingKey)) {
            pendingKey = null;
        }
    }

    private static final class WorkerThreads implements ThreadFactory {
        @Override
        public Thread newThread(Runnable runnable) {
            Thread thread = new Thread(runnable, "GboardZenz");
            thread.setDaemon(true);
            thread.setPriority(Thread.NORM_PRIORITY - 1);
            return thread;
        }
    }
}
