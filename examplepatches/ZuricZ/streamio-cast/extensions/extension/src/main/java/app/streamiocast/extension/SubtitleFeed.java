package app.streamiocast.extension;

import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Base64;
import android.util.Log;

import com.google.android.gms.cast.framework.CastContext;
import com.google.android.gms.cast.framework.CastSession;
import com.google.android.gms.cast.framework.media.RemoteMediaClient;

import org.json.JSONException;
import org.json.JSONObject;

import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

/**
 * Subtitles for Stremio's receiver, sent through the Cast connection itself. The receiver takes a
 * subtitle link in a message and fetches it; the link here is a {@code data:} link holding the cues
 * around the current position, so the TV needs no connection to the phone for them (its browser may
 * not let a page on the internet fetch from the local network). The whole file does not fit in one
 * message (64 KB), so a new part is sent as playback moves on.
 *
 * <p>Main thread only. Lives in the app's main process, which {@link CastService} keeps running
 * while the TV plays, also with Stremio closed.
 */
final class SubtitleFeed {
    private static final String NAMESPACE = "urn:x-cast:com.google.cast.media";
    /** The text of one part, before base64: the message stays well under the 64 KB limit. */
    private static final int MAX_WINDOW_BYTES = 36_000;
    /** A new part is sent when playback is this close to the end of the current one. */
    private static final long REFILL_BEFORE_MS = 3 * 60_000;
    /** A part starts this far before the current position. */
    private static final long LEAD_MS = 15_000;
    /** At most one part this often while playing on; a seek out of the part sends one at once. */
    private static final long MIN_RESEND_MS = 20_000;
    /** A failed fetch of the subtitle is tried again after this. */
    private static final long RETRY_MS = 30_000;

    private static final Executor IO = Executors.newSingleThreadExecutor();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    /** Where the cues come from (Stremio's server on the phone), and the cues as loaded. */
    private static String source;
    private static List<Vtt.Cue> cues = Collections.emptyList();
    /** {@link #cues} moved by {@link #shiftMs}, as sent. */
    private static List<Vtt.Cue> shifted = Collections.emptyList();
    private static boolean loading;
    /** The stream's time 0 in the subtitle's time: the start of a converted stream, else 0. */
    private static long shiftMs;
    private static long delayMs;
    private static String fontSize;
    /** The part on the TV, in the shifted time; null when none was sent. */
    private static Vtt.Window sent;
    private static long sentAtMs;
    /** When a failed fetch is tried again, or 0. */
    private static long retryAtMs;

    private SubtitleFeed() {
    }

    /** Whether a subtitle is being cast. */
    static boolean active() {
        return source != null;
    }

    /**
     * Shows this subtitle on the TV. {@code url} is a link to Stremio's server on the phone that
     * gives WebVTT ({@code /subtitles.vtt?from=…}); only a new link is fetched again.
     */
    static void show(String url, long shift, long delay, String size) {
        if (shift != shiftMs) {
            shiftMs = shift;
            setCues(cues);
        }
        delayMs = delay;
        fontSize = size;
        if (!url.equals(source) || (cues.isEmpty() && !loading)) {
            source = url;
            setCues(Collections.emptyList());
            sent = null;
            load(url);
            return;
        }
        if (!loading) send();
    }

    /** The converted stream turned out to start elsewhere: the cues move with it. */
    static void setShift(long shift) {
        if (shift == shiftMs) return;
        shiftMs = shift;
        setCues(cues);
        sent = null;
        if (active() && !loading) send();
    }

    /** Clears the subtitles on the TV and stops sending them. */
    static void clear(CastSession session) {
        stop();
        try {
            // The receiver keeps the last stream's subtitles. A message without a link clears them
            // when its offset equals the current one: the first sets offset 0, the second clears.
            String clear = new JSONObject().put("type", "TEXT").put("subtype", "SUBTITLES").put("offset", 0).toString();
            session.sendMessage(NAMESPACE, clear);
            session.sendMessage(NAMESPACE, clear);
        } catch (JSONException | RuntimeException e) {
            Log.w(CastHook.TAG, "Could not clear the subtitles", e);
        }
    }

    /** Stops sending (the cast ended). */
    static void stop() {
        source = null;
        retryAtMs = 0;
        setCues(Collections.emptyList());
        sent = null;
    }

    private static void setCues(List<Vtt.Cue> loaded) {
        cues = loaded;
        shifted = Vtt.shift(loaded, shiftMs);
    }

    /**
     * Called as playback moves on (the cast screen's progress, and {@link CastService} while the
     * screen is closed): sends the next part when the TV is near the end of the one it has, or
     * after a seek out of it.
     */
    static void tick() {
        if (!active() || loading) return;
        if (cues.isEmpty()) {
            if (retryAtMs != 0 && SystemClock.uptimeMillis() >= retryAtMs) load(source);
            return;
        }
        long at = subtitleTime();
        if (at < 0) return;
        if (sent == null || at < sent.fromMs || at >= sent.toMs) {
            send();
            return;
        }
        if (sent.toMs == Long.MAX_VALUE) return;
        // Dense subtitles fill a part with less than REFILL_BEFORE_MS: refill halfway through then.
        long refill = Math.min(REFILL_BEFORE_MS, (sent.toMs - sent.fromMs) / 2);
        if (at > sent.toMs - refill && SystemClock.uptimeMillis() - sentAtMs >= MIN_RESEND_MS) send();
    }

    private static void load(String url) {
        loading = true;
        retryAtMs = 0;
        IO.execute(() -> {
            String[] body = new String[1];
            String problem = Ffmpeg.httpGet(url, body);
            List<Vtt.Cue> parsed = problem == null ? Vtt.parse(body[0]) : Collections.<Vtt.Cue>emptyList();
            MAIN.post(() -> {
                if (!url.equals(source)) return;
                loading = false;
                if (problem != null || parsed.isEmpty()) {
                    Log.w(CastHook.TAG, "Subtitles could not be read: " + (problem != null ? problem : "no cues")
                            + "; trying again in " + RETRY_MS / 1000 + " s");
                    retryAtMs = SystemClock.uptimeMillis() + RETRY_MS;
                    return;
                }
                Log.i(CastHook.TAG, "Subtitles: " + parsed.size() + " cues");
                setCues(parsed);
                send();
            });
        });
    }

    /** The receiver's position in the subtitle's time (its delay taken off), or -1 without a TV. */
    private static long subtitleTime() {
        RemoteMediaClient client = client();
        if (client == null) return -1;
        return Math.max(0, client.getApproximateStreamPosition() - delayMs);
    }

    private static void send() {
        CastSession session = session();
        if (session == null || cues.isEmpty()) return;
        long at = Math.max(0, subtitleTime());
        Vtt.Window window = Vtt.window(shifted, Math.max(0, at - LEAD_MS), MAX_WINDOW_BYTES);
        String link = "data:text/vtt;base64,"
                + Base64.encodeToString(window.vtt.getBytes(StandardCharsets.UTF_8), Base64.NO_WRAP);
        try {
            JSONObject message = new JSONObject()
                    .put("type", "TEXT")
                    .put("subtype", "SUBTITLES")
                    .put("trackContentId", link)
                    .put("offset", delayMs)
                    .put("style", new JSONObject().put("fontSize", fontSize));
            session.sendMessage(NAMESPACE, message.toString()).setResultCallback(status -> {
                if (!status.isSuccess()) Log.w(CastHook.TAG, "Subtitle message failed: " + status);
            });
            sent = window;
            sentAtMs = SystemClock.uptimeMillis();
            Log.i(CastHook.TAG, "Subtitles sent: " + window.cues + " cues from " + window.fromMs + " ms"
                    + (window.toMs == Long.MAX_VALUE ? " to the end" : " to " + window.toMs + " ms")
                    + ", delay " + delayMs + " ms");
        } catch (JSONException | RuntimeException e) {
            Log.w(CastHook.TAG, "Subtitle message failed", e);
        }
    }

    private static CastSession session() {
        CastContext context = CastContext.getSharedInstance();
        if (context == null) return null;
        try {
            CastSession session = context.getSessionManager().getCurrentCastSession();
            return session != null && session.isConnected() ? session : null;
        } catch (RuntimeException e) {
            return null;
        }
    }

    private static RemoteMediaClient client() {
        CastSession session = session();
        return session == null ? null : session.getRemoteMediaClient();
    }
}
