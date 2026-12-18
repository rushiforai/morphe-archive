package dev.abotmaker.ramblerenhancements;

import android.content.Context;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Collection;

/**
 * Runtime bridge keeping Google's native horizontal &amp; vertical floating Voice Toolbar
 * ("Seamless voice typing") in 1:1 parity with the user's active voice selector on the keyboard.
 */
public final class RamblerVoiceToolbarRuntime {
    private static final String TAG = "RamblerVoiceToolbar";
    private static final String OFFICIAL_SELECTION_RUNTIME_CLASS =
            "dev.jason.gboardpatches.extension.rambler.GboardRamblerOfficialSelectionRuntime";

    /** Stock Gboard {@code LAUNCH_VOICE_IME} keycode. */
    public static final int KEYCODE_LAUNCH_VOICE_IME = -10042;
    /** Stock Gboard {@code LAUNCH_RAMBLER} / Agentic Dictation keycode. */
    public static final int KEYCODE_LAUNCH_RAMBLER = -10217;

    private static final ThreadLocal<Boolean> PENDING_RAMBLER_LAUNCH_EVENT = new ThreadLocal<>();
    private static final ThreadLocal<Boolean> PRE_IDLE_WIDGET_ACTIVE = new ThreadLocal<>();

    private static volatile Boolean ramblerSelectedOverrideForTesting;
    private static volatile SelectorHandles cachedSelectorHandles;
    private static volatile EventSourceHandles cachedEventSourceHandles;
    private static volatile ModeHandles cachedModeHandles;
    private static volatile Method cachedOfficialSelectionMethod;
    private static volatile boolean officialSelectionProbed;

    private RamblerVoiceToolbarRuntime() {
    }

    public static int resolveLaunchVoiceKeyCode(int stockKeyCode) {
        PENDING_RAMBLER_LAUNCH_EVENT.remove();
        if (stockKeyCode != KEYCODE_LAUNCH_VOICE_IME) {
            return stockKeyCode;
        }
        try {
            Context appCtx = RamblerFlagRuntime.resolveContext();
            if (RamblerEnhancementsSettings.isOfflineVoiceMode(appCtx)
                    || RamblerEnhancementsSettings.isStandardVoiceMode(appCtx)) {
                return stockKeyCode;
            }
            if (isRamblerSelectedForVoiceToolbar()) {
                PENDING_RAMBLER_LAUNCH_EVENT.set(Boolean.TRUE);
                return KEYCODE_LAUNCH_RAMBLER;
            }
        } catch (Throwable failure) {
            RamblerWaveformPrimitives.logWarningSafely(TAG, "Failed to resolve voice toolbar launch keycode", failure);
        }
        return stockKeyCode;
    }

    public static void prepareLaunchEventForRamblerIfNeeded(Object event) {
        Boolean pending = PENDING_RAMBLER_LAUNCH_EVENT.get();
        PENDING_RAMBLER_LAUNCH_EVENT.remove();
        if (!Boolean.TRUE.equals(pending) || event == null) {
            return;
        }
        try {
            stampAccessPointSource(event);
        } catch (Throwable failure) {
            RamblerWaveformPrimitives.logWarningSafely(
                    TAG, "Failed to stamp Rambler access-point source onto launch event", failure);
        }
    }

    public static void capturePreIdleWidgetState(Object preIdleState) {
        if (preIdleState != null && !"IDLING".equals(preIdleState.toString())) {
            PRE_IDLE_WIDGET_ACTIVE.set(Boolean.TRUE);
        } else {
            PRE_IDLE_WIDGET_ACTIVE.remove();
        }
    }

    public static void restoreVoiceToolbarAfterRamblerIdle() {
        Boolean wasActive = PRE_IDLE_WIDGET_ACTIVE.get();
        PRE_IDLE_WIDGET_ACTIVE.remove();
        if (!Boolean.TRUE.equals(wasActive)) {
            return;
        }
        try {
            ModeHandles handles = resolveModeHandles();
            if (handles == null || !Boolean.TRUE.equals(handles.isRamblerMethod.invoke(null))) {
                return;
            }
            Object notification = handles.getNotificationMethod.invoke(null);
            Collection<?> modes = null;
            if (notification != null) {
                Object rawModes = handles.modesListField.get(notification);
                if (rawModes instanceof Collection<?> col) {
                    modes = col;
                }
            }
            if (modes != null && !modes.contains(handles.voiceModeEnum)
                    && modes.size() == 1 && handles.openVoiceMethod != null) {
                handles.openVoiceMethod.invoke(null);
            }
            handles.endRamblerMethod.invoke(null);
        } catch (Throwable failure) {
            RamblerWaveformPrimitives.logWarningSafely(
                    TAG, "Failed to restore native Voice Toolbar after Rambler idle", failure);
        }
    }

    static boolean isRamblerSelectedForVoiceToolbar() {
        Boolean testOverride = ramblerSelectedOverrideForTesting;
        if (testOverride != null) {
            return testOverride.booleanValue();
        }
        Boolean canonical = invokeCanonicalRamblerSelector(RamblerFlagRuntime.resolveContext());
        if (canonical != null) {
            return canonical.booleanValue();
        }
        return Boolean.TRUE.equals(invokeOfficialSelectionFallback());
    }

    private static Boolean invokeCanonicalRamblerSelector(Context context) {
        String className = RamblerDynamicConfig.VOICE_TOOLBAR_RAMBLER_SELECTOR_CLASS;
        String methodName = RamblerDynamicConfig.VOICE_TOOLBAR_RAMBLER_SELECTOR_METHOD;
        if (context == null || isEmpty(className) || isEmpty(methodName)) {
            return null;
        }
        try {
            ClassLoader loader = resolveClassLoader(context);
            String key = className + '\0' + methodName;
            SelectorHandles handles = cachedSelectorHandles;
            if (handles == null || handles.loader != loader || !handles.key.equals(key)) {
                Method method = Class.forName(className, false, loader).getDeclaredMethod(methodName, Context.class);
                method.setAccessible(true);
                handles = new SelectorHandles(loader, key, method);
                cachedSelectorHandles = handles;
            }
            Object value = handles.method.invoke(null, context);
            return value instanceof Boolean b ? b : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Boolean invokeOfficialSelectionFallback() {
        try {
            Method method = cachedOfficialSelectionMethod;
            if (method == null && !officialSelectionProbed) {
                try {
                    Class<?> cls = Class.forName(
                            OFFICIAL_SELECTION_RUNTIME_CLASS, false, RamblerVoiceToolbarRuntime.class.getClassLoader());
                    method = cls.getMethod("shouldEnableAgenticDictation");
                    cachedOfficialSelectionMethod = method;
                } finally {
                    officialSelectionProbed = true;
                }
            }
            Object value = method == null ? null : method.invoke(null);
            return value instanceof Boolean b ? b : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static void stampAccessPointSource(Object event) throws Exception {
        String eventFieldName = RamblerDynamicConfig.VOICE_TOOLBAR_EVENT_SOURCE_FIELD;
        String sourceClassName = RamblerDynamicConfig.VOICE_TOOLBAR_ACCESS_POINT_SOURCE_CLASS;
        String sourceFieldName = RamblerDynamicConfig.VOICE_TOOLBAR_ACCESS_POINT_SOURCE_FIELD;
        if (isEmpty(eventFieldName) || isEmpty(sourceClassName) || isEmpty(sourceFieldName)) {
            return;
        }
        Class<?> eventClass = event.getClass();
        ClassLoader loader = eventClass.getClassLoader();
        if (loader == null) {
            loader = RamblerVoiceToolbarRuntime.class.getClassLoader();
        }
        String key = eventFieldName + '\0' + sourceClassName + '\0' + sourceFieldName;
        EventSourceHandles handles = cachedEventSourceHandles;
        if (handles == null || handles.loader != loader || handles.eventClass != eventClass || !handles.key.equals(key)) {
            Field eventSourceField = findFieldInHierarchy(eventClass, eventFieldName);
            if (eventSourceField == null) {
                return;
            }
            eventSourceField.setAccessible(true);
            Field markerField = Class.forName(sourceClassName, true, loader).getDeclaredField(sourceFieldName);
            markerField.setAccessible(true);
            Object markerValue = markerField.get(null);
            if (markerValue == null) {
                return;
            }
            handles = new EventSourceHandles(loader, eventClass, key, eventSourceField, markerValue);
            cachedEventSourceHandles = handles;
        }
        handles.eventSourceField.set(event, handles.markerValue);
    }

    private static ModeHandles resolveModeHandles() {
        String notifClassName = RamblerDynamicConfig.VOICE_ORB_NATIVE_TOOLBAR_CLASS;
        String getMethodName = RamblerDynamicConfig.VOICE_TOOLBAR_MODE_NOTIFICATION_GET_METHOD;
        String listFieldName = RamblerDynamicConfig.VOICE_TOOLBAR_MODE_NOTIFICATION_LIST_FIELD;
        String isRamblerName = RamblerDynamicConfig.VOICE_TOOLBAR_MODE_NOTIFICATION_IS_RAMBLER_METHOD;
        String endRamblerName = RamblerDynamicConfig.VOICE_TOOLBAR_MODE_NOTIFICATION_END_RAMBLER_METHOD;
        String openVoiceName = RamblerDynamicConfig.VOICE_ORB_NATIVE_TOOLBAR_OPEN_METHOD;
        String modeEnumClassName = RamblerDynamicConfig.VOICE_TOOLBAR_MODE_ENUM_CLASS;
        String voiceEnumFieldName = RamblerDynamicConfig.VOICE_TOOLBAR_MODE_ENUM_VOICE_FIELD;
        if (isEmpty(notifClassName) || isEmpty(getMethodName) || isEmpty(listFieldName)
                || isEmpty(isRamblerName) || isEmpty(endRamblerName)
                || isEmpty(modeEnumClassName) || isEmpty(voiceEnumFieldName)) {
            return null;
        }
        try {
            ClassLoader loader = resolveClassLoader(RamblerFlagRuntime.resolveContext());
            String key = notifClassName + '\0' + getMethodName + '\0' + listFieldName + '\0'
                    + isRamblerName + '\0' + endRamblerName + '\0' + openVoiceName + '\0'
                    + modeEnumClassName + '\0' + voiceEnumFieldName;
            ModeHandles handles = cachedModeHandles;
            if (handles != null && handles.loader == loader && handles.key.equals(key)) {
                return handles;
            }
            Class<?> notifClass = Class.forName(notifClassName, false, loader);
            Method getNotif = accessibleMethod(notifClass, getMethodName);
            Field listField = notifClass.getDeclaredField(listFieldName);
            listField.setAccessible(true);
            Method isRambler = accessibleMethod(notifClass, isRamblerName);
            Method endRambler = accessibleMethod(notifClass, endRamblerName);
            Method openVoice = null;
            if (!isEmpty(openVoiceName)) {
                try { openVoice = accessibleMethod(notifClass, openVoiceName); } catch (Throwable ignored) {}
            }
            Field voiceField = Class.forName(modeEnumClassName, true, loader).getDeclaredField(voiceEnumFieldName);
            voiceField.setAccessible(true);
            Object voiceEnum = voiceField.get(null);
            if (voiceEnum == null) {
                return null;
            }
            handles = new ModeHandles(loader, key, getNotif, listField, isRambler, endRambler, openVoice, voiceEnum);
            cachedModeHandles = handles;
            return handles;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Method accessibleMethod(Class<?> cls, String name) throws NoSuchMethodException {
        Method m = cls.getDeclaredMethod(name);
        m.setAccessible(true);
        return m;
    }

    private static Field findFieldInHierarchy(Class<?> type, String fieldName) {
        for (Class<?> cur = type; cur != null && cur != Object.class; cur = cur.getSuperclass()) {
            try { return cur.getDeclaredField(fieldName); } catch (NoSuchFieldException ignored) {}
        }
        return null;
    }

    private static ClassLoader resolveClassLoader(Context context) {
        return (context != null && context.getClassLoader() != null)
                ? context.getClassLoader() : RamblerVoiceToolbarRuntime.class.getClassLoader();
    }

    private static boolean isEmpty(String value) { return value == null || value.isEmpty(); }

    static void setRamblerSelectedOverrideForTesting(Boolean selected) { ramblerSelectedOverrideForTesting = selected; }

    static void resetForTesting() {
        PENDING_RAMBLER_LAUNCH_EVENT.remove();
        PRE_IDLE_WIDGET_ACTIVE.remove();
        ramblerSelectedOverrideForTesting = null;
        cachedSelectorHandles = null;
        cachedEventSourceHandles = null;
        cachedModeHandles = null;
    }

    private static final class SelectorHandles {
        final ClassLoader loader;
        final String key;
        final Method method;
        SelectorHandles(ClassLoader loader, String key, Method method) {
            this.loader = loader; this.key = key; this.method = method;
        }
    }

    private static final class EventSourceHandles {
        final ClassLoader loader;
        final Class<?> eventClass;
        final String key;
        final Field eventSourceField;
        final Object markerValue;
        EventSourceHandles(ClassLoader loader, Class<?> eventClass, String key, Field field, Object marker) {
            this.loader = loader; this.eventClass = eventClass; this.key = key;
            this.eventSourceField = field; this.markerValue = marker;
        }
    }

    private static final class ModeHandles {
        final ClassLoader loader;
        final String key;
        final Method getNotificationMethod, isRamblerMethod, endRamblerMethod, openVoiceMethod;
        final Field modesListField;
        final Object voiceModeEnum;
        ModeHandles(ClassLoader loader, String key, Method getNotif, Field listField,
                Method isRambler, Method endRambler, Method openVoice, Object voiceEnum) {
            this.loader = loader; this.key = key; this.getNotificationMethod = getNotif;
            this.modesListField = listField; this.isRamblerMethod = isRambler;
            this.endRamblerMethod = endRambler; this.openVoiceMethod = openVoice; this.voiceModeEnum = voiceEnum;
        }
    }
}
