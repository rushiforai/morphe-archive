package app.threadripper.extension.youtube;

import static android.app.ActivityThread.preferences;
import static android.os.SystemProperties.settings;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.After;
import org.junit.Test;

import java.util.Collections;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;

/** Simulated player times and incoming data. No wall-clock playback or network. */
public class PlaybackReplayTest {
    private static final int READY = 3, BUFFERING = 2;
    private final Object player = new Object();
    private long nowMs;
    private final PathHealth path = new PathHealth(() -> PlaybackBuffer.playbackBlocked(nowMs));

    @After public void reset() {
        PlaybackBuffer.update(player, 0, 0, 1, false, false, 1, false, nowMs);
        preferences.clear();
        settings.clear();
        Config.get();
    }

    private void sample(long timeMs, long endMs, long aheadMs, int state, boolean rebuffering) {
        nowMs = timeMs;
        PlaybackBuffer.update(player, endMs * 1000, aheadMs * 1000, 1, true, true, state, rebuffering, nowMs);
    }

    private boolean start(boolean decision, long aheadMs, boolean rebuffering) {
        StallRecovery.enter(aheadMs * 1000, rebuffering);
        return StallRecovery.shouldStartPlayback(decision);
    }

    @Test(timeout = 2000)
    public void firstStartDrainThenRefillWhileLoadingIsDelayed() {
        preferences.put("tr_rebuffer_enabled", true);
        Config.get();
        sample(1000, 2000, 2000, BUFFERING, false);
        assertFalse("recovery must not force first start", start(false, 2000, false));
        assertTrue(start(true, 3000, false));

        sample(2000, 3000, 3000, READY, false);
        path.sent(nowMs * 1_000_000);
        sample(3000, 3000, 2000, READY, false);
        assertFalse(path.probe(nowMs * 1_000_000));
        sample(4000, 3000, 1000, READY, false);
        assertTrue("a draining player warrants an early check", path.probe(nowMs * 1_000_000));
        sample(5000, 3000, 0, BUFFERING, true);
        assertFalse(start(false, 0, true));
        assertTrue("still empty at the second check", path.probe(nowMs * 1_000_000));

        sample(5900, 4599, 1599, BUFFERING, true);
        assertFalse(start(false, 1599, true));
        sample(6000, 4600, 1600, BUFFERING, true);
        assertFalse("progress cancels the early deadline", path.failed(nowMs * 1_000_000));
        assertTrue(start(false, 1600, true));
    }

    @Test(timeout = 2000)
    public void recoveryIsOptInAndNeverDelaysAnEarlierStart() {
        Config.get();
        assertFalse(start(false, 4999, true));
        preferences.put("tr_rebuffer_enabled", true);
        preferences.put("tr_rebuffer_ms", "2200");
        Config.get();
        assertFalse(start(false, 2199, true));
        assertTrue(start(false, 2200, true));
        assertTrue(start(true, 1000, true));
        settings.put("rebuffer_ms", "0");
        Config.get();
        assertFalse(start(false, 2200, true));
    }

    @Test(timeout = 5000)
    public void aChangedSettingAppliesToTheNextRangeAndSurvivesTemporaryOverrides() throws Exception {
        preferences.put("tr_download_threads", "2");
        checkConcurrentRequests(2);
        settings.put("threads", "3");
        checkConcurrentRequests(3);
        preferences.put("tr_download_threads", "4");
        settings.put("threads", "invalid");
        checkConcurrentRequests(4);
        settings.clear();
        checkConcurrentRequests(4);
    }

    private void checkConcurrentRequests(int expected) throws Exception {
        FakeCronet net = new FakeCronet();
        Session session = new Session(net, FakeCronet.URL, Collections.emptyMap(), 0, 8 << 20, Config.get());
        FutureTask<Boolean> opening = new FutureTask<>(session::open);
        new Thread(opening).start();
        try {
            net.next().respond(200);
            assertTrue(opening.get(2, TimeUnit.SECONDS));
            assertEquals(expected, 1 + net.sent.size());
        } finally {
            session.close();
        }
    }
}
