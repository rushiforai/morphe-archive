package dev.jason.gboardpatches.extension.zhuyinslide;

import dev.jason.gboardpatches.extension.core.GboardReflect;
import java.lang.reflect.*;
import java.util.*;

final class GboardZhuyinSlideRuntimeSupport {
    private static final String SOFT_KEY_VIEW_CLASS = "com.google.android.libraries.inputmethod.widgets.SoftKeyView",
            ACTION_SET_CLASS = "com.google.android.libraries.inputmethod.metadata.SoftKeyDef",
            ACTION_TYPE_CLASS = "qae", ACTION_DEF_CLASS = "com.google.android.libraries.inputmethod.metadata.ActionDef",
            ACTION_ENTRY_CLASS = "qbc", ACTION_BUILDER_CLASS = "qaf", METADATA_BUILDER_CLASS = "qcv",
            INTENTION_CLASS = "qbb", POINTER_TRACKER_CLASS = "qin";
    private static final int PLAIN_TEXT_KEYCODE = -0x2719;

    private final Field softKeyMetadataField, pointerCurrentOwnerField, keyLabelTextsField,
            actionEntriesField, actionEntryPayloadField, actionBuilderTypeField;
    private final Method exactActionLookupMethod, setPopupLabelsMethod, setSingleActionMethod,
            buildActionMethod, copyMetadataMethod, putActionMethod, buildMetadataMethod,
            currentActionMethod, resolveGestureActionMethod;
    private final Constructor<?> actionBuilderConstructor, metadataBuilderConstructor;
    private final Object pressActionType, longPressActionType, slideUpActionType, slideDownActionType, commitIntention;

    GboardZhuyinSlideRuntimeSupport(ClassLoader cl) throws ReflectiveOperationException {
        Class<?> softKeyViewClass = resolve(cl, SOFT_KEY_VIEW_CLASS), actionSetClass = resolve(cl, ACTION_SET_CLASS),
                actionTypeClass = resolve(cl, ACTION_TYPE_CLASS), actionDefClass = resolve(cl, ACTION_DEF_CLASS),
                actionEntryClass = resolve(cl, ACTION_ENTRY_CLASS), actionBuilderClass = resolve(cl, ACTION_BUILDER_CLASS),
                metadataBuilderClass = resolve(cl, METADATA_BUILDER_CLASS), intentionClass = resolve(cl, INTENTION_CLASS),
                pointerTrackerClass = resolve(cl, POINTER_TRACKER_CLASS);
        softKeyViewClass.getDeclaredMethod("s", actionSetClass, long.class);
        softKeyMetadataField = f(softKeyViewClass, "e");
        pointerCurrentOwnerField = pointerTrackerClass.getDeclaredField("m");
        actionSetClass.getDeclaredField("h");
        keyLabelTextsField = actionSetClass.getDeclaredField("i");
        exactActionLookupMethod = actionSetClass.getDeclaredMethod("g", actionTypeClass);
        actionSetClass.getDeclaredMethod("h", actionTypeClass);
        actionEntriesField = f(actionDefClass, "f"); actionEntryPayloadField = f(actionEntryClass, "e");
        actionBuilderConstructor = ctor(actionBuilderClass); actionBuilderTypeField = f(actionBuilderClass, "a");
        setPopupLabelsMethod = m(actionBuilderClass, "t", String[].class);
        setSingleActionMethod = m(actionBuilderClass, "s", int.class, intentionClass, Object.class);
        buildActionMethod = m(actionBuilderClass, "c");
        metadataBuilderConstructor = ctor(metadataBuilderClass); copyMetadataMethod = m(metadataBuilderClass, "k", actionSetClass);
        putActionMethod = m(metadataBuilderClass, "t", actionDefClass); buildMetadataMethod = m(metadataBuilderClass, "b");
        currentActionMethod = pointerTrackerClass.getDeclaredMethod("i");
        resolveGestureActionMethod = pointerTrackerClass.getDeclaredMethod("h", float.class, float.class, actionTypeClass);
        for (AccessibleObject m : new AccessibleObject[] {pointerCurrentOwnerField, keyLabelTextsField,
                exactActionLookupMethod, currentActionMethod, resolveGestureActionMethod}) m.setAccessible(true);
        pressActionType = enumVal(actionTypeClass, "PRESS"); longPressActionType = enumVal(actionTypeClass, "LONG_PRESS");
        slideUpActionType = enumVal(actionTypeClass, "SLIDE_UP"); slideDownActionType = enumVal(actionTypeClass, "SLIDE_DOWN");
        commitIntention = enumVal(intentionClass, "COMMIT");
    }

    Object currentMetadata(Object v) throws ReflectiveOperationException { return v == null ? null : softKeyMetadataField.get(v); }
    boolean hasCurrentOwner(Object t) throws ReflectiveOperationException { return t != null && pointerCurrentOwnerField.get(t) != null; }
    Object pressAction(Object m) throws ReflectiveOperationException { return findExactAction(m, pressActionType); }
    Object longPressAction(Object m) throws ReflectiveOperationException { return findExactAction(m, longPressActionType); }
    Object slideUpAction(Object m) throws ReflectiveOperationException { return findExactAction(m, slideUpActionType); }
    Object slideDownAction(Object m) throws ReflectiveOperationException { return findExactAction(m, slideDownActionType); }
    Object findExactAction(Object m, Object t) throws ReflectiveOperationException { return m == null || t == null ? null : exactActionLookupMethod.invoke(m, t); }

    String primaryLabel(Object meta) throws ReflectiveOperationException {
        if (meta == null || !(keyLabelTextsField.get(meta) instanceof List<?> labels)) return null;
        for (Object l : labels) if (l != null && !l.toString().trim().isEmpty()) return l.toString();
        return null;
    }

    String[] payloadTokens(Object actionDef) throws ReflectiveOperationException {
        if (actionDef == null || !(actionEntriesField.get(actionDef) instanceof List<?> entries)) return new String[0];
        List<String> tokens = new ArrayList<>();
        for (Object e : entries) {
            Object p = e == null ? null : actionEntryPayloadField.get(e);
            if (p instanceof CharSequence && !p.toString().trim().isEmpty()) tokens.add(p.toString());
        }
        return tokens.toArray(new String[0]);
    }
    String singlePayload(Object def) throws ReflectiveOperationException { String[] t = payloadTokens(def); return t.length == 0 ? null : t[0]; }

    Object buildPatchedMetadata(Object meta, GboardZhuyinSlidePolicy.PatchPlan plan) throws ReflectiveOperationException {
        Object builder = metadataBuilderConstructor.newInstance();
        copyMetadataMethod.invoke(builder, meta);
        if (plan.slideUpText != null) putActionMethod.invoke(builder, buildPlainTextAction(slideUpActionType, plan.slideUpText));
        if (plan.slideDownText != null) putActionMethod.invoke(builder, buildPlainTextAction(slideDownActionType, plan.slideDownText));
        return buildMetadataMethod.invoke(builder);
    }

    Object resolveGestureAction(Object t, float x, float y) throws ReflectiveOperationException {
        return resolveGestureActionMethod.invoke(t, x, y, currentActionMethod.invoke(t));
    }
    boolean isVerticalAction(Object a) { return a instanceof Enum<?> e && ("SLIDE_UP".equals(e.name()) || "SLIDE_DOWN".equals(e.name())); }

    private Object buildPlainTextAction(Object type, String text) throws ReflectiveOperationException {
        Object b = actionBuilderConstructor.newInstance(); actionBuilderTypeField.set(b, type);
        setPopupLabelsMethod.invoke(b, (Object) new String[] {text});
        setSingleActionMethod.invoke(b, PLAIN_TEXT_KEYCODE, commitIntention, text);
        return buildActionMethod.invoke(b);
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
