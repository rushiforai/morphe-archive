package com.akshaykadam.pixelboard.extension.keyboard;

import android.content.Context;
import android.view.inputmethod.InputConnection;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Lightweight cached reflection bridge to Gboard's IME delegate ({@code Lpac;})
 * and active {@link InputConnection} so Quick Paste and Smart Shortcuts work
 * cleanly across English and Bengali layouts without hot-path reflection overhead.
 */
public final class VixaImeDelegateBridge {

    private static volatile WeakReference<Object> activeDelegateRef =
            new WeakReference<Object>(null);
    private static volatile WeakReference<Context> activeContextRef =
            new WeakReference<Context>(null);

    // Cached reflection handles per delegate runtime class (resolved once).
    private static volatile Class<?> cachedDelegateClass;
    private static volatile Method cachedGetSurrounding;
    private static volatile Method cachedBeginBatch;
    private static volatile Method cachedFinishComposing;
    private static volatile Method cachedOffsetSelection;
    private static volatile Method cachedReplaceText;
    private static volatile Method cachedEndBatch;
    private static volatile Method cachedCommitText;
    private static volatile Method cachedGetEditor;
    private static volatile Field cachedSurroundingTextField;
    private static volatile Field cachedSurroundingSelStartField;
    private static volatile Field cachedSurroundingSelEndField;

    private VixaImeDelegateBridge() {
    }

    public static void remember(Context context, Object imeDelegate) {
        if (context != null) {
            activeContextRef = new WeakReference<Context>(context);
        }
        if (imeDelegate != null && imeDelegate != activeDelegateRef.get()) {
            activeDelegateRef = new WeakReference<Object>(imeDelegate);
        }
    }

    public static Context activeContext() {
        return activeContextRef.get();
    }

    public static Object activeDelegate() {
        return activeDelegateRef.get();
    }

    private static void ensureMethods(Object delegate) {
        Class<?> cls = delegate.getClass();
        if (cls == cachedDelegateClass) {
            return;
        }
        synchronized (VixaImeDelegateBridge.class) {
            if (cls == cachedDelegateClass) {
                return;
            }
            Method getSurr = findMethod(cls, "gq", int.class, int.class, int.class);
            if (getSurr == null) {
                getSurr = findMethod(cls, "iu", int.class, int.class, int.class);
            }
            if (getSurr == null) {
                getSurr = findMethod(cls, "gf", int.class, int.class, int.class);
            }
            cachedGetSurrounding = getSurr;
            cachedBeginBatch = findMethod(cls, "b");
            cachedFinishComposing = findMethod(cls, "j");
            cachedOffsetSelection = findMethod(cls, "n", int.class, int.class);
            cachedReplaceText = findMethod(cls, "r",
                    int.class, int.class, CharSequence.class, boolean.class, boolean.class);
            cachedEndBatch = findMethod(cls, "i");
            Method commit = findMethod(cls, "e", CharSequence.class, int.class);
            if (commit == null) {
                commit = findMethod(cls, "H", CharSequence.class);
            }
            cachedCommitText = commit;
            // Try locating Lpac.P(Lpgc;)Lpfg; or helper returning Lpfg;/InputConnection
            cachedGetEditor = findMethodByNameAndParams(cls, "P", 1);
            cachedSurroundingTextField = null;
            cachedSurroundingSelStartField = null;
            cachedSurroundingSelEndField = null;
            cachedDelegateClass = cls;
        }
    }

    /**
     * Reads up to {@code maxChars} immediately before the cursor with zero selection assumption.
     * Returns {@code null} if unavailable or if text is currently selected.
     */
    public static CharSequence getTextBeforeCursor(Object delegate, int maxChars) {
        if (delegate == null || maxChars <= 0) {
            return null;
        }
        try {
            ensureMethods(delegate);
            Method getSurr = cachedGetSurrounding;
            if (getSurr == null) {
                return null;
            }
            Object surrounding = getSurr.invoke(delegate, maxChars, 0, 0);
            if (surrounding == null) {
                return null;
            }
            Field textField = cachedSurroundingTextField;
            Field startField = cachedSurroundingSelStartField;
            Field endField = cachedSurroundingSelEndField;
            if (textField == null || textField.getDeclaringClass() != surrounding.getClass()) {
                textField = findField(surrounding.getClass(), "b");
                startField = findField(surrounding.getClass(), "c");
                endField = findField(surrounding.getClass(), "d");
                cachedSurroundingTextField = textField;
                cachedSurroundingSelStartField = startField;
                cachedSurroundingSelEndField = endField;
            }
            if (textField == null || startField == null || endField == null) {
                return null;
            }
            Object rawText = textField.get(surrounding);
            if (!(rawText instanceof CharSequence)) {
                return null;
            }
            CharSequence text = (CharSequence) rawText;
            int selStart = startField.getInt(surrounding);
            int selEnd = endField.getInt(surrounding);
            if (selStart != selEnd || selStart < 0 || selStart > text.length()) {
                return null;
            }
            int start = Math.max(0, selStart - maxChars);
            return text.subSequence(start, selStart);
        } catch (Throwable ignored) {
            return null;
        }
    }

    public static boolean replaceBeforeCursor(
            Object delegate,
            int deleteBeforeCount,
            CharSequence replacement) {
        if (delegate == null || deleteBeforeCount <= 0 || replacement == null) {
            return false;
        }
        try {
            ensureMethods(delegate);
            if (cachedBeginBatch == null || cachedReplaceText == null || cachedEndBatch == null) {
                return false;
            }
            cachedBeginBatch.invoke(delegate);
            try {
                if (cachedFinishComposing != null) {
                    cachedFinishComposing.invoke(delegate);
                }
                cachedReplaceText.invoke(
                        delegate, deleteBeforeCount, 0, replacement, Boolean.FALSE, Boolean.FALSE);
            } finally {
                cachedEndBatch.invoke(delegate);
            }
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static boolean commitText(Object delegate, CharSequence text) {
        if (delegate == null || text == null || text.length() == 0) {
            return false;
        }
        try {
            ensureMethods(delegate);
            Method commit = cachedCommitText;
            if (commit == null) {
                return false;
            }
            if (cachedFinishComposing != null) {
                try {
                    cachedFinishComposing.invoke(delegate);
                } catch (Throwable ignored) {
                }
            }
            if (commit.getParameterTypes().length == 2) {
                commit.invoke(delegate, text, Integer.valueOf(1));
            } else {
                commit.invoke(delegate, text);
            }
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    /**
     * Invokes {@code InputConnection.performContextMenuAction(android.R.id.paste)} via Gboard
     * 18.8.3's {@code Lpaf;.p -> Lpac;.P(Lpgc.b) -> Lpfg;/Lpez;} path, reading the underlying
     * {@link InputConnection} from {@code Lpez;.b.j.n()} when available so the true boolean
     * result determines whether to run the {@link android.content.ClipboardManager} fallback.
     */
    public static boolean tryContextMenuPaste(Object delegate) {
        if (delegate == null) {
            return false;
        }
        try {
            return tryContextMenuPasteInternal(delegate, 0);
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static boolean tryContextMenuPasteInternal(Object target, int depth) throws Exception {
        if (target == null || depth > 3) {
            return false;
        }
        InputConnection directIc = findInputConnection(target);
        if (directIc != null) {
            return directIc.performContextMenuAction(android.R.id.paste);
        }
        // Gboard 18.8.3: Lpac.P(Lpgc) -> Lpfg (runtime Lpez).
        Object editor = invokeGetEditor(target);
        if (editor != null) {
            InputConnection editorIc = resolveEditorInputConnection(editor);
            if (editorIc != null) {
                return editorIc.performContextMenuAction(android.R.id.paste);
            }
            Method paste = findMethod(editor.getClass(), "x", int.class);
            if (paste != null) {
                paste.invoke(editor, Integer.valueOf(android.R.id.paste));
                return true;
            }
        }
        // Follow Lpaf.p (Lpac) wrapper inward.
        Field inner = findField(target.getClass(), "p");
        if (inner != null) {
            Object innerObj = inner.get(target);
            if (innerObj != null && innerObj != target) {
                return tryContextMenuPasteInternal(innerObj, depth + 1);
            }
        }
        return false;
    }

    private static Object invokeGetEditor(Object delegate) {
        try {
            ensureMethods(delegate);
            Method getEditor = cachedGetEditor;
            if (getEditor == null) {
                getEditor = findMethodByNameAndParams(delegate.getClass(), "P", 1);
            }
            if (getEditor == null) {
                return null;
            }
            Class<?> paramType = getEditor.getParameterTypes()[0];
            if (paramType == int.class || paramType == boolean.class) {
                return null;
            }
            Object reason = resolveChangeReason(paramType);
            if (reason == null) {
                return null;
            }
            return getEditor.invoke(delegate, reason);
        } catch (Throwable ignored) {
            return null;
        }
    }

    /** Reads {@code Lpgc.b} (IME) falling back to {@code Lpgc.a} (UNKNOWN). */
    private static Object resolveChangeReason(Class<?> reasonClass) {
        String[] candidates = new String[]{"b", "a"};
        for (String name : candidates) {
            try {
                Field f = reasonClass.getDeclaredField(name);
                if (java.lang.reflect.Modifier.isStatic(f.getModifiers())
                        && reasonClass.isAssignableFrom(f.getType())) {
                    f.setAccessible(true);
                    Object val = f.get(null);
                    if (val != null) {
                        return val;
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        return null;
    }

    /** Extracts the live {@link InputConnection} from {@code Lpez;.b (Lpfw;) -> j (Lpfp;) -> n()}. */
    private static InputConnection resolveEditorInputConnection(Object editor) {
        InputConnection direct = findInputConnection(editor);
        if (direct != null) {
            return direct;
        }
        try {
            Field bField = findField(editor.getClass(), "b");
            Object holder = bField != null ? bField.get(editor) : null;
            if (holder == null) {
                return null;
            }
            Field jField = findField(holder.getClass(), "j");
            Object provider = jField != null ? jField.get(holder) : null;
            if (provider == null) {
                return null;
            }
            Method nMethod = findMethod(provider.getClass(), "n");
            Object ic = nMethod != null ? nMethod.invoke(provider) : null;
            return ic instanceof InputConnection ? (InputConnection) ic : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static InputConnection findInputConnection(Object obj) {
        if (obj instanceof InputConnection) {
            return (InputConnection) obj;
        }
        Class<?> cls = obj.getClass();
        for (Field f : cls.getDeclaredFields()) {
            try {
                if (InputConnection.class.isAssignableFrom(f.getType())) {
                    f.setAccessible(true);
                    Object v = f.get(obj);
                    if (v instanceof InputConnection) {
                        return (InputConnection) v;
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        return null;
    }

    private static Method findMethod(Class<?> cls, String name, Class<?>... params) {
        Class<?> cur = cls;
        while (cur != null && cur != Object.class) {
            try {
                Method m = cur.getDeclaredMethod(name, params);
                m.setAccessible(true);
                return m;
            } catch (NoSuchMethodException ignored) {
                cur = cur.getSuperclass();
            }
        }
        return null;
    }

    private static Method findMethodByNameAndParams(Class<?> cls, String name, int paramCount) {
        Class<?> cur = cls;
        while (cur != null && cur != Object.class) {
            for (Method m : cur.getDeclaredMethods()) {
                if (m.getName().equals(name) && m.getParameterTypes().length == paramCount) {
                    m.setAccessible(true);
                    return m;
                }
            }
            cur = cur.getSuperclass();
        }
        return null;
    }

    private static Field findField(Class<?> cls, String name) {
        Class<?> cur = cls;
        while (cur != null && cur != Object.class) {
            try {
                Field f = cur.getDeclaredField(name);
                f.setAccessible(true);
                return f;
            } catch (NoSuchFieldException ignored) {
                cur = cur.getSuperclass();
            }
        }
        return null;
    }

    static void resetForTests() {
        activeDelegateRef = new WeakReference<Object>(null);
        activeContextRef = new WeakReference<Context>(null);
        cachedDelegateClass = null;
    }
}
