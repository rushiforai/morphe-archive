import dalvik.system.DexClassLoader;
import java.lang.reflect.*;
import java.util.*;

// Emulator only. Exercise the APK's real coroutines with synthetic state and no account services.
public final class AssistantPolicyProbe {
    private static ClassLoader loader;

    private static Class<?> type(String descriptor) throws Exception {
        return Class.forName(descriptor.substring(1, descriptor.indexOf(';')), false, loader);
    }
    private static Field field(Object target, String name) throws Exception {
        Field f = target.getClass().getDeclaredField(name);
        f.setAccessible(true);
        return f;
    }
    private static Object empty(Class<?> cls) throws Exception {
        Constructor<?> ctor = cls.getDeclaredConstructor();
        ctor.setAccessible(true);
        return ctor.newInstance();
    }
    private static Object allocate(Class<?> cls) throws Exception {
        Class<?> u = Class.forName("sun.misc.Unsafe");
        Object allocator = u.getDeclaredMethod("getUnsafe").invoke(null);
        return u.getMethod("allocateInstance", Class.class).invoke(allocator, cls);
    }
    private static void clock(Object owner, String name) throws Exception {
        Field f = field(owner, name);
        Object now = Class.forName("j$.time.Instant", false, loader)
                .getMethod("ofEpochMilli", long.class).invoke(null, 123456L);
        f.set(owner, Proxy.newProxyInstance(loader, new Class<?>[]{f.getType()}, (p,m,a) -> now));
    }
    private static Object run(Object coroutine) throws Exception {
        Method call = coroutine.getClass().getDeclaredMethod("invokeSuspend", Object.class);
        call.setAccessible(true);
        return call.invoke(coroutine, new Object[]{null});
    }
    private static void overlay(Class<?> owner, Class<?> checker, boolean flag, boolean expected) throws Exception {
        Object task = allocate(owner);
        Object state = allocate(checker);
        Field link = null;
        for (Field f : owner.getDeclaredFields()) if (f.getType() == checker) link = f;
        if (link == null) throw new AssertionError("missing checker");
        link.setAccessible(true);
        link.set(task, state);
        clock(state, "e");
        field(state, "d").setBoolean(state, flag);
        Field recorder = field(state, "b");
        Object logger = allocate(recorder.getType());
        recorder.set(state, logger);
        Field records = field(logger, "b");
        records.set(logger, empty(records.getType()));
        Field tag = field(state, "f");
        tag.set(state, tag.getType().getEnumConstants()[0]);
        // Without the flag the original routine stores a timestamp and delegates to the
        // account service. This fixture deliberately has no service.
        try {
            Object result = run(task);
            if (!expected || !Boolean.TRUE.equals(field(result, "d").get(result)))
                throw new AssertionError("wrong assistant result");
        } catch (InvocationTargetException e) {
            if (expected) throw e;
            boolean delegated = false;
            for (Field f : owner.getDeclaredFields()) {
                if (!f.getType().getName().equals("j$.time.Instant")) continue;
                f.setAccessible(true);
                delegated |= f.get(task) != null;
            }
            if (!delegated) throw e;
        }
        System.out.println("assistant flag=" + flag + " enabled=" + expected);
    }
    private static Object list(Field f, List<Object> data) {
        return Proxy.newProxyInstance(loader, new Class<?>[]{f.getType()}, (p,m,a) -> {
            if (m.getReturnType() == void.class) return null;
            return m.invoke(data, a);
        });
    }
    private static String key(String desc) {
        return desc.substring(desc.indexOf("->") + 2, desc.indexOf(':'));
    }
    private static void refresh(String[] args, boolean fixed) throws Exception {
        Object task = allocate(type(args[6]));
        Object state = empty(type(args[7]));
        Field policy = field(state, key(args[7]));
        Object rules = empty(policy.getType());
        field(rules, "b").set(rules, "cached-policy");
        // Mark the synthetic policy name as present so protobuf copies it in toBuilder().
        field(rules, field(rules, "d").getType() == int.class ? "d" : "e").setInt(rules, 1);
        Field catalog = field(state, "e");
        Object item = empty(type(args[13]));
        catalog.set(state, list(catalog, Collections.singletonList(item)));
        Field storeField = field(task, "c");
        Object store = allocate(storeField.getType());
        storeField.set(task, store);
        clock(store, args[10]);
        Field companion = field(store, args[11]);
        try {
            Constructor<?> ctor = companion.getType().getDeclaredConstructor(boolean.class);
            ctor.setAccessible(true);
            companion.set(store, ctor.newInstance(false));
        } catch (NoSuchMethodException e) {
            companion.set(store, empty(companion.getType()));
        }
        int mask = policy.getName().equals("p") ? 512 : policy.getName().equals("q") ? 1024 : policy.getName().equals("r") ? 2048 : 4096;
        for (String mode : new String[]{"missing", "catalog-change", "status-change", "first", "explicit", "null"}) {
            boolean first = mode.equals("first");
            policy.set(state, first ? null : rules);
            field(state,"b").setInt(state, first ? 0 : mask);
            field(task,"a").set(task, state);
            Field response = field(task,"b");
            Object input = empty(response.getType());
            Field incoming = field(input, key(args[8]));
            incoming.set(input, list(incoming, mode.equals("catalog-change") ? Arrays.asList(item, item) : Collections.singletonList(item)));
            field(input, key(args[9])).setBoolean(input, mode.equals("status-change"));
            Object fresh = empty(policy.getType());
            boolean explicit = mode.equals("explicit");
            if (explicit) {
                field(input, args[12]).set(input, fresh);
                field(input, "b").setInt(input, 33554432);
            }
            response.set(task, mode.equals("null") ? null : input);
            Object result = run(task);
            Object expected = explicit ? fresh : fixed && (mode.equals("missing") || mode.equals("null")) ? rules : null;
            boolean present = (field(result, "b").getInt(result) & mask) != 0;
            Object actual = policy.get(result);
            String marker = actual == null ? null : (String)field(actual, "b").get(actual);
            String want = expected == null ? null : explicit ? "" : "cached-policy";
            if (!Objects.equals(marker, want) || present != (expected != null))
                throw new AssertionError("policy " + mode + " present=" + present + " marker=" + marker);
            System.out.println("policy " + mode + " present=" + present);
        }
    }
    public static void main(String[] args) {
        try { test(args); } catch (Throwable t) { t.printStackTrace(System.out); System.exit(1); }
    }
    private static void test(String[] args) throws Exception {
        loader = new DexClassLoader(args[0], args[1], null, AssistantPolicyProbe.class.getClassLoader());
        boolean fixed = args[2].equals("fixed");
        overlay(type(args[4]), type(args[5]), true, true);
        overlay(type(args[4]), type(args[5]), false, fixed);
        refresh(args, fixed);
        System.out.println("PASS " + args[3] + " " + args[2]);
    }
}
