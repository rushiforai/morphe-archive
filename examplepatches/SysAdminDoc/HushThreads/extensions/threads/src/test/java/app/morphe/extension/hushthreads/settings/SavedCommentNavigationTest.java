/* Copyright 2026 HushThreads contributors. */
package app.morphe.extension.hushthreads.settings;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.content.Context;
import android.graphics.Rect;
import android.os.Looper;
import android.os.SystemClock;
import android.view.ContextThemeWrapper;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toolbar;

import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.Shadows;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;

import java.util.ArrayList;

import app.morphe.extension.shared.SettingsContextRule;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30, qualifiers = "en")
public class SavedCommentNavigationTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    @Test public void openingAReplyShowsItsSavedArticleAndOnlyItsBranchIncludingLeaves() {
        String archive = "Saved reposts\nPost: 3\n\nSaved forwards\nPost: 100\n\nSaved reply dates\n\nSaved likes\nPost: ?\n\nReplies\n"
                + "- @root: first\n  - [posted: 1] [likes: 9] [forwards: 2] [reposts: 0] @child: middle\n"
                + "    - [posted: ?] [likes: ?] [forwards: 0] [reposts: ?] @leaf: last\n"
                + "  - my sibling\n- separate root";
        try (Screen s = new Screen(archive, 700)) {
            View action = s.actionFor("middle");
            // The author's name is part of the comment, so tapping it opens the same saved comment.
            assertSame(action, s.actionFor("@child"));
            assertTrue(action.isFocusable());
            assertTrue(action.createAccessibilityNodeInfo().getActionList().stream()
                    .anyMatch(a -> a.getId() == AccessibilityNodeInfo.ACTION_CLICK && a.getLabel() != null
                            && "Open saved comment".contentEquals(a.getLabel())));
            s.open("middle");
            assertEquals("Saved comment", s.bar.getTitle());
            assertEquals(1, s.videoPauses);
            assertArrayEquals(new String[]{"last"}, s.replies());
            assertNull(s.text("first"));
            assertNull(s.text("my sibling"));
            assertNull(s.text("separate root"));
            SavedPostView.ReplyRow article = rowContaining(s.text("middle"));
            assertEquals("@child", article.name.getText().toString());
            assertTrue(article.name.isAccessibilityHeading());
            assertNotNull(article.age.getTooltipText());
            assertEquals(article.age.getTooltipText(), article.date.getText());
            assertEquals(View.VISIBLE, article.date.getVisibility());
            assertEquals("Saved likes: 9", article.likes.getContentDescription());
            assertEquals("Saved forwards: 2", article.forwards.getContentDescription());
            assertEquals("Saved reposts: 0", article.reposts.getContentDescription());
            assertFalse(article.toggle.isShown());
            assertNull(s.text("No replies were saved."));

            s.open("last");
            assertEquals(0, s.comments.getCount());
            SavedPostView.ReplyRow leaf = rowContaining(s.text("last"));
            assertEquals("@leaf", leaf.name.getText().toString());
            assertEquals("Saved forwards: 0", leaf.forwards.getContentDescription());
            assertEquals(View.GONE, leaf.likes.getVisibility());
            assertEquals(View.GONE, leaf.date.getVisibility());
            assertEquals(View.GONE, leaf.reposts.getVisibility());
            assertNotNull(s.text("No replies were saved."));
            assertNull(s.text("middle"));
            s.backKey();
            assertTrue(s.dialog.isShowing());
            assertArrayEquals(new String[]{"last"}, s.replies());
            assertNotNull(s.text("middle"));
            s.toolbarBack();
            assertTrue(s.dialog.isShowing());
            assertEquals("Saved post", s.bar.getTitle());
            assertNotNull(s.text("Post caption"));
            assertNotNull(s.text("separate root"));
            assertEquals(1, s.videoPauses);
            s.backKey();
            assertFalse(s.dialog.isShowing());
        }
    }

    @Test public void eachBackRestoresThatPagesFoldedBranchesAndExactScrollAnchor() {
        StringBuilder archive = new StringBuilder("Replies\n- @other: other branch\n  - @out: outside\n- @root: root\n"
                + "  - @child: first branch\n    - @grand: grandchild\n  - @deep: another branch\n    - @leaf: deep leaf\n");
        for (int i = 0; i < 12; i++) archive.append("  - @tail: tail ").append(i).append('\n');
        try (Screen s = new Screen(archive.toString(), 155)) {
            rowContaining(s.text("other branch")).toggle.performClick();
            s.layout();
            assertEquals("Saved post", s.bar.getTitle()); // folding isn't navigation
            s.scroll(2, -13); // header and the folded unrelated branch precede @root
            s.open("root");
            s.scroll(1, 0);
            rowContaining(s.text("first branch")).toggle.performClick();
            s.layout();
            assertEquals("another branch", s.comments.getItem(1).body);
            s.scroll(2, -17);
            // The viewer stays offline: an author's picture opens nothing, and the saved thread
            // keeps its place.
            assertFalse(rowContaining(s.text("another branch")).icon.performClick());
            s.layout();
            assertTrue(s.dialog.isShowing());
            assertEquals("Saved comment", s.bar.getTitle());
            s.assertAnchor(2, -17);
            assertEquals("another branch", s.comments.getItem(1).body);
            s.open("another branch");
            assertArrayEquals(new String[]{"deep leaf"}, s.replies());

            s.toolbarBack();
            s.assertAnchor(2, -17);
            assertEquals("another branch", s.comments.getItem(1).body);
            s.backKey();
            s.assertAnchor(2, -13);
            assertEquals("Saved post", s.bar.getTitle());
            assertEquals("root", s.comments.getItem(1).body); // unrelated root still folded
            assertEquals("grandchild", s.comments.getItem(3).body); // detail-only fold didn't spill
        }
    }

    private static SavedPostView.ReplyRow rowContaining(View view) {
        assertNotNull(view);
        while (!(view instanceof SavedPostView.ReplyRow)) view = (View) view.getParent();
        return (SavedPostView.ReplyRow) view;
    }

    private static final class Screen implements AutoCloseable {
        final ActivityController<Activity> activity = Robolectric.buildActivity(Activity.class).setup();
        final Context context = new ContextThemeWrapper(activity.get(), ScreenColors.THEME);
        final Toolbar bar = new Toolbar(context);
        final ListView list = new ListView(context);
        final SavedPostView.Comments comments = new SavedPostView.Comments(context);
        final SavedPostView.ThreadDialog dialog;
        final int height;
        int videoPauses;

        Screen(String archive, int heightDp) {
            height = Math.round(heightDp * context.getResources().getDisplayMetrics().density);
            bar.setNavigationIcon(android.R.drawable.ic_menu_revert);
            bar.setNavigationContentDescription("Back");
            bar.setTitle("Saved post");
            list.setItemsCanFocus(true);
            list.setDivider(null);
            TextView post = new TextView(context);
            post.setText("Post caption");
            dialog = new SavedPostView.ThreadDialog(context, bar, list, post, comments, () -> videoPauses++);
            LinearLayout page = new LinearLayout(context);
            page.setOrientation(LinearLayout.VERTICAL);
            page.addView(bar);
            page.addView(list, LinearLayout.LayoutParams.MATCH_PARENT, height);
            dialog.show();
            dialog.setContentView(page);
            dialog.getWindow().setLayout(Math.round(360 * context.getResources().getDisplayMetrics().density),
                    android.view.ViewGroup.LayoutParams.WRAP_CONTENT);
            comments.setPost(SavedPostView.Post.parse(archive));
            layout();
        }

        void layout() {
            Shadows.shadowOf(Looper.getMainLooper()).idle();
        }

        void assertAnchor(int position, int offset) {
            assertEquals(position, list.getFirstVisiblePosition());
            assertEquals(offset, list.getChildAt(0).getTop() - list.getListPaddingTop());
        }

        void scroll(int position, int offset) {
            list.setSelectionFromTop(position, offset);
            layout();
            assertAnchor(position, offset);
        }

        TextView text(String label) {
            ArrayList<View> hits = new ArrayList<>();
            list.findViewsWithText(hits, label, View.FIND_VIEWS_WITH_TEXT);
            for (View hit : hits) if (hit instanceof TextView && label.contentEquals(((TextView) hit).getText())) return (TextView) hit;
            return null;
        }

        View actionFor(String label) {
            View view = text(label);
            assertNotNull(label, view);
            while (!view.isClickable() && view != list) view = (View) view.getParent();
            assertNotSame(list, view);
            return view;
        }

        void open(String label) {
            TextView hit = text(label);
            assertNotNull(label, hit);
            Rect bounds = new Rect();
            hit.getDrawingRect(bounds);
            list.offsetDescendantRectToMyCoords(hit, bounds);
            long now = SystemClock.uptimeMillis();
            MotionEvent down = MotionEvent.obtain(now, now, MotionEvent.ACTION_DOWN, bounds.centerX(), bounds.centerY(), 0);
            MotionEvent up = MotionEvent.obtain(now, now + 1, MotionEvent.ACTION_UP, bounds.centerX(), bounds.centerY(), 0);
            list.dispatchTouchEvent(down);
            list.dispatchTouchEvent(up);
            down.recycle();
            up.recycle();
            Shadows.shadowOf(Looper.getMainLooper()).idle();
            layout();
        }

        String[] replies() {
            String[] bodies = new String[comments.getCount()];
            for (int i = 0; i < bodies.length; i++) bodies[i] = comments.getItem(i).body;
            return bodies;
        }

        void toolbarBack() {
            ArrayList<View> back = new ArrayList<>();
            bar.findViewsWithText(back, "Back", View.FIND_VIEWS_WITH_CONTENT_DESCRIPTION);
            assertTrue(back.get(0).performClick());
            layout();
        }

        void backKey() {
            dialog.dispatchKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_BACK));
            dialog.dispatchKeyEvent(new KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_BACK));
            if (dialog.isShowing()) layout();
        }

        @Override public void close() {
            dialog.dismiss();
            activity.pause().stop().destroy();
        }
    }
}
