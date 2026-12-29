package app.voidhack.extension.applemusic.lyrics;

import org.junit.Test;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

import static app.voidhack.extension.applemusic.lyrics.LrclibModels.LyricsSource;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class LocalTtmlLyricsTest {
    private static final String TT = "http://www.w3.org/ns/ttml";
    private static final String TTM = "http://www.w3.org/ns/ttml#metadata";
    private static final String AM = "http://music.apple.com/lyric-ttml-internal";
    private static final String HEADER = "<?xml version='1.0'?><!-- local export -->"
            + "<t:tt xmlns:t='" + TT + "' xmlns:m='" + TTM + "' xmlns:a='" + AM + "' xml:lang='ja'>";
    private static final String WORD = HEADER.replace("xml:lang='ja'", "xml:lang='ja' a:timing='Word'")
            + "<t:head><t:metadata><m:agent xml:id='v2' type='person'><m:name>Singer</m:name></m:agent>"
            + "<a:iTunesMetadata><a:translations><a:translation xml:lang='en'><a:text for='L1'>Night</a:text>"
            + "</a:translation></a:translations><a:transliterations><a:transliteration xml:lang='ja-Latn'>"
            + "<a:text for='L1'><a:span begin='1s' end='2.5s'>yoru</a:span></a:text>"
            + "</a:transliteration></a:transliterations></a:iTunesMetadata></t:metadata></t:head>"
            + "<t:body dur='2.5s'><t:div begin='00:01.000' end='2.500'>"
            + "<t:p a:key='L1' m:agent='v2' begin='1s' end='2.500'>"
            + "<t:span begin='1000ms' end='2s'>夜</t:span><t:span m:role='x-bg'>"
            + "<t:span begin='00:00:02.000' end='2.5s'>(oh)</t:span></t:span></t:p>"
            + "</t:div></t:body></t:tt>";

    @Test
    public void recognizesTtmlByExtensionOrRootWithoutInterceptingLrc() {
        assertTrue(LocalTtmlLyrics.isCandidate("invalid.TTML", ""));
        assertTrue(LocalTtmlLyrics.isCandidate("export.xml", "\uFEFF" + WORD));
        assertTrue(LocalTtmlLyrics.isCandidate(null, "<!DOCTYPE t:tt SYSTEM 'forbidden'>" + WORD));
        assertFalse(LocalTtmlLyrics.isCandidate("song.lrc", "<00:01.10>Hello <00:02.00>world"));
        assertFalse(LocalTtmlLyrics.isCandidate(null, "<tonight>\nSing <tt>"));
        assertFalse(LocalTtmlLyrics.isCandidate("other.xml", "<?xml version='1.0'?><root><tt/></root>"));
    }

    @Test
    public void previewsLyricsAndPassesTheOriginalWordDocumentToApple() {
        LocalTtmlLyrics lyrics = LocalTtmlLyrics.parse("\uFEFF" + WORD);
        assertNotNull(lyrics);
        assertEquals("夜 (oh)", lyrics.previewText);
        LrclibParser.TtmlResult result = lyrics.render(0);
        assertEquals(WORD, result.ttml);
        assertEquals(WORD, result.baseTtml);
        assertEquals(LyricsSource.LOCAL_WORD, result.sourceType);
        assertEquals(1, result.lineCount);
        assertTrue(result.hasWordTiming);
    }

    @Test
    public void offsetsAbsoluteClocksIncludingTimedReadingsAndPreservesVocalParts() throws Exception {
        LocalTtmlLyrics lyrics = LocalTtmlLyrics.parse(WORD);
        Document doc = OfficialLyricsTtml.parse(lyrics.render(500).ttml);
        assertEquals("00:03.000", first(doc, TT, "body").getAttribute("dur"));
        assertEquals("00:01.500", first(doc, TT, "div").getAttribute("begin"));
        Element p = first(doc, TT, "p");
        assertEquals("00:03.000", p.getAttribute("end"));
        assertEquals("v2", p.getAttributeNS(TTM, "agent"));
        assertEquals("v2", first(doc, TTM, "agent").getAttribute("xml:id"));
        assertEquals("L1", p.getAttributeNS(AM, "key"));
        assertEquals("00:01.500", first(doc, TT, "span").getAttribute("begin"));
        Element backing = (Element) p.getLastChild();
        assertEquals("x-bg", backing.getAttributeNS(TTM, "role"));
        assertEquals("00:02.500", ((Element) backing.getFirstChild()).getAttribute("begin"));
        assertEquals("00:03.000", first(doc, AM, "span").getAttribute("end"));
        assertEquals("Night", first(doc, AM, "translation").getTextContent());
        assertEquals("L1", first(doc, AM, "text").getAttribute("for"));

        Document early = OfficialLyricsTtml.parse(lyrics.render(-2500).ttml);
        assertEquals("00:00.000", first(early, TT, "p").getAttribute("begin"));
        assertEquals("00:00.001", first(early, TT, "p").getAttribute("end"));
        assertEquals(WORD, lyrics.render(0).ttml);
    }

    @Test
    public void keepsDurationBasedLinesInsideTheBodyWhenAnOffsetClipsOrExtendsThem() throws Exception {
        LocalTtmlLyrics lyrics = LocalTtmlLyrics.parse(HEADER
                + "<t:body dur='3s'><t:div><t:p begin='1s' dur='2s'>Part</t:p>"
                + "</t:div></t:body></t:tt>");
        Document later = OfficialLyricsTtml.parse(lyrics.render(1000).ttml);
        assertEquals("00:04.000", first(later, TT, "body").getAttribute("dur"));
        assertEquals("2s", first(later, TT, "p").getAttribute("dur"));
        Document earlier = OfficialLyricsTtml.parse(lyrics.render(-2000).ttml);
        assertEquals("00:00.000", first(earlier, TT, "p").getAttribute("begin"));
        assertEquals("00:01.000", first(earlier, TT, "p").getAttribute("dur"));
    }

    @Test
    public void infersTimingFromPublicAppleDeliveryLyricsAndIgnoresEmptyParagraphs() {
        String publicDoc = "<tt xmlns='" + TT + "' xmlns:i='http://itunes.apple.com/lyric-ttml-extensions'>"
                + "<body><div i:song-part='Verse'><p begin='01:02.300' end='01:03.000'>Duet &amp; chorus</p>"
                + "<p>  </p><p>Next verse</p></div></body></tt>";
        LocalTtmlLyrics lines = LocalTtmlLyrics.parse(publicDoc);
        assertEquals(LyricsSource.LOCAL_LINE, lines.sourceType);
        assertEquals(2, lines.lineCount);
        assertEquals("Duet & chorus\nNext verse", lines.previewText);
        String plain = HEADER + "<t:body><t:div><t:p>Plain lyrics</t:p></t:div></t:body></t:tt>";
        LocalTtmlLyrics lyrics = LocalTtmlLyrics.parse(plain);
        assertEquals(LyricsSource.LOCAL_PLAIN, lyrics.sourceType);
        assertEquals(plain, lyrics.render(5000).ttml);
    }

    @Test
    public void importsPublicBeatTimingThroughTheLocalFilePath() throws Exception {
        String ns = "http://itunes.apple.com/lyric-ttml-extensions";
        String xml = "<tt xmlns='" + TT + "' xmlns:itunes='" + ns + "'><body><div>"
                + "<p begin='00:01.000' end='00:02.000'><span begin='00:01.000' end='00:02.000'>Sing</span></p>"
                + "</div></body></tt>";
        LrclibParser.PreparedRecord prepared = LocalLrcParser.prepare("song.xml", xml, 30, false, false);
        assertEquals(1, prepared.lineCount());
        LrclibParser.TtmlResult result = LrclibParser.renderPrepared(prepared, 0, null, null);
        assertEquals(LyricsSource.LOCAL_WORD, result.sourceType);
        Document rendered = OfficialLyricsTtml.parse(result.ttml);
        assertEquals("Word", rendered.getDocumentElement().getAttributeNS(ns, "timing"));
        assertEquals("00:01.000", first(rendered, TT, "span").getAttribute("begin"));
    }

    @Test
    public void rejectsBrokenTtmlInsteadOfFallingBackToPlainLyrics() {
        assertEquals(0, LocalLrcParser.prepare("song.ttml", "incomplete file", 20, true, false).lineCount());
        assertEquals(0, LocalLrcParser.prepare(null, "<tt xmlns='" + TT + "'><body>", 20, true, false).lineCount());
        assertEquals(LyricsSource.LOCAL_PLAIN, LocalLrcParser.prepare("song.txt", "plain lyrics", 20, true, false).sourceType);
    }

    @Test
    public void stripsFormattingIndentationFromLyricsAndHonorsXmlSpace() throws Exception {
        String body = "<t:body><t:div><t:p>\n  <t:span>Two</t:span> \n  <t:span>words</t:span>\n</t:p></t:div></t:body></t:tt>";
        String xml = HEADER + body;
        Document display = OfficialLyricsTtml.parse(LocalTtmlLyrics.parse(xml).render(0).ttml);
        assertEquals("Two words", first(display, TT, "p").getTextContent());
        String preserved = HEADER + body.replace("<t:div>", "<t:div xml:space='preserve'>");
        assertEquals(preserved, LocalTtmlLyrics.parse(preserved).render(0).ttml);
    }

    @Test
    public void rejectsMalformedUnsupportedOrEmptyDocumentsAndEntityDeclarations() {
        String valid = "<tt xmlns='" + TT + "'><body><div><p>hello</p></div></body></tt>";
        assertNull(LocalTtmlLyrics.parse(valid.replace("hello", " \n ")));
        assertNull(LocalTtmlLyrics.parse(valid.replace(TT, "urn:other")));
        assertNull(LocalTtmlLyrics.parse(valid.replace("</body>", "")));
        assertNull(LocalTtmlLyrics.parse(valid.replace("<p>", "<p begin='bogus'>")));
        assertNull(LocalTtmlLyrics.parse(valid.replace("<p>", "<p begin='2s' end='1s'>")));
        assertNull(LocalTtmlLyrics.parse("<!DOCTYPE tt SYSTEM 'file:///invalid'>" + valid));
        assertNull(LocalTtmlLyrics.parse("<!DOCTYPE tt [<!ENTITY local 'injected'>]>"
                + valid.replace("hello", "&local;")));
    }

    private static Element first(Document doc, String ns, String name) {
        return (Element) doc.getElementsByTagNameNS(ns, name).item(0);
    }
}
