// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.extension.rifisfun;

import app.edbfi.runtime.rifisfun.redgifs.RedgifsLookup;
import app.reseam.runtime.Export;
import com.andrewshu.android.reddit.browser.gfycat.redgifs.RedgifsItem;
import java.io.IOException;
import java.io.InputStream;

/** Fixes rif's own Redgifs lookup and the sound of its videos, all in {@link RedgifsLookup}. */
public final class Redgifs {
    private Redgifs() {}

    /** Called by the lookup in place of its token getter: {@link RedgifsLookup#token}. */
    @Export
    public static String token(int previousStatus) {
        return RedgifsLookup.token(previousStatus);
    }

    /** Called by the lookup in place of rif's User-Agent: {@link RedgifsLookup#userAgent}. */
    @Export
    public static String userAgent() {
        return RedgifsLookup.userAgent();
    }

    /** Called first by the method that builds a gif's API path: {@link RedgifsLookup#gifId}. */
    @Export
    public static String gifId(String id) {
        return RedgifsLookup.gifId(id);
    }

    /** Called first by the parser of the lookup's reply: {@link RedgifsLookup#reply}. */
    @Export
    public static InputStream reply(InputStream body) throws IOException {
        return RedgifsLookup.reply(body);
    }

    /** Called by the player's check of whether its gif has sound: {@link RedgifsLookup#hasSound}. */
    @Export
    public static boolean hasSound(RedgifsItem gif) {
        return RedgifsLookup.hasSound(gif);
    }

    /** Called first by OkHttp's method that adds a host's pins: {@link RedgifsLookup#pins}. */
    @Export
    public static String[] pins(String host, String[] pins) {
        return RedgifsLookup.pins(host, pins);
    }
}
