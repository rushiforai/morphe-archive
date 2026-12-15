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
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Runtime bridge and safety gates for automatic "learn from my fixes".
 * Enforces opt-in, sensitive/incognito guard, dictionary ceiling, per-session budget, and two-hit rule.
 */
public final class RamblerLearnedFixesTracker {
    private static final String TAG = "RamblerEnhancements";
    private static volatile Handler cachedToastMainHandler;

    public static final long EDIT_WINDOW_MS = 60_000L;
    public static final long REDICTATION_WINDOW_MS = 20_000L;
    public static final int ANCHOR_LENGTH = 32;
    public static final long CHECK_INTERVAL_MS = 10_000L;
    public static final long INITIAL_CHECK_DELAY_MS = 1_500L;
    public static final int SESSION_MAX_WORDS = 5;
    public static final long SESSION_IDLE_MS = 10 * 60_000L;

    public static final class SurroundingText {
        public final String before, after;

        public SurroundingText(String before, String after) {
            this.before = before;
            this.after = after;
        }
    }

    public interface TextTarget {
        SurroundingText readSurrounding(int reach);
    }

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

    public interface Dictionary {
        boolean isAtCeiling(Context context);
        boolean addWords(Context context, List<String> words);
    }

    private static final Clock SYSTEM_CLOCK = new Clock() {
        @Override public long elapsedRealtime() { return SystemClock.elapsedRealtime(); }
        @Override public long currentTimeMillis() { return System.currentTimeMillis(); }
    };

    private static final ToastNotifier SYSTEM_TOAST = (context, message) -> {
        if (context == null || message == null || message.isEmpty()) return;
        final Context app = context.getApplicationContext() != null ? context.getApplicationContext() : context;
        try {
            postMainToast(() -> {
                try {
                    Toast.makeText(app, message, Toast.LENGTH_SHORT).show();
                } catch (Throwable err) {
                    logWarningSafely("Failed to show auto-learned fix toast", err);
                }
            });
        } catch (Throwable err) {
            logWarningSafely("Failed to post auto-learned toast", err);
        }
    };

    private static final Dictionary BRIDGE_DICTIONARY = new Dictionary() {
        @Override public boolean isAtCeiling(Context ctx) { return RamblerMuseStatsBridge.isAtCeiling(ctx); }
        @Override public boolean addWords(Context ctx, List<String> words) { return RamblerMuseStatsBridge.addWords(ctx, words); }
    };

    private static final class CachedMethodLookup {
        final Class<?> owner;
        final String methodName;
        final Method method;

        CachedMethodLookup(Class<?> owner, String methodName, Method method) {
            this.owner = owner;
            this.methodName = methodName;
            this.method = method;
        }
    }

    private static final class CachedWindowLookup {
        final Class<?> windowClass;
        final String beforeName, afterName;
        final Method beforeMethod, afterMethod;

        CachedWindowLookup(Class<?> windowClass, String beforeName, String afterName,
                Method beforeMethod, Method afterMethod) {
            this.windowClass = windowClass;
            this.beforeName = beforeName;
            this.afterName = afterName;
            this.beforeMethod = beforeMethod;
            this.afterMethod = afterMethod;
        }
    }

    private static final Object LOCK = new Object();
    private static final ExecutorService LEARN_EXECUTOR = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "rambler-auto-learn");
        t.setDaemon(true);
        return t;
    });

    private static volatile Clock activeClock = SYSTEM_CLOCK;
    private static volatile ToastNotifier toastNotifier = SYSTEM_TOAST;
    private static volatile Dictionary dictionary = BRIDGE_DICTIONARY;
    private static volatile Executor settledEditExecutor = LEARN_EXECUTOR;

    private static volatile Context activeAppContext;
    private static volatile WeakReference<Object> activeContextObject;
    private static volatile SurroundingText latestSnapshot;
    private static volatile String activeFieldKey;
    private static Tracker liveTracker;
    private static Handler pollHandler;
    private static Runnable pollRunnable;

    private static volatile CachedMethodLookup cachedSurroundingLookup;
    private static volatile CachedWindowLookup cachedWindowLookup;
    private static volatile CachedMethodLookup cachedEditorInfoLookup;
    private static volatile Boolean manualIncognitoOverrideForTesting;

    private static String sessionFieldKey;
    private static long sessionLastActivityMs;
    private static int sessionPromotedWords;
    private static long sessionGeneration;
    private static volatile boolean learningSuppressed;

    private RamblerLearnedFixesTracker() {
    }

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

    // ---- Testing seams ----

    static void setClockForTesting(Clock clock) {
        synchronized (LOCK) {
            activeClock = clock == null ? SYSTEM_CLOCK : clock;
            liveTracker = null;
        }
    }

    static void setToastNotifierForTesting(ToastNotifier notifier) {
        toastNotifier = notifier == null ? SYSTEM_TOAST : notifier;
    }

    static void setDictionaryForTesting(Dictionary seam) {
        dictionary = seam == null ? BRIDGE_DICTIONARY : seam;
        settledEditExecutor = seam != null ? Runnable::run : LEARN_EXECUTOR;
    }

    static void setSettledEditExecutorForTesting(Executor executor) {
        settledEditExecutor = executor == null ? LEARN_EXECUTOR : executor;
    }

    static void setManualIncognitoOverrideForTesting(Boolean override) {
        manualIncognitoOverrideForTesting = override;
    }

    private static boolean isManualIncognitoActive() {
        Boolean override = manualIncognitoOverrideForTesting;
        return override != null ? override : RamblerTextPipeline.isManualIncognitoActive();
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
            cachedSurroundingLookup = null;
            cachedWindowLookup = null;
            cachedEditorInfoLookup = null;
            manualIncognitoOverrideForTesting = null;
            activeClock = SYSTEM_CLOCK;
            toastNotifier = SYSTEM_TOAST;
            dictionary = BRIDGE_DICTIONARY;
            endSessionLocked();
            sessionGeneration = 0L;
            learningSuppressed = false;
        }
    }

    static void observeOnceForTesting() {
        synchronized (LOCK) {
            if (liveTracker != null && liveTracker.isTracking()) liveTracker.observe();
        }
    }

    static boolean isTrackingForTesting() {
        synchronized (LOCK) {
            return liveTracker != null && liveTracker.isTracking();
        }
    }

    // ---- Pure state machine ----

    public static final class Tracker {
        private static final class Tracked {
            final String heard, inserted, anchorBefore, anchorAfter;
            final long insertedAt;
            String latest;
            boolean located, cleared, byPerson, undone;
            Long emptiedAt;

            Tracked(String heard, String inserted, String anchorBefore, String anchorAfter, long insertedAt) {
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
        private Tracked tracked, removed;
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
            if (previous != null) settle(previous, clock.elapsedRealtime());
            long at = clock.elapsedRealtime();
            int words = RamblerLearnedFixes.tokenizeWords(insertedText).size();
            if (words == 0 || words > RamblerLearnedFixes.MAX_WORDS) return;
            if (removed != null) {
                Tracked pending = removed;
                long pendingAt = removedAt;
                removed = null;
                removedAt = 0L;
                if (at - pendingAt <= REDICTATION_WINDOW_MS) {
                    RamblerLearnedFixes.DictationEdit edit = RamblerLearnedFixes.classifyRedictation(
                            pending.heard, pending.inserted, insertedText);
                    if (edit != null && edit.hasPairs()) listener.onEditSettled(edit);
                }
            }
            String sb = before == null ? "" : before, sa = after == null ? "" : after;
            String anchorBefore = sb.length() > ANCHOR_LENGTH ? sb.substring(sb.length() - ANCHOR_LENGTH) : sb;
            String anchorAfter = sa.length() > ANCHOR_LENGTH ? sa.substring(0, ANCHOR_LENGTH) : sa;
            tracked = new Tracked(heard, insertedText, anchorBefore, anchorAfter, at);
        }

        public void observe() {
            long at = clock.elapsedRealtime();
            if (removed != null && at - removedAt > REDICTATION_WINDOW_MS) {
                removed = null;
                removedAt = 0L;
            }
            Tracked current = tracked;
            if (current == null) return;
            if ((current.emptiedAt == null && at - current.insertedAt >= EDIT_WINDOW_MS)
                    || !update(current)
                    || current.cleared
                    || (current.emptiedAt != null && at - current.emptiedAt > REDICTATION_WINDOW_MS)) {
                tracked = null;
                settle(current, at);
            }
        }

        public void settleNow() {
            Tracked current = tracked;
            if (current == null) return;
            tracked = null;
            long at = clock.elapsedRealtime();
            if (update(current)) settle(current, at);
        }

        public void finish() {
            Tracked current = tracked;
            tracked = null;
            if (current != null) settle(current, clock.elapsedRealtime());
            removed = null;
            removedAt = 0L;
        }

        public void keyboardRemoved() {
            if (tracked != null) tracked.byPerson = true;
        }

        public void sent() {
            Tracked current = tracked;
            tracked = null;
            removed = null;
            removedAt = 0L;
            if (current == null || !current.located) return;
            if (!RamblerLearnedFixes.tokenizeWords(current.latest).isEmpty()) {
                RamblerLearnedFixes.DictationEdit edit = RamblerLearnedFixes.classifyEdit(
                        current.heard, current.inserted, current.latest, current.undone);
                if (edit != null && edit.hasPairs()) listener.onEditSettled(edit);
            }
        }

        private boolean update(Tracked current) {
            boolean expired = clock.elapsedRealtime() - current.insertedAt >= EDIT_WINDOW_MS;
            if (expired && current.emptiedAt == null) return true;
            int reach = current.inserted.length() + ANCHOR_LENGTH + 200;
            SurroundingText surrounding = target.readSurrounding(reach);
            if (surrounding == null || (surrounding.before == null && surrounding.after == null)) {
                return !current.located;
            }
            String curBefore = surrounding.before == null ? "" : surrounding.before;
            String curAfter = surrounding.after == null ? "" : surrounding.after;
            boolean startEdge = surrounding.before != null && curBefore.length() < reach;
            boolean endEdge = surrounding.after != null && curAfter.length() < reach;
            if (curBefore.isEmpty() && curAfter.isEmpty()) {
                if (!current.located) return true;
                if (current.emptiedAt == null) current.emptiedAt = clock.elapsedRealtime();
                current.cleared = !current.undone && !current.byPerson;
                if (!current.cleared) current.latest = "";
                return true;
            }
            String text = curBefore + curAfter;
            List<Integer> starts;
            if (!current.anchorBefore.isEmpty()) {
                List<Integer> occ = occurrences(text, current.anchorBefore);
                starts = new ArrayList<>(occ.size());
                int anchorLen = current.anchorBefore.length();
                for (int idx : occ) starts.add(idx + anchorLen);
            } else {
                starts = startEdge ? Collections.singletonList(0) : Collections.emptyList();
            }
            List<Integer> ends = !current.anchorAfter.isEmpty()
                    ? occurrences(text, current.anchorAfter)
                    : (endEdge ? Collections.singletonList(text.length()) : Collections.emptyList());

            int bestStart = -1, bestEnd = -1, bestMiss = Integer.MAX_VALUE;
            for (int start : starts) {
                int targetEnd = start + current.latest.length();
                int found = Collections.binarySearch(ends, targetEnd);
                int at = found >= 0 ? found : (-found - 1);
                for (int idx = Math.max(0, at - 2), hi = Math.min(ends.size() - 1, at + 2); idx <= hi; idx++) {
                    int end = ends.get(idx);
                    if (end < start) continue;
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
            if (!RamblerLearnedFixes.tokenizeWords(span).isEmpty()) {
                if (expired) return true;
                current.latest = span;
                current.located = true;
                current.emptiedAt = null;
                current.cleared = false;
                current.byPerson = false;
                current.undone = false;
            } else if (current.located) {
                current.latest = span;
                if (current.emptiedAt == null) current.emptiedAt = clock.elapsedRealtime();
            }
            return true;
        }

        private void settle(Tracked current, long at) {
            if (!current.located) return;
            if (!RamblerLearnedFixes.tokenizeWords(current.latest).isEmpty()) {
                RamblerLearnedFixes.DictationEdit edit = RamblerLearnedFixes.classifyEdit(
                        current.heard, current.inserted, current.latest, current.undone);
                if (edit != null && edit.hasPairs()) listener.onEditSettled(edit);
                return;
            }
            if (current.cleared) return;
            long emptiedAt = current.emptiedAt != null ? current.emptiedAt : at;
            if (at - emptiedAt <= REDICTATION_WINDOW_MS) {
                removed = current;
                removedAt = emptiedAt;
            }
        }

        private static List<Integer> occurrences(String text, String anchor) {
            List<Integer> starts = new ArrayList<>();
            for (int from = 0, at; (at = text.indexOf(anchor, from)) >= 0; from = at + 1) {
                starts.add(at);
            }
            return starts;
        }
    }

    // ---- Live entry points ----

    public static void onDictationCommitted(
            Context context, Object contextObject, EditorInfo editorInfo,
            String heardBeforeFixes, String committedText) {
        if (context == null) return;
        try {
            Context app = context.getApplicationContext();
            activeAppContext = app != null ? app : context;
            if (!RamblerEnhancementsSettings.readAutoLearnFixesEnabled(context)) return;
            if (isManualIncognitoActive() || RamblerTextPipeline.isSensitiveOrIncognitoField(editorInfo)) {
                synchronized (LOCK) {
                    suppressLearningLocked();
                }
                return;
            }
            synchronized (LOCK) {
                learningSuppressed = false;
                if (committedText == null || committedText.isEmpty()) return;
                beginOrContinueSessionLocked(editorInfo);
                activeContextObject = contextObject == null ? null : new WeakReference<>(contextObject);
                latestSnapshot = null;
                Tracker tracker = ensureTrackerLocked();
                SurroundingText anchors = contextObject == null ? null
                        : readSurroundingFromContextObject(contextObject, ANCHOR_LENGTH);
                tracker.inserted(heardBeforeFixes == null ? "" : heardBeforeFixes, committedText,
                        anchors == null ? "" : anchors.before, anchors == null ? "" : anchors.after);
                if (tracker.isTracking()) schedulePollLocked();
                else cancelPollLocked();
            }
        } catch (Throwable err) {
            logWarningSafely("onDictationCommitted failed in learned-fixes tracker", err);
        }
    }

    public static void onFieldChanged(Context context, EditorInfo editorInfo) {
        try {
            boolean sensitive = isManualIncognitoActive()
                    || RamblerTextPipeline.isSensitiveOrIncognitoField(editorInfo);
            if (!sensitive && context != null && !RamblerEnhancementsSettings.readAutoLearnFixesEnabled(context)) {
                return;
            }
            String nextKey = fieldKeyOf(editorInfo);
            synchronized (LOCK) {
                if (sensitive) {
                    suppressLearningLocked();
                    activeFieldKey = nextKey;
                    return;
                }
                boolean switched = activeFieldKey != null && !activeFieldKey.equals(nextKey);
                if (switched && liveTracker != null && liveTracker.isTracking()) {
                    liveTracker.finish();
                    cancelPollLocked();
                }
                activeFieldKey = nextKey;
                latestSnapshot = null;
                if (switched) endSessionLocked();
            }
        } catch (Throwable err) {
            logWarningSafely("onFieldChanged failed in learned-fixes tracker", err);
        }
    }

    public static void onVoiceStart() {
        try {
            if (learningSuppressed) {
                finishTracking();
                return;
            }
            synchronized (LOCK) {
                if (liveTracker != null && liveTracker.isTracking()) {
                    liveTracker.settleNow();
                    if (!liveTracker.isTracking()) cancelPollLocked();
                }
            }
        } catch (Throwable err) {
            logWarningSafely("onVoiceStart settle failed in learned-fixes tracker", err);
        }
    }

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
                if (liveTracker != null && liveTracker.isTracking()) liveTracker.finish();
                cancelPollLocked();
                latestSnapshot = null;
            }
        } catch (Throwable err) {
            logWarningSafely("finishTracking failed in learned-fixes tracker", err);
        }
    }

    public static String formatAutoLearnedToast(List<RamblerLearnedFixes.FixRecord> newlyLearned) {
        if (newlyLearned == null || newlyLearned.isEmpty()) return null;
        RamblerLearnedFixes.FixRecord first = newlyLearned.get(0);
        String base = "Rambler learned: \"" + first.heard + "\" \u2192 \"" + first.meant + "\"";
        return newlyLearned.size() == 1 ? base : base + " (+" + (newlyLearned.size() - 1) + " more)";
    }

    // ---- Session budget & edit handling ----

    private static void suppressLearningLocked() {
        learningSuppressed = true;
        sessionGeneration++;
        liveTracker = null;
        cancelPollLocked();
        activeContextObject = null;
        latestSnapshot = null;
        endSessionLocked();
    }

    private static void beginOrContinueSessionLocked(EditorInfo editorInfo) {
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

    private static Tracker ensureTrackerLocked() {
        if (liveTracker != null) return liveTracker;
        TextTarget target = reach -> {
            Object ctxObj = activeContextObject == null ? null : activeContextObject.get();
            if (ctxObj != null) {
                SurroundingText live = readSurroundingFromContextObject(ctxObj, reach);
                if (live != null) return live;
            }
            return latestSnapshot;
        };
        EditListener listener = edit -> {
            Context ctx = RamblerFlagRuntime.resolveContext();
            final Context targetContext = ctx != null ? ctx : activeAppContext;
            final long capturedGen;
            synchronized (LOCK) {
                capturedGen = sessionGeneration;
            }
            settledEditExecutor.execute(() -> handleSettledEdit(targetContext, edit, capturedGen));
        };
        liveTracker = new Tracker(target, activeClock, listener);
        return liveTracker;
    }

    static boolean handleSettledEdit(Context context, RamblerLearnedFixes.DictationEdit edit) {
        final long currentGen;
        synchronized (LOCK) {
            currentGen = sessionGeneration;
        }
        return handleSettledEdit(context, edit, currentGen);
    }

    private static boolean handleSettledEdit(
            Context context, RamblerLearnedFixes.DictationEdit edit, long expectedGeneration) {
        if (context == null || edit == null || !edit.hasPairs()
                || !RamblerEnhancementsSettings.readAutoLearnFixesEnabled(context)) {
            return false;
        }
        synchronized (LOCK) {
            if (learningSuppressed || sessionGeneration != expectedGeneration
                    || isManualIncognitoActive() || remainingSessionBudgetLocked() <= 0) {
                return false;
            }
        }
        if (dictionary.isAtCeiling(context)) return false;

        RamblerLearnedFixes.RecordOutcome outcome =
                RamblerLearnedFixes.recordEdit(context, edit, activeClock.currentTimeMillis());
        if (outcome.newlyLearned.isEmpty()) {
            if (isDebugLoggingEnabled()) {
                Log.d(TAG, "Auto-learn settled pairs=" + edit.pairs.size() + " newlyLearned=0 seeded=false");
            }
            return false;
        }

        List<RamblerLearnedFixes.FixRecord> toSeed;
        synchronized (LOCK) {
            if (learningSuppressed || sessionGeneration != expectedGeneration) return false;
            int room = remainingSessionBudgetLocked();
            if (room <= 0) return false;
            toSeed = new ArrayList<>();
            for (RamblerLearnedFixes.FixRecord fix : outcome.newlyLearned) {
                if (toSeed.size() >= room) break;
                if (isSeedableWord(fix.meant)) toSeed.add(fix);
            }
            int consumed = toSeed.isEmpty() ? Math.min(room, outcome.newlyLearned.size()) : toSeed.size();
            if (consumed <= 0) return false;
            sessionPromotedWords += consumed;
        }

        boolean seeded = toSeed.isEmpty() || seedWords(context, toSeed);
        if (isDebugLoggingEnabled()) {
            Log.d(TAG, "Auto-learn settled pairs=" + edit.pairs.size()
                    + " newlyLearned=" + outcome.newlyLearned.size()
                    + " toSeed=" + toSeed.size() + " seeded=" + seeded);
        }
        if (!seeded) return false;
        if (RamblerEnhancementsSettings.readAutoLearnToastEnabled(context)) {
            String msg = formatAutoLearnedToast(toSeed.isEmpty() ? outcome.newlyLearned : toSeed);
            if (msg != null) toastNotifier.showToast(context, msg);
        }
        return true;
    }

    private static boolean isSeedableWord(String meant) {
        if (meant == null) return false;
        String trimmed = meant.trim();
        return trimmed.length() >= 2 && trimmed.length() <= RamblerMuseStatsBridge.MAX_WORD_LENGTH
                && RamblerLearnedFixes.tokenizeWords(trimmed).size() == 1;
    }

    private static boolean seedWords(Context context, List<RamblerLearnedFixes.FixRecord> fixes) {
        List<String> words = new ArrayList<>(fixes.size());
        for (RamblerLearnedFixes.FixRecord fix : fixes) {
            String meant = fix.meant == null ? "" : fix.meant.trim();
            if (!words.contains(meant)) words.add(meant);
        }
        if (words.isEmpty()) return false;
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
            if (mainLooper == null) return;
            if (pollHandler == null) pollHandler = new Handler(mainLooper);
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
                            Log.d(TAG, "Auto-learn poll observeUs="
                                    + ((SystemClock.elapsedRealtimeNanos() - startNs) / 1000L)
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
        }
    }

    private static void cancelPollLocked() {
        if (pollHandler != null && pollRunnable != null) {
            try {
                pollHandler.removeCallbacks(pollRunnable);
            } catch (Throwable ignored) {
            }
        }
        pollRunnable = null;
    }

    private static String fieldKeyOf(EditorInfo info) {
        if (info == null) return "";
        String pkg = info.packageName == null ? "" : info.packageName;
        return pkg + "#" + info.fieldId + "#" + info.inputType + "#"
                + (info.imeOptions & EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING);
    }

    // ---- Surrounding-text reflection (fail-closed) ----

    static SurroundingText readSurroundingFromContextObject(Object contextObject, int reach) {
        if (contextObject == null || reach <= 0) return null;
        if (learningSuppressed || isManualIncognitoActive()) {
            abortTrackingForSensitiveOrIncognito();
            return null;
        }
        try {
            Class<?> cls = contextObject.getClass();
            Method editorInfoMethod = resolveEditorInfoMethod(cls);
            if (editorInfoMethod != null) {
                EditorInfo liveInfo = null;
                try {
                    if (editorInfoMethod.invoke(contextObject) instanceof EditorInfo info) liveInfo = info;
                } catch (Throwable ignored) {
                }
                if (RamblerTextPipeline.isSensitiveOrIncognitoField(liveInfo)) {
                    abortTrackingForSensitiveOrIncognito();
                    return null;
                }
            }
            String surrName = RamblerDynamicConfig.PCN_GET_SURROUNDING_METHOD;
            String beforeName = RamblerDynamicConfig.PDX_BEFORE_CURSOR_METHOD;
            String afterName = RamblerDynamicConfig.PDX_AFTER_CURSOR_METHOD;
            if (isBlank(surrName) || isBlank(beforeName) || isBlank(afterName)
                    || beforeName.equals(afterName)
                    || "toString".equals(beforeName) || "toString".equals(afterName)) {
                return null;
            }
            Method surrounding = resolveSurroundingMethod(cls, surrName);
            if (surrounding == null) return null;
            Object window = surrounding.invoke(contextObject, reach, reach, 0);
            if (window == null) return null;

            Class<?> windowCls = window.getClass();
            CachedWindowLookup win = cachedWindowLookup;
            if (win == null || win.windowClass != windowCls
                    || !beforeName.equals(win.beforeName) || !afterName.equals(win.afterName)) {
                Method bm = findExactZeroArgCharSequenceMethod(windowCls, beforeName);
                Method am = findExactZeroArgCharSequenceMethod(windowCls, afterName);
                if (bm == null || am == null || bm.equals(am)) return null;
                win = new CachedWindowLookup(windowCls, beforeName, afterName, bm, am);
                cachedWindowLookup = win;
            }
            String beforeText = invokeToString(win.beforeMethod, window);
            String afterText = invokeToString(win.afterMethod, window);
            if (isDebugLoggingEnabled()) {
                Log.d(TAG, "Auto-learn surrounding " + cls.getSimpleName() + "." + surrName
                        + "->" + windowCls.getSimpleName() + "." + beforeName + "/" + afterName
                        + " beforeLen=" + (beforeText == null ? -1 : beforeText.length())
                        + " afterLen=" + (afterText == null ? -1 : afterText.length()));
            }
            return (beforeText == null && afterText == null) ? null : new SurroundingText(beforeText, afterText);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static void abortTrackingForSensitiveOrIncognito() {
        synchronized (LOCK) {
            suppressLearningLocked();
        }
        finishTracking();
    }

    private static Method resolveEditorInfoMethod(Class<?> cls) {
        if (cls == null) return null;
        String preferred = RamblerDynamicConfig.PCN_GET_EDITOR_INFO_METHOD;
        String key = preferred == null ? "" : preferred;
        CachedMethodLookup cached = cachedEditorInfoLookup;
        if (cached != null && cached.owner == cls && key.equals(cached.methodName)) return cached.method;
        Method found = null;
        if (!isBlank(preferred)) {
            try {
                Method m = cls.getMethod(preferred);
                if (!Modifier.isStatic(m.getModifiers()) && m.getParameterTypes().length == 0
                        && m.getReturnType() == EditorInfo.class) {
                    m.setAccessible(true);
                    found = m;
                }
            } catch (Throwable ignored) {
            }
        }
        if (found == null) {
            try {
                for (Method m : cls.getMethods()) {
                    if (!Modifier.isStatic(m.getModifiers()) && m.getParameterTypes().length == 0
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
        cachedEditorInfoLookup = new CachedMethodLookup(cls, key, found);
        return found;
    }

    private static Method resolveSurroundingMethod(Class<?> cls, String methodName) {
        if (cls == null || isBlank(methodName)) return null;
        CachedMethodLookup cached = cachedSurroundingLookup;
        if (cached != null && cached.owner == cls && methodName.equals(cached.methodName) && cached.method != null) {
            return cached.method;
        }
        try {
            Method m = cls.getMethod(methodName, int.class, int.class, int.class);
            Class<?> ret = m.getReturnType();
            if (Modifier.isStatic(m.getModifiers()) || ret.isPrimitive() || ret == Object.class || ret == void.class) {
                return null;
            }
            m.setAccessible(true);
            cachedSurroundingLookup = new CachedMethodLookup(cls, methodName, m);
            return m;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Method findExactZeroArgCharSequenceMethod(Class<?> cls, String methodName) {
        if (cls == null || isBlank(methodName) || "toString".equals(methodName)) return null;
        try {
            Method m = cls.getMethod(methodName);
            if (Modifier.isStatic(m.getModifiers()) || m.getParameterTypes().length != 0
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
        }
    }
}
