package app.bensonheimer.backup;

import java.net.URI;
import java.net.URISyntaxException;

/** The server URL is already escaped. Folder and file names in the form are plain text. */
final class WebDavPath {
    static final String DEFAULT_FILE = "sync.realm";
    final String root, folder, name, url;

    WebDavPath(String server, String folder, String name) {
        this.root = root(server);
        this.folder = folder.replaceAll("^/+|/+$", "");
        this.name = name;
        this.url = directory() + encode(name);
    }

    private WebDavPath(String root, String url) {
        this.root = root(root);
        this.url = url;
        if (!url.startsWith(this.root)) throw new IllegalArgumentException();
        URI file = URI.create(url);
        if (file.getRawQuery() != null || file.getRawFragment() != null) throw new IllegalArgumentException();
        String path = decoded(file).substring(URI.create(this.root).getPath().length());
        int slash = path.lastIndexOf('/');
        folder = slash < 0 ? "" : path.substring(0, slash);
        name = path.substring(slash + 1);
        validName(name);
    }

    static WebDavPath saved(String root, String url) {
        // v1.5 stored only a complete file URL. Its parent is the initial browsing root.
        return new WebDavPath(root == null ? url.substring(0, url.lastIndexOf('/') + 1) : root, url);
    }

    static String root(String server) {
        URI uri = URI.create(server);
        if (!"https".equalsIgnoreCase(uri.getScheme()) || uri.getHost() == null || uri.getPort() > 65535
                || uri.getRawUserInfo() != null || uri.getRawQuery() != null || uri.getRawFragment() != null) {
            throw new IllegalArgumentException();
        }
        decoded(uri);
        return server.endsWith("/") ? server : server + "/";
    }

    String directory() {
        StringBuilder result = new StringBuilder(root);
        if (!folder.isEmpty()) {
            for (String part : folder.split("/")) result.append(encode(part)).append('/');
        }
        return result.toString();
    }

    static void validName(String name) {
        if (name.isEmpty() || ".".equals(name) || "..".equals(name) || name.contains("/") || name.contains("\\")
                || name.indexOf('\ufffd') >= 0) throw new IllegalArgumentException();
        for (int i = 0; i < name.length(); i++) {
            if (Character.isISOControl(name.charAt(i))) throw new IllegalArgumentException();
        }
    }

    private static String encode(String name) {
        validName(name);
        try {
            return new URI(null, null, "/" + name, null).toASCIIString().substring(1);
        } catch (URISyntaxException e) {
            throw new IllegalArgumentException(e);
        }
    }

    private static String decoded(URI uri) {
        String path = uri.getPath();
        if (path == null || path.contains("//") || uri.getRawPath().contains("%2F")
                || uri.getRawPath().contains("%2f")) throw new IllegalArgumentException();
        for (String part : path.split("/")) if (!part.isEmpty()) validName(part);
        return path;
    }

    // Only the name is returned. A server-supplied href is never used as a request URL.
    static String child(URI directory, String href) {
        try {
            URI ref = URI.create(href.startsWith("./") ? href.substring(2) : href);
            if (ref.isOpaque() || ref.getRawUserInfo() != null || ref.getRawQuery() != null
                    || ref.getRawFragment() != null || (!ref.isAbsolute() && ref.getRawAuthority() != null)
                    || href.startsWith("//")) return null;
            String path = decoded(ref);
            if (ref.isAbsolute()) {
                if (!"https".equalsIgnoreCase(ref.getScheme()) || !directory.getHost().equalsIgnoreCase(ref.getHost())
                        || port(directory) != port(ref)) return null;
            }
            if (path.startsWith("/")) {
                if (!path.startsWith(directory.getPath())) return null;
                path = path.substring(directory.getPath().length());
            }
            if (path.endsWith("/")) path = path.substring(0, path.length() - 1);
            validName(path);
            return path;
        } catch (IllegalArgumentException invalid) {
            return null;
        }
    }

    private static int port(URI uri) { return uri.getPort() == -1 ? 443 : uri.getPort(); }
}
