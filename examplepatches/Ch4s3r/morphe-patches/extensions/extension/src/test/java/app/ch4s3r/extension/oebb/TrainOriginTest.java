package app.ch4s3r.extension.oebb;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.time.LocalDateTime;

public class TrainOriginTest {
    @Test
    public void railjetFromBolzanoStartsThereEarlierTheSameDay() throws Exception {
        LocalDateTime boardingInSalzburg = LocalDateTime.of(2026, 12, 6, 12, 7);

        TrainOrigin origin = TrainOrigin.parse(TestFormations.resource("/oebb/hafas-journeymatch-rjx186.json"), boardingInSalzburg);

        assertEquals("8300084", origin.stationNumber);
        assertEquals(LocalDateTime.of(2026, 12, 6, 7, 24), origin.departure);
    }

    @Test
    public void nightTrainStartedTheEveningBefore() throws Exception {
        String response = "{\"svcResL\":[{\"res\":{\"jnyL\":[{\"jid\":\"2|#VN#1#FR#8000261#FT#2240#TO#8103000#\"}]}}]}";

        TrainOrigin origin = TrainOrigin.parse(response, LocalDateTime.of(2026, 12, 6, 6, 10));

        assertEquals(LocalDateTime.of(2026, 12, 5, 22, 40), origin.departure);
    }

    @Test
    public void unknownTrainHasNoOrigin() throws Exception {
        assertNull(TrainOrigin.parse("{\"svcResL\":[{\"res\":{\"jnyL\":[]}}]}", LocalDateTime.now()));
    }

    @Test
    public void searchRequestAsksForTheTrainOnItsDay() throws Exception {
        String request = TrainOrigin.journeySearchRequest("RJX 186", LocalDateTime.of(2026, 12, 6, 12, 7));

        assertTrue(request.contains("\"input\":\"RJX 186\""));
        assertTrue(request.contains("\"date\":\"20261206\""));
    }
}
