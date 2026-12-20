package dev.jason.gboardpatches.extension.longpressquickactions;

import android.content.Context;
import android.inputmethodservice.InputMethodService;
import android.util.TypedValue;
import java.lang.reflect.*;
import java.util.List;
import java.util.concurrent.Future;
import dev.jason.gboardpatches.extension.core.GboardReflect;

public final class GboardLongPressQuickActionsReflectionHandles {
    private static final int POPUP_LAYOUT_ATTR_ID = 0x7f040271;
    public final Method softKeyBindMethod, inputEventMethod, pointerOwnerMethod;
    private final Field softKeyMetadataField, keyIdField, actionEntriesField, popupLabelsField, popupIconsField,
            entryKeycodeField, entryPayloadField, actionBuilderTypeField, actionBuilderIconsField, actionBuilderPopupLayoutField,
            eventActionTypeField, eventEntriesField, eventMetadataField;
    private final Method exactActionLookupMethod, setActionEntriesMethod, setPopupLabelsMethod, copyActionMethod, buildActionMethod,
            scheduleLongPressMethod, copyMetadataMethod, putActionMethod, buildMetadataMethod, eventFactoryMethod;
    private final Constructor<?> entryConstructor, actionBuilderConstructor, metadataBuilderConstructor;
    private final Class<?> actionEntryClass;
    private final Object pressActionType, longPressActionType;
    private volatile Field longPressFutureField, eventSubtypeField;

    public GboardLongPressQuickActionsReflectionHandles(ClassLoader cl) throws Throwable {
        Class<?> skv = reqClass(cl, "com.google.android.libraries.inputmethod.widgets.SoftKeyView"),
                asd = reqClass(cl, "com.google.android.libraries.inputmethod.metadata.SoftKeyDef"),
                at = reqClass(cl, "qae"), ad = reqClass(cl, "com.google.android.libraries.inputmethod.metadata.ActionDef"),
                ab = reqClass(cl, "qaf"), mb = reqClass(cl, "qcv"), intent = reqClass(cl, "qbb"),
                ev = reqClass(cl, "ohe"), ims = reqClass(cl, "phr"), pt = reqClass(cl, "qin");
        actionEntryClass = reqClass(cl, "qbc");
        softKeyBindMethod = reqMethod(skv, "s", asd, long.class);
        inputEventMethod = reqMethod(ims, "aw", ev);
        pointerOwnerMethod = reqMethod(pt, "B", skv, float.class, float.class, long.class, int.class);
        if (!InputMethodService.class.isAssignableFrom(ims) || inputEventMethod.getDeclaringClass() != ims
                || inputEventMethod.getReturnType() != boolean.class || inputEventMethod.getParameterCount() != 1
                || !Modifier.isPublic(inputEventMethod.getModifiers()) || !Modifier.isFinal(inputEventMethod.getModifiers())) {
            throw new IllegalArgumentException("oup#au(nur) binding shape mismatch");
        }
        softKeyMetadataField = reqField(skv, "e"); keyIdField = reqField(asd, "f");
        reqField(asd, "h"); reqField(asd, "i"); exactActionLookupMethod = reqMethod(asd, "g", at);
        reqField(ad, "e"); reqField(ad, "i");
        actionEntriesField = reqField(ad, "f"); popupLabelsField = reqField(ad, "p"); popupIconsField = reqField(ad, "q");
        entryKeycodeField = reqField(actionEntryClass, "c"); entryPayloadField = reqField(actionEntryClass, "e");
        entryConstructor = reqCtor(actionEntryClass, int.class, intent, Object.class, int.class);
        actionBuilderConstructor = reqCtor(ab); actionBuilderTypeField = reqField(ab, "a");
        setActionEntriesMethod = reqMethod(ab, "n", Array.newInstance(actionEntryClass, 0).getClass());
        setPopupLabelsMethod = reqMethod(ab, "t", String[].class);
        actionBuilderIconsField = reqField(ab, "d"); actionBuilderPopupLayoutField = reqField(ab, "g");
        copyActionMethod = reqMethod(ab, "i", ad); buildActionMethod = reqMethod(ab, "c");
        scheduleLongPressMethod = reqMethod(pt, "y");
        metadataBuilderConstructor = reqCtor(mb); copyMetadataMethod = reqMethod(mb, "k", asd);
        putActionMethod = reqMethod(mb, "t", ad); buildMetadataMethod = reqMethod(mb, "b");
        eventActionTypeField = reqField(ev, "a"); eventEntriesField = reqField(ev, "b"); eventMetadataField = reqField(ev, "c");
        Method ef = GboardReflect.findMethod(ev, "d", actionEntryClass);
        eventFactoryMethod = ef != null && Modifier.isPublic(ef.getModifiers()) && Modifier.isStatic(ef.getModifiers()) && ef.getReturnType() == ev ? ef : null;
        pressActionType = enumValue(at, "PRESS"); longPressActionType = enumValue(at, "LONG_PRESS");
    }

    public Object extractSoftKeyMetadata(Object skv) throws IllegalAccessException { return skv == null ? null : softKeyMetadataField.get(skv); }
    public int extractKeyId(Object md) throws IllegalAccessException { return md == null ? 0 : keyIdField.getInt(md); }
    public String extractPressText(Object md) throws Throwable { return firstEntryPayload(findExactAction(md, pressActionType)) instanceof CharSequence cs ? cs.toString() : null; }
    public int extractPressCarrierCode(Object md) throws Throwable { return firstEntryCode(findExactAction(md, pressActionType)); }

    public int[] extractLongPressCodes(Object md) throws Throwable {
        Object[] entries = extractEntries(findExactAction(md, longPressActionType));
        int[] out = new int[entries.length];
        for (int i = 0; i < entries.length; i++) out[i] = entries[i] == null ? 0 : entryKeycodeField.getInt(entries[i]);
        return out;
    }

    public Object appendShiftChordActions(Object md, int downCode, Object downPayload, int upCode) throws Throwable {
        Object downT = enumValue(pressActionType.getClass(), "DOWN"), upT = enumValue(pressActionType.getClass(), "UP");
        if (md == null || findExactAction(md, downT) != null || findExactAction(md, upT) != null) return null;
        Object downAct = buildSingleEntryAction(downT, downCode, downPayload), upAct = buildSingleEntryAction(upT, upCode, null);
        return downAct == null || upAct == null ? null : buildMetadataWithActions(md, downAct, upAct);
    }

    private Object buildSingleEntryAction(Object type, int code, Object payload) throws Throwable {
        Object ab = actionBuilderConstructor.newInstance(), entries = Array.newInstance(actionEntryClass, 1);
        actionBuilderTypeField.set(ab, type); Array.set(entries, 0, entryConstructor.newInstance(code, null, payload, Integer.MAX_VALUE));
        setActionEntriesMethod.invoke(ab, entries); return buildActionMethod.invoke(ab);
    }

    private Object buildMetadataWithActions(Object md, Object... actions) throws Throwable {
        Object mb = metadataBuilderConstructor.newInstance();
        copyMetadataMethod.invoke(mb, md);
        for (Object a : actions) putActionMethod.invoke(mb, a);
        return buildMetadataMethod.invoke(mb);
    }

    public boolean isStockGlobeMetadata(Object md) throws Throwable {
        Object press = findExactAction(md, pressActionType), lp = findExactAction(md, longPressActionType);
        return firstEntryCode(press) == -0x271b && "globe".equals(firstEntryPayload(press))
                && firstEntryCode(lp) == -0x2726 && "globe".equals(firstEntryPayload(lp));
    }

    public Object insertLongPressAction(Context ctx, Object md, GboardLongPressQuickActionsPolicy.QuickAction action, boolean first) throws Throwable {
        Object existing = findExactAction(md, longPressActionType), ab = actionBuilderConstructor.newInstance();
        Object[] entries = extractEntries(existing);
        if (existing != null) copyActionMethod.invoke(ab, existing);
        else {
            TypedValue tv = new TypedValue();
            if (ctx == null || !ctx.getTheme().resolveAttribute(POPUP_LAYOUT_ATTR_ID, tv, true) || tv.resourceId == 0 || tv.resourceId == POPUP_LAYOUT_ATTR_ID) return null;
            actionBuilderTypeField.set(ab, longPressActionType); actionBuilderPopupLayoutField.setInt(ab, tv.resourceId);
        }
        Object entry = entryConstructor.newInstance(action.actionCode, null, null, Integer.MAX_VALUE);
        setActionEntriesMethod.invoke(ab, GboardLongPressShortcutPlacement.entries(actionEntryClass, entries, entry, first));
        setPopupLabelsMethod.invoke(ab, (Object) GboardLongPressShortcutPlacement.labels(
                existing != null && popupLabelsField.get(existing) instanceof List<?> l ? l.toArray(new String[0]) : new String[0], entries.length, first));
        actionBuilderIconsField.set(ab, GboardLongPressShortcutPlacement.icons(
                existing != null && popupIconsField.get(existing) instanceof int[] a ? a : new int[0], entries.length, action.iconResId, first));
        Object built = buildActionMethod.invoke(ab);
        return built == null ? null : buildMetadataWithActions(md, built);
    }

    public void scheduleLongPress(Object pt) throws Throwable { if (pt != null) scheduleLongPressMethod.invoke(pt); }

    public boolean cancelScheduledLongPress(Object pt) throws IllegalAccessException {
        if (pt == null) return false;
        Field f = longPressFutureField;
        if (f == null) synchronized (this) { if ((f = longPressFutureField) == null) longPressFutureField = f = checkedField(pt.getClass(), "A", Future.class, true); }
        return f.get(pt) instanceof Future<?> fut && fut.cancel(false);
    }

    public String extractEventActionTypeName(Object ev) throws IllegalAccessException { return extractActionTypeName(ev == null ? null : eventActionTypeField.get(ev)); }
    public Object extractEventMetadata(Object ev) throws IllegalAccessException { return ev == null ? null : eventMetadataField.get(ev); }
    public int extractSelectedEventCode(Object ev) throws IllegalAccessException { Object e = firstEventEntry(ev); return e == null ? 0 : entryKeycodeField.getInt(e); }
    public String extractActionTypeName(Object t) { return t instanceof Enum<?> e ? e.name() : null; }
    public int extractEntryCode(Object e) throws IllegalAccessException { return e == null ? 0 : entryKeycodeField.getInt(e); }
    public Object extractEntryPayload(Object e) throws IllegalAccessException { return e == null ? null : entryPayloadField.get(e); }
    public Object extractSelectedEventPayload(Object ev) throws IllegalAccessException { Object e = firstEventEntry(ev); return e == null ? null : entryPayloadField.get(e); }

    public int extractEventSubtype(Object ev) throws IllegalAccessException {
        if (ev == null) return 0;
        Field f = eventSubtypeField;
        if (f == null) synchronized (this) { if ((f = eventSubtypeField) == null) eventSubtypeField = f = checkedField(ev.getClass(), "w", int.class, false); }
        return f.getInt(ev);
    }

    public boolean dispatchNativeKeyEvent(InputMethodService svc, int keyCode) throws Throwable {
        if (svc == null || keyCode == 0 || eventFactoryMethod == null || entryConstructor == null || inputEventMethod == null) return false;
        Object entry = entryConstructor.newInstance(keyCode, null, null, Integer.MAX_VALUE);
        Object event = entry == null ? null : eventFactoryMethod.invoke(null, entry);
        return event != null && Boolean.TRUE.equals(inputEventMethod.invoke(svc, event));
    }

    private Object firstEventEntry(Object ev) throws IllegalAccessException {
        return ev != null && eventEntriesField.get(ev) instanceof Object[] arr && arr.length > 0 ? arr[0] : null;
    }

    private static Field checkedField(Class<?> owner, String name, Class<?> expected, boolean assignable) throws IllegalAccessException {
        Field f = GboardReflect.findField(owner, name);
        if (f == null || (assignable ? !expected.isAssignableFrom(f.getType()) : f.getType() != expected)) throw new IllegalAccessException("18.5.4 field mismatch: " + owner.getName() + "." + name);
        return f;
    }

    private int firstEntryCode(Object act) throws IllegalAccessException { Object[] e = extractEntries(act); return e.length == 0 || e[0] == null ? 0 : entryKeycodeField.getInt(e[0]); }
    private Object firstEntryPayload(Object act) throws IllegalAccessException { Object[] e = extractEntries(act); return e.length == 0 || e[0] == null ? null : entryPayloadField.get(e[0]); }
    private Object findExactAction(Object md, Object type) throws Throwable { return md == null || type == null ? null : exactActionLookupMethod.invoke(md, type); }
    private Object[] extractEntries(Object act) throws IllegalAccessException { return act != null && actionEntriesField.get(act) instanceof List<?> l ? l.toArray() : new Object[0]; }
    private static Class<?> reqClass(ClassLoader cl, String n) throws ClassNotFoundException { Class<?> c = GboardReflect.classOrNull(n, cl); if (c == null) throw new ClassNotFoundException(n); return c; }
    private static Field reqField(Class<?> o, String n) throws NoSuchFieldException { Field f = GboardReflect.findField(o, n); if (f == null) throw new NoSuchFieldException(o.getName() + "." + n); return f; }
    private static Method reqMethod(Class<?> o, String n, Class<?>... p) throws NoSuchMethodException { Method m = GboardReflect.findMethod(o, n, p); if (m == null) throw new NoSuchMethodException(o.getName() + "." + n); return m; }
    private static Constructor<?> reqCtor(Class<?> o, Class<?>... p) throws NoSuchMethodException { Constructor<?> c = o.getDeclaredConstructor(p); c.setAccessible(true); return c; }
    @SuppressWarnings({"rawtypes", "unchecked"}) private static Object enumValue(Class<?> cls, String n) { return Enum.valueOf((Class<? extends Enum>) cls.asSubclass(Enum.class), n); }
}
