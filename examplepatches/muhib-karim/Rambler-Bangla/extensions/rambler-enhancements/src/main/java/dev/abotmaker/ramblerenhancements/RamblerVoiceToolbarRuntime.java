package dev.abotmaker.ramblerenhancements;

import android.content.Context;
import android.util.Log;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Collection;

/**
 * Runtime bridge that keeps Google's native horizontal &amp; vertical floating Voice Toolbar
 * ("Seamless voice typing") in 1:1 parity with the user's active voice selector on the keyboard:
 *
 * <ul>
 *   <li>When <b>Rambler+</b> is selected, Gboard's {@code VoiceImeUtils.sendLaunchVoiceEventToInputBundle}
 *       ({@code -10042}) is redirected to Rambler+ ({@code -10217}) with the canonical access-point
 *       source marker ({@code AccessPointEventSource}) so {@code AgenticDictationExtension} starts
 *       Rambler+ directly instead of falling back to stock Google Voice.</li>
 *   <li>When <b>Normal Voice</b> is selected, {@code -10042} is left completely untouched so normal
 *       Google Voice runs directly.</li>
 *   <li>In the non-AL widget Rambler fallback controller, returning to {@code IDLING} cleanly pops
 *       the transient {@code RAMBLER} accessory mode back to {@code VOICE} so the user's floating
 *       horizontal/vertical Voice Toolbar stays visible at its dragged position.</li>
 * </ul>
 */
public final class RamblerVoiceToolbarRuntime {
    private static final String TAG = "RamblerVoiceToolbar";
    private static final String OFFICIAL_SELECTION_RUNTIME_CLASS =
            "dev.jason.gboardpatches.extension.rambler.GboardRamblerOfficialSelectionRuntime";

    /** Stock Gboard {@code LAUNCH_VOICE_IME} keycode. */
    public static final int KEYCODE_LAUNCH_VOICE_IME = -10042;
    /** Stock Gboard {@code LAUNCH_RAMBLER} / Agentic Dictation keycode. */
    public static final int KEYCODE_LAUNCH_RAMBLER = -10217;

    private static final ThreadLocal<Boolean> PENDING_RAMBLER_LAUNCH_EVENT =
            new ThreadLocal<Boolean>();
    private static final ThreadLocal<Boolean> PRE_IDLE_WIDGET_ACTIVE =
            new ThreadLocal<Boolean>();

    private static volatile Boolean ramblerSelectedOverrideForTesting;
    private static volatile SelectorHandles cachedSelectorHandles;
    private static volatile EventSourceHandles cachedEventSourceHandles;
    private static volatile ModeHandles cachedModeHandles;

    private RamblerVoiceToolbarRuntime() {
    }

    /**
     * Hook invoked inside {@code VoiceImeUtils.sendLaunchVoiceEventToInputBundle} immediately after
     * loading {@code const/16 -10042}. Returns {@link #KEYCODE_LAUNCH_RAMBLER} when Rambler+ is
     * currently selected, or {@code stockKeyCode} when Normal Voice is selected (fail-closed).
     */
    public static int resolveLaunchVoiceKeyCode(int stockKeyCode) {
        PENDING_RAMBLER_LAUNCH_EVENT.remove();
        if (stockKeyCode != KEYCODE_LAUNCH_VOICE_IME) {
            return stockKeyCode;
        }
        try {
            if (isRamblerSelectedForVoiceToolbar()) {
                PENDING_RAMBLER_LAUNCH_EVENT.set(Boolean.TRUE);
                return KEYCODE_LAUNCH_RAMBLER;
            }
        } catch (Throwable failure) {
            logWarningSafely("Failed to resolve voice toolbar launch keycode", failure);
        }
        return stockKeyCode;
    }

    /**
     * Hook invoked immediately after {@code Event.create(-10217, data)} inside
     * {@code VoiceImeUtils.sendLaunchVoiceEventToInputBundle}. When
     * {@link #resolveLaunchVoiceKeyCode(int)} rewrote {@code -10042} to {@code -10217}, stamps the
     * canonical access-point source marker onto {@code event} so {@code AgenticDictationExtension}
     * accepts the event even when {@code agentic_dictation_activation_type == 2L} (tap-and-hold).
     */
    public static void prepareLaunchEventForRamblerIfNeeded(Object event) {
        Boolean pending = PENDING_RAMBLER_LAUNCH_EVENT.get();
        PENDING_RAMBLER_LAUNCH_EVENT.remove();
        if (!Boolean.TRUE.equals(pending) || event == null) {
            return;
        }
        try {
            stampAccessPointSource(event);
        } catch (Throwable failure) {
            logWarningSafely("Failed to stamp Rambler access-point source onto launch event", failure);
        }
    }

    /**
     * Hook invoked at entry to the non-AL widget Rambler controller's {@code onIdle()} method
     * before {@code super.onIdle()} resets the state field to {@code IDLING}.
     */
    public static void capturePreIdleWidgetState(Object preIdleState) {
        boolean wasActive = preIdleState != null && !"IDLING".equals(preIdleState.toString());
        if (wasActive) {
            PRE_IDLE_WIDGET_ACTIVE.set(Boolean.TRUE);
        } else {
            PRE_IDLE_WIDGET_ACTIVE.remove();
        }
    }

    /**
     * Hook invoked right before returning from the non-AL widget Rambler controller's
     * {@code onIdle()} method. Pops {@code RAMBLER} back to the floating {@code VOICE} toolbar
     * when a dictation session just finished.
     */
    public static void restoreVoiceToolbarAfterRamblerIdle() {
        Boolean wasActive = PRE_IDLE_WIDGET_ACTIVE.get();
        PRE_IDLE_WIDGET_ACTIVE.remove();
        if (!Boolean.TRUE.equals(wasActive)) {
            return;
        }
        try {
            ModeHandles handles = resolveModeHandles();
            if (handles == null) {
                return;
            }
            Object isRambler = handles.isRamblerMethod.invoke(null);
            if (!Boolean.TRUE.equals(isRambler)) {
                return;
            }
            Object notification = handles.getNotificationMethod.invoke(null);
            Collection<?> modes = null;
            if (notification != null) {
                Object rawModes = handles.modesListField.get(notification);
                if (rawModes instanceof Collection<?>) {
                    modes = (Collection<?>) rawModes;
                }
            }
            if (modes != null && modes.contains(handles.voiceModeEnum)) {
                handles.endRamblerMethod.invoke(null);
            } else if (modes != null && modes.size() == 1) {
                if (handles.openVoiceMethod != null) {
                    handles.openVoiceMethod.invoke(null);
                }
                handles.endRamblerMethod.invoke(null);
            } else {
                handles.endRamblerMethod.invoke(null);
            }
        } catch (Throwable failure) {
            logWarningSafely("Failed to restore native Voice Toolbar after Rambler idle", failure);
        }
    }

    static boolean isRamblerSelectedForVoiceToolbar() {
        Boolean testOverride = ramblerSelectedOverrideForTesting;
        if (testOverride != null) {
            return testOverride.booleanValue();
        }
        Context context = RamblerFlagRuntime.resolveContext();
        Boolean canonical = invokeCanonicalRamblerSelector(context);
        if (canonical != null) {
            return canonical.booleanValue();
        }
        Boolean officialFallback = invokeOfficialSelectionFallback();
        return Boolean.TRUE.equals(officialFallback);
    }

    private static Boolean invokeCanonicalRamblerSelector(Context context) {
        if (context == null) {
            return null;
        }
        String className = RamblerDynamicConfig.VOICE_TOOLBAR_RAMBLER_SELECTOR_CLASS;
        String methodName = RamblerDynamicConfig.VOICE_TOOLBAR_RAMBLER_SELECTOR_METHOD;
        if (isEmpty(className) || isEmpty(methodName)) {
            return null;
        }
        try {
            ClassLoader loader = resolveClassLoader(context);
            SelectorHandles handles = cachedSelectorHandles;
            if (handles == null || !handles.matches(loader, className, methodName)) {
                Class<?> selectorClass = Class.forName(className, false, loader);
                Method method = selectorClass.getDeclaredMethod(methodName, Context.class);
                method.setAccessible(true);
                handles = new SelectorHandles(loader, className, methodName, method);
                cachedSelectorHandles = handles;
            }
            Object value = handles.method.invoke(null, context);
            return value instanceof Boolean ? (Boolean) value : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static volatile Method cachedOfficialSelectionMethod;
    private static volatile boolean officialSelectionProbed;

    private static Boolean invokeOfficialSelectionFallback() {
        try {
            Method method = cachedOfficialSelectionMethod;
            if (method == null && !officialSelectionProbed) {
                try {
                    ClassLoader loader = RamblerVoiceToolbarRuntime.class.getClassLoader();
                    Class<?> runtimeClass = Class.forName(OFFICIAL_SELECTION_RUNTIME_CLASS, false, loader);
                    method = runtimeClass.getMethod("shouldEnableAgenticDictation");
                    cachedOfficialSelectionMethod = method;
                } finally {
                    officialSelectionProbed = true;
                }
            }
            if (method == null) {
                return null;
            }
            Object value = method.invoke(null);
            return value instanceof Boolean ? (Boolean) value : null;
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
        EventSourceHandles handles = cachedEventSourceHandles;
        if (handles == null || !handles.matches(
                loader, eventClass, eventFieldName, sourceClassName, sourceFieldName)) {
            Field eventSourceField = findFieldInHierarchy(eventClass, eventFieldName);
            if (eventSourceField == null) {
                return;
            }
            eventSourceField.setAccessible(true);
            Class<?> sourceClass = Class.forName(sourceClassName, true, loader);
            Field markerField = sourceClass.getDeclaredField(sourceFieldName);
            markerField.setAccessible(true);
            Object markerValue = markerField.get(null);
            if (markerValue == null) {
                return;
            }
            handles = new EventSourceHandles(
                    loader,
                    eventClass,
                    eventFieldName,
                    sourceClassName,
                    sourceFieldName,
                    eventSourceField,
                    markerValue);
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
        if (isEmpty(notifClassName)
                || isEmpty(getMethodName)
                || isEmpty(listFieldName)
                || isEmpty(isRamblerName)
                || isEmpty(endRamblerName)
                || isEmpty(modeEnumClassName)
                || isEmpty(voiceEnumFieldName)) {
            return null;
        }
        try {
            ClassLoader loader = resolveClassLoader(RamblerFlagRuntime.resolveContext());
            ModeHandles handles = cachedModeHandles;
            if (handles != null && handles.matches(
                    loader,
                    notifClassName,
                    getMethodName,
                    listFieldName,
                    isRamblerName,
                    endRamblerName,
                    openVoiceName,
                    modeEnumClassName,
                    voiceEnumFieldName)) {
                return handles;
            }
            Class<?> notifClass = Class.forName(notifClassName, false, loader);
            Method getNotif = notifClass.getDeclaredMethod(getMethodName);
            getNotif.setAccessible(true);
            Field listField = notifClass.getDeclaredField(listFieldName);
            listField.setAccessible(true);
            Method isRambler = notifClass.getDeclaredMethod(isRamblerName);
            isRambler.setAccessible(true);
            Method endRambler = notifClass.getDeclaredMethod(endRamblerName);
            endRambler.setAccessible(true);
            Method openVoice = null;
            if (!isEmpty(openVoiceName)) {
                try {
                    openVoice = notifClass.getDeclaredMethod(openVoiceName);
                    openVoice.setAccessible(true);
                } catch (Throwable ignored) {
                    openVoice = null;
                }
            }
            Class<?> modeEnumClass = Class.forName(modeEnumClassName, true, loader);
            Field voiceField = modeEnumClass.getDeclaredField(voiceEnumFieldName);
            voiceField.setAccessible(true);
            Object voiceEnum = voiceField.get(null);
            if (voiceEnum == null) {
                return null;
            }
            handles = new ModeHandles(
                    loader,
                    notifClassName,
                    getMethodName,
                    listFieldName,
                    isRamblerName,
                    endRamblerName,
                    openVoiceName,
                    modeEnumClassName,
                    voiceEnumFieldName,
                    getNotif,
                    listField,
                    isRambler,
                    endRambler,
                    openVoice,
                    voiceEnum);
            cachedModeHandles = handles;
            return handles;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Field findFieldInHierarchy(Class<?> type, String fieldName) {
        Class<?> current = type;
        while (current != null && current != Object.class) {
            try {
                return current.getDeclaredField(fieldName);
            } catch (NoSuchFieldException ignored) {
                current = current.getSuperclass();
            }
        }
        return null;
    }

    private static ClassLoader resolveClassLoader(Context context) {
        if (context != null && context.getClassLoader() != null) {
            return context.getClassLoader();
        }
        return RamblerVoiceToolbarRuntime.class.getClassLoader();
    }

    private static boolean isEmpty(String value) {
        return value == null || value.isEmpty();
    }

    private static void logWarningSafely(String message, Throwable failure) {
        try {
            Log.w(TAG, message, failure);
        } catch (Throwable ignored) {
            // Hooks must never throw into Gboard.
        }
    }

    static void setRamblerSelectedOverrideForTesting(Boolean selected) {
        ramblerSelectedOverrideForTesting = selected;
    }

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
        final String className;
        final String methodName;
        final Method method;

        SelectorHandles(ClassLoader loader, String className, String methodName, Method method) {
            this.loader = loader;
            this.className = className;
            this.methodName = methodName;
            this.method = method;
        }

        boolean matches(ClassLoader loader, String className, String methodName) {
            return this.loader == loader
                    && this.className.equals(className)
                    && this.methodName.equals(methodName);
        }
    }

    private static final class EventSourceHandles {
        final ClassLoader loader;
        final Class<?> eventClass;
        final String eventFieldName;
        final String sourceClassName;
        final String sourceFieldName;
        final Field eventSourceField;
        final Object markerValue;

        EventSourceHandles(
                ClassLoader loader,
                Class<?> eventClass,
                String eventFieldName,
                String sourceClassName,
                String sourceFieldName,
                Field eventSourceField,
                Object markerValue) {
            this.loader = loader;
            this.eventClass = eventClass;
            this.eventFieldName = eventFieldName;
            this.sourceClassName = sourceClassName;
            this.sourceFieldName = sourceFieldName;
            this.eventSourceField = eventSourceField;
            this.markerValue = markerValue;
        }

        boolean matches(
                ClassLoader loader,
                Class<?> eventClass,
                String eventFieldName,
                String sourceClassName,
                String sourceFieldName) {
            return this.loader == loader
                    && this.eventClass == eventClass
                    && this.eventFieldName.equals(eventFieldName)
                    && this.sourceClassName.equals(sourceClassName)
                    && this.sourceFieldName.equals(sourceFieldName);
        }
    }

    private static final class ModeHandles {
        final ClassLoader loader;
        final String notifClassName;
        final String getMethodName;
        final String listFieldName;
        final String isRamblerName;
        final String endRamblerName;
        final String openVoiceName;
        final String modeEnumClassName;
        final String voiceEnumFieldName;
        final Method getNotificationMethod;
        final Field modesListField;
        final Method isRamblerMethod;
        final Method endRamblerMethod;
        final Method openVoiceMethod;
        final Object voiceModeEnum;

        ModeHandles(
                ClassLoader loader,
                String notifClassName,
                String getMethodName,
                String listFieldName,
                String isRamblerName,
                String endRamblerName,
                String openVoiceName,
                String modeEnumClassName,
                String voiceEnumFieldName,
                Method getNotificationMethod,
                Field modesListField,
                Method isRamblerMethod,
                Method endRamblerMethod,
                Method openVoiceMethod,
                Object voiceModeEnum) {
            this.loader = loader;
            this.notifClassName = notifClassName;
            this.getMethodName = getMethodName;
            this.listFieldName = listFieldName;
            this.isRamblerName = isRamblerName;
            this.endRamblerName = endRamblerName;
            this.openVoiceName = openVoiceName;
            this.modeEnumClassName = modeEnumClassName;
            this.voiceEnumFieldName = voiceEnumFieldName;
            this.getNotificationMethod = getNotificationMethod;
            this.modesListField = modesListField;
            this.isRamblerMethod = isRamblerMethod;
            this.endRamblerMethod = endRamblerMethod;
            this.openVoiceMethod = openVoiceMethod;
            this.voiceModeEnum = voiceModeEnum;
        }

        boolean matches(
                ClassLoader loader,
                String notifClassName,
                String getMethodName,
                String listFieldName,
                String isRamblerName,
                String endRamblerName,
                String openVoiceName,
                String modeEnumClassName,
                String voiceEnumFieldName) {
            return this.loader == loader
                    && this.notifClassName.equals(notifClassName)
                    && this.getMethodName.equals(getMethodName)
                    && this.listFieldName.equals(listFieldName)
                    && this.isRamblerName.equals(isRamblerName)
                    && this.endRamblerName.equals(endRamblerName)
                    && ((this.openVoiceName == null && openVoiceName == null)
                            || (this.openVoiceName != null && this.openVoiceName.equals(openVoiceName)))
                    && this.modeEnumClassName.equals(modeEnumClassName)
                    && this.voiceEnumFieldName.equals(voiceEnumFieldName);
        }
    }
}
