package app.morphed.extension.twitch.adblock;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Answers requests whose URL (or POST body) contains a registered key.
 */
final class FakeHttp implements Http {
    final Map<String, String> getResponses = new LinkedHashMap<>();
    final Map<String, String> postResponses = new LinkedHashMap<>();
    // Backup player types are requested in parallel.
    final List<String> requests = Collections.synchronizedList(new ArrayList<>());
    /** The headers of each POST, in order. */
    final List<Map<String, String>> postHeaders = Collections.synchronizedList(new ArrayList<>());
    /** POSTs whose headers this matches are refused (401). */
    volatile java.util.function.Predicate<Map<String, String>> refuse;

    @Override
    public Response get(String url, Map<String, String> headers) throws IOException {
        requests.add("GET " + url);
        return find(getResponses, url);
    }

    @Override
    public Response post(String url, Map<String, String> headers, String body) throws IOException {
        // (the device asking, last: an ask made logged out on purpose goes as a device of its own)
        requests.add("POST " + body + " device=" + headers.get("X-Device-Id"));
        postHeaders.add(new LinkedHashMap<>(headers));
        java.util.function.Predicate<Map<String, String>> refused = refuse;
        if (refused != null && refused.test(headers)) return new Response(401, "");
        return find(postResponses, body);
    }

    long count(String prefix) {
        synchronized (requests) {
            return requests.stream().filter(request -> request.startsWith(prefix)).count();
        }
    }

    /** Requests whose URL contains a key take this many milliseconds. */
    final Map<String, Long> delays = new LinkedHashMap<>();

    /** Requests whose URL (or body) contains one of these crash instead of answering. */
    final List<String> crashes = Collections.synchronizedList(new ArrayList<>());

    private Response find(Map<String, String> responses, String key) throws IOException {
        synchronized (crashes) {
            for (String crash : crashes) {
                if (key.contains(crash)) throw new IllegalStateException("crash for " + crash);
            }
        }
        for (Map.Entry<String, Long> delay : delays.entrySet()) {
            if (!key.contains(delay.getKey())) continue;
            try {
                Thread.sleep(delay.getValue());
            } catch (InterruptedException e) {
                throw new IOException("interrupted");
            }
        }
        for (Map.Entry<String, String> entry : responses.entrySet()) {
            if (key.contains(entry.getKey())) return new Response(200, entry.getValue());
        }
        throw new IOException("No fake response for " + key);
    }

    static String tokenResponse(String playerType) {
        return "{\"data\":{\"streamPlaybackAccessToken\":{\"value\":\"{\\\"player_type\\\":\\\"" + playerType
                + "\\\"}\",\"signature\":\"sig-" + playerType + "\",\"__typename\":\"PlaybackAccessToken\"}}}";
    }
}
