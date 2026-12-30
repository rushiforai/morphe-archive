package app.morphe.extension.tiktok.plus.social;

import android.app.Activity;
import android.content.Context;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
public final class CommentGuardTest {
    private Activity activity;
    private FrameLayout root, panel, toolbar, collapsed;
    private Button send;
    private EditText editor;
    private Map<String, Integer> ids, previous;

    private <T extends View> T add(FrameLayout parent, String name, T child) {
        child.setId(ids.computeIfAbsent(name, key -> View.generateViewId()));
        parent.addView(child, new FrameLayout.LayoutParams(300, 240));
        return child;
    }

    private FrameLayout group(FrameLayout parent, String name) {
        return add(parent, name, new FrameLayout(activity));
    }

    @SuppressWarnings("unchecked")
    @Before public void setup() throws Exception {
        // The test APK has no TikTok resources. Seed the normal ID lookup cache.
        Field field = SocialTools.class.getDeclaredField("IDS");
        field.setAccessible(true);
        ids = (Map<String, Integer>) field.get(null);
        previous = new HashMap<>(ids);
        ids.clear();
        activity = Robolectric.buildActivity(Activity.class).setup().get();
        root = new FrameLayout(activity);
        collapsed = group(group(root, "ku8"), "kah");
        add(root, "fgb", new Button(activity)); // unrelated action with the same ID
        panel = group(group(root, "hdd"), "k99");
        editor = add(group(panel, "gxq"), "gxs", new EditText(activity));
        toolbar = group(group(panel, "ykk"), "yki");
        send = add(toolbar, "fgb", new Button(activity));
        activity.setContentView(root);
        layoutRoot();
        SocialTools.useAccount(activity, "301");
    }

    private void layoutRoot() {
        root.measure(View.MeasureSpec.makeMeasureSpec(320, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(480, View.MeasureSpec.EXACTLY));
        root.layout(0, 0, 320, 480);
    }

    @After public void cleanup() {
        SocialTools.disable();
        ids.clear();
        ids.putAll(previous);
    }

    private SocialTools.Session scan() {
        SocialTools.Session screen = new SocialTools.Session(root, false, true, "998");
        screen.scan(activity);
        screen.finish();
        return screen;
    }

    private static GuardBadge badge(SocialTools.Session screen, int kind) {
        for (GuardBadge badge : screen.retained) if (badge.kind == kind) return badge;
        return null;
    }

    @Test public void visibleComposerProtectsOnlyItsOwnUnlabelledButton() {
        SocialTools.Session screen = scan();
        assertEquals(2, screen.retained.size());
        assertSame(panel, badge(screen, GuardBadge.IDENTITY).target);
        GuardBadge confirm = badge(screen, GuardBadge.CONFIRM);
        assertSame(send, confirm.target);
        send.setEnabled(false);
        confirm.onPreDraw();
        screen = scan();
        assertSame(confirm, badge(screen, GuardBadge.CONFIRM));
        assertSame(root, confirm.getParent());
        assertEquals(View.INVISIBLE, confirm.getVisibility());
        assertSame(panel, badge(screen, GuardBadge.IDENTITY).target);
    }

    private void position(View view, int left, int top, int width, int height) {
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(width, height);
        lp.leftMargin = left;
        lp.topMargin = top;
        view.setLayoutParams(lp);
    }

    @Test public void expandedAliasUsesTheGapBesideSendAndAvoidsEveryButton() {
        View icons = add(toolbar, "ofa", new Button(activity));
        View spacer = add(toolbar, "v_spacer", new View(activity));
        position(toolbar, 0, 170, 300, 58);
        position(icons, 0, 0, 100, 58);
        position(spacer, 100, 0, 150, 58);
        position(send, 250, 0, 50, 58);
        send.setEnabled(false);
        layoutRoot();
        SocialTools.Session screen = scan();
        GuardBadge alias = badge(screen, GuardBadge.IDENTITY);
        layoutRoot();
        alias.onPreDraw();
        assertEquals(View.VISIBLE, alias.getVisibility());
        assertTrue(alias.getWidth() > 1);
        assertTrue(alias.getX() >= 100 && alias.getX() + alias.getWidth() <= 250);
        assertTrue(alias.getY() >= 170 && alias.getY() + alias.getHeight() <= 228);
        assertFalse(alias.isClickable());
        assertFalse(alias.isFocusable());
        assertSame(send, badge(screen, GuardBadge.CONFIRM).target);
        spacer.setClickable(true);
        alias.onPreDraw();
        assertEquals(View.INVISIBLE, alias.getVisibility());
        spacer.setClickable(false);
        alias.onPreDraw();
        assertEquals(View.VISIBLE, alias.getVisibility());
    }

    @Test public void collapsedAliasUsesOnlyAnUnoccupiedHeaderMargin() {
        panel.setVisibility(View.GONE);
        FrameLayout column = group((FrameLayout) collapsed.getParent(), "qb_");
        FrameLayout header = group(column, "h0g");
        View tabs = group(header, "tab_layout");
        position(collapsed, 0, 180, 300, 58);
        position(header, 0, 36, 300, 44);
        position(tabs, 115, 0, 70, 44);
        layoutRoot();
        GuardBadge alias = badge(scan(), GuardBadge.IDENTITY);
        layoutRoot();
        alias.onPreDraw();
        assertEquals(View.VISIBLE, alias.getVisibility());
        assertTrue(alias.getX() >= 0 && alias.getX() + alias.getWidth() < 115);
        assertTrue(alias.getY() >= 36 && alias.getY() + alias.getHeight() <= 80);
        View action = add(header, "icon", new Button(activity));
        position(action, 0, 0, 100, 44);
        layoutRoot();
        alias.onPreDraw();
        assertEquals(View.VISIBLE, alias.getVisibility());
        assertTrue(alias.getX() >= 185 && alias.getX() + alias.getWidth() <= 300);
        assertTrue(alias.getY() >= 36 && alias.getY() + alias.getHeight() <= 80);
        assertFalse(alias.isClickable());
        View close = add(header, "close", new Button(activity));
        position(close, 185, 0, 115, 44);
        layoutRoot();
        alias.onPreDraw();
        assertEquals(View.INVISIBLE, alias.getVisibility());
    }

    @Test public void a56SingleTitleAvoidsSortAndTheSeparateCloseOverlay() {
        panel.setVisibility(View.GONE);
        FrameLayout sheet = (FrameLayout) collapsed.getParent();
        FrameLayout column = group(sheet, "qb_");
        FrameLayout header = group(column, "h0e");
        FrameLayout row = group(group(header, "h0d"), "yl5");
        View count = add(row, "yl4", new android.widget.TextView(activity));
        View sort = add(row, "n7u", new Button(activity));
        View pager = group(column, "h0g");
        FrameLayout overlay = group(sheet, "gwm");
        View close = add(overlay, "e9k", new Button(activity));
        View emptyHost = group(overlay, "gzb");
        position(collapsed, 0, 180, 300, 58);
        position(header, 0, 0, 300, 44);
        position(row, 0, 0, 300, 44);
        position(count, 94, 0, 86, 44);
        position(sort, 182, 0, 26, 44);
        position(pager, 0, 44, 300, 194);
        position(overlay, 0, 0, 300, 44);
        position(close, 270, 0, 30, 44);
        position(emptyHost, 0, 0, 270, 44);
        layoutRoot();
        GuardBadge alias = badge(scan(), GuardBadge.IDENTITY);
        assertNotNull(alias);
        layoutRoot();
        alias.onPreDraw();
        assertEquals(View.VISIBLE, alias.getVisibility());
        assertTrue(alias.getWidth() > 1);
        assertTrue(alias.getX() >= 0 && alias.getX() + alias.getWidth() < 94);
        assertTrue(alias.getY() >= 0 && alias.getY() + alias.getHeight() <= 44);
        assertFalse(alias.isClickable());

        // The real close overlay is not a sibling of the title. A button can
        // move to the opposite side without triggering a new screen scan.
        position(close, 0, 0, 94, 44);
        layoutRoot();
        alias.onPreDraw();
        layoutRoot();
        assertEquals(View.VISIBLE, alias.getVisibility());
        assertTrue(alias.getX() > 208 && alias.getX() + alias.getWidth() <= 300);
        count.setVisibility(View.GONE);
        alias.onPreDraw();
        assertEquals(View.INVISIBLE, alias.getVisibility());
    }

    @Test public void searchOverlayCanOverlapTheTopOfTheCountWithoutHidingTheAlias() {
        panel.setVisibility(View.GONE);
        FrameLayout sheet = (FrameLayout) collapsed.getParent();
        FrameLayout column = group(sheet, "qb_");
        View search = group(column, "h2i");
        FrameLayout header = group(column, "h0e");
        View title = add(header, "yl4", new android.widget.TextView(activity));
        View sort = add(header, "n7u", new Button(activity));
        View pager = group(column, "h0g");
        FrameLayout overlay = group(sheet, "gwm");
        View action = add(overlay, "action", new Button(activity));
        // A56 search action ends at 101, its overlay at 135, and the title
        // spans 101..216 physical pixels. Scale to the test's mdpi host.
        position(search, 0, 0, 253, 36);
        position(header, 0, 36, 300, 41);
        position(title, 90, 0, 91, 41);
        position(sort, 183, 3, 27, 35);
        position(pager, 0, 77, 300, 103);
        position(collapsed, 0, 180, 300, 58);
        position(overlay, 0, 0, 300, 48);
        position(action, 0, 0, 300, 48);
        layoutRoot();
        GuardBadge alias = badge(scan(), GuardBadge.IDENTITY);
        assertNotNull(alias);
        layoutRoot();
        alias.onPreDraw();
        assertEquals(View.VISIBLE, alias.getVisibility());
        assertTrue(alias.getY() >= 48 && alias.getY() + alias.getHeight() <= 77);
        assertTrue(alias.getX() + alias.getWidth() < 90);

        position(overlay, 0, 0, 300, 71);
        position(action, 0, 0, 300, 71);
        layoutRoot();
        alias.onPreDraw();
        assertEquals(View.INVISIBLE, alias.getVisibility());
    }

    @Test public void searchCounterUsesItsOwnRowDespiteAClippedComposerAndRetainedHost() {
        panel.setVisibility(View.GONE);
        FrameLayout retained = group(root, "x36");
        group(group(group(retained, "gz4"), "ku8"), "qb_");
        FrameLayout sheet = group(group(root, "rvm"), "ku8");
        FrameLayout column = group(sheet, "qb_");
        FrameLayout header = group(column, "h0e");
        FrameLayout row = group(group(header, "h0d"), "yl5");
        View title = add(row, "yl4", new android.widget.TextView(activity));
        View sort = add(row, "n7u", new Button(activity));
        FrameLayout pager = group(column, "h0g");
        View input = group(pager, "gxq");
        View inactive = group(sheet, "inactive");
        inactive.setAlpha(0f);
        position(header, 0, 36, 300, 41);
        position(row, 0, 0, 300, 41);
        position(title, 93, 0, 88, 41);
        position(sort, 182, 0, 24, 41);
        position(pager, 0, 76, 300, 164);
        position(input, 0, 100, 100, 50);
        layoutRoot();
        GuardBadge alias = badge(scan(), GuardBadge.IDENTITY);
        assertNotNull(alias);
        assertSame(row, alias.target);
        layoutRoot();
        alias.onPreDraw();
        assertEquals(View.VISIBLE, alias.getVisibility());
        assertTrue(alias.getY() >= 36 && alias.getY() + alias.getHeight() <= 76);
        float left = alias.getX(), right = left + alias.getWidth();
        assertTrue(left >= row.getLeft() && right <= row.getRight());
        // Both margins are free. The sort icon leaves the right gap 1 px wider.
        assertTrue(right < title.getLeft() || left > sort.getRight());
        input.setVisibility(View.GONE);
        assertSame(alias, badge(scan(), GuardBadge.IDENTITY));
        inactive.setAlpha(1f);
        alias.onPreDraw();
        assertEquals(View.INVISIBLE, alias.getVisibility());
    }

    @Test public void nestedSearchSheetWinsOverRetainedFeedAfterKeyboardCloses() {
        FrameLayout feed = group(root, "x36");
        FrameLayout old = (FrameLayout) collapsed.getParent();
        root.removeView(old);
        group(feed, "gz4").addView(old, new FrameLayout.LayoutParams(300, 240));
        group(group(old, "qb_"), "h0g");
        FrameLayout detail = group(feed, "x36");
        FrameLayout overlay = group(detail, "gz4");
        group(overlay, "ku8").setVisibility(View.GONE);
        FrameLayout sheet = group(group(group(group(overlay, "hdd"), "wxg"), "rvm"), "ku8");
        FrameLayout column = group(sheet, "qb_");
        FrameLayout header = group(column, "h0e");
        View count = add(header, "yl4", new android.widget.TextView(activity));
        FrameLayout pager = group(column, "h0g");
        View input = group(group(group(pager, "ku8"), "qb_"), "kah");
        position(header, 0, 36, 300, 41);
        position(count, 94, 0, 86, 41);
        position(pager, 0, 77, 300, 163);
        position(input, 0, 105, 300, 58);
        layoutRoot();
        assertSame(old, root.findViewById(ids.get("ku8")));
        assertSame(panel, badge(scan(), GuardBadge.IDENTITY).target);
        panel.setVisibility(View.GONE);
        GuardBadge alias = badge(scan(), GuardBadge.IDENTITY);
        assertNotNull(alias);
        assertSame(input, alias.target);
        layoutRoot();
        alias.onPreDraw();
        assertEquals(View.VISIBLE, alias.getVisibility());
        assertTrue(alias.getY() >= 36 && alias.getY() + alias.getHeight() <= 77);

        input.setVisibility(View.GONE);
        Button rowAction = add(pager, "rowAction", new Button(activity));
        rowAction.setText("Post comment");
        rowAction.setClickable(true);
        layoutRoot();
        SocialTools.Session collapsedSearch = scan();
        assertNull(badge(collapsedSearch, GuardBadge.CONFIRM));
        alias = badge(collapsedSearch, GuardBadge.IDENTITY);
        assertNotNull(alias);
        assertSame(pager, alias.target);
        layoutRoot();
        alias.onPreDraw();
        assertEquals(View.VISIBLE, alias.getVisibility());
        assertTrue(alias.getY() >= 36 && alias.getY() + alias.getHeight() <= pager.getTop());
    }

    @Test public void missingHeaderNeverPlacesAnAliasOverTheListOrRemovesConfirmation() {
        panel.setVisibility(View.GONE);
        Button action = add(collapsed, "comment_action", new Button(activity));
        action.setText("Post comment");
        action.setClickable(true);
        position(collapsed, 0, 180, 300, 58);
        position(action, 245, 0, 52, 50);
        layoutRoot();
        SocialTools.Session screen = scan();
        assertNull(badge(screen, GuardBadge.IDENTITY));
        assertSame(action, badge(screen, GuardBadge.CONFIRM).target);
    }

    @Test public void disabledSendIsMeasuredAndCoveredOnFirstEnabledDrawWithoutRescan() {
        int[] clicks = {0};
        send.setOnClickListener(v -> clicks[0]++);
        send.setEnabled(false);
        GuardBadge confirm = badge(scan(), GuardBadge.CONFIRM);
        layoutRoot();
        assertFalse(send.isEnabled());
        assertEquals(View.INVISIBLE, confirm.getVisibility());
        android.graphics.Rect visible = new android.graphics.Rect();
        assertTrue(send.getGlobalVisibleRect(visible));
        assertEquals(visible.width(), confirm.getWidth());
        assertEquals(visible.height(), confirm.getHeight());
        send.setEnabled(true);
        confirm.onPreDraw();
        assertEquals(View.VISIBLE, confirm.getVisibility());
        assertEquals(0, clicks[0]);
    }

    @Test public void staleReleaseEndsOnDisableWindowFocusLossOrDetach() throws Exception {
        GuardBadge confirm = badge(scan(), GuardBadge.CONFIRM);
        Field deadline = GuardBadge.class.getDeclaredField("releaseAt");
        deadline.setAccessible(true);
        deadline.setLong(confirm, Long.MAX_VALUE);
        send.setEnabled(false);
        confirm.onPreDraw();
        send.setEnabled(true);
        confirm.onPreDraw();
        assertEquals(View.VISIBLE, confirm.getVisibility());

        deadline.setLong(confirm, Long.MAX_VALUE);
        confirm.onWindowFocusChanged(false);
        assertEquals(0L, deadline.getLong(confirm));

        deadline.setLong(confirm, Long.MAX_VALUE);
        toolbar.removeView(send);
        assertEquals(0L, deadline.getLong(confirm));
        assertEquals(View.INVISIBLE, confirm.getVisibility());
    }

    @Test public void focusedEditorWinsOverAnEarlierHiddenPanel() {
        FrameLayout hidden = new FrameLayout(activity);
        hidden.setId(ids.get("hdd"));
        group(hidden, "k99");
        hidden.setVisibility(View.GONE);
        root.addView(hidden, 0);
        layoutRoot();
        editor.setFocusableInTouchMode(true);
        assertTrue(editor.requestFocus());
        assertSame(hidden, root.findViewById(ids.get("hdd")));
        SocialTools.Session screen = scan();
        assertSame(panel, badge(screen, GuardBadge.IDENTITY).target);
        assertSame(send, badge(screen, GuardBadge.CONFIRM).target);
    }

    @Test public void incompleteComposerDoesNotCaptureOtherControls() {
        editor.setVisibility(View.GONE);
        FrameLayout column = group((FrameLayout) collapsed.getParent(), "qb_");
        group(group(column, "h0g"), "tab_layout");
        layoutRoot();
        SocialTools.Session screen = scan();
        assertNull(badge(screen, GuardBadge.CONFIRM));
        assertSame(collapsed, badge(screen, GuardBadge.IDENTITY).target);
        editor.setVisibility(View.VISIBLE);
        toolbar.setVisibility(View.GONE);
        assertNull(badge(scan(), GuardBadge.CONFIRM));
    }

    @Test public void disablingCommentConfirmationPreservesIdentityOnly() {
        activity.getSharedPreferences("blueit_account_guard_v1", Context.MODE_PRIVATE).edit()
                .putBoolean(ShareLedger.key("302") + ".comment", false).apply();
        SocialTools.useAccount(activity, "302");
        SocialTools.Session screen = scan();
        assertEquals(1, screen.retained.size());
        assertSame(panel, badge(screen, GuardBadge.IDENTITY).target);
    }
}
