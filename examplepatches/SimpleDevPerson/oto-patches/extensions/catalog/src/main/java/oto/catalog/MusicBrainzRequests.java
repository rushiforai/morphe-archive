package oto.catalog;

import java.util.concurrent.TimeUnit;
import org.json.JSONArray;
import org.json.JSONObject;

public final class MusicBrainzRequests {
    private static final long INTERVAL_NANOS = TimeUnit.MILLISECONDS.toNanos(1100);
    private static long next;

    private MusicBrainzRequests() {}

    public static synchronized void awaitStart() throws InterruptedException {
        while (next != 0) {
            long remaining = next - System.nanoTime();
            if (remaining <= 0) break;
            MusicBrainzRequests.class.wait(TimeUnit.NANOSECONDS.toMillis(remaining), (int) (remaining % 1_000_000));
        }
        if (Thread.interrupted()) throw new InterruptedException();
        next = System.nanoTime() + INTERVAL_NANOS;
    }

    public static synchronized void delay(long millis) {
        long now = System.nanoTime();
        if (next == 0 || next - now < TimeUnit.MILLISECONDS.toNanos(millis)) {
            next = now + TimeUnit.MILLISECONDS.toNanos(millis);
        }
    }

    public static String phrase(String input) {
        return '"' + input.replace("\\", "\\\\").replace("\"", "\\\"") + '"';
    }

    public static String credits(JSONObject item) {
        JSONArray credits = item.optJSONArray("artist-credit");
        if (credits == null) return "";
        StringBuilder text = new StringBuilder();
        for (int i = 0; i < credits.length(); i++) {
            JSONObject credit = credits.optJSONObject(i);
            if (credit == null) continue;
            String name = credit.optString("name");
            JSONObject artist = credit.optJSONObject("artist");
            if (name.isEmpty() && artist != null) name = artist.optString("name");
            text.append(name).append(credit.optString("joinphrase"));
        }
        return text.toString();
    }
}
