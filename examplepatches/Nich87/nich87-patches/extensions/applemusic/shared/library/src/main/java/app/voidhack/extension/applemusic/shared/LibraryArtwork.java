package app.voidhack.extension.applemusic.shared;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.net.URLEncoder;
import java.util.Locale;
import java.util.regex.Pattern;

import javax.net.ssl.HttpsURLConnection;

public final class LibraryArtwork {
    private static final int MAX_CONTENT_BYTES = 2 * 1024 * 1024;
    private static final int MAX_ARTWORK_BYTES = 512 * 1024;
    private static final Pattern IMAGE_PATH = Pattern.compile(
            "(?:^|/)\\d+x\\d+[^/]*\\.(?:jpg|jpeg|png|webp|heic|heif)$",
            Pattern.CASE_INSENSITIVE);

    private LibraryArtwork() {}

    public static boolean isArtworkAuthority(String packageName, String authority) {
        return authority != null
                && (artworkAuthority(packageName).equals(authority)
                || artworkAuthority("com.apple.android.music").equals(authority));
    }

    public static String artworkAuthority(String packageName) {
        return packageName + ".provider.ArtworkProvider";
    }

    public static boolean isAllowedArtworkUrl(String value) {
        if (value == null || value.isEmpty()) return false;
        try {
            URI uri = new URI(value);
            String host = uri.getHost();
            String authority = uri.getRawAuthority();
            String path = uri.getPath();
            return "https".equalsIgnoreCase(uri.getScheme())
                    && uri.getUserInfo() == null
                    && uri.getQuery() == null
                    && uri.getFragment() == null
                    && (uri.getPort() == -1 || uri.getPort() == 443)
                    && authority != null
                    && !authority.endsWith(":")
                    && host != null
                    && (host.equalsIgnoreCase("mzstatic.com") || host.toLowerCase(Locale.ROOT).endsWith(".mzstatic.com"))
                    && path != null
                    && path.startsWith("/")
                    && !path.contains("..")
                    && IMAGE_PATH.matcher(path).find();
        } catch (URISyntaxException | RuntimeException ignored) {
            return false;
        }
    }

    public static String normalizeArtworkUrl(String raw, int sizePx) {
        return normalizeArtworkUrl(raw, sizePx, 600);
    }

    public static String normalizeArtworkUrl(String raw, int sizePx, int maxSize) {
        if (raw == null || raw.isEmpty()) return "";
        String url = raw.trim();
        if (url.regionMatches(true, 0, "http://", 0, "http://".length())) {
            url = "https://" + url.substring("http://".length());
        }
        int limit = Math.max(40, maxSize);
        String size = String.valueOf(Math.max(40, Math.min(sizePx, limit)));
        url = url.replace("{w}", size)
                .replace("{h}", size)
                .replace("{f}", "jpg")
                .replace("{c}", "bb");
        int slash = url.lastIndexOf('/');
        if (slash >= 0 && slash + 1 < url.length()) {
            String tail = url.substring(slash + 1);
            url = url.substring(0, slash + 1)
                    + tail.replaceFirst("[0-9]+x[0-9]+", size + "x" + size);
        }
        return isAllowedArtworkUrl(url) ? url : "";
    }

    private static byte[] readArtwork(InputStream input, int maxBytes) throws IOException {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        byte[] buffer = new byte[8192];
        int read;
        while ((read = input.read(buffer)) != -1) {
            if (output.size() + read > maxBytes) return null;
            output.write(buffer, 0, read);
        }
        return output.size() == 0 ? null : output.toByteArray();
    }

    public static Bitmap decodeContentArtwork(Context context, String uriString, int targetPx) {
        try (InputStream input = context.getContentResolver().openInputStream(Uri.parse(uriString))) {
            if (input == null) return null;
            byte[] data = readArtwork(input, MAX_CONTENT_BYTES);
            if (data == null) return null;
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            BitmapFactory.decodeByteArray(data, 0, data.length, bounds);
            int sample = 1;
            int maxDim = Math.max(bounds.outWidth, bounds.outHeight);
            while (targetPx > 0 && maxDim / (sample * 2) >= targetPx) sample *= 2;
            BitmapFactory.Options opts = new BitmapFactory.Options();
            opts.inSampleSize = sample;
            return BitmapFactory.decodeByteArray(data, 0, data.length, opts);
        } catch (Exception ignored) {
            return null;
        }
    }

    public static Bitmap downloadBitmap(String value) {
        if (!isAllowedArtworkUrl(value)) return null;
        HttpsURLConnection connection = null;
        try {
            connection = (HttpsURLConnection) new URL(value).openConnection();
            connection.setInstanceFollowRedirects(false);
            connection.setConnectTimeout(6000);
            connection.setReadTimeout(8000);
            connection.setRequestMethod("GET");
            if (connection.getResponseCode() != 200) return null;
            try (InputStream input = connection.getInputStream()) {
                byte[] data = readArtwork(input, MAX_ARTWORK_BYTES);
                return data == null ? null : BitmapFactory.decodeByteArray(data, 0, data.length);
            }
        } catch (Exception ignored) {
            return null;
        } finally {
            if (connection != null) connection.disconnect();
        }
    }

    public static String contentArtworkUri(String packageName, long persistentId, long albumPersistentId,
                                           boolean musicVideo, String token) {
        if (packageName == null || packageName.isEmpty()) return "";
        long targetPid;
        int contentType;
        if (musicVideo) {
            targetPid = persistentId;
            contentType = 2;
        } else if (albumPersistentId != 0L) {
            targetPid = albumPersistentId;
            contentType = 3;
        } else if (persistentId != 0L) {
            targetPid = persistentId;
            contentType = 1;
        } else {
            return "";
        }
        StringBuilder uri = new StringBuilder("content://")
                .append(artworkAuthority(packageName)).append("/library/")
                .append(contentType).append('/').append(targetPid);
        boolean hasQuery = false;
        if (token != null && !token.isEmpty()) {
            uri.append("?token=").append(encodeUriComponent(token));
            hasQuery = true;
        }
        if (persistentId != 0L && persistentId != targetPid) {
            uri.append(hasQuery ? '&' : '?').append("trackPid=").append(persistentId);
        }
        return uri.toString();
    }

    private static String encodeUriComponent(String value) {
        try {
            return URLEncoder.encode(value, "UTF-8");
        } catch (Exception ignored) {
            return value;
        }
    }
}
