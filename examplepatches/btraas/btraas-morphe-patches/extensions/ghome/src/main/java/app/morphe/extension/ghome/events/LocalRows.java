package app.morphe.extension.ghome.events;

import static app.morphe.extension.shared.StringRef.str;

import android.content.Context;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import app.morphe.extension.ghome.settings.Settings;
import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.Utils;

/**
 * Adds events saved on this device, that Google no longer lists, to the camera history list as the
 * app's own rows: a copy of a listed event (the app's Session and row classes) with the saved
 * event's details.
 */
@SuppressWarnings("unused")
public final class LocalRows {
    /** Sessions we made, by session id: they are not the app's, so they are not saved again. */
    private static final Set<String> made = new HashSet<>();

    /** The Sessions we made, by session id. */
    private static final java.util.Map<String, Object> sessions = new java.util.concurrent.ConcurrentHashMap<>();

    /**
     * Injection point. The event details sheet asks Google for its event by session id; Google no
     * longer has local events, so the sheet gets ours. Returns whether it was handled.
     */
    public static boolean openDetails(Object viewModel, String sessionId) {
        Object session = sessionId == null ? null : sessions.get(sessionId);
        if (session == null) return false;
        try {
            for (Method method : viewModel.getClass().getDeclaredMethods()) {
                Class<?>[] types = method.getParameterTypes();
                if (method.getName().equals("i") && types.length == 1 && types[0].isInstance(session)) {
                    method.setAccessible(true);
                    method.invoke(viewModel, session);
                    return true;
                }
            }
        } catch (Exception ex) {
            Logger.printException(() -> "LocalRows openDetails failure", ex);
        }
        return false;
    }

    static boolean isLocal(String sessionId) {
        synchronized (made) {
            return made.contains(sessionId);
        }
    }

    /** Injection point. Called with each new list of rows. Returns the list to show. */
    public static Object merge(Object rows) {
        try {
            if (!(rows instanceof List) || !Settings.SHOW_SAVED_EVENTS.get()) return rows;
            oldestAdded = Long.MAX_VALUE;
            List<?> list = (List<?>) rows;
            String deviceId = EventSaver.lastDeviceId();
            Context context = Utils.getContext();
            if (deviceId == null || context == null) return rows;

            // A listed event row to copy: the app's playable event row (start, end, Session, list).
            Object template = null;
            Set<String> listed = new HashSet<>();
            Set<Long> listedSeconds = new HashSet<>();
            long oldestStart = Long.MAX_VALUE;
            long now = System.currentTimeMillis();
            // Event rows, including the ones nested in group rows.
            List<Object> eventRows = new ArrayList<>();
            for (Object row : list) {
                if (sessionOf(row) != null) eventRows.add(row);
                eventRows.addAll(nestedRows(row));
                if (template == null && sessionOf(row) != null && rowConstructor(row.getClass()) != null) template = row;
            }
            for (Object row : eventRows) {
                if (LocalRows.isLocal(EventSaver.sessionId(sessionOf(row)))) continue;
                String id = EventSaver.sessionId(sessionOf(row));
                if (id != null) listed.add(id);
                long start = startOf(row);
                listedSeconds.add(start / 1000);
                // The oldest event Google listed (event rows only: placeholders have other times).
                if (start <= now && start > now - java.util.concurrent.TimeUnit.DAYS.toMillis(7)) oldestStart = Math.min(oldestStart, start);
            }
            if (template != null) {
                remember(context, template, sessionOf(template));
                zoneOffset = zoneOffset(sessionOf(template));
            } else {
                // Google lists no event (a quiet few hours): a row made from the remembered classes.
                template = madeTemplate(context);
                if (template == null) return rows;
                oldestStart = now;
            }
            Object templateSession = sessionOf(template);

            oldestStart = Math.min(oldestStart, EventSaver.oldestListed(deviceId));
            if (oldestStart == Long.MAX_VALUE) return rows;
            List<Object> local = new ArrayList<>();
            List<SavedEvent> saved = new ArrayList<>(EventStore.forDevice(context, deviceId));
            // Longest first, so a later copy of the same event (saved again under another id) is dropped.
            saved.sort((a, b) -> Long.compare(b.endMillis - b.startMillis, a.endMillis - a.startMillis));
            Set<Long> added = new HashSet<>();
            for (SavedEvent event : saved) {
                // Google lists everything newer than its oldest event: only older saved events are added.
                if (listed.contains(event.sessionId) || EventSaver.listedByApp(event.sessionId)) continue;
                if (event.startMillis >= oldestStart - 1000) continue;
                long second = event.startMillis / 1000;
                if (near(listedSeconds, second) || near(added, second)) continue;
                added.add(second);
                Object row = makeRow(template, templateSession, event);
                if (row != null) local.add(row);
            }
            if (local.isEmpty()) return rows;

            // After the oldest listed event, newest first (the list shows newest first).
            List<Object> merged = new ArrayList<>(list);
            int oldest = -1;
            // The list is newest first; older events are nested in group rows. After the last event
            // or group row, before the trailing placeholders.
            for (int i = 0; i < merged.size(); i++) {
                Object row = merged.get(i);
                if (sessionOf(row) != null && startOf(row) <= now || hasRowList(row)) oldest = i;
            }
            local.sort((a, b) -> Long.compare(startOf(b), startOf(a)));
            oldestAdded = startOf(local.get(local.size() - 1));
            merged.addAll(oldest + 1, local);
            return merged;
        } catch (Exception ex) {
            Logger.printException(() -> "LocalRows failure", ex);
            return rows;
        }
    }

    private static Object makeRow(Object template, Object templateSession, SavedEvent event) throws Exception {
        Class<?> sessionClass = templateSession.getClass();
        Object session = copy(templateSession);
        set(session, "sessionId", event.sessionId);
        String title = event.title == null || event.title.trim().isEmpty() ? str("morphe_ghome_event") : event.title;
        Object templateTitle = get(templateSession, "title");
        java.util.regex.Pattern time = java.util.regex.Pattern.compile("\\d{1,2}:\\d{2}");
        set(session, "title", title);
        set(session, "subtitle", subtitle(event));
        // Other string fields the row shows: the formatted time and length ("1:53 PM · 5 min"),
        // and a combined title ("Person · Activity or animal seen").
        for (Field field : allFields(sessionClass)) {
            if (field.getType() != String.class || Modifier.isStatic(field.getModifiers())) continue;
            field.setAccessible(true);
            Object value = field.get(session);
            if (!(value instanceof String) || value.equals(title)) continue;
            String text = (String) value;
            if (time.matcher(text).find() && text.contains(" · ")) field.set(session, subtitle(event));
            else if (text.contains(" · ") || text.equals(templateTitle)) field.set(session, title);
        }
        // Also enables the row's event info (3-dot) button. The sheet's download is blocked (EventDetails).
        set(session, "isDownloadAvailable", true);
        Object start = timestamp(get(templateSession, "startTimestamp"), event.startMillis);
        Object end = timestamp(get(templateSession, "endTimestamp"), event.endMillis);
        set(session, "startTimestamp", start);
        set(session, "endTimestamp", end);
        // No snapshot URLs: the row's thumbnail is set from the saved snapshot (EventMarker).
        Object url = get(templateSession, "snapshotImageUrl");
        if (url != null) {
            Object none = url.getClass().getConstructor(String.class).newInstance("Unresolvable");
            set(session, "snapshotImageUrl", none);
            set(session, "climaxSnapshotImageUrl", null);
        }
        synchronized (made) {
            made.add(event.sessionId);
        }
        sessions.put(event.sessionId, session);

        Constructor<?> constructor = rowConstructor(template.getClass());
        Class<?> instantClass = constructor.getParameterTypes()[0];
        Method ofEpochMilli = instantClass.getMethod("ofEpochMilli", long.class);
        return constructor.newInstance(ofEpochMilli.invoke(null, event.startMillis),
                ofEpochMilli.invoke(null, event.endMillis), session, new ArrayList<>());
    }

    private static final String TEMPLATE_PREFS = "morphe_ghome_rows";

    /** The row and Session class names: "row;session". Modified during patching. */
    private static String templateClasses() {
        return "";
    }

    /**
     * Remembers the row and Session classes, the Session's plain values (numbers, flags) and the
     * time zone difference, to make rows when Google lists no event.
     */
    private static void remember(Context context, Object row, Object session) {
        try {
            android.content.SharedPreferences prefs = context.getSharedPreferences(TEMPLATE_PREFS, Context.MODE_PRIVATE);
            StringBuilder values = new StringBuilder();
            for (Field field : allFields(session.getClass())) {
                if (Modifier.isStatic(field.getModifiers()) || !field.getType().isPrimitive()) continue;
                field.setAccessible(true);
                values.append(field.getName()).append('=').append(field.get(session)).append(';');
            }
            String rowClass = row.getClass().getName();
            String sessionClass = session.getClass().getName();
            if (rowClass.equals(prefs.getString("row", null)) && sessionClass.equals(prefs.getString("session", null))
                    && values.toString().equals(prefs.getString("values", null))) return;
            prefs.edit().putString("row", rowClass).putString("session", sessionClass)
                    .putString("values", values.toString()).putLong("zone", zoneOffset(session)).apply();
        } catch (Exception ex) {
            Logger.printException(() -> "LocalRows remember failure", ex);
        }
    }

    /** A row like the app's, with an empty Session, from the remembered classes; or null. */
    private static Object madeTemplate(Context context) {
        try {
            android.content.SharedPreferences prefs = context.getSharedPreferences(TEMPLATE_PREFS, Context.MODE_PRIVATE);
            String[] patched = templateClasses().split(";");
            String rowName = prefs.getString("row", patched.length == 2 ? patched[0] : null);
            String sessionName = prefs.getString("session", patched.length == 2 ? patched[1] : null);
            if (rowName == null || sessionName == null) return null;
            ClassLoader loader = context.getClassLoader();
            Class<?> sessionClass = Class.forName(sessionName, true, loader);
            Constructor<?> constructor = rowConstructor(Class.forName(rowName, true, loader));
            if (constructor == null || constructor.getParameterTypes()[2] != sessionClass) return null;
            java.util.Map<String, String> values = new java.util.HashMap<>();
            for (String pair : prefs.getString("values", "").split(";")) {
                int split = pair.indexOf('=');
                if (split > 0) values.put(pair.substring(0, split), pair.substring(split + 1));
            }

            Class<?> unsafeClass = Class.forName("sun.misc.Unsafe");
            Field theUnsafe = unsafeClass.getDeclaredField("theUnsafe");
            theUnsafe.setAccessible(true);
            Object session = unsafeClass.getMethod("allocateInstance", Class.class).invoke(theUnsafe.get(null), sessionClass);
            for (Field field : allFields(sessionClass)) {
                if (Modifier.isStatic(field.getModifiers())) continue;
                field.setAccessible(true);
                Class<?> type = field.getType();
                String value = values.get(field.getName());
                if (type == int.class) field.setInt(session, value == null ? 0 : Integer.parseInt(value));
                else if (type == long.class) field.setLong(session, value == null ? 0 : Long.parseLong(value));
                else if (type == double.class) field.setDouble(session, value == null ? 0 : Double.parseDouble(value));
                else if (type == float.class) field.setFloat(session, value == null ? 0 : Float.parseFloat(value));
                else if (type == boolean.class) field.setBoolean(session, Boolean.parseBoolean(value));
                else if (type == String.class) field.set(session, "");
                else if (type == List.class) field.set(session, new ArrayList<>());
                else if (type == Set.class) field.set(session, new HashSet<>());
                else if (type == java.util.Map.class) field.set(session, new java.util.HashMap<>());
                else if (!type.isPrimitive()) field.set(session, defaultOf(type));
            }
            Class<?> instantClass = constructor.getParameterTypes()[0];
            Object now = instantClass.getMethod("ofEpochMilli", long.class).invoke(null, System.currentTimeMillis());
            zoneOffset = prefs.getLong("zone", 0);
            return constructor.newInstance(now, now, session, new ArrayList<>());
        } catch (Throwable ex) {
            Logger.printException(() -> "LocalRows template failure", ex);
            return null;
        }
    }

    /** A protobuf message's default instance (its static field of its own type), a URL holder, or null. */
    private static Object defaultOf(Class<?> type) {
        try {
            for (Field field : type.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers()) && field.getType() == type) {
                    field.setAccessible(true);
                    Object value = field.get(null);
                    if (value != null) return value;
                }
            }
            // Not the platform's (an Intent): only the app's own URL holder.
            if (!type.getName().startsWith("android.") && !type.isInterface() && !Modifier.isAbstract(type.getModifiers())) {
                return type.getConstructor(String.class).newInstance("Unresolvable");
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    /** The start of the oldest row added to the list last shown, or Long.MAX_VALUE. */
    private static volatile long oldestAdded = Long.MAX_VALUE;

    /**
     * Injection point. The list makes a day section only for the days of Google's history window
     * (from this first day to today): older added rows would be dropped. Returns the day of the
     * oldest added row when earlier. The date is a (desugared) LocalDate.
     */
    public static Object firstDay(Object date) {
        try {
            long oldest = oldestAdded;
            if (date == null || oldest == Long.MAX_VALUE) return date;
            // The home's day of the row: rows are shown in the home's time zone.
            long local = oldest + java.util.TimeZone.getDefault().getOffset(oldest) + zoneOffset;
            long day = Math.floorDiv(local, 86_400_000L);
            long first = (long) date.getClass().getMethod("toEpochDay").invoke(date);
            if (day >= first) return date;
            return date.getClass().getMethod("ofEpochDay", long.class).invoke(null, day);
        } catch (Exception ex) {
            Logger.printException(() -> "LocalRows firstDay failure", ex);
            return date;
        }
    }

    /** Difference between the home's time zone (the app's rows) and the phone's, in millis. */
    private static volatile long zoneOffset;

    /** From a listed row: its subtitle's time ("4:28 PM · ...") against its start. */
    private static long zoneOffset(Object session) {
        try {
            long start = startOf(session, true);
            for (Field field : allFields(session.getClass())) {
                if (field.getType() != String.class || Modifier.isStatic(field.getModifiers())) continue;
                field.setAccessible(true);
                Object value = field.get(session);
                if (!(value instanceof String) || !((String) value).contains(" · ")) continue;
                java.util.regex.Matcher m = java.util.regex.Pattern.compile("(\\d{1,2}):(\\d{2})\\s*([AaPp])?").matcher((String) value);
                if (!m.find()) continue;
                int hour = Integer.parseInt(m.group(1)) % (m.group(3) == null ? 24 : 12);
                if (m.group(3) != null && Character.toUpperCase(m.group(3).charAt(0)) == 'P') hour += 12;
                java.util.Calendar local = java.util.Calendar.getInstance();
                local.setTimeInMillis(start);
                int minutes = (hour * 60 + Integer.parseInt(m.group(2)))
                        - (local.get(java.util.Calendar.HOUR_OF_DAY) * 60 + local.get(java.util.Calendar.MINUTE));
                if (minutes > 12 * 60) minutes -= 24 * 60;
                if (minutes < -12 * 60) minutes += 24 * 60;
                return (long) Math.round(minutes / 15f) * 15 * 60_000L;
            }
        } catch (Exception ignored) {
        }
        return 0;
    }

    /** Whether the set has a second within 2 of this one. */
    static boolean near(Set<Long> seconds, long second) {
        for (long d = -2; d <= 2; d++) if (seconds.contains(second + d)) return true;
        return false;
    }

    /** Event rows nested in a group row. */
    private static List<Object> nestedRows(Object row) {
        List<Object> nested = new ArrayList<>();
        for (Field field : allFields(row.getClass())) {
            if (!List.class.isAssignableFrom(field.getType()) || Modifier.isStatic(field.getModifiers())) continue;
            try {
                field.setAccessible(true);
                Object value = field.get(row);
                if (!(value instanceof List)) continue;
                for (Object child : (List<?>) value) {
                    if (child != null && sessionOf(child) != null) nested.add(child);
                }
            } catch (IllegalAccessException ignored) {
            }
        }
        return nested;
    }

    private static boolean hasRowList(Object row) {
        for (Field field : allFields(row.getClass())) {
            if (List.class.isAssignableFrom(field.getType()) && !Modifier.isStatic(field.getModifiers())) {
                try {
                    field.setAccessible(true);
                    Object value = field.get(row);
                    if (value instanceof List && !((List<?>) value).isEmpty()
                            && sessionOf(((List<?>) value).get(0)) != null) return true;
                } catch (IllegalAccessException ignored) {
                }
            }
        }
        return false;
    }

    /** Like the app's row subtitle: "8:00 AM · 1 min 26 sec". */
    private static String subtitle(SavedEvent event) {
        Context context = Utils.getContext();
        int flags = android.text.format.DateUtils.FORMAT_SHOW_TIME;
        if (!android.text.format.DateUtils.isToday(event.startMillis)) {
            flags |= android.text.format.DateUtils.FORMAT_SHOW_DATE | android.text.format.DateUtils.FORMAT_ABBREV_MONTH;
        }
        String time = android.text.format.DateUtils.formatDateTime(context, event.startMillis + zoneOffset, flags);
        long seconds = Math.max(0, (event.endMillis - event.startMillis) / 1000);
        String length = seconds < 60 ? str("morphe_ghome_length_seconds", seconds)
                : seconds % 60 == 0 ? str("morphe_ghome_length_minutes", seconds / 60)
                : str("morphe_ghome_length_minutes_seconds", seconds / 60, seconds % 60);
        return time + " · " + length;
    }

    /** The row class's (Instant start, Instant end, Session, List) constructor, or null. */
    private static Constructor<?> rowConstructor(Class<?> rowClass) {
        for (Constructor<?> constructor : rowClass.getDeclaredConstructors()) {
            Class<?>[] types = constructor.getParameterTypes();
            if (types.length == 4 && types[0].getName().endsWith("time.Instant") && types[1] == types[0]
                    && types[3] == List.class && hasSessionFields(types[2])) {
                constructor.setAccessible(true);
                return constructor;
            }
        }
        return null;
    }

    private static boolean hasSessionFields(Class<?> type) {
        String name = EventSaver.field("sessionId");
        if (name == null) return false;
        try {
            return type.getDeclaredField(name).getType() == String.class;
        } catch (NoSuchFieldException ex) {
            return false;
        }
    }

    /** The row's Session: its field of the Session class. */
    private static Object sessionOf(Object row) {
        if (row == null) return null;
        for (Field field : allFields(row.getClass())) {
            if (Modifier.isStatic(field.getModifiers()) || !hasSessionFields(field.getType())) continue;
            try {
                field.setAccessible(true);
                return field.get(row);
            } catch (IllegalAccessException ignored) {
            }
        }
        return null;
    }

    private static long startOf(Object row) {
        return startOf(row, false);
    }

    private static long startOf(Object row, boolean isSession) {
        try {
            Object session = isSession ? row : sessionOf(row);
            Object timestamp = get(session, "startTimestamp");
            for (Field field : allFields(timestamp.getClass())) {
                if (field.getType() == long.class && !Modifier.isStatic(field.getModifiers())) {
                    field.setAccessible(true);
                    return field.getLong(timestamp) * 1000;
                }
            }
        } catch (Exception ignored) {
        }
        return 0;
    }

    /** A copy of a protobuf Timestamp (seconds: its long field, nanos: its int field). */
    private static Object timestamp(Object template, long millis) throws Exception {
        Object copy = copy(template);
        for (Field field : allFields(copy.getClass())) {
            if (Modifier.isStatic(field.getModifiers())) continue;
            field.setAccessible(true);
            if (field.getType() == long.class) field.setLong(copy, millis / 1000);
            else if (field.getType() == int.class && field.getName().length() == 1) field.setInt(copy, (int) (millis % 1000) * 1_000_000);
        }
        return copy;
    }

    private static Object get(Object session, String label) throws Exception {
        Field field = sessionField(session.getClass(), label);
        return field == null ? null : field.get(session);
    }

    private static void set(Object session, String label, Object value) throws Exception {
        Field field = sessionField(session.getClass(), label);
        if (field != null) field.set(session, value);
    }

    private static Field sessionField(Class<?> type, String label) throws NoSuchFieldException {
        String name = EventSaver.field(label);
        if (name == null) return null;
        Field field = type.getDeclaredField(name);
        field.setAccessible(true);
        return field;
    }

    /** A field-by-field copy, made without a constructor. */
    private static Object copy(Object source) throws Exception {
        Class<?> unsafeClass = Class.forName("sun.misc.Unsafe");
        Field theUnsafe = unsafeClass.getDeclaredField("theUnsafe");
        theUnsafe.setAccessible(true);
        Object unsafe = theUnsafe.get(null);
        Object copy = unsafeClass.getMethod("allocateInstance", Class.class).invoke(unsafe, source.getClass());
        for (Field field : allFields(source.getClass())) {
            if (Modifier.isStatic(field.getModifiers())) continue;
            field.setAccessible(true);
            field.set(copy, field.get(source));
        }
        return copy;
    }

    private static List<Field> allFields(Class<?> type) {
        List<Field> fields = new ArrayList<>();
        for (Class<?> current = type; current != null && current != Object.class; current = current.getSuperclass()) {
            for (Field field : current.getDeclaredFields()) fields.add(field);
        }
        return fields;
    }
}
