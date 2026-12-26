package dev.jason.gboardpatches.extension.vietextras;

import android.inputmethodservice.InputMethodService;

import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;

import dev.jason.gboardpatches.extension.shiftdelete.GboardShiftDeleteEventBinding;

/**
 * Reads the key events that reach Gboard's keyboard service, and sends some of its own the same
 * way, so that Gboard's Telex engine treats them like keys the user has pressed.
 */
final class KeyEvents {
    static final String PRESS = "PRESS";
    static final String LONG_PRESS = "LONG_PRESS";

    private static GboardShiftDeleteEventBinding binding;
    private static List<Field> times;
    private static Method handler;
    /** Our own event is on its way through, so nothing here should look at it again. */
    private static boolean sending;

    private KeyEvents() {
    }

    static boolean isSending() {
        return sending;
    }

    private static GboardShiftDeleteEventBinding binding(Object event)
            throws ReflectiveOperationException {
        if (binding == null || binding.eventType() != event.getClass()) {
            binding = GboardShiftDeleteEventBinding.resolve(event.getClass());
            times = new ArrayList<>();
            for (Field field : event.getClass().getDeclaredFields()) {
                if (field.getType() != long.class || Modifier.isStatic(field.getModifiers())) {
                    continue;
                }
                field.setAccessible(true);
                times.add(field);
            }
            handler = null;
        }
        return binding;
    }

    /** "PRESS", "LONG_PRESS", "DOWN" and so on; empty if there is nothing to act on. */
    static String action(Object event) throws ReflectiveOperationException {
        Object action = binding(event).action.get(event);
        return action instanceof Enum ? ((Enum<?>) action).name() : "";
    }

    /** What is pressed: the only entry of the event, or null. */
    private static Object entry(Object event) throws ReflectiveOperationException {
        Object entries = binding(event).entries.get(event);
        return entries == null || Array.getLength(entries) != 1 ? null : Array.get(entries, 0);
    }

    static int code(Object event) throws ReflectiveOperationException {
        Object entry = entry(event);
        return entry == null ? 0 : binding(event).code.getInt(entry);
    }

    /** The SoftKeyDef of the key, or null. */
    static Object key(Object event) throws ReflectiveOperationException {
        return binding(event).metadata.get(event);
    }

    static Object payload(Object event) throws ReflectiveOperationException {
        Object entry = entry(event);
        return entry == null ? null : binding(event).payload.get(entry);
    }

    /** a-z or A-Z as typed on the letter keyboard, or 0. */
    static char letter(Object event) throws ReflectiveOperationException {
        GboardShiftDeleteEventBinding shape = binding(event);
        // Keys of a real keyboard come with more than letters: shift, control, repeats.
        if (shape.hardwareEvent.get(event) != null) return 0;
        Object payload = payload(event);
        if (payload instanceof CharSequence) return KeyLayoutReader.single((CharSequence) payload);
        if (payload != null) return 0;
        Object key = shape.metadata.get(event);
        return key == null ? 0 : KeyLayoutReader.letterOf(key);
    }

    /** Gboard uses its events again for others, so one to keep has to be a copy. */
    static Object copy(Object event) throws ReflectiveOperationException {
        return binding(event).copy.invoke(null, event);
    }

    /** Sends a kept event as if its key was pressed right after {@code now}. */
    static void repeat(InputMethodService service, Object kept, Object now)
            throws ReflectiveOperationException {
        Object event = copy(kept);
        if (now != null && now.getClass() == event.getClass()) {
            for (Field time : times) time.setLong(event, time.getLong(now));
        }
        send(service, event);
    }

    /** The same event as an ordinary tap. */
    @SuppressWarnings({"unchecked", "rawtypes"})
    static void sendAsPress(InputMethodService service, Object event)
            throws ReflectiveOperationException {
        Object press = copy(event);
        Field action = binding(event).action;
        action.set(press, Enum.valueOf((Class<? extends Enum>) action.getType(), PRESS));
        send(service, press);
    }

    private static void send(InputMethodService service, Object event)
            throws ReflectiveOperationException {
        if (handler == null || !handler.getDeclaringClass().isInstance(service)) {
            handler = handler(service.getClass(), event.getClass());
        }
        sending = true;
        try {
            handler.invoke(service, event);
        } catch (InvocationTargetException e) {
            // What goes wrong in Gboard with this event would have gone wrong with a tap as well.
            Diagnostics.error("key event", e.getCause() == null ? e : e.getCause());
        } finally {
            sending = false;
        }
    }

    private static Method handler(Class<?> service, Class<?> event) throws NoSuchMethodException {
        for (Class<?> c = service; c != null && c != InputMethodService.class;
                c = c.getSuperclass()) {
            try {
                Method method = c.getDeclaredMethod("ay", event);
                if (method.getReturnType() == boolean.class) {
                    method.setAccessible(true);
                    return method;
                }
            } catch (NoSuchMethodException ignored) {
                // It is in a class above.
            }
        }
        throw new NoSuchMethodException("key event handler");
    }
}
