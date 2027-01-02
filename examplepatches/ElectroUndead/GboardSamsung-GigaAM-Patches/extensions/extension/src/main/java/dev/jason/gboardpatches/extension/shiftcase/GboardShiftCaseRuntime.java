package dev.jason.gboardpatches.extension.shiftcase;

import android.content.Context;
import android.content.ContextWrapper;
import android.inputmethodservice.InputMethodService;
import android.os.Build;
import android.os.SystemClock;
import android.text.Editable;
import android.text.InputType;
import android.text.Selection;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.ExtractedText;
import android.view.inputmethod.ExtractedTextRequest;
import android.view.inputmethod.InputConnection;
import android.widget.EditText;

import java.util.Locale;

import dev.jason.gboardpatches.extension.diagnostics.GboardLogManager;
import dev.jason.gboardpatches.extension.spacebargesture.GboardSpacebarCursorSender;
import dev.jason.gboardpatches.extension.spacebargesture.GboardSpacebarGestureState;
import dev.jason.gboardpatches.extension.spacebargesture.GboardSpacebarKeyHitTester;
import dev.jason.gboardpatches.extension.spacebargesture.GboardSpacebarLanguageNavigator;
import dev.jason.gboardpatches.extension.textshortcuts.GboardTextShortcutsRuntime;

/**
 * SwiftKey-style post-word Shift tap handler.
 * When tapping Shift with no active selection while the cursor is at the end of or inside a word,
 * capitalizes the word or cycles its case (word -> Word -> WORD -> word) without toggling Shift.
 */
public final class GboardShiftCaseRuntime {
    private static final long MAX_TAP_DURATION_MS = 420L;
    private static final int PROBE_CHARS = 64;

    private static final ThreadLocal<Boolean> REPLAYING =
            ThreadLocal.withInitial(() -> Boolean.FALSE);

    private static int trackingPointerId = MotionEvent.INVALID_POINTER_ID;
    private static boolean interceptingDown = false;
    private static MotionEvent savedDownEvent;
    private static float downRawX;
    private static float downRawY;
    private static long downTimeMs;

    private GboardShiftCaseRuntime() {
    }

    public static final class WordBounds {
        public final int leftLen;
        public final int rightLen;
        public final String word;

        public WordBounds(int leftLen, int rightLen, String word) {
            this.leftLen = leftLen;
            this.rightLen = rightLen;
            this.word = word;
        }
    }

    public static boolean onHolderTouch(View holder, MotionEvent event) {
        if (Boolean.TRUE.equals(REPLAYING.get()) || holder == null || event == null) {
            return false;
        }
        if (dev.jason.gboardpatches.extension.textshortcuts.GboardTextShortcutsQuickAddOverlay
                .isActive()) {
            resetTracking();
            return false;
        }
        Context context = holder.getContext();
        if (!GboardShiftCaseSettings.isEnabled(context)) {
            resetTracking();
            return false;
        }

        int action = event.getActionMasked();
        switch (action) {
            case MotionEvent.ACTION_DOWN: {
                resetTracking();
                float rawX = event.getRawX();
                float rawY = event.getRawY();
                View key = GboardSpacebarKeyHitTester.findSoftKeyViewAt(holder, rawX, rawY);
                if (isShiftSoftKeyView(key)) {
                    trackingPointerId = event.getPointerId(0);
                    downRawX = rawX;
                    downRawY = rawY;
                    downTimeMs = event.getEventTime();
                    String mode = GboardShiftCaseSettings.getMode(context);
                    if (canApplyShiftCase(holder, mode)) {
                        interceptingDown = true;
                        savedDownEvent = MotionEvent.obtain(event);
                        return true;
                    }
                }
                return false;
            }
            case MotionEvent.ACTION_POINTER_DOWN: {
                if (interceptingDown) {
                    replaySavedDown(holder);
                    resetTracking();
                    return false;
                }
                resetTracking();
                return false;
            }
            case MotionEvent.ACTION_MOVE: {
                if (trackingPointerId == MotionEvent.INVALID_POINTER_ID) {
                    return false;
                }
                int idx = event.findPointerIndex(trackingPointerId);
                if (idx < 0) {
                    if (interceptingDown) {
                        replaySavedDown(holder);
                    }
                    resetTracking();
                    return false;
                }
                float slop = ViewConfiguration.get(context).getScaledTouchSlop();
                float dx = getRawX(event, idx) - downRawX;
                float dy = getRawY(event, idx) - downRawY;
                if (dx * dx + dy * dy > slop * slop) {
                    if (interceptingDown) {
                        replaySavedDown(holder);
                    }
                    resetTracking();
                    return false;
                }
                return interceptingDown;
            }
            case MotionEvent.ACTION_CANCEL: {
                resetTracking();
                return false;
            }
            case MotionEvent.ACTION_UP: {
                if (trackingPointerId == MotionEvent.INVALID_POINTER_ID) {
                    return false;
                }
                int idx = event.findPointerIndex(trackingPointerId);
                long elapsed = event.getEventTime() - downTimeMs;
                boolean wasIntercepting = interceptingDown;
                MotionEvent downCopy = savedDownEvent;
                savedDownEvent = null;
                resetTracking();
                if (idx < 0 || elapsed > MAX_TAP_DURATION_MS) {
                    if (wasIntercepting && downCopy != null) {
                        dispatchReplayedEvent(holder, downCopy);
                        downCopy.recycle();
                    }
                    return false;
                }
                String mode = GboardShiftCaseSettings.getMode(context);
                if (tryApplyShiftCase(holder, mode)) {
                    if (downCopy != null) {
                        downCopy.recycle();
                    } else {
                        dispatchSyntheticCancel(holder, event);
                    }
                    return true;
                }
                if (wasIntercepting && downCopy != null) {
                    dispatchReplayedEvent(holder, downCopy);
                    downCopy.recycle();
                }
                return false;
            }
            default:
                return false;
        }
    }

    public static boolean isShiftSoftKeyView(View softKeyView) {
        if (softKeyView == null) {
            return false;
        }
        int keycode = GboardSpacebarKeyHitTester.extractPressKeycode(softKeyView);
        if (keycode == KeyEvent.KEYCODE_SHIFT_LEFT || keycode == KeyEvent.KEYCODE_SHIFT_RIGHT) {
            return true;
        }
        if (keycode == KeyEvent.KEYCODE_SPACE
                || keycode == KeyEvent.KEYCODE_DEL
                || keycode == KeyEvent.KEYCODE_ENTER) {
            return false;
        }
        int id = softKeyView.getId();
        if (id != View.NO_ID) {
            try {
                String entry = softKeyView.getResources().getResourceEntryName(id);
                if (entry != null && entry.toLowerCase(Locale.ROOT).contains("shift")) {
                    return true;
                }
            } catch (Throwable ignored) {
            }
        }
        CharSequence desc = softKeyView.getContentDescription();
        if (desc != null) {
            String lower = desc.toString().toLowerCase(Locale.ROOT);
            return lower.contains("shift")
                    || lower.contains("caps")
                    || lower.contains("верхний регистр")
                    || lower.contains("заглавн");
        }
        return false;
    }

    private static boolean canApplyShiftCase(View holder, String mode) {
        InputMethodService service = resolveInputMethodService(holder);
        Locale locale = resolveActiveLocale(service, holder.getContext());
        boolean selectionOnly = GboardShiftCaseSettings.isSelectionOnly(holder.getContext());

        EditText internalEditor = findVisibleInternalImeEditor(holder);
        if (internalEditor != null) {
            if (isPasswordInputType(internalEditor.getInputType())) {
                return false;
            }
            Editable editable = internalEditor.getText();
            if (editable == null) {
                return false;
            }
            int selStart = Selection.getSelectionStart(editable);
            int selEnd = Selection.getSelectionEnd(editable);
            if (selStart < 0) {
                return false;
            }
            if (selectionOnly) {
                if (selStart == selEnd) {
                    return false;
                }
                int start = Math.min(selStart, selEnd);
                int end = Math.max(selStart, selEnd);
                String selectedText = editable.subSequence(start, end).toString();
                String transformed = transformWordCase(selectedText, mode, locale);
                return transformed != null && !transformed.equals(selectedText);
            }
            if (selStart != selEnd) {
                return false;
            }
            CharSequence before = editable.subSequence(Math.max(0, selStart - PROBE_CHARS), selStart);
            CharSequence after = editable.subSequence(selStart, Math.min(editable.length(), selStart + PROBE_CHARS));
            WordBounds bounds = extractWordAroundCursor(before, after);
            if (bounds == null) {
                return false;
            }
            String transformed = transformWordCase(bounds.word, mode, locale);
            return transformed != null && !transformed.equals(bounds.word);
        }

        if (service == null) {
            return false;
        }
        EditorInfo editorInfo = service.getCurrentInputEditorInfo();
        if (GboardTextShortcutsRuntime.isPasswordEditor(editorInfo)) {
            return false;
        }
        InputConnection ic = service.getCurrentInputConnection();
        if (ic == null) {
            return false;
        }
        CharSequence selected = ic.getSelectedText(0);
        if (selectionOnly) {
            if (selected == null || selected.length() == 0) {
                return false;
            }
            String selectedText = selected.toString();
            String transformed = transformWordCase(selectedText, mode, locale);
            return transformed != null && !transformed.equals(selectedText);
        }
        if (selected != null && selected.length() > 0) {
            return false;
        }
        CharSequence before = ic.getTextBeforeCursor(PROBE_CHARS, 0);
        CharSequence after = ic.getTextAfterCursor(PROBE_CHARS, 0);
        WordBounds bounds = extractWordAroundCursor(before, after);
        if (bounds == null) {
            return false;
        }
        String transformed = transformWordCase(bounds.word, mode, locale);
        return transformed != null && !transformed.equals(bounds.word);
    }

    private static boolean tryApplyShiftCase(View holder, String mode) {
        InputMethodService service = resolveInputMethodService(holder);
        Locale locale = resolveActiveLocale(service, holder.getContext());
        boolean selectionOnly = GboardShiftCaseSettings.isSelectionOnly(holder.getContext());

        EditText internalEditor = findVisibleInternalImeEditor(holder);
        if (internalEditor != null) {
            if (isPasswordInputType(internalEditor.getInputType())) {
                return false;
            }
            Editable editable = internalEditor.getText();
            if (editable == null) {
                return false;
            }
            int selStart = Selection.getSelectionStart(editable);
            int selEnd = Selection.getSelectionEnd(editable);
            if (selStart < 0) {
                return false;
            }
            if (selectionOnly) {
                if (selStart == selEnd) {
                    return false;
                }
                int start = Math.min(selStart, selEnd);
                int end = Math.max(selStart, selEnd);
                String selectedText = editable.subSequence(start, end).toString();
                String transformed = transformWordCase(selectedText, mode, locale);
                if (transformed == null || transformed.equals(selectedText)) {
                    return false;
                }
                editable.replace(start, end, transformed);
                internalEditor.setSelection(start, Math.min(editable.length(), start + transformed.length()));
                return true;
            }
            if (selStart != selEnd) {
                return false;
            }
            CharSequence before = editable.subSequence(Math.max(0, selStart - PROBE_CHARS), selStart);
            CharSequence after = editable.subSequence(selStart, Math.min(editable.length(), selStart + PROBE_CHARS));
            WordBounds bounds = extractWordAroundCursor(before, after);
            if (bounds == null) {
                return false;
            }
            String transformed = transformWordCase(bounds.word, mode, locale);
            if (transformed == null || transformed.equals(bounds.word)) {
                return false;
            }
            int start = selStart - bounds.leftLen;
            int end = selStart + bounds.rightLen;
            editable.replace(start, end, transformed);
            int targetSel = Math.min(editable.length(), start + bounds.leftLen);
            internalEditor.setSelection(targetSel);
            return true;
        }

        if (service == null) {
            return false;
        }
        EditorInfo editorInfo = service.getCurrentInputEditorInfo();
        if (GboardTextShortcutsRuntime.isPasswordEditor(editorInfo)) {
            return false;
        }
        InputConnection ic = service.getCurrentInputConnection();
        if (ic == null) {
            return false;
        }
        CharSequence selected = ic.getSelectedText(0);
        if (selectionOnly) {
            if (selected == null || selected.length() == 0) {
                return false;
            }
            String selectedText = selected.toString();
            String transformed = transformWordCase(selectedText, mode, locale);
            if (transformed == null || transformed.equals(selectedText)) {
                return false;
            }
            int absStart = -1;
            try {
                ExtractedText extracted = ic.getExtractedText(new ExtractedTextRequest(), 0);
                if (extracted != null && extracted.selectionStart >= 0 && extracted.selectionEnd >= 0) {
                    int startOffset = Math.max(0, extracted.startOffset);
                    absStart = startOffset + Math.min(extracted.selectionStart, extracted.selectionEnd);
                }
            } catch (Throwable ignored) {
            }
            ic.beginBatchEdit();
            try {
                ic.commitText(transformed, 1);
                if (absStart >= 0) {
                    ic.setSelection(absStart, absStart + transformed.length());
                }
            } finally {
                ic.endBatchEdit();
            }
            return true;
        }
        if (selected != null && selected.length() > 0) {
            return false;
        }
        CharSequence before = ic.getTextBeforeCursor(PROBE_CHARS, 0);
        CharSequence after = ic.getTextAfterCursor(PROBE_CHARS, 0);
        WordBounds bounds = extractWordAroundCursor(before, after);
        if (bounds == null) {
            return false;
        }
        String transformed = transformWordCase(bounds.word, mode, locale);
        if (transformed == null || transformed.equals(bounds.word)) {
            return false;
        }
        ReplacementPlan plan = buildReplacementPlan(bounds, transformed);
        int origCursor = -1;
        if (plan.deleteAfter > 0) {
            try {
                ExtractedText extracted = ic.getExtractedText(new ExtractedTextRequest(), 0);
                if (extracted != null
                        && extracted.startOffset >= 0
                        && extracted.selectionStart >= 0
                        && extracted.selectionStart == extracted.selectionEnd) {
                    origCursor = extracted.startOffset + extracted.selectionStart;
                }
            } catch (Throwable ignored) {
            }
        }
        boolean restoredWithSelection = false;
        ic.beginBatchEdit();
        try {
            ic.finishComposingText();
            ic.deleteSurroundingText(plan.deleteBefore, plan.deleteAfter);
            ic.commitText(plan.commitText, 1);
            if (plan.deleteAfter > 0 && origCursor >= 0) {
                int targetCursor = Math.max(0, origCursor - bounds.leftLen + plan.targetLeftOffset);
                restoredWithSelection = ic.setSelection(targetCursor, targetCursor);
            }
        } finally {
            ic.endBatchEdit();
        }
        if (plan.deleteAfter > 0 && !restoredWithSelection && plan.stepsBackCodePoints > 0) {
            moveCursorLeftInChunks(ic, plan.stepsBackCodePoints);
        }
        if (GboardLogManager.isEnabled()) {
            GboardLogManager.log(
                    "ShiftCase",
                    "apply mode=" + mode
                            + " left=" + bounds.leftLen
                            + " right=" + bounds.rightLen
                            + " delB=" + plan.deleteBefore
                            + " delA=" + plan.deleteAfter
                            + " origCursor=" + origCursor
                            + " selRestored=" + restoredWithSelection
                            + " stepsBack=" + plan.stepsBackCodePoints);
        }
        return true;
    }

    public static final class ReplacementPlan {
        public final int deleteBefore;
        public final int deleteAfter;
        public final String commitText;
        public final int targetLeftOffset;
        public final int stepsBackCodePoints;

        public ReplacementPlan(
                int deleteBefore,
                int deleteAfter,
                String commitText,
                int targetLeftOffset,
                int stepsBackCodePoints) {
            this.deleteBefore = deleteBefore;
            this.deleteAfter = deleteAfter;
            this.commitText = commitText;
            this.targetLeftOffset = targetLeftOffset;
            this.stepsBackCodePoints = stepsBackCodePoints;
        }
    }

    public static ReplacementPlan buildReplacementPlan(WordBounds bounds, String transformed) {
        String right = bounds.rightLen > 0 ? bounds.word.substring(bounds.leftLen) : "";
        if (transformed.length() >= right.length()
                && transformed.regionMatches(
                        transformed.length() - right.length(), right, 0, right.length())) {
            String commitLeft = transformed.substring(0, transformed.length() - right.length());
            return new ReplacementPlan(bounds.leftLen, 0, commitLeft, commitLeft.length(), 0);
        }
        int targetLeftOffset = Math.min(transformed.length(), bounds.leftLen);
        int stepsBack = countCodePoints(transformed, targetLeftOffset, transformed.length());
        return new ReplacementPlan(
                bounds.leftLen, bounds.rightLen, transformed, targetLeftOffset, stepsBack);
    }

    private static int countCodePoints(String text, int start, int end) {
        if (text == null || start >= end) {
            return 0;
        }
        int count = 0;
        int i = Math.max(0, start);
        int limit = Math.min(text.length(), end);
        while (i < limit) {
            i += Character.charCount(text.codePointAt(i));
            count++;
        }
        return count;
    }

    private static void moveCursorLeftInChunks(InputConnection ic, int totalSteps) {
        int remaining = totalSteps;
        while (remaining > 0) {
            int chunk = Math.min(remaining, GboardSpacebarGestureState.MAX_DPAD_STEPS_PER_MOVE);
            if (!GboardSpacebarCursorSender.sendHorizontalSteps(ic, -chunk)) {
                break;
            }
            remaining -= chunk;
        }
    }

    public static WordBounds extractWordAroundCursor(CharSequence before, CharSequence after) {
        if (before == null || before.length() == 0) {
            return null;
        }
        int bLen = before.length();
        int leftStart = bLen;
        while (leftStart > 0 && isWordChar(before.charAt(leftStart - 1))) {
            leftStart--;
        }
        while (leftStart < bLen && !Character.isLetter(before.charAt(leftStart))) {
            leftStart++;
        }
        int leftLen = bLen - leftStart;
        if (leftLen <= 0) {
            return null;
        }

        int aLen = after == null ? 0 : after.length();
        int rightEnd = 0;
        while (rightEnd < aLen && isWordChar(after.charAt(rightEnd))) {
            rightEnd++;
        }
        while (rightEnd > 0 && !Character.isLetter(after.charAt(rightEnd - 1))) {
            rightEnd--;
        }

        String left = before.subSequence(leftStart, bLen).toString();
        String right = rightEnd > 0 ? after.subSequence(0, rightEnd).toString() : "";
        String word = left + right;
        if (!hasCaseLetters(word)) {
            return null;
        }
        return new WordBounds(leftLen, rightEnd, word);
    }

    public static String transformWordCase(String word, String mode, Locale locale) {
        if (word == null || word.isEmpty() || !hasCaseLetters(word)) {
            return word;
        }
        Locale loc = locale == null ? Locale.ROOT : locale;
        String lower = word.toLowerCase(loc);
        String upper = word.toUpperCase(loc);
        String capitalized = capitalizeFirstLetter(lower, loc);

        if (GboardShiftCaseSettings.MODE_CAPITALIZE.equals(mode)) {
            return word.equals(capitalized) ? word : capitalized;
        }

        // Cycle: lowercase/mixed -> Capitalized -> ALL_UPPER -> lowercase
        boolean isAllUpper = word.equals(upper) && !word.equals(lower);
        boolean isCapitalized = word.equals(capitalized);
        if (isAllUpper) {
            return lower;
        }
        if (isCapitalized) {
            return upper.equals(capitalized) ? lower : upper;
        }
        return capitalized;
    }

    private static String capitalizeFirstLetter(String lower, Locale locale) {
        int len = lower.length();
        for (int i = 0; i < len; ) {
            int cp = lower.codePointAt(i);
            int charCount = Character.charCount(cp);
            if (Character.isLetter(cp)) {
                String head = lower.substring(0, i);
                String first = lower.substring(i, i + charCount).toUpperCase(locale);
                String tail = lower.substring(i + charCount);
                return head + first + tail;
            }
            i += charCount;
        }
        return lower;
    }

    private static boolean hasCaseLetters(String word) {
        for (int i = 0; i < word.length(); ) {
            int cp = word.codePointAt(i);
            if (Character.isLetter(cp)
                    && (Character.isLowerCase(cp) || Character.isUpperCase(cp) || Character.isTitleCase(cp))) {
                return true;
            }
            i += Character.charCount(cp);
        }
        return false;
    }

    private static boolean isWordChar(char ch) {
        return Character.isLetter(ch) || ch == '\'' || ch == '\u2019' || ch == '-';
    }

    private static Locale resolveActiveLocale(InputMethodService service, Context fallback) {
        try {
            String tag = GboardSpacebarLanguageNavigator.resolveCurrentLanguageTag(service);
            if (tag != null && !tag.isEmpty()) {
                return Locale.forLanguageTag(tag);
            }
        } catch (Throwable ignored) {
        }
        if (fallback != null) {
            return fallback.getResources().getConfiguration().getLocales().get(0);
        }
        return Locale.getDefault();
    }

    private static void resetTracking() {
        trackingPointerId = MotionEvent.INVALID_POINTER_ID;
        interceptingDown = false;
        if (savedDownEvent != null) {
            savedDownEvent.recycle();
            savedDownEvent = null;
        }
        downRawX = 0f;
        downRawY = 0f;
        downTimeMs = 0L;
    }

    private static void replaySavedDown(View holder) {
        MotionEvent copy = savedDownEvent;
        savedDownEvent = null;
        if (copy != null) {
            dispatchReplayedEvent(holder, copy);
            copy.recycle();
        }
    }

    private static void dispatchReplayedEvent(View holder, MotionEvent event) {
        REPLAYING.set(Boolean.TRUE);
        try {
            holder.dispatchTouchEvent(event);
        } finally {
            REPLAYING.remove();
        }
    }

    private static float getRawX(MotionEvent event, int pointerIndex) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            try {
                return event.getRawX(pointerIndex);
            } catch (Throwable ignored) {
            }
        }
        return event.getRawX();
    }

    private static float getRawY(MotionEvent event, int pointerIndex) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            try {
                return event.getRawY(pointerIndex);
            } catch (Throwable ignored) {
            }
        }
        return event.getRawY();
    }

    private static void dispatchSyntheticCancel(View holder, MotionEvent sourceEvent) {
        MotionEvent cancel = MotionEvent.obtain(sourceEvent);
        cancel.setAction(MotionEvent.ACTION_CANCEL);
        REPLAYING.set(Boolean.TRUE);
        try {
            holder.dispatchTouchEvent(cancel);
        } finally {
            REPLAYING.remove();
            cancel.recycle();
        }
    }

    private static InputMethodService resolveInputMethodService(View holder) {
        if (holder == null) return null;
        Context ctx = holder.getContext();
        while (ctx instanceof ContextWrapper wrapper) {
            if (ctx instanceof InputMethodService ims) {
                return ims;
            }
            ctx = wrapper.getBaseContext();
        }
        return ctx instanceof InputMethodService ims ? ims : null;
    }

    private static EditText findVisibleInternalImeEditor(View holder) {
        if (holder == null) return null;
        View root = holder.getRootView();
        if (root == null) return null;
        View focused = root.findFocus();
        if (focused instanceof EditText et && et.isShown()) {
            return et;
        }
        return findFirstVisibleEditText(root);
    }

    private static EditText findFirstVisibleEditText(View view) {
        if (view == null || !view.isShown()) return null;
        if (view instanceof EditText et) return et;
        if (view instanceof ViewGroup group) {
            for (int i = 0; i < group.getChildCount(); i++) {
                EditText found = findFirstVisibleEditText(group.getChildAt(i));
                if (found != null) return found;
            }
        }
        return null;
    }

    private static boolean isPasswordInputType(int inputType) {
        int clazz = inputType & InputType.TYPE_MASK_CLASS;
        int variation = inputType & InputType.TYPE_MASK_VARIATION;
        if (clazz == InputType.TYPE_CLASS_TEXT) {
            return variation == InputType.TYPE_TEXT_VARIATION_PASSWORD
                    || variation == InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD
                    || variation == InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD;
        }
        if (clazz == InputType.TYPE_CLASS_NUMBER) {
            return variation == InputType.TYPE_NUMBER_VARIATION_PASSWORD;
        }
        return false;
    }
}
