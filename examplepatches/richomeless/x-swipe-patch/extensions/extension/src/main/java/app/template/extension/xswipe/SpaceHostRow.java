package app.template.extension.xswipe;

import android.util.Log;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Gives the host and co-hosts of a Space their own centered row.
 * Participant role field d is the same in X 12.53.0-prod.01 and 12.54.3-prod.01;
 * the compose graphics names that moved have fallbacks below.
 */
public final class SpaceHostRow {
    private static final String TAG = "XSpaceHostRow";
    /** One graphics-layer block per shift, so recomposition sees the same instance. */
    private static final Map<Float, Object> BLOCKS = new HashMap<>();
    private static float shift;

    private static boolean isHost(Object user) throws Exception {
        String role = ((Enum<?>) user.getClass().getField("d").get(user)).name();
        return "Host".equals(role) || "CoHost".equals(role);
    }

    /** Takes X's rows of participants (com.x.spaces.model.u) and rebuilds them, hosts first. */
    public static List<?> split(List<?> rows, int columns) {
        try {
            List<Object> hosts = new ArrayList<>();
            List<Object> others = new ArrayList<>();
            for (Object row : rows) {
                for (Object user : (List<?>) row) (isHost(user) ? hosts : others).add(user);
            }
            if (hosts.isEmpty()) return rows;
            List<List<Object>> result = new ArrayList<>();
            addRows(result, hosts, columns);
            addRows(result, others, columns);
            return result;
        } catch (Throwable t) {
            Log.e(TAG, "split", t);
            return rows;
        }
    }

    private static void addRows(List<List<Object>> result, List<Object> users, int columns) {
        for (int i = 0; i < users.size(); i += columns) {
            result.add(new ArrayList<>(users.subList(i, Math.min(i + columns, users.size()))));
        }
    }

    /** Called at the start of each row: how many cell widths its cells move to be centered. */
    public static void row(List<?> users, int columns) {
        try {
            shift = !users.isEmpty() && isHost(users.get(0)) ? (columns - users.size()) / 2f : 0f;
        } catch (Throwable t) {
            shift = 0f;
            Log.e(TAG, "row", t);
        }
    }

    /** Takes and returns the cell's Modifier. */
    public static Object center(Object modifier) {
        if (shift <= 0f) return modifier;
        try {
            ClassLoader loader = SpaceHostRow.class.getClassLoader();
            Class<?> function = loader.loadClass("kotlin.jvm.functions.Function1");
            Object block = BLOCKS.get(shift);
            if (block == null) {
                block = block(loader, function, shift);
                BLOCKS.put(shift, block);
            }
            // Modifier.graphicsLayer: ui/graphics/n0.u in 12.53, m0.u in
            // 12.54.3. The other class has no such method in either version.
            Class<?> graphics;
            try {
                graphics = loader.loadClass("androidx.compose.ui.graphics.n0");
                graphics.getMethod("u", loader.loadClass("androidx.compose.ui.Modifier"), function);
            } catch (NoSuchMethodException e) {
                graphics = loader.loadClass("androidx.compose.ui.graphics.m0");
            }
            return graphics
                    .getMethod("u", loader.loadClass("androidx.compose.ui.Modifier"), function)
                    .invoke(null, modifier, block);
        } catch (Throwable t) {
            Log.e(TAG, "center", t);
            return modifier;
        }
    }

    private static Object block(ClassLoader loader, Class<?> function, final float cells) {
        InvocationHandler handler = (proxy, method, args) -> {
            switch (method.getName()) {
                case "equals": return proxy == args[0];
                case "hashCode": return System.identityHashCode(proxy);
                case "toString": return TAG;
                default:
                    try {
                        Object scope = args[0];
                        // r: the layer's size (width in the high bits). u: layout direction, 1 = RTL.
                        // Field layout is identical in both versions.
                        long size = scope.getClass().getField("r").getLong(scope);
                        float width = Float.intBitsToFloat((int) (size >>> 32));
                        Enum<?> direction = (Enum<?>) scope.getClass().getField("u").get(scope);
                        float x = cells * width * (direction.ordinal() == 1 ? -1 : 1);
                        // setTranslationX: z(float) in 12.53, y(float) in 12.54.3.
                        try {
                            scope.getClass().getMethod("z", float.class).invoke(scope, x);
                        } catch (NoSuchMethodException e) {
                            scope.getClass().getMethod("y", float.class).invoke(scope, x);
                        }
                    } catch (Throwable t) {
                        Log.e(TAG, "layer", t);
                    }
                    return null;
            }
        };
        return Proxy.newProxyInstance(loader, new Class<?>[]{function}, handler);
    }
}
