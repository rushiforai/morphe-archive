package app.threadripper.extension.youtube;

import java.io.File;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.channels.DatagramChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.Base64;
import java.util.Random;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

/**
 * Opens WARP connections one after another on the phone, outside YouTube and without the VPN, and
 * asks YouTube through each. Run by run.sh. Arguments: device file, connections, timeout ms, address
 * families in the order to ask.
 */
public final class WarpSurvey {
    private static final String HOST = "youtubei.googleapis.com";

    public static void main(String[] args) throws Exception {
        File file = new File(args[0]);
        WarpAccount a;
        if (file.exists()) {
            String[] f = new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8).trim().split("\n");
            a = new WarpAccount(Base64.getDecoder().decode(f[0]), Base64.getDecoder().decode(f[1]), f[2],
                    Integer.parseInt(f[3]), f[4], f[5]);
        } else {
            a = WarpAccount.register();
            Files.write(file.toPath(), String.join("\n", Base64.getEncoder().encodeToString(a.privateKey),
                    Base64.getEncoder().encodeToString(a.peerPublicKey), a.endpointHost, "" + a.endpointPort, a.v4,
                    a.v6).getBytes(StandardCharsets.UTF_8));
        }
        long timeout = Long.parseLong(args[2]);
        byte[] v4 = null, v6 = null;
        for (InetAddress i : InetAddress.getAllByName(HOST)) {
            if (i instanceof Inet4Address) v4 = v4 == null ? i.getAddress() : v4;
            else v6 = v6 == null ? i.getAddress() : v6;
        }
        String body = "{\"context\":{\"client\":{\"clientName\":\"VISIONOS\",\"clientVersion\":\"1.02\","
                + "\"deviceMake\":\"Apple\",\"deviceModel\":\"RealityDevice14,1\",\"osName\":\"visionOS\","
                + "\"osVersion\":\"26.6.1\",\"hl\":\"zh\",\"gl\":\"TW\"}},\"contentCheckOk\":true,\"racyCheckOk\":true,"
                + "\"videoId\":\"jNQXAC9IVRw\"}";
        byte[] player = ("POST /youtubei/v1/player?fields=playabilityStatus HTTP/1.1\r\nHost: " + HOST
                + "\r\nUser-Agent: com.google.visionosyoutube/1.02 (RealityDevice14,1; U; CPU visionOS 26_6_1 like Mac OS X; en_US)"
                + "\r\nX-YouTube-Client-Name: 101\r\nX-YouTube-Client-Version: 1.02\r\nContent-Type: application/json"
                + "\r\nContent-Length: " + body.length() + "\r\nConnection: close\r\n\r\n" + body)
                .getBytes(StandardCharsets.US_ASCII);
        byte[] simple = ("GET /generate_204 HTTP/1.1\r\nHost: " + HOST + "\r\nConnection: close\r\n\r\n")
                .getBytes(StandardCharsets.US_ASCII);
        InetSocketAddress peer = new InetSocketAddress(InetAddress.getByName(a.endpointHost), a.endpointPort);
        Tunnel tunnel = new Tunnel();
        for (int n = 1; n <= Integer.parseInt(args[1]); n++) {
            WireGuard w = new WireGuard(a.privateKey, a.peerPublicKey, peer, tunnel, p -> DatagramChannel.open().connect(p));
            try {
                w.start();
                StringBuilder line = new StringBuilder("connection " + n);
                if (!w.verifyPath(InetAddress.getByName(a.v4).getAddress())) {
                    line.append(" no path");
                } else {
                    line.append(" port ").append(w.connectedPort());
                    byte[] own4 = InetAddress.getByName(a.v4).getAddress(), own6 = InetAddress.getByName(a.v6).getAddress();
                    for (String family : args[3].split(",")) {
                        byte[] own = family.equals("v4") ? own4 : own6, server = family.equals("v4") ? v4 : v6;
                        if (server == null) continue;
                        line.append(" | ").append(family).append(" player ").append(ask(tunnel, own, server, player, timeout))
                                .append(" 204 ").append(ask(tunnel, own, server, simple, timeout));
                    }
                }
                System.out.println(line);
            } finally {
                w.stop();
            }
        }
        System.exit(0);
    }

    /** Stands in for the VPN interface: carries the packets of the request being made. */
    private static final class Tunnel implements WireGuard.Tun {
        private final BlockingQueue<byte[]> outgoing = new LinkedBlockingQueue<>();
        private volatile TunnelHttps client;

        @Override
        public int read(byte[] buf) {
            try {
                byte[] p = outgoing.poll(200, TimeUnit.MILLISECONDS);
                if (p == null) return 0;
                System.arraycopy(p, 0, buf, 0, p.length);
                return p.length;
            } catch (InterruptedException stopped) {
                return 0;
            }
        }

        @Override
        public void write(byte[] buf, int off, int len) {
            TunnelHttps c = client;
            if (c != null) c.receive(Arrays.copyOfRange(buf, off, off + len), len);
        }
    }

    private static String ask(Tunnel tunnel, byte[] own, byte[] server, byte[] request, long timeout) {
        long start = System.nanoTime();
        String result;
        try {
            tunnel.client = new TunnelHttps(p -> tunnel.outgoing.add(p), own, server, new Random());
            result = "" + tunnel.client.request(HOST, request, timeout);
        } catch (Exception ex) {
            result = ex.getClass().getSimpleName() + "(" + ex.getMessage() + ")";
        }
        return result + " " + (System.nanoTime() - start) / 1_000_000 + "ms";
    }
}
