package haodh;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.widget.Button;
import android.widget.FrameLayout;
import android.view.Gravity;
import android.view.ViewGroup;
import java.lang.ref.WeakReference;
import java.lang.reflect.*;
import java.util.*;
import java.util.concurrent.*;

/** vBook 1.3.1 only. Populates the extension cache; never mutates reader layout. */
public final class NativeAiQueue {
    private static final ExecutorService WORK = new ThreadPoolExecutor(1, 1, 0L, TimeUnit.MILLISECONDS,
        new ArrayBlockingQueue<Runnable>(1), new ThreadPoolExecutor.DiscardOldestPolicy());
    private static long epoch;
    private static WeakReference<Object> owner = new WeakReference<>(null);
    private static int current = -1;
    private static List<Object> lastProfile;
    private static volatile boolean paused;
    private static volatile String status = "Đã tắt";
    private static final Map<Object, Set<Integer>> deferred = new WeakHashMap<>();
    /** Returns a raw-only native result for scoped offscreen preload, or null to use normal F1. */
    public static synchronized Object deferOffscreen(Object reader, int index, Object raw) {
        if (raw == null) return null; // Coroutine resume must retain its existing state machine.
        boolean scoped = false;
        try {
            String engine = String.valueOf(call(field(reader, "X"), "getValue"));
            if (!BoundedAiQueue.allowed(engine)) return null;
            scoped = true;
            if (((Integer) field(reader, "t1")) == index) {
                navigate(reader, index);
                showButton(reader, epoch);
                return null;
            }
            Class<?> hd = Class.forName("hd0");
            Object result = Class.forName("dqi").getConstructor(hd, hd, List.class, List.class)
                .newInstance(raw, null, null, Collections.emptyList());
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
        if (index < 0) return;
        Set<Integer> indices = deferred.get(reader);
        if (indices == null || !indices.remove(index)) return;
        try {
            call(field(reader, "i1"), "d", Integer.valueOf(index));
            call(field(reader, "j1"), "d", Integer.valueOf(index));
        } catch (Exception error) { diagnostic(error); }
        if (indices.isEmpty()) deferred.remove(reader);
    }
    private static WeakReference<Activity> activity = new WeakReference<>(null);
    private static WeakReference<Button> button = new WeakReference<>(null);
    public static void bindActivity(Activity value) {
        if (activity.get() != value) button.clear();
        activity = new WeakReference<>(value);
    }
    private static void showButton(Object reader, long token) {
        Activity a = activity.get();
        if (a == null) return;
        a.runOnUiThread(() -> {
            synchronized (NativeAiQueue.class) { if (epoch != token || owner.get() != reader) return; }
            if (button.get() != null || a.isFinishing()) return;
            Button b = new Button(a); b.setText("Hàng đợi AI");
            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(-2, -2, Gravity.TOP | Gravity.END);
            float density = a.getResources().getDisplayMetrics().density;
            int insetId = a.getResources().getIdentifier("status_bar_height", "dimen", "android");
            int inset = insetId == 0 ? 0 : a.getResources().getDimensionPixelSize(insetId);
            lp.topMargin = Math.round(72 * density) + inset;
            lp.rightMargin = Math.round(8 * density);
            b.setOnClickListener(v -> showControls(a));
            a.addContentView(b, lp); button = new WeakReference<>(b);
        });
    }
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
            prefs().edit().putBoolean("enabled", enabled).putInt("count", count)
                .putBoolean("wifi", wifiOnly).apply(); epoch++; current = -1;
            status = enabled ? "Sẵn sàng" : "Đã tắt";
            if (enabled && reader != null && index >= 0) navigate(reader, index);
        } catch (Exception error) { diagnostic(error); status = "Không mở được cài đặt"; }
    }
    public static void pause() { paused = true; status = "Đã tạm dừng"; }
    public static void resume() { paused = false; status = "Đang tiếp tục"; }
    public static synchronized void cancel() { epoch++; status = "Đã hủy hàng đợi"; }
    /** Call from an extension-profile/settings save bridge before changing prompt/provider credentials. */
    public static synchronized void invalidateProfile() {
        epoch++; current = -1; lastProfile = null;
        status = "Cài đặt AI đã đổi; chờ chương đang đọc";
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
        if (owner.get() == reader) {
            cancel(); owner.clear();
            deferred.remove(reader);
            Activity a = activity.get(); Button b = button.get(); button.clear();
            if (a != null && b != null) a.runOnUiThread(() -> {
                if (b.getParent() instanceof ViewGroup) ((ViewGroup)b.getParent()).removeView(b);
            });
        }
    }
    public static String status() { return status; }
    public static void showControls(Activity activity) {
        boolean wifi;
        try { wifi = prefs().getBoolean("wifi", true); } catch (Exception error) { diagnostic(error); wifi = true; }
        final boolean currentWifi = wifi;
        new AlertDialog.Builder(activity).setTitle("Hàng đợi AI")
            .setItems(new String[]{"Tự chuẩn bị 3 chương tiếp", "Tự chuẩn bị 5 chương tiếp",
                "Tạm dừng", "Tiếp tục", "Hủy hàng đợi hiện tại", "Tắt tự chuẩn bị",
                "Chỉ Wi-Fi: " + (wifi ? "Bật" : "Tắt") + " (chạm để đổi)", "Trạng thái: " + status},
                (dialog, which) -> {
                    if (which == 0 || which == 1) configure(true, which == 0 ? 3 : 5, currentWifi);
                    else if (which == 2) pause(); else if (which == 3) resume();
                    else if (which == 4) cancel(); else if (which == 5) configure(false, 3, currentWifi);
                    else if (which == 6) try {
                        SharedPreferences p = prefs(); configure(p.getBoolean("enabled", false), p.getInt("count", 3), !currentWifi);
                    } catch (Exception error) { diagnostic(error); }
                }).show();
    }
    public static synchronized void navigate(Object reader, int index) {
        try {
            SharedPreferences p = prefs();
            if (index < 0) return;
            List<Object> profile = profile(reader);
            if (owner.get() == reader && current == index && profile.equals(lastProfile)) return;
            // Snapshot references/strings before leaving the reader's dispatcher.
            Object source = call(reader, "I0");
            List<?> toc = new ArrayList<>((List<?>) call(field(reader, "G0"), "getValue"));
            String book = String.valueOf(field(reader, "n0"));
            Object model = call(field(reader, "T"), "getValue");
            Object style = call(field(reader, "U"), "getValue");
            int count = Math.min(5, Math.max(1, p.getInt("count", 3)));
            boolean wifi = p.getBoolean("wifi", true);
            boolean enabled = p.getBoolean("enabled", false);
            owner = new WeakReference<>(reader); current = index; lastProfile = profile;
            long token = ++epoch;
            WORK.execute(() -> run(reader, source, toc, book, model, style, index, count, wifi, token, enabled));
        } catch (Exception error) { diagnostic(error); status = "Chưa lấy được chương đang đọc"; }
    }
    private static List<Object> profile(Object reader) throws Exception {
        return Arrays.asList(call(field(reader, "X"), "getValue"),
            call(field(reader, "T"), "getValue"), call(field(reader, "U"), "getValue"),
            call(field(reader, "Z"), "getValue"), call(field(reader, "a0"), "getValue"),
            String.valueOf(field(reader, "h0")));
    }
    private static synchronized boolean live(Object reader, long token, Object model, Object style) {
        try {
            return token == epoch && owner.get() == reader
                && Objects.equals(model, call(field(reader, "T"), "getValue"))
                && Objects.equals(style, call(field(reader, "U"), "getValue"));
        } catch (Exception ignored) { return false; }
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
            status = paused ? "Đã tạm dừng" : wifi ? "Đang chờ Wi-Fi" : "Đang chờ kết nối mạng";
            Thread.sleep(500);
        }
        return false;
    }
    private static void run(Object reader, Object source, List<?> toc, String book,
            Object model, Object style, int index, int count, boolean wifi, long token, boolean enabled) {
        try {
            if (!live(reader, token, model, style)) return;
            String engineId = String.valueOf(await(reader, "u"));
            if (!BoundedAiQueue.allowed(engineId)) return;
            if (!live(reader, token, model, style)) return;
            showButton(reader, token);
            if (!enabled || !permitted(reader, token, model, style, wifi)) return;
            String from = String.valueOf(await(reader, "n"));
            String to = String.valueOf(await(reader, "o"));
            // This opens the repository's book-scoped engine; its translate path owns API budgets/cache.
            Object engine = await(reader, "z", engineId);
            if (engine == null) throw new IllegalStateException();
            Map<String, Object> extras = new HashMap<>();
            extras.put("source", "chapterContent"); extras.put("convertSimplified", Boolean.TRUE);
            if (model != null) extras.put("model", model);
            if (style != null) extras.put("style", style);
            for (int i = index + 1; i < toc.size() && i <= index + count; i++) {
                if (!permitted(reader, token, model, style, wifi)) return;
                if (!engineId.equals(String.valueOf(await(reader, "u")))
                        || !from.equals(String.valueOf(await(reader, "n")))
                        || !to.equals(String.valueOf(await(reader, "o")))
                        || !book.equals(String.valueOf(field(reader, "n0")))) return;
                Object chapter = toc.get(i);
                Object raw = await(source, "k", call(chapter, "d"), call(chapter, "g"), false);
                if (!permitted(reader, token, model, style, wifi)) return;
                String text = String.valueOf(call(raw, "a"));
                if (text.trim().isEmpty()) continue;
                String title = String.valueOf(call(raw, "b"));
                if (!((Boolean) field(reader, "N0")) && !title.isEmpty()) {
                    String escaped = (String) Class.forName("qtd").getMethod("w", String.class).invoke(null, title);
                    text = "<h3 style='text-align: center;'>" + escaped + "</h3><br>" + text;
                }
                // Mirror H1 -> f1 text parsing -> H -> F1 p0/X before computing the extension cache key.
                Class<?> qtd = Class.forName("qtd"), hd = Class.forName("hd0");
                Object document = qtd.getMethod("D", String.class).invoke(null, text);
                Object body = call(document, "k0");
                Object bookInfo = call(reader, "F0");
                boolean images = (Boolean) Class.forName("sg2").getMethod("I", Class.forName("j6a")).invoke(null, bookInfo);
                Object styled = qtd.getMethod("x", Class.forName("e46"), boolean.class).invoke(null, body, !images);
                styled = qtd.getMethod("H", hd).invoke(null, styled);
                styled = call(reader, "p0", styled);
                Object split = Class.forName("ji2").getMethod("X", hd).invoke(null, styled);
                text = String.valueOf(field(field(split, "a"), "b"));
                if (!permitted(reader, token, model, style, wifi)) return;
                status = "Đang chuẩn bị chương " + (i + 1);
                Object response = await(engine, "c", text, from, to, Collections.unmodifiableMap(extras));
                if (response == null) {
                    status = "Không chuẩn bị được chương; hàng đợi đã dừng";
                    return;
                }
                // No reader cache writes: later normal F1 reads the matching extension cache.
            }
            if (live(reader, token, model, style)) status = "Đã chuẩn bị các chương tiếp theo";
        } catch (Throwable error) { diagnostic(error); status = "Hàng đợi đã dừng; giữ các chương đã xong"; }
    }
    private static void diagnostic(Throwable error) {
        while (error instanceof InvocationTargetException && error.getCause() != null) error = error.getCause();
        android.util.Log.w("HaoDHQueue", error.getClass().getName());
    }
    private static Object field(Object object, String name) throws Exception {
        for (Class<?> c = object.getClass(); c != null; c = c.getSuperclass()) {
            try { Field f = c.getDeclaredField(name); f.setAccessible(true); return f.get(object); }
            catch (NoSuchFieldException ignored) { }
        }
        throw new NoSuchFieldException(name);
    }
    private static Object call(Object object, String name, Object... args) throws Exception {
        Method found = null;
        for (Method m : object.getClass().getMethods())
            if (m.getName().equals(name) && m.getParameterTypes().length == args.length) { found = m; break; }
        if (found == null) throw new NoSuchMethodException(name);
        found.setAccessible(true); return found.invoke(object, args);
    }
    private static Object await(Object object, String name, Object... args) throws Exception {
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
        Object empty = Class.forName("v76").getField("a").get(null);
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
        Object suspended = Class.forName("g14").getField("a").get(null);
        // No timeout: an outstanding provider operation must keep the single worker slot.
        Object value = immediate == suspended ? result.get() : immediate;
        Class.forName("i34").getMethod("I0", Object.class).invoke(null, value);
        return value;
    }
}
