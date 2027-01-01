package app.prism.integration.twitter.api;

import java.io.IOException;
import java.io.InterruptedIOException;
import java.net.ProtocolException;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.regex.Pattern;
import javax.net.ssl.SSLHandshakeException;
import javax.net.ssl.SSLPeerUnverifiedException;
import okhttp3.Call;

final class PrismPostCapture {
    private static final Pattern POST_ID = Pattern.compile("[1-9][0-9]{0,18}");

    enum Outcome {
        SAVED, ALREADY_SAVED, POST_UNAVAILABLE, NOT_PAIRED, CONNECTION_UNREADABLE, AUTH_REQUIRED,
        BUSY, QUEUE_UNAVAILABLE, TIMED_OUT, NETWORK_ERROR, SERVER_ERROR, UNCONFIRMED, REJECTED,
        ALREADY_PENDING, TAG_CONNECTION_CHANGED, INVALID_TITLE;

        boolean canRetry() {
            return this == TIMED_OUT || this == NETWORK_ERROR || this == SERVER_ERROR;
        }
    }

    private PrismPostCapture() {}

    static PrismCaptureRequest prepare(String postId, String screenName) {
        return prepare(postId, screenName, null, PrismTitleTemplate.DEFAULT);
    }

    static PrismCaptureRequest prepare(String postId, String screenName, String displayName, String template) {
        return prepareEdited(postId, screenName, PrismTitleTemplate.render(template, screenName, displayName), null);
    }

    static PrismCaptureRequest prepareEdited(String postId, String screenName, String title, UUID tagId) {
        if (!validPostId(postId)) return null;
        boolean hasAuthor = PrismTitleTemplate.validScreenName(screenName);
        String permalink = "https://x.com/" + (hasAuthor ? screenName : "i") + "/status/" + postId;
        return new PrismCaptureRequest(title, permalink, tagId);
    }

    static boolean validPostId(String postId) {
        return postId != null && POST_ID.matcher(postId).matches();
    }

    static Outcome send(PrismConnection connection, PrismCaptureRequest request, Consumer<Call> onCall) {
        try {
            var client = new PrismCaptureClient(connection.origin().toString());
            return switch (client.capture(connection.token(), request, onCall).status()) {
                case ACCEPTED -> Outcome.SAVED;
                case ALREADY_EXISTS -> Outcome.ALREADY_SAVED;
                case REJECTED -> Outcome.REJECTED;
            };
        } catch (IOException error) {
            return failed(error);
        }
    }

    static Outcome failed(IOException error) {
        if (error instanceof PrismHttpException http) {
            if (http.statusCode() == 401) return Outcome.AUTH_REQUIRED;
            if (http.statusCode() == 429 || http.statusCode() >= 500) return Outcome.SERVER_ERROR;
            return Outcome.REJECTED;
        }
        if (error instanceof ProtocolException || error instanceof SSLHandshakeException
                || error instanceof SSLPeerUnverifiedException) return Outcome.UNCONFIRMED;
        if (error instanceof InterruptedIOException) return Outcome.TIMED_OUT;
        return Outcome.NETWORK_ERROR;
    }
}
