package app.tikkamasalla.stremio.oneahead;

import app.tikkamasalla.stremio.oneahead.demux.PlaybackGuard;

import java.io.ByteArrayOutputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.SocketTimeoutException;
import java.net.URL;

/**
 * SP-315: where the TV gets its compact theme fingerprints (.tfc, SP-314) from. For a show on the
 * built-in song list the file of clip i is {@code <base>/tfc/<dd>/<tt>-<i>.tfc} with tt the IMDb id
 * and dd the last two digits of its number. The base is the public fingerprints branch unless the
 * debug property {@code debug.oneahead.tfcbase} (adb setprop) points it elsewhere, e.g. a LAN
 * server for a TV round. One file is at most {@link ThemeCompact#MAX_BYTES}; every file is
 * validated with the SP-314 reader before anything is stored. Never logs a URL or host.
 */
final class TfcSource {
    private TfcSource() {}

    static final String DEFAULT_BASE =
            "https://raw.githubusercontent.com/tikkamasalla/stremio-morphe-patches/fingerprints";
    static final String BASE_PROPERTY = "debug.oneahead.tfcbase";
    static final int CONN_MS = 4000, READ_MS = 6000;
    /** Wall-clock cap of one attempt (the read timeout alone does not bound a slow trickle). */
    static final long ATTEMPT_MS = 15_000L;
    /** One retry after a timeout / IO error / 5xx / unreadable file; a 404 is final. */
    static final int ATTEMPTS = 2;

    /** Test seam for the network: bytes of one URL, FileNotFoundException for a 404. */
    interface Fetch { byte[] get(String url, int connMs, int readMs) throws IOException; }

    static volatile Fetch fetchOverride;
    /** Test seam: replaces the base (null = property, then {@link #DEFAULT_BASE}). */
    static volatile String baseOverride;

    /** One clip's outcome: the decoded clip and its validated bytes, or the masked reason it failed. */
    static final class Res {
        final byte[] data;
        final ThemeLive.Clip clip;
        final String reason;
        Res(byte[] data, ThemeLive.Clip clip, String reason) { this.data = data; this.clip = clip; this.reason = reason; }
    }

    static String base() {
        String b = baseOverride;
        if (b == null || b.isEmpty()) b = property();
        if (b == null) b = "";
        b = b.trim();
        while (b.endsWith("/")) b = b.substring(0, b.length() - 1);
        if (!b.startsWith("https://") && !b.startsWith("http://")) return DEFAULT_BASE;
        return b;
    }

    private static String property() {
        try {
            Object v = Class.forName("android.os.SystemProperties").getMethod("get", String.class)
                    .invoke(null, BASE_PROPERTY);
            return v == null ? null : String.valueOf(v);
        } catch (Throwable notAndroid) {
            try { return System.getProperty(BASE_PROPERTY); } catch (Throwable ignored) { return null; }
        }
    }

    /** Numeric part of a "tt" IMDb id, or null when the id is not tt + digits. */
    static String numberOf(String imdb) {
        if (imdb == null || imdb.length() < 3 || !imdb.startsWith("tt")) return null;
        for (int i = 2; i < imdb.length(); i++) {
            char c = imdb.charAt(i);
            if (c < '0' || c > '9') return null;
        }
        return imdb.substring(2);
    }

    /** URL of clip i of this show, null for an id that is not tt + digits. */
    static String url(String imdb, int i) {
        String num = numberOf(imdb);
        if (num == null || i < 0) return null;
        String dd = num.length() >= 2 ? num.substring(num.length() - 2) : "0" + num;
        return base() + "/tfc/" + dd + "/" + imdb + "-" + i + ".tfc";
    }

    /**
     * Downloads and validates one clip: at most {@link #ATTEMPTS} tries, 4 s connect / 6 s read each.
     * Never throws. {@code reason} on failure: 404, timeout, io, http, size, bad (not a valid .tfc) or cancelled.
     */
    static Res fetchValid(String url, String id, PlaybackGuard guard) {
        String reason = "io";
        for (int a = 0; a < ATTEMPTS; a++) {
            if (guard != null && guard.isCancelled()) return new Res(null, null, "cancelled");
            boolean retry;
            try {
                Fetch f = fetchOverride;
                // The SP-313 tests fake the network through these seams: a fingerprint fetch must not leave the process then.
                if (f == null && (OneAheadSp75.httpOverride != null || OneAheadSp75.sourceOverride != null))
                    throw new IOException("network faked by a test seam");
                byte[] b = f != null ? f.get(url, CONN_MS, READ_MS) : httpGet(url);
                if (b == null || b.length == 0) { reason = "io"; retry = true; }
                else if (b.length > ThemeCompact.MAX_BYTES) { reason = "size"; retry = false; }
                else {
                    ThemeLive.Clip c = ThemeCompact.decode(b, id);
                    if (c != null) return new Res(b, c, "");
                    reason = "bad"; retry = true; // a cut-off transfer looks like a bad file: once more
                }
            } catch (FileNotFoundException gone) {
                reason = "404"; retry = false;
            } catch (SocketTimeoutException slow) {
                reason = "timeout"; retry = true;
            } catch (HttpFail bad) {
                reason = "http"; retry = bad.code >= 500 || bad.code == 429;
            } catch (Throwable bad) {
                reason = "io"; retry = true;
            }
            if (!retry) break;
        }
        return new Res(null, null, reason);
    }

    private static final class HttpFail extends IOException {
        final int code;
        HttpFail(int code) { super("http " + code); this.code = code; }
    }

    /** Plain GET: no redirects followed, body capped at one byte past the size cap. */
    static byte[] httpGet(String url) throws IOException {
        long t0 = System.currentTimeMillis();
        HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
        try {
            c.setConnectTimeout(CONN_MS);
            c.setReadTimeout(READ_MS);
            c.setInstanceFollowRedirects(false);
            c.setRequestProperty("User-Agent", OneAheadSp75.UA);
            int code = c.getResponseCode();
            if (code == 404) throw new FileNotFoundException("404");
            if (code != 200) throw new HttpFail(code);
            InputStream in = c.getInputStream();
            ByteArrayOutputStream bos = new ByteArrayOutputStream(8192);
            byte[] buf = new byte[8192];
            int n;
            try {
                while ((n = in.read(buf)) > 0) {
                    bos.write(buf, 0, n);
                    if (bos.size() > ThemeCompact.MAX_BYTES) break;
                    if (System.currentTimeMillis() - t0 > ATTEMPT_MS) throw new SocketTimeoutException("attempt");
                }
            } finally { in.close(); }
            return bos.toByteArray();
        } finally {
            c.disconnect();
        }
    }
}
