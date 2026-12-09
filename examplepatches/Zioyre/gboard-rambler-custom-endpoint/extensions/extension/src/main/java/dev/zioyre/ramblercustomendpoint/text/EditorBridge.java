package dev.zioyre.ramblercustomendpoint.text;

import android.inputmethodservice.InputMethodService;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;

import dev.zioyre.ramblercustomendpoint.CustomEndpointConfig;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

/**
 * Reads context from / writes text to the focused editor.
 *
 * <p>Primary path: Gboard's own InputConnection wrapper ({@code pcn} in 18.5.4), obtained from
 * {@code AgenticDictationExtension.u()}, so Gboard's input-state tracker stays consistent with
 * what we commit. Method names come from {@link CustomEndpointConfig} (resolved at patch time via
 * the wrapper's {@code InputConnectionWrapper.*} trace strings). Fallback path: the standard
 * {@link InputConnection} of the hosting {@link InputMethodService}.</p>
 */
public final class EditorBridge {
    /** Outcome of {@link #commit(CharSequence)}. */
    public enum CommitResult {
        /** The editor accepted the text. */
        COMMITTED,
        /** Nothing was written (no editor, or both paths reported failure). */
        FAILED,
        /** Gboard's wrapper threw while committing; the text may or may not have been written. */
        UNCERTAIN
    }

    private final Object pcn;
    private final InputConnection ic;

    private Method commitText;
    private Method setComposingText;
    private Method finishComposing;
    private Method textBefore;
    private Method textAfter;
    private Method selectedText;
    private Method editorInfo;

    private EditorBridge(Object pcn, InputConnection ic) {
        this.pcn = pcn;
        this.ic = ic;
        if (pcn != null) {
            Class<?> c = pcn.getClass();
            commitText = findMethod(c, CustomEndpointConfig.PCN_COMMIT_TEXT_METHOD,
                    CharSequence.class, int.class);
            setComposingText = findMethod(c, CustomEndpointConfig.PCN_SET_COMPOSING_TEXT_METHOD,
                    CharSequence.class, int.class, Object.class);
            finishComposing = findMethod(c, CustomEndpointConfig.PCN_FINISH_COMPOSING_METHOD);
            textBefore = findMethod(c, CustomEndpointConfig.PCN_TEXT_BEFORE_CURSOR_METHOD, int.class);
            textAfter = findMethod(c, CustomEndpointConfig.PCN_TEXT_AFTER_CURSOR_METHOD, int.class);
            selectedText = findMethod(c, CustomEndpointConfig.PCN_SELECTED_TEXT_METHOD);
            editorInfo = findMethod(c, CustomEndpointConfig.PCN_GET_EDITOR_INFO_METHOD);
        }
    }

    /** Builds a bridge for the live extension; returns null if no editor is reachable. */
    public static EditorBridge forExtension(Object agenticExtension, Object hostContext) {
        Object pcn = null;
        if (agenticExtension != null) {
            pcn = invokeNoArg(agenticExtension, CustomEndpointConfig.AGENTIC_PCN_PROVIDER_METHOD);
        }
        InputConnection ic = null;
        if (hostContext instanceof InputMethodService) {
            try {
                ic = ((InputMethodService) hostContext).getCurrentInputConnection();
            } catch (Throwable ignored) {
                ic = null;
            }
        }
        if (pcn == null && ic == null) {
            return null;
        }
        return new EditorBridge(pcn, ic);
    }

    /** Test/fallback constructor using only a standard {@link InputConnection}. */
    public static EditorBridge forInputConnection(InputConnection ic) {
        return ic == null ? null : new EditorBridge(null, ic);
    }

    /** Test constructor: a pcn-like wrapper plus a standard {@link InputConnection} fallback. */
    public static EditorBridge forWrapperAndInputConnection(Object pcn, InputConnection ic) {
        return pcn == null && ic == null ? null : new EditorBridge(pcn, ic);
    }

    /** Test constructor for an arbitrary pcn-like wrapper object. */
    public static EditorBridge forWrapper(Object pcn) {
        return pcn == null ? null : new EditorBridge(pcn, null);
    }

    public Object gboardWrapper() {
        return pcn;
    }

    public boolean usesGboardWrapper() {
        return pcn != null && commitText != null;
    }

    public CharSequence textBeforeCursor(int n) {
        Object r = call(textBefore, n);
        if (r instanceof CharSequence) {
            return (CharSequence) r;
        }
        return ic == null ? null : safe(() -> ic.getTextBeforeCursor(n, 0));
    }

    public CharSequence textAfterCursor(int n) {
        Object r = call(textAfter, n);
        if (r instanceof CharSequence) {
            return (CharSequence) r;
        }
        return ic == null ? null : safe(() -> ic.getTextAfterCursor(n, 0));
    }

    public CharSequence selectedText() {
        Object r = call(selectedText);
        if (r instanceof CharSequence) {
            return (CharSequence) r;
        }
        return ic == null ? null : safe(() -> ic.getSelectedText(0));
    }

    public EditorInfo editorInfo() {
        Object r = call(editorInfo);
        return r instanceof EditorInfo ? (EditorInfo) r : null;
    }

    public boolean setComposingText(CharSequence text) {
        if (setComposingText != null && invoke(setComposingText, text, 1, null)) {
            return true;
        }
        return ic != null && Boolean.TRUE.equals(safe(() -> ic.setComposingText(text, 1)));
    }

    public boolean commitText(CharSequence text) {
        return commit(text) == CommitResult.COMMITTED;
    }

    /**
     * Commits through Gboard's wrapper, falling back to the standard {@link InputConnection} only
     * when the wrapper method is missing, could not be invoked, or returned {@code false}. If the
     * wrapper threw from inside Gboard the text may already be in the field, so there is no
     * fallback (it could duplicate the text) and {@link CommitResult#UNCERTAIN} is returned.
     */
    public CommitResult commit(CharSequence text) {
        if (commitText != null) {
            Object r;
            try {
                r = commitText.invoke(pcn, text, 1);
            } catch (InvocationTargetException threwInside) {
                return CommitResult.UNCERTAIN;
            } catch (Throwable notInvoked) {
                r = Boolean.FALSE; // Reflection failed before Gboard's code ran.
            }
            if (!Boolean.FALSE.equals(r)) {
                return CommitResult.COMMITTED; // true, or a void wrapper method that returned.
            }
        }
        if (ic == null) {
            return CommitResult.FAILED;
        }
        return Boolean.TRUE.equals(safe(() -> ic.commitText(text, 1)))
                ? CommitResult.COMMITTED : CommitResult.FAILED;
    }

    public boolean finishComposingText() {
        if (finishComposing != null) {
            try {
                if (!Boolean.FALSE.equals(finishComposing.invoke(pcn))) {
                    return true;
                }
            } catch (Throwable ignored) {
                // Finishing twice is harmless: fall back to the standard InputConnection.
            }
        }
        return ic != null && Boolean.TRUE.equals(safe(ic::finishComposingText));
    }

    // --- reflection helpers -------------------------------------------------------------------

    private Object call(Method m, Object... args) {
        if (m == null) {
            return null;
        }
        try {
            return m.invoke(pcn, args);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private boolean invoke(Method m, Object... args) {
        try {
            m.invoke(pcn, args);
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    static Method findMethod(Class<?> start, String name, Class<?>... params) {
        if (name == null || name.isEmpty()) {
            return null;
        }
        for (Class<?> c = start; c != null && c != Object.class; c = c.getSuperclass()) {
            try {
                Method m = c.getDeclaredMethod(name, params);
                m.setAccessible(true);
                return m;
            } catch (Throwable ignored) {
                // Try interfaces / superclass.
            }
            for (Class<?> iface : c.getInterfaces()) {
                try {
                    Method m = iface.getDeclaredMethod(name, params);
                    m.setAccessible(true);
                    return m;
                } catch (Throwable ignored) {
                    // continue
                }
            }
        }
        return null;
    }

    static Object invokeNoArg(Object target, String name) {
        Method m = findMethod(target.getClass(), name);
        if (m == null) {
            return null;
        }
        try {
            return m.invoke(target);
        } catch (Throwable ignored) {
            return null;
        }
    }

    public static Object readField(Object target, String name) {
        if (target == null || name == null) {
            return null;
        }
        for (Class<?> c = target.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
            try {
                Field f = c.getDeclaredField(name);
                f.setAccessible(true);
                return f.get(target);
            } catch (Throwable ignored) {
                // continue
            }
        }
        return null;
    }

    private interface Call<T> {
        T run() throws Throwable;
    }

    private static <T> T safe(Call<T> call) {
        try {
            return call.run();
        } catch (Throwable ignored) {
            return null;
        }
    }
}
