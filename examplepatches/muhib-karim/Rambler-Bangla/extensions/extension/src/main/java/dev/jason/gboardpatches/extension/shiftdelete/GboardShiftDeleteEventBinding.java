package dev.jason.gboardpatches.extension.shiftdelete;

import android.view.KeyEvent;
import java.lang.reflect.*;
import java.util.*;

public final class GboardShiftDeleteEventBinding {
    @FunctionalInterface public interface KeyMapper { int map(String action, int code); }
    @FunctionalInterface public interface SoftKeyObserver { boolean onSoftKey(String action, int code, Object payload); }

    private static final String SOFT_KEY_DEF = "com.google.android.libraries.inputmethod.metadata.SoftKeyDef";
    private static final List<String> ACTION_NAMES = Arrays.asList("DOWN", "UP", "PRESS");
    private static final int PROBE_CODE = 0x5a17, PROBE_FLAGS = 0x2b3c;
    public final Class<?> eventType;
    public final Field action, entries, metadata, hardwareEvent, code, intention, payload, flags;
    public final Method copy;
    private final Constructor<?> entryConstructor;
    private final Class<?> entryType;

    private GboardShiftDeleteEventBinding(Class<?> event) throws ReflectiveOperationException {
        eventType = event;
        action = unique(event, "action enum", event.getDeclaredFields(), true, f -> hasActionNames(f.getType()));
        entries = unique(event, "entry array", event.getDeclaredFields(), true,
                f -> f.getType().isArray() && entryConstructorOrNull(f.getType().getComponentType()) != null);
        entryType = entries.getType().getComponentType(); entryConstructor = entryConstructorOrNull(entryType);
        Class<?> intentionType = entryConstructor.getParameterTypes()[1];
        metadata = unique(event, "SoftKeyDef", event.getDeclaredFields(), true, f -> f.getType().getName().equals(SOFT_KEY_DEF));
        hardwareEvent = unique(event, "KeyEvent", event.getDeclaredFields(), true, f -> f.getType() == KeyEvent.class);
        intention = unique(entryType, "intention", entryType.getDeclaredFields(), true, f -> f.getType() == intentionType);
        payload = unique(entryType, "payload", entryType.getDeclaredFields(), true, f -> f.getType() == Object.class);
        Object probe = entryConstructor.newInstance(PROBE_CODE, null, null, PROBE_FLAGS);
        code = unique(entryType, "code", entryType.getDeclaredFields(), true, f -> f.getType() == int.class && f.getInt(probe) == PROBE_CODE);
        flags = unique(entryType, "flags", entryType.getDeclaredFields(), true, f -> f.getType() == int.class && f.getInt(probe) == PROBE_FLAGS);
        copy = unique(event, "static event copy", event.getDeclaredMethods(), false,
                m -> Modifier.isStatic(m.getModifiers()) && m.getReturnType() == event && Arrays.equals(m.getParameterTypes(), new Class<?>[] {event}));
    }

    public static GboardShiftDeleteEventBinding resolve(Class<?> eventType) throws ReflectiveOperationException { return new GboardShiftDeleteEventBinding(eventType); }
    public Class<?> eventType() { return eventType; }

    public Object remap(Object event, KeyMapper mapper) throws ReflectiveOperationException {
        Object entry = softEntry(event);
        if (entry == null || payload.get(entry) != null) return event;
        int orig = code.getInt(entry), mapped = mapper.map(((Enum<?>) action.get(event)).name(), orig);
        return mapped == orig ? event : replaceKeyCode(event, entry, mapped);
    }

    public Object observeSoftKey(Object event, SoftKeyObserver observer) throws ReflectiveOperationException {
        Object entry = observer == null ? null : softEntry(event);
        return entry != null && observer.onSoftKey(((Enum<?>) action.get(event)).name(), code.getInt(entry), payload.get(entry))
                ? replaceKeyCode(event, entry, KeyEvent.KEYCODE_UNKNOWN) : event;
    }

    private Object softEntry(Object event) throws ReflectiveOperationException {
        if (event == null || event.getClass() != eventType || hardwareEvent.get(event) != null
                || metadata.get(event) == null || !(action.get(event) instanceof Enum<?>)) return null;
        Object data = entries.get(event);
        return data != null && Array.getLength(data) == 1 ? Array.get(data, 0) : null;
    }

    private Object replaceKeyCode(Object event, Object entry, int mapped) throws ReflectiveOperationException {
        Object replacement = entryConstructor.newInstance(mapped, intention.get(entry), null, flags.getInt(entry));
        Object result = copy.invoke(null, event), array = Array.newInstance(entryType, 1);
        Array.set(array, 0, replacement); entries.set(result, array); return result;
    }

    private static boolean hasActionNames(Class<?> type) {
        if (!type.isEnum()) return false;
        Set<String> names = new HashSet<>(); for (Object c : type.getEnumConstants()) names.add(((Enum<?>) c).name());
        return names.containsAll(ACTION_NAMES);
    }

    private static Constructor<?> entryConstructorOrNull(Class<?> type) {
        Constructor<?> found = null;
        for (Constructor<?> c : type.getDeclaredConstructors()) {
            Class<?>[] p = c.getParameterTypes();
            if (p.length == 4 && p[0] == int.class && p[1].isEnum() && p[2] == Object.class && p[3] == int.class) {
                if (found != null) return null; found = c;
            }
        }
        if (found != null) found.setAccessible(true); return found;
    }

    private interface Shape<T> { boolean matches(T member) throws ReflectiveOperationException; }

    private static <M extends AccessibleObject & Member> M unique(
            Class<?> owner, String role, M[] members, boolean field, Shape<M> shape) throws ReflectiveOperationException {
        M found = null;
        for (M m : members) {
            if (field) { if (Modifier.isStatic(m.getModifiers())) continue; m.setAccessible(true); }
            if (!shape.matches(m)) continue;
            if (found != null) {
                String msg = "Shift delete " + role + " is ambiguous in " + owner.getName() + (field ? ": " + found.getName() + ", " + m.getName() : "");
                throw field ? new NoSuchFieldException(msg) : new NoSuchMethodException(msg);
            }
            found = m;
        }
        if (found == null) { String msg = "Shift delete " + role + " missing in " + owner.getName(); throw field ? new NoSuchFieldException(msg) : new NoSuchMethodException(msg); }
        found.setAccessible(true); return found;
    }
}
