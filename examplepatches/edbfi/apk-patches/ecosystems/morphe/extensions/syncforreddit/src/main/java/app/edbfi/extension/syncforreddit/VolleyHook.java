// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.extension.syncforreddit;

import app.edbfi.runtime.syncforreddit.network.MoreCommentsAnswer;
import app.edbfi.runtime.syncforreddit.network.RedgifsAnswer;
import com.android.volley.NetworkResponse;
import com.android.volley.Request;
import okhttp3.OkHttpClient;

/**
 * Runs first in Volley's {@code BasicNetwork.performRequest}, on Volley's network threads. A handler a patch turned
 * on answers the requests it owns, failures included; for every other request it returns null and the app sends its
 * own request as before.
 */
public final class VolleyHook {
    static final String TAG = "edbfi";

    private VolleyHook() {}

    public static NetworkResponse perform(Request<?> request) {
        NetworkResponse answer = Redgifs.isEnabled() ? RedgifsAnswer.answer(request) : null;
        if (answer == null && MoreComments.isEnabled()) answer = MoreCommentsAnswer.answer(request, VolleyHook::client);
        if (answer == null && Imgur.isEnabled()) answer = Imgur.answer(request);
        return answer;
    }

    /** The client {@code performRequest} sends with, null as built: VolleyHookPatch.kt makes it ask Sync's getter. */
    static OkHttpClient client() {
        return null;
    }
}
