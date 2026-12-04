package app.template.extension.lockmeout;

import android.content.Context;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

@SuppressWarnings("unused")
public final class LocationPresetHelper {

    private static final String PREF_KEY_LOCATION_LISTS = "jsonListLocationLists";
    private static final String PROVIDER_A_CLASS = "com.teqtic.lockmeout.utils.PreferencesProvider$a";

    private LocationPresetHelper() {}

    public static void applyPresets(Context context, String rawPresets) {
        if (context == null || rawPresets == null || rawPresets.trim().isEmpty()) {
            return;
        }

        try {
            Map<String, JSONArray> parsedLists = parsePresetString(rawPresets.trim());
            if (parsedLists.isEmpty()) {
                return;
            }

            Context appContext = context.getApplicationContext();
            String existingJson = readLocationListsJson(appContext);

            JSONArray existingArray;
            try {
                existingArray = (existingJson == null || existingJson.isEmpty())
                        ? new JSONArray()
                        : new JSONArray(existingJson);
            } catch (JSONException e) {
                existingArray = new JSONArray();
            }

            Map<String, Integer> indexByName = new HashMap<>();
            for (int i = 0; i < existingArray.length(); i++) {
                JSONObject item = existingArray.optJSONObject(i);
                if (item != null) {
                    String name = item.optString("name", "");
                    if (!name.isEmpty()) {
                        indexByName.put(name, i);
                    }
                }
            }

            for (Map.Entry<String, JSONArray> entry : parsedLists.entrySet()) {
                JSONObject listObj = new JSONObject();
                listObj.put("name", entry.getKey());
                listObj.put("listLockoutLocations", entry.getValue());

                Integer existingIdx = indexByName.get(entry.getKey());
                if (existingIdx != null) {
                    existingArray.put(existingIdx, listObj);
                } else {
                    existingArray.put(listObj);
                }
            }

            writeLocationListsJson(appContext, existingArray.toString());
        } catch (Exception ignored) {
        }
    }

    private static String readLocationListsJson(Context appContext) {
        try {
            Class<?> prefsAClass = Class.forName(PROVIDER_A_CLASS);
            Object prefsA = prefsAClass.getConstructor(Context.class).newInstance(appContext);
            Method hMethod = prefsAClass.getMethod("h", String.class, String.class);
            Object result = hMethod.invoke(prefsA, PREF_KEY_LOCATION_LISTS, "");
            return result instanceof String ? (String) result : "";
        } catch (Throwable ignored) {
            return "";
        }
    }

    private static void writeLocationListsJson(Context appContext, String json) {
        try {
            Class<?> prefsAClass = Class.forName(PROVIDER_A_CLASS);
            Object prefsA = prefsAClass.getConstructor(Context.class).newInstance(appContext);
            Method bMethod = prefsAClass.getMethod("b", String.class);
            Object editor = bMethod.invoke(prefsA, "LocationPresetHelper");
            if (editor == null) return;

            Method iMethod = editor.getClass().getMethod("i", String.class, String.class);
            iMethod.invoke(editor, PREF_KEY_LOCATION_LISTS, json);

            Method commitMethod = editor.getClass().getMethod("b");
            commitMethod.invoke(editor);
        } catch (Throwable ignored) {
        }
    }

    private static Map<String, JSONArray> parsePresetString(String raw) throws JSONException {
        Map<String, JSONArray> result = new LinkedHashMap<>();
        String[] entries = raw.split(";");

        for (String entry : entries) {
            String trimmedEntry = entry.trim();
            if (trimmedEntry.isEmpty()) continue;

            int colonIdx = trimmedEntry.indexOf(':');
            if (colonIdx <= 0) {
                throw new IllegalArgumentException("Invalid preset entry (expected name:lat|lng|rad): " + trimmedEntry);
            }

            String listName = trimmedEntry.substring(0, colonIdx).trim();
            String coordsPart = trimmedEntry.substring(colonIdx + 1).trim();
            if (listName.isEmpty() || coordsPart.isEmpty()) {
                throw new IllegalArgumentException("Empty list name or coordinates in: " + trimmedEntry);
            }

            String[] parts = coordsPart.split("\\|");
            if (parts.length != 3) {
                throw new IllegalArgumentException("Expected lat|lng|rad but got: " + coordsPart);
            }

            double lat = Double.parseDouble(parts[0].trim());
            double lng = Double.parseDouble(parts[1].trim());
            float radius = Float.parseFloat(parts[2].trim());

            if (Double.isNaN(lat) || lat < -90.0 || lat > 90.0) {
                throw new IllegalArgumentException("Latitude out of range (-90..90): " + lat);
            }
            if (Double.isNaN(lng) || lng < -180.0 || lng > 180.0) {
                throw new IllegalArgumentException("Longitude out of range (-180..180): " + lng);
            }
            if (Float.isNaN(radius) || radius <= 0.0f) {
                throw new IllegalArgumentException("Radius must be > 0: " + radius);
            }

            JSONObject latLngObj = new JSONObject();
            latLngObj.put("latitude", lat);
            latLngObj.put("longitude", lng);

            JSONObject locObj = new JSONObject();
            locObj.put("latLng", latLngObj);
            locObj.put("radius", radius);

            JSONArray locationsArray = result.get(listName);
            if (locationsArray == null) {
                locationsArray = new JSONArray();
                result.put(listName, locationsArray);
            }
            locationsArray.put(locObj);
        }

        return result;
    }
}
