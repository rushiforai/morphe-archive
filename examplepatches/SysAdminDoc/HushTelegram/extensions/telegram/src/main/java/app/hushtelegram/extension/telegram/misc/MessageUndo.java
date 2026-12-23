/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import android.os.SystemClock;
import android.text.Editable;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.text.style.SuggestionSpan;
import android.view.ActionMode;
import android.view.Menu;
import android.view.MenuItem;
import android.view.inputmethod.BaseInputConnection;
import android.widget.EditText;

import java.util.ArrayDeque;

import app.hushtelegram.extension.shared.L10n;
import app.hushtelegram.extension.shared.Utils;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.telegram.settings.FamilyNames;
import app.hushtelegram.extension.telegram.settings.Settings;

/**
 * Undo and Redo in the text menu of the message box and captions. Android keeps a history of its own
 * for Ctrl+Z, but as plain letters, and drops it each time Telegram sets the box's text, as it does
 * when a message is sent. This one keeps what was taken out as it looked, with its formatting and
 * custom emoji, and lives in memory only, with the box it belongs to.
 *
 * <p>It starts over when the box moves to another chat or starts or stops editing a message, so what
 * was typed in one place never comes back in another.
 */
final class MessageUndo implements TextWatcher, ActionMode.Callback {
    static final int UNDO = 0x48544d70;
    static final int REDO = 0x48544d71;

    /** Undo and Redo's places in Android's own text menu, in front of Cut. */
    private static final int FIRST = 2;
    /** After Telegram's items, with something selected: what's done with the selection comes first. */
    private static final int LAST = 990;

    private static final int MAX_STEPS = 100;
    /** The most characters all steps hold together. */
    private static final int MAX_KEPT = 50_000;
    /** Typing on after a stop this long is a step of its own. */
    static final long PAUSE_MS = 2_000;
    /** More than this at once was pasted, not typed. */
    private static final int TYPED_AT_ONCE = 32;

    /** Put [removed] back where [length] characters from [start] are now. */
    private static final class Step {
        final int start;
        final CharSequence removed;
        final int length;
        final long at;

        Step(int start, CharSequence removed, int length, long at) {
            this.start = start;
            this.removed = removed;
            this.length = length;
            this.at = at;
        }

        int end() {
            return start + length;
        }
    }

    /** A change on its way: Android tells what goes before it's gone, and what came once it's there. */
    private static final class Change {
        final CharSequence text;
        final CharSequence removed;
        final int length;
        /** The first one since the box moved to another chat. */
        final boolean moved;

        Change(CharSequence text, CharSequence removed, boolean moved) {
            this.text = text;
            this.removed = removed;
            this.length = text.length();
            this.moved = moved;
        }
    }

    /** An undo or a redo is putting text back, which nothing else should take for typing. */
    private static boolean applying;

    static boolean applying() {
        return applying;
    }

    private final EditText box;
    private final boolean selecting;
    private final History history;

    /** What the box's two menus and its watcher share. */
    private static final class History {
        final ArrayDeque<Step> undo = new ArrayDeque<>();
        final ArrayDeque<Step> redo = new ArrayDeque<>();
        Object place;
        Change change;

        void forget() {
            undo.clear();
            redo.clear();
            change = null;
        }
    }

    private MessageUndo(EditText box, boolean selecting, History history) {
        this.box = box;
        this.selecting = selecting;
        this.history = history;
    }

    /** Watches [box] and adds to its two text menus. Off, both only pass on what they're asked. */
    static void watch(EditText box) {
        MessageUndo atCursor = new MessageUndo(box, false, new History());
        box.addTextChangedListener(atCursor);
        box.setCustomInsertionActionModeCallback(atCursor);
        box.setCustomSelectionActionModeCallback(new MessageUndo(box, true, atCursor.history));
    }

    private static boolean on() {
        return Utils.settingsReady() && Settings.MESSAGE_UNDO.get();
    }

    // ---- What's typed ----------------------------------------------------------------------------

    @Override
    public void beforeTextChanged(CharSequence text, int start, int count, int after) {
        if (applying) return;
        history.change = null;
        try {
            int kind = on() ? MessageBox.kind(box) : MessageBox.OTHER;
            if (kind == MessageBox.OTHER) {
                history.forget();
                history.place = null;
                return;
            }
            Object place = MessageBox.place(box, kind);
            boolean moved = history.place != null && !history.place.equals(place);
            history.place = place;
            if (moved) history.forget();
            history.change = new Change(text, copy(text, start, start + count), moved);
        } catch (Throwable failure) {
            history.forget();
            HookStatus.threw(FamilyNames.NORMAL_PASTE, "undo", failure);
        }
    }

    @Override
    public void onTextChanged(CharSequence text, int start, int before, int count) {
        if (applying) return;
        Change change = history.change;
        history.change = null;
        if (change == null) return;
        try {
            int same = Math.min(before, count);
            int from = 0;
            while (from < same && change.removed.charAt(from) == text.charAt(start + from)) from++;
            // Never between the two halves of one emoji.
            if (from > 0 && Character.isHighSurrogate(text.charAt(start + from - 1))) from--;
            int back = 0;
            while (back < same - from && change.removed.charAt(before - 1 - back) == text.charAt(start + count - 1 - back)) back++;
            if (back > 0 && Character.isLowSurrogate(text.charAt(start + count - back))) back--;
            int added = count - from - back;
            CharSequence removed = change.removed.subSequence(from, before - back);
            if (added == 0 && removed.length() == 0) return;
            // Telegram set a new text rather than changed the one there.
            boolean set = change.text != text;
            if (set && (change.moved || MessageBox.kind(box) == MessageBox.VIEWER_CAPTION || change.length == 0 && history.undo.isEmpty())) {
                // A text set as the box moves is the other chat's going and this one's draft coming. The photo
                // viewer's one box goes from photo to photo, and a draft that comes back was never typed here.
                history.forget();
                return;
            }
            history.redo.clear();
            add(new Step(start + from, removed, added, SystemClock.uptimeMillis()), text, set);
        } catch (Throwable failure) {
            history.forget();
            HookStatus.threw(FamilyNames.NORMAL_PASTE, "undo", failure);
        }
    }

    @Override
    public void afterTextChanged(Editable text) {}

    private void add(Step step, CharSequence text, boolean set) {
        ArrayDeque<Step> steps = history.undo;
        Step last = steps.peekLast();
        Step both = last == null || set || step.at - last.at > PAUSE_MS ? null : joined(last, step, text);
        if (both != null) steps.removeLast();
        steps.addLast(both != null ? both : step);
        int kept = 0;
        for (Step each : steps) kept += each.removed.length();
        while (steps.size() > MAX_STEPS || kept > MAX_KEPT && steps.size() > 1) kept -= steps.removeFirst().removed.length();
    }

    /** [step] as part of [last]: the same word typed on, or more deleted beside what was just deleted. Null when it's a step of its own. */
    private static Step joined(Step last, Step step, CharSequence text) {
        if (step.removed.length() == 0) {
            boolean typed = step.length <= TYPED_AT_ONCE && last.length > 0 && last.end() == step.start;
            if (!typed || Character.isWhitespace(text.charAt(step.start - 1)) && !Character.isWhitespace(text.charAt(step.start))) return null;
            return new Step(last.start, last.removed, last.length + step.length, step.at);
        }
        if (step.length > 0 || last.length > 0) return null;
        if (step.start + step.removed.length() == last.start) {
            return new Step(step.start, both(step.removed, last.removed), 0, step.at);
        }
        return step.start == last.start ? new Step(step.start, both(last.removed, step.removed), 0, step.at) : null;
    }

    private static CharSequence both(CharSequence first, CharSequence second) {
        SpannableStringBuilder all = new SpannableStringBuilder(first);
        all.append(second);
        widen(all, second, first.length());
        return all;
    }

    /** Part of [text] with its formatting, without the marks a keyboard puts on the word it's still working on. */
    static CharSequence copy(CharSequence text, int start, int end) {
        if (start == end) return "";
        SpannableStringBuilder part = new SpannableStringBuilder(text, start, end);
        for (Object span : part.getSpans(0, part.length(), Object.class)) {
            // A spelling mark belongs to the checker's own round over the text, and it makes new ones.
            boolean keyboards = (part.getSpanFlags(span) & Spanned.SPAN_COMPOSING) != 0 || span instanceof SuggestionSpan
                    || span.getClass().getName().equals("android.text.style.SpellCheckSpan");
            if (keyboards) part.removeSpan(span);
        }
        return part;
    }

    /**
     * Formatting that reached over what was removed is still on the text beside it, and a text takes
     * each span only once. So it grows back over the part of it that returned with [part] at [at].
     */
    private static void widen(Editable text, CharSequence part, int at) {
        if (!(part instanceof Spanned)) return;
        Spanned spans = (Spanned) part;
        for (Object span : spans.getSpans(0, part.length(), Object.class)) {
            int start = text.getSpanStart(span);
            int end = text.getSpanEnd(span);
            int from = at + spans.getSpanStart(span);
            int to = at + spans.getSpanEnd(span);
            if (start < 0 || from == to || start <= from && end >= to) continue;
            text.setSpan(span, Math.min(start, from), Math.max(end, to), text.getSpanFlags(span));
        }
    }

    // ---- The two items ---------------------------------------------------------------------------

    @Override
    public boolean onCreateActionMode(ActionMode mode, Menu menu) {
        try {
            // An edited text has a watcher's say first, but a chat can change without one.
            if (on() && (!history.undo.isEmpty() || !history.redo.isEmpty()) && here()) {
                int order = selecting ? LAST : FIRST;
                if (!history.undo.isEmpty() && menu.findItem(UNDO) == null) menu.add(Menu.NONE, UNDO, order, L10n.t("Undo"));
                if (!history.redo.isEmpty() && menu.findItem(REDO) == null) menu.add(Menu.NONE, REDO, order + 1, L10n.t("Redo"));
            }
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.NORMAL_PASTE, "undo menu", failure);
        }
        // A box takes one callback for each of its two menus, so the translation's items come in here too.
        TranslateTyped.addItems(box, menu, (selecting ? LAST : FIRST) + 2);
        return true;
    }

    @Override
    public boolean onPrepareActionMode(ActionMode mode, Menu menu) {
        return true;
    }

    @Override
    public boolean onActionItemClicked(ActionMode mode, MenuItem item) {
        int id = item.getItemId();
        if (TranslateTyped.clicked(box, id)) {
            mode.finish();
            return true;
        }
        if (id != UNDO && id != REDO) return false;
        try {
            // An item left in an open menu after the switch went off is still ours, and does nothing.
            if (on() && here()) step(id == UNDO);
            mode.finish();
        } catch (Throwable failure) {
            history.forget();
            HookStatus.threw(FamilyNames.NORMAL_PASTE, "undo", failure);
            Utils.showToastShort(L10n.t("Couldn't change the text."));
        }
        return true;
    }

    @Override
    public void onDestroyActionMode(ActionMode mode) {}

    /** Whether the box is still where the history is from. If not, the history goes. */
    private boolean here() {
        int kind = MessageBox.kind(box);
        if (kind != MessageBox.OTHER && MessageBox.place(box, kind).equals(history.place)) return true;
        history.forget();
        return false;
    }

    /** Takes the last step back, or makes the last one taken back again. */
    private void step(boolean back) {
        ArrayDeque<Step> from = back ? history.undo : history.redo;
        Step step = from.pollLast();
        Editable text = box.getText();
        if (step == null || text == null) return;
        if (step.end() > text.length()) {
            history.forget();
            return;
        }
        Step again = new Step(step.start, copy(text, step.start, step.end()), step.removed.length(), 0);
        int expected = text.length() - step.length + step.removed.length();
        applying = true;
        box.beginBatchEdit();
        try {
            BaseInputConnection.removeComposingSpans(text);
            text.replace(step.start, step.end(), step.removed);
            widen(text, step.removed, step.start);
        } finally {
            box.endBatchEdit();
            applying = false;
        }
        text = box.getText();
        if (text.length() != expected || !TextUtils.regionMatches(text, step.start, step.removed, 0, step.removed.length())) {
            // Something else had a say in what went in, so the other steps no longer fit.
            history.forget();
            return;
        }
        (back ? history.redo : history.undo).addLast(again);
        box.setSelection(step.start + step.removed.length());
        HookStatus.counted(FamilyNames.NORMAL_PASTE, back ? "undo" : "redo");
    }
}
