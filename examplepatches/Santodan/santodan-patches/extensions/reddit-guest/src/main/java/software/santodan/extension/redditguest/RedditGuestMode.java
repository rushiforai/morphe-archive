package software.santodan.extension.redditguest;

import android.os.Handler;
import android.os.Looper;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.concurrent.atomic.AtomicBoolean;

/** Defers Reddit's native browse-logged-out callback until startup navigation is ready. */
@SuppressWarnings("unused")
public final class RedditGuestMode {
    private static final AtomicBoolean SCHEDULED = new AtomicBoolean();

    private RedditGuestMode() {}

    public static void schedule() {
        if (!SCHEDULED.compareAndSet(false, true)) return;
        new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
            @Override public void run() {
                try {
                    Class<?> eventType = Class.forName("com.reddit.session.mode.event.InternalSessionEvent");
                    // 2026.52.0 added a seamlessTransition argument, which identifies the obfuscated names to use.
                    Constructor<?> constructor = null;
                    for (Constructor<?> candidate : eventType.getDeclaredConstructors())
                        if (Arrays.equals(candidate.getParameterTypes(), new Class<?>[] { String.class, String.class,
                            boolean.class, boolean.class, String.class, boolean.class, boolean.class, int.class }))
                            constructor = candidate;
                    boolean current = constructor != null;
                    if (!current) constructor = eventType.getDeclaredConstructor(String.class, String.class,
                        boolean.class, boolean.class, String.class, boolean.class, int.class);
                    constructor.setAccessible(true);
                    Object event = current
                        ? constructor.newInstance("enter_incognito", null, false, false, null, false, false, 482)
                        : constructor.newInstance("enter_incognito", null, false, false, null, false, 482);

                    // Graph holder and field, lookup method, accessor class and field, manager getter, enter method.
                    String[] names = !resolved().isEmpty() ? resolved().split(",")
                        : current ? new String[] { "zbc", "a", "w", "tre0", "u0", "b5", "D" }
                        : new String[] { "dvb", "a", "p", "tkp", "i0", "g5", "x" };
                    Object graph = staticField(names[0], names[1]);
                    Object sessionAccessor = staticField(names[3], names[4]);
                    Method resolve = method(graph.getClass(), names[2], sessionAccessor, false);
                    resolve.setAccessible(true);
                    Object component = resolve.invoke(graph, sessionAccessor, false);
                    Method getSessionManager = method(component.getClass(), names[5]);
                    getSessionManager.setAccessible(true);
                    Object manager = getSessionManager.invoke(component);

                    Method enter = manager.getClass().getDeclaredMethod(names[6], eventType);
                    enter.setAccessible(true);
                    enter.invoke(manager, event);
                } catch (ReflectiveOperationException | RuntimeException ignored) {
                } finally {
                    SCHEDULED.set(false);
                }
            }
        }, 1000L);
    }

    private static Object staticField(String className, String fieldName) throws ReflectiveOperationException {
        Field field = Class.forName(className).getDeclaredField(fieldName);
        field.setAccessible(true);
        return field.get(null);
    }

    /** The any-version patch replaces this constant with the names it found in the APK. */
    static String resolved() { return ""; }

    private static Method method(Class<?> type, String name, Object... arguments) throws NoSuchMethodException {
        for (Method candidate : type.getMethods()) if (accepts(candidate, name, arguments)) return candidate;
        for (Method candidate : type.getDeclaredMethods()) if (accepts(candidate, name, arguments)) return candidate;
        throw new NoSuchMethodException(type.getName() + "." + name);
    }

    /** Obfuscated methods share names, so the argument types are compared too. */
    private static boolean accepts(Method method, String name, Object[] arguments) {
        Class<?>[] types = method.getParameterTypes();
        if (!method.getName().equals(name) || types.length != arguments.length) return false;
        for (int i = 0; i < types.length; i++)
            if (types[i] == boolean.class ? !(arguments[i] instanceof Boolean) : !types[i].isInstance(arguments[i])) return false;
        return true;
    }
}
