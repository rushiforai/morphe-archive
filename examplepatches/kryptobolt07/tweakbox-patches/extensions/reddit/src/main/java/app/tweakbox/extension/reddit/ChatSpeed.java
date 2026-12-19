package app.tweakbox.extension.reddit;

import android.util.Log;

import java.io.IOException;
import java.util.concurrent.atomic.AtomicLong;
import java.util.regex.Pattern;

import okhttp3.Interceptor;
import okhttp3.Request;
import okhttp3.Response;

/** Observe only Matrix chat operations. Neither requests nor replies are copied or replayed. */
public final class ChatSpeed implements Interceptor {
    static final String JOIN = "speed_join", CREATE = "speed_create", PAGE = "speed_page",
            PINS = "speed_pins", LOG = "speed_log";
    private static final String TAG = "TweakboxChatSpeed";
    private static final ChatWake WAKE = new ChatWake();
    private static final AtomicLong SEQUENCE = new AtomicLong();
    private static final Pattern ENDPOINT = Pattern.compile(
            "/_matrix/client/(?:r0|v3)/(sync|join/[^/]+|rooms/[^/]+/join|createRoom|rooms/[^/]+/send/[^/]+/[^/]+)");
    enum Event { POLL, JOINED, CREATED, SENT }

    static Event event(String method, String path) {
        java.util.regex.Matcher match = ENDPOINT.matcher(path);
        if (!match.matches()) return null;
        String action = match.group(1);
        if ("sync".equals(action)) return method.equals("GET") ? Event.POLL : null;
        if (action.startsWith("rooms/") && action.indexOf('/', 6) != action.lastIndexOf('/'))
            return method.equals("PUT") ? Event.SENT : null;
        if (!method.equals("POST")) return null;
        return "createRoom".equals(action) ? Event.CREATED : Event.JOINED;
    }

    @Override public Response intercept(Chain chain) throws IOException {
        Request request = chain.request();
        Event event;
        boolean logging, wake;
        try {
            if (!"matrix.redditspace.com".equals(request.url().host())) event = null;
            else event = event(request.method(), request.url().encodedPath());
            logging = event != null && ExtraFeatures.read(LOG);
            wake = event == Event.JOINED && ExtraFeatures.read(JOIN)
                    || event == Event.CREATED && ExtraFeatures.read(CREATE);
        } catch (RuntimeException | LinkageError ignored) {
            Log.w(TAG, "Chat observation unavailable");
            event = null;
            logging = wake = false;
        }
        if (!logging && !wake && event != Event.POLL) return chain.proceed(request);
        long start = logging ? System.nanoTime() : 0;
        long number = logging ? SEQUENCE.incrementAndGet() : 0;
        int status = 0;
        boolean cancelled = false;
        if (event == Event.POLL) WAKE.polling(true);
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
            if (event == Event.POLL) WAKE.polling(false);
            if (logging && ExtraFeatures.read(LOG)) Log.i(TAG, "event=" + event + " seq=" + number
                    + " statusClass=" + status + " cancelled=" + cancelled + " ms=" + elapsed(start));
        }
    }

    static long elapsed(long start) { return (System.nanoTime() - start) / 1_000_000L; }

    public static long timeout(long original) {
        try {
            long value = WAKE.begin(Thread.currentThread(), original, ChatSpeedSettings.seconds());
            if (ExtraFeatures.read(LOG)) Log.i(TAG, "pollTimeoutMs=" + value);
            return value;
        } catch (RuntimeException | LinkageError ignored) {
            Log.w(TAG, "Keeping original poll timeout");
            return original;
        }
    }

    public static void started(Object job) { WAKE.started(Thread.currentThread(), job); }
    public static void finished() { WAKE.finished(Thread.currentThread()); }

    public static int pageSize(int original) {
        try {
            int size = ExtraFeatures.read(PAGE) ? 50 : original;
            if (ExtraFeatures.read(LOG)) Log.i(TAG, "pageSize=" + size);
            return size;
        } catch (RuntimeException | LinkageError ignored) {
            Log.w(TAG, "Keeping original chat page");
            return original;
        }
    }

    private static void cancel(Object job) { throw new IllegalStateException(); }
}
