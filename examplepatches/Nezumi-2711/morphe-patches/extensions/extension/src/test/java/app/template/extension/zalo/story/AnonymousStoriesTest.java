package app.template.extension.zalo.story;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class AnonymousStoriesTest {
    private static final long HOUR = 60 * 60 * 1000L;

    @Test
    public void remembersAStoryForItsWholeLife() {
        long now = 1000 * HOUR;
        assertFalse(AnonymousStories.isExpired(now, now));
        assertFalse(AnonymousStories.isExpired(now - 24 * HOUR, now));
        assertTrue(AnonymousStories.isExpired(now - 49 * HOUR, now));
        assertTrue(AnonymousStories.isExpired("damaged", now));
    }
}
