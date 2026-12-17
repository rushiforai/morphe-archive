/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/4891
 *
 * Modified by lavin33, 2026-12-04
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.morphe.extension.music.patches.casting;

import android.net.ConnectivityManager;
import android.net.LinkAddress;
import android.net.LinkProperties;
import android.net.Network;
import android.net.NetworkCapabilities;

import androidx.annotation.GuardedBy;
import androidx.annotation.Nullable;

import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserException;
import org.xmlpull.v1.XmlPullParserFactory;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.StringReader;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.Proxy;
import java.net.SocketTimeoutException;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.Utils;
import rvx.http.okhttp3.Call;
import rvx.http.okhttp3.OkHttpClient;
import rvx.http.okhttp3.Request;
import rvx.http.okhttp3.Response;
import rvx.http.okhttp3.ResponseBody;

/** Finds LAN renderers with SSDP, with bounded direct Sonos probes when multicast is blocked. */
final class SonosDiscovery {
    interface Listener {
        void onDevicesChanged(List<SonosDevice> devices);
    }

    private static final String SSDP_ADDRESS = "239.255.255.250";
    private static final int SSDP_PORT = 1900;
    private static final String[] SSDP_SEARCH_TARGETS = {
            "urn:schemas-upnp-org:device:ZonePlayer:1", "urn:schemas-upnp-org:device:MediaRenderer:1"
    };
    private static final int SSDP_LISTEN_MILLIS = 6000;
    private static final int MAX_SSDP_RESPONSE_BYTES = 4096;
    private static final int MAX_DESCRIPTIONS = 64;
    private static final int SONOS_PORT = 1400;
    private static final String SONOS_DESCRIPTION_PATH = "/xml/device_description.xml";
    private static final int PROBE_THREADS = 16;
    private static final int PROBE_TIMEOUT_MILLIS = 800;
    private static final int DESCRIPTION_TIMEOUT_MILLIS = 2000;
    private static final int MAX_XML_BYTES = 256 * 1024;
    private static final int MAX_DEVICE_DEPTH = 32;
    private static final OkHttpClient httpClient = new OkHttpClient.Builder()
            .proxy(Proxy.NO_PROXY)
            .followRedirects(false)
            .retryOnConnectionFailure(false)
            .build();

    @Nullable
    private static volatile Search active;
    @Nullable
    private static volatile Listener listener;

    private record Lan(Network network, Inet4Address address, int prefix) {
        boolean accepts(InetAddress peer) {
            return peer instanceof Inet4Address && onLink(address, prefix, peer);
        }
    }

    private record Controls(String transport, String rendering) {
    }

    private record DeviceDescription(@Nullable String udn, @Nullable String friendlyName,
                                     @Nullable String roomName, @Nullable String modelName,
                                     @Nullable Controls controls) {
    }

    private SonosDiscovery() {
    }

    static List<SonosDevice> getDevices() {
        Search search = active;
        return search == null ? Collections.emptyList() : new ArrayList<>(search.devices.values());
    }

    static void setListener(@Nullable Listener newListener) {
        listener = newListener;
    }

    static synchronized void startSearch() {
        stopSearch();
        Search search = new Search();
        active = search;
        search.probes.execute(search::start);
    }

    static synchronized void stopSearch() {
        Search search = active;
        if (search != null) {
            active = null;
            search.close();
        }
    }

    static final class Search {
        private final Map<String, SonosDevice> devices = new ConcurrentHashMap<>();
        @GuardedBy("this")
        private final Set<URI> descriptions = new HashSet<>();
        @GuardedBy("this")
        private final Set<DatagramSocket> sockets = new HashSet<>();
        @GuardedBy("this")
        private final Set<Call> calls = new HashSet<>();
        final ThreadPoolExecutor probes = new ThreadPoolExecutor(PROBE_THREADS, PROBE_THREADS, 0,
                TimeUnit.MILLISECONDS, new LinkedBlockingQueue<>());
        private final ExecutorService ssdp = Executors.newCachedThreadPool();
        final ThreadPoolExecutor fetches = new ThreadPoolExecutor(4, 4, SSDP_LISTEN_MILLIS, TimeUnit.MILLISECONDS,
                new ArrayBlockingQueue<>(MAX_DESCRIPTIONS));
        private volatile boolean closed;

        Search() {
            fetches.allowCoreThreadTimeOut(true);
        }

        void start() {
            List<Lan> lans = lans();
            synchronized (this) {
                if (closed) {
                    return;
                }
                for (Lan lan : lans) {
                    OkHttpClient probeClient = client(lan, PROBE_TIMEOUT_MILLIS, PROBE_TIMEOUT_MILLIS);
                    OkHttpClient descriptionClient = client(lan, DESCRIPTION_TIMEOUT_MILLIS, DESCRIPTION_TIMEOUT_MILLIS);
                    ssdp.execute(() -> searchSsdp(lan, descriptionClient));
                    AtomicInteger nextHost = new AtomicInteger();
                    for (int index = 0; index < PROBE_THREADS; index++) {
                        probes.execute(() -> probeSubnet(lan, nextHost, probeClient));
                    }
                }
                ssdp.shutdown();
                probes.shutdown();
            }
        }

        synchronized void close() {
            if (closed) {
                return;
            }
            closed = true;

            // Cancel network operations directly. Interrupting an OkHttp worker during TCP fallback
            // can throw InterruptedException out of Call.execute() and crash the Android process.
            probes.getQueue().clear();
            fetches.getQueue().clear();
            probes.shutdown();
            ssdp.shutdown();
            fetches.shutdown();
            for (DatagramSocket socket : sockets) {
                socket.close();
            }
            for (Call call : calls) {
                call.cancel();
            }
        }

        private void searchSsdp(Lan lan, OkHttpClient client) {
            try (DatagramSocket socket = new DatagramSocket(null)) {
                synchronized (this) {
                    if (closed) {
                        return;
                    }
                    sockets.add(socket);
                }
                try {
                    lan.network().bindSocket(socket);
                    socket.bind(new InetSocketAddress(lan.address(), 0));
                    sendSearch(socket);
                    byte[] buffer = new byte[MAX_SSDP_RESPONSE_BYTES + 1];
                    DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
                    long deadline = System.nanoTime() + TimeUnit.MILLISECONDS.toNanos(SSDP_LISTEN_MILLIS);
                    while (!closed) {
                        long remainingMillis = TimeUnit.NANOSECONDS.toMillis(deadline - System.nanoTime());
                        if (remainingMillis <= 0) {
                            return;
                        }
                        socket.setSoTimeout((int) remainingMillis);
                        packet.setLength(buffer.length);
                        socket.receive(packet);
                        if (packet.getLength() <= MAX_SSDP_RESPONSE_BYTES && lan.accepts(packet.getAddress())) {
                            String response = new String(buffer, 0, packet.getLength(), StandardCharsets.US_ASCII);
                            URI location = parseLocation(response, packet.getAddress().getHostAddress());
                            if (location != null) {
                                enqueueDescription(client, location);
                            }
                        }
                    }
                } finally {
                    synchronized (this) {
                        sockets.remove(socket);
                    }
                }
            } catch (SocketTimeoutException ignored) {
                // Normal end of the discovery window.
            } catch (IOException ex) {
                if (!closed) {
                    Logger.printInfo(() -> "SSDP search failed", ex);
                }
            }
        }

        synchronized void enqueueDescription(OkHttpClient client, URI location) {
            if (!closed && descriptions.size() < MAX_DESCRIPTIONS && descriptions.add(location)) {
                fetches.execute(() -> fetch(client, location, true));
            }
        }

        private void probeSubnet(Lan lan, AtomicInteger nextHost, OkHttpClient client) {
            int local = ipv4(lan.address());
            int mask = mask(Math.max(lan.prefix(), 24));
            int subnet = local & mask;
            int hostCount = ~mask + 1;
            for (int host; !closed && (host = nextHost.getAndIncrement()) < hostCount; ) {
                InetAddress peer = address(subnet | host);
                if (lan.accepts(peer)) {
                    URI location = URI.create("http://" + peer.getHostAddress() + ":" + SONOS_PORT
                            + SONOS_DESCRIPTION_PATH);
                    fetch(client, location, false);
                }
            }
        }

        void fetch(OkHttpClient client, URI location, boolean reportFailure) {
            final Call call;
            synchronized (this) {
                if (closed) {
                    return;
                }
                Request request = new Request.Builder().url(location.toString()).header("Connection", "close").build();
                call = client.newCall(request);
                calls.add(call);
            }
            try (Response response = call.execute()) {
                if (!response.isSuccessful() || closed) {
                    return;
                }
                SonosDevice device = parseDescription(location, readXml(response));
                if (device == null || closed) {
                    return;
                }
                SonosDevice previous = devices.put(device.id(), device);
                Listener current = listener;
                if (!device.equals(previous) && current != null && !closed) {
                    current.onDevicesChanged(new ArrayList<>(devices.values()));
                }
            } catch (IOException | XmlPullParserException ex) {
                if (!closed && reportFailure) {
                    Logger.printDebug(() -> "Could not read device description at " + location, ex);
                }
            } finally {
                synchronized (this) {
                    calls.remove(call);
                }
            }
        }
    }

    private static void sendSearch(DatagramSocket socket) throws IOException {
        InetAddress group = InetAddress.getByName(SSDP_ADDRESS);
        for (String target : SSDP_SEARCH_TARGETS) {
            byte[] query = ("M-SEARCH * HTTP/1.1\r\nHOST: " + SSDP_ADDRESS + ":" + SSDP_PORT
                    + "\r\nMAN: \"ssdp:discover\"\r\nMX: 2\r\nST: " + target + "\r\n\r\n")
                    .getBytes(StandardCharsets.US_ASCII);
            socket.send(new DatagramPacket(query, query.length, group, SSDP_PORT));
        }
    }

    @Nullable
    static URI parseLocation(String response, String sender) {
        String[] lines = response.split("\r?\n");
        if (lines.length == 0 || !lines[0].matches("HTTP/1\\.[01] 200(?: .*)?")) {
            return null;
        }
        URI result = null;
        for (int index = 1; index < lines.length; index++) {
            String line = lines[index];
            if (line.isEmpty()) {
                break;
            }
            int colon = line.indexOf(':');
            if (colon >= 0 && line.substring(0, colon).equalsIgnoreCase("Location")) {
                if (result != null) {
                    return null;
                }
                try {
                    result = new URI(line.substring(colon + 1).trim());
                } catch (URISyntaxException ex) {
                    return null;
                }
                if (!isEndpoint(result, sender)) {
                    return null;
                }
            }
        }
        return result;
    }

    private static boolean isEndpoint(URI uri, String peer) {
        int port = uri.getPort();
        return "http".equalsIgnoreCase(uri.getScheme()) && peer.equals(uri.getHost())
                && uri.getRawFragment() == null && uri.getRawUserInfo() == null
                && (port == -1 || (port >= 1 && port <= 65535));
    }

    private static int port(URI uri) {
        return uri.getPort() == -1 ? 80 : uri.getPort();
    }

    @Nullable
    static URI resolveEndpoint(URI description, URI base, String control) throws IOException {
        try {
            URI endpoint = base.resolve(new URI(control));
            String peer = description.getHost();
            return isEndpoint(base, peer) && port(base) == port(description)
                    && isEndpoint(endpoint, peer) && port(endpoint) == port(description) ? endpoint : null;
        } catch (URISyntaxException ex) {
            throw new IOException("Invalid device control URI", ex);
        }
    }

    static Call control(Request request, String peer, int connectTimeout, int readTimeout) throws IOException {
        if (!isEndpoint(request.url().uri(), peer)) {
            throw new IOException("Not an endpoint of the selected speaker");
        }
        InetAddress address = InetAddress.getByName(peer); // Discovery supplies a numeric address, not a hostname.
        for (Lan lan : lans()) {
            if (lan.accepts(address)) {
                return client(lan, connectTimeout, readTimeout).newCall(request);
            }
        }
        throw new IOException("The speaker is not on the current LAN");
    }

    private static OkHttpClient client(Lan lan, int connectTimeout, int readTimeout) {
        return httpClient.newBuilder()
                .socketFactory(lan.network().getSocketFactory())
                .connectTimeout(connectTimeout, TimeUnit.MILLISECONDS)
                .readTimeout(readTimeout, TimeUnit.MILLISECONDS)
                .callTimeout(connectTimeout + readTimeout, TimeUnit.MILLISECONDS)
                .build();
    }

    static String readXml(Response response) throws IOException {
        ResponseBody body = response.body();
        if (body == null || body.contentLength() > MAX_XML_BYTES) {
            throw new IOException("Missing or oversized device XML body");
        }
        InputStream input = body.byteStream();
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        byte[] buffer = new byte[4096];
        for (int count; (count = input.read(buffer)) != -1; ) {
            if (count > MAX_XML_BYTES - bytes.size()) {
                throw new IOException("Oversized device XML body");
            }
            bytes.write(buffer, 0, count);
        }
        return bytes.toString(StandardCharsets.UTF_8.name());
    }

    static XmlPullParser parser(String xml) throws XmlPullParserException {
        if (xml.contains("<!DOCTYPE")) {
            throw new XmlPullParserException("Device XML must not declare a DTD");
        }
        XmlPullParserFactory factory = XmlPullParserFactory.newInstance();
        factory.setNamespaceAware(true);
        XmlPullParser parser = factory.newPullParser();
        parser.setInput(new StringReader(xml));
        return parser;
    }

    @Nullable
    static SonosDevice parseDescription(URI location, String xml) throws XmlPullParserException, IOException {
        XmlPullParser parser = parser(xml);
        if (parser.nextTag() != XmlPullParser.START_TAG || !"root".equals(parser.getName())) {
            return null;
        }
        URI base = location;
        DeviceDescription device = null;
        while (parser.next() != XmlPullParser.END_DOCUMENT) {
            if (parser.getEventType() != XmlPullParser.START_TAG || parser.getDepth() != 2) {
                continue;
            }
            if ("URLBase".equals(parser.getName())) {
                try {
                    base = location.resolve(new URI(parser.nextText().trim()));
                } catch (URISyntaxException ex) {
                    throw new IOException("Invalid URLBase", ex);
                }
            } else if (device == null && "device".equals(parser.getName())) {
                device = parseDevice(parser);
            }
        }
        if (device == null || device.controls() == null) {
            return null;
        }

        URI transport = resolveEndpoint(location, base, device.controls().transport());
        URI rendering = resolveEndpoint(location, base, device.controls().rendering());
        if (transport == null || rendering == null) {
            return null;
        }
        String name = device.roomName() != null ? device.roomName() : device.friendlyName();
        return new SonosDevice(location.getHost(), name == null ? location.getHost() : name,
                device.udn() == null ? location.toString() : device.udn(),
                device.modelName() == null ? "" : device.modelName(), transport.toString(), rendering.toString());
    }

    private static DeviceDescription parseDevice(XmlPullParser parser) throws XmlPullParserException, IOException {
        int depth = parser.getDepth();
        if (depth > MAX_DEVICE_DEPTH) {
            throw new XmlPullParserException("Device description nested too deeply");
        }
        String udn = null;
        String friendlyName = null;
        String roomName = null;
        String modelName = null;
        Controls own = null;
        Controls embedded = null;
        while (nextChild(parser, depth)) {
            switch (parser.getName()) {
                case "UDN" -> udn = text(parser);
                case "friendlyName" -> friendlyName = text(parser);
                case "roomName" -> roomName = text(parser);
                case "modelName" -> modelName = text(parser);
                case "serviceList" -> own = parseServices(parser);
                case "deviceList" -> {
                    while (nextChild(parser, depth + 1)) {
                        if (embedded == null && "device".equals(parser.getName())) {
                            embedded = parseDevice(parser).controls();
                        }
                    }
                }
                default -> { }
            }
        }
        return new DeviceDescription(udn, friendlyName, roomName, modelName, own == null ? embedded : own);
    }

    @Nullable
    private static Controls parseServices(XmlPullParser parser) throws XmlPullParserException, IOException {
        int depth = parser.getDepth();
        String transport = null;
        String rendering = null;
        while (nextChild(parser, depth)) {
            if (!"service".equals(parser.getName())) {
                continue;
            }
            String type = null;
            String controlUrl = null;
            while (nextChild(parser, depth + 1)) {
                switch (parser.getName()) {
                    case "serviceType" -> type = text(parser);
                    case "controlURL" -> controlUrl = text(parser);
                    default -> { }
                }
            }
            if (controlUrl != null && type != null) {
                if (type.startsWith("urn:schemas-upnp-org:service:AVTransport:")) {
                    transport = controlUrl;
                } else if (type.startsWith("urn:schemas-upnp-org:service:RenderingControl:")) {
                    rendering = controlUrl;
                }
            }
        }
        return transport == null || rendering == null ? null : new Controls(transport, rendering);
    }

    private static boolean nextChild(XmlPullParser parser, int depth) throws XmlPullParserException, IOException {
        for (int event; (event = parser.next()) != XmlPullParser.END_DOCUMENT; ) {
            if (event == XmlPullParser.END_TAG && parser.getDepth() == depth) {
                return false;
            }
            if (event == XmlPullParser.START_TAG && parser.getDepth() == depth + 1) {
                return true;
            }
        }
        throw new XmlPullParserException("Incomplete device description");
    }

    @Nullable
    private static String text(XmlPullParser parser) throws XmlPullParserException, IOException {
        String text = parser.nextText().trim();
        return text.isEmpty() ? null : text;
    }

    @SuppressWarnings("deprecation")
    private static List<Lan> lans() {
        ConnectivityManager manager = Utils.getContext().getSystemService(ConnectivityManager.class);
        List<Lan> lans = new ArrayList<>();
        if (manager == null) {
            return lans;
        }
        for (Network network : manager.getAllNetworks()) {
            NetworkCapabilities capabilities = manager.getNetworkCapabilities(network);
            if (capabilities == null || !capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_VPN)
                    || (!capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)
                        && !capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET))) {
                continue;
            }
            LinkProperties properties = manager.getLinkProperties(network);
            if (properties == null) {
                continue;
            }
            for (LinkAddress link : properties.getLinkAddresses()) {
                if (link.getAddress() instanceof Inet4Address ip && isLocal(ip)) {
                    lans.add(new Lan(network, ip, link.getPrefixLength()));
                }
            }
        }
        return lans;
    }

    private static boolean isLocal(InetAddress address) {
        return address.isSiteLocalAddress() || address.isLinkLocalAddress();
    }

    static boolean onLink(InetAddress local, int prefix, InetAddress peer) {
        if (!(local instanceof Inet4Address) || !(peer instanceof Inet4Address) || !isLocal(peer)
                || prefix < 1 || prefix > 31) {
            return false;
        }
        int netmask = mask(prefix);
        int address = ipv4(local);
        int target = ipv4(peer);
        int host = target & ~netmask;
        return address != target && (address & netmask) == (target & netmask)
                && (prefix == 31 || (host != 0 && host != ~netmask));
    }

    private static int mask(int prefix) {
        return -1 << (32 - prefix);
    }

    private static int ipv4(InetAddress address) {
        byte[] bytes = address.getAddress();
        return (bytes[0] & 0xff) << 24 | (bytes[1] & 0xff) << 16 | (bytes[2] & 0xff) << 8 | (bytes[3] & 0xff);
    }

    private static InetAddress address(int address) {
        try {
            return InetAddress.getByAddress(new byte[] {
                    (byte) (address >>> 24), (byte) (address >>> 16), (byte) (address >>> 8), (byte) address
            });
        } catch (IOException ex) {
            throw new AssertionError(ex); // A four-byte address is always valid.
        }
    }
}
