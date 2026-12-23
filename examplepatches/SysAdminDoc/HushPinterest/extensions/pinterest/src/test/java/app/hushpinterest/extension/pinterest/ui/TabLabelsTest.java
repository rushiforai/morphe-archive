/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushpinterest.extension.pinterest.ui;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;

import app.hushpinterest.extension.pinterest.settings.Settings;
import app.hushpinterest.extension.shared.SettingsContextRule;
import app.hushpinterest.extension.shared.diagnostics.HookStatus;
import app.hushpinterest.extension.shared.settings.HushPinterestPause;
import app.hushpinterest.extension.shared.settings.PauseForTests;

/**
 * #67: Pinterest gives every floating tab with a name the same 60 dp, so a longer translation ends
 * in dots with half the row empty. The names stay whole where the row has room for them.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30, qualifiers = "w360dp-h740dp-mdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class TabLabelsTest {
    @Rule public final SettingsContextRule context = new SettingsContextRule();

    private enum Tab { HOME, SEARCH, CREATE, NOTIFICATIONS, PROFILE }

    /** Pinterest's lilypad_tab_item_root_with_labels_size, a pixel per dp here. */
    private static final int BOX = 60;
    private static final int WIDEST = 76;
    private static final float SIZE = 12f;

    @Before public void ids() {
        TabLabels.boxId = View.generateViewId();
        TabLabels.nameId = View.generateViewId();
    }

    @After public void restore() {
        PauseForTests.resume();
        TabLabels.boxId = -1;
        TabLabels.nameId = -1;
        Settings.HIDE_NAV_CREATE.resetToDefault();
        Settings.HIDE_NAV_NOTIFICATIONS.resetToDefault();
        HookStatus.clear();
    }

    /** Pinterest's bar, with the hook at the top of its onMeasure the way the patch puts it there. */
    private static final class Bar extends LinearLayout {
        /** What holds the tabs: the bar itself, or the row Pinterest puts inside it. */
        private LinearLayout row = this;

        Bar(Context context) { super(context); }

        Bar withRow() {
            row = new LinearLayout(getContext());
            row.setPadding(6, 0, 6, 0);
            addView(row, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            return this;
        }

        @Override protected void onMeasure(int width, int height) {
            InterfaceControls.refreshNavigation(this);
            super.onMeasure(width, height);
        }

        TextView add(Tab tab, String text) {
            Context app = getContext();
            FrameLayout holder = new FrameLayout(app);
            FrameLayout box = new FrameLayout(app);
            box.setId(TabLabels.boxId);
            TextView name = new TextView(app);
            name.setId(TabLabels.nameId);
            name.setMaxLines(1);
            name.setEllipsize(TextUtils.TruncateAt.END);
            name.setTextSize(TypedValue.COMPLEX_UNIT_PX, SIZE);
            name.setText(text);
            box.addView(name, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER));
            holder.addView(box, new FrameLayout.LayoutParams(BOX, BOX));
            row.addView(holder, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            InterfaceControls.bindNavigation(holder, tab);
            return name;
        }

        void frame() {
            for (int pass = 0; pass < 2; pass++) {
                requestLayout();
                measure(MeasureSpec.makeMeasureSpec(360, MeasureSpec.AT_MOST), MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED));
                layout(0, 0, getMeasuredWidth(), getMeasuredHeight());
            }
        }
    }

    private static Bar bar() {
        return new Bar(RuntimeEnvironment.getApplication());
    }

    private static int box(TextView name) {
        return ((View) name.getParent()).getWidth();
    }

    private static boolean cut(TextView name) {
        return name.getLayout().getEllipsisCount(0) > 0;
    }

    /** Text just over [width] wide at Pinterest's size, so the test doesn't lean on one font's metrics. */
    private static String text(int width) {
        TextView probe = new TextView(RuntimeEnvironment.getApplication());
        probe.setTextSize(TypedValue.COMPLEX_UNIT_PX, SIZE);
        StringBuilder text = new StringBuilder("C");
        while (probe.getPaint().measureText(text.toString()) <= width) text.append('i');
        return text.toString();
    }

    @Test public void namesThatFitLeaveTheBarAsPinterestMadeIt() {
        Bar bar = bar();
        TextView home = bar.add(Tab.HOME, "Home"), search = bar.add(Tab.SEARCH, "Search");
        bar.frame();
        assertEquals(BOX, box(home));
        assertEquals(BOX, box(search));
        assertEquals(SIZE, search.getTextSize(), 0f);
        assertFalse(String.join("\n", HookStatus.report()).contains(TabLabels.COUNTED));
    }

    @Test public void aLongerNameWidensEveryTabTheSameAndIsWhole() {
        Bar bar = bar();
        TextView home = bar.add(Tab.HOME, "Flux"), search = bar.add(Tab.SEARCH, text(62));
        bar.frame();
        assertFalse("still cut", cut(search));
        assertTrue("wider: " + box(search), box(search) > BOX && box(search) <= WIDEST);
        assertEquals("one width for all", box(search), box(home));
        assertEquals("Pinterest's text size", SIZE, search.getTextSize(), 0f);
        assertEquals("the height stays", BOX, ((View) search.getParent()).getHeight());
        assertTrue(String.join("\n", HookStatus.report()).contains(TabLabels.COUNTED));
    }

    @Test public void pastTheWidestTabTheTextGetsSmallerButNeverTiny() {
        Bar bar = bar();
        TextView home = bar.add(Tab.HOME, "Flux"), search = bar.add(Tab.SEARCH, text(78));
        bar.frame();
        assertEquals(WIDEST, box(search));
        assertFalse("still cut", cut(search));
        assertTrue("smaller: " + search.getTextSize(), search.getTextSize() < SIZE);
        assertEquals("one size for all", search.getTextSize(), home.getTextSize(), 0f);

        search.setText(text(300));
        bar.frame();
        assertEquals(WIDEST, box(search));
        assertEquals(SIZE * TabLabels.SMALLEST, search.getTextSize(), 0.01f);
    }

    @Test public void aFullRowNeverGrowsPastTheScreen() {
        Settings.HIDE_NAV_CREATE.save(false);
        Settings.HIDE_NAV_NOTIFICATIONS.save(false);
        Bar bar = bar();
        for (Tab tab : Tab.values()) bar.add(tab, text(74));
        bar.frame();
        for (int index = 0; index < bar.getChildCount(); index++) assertEquals(72, bar.getChildAt(index).getWidth());

        // Hiding two gives the other three the room.
        Settings.HIDE_NAV_CREATE.save(true);
        Settings.HIDE_NAV_NOTIFICATIONS.save(true);
        bar.frame();
        assertEquals(View.GONE, bar.getChildAt(2).getVisibility());
        assertEquals(WIDEST, bar.getChildAt(0).getWidth());
    }

    /** Pinterest's tabs sit in a row inside the bar, whose own width isn't room taken from them. */
    @Test public void theRowAroundTheTabsLeavesThemTheirRoomOnEveryLayout() {
        Bar bar = bar().withRow();
        TextView home = bar.add(Tab.HOME, "Flux"), search = bar.add(Tab.SEARCH, text(62));
        bar.add(Tab.PROFILE, "Tu");
        bar.frame();
        int fitted = box(search);
        assertTrue("wider: " + fitted, fitted > BOX && fitted <= WIDEST);
        assertFalse("still cut", cut(search));
        bar.frame();
        assertEquals("the same on the next layout", fitted, box(search));
        assertEquals(fitted, box(home));
        assertEquals("Pinterest's text size", SIZE, search.getTextSize(), 0f);
        assertFalse("cut on the next layout", cut(search));

        // Five long names share what the row's own padding leaves of the screen.
        Bar full = bar().withRow();
        TextView last = null;
        for (Tab tab : Tab.values()) last = full.add(tab, text(74));
        full.frame();
        assertEquals((360 - 12) / 5, box(last));
    }

    @Test public void aNameThatFitsAgainAndAPauseGiveBackPinterestsSizes() {
        Bar bar = bar();
        TextView home = bar.add(Tab.HOME, "Flux"), search = bar.add(Tab.SEARCH, text(78));
        bar.frame();
        assertEquals(WIDEST, box(home));
        PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
        bar.frame();
        assertEquals(BOX, box(home));
        assertEquals(BOX, box(search));
        assertEquals(SIZE, search.getTextSize(), 0f);
        PauseForTests.resume();
        bar.frame();
        assertEquals(WIDEST, box(home));
        search.setText("Go");
        bar.frame();
        assertEquals(BOX, box(home));
        assertEquals(SIZE, home.getTextSize(), 0f);
    }

    /** Pinterest shows a name by setting the box back to its own size, as it does on every label update. */
    @Test public void pinterestSettingItsSizeAgainIsFittedAgainFromThere() {
        Bar bar = bar();
        TextView search = bar.add(Tab.SEARCH, text(62));
        bar.frame();
        int fitted = box(search);
        View box = (View) search.getParent();
        box.getLayoutParams().width = BOX;
        search.setTextSize(TypedValue.COMPLEX_UNIT_PX, SIZE);
        bar.frame();
        assertEquals(fitted, box(search));

        // Without a name the box is Pinterest's smaller one, and stays that.
        search.setVisibility(View.GONE);
        box.getLayoutParams().width = 52;
        bar.frame();
        assertEquals(52, box.getWidth());
    }
}
