/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushpinterest.extension.pinterest.ads;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;

import app.hushpinterest.extension.pinterest.actions.SavedRecordForTests;
import app.hushpinterest.extension.pinterest.settings.FamilyNames;
import app.hushpinterest.extension.pinterest.settings.PatchFamily;
import app.hushpinterest.extension.pinterest.settings.PatchFamilyForTests;
import app.hushpinterest.extension.pinterest.settings.Settings;
import app.hushpinterest.extension.shared.SettingsContextRule;
import app.hushpinterest.extension.shared.diagnostics.HookStatus;
import app.hushpinterest.extension.shared.settings.HushPinterestPause;
import app.hushpinterest.extension.shared.settings.PauseForTests;

/**
 * Hide pins you've already saved, against stand-ins shaped like the pins the S22's Home and board
 * logged on 14.41.0: a Home pin someone else repinned has is_repin and nothing else, and a pin on your
 * own board has is_owned_by_viewer and pinned_to_board set as well.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class SavedPinsTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.FIELD)
    @interface Json {
        String value();

        String[] alternate() default {};
    }

    static final class Board {
        @Json("id") String id = "board";
    }

    static final class Pin {
        @Json("id") String id;
        @Json("grid_title") String gridTitle = "";
        @Json("is_repin") Boolean repin;
        @Json("is_owned_by_viewer") Boolean owned;
        @Json("pinned_to_board") Board board;
        @Json("pinned_to_profile") Boolean profile;

        Pin(String id) {
            this.id = id;
        }

        @Override public String toString() {
            return id;
        }
    }

    /** No pin fields at all: a module's intro or anything else a page can carry. */
    static final class Intro {
        @Json("pinned_to_board") Board board = new Board();

        @Override public String toString() {
            return "intro";
        }
    }

    private final Pin fresh = new Pin("fresh");
    private final Pin repinned = new Pin("repinned");
    private final Pin saved = new Pin("saved");
    private final Pin owned = new Pin("owned");

    @Before
    public void shapes() {
        repinned.repin = true;
        repinned.owned = false;
        saved.board = new Board();
        owned.owned = true;
        PatchFamilyForTests.capabilities(EnumSet.of(PatchFamily.Capability.FEED_SAVED_PINS, PatchFamily.Capability.SAVE_AND_DOWNLOAD,
                PatchFamily.Capability.FEED_SAVED_SEARCH, PatchFamily.Capability.FEED_SAVED_RELATED));
    }

    @After
    public void restore() {
        PatchFamilyForTests.capabilities(null);
        PauseForTests.resume();
        Settings.HIDE_SAVED_PINS.resetToDefault();
        Settings.HIDE_SAVED_PINS_ELSEWHERE.resetToDefault();
        Settings.SAVE_DOWNLOADED_PINS.resetToDefault();
        ModelFields.clearForTests();
        ModuleItems.clearForTests();
        HookStatus.clear();
    }

    private static String report() {
        return String.join("\n", HookStatus.report());
    }

    @Test
    public void itStartsOffAndAsksHomeForNothingExtra() {
        assertFalse(Settings.HIDE_SAVED_PINS.get());
        String fields = "pin.{id,title},board.{id}";
        assertSame(fields, SavedPins.homeFields(fields));
        assertFalse(SavedPins.active());
    }

    @Test
    public void theFieldGoesAmongThePinsOwnWhereverTheyAre() {
        assertEquals("pin.{pinned_to_board,id,title},board.{id}", SavedPins.askingSaved("pin.{id,title},board.{id}"));
        assertEquals("board.{id},pin.{pinned_to_board,id},user.{id}", SavedPins.askingSaved("board.{id},pin.{id},user.{id}"));
    }

    /** Home comes up empty with "Oops, something went wrong!" when its request names this one. */
    @Test
    public void homeIsNeverAskedForTheProfileField() {
        assertFalse(SavedPins.askingSaved("pin.{id,title},board.{id}").contains(SavedPins.PINNED_TO_PROFILE));
        Settings.HIDE_SAVED_PINS.save(true);
        assertFalse(SavedPins.homeFields("pin.{id}").contains(SavedPins.PINNED_TO_PROFILE));
    }

    /** A set with no pin fields of its own isn't touched, nor is a word that only ends in "pin". */
    @Test
    public void aListWithoutThePinsOwnFieldsStaysAsItWas() {
        for (String fields : Arrays.asList("", "board.{id}", "storypin.{id}", "board.{id},storypin.{id}", "pin.{id")) {
            assertSame(fields, SavedPins.askingSaved(fields));
        }
    }

    @Test
    public void aListThatAlreadyNamesItStaysAsItWas() {
        String fields = "pin.{id,pinned_to_board,title},board.{id}";
        assertSame(fields, SavedPins.askingSaved(fields));
        String other = "pin.{pinned_to_board_id},board.{id}";
        assertEquals("pin.{pinned_to_board,pinned_to_board_id},board.{id}", SavedPins.askingSaved(other));
    }

    @Test
    public void eitherSwitchAsksAndPauseStopsBoth() {
        String fields = "pin.{id}";
        Settings.HIDE_SAVED_PINS.save(true);
        assertEquals("pin.{pinned_to_board,id}", SavedPins.homeFields(fields));
        Settings.HIDE_SAVED_PINS.save(false);
        Settings.SAVE_DOWNLOADED_PINS.save(true);
        assertEquals("pin.{pinned_to_board,id}", SavedPins.homeFields(fields));
        PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
        assertSame(fields, SavedPins.homeFields(fields));
    }

    /** A build where only the other patch went in has nothing that reads the answer, so it never asks. */
    @Test
    public void aSwitchWhosePatchIsOutAsksNothing() {
        PatchFamilyForTests.capabilities(EnumSet.of(PatchFamily.Capability.FEED_SAVED_PINS));
        Settings.SAVE_DOWNLOADED_PINS.save(true);
        String fields = "pin.{id}";
        assertSame(fields, SavedPins.homeFields(fields));
        PatchFamilyForTests.capabilities(EnumSet.of(PatchFamily.Capability.SAVE_AND_DOWNLOAD));
        Settings.SAVE_DOWNLOADED_PINS.resetToDefault();
        Settings.HIDE_SAVED_PINS.save(true);
        assertSame(fields, SavedPins.homeFields(fields));
    }

    @Test
    public void nullHandsBackNull() {
        Settings.HIDE_SAVED_PINS.save(true);
        assertEquals(null, SavedPins.homeFields(null));
        SavedPins.homePage(null);
        SavedPins.prune(null);
    }

    /**
     * A pin on your board and one you own go, in place, and the rest keep their order. A repin of
     * someone else's stays, since that only says it was saved from somewhere, and so does what isn't a pin.
     */
    @Test
    public void savedAndOwnedPinsLeaveAndTheRestKeepTheirOrder() {
        Intro intro = new Intro();
        List<Object> page = new ArrayList<>(Arrays.asList(fresh, saved, repinned, owned, intro));
        SavedPins.prune(page);
        assertEquals(Arrays.asList(fresh, repinned, intro), page);
        assertTrue(report(), report().contains(FamilyNames.FILTER_FEED) && report().contains("saved pin removed 2"));
    }

    /** Pinterest's default save goes to your profile with no board, so that field alone would miss it. */
    @Test
    public void aPinOnYourProfileLeavesAndOneThatSaysItIsntStays() {
        Pin onProfile = new Pin("onProfile");
        onProfile.profile = true;
        Pin notOnProfile = new Pin("notOnProfile");
        notOnProfile.profile = false;
        List<Object> page = new ArrayList<>(Arrays.asList(onProfile, notOnProfile));
        SavedPins.prune(page);
        assertEquals(Arrays.asList(notOnProfile), page);
    }

    /** A pin saved here that Home sends back with nothing set, as a response that leaves the fields out would. */
    @Test
    public void aPinInTheLocalRecordLeaves() {
        SavedRecordForTests.add("recorded");
        Pin recorded = new Pin("recorded");
        List<Object> page = new ArrayList<>(Arrays.asList(fresh, recorded));
        SavedPins.prune(page);
        assertEquals(Arrays.asList(fresh), page);
    }

    @Test
    public void anEmptyPageIsLeftAlone() {
        SavedPins.prune(Collections.emptyList());
        assertFalse(report(), report().contains("saved pin removed"));
    }

    /** The switch reads off while paused, so a page that arrives then keeps every pin. */
    @Test
    public void pauseTurnsThePageHookOff() {
        Settings.HIDE_SAVED_PINS.save(true);
        assertTrue(SavedPins.active());
        PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
        assertFalse(SavedPins.active());
    }

    // #34: search results and More to explore, on a switch of their own.

    @Test
    public void searchAndMoreToExploreStartOffAndAskForNothingExtra() {
        assertFalse(Settings.HIDE_SAVED_PINS_ELSEWHERE.get());
        String fields = "pin.{id,title},board.{id}";
        assertSame(fields, SavedPins.elsewhereFields(fields));
        List<Object> page = Arrays.asList(fresh, saved);
        assertSame(page, SavedPins.searchPage(page));
        assertFalse(SavedPins.dropRelated(saved));
    }

    /** Home's switch is about Home: a search for new pins still shows the saved ones until this one is on. */
    @Test
    public void theHomeSwitchLeavesSearchAndMoreToExploreAlone() {
        Settings.HIDE_SAVED_PINS.save(true);
        String fields = "pin.{id}";
        assertSame(fields, SavedPins.elsewhereFields(fields));
        List<Object> page = Arrays.asList(fresh, saved);
        assertSame(page, SavedPins.searchPage(page));
        assertFalse(SavedPins.dropRelated(saved));
    }

    @Test
    public void onTheRequestsAskWhetherEachPinIsSavedButNeverForTheProfileField() {
        Settings.HIDE_SAVED_PINS_ELSEWHERE.save(true);
        assertEquals("pin.{pinned_to_board,id,title},board.{id}", SavedPins.elsewhereFields("pin.{id,title},board.{id}"));
        assertFalse(SavedPins.elsewhereFields("pin.{id}").contains(SavedPins.PINNED_TO_PROFILE));
        String already = "pin.{id,pinned_to_board}";
        assertSame(already, SavedPins.elsewhereFields(already));
        assertEquals(null, SavedPins.elsewhereFields(null));
    }

    /** A page Pinterest built as a read-only list can't lose items, so the saved ones go from a copy. */
    @Test
    public void aSearchPageComesBackWithoutItsSavedPinsAndPinterestsPageUntouched() {
        Settings.HIDE_SAVED_PINS_ELSEWHERE.save(true);
        SavedRecordForTests.add("quickSaved");
        Pin quickSaved = new Pin("quickSaved");
        Intro intro = new Intro();
        List<Object> page = Collections.unmodifiableList(Arrays.asList(fresh, saved, repinned, owned, quickSaved, intro));
        List<?> shown = SavedPins.searchPage(page);
        assertEquals(Arrays.asList(fresh, repinned, intro), shown);
        assertEquals(6, page.size());
        assertTrue(report(), report().contains(FamilyNames.FILTER_FEED) && report().contains("saved pin removed 3"));
    }

    @Test
    public void aSearchPageWithNothingSavedIsHandedBackAsItCame() {
        Settings.HIDE_SAVED_PINS_ELSEWHERE.save(true);
        List<Object> page = Arrays.asList(fresh, repinned);
        assertSame(page, SavedPins.searchPage(page));
        List<Object> empty = Collections.emptyList();
        assertSame(empty, SavedPins.searchPage(empty));
        assertSame(null, SavedPins.searchPage(null));
    }

    /** More to explore's own filter drops what this says to, and judges everything else itself. */
    @Test
    public void moreToExploreDropsSavedPinsAndKeepsNewOnes() {
        Settings.HIDE_SAVED_PINS_ELSEWHERE.save(true);
        SavedRecordForTests.add("quickSaved");
        assertTrue(SavedPins.dropRelated(saved));
        assertTrue(SavedPins.dropRelated(owned));
        assertTrue(SavedPins.dropRelated(new Pin("quickSaved")));
        assertFalse(SavedPins.dropRelated(fresh));
        assertFalse(SavedPins.dropRelated(repinned));
        assertFalse(SavedPins.dropRelated(new Intro()));
        assertFalse(SavedPins.dropRelated(null));
        assertTrue(report(), report().contains("saved pin removed 3"));
    }

    @Test
    public void pauseTurnsSearchAndMoreToExploreOff() {
        Settings.HIDE_SAVED_PINS_ELSEWHERE.save(true);
        PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
        String fields = "pin.{id}";
        assertSame(fields, SavedPins.elsewhereFields(fields));
        List<Object> page = Arrays.asList(fresh, saved);
        assertSame(page, SavedPins.searchPage(page));
        assertFalse(SavedPins.dropRelated(saved));
    }

    /** A build where search's hooks went in and More to explore's didn't still asks search, and only drops there. */
    @Test
    public void eachHalfWorksOnTheHookItHas() {
        Settings.HIDE_SAVED_PINS_ELSEWHERE.save(true);
        PatchFamilyForTests.capabilities(EnumSet.of(PatchFamily.Capability.FEED_SAVED_SEARCH));
        assertEquals("pin.{pinned_to_board,id}", SavedPins.elsewhereFields("pin.{id}"));
        assertEquals(Arrays.asList(fresh), SavedPins.searchPage(Arrays.asList(fresh, saved)));
        assertFalse(SavedPins.dropRelated(saved));
        PatchFamilyForTests.capabilities(EnumSet.of(PatchFamily.Capability.FEED_SAVED_PINS));
        String fields = "pin.{id}";
        assertSame(fields, SavedPins.elsewhereFields(fields));
        List<Object> page = Arrays.asList(fresh, saved);
        assertSame(page, SavedPins.searchPage(page));
    }
}
