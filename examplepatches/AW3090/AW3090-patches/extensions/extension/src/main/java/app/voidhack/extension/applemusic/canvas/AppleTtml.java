package app.voidhack.extension.applemusic.canvas;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

/** Đọc TTML của Apple thành các dòng; giữ mốc từng chữ nếu nguồn có. */
final class AppleTtml {
    static List<Lyrics.Line> parse(String ttml) throws Exception {
        List<Lyrics.Line> lines = new ArrayList<>();
        if (ttml.isEmpty() || ttml.contains("<!DOCTYPE")) return lines;
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setNamespaceAware(true);
        NodeList paragraphs = factory.newDocumentBuilder()
            .parse(new ByteArrayInputStream(ttml.getBytes(StandardCharsets.UTF_8)))
            .getElementsByTagNameNS("*", "p");
        long previousEnd = -1;
        for (int i = 0; i < paragraphs.getLength(); i++) {
            Element p = (Element) paragraphs.item(i);
            if (!p.hasAttribute("begin")) continue;
            StringBuilder text = new StringBuilder();
            List<long[]> words = new ArrayList<>();
            collect(p, text, words);
            String line = text.toString().trim();
            if (line.isEmpty()) continue;
            long begin = time(p.getAttribute("begin"));
            // Đoạn nhạc dạo dài thì hiện ♪ thay vì giữ câu cũ.
            if (previousEnd >= 0 && begin - previousEnd > 4000) lines.add(new Lyrics.Line(previousEnd, ""));
            lines.add(new Lyrics.Line(begin, line, words.isEmpty() ? null : words));
            previousEnd = p.hasAttribute("end") ? time(p.getAttribute("end")) : -1;
        }
        return lines;
    }

    // Mỗi phần tử words là {mốc bắt đầu, số ký tự của dòng tính đến hết chữ đó}.
    private static void collect(Node node, StringBuilder text, List<long[]> words) {
        for (Node child = node.getFirstChild(); child != null; child = child.getNextSibling()) {
            if (child.getNodeType() == Node.TEXT_NODE) {
                String s = child.getNodeValue().replaceAll("\\s+", " ");
                if (text.length() == 0 || text.charAt(text.length() - 1) == ' ') s = s.replaceAll("^ ", "");
                text.append(s);
            } else if (child instanceof Element) {
                Element e = (Element) child;
                // Bỏ giọng bè để một dòng ngắn gọn.
                if ("x-bg".equals(e.getAttributeNS("http://www.w3.org/ns/ttml#metadata", "role"))) continue;
                collect(e, text, words);
                if (e.hasAttribute("begin")) words.add(new long[]{time(e.getAttribute("begin")), text.length()});
            }
        }
    }

    private static long time(String value) {
        double seconds = 0;
        for (String part : value.replace("s", "").split(":")) seconds = seconds * 60 + Double.parseDouble(part);
        return Math.round(seconds * 1000);
    }
}
