package app.morphe.extension.mapsautomotive.patches;

import org.json.JSONException;
import org.json.JSONObject;

/**
 * Charging networks and more details of charging stations (patch "Charging networks and station details", switch
 * "charging_details").
 * <p>
 * Maps for Android Automotive can let the driver choose charging networks (the "EV payment filters" row in its Settings
 * and a part of the EV map filters), name the networks on a station's page, and show how to find the charger, as a text
 * and as photos. Four of Google's client parameters turn these on or off. The patch passes the one read of each through
 * this class: true while the feature is on, else Maps' value. Maps still shows each of them only with data from Google.
 * <p>
 * Whether the feature is on is fixed for the process ({@link SafeMode}), so Maps' screens and requests agree.
 */
@SuppressWarnings("unused")
public final class ChargingDetails {
    private static final String TAG = "MorpheChargingDetails";

    /** Google's own values at Maps' last read, null before it. */
    private static volatile Boolean networks, stationNetworks, directions, photos;
    private static volatile Boolean on;

    private ChargingDetails() {
    }

    /** Injection point: whether the driver can choose charging networks. Maps itself also asks whether the car is electric. */
    public static boolean networks(boolean maps) {
        networks = maps;
        return maps || on();
    }

    /** Injection point: whether a station's page names the networks it takes. */
    public static boolean stationNetworks(boolean maps) {
        stationNetworks = maps;
        return maps || on();
    }

    /** Injection point: whether Maps asks for and shows the text on how to find a charger. */
    public static boolean directions(boolean maps) {
        directions = maps;
        return maps || on();
    }

    /** Injection point: whether Maps asks for and shows the photos on how to find a charger. */
    public static boolean photos(boolean maps) {
        photos = maps;
        return maps || on();
    }

    private static boolean on() {
        Boolean known = on;
        if (known == null) {
            on = known = SafeMode.on(SafeMode.CHARGING_DETAILS);
            ReportLog.i(TAG, "charging networks and station details " + (known ? "on" : "off (switched off)"));
        }
        return known;
    }

    /** For the problem report (main process): Google's values, null where Maps has not asked. */
    static JSONObject report() throws JSONException {
        return new JSONObject()
                .put("on", SafeMode.on(SafeMode.CHARGING_DETAILS))
                .put("maps_networks", orNull(networks))
                .put("maps_station_networks", orNull(stationNetworks))
                .put("maps_directions", orNull(directions))
                .put("maps_photos", orNull(photos));
    }

    private static Object orNull(Boolean value) {
        return value != null ? value : JSONObject.NULL;
    }
}
