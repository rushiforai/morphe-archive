// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.extension.syncforreddit.imgur;

import app.edbfi.behaviour.imgur.api.ImgurLinks;
import app.edbfi.extension.syncforreddit.volley.Volley;
import app.edbfi.runtime.syncforreddit.network.ImgurAnswer;
import app.edbfi.runtime.syncforreddit.network.ImgurCovers;
import app.reseam.runtime.Export;
import com.android.volley.NetworkResponse;
import com.android.volley.Request;
import okhttp3.OkHttpClient;
import org.json.JSONObject;

/** Sync's Imgur requests, answered by {@link ImgurAnswer}, and album covers, loaded by {@link ImgurCovers}. */
public final class Imgur {
    private Imgur() {}

    /** The patch's "Imgur client ID" option: FixImgurPatch.kt writes its body. */
    @Export
    private static native String clientId();

    /** {@link ImgurAnswer#answer}. */
    @Export
    public static NetworkResponse answer(Request<?> request) {
        return ImgurAnswer.answer(request, clientId(), Volley::client);
    }

    /** Adds album covers to Sync's image client as it is built: {@link ImgurCovers#addTo}. */
    @Export
    public static void addTo(OkHttpClient.Builder builder) {
        ImgurCovers.addTo(builder, clientId());
    }

    /** Called by Sync's thumbnail helper before its own rules: {@link ImgurCovers#postThumbnail}. */
    @Export
    public static String postThumbnail(JSONObject post) {
        return ImgurCovers.postThumbnail(post);
    }

    /** Called by Sync's Imgur ID parser with one path segment: {@link ImgurLinks#withoutTitle}. */
    @Export
    public static String withoutTitle(String segment) {
        return ImgurLinks.withoutTitle(segment);
    }
}
