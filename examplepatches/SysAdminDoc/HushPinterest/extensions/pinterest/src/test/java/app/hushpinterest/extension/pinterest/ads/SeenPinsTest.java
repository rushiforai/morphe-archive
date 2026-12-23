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
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import java.io.DataOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

import app.hushpinterest.extension.pinterest.settings.FamilyNames;
import app.hushpinterest.extension.pinterest.settings.PatchFamily;
import app.hushpinterest.extension.pinterest.settings.PatchFamilyForTests;
import app.hushpinterest.extension.pinterest.settings.Settings;
import app.hushpinterest.extension.shared.SettingsContextRule;
import app.hushpinterest.extension.shared.diagnostics.HookStatus;
import app.hushpinterest.extension.shared.settings.BaseSettings;
import app.hushpinterest.extension.shared.settings.HushPinterestPause;
import app.hushpinterest.extension.shared.settings.PauseForTests;
import app.hushpinterest.extension.shared.settings.preference.LogBufferManager;

/**
 * Hide pins you've already seen (#52), against stand-ins with a pin's id and grid title. A stand-in
 * is handed to {@link SeenPins#shown} as its own cell, the way the unpatched stub reads it.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class SeenPinsTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.FIELD)
    @interface Json {
        String value();

        String[] alternate() default {};
    }

    static final class Pin {
        @Json("id") String id;
        @Json("grid_title") String gridTitle = "";

        Pin(String id) {
            this.id = id;
        }

        @Override public String toString() {
            return id;
        }
    }

    /** A story or anything else a page carries that isn't a pin. */
    static final class Story {
        @Json("id") String id = "777";
        @Json("story_type") String storyType = "ideas_for_you";

        @Override public String toString() {
            return "story";
        }
    }

    private static final long START = TimeUnit.DAYS.toMillis(20_000);
    private final Pin first = new Pin("100");
    private final Pin second = new Pin("200");
    private final Pin third = new Pin("300");

    @Before
    public void installed() {
        SeenPins.clearForTests();
        SeenPins.nowForTests = START;
        PatchFamilyForTests.capabilities(EnumSet.of(PatchFamily.Capability.FEED_SEEN_PINS, PatchFamily.Capability.FEED_SAVED_SEARCH));
    }

    @After
    public void restore() {
        PatchFamilyForTests.capabilities(null);
        PauseForTests.resume();
        Settings.HIDE_SEEN_PINS.resetToDefault();
        Settings.HIDE_SEEN_PINS_SEARCH.resetToDefault();
        Settings.HIDE_SAVED_PINS_ELSEWHERE.resetToDefault();
        SeenPins.FOR.resetToDefault();
        SeenPins.KEEP.resetToDefault();
        SeenPins.clearForTests();
        ModelFields.clearForTests();
        ModuleItems.clearForTests();
        HookStatus.clear();
    }

    private static List<Object> page(Object... items) {
        return new ArrayList<>(Arrays.asList(items));
    }

    private static String report() {
        return String.join("\n", HookStatus.report());
    }

    /** Starts the app over: what's in memory goes, and the file is read again. */
    private static void restart() {
        SeenPinStore.write();
        SeenPinStore.resetForTests();
    }

    private static void later(long millis) {
        SeenPins.nowForTests += millis;
    }

    @Test
    public void itStartsOffAndNotesNothing() {
        assertFalse(Settings.HIDE_SEEN_PINS.get());
        assertFalse(Settings.HIDE_SEEN_PINS_SEARCH.get());
        assertEquals(SeenPins.FOREVER, SeenPins.FOR.get());
        List<Object> home = page(first, second);
        SeenPins.homePage(home);
        SeenPins.shown(first);
        SeenPins.homePage(home);
        assertEquals(Arrays.asList(first, second), home);
        assertEquals(0, SeenPins.remembered());
    }

    /** What Home brought and came on screen leaves Home's next pages; what never came on screen stays. */
    @Test
    public void aPinHomeBroughtLeavesOnceItsCellCameOnScreen() {
        Settings.HIDE_SEEN_PINS.save(true);
        List<Object> home = page(first, second);
        SeenPins.homePage(home);
        assertEquals(Arrays.asList(first, second), home);
        SeenPins.shown(first);
        assertEquals(1, SeenPins.remembered());
        List<Object> next = page(third, first, second);
        SeenPins.homePage(next);
        assertEquals(Arrays.asList(third, second), next);
        assertTrue(report(), report().contains(FamilyNames.FILTER_FEED) && report().contains("seen pin removed 1"));
    }

    /** Boards, More to explore and search show pins in the same cells, and none of those count on their own. */
    @Test
    public void aPinNoHomePageBroughtIsNeverNoted() {
        Settings.HIDE_SEEN_PINS.save(true);
        SeenPins.shown(first);
        assertEquals(0, SeenPins.remembered());
        // A search page notes nothing while only the Home switch is on.
        List<?> results = Arrays.asList(second);
        assertSame(results, SavedPins.searchPage(results));
        SeenPins.shown(second);
        assertEquals(0, SeenPins.remembered());
    }

    @Test
    public void whatIsntAPinStays() {
        Settings.HIDE_SEEN_PINS.save(true);
        Story story = new Story();
        Pin noId = new Pin(null);
        Pin oddId = new Pin("not a number");
        List<Object> home = page(story, noId, oddId);
        SeenPins.homePage(home);
        SeenPins.shown(story);
        SeenPins.shown(noId);
        SeenPins.shown(oddId);
        SeenPins.shown(null);
        SeenPins.homePage(home);
        assertEquals(Arrays.asList(story, noId, oddId), home);
        assertEquals(0, SeenPins.remembered());
    }

    /** With the search switch on, search notes what it brings and leaves out what's been seen anywhere it counts. */
    @Test
    public void searchWorksTheSameWayOnItsOwnSwitch() {
        Settings.HIDE_SEEN_PINS.save(true);
        List<Object> home = page(first);
        SeenPins.homePage(home);
        SeenPins.shown(first);
        // Off: search keeps a pin seen on Home, and its own pins don't count.
        List<?> results = Arrays.asList(first, second);
        assertSame(results, SavedPins.searchPage(results));
        SeenPins.shown(second);
        assertEquals(1, SeenPins.remembered());
        // On: the pin seen on Home leaves search, and a pin seen in search counts too.
        Settings.HIDE_SEEN_PINS_SEARCH.save(true);
        assertEquals(Arrays.asList(second), SavedPins.searchPage(results));
        SeenPins.shown(second);
        assertEquals(2, SeenPins.remembered());
        List<?> more = Arrays.asList(second, third);
        assertEquals(Arrays.asList(third), SavedPins.searchPage(more));
        List<Object> nextHome = page(second, third);
        SeenPins.homePage(nextHome);
        assertEquals(Arrays.asList(third), nextHome);
    }

    /** Search alone, with the Home switch off: Home is left as it was. */
    @Test
    public void theSearchSwitchAloneLeavesHomeAlone() {
        Settings.HIDE_SEEN_PINS_SEARCH.save(true);
        List<?> results = Arrays.asList(first, second);
        assertSame(results, SavedPins.searchPage(results));
        SeenPins.shown(first);
        assertEquals(Arrays.asList(second), SavedPins.searchPage(results));
        List<Object> home = page(first, second);
        SeenPins.homePage(home);
        assertEquals(Arrays.asList(first, second), home);
    }

    /** A build without search's page hook has no search switch to read. */
    @Test
    public void searchNeedsItsHook() {
        PatchFamilyForTests.capabilities(EnumSet.of(PatchFamily.Capability.FEED_SEEN_PINS));
        Settings.HIDE_SEEN_PINS_SEARCH.save(true);
        assertFalse(SeenPins.searchActive());
        List<?> results = Arrays.asList(first);
        assertSame(results, SeenPins.searchPage(results));
    }

    /** A build where the cell hook didn't go in notes and drops nothing. */
    @Test
    public void nothingWithoutItsHook() {
        Settings.HIDE_SEEN_PINS.save(true);
        SeenPins.homePage(page(first));
        PatchFamilyForTests.capabilities(EnumSet.noneOf(PatchFamily.Capability.class));
        SeenPins.shown(first);
        assertEquals(0, SeenPins.remembered());
        PatchFamilyForTests.capabilities(EnumSet.of(PatchFamily.Capability.FEED_SEEN_PINS));
        SeenPins.shown(first);
        PatchFamilyForTests.capabilities(EnumSet.noneOf(PatchFamily.Capability.class));
        List<Object> home = page(first);
        SeenPins.homePage(home);
        assertEquals(Arrays.asList(first), home);
    }

    @Test
    public void pauseStopsNotingAndHiding() {
        Settings.HIDE_SEEN_PINS.save(true);
        SeenPins.homePage(page(first, second));
        SeenPins.shown(first);
        PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
        SeenPins.shown(second);
        List<Object> home = page(first, second);
        SeenPins.homePage(home);
        assertEquals(Arrays.asList(first, second), home);
        PauseForTests.resume();
        SeenPins.homePage(home);
        assertEquals(Arrays.asList(second), home);
    }

    /** A day, a week and a month each let a seen pin back after that long; forever doesn't. */
    @Test
    public void eachLengthLetsAPinBackAfterItsTime() {
        Settings.HIDE_SEEN_PINS.save(true);
        SeenPins.homePage(page(first));
        SeenPins.shown(first);
        long[] lengths = {TimeUnit.DAYS.toMillis(1), TimeUnit.DAYS.toMillis(7), TimeUnit.DAYS.toMillis(30)};
        String[] names = {SeenPins.DAY, SeenPins.WEEK, SeenPins.MONTH};
        for (int at = 0; at < names.length; at++) {
            SeenPins.FOR.save(names[at]);
            SeenPins.nowForTests = START + lengths[at] - TimeUnit.MINUTES.toMillis(1);
            List<Object> inside = page(first);
            SeenPins.homePage(inside);
            assertEquals(names[at], 0, inside.size());
            SeenPins.nowForTests = START + lengths[at] + TimeUnit.MINUTES.toMillis(1);
            List<Object> after = page(first);
            SeenPins.homePage(after);
            assertEquals(names[at], 1, after.size());
        }
        SeenPins.FOR.save(SeenPins.FOREVER);
        SeenPins.nowForTests = START + TimeUnit.DAYS.toMillis(3650);
        List<Object> years = page(first);
        SeenPins.homePage(years);
        assertEquals(0, years.size());
    }

    /** A pin that came back after its time and is seen again stays out for a new stretch. */
    @Test
    public void seenAgainStartsItsTimeOver() {
        Settings.HIDE_SEEN_PINS.save(true);
        SeenPins.FOR.save(SeenPins.DAY);
        SeenPins.homePage(page(first));
        SeenPins.shown(first);
        later(TimeUnit.DAYS.toMillis(2));
        List<Object> back = page(first);
        SeenPins.homePage(back);
        assertEquals(1, back.size());
        SeenPins.shown(first);
        later(TimeUnit.HOURS.toMillis(12));
        List<Object> again = page(first);
        SeenPins.homePage(again);
        assertEquals(0, again.size());
    }

    @Test
    public void whatsSeenOutlastsARestart() {
        Settings.HIDE_SEEN_PINS.save(true);
        SeenPins.homePage(page(first, second));
        SeenPins.shown(first);
        SeenPins.shown(second);
        restart();
        assertEquals(2, SeenPins.remembered());
        List<Object> home = page(first, second, third);
        SeenPins.homePage(home);
        assertEquals(Arrays.asList(third), home);
    }

    /** Scrolling up and down shows a cell again and again; it adds no line until an hour on. */
    @Test
    public void aPinSeenAgainSoonAddsNothing() {
        Settings.HIDE_SEEN_PINS.save(true);
        SeenPins.homePage(page(first));
        SeenPins.shown(first);
        int lines = SeenPinStore.linesForTests();
        later(TimeUnit.MINUTES.toMillis(59));
        SeenPins.shown(first);
        assertEquals(lines, SeenPinStore.linesForTests());
        later(TimeUnit.MINUTES.toMillis(2));
        SeenPins.shown(first);
        assertEquals(lines + 1, SeenPinStore.linesForTests());
    }

    /** Forget lets every seen pin show again, and a second tap brings them back with what was seen since. */
    @Test
    public void forgetAndBringBack() {
        Settings.HIDE_SEEN_PINS.save(true);
        SeenPins.homePage(page(first, second, third));
        SeenPins.shown(first);
        SeenPins.shown(second);
        assertEquals(0, SeenPins.forgotten());
        assertEquals(2, SeenPins.forget());
        assertEquals(0, SeenPins.remembered());
        assertEquals(2, SeenPins.forgotten());
        List<Object> fresh = page(first, second, third);
        SeenPins.homePage(fresh);
        assertEquals(3, fresh.size());
        SeenPins.shown(third);
        assertEquals(2, SeenPins.bringBack());
        assertEquals(0, SeenPins.forgotten());
        assertEquals(3, SeenPins.remembered());
        restart();
        assertEquals(3, SeenPins.remembered());
        assertEquals(3, SeenPins.forget());
        restart();
        assertEquals(0, SeenPins.remembered());
        assertEquals(0, SeenPins.forget());
    }

    private static File file(String name) {
        return new File(RuntimeEnvironment.getApplication().getFilesDir(), name);
    }

    /** A sorted file's length: header, lines, and the first ID of every block. */
    private static long sortedLength(int pins) {
        return SeenPinStore.SORTED_HEADER + (long) SeenPinStore.LINE * pins + 8L * SeenPinStore.blocks(pins);
    }

    /** A sorted file of pins 1 to [count], pin n seen at minute [first] + n, written the way a save writes it. */
    private static void sortedFile(int count, int first) throws Exception {
        long[] ids = new long[count];
        int[] minutes = new int[count];
        for (int at = 0; at < count; at++) {
            ids[at] = at + 1;
            minutes[at] = first + at + 1;
        }
        SeenPinStore.fold(new SeenPinStore.Source[]{SeenPinStore.Source.of(ids, minutes)}, Integer.MAX_VALUE,
                file(SeenPinStore.SORTED));
    }

    /** Past the limit the oldest go first, at the save that follows, lower IDs first among pins seen the same minute. */
    @Test
    public void theOldestGoPastTheLimit() {
        SeenPins.KEEP.save("1000");
        int minute = SeenPins.minute();
        for (long id = 1; id <= 1010; id++) SeenPinStore.record(id, minute);
        SeenPinStore.write();
        assertEquals(1000, SeenPinStore.size());
        assertEquals(1000, SeenPinStore.sortedForTests());
        assertFalse(SeenPinStore.seenSince(10, Integer.MIN_VALUE));
        assertTrue(SeenPinStore.seenSince(11, Integer.MIN_VALUE));
        assertTrue(SeenPinStore.seenSince(1010, Integer.MIN_VALUE));
        assertEquals(sortedLength(1000), file(SeenPinStore.SORTED).length());
        // The fold empties the log, and a pin seen hour after hour never lets it grow far.
        assertEquals(4, file(SeenPinStore.FILE).length());
        for (int again = 1; again <= 2 * SeenPinStore.MERGE_AT; again++) {
            SeenPinStore.record(1010, minute + again * SeenPinStore.REFRESH_MINUTES);
        }
        SeenPinStore.write();
        assertEquals(4, file(SeenPinStore.FILE).length());
        restart();
        assertEquals(1000, SeenPinStore.size());
        assertTrue(SeenPinStore.seenSince(1010, minute + 2 * SeenPinStore.MERGE_AT * SeenPinStore.REFRESH_MINUTES));
    }

    /** #54: a lower limit forgets the oldest pins past it at the next save, a higher one keeps them all. */
    @Test
    public void aNewLimitTakesHoldAtTheNextSave() {
        int minute = SeenPins.minute();
        for (long id = 1; id <= 1000; id++) SeenPinStore.record(id, minute + (int) id);
        SeenPinStore.write();
        assertEquals(1000, SeenPinStore.size());
        SeenPins.keep("100");
        assertEquals(100, SeenPins.limit());
        SeenPinStore.write();
        assertEquals(100, SeenPinStore.size());
        assertFalse(SeenPinStore.seenSince(900, Integer.MIN_VALUE));
        assertTrue(SeenPinStore.seenSince(901, Integer.MIN_VALUE));
        SeenPins.keep(SeenPins.UNLIMITED);
        for (long id = 1001; id <= 1200; id++) SeenPinStore.record(id, minute + (int) id);
        SeenPinStore.write();
        restart();
        assertEquals(300, SeenPinStore.size());
    }

    /** What the setting reads as: a number in range, unlimited, or the old 50,000 for anything else. */
    @Test
    public void theLimitReadsOnlyWhatItCanKeep() {
        assertEquals(50_000, SeenPins.limit());
        assertEquals(Integer.MAX_VALUE, SeenPins.limitOf(SeenPins.UNLIMITED));
        assertEquals(100, SeenPins.limitOf("100"));
        assertEquals(1_000_000, SeenPins.limitOf("1000000"));
        assertEquals(100_000_000, SeenPins.limitOf("100000000"));
        for (String odd : new String[]{null, "", "99", "100000001", "-5", "lots", "1e6", "99999999999999999999"}) {
            assertEquals(odd, 50_000, SeenPins.limitOf(odd));
        }
    }

    /**
     * 0.0.15 kept every pin in one log it read whole into memory. Its file is read as a log, and the
     * next save folds its pins into the sorted file and starts the log over, so nothing seen is lost.
     */
    @Test
    public void theOldFileMovesIntoTheSortedOne() throws Exception {
        int minute = SeenPins.minute();
        try (DataOutputStream out = new DataOutputStream(new java.io.BufferedOutputStream(
                new FileOutputStream(file(SeenPinStore.FILE))))) {
            out.writeInt(SeenPinStore.MAGIC);
            for (long id = 50_000; id >= 1; id--) {
                out.writeLong(id * 7919);
                out.writeInt(minute - (int) id);
            }
        }
        assertEquals(50_000, SeenPinStore.size());
        SeenPinStore.write();
        assertEquals(50_000, SeenPinStore.sortedForTests());
        assertEquals(0, SeenPinStore.inMemoryForTests());
        assertEquals(4, file(SeenPinStore.FILE).length());
        restart();
        assertEquals(50_000, SeenPinStore.size());
        assertEquals(0, SeenPinStore.inMemoryForTests());
        assertTrue(SeenPinStore.seenSince(7919, minute - 1));
        assertFalse(SeenPinStore.seenSince(7919, minute));
        assertTrue(SeenPinStore.seenSince(50_000L * 7919, Integer.MIN_VALUE));
        assertFalse(SeenPinStore.seenSince(7920, Integer.MIN_VALUE));
        assertFalse(SeenPinStore.seenSince(50_001L * 7919, Integer.MIN_VALUE));
    }

    /**
     * #54: a million pins live in the sorted file, not in memory, and a lookup reads one block. Past
     * a limit of a million, a save drops exactly the oldest; unlimited keeps them all.
     */
    @Test
    public void aMillionPinsStayOnDisk() throws Exception {
        int minute = SeenPins.minute() - 2_000_000;
        sortedFile(1_000_000, minute);
        SeenPins.KEEP.save("1000000");
        assertEquals(1_000_000, SeenPinStore.size());
        assertEquals(0, SeenPinStore.inMemoryForTests());
        assertTrue(SeenPinStore.seenSince(1, Integer.MIN_VALUE));
        assertTrue(SeenPinStore.seenSince(256, Integer.MIN_VALUE));
        assertTrue(SeenPinStore.seenSince(257, Integer.MIN_VALUE));
        assertTrue(SeenPinStore.seenSince(1_000_000, minute + 1_000_000));
        assertFalse(SeenPinStore.seenSince(1_000_000, minute + 1_000_001));
        assertFalse(SeenPinStore.seenSince(0, Integer.MIN_VALUE));
        assertFalse(SeenPinStore.seenSince(1_000_001, Integer.MIN_VALUE));
        for (long id = 2_000_001; id <= 2_000_000 + SeenPinStore.MERGE_AT; id++) SeenPinStore.record(id, SeenPins.minute());
        // Seen just now, the newest pins answer from memory until the save.
        assertTrue(SeenPinStore.seenSince(2_000_001, SeenPins.minute()));
        SeenPinStore.write();
        assertEquals(1_000_000, SeenPinStore.sortedForTests());
        assertEquals(0, SeenPinStore.inMemoryForTests());
        assertFalse(SeenPinStore.seenSince(SeenPinStore.MERGE_AT, Integer.MIN_VALUE));
        assertTrue(SeenPinStore.seenSince(SeenPinStore.MERGE_AT + 1, Integer.MIN_VALUE));
        assertTrue(SeenPinStore.seenSince(2_000_000 + SeenPinStore.MERGE_AT, Integer.MIN_VALUE));
        assertEquals(sortedLength(1_000_000), file(SeenPinStore.SORTED).length());
        SeenPins.keep(SeenPins.UNLIMITED);
        for (long id = 3_000_001; id <= 3_000_000 + SeenPinStore.MERGE_AT; id++) SeenPinStore.record(id, SeenPins.minute());
        SeenPinStore.write();
        restart();
        assertEquals(1_000_000 + SeenPinStore.MERGE_AT, SeenPinStore.size());
        assertEquals(0, SeenPinStore.inMemoryForTests());
    }

    /** Forget and Bring back once pins are in the sorted file: the file goes aside, then comes back in. */
    @Test
    public void forgetAndBringBackTheSortedFile() throws Exception {
        sortedFile(5_000, SeenPins.minute() - 10_000);
        SeenPinStore.record(9_001, SeenPins.minute());
        assertEquals(5_001, SeenPins.forget());
        SeenPinStore.write();
        assertFalse(file(SeenPinStore.SORTED).exists());
        assertTrue(file(SeenPinStore.FORGOTTEN).exists());
        assertFalse(SeenPinStore.seenSince(1, Integer.MIN_VALUE));
        SeenPinStore.record(9_002, SeenPins.minute());
        assertEquals(5_001, SeenPins.bringBack());
        // Back at once, while the next save folds the file in.
        assertTrue(SeenPinStore.seenSince(1, Integer.MIN_VALUE));
        assertEquals(5_002, SeenPins.remembered());
        SeenPinStore.write();
        assertFalse(file(SeenPinStore.FORGOTTEN).exists());
        restart();
        assertEquals(5_002, SeenPins.remembered());
        assertTrue(SeenPinStore.seenSince(5_000, Integer.MIN_VALUE));
        assertTrue(SeenPinStore.seenSince(9_001, Integer.MIN_VALUE));
        // A Forget lasts until a restart: then what it took is gone for good.
        assertEquals(5_002, SeenPins.forget());
        restart();
        assertEquals(0, SeenPins.remembered());
        assertEquals(0, SeenPins.bringBack());
        assertFalse(file(SeenPinStore.FORGOTTEN).exists());
    }

    /** A Forget while a Bring back is still being folded in takes the brought file again, and the next Bring back returns it. */
    @Test
    public void forgetDuringABringBackKeepsTheFile() throws Exception {
        sortedFile(3_000, SeenPins.minute() - 10_000);
        assertEquals(3_000, SeenPins.forget());
        SeenPinStore.write();
        assertEquals(3_000, SeenPins.bringBack());
        assertEquals(3_000, SeenPins.forget());
        SeenPinStore.write();
        assertEquals(0, SeenPins.remembered());
        assertTrue(file(SeenPinStore.FORGOTTEN).exists());
        assertEquals(3_000, SeenPins.bringBack());
        SeenPinStore.write();
        restart();
        assertEquals(3_000, SeenPins.remembered());
        // An older Forget's file never comes back with a later one.
        assertEquals(3_000, SeenPins.forget());
        SeenPinStore.write();
        SeenPinStore.record(1, SeenPins.minute());
        SeenPinStore.write();
        assertEquals(1, SeenPins.forget());
        SeenPinStore.write();
        assertEquals(1, SeenPins.bringBack());
        assertEquals(1, SeenPins.remembered());
    }

    /** A sorted file of the wrong shape is never read as pins; it goes, and the log still counts. */
    @Test
    public void aSortedFileItCantReadGoes() throws Exception {
        try (DataOutputStream out = new DataOutputStream(new FileOutputStream(file(SeenPinStore.SORTED)))) {
            out.writeInt(SeenPinStore.SORTED_MAGIC);
            out.writeInt(5);
            out.writeLong(100);
            out.writeInt(SeenPins.minute());
        }
        assertEquals(0, SeenPinStore.size());
        assertFalse(file(SeenPinStore.SORTED).exists());
        assertFalse(SeenPinStore.seenSince(100, Integer.MIN_VALUE));
    }

    /** A file of another shape, or one a write cut off partway, never reads as pins it doesn't hold. */
    @Test
    public void aFileItCantReadIsWrittenOver() throws Exception {
        File file = new File(RuntimeEnvironment.getApplication().getFilesDir(), SeenPinStore.FILE);
        try (DataOutputStream out = new DataOutputStream(new FileOutputStream(file))) {
            out.writeInt(0x12345678);
            out.writeLong(100);
            out.writeInt(SeenPins.minute());
        }
        assertEquals(0, SeenPinStore.size());
        SeenPinStore.write();
        assertEquals(4, file.length());
        SeenPinStore.resetForTests();
        try (DataOutputStream out = new DataOutputStream(new FileOutputStream(file))) {
            out.writeInt(SeenPinStore.MAGIC);
            out.writeLong(100);
            out.writeInt(SeenPins.minute());
            out.writeLong(200);
        }
        assertEquals(1, SeenPinStore.size());
        assertTrue(SeenPinStore.seenSince(100, Integer.MIN_VALUE));
        SeenPinStore.write();
        assertEquals(4 + SeenPinStore.LINE, file.length());
    }

    /**
     * A folded file that can't take the sorted file's place (full storage, say) loses nothing: the
     * old file keeps answering, the folded pins wait in memory and the log, the part file goes, and
     * the next fold files them all.
     */
    @Test
    public void aFoldWhoseFileCantTakeItsPlaceKeepsEveryPin() throws Exception {
        SeenPins.KEEP.save(SeenPins.UNLIMITED);
        int minute = SeenPins.minute();
        sortedFile(1_000, minute - 10_000);
        for (long id = 2_001; id <= 2_000 + SeenPinStore.MERGE_AT; id++) SeenPinStore.record(id, minute);
        Path sorted = file(SeenPinStore.SORTED).toPath();
        SeenPinStore.moverForTests = (from, to, options) -> {
            if (to.equals(sorted)) throw new IOException("no room left");
            Files.move(from, to, options);
        };
        SeenPinStore.write();
        assertFalse(file(SeenPinStore.SORTED + ".new").exists());
        assertEquals(1_000, SeenPinStore.sortedForTests());
        assertEquals(SeenPinStore.MERGE_AT, SeenPinStore.inMemoryForTests());
        assertEquals(1_000 + SeenPinStore.MERGE_AT, SeenPinStore.size());
        assertTrue(SeenPinStore.seenSince(1, Integer.MIN_VALUE));
        assertTrue(SeenPinStore.seenSince(1_000, Integer.MIN_VALUE));
        assertTrue(SeenPinStore.seenSince(2_001, Integer.MIN_VALUE));
        assertTrue(SeenPinStore.seenSince(2_000 + SeenPinStore.MERGE_AT, Integer.MIN_VALUE));
        SeenPinStore.moverForTests = null;
        SeenPinStore.record(9_001, minute);
        SeenPinStore.write();
        assertEquals(1_001 + SeenPinStore.MERGE_AT, SeenPinStore.sortedForTests());
        assertEquals(0, SeenPinStore.inMemoryForTests());
        assertEquals(1_001 + SeenPinStore.MERGE_AT, SeenPinStore.size());
        restart();
        assertEquals(1_001 + SeenPinStore.MERGE_AT, SeenPinStore.size());
        assertTrue(SeenPinStore.seenSince(1, Integer.MIN_VALUE));
        assertTrue(SeenPinStore.seenSince(2_001, Integer.MIN_VALUE));
        assertTrue(SeenPinStore.seenSince(9_001, Integer.MIN_VALUE));
    }

    /** A failed fold after Bring back retries on the next save without losing restored pins across restart. */
    @Test
    public void aFailedFoldAfterBringBackRetriesOnNextSave() throws Exception {
        int minute = SeenPins.minute();
        sortedFile(300, minute - 10_000);
        SeenPinStore.record(9_001, minute);
        assertEquals(301, SeenPins.forget());
        SeenPinStore.write();
        assertTrue(file(SeenPinStore.FORGOTTEN).exists());
        assertEquals(301, SeenPins.bringBack());
        Path sorted = file(SeenPinStore.SORTED).toPath();
        SeenPinStore.moverForTests = (from, to, options) -> {
            if (to.equals(sorted)) throw new IOException("temporary error");
            Files.move(from, to, options);
        };
        SeenPinStore.write();
        assertTrue("FORGOTTEN stays until fold succeeds", file(SeenPinStore.FORGOTTEN).exists());
        SeenPinStore.moverForTests = null;
        // Next save with no new record() must retry the failed fold and merge FORGOTTEN back into SORTED.
        SeenPinStore.write();
        assertFalse(file(SeenPinStore.FORGOTTEN).exists());
        restart();
        assertEquals(301, SeenPins.remembered());
        assertTrue(SeenPinStore.seenSince(1, Integer.MIN_VALUE));
        assertTrue(SeenPinStore.seenSince(300, Integer.MIN_VALUE));
        assertTrue(SeenPinStore.seenSince(9_001, Integer.MIN_VALUE));
    }

    /** Forget followed by Bring back during a failing fold must never drop the pins being folded. */
    @Test
    public void forgetAndBringBackDuringAFailingFoldKeepEveryPin() throws Exception {
        int minute = SeenPins.minute();
        for (long id = 1; id <= 10; id++) SeenPinStore.record(id, minute);
        SeenPinStore.limitChanged();
        Path sorted = file(SeenPinStore.SORTED).toPath();
        // Simulate forget() + bringBack() running while foldStep() is moving the file, then the move fails.
        SeenPinStore.moverForTests = (from, to, options) -> {
            if (to.equals(sorted)) {
                SeenPinStore.forget();
                SeenPinStore.bringBack();
                throw new IOException("move failed after forget and bringBack");
            }
            Files.move(from, to, options);
        };
        SeenPinStore.write();
        SeenPinStore.moverForTests = null;
        for (long id = 1; id <= 10; id++) assertTrue("pin " + id, SeenPinStore.seenSince(id, Integer.MIN_VALUE));
        assertEquals(10, SeenPinStore.size());
        SeenPinStore.write();
        restart();
        assertEquals(10, SeenPinStore.size());
        for (long id = 1; id <= 10; id++) assertTrue("restarted pin " + id, SeenPinStore.seenSince(id, Integer.MIN_VALUE));
    }

    /** Storage that can't replace a file in one step still gets the folded file and the log, by a plain replace. */
    @Test
    public void aMoveTheStorageCantMakeInOneStepStillLands() throws Exception {
        int minute = SeenPins.minute();
        List<String> plain = new ArrayList<>();
        SeenPinStore.moverForTests = (from, to, options) -> {
            if (Arrays.asList(options).contains(StandardCopyOption.ATOMIC_MOVE)) {
                throw new AtomicMoveNotSupportedException(from.toString(), to.toString(), "not on this storage");
            }
            plain.add(to.getFileName().toString());
            Files.move(from, to, options);
        };
        for (long id = 1; id <= 100; id++) SeenPinStore.record(id, minute);
        SeenPinStore.limitChanged();
        SeenPinStore.write();
        assertEquals(100, SeenPinStore.sortedForTests());
        assertTrue(plain.toString(), plain.contains(SeenPinStore.SORTED));
        assertTrue(plain.toString(), plain.contains(SeenPinStore.FILE));
        assertFalse(file(SeenPinStore.SORTED + ".new").exists());
        restart();
        assertEquals(100, SeenPinStore.size());
        assertTrue(SeenPinStore.seenSince(100, Integer.MIN_VALUE));
    }

    /**
     * A cell coming on screen reads no file, not even the first time, and the count Settings shows
     * reads none either: a save checks new sightings against the sorted file, and until then a pin
     * the file already holds counts as new.
     */
    @Test
    public void sightingsAndTheCountReadNoFile() throws Exception {
        int minute = SeenPins.minute();
        sortedFile(5_000, minute - 10_000);
        // A hundred pins the file holds, seen again, and a hundred new ones.
        for (long id = 4_901; id <= 5_100; id++) SeenPinStore.record(id, minute);
        assertFalse(SeenPinStore.loadedForTests());
        SeenPinStore.write();
        assertTrue(SeenPinStore.loadedForTests());
        assertEquals(5_100, SeenPinStore.size());
        assertFalse(SeenPinStore.sortedOpenForTests());
        SeenPinStore.record(10, minute);
        assertEquals(5_101, SeenPinStore.size());
        SeenPinStore.write();
        assertEquals(5_100, SeenPinStore.size());
        assertFalse(SeenPinStore.sortedOpenForTests());
        assertTrue(SeenPinStore.seenSince(10, minute));
        assertTrue(SeenPinStore.seenSince(5_100, minute));
        assertFalse(SeenPinStore.seenSince(5_101, Integer.MIN_VALUE));
    }

    /** Sightings, counts and saves from several threads at once: nothing throws, nothing's lost, and the count comes out exact. */
    @Test
    public void sightingsCountsAndSavesFromSeveralThreadsAtOnce() throws Exception {
        SeenPins.KEEP.save(SeenPins.UNLIMITED);
        int minute = SeenPins.minute();
        sortedFile(2_000, minute - 10_000);
        ExecutorService pool = Executors.newFixedThreadPool(6);
        CountDownLatch go = new CountDownLatch(1);
        AtomicBoolean stop = new AtomicBoolean();
        try {
            List<Future<?>> sightings = new ArrayList<>();
            for (int thread = 0; thread < 4; thread++) {
                // Each thread overlaps the next, and the first two overlap the file.
                long from = 1_000L * thread + 1;
                sightings.add(pool.submit(() -> {
                    go.await();
                    for (long id = from; id < from + 3_000; id++) SeenPinStore.record(id, minute);
                    return null;
                }));
            }
            Future<?> counting = pool.submit(() -> {
                go.await();
                while (!stop.get()) {
                    int count = SeenPinStore.size();
                    if (count < 2_000) throw new AssertionError("counted " + count);
                }
                return null;
            });
            Future<?> saving = pool.submit(() -> {
                go.await();
                while (!stop.get()) SeenPinStore.write();
                return null;
            });
            go.countDown();
            for (Future<?> each : sightings) each.get(2, TimeUnit.MINUTES);
            stop.set(true);
            counting.get(2, TimeUnit.MINUTES);
            saving.get(2, TimeUnit.MINUTES);
        } finally {
            stop.set(true);
            pool.shutdownNow();
        }
        SeenPinStore.write();
        // Pins 1 to 6,000, the first 2,000 already on file, each counted once.
        assertEquals(6_000, SeenPinStore.size());
        for (long id = 1; id <= 6_000; id++) assertTrue(String.valueOf(id), SeenPinStore.seenSince(id, Integer.MIN_VALUE));
        assertFalse(SeenPinStore.seenSince(6_001, Integer.MIN_VALUE));
        restart();
        // A pin filed before another thread noted it again is in both files, and counts twice until
        // the first save after a restart checks it.
        SeenPinStore.write();
        assertEquals(6_000, SeenPinStore.size());
        for (long id = 1; id <= 6_000; id++) assertTrue(String.valueOf(id), SeenPinStore.seenSince(id, Integer.MIN_VALUE));
    }

    /** A pin the sorted file holds, seen again before a restart, counts once from the first save after it. */
    @Test
    public void aPinInBothFilesCountsOnceAfterARestart() throws Exception {
        int minute = SeenPins.minute();
        sortedFile(100, minute - 10_000);
        SeenPinStore.record(10, minute);
        restart();
        SeenPinStore.write();
        assertEquals(100, SeenPinStore.size());
        assertTrue(SeenPinStore.seenSince(10, minute));
    }

    /** A pin with an ad's fields, which the list filter takes out after Home's page hook has run. */
    static final class AdPin {
        @Json("id") String id = "400";
        @Json("grid_title") String gridTitle = "";
        @Json("is_downstream_promotion") Boolean downstream = true;
        @Json("campaign_id_reformatted") String campaign = "C400";

        @Override public String toString() {
            return id;
        }
    }

    /**
     * Home's page hook runs before the list filter, so an ad still on the page here is that filter's to
     * take out. With Debug logging on, the seen pass says only what it left out: a "Kept" line for an ad
     * it passed along read on the S22 as an ad that got through, the line #6's reports are read for.
     */
    @Test
    public void debugLoggingNeverCallsWhatTheSeenPassLeftInKept() {
        Settings.HIDE_SEEN_PINS.save(true);
        Settings.HIDE_SEEN_PINS_SEARCH.save(true);
        BaseSettings.DEBUG.save(true);
        try {
            LogBufferManager.clearLogBuffer();
            AdPin ad = new AdPin();
            List<Object> home = page(ad, first);
            SeenPins.homePage(home);
            assertEquals(Arrays.asList(ad, first), home);
            List<?> results = Arrays.asList(ad, second);
            assertSame(results, SavedPins.searchPage(results));
            String export = LogBufferManager.buildExportText();
            assertTrue(export, export.contains("Seen pins: 0 left out of a Home page, 2 pins on it noted"));
            assertTrue(export, export.contains("Seen pins: 0 left out of a search page, 2 pins on it noted"));
            assertFalse(export, export.contains("Kept "));
        } finally {
            BaseSettings.DEBUG.resetToDefault();
            LogBufferManager.clearLogBuffer();
        }
    }
}
