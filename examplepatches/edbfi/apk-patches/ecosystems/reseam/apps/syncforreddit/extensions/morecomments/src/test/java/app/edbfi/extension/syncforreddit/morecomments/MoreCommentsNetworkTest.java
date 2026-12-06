// SPDX-License-Identifier: AGPL-3.0-or-later

package app.edbfi.extension.syncforreddit.morecomments;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class MoreCommentsNetworkTest {
    @Test
    public void ownsOnlyTheMoreChildrenEndpoint() {
        assertTrue(MoreCommentsNetwork.handles(
                "https://oauth.reddit.com/api/morechildren?always_show_media=1&profile_img=true"));
        assertFalse(MoreCommentsNetwork.handles("https://oauth.reddit.com/comments/abc.json"));
        assertFalse(MoreCommentsNetwork.handles("https://api.redgifs.com/v2/gifs/abc"));
        assertFalse(MoreCommentsNetwork.handles("https://api.imgur.com/3/album/abc"));
        assertFalse(MoreCommentsNetwork.handles(null));
    }
}
