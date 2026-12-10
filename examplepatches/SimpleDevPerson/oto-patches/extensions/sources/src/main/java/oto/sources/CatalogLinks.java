package oto.sources;

import java.io.UnsupportedEncodingException;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.util.Locale;
import java.util.regex.Pattern;

public final class CatalogLinks {
    private static final String TRACK_ID = "[A-Za-z0-9]{22}";
    private static final Pattern SPOTIFY_ID = Pattern.compile(TRACK_ID);
    private static final Pattern SPOTIFY_TRACK = Pattern.compile("(?:/intl-[a-zA-Z-]+)?/track/(" + TRACK_ID + ")/?");
    private static final String SPOTIFY_URI = "spotify:track:";
    private static final Pattern YOUTUBE_ID = Pattern.compile("[A-Za-z0-9_-]{11}");
    private static final Pattern MARKS = Pattern.compile("\\p{M}+");
    private static final Pattern SEPARATORS = Pattern.compile("[^\\p{L}\\p{N}]+");
    private static final Pattern CANVAS_HOST = Pattern.compile("canvaz(?:-ak)?\\.scdn\\.co");

    private CatalogLinks() {}

    public static boolean matches(String title, String artist, long length, String candidateTitle,
                                  String candidateArtist, long candidateLength) {
        String titleKey = normalize(title);
        String artistKey = normalize(artist);
        return !titleKey.isEmpty() && !artistKey.isEmpty() && titleKey.equals(normalize(candidateTitle))
                && artistKey.equals(normalize(candidateArtist))
                && (length <= 0 || candidateLength <= 0 || Math.abs(length - candidateLength) <= 5000);
    }

    public static String spotifyTrack(String address) {
        String id = spotifyTrackId(address);
        return id.isEmpty() ? "" : "https://open.spotify.com/track/" + id;
    }

    static String spotifyTrackId(String address) {
        if (address.startsWith(SPOTIFY_URI)) {
            String id = address.substring(SPOTIFY_URI.length());
            return isSpotifyId(id) ? id : "";
        }
        URI uri = https(address);
        if (uri == null || !"open.spotify.com".equalsIgnoreCase(uri.getHost())) return "";
        java.util.regex.Matcher match = SPOTIFY_TRACK.matcher(uri.getPath());
        return match.matches() ? match.group(1) : "";
    }

    static boolean isSpotifyId(String value) {
        return SPOTIFY_ID.matcher(value).matches();
    }

    public static String youtubeMusicTrack(String address) {
        URI uri = https(address);
        if (uri == null) return "";
        String host = uri.getHost().toLowerCase(Locale.ROOT);
        if ("youtu.be".equals(host) && uri.getPath().length() == 12) return youtubeWatch(uri.getPath().substring(1));
        if (!"music.youtube.com".equals(host) && !"www.youtube.com".equals(host) && !"youtube.com".equals(host)) return "";
        if (!"/watch".equals(uri.getPath()) || uri.getRawQuery() == null) return "";
        for (String part : uri.getRawQuery().split("&")) {
            if (part.startsWith("v=")) return youtubeWatch(part.substring(2));
        }
        return "";
    }

    public static String canvasVideo(String address) {
        URI uri = https(address);
        return uri != null && CANVAS_HOST.matcher(uri.getHost().toLowerCase(Locale.ROOT)).matches()
                && uri.getPath().endsWith(".mp4") ? uri.toASCIIString() : "";
    }

    static URI https(String address) {
        try {
            URI uri = URI.create(address);
            return "https".equalsIgnoreCase(uri.getScheme()) && uri.getHost() != null
                    && uri.getUserInfo() == null && (uri.getPort() == -1 || uri.getPort() == 443) ? uri : null;
        } catch (IllegalArgumentException error) {
            return null;
        }
    }

    static String encode(String text) {
        try {
            return URLEncoder.encode(text, StandardCharsets.UTF_8.name());
        } catch (UnsupportedEncodingException error) {
            throw new AssertionError(error);
        }
    }

    private static String youtubeWatch(String id) {
        return YOUTUBE_ID.matcher(id).matches() ? "https://music.youtube.com/watch?v=" + id : "";
    }

    private static String normalize(String text) {
        String decomposed = Normalizer.normalize(text, Normalizer.Form.NFKD).toLowerCase(Locale.ROOT);
        return SEPARATORS.matcher(MARKS.matcher(decomposed).replaceAll("")).replaceAll(" ").trim();
    }
}
