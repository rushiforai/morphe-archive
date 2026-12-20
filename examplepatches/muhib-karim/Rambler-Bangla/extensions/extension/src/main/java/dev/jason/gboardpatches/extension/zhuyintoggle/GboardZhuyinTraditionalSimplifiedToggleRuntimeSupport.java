package dev.jason.gboardpatches.extension.zhuyintoggle;

import android.content.Context;
import android.view.View;
import dev.jason.gboardpatches.extension.core.GboardReflect;
import java.lang.reflect.*;
import java.util.List;

final class GboardZhuyinTraditionalSimplifiedToggleRuntimeSupport {
    private static final String SOFT_KEY_VIEW_CLASS = "com.google.android.libraries.inputmethod.widgets.SoftKeyView";
    private static final String ACTION_SET_CLASS = "com.google.android.libraries.inputmethod.metadata.SoftKeyDef";
    private static final String ACTION_TYPE_CLASS = "qae";
    private static final String ACTION_DEF_CLASS = "com.google.android.libraries.inputmethod.metadata.ActionDef";
    private static final String ACTION_ENTRY_CLASS = "qbc";
    private static final String ACTION_BUILDER_CLASS = "qaf";
    private static final String METADATA_BUILDER_CLASS = "qcv";
    private static final String INTENTION_CLASS = "qbb";
    private static final String GESTURE_DISPATCHER_CLASS = "qil";
    private static final String PREFERENCE_CLASS = "qvt";
    private static final String PREFERENCE_BASE_CLASS = "cht";
    private static final int PLAIN_TEXT_KEYCODE = -0x2719;
    public static final int PREFERENCE_KEY_RES_ID = 0x7f140966;
    private static final String PREFERENCE_KEY = "enable_sc_tc_conversion_zh_tw";

    private final Method softKeyBindMethod, exactActionLookupMethod, setPopupLabelsMethod, actionBuilderCopyMethod,
            setSingleActionMethod, buildActionMethod, copyMetadataMethod, putActionMethod, buildMetadataMethod,
            preferenceFactoryMethod, preferenceReadMethod, preferenceWriteMethod;
    private final Field softKeyMetadataField, softKeyBindTokenField, metadataKeyIdField, actionDefTypeField,
            actionDefEntriesField, entryKeycodeField, entryPayloadField, actionBuilderTypeField,
            dispatcherContextField, dispatcherPreferenceField;
    private final Constructor<?> actionBuilderConstructor, metadataBuilderConstructor;
    private final Object slideUpActionType, commitIntention;

    GboardZhuyinTraditionalSimplifiedToggleRuntimeSupport(ClassLoader cl) throws ReflectiveOperationException {
        Class<?> softKeyViewClass = resolve(cl, SOFT_KEY_VIEW_CLASS), actionSetClass = resolve(cl, ACTION_SET_CLASS),
                actionTypeClass = resolve(cl, ACTION_TYPE_CLASS), actionDefClass = resolve(cl, ACTION_DEF_CLASS),
                actionEntryClass = resolve(cl, ACTION_ENTRY_CLASS), actionBuilderClass = resolve(cl, ACTION_BUILDER_CLASS),
                metadataBuilderClass = resolve(cl, METADATA_BUILDER_CLASS), intentionClass = resolve(cl, INTENTION_CLASS),
                gestureDispatcherClass = resolve(cl, GESTURE_DISPATCHER_CLASS),
                preferenceClass = resolve(cl, PREFERENCE_CLASS), preferenceBaseClass = resolve(cl, PREFERENCE_BASE_CLASS);

        softKeyBindMethod = softKeyViewClass.getDeclaredMethod("s", actionSetClass, long.class);
        softKeyMetadataField = softKeyViewClass.getDeclaredField("e");
        softKeyBindTokenField = softKeyViewClass.getDeclaredField("f");
        metadataKeyIdField = actionSetClass.getDeclaredField("f");
        actionDefTypeField = f(actionDefClass, "e"); actionDefEntriesField = f(actionDefClass, "f");
        exactActionLookupMethod = m(actionSetClass, "g", actionTypeClass);
        entryKeycodeField = f(actionEntryClass, "c"); entryPayloadField = f(actionEntryClass, "e");
        actionBuilderConstructor = ctor(actionBuilderClass); actionBuilderTypeField = f(actionBuilderClass, "a");
        setPopupLabelsMethod = m(actionBuilderClass, "t", String[].class);
        actionBuilderCopyMethod = actionBuilderClass.getDeclaredMethod("i", actionDefClass);
        setSingleActionMethod = m(actionBuilderClass, "s", int.class, intentionClass, Object.class);
        buildActionMethod = m(actionBuilderClass, "c");
        metadataBuilderConstructor = ctor(metadataBuilderClass); copyMetadataMethod = m(metadataBuilderClass, "k", actionSetClass);
        putActionMethod = m(metadataBuilderClass, "t", actionDefClass); buildMetadataMethod = m(metadataBuilderClass, "b");
        dispatcherContextField = gestureDispatcherClass.getDeclaredField("b");
        dispatcherPreferenceField = gestureDispatcherClass.getDeclaredField("c");
        preferenceFactoryMethod = preferenceClass.getDeclaredMethod("I", Context.class);
        preferenceReadMethod = preferenceBaseClass.getDeclaredMethod("x", int.class, boolean.class);
        preferenceWriteMethod = preferenceClass.getDeclaredMethod("f", String.class, boolean.class);
        for (AccessibleObject m : new AccessibleObject[] {softKeyBindMethod, softKeyMetadataField,
                softKeyBindTokenField, metadataKeyIdField, actionBuilderCopyMethod, dispatcherContextField,
                dispatcherPreferenceField, preferenceFactoryMethod, preferenceReadMethod, preferenceWriteMethod}) m.setAccessible(true);
        slideUpActionType = enumVal(actionTypeClass, "SLIDE_UP"); commitIntention = enumVal(intentionClass, "COMMIT");
    }

    Object currentMetadata(Object v) throws ReflectiveOperationException { return v == null ? null : softKeyMetadataField.get(v); }
    int keyId(Object m) throws ReflectiveOperationException { return m != null && metadataKeyIdField.get(m) instanceof Integer i ? i : View.NO_ID; }
    String actionName(Object a) { return a instanceof Enum<?> e ? e.name() : null; }
    String actionDefinitionName(Object def) throws ReflectiveOperationException { return def == null ? null : actionName(actionDefTypeField.get(def)); }
    boolean isExactPlaceholderMetadata(Object m) throws ReflectiveOperationException { return m != null && isExactPlaceholderAction(exactActionLookupMethod.invoke(m, slideUpActionType)); }

    boolean isExactPlaceholderAction(Object action) throws IllegalAccessException {
        if (action == null || !(actionDefEntriesField.get(action) instanceof List<?> entries) || entries.size() != 1) return false;
        Object entry = entries.get(0);
        return entry != null && entryKeycodeField.getInt(entry) == PLAIN_TEXT_KEYCODE
                && entryPayloadField.get(entry) instanceof CharSequence cs && cs.length() == 0;
    }

    Object buildToggleMetadata(Object meta, String label) throws ReflectiveOperationException {
        if (meta == null || label == null) return meta;
        Object builder = metadataBuilderConstructor.newInstance(); copyMetadataMethod.invoke(builder, meta);
        Object ab = actionBuilderConstructor.newInstance(); actionBuilderTypeField.set(ab, slideUpActionType);
        setPopupLabelsMethod.invoke(ab, (Object) new String[] {label});
        setSingleActionMethod.invoke(ab, PLAIN_TEXT_KEYCODE, commitIntention, "");
        putActionMethod.invoke(builder, buildActionMethod.invoke(ab));
        Object built = buildMetadataMethod.invoke(builder); return built != null ? built : meta;
    }

    Object copyPopupActionWithLabel(Object actionDef, String label) throws ReflectiveOperationException {
        if (actionDef == null || label == null) return actionDef;
        Object builder = actionBuilderConstructor.newInstance(); actionBuilderCopyMethod.invoke(builder, actionDef);
        setPopupLabelsMethod.invoke(builder, (Object) new String[] {label});
        Object built = buildActionMethod.invoke(builder); return built != null ? built : actionDef;
    }

    void rebind(Object softKeyView, Object metadata) throws ReflectiveOperationException {
        if (softKeyView == null || metadata == null) return;
        long token = softKeyBindTokenField.get(softKeyView) instanceof Long l ? l : 0L;
        softKeyBindMethod.invoke(softKeyView, metadata, token);
    }

    Context dispatcherContext(Object d) throws ReflectiveOperationException { return d != null && dispatcherContextField.get(d) instanceof Context c ? c : null; }
    Object dispatcherPreferences(Object d) throws ReflectiveOperationException { return d == null ? null : dispatcherPreferenceField.get(d); }
    Boolean readSimplifiedEnabled(Context c) throws ReflectiveOperationException { return c == null ? null : readSimplifiedEnabled(preferenceFactoryMethod.invoke(null, c)); }
    Boolean readSimplifiedEnabled(Object p) throws ReflectiveOperationException {
        return p != null && preferenceReadMethod.invoke(p, PREFERENCE_KEY_RES_ID, Boolean.FALSE) instanceof Boolean b ? b : null;
    }
    boolean writeSimplifiedEnabled(Object p, boolean enabled) throws ReflectiveOperationException {
        if (p == null) return false; preferenceWriteMethod.invoke(p, PREFERENCE_KEY, enabled); return true;
    }

    private static Class<?> resolve(ClassLoader cl, String n) throws ClassNotFoundException {
        Class<?> c = GboardReflect.classOrNull(n, cl); if (c == null) throw new ClassNotFoundException(n); return c;
    }
    private static Field f(Class<?> c, String n) throws NoSuchFieldException {
        Field f = GboardReflect.findField(c, n); if (f == null) throw new NoSuchFieldException(c.getName() + "#" + n); return f;
    }
    private static Method m(Class<?> c, String n, Class<?>... p) throws NoSuchMethodException {
        Method m = GboardReflect.findMethod(c, n, p); if (m == null) throw new NoSuchMethodException(c.getName() + "#" + n); return m;
    }
    private static Constructor<?> ctor(Class<?> c) throws NoSuchMethodException { Constructor<?> ct = c.getDeclaredConstructor(); ct.setAccessible(true); return ct; }
    @SuppressWarnings({"rawtypes", "unchecked"})
    private static Object enumVal(Class<?> cls, String name) { return Enum.valueOf((Class<? extends Enum>) cls.asSubclass(Enum.class), name); }
}
