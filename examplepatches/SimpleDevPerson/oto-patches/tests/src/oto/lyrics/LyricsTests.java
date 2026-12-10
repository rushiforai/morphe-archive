package oto.lyrics;

import java.util.List;
import javax.xml.parsers.DocumentBuilderFactory;
import org.xml.sax.InputSource;
import java.io.StringReader;
import oto.lyrics.LyricsOrder.Source;

public final class LyricsTests {
    private LyricsTests() {}

    public static int run() throws Exception {
        check(Source.values().length == 14, "Built-in Mornye catalog");
        check(LyricsOrder.read(LyricsOrder.DEFAULT).equals(
                List.of(Source.APPLE, Source.LRC_RED, Source.ZARZ, Source.LYRICS_PLUS, Source.LRCLIB)), "Default priority");
        check(LyricsOrder.read("").isEmpty(), "All sources disabled");
        check(LyricsOrder.read("LRCLIB,OLD,APPLE,LRCLIB").equals(List.of(Source.LRCLIB, Source.APPLE)), "Saved priority");
        check(LyricsOrder.write(List.of(Source.BETTER, Source.KUGOU)).equals("BETTER,KUGOU"), "Save selected providers");
        check(LyricsFormats.normalize("[00:01.00]Buongiorno").equals("[00:01.00]Buongiorno"), "Line sync preserved");
        check(LyricsFormats.normalize("Un testo\nSenza durata").equals("Un testo\nSenza durata"), "Plain text preserved");
        check(LyricsFormats.normalize("<!DOCTYPE tt><tt><p>Unsafe</p></tt>").isEmpty(), "Reject document types");
        check(LyricsFormats.normalize("<html><p>Maintenance</p></html>").isEmpty(), "Reject HTML errors");
        String enhanced = LyricsFormats.normalize("[00:01.00]<00:01.00>Uno & <00:01.50>due<00:02.03>");
        var parsed = DocumentBuilderFactory.newInstance().newDocumentBuilder()
                .parse(new InputSource(new StringReader(enhanced)));
        var words = parsed.getElementsByTagName("span");
        check(words.getLength() == 2, "Two word spans in eLRC conversion");
        check(words.item(0).getTextContent().equals("Uno & "), "XML preserves escaped text and spaces");
        check(words.item(1).getAttributes().getNamedItem("begin").getNodeValue().equals("00:00:01.500"), "Exact word start");
        check(words.item(1).getAttributes().getNamedItem("end").getNodeValue().equals("00:00:02.030"), "Exact word end");
        String netease = LyricsFormats.yrc("[1000,1030](1000,500,0)Uno (1500,530,0)due");
        check(netease.equals(enhanced.replace("Uno &amp; ", "Uno ").replace("00:00:03.030", "00:00:02.030")),
                "NetEase relative line duration and word timings");
        check(LyricsFormats.normalize(netease).equals(netease), "TTML preserved");
        return 15;
    }

    private static void check(boolean passed, String label) {
        if (!passed) throw new AssertionError(label);
    }
}
