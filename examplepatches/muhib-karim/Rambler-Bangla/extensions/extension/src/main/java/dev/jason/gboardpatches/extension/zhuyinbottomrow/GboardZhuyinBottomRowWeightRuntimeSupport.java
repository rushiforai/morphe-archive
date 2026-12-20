package dev.jason.gboardpatches.extension.zhuyinbottomrow;

import java.lang.reflect.*;
import java.util.*;

final class GboardZhuyinBottomRowWeightRuntimeSupport {
    private static final String ACTION_TYPE_CLASS = "qae";
    private static final String ACTION_SET_CLASS = "com.google.android.libraries.inputmethod.metadata.SoftKeyDef";
    private static final String ACTION_DEF_CLASS = "com.google.android.libraries.inputmethod.metadata.ActionDef";
    private static final String ACTION_DATA_CLASS = "qbc";
    private static final Map<ClassLoader, ReflectionHandles> REFLECTION_BY_LOADER =
            Collections.synchronizedMap(new WeakHashMap<>());

    private GboardZhuyinBottomRowWeightRuntimeSupport() {}
    enum LegacyKeyboardKind { NONE, ZHUYIN }

    static final class KeyBehavior {
        final String primaryLabel, pressText; final LegacyKeyboardKind legacyKeyboardKind;
        KeyBehavior(String p, String t, LegacyKeyboardKind k) { primaryLabel = p; pressText = t; legacyKeyboardKind = k; }
    }

    static ReflectionHandles reflectionHandles(ClassLoader cl) throws Throwable {
        synchronized (REFLECTION_BY_LOADER) {
            ReflectionHandles h = REFLECTION_BY_LOADER.get(cl);
            if (h == null) REFLECTION_BY_LOADER.put(cl, h = new ReflectionHandles(cl));
            return h;
        }
    }

    static KeyBehavior inspectKeyBehavior(ReflectionHandles h, Object meta) throws Throwable {
        String primary = h.extractPrimaryLabel(meta);
        String press = h.extractSinglePayloadToken(h.findExactAction(meta, h.pressActionType));
        String[] tokens = h.extractPayloadTokens(h.findExactAction(meta, h.longPressActionType));
        boolean z = isZhuyinMetadata(primary, press, tokens,
                h.findExactAction(meta, h.slideUpActionType) != null,
                h.findExactAction(meta, h.slideDownActionType) != null);
        return new KeyBehavior(primary, press, z ? LegacyKeyboardKind.ZHUYIN : LegacyKeyboardKind.NONE);
    }

    static boolean isZhuyinMetadata(String primary, String press, String[] tokens, boolean hasUp, boolean hasDown) {
        if (!hasUp && !hasDown) return false;
        if (isZhuyinSymbolToken(primary) || isZhuyinSymbolToken(press)) return true;
        if (tokens == null) return false;
        for (String t : tokens) if (t != null && !t.trim().isEmpty()) return isZhuyinSymbolToken(t);
        return false;
    }

    private static boolean isZhuyinSymbolToken(String t) {
        if (t == null || t.length() != 1) return false;
        char c = t.charAt(0);
        return (c >= '\u3105' && c <= '\u3129') || c == '\u00B7' || c == '\u02CA' || c == '\u02C7' || c == '\u02CB' || c == '\u02D9';
    }

    static final class ReflectionHandles {
        final Field softKeyMetadataField, keyLabelTextsField, actionEntriesField, actionPayloadField;
        final Method exactActionLookupMethod;
        final Object pressActionType, longPressActionType, slideUpActionType, slideDownActionType;

        @SuppressWarnings({"rawtypes", "unchecked"})
        ReflectionHandles(ClassLoader cl) throws Throwable {
            Class<?> actionTypeClass = Class.forName(ACTION_TYPE_CLASS, false, cl), actionSetClass = Class.forName(ACTION_SET_CLASS, false, cl),
                    actionDefClass = Class.forName(ACTION_DEF_CLASS, false, cl), actionDataClass = Class.forName(ACTION_DATA_CLASS, false, cl),
                    softKeyViewClass = Class.forName("com.google.android.libraries.inputmethod.widgets.SoftKeyView", false, cl);
            softKeyMetadataField = softKeyViewClass.getDeclaredField("e");
            keyLabelTextsField = actionSetClass.getDeclaredField("i");
            exactActionLookupMethod = actionSetClass.getDeclaredMethod("g", actionTypeClass);
            actionEntriesField = actionDefClass.getDeclaredField("f");
            actionPayloadField = actionDataClass.getDeclaredField("e");
            for (AccessibleObject m : new AccessibleObject[] {softKeyMetadataField, keyLabelTextsField,
                    exactActionLookupMethod, actionEntriesField, actionPayloadField}) m.setAccessible(true);
            Class<? extends Enum> enumCls = actionTypeClass.asSubclass(Enum.class);
            pressActionType = Enum.valueOf(enumCls, "PRESS"); longPressActionType = Enum.valueOf(enumCls, "LONG_PRESS");
            slideUpActionType = Enum.valueOf(enumCls, "SLIDE_UP"); slideDownActionType = Enum.valueOf(enumCls, "SLIDE_DOWN");
        }

        Object findExactAction(Object meta, Object t) throws Throwable { return exactActionLookupMethod.invoke(meta, t); }

        String extractPrimaryLabel(Object meta) throws Throwable {
            if (meta == null || !(keyLabelTextsField.get(meta) instanceof List<?> labels)) return null;
            for (Object l : labels) if (l != null && !l.toString().trim().isEmpty()) return l.toString();
            return null;
        }

        String[] extractPayloadTokens(Object actionDef) throws Throwable {
            if (actionDef == null || !(actionEntriesField.get(actionDef) instanceof List<?> entries) || entries.isEmpty()) return new String[0];
            List<String> tokens = new ArrayList<>();
            for (Object e : entries) {
                Object p = e == null ? null : actionPayloadField.get(e);
                if (p instanceof CharSequence cs && !cs.toString().trim().isEmpty()) tokens.add(cs.toString());
            }
            return tokens.toArray(new String[0]);
        }
        String extractSinglePayloadToken(Object def) throws Throwable { String[] t = extractPayloadTokens(def); return t.length == 0 ? null : t[0]; }
    }
}
