package app.ch4s3r.extension.oebb;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.time.LocalDateTime;

public final class ReservationRideLookup {
    public static final String TRAVEL_ACTIONS_PATH = "/api/offer/v2/travelActions";
    public static final String TIMETABLE_PATH = "/api/hafas/v4/timetable";
    public static final String OFFERS_PATH = "/api/offer/v6/offers";
    public static final String RESERVATION_DETAILS_PATH = "/api/offer/v1/reservation-details";
    private static final String RESERVATION_ONLY = "reservation_only";
    private static final String PREFERRED_CLASS = "2";

    private ReservationRideLookup() {
    }

    public static String travelActionRequest(String fromName, int fromStation, String toName, int toStation,
                                             LocalDateTime searchFrom) throws JSONException {
        return new JSONObject()
                .put("departureTime", true)
                .put("from", new JSONObject().put("name", fromName).put("number", fromStation))
                .put("to", new JSONObject().put("name", toName).put("number", toStation))
                .put("datetime", searchFrom.toString() + ":00.000")
                .put("customerVias", new JSONArray())
                .put("travelActionTypes", new JSONArray().put(RESERVATION_ONLY))
                .put("filter", new JSONObject().put("productTypes", new JSONArray()).put("history", false)
                        .put("maxEntries", 5).put("channel", "inet"))
                .toString();
    }

    public static String travelActionId(String travelActionResponse) throws JSONException {
        JSONObject travelAction = reservationOnlyTravelAction(travelActionResponse);
        return travelAction == null ? null : travelAction.optString("id", null);
    }

    private static JSONObject reservationOnlyTravelAction(String travelActionResponse) throws JSONException {
        JSONArray travelActions = new JSONObject(travelActionResponse).optJSONArray("travelActions");
        for (int index = 0; travelActions != null && index < travelActions.length(); index++) {
            JSONObject travelAction = travelActions.getJSONObject(index);
            if (RESERVATION_ONLY.equals(travelAction.optString("type"))) {
                return travelAction;
            }
        }
        return null;
    }

    public static String timetableRequest(String travelActionResponse, LocalDateTime searchFrom) throws JSONException {
        JSONObject travelAction = reservationOnlyTravelAction(travelActionResponse);
        if (travelAction == null) {
            return null;
        }
        JSONObject debugFilter = new JSONObject().put("noAggregationFilter", false).put("noEqclassFilter", false)
                .put("noNrtpathFilter", false).put("noPaymentFilter", false).put("useTripartFilter", false)
                .put("noVbxFilter", false).put("noCategoriesFilter", false);
        JSONObject filter = new JSONObject().put("regionaltrains", false).put("direct", false).put("wheelchair", false)
                .put("bikes", false).put("trains", false).put("motorail", false).put("connections", new JSONArray());
        return new JSONObject()
                .put("travelActionId", travelAction.optString("id"))
                .put("datetimeDeparture", searchFrom.toString() + ":00.000")
                .put("filter", filter)
                .put("passengers", new JSONArray().put(anonymousAdult()))
                .put("count", 5)
                .put("debugFilter", debugFilter)
                .put("sortType", "DEPARTURE")
                .put("from", travelAction.opt("from"))
                .put("to", travelAction.opt("to"))
                .put("timeout", new JSONObject())
                .toString();
    }

    public static String connectionId(String timetableResponse, String trainNumber, LocalDateTime departure) throws JSONException {
        String[] match = timetableConnection(timetableResponse, trainNumber, departure);
        return match == null ? null : match[0];
    }

    public static String[] timetableConnection(String timetableResponse, String trainNumber, LocalDateTime departure) throws JSONException {
        String departureMinute = departure.toString().substring(0, 16);
        JSONArray connections = new JSONObject(timetableResponse).optJSONArray("connections");
        String[] onlyTrainAtThatMinute = null;
        int trainsAtThatMinute = 0;
        for (int index = 0; connections != null && index < connections.length(); index++) {
            JSONObject connection = connections.getJSONObject(index);
            JSONArray sections = connection.optJSONArray("sections");
            for (int sectionIndex = 0; sections != null && sectionIndex < sections.length(); sectionIndex++) {
                JSONObject section = sections.getJSONObject(sectionIndex);
                JSONObject category = section.optJSONObject("category");
                JSONObject from = section.optJSONObject("from");
                if (category == null || from == null || !from.optString("departure").startsWith(departureMinute)) {
                    continue;
                }
                String[] candidate = {connection.optString("id", null), category.optString("number")};
                if (trainNumber.equals(category.optString("number")) || trainNumber.equals(category.optString("parallelNumber"))) {
                    return candidate;
                }
                if (onlyTrainAtThatMinute == null || !onlyTrainAtThatMinute[1].equals(candidate[1])) {
                    trainsAtThatMinute++;
                }
                onlyTrainAtThatMinute = candidate;
            }
        }
        return trainsAtThatMinute == 1 ? onlyTrainAtThatMinute : null;
    }

    public static String offersRequest(String connectionId) throws JSONException {
        return new JSONObject()
                .put("selection", new JSONObject().put("connectionId", connectionId).put("offerSections", new JSONArray()))
                .put("ignoreSelectionOnOfferChange", true)
                .put("passengers", new JSONArray().put(anonymousAdult()))
                .toString();
    }

    public static String[] reservationOffer(String offersResponse) throws JSONException {
        JSONArray offerSections = new JSONObject(offersResponse).optJSONArray("offerSections");
        String[] fallback = null;
        for (int index = 0; offerSections != null && index < offerSections.length(); index++) {
            JSONObject reservationOnly = offerSections.getJSONObject(index).optJSONObject("reservationOnly");
            JSONArray offers = reservationOnly == null ? null : reservationOnly.optJSONArray("offers");
            for (int offerIndex = 0; offers != null && offerIndex < offers.length(); offerIndex++) {
                JSONObject offer = offers.getJSONObject(offerIndex);
                String[] candidate = {offer.optString("id"), offer.optString("class")};
                if (PREFERRED_CLASS.equals(candidate[1])) {
                    return candidate;
                }
                if (fallback == null) {
                    fallback = candidate;
                }
            }
        }
        return fallback;
    }

    public static String reservationDetailsRequest(String connectionId, String offerId, String seatClass) throws JSONException {
        JSONObject reservationOnly = new JSONObject().put("isSelected", true).put("offerId", offerId).put("class", seatClass);
        return new JSONObject()
                .put("selection", new JSONObject().put("connectionId", connectionId)
                        .put("offerSections", new JSONArray().put(new JSONObject().put("reservationOnly", reservationOnly).put("id", "0"))))
                .toString();
    }

    public static ReservationRide ride(String reservationDetailsResponse, String trainNumber) throws JSONException {
        return findRide(new JSONObject(reservationDetailsResponse), trainNumber);
    }

    private static ReservationRide findRide(Object node, String trainNumber) throws JSONException {
        if (node instanceof JSONObject) {
            JSONObject object = (JSONObject) node;
            JSONObject graphical = object.optJSONObject("graphical");
            JSONObject ride = graphical == null ? null : graphical.optJSONObject("ride");
            if (ride != null && trainNumber.equals(ride.optString("number"))) {
                return new ReservationRide(ride.optString("category"), ride.optString("number"), ride.optLong("from"),
                        ride.optLong("to"), ride.optString("departure"), ride.optLong("origin"),
                        ride.optString("originDeparture"), ride.optLong("destination"));
            }
            JSONArray names = object.names();
            for (int index = 0; names != null && index < names.length(); index++) {
                ReservationRide found = findRide(object.get(names.getString(index)), trainNumber);
                if (found != null) {
                    return found;
                }
            }
        } else if (node instanceof JSONArray) {
            JSONArray array = (JSONArray) node;
            for (int index = 0; index < array.length(); index++) {
                ReservationRide found = findRide(array.get(index), trainNumber);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    private static JSONObject anonymousAdult() throws JSONException {
        return new JSONObject()
                .put("me", true)
                .put("remembered", true)
                .put("markedForDeath", false)
                .put("challengedFlags", new JSONObject().put("hasHandicappedPass", false).put("hasAssistanceDog", false)
                        .put("hasWheelchair", false).put("hasAttendant", false))
                .put("cards", new JSONArray())
                .put("relations", new JSONArray())
                .put("id", 1)
                .put("type", "ADULT");
    }
}
