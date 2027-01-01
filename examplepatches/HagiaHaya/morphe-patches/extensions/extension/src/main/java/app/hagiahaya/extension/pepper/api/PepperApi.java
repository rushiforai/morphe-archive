package app.hagiahaya.extension.pepper.api;

import android.os.Looper;
import android.os.SystemClock;

import androidx.annotation.Nullable;

import app.hagiahaya.extension.shared.Logger;

import java.io.Closeable;
import java.io.IOException;

/**
 * Requests to the REST API of Pepper, made with the HTTP client of the app, so its interceptors
 * sign them in as the user and add the headers the API expects.
 */
@SuppressWarnings("unused")
public final class PepperApi {

    private static final String REST_API_PATH = "/rest_api/v2/";

    private static final String JSON_FORMAT_HEADER = "Pepper-JSON-Format";

    private static final int HTTP_OK_RANGE_START = 200;

    private static final int HTTP_OK_RANGE_END = 300;

    /**
     * HTTP client of the app that made the last request to the REST API.
     */
    @Nullable
    private static volatile Object client;

    /**
     * Address of the REST API, such as https://www.pepper.pl/rest_api/v2/.
     */
    @Nullable
    private static volatile String restApiUrl;

    /**
     * When the last request to the REST API was made, in {@link SystemClock#elapsedRealtime()}.
     */
    private static volatile long lastCallTime;

    /**
     * Injection point. Called when the app creates an HTTP call.
     */
    public static void onCallCreated(Object client, Object request) {
        try {
            // Request{method=GET, url=https://www.pepper.pl/rest_api/v2/thread?..., ...}
            String description = String.valueOf(request);
            final int urlStart = description.indexOf("url=");
            final int pathStart = urlStart < 0 ? -1 : description.indexOf(REST_API_PATH, urlStart);
            if (pathStart < 0) {
                return;
            }
            restApiUrl = description.substring(urlStart + "url=".length(), pathStart + REST_API_PATH.length());
            PepperApi.client = client;
            lastCallTime = SystemClock.elapsedRealtime();
        } catch (Exception ex) {
            Logger.printException(() -> "onCallCreated failure", ex);
        }
    }

    /**
     * @return If the app made a request to the REST API, so the client to make more is known.
     */
    public static boolean isReady() {
        return client != null;
    }

    /**
     * @return When the last request to the REST API was made, in {@link SystemClock#elapsedRealtime()}.
     */
    public static long getLastCallTime() {
        return lastCallTime;
    }

    /**
     * @return The address of the website, such as https://www.pepper.pl, or null if not known yet.
     */
    @Nullable
    public static String getWebsiteUrl() {
        final String url = restApiUrl;
        return url == null ? null : url.substring(0, url.length() - REST_API_PATH.length());
    }

    /**
     * Sends a GET request to the REST API. Blocks, so must not be called on the main thread.
     *
     * @param pathAndQuery Path below the REST API, such as {@code thread?limit=20}.
     * @return The body of the response.
     */
    public static String get(String pathAndQuery) throws IOException {
        return get(pathAndQuery, null);
    }

    /**
     * Sends a GET request to the REST API. Blocks, so must not be called on the main thread.
     *
     * @param pathAndQuery Path below the REST API, such as {@code thread?limit=20}.
     * @param jsonFormat   Value of the Pepper-JSON-Format header, which selects the representations
     *                     in the response, such as {@code formatted_text=html}, or null.
     * @return The body of the response.
     */
    public static String get(String pathAndQuery, @Nullable String jsonFormat) throws IOException {
        if (Looper.myLooper() == Looper.getMainLooper()) {
            throw new IllegalStateException("Network request on the main thread");
        }
        final Object httpClient = client;
        if (httpClient == null) {
            throw new IOException("The app has not used the API yet");
        }

        final PepperApiInterface clientInterface = (PepperApiInterface) httpClient;
        final Object request = jsonFormat == null
                ? clientInterface.patch_newRequest(restApiUrl + pathAndQuery, null, null)
                : clientInterface.patch_newRequest(restApiUrl + pathAndQuery, JSON_FORMAT_HEADER, jsonFormat);
        final Object response = clientInterface.patch_execute(request);
        try {
            final PepperResponseInterface responseInterface = (PepperResponseInterface) response;
            final int code = responseInterface.patch_getResponseCode();
            final String body = responseInterface.patch_getResponseBody();
            if (code < HTTP_OK_RANGE_START || code >= HTTP_OK_RANGE_END) {
                throw new IOException("HTTP " + code + " for " + pathAndQuery);
            }
            return body == null ? "" : body;
        } finally {
            ((Closeable) response).close();
        }
    }
}

