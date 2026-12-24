// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.behaviour.redgifs.api;

import java.io.InterruptedIOException;
import java.net.SocketTimeoutException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import org.json.JSONException;
import org.json.JSONObject;

/**
 * Redgifs' temporary tokens, {@code GET https://api.redgifs.com/v2/auth/temporary}: the anonymous token redgifs.com
 * gives every visitor. Redgifs disabled the apps' client credentials (401 ClientDisabled). A token is bound to the
 * User-Agent and address it was issued to.
 */
public final class RedgifsTokens {
    /** Renew a little before the token's own expiry, so it doesn't run out between here and Redgifs. */
    public static final long EXPIRY_MARGIN_MS = 60_000;

    /** A token and the address Redgifs issued it to, or null when the reply named none. */
    public static final class Session {
        public final String token;
        public final String addr;

        public Session(String token, String addr) {
            this.token = token;
            this.addr = addr;
        }
    }

    /** Gets a new session; a fake in tests. */
    public interface Issuer {
        Session issue() throws Exception;
    }

    /** The cached session and when to stop using it; renewed when Redgifs rejects it. */
    public static final class Tokens {
        private final Issuer issuer;
        private Session session;
        private long renewAt;
        /** The last request's failure, or null once one succeeded. */
        private volatile Exception failure;

        public Tokens(Issuer issuer) {
            this.issuer = issuer;
        }

        /**
         * The session for a lookup. {@code previousStatus} is the HTTP status of the lookup's previous try, 0 for none:
         * the apps try again only when Redgifs rejected the token, so any other value means the cached one is spent and
         * is dropped before a new one is asked for. Throws when no session could be had, to every lookup that was
         * waiting by then: each would otherwise wait out a failure of its own, one after another.
         */
        public Session get(int previousStatus, long now) throws Exception {
            return get(previousStatus, null, now);
        }

        /**
         * {@link #get(int, long)} for a lookup that knows the token it sent: when another lookup has already renewed
         * that token since, the renewed session is returned rather than asked for again.
         */
        public Session get(int previousStatus, String rejected, long now) throws Exception {
            // Read before the wait for the lock: another one after it means a request failed meanwhile.
            Exception earlier = failure;
            synchronized (this) {
                return get(previousStatus, rejected, now, earlier);
            }
        }

        private Session get(int previousStatus, String rejected, long now, Exception earlier) throws Exception {
            boolean renewedSince = rejected != null && session != null && !session.token.equals(rejected);
            if (previousStatus != 0 && renewedSince && now < renewAt) return session;
            if (previousStatus != 0 || session == null || now >= renewAt) {
                session = null;
                if (failure != null && failure != earlier) throw failure;
                Session fresh = issue();
                long expiry = expiryMs(fresh.token);
                long renew = expiry > 0 ? expiry - EXPIRY_MARGIN_MS : Long.MAX_VALUE;
                // Without an expiry in it, or with one already due by this device's clock, keep it until Redgifs
                // rejects it: a wrong clock would otherwise ask for a new token on every lookup.
                renewAt = renew > now ? renew : Long.MAX_VALUE;
                session = fresh;
            }
            return session;
        }

        private Session issue() throws Exception {
            try {
                Session fresh = issuer.issue();
                failure = null;
                return fresh;
            } catch (Exception error) {
                // One lookup's own cancellation, which interrupts its thread, says nothing about Redgifs.
                if (!isInterrupt(error)) failure = error;
                throw error;
            }
        }
    }

    private RedgifsTokens() {}

    /**
     * Whether the thread was interrupted, which OkHttp's DNS over HTTPS reports as the cause of an unknown host, or adds
     * to an earlier cause. A timeout, which is an InterruptedIOException too, isn't that.
     */
    private static boolean isInterrupt(Throwable error) {
        if (error == null) return false;
        if (error instanceof InterruptedException
                || error instanceof InterruptedIOException && !(error instanceof SocketTimeoutException)) return true;
        for (Throwable added : error.getSuppressed()) {
            if (isInterrupt(added)) return true;
        }
        return isInterrupt(error.getCause());
    }

    /**
     * The session in a {@code /v2/auth/temporary} reply, {@code {"token":"…","addr":"…"}}. Throws
     * IllegalStateException for a missing token or one that can't go into an Authorization header, and JSONException
     * for a body that isn't JSON.
     */
    public static Session session(byte[] body) throws JSONException {
        JSONObject reply = new JSONObject(new String(body, StandardCharsets.UTF_8));
        String token = string(reply, "token");
        if (token == null || !token.matches("[A-Za-z0-9._~+/=-]+")) throw new IllegalStateException("Redgifs sent no token");
        return new Session(token, string(reply, "addr"));
    }

    /** The string at the key, or null for anything else: Android's optString turns a JSON null into "null". */
    public static String string(JSONObject object, String key) {
        Object value = object.opt(key);
        return value instanceof String ? (String) value : null;
    }

    /** When the token, a JWT, expires, in milliseconds since the epoch; 0 when it carries no readable expiry. */
    static long expiryMs(String token) {
        String[] parts = token.split("\\.", -1);
        if (parts.length != 3) return 0;
        byte[] payload = base64Url(parts[1]);
        if (payload == null) return 0;
        try {
            long exp = new JSONObject(new String(payload, StandardCharsets.UTF_8)).optLong("exp", 0);
            return exp > 0 && exp < Long.MAX_VALUE / 1000 ? exp * 1000 : 0;
        } catch (Exception error) {
            return 0;
        }
    }

    /** Decodes unpadded base64url, or returns null. (java.util.Base64 needs API 26; android.util.Base64 is Android's.) */
    static byte[] base64Url(String text) {
        if (text.length() % 4 == 1) return null;
        byte[] out = new byte[text.length() * 3 / 4];
        int bits = 0;
        int count = 0;
        int length = 0;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            int value;
            if (c >= 'A' && c <= 'Z') value = c - 'A';
            else if (c >= 'a' && c <= 'z') value = c - 'a' + 26;
            else if (c >= '0' && c <= '9') value = c - '0' + 52;
            else if (c == '-') value = 62;
            else if (c == '_') value = 63;
            else return null;
            bits = (bits << 6) | value;
            count += 6;
            if (count >= 8) {
                count -= 8;
                out[length++] = (byte) (bits >> count);
                bits &= (1 << count) - 1;
            }
        }
        return length == out.length ? out : Arrays.copyOf(out, length);
    }
}
