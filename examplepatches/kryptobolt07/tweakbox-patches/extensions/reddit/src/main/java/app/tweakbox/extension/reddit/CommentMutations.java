package app.tweakbox.extension.reddit;

import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import okhttp3.ResponseBody;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.Locale;

/** Shared persisted-query transport for native comment card actions. */
final class CommentMutations {
    private CommentMutations() {}

    private static final String VOTE_OP = "UpdateCommentVoteState";
    private static final String SAVE_OP = "UpdateCommentSaveState";
    private static final MediaType JSON = MediaType.parse("application/json; charset=utf-8");
    private static final OkHttpClient CLIENT = SignedOutToken.plainClient(10);

    static boolean vote(Request template, String queryHash, String commentId, String direction) throws Exception {
        return send(template, queryHash, commentId, VOTE_OP, "voteState", direction, "updateCommentVoteState");
    }

    static boolean save(Request template, String queryHash, String commentId, boolean saved) throws Exception {
        return send(template, queryHash, commentId, SAVE_OP, "saveState", saved ? "SAVED" : "NONE",
                "updateCommentSaveState");
    }

    private static boolean send(Request template, String queryHash, String commentId, String operation,
                                String field, String value, String resultKey) throws Exception {
        JSONObject input = new JSONObject()
                .put("commentId", commentId)
                .put(field, value);
        JSONObject payload = new JSONObject()
                .put("operationName", operation)
                .put("variables", new JSONObject().put("input", input))
                .put("extensions", new JSONObject().put("persistedQuery",
                        new JSONObject().put("version", 1).put("sha256Hash", queryHash)));
        Request.Builder builder = new Request.Builder()
                .url(template.url())
                .post(RequestBody.create(payload.toString(), JSON));
        for (int i = 0; i < template.headers().size(); i++) {
            String name = template.headers().name(i);
            String lower = name.toLowerCase(Locale.ROOT);
            if ("content-length".equals(lower) || "content-encoding".equals(lower)
                    || "host".equals(lower) || "x-apollo-operation-name".equals(lower)
                    || "x-apollo-operation-id".equals(lower)
                    || SignedOutInterceptor.ROUTE_HEADER.equalsIgnoreCase(name)) {
                continue;
            }
            builder.addHeader(name, template.headers().value(i));
        }
        builder.header("X-APOLLO-OPERATION-NAME", operation);
        builder.header("X-APOLLO-OPERATION-ID", queryHash);
        try (Response response = CLIENT.newCall(builder.build()).execute()) {
            ResponseBody body = response.body();
            if (response.code() == 200 && body != null) {
                String raw = TweakboxNetwork.readBoundedUtf8(body, 256 * 1024);
                if (raw != null) {
                    JSONObject reply = new JSONObject(raw);
                    JSONObject data = reply.optJSONObject("data");
                    JSONObject result = data == null ? null : data.optJSONObject(resultKey);
                    JSONArray errors = result == null ? null : result.optJSONArray("errors");
                    return !reply.has("errors") && result != null && result.optBoolean("ok", false)
                            && (errors == null || errors.length() == 0);
                }
            }
        }
        return false;
    }
}
