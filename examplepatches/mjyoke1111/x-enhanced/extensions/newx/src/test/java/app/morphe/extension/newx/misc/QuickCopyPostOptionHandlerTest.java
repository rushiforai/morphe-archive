package app.morphe.extension.newx.misc;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Test;

public final class QuickCopyPostOptionHandlerTest {

    @Test
    public void formatsSingleLinePostAsMarkdown() {
        assertEquals(
                "> Hello world!\n\u2014 [@alice](https://x.com/alice/status/12345)",
                QuickCopyPostOptionHandler.formatAsMarkdown(
                        "Hello world!",
                        "alice",
                        "https://x.com/alice/status/12345"
                )
        );
    }

    @Test
    public void formatsMultiLinePostPreservingBlankQuoteLines() {
        assertEquals(
                "> First line\n>\n> Third line\n\u2014 [@alice](https://fxtwitter.com/alice/status/42)",
                QuickCopyPostOptionHandler.formatAsMarkdown(
                        "  First line\r\n\r\nThird line  ",
                        "@alice",
                        "https://fxtwitter.com/alice/status/42"
                )
        );
    }

    @Test
    public void stripsRepeatedLeadingAtSignsAndHandlesMissingMetadata() {
        assertEquals(
                "> Quote\n\u2014 [@bob](https://x.com/bob/status/9)",
                QuickCopyPostOptionHandler.formatAsMarkdown("Quote", "@@bob", "https://x.com/bob/status/9")
        );
        assertEquals(
                "> Quote\n\u2014 [https://x.com/i/status/9](https://x.com/i/status/9)",
                QuickCopyPostOptionHandler.formatAsMarkdown("Quote", null, "https://x.com/i/status/9")
        );
        assertEquals(
                "> Quote\n\u2014 @bob",
                QuickCopyPostOptionHandler.formatAsMarkdown("Quote", "bob", null)
        );
        assertEquals(
                "> Quote",
                QuickCopyPostOptionHandler.formatAsMarkdown("Quote", null, null)
        );
    }

    @Test
    public void buildsPostUrlWithAndWithoutHandle() {
        assertEquals(
                "https://x.com/alice/status/12345",
                QuickCopyPostOptionHandler.buildPostUrl("@alice", "12345")
        );
        assertEquals(
                "https://x.com/i/status/12345",
                QuickCopyPostOptionHandler.buildPostUrl(null, "12345")
        );
        assertNull(QuickCopyPostOptionHandler.buildPostUrl("alice", "   "));
        assertNull(QuickCopyPostOptionHandler.buildPostUrl("alice", null));
    }

    @Test
    public void extractsPostTextPreferringNotePostThenGetterThenToString() {
        Object notePostHolder = new Object() {
            @SuppressWarnings("unused")
            public String getText() {
                return "truncated text";
            }

            @Override
            public String toString() {
                return "UrtTimelinePost(notePost=NotePost(text=Full long-form note text), text=truncated text)";
            }
        };
        assertEquals("Full long-form note text", QuickCopyPostOptionHandler.extractPostText(notePostHolder));

        Object getterPost = new Object() {
            @SuppressWarnings("unused")
            public String getText() {
                return "  From getter  ";
            }

            @Override
            public String toString() {
                return "UrtTimelinePost(id=1)";
            }
        };
        assertEquals("From getter", QuickCopyPostOptionHandler.extractPostText(getterPost));

        Object dumpOnlyPost = new Object() {
            @Override
            public String toString() {
                return "UrtTimelinePost(id=1, text=From toString dump, lang=en)";
            }
        };
        assertEquals("From toString dump", QuickCopyPostOptionHandler.extractPostText(dumpOnlyPost));
        assertNull(QuickCopyPostOptionHandler.extractPostText(null));
    }
}
