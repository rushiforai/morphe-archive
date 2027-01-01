package app.prism.integration.twitter.api;

import java.util.UUID;

public final class PrismCaptureResult {
    public enum Status {
        ACCEPTED,
        ALREADY_EXISTS,
        REJECTED
    }

    private final Status status;
    private final UUID operationId;
    private final UUID bookmarkId;
    private final Rejection rejection;

    PrismCaptureResult(Status status, UUID operationId, UUID bookmarkId, Rejection rejection) {
        this.status = status;
        this.operationId = operationId;
        this.bookmarkId = bookmarkId;
        this.rejection = rejection;
    }

    public Status status() {
        return status;
    }

    public UUID operationId() {
        return operationId;
    }

    /** For a duplicate, this identifies the existing bookmark in Prism. */
    public UUID bookmarkId() {
        return bookmarkId;
    }

    public Rejection rejection() {
        return rejection;
    }

    public static final class Rejection {
        private final String code;
        private final String message;

        Rejection(String code, String message) {
            this.code = code;
            this.message = message;
        }

        public String code() {
            return code;
        }

        public String message() {
            return message;
        }
    }
}
