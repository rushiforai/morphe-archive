package io.github.nekoouo.extension.netflix.dualsubs;

import org.junit.Test;
import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserFactory;

import java.io.StringReader;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class TtmlParserTest {

    private static SubtitleTimeline parseWithKxml(String xml) throws Exception {
        XmlPullParserFactory factory = XmlPullParserFactory.newInstance(
                "org.kxml2.io.KXmlParser,org.kxml2.io.KXmlSerializer", null);
        factory.setNamespaceAware(true);
        XmlPullParser parser = factory.newPullParser();
        parser.setInput(new StringReader(xml));
        return TtmlParser.parseWith(parser);
    }

    @Test
    public void parsesNetflixTickRateAndFiltersJapaneseRuby() throws Exception {
        String xml = "<?xml version=\"1.0\" encoding=\"utf-8\"?>\n"
                + "<tt xmlns=\"http://www.w3.org/ns/ttml\" "
                + "xmlns:ttp=\"http://www.w3.org/ns/ttml#parameter\" "
                + "xmlns:tts=\"http://www.w3.org/ns/ttml#styling\" "
                + "ttp:tickRate=\"10000000\">\n"
                + "  <body><div>\n"
                + "    <p begin=\"123450000t\" end=\"153450000t\">"
                + "      <span tts:ruby=\"container\">"
                + "        <span tts:ruby=\"base\">東京</span>"
                + "        <span tts:ruby=\"text\"><span>とう</span>きょう</span>"
                + "      </span>に行く<br/><span>明日</span>"
                + "    </p>\n"
                + "    <p begin=\"200000000t\" dur=\"15000000t\"><span>Second</span></p>\n"
                + "  </div></body>\n"
                + "</tt>";

        SubtitleTimeline tl = parseWithKxml(xml);
        assertEquals(2, tl.size());
        assertEquals("東京に行く\n明日", tl.getTextAt(12345L));
        assertEquals("東京に行く\n明日", tl.getTextAt(15344L));
        assertEquals("", tl.getTextAt(15345L));
        assertEquals("Second", tl.getTextAt(20500L));
        assertEquals("", tl.getTextAt(21500L));
    }

    @Test
    public void parsesClockFrameRateAndOffsetTimes() throws Exception {
        String xml = "<tt xmlns=\"http://www.w3.org/ns/ttml\" "
                + "xmlns:ttp=\"http://www.w3.org/ns/ttml#parameter\" "
                + "ttp:frameRate=\"25\">\n"
                + "  <body><div>\n"
                + "    <p begin=\"00:00:01:12\" end=\"00:00:02:13\">Frame cue</p>\n"
                + "    <p begin=\"12.34s\" dur=\"1200ms\">Offset s/ms</p>\n"
                + "    <p begin=\"1.5m\" end=\"92s\">Offset m</p>\n"
                + "    <p begin=\"00:02:00.500\" end=\"00:02:03.000\">Clock cue</p>\n"
                + "  </div></body>\n"
                + "</tt>";

        SubtitleTimeline tl = parseWithKxml(xml);
        assertEquals(4, tl.size());
        assertEquals("Frame cue", tl.getTextAt(1500L));
        assertEquals("Offset s/ms", tl.getTextAt(12500L));
        assertEquals("", tl.getTextAt(13600L));
        assertEquals("Offset m", tl.getTextAt(90500L));
        assertEquals("Clock cue", tl.getTextAt(121000L));
    }

    @Test
    public void preservesNestedDivOffsetsAndParsesCdata() throws Exception {
        String xml = "<tt xmlns=\"http://www.w3.org/ns/ttml\">\n"
                + "  <body begin=\"10s\">\n"
                + "    <div begin=\"5s\">\n"
                + "      <div begin=\"2s\">\n"
                + "        <p begin=\"1s\" end=\"3s\"><![CDATA[Inner <CDATA> text]]></p>\n"
                + "      </div>\n"
                + "      <p begin=\"4s\" end=\"6s\">Outer after inner</p>\n"
                + "    </div>\n"
                + "    <p begin=\"1s\" end=\"2s\">Body level</p>\n"
                + "  </body>\n"
                + "</tt>";

        SubtitleTimeline tl = parseWithKxml(xml);
        assertEquals(3, tl.size());
        // Body level: 10 + 1 = 11s..12s
        assertEquals("Body level", tl.getTextAt(11500L));
        // Inner nested div: 10 + 5 + 2 + 1 = 18s..20s
        assertEquals("Inner <CDATA> text", tl.getTextAt(18500L));
        // Outer div after inner closed must stay at 10 + 5 = 15s (NOT reset to 10s!): 19s..21s
        assertEquals("Outer after inner", tl.getTextAt(20500L));
        assertEquals("Inner <CDATA> text\nOuter after inner", tl.getTextAt(19500L));
    }

    @Test
    public void returnsEmptyForBlankOrMalformedXml() {
        assertTrue(TtmlParser.parse(null).isEmpty());
        assertTrue(TtmlParser.parse("").isEmpty());
        assertTrue(TtmlParser.parse("<tt><body><p>unclosed").isEmpty());
        assertEquals(12345L, TtmlParser.parseTimeMs("123450000t", 10_000_000.0, 24.0));
        assertEquals(2000L, TtmlParser.parseTimeMs("48f", 1.0, 24.0));
        assertEquals(90_000L, TtmlParser.parseTimeMs("1.5m", 1.0, 24.0));
    }
}
