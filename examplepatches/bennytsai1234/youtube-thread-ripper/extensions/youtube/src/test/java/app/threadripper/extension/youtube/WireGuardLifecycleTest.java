package app.threadripper.extension.youtube;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.nio.channels.DatagramChannel;
import org.junit.Test;
import static org.junit.Assert.*;

public class WireGuardLifecycleTest {
    @Test public void failedSocketOpenCanBeStoppedTwice() {
        byte[] peerKey = new byte[32];
        peerKey[0] = 9;
        WireGuard client = new WireGuard(new byte[32], peerKey,
                new InetSocketAddress(2408), null, peer -> { throw new IOException("offline"); });
        assertThrows(IOException.class, client::start);
        assertEquals(0, client.connectedPort());
        client.stop();
        client.stop();
        assertEquals(0, client.connectedPort());
        assertFalse(client.connected());
    }

    @Test public void silentPeerGetsOnlyOneEarlyPortChange() throws Exception {
        try (DatagramSocket peer = new DatagramSocket(0, InetAddress.getLoopbackAddress())) {
            peer.setSoTimeout(3000);
            byte[] key = new byte[32];
            key[0] = 9;
            WireGuard.Tun idle = new WireGuard.Tun() {
                public int read(byte[] buf) {
                    java.util.concurrent.locks.LockSupport.parkNanos(50_000_000);
                    return 0;
                }
                public void write(byte[] buf, int off, int len) {}
            };
            WireGuard client = new WireGuard(new byte[32], key,
                    (InetSocketAddress) peer.getLocalSocketAddress(), idle,
                    address -> DatagramChannel.open().connect(address));
            try {
                client.start();
                DatagramPacket packet = new DatagramPacket(new byte[256], 256);
                peer.receive(packet);
                int first = packet.getPort();
                peer.receive(packet);
                assertNotEquals(first, packet.getPort());
                assertFalse(client.awaitSession(30));
                assertEquals(0, client.connectedPort());
                peer.setSoTimeout(1800);
                assertThrows(java.net.SocketTimeoutException.class, () -> peer.receive(packet));
            } finally {
                client.stop();
            }
        }
    }
}
