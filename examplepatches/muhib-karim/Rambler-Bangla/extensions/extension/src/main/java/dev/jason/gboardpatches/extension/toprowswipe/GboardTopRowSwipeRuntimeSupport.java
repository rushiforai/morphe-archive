package dev.jason.gboardpatches.extension.toprowswipe;

import android.content.Context;
import android.view.View;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

final class GboardTopRowSwipeRuntimeSupport {
    static final int PRIMARY_LABEL_VIEW_ID = 0x7f0b05f5;
    static final int PLAIN_TEXT_KEYCODE = -0x2719;
    static final String[] TOP_ROW_SLOT_VIEW_NAMES = { "E01", "E02", "E03", "E04", "E05", "E06", "E07", "E08", "E09", "E10" };
    static final String[] ENGLISH_QWERTY_TOP_ROW_LABELS = { "q", "w", "e", "r", "t", "y", "u", "i", "o", "p" };
    static final String[] ZHUYIN_TOP_ROW_LABELS = { "ㄅ", "ㄉ", "ˇ", "ˋ", "ㄓ", "ˊ", "˙", "ㄚ", "ㄞ", "ㄢ" };

    private static final String SOFT_KEY_VIEW_CLASS = "com.google.android.libraries.inputmethod.widgets.SoftKeyView";
    private static final String ACTION_SET_CLASS = "com.google.android.libraries.inputmethod.metadata.SoftKeyDef";
    private static final String ACTION_DEF_CLASS = "com.google.android.libraries.inputmethod.metadata.ActionDef";
    private static final String ACTION_TYPE_CLASS = "qae";
    private static final String ACTION_DATA_CLASS = "qbc";
    private static final String ACTION_DEF_BUILDER_CLASS = "qaf";
    private static final String ACTION_SET_BUILDER_CLASS = "qcv";
    private static final String INTENTION_CLASS = "qbb";
    private static final String POINTER_TRACKER_CLASS = "qin";
    private static final String GESTURE_DISPATCHER_CLASS = "qil";

    private static final Map<String, String> LEGACY_ENGLISH_QWERTY_SLIDE_DOWN = createLegacyEnglishQwertySlideDownMap();
    private static final Map<ClassLoader, ReflectionHandles> REFLECTION_BY_LOADER =
            Collections.synchronizedMap(new WeakHashMap<>());

    private GboardTopRowSwipeRuntimeSupport() {}

    enum LegacyKeyboardKind { NONE, ZHUYIN, ENGLISH_QWERTY }

    static final class KeyBehavior {
        final String primaryLabel, pressText;
        final String[] tokens;
        final boolean hasSlideUpAction, hasSlideDownAction;
        final LegacyKeyboardKind legacyKeyboardKind;

        KeyBehavior(String primaryLabel, String pressText, String[] tokens,
                boolean hasSlideUpAction, boolean hasSlideDownAction, LegacyKeyboardKind legacyKeyboardKind) {
            this.primaryLabel = primaryLabel;
            this.pressText = pressText;
            this.tokens = tokens;
            this.hasSlideUpAction = hasSlideUpAction;
            this.hasSlideDownAction = hasSlideDownAction;
            this.legacyKeyboardKind = legacyKeyboardKind;
        }
    }

    static final class LabelSet {
        final int[] ids;
        final CharSequence[] texts;
        LabelSet(int[] ids, CharSequence[] texts) { this.ids = ids; this.texts = texts; }
    }

    static ReflectionHandles reflectionHandles(ClassLoader classLoader) throws Throwable {
        synchronized (REFLECTION_BY_LOADER) {
            ReflectionHandles cached = REFLECTION_BY_LOADER.get(classLoader);
            if (cached == null) {
                cached = new ReflectionHandles(classLoader);
                REFLECTION_BY_LOADER.put(classLoader, cached);
            }
            return cached;
        }
    }

    static KeyBehavior inspectKeyBehavior(ReflectionHandles h, Object keyMetadata) throws Throwable {
        String primaryLabel = h.extractPrimaryLabel(keyMetadata);
        String pressText = h.extractSinglePayloadToken(h.findExactAction(keyMetadata, h.pressActionType));
        String[] tokens = h.extractPayloadTokens(h.findExactAction(keyMetadata, h.longPressActionType));
        boolean hasSlideUp = h.findExactAction(keyMetadata, h.slideUpActionType) != null;
        boolean hasSlideDown = h.findExactAction(keyMetadata, h.slideDownActionType) != null;
        LegacyKeyboardKind kind = resolveEnglishQwertyKeyboardKind(primaryLabel, pressText)
                ? LegacyKeyboardKind.ENGLISH_QWERTY
                : (isLegacyZhuyinSlideCandidate(primaryLabel, tokens) ? LegacyKeyboardKind.ZHUYIN : LegacyKeyboardKind.NONE);
        return new KeyBehavior(primaryLabel, pressText, tokens, hasSlideUp, hasSlideDown, kind);
    }

    static LabelSet appendOrReplaceTextLabelIds(int[] existingIds, CharSequence[] existingTexts, int labelId, CharSequence labelText) {
        if (labelText == null || isBlankText(labelText.toString())) return new LabelSet(existingIds, existingTexts);
        int safeLen = Math.min(existingIds.length, existingTexts.length);
        for (int i = 0; i < safeLen; i++) {
            if (existingIds[i] == labelId) {
                CharSequence[] updatedTexts = existingTexts.clone();
                updatedTexts[i] = labelText;
                return new LabelSet(existingIds.clone(), updatedTexts);
            }
        }
        int[] updatedIds = new int[safeLen + 1];
        CharSequence[] updatedTexts = new CharSequence[safeLen + 1];
        System.arraycopy(existingIds, 0, updatedIds, 0, safeLen);
        System.arraycopy(existingTexts, 0, updatedTexts, 0, safeLen);
        updatedIds[safeLen] = labelId;
        updatedTexts[safeLen] = labelText;
        return new LabelSet(updatedIds, updatedTexts);
    }

    static String safeViewName(View view) {
        if (view == null || view.getId() == View.NO_ID) return null;
        try { return view.getResources().getResourceEntryName(view.getId()); }
        catch (Throwable ignored) { return null; }
    }

    static int topRowSlotIndexForView(View view) {
        String name = safeViewName(view);
        if (name == null) return -1;
        for (int i = 0; i < TOP_ROW_SLOT_VIEW_NAMES.length; i++) {
            if (TOP_ROW_SLOT_VIEW_NAMES[i].equals(name)) return i;
        }
        return -1;
    }

    static int englishQwertyTopRowIndexForLabel(String primaryLabel) {
        String normalized = asciiLowercase(primaryLabel);
        for (int i = 0; i < ENGLISH_QWERTY_TOP_ROW_LABELS.length; i++) {
            if (ENGLISH_QWERTY_TOP_ROW_LABELS[i].equals(normalized)) return i;
        }
        return -1;
    }

    static boolean isEnglishQwertyTopRowLabels(List<String> labels) {
        if (labels == null || labels.size() != ENGLISH_QWERTY_TOP_ROW_LABELS.length) return false;
        for (int i = 0; i < ENGLISH_QWERTY_TOP_ROW_LABELS.length; i++) {
            if (!ENGLISH_QWERTY_TOP_ROW_LABELS[i].equals(asciiLowercase(labels.get(i)))) return false;
        }
        return true;
    }

    static boolean matchesZhuyinTopRowLabel(int rowIndex, String label) {
        if (rowIndex < 0 || rowIndex >= ZHUYIN_TOP_ROW_LABELS.length) return false;
        String expected = ZHUYIN_TOP_ROW_LABELS[rowIndex];
        return expected.equals(label) || ("˙".equals(expected) && "·".equals(label));
    }

    static boolean isLegacyZhuyinSlideCandidate(String primaryLabel, String[] tokens) {
        if (primaryLabel != null && isZhuyinSymbolToken(primaryLabel)) {
            return resolveLegacySlideText(tokens, false) != null || resolveLegacySlideText(tokens, true) != null;
        }
        if (tokens == null || tokens.length < 2) return false;
        String primaryToken = firstNonBlankToken(tokens);
        return primaryToken != null && isZhuyinSymbolToken(primaryToken)
                && (resolveLegacySlideText(tokens, false) != null || resolveLegacySlideText(tokens, true) != null);
    }

    private static boolean resolveEnglishQwertyKeyboardKind(String primaryLabel, String pressText) {
        String baseLabel = !isBlankText(primaryLabel) ? primaryLabel : (!isBlankText(pressText) ? pressText : null);
        return isAsciiLetterToken(baseLabel)
                && (isBlankText(pressText) || isAsciiLetterToken(pressText))
                && LEGACY_ENGLISH_QWERTY_SLIDE_DOWN.containsKey(asciiLowercase(baseLabel));
    }

    private static Map<String, String> createLegacyEnglishQwertySlideDownMap() {
        String pairs = "q1w2e3r4t5y6u7i8o9p0a@s*d+f-g=h/j#k(l)z'x:c\"v?b!n~m\u2026";
        Map<String, String> map = new HashMap<>();
        for (int i = 0; i < pairs.length(); i += 2) map.put(pairs.substring(i, i + 1), pairs.substring(i + 1, i + 2));
        return Collections.unmodifiableMap(map);
    }

    static String asciiLowercase(String token) {
        if (!isAsciiLetterToken(token)) return token;
        char c = token.charAt(0);
        return c >= 'A' && c <= 'Z' ? String.valueOf((char) (c - 'A' + 'a')) : token;
    }

    static boolean isAsciiLetterToken(String token) {
        if (token == null || token.length() != 1) return false;
        char c = token.charAt(0);
        return (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z');
    }

    static String firstNonBlankToken(String[] tokens) {
        if (tokens != null) for (String t : tokens) if (!isBlankText(t)) return t;
        return null;
    }

    static boolean isZhuyinSymbolToken(String token) {
        if (token == null || token.length() != 1) return false;
        char c = token.charAt(0);
        return (c >= '\u3105' && c <= '\u3129') || c == '\u00B7' || c == '\u02CA'
                || c == '\u02C7' || c == '\u02CB' || c == '\u02D9';
    }

    static String resolveLegacySlideText(String[] tokens, boolean slideUp) {
        if (tokens == null || tokens.length < 2) return null;
        List<String> nonBlank = new ArrayList<>();
        for (String t : tokens) if (!isBlankText(t)) nonBlank.add(t);
        if (nonBlank.size() < 2) return null;
        return slideUp ? (nonBlank.size() >= 3 ? nonBlank.get(2) : null) : nonBlank.get(1);
    }

    private static boolean isBlankText(String v) { return v == null || v.trim().isEmpty(); }
    private static Class<?> resolveClass(ClassLoader cl, String n) throws ClassNotFoundException { return Class.forName(n, false, cl); }
    private static Field field(Class<?> o, String n) throws NoSuchFieldException { Field f = o.getDeclaredField(n); f.setAccessible(true); return f; }
    private static Method method(Class<?> o, String n, Class<?>... p) throws NoSuchMethodException { Method m = o.getDeclaredMethod(n, p); m.setAccessible(true); return m; }
    @SuppressWarnings("unchecked")
    private static <E extends Enum<E>> E enumVal(Class<?> ec, String n) { return Enum.valueOf((Class<E>) ec.asSubclass(Enum.class), n); }

    static final class ReflectionHandles {
        final Field softKeyMetadataField, softKeyBindTokenField;
        final Field actionDefsField, keyLabelTextsField, keyLabelIdsField;
        final Field actionDefTypeField, actionEntriesField, actionPayloadField;
        final Field actionTypeField, gestureDispatcherContextField;
        final Method bindSoftKeyMethod, exactActionLookupMethod;
        final Method setPopupLabelsMethod, setSingleActionMethod, buildActionMethod;
        final Method copyKeyMetadataMethod, buildKeyMetadataMethod, putActionMethod, setKeyLabelTextsMethod;
        final Constructor<?> actionBuilderConstructor, keyMetadataBuilderConstructor;
        final Object commitIntention, pressActionType, longPressActionType, slideUpActionType, slideDownActionType;

        ReflectionHandles(ClassLoader cl) throws Throwable {
            Class<?> softKeyView = resolveClass(cl, SOFT_KEY_VIEW_CLASS), actionType = resolveClass(cl, ACTION_TYPE_CLASS);
            Class<?> actionSet = resolveClass(cl, ACTION_SET_CLASS), actionDef = resolveClass(cl, ACTION_DEF_CLASS);
            Class<?> actionDefBuilder = resolveClass(cl, ACTION_DEF_BUILDER_CLASS), actionSetBuilder = resolveClass(cl, ACTION_SET_BUILDER_CLASS);
            Class<?> intention = resolveClass(cl, INTENTION_CLASS), dispatcher = resolveClass(cl, GESTURE_DISPATCHER_CLASS);
            Class<?> actionData = resolveClass(cl, ACTION_DATA_CLASS);
            resolveClass(cl, POINTER_TRACKER_CLASS);

            softKeyMetadataField = field(softKeyView, "e"); softKeyBindTokenField = field(softKeyView, "f");
            bindSoftKeyMethod = method(softKeyView, "s", actionSet, long.class);
            actionDefsField = field(actionSet, "h"); keyLabelTextsField = field(actionSet, "i"); keyLabelIdsField = field(actionSet, "j");
            exactActionLookupMethod = method(actionSet, "g", actionType);
            actionDefTypeField = field(actionDef, "e"); actionEntriesField = field(actionDef, "f"); actionPayloadField = field(actionData, "e");

            actionBuilderConstructor = actionDefBuilder.getDeclaredConstructor(); actionBuilderConstructor.setAccessible(true);
            actionTypeField = field(actionDefBuilder, "a");
            setPopupLabelsMethod = method(actionDefBuilder, "t", String[].class);
            setSingleActionMethod = method(actionDefBuilder, "s", int.class, intention, Object.class);
            buildActionMethod = method(actionDefBuilder, "c");

            keyMetadataBuilderConstructor = actionSetBuilder.getDeclaredConstructor(); keyMetadataBuilderConstructor.setAccessible(true);
            copyKeyMetadataMethod = method(actionSetBuilder, "k", actionSet);
            buildKeyMetadataMethod = method(actionSetBuilder, "b");
            putActionMethod = method(actionSetBuilder, "t", actionDef);
            setKeyLabelTextsMethod = method(actionSetBuilder, "w", int[].class, List.class);
            gestureDispatcherContextField = field(dispatcher, "b");

            commitIntention = enumVal(intention, "COMMIT");
            pressActionType = enumVal(actionType, "PRESS");
            longPressActionType = enumVal(actionType, "LONG_PRESS");
            slideUpActionType = enumVal(actionType, "SLIDE_UP");
            slideDownActionType = enumVal(actionType, "SLIDE_DOWN");
        }

        void rebindSoftKeyView(Object softKeyView, Object keyMetadata) throws Throwable {
            if (softKeyView == null || keyMetadata == null) return;
            Object token = softKeyBindTokenField.get(softKeyView);
            bindSoftKeyMethod.invoke(softKeyView, keyMetadata, token instanceof Long v ? v.longValue() : 0L);
        }

        Object findExactAction(Object keyMetadata, Object actionType) throws Throwable {
            return exactActionLookupMethod.invoke(keyMetadata, actionType);
        }

        String[] extractPayloadTokens(Object actionDef) throws Throwable {
            if (actionDef == null || !(actionEntriesField.get(actionDef) instanceof List<?> entries) || entries.isEmpty()) return new String[0];
            List<String> tokens = new ArrayList<>();
            for (Object entry : entries) {
                Object payload = entry != null ? actionPayloadField.get(entry) : null;
                if (payload instanceof CharSequence cs && !isBlankText(cs.toString())) tokens.add(cs.toString());
            }
            return tokens.toArray(new String[0]);
        }

        String extractSinglePayloadToken(Object actionDef) throws Throwable {
            String[] tokens = extractPayloadTokens(actionDef);
            return tokens.length == 0 ? null : tokens[0];
        }

        String extractActionDataPayload(Object actionData) throws Throwable {
            Object payload = actionData != null ? actionPayloadField.get(actionData) : null;
            return payload instanceof CharSequence cs ? cs.toString() : null;
        }

        String extractPrimaryLabel(Object keyMetadata) throws Throwable {
            if (keyMetadata != null && keyLabelTextsField.get(keyMetadata) instanceof List<?> labels) {
                for (Object l : labels) if (l != null && !isBlankText(l.toString())) return l.toString();
            }
            return null;
        }

        int[] extractKeyLabelIds(Object keyMetadata) throws Throwable {
            return keyMetadata != null && keyLabelIdsField.get(keyMetadata) instanceof int[] a ? a : new int[0];
        }

        CharSequence[] extractKeyLabelTexts(Object keyMetadata) throws Throwable {
            return keyMetadata != null && keyLabelTextsField.get(keyMetadata) instanceof List<?> l ? l.toArray(new CharSequence[0]) : new CharSequence[0];
        }

        Context extractGestureDispatcherContext(Object dispatcher) throws Throwable {
            return dispatcher != null && gestureDispatcherContextField.get(dispatcher) instanceof Context c ? c : null;
        }

        Object buildPlainTextAction(Object actionType, String text, String popupLabel) throws Throwable {
            Object builder = actionBuilderConstructor.newInstance();
            actionTypeField.set(builder, actionType);
            setPopupLabelsMethod.invoke(builder, (Object) new String[] { popupLabel });
            setSingleActionMethod.invoke(builder, PLAIN_TEXT_KEYCODE, commitIntention, text);
            return buildActionMethod.invoke(builder);
        }

        Object buildPlainTextAction(Object actionType, String text) throws Throwable { return buildPlainTextAction(actionType, text, text); }

        void replaceActionOnKeyMetadataBuilder(Object builder, Object actionType, Object actionDef) throws Throwable {
            if (builder != null && actionType != null && actionDef != null) putActionMethod.invoke(builder, actionDef);
        }
    }
}
