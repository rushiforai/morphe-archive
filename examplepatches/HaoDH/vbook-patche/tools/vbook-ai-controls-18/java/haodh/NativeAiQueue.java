package haodh;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import java.lang.ref.WeakReference;
import java.lang.reflect.*;
import java.util.*;
import java.util.concurrent.*;

/** vBook 1.4.0 only. Populates the extension cache; never mutates reader layout. */
public final class NativeAiQueue {
    private static final ExecutorService WORK = new ThreadPoolExecutor(1, 1, 0L, TimeUnit.MILLISECONDS,
        new ArrayBlockingQueue<Runnable>(1), new ThreadPoolExecutor.DiscardOldestPolicy());
    private static long epoch;
    private static WeakReference<Object> owner = new WeakReference<>(null);
    private static int current = -1;
    private static WeakReference<Object> visibleReader = new WeakReference<>(null);
    private static List<Object> lastProfile;
    private static volatile boolean paused;
    private static volatile String status = "Đã tắt";
    private static final Map<Object, Set<Integer>> deferred = new WeakHashMap<>();
    /** Returns a raw-only native result for scoped offscreen preload, or null to use normal F1. */
    public static synchronized Object deferOffscreen(Object reader, int index, Object raw) {
        observeReader(reader, index);
        if (raw == null) return null; // Coroutine resume must retain its existing state machine.
        boolean scoped = false;
        try {
            String engine = String.valueOf(call(field(reader, "X"), "getValue"));
            if (!BoundedAiQueue.allowed(engine)) return null;
            scoped = true;
            if (((Integer) field(reader, "y1")) == index) {
                navigate(reader, index);
                return null;
            }
            Class<?> hd = Class.forName("gf0");
            Object result = Class.forName("qmk").getConstructor(hd, hd, List.class, List.class)
                .newInstance(raw, null, Collections.emptyList(), Collections.emptyList());
            Set<Integer> indices = deferred.get(reader);
            if (indices == null) { indices = new HashSet<>(); deferred.put(reader, indices); }
            indices.add(index);
            return result;
        } catch (Exception error) {
            diagnostic(error);
            if (scoped) throw new IllegalStateException("Scoped native AI preload blocked");
            return null;
        }
    }
    /** Drop only a raw deferred layout before the native current-chapter navigation starts. */
    public static synchronized void prepareNavigation(Object reader, int index) {
        observeReader(reader, index);
        if (index < 0) return;
        Set<Integer> indices = deferred.get(reader);
        if (indices == null || !indices.remove(index)) return;
        try {
            call(field(reader, "k1"), "d", Integer.valueOf(index));
            call(field(reader, "l1"), "d", Integer.valueOf(index));
        } catch (Exception error) { diagnostic(error); }
        if (indices.isEmpty()) deferred.remove(reader);
    }
    // Retained for the existing activity hook; queue UI now lives in native Compose menus.
    public static void bindActivity(Activity value) { }
    public static SharedPreferences preferences() throws Exception { return prefs(); }
    public static boolean isPaused() { return paused; }
    private static Context context() throws Exception {
        return (Context) Class.forName("android.app.ActivityThread")
                .getMethod("currentApplication").invoke(null);
    }
    private static SharedPreferences prefs() throws Exception {
        return context().getSharedPreferences("haodh_ai_queue", Context.MODE_PRIVATE);
    }
    public static synchronized void configure(boolean enabled, int count, boolean wifiOnly) {
        if (count < 1 || count > 5) throw new IllegalArgumentException("Count must be 1-5");
        try {
            Object reader = owner.get(); int index = current;
            if (reader != null && index < 0) index = (Integer) field(reader, "y1");
            prefs().edit().putBoolean("enabled", enabled).putInt("count", count)
                .putBoolean("wifi", wifiOnly).apply(); epoch++; current = -1;
            setStatus(enabled ? "Sẵn sàng" : "Đã tắt");
            if (enabled && reader != null && index >= 0) navigate(reader, index);
        } catch (Exception error) { diagnostic(error); setStatus("Không mở được cài đặt"); }
    }
    public static void pause() { paused = true; setStatus("Đã tạm dừng"); }
    public static void resume() { paused = false; setStatus("Đang tiếp tục"); }
    public static synchronized void cancel() { epoch++; setStatus("Đã hủy hàng đợi"); }
    /** Call from an extension-profile/settings save bridge before changing prompt/provider credentials. */
    public static synchronized void invalidateProfile() {
        epoch++; current = -1; lastProfile = null;
        try { SharedPreferences p=prefs();p.edit().putLong("profile_revision", p.getLong("profile_revision",0L)+1L).apply(); }
        catch (Exception error) { diagnostic(error); }
        setStatus("Cài đặt AI đã đổi; chờ chương đang đọc");
    }
    public static void settingChanged(Object row) {
        try { if (BoundedAiQueue.allowed(String.valueOf(field(row, "a")))) invalidateProfile(); }
        catch (Exception error) { diagnostic(error); }
    }
    public static void databaseMutation(Object bridge, String command, Object[] args) {
        if (!("LocalDatabase_upsert".equals(command) || "LocalDatabase_upsertAll".equals(command)
                || "LocalDatabase_delete".equals(command) || "LocalDatabase_clear".equals(command))) return;
        try {
            if (args != null && args.length > 1 && "editing_prompts".equals(String.valueOf(args[1]))
                    && BoundedAiQueue.allowed(String.valueOf(field(field(bridge, "c"), "a")))) invalidateProfile();
        } catch (Exception error) { diagnostic(error); }
    }
    public static synchronized void cancel(Object reader) {
        if (visibleReader.get() == reader) visibleReader.clear();
        if (owner.get() == reader) {
            cancel(); owner.clear();
            deferred.remove(reader);

        }
    }
    private static void setStatus(String value) {
        if (!value.equals(status)) { status = value; QueueUi.statusChanged(); }
    }
    public static String status() { return status; }
    public static synchronized Object currentReader() { return visibleReader.get() != null ? visibleReader.get() : owner.get(); }
    private static synchronized void observeReader(Object reader, int index) {
        try { if (index >= 0 && index == (Integer) field(reader, "y1")) visibleReader = new WeakReference<>(reader); }
        catch (Exception error) { diagnostic(error); }
    }
    public static synchronized void navigate(Object reader, int index) {
        try {
            SharedPreferences p = prefs();
            if (index < 0) return;
            List<Object> profile = profile(reader);
            if (owner.get() == reader && current == index && profile.equals(lastProfile)) return;
            // Snapshot references/strings before leaving the reader's dispatcher.
            Object source = call(reader, "S0");
            List<?> toc = new ArrayList<>((List<?>) call(field(reader, "H0"), "getValue"));
            String book = String.valueOf(field(reader, "o0"));
            Object model = call(field(reader, "T"), "getValue");
            Object style = call(field(reader, "U"), "getValue");
            int count = Math.min(5, Math.max(1, p.getInt("count", 3)));
            boolean wifi = p.getBoolean("wifi", true);
            boolean enabled = p.getBoolean("enabled", false);
            owner = new WeakReference<>(reader); current = index; lastProfile = profile;
            long token = ++epoch;
            WORK.execute(() -> run(reader, source, toc, book, model, style, index, count, wifi, token, enabled));
        } catch (Exception error) { diagnostic(error); setStatus("Chưa lấy được chương đang đọc"); }
    }
    static List<Object> profile(Object reader) throws Exception {
        return Arrays.asList(call(field(reader, "X"), "getValue"),
            call(field(reader, "T"), "getValue"), call(field(reader, "U"), "getValue"),
            call(field(reader, "Z"), "getValue"), call(field(reader, "a0"), "getValue"),
            String.valueOf(field(reader, "h0")), Long.valueOf(profileRevision()));
    }
    private static long profileRevision() {
        try { return prefs().getLong("profile_revision", 0L); }
        catch (Exception error) { return 0L; }
    }
    private static synchronized boolean live(Object reader, long token, Object model, Object style) {
        try {
            return token == epoch && owner.get() == reader
                && Objects.equals(model, call(field(reader, "T"), "getValue"))
                && Objects.equals(style, call(field(reader, "U"), "getValue"));
        } catch (Exception ignored) { return false; }
    }
    // A late result from a cancelled/replaced task must not overwrite the active queue status.
    private static synchronized void workerStatus(Object reader, long token, Object model, Object style, String value) {
        if (live(reader, token, model, style)) setStatus(value);
    }
    private static boolean network(boolean wifiOnly) throws Exception {
        ConnectivityManager cm = (ConnectivityManager) context().getSystemService(Context.CONNECTIVITY_SERVICE);
        try {
            Object active = ConnectivityManager.class.getMethod("getActiveNetwork").invoke(cm);
            if (active == null) return false;
            Class<?> network = Class.forName("android.net.Network");
            Object capabilities = ConnectivityManager.class.getMethod("getNetworkCapabilities", network).invoke(cm, active);
            if (capabilities == null) return false;
            Class<?> caps = Class.forName("android.net.NetworkCapabilities");
            boolean internet = (Boolean) caps.getMethod("hasCapability", int.class).invoke(capabilities, 12);
            boolean wifi = (Boolean) caps.getMethod("hasTransport", int.class).invoke(capabilities, 1);
            return internet && (!wifiOnly || wifi);
        } catch (ReflectiveOperationException error) { diagnostic(error); }
        NetworkInfo info = cm.getActiveNetworkInfo();
        return info != null && info.isConnected()
            && (!wifiOnly || info.getType() == ConnectivityManager.TYPE_WIFI);
    }
    private static boolean permitted(Object reader, long token, Object model, Object style, boolean wifi) throws Exception {
        while (live(reader, token, model, style)) {
            if (!paused && network(wifi)) return true;
            workerStatus(reader, token, model, style, paused ? "Đã tạm dừng" : wifi ? "Đang chờ Wi-Fi" : "Đang chờ kết nối mạng");
            Thread.sleep(500);
        }
        return false;
    }
    private static void run(Object reader, Object source, List<?> toc, String book,
            Object model, Object style, int index, int count, boolean wifi, long token, boolean enabled) {
        try {
            if (!live(reader, token, model, style)) return;
            final List<Object> expectedProfile = new ArrayList<>(profile(reader));
            String engineId = String.valueOf(await(reader, "u"));
            if (!BoundedAiQueue.allowed(engineId)) return;
            if (!live(reader, token, model, style)) return;
            if (!enabled || !permitted(reader, token, model, style, wifi)) return;
            String from = String.valueOf(await(reader, "m"));
            String to = String.valueOf(await(reader, "n"));
            // This opens the repository's book-scoped engine; its translate path owns API budgets/cache.
            Object engine = await(reader, "C", engineId);
            if (engine == null) throw new IllegalStateException();
            Map<String, Object> extras = new HashMap<>();
            extras.put("source", "chapterContent"); extras.put("convertSimplified", Boolean.TRUE);
            if (model != null) extras.put("model", model);
            if (style != null) extras.put("style", style);
            for (int i = index + 1; i < toc.size() && i <= index + count; i++) {
                if (!permitted(reader, token, model, style, wifi)) return;
                if (!engineId.equals(String.valueOf(await(reader, "u")))
                        || !from.equals(String.valueOf(await(reader, "m")))
                        || !to.equals(String.valueOf(await(reader, "n")))
                        || !book.equals(String.valueOf(field(reader, "o0")))) return;
                String text = chapterText(reader, i);
                if (text.trim().isEmpty()) continue;
                if (!permitted(reader, token, model, style, wifi)) return;
                workerStatus(reader, token, model, style, "Đang chuẩn bị chương " + (i + 1));
                Object response = await(engine, "c", text, from, to, Collections.unmodifiableMap(extras));
                if (response == null) {
                    workerStatus(reader, token, model, style, "Không chuẩn bị được chương; hàng đợi đã dừng");
                    return;
                }
                String translated = String.valueOf(call(response, "c"));
                if (translated.trim().isEmpty()) throw new IllegalStateException("Empty translated chapter");
                boolean saved = NativeAiStorage.saveGuarded(reader, i, engineId, expectedProfile, translated,
                    () -> live(reader, token, model, style));
                if (!saved) {
                    workerStatus(reader, token, model, style, "Chưa lưu được bản dịch vào kho chương; đã giữ cache extension");
                    return;
                }
                // Native storage drives offline reading and the translated chapter badge.
            }
            workerStatus(reader, token, model, style, "Đã chuẩn bị các chương tiếp theo");
        } catch (Throwable error) { diagnostic(error); workerStatus(reader, token, model, style, "Hàng đợi đã dừng; giữ các chương đã xong"); }
    }
    static String chapterText(Object reader, int index) throws Exception {
        Object source = call(reader, "S0");
        List<?> toc = (List<?>) call(field(reader, "H0"), "getValue");
        Object chapter = toc.get(index);
        Object raw = await(source, "k", call(chapter, "d"), call(chapter, "g"), false);
        String text = String.valueOf(call(raw, "a"));
        if (text.trim().isEmpty()) return text;
        String title = String.valueOf(call(raw, "b"));
        if (!((Boolean) field(reader, "O0")) && !title.isEmpty()) {
            String escaped = (String) Class.forName("haodh.HtmlText").getMethod("w", String.class).invoke(null, title);
            text = "<h3 style='text-align: center;'>" + escaped + "</h3><br>" + text;
        }
        // Mirror H1 -> f1 text parsing -> H -> F1 p0/X before computing the extension cache key.
        Class<?> qtd = Class.forName("haodh.HtmlText"), hd = Class.forName("gf0");
        Object document = qtd.getMethod("D", String.class).invoke(null, text);
        Object body = call(document, "N0");
        Object bookInfo = call(reader, "P0");
        boolean images = (Boolean) Class.forName("tx3").getMethod("k0", Class.forName("f5b")).invoke(null, bookInfo);
        Object styled = qtd.getMethod("x", Class.forName("kn6"), boolean.class).invoke(null, body, !images);
        styled = qtd.getMethod("H", hd).invoke(null, styled);
        styled = call(reader, "y0", styled);
        Object split = Class.forName("haodh.CommentText").getMethod("U", hd).invoke(null, styled);
        text = String.valueOf(field(field(split, "a"), "b"));
        return text;
    }
    private static void diagnostic(Throwable error) {
        while (error instanceof InvocationTargetException && error.getCause() != null) error = error.getCause();
        android.util.Log.w("HaoDHQueue", error.getClass().getName());
    }
    static Object field(Object object, String name) throws Exception {
        for (Class<?> c = object.getClass(); c != null; c = c.getSuperclass()) {
            try { Field f = c.getDeclaredField(name); f.setAccessible(true); return f.get(object); }
            catch (NoSuchFieldException ignored) { }
        }
        throw new NoSuchFieldException(name);
    }
    static Object call(Object object, String name, Object... args) throws Exception {
        // R8 1.3.3 inlined DTO getters; the backing fields retain the native values.
        if (args.length == 0 && object.getClass().getName().equals("d1k")) {
            if (name.equals("c")) return field(object,"d");
            if (name.equals("g")) return field(object,"a");
        }
        if (args.length == 0 && name.equals("c") && object.getClass().getName().equals("cfl")) return field(object,"a");
        Method found = null;
        for (Method m : object.getClass().getMethods())
            if (m.getName().equals(name) && m.getParameterTypes().length == args.length) { found = m; break; }
        if (found == null) throw new NoSuchMethodException(name);
        found.setAccessible(true); return found.invoke(object, args);
    }
    static Object await(Object object, String name, Object... args) throws Exception {
        // R8 1.3.3 inlined DTO getters; the backing fields retain the native values.
        if (args.length == 0 && object.getClass().getName().equals("d1k")) {
            if (name.equals("c")) return field(object,"d");
            if (name.equals("g")) return field(object,"a");
        }
        Method found = null; int position = -1;
        for (Method m : object.getClass().getMethods()) {
            if (!m.getName().equals(name) || m.getParameterTypes().length != args.length + 1) continue;
            Class<?>[] types = m.getParameterTypes();
            for (int i = 0; i < types.length; i++)
                if (types[i].getName().equals("kotlin.coroutines.Continuation")) { found = m; position = i; break; }
            if (found != null) break;
        }
        if (found == null) throw new NoSuchMethodException(name);
        CompletableFuture<Object> result = new CompletableFuture<>();
        Class<?> continuation = found.getParameterTypes()[position];
        Object empty = Class.forName("cr6").getField("a").get(null);
        Object proxy = Proxy.newProxyInstance(continuation.getClassLoader(), new Class<?>[]{continuation},
            (p, method, values) -> {
                if (method.getName().equals("getContext")) return empty;
                if (method.getName().equals("resumeWith")) { result.complete(values[0]); return null; }
                if (method.getName().equals("toString")) return "HaoDH queue continuation";
                if (method.getName().equals("hashCode")) return System.identityHashCode(p);
                if (method.getName().equals("equals")) return p == values[0];
                return null;
            });
        Object[] actual = new Object[args.length + 1];
        for (int i = 0, j = 0; i < actual.length; i++) actual[i] = i == position ? proxy : args[j++];
        found.setAccessible(true);
        Object immediate = found.invoke(object, actual);
        Object suspended = Class.forName("ee4").getField("a").get(null);
        // No timeout: an outstanding provider operation must keep the single worker slot.
        Object value = immediate == suspended ? result.get() : immediate;
        Class.forName("aoh").getMethod("b0", Object.class).invoke(null, value);
        return value;
    }
}
