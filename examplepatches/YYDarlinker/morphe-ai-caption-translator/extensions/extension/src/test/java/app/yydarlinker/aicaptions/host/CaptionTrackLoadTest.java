package app.yydarlinker.aicaptions.host;

import org.junit.Test;

import java.net.HttpURLConnection;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;

public class CaptionTrackLoadTest {
    @Test public void cancelDisconnectsOffCallerThreadInEitherOrder() throws Exception {
        for (boolean cancelFirst : new boolean[]{true, false}) {
            var calls = new LinkedBlockingQueue<Thread>();
            var connection = new HttpURLConnection(null) {
                @Override public void disconnect() { calls.add(Thread.currentThread()); }
                @Override public void connect() {}
                @Override public boolean usingProxy() { return false; }
            };
            var load = new CaptionTrackLoad();
            if (cancelFirst) load.cancel();
            load.onConnection(connection);
            load.cancel();
            load.onConnection(null);
            assertTrue(load.isCancelled());
            var thread = calls.poll(3, TimeUnit.SECONDS);
            assertNotNull(thread);
            assertNotSame(Thread.currentThread(), thread);
        }
    }
}
