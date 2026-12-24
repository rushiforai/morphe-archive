package app.template.extension.zalo.vault;

import java.io.IOException;
import java.io.InputStream;
import java.io.StringReader;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

import javax.xml.parsers.ParserConfigurationException;
import javax.xml.parsers.SAXParserFactory;

import org.xml.sax.Attributes;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;
import org.xml.sax.helpers.DefaultHandler;

/** Reads the XML answer of ListObjectsV2. */
final class S3Listing {
    private S3Listing() { }

    static final class Listed {
        final String key;
        final long size;
        final long modified;

        Listed(String key, long size, long modified) {
            this.key = key;
            this.size = size;
            this.modified = modified;
        }
    }

    /** Adds one ListObjectsV2 page to {@code out}; returns the token of the next page, null after the last. */
    static String parse(InputStream xml, List<Listed> out) throws IOException {
        String[] next = new String[1];
        boolean[] page = new boolean[2];
        try {
            SAXParserFactory.newInstance().newSAXParser().parse(xml, new DefaultHandler() {
                private final StringBuilder text = new StringBuilder();
                private String key;
                private long size;
                private long modified;

                @Override
                public void startElement(String uri, String local, String name, Attributes attributes) {
                    text.setLength(0);
                    if (name.equals("ListBucketResult")) page[0] = true;
                }

                @Override
                public void characters(char[] chars, int start, int length) {
                    text.append(chars, start, length);
                }

                @Override
                public void endElement(String uri, String local, String name) throws SAXException {
                    String value = text.toString();
                    text.setLength(0);
                    try {
                        switch (name) {
                            case "Key": key = value; break;
                            case "Size": size = Long.parseLong(value.trim()); break;
                            case "LastModified": modified = parseTime(value.trim()); break;
                            case "Contents": out.add(new Listed(key, size, modified)); break;
                            case "IsTruncated": page[1] = Boolean.parseBoolean(value.trim()); break;
                            case "NextContinuationToken": next[0] = value; break;
                            default: break;
                        }
                    } catch (NumberFormatException | ParseException invalid) {
                        throw new SAXException(invalid);
                    }
                }

                @Override
                public InputSource resolveEntity(String publicId, String systemId) {
                    return new InputSource(new StringReader(""));
                }
            });
        } catch (SAXException | ParserConfigurationException invalid) {
            throw new IOException("unreadable listing", invalid);
        }
        if (!page[0] || page[1] && (next[0] == null || next[0].isEmpty())) throw new IOException("unreadable listing");
        return page[1] ? next[0] : null;
    }

    /** {@code 2026-12-01T10:00:00.000Z}, to the second. */
    private static long parseTime(String value) throws ParseException {
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US);
        format.setTimeZone(TimeZone.getTimeZone("UTC"));
        return format.parse(value).getTime();
    }
}
