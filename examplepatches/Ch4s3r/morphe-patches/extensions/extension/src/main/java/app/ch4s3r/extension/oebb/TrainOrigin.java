package app.ch4s3r.extension.oebb;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.time.LocalDateTime;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class TrainOrigin {
    public static final String JOURNEY_SEARCH_URL = "https://fahrplan.oebb.at/bin/mgate.exe";
    private static final Pattern ORIGIN_IN_JOURNEY_ID = Pattern.compile("#FR#(\\d+)#FT#(\\d{1,4})#");

    public final String stationNumber;
    public final LocalDateTime departure;

    TrainOrigin(String stationNumber, LocalDateTime departure) {
        this.stationNumber = stationNumber;
        this.departure = departure;
    }

    public static String journeySearchRequest(String trainName, LocalDateTime boardingDeparture) throws JSONException {
        String date = String.format(java.util.Locale.ROOT, "%04d%02d%02d",
                boardingDeparture.getYear(), boardingDeparture.getMonthValue(), boardingDeparture.getDayOfMonth());
        JSONObject request = new JSONObject();
        request.put("lang", "deu");
        request.put("svcReqL", new JSONArray().put(new JSONObject()
                .put("meth", "JourneyMatch")
                .put("req", new JSONObject().put("input", trainName).put("date", date).put("onlyCR", false))));
        request.put("client", new JSONObject().put("id", "OEBB").put("type", "WEB").put("name", "webapp").put("l", "vs_webapp"));
        request.put("ext", "OEBB.1");
        request.put("ver", "1.41");
        request.put("auth", new JSONObject().put("type", "AID").put("aid", "OWDL4fE4ixNiPBBm"));
        return request.toString();
    }

    public static TrainOrigin parse(String journeySearchResponse, LocalDateTime boardingDeparture) throws JSONException {
        JSONArray serviceResults = new JSONObject(journeySearchResponse).optJSONArray("svcResL");
        JSONObject result = serviceResults == null || serviceResults.length() == 0 ? null : serviceResults.getJSONObject(0).optJSONObject("res");
        JSONArray journeys = result == null ? null : result.optJSONArray("jnyL");
        for (int index = 0; journeys != null && index < journeys.length(); index++) {
            Matcher origin = ORIGIN_IN_JOURNEY_ID.matcher(journeys.getJSONObject(index).optString("jid"));
            if (!origin.find()) {
                continue;
            }
            int hoursAndMinutes = Integer.parseInt(origin.group(2));
            LocalDateTime originDeparture = boardingDeparture.toLocalDate()
                    .atTime(hoursAndMinutes / 100 % 24, hoursAndMinutes % 100);
            if (originDeparture.isAfter(boardingDeparture)) {
                originDeparture = originDeparture.minusDays(1);
            }
            return new TrainOrigin(origin.group(1), originDeparture);
        }
        return null;
    }
}
