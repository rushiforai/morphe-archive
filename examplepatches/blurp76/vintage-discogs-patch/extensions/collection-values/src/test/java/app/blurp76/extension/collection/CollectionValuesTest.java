package app.blurp76.extension.collection;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Currency;
import java.util.List;
import java.util.Map;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.junit.Test;

public final class CollectionValuesTest {
    private static void check(boolean value, String message) {
        if (!value) {
            throw new AssertionError(message);
        }
    }

    private static JSONObject price(double amount, String currency) throws JSONException {
        return new JSONObject().put("converted",
                new JSONObject().put("amount", amount).put("currency", currency));
    }

    private static JSONObject edge(long id, boolean withValues) throws JSONException {
        JSONObject stats = new JSONObject();
        if (withValues) {
            stats.put("minValue", price(5.5, "EUR"))
                    .put("medianValue", price(20, "EUR"))
                    .put("maxValue", price(40, "EUR"));
        }
        return new JSONObject().put("node", new JSONObject().put("discogsId", id)
                .put("release", new JSONObject().put("salesStats", stats)));
    }

    private static String page(JSONArray edges, boolean next, String cursor) throws JSONException {
        JSONObject info = new JSONObject().put("hasNextPage", next);
        if (cursor != null) {
            info.put("endCursor", cursor);
        }
        return new JSONObject().put("data", new JSONObject().put("user", new JSONObject()
                .put("collectionItems", new JSONObject().put("edges", edges)
                        .put("pageInfo", info)))).toString();
    }

    private static final class FakeTransport implements CollectionValues.Transport {
        final List<String> requests = new ArrayList<>();
        final String[] responses;
        boolean cancelled;

        FakeTransport(String... responses) {
            this.responses = responses;
        }

        public String post(String request) throws IOException {
            requests.add(request);
            if (requests.size() > responses.length) {
                throw new IOException("Unexpected request");
            }
            return responses[requests.size() - 1];
        }

        public boolean isCancelled() {
            return cancelled;
        }
    }

    @Test
    public void mapsPagesAndRejectsInvalidInputs() throws Exception {
        FakeTransport transport = new FakeTransport(
                page(new JSONArray().put(edge(23, true)), true, "cursor-one"),
                page(new JSONArray().put(edge(17, false)).put(edge(31, true)), false, null));
        Map<Long, JSONObject> values = CollectionValues.fetchPages(transport, "test-user", "EUR");
        check(values.size() == 3 && values.get(17L) == null, "Missing values must remain missing");
        JSONObject secondRequest = new JSONObject(transport.requests.get(1)).getJSONObject("variables");
        check("cursor-one".equals(secondRequest.getString("after")), "Cursor was not forwarded");

        String rest = new JSONObject().put("releases", new JSONArray()
                .put(new JSONObject().put("instance_id", 31))
                .put(new JSONObject().put("instance_id", 17))
                .put(new JSONObject().put("instance_id", 23))
                .put(new JSONObject().put("instance_id", 99))
                .put(new JSONObject().put("instance_id", 31)
                        .put("sales_history", new JSONObject().put("existing", true)))).toString();
        JSONArray enriched = new JSONObject(CollectionValues.enrich(rest, values)).getJSONArray("releases");
        JSONObject history = enriched.getJSONObject(0).getJSONObject("sales_history");
        check(history.getJSONObject("min").getDouble("value") == 5.5, "Minimum not mapped");
        check(history.getJSONObject("median").getDouble("value") == 20, "Median not mapped");
        check(history.getJSONObject("max").getDouble("value") == 40, "Maximum not mapped");
        check("EUR".equals(history.getJSONObject("min").getString("curr_abbr")), "Wrong currency");
        check(!history.getJSONObject("min").getString("formatted").isEmpty(), "Missing formatted value");
        check(!enriched.getJSONObject(1).has("sales_history"), "Missing value was invented");
        check(!enriched.getJSONObject(3).has("sales_history"), "Unmatched item was modified");
        check(enriched.getJSONObject(4).getJSONObject("sales_history").getBoolean("existing"),
                "Existing history was overwritten");

        try {
            CollectionValues.makeHistory(new JSONObject().put("minValue", price(5, "USD")),
                    Currency.getInstance("EUR"));
            throw new AssertionError("Mismatched currency accepted");
        } catch (JSONException expected) {
        }
        try {
            CollectionValues.fetchPages(new FakeTransport(
                    page(new JSONArray(), true, "same"), page(new JSONArray(), true, "same")),
                    "test-user", "EUR");
            throw new AssertionError("Repeated cursor accepted");
        } catch (IOException expected) {
        }
        FakeTransport cancelled = new FakeTransport();
        cancelled.cancelled = true;
        try {
            CollectionValues.fetchPages(cancelled, "test-user", "EUR");
            throw new AssertionError("Cancellation ignored");
        } catch (IOException expected) {
            check(cancelled.requests.isEmpty(), "Request made after cancellation");
        }
    }
}
