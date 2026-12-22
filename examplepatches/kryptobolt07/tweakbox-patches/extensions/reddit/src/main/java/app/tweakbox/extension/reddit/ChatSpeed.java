package app.tweakbox.extension.reddit;

import android.util.Log;

import java.io.IOException;
import java.util.concurrent.atomic.AtomicLong;
import java.util.regex.Pattern;

import okhttp3.HttpUrl;
import okhttp3.Interceptor;
import okhttp3.Request;
import okhttp3.Response;

/** Observe only Matrix chat operations. Neither requests nor replies are copied or replayed. */
public final class ChatSpeed implements Interceptor {
    static final String JOIN = "speed_join", CREATE = "speed_create", PAGE = "speed_page",
            PINS = "speed_pins";
    private static final String TAG = "TweakboxChatSpeed";
    private static final ChatWake WAKE = new ChatWake();
    private static final AtomicLong SEQUENCE = new AtomicLong();
    private static final Pattern ENDPOINT = Pattern.compile(
            "/_matrix/client/(?:r0|v3)/(sync|join/[^/]+|rooms/[^/]+/(?:join|invite)|createRoom|rooms/[^/]+/send/[^/]+/[^/]+)");
    enum Event { POLL, JOINED, CREATED, INVITED, SENT }

    static Event event(String method, String path) {
        java.util.regex.Matcher match = ENDPOINT.matcher(path);
        if (!match.matches()) return null;
        String action = match.group(1);
        if ("sync".equals(action)) return method.equals("GET") ? Event.POLL : null;
        if (action.startsWith("rooms/") && action.indexOf('/', 6) != action.lastIndexOf('/'))
            return method.equals("PUT") ? Event.SENT : null;
        if (!method.equals("POST")) return null;
        if ("createRoom".equals(action)) return Event.CREATED;
        if (action.endsWith("/invite")) return Event.INVITED;
        return Event.JOINED;
    }

    /** True only for foreground incremental long-polls; skips initial sync, timeout=0, and SyncWorker (offline). */
    static boolean isLongPoll(HttpUrl url) {
        if (url == null) return false;
        String since = url.queryParameter("since");
        if (since == null || since.isEmpty()) return false;
        if ("offline".equals(url.queryParameter("set_presence"))) return false;
        String timeout = url.queryParameter("timeout");
        if (timeout == null || timeout.isEmpty()) return false;
        try {
            return Long.parseLong(timeout) > 0;
        } catch (NumberFormatException ignored) {
            return false;
        }
    }

    @Override public Response intercept(Chain chain) throws IOException {
        Request request = chain.request();
        Event event;
        boolean logging, wake, longPoll;
        try {
            if (!"matrix.redditspace.com".equals(request.url().host())) event = null;
            else event = event(request.method(), request.url().encodedPath());
            logging = event != null && Diagnostics.RECORDING;
            wake = event == Event.JOINED && ExtraFeatures.read(JOIN)
                    || (event == Event.CREATED || event == Event.INVITED) && ExtraFeatures.read(CREATE);
            longPoll = event == Event.POLL && isLongPoll(request.url());
        } catch (RuntimeException | LinkageError ignored) {
            Log.w(TAG, "Chat observation unavailable");
            event = null;
            logging = wake = longPoll = false;
        }
        if (!logging && !wake && !longPoll) return chain.proceed(request);
        long start = logging ? System.nanoTime() : 0;
        long number = logging ? SEQUENCE.incrementAndGet() : 0;
        int status = 0;
        boolean cancelled = false;
        Object pollToken = longPoll ? chain.call() : null;
        if (longPoll) {
            Object stale = WAKE.pollStarted(pollToken);
            if (stale != null) {
                try {
                    cancel(stale);
                    if (logging && Diagnostics.RECORDING) Diagnostics.event("event=" + event + " seq=" + number
                            + " statusClass=0 cancelled=true ms=" + elapsed(start));
                    throw new IOException("Canceled");
                } catch (RuntimeException | LinkageError ignored) {
                    Log.w(TAG, "Poll wake unavailable");
                }
            }
        }
        try {
            Response result = chain.proceed(request);
            status = result.code() / 100;
            if (wake && status == 2) {
                try {
                    Object job = WAKE.wake();
                    if (job != null) {
                        cancel(job);
                        cancelled = true;
                    }
                } catch (RuntimeException | LinkageError ignored) {
                    Log.w(TAG, "Poll wake unavailable");
                }
            }
            return result;
        } finally {
            if (longPoll) WAKE.pollEnded(pollToken);
            if (logging && Diagnostics.RECORDING) Diagnostics.event("event=" + event + " seq=" + number
                    + " statusClass=" + status + " cancelled=" + cancelled + " ms=" + elapsed(start));
        }
    }

    static long elapsed(long start) { return (System.nanoTime() - start) / 1_000_000L; }

    public static long timeout(long original) {
        try {
            long value = WAKE.begin(Thread.currentThread(), original, ChatSpeedSettings.seconds());
            if (Diagnostics.RECORDING) Diagnostics.event("pollTimeoutMs=" + value);
            return value;
        } catch (RuntimeException | LinkageError ignored) {
            Log.w(TAG, "Keeping original poll timeout");
            return original;
        }
    }

    public static void started(Object job) {
        try {
            Object stale = WAKE.started(Thread.currentThread(), job);
            if (stale != null) cancel(stale);
        } catch (RuntimeException | LinkageError ignored) {
            Log.w(TAG, "Poll wake unavailable");
        }
    }

    public static void finished() { WAKE.finished(Thread.currentThread()); }

    public static int pageSize(int original) {
        try {
            int size = ExtraFeatures.read(PAGE) ? 50 : original;
            if (Diagnostics.RECORDING) Diagnostics.event("pageSize=" + size);
            return size;
        } catch (RuntimeException | LinkageError ignored) {
            Log.w(TAG, "Keeping original chat page");
            return original;
        }
    }

    private static void cancel(Object job) { throw new IllegalStateException(); }
}
