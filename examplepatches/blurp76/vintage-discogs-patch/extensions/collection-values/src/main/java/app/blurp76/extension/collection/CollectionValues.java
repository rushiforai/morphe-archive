package app.blurp76.extension.collection;

import android.content.Context;
import android.util.Log;
import java.io.IOException;
import java.text.NumberFormat;
import java.util.Currency;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public final class CollectionValues {
    private static final String TAG = "DiscogsValueSync";
    private static final String QUERY_ID =
            "602962d7b401172d11647560edc1c553076f232cc54a7112d0b42adbac73cbcd";

    private CollectionValues() {}

    interface Transport {
        String post(String request) throws IOException;
        boolean isCancelled();
    }

    public static Map<Long, JSONObject> fetch(
            final Context context, final int userId, String username, String currency) {
        try {
            if (context == null || userId <= 0 || username == null || username.isEmpty()
                    || currency == null || currency.isEmpty()) {
                throw new IllegalArgumentException("Missing identity or currency");
            }
            Currency.getInstance(currency);
            return fetchPages(new Transport() {
                @Override
                public String post(String request) throws IOException {
                    return NetworkBridge.post(context, userId, request);
                }

                @Override
                public boolean isCancelled() {
                    return NetworkBridge.isCancelled(context);
                }
            }, username, currency);
        } catch (IOException | JSONException | IllegalArgumentException e) {
            Log.e(TAG, "Value sync failed: " + e.getClass().getSimpleName());
            return null;
        }
    }

    static Map<Long, JSONObject> fetchPages(Transport transport, String username, String currency)
            throws IOException, JSONException {
        Currency displayCurrency = Currency.getInstance(currency);
        Map<Long, JSONObject> result = new HashMap<>();
        Set<String> cursors = new HashSet<>();
        String after = null;
        int pages = 0;
        for (;;) {
            if (transport.isCancelled()) {
                throw new IOException("Value sync cancelled");
            }
            JSONObject variables = new JSONObject()
                    .put("first", 100)
                    .put("username", username)
                    .put("toCurrency", currency);
            if (after != null) {
                variables.put("after", after);
            }
            JSONObject request = new JSONObject()
                    .put("operationName", "FilterSortCollection")
                    .put("variables", variables)
                    .put("extensions", new JSONObject().put("persistedQuery",
                            new JSONObject().put("version", 1).put("sha256Hash", QUERY_ID)));
            JSONObject response = new JSONObject(transport.post(request.toString()));
            JSONArray errors = response.optJSONArray("errors");
            if (errors != null && errors.length() != 0) {
                throw new IOException("GraphQL returned errors");
            }
            JSONObject items = response.getJSONObject("data")
                    .getJSONObject("user").getJSONObject("collectionItems");
            JSONArray edges = items.getJSONArray("edges");
            for (int i = 0; i < edges.length(); i++) {
                JSONObject node = edges.getJSONObject(i).getJSONObject("node");
                Object rawId = node.opt("discogsId");
                if (!(rawId instanceof Number) || ((Number) rawId).longValue() <= 0) {
                    throw new JSONException("Invalid collection instance ID");
                }
                long id = ((Number) rawId).longValue();
                JSONObject release = node.optJSONObject("release");
                JSONObject stats = release == null ? null : release.optJSONObject("salesStats");
                JSONObject history = makeHistory(stats, displayCurrency);
                if (result.containsKey(id)) {
                    throw new JSONException("Duplicate collection instance ID");
                }
                result.put(id, history);
            }
            pages++;
            JSONObject pageInfo = items.getJSONObject("pageInfo");
            if (!pageInfo.getBoolean("hasNextPage")) {
                Log.i(TAG, "Value pages loaded=" + pages + " entries=" + result.size());
                return result;
            }
            after = pageInfo.optString("endCursor", "");
            if (after.isEmpty() || !cursors.add(after)) {
                throw new IOException("Missing or repeated collection cursor");
            }
        }
    }

    static JSONObject makeHistory(JSONObject stats, Currency currency) throws JSONException {
        if (stats == null) {
            return null;
        }
        JSONObject history = new JSONObject();
        addPrice(history, "min", stats.optJSONObject("minValue"), currency);
        addPrice(history, "median", stats.optJSONObject("medianValue"), currency);
        addPrice(history, "max", stats.optJSONObject("maxValue"), currency);
        return history.length() == 0 ? null : history;
    }

    private static void addPrice(JSONObject history, String key, JSONObject value, Currency currency)
            throws JSONException {
        JSONObject converted = value == null ? null : value.optJSONObject("converted");
        if (converted == null || converted.isNull("amount")) {
            return;
        }
        Object raw = converted.opt("amount");
        if (!(raw instanceof Number) || !currency.getCurrencyCode().equals(converted.optString("currency"))) {
            throw new JSONException("Invalid converted price");
        }
        double amount = ((Number) raw).doubleValue();
        if (Double.isNaN(amount) || Double.isInfinite(amount) || amount < 0) {
            throw new JSONException("Invalid converted amount");
        }
        NumberFormat formatter = NumberFormat.getCurrencyInstance(Locale.getDefault());
        formatter.setCurrency(currency);
        int digits = currency.getDefaultFractionDigits();
        if (digits >= 0) {
            formatter.setMinimumFractionDigits(digits);
            formatter.setMaximumFractionDigits(digits);
        }
        history.put(key, new JSONObject()
                .put("value", amount)
                .put("curr_abbr", currency.getCurrencyCode())
                .put("formatted", formatter.format(amount)));
    }

    public static String enrich(String raw, Map<Long, JSONObject> values) {
        if (raw == null || values == null) {
            return raw;
        }
        try {
            JSONObject page = new JSONObject(raw);
            JSONArray releases = page.optJSONArray("releases");
            if (releases == null) {
                return raw;
            }
            int matched = 0;
            int withValues = 0;
            for (int i = 0; i < releases.length(); i++) {
                JSONObject item = releases.getJSONObject(i);
                Object rawId = item.opt("instance_id");
                if (!(rawId instanceof Number)) {
                    throw new JSONException("Invalid REST collection instance ID");
                }
                long id = ((Number) rawId).longValue();
                if (!values.containsKey(id)) {
                    continue;
                }
                matched++;
                JSONObject history = values.get(id);
                if (history != null && (!item.has("sales_history") || item.isNull("sales_history"))) {
                    item.put("sales_history", history);
                    withValues++;
                }
            }
            Log.i(TAG, "REST page entries=" + releases.length() + " matched=" + matched
                    + " with_values=" + withValues);
            if (matched != releases.length()) {
                Log.w(TAG, "Some REST collection instances had no GraphQL match");
            }
            return page.toString();
        } catch (JSONException e) {
            Log.e(TAG, "Could not enrich collection page: " + e.getClass().getSimpleName());
            return raw;
        }
    }
}
