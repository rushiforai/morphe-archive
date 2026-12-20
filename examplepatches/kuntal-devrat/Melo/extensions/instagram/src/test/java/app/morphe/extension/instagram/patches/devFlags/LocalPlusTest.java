package app.morphe.extension.instagram.patches.devFlags;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

public class LocalPlusTest {
    @Test
    public void applyForcesPlusGatesAndQuotas() {
        Map<String, Boolean> booleans = new HashMap<>();
        Map<String, Long> longs = new HashMap<>();

        LocalPlus.apply(booleans, longs);

        assertEquals(Boolean.TRUE, booleans.get("123645::1")); // has_access_to_ig_plus
        assertEquals(Boolean.TRUE, booleans.get("107913::0")); // story peeks
        assertEquals(Boolean.TRUE, booleans.get("117726::0")); // message peek
        assertEquals(Boolean.FALSE, booleans.get("117726::1")); // message peek upsell off
        assertEquals(Boolean.FALSE, booleans.get("117726::2")); // no tap-to-preview nux
        assertEquals(Boolean.TRUE, booleans.get("136813::0")); // read-only mode on
        assertEquals(Boolean.FALSE, booleans.get("136813::2")); // read-only plus benefit gate off
        assertEquals(Boolean.FALSE, booleans.get("136688::18")); // message peek orbit off
        assertEquals(Boolean.TRUE, booleans.get("136688::19")); // disable IG Plus orbit
        assertEquals(Boolean.FALSE, booleans.get("127659::0")); // upsell migration off
        assertEquals(Boolean.FALSE, booleans.get("127659::8")); // message peek context menu upsell off
        assertEquals(Boolean.FALSE, booleans.get("158827::1")); // story peek server freemium off
        assertEquals(Boolean.FALSE, booleans.get("107913::49")); // no one-tap nux peek on a plain tap
        assertEquals(Boolean.FALSE, booleans.get("107913::45")); // freemium peek mode off (it taps, not holds)
        assertEquals(Boolean.FALSE, booleans.get("107913::46")); // no freemium nux
        assertNull(booleans.get("125004")); // never force universal id that enables 125004::0 upsell
        assertEquals(Boolean.FALSE, booleans.get("125004::0")); // story fonts upsell off
        assertEquals(Long.valueOf(100), longs.get("106589::2"));
    }
}
