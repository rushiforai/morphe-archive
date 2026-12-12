package app.voidhack.extension.applemusic.lyrics;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

import java.io.IOException;
import java.util.Locale;
import java.util.regex.Pattern;

import javax.xml.XMLConstants;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.TransformerException;

import static app.voidhack.extension.applemusic.lyrics.LrclibModels.LyricsSource;

final class LocalTtmlLyrics {
    private static final String TTML_NS = "http://www.w3.org/ns/ttml";
    private static final String PUBLIC_APPLE_NS = "http://itunes.apple.com/lyric-ttml-extensions";
    private static final long INVALID = -2L;
    private static final Pattern ROOT = Pattern.compile(
            "(?:<!DOCTYPE\\s+|<)(?:[\\p{L}_][\\p{L}\\p{N}_.-]*:)?tt(?=[\\s/>\\[])");
    private static final Pattern CLOCK = Pattern.compile(
            "(?:[0-9]+:){0,2}[0-9]+(?:\\.[0-9]+)?|[0-9]+(?:\\.[0-9]+)?(?:ms|s)");
    private static final Pattern WHITESPACE = Pattern.compile("\\s+");

    private final String xml;
    final LyricsSource sourceType;
    final String previewText;
    final int lineCount;

    private LocalTtmlLyrics(String xml, LyricsSource sourceType, String previewText, int lineCount) {
        this.xml = xml;
        this.sourceType = sourceType;
        this.previewText = previewText;
        this.lineCount = lineCount;
    }

    static boolean isCandidate(String fileName, String rawText) {
        if (fileName != null && fileName.toLowerCase(Locale.ROOT).endsWith(".ttml")) return true;
        if (rawText == null) return false;
        int start = rawText.startsWith("\uFEFF") ? 1 : 0;
        while (start < rawText.length()) {
            if (Character.isWhitespace(rawText.charAt(start))) {
                start++;
                continue;
            }
            String delimiter;
            if (rawText.startsWith("<?", start)) delimiter = "?>";
            else if (rawText.startsWith("<!--", start)) delimiter = "-->";
            else return ROOT.matcher(rawText).region(start, rawText.length()).lookingAt();
            int end = rawText.indexOf(delimiter, start + 2);
            if (end < 0) return false;
            start = end + delimiter.length();
        }
        return false;
    }

    static LocalTtmlLyrics parse(String rawText) {
        if (rawText == null) return null;
        String xml = rawText.startsWith("\uFEFF") ? rawText.substring(1) : rawText;
        try {
            Document doc = OfficialLyricsTtml.parse(xml, LocalLrcParser.MAX_LRC_BYTES);
            if (doc == null) return null;
            Element root = doc.getDocumentElement();
            if (!TTML_NS.equals(root.getNamespaceURI()) || !validTree(root, 0)) return null;
            Element body = OfficialLyricsTtml.child(root, "body");
            if (body == null || !TTML_NS.equals(body.getNamespaceURI())) return null;

            NodeList paragraphs = body.getElementsByTagNameNS(TTML_NS, "p");
            StringBuilder preview = new StringBuilder();
            int count = 0;
            LyricsSource source = LyricsSource.LOCAL_PLAIN;
            boolean changed = false;
            for (int i = 0, n = paragraphs.getLength(); i < n; i++) {
                Element p = (Element) paragraphs.item(i);
                changed |= normalizeIndentation(p);
                StringBuilder lead = new StringBuilder();
                StringBuilder backing = new StringBuilder();
                OfficialLyricsTtml.collectLyrics(p, lead, backing);
                String line = WHITESPACE.matcher((lead + " " + backing).trim()).replaceAll(" ");
                if (line.isEmpty()) continue;
                if (count++ > 0) preview.append('\n');
                preview.append(line);
                if (source == LyricsSource.LOCAL_WORD) continue;
                if (p.hasAttribute("begin")) source = LyricsSource.LOCAL_LINE;
                NodeList spans = p.getElementsByTagNameNS(TTML_NS, "span");
                for (int j = 0, size = spans.getLength(); j < size; j++) {
                    if (((Element) spans.item(j)).hasAttribute("begin")) {
                        source = LyricsSource.LOCAL_WORD;
                        break;
                    }
                }
            }
            if (count == 0) return null;
            String timing = root.getAttributeNS(OfficialLyricsTtml.APPLE_NS, "timing");
            if (timing.isEmpty()) timing = root.getAttributeNS(PUBLIC_APPLE_NS, "timing");
            if ("None".equalsIgnoreCase(timing)) source = LyricsSource.LOCAL_PLAIN;
            else if ("Line".equalsIgnoreCase(timing)) source = LyricsSource.LOCAL_LINE;
            else if ("Word".equalsIgnoreCase(timing)) source = LyricsSource.LOCAL_WORD;
            else if (timing.isEmpty() && source == LyricsSource.LOCAL_WORD) {
                addWordTiming(root);
                changed = true;
            }
            if (changed) xml = OfficialLyricsTtml.serialize(doc, xml.length());
            return new LocalTtmlLyrics(xml, source, preview.toString(), count);
        } catch (IOException | ParserConfigurationException | SAXException | TransformerException e) {
            return null;
        } catch (StackOverflowError e) {
            // Android's DOM builder can exhaust its stack before we can check the element depth.
            return null;
        }
    }

    private static boolean validTree(Element element, int depth) {
        if (depth > 64) return false;
        if (hasTimingAttributes(element)) {
            long begin = time(element, "begin");
            long end = time(element, "end");
            if (begin == INVALID || end == INVALID || time(element, "dur") == INVALID) return false;
            if (begin >= 0 && end >= 0 && end < begin) return false;
        }
        for (Node child = element.getFirstChild(); child != null; child = child.getNextSibling()) {
            if (child instanceof Element && !validTree((Element) child, depth + 1)) return false;
        }
        return true;
    }

    private static boolean hasTimingAttributes(Element element) {
        String ns = element.getNamespaceURI();
        return TTML_NS.equals(ns) || OfficialLyricsTtml.APPLE_NS.equals(ns) || PUBLIC_APPLE_NS.equals(ns);
    }

    private static long time(Element element, String attribute) {
        if (!element.hasAttribute(attribute)) return -1L;
        String value = element.getAttribute(attribute);
        if (!CLOCK.matcher(value).matches()) return INVALID;
        long ms = LyricsEditTtml.timeToMillis(value);
        // Reserve room for combining a start, duration and signed millisecond offset.
        return ms >= 0 && ms < Long.MAX_VALUE / 3 ? ms : INVALID;
    }

    LrclibParser.TtmlResult render(int offsetMs) {
        String result = xml;
        if (offsetMs != 0 && sourceType != LyricsSource.LOCAL_PLAIN) {
            try {
                Document doc = OfficialLyricsTtml.parse(xml, xml.length());
                Element root = doc.getDocumentElement();
                long lastEnd = shiftTimes(root, offsetMs);
                Element body = OfficialLyricsTtml.child(root, "body");
                long duration = time(body, "dur");
                long bodyStart = Math.max(0L, time(body, "begin"));
                if (duration >= 0 && bodyStart + duration < lastEnd) {
                    body.setAttribute("dur", LyricsEditTtml.formatTtmlTime(lastEnd - bodyStart));
                }
                result = OfficialLyricsTtml.serialize(doc, xml.length());
            } catch (IOException | SAXException | ParserConfigurationException | TransformerException e) {
                return LrclibParser.TtmlResult.none();
            }
        }
        return new LrclibParser.TtmlResult(result, sourceType, lineCount, sourceType == LyricsSource.LOCAL_WORD);
    }

    // Android displays whitespace between timed spans verbatim, including the indentation of a pretty-printed file.
    private static boolean normalizeIndentation(Element parent) {
        boolean changed = false;
        for (Node node = parent.getFirstChild(); node != null; node = node.getNextSibling()) {
            if (node instanceof Element) {
                changed |= normalizeIndentation((Element) node);
            } else if (node.getNodeType() == Node.TEXT_NODE) {
                String value = node.getNodeValue();
                if (value.indexOf('\n') < 0 || !value.trim().isEmpty() || preservesSpace(parent)) continue;
                boolean edge = node.getPreviousSibling() == null || node.getNextSibling() == null;
                node.setNodeValue(edge ? "" : " ");
                changed = true;
            }
        }
        return changed;
    }

    private static boolean preservesSpace(Element element) {
        for (Node node = element; node instanceof Element; node = node.getParentNode()) {
            String space = ((Element) node).getAttributeNS(XMLConstants.XML_NS_URI, "space");
            if (!space.isEmpty()) return "preserve".equals(space);
        }
        return false;
    }

    // Without this attribute Android plays Apple's public beat-by-beat delivery format as line-synced.
    private static void addWordTiming(Element root) {
        String ns = root.lookupPrefix(PUBLIC_APPLE_NS) == null ? OfficialLyricsTtml.APPLE_NS : PUBLIC_APPLE_NS;
        String prefix = root.lookupPrefix(ns);
        if (prefix == null) {
            prefix = "itunes";
            for (int i = 1; root.lookupNamespaceURI(prefix) != null; i++) prefix = "itunes" + i;
            root.setAttributeNS(XMLConstants.XMLNS_ATTRIBUTE_NS_URI, "xmlns:" + prefix, ns);
        }
        root.setAttributeNS(ns, prefix + ":timing", "Word");
    }

    // Apple timestamps are absolute even inside timed sections, paragraphs and backing vocal spans.
    private static long shiftTimes(Element element, int offsetMs) {
        long lastEnd = 0;
        if (hasTimingAttributes(element)) {
            long begin = time(element, "begin");
            long end = time(element, "end");
            long duration = time(element, "dur");
            long shiftedBegin = Math.max(0L, begin + offsetMs);
            if (begin >= 0) element.setAttribute("begin", LyricsEditTtml.formatTtmlTime(shiftedBegin));
            if (begin >= 0 && duration >= 0) {
                long length = Math.max(duration > 0 ? 1L : 0L, begin + duration + offsetMs - shiftedBegin);
                if (length != duration) element.setAttribute("dur", LyricsEditTtml.formatTtmlTime(length));
                lastEnd = shiftedBegin + length;
            }
            if (end >= 0) {
                lastEnd = Math.max(0L, end + offsetMs);
                if (begin >= 0 && end > begin) lastEnd = Math.max(shiftedBegin + 1, lastEnd);
                element.setAttribute("end", LyricsEditTtml.formatTtmlTime(lastEnd));
            }
        }
        for (Node child = element.getFirstChild(); child != null; child = child.getNextSibling()) {
            if (child instanceof Element) lastEnd = Math.max(lastEnd, shiftTimes((Element) child, offsetMs));
        }
        return lastEnd;
    }
}
