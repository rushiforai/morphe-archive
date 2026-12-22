package app.threadripper.extension.youtube;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.os.SystemProperties;

import org.junit.After;
import org.junit.Test;

import java.util.Collections;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;

public class SessionTest {
    @After public void reset() {
        SystemProperties.settings.clear();
    }

    @Test(timeout = 5000)
    public void singleConnectionModeKeepsOneRequestForTheWholeRange() throws Exception {
        SystemProperties.settings.put("threads", "1");
        SystemProperties.settings.put("chunk_kib", "65536");
        FakeCronet net = new FakeCronet();
        Session session = new Session(net, FakeCronet.URL, Collections.emptyMap(), 123, 2 << 20, Config.get());
        FutureTask<Boolean> opening = new FutureTask<>(session::open);
        new Thread(opening).start();
        try {
            FakeCronet.Request only = net.next();
            only.respond(200);
            assertTrue(opening.get(2, TimeUnit.SECONDS));
            assertEquals(123, only.from);
            assertEquals(122 + (2 << 20), only.to);
            assertTrue(net.sent.isEmpty());
        } finally {
            session.close();
        }
    }

    @Test(timeout = 5000)
    public void normalAndFastPlaybackKeepEightSlotsFilledPastFortyFiveSeconds() throws Exception {
        int size = 64 * 1024;
        SystemProperties.settings.put("chunk_kib", "64");
        for (float speed : new float[]{1, 3}) {
            FakeCronet net = new FakeCronet();
            Session session = new Session(net, FakeCronet.URL, Collections.emptyMap(), 0, 40 * size, Config.get());
            FutureTask<Boolean> opening = new FutureTask<>(session::open);
            new Thread(opening).start();
            try {
                byte[] data = new byte[size];
                for (int i = 0; i < 24; i++) {
                    assertTrue(Preload.shouldContinueLoading(false, i * size, 128 << 20,
                            (45L + i * 5) * 1_000_000, speed));
                    FakeCronet.Request next = net.next();
                    assertEquals((long) i * size, next.from);
                    next.respond(200);
                    assertTrue(opening.get(2, TimeUnit.SECONDS));
                    next.finish(data);
                    assertEquals(size, session.read(data, 0, size));
                    assertEquals(8, net.sent.size());
                }
            } finally {
                session.close();
            }
        }
    }

    @Test(timeout = 5000)
    public void laterSuccessCannotHideARejectedFirstChunk() throws Exception {
        FakeCronet net = new FakeCronet();
        Session session = new Session(net, FakeCronet.URL, Collections.emptyMap(), 0, 2 << 20, Config.get());
        FutureTask<Boolean> opening = new FutureTask<>(session::open);
        new Thread(opening).start();
        try {
            FakeCronet.Request first = net.next();
            FakeCronet.Request second = net.next();
            second.respond(200);
            first.respond(403);
            assertFalse("the app must handle this range", opening.get(2, TimeUnit.SECONDS));
            assertTrue(second.cancelled);
        } finally {
            session.close();
            opening.cancel(true);
        }
    }
}
