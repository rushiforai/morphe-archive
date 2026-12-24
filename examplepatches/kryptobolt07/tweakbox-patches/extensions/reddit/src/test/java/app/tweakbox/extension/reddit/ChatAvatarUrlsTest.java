package app.tweakbox.extension.reddit;

import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ChatAvatarUrlsTest {
    @Test public void snoovatarBeatsNsfwAndIcon() {
        assertEquals("snoo", ChatAvatarUrls.pickUserAvatar("t2_a", "snoo", "icon", true));
        assertEquals("icon", ChatAvatarUrls.pickUserAvatar("t2_a", null, "icon", false));
        assertEquals(ChatAvatarUrls.defaultRedditAvatarUrl("t2_a"), ChatAvatarUrls.pickUserAvatar("t2_a", null, "icon", true));
    }

    @Test public void lookupAcceptsMatrixAndBareIds() {
        Map<String, String> map = new HashMap<>();
        ChatAvatarUrls.putUserAvatar(map, "@abc:reddit.com", "url");
        assertEquals("url", ChatAvatarUrls.lookupUserAvatar(map, "abc"));
        assertEquals("url", ChatAvatarUrls.lookupUserAvatar(map, "@abc:reddit.com"));
        assertNull(ChatAvatarUrls.lookupUserAvatar(map, "other"));
    }

    @Test public void defaultAvatarIsDeterministic() {
        assertEquals("https://www.redditstatic.com/avatars/defaults/v2/avatar_default_1.png",
                ChatAvatarUrls.defaultRedditAvatarUrl("t2_9"));
        assertNull(ChatAvatarUrls.defaultRedditAvatarUrl(""));
    }

    @Test public void cleanUrlDecodesAmpersands() {
        assertEquals("a&b", ChatAvatarUrls.cleanUrl("a&amp;b"));
        assertNull(ChatAvatarUrls.cleanUrl(""));
    }
}
