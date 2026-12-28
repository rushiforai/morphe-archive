package app.hushmessenger.extension;

import android.content.Context;
import android.net.Uri;
import android.os.Bundle;
import android.os.Looper;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.Executor;
import java.util.concurrent.RejectedExecutionException;
import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowToast;
import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 36)
public class SaveVoiceMenuTest {
    static final Executor WORKER = VoiceMessages.copies;
    static final VoiceMessages.Library SHARED = VoiceMessages.library;
    static final SaveVoiceMenu.Menu STUBS = SaveVoiceMenu.menu;
    /** Here and not in a test: the first use runs VoiceMessagesTest's static setup, which keeps whatever worker and library are set then. */
    static final byte[] SOUND = VoiceMessagesTest.m4a("sound");

    @Rule public TemporaryFolder folder = new TemporaryFolder();

    final Object ourRow = new Object();
    final Object copyRow = new Object();
    final Object otherRow = new Object();
    final Object tap = new Object();
    final Object session = new Object();
    final Uri message = Uri.parse("content://message/1");
    final Object sheet = new Object();
    final Object hold = new Object();
    final Uri remote = Uri.parse("https://example.com/voice.m4a");

    /** The stand-in for Messenger's classes. */
    final class FakeMenu implements SaveVoiceMenu.Menu {
        boolean voice = true, voiceFails, rowFails, rowIdFails, fetchFails;
        Object row = ourRow, givenSession = session;
        Uri audio;
        CharSequence title;
        int id, fetches;
        Object fetchedSession, fetchedMessage;
        Uri heldVoice = remote, fetchedVoice;
        boolean voiceUriFails;
        Object heldMessage = hold;
        final List<Object> sheetRows = new ArrayList<>();
        Object sheetBuilder;
        String words;
        boolean transcriptFails;

        @Override public Object row(CharSequence title, int id) {
            if (rowFails) throw new IllegalStateException("no row");
            this.title = title;
            this.id = id;
            return id == SaveVoiceMenu.COPY_ROW_ID && row != null ? copyRow : row;
        }

        @Override public int rowId(Object item) {
            if (rowIdFails) throw new ClassCastException("not an item");
            return item == ourRow ? SaveVoiceMenu.ROW_ID : item == copyRow ? SaveVoiceMenu.COPY_ROW_ID : 7;
        }

        @Override public String transcript(Object given) {
            if (transcriptFails) throw new IllegalStateException("no transcript");
            return given == hold ? words : null;
        }

        @Override public boolean isVoice(Object message) {
            if (voiceFails) throw new IllegalStateException("no classifier");
            return voice;
        }

        @Override public Object session(Object tap) {
            return givenSession;
        }

        @Override public Uri fetch(Object session, Object message) {
            fetches++;
            fetchedSession = session;
            fetchedMessage = message;
            if (fetchFails) throw new IllegalStateException("no download");
            return audio;
        }

        @Override public boolean addRow(Object builder, Object row) {
            sheetBuilder = builder;
            sheetRows.add(row);
            return true;
        }

        @Override public Object held(Object tap) {
            return heldMessage;
        }

        @Override public Object sheetSession(Object tap) {
            return givenSession;
        }

        @Override public Uri voiceUri(Object given) {
            if (voiceUriFails) throw new IllegalStateException("no row model");
            return given == hold ? heldVoice : null;
        }

        @Override public Uri fetchUri(Object session, Uri voice) {
            fetches++;
            fetchedSession = session;
            fetchedVoice = voice;
            if (fetchFails) throw new IllegalStateException("no download");
            return audio;
        }
    }

    final FakeMenu fake = new FakeMenu();
    final List<String> added = new ArrayList<>();
    final Set<String> stored = new HashSet<>();

    final VoiceMessages.Library library = new VoiceMessages.Library() {
        @Override public boolean has(Context context, String hash) {
            return stored.contains(hash);
        }

        @Override public void add(Context context, String name, String mime, byte[] sound) {
            added.add(name + "|" + mime);
        }
    };

    @Before public void reset() {
        Settings.initialize(RuntimeEnvironment.getApplication());
        Settings.preferences.edit().clear().commit();
        Settings.activeAt.clear();
        Settings.hookErrors.clear();
        CrashGuard.resetForTests();
        VoiceMessages.saved.clear();
        VoiceMessages.copies = Runnable::run;
        VoiceMessages.library = library;
        SaveVoiceMenu.menu = fake;
    }

    @After public void restore() {
        VoiceMessages.copies = WORKER;
        VoiceMessages.library = SHARED;
        VoiceMessages.saved.clear();
        SaveVoiceMenu.menu = STUBS;
    }

    void turnOn() {
        Settings.preferences.edit().putBoolean(SaveVoiceMenu.KEY, true).commit();
    }

    Bundle extra() {
        Bundle bundle = new Bundle();
        bundle.putParcelable("rowMessage", message);
        return bundle;
    }

    Uri cached() throws IOException {
        File file = folder.newFile();
        Files.write(file.toPath(), SOUND);
        return Uri.fromFile(file);
    }

    String toast() {
        Shadows.shadowOf(Looper.getMainLooper()).idle();
        return ShadowToast.getTextOfLatestToast();
    }

    static List<Object> rows(int count) {
        List<Object> rows = new ArrayList<>();
        for (int i = 0; i < count; i++) rows.add("row" + i);
        return rows;
    }

    @Test public void withTheSwitchOffTheMenuKeepsItsOwnList() {
        List<Object> rows = rows(4);
        assertSame(rows, SaveVoiceMenu.rows(rows, extra()));
        assertNull(fake.title);
    }

    @Test public void aMenuThatIsntForAMessageKeepsItsOwnList() {
        turnOn();
        List<Object> rows = rows(4);
        assertSame(rows, SaveVoiceMenu.rows(rows, "not a Bundle"));
        assertSame(rows, SaveVoiceMenu.rows(rows, null));
        assertSame(rows, SaveVoiceMenu.rows(rows, new Bundle()));
        assertNull(fake.title);
    }

    @Test public void anotherKindOfMessageKeepsItsOwnList() {
        turnOn();
        fake.voice = false;
        List<Object> rows = rows(4);
        assertSame(rows, SaveVoiceMenu.rows(rows, extra()));
        assertNull(fake.title);
    }

    @Test public void aVoiceMessageGetsTheRowUnderMore() {
        turnOn();
        List<Object> rows = rows(5);
        List<Object> added = SaveVoiceMenu.rows(rows, extra());
        assertEquals(Arrays.asList("row0", "row1", "row2", ourRow, "row3", "row4"), added);
        assertEquals("Save voice message", fake.title.toString());
        assertEquals(SaveVoiceMenu.ROW_ID, fake.id);
        assertEquals("The builder's own list stays as it was", rows(5), rows);
    }

    /** Messenger splits a long menu in two and builds the More part as a second menu with the same message. */
    @Test public void theMorePartOfASplitMenuKeepsOneRow() {
        turnOn();
        List<Object> more = new ArrayList<>(Arrays.asList(ourRow, otherRow));
        assertSame(more, SaveVoiceMenu.rows(more, extra()));
    }

    @Test public void aShortMenuGetsTheRowAtItsEnd() {
        turnOn();
        assertEquals(Arrays.asList("row0", ourRow), SaveVoiceMenu.rows(rows(1), extra()));
        assertEquals(Collections.singletonList(ourRow), SaveVoiceMenu.rows(rows(0), extra()));
    }

    @Test public void aListThatCantBeChangedStillGetsTheRow() {
        turnOn();
        assertEquals(Arrays.asList("row0", ourRow), SaveVoiceMenu.rows(Collections.unmodifiableList(rows(1)), extra()));
    }

    @Test public void noListStaysNoList() {
        turnOn();
        assertNull(SaveVoiceMenu.rows(null, extra()));
    }

    @Test public void aFailureKeepsTheMenuAndIsRecorded() {
        turnOn();
        List<Object> rows = rows(4);
        fake.voiceFails = true;
        assertSame(rows, SaveVoiceMenu.rows(rows, extra()));
        assertTrue(Settings.hookErrors.get(SaveVoiceMenu.KEY).startsWith("java.lang.IllegalStateException"));
        fake.voiceFails = false;
        fake.rowFails = true;
        assertSame(rows, SaveVoiceMenu.rows(rows, extra()));
        fake.rowFails = false;
        fake.row = null;
        assertSame("Stubs that were never written make no row", rows, SaveVoiceMenu.rows(rows, extra()));
    }

    @Config(sdk = 28)
    @Test public void androidNineGetsNoRow() {
        turnOn();
        List<Object> rows = rows(4);
        assertSame(rows, SaveVoiceMenu.rows(rows, extra()));
        assertNull(fake.title);
    }

    @Test public void messengersOwnRowsGoBackToMessenger() throws IOException {
        fake.audio = cached();
        assertFalse(SaveVoiceMenu.clicked(tap, otherRow, extra()));
        assertFalse(SaveVoiceMenu.clicked(tap, null, extra()));
        assertEquals(0, fake.fetches);
        assertNull(ShadowToast.getTextOfLatestToast());
    }

    @Test public void aRowItCantReadGoesBackToMessenger() {
        fake.rowIdFails = true;
        assertFalse(SaveVoiceMenu.clicked(tap, ourRow, extra()));
        assertEquals(0, fake.fetches);
        assertTrue(Settings.hookErrors.containsKey(SaveVoiceMenu.KEY));
    }

    @Test public void tappingTheRowSavesThatVoiceMessageWithTheSwitchForPlaysOff() throws IOException {
        fake.audio = cached();
        assertTrue(SaveVoiceMenu.clicked(tap, ourRow, extra()));
        assertEquals(1, fake.fetches);
        assertSame(session, fake.fetchedSession);
        assertEquals(message, fake.fetchedMessage);
        assertEquals(1, added.size());
        assertTrue(added.get(0), added.get(0).startsWith("Voice message "));
        assertTrue(added.get(0), added.get(0).endsWith(".m4a|audio/mp4"));
        assertEquals("Saved to Recordings/Messenger", toast());
    }

    @Test public void aVoiceMessageThatsAlreadySavedCountsAsSaved() throws Exception {
        fake.audio = cached();
        stored.add(VoiceMessages.hash(SOUND));
        assertTrue(SaveVoiceMenu.clicked(tap, ourRow, extra()));
        assertTrue(added.isEmpty());
        assertEquals("Saved to Recordings/Messenger", toast());
    }

    @Test public void savingByHandPutsBackACopyThatWasDeleted() throws Exception {
        fake.audio = cached();
        VoiceMessages.saved.add(VoiceMessages.hash(SOUND));
        assertTrue(SaveVoiceMenu.clicked(tap, ourRow, extra()));
        assertEquals(1, added.size());
        assertEquals("Saved to Recordings/Messenger", toast());
    }

    @Test public void aFailedDownloadSaysSo() {
        assertTrue(SaveVoiceMenu.clicked(tap, ourRow, extra()));
        assertEquals(1, fake.fetches);
        assertTrue(added.isEmpty());
        assertEquals("Couldn't save this voice message", toast());
    }

    @Test public void aDownloadThatThrowsSaysSoAndIsRecorded() {
        fake.fetchFails = true;
        assertTrue(SaveVoiceMenu.clicked(tap, ourRow, extra()));
        assertEquals("Couldn't save this voice message", toast());
        assertTrue(Settings.hookErrors.containsKey(SaveVoiceMenu.KEY));
    }

    @Test public void aFileThatIsntOnThePhoneIsNotFetchedAgain() {
        fake.audio = Uri.parse("https://example.com/voice.m4a");
        assertTrue(SaveVoiceMenu.clicked(tap, ourRow, extra()));
        assertTrue(added.isEmpty());
        assertEquals("Couldn't save this voice message", toast());
    }

    @Test public void aFileThatIsntSoundIsNotKept() throws IOException {
        File file = folder.newFile();
        Files.write(file.toPath(), "not a sound".getBytes(java.nio.charset.StandardCharsets.ISO_8859_1));
        fake.audio = Uri.fromFile(file);
        assertTrue(SaveVoiceMenu.clicked(tap, ourRow, extra()));
        assertTrue(added.isEmpty());
        assertEquals("Couldn't save this voice message", toast());
    }

    @Test public void aFullQueueSaysSoInsteadOfDroppingTheTap() throws IOException {
        fake.audio = cached();
        VoiceMessages.copies = work -> { throw new RejectedExecutionException(); };
        assertTrue(SaveVoiceMenu.clicked(tap, ourRow, extra()));
        assertEquals(0, fake.fetches);
        assertEquals("Couldn't save this voice message", toast());
    }

    @Test public void aTapWithNoMessageOrAccountSaysSo() throws IOException {
        fake.audio = cached();
        assertTrue(SaveVoiceMenu.clicked(tap, ourRow, new Bundle()));
        assertEquals("Couldn't save this voice message", toast());
        ShadowToast.reset();
        fake.givenSession = null;
        assertTrue(SaveVoiceMenu.clicked(tap, ourRow, extra()));
        assertEquals("Couldn't save this voice message", toast());
        assertEquals(0, fake.fetches);
    }

    @Test public void theSaveRunsOnTheWorkerNotOnTheTap() throws IOException {
        fake.audio = cached();
        List<Runnable> queued = new ArrayList<>();
        VoiceMessages.copies = queued::add;
        assertTrue(SaveVoiceMenu.clicked(tap, ourRow, extra()));
        assertEquals("Nothing is read on the main thread", 0, fake.fetches);
        queued.get(0).run();
        assertEquals(1, fake.fetches);
        assertEquals(1, added.size());
    }

    @Test public void aVoiceMessagesSheetGetsTheRow() {
        turnOn();
        SaveVoiceMenu.sheetRow(sheet, hold);
        assertSame(sheet, fake.sheetBuilder);
        assertEquals(Collections.singletonList(ourRow), fake.sheetRows);
        assertEquals("Save voice message", fake.title.toString());
        assertEquals(SaveVoiceMenu.ROW_ID, fake.id);
    }

    @Test public void anotherMessagesSheetGetsNoRow() {
        turnOn();
        fake.heldVoice = null;
        SaveVoiceMenu.sheetRow(sheet, hold);
        SaveVoiceMenu.sheetRow(sheet, new Object());
        SaveVoiceMenu.sheetRow(sheet, null);
        assertTrue(fake.sheetRows.isEmpty());
        assertNull(fake.title);
    }

    @Test public void withTheSwitchOffTheSheetGetsNoRow() {
        SaveVoiceMenu.sheetRow(sheet, hold);
        assertTrue(fake.sheetRows.isEmpty());
    }

    @Config(sdk = 28)
    @Test public void androidNinesSheetGetsNoRow() {
        turnOn();
        SaveVoiceMenu.sheetRow(sheet, hold);
        assertTrue(fake.sheetRows.isEmpty());
    }

    @Test public void aSheetThatFailsKeepsItsOwnRowsAndIsRecorded() {
        turnOn();
        fake.voiceUriFails = true;
        SaveVoiceMenu.sheetRow(sheet, hold);
        assertTrue(fake.sheetRows.isEmpty());
        assertTrue(Settings.hookErrors.get(SaveVoiceMenu.KEY).startsWith("java.lang.IllegalStateException"));
        fake.voiceUriFails = false;
        fake.row = null;
        SaveVoiceMenu.sheetRow(sheet, hold);
        assertTrue("Stubs that were never written make no row", fake.sheetRows.isEmpty());
    }

    @Test public void theSheetsOwnRowsGoBackToMessenger() {
        assertFalse(SaveVoiceMenu.sheetClicked(tap, otherRow));
        assertFalse(SaveVoiceMenu.sheetClicked(tap, null));
        assertEquals(0, fake.fetches);
        assertNull(ShadowToast.getTextOfLatestToast());
    }

    @Test public void aSheetRowItCantReadGoesBackToMessenger() {
        fake.rowIdFails = true;
        assertFalse(SaveVoiceMenu.sheetClicked(tap, ourRow));
        assertEquals(0, fake.fetches);
        assertTrue(Settings.hookErrors.containsKey(SaveVoiceMenu.KEY));
    }

    @Test public void tappingTheSheetRowDownloadsThatVoiceMessageAndKeepsIt() throws IOException {
        fake.audio = cached();
        assertTrue(SaveVoiceMenu.sheetClicked(tap, ourRow));
        assertEquals(1, fake.fetches);
        assertSame(session, fake.fetchedSession);
        assertEquals(remote, fake.fetchedVoice);
        assertEquals(1, added.size());
        assertTrue(added.get(0), added.get(0).endsWith(".m4a|audio/mp4"));
        assertEquals("Saved to Recordings/Messenger", toast());
    }

    @Test public void aVoiceMessageOnThePhoneNeedsNoDownload() throws IOException {
        fake.heldVoice = cached();
        assertTrue(SaveVoiceMenu.sheetClicked(tap, ourRow));
        assertEquals(0, fake.fetches);
        assertEquals(1, added.size());
        assertEquals("Saved to Recordings/Messenger", toast());
    }

    @Test public void aSheetDownloadThatFailsSaysSo() {
        assertTrue("The download gave nothing back", SaveVoiceMenu.sheetClicked(tap, ourRow));
        assertEquals("Couldn't save this voice message", toast());
        ShadowToast.reset();
        fake.audio = remote;
        assertTrue("The download gave back a link", SaveVoiceMenu.sheetClicked(tap, ourRow));
        assertEquals("Couldn't save this voice message", toast());
        ShadowToast.reset();
        fake.fetchFails = true;
        assertTrue(SaveVoiceMenu.sheetClicked(tap, ourRow));
        assertEquals("Couldn't save this voice message", toast());
        assertTrue(Settings.hookErrors.containsKey(SaveVoiceMenu.KEY));
        assertTrue(added.isEmpty());
    }

    @Test public void aSheetTapWithNoVoiceMessageOrAccountSaysSo() throws IOException {
        fake.audio = cached();
        fake.heldMessage = new Object();
        assertTrue(SaveVoiceMenu.sheetClicked(tap, ourRow));
        assertEquals("Couldn't save this voice message", toast());
        ShadowToast.reset();
        fake.heldMessage = hold;
        fake.givenSession = null;
        assertTrue(SaveVoiceMenu.sheetClicked(tap, ourRow));
        assertEquals("Couldn't save this voice message", toast());
        assertEquals(0, fake.fetches);
    }

    @Test public void aFullQueueSaysSoOnTheSheetToo() throws IOException {
        fake.audio = cached();
        VoiceMessages.copies = work -> { throw new RejectedExecutionException(); };
        assertTrue(SaveVoiceMenu.sheetClicked(tap, ourRow));
        assertEquals(0, fake.fetches);
        assertEquals("Couldn't save this voice message", toast());
    }

    @Test public void theSheetsSaveRunsOnTheWorkerNotOnTheTap() throws IOException {
        fake.audio = cached();
        List<Runnable> queued = new ArrayList<>();
        VoiceMessages.copies = queued::add;
        assertTrue(SaveVoiceMenu.sheetClicked(tap, ourRow));
        assertEquals("Nothing is read on the main thread", 0, fake.fetches);
        queued.get(0).run();
        assertEquals(1, fake.fetches);
        assertEquals(1, added.size());
    }

    void copyOn() {
        Settings.preferences.edit().putBoolean(SaveVoiceMenu.COPY_KEY, true).commit();
    }

    CharSequence clipboardWords() {
        android.content.ClipboardManager clipboard = (android.content.ClipboardManager)
            RuntimeEnvironment.getApplication().getSystemService(Context.CLIPBOARD_SERVICE);
        android.content.ClipData clip = clipboard.getPrimaryClip();
        return clip == null || clip.getItemCount() == 0 ? null : clip.getItemAt(0).getText();
    }

    @Test public void aShownTranscriptGetsTheCopyRowWithTheSaveSwitchOff() {
        copyOn();
        fake.words = "See you at eight";
        SaveVoiceMenu.sheetRow(sheet, hold);
        assertEquals(Collections.singletonList(copyRow), fake.sheetRows);
        assertEquals("Copy transcript", fake.title.toString());
        assertEquals(SaveVoiceMenu.COPY_ROW_ID, fake.id);
    }

    @Test public void withBothSwitchesOnSaveComesFirstThenCopy() {
        turnOn();
        copyOn();
        fake.words = "See you at eight";
        SaveVoiceMenu.sheetRow(sheet, hold);
        assertEquals(Arrays.asList(ourRow, copyRow), fake.sheetRows);
    }

    @Test public void noTranscriptOnScreenOrTheSwitchOffGetsNoCopyRow() {
        copyOn();
        fake.words = null;
        SaveVoiceMenu.sheetRow(sheet, hold);
        fake.words = "   ";
        SaveVoiceMenu.sheetRow(sheet, hold);
        SaveVoiceMenu.sheetRow(sheet, new Object());
        assertTrue(fake.sheetRows.isEmpty());
        Settings.preferences.edit().putBoolean(SaveVoiceMenu.COPY_KEY, false).commit();
        fake.words = "See you at eight";
        SaveVoiceMenu.sheetRow(sheet, hold);
        assertTrue(fake.sheetRows.isEmpty());
    }

    @Test public void aTranscriptThatCantBeReadKeepsTheSaveRowAndIsRecordedUnderItsOwnSwitch() {
        turnOn();
        copyOn();
        fake.transcriptFails = true;
        SaveVoiceMenu.sheetRow(sheet, hold);
        assertEquals(Collections.singletonList(ourRow), fake.sheetRows);
        assertTrue(Settings.hookErrors.get(SaveVoiceMenu.COPY_KEY).startsWith("java.lang.IllegalStateException"));
        assertFalse(Settings.hookErrors.containsKey(SaveVoiceMenu.KEY));
    }

    @Test public void tappingCopyPutsTheWordsOnTheClipboardAndAndroidSaysSo() {
        fake.words = "See you at eight";
        assertTrue(SaveVoiceMenu.sheetClicked(tap, copyRow));
        assertEquals("See you at eight", clipboardWords().toString());
        assertNull("Android 13 and newer show their own copy notice", toast());
        assertEquals(0, fake.fetches);
    }

    @Config(sdk = 28)
    @Test public void beforeAndroid13ACopySaysSoItself() {
        fake.words = "See you at eight";
        assertTrue(SaveVoiceMenu.sheetClicked(tap, copyRow));
        assertEquals("See you at eight", clipboardWords().toString());
        assertEquals("Transcript copied", toast());
    }

    @Test public void aTranscriptGoneSinceTheSheetOpenedSaysSoAndCopiesNothing() {
        fake.words = null;
        assertTrue(SaveVoiceMenu.sheetClicked(tap, copyRow));
        assertNull(clipboardWords());
        assertEquals("Couldn't copy the transcript", toast());
        fake.words = "See you at eight";
        fake.transcriptFails = true;
        assertTrue(SaveVoiceMenu.sheetClicked(tap, copyRow));
        assertNull(clipboardWords());
        assertTrue(Settings.hookErrors.containsKey(SaveVoiceMenu.COPY_KEY));
    }

    @Test public void theStubsAsShippedChangeNothing() {
        SaveVoiceMenu.menu = STUBS;
        turnOn();
        List<Object> rows = rows(4);
        assertSame(rows, SaveVoiceMenu.rows(rows, extra()));
        assertFalse(SaveVoiceMenu.clicked(tap, ourRow, extra()));
        SaveVoiceMenu.sheetRow(sheet, hold);
        assertFalse(SaveVoiceMenu.sheetClicked(tap, ourRow));
        assertFalse(SaveVoiceMenu.addRow(sheet, ourRow));
        assertNull(SaveVoiceMenu.held(tap));
        assertNull(SaveVoiceMenu.sheetSession(tap));
        assertNull(SaveVoiceMenu.voiceUri(hold));
        assertNull(SaveVoiceMenu.fetchUri(session, remote));
        assertNull(SaveVoiceMenu.transcript(hold));
        assertNull(SaveVoiceMenu.row("title", 1));
        assertEquals(0, SaveVoiceMenu.rowId(ourRow));
        assertFalse(SaveVoiceMenu.isVoice(message));
        assertNull(SaveVoiceMenu.session(tap));
        assertNull(SaveVoiceMenu.fetch(session, message));
    }

    @Test public void theRowsIdCantBeOneOfMessengers() {
        assertTrue("Messenger's own ids are small", SaveVoiceMenu.ROW_ID > 0xFFFF);
    }

    /** The menu builder's cut, as 591 makes it: everything in the bar when it fits, else the first width - 1 and More. */
    private static List<Object> bar(List<?> list, int width) {
        return list.size() <= width ? new ArrayList<>(list) : new ArrayList<>(list.subList(0, width - 1));
    }

    private static List<?> moreSheet(List<?> list, int width) {
        return list.size() <= width ? null : MessageActions.sheet(new ArrayList<>(list.subList(width - 1, list.size())));
    }

    private static void assertItems(List<?> got, Object... expected) {
        assertEquals(expected.length, got.size());
        for (int i = 0; i < expected.length; i++) assertSame("item " + i, expected[i], got.get(i));
    }

    @Test public void aVoiceMessageWhoseActionsAllFitStillGetsMoreForItsSaveRow() {
        turnOn();
        MessageActions.resetForTests();
        Object reply = new Object(), forward = new Object(), delete = new Object();
        MessageActions.hold(hold);
        List<Object> cut = new ArrayList<>(MessageActions.arrange(List.of(reply, forward, delete), 0, 5));
        assertItems(cut, reply, forward, delete, delete, delete);
        int width = MessageActions.width(cut, 5);
        assertEquals("One past the real actions, for More", 4, width);
        assertItems(bar(cut, width), reply, forward, delete);
        assertItems(moreSheet(cut, width));
        // The sheet then gets the Save row as before.
        SaveVoiceMenu.sheetRow(sheet, hold);
        assertEquals(List.of(ourRow), fake.sheetRows);
        assertTrue(Settings.hookErrors.isEmpty());
    }

    @Test public void aBarThatsExactlyFullMovesOnlyItsLastActionUnderMore() {
        turnOn();
        MessageActions.resetForTests();
        Object a = new Object(), b = new Object(), c = new Object(), d = new Object(), e = new Object();
        MessageActions.hold(hold);
        List<Object> cut = new ArrayList<>(MessageActions.arrange(List.of(a, b, c, d, e), 1, 5));
        assertItems(cut, a, b, c, d, e, e);
        int width = MessageActions.width(cut, 5);
        assertEquals("The bar's own size", 5, width);
        assertItems(bar(cut, width), a, b, c, d);
        assertItems(moreSheet(cut, width), e);
    }

    @Test public void aShowingTranscriptKeepsMoreForCopyTranscriptToo() {
        Settings.preferences.edit().putBoolean(SaveVoiceMenu.COPY_KEY, true).commit();
        MessageActions.resetForTests();
        Object reply = new Object(), forward = new Object();
        fake.words = "see you at five";
        MessageActions.hold(hold);
        List<Object> cut = new ArrayList<>(MessageActions.arrange(List.of(reply, forward), 0, 4));
        int width = MessageActions.width(cut, 4);
        assertEquals(3, width);
        assertItems(bar(cut, width), reply, forward);
        assertItems(moreSheet(cut, width));
    }

    @Test public void menusWithNothingForMoreAreLeftAsMessengerMadeThem() {
        MessageActions.resetForTests();
        Object reply = new Object(), forward = new Object();
        List<Object> two = List.of(reply, forward);
        // Both switches off.
        MessageActions.hold(hold);
        assertSame(two, MessageActions.arrange(two, 0, 5));
        assertEquals(5, MessageActions.width(new ArrayList<>(two), 5));
        turnOn();
        // Not a voice message.
        MessageActions.hold(new Object());
        assertSame(two, MessageActions.arrange(two, 0, 5));
        // A transcript still being made gives Copy transcript nothing to show yet.
        Settings.preferences.edit().putBoolean(SaveVoiceMenu.COPY_KEY, true).commit();
        fake.heldVoice = null;
        fake.words = "  ";
        MessageActions.hold(hold);
        assertSame(two, MessageActions.arrange(two, 0, 5));
        fake.heldVoice = remote;
        // Already more than fit: Messenger makes More itself.
        List<Object> six = List.of(new Object(), new Object(), new Object(), new Object(), new Object(), reply);
        MessageActions.hold(hold);
        assertSame(six, MessageActions.arrange(six, 0, 5));
        // No held message handed in, as when the menu is made by a build the patch didn't reach.
        assertSame(two, MessageActions.arrange(two, 0, 5));
        // A sheet from a menu that wasn't padded keeps its list.
        List<Object> handed = List.of(forward, reply);
        assertSame(handed, MessageActions.sheet(handed));
        assertTrue(Settings.hookErrors.isEmpty());
    }

    @Test public void aHeldMessageThatCantBeReadLeavesTheMenuAloneAndSaysSo() {
        turnOn();
        MessageActions.resetForTests();
        fake.voiceUriFails = true;
        List<Object> two = List.of(new Object(), new Object());
        MessageActions.hold(hold);
        assertSame(two, MessageActions.arrange(two, 0, 5));
        assertTrue(Settings.hookErrors.containsKey(SaveVoiceMenu.KEY));
    }
}
