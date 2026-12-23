/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import static org.junit.Assert.*;

import app.hushtelegram.extension.shared.SettingsContextRule;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.shared.settings.HushTelegramPause;
import app.hushtelegram.extension.shared.settings.PauseForTests;
import app.hushtelegram.extension.shared.settings.SettingReadsForTests;
import app.hushtelegram.extension.telegram.settings.FamilyNames;
import app.hushtelegram.extension.telegram.settings.Settings;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.LongSupplier;
import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class KeepEditsTest {
    private static final KeepEdits.Persist REAL_PERSIST = KeepEdits.persist;
    private static final KeepEdits.Edits REAL_EDITS = KeepEdits.edits;
    private static final KeepEdits.Sources REAL_SOURCES = KeepEdits.sources;
    private static final long SELF = 99;
    private static final long FRIEND = 5;
    private static final long CHANNEL = -1000000000042L;

    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();
    @Rule public final TemporaryFolder folder = new TemporaryFolder();

    private static final EditMedia.Worker REAL_WORKER = EditMedia.worker;
    private static final EditMedia.Later REAL_LATER = EditMedia.later;
    private static final LongSupplier REAL_CLOCK = KeepEdits.clock;
    private static final int JPEG = 1000;

    private Memory memory;
    private Account account;
    /** Looks for a file Telegram doesn't have yet, by how long each waits. */
    private final List<Long> waits = new ArrayList<>();
    private final List<Runnable> later = new ArrayList<>();

    @Before public void reset() {
        restore();
        memory = new Memory();
        account = new Account();
        KeepEdits.persist = memory;
        KeepEdits.sources = controller -> account;
        // The test's "message" is the edit itself: chat, ID, new text and edit time.
        KeepEdits.edits = message -> (Object[]) message;
        KeepEdits.forgetAllForTests();
        EditMedia.worker = work -> {
            work.run();
            return true;
        };
        EditMedia.later = (task, delay) -> {
            later.add(task);
            waits.add(delay);
        };
    }

    @After public void restore() {
        PauseForTests.resume();
        SettingReadsForTests.mend(Settings.KEEP_EDIT_HISTORY);
        Settings.KEEP_EDIT_HISTORY.resetToDefault();
        KeepEdits.persist = REAL_PERSIST;
        KeepEdits.edits = REAL_EDITS;
        KeepEdits.sources = REAL_SOURCES;
        KeepEdits.clock = REAL_CLOCK;
        KeepEdits.forgetAllForTests();
        EditMedia.clear();
        EditMedia.worker = REAL_WORKER;
        EditMedia.later = REAL_LATER;
        EditBar.forgetForTests();
        Settings.KEEP_EDIT_FILES_MB.resetToDefault();
        Settings.KEEP_EDIT_HOURS.resetToDefault();
        Settings.KEEP_EDIT_KINDS_LEFT_OUT.resetToDefault();
        for (PickedChats picked : PickedChats.ALL) picked.save(Collections.emptySet());
        HookStatus.clear();
    }

    private static Object[] edit(long dialog, int id, String text, int date) {
        return edit(dialog, id, text, date, "");
    }

    /** An edit whose message now has the media numbered [media]. */
    private static Object[] edit(long dialog, int id, String text, int date, String media) {
        return new Object[] {dialog, id, text, date, media};
    }

    private static KeepEdits.Stored photo(String text, String key) {
        return new KeepEdits.Stored(text, false, false, false, new EditMedia.Held(key, EditMedia.PHOTO, "image/jpeg", "", 0), key);
    }

    private static KeepEdits.Stored file(String text, String key, String kind, String mime, String name, long size) {
        return new KeepEdits.Stored(text, false, false, false, new EditMedia.Held(key, kind, mime, name, size), key);
    }

    /** A file of Telegram's on this phone, [size] bytes of [fill]. */
    private File telegrams(String name, int size, int fill) throws IOException {
        File file = new File(folder.getRoot(), name);
        byte[] bytes = new byte[size];
        Arrays.fill(bytes, (byte) fill);
        Files.write(file.toPath(), bytes);
        return file;
    }

    private static List<String> copies() {
        String[] names = EditMedia.folder().list();
        List<String> out = names == null ? new ArrayList<>() : new ArrayList<>(Arrays.asList(names));
        Collections.sort(out);
        return out;
    }

    private static List<String> texts(List<KeepEdits.Version> versions) {
        List<String> out = new ArrayList<>();
        for (KeepEdits.Version version : versions) out.add(version.text);
        return out;
    }

    @Test public void offByDefaultNothingIsReadOrKept() {
        assertFalse(Settings.KEEP_EDIT_HISTORY.get());
        account.rows.put(FRIEND + ":7", new KeepEdits.Stored("before", false, false, false));
        KeepEdits.edited(edit(FRIEND, 7, "after", 1000), null);
        assertTrue("nothing goes to the storage queue", account.queue.isEmpty());
        assertTrue(memory.values.isEmpty());

        // Kept while on, then hidden again once it's off: off reads as stock.
        Settings.KEEP_EDIT_HISTORY.save(true);
        KeepEdits.edited(edit(FRIEND, 7, "after", 1000), null);
        account.runQueue();
        assertEquals(Collections.singletonList("before"), texts(KeepEdits.earlier(SELF, FRIEND, 7)));
        Settings.KEEP_EDIT_HISTORY.save(false);
        assertTrue(KeepEdits.earlier(SELF, FRIEND, 7).isEmpty());
    }

    @Test public void someoneElsesEditKeepsTheTextFromBeforeWithTheEditTime() {
        Settings.KEEP_EDIT_HISTORY.save(true);
        account.rows.put(CHANNEL + ":3", new KeepEdits.Stored("price is 10", false, false, false));
        KeepEdits.edited(edit(CHANNEL, 3, "price is 12", 1_790_000_123), null);
        assertTrue("the stored copy is read on the storage queue, ahead of Telegram's own write", account.read.isEmpty());
        account.runQueue();
        List<KeepEdits.Version> kept = KeepEdits.earlier(SELF, CHANNEL, 3);
        assertEquals(1, kept.size());
        assertEquals("price is 10", kept.get(0).text);
        assertEquals(1_790_000_123, kept.get(0).replaced);
        assertTrue("other messages have nothing", KeepEdits.earlier(SELF, CHANNEL, 4).isEmpty());
        assertTrue("another account has nothing", KeepEdits.earlier(SELF + 1, CHANNEL, 3).isEmpty());

        // A second edit adds the text it replaced, oldest first.
        account.rows.put(CHANNEL + ":3", new KeepEdits.Stored("price is 12", false, false, false));
        KeepEdits.edited(edit(CHANNEL, 3, "price is 15", 1_790_000_200), null);
        account.runQueue();
        assertEquals(Arrays.asList("price is 10", "price is 12"), texts(KeepEdits.earlier(SELF, CHANNEL, 3)));
        assertTrue(String.join("\n", HookStatus.report()).contains("earlier text kept"));
    }

    @Test public void ownTimedProtectedUnchangedAndUnknownMessagesKeepNothing() {
        Settings.KEEP_EDIT_HISTORY.save(true);
        account.rows.put(FRIEND + ":1", new KeepEdits.Stored("mine", true, false, false));
        account.rows.put(FRIEND + ":2", new KeepEdits.Stored("vanishing", false, true, false));
        account.rows.put(FRIEND + ":3", new KeepEdits.Stored("protected", false, false, true));
        account.rows.put(FRIEND + ":4", new KeepEdits.Stored("same", false, false, false));
        account.rows.put(FRIEND + ":5", new KeepEdits.Stored("", false, false, false));
        account.rows.put(SELF + ":6", new KeepEdits.Stored("saved", false, false, false));
        KeepEdits.edited(edit(FRIEND, 1, "x", 10), null);
        KeepEdits.edited(edit(FRIEND, 2, "x", 10), null);
        KeepEdits.edited(edit(FRIEND, 3, "x", 10), null);
        KeepEdits.edited(edit(FRIEND, 4, "same", 10), null);
        KeepEdits.edited(edit(FRIEND, 5, "caption added", 10), null);
        KeepEdits.edited(edit(SELF, 6, "x", 10), null);
        KeepEdits.edited(edit(FRIEND, 8, "not on this phone", 10), null);
        KeepEdits.edited(edit(0, 9, "x", 10), null);
        KeepEdits.edited(edit(FRIEND, 0, "x", 10), null);
        KeepEdits.edited(null, null);
        account.runQueue();
        assertTrue(memory.values.toString(), memory.values.isEmpty());
        for (int id = 0; id <= 9; id++) assertTrue(KeepEdits.earlier(SELF, FRIEND, id).isEmpty());
    }

    @Test public void aMessageKeepsItsFirstTextAndTheNewestAfterIt() {
        Settings.KEEP_EDIT_HISTORY.save(true);
        for (int n = 0; n < KeepEdits.VERSIONS + 2; n++) {
            account.rows.put(FRIEND + ":7", new KeepEdits.Stored("text " + n, false, false, false));
            KeepEdits.edited(edit(FRIEND, 7, "text " + (n + 1), 100 + n), null);
            account.runQueue();
        }
        List<String> kept = new ArrayList<>(Collections.singletonList("text 0"));
        for (int n = 3; n < KeepEdits.VERSIONS + 2; n++) kept.add("text " + n);
        assertEquals(KeepEdits.VERSIONS, kept.size());
        assertEquals(kept, texts(KeepEdits.earlier(SELF, FRIEND, 7)));
    }

    /** What earlier versions of HushTelegram wrote reads as it did, and the next edit joins it. */
    @Test public void aHistoryFromBeforeMediaWasKeptStillLoads() {
        Settings.KEEP_EDIT_HISTORY.save(true);
        String old = "1700000000,8:price: 91700000100,2:|3";
        memory.values.put("order_" + SELF, FRIEND + ":7");
        memory.values.put("m_" + SELF + "_" + FRIEND + ":7", old);
        List<KeepEdits.Version> kept = KeepEdits.earlier(SELF, FRIEND, 7);
        assertEquals(Arrays.asList("price: 9", "|3"), texts(kept));
        assertEquals(1_700_000_000, kept.get(0).replaced);
        assertNull(kept.get(0).media);
        assertNull(kept.get(1).media);
        assertEquals("text alone is written the way it was", old, KeepEdits.encode(kept));

        account.rows.put(FRIEND + ":7", photo("price: 12", "p1"));
        account.files.put("p1", new EditMedia.OnPhone(new File(folder.getRoot(), "gone.jpg"), true));
        KeepEdits.edited(edit(FRIEND, 7, "price: 12", 1_700_000_200, "p2"), null);
        account.runQueue();
        KeepEdits.forgetAllForTests();
        kept = KeepEdits.earlier(SELF, FRIEND, 7);
        assertEquals(Arrays.asList("price: 9", "|3", "price: 12"), texts(kept));
        assertNotNull(kept.get(2).media);
    }

    @Test public void aReplacedPhotoIsCopiedBesideTheTextItHad() throws Exception {
        Settings.KEEP_EDIT_HISTORY.save(true);
        account.rows.put(FRIEND + ":7", photo("look", "p1"));
        account.files.put("p1", new EditMedia.OnPhone(telegrams("a.jpg", JPEG, 1), true));
        KeepEdits.edited(edit(FRIEND, 7, "look", 1_790_000_000, "p2"), null);
        account.runQueue();
        List<KeepEdits.Version> kept = KeepEdits.earlier(SELF, FRIEND, 7);
        assertEquals(Collections.singletonList("look"), texts(kept));
        EditMedia.Kept media = kept.get(0).media;
        assertEquals(EditMedia.PHOTO, media.kind);
        assertEquals(JPEG, media.onPhone().length());
        assertEquals("nothing is waited for when the best size is here", Collections.emptyList(), waits);
        assertEquals("and nothing is downloaded", Collections.emptyList(), account.fetched);

        // Telegram's own copy going away with the edit leaves this one.
        assertTrue(new File(folder.getRoot(), "a.jpg").delete());
        assertTrue(media.onPhone().isFile());

        // Another photo with new text, then text alone.
        account.rows.put(FRIEND + ":7", photo("look", "p2"));
        account.files.put("p2", new EditMedia.OnPhone(telegrams("b.jpg", JPEG + 1, 2), true));
        KeepEdits.edited(edit(FRIEND, 7, "look here", 1_790_000_100, "p3"), null);
        account.runQueue();
        account.rows.put(FRIEND + ":7", photo("look here", "p3"));
        KeepEdits.edited(edit(FRIEND, 7, "bye", 1_790_000_200, "p3"), null);
        account.runQueue();
        kept = KeepEdits.earlier(SELF, FRIEND, 7);
        assertEquals(Arrays.asList("look", "look", "look here"), texts(kept));
        assertEquals(JPEG + 1, kept.get(1).media.onPhone().length());
        assertNull("the last edit left the photo alone", kept.get(2).media);
        assertEquals(2, copies().size());
    }

    @Test public void aPhotoReplacedByNoMediaOrWithoutTextIsKeptToo() throws Exception {
        Settings.KEEP_EDIT_HISTORY.save(true);
        account.rows.put(FRIEND + ":7", photo("", "p1"));
        account.files.put("p1", new EditMedia.OnPhone(telegrams("a.jpg", JPEG, 1), true));
        KeepEdits.edited(edit(FRIEND, 7, "", 10, "p2"), null);
        account.runQueue();
        assertNotNull(KeepEdits.earlier(SELF, FRIEND, 7).get(0).media);
        // An edit that only wrote a caption replaced nothing.
        account.rows.put(FRIEND + ":8", photo("", "p1"));
        KeepEdits.edited(edit(FRIEND, 8, "caption", 10, "p1"), null);
        account.runQueue();
        assertTrue(KeepEdits.earlier(SELF, FRIEND, 8).isEmpty());
    }

    /** A photo this phone only has small is taken as it is, asked for in full and looked at again. */
    @Test public void aBetterPhotoReplacesTheSmallOneOnceTelegramHasIt() throws Exception {
        Settings.KEEP_EDIT_HISTORY.save(true);
        account.rows.put(FRIEND + ":7", photo("look", "p1"));
        account.files.put("p1", new EditMedia.OnPhone(telegrams("small.jpg", 50, 1), false));
        KeepEdits.edited(edit(FRIEND, 7, "look", 10, "p2"), null);
        account.runQueue();
        EditMedia.Kept media = KeepEdits.earlier(SELF, FRIEND, 7).get(0).media;
        assertEquals(50, media.onPhone().length());
        assertEquals(Collections.singletonList("p1"), account.fetched);
        assertEquals(1, later.size());
        account.files.put("p1", new EditMedia.OnPhone(telegrams("full.jpg", JPEG, 1), true));
        later.remove(0).run();
        assertEquals(JPEG, media.onPhone().length());
        assertTrue("nothing left to wait for", later.isEmpty());

        // One Telegram never gets is given up on after the last look, and the version stays.
        account.rows.put(FRIEND + ":8", photo("gone", "p9"));
        KeepEdits.edited(edit(FRIEND, 8, "gone", 10, "p2"), null);
        account.runQueue();
        int looks = 0;
        while (!later.isEmpty()) {
            later.remove(0).run();
            looks++;
        }
        assertEquals(EditMedia.LOOKS.length, looks);
        assertNull(KeepEdits.earlier(SELF, FRIEND, 8).get(0).media.onPhone());
    }

    /** Clearing the history while a photo is still on its way leaves no copy behind. */
    @Test public void aPhotoThatArrivesAfterAClearIsntKept() throws Exception {
        Settings.KEEP_EDIT_HISTORY.save(true);
        account.rows.put(FRIEND + ":7", photo("look", "p1"));
        KeepEdits.edited(edit(FRIEND, 7, "look", 10, "p2"), null);
        account.runQueue();
        assertEquals(1, KeepEdits.clear());
        account.files.put("p1", new EditMedia.OnPhone(telegrams("full.jpg", JPEG, 1), true));
        while (!later.isEmpty()) later.remove(0).run();
        assertEquals(Collections.emptyList(), copies());
    }

    @Test public void videosAndFilesWaitForTheirChoiceAndItsSize() throws Exception {
        Settings.KEEP_EDIT_HISTORY.save(true);
        long mb = 1024 * 1024;
        account.files.put("d1", new EditMedia.OnPhone(telegrams("clip.mp4", JPEG, 1), true));
        account.rows.put(FRIEND + ":7", file("clip", "d1", EditMedia.VIDEO, "video/mp4", "clip.mp4", 20 * mb));
        KeepEdits.edited(edit(FRIEND, 7, "clip", 10, "d2"), null);
        account.runQueue();
        assertTrue("photos only by default", KeepEdits.earlier(SELF, FRIEND, 7).isEmpty());

        // Its text still is.
        KeepEdits.edited(edit(FRIEND, 7, "new", 10, "d2"), null);
        account.runQueue();
        assertNull(KeepEdits.earlier(SELF, FRIEND, 7).get(0).media);

        Settings.KEEP_EDIT_FILES_MB.save(20);
        account.rows.put(FRIEND + ":8", file("clip", "d1", EditMedia.VIDEO, "video/mp4", "clip.mp4", 20 * mb));
        account.rows.put(FRIEND + ":9", file("clip", "d1", EditMedia.VIDEO, "video/mp4", "clip.mp4", 20 * mb + 1));
        KeepEdits.edited(edit(FRIEND, 8, "clip", 10, "d2"), null);
        KeepEdits.edited(edit(FRIEND, 9, "clip", 10, "d2"), null);
        account.runQueue();
        EditMedia.Kept clip = KeepEdits.earlier(SELF, FRIEND, 8).get(0).media;
        assertEquals("clip.mp4", clip.name);
        assertEquals(JPEG, clip.onPhone().length());
        assertTrue("past the size", KeepEdits.earlier(SELF, FRIEND, 9).isEmpty());
        // Only a photo is asked for again: a file this phone never downloaded isn't fetched for a history.
        account.rows.put(FRIEND + ":10", file("doc", "d5", EditMedia.FILE, "application/pdf", "bill.pdf", mb));
        KeepEdits.edited(edit(FRIEND, 10, "doc", 10, "d2"), null);
        account.runQueue();
        assertEquals(Collections.emptyList(), account.fetched);
    }

    @Test public void twoEditsInOneBatchShareTheVersionAndItsPhoto() throws Exception {
        Settings.KEEP_EDIT_HISTORY.save(true);
        account.rows.put(FRIEND + ":7", photo("first", "p1"));
        account.files.put("p1", new EditMedia.OnPhone(telegrams("a.jpg", JPEG, 1), true));
        KeepEdits.edited(edit(FRIEND, 7, "second", 100, "p1"), null);
        KeepEdits.edited(edit(FRIEND, 7, "second", 101, "p2"), null);
        KeepEdits.edited(edit(FRIEND, 7, "third", 102, "p3"), null);
        account.runQueue();
        List<KeepEdits.Version> kept = KeepEdits.earlier(SELF, FRIEND, 7);
        assertEquals(Collections.singletonList("first"), texts(kept));
        assertEquals(100, kept.get(0).replaced);
        assertNotNull(kept.get(0).media.onPhone());
        assertEquals(1, copies().size());
    }

    @Test public void onlyTheTickedKindsAndPickedChatsAreRecorded() {
        Settings.KEEP_EDIT_HISTORY.save(true);
        account.kinds.put(CHANNEL, KeepEdits.Kind.CHANNELS);
        account.kinds.put(-77L, KeepEdits.Kind.GROUPS);
        account.kinds.put(8L, KeepEdits.Kind.BOTS);
        assertEquals(Arrays.asList(CHANNEL, -77L, 8L, FRIEND), recordedIn(1));

        Settings.KEEP_EDIT_KINDS_LEFT_OUT.save(KeepEdits.leftOutValue(EnumSet.of(KeepEdits.Kind.CHANNELS, KeepEdits.Kind.BOTS)));
        assertEquals("BOTS alone would sort first; the list's order stands", "CHANNELS,BOTS", Settings.KEEP_EDIT_KINDS_LEFT_OUT.get());
        assertEquals(Arrays.asList(-77L, FRIEND), recordedIn(2));

        // A picked chat records whatever its kind, and a left out one never does.
        assertTrue(PickedChats.EDITS_KEPT.save(new HashSet<>(Arrays.asList(CHANNEL, FRIEND))));
        assertTrue(PickedChats.EDITS_LEFT_OUT.save(Collections.singleton(FRIEND)));
        assertEquals(Arrays.asList(CHANNEL, -77L), recordedIn(3));

        // With every kind unticked only the picked chats are left.
        Settings.KEEP_EDIT_KINDS_LEFT_OUT.save(KeepEdits.leftOutValue(EnumSet.allOf(KeepEdits.Kind.class)));
        assertEquals(Collections.singletonList(CHANNEL), recordedIn(4));

        assertTrue(KeepEdits.allowedLeftOut(""));
        assertTrue(KeepEdits.allowedLeftOut("PRIVATE,GROUPS,CHANNELS,BOTS"));
        assertFalse("out of order", KeepEdits.allowedLeftOut("BOTS,PRIVATE"));
        assertFalse(KeepEdits.allowedLeftOut("PRIVATE,NONE"));
        assertEquals(EnumSet.of(KeepEdits.Kind.BOTS), KeepEdits.leftOut("BOTS,LATER"));
    }

    /** The chats of the four the test knows whose message [id] got a history. */
    private List<Long> recordedIn(int id) {
        List<Long> kept = new ArrayList<>();
        for (long dialog : new long[] {CHANNEL, -77L, 8L, FRIEND}) {
            account.rows.put(dialog + ":" + id, new KeepEdits.Stored("before", false, false, false));
            KeepEdits.edited(edit(dialog, id, "after", 100), null);
            account.runQueue();
            if (!KeepEdits.earlier(SELF, dialog, id).isEmpty()) kept.add(dialog);
        }
        return kept;
    }

    @Test public void historyPastItsTimeIsRemovedExceptInExemptChats() throws Exception {
        Settings.KEEP_EDIT_HISTORY.save(true);
        long now = 1_800_000_000L;
        KeepEdits.clock = () -> now * 1000;
        int hour = 3600;
        KeepEdits.remember(SELF, FRIEND, 1, "old", (int) now - 25 * hour);
        KeepEdits.remember(SELF, FRIEND, 2, "old", (int) now - 25 * hour);
        KeepEdits.remember(SELF, FRIEND, 2, "new", (int) now - 23 * hour);
        KeepEdits.remember(SELF + 1, CHANNEL, 3, "old", (int) now - 25 * hour);
        account.rows.put(FRIEND + ":4", photo("pic", "p1"));
        account.files.put("p1", new EditMedia.OnPhone(telegrams("a.jpg", JPEG, 1), true));
        KeepEdits.edited(edit(FRIEND, 4, "pic", (int) now - 25 * hour, "p2"), null);
        account.runQueue();
        assertEquals(1, copies().size());

        assertEquals("never by default", 0, KeepEdits.sweep());
        assertEquals(4, KeepEdits.messages());

        Settings.KEEP_EDIT_HOURS.save(24);
        assertTrue(PickedChats.EDITS_FOREVER.save(Collections.singleton(CHANNEL)));
        assertEquals(3, KeepEdits.sweep());
        assertTrue(KeepEdits.earlier(SELF, FRIEND, 1).isEmpty());
        assertEquals(Collections.singletonList("new"), texts(KeepEdits.earlier(SELF, FRIEND, 2)));
        assertEquals("a chat picked to keep its own", Collections.singletonList("old"), texts(KeepEdits.earlier(SELF + 1, CHANNEL, 3)));
        assertTrue(KeepEdits.earlier(SELF, FRIEND, 4).isEmpty());
        assertEquals("its photo goes with it", Collections.emptyList(), copies());
        assertEquals(2, KeepEdits.messages());
        assertEquals("nothing left past it", 0, KeepEdits.sweep());
        assertTrue(String.join("\n", HookStatus.report()).contains("old edit history removed"));
    }

    /** Edits and bubbles both ask for a sweep, and one an hour is enough. */
    @Test public void theSweepRunsAtMostOnceAnHour() {
        Settings.KEEP_EDIT_HISTORY.save(true);
        Settings.KEEP_EDIT_HOURS.save(24);
        long[] now = {1_800_000_000_000L};
        KeepEdits.clock = () -> now[0];
        KeepEdits.remember(SELF, FRIEND, 1, "old", 100);
        KeepEdits.sweepWhenDue();
        assertEquals(0, KeepEdits.messages());
        KeepEdits.remember(SELF, FRIEND, 1, "old", 100);
        KeepEdits.sweepWhenDue();
        assertEquals(1, KeepEdits.messages());
        now[0] += KeepEdits.SWEEP_EVERY;
        KeepEdits.sweepWhenDue();
        assertEquals(0, KeepEdits.messages());
    }

    @Test public void copiesNothingNamesAreRemovedAndClearTakesTheRest() throws Exception {
        Settings.KEEP_EDIT_HISTORY.save(true);
        account.rows.put(FRIEND + ":7", photo("look", "p1"));
        account.files.put("p1", new EditMedia.OnPhone(telegrams("a.jpg", JPEG, 1), true));
        KeepEdits.edited(edit(FRIEND, 7, "look", 10, "p2"), null);
        account.runQueue();
        Files.write(new File(EditMedia.folder(), "99_5_8_10_p3.jpg").toPath(), new byte[5]);
        assertEquals(JPEG + 5 + memory.bytes(), KeepEdits.bytes());
        KeepEdits.sweep();
        assertEquals(1, copies().size());
        assertEquals(JPEG + memory.bytes(), KeepEdits.bytes());
        assertEquals(1, KeepEdits.clear());
        assertEquals(Collections.emptyList(), copies());
        assertEquals(0, KeepEdits.bytes());
    }

    /** Past the space the copies may take together, the oldest go and their versions stay. */
    @Test public void theOldestCopiesGoPastTheTotal() throws Exception {
        Settings.KEEP_EDIT_HISTORY.save(true);
        for (int id = 1; id <= 3; id++) {
            account.rows.put(FRIEND + ":" + id, photo("look", "p" + id));
            account.files.put("p" + id, new EditMedia.OnPhone(telegrams("a" + id, JPEG, id), true));
            KeepEdits.edited(edit(FRIEND, id, "look", 10, "p9"), null);
            account.runQueue();
            assertTrue(KeepEdits.earlier(SELF, FRIEND, id).get(0).media.onPhone().setLastModified(1_000_000L * id));
        }
        EditMedia.trim(2 * JPEG);
        assertNull(KeepEdits.earlier(SELF, FRIEND, 1).get(0).media.onPhone());
        assertNotNull(KeepEdits.earlier(SELF, FRIEND, 2).get(0).media.onPhone());
        assertNotNull(KeepEdits.earlier(SELF, FRIEND, 3).get(0).media.onPhone());
    }

    @Test public void twoEditsInOneBatchKeepTheEarlierTextOnce() {
        Settings.KEEP_EDIT_HISTORY.save(true);
        account.rows.put(FRIEND + ":7", new KeepEdits.Stored("first", false, false, false));
        KeepEdits.edited(edit(FRIEND, 7, "second", 100), null);
        KeepEdits.edited(edit(FRIEND, 7, "third", 101), null);
        account.runQueue();
        assertEquals(Arrays.asList("first"), texts(KeepEdits.earlier(SELF, FRIEND, 7)));
    }

    @Test public void pastTheLimitTheOldestMessageIsForgottenOnDiskToo() {
        Settings.KEEP_EDIT_HISTORY.save(true);
        for (int id = 1; id <= KeepEdits.LIMIT + 1; id++) {
            assertTrue(KeepEdits.remember(SELF, FRIEND, id, "before " + id, 100));
        }
        assertTrue(KeepEdits.earlier(SELF, FRIEND, 1).isEmpty());
        assertFalse(memory.values.containsKey("m_" + SELF + "_" + FRIEND + ":1"));
        assertEquals(KeepEdits.LIMIT, memory.values.get("order_" + SELF).split(",").length);
        assertEquals(Collections.singletonList("before 2"), texts(KeepEdits.earlier(SELF, FRIEND, 2)));

        // Read back from the disk, as after a restart.
        KeepEdits.forgetAllForTests();
        assertEquals(Collections.singletonList("before " + (KeepEdits.LIMIT + 1)),
                texts(KeepEdits.earlier(SELF, FRIEND, KeepEdits.LIMIT + 1)));
    }

    @Test public void aWriteThatDoesntReachTheDiskKeepsNothingAndSaysSo() {
        Settings.KEEP_EDIT_HISTORY.save(true);
        memory.failWrites = true;
        assertFalse(KeepEdits.remember(SELF, FRIEND, 7, "before", 100));
        memory.failWrites = false;
        assertTrue(KeepEdits.earlier(SELF, FRIEND, 7).isEmpty());
        assertTrue(HookStatus.missing(FamilyNames.KEEP_DELETED_MESSAGES).toString(),
                HookStatus.missing(FamilyNames.KEEP_DELETED_MESSAGES).toString().contains("saving earlier text"));
    }

    @Test public void clearForgetsEveryAccountWithTheSwitchOnOrOff() {
        Settings.KEEP_EDIT_HISTORY.save(true);
        KeepEdits.remember(SELF, FRIEND, 1, "a", 100);
        KeepEdits.remember(SELF, FRIEND, 2, "b", 100);
        KeepEdits.remember(SELF + 1, CHANNEL, 3, "c", 100);
        Settings.KEEP_EDIT_HISTORY.save(false);
        assertEquals(3, KeepEdits.clear());
        assertTrue(memory.values.isEmpty());
        Settings.KEEP_EDIT_HISTORY.save(true);
        assertTrue(KeepEdits.earlier(SELF, FRIEND, 1).isEmpty());
        assertTrue(KeepEdits.earlier(SELF + 1, CHANNEL, 3).isEmpty());
        assertEquals("a second tap has nothing to clear", 0, KeepEdits.clear());
        memory.failClear = true;
        assertEquals(-1, KeepEdits.clear());

        assertEquals("Couldn't complete that action. Try again.", KeepEdits.clearedMessage(-1));
        assertEquals("There's no edit history to clear.", KeepEdits.clearedMessage(0));
        assertEquals("Cleared the edit history of 1 message.", KeepEdits.clearedMessage(1));
        assertEquals("Cleared the edit history of 3 messages.", KeepEdits.clearedMessage(3));
    }

    @Test public void pausedOrUnreadableTheSwitchReadsOff() {
        Settings.KEEP_EDIT_HISTORY.save(true);
        assertTrue(KeepEdits.on());
        for (HushTelegramPause.Reason reason : HushTelegramPause.Reason.values()) {
            if (reason == HushTelegramPause.Reason.NONE) continue;
            PauseForTests.pause(reason);
            assertFalse(reason.name(), KeepEdits.on());
            PauseForTests.resume();
        }
        SettingReadsForTests.breakReads(Settings.KEEP_EDIT_HISTORY);
        assertFalse(KeepEdits.on());
    }

    @Test public void storedTextSurvivesAnyCharacters() {
        List<KeepEdits.Version> versions = Arrays.asList(new KeepEdits.Version("a,b:c", 1), new KeepEdits.Version("", 2),
                new KeepEdits.Version("12,3:line\nnext", 1_790_000_000));
        List<KeepEdits.Version> back = KeepEdits.decode(KeepEdits.encode(versions));
        assertEquals(Arrays.asList("a,b:c", "", "12,3:line\nnext"), texts(back));
        assertEquals(1_790_000_000, back.get(2).replaced);
        assertThrows(IllegalArgumentException.class, () -> KeepEdits.decode("12,99:short"));
        assertThrows(IllegalArgumentException.class, () -> KeepEdits.decode("garbage"));
        assertThrows(IllegalArgumentException.class, () -> KeepEdits.decode("1,2147483647:x"));
    }

    /** A message whose kept text can't be read starts its history again at the next edit instead of keeping none for good. */
    @Test public void anUnreadableKeptTextIsReplacedByTheNextEdit() {
        Settings.KEEP_EDIT_HISTORY.save(true);
        for (String unreadable : Arrays.asList("garbage", "1,2147483647:x")) {
            KeepEdits.remember(SELF, FRIEND, 7, "before", 100);
            memory.values.put("m_" + SELF + "_" + FRIEND + ":7", unreadable);
            assertTrue(unreadable, KeepEdits.remember(SELF, FRIEND, 7, "next", 200));
            assertEquals(unreadable, Arrays.asList("next"), texts(KeepEdits.earlier(SELF, FRIEND, 7)));
        }
    }

    @Test public void anUnreadableKeptTextReadsAsNoneAndIsReported() {
        Settings.KEEP_EDIT_HISTORY.save(true);
        KeepEdits.remember(SELF, FRIEND, 7, "before", 100);
        memory.values.put("m_" + SELF + "_" + FRIEND + ":7", "garbage");
        assertTrue(KeepEdits.earlier(SELF, FRIEND, 7).isEmpty());
        assertTrue(HookStatus.missing(FamilyNames.KEEP_DELETED_MESSAGES).toString().contains("reading earlier text"));
    }

    /** One account's storage queue and stored messages. */
    private static final class Account implements KeepEdits.Source {
        final Map<String, KeepEdits.Stored> rows = new HashMap<>();
        final List<Runnable> queue = new ArrayList<>();
        final List<String> read = new ArrayList<>();
        final Map<Long, KeepEdits.Kind> kinds = new HashMap<>();
        final Map<String, EditMedia.OnPhone> files = new HashMap<>();
        final List<String> fetched = new ArrayList<>();
        final List<Object> redrawn = new ArrayList<>();

        @Override public long self() { return SELF; }

        @Override public void post(Runnable work) { queue.add(work); }

        @Override public KeepEdits.Stored stored(long dialogId, int id) {
            read.add(dialogId + ":" + id);
            return rows.get(dialogId + ":" + id);
        }

        @Override public KeepEdits.Kind kind(long dialogId) { return kinds.getOrDefault(dialogId, KeepEdits.Kind.PRIVATE); }

        @Override public EditMedia.OnPhone media(KeepEdits.Stored stored) { return files.get(stored.held.key); }

        @Override public void fetch(KeepEdits.Stored stored) { fetched.add(stored.held.key); }

        @Override public void redraw(long dialogId, ArrayList<Object> messages) { redrawn.addAll(messages); }

        void runQueue() {
            List<Runnable> work = new ArrayList<>(queue);
            queue.clear();
            for (Runnable runnable : work) runnable.run();
        }
    }

    private static final class Memory implements KeepEdits.Persist {
        final Map<String, String> values = new HashMap<>();
        boolean failWrites;
        boolean failClear;

        @Override public String read(String key) { return values.getOrDefault(key, ""); }

        @Override public boolean write(Map<String, String> entries) {
            if (failWrites) return false;
            for (Map.Entry<String, String> entry : entries.entrySet()) {
                if (entry.getValue() == null) values.remove(entry.getKey());
                else values.put(entry.getKey(), entry.getValue());
            }
            return true;
        }

        @Override public int clear() {
            if (failClear) return -1;
            int count = 0;
            for (String key : values.keySet()) if (key.startsWith("m_")) count++;
            values.clear();
            return count;
        }

        @Override public Set<Long> owners() {
            Set<Long> owners = new HashSet<>();
            for (String key : values.keySet()) if (key.startsWith("order_")) owners.add(Long.parseLong(key.substring(6)));
            return owners;
        }

        @Override public long bytes() {
            long bytes = 0;
            for (String value : values.values()) bytes += value.length();
            return bytes;
        }
    }
}
