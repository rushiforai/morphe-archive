package dev.abotmaker.ramblerenhancements;

import static dev.abotmaker.ramblerenhancements.RamblerEnhancementsSettings.*;

import android.content.Context;
import android.os.*;
import android.view.inputmethod.EditorInfo;
import android.widget.Toast;
import java.lang.ref.WeakReference;
import java.lang.reflect.*;
import java.util.*;
import java.util.concurrent.*;

/** Runtime bridge and safety gates for automatic "learn from my fixes". */
public final class RamblerLearnedFixesTracker {
    public static final long EDIT_WINDOW_MS = 60_000L, REDICTATION_WINDOW_MS = 20_000L,
            CHECK_INTERVAL_MS = 10_000L, INITIAL_CHECK_DELAY_MS = 1_500L, SESSION_IDLE_MS = 10 * 60_000L;
    public static final int ANCHOR_LENGTH = 32, SESSION_MAX_WORDS = 5;

    public static final class SurroundingText {
        public final String before, after;
        public SurroundingText(String before, String after) { this.before = before; this.after = after; }
    }

    public interface TextTarget { SurroundingText readSurrounding(int reach); }
    public interface Clock { long elapsedRealtime(); long currentTimeMillis(); }
    public interface EditListener { void onEditSettled(RamblerLearnedFixes.DictationEdit edit); }
    public interface ToastNotifier { void showToast(Context context, String message); }
    public interface Dictionary { boolean isAtCeiling(Context context); boolean addWords(Context context, List<String> words); }

    private static final Clock SYSTEM_CLOCK = new Clock() {
        @Override public long elapsedRealtime() { return SystemClock.elapsedRealtime(); }
        @Override public long currentTimeMillis() { return System.currentTimeMillis(); }
    };
    private static final ToastNotifier SYSTEM_TOAST = (context, message) -> {
        if (context == null || message == null || message.isEmpty()) return;
        Context app = context.getApplicationContext() != null ? context.getApplicationContext() : context;
        Runnable show = () -> { try { Toast.makeText(app, message, Toast.LENGTH_SHORT).show(); } catch (Throwable err) { warn("Failed to show auto-learned fix toast", err); } };
        try { if (Looper.myLooper() == Looper.getMainLooper()) show.run(); else postMain(show); } catch (Throwable err) { warn("Failed to post auto-learned toast", err); }
    };
    private static final Dictionary BRIDGE_DICTIONARY = new Dictionary() {
        @Override public boolean isAtCeiling(Context ctx) { return RamblerMuseStatsBridge.isAtCeiling(ctx); }
        @Override public boolean addWords(Context ctx, List<String> words) { return RamblerMuseStatsBridge.addWords(ctx, words); }
    };

    private static final class CachedWindowLookup {
        final Class<?> windowClass; final String beforeName, afterName; final Method beforeMethod, afterMethod;
        CachedWindowLookup(Class<?> cls, String bn, String an, Method bm, Method am) { windowClass = cls; beforeName = bn; afterName = an; beforeMethod = bm; afterMethod = am; }
    }

    private static final Object LOCK = new Object();
    private static final ExecutorService LEARN_EXECUTOR = Executors.newSingleThreadExecutor(r -> { Thread t = new Thread(r, "rambler-auto-learn"); t.setDaemon(true); return t; });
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
    private static volatile CachedWindowLookup cachedWindowLookup;
    private static volatile Class<?> cachedEditorInfoOwner;
    private static volatile String cachedEditorInfoKey;
    private static volatile Method cachedEditorInfoMethod;
    private static volatile Boolean manualIncognitoOverrideForTesting;
    private static String sessionFieldKey;
    private static long sessionLastActivityMs, sessionGeneration;
    private static int sessionPromotedWords;
    private static volatile boolean learningSuppressed;

    private RamblerLearnedFixesTracker() {}
    static void setClockForTesting(Clock clock) { synchronized (LOCK) { activeClock = clock == null ? SYSTEM_CLOCK : clock; liveTracker = null; } }
    static void setToastNotifierForTesting(ToastNotifier notifier) { toastNotifier = notifier == null ? SYSTEM_TOAST : notifier; }
    static void setDictionaryForTesting(Dictionary seam) { dictionary = seam == null ? BRIDGE_DICTIONARY : seam; settledEditExecutor = seam != null ? Runnable::run : LEARN_EXECUTOR; }
    static void setSettledEditExecutorForTesting(Executor executor) { settledEditExecutor = executor == null ? LEARN_EXECUTOR : executor; }
    static void setManualIncognitoOverrideForTesting(Boolean override) { manualIncognitoOverrideForTesting = override; }
    private static boolean isManualIncognitoActive() { Boolean o = manualIncognitoOverrideForTesting; return o != null ? o : RamblerTextPipeline.isManualIncognitoActive(); }
    static int sessionPromotedWordsForTesting() { synchronized (LOCK) { return sessionPromotedWords; } }
    static void observeOnceForTesting() { synchronized (LOCK) { if (liveTracker != null && liveTracker.isTracking()) liveTracker.observe(); } }
    static boolean isTrackingForTesting() { synchronized (LOCK) { return liveTracker != null && liveTracker.isTracking(); } }

    static void clearForTesting() {
        synchronized (LOCK) {
            cancelPollLocked(); settledEditExecutor = LEARN_EXECUTOR;
            liveTracker = null; activeAppContext = null; activeContextObject = null; latestSnapshot = null; activeFieldKey = null;
            cachedWindowLookup = null; cachedEditorInfoOwner = null; cachedEditorInfoKey = null; cachedEditorInfoMethod = null;
            manualIncognitoOverrideForTesting = null; activeClock = SYSTEM_CLOCK; toastNotifier = SYSTEM_TOAST; dictionary = BRIDGE_DICTIONARY;
            endSessionLocked(); sessionGeneration = 0L; learningSuppressed = false;
        }
    }

    public static final class Tracker {
        private static final class Tracked {
            final String heard, inserted, anchorBefore, anchorAfter; final long insertedAt;
            String latest; boolean located, cleared, byPerson, undone; Long emptiedAt;
            Tracked(String h, String i, String ab, String aa, long at) { heard = h; inserted = i; anchorBefore = ab; anchorAfter = aa; insertedAt = at; latest = i; }
        }
        private final TextTarget target; private final Clock clock; private final EditListener listener;
        private Tracked tracked, removed; private long removedAt;
        public Tracker(TextTarget t, Clock c, EditListener l) { target = t; clock = c; listener = l; }
        public boolean isTracking() { return tracked != null || removed != null; }

        public void inserted(String heard, String insertedText, String before, String after) {
            Tracked prev = tracked; tracked = null;
            if (prev != null) settle(prev, clock.elapsedRealtime());
            long at = clock.elapsedRealtime();
            int words = RamblerLearnedFixes.tokenizeWords(insertedText).size();
            if (words == 0 || words > RamblerLearnedFixes.MAX_WORDS) return;
            if (removed != null) {
                Tracked pend = removed; long pendAt = removedAt; removed = null; removedAt = 0L;
                if (at - pendAt <= REDICTATION_WINDOW_MS) {
                    RamblerLearnedFixes.DictationEdit edit = RamblerLearnedFixes.classifyRedictation(pend.heard, pend.inserted, insertedText);
                    if (edit != null && edit.hasPairs()) listener.onEditSettled(edit);
                }
            }
            String sb = before == null ? "" : before, sa = after == null ? "" : after;
            tracked = new Tracked(heard, insertedText, sb.length() > ANCHOR_LENGTH ? sb.substring(sb.length() - ANCHOR_LENGTH) : sb,
                    sa.length() > ANCHOR_LENGTH ? sa.substring(0, ANCHOR_LENGTH) : sa, at);
        }

        public void observe() {
            long at = clock.elapsedRealtime();
            if (removed != null && at - removedAt > REDICTATION_WINDOW_MS) { removed = null; removedAt = 0L; }
            Tracked cur = tracked;
            if (cur != null && ((cur.emptiedAt == null && at - cur.insertedAt >= EDIT_WINDOW_MS) || !update(cur) || cur.cleared
                    || (cur.emptiedAt != null && at - cur.emptiedAt > REDICTATION_WINDOW_MS))) { tracked = null; settle(cur, at); }
        }

        public void settleNow() { Tracked cur = tracked; if (cur == null) return; tracked = null; long at = clock.elapsedRealtime(); if (update(cur)) settle(cur, at); }
        public void finish() { Tracked cur = tracked; tracked = null; if (cur != null) settle(cur, clock.elapsedRealtime()); removed = null; removedAt = 0L; }
        public void keyboardRemoved() { if (tracked != null) tracked.byPerson = true; }
        public void sent() {
            Tracked cur = tracked; tracked = null; removed = null; removedAt = 0L;
            if (cur != null && cur.located && !RamblerLearnedFixes.tokenizeWords(cur.latest).isEmpty()) {
                RamblerLearnedFixes.DictationEdit edit = RamblerLearnedFixes.classifyEdit(cur.heard, cur.inserted, cur.latest, cur.undone);
                if (edit != null && edit.hasPairs()) listener.onEditSettled(edit);
            }
        }

        private boolean update(Tracked cur) {
            boolean expired = clock.elapsedRealtime() - cur.insertedAt >= EDIT_WINDOW_MS;
            if (expired && cur.emptiedAt == null) return true;
            int reach = cur.inserted.length() + ANCHOR_LENGTH + 200;
            SurroundingText surr = target.readSurrounding(reach);
            if (surr == null || (surr.before == null && surr.after == null)) return !cur.located;
            String cb = surr.before == null ? "" : surr.before, ca = surr.after == null ? "" : surr.after;
            boolean startEdge = surr.before != null && cb.length() < reach, endEdge = surr.after != null && ca.length() < reach;
            if (cb.isEmpty() && ca.isEmpty()) {
                if (!cur.located) return true;
                if (cur.emptiedAt == null) cur.emptiedAt = clock.elapsedRealtime();
                cur.cleared = !cur.undone && !cur.byPerson;
                if (!cur.cleared) cur.latest = "";
                return true;
            }
            String text = cb + ca;
            List<Integer> starts;
            if (!cur.anchorBefore.isEmpty()) {
                starts = new ArrayList<>();
                for (int idx : occurrences(text, cur.anchorBefore)) starts.add(idx + cur.anchorBefore.length());
            } else starts = startEdge ? Collections.singletonList(0) : Collections.emptyList();
            List<Integer> ends = !cur.anchorAfter.isEmpty() ? occurrences(text, cur.anchorAfter)
                    : (endEdge ? Collections.singletonList(text.length()) : Collections.emptyList());
            int bestStart = -1, bestEnd = -1, bestMiss = Integer.MAX_VALUE;
            for (int start : starts) {
                int targetEnd = start + cur.latest.length(), found = Collections.binarySearch(ends, targetEnd), at = found >= 0 ? found : (-found - 1);
                for (int idx = Math.max(0, at - 2), hi = Math.min(ends.size() - 1, at + 2); idx <= hi; idx++) {
                    int end = ends.get(idx); if (end < start) continue;
                    int miss = Math.abs(end - targetEnd); if (miss < bestMiss) { bestMiss = miss; bestStart = start; bestEnd = end; }
                }
            }
            if (bestStart < 0 || bestEnd - bestStart > cur.inserted.length() * 4 + 200) return !cur.located;
            String span = text.substring(bestStart, bestEnd);
            if (!RamblerLearnedFixes.tokenizeWords(span).isEmpty()) {
                if (expired) return true;
                cur.latest = span; cur.located = true; cur.emptiedAt = null; cur.cleared = cur.byPerson = cur.undone = false;
            } else if (cur.located) { cur.latest = span; if (cur.emptiedAt == null) cur.emptiedAt = clock.elapsedRealtime(); }
            return true;
        }

        private void settle(Tracked cur, long at) {
            if (!cur.located) return;
            if (!RamblerLearnedFixes.tokenizeWords(cur.latest).isEmpty()) {
                RamblerLearnedFixes.DictationEdit edit = RamblerLearnedFixes.classifyEdit(cur.heard, cur.inserted, cur.latest, cur.undone);
                if (edit != null && edit.hasPairs()) listener.onEditSettled(edit);
            } else if (!cur.cleared) {
                long emptiedAt = cur.emptiedAt != null ? cur.emptiedAt : at;
                if (at - emptiedAt <= REDICTATION_WINDOW_MS) { removed = cur; removedAt = emptiedAt; }
            }
        }

        private static List<Integer> occurrences(String text, String anchor) {
            List<Integer> s = new ArrayList<>(); for (int f = 0, at; (at = text.indexOf(anchor, f)) >= 0; f = at + 1) s.add(at); return s;
        }
    }

    public static void onDictationCommitted(Context ctx, Object ctxObj, EditorInfo info, String heard, String committed) {
        if (ctx == null) return;
        try {
            Context app = ctx.getApplicationContext(); activeAppContext = app != null ? app : ctx;
            if (!readAutoLearnFixesEnabled(ctx)) return;
            if (isManualIncognitoActive() || RamblerTextPipeline.isSensitiveOrIncognitoField(info)) { synchronized (LOCK) { suppressLearningLocked(); } return; }
            synchronized (LOCK) {
                learningSuppressed = false;
                if (committed == null || committed.isEmpty()) return;
                beginOrContinueSessionLocked(info);
                activeContextObject = ctxObj == null ? null : new WeakReference<>(ctxObj); latestSnapshot = null;
                Tracker tracker = ensureTrackerLocked();
                SurroundingText anchors = ctxObj == null ? null : readSurroundingFromContextObject(ctxObj, ANCHOR_LENGTH);
                tracker.inserted(heard == null ? "" : heard, committed, anchors == null ? "" : anchors.before, anchors == null ? "" : anchors.after);
                if (tracker.isTracking()) schedulePollLocked(); else cancelPollLocked();
            }
        } catch (Throwable err) { warn("onDictationCommitted failed in learned-fixes tracker", err); }
    }

    public static void onFieldChanged(Context ctx, EditorInfo info) {
        try {
            boolean sensitive = isManualIncognitoActive() || RamblerTextPipeline.isSensitiveOrIncognitoField(info);
            if (!sensitive && ctx != null && !readAutoLearnFixesEnabled(ctx)) return;
            String nextKey = fieldKeyOf(info);
            synchronized (LOCK) {
                if (sensitive) { suppressLearningLocked(); activeFieldKey = nextKey; return; }
                boolean switched = activeFieldKey != null && !activeFieldKey.equals(nextKey);
                if (switched && liveTracker != null && liveTracker.isTracking()) { liveTracker.finish(); cancelPollLocked(); }
                activeFieldKey = nextKey; latestSnapshot = null;
                if (switched) endSessionLocked();
            }
        } catch (Throwable err) { warn("onFieldChanged failed in learned-fixes tracker", err); }
    }

    public static void onVoiceStart() {
        try {
            if (learningSuppressed) { finishTracking(); return; }
            synchronized (LOCK) { if (liveTracker != null && liveTracker.isTracking()) { liveTracker.settleNow(); if (!liveTracker.isTracking()) cancelPollLocked(); } }
        } catch (Throwable err) { warn("onVoiceStart settle failed in learned-fixes tracker", err); }
    }

    public static void onKeyboardHidden() {
        try { finishTracking(); synchronized (LOCK) { endSessionLocked(); } } catch (Throwable err) { warn("onKeyboardHidden failed in learned-fixes tracker", err); }
    }

    public static void finishTracking() {
        try { synchronized (LOCK) { if (liveTracker != null && liveTracker.isTracking()) liveTracker.finish(); cancelPollLocked(); latestSnapshot = null; } }
        catch (Throwable err) { warn("finishTracking failed in learned-fixes tracker", err); }
    }

    public static String formatAutoLearnedToast(List<RamblerLearnedFixes.FixRecord> newlyLearned) {
        if (newlyLearned == null || newlyLearned.isEmpty()) return null;
        RamblerLearnedFixes.FixRecord first = newlyLearned.get(0);
        String base = "Rambler learned: \"" + first.heard + "\" \u2192 \"" + first.meant + "\"";
        return newlyLearned.size() == 1 ? base : base + " (+" + (newlyLearned.size() - 1) + " more)";
    }

    private static void suppressLearningLocked() {
        learningSuppressed = true; sessionGeneration++; liveTracker = null; cancelPollLocked();
        activeContextObject = null; latestSnapshot = null; endSessionLocked();
    }

    private static void beginOrContinueSessionLocked(EditorInfo info) {
        String key = fieldKeyOf(info); long now = activeClock.elapsedRealtime();
        if (sessionFieldKey == null || !sessionFieldKey.equals(key) || (sessionLastActivityMs > 0L && now - sessionLastActivityMs > SESSION_IDLE_MS)) {
            sessionFieldKey = key; sessionPromotedWords = 0;
        }
        sessionLastActivityMs = now;
    }

    private static void endSessionLocked() { sessionFieldKey = null; sessionLastActivityMs = 0L; sessionPromotedWords = 0; }
    private static int remainingSessionBudgetLocked() { return Math.max(0, SESSION_MAX_WORDS - sessionPromotedWords); }

    private static Tracker ensureTrackerLocked() {
        if (liveTracker != null) return liveTracker;
        TextTarget target = reach -> {
            Object ctxObj = activeContextObject == null ? null : activeContextObject.get();
            SurroundingText live = ctxObj == null ? null : readSurroundingFromContextObject(ctxObj, reach);
            return live != null ? live : latestSnapshot;
        };
        EditListener listener = edit -> {
            Context ctx = RamblerFlagRuntime.resolveContext(), targetCtx = ctx != null ? ctx : activeAppContext;
            long capturedGen; synchronized (LOCK) { capturedGen = sessionGeneration; }
            settledEditExecutor.execute(() -> handleSettledEdit(targetCtx, edit, capturedGen));
        };
        return liveTracker = new Tracker(target, activeClock, listener);
    }

    static boolean handleSettledEdit(Context ctx, RamblerLearnedFixes.DictationEdit edit) {
        long gen; synchronized (LOCK) { gen = sessionGeneration; }
        return handleSettledEdit(ctx, edit, gen);
    }

    private static boolean handleSettledEdit(Context ctx, RamblerLearnedFixes.DictationEdit edit, long expectedGen) {
        if (ctx == null || edit == null || !edit.hasPairs() || !readAutoLearnFixesEnabled(ctx)) return false;
        synchronized (LOCK) { if (learningSuppressed || sessionGeneration != expectedGen || isManualIncognitoActive() || remainingSessionBudgetLocked() <= 0) return false; }
        if (dictionary.isAtCeiling(ctx)) return false;
        RamblerLearnedFixes.RecordOutcome outcome = RamblerLearnedFixes.recordEdit(ctx, edit, activeClock.currentTimeMillis());
        if (outcome.newlyLearned.isEmpty()) return false;
        List<RamblerLearnedFixes.FixRecord> toSeed = new ArrayList<>();
        synchronized (LOCK) {
            if (learningSuppressed || sessionGeneration != expectedGen) return false;
            int room = remainingSessionBudgetLocked();
            if (room <= 0) return false;
            for (RamblerLearnedFixes.FixRecord fix : outcome.newlyLearned) {
                if (toSeed.size() >= room) break;
                String t = trimOrEmpty(fix.meant);
                if (t.length() >= 2 && t.length() <= RamblerMuseStatsBridge.MAX_WORD_LENGTH && RamblerLearnedFixes.tokenizeWords(t).size() == 1) toSeed.add(fix);
            }
            int consumed = toSeed.isEmpty() ? Math.min(room, outcome.newlyLearned.size()) : toSeed.size();
            if (consumed <= 0) return false;
            sessionPromotedWords += consumed;
        }
        if (!toSeed.isEmpty() && !seedWords(ctx, toSeed)) return false;
        if (readAutoLearnToastEnabled(ctx)) { String msg = formatAutoLearnedToast(toSeed.isEmpty() ? outcome.newlyLearned : toSeed); if (msg != null) toastNotifier.showToast(ctx, msg); }
        return true;
    }

    private static boolean seedWords(Context ctx, List<RamblerLearnedFixes.FixRecord> fixes) {
        List<String> words = new ArrayList<>(fixes.size());
        for (RamblerLearnedFixes.FixRecord fix : fixes) { String m = trimOrEmpty(fix.meant); if (!words.contains(m)) words.add(m); }
        if (words.isEmpty()) return false;
        try { return dictionary.addWords(ctx, words); } catch (Throwable err) { warn("Seeding learned words into the voice dictionary failed", err); return false; }
    }

    private static void schedulePollLocked() {
        cancelPollLocked();
        try {
            if (Looper.getMainLooper() == null) return;
            pollHandler = mainHandler();
            pollRunnable = new Runnable() {
                @Override public void run() {
                    synchronized (LOCK) {
                        if (liveTracker == null || !liveTracker.isTracking()) { pollRunnable = null; return; }
                        try { liveTracker.observe(); } catch (Throwable err) { warn("Learned-fixes poll observe failed", err); }
                        if (liveTracker != null && liveTracker.isTracking() && pollHandler != null) pollHandler.postDelayed(this, CHECK_INTERVAL_MS);
                        else pollRunnable = null;
                    }
                }
            };
            pollHandler.postDelayed(pollRunnable, INITIAL_CHECK_DELAY_MS);
        } catch (Throwable ignored) {}
    }

    private static void cancelPollLocked() {
        if (pollHandler != null && pollRunnable != null) try { pollHandler.removeCallbacks(pollRunnable); } catch (Throwable ignored) {}
        pollRunnable = null;
    }

    private static String fieldKeyOf(EditorInfo info) {
        return info == null ? "" : (info.packageName == null ? "" : info.packageName) + "#" + info.fieldId + "#"
                + info.inputType + "#" + (info.imeOptions & EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING);
    }

    static SurroundingText readSurroundingFromContextObject(Object ctxObj, int reach) {
        if (ctxObj == null || reach <= 0) return null;
        if (learningSuppressed || isManualIncognitoActive()) { abortSensitive(); return null; }
        try {
            Class<?> cls = ctxObj.getClass();
            Method eiMethod = resolveEditorInfoMethod(cls);
            if (eiMethod != null && RamblerTextPipeline.isSensitiveOrIncognitoField((EditorInfo) eiMethod.invoke(ctxObj))) { abortSensitive(); return null; }
            String surrName = RamblerDynamicConfig.PCN_GET_SURROUNDING_METHOD, beforeName = RamblerDynamicConfig.PDX_BEFORE_CURSOR_METHOD, afterName = RamblerDynamicConfig.PDX_AFTER_CURSOR_METHOD;
            if (isBlank(surrName) || isBlank(beforeName) || isBlank(afterName) || beforeName.equals(afterName) || "toString".equals(beforeName) || "toString".equals(afterName)) return null;
            Method surrounding = RamblerReflect.findMethod(cls, surrName, int.class, int.class, int.class);
            if (surrounding == null) try { surrounding = cls.getMethod(surrName, int.class, int.class, int.class); } catch (Throwable ignored) {}
            if (surrounding == null || Modifier.isStatic(surrounding.getModifiers())) return null;
            Class<?> ret = surrounding.getReturnType();
            if (ret.isPrimitive() || ret == Object.class || ret == void.class) return null;
            surrounding.setAccessible(true);
            Object window = surrounding.invoke(ctxObj, reach, reach, 0);
            if (window == null) return null;
            Class<?> wCls = window.getClass(); CachedWindowLookup win = cachedWindowLookup;
            if (win == null || win.windowClass != wCls || !beforeName.equals(win.beforeName) || !afterName.equals(win.afterName)) {
                Method bm = findCharSeqMethod(wCls, beforeName), am = findCharSeqMethod(wCls, afterName);
                if (bm == null || am == null || bm.equals(am)) return null;
                cachedWindowLookup = win = new CachedWindowLookup(wCls, beforeName, afterName, bm, am);
            }
            Object bv = win.beforeMethod.invoke(window), av = win.afterMethod.invoke(window);
            String before = bv == null ? null : bv.toString(), after = av == null ? null : av.toString();
            return (before == null && after == null) ? null : new SurroundingText(before, after);
        } catch (Throwable ignored) { return null; }
    }

    private static void abortSensitive() { synchronized (LOCK) { suppressLearningLocked(); } finishTracking(); }

    private static Method resolveEditorInfoMethod(Class<?> cls) {
        String key = RamblerDynamicConfig.PCN_GET_EDITOR_INFO_METHOD == null ? "" : RamblerDynamicConfig.PCN_GET_EDITOR_INFO_METHOD;
        if (cachedEditorInfoOwner == cls && key.equals(cachedEditorInfoKey)) return cachedEditorInfoMethod;
        Method found = !isBlank(key) ? validNoArg(RamblerReflect.findMethod(cls, key), EditorInfo.class) : null;
        if (found == null) try { for (Method m : cls.getMethods()) if ((found = validNoArg(m, EditorInfo.class)) != null) break; } catch (Throwable ignored) {}
        cachedEditorInfoOwner = cls; cachedEditorInfoKey = key; cachedEditorInfoMethod = found; return found;
    }

    private static Method findCharSeqMethod(Class<?> cls, String name) {
        if ("toString".equals(name)) return null;
        Method m = RamblerReflect.findMethod(cls, name);
        if (m == null) try { m = cls.getMethod(name); } catch (Throwable ignored) {}
        return (m != null && !Modifier.isStatic(m.getModifiers()) && m.getParameterTypes().length == 0 && CharSequence.class.isAssignableFrom(m.getReturnType())) ? m : null;
    }

    private static Method validNoArg(Method m, Class<?> retType) {
        if (m == null || Modifier.isStatic(m.getModifiers()) || m.getParameterTypes().length != 0 || m.getReturnType() != retType) return null;
        m.setAccessible(true); return m;
    }
}
