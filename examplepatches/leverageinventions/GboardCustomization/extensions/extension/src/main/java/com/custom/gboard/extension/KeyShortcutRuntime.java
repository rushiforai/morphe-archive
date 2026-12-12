package com.custom.gboard.extension;

import android.content.Context;
import android.inputmethodservice.InputMethodService;
import android.util.Log;
import android.util.TypedValue;
import android.view.View;
import android.view.inputmethod.InputConnection;

import java.lang.ref.WeakReference;
import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.Future;

/**
 * Standalone long-press shortcut engine for Gboard.
 *
 * <p>Replaces external long-press runtime dependencies by patching {@code SoftKeyDef} metadata
 * directly on bind, ensuring long-press timers are scheduled on keys that lack stock long-press
 * actions, and intercepting {@code LONG_PRESS} input events to dispatch all 26 A-Z editing
 * shortcuts plus dynamic 0-9 digit snippets through {@link KeyShortcutHelper}.
 *
 * <p>All obfuscated Gboard class, field, and method names are resolved structurally at patch time
 * by {@code KeyShortcutPatch.kt} and injected into {@link #getBindingConfig()}.
 */
public final class KeyShortcutRuntime {
    private static final String TAG = "KeyShortcutRuntime";

    private static final String SOFT_KEY_VIEW_CLASS =
            "com.google.android.libraries.inputmethod.widgets.SoftKeyView";
    private static final String SOFT_KEY_DEF_CLASS =
            "com.google.android.libraries.inputmethod.metadata.SoftKeyDef";
    private static final String ACTION_DEF_CLASS =
            "com.google.android.libraries.inputmethod.metadata.ActionDef";

    // Theme attribute for Gboard's single-icon long-press popup layout.
    private static final int SINGLE_ICON_POPUP_LAYOUT_ATTR_ID = 0x7f040271;

    // Native Gboard drawable resource IDs for core editing icons.
    private static final int ICON_SELECT_ALL = 0x7f0804c1;
    private static final int ICON_COPY = 0x7f08042b;
    private static final int ICON_CUT = 0x7f08042c;
    private static final int ICON_PASTE = 0x7f08042e;
    private static final int ICON_UNDO = 0x7f0804fd;
    private static final int ICON_REDO = 0x7f0804bd;

    private static final char[] SUBSCRIPT_DIGITS = {
            '₀', '₁', '₂', '₃', '₄', '₅', '₆', '₇', '₈', '₉'
    };

    private static final Map<String, ShortcutSpec> LETTER_SHORTCUTS = new HashMap<>(32);
    private static final Map<Integer, ShortcutSpec> SHORTCUT_BY_CODE = new HashMap<>(48);
    private static final ShortcutSpec[] DIGIT_SHORTCUTS = new ShortcutSpec[10];

    static {
        // Icon-based core editing actions.
        registerLetter("a", -0x2766, ICON_SELECT_ALL, null, KeyShortcutHelper.SPECIAL_SELECT_ALL);
        registerLetter("c", -0x2767, ICON_COPY, null, KeyShortcutHelper.SPECIAL_COPY);
        registerLetter("x", -0x2769, ICON_CUT, null, KeyShortcutHelper.SPECIAL_CUT);
        registerLetter("v", -0x2768, ICON_PASTE, null, KeyShortcutHelper.SPECIAL_PASTE_PLAIN);
        registerLetter("f", -0x27b5, ICON_PASTE, null, KeyShortcutHelper.SPECIAL_PASTE_FORMATTED);
        registerLetter("z", -0x273d, ICON_UNDO, null, KeyShortcutHelper.SPECIAL_UNDO);
        registerLetter("y", -0x27a3, ICON_REDO, null, KeyShortcutHelper.SPECIAL_REDO);

        // Text-label navigation, formatting, selection, search, and Gemini actions.
        registerLetter("h", -0x27b0, 0, "⇤", KeyShortcutHelper.SPECIAL_LINE_START);
        registerLetter("j", -0x27b7, 0, "⇥", KeyShortcutHelper.SPECIAL_LINE_END);
        registerLetter("b", -0x27b1, 0, "⤒", KeyShortcutHelper.SPECIAL_DOC_START);
        registerLetter("e", -0x27b2, 0, "⤓", KeyShortcutHelper.SPECIAL_DOC_END);
        registerLetter("t", -0x27b3, 0, "→|", KeyShortcutHelper.SPECIAL_INDENT);
        registerLetter("r", -0x27bc, 0, "|←", KeyShortcutHelper.SPECIAL_UNINDENT);
        registerLetter("d", -0x27b4, 0, "✕", KeyShortcutHelper.SPECIAL_CLEAR_ALL);
        registerLetter("g", -0x27bf, 0, "✦", KeyShortcutHelper.SPECIAL_GEMINI_ACTION_1);
        registerLetter("q", -0x27b6, 0, "✦₂", KeyShortcutHelper.SPECIAL_GEMINI_ACTION_2);
        registerLetter("u", -0x27b8, 0, "AAA", KeyShortcutHelper.SPECIAL_CASE_UPPER);
        registerLetter("l", -0x27b9, 0, "aaa", KeyShortcutHelper.SPECIAL_CASE_LOWER);
        registerLetter("s", -0x27ba, 0, "Aaa", KeyShortcutHelper.SPECIAL_CASE_CAPITALIZE);
        registerLetter("k", -0x27bb, 0, "[↔]", KeyShortcutHelper.SPECIAL_SELECT_LINE);
        registerLetter("w", -0x27bd, 0, "[w]", KeyShortcutHelper.SPECIAL_SELECT_WORD);
        registerLetter("i", -0x27be, 0, "//", KeyShortcutHelper.SPECIAL_TOGGLE_COMMENT);
        registerLetter("m", -0x27c0, 0, "msg", KeyShortcutHelper.SPECIAL_CASUAL_MSG);
        registerLetter("n", -0x27c1, 0, "Nxt", KeyShortcutHelper.SPECIAL_FIND_NEXT);
        registerLetter("p", -0x27c2, 0, "Prv", KeyShortcutHelper.SPECIAL_FIND_PREV);
        registerLetter("o", -0x27c3, 0, "Rep", KeyShortcutHelper.SPECIAL_REPLACE_ALL);

        // Dynamic 0-9 number key snippet actions (shown only when configured in Tweaks).
        for (int digit = 0; digit <= 9; digit++) {
            ShortcutSpec spec = new ShortcutSpec(
                    -0x27f0 - digit,
                    0,
                    "★" + SUBSCRIPT_DIGITS[digit],
                    KeyShortcutHelper.SPECIAL_DIGIT_SNIPPET_BASE + digit,
                    digit);
            DIGIT_SHORTCUTS[digit] = spec;
            SHORTCUT_BY_CODE.put(spec.actionCode, spec);
        }
    }

    private static final Map<ClassLoader, WeakReference<ReflectionHandles>> HANDLES_BY_LOADER =
            Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<Object, Object> PATCHED_BY_ORIGINAL =
            Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<Object, Boolean> PATCHED_MARKERS =
            Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<Object, Boolean> SKIPPED_MARKERS =
            Collections.synchronizedMap(new WeakHashMap<>());

    // Learned from any stock key that already has a LONG_PRESS popup layout, used as a
    // version-resilient fallback if SINGLE_ICON_POPUP_LAYOUT_ATTR_ID ever shifts.
    private static volatile int fallbackPopupLayoutResId = 0;

    private KeyShortcutRuntime() {
    }

    private static void registerLetter(
            String letter, int actionCode, int iconResId, String label, int dispatchId) {
        ShortcutSpec spec = new ShortcutSpec(actionCode, iconResId, label, dispatchId, -1);
        LETTER_SHORTCUTS.put(letter, spec);
        SHORTCUT_BY_CODE.put(actionCode, spec);
    }

    /**
     * Populated at patch time by {@code KeyShortcutPatch.kt} with pipe-delimited
     * {@code key=value} entries for all structurally resolved Gboard classes, fields, and methods.
     */
    private static String getBindingConfig() {
        return "";
    }

    /**
     * Hooked at the start of {@code SoftKeyView.setSoftKeyDef(SoftKeyDef, long)}.
     * Returns a patched {@code SoftKeyDef} with the assigned shortcut placed at popup index 0,
     * or returns {@code metadata} unchanged when no shortcut applies.
     */
    public static Object maybePatchMetadata(View softKeyView, Object metadata) {
        if (metadata == null) {
            return null;
        }
        try {
            if (softKeyView != null) {
                CustomSettingsHelper.ensureInitializedFromView(softKeyView);
            }
            if (Boolean.TRUE.equals(PATCHED_MARKERS.get(metadata))
                    || Boolean.TRUE.equals(SKIPPED_MARKERS.get(metadata))) {
                return metadata;
            }

            synchronized (PATCHED_BY_ORIGINAL) {
                Object cached = PATCHED_BY_ORIGINAL.get(metadata);
                if (cached != null) {
                    return cached;
                }

                ReflectionHandles handles = getHandles(metadata.getClass().getClassLoader());
                if (handles == null) {
                    return metadata;
                }

                String pressText = handles.extractPressText(metadata);
                if (pressText == null || pressText.length() != 1) {
                    SKIPPED_MARKERS.put(metadata, Boolean.TRUE);
                    return metadata;
                }

                char ch = pressText.charAt(0);
                boolean isDigit = ch >= '0' && ch <= '9';
                ShortcutSpec spec = resolveShortcut(pressText);
                if (spec == null) {
                    // Do not permanently skip digit keys so newly configured snippets can bind.
                    if (!isDigit) {
                        SKIPPED_MARKERS.put(metadata, Boolean.TRUE);
                    }
                    return metadata;
                }

                int[] existingCodes = handles.extractLongPressCodes(metadata);
                if (containsCode(existingCodes, spec.actionCode)) {
                    PATCHED_MARKERS.put(metadata, Boolean.TRUE);
                    return metadata;
                }

                Context context = softKeyView == null ? null : softKeyView.getContext();
                Object patched = handles.prependLongPressAction(context, metadata, spec);
                if (patched == null) {
                    return metadata;
                }

                PATCHED_BY_ORIGINAL.put(metadata, patched);
                PATCHED_MARKERS.put(patched, Boolean.TRUE);
                return patched;
            }
        } catch (Throwable throwable) {
            Log.w(TAG, "Failed to patch SoftKeyDef metadata", throwable);
            return metadata;
        }
    }

    /**
     * Hooked at the start of Gboard's {@code InputMethodService} event dispatcher.
     * Intercepts recognized {@code LONG_PRESS} shortcut events and executes them via
     * {@link KeyShortcutHelper#perform(Context, InputConnection, int, boolean)} with
     * {@code selectAllWhenUnselected} always enabled.
     */
    public static boolean maybeHandleInputEvent(InputMethodService service, Object event) {
        if (service == null || event == null) {
            return false;
        }
        try {
            ReflectionHandles handles = getHandles(service.getClass().getClassLoader());
            if (handles == null) {
                return false;
            }
            if (!"LONG_PRESS".equals(handles.extractEventActionTypeName(event))) {
                return false;
            }

            int selectedCode = handles.extractSelectedEventCode(event);
            if (selectedCode == 0) {
                return false;
            }

            ShortcutSpec spec = SHORTCUT_BY_CODE.get(selectedCode);
            if (spec == null) {
                return false;
            }
            if (spec.digit >= 0 && !KeyShortcutHelper.hasDigitSnippet(spec.digit)) {
                return false;
            }

            CustomSettingsHelper.ensureInitialized(service);
            InputConnection connection = service.getCurrentInputConnection();
            KeyShortcutHelper.perform(service, connection, spec.dispatchId, true);
            return true;
        } catch (Throwable throwable) {
            Log.w(TAG, "Failed to handle long-press input event", throwable);
            return false;
        }
    }

    /**
     * Hooked before every return of Gboard's {@code PointerTracker} pointer-owner method.
     * Schedules Gboard's native long-press timer only when it is not already pending and the
     * touched key contains one of our assigned shortcuts.
     */
    public static void maybeEnsureLongPressScheduled(Object pointerTracker, View softKeyView) {
        if (pointerTracker == null || softKeyView == null) {
            return;
        }
        try {
            ReflectionHandles handles = getHandles(pointerTracker.getClass().getClassLoader());
            if (handles == null || handles.isLongPressScheduled(pointerTracker)) {
                return;
            }
            Object metadata = handles.extractSoftKeyMetadata(softKeyView);
            if (metadata != null && Boolean.TRUE.equals(PATCHED_MARKERS.get(metadata))) {
                handles.scheduleLongPress(pointerTracker);
            }
        } catch (Throwable throwable) {
            Log.w(TAG, "Failed to schedule long-press timer", throwable);
        }
    }

    private static ShortcutSpec resolveShortcut(String pressText) {
        if (pressText == null || pressText.length() != 1) {
            return null;
        }
        char ch = pressText.charAt(0);
        if (ch >= '0' && ch <= '9') {
            int digit = ch - '0';
            return KeyShortcutHelper.hasDigitSnippet(digit) ? DIGIT_SHORTCUTS[digit] : null;
        }
        return LETTER_SHORTCUTS.get(pressText.toLowerCase(Locale.ROOT));
    }

    private static boolean containsCode(int[] codes, int target) {
        if (codes == null) {
            return false;
        }
        for (int code : codes) {
            if (code == target) {
                return true;
            }
        }
        return false;
    }

    private static ReflectionHandles getHandles(ClassLoader classLoader) {
        if (classLoader == null) {
            return null;
        }
        synchronized (HANDLES_BY_LOADER) {
            WeakReference<ReflectionHandles> ref = HANDLES_BY_LOADER.get(classLoader);
            ReflectionHandles cached = ref == null ? null : ref.get();
            if (cached != null) {
                return cached;
            }
            String config = getBindingConfig();
            if (config == null || config.isEmpty()) {
                return null;
            }
            try {
                ReflectionHandles created = new ReflectionHandles(classLoader, parseConfig(config));
                HANDLES_BY_LOADER.put(classLoader, new WeakReference<>(created));
                return created;
            } catch (Throwable throwable) {
                Log.e(TAG, "Failed to initialize reflection handles", throwable);
                return null;
            }
        }
    }

    private static Map<String, String> parseConfig(String config) {
        Map<String, String> map = new HashMap<>(32);
        int start = 0;
        int length = config.length();
        while (start < length) {
            int sep = config.indexOf('|', start);
            int end = sep < 0 ? length : sep;
            int eq = config.indexOf('=', start);
            if (eq > start && eq < end) {
                map.put(config.substring(start, eq), config.substring(eq + 1, end));
            }
            start = end + 1;
        }
        return map;
    }

    private static final class ShortcutSpec {
        final int actionCode;
        final int iconResId;
        final String label;
        final int dispatchId;
        final int digit;

        ShortcutSpec(int actionCode, int iconResId, String label, int dispatchId, int digit) {
            this.actionCode = actionCode;
            this.iconResId = iconResId;
            this.label = label;
            this.dispatchId = dispatchId;
            this.digit = digit;
        }
    }

    private static final class ReflectionHandles {
        private final Field softKeyMetadataField;
        private final Method exactActionLookupMethod;
        private final Field actionEntriesField;
        private final Field actionPopupLayoutField;
        private final Field popupLabelsField;
        private final Field popupIconsField;
        private final Field entryKeycodeField;
        private final Field entryPayloadField;
        private final Constructor<?> entryConstructor;
        private final Constructor<?> actionBuilderConstructor;
        private final Field actionBuilderTypeField;
        private final Method setActionEntriesMethod;
        private final Method setPopupLabelsMethod;
        private final Field actionBuilderIconsField;
        private final Field actionBuilderPopupLayoutField;
        private final Method copyActionMethod;
        private final Method buildActionMethod;
        private static final int SOFT_KEY_PARAM_COUNT = 10;
        private static final int SOFT_KEY_ACTIONS_PARAM_INDEX = 3;

        private final Constructor<?> softKeyConstructor;
        private final Field[] softKeyFields;
        private final Field softKeyActionDefsField;
        private final Method immutableListCopyOf;
        private final Field actionTypeField;
        private final Field eventActionTypeField;
        private final Field eventEntriesField;
        private final Method scheduleLongPressMethod;
        private final Field longPressFutureField;
        private final Class<?> actionEntryClass;
        private final Object pressActionType;
        private final Object longPressActionType;

        ReflectionHandles(ClassLoader loader, Map<String, String> cfg) throws Throwable {
            Class<?> softKeyViewClass = Class.forName(SOFT_KEY_VIEW_CLASS, false, loader);
            Class<?> softKeyDefClass = Class.forName(SOFT_KEY_DEF_CLASS, false, loader);
            Class<?> actionDefClass = Class.forName(ACTION_DEF_CLASS, false, loader);

            Class<?> actionTypeClass = loadClass(loader, cfg, "actionTypeClass");
            actionEntryClass = loadClass(loader, cfg, "actionEntryClass");
            Class<?> intentionClass = loadClass(loader, cfg, "intentionClass");
            Class<?> actionBuilderClass = loadClass(loader, cfg, "actionBuilderClass");
            Class<?> eventClass = loadClass(loader, cfg, "eventClass");
            Class<?> pointerTrackerClass = loadClass(loader, cfg, "pointerTrackerClass");

            softKeyMetadataField = field(softKeyViewClass, cfg, "softKeyMetadataField");
            exactActionLookupMethod = method(softKeyDefClass, cfg, "exactActionLookupMethod", actionTypeClass);

            actionEntriesField = field(actionDefClass, cfg, "actionEntriesField");
            actionPopupLayoutField = field(actionDefClass, cfg, "actionPopupLayoutField");
            popupLabelsField = field(actionDefClass, cfg, "popupLabelsField");
            popupIconsField = field(actionDefClass, cfg, "popupIconsField");

            entryKeycodeField = field(actionEntryClass, cfg, "entryKeycodeField");
            entryPayloadField = field(actionEntryClass, cfg, "entryPayloadField");
            entryConstructor = actionEntryClass.getDeclaredConstructor(
                    int.class, intentionClass, Object.class, int.class);
            entryConstructor.setAccessible(true);

            actionBuilderConstructor = actionBuilderClass.getDeclaredConstructor();
            actionBuilderConstructor.setAccessible(true);
            actionBuilderTypeField = field(actionBuilderClass, cfg, "actionBuilderTypeField");
            setActionEntriesMethod = method(
                    actionBuilderClass,
                    cfg,
                    "setActionEntriesMethod",
                    Array.newInstance(actionEntryClass, 0).getClass());
            setPopupLabelsMethod = method(
                    actionBuilderClass, cfg, "setPopupLabelsMethod", String[].class);
            actionBuilderIconsField = field(actionBuilderClass, cfg, "actionBuilderIconsField");
            actionBuilderPopupLayoutField = field(
                    actionBuilderClass, cfg, "actionBuilderPopupLayoutField");
            copyActionMethod = method(actionBuilderClass, cfg, "copyActionMethod", actionDefClass);
            buildActionMethod = method(actionBuilderClass, cfg, "buildActionMethod");

            softKeyConstructor = resolveSoftKeyConstructor(softKeyDefClass);
            Class<?>[] softKeyParamTypes = softKeyConstructor.getParameterTypes();
            Class<?> composeType = softKeyParamTypes[0];
            Class<?> immutableListType = softKeyParamTypes[SOFT_KEY_ACTIONS_PARAM_INDEX];
            immutableListCopyOf = resolveImmutableListCopyOf(immutableListType);
            softKeyFields = resolveSoftKeyFields(
                    softKeyDefClass, softKeyConstructor, composeType, immutableListCopyOf);
            softKeyActionDefsField = softKeyFields[SOFT_KEY_ACTIONS_PARAM_INDEX];
            actionTypeField = uniqueInstanceField(
                    actionDefClass, "actionType", f -> f.getType() == actionTypeClass);

            eventActionTypeField = field(eventClass, cfg, "eventActionTypeField");
            eventEntriesField = field(eventClass, cfg, "eventEntriesField");

            scheduleLongPressMethod = method(pointerTrackerClass, cfg, "scheduleLongPressMethod");
            longPressFutureField = field(pointerTrackerClass, cfg, "longPressFutureField");

            pressActionType = enumValue(actionTypeClass, "PRESS");
            longPressActionType = enumValue(actionTypeClass, "LONG_PRESS");
        }

        Object extractSoftKeyMetadata(Object softKeyView) throws IllegalAccessException {
            return softKeyView == null ? null : softKeyMetadataField.get(softKeyView);
        }

        String extractPressText(Object metadata) throws Throwable {
            if (metadata == null) {
                return null;
            }
            Object pressAction = exactActionLookupMethod.invoke(metadata, pressActionType);
            Object[] entries = extractEntries(pressAction);
            if (entries.length == 0 || entries[0] == null) {
                return null;
            }
            Object payload = entryPayloadField.get(entries[0]);
            return payload instanceof CharSequence ? payload.toString() : null;
        }

        int[] extractLongPressCodes(Object metadata) throws Throwable {
            if (metadata == null) {
                return new int[0];
            }
            Object longPressAction = exactActionLookupMethod.invoke(metadata, longPressActionType);
            Object[] entries = extractEntries(longPressAction);
            int[] codes = new int[entries.length];
            for (int i = 0; i < entries.length; i++) {
                codes[i] = entries[i] == null ? 0 : entryKeycodeField.getInt(entries[i]);
            }
            return codes;
        }

        Object prependLongPressAction(Context context, Object metadata, ShortcutSpec spec)
                throws Throwable {
            Object existingAction = exactActionLookupMethod.invoke(metadata, longPressActionType);
            Object actionBuilder = actionBuilderConstructor.newInstance();
            Object[] existingEntries = extractEntries(existingAction);
            String[] existingLabels = extractPopupLabels(existingAction);
            int[] existingIcons = extractPopupIcons(existingAction);

            if (existingAction != null) {
                int existingLayoutId = actionPopupLayoutField.getInt(existingAction);
                if (existingLayoutId != 0 && fallbackPopupLayoutResId == 0) {
                    fallbackPopupLayoutResId = existingLayoutId;
                }
                copyActionMethod.invoke(actionBuilder, existingAction);
            } else {
                int popupLayoutResId = resolveSingleIconPopupLayoutResId(context);
                if (popupLayoutResId == 0) {
                    popupLayoutResId = fallbackPopupLayoutResId;
                }
                if (popupLayoutResId == 0) {
                    return null;
                }
                actionBuilderTypeField.set(actionBuilder, longPressActionType);
                actionBuilderPopupLayoutField.setInt(actionBuilder, popupLayoutResId);
            }

            Object shortcutEntry = entryConstructor.newInstance(
                    spec.actionCode, null, null, Integer.MAX_VALUE);
            setActionEntriesMethod.invoke(
                    actionBuilder, prependEntry(actionEntryClass, existingEntries, shortcutEntry));
            setPopupLabelsMethod.invoke(
                    actionBuilder,
                    (Object) prependLabel(
                            existingLabels,
                            existingEntries.length,
                            spec.iconResId == 0 ? spec.label : null));
            actionBuilderIconsField.set(
                    actionBuilder,
                    prependIcon(existingIcons, existingEntries.length, spec.iconResId));

            Object patchedAction = buildActionMethod.invoke(actionBuilder);
            if (patchedAction == null) {
                return null;
            }

            Object rawActions = softKeyActionDefsField.get(metadata);
            if (!(rawActions instanceof List<?>)) {
                return null;
            }
            List<?> existingActions = (List<?>) rawActions;
            List<Object> rebuiltActions = new ArrayList<>(existingActions.size() + 1);
            boolean replacedLongPress = false;
            for (int i = 0; i < existingActions.size(); i++) {
                Object action = existingActions.get(i);
                if (!replacedLongPress
                        && action != null
                        && actionTypeField.get(action) == longPressActionType) {
                    rebuiltActions.add(patchedAction);
                    replacedLongPress = true;
                } else {
                    rebuiltActions.add(action);
                }
            }
            if (!replacedLongPress) {
                rebuiltActions.add(patchedAction);
            }

            Object[] softKeyArgs = new Object[SOFT_KEY_PARAM_COUNT];
            for (int i = 0; i < SOFT_KEY_PARAM_COUNT; i++) {
                softKeyArgs[i] = i == SOFT_KEY_ACTIONS_PARAM_INDEX
                        ? immutableListCopyOf.invoke(null, rebuiltActions)
                        : softKeyFields[i].get(metadata);
            }
            Object rebuilt = softKeyConstructor.newInstance(softKeyArgs);
            if (rebuilt == null || exactActionLookupMethod.invoke(rebuilt, pressActionType) == null) {
                Log.e(TAG, "Rebuilt SoftKeyDef lost PRESS action; keeping stock metadata");
                return null;
            }
            return rebuilt;
        }

        boolean isLongPressScheduled(Object pointerTracker) throws IllegalAccessException {
            if (pointerTracker == null) {
                return false;
            }
            Object future = longPressFutureField.get(pointerTracker);
            if (future instanceof Future<?>) {
                Future<?> scheduled = (Future<?>) future;
                return !scheduled.isDone() && !scheduled.isCancelled();
            }
            return false;
        }

        void scheduleLongPress(Object pointerTracker) throws Throwable {
            if (pointerTracker != null) {
                scheduleLongPressMethod.invoke(pointerTracker);
            }
        }

        String extractEventActionTypeName(Object event) throws IllegalAccessException {
            Object actionType = event == null ? null : eventActionTypeField.get(event);
            return actionType instanceof Enum<?> ? ((Enum<?>) actionType).name() : null;
        }

        int extractSelectedEventCode(Object event) throws IllegalAccessException {
            Object value = event == null ? null : eventEntriesField.get(event);
            if (!(value instanceof Object[])) {
                return 0;
            }
            Object[] entries = (Object[]) value;
            if (entries.length == 0 || entries[0] == null) {
                return 0;
            }
            return entryKeycodeField.getInt(entries[0]);
        }

        private Object[] extractEntries(Object action) throws IllegalAccessException {
            Object value = action == null ? null : actionEntriesField.get(action);
            if (value instanceof List<?>) {
                return ((List<?>) value).toArray();
            }
            if (value instanceof Object[]) {
                return (Object[]) value;
            }
            return new Object[0];
        }

        private String[] extractPopupLabels(Object action) throws IllegalAccessException {
            Object value = action == null ? null : popupLabelsField.get(action);
            if (value instanceof List<?>) {
                List<?> list = (List<?>) value;
                String[] result = new String[list.size()];
                for (int i = 0; i < list.size(); i++) {
                    Object item = list.get(i);
                    result[i] = item instanceof String ? (String) item : null;
                }
                return result;
            }
            if (value instanceof String[]) {
                return (String[]) value;
            }
            return new String[0];
        }

        private int[] extractPopupIcons(Object action) throws IllegalAccessException {
            Object value = action == null ? null : popupIconsField.get(action);
            return value instanceof int[] ? (int[]) value : new int[0];
        }

        private static Object prependEntry(Class<?> entryType, Object[] existing, Object shortcut) {
            int count = existing == null ? 0 : existing.length;
            Object result = Array.newInstance(entryType, count + 1);
            Array.set(result, 0, shortcut);
            for (int i = 0; i < count; i++) {
                Array.set(result, i + 1, existing[i]);
            }
            return result;
        }

        private static String[] prependLabel(
                String[] existing, int existingCount, String shortcutLabel) {
            int count = Math.max(existingCount, 0);
            String[] result = new String[count + 1];
            result[0] = shortcutLabel;
            if (existing != null && existing.length == 1 && count > 1) {
                for (int i = 0; i < count; i++) {
                    result[i + 1] = existing[0];
                }
            } else if (existing != null && count > 0) {
                System.arraycopy(existing, 0, result, 1, Math.min(existing.length, count));
            }
            return result;
        }

        private static int[] prependIcon(int[] existing, int existingCount, int shortcutIcon) {
            int count = Math.max(existingCount, 0);
            int[] result = new int[count + 1];
            result[0] = shortcutIcon;
            if (existing != null && existing.length == 1 && count > 1) {
                for (int i = 0; i < count; i++) {
                    result[i + 1] = existing[0];
                }
            } else if (existing != null && count > 0) {
                System.arraycopy(existing, 0, result, 1, Math.min(existing.length, count));
            }
            return result;
        }

        private static int resolveSingleIconPopupLayoutResId(Context context) {
            if (context == null) {
                return 0;
            }
            TypedValue typedValue = new TypedValue();
            boolean resolved = context.getTheme().resolveAttribute(
                    SINGLE_ICON_POPUP_LAYOUT_ATTR_ID, typedValue, true);
            if (!resolved
                    || typedValue.resourceId == 0
                    || typedValue.resourceId == SINGLE_ICON_POPUP_LAYOUT_ATTR_ID) {
                return 0;
            }
            try {
                if (!"layout".equals(
                        context.getResources().getResourceTypeName(typedValue.resourceId))) {
                    return 0;
                }
            } catch (Throwable ignored) {
                return 0;
            }
            return typedValue.resourceId;
        }

        private static Class<?> loadClass(
                ClassLoader loader, Map<String, String> cfg, String key)
                throws ClassNotFoundException {
            String name = requireConfig(cfg, key);
            return Class.forName(name, false, loader);
        }

        private static Field field(Class<?> owner, Map<String, String> cfg, String key)
                throws NoSuchFieldException {
            Field f = owner.getDeclaredField(requireConfig(cfg, key));
            f.setAccessible(true);
            return f;
        }

        private static Method method(
                Class<?> owner, Map<String, String> cfg, String key, Class<?>... paramTypes)
                throws NoSuchMethodException {
            Method m = owner.getDeclaredMethod(requireConfig(cfg, key), paramTypes);
            m.setAccessible(true);
            return m;
        }

        private static String requireConfig(Map<String, String> cfg, String key) {
            String value = cfg.get(key);
            if (value == null || value.isEmpty()) {
                throw new IllegalStateException("Missing KeyShortcut binding: " + key);
            }
            return value;
        }

        private interface FieldPredicate {
            boolean matches(Field field) throws ReflectiveOperationException;
        }

        private static Constructor<?> resolveSoftKeyConstructor(Class<?> softKeyDefClass)
                throws ReflectiveOperationException {
            Constructor<?> found = null;
            for (Constructor<?> candidate : softKeyDefClass.getDeclaredConstructors()) {
                if (candidate.isSynthetic()) {
                    continue;
                }
                Class<?>[] p = candidate.getParameterTypes();
                if (p.length == SOFT_KEY_PARAM_COUNT
                        && !p[0].isPrimitive() && !p[0].isArray() && p[0] != String.class
                        && p[1] == int.class && p[2] == int.class
                        && List.class.isAssignableFrom(p[3])
                        && p[4] == p[3]
                        && p[5] == int[].class
                        && p[6] == p[3]
                        && p[7] == int[].class
                        && p[8] == String.class
                        && p[9] == String.class) {
                    if (found != null) {
                        throw new NoSuchMethodException("Ambiguous SoftKeyDef primary constructor");
                    }
                    found = candidate;
                }
            }
            if (found == null) {
                throw new NoSuchMethodException("SoftKeyDef primary constructor missing");
            }
            found.setAccessible(true);
            return found;
        }

        private static Method resolveImmutableListCopyOf(Class<?> listClass)
                throws ReflectiveOperationException {
            Method found = null;
            for (Method method : listClass.getDeclaredMethods()) {
                if (!Modifier.isStatic(method.getModifiers())
                        || !Modifier.isPublic(method.getModifiers())
                        || method.getReturnType() != listClass) {
                    continue;
                }
                Class<?>[] p = method.getParameterTypes();
                if (p.length == 1 && p[0] == Collection.class) {
                    if (found != null) {
                        throw new NoSuchMethodException("Ambiguous ImmutableList.copyOf(Collection)");
                    }
                    found = method;
                }
            }
            if (found == null) {
                throw new NoSuchMethodException(
                        "ImmutableList.copyOf(Collection) missing in " + listClass.getName());
            }
            found.setAccessible(true);
            return found;
        }

        private static Field[] resolveSoftKeyFields(
                Class<?> softKeyDefClass,
                Constructor<?> constructor,
                Class<?> composeType,
                Method copyOf)
                throws ReflectiveOperationException {
            Object composeProbe = null;
            for (Field field : softKeyDefClass.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers()) && field.getType() == composeType) {
                    field.setAccessible(true);
                    Object value = field.get(null);
                    if (value != null) {
                        composeProbe = value;
                        break;
                    }
                }
            }
            if (composeProbe == null) {
                throw new IllegalStateException("SoftKeyDef compose static constant missing");
            }

            Object probeActions = copyOf.invoke(null, Collections.singletonList(new Object()));
            Object probeLabels = copyOf.invoke(null, Collections.singletonList(new Object()));
            int[] probeLabelLocs = new int[] {0x3311};
            Object probeIcons = copyOf.invoke(null, Collections.singletonList(new Object()));
            int[] probeIconLocs = new int[] {0x4422};
            String probeContentDesc = new String("probe_content_desc");
            String probeAdditionalDesc = new String("probe_additional_desc");
            int probeKeyId = 0x1101;
            int probeLayoutId = 0x2202;

            Object probe = constructor.newInstance(
                    composeProbe, probeKeyId, probeLayoutId,
                    probeActions, probeLabels, probeLabelLocs,
                    probeIcons, probeIconLocs, probeContentDesc, probeAdditionalDesc);

            final Object finalComposeProbe = composeProbe;
            Field[] mapped = new Field[SOFT_KEY_PARAM_COUNT];
            mapped[0] = uniqueInstanceField(softKeyDefClass, "compose",
                    f -> f.getType() == composeType && f.get(probe) == finalComposeProbe);
            mapped[1] = uniqueInstanceField(softKeyDefClass, "keyId",
                    f -> f.getType() == int.class && f.getInt(probe) == probeKeyId);
            mapped[2] = uniqueInstanceField(softKeyDefClass, "layoutId",
                    f -> f.getType() == int.class && f.getInt(probe) == probeLayoutId);
            mapped[3] = uniqueInstanceField(softKeyDefClass, "actionDefs",
                    f -> f.get(probe) == probeActions);
            mapped[4] = uniqueInstanceField(softKeyDefClass, "labels",
                    f -> f.get(probe) == probeLabels);
            mapped[5] = uniqueInstanceField(softKeyDefClass, "labelLocations",
                    f -> f.get(probe) == probeLabelLocs);
            mapped[6] = uniqueInstanceField(softKeyDefClass, "icons",
                    f -> f.get(probe) == probeIcons);
            mapped[7] = uniqueInstanceField(softKeyDefClass, "iconLocations",
                    f -> f.get(probe) == probeIconLocs);
            mapped[8] = uniqueInstanceField(softKeyDefClass, "contentDescription",
                    f -> f.get(probe) == probeContentDesc);
            mapped[9] = uniqueInstanceField(softKeyDefClass, "additionalDescription",
                    f -> f.get(probe) == probeAdditionalDesc);

            Set<Field> distinct = new HashSet<>();
            for (Field field : mapped) {
                if (field == null || !distinct.add(field)) {
                    throw new NoSuchFieldException("Duplicate or missing mapped SoftKeyDef field");
                }
            }
            return mapped;
        }

        private static Field uniqueInstanceField(
                Class<?> owner, String role, FieldPredicate predicate)
                throws ReflectiveOperationException {
            Field found = null;
            for (Field field : owner.getDeclaredFields()) {
                int mods = field.getModifiers();
                if (Modifier.isStatic(mods) || Modifier.isTransient(mods)) {
                    continue;
                }
                field.setAccessible(true);
                if (!predicate.matches(field)) {
                    continue;
                }
                if (found != null) {
                    throw new NoSuchFieldException(
                            "Ambiguous " + role + " field in " + owner.getName());
                }
                found = field;
            }
            if (found == null) {
                throw new NoSuchFieldException(
                        "Missing " + role + " field in " + owner.getName());
            }
            return found;
        }

        @SuppressWarnings({"rawtypes", "unchecked"})
        private static Object enumValue(Class<?> enumClass, String name) {
            return Enum.valueOf((Class<? extends Enum>) enumClass.asSubclass(Enum.class), name);
        }
    }
}
