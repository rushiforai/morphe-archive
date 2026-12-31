package dev.jason.gboardpatches.extension.textshortcuts;

import android.content.ClipboardManager;
import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.inputmethodservice.InputMethodService;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.InputType;
import android.text.Layout;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.ActionMode;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.view.animation.DecelerateInterpolator;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;
import android.view.inputmethod.InputConnectionWrapper;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.lang.ref.WeakReference;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.diagnostics.GboardLogManager;
import dev.jason.gboardpatches.extension.settings.GboardSettingsText;

/**
 * Zero-Activity, zero-flicker in-IME overlay for quickly adding a Text Shortcut directly above
 * the active keyboard. Attaches a non-focusable {@link PopupWindow} to the IME decor window so
 * host-app focus never changes (no {@code onWindowHidden}/{@code onWindowShown} blink), and
 * binds Gboard's own {@code EditTextOnKeyboard} directly to the IME's internal input connection
 * provider so Shift, Caps Lock, auto-cap, suggestions, and cursor controls work natively.
 */
public final class GboardTextShortcutsQuickAddOverlay {
    private static final String EDIT_TEXT_ON_KEYBOARD_CLASS =
            "com.google.android.libraries.inputmethod.widgets.EditTextOnKeyboard";

    private static final int MIN_AVAILABLE_HEIGHT_DP = 220;
    private static final int CODE_GBOARD_DELETE = -10000;
    private static final int CODE_GBOARD_SWITCH_KEYBOARD = -10004;
    private static final int CODE_GBOARD_COMMIT_TEXT = -10009;
    private static final int CODE_GBOARD_NEXT_LANGUAGE = -10011;
    private static final int CODE_GBOARD_IME_PICKER = -10022;
    private static final int CODE_GBOARD_EMOJI = -10027;
    private static final int CODE_GBOARD_TYPING_PULSE = -10043;
    private static final int CODE_GBOARD_ONE_HANDED = -10057;
    private static final int CODE_GBOARD_NEXT_LANGUAGE_ALL_IMES = -10197;
    private static final int MAX_KEY_DIAG_LOGS_PER_SESSION = 25;
    private static final String DOCKED_KEYBOARD_TAG = ".keyboard-base-area.keyboard-outline";
    private static final String KEYBOARD_BASE_TAG_FRAGMENT = "keyboard-base-area";
    private static final String HEADER_HOLDER_ID_NAME = "keyboard_header_view_holder";

    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());
    private static final ActionMode.Callback NOOP_ACTION_MODE_CALLBACK = new ActionMode.Callback() {
        @Override public boolean onCreateActionMode(ActionMode mode, Menu menu) {
            return false;
        }
        @Override public boolean onPrepareActionMode(ActionMode mode, Menu menu) {
            return false;
        }
        @Override public boolean onActionItemClicked(ActionMode mode, MenuItem item) {
            return false;
        }
        @Override public void onDestroyActionMode(ActionMode mode) {
        }
    };

    private static volatile boolean active;
    private static volatile boolean nativeEditorBound;
    private static volatile int cachedHeaderHolderId;
    private static volatile Class<?> cachedNativeEditorServiceClass;
    private static volatile Class<?> cachedNativeEditorClass;
    private static volatile Method cachedNativeEditorSetter;
    private static volatile WeakReference<InputMethodService> activeServiceRef =
            new WeakReference<>(null);
    private static PopupWindow activePopup;
    private static View activeScrim;
    private static View activeCard;
    private static EditText activeShortcutInput;
    private static EditText activePhraseInput;
    private static EditText focusedField;
    private static boolean darkMode;
    private static boolean dismissingAnimated;
    private static boolean nativeEditorMode;
    private static int activePopupHeight;
    private static int keyDiagLogCount;
    private static WeakReference<View> layoutObservedDecorRef = new WeakReference<>(null);
    private static ViewTreeObserver.OnGlobalLayoutListener activeLayoutListener;

    static final class OverlayGeometry {
        final int popupHeight;
        final int topFrameOffset;
        final int keyboardScreenTop;
        final String source;

        OverlayGeometry(int popupHeight, int topFrameOffset, int keyboardScreenTop, String source) {
            this.popupHeight = popupHeight;
            this.topFrameOffset = topFrameOffset;
            this.keyboardScreenTop = keyboardScreenTop;
            this.source = source;
        }
    }

    private GboardTextShortcutsQuickAddOverlay() {
    }

    public static boolean isActive() {
        return active && activePopup != null && activePopup.isShowing();
    }

    public static EditText getFocusedField() {
        return isActive() ? focusedField : null;
    }

    /**
     * Shows the in-IME quick-add card above the keyboard. Returns {@code true} if shown (or
     * toggled closed), or {@code false} when the IME window does not have enough vertical space
     * above the keyboard (caller should fall back to {@link GboardTextShortcutsQuickAddActivity}).
     */
    public static boolean showOrToggle(InputMethodService service) {
        if (service == null) {
            logDiag("quickAdd skip: null service");
            return false;
        }
        if (isActive()) {
            dismissAnimated();
            return true;
        }
        if (activePopup != null) {
            dismissIfShowing();
        }
        try {
            Window imeWindow = service.getWindow() != null ? service.getWindow().getWindow() : null;
            View decorView = imeWindow != null ? imeWindow.getDecorView() : null;
            if (decorView == null || decorView.getWindowToken() == null) {
                logDiag("quickAdd fallback: decorView/token unavailable");
                return false;
            }
            OverlayGeometry geometry = resolveOverlayGeometry(service, decorView);
            int minHeightPx = dp(service, MIN_AVAILABLE_HEIGHT_DP);
            if (geometry.popupHeight < minHeightPx) {
                logDiag("quickAdd fallback: availableHeight=" + geometry.popupHeight
                        + " < min=" + minHeightPx
                        + " kbTop=" + geometry.keyboardScreenTop
                        + " topOffset=" + geometry.topFrameOffset
                        + " source=" + geometry.source);
                return false;
            }
            showPopup(service, decorView, geometry);
            logDiag("quickAdd overlay shown: height=" + geometry.popupHeight
                    + " kbTop=" + geometry.keyboardScreenTop
                    + " topOffset=" + geometry.topFrameOffset
                    + " source=" + geometry.source
                    + " nativeEditor=" + nativeEditorBound);
            return true;
        } catch (Throwable failure) {
            logDiag("quickAdd overlay error: " + failure.getClass().getSimpleName()
                    + ": " + failure.getMessage());
            dismissIfShowing();
            return false;
        }
    }

    public static void dismissIfShowing() {
        if (Looper.myLooper() != Looper.getMainLooper()) {
            MAIN_HANDLER.post(GboardTextShortcutsQuickAddOverlay::dismissIfShowing);
            return;
        }
        active = false;
        dismissingAnimated = false;
        detachLayoutListener();
        unbindNativeEditor();
        PopupWindow popup = activePopup;
        View scrim = activeScrim;
        View card = activeCard;
        clearActiveRefs();
        if (scrim != null) {
            scrim.animate().cancel();
        }
        if (card != null) {
            card.animate().cancel();
        }
        if (popup != null) {
            try {
                if (popup.isShowing()) {
                    popup.dismiss();
                }
            } catch (Throwable ignored) {
            }
        }
    }

    private static void dismissAnimated() {
        if (Looper.myLooper() != Looper.getMainLooper()) {
            MAIN_HANDLER.post(GboardTextShortcutsQuickAddOverlay::dismissAnimated);
            return;
        }
        if (dismissingAnimated) {
            return;
        }
        PopupWindow popup = activePopup;
        View scrim = activeScrim;
        View card = activeCard;
        if (popup == null || !popup.isShowing() || scrim == null || card == null) {
            dismissIfShowing();
            return;
        }
        active = false;
        dismissingAnimated = true;
        detachLayoutListener();
        unbindNativeEditor();
        scrim.setClickable(false);
        scrim.animate().cancel();
        card.animate().cancel();
        float shiftY = dp(scrim.getContext(), 8);
        card.animate()
                .alpha(0f)
                .scaleX(0.96f)
                .scaleY(0.96f)
                .translationY(shiftY)
                .setDuration(110L)
                .setInterpolator(new DecelerateInterpolator(1.5f))
                .start();
        scrim.animate()
                .alpha(0f)
                .setDuration(115L)
                .setInterpolator(new DecelerateInterpolator())
                .withEndAction(() -> {
                    if (activePopup == popup) {
                        clearActiveRefs();
                        dismissingAnimated = false;
                    }
                    try {
                        if (popup.isShowing()) {
                            popup.dismiss();
                        }
                    } catch (Throwable ignored) {
                    }
                })
                .start();
    }

    private static void clearActiveRefs() {
        activePopup = null;
        activeScrim = null;
        activeCard = null;
        activeShortcutInput = null;
        activePhraseInput = null;
        focusedField = null;
        activePopupHeight = 0;
        nativeEditorMode = false;
        activeServiceRef = new WeakReference<>(null);
    }

    private static void detachLayoutListener() {
        ViewTreeObserver.OnGlobalLayoutListener listener = activeLayoutListener;
        activeLayoutListener = null;
        View decor = layoutObservedDecorRef.get();
        layoutObservedDecorRef = new WeakReference<>(null);
        if (decor != null && listener != null) {
            try {
                ViewTreeObserver vto = decor.getViewTreeObserver();
                if (vto != null && vto.isAlive()) {
                    vto.removeOnGlobalLayoutListener(listener);
                }
            } catch (Throwable ignored) {
            }
        }
    }

    /**
     * Fallback key-event router used only when native {@code EditTextOnKeyboard} binding is
     * unavailable. When native binding is active, returns {@code false} immediately so Gboard's
     * own input pipeline (Shift, Caps Lock, auto-cap, suggestions, swipe, cursor) drives the
     * focused field directly.
     */
    public static boolean maybeHandleInputEvent(
            String actionTypeName,
            String payloadText,
            String pressText,
            int selectedCode) {
        return maybeHandleInputEvent(actionTypeName, null, payloadText, pressText, selectedCode);
    }

    public static boolean maybeHandleInputEvent(
            String actionTypeName,
            String intentionName,
            String payloadText,
            String pressText,
            int selectedCode) {
        if (!isActive() || nativeEditorMode || nativeEditorBound) {
            return false;
        }
        boolean handled = handleActiveEvent(
                actionTypeName, intentionName, payloadText, pressText, selectedCode);
        logKeyDiag(actionTypeName, intentionName, payloadText, pressText, selectedCode, handled);
        return handled;
    }

    private static boolean handleActiveEvent(
            String actionTypeName,
            String intentionName,
            String payloadText,
            String pressText,
            int selectedCode) {
        if (selectedCode < 0) {
            if (selectedCode == CODE_GBOARD_DELETE) {
                if (isRepeatOrPressAction(actionTypeName)) {
                    MAIN_HANDLER.post(GboardTextShortcutsQuickAddOverlay::applyBackspace);
                }
                return true;
            }
            if (isExplicitControlNegativeCode(selectedCode)) {
                return false;
            }
            boolean isTypingCarrier = isTypingNegativeCode(selectedCode, intentionName);
            if (!isTypingCarrier) {
                return false;
            }
            if (!isTextEmitAction(actionTypeName)) {
                // Consume DOWN/UP/gesture pulses on typing carriers so Gboard's preemptive
                // decoder never leaks characters into the host app behind the overlay.
                return true;
            }
            String resolved = resolveNegativeCodeText(actionTypeName, payloadText, pressText);
            if (resolved != null) {
                dispatchResolvedText(resolved);
            }
            return true;
        }

        // For non-negative codes, check an explicit text payload BEFORE Android KeyEvent constants.
        // Unicode codepoints like 's' (115 == KEYCODE_CAPS_LOCK), 'q' (113 == KEYCODE_CTRL_LEFT),
        // 'B' (66 == KEYCODE_ENTER), 'C' (67 == KEYCODE_DEL), '>' (62 == KEYCODE_SPACE),
        // '?' (63 == KEYCODE_SYM), and '9' (57 == KEYCODE_ALT_LEFT) collide with KeyEvent codes.
        if (payloadText != null && !payloadText.isEmpty()) {
            if (!isTextEmitAction(actionTypeName)) {
                return true;
            }
            dispatchResolvedText(payloadText);
            return true;
        }

        if (selectedCode == KeyEvent.KEYCODE_DEL) {
            if (isRepeatOrPressAction(actionTypeName)) {
                MAIN_HANDLER.post(GboardTextShortcutsQuickAddOverlay::applyBackspace);
            }
            return true;
        }
        if (selectedCode == KeyEvent.KEYCODE_DPAD_LEFT) {
            if (isRepeatOrPressAction(actionTypeName)) {
                MAIN_HANDLER.post(() -> moveCursor(-1));
            }
            return true;
        }
        if (selectedCode == KeyEvent.KEYCODE_DPAD_RIGHT) {
            if (isRepeatOrPressAction(actionTypeName)) {
                MAIN_HANDLER.post(() -> moveCursor(1));
            }
            return true;
        }
        if (isLayoutOrModifierKey(selectedCode)) {
            return false;
        }
        if (!isTextEmitAction(actionTypeName)) {
            return isTextIntention(intentionName);
        }
        String fallbackPress = "PRESS".equals(actionTypeName) || actionTypeName == null
                ? pressText
                : null;
        String resolvedText = resolveTypedText(null, fallbackPress, selectedCode);
        if (resolvedText == null) {
            return isTextIntention(intentionName);
        }
        dispatchResolvedText(resolvedText);
        return true;
    }

    static boolean isExplicitControlNegativeCode(int selectedCode) {
        return selectedCode == CODE_GBOARD_SWITCH_KEYBOARD
                || selectedCode == CODE_GBOARD_NEXT_LANGUAGE
                || selectedCode == CODE_GBOARD_NEXT_LANGUAGE_ALL_IMES
                || selectedCode == CODE_GBOARD_IME_PICKER
                || selectedCode == CODE_GBOARD_ONE_HANDED;
    }

    static boolean isTextIntention(String intentionName) {
        return "DECODE".equals(intentionName) || "COMMIT".equals(intentionName);
    }

    static boolean isTypingNegativeCode(int selectedCode, String intentionName) {
        if (isExplicitControlNegativeCode(selectedCode)) {
            return false;
        }
        return selectedCode == CODE_GBOARD_TYPING_PULSE
                || selectedCode == CODE_GBOARD_COMMIT_TEXT
                || selectedCode == CODE_GBOARD_EMOJI
                || isTextIntention(intentionName);
    }

    private static void logKeyDiag(
            String actionTypeName,
            String intentionName,
            String payloadText,
            String pressText,
            int selectedCode,
            boolean handled) {
        if (!GboardLogManager.isEnabled() || keyDiagLogCount >= MAX_KEY_DIAG_LOGS_PER_SESSION) {
            return;
        }
        keyDiagLogCount++;
        logDiag("quickAdd key: action=" + actionTypeName
                + " code=" + selectedCode
                + " intent=" + intentionName
                + " payloadLen=" + (payloadText == null ? -1 : payloadText.length())
                + " pressLen=" + (pressText == null ? -1 : pressText.length())
                + " handled=" + handled);
    }

    private static boolean isRepeatOrPressAction(String actionTypeName) {
        return "PRESS".equals(actionTypeName)
                || "LONG_PRESS".equals(actionTypeName)
                || "REPEAT".equals(actionTypeName)
                || actionTypeName == null;
    }

    private static boolean isTextEmitAction(String actionTypeName) {
        return "PRESS".equals(actionTypeName)
                || "LONG_PRESS".equals(actionTypeName)
                || "SLIDE_UP".equals(actionTypeName)
                || "SLIDE_DOWN".equals(actionTypeName)
                || "SLIDE_LEFT".equals(actionTypeName)
                || "SLIDE_RIGHT".equals(actionTypeName)
                || actionTypeName == null;
    }

    private static String resolveNegativeCodeText(
            String actionTypeName, String payloadText, String pressText) {
        if (payloadText != null && !payloadText.isEmpty()) {
            return payloadText;
        }
        if (("PRESS".equals(actionTypeName) || actionTypeName == null)
                && pressText != null && !pressText.isEmpty()) {
            return pressText;
        }
        return null;
    }

    private static void dispatchResolvedText(String resolvedText) {
        if ("\n".equals(resolvedText)) {
            MAIN_HANDLER.post(GboardTextShortcutsQuickAddOverlay::applyEnter);
            return;
        }
        if (" ".equals(resolvedText)) {
            MAIN_HANDLER.post(GboardTextShortcutsQuickAddOverlay::applySpace);
            return;
        }
        final String toInsert = resolvedText;
        MAIN_HANDLER.post(() -> insertText(toInsert));
    }

    static boolean isLayoutOrModifierKey(int selectedCode) {
        if (selectedCode < 0) {
            return selectedCode != CODE_GBOARD_DELETE
                    && selectedCode != CODE_GBOARD_COMMIT_TEXT
                    && selectedCode != CODE_GBOARD_EMOJI
                    && selectedCode != CODE_GBOARD_TYPING_PULSE;
        }
        switch (selectedCode) {
            case KeyEvent.KEYCODE_SHIFT_LEFT:
            case KeyEvent.KEYCODE_SHIFT_RIGHT:
            case KeyEvent.KEYCODE_CAPS_LOCK:
            case KeyEvent.KEYCODE_ALT_LEFT:
            case KeyEvent.KEYCODE_ALT_RIGHT:
            case KeyEvent.KEYCODE_CTRL_LEFT:
            case KeyEvent.KEYCODE_CTRL_RIGHT:
            case KeyEvent.KEYCODE_META_LEFT:
            case KeyEvent.KEYCODE_META_RIGHT:
            case KeyEvent.KEYCODE_LANGUAGE_SWITCH:
            case KeyEvent.KEYCODE_SYM:
            case KeyEvent.KEYCODE_SWITCH_CHARSET:
            case KeyEvent.KEYCODE_BACK:
                return true;
            default:
                return false;
        }
    }

    static boolean isBackspaceCode(int selectedCode) {
        return selectedCode == KeyEvent.KEYCODE_DEL || selectedCode == CODE_GBOARD_DELETE;
    }

    static String resolveTypedText(String payloadText, String pressText, int selectedCode) {
        if (payloadText != null && !payloadText.isEmpty()) {
            return payloadText;
        }
        if (selectedCode == KeyEvent.KEYCODE_ENTER || selectedCode == '\n') {
            return "\n";
        }
        if (selectedCode == KeyEvent.KEYCODE_SPACE || selectedCode == ' ') {
            return " ";
        }
        if (pressText != null && !pressText.isEmpty()) {
            return pressText;
        }
        if (selectedCode >= 32 && selectedCode <= 0x10FFFF && Character.isValidCodePoint(selectedCode)) {
            return new String(Character.toChars(selectedCode));
        }
        return null;
    }

    private static void applyBackspace() {
        EditText target = focusedField;
        if (target == null) {
            return;
        }
        Editable editable = target.getText();
        if (editable == null || editable.length() == 0) {
            return;
        }
        int start = Math.max(0, target.getSelectionStart());
        int end = Math.max(0, target.getSelectionEnd());
        if (start != end) {
            int lo = Math.min(start, end);
            int hi = Math.max(start, end);
            editable.delete(lo, hi);
            target.setSelection(lo);
        } else if (start > 0) {
            int prev = Character.offsetByCodePoints(editable, start, -1);
            editable.delete(prev, start);
            target.setSelection(prev);
        }
        target.invalidate();
    }

    private static void moveCursor(int delta) {
        EditText target = focusedField;
        if (target == null) {
            return;
        }
        Editable editable = target.getText();
        if (editable == null) {
            return;
        }
        int cur = target.getSelectionEnd();
        if (cur < 0) {
            cur = editable.length();
        }
        int next = Math.max(0, Math.min(editable.length(), cur + delta));
        target.setSelection(next);
        target.invalidate();
    }

    private static void applyEnter() {
        if (focusedField == activeShortcutInput && activePhraseInput != null) {
            setFocusedField(activePhraseInput);
            return;
        }
        insertText("\n");
    }

    private static void applySpace() {
        insertText(" ");
    }

    private static void insertText(String text) {
        EditText target = focusedField;
        if (target == null || text == null || text.isEmpty()) {
            return;
        }
        Editable editable = target.getText();
        if (editable == null) {
            return;
        }
        int start = target.getSelectionStart();
        int end = target.getSelectionEnd();
        if (start < 0 || end < 0) {
            start = editable.length();
            end = editable.length();
        }
        int lo = Math.min(start, end);
        int hi = Math.max(start, end);
        editable.replace(lo, hi, text);
        target.setSelection(Math.min(editable.length(), lo + text.length()));
        target.invalidate();
    }

    /**
     * Instantiates Gboard's own {@code EditTextOnKeyboard} when both the widget class and the
     * IME's {@code InputConnectionProvider} setter method ({@code void dY(Lpfs)} in Gboard 18.8.3)
     * are resolvable on {@code service}.
     */
    private static EditText tryCreateNativeEditText(InputMethodService service) {
        if (service == null) {
            return null;
        }
        try {
            ClassLoader cl = service.getClass().getClassLoader();
            if (cl == null) {
                return null;
            }
            Class<?> editorCls = Class.forName(EDIT_TEXT_ON_KEYBOARD_CLASS, false, cl);
            if (!EditText.class.isAssignableFrom(editorCls)) {
                return null;
            }
            Method setter = getOrResolveNativeEditorSetter(service.getClass(), editorCls);
            if (setter == null) {
                return null;
            }
            Constructor<?> ctor = editorCls.getConstructor(Context.class);
            Object instance = ctor.newInstance(service);
            if (instance instanceof EditText editText) {
                return editText;
            }
        } catch (Throwable failure) {
            logDiag("quickAdd nativeEditor unavailable: "
                    + failure.getClass().getSimpleName() + ": " + failure.getMessage());
        }
        return null;
    }

    private static Method getOrResolveNativeEditorSetter(
            Class<?> serviceClass, Class<?> editorClass) {
        if (cachedNativeEditorServiceClass == serviceClass
                && cachedNativeEditorClass == editorClass
                && cachedNativeEditorSetter != null) {
            return cachedNativeEditorSetter;
        }
        Method resolved = resolveNativeEditorSetter(serviceClass, editorClass);
        cachedNativeEditorServiceClass = serviceClass;
        cachedNativeEditorClass = editorClass;
        cachedNativeEditorSetter = resolved;
        logDiag("quickAdd nativeEditor resolver: service=" + serviceClass.getSimpleName()
                + " editor=" + editorClass.getSimpleName()
                + " setter=" + (resolved == null ? "null" : resolved.getName()));
        return resolved;
    }

    static Class<?> resolveInputConnectionProviderInterface(Class<?> editorClass) {
        if (editorClass == null) {
            return null;
        }
        for (Class<?> c = editorClass; c != null && c != Object.class; c = c.getSuperclass()) {
            for (Class<?> iface : c.getInterfaces()) {
                if (declaresCurrentInputConnection(iface)) {
                    return iface;
                }
            }
        }
        return null;
    }

    private static boolean declaresCurrentInputConnection(Class<?> iface) {
        for (Method m : iface.getMethods()) {
            if ("getCurrentInputConnection".equals(m.getName())
                    && m.getParameterCount() == 0
                    && InputConnection.class.isAssignableFrom(m.getReturnType())) {
                return true;
            }
        }
        return false;
    }

    static Method resolveNativeEditorSetter(Class<?> serviceClass, Class<?> editorClass) {
        if (serviceClass == null || editorClass == null) {
            return null;
        }
        Class<?> providerIface = resolveInputConnectionProviderInterface(editorClass);
        if (providerIface == null) {
            return null;
        }
        Method unique = null;
        int count = 0;
        for (Method m : serviceClass.getMethods()) {
            if (m.getReturnType() == void.class
                    && !Modifier.isStatic(m.getModifiers())
                    && !m.isSynthetic()
                    && m.getParameterCount() == 1
                    && m.getParameterTypes()[0] == providerIface) {
                if (unique == null || !unique.getName().equals(m.getName())) {
                    unique = m;
                    count++;
                }
            }
        }
        if (count == 1 && unique != null) {
            try {
                unique.setAccessible(true);
            } catch (Throwable ignored) {
            }
            return unique;
        }
        return null;
    }

    private static boolean bindNativeEditor(InputMethodService service, EditText editor) {
        if (service == null || editor == null || !nativeEditorMode) {
            return false;
        }
        Method setter = getOrResolveNativeEditorSetter(service.getClass(), editor.getClass());
        if (setter == null) {
            return false;
        }
        try {
            installSilentBackspaceWrapper(editor);
            setter.invoke(service, editor);
            nativeEditorBound = true;
            return true;
        } catch (Throwable failure) {
            logDiag("quickAdd nativeEditor bind failed: "
                    + failure.getClass().getSimpleName() + ": " + failure.getMessage());
            nativeEditorBound = false;
            return false;
        }
    }

    /**
     * Prevents {@code EditTextOnKeyboard}'s internal {@link InputConnectionWrapper} from forwarding
     * unhandled {@code ACTION_UP} {@code KEYCODE_DEL}/{@code KEYCODE_FORWARD_DEL} events to the
     * non-focusable {@link PopupWindow}'s {@code ViewRootImpl} (which otherwise logs
     * {@code Cancelling event (no window focus)} on every Backspace repeat tick).
     */
    private static void installSilentBackspaceWrapper(EditText editor) {
        if (editor == null) {
            return;
        }
        try {
            Method getIc = editor.getClass().getMethod("getCurrentInputConnection");
            Method getInfo = editor.getClass().getMethod("getCurrentInputEditorInfo");
            Object rawIc = getIc.invoke(editor);
            Object rawInfo = getInfo.invoke(editor);
            if (!(rawIc instanceof InputConnectionWrapper icWrapper)
                    || !(rawInfo instanceof EditorInfo editorInfo)) {
                return;
            }
            InputConnection baseIc = editor.onCreateInputConnection(editorInfo);
            if (baseIc != null) {
                icWrapper.setTarget(new SilentBackspaceInputConnection(baseIc));
            }
        } catch (Throwable ignored) {
        }
    }

    static final class SilentBackspaceInputConnection extends InputConnectionWrapper {
        SilentBackspaceInputConnection(InputConnection target) {
            super(target, false);
        }

        @Override
        public boolean sendKeyEvent(KeyEvent event) {
            if (event != null
                    && event.getAction() == KeyEvent.ACTION_UP
                    && (event.getKeyCode() == KeyEvent.KEYCODE_DEL
                    || event.getKeyCode() == KeyEvent.KEYCODE_FORWARD_DEL)) {
                return true;
            }
            return super.sendKeyEvent(event);
        }
    }

    private static void unbindNativeEditor() {
        if (activeShortcutInput != null) {
            activeShortcutInput.setActivated(false);
        }
        if (activePhraseInput != null) {
            activePhraseInput.setActivated(false);
        }
        if (!nativeEditorBound) {
            return;
        }
        nativeEditorBound = false;
        InputMethodService service = activeServiceRef.get();
        Method setter = cachedNativeEditorSetter;
        if (service == null || setter == null) {
            return;
        }
        try {
            setter.invoke(service, (Object) null);
        } catch (Throwable failure) {
            logDiag("quickAdd nativeEditor unbind failed: "
                    + failure.getClass().getSimpleName() + ": " + failure.getMessage());
        }
    }

    private static void showPopup(
            InputMethodService service, View decorView, OverlayGeometry geometry) {
        darkMode = (service.getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;

        int surfaceBg = darkMode ? Color.parseColor("#1D1F25") : Color.parseColor("#FFFFFF");
        int surfaceStroke = darkMode ? Color.parseColor("#2EFFFFFF") : Color.parseColor("#1A000000");
        int textPrimary = darkMode ? Color.parseColor("#F1F3F4") : Color.parseColor("#191C20");
        int textSecondary = darkMode ? Color.parseColor("#B0B6C2") : Color.parseColor("#5A6270");
        int hintColor = darkMode ? Color.parseColor("#8890A0") : Color.parseColor("#7D8696");
        int tonalBg = darkMode ? Color.parseColor("#263244") : Color.parseColor("#E4EBF7");
        int tonalFg = darkMode ? Color.parseColor("#EDF1F7") : Color.parseColor("#141820");
        int tonalStroke = darkMode ? Color.parseColor("#3B4C66") : Color.parseColor("#C7D6EE");
        int cancelBg = darkMode ? Color.parseColor("#C62828") : Color.parseColor("#D93025");
        int saveBg = darkMode ? Color.parseColor("#2979FF") : Color.parseColor("#0A66FF");
        int rippleColor = darkMode ? Color.parseColor("#3DFFFFFF") : Color.parseColor("#26000000");
        int scrimColor = darkMode ? 0x88000000 : 0x5C000000;

        int sidePad = dp(service, 20);
        // When topFrameOffset > 0 the PopupWindow already starts right below the status bar.
        int topPad = geometry.topFrameOffset > 0
                ? dp(service, 12)
                : resolveStatusBarHeight(service) + dp(service, 12);
        int bottomPad = dp(service, 12);

        FrameLayout scrim = new FrameLayout(service);
        scrim.setBackgroundColor(scrimColor);
        scrim.setPadding(sidePad, topPad, sidePad, bottomPad);
        scrim.setOnClickListener(v -> dismissAnimated());

        LinearLayout card = new LinearLayout(service);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setClickable(true);
        card.setFocusable(false);
        int cardPad = dp(service, 20);
        card.setPadding(cardPad, dp(service, 16), cardPad, dp(service, 16));
        GradientDrawable cardBg = new GradientDrawable();
        cardBg.setColor(surfaceBg);
        cardBg.setCornerRadius(dp(service, 26));
        cardBg.setStroke(dp(service, 1), surfaceStroke);
        card.setBackground(cardBg);
        card.setElevation(dp(service, 12));

        TextView titleView = new TextView(service);
        titleView.setText(text(service, R.string.gboard_text_shortcuts_add_title));
        titleView.setTextColor(textPrimary);
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18.5f);
        titleView.setTypeface(Typeface.DEFAULT_BOLD);
        LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        titleLp.bottomMargin = dp(service, 12);
        card.addView(titleView, titleLp);

        ScrollView scroll = new ScrollView(service);
        scroll.setVerticalScrollBarEnabled(false);

        LinearLayout form = new LinearLayout(service);
        form.setOrientation(LinearLayout.VERTICAL);

        TextView shortcutLabel = new TextView(service);
        shortcutLabel.setText(text(service, R.string.gboard_text_shortcuts_field_shortcut));
        shortcutLabel.setTextColor(textSecondary);
        shortcutLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        LinearLayout.LayoutParams sLabelLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        sLabelLp.bottomMargin = dp(service, 6);
        form.addView(shortcutLabel, sLabelLp);

        EditText shortcutInput = createField(
                service,
                text(service, R.string.gboard_text_shortcuts_field_shortcut_hint),
                textPrimary,
                hintColor,
                true);
        form.addView(shortcutInput, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView phraseLabel = new TextView(service);
        phraseLabel.setText(text(service, R.string.gboard_text_shortcuts_field_phrase));
        phraseLabel.setTextColor(textSecondary);
        phraseLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        LinearLayout.LayoutParams pLabelLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        pLabelLp.topMargin = dp(service, 10);
        pLabelLp.bottomMargin = dp(service, 6);
        form.addView(phraseLabel, pLabelLp);

        EditText phraseInput = createField(
                service,
                text(service, R.string.gboard_text_shortcuts_field_phrase_hint),
                textPrimary,
                hintColor,
                false);
        form.addView(phraseInput, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        boolean usingNativeEditors = !(shortcutInput instanceof OverlayEditText)
                && !(phraseInput instanceof OverlayEditText);

        shortcutInput.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_NEXT
                    || actionId == EditorInfo.IME_ACTION_DONE
                    || (event != null && event.getKeyCode() == KeyEvent.KEYCODE_ENTER)) {
                setFocusedField(phraseInput);
                return true;
            }
            return false;
        });

        int gap = dp(service, 10);

        LinearLayout utilityRow = new LinearLayout(service);
        utilityRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams utilityRowLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        utilityRowLp.topMargin = dp(service, 12);

        Button viewAllBtn = createPillButton(
                service,
                text(service, R.string.gboard_text_shortcuts_view_all),
                tonalBg, tonalFg, tonalStroke, rippleColor, 40);
        viewAllBtn.setOnClickListener(v -> {
            dismissIfShowing();
            GboardTextShortcutsRuntime.openFullSettings(service);
        });
        LinearLayout.LayoutParams viewAllLp = new LinearLayout.LayoutParams(0, dp(service, 40), 1f);
        viewAllLp.rightMargin = gap;
        utilityRow.addView(viewAllBtn, viewAllLp);

        Button pasteBtn = createPillButton(
                service,
                text(service, R.string.gboard_text_shortcuts_from_clipboard),
                tonalBg, tonalFg, tonalStroke, rippleColor, 40);
        pasteBtn.setOnClickListener(v -> {
            try {
                ClipboardManager cm =
                        (ClipboardManager) service.getSystemService(Context.CLIPBOARD_SERVICE);
                if (cm != null && cm.hasPrimaryClip() && cm.getPrimaryClip() != null
                        && cm.getPrimaryClip().getItemCount() > 0) {
                    CharSequence clip = cm.getPrimaryClip().getItemAt(0).coerceToText(service);
                    if (clip != null && clip.length() > 0) {
                        phraseInput.setText(clip);
                        phraseInput.setSelection(clip.length());
                        setFocusedField(phraseInput);
                    }
                }
            } catch (Throwable ignored) {
            }
        });
        utilityRow.addView(pasteBtn, new LinearLayout.LayoutParams(0, dp(service, 40), 1f));
        form.addView(utilityRow, utilityRowLp);

        LinearLayout primaryRow = new LinearLayout(service);
        primaryRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams primaryRowLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        primaryRowLp.topMargin = dp(service, 10);

        Button cancelBtn = createPillButton(
                service,
                text(service, R.string.gboard_patches_dialog_cancel),
                cancelBg, Color.WHITE, 0, rippleColor, 44);
        cancelBtn.setOnClickListener(v -> dismissAnimated());
        LinearLayout.LayoutParams cancelLp = new LinearLayout.LayoutParams(0, dp(service, 44), 1f);
        cancelLp.rightMargin = gap;
        primaryRow.addView(cancelBtn, cancelLp);

        Button saveBtn = createPillButton(
                service,
                text(service, R.string.gboard_text_shortcuts_save),
                saveBg, Color.WHITE, 0, rippleColor, 44);
        saveBtn.setOnClickListener(v -> {
            String s = shortcutInput.getText() == null
                    ? ""
                    : shortcutInput.getText().toString().trim();
            String p = phraseInput.getText() == null ? "" : phraseInput.getText().toString();
            if (!GboardTextShortcutsSettings.isValidShortcut(s)
                    || !GboardTextShortcutsSettings.isValidPhrase(p)) {
                Toast.makeText(
                        service,
                        text(service, R.string.gboard_text_shortcuts_invalid),
                        Toast.LENGTH_SHORT).show();
                return;
            }
            GboardTextShortcutsSettings.upsertEntry(service, null, s, p);
            dismissAnimated();
        });
        primaryRow.addView(saveBtn, new LinearLayout.LayoutParams(0, dp(service, 44), 1f));
        form.addView(primaryRow, primaryRowLp);

        scroll.addView(form);
        card.addView(scroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        FrameLayout.LayoutParams cardLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.CENTER);
        scrim.addView(card, cardLp);

        PopupWindow popup = new PopupWindow(
                scrim,
                ViewGroup.LayoutParams.MATCH_PARENT,
                geometry.popupHeight,
                false);
        popup.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        popup.setTouchable(true);
        popup.setOutsideTouchable(false);
        popup.setClippingEnabled(false);
        popup.setInputMethodMode(PopupWindow.INPUT_METHOD_NOT_NEEDED);
        popup.setAnimationStyle(0);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            popup.setTouchModal(false);
        }
        popup.setOnDismissListener(() -> {
            if (activePopup == popup) {
                active = false;
                dismissingAnimated = false;
                detachLayoutListener();
                unbindNativeEditor();
                clearActiveRefs();
            }
        });

        activeServiceRef = new WeakReference<>(service);
        nativeEditorMode = usingNativeEditors;
        nativeEditorBound = false;
        activeShortcutInput = shortcutInput;
        activePhraseInput = phraseInput;

        shortcutInput.setOnTouchListener((v, ev) -> {
            if (ev.getAction() == android.view.MotionEvent.ACTION_DOWN) {
                setFocusedField(shortcutInput);
            }
            return false;
        });
        phraseInput.setOnTouchListener((v, ev) -> {
            if (ev.getAction() == android.view.MotionEvent.ACTION_DOWN) {
                setFocusedField(phraseInput);
            }
            return false;
        });
        shortcutInput.setOnClickListener(v -> setFocusedField(shortcutInput));
        phraseInput.setOnClickListener(v -> setFocusedField(phraseInput));

        activePopup = popup;
        activeScrim = scrim;
        activeCard = card;
        activePopupHeight = geometry.popupHeight;
        keyDiagLogCount = 0;
        dismissingAnimated = false;
        active = true;

        scrim.setAlpha(0f);
        card.setAlpha(0f);
        card.setScaleX(0.95f);
        card.setScaleY(0.95f);
        card.setTranslationY(dp(service, 10));
        popup.showAtLocation(decorView, Gravity.TOP | Gravity.START, 0, 0);
        attachKeyboardHeightObserver(service, decorView, popup);
        setFocusedField(shortcutInput);

        scrim.animate()
                .alpha(1f)
                .setDuration(150L)
                .setInterpolator(new DecelerateInterpolator(1.5f))
                .start();
        card.animate()
                .alpha(1f)
                .scaleX(1f)
                .scaleY(1f)
                .translationY(0f)
                .setDuration(170L)
                .setInterpolator(new DecelerateInterpolator(2.0f))
                .start();
    }

    private static void attachKeyboardHeightObserver(
            InputMethodService service, View decorView, PopupWindow popup) {
        detachLayoutListener();
        int minHeightPx = dp(service, MIN_AVAILABLE_HEIGHT_DP);
        ViewTreeObserver.OnGlobalLayoutListener listener = () -> {
            if (!isActive() || activePopup != popup) {
                detachLayoutListener();
                return;
            }
            try {
                OverlayGeometry updated = resolveOverlayGeometry(service, decorView);
                if (updated.popupHeight >= minHeightPx
                        && Math.abs(updated.popupHeight - activePopupHeight) > 2) {
                    activePopupHeight = updated.popupHeight;
                    popup.update(0, 0, ViewGroup.LayoutParams.MATCH_PARENT, updated.popupHeight);
                }
            } catch (Throwable ignored) {
            }
        };
        try {
            ViewTreeObserver vto = decorView.getViewTreeObserver();
            if (vto != null && vto.isAlive()) {
                vto.addOnGlobalLayoutListener(listener);
                layoutObservedDecorRef = new WeakReference<>(decorView);
                activeLayoutListener = listener;
            }
        } catch (Throwable ignored) {
        }
    }

    private static EditText createField(
            InputMethodService service, String hint, int textColor, int hintColor, boolean singleLine) {
        EditText nativeEdit = tryCreateNativeEditText(service);
        EditText input = nativeEdit != null ? nativeEdit : new OverlayEditText(service);
        if (singleLine) {
            input.setSingleLine(true);
            input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
            input.setImeOptions(EditorInfo.IME_ACTION_NEXT | EditorInfo.IME_FLAG_NO_EXTRACT_UI);
        } else {
            input.setInputType(InputType.TYPE_CLASS_TEXT
                    | InputType.TYPE_TEXT_FLAG_MULTI_LINE
                    | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
            input.setImeOptions(EditorInfo.IME_FLAG_NO_EXTRACT_UI);
            input.setMinLines(2);
            input.setMaxLines(4);
            input.setGravity(Gravity.TOP | Gravity.START);
        }
        input.setHint(hint);
        input.setTextColor(textColor);
        input.setHintTextColor(hintColor);
        input.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
        input.setPadding(dp(service, 12), dp(service, 10), dp(service, 12), dp(service, 10));
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            input.setShowSoftInputOnFocus(false);
        }
        // Prevent Android/Samsung floating selection toolbar from attaching a nested PopupWindow
        // to our PopupWindow sub-panel token.
        input.setCustomSelectionActionModeCallback(NOOP_ACTION_MODE_CALLBACK);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            input.setCustomInsertionActionModeCallback(NOOP_ACTION_MODE_CALLBACK);
        }
        input.setCursorVisible(false);
        return input;
    }

    private static final class OverlayEditText extends EditText {
        private final Paint caretPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final float caretWidthPx;
        private final float caretInsetPx;

        OverlayEditText(Context context) {
            super(context);
            caretWidthPx = Math.max(2f, dp(context, 2));
            caretInsetPx = dp(context, 1);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            if (this != focusedField || !isShown()) {
                return;
            }
            try {
                Layout layout = getLayout();
                Editable editable = getText();
                if (layout == null || editable == null) {
                    return;
                }
                int sel = getSelectionEnd();
                if (sel < 0) {
                    sel = editable.length();
                }
                sel = Math.max(0, Math.min(editable.length(), sel));
                int line = layout.getLineForOffset(sel);
                float x = getTotalPaddingLeft() + layout.getPrimaryHorizontal(sel);
                float top = getTotalPaddingTop() + layout.getLineTop(line) + caretInsetPx;
                float bottom = getTotalPaddingTop() + layout.getLineBottom(line) - caretInsetPx;
                if (bottom > top) {
                    caretPaint.setColor(darkMode
                            ? Color.parseColor("#4B8BF5")
                            : Color.parseColor("#0A66FF"));
                    canvas.drawRect(x, top, x + caretWidthPx, bottom, caretPaint);
                }
            } catch (Throwable ignored) {
            }
        }
    }

    private static void setFocusedField(EditText field) {
        EditText previous = focusedField;
        focusedField = field;
        styleFieldBorder(activeShortcutInput, field == activeShortcutInput);
        styleFieldBorder(activePhraseInput, field == activePhraseInput);
        if (previous != null && previous != field) {
            previous.setCursorVisible(false);
            if (nativeEditorMode) {
                previous.setActivated(false);
            }
            previous.invalidate();
        }
        if (field != null) {
            field.setCursorVisible(true);
            field.requestFocus();
            Editable text = field.getText();
            if (text != null && field.getSelectionStart() < 0) {
                field.setSelection(text.length());
            }
            if (nativeEditorMode) {
                field.setActivated(true);
                if (previous != field || !nativeEditorBound) {
                    bindNativeEditor(activeServiceRef.get(), field);
                }
            }
            field.invalidate();
        }
    }

    private static void styleFieldBorder(EditText input, boolean activeField) {
        if (input == null) {
            return;
        }
        Context ctx = input.getContext();
        int bg = darkMode ? Color.parseColor("#272B34") : Color.parseColor("#F2F4F8");
        int stroke = activeField
                ? (darkMode ? Color.parseColor("#4B8BF5") : Color.parseColor("#0A66FF"))
                : (darkMode ? Color.parseColor("#3B4150") : Color.parseColor("#D5DCE6"));
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(bg);
        drawable.setCornerRadius(dp(ctx, 14));
        drawable.setStroke(dp(ctx, activeField ? 2 : 1), stroke);
        input.setBackground(drawable);
    }

    private static OverlayGeometry resolveOverlayGeometry(
            InputMethodService service, View decorView) {
        int dmHeight = service.getResources().getDisplayMetrics().heightPixels;
        int[] decorLoc = new int[2];
        decorView.getLocationOnScreen(decorLoc);
        int effectiveScreenHeight = Math.max(dmHeight, decorLoc[1] + decorView.getHeight());

        int topFrameOffset = resolveTopFrameOffset(decorView, decorLoc[1]);
        int fullSpanTolerance = dp(service, 80);

        int baseAreaTop = -1;
        View keyboardBase = findKeyboardBaseArea(decorView);
        if (keyboardBase != null && isCompactKeyboardContainer(
                keyboardBase, topFrameOffset, effectiveScreenHeight, fullSpanTolerance)) {
            int[] loc = new int[2];
            keyboardBase.getLocationOnScreen(loc);
            if (loc[1] > topFrameOffset && loc[1] < effectiveScreenHeight) {
                baseAreaTop = loc[1];
            }
        }

        int headerTop = -1;
        View headerHolder = findVisibleHeaderHolder(decorView);
        if (headerHolder != null) {
            int[] hLoc = new int[2];
            headerHolder.getLocationOnScreen(hLoc);
            if (hLoc[1] > topFrameOffset && hLoc[1] < effectiveScreenHeight) {
                headerTop = hLoc[1];
            }
            // If the Second Toolbar is mounted above keyboard_header_view_holder inside their
            // vertical LinearLayout parent, include it so the overlay sits cleanly above both.
            ViewParent parent = headerHolder.getParent();
            if (parent instanceof LinearLayout ll
                    && ll.getOrientation() == LinearLayout.VERTICAL
                    && isCompactKeyboardContainer(
                            ll, topFrameOffset, effectiveScreenHeight, fullSpanTolerance)) {
                int[] pLoc = new int[2];
                ll.getLocationOnScreen(pLoc);
                if (pLoc[1] > topFrameOffset && pLoc[1] < effectiveScreenHeight) {
                    headerTop = headerTop > 0 ? Math.min(headerTop, pLoc[1]) : pLoc[1];
                }
            }
        }

        int softKeyboardTop = -1;
        if (baseAreaTop <= 0 && headerTop <= 0) {
            softKeyboardTop = findTopmostSoftKeyboardViewTop(
                    decorView, topFrameOffset, effectiveScreenHeight);
        }

        int inputAreaTop = -1;
        int inputAreaHeight = 0;
        View inputArea = service.getWindow() != null
                ? service.getWindow().findViewById(android.R.id.inputArea)
                : null;
        if (inputArea != null && inputArea.getVisibility() == View.VISIBLE
                && inputArea.getHeight() > 0) {
            int[] loc = new int[2];
            inputArea.getLocationOnScreen(loc);
            inputAreaTop = loc[1];
            inputAreaHeight = inputArea.getHeight();
        }

        return computeOverlayGeometry(
                effectiveScreenHeight,
                topFrameOffset,
                baseAreaTop,
                headerTop,
                softKeyboardTop,
                inputAreaTop,
                inputAreaHeight,
                decorView.getHeight(),
                fullSpanTolerance);
    }

    static OverlayGeometry computeOverlayGeometry(
            int screenHeight,
            int topFrameOffset,
            int baseAreaTop,
            int headerTop,
            int softKeyboardTop,
            int inputAreaTop,
            int inputAreaHeight,
            int decorHeight,
            int fullSpanTolerancePx) {
        int safeTopOffset = Math.max(0, topFrameOffset);
        int chosenTop = -1;
        String source = "none";

        if (baseAreaTop > safeTopOffset && baseAreaTop < screenHeight) {
            chosenTop = baseAreaTop;
            source = "keyboard-base-area";
        }
        if (headerTop > safeTopOffset && headerTop < screenHeight) {
            if (chosenTop <= 0 || headerTop < chosenTop) {
                chosenTop = headerTop;
                source = baseAreaTop > 0 ? "keyboard-holder" : "keyboard-header";
            }
        }
        if (chosenTop <= 0 && softKeyboardTop > safeTopOffset && softKeyboardTop < screenHeight) {
            chosenTop = softKeyboardTop;
            source = "soft-keyboard-view";
        }
        if (chosenTop <= 0
                && inputAreaTop > safeTopOffset + fullSpanTolerancePx
                && inputAreaTop < screenHeight) {
            chosenTop = inputAreaTop;
            source = "inputArea-top";
        }
        if (chosenTop <= 0
                && inputAreaHeight > 0
                && inputAreaHeight < screenHeight - safeTopOffset - fullSpanTolerancePx) {
            chosenTop = screenHeight - inputAreaHeight;
            source = "inputArea-height";
        }
        if (chosenTop <= 0
                && decorHeight > 0
                && decorHeight < screenHeight - safeTopOffset - fullSpanTolerancePx) {
            chosenTop = screenHeight - decorHeight;
            source = "decor-height";
        }

        int available = chosenTop > safeTopOffset ? (chosenTop - safeTopOffset) : 0;
        return new OverlayGeometry(available, safeTopOffset, chosenTop, source);
    }

    private static boolean isCompactKeyboardContainer(
            View view, int topFrameOffset, int screenHeight, int fullSpanTolerancePx) {
        if (view == null || view.getVisibility() != View.VISIBLE || !view.isShown()) {
            return false;
        }
        int h = view.getHeight();
        return view.getWidth() > 0
                && h > 0
                && h < screenHeight - topFrameOffset - fullSpanTolerancePx;
    }

    private static int resolveTopFrameOffset(View decorView, int decorScreenTop) {
        try {
            Rect frame = new Rect();
            decorView.getWindowVisibleDisplayFrame(frame);
            if (frame.top > 0) {
                return frame.top;
            }
        } catch (Throwable ignored) {
        }
        int statusBar = resolveStatusBarHeight(decorView.getContext());
        if (decorScreenTop > 0 && decorScreenTop <= statusBar * 2) {
            return decorScreenTop;
        }
        return 0;
    }

    private static View findKeyboardBaseArea(View root) {
        View docked = findTaggedVisibleView(root, DOCKED_KEYBOARD_TAG, true);
        if (docked != null) {
            return docked;
        }
        return findTaggedVisibleView(root, KEYBOARD_BASE_TAG_FRAGMENT, false);
    }

    private static View findTaggedVisibleView(View view, String target, boolean exact) {
        if (view == null || view.getVisibility() != View.VISIBLE) {
            return null;
        }
        Object tag = view.getTag();
        if (tag instanceof String s
                && view.getWidth() > 0
                && view.getHeight() > 0
                && (exact ? target.equals(s) : s.contains(target))) {
            return view;
        }
        if (view instanceof ViewGroup group) {
            for (int i = 0; i < group.getChildCount(); i++) {
                View match = findTaggedVisibleView(group.getChildAt(i), target, exact);
                if (match != null) {
                    return match;
                }
            }
        }
        return null;
    }

    private static View findVisibleHeaderHolder(View root) {
        if (root == null) {
            return null;
        }
        int cachedId = cachedHeaderHolderId;
        if (cachedId != 0) {
            View found = root.findViewById(cachedId);
            if (found != null && found.getVisibility() == View.VISIBLE
                    && found.getHeight() > 0 && isHeaderHolderView(found)) {
                return found;
            }
        }
        return findHeaderHolderRecursive(root, 0);
    }

    private static View findHeaderHolderRecursive(View view, int depth) {
        if (view == null || depth > 20 || view.getVisibility() != View.VISIBLE) {
            return null;
        }
        if (view.getHeight() > 0 && isHeaderHolderView(view)) {
            cachedHeaderHolderId = view.getId();
            return view;
        }
        if (view instanceof ViewGroup group) {
            for (int i = 0; i < group.getChildCount(); i++) {
                View match = findHeaderHolderRecursive(group.getChildAt(i), depth + 1);
                if (match != null) {
                    return match;
                }
            }
        }
        return null;
    }

    private static boolean isHeaderHolderView(View view) {
        int id = view.getId();
        if (id == View.NO_ID) {
            return false;
        }
        try {
            return HEADER_HOLDER_ID_NAME.equals(view.getResources().getResourceEntryName(id));
        } catch (Resources.NotFoundException ignored) {
            return false;
        }
    }

    private static int findTopmostSoftKeyboardViewTop(
            View view, int topFrameOffset, int screenHeight) {
        if (view == null || view.getVisibility() != View.VISIBLE) {
            return -1;
        }
        int best = -1;
        String cls = view.getClass().getSimpleName();
        if (cls != null && cls.contains("SoftKeyboardView") && view.getHeight() > 0) {
            int[] loc = new int[2];
            view.getLocationOnScreen(loc);
            if (loc[1] > topFrameOffset && loc[1] < screenHeight) {
                best = loc[1];
            }
        }
        if (view instanceof ViewGroup group) {
            for (int i = 0; i < group.getChildCount(); i++) {
                int childTop = findTopmostSoftKeyboardViewTop(
                        group.getChildAt(i), topFrameOffset, screenHeight);
                if (childTop > 0 && (best <= 0 || childTop < best)) {
                    best = childTop;
                }
            }
        }
        return best;
    }

    private static int resolveStatusBarHeight(Context ctx) {
        int resId = ctx.getResources().getIdentifier("status_bar_height", "dimen", "android");
        return resId > 0 ? ctx.getResources().getDimensionPixelSize(resId) : dp(ctx, 28);
    }

    private static Button createPillButton(
            Context ctx,
            String label,
            int bgColor,
            int fgColor,
            int strokeColor,
            int rippleColor,
            int heightDp) {
        Button button = new Button(ctx);
        button.setText(label);
        button.setAllCaps(false);
        button.setSingleLine(true);
        button.setEllipsize(TextUtils.TruncateAt.END);
        button.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        button.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        button.setTextColor(fgColor);
        button.setGravity(Gravity.CENTER);
        button.setMinHeight(0);
        button.setMinimumHeight(0);
        button.setMinWidth(0);
        button.setMinimumWidth(0);
        button.setPadding(dp(ctx, 12), 0, dp(ctx, 12), 0);
        button.setStateListAnimator(null);
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(bgColor);
        if (strokeColor != 0) {
            shape.setStroke(Math.max(1, dp(ctx, 1)), strokeColor);
        }
        shape.setCornerRadius(dp(ctx, Math.max(12, heightDp / 2)));
        button.setBackground(new RippleDrawable(
                ColorStateList.valueOf(rippleColor), shape, shape));
        return button;
    }

    private static void logDiag(String message) {
        if (!GboardLogManager.isEnabled()) {
            return;
        }
        GboardLogManager.log("TextShortcuts", message);
    }

    private static String text(Context ctx, int resId) {
        return GboardSettingsText.get(ctx, resId);
    }

    private static int dp(Context ctx, int value) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, value, ctx.getResources().getDisplayMetrics()));
    }
}
