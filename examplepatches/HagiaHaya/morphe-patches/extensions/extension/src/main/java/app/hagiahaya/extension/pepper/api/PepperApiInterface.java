package app.hagiahaya.extension.pepper.api;

import java.io.IOException;

/**
 * Added to the HTTP client class to make requests to the REST API of Pepper.
 */
public interface PepperApiInterface {

    /**
     * Builds a request.
     *
     * @param headerName The name of a header to add, or null.
     */
    Object patch_newRequest(String url, String headerName, String headerValue);

    /**
     * Sends the request with this client and blocks for the response.
     */
    Object patch_execute(Object request) throws IOException;
}
