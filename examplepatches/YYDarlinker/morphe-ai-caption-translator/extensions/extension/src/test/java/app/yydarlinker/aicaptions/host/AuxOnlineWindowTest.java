package app.yydarlinker.aicaptions.host;

import app.yydarlinker.aicaptions.CaptionSourceUnits;
import app.yydarlinker.aicaptions.CaptionSourceUnits.Unit;

import java.util.List;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.Test;

import static org.junit.Assert.*;

public class AuxOnlineWindowTest {
    private static CaptionSourceUnits units(int generation) {
        return new CaptionSourceUnits("v", 1, "source", 2, generation, "en", List.of(
                new Unit("old", 0, 100, "past", List.of()),
                new Unit("a", 100, 500, "one", List.of()),
                new Unit("b", 500, 900, "one", List.of()),
                new Unit("c", 900, 1500, "two", List.of()),
                new Unit("d", 1500, 1600, "three", List.of()),
                new Unit("e", 11000, 13000, "far", List.of())));
    }

    @Test public void boundedWindowSeekCacheAndStaleCompletion() throws Exception {
        var posts = new LinkedBlockingQueue<Runnable>();
        var requests = new LinkedBlockingQueue<String>();
        var refreshes = new AtomicInteger();
        var field = AuxOnlineWindow.class.getDeclaredField("client");
        field.setAccessible(true);
        var saved = field.get(null);
        var window = new AuxOnlineWindow("de", posts::add, refreshes::incrementAndGet, event -> {});
        try {
            field.set(null, new AuxOnlineClient(() -> 0, (url, body, timeout, call) -> {
                requests.add(url.substring(url.indexOf("&q=") + 3));
                return new AuxOnlineClient.Response(200, "[[[\"ok\"]]]", 0);
            }));
            window.advance(units(1), 100);
            var updated = units(1);
            window.advance(new CaptionSourceUnits("v", 1, "source", 2, 1, "en",
                    updated.units().subList(1, updated.units().size())), 101);
            posts.poll(3, TimeUnit.SECONDS).run();
            var cues = window.advance(units(1), 110);
            assertEquals(2, cues.size());
            assertEquals("b", cues.get(1).id());
            assertEquals(500, cues.get(1).start());
            assertEquals(900, cues.get(1).end());
            var stale = posts.poll(3, TimeUnit.SECONDS);
            window.advance(units(2), 11000);
            stale.run();
            assertEquals(1, refreshes.get());
            var late = posts.poll(3, TimeUnit.SECONDS);
            window.cancel();
            late.run();
            assertEquals(1, refreshes.get());
            assertEquals(2, window.advance(units(3), 100).size());
            posts.poll(3, TimeUnit.SECONDS).run();
            assertEquals(3, window.advance(units(3), 100).size());
            assertEquals(List.of("one", "two", "far", "two"), List.copyOf(requests));
            assertTrue(window.advance(units(3), 1600).isEmpty());
            assertTrue(posts.isEmpty());
            var replacement = new CaptionSourceUnits("v", 1, "other", 2, 3, "en", units(3).units());
            assertTrue(window.advance(replacement, 100).isEmpty());
            posts.poll(3, TimeUnit.SECONDS).run();
            assertEquals("one", List.copyOf(requests).get(4));
        } finally {
            window.cancel();
            field.set(null, saved);
        }
    }
}
