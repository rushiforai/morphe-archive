package app.sledgesune.extension.waze;

import static org.junit.Assert.assertEquals;

import org.json.JSONObject;
import org.junit.Test;

public class TripHistoryTest {

    /** Nobody tapped Stop: the walk after parking must not count, also when Waze was restarted in between. */
    @Test
    public void aForgottenDriveEndsAtItsArrival() throws Exception {
        TripHistoryPatch.OpenTrip open = new TripHistoryPatch.OpenTrip();
        open.start = 1_000;
        open.gpsMeters = 20_000;
        open.arrive(5_000);
        open.gpsMeters += 900;
        open.lastSeen = 9_000;

        open = TripHistoryPatch.OpenTrip.fromJson(new JSONObject(open.toJson().toString()));

        assertEquals(20_900, open.gpsMeters, 0); // What a tap on Stop would save.
        assertEquals(5_000, open.endAtArrival());
        assertEquals(20_000, open.gpsMeters, 0);
    }
}
