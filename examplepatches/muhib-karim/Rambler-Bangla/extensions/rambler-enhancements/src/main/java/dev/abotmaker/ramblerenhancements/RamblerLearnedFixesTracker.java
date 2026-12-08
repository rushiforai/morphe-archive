package dev.abotmaker.ramblerenhancements;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;
import android.view.inputmethod.EditorInfo;
import android.widget.Toast;

import java.lang.ref.WeakReference;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Runtime bridge and safety gates for automatic "learn from my fixes".
 *
 * <p>Port of the tracker from {@code abotmaker/gboard-rambler-enhancements} v1.3.5, adapted to
 * Rambler Bangla's package layout and preferences. It follows one dictated span in memory, compares
 * what the field holds a little later, and hands the difference to {@link RamblerLearnedFixes}.</p>
 *
 * <h3>Safety gates (all of them must pass before anything is recorded)</h3>
 * <ol>
 *   <li><b>Opt-in</b> - {@link RamblerEnhancementsSettings#readAutoLearnFixesEnabled} defaults OFF.</li>
 *   <li><b>Sensitive fields</b> - password/PIN/incognito fields reuse
 *       {@link RamblerTextPipeline#isSensitiveOrIncognitoField(EditorInfo)}; nothing is tracked,
 *       learned or seeded there.</li>
 *   <li><b>Dictionary ceiling</b> - {@link RamblerMuseStatsBridge#isAtCeiling(Context)} is consulted
 *       before learning, and every write goes through
 *       {@link RamblerMuseStatsBridge#addWords(Context, java.util.Collection)} so the
 *       {@link RamblerMuseStatsBridge#MAX_WORDS} cap always applies.</li>
 *   <li><b>Per-session budget</b> - at most {@link #SESSION_MAX_WORDS} words are promoted in one
 *       dictation session, so a burst of corrections cannot flood the dictionary.</li>
 *   <li><b>Two corrections</b> - {@link RamblerLearnedFixes#MINIMUM_COUNT} is never lowered here.</li>
 * </ol>
 *
 * <p>Every entry point is fail-closed: an exception is logged and swallowed, never rethrown into
 * Gboard's input pipeline.</p>
 */
public final class RamblerLearnedFixesTracker {
    private static final String TAG = "RamblerEnhancements";
    private static volatile Handler cachedToastMainHandler;

    private static void postMainToast(Runnable show) {
        Looper mainLooper = Looper.getMainLooper();
        if (Looper.myLooper() == mainLooper) {
            show.run();
        } else {
            Handler h = cachedToastMainHandler;
            if (h == null || h.getLooper() != mainLooper) {
                h = new Handler(mainLooper);
                cachedToastMainHandler = h;
            }
            h.post(show);
        }
    }

    /** How long a dictated span stays under observation. */
    public static final long EDIT_WINDOW_MS = 60_000L;
    /** Window in which a delete-then-redictate counts as a correction of the same span. */
    public static final long REDICTATION_WINDOW_MS = 20_000L;
    public static final int ANCHOR_LENGTH = 32;
    public static final long CHECK_INTERVAL_MS = 10_000L;
    /** First observation delay after commit so the span is located soon after endBatchEdit(). */
    public static final long INITIAL_CHECK_DELAY_MS = 1_500L;

    /** Most words one dictation session may promote into the dictionary. */
    public static final int SESSION_MAX_WORDS = 5;
    /** A pause longer than this starts a new session (and a fresh budget). */
    public static final long SESSION_IDLE_MS = 10 * 60_000L;

    /** Text around the cursor. Either side may be null when unavailable. */
    public static final class SurroundingText {
        public final String before;
        public final String after;

        public SurroundingText(String before, String after) {
            this.before = before;
            this.after = after;
        }
    }

    /** Reads the text around the cursor; returns null when it cannot be read. */
    public interface TextTarget {
        SurroundingText readSurrounding(int reach);
    }

    /** Injectable time source so the state machine is testable. */
    public interface Clock {
        long elapsedRealtime();

        long currentTimeMillis();
    }

    public interface EditListener {
        void onEditSettled(RamblerLearnedFixes.DictationEdit edit);
    }

    public interface ToastNotifier {
        void showToast(Context context, String message);
    }

    /**
     * Narrow seam over the voice dictionary. The default implementation delegates to
     * {@link RamblerMuseStatsBridge}; tests substitute a fake so the rules can be exercised on a
     * plain JVM without Gboard.
     */
    public interface Dictionary {
        boolean isAtCeiling(Context context);

        boolean addWords(Context context, List<String> words);
    }

    private static final Clock SYSTEM_CLOCK = new Clock() {
        @Override
        public long elapsedRealtime() {
            return SystemClock.elapsedRealtime();
        }

        @Override
        public long currentTimeMillis() {
            return System.currentTimeMillis();
        }
    };

    private static final ToastNotifier SYSTEM_TOAST = new ToastNotifier() {
        @Override
        public void showToast(Context context, String message) {
            if (context == null || message == null || message.isEmpty()) {
                return;
            }
            final Context app = context.getApplicationContext() != null
                    ? context.getApplicationContext()
                    : context;
            Runnable show = new Runnable() {
                @Override
                public void run() {
                    try {
                        Toast.makeText(app, message, Toast.LENGTH_SHORT).show();
                    } catch (Throwable err) {
                        logWarningSafely("Failed to show auto-learned fix toast", err);
                    }
                }
            };
            try {
                postMainToast(show);
            } catch (Throwable err) {
                logWarningSafely("Failed to post auto-learned toast", err);
            }
        }
    };

    private static final Dictionary BRIDGE_DICTIONARY = new Dictionary() {
        @Override
        public boolean isAtCeiling(Context context) {
            return RamblerMuseStatsBridge.isAtCeiling(context);
        }

        @Override
        public boolean addWords(Context context, List<String> words) {
            return RamblerMuseStatsBridge.addWords(context, words);
        }
    };

    private static final Object LOCK = new Object();

    private static volatile Clock activeClock = SYSTEM_CLOCK;
    private static volatile ToastNotifier toastNotifier = SYSTEM_TOAST;
    private static volatile Dictionary dictionary = BRIDGE_DICTIONARY;

    private static volatile Context activeAppContext;
    private static volatile WeakReference<Object> activeContextObject;
    private static volatile SurroundingText latestSnapshot;
    private static volatile String activeFieldKey;
    private static Tracker liveTracker;
    private static Handler pollHandler;
    private static Runnable pollRunnable;

    private static final class CachedEditorInfoLookup {
        final Class<?> pcnClass;
        final String methodName;
        final Method method;

        CachedEditorInfoLookup(Class<?> pcnClass, String methodName, Method method) {
            this.pcnClass = pcnClass;
            this.methodName = methodName;
            this.method = method;
        }
    }

    private static volatile Class<?> cachedSurroundingPcnClass;
    private static volatile String cachedSurroundingMethodName;
    private static volatile Method cachedSurroundingMethod;
    private static volatile Class<?> cachedWindowClass;
    private static volatile String cachedBeforeMethodName;
    private static volatile String cachedAfterMethodName;
    private static volatile Method cachedBeforeMethod;
    private static volatile Method cachedAfterMethod;
    private static volatile CachedEditorInfoLookup cachedEditorInfoLookup;
    private static volatile Boolean manualIncognitoOverrideForTesting;

    // Per-session budget state.
    private static String sessionFieldKey;
    private static long sessionLastActivityMs;
    private static int sessionPromotedWords;
    /** Monotonic counter bumped whenever a sensitive/incognito field invalidates in-flight edits. */
    private static long sessionGeneration;
    /**
     * Defence in depth: once a password/PIN/incognito field has been seen, learning is suppressed
     * until a normal field is seen again, so a span left over from before the switch can never be
     * classified against sensitive text.
     */
    private static volatile boolean learningSuppressed;

    private RamblerLearnedFixesTracker() {
    }

    // ---- Testing seams ----

    static void setClockForTesting(Clock clock) {
        synchronized (LOCK) {
            activeClock = clock == null ? SYSTEM_CLOCK : clock;
            liveTracker = null;
        }
    }

    private static final java.util.concurrent.ExecutorService LEARN_EXECUTOR =
            java.util.concurrent.Executors.newSingleThreadExecutor(r -> {
                Thread t = new Thread(r, "rambler-auto-learn");
                t.setDaemon(true);
                return t;
            });
    private static volatile java.util.concurrent.Executor settledEditExecutor = LEARN_EXECUTOR;

    static void setToastNotifierForTesting(ToastNotifier notifier) {
        toastNotifier = notifier == null ? SYSTEM_TOAST : notifier;
    }

    static void setDictionaryForTesting(Dictionary seam) {
        dictionary = seam == null ? BRIDGE_DICTIONARY : seam;
        settledEditExecutor = seam != null ? Runnable::run : LEARN_EXECUTOR;
    }

    static void setSettledEditExecutorForTesting(java.util.concurrent.Executor executor) {
        settledEditExecutor = executor == null ? LEARN_EXECUTOR : executor;
    }

    static void setManualIncognitoOverrideForTesting(Boolean override) {
        manualIncognitoOverrideForTesting = override;
    }

    private static boolean isManualIncognitoActive() {
        Boolean override = manualIncognitoOverrideForTesting;
        return override != null ? override.booleanValue() : RamblerTextPipeline.isManualIncognitoActive();
    }

    static int sessionPromotedWordsForTesting() {
        synchronized (LOCK) {
            return sessionPromotedWords;
        }
    }

    static void clearForTesting() {
        synchronized (LOCK) {
            cancelPollLocked();
            settledEditExecutor = LEARN_EXECUTOR;
            liveTracker = null;
            activeAppContext = null;
            activeContextObject = null;
            latestSnapshot = null;
            activeFieldKey = null;
            cachedSurroundingPcnClass = null;
            cachedSurroundingMethodName = null;
            cachedSurroundingMethod = null;
            cachedWindowClass = null;
            cachedBeforeMethodName = null;
            cachedAfterMethodName = null;
            cachedBeforeMethod = null;
            cachedAfterMethod = null;
            cachedEditorInfoLookup = null;
            manualIncognitoOverrideForTesting = null;
            activeClock = SYSTEM_CLOCK;
            toastNotifier = SYSTEM_TOAST;
            dictionary = BRIDGE_DICTIONARY;
            sessionFieldKey = null;
            sessionLastActivityMs = 0L;
            sessionPromotedWords = 0;
            sessionGeneration = 0L;
            learningSuppressed = false;
        }
    }

    static void observeOnceForTesting() {
        synchronized (LOCK) {
            if (liveTracker != null && liveTracker.isTracking()) {
                liveTracker.observe();
            }
        }
    }

    // ---- Pure state machine (unit-testable) ----

    /**
     * Follows one dictated span until it settles. Faithful port of the upstream state machine:
     * the span is located by its 32-character before/after anchors, and an edit is classified once
     * the span stops changing, the field is emptied, or the edit window closes.
     */
    public static final class Tracker {
        private static final class Tracked {
            final String heard;
            final String inserted;
            final String anchorBefore;
            final String anchorAfter;
            final long insertedAt;
            String latest;
            boolean located;
            Long emptiedAt;
            boolean cleared;
            boolean byPerson;
            boolean undone;

            Tracked(
                    String heard,
                    String inserted,
                    String anchorBefore,
                    String anchorAfter,
                    long insertedAt) {
                this.heard = heard;
                this.inserted = inserted;
                this.anchorBefore = anchorBefore;
                this.anchorAfter = anchorAfter;
                this.insertedAt = insertedAt;
                this.latest = inserted;
            }
        }

        private final TextTarget target;
        private final Clock clock;
        private final EditListener listener;
        private Tracked tracked;
        private Tracked removed;
        private long removedAt;

        public Tracker(TextTarget target, Clock clock, EditListener listener) {
            this.target = target;
            this.clock = clock;
            this.listener = listener;
        }

        public boolean isTracking() {
            return tracked != null || removed != null;
        }

        public void inserted(String heard, String insertedText, String before, String after) {
            Tracked previous = tracked;
            tracked = null;
            if (previous != null) {
                settle(previous, clock.elapsedRealtime());
            }
            long at = clock.elapsedRealtime();
            int words = RamblerLearnedFixes.tokenizeWords(insertedText).size();
            if (words == 0 || words > RamblerLearnedFixes.MAX_WORDS) {
                return;
            }
            if (removed != null) {
                Tracked pending = removed;
                long pendingAt = removedAt;
                removed = null;
                removedAt = 0L;
                if (at - pendingAt > REDICTATION_WINDOW_MS) {
                    emitRemoval(pending);
                } else {
                    RamblerLearnedFixes.DictationEdit edit =
                            RamblerLearnedFixes.classifyRedictation(
                                    pending.heard, pending.inserted, insertedText);
                    if (edit != null && edit.hasPairs()) {
                        listener.onEditSettled(edit);
                    }
                }
            }
            String safeBefore = before == null ? "" : before;
            String safeAfter = after == null ? "" : after;
            String anchorBefore = safeBefore.length() > ANCHOR_LENGTH
                    ? safeBefore.substring(safeBefore.length() - ANCHOR_LENGTH)
                    : safeBefore;
            String anchorAfter = safeAfter.length() > ANCHOR_LENGTH
                    ? safeAfter.substring(0, ANCHOR_LENGTH)
                    : safeAfter;
            tracked = new Tracked(heard, insertedText, anchorBefore, anchorAfter, at);
        }

        public void observe() {
            long at = clock.elapsedRealtime();
            if (removed != null && at - removedAt > REDICTATION_WINDOW_MS) {
                Tracked pending = removed;
                removed = null;
                removedAt = 0L;
                emitRemoval(pending);
            }
            Tracked current = tracked;
            if (current == null) {
                return;
            }
            if (current.emptiedAt == null && at - current.insertedAt >= EDIT_WINDOW_MS) {
                tracked = null;
                settle(current, at);
                return;
            }
            if (!update(current)) {
                tracked = null;
                settle(current, at);
                return;
            }
            if (current.cleared) {
                tracked = null;
                settle(current, at);
                return;
            }
            if (current.emptiedAt != null && at - current.emptiedAt.longValue() > REDICTATION_WINDOW_MS) {
                tracked = null;
                settle(current, at);
            }
        }

        public void settleNow() {
            Tracked current = tracked;
            if (current == null) {
                return;
            }
            tracked = null;
            long at = clock.elapsedRealtime();
            if (update(current)) {
                settle(current, at);
            }
        }

        public void finish() {
            Tracked current = tracked;
            tracked = null;
            if (current != null) {
                settle(current, clock.elapsedRealtime());
            }
            if (removed != null) {
                Tracked pending = removed;
                removed = null;
                removedAt = 0L;
                emitRemoval(pending);
            }
        }

        public void keyboardRemoved() {
            if (tracked != null) {
                tracked.byPerson = true;
            }
        }

        public void sent() {
            Tracked current = tracked;
            tracked = null;
            removed = null;
            removedAt = 0L;
            if (current == null || !current.located) {
                return;
            }
            if (!RamblerLearnedFixes.tokenizeWords(current.latest).isEmpty()) {
                RamblerLearnedFixes.DictationEdit edit = RamblerLearnedFixes.classifyEdit(
                        current.heard, current.inserted, current.latest, current.undone);
                if (edit != null && edit.hasPairs()) {
                    listener.onEditSettled(edit);
                }
            } else {
                emitRemoval(current);
            }
        }

        private boolean update(Tracked current) {
            boolean expired = clock.elapsedRealtime() - current.insertedAt >= EDIT_WINDOW_MS;
            if (expired && current.emptiedAt == null) {
                return true;
            }
            int reach = current.inserted.length() + ANCHOR_LENGTH + 200;
            SurroundingText surrounding = target.readSurrounding(reach);
            if (surrounding == null || (surrounding.before == null && surrounding.after == null)) {
                return !current.located;
            }
            String currentBefore = surrounding.before == null ? "" : surrounding.before;
            String currentAfter = surrounding.after == null ? "" : surrounding.after;
            boolean startEdge = surrounding.before != null && currentBefore.length() < reach;
            boolean endEdge = surrounding.after != null && currentAfter.length() < reach;
            if (currentBefore.isEmpty() && currentAfter.isEmpty()) {
                if (!current.located) {
                    return true;
                }
                if (current.emptiedAt == null) {
                    current.emptiedAt = Long.valueOf(clock.elapsedRealtime());
                }
                current.cleared = !current.undone && !current.byPerson;
                if (!current.cleared) {
                    current.latest = "";
                }
                return true;
            }
            String text = currentBefore + currentAfter;
            List<Integer> starts;
            if (!current.anchorBefore.isEmpty()) {
                List<Integer> occ = occurrences(text, current.anchorBefore);
                starts = new ArrayList<Integer>(occ.size());
                int anchorLen = current.anchorBefore.length();
                for (Integer idx : occ) {
                    starts.add(Integer.valueOf(idx.intValue() + anchorLen));
                }
            } else if (startEdge) {
                starts = Collections.singletonList(Integer.valueOf(0));
            } else {
                starts = Collections.emptyList();
            }

            List<Integer> ends;
            if (!current.anchorAfter.isEmpty()) {
                ends = occurrences(text, current.anchorAfter);
            } else if (endEdge) {
                ends = Collections.singletonList(Integer.valueOf(text.length()));
            } else {
                ends = Collections.emptyList();
            }

            int bestStart = -1;
            int bestEnd = -1;
            int bestMiss = Integer.MAX_VALUE;
            for (Integer sObj : starts) {
                int start = sObj.intValue();
                int targetEnd = start + current.latest.length();
                int found = Collections.binarySearch(ends, Integer.valueOf(targetEnd));
                int at = found >= 0 ? found : (-found - 1);
                int lo = Math.max(0, at - 2);
                int hi = Math.min(ends.size() - 1, at + 2);
                for (int index = lo; index <= hi; index++) {
                    int end = ends.get(index).intValue();
                    if (end < start) {
                        continue;
                    }
                    int miss = Math.abs(end - targetEnd);
                    if (miss < bestMiss) {
                        bestMiss = miss;
                        bestStart = start;
                        bestEnd = end;
                    }
                }
            }
            if (bestStart < 0 || bestEnd - bestStart > current.inserted.length() * 4 + 200) {
                return !current.located;
            }
            String span = text.substring(bestStart, bestEnd);
            boolean hasWords = !RamblerLearnedFixes.tokenizeWords(span).isEmpty();
            if (hasWords) {
                if (expired) {
                    return true;
                }
                current.latest = span;
                current.located = true;
                current.emptiedAt = null;
                current.cleared = false;
                current.byPerson = false;
                current.undone = false;
            } else if (current.located) {
                current.latest = span;
                if (current.emptiedAt == null) {
                    current.emptiedAt = Long.valueOf(clock.elapsedRealtime());
                }
            }
            return true;
        }

        private void settle(Tracked current, long at) {
            if (!current.located) {
                return;
            }
            if (!RamblerLearnedFixes.tokenizeWords(current.latest).isEmpty()) {
                RamblerLearnedFixes.DictationEdit edit = RamblerLearnedFixes.classifyEdit(
                        current.heard, current.inserted, current.latest, current.undone);
                if (edit != null && edit.hasPairs()) {
                    listener.onEditSettled(edit);
                }
                return;
            }
            if (current.cleared) {
                emitRemoval(current);
                return;
            }
            long emptiedAt = current.emptiedAt != null ? current.emptiedAt.longValue() : at;
            if (at - emptiedAt > REDICTATION_WINDOW_MS) {
                emitRemoval(current);
            } else {
                removed = current;
                removedAt = emptiedAt;
            }
        }

        /**
         * A deletion is only interesting as a "fix" once a redictation replaces it. Upstream
         * emitted the deletion itself; this port deliberately drops it, because deleting dictated
         * text is not evidence of how it should have been spelled, and treating it as one is how a
         * learner starts inventing rules.
         */
        private void emitRemoval(Tracked current) {
            // Intentionally empty: a bare deletion teaches nothing about the intended word.
        }

        private static List<Integer> occurrences(String text, String anchor) {
            List<Integer> starts = new ArrayList<Integer>();
            int from = 0;
            while (true) {
                int at = text.indexOf(anchor, from);
                if (at < 0) {
                    return starts;
                }
                starts.add(Integer.valueOf(at));
                from = at + 1;
            }
        }
    }

    // ---- Live entry points ----

    /**
     * Called by {@code RamblerTextPipeline.processCommitText} after Rambler has committed a
     * dictation.
     *
     * @param heardBeforeFixes what recognition produced, before Rambler's own text transforms
     * @param committedText    what was actually committed into the field
     */
    public static void onDictationCommitted(
            Context context,
            Object contextObject,
            EditorInfo editorInfo,
            String heardBeforeFixes,
            String committedText) {
        if (context == null) {
            return;
        }
        try {
            Context app = context.getApplicationContext();
            activeAppContext = app != null ? app : context;
            if (!RamblerEnhancementsSettings.readAutoLearnFixesEnabled(context)) {
                return;
            }
            if (isManualIncognitoActive() || RamblerTextPipeline.isSensitiveOrIncognitoField(editorInfo)) {
                synchronized (LOCK) {
                    learningSuppressed = true;
                    sessionGeneration++;
                    liveTracker = null;
                    cancelPollLocked();
                    activeContextObject = null;
                    latestSnapshot = null;
                    endSessionLocked();
                }
                return;
            }
            synchronized (LOCK) {
                learningSuppressed = false;
                if (committedText == null || committedText.isEmpty()) {
                    return;
                }
                beginOrContinueSessionLocked(context, editorInfo);
                activeContextObject = contextObject == null
                        ? null
                        : new WeakReference<Object>(contextObject);
                latestSnapshot = null;
                Tracker tracker = ensureTrackerLocked();
                SurroundingText anchors = readAnchorsBeforeCommit(contextObject);
                tracker.inserted(
                        heardBeforeFixes == null ? "" : heardBeforeFixes,
                        committedText,
                        anchors == null ? "" : anchors.before,
                        anchors == null ? "" : anchors.after);
                if (tracker.isTracking()) {
                    schedulePollLocked();
                } else {
                    cancelPollLocked();
                }
            }
        } catch (Throwable err) {
            logWarningSafely("onDictationCommitted failed in learned-fixes tracker", err);
        }
    }

    /** Called when the active editor changes; settles whatever was being followed. */
    public static void onFieldChanged(Context context, EditorInfo editorInfo) {
        try {
            boolean sensitive = isManualIncognitoActive()
                    || RamblerTextPipeline.isSensitiveOrIncognitoField(editorInfo);
            if (!sensitive && context != null
                    && !RamblerEnhancementsSettings.readAutoLearnFixesEnabled(context)) {
                return;
            }
            String nextKey = fieldKeyOf(editorInfo);
            synchronized (LOCK) {
                if (sensitive) {
                    learningSuppressed = true;
                    sessionGeneration++;
                    liveTracker = null;
                    cancelPollLocked();
                    activeContextObject = null;
                    latestSnapshot = null;
                    activeFieldKey = nextKey;
                    endSessionLocked();
                    return;
                }
                boolean switched = activeFieldKey != null && !activeFieldKey.equals(nextKey);
                if (switched && liveTracker != null && liveTracker.isTracking()) {
                    liveTracker.finish();
                    cancelPollLocked();
                }
                activeFieldKey = nextKey;
                latestSnapshot = null;
                if (switched) {
                    // A new field starts a new session with a fresh word budget.
                    endSessionLocked();
                }
            }
        } catch (Throwable err) {
            logWarningSafely("onFieldChanged failed in learned-fixes tracker", err);
        }
    }

    /** Called when a new Rambler dictation starts; settles the previous span first. */
    public static void onVoiceStart() {
        try {
            if (learningSuppressed) {
                finishTracking();
                return;
            }
            synchronized (LOCK) {
                if (liveTracker != null && liveTracker.isTracking()) {
                    liveTracker.settleNow();
                    if (!liveTracker.isTracking()) {
                        cancelPollLocked();
                    }
                }
            }
        } catch (Throwable err) {
            logWarningSafely("onVoiceStart settle failed in learned-fixes tracker", err);
        }
    }

    /** Called when the keyboard hides; closes the session so the budget resets. */
    public static void onKeyboardHidden() {
        try {
            finishTracking();
            synchronized (LOCK) {
                endSessionLocked();
            }
        } catch (Throwable err) {
            logWarningSafely("onKeyboardHidden failed in learned-fixes tracker", err);
        }
    }

    public static void finishTracking() {
        try {
            synchronized (LOCK) {
                if (liveTracker != null && liveTracker.isTracking()) {
                    liveTracker.finish();
                }
                cancelPollLocked();
                latestSnapshot = null;
            }
        } catch (Throwable err) {
            logWarningSafely("finishTracking failed in learned-fixes tracker", err);
        }
    }

    /** Formats the user-visible confirmation for one or more auto-learned fixes. */
    public static String formatAutoLearnedToast(List<RamblerLearnedFixes.FixRecord> newlyLearned) {
        if (newlyLearned == null || newlyLearned.isEmpty()) {
            return null;
        }
        RamblerLearnedFixes.FixRecord first = newlyLearned.get(0);
        if (newlyLearned.size() == 1) {
            return "Rambler learned: \"" + first.heard + "\" \u2192 \"" + first.meant + "\"";
        }
        return "Rambler learned: \"" + first.heard + "\" \u2192 \"" + first.meant
                + "\" (+" + (newlyLearned.size() - 1) + " more)";
    }

    // ---- Session budget ----

    private static void beginOrContinueSessionLocked(Context context, EditorInfo editorInfo) {
        String key = fieldKeyOf(editorInfo);
        long now = activeClock.elapsedRealtime();
        boolean expired = sessionLastActivityMs > 0L && now - sessionLastActivityMs > SESSION_IDLE_MS;
        if (sessionFieldKey == null || !sessionFieldKey.equals(key) || expired) {
            sessionFieldKey = key;
            sessionPromotedWords = 0;
        }
        sessionLastActivityMs = now;
    }

    private static void endSessionLocked() {
        sessionFieldKey = null;
        sessionLastActivityMs = 0L;
        sessionPromotedWords = 0;
    }

    private static int remainingSessionBudgetLocked() {
        return Math.max(0, SESSION_MAX_WORDS - sessionPromotedWords);
    }

    // ---- Edit handling ----

    private static Tracker ensureTrackerLocked() {
        if (liveTracker != null) {
            return liveTracker;
        }
        TextTarget target = new TextTarget() {
            @Override
            public SurroundingText readSurrounding(int reach) {
                Object ctxObject = activeContextObject == null ? null : activeContextObject.get();
                if (ctxObject != null) {
                    SurroundingText live = readSurroundingFromContextObject(ctxObject, reach);
                    if (live != null) {
                        return live;
                    }
                }
                return latestSnapshot;
            }
        };
        EditListener listener = new EditListener() {
            @Override
            public void onEditSettled(RamblerLearnedFixes.DictationEdit edit) {
                Context context = RamblerFlagRuntime.resolveContext();
                if (context == null) {
                    context = activeAppContext;
                }
                final Context targetContext = context;
                final long capturedGen;
                synchronized (LOCK) {
                    capturedGen = sessionGeneration;
                }
                settledEditExecutor.execute(
                        () -> handleSettledEdit(targetContext, edit, capturedGen));
            }
        };
        liveTracker = new Tracker(target, activeClock, listener);
        return liveTracker;
    }

    private static void handleSettledEdit(RamblerLearnedFixes.DictationEdit edit) {
        Context context = RamblerFlagRuntime.resolveContext();
        if (context == null) {
            context = activeAppContext;
        }
        handleSettledEdit(context, edit);
    }

    /**
     * Applies the learning gates to one settled edit. Package-private so the unit tests can drive
     * the rules without a live Gboard process.
     *
     * @return {@code true} when at least one word was promoted into the voice dictionary
     */
    static boolean handleSettledEdit(
            Context context, RamblerLearnedFixes.DictationEdit edit) {
        final long currentGen;
        synchronized (LOCK) {
            currentGen = sessionGeneration;
        }
        return handleSettledEdit(context, edit, currentGen);
    }

    private static boolean handleSettledEdit(
            Context context, RamblerLearnedFixes.DictationEdit edit, long expectedGeneration) {
        if (context == null || edit == null || !edit.hasPairs()) {
            return false;
        }
        // Gate 1: explicit opt-in, default OFF.
        if (!RamblerEnhancementsSettings.readAutoLearnFixesEnabled(context)) {
            return false;
        }
        // Gate 2: a password/PIN/incognito field was seen or session generation invalidated; never learn from it.
        synchronized (LOCK) {
            if (learningSuppressed || sessionGeneration != expectedGeneration) {
                return false;
            }
            if (isManualIncognitoActive()) {
                return false;
            }
            // Gate 4: per-session budget.
            if (remainingSessionBudgetLocked() <= 0) {
                return false;
            }
        }
        // Gate 3: never grow past the dictionary ceiling.
        if (dictionary.isAtCeiling(context)) {
            return false;
        }

        RamblerLearnedFixes.RecordOutcome outcome =
                RamblerLearnedFixes.recordEdit(context, edit, activeClock.currentTimeMillis());
        if (outcome.newlyLearned.isEmpty()) {
            if (isDebugLoggingEnabled()) {
                Log.d(TAG, "Auto-learn settled pairs=" + edit.pairs.size()
                        + " newlyLearned=0 seeded=false");
            }
            return false;
        }

        List<RamblerLearnedFixes.FixRecord> toSeed;
        int consumedBudget;
        synchronized (LOCK) {
            if (learningSuppressed || sessionGeneration != expectedGeneration) {
                return false;
            }
            int room = remainingSessionBudgetLocked();
            if (room <= 0) {
                return false;
            }
            toSeed = new ArrayList<RamblerLearnedFixes.FixRecord>();
            for (RamblerLearnedFixes.FixRecord fix : outcome.newlyLearned) {
                if (toSeed.size() >= room) {
                    break;
                }
                if (isSeedableWord(fix.meant)) {
                    toSeed.add(fix);
                }
            }
            consumedBudget = toSeed.isEmpty()
                    ? Math.min(room, outcome.newlyLearned.size())
                    : toSeed.size();
            if (consumedBudget <= 0) {
                return false;
            }
            sessionPromotedWords += consumedBudget;
        }

        boolean seeded = toSeed.isEmpty() || seedWords(context, toSeed);
        if (isDebugLoggingEnabled()) {
            Log.d(TAG, "Auto-learn settled pairs=" + edit.pairs.size()
                    + " newlyLearned=" + outcome.newlyLearned.size()
                    + " toSeed=" + toSeed.size()
                    + " seeded=" + seeded);
        }
        if (!seeded) {
            return false;
        }
        List<RamblerLearnedFixes.FixRecord> toastFixes = toSeed.isEmpty()
                ? outcome.newlyLearned
                : toSeed;
        if (RamblerEnhancementsSettings.readAutoLearnToastEnabled(context)) {
            String msg = formatAutoLearnedToast(toastFixes);
            if (msg != null) {
                toastNotifier.showToast(context, msg);
            }
        }
        return true;
    }

    /** Whether a dictated span is currently being followed. Test seam. */
    static boolean isTrackingForTesting() {
        synchronized (LOCK) {
            return liveTracker != null && liveTracker.isTracking();
        }
    }

    private static boolean isSeedableWord(String meant) {
        if (meant == null) {
            return false;
        }
        String trimmed = meant.trim();
        return trimmed.length() >= 2
                && trimmed.length() <= RamblerMuseStatsBridge.MAX_WORD_LENGTH
                && RamblerLearnedFixes.tokenizeWords(trimmed).size() == 1;
    }

    /**
     * Seeds learned words into Gboard's voice dictionary through {@link RamblerMuseStatsBridge},
     * so they appear in the existing dictionary UI and are removed by "Clear all voice dictionary
     * words".
     */
    private static boolean seedWords(Context context, List<RamblerLearnedFixes.FixRecord> fixes) {
        List<String> words = new ArrayList<String>(fixes.size());
        for (RamblerLearnedFixes.FixRecord fix : fixes) {
            String meant = fix.meant == null ? "" : fix.meant.trim();
            if (!words.contains(meant)) {
                words.add(meant);
            }
        }
        if (words.isEmpty()) {
            return false;
        }
        try {
            return dictionary.addWords(context, words);
        } catch (Throwable err) {
            logWarningSafely("Seeding learned words into the voice dictionary failed", err);
            return false;
        }
    }

    private static void schedulePollLocked() {
        cancelPollLocked();
        try {
            Looper mainLooper = Looper.getMainLooper();
            if (mainLooper == null) {
                return;
            }
            if (pollHandler == null) {
                pollHandler = new Handler(mainLooper);
            }
            pollRunnable = new Runnable() {
                @Override
                public void run() {
                    synchronized (LOCK) {
                        if (liveTracker == null || !liveTracker.isTracking()) {
                            pollRunnable = null;
                            return;
                        }
                        boolean debug = isDebugLoggingEnabled();
                        long startNs = debug ? SystemClock.elapsedRealtimeNanos() : 0L;
                        try {
                            liveTracker.observe();
                        } catch (Throwable err) {
                            logWarningSafely("Learned-fixes poll observe failed", err);
                        }
                        if (debug) {
                            long elapsedUs = (SystemClock.elapsedRealtimeNanos() - startNs) / 1000L;
                            Log.d(TAG, "Auto-learn poll observeUs=" + elapsedUs
                                    + " tracking=" + (liveTracker != null && liveTracker.isTracking()));
                        }
                        if (liveTracker != null && liveTracker.isTracking() && pollHandler != null) {
                            pollHandler.postDelayed(this, CHECK_INTERVAL_MS);
                        } else {
                            pollRunnable = null;
                        }
                    }
                }
            };
            pollHandler.postDelayed(pollRunnable, INITIAL_CHECK_DELAY_MS);
        } catch (Throwable ignored) {
            // Headless unit test without an Android main looper.
        }
    }

    private static void cancelPollLocked() {
        if (pollHandler != null && pollRunnable != null) {
            try {
                pollHandler.removeCallbacks(pollRunnable);
            } catch (Throwable ignored) {
                // Ignore teardown errors.
            }
        }
        pollRunnable = null;
    }

    private static String fieldKeyOf(EditorInfo info) {
        if (info == null) {
            return "";
        }
        String pkg = info.packageName == null ? "" : info.packageName;
        int noPersonal = info.imeOptions & EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING;
        return pkg + "#" + info.fieldId + "#" + info.inputType + "#" + noPersonal;
    }

    // ---- Surrounding-text reflection (fail-closed) ----

    private static SurroundingText readAnchorsBeforeCommit(Object contextObject) {
        if (contextObject == null) {
            return null;
        }
        return readSurroundingFromContextObject(contextObject, ANCHOR_LENGTH);
    }

    /**
     * Reads before/after cursor text from Gboard's input-context object using the exact method
     * names resolved at patch time in {@link RamblerDynamicConfig}. Fails closed (returns null) if
     * the active session or {@code contextObject}'s live {@link EditorInfo} is sensitive/incognito,
     * or if any configured symbol is missing, invalid, or collides with {@code toString}.
     */
    static SurroundingText readSurroundingFromContextObject(Object contextObject, int reach) {
        if (contextObject == null || reach <= 0) {
            return null;
        }
        if (learningSuppressed || isManualIncognitoActive()) {
            abortTrackingForSensitiveOrIncognito();
            return null;
        }
        try {
            Class<?> cls = contextObject.getClass();
            Method editorInfoMethod = resolveEditorInfoMethod(cls);
            if (editorInfoMethod != null) {
                EditorInfo liveInfo;
                try {
                    Object res = editorInfoMethod.invoke(contextObject);
                    liveInfo = res instanceof EditorInfo ? (EditorInfo) res : null;
                } catch (Throwable ignored) {
                    liveInfo = null;
                }
                if (RamblerTextPipeline.isSensitiveOrIncognitoField(liveInfo)) {
                    abortTrackingForSensitiveOrIncognito();
                    return null;
                }
            }
            String surrName = RamblerDynamicConfig.PCN_GET_SURROUNDING_METHOD;
            String beforeName = RamblerDynamicConfig.PDX_BEFORE_CURSOR_METHOD;
            String afterName = RamblerDynamicConfig.PDX_AFTER_CURSOR_METHOD;
            if (isBlank(surrName)
                    || isBlank(beforeName)
                    || isBlank(afterName)
                    || beforeName.equals(afterName)
                    || "toString".equals(beforeName)
                    || "toString".equals(afterName)) {
                return null;
            }
            Method surrounding = resolveSurroundingMethod(cls, surrName);
            if (surrounding == null) {
                return null;
            }
            Object window = surrounding.invoke(
                    contextObject, Integer.valueOf(reach), Integer.valueOf(reach), Integer.valueOf(0));
            if (window == null) {
                return null;
            }
            Class<?> windowCls = window.getClass();
            Method beforeMethod;
            Method afterMethod;
            if (windowCls == cachedWindowClass
                    && beforeName.equals(cachedBeforeMethodName)
                    && afterName.equals(cachedAfterMethodName)
                    && cachedBeforeMethod != null
                    && cachedAfterMethod != null) {
                beforeMethod = cachedBeforeMethod;
                afterMethod = cachedAfterMethod;
            } else {
                beforeMethod = findExactZeroArgCharSequenceMethod(windowCls, beforeName);
                afterMethod = findExactZeroArgCharSequenceMethod(windowCls, afterName);
                if (beforeMethod == null || afterMethod == null || beforeMethod.equals(afterMethod)) {
                    return null;
                }
                cachedBeforeMethodName = beforeName;
                cachedAfterMethodName = afterName;
                cachedBeforeMethod = beforeMethod;
                cachedAfterMethod = afterMethod;
                cachedWindowClass = windowCls;
            }
            String beforeText = invokeToString(beforeMethod, window);
            String afterText = invokeToString(afterMethod, window);
            if (isDebugLoggingEnabled()) {
                Log.d(TAG, "Auto-learn surrounding "
                        + cls.getSimpleName() + "." + surrName
                        + "->" + windowCls.getSimpleName() + "." + beforeName + "/" + afterName
                        + " beforeLen=" + (beforeText == null ? -1 : beforeText.length())
                        + " afterLen=" + (afterText == null ? -1 : afterText.length()));
            }
            if (beforeText == null && afterText == null) {
                return null;
            }
            return new SurroundingText(beforeText, afterText);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static void abortTrackingForSensitiveOrIncognito() {
        synchronized (LOCK) {
            learningSuppressed = true;
            sessionGeneration++;
            liveTracker = null;
            cancelPollLocked();
            activeContextObject = null;
            latestSnapshot = null;
            endSessionLocked();
        }
        finishTracking();
    }

    private static Method resolveEditorInfoMethod(Class<?> cls) {
        if (cls == null) {
            return null;
        }
        String preferred = RamblerDynamicConfig.PCN_GET_EDITOR_INFO_METHOD;
        String key = preferred == null ? "" : preferred;
        CachedEditorInfoLookup cached = cachedEditorInfoLookup;
        if (cached != null && cached.pcnClass == cls && key.equals(cached.methodName)) {
            return cached.method;
        }
        Method found = null;
        if (!isBlank(preferred)) {
            try {
                Method m = cls.getMethod(preferred);
                if (!Modifier.isStatic(m.getModifiers())
                        && m.getParameterTypes().length == 0
                        && m.getReturnType() == EditorInfo.class) {
                    m.setAccessible(true);
                    found = m;
                }
            } catch (Throwable ignored) {
                // Fall through to signature scan.
            }
        }
        if (found == null) {
            try {
                for (Method m : cls.getMethods()) {
                    if (!Modifier.isStatic(m.getModifiers())
                            && m.getParameterTypes().length == 0
                            && m.getReturnType() == EditorInfo.class) {
                        m.setAccessible(true);
                        found = m;
                        break;
                    }
                }
            } catch (Throwable ignored) {
                found = null;
            }
        }
        cachedEditorInfoLookup = new CachedEditorInfoLookup(cls, key, found);
        return found;
    }

    private static Method resolveSurroundingMethod(Class<?> cls, String methodName) {
        if (cls == null || isBlank(methodName)) {
            return null;
        }
        if (cls == cachedSurroundingPcnClass
                && methodName.equals(cachedSurroundingMethodName)
                && cachedSurroundingMethod != null) {
            return cachedSurroundingMethod;
        }
        try {
            Method m = cls.getMethod(methodName, int.class, int.class, int.class);
            if (Modifier.isStatic(m.getModifiers())) {
                return null;
            }
            Class<?> ret = m.getReturnType();
            if (ret.isPrimitive() || ret == Object.class || ret == void.class) {
                return null;
            }
            m.setAccessible(true);
            cachedSurroundingMethodName = methodName;
            cachedSurroundingMethod = m;
            cachedSurroundingPcnClass = cls;
            return m;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Method findExactZeroArgCharSequenceMethod(Class<?> cls, String methodName) {
        if (cls == null || isBlank(methodName) || "toString".equals(methodName)) {
            return null;
        }
        try {
            Method m = cls.getMethod(methodName);
            if (Modifier.isStatic(m.getModifiers())
                    || m.getParameterTypes().length != 0
                    || !CharSequence.class.isAssignableFrom(m.getReturnType())) {
                return null;
            }
            m.setAccessible(true);
            return m;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private static boolean isDebugLoggingEnabled() {
        try {
            return Log.isLoggable(TAG, Log.DEBUG);
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static String invokeToString(Method method, Object target) {
        try {
            Object value = method.invoke(target);
            return value == null ? null : value.toString();
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static void logWarningSafely(String message, Throwable throwable) {
        try {
            Log.w(TAG, message, throwable);
        } catch (Throwable ignored) {
            // Never propagate logging errors.
        }
    }
}
