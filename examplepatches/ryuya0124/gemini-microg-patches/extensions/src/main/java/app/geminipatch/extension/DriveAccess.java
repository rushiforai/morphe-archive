package app.geminipatch.extension;

import java.io.IOException;
import java.util.concurrent.Callable;
import java.util.function.Consumer;

/** A single grant for list and shortcut metadata requests. Never escalate on denial. */
final class DriveAccess {
    static final String SCOPE = "oauth2:https://www.googleapis.com/auth/drive.readonly";

    private DriveAccess() {}

    static final class HttpError extends IOException {
        final int status;
        HttpError(int status) {
            super("Drive HTTP " + status);
            this.status = status;
        }
    }

    interface Request<T> {
        T execute(String token) throws Exception;
    }

    static <T> T read(Callable<String> grant, Consumer<String> discard, Request<T> request) throws Exception {
        String token = grant.call();
        try {
            return request.execute(token);
        } catch (HttpError failure) {
            if (failure.status != 401) throw failure;
            // Refresh only the rejected grant. A second failure propagates to the picker.
            discard.accept(token);
            return request.execute(grant.call());
        }
    }
}
