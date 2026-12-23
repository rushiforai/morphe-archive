package app.morphe.extension.syncforreddit.http.imgbb;

import androidx.annotation.NonNull;

import java.io.IOException;

import okhttp3.Request;
import okhttp3.Response;

import app.morphe.extension.shared.requests.PatchedditInterceptor;

/**
 * ImgBB answers a picture's own address with a 176 pixel thumbnail unless the request says it
 * came from ImgBB's site, so a post linking straight to an image there opened blurry in the
 * viewer while Reddit's own preview of it, fetched as a browser does, was sharp. Measured: the
 * same address answered 48,675 bytes at 176 by 176 with no referer, or with Reddit's, and
 * 602,945 bytes with ImgBB's own. Its picture requests are therefore sent with that referer.
 *
 * @noinspection unused
 */
public class ImgbbFullSizePatch extends PatchedditInterceptor {
    private static final String REFERER = "https://ibb.co/";

    @Override
    public boolean isPatchIncluded() {
        // Overridden by patch.
        return false;
    }

    @NonNull
    @Override
    protected Response doIntercept(@NonNull Chain chain) throws IOException {
        Request request = chain.request();
        String host = request.url().host();
        if (!host.equals("i.ibb.co") && !host.endsWith(".ibb.co")) {
            return chain.proceed(request);
        }
        return chain.proceed(request.newBuilder().header("Referer", REFERER).build());
    }
}
