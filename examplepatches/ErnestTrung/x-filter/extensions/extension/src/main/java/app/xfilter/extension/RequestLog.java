package app.xfilter.extension;

import android.util.Log;

import java.net.URI;

/** Temporary: logs outgoing API requests, to find which parameters the app sends for topics. */
@SuppressWarnings("unused")
public final class RequestLog {
    /** Called at the start of X's client header builder, once per API request. */
    public static void log(URI uri) {
        if (uri == null) return;
        print("request ", uri.getHost() + uri.getPath() + (uri.getQuery() == null ? "" : "?" + uri.getQuery()));
    }

    /** Called at the start of Apollo's variables-to-JSON function, once per GraphQL query. */
    public static void operation(Object operation) {
        // Generated Apollo operations are data classes: toString() gives the name and every variable.
        print("graphql ", String.valueOf(operation));
    }

    private static void print(String prefix, String line) {
        // Logcat truncates an entry at ~4 KB and GraphQL requests are often longer.
        for (int i = 0; i < line.length(); i += 3000) {
            Log.d(PostFilter.TAG, prefix + line.substring(i, Math.min(line.length(), i + 3000)));
        }
    }
}
