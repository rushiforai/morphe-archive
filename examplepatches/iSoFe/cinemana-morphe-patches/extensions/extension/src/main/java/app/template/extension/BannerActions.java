package app.template.extension;

import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.lang.reflect.InvocationHandler;
import java.util.Locale;
import java.util.HashMap;

/** Cinemana 5.3.3 native home banner action adapters. Never keep a recycled card's former model. */
public final class BannerActions {
    static final String LATER_TAG = "cinemana_banner_watch_later";
    private static final String P = "com.shabakaty.downloader.";
    // Stable native nb, not VideoModel.hashCode() (which includes mutable status).
    private static final HashMap<String, Pending> pending = new HashMap<>();
    private static final class Pending {
        final Object previous;
        Pending(Object previous) { this.previous = previous; }
    }
    private BannerActions() {}

    /** Called at native m52.i entry, then refresh after its current model binding completes. */
    public static void onBind(Object binding) {
        try {
            final Object item = field(binding, "Q").get(binding);
            if (!(item instanceof View)) return;
            final View root = (View) item;
            root.post(new Runnable() {
                @Override public void run() {
                    View later = root.findViewWithTag(LATER_TAG);
                    if (later instanceof TextView) refresh(root, (TextView) later);
                }
            });
        } catch (Throwable ignored) {}
    }

    static void watch(View root, View source) {
        try {
            if (!root.isAttachedToWindow() || source.getParent() != root
                    || root.findViewWithTag("VideoThumb") == null) return;
            Object model = HomeLayout.boundVideo(root);
            if (model == null) return;
            int id = root.getResources().getIdentifier("dataBinding", "id", root.getContext().getPackageName());
            Object binding = root.getTag(id);
            // Actual m52.d branch 2 -> SliderView.g -> fu1$d.g -> vt1.P.
            // fu1$d looks up the passed view's parent, then vt1.P finds VideoThumb there.
            // Pass the overlay directly under the card rather than the detached old button.
            if (binding != null && type(root, P + "m52").isInstance(binding)) {
                invoke(binding, "d", new Class<?>[]{int.class, View.class}, 2, source);
            }
        } catch (Throwable e) { log(root, "watch", e); }
    }

    static void refresh(View root, TextView button) {
        try {
            Object model = HomeLayout.boundVideo(root);
            Object status = model == null ? null : field(model, "status").get(model);
            Pending wait = model == null ? null : pending.get(id(model));
            boolean added = wait != null ? "1".equals(wait.previous)
                    : status != null && "1".equals(field(status, "w").get(status));
            String label = added ? "\u2713" : "+";
            if (!label.contentEquals(button.getText())) button.setText(label);
            boolean ar = "ar".equals(Locale.getDefault().getLanguage());
            button.setContentDescription(added
                    ? (ar ? "\u0625\u0632\u0627\u0644\u0629 \u0645\u0646 \u0627\u0644\u0642\u0627\u0626\u0645\u0629" : "Remove from watch later")
                    : (ar ? "\u0625\u0636\u0627\u0641\u0629 \u0625\u0644\u0649 \u0627\u0644\u0642\u0627\u0626\u0645\u0629" : "Add to watch later"));
            button.setEnabled(model != null && wait == null);
        } catch (Throwable e) { log(root, "state", e); }
    }

    static void toggleLater(final View root, final TextView button) {
        Object model = null, status = null, previous = null;
        String key = null;
        boolean changed = false;
        try {
            if (!root.isAttachedToWindow()) return;
            model = HomeLayout.boundVideo(root);
            if (model == null) return;
            key = id(model);
            if (key.isEmpty() || pending.containsKey(key)) return;
            Object fragment = type(root, P + "jl3").getMethod("b", View.class).invoke(null, root);
            if (!type(root, P + "vt1").isInstance(fragment)) return;
            Object vm = invoke(fragment, "c2", new Class<?>[0]);
            if (!type(root, P + "tu1").isInstance(vm)) return;
            Object cases = field(vm, "i").get(vm); // native userActionsUseCases
            Object user = field(cases, "b").get(cases);
            if (!Boolean.TRUE.equals(invoke(user, "isLoggedIn", new Class<?>[0]))) {
                int id = root.getResources().getIdentifier("login_message", "string", root.getContext().getPackageName());
                if (id != 0) invoke(fragment, "q", new Class<?>[]{int.class}, id);
                return;
            }

            Field statusField = field(model, "status");
            status = statusField.get(model);
            if (status == null) {
                status = type(root, P + "q25").getConstructor().newInstance();
                statusField.set(model, status);
            }
            previous = field(status, "w").get(status);
            final String desired = "1".equals(previous) ? "false" : "1";
            // Same operation as n15.d: create lx4$c on a native mj wrapping this video;
            // write the desired state BEFORE b(), which chooses the native add/remove request.
            Class<?> live = type(root, P + "mj");
            Object data = live.getConstructor(Object.class).newInstance(model);
            Class<?> list = type(root, P + "lx4");
            Object actions = list.getConstructor(live, type(root, P + "ox4")).newInstance(data, cases);
            Class<?> control = type(root, P + "lx4$c");
            Object toggle = control.getConstructor(list).newInstance(actions);
            invoke(toggle, "c", new Class<?>[]{String.class}, desired);
            changed = true;
            Object request = invoke(toggle, "b", new Class<?>[0]);
            if (request == null) throw new IllegalStateException("Missing native request");

            final Object selectedStatus = status, oldValue = previous;
            final String videoId = key;
            final Pending ticket = new Pending(previous);
            final Class<?> unit = type(root, P + "qv4");
            final Object unitValue = field(unit, "a").get(null);
            final Class<?> callback = type(root, P + "tm1");
            pending.put(videoId, ticket);
            refresh(root, button);
            Object success = callback(root, callback, unitValue, new Runnable() {
                @Override public void run() {
                    if (pending.get(videoId) != ticket) return;
                    pending.remove(videoId);
                    refresh(root, button);
                }
            });
            Object failure = callback(root, callback, unitValue, new Runnable() {
                @Override public void run() {
                    if (pending.get(videoId) != ticket) return;
                    try { field(selectedStatus, "w").set(selectedStatus, oldValue); }
                    catch (Throwable ignored) {}
                    pending.remove(videoId);
                    refresh(root, button);
                    Toast.makeText(root.getContext(), "ar".equals(Locale.getDefault().getLanguage())
                            ? "\u062a\u0639\u0630\u0631 \u062a\u062d\u062f\u064a\u062b \u0627\u0644\u0642\u0627\u0626\u0645\u0629" : "Could not update watch later", Toast.LENGTH_SHORT).show();
                }
            });
            // Same native ViewModel Rx subscription/lifecycle used by the details action.
            invoke(vm, "b", new Class<?>[]{type(root, P + "f74"), callback, callback}, request, success, failure);
            // The native VM may dispose a request on navigation. Do not leave its
            // recycled banner ID permanently disabled if no callback is delivered.
            new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(new Runnable() {
                @Override public void run() {
                    if (pending.get(videoId) != ticket) return;
                    pending.remove(videoId);
                    try { field(selectedStatus, "w").set(selectedStatus, oldValue); } catch (Throwable ignored) {}
                    refresh(root, button);
                }
            }, 60000L);
        } catch (Throwable e) {
            if (changed && status != null) {
                try { field(status, "w").set(status, previous); } catch (Throwable ignored) {}
            }
            if (key != null) pending.remove(key);
            refresh(root, button);
            log(root, "watch later", e);
        }
    }

    private static Object callback(View root, Class<?> callback, final Object unit, final Runnable action) {
        return Proxy.newProxyInstance(callback.getClassLoader(), new Class<?>[]{callback}, new InvocationHandler() {
            @Override public Object invoke(Object proxy, Method method, Object[] args) {
                String name = method.getName();
                if ("invoke".equals(name)) {
                    // The native VM normally dispatches callbacks on main; always update UI there.
                    if (android.os.Looper.myLooper() == android.os.Looper.getMainLooper()) action.run();
                    else new android.os.Handler(android.os.Looper.getMainLooper()).post(action);
                    return unit;
                }
                if ("hashCode".equals(name)) return System.identityHashCode(proxy);
                if ("equals".equals(name)) return args != null && args.length == 1 && proxy == args[0];
                if ("toString".equals(name)) return "BannerWatchLaterCallback";
                return null;
            }
        });
    }

    private static String id(Object model) throws Exception {
        Object value = field(model, "nb").get(model);
        return value == null ? "" : String.valueOf(value);
    }
    private static Class<?> type(View view, String name) throws Exception {
        return Class.forName(name, false, view.getClass().getClassLoader());
    }
    private static Field field(Object object, String name) throws Exception {
        Class<?> cls = object instanceof Class<?> ? (Class<?>) object : object.getClass();
        while (cls != null) {
            try { Field f = cls.getDeclaredField(name); f.setAccessible(true); return f; }
            catch (NoSuchFieldException ignored) { cls = cls.getSuperclass(); }
        }
        throw new NoSuchFieldException(name);
    }
    private static Object invoke(Object target, String name, Class<?>[] types, Object... args) throws Exception {
        Method m = target.getClass().getMethod(name, types); m.setAccessible(true); return m.invoke(target, args);
    }
    private static void log(View root, String action, Throwable t) {
        try { DebugLog.log(root.getContext(), "Banner40: " + action + " " + t.getClass().getSimpleName()); }
        catch (Throwable ignored) {}
    }
}
