package app.template.extension.xswipe;

import android.util.Log;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

/** Lists speakers with an open mic before muted ones. Host and co-hosts keep their places. */
public final class SpaceOrder {
    private static final ConcurrentHashMap<Object, Integer> INDEX = new ConcurrentHashMap<>();

    /** Takes and returns the participant list (com.x.spaces.model.u). */
    public static Object sort(Object value) {
        try {
            List<?> list = (List<?>) value;
            List<Object> result = new ArrayList<Object>(list);
            List<Integer> slots = new ArrayList<>();
            List<Object> open = new ArrayList<>();
            List<Object> muted = new ArrayList<>();
            for (int i = 0; i < result.size(); i++) {
                Object user = result.get(i);
                Object role = user.getClass().getField("d").get(user);
                if (!"Speaker".equals(((Enum<?>) role).name())) continue;
                slots.add(i);
                (user.getClass().getField("e").getBoolean(user) ? muted : open).add(user);
            }
            open.addAll(muted);
            for (int i = 0; i < slots.size(); i++) result.set(slots.get(i), open.get(i));
            for (int i = 0; i < result.size(); i++) {
                Object user = result.get(i);
                Object key = user.getClass().getField("h").get(user);
                if (key == null) key = user.getClass().getField("a").get(user);
                INDEX.put(key, i);
            }
            return result;
        } catch (Throwable t) {
            Log.e("XSpaceOrder", "sort", t);
            return value;
        }
    }

    static int indexOf(Object key) {
        Integer index = key == null ? null : INDEX.get(key);
        return index == null ? -1 : index;
    }
}
