package app.morphe.extension.mapsautomotive.patches;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Which of Maps' features Google turns on or off on this car, for the problem report (part of the core patch).
 * <p>
 * Google's server sends Maps groups of settings ("client parameters"), one message class per group. Maps loads a group
 * the first time it needs it, and again after Google sent new ones; the patch passes each loaded message to
 * {@link #loaded}. The report lists, per group, the names of the switches (boolean fields) that are on. The names are
 * those of this Maps build, so they are read together with its version. The values are Google's, before the patches of
 * this app change what Maps reads. Only on and off is reported, no text and no number.
 */
@SuppressWarnings("unused")
public final class GoogleFlags {
    private static final String TAG = "MorpheGoogleFlags";
    /** The report cuts a text at 256 characters. */
    private static final int MAX_LINE = 240, MAX_LINES = 400;

    /** The last message of each group. Maps holds the same ones. */
    private static final Map<Class<?>, Object> groups = new ConcurrentHashMap<>();
    /** The lines of the messages read before, by message: a message never changes. */
    private static final Map<Class<?>, Group> read = new ConcurrentHashMap<>();
    private static volatile boolean failed;

    private GoogleFlags() {
    }

    private static final class Group {
        final Object message;
        /** The switches that are on. */
        final List<String> on = new ArrayList<>();
        int switches;
        /** Google sent nothing for this group: every value is the app's own default. */
        boolean defaults;

        Group(Object message) {
            this.message = message;
        }
    }

    /** Injection point: Maps loaded a group. In Maps' lock, so it only keeps the message. */
    public static void loaded(Object message) {
        if (message != null) groups.put(message.getClass(), message);
    }

    /** For the problem report (main process). "on": lines of "group: names". "defaults": groups Google sent nothing for. */
    static JSONObject report() throws JSONException {
        JSONArray on = new JSONArray(), defaults = new JSONArray();
        int switches = 0, unread = 0;
        List<String> untouched = new ArrayList<>();
        for (Map.Entry<String, Object> entry : sorted().entrySet()) {
            Group group;
            try {
                group = group(entry.getValue());
            } catch (Throwable error) {
                unread++;
                if (!failed) {
                    failed = true;
                    ReportLog.w(TAG, "group " + entry.getKey() + " not read", error);
                }
                continue;
            }
            switches += group.switches;
            if (group.defaults) untouched.add(entry.getKey());
            else if (group.switches > 0) addLines(on, entry.getKey() + " (" + group.switches + "):", group.on);
        }
        addLines(defaults, "", untouched);
        return new JSONObject()
                .put("groups", groups.size())
                .put("switches", switches)
                .put("unread", unread)
                .put("on", on)
                .put("defaults", defaults);
    }

    private static Map<String, Object> sorted() {
        Map<String, Object> sorted = new TreeMap<>();
        for (Map.Entry<Class<?>, Object> entry : groups.entrySet()) sorted.put(entry.getKey().getName(), entry.getValue());
        return sorted;
    }

    // A long list goes on in further lines that start the same.
    private static void addLines(JSONArray lines, String start, List<String> names) {
        StringBuilder line = new StringBuilder(start);
        for (String name : names) {
            if (line.length() + 1 + name.length() > MAX_LINE) {
                if (lines.length() < MAX_LINES) lines.put(line.toString());
                line = new StringBuilder(start);
            }
            if (line.length() > 0) line.append(' ');
            line.append(name);
        }
        if (line.length() > 0 && lines.length() < MAX_LINES) lines.put(line.toString());
    }

    private static Group group(Object message) throws IllegalAccessException {
        Class<?> type = message.getClass();
        Group known = read.get(type);
        if (known != null && known.message == message) return known;
        Group group = new Group(message);
        Object standard = null;
        for (Field field : type.getDeclaredFields()) {
            // Two groups have a private field that no code of Maps reads.
            if (!Modifier.isPublic(field.getModifiers())) continue;
            boolean constant = Modifier.isStatic(field.getModifiers());
            if (constant) {
                // The group's one instance without any value.
                if (field.getType() == type) standard = field.get(null);
            } else if (field.getType() == boolean.class) {
                group.switches++;
                if (field.getBoolean(message)) group.on.add(field.getName());
            } else if (field.getType().getSuperclass() == type.getSuperclass()) {
                // A group inside the group, one level.
                Object inner = field.get(message);
                if (inner != null) addInner(group, field.getName(), inner);
            }
        }
        group.defaults = message == standard || message.equals(standard);
        read.put(type, group);
        return group;
    }

    private static void addInner(Group group, String name, Object inner) throws IllegalAccessException {
        for (Field field : inner.getClass().getDeclaredFields()) {
            int modifiers = field.getModifiers();
            if (!Modifier.isPublic(modifiers) || Modifier.isStatic(modifiers) || field.getType() != boolean.class) continue;
            group.switches++;
            if (field.getBoolean(inner)) group.on.add(name + "." + field.getName());
        }
    }
}
