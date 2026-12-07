package biz.kushan.ltkey;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

/**
 * Minimal, dependency-free RFC 7252 CoAP UDP client for local OCF discovery ({@code /oic/d} and
 * {@code /oic/p}) plus an optional Samsung TV local REST probe ({@code :8001/api/v2/}).
 *
 * <p>Android-free so packet encoding/decoding, subnet enumeration, and payload parsing unit-test
 * directly on a plain JDK and behave identically in-process on-device. Android-specific Wi-Fi
 * {@code Network.bindSocket} is injected via {@link SocketBinder}. Never throws into callers.
 */
final class DtCoap {

    static final String OCF_MULTICAST_IPV4 = "224.0.1.187";
    static final int COAP_PORT = 5683;

    private static final int COAP_VERSION = 1;
    private static final int TYPE_CON = 0;
    private static final int TYPE_NON = 1;
    private static final int CODE_GET = 1;                 // 0.01 GET
    private static final int CODE_CONTENT = (2 << 5) | 5;  // 2.05 Content
    private static final int OPT_URI_PATH = 11;

    private static final int MULTICAST_LISTEN_MS = 1200;
    private static final int SWEEP_DRAIN_MS = 800;
    private static final int SWEEP_BATCH_SIZE = 32;
    private static final int UNICAST_TIMEOUT_MS = 600;
    private static final int TV_REST_TIMEOUT_MS = 450;

    private DtCoap() {}

    /** Optional hook to bind sockets to the active Wi-Fi Network on Android. */
    interface SocketBinder {
        void bind(DatagramSocket sock);
        void bind(Socket sock);
    }

    /** Decoded identity metadata from one OCF device responding on the LAN. */
    static final class OcfDeviceInfo {
        final String ip;
        final String di;             // original form from /oic/d (e.g. dashed UUID)
        final String name;           // /oic/d "n"
        final List<String> rt;       // /oic/d "rt" (e.g. ["oic.wk.d", "oic.d.tv"])
        String modelNumber;          // /oic/p "mnmo"
        String firmwareVersion;      // /oic/p "mnfv"
        String vendorId;             // /oic/p "vid"
        String manufacturerName;     // /oic/p "mnmn"
        String platformId;           // /oic/p "pi"
        // Optional Samsung Tizen TV local REST (:8001/api/v2/) fields:
        String tvRestId;             // top-level "id" or device.id
        String tvRestDuid;           // device.duid
        String tvRestWifiMac;        // device.wifiMac
        String tvRestModelName;      // device.modelName
        String tvRestName;           // device.name

        OcfDeviceInfo(String ip, String di, String name, List<String> rt) {
            this.ip = ip;
            this.di = di;
            this.name = name;
            this.rt = rt != null ? rt : Collections.<String>emptyList();
        }

        /** Most specific OCF device type from {@code rt} (first non-{@code oic.wk.d} entry). */
        String deviceType() {
            for (String t : rt) {
                if (t != null && !t.isEmpty() && !"oic.wk.d".equalsIgnoreCase(t)) return t;
            }
            return null;
        }

        boolean isTvCandidate() {
            String dt = deviceType();
            return dt == null || dt.equalsIgnoreCase("oic.d.tv") || dt.toLowerCase().contains("tv");
        }
    }

    /**
     * Discover OCF devices on the LAN whose normalised {@code di} is in {@code candidateNormDis}:
     * <ol>
     *   <li>CoAP NON multicast {@code GET /oic/d} to {@code 224.0.1.187:5683} + unicast to any
     *       {@code hintIps}.</li>
     *   <li>If any candidate {@code di} has not yet responded and {@code localIpv4} is known,
     *       directed unicast subnet sweep across the local /24 (or narrower prefix) so discovery
     *       still succeeds when multicast is blocked/dropped on the Wi-Fi AP.</li>
     *   <li>Unicast {@code GET /oic/p} and (for TVs) {@code :8001/api/v2/} enrichment on matched
     *       responders.</li>
     * </ol>
     * Must ONLY be called from a background thread.
     */
    static List<OcfDeviceInfo> probeLan(Set<String> candidateNormDis,
                                        Collection<String> hintIps,
                                        String localIpv4,
                                        int prefixLength,
                                        SocketBinder binder) {
        if (candidateNormDis == null || candidateNormDis.isEmpty()) {
            return Collections.emptyList();
        }
        Map<String, OcfDeviceInfo> matched = new LinkedHashMap<>();
        Random rng = new Random();
        int msgId = rng.nextInt(0x10000);
        byte[] token = new byte[4];
        rng.nextBytes(token);

        DatagramSocket sock = null;
        try {
            sock = new DatagramSocket();
            if (binder != null) binder.bind(sock);
            sock.setSoTimeout(250);

            // 1. CoAP NON multicast GET /oic/d to 224.0.1.187:5683.
            byte[] mcastReq = buildGetRequest(msgId, token, false, "oic", "d");
            try {
                InetAddress mcastAddr = InetAddress.getByName(OCF_MULTICAST_IPV4);
                sock.send(new DatagramPacket(mcastReq, mcastReq.length, mcastAddr, COAP_PORT));
            } catch (Throwable ignored) {
                // Multicast may fail on some APs/VPNs; hint IPs + subnet sweep below cover it.
            }

            // 2. Unicast CON GET /oic/d to any known hint IPs (e.g. from NearbyDeviceItem).
            if (hintIps != null) {
                for (String hintIp : hintIps) {
                    if (hintIp == null || hintIp.trim().isEmpty()) continue;
                    try {
                        msgId = (msgId + 1) & 0xffff;
                        byte[] uniReq = buildGetRequest(msgId, token, true, "oic", "d");
                        InetAddress uniAddr = InetAddress.getByName(hintIp.trim());
                        sock.send(new DatagramPacket(uniReq, uniReq.length, uniAddr, COAP_PORT));
                    } catch (Throwable ignored) {
                    }
                }
            }

            // 3. Collect multicast + hint replies.
            collectOicDReplies(sock, token, candidateNormDis, matched, MULTICAST_LISTEN_MS);

            // 4. Directed unicast subnet sweep fallback if multicast didn't find all candidates.
            if (matched.size() < candidateNormDis.size() && localIpv4 != null && !localIpv4.isEmpty()) {
                List<String> hosts = subnetHosts(localIpv4, prefixLength);
                if (!hosts.isEmpty()) {
                    sweepSubnet(sock, hosts, token, msgId + 10, candidateNormDis, matched);
                }
            }

            // 5. Enrich each matched responder with unicast GET /oic/p (+ :8001/api/v2/ for TVs).
            for (OcfDeviceInfo info : matched.values()) {
                if (info.ip == null || info.ip.isEmpty()) continue;
                msgId = (msgId + 2) & 0xffff;
                byte[] pPayload = unicastGet(sock, info.ip, msgId, "oic", "p");
                if (pPayload != null) parseOicP(pPayload, info);
                if (info.isTvCandidate()) {
                    String tvJson = fetchSamsungTvRestV2(info.ip, binder);
                    if (tvJson != null) parseTvRestV2(tvJson, info);
                }
            }
        } catch (Throwable ignored) {
            // Never propagate network errors into host app.
        } finally {
            if (sock != null) { try { sock.close(); } catch (Throwable ignored) {} }
        }
        return new ArrayList<>(matched.values());
    }

    /**
     * Send CoAP NON {@code GET /oic/d} unicast to every host in {@code hosts} in paced batches,
     * draining replies between batches and after the sweep, stopping early as soon as all
     * {@code candidateNormDis} have responded.
     */
    private static void sweepSubnet(DatagramSocket sock,
                                    List<String> hosts,
                                    byte[] token,
                                    int startMsgId,
                                    Set<String> candidateNormDis,
                                    Map<String, OcfDeviceInfo> matched) {
        int msgId = startMsgId & 0xffff;
        for (int i = 0; i < hosts.size() && matched.size() < candidateNormDis.size(); i += SWEEP_BATCH_SIZE) {
            int end = Math.min(i + SWEEP_BATCH_SIZE, hosts.size());
            for (int j = i; j < end; j++) {
                try {
                    msgId = (msgId + 1) & 0xffff;
                    byte[] req = buildGetRequest(msgId, token, false, "oic", "d");
                    InetAddress addr = InetAddress.getByName(hosts.get(j));
                    sock.send(new DatagramPacket(req, req.length, addr, COAP_PORT));
                } catch (Throwable ignored) {
                }
            }
            // Brief non-blocking drain between batches to avoid UDP receive buffer overflow.
            collectOicDReplies(sock, token, candidateNormDis, matched, 30);
        }
        if (matched.size() < candidateNormDis.size()) {
            collectOicDReplies(sock, token, candidateNormDis, matched, SWEEP_DRAIN_MS);
        }
    }

    private static void collectOicDReplies(DatagramSocket sock,
                                           byte[] token,
                                           Set<String> candidateNormDis,
                                           Map<String, OcfDeviceInfo> matched,
                                           int windowMs) {
        long deadline = System.currentTimeMillis() + windowMs;
        byte[] buf = new byte[4096];
        while (System.currentTimeMillis() < deadline && matched.size() < candidateNormDis.size()) {
            int remaining = (int) Math.max(15, Math.min(200, deadline - System.currentTimeMillis()));
            try {
                sock.setSoTimeout(remaining);
                DatagramPacket pkt = new DatagramPacket(buf, buf.length);
                sock.receive(pkt);
                byte[] payload = parseResponse(pkt.getData(), pkt.getLength(), token);
                if (payload == null || payload.length == 0) continue;
                String srcIp = pkt.getAddress() != null ? pkt.getAddress().getHostAddress() : null;
                OcfDeviceInfo info = parseOicD(payload, srcIp);
                if (info == null || info.di == null) continue;
                String normDi = DtDeviceMatcher.normUuid(info.di);
                if (normDi != null && candidateNormDis.contains(normDi) && !matched.containsKey(normDi)) {
                    matched.put(normDi, info);
                }
            } catch (SocketTimeoutException te) {
                // loop checks deadline
            } catch (Throwable ignored) {
                break;
            }
        }
    }

    /**
     * Enumerate host IPv4 addresses in the local subnet for directed unicast sweep.
     * Clamps prefixes wider than /24 (e.g. /16, /22) to the phone's own /24 (max 253 peers)
     * to keep the sweep fast and bounded. Excludes network, broadcast, and {@code localIpv4} itself.
     */
    static List<String> subnetHosts(String localIpv4, int prefixLength) {
        int ip = parseIpv4(localIpv4);
        if (ip == 0) return Collections.emptyList();
        int effPrefix = (prefixLength >= 24 && prefixLength <= 30) ? prefixLength : 24;
        int mask = (effPrefix == 0) ? 0 : (0xffffffff << (32 - effPrefix));
        int network = ip & mask;
        int broadcast = network | ~mask;
        List<String> out = new ArrayList<>(Math.max(0, broadcast - network - 1));
        for (int addr = network + 1; addr < broadcast; addr++) {
            if (addr == ip) continue;
            out.add(((addr >>> 24) & 0xff) + "." + ((addr >>> 16) & 0xff)
                    + "." + ((addr >>> 8) & 0xff) + "." + (addr & 0xff));
        }
        return out;
    }

    private static int parseIpv4(String s) {
        if (s == null) return 0;
        String[] parts = s.trim().split("\\.");
        if (parts.length != 4) return 0;
        int res = 0;
        for (String p : parts) {
            try {
                int v = Integer.parseInt(p);
                if (v < 0 || v > 255) return 0;
                res = (res << 8) | v;
            } catch (NumberFormatException e) {
                return 0;
            }
        }
        return res;
    }

    /** Send a single unicast CoAP CON GET and return the 2.05 payload, or null on timeout/error. */
    private static byte[] unicastGet(DatagramSocket sock, String ip, int msgId, String... path) {
        try {
            byte[] tok = new byte[]{ (byte) (msgId >> 8), (byte) msgId, 0x50, 0x70 };
            byte[] req = buildGetRequest(msgId, tok, true, path);
            InetAddress addr = InetAddress.getByName(ip);
            sock.send(new DatagramPacket(req, req.length, addr, COAP_PORT));

            long deadline = System.currentTimeMillis() + UNICAST_TIMEOUT_MS;
            byte[] buf = new byte[4096];
            while (System.currentTimeMillis() < deadline) {
                int rem = (int) Math.max(50, deadline - System.currentTimeMillis());
                sock.setSoTimeout(rem);
                DatagramPacket pkt = new DatagramPacket(buf, buf.length);
                try {
                    sock.receive(pkt);
                } catch (SocketTimeoutException te) {
                    return null;
                }
                byte[] payload = parseResponse(pkt.getData(), pkt.getLength(), tok);
                if (payload != null) return payload;
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    /**
     * Raw TCP HTTP/1.1 GET {@code /api/v2/} to Samsung Tizen TV port 8001. Using a raw Socket
     * avoids Android's cleartext {@code NetworkSecurityPolicy} restrictions on {@code HttpURLConnection}.
     */
    private static String fetchSamsungTvRestV2(String ip, SocketBinder binder) {
        Socket s = null;
        try {
            s = new Socket();
            if (binder != null) binder.bind(s);
            s.connect(new InetSocketAddress(ip, 8001), TV_REST_TIMEOUT_MS);
            s.setSoTimeout(TV_REST_TIMEOUT_MS);
            OutputStream out = s.getOutputStream();
            String req = "GET /api/v2/ HTTP/1.1\r\nHost: " + ip + ":8001\r\nConnection: close\r\n\r\n";
            out.write(req.getBytes(StandardCharsets.US_ASCII));
            out.flush();

            InputStream in = s.getInputStream();
            ByteArrayOutputStream bo = new ByteArrayOutputStream();
            byte[] buf = new byte[2048];
            int n;
            while ((n = in.read(buf)) > 0 && bo.size() < 32768) {
                bo.write(buf, 0, n);
            }
            String resp = new String(bo.toByteArray(), StandardCharsets.UTF_8);
            int sep = resp.indexOf("\r\n\r\n");
            if (sep < 0) return null;
            String header = resp.substring(0, sep);
            if (!header.startsWith("HTTP/1.1 200") && !header.startsWith("HTTP/1.0 200")) return null;
            return resp.substring(sep + 4).trim();
        } catch (Throwable ignored) {
            return null;
        } finally {
            if (s != null) { try { s.close(); } catch (Throwable ignored) {} }
        }
    }

    // ---- Pure RFC 7252 CoAP codec (unit-tested on plain JDK) ----

    /** Build a CoAP GET request packet for the given Uri-Path segments (e.g. {@code "oic", "d"}). */
    static byte[] buildGetRequest(int messageId, byte[] token, boolean confirmable, String... pathSegments) {
        int tkl = token == null ? 0 : Math.min(token.length, 8);
        ByteArrayOutputStream out = new ByteArrayOutputStream(32);
        int type = confirmable ? TYPE_CON : TYPE_NON;
        out.write((COAP_VERSION << 6) | (type << 4) | tkl);
        out.write(CODE_GET);
        out.write((messageId >> 8) & 0xff);
        out.write(messageId & 0xff);
        if (tkl > 0) out.write(token, 0, tkl);

        int prevOpt = 0;
        if (pathSegments != null) {
            for (String seg : pathSegments) {
                if (seg == null || seg.isEmpty()) continue;
                byte[] val = seg.getBytes(StandardCharsets.UTF_8);
                writeOption(out, OPT_URI_PATH - prevOpt, val);
                prevOpt = OPT_URI_PATH;
            }
        }
        return out.toByteArray();
    }

    private static void writeOption(ByteArrayOutputStream out, int delta, byte[] value) {
        int len = value.length;
        int dNib = delta < 13 ? delta : (delta < 269 ? 13 : 14);
        int lNib = len < 13 ? len : (len < 269 ? 13 : 14);
        out.write((dNib << 4) | lNib);
        if (dNib == 13) out.write(delta - 13);
        else if (dNib == 14) { int d = delta - 269; out.write((d >> 8) & 0xff); out.write(d & 0xff); }
        if (lNib == 13) out.write(len - 13);
        else if (lNib == 14) { int l = len - 269; out.write((l >> 8) & 0xff); out.write(l & 0xff); }
        out.write(value, 0, len);
    }

    /**
     * Parse a CoAP 2.05 Content response matching {@code expectedToken} (if non-null) and return
     * its raw payload bytes, or null if not a matching 2.05 response.
     */
    static byte[] parseResponse(byte[] pkt, int len, byte[] expectedToken) {
        if (pkt == null || len < 4) return null;
        int b0 = pkt[0] & 0xff;
        if ((b0 >> 6) != COAP_VERSION) return null;
        int tkl = b0 & 0x0f;
        if (tkl > 8 || 4 + tkl > len) return null;
        int code = pkt[1] & 0xff;
        if (code != CODE_CONTENT) return null;

        if (expectedToken != null) {
            if (tkl != expectedToken.length) return null;
            for (int i = 0; i < tkl; i++) {
                if (pkt[4 + i] != expectedToken[i]) return null;
            }
        }

        int p = 4 + tkl;
        while (p < len) {
            int hdr = pkt[p++] & 0xff;
            if (hdr == 0xff) {
                int payloadLen = len - p;
                if (payloadLen <= 0) return null;
                byte[] out = new byte[payloadLen];
                System.arraycopy(pkt, p, out, 0, payloadLen);
                return out;
            }
            int dNib = (hdr >> 4) & 0x0f;
            int lNib = hdr & 0x0f;
            if (dNib == 15 || lNib == 15) return null; // malformed
            if (dNib == 13) p += 1;
            else if (dNib == 14) p += 2;
            int optLen = lNib;
            if (lNib == 13) {
                if (p >= len) return null;
                optLen = (pkt[p++] & 0xff) + 13;
            } else if (lNib == 14) {
                if (p + 1 >= len) return null;
                optLen = (((pkt[p] & 0xff) << 8) | (pkt[p + 1] & 0xff)) + 269;
                p += 2;
            }
            p += optLen;
        }
        return null;
    }

    // ---- OCF CBOR & Samsung TV REST parsers (unit-tested on plain JDK) ----

    @SuppressWarnings("unchecked")
    static OcfDeviceInfo parseOicD(byte[] cbor, String srcIp) {
        try {
            Object root = DtCbor.decode(cbor);
            if (!(root instanceof Map)) return null;
            Map<Object, Object> map = (Map<Object, Object>) root;
            String di = asString(map.get("di"));
            if (di == null || di.isEmpty()) return null;
            String n = asString(map.get("n"));
            List<String> rt = new ArrayList<>();
            Object rtObj = map.get("rt");
            if (rtObj instanceof List) {
                for (Object item : (List<?>) rtObj) {
                    String s = asString(item);
                    if (s != null && !s.isEmpty()) rt.add(s);
                }
            } else if (rtObj instanceof String) {
                rt.add((String) rtObj);
            }
            return new OcfDeviceInfo(srcIp, di, n, rt);
        } catch (Throwable t) {
            return null;
        }
    }

    @SuppressWarnings("unchecked")
    static void parseOicP(byte[] cbor, OcfDeviceInfo out) {
        try {
            Object root = DtCbor.decode(cbor);
            if (!(root instanceof Map)) return;
            Map<Object, Object> map = (Map<Object, Object>) root;
            out.modelNumber = nonEmpty(asString(map.get("mnmo")));
            out.firmwareVersion = nonEmpty(asString(map.get("mnfv")));
            out.vendorId = nonEmpty(asString(map.get("vid")));
            out.manufacturerName = nonEmpty(asString(map.get("mnmn")));
            out.platformId = nonEmpty(asString(map.get("pi")));
        } catch (Throwable ignored) {
        }
    }

    /** Extract Samsung Tizen TV {@code /api/v2/} JSON fields without requiring {@code org.json}. */
    static void parseTvRestV2(String json, OcfDeviceInfo out) {
        if (json == null || json.isEmpty() || out == null) return;
        out.tvRestId = nonEmpty(jsonString(json, "id"));
        out.tvRestDuid = nonEmpty(jsonString(json, "duid"));
        out.tvRestWifiMac = nonEmpty(jsonString(json, "wifiMac"));
        out.tvRestModelName = nonEmpty(jsonString(json, "modelName"));
        out.tvRestName = nonEmpty(jsonString(json, "name"));
    }

    /**
     * Minimal, safe JSON string-value extractor for flat/nested objects. Finds {@code "key":"val"}
     * and unescapes standard JSON escapes. Avoids pulling in {@code org.json} so this stays
     * plain-JDK testable.
     */
    static String jsonString(String json, String key) {
        if (json == null || key == null) return null;
        String needle = "\"" + key + "\"";
        int from = 0;
        while (true) {
            int idx = json.indexOf(needle, from);
            if (idx < 0) return null;
            int p = idx + needle.length();
            while (p < json.length() && Character.isWhitespace(json.charAt(p))) p++;
            if (p >= json.length() || json.charAt(p) != ':') { from = idx + 1; continue; }
            p++;
            while (p < json.length() && Character.isWhitespace(json.charAt(p))) p++;
            if (p >= json.length()) return null;
            if (json.charAt(p) != '"') { from = p; continue; }
            p++;
            StringBuilder sb = new StringBuilder();
            while (p < json.length()) {
                char c = json.charAt(p++);
                if (c == '"') return sb.toString();
                if (c == '\\' && p < json.length()) {
                    char e = json.charAt(p++);
                    switch (e) {
                        case '"': case '\\': case '/': sb.append(e); break;
                        case 'b': sb.append('\b'); break;
                        case 'f': sb.append('\f'); break;
                        case 'n': sb.append('\n'); break;
                        case 'r': sb.append('\r'); break;
                        case 't': sb.append('\t'); break;
                        case 'u':
                            if (p + 4 <= json.length()) {
                                try {
                                    sb.append((char) Integer.parseInt(json.substring(p, p + 4), 16));
                                    p += 4;
                                } catch (NumberFormatException ignored) {}
                            }
                            break;
                        default: sb.append(e); break;
                    }
                } else {
                    sb.append(c);
                }
            }
            return null;
        }
    }

    private static String asString(Object o) { return (o instanceof String) ? (String) o : null; }

    private static String nonEmpty(String s) {
        if (s == null) return null;
        String t = s.trim();
        return t.isEmpty() ? null : t;
    }
}
