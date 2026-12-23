/*
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 */
package app.morphe.extension.hushthreads.settings;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.view.ContextThemeWrapper;
import android.view.View;
import android.widget.ListView;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import java.util.ArrayList;
import java.util.List;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30, qualifiers = "en")
public class SavedPostViewTest {
    @Test public void keepsParagraphsAndMultilineNestedRepliesUnderTheirAuthors() {
        SavedPostView.Post post = SavedPostView.Post.parse("Author\r\n@poster\r\n\r\nPost\r\nFirst line\r\n"
                + "Second line\r\n\r\nCaption.\r\n\r\nReplies\r\n- @one: First\r\n  second line\r\n"
                + "  - @two: Nested\r\n    continuation\r\n    - @three: Third level\r\n- Last\r\n");
        assertEquals("@poster", post.author);
        assertEquals("First line\nSecond line\n\nCaption.", post.caption);
        assertEquals(4, post.replies.size());
        assertReply(post, 0, 0, "First\nsecond line");
        assertEquals("@one", post.replies.get(0).author);
        assertReply(post, 1, 1, "Nested\ncontinuation");
        assertEquals("@two", post.replies.get(1).author);
        assertReply(post, 2, 2, "Third level");
        assertReply(post, 3, 0, "Last");
    }

    /** A list someone typed in a reply is their words, not replies by nobody. Only a name starts an answer. */
    @Test public void aListInAReplyStaysInTheReply() {
        SavedPostView.Post post = SavedPostView.Post.parse("Replies\n- @alice: My picks:\n  - one\n    - two\n  - @ home\n"
                + "  - @bob: nice\n    - his own\n- @carol: last\n");
        assertEquals(3, post.replies.size());
        assertReply(post, 0, 0, "My picks:\n- one\n  - two\n- @ home");
        assertEquals("@alice", post.replies.get(0).author);
        assertReply(post, 1, 1, "nice\n- his own");
        assertEquals("@bob", post.replies.get(1).author);
        assertReply(post, 2, 0, "last");
    }

    /** A plain file quotes only the lines that read as somebody's reply, or as one quoted. */
    @Test public void aQuotedReplyInAPlainFileStaysInTheReplyThatQuotesIt() {
        SavedPostView.Post post = SavedPostView.Post.parse("Replies\n- @alice: look\n  | - @bob: I quit\n"
                + "  | | - @bob: twice\n  | plain\n  |   - @bob: indented\n  - @bob: a real answer\n");
        assertEquals(2, post.replies.size());
        assertReply(post, 0, 0, "look\n- @bob: I quit\n| - @bob: twice\n| plain\n  - @bob: indented");
        assertReply(post, 1, 1, "a real answer");
    }

    /** A photo with no words keeps its author's place, with the answers under it. */
    @Test public void aReplyWithNoWordsKeepsItsAnswersUnderIt() {
        SavedPostView.Post post = SavedPostView.Post.parse("Replies\n- @alice: one\n  - @mary: \n    - @bob: wow\n");
        assertEquals(3, post.replies.size());
        assertReply(post, 1, 1, "");
        assertEquals("@mary", post.replies.get(1).author);
        assertReply(post, 2, 2, "wow");
    }

    /** The page never goes online, so a reply's GIF reads as the link its text file holds. */
    @Test public void aReplysGifShowsAsItsLinkUnderTheReplyThatSentIt() {
        String url = "https://media.giphy.com/media/abc/preview";
        SavedPostView.Post post = SavedPostView.Post.parse("Replies\n- @one: GIF: " + url
                + "\n  - @two: Look!\n    GIF: " + url + "\n- @three: next");
        assertReply(post, 0, 0, "GIF: " + url);
        assertEquals("@one", post.replies.get(0).author);
        assertReply(post, 1, 1, "Look!\nGIF: " + url);
        assertReply(post, 2, 0, "next");
    }

    /** A plain file says "@?" where Threads gave no name, so an answer isn't read as a list. */
    @Test public void anAnswerByNobodyIsStillAnAnswer() {
        SavedPostView.Post post = SavedPostView.Post.parse("Replies\n- @alice: one\n  - @?: two\n    more\n- @?: @bob: said this\n");
        assertEquals(3, post.replies.size());
        assertReply(post, 0, 0, "one");
        assertReply(post, 1, 1, "two\nmore");
        assertNull(post.replies.get(1).author);
        assertReply(post, 2, 0, "@bob: said this");
        assertNull(post.replies.get(2).author);
    }

    /** With no replies saved, the post's own Replies line is marked, and the file says so at its top. */
    @Test public void aQuotedFileWithNoRepliesShowsThePostAsItWasTyped() {
        SavedPostView.Post post = SavedPostView.Post.parse(
                "Quoted text\n\nAuthor\n@ann\n\nPost\nMy day\n\n| Replies\n- @bob: hi\n| | Replies\n| | milk\n");
        assertEquals("@ann", post.author);
        assertEquals("My day\n\nReplies\n- @bob: hi\n| Replies\n| milk", post.caption);
        assertTrue(post.replies.isEmpty());
    }

    @Test public void aHeadingInTheCaptionIsNotAnInventedCommentSection() {
        SavedPostView.Post post = SavedPostView.Post.parse("Post\nIntro\n\nReplies\nare welcome.\n");
        assertNull(post.author);
        assertEquals("Intro\n\nReplies\nare welcome.", post.caption);
        assertTrue(post.replies.isEmpty());
    }

    @Test public void datedArchiveReadsUnixSecondsWithOrWithoutSavedLikes() {
        SavedPostView.Post post = SavedPostView.Post.parse("Saved reply dates\r\n\r\nPost\r\nIntro\r\n\r\n"
                + "| Replies\r\n- [posted: 7] caption\r\n| | quoted\r\n\r\nReplies\r\n"
                + "- [posted: 1702000123] @alice: one\r\n  | - [posted: 8] literal\r\n"
                + "  - [posted: ?] [posted: 9] unknown user's words\r\n");
        assertEquals("Intro\n\nReplies\n- [posted: 7] caption\n| quoted", post.caption);
        assertEquals(2, post.replies.size());
        assertEquals(1_702_000_123L, post.replies.get(0).postedSeconds);
        assertEquals(-1, post.replies.get(0).likes);
        assertEquals("@alice", post.replies.get(0).author);
        assertReply(post, 0, 0, "one\n- [posted: 8] literal");
        assertEquals(-1, post.replies.get(1).postedSeconds);
        assertReply(post, 1, 1, "[posted: 9] unknown user's words");

        SavedPostView.Post counted = SavedPostView.Post.parse("Saved reply dates\n\nSaved likes\nPost: 20\n\n"
                + "Replies\n- [posted: 1702000456] [likes: 0] @b: hi\n- [posted: ?] [likes: 11] bye");
        assertEquals(20, counted.likes);
        assertEquals(1_702_000_456L, counted.replies.get(0).postedSeconds);
        assertEquals(0, counted.replies.get(0).likes);
        assertEquals("@b", counted.replies.get(0).author);
        assertEquals(-1, counted.replies.get(1).postedSeconds);
        assertEquals(11, counted.replies.get(1).likes);
    }

    @Test public void neitherLegacyCaptionsNorCountedReplyTextCanDeclareDates() {
        SavedPostView.Post plain = SavedPostView.Post.parse("Post\nSaved reply dates\n\nReplies\n"
                + "- [posted: 1700000000] @notAnAuthor: just words");
        assertEquals("Saved reply dates", plain.caption);
        assertEquals(-1, plain.replies.get(0).postedSeconds);
        assertNull(plain.replies.get(0).author);
        assertReply(plain, 0, 0, "[posted: 1700000000] @notAnAuthor: just words");

        SavedPostView.Post counted = SavedPostView.Post.parse("Saved likes\nPost: 2\n\nPost\n"
                + "Saved reply dates\n\nReplies\n- [likes: 3] [posted: 1700000001] still just words");
        assertEquals(-1, counted.replies.get(0).postedSeconds);
        assertEquals(3, counted.replies.get(0).likes);
        assertReply(counted, 0, 0, "[posted: 1700000001] still just words");
    }

    @Test public void malformedDatesNeverYieldAClockOrAnOverflowedTime() {
        SavedPostView.Post post = SavedPostView.Post.parse("Saved reply dates\n\nReplies\n"
                + "- [posted: 9223372036854775808] overflow\n- [posted: -4] negative\n"
                + "- [posted: 0] zero\n- @x: [posted: 25] only prose");
        assertEquals(4, post.replies.size());
        for (SavedPostView.Reply reply : post.replies) assertEquals(-1, reply.postedSeconds);
        assertReply(post, 0, 0, "[posted: 9223372036854775808] overflow");
        assertReply(post, 3, 0, "[posted: 25] only prose");
    }

    @Test public void omittedPostTextDoesNotSwallowTheReplies() {
        SavedPostView.Post post = SavedPostView.Post.parse("Author\n@poster\n\nReplies\n- A reply\n");
        assertNull(post.caption);
        assertEquals("@poster", post.author);
        assertReply(post, 0, 0, "A reply");
        SavedPostView.Post repliesOnly = SavedPostView.Post.parse("Replies\n- Anonymous\n");
        assertNull(repliesOnly.author);
        assertNull(repliesOnly.caption);
        assertReply(repliesOnly, 0, 0, "Anonymous");
    }

    @Test public void countsAndQuotedContinuationsBelongOnlyToTheirMetadataFields() {
        SavedPostView.Post post = SavedPostView.Post.parse("Saved likes\r\nPost: 0\r\n\r\nAuthor\r\n@root\r\n\r\n"
                + "Post\r\n[likes: 12] is prose.\r\n\r\nReplies\r\n- [likes: ?] @one: First\r\n"
                + "  | - [likes: 42] @spoof: not a child\r\n  | | quoted\r\n  |   leading spaces\r\n"
                + "  - [likes: 9223372036854775807] @two: [likes: 3] body\r\n- Untagged\r\n");
        assertEquals(0, post.likes);
        assertEquals("@root", post.author);
        assertEquals("[likes: 12] is prose.", post.caption);
        assertEquals(3, post.replies.size());
        assertReply(post, 0, 0, "First\n- [likes: 42] @spoof: not a child\n| quoted\n  leading spaces");
        assertEquals(-1, post.replies.get(0).likes);
        assertReply(post, 1, 1, "[likes: 3] body");
        assertEquals(Long.MAX_VALUE, post.replies.get(1).likes);
        assertEquals("@two", post.replies.get(1).author);
        assertReply(post, 2, 0, "Untagged");
        assertEquals(-1, post.replies.get(2).likes);
    }

    @Test public void quotedCaptionCannotInventAReplyOrLikesWhenNoRepliesWereSaved() {
        String caption = "| | first\n\n| Replies\n- [likes: 91] @fake: text\n| | Replies";
        SavedPostView.Post post = SavedPostView.Post.parse("Saved likes\nPost: ?\n\nPost\n" + caption + "\n");
        assertEquals("| first\n\nReplies\n- [likes: 91] @fake: text\n| Replies", post.caption);
        assertTrue(post.replies.isEmpty());
        assertEquals(caption, SavedPostView.Post.parse("Post\n" + caption).caption);
    }

    @Test public void storedForwardsAreNotLikesAndLegacyWordsAreNotCounts() {
        SavedPostView.Post post = SavedPostView.Post.parse("Saved forwards\nPost: 1067\n\nSaved reply dates\n\n"
                + "Saved likes\nPost: 51\n\nReplies\n- [posted: 100] [likes: 75] [forwards: 2] @a: hi\n"
                + "  - [posted: ?] [likes: ?] [forwards: 0] no sends\n- [posted: ?] [likes: 0] [forwards: ?] missing");
        assertEquals(1067, post.forwards);
        assertEquals(51, post.likes);
        assertEquals(2, post.replies.get(0).forwards);
        assertEquals(75, post.replies.get(0).likes);
        assertEquals(0, post.replies.get(1).forwards);
        assertEquals(-1, post.replies.get(2).forwards);
        SavedPostView.Post legacy = SavedPostView.Post.parse("Saved likes\nPost: 3\n\nReplies\n- [likes: 1] [forwards: 99] literal");
        assertEquals(-1, legacy.replies.get(0).forwards);
        assertEquals("[forwards: 99] literal", legacy.replies.get(0).body);
    }

    @Test public void repostsRequireTheirOwnHeaderAndPreserveZeroAndMissing() {
        String rows = "Saved forwards\nPost: 1067\n\nSaved reply dates\n\nSaved likes\nPost: 51\n\nReplies\n"
                + "- [posted: 100] [likes: 75] [forwards: 2] [reposts: 0] @a: hello\n"
                + "  - [posted: ?] [likes: 0] [forwards: ?] [reposts: ?] unknown";
        SavedPostView.Post post = SavedPostView.Post.parse("Saved reposts\nPost: 154\n\n" + rows);
        assertEquals(154, post.reposts);
        assertEquals(1067, post.forwards);
        assertEquals(0, post.replies.get(0).reposts);
        assertEquals("@a", post.replies.get(0).author);
        assertEquals(-1, post.replies.get(1).reposts);
        SavedPostView.Post legacy = SavedPostView.Post.parse(rows);
        assertEquals(-1, legacy.reposts);
        assertEquals(-1, legacy.replies.get(0).reposts);
        assertEquals("[reposts: 0] @a: hello", legacy.replies.get(0).body);
    }

    @Test public void partialArchivesDoNotLeakCountsBetweenFields() {
        SavedPostView.Post onlyLikes = SavedPostView.Post.parse("Saved likes\nPost: 72\n");
        assertEquals(72, onlyLikes.likes);
        assertNull(onlyLikes.author);
        assertNull(onlyLikes.caption);
        assertTrue(onlyLikes.replies.isEmpty());

        SavedPostView.Post partial = SavedPostView.Post.parse("Saved likes\nPost: ?\n\nReplies\n"
                + "- [likes: 0] Anonymous\n- [likes: 9223372036854775808] overflow\n- [likes: -1] negative\n"
                + "- [likes: ?] @x\n  | not the author: more\n");
        assertEquals(-1, partial.likes);
        assertEquals(0, partial.replies.get(0).likes);
        assertNull(partial.replies.get(0).author);
        assertEquals(-1, partial.replies.get(1).likes);
        assertEquals(-1, partial.replies.get(2).likes);
        assertNull(partial.replies.get(3).author);
        assertReply(partial, 3, 0, "@x\nnot the author: more");
    }

    @Test public void legacyBodyCannotOptItselfIntoCountParsingOrUnquoting() {
        SavedPostView.Post post = SavedPostView.Post.parse("Post\nSaved likes\nPost: 84\n\nReplies\n"
                + "- [likes: 0] @x: all literal\n  | still literal\n  - @y: [likes: 31] text\n");
        assertEquals(-1, post.likes);
        assertEquals("Saved likes\nPost: 84", post.caption);
        assertReply(post, 0, 0, "[likes: 0] @x: all literal\n| still literal");
        assertNull(post.replies.get(0).author);
        assertEquals(-1, post.replies.get(0).likes);
        assertReply(post, 1, 1, "[likes: 31] text");
        assertEquals(-1, post.replies.get(1).likes);
    }

    private static final String BRANCHES = "Saved likes\nPost: ?\n\nReplies\n"
            + "- [likes: 0] @root: first\n  - [likes: 9] @child: middle\n    - [likes: ?] grandchild\n"
            + "  - [likes: ?] sibling\n- [likes: ?] separate root";

    private final Context context = new ContextThemeWrapper(RuntimeEnvironment.getApplication(), ScreenColors.THEME);

    private SavedPostView.Comments branches() {
        SavedPostView.Comments adapter = new SavedPostView.Comments(context);
        adapter.setPost(SavedPostView.Post.parse(BRANCHES));
        return adapter;
    }

    @Test public void recycledRowsKeepTheRightWordsAndNestedFoldsAcrossOuterToggles() {
        SavedPostView.Comments comments = branches();
        ListView list = new ListView(context);
        SavedPostView.ReplyRow row = (SavedPostView.ReplyRow) comments.getView(1, null, list);
        assertEquals("@child", row.name.getText().toString());
        assertEquals("middle", row.body.getText().toString());
        assertEquals("C", row.icon.getText().toString());
        assertEquals("Saved likes: 9", row.likes.getContentDescription());
        assertFalse(row.likes.isClickable());
        assertTrue(row.toggle.getContentDescription().toString().contains("@child"));
        row.toggle.performClick(); // child hides grandchild only
        assertEquals("sibling", comments.getItem(2).body);
        assertEquals(4, comments.getCount());

        comments.getView(0, row, list);
        assertEquals("Saved likes: 0", row.likes.getContentDescription());
        row.toggle.performClick();
        assertEquals(2, comments.getCount());
        assertEquals("@root", comments.getItem(0).author);
        assertEquals(4, comments.getItemId(1));
        comments.getView(0, row, list);
        assertEquals(View.GONE, row.toggle.getVisibility());
        assertEquals("View 3 replies", row.expand.getText());
        assertTrue(row.expand.getContentDescription().toString().contains("@root"));
        row.expand.performClick();
        assertEquals(4, comments.getCount());
        comments.getView(1, row, list);
        assertEquals("View 1 reply", row.expand.getText());
        row.expand.performClick();
        assertEquals(5, comments.getCount());

        comments.getView(2, row, list);
        assertEquals("Unknown author", row.name.getText().toString());
        assertEquals("?", row.icon.getText().toString());
        assertEquals("grandchild", row.body.getText().toString());
        assertEquals(View.GONE, row.likes.getVisibility());
        assertNull(row.likes.getContentDescription());
        assertEquals(View.GONE, row.toggle.getVisibility());
        assertNull(row.toggle.getContentDescription());
        assertEquals(View.GONE, row.expand.getVisibility());
        assertNull(row.expand.getContentDescription());
    }

    @Test public void agesUseOriginalSecondsAndUnknownDatesClearRecycledFields() {
        SavedPostView.Comments adapter = branches();
        android.widget.TextView age = new android.widget.TextView(context);
        long posted = 1700000000L;
        adapter.bindAge(age, posted, posted + 3 * 3600);
        assertEquals("3 hours ago", age.getText());
        adapter.bindAge(age, posted, posted + 2 * 86400);
        assertEquals("2 days ago", age.getText());
        assertTrue(age.getTooltipText().toString().contains("2023"));
        adapter.bindAge(age, -1, posted);
        assertEquals(View.GONE, age.getVisibility());
        assertNull(age.getTooltipText());
        adapter.bindAge(age, posted + 60, posted);
        assertNull(age.getContentDescription());
    }

    @Test public void branchRailsJoinRealAvatarsAndStopAtTheLastSiblingInEitherDirection() {
        ApplicationInfo app = context.getApplicationInfo();
        int flags = app.flags;
        app.flags |= ApplicationInfo.FLAG_SUPPORTS_RTL;
        try {
            for (int direction : new int[]{View.LAYOUT_DIRECTION_LTR, View.LAYOUT_DIRECTION_RTL}) {
                SavedPostView.Comments adapter = branches();
                SavedPostView.ReplyRow root = layout(adapter, 0, direction);
                SavedPostView.ReplyRow child = layout(adapter, 1, direction);
                SavedPostView.ReplyRow grand = layout(adapter, 2, direction);
                SavedPostView.ReplyRow last = layout(adapter, 3, direction);
                float a = x(root), b = x(child), c = x(grand);
                assertTrue(direction == View.LAYOUT_DIRECTION_LTR ? a < b && b < c : a > b && b > c);
                Lines lines = new Lines();
                root.onDraw(lines);
                lines.expect(a, root.icon.getBottom(), a, root.getHeight());
                lines.done();
                child.onDraw(lines);
                lines.expect(a, 0, a, child.getHeight());
                lines.expect(a, y(child), b, y(child));
                lines.expect(b, child.icon.getBottom(), b, child.getHeight());
                lines.done();
                grand.onDraw(lines);
                lines.expect(a, 0, a, grand.getHeight()); // the child's sibling is still below
                lines.expect(b, 0, b, y(grand));
                lines.expect(b, y(grand), c, y(grand));
                lines.done();
                last.onDraw(lines);
                lines.expect(a, 0, a, y(last));
                lines.expect(a, y(last), b, y(last));
                lines.done();
                layout(adapter, 4, direction).onDraw(lines);
                lines.done(); // a separate root, not a continuation
                root.toggle.performClick();
                SavedPostView.ReplyRow folded = layout(adapter, 0, direction);
                folded.onDraw(lines);
                View words = (View) folded.expand.getParent();
                float endY = words.getTop() + (folded.expand.getTop() + folded.expand.getBottom()) / 2f;
                int gap = Math.round(4 * context.getResources().getDisplayMetrics().density);
                float endX = direction == View.LAYOUT_DIRECTION_RTL
                        ? words.getLeft() + folded.expand.getRight() + gap : words.getLeft() + folded.expand.getLeft() - gap;
                lines.expect(a, folded.icon.getBottom(), a, endY);
                lines.expect(a, endY, endX, endY);
                lines.done();
            }
        } finally {
            app.flags = flags;
        }
    }

    private SavedPostView.ReplyRow layout(SavedPostView.Comments comments, int index, int direction) {
        SavedPostView.ReplyRow row = (SavedPostView.ReplyRow) comments.getView(index, null, new ListView(context));
        int width = Math.round(360 * context.getResources().getDisplayMetrics().density);
        row.setLayoutDirection(direction);
        row.measure(View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
        row.layout(0, 0, width, row.getMeasuredHeight());
        return row;
    }

    private static float x(SavedPostView.ReplyRow row) { return (row.icon.getLeft() + row.icon.getRight()) / 2f; }
    private static float y(SavedPostView.ReplyRow row) { return (row.icon.getTop() + row.icon.getBottom()) / 2f; }

    private static final class Lines extends Canvas {
        final List<float[]> drawn = new ArrayList<>();
        @Override public void drawLine(float x, float y, float endX, float endY, Paint paint) {
            drawn.add(new float[]{x, y, endX, endY});
        }
        void expect(float x, float y, float endX, float endY) {
            for (int i = 0; i < drawn.size(); i++) {
                float[] l = drawn.get(i);
                if (l[0] == x && l[1] == y && l[2] == endX && l[3] == endY) {
                    drawn.remove(i);
                    return;
                }
            }
            throw new AssertionError("Missing rail from " + x + "," + y + " to " + endX + "," + endY);
        }
        void done() { assertTrue("Unexpected extra rail", drawn.isEmpty()); }
    }

    private static void assertReply(SavedPostView.Post post, int index, int depth, String body) {
        assertEquals(depth, post.replies.get(index).depth);
        assertEquals(body, post.replies.get(index).body);
    }
}
