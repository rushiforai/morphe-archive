package app.variablenine.archive.net;

import java.io.IOException;

import app.variablenine.archive.core.Log;
import app.variablenine.archive.core.Own;
import app.variablenine.archive.gql.ProfileHeader;
import okhttp3.Interceptor;
import okhttp3.MediaType;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;

/**
 * The top of a profile: Reddit answers, and where it says that the person keeps posts
 * or comments off their profile, a sign is put behind the name ({@link ProfileHeader}).
 * Nobody is asked anything for it, and nothing is sent anywhere.
 *
 * <p>A person's own profile is left as it is. They know what they hide, and the app
 * fills the page on which a profile is edited from the same answer: a sign in the name
 * there could be saved to Reddit as part of the name.</p>
 */
final class ProfileHead {

    private ProfileHead() {
    }

    static Response load(Interceptor.Chain chain, Request request) throws IOException {
        Response live = chain.proceed(request);
        if (!live.isSuccessful() || Profile.isMultipart(live)) return live;
        String text;
        MediaType type;
        try {
            ResponseBody body = live.body();
            type = body.contentType();
            text = body.string();
        } catch (RuntimeException e) {
            throw new IOException("unreadable response");
        } finally {
            // Reading closes what is read from, not the response.
            try {
                live.close();
            } catch (Throwable ignored) {
                // Nothing depends on it.
            }
        }

        String out = null;
        try {
            String name = ProfileHeader.hides(text);
            // Where it cannot be told whose profile it is, it counts as the person's own.
            if (name != null && !Own.is(name)) out = ProfileHeader.mark(text);
        } catch (Throwable t) {
            Log.w("profile not marked", t);
        }
        try {
            return Responses.replace(live, out != null ? out : text, type);
        } catch (Throwable t) {
            Log.w("answer not built", t);
            throw new IOException("Profile archive: answer not built");
        }
    }
}
