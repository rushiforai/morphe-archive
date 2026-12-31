package app.template.extension.zalo.chat;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class ExpiredMediaTest {
    @Test
    public void eachMediaIsRetriedOnce() {
        assertTrue(ExpiredMedia.firstTry("a"));
        assertFalse(ExpiredMedia.firstTry("a"));
        assertTrue(ExpiredMedia.firstTry("b"));
        assertFalse(ExpiredMedia.firstTry(null));
    }
}
