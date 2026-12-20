package dev.jason.gboardpatches.extension.toprowswipe;

import android.inputmethodservice.InputMethodService;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.ExtractedText;
import android.view.inputmethod.ExtractedTextRequest;
import android.view.inputmethod.InputConnection;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

/** Per-editor Undo/Redo stack for JavaScript text replacements using public {@link InputConnection} APIs. */
public final class GboardScriptUndoStack {
    static final int MAX_EDITORS = 6, MAX_ENTRIES_PER_EDITOR = 10, MAX_TRACKED_TEXT_CHARS = 32_768;
    static final int MAX_SURROUNDING_CAPTURE_CHARS = 16_384, CONTEXT_ANCHOR_CHARS = 32;

    private static final Object LOCK = new Object();
    private static final Map<EditorScopeKey, EditorHistory> HISTORIES =
            new LinkedHashMap<EditorScopeKey, EditorHistory>(16, 0.75f, true) {
                @Override protected boolean removeEldestEntry(Map.Entry<EditorScopeKey, EditorHistory> e) { return size() > MAX_EDITORS; }
            };
    private static volatile Runnable stateChangedListener;

    public enum ReplaceKind { FULL_REPLACE, PARTIAL_REPLACE }

    public static final class PartialSnapshot {
        public final String beforeSelectedText, prefixContext, suffixContext, fullTextBefore;
        public final int startOffset;
        public final boolean atStartOfText, atEndOfText;

        public PartialSnapshot(String before, String prefix, String suffix, int startOffset) {
            this(before, prefix, suffix, startOffset, null, (prefix == null || prefix.isEmpty()) && startOffset == 0, suffix == null || suffix.isEmpty());
        }

        public PartialSnapshot(String before, String prefix, String suffix, int startOffset, String fullBefore, boolean atStart, boolean atEnd) {
            this.beforeSelectedText = nn(before); this.prefixContext = nn(prefix); this.suffixContext = nn(suffix);
            this.startOffset = startOffset; this.fullTextBefore = fullBefore; this.atStartOfText = atStart; this.atEndOfText = atEnd;
        }
    }

    public static final class UndoEntry {
        public final ReplaceKind kind;
        public final String beforeText, afterText, prefixContext, suffixContext, expectedFullTextBefore, expectedFullTextAfter;
        public final int startOffset;
        public final boolean atStartOfText, atEndOfText;

        UndoEntry(ReplaceKind kind, String before, String after, String prefix, String suffix,
                int startOffset, String expectedFullBefore, String expectedFullAfter, boolean atStart, boolean atEnd) {
            this.kind = kind; this.beforeText = nn(before); this.afterText = nn(after);
            this.prefixContext = nn(prefix); this.suffixContext = nn(suffix); this.startOffset = startOffset;
            this.expectedFullTextBefore = expectedFullBefore; this.expectedFullTextAfter = expectedFullAfter;
            this.atStartOfText = atStart; this.atEndOfText = atEnd;
        }
    }

    static final class EditorScopeKey {
        final String packageName, fieldName;
        final int fieldId, inputType;

        EditorScopeKey(String pkg, int fid, int type, String field) {
            this.packageName = nn(pkg); this.fieldId = fid; this.inputType = type; this.fieldName = nn(field);
        }
        static EditorScopeKey from(EditorInfo i) { return i == null ? new EditorScopeKey("", 0, 0, "") : new EditorScopeKey(i.packageName, i.fieldId, i.inputType, i.fieldName); }
        @Override public boolean equals(Object o) {
            return this == o || (o instanceof EditorScopeKey t && fieldId == t.fieldId && inputType == t.inputType
                    && packageName.equals(t.packageName) && fieldName.equals(t.fieldName));
        }
        @Override public int hashCode() { return Objects.hash(packageName, Integer.valueOf(fieldId), Integer.valueOf(inputType), fieldName); }
    }

    private static final class EditorHistory {
        final Deque<UndoEntry> undoStack = new ArrayDeque<>(), redoStack = new ArrayDeque<>();
        boolean stockUndoSteppedPastRedo;
    }

    private interface BatchEditOp { boolean apply() throws Throwable; }

    private GboardScriptUndoStack() {}
    public static void setStateChangedListener(Runnable listener) { stateChangedListener = listener; }

    /** Captures surrounding anchor context before a partial selection replacement or insertion. */
    public static PartialSnapshot capturePartialSnapshot(InputConnection c, String selectedText) {
        if (c == null) return new PartialSnapshot(selectedText, "", "", -1, null, false, false);
        String prefix = "", suffix = "", fullBefore = null;
        int startOffset = -1;
        boolean atStart = false, atEnd = false;
        try {
            CharSequence before = c.getTextBeforeCursor(CONTEXT_ANCHOR_CHARS, 0);
            if (before != null) { prefix = trimLeadingLowSurrogate(before.toString()); atStart = before.length() == 0; }
        } catch (Throwable ignored) {}
        try {
            CharSequence after = c.getTextAfterCursor(CONTEXT_ANCHOR_CHARS, 0);
            if (after != null) { suffix = trimTrailingHighSurrogate(after.toString()); atEnd = after.length() == 0; }
        } catch (Throwable ignored) {}
        ExtractedText extracted = fetchExtracted(c);
        if (isFullExtractedText(extracted)) {
            String full = extracted.text.toString();
            if (full.length() <= MAX_TRACKED_TEXT_CHARS) fullBefore = full;
            int selStart = Math.min(extracted.selectionStart, extracted.selectionEnd), selEnd = Math.max(extracted.selectionStart, extracted.selectionEnd);
            if (selStart >= 0 && selStart <= full.length()) {
                startOffset = selStart; atStart = selStart == 0;
                if (selEnd >= selStart && selEnd <= full.length()) atEnd = selEnd == full.length();
            }
        }
        if (fullBefore == null) fullBefore = captureFullTextForUndo(c);
        return new PartialSnapshot(nn(selectedText), prefix, suffix, startOffset, fullBefore, atStart, atEnd);
    }

    /** Captures the full editor text when available and within {@link #MAX_TRACKED_TEXT_CHARS}. */
    public static String captureFullTextForUndo(InputConnection c) {
        if (c == null) return null;
        ExtractedText extracted = fetchExtracted(c);
        if (isFullExtractedText(extracted)) {
            String full = extracted.text.toString();
            return full.length() <= MAX_TRACKED_TEXT_CHARS ? full : null;
        }
        try {
            String combined = readSurroundingCombined(c);
            return combined != null && combined.length() <= MAX_TRACKED_TEXT_CHARS ? combined : null;
        } catch (Throwable ignored) { return null; }
    }

    public static void recordFullReplace(InputMethodService svc, String before, String after) {
        if (svc != null) try { recordFullReplace(svc.getCurrentInputEditorInfo(), before, after); } catch (Throwable ignored) {}
    }

    public static void recordFullReplace(EditorInfo info, String before, String after) {
        if (GboardQuickJsFeature.isSensitiveOrIncognitoEditor(info) || before == null || after == null
                || before.equals(after) || before.length() > MAX_TRACKED_TEXT_CHARS || after.length() > MAX_TRACKED_TEXT_CHARS) return;
        pushEntry(EditorScopeKey.from(info), new UndoEntry(ReplaceKind.FULL_REPLACE, before, after, "", "", 0, before, after, true, true));
    }

    public static void recordPartialReplace(InputMethodService s, PartialSnapshot snap, String after) { recordPartialReplace(s, snap, after, null); }
    public static void recordPartialReplace(InputMethodService svc, PartialSnapshot snap, String after, String fullAfter) {
        if (svc != null) try { recordPartialReplace(svc.getCurrentInputEditorInfo(), snap, after, fullAfter); } catch (Throwable ignored) {}
    }
    public static void recordPartialReplace(EditorInfo info, PartialSnapshot snap, String after) { recordPartialReplace(info, snap, after, null); }

    public static void recordPartialReplace(EditorInfo info, PartialSnapshot snap, String after, String actualFullAfter) {
        if (GboardQuickJsFeature.isSensitiveOrIncognitoEditor(info) || snap == null || after == null
                || snap.beforeSelectedText.equals(after) || snap.beforeSelectedText.length() > MAX_TRACKED_TEXT_CHARS || after.length() > MAX_TRACKED_TEXT_CHARS) return;
        String expBefore = null, expAfter = null;
        if (snap.fullTextBefore != null && snap.fullTextBefore.length() <= MAX_TRACKED_TEXT_CHARS) {
            int start = snap.startOffset, end = start + snap.beforeSelectedText.length();
            if (start >= 0 && end <= snap.fullTextBefore.length() && snap.fullTextBefore.substring(start, end).equals(snap.beforeSelectedText)) {
                String derived = snap.fullTextBefore.substring(0, start) + after + snap.fullTextBefore.substring(end);
                if (derived.length() <= MAX_TRACKED_TEXT_CHARS) { expBefore = snap.fullTextBefore; expAfter = derived; }
            } else if (actualFullAfter != null && actualFullAfter.length() <= MAX_TRACKED_TEXT_CHARS) {
                expBefore = snap.fullTextBefore; expAfter = actualFullAfter;
            }
        }
        pushEntry(EditorScopeKey.from(info), new UndoEntry(ReplaceKind.PARTIAL_REPLACE, snap.beforeSelectedText, after,
                snap.prefixContext, snap.suffixContext, snap.startOffset, expBefore, expAfter, snap.atStartOfText, snap.atEndOfText));
    }

    public static boolean canUndo(InputMethodService s) { return canStep(s, true); }
    public static boolean canUndo(InputConnection c, EditorInfo i) { return canStep(c, i, true); }
    public static boolean canRedo(InputMethodService s) { return canStep(s, false); }
    public static boolean canRedo(InputConnection c, EditorInfo i) { return canStep(c, i, false); }
    public static boolean tryUndo(InputMethodService s) { return tryStep(s, true); }
    public static boolean tryUndo(InputConnection c, EditorInfo i) { return tryStep(c, i, true); }
    public static boolean tryRedo(InputMethodService s) { return tryStep(s, false); }
    public static boolean tryRedo(InputConnection c, EditorInfo i) { return tryStep(c, i, false); }

    private static boolean canStep(InputMethodService s, boolean isUndo) {
        if (s == null) return false;
        try { return canStep(s.getCurrentInputConnection(), s.getCurrentInputEditorInfo(), isUndo); } catch (Throwable ignored) { return false; }
    }

    private static boolean canStep(InputConnection c, EditorInfo info, boolean isUndo) {
        if (c == null || GboardQuickJsFeature.isSensitiveOrIncognitoEditor(info)) return false;
        try {
            UndoEntry entry;
            synchronized (LOCK) {
                EditorHistory h = HISTORIES.get(EditorScopeKey.from(info));
                entry = h != null ? (isUndo ? h.undoStack : h.redoStack).peekFirst() : null;
            }
            return entry != null && matchesExpectedState(c, entry, isUndo ? entry.afterText : entry.beforeText, isUndo);
        } catch (Throwable ignored) { return false; }
    }

    private static boolean tryStep(InputMethodService s, boolean isUndo) {
        if (s == null) return false;
        try { return tryStep(s.getCurrentInputConnection(), s.getCurrentInputEditorInfo(), isUndo); } catch (Throwable ignored) { return false; }
    }

    private static boolean tryStep(InputConnection c, EditorInfo info, boolean isUndo) {
        if (c == null || GboardQuickJsFeature.isSensitiveOrIncognitoEditor(info)) return false;
        try {
            EditorScopeKey key = EditorScopeKey.from(info);
            UndoEntry entry, topRedo;
            synchronized (LOCK) {
                EditorHistory h = HISTORIES.get(key);
                entry = h != null ? (isUndo ? h.undoStack : h.redoStack).peekFirst() : null;
                topRedo = isUndo && h != null ? h.redoStack.peekFirst() : null;
            }
            String expected = entry == null ? null : (isUndo ? entry.afterText : entry.beforeText);
            String replace = entry == null ? null : (isUndo ? entry.beforeText : entry.afterText);
            if (entry == null || !applyTransition(c, entry, expected, replace, isUndo)) {
                if (isUndo) invalidateStaleRedoBranch(c, key, topRedo);
                return false;
            }
            synchronized (LOCK) {
                EditorHistory h = HISTORIES.get(key);
                if (h != null) {
                    Deque<UndoEntry> from = isUndo ? h.undoStack : h.redoStack, to = isUndo ? h.redoStack : h.undoStack;
                    if (from.peekFirst() == entry) { from.pollFirst(); pushBounded(to, entry); h.stockUndoSteppedPastRedo = false; }
                }
            }
            notifyStateChanged();
            return true;
        } catch (Throwable ignored) { return false; }
    }

    public static void clearAll() { synchronized (LOCK) { HISTORIES.clear(); } notifyStateChanged(); }
    public static void resetForTests() { synchronized (LOCK) { HISTORIES.clear(); } stateChangedListener = null; }

    private static void pushEntry(EditorScopeKey key, UndoEntry entry) {
        synchronized (LOCK) {
            EditorHistory h = HISTORIES.get(key);
            if (h == null) { h = new EditorHistory(); HISTORIES.put(key, h); }
            pushBounded(h.undoStack, entry); h.redoStack.clear(); h.stockUndoSteppedPastRedo = false;
        }
        notifyStateChanged();
    }

    private static void pushBounded(Deque<UndoEntry> stack, UndoEntry entry) {
        stack.addFirst(entry);
        while (stack.size() > MAX_ENTRIES_PER_EDITOR) stack.removeLast();
    }

    private static void invalidateStaleRedoBranch(InputConnection c, EditorScopeKey key, UndoEntry topRedo) {
        if (topRedo == null) return;
        synchronized (LOCK) {
            EditorHistory h = HISTORIES.get(key);
            if (h == null || h.redoStack.peekFirst() != topRedo || h.stockUndoSteppedPastRedo) return;
        }
        boolean matched = matchesExpectedState(c, topRedo, topRedo.beforeText, false), cleared = false;
        synchronized (LOCK) {
            EditorHistory h = HISTORIES.get(key);
            if (h != null && h.redoStack.peekFirst() == topRedo) {
                if (matched) h.stockUndoSteppedPastRedo = true;
                else { h.redoStack.clear(); h.stockUndoSteppedPastRedo = false; cleared = true; }
            }
        }
        if (cleared) notifyStateChanged();
    }

    private static String expectedFullTextFor(UndoEntry entry, boolean isUndo) { return isUndo ? entry.expectedFullTextAfter : entry.expectedFullTextBefore; }

    private static boolean matchesFullTextIfAvailable(InputConnection c, UndoEntry entry, boolean isUndo) {
        String exp = expectedFullTextFor(entry, isUndo);
        if (exp == null) return true;
        String cur = captureFullTextForUndo(c);
        return cur == null || cur.equals(exp);
    }

    private static boolean matchesExpectedState(InputConnection c, UndoEntry entry, String expCur, boolean isUndo) {
        if (entry.kind == ReplaceKind.FULL_REPLACE) {
            String full = captureFullTextForUndo(c);
            return full != null && full.equals(expCur);
        }
        return matchesFullTextIfAvailable(c, entry, isUndo)
                && (matchesPartialAtCursor(c, entry, expCur) || matchesPartialAtOffset(c, entry, expCur, isUndo));
    }

    private static boolean applyTransition(InputConnection c, UndoEntry entry, String expCur, String repl, boolean isUndo) {
        if (entry.kind == ReplaceKind.FULL_REPLACE) {
            return runBatchEdit(c, () -> {
                ExtractedText cur = fetchExtracted(c);
                if (isFullExtractedText(cur)) {
                    String curText = cur.text.toString();
                    return curText.equals(expCur) && c.setSelection(0, curText.length()) && c.commitText(repl, 1);
                }
                CharSequence bCs = c.getTextBeforeCursor(MAX_SURROUNDING_CAPTURE_CHARS, 0);
                CharSequence sCs = c.getSelectedText(0), aCs = c.getTextAfterCursor(MAX_SURROUNDING_CAPTURE_CHARS, 0);
                if (bCs == null || aCs == null) return false;
                String b = bCs.toString(), s = csStr(sCs), a = aCs.toString();
                if (isSurroundingLikelyTruncated(b, a) || !(b + s + a).equals(expCur)) return false;
                return (b.isEmpty() && a.isEmpty() || c.deleteSurroundingText(b.length(), a.length())) && c.commitText(repl, 1);
            });
        }
        if (!matchesFullTextIfAvailable(c, entry, isUndo)) return false;
        if (matchesPartialAtCursor(c, entry, expCur)) {
            return runBatchEdit(c, () -> (expCur.isEmpty() || c.deleteSurroundingText(expCur.length(), 0)) && c.commitText(repl, 1));
        }
        if (matchesPartialAtOffset(c, entry, expCur, isUndo)) {
            return runBatchEdit(c, () -> c.setSelection(entry.startOffset, entry.startOffset + expCur.length()) && c.commitText(repl, 1));
        }
        return false;
    }

    private static boolean runBatchEdit(InputConnection c, BatchEditOp op) {
        boolean started = false;
        try {
            c.beginBatchEdit(); started = true;
            try { c.finishComposingText(); } catch (Throwable ignored) {}
            return op.apply();
        } catch (Throwable ignored) { return false; }
        finally { if (started) { try { c.endBatchEdit(); } catch (Throwable ignored) {} } }
    }

    private static boolean matchesPartialAtCursor(InputConnection c, UndoEntry entry, String expCur) {
        try {
            CharSequence sel = c.getSelectedText(0);
            if (sel != null && sel.length() > 0) return false;
            int neededBefore = entry.prefixContext.length() + expCur.length();
            if (entry.prefixContext.isEmpty() && entry.atStartOfText) {
                if (!csStr(c.getTextBeforeCursor(expCur.length() + 1, 0)).equals(expCur)) return false;
            } else if (neededBefore > 0 && !csStr(c.getTextBeforeCursor(neededBefore, 0)).endsWith(entry.prefixContext + expCur)) {
                return false;
            }
            if (!entry.suffixContext.isEmpty()) {
                if (!csStr(c.getTextAfterCursor(entry.suffixContext.length(), 0)).startsWith(entry.suffixContext)) return false;
            } else if (entry.atEndOfText) {
                CharSequence a = c.getTextAfterCursor(1, 0);
                if (a != null && a.length() > 0) return false;
            } else if (entry.prefixContext.isEmpty() && expCur.isEmpty()) {
                CharSequence bAny = c.getTextBeforeCursor(1, 0), aAny = c.getTextAfterCursor(1, 0);
                if ((bAny != null && bAny.length() > 0) || (aAny != null && aAny.length() > 0)) return false;
            }
            return true;
        } catch (Throwable ignored) { return false; }
    }

    private static boolean matchesPartialAtOffset(InputConnection c, UndoEntry entry, String expCur, boolean isUndo) {
        if (entry.startOffset < 0) return false;
        ExtractedText ex = fetchExtracted(c);
        if (!isFullExtractedText(ex)) return false;
        String full = ex.text.toString(), expFull = expectedFullTextFor(entry, isUndo);
        int start = entry.startOffset, end = start + expCur.length();
        if ((expFull != null && !full.equals(expFull)) || start < 0 || end > full.length() || !full.substring(start, end).equals(expCur)) return false;
        if (!entry.prefixContext.isEmpty()) {
            int pStart = start - entry.prefixContext.length();
            if (pStart < 0 || !full.substring(pStart, start).equals(entry.prefixContext)) return false;
        } else if (entry.atStartOfText && start != 0) return false;
        if (!entry.suffixContext.isEmpty()) {
            int sEnd = end + entry.suffixContext.length();
            if (sEnd > full.length() || !full.substring(end, sEnd).equals(entry.suffixContext)) return false;
        } else if (entry.atEndOfText && end != full.length()) return false;
        return true;
    }

    private static ExtractedText fetchExtracted(InputConnection c) {
        try { ExtractedTextRequest req = new ExtractedTextRequest(); req.hintMaxChars = MAX_TRACKED_TEXT_CHARS; return c.getExtractedText(req, 0); }
        catch (Throwable ignored) { return null; }
    }

    private static String readSurroundingCombined(InputConnection c) {
        CharSequence bCs = c.getTextBeforeCursor(MAX_SURROUNDING_CAPTURE_CHARS, 0);
        CharSequence sCs = c.getSelectedText(0), aCs = c.getTextAfterCursor(MAX_SURROUNDING_CAPTURE_CHARS, 0);
        if (bCs == null || aCs == null) return null;
        String b = bCs.toString(), a = aCs.toString();
        return isSurroundingLikelyTruncated(b, a) ? null : b + csStr(sCs) + a;
    }

    private static boolean isFullExtractedText(ExtractedText e) { return e != null && e.text != null && e.partialStartOffset < 0 && e.startOffset == 0; }
    private static boolean isSurroundingLikelyTruncated(String b, String a) { int l = MAX_SURROUNDING_CAPTURE_CHARS - 1; return b.length() >= l || a.length() >= l; }
    private static String trimLeadingLowSurrogate(String v) { return v == null || v.isEmpty() ? "" : (Character.isLowSurrogate(v.charAt(0)) ? v.substring(1) : v); }
    private static String trimTrailingHighSurrogate(String v) {
        if (v == null || v.isEmpty()) return "";
        int last = v.length() - 1;
        return Character.isHighSurrogate(v.charAt(last)) ? v.substring(0, last) : v;
    }
    private static void notifyStateChanged() { Runnable l = stateChangedListener; if (l != null) { try { l.run(); } catch (Throwable ignored) {} } }
    private static String nn(String s) { return s != null ? s : ""; }
    private static String csStr(CharSequence cs) { return cs != null ? cs.toString() : ""; }
}
