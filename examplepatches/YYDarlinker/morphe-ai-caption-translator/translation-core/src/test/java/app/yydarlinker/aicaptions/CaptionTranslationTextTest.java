package app.yydarlinker.aicaptions;

import static app.yydarlinker.aicaptions.CaptionTranslationText.Origin.*;
import static app.yydarlinker.aicaptions.CaptionTranslationText.normalize;
import static org.junit.Assert.*;

import org.junit.Test;

public class CaptionTranslationTextTest {
    @Test public void wordBoundariesAreNotInferredInsideWords() {
        assertEquals("foobar", normalize("", "foo<b>bar</b>", API));
        assertEquals("中文foo bar字幕", normalize("", "中<br>文<br/>foo<BR />bar<br>字幕", API));
        assertEquals("one two", normalize("", "one<br> two", API));
    }

    @Test public void protectOriginalTagNamesAndTechnicalContent() {
        String source = "Use &lt;B&gt; here";
        assertEquals("用<b>表示粗体", normalize(source, "用<b>表示<i>粗体</i>", API));
        String code = "List<String> <div> a < b && b > c <3";
        assertEquals(code, normalize("", code, API));
        assertEquals("用<b>表示粗体", normalize("", "用<b>表示粗体", API));
        assertEquals("用粗体", normalize("", "用<b>粗体</b>", API_CACHE));
    }

    @Test public void entitiesAreStableAcrossCacheReplay() {
        String raw = "&amp;lt;b&amp;gt;&amp;quot;Hi&#x22;&nbsp;&amp; &#39;你&apos;&lt;/b&gt;";
        String text = normalize("", raw, API);
        assertEquals("\"Hi\" & '你'", text);
        assertEquals(text, normalize("", text, API_CACHE));
        assertEquals("Hi", normalize("", "&#38;lt;b&#38;gt;Hi</b>", API));
        String deep = "&amp;amp;amp;amp;quot;";
        assertEquals(deep, normalize("", deep, API_CACHE));
        assertEquals("&#xD800;&#1114112;&#0;", normalize("", "&#xD800;&#1114112;&#0;", API));
    }

    @Test public void countersAreAggregatedWithoutText() {
        CaptionTranslationText.clearDiagnostics();
        normalize("", "<i>private</i>&amp;quot;", API);
        String report = CaptionTranslationText.diagnostics();
        assertTrue(report.contains("origin=API changed=1 tags=2 entities=2 nested=1"));
        assertFalse(report.contains("private"));
        CaptionTranslationText.clearDiagnostics();
        assertEquals("", CaptionTranslationText.diagnostics());
    }
}
