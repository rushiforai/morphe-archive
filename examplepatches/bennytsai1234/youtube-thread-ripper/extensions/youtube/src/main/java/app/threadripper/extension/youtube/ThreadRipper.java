package app.threadripper.extension.youtube;

import android.net.Uri;

import org.chromium.net.CronetEngine;

import java.io.IOException;
import java.io.InterruptedIOException;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Injection points for the app's UMP media data source, the class that loads /videoplayback
 * byte ranges of non-SABR streams (used when Morphe "Spoof video streams" selects a client
 * without SABR, such as visionOS or Android VR Downgraded).
 *
 * Each hook returns {@link #NOT_HANDLED} when the app's own code should run unchanged.
 */
@SuppressWarnings("unused")
public final class ThreadRipper {
    public static final int NOT_HANDLED = -2;

    /** Identity of one open, including the time before its Session is ready. Guarded by sessions. */
    private static final class Opening {
        Session session;
    }

    private static final Map<Object, Opening> sessions = new WeakHashMap<>();

    private ThreadRipper() {
    }

    /**
     * Injection point: start of DataSource.open(DataSpec).
     *
     * @return the number of bytes that will be read, or {@link #NOT_HANDLED}.
     */
    public static long open(Object dataSource, Object dataSpec) throws IOException {
        // Claim this source before parsing: a close or another open can arrive at any point.
        Opening opening = new Opening();
        Opening previous;
        synchronized (sessions) {
            previous = sessions.put(dataSource, opening);
        }
        if (previous != null && previous.session != null) previous.session.close();

        boolean handled = false;
        try {
            long result = open(dataSource, dataSpec, opening);
            synchronized (sessions) {
                // A cancelled open must never start a native download of the abandoned range.
                if (sessions.get(dataSource) != opening) throw new InterruptedIOException();
                handled = result != NOT_HANDLED;
            }
            return result;
        } finally {
            if (!handled) {
                synchronized (sessions) {
                    sessions.remove(dataSource, opening);
                }
                if (opening.session != null) opening.session.close();
            }
        }
    }

    private static long open(Object dataSource, Object dataSpec, Opening opening) throws IOException {
        Config config;
        MediaRequest request;
        Session session = null;
        try {
            config = Config.get();
            request = config.enabled || config.log ? MediaRequest.parse(dataSpec) : null;
            if (config.enabled && request != null && eligible(request, config)) {
                CronetEngine engine = MediaRequest.findEngine(dataSource);
                if (engine != null) {
                    session = new Session(engine, request.uri.toString(), request.headers,
                            request.position, request.length, config);
                } else {
                    Log.d("No CronetEngine in " + dataSource.getClass().getName());
                }
            } else if (config.log && request != null) {
                Log.i("Native " + request.method + " " + request.uri.getHost()
                        + " itag=" + request.uri.getQueryParameter("itag") + " c=" + request.uri.getQueryParameter("c")
                        + " " + request.position + "+" + request.length);
            }
            if (session != null) {
                synchronized (sessions) {
                    if (sessions.get(dataSource) != opening) throw new InterruptedIOException();
                    opening.session = session;
                }
                if (!session.open()) session = null;
            }
        } catch (RuntimeException ex) {
            Log.i("Open failure, using the app's loader: " + ex.getClass().getSimpleName());
            return NOT_HANDLED;
        }
        if (config.log) Timing.open(dataSource, request, session != null);
        if (session == null) return NOT_HANDLED;
        Log.d("Open itag " + request.uri.getQueryParameter("itag") + " " + request.method + " "
                + request.position + "+" + request.length);
        return request.length;
    }

    /**
     * Injection point: start of DataReader.read(byte[], int, int).
     *
     * @return bytes read, -1 at the end of input, or {@link #NOT_HANDLED}.
     */
    public static int read(Object dataSource, byte[] buffer, int offset, int length) throws IOException {
        Timing.read(dataSource);
        Session session;
        synchronized (sessions) {
            Opening opening = sessions.get(dataSource);
            session = opening == null ? null : opening.session;
        }
        return session == null ? NOT_HANDLED : session.read(buffer, offset, length);
    }

    /** Injection point: start of DataSource.close(). */
    public static void close(Object dataSource) {
        Session session;
        synchronized (sessions) {
            Opening opening = sessions.remove(dataSource);
            session = opening == null ? null : opening.session;
        }
        if (session != null) session.close();
    }

    private static boolean eligible(MediaRequest r, Config config) {
        Uri uri = r.uri;
        String host = uri.getHost();
        if (host == null || !host.endsWith(".googlevideo.com")) return false;
        if (!"/videoplayback".equals(uri.getPath())) return false;
        if (!"GET".equals(r.method) && !"POST".equals(r.method)) return false; // POST here has no body.
        if (r.length < 0 || r.length < config.minSplitBytes) return false;
        // SABR and live segments are not byte-addressable files.
        if ("1".equals(uri.getQueryParameter("sabr"))) return false;
        if (uri.getQueryParameter("sq") != null || "1".equals(uri.getQueryParameter("live"))) return false;
        return true;
    }
}
