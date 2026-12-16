package dev.syrup.tekelsilen.extension;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONObject;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;

/**
 * Keeps the last usages that were shown on the home screen, in the private storage of the app.
 * Only those of one line are kept, and they are never shown for another one.
 */
@SuppressWarnings({"rawtypes"})
final class SavedUsage {
    private static final String TAG = "TekelSilen";
    private static final String MODELS = "r40.";
    private static final String MENU = "com.vodafone.selfservis.feature.squad.care.model.remaining.RemainingUsageMenu";

    private SavedUsage() {
    }

    /** The phone number that is selected in the app, or null. */
    static String line() {
        jn.b session = jn.e.a();
        return session == null || session.d == null || session.d.isEmpty() ? null : session.d;
    }

    static r40.e load(Context context) {
        try {
            String line = line();
            if (line == null) return null;
            SharedPreferences saved = preferences(context);
            if (!key(context, line).equals(saved.getString("key", null))) return null;
            return (r40.e) decode(new JSONObject(saved.getString("usage", "{}")));
        } catch (Throwable e) {
            Log.e(TAG, "Could not load the saved usages", e);
            return null;
        }
    }

    static void save(Context context, String line, r40.e usage) {
        try {
            preferences(context).edit()
                    .putString("key", key(context, line))
                    .putString("usage", encode(usage).toString())
                    .apply();
        } catch (Throwable e) {
            Log.e(TAG, "Could not save the usages", e);
        }
    }

    private static SharedPreferences preferences(Context context) {
        return context.getSharedPreferences("tekel_silen_usage", Context.MODE_PRIVATE);
    }

    /** Icons are saved as resource numbers, which can change with each installation. */
    private static String key(Context context, String line) throws Exception {
        return line + "/" + context.getPackageManager().getPackageInfo(context.getPackageName(), 0).lastUpdateTime;
    }

    private static JSONObject encode(Object model) throws Exception {
        JSONObject json = new JSONObject();
        json.put("class", model.getClass().getName());
        if (model instanceof r40.f) json.put("used", UsedAmount.of((r40.f) model));
        for (Field field : fields(model.getClass())) {
            Object value = field.get(model);
            if (value instanceof List) {
                JSONArray items = new JSONArray();
                for (Object item : (List) value) {
                    if (item instanceof String) items.put(item);
                    else if (isModel(item)) items.put(encode(item));
                }
                json.put(field.getName(), items);
            } else if (isModel(value)) {
                json.put(field.getName(), encode(value));
            } else if (value instanceof Float) {
                json.put(field.getName(), ((Float) value).doubleValue());
            } else if (value instanceof String || value instanceof Boolean || value instanceof Number) {
                json.put(field.getName(), value);
            }
        }
        return json;
    }

    private static Object decode(JSONObject json) throws Exception {
        String name = json.getString("class");
        if (!isModel(name)) throw new IllegalArgumentException(name);
        Class<?> type = Class.forName(name);
        Object model = create(type);
        for (Field field : fields(type)) {
            if (!json.has(field.getName())) continue;
            Class<?> fieldType = field.getType();
            Object value = json.get(field.getName());
            if (value instanceof JSONArray) {
                JSONArray items = (JSONArray) value;
                List<Object> list = new ArrayList<>();
                for (int i = 0; i < items.length(); i++) {
                    Object item = items.get(i);
                    list.add(item instanceof JSONObject ? decode((JSONObject) item) : item);
                }
                value = ra0.y.u(list);
            } else if (value instanceof JSONObject) {
                value = decode((JSONObject) value);
            } else if (fieldType == float.class) {
                value = ((Number) value).floatValue();
            } else if (fieldType == int.class) {
                value = ((Number) value).intValue();
            } else if (fieldType == long.class) {
                value = ((Number) value).longValue();
            }
            field.set(model, value);
        }
        if (model instanceof r40.f && json.has("used")) {
            UsedAmount.restore((r40.f) model, json.getString("used"));
        }
        return model;
    }

    /** Creates an empty model. The fields are set afterwards. */
    private static Object create(Class<?> type) throws Exception {
        Constructor<?> constructor = null;
        for (Constructor<?> candidate : type.getDeclaredConstructors()) {
            if (constructor == null || candidate.getParameterCount() < constructor.getParameterCount()) {
                constructor = candidate;
            }
        }
        Class<?>[] types = constructor.getParameterTypes();
        Object[] arguments = new Object[types.length];
        for (int i = 0; i < types.length; i++) {
            if (types[i] == String.class) arguments[i] = "";
            else if (types[i] == u01.c.class) arguments[i] = ra0.y.u(new ArrayList<>());
            else if (types[i] == boolean.class) arguments[i] = false;
            else if (types[i] == int.class) arguments[i] = 0;
            else if (types[i] == long.class) arguments[i] = 0L;
            else if (types[i] == float.class) arguments[i] = 0f;
        }
        constructor.setAccessible(true);
        return constructor.newInstance(arguments);
    }

    private static List<Field> fields(Class<?> type) {
        List<Field> fields = new ArrayList<>();
        for (Field field : type.getDeclaredFields()) {
            if (Modifier.isStatic(field.getModifiers())) continue;
            field.setAccessible(true);
            fields.add(field);
        }
        return fields;
    }

    private static boolean isModel(Object value) {
        return value != null && isModel(value.getClass().getName());
    }

    private static boolean isModel(String name) {
        return name.startsWith(MODELS) || name.equals(MENU);
    }
}
