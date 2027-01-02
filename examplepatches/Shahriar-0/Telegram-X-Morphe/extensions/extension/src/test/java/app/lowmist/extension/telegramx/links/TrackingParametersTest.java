package app.lowmist.extension.telegramx.links;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

import java.util.List;

public class TrackingParametersTest {

    private static void assertCleaned(String expected, String link) {
        assertEquals(expected, TrackingParameters.removeFromLink(link));
    }

    private static void assertUnchanged(String link) {
        assertCleaned(link, link);
    }

    @Test
    public void onlyTrackingIsRemoved() {
        assertCleaned("https://example.com/a", "https://example.com/a?utm_source=telegram");
        assertCleaned("https://example.com/a?id=5", "https://example.com/a?utm_source=x&id=5&fbclid=abc");
        assertCleaned("https://example.com/a?b=1&c=%20&a=", "https://example.com/a?b=1&UTM_Medium=x&c=%20&a=");
        assertCleaned("https://example.com/a#part", "https://example.com/a?gclid=1#part");
    }

    @Test
    public void otherLinksAreNotTouched() {
        assertUnchanged("https://example.com/utm_source=1");
        assertUnchanged("https://example.com/?a&&b=%2F&");
        assertUnchanged("https://example.com/#/page?utm_source=1");
        assertUnchanged("https://example.com/?q=utm_source");
        assertUnchanged("tg://resolve?domain=telegram&start=utm_source");
    }

    @Test
    public void siIsOnlyTrackingOnSomeSites() {
        assertCleaned("https://youtu.be/abc?t=10", "https://youtu.be/abc?si=xyz&t=10");
        assertCleaned("https://open.spotify.com/track/1", "https://open.spotify.com/track/1?si=xyz");
        assertUnchanged("https://notyoutube.com/watch?si=xyz");
    }

    @Test
    public void linksInATextAreFoundLastFirst() {
        String text = "See https://a.com/?utm_id=1 and https://b.com/?x=1, or https://c.com/?x=1&gclid=2.";
        List<TrackingParameters.Change> changes = TrackingParameters.findChanges(text);
        assertEquals(2, changes.size());

        StringBuilder result = new StringBuilder(text);
        for (TrackingParameters.Change change : changes) result.replace(change.start, change.end, change.link);
        assertEquals("See https://a.com/ and https://b.com/?x=1, or https://c.com/?x=1.", result.toString());
    }
}
