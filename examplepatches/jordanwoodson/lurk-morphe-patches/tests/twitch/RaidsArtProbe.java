import android.content.Context;
import android.content.ContextWrapper;
import android.content.SharedPreferences;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Proxy;

/**
 * Stop raid redirects on ART, with the real raid code of Twitch's two native theatres. Twitch joins a viewer to a raid
 * as soon as it is announced and takes along whoever is still joined at the end; raids come from Twitch's servers and
 * only signed-in viewers can join one, so an emulator can't show it. With the switch off a raid's announcement joins
 * the viewer, with it on it doesn't, and the vertical theatre no longer starts out as joined.
 * Usage: ProbeRunner RaidsArtProbe <patched.apk>; bin/test-twitch-raids runs it.
 */
public final class RaidsArtProbe {
    private static boolean on;
    private static SharedPreferences preferences;

    private static void check(boolean value, String message) {
        if (!value) throw new AssertionError(message);
    }

    private static void settings() throws Exception {
        preferences = (SharedPreferences) Proxy.newProxyInstance(
            SharedPreferences.class.getClassLoader(), new Class<?>[]{SharedPreferences.class},
            (proxy, method, values) -> {
                if (method.getName().equals("getBoolean")) return "stay_on_raid".equals(values[0]) ? on : values[1];
                if (method.getName().equals("getString")) return values[1];
                if (method.getName().equals("contains")) return "stay_on_raid".equals(values[0]);
                throw new UnsupportedOperationException(method.getName());
            });
        Context context = new ContextWrapper(null) {
            @Override public Context getApplicationContext() { return this; }
            @Override public SharedPreferences getSharedPreferences(String name, int mode) { return preferences; }
        };
        Field field = Class.forName("io.github.jordanwoodson.extension.shared.settings.Settings").getDeclaredField("context");
        field.setAccessible(true);
        field.set(null, context);
    }

    private static Object raid() throws Exception {
        Class<?> type = Class.forName("tv.twitch.android.shared.raids.pubsub.RaidEventInfo");
        Constructor<?> constructor = type.getConstructors()[0];
        Object[] values = new Object[constructor.getParameterCount()];
        int id = 1;
        for (int i = 0; i < values.length; i++) {
            Class<?> wanted = constructor.getParameterTypes()[i];
            if (wanted == int.class) values[i] = 1;
            else if (wanted == String.class) values[i] = "raid" + i;
            else values[i] = wanted.getConstructor(String.class).newInstance(String.valueOf(id++));
        }
        return constructor.newInstance(values);
    }

    /** The field of {@code owner} that says whether the viewer has joined: an enum with NOT_JOINED. */
    private static Field state(Class<?> owner) {
        for (Field field : owner.getDeclaredFields()) {
            if (!Modifier.isStatic(field.getModifiers()) && field.getType().isEnum()
                    && ProbeLocators.enumNames(field.getType()).contains("NOT_JOINED")) {
                field.setAccessible(true);
                return field;
            }
        }
        throw new AssertionError(owner.getName() + " has no joined state");
    }

    private static Object constant(Class<?> type, String name) {
        for (Object value : type.getEnumConstants()) if (((Enum<?>) value).name().equals(name)) return value;
        throw new AssertionError(name);
    }

    /** Gives {@code presenter} an account store with nobody in it, so the raid isn't the viewer's own. */
    private static void account(Object presenter) throws Exception {
        Class<?> tuid = Class.forName("tv.twitch.android.models.Tuid");
        for (Field field : presenter.getClass().getDeclaredFields()) {
            boolean namesViewer = false;
            for (Method method : field.getType().getDeclaredMethods()) {
                namesViewer |= method.getParameterCount() == 0 && method.getReturnType() == tuid;
            }
            if (!namesViewer || Modifier.isAbstract(field.getType().getModifiers())) continue;
            Object account = ProbeLocators.allocate(field.getType());
            field.setAccessible(true);
            field.set(presenter, account);
            // The account's preferences, behind a lazy value each: Twitch's store, then Android's.
            for (Method method : field.getType().getDeclaredMethods()) {
                if (method.getParameterCount() != 0 || method.getReturnType().isPrimitive()) continue;
                Field delegate;
                try { delegate = method.getReturnType().getDeclaredField("preferences$delegate"); } catch (NoSuchFieldException e) { continue; }
                Object store = ProbeLocators.allocate(method.getReturnType());
                delegate.setAccessible(true);
                delegate.set(store, lazy(preferences, delegate.getType()));
                for (Field holder : field.getType().getDeclaredFields()) {
                    if (!delegate.getType().isAssignableFrom(holder.getType())) continue;
                    holder.setAccessible(true);
                    holder.set(account, lazy(store, holder.getType()));
                }
                return;
            }
        }
        throw new AssertionError("no account store in " + presenter.getClass().getName());
    }

    /** A kotlin.Lazy of {@code type} that already has its value. */
    private static Object lazy(Object value, Class<?> type) throws Exception {
        if (type.isInterface()) {
            return Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[]{type}, (proxy, method, values) -> value);
        }
        Object lazy = ProbeLocators.allocate(type);
        for (Field field : type.getDeclaredFields()) {
            if (field.getType() == Object.class && Modifier.isVolatile(field.getModifiers())) {
                field.setAccessible(true);
                field.set(lazy, value);
            }
        }
        return lazy;
    }

    /** Announces a raid to the classic theatre's presenter, and says whether it then joined. */
    private static boolean classicJoins() throws Exception {
        Class<?> type = ProbeLocators.typeClass("twitch.match.raid_automatic_join");
        Object presenter = ProbeLocators.allocate(type);
        Field state = state(type);
        state.set(presenter, constant(state.getType(), "NOT_JOINED"));
        Object raid = raid();
        Field announced = ProbeLocators.fieldOfType(type, raid.getClass());
        announced.setAccessible(true);
        announced.set(presenter, raid);
        account(presenter);
        Method join = type.getDeclaredMethod(ProbeLocators.method("twitch.match.raid_automatic_join"));
        // What the presenter asks (who is signed in, whether the player is minimized) says nothing here, which is a
        // viewer with the player open. The request itself fails without a network client, after the state changed.
        try {
            ProbeLocators.fillDependencies(presenter, () -> join.invoke(presenter));
        } catch (InvocationTargetException | IllegalStateException e) {
            check(!state.get(presenter).toString().equals("NOT_JOINED"), "the presenter failed before it joined: " + e + " " + e.getCause());
        }
        return !state.get(presenter).toString().equals("NOT_JOINED");
    }

    /** The vertical theatre's model as its constructor leaves it: whether it counts as joined before any raid. */
    private static Object model(Class<?> type) throws Exception {
        Constructor<?> constructor = type.getDeclaredConstructors()[0];
        Object[] values = new Object[constructor.getParameterCount()];
        for (int i = 0; i < values.length; i++) {
            Class<?> wanted = constructor.getParameterTypes()[i];
            values[i] = wanted.isInterface() || Modifier.isAbstract(wanted.getModifiers()) ? null : ProbeLocators.allocate(wanted);
        }
        return constructor.newInstance(values);
    }

    /** The model's current state object: the value of its one flow whose value has a joined state. */
    private static Object current(Object model) throws Exception {
        for (Field field : model.getClass().getDeclaredFields()) {
            if (Modifier.isStatic(field.getModifiers())) continue;
            field.setAccessible(true);
            Object flow = field.get(model);
            if (flow == null) continue;
            Method get;
            try { get = flow.getClass().getMethod("getValue"); } catch (NoSuchMethodException e) { continue; }
            get.setAccessible(true);
            Object value = get.invoke(flow);
            if (value != null && value.toString().contains("hasAttemptedAutoJoin=")) return value;
        }
        throw new AssertionError("no raid state in " + model.getClass().getName());
    }

    private static void vertical(boolean stays) throws Exception {
        Class<?> type = ProbeLocators.typeClass("twitch.match.vertical_raid_automatic_join");
        Object model = model(type);
        Object before = current(model);
        check(state(before.getClass()).get(before).toString().equals(stays ? "NOT_JOINED" : "JOINED"),
                "the vertical theatre starts as " + before);
        Object raid = raid();
        Method join = type.getDeclaredMethod(ProbeLocators.method("twitch.match.vertical_raid_automatic_join"), raid.getClass());
        try {
            join.invoke(model, raid);
        } catch (InvocationTargetException e) {
            // Twitch marks the attempt, then starts it on the main thread, which this process doesn't have.
            check(!stays, "the switch still starts a join: " + e.getCause());
        }
        check(current(model).toString().contains("hasAttemptedAutoJoin=" + !stays), "after the announcement: " + current(model));
    }

    public static void main(String[] args) throws Exception {
        ProbeLocators.load(args[0]);
        if (!ProbeLocators.has("twitch.match.raid_automatic_join")) {
            System.out.println("SKIP: Stop raid redirects (not in this APK)");
            return;
        }
        settings();
        for (boolean stays : new boolean[]{false, true}) {
            on = stays;
            check(classicJoins() == !stays, "the classic theatre " + (stays ? "still joins" : "no longer joins") + " an announced raid");
            vertical(stays);
        }
        System.out.println("PASS: Stop raid redirects: the classic and the vertical theatre join a raid by themselves only with the switch off");
    }
}
