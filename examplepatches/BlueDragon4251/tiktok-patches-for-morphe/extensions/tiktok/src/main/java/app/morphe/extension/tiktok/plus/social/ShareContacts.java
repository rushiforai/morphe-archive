package app.morphe.extension.tiktok.plus.social;

import android.view.View;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/** Resolve only the IMContact bound to an existing, visible share recipient cell. */
final class ShareContacts {
    private static final String MODELS = "com.ss.android.ugc.aweme.im.contacts.api.model.";
    private static final Map<Class<?>, Field[]> FIELDS = new WeakHashMap<>();
    private static final Map<View, WeakReference<Object>> BOUND = new WeakHashMap<>();
    private static final Map<View, String> VIDEOS = new WeakHashMap<>();

    private ShareContacts() {}

    static void clear() {
        BOUND.clear();
        VIDEOS.clear();
    }

    static void bind(Object holder, Object contact, Object model) {
        if (holder == null) return;
        try {
            Object item = holder instanceof View ? holder : holder.getClass().getField("itemView").get(holder);
            if (!(item instanceof View)) return;
            View row = (View) item;
            // Revoke an old release synchronously, including unrecognized replacements.
            SocialTools.recipientRebound(row);
            VIDEOS.remove(row);
            if (id(contact) == null) {
                BOUND.remove(row);
                return;
            }
            BOUND.put(row, new WeakReference<>(contact));
            if (model != null) VIDEOS.put(row, videoFromPanel(model));
        } catch (ReflectiveOperationException | LinkageError | RuntimeException ignored) { }
    }

    static String video(View row, String fallback) {
        String value = VIDEOS.get(row);
        return value == null ? fallback : value;
    }

    // Both supported builds store the SharePackage in SharePanelViewModel.LL.
    // Prefer its exact video ID. A profile, sound or URL must never inherit
    // the ID of an unrelated video underneath the share panel.
    static String videoFromPanel(Object model) {
        try {
            Object item = field(model, "LL");
            if (item == null) return "";
            Object type = field(item, "itemType");
            if (!"aweme".equals(type) && !"video".equals(type)) return "";
            Object id = field(item, "identifier");
            return id instanceof String && ((String) id).matches("[1-9][0-9]{0,24}") ? (String) id : "";
        } catch (ReflectiveOperationException | LinkageError | RuntimeException ignored) {
            return "";
        }
    }

    private static Object field(Object value, String name) throws ReflectiveOperationException {
        for (Class<?> c = value.getClass(); c != null; c = c.getSuperclass()) {
            try {
                Field field = c.getDeclaredField(name);
                field.setAccessible(true);
                return field.get(value);
            } catch (NoSuchFieldException ignored) { }
        }
        return null;
    }

    static List<View> rows() { return new ArrayList<>(BOUND.keySet()); }

    static String id(Object contact) {
        if (contact == null) return null;
        for (Class<?> type = contact.getClass(); type != null; type = type.getSuperclass()) {
            String name = type.getName();
            if ((MODELS + "IMUser").equals(name)) {
                Object value = read(contact, "getItemId");
                if (!(value instanceof String) || !ShareLedger.valid((String) value)) return null;
                return "u:" + value;
            }
            if ((MODELS + "IMConversation").equals(name)) {
                Object value = read(contact, "getConversationId");
                if (!(value instanceof String) || !ShareLedger.valid((String) value)) return null;
                return "g:" + value;
            }
        }
        return null;
    }

    private static Object read(Object object, String getter) {
        try {
            return object.getClass().getMethod(getter).invoke(object);
        } catch (ReflectiveOperationException | LinkageError | RuntimeException ignored) {
            return null;
        }
    }

    private static Object holder(View row) {
        Object parent = row.getParent();
        if (parent == null) return null;
        try {
            Method method = parent.getClass().getMethod("getChildViewHolder", View.class);
            return method.invoke(parent, row);
        } catch (ReflectiveOperationException | LinkageError | RuntimeException ignored) {
            return null;
        }
    }

    private static boolean allowed(Class<?> type) {
        String name = type.getName();
        return name.startsWith("X.") || name.startsWith("com.ss.android.ugc.aweme.im.")
                || name.startsWith("com.ss.android.ugc.aweme.share.")
                || name.startsWith("com.bytedance.ies.") || name.startsWith("androidx.recyclerview.");
    }

    // Only collect references from the holder / cell model. No text fields, adapter
    // contents, view traversal, context, log data, or matching on displayed names.
    private static Field[] references(Class<?> type) {
        Field[] result = FIELDS.get(type);
        if (result != null) return result;
        List<Field> fields = new ArrayList<>();
        for (Class<?> c = type; c != null && allowed(c); c = c.getSuperclass()) {
            for (Field field : c.getDeclaredFields()) {
                Class<?> value = field.getType();
                if (Modifier.isStatic(field.getModifiers()) || View.class.isAssignableFrom(value)
                        || (!allowed(value) && value != Object.class)) continue;
                try {
                    field.setAccessible(true);
                    fields.add(field);
                } catch (RuntimeException ignored) { }
            }
        }
        if (FIELDS.size() >= 128) FIELDS.clear();
        result = fields.toArray(new Field[0]);
        FIELDS.put(type, result);
        return result;
    }

    static Object bound(View row) {
        try {
            WeakReference<Object> link = BOUND.get(row);
            Object model = link == null ? null : link.get();
            if (model != null) return model;
            Object tag = row.getTag();
            if (id(tag) != null) return tag;
            ArrayList<Object> queue = new ArrayList<>();
            queue.add(row);
            Object holder = holder(row);
            if (holder != null) queue.add(holder);
            else if (row.getLayoutParams() != null) queue.add(row.getLayoutParams());
            if (tag != null) queue.add(tag);
            IdentityHashMap<Object, Boolean> visited = new IdentityHashMap<>();
            for (int depth = 0, index = 0; depth < 4; depth++) {
                Object found = null;
                String key = null;
                for (int stop = queue.size(); index < stop; index++) {
                    Object item = queue.get(index);
                    if (visited.put(item, true) != null) continue;
                    for (Field field : references(item.getClass())) {
                        Object next = field.get(item);
                        if (next == null || next instanceof View || !allowed(next.getClass())) continue;
                        String id = id(next);
                        if (id != null) {
                            if (key != null && !key.equals(id)) return null;
                            key = id;
                            found = next;
                        } else if (queue.size() < 32 && !visited.containsKey(next)) queue.add(next);
                    }
                }
                if (found != null) return found;
            }
        } catch (IllegalAccessException | LinkageError | RuntimeException ignored) { }
        return null;
    }
}
