package app.pebblepatches.extension.shared;

import android.util.Log;

import java.lang.reflect.Field;

/**
 * Reuses MapStyleOptions instances whose style JSON is unchanged.
 *
 * <p>MapStyleOptions has no equals(), so apps that build a new instance on every recomposition make
 * Compose Maps call setMapStyle each time. With MicroG-RE that restyle can crash the renderer
 * (https://github.com/MorpheApp/MicroG-RE/issues/440). Returning the previous instance for the same
 * JSON means setMapStyle only runs when the style really changes.
 *
 * <p>Typed as Object so the extension needs no Play Services stubs; callers pass MapStyleOptions.
 */
@SuppressWarnings("unused")
public final class MapStyleCache {
    private static final String TAG = "PebblePatches";

    private static Field jsonField;
    private static boolean jsonFieldMissing;
    private static String lastJson;
    private static Object lastOptions;

    private MapStyleCache() {
    }

    public static synchronized Object intern(Object options) {
        if (options == null) return null;
        String json = readJson(options);
        if (json == null) return options;
        if (json.equals(lastJson)) return lastOptions;
        lastJson = json;
        lastOptions = options;
        return options;
    }

    private static String readJson(Object options) {
        if (jsonFieldMissing) return null;
        try {
            if (jsonField == null) {
                // The field name is obfuscated; MapStyleOptions has a single String field.
                for (Field field : options.getClass().getDeclaredFields()) {
                    if (field.getType() == String.class && !java.lang.reflect.Modifier.isStatic(field.getModifiers())) {
                        field.setAccessible(true);
                        jsonField = field;
                        break;
                    }
                }
                if (jsonField == null) {
                    jsonFieldMissing = true;
                    Log.w(TAG, "MapStyleOptions JSON field not found");
                    return null;
                }
            }
            return (String) jsonField.get(options);
        } catch (Exception e) {
            jsonFieldMissing = true;
            Log.w(TAG, "Cannot read MapStyleOptions JSON", e);
            return null;
        }
    }
}
