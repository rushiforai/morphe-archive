/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04
 * Written by lavin33, 2026-12-04
 */

package app.morphe.extension.music.patches.casting;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.xmlpull.v1.XmlPullParserException;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.InetAddress;
import java.net.Socket;
import java.net.URI;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.util.List;

import app.morphe.extension.shared.cast.CastDeviceFinder;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
public class MusicCastingTransportTest {
    private static final String SPEAKER = "192.168.16.44";
    private static final URI DESCRIPTION = URI.create("http://" + SPEAKER + ":1400/xml/device_description.xml");
    private static final String AV_TRANSPORT = "AVTransport";
    private static final String RENDERING = "RenderingControl";

    @Test
    public void castDiscoveryKeepsSeparatePortsOnTheSameAddress() throws Exception {
        InetAddress host = InetAddress.getByName("2001:db8::2");
        CastSpeaker.clearFound();
        try {
            CastSpeaker.onFound(new CastDeviceFinder.CastDevice("Bedroom", host, 8009));
            CastSpeaker.onFound(new CastDeviceFinder.CastDevice("Downstairs group", host, 32133));
            CastSpeaker.onFound(new CastDeviceFinder.CastDevice("Bedroom renamed", host, 8009));

            List<String> endpoints = CastSpeaker.getFound().stream().map(CastSpeaker::id).toList();
            String address = "cast:[" + host.getHostAddress() + "]:";
            assertEquals(List.of(address + "8009", address + "32133"), endpoints);
        } finally {
            CastSpeaker.clearFound();
        }
    }

    @Test
    public void takeoverDoesNotRequireASourcePollButDoesRequireASessionWePreviouslyOwned() {
        String stream = "http://phone.test/live-1.wav";
        String foreign = "http://speaker.test/other.mp3";
        assertFalse(CastSpeaker.isReplacement(0, 18, foreign, stream));
        assertFalse(CastSpeaker.isReplacement(17, 17, "", stream));
        assertTrue(CastSpeaker.isReplacement(17, 18, "", stream));
        assertTrue(CastSpeaker.isReplacement(17, 17, foreign, stream));
    }

    @Test
    public void reloadRequiresFreshPcmFlushedByANewLoadClient() throws IOException {
        byte[] frame = { 0, 4, 0, 4 };
        LocalStreamServer.Load before = new LocalStreamServer.Load("http://phone.test/live-", 1);
        LocalStreamServer.Load after = new LocalStreamServer.Load("http://phone.test/live-", 2);
        before.checkpoint = 0;
        after.checkpoint = frame.length;

        try (Socket oldSocket = new Socket(); Socket newSocket = new Socket()) {
            LocalStreamServer.Client oldClient = new LocalStreamServer.Client(
                    before, oldSocket, new ByteArrayOutputStream());
            LocalStreamServer.Client newClient = new LocalStreamServer.Client(
                    after, newSocket, new ByteArrayOutputStream());

            oldClient.writePcm(frame, 0);
            oldClient.flush();
            assertTrue(before.lastDelivery.get() >= 0);
            assertEquals(-1L, after.lastDelivery.get());

            newClient.write(new byte[4], 0, 4); // Preroll silence does not advance the stream position.
            newClient.writePcm(frame, 0); // A burst from before the new load.
            newClient.flush();
            assertEquals(-1L, after.lastDelivery.get());

            newClient.writePcm(frame, 0);
            assertEquals(-1L, after.lastDelivery.get());
            newClient.flush();
            assertTrue(after.lastDelivery.get() >= 0);
        }
    }

    @Test
    public void failedSocketFlushDoesNotCountAsFreshPcmDelivery() throws IOException {
        LocalStreamServer.Load load = new LocalStreamServer.Load("http://phone.test/live-", 1);
        load.checkpoint = 0;
        ByteArrayOutputStream brokenOutput = new ByteArrayOutputStream() {
            @Override
            public void flush() throws IOException {
                throw new IOException("Socket closed before the buffered data could be sent");
            }
        };
        try (Socket socket = new Socket()) {
            LocalStreamServer.Client client = new LocalStreamServer.Client(load, socket, brokenOutput);
            client.writePcm(new byte[] { 0, 4, 0, 4 }, 0);
            assertThrows(IOException.class, client::flush);
            assertEquals(-1L, load.lastDelivery.get());
        }
    }

    @Test
    public void discoveryOnlyAcceptsLocationOnThePacketSender() {
        assertEquals(DESCRIPTION, location(DESCRIPTION.toString()));
        assertNull(location("http://127.0.0.1:1400/xml/device_description.xml"));
        assertNull(location("http://192.168.16.45:1400/xml/device_description.xml"));
        assertNull(location("http://" + SPEAKER + "@192.168.16.45:1400/description"));
        assertNull(location("http://example.test/description"));
        assertNull(location("file:///xml/device_description.xml"));
        assertNull(SonosDiscovery.parseLocation("HTTP/1.1 302 Found\r\nLocation: " + DESCRIPTION, SPEAKER));
        assertNull(SonosDiscovery.parseLocation("HTTP/1.1 200 OK\r\n\r\nLocation: " + DESCRIPTION, SPEAKER));
        assertNull(SonosDiscovery.parseLocation("HTTP/1.1 200 OK\r\nLocation: " + DESCRIPTION
                + "\r\nLocation: " + DESCRIPTION, SPEAKER));
    }

    @Test
    public void onLinkUsesActualSubnetAndExcludesSelfAndBroadcast() throws Exception {
        InetAddress local = InetAddress.getByName("192.168.16.12");
        assertTrue(SonosDiscovery.onLink(local, 23, InetAddress.getByName("192.168.17.11")));
        assertFalse(SonosDiscovery.onLink(local, 24, InetAddress.getByName("192.168.17.11")));
        assertFalse(SonosDiscovery.onLink(local, 23, InetAddress.getByName("192.168.17.255")));
        assertFalse(SonosDiscovery.onLink(local, 23, InetAddress.getByName("192.168.16.0")));
        assertFalse(SonosDiscovery.onLink(local, 23, local));
        assertFalse(SonosDiscovery.onLink(local, 1, InetAddress.getByName("8.8.8.8")));
    }

    @Test
    public void rendererInSonosDeviceListUsesRootIdentityAndChildControls() throws Exception {
        String xml = "<root xmlns=\"urn:schemas-upnp-org:device-1-0\"><device>"
                + "<roomName>A &amp; B</roomName><UDN>uuid:living-room</UDN>"
                + "<deviceList><device><UDN>uuid:embedded</UDN><serviceList>"
                + service(AV_TRANSPORT, "transport") + service(RENDERING, "/renderer/control")
                + "</serviceList></device></deviceList></device></root>";

        SonosDevice device = SonosDiscovery.parseDescription(DESCRIPTION, xml);
        assertNotNull(device);
        assertEquals("A & B", device.name());
        assertEquals("uuid:living-room", device.id());
        assertEquals(DESCRIPTION.resolve("transport").toString(), device.avTransportControlUrl());
        assertEquals(DESCRIPTION.resolve("/renderer/control").toString(), device.renderingControlUrl());
    }

    @Test
    public void separateDevicesCannotSupplyHalfOfTheControlsEach() throws Exception {
        String xml = "<root><device><deviceList><device><serviceList>"
                + service(AV_TRANSPORT, "/transport") + "</serviceList></device><device><serviceList>"
                + service(RENDERING, "/rendering") + "</serviceList></device></deviceList></device></root>";
        assertNull(SonosDiscovery.parseDescription(DESCRIPTION, xml));
    }

    @Test
    public void descriptionCannotRedirectControlToAnotherHostOrPort() throws Exception {
        String services = "<device><serviceList>" + service(AV_TRANSPORT, "/transport")
                + service(RENDERING, "/rendering") + "</serviceList></device>";
        assertNull(SonosDiscovery.parseDescription(DESCRIPTION,
                "<root><URLBase>http://192.168.16.45:1400/</URLBase>" + services + "</root>"));
        assertNull(SonosDiscovery.resolveEndpoint(DESCRIPTION, DESCRIPTION, "//192.168.16.45:1400/rendering"));
        assertNull(SonosDiscovery.resolveEndpoint(DESCRIPTION, DESCRIPTION, "//" + SPEAKER + ":80/rendering"));
        assertThrows(XmlPullParserException.class, () -> SonosDiscovery.parseDescription(DESCRIPTION,
                "<!DOCTYPE root [<!ENTITY injected 'Injected'>]><root>" + services + "</root>"));
    }

    @Test
    public void soapDecodesNamespacedFieldsButIgnoresHeaderAndFaultFields() {
        String action = "GetMediaInfo";
        String envelope = "<s:Envelope xmlns:s=\"http://schemas.xmlsoap.org/soap/envelope/\" xmlns:u=\"urn:test\">";
        String response = envelope
                + "<s:Header><u:CurrentURI>decoy</u:CurrentURI></s:Header><s:Body><u:GetMediaInfoResponse>"
                + "<u:CurrentURI>http://phone/live.wav?a=1&amp;b=2</u:CurrentURI>"
                + "</u:GetMediaInfoResponse></s:Body></s:Envelope>";
        assertEquals("http://phone/live.wav?a=1&b=2", SonosSoapClient.readResponse(response, action, "CurrentURI"));
        assertNull(SonosSoapClient.readResponse(envelope + "<s:Body><s:Fault><u:CurrentURI>decoy</u:CurrentURI>"
                + "</s:Fault></s:Body></s:Envelope>", action, "CurrentURI"));
        assertEquals("A &amp; &lt;B&gt; 🎵", SonosSoapClient.escapeXml("A & <B> \0🎵"));
    }

    @Test
    public void sonosTimeSupportsFractionalSecondsWithoutAcceptingInvalidClockValues() {
        assertEquals(3723.25, SonosSoapClient.parsePosition("1:02:03.250"), 0.0);
        assertNull(SonosSoapClient.parsePosition("NOT_IMPLEMENTED"));
        assertNull(SonosSoapClient.parsePosition("1:99:03"));
        assertNull(SonosSoapClient.parsePosition("-1:00:03"));
    }

    @Test
    public void wavHeaderAdvertisesEndlessLittleEndianStereoPcm() {
        ByteBuffer header = ByteBuffer.wrap(LocalStreamServer.wavHeader()).order(ByteOrder.LITTLE_ENDIAN);
        assertEquals("RIFF", ascii(header, 4));
        assertEquals(0xffffffffL, Integer.toUnsignedLong(header.getInt()));
        assertEquals("WAVEfmt ", ascii(header, 8));
        assertEquals(16, header.getInt());
        assertEquals(1, header.getShort());
        assertEquals(2, header.getShort());
        assertEquals(48_000, header.getInt());
        assertEquals(192_000, header.getInt());
        assertEquals(4, header.getShort());
        assertEquals(16, header.getShort());
        assertEquals("data", ascii(header, 4));
        assertEquals(0xffffffffL, Integer.toUnsignedLong(header.getInt()));
        assertFalse(header.hasRemaining());
    }

    private static String ascii(ByteBuffer input, int length) {
        byte[] bytes = new byte[length];
        input.get(bytes);
        return new String(bytes, StandardCharsets.US_ASCII);
    }

    private static URI location(String location) {
        return SonosDiscovery.parseLocation("HTTP/1.1 200 OK\r\nLoCaTiOn: " + location + "\r\n\r\n", SPEAKER);
    }

    private static String service(String name, String path) {
        return "<service><controlURL>" + path + "</controlURL><serviceType>urn:schemas-upnp-org:service:"
                + name + ":1</serviceType></service>";
    }
}
