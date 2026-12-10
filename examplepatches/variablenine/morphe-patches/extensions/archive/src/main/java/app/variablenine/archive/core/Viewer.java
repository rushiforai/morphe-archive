package app.variablenine.archive.core;

import java.lang.ref.WeakReference;
import java.lang.reflect.Method;

/**
 * Knows whether the app shows mature content to the person who is using it.
 *
 * <p>What this patch adds to a list has to keep to that, or the patch would be the way
 * round it: round the person's own choice, and round any other patch that switches
 * mature content off for good.</p>
 *
 * <p>So the app is asked, with one method of the object that keeps the settings of the
 * account. In the app this was written against, that method returns the account's own
 * switch for mature content, and while somebody browses anonymously, the switch that
 * the app stores for that. The patch finds the object's class and the method while
 * patching, and has the object report here when it is made. Because it is the app's
 * own method that answers, a patch that changes its answer is followed without
 * knowing about it.</p>
 *
 * <p>It is the switch, and no more than that. Reddit also keeps mature content from
 * people for other reasons: their age, an age they have not shown, the law of a
 * country. Nothing that was read in the app says that this method knows of those.
 * That is why Reddit itself is asked about every post before anything mature is
 * added, and why nothing mature is added without its answer: see {@code Profile}.</p>
 *
 * <p>Where the app cannot be asked, the answer is no.</p>
 */
public final class Viewer {

    /** Where the answer comes from. */
    public interface Setting {
        /** @throws Exception if there is nobody to ask */
        boolean mature() throws Exception;
    }

    private static final Setting APPS = new Setting() {
        @Override
        public boolean mature() throws Exception {
            return asked();
        }
    };

    /** Tests put their own in. */
    static volatile Setting setting = APPS;

    /**
     * The app's keeper of settings. Held loosely: it is the app's to throw away, when
     * somebody signs out for one, and the one made after it reports here in its turn.
     */
    private static volatile WeakReference<Object> keeper;
    /** The name of its method that says whether mature content is shown. */
    private static volatile String method;

    private Viewer() {
    }

    /**
     * Called by the patched app, from the end of the constructor of its keeper of
     * settings, on whatever thread that is made on. So it does nothing but remember.
     *
     * @param object the keeper that was just made
     * @param name   the name of its method without parameters that returns whether
     *               mature content is shown, as the patch found it in this app
     */
    public static void keeper(Object object, String name) {
        try {
            if (object == null || name == null || name.isEmpty()) return;
            method = name;
            keeper = new WeakReference<>(object);
        } catch (Throwable ignored) {
            // The app gets its object either way.
        }
    }

    /** @return whether the app shows mature content to the person using it. False if that cannot be told. */
    public static boolean mature() {
        try {
            return setting.mature();
        } catch (Throwable t) {
            Log.w("mature setting not read", t);
            return false;
        }
    }

    private static boolean asked() throws Exception {
        WeakReference<Object> held = keeper;
        String name = method;
        Object object = held == null ? null : held.get();
        if (object == null || name == null) throw new IllegalStateException("no settings");
        Object answer = find(object.getClass(), name).invoke(object);
        if (!(answer instanceof Boolean)) throw new IllegalStateException("no answer");
        return (Boolean) answer;
    }

    /** The method, in the class the object is of or in one that class is built on. */
    private static Method find(Class<?> type, String name) throws NoSuchMethodException {
        for (Class<?> c = type; c != null; c = c.getSuperclass()) {
            try {
                Method found = c.getDeclaredMethod(name);
                if (found.getReturnType() != boolean.class) continue;
                found.setAccessible(true);
                return found;
            } catch (NoSuchMethodException e) {
                // Not in this one.
            }
        }
        throw new NoSuchMethodException();
    }

    /** For tests: whether the app's keeper is still there to be asked. */
    static boolean held() {
        WeakReference<Object> held = keeper;
        return held != null && held.get() != null;
    }

    /** For tests: forgets the app's keeper, and asks the app again. */
    static void reset() {
        keeper = null;
        method = null;
        setting = APPS;
    }
}
