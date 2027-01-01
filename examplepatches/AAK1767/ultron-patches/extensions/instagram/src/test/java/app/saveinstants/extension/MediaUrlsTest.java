package app.saveinstants.extension;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

import java.net.URL;
import org.junit.Test;

/** The extension fetches only HTTPS addresses on Meta's media servers. These are the cases that must not slip through. */
public class MediaUrlsTest {
    private static String refusal(String url) throws Exception {
        return MediaUrls.refusal(new URL(url));
    }

    @Test
    public void metaMediaHostsAreAllowed() throws Exception {
        assertNull(refusal("https://scontent-bom1-1.cdninstagram.com/v/t51/a.jpg"));
        assertNull(refusal("https://instagram.fbom1-1.fna.fbcdn.net/v/a.mp4"));
        assertNull(refusal("https://cdninstagram.com/a.jpg"));
    }

    @Test
    public void plainHttpIsRefused() throws Exception {
        assertNotNull(refusal("http://scontent.cdninstagram.com/a.jpg"));
    }

    @Test
    public void otherHostsAreRefused() throws Exception {
        assertNotNull(refusal("https://example.com/a.jpg"));
    }

    @Test
    public void lookAlikeHostsAreRefused() throws Exception {
        assertNotNull(refusal("https://evilcdninstagram.com/a.jpg"));
        assertNotNull(refusal("https://cdninstagram.com.evil.example/a.jpg"));
        assertNotNull(refusal("https://scontent.cdninstagram.com@evil.example/a.jpg"));
    }
}