package app.classicbudget.extension;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.List;

import javax.net.ssl.SSLException;
import javax.net.ssl.SSLSocket;

/**
 * Runtime part of "Dropbox: modern TLS": protocol choice for every Dropbox socket.
 *
 * The original SDK enables exactly one protocol on each socket (the first of TLSv1.2 / TLSv1.0 /
 * TLSv1 it finds). Forcing only TLSv1.2 would break the app once Dropbox turns TLS 1.2 off, so the
 * socket gets TLSv1.3 and TLSv1.2, each only if the phone supports it (TLS 1.3 needs Android 10+).
 * The handshake then picks the newest one both sides support. Older protocols stay off: Dropbox
 * refuses them. Cipher suites are left at the phone's defaults.
 *
 * The protocol of the last completed handshake is kept for Plus Diagnostics (no address, no data).
 */
@SuppressWarnings("unused")
public final class DropboxTls {
    private static final String[] WANTED = {"TLSv1.3", "TLSv1.2"};
    private static final String PREFS = "cb-dropbox-tls";
    private static final long REWRITE_AFTER_MS = 10 * 60 * 1000;
    private static volatile String lastProtocol;
    private static volatile long lastSavedAt;

    private DropboxTls() {
    }

    /** Replaces the SDK's per-socket setup. */
    public static void enableProtocols(SSLSocket socket) throws SSLException {
        String[] enabled = choose(socket.getSupportedProtocols());
        if (enabled.length == 0) {
            throw new SSLException("Socket doesn't support protocols \"TLSv1.3\" or \"TLSv1.2\".");
        }
        socket.setEnabledProtocols(enabled);
        socket.addHandshakeCompletedListener(event -> remember(event.getSession().getProtocol()));
    }

    /** Saves the negotiated protocol; skipped when unchanged and saved recently. Never throws. */
    private static void remember(String protocol) {
        try {
            long now = System.currentTimeMillis();
            boolean same = protocol.equals(lastProtocol);
            if (same && now - lastSavedAt < REWRITE_AFTER_MS) return;
            lastProtocol = protocol;
            lastSavedAt = now;
            Context context = com.youneedabudget.ynab.core.app.d.i();
            prefs(context).edit().putString("protocol", protocol).putLong("time", now).apply();
        } catch (Throwable ignored) {
            // Diagnostics must never affect the Dropbox connection.
        }
    }

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    /** Protocol of the last Dropbox handshake, e.g. "TLSv1.3", or null if none was saved. */
    public static String lastProtocol(Context context) {
        return prefs(context).getString("protocol", null);
    }

    /** Time of {@link #lastProtocol}, in milliseconds since the epoch, or 0. */
    public static long lastTime(Context context) {
        return prefs(context).getLong("time", 0);
    }

    /** Wanted protocols that are in {@code supported}, newest first. */
    static String[] choose(String[] supported) {
        List<String> result = new ArrayList<>();
        for (String wanted : WANTED) {
            for (String candidate : supported) {
                if (wanted.equals(candidate)) {
                    result.add(wanted);
                    break;
                }
            }
        }
        return result.toArray(new String[0]);
    }
}
