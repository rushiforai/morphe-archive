import dalvik.system.DexClassLoader;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Collections;
import java.util.List;

// Emulator-only fixtures. No network, accounts or production app data.
public final class ModelPolicyProbe {
    private final boolean newer;
    private static final int TEST_MODEL = 8;
    private static final int UNMATCHED_MODEL = 43;
    private static final int LOCK_FIELD_PRESENT = 8192;
    private final ClassLoader loader;

    private ModelPolicyProbe(String apk, String cache, boolean newer) {
        this.newer = newer;
        loader = new DexClassLoader(apk, cache, null, ModelPolicyProbe.class.getClassLoader());
    }

    private Class<?> type(String descriptor) throws Exception {
        if (newer) {
            switch (descriptor) {
                case "gufu": descriptor = "haho"; break;
                case "guft": descriptor = "hahn"; break;
                case "gugd": descriptor = "hahx"; break;
                case "guen": descriptor = "hagh"; break;
                case "gufw": descriptor = "hahq"; break;
                case "ajxl": descriptor = "ajzz"; break;
                case "hvxd": descriptor = "icej"; break;
                case "ajwk": descriptor = "ajyy"; break;
                case "bcyv": descriptor = "bdni"; break;
                case "bdha": descriptor = "bdvi"; break;
                case "hvzl": descriptor = "icgr"; break;
                case "hvud": descriptor = "icbi"; break;
                case "bdnm": descriptor = "becg"; break;
                case "bdli": descriptor = "bdvg"; break;
                case "ajzw": descriptor = "akch"; break;
                case "bfoc": descriptor = "bgev"; break;
                case "haiv": descriptor = "hglk"; break;
                case "ajzv": descriptor = "akcg"; break;
                case "gtpi": descriptor = "gzqw"; break;
                case "ajyg": descriptor = "akar"; break;
                case "hhkg": descriptor = "hnrh"; break;
            }
        }
        return Class.forName(descriptor, false, loader);
    }

    private static Object make(Class<?> cls, Class<?>[] types, Object... values) throws Exception {
        Constructor<?> constructor = cls.getDeclaredConstructor(types);
        constructor.setAccessible(true);
        return constructor.newInstance(values);
    }

    private Object model(String name) throws Exception {
        return make(type(name), new Class<?>[0]);
    }

    private static void put(Object target, String name, Object value) throws Exception {
        Field field = target.getClass().getDeclaredField(name);
        field.setAccessible(true);
        field.set(target, value);
    }

    private static Method method(Class<?> cls, String name, Class<?>... types) throws Exception {
        Method method = cls.getDeclaredMethod(name, types);
        method.setAccessible(true);
        return method;
    }

    private Object policy(int modelId, int status) throws Exception {
        Object policy = model("gufu");
        Object rowPolicy = model("guft");
        put(rowPolicy, "c", modelId);
        if (status >= 0) {
            Object lock = model("gugd");
            put(lock, "b", status);
            put(lock, "c", "offline-test-plan");
            put(rowPolicy, "b", LOCK_FIELD_PRESENT);
            put(rowPolicy, "m", lock);
        }
        put(policy, "c", rowPolicy);
        return policy;
    }

    private Object buildRow(List<?> policies) throws Exception {
        Object catalogModel = model("guen");
        put(catalogModel, "r", TEST_MODEL);
        put(catalogModel, "f", "4 Carbon");
        put(catalogModel, "c", "offline-test-carbon");
        Object policyList = model("gufw");
        Object protobufList = protoList(policies);
        put(policyList, "c", protobufList);
        return carbonRow(Collections.singletonList(catalogModel), policyList);
    }

    private Object carbonRow(List<?> catalog, Object policyList) throws Exception {
        Class<?> merger = type("ajxl");
        Object merge = make(merger, new Class<?>[]{type("hvxd"), int.class, byte[].class},
                null, 1, null);
        List<?> rows = (List<?>) method(merger, "a", Object.class, Object.class, Object.class)
                .invoke(merge, catalog, policyList, null);
        for (Object row : rows) {
            if (((Integer) method(type("ajwk"), "a").invoke(row)) == TEST_MODEL) {
                return row;
            }
        }
        return null;
    }

    private String actualClickRoute(Object row, Object status) throws Exception {
        final int[] calls = new int[3];
        Object selectionMap = new HashMap<Object, Object>() {
            @Override public boolean containsKey(Object key) { calls[0]++; return true; }
        };
        Object upgradeMap = new HashMap<Object, Object>() {
            @Override public Object get(Object key) { calls[1]++; return null; }
        };
        Object select = make(type("bcyv"), new Class<?>[]{Object.class, Object.class, Object.class, int.class},
                selectionMap, Collections.emptySet(), null, newer ? 11 : 9);
        Object upgrade = make(type("bdha"), new Class<?>[]{Object.class, Object.class, int.class},
                upgradeMap, null, 5);
        Class<?> callback = type("hvzl");
        Object closed = Proxy.newProxyInstance(loader, new Class<?>[]{callback}, (proxy, call, args) -> {
            if (!"invoke".equals(call.getName())) throw new UnsupportedOperationException(call.getName());
            calls[2]++;
            return type("hvud").getField("a").get(null);
        });
        Class<?> stateType = type("bdnm");
        Constructor<?> stateConstructor = stateType.getDeclaredConstructors()[0];
        Object state = make(stateType, stateConstructor.getParameterTypes(),
                Collections.emptyList(), row, Collections.emptyMap(), Collections.emptySet(),
                Collections.emptyList(), Collections.emptyList(), select, null, null,
                Collections.emptyMap(), null, null, true, null, upgrade);
        Object click = make(type("bdli"), new Class<?>[]{type("gugd"), stateType, type("ajwk"), callback, int.class},
                status, state, row, closed, newer ? 3 : 0);
        method(type("bdli"), "invoke").invoke(click);
        if (calls[0] + calls[1] != 1 || calls[2] != 1) throw new AssertionError("Unexpected callback counts");
        return calls[0] == 1 ? "select" : "upgrade";
    }

    private void check(String name, List<?> policies, boolean wantBadge, String wantClick) throws Exception {
        checkRow(name, buildRow(policies), wantBadge, wantClick);
    }

    private void checkRow(String name, Object row, boolean wantBadge, String wantClick) throws Exception {
        if (row == null) throw new AssertionError(name + " row absent");
        Object status = method(type("ajwk"), "e").invoke(row);
        int wireStatus = status == null ? -1 : type("gugd").getField("b").getInt(status);
        int normalized = status == null ? -1 : (Integer) method(type("a"), newer ? "bz" : "bq", int.class).invoke(null, wireStatus);
        boolean badge = normalized == 3;
        boolean selectable = (Boolean) method(type("ajwk"), "g").invoke(row);
        String click = actualClickRoute(row, status);
        if (badge != wantBadge || !click.equals(wantClick) || selectable != "select".equals(wantClick)) {
            throw new AssertionError(name + " badge=" + badge + " click=" + click + " selectable=" + selectable);
        }
        System.out.println(name + " badge=" + badge + " click=" + click + " selectable=" + selectable);
    }

    private void checkSelectionFallback() throws Exception {
        Object carbon = buildRow(Collections.emptyList());
        Object autoCatalog = model("guen");
        put(autoCatalog, "f", "Auto");
        put(autoCatalog, "c", "offline-test-auto");
        Object auto = make(type("ajwk"), new Class<?>[]{type("guen"), type("gufu")}, autoCatalog, null);
        Object selected = method(type("ajwk"), "b").invoke(carbon);
        Class<?> merger = type("ajxl");
        Object restore = make(merger, new Class<?>[]{type("hvxd"), int.class, char[].class}, null, 2, null);
        Method resolve = method(merger, "a", Object.class, Object.class, Object.class);
        Object kept = resolve.invoke(restore, Arrays.asList(auto, carbon), selected, null);
        Object reset = resolve.invoke(restore, Collections.singletonList(auto), selected, null);
        if (kept != carbon || reset != auto) throw new AssertionError("Selection fallback changed");
        System.out.println("selected-row-present=kept selected-row-absent=falls-back-to-first-row");
    }

    private static Object get(Object o, String name) throws Exception {
        Field f = o.getClass().getDeclaredField(name);
        f.setAccessible(true);
        return f.get(o);
    }

    // Construct the data store without starting its account services. Only its clock and UI state are used.
    private Object allocate(String name) throws Exception {
        Class<?> unsafe = Class.forName("sun.misc.Unsafe");
        Object allocator = method(unsafe, "getUnsafe").invoke(null);
        return method(unsafe, "allocateInstance", Class.class).invoke(allocator, type(name));
    }

    private Object update(Object previous, Object response) throws Exception {
        Object store = allocate("ajzw");
        Object companion = make(type("bfoc"), new Class<?>[]{boolean.class}, false);
        put(store, "d", companion);
        put(store, "c", Proxy.newProxyInstance(loader, new Class<?>[]{type("haiv")}, (p, m, a)->
            method(type("j$.time.Instant"), "ofEpochMilli", long.class).invoke(null, 123456L)));
        Object save = make(type("ajzv"), new Class<?>[]{type("gtpi"), type("ajzw"), type("hvxd")}, response, store, null);
        put(save, "a", previous);
        return method(type("ajzv"), "invokeSuspend", Object.class).invoke(save, new Object[]{null});
    }

    private Object response(Object catalog, Object policy) throws Exception {
        Object r = model("gtpi");
        put(r, "o", catalog);
        if (policy != null) {
            put(r, newer ? "C" : "D", policy);
            put(r, "b", 33554432);
        }
        return r;
    }

    private void checkRefresh(String name, Object state, Object response, boolean expectPolicy, boolean locked) throws Exception {
        Object next = update(state, response);
        Object saved = get(next, newer ? "r" : "s");
        boolean present = ((Integer) get(next, "b") & (newer ? 2048 : 4096)) != 0;
        if (present != expectPolicy || (saved != null) != expectPolicy) throw new AssertionError(name + " policy presence");
        List<?> catalog = (List<?>) get(next, "e");
        if (catalog.size() != 1) throw new AssertionError("catalog changed");
        checkRow(name, carbonRow(catalog, saved == null ? model("gufw") : saved), locked, locked ? "upgrade" : "select");
    }

    // Test both layouts observed on the Galaxy, with synthetic rows and no account data.
    private void deviceShape(boolean includeCarbon, boolean fixed) throws Exception {
        List<Object> models = new java.util.ArrayList<>();
        List<Object> policies = new java.util.ArrayList<>();
        for (int id : new int[]{6, 1, 3, TEST_MODEL}) {
            if (id != TEST_MODEL || includeCarbon) {
                Object item = model("guen");
                put(item, "r", id);
                put(item, "c", "test-" + id);
                models.add(item);
            }
            for (int mode = id == 6 ? 1 : 2; mode > 0; mode--) {
                Object entry = policy(id, id == TEST_MODEL ? 1 : -1);
                put(get(entry, "c"), "n", mode);
                policies.add(entry);
            }
        }
        Object state = model("ajyg");
        Object rules = model("gufw");
        put(rules, "c", protoList(policies));
        put(state, "e", protoList(models));
        put(state, "d", true);
        put(state, newer ? "r" : "s", rules);
        put(state, "b", (newer ? 2048 : 4096) | 2);
        Object incoming = response(protoList(new java.util.ArrayList<>(models)), null);
        put(incoming, "i", true);
        String name = includeCarbon ? "catalog-and-policy" : "policy-only";
        checkRow(name + "-before", carbonRow(models, rules), true, "upgrade");
        Object next = update(state, incoming);
        Object saved = get(next, newer ? "r" : "s");
        Object row = carbonRow((List<?>) get(next, "e"), saved == null ? model("gufw") : saved);
        if (!fixed && !includeCarbon) {
            if (row != null) throw new AssertionError("Expected the policy-only row to disappear");
            System.out.println(name + "-after absent");
        } else {
            checkRow(name + "-after", row, fixed, fixed ? "upgrade" : "select");
        }
    }

    private void refresh(boolean fixed) throws Exception {
        Object state = model("ajyg");
        Object policyList = model("gufw");
        Object cat = model("guen");
        put(cat, "r", TEST_MODEL);
        put(cat, "c", "offline-test-carbon");
        put(cat, "f", "4 Carbon");
        Object catalog = protoList(Collections.singletonList(cat));
        put(state, "e", protoList(Collections.singletonList(cat)));
        put(policyList, "c", protoList(Arrays.asList(policy(TEST_MODEL, 1), policy(TEST_MODEL, 1))));
        put(state, newer ? "r" : "s", policyList);
        put(state, "b", (newer ? 2048 : 4096));
        checkRefresh("null-refresh", state, null, fixed, fixed);
        checkRefresh("missing-policy-refresh", state, response(catalog, null), fixed, fixed);
        checkRefresh("locked-refresh", state, response(catalog, policyList), true, true);
        Object unlocked = model("gufw");
        put(unlocked, "c", protoList(Collections.singletonList(policy(TEST_MODEL, -1))));
        checkRefresh("explicit-unlock", state, response(catalog, unlocked), true, false);
        checkRefresh("empty-policy", state, response(catalog, model("gufw")), true, false);
        Object changed = response(catalog, null);
        put(changed, "i", true);
        checkRefresh("status-changed", state, changed, false, false);
        Object renamed = model("guen");
        put(renamed, "r", TEST_MODEL);
        put(renamed, "c", "different-carbon");
        checkRefresh("catalog-changed", state, response(protoList(Collections.singletonList(renamed)), null), false, false);
        checkRefresh("first-load", model("ajyg"), response(catalog, null), false, false);
    }

    private Object protoList(List<?> policies) throws Exception {
        Class<?> listType = type("hhkg");
        Object protobufList = Proxy.newProxyInstance(loader, new Class<?>[]{listType},
                (proxy, call, args) -> {
                    if ("iterator".equals(call.getName())) return policies.iterator();
                    if ("size".equals(call.getName())) return policies.size();
                    if ("isEmpty".equals(call.getName())) return policies.isEmpty();
                    if ("get".equals(call.getName())) return policies.get((Integer) args[0]);
                    if (call.getReturnType() == void.class) return null;
                    Class<?> owner = call.getDeclaringClass();
                    if (owner == Object.class || owner == List.class || owner == java.util.Collection.class) {
                        return call.invoke(policies, args);
                    }
                    throw new UnsupportedOperationException(call.getName());
                });
        return protobufList;
    }

    public static void main(String[] args) throws Exception {
        ModelPolicyProbe probe = new ModelPolicyProbe(args[0], args[1], "8219".equals(args[3]));
        probe.check("matched-lock", Collections.singletonList(probe.policy(TEST_MODEL, 1)), true, "upgrade");
        probe.check("missing-policy", Collections.emptyList(), false, "select");
        probe.check("other-model-policy", Collections.singletonList(probe.policy(UNMATCHED_MODEL, 1)), false, "select");
        probe.check("matched-without-lock-field", Collections.singletonList(probe.policy(TEST_MODEL, -1)), false, "select");
        probe.check("matched-default-status", Collections.singletonList(probe.policy(TEST_MODEL, 0)), false, "upgrade");
        probe.checkSelectionFallback();
        boolean fixed = "fixed".equals(args[2]);
        probe.refresh(fixed);
        probe.deviceShape(true, fixed);
        probe.deviceShape(false, fixed);
        System.out.println("PASS " + args[3] + " " + args[2]);
    }
}
