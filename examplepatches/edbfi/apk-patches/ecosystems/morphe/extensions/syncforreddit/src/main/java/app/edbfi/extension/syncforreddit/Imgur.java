// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.extension.syncforreddit;

import app.edbfi.behaviour.imgur.api.ImgurLinks;
import app.edbfi.runtime.syncforreddit.network.ImgurAnswer;
import app.edbfi.runtime.syncforreddit.network.ImgurCovers;
import com.android.volley.NetworkResponse;
import com.android.volley.Request;
import org.json.JSONObject;

/**
 * Sync's Imgur requests, answered by {@link ImgurAnswer}, and album covers, loaded by {@link ImgurCovers}: the switch
 * and client ID that {@link VolleyHook} and {@link ImageServer} read, and what FixImgurPatch.kt's hooks call.
 */
public final class Imgur {
    private Imgur() {}

    /** Turned on by the "Fix Imgur" patch. */
    public static boolean isEnabled() {
        return false;
    }

    /** The patch's "Imgur client ID" option. */
    public static String clientId() {
        return "";
    }

    static NetworkResponse answer(Request<?> request) {
        return ImgurAnswer.answer(request, clientId(), VolleyHook::client);
    }

    /** Called by Sync's thumbnail helper before its own rules: {@link ImgurCovers#postThumbnail}. */
    public static String postThumbnail(JSONObject post) {
        return ImgurCovers.postThumbnail(post);
    }

    /** Called by Sync's Imgur ID parser with one path segment: {@link ImgurLinks#withoutTitle}. */
    public static String withoutTitle(String segment) {
        return ImgurLinks.withoutTitle(segment);
    }
}
