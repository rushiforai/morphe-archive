package io.github.wunderwungiel.patches.eduvulcan.runtime;

import com.google.gson.JsonElement;
import java.util.Map;

/** Answers one Messages operation on a worker thread. Any exception becomes a generic failure in the app. */
public interface MessagesBackend {
    JsonElement handle(Call call) throws Exception;

    final class Call {
        public final MessagesProtocol.Operation operation;
        public final Map<String, String> query;
        /** The parsed request body, or null for reads. */
        public final JsonElement body;
        /** Wall clock in milliseconds when the app's request, and with it its time limit, began. */
        public final long started;

        public Call(MessagesProtocol.Operation operation, Map<String, String> query, JsonElement body, long started) {
            this.operation = operation;
            this.query = query;
            this.body = body;
            this.started = started;
        }
    }
}
