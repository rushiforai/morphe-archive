package io.github.sabopura.violatv.privacy;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;
import io.github.sabopura.violatv.core.Totals;

/**
 * Feature C1. The app reports how it is used to Twitch's analytics (Spade): screens, taps, playback
 * quality, experiments. While the switch is on, every report except minute-watched, which records
 * watch time (Twitch credits channel points, watch streaks and Drops from it), is dropped:
 *  - the Android side sends each report through one dispatcher, which drops it at its entry; a caller
 *    that waits for its report is told it went, as Twitch tells it when it is sent, so nothing waits;
 *  - the React Native screens send their reports in batches, as the GraphQL mutation sendSpadeEvents
 *    whose input carries the events gzipped and in base64; the batch leaves with only minute-watched.
 */
public final class UsageReports {
    /** The report that records watch time. */
    static final String WATCH_TIME = "minute-watched";
    private static final int FEATURE = Features.PRIVACY_USAGE_REPORTS;

    private UsageReports() {
    }

    /**
     * Hook (SkipIf at the dispatcher's entry): whether to drop [event]. A dropped report's [callback],
     * when there is one, is told it went. On any failure the report goes as usual.
     */
    public static boolean drop(String event, Object callback) {
        try {
            if (!Settings.enabled(FEATURE) || Guard.failed(FEATURE) || WATCH_TIME.equals(event)) return false;
            if (callback != null) sent(callback, null);
            Totals.add(Totals.REPORTS);
            return true;
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
            return false;
        }
    }

    /**
     * Hook (ReplaceCalls of ReadableMap.getString in React Native's fetch, which reads the request's
     * body under "string"): a Spade batch's body with every event but minute-watched taken out.
     */
    public static String body(Object map, String key) {
        boolean filter = false;
        try {
            filter = "string".equals(key) && Settings.enabled(FEATURE) && !Guard.failed(FEATURE);
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
        // Read as Twitch reads it: what the map throws, Twitch's own read would throw too.
        String value = readString(map, key);
        if (!filter || value == null || !value.contains("sendSpadeEvents")) return value;
        try {
            return keepWatchTime(value);
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
            return value;
        }
    }

    /** [body], a sendSpadeEvents request, with only minute-watched left in its events. */
    static String keepWatchTime(String body) throws IOException, JSONException {
        JSONObject request = new JSONObject(body);
        JSONObject input = request.getJSONObject("variables").getJSONObject("input");
        if (!"GZIP_B64".equals(input.optString("encoding"))) throw new IOException("Spade encoding " + input.optString("encoding"));
        JSONArray events = new JSONArray(gunzip(Base64.getDecoder().decode(input.getString("data"))));
        JSONArray kept = new JSONArray();
        for (int i = 0; i < events.length(); i++) {
            JSONObject event = events.optJSONObject(i);
            if (event != null && WATCH_TIME.equals(event.optString("event"))) kept.put(event);
        }
        if (kept.length() == events.length()) return body;
        input.put("data", Base64.getEncoder().encodeToString(gzip(kept.toString())));
        return request.toString();
    }

    static String gunzip(byte[] data) throws IOException {
        try (GZIPInputStream in = new GZIPInputStream(new ByteArrayInputStream(data))) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buffer = new byte[8192];
            for (int n; (n = in.read(buffer)) > 0; ) out.write(buffer, 0, n);
            return out.toString(StandardCharsets.UTF_8.name());
        }
    }

    static byte[] gzip(String text) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try (GZIPOutputStream zip = new GZIPOutputStream(out)) {
            zip.write(text.getBytes(StandardCharsets.UTF_8));
        }
        return out.toByteArray();
    }

    /** A bridge: the patch fills this with a call of ReadableMap.getString. */
    static String readString(Object map, String key) {
        return null;
    }

    /** A bridge: the patch fills this with a call of the completion callback's success. */
    static void sent(Object callback, Object result) {
    }
}
