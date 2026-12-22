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

import android.app.Activity;
import android.content.Intent;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.function.LongSupplier;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;

import app.hushpinterest.extension.pinterest.settings.PatchFamily;
import app.hushpinterest.extension.pinterest.settings.PatchFamilyForTests;
import app.hushpinterest.extension.shared.SettingsContextRule;
import app.hushpinterest.extension.shared.diagnostics.HookStatus;
import app.hushpinterest.extension.shared.settings.HushPinterestPause;
import app.hushpinterest.extension.shared.settings.PauseForTests;

/**
 * Opening board (#67): after an icon start that opens on Home, Home's row of tabs gets a tap on the
 * chosen board's tab once Pinterest adds it, unless the person picked a tab first.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class OpeningBoardTest {
    @Rule public final SettingsContextRule context = new SettingsContextRule();

    private static final int ROW = 0x7f0a0b11;

    private ActivityController<Activity> controller;
    private Activity activity;
    /** Home's TabLayout stand-in: a scroll view whose one child holds the tab views. */
    private LinearLayout strip;
    private final List<String> tapped = new ArrayList<>();
    private LongSupplier savedClock;
    private long now = 1_000;

    @Before public void setUp() {
        HookStatus.clear();
        LandingTab.hostForTests = new LandingTab.Host() {
            @Override public boolean signedIn() {
                return true;
            }

            @Override public int tabIndex(Object screen, String tab) {
                return Collections.singletonList(LandingTab.SAVED).indexOf(tab);
            }
        };
        PatchFamilyForTests.capabilities(EnumSet.of(PatchFamily.Capability.LANDING_TAB));
        OpeningBoard.tabsIdForTests = ROW;
        savedClock = OpeningBoard.clock;
        OpeningBoard.clock = () -> now;
        controller = Robolectric.buildActivity(Activity.class).setup();
        activity = controller.get();
        FrameLayout root = new FrameLayout(activity);
        HorizontalScrollView row = new HorizontalScrollView(activity);
        row.setId(ROW);
        strip = new LinearLayout(activity);
        row.addView(strip);
        root.addView(row);
        activity.setContentView(root);
    }

    @After public void restore() {
        controller.close();
        OpeningBoard.clock = savedClock;
        OpeningBoard.tabsIdForTests = null;
        OpeningBoard.BOARD.resetToDefault();
        LandingTab.TAB.resetToDefault();
        LandingTab.hostForTests = null;
        PatchFamilyForTests.capabilities(null);
        PauseForTests.resume();
        HookStatus.clear();
    }

    /** A tab the way Pinterest's TabLayout builds it: a view holding the name, selected once tapped. */
    private void addTab(String name) {
        LinearLayout tab = new LinearLayout(activity);
        TextView label = new TextView(activity);
        label.setText(name);
        tab.addView(label);
        tab.setOnClickListener(view -> {
            tapped.add(name);
            select(view);
        });
        strip.addView(tab);
        if (strip.getChildCount() == 1) tab.setSelected(true);
    }

    private void select(View picked) {
        for (int index = 0; index < strip.getChildCount(); index++) strip.getChildAt(index).setSelected(false);
        picked.setSelected(true);
    }

    /** The launcher activity's create, then the main screen reading its pending tab. */
    private Intent iconStart() {
        Intent launch = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER);
        activity.setIntent(launch);
        LandingTab.onLauncherCreate(activity, false);
        LandingTab.beforePendingTab(activity, launch);
        return launch;
    }

    private void layout() {
        activity.getWindow().getDecorView().getViewTreeObserver().dispatchOnGlobalLayout();
    }

    private static String report() {
        return String.join("\n", HookStatus.report());
    }

    @Test public void aNamedBoardAloneMarksAStartFromTheIcon() {
        Intent launch = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER);
        activity.setIntent(launch);
        LandingTab.onLauncherCreate(activity, false);
        assertFalse("no tab and no board", launch.hasExtra(LandingTab.MARK));
        OpeningBoard.BOARD.save("Recipes");
        LandingTab.onLauncherCreate(activity, false);
        assertTrue(launch.hasExtra(LandingTab.MARK));
    }

    @Test public void theBoardsTabIsTappedOnceWhenItComes() {
        OpeningBoard.BOARD.save("  recipes ");
        addTab("All");
        Intent main = iconStart();
        assertFalse("Home needs no pending tab", main.hasExtra(LandingTab.PENDING_TAB));
        layout();
        assertEquals("the board tabs haven't come yet", List.of(), tapped);
        addTab("Travel");
        addTab("Recipes");
        layout();
        assertEquals("matched without case or spaces", List.of("Recipes"), tapped);
        assertTrue(strip.getChildAt(2).isSelected());
        layout();
        assertEquals("once", List.of("Recipes"), tapped);
        assertTrue(report(), report().contains(OpeningBoard.OPENED));
    }

    @Test public void aTabThePersonPicksFirstWins() {
        OpeningBoard.BOARD.save("Recipes");
        addTab("All");
        addTab("Travel");
        iconStart();
        layout();
        select(strip.getChildAt(1));
        addTab("Recipes");
        layout();
        assertEquals(List.of(), tapped);
        assertTrue(strip.getChildAt(1).isSelected());
        assertTrue(report(), report().contains("opening board left, another tab was picked"));
    }

    @Test public void itGivesUpWhenTheTabNeverComes() {
        OpeningBoard.BOARD.save("Recipes");
        addTab("All");
        iconStart();
        now += OpeningBoard.WAIT_MS + 1;
        addTab("Recipes");
        layout();
        assertEquals(List.of(), tapped);
        assertTrue(report(), report().contains("opening board not found"));
    }

    @Test public void anOpeningTabOtherThanHomeLeavesHomeAlone() {
        OpeningBoard.BOARD.save("Recipes");
        LandingTab.TAB.save(LandingTab.SAVED);
        addTab("All");
        addTab("Recipes");
        Intent main = iconStart();
        assertEquals(LandingTab.SAVED, main.getStringExtra(LandingTab.PENDING_TAB));
        layout();
        assertEquals(List.of(), tapped);
    }

    @Test public void linksPausedAndOlderBuildsNeverTap() {
        OpeningBoard.BOARD.save("Recipes");
        addTab("All");
        addTab("Recipes");

        Intent link = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER);
        activity.setIntent(link);
        LandingTab.onLauncherCreate(activity, false);
        link.putExtra(LandingTab.DEEPLINK, true);
        LandingTab.beforePendingTab(activity, link);
        layout();
        assertEquals("a deep link", List.of(), tapped);

        PatchFamilyForTests.capabilities(EnumSet.noneOf(PatchFamily.Capability.class));
        iconStart();
        layout();
        assertEquals("a build without the opening tab hook", List.of(), tapped);
        PatchFamilyForTests.capabilities(EnumSet.of(PatchFamily.Capability.LANDING_TAB));

        PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
        Intent paused = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER);
        activity.setIntent(paused);
        paused.putExtra(LandingTab.MARK, true);
        LandingTab.beforePendingTab(activity, paused);
        layout();
        assertEquals("paused", List.of(), tapped);
    }

    @Test public void allIsNeverTheBoardsTab() {
        OpeningBoard.BOARD.save("All");
        addTab("All");
        addTab("Travel");
        iconStart();
        strip.getChildAt(0).setSelected(false);
        layout();
        assertEquals(List.of(), tapped);
    }
}
