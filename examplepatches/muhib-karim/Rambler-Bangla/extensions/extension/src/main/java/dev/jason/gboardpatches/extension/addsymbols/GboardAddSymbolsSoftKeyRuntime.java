package dev.jason.gboardpatches.extension.addsymbols;

import android.util.Log;
import dev.jason.gboardpatches.extension.core.GboardReflect;
import java.lang.reflect.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

@SuppressWarnings("unused")
public final class GboardAddSymbolsSoftKeyRuntime {
    private static final String TAG = "GboardAddSymbols", CUSTOM_POPUP_LABEL = "♥", CUSTOM_KEYBOARD_TYPE = "jasondev_symbol",
            EMOJI_OR_GIF_EXTENSION_INTERFACE_CLASS = "com.google.android.apps.inputmethod.libs.expression.extension.IEmojiOrGifExtension";
    private static final String ACTION_SET_CLASS = "com.google.android.libraries.inputmethod.metadata.SoftKeyDef";
    private static final String ACTION_TYPE_CLASS = "qae";
    private static final String ACTION_DEF_CLASS = "com.google.android.libraries.inputmethod.metadata.ActionDef";
    private static final String ACTION_ENTRY_CLASS = "qbc";
    private static final String ACTION_BUILDER_CLASS = "qaf";
    private static final String METADATA_BUILDER_CLASS = "qcv";
    private static final String INTENTION_CLASS = "qbb";
    private static final String KEYBOARD_TYPE_CLASS = "qch";
    private static final int POPUP_LAYOUT_ATTRIBUTE_RES_ID = 0x7f04027f, SWITCH_KEYBOARD_KEYCODE = -0x2714,
            SWITCH_TO_ONE_HANDED_MODE_KEYCODE = -0x2749, OPEN_EXTENSION_KEYCODE = -0x274a,
            LAUNCH_PREFERENCE_ACTIVITY_KEYCODE = -0x2723, SWITCH_KEYBOARD_FROM_ACCESS_POINT_KEYCODE = -0x278b,
            SWITCH_KEYBOARD_FROM_ACCESS_POINT_AND_CLOSE_EXTENSION_KEYCODE = -0x2791;
    private static final Map<ClassLoader, ReflectionHandles> HANDLES_BY_CLASS_LOADER = new WeakHashMap<>();
    private static final AtomicInteger PATCH_LOG_COUNT = new AtomicInteger(0);
    private static final AtomicInteger ERROR_LOG_COUNT = new AtomicInteger(0);

    private GboardAddSymbolsSoftKeyRuntime() {}

    private enum Decision { NONE, REPLACE, APPEND }

    private static Decision plan(boolean commaLike, boolean hasExpressionTemplate, int customEntryIndex, boolean alreadyContainsCustom) {
        if (!commaLike || !hasExpressionTemplate || alreadyContainsCustom) return Decision.NONE;
        return customEntryIndex >= 0 ? Decision.REPLACE : Decision.APPEND;
    }

    private static void logSoftKeyFailure(Throwable throwable) {
        if (ERROR_LOG_COUNT.getAndIncrement() < 3) Log.w(TAG, "soft-key patch failed", throwable);
    }

    public static Object patchSoftKeyMetadata(Object softKeyView, Object metadata) {
        if (softKeyView == null || metadata == null) return metadata;
        try {
            ClassLoader cl = softKeyView.getClass().getClassLoader();
            if (cl == null) return metadata;
            ReflectionHandles handles = reflectionHandles(cl);
            boolean commaLike = isCommaLikeKey(handles, metadata);
            Object template = commaLike ? findExpressionTemplate(handles, metadata) : null;
            int xdIndex = findXdEntryIndex(handles, template);
            Decision decision = plan(commaLike, template != null, xdIndex, hasCustomShortcut(handles, metadata));
            if (decision == Decision.NONE) return metadata;
            Object customType = handles.ktFactory.invoke(null, CUSTOM_KEYBOARD_TYPE);
            Object patchedLp = decision == Decision.REPLACE
                    ? handles.replaceEntry(template, xdIndex, customType) : handles.appendEntry(template, customType);
            if (patchedLp == null) return metadata;
            Object builder = handles.metaBldCtor.newInstance();
            handles.copyMetadataMethod.invoke(builder, metadata);
            handles.replaceAction(builder, handles.longPressActionType, patchedLp);
            Object patched = handles.buildMeta.invoke(builder);
            if (PATCH_LOG_COUNT.getAndIncrement() < 12) {
                Log.i(TAG, "comma shortcut patched decision=" + decision + ", popupAttr=0x" + Integer.toHexString(POPUP_LAYOUT_ATTRIBUTE_RES_ID));
            }
            return patched != null ? patched : metadata;
        } catch (Throwable throwable) { logSoftKeyFailure(throwable); return metadata; }
    }

    private static boolean isCommaLikeKey(ReflectionHandles h, Object metadata) throws Throwable {
        String pt = h.singlePayload(h.actionLookup.invoke(metadata, h.pressActionType)), pl = h.primaryLabel(metadata);
        return "，".equals(pt) || "，".equals(pl) || ",".equals(pt) || ",".equals(pl);
    }

    private static Object findExpressionTemplate(ReflectionHandles handles, Object metadata) throws Throwable {
        Object[] defs = handles.actionDefs(metadata);
        for (Object a : defs) if (handles.isLongPress(a) && findXdEntryIndex(handles, a) >= 0) return a;
        for (Object action : defs) {
            if (!handles.isLongPress(action) || handles.popupLayout(action) == 0) continue;
            for (Object e : handles.entries(action)) {
                Integer kc = handles.keycode(e);
                if ((kc != null && (kc == OPEN_EXTENSION_KEYCODE || kc == LAUNCH_PREFERENCE_ACTIVITY_KEYCODE
                        || kc == SWITCH_TO_ONE_HANDED_MODE_KEYCODE || kc == SWITCH_KEYBOARD_FROM_ACCESS_POINT_KEYCODE
                        || kc == SWITCH_KEYBOARD_FROM_ACCESS_POINT_AND_CLOSE_EXTENSION_KEYCODE))
                        || EMOJI_OR_GIF_EXTENSION_INTERFACE_CLASS.equals(handles.payload(e))) return action;
            }
        }
        return null;
    }

    private static boolean hasCustomShortcut(ReflectionHandles h, Object metadata) throws Throwable {
        for (Object a : h.actionDefs(metadata)) {
            if (!h.isLongPress(a)) continue;
            for (Object e : h.entries(a)) {
                Integer kc = h.keycode(e);
                if (kc != null && (kc == SWITCH_KEYBOARD_KEYCODE || kc == SWITCH_KEYBOARD_FROM_ACCESS_POINT_AND_CLOSE_EXTENSION_KEYCODE)
                        && CUSTOM_KEYBOARD_TYPE.equals(h.payload(e))) return true;
            }
        }
        return false;
    }

    private static int findXdEntryIndex(ReflectionHandles h, Object action) throws Throwable {
        Object[] entries = h.entries(action); String[] labels = h.popupLabels(action);
        for (int i = 0; i < entries.length && i < labels.length; i++) if ("XD".equals(labels[i])) return i;
        return -1;
    }

    private static ReflectionHandles reflectionHandles(ClassLoader cl) throws Throwable {
        synchronized (HANDLES_BY_CLASS_LOADER) {
            ReflectionHandles h = HANDLES_BY_CLASS_LOADER.get(cl);
            if (h == null) HANDLES_BY_CLASS_LOADER.put(cl, h = new ReflectionHandles(cl));
            return h;
        }
    }

    private static final class ReflectionHandles {
        final Field defsF, labelsF, typeF, entriesF, layoutF, pLabelsF, pIconsF, kcF, payF, ktNameF, abTypeF, abIconsF;
        final Method actionLookup, ktFactory, setEntries, setLabels, copyActionMethod, buildAct, putAct, copyMetadataMethod, buildMeta;
        final Constructor<?> entryCtor, abCtor, metaBldCtor;
        final Object pressActionType, longPressActionType;

        ReflectionHandles(ClassLoader classLoader) throws Throwable {
            Class<?> actionSetClass = resolve(classLoader, ACTION_SET_CLASS), actionTypeClass = resolve(classLoader, ACTION_TYPE_CLASS),
                    actionDefClass = resolve(classLoader, ACTION_DEF_CLASS), actionEntryClass = resolve(classLoader, ACTION_ENTRY_CLASS),
                    abCls = resolve(classLoader, ACTION_BUILDER_CLASS), mbCls = resolve(classLoader, METADATA_BUILDER_CLASS),
                    intCls = resolve(classLoader, INTENTION_CLASS), keyboardTypeClass = resolve(classLoader, KEYBOARD_TYPE_CLASS);
            defsF = field(actionSetClass, "h"); labelsF = field(actionSetClass, "i");
            actionLookup = method(actionSetClass, "g", actionTypeClass);
            typeF = field(actionDefClass, "e"); entriesF = field(actionDefClass, "f"); layoutF = field(actionDefClass, "i");
            pLabelsF = field(actionDefClass, "p"); pIconsF = field(actionDefClass, "q");
            kcF = field(actionEntryClass, "c"); payF = field(actionEntryClass, "e");
            entryCtor = constructor(actionEntryClass, int.class, intCls, Object.class, int.class);
            ktFactory = method(resolve(classLoader, "qaz"), "ag", Object.class);
            ktNameF = field(keyboardTypeClass, "m");
            abCtor = constructor(abCls); abTypeF = field(abCls, "a");
            setEntries = method(abCls, "n", Array.newInstance(actionEntryClass, 0).getClass());
            setLabels = method(abCls, "t", String[].class); abIconsF = field(abCls, "d");
            copyActionMethod = method(abCls, "i", actionDefClass); buildAct = method(abCls, "c");
            metaBldCtor = constructor(mbCls); putAct = method(mbCls, "t", actionDefClass);
            copyMetadataMethod = method(mbCls, "k", actionSetClass); buildMeta = method(mbCls, "b");
            pressActionType = enumValue(actionTypeClass, "PRESS"); longPressActionType = enumValue(actionTypeClass, "LONG_PRESS");
        }

        Object[] arr(Object t, Field f) throws IllegalAccessException { Object v = t == null ? null : f.get(t); return v instanceof List<?> l ? l.toArray() : new Object[0]; }
        Object[] actionDefs(Object m) throws IllegalAccessException { return arr(m, defsF); }
        Object[] entries(Object a) throws IllegalAccessException { return arr(a, entriesF); }
        boolean isLongPress(Object a) throws IllegalAccessException { return a != null && longPressActionType.equals(typeF.get(a)); }
        int popupLayout(Object a) throws IllegalAccessException { return a == null ? 0 : layoutF.getInt(a); }
        String[] popupLabels(Object a) throws IllegalAccessException { return a != null && pLabelsF.get(a) instanceof List<?> l ? l.toArray(new String[0]) : new String[0]; }
        int[] popupIcons(Object a) throws IllegalAccessException { return a != null && pIconsF.get(a) instanceof int[] i ? i : new int[0]; }
        Integer keycode(Object e) throws IllegalAccessException { return e == null ? null : kcF.getInt(e); }

        String payload(Object entry) throws IllegalAccessException {
            if (entry == null) return null;
            Object p = payF.get(entry);
            if (p instanceof CharSequence) return p.toString();
            return p != null && ktNameF.getDeclaringClass().isInstance(p) && ktNameF.get(p) instanceof String s ? s : null;
        }
        String singlePayload(Object a) throws IllegalAccessException { Object[] e = entries(a); return e.length == 0 ? null : payload(e[0]); }
        String primaryLabel(Object m) throws IllegalAccessException {
            if (m == null || !(labelsF.get(m) instanceof List<?> l)) return null;
            for (Object item : l) if (item != null && !item.toString().trim().isEmpty()) return item.toString();
            return null;
        }

        Object replaceEntry(Object template, int index, Object customType) throws Throwable {
            Object[] entries = entries(template);
            return index < 0 || index >= entries.length ? null
                    : writeEntry(template, entries, index, entries.length, customType, normalizeIcons(popupIcons(template), entries.length));
        }

        Object appendEntry(Object template, Object customType) throws Throwable {
            Object[] entries = entries(template);
            return writeEntry(template, entries, entries.length, entries.length + 1, customType, normalizeIcons(popupIcons(template), entries.length + 1));
        }

        private Object writeEntry(Object template, Object[] entries, int idx, int size, Object customType, int[] icons) throws Throwable {
            Object builder = abCtor.newInstance();
            copyActionMethod.invoke(builder, template); abTypeF.set(builder, longPressActionType);
            Object updated = Array.newInstance(entryCtor.getDeclaringClass(), size);
            System.arraycopy(entries, 0, updated, 0, entries.length);
            Array.set(updated, idx, entryCtor.newInstance(
                    SWITCH_KEYBOARD_FROM_ACCESS_POINT_AND_CLOSE_EXTENSION_KEYCODE, null, customType, Integer.MAX_VALUE));
            setEntries.invoke(builder, updated);
            String[] labels = normalizeLabels(popupLabels(template), size); labels[idx] = CUSTOM_POPUP_LABEL;
            setLabels.invoke(builder, (Object) labels); abIconsF.set(builder, icons);
            return buildAct.invoke(builder);
        }

        void replaceAction(Object builder, Object actionType, Object action) throws Throwable { putAct.invoke(builder, action); }

        private static String[] normalizeLabels(String[] src, int size) {
            String[] res = new String[size];
            if (src != null && src.length == 1 && size > 1) Arrays.fill(res, src[0]);
            else if (src != null) System.arraycopy(src, 0, res, 0, Math.min(src.length, size));
            return res;
        }
        private static int[] normalizeIcons(int[] src, int size) {
            int[] res = new int[size];
            if (src != null && src.length == 1 && size > 1) Arrays.fill(res, src[0]);
            else if (src != null) System.arraycopy(src, 0, res, 0, Math.min(src.length, size));
            return res;
        }
    }

    private static Class<?> resolve(ClassLoader cl, String n) throws ClassNotFoundException {
        Class<?> c = GboardReflect.classOrNull(n, cl); if (c == null) throw new ClassNotFoundException(n); return c;
    }
    private static Method method(Class<?> o, String n, Class<?>... p) throws NoSuchMethodException {
        Method m = GboardReflect.findMethod(o, n, p); if (m == null) throw new NoSuchMethodException(n); return m;
    }
    private static Field field(Class<?> o, String n) throws NoSuchFieldException {
        Field f = GboardReflect.findField(o, n); if (f == null) throw new NoSuchFieldException(n); return f;
    }
    private static Constructor<?> constructor(Class<?> o, Class<?>... p) throws NoSuchMethodException {
        Constructor<?> c = o.getDeclaredConstructor(p); c.setAccessible(true); return c;
    }
    @SuppressWarnings({"rawtypes", "unchecked"})
    private static Object enumValue(Class<?> cls, String name) { return Enum.valueOf((Class<? extends Enum>) cls.asSubclass(Enum.class), name); }
}
