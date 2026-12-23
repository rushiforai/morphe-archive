package app.threadripper.extension.youtube;

import java.net.InetAddress;
import java.util.ArrayList;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;

public class StrayFlowsTest {
    private static final String TUNNEL = "172.16.0.2";
    private final List<byte[]> answers = new ArrayList<>();

    private boolean handle(byte[] packet) {
        return new StrayFlows(TUNNEL).handle(packet, packet.length,
                (buf, off, len) -> answers.add(java.util.Arrays.copyOfRange(buf, off, off + len)));
    }

    private static byte[] packet(String from, String to, int protocol, int payload) throws Exception {
        byte[] src = InetAddress.getByName(from).getAddress(), dst = InetAddress.getByName(to).getAddress();
        boolean v4 = src.length == 4;
        int ip = v4 ? 20 : 40;
        byte[] p = new byte[ip + payload];
        p[0] = (byte) (v4 ? 0x45 : 0x60);
        p[v4 ? 3 : 5] = (byte) (v4 ? p.length : payload);
        p[v4 ? 9 : 6] = (byte) protocol;
        System.arraycopy(src, 0, p, v4 ? 12 : 8, src.length);
        System.arraycopy(dst, 0, p, v4 ? 16 : 24, dst.length);
        p[ip + 1] = 9; // source port
        p[ip + 2] = 1; // destination port 443
        p[ip + 3] = (byte) 0xbb;
        return p;
    }

    private static byte[] syn(String from, String to) throws Exception {
        byte[] p = packet(from, to, 6, 20);
        p[p.length - 8] = 0x50;
        p[p.length - 7] = 2;
        return p;
    }

    @Test public void ipv4FromTheTunnelIsForwarded() throws Exception {
        assertFalse(handle(syn(TUNNEL, "142.250.1.1")));
        assertTrue(answers.isEmpty());
    }

    @Test public void ipv6ConnectionsAreRefusedAtOnce() throws Exception {
        for (String source : new String[]{"fd74:7212::2", "2402:7500::1"}) {
            answers.clear();
            assertTrue(handle(syn(source, "2404:6800::5")));
            byte[] reset = answers.get(0);
            assertEquals(0x14, reset[53]); // RST, ACK
            assertArrayEquals(InetAddress.getByName(source).getAddress(), java.util.Arrays.copyOfRange(reset, 24, 40));
        }
    }

    @Test public void ipv6QuicGetsPortUnreachable() throws Exception {
        assertTrue(handle(packet("fd74:7212::2", "2404:6800::5", 17, 24)));
        assertEquals(58, answers.get(0)[6]);
        assertEquals(1, answers.get(0)[40]);
        assertEquals(4, answers.get(0)[41]);
    }

    @Test public void connectionsFromTheOldIpv4AddressAreReset() throws Exception {
        assertTrue(handle(syn("10.2.43.40", "142.250.1.1")));
        assertEquals(1, answers.size());
    }
}
