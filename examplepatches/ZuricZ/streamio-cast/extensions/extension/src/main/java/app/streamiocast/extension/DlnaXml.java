package app.streamiocast.extension;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import java.io.ByteArrayInputStream;
import java.net.MalformedURLException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Map;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;

/**
 * The text formats of DLNA (UPnP AV) rendering: SSDP search replies, device descriptions, SOAP
 * actions and their replies, DIDL-Lite metadata and UPnP times. Pure Java, so it is tested on the JVM.
 */
final class DlnaXml {
    static final String MEDIA_RENDERER = "urn:schemas-upnp-org:device:MediaRenderer:1";
    static final String SSDP_HOST = "239.255.255.250";
    static final int SSDP_PORT = 1900;

    private DlnaXml() {
    }

    /** A renderer from its description: name, and the control URLs of its two services. */
    static final class Renderer {
        /** The device's UDN, stable across restarts. */
        final String id;
        final String name;
        /** Host of the description URL, the TV's address. */
        final String host;
        final String avTransportUrl;
        final String avTransportType;
        /** Null if the device has no RenderingControl (no volume). */
        final String renderingControlUrl;
        final String renderingControlType;

        Renderer(String id, String name, String host, String avTransportUrl, String avTransportType,
                 String renderingControlUrl, String renderingControlType) {
            this.id = id;
            this.name = name;
            this.host = host;
            this.avTransportUrl = avTransportUrl;
            this.avTransportType = avTransportType;
            this.renderingControlUrl = renderingControlUrl;
            this.renderingControlType = renderingControlType;
        }
    }

    /**
     * What to search for. Some TVs answer only one of these: the renderer device, its AVTransport
     * service, or a search for everything.
     */
    static final String[] SEARCH_TARGETS = {
            MEDIA_RENDERER,
            "urn:schemas-upnp-org:service:AVTransport:1",
            "ssdp:all",
    };

    /** An M-SEARCH request for {@code searchTarget}. */
    static String searchRequest(String searchTarget) {
        return "M-SEARCH * HTTP/1.1\r\n"
                + "HOST: " + SSDP_HOST + ":" + SSDP_PORT + "\r\n"
                + "MAN: \"ssdp:discover\"\r\n"
                + "MX: 2\r\n"
                + "ST: " + searchTarget + "\r\n"
                + "USER-AGENT: Android UPnP/1.1 StremioCast/1\r\n"
                + "\r\n";
    }

    /**
     * @return The LOCATION header (the device description) of an SSDP search reply or "alive"
     * announcement, or null for anything else. Any device: whether it renders video is in its
     * description, as not every TV says so here.
     */
    static String locationOf(String message) {
        if (message == null) return null;
        String[] lines = message.split("\r?\n");
        String first = lines[0].trim().toUpperCase(Locale.ROOT);
        boolean reply = first.startsWith("HTTP/1.1 200") || first.startsWith("HTTP/1.0 200");
        boolean notify = first.startsWith("NOTIFY ");
        if (!reply && !notify) return null;
        String location = null;
        for (String line : lines) {
            int colon = line.indexOf(':');
            if (colon <= 0) continue;
            String name = line.substring(0, colon).trim().toUpperCase(Locale.ROOT);
            String value = line.substring(colon + 1).trim();
            if (name.equals("LOCATION")) location = value;
            if (name.equals("NTS") && value.toLowerCase(Locale.ROOT).contains("byebye")) return null;
        }
        return location != null && location.startsWith("http") ? location : null;
    }

    /** The first friendlyName in a description, or null. */
    static String friendlyName(String xml) {
        return value(xml, "friendlyName");
    }

    /**
     * Reads a device description. The renderer is the device (or embedded device) with an
     * AVTransport service.
     *
     * @return The renderer, or null if the description has no AVTransport.
     */
    static Renderer parseDescription(String xml, String location) throws Exception {
        Document doc = parse(xml);
        String base = firstText(doc.getDocumentElement(), "URLBase");
        if (base == null || base.isEmpty()) base = location;

        NodeList devices = doc.getElementsByTagNameNS("*", "device");
        for (int i = 0; i < devices.getLength(); i++) {
            Element device = (Element) devices.item(i);
            String avUrl = null, avType = null, rcUrl = null, rcType = null;
            // Only this device's own services, not those of devices embedded in it.
            for (Element list : children(device, "serviceList")) {
                for (Element service : children(list, "service")) {
                    String type = childText(service, "serviceType");
                    String control = childText(service, "controlURL");
                    if (type == null || control == null) continue;
                    if (type.contains(":AVTransport:") && avUrl == null) {
                        avUrl = resolve(base, control);
                        avType = type;
                    } else if (type.contains(":RenderingControl:") && rcUrl == null) {
                        rcUrl = resolve(base, control);
                        rcType = type;
                    }
                }
            }
            if (avUrl == null) continue;
            String name = childText(device, "friendlyName");
            String udn = childText(device, "UDN");
            String host = new URL(location).getHost();
            if (name == null || name.isEmpty()) name = host;
            if (udn == null || udn.isEmpty()) udn = location;
            return new Renderer(udn, name, host, avUrl, avType, rcUrl, rcType);
        }
        return null;
    }

    /** A SOAP envelope for {@code action} of {@code serviceType}, arguments in order. */
    static String soapBody(String serviceType, String action, Map<String, String> args) {
        StringBuilder sb = new StringBuilder();
        sb.append("<?xml version=\"1.0\" encoding=\"utf-8\"?>")
                .append("<s:Envelope xmlns:s=\"http://schemas.xmlsoap.org/soap/envelope/\" ")
                .append("s:encodingStyle=\"http://schemas.xmlsoap.org/soap/encoding/\"><s:Body>")
                .append("<u:").append(action).append(" xmlns:u=\"").append(serviceType).append("\">");
        for (Map.Entry<String, String> arg : args.entrySet()) {
            sb.append('<').append(arg.getKey()).append('>')
                    .append(escape(arg.getValue()))
                    .append("</").append(arg.getKey()).append('>');
        }
        sb.append("</u:").append(action).append("></s:Body></s:Envelope>");
        return sb.toString();
    }

    /** The text of the first element named {@code name} (any namespace) in a reply, or null. */
    static String value(String xml, String name) {
        return values(xml, name)[0];
    }

    /** {@link #value} for several names, from one parse; null where an element is missing. */
    static String[] values(String xml, String... names) {
        String[] found = new String[names.length];
        try {
            Element root = parse(xml).getDocumentElement();
            for (int i = 0; i < names.length; i++) found[i] = firstText(root, names[i]);
        } catch (Exception ignored) {
            // Unreadable: all null.
        }
        return found;
    }

    /** DIDL-Lite for a video item, as CurrentURIMetaData. */
    static String didl(String title, String url, String mimeType) {
        return "<DIDL-Lite xmlns=\"urn:schemas-upnp-org:metadata-1-0/DIDL-Lite/\" "
                + "xmlns:dc=\"http://purl.org/dc/elements/1.1/\" "
                + "xmlns:upnp=\"urn:schemas-upnp-org:metadata-1-0/upnp/\">"
                + "<item id=\"0\" parentID=\"-1\" restricted=\"1\">"
                + "<dc:title>" + escape(title) + "</dc:title>"
                + "<upnp:class>object.item.videoItem.movie</upnp:class>"
                + "<res protocolInfo=\"" + escape(protocolInfo(mimeType)) + "\">" + escape(url) + "</res>"
                + "</item></DIDL-Lite>";
    }

    /** protocolInfo for a seekable (byte ranges) stream over HTTP. */
    static String protocolInfo(String mimeType) {
        return "http-get:*:" + mimeType + ":DLNA.ORG_OP=01;DLNA.ORG_CI=0;"
                + "DLNA.ORG_FLAGS=01700000000000000000000000000000";
    }

    /**
     * The MIME type to announce: the server's Content-Type when it is a video type, else one from the
     * file extension. TVs check it, and Stremio's torrent links have no extension.
     */
    static String mimeType(String contentType, String url) {
        if (contentType != null) {
            String type = contentType.split(";")[0].trim().toLowerCase(Locale.ROOT);
            if (type.equals("video/x-mkv")) return "video/x-matroska";
            if (type.startsWith("video/")) return type;
        }
        String guessed = MediaUrls.guessContentType(url);
        return guessed.startsWith("video/") || guessed.equals("application/x-mpegurl") ? guessed : "video/mp4";
    }

    /** {@code H:MM:SS} for UPnP, from milliseconds. */
    static String formatTime(long ms) {
        long s = Math.max(0, ms) / 1000;
        return String.format(Locale.ROOT, "%d:%02d:%02d", s / 3600, (s / 60) % 60, s % 60);
    }

    /**
     * Milliseconds from a UPnP time ({@code H+:MM:SS[.F+]} or {@code H+:MM:SS[.F0/F1]}), or -1 for
     * none ("NOT_IMPLEMENTED", empty).
     */
    static long parseTime(String time) {
        if (time == null) return -1;
        String[] parts = time.trim().split(":");
        if (parts.length != 3) return -1;
        try {
            long h = Long.parseLong(parts[0].replace("+", "").trim());
            long m = Long.parseLong(parts[1].trim());
            String sec = parts[2].trim();
            int slash = sec.indexOf('/');
            double s;
            if (slash >= 0) {
                // S.F0/F1: a fraction written as a ratio.
                int dot = sec.indexOf('.');
                s = Long.parseLong(sec.substring(0, dot));
                double f0 = Double.parseDouble(sec.substring(dot + 1, slash));
                double f1 = Double.parseDouble(sec.substring(slash + 1));
                if (f1 > 0) s += f0 / f1;
            } else {
                s = Double.parseDouble(sec);
            }
            return h * 3_600_000 + m * 60_000 + Math.round(s * 1000);
        } catch (RuntimeException e) {
            return -1;
        }
    }

    static String escape(String s) {
        if (s == null) return "";
        StringBuilder sb = new StringBuilder(s.length());
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case '&': sb.append("&amp;"); break;
                case '<': sb.append("&lt;"); break;
                case '>': sb.append("&gt;"); break;
                case '"': sb.append("&quot;"); break;
                case '\'': sb.append("&apos;"); break;
                default: sb.append(c);
            }
        }
        return sb.toString();
    }

    private static String resolve(String base, String path) throws MalformedURLException {
        return new URL(new URL(base), path.trim()).toString();
    }

    private static Document parse(String xml) throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setNamespaceAware(true);
        // Device descriptions come from the network: no DTDs, no external entities.
        try {
            factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        } catch (Exception ignored) {
            // Not every parser has the feature; the next settings still apply.
        }
        factory.setExpandEntityReferences(false);
        DocumentBuilder builder = factory.newDocumentBuilder();
        return builder.parse(new ByteArrayInputStream(xml.trim().getBytes(StandardCharsets.UTF_8)));
    }

    private static String firstText(Element root, String name) {
        NodeList nodes = root.getElementsByTagNameNS("*", name);
        return nodes.getLength() == 0 ? null : nodes.item(0).getTextContent().trim();
    }

    private static Iterable<Element> children(Element parent, String name) {
        java.util.List<Element> out = new java.util.ArrayList<>();
        for (Node n = parent.getFirstChild(); n != null; n = n.getNextSibling()) {
            if (n instanceof Element && name.equals(localName(n))) out.add((Element) n);
        }
        return out;
    }

    private static String childText(Element parent, String name) {
        for (Element child : children(parent, name)) return child.getTextContent().trim();
        return null;
    }

    private static String localName(Node n) {
        return n.getLocalName() != null ? n.getLocalName() : n.getNodeName();
    }
}
