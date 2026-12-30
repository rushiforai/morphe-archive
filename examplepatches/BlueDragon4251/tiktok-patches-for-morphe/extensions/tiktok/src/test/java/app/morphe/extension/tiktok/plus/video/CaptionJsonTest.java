package app.morphe.extension.tiktok.plus.video;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
public class CaptionJsonTest {
    @Test public void supportsTimedUtterancesWithoutInterpretingOtherMetadata() throws Exception {
        Transcript parsed = CaptionTrack.parse("{\"language\":\"en\",\"utterances\":["
                + "{\"start_time\":4400,\"end_time\":5100,\"text\":\"Open Settings\"},"
                + "{\"startTime\":5500,\"endTime\":7100,\"text\":\"Tap video\"},"
                + "{\"text\":\"No timing\"}]}");
        assertEquals(2, parsed.find("").size());
        assertEquals(4400, parsed.find("settings").get(0).start);
        assertEquals(7100, parsed.find("tap").get(0).end);
        assertTrue(CaptionTrack.parse("{\"metadata\":{\"text\":\"Ignore\"}}").empty());
    }
}
