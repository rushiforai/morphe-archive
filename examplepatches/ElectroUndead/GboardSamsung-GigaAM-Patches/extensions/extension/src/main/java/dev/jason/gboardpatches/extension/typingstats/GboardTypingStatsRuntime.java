package dev.jason.gboardpatches.extension.typingstats;

import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.inputmethodservice.InputMethodService;
import android.os.SystemClock;
import android.text.InputType;
import android.view.ActionMode;
import android.view.KeyEvent;
import android.view.Menu;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.view.SearchEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityEvent;
import android.view.inputmethod.EditorInfo;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import dev.jason.gboardpatches.extension.manualincognito.GboardManualIncognitoRuntime;
import dev.jason.gboardpatches.extension.settings.GboardPatchesFeatureAvailability;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsActivity;

/**
 * Passive post-dispatch touch observer for Typing Statistics & Typo Analyze.
 * Strictly reads single-key taps AFTER Gboard handles them (zero InputConnection calls, zero
 * Delight interference, zero word/text logging). Automatically pauses in password fields and
 * Incognito mode.
 */
public final class GboardTypingStatsRuntime {
    private static final long ACTIVE_TYPING_GAP_MS = 4_000L;
    private static final long TYPO_CORRECTION_WINDOW_MS = 2_500L;
    private static final int FLUSH_THRESHOLD_TAPS = 12;

    private static volatile boolean sessionPaused = false;
    private static volatile WeakReference<ViewGroup> hostRef = new WeakReference<>(null);
    private static final SessionTracker TRACKER = new SessionTracker();

    private GboardTypingStatsRuntime() {
    }

    public static void onInputSessionStarted(Object inputMethodService, EditorInfo editorInfo) {
        if (!(inputMethodService instanceof InputMethodService ims)) {
            return;
        }
        try {
            if (!GboardPatchesFeatureAvailability.hasFeature(
                    ims, GboardPatchesFeatureAvailability.FEATURE_TYPING_STATS)) {
                sessionPaused = true;
                return;
            }
            flushPending(ims);
            TRACKER.resetTransient();
            sessionPaused = isSensitiveEditor(editorInfo)
                    || GboardManualIncognitoRuntime.applyIncognitoPredicate(false);
        } catch (Throwable ignored) {
            // Never disrupt IME session start.
        }
    }

    public static boolean isSensitiveEditor(EditorInfo editorInfo) {
        if (editorInfo == null) {
            return false;
        }
        if ((editorInfo.imeOptions & EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING) != 0) {
            return true;
        }
        int inputType = editorInfo.inputType;
        int inputClass = inputType & InputType.TYPE_MASK_CLASS;
        int variation = inputType & InputType.TYPE_MASK_VARIATION;
        if (inputClass == InputType.TYPE_CLASS_TEXT) {
            return variation == InputType.TYPE_TEXT_VARIATION_PASSWORD
                    || variation == InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                    || variation == InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD;
        }
        if (inputClass == InputType.TYPE_CLASS_NUMBER) {
            return variation == InputType.TYPE_NUMBER_VARIATION_PASSWORD;
        }
        return false;
    }

    public static void openStatsScreen(Context context) {
        if (context == null) return;
        try {
            ArrayList<String> navPath = new ArrayList<>(1);
            navPath.add(GboardTypingStatsSettingsFeature.class.getName());
            Intent intent = new Intent(context, GboardPatchesSettingsActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            intent.putStringArrayListExtra(
                    GboardPatchesSettingsActivity.EXTRA_NAVIGATION_PATH, navPath);
            context.startActivity(intent);
        } catch (Throwable ignored) {
        }
    }

    public static void onTouchDown(InputMethodService ims, MotionEvent event) {
        if (ims == null || event == null) return;
        try {
            if (sessionPaused
                    || GboardManualIncognitoRuntime.applyIncognitoPredicate(false)
                    || !GboardTypingStatsSettings.isEnabled(ims)) {
                return;
            }
            ViewGroup host = resolveKeyboardHost(ims);
            if (host == null || !host.isShown()) return;
            int[] hostLoc = new int[2];
            host.getLocationOnScreen(hostLoc);
            float rawX = event.getRawX();
            float rawY = event.getRawY();
            if (rawX < hostLoc[0] || rawY < hostLoc[1]
                    || rawX > hostLoc[0] + host.getWidth()
                    || rawY > hostLoc[1] + host.getHeight()) {
                return;
            }
            View hitKey = findKeyViewAt(host, rawX, rawY);
            if (hitKey == null) return;

            long nowMs = SystemClock.uptimeMillis();
            int kind = classifyKey(hitKey, host);
            if (kind == SessionTracker.KIND_BACKSPACE) {
                TRACKER.onBackspace(nowMs);
            } else if (kind == SessionTracker.KIND_WORD_BREAK) {
                TRACKER.onWordBreak(nowMs);
            } else {
                char letter = extractSingleLetter(hitKey);
                if (letter != 0) {
                    TRACKER.onLetter(letter, nowMs);
                }
            }
            if (TRACKER.pendingTaps >= FLUSH_THRESHOLD_TAPS) {
                flushPending(ims);
            }
        } catch (Throwable ignored) {
        }
    }

    private static void flushPending(Context context) {
        int k;
        int b;
        int w;
        long ms;
        Map<String, Integer> typos = null;
        synchronized (TRACKER) {
            if (TRACKER.pendingKeystrokes == 0 && TRACKER.pendingBackspaces == 0
                    && TRACKER.pendingWords == 0 && TRACKER.pendingActiveMs == 0L
                    && TRACKER.pendingTypos.isEmpty()) {
                return;
            }
            k = TRACKER.pendingKeystrokes;
            b = TRACKER.pendingBackspaces;
            w = TRACKER.pendingWords;
            ms = TRACKER.pendingActiveMs;
            if (!TRACKER.pendingTypos.isEmpty()) {
                typos = new HashMap<>(TRACKER.pendingTypos);
                TRACKER.pendingTypos.clear();
            }
            TRACKER.pendingKeystrokes = 0;
            TRACKER.pendingBackspaces = 0;
            TRACKER.pendingWords = 0;
            TRACKER.pendingActiveMs = 0L;
            TRACKER.pendingTaps = 0;
        }
        GboardTypingStatsSettings.recordBatch(
                context, GboardTypingStatsSettings.todayDayKey(), k, b, w, ms, typos);
    }

    private static int classifyKey(View keyView, ViewGroup host) {
        CharSequence desc = keyView.getContentDescription();
        if (desc != null) {
            String lower = desc.toString().toLowerCase(Locale.ROOT);
            if (lower.contains("delete") || lower.contains("backspace")
                    || lower.contains("удалить") || lower.contains("стереть")
                    || lower.contains("حذف")) {
                return SessionTracker.KIND_BACKSPACE;
            }
            if (lower.contains("space") || lower.contains("пробел")
                    || lower.contains("enter") || lower.contains("ввод")
                    || lower.contains("send") || lower.contains("отправить")
                    || lower.contains("search") || lower.contains("поиск")
                    || lower.contains("مسافة")) {
                return SessionTracker.KIND_WORD_BREAK;
            }
        }
        if (host != null && keyView.getWidth() > host.getWidth() * 0.28f) {
            return SessionTracker.KIND_WORD_BREAK;
        }
        return SessionTracker.KIND_LETTER;
    }

    private static char extractSingleLetter(View keyView) {
        BestLetter best = new BestLetter();
        findLargestLetterTextView(keyView, best);
        if (best.letter != 0) {
            return best.letter;
        }
        CharSequence desc = keyView.getContentDescription();
        if (desc != null && desc.length() >= 1) {
            String trimmed = desc.toString().trim();
            if (trimmed.length() == 1 && Character.isLetter(trimmed.charAt(0))) {
                return Character.toLowerCase(trimmed.charAt(0));
            }
            if (trimmed.length() >= 2 && Character.isLetter(trimmed.charAt(0))
                    && (trimmed.charAt(1) == ',' || trimmed.charAt(1) == ' ')) {
                return Character.toLowerCase(trimmed.charAt(0));
            }
        }
        return 0;
    }

    private static void findLargestLetterTextView(View view, BestLetter best) {
        if (view == null || view.getVisibility() != View.VISIBLE) return;
        if (view instanceof TextView tv) {
            CharSequence raw = tv.getText();
            if (raw != null) {
                String trimmed = raw.toString().trim();
                if (trimmed.length() == 1 && Character.isLetter(trimmed.charAt(0))) {
                    float size = tv.getTextSize();
                    if (size > best.textSize) {
                        best.textSize = size;
                        best.letter = Character.toLowerCase(trimmed.charAt(0));
                    }
                }
            }
            return;
        }
        if (view instanceof ViewGroup group) {
            for (int i = 0; i < group.getChildCount(); i++) {
                findLargestLetterTextView(group.getChildAt(i), best);
            }
        }
    }

    private static final class BestLetter {
        char letter = 0;
        float textSize = -1f;
    }

    private static View findKeyViewAt(View root, float rawX, float rawY) {
        if (root == null || root.getVisibility() != View.VISIBLE) return null;
        int[] loc = new int[2];
        root.getLocationOnScreen(loc);
        int w = root.getWidth();
        int h = root.getHeight();
        if (w <= 0 || h <= 0 || rawX < loc[0] || rawX > loc[0] + w
                || rawY < loc[1] || rawY > loc[1] + h) {
            return null;
        }
        String clsName = root.getClass().getSimpleName();
        if (clsName != null && clsName.contains("SoftKeyView")) {
            return root;
        }
        if (root instanceof ViewGroup group) {
            for (int i = group.getChildCount() - 1; i >= 0; i--) {
                View match = findKeyViewAt(group.getChildAt(i), rawX, rawY);
                if (match != null) return match;
            }
        }
        return null;
    }

    private static ViewGroup resolveKeyboardHost(InputMethodService ims) {
        ViewGroup cached = hostRef.get();
        if (cached != null && cached.isAttachedToWindow() && cached.getWidth() > 0) {
            return cached;
        }
        Dialog dialog = ims.getWindow();
        if (dialog == null || dialog.getWindow() == null) return null;
        View decor = dialog.getWindow().getDecorView();
        if (!(decor instanceof ViewGroup root)) return null;
        ViewGroup found = findKeyboardBaseArea(root);
        if (found != null) hostRef = new WeakReference<>(found);
        return found;
    }

    private static ViewGroup findKeyboardBaseArea(View view) {
        if (view == null) return null;
        Object tag = view.getTag();
        if (view instanceof ViewGroup vg && tag instanceof String s
                && s.contains("keyboard-base-area")) {
            return vg;
        }
        if (view instanceof ViewGroup group) {
            for (int i = 0; i < group.getChildCount(); i++) {
                ViewGroup match = findKeyboardBaseArea(group.getChildAt(i));
                if (match != null) return match;
            }
        }
        return null;
    }

    /** Pure-Java deterministic state machine for unit testing and runtime tracking. */
    static final class SessionTracker {
        static final int KIND_LETTER = 0;
        static final int KIND_BACKSPACE = 1;
        static final int KIND_WORD_BREAK = 2;

        int pendingKeystrokes;
        int pendingBackspaces;
        int pendingWords;
        long pendingActiveMs;
        int pendingTaps;
        final Map<String, Integer> pendingTypos = new HashMap<>();

        private static final int RECENT_STACK_CAP = 6;
        private static final long BURST_START_BASELINE_MS = 180L;

        private long lastTapMs = -1L;
        private final char[] recentLetters = new char[RECENT_STACK_CAP];
        private final long[] recentLetterTimes = new long[RECENT_STACK_CAP];
        private int recentCount = 0;
        private char deletedTypoCandidate = 0;
        private long deletedAtMs = -1L;
        private int currentWordLetters = 0;

        synchronized void resetTransient() {
            lastTapMs = -1L;
            recentCount = 0;
            deletedTypoCandidate = 0;
            deletedAtMs = -1L;
            currentWordLetters = 0;
        }

        synchronized void onLetter(char ch, long nowMs) {
            accumulateActiveTime(nowMs);
            pendingKeystrokes++;
            pendingTaps++;
            currentWordLetters++;

            if (deletedTypoCandidate != 0
                    && deletedAtMs > 0L
                    && (nowMs - deletedAtMs) <= TYPO_CORRECTION_WINDOW_MS
                    && ch != deletedTypoCandidate) {
                String pairKey = deletedTypoCandidate + ">" + ch;
                int prev = pendingTypos.containsKey(pairKey) ? pendingTypos.get(pairKey) : 0;
                pendingTypos.put(pairKey, prev + 1);
            }
            deletedTypoCandidate = 0;
            deletedAtMs = -1L;
            pushRecentLetter(ch, nowMs);
        }

        synchronized void onBackspace(long nowMs) {
            accumulateActiveTime(nowMs);
            pendingBackspaces++;
            pendingTaps++;
            if (currentWordLetters > 0) {
                currentWordLetters--;
            }
            if (recentCount > 0) {
                int idx = recentCount - 1;
                char popped = recentLetters[idx];
                long poppedMs = recentLetterTimes[idx];
                recentCount--;
                if (popped != 0 && (nowMs - poppedMs) <= TYPO_CORRECTION_WINDOW_MS * 2L) {
                    deletedTypoCandidate = popped;
                    deletedAtMs = nowMs;
                    return;
                }
            }
            deletedTypoCandidate = 0;
            deletedAtMs = -1L;
        }

        synchronized void onWordBreak(long nowMs) {
            accumulateActiveTime(nowMs);
            pendingKeystrokes++;
            pendingTaps++;
            if (currentWordLetters >= 2) {
                pendingWords++;
            }
            currentWordLetters = 0;
            recentCount = 0;
            deletedTypoCandidate = 0;
            deletedAtMs = -1L;
        }

        private void pushRecentLetter(char ch, long nowMs) {
            if (recentCount == RECENT_STACK_CAP) {
                System.arraycopy(recentLetters, 1, recentLetters, 0, RECENT_STACK_CAP - 1);
                System.arraycopy(recentLetterTimes, 1, recentLetterTimes, 0, RECENT_STACK_CAP - 1);
                recentCount--;
            }
            recentLetters[recentCount] = ch;
            recentLetterTimes[recentCount] = nowMs;
            recentCount++;
        }

        private void accumulateActiveTime(long nowMs) {
            if (lastTapMs > 0L && nowMs > lastTapMs) {
                long delta = nowMs - lastTapMs;
                if (delta <= ACTIVE_TYPING_GAP_MS) {
                    pendingActiveMs += delta;
                } else {
                    pendingActiveMs += BURST_START_BASELINE_MS;
                }
            } else {
                pendingActiveMs += BURST_START_BASELINE_MS;
            }
            lastTapMs = nowMs;
        }
    }

}
