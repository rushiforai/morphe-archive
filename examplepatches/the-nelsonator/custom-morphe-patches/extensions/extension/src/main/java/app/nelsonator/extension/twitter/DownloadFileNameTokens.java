package app.nelsonator.extension.twitter;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Extra filename template tokens for piko's X download options.
 * <p>
 * piko renders the download filename on the same thread that starts the download,
 * so the patch records the media URL in a thread local just before rendering.
 */
@SuppressWarnings("unused")
public final class DownloadFileNameTokens {

    /** Media URL file name without extension, e.g. {@code 2da-wiS9XJ42-9rv}. */
    public static final String TOKEN_MEDIA_NAME = "mediaName";

    /** UTC upload date {@code yyyy.MM.dd}, derived from the media ID in the URL. */
    public static final String TOKEN_UPLOAD_DATE = "uploadDate";

    private static final long TWITTER_EPOCH_MS = 1288834974657L;

    /** Characters that cannot appear in a file name on Android shared storage. */
    private static final Pattern ILLEGAL_FILENAME_CHARS = Pattern.compile("[\\\\/:*?\"<>|\\p{Cntrl}]+");

    /** Snowflake media ID path segment, e.g. /amplify_video/1805450004041285634/. */
    private static final Pattern MEDIA_ID_SEGMENT = Pattern.compile("/(\\d{15,20})(?:/|$)");

    private static final ThreadLocal<String> CURRENT_MEDIA_URL = new ThreadLocal<>();

    private DownloadFileNameTokens() {
    }

    public static void setMediaUrl(String url) {
        CURRENT_MEDIA_URL.set(url);
    }

    public static boolean isExtraToken(String token) {
        return TOKEN_MEDIA_NAME.equals(token) || TOKEN_UPLOAD_DATE.equals(token);
    }

    /**
     * @return the value of one of the extra tokens ("" when unavailable),
     * or null when {@code token} is not an extra token.
     */
    public static String tokenValue(String token) {
        if (TOKEN_MEDIA_NAME.equals(token)) {
            String value = mediaName(CURRENT_MEDIA_URL.get());
            return value == null ? "" : value;
        }
        if (TOKEN_UPLOAD_DATE.equals(token)) {
            String value = uploadDate(CURRENT_MEDIA_URL.get());
            return value == null ? "" : value;
        }
        return null;
    }

    public static List<String> appendEditorTokens(List<String> tokens) {
        List<String> result = new ArrayList<>(tokens);
        if (!result.contains(TOKEN_MEDIA_NAME)) result.add(TOKEN_MEDIA_NAME);
        if (!result.contains(TOKEN_UPLOAD_DATE)) result.add(TOKEN_UPLOAD_DATE);
        return Collections.unmodifiableList(result);
    }

    /**
     * Replacement for piko's final whole-filename sanitize. Only removes characters that are
     * not allowed in file names, so brackets, spaces and other literal template text survive.
     */
    public static String sanitizeFilename(String name, String fallback) {
        if (name == null) return fallback;
        String result = name.trim().replaceFirst("^@", "");
        result = ILLEGAL_FILENAME_CHARS.matcher(result).replaceAll("_");
        // Leading/trailing dots and whitespace are problematic on most file systems.
        result = result.replaceAll("^[.\\s]+|[.\\s]+$", "");
        return result.isEmpty() ? fallback : result;
    }

    /**
     * piko appends "_N" to multi-media posts unless the template has {mediaIndex}.
     * {mediaName} is already unique per file, so treat it the same way.
     */
    public static boolean templateHasIndex(String template, CharSequence mediaIndexToken) {
        return template.contains(mediaIndexToken) || template.contains("{" + TOKEN_MEDIA_NAME + "}");
    }

    static String mediaName(String url) {
        String path = urlPath(url);
        if (path == null) return null;
        int slash = path.lastIndexOf('/');
        String file = path.substring(slash + 1);
        int dot = file.indexOf('.');
        if (dot >= 0) file = file.substring(0, dot);
        return file.isEmpty() ? null : file;
    }

    static String uploadDate(String url) {
        String path = urlPath(url);
        if (path == null) return null;
        Matcher matcher = MEDIA_ID_SEGMENT.matcher(path);
        if (!matcher.find()) return null;
        try {
            long id = Long.parseLong(matcher.group(1));
            long millis = (id >>> 22) + TWITTER_EPOCH_MS;
            SimpleDateFormat format = new SimpleDateFormat("yyyy.MM.dd", Locale.US);
            format.setTimeZone(TimeZone.getTimeZone("UTC"));
            return format.format(new Date(millis));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static String urlPath(String url) {
        if (url == null || url.isEmpty()) return null;
        String path = url;
        int query = path.indexOf('?');
        if (query >= 0) path = path.substring(0, query);
        int fragment = path.indexOf('#');
        if (fragment >= 0) path = path.substring(0, fragment);
        int scheme = path.indexOf("://");
        if (scheme >= 0) {
            int firstSlash = path.indexOf('/', scheme + 3);
            path = firstSlash >= 0 ? path.substring(firstSlash) : "";
        }
        return path.isEmpty() ? null : path;
    }
}
