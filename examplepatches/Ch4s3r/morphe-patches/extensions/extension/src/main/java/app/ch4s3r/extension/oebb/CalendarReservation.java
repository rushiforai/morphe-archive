package app.ch4s3r.extension.oebb;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class CalendarReservation {
    private static final Pattern NUMBER = Pattern.compile("(\\d+)");

    public final String rideName;
    public final String departure;
    public final int coachNumber;
    public final List<String> seatNumbers;
    public final String description;

    CalendarReservation(String rideName, String departure, int coachNumber, List<String> seatNumbers, String description) {
        this.rideName = rideName;
        this.departure = departure;
        this.coachNumber = coachNumber;
        this.seatNumbers = seatNumbers;
        this.description = description;
    }

    public static List<CalendarReservation> parse(String calendarInformationJson, String language) throws JSONException {
        List<CalendarReservation> reservations = new ArrayList<>();
        JSONArray rides = new JSONObject(calendarInformationJson).optJSONArray("ridesWithReservations");
        for (int rideIndex = 0; rides != null && rideIndex < rides.length(); rideIndex++) {
            JSONObject ride = rides.getJSONObject(rideIndex);
            JSONObject connection = ride.optJSONObject("connection");
            JSONObject from = connection == null ? null : connection.optJSONObject("from");
            String departure = from == null ? "" : from.optString("departure");
            JSONArray rideReservations = ride.optJSONArray("reservations");
            for (int reservationIndex = 0; rideReservations != null && reservationIndex < rideReservations.length(); reservationIndex++) {
                JSONArray places = rideReservations.getJSONObject(reservationIndex).optJSONArray("reservedPlacesDescriptions");
                for (int placeIndex = 0; places != null && placeIndex < places.length(); placeIndex++) {
                    JSONObject placeTexts = places.getJSONObject(placeIndex);
                    CalendarReservation reservation = fromPlaceDescription(
                            ride.optString("name"), departure, placeTexts.optString("de"), translated(placeTexts, language));
                    if (reservation != null) {
                        reservations.add(reservation);
                    }
                }
            }
        }
        return reservations;
    }

    private static CalendarReservation fromPlaceDescription(String rideName, String departure, String germanText, String displayText) {
        Matcher numbers = NUMBER.matcher(germanText);
        if (!numbers.find()) {
            return null;
        }
        int coachNumber = Integer.parseInt(numbers.group(1));
        List<String> seatNumbers = new ArrayList<>();
        while (numbers.find()) {
            seatNumbers.add(numbers.group(1));
        }
        return new CalendarReservation(rideName, departure, coachNumber, seatNumbers, displayText);
    }

    private static String translated(JSONObject texts, String language) {
        for (String candidate : new String[]{language, "en", "de"}) {
            String text = texts.optString(candidate, "");
            if (!text.isEmpty()) {
                return text;
            }
        }
        return "";
    }

    public boolean belongsTo(String trainName, String sectionDeparture) {
        if (!normalizedTrainName(rideName).equals(normalizedTrainName(trainName))) {
            return false;
        }
        return departure.isEmpty() || sectionDeparture == null
                || departure.startsWith(sectionDeparture.substring(0, Math.min(16, sectionDeparture.length())))
                || sectionDeparture.startsWith(departure.substring(0, Math.min(10, departure.length())));
    }

    private static String normalizedTrainName(String name) {
        return name.replaceAll("\\s+", "").toUpperCase();
    }
}
