package app.morphed.extension.twitch.vpn;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/** Where the tunnel's connections get their addresses from, and how long they are kept. */
public class TunnelNamesTest {
    private static final byte[] A = {(byte) 151, 101, 2, (byte) 214}, B = {(byte) 151, 101, 66, (byte) 214};
    private final long[] now = {1_000_000};
    private final List<String> asked = Collections.synchronizedList(new ArrayList<>());

    @Before
    public void nothingKept() {
        TunnelNames.forgetAll();
    }

    private TunnelNames.Named answers(String name, int ttl, byte[]... addresses) {
        return answers(name, true, ttl, addresses);
    }

    private TunnelNames.Named answers(String name, boolean forPlace, int ttl, byte[]... addresses) {
        return new TunnelNames.Named(name, forPlace, (host, timeoutMs) -> {
            asked.add(name + " " + timeoutMs);
            return new IpStack.Dns.Answer(Arrays.asList(addresses), ttl);
        });
    }

    /** A source that fails after taking this long. */
    private TunnelNames.Named fails(String name, long takesMs) {
        return new TunnelNames.Named(name, true, (host, timeoutMs) -> {
            asked.add(name + " " + timeoutMs);
            now[0] += takesMs;
            throw new IOException("no answer");
        });
    }

    private TunnelNames names(String place, TunnelNames.Named... sources) {
        return new TunnelNames(place, Arrays.asList(sources), () -> now[0]);
    }

    @Test
    public void theFirstSourceThatAnswersIsTaken() throws IOException {
        TunnelNames names = names("nl", answers("first", 300, A, B), answers("second", 300, B));
        List<byte[]> addresses = names.addresses("gql.twitch.tv", 5000);
        assertEquals(2, addresses.size());
        assertArrayEquals(A, addresses.get(0));
        assertEquals(Collections.singletonList("first 2000"), asked);
    }

    @Test
    public void theNextSourceIsAskedWhenOneFailsOrHasNoAddress() throws IOException {
        TunnelNames names = names("nl", fails("first", 100), answers("empty", 300), answers("third", 300, B));
        assertArrayEquals(B, names.addresses("gql.twitch.tv", 5000).get(0));
        assertEquals(Arrays.asList("first 2000", "empty 2000", "third 2000"), asked);
    }

    @Test
    public void anAnswerIsKeptAsLongAsItHoldsForLaterTunnelsToTheServerToo() throws IOException {
        names("nl", answers("first", 120, A)).addresses("gql.twitch.tv", 5000);
        TunnelNames later = names("nl", answers("later", 120, B)); // (the next tunnel to the same server)
        now[0] += 119_000;
        assertArrayEquals(A, later.addresses("GQL.twitch.tv", 5000).get(0));
        assertEquals("not asked again", 1, asked.size());
        now[0] += 2_000;
        assertArrayEquals("asked anew once it no longer holds", B, later.addresses("gql.twitch.tv", 5000).get(0));
    }

    @Test
    public void anotherServerAsksForItself() throws IOException {
        names("nl", answers("first", 300, A)).addresses("gql.twitch.tv", 5000);
        assertArrayEquals("an address is for the place it was asked from", B,
                names("us", answers("there", 300, B)).addresses("gql.twitch.tv", 5000).get(0));
    }

    @Test
    public void shortAndLongAnswersAreKeptWithinLimits() throws IOException {
        TunnelNames names = names("nl", answers("first", 0, A));
        names.addresses("a.example", 5000);
        now[0] += (TunnelNames.MIN_TTL_S - 1) * 1000L;
        names.addresses("a.example", 5000);
        assertEquals("an answer that holds no time is still kept a little", 1, asked.size());
        TunnelNames longer = names("nl", answers("long", 86_400, A));
        longer.addresses("b.example", 5000);
        now[0] += (TunnelNames.MAX_TTL_S + 1) * 1000L;
        longer.addresses("b.example", 5000);
        assertEquals("a long one is asked again after a while", 3, asked.size());
    }

    @Test
    public void aSourceThatFailedIsLeftOutForAWhile() throws IOException {
        TunnelNames names = names("nl", fails("dead", 2000), answers("alive", 30, A));
        names.addresses("gql.twitch.tv", 8000);
        names.addresses("usher.ttvnw.net", 8000);
        assertEquals("the second name doesn't wait for it again", Arrays.asList("dead 2000", "alive 2000", "alive 2000"), asked);
        now[0] += TunnelNames.REST_MS + 1;
        names.addresses("video.example", 8000);
        assertEquals("dead 2000", asked.get(3));
    }

    @Test
    public void whenEverySourceIsLeftOutAllAreAskedAgain() {
        TunnelNames names = names("nl", fails("one", 10), fails("two", 10));
        for (int i = 0; i < 2; i++) {
            try {
                names.addresses("gql.twitch.tv", 5000);
                fail();
            } catch (IOException expected) {
                assertEquals("gql.twitch.tv couldn't be looked up (one: no answer; two: no answer)", expected.getMessage());
            }
        }
        assertEquals(4, asked.size());
    }

    @Test
    public void noSourceIsAskedPastTheTimeGiven() {
        TunnelNames names = names("nl", fails("slow", 1500), fails("slower", 1400), answers("never", 30, A));
        try {
            names.addresses("gql.twitch.tv", 3000);
            fail();
        } catch (IOException expected) {
            assertTrue(expected.getMessage(), expected.getMessage().endsWith("no time was left for never)"));
        }
        assertEquals("each gets what is left, at most its share", Arrays.asList("slow 2000", "slower 1500"), asked);
    }

    @Test
    public void anAddressThatFailedGoesLast() throws IOException {
        TunnelNames names = names("nl", answers("first", 300, A, B));
        names.addresses("gql.twitch.tv", 5000);
        names.failed("gql.twitch.tv", A);
        List<byte[]> addresses = names.addresses("gql.twitch.tv", 5000);
        assertArrayEquals(B, addresses.get(0));
        assertArrayEquals(A, addresses.get(1));
        names.failed("gql.twitch.tv", new byte[]{1, 2, 3, 4}); // (not one of its addresses: nothing changes)
        assertEquals(2, names.addresses("gql.twitch.tv", 5000).size());
    }

    @Test
    public void anAddressNeedsNoLookup() throws IOException {
        TunnelNames names = names("nl", fails("never", 0));
        assertArrayEquals(new byte[]{1, 1, 1, 1}, names.addresses("1.1.1.1", 5000).get(0));
        assertTrue(asked.isEmpty());
    }

    @Test
    public void anAnswerFromElsewhereIsKeptForItsTunnelOnly() throws IOException {
        TunnelNames tunnel = names("nl", fails("through the VPN", 10), answers("the phone", false, 60, A));
        assertArrayEquals(A, tunnel.addresses("gql.twitch.tv", 5000).get(0));
        tunnel.addresses("gql.twitch.tv", 5000);
        assertEquals("kept for this tunnel", 2, asked.size());
        TunnelNames next = names("nl", answers("through the VPN", 300, B)); // (the next tunnel to the same server)
        assertArrayEquals("the next tunnel asks for itself", B, next.addresses("gql.twitch.tv", 5000).get(0));
    }

    @Test
    public void anAnswerWhoseAddressesAllFailedIsAskedAnew() throws IOException {
        TunnelNames names = names("nl", answers("first", 300, A, B));
        names.addresses("gql.twitch.tv", 5000);
        names.failed("gql.twitch.tv", A);
        names.addresses("gql.twitch.tv", 5000);
        assertEquals("one still to try: kept", 1, asked.size());
        names.failed("gql.twitch.tv", B);
        names.addresses("gql.twitch.tv", 5000);
        assertEquals("none left: asked anew", 2, asked.size());
        names.failed("gql.twitch.tv", A);
        names.failed("gql.twitch.tv", B);
        names("nl", answers("later", 300, A)).addresses("gql.twitch.tv", 5000);
        assertEquals("dropped for later tunnels to the server too", "later 2000", asked.get(2));
    }

    @Test
    public void afterAFailedAnswerFromElsewhereTheSourcesForThePlaceAreAskedAgain() throws IOException {
        boolean[] up = {false}; // (the tunnel's own lookups: silent at first)
        TunnelNames.Named through = new TunnelNames.Named("through the VPN", true, (host, timeoutMs) -> {
            asked.add("through the VPN");
            if (!up[0]) throw new IOException("no answer");
            return new IpStack.Dns.Answer(Collections.singletonList(B), 300);
        });
        TunnelNames names = names("nl", through, answers("the phone", false, 60, A));
        assertArrayEquals(A, names.addresses("gql.twitch.tv", 5000).get(0));
        up[0] = true;
        names.failed("gql.twitch.tv", A); // (the server at the phone's address closed the connection)
        assertArrayEquals("asked through the VPN again, though it failed a moment ago", B,
                names.addresses("gql.twitch.tv", 5000).get(0));
        assertEquals(Arrays.asList("through the VPN", "the phone 2000", "through the VPN"), asked);
    }

    @Test
    public void aSourceIsLeftBehindWhenItTakesLongerThanItsTime() {
        TunnelNames.Named stuck = new TunnelNames.Named("stuck", true, (host, timeoutMs) -> {
            try {
                Thread.sleep(10_000); // (as a lookup whose every step gets a little, each within its own limit)
            } catch (InterruptedException e) {
                throw new IOException("Interrupted");
            }
            return new IpStack.Dns.Answer(Collections.singletonList(B), 300);
        });
        TunnelNames names = new TunnelNames("nl", Arrays.asList(stuck, answers("next", 30, A)), System::currentTimeMillis);
        long started = System.currentTimeMillis();
        try {
            names.addresses("gql.twitch.tv", 450);
            fail("stuck took all the time there was");
        } catch (IOException expected) {
            assertEquals("gql.twitch.tv couldn't be looked up (stuck: no answer in 450 ms; no time was left for next)",
                    expected.getMessage());
        }
        long took = System.currentTimeMillis() - started;
        assertTrue("took " + took + " ms", took >= 400 && took < 2000);
    }

    @Test
    public void aSourceCutShortByTheCallersTimeIsntLeftOut() throws IOException {
        TunnelNames names = names("nl", fails("slow", 700), answers("next", 30, A));
        names.addresses("gql.twitch.tv", 900); // (900 ms was all the caller had for it: it may well be fine)
        names.addresses("usher.ttvnw.net", 8000);
        assertEquals(Arrays.asList("slow 900", "next 200", "slow 2000", "next 2000"), asked);
        names.addresses("video.example", 8000);
        assertEquals("with its whole time, it is", "next 2000", asked.get(4));
    }
}
