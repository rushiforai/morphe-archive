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
import app.hushtelegram.extension.telegram.settings.FamilyNames;
import app.hushtelegram.extension.telegram.settings.Settings;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

/** Videos sent as files playing in Telegram's own player (#121). */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class VideoFilesTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    private VideoFiles.Telegram saved;
    private final FakeTelegram fake = new FakeTelegram();

    @Before public void setUp() {
        saved = VideoFiles.telegram;
        VideoFiles.telegram = fake;
        Settings.VIDEO_FILES.resetToDefault();
        HookStatus.clear();
    }

    @After public void tearDown() {
        VideoFiles.telegram = saved;
        PauseForTests.resume();
        Settings.VIDEO_FILES.resetToDefault();
        HookStatus.clear();
    }

    /** A document from a cloud chat with one file name attribute. */
    private static Doc file(String name, String mime) {
        Doc doc = new Doc();
        doc.mime = mime;
        if (name != null) doc.attributes.add(new Name(name));
        return doc;
    }

    private static Message message(Doc doc) {
        Message message = new Message();
        message.document = doc;
        return message;
    }

    @Test public void offByDefaultEveryDocumentKeepsTelegramsAnswer() {
        assertFalse(Settings.VIDEO_FILES.defaultValue);
        assertFalse(Settings.VIDEO_FILES.get());
        Doc mp4 = file("clip.mp4", "video/mp4");
        assertEquals(0, VideoFiles.plays(mp4));
        assertEquals(0, VideoFiles.streams(message(mp4)));
        assertFalse(VideoFiles.stored(mp4));
    }

    @Test public void onTheVideosTelegramsPlayerOpensPlayAndStream() {
        Settings.VIDEO_FILES.save(true);
        List<Doc> playable = Arrays.asList(
                file("clip.mp4", "video/mp4"), file("clip.m4v", "video/x-m4v"), file("clip.mov", "video/quicktime"),
                file("clip.mkv", "video/x-matroska"), file("clip.webm", "video/webm"),
                // Upper case endings, a type with parameters, and a file sent without a known type.
                file("HOLIDAY.MP4", "Video/MP4"), file("clip.mp4", "video/mp4; codecs=avc1"),
                file("clip.mkv", "application/octet-stream"), file("clip.webm", null), file("clip.mov", ""),
                // A video type with no file name attribute at all.
                file(null, "video/mp4"));
        for (Doc doc : playable) {
            assertEquals(doc.toString(), 1, VideoFiles.plays(doc));
            assertEquals(doc.toString(), 1, VideoFiles.streams(message(doc)));
        }
        assertTrue(String.join("\n", HookStatus.report()), String.join("\n", HookStatus.report()).contains(FamilyNames.KEEP_VIDEOS_MUTED));
    }

    @Test public void everythingElseStaysAFile() {
        Settings.VIDEO_FILES.save(true);
        List<Doc> stock = new ArrayList<>(Arrays.asList(
                // Formats Telegram's player doesn't open, by name or by type.
                file("clip.avi", "video/x-msvideo"), file("clip.wmv", "video/x-ms-wmv"), file("clip.flv", "video/x-flv"),
                file("clip.ts", "video/mp2t"), file(null, "video/x-msvideo"), file("clip.avi", "video/mp4"),
                file("clip.mp4", "video/x-msvideo"), file("clip.", "video/mp4"), file("notes.pdf", "application/pdf"),
                // No type and no ending says nothing about what it is.
                file("clip", "application/octet-stream"), file(null, null)));
        Doc secret = file("clip.mp4", "video/mp4");
        secret.encrypted = true;
        Doc local = file("clip.mp4", "video/mp4");
        local.hash = 0;
        Doc unsent = file("clip.mp4", "video/mp4");
        unsent.id = 0;
        Doc noCenter = file("clip.mp4", "video/mp4");
        noCenter.dc = 0;
        Doc empty = file("clip.mp4", "video/mp4");
        empty.size = 0;
        // A video, GIF or sticker attribute means Telegram already decides what it is.
        Doc known = file("clip.mp4", "video/mp4");
        known.attributes.add(new Object());
        Doc broken = file("clip.mp4", "video/mp4");
        broken.attributes.add(null);
        stock.addAll(Arrays.asList(secret, local, unsent, noCenter, empty, known, broken));
        for (Doc doc : stock) {
            assertEquals(doc.toString(), 0, VideoFiles.plays(doc));
            assertEquals(doc.toString(), 0, VideoFiles.streams(message(doc)));
        }
        assertEquals(0, VideoFiles.plays(null));
        assertEquals(0, VideoFiles.streams(null));
        assertEquals(0, VideoFiles.streams(message(null)));
    }

    @Test public void foldersGetTelegramsOwnAnswerWhileTheSwitchIsOn() {
        Settings.VIDEO_FILES.save(true);
        Doc mp4 = file("clip.mp4", "video/mp4");
        // Telegram's own question, hooked, says yes now; the folder pick still gets its stock no.
        assertTrue(fake.isVideoDocument(mp4));
        assertFalse(VideoFiles.stored(mp4));
        assertEquals(Arrays.asList(0), fake.answeredInside);
        // And the next question outside a folder pick is answered as a video again.
        assertEquals(1, VideoFiles.plays(mp4));
        Doc real = file(null, "video/mp4");
        real.stockVideo = true;
        assertTrue(VideoFiles.stored(real));
    }

    @Test public void sendingAndForwardingGetTelegramsOwnAnswerWhileTheSwitchIsOn() {
        Settings.VIDEO_FILES.save(true);
        Message sent = new Message();
        sent.document = file("clip.mp4", "video/mp4");
        // Shown as a video in the chat, but SendMessagesHelper still sees the file Telegram sees.
        assertTrue(fake.isVideoDocument(sent.document));
        assertFalse(VideoFiles.storedMessage(sent));
        assertEquals(Arrays.asList(0), fake.answeredInside);
        assertEquals(1, VideoFiles.plays(sent.document));
        sent.document.stockVideo = true;
        assertTrue(VideoFiles.storedMessage(sent));
        fake.failStock = true;
        assertFalse(VideoFiles.storedMessage(sent));
        fake.failStock = false;
        assertEquals("the next question outside a send is the switch's again", 1, VideoFiles.plays(file("b.mp4", "video/mp4")));
    }

    @Test public void aFolderPickThatFailsAnswersNoAndLeavesTheNextQuestionAlone() {
        Settings.VIDEO_FILES.save(true);
        Doc mp4 = file("clip.mp4", "video/mp4");
        fake.failStock = true;
        assertFalse(VideoFiles.stored(mp4));
        assertFalse(HookStatus.missing(FamilyNames.KEEP_VIDEOS_MUTED).isEmpty());
        fake.failStock = false;
        assertEquals(1, VideoFiles.plays(mp4));
    }

    @Test public void pausedOrBeforeSettingsLoadEveryAnswerIsTelegrams() {
        Settings.VIDEO_FILES.save(true);
        Doc mp4 = file("clip.mp4", "video/mp4");
        for (HushTelegramPause.Reason reason : HushTelegramPause.Reason.values()) {
            if (reason == HushTelegramPause.Reason.NONE) continue;
            PauseForTests.pause(reason);
            assertEquals(reason.name(), 0, VideoFiles.plays(mp4));
            assertEquals(reason.name(), 0, VideoFiles.streams(message(mp4)));
            PauseForTests.resume();
            assertEquals(reason.name(), 1, VideoFiles.plays(mp4));
        }
        SettingsContextRule.withoutContext(() -> {
            assertEquals(0, VideoFiles.plays(mp4));
            assertEquals(0, VideoFiles.streams(message(mp4)));
        });
    }

    @Test public void aDocumentThatCantBeReadIsTelegrams() {
        Settings.VIDEO_FILES.save(true);
        Doc mp4 = file("clip.mp4", "video/mp4");
        fake.failReads = true;
        assertEquals(0, VideoFiles.plays(mp4));
        assertEquals(0, VideoFiles.streams(message(mp4)));
        assertFalse(HookStatus.missing(FamilyNames.KEEP_VIDEOS_MUTED).isEmpty());
    }

    @Test public void nameEndingsAndTypesAreReadTheWayTheyAreSent() {
        assertNull(VideoFiles.ending(null));
        assertNull(VideoFiles.ending("clip"));
        assertEquals("", VideoFiles.ending("clip."));
        assertEquals("mkv", VideoFiles.ending("my.holiday.MKV"));
        assertTrue(VideoFiles.known(null, "video/webm"));
        assertTrue(VideoFiles.known("mov", null));
        assertFalse(VideoFiles.known(null, null));
        assertFalse(VideoFiles.known(null, "application/octet-stream"));
        assertFalse(VideoFiles.known("", "video/mp4"));
        assertFalse(VideoFiles.known("mp4", "image/jpeg"));
    }

    /** A TLRPC document's fields. */
    static final class Doc {
        boolean encrypted;
        long id = 5;
        long hash = 7;
        int dc = 2;
        long size = 40_000_000L;
        String mime;
        final List<Object> attributes = new ArrayList<>();
        /** What Telegram's own isVideoDocument answers. */
        boolean stockVideo;

        @Override public String toString() {
            return attributes + " " + mime + " encrypted=" + encrypted + " id=" + id + " hash=" + hash + " dc=" + dc + " size=" + size;
        }
    }

    /** A file name attribute. */
    static final class Name {
        final String name;
        Name(String name) { this.name = name; }
        @Override public String toString() { return name; }
    }

    static final class Message {
        Doc document;
    }

    /** Telegram's side, with isVideoDocument hooked the way the patch hooks it. */
    static final class FakeTelegram implements VideoFiles.Telegram {
        boolean failStock;
        boolean failReads;
        final List<Integer> answeredInside = new ArrayList<>();

        boolean isVideoDocument(Doc doc) {
            return VideoFiles.plays(doc) != 0 || doc.stockVideo;
        }

        private Doc doc(Object document) {
            if (failReads) throw new IllegalStateException("unreadable");
            return (Doc) document;
        }

        @Override public Object document(Object message) { return ((Message) message).document; }
        @Override public boolean encrypted(Object document) { return doc(document).encrypted; }
        @Override public long id(Object document) { return doc(document).id; }
        @Override public long accessHash(Object document) { return doc(document).hash; }
        @Override public int dc(Object document) { return doc(document).dc; }
        @Override public long size(Object document) { return doc(document).size; }
        @Override public String mime(Object document) { return doc(document).mime; }
        @Override public List<?> attributes(Object document) { return doc(document).attributes; }
        @Override public boolean isName(Object attribute) { return attribute instanceof Name; }
        @Override public String name(Object attribute) { return ((Name) attribute).name; }

        @Override public boolean stockIsVideo(Object document) {
            if (failStock) throw new IllegalStateException("stub");
            Doc doc = (Doc) document;
            // The hooked question asks the extension first, as the patched method does.
            answeredInside.add(VideoFiles.plays(doc));
            return doc.stockVideo;
        }

        @Override public boolean stockIsVideoMessage(Object message) {
            if (failStock) throw new IllegalStateException("stub");
            // Telegram's isVideoMessage asks the hooked isVideoDocument about the message's file.
            Doc doc = ((Message) message).document;
            answeredInside.add(VideoFiles.plays(doc));
            return doc.stockVideo;
        }
    }
}
