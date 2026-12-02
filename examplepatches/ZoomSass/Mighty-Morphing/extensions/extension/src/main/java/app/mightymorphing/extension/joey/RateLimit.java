package app.mightymorphing.extension.joey;

import android.os.SystemClock;
import android.view.View;
import android.widget.TextView;

import java.net.URL;
import java.util.Locale;

/**
 * Reddit's rate limit. When Reddit answers 429, Joey shows its general error and keeps trying, which only
 * spends more of the limit. This remembers when the limit resets, stops new requests until then, and puts
 * the wait time on Joey's error card.
 */
public final class RateLimit {

    /** Thrown instead of sending a request while the limit is in force. Joey shows its error card for it. */
    public static final class Limited extends IllegalStateException {
        Limited(String message) {
            super(message);
        }
    }

    /** Joey slows itself to one request a minute as the limit runs low. Never wait longer than this. */
    private static final int SLOWEST_PER_MINUTE = 30;
    private static final long DEFAULT_WAIT_MS = 30_000;
    private static final long LONGEST_WAIT_MS = 600_000;
    /** How long after a block the error card still explains it, once the wait is over. */
    private static final long CARD_GRACE_MS = 15_000;

    private static volatile long until;
    private static volatile long lastHit;

    private RateLimit() {
    }

    // ---- Hooks ----

    /** Every reply Joey builds (net.dean.jraw.http.m constructor), and every reply Morphe's own code gets. */
    public static void reply(int code, Object headers) {
        try {
            if (code != 429) return;
            long wait = seconds(header(headers, "x-ratelimit-reset"));
            if (wait <= 0) wait = seconds(header(headers, "retry-after"));
            long ms = wait > 0 ? Math.min(wait * 1000 + 1000, LONGEST_WAIT_MS) : DEFAULT_WAIT_MS;
            long now = SystemClock.elapsedRealtime();
            until = Math.max(until, now + ms);
            lastHit = now;
        } catch (Throwable ignored) {
        }
    }

    /** Start of Joey's request entry. Refuses the request while the limit is in force. */
    public static void gate(Object request) {
        if (!blocked() || exempt(request)) return;
        Limited error = limited();
        ApiTrace.blocked(request, error);
        throw error;
    }

    /** Joey's own pacing (net.dean.jraw.http.l.e). Keeps it from slowing to one request a minute. */
    public static int pace(int perMinute) {
        if (!MorpheSettings.waitOutRateLimit()) return perMinute;
        return Math.max(perMinute, SLOWEST_PER_MINUTE);
    }

    /** Joey's error card in lists (comments) has just been filled in. Say why, and for how long. */
    public static void decorate(Object title, Object message) {
        try {
            if (!explains()) return;
            if (message instanceof TextView) ((TextView) message).setText(text(until - SystemClock.elapsedRealtime()));
        } catch (Throwable ignored) {
        }
    }

    /** Joey's full-page error view (feeds, ErrorViewProvider) has just been built. Same message. */
    public static void decorateView(Object root) {
        try {
            if (!explains() || !(root instanceof View)) return;
            View view = (View) root;
            int id = view.getResources().getIdentifier("error_message_textView", "id", view.getContext().getPackageName());
            View message = id == 0 ? null : view.findViewById(id);
            if (message instanceof TextView) {
                ((TextView) message).setText(text(until - SystemClock.elapsedRealtime()));
            }
        } catch (Throwable ignored) {
        }
    }

    /** A block is in force, or ended only moments ago, so an error now is most likely because of it. */
    private static boolean explains() {
        if (lastHit == 0 || !MorpheSettings.waitOutRateLimit()) return false;
        long now = SystemClock.elapsedRealtime();
        return until - now > 0 || now - Math.max(lastHit, until) <= CARD_GRACE_MS;
    }

    /** One line for the problem report. */
    static String status() {
        if (lastHit == 0) return "Rate limit (429) this run: none";
        long ago = (SystemClock.elapsedRealtime() - lastHit) / 1000;
        return "Rate limit (429) this run: last one " + ago + "s ago";
    }

    // ---- For Morphe's own requests ----

    static boolean blocked() {
        return MorpheSettings.waitOutRateLimit() && until - SystemClock.elapsedRealtime() > 0;
    }

    static Limited limited() {
        return new Limited(text(until - SystemClock.elapsedRealtime()));
    }

    // ---- Helpers ----

    static String text(long leftMs) {
        long seconds = (leftMs + 999) / 1000;
        if (seconds <= 0) return "Reddit's rate limit was reached. Try again now.";
        if (seconds < 90) return "Reddit's rate limit was reached. Try again in " + seconds + "s.";
        return String.format(Locale.US, "Reddit's rate limit was reached. Try again in %d min.", (seconds + 59) / 60);
    }

    /** Sign-in requests go to www.reddit.com and are not part of the limit. */
    private static boolean exempt(Object request) {
        try {
            Object url = request.getClass().getMethod("g").invoke(request);
            if (!(url instanceof URL)) return false;
            URL u = (URL) url;
            return !"oauth.reddit.com".equalsIgnoreCase(u.getHost()) || u.getPath().contains("access_token");
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static long seconds(String value) {
        if (value == null) return -1;
        try {
            return (long) Math.ceil(Double.parseDouble(value.trim()));
        } catch (Throwable ignored) {
            return -1;
        }
    }

    private static String header(Object headers, String name) {
        try {
            if (headers == null) return null;
            Object value = headers.getClass().getMethod("get", String.class).invoke(headers, name);
            return value == null ? null : String.valueOf(value);
        } catch (Throwable ignored) {
            return null;
        }
    }
}
