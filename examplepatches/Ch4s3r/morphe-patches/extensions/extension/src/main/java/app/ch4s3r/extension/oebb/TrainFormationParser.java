package app.ch4s3r.extension.oebb;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public final class TrainFormationParser {
    private static final int LOCOMOTIVE_KIND_FLAG = 256;

    private TrainFormationParser() {
    }

    public static TrainFormation parse(String liveInfoJson) throws JSONException {
        JSONObject liveInfo = new JSONObject(liveInfoJson);
        JSONObject train = liveInfo.optJSONObject("train");
        if (train == null) {
            return null;
        }

        List<Coach> coaches = new ArrayList<>();
        JSONArray wagons = train.optJSONArray("wagons");
        for (int index = 0; wagons != null && index < wagons.length(); index++) {
            JSONObject wagon = wagons.getJSONObject(index);
            boolean isLocomotive = (wagon.optInt("kind") & LOCOMOTIVE_KIND_FLAG) != 0;
            SeatCapacity capacity = new SeatCapacity(wagon.optInt("capacityFirstClass"), wagon.optInt("capacitySecondClass"),
                    wagon.optInt("capacityBusinessClass"));
            coaches.add(new Coach(wagon.optInt("ranking"), wagon.optDouble("lengthOverBuffers", 0), isLocomotive, capacity));
        }

        JSONObject timetableInfo = liveInfo.optJSONObject("timeTableInfo");
        String platformName = timetableInfo == null ? "" : timetableInfo.optString("platform", "");
        return new TrainFormation(platformName, coaches, parsePlatformLayout(liveInfo.optJSONObject("platform")));
    }

    private static PlatformLayout parsePlatformLayout(JSONObject platform) throws JSONException {
        if (platform == null) {
            return null;
        }
        JSONObject stoppingPoint = platform.optJSONObject("stoppingPoint");
        JSONArray sectorsJson = platform.optJSONArray("sectors");
        if (stoppingPoint == null || sectorsJson == null || sectorsJson.length() == 0) {
            return null;
        }

        List<PlatformSector> sectors = new ArrayList<>();
        for (int index = 0; index < sectorsJson.length(); index++) {
            JSONObject sector = sectorsJson.getJSONObject(index);
            sectors.add(new PlatformSector(sector.optString("name"), sector.optDouble("length", 0)));
        }

        return new PlatformLayout(
                sectors,
                stoppingPoint.optDouble("distance", 0),
                stoppingPointPosition(stoppingPoint.optString("position")),
                !"Back".equals(stoppingPoint.optString("direction"))
        );
    }

    private static PlatformLayout.StoppingPointPosition stoppingPointPosition(String position) {
        if ("Middle".equals(position)) {
            return PlatformLayout.StoppingPointPosition.MIDDLE;
        }
        if ("Back".equals(position)) {
            return PlatformLayout.StoppingPointPosition.BACK;
        }
        return PlatformLayout.StoppingPointPosition.TOP;
    }
}
