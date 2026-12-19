package app.dabrogost.extension.twitch.proxy;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import org.junit.Test;

public final class ProxyStreamOptionsHooksTest {

    public static final class FakeUnavailableQuality {
        private final String name;
        private final List<String> authReasons;

        FakeUnavailableQuality(String name, String... authReasons) {
            this.name = name;
            this.authReasons = Arrays.asList(authReasons);
        }

        public String getName() {
            return name;
        }

        public List<String> getAuthReasons() {
            return authReasons;
        }
    }

    @Test
    public void nullAndEmptySetsPassThrough() {
        assertNull(ProxyStreamOptionsHooks.filterUnavailableQualities(null, true));
        Set<Object> empty = Collections.emptySet();
        assertSame(empty, ProxyStreamOptionsHooks.filterUnavailableQualities(empty, true));
    }

    @Test
    public void passesThroughUnmodifiedWhenProxyIsInactive() {
        Set<Object> input = new HashSet<>();
        input.add(new FakeUnavailableQuality("1440p60", "AUTHZ_NOT_LOGGED_IN"));

        Set<?> result = ProxyStreamOptionsHooks.filterUnavailableQualities(input, false);

        assertSame(input, result);
        assertEquals(1, result.size());
    }

    @Test
    public void dropsNotLoggedInUnavailableQualityWhenProxyIsActive() {
        FakeUnavailableQuality q1440 = new FakeUnavailableQuality("1440p60", "AUTHZ_NOT_LOGGED_IN");
        Set<Object> input = new HashSet<>();
        input.add(q1440);

        Set<?> result = ProxyStreamOptionsHooks.filterUnavailableQualities(input, true);

        assertTrue(result.isEmpty());
    }

    @Test
    public void preservesNonLoginRestrictionsWhenProxyIsActive() {
        FakeUnavailableQuality q1440 = new FakeUnavailableQuality("1440p60", "AUTHZ_NOT_LOGGED_IN");
        FakeUnavailableQuality qSub = new FakeUnavailableQuality("1080p60", "AUTHZ_NOT_SUBSCRIBED");
        FakeUnavailableQuality qGeo = new FakeUnavailableQuality("720p60", "AUTHZ_GEO");
        FakeUnavailableQuality qCodec = new FakeUnavailableQuality("4k60");
        Set<Object> input = new LinkedHashSet<>();
        input.add(qSub);
        input.add(q1440);
        input.add(qGeo);
        input.add(qCodec);

        Set<?> result = ProxyStreamOptionsHooks.filterUnavailableQualities(input, true);

        assertEquals(3, result.size());
        assertFalse(result.contains(q1440));
        assertTrue(result.contains(qSub));
        assertTrue(result.contains(qGeo));
        assertTrue(result.contains(qCodec));
    }

    @Test
    public void returnsOriginalSetWhenNothingFiltered() {
        Set<Object> input = new HashSet<>();
        input.add(new FakeUnavailableQuality("1080p60", "AUTHZ_NOT_SUBSCRIBED"));

        Set<?> result = ProxyStreamOptionsHooks.filterUnavailableQualities(input, true);

        assertSame(input, result);
    }

    @Test
    public void dropsItemWithCombinedAuthReasonsIncludingNotLoggedIn() {
        FakeUnavailableQuality combined = new FakeUnavailableQuality(
                "1440p60", "AUTHZ_NOT_SUBSCRIBED", "AUTHZ_NOT_LOGGED_IN");
        Set<Object> input = new HashSet<>();
        input.add(combined);

        Set<?> result = ProxyStreamOptionsHooks.filterUnavailableQualities(input, true);

        assertTrue(result.isEmpty());
    }

    @Test
    public void failsOpenForUnknownObjectsWithoutGetAuthReasons() {
        Set<Object> input = new HashSet<>();
        Object unknown = new Object();
        input.add(unknown);

        Set<?> result = ProxyStreamOptionsHooks.filterUnavailableQualities(input, true);

        assertSame(input, result);
        assertTrue(result.contains(unknown));
    }

    @Test
    public void delegatesToProxyConfigActiveState() {
        FakeUnavailableQuality q1440 = new FakeUnavailableQuality("1440p60", "AUTHZ_NOT_LOGGED_IN");
        Set<Object> input = new HashSet<>();
        input.add(q1440);

        boolean prevEnabled = ProxyConfig.isEnabledFlag();
        String prevUrl = ProxyConfig.getConfiguredUrl();
        try {
            ProxyConfig.saveSettings(false, "");
            assertSame(input, ProxyStreamOptionsHooks.filterUnavailableQualities(input));

            ProxyConfig.saveSettings(true, "https://proxy.example.com:443");
            Set<?> filtered = ProxyStreamOptionsHooks.filterUnavailableQualities(input);
            assertTrue(filtered.isEmpty());
        } finally {
            ProxyConfig.saveSettings(prevEnabled, prevUrl);
        }
    }
}
