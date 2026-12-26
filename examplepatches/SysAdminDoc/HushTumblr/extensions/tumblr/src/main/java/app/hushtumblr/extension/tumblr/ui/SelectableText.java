/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushtumblr.extension.tumblr.ui;

import android.os.Build;
import android.os.Bundle;
import android.text.Selection;
import android.text.Spannable;
import android.text.Spanned;
import android.text.method.MovementMethod;
import android.text.style.ClickableSpan;
import android.view.ActionMode;
import android.view.GestureDetector;
import android.view.HapticFeedbackConstants;
import android.view.Menu;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.TextView;

import androidx.annotation.Nullable;

import java.lang.ref.WeakReference;
import java.text.BreakIterator;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;

import app.hushtumblr.extension.shared.Utils;
import app.hushtumblr.extension.shared.diagnostics.HookStatus;
import app.hushtumblr.extension.tumblr.settings.FamilyNames;
import app.hushtumblr.extension.tumblr.settings.PatchFamily;
import app.hushtumblr.extension.tumblr.settings.Settings;

/**
 * Select post text. Touching and holding a word in a post's text selects it, with Android's own
 * handles and toolbar: Copy, Share, Select all, and Translate where the phone has a translator.
 *
 * <p>Each paragraph of a post is a plain {@code TextView}. Tumblr gives it a touch listener of its
 * own, a gesture detector that opens links on a tap, likes the post on a double tap and on a long
 * press offers to copy the whole paragraph. That listener takes every touch down, so the text never
 * sees one and Android's own selection can't start. Two hooks in Tumblr's gesture code change that:
 *
 * <ul>
 *   <li>{@link #touch} is asked first about every touch the listener gets. It notes which post text
 *   a finger went down on, and once a long press here has started a selection it keeps the rest of
 *   that touch away from Tumblr's code and the text, which would otherwise clear the selection the
 *   moment the finger lifts.</li>
 *   <li>{@link #longPress} is asked first when the detector sees a long press. Off a link, it makes
 *   the paragraph selectable, selects the word under the finger and answers true, so Tumblr's own
 *   long press (the copy menu, or nothing on a blog) doesn't run. On a link Tumblr's link menu
 *   stays.</li>
 * </ul>
 *
 * <p>A paragraph stays as Tumblr made it until it's pressed, so taps, links, read more, double tap
 * to like and TalkBack are untouched. Once the selection is gone, or the paragraph leaves the screen,
 * it goes back the way it was.
 */
public final class SelectableText {
    /** The view ID Tumblr gives a paragraph's text in a post. Resource names are kept, so it can be looked up. */
    static final String TEXT_ID = "dashboard_blocks_text";

    /** The list class every feed is drawn in. Its name is kept. */
    static final String LIST = "androidx.recyclerview.widget.RecyclerView";

    /** What the diagnostic report counts. Fixed text only. */
    static final String SELECTED = "text selection started";

    /** Tumblr's ID for a post's text, once looked up: 0 until then, or when this build has none. */
    private static int textId;
    private static boolean textIdLooked;

    /** The post text the last finger went down on, and when, so a long press can be matched to it. */
    @Nullable
    private static WeakReference<View> pressed;
    private static long pressedAt;

    /** The post text whose long press started a selection, and that touch's down time, until it ends. */
    @Nullable
    private static WeakReference<View> holding;
    private static long holdingAt;

    /** The paragraphs made selectable here, each with what Tumblr had set on it. */
    private static final Map<TextView, Kept> made = new WeakHashMap<>();

    /**
     * Views above a paragraph that blocked focus for everything inside them, let through while a
     * paragraph is made selectable. The dashboard's post list sits in one (its fragment layout says
     * {@code blocksDescendants}), and without focus Android refuses a selection: "TextView does not
     * support text selection".
     */
    private static final Map<ViewGroup, Boolean> opened = new WeakHashMap<>();

    /** Puts a paragraph back as Tumblr made it when it leaves the screen. */
    private static final View.OnAttachStateChangeListener LEFT = new View.OnAttachStateChangeListener() {
        @Override
        public void onViewAttachedToWindow(View view) {
        }

        @Override
        public void onViewDetachedFromWindow(View view) {
            if (view instanceof TextView) restore((TextView) view);
        }
    };

    private SelectableText() {
    }

    /**
     * Injected first thing in Tumblr's touch handling for a post's parts, with its gesture
     * detector, the view and the event. Answers true to take the event, which Tumblr's code then
     * reports as handled without seeing it. Never throws.
     */
    public static boolean touch(@Nullable GestureDetector detector, @Nullable View view, @Nullable MotionEvent event) {
        try {
            if (event == null || view == null) return false;
            int action = event.getActionMasked();
            if (action == MotionEvent.ACTION_DOWN) {
                holding = null;
                if (view instanceof TextView && made.containsKey(view) && ((TextView) view).hasSelection()) {
                    // A touch on a paragraph with text selected only puts the selection away, the
                    // way a tap does on any selected text.
                    pressed = null;
                    view.clearFocus();
                    restore((TextView) view);
                    holding = new WeakReference<>(view);
                    holdingAt = event.getDownTime();
                    return true;
                }
                if (on() && isPostText(view)) {
                    pressed = new WeakReference<>(view);
                    pressedAt = event.getDownTime();
                } else {
                    pressed = null;
                }
                return false;
            }
            WeakReference<View> held = holding;
            if (held == null || held.get() != view || event.getDownTime() != holdingAt) return false;
            if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                holding = null;
                // Tumblr's detector hears the touch called off, so its next one starts clean and
                // this one is never taken as a tap.
                if (detector != null) {
                    MotionEvent cancel = MotionEvent.obtain(event);
                    cancel.setAction(MotionEvent.ACTION_CANCEL);
                    detector.onTouchEvent(cancel);
                    cancel.recycle();
                }
                view.setPressed(false);
            }
            return true;
        } catch (Throwable failure) {
            holding = null;
            HookStatus.threw(FamilyNames.SELECT_POST_TEXT, "touch", failure);
            return false;
        }
    }

    /**
     * Injected first thing where Tumblr's gesture detector reports a long press, with the touch
     * down that started it. Answers true when it started a selection, and Tumblr's own long press
     * is skipped. Never throws.
     */
    public static boolean longPress(@Nullable MotionEvent down) {
        try {
            WeakReference<View> last = pressed;
            View view = last == null ? null : last.get();
            if (down == null || !(view instanceof TextView) || down.getDownTime() != pressedAt || !on()) return false;
            TextView text = (TextView) view;
            if (!select(text, down.getX(), down.getY())) return false;
            holding = new WeakReference<>(view);
            holdingAt = pressedAt;
            HookStatus.counted(FamilyNames.SELECT_POST_TEXT, SELECTED);
            return true;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.SELECT_POST_TEXT, "long press", failure);
            return false;
        }
    }

    /**
     * Selects the word at ({@code x}, {@code y}) in {@code text}, its own coordinates, and opens
     * Android's selection toolbar. False, with the text left as it was, on a link or when nothing
     * could be selected.
     */
    static boolean select(TextView text, float x, float y) {
        CharSequence shown = text.getText();
        if (!(shown instanceof Spanned) || shown.length() == 0 || !text.isEnabled() || text.getLayout() == null) return false;
        int offset = text.getOffsetForPosition(x, y);
        if (offset < 0 || onLink((Spanned) shown, offset)) return false;
        int[] word = word(shown, offset, text.getTextLocale());
        if (word == null) return false;
        makeSelectable(text);
        openFocus(text);
        ViewGroup list = enclosingList(text);
        boolean started = false;
        try {
            hold(list, true);
            // Focus first, while the list can't scroll: a list scrolls a newly focused child fully
            // into view, which would pull a paragraph half off the screen away from the finger.
            text.requestFocus();
            Bundle range = new Bundle();
            range.putInt(AccessibilityNodeInfo.ACTION_ARGUMENT_SELECTION_START_INT, word[0]);
            range.putInt(AccessibilityNodeInfo.ACTION_ARGUMENT_SELECTION_END_INT, word[1]);
            // Android's own route to a selection with its handles and toolbar on a selectable text.
            // Without focus it only paints the word and never shows handles or a toolbar.
            started = text.performAccessibilityAction(AccessibilityNodeInfo.ACTION_SET_SELECTION, range)
                    && text.hasSelection() && text.isFocused();
        } finally {
            hold(list, false);
        }
        if (!started) {
            // Nothing half done stays behind: no painted word, and Tumblr's own long press runs.
            CharSequence now = text.getText();
            if (now instanceof Spannable) Selection.removeSelection((Spannable) now);
            restore(text);
            return false;
        }
        // The rest of this touch is the selection's: the list doesn't scroll away under it.
        ViewParent parent = text.getParent();
        if (parent != null) parent.requestDisallowInterceptTouchEvent(true);
        text.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
        return true;
    }

    /**
     * Whether {@code offset} is on a link or anything else Tumblr's text reacts to, counted the way
     * Android's link handling counts it: a span reaching the offset from either side.
     */
    static boolean onLink(Spanned text, int offset) {
        return text.getSpans(offset, offset, ClickableSpan.class).length > 0;
    }

    /**
     * The word at {@code offset} in {@code text}, as start and end, by the language's own word
     * breaks. On a space or a mark it's the word before it, or failing that what's there. Null for
     * empty text.
     */
    @Nullable
    static int[] word(CharSequence text, int offset, @Nullable Locale locale) {
        int length = text.length();
        if (length == 0) return null;
        int at = Math.max(0, Math.min(offset, length - 1));
        BreakIterator words = BreakIterator.getWordInstance(locale == null ? Locale.getDefault() : locale);
        words.setText(text.toString());
        int end = words.following(at);
        if (end == BreakIterator.DONE) end = length;
        int start = words.preceding(end);
        if (start == BreakIterator.DONE) start = 0;
        if (!wordy(text, start, end) && start > 0) {
            int before = words.preceding(start);
            if (before != BreakIterator.DONE && wordy(text, before, start)) {
                end = start;
                start = before;
            }
        }
        return start < end ? new int[] {start, end} : null;
    }

    /** Whether the text from {@code start} to {@code end} holds a letter or a digit. */
    private static boolean wordy(CharSequence text, int start, int end) {
        for (int i = start; i < end; i++) if (Character.isLetterOrDigit(text.charAt(i))) return true;
        return false;
    }

    /** Makes {@code text} selectable, keeping Tumblr's way through it so its links still work. */
    private static void makeSelectable(TextView text) {
        if (made.containsKey(text) || text.isTextSelectable()) return;
        Kept kept = new Kept(text);
        text.setTextIsSelectable(true);
        // Selecting swaps in Android's arrow key method. Tumblr's is a link method, which selects too.
        if (kept.method != null && kept.method.canSelectArbitrarily()) text.setMovementMethod(kept.method);
        text.setCustomSelectionActionModeCallback(new Ended(text));
        text.addOnAttachStateChangeListener(LEFT);
        made.put(text, kept);
    }

    /** Puts {@code text} back as Tumblr made it, if it was made selectable here. */
    static void restore(TextView text) {
        Kept kept = made.remove(text);
        if (kept == null) return;
        text.removeOnAttachStateChangeListener(LEFT);
        text.setCustomSelectionActionModeCallback(null);
        text.setTextIsSelectable(false);
        text.setMovementMethod(kept.method);
        // Both calls above set these their own way; TalkBack reads them, so they go back exactly.
        text.setClickable(kept.clickable);
        text.setLongClickable(kept.longClickable);
        text.setFocusableInTouchMode(kept.focusableInTouchMode);
        if (made.isEmpty()) closeFocus(text);
    }

    /**
     * Lets focus through every view above {@code text} that blocks it for its insides, until the
     * last selectable paragraph goes back ({@link #closeFocus}). Only the paragraph asks for focus.
     */
    private static void openFocus(TextView text) {
        for (ViewParent parent = text.getParent(); parent instanceof ViewGroup; parent = parent.getParent()) {
            ViewGroup group = (ViewGroup) parent;
            if (group.getDescendantFocusability() == ViewGroup.FOCUS_BLOCK_DESCENDANTS) {
                group.setDescendantFocusability(ViewGroup.FOCUS_AFTER_DESCENDANTS);
                opened.put(group, Boolean.TRUE);
            }
        }
    }

    /** Blocks focus again where {@link #openFocus} let it through, and takes it off {@code text}. */
    private static void closeFocus(TextView text) {
        if (opened.isEmpty()) return;
        for (ViewGroup group : opened.keySet()) group.setDescendantFocusability(ViewGroup.FOCUS_BLOCK_DESCENDANTS);
        opened.clear();
        // Nothing under those views kept focus in Tumblr's own app, so the paragraph doesn't either.
        if (text.isFocused()) text.clearFocus();
    }

    /** Whether {@code text} was made selectable here and hasn't been put back yet. */
    static boolean isMadeSelectable(TextView text) {
        return made.containsKey(text);
    }

    /** Whether {@code view} is the text of a post's paragraph, by Tumblr's own view ID. */
    static boolean isPostText(View view) {
        if (!(view instanceof TextView)) return false;
        if (!textIdLooked) {
            textId = view.getResources().getIdentifier(TEXT_ID, "id", view.getContext().getPackageName());
            textIdLooked = true;
        }
        return textId != 0 && view.getId() == textId;
    }

    /** Lets a test name the view ID a post's text has, as Tumblr's resources would. */
    static void useTextIdForTests(int id) {
        textId = id;
        textIdLooked = id != 0;
        pressed = null;
        holding = null;
    }

    /** The list {@code view} sits in, or null. */
    @Nullable
    static ViewGroup enclosingList(View view) {
        for (ViewParent parent = view.getParent(); parent instanceof ViewGroup; parent = parent.getParent()) {
            for (Class<?> type = parent.getClass(); type != null && type != ViewGroup.class; type = type.getSuperclass()) {
                if (LIST.equals(type.getName())) return (ViewGroup) parent;
            }
        }
        return null;
    }

    /** Keeps {@code list} from scrolling while {@code on}. Android 10 and up, where that's a public call. */
    private static void hold(@Nullable ViewGroup list, boolean on) {
        if (list != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) list.suppressLayout(on);
    }

    private static boolean on() {
        if (!Utils.settingsReady() || !PatchFamily.Capability.POST_TEXT_SELECTION.installed()) return false;
        HookStatus.invoked(FamilyNames.SELECT_POST_TEXT);
        return Settings.SELECT_POST_TEXT.get();
    }

    /** What Tumblr had set on a paragraph before it was made selectable. */
    private static final class Kept {
        @Nullable
        final MovementMethod method;
        final boolean clickable;
        final boolean longClickable;
        final boolean focusableInTouchMode;

        Kept(TextView text) {
            method = text.getMovementMethod();
            clickable = text.isClickable();
            longClickable = text.isLongClickable();
            focusableInTouchMode = text.isFocusableInTouchMode();
        }
    }

    /** Hears Android's selection toolbar close, and puts the text back once nothing is selected. */
    private static final class Ended implements ActionMode.Callback {
        private final WeakReference<TextView> text;

        Ended(TextView text) {
            this.text = new WeakReference<>(text);
        }

        @Override
        public boolean onCreateActionMode(ActionMode mode, Menu menu) {
            return true;
        }

        @Override
        public boolean onPrepareActionMode(ActionMode mode, Menu menu) {
            return false;
        }

        @Override
        public boolean onActionItemClicked(ActionMode mode, MenuItem item) {
            return false;
        }

        @Override
        public void onDestroyActionMode(ActionMode mode) {
            TextView shown = text.get();
            if (shown != null) shown.post(new Settle(shown));
        }
    }

    /**
     * Runs once a toolbar has closed. The toolbar also closes and opens again while a handle is
     * dragged, so the text keeps its selection then; with nothing selected, or focus gone, it goes back.
     */
    private static final class Settle implements Runnable {
        private final WeakReference<TextView> text;

        Settle(TextView text) {
            this.text = new WeakReference<>(text);
        }

        @Override
        public void run() {
            try {
                TextView shown = text.get();
                if (shown != null && (!shown.hasSelection() || !shown.isFocused())) restore(shown);
            } catch (Throwable failure) {
                HookStatus.threw(FamilyNames.SELECT_POST_TEXT, "restore", failure);
            }
        }
    }
}
