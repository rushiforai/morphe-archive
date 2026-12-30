package app.southstar21.extension.instagram.reels;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class QuietSharesTest {
    @Test
    public void onlySharedReelsAndPosts() {
        assertTrue(DisableReelsPatch.isSharedPost("direct_v2_clips_share"));
        assertTrue(DisableReelsPatch.isSharedPost("direct_v2_media_share"));
        for (String other : new String[]{null, "", "direct_v2_text", "direct_v2_message", "direct_v2_media",
                "direct_v2_reel_share", "direct_v2_story_share", "direct_v2_reel_mention", "direct_v2_voice_message",
                "direct_v2_generic_new_message", "clips_share"}) {
            assertFalse(DisableReelsPatch.isSharedPost(other));
        }
    }
}
