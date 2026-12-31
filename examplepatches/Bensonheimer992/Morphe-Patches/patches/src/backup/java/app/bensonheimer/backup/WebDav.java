package app.bensonheimer.backup;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URI;
import java.net.URL;
import javax.net.ssl.HttpsURLConnection;

final class WebDav implements SyncTransfer.Remote {
    private final URL file;
    private final String authorization;

    WebDav(String address, String authorization) {
        URI uri = URI.create(address);
        if (!"https".equalsIgnoreCase(uri.getScheme()) || uri.getHost() == null
                || uri.getUserInfo() != null || uri.getQuery() != null || uri.getFragment() != null
                || uri.getPath().isEmpty() || uri.getPath().endsWith("/")) {
            throw new IllegalArgumentException("Expected an HTTPS file URL");
        }
        try {
            file = uri.toURL();
        } catch (IOException e) {
            throw new IllegalArgumentException(e);
        }
        this.authorization = authorization;
    }

    private HttpsURLConnection connect(String method) throws IOException {
        HttpsURLConnection connection = (HttpsURLConnection) file.openConnection();
        connection.setInstanceFollowRedirects(false);
        connection.setUseCaches(false);
        connection.setConnectTimeout(15000);
        connection.setReadTimeout(60000);
        connection.setRequestMethod(method);
        connection.setRequestProperty("Authorization", authorization);
        connection.setRequestProperty("Accept-Encoding", "identity");
        return connection;
    }

    private static String tag(HttpsURLConnection connection) {
        String value = connection.getHeaderField("ETag");
        return value != null && value.matches("\"[^\"\\r\\n]*\"") ? value : null;
    }

    @Override public String currentVersion() throws IOException {
        HttpsURLConnection connection = connect("HEAD");
        try {
            int code = connection.getResponseCode();
            if (code == 404) return null;
            if (code != 200) throw failure(code);
            String tag = tag(connection);
            if (tag == null) throw new IOException("WebDAV sync requires strong ETags.");
            return tag;
        } finally {
            connection.disconnect();
        }
    }

    @Override public String upload(File source, String version) throws IOException {
        BackupFiles.check(source);
        HttpsURLConnection connection = connect("PUT");
        try {
            connection.setDoOutput(true);
            connection.setFixedLengthStreamingMode((int) source.length());
            connection.setRequestProperty("Content-Type", "application/octet-stream");
            if (version == null) connection.setRequestProperty("If-None-Match", "*");
            else connection.setRequestProperty("If-Match", version);
            try (InputStream in = new FileInputStream(source); OutputStream out = connection.getOutputStream()) {
                BackupFiles.copy(in, out);
            }
            int code = connection.getResponseCode();
            if (code != 200 && code != 201 && code != 204) throw failure(code);
            return tag(connection);
        } finally {
            connection.disconnect();
        }
    }

    @Override public String download(File target, String previous) throws IOException {
        HttpsURLConnection connection = connect("GET");
        try {
            if (previous != null) connection.setRequestProperty("If-None-Match", previous);
            int code = connection.getResponseCode();
            if (code == 304 && previous != null) return null;
            if (code != 200) throw failure(code);
            String tag = tag(connection);
            if (tag == null) throw new IOException("WebDAV sync requires strong ETags.");
            if (tag.equals(previous)) return null;
            int length = connection.getContentLength();
            if (length > BackupFiles.LIMIT) throw new IOException("Planner exceeds 128 MiB.");
            try (InputStream in = connection.getInputStream(); OutputStream out = new FileOutputStream(target)) {
                BackupFiles.copy(in, out);
            }
            if (length >= 0 && target.length() != length) throw new IOException("Incomplete WebDAV download.");
            BackupFiles.check(target);
            return tag;
        } finally {
            connection.disconnect();
        }
    }

    private static IOException failure(int status) {
        switch (status) {
            case 401: case 403: return new IOException("Check the username, app password and file permissions.");
            case 404: return new IOException("Planner not found. Sync the sender first.");
            case 409: return new IOException("Create the parent folder on the server first.");
            case 412: return SyncTransfer.conflict();
            default: return new IOException("WebDAV returned HTTP " + status + ". Check the direct file URL.");
        }
    }
}
