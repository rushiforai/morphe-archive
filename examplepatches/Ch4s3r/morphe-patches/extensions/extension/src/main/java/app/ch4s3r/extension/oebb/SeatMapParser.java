package app.ch4s3r.extension.oebb;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class SeatMapParser {
    private static final String DOOR_CODE = "ENTRY_EXIT";
    private static final double LEGACY_SEAT_SIZE = 18;
    private static final double LEGACY_TABLE_LENGTH = 14;
    private static final double LEGACY_TABLE_WIDTH = 20;
    private static final double LEGACY_WALL_SIZE = 30;
    private static final double LEGACY_LUGGAGE_SIZE = 16;

    private SeatMapParser() {
    }

    public static List<SeatMapCoach> parse(String graphicalReservationJson) throws JSONException {
        JSONObject seatMap = new JSONObject(graphicalReservationJson);
        Map<String, JSONObject> layoutsById = new HashMap<>();
        JSONArray layouts = seatMap.optJSONArray("layouts");
        for (int index = 0; layouts != null && index < layouts.length(); index++) {
            JSONObject layout = layouts.getJSONObject(index);
            layoutsById.put(layout.optString("id"), layout);
        }

        List<SeatMapCoach> coaches = new ArrayList<>();
        JSONArray coachesJson = seatMap.optJSONArray("coaches");
        for (int index = 0; coachesJson != null && index < coachesJson.length(); index++) {
            JSONObject coach = coachesJson.getJSONObject(index);
            JSONObject layout = layoutsById.get(layoutIdOf(coach));
            int coachNumber = parseNumber(coach.optString("number"));
            if (layout == null || coachNumber < 0) {
                continue;
            }
            boolean turnedAround = !isBaseDirection(coach.optString("direction"));
            SeatMapCoach parsed = layout.has("layoutOsdm")
                    ? fromOsdmLayout(coachNumber, turnedAround, layout.getJSONObject("layoutOsdm"))
                    : fromLegacyLayout(coachNumber, turnedAround, layout.optJSONObject("layout"));
            if (parsed != null) {
                parsed.layoutId = layoutIdOf(coach);
                parsed.classes = classesOf(coach);
                coaches.add(parsed);
            }
        }
        return coaches;
    }

    private static java.util.Set<String> classesOf(JSONObject coach) throws JSONException {
        java.util.Set<String> classes = new java.util.TreeSet<>();
        collectClasses(coach.optJSONArray("compartments"), classes);
        JSONArray decks = coach.optJSONArray("decks");
        for (int index = 0; decks != null && index < decks.length(); index++) {
            collectClasses(decks.getJSONObject(index).optJSONArray("compartments"), classes);
        }
        return classes;
    }

    private static void collectClasses(JSONArray compartments, java.util.Set<String> classes) throws JSONException {
        for (int index = 0; compartments != null && index < compartments.length(); index++) {
            String seatClass = compartments.getJSONObject(index).optString("class");
            if (!seatClass.isEmpty()) {
                classes.add(seatClass);
            }
        }
    }

    private static boolean isBaseDirection(String direction) {
        return direction.isEmpty() || "U".equals(direction) || "O".equals(direction);
    }

    private static String layoutIdOf(JSONObject coach) throws JSONException {
        if (coach.has("layout")) {
            return coach.optString("layout");
        }
        JSONArray decks = coach.optJSONArray("decks");
        if (decks == null || decks.length() == 0) {
            return "";
        }
        for (int index = 0; index < decks.length(); index++) {
            JSONObject deck = decks.getJSONObject(index);
            if ("L".equals(deck.optString("level"))) {
                return deck.optString("layout");
            }
        }
        return decks.getJSONObject(0).optString("layout");
    }

    private static SeatMapCoach fromOsdmLayout(int coachNumber, boolean turnedAround, JSONObject layout) throws JSONException {
        JSONObject dimension = layout.optJSONObject("dimension");
        double length = dimension == null ? 0 : dimension.optDouble("width", 0);
        double width = dimension == null ? 0 : dimension.optDouble("height", 0);
        Map<String, SeatMapCoach.SeatPlace> seats = new HashMap<>();
        JSONArray placeGroups = layout.optJSONArray("placeGroups");
        for (int groupIndex = 0; placeGroups != null && groupIndex < placeGroups.length(); groupIndex++) {
            JSONArray places = placeGroups.getJSONObject(groupIndex).optJSONArray("places");
            for (int placeIndex = 0; places != null && placeIndex < places.length(); placeIndex++) {
                JSONObject place = places.getJSONObject(placeIndex);
                JSONObject rectangle = place.optJSONObject("rectangle");
                JSONObject position = rectangle == null ? null : rectangle.optJSONObject("position");
                JSONObject size = rectangle == null ? null : rectangle.optJSONObject("dimension");
                if (position != null && size != null) {
                    String seatNumber = place.optString("number");
                    seats.put(seatNumber, new SeatMapCoach.SeatPlace(seatNumber, position.optDouble("x", 0),
                            position.optDouble("y", 0), size.optDouble("width", 0), size.optDouble("height", 0)));
                }
            }
        }
        List<Double> doors = new ArrayList<>();
        List<SeatMapCoach.Feature> features = new ArrayList<>();
        for (String group : new String[]{"graphicElements", "serviceIcons"}) {
            JSONArray elements = layout.optJSONArray(group);
            for (int index = 0; elements != null && index < elements.length(); index++) {
                JSONObject element = elements.getJSONObject(index);
                String code = element.optString("code");
                JSONObject rectangle = element.optJSONObject("rectangle");
                if (DOOR_CODE.equals(code)) {
                    double doorX = centerX(rectangle);
                    if (!doors.contains(doorX)) {
                        doors.add(doorX);
                    }
                    continue;
                }
                SeatMapCoach.FeatureKind kind = osdmFeatureKind(code);
                JSONObject position = rectangle == null ? null : rectangle.optJSONObject("position");
                JSONObject size = rectangle == null ? null : rectangle.optJSONObject("dimension");
                if (kind != null && position != null && size != null) {
                    features.add(new SeatMapCoach.Feature(kind, position.optDouble("x", 0), position.optDouble("y", 0),
                            size.optDouble("width", 0), size.optDouble("height", 0)));
                }
            }
        }
        return length <= 0 ? null : new SeatMapCoach(coachNumber, length, width, turnedAround, seats, doors, features);
    }

    private static SeatMapCoach fromLegacyLayout(int coachNumber, boolean turnedAround, JSONObject layout) throws JSONException {
        if (layout == null) {
            return null;
        }
        JSONObject gridSize = layout.optJSONObject("gridSize");
        double length = gridSize == null ? 0 : gridSize.optDouble("width", 0);
        double width = gridSize == null ? 0 : gridSize.optDouble("height", 0);
        Map<String, SeatMapCoach.SeatPlace> seats = new HashMap<>();
        JSONArray places = layout.optJSONArray("places");
        for (int index = 0; places != null && index < places.length(); index++) {
            JSONObject place = places.getJSONObject(index);
            if (place.has("nb")) {
                String seatNumber = place.optString("nb");
                seats.put(seatNumber, new SeatMapCoach.SeatPlace(seatNumber,
                        place.optDouble("x", 0) - LEGACY_SEAT_SIZE / 2, place.optDouble("y", 0) - LEGACY_SEAT_SIZE / 2,
                        LEGACY_SEAT_SIZE, LEGACY_SEAT_SIZE));
            }
        }
        List<Double> doors = new ArrayList<>();
        List<SeatMapCoach.Feature> features = new ArrayList<>();
        for (String group : new String[]{"signs", "internals", "externals"}) {
            JSONArray elements = layout.optJSONArray(group);
            for (int index = 0; elements != null && index < elements.length(); index++) {
                JSONObject element = elements.getJSONObject(index);
                JSONObject texts = element.optJSONObject("alternativeTexts");
                String description = texts == null ? "" : texts.optString("de").toLowerCase();
                double x = element.optDouble("x", 0);
                double y = element.optDouble("y", 0);
                if (description.startsWith("zugende") && !description.contains("offen")) {
                    doors.add(x);
                } else if (description.startsWith("gepäck")) {
                    features.add(new SeatMapCoach.Feature(SeatMapCoach.FeatureKind.LUGGAGE,
                            x - LEGACY_LUGGAGE_SIZE / 2, y - LEGACY_LUGGAGE_SIZE / 2, LEGACY_LUGGAGE_SIZE, LEGACY_LUGGAGE_SIZE));
                } else if (description.startsWith("tisch") || description.equals("stehtisch")) {
                    features.add(new SeatMapCoach.Feature(SeatMapCoach.FeatureKind.TABLE,
                            x - LEGACY_TABLE_LENGTH / 2, y - LEGACY_TABLE_WIDTH / 2, LEGACY_TABLE_LENGTH, LEGACY_TABLE_WIDTH));
                } else if (description.startsWith("wc") || description.contains("wand")) {
                    features.add(new SeatMapCoach.Feature(SeatMapCoach.FeatureKind.WALL,
                            x - LEGACY_WALL_SIZE / 2, y - LEGACY_WALL_SIZE / 2, LEGACY_WALL_SIZE, LEGACY_WALL_SIZE));
                }
            }
        }
        return length <= 0 ? null : new SeatMapCoach(coachNumber, length, width, turnedAround, seats, doors, features);
    }

    private static SeatMapCoach.FeatureKind osdmFeatureKind(String code) {
        if (code.startsWith("LUGGAGE")) {
            return SeatMapCoach.FeatureKind.LUGGAGE;
        }
        if (code.startsWith("WINDOW")) {
            return SeatMapCoach.FeatureKind.WINDOW;
        }
        if (code.contains("TABLE")) {
            return SeatMapCoach.FeatureKind.TABLE;
        }
        if (code.startsWith("WALL") || code.equals("DRIVER_AREA")) {
            return SeatMapCoach.FeatureKind.WALL;
        }
        return null;
    }

    private static double centerX(JSONObject rectangle) {
        if (rectangle == null) {
            return 0;
        }
        JSONObject position = rectangle.optJSONObject("position");
        JSONObject dimension = rectangle.optJSONObject("dimension");
        double x = position == null ? 0 : position.optDouble("x", 0);
        double width = dimension == null ? 0 : dimension.optDouble("width", 0);
        return x + width / 2;
    }

    private static int parseNumber(String text) {
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException notANumber) {
            return -1;
        }
    }
}
