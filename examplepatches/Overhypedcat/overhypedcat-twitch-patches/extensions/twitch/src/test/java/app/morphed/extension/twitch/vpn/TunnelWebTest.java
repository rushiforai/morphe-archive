package app.morphed.extension.twitch.vpn;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.net.InetAddress;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Collections;
import java.util.concurrent.TimeUnit;

import app.morphed.extension.twitch.net.Web;

/** How the tunnel's HTTP client finds a host's addresses and connects to them. */
public class TunnelWebTest {
    private static final byte[] LOCAL = {10, 2, 0, 2};
    private static final byte[] FIRST = {(byte) 146, 75, 2, (byte) 214}, SECOND = {(byte) 151, 101, 2, (byte) 214};
    private static final int SYN = 2, RST = 4, ACK = 16;

    @Before
    public void nothingKept() {
        TunnelNames.forgetAll();
    }

    @Test
    public void aNameIsAskedOverHttpsAtTheDnsServersAddress() {
        Web.Request request = TunnelWeb.dnsRequest("1.1.1.1", "gql.twitch.tv", 1500);
        // (the query of RFC 8484: the DNS message itself, base64url without padding, its id zero)
        assertEquals("https://1.1.1.1/dns-query?dns=AAABAAABAAAAAAAAA2dxbAZ0d2l0Y2gCdHYAAAEAAQ", request.url);
        assertEquals("GET", request.method);
        assertEquals("application/dns-message", request.headers.get("Accept"));
        assertEquals(1500, request.timeoutMs);
    }

    @Test
    public void theAnswerOverHttpsGivesEveryAddress() throws IOException {
        IpStack.Dns.Answer answer = TunnelWeb.dnsAnswer(new Web.Response(200, Collections.emptyMap(),
                IpStackTest.hex(IpStackTest.ALIAS_AND_FOUR)));
        assertEquals(4, answer.addresses.size());
        assertArrayEquals(new byte[]{(byte) 151, 101, 66, (byte) 214}, answer.addresses.get(0));
        try {
            TunnelWeb.dnsAnswer(new Web.Response(403, Collections.emptyMap(), new byte[0]));
            fail("a refusal is no answer");
        } catch (IOException expected) {
            assertEquals("it answered 403", expected.getMessage());
        }
    }

    @Test
    public void thePhonesDnsGivesItsIpv4AddressesOnly() throws Exception {
        IpStack.Dns.Answer answer = TunnelWeb.ipv4Only(new InetAddress[]{InetAddress.getByName("::1"),
                InetAddress.getByAddress("gql.twitch.tv", FIRST)});
        assertEquals(1, answer.addresses.size());
        assertArrayEquals(FIRST, answer.addresses.get(0));
        assertEquals(TunnelWeb.PHONE_TTL_S, answer.ttl);
    }

    @Test
    public void namesAreAskedThroughTheTunnelBeforeThePhonesDns() throws Exception {
        IpStackTest.FakeLink link = new IpStackTest.FakeLink();
        IpStack stack = new IpStack(LOCAL, new byte[]{10, 2, 0, 1}, 1420, link);
        TunnelWeb web = new TunnelWeb(stack, "nl");
        Thread asking = new Thread(() -> {
            try {
                web.send(Web.Request.get("http://example.test/").timeout(400));
            } catch (IOException ignored) {
                // (nothing answers here)
            }
        });
        asking.setDaemon(true);
        asking.start();
        byte[] packet = link.sent.poll(2, TimeUnit.SECONDS);
        assertTrue("a connection through the tunnel", packet != null && packet[9] == IpStack.PROTO_TCP);
        assertArrayEquals("to the first DNS server over HTTPS", new byte[]{1, 1, 1, 1}, Arrays.copyOfRange(packet, 16, 20));
        assertEquals(443, ((packet[22] & 0xff) << 8) | (packet[23] & 0xff));
        asking.join(3000);
        stack.close();
    }

    /** A segment from address:80 to the stack. */
    private static byte[] from(byte[] address, int localPort, int seq, int ack, int flags, byte[] data) {
        byte[] packet = IpStackTest.reply(localPort, seq, ack, flags, data, null);
        System.arraycopy(address, 0, packet, 12, 4);
        packet[20] = 0;
        packet[21] = 80;
        return packet;
    }

    private static IpStackTest.Segment next(IpStackTest.FakeLink link, byte[] to) throws InterruptedException {
        byte[] packet = link.sent.poll(5, TimeUnit.SECONDS);
        assertTrue("the stack sent nothing", packet != null);
        assertArrayEquals("sent to " + TunnelNames.text(to), to, Arrays.copyOfRange(packet, 16, 20));
        return IpStackTest.parse(packet);
    }

    @Test
    public void theNextAddressIsTriedWhenOneRefusesAndIsTriedFirstFromThenOn() throws Exception {
        IpStackTest.FakeLink link = new IpStackTest.FakeLink();
        IpStack stack = new IpStack(LOCAL, null, 1420, link);
        TunnelNames names = new TunnelNames("nl", Collections.singletonList(new TunnelNames.Named("test", true,
                (host, timeoutMs) -> new IpStack.Dns.Answer(Arrays.asList(FIRST, SECOND), 300))), System::currentTimeMillis);
        TunnelWeb web = new TunnelWeb(stack, names);
        Web.Response[] response = new Web.Response[1];
        Exception[] error = new Exception[1];
        Thread asking = new Thread(() -> {
            try {
                response[0] = web.send(Web.Request.get("http://example.test/").timeout(5000));
            } catch (Exception e) {
                error[0] = e;
            }
        });
        asking.start();
        IpStackTest.Segment refused = next(link, FIRST);
        assertEquals(SYN, refused.flags);
        byte[] reset = from(FIRST, refused.sourcePort, 0, refused.seq + 1, RST | ACK, null);
        stack.receive(reset, 0, reset.length);
        IpStackTest.Segment syn = next(link, SECOND);
        assertEquals(SYN, syn.flags);
        int serverSeq = 5000;
        byte[] synAck = from(SECOND, syn.sourcePort, serverSeq, syn.seq + 1, SYN | ACK, null);
        stack.receive(synAck, 0, synAck.length);
        assertEquals(ACK, next(link, SECOND).flags);
        IpStackTest.Segment request = next(link, SECOND);
        String asked = new String(request.data, StandardCharsets.ISO_8859_1);
        assertTrue(asked, asked.startsWith("GET / HTTP/1.1\r\nHost: example.test\r\n"));
        byte[] answer = from(SECOND, syn.sourcePort, serverSeq + 1, request.seq + request.data.length, ACK,
                "HTTP/1.1 200 OK\r\nContent-Length: 2\r\n\r\nok".getBytes(StandardCharsets.ISO_8859_1));
        stack.receive(answer, 0, answer.length);
        asking.join(5000);
        if (error[0] != null) throw error[0];
        assertEquals("ok", response[0].text());
        assertArrayEquals("the address that answered leads now", SECOND, names.addresses("example.test", 1000).get(0));
        stack.close();
    }

    @Test
    public void aFailureAtEveryAddressSaysSo() throws Exception {
        IpStackTest.FakeLink link = new IpStackTest.FakeLink();
        IpStack stack = new IpStack(LOCAL, null, 1420, link);
        TunnelWeb web = new TunnelWeb(stack, new TunnelNames("nl", Collections.singletonList(new TunnelNames.Named("test", true,
                (host, timeoutMs) -> new IpStack.Dns.Answer(Arrays.asList(FIRST, SECOND), 300))), System::currentTimeMillis));
        Exception[] error = new Exception[1];
        Thread asking = new Thread(() -> {
            try {
                web.send(Web.Request.get("http://example.test/").timeout(5000));
            } catch (Exception e) {
                error[0] = e;
            }
        });
        asking.start();
        for (byte[] address : new byte[][]{FIRST, SECOND}) {
            IpStackTest.Segment syn = next(link, address);
            byte[] reset = from(address, syn.sourcePort, 0, syn.seq + 1, RST | ACK, null);
            stack.receive(reset, 0, reset.length);
        }
        asking.join(5000);
        assertTrue(String.valueOf(error[0]), error[0] instanceof IOException);
        assertEquals("Connecting through the VPN failed: the server reset the connection"
                + " (at each of the 2 addresses of example.test tried)", error[0].getMessage());
        assertNull(link.sent.poll());
        stack.close();
    }
}
