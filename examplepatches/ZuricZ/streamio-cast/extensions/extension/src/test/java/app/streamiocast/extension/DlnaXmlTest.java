package app.streamiocast.extension;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.LinkedHashMap;
import java.util.Map;

public class DlnaXmlTest {
    @Test
    public void locationOfSearchReply() {
        String reply = "HTTP/1.1 200 OK\r\n"
                + "CACHE-CONTROL: max-age=1800\r\n"
                + "Location: http://192.168.1.20:38400/description.xml\r\n"
                + "ST: urn:schemas-upnp-org:device:MediaRenderer:1\r\n"
                + "USN: uuid:abc::urn:schemas-upnp-org:device:MediaRenderer:1\r\n\r\n";
        assertEquals("http://192.168.1.20:38400/description.xml", DlnaXml.locationOf(reply));
    }

    @Test
    public void locationOfAnyDeviceAndAnnouncements() {
        // Any device: whether it renders video is read from its description.
        String reply = "HTTP/1.1 200 OK\r\nLOCATION: http://192.168.1.1:5000/igd.xml\r\n"
                + "ST: upnp:rootdevice\r\n\r\n";
        assertEquals("http://192.168.1.1:5000/igd.xml", DlnaXml.locationOf(reply));
        String alive = "NOTIFY * HTTP/1.1\r\nHOST: 239.255.255.250:1900\r\nNT: upnp:rootdevice\r\n"
                + "NTS: ssdp:alive\r\nLOCATION: http://192.168.1.30:52235/dmr.xml\r\n\r\n";
        assertEquals("http://192.168.1.30:52235/dmr.xml", DlnaXml.locationOf(alive));
        assertNull(DlnaXml.locationOf(alive.replace("ssdp:alive", "ssdp:byebye")));
        // Other phones' searches on the group.
        assertNull(DlnaXml.locationOf(DlnaXml.searchRequest("ssdp:all")));
        assertNull(DlnaXml.locationOf("garbage"));
    }

    @Test
    public void parseDescriptionWithEmbeddedRendererAndRelativeUrls() throws Exception {
        String xml = "<?xml version=\"1.0\"?>\n"
                + "<root xmlns=\"urn:schemas-upnp-org:device-1-0\" xmlns:dlna=\"urn:schemas-dlna-org:device-1-0\">"
                + "<specVersion><major>1</major><minor>0</minor></specVersion>"
                + "<device><deviceType>urn:schemas-upnp-org:device:Basic:1</deviceType>"
                + "<friendlyName>Root</friendlyName><UDN>uuid:root</UDN>"
                + "<deviceList><device>"
                + "<deviceType>urn:schemas-upnp-org:device:MediaRenderer:1</deviceType>"
                + "<friendlyName>Living room TV</friendlyName><UDN>uuid:tv-1</UDN>"
                + "<serviceList>"
                + "<service><serviceType>urn:schemas-upnp-org:service:RenderingControl:1</serviceType>"
                + "<controlURL>/upnp/control/rc</controlURL></service>"
                + "<service><serviceType>urn:schemas-upnp-org:service:AVTransport:1</serviceType>"
                + "<controlURL>upnp/control/av</controlURL></service>"
                + "</serviceList></device></deviceList></device></root>";
        DlnaXml.Renderer r = DlnaXml.parseDescription(xml, "http://192.168.1.20:38400/dmr/description.xml");
        assertNotNull(r);
        assertEquals("uuid:tv-1", r.id);
        assertEquals("Living room TV", r.name);
        assertEquals("192.168.1.20", r.host);
        assertEquals("http://192.168.1.20:38400/dmr/upnp/control/av", r.avTransportUrl);
        assertEquals("urn:schemas-upnp-org:service:AVTransport:1", r.avTransportType);
        assertEquals("http://192.168.1.20:38400/upnp/control/rc", r.renderingControlUrl);
    }

    @Test
    public void parseDescriptionUsesUrlBase() throws Exception {
        String xml = "<root xmlns=\"urn:schemas-upnp-org:device-1-0\"><URLBase>http://192.168.1.21:9000/</URLBase>"
                + "<device><friendlyName>TV</friendlyName><UDN>uuid:x</UDN><serviceList>"
                + "<service><serviceType>urn:schemas-upnp-org:service:AVTransport:2</serviceType>"
                + "<controlURL>av</controlURL></service></serviceList></device></root>";
        DlnaXml.Renderer r = DlnaXml.parseDescription(xml, "http://192.168.1.21:1234/desc.xml");
        assertEquals("http://192.168.1.21:9000/av", r.avTransportUrl);
        assertEquals("urn:schemas-upnp-org:service:AVTransport:2", r.avTransportType);
        assertNull(r.renderingControlUrl);
    }

    @Test
    public void parseDescriptionWithoutAvTransport() throws Exception {
        String xml = "<root xmlns=\"urn:schemas-upnp-org:device-1-0\"><device><friendlyName>NAS</friendlyName>"
                + "<serviceList><service><serviceType>urn:schemas-upnp-org:service:ContentDirectory:1</serviceType>"
                + "<controlURL>/cd</controlURL></service></serviceList></device></root>";
        assertNull(DlnaXml.parseDescription(xml, "http://192.168.1.5/d.xml"));
    }

    @Test
    public void soapBodyEscapesArguments() {
        Map<String, String> args = new LinkedHashMap<>();
        args.put("InstanceID", "0");
        args.put("CurrentURIMetaData", DlnaXml.didl("A & B", "http://h/x?a=1&b=2", "video/mp4"));
        String body = DlnaXml.soapBody("urn:schemas-upnp-org:service:AVTransport:1", "SetAVTransportURI", args);
        assertTrue(body.contains("<u:SetAVTransportURI xmlns:u=\"urn:schemas-upnp-org:service:AVTransport:1\">"
                + "<InstanceID>0</InstanceID><CurrentURIMetaData>&lt;DIDL-Lite"));
        // The metadata is escaped once as element text: its own escapes are escaped again.
        assertTrue(body.contains("A &amp;amp; B"));
        // Reading the value back gives the DIDL document.
        String didl = DlnaXml.value(body, "CurrentURIMetaData");
        assertTrue(didl.startsWith("<DIDL-Lite"));
        assertEquals("A & B", DlnaXml.value(didl, "title"));
        assertEquals("http://h/x?a=1&b=2", DlnaXml.value(didl, "res"));
    }

    @Test
    public void valueReadsReplyAndFault() {
        String reply = "<s:Envelope xmlns:s=\"http://schemas.xmlsoap.org/soap/envelope/\"><s:Body>"
                + "<u:GetPositionInfoResponse xmlns:u=\"urn:schemas-upnp-org:service:AVTransport:1\">"
                + "<Track>1</Track><TrackDuration>1:02:03</TrackDuration><RelTime>0:10:05.500</RelTime>"
                + "</u:GetPositionInfoResponse></s:Body></s:Envelope>";
        assertEquals(3723000, DlnaXml.parseTime(DlnaXml.value(reply, "TrackDuration")));
        assertEquals(605500, DlnaXml.parseTime(DlnaXml.value(reply, "RelTime")));
        String fault = "<s:Envelope xmlns:s=\"http://schemas.xmlsoap.org/soap/envelope/\"><s:Body><s:Fault>"
                + "<faultcode>s:Client</faultcode><detail><UPnPError xmlns=\"urn:schemas-upnp-org:control-1-0\">"
                + "<errorCode>716</errorCode><errorDescription>Resource not found</errorDescription>"
                + "</UPnPError></detail></s:Fault></s:Body></s:Envelope>";
        assertEquals("716", DlnaXml.value(fault, "errorCode"));
        assertNull(DlnaXml.value("not xml", "errorCode"));
    }

    @Test
    public void times() {
        assertEquals("0:00:00", DlnaXml.formatTime(0));
        assertEquals("1:02:03", DlnaXml.formatTime(3723999));
        assertEquals(-1, DlnaXml.parseTime("NOT_IMPLEMENTED"));
        assertEquals(-1, DlnaXml.parseTime(""));
        assertEquals(-1, DlnaXml.parseTime(null));
        assertEquals(5_000, DlnaXml.parseTime("00:00:05"));
        assertEquals(5_500, DlnaXml.parseTime("0:00:05.1/2"));
        assertEquals(3_600_000, DlnaXml.parseTime("+1:00:00"));
    }

    @Test
    public void mimeTypes() {
        assertEquals("video/x-matroska", DlnaXml.mimeType("video/x-matroska", "http://h/1/2"));
        assertEquals("video/x-matroska", DlnaXml.mimeType("video/x-mkv; charset=binary", "http://h/1/2"));
        assertEquals("video/mp4", DlnaXml.mimeType("application/octet-stream", "http://h/1/2"));
        assertEquals("video/x-matroska", DlnaXml.mimeType(null, "http://h/movie.mkv?x=1"));
        assertEquals("application/x-mpegurl", DlnaXml.mimeType(null, "http://h/hls/master.m3u8"));
        assertEquals("video/mp4", DlnaXml.mimeType(null, "http://h/manifest.mpd"));
    }

    @Test
    public void searchRequestIsSsdp() {
        String request = DlnaXml.searchRequest(DlnaXml.MEDIA_RENDERER);
        assertTrue(request.startsWith("M-SEARCH * HTTP/1.1\r\n"));
        assertTrue(request.contains("ST: urn:schemas-upnp-org:device:MediaRenderer:1\r\n"));
        assertTrue(request.endsWith("\r\n\r\n"));
    }
}
