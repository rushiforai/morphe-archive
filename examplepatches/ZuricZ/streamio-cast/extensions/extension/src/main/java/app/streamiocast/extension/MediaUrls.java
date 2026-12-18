package app.streamiocast.extension;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.LinkAddress;
import android.net.LinkProperties;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.Uri;

import java.io.UnsupportedEncodingException;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.URLEncoder;
import java.util.Locale;

/**
 * Stream URL helpers. Pure functions are separate from the Android lookups so they can be tested on
 * the JVM.
 */
public final class MediaUrls {
    /** Stremio's streaming server on the phone. */
    static final int STREMIO_SERVER_PORT = 11470;

    private MediaUrls() {
    }

    /**
     * Torrent streams are served by Stremio's server on the phone at 127.0.0.1:11470. The server
     * listens on all interfaces, so the Chromecast reaches it at the phone's LAN address.
     *
     * @return The url with a loopback host replaced by {@code lanIp}, or the url unchanged.
     */
    public static String rewriteLoopback(String url, String lanIp) {
        if (url == null || lanIp == null) return url;
        int[] host = hostRange(url);
        if (host == null || !isLoopbackHost(url.substring(host[0], host[1]))) return url;
        return url.substring(0, host[0]) + lanIp + url.substring(host[1]);
    }

    /**
     * The Chromecast loads subtitles with fetch(), so they need CORS headers, and Stremio's receiver
     * parses SRT-like text. Stremio's server on the phone serves any subtitle that way at
     * {@code /subtitles.vtt?from=<url>} (and links already on that server only need their host
     * rewritten).
     *
     * Stremio's player gets addon subtitles as {@code http://127.0.0.1:11470/subtitles.srt?from=...}
     * (or {@code .vtt}); the server writes WebVTT only for {@code /subtitles.vtt}, so the path is
     * changed to that.
     *
     * @param offsetMs Delay the server applies (positive: later), or 0 for none.
     * @return A WebVTT subtitle url the Chromecast can load, or null without a LAN address.
     */
    public static String subtitleUrl(String url, String lanIp, long offsetMs) {
        if (url == null || lanIp == null) return null;
        String result;
        if (isLoopback(url)) {
            result = rewriteLoopback(url, lanIp);
            int[] host = hostRange(result);
            int pathStart = host == null ? -1 : result.indexOf('/', host[1]);
            int query = result.indexOf('?');
            if (pathStart >= 0 && query > pathStart && result.startsWith("/subtitles.", pathStart)) {
                result = result.substring(0, pathStart) + "/subtitles.vtt" + result.substring(query);
            }
        } else {
            result = "http://" + lanIp + ":" + STREMIO_SERVER_PORT + "/subtitles.vtt?from=" + encode(url);
        }
        if (offsetMs != 0 && result.contains("/subtitles.vtt?")) result += "&offset=" + offsetMs;
        return result;
    }

    /**
     * The patch's audio converter ({@link ConvertServer}) for {@code sourceUrl} from {@code startMs}, as
     * a Chromecast reaches it. The converter runs on the phone, so a 127.0.0.1 source stays as it is.
     */
    public static String convertUrl(String sourceUrl, String lanIp, String key, long startMs) {
        return "http://" + lanIp + ":" + ConvertServer.PORT + "/convert?k=" + encode(key)
                + "&t=" + String.format(Locale.ROOT, "%.3f", startMs / 1000.0)
                + "&u=" + encode(sourceUrl);
    }

    /**
     * The converter's answer to where {@link #convertUrl} with the same stream and start begins
     * (the keyframe at or before it), asked on the phone itself.
     */
    public static String convertStartUrl(String sourceUrl, String key, long startMs) {
        return convertUrl(sourceUrl, "127.0.0.1", key, startMs).replaceFirst("/convert\\?", "/start?");
    }

    /**
     * A subtitle for a converted stream, from the converter: {@code stremioSubtitleUrl} (a link to
     * Stremio's server on the phone, from {@link #subtitleUrl} with 127.0.0.1) moved
     * {@code shiftMs} earlier, as the converted stream's time 0 is that far into the original.
     */
    public static String convertSubtitleUrl(String stremioSubtitleUrl, String lanIp, String key, long shiftMs) {
        return "http://" + lanIp + ":" + ConvertServer.PORT + "/subtitles?k=" + encode(key)
                + "&shift=" + shiftMs + "&u=" + encode(stremioSubtitleUrl);
    }

    /** The converter's health check, asked on the phone itself. */
    static String convertPingUrl() {
        return "http://127.0.0.1:" + ConvertServer.PORT + "/ping";
    }

    /** Whether the link is already HLS or DASH: the converter takes single files only. */
    public static boolean isPlaylist(String url) {
        String type = guessContentType(url);
        return type.equals("application/x-mpegurl") || type.equals("application/dash+xml");
    }

    /** Stremio's server's ffprobe of a stream, asked on the phone itself. */
    public static String probeUrl(String sourceUrl) {
        return "http://127.0.0.1:" + STREMIO_SERVER_PORT + "/hlsv2/probe?mediaURL=" + encode(sourceUrl);
    }

    private static String encode(String s) {
        try {
            return URLEncoder.encode(s, "UTF-8");
        } catch (UnsupportedEncodingException e) {
            throw new IllegalStateException(e);
        }
    }

    /**
     * @return Whether the url points at the phone itself (127.0.0.1, localhost, 0.0.0.0 or [::1]).
     */
    public static boolean isLoopback(String url) {
        int[] host = url == null ? null : hostRange(url);
        return host != null && isLoopbackHost(url.substring(host[0], host[1]));
    }

    private static boolean isLoopbackHost(String host) {
        host = host.toLowerCase(Locale.ROOT);
        return host.equals("127.0.0.1") || host.equals("localhost") || host.equals("0.0.0.0")
                || host.equals("[::1]");
    }

    /** Start and end index of the host, or null if the url has no scheme. Ignores user info. */
    private static int[] hostRange(String url) {
        int schemeEnd = url.indexOf("://");
        if (schemeEnd < 0) return null;
        int start = schemeEnd + 3;
        int end = start;
        while (end < url.length() && "/?#".indexOf(url.charAt(end)) < 0) end++;
        int at = url.lastIndexOf('@', end - 1);
        if (at >= start) start = at + 1;
        int hostEnd = start;
        if (hostEnd < end && url.charAt(hostEnd) == '[') {
            int close = url.indexOf(']', hostEnd);
            if (close >= 0 && close < end) return new int[]{start, close + 1};
        }
        while (hostEnd < end && url.charAt(hostEnd) != ':') hostEnd++;
        return new int[]{start, hostEnd};
    }

    /**
     * Stremio's receiver plays any video/* type in a video element and sends HLS to hls.js.
     */
    public static String guessContentType(String url) {
        String path = url;
        int cut = indexOfAny(path, "?#");
        if (cut >= 0) path = path.substring(0, cut);
        path = path.toLowerCase(Locale.ROOT);
        if (path.endsWith(".m3u8") || path.contains("/hlsv2/")) return "application/x-mpegurl";
        if (path.endsWith(".mpd")) return "application/dash+xml";
        if (path.endsWith(".webm")) return "video/webm";
        if (path.endsWith(".mkv")) return "video/x-matroska";
        return "video/mp4";
    }

    /**
     * @return The last path segment, decoded, as a fallback title. Torrent stream urls end in the
     * file index, such as {@code /<infohash>/0}, so a number gives "Stremio".
     */
    public static String titleFrom(Uri uri) {
        return titleFromSegment(uri.getLastPathSegment());
    }

    static String titleFromSegment(String segment) {
        return segment == null || segment.isEmpty() || segment.matches("\\d+") ? "Stremio" : segment;
    }

    /**
     * @return The IPv4 address of the phone on Wi-Fi or Ethernet, or null.
     */
    public static String lanIpv4(Context context) {
        Object[] lan = lan(context);
        return lan == null ? null : (String) lan[1];
    }

    /**
     * The Wi-Fi or Ethernet network with an IPv4 address, not a VPN: the one the Chromecast or TV is
     * on. Null without one.
     */
    public static Network lanNetwork(Context context) {
        Object[] lan = lan(context);
        return lan == null ? null : (Network) lan[0];
    }

    /** {network, its IPv4 address} for {@link #lanNetwork}, or null. */
    private static Object[] lan(Context context) {
        ConnectivityManager cm = context.getSystemService(ConnectivityManager.class);
        if (cm == null) return null;
        Network active = cm.getActiveNetwork();
        String ip = lanAddress(cm, active);
        if (ip != null) return new Object[]{active, ip};
        // The active network can be a VPN or mobile data while Wi-Fi is still connected.
        for (Network network : cm.getAllNetworks()) {
            ip = lanAddress(cm, network);
            if (ip != null) return new Object[]{network, ip};
        }
        return null;
    }

    /** The network's IPv4 address if it is Wi-Fi or Ethernet and not a VPN, else null. */
    private static String lanAddress(ConnectivityManager cm, Network network) {
        if (network == null) return null;
        NetworkCapabilities caps = cm.getNetworkCapabilities(network);
        if (caps == null) return null;
        // A VPN network also reports the transport under it (Wi-Fi) from Android 12, but its
        // address is not reachable from the Chromecast.
        if (caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN)
                || !caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)
                && !caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)) {
            return null;
        }
        return ipv4Of(cm, network);
    }

    private static String ipv4Of(ConnectivityManager cm, Network network) {
        LinkProperties props = cm.getLinkProperties(network);
        if (props == null) return null;
        for (LinkAddress address : props.getLinkAddresses()) {
            InetAddress inet = address.getAddress();
            if (inet instanceof Inet4Address && !inet.isLoopbackAddress()) {
                return inet.getHostAddress();
            }
        }
        return null;
    }

    private static int indexOfAny(String s, String chars) {
        for (int i = 0; i < s.length(); i++) {
            if (chars.indexOf(s.charAt(i)) >= 0) return i;
        }
        return -1;
    }
}
