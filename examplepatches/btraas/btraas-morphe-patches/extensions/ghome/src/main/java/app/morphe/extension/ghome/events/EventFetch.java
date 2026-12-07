package app.morphe.extension.ghome.events;

import android.content.Context;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

import app.morphe.extension.ghome.settings.CameraSettings;
import app.morphe.extension.shared.Logger;

/**
 * Makes the app fetch its cameras' recent events without its UI (for BackgroundSaver). It asks
 * Google for each camera's timeline of the last 3 hours, as the camera screen does, and turns the
 * periods into the app's events (Session), which EventSaver saves as usual.
 *
 * Names are from Google Home 4.39.10.1: the app's singleton component (loo, from the Application's
 * lC()), its CameraService client (atvx, loo.ad), ListTimelinePeriods (ajid.b), the period to
 * event converter (nvs.b with oaz), the clip downloader (nzu) and the image token helper (alsw).
 */
public final class EventFetch {
    private static final String CAMERAS = "morphe_ghome_known_cameras";
    private static final long WINDOW_MILLIS = TimeUnit.HOURS.toMillis(3);

    /** Remembers a camera seen in the app, for fetching while the app is closed. */
    static void remember(Context context, String deviceId) {
        if (context == null || deviceId == null || deviceId.isEmpty()) return;
        android.content.SharedPreferences prefs = context.getSharedPreferences(CAMERAS, Context.MODE_PRIVATE);
        Set<String> known = prefs.getStringSet("ids", Collections.emptySet());
        if (known.contains(deviceId)) return;
        Set<String> updated = new HashSet<>(known);
        updated.add(deviceId);
        prefs.edit().putStringSet("ids", updated).apply();
    }

    /** Whether the id is a camera seen in the app (an id its events carry). */
    public static boolean known(Context context, String deviceId) {
        return context.getSharedPreferences(CAMERAS, Context.MODE_PRIVATE)
                .getStringSet("ids", Collections.emptySet()).contains(deviceId);
    }

    /** Whether a known camera saves events or clips. */
    static boolean anySaving(Context context) {
        for (String deviceId : context.getSharedPreferences(CAMERAS, Context.MODE_PRIVATE)
                .getStringSet("ids", Collections.emptySet())) {
            if (CameraSettings.keepEventHistory(deviceId) || CameraSettings.saveEventVideos(deviceId)) return true;
        }
        return false;
    }

    /** Fetches the last 3 hours of events of each camera with saving on. Blocks; background thread. */
    static void fetch(Context context) {
        Set<String> cameras = context.getSharedPreferences(CAMERAS, Context.MODE_PRIVATE)
                .getStringSet("ids", Collections.emptySet());
        if (cameras.isEmpty()) return;
        Object component;
        try {
            component = component(context);
            // The clip downloader's constructor hands it to EventSaver (setDownloader).
            downloader(component);
        } catch (Exception ex) {
            Logger.printException(() -> "EventFetch setup failure", ex);
            return;
        }
        for (String deviceId : cameras) {
            if (!CameraSettings.keepEventHistory(deviceId) && !CameraSettings.saveEventVideos(deviceId)) continue;
            try {
                int count = fetchCamera(context, component, deviceId);
                Logger.printDebug(() -> "EventFetch " + count + " events");
            } catch (Exception ex) {
                Logger.printInfo(() -> "EventFetch failure for " + deviceId, ex);
            }
        }
    }

    /** Fetches the camera's last 3 hours: as far back as Google lists events without Nest Aware. */
    private static int fetchCamera(Context context, Object component, String deviceId) throws Exception {
        long now = System.currentTimeMillis();
        return fetchRange(context, component, deviceId, now - WINDOW_MILLIS, now);
    }

    private static int fetchRange(Context context, Object component, String deviceId, long startMillis,
                                  long endMillis) throws Exception {
        ClassLoader loader = component.getClass().getClassLoader();
        Object client = provide(component, "ad");
        Object timeline = Class.forName("ajid", true, loader).getConstructor(Object.class).newInstance(client);

        Class<?> instant = Class.forName("j$.time.Instant", true, loader);
        Class<?> duration = Class.forName("j$.time.Duration", true, loader);
        Object start = instant.getMethod("ofEpochMilli", long.class).invoke(null, startMillis);
        Object end = instant.getMethod("ofEpochMilli", long.class).invoke(null, endMillis);
        Object range = Class.forName("ajqy", true, loader)
                .getConstructor(instant, instant, int.class, String.class, boolean.class, boolean.class, boolean.class)
                .newInstance(start, end, 0, "", false, true, false);
        Object timeout = duration.getMethod("ofSeconds", long.class).invoke(null, 30L);

        // ajid.b is a suspend function: our continuation gets the response (or a failure).
        Class<?> continuationClass = Class.forName("bwkd", true, loader);
        Object emptyContext = Class.forName("bwki", true, loader).getField("a").get(null);
        CompletableFuture<Object> result = new CompletableFuture<>();
        Object continuation = Proxy.newProxyInstance(loader, new Class<?>[]{continuationClass}, (proxy, method, args) -> {
            switch (method.getName()) {
                case "getContext":
                    return emptyContext;
                case "resumeWith":
                    result.complete(args[0]);
                    return null;
                case "hashCode":
                    return System.identityHashCode(proxy);
                case "equals":
                    return proxy == args[0];
                case "toString":
                    return "MorpheContinuation";
                default:
                    return null;
            }
        });
        Method list = null;
        for (Method method : timeline.getClass().getMethods()) {
            Class<?>[] types = method.getParameterTypes();
            if (method.getName().equals("b") && types.length == 4 && types[0] == String.class
                    && types[3] == continuationClass) list = method;
        }
        if (list == null) throw new NoSuchMethodException("ajid.b");
        Object returned = list.invoke(timeline, deviceId, range, timeout, continuation);
        Class<?> responseClass = Class.forName("azbk", true, loader);
        Object response = responseClass.isInstance(returned) ? returned : result.get(45, TimeUnit.SECONDS);
        if (!responseClass.isInstance(response)) throw new IllegalStateException("No timeline: " + response);

        // Each period becomes an event (Session); creating one saves it (EventSaver.onSession).
        List<?> periods = (List<?>) responseClass.getField("c").get(response);
        Object converter = Class.forName("nvs", true, loader)
                .getConstructor(Class.forName("bwkh", true, loader), Class.forName("oaz", true, loader), String.class)
                .newInstance(null, sessionConverter(context, component), deviceId);
        Method toEvent = null;
        for (Method method : converter.getClass().getMethods()) {
            if (method.getName().equals("b") && method.getParameterTypes().length == 2
                    && method.getParameterTypes()[1] == List.class) toEvent = method;
        }
        if (toEvent == null) throw new NoSuchMethodException("nvs.b");
        int count = 0;
        for (Object period : periods) {
            try {
                toEvent.invoke(converter, period, Collections.emptyList());
                count++;
            } catch (Exception ignored) {
                // Periods without an event (recording gaps).
            }
        }
        return count;
    }

    /** oaz(Context, lot.cz(), loo.D): the app's event (Session) builder. */
    private static Object sessionConverter(Context context, Object component) throws Exception {
        ClassLoader loader = component.getClass().getClassLoader();
        Method set = Class.forName("lot", true, loader).getDeclaredMethod("cz");
        set.setAccessible(true);
        Class<?> oaz = Class.forName("oaz", true, loader);
        for (Constructor<?> constructor : oaz.getConstructors()) {
            if (constructor.getParameterTypes().length == 3) {
                return constructor.newInstance(context, set.invoke(null), provide(component, "D"));
            }
        }
        throw new NoSuchMethodException("oaz");
    }

    private static volatile Object downloader;

    /** nzu: the app's clip downloader, built as the component builds it. */
    private static Object downloader(Object component) throws Exception {
        if (downloader != null) return downloader;
        ClassLoader loader = component.getClass().getClassLoader();
        Object graph = field(component, "a");
        Class<?> nzu = Class.forName("nzu", true, loader);
        for (Constructor<?> constructor : nzu.getConstructors()) {
            if (constructor.getParameterTypes().length == 8) {
                downloader = constructor.newInstance(provide(graph, "cb"), provide(component, "eR"),
                        provide(component, "cv"), provide(component, "cT"), provide(component, "N"),
                        provide(component, "cZ"), provide(component, "n"), provide(component, "c"));
                return downloader;
            }
        }
        throw new NoSuchMethodException("nzu");
    }

    /**
     * The app's own Authorization header for an image loader URL's headers (its account and token
     * markers): alsw(loo.G, loo.E).a(headers). Null if unavailable.
     */
    @SuppressWarnings("unchecked")
    static String authorization(Context context, Map<String, String> markers) {
        try {
            Object component = component(context);
            ClassLoader loader = component.getClass().getClassLoader();
            Class<?> alsw = Class.forName("alsw", true, loader);
            Object helper = null;
            for (Constructor<?> constructor : alsw.getConstructors()) {
                if (constructor.getParameterTypes().length == 2) {
                    helper = constructor.newInstance(provide(component, "G"), provide(component, "E"));
                }
            }
            if (helper == null) return null;
            Map<String, String> headers = (Map<String, String>) alsw.getMethod("a", Map.class).invoke(helper, markers);
            return headers == null ? null : headers.get("Authorization");
        } catch (Exception ex) {
            Logger.printInfo(() -> "EventFetch authorization failure", ex);
            return null;
        }
    }

    /** The app's singleton component: ((btmy) application).lC(). */
    private static Object component(Context context) throws Exception {
        Object application = context.getApplicationContext();
        Method get = null;
        for (Class<?> type = application.getClass(); type != null && get == null; type = type.getSuperclass()) {
            for (Method method : type.getDeclaredMethods()) {
                if (method.getName().equals("lC") && method.getParameterTypes().length == 0) get = method;
            }
        }
        if (get == null) throw new NoSuchMethodException("lC");
        get.setAccessible(true);
        return get.invoke(application);
    }

    /** A component field's provider (btng), and its value. */
    private static Object provide(Object owner, String name) throws Exception {
        Object provider = field(owner, name);
        Method get = provider.getClass().getMethod("a");
        get.setAccessible(true);
        return get.invoke(provider);
    }

    private static Object field(Object owner, String name) throws Exception {
        Field field = owner.getClass().getDeclaredField(name);
        field.setAccessible(true);
        return field.get(owner);
    }
}
