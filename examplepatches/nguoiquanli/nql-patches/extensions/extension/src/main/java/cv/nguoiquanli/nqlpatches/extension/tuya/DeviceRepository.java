package cv.nguoiquanli.nqlpatches.extension.tuya;

import android.app.Activity;
import android.os.Handler;
import android.os.Looper;
import org.json.JSONArray;
import org.json.JSONObject;
import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Proxy;
import java.util.Collection;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Accesses the installed app's SDK, using its existing account session; no extra authentication. */
final class DeviceRepository {
    interface Listener { void done(JSONObject result, String error); }

    private final Activity activity;
    private final Handler main = new Handler(Looper.getMainLooper());
    private final Listener listener;
    private final JSONArray homes = new JSONArray();
    private final Map<String, JSONObject> devices = new LinkedHashMap<>();
    private Object sdkData;
    private int pending;
    private int successes;
    private String failure;
    private boolean completed;

    DeviceRepository(Activity activity, Listener listener) {
        this.activity = activity;
        this.listener = listener;
    }

    void load() {
        try {
            Class<?> sdk = Class.forName("com.thingclips.smart.home.sdk.ThingHomeSdk");
            sdkData = sdk.getMethod("getDataInstance").invoke(null);
            Object manager = sdk.getMethod("getHomeManagerInstance").invoke(null);
            Method query = findCallback(manager.getClass(), "queryHomeList");
            query.invoke(manager, callback(query.getParameterTypes()[0], (name, args) -> {
                if ("onSuccess".equals(name)) {
                    List<?> homeList = (List<?>) args[0];
                    main.post(() -> loadHomes(sdk, homeList));
                } else if ("onError".equals(name)) {
                    finishError(tr("Could not load homes: ", "Không tải được danh sách nhà: ") + describe(args));
                }
            }));
        } catch (Exception e) { finishError(tr("Tuya SDK unavailable: ", "Không truy cập được Tuya SDK: ") + e); }
    }

    private void loadHomes(Class<?> sdk, List<?> homeList) {
        if (completed) return;
        if (homeList == null || homeList.isEmpty()) { finish(); return; }
        pending = homeList.size();
        for (Object home : homeList) {
            try {
                Object homeId = call(home, "getHomeId");
                JSONObject info = new JSONObject();
                info.put("id", String.valueOf(homeId));
                info.put("name", String.valueOf(call(home, "getName")));
                homes.put(info);
                Object instance = homeInstance(sdk, homeId);
                Method detail = findCallback(instance.getClass(), "getHomeDetail");
                detail.invoke(instance, callback(detail.getParameterTypes()[0], (name, args) -> {
                    if ("onSuccess".equals(name)) {
                        main.post(() -> {
                            try { collect(args[0], info); successes++; }
                            catch (Exception e) { failure = tr("Could not read device: ", "Không đọc được thiết bị: ") + e; }
                            settled();
                        });
                    } else if ("onError".equals(name)) main.post(() -> {
                        failure = tr("Could not load home ", "Không tải được nhà ") + homeId + ": " + describe(args);
                        settled();
                    });
                }));
            } catch (Exception e) {
                failure = tr("Could not load home: ", "Không tải được nhà: ") + e;
                settled();
            }
        }
    }

    private Object homeInstance(Class<?> sdk, Object id) throws Exception {
        for (Method m : sdk.getMethods()) {
            if (!m.getName().equals("newHomeInstance") || m.getParameterTypes().length != 1) continue;
            Class<?> p = m.getParameterTypes()[0];
            if (p == long.class || p == Long.class) return m.invoke(null, Long.parseLong(String.valueOf(id)));
            if (p == String.class) return m.invoke(null, String.valueOf(id));
        }
        throw new NoSuchMethodException("newHomeInstance");
    }

    private void collect(Object home, JSONObject info) throws Exception {
        Object rooms = optional(home, "getRooms");
        if (!(rooms instanceof Collection)) rooms = optional(home, "getRoomList");
        Map<String, Object> roomByDevice = new LinkedHashMap<>();
        JSONArray roomInfo = new JSONArray();
        if (rooms instanceof Collection) for (Object room : (Collection<?>) rooms) {
            JSONObject entry = new JSONObject();
            entry.put("id", optional(room, "getRoomId"));
            entry.put("name", optional(room, "getName"));
            roomInfo.put(entry);
            Object inRoom = optional(room, "getRoomDeviceList");
            if (!(inRoom instanceof Collection)) inRoom = optional(room, "getDeviceList");
            if (inRoom instanceof Collection) for (Object device : (Collection<?>) inRoom) {
                Object deviceId = optional(device, "getDevId");
                if (deviceId != null) roomByDevice.put(String.valueOf(deviceId), room);
            }
        }
        info.put("rooms", roomInfo);
        addDevices(call(home, "getDeviceList"), info, false, roomByDevice);
        addDevices(optional(home, "getSharedDeviceList"), info, true, roomByDevice);
    }

    private void addDevices(Object list, JSONObject info, boolean shared, Map<String, Object> roomByDevice) throws Exception {
        if (!(list instanceof Collection)) return;
        for (Object bean : (Collection<?>) list) {
            Object key = call(bean, "getDevId");
            if (key == null) continue;
            String id = String.valueOf(key);
            JSONObject item = devices.get(id);
            if (item == null) {
                item = new JSONObject();
                item.put("devId", id);
                item.put("name", optional(bean, "getName"));
                item.put("ip", optional(bean, "getIp"));
                item.put("gatewayId", optional(bean, "getGatewayId"));
                item.put("meshId", optional(bean, "getMeshId"));
                item.put("parentDevId", optional(bean, "getParentDevId"));
                item.put("nodeId", optional(bean, "getNodeId"));
                item.put("protocolVersion", optional(bean, "getPv"));
                item.put("productId", optional(bean, "getProductId"));
                item.put("category", optional(bean, "getCategory"));
                item.put("dps", json(optional(bean, "getDps"), 0, new IdentityHashMap<>()));
                item.put("schemaMap", json(optional(bean, "getSchemaMap"), 0, new IdentityHashMap<>()));
                devices.put(id, item);
            }
            JSONArray memberships = item.optJSONArray("homes");
            if (memberships == null) { memberships = new JSONArray(); item.put("homes", memberships); }
            JSONObject membership = new JSONObject();
            membership.put("id", info.optString("id"));
            membership.put("name", info.optString("name"));
            membership.put("shared", shared);
            Object room = roomByDevice.get(id);
            if (room == null) room = optional(sdkData, "getDeviceRoomBean", id);
            if (room != null) {
                Object roomId = optional(room, "getRoomId");
                if (roomId != null) {
                    membership.put("roomId", roomId);
                    membership.put("roomName", optional(room, "getName"));
                }
            }
            memberships.put(membership);
        }
    }

    private void settled() {
        if (--pending == 0) {
            if (successes == 0 && failure != null) finishError(failure);
            else finish();
        }
    }

    private void finish() {
        if (completed) return;
        completed = true;
        try {
            JSONObject out = new JSONObject();
            out.put("format", "tuya-patch-device-export");
            out.put("version", 1);
            out.put("homes", homes);
            JSONArray array = new JSONArray();
            for (JSONObject item : devices.values()) array.put(item);
            out.put("devices", array);
            if (failure != null) out.put("warning", failure);
            listener.done(out, null);
        } catch (Exception e) { listener.done(null, e.toString()); }
    }

    private void finishError(String error) {
        main.post(() -> { if (!completed) { completed = true; listener.done(null, error); } });
    }

    private interface Event { void handle(String method, Object[] args); }

    private Object callback(Class<?> type, Event event) {
        return Proxy.newProxyInstance(activity.getClassLoader(), new Class<?>[]{type}, (proxy, method, args) -> {
            String name = method.getName();
            if (name.equals("toString")) return "TuyaPatchCallback";
            if (name.equals("hashCode")) return System.identityHashCode(proxy);
            if (name.equals("equals")) return proxy == args[0];
            event.handle(name, args);
            return null;
        });
    }

    private static Method findCallback(Class<?> type, String name) throws NoSuchMethodException {
        for (Method m : type.getMethods())
            if (m.getName().equals(name) && m.getParameterTypes().length == 1
                && m.getParameterTypes()[0].isInterface()) return m;
        throw new NoSuchMethodException(name);
    }

    private static Object call(Object target, String name) throws Exception {
        return target.getClass().getMethod(name).invoke(target);
    }

    private static Object optional(Object target, String name) {
        try { return call(target, name); } catch (Exception ignored) { return null; }
    }

    private static Object optional(Object target, String name, String id) {
        try { return target.getClass().getMethod(name, String.class).invoke(target, id); }
        catch (Exception ignored) { return null; }
    }

    private static String describe(Object[] args) {
        return args == null ? "unknown" : java.util.Arrays.toString(args);
    }

    // Serialize SDK bean fields instead of assuming one version's DeviceBean schema.
    private static Object json(Object value, int depth, IdentityHashMap<Object, Boolean> seen) {
        if (value == null) return JSONObject.NULL;
        if (value instanceof Number || value instanceof Boolean || value instanceof String) return value;
        if (value instanceof Character || value instanceof Enum) return value.toString();
        if (depth >= 6 || seen.containsKey(value)) return JSONObject.NULL;
        seen.put(value, true);
        try {
            if (value instanceof Map) {
                JSONObject obj = new JSONObject();
                for (Map.Entry<?, ?> e : ((Map<?, ?>) value).entrySet())
                    obj.put(String.valueOf(e.getKey()), json(e.getValue(), depth + 1, seen));
                return obj;
            }
            if (value instanceof Collection || value.getClass().isArray()) {
                JSONArray array = new JSONArray();
                int len = value instanceof Collection ? ((Collection<?>) value).size() : Array.getLength(value);
                if (len > 10000) len = 10000;
                Object[] snapshot = value instanceof Collection && !(value instanceof List)
                    ? ((Collection<?>) value).toArray() : null;
                for (int i = 0; i < len; i++)
                    array.put(json(value instanceof List ? ((List<?>) value).get(i)
                        : value.getClass().isArray() ? Array.get(value, i) : snapshot[i], depth + 1, seen));
                return array;
            }
            JSONObject obj = new JSONObject();
            for (Class<?> c = value.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
                if (!c.getName().startsWith("com.thingclips.")) break;
                for (Field f : c.getDeclaredFields()) {
                    if (Modifier.isStatic(f.getModifiers()) || f.isSynthetic()) continue;
                    try { f.setAccessible(true); obj.put(f.getName(), json(f.get(value), depth + 1, seen)); }
                    catch (Exception ignored) { }
                }
            }
            return obj;
        } catch (Exception ignored) { return JSONObject.NULL; }
        finally { seen.remove(value); }
    }
    private String tr(String en, String vi) {
        return OptionsActivity.vietnamese(activity) ? vi : en;
    }
}
