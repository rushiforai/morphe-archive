package app.pcx.ext;

import android.util.Log;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Collection;
import java.util.regex.Pattern;

/** Debug only. Called instead of ts.m.pcxAdd at the UiComponentAdapter children add; logs one PCXSDUI line per component. */
public final class SduiLog {
    private static final String TAG = "PCXSDUI";
    private static final Pattern TITLE = Pattern.compile("(?i).*(headline|title|header|text|name).*");
    private static final Pattern NOT_TITLE = Pattern.compile("(?i).*(colou?r|align|accessib|position|url|disclaimer|id|style).*");
    private static Method pcxAdd;

    public static boolean add(Collection<Object> c, Object o) {
        boolean kept;
        try {
            if (pcxAdd == null) pcxAdd = Class.forName("ts.m").getMethod("pcxAdd", Collection.class, Object.class);
            kept = (Boolean) pcxAdd.invoke(null, c, o);
        } catch (Throwable t) {
            Log.i(TAG, "pcxAdd reflection failed: " + t);
            kept = c.add(o);
        }
        try {
            if (o != null && o.getClass().getName().endsWith("core.models.UiComponent")) log(o, kept);
        } catch (Throwable t) {
            Log.i(TAG, "log failed: " + t);
        }
        return kept;
    }

    private static void log(Object comp, boolean kept) throws Exception {
        Class<?> k = comp.getClass();
        Object id = k.getMethod("getId").invoke(comp);
        String type = String.valueOf(id.getClass().getMethod("getIdentifier").invoke(id));
        Object data = k.getMethod("getData").invoke(comp);
        Object content = k.getMethod("getContentId").invoke(comp);
        String title = data == null ? null : findTitle(data, 0);
        if (title != null) title = title.replace('\n', ' ');
        if (title != null && title.length() > 60) title = title.substring(0, 60);
        Log.i(TAG, "type=" + type + " data=" + (data == null ? "null" : data.getClass().getName())
                + " content=" + content + " title=" + title + " dropped=" + !kept);
    }

    /** First non-empty title-like String field of the data object, looking one level into com.loblaw.sdui objects (headerGroup, headline). */
    private static String findTitle(Object o, int depth) throws Exception {
        for (Class<?> c = o.getClass(); c != null && c.getName().startsWith("com.loblaw"); c = c.getSuperclass()) {
            for (Field f : c.getDeclaredFields()) {
                f.setAccessible(true);
                Object v = f.get(o);
                String n = f.getName();
                if (v instanceof String && !((String) v).isEmpty() && TITLE.matcher(n).matches() && !NOT_TITLE.matcher(n).matches()) {
                    return n + ":" + v;
                }
            }
            if (depth < 2) {
                for (Field f : c.getDeclaredFields()) {
                    f.setAccessible(true);
                    Object v = f.get(o);
                    if (v != null && v.getClass().getName().startsWith("com.loblaw.sdui") && !(v instanceof Collection)
                            && !v.getClass().isEnum()) {
                        String s = findTitle(v, depth + 1);
                        if (s != null) return s;
                    }
                }
            }
        }
        return null;
    }

    /** Debug: class names of the cart's item list. */
    public static void cartItems(Object list) {
        try {
            StringBuilder sb = new StringBuilder("cartItems:");
            for (Object o : (Collection<?>) list) sb.append(' ').append(o == null ? "null" : o.getClass().getSimpleName());
            Log.i(TAG, sb.toString());
        } catch (Throwable t) { Log.i(TAG, "cartItems failed " + t); }
    }
}
