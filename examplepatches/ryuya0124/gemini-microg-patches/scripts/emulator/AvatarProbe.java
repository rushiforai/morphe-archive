import android.os.Looper;
import dalvik.system.DexClassLoader;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;

// Offline fixture for Google 17.82.19.ve. No actual account, identity, network or fragment transaction.
public final class AvatarProbe {
    private static ClassLoader loader;

    private static Class<?> type(String name) throws Exception {
        return loader.loadClass(name);
    }

    private static Object make(String name, Class<?>... parameters) throws Exception {
        Constructor<?> c = type(name).getDeclaredConstructor(parameters);
        c.setAccessible(true);
        return c.newInstance(new Object[parameters.length]);
    }

    private static Field field(Class<?> owner, String name) throws Exception {
        Field f = owner.getDeclaredField(name);
        f.setAccessible(true);
        return f;
    }

    @SuppressWarnings("unchecked")
    public static void main(String[] args) throws Exception {
        if (Looper.myLooper() == null) Looper.prepareMainLooper();
        loader = new DexClassLoader(args[0], args[1], null, AvatarProbe.class.getClassLoader());
        boolean fixed = "fixed".equals(args[2]);
        String base = "android.support.v4.app.Fragment";
        Class<?> fragment = type(base);
        Object parent = make(base);
        field(fragment, "mHost").set(parent, make("db", type("dc")));
        Object manager = field(fragment, "mChildFragmentManager").get(parent);
        Object store = field(type("ec"), "b").get(manager);
        List<Object> children = (List<Object>) field(type("el"), "a").get(store);
        String prefix = "ACCOUNT_AVATAR_FRAGMENT";
        Object[] avatars = { make("azof"), make("azof") };
        for (int i = 0; i < 2; i++) {
            field(fragment, "mTag").set(avatars[i], fixed ? prefix + (21 + i) : prefix);
            children.add(avatars[i]);
        }
        Class<?> id = type("com.google.apps.tiktok.account.AccountId");
        Method fromInt = id.getDeclaredMethod("b", int.class);
        fromInt.setAccessible(true);
        // With state saved, d() cannot create a new child. A miss must never resolve to another account.
        field(type("ec"), "v").setBoolean(manager, true);
        Method safe = type("azoe").getDeclaredMethod("d", fragment, id);
        safe.setAccessible(true);
        Object miss = safe.invoke(null, parent, fromInt.invoke(null, 23));
        if (miss != (fixed ? null : avatars[1])) throw new AssertionError("Wrong account on cache miss");
        System.out.println(fixed ? "miss = none" : "miss = B");
        for (String name : new String[] { "c", "d" }) {
            Method lookup = type("azoe").getDeclaredMethod(name, fragment, id);
            lookup.setAccessible(true);
            for (int i : new int[] {0, 1, 0}) {
                Object result = lookup.invoke(null, parent, fromInt.invoke(null, 21 + i));
                if (result != avatars[fixed ? i : 1]) throw new AssertionError("Unexpected account binding " + name);
            }
            System.out.println(name + (fixed ? " A B A" : " B B B"));
        }
        System.out.println("PASS 8219 " + args[2]);
    }
}
