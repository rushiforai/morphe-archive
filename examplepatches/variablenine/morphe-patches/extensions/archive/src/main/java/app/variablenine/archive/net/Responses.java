package app.variablenine.archive.net;

import okhttp3.MediaType;
import okhttp3.Protocol;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;

/** Responses with a body of our making. */
final class Responses {

    private static final String JSON = "application/json; charset=utf-8";

    private Responses() {
    }

    /**
     * Reddit's response with another body.
     *
     * @param original its body has been read and closed already
     * @param type     the content type of the original body
     */
    static Response replace(Response original, String json, MediaType type) {
        // What reaches this point was unpacked on the way up, whatever these two said.
        return original.newBuilder()
                .removeHeader("Content-Length")
                .removeHeader("Content-Encoding")
                .body(ResponseBody.create(json, type != null ? type : MediaType.parse(JSON)))
                .build();
    }

    /** An answer to a request that was not sent to Reddit, because Reddit has nothing more to say to it. */
    static Response fresh(Request request, String json) {
        return new Response.Builder()
                .request(request)
                .protocol(Protocol.HTTP_2)
                .code(200)
                .message("OK")
                .header("Content-Type", JSON)
                .body(ResponseBody.create(json, MediaType.parse(JSON)))
                .build();
    }
}
