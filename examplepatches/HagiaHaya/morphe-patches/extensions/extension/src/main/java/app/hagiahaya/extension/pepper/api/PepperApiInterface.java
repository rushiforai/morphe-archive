package app.hagiahaya.extension.pepper.api;

import java.io.IOException;

/**
 * Lets the extension call the obfuscated OkHttp classes of the app to make requests to the REST
 * API of Pepper. The patch adds the methods to the HTTP client class and to the HTTP response
 * class, so the extension casts those objects to this interface to call them.
 */
public interface PepperApiInterface {

    /**
     * Added to the HTTP client class. Builds a request.
     *
     * @param headerName The name of a header to add, or null.
     */
    Object patch_newRequest(String url, String headerName, String headerValue);

    /**
     * Added to the HTTP client class. Sends the request with this client and blocks for the response.
     */
    Object patch_execute(Object request) throws IOException;

    /**
     * Added to the HTTP response class.
     */
    int patch_getResponseCode();

    /**
     * Added to the HTTP response class. The body of the response, or null if it has none.
     */
    String patch_getResponseBody() throws IOException;
}
