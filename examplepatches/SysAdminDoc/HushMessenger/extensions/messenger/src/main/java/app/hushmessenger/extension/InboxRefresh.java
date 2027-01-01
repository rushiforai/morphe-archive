package app.hushmessenger.extension;

import android.os.Handler;
import android.os.Looper;
import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * After a cold start Messenger's first subscription to the chat list can stay silent, so the supplier's listed count
 * stays 0 and the list keeps its load-more footer under the chats. While Hide People You May Know is in effect, each
 * supplier gets at most {@link #CHECKS_MS}.length more subscribe calls, and only while its count is still 0.
 */
public final class InboxRefresh {
    static final String KEY = "people";
    /**
     * When each check runs, counted from the supplier's first items read. Stock reruns the same subscribe on every chat
     * list change, so a spare one while nothing has arrived costs one query: the early checks keep the footer short
     * (#30 still saw about 5 seconds with a single check at 2.5 s), the later ones catch a mailbox that is slow to open.
     */
    static final long[] CHECKS_MS = {600L, 1_500L, 3_500L, 8_000L};
    /** Suppliers already scheduled. Messenger keeps a handful, so a list with identity checks is enough. */
    static final List<WeakReference<Object>> tracked = new ArrayList<>();

    private InboxRefresh() {}

    /** The patched items read calls this first, with its supplier. */
    public static void onInboxItems(Object supplier) {
        refresh(supplier, HostScreens.inboxRefreshRoute());
    }

    static void refresh(Object supplier, String route) {
        try {
            // The extension alone, or a patch that didn't prove the route, leaves the chat list stock.
            if (supplier == null || route == null || route.isEmpty() || !Settings.wouldUse(KEY) || !firstSight(supplier)) return;
            Route target = Route.of(route, supplier.getClass());
            WeakReference<Object> reference = new WeakReference<>(supplier);
            new Handler(Looper.getMainLooper()).postDelayed(() -> check(reference, target, 0), CHECKS_MS[0]);
        } catch (Throwable error) {
            Settings.hookFailedPrivately(KEY, "Can't schedule the chat list refresh", error);
        }
    }

    private static synchronized boolean firstSight(Object supplier) {
        for (Iterator<WeakReference<Object>> it = tracked.iterator(); it.hasNext(); ) {
            Object known = it.next().get();
            if (known == null) it.remove();
            else if (known == supplier) return false;
        }
        tracked.add(new WeakReference<>(supplier));
        return true;
    }

    /** Runs on the main thread. A count above 0 means rows arrived, so Messenger is left alone from then on. */
    static void check(WeakReference<Object> reference, Route route, int index) {
        try {
            Object supplier = reference.get();
            if (supplier == null || route.listed(supplier) != 0 || !Settings.enabled(KEY)) return;
            route.subscribe(supplier);
            int next = index + 1;
            if (next < CHECKS_MS.length) {
                new Handler(Looper.getMainLooper()).postDelayed(
                    () -> check(reference, route, next), CHECKS_MS[next] - CHECKS_MS[index]);
            }
        } catch (Throwable error) {
            Settings.hookFailedPrivately(KEY, "Can't refresh the chat list", error);
        }
    }

    /** The callback 589's subscribe call takes between the supplier and the flag. */
    static final String DONE = "kotlin.jvm.functions.Function0";

    /**
     * The patch's proof, "Lowner;->subscribe(Lowner;Z)V|Lowner;->count:I", bound to the supplier's own class. The flag is
     * true, as in stock's own retries of the same subscribe call. 589's call also takes a Function0 before the flag, which
     * stock's retries leave null, and so does the extension. A third part, "Lowner;->more()V", is the supplier's own
     * load-more call (#454), when the patch proved it.
     */
    static final class Route {
        private final Method subscribe;
        private final Field listed;
        private final boolean withDone;
        private final Method more;

        private Route(Method subscribe, Field listed, boolean withDone, Method more) {
            this.subscribe = subscribe;
            this.listed = listed;
            this.withDone = withDone;
            this.more = more;
        }

        static Route of(String route, Class<?> owner) throws ReflectiveOperationException {
            String type = "L" + owner.getName().replace('.', '/') + ";";
            String[] parts = route.split("\\|", -1);
            String plain = "(" + type + "Z)V";
            String done = "(" + type + "L" + DONE.replace('.', '/') + ";Z)V";
            String call = parts[0].endsWith(plain) ? plain : parts[0].endsWith(done) ? done : null;
            if ((parts.length != 2 && parts.length != 3) || call == null || !parts[0].startsWith(type + "->")
                    || !parts[1].startsWith(type + "->") || !parts[1].endsWith(":I")
                    || (parts.length == 3 && (!parts[2].startsWith(type + "->") || !parts[2].endsWith("()V")))) {
                throw new IllegalStateException("The chat list route doesn't name this supplier");
            }
            Method more = null;
            if (parts.length == 3) {
                more = owner.getDeclaredMethod(parts[2].substring(type.length() + 2, parts[2].length() - 3));
                if (Modifier.isStatic(more.getModifiers()) || more.getReturnType() != void.class) {
                    throw new IllegalStateException("The chat list route has the wrong shape");
                }
                more.setAccessible(true);
            }
            String name = parts[0].substring(type.length() + 2, parts[0].length() - call.length());
            String count = parts[1].substring(type.length() + 2, parts[1].length() - 2);
            boolean withDone = call.equals(done);
            Method subscribe = withDone
                ? owner.getDeclaredMethod(name, owner, Class.forName(DONE, false, owner.getClassLoader()), boolean.class)
                : owner.getDeclaredMethod(name, owner, boolean.class);
            Field listed = owner.getDeclaredField(count);
            if (!Modifier.isStatic(subscribe.getModifiers()) || subscribe.getReturnType() != void.class
                    || Modifier.isStatic(listed.getModifiers()) || listed.getType() != int.class) {
                throw new IllegalStateException("The chat list route has the wrong shape");
            }
            subscribe.setAccessible(true);
            listed.setAccessible(true);
            return new Route(subscribe, listed, withDone, more);
        }

        int listed(Object supplier) throws IllegalAccessException {
            return listed.getInt(supplier);
        }

        /** Asks the supplier for its next page of chats, as its own footer does. False when the patch proved no such call. */
        boolean more(Object supplier) throws Throwable {
            if (more == null) return false;
            try {
                more.invoke(supplier);
                return true;
            } catch (InvocationTargetException error) {
                throw error.getCause() != null ? error.getCause() : error;
            }
        }

        void subscribe(Object supplier) throws Throwable {
            try {
                if (withDone) subscribe.invoke(null, supplier, null, true);
                else subscribe.invoke(null, supplier, true);
            } catch (InvocationTargetException error) {
                throw error.getCause() != null ? error.getCause() : error;
            }
        }
    }
}
