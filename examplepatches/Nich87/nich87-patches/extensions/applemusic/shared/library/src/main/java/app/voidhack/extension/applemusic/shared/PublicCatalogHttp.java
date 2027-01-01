package app.voidhack.extension.applemusic.shared;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;

/** Request deadlines and service budgets shared by recommendations and Discord artwork. */
public final class PublicCatalogHttp {
    public static final int CANDIDATE_LIMIT = 25;
    private static final String USER_AGENT = "Nich87Patches/1.0 ( https://github.com/Nich87/nich87-patches )";
    private static final RateLimit MUSICBRAINZ = new RateLimit(1100);
    private static final RateLimit DISCOGS = new RateLimit(1100);
    private static final RateLimit APPLE = new RateLimit(3100);
    private static final RateLimit CHARTS = new RateLimit(3100);
    private static final Pattern APPLE_CHART = Pattern.compile(
            "https://itunes\\.apple\\.com/[a-z]{2}/rss/topsongs/limit=" + CANDIDATE_LIMIT
                    + "/genre=[1-9][0-9]*/json");
    private final long deadline = now() + 20000;
    private final String discogsToken;
    private int retries;

    public PublicCatalogHttp(String discogsToken) {
        this.discogsToken = discogsToken;
    }

    public void configure(HttpURLConnection connection) throws IOException, InterruptedException {
        String address = connection.getURL().toExternalForm();
        boolean discogs = address.startsWith("https://api.discogs.com/");
        if (discogs ? discogsToken.isEmpty() : !address.startsWith("https://musicbrainz.org/")
                && !address.startsWith("https://itunes.apple.com/search?")
                && !address.startsWith("https://itunes.apple.com/lookup?")
                && !APPLE_CHART.matcher(address).matches()) {
            throw new IOException("Unexpected catalog URL");
        }
        connection.setInstanceFollowRedirects(false);
        connection.setUseCaches(false);
        connection.setConnectTimeout(timeout());
        connection.setReadTimeout(timeout());
        connection.setRequestProperty("User-Agent", USER_AGENT);
        connection.setRequestProperty("Accept", "application/json");
        if (discogs) connection.setRequestProperty("Authorization", "Discogs token=" + discogsToken);
    }

    public JSONObject get(String address) throws IOException, JSONException, InterruptedException {
        return get(new URL(address));
    }

    JSONObject get(URL url) throws IOException, JSONException, InterruptedException {
        String address = url.toExternalForm();
        RateLimit limit = url.getHost().equals("musicbrainz.org") ? MUSICBRAINZ
                : APPLE_CHART.matcher(address).matches() ? CHARTS
                : url.getHost().equals("itunes.apple.com") ? APPLE : DISCOGS;
        while (true) {
            limit.acquire(deadline);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            try {
                configure(connection);
                int status = connection.getResponseCode();
                if (status == 200) {
                    try (InputStream in = connection.getInputStream()) {
                        ByteArrayOutputStream body = new ByteArrayOutputStream();
                        byte[] bytes = new byte[8192];
                        int count;
                        while ((count = in.read(bytes)) != -1) {
                            timeout();
                            if (body.size() + count > 1024 * 1024) throw new IOException("Response too large");
                            body.write(bytes, 0, count);
                        }
                        return new JSONObject(new String(body.toByteArray(), StandardCharsets.UTF_8));
                    }
                }
                if (status == 429 || status == 503) {
                    int seconds = connection.getHeaderFieldInt("Retry-After", status == 429 ? 60 : 2);
                    limit.defer(seconds);
                    if (limit == CHARTS) APPLE.defer(seconds);
                    if (limit == APPLE) CHARTS.defer(seconds);
                    if (status == 503 && limit == MUSICBRAINZ && retries < 2) {
                        retries++;
                        continue;
                    }
                }
                throw new IOException(url.getHost() + " HTTP " + status);
            } finally {
                connection.disconnect();
            }
        }
    }

    private int timeout() throws IOException, InterruptedException {
        if (Thread.interrupted()) throw new InterruptedException();
        long remaining = deadline - now();
        if (remaining <= 0) throw new IOException("Recommendation request timed out");
        return (int) Math.min(6500, remaining);
    }

    private static long now() {
        return TimeUnit.NANOSECONDS.toMillis(System.nanoTime());
    }

    private static final class RateLimit {
        final int interval;
        long next = now();

        RateLimit(int interval) {
            this.interval = interval;
        }

        synchronized void acquire(long deadline) throws IOException, InterruptedException {
            while (next > now()) {
                if (next >= deadline) throw new IOException("Service rate limited");
                wait(Math.max(1, next - now()));
            }
            next = now() + interval;
        }

        synchronized void defer(int seconds) {
            next = Math.max(next, now() + 1000L * seconds);
        }
    }
}
