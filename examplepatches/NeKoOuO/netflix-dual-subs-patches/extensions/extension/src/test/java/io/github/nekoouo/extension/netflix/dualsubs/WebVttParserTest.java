package io.github.nekoouo.extension.netflix.dualsubs;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class WebVttParserTest {

    @Test
    public void parsesStandardHeaderCueSettingsTagsAndEntities() {
        String vtt = "\uFEFFWEBVTT - Sample\n"
                + "X-TIMESTAMP-MAP=MPEGTS:0,LOCAL:00:00:00.000\n\n"
                + "NOTE This is a comment\n"
                + "spanning two lines\n\n"
                + "STYLE\n"
                + "::cue { color: white; }\n\n"
                + "REGION\n"
                + "id:top\n\n"
                + "1\n"
                + "00:00:01.250 --> 00:00:03.500 align:start position:10%\n"
                + "<v Speaker>Hello <i>&lt;world&gt;</i> &amp; &quot;friends&quot;!</v>\n"
                + "Line&nbsp;2 &#x3042; &#65;\n\n"
                + "01:02,500 --> 01:05.000\n"
                + "Short timestamp with comma\n";

        SubtitleTimeline tl = WebVttParser.parse(vtt);
        assertEquals(2, tl.size());
        assertEquals("Hello <world> & \"friends\"!\nLine\u00A02 あ A", tl.getTextAt(1500L));
        assertEquals("Short timestamp with comma", tl.getTextAt(63000L));
        assertEquals("", tl.getTextAt(65000L));
    }

    @Test
    public void handlesDoubleEscapedAmpersandAndInvalidInput() {
        assertTrue(WebVttParser.parse(null).isEmpty());
        assertTrue(WebVttParser.parse("").isEmpty());
        assertTrue(WebVttParser.parse("WEBVTT\n\n").isEmpty());

        String vtt = "WEBVTT\n\n"
                + "00:00:00.000 --> 00:00:02.000\n"
                + "&amp;lt;literal&amp;gt;\n";
        SubtitleTimeline tl = WebVttParser.parse(vtt);
        assertEquals("&lt;literal&gt;", tl.getTextAt(500L));
    }

    @Test
    public void ignoresInvalidOrZeroDurationCues() {
        String vtt = "WEBVTT\n\n"
                + "00:00:05.000 --> 00:00:05.000\n"
                + "Zero duration\n\n"
                + "00:00:06.000 --> 00:00:04.000\n"
                + "Backwards\n\n"
                + "00:00:10.000 --> 00:00:12.000\n"
                + "Valid cue\n";
        SubtitleTimeline tl = WebVttParser.parse(vtt);
        assertEquals(1, tl.size());
        assertEquals("Valid cue", tl.getTextAt(10500L));
    }
}
