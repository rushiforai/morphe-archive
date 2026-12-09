/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.robolectric.Shadows.shadowOf;

import android.content.Context;
import android.os.Looper;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowToast;
import org.telegram.tgnet.RequestDelegate;
import org.telegram.tgnet.TLRPC;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executor;
import java.util.concurrent.TimeUnit;
import java.util.function.ObjIntConsumer;

import app.hushtelegram.extension.shared.SettingsContextRule;
import app.hushtelegram.extension.shared.Utils;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.telegram.settings.Settings;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class ProtectedForwardTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();
    @Rule public final TemporaryFolder folder = new TemporaryFolder();

    private static final long CHANNEL = -1001234L;

    /** A message as the fake Telegram knows it. */
    private static final class Message {
        final int type;
        final boolean restricted;
        final String text;
        File file;
        String documentName;
        boolean document;

        Message(int type, boolean restricted, String text) {
            this.type = type;
            this.restricted = restricted;
            this.text = text;
        }
    }

    /** Telegram's side, recording every send in order. */
    private final class FakeTelegram implements ProtectedForward.Telegram {
        final List<String> sent = new ArrayList<>();
        final Set<Long> secretChats = new HashSet<>();
        final Map<Message, File> afterLoad = new HashMap<>();
        /** How many starts a download takes before its file arrives; one when not listed. */
        final Map<Message, Integer> startsNeeded = new HashMap<>();
        /** How many more looks a running download lasts, its file arriving on the last. */
        final Map<Message, Integer> runningFor = new HashMap<>();
        final Map<Message, Integer> starts = new HashMap<>();
        Message stuck;
        final CountDownLatch release = new CountDownLatch(1);
        final CountDownLatch textSent = new CountDownLatch(1);
        final CountDownLatch videoSent = new CountDownLatch(1);

        @Override public boolean secret(long dialog) { return secretChats.contains(dialog); }

        @Override public boolean restricted(Object message) { return ((Message) message).restricted; }

        @Override public int type(Object message) { return ((Message) message).type; }

        @Override public int account(Object message) { return 1; }

        @Override public String text(Object message) { return ((Message) message).text; }

        @Override public String documentName(Object message) { return ((Message) message).documentName; }

        @Override public File file(Object message) {
            if (message == stuck) {
                try {
                    release.await();
                } catch (InterruptedException stopped) {
                    Thread.currentThread().interrupt();
                }
            }
            return ((Message) message).file;
        }

        @Override public boolean load(Object message) {
            Message m = (Message) message;
            if (!m.document) return false;
            int count = starts.merge(m, 1, Integer::sum);
            if (count >= startsNeeded.getOrDefault(m, 1)) m.file = afterLoad.get(m);
            return true;
        }

        @Override public boolean loading(Object message) {
            Message m = (Message) message;
            int left = runningFor.getOrDefault(m, 0);
            if (left == 0) return false;
            runningFor.put(m, left - 1);
            if (left == 1) m.file = afterLoad.get(m);
            return true;
        }

        @Override public boolean sendText(int account, long dialog, String text) {
            sent.add("text " + account + " " + dialog + " " + text);
            textSent.countDown();
            return true;
        }

        @Override public boolean sendPhoto(int account, long dialog, String path, String caption) {
            sending();
            sent.add("photo " + new File(path).getName() + " " + caption + " " + new File(path).isFile());
            return true;
        }

        @Override public boolean sendVideo(int account, long dialog, String path, String caption) {
            sending();
            sent.add("video " + new File(path).getName() + " " + caption);
            videoSent.countDown();
            return true;
        }

        @Override public boolean sendFile(int account, long dialog, String path, String mime, String caption) {
            sent.add("file " + new File(path).getName() + " " + mime + " " + caption);
            paths.add(path);
            return true;
        }

        final List<String> paths = new ArrayList<>();

        /** Each message's album; none when it isn't listed. */
        final Map<Message, Long> albums = new HashMap<>();
        /** The server's answers to sends by reference, in turn; with none left a send can't go that way. */
        final List<String> answers = new ArrayList<>();
        /** Every send by reference asked for, as the messages it held. */
        final List<List<Object>> byReference = new ArrayList<>();

        @Override public long album(Object message) { return albums.getOrDefault((Message) message, 0L); }

        /** Each message's chat; the channel when it isn't listed. */
        final Map<Message, Long> sources = new HashMap<>();
        /** How many times fresh file references were asked for, and whether they come. */
        int refreshes;
        boolean refreshWorks = true;
        /** How many downloads had started when the first photo, video or file went out. */
        int startedAtFirstSend = -1;

        @Override public long source(Object message) { return sources.getOrDefault((Message) message, CHANNEL); }

        @Override public boolean refresh(int account, List<Object> messages) {
            refreshes++;
            return refreshWorks;
        }

        void sending() {
            if (startedAtFirstSend < 0) startedAtFirstSend = starts.size();
        }

        @Override public String sendByReference(int account, long dialog, List<Object> messages) {
            byReference.add(new ArrayList<>(messages));
            String answer = answers.isEmpty() ? null : answers.remove(0);
            if ("".equals(answer)) {
                List<String> captions = new ArrayList<>();
                for (Object message : messages) captions.add(((Message) message).text);
                sent.add("reference " + String.join(",", captions));
            }
            return answer;
        }
    }

    private FakeTelegram telegram;
    private ProtectedForward.Telegram realTelegram;
    private Executor realWork;
    private long realWait;
    private long realPoll;
    private long realSecond;

    @Before public void setUp() {
        realTelegram = ProtectedForward.telegram;
        realWork = ProtectedForward.work;
        realWait = ProtectedForward.waitMs;
        realPoll = ProtectedForward.pollMs;
        realSecond = ProtectedForward.secondMs;
        telegram = new FakeTelegram();
        ProtectedForward.telegram = telegram;
        ProtectedForward.work = Runnable::run;
        ProtectedForward.pollMs = 0;
        ProtectedForward.secondMs = 0;
        Settings.BYPASS_CHANNEL_RESTRICTIONS.resetToDefault();
        HookStatus.clear();
    }

    @After public void tearDown() {
        telegram.release.countDown();
        ProtectedForward.telegram = realTelegram;
        ProtectedForward.work = realWork;
        ProtectedForward.waitMs = realWait;
        ProtectedForward.pollMs = realPoll;
        ProtectedForward.secondMs = realSecond;
        Settings.BYPASS_CHANNEL_RESTRICTIONS.resetToDefault();
        HookStatus.clear();
        ShadowToast.reset();
    }

    private File file(String name) throws IOException {
        File file = folder.newFile(name);
        try (FileOutputStream out = new FileOutputStream(file)) {
            out.write(new byte[] {1, 2, 3});
        }
        return file;
    }

    @Test public void switchOffLeavesEveryForwardToTelegram() {
        ArrayList<Object> messages = new ArrayList<>(Arrays.asList(new Message(0, true, "hello")));
        assertSame(messages, ProtectedForward.held(messages, CHANNEL));
        assertTrue(telegram.sent.isEmpty());
    }

    @Test public void protectedMessagesGoOutAsNewMessagesInOrderAndTheRestStayTelegrams() throws IOException {
        Settings.BYPASS_CHANNEL_RESTRICTIONS.save(true);
        Message text = new Message(0, true, "first");
        Message photo = new Message(1, true, "a caption");
        photo.file = file("photo.jpg");
        Message open = new Message(0, false, "from an open chat");
        Message poll = new Message(17, true, null);
        Message video = new Message(3, true, null);
        video.file = file("clip.mp4");
        ArrayList<Object> messages = new ArrayList<>(Arrays.asList(text, photo, open, poll, video));

        ArrayList<?> rest = ProtectedForward.held(messages, CHANNEL);

        assertEquals("only what Telegram can still forward is left", Arrays.asList(open, poll), rest);
        assertEquals(Arrays.asList("text 1 " + CHANNEL + " first", "photo photo.jpg a caption true", "video clip.mp4 null"), telegram.sent);
        String report = String.join("\n", HookStatus.report());
        assertTrue(report, report.contains("protected forward sent as new messages 1"));
    }

    @Test public void nothingLeftAnswersNullSoTelegramSendsNothingItself() {
        Settings.BYPASS_CHANNEL_RESTRICTIONS.save(true);
        ArrayList<Object> messages = new ArrayList<>(Arrays.asList(new Message(0, true, "only")));
        assertNull(ProtectedForward.held(messages, CHANNEL));
        assertEquals(1, telegram.sent.size());
    }

    @Test public void unrestrictedForwardsAndSecretChatsAreLeftAlone() {
        Settings.BYPASS_CHANNEL_RESTRICTIONS.save(true);
        ArrayList<Object> open = new ArrayList<>(Arrays.asList(new Message(0, false, "open")));
        assertSame(open, ProtectedForward.held(open, CHANNEL));
        telegram.secretChats.add(42L);
        ArrayList<Object> toSecret = new ArrayList<>(Arrays.asList(new Message(0, true, "protected")));
        assertSame(toSecret, ProtectedForward.held(toSecret, 42L));
        assertTrue(telegram.sent.isEmpty());
    }

    @Test public void aFileNotOnThePhoneIsDownloadedThenSentUnderItsOwnName() throws IOException {
        Settings.BYPASS_CHANNEL_RESTRICTIONS.save(true);
        Message voice = new Message(2, true, null);
        voice.document = true;
        telegram.afterLoad.put(voice, file("123_456.ogg"));
        Message pdf = new Message(9, true, "notes");
        pdf.document = true;
        pdf.documentName = "Report.pdf";
        telegram.afterLoad.put(pdf, file("5_6.pdf"));

        assertNull(ProtectedForward.held(new ArrayList<>(Arrays.asList(voice, pdf)), CHANNEL));

        assertEquals(Arrays.asList("file 123_456.ogg " + MessageMenu.mimeOf("123_456.ogg") + " null",
                "file Report.pdf application/pdf notes"), telegram.sent);
    }

    /**
     * Telegram's file send refuses a path inside the app's private folder ("Unsupported attachment",
     * #94), so the renamed copy has to sit in the cache on shared storage.
     */
    @Test public void aFileGoesOutFromOutsideTheAppsPrivateFolder() throws IOException {
        Settings.BYPASS_CHANNEL_RESTRICTIONS.save(true);
        Message pdf = new Message(9, true, null);
        pdf.documentName = "hush-protected-test.pdf";
        pdf.file = file("2_77.pdf");

        assertNull(ProtectedForward.held(new ArrayList<>(Arrays.asList(pdf)), CHANNEL));

        Context context = Utils.getContext();
        File sent = new File(telegram.paths.get(0)).getCanonicalFile();
        String data = context.getDataDir().getCanonicalPath() + File.separator;
        String shared = context.getExternalCacheDir().getCanonicalPath() + File.separator;
        assertFalse(sent + " is inside " + data, sent.getPath().startsWith(data));
        assertTrue(sent + " is outside " + shared, sent.getPath().startsWith(shared));
        assertEquals("hush-protected-test.pdf", sent.getName());
        assertTrue(sent.isFile());
    }

    @Test public void aPhotoNotOnThePhoneAsksToOpenItFirst() {
        Settings.BYPASS_CHANNEL_RESTRICTIONS.save(true);
        ProtectedForward.waitMs = 0;
        Message photo = new Message(1, true, null);

        assertNull(ProtectedForward.held(new ArrayList<>(Arrays.asList(photo)), CHANNEL));

        shadowOf(Looper.getMainLooper()).idle();
        assertTrue(telegram.sent.isEmpty());
        assertEquals("Open it first to download it", ShadowToast.getTextOfLatestToast());
    }

    /** Telegram drops a download when a video preview lets go of the same file (#84). */
    @Test public void aDownloadThatStoppedIsStartedAgainAndTheVideoStillGoesOut() throws IOException {
        Settings.BYPASS_CHANNEL_RESTRICTIONS.save(true);
        Message video = new Message(3, true, null);
        video.document = true;
        telegram.afterLoad.put(video, file("clip.mp4"));
        telegram.startsNeeded.put(video, 2);

        assertNull(ProtectedForward.held(new ArrayList<>(Arrays.asList(video)), CHANNEL));

        assertEquals(Integer.valueOf(2), telegram.starts.get(video));
        assertEquals(Arrays.asList("video clip.mp4 null"), telegram.sent);
    }

    @Test public void aDownloadStillRunningIsLeftToFinish() throws IOException {
        Settings.BYPASS_CHANNEL_RESTRICTIONS.save(true);
        Message video = new Message(3, true, null);
        video.document = true;
        telegram.afterLoad.put(video, file("clip.mp4"));
        telegram.startsNeeded.put(video, Integer.MAX_VALUE);
        telegram.runningFor.put(video, 40);

        assertNull(ProtectedForward.held(new ArrayList<>(Arrays.asList(video)), CHANNEL));

        assertEquals(Integer.valueOf(1), telegram.starts.get(video));
        assertEquals(Arrays.asList("video clip.mp4 null"), telegram.sent);
    }

    @Test public void aDownloadThatKeepsStoppingGivesUpAndSaysSo() {
        Settings.BYPASS_CHANNEL_RESTRICTIONS.save(true);
        Message video = new Message(3, true, null);
        video.document = true;
        telegram.startsNeeded.put(video, Integer.MAX_VALUE);

        assertNull(ProtectedForward.held(new ArrayList<>(Arrays.asList(video)), CHANNEL));

        shadowOf(Looper.getMainLooper()).idle();
        assertEquals(Integer.valueOf(1 + ProtectedForward.MAX_RESTARTS), telegram.starts.get(video));
        assertTrue(telegram.sent.isEmpty());
        assertEquals("Couldn't download that. Try again.", ShadowToast.getTextOfLatestToast());
    }

    @Test public void aDownloadThatRunsOutOfTimeSaysSo() {
        Settings.BYPASS_CHANNEL_RESTRICTIONS.save(true);
        ProtectedForward.waitMs = 0;
        Message video = new Message(3, true, null);
        video.document = true;

        assertNull(ProtectedForward.held(new ArrayList<>(Arrays.asList(video)), CHANNEL));

        shadowOf(Looper.getMainLooper()).idle();
        assertTrue(telegram.sent.isEmpty());
        assertEquals("Couldn't download that. Try again.", ShadowToast.getTextOfLatestToast());
    }

    @Test public void aForwardThatHasToDownloadSaysSoOnce() throws IOException {
        Settings.BYPASS_CHANNEL_RESTRICTIONS.save(true);
        Message first = new Message(3, true, null);
        first.document = true;
        telegram.afterLoad.put(first, file("first.mp4"));
        Message second = new Message(3, true, null);
        second.document = true;
        telegram.afterLoad.put(second, file("second.mp4"));

        assertNull(ProtectedForward.held(new ArrayList<>(Arrays.asList(first, second)), CHANNEL));

        shadowOf(Looper.getMainLooper()).idle();
        assertEquals(1, ShadowToast.shownToastCount());
        assertEquals("Downloading it first. It'll send when it's done.", ShadowToast.getTextOfLatestToast());
        assertEquals(Arrays.asList("video first.mp4 null", "video second.mp4 null"), telegram.sent);
    }

    /** One forward waiting on a long download used to hold back every forward after it (#84). */
    @Test public void aForwardWaitingOnADownloadDoesNotHoldUpTheNextOne() throws InterruptedException, IOException {
        Settings.BYPASS_CHANNEL_RESTRICTIONS.save(true);
        ProtectedForward.work = realWork;
        Message video = new Message(3, true, null);
        video.file = file("clip.mp4");
        telegram.stuck = video;
        Message text = new Message(0, true, "goes out anyway");

        assertNull(ProtectedForward.held(new ArrayList<>(Arrays.asList(video)), CHANNEL));
        assertNull(ProtectedForward.held(new ArrayList<>(Arrays.asList(text)), CHANNEL));

        assertTrue("the second forward never ran", telegram.textSent.await(10, TimeUnit.SECONDS));
        telegram.release.countDown();
        assertTrue("the first forward never finished", telegram.videoSent.await(10, TimeUnit.SECONDS));
    }

    /**
     * The failure reported in #84: a photo or video not on the phone waited on a download, or never
     * went out. By reference it goes out at once, with nothing downloaded or uploaded.
     */
    @Test public void photosVideosAndFilesGoOutByReferenceWithNothingDownloaded() {
        Settings.BYPASS_CHANNEL_RESTRICTIONS.save(true);
        Message photo = new Message(1, true, "photo");
        Message video = new Message(3, true, "video");
        video.document = true;
        Message file = new Message(9, true, "file");
        file.document = true;
        telegram.answers.addAll(Arrays.asList("", "", ""));

        assertNull(ProtectedForward.held(new ArrayList<>(Arrays.asList(photo, video, file)), CHANNEL));

        shadowOf(Looper.getMainLooper()).idle();
        assertEquals(Arrays.asList("reference photo", "reference video", "reference file"), telegram.sent);
        assertTrue("nothing downloaded", telegram.starts.isEmpty());
        assertEquals(0, ShadowToast.shownToastCount());
        String report = String.join("\n", HookStatus.report());
        assertTrue(report, report.contains("protected media sent by reference 3"));
    }

    @Test public void anAlbumGoesOutAsOneAlbumAndTextAsText() {
        Settings.BYPASS_CHANNEL_RESTRICTIONS.save(true);
        Message first = new Message(1, true, "one");
        Message second = new Message(3, true, "two");
        Message third = new Message(1, true, "three");
        for (Message message : Arrays.asList(first, second, third)) telegram.albums.put(message, 77L);
        Message other = new Message(1, true, "another album");
        telegram.albums.put(other, 78L);
        Message text = new Message(0, true, "after");
        telegram.answers.addAll(Arrays.asList("", ""));

        assertNull(ProtectedForward.held(new ArrayList<>(Arrays.asList(first, second, third, other, text)), CHANNEL));

        assertEquals(Arrays.asList("reference one,two,three", "reference another album", "text 1 " + CHANNEL + " after"), telegram.sent);
        assertEquals(2, telegram.byReference.size());
    }

    @Test public void anAlbumLongerThanTelegramAllowsIsSplit() {
        List<ProtectedForward.Copy> copies = new ArrayList<>();
        for (int i = 0; i < ProtectedForward.ALBUM_MAX + 1; i++) {
            Message photo = new Message(1, true, "p" + i);
            telegram.albums.put(photo, 5L);
            copies.add(new ProtectedForward.Copy(photo, ProtectedForward.Kind.PHOTO));
        }
        List<Integer> sizes = new ArrayList<>();
        for (List<ProtectedForward.Copy> group : ProtectedForward.groups(copies)) sizes.add(group.size());
        assertEquals(Arrays.asList(ProtectedForward.ALBUM_MAX, 1), sizes);
    }

    /** When the server won't take a protected chat's file by reference, it and that chat's other files go the download route. */
    @Test public void aRefusalByReferenceSendsItAndTheRestByDownload() throws IOException {
        Settings.BYPASS_CHANNEL_RESTRICTIONS.save(true);
        Message photo = new Message(1, true, "first");
        photo.file = file("photo.jpg");
        Message video = new Message(3, true, "second");
        video.document = true;
        telegram.afterLoad.put(video, file("clip.mp4"));
        telegram.answers.addAll(Arrays.asList("CHAT_FORWARDS_RESTRICTED", ""));

        assertNull(ProtectedForward.held(new ArrayList<>(Arrays.asList(photo, video)), CHANNEL));

        assertEquals("asked once, then straight to the download", 1, telegram.byReference.size());
        assertEquals(Arrays.asList("photo photo.jpg first true", "video clip.mp4 second"), telegram.sent);
        String report = String.join("\n", HookStatus.report());
        assertTrue(report, report.contains("protected media downloaded, the server answered CHAT_FORWARDS_RESTRICTED 1"));
        assertTrue(report, report.contains("protected media downloaded, its chat refused it earlier 1"));
    }

    /**
     * #84 bulk forwards: an older post's file reference has gone stale on the phone. Fresh ones are
     * fetched and it goes by reference again, with nothing downloaded.
     */
    @Test public void aStaleFileReferenceIsRefreshedAndSentByReferenceAgain() throws IOException {
        Settings.BYPASS_CHANNEL_RESTRICTIONS.save(true);
        Message video = new Message(3, true, "old post");
        video.document = true;
        telegram.afterLoad.put(video, file("clip.mp4"));
        telegram.answers.addAll(Arrays.asList("FILE_REFERENCE_EXPIRED", ""));

        assertNull(ProtectedForward.held(new ArrayList<>(Arrays.asList(video)), CHANNEL));

        assertEquals(1, telegram.refreshes);
        assertEquals(Arrays.asList("reference old post"), telegram.sent);
        assertTrue("nothing downloaded", telegram.starts.isEmpty());
    }

    @Test public void anAlbumWithAStaleReferenceIsRefreshedAndStaysOneAlbum() throws IOException {
        Settings.BYPASS_CHANNEL_RESTRICTIONS.save(true);
        Message first = new Message(1, true, "one");
        first.file = file("one.jpg");
        Message second = new Message(1, true, "two");
        second.file = file("two.jpg");
        telegram.albums.put(first, 9L);
        telegram.albums.put(second, 9L);
        telegram.answers.addAll(Arrays.asList("FILE_REFERENCE_1_EXPIRED", ""));

        assertNull(ProtectedForward.held(new ArrayList<>(Arrays.asList(first, second)), CHANNEL));

        assertEquals(Arrays.asList("reference one,two"), telegram.sent);
    }

    /** A post whose reference can't be refreshed goes the download route alone; the next still goes by reference. */
    @Test public void aReferenceThatCantBeRefreshedDownloadsOnlyThatPost() throws IOException {
        Settings.BYPASS_CHANNEL_RESTRICTIONS.save(true);
        telegram.refreshWorks = false;
        Message first = new Message(1, true, "first");
        first.file = file("first.jpg");
        Message second = new Message(1, true, "second");
        second.file = file("second.jpg");
        telegram.answers.addAll(Arrays.asList("FILE_REFERENCE_EXPIRED", ""));

        assertNull(ProtectedForward.held(new ArrayList<>(Arrays.asList(first, second)), CHANNEL));

        assertEquals(Arrays.asList("photo first.jpg first true", "reference second"), telegram.sent);
    }

    /** One file the server won't take by reference used to send every later post of the forward the download route (#84). */
    @Test public void oneFileTheServerWontTakeLeavesTheRestByReference() throws IOException {
        Settings.BYPASS_CHANNEL_RESTRICTIONS.save(true);
        Message first = new Message(1, true, "first");
        first.file = file("first.jpg");
        Message second = new Message(1, true, "second");
        second.file = file("second.jpg");
        Message third = new Message(1, true, "third");
        third.file = file("third.jpg");
        telegram.answers.addAll(Arrays.asList("MEDIA_EMPTY", "", ""));

        assertNull(ProtectedForward.held(new ArrayList<>(Arrays.asList(first, second, third)), CHANNEL));

        assertEquals(3, telegram.byReference.size());
        assertEquals(Arrays.asList("photo first.jpg first true", "reference second", "reference third"), telegram.sent);
        String report = String.join("\n", HookStatus.report());
        assertTrue(report, report.contains("protected media downloaded, the server answered MEDIA_EMPTY 1"));
    }

    /**
     * Telegram's server keeps a protected chat's files from going out by reference, so after its first
     * refusal that chat's other posts go straight to the download, which starts early for the next
     * few. A post from another chat in the same forward still goes by reference.
     */
    @Test public void aProtectedChatIsAskedOnceAndAnotherChatStillGoesByReference() throws IOException {
        Settings.BYPASS_CHANNEL_RESTRICTIONS.save(true);
        Message first = new Message(3, true, "first");
        first.document = true;
        telegram.afterLoad.put(first, file("first.mp4"));
        Message second = new Message(3, true, "second");
        second.document = true;
        telegram.afterLoad.put(second, file("second.mp4"));
        Message elsewhere = new Message(1, true, "elsewhere");
        elsewhere.file = file("elsewhere.jpg");
        telegram.sources.put(elsewhere, -100777L);
        telegram.answers.addAll(Arrays.asList("CHAT_FORWARDS_RESTRICTED", ""));

        assertNull(ProtectedForward.held(new ArrayList<>(Arrays.asList(first, second, elsewhere)), CHANNEL));

        assertEquals("the protected chat once, the other chat once", 2, telegram.byReference.size());
        assertSame(elsewhere, telegram.byReference.get(1).get(0));
        assertEquals(Arrays.asList("video first.mp4 first", "video second.mp4 second", "reference elsewhere"), telegram.sent);
        assertEquals("the second download had started before the first post went out", 2, telegram.startedAtFirstSend);
    }

    /** A short flood wait used to drop the post with a toast; it's waited out and sent. */
    @Test public void aShortFloodWaitIsWaitedOutThenSent() {
        Settings.BYPASS_CHANNEL_RESTRICTIONS.save(true);
        Message video = new Message(3, true, "video");
        video.document = true;
        telegram.answers.addAll(Arrays.asList("FLOOD_WAIT_1", ""));

        assertNull(ProtectedForward.held(new ArrayList<>(Arrays.asList(video)), CHANNEL));

        shadowOf(Looper.getMainLooper()).idle();
        assertEquals(Arrays.asList("reference video"), telegram.sent);
        assertEquals(0, ShadowToast.shownToastCount());
    }

    /** A long wait ends the forward there, instead of asking again for every post after it. */
    @Test public void aLongWaitEndsTheForwardWithoutAskingAgain() throws IOException {
        Settings.BYPASS_CHANNEL_RESTRICTIONS.save(true);
        Message first = new Message(1, true, "first");
        first.file = file("first.jpg");
        Message second = new Message(1, true, "second");
        second.file = file("second.jpg");
        telegram.answers.add("FLOOD_WAIT_3600");

        assertNull(ProtectedForward.held(new ArrayList<>(Arrays.asList(first, second)), CHANNEL));

        shadowOf(Looper.getMainLooper()).idle();
        assertEquals(1, telegram.byReference.size());
        assertTrue(telegram.sent.isEmpty());
        assertEquals("Couldn't complete that action. Try again.", ShadowToast.getTextOfLatestToast());
    }

    /** A refusal from the chat it goes to comes back the same whichever way it's sent, so nothing goes again. */
    @Test public void aChatThatWontTakeItGetsNothingSentTwice() {
        Settings.BYPASS_CHANNEL_RESTRICTIONS.save(true);
        Message video = new Message(3, true, "video");
        video.document = true;
        telegram.answers.add("CHAT_SEND_VIDEOS_FORBIDDEN");

        assertNull(ProtectedForward.held(new ArrayList<>(Arrays.asList(video)), CHANNEL));

        shadowOf(Looper.getMainLooper()).idle();
        assertTrue(telegram.sent.isEmpty());
        assertTrue("never downloaded", telegram.starts.isEmpty());
        assertEquals("Can't forward there", ShadowToast.getTextOfLatestToast());
    }

    @Test public void sendingTooFastOrNoAnswerSendsNothingAgain() {
        Settings.BYPASS_CHANNEL_RESTRICTIONS.save(true);
        Message video = new Message(3, true, "video");
        video.document = true;
        telegram.answers.add("FLOOD_WAIT_3600");

        assertNull(ProtectedForward.held(new ArrayList<>(Arrays.asList(video)), CHANNEL));

        shadowOf(Looper.getMainLooper()).idle();
        assertEquals("Couldn't complete that action. Try again.", ShadowToast.getTextOfLatestToast());
        ShadowToast.reset();
        // It may still arrive, so it isn't sent a second way.
        telegram.answers.add(ProtectedForward.UNANSWERED);

        assertNull(ProtectedForward.held(new ArrayList<>(Arrays.asList(video)), CHANNEL));

        shadowOf(Looper.getMainLooper()).idle();
        assertEquals(0, ShadowToast.shownToastCount());
        assertTrue(telegram.sent.isEmpty());
        assertTrue("never downloaded", telegram.starts.isEmpty());
    }

    /** Unpatched, on a build the patch found lacking, or without Telegram's connection, the download route takes it all. */
    @Test public void withoutWhatItNeedsNothingGoesByReference() throws InterruptedException {
        assertEquals(0, realTelegram.album(new TLRPC.Message()));
        assertNull(realTelegram.sendByReference(0, CHANNEL, new ArrayList<>(Arrays.asList(new Object()))));
        assertNull(ProtectedForward.Reference.exchange(0, new TLRPC.TL_messages_sendMedia()));
    }

    private static TLRPC.Message photoMessage(long id, String caption) {
        TLRPC.Message owner = new TLRPC.Message();
        owner.media = new TLRPC.TL_messageMediaPhoto();
        TLRPC.TL_photo photo = new TLRPC.TL_photo();
        photo.id = id;
        photo.access_hash = id * 10;
        photo.file_reference = new byte[] {(byte) id};
        owner.media.photo = photo;
        owner.message = caption;
        return owner;
    }

    @Test public void aPhotoGoesAsTheSamePhotoWithItsCaptionAndFormatting() throws ReflectiveOperationException {
        TLRPC.TL_inputPeerChannel peer = new TLRPC.TL_inputPeerChannel();
        TLRPC.Message owner = photoMessage(5, "a caption");
        Object bold = new Object();
        owner.entities.add(bold);
        owner.media.spoiler = true;

        TLRPC.TL_messages_sendMedia request = (TLRPC.TL_messages_sendMedia) ProtectedForward.Reference.request(peer, Arrays.asList(owner));

        assertSame(peer, request.peer);
        TLRPC.TL_inputMediaPhoto media = (TLRPC.TL_inputMediaPhoto) request.media;
        assertTrue(media.id instanceof TLRPC.TL_inputPhoto);
        assertEquals(5, media.id.id);
        assertEquals(50, media.id.access_hash);
        assertArrayEquals(new byte[] {5}, media.id.file_reference);
        assertTrue("a spoiler stays one", media.spoiler);
        assertEquals("a caption", request.message);
        assertEquals(Arrays.asList(bold), request.entities);
        assertNotSame(owner.entities, request.entities);
        assertEquals("the formatting is flagged", 8, request.flags & 8);
        assertNotEquals(0, request.random_id);
    }

    @Test public void aFileGoesAsTheSameDocumentEvenWithoutAFileReference() throws ReflectiveOperationException {
        TLRPC.Message owner = new TLRPC.Message();
        owner.media = new TLRPC.TL_messageMediaDocument();
        TLRPC.TL_document document = new TLRPC.TL_document();
        document.id = 9;
        document.access_hash = 90;
        owner.media.document = document;

        TLRPC.TL_messages_sendMedia request = (TLRPC.TL_messages_sendMedia) ProtectedForward.Reference.request(
                new TLRPC.TL_inputPeerUser(), Arrays.asList(owner));

        TLRPC.TL_inputMediaDocument media = (TLRPC.TL_inputMediaDocument) request.media;
        assertTrue(media.id instanceof TLRPC.TL_inputDocument);
        assertEquals(9, media.id.id);
        assertEquals(90, media.id.access_hash);
        assertArrayEquals("Telegram writes an empty reference rather than none", new byte[0], media.id.file_reference);
        assertFalse(media.spoiler);
        assertEquals("", request.message);
        assertTrue(request.entities.isEmpty());
        assertEquals(0, request.flags);
    }

    @Test public void anAlbumIsOneSendWithEachItemsOwnCaption() throws ReflectiveOperationException {
        TLRPC.Message first = photoMessage(1, "first caption");
        first.entities.add(new Object());
        TLRPC.Message second = photoMessage(2, null);

        TLRPC.TL_messages_sendMultiMedia request = (TLRPC.TL_messages_sendMultiMedia) ProtectedForward.Reference.request(
                new TLRPC.TL_inputPeerChat(), Arrays.asList(first, second));

        assertEquals(2, request.multi_media.size());
        TLRPC.TL_inputSingleMedia one = request.multi_media.get(0);
        TLRPC.TL_inputSingleMedia two = request.multi_media.get(1);
        assertEquals(1, ((TLRPC.TL_inputMediaPhoto) one.media).id.id);
        assertEquals(2, ((TLRPC.TL_inputMediaPhoto) two.media).id.id);
        assertEquals("first caption", one.message);
        assertEquals(1, one.entities.size());
        assertEquals("the formatting is flagged", 1, one.flags & 1);
        assertEquals("", two.message);
        assertEquals(0, two.flags);
        assertNotEquals(0, one.random_id);
        assertNotEquals(one.random_id, two.random_id);
    }

    @Test public void whatTheServerCantFindByReferenceIsLeftToTheDownload() throws ReflectiveOperationException {
        TLRPC.InputPeer peer = new TLRPC.TL_inputPeerUser();
        TLRPC.Message noHash = photoMessage(3, null);
        noHash.media.photo.access_hash = 0;
        TLRPC.Message empty = new TLRPC.Message();
        empty.media = new TLRPC.TL_messageMediaPhoto();
        empty.media.photo = new TLRPC.TL_photoEmpty();
        TLRPC.Message none = new TLRPC.Message();
        for (TLRPC.Message owner : Arrays.asList(noHash, empty, none)) {
            assertNull(ProtectedForward.Reference.request(peer, Arrays.asList(owner)));
        }
        assertNull("one such item keeps the album back", ProtectedForward.Reference.request(peer, Arrays.asList(photoMessage(4, null), none)));
    }

    @Test public void aMessagesChatIsReadAsTelegramsDialogId() {
        TLRPC.Message channelPost = new TLRPC.Message();
        channelPost.peer_id = new TLRPC.TL_peerChannel();
        channelPost.peer_id.channel_id = 1234;
        TLRPC.Message groupPost = new TLRPC.Message();
        groupPost.peer_id = new TLRPC.TL_peerChat();
        groupPost.peer_id.chat_id = 55;
        TLRPC.Message userPost = new TLRPC.Message();
        userPost.peer_id = new TLRPC.TL_peerUser();
        userPost.peer_id.user_id = 77;

        assertEquals(-1234, ProtectedForward.Reference.source(channelPost));
        assertEquals(-55, ProtectedForward.Reference.source(groupPost));
        assertEquals(77, ProtectedForward.Reference.source(userPost));
        assertEquals(0, ProtectedForward.Reference.source(new TLRPC.Message()));
        assertEquals(0, ProtectedForward.Reference.source(null));
    }

    /** Fresh file references are asked for the way Telegram's FileRefController asks: by message id, in the channel when there is one. */
    @Test public void freshReferencesAreAskedForByMessageId() throws ReflectiveOperationException {
        TLRPC.Message first = photoMessage(5, null);
        first.id = 41;
        TLRPC.Message second = photoMessage(6, null);
        second.id = 42;
        TLRPC.TL_inputPeerChannel channel = new TLRPC.TL_inputPeerChannel();
        channel.channel_id = 1234;
        channel.access_hash = 99;

        TLRPC.TL_channels_getMessages inChannel = (TLRPC.TL_channels_getMessages) ProtectedForward.Reference.refreshRequest(channel, Arrays.asList(first, second));
        assertTrue(inChannel.channel instanceof TLRPC.TL_inputChannel);
        assertEquals(1234, inChannel.channel.channel_id);
        assertEquals(99, inChannel.channel.access_hash);
        assertEquals(Arrays.asList(41, 42), inChannel.id);

        TLRPC.TL_messages_getMessages elsewhere = (TLRPC.TL_messages_getMessages) ProtectedForward.Reference.refreshRequest(null, Arrays.asList(first));
        assertEquals(Arrays.asList(41), elsewhere.id);
    }

    @Test public void freshReferencesGoOnTheSameFilesOnly() throws ReflectiveOperationException {
        TLRPC.Message owner = photoMessage(5, null);
        owner.id = 41;
        TLRPC.Message fresh = photoMessage(5, null);
        fresh.id = 41;
        fresh.media.photo.file_reference = new byte[] {9, 9};
        TLRPC.TL_messages_messages response = new TLRPC.TL_messages_messages();
        response.messages = new ArrayList<>(Arrays.asList(fresh));

        assertTrue(ProtectedForward.Reference.applyFresh(Arrays.asList(owner), response));
        assertArrayEquals(new byte[] {9, 9}, owner.media.photo.file_reference);

        TLRPC.Message replaced = photoMessage(5, null);
        replaced.id = 41;
        TLRPC.Message otherFile = photoMessage(6, null);
        otherFile.id = 41;
        response.messages = new ArrayList<>(Arrays.asList(otherFile));
        assertFalse("another file under the same id", ProtectedForward.Reference.applyFresh(Arrays.asList(replaced), response));
        assertArrayEquals(new byte[] {5}, replaced.media.photo.file_reference);

        TLRPC.Message gone = photoMessage(7, null);
        gone.id = 43;
        assertFalse("not sent back", ProtectedForward.Reference.applyFresh(Arrays.asList(gone), response));
        assertFalse(ProtectedForward.Reference.applyFresh(Arrays.asList(gone), null));
    }

    @Test public void theServersErrorsAreReadForTheLogWithoutAnythingElse() {
        assertEquals(1, ProtectedForward.waitSeconds("FLOOD_WAIT_1"));
        assertEquals(3600, ProtectedForward.waitSeconds("FLOOD_PREMIUM_WAIT_3600"));
        assertEquals(20, ProtectedForward.waitSeconds("SLOWMODE_WAIT_20"));
        assertTrue("unreadable waits count as long", ProtectedForward.waitSeconds("FLOOD_WAIT_X") > ProtectedForward.LONGEST_WAIT_S);
        assertEquals(-1, ProtectedForward.waitSeconds("MEDIA_EMPTY"));
        assertTrue(ProtectedForward.staleReference("FILE_REFERENCE_EXPIRED"));
        assertTrue(ProtectedForward.staleReference("FILE_REFERENCE_2_EXPIRED"));
        assertFalse(ProtectedForward.staleReference("CHAT_FORWARDS_RESTRICTED"));
        assertEquals("MEDIA_EMPTY", ProtectedForward.reason("MEDIA_EMPTY: see https://x/1?a=b"));
        assertEquals("UNKNOWN", ProtectedForward.reason("?!"));
        assertEquals("FILE_REFERENCE_N_EXPIRED", ProtectedForward.label("FILE_REFERENCE_12_EXPIRED"));
    }

    @Test public void theServersAnswerIsReadAndItsUpdatesGoToTelegram() throws InterruptedException {
        List<String> shown = new ArrayList<>();
        ObjIntConsumer<Object> realShown = ProtectedForward.Reference.shown;
        long realAnswerMs = ProtectedForward.Reference.answerMs;
        ProtectedForward.Reference.shown = (updates, account) -> shown.add(account + " " + updates.getClass().getSimpleName());
        try {
            ProtectedForward.Reference.Answer sent = new ProtectedForward.Reference.Answer(2);
            ((RequestDelegate) sent.delegate(RequestDelegate.class)).run(new TLRPC.TL_updates(), null);
            assertEquals("", sent.await());
            assertEquals(Arrays.asList("2 TL_updates"), shown);

            ProtectedForward.Reference.Answer refused = new ProtectedForward.Reference.Answer(2);
            ((RequestDelegate) refused.delegate(RequestDelegate.class)).run(null, new TLRPC.TL_error(400, "CHAT_FORWARDS_RESTRICTED"));
            assertEquals("CHAT_FORWARDS_RESTRICTED", refused.await());
            assertEquals("nothing to show for a refusal", 1, shown.size());

            ProtectedForward.Reference.answerMs = 0;
            assertEquals(ProtectedForward.UNANSWERED, new ProtectedForward.Reference.Answer(2).await());
        } finally {
            ProtectedForward.Reference.shown = realShown;
            ProtectedForward.Reference.answerMs = realAnswerMs;
        }
    }

    @Test public void theStockAnswerModeGivesTelegramsOwnAnswerOnlyWhileOn() {
        Settings.BYPASS_CHANNEL_RESTRICTIONS.save(true);
        assertEquals(0, ChannelRestrictions.noForwards(1));
        ChannelRestrictions.stockAnswers(true);
        try {
            assertEquals(1, ChannelRestrictions.noForwards(1));
            assertEquals(1, ChannelRestrictions.isChatNoForwards(1));
        } finally {
            ChannelRestrictions.stockAnswers(false);
        }
        assertEquals(0, ChannelRestrictions.isChatNoForwards(1));
    }
}
