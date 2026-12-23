/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.extension.moovit;

import android.location.Location;
import android.net.Uri;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.InputStream;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;
import java.util.Set;
import java.util.concurrent.Callable;

/**
 * Place suggestions from OpenStreetMap through Photon, komoot's free search service, or none while they are off. It
 * takes the place of Moovit's Google search provider, whose own API key is rejected: the answer is handed to the app in the shape of a Google one, and the position of a place
 * travels in its id, since Moovit's server only knows Google ids.
 */
@SuppressWarnings("unused")
public final class Photon implements Callable<Object> {
    private static final String ID = "photon:";
    private static final Set<String> SKIPPED = new HashSet<>(Arrays.asList(
        "bus_stop", "stop", "construction", "motorway_junction", "low_emission_zone", "motorcycle_parking"));

    private final Object result;
    private final String query;
    private final Object location;
    private final Object metro;

    /**
     * @param result the app's empty Google answer, to fill
     * @param location the user's LatLonE6, or null
     * @param metro the app's model of the chosen city, which holds its borders
     */
    public Photon(Object result, String query, Object location, Object metro) {
        this.result = result;
        this.query = query;
        this.location = location;
        this.metro = metro;
    }

    @Override
    public Object call() throws Exception {
        if (!MapSettings.photon()) return fill(new JSONArray());
        Uri.Builder address = Uri.parse("https://photon.komoot.io/api/").buildUpon()
            .appendQueryParameter("q", query)
            .appendQueryParameter("limit", "20")
            .appendQueryParameter("bbox", bounds());
        int[] user = location == null ? null : ints(location);
        if (user != null) {
            // Two decimals are about a kilometer: enough to rank nearby places first.
            address.appendQueryParameter("lat", String.format(Locale.ROOT, "%.2f", user[0] / 1e6))
                .appendQueryParameter("lon", String.format(Locale.ROOT, "%.2f", user[1] / 1e6));
        }
        HttpURLConnection connection = (HttpURLConnection) new URL(address.build().toString()).openConnection();
        // Without this, Android names the phone's model.
        connection.setRequestProperty("User-Agent", "fakh-patches");
        // The app shows no result of any provider until all of them answered.
        connection.setConnectTimeout(3000);
        connection.setReadTimeout(3000);
        try (InputStream stream = connection.getInputStream(); Scanner body = new Scanner(stream, "UTF-8").useDelimiter("\\A")) {
            return fill(suggestions(new JSONObject(body.next()), query, user));
        } catch (Exception e) {
            Log.w("FakhPhoton", "No place suggestions", e);
            throw e;
        } finally {
            connection.disconnect();
        }
    }

    /** Has the app read the places as an answer from Google, which it does with a connection at hand but unused. */
    private Object fill(JSONArray suggestions) throws Exception {
        for (Method method : result.getClass().getDeclaredMethods()) {
            Class<?>[] types = method.getParameterTypes();
            if (types.length == 3 && types[2] == JSONObject.class) {
                method.invoke(result, null, new URL("https://photon.komoot.io").openConnection(), new JSONObject().put("suggestions", suggestions));
                return result;
            }
        }
        throw new NoSuchMethodException("Google answer parser");
    }

    /**
     * Photon's places as Google suggestions, without what nobody travels to, without the stops, which Moovit lists
     * itself, and without repeats. Names with every word of the query come first, places come before streets, and
     * the nearest comes first among places of one name.
     */
    private static JSONArray suggestions(JSONObject photon, String query, int[] user) throws JSONException {
        List<List<JSONObject>> ranks = Arrays.asList(new ArrayList<>(), new ArrayList<>(), new ArrayList<>(), new ArrayList<>());
        Set<String> seen = new HashSet<>();
        List<String> names = new ArrayList<>();
        JSONArray features = photon.getJSONArray("features");
        for (int i = 0; i < features.length(); i++) {
            JSONObject place = features.getJSONObject(i).getJSONObject("properties");
            String kind = place.optString("osm_value");
            String street = (place.optString("street") + " " + place.optString("housenumber")).trim();
            String name = place.optString("name", street);
            if (name.isEmpty() || SKIPPED.contains(kind) || place.optString("osm_key").equals("public_transport")) continue;

            Set<String> parts = new LinkedHashSet<>(Arrays.asList(street, place.optString("district"), place.optString("city"), place.optString("state")));
            parts.remove("");
            parts.remove(name);
            String about = String.join(", ", parts);
            if (!names.contains(name)) names.add(name);
            boolean road = place.optString("type").equals("street");
            // OpenStreetMap splits a street into many pieces, but another city has its own street of the same name.
            if (!seen.add(name + "\n" + (road ? place.optString("city", place.optString("county")) : about))) continue;

            JSONArray point = features.getJSONObject(i).getJSONObject("geometry").getJSONArray("coordinates");
            double latitude = point.getDouble(1);
            double longitude = point.getDouble(0);
            JSONObject format = new JSONObject().put("mainText", new JSONObject().put("text", name));
            if (!about.isEmpty()) format.put("secondaryText", new JSONObject().put("text", about));
            JSONObject prediction = new JSONObject()
                .put("placeId", ID + latitude + "," + longitude + "," + place.optString("osm_type") + place.optString("osm_id"))
                .put("types", new JSONArray().put(type(kind)))
                .put("structuredFormat", format);
            if (user != null) {
                float[] meters = new float[1];
                Location.distanceBetween(user[0] / 1e6, user[1] / 1e6, latitude, longitude, meters);
                prediction.put("distanceMeters", Math.round(meters[0]));
            }
            ranks.get((matches(name, query) ? 0 : 2) + (road ? 1 : 0)).add(new JSONObject().put("placePrediction", prediction));
        }
        JSONArray suggestions = new JSONArray();
        // Photon does not put the nearest branch of a chain first.
        Comparator<JSONObject> nearest = Comparator.comparingInt(each -> each.optJSONObject("placePrediction").optInt("distanceMeters"));
        Comparator<JSONObject> named = Comparator.comparingInt(each -> names.indexOf(each.optJSONObject("placePrediction")
            .optJSONObject("structuredFormat").optJSONObject("mainText").optString("text")));
        ranks.forEach(rank -> rank.stream().sorted(named.thenComparing(nearest)).forEach(suggestions::put));
        return suggestions;
    }

    /** Whether every word of the query starts a word of the name. */
    private static boolean matches(String name, String query) {
        String words = " " + name.toLowerCase(Locale.ROOT).replaceAll("[^\\p{L}\\p{M}\\p{N}]+", " ");
        return Arrays.stream(query.toLowerCase(Locale.ROOT).trim().split("[^\\p{L}\\p{M}\\p{N}]+")).allMatch(word -> words.contains(" " + word));
    }

    /** Google's name for an OpenStreetMap kind of place where the two differ; the app picks the icon by it. */
    private static String type(String kind) {
        switch (kind) {
            case "mall": return "shopping_mall";
            case "convenience": return "convenience_store";
            case "clothes": return "clothing_store";
            case "fuel": return "gas_station";
            case "aerodrome": return "airport";
            case "station": return "train_station";
            case "cinema": return "movie_theater";
            case "fast_food": return "fast_food_restaurant";
            case "clinic":
            case "doctors": return "doctor";
            case "townhall": return "city_hall";
            case "attraction": return "tourist_attraction";
            default: return kind;
        }
    }

    /** The borders of the chosen city, as west, south, east and north. */
    private String bounds() throws ReflectiveOperationException {
        for (Field holder : metro.getClass().getFields()) {
            Object model = holder.get(metro);
            if (model == null) continue;
            for (Field field : model.getClass().getFields()) {
                if (!field.getType().getName().equals("com.moovit.commons.geo.Polygon")) continue;
                Object area = field.get(model);
                // South, north, west and east, in millionths of a degree.
                int[] box = ints(area.getClass().getMethod("getBounds").invoke(area));
                return String.format(Locale.ROOT, "%f,%f,%f,%f", box[2] / 1e6, box[0] / 1e6, box[3] / 1e6, box[1] / 1e6);
            }
        }
        throw new NoSuchFieldException("city borders");
    }

    /** The int fields of a model in the order the class declares them, which is how R8 names them. */
    private static int[] ints(Object model) {
        return Arrays.stream(model.getClass().getFields())
            .filter(field -> field.getType() == int.class && field.getDeclaringClass() == model.getClass()
                && !java.lang.reflect.Modifier.isStatic(field.getModifiers()))
            .sorted((a, b) -> a.getName().compareTo(b.getName()))
            .mapToInt(field -> {
                try {
                    return field.getInt(model);
                } catch (IllegalAccessException e) {
                    throw new IllegalStateException(e);
                }
            }).toArray();
    }

    /** The LocationDescriptor of a tapped search result, or null when it did not come from here. */
    public static Object place(Object tapped) {
        try {
            String id = (String) nth(tapped, String.class, 1);
            if (!id.startsWith(ID)) return null;
            String[] point = id.substring(ID.length()).split(",");
            for (Constructor<?> constructor : Class.forName("com.moovit.transit.LocationDescriptor").getConstructors()) {
                Class<?>[] types = constructor.getParameterTypes();
                if (types.length != 10) continue;
                Object position = types[6].getConstructor(int.class, int.class).newInstance(
                    (int) Math.round(Double.parseDouble(point[0]) * 1e6), (int) Math.round(Double.parseDouble(point[1]) * 1e6));
                return constructor.newInstance(constant(types[0], "COORDINATE"), constant(types[1], "EXTERNAL"), null, null,
                    nth(tapped, CharSequence.class, 0).toString(), nth(tapped, List.class, 0), position, null, nth(tapped, types[8], 0), null);
            }
            throw new NoSuchMethodException("LocationDescriptor");
        } catch (ReflectiveOperationException e) {
            Log.w("FakhPhoton", "Could not open the place", e);
            return null;
        }
    }

    private static Object constant(Class<?> type, String name) {
        return Arrays.stream(type.getEnumConstants()).filter(each -> ((Enum<?>) each).name().equals(name)).findFirst().orElse(null);
    }

    /** The value of the {@code index}th field of exactly {@code type}, in the order the class declares them. */
    private static Object nth(Object model, Class<?> type, int index) throws IllegalAccessException {
        Field[] fields = Arrays.stream(model.getClass().getFields())
            .filter(field -> field.getType() == type)
            .sorted((a, b) -> a.getName().compareTo(b.getName()))
            .toArray(Field[]::new);
        return fields[index].get(model);
    }
}
