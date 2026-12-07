package app.morphe.extension.ghome.events;

import android.content.Context;

import java.io.File;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import app.morphe.extension.ghome.settings.Settings;
import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.Utils;

/**
 * Adds events saved on this device, that Google no longer lists, to the Activity tab: each page of
 * history items from Google gets copies of one of its camera event items for the saved events in
 * its time span. Field names are from Google Home 4.39.10.1 (HistoryEvent: b id, c start millis,
 * e title, f subtitle, h thumbnail, j camera data).
 */
@SuppressWarnings("unused")
public final class ActivityRows {
    private static final String PREFIX = "morphe-";
    /** The page (by its newest item) each saved event was added to before its own day's start. */
    private static final java.util.Map<String, Long> earlyOwner = new java.util.concurrent.ConcurrentHashMap<>();

    private static final ThreadLocal<Boolean> checkingLocal = new ThreadLocal<>();

    /** Injection point. Called with the history item whose time is checked against the page's window. */
    public static void checking(Object item) {
        boolean local = false;
        try {
            Object id = get(item, "b");
            local = id instanceof String && ((String) id).startsWith(PREFIX);
        } catch (Exception ignored) {
        }
        checkingLocal.set(local);
    }

    /** Injection point. Saved items are kept even outside the window Google returned. */
    public static boolean keep(boolean inWindow) {
        return inWindow || Boolean.TRUE.equals(checkingLocal.get());
    }

    /** Injection point. Called with each page of history items. Returns the list to use. */
    public static Object merge(Object items) {
        try {
            if (!(items instanceof List) || !Settings.SHOW_SAVED_EVENTS.get()) return items;
            List<?> list = (List<?>) items;
            Context context = Utils.getContext();
            if (list.isEmpty() || context == null) return items;

            Object template = null;
            long min = Long.MAX_VALUE, max = Long.MIN_VALUE;
            Set<String> ids = new HashSet<>();
            Set<Long> seconds = new HashSet<>();
            for (Object item : list) {
                Object id = get(item, "b");
                if (id instanceof String) ids.add((String) id);
                long time = (Long) get(item, "c");
                seconds.add(time / 1000);
                min = Math.min(min, time);
                max = Math.max(max, time);
                if (template == null && get(item, "j") != null && get(item, "h") != null) template = item;
            }
            if (template == null) return items;
            Calendar day = Calendar.getInstance();
            day.setTimeInMillis(min);
            day.set(Calendar.HOUR_OF_DAY, 0);
            day.set(Calendar.MINUTE, 0);
            day.set(Calendar.SECOND, 0);
            day.set(Calendar.MILLISECOND, 0);
            long from = day.getTimeInMillis();

            List<Object> merged = new ArrayList<>(list);
            for (SavedEvent event : EventStore.saved(context)) {
                if (event.startMillis < from || event.startMillis > max) continue;
                if (!LocalRows.isLocal(event.sessionId) && EventSaver.listedByApp(event.sessionId)) continue;
                // Google lists it: an item at about the same start time.
                if (LocalRows.near(seconds, event.startMillis / 1000)) continue;
                String id = PREFIX + event.sessionId;
                if (ids.contains(id)) continue;
                // Between the page's oldest item and its day's start, the next (older) page covers the
                // same time: the event goes on the first page that takes it.
                if (event.startMillis < min && earlyOwner.putIfAbsent(id, max) != null && earlyOwner.get(id) != max) continue;
                merged.add(item(template, event, id));
            }
            if (merged.size() == list.size()) return items;
            merged.sort((a, b) -> {
                try {
                    return Long.compare((Long) get(b, "c"), (Long) get(a, "c"));
                } catch (Exception ex) {
                    return 0;
                }
            });
            return merged;
        } catch (Exception ex) {
            Logger.printException(() -> "ActivityRows failure", ex);
            return items;
        }
    }

    private static Object item(Object template, SavedEvent event, String id) throws Exception {
        Object item = copy(template);
        set(item, "b", id);
        set(item, "c", event.startMillis);
        set(item, "e", event.title == null || event.title.isEmpty() ? get(template, "e") : event.title);
        // Subtitle: "8:00 AM · Living room" (the template's place).
        String subtitle = (String) get(template, "f");
        String place = subtitle != null && subtitle.contains(" · ") ? subtitle.substring(subtitle.indexOf(" · ")) : "";
        set(item, "f", android.text.format.DateFormat.getTimeFormat(Utils.getContext())
                .format(new java.util.Date(event.startMillis)) + place);
        Object thumbnail = get(template, "h");
        File image = event.image();
        if (thumbnail != null) {
            Object local = copy(thumbnail);
            for (Field field : thumbnail.getClass().getDeclaredFields()) {
                if (field.getType() == String.class && !Modifier.isStatic(field.getModifiers())) {
                    field.setAccessible(true);
                    field.set(local, image.isFile() ? "file://" + image.getPath() : "");
                }
            }
            set(item, "h", local);
        }
        // Not the template's video preview (q): the thumbnail (h), which bound() fills in.
        Object preview = get(template, "q");
        if (preview != null) set(item, "q", get(preview.getClass(), "a"));
        // Tapping opens the camera at this event, not the template's.
        Object camera = get(template, "j");
        if (camera != null) set(item, "j", atEvent(camera, event));
        return item;
    }

    /**
     * A copy of the item's camera data (azvt) whose camera item (f.c[0], azvz) starts at the event:
     * its start f (seconds, nanos) and duration j.
     */
    private static Object atEvent(Object camera, SavedEvent event) throws Exception {
        Class<?> message = Class.forName("brfi", true, camera.getClass().getClassLoader());
        Object defaultInstance = get(camera.getClass(), "a");
        byte[] bytes = (byte[]) camera.getClass().getMethod("toByteArray").invoke(camera);
        Object copy = message.getMethod("parseFrom", message, byte[].class).invoke(null, defaultInstance, bytes);
        Object devices = get(copy, "f");
        List<?> items = devices == null ? null : (List<?>) get(devices, "c");
        if (items == null || items.isEmpty()) return camera;
        Object item = items.get(0);
        Object start = get(item, "f");
        Object length = get(item, "j");
        if (start == null || length == null) return camera;
        set(start, "b", event.startMillis / 1000);
        set(start, "c", (int) (event.startMillis % 1000) * 1_000_000);
        long millis = Math.max(0, event.endMillis - event.startMillis);
        set(length, "b", millis / 1000);
        set(length, "c", (int) (millis % 1000) * 1_000_000);
        // The event the camera screen opens.
        set(item, "g", event.sessionId);
        return copy;
    }

    /** Injection point. A history item is being bound to its row: a saved item gets its saved image. */
    public static void bound(Object holder, Object item) {
        try {
            Object id = item == null ? null : get(item, "b");
            String sessionId = id instanceof String && ((String) id).startsWith(PREFIX)
                    ? ((String) id).substring(PREFIX.length()) : null;
            // After the bind, which sets the row's image loading.
            new android.os.Handler(android.os.Looper.getMainLooper()).post(() -> show(holder, sessionId));
        } catch (Exception ex) {
            Logger.printException(() -> "ActivityRows bound failure", ex);
        }
    }

    private static void show(Object holder, String sessionId) {
        try {
            SavedEvent event = sessionId == null ? null : EventStore.cached(sessionId);
            Object tile = null;
            for (Class<?> type = holder.getClass(); type != null && tile == null; type = type.getSuperclass()) {
                for (Field field : type.getDeclaredFields()) {
                    if (!field.getType().getName().endsWith("LauncherTile")) continue;
                    field.setAccessible(true);
                    tile = field.get(holder);
                }
            }
            Object clip = tile == null ? null : get(tile, "u");
            android.widget.ImageView image = clip == null ? null : (android.widget.ImageView) get(clip, "f");
            if (image == null) return;
            // Rows are reused: a row showing another item drops a pending saved image.
            if (event == null) {
                EventMarker.forgetImage(image);
                return;
            }
            EventMarker.showImage(image, event);
            // The app's load of the item's image never finishes: stop its loading animation (Clip.l).
            image.postDelayed(() -> {
                try {
                    clip.getClass().getMethod("l").invoke(clip);
                } catch (Exception ignored) {
                }
            }, 900);
        } catch (Exception ex) {
            Logger.printException(() -> "ActivityRows show failure", ex);
        }
    }

    private static Object get(Class<?> type, String name) throws Exception {
        Field field = type.getDeclaredField(name);
        field.setAccessible(true);
        return field.get(null);
    }

    private static Object get(Object object, String name) throws Exception {
        Field field = object.getClass().getDeclaredField(name);
        field.setAccessible(true);
        return field.get(object);
    }

    private static void set(Object object, String name, Object value) throws Exception {
        Field field = object.getClass().getDeclaredField(name);
        field.setAccessible(true);
        field.set(object, value);
    }

    private static Object copy(Object source) throws Exception {
        Class<?> unsafeClass = Class.forName("sun.misc.Unsafe");
        Field theUnsafe = unsafeClass.getDeclaredField("theUnsafe");
        theUnsafe.setAccessible(true);
        Object unsafe = theUnsafe.get(null);
        Object copy = unsafeClass.getMethod("allocateInstance", Class.class).invoke(unsafe, source.getClass());
        for (Class<?> type = source.getClass(); type != null && type != Object.class; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())) continue;
                field.setAccessible(true);
                field.set(copy, field.get(source));
            }
        }
        return copy;
    }
}
