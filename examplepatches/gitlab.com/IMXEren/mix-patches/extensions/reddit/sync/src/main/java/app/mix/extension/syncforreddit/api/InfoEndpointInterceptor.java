/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit.api;

import android.util.Log;

import androidx.annotation.NonNull;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.regex.Pattern;

import okhttp3.Interceptor;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Protocol;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;

/** Emulates single-post {@code /api/info.json} via {@code /comments/<id>.json}. */
@SuppressWarnings("unused")
public final class InfoEndpointInterceptor implements Interceptor {
    private static final String HOST = "oauth.reddit.com";
    private static final String INFO_PATH = "/api/info.json";
    private static final String THING_PREFIX = "t3_";
    private static final Pattern POST_ID = Pattern.compile(THING_PREFIX + "[a-z0-9]+");

    public static OkHttpClient.Builder install(OkHttpClient.Builder builder) {
        return builder.addInterceptor(new InfoEndpointInterceptor());
    }

    @NonNull
    @Override
    public Response intercept(@NonNull Chain chain) throws IOException {
        Request request = chain.request();
        if (!"GET".equals(request.method()) || !HOST.equals(request.url().host())
                || !INFO_PATH.equals(request.url().encodedPath())) return chain.proceed(request);
        String id = request.url().queryParameter("id");
        if (id == null || !POST_ID.matcher(id).matches()) return chain.proceed(request);
        String listing = postListing(chain, request, id);
        if (listing == null) return chain.proceed(request);
        Log.i("MixSync", "Emulated /api/info.json for " + id);
        return new Response.Builder().request(request).protocol(Protocol.HTTP_1_1)
                .code(200).message("OK").header("Content-Type", "application/json")
                .body(ResponseBody.create(listing, MediaType.get("application/json"))).build();
    }

    private static String postListing(Chain chain, Request request, String id) throws IOException {
        Request post = request.newBuilder()
                .url(request.url().newBuilder()
                        .encodedPath("/comments/" + id.substring(THING_PREFIX.length()) + ".json")
                        .query("limit=1&raw_json=1").build())
                .removeHeader("If-None-Match")
                .removeHeader("If-Modified-Since")
                .build();
        try (Response response = chain.proceed(post)) {
            if (!response.isSuccessful() || response.body() == null) {
                Log.w("MixSync", "info endpoint lookup failed for " + id + ": HTTP " + response.code());
                return null;
            }
            JSONArray listings = new JSONArray(response.body().string());
            JSONObject child = listings.getJSONObject(0).getJSONObject("data")
                    .getJSONArray("children").getJSONObject(0);
            JSONObject data = child.getJSONObject("data");
            if (!id.equals(data.getString("name"))) {
                Log.w("MixSync", "info endpoint lookup returned a different post for " + id);
                return null;
            }
            MissingGallerySources.repair(data, request.header("User-Agent"));
            return new JSONObject().put("kind", "Listing")
                    .put("data", new JSONObject().put("children", new JSONArray().put(child)))
                    .toString();
        } catch (JSONException | IOException error) {
            Log.w("MixSync", "info endpoint lookup failed for " + id, error);
            return null;
        }
    }
}
