package app.morphe.extension.chmate;

import java.net.URI;
import java.util.Locale;

/** Classifies native board database entries by server and key, never by title. */
final class BoardCleanup {
    static boolean matches(int mode, String name, String server, boolean external, SiteBoardGateway gateway) {
        String key = normalize(name);
        String address = normalize(server);
        String host = host(address);
        String keyHost = key.contains("/") ? host(key) : "";
        boolean imported = key.contains("/") && fiveChIo(keyHost);
        if (mode == 1) return !external && !imported && fiveChIo(host);
        boolean local = loopback(host) || loopback(keyHost);
        if (mode == 2) return external || imported || local;
        if (mode != 0) return false;
        if (imported || (external && fiveChIo(host))) return true;
        if (!local) return false;
        String board = key.replaceFirst("/+$", "").replaceFirst(".*/", "");
        String authority = loopback(host) ? authority(address) : authority(key);
        return gateway == null || gateway.registeredKey(authority, board) == null;
    }

    private static String normalize(String value) {
        return value == null ? "" : value.trim().toLowerCase(Locale.ROOT)
                .replace("%25", "%").replace("%2f", "/").replace("%2e", ".").replace("%3a", ":");
    }

    private static String host(String value) {
        try {
            String host = URI.create(value.contains("://") ? value : "http://" + value).getHost();
            return host == null ? "" : host;
        } catch (IllegalArgumentException invalid) {
            return "";
        }
    }

    private static String authority(String value) {
        try {
            return URI.create(value.contains("://") ? value : "http://" + value).getRawAuthority();
        } catch (IllegalArgumentException invalid) {
            return null;
        }
    }

    private static boolean fiveChIo(String host) {
        return host.equals("5ch.io") || host.endsWith(".5ch.io");
    }

    private static boolean loopback(String host) {
        return host.equals("localhost") || host.equals("[::1]") || host.equals("::1")
                || host.matches("127(?:\\.[0-9]{1,3}){3}");
    }

    private BoardCleanup() {}
}
