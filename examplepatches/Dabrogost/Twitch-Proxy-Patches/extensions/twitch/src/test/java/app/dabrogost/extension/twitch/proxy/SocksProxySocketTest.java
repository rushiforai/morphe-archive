package app.dabrogost.extension.twitch.proxy;

import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

public class SocksProxySocketTest {

    @Test
    public void parsesIpv4AndIpv6LiteralsWithoutDns() {
        assertArrayEquals(new byte[]{127, 0, 0, 1}, SocksProxySocket.parseIpv4Literal("127.0.0.1"));
        assertArrayEquals(new byte[]{(byte) 203, 0, 113, 10}, SocksProxySocket.parseIpv4Literal("203.0.113.10"));
        assertNull(SocksProxySocket.parseIpv4Literal("01.2.3.4"));
        assertNull(SocksProxySocket.parseIpv4Literal("256.0.0.1"));
        assertNull(SocksProxySocket.parseIpv4Literal("usher.ttvnw.net"));

        byte[] loopback6 = SocksProxySocket.parseIpv6Literal("::1");
        assertNotNull(loopback6);
        assertEquals(16, loopback6.length);
        assertEquals(1, loopback6[15]);

        byte[] doc6 = SocksProxySocket.parseIpv6Literal("[2001:db8::1]");
        assertNotNull(doc6);
        assertEquals(0x20, doc6[0]);
        assertEquals(0x01, doc6[1]);
        assertEquals(0x0d, doc6[2]);
        assertEquals((byte) 0xb8, doc6[3]);
        assertEquals(1, doc6[15]);

        byte[] mapped = SocksProxySocket.parseIpv6Literal("::ffff:192.0.2.1");
        assertNotNull(mapped);
        assertEquals((byte) 0xff, mapped[10]);
        assertEquals((byte) 0xff, mapped[11]);
        assertEquals((byte) 192, mapped[12]);
        assertEquals(1, mapped[15]);

        assertNull(SocksProxySocket.parseIpv6Literal("dead:beef"));
        assertNull(SocksProxySocket.parseIpv6Literal("1:2:3:4:5:6:7::8"));
        assertNull(SocksProxySocket.parseIpv6Literal(":::1"));
        assertNull(SocksProxySocket.parseIpv6Literal("2001:db8:::1"));
        assertNull(SocksProxySocket.parseIpv6Literal("usher.ttvnw.net"));
    }

    @Test
    public void socks5hRemoteDnsAndUserPassAuthEchoesPayloadCleanly() throws Exception {
        AtomicReference<String> seenUser = new AtomicReference<>();
        AtomicReference<String> seenPass = new AtomicReference<>();
        AtomicReference<String> seenDomain = new AtomicReference<>();
        AtomicInteger seenAtyp = new AtomicInteger(-1);
        AtomicInteger seenPort = new AtomicInteger(-1);

        try (ServerSocket server = new ServerSocket(0, 5, InetAddress.getLoopbackAddress())) {
            Thread t = new Thread(() -> {
                try (Socket client = server.accept()) {
                    DataInputStream in = new DataInputStream(client.getInputStream());
                    OutputStream out = client.getOutputStream();

                    // Greeting
                    assertEquals(0x05, in.readUnsignedByte());
                    int nMethods = in.readUnsignedByte();
                    byte[] methods = new byte[nMethods];
                    in.readFully(methods);
                    // Select USERNAME/PASSWORD (0x02)
                    out.write(new byte[]{0x05, 0x02});
                    out.flush();

                    // RFC 1929 auth
                    assertEquals(0x01, in.readUnsignedByte());
                    int uLen = in.readUnsignedByte();
                    byte[] uBytes = new byte[uLen];
                    in.readFully(uBytes);
                    int pLen = in.readUnsignedByte();
                    byte[] pBytes = new byte[pLen];
                    in.readFully(pBytes);
                    seenUser.set(new String(uBytes, StandardCharsets.UTF_8));
                    seenPass.set(new String(pBytes, StandardCharsets.UTF_8));
                    out.write(new byte[]{0x01, 0x00});
                    out.flush();

                    // CONNECT request
                    assertEquals(0x05, in.readUnsignedByte());
                    assertEquals(0x01, in.readUnsignedByte());
                    assertEquals(0x00, in.readUnsignedByte());
                    int atyp = in.readUnsignedByte();
                    seenAtyp.set(atyp);
                    assertEquals(0x03, atyp);
                    int dLen = in.readUnsignedByte();
                    byte[] dBytes = new byte[dLen];
                    in.readFully(dBytes);
                    seenDomain.set(new String(dBytes, StandardCharsets.UTF_8));
                    seenPort.set(in.readUnsignedShort());

                    // Reply with ATYP=0x03 (domain BND.ADDR) + immediate application payload!
                    ByteArrayOutputStream reply = new ByteArrayOutputStream();
                    reply.write(new byte[]{0x05, 0x00, 0x00, 0x03, 0x04, 'b', 'i', 'n', 'd', 0x1F, (byte) 0x90});
                    reply.write("HELLO_FROM_TARGET".getBytes(StandardCharsets.US_ASCII));
                    out.write(reply.toByteArray());
                    out.flush();

                    // Read client payload
                    byte[] ping = new byte[4];
                    in.readFully(ping);
                    out.write(ping);
                    out.flush();
                } catch (Throwable ignored) {
                }
            });
            t.setDaemon(true);
            t.start();

            String url = ProxyConfig.buildProxyUrl(
                    ProxyConfig.ProxyProtocol.SOCKS5H,
                    "127.0.0.1",
                    String.valueOf(server.getLocalPort()),
                    "alice€",
                    "s3crët!"
            );
            ProxyConfig.ParsedProxy cfg = ProxyConfig.parseProxyUrl(url);
            try (SocksProxySocket socks = new SocksProxySocket(cfg)) {
                socks.setSoTimeout(3000);
                socks.connect(InetSocketAddress.createUnresolved("usher.ttvnw.net", 443), 3000);
                Socket raw = socks.unwrapConnectedSocket();

                // Verify exact byte-0 alignment after BND.ADDR draining (no over-read)
                byte[] greeting = new byte["HELLO_FROM_TARGET".length()];
                new DataInputStream(raw.getInputStream()).readFully(greeting);
                assertEquals("HELLO_FROM_TARGET", new String(greeting, StandardCharsets.US_ASCII));

                raw.getOutputStream().write("PING".getBytes(StandardCharsets.US_ASCII));
                raw.getOutputStream().flush();
                byte[] pong = new byte[4];
                new DataInputStream(raw.getInputStream()).readFully(pong);
                assertEquals("PING", new String(pong, StandardCharsets.US_ASCII));
            }
            t.join(3000);
        }

        assertEquals("alice€", seenUser.get());
        assertEquals("s3crët!", seenPass.get());
        assertEquals(0x03, seenAtyp.get());
        assertEquals("usher.ttvnw.net", seenDomain.get());
        assertEquals(443, seenPort.get());
    }

    @Test
    public void socks5RejectsBadPasswordAndFallsBackOnlyForSocks5NotSocks5h() throws Exception {
        // 1. Bad password returns clear IOException
        try (ServerSocket server = new ServerSocket(0, 5, InetAddress.getLoopbackAddress())) {
            Thread t = new Thread(() -> {
                try (Socket c = server.accept()) {
                    DataInputStream in = new DataInputStream(c.getInputStream());
                    OutputStream out = c.getOutputStream();
                    in.readUnsignedByte();
                    byte[] m = new byte[in.readUnsignedByte()];
                    in.readFully(m);
                    out.write(new byte[]{0x05, 0x02});
                    out.flush();
                    in.readUnsignedByte();
                    in.skipBytes(in.readUnsignedByte());
                    in.skipBytes(in.readUnsignedByte());
                    out.write(new byte[]{0x01, 0x01}); // auth failure
                    out.flush();
                } catch (Throwable ignored) {
                }
            });
            t.setDaemon(true);
            t.start();

            ProxyConfig.ParsedProxy cfg = ProxyConfig.parseProxyUrl(
                    "socks5://u:wrong@127.0.0.1:" + server.getLocalPort());
            try (SocksProxySocket s = new SocksProxySocket(cfg)) {
                s.connect(InetSocketAddress.createUnresolved("usher.ttvnw.net", 443), 2000);
                fail("Expected IOException for failed SOCKS5 auth");
            } catch (IOException expected) {
                assertTrue(expected.getMessage().contains("authentication failed"));
            }
            t.join(2000);
        }

        // 2. REP=0x08 fallback: socks5:// retries with local DNS; socks5h:// fails without local DNS
        AtomicInteger socks5Attempts = new AtomicInteger(0);
        try (ServerSocket server = new ServerSocket(0, 5, InetAddress.getLoopbackAddress())) {
            Thread t = new Thread(() -> {
                for (int attempt = 0; attempt < 2; attempt++) {
                    try (Socket c = server.accept()) {
                        socks5Attempts.incrementAndGet();
                        DataInputStream in = new DataInputStream(c.getInputStream());
                        OutputStream out = c.getOutputStream();
                        in.readUnsignedByte();
                        byte[] m = new byte[in.readUnsignedByte()];
                        in.readFully(m);
                        out.write(new byte[]{0x05, 0x00});
                        out.flush();

                        in.readUnsignedByte();
                        in.readUnsignedByte();
                        in.readUnsignedByte();
                        int atyp = in.readUnsignedByte();
                        if (atyp == 0x03) {
                            in.skipBytes(in.readUnsignedByte() + 2);
                            out.write(new byte[]{0x05, 0x08, 0x00, 0x01, 0, 0, 0, 0, 0, 0});
                            out.flush();
                        } else if (atyp == 0x01) {
                            in.skipBytes(6);
                            out.write(new byte[]{0x05, 0x00, 0x00, 0x01, 127, 0, 0, 1, 0, 80});
                            out.write('!');
                            out.flush();
                        } else if (atyp == 0x04) {
                            in.skipBytes(18);
                            out.write(new byte[]{0x05, 0x00, 0x00, 0x04, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 0, 80});
                            out.write('!');
                            out.flush();
                        }
                    } catch (Throwable ignored) {
                    }
                }
            });
            t.setDaemon(true);
            t.start();

            ProxyConfig.ParsedProxy socks5Cfg = ProxyConfig.parseProxyUrl(
                    "socks5://127.0.0.1:" + server.getLocalPort());
            try (SocksProxySocket s = new SocksProxySocket(socks5Cfg)) {
                s.connect(InetSocketAddress.createUnresolved("localhost", 443), 2000);
                assertEquals('!', s.unwrapConnectedSocket().getInputStream().read());
            }
            t.join(2000);
        }
        assertEquals(2, socks5Attempts.get());

        // Now confirm socks5h:// does NOT retry locally on REP=0x08
        AtomicInteger socks5hAttempts = new AtomicInteger(0);
        try (ServerSocket server = new ServerSocket(0, 5, InetAddress.getLoopbackAddress())) {
            Thread t = new Thread(() -> {
                try (Socket c = server.accept()) {
                    socks5hAttempts.incrementAndGet();
                    DataInputStream in = new DataInputStream(c.getInputStream());
                    OutputStream out = c.getOutputStream();
                    in.readUnsignedByte();
                    byte[] m = new byte[in.readUnsignedByte()];
                    in.readFully(m);
                    out.write(new byte[]{0x05, 0x00});
                    out.flush();
                    in.readUnsignedByte();
                    in.readUnsignedByte();
                    in.readUnsignedByte();
                    int atyp = in.readUnsignedByte();
                    assertEquals(0x03, atyp);
                    in.skipBytes(in.readUnsignedByte() + 2);
                    out.write(new byte[]{0x05, 0x08, 0x00, 0x01, 0, 0, 0, 0, 0, 0});
                    out.flush();
                } catch (Throwable ignored) {
                }
            });
            t.setDaemon(true);
            t.start();

            ProxyConfig.ParsedProxy socks5hCfg = ProxyConfig.parseProxyUrl(
                    "socks5h://127.0.0.1:" + server.getLocalPort());
            try (SocksProxySocket s = new SocksProxySocket(socks5hCfg)) {
                s.connect(InetSocketAddress.createUnresolved("localhost", 443), 2000);
                fail("Expected socks5h:// to fail rather than leak local DNS");
            } catch (IOException expected) {
                assertTrue(expected.getMessage().contains("0x08"));
            }
            t.join(2000);
        }
        assertEquals(1, socks5hAttempts.get());
    }

    @Test
    public void socks4aSendsRemoteDomainAndUserId() throws Exception {
        AtomicReference<String> seenUser = new AtomicReference<>();
        AtomicReference<String> seenDomain = new AtomicReference<>();
        AtomicInteger seenPort = new AtomicInteger(-1);

        try (ServerSocket server = new ServerSocket(0, 5, InetAddress.getLoopbackAddress())) {
            Thread t = new Thread(() -> {
                try (Socket c = server.accept()) {
                    DataInputStream in = new DataInputStream(c.getInputStream());
                    OutputStream out = c.getOutputStream();
                    assertEquals(0x04, in.readUnsignedByte());
                    assertEquals(0x01, in.readUnsignedByte());
                    seenPort.set(in.readUnsignedShort());
                    byte[] ip = new byte[4];
                    in.readFully(ip);
                    assertArrayEquals(new byte[]{0, 0, 0, 1}, ip);
                    seenUser.set(readNulString(in));
                    seenDomain.set(readNulString(in));
                    out.write(new byte[]{0x00, 0x5A, 0x00, 0x50, 127, 0, 0, 1});
                    out.write("OK4A".getBytes(StandardCharsets.US_ASCII));
                    out.flush();
                } catch (Throwable ignored) {
                }
            });
            t.setDaemon(true);
            t.start();

            ProxyConfig.ParsedProxy cfg = ProxyConfig.parseProxyUrl(
                    "socks4a://alice@127.0.0.1:" + server.getLocalPort());
            try (SocksProxySocket s = new SocksProxySocket(cfg)) {
                s.connect(InetSocketAddress.createUnresolved("gql.twitch.tv", 443), 2000);
                byte[] resp = new byte[4];
                new DataInputStream(s.unwrapConnectedSocket().getInputStream()).readFully(resp);
                assertEquals("OK4A", new String(resp, StandardCharsets.US_ASCII));
            }
            t.join(2000);
        }

        assertEquals("alice", seenUser.get());
        assertEquals("gql.twitch.tv", seenDomain.get());
        assertEquals(443, seenPort.get());
    }

    @Test
    public void closingMidHandshakeCancelsCleanly() throws Exception {
        CountDownLatch accepted = new CountDownLatch(1);
        try (ServerSocket server = new ServerSocket(0, 5, InetAddress.getLoopbackAddress())) {
            Thread stallServer = new Thread(() -> {
                try (Socket c = server.accept()) {
                    accepted.countDown();
                    // Hold socket open without replying
                    c.getInputStream().read();
                    Thread.sleep(5000);
                } catch (Throwable ignored) {
                }
            });
            stallServer.setDaemon(true);
            stallServer.start();

            ProxyConfig.ParsedProxy cfg = ProxyConfig.parseProxyUrl(
                    "socks5h://127.0.0.1:" + server.getLocalPort());
            SocksProxySocket s = new SocksProxySocket(cfg);
            Thread closer = new Thread(() -> {
                try {
                    if (accepted.await(2, TimeUnit.SECONDS)) {
                        Thread.sleep(50);
                        s.close();
                    }
                } catch (Throwable ignored) {
                }
            });
            closer.setDaemon(true);
            closer.start();

            try {
                s.connect(InetSocketAddress.createUnresolved("usher.ttvnw.net", 443), 5000);
                fail("Expected IOException when canceled mid-handshake");
            } catch (IOException expected) {
                // expected
            }
        }
    }

    private static String readNulString(InputStream in) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        int b;
        while ((b = in.read()) > 0) {
            baos.write(b);
        }
        return new String(baos.toByteArray(), StandardCharsets.UTF_8);
    }
}
