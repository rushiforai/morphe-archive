package app.bensonheimer.backup;

import org.xml.sax.Attributes;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;
import org.xml.sax.helpers.DefaultHandler;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.StringReader;
import java.net.URI;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import javax.xml.parsers.ParserConfigurationException;
import javax.xml.parsers.SAXParserFactory;

/** One asynchronous Depth: 1 listing. No folder is created or modified by browsing. */
final class WebDavFolders {
    interface Result { void complete(List<String> folders, String error); }

    private static final String REQUEST = "<propfind xmlns=\"DAV:\"><prop><resourcetype/></prop></propfind>";
    private static final String INVALID = "Invalid WebDAV folder listing.";
    private static final String LARGE = "Folder listing too large.";
    private final URI directory;
    private final Result result;

    WebDavFolders(WebDavPath path, Result result) {
        this.directory = URI.create(path.directory());
        this.result = result;
    }

    void load(String authorization) throws IOException {
        request(directory.toURL(), authorization, REQUEST);
    }

    // WebDavFolders.kt connects this method and the two callbacks to the app's OkHttp.
    private void request(URL url, String authorization, String xml) {
        throw new UnsupportedOperationException();
    }

    void failed() {
        result.complete(null, "Cannot list folders. Check the WebDAV URL and connection.");
    }

    void response(int code, InputStream body) {
        List<String> folders;
        try (InputStream in = body) {
            if (code == 401 || code == 403) throw new IOException("Check the username, password and folder permissions.");
            if (code == 404) throw new IOException("Folder not found. Check the WebDAV root and path.");
            if (code != 207) throw new IOException("Cannot list this folder (HTTP " + code + ").");
            folders = parse(directory, in);
        } catch (IOException e) {
            result.complete(null, e.getMessage() == null ? INVALID : e.getMessage());
            return;
        } catch (RuntimeException e) {
            failed();
            return;
        }
        result.complete(folders, null);
    }

    static List<String> parse(URI directory, InputStream in) throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        byte[] buffer = new byte[8192];
        int n;
        while ((n = in.read(buffer)) != -1) {
            if (bytes.size() + n > 2 * 1024 * 1024) throw new IOException(LARGE);
            bytes.write(buffer, 0, n);
        }
        // Decode once and give SAX a character stream. XML encoding declarations
        // cannot bypass the DTD check, including on Android's Expat parser.
        String xml = bytes.toString(StandardCharsets.UTF_8.name());
        if (xml.startsWith("\ufeff")) xml = xml.substring(1);
        if (xml.contains("<!DOCTYPE") || xml.contains("\ufffd")) throw new IOException(INVALID);
        SAXParserFactory factory = SAXParserFactory.newInstance();
        factory.setNamespaceAware(true);
        Listing listing = new Listing(directory);
        try {
            factory.newSAXParser().parse(new InputSource(new StringReader(xml)), listing);
        } catch (SAXException | ParserConfigurationException e) {
            throw new IOException(LARGE.equals(e.getMessage()) ? LARGE : INVALID, e);
        }
        if (listing.responses == 0) throw new IOException(INVALID);
        List<String> folders = new ArrayList<>(listing.names);
        Collections.sort(folders, String.CASE_INSENSITIVE_ORDER);
        return folders;
    }

    private static final class Listing extends DefaultHandler {
        final URI directory;
        final Set<String> names = new HashSet<>();
        final String[] elements = new String[32];
        final StringBuilder text = new StringBuilder();
        int depth, responses;
        String href;
        boolean folder, collection, success;

        Listing(URI directory) { this.directory = directory; }

        @Override public void startElement(String ns, String name, String qName, Attributes attrs) throws SAXException {
            if (depth == elements.length) throw new SAXException();
            elements[depth++] = "DAV:".equals(ns) ? name : "";
            text.setLength(0);
            if (depth == 1 && !"multistatus".equals(elements[0])) throw new SAXException();
            if (depth == 2 && "response".equals(elements[1])) {
                if (++responses > 5000) throw new SAXException(LARGE);
                href = null;
                folder = false;
            }
            if (depth == 3 && "propstat".equals(elements[2])) {
                collection = success = false;
            }
            if (depth == 6 && "propstat".equals(elements[2]) && "prop".equals(elements[3])
                    && "resourcetype".equals(elements[4]) && "collection".equals(elements[5])) {
                collection = true;
            }
        }

        @Override public void characters(char[] chars, int start, int count) {
            if (depth == 3 || depth == 4) text.append(chars, start, count);
        }

        @Override public void endElement(String ns, String name, String qName) throws SAXException {
            if (depth == 4 && "status".equals(elements[3]) && "propstat".equals(elements[2])) {
                success = text.toString().trim().matches("HTTP/\\S+\\s+2\\d\\d(\\s+.*)?");
            } else if (depth == 3 && "propstat".equals(elements[2])) {
                folder |= success && collection;
            } else if (depth == 3 && "href".equals(elements[2])) {
                href = text.toString().trim();
            } else if (depth == 2 && "response".equals(elements[1]) && folder && href != null) {
                String child = WebDavPath.child(directory, href);
                if (child != null) names.add(child);
                if (names.size() > 500) throw new SAXException(LARGE);
            }
            depth--;
        }
    }
}
