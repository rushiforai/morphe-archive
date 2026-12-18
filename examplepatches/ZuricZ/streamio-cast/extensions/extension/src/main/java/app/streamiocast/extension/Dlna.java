package app.streamiocast.extension;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.LinkProperties;
import android.net.Network;
import android.net.wifi.WifiManager;
import android.util.Log;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.HttpURLConnection;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.MulticastSocket;
import java.net.NetworkInterface;
import java.net.SocketTimeoutException;
import java.net.URL;
import java.net.URLConnection;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * DLNA (UPnP AV) TVs and other media renderers: finds them on the Wi-Fi with SSDP and controls one
 * with SOAP. The TV fetches the stream itself, so it plays only what it can decode. All calls block:
 * run them off the main thread.
 */
final class Dlna {
    private static final int TIMEOUT_MS = 4000;

    private Dlna() {
    }

    /** A UPnP error reply, with its code (716: resource not found, 714: illegal MIME type, ...). */
    static final class SoapFault extends IOException {
        final int code;

        SoapFault(int code, String description) {
            super("UPnP error " + code + (description == null || description.isEmpty() ? "" : ": " + description));
            this.code = code;
        }
    }

    /**
     * Searches until stopped: M-SEARCH requests every few seconds (their replies come to the
     * sending socket), and the "alive" announcements that devices send to the SSDP group, which
     * some TVs send without answering a search.
     */
    static final class Discovery {
        interface Listener {
            /** On a discovery thread; once per renderer and search round. */
            void onRenderer(DlnaXml.Renderer renderer);

            /**
             * On a discovery thread: a device answered but cannot play video, or its description
             * could not be read. {@code what} names it, for the "nothing found" hint.
             */
            void onOther(String what);
        }

        private final Context context;
        private final Listener listener;
        private final ExecutorService describe = Executors.newFixedThreadPool(2);
        /** Description URLs being read or read in this round, so each is read once. */
        private final Set<String> seen = ConcurrentHashMap.newKeySet();
        private volatile boolean running;
        private volatile DatagramSocket searchSocket;
        private volatile MulticastSocket notifySocket;
        private WifiManager.MulticastLock lock;

        Discovery(Context context, Listener listener) {
            this.context = context.getApplicationContext();
            this.listener = listener;
        }

        void start() {
            if (running) return;
            running = true;
            acquireLock();
            Network network = MediaUrls.lanNetwork(context);
            Log.i(CastHook.TAG, "DLNA: searching on " + (network == null ? "the default network" : "Wi-Fi " + network)
                    + ", phone at " + MediaUrls.lanIpv4(context));
            daemon(() -> search(network), "StremioCast-SSDP");
            daemon(() -> listen(network), "StremioCast-SSDP-notify");
        }

        void stop() {
            running = false;
            DatagramSocket s = searchSocket;
            if (s != null) s.close();
            MulticastSocket m = notifySocket;
            if (m != null) m.close();
            describe.shutdownNow();
            releaseLock();
        }

        private static void daemon(Runnable runnable, String name) {
            Thread thread = new Thread(runnable, name);
            thread.setDaemon(true);
            thread.start();
        }

        private void search(Network network) {
            try (DatagramSocket s = new DatagramSocket()) {
                searchSocket = s;
                // Over Wi-Fi even when a VPN is the default network.
                if (network != null) {
                    try {
                        network.bindSocket(s);
                    } catch (IOException e) {
                        Log.w(CastHook.TAG, "DLNA: could not bind to Wi-Fi", e);
                    }
                }
                s.setSoTimeout(500);
                InetAddress group = InetAddress.getByName(DlnaXml.SSDP_HOST);
                byte[] buffer = new byte[4096];
                long nextSearch = 0;
                int rounds = 0;
                while (running) {
                    long now = System.currentTimeMillis();
                    if (now >= nextSearch) {
                        if (rounds % 3 == 0) seen.clear();
                        for (String target : DlnaXml.SEARCH_TARGETS) {
                            byte[] request = DlnaXml.searchRequest(target).getBytes(StandardCharsets.US_ASCII);
                            s.send(new DatagramPacket(request, request.length, group, DlnaXml.SSDP_PORT));
                        }
                        // Twice at the start, as UDP can be lost; then every 5 s.
                        rounds++;
                        nextSearch = now + (rounds < 2 ? 500 : 5000);
                    }
                    DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
                    try {
                        s.receive(packet);
                    } catch (SocketTimeoutException e) {
                        continue;
                    }
                    onMessage(packet, network);
                }
            } catch (IOException e) {
                if (running) Log.w(CastHook.TAG, "DLNA search stopped", e);
            } finally {
                searchSocket = null;
            }
        }

        /** Announcements to the SSDP group. Optional: another app may hold the port. */
        private void listen(Network network) {
            try (MulticastSocket m = new MulticastSocket(null)) {
                notifySocket = m;
                m.setReuseAddress(true);
                m.bind(new InetSocketAddress(DlnaXml.SSDP_PORT));
                InetAddress group = InetAddress.getByName(DlnaXml.SSDP_HOST);
                NetworkInterface wifi = wifiInterface(network);
                if (wifi != null) m.joinGroup(new InetSocketAddress(group, DlnaXml.SSDP_PORT), wifi);
                else m.joinGroup(group);
                byte[] buffer = new byte[4096];
                while (running) {
                    DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
                    m.receive(packet);
                    onMessage(packet, network);
                }
            } catch (IOException | RuntimeException e) {
                if (running) Log.w(CastHook.TAG, "DLNA: not listening for announcements", e);
            } finally {
                notifySocket = null;
            }
        }

        private NetworkInterface wifiInterface(Network network) {
            if (network == null) return null;
            try {
                ConnectivityManager cm = context.getSystemService(ConnectivityManager.class);
                LinkProperties props = cm == null ? null : cm.getLinkProperties(network);
                return props == null || props.getInterfaceName() == null
                        ? null : NetworkInterface.getByName(props.getInterfaceName());
            } catch (IOException | RuntimeException e) {
                return null;
            }
        }

        private void onMessage(DatagramPacket packet, Network network) {
            String location = DlnaXml.locationOf(
                    new String(packet.getData(), 0, packet.getLength(), StandardCharsets.UTF_8));
            if (location != null && seen.add(location)) describe(location, network);
        }

        private void describe(String location, Network network) {
            try {
                describe.execute(() -> {
                    try {
                        String xml = get(location, network);
                        DlnaXml.Renderer renderer = DlnaXml.parseDescription(xml, location);
                        if (!running) return;
                        if (renderer != null) {
                            listener.onRenderer(renderer);
                        } else {
                            String name = DlnaXml.friendlyName(xml);
                            listener.onOther(name != null && !name.isEmpty() ? name : new URL(location).getHost());
                        }
                    } catch (Exception e) {
                        Log.w(CastHook.TAG, "DLNA: could not read " + location, e);
                        if (running) listener.onOther(hostOf(location) + " (unreadable)");
                    }
                });
            } catch (RuntimeException ignored) {
                // Stopped meanwhile.
            }
        }

        private static String hostOf(String url) {
            try {
                return new URL(url).getHost();
            } catch (IOException e) {
                return url;
            }
        }

        private void acquireLock() {
            // Some phones drop multicast, and the replies of some TVs, without it.
            try {
                WifiManager wifi = context.getSystemService(WifiManager.class);
                if (wifi == null) return;
                lock = wifi.createMulticastLock("StremioCast-DLNA");
                lock.setReferenceCounted(false);
                lock.acquire();
            } catch (RuntimeException e) {
                Log.w(CastHook.TAG, "DLNA: no multicast lock", e);
                lock = null;
            }
        }

        private void releaseLock() {
            try {
                if (lock != null) lock.release();
            } catch (RuntimeException ignored) {
                // Already released.
            }
            lock = null;
        }
    }

    /** Controls one renderer. */
    static final class Client {
        final DlnaXml.Renderer renderer;
        private final Context context;

        Client(Context context, DlnaXml.Renderer renderer) {
            this.renderer = renderer;
            this.context = context.getApplicationContext();
        }

        void load(String url, String title, String mimeType) throws IOException {
            Map<String, String> args = new LinkedHashMap<>();
            args.put("InstanceID", "0");
            args.put("CurrentURI", url);
            args.put("CurrentURIMetaData", DlnaXml.didl(title, url, mimeType));
            av("SetAVTransportURI", args);
        }

        void play() throws IOException {
            Map<String, String> args = instance();
            args.put("Speed", "1");
            av("Play", args);
        }

        void pause() throws IOException {
            av("Pause", instance());
        }

        void stop() throws IOException {
            av("Stop", instance());
        }

        void seek(long positionMs) throws IOException {
            Map<String, String> args = instance();
            args.put("Unit", "REL_TIME");
            args.put("Target", DlnaXml.formatTime(positionMs));
            av("Seek", args);
        }

        /** PLAYING, PAUSED_PLAYBACK, STOPPED, TRANSITIONING, NO_MEDIA_PRESENT, ... */
        String transportState() throws IOException {
            return DlnaXml.value(av("GetTransportInfo", instance()), "CurrentTransportState");
        }

        /** @return {position, duration} in ms; -1 where the TV does not say. */
        long[] position() throws IOException {
            String[] times = DlnaXml.values(av("GetPositionInfo", instance()), "RelTime", "TrackDuration");
            return new long[]{DlnaXml.parseTime(times[0]), DlnaXml.parseTime(times[1])};
        }

        boolean hasVolume() {
            return renderer.renderingControlUrl != null;
        }

        /** @return 0 to 100. */
        int volume() throws IOException {
            String v = DlnaXml.value(rc("GetVolume", channel()), "CurrentVolume");
            try {
                return v == null ? -1 : Integer.parseInt(v.trim());
            } catch (NumberFormatException e) {
                return -1;
            }
        }

        void setVolume(int level) throws IOException {
            Map<String, String> args = channel();
            args.put("DesiredVolume", Integer.toString(Math.max(0, Math.min(100, level))));
            rc("SetVolume", args);
        }

        boolean mute() throws IOException {
            String v = DlnaXml.value(rc("GetMute", channel()), "CurrentMute");
            return "1".equals(v) || "true".equalsIgnoreCase(v);
        }

        void setMute(boolean mute) throws IOException {
            Map<String, String> args = channel();
            args.put("DesiredMute", mute ? "1" : "0");
            rc("SetMute", args);
        }

        private static Map<String, String> instance() {
            Map<String, String> args = new LinkedHashMap<>();
            args.put("InstanceID", "0");
            return args;
        }

        private static Map<String, String> channel() {
            Map<String, String> args = instance();
            args.put("Channel", "Master");
            return args;
        }

        private String av(String action, Map<String, String> args) throws IOException {
            return soap(renderer.avTransportUrl, renderer.avTransportType, action, args);
        }

        private String rc(String action, Map<String, String> args) throws IOException {
            if (!hasVolume()) throw new IOException("No RenderingControl");
            return soap(renderer.renderingControlUrl, renderer.renderingControlType, action, args);
        }

        private String soap(String url, String serviceType, String action, Map<String, String> args)
                throws IOException {
            byte[] body = DlnaXml.soapBody(serviceType, action, args).getBytes(StandardCharsets.UTF_8);
            // Looked up each time: after Wi-Fi reconnects, the old Network no longer works.
            HttpURLConnection c = open(url, MediaUrls.lanNetwork(context));
            try {
                c.setRequestMethod("POST");
                c.setDoOutput(true);
                c.setRequestProperty("Content-Type", "text/xml; charset=\"utf-8\"");
                c.setRequestProperty("SOAPACTION", "\"" + serviceType + "#" + action + "\"");
                c.setFixedLengthStreamingMode(body.length);
                try (OutputStream out = c.getOutputStream()) {
                    out.write(body);
                }
                int code = c.getResponseCode();
                String reply = read(code >= 400 ? c.getErrorStream() : c.getInputStream());
                if (code >= 400) {
                    String error = DlnaXml.value(reply, "errorCode");
                    int errorCode;
                    try {
                        errorCode = error == null ? code : Integer.parseInt(error.trim());
                    } catch (NumberFormatException e) {
                        errorCode = code;
                    }
                    throw new SoapFault(errorCode, DlnaXml.value(reply, "errorDescription"));
                }
                return reply;
            } finally {
                c.disconnect();
            }
        }
    }

    /**
     * Opens the first byte of {@code url} over Wi-Fi, as a TV or Chromecast on the network would.
     *
     * @return "opens (HTTP 206, video/x-matroska)", "HTTP 404", or what failed.
     */
    static String probe(Context context, String url) {
        try {
            HttpURLConnection c = open(url, MediaUrls.lanNetwork(context));
            try {
                c.setRequestProperty("Range", "bytes=0-0");
                c.setInstanceFollowRedirects(true);
                int code = c.getResponseCode();
                if (code >= 400) return "HTTP " + code;
                return "opens (HTTP " + code + (c.getContentType() == null ? "" : ", " + c.getContentType()) + ")";
            } finally {
                c.disconnect();
            }
        } catch (IOException | RuntimeException e) {
            return "does not open (" + e.getClass().getSimpleName()
                    + (e.getMessage() == null ? "" : ": " + e.getMessage()) + ")";
        }
    }

    /** The stream's Content-Type from its server (a HEAD request), or null. */
    static String contentType(String url) {
        try {
            // Asked from the phone, where 127.0.0.1 is Stremio's server.
            HttpURLConnection c = open(url, null);
            try {
                c.setRequestMethod("HEAD");
                c.setInstanceFollowRedirects(true);
                return c.getResponseCode() < 400 ? c.getContentType() : null;
            } finally {
                c.disconnect();
            }
        } catch (IOException | RuntimeException e) {
            Log.w(CastHook.TAG, "DLNA: no content type for the stream", e);
            return null;
        }
    }

    static String get(String url, Network network) throws IOException {
        HttpURLConnection c = open(url, network);
        try {
            int code = c.getResponseCode();
            if (code >= 400) throw new IOException("HTTP " + code + " for " + url);
            return read(c.getInputStream());
        } finally {
            c.disconnect();
        }
    }

    private static HttpURLConnection open(String url, Network network) throws IOException {
        URL u = new URL(url);
        URLConnection c = network != null ? network.openConnection(u) : u.openConnection();
        c.setConnectTimeout(TIMEOUT_MS);
        c.setReadTimeout(TIMEOUT_MS);
        c.setUseCaches(false);
        return (HttpURLConnection) c;
    }

    private static String read(InputStream in) throws IOException {
        if (in == null) return "";
        try (InputStream input = in) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buffer = new byte[8192];
            int n;
            while ((n = input.read(buffer)) > 0) {
                if (out.size() > 1 << 20) throw new IOException("Reply too large");
                out.write(buffer, 0, n);
            }
            return new String(out.toByteArray(), StandardCharsets.UTF_8);
        }
    }
}
