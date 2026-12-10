package app.variablenine.archive.net;

import org.json.JSONObject;

import okhttp3.HttpUrl;
import okhttp3.Request;
import okhttp3.RequestBody;

/**
 * One GraphQL request of the Reddit app, taken apart.
 *
 * <p>The app never sends the text of a query. It sends the name of the operation, the
 * id under which Reddit's server knows the query text, and the variables:
 * {@code {"operationName":"..","variables":{..},"extensions":{"persistedQuery":{"version":1,"sha256Hash":".."}}}},
 * as the body of a POST, or for a few operations as parameters of a GET.</p>
 */
final class GqlRequest {

    private static final String NAME_HEADER = "X-APOLLO-OPERATION-NAME";
    private static final String ID_HEADER = "X-APOLLO-OPERATION-ID";
    /**
     * Headers that the app turns into tags for its own bookkeeping further down. They
     * carry the operation name, bare or as {@code {"name":".."}}.
     */
    private static final String TAG_HEADERS = "__REQUEST_TAG_";

    final Request request;
    final String operation;
    final JSONObject variables;
    /** The whole body of a POST. Null: the request is a GET. */
    private final JSONObject body;

    private GqlRequest(Request request, String operation, JSONObject body, JSONObject variables) {
        this.request = request;
        this.operation = operation;
        this.body = body;
        this.variables = variables;
    }

    /**
     * @param operation the operation name from the request's header
     * @return null if the request is not built the way described above
     * @throws Exception if it cannot be read at all
     */
    static GqlRequest parse(Request request, String operation) throws Exception {
        String method = request.method();
        if ("POST".equals(method)) {
            String text = Bodies.read(request.body());
            if (text == null) return null;
            JSONObject body = new JSONObject(text);
            if (!operation.equals(body.optString("operationName"))) return null;
            JSONObject variables = body.optJSONObject("variables");
            if (variables == null || body.optJSONObject("extensions") == null) return null;
            return new GqlRequest(request, operation, body, variables);
        }
        if ("GET".equals(method)) {
            HttpUrl url = request.url();
            if (!operation.equals(url.queryParameter("operationName"))) return null;
            String text = url.queryParameter("variables");
            if (text == null || url.queryParameter("extensions") == null) return null;
            return new GqlRequest(request, operation, null, new JSONObject(text));
        }
        return null;
    }

    /** A variable that is text. Null when it is missing, JSON null, or something else. */
    String text(String name) {
        Object value = variables.opt(name);
        return value instanceof String ? (String) value : null;
    }

    /**
     * The same request with one variable set to other text.
     *
     * @param value null leaves the variable out, which is how the app asks for a first page
     */
    Request with(String name, String value) throws Exception {
        JSONObject changed = new JSONObject(variables.toString());
        if (value == null) changed.remove(name);
        else changed.put(name, value);

        if (body == null) {
            HttpUrl url = request.url().newBuilder().setQueryParameter("variables", changed.toString()).build();
            return request.newBuilder().url(url).build();
        }
        JSONObject whole = new JSONObject(body.toString());
        whole.put("variables", changed);
        return request.newBuilder().post(RequestBody.create(whole.toString(), request.body().contentType())).build();
    }

    /**
     * A request for another operation, sent the same way and to the same place as this
     * one. Everything the app's own network code adds on the way out (who is signed
     * in, device details) is added to it exactly as to the app's own requests.
     *
     * @param id the id under which Reddit's server knows the query text
     */
    Request other(String operation, String id, JSONObject variables) throws Exception {
        JSONObject extensions = new JSONObject().put("persistedQuery",
                new JSONObject().put("version", 1).put("sha256Hash", id));

        Request.Builder builder = request.newBuilder();
        if (body == null) {
            builder.url(request.url().newBuilder()
                    .setQueryParameter("operationName", operation)
                    .setQueryParameter("variables", variables.toString())
                    .setQueryParameter("extensions", extensions.toString())
                    .build());
        } else {
            JSONObject whole = new JSONObject()
                    .put("operationName", operation)
                    .put("variables", variables)
                    .put("extensions", extensions);
            builder.post(RequestBody.create(whole.toString(), request.body().contentType()));
        }

        builder.header(NAME_HEADER, operation);
        builder.header(ID_HEADER, id);
        String quotedOld = '"' + this.operation + '"';
        String quotedNew = '"' + operation + '"';
        for (String name : request.headers().names()) {
            if (!name.startsWith(TAG_HEADERS)) continue;
            String value = request.header(name);
            if (value == null) continue;
            if (value.equals(this.operation)) builder.header(name, operation);
            else if (value.contains(quotedOld)) builder.header(name, value.replace(quotedOld, quotedNew));
        }
        return builder.build();
    }
}
