package app.prism.integration.twitter.api;

import java.io.IOException;

/** A Prism request received an unexpected HTTP status. */
public class PrismHttpException extends IOException {
    private final int statusCode;
    private final String errorCode;
    private final String requestId;

    PrismHttpException(int statusCode, String errorCode, String message, String requestId) {
        super(message);
        this.statusCode = statusCode;
        this.errorCode = errorCode;
        this.requestId = requestId;
    }

    public int statusCode() {
        return statusCode;
    }

    public String errorCode() {
        return errorCode;
    }

    public String requestId() {
        return requestId;
    }
}
