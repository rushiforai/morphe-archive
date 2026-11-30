package haodh;

import java.lang.reflect.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.*;
import java.util.function.BooleanSupplier;

/** Native DbContent persistence. Call from the queue worker, never the UI thread. */
public final class NativeAiStorage {
    private static final String VARIANT = "__haodh_ai7/";
    private static final String ACTIVE = "__haodh_ai7_active/";
    private NativeAiStorage() {}

    public static boolean save(Object reader, int index, String engine, List<?> profile, String html) {
        return saveGuarded(reader, index, engine, profile, html, () -> true);
    }

    public static boolean saveGuarded(Object reader, int index, String engine, List<?> profile,
                                      String html, BooleanSupplier guard) {
        try {
            if (index < 0 || engine == null || engine.isEmpty() || engine.equals("raw")
                    || engine.startsWith("__haodh_") || html == null || html.trim().isEmpty()
                    || profile == null || profile.isEmpty()) return false;
            final List<?> expected = new ArrayList<Object>(profile);
            Object repository = call(reader, "I0");
            String book = (String) field(repository, "a");
            if (!book.equals(field(reader, "n0"))) return false;
            Object manager = field(repository, repository.getClass().getName().equals("rfc") ? "c" : "b");
            final String id = book + "_" + index;
            Object callback = callback((db) -> {
                if (!guard.getAsBoolean() || !expected.equals(profile(reader))
                        || call(reader, "I0") != repository) return Boolean.FALSE;
                Object queries = field(db, "e");
                Object old = call(call(queries, "S", id), "e");
                // An AI result must never create a translated-only chapter after a failed raw download.
                if (old == null || !book.equals(field(old, "b"))) return Boolean.FALSE;
                Map<?, ?> content = (Map<?, ?>) field(old, "d");
                Object raw = content.get("raw");
                if (!(raw instanceof String) || ((String) raw).trim().isEmpty()) return Boolean.FALSE;
                Map<String, String> merged = merge(content, engine, expected, html);
                if (!guard.getAsBoolean() || !expected.equals(profile(reader))) return Boolean.FALSE;
                Class<?> row = Class.forName("om4");
                Object updated = row.getConstructor(int.class, long.class, long.class,
                        String.class, String.class, Map.class).newInstance(
                        ((Number) field(old, "c")).intValue(), field(old, "e"),
                        System.currentTimeMillis(), field(old, "a"), book, merged);
                call(queries, "Z", updated);
                Object saved = call(call(queries, "S", id), "e");
                return saved != null && merged.equals(field(saved, "d"));
            });
            // j opens writable book storage; k is the native read-only path.
            boolean saved = Boolean.TRUE.equals(await(manager, "j", book, callback));
            if (saved) try { await(reader, "o1"); } catch (Exception ignored) { }
            return saved;
        } catch (Throwable failure) {
            return false;
        }
    }

    /** Runs only on a worker; returns no saved variant after a model/prompt change. */
    public static String load(Object reader, int index, String engine, List<?> expected) {
        try {
            if (!expected.equals(profile(reader))) return null;
            Object repository=call(reader,"I0");String book=String.valueOf(field(reader,"n0"));
            if (!book.equals(field(repository,"a"))) return null;
            Object manager=field(repository,repository.getClass().getName().equals("rfc")?"c":"b");
            Object cb=callback(db->{
                if (!expected.equals(profile(reader))) return null;
                Object row=call(call(field(db,"e"),"S",book+"_"+index),"e");
                if(row==null || !book.equals(field(row,"b")))return null;
                return select((Map<?,?>)field(row,"d"),engine,expected);
            });
            Object value=await(manager,"k",book,cb);
            return value instanceof String ? (String)value : null;
        }catch(Throwable error){return null;}
    }

    /** Selects the exact saved profile; legacy downloader rows retain native engine semantics. */
    public static String select(Map<?, ?> content, String engine, List<?> profile) {
        if (!content.containsKey(engine)) return null;
        Object activeKey=content.get(ACTIVE+engine);
        // A later download by the app replaces the engine slot without our provenance keys.
        if (activeKey instanceof String && !Objects.equals(content.get(activeKey),content.get(engine)))
            return (String)content.get(engine);
        String key = key(engine, profile);
        Object scoped = content.get(key);
        if (scoped instanceof String && !((String) scoped).isEmpty()) return (String) scoped;
        Object active = content.get(ACTIVE + engine);
        if (active != null) return null;
        Object legacy = content.get(engine);
        return legacy instanceof String ? (String) legacy : null;
    }

    public static Map<String,String> remove(String engine,Map<?,?> content) {
        Map<String,String> result=new LinkedHashMap<>();
        String prefix=VARIANT+engine+"/";
        for(Map.Entry<?,?> item:content.entrySet()) {
            String key=String.valueOf(item.getKey());
            if(key.equals(engine)||BoundedAiQueue.allowed(engine)&&(key.equals(ACTIVE+engine)||key.startsWith(prefix)))continue;
            result.put(key,(String)item.getValue());
        }
        return result;
    }

    static Map<String, String> merge(Map<?, ?> content, String engine, List<?> profile, String html) {
        Map<String, String> result = new LinkedHashMap<String, String>();
        for (Map.Entry<?, ?> e : content.entrySet()) {
            if (!(e.getKey() instanceof String) || !(e.getValue() instanceof String))
                throw new IllegalArgumentException("Invalid native content");
            result.put((String) e.getKey(), (String) e.getValue());
        }
        String key = key(engine, profile);
        result.put(key, html);
        result.put(ACTIVE + engine, key);
        result.put(engine, html); // Native translated badge is derived from this engine entry.
        return result;
    }

    private static String key(String engine, List<?> profile) {
        StringBuilder canonical = new StringBuilder();
        append(canonical, engine);
        for (Object value : profile) append(canonical, value == null ? null : value.toString());
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(
                    canonical.toString().getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (byte b : digest) hex.append(String.format(Locale.ROOT, "%02x", b & 255));
            return VARIANT + engine + "/" + hex;
        } catch (Exception e) { throw new IllegalStateException(e); }
    }
    private static void append(StringBuilder out, String value) {
        if (value == null) out.append("-1:");
        else out.append(value.length()).append(':').append(value);
    }
    private interface Operation { Object run(Object db) throws Exception; }
    private static Object callback(Operation operation) throws Exception {
        Class<?> function = Class.forName("lq7");
        return Proxy.newProxyInstance(function.getClassLoader(), new Class<?>[]{function},
                (proxy, method, args) -> {
                    if (method.getName().equals("invoke")) return operation.run(args[0]);
                    if (method.getName().equals("toString")) return "NativeAiStorage callback";
                    if (method.getName().equals("hashCode")) return System.identityHashCode(proxy);
                    if (method.getName().equals("equals")) return proxy == args[0];
                    throw new UnsupportedOperationException(method.getName());
                });
    }
    private static List<?> profile(Object reader) throws Exception {
        Method m = Class.forName("haodh.NativeAiQueue").getDeclaredMethod("profile", Object.class);
        m.setAccessible(true);
        return (List<?>) m.invoke(null, reader);
    }
    private static Object await(Object target, String name, Object... args) throws Exception {
        Method m = Class.forName("haodh.NativeAiQueue").getDeclaredMethod("await", Object.class,
                String.class, Object[].class);
        m.setAccessible(true);
        return m.invoke(null, target, name, args);
    }
    private static Object field(Object target, String name) throws Exception {
        for (Class<?> type = target.getClass(); type != null; type = type.getSuperclass()) {
            try { Field f = type.getDeclaredField(name); f.setAccessible(true); return f.get(target); }
            catch (NoSuchFieldException missing) { /* inherited native field */ }
        }
        throw new NoSuchFieldException(name);
    }
    private static Object call(Object target, String name, Object... args) throws Exception {
        for (Method method : target.getClass().getMethods()) {
            if (method.getName().equals(name) && method.getParameterTypes().length == args.length)
                return method.invoke(target, args);
        }
        throw new NoSuchMethodException(name);
    }
}
