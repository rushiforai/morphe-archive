package app.template.extension.downloads;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.Locale;

/** No headers, credentials, fragments, opaque schemes or signed query strings. */
public final class DownloadPolicy {
    private DownloadPolicy() {}
    static final String ADM = "com.dv.adm";
    static final String ONE_DM = "idm.internet.download.manager";

    static boolean supported(String pkg) {
        return ADM.equals(pkg) || ONE_DM.equals(pkg);
    }

    static String origin(String url) {
        if (url == null || url.length() > 2048) return null;
        try {
            URI u = new URI(url);
            String host = u.getHost();
            if (host == null || !host.contains(".") || host.endsWith(".") ||
                !host.matches("[a-zA-Z0-9.-]+") || host.matches("[0-9.]+") ||
                host.toLowerCase(Locale.ROOT).endsWith(".local") ||
                u.getPort() != -1 || u.getRawUserInfo() != null ||
                u.getRawQuery() != null || u.getRawFragment() != null ||
                !host.equalsIgnoreCase(u.getRawAuthority()) ||
                !("https".equals(u.getScheme()) || "http".equals(u.getScheme()))) return null;
            String path = u.getRawPath();
            if (path == null || !path.matches("/[A-Za-z0-9_./~-]+") ||
                path.contains("..") || path.contains("//") ||
                !path.matches(".+[.][a-zA-Z0-9]{1,10}")) return null;
            return u.getScheme() + "://" + host.toLowerCase(Locale.ROOT);
        } catch (URISyntaxException invalid) {
            return null;
        }
    }

    static String title(String name) {
        return name != null && name.matches("[A-Za-z0-9_ -][A-Za-z0-9_ .()-]{0,126}") ? name : null;
    }
}
