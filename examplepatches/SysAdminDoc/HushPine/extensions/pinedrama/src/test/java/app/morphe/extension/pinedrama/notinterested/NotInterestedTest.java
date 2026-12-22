package app.morphe.extension.pinedrama.notinterested;

import static org.junit.Assert.*;

import app.morphe.extension.pinedrama.SettingsContextRule;
import app.morphe.extension.shared.Utils;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

/**
 * The button sends PineDrama's own share sheet request: disLikeAweme with the feed's channel, no
 * commit type and two zeros, once per video, and a failed send can be tried again.
 */
@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
public class NotInterestedTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();
    private final List<String> sent = new ArrayList<>();

    @Before public void reset() throws Exception {
        Utils.awaitBackgroundTasksForTests();
        NotInterested.resetForTests();
    }

    @After public void restore() throws Exception {
        Utils.awaitBackgroundTasksForTests();
        NotInterested.resetForTests();
    }

    @Test public void sendsTheShareRowsArgumentsOncePerVideo() throws Exception {
        NotInterested.senderForTests = (video, channel, commitType, third, fourth) -> {
            sent.add(((Video) video).aid + "|" + channel + "|" + commitType + "|" + third + "|" + fourth);
            return ((Video) video).aid;
        };
        NotInterested.submit(new Video("7"));
        Utils.awaitBackgroundTasksForTests();
        NotInterested.submit(new Video("7"));
        Utils.awaitBackgroundTasksForTests();
        assertEquals("the feed's channel is 0 and its share sheet sends no commit type",
                Arrays.asList("7|0||0|0"), sent);

        NotInterested.submit(new Video("8"));
        Utils.awaitBackgroundTasksForTests();
        assertEquals(Arrays.asList("7|0||0|0", "8|0||0|0"), sent);
    }

    @Test public void aFailedSendCanBeTriedAgain() throws Exception {
        boolean[] fail = {true};
        NotInterested.senderForTests = (video, channel, commitType, third, fourth) -> {
            sent.add(((Video) video).aid);
            if (fail[0]) throw new IllegalStateException("offline");
            return ((Video) video).aid;
        };
        NotInterested.submit(new Video("9"));
        Utils.awaitBackgroundTasksForTests();
        fail[0] = false;
        NotInterested.submit(new Video("9"));
        Utils.awaitBackgroundTasksForTests();
        assertEquals("a send that threw was remembered as sent", Arrays.asList("9", "9"), sent);
    }

    @Test public void noVideoSendsNothing() throws Exception {
        NotInterested.senderForTests = (video, channel, commitType, third, fourth) -> {
            sent.add("sent");
            return "";
        };
        NotInterested.submit(null);
        Utils.awaitBackgroundTasksForTests();
        assertTrue(sent.isEmpty());
    }

    /** Stands in for an Aweme: Reflect reads getAid(). */
    public static final class Video {
        private final String aid;
        Video(String aid) { this.aid = aid; }
        public String getAid() { return aid; }
    }
}
