package dev.materialtidal.extension.tidal.jam;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.MulticastSocket;
import java.net.SocketTimeoutException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import dev.materialtidal.extension.tidal.jam.JamModels.DiscoveredJam;

/**
 * Pure-Java UDP multicast + broadcast LAN discovery for Variant B (MaterialTidal ↔ MaterialTidal).
 * Packet format: {@code "MTJAM1:" + JSON}.
 */
public final class JamLanDiscovery {

    public static final String MULTICAST_GROUP = "239.255.77.84";
    public static final int DISCOVERY_PORT = 41984;
    public static final String MAGIC_PREFIX = "MTJAM1:";
    private static final long STALE_MS = 8500L;

    public interface BeaconSupplier {
        DiscoveredJam getBeacon();
    }

    public interface DiscoveryListener {
        void onJamsUpdated(List<DiscoveredJam> jams);
    }

    // ---- Pure packet codec (unit-testable without sockets) ----

    public static byte[] encodeBeaconPacket(DiscoveredJam jam) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("op", "beacon");
        m.put("sid", jam.sessionId);
        m.put("code", jam.sessionCode);
        m.put("host", jam.hostName);
        m.put("ip", jam.hostIp);
        m.put("port", jam.port);
        m.put("tok", jam.joinToken);
        m.put("cnt", jam.participantCount);
        m.put("trk", jam.currentTrackTitle);
        m.put("art", jam.currentTrackArtist);
        return (MAGIC_PREFIX + JamJson.stringify(m)).getBytes(StandardCharsets.UTF_8);
    }

    public static byte[] encodeByePacket(String sessionId) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("op", "bye");
        m.put("sid", sessionId != null ? sessionId : "");
        return (MAGIC_PREFIX + JamJson.stringify(m)).getBytes(StandardCharsets.UTF_8);
    }

    public static class DecodedPacket {
        public final boolean isBye;
        public final String sessionId;
        public final DiscoveredJam jam;

        DecodedPacket(boolean isBye, String sessionId, DiscoveredJam jam) {
            this.isBye = isBye;
            this.sessionId = sessionId;
            this.jam = jam;
        }
    }

    public static DecodedPacket decodePacket(byte[] data, int length, String senderIp) {
        if (data == null || length <= MAGIC_PREFIX.length() || length > 4096) {
            return null;
        }
        String text = new String(data, 0, length, StandardCharsets.UTF_8);
        if (!text.startsWith(MAGIC_PREFIX)) {
            return null;
        }
        String json = text.substring(MAGIC_PREFIX.length());
        Map<String, Object> m;
        try {
            m = JamJson.parseObject(json);
        } catch (IllegalArgumentException e) {
            return null;
        }
        if (m == null) {
            return null;
        }
        String op = JamJson.str(m, "op", "");
        String sid = JamJson.str(m, "sid", "");
        if ("bye".equals(op)) {
            return new DecodedPacket(true, sid, null);
        }
        if (!"beacon".equals(op) || sid.isEmpty()) {
            return null;
        }
        int port = JamJson.intVal(m, "port", 0);
        if (port <= 0 || port > 65535) {
            return null;
        }
        String ip = JamJson.str(m, "ip", "");
        if (ip.isEmpty() || "127.0.0.1".equals(ip) || "0.0.0.0".equals(ip)) {
            ip = senderIp != null ? senderIp : "";
        }
        if (ip.isEmpty()) {
            return null;
        }
        DiscoveredJam jam = new DiscoveredJam();
        jam.sessionId = sid;
        jam.sessionCode = JamJson.str(m, "code", "");
        jam.hostName = JamJson.str(m, "host", "TIDAL Jam");
        jam.hostIp = ip;
        jam.port = port;
        jam.joinToken = JamJson.str(m, "tok", "");
        jam.participantCount = Math.max(1, JamJson.intVal(m, "cnt", 1));
        jam.currentTrackTitle = JamJson.str(m, "trk", "");
        jam.currentTrackArtist = JamJson.str(m, "art", "");
        jam.discoveredAtMs = System.currentTimeMillis();
        return new DecodedPacket(false, sid, jam);
    }

    // ---- Host Beacon Broadcaster ----

    private ScheduledExecutorService beaconExec;
    private DatagramSocket beaconSocket;
    private String activeBeaconSessionId;

    // ---- Guest Discovery Listener ----

    private volatile boolean listening;
    private Thread listenThread;
    private MulticastSocket listenSocket;
    private final Map<String, DiscoveredJam> discovered = new ConcurrentHashMap<>();

    public synchronized void startBeaconing(BeaconSupplier supplier) {
        stopBeaconing();
        try {
            beaconSocket = new DatagramSocket();
            beaconSocket.setBroadcast(true);
        } catch (IOException ignored) {
            return;
        }
        beaconExec = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "JamLanBeacon");
            t.setDaemon(true);
            return t;
        });
        beaconExec.scheduleAtFixedRate(() -> {
            DiscoveredJam jam = supplier.getBeacon();
            if (jam == null || jam.port <= 0) {
                return;
            }
            activeBeaconSessionId = jam.sessionId;
            sendPacket(encodeBeaconPacket(jam));
        }, 0, 2500, TimeUnit.MILLISECONDS);
    }

    public synchronized void stopBeaconing() {
        String sid = activeBeaconSessionId;
        activeBeaconSessionId = null;
        if (sid != null && beaconSocket != null && !beaconSocket.isClosed()) {
            sendPacket(encodeByePacket(sid));
        }
        if (beaconExec != null) {
            beaconExec.shutdownNow();
            beaconExec = null;
        }
        if (beaconSocket != null) {
            beaconSocket.close();
            beaconSocket = null;
        }
    }

    private void sendPacket(byte[] bytes) {
        DatagramSocket sock = beaconSocket;
        if (sock == null || sock.isClosed() || bytes == null) {
            return;
        }
        try {
            InetAddress group = InetAddress.getByName(MULTICAST_GROUP);
            sock.send(new DatagramPacket(bytes, bytes.length, group, DISCOVERY_PORT));
        } catch (IOException ignored) {
        }
        try {
            InetAddress bcast = InetAddress.getByName("255.255.255.255");
            sock.send(new DatagramPacket(bytes, bytes.length, bcast, DISCOVERY_PORT));
        } catch (IOException ignored) {
        }
    }

    public synchronized void startListening(DiscoveryListener listener) {
        stopListening();
        discovered.clear();
        listening = true;
        Thread t = new Thread(() -> runListenLoop(listener), "JamLanListen");
        t.setDaemon(true);
        listenThread = t;
        t.start();
    }

    public synchronized void stopListening() {
        listening = false;
        if (listenSocket != null) {
            try {
                listenSocket.close();
            } catch (Exception ignored) {
            }
            listenSocket = null;
        }
        Thread t = listenThread;
        listenThread = null;
        if (t != null) {
            t.interrupt();
        }
    }

    public List<DiscoveredJam> getDiscoveredJams() {
        pruneStale();
        List<DiscoveredJam> list = new ArrayList<>(discovered.values());
        list.sort(Comparator.comparing(j -> j.hostName != null ? j.hostName : ""));
        return list;
    }

    private void runListenLoop(DiscoveryListener listener) {
        MulticastSocket sock = null;
        InetAddress group = null;
        try {
            sock = new MulticastSocket(null);
            sock.setReuseAddress(true);
            sock.bind(new InetSocketAddress(DISCOVERY_PORT));
            sock.setSoTimeout(2000);
            group = InetAddress.getByName(MULTICAST_GROUP);
            try {
                sock.joinGroup(group);
            } catch (IOException ignored) {
                // Broadcast fallback still works on restricted networks
            }
            listenSocket = sock;

            byte[] buf = new byte[4096];
            long lastPrune = 0L;
            while (listening && !sock.isClosed()) {
                try {
                    DatagramPacket pkt = new DatagramPacket(buf, buf.length);
                    sock.receive(pkt);
                    String senderIp = pkt.getAddress() != null ? pkt.getAddress().getHostAddress() : "";
                    DecodedPacket decoded = decodePacket(pkt.getData(), pkt.getLength(), senderIp);
                    boolean changed = false;
                    if (decoded != null) {
                        if (decoded.isBye) {
                            changed = discovered.remove(decoded.sessionId) != null;
                        } else if (decoded.jam != null) {
                            discovered.put(decoded.sessionId, decoded.jam);
                            changed = true;
                        }
                    }
                    long now = System.currentTimeMillis();
                    if (now - lastPrune > 2000L) {
                        lastPrune = now;
                        if (pruneStale()) {
                            changed = true;
                        }
                    }
                    if (changed && listener != null) {
                        listener.onJamsUpdated(getDiscoveredJams());
                    }
                } catch (SocketTimeoutException timeout) {
                    if (pruneStale() && listener != null) {
                        listener.onJamsUpdated(getDiscoveredJams());
                    }
                }
            }
        } catch (IOException ignored) {
        } finally {
            if (sock != null) {
                if (group != null) {
                    try {
                        sock.leaveGroup(group);
                    } catch (IOException ignored) {
                    }
                }
                sock.close();
            }
        }
    }

    private boolean pruneStale() {
        long now = System.currentTimeMillis();
        boolean removed = false;
        for (Map.Entry<String, DiscoveredJam> entry : new ArrayList<>(discovered.entrySet())) {
            if (now - entry.getValue().discoveredAtMs > STALE_MS) {
                discovered.remove(entry.getKey());
                removed = true;
            }
        }
        return removed;
    }
}
