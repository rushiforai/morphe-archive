package tw.maps;

import android.content.Context;
import android.util.Log;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BooleanSupplier;

/**
 * Routes for a motorcycle over 250 cc, which Google has no mode for: a two-wheeler request goes out as
 * a car request that avoids highways, and its answer is labelled two-wheeler again. Maps itself never
 * sees the car mode, so the tab, the navigation session and Android Auto keep treating the trip as a
 * two-wheeler one, and what it stores or asks again later is still the rider's own request.
 *
 * Only an online request that asks for the two-wheeler mode alone is changed. A search on the
 * directions screen asks for every tab at once, where avoiding highways would change the car routes
 * too, so that one goes out as it is and its two-wheeler trips are marked as summaries: Maps then
 * asks for those alone as soon as they are opened, and that request is changed.
 *
 * With an ordinary motorcycle, an unknown setting or any failure, requests stay as they were. Maps'
 * obfuscated classes are reached by reflection; the names are for 26.49.01.1032234246 and
 * LargeMotorcycleRouting.kt checks them while patching.
 */
public final class MotorcycleRoute {
    private static final String TAG = "PamogugRoute";
    private static final int DRIVE = 0, MIXED = 6, TWO_WHEELER = 9;
    /** cjts.d: only the requested mode, instead of one list of trips per tab. */
    private static final int STRICT = 3;
    private static final int SUMMARY = 1;
    private static final int UPDATE_TOKEN = 1 << 21, REROUTE_TOKEN = 1 << 22;
    private static final int SENT_LIMIT = 32, TOKEN_LIMIT = 512;

    static BooleanSupplier large = () -> ManagerSettings.largeMotorcycle(application());

    /** Requests changed lately: {the app's own, the one sent}. */
    private static final ArrayDeque<Object[]> sent = new ArrayDeque<>();
    /** Tokens of trips that were calculated as car trips; the only ones a changed request may quote. */
    private static final Set<Object> tokens = new LinkedHashSet<>();
    private static final Map<Class<?>, Method[]> resets = new ConcurrentHashMap<>();

    private MotorcycleRoute() {}

    /** The request to send for [request] (cqzl): itself, or its changed copy. */
    public static Object request(Object request) {
        try {
            forget(request);
            if (mode(request) != TWO_WHEELER || !strict(request) || !large.getAsBoolean()) return request;
            Object changed = avoidingHighways(request);
            remember(request, changed);
            Log.i(TAG, "two-wheeler request sent as car, avoiding highways");
            return changed;
        } catch (Throwable e) {
            Log.w(TAG, "request left as it was", e);
            return request;
        }
    }

    /** The same for the streaming service, whose envelope (ceso) holds the request. */
    public static Object envelope(Object envelope) {
        try {
            if (number(envelope, "c") != 5) return envelope;
            Object request = get(envelope, "d"), changed = request(request);
            return changed == request ? envelope : edit(envelope, it -> set(it, "d", changed));
        } catch (Throwable e) {
            Log.w(TAG, "streaming request left as it was", e);
            return envelope;
        }
    }

    /** A call that failed; only its request is given back. */
    public static void failed(Object call) {
        response(call, null);
    }

    /** An answer (cqzm, or null when it failed) before Maps reads it. [call] (azyn) holds the request. */
    public static void response(Object call, Object response) {
        try {
            Object request = get(call, "a"), original = original(request);
            if (original != null) {
                set(call, "a", original);
                if (response != null) asTwoWheeler(response);
            } else if (response != null && severalModes(request) && large.getAsBoolean()) {
                asSummaries(response);
            }
        } catch (Throwable e) {
            Log.w(TAG, "answer left as it was", e);
        }
    }

    /** A part of a streamed answer. [request] is Maps' own; [result] (yho) holds the answer. */
    public static void streamed(Object request, Object result) {
        try {
            if (request == null) return;
            if (wasSent(request)) asTwoWheeler(get(result, "a"));
            else if (severalModes(request) && large.getAsBoolean()) asSummaries(get(result, "a"));
        } catch (Throwable e) {
            Log.w(TAG, "streamed answer left as it was", e);
        }
    }

    /** Directions the server sent along with a link or a place search ([result] is a yho or null). */
    public static void delivered(Object result) {
        try {
            if (result != null && large.getAsBoolean()) asSummaries(get(result, "a"));
        } catch (Throwable e) {
            Log.w(TAG, "delivered directions left as they were", e);
        }
    }

    // Requests: cqzl.c (cqzd) .i (cqzi) { .f (cjts) { .c mode, .d filtering }, .h (cjnz) .c avoid highways }.

    private static Object options(Object request) throws ReflectiveOperationException {
        Object directions = request == null ? null : get(request, "c");
        return directions == null ? null : get(directions, "i");
    }

    private static int mode(Object request) throws ReflectiveOperationException {
        Object options = options(request), travel = options == null ? null : get(options, "f");
        return travel == null ? MIXED : number(travel, "c");
    }

    private static boolean strict(Object request) throws ReflectiveOperationException {
        return number(get(options(request), "f"), "d") == STRICT;
    }

    private static boolean severalModes(Object request) throws ReflectiveOperationException {
        int mode = mode(request);
        return mode == MIXED || mode == TWO_WHEELER && !strict(request);
    }

    private static Object avoidingHighways(Object request) throws ReflectiveOperationException {
        Object directions = get(request, "c"), options = get(directions, "i");
        Object travel = edit(get(options, "f"), it -> { set(it, "c", DRIVE); mark(it, 1); });
        Object avoid = edit(present(options, "h"), it -> { set(it, "c", true); mark(it, 1); });
        Object changedOptions = edit(options, it -> {
            set(it, "f", travel);
            set(it, "h", avoid);
            mark(it, 1 | 4);
            // A trip calculated for an ordinary motorcycle must not be continued as a car trip.
            dropToken(it, "x", 1 << 23);
            dropToken(it, "z", 1 << 25);
        });
        Object changedDirections = edit(directions, it -> { set(it, "i", changedOptions); mark(it, 4); });
        Object changed = edit(request, it -> { set(it, "c", changedDirections); mark(it, 1); });

        Object check = options(changed);
        if (mode(changed) != DRIVE || !Boolean.TRUE.equals(get(get(check, "h"), "c")) || mode(request) != TWO_WHEELER) {
            throw new IllegalStateException("the change did not hold");
        }
        return changed;
    }

    private static void dropToken(Object options, String field, int bit) throws ReflectiveOperationException {
        Object holder = get(options, field);
        if (holder == null) return;
        synchronized (sent) {
            if (tokens.contains(get(holder, "c"))) return;
        }
        set(options, field, null);
        set(options, "b", number(options, "b") & ~bit);
    }

    // Answers: cqzm.c (cqze) .c (cqzc) { .d mode, .e trips (cjty), .z navigation sessions (cjnf) }.

    /** Labels a car answer two-wheeler. Everything is collected first, so it is done completely or not at all. */
    private static void asTwoWheeler(Object response) throws ReflectiveOperationException {
        Object result = result(response);
        if (result == null) return;
        List<Change> changes = new ArrayList<>();
        List<Object> found = new ArrayList<>(), resized = new ArrayList<>();
        resized.add(response);
        resized.add(get(response, "c"));
        resized.add(result);
        if (number(result, "d") == DRIVE) changes.add(new Change(result, "d", TWO_WHEELER, 1));
        for (Object session : list(result, "z")) relabel(session, changes);
        for (Object trip : list(result, "e")) {
            Object summary = get(trip, "h");
            resized.add(trip);
            if (summary == null) {
                Object fresh = edit(present(trip, "h"), it -> { set(it, "c", TWO_WHEELER); mark(it, 1); });
                changes.add(new Change(trip, "h", fresh, 1 << 4));
            } else {
                relabel(summary, changes);
            }
            for (Object leg : list(trip, "i")) {
                relabel(get(leg, "c"), changes);
                resized.add(leg);
                for (Object group : list(leg, "e")) {
                    relabel(get(group, "d"), changes);
                    resized.add(group);
                    for (Object step : list(group, "e")) {
                        relabel(get(step, "d"), changes);
                        resized.add(step);
                    }
                }
            }
            int has = number(trip, "b");
            if ((has & UPDATE_TOKEN) != 0) found.add(get(trip, "y"));
            if ((has & REROUTE_TOKEN) != 0) found.add(get(trip, "z"));
        }
        apply(changes, resized);
        synchronized (sent) {
            tokens.addAll(found);
            for (Iterator<Object> i = tokens.iterator(); tokens.size() > TOKEN_LIMIT; ) { i.next(); i.remove(); }
        }
        RouteCheck.received(response);
    }

    private static void relabel(Object holder, List<Change> changes) throws ReflectiveOperationException {
        // A shared default instance stands for "not set" and must never change.
        if (holder == null || holder == getStatic(holder.getClass(), "a")) return;
        if (number(holder, "c") == DRIVE) changes.add(new Change(holder, "c", TWO_WHEELER, 1));
    }

    /**
     * Marks two-wheeler trips as lacking the details to navigate, so Maps asks for them again. Maps can
     * only do that for a trip with an update token; without one the trip stays as it came.
     */
    private static void asSummaries(Object response) throws ReflectiveOperationException {
        Object result = result(response);
        if (result == null) return;
        List<Change> changes = new ArrayList<>();
        for (Object trip : list(result, "e")) {
            Object summary = get(trip, "h");
            if (summary == null || number(summary, "c") != TWO_WHEELER || number(trip, "f") == SUMMARY
                    || (number(trip, "b") & UPDATE_TOKEN) == 0) continue;
            synchronized (sent) {
                if (tokens.contains(get(trip, "y"))) continue;
            }
            changes.add(new Change(trip, "f", SUMMARY, 1 << 2));
        }
        apply(changes, new ArrayList<>());
        if (!changes.isEmpty()) Log.i(TAG, changes.size() + " ordinary two-wheeler trips will be asked for again");
    }

    private static Object result(Object response) throws ReflectiveOperationException {
        Object holder = response == null ? null : get(response, "c");
        return holder == null ? null : get(holder, "c");
    }

    /** [around] are the messages that contain changed ones. */
    private static void apply(List<Change> changes, List<Object> around) throws ReflectiveOperationException {
        for (Object message : around) forgetSize(message);
        for (Change change : changes) forgetSize(change.message);
        for (Change change : changes) change.apply();
    }

    private static final class Change {
        final Object message, value;
        final String field;
        final int bit;

        Change(Object message, String field, Object value, int bit) {
            this.message = message;
            this.field = field;
            this.value = value;
            this.bit = bit;
        }

        void apply() throws ReflectiveOperationException {
            set(message, field, value);
            mark(message, bit);
        }
    }

    // The requests changed lately, compared by identity.

    private static void remember(Object original, Object changed) {
        synchronized (sent) {
            sent.addLast(new Object[] {original, changed});
            if (sent.size() > SENT_LIMIT) sent.removeFirst();
        }
    }

    private static void forget(Object original) {
        synchronized (sent) {
            sent.removeIf(pair -> pair[0] == original);
        }
    }

    private static Object original(Object changed) {
        synchronized (sent) {
            for (Object[] pair : sent) if (pair[1] == changed) return pair[0];
        }
        return null;
    }

    private static boolean wasSent(Object original) {
        synchronized (sent) {
            for (Object[] pair : sent) if (pair[0] == original) return true;
        }
        return false;
    }

    // Protobuf lite messages.

    private interface Edit {
        void apply(Object message) throws ReflectiveOperationException;
    }

    /** A changed copy of an immutable message. */
    private static Object edit(Object message, Edit edit) throws ReflectiveOperationException {
        Object builder = call(message, "toBuilder");
        call(builder, "copyOnWrite");
        Object instance = get(builder, "instance");
        if (instance == message) throw new IllegalStateException("the builder did not copy");
        edit.apply(instance);
        return call(builder, "build");
    }

    /** The message in [field], or its type's empty one. */
    private static Object present(Object message, String field) throws ReflectiveOperationException {
        Object value = get(message, field);
        return value != null ? value : getStatic(message.getClass().getField(field).getType(), "a");
    }

    private static Object call(Object target, String name) throws ReflectiveOperationException {
        Method method = target.getClass().getMethod(name);
        method.setAccessible(true);
        return method.invoke(target);
    }

    private static Object getStatic(Class<?> type, String name) throws ReflectiveOperationException {
        Field field = type.getField(name);
        field.setAccessible(true);
        return field.get(null);
    }

    private static Object get(Object message, String name) throws ReflectiveOperationException {
        Field field = message.getClass().getField(name);
        field.setAccessible(true);
        return field.get(message);
    }

    private static int number(Object message, String name) throws ReflectiveOperationException {
        return (Integer) get(message, name);
    }

    private static List<?> list(Object message, String name) throws ReflectiveOperationException {
        return (List<?>) get(message, name);
    }

    private static void set(Object message, String name, Object value) throws ReflectiveOperationException {
        Field field = message.getClass().getField(name);
        field.setAccessible(true);
        field.set(message, value);
    }

    /** Sets has-bits; every message used here keeps them in b. */
    private static void mark(Object message, int bits) throws ReflectiveOperationException {
        set(message, "b", number(message, "b") | bits);
    }

    /** Drops the size and hash a message may have computed before it was changed, or storing it would fail. */
    private static void forgetSize(Object message) throws ReflectiveOperationException {
        Method[] methods = resets.get(message.getClass());
        if (methods == null) {
            methods = new Method[] {
                    inherited(message.getClass(), "clearMemoizedSerializedSize"),
                    inherited(message.getClass(), "clearMemoizedHashCode")};
            resets.put(message.getClass(), methods);
        }
        for (Method method : methods) method.invoke(message);
    }

    private static Method inherited(Class<?> type, String name) throws NoSuchMethodException {
        for (Class<?> c = type; c != null; c = c.getSuperclass()) {
            for (Method method : c.getDeclaredMethods()) {
                if (!method.getName().equals(name) || method.getParameterTypes().length != 0) continue;
                method.setAccessible(true);
                return method;
            }
        }
        throw new NoSuchMethodException(name);
    }

    private static Context application() {
        try {
            return (Context) Class.forName("android.app.ActivityThread").getMethod("currentApplication").invoke(null);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }
}
