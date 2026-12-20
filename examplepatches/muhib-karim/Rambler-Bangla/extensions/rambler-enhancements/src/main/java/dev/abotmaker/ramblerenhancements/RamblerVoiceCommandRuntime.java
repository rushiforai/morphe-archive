package dev.abotmaker.ramblerenhancements;

import android.content.Context;
import android.inputmethodservice.InputMethodService;
import android.os.SystemClock;
import android.text.InputType;
import android.view.KeyEvent;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.ExtractedText;
import android.view.inputmethod.ExtractedTextRequest;
import android.view.inputmethod.InputConnection;
import java.text.Normalizer;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.function.ToIntFunction;
import java.util.regex.Pattern;

/** {@link InputConnection}-backed standalone voice command engine (English &amp; Bangla) with bounded Undo/Redo. */
public final class RamblerVoiceCommandRuntime {
    private static final String TAG = "RamblerVoiceCmd";
    public static final int MAX_UNDO_DEPTH = 10;
    private static final int WORD_LOOKBACK = 128, SENTENCE_LOOKBACK = 400, CLEAR_FALLBACK_LOOK = 8192, UNDO_EXTRA = 4;
    private static final Pattern WHITESPACE_RUN = Pattern.compile("\\s+");

    public static final class CommandResult {
        private static final CommandResult UNHANDLED = new CommandResult(false, null, false, null);
        public final boolean handled, canUndo; public final String feedbackLabel; public final Runnable undoAction;
        public CommandResult(boolean h, String l, boolean cu) { this(h, l, cu, null); }
        public CommandResult(boolean h, String l, boolean cu, Runnable u) { handled = h; feedbackLabel = l; canUndo = cu; undoAction = u; }
        public static CommandResult unhandled() { return UNHANDLED; }
    }

    interface OrbBridge {
        void showCommandFeedbackPill(String label, Runnable undoAction);
        boolean switchLanguageByQuery(Context ctx, String query);
        void expandFromOrb(); void shrinkToOrb(); void exitFloatingMode();
    }
    private static final OrbBridge DEFAULT_ORB_BRIDGE = new OrbBridge() {
        @Override public void showCommandFeedbackPill(String l, Runnable u) { RamblerVoiceOrbRuntime.showCommandFeedbackPill(l, u); }
        @Override public boolean switchLanguageByQuery(Context c, String q) { return RamblerVoiceOrbRuntime.switchLanguageByQuery(c, q); }
        @Override public void expandFromOrb() { RamblerVoiceOrbRuntime.expandFromOrb(); }
        @Override public void shrinkToOrb() { RamblerVoiceOrbRuntime.shrinkToOrb(); }
        @Override public void exitFloatingMode() { RamblerVoiceOrbRuntime.exitFloatingMode(); }
    };
    private static final class UndoEntry { final boolean isDeletion; final String text; UndoEntry(boolean d, String t) { isDeletion = d; text = t; } }

    private enum Command {
        UNDO("undo", "scratch that", "undo that", "delete that", "আনডু", "বাদ দাও", "আগেরটা মুছো", "শেষেরটা মুছো"),
        REDO("redo", "redo that", "রিডু"),
        DELETE_WORD("delete last word", "delete word", "backspace", "শেষের শব্দ মুছো", "শেষ শব্দ মুছো", "শেষ শব্দটা মুছো", "এক শব্দ মুছো", "আগের শব্দ মুছো", "ডিলিট লাস্ট ওয়ার্ড"),
        DELETE_SENTENCE("delete last sentence", "delete sentence", "শেষের লাইন মুছো", "শেষ বাক্য মুছো", "আগের বাক্য মুছো"),
        CLEAR_ALL("clear all", "delete all", "clear text", "সব মুছো", "সব মুছে দাও", "সব ডিলিট করো"),
        NEW_LINE("new line", "next line", "নতুন লাইন", "নেক্সট লাইন"),
        NEW_PARAGRAPH("new paragraph", "next paragraph", "নতুন প্যারাগ্রাফ", "নেক্সট প্যারাগ্রাফ", "নতুন অনুচ্ছেদ"),
        SEND("send", "send it", "hit send", "send message", "পাঠিয়ে দাও", "পাঠাও", "সেন্ড করো", "সেন্ড"),
        SEARCH("search", "hit search", "search it", "খুঁজে দাও", "সার্চ করো"),
        LANG_BANGLA("switch to bangla", "bangla keyboard", "bengali keyboard", "বাংলা কিবোর্ড"),
        LANG_ENGLISH("switch to english", "english keyboard", "ইংলিশ কিবোর্ড", "ইংরেজি কিবোর্ড"),
        LANG_MIXED("switch to mixed", "mixed keyboard", "banglish keyboard", "মিক্স কিবোর্ড"),
        EXPAND_TOOLBAR("expand toolbar", "open toolbar", "show toolbar"),
        SHRINK_TOOLBAR("shrink toolbar", "orb mode", "shrink to orb"),
        FULL_KEYBOARD("full keyboard", "show keyboard", "open keyboard");
        final String[] phrases; Command(String... phrases) { this.phrases = phrases; }
    }

    private static final Map<String, Command> COMMAND_INDEX = new HashMap<>(128);
    static { for (Command c : Command.values()) for (String p : c.phrases) { String n = normalizeCommandUtterance(p); if (!n.isEmpty()) COMMAND_INDEX.putIfAbsent(n, c); } }
    private static final Object LOCK = new Object();
    private static String activeFieldFingerprint, lastClearedSnapshot;
    private static final Deque<UndoEntry> UNDO_STACK = new ArrayDeque<>(MAX_UNDO_DEPTH), REDO_STACK = new ArrayDeque<>(MAX_UNDO_DEPTH);
    private static volatile OrbBridge orbBridge = DEFAULT_ORB_BRIDGE;

    private RamblerVoiceCommandRuntime() {}
    static void setOrbBridgeForTesting(OrbBridge b) { orbBridge = b != null ? b : DEFAULT_ORB_BRIDGE; }
    static void resetForTesting() { synchronized (LOCK) { clearStateLocked(); } orbBridge = DEFAULT_ORB_BRIDGE; }
    private static void clearStateLocked() { activeFieldFingerprint = lastClearedSnapshot = null; UNDO_STACK.clear(); REDO_STACK.clear(); }
    private static boolean isBlockedField(EditorInfo i) { return i == null || RamblerTextPipeline.isSensitiveOrIncognitoField(i) || (i.inputType & InputType.TYPE_MASK_CLASS) == InputType.TYPE_CLASS_NUMBER; }

    private static void syncFieldFingerprintLocked(EditorInfo i) {
        String fp = i == null ? null : (i.packageName != null ? i.packageName : "") + "|" + i.fieldId + "|" + i.inputType + "|" + (i.fieldName != null ? i.fieldName : "") + "|" + (i.hintText != null ? i.hintText : "") + "|" + (i.label != null ? i.label : "");
        if (activeFieldFingerprint == null || !activeFieldFingerprint.equals(fp)) { UNDO_STACK.clear(); REDO_STACK.clear(); lastClearedSnapshot = null; activeFieldFingerprint = fp; }
    }
    public static void onEditorFieldChanged(EditorInfo info) { synchronized (LOCK) { if (isBlockedField(info)) clearStateLocked(); else syncFieldFingerprintLocked(info); } }
    public static void recordDictationCommit(EditorInfo info, String text) {
        if (isBlockedField(info)) { onEditorFieldChanged(info); return; }
        if (text == null || text.isEmpty()) return;
        synchronized (LOCK) { syncFieldFingerprintLocked(info); pushBoundedLocked(UNDO_STACK, new UndoEntry(false, text)); REDO_STACK.clear(); lastClearedSnapshot = null; }
    }
    private static void pushBoundedLocked(Deque<UndoEntry> s, UndoEntry e) { while (s.size() >= MAX_UNDO_DEPTH) s.removeLast(); s.addFirst(e); }
    private static boolean hasClearedSnapshot() { synchronized (LOCK) { return lastClearedSnapshot != null && !lastClearedSnapshot.isEmpty(); } }

    private static InputConnection safeInputConnection(InputMethodService svc) {
        if (svc == null) return null;
        if (RamblerTextPipeline.isManualIncognitoActive()) { synchronized (LOCK) { clearStateLocked(); } return null; }
        try { EditorInfo live = svc.getCurrentInputEditorInfo(); onEditorFieldChanged(live); return isBlockedField(live) ? null : svc.getCurrentInputConnection(); }
        catch (Throwable err) { RamblerWaveformPrimitives.logWarningSafely(TAG, "Failed to obtain InputConnection", err); return null; }
    }
    private static void batchEdit(InputConnection ic, Runnable action) { ic.beginBatchEdit(); try { ic.finishComposingText(); action.run(); } finally { ic.endBatchEdit(); } }
    public static boolean undoLastDictation(InputMethodService s) { return stepHistory(s, false); }
    public static boolean redoLastDictation(InputMethodService s) { return stepHistory(s, true); }

    private static boolean stepHistory(InputMethodService svc, boolean redo) {
        InputConnection ic = safeInputConnection(svc); if (ic == null) return false;
        if (!redo && hasClearedSnapshot()) return restoreClearedText(svc);
        Deque<UndoEntry> src = redo ? REDO_STACK : UNDO_STACK, dst = redo ? UNDO_STACK : REDO_STACK;
        UndoEntry e; synchronized (LOCK) { e = src.peekFirst(); }
        if (e == null || e.text == null || e.text.isEmpty()) return false;
        try {
            UndoEntry pushed;
            if (redo != e.isDeletion) { batchEdit(ic, () -> ic.commitText(e.text, 1)); pushed = e; }
            else {
                CharSequence bcs = ic.getTextBeforeCursor(e.text.length() + UNDO_EXTRA, 0); if (bcs == null || bcs.length() == 0) return false;
                String bef = bcs.toString(); int del = matchCommittedSuffixLength(bef, e.text); if (del <= 0 || del > bef.length()) return false;
                batchEdit(ic, () -> ic.deleteSurroundingText(del, 0)); pushed = new UndoEntry(e.isDeletion, bef.substring(bef.length() - del));
            }
            synchronized (LOCK) { if (src.peekFirst() == e) src.removeFirst(); pushBoundedLocked(dst, pushed); if (redo) lastClearedSnapshot = null; }
            return true;
        } catch (Throwable err) { RamblerWaveformPrimitives.logWarningSafely(TAG, (redo ? "redoLastDictation" : "undoLastDictation") + " failed", err); return false; }
    }

    public static boolean deleteLastWord(InputMethodService s) { return deleteBackward(s, WORD_LOOKBACK, RamblerVoiceCommandRuntime::computeDeleteLastWordLength, "deleteLastWord"); }
    public static boolean deleteLastSentence(InputMethodService s) { return deleteBackward(s, SENTENCE_LOOKBACK, RamblerVoiceCommandRuntime::computeDeleteLastSentenceLength, "deleteLastSentence"); }

    private static boolean deleteBackward(InputMethodService svc, int lookback, ToIntFunction<CharSequence> fn, String op) {
        InputConnection ic = safeInputConnection(svc); if (ic == null) return false;
        try {
            CharSequence bcs = ic.getTextBeforeCursor(lookback, 0); if (bcs == null || bcs.length() == 0) return false;
            String bef = bcs.toString(); int del = fn.applyAsInt(bef); if (del <= 0 || del > bef.length()) return false;
            batchEdit(ic, () -> ic.deleteSurroundingText(del, 0));
            synchronized (LOCK) { pushBoundedLocked(UNDO_STACK, new UndoEntry(true, bef.substring(bef.length() - del))); REDO_STACK.clear(); lastClearedSnapshot = null; }
            return true;
        } catch (Throwable err) { RamblerWaveformPrimitives.logWarningSafely(TAG, op + " failed", err); return false; }
    }

    public static boolean clearAllWithUndo(InputMethodService svc) {
        InputConnection ic = safeInputConnection(svc); if (ic == null) return false;
        try {
            ExtractedText ext = null; try { ext = ic.getExtractedText(new ExtractedTextRequest(), 0); } catch (Throwable ignored) {}
            final String full;
            if (ext != null && ext.text != null) {
                full = ext.text.toString(); if (full.isEmpty()) return false;
                batchEdit(ic, () -> { if (ic.setSelection(0, full.length())) ic.commitText("", 1); else { CharSequence b = ic.getTextBeforeCursor(CLEAR_FALLBACK_LOOK, 0), a = ic.getTextAfterCursor(CLEAR_FALLBACK_LOOK, 0); int bl = b != null ? b.length() : 0, al = a != null ? a.length() : 0; if (bl > 0 || al > 0) ic.deleteSurroundingText(bl, al); } });
            } else {
                CharSequence bcs = ic.getTextBeforeCursor(CLEAR_FALLBACK_LOOK, 0), scs = ic.getSelectedText(0), acs = ic.getTextAfterCursor(CLEAR_FALLBACK_LOOK, 0);
                String b = bcs != null ? bcs.toString() : "", s = scs != null ? scs.toString() : "", a = acs != null ? acs.toString() : "";
                full = b + s + a; if (full.isEmpty()) return false;
                batchEdit(ic, () -> { if (!s.isEmpty()) ic.commitText("", 1); if (!b.isEmpty() || !a.isEmpty()) ic.deleteSurroundingText(b.length(), a.length()); });
            }
            synchronized (LOCK) { lastClearedSnapshot = full; REDO_STACK.clear(); } return true;
        } catch (Throwable err) { RamblerWaveformPrimitives.logWarningSafely(TAG, "clearAllWithUndo failed", err); return false; }
    }

    public static boolean restoreClearedText(InputMethodService svc) {
        InputConnection ic = safeInputConnection(svc); if (ic == null) return false; String snap;
        synchronized (LOCK) { snap = lastClearedSnapshot; if (snap == null || snap.isEmpty()) return false; lastClearedSnapshot = null; }
        try { batchEdit(ic, () -> ic.commitText(snap, 1)); return true; }
        catch (Throwable err) { RamblerWaveformPrimitives.logWarningSafely(TAG, "restoreClearedText failed", err); synchronized (LOCK) { if (lastClearedSnapshot == null) lastClearedSnapshot = snap; } return false; }
    }

    public static CommandResult tryExecuteStandaloneCommand(Context ctx, InputMethodService svc, Object pcn, EditorInfo info, String rawText, String postBanglaText) {
        if (ctx == null || !RamblerEnhancementsSettings.readVoiceControlCommandsEnabled(ctx)) return CommandResult.unhandled();
        if (isBlockedField(info)) { onEditorFieldChanged(info); return CommandResult.unhandled(); }
        onEditorFieldChanged(info);
        Command rc = COMMAND_INDEX.get(normalizeCommandUtterance(rawText)), pc = COMMAND_INDEX.get(normalizeCommandUtterance(postBanglaText));
        Command cmd = (rc != null && (pc == null || rc.ordinal() <= pc.ordinal())) ? rc : pc;
        if (cmd == null) return CommandResult.unhandled();
        Runnable undo = svc != null ? () -> undoLastDictation(svc) : null;
        return switch (cmd) {
            case UNDO -> (hasClearedSnapshot() ? restoreClearedText(svc) : undoLastDictation(svc)) ? emit("↩ Undid", null) : CommandResult.unhandled();
            case REDO -> redoLastDictation(svc) ? emit("↪ Redid", undo) : CommandResult.unhandled();
            case DELETE_WORD -> deleteLastWord(svc) ? emit("⌫ Deleted word", undo) : CommandResult.unhandled();
            case DELETE_SENTENCE -> deleteLastSentence(svc) ? emit("⌫ Deleted sentence", undo) : CommandResult.unhandled();
            case CLEAR_ALL -> clearAllWithUndo(svc) ? emit("🗑 Cleared", svc != null ? () -> restoreClearedText(svc) : null) : CommandResult.unhandled();
            case NEW_LINE -> commitLineBreak(svc, info, "\n") ? emit("↵ New line", undo) : CommandResult.unhandled();
            case NEW_PARAGRAPH -> commitLineBreak(svc, info, "\n\n") ? emit("¶ New paragraph", undo) : CommandResult.unhandled();
            case SEND -> dispatchSendAction(svc, pcn, info) ? emit("➤ Sent", null) : CommandResult.unhandled();
            case SEARCH -> { int sa = RamblerTextPipeline.supportedSearchBarAction(info); yield (sa != 0 && dispatchSearchAction(svc, pcn, sa)) ? emit("🔍 Search", null) : CommandResult.unhandled(); }
            case LANG_BANGLA -> orbBridge.switchLanguageByQuery(ctx, "bn") ? emit("🌐 বাংলা", null) : CommandResult.unhandled();
            case LANG_ENGLISH -> orbBridge.switchLanguageByQuery(ctx, "en") ? emit("🌐 English", null) : CommandResult.unhandled();
            case LANG_MIXED -> orbBridge.switchLanguageByQuery(ctx, "mixed") ? emit("🌐 Mixed", null) : CommandResult.unhandled();
            case EXPAND_TOOLBAR -> { orbBridge.expandFromOrb(); yield emit("⤢ Expanded", null); }
            case SHRINK_TOOLBAR -> { orbBridge.shrinkToOrb(); yield emit("● Orb mode", null); }
            case FULL_KEYBOARD -> { orbBridge.exitFloatingMode(); yield emit("⌨ Full keyboard", null); }
        };
    }

    private static CommandResult emit(String l, Runnable u) { try { orbBridge.showCommandFeedbackPill(l, u); } catch (Throwable e) { RamblerWaveformPrimitives.logWarningSafely(TAG, "showCommandFeedbackPill failed", e); } return new CommandResult(true, l, u != null, u); }
    private static boolean commitLineBreak(InputMethodService svc, EditorInfo info, String text) {
        if (RamblerTextPipeline.isSearchBarField(info) || RamblerTextPipeline.isSingleLineField(info)) return false;
        InputConnection ic = safeInputConnection(svc); if (ic == null) return false;
        try { batchEdit(ic, () -> ic.commitText(text, 1)); recordDictationCommit(info, text); return true; }
        catch (Throwable err) { RamblerWaveformPrimitives.logWarningSafely(TAG, "commitLineBreak failed", err); return false; }
    }
    private static boolean dispatchSendAction(InputMethodService svc, Object pcn, EditorInfo info) {
        int opts = info != null ? info.imeOptions : 0, act = opts & EditorInfo.IME_MASK_ACTION;
        boolean direct = (opts & EditorInfo.IME_FLAG_NO_ENTER_ACTION) == 0 && (act == EditorInfo.IME_ACTION_SEND || act == EditorInfo.IME_ACTION_GO || act == EditorInfo.IME_ACTION_DONE);
        if (direct && pcn != null && RamblerTextPipeline.dispatchVoiceCommandImeAction(pcn, act)) return true;
        InputConnection ic = safeInputConnection(svc); if (ic == null) return false;
        try {
            if (direct && ic.performEditorAction(act)) return true; long now = SystemClock.uptimeMillis();
            ic.sendKeyEvent(new KeyEvent(now, now, KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER, 0)); ic.sendKeyEvent(new KeyEvent(now, now, KeyEvent.ACTION_UP, KeyEvent.KEYCODE_ENTER, 0)); return true;
        } catch (Throwable err) { RamblerWaveformPrimitives.logWarningSafely(TAG, "dispatchSendAction failed", err); return false; }
    }
    private static boolean dispatchSearchAction(InputMethodService svc, Object pcn, int sa) {
        int eff = sa == EditorInfo.IME_ACTION_GO ? EditorInfo.IME_ACTION_GO : EditorInfo.IME_ACTION_SEARCH;
        if (pcn != null && RamblerTextPipeline.dispatchVoiceCommandImeAction(pcn, eff)) return true;
        InputConnection ic = safeInputConnection(svc); if (ic == null) return false;
        try { return ic.performEditorAction(eff); } catch (Throwable err) { RamblerWaveformPrimitives.logWarningSafely(TAG, "dispatchSearchAction failed", err); return false; }
    }

    static String normalizeCommandUtterance(String input) {
        if (input == null || input.isEmpty()) return ""; String nfc = Normalizer.normalize(input, Normalizer.Form.NFC);
        int st = 0, en = nfc.length(); while (st < en && isTrimPunct(nfc.charAt(st))) st++; while (en > st && isTrimPunct(nfc.charAt(en - 1))) en--;
        return st >= en ? "" : WHITESPACE_RUN.matcher(nfc.substring(st, en)).replaceAll(" ").toLowerCase(Locale.ROOT);
    }
    private static boolean isTrimPunct(char c) { return Character.isWhitespace(c) || c == '.' || c == '।' || c == ',' || c == '!'; }

    static int matchCommittedSuffixLength(String before, String target) {
        if (before == null || before.isEmpty() || target == null || target.isEmpty()) return 0; if (before.endsWith(target)) return target.length();
        int trail = 0; for (int i = before.length() - 1; i >= 0 && trail < 2 && isHorizontalSpace(before.charAt(i)); i--) trail++;
        String noTrail = trail > 0 ? before.substring(0, before.length() - trail) : null;
        if (noTrail != null && noTrail.endsWith(target)) return target.length() + trail;
        String trimmed = target.trim();
        if (!trimmed.isEmpty() && !trimmed.equals(target)) {
            boolean leadSp = Character.isWhitespace(target.charAt(0)); int len = matchTrimmedSuffix(before, trimmed, leadSp, 0);
            if (len > 0) return len; if (noTrail != null) return matchTrimmedSuffix(noTrail, trimmed, leadSp, trail);
        }
        return 0;
    }
    private static int matchTrimmedSuffix(String txt, String trim, boolean leadSp, int extra) {
        if (!txt.endsWith(trim)) return 0; int len = trim.length() + extra;
        if (leadSp && txt.length() > trim.length() && isHorizontalSpace(txt.charAt(txt.length() - trim.length() - 1))) len++;
        return len;
    }

    static int computeDeleteLastWordLength(CharSequence before) {
        if (before == null || before.length() == 0) return 0; int len = before.length(), i = len; char last = before.charAt(i - 1);
        if (last == '\n' || last == '\r') { i--; if (last == '\n' && i > 0 && before.charAt(i - 1) == '\r') i--; return len - i; }
        while (i > 0) { int cp = Character.codePointBefore(before, i); if (!isHorizontalSpaceCodePoint(cp)) break; i -= Character.charCount(cp); }
        if (i == 0 || before.charAt(i - 1) == '\n' || before.charAt(i - 1) == '\r') return len - i;
        while (i > 0) { int cp = Character.codePointBefore(before, i); if (isWordCodePoint(cp) || isHorizontalSpaceCodePoint(cp) || cp == '\n' || cp == '\r') break; i -= Character.charCount(cp); }
        while (i > 0) { int cp = Character.codePointBefore(before, i), cl = Character.charCount(cp); if (isWordCodePoint(cp) || ((cp == '\'' || cp == '\u2019' || cp == '-') && i - cl > 0 && isWordCodePoint(Character.codePointBefore(before, i - cl)))) i -= cl; else break; }
        int del = len - i; return del == 0 ? Character.charCount(Character.codePointBefore(before, len)) : del;
    }
    static int computeDeleteLastSentenceLength(CharSequence before) {
        if (before == null || before.length() == 0) return 0; int len = before.length(), i = len;
        while (i > 0 && isHorizontalSpace(before.charAt(i - 1))) i--; if (i == 0) return len;
        if (before.charAt(i - 1) == '\n') { i--; if (i > 0 && before.charAt(i - 1) == '\r') i--; return len - i; }
        while (i > 0 && isSentEnd(before.charAt(i - 1))) i--;
        while (i > 0 && isHorizontalSpace(before.charAt(i - 1))) i--;
        while (i > 0) { char c = before.charAt(i - 1); if (c == '.' || c == '।' || c == '?' || c == '!' || c == '\n') break; i--; }
        return len - i;
    }
    private static boolean isSentEnd(char c) { return c == '.' || c == '।' || c == '?' || c == '!' || c == '…'; }
    private static boolean isHorizontalSpace(char c) { return c == ' ' || c == '\t' || c == '\u00A0'; }
    private static boolean isHorizontalSpaceCodePoint(int cp) { return cp == ' ' || cp == '\t' || cp == '\u00A0' || (cp != '\n' && cp != '\r' && Character.isSpaceChar(cp)); }
    private static boolean isWordCodePoint(int cp) {
        if (Character.isLetterOrDigit(cp) || (cp >= 0x0980 && cp <= 0x09FF && cp != 0x09F7 && cp != 0x09FD)) return true;
        int t = Character.getType(cp); return t == Character.NON_SPACING_MARK || t == Character.COMBINING_SPACING_MARK || t == Character.ENCLOSING_MARK || cp == '\u200D' || cp == '\u200C' || cp == '_';
    }
}
