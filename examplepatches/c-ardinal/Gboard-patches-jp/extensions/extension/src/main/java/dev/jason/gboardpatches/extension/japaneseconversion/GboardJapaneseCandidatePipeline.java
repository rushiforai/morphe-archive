package dev.jason.gboardpatches.extension.japaneseconversion;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * The Japanese candidate row pipeline, entered from JapanesePrimeKeyboard.c(List, ozm, boolean).
 * Each {@link CandidateTransformer} may change the list (zenz reordering, romaji glide readings);
 * each {@link CandidateObserver} then sees the final list (live conversion). A step can ask for the
 * last row to be rendered again once its asynchronous work is done.
 */
public final class GboardJapaneseCandidatePipeline {
    static final String TAG = "GboardJaConversion";

    private static final GboardJapaneseCandidatePipeline INSTANCE = createDefault();

    private final List<CandidateTransformer> transformers;
    private final List<CandidateObserver> observers;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private volatile WeakReference<Object> imeReference = new WeakReference<Object>(null);
    /** The last render request, original list included, kept for {@link #requestRender()}. */
    private CandidateRender lastRender;
    private boolean rendering;

    GboardJapaneseCandidatePipeline(List<CandidateTransformer> transformers,
            List<CandidateObserver> observers) {
        this.transformers = Collections.unmodifiableList(new ArrayList<CandidateTransformer>(transformers));
        this.observers = Collections.unmodifiableList(new ArrayList<CandidateObserver>(observers));
    }

    private static GboardJapaneseCandidatePipeline createDefault() {
        return new GboardJapaneseCandidatePipeline(
                Arrays.<CandidateTransformer>asList(GboardZenzReranker.instance(),
                        new RomajiGlideCandidateTransformer()),
                Collections.<CandidateObserver>singletonList(GboardLiveConversion.instance()));
    }

    static GboardJapaneseCandidatePipeline instance() {
        return INSTANCE;
    }

    /** JapanesePrimeKeyboard.c entry hook: returns the candidate list to render. Never throws. */
    public static Object transform(Object keyboard, Object candidates, Object selected, boolean flag) {
        if (!(candidates instanceof List)) {
            return candidates;
        }
        try {
            return INSTANCE.run(keyboard, (List<?>) candidates, selected, flag);
        } catch (Throwable failure) {
            Log.w(TAG, "candidate pipeline failed", failure);
            return candidates;
        }
    }

    void observeIme(Object ime) {
        if (ime != null && imeReference.get() != ime) {
            imeReference = new WeakReference<Object>(ime);
        }
    }

    Object ime() {
        return imeReference.get();
    }

    List<Object> run(Object keyboard, List<?> candidates, Object selected, boolean flag) {
        CandidateRender render = new CandidateRender(ime(), keyboard, candidates, selected, flag);
        lastRender = render;
        List<Object> current = new ArrayList<Object>(candidates);
        for (CandidateTransformer transformer : transformers) {
            try {
                List<Object> next = transformer.transform(render, current);
                if (next != null) {
                    current = next;
                }
            } catch (Throwable failure) {
                Log.w(TAG, "candidate transformer failed: " + transformer.getClass().getSimpleName(),
                        failure);
            }
        }
        for (CandidateObserver observer : observers) {
            try {
                observer.onCandidates(render, current);
            } catch (Throwable failure) {
                Log.w(TAG, "candidate observer failed: " + observer.getClass().getSimpleName(), failure);
            }
        }
        return current;
    }

    /** Renders the last candidate list again on the main thread, through this pipeline. */
    void requestRender() {
        handler.post(new RenderAgain());
    }

    private final class RenderAgain implements Runnable {
        @Override
        public void run() {
            CandidateRender render = lastRender;
            if (render == null || render.keyboard == null || rendering) {
                return;
            }
            rendering = true;
            try {
                GboardJapaneseImeAccess.renderCandidates(render.keyboard, render.original, render.selected,
                        render.flag);
            } catch (Throwable failure) {
                Log.w(TAG, "candidate row re-render failed", failure);
            } finally {
                rendering = false;
            }
        }
    }

    /** Adapter for the romaji glide readings, which insert themselves after the first candidate. */
    static final class RomajiGlideCandidateTransformer implements CandidateTransformer {
        @Override
        @SuppressWarnings("unchecked")
        public List<Object> transform(CandidateRender render, List<Object> candidates) {
            Object result = dev.jason.gboardpatches.extension.japaneseqwertyglide.GboardRomajiCandidateRow
                    .augmentCandidates(render.keyboard, candidates);
            return result instanceof List ? (List<Object>) result : candidates;
        }
    }
}
