// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.runtime.syncforreddit.network;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import app.edbfi.behaviour.reddit.api.MoreComments;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import org.junit.Test;

/** Sync's claim on the endpoint; the answer itself is tested in the shared behaviour. */
public final class MoreCommentsAnswerTest {
    @Test
    public void ownsOnlyTheMoreChildrenEndpoint() {
        assertTrue(MoreCommentsAnswer.handles(
                "https://oauth.reddit.com/api/morechildren?always_show_media=1&profile_img=true"));
        assertFalse(MoreCommentsAnswer.handles("https://oauth.reddit.com/comments/abc.json"));
        assertFalse(MoreCommentsAnswer.handles("https://api.redgifs.com/v2/gifs/abc"));
        assertFalse(MoreCommentsAnswer.handles(null));
    }

    @Test
    public void readsSyncsEncodedForm() throws Exception {
        MoreComments.Wanted wanted = MoreComments.wanted(MoreCommentsAnswer.form(
                "link_id=t3_1xqnf50&children=abc%2Cdef&api_type=json&sort=top".getBytes(StandardCharsets.UTF_8)));
        assertEquals("t3_1xqnf50", wanted.link);
        assertEquals(Arrays.asList("abc", "def"), wanted.ids);
        assertEquals("top", wanted.sort);
    }
}
