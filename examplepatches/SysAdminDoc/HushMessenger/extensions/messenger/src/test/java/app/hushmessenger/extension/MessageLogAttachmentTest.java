package app.hushmessenger.extension;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.res.AssetFileDescriptor;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.os.ParcelFileDescriptor;
import com.facebook.messaging.model.attachment.Attachment;
import com.facebook.messaging.model.attachment.AttachmentImageMap;
import com.facebook.messaging.model.attachment.AudioData;
import com.facebook.messaging.model.attachment.ImageData;
import com.facebook.messaging.model.attachment.ImageUrl;
import com.facebook.messaging.model.attachment.VideoData;
import com.facebook.messaging.model.messages.Message;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;

/** Keeping a message's own media: finding its address, fetching it, and pointing the entry at the file. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = {28, 36})
public class MessageLogAttachmentTest {
    private static final String ADDRESS = "https://cdn.example.com/audio.mp4?oe=6A1B2C3D";
    private static final String SMALL = "https://cdn.example.com/photo-s.jpg?oe=6A1B2C3D";
    private static final String BIG = "https://cdn.example.com/photo-l.jpg?oe=6A1B2C3D";
    /** A video's own address and the thumbnail Messenger sends beside it, which look alike on the message. */
    private static final String MOVIE = "https://cdn.example.com/video.mp4?oe=6A1B2C3D";
    private static final String THUMB = "https://cdn.example.com/video-thumb.jpg?oe=6A1B2C3D";
    private static final String THREAD = "thread-7";
    private static final String ID = "mid.100";
    /** Stands in for the fetch, so no test reaches a network. */
    private static final byte[] CLIP = "ftypM4A clip bytes".getBytes(StandardCharsets.UTF_8);

    /** The message, preview and file tokens in an encrypted chat's in-app address, the order Messenger writes them in. */
    private static final String PK = "4096";
    private static final String PREVIEW_TOKEN = "preview-token";
    private static final String FILE_TOKEN = "file-token";
    private static final String QUERY = "content_type=1&is_decouple_tam=true";
    private static final byte[] PREVIEW_JPEG = bytesOf(0xFF, 0xD8, 0xFF, 0xE0, 'p', 'r', 'e', 'v');
    private static final byte[] FULL_JPEG = bytesOf(0xFF, 0xD8, 0xFF, 0xE1, 'f', 'u', 'l', 'l', 's', 'i', 'z', 'e');

    private java.util.function.Function<String, byte[]> download;
    private java.util.function.ToLongFunction<String> measure;
    private java.util.function.Function<String, byte[]> openInApp;
    private java.util.function.LongConsumer retryLater;
    private Runnable drainSoon;
    private java.util.concurrent.Executor fetchOn;
    private java.util.concurrent.Executor lookUpOn;
    private java.util.function.ObjLongConsumer<Runnable> tryAgainAfter;
    private java.util.function.ObjLongConsumer<Runnable> lookUpAfter;
    /** The tries set up for later, in order, with how long each waits. */
    private final List<Runnable> tries = new java.util.ArrayList<>();
    private final List<Long> waits = new java.util.ArrayList<>();
    private final List<String> asked = new java.util.ArrayList<>();
    private final List<String> measured = new java.util.ArrayList<>();

    @Before public void reset() {
        Settings.initialize(RuntimeEnvironment.getApplication());
        Settings.preferences.edit().clear().commit();
        Settings.activeAt.clear();
        CrashGuard.resetForTests();
        CrashGuard.onProcessStart(RuntimeEnvironment.getApplication());
        retryLater = MessageLog.retryLater;
        MessageLog.retryLater = delay -> { };
        drainSoon = MessageLog.drainSoon;
        MessageLog.drainSoon = () -> { };
        MessageLog.retry();
        MessageLog.forgetCaptures();
        MessageLogAttachment.forgetHeld();
        Settings.hookErrors.clear();
        MessageLog.vault = new MessageLogTest.SoftwareVault();
        logFile().delete();
        MessageLogMedia.deleteAll(Settings.appContext);
        download = MessageLogAttachment.download;
        measure = MessageLogAttachment.measure;
        openInApp = MessageLogAttachment.openInApp;
        fetchOn = MessageLogAttachment.fetchOn;
        lookUpOn = MessageLogAttachment.lookUpOn;
        tryAgainAfter = MessageLogAttachment.tryAgainAfter;
        lookUpAfter = MessageLogAttachment.lookUpAfter;
        tries.clear();
        waits.clear();
        MessageLogAttachment.tryAgainAfter = (task, delayMs) -> {
            tries.add(task);
            waits.add(delayMs);
        };
        TamServer.files.clear();
        TamServer.opened.clear();
        Robolectric.setupContentProvider(TamServer.class, Settings.appContext.getPackageName() + ".tam-attachment");
        asked.clear();
        measured.clear();
        MessageLogAttachment.download = address -> {
            asked.add(address);
            return CLIP;
        };
        // What the server says about a video and its thumbnail, which is how the two are told apart.
        MessageLogAttachment.measure = address -> {
            measured.add(address);
            return MOVIE.equals(address) ? 2_000_000 : THUMB.equals(address) ? 40_000 : -1;
        };
        Settings.preferences.edit().putBoolean(MessageLog.KEY, true).putBoolean(MessageLog.KEEP_VOICE, true)
            .putBoolean(MessageLog.KEEP_PHOTOS, true).putBoolean(MessageLog.KEEP_VIDEOS, true).commit();
    }

    @After public void tidy() {
        MessageLogAttachment.download = download;
        MessageLogAttachment.measure = measure;
        MessageLogAttachment.openInApp = openInApp;
        MessageLogAttachment.fetchOn = fetchOn;
        MessageLogAttachment.lookUpOn = lookUpOn;
        MessageLogAttachment.tryAgainAfter = tryAgainAfter;
        MessageLogAttachment.lookUpAfter = lookUpAfter;
        TamServer.files.clear();
        TamServer.opened.clear();
        MessageLogAttachment.forgetHeld();
        MessageLog.retryLater = retryLater;
        MessageLog.drainSoon = drainSoon;
        logFile().delete();
        MessageLogMedia.deleteAll(Settings.appContext);
        MessageLog.vault = null;
    }

    private File logFile() {
        return new File(Settings.appContext.getFilesDir(), MessageLog.FILE);
    }

    private static Message voiceMessage() {
        return Message.with(Attachment.audio(new AudioData(Uri.parse(ADDRESS))));
    }

    private static Message photoMessage() {
        return Message.with(Attachment.image(ImageData.of(
            AttachmentImageMap.of(new ImageUrl(240, 180, SMALL)),
            AttachmentImageMap.of(new ImageUrl(1440, 1920, BIG), new ImageUrl(480, 640, SMALL)))));
    }

    private static Message videoMessage() {
        return Message.with(Attachment.video(new VideoData(Uri.parse(MOVIE), Uri.parse(THUMB))));
    }

    private static MessageLogAttachment.Found audio() {
        return new MessageLogAttachment.Found(ADDRESS, MessageLogAttachment.AUDIO);
    }

    private static MessageLogAttachment.Found photo() {
        return new MessageLogAttachment.Found(BIG, MessageLogAttachment.PHOTO);
    }

    private static MessageLogAttachment.Found video() {
        return new MessageLogAttachment.Found(new String[] {MOVIE, THUMB}, MessageLogAttachment.VIDEO);
    }

    private static String nameOf(String kind) {
        return MessageLogAttachment.name(THREAD, ID, kind);
    }

    @Test public void theAddressIsFoundThroughTheAttachmentsOwnTypes() {
        MessageLogAttachment.Found found = MessageLogAttachment.found(voiceMessage());
        assertEquals(ADDRESS, found.address());
        assertEquals(MessageLogAttachment.AUDIO, found.kind);
    }

    /** Messenger offers the same photo at several sizes, and only the biggest is worth keeping. */
    @Test public void aPhotosBiggestAddressIsTheOneFound() {
        MessageLogAttachment.Found found = MessageLogAttachment.found(photoMessage());
        assertEquals(BIG, found.address());
        assertEquals(MessageLogAttachment.PHOTO, found.kind);
    }

    /** A photo with no size against any address still gets kept, from the first address that's the message's own. */
    @Test public void aPhotoWithNoSizesStillHasAnAddress() {
        Message message = Message.with(Attachment.image(ImageData.of(null,
            AttachmentImageMap.of(new ImageUrl(0, 0, BIG)))));
        assertEquals(BIG, MessageLogAttachment.found(message).address());
    }

    /**
     * A video arrives with its own address and its thumbnail's, both the same type and neither marked, so both are
     * carried off Messenger's thread and nothing is asked over the network while the message is being logged.
     */
    @Test public void bothOfAVideosAddressesAreCarried() {
        MessageLogAttachment.Found found = MessageLogAttachment.found(videoMessage());
        assertEquals(MessageLogAttachment.VIDEO, found.kind);
        assertArrayEquals(new String[] {MOVIE, THUMB}, found.addresses);
        assertEquals(List.of(), measured);
        assertEquals(List.of(), asked);
    }

    @Test public void anotherKindOfAttachmentHasNoAddressToFind() {
        assertNull(MessageLogAttachment.found(Message.with(Attachment.video(new VideoData(null)))));
        assertNull(MessageLogAttachment.found(Message.with()));
        assertNull(MessageLogAttachment.found(Message.with(Attachment.audio(new AudioData(null)))));
        assertNull(MessageLogAttachment.found(Message.with(Attachment.image(ImageData.of(null, null)))));
        assertNull(MessageLogAttachment.found(new Object()));
        assertNull(MessageLogAttachment.found(null));
    }

    /** Only the signed address the message came with. A file already on the phone is Messenger's to hand out, not ours. */
    @Test public void anAddressThatIsntTheMessagesOwnIsLeftAlone() {
        for (String address : new String[] {"file:///data/data/com.facebook.orca/clip.mp4", "content://media/external/audio/1",
            "http://cdn.example.com/audio.mp4", "content://com.example.other.tam-attachment/4096/a/b",
            "msys://com.example.other.tam-attachment/4096/a/b", "msys://ae-media/4096/a/b"}) {
            assertNull(address, MessageLogAttachment.found(Message.with(Attachment.audio(new AudioData(Uri.parse(address))))));
            assertNull(address, MessageLogAttachment.found(Message.with(Attachment.image(ImageData.of(null,
                AttachmentImageMap.of(new ImageUrl(1440, 1920, address)))))));
        }
    }

    @Test public void nothingIsReadWithTheSwitchesOff() {
        Settings.preferences.edit().putBoolean(MessageLog.KEEP_VOICE, false).commit();
        assertNull(MessageLogAttachment.found(voiceMessage()));
        assertEquals(BIG, MessageLogAttachment.found(photoMessage()).address());
        Settings.preferences.edit().putBoolean(MessageLog.KEEP_VIDEOS, false).commit();
        assertNull(MessageLogAttachment.found(videoMessage()));
        Settings.preferences.edit().putBoolean(MessageLog.KEEP_PHOTOS, false).commit();
        assertNull(MessageLogAttachment.found(photoMessage()));
        Settings.preferences.edit().putBoolean(MessageLog.KEEP_VOICE, true).putBoolean(MessageLog.KEY, false).commit();
        assertNull(MessageLogAttachment.found(voiceMessage()));
        Settings.preferences.edit().putBoolean(MessageLog.KEY, true).putBoolean("paused", true).commit();
        assertNull(MessageLogAttachment.found(voiceMessage()));
    }

    /** The hook hands the message over before its text, and what it found waits there for the log's own call. */
    @Test public void theHookHandsTheAddressOverWithTheMessage() {
        Settings.incomingMessageMedia(voiceMessage());
        assertEquals(ADDRESS, Settings.takeIncomingMessageMedia().address());
        assertNull(Settings.takeIncomingMessageMedia());
        Settings.incomingMessageMedia(voiceMessage());
        Settings.incomingMessageMedia(Message.with());
        assertNull("a message with no media clears what the one before it left", Settings.takeIncomingMessageMedia());
    }

    /** The message stored, then its clip fetched and sealed where the log's screen plays it from. */
    @Test public void aClipIsKeptWithItsMessage() throws Exception {
        MessageLog.storeNow(null, THREAD, ID);
        assertEquals(nameOf(MessageLogAttachment.AUDIO), MessageLogAttachment.keepNow(THREAD, ID, audio()));
        assertEquals(List.of(ADDRESS), asked);
        List<MessageLog.Entry> entries = MessageLog.entries();
        assertEquals(1, entries.size());
        MessageLog.Entry kept = entries.get(0);
        assertTrue(kept.attachment);
        assertEquals(MessageLogAttachment.AUDIO, kept.mediaType);
        assertEquals(nameOf(MessageLogAttachment.AUDIO), kept.media);
        assertArrayEquals(CLIP, MessageLogMedia.open(Settings.appContext, kept.media));
        assertTrue(Settings.hookErrors.isEmpty());
    }

    /** A photo takes the name the notification's own preview would have, so the entry only ever has one picture. */
    @Test public void aPhotoIsKeptUnderThePicturesOwnName() throws Exception {
        MessageLog.storeNow(null, THREAD, ID);
        assertEquals(MessageLog.digest(THREAD + '\u0000' + ID), nameOf(MessageLogAttachment.PHOTO));
        assertEquals(nameOf(MessageLogAttachment.PHOTO), MessageLogAttachment.keepNow(THREAD, ID, photo()));
        assertEquals(List.of(BIG), asked);
        MessageLog.Entry kept = MessageLog.entries().get(0);
        assertEquals("", kept.mediaType);
        assertEquals(nameOf(MessageLogAttachment.PHOTO), kept.media);
        assertArrayEquals(CLIP, MessageLogMedia.open(Settings.appContext, kept.media));
    }

    /** The video, not the thumbnail beside it: the server says how big each is, and a thumbnail is a fraction of its video. */
    @Test public void theBiggerOfAVideosAddressesIsTheOneKept() throws Exception {
        MessageLog.storeNow(null, THREAD, ID);
        assertEquals(nameOf(MessageLogAttachment.VIDEO), MessageLogAttachment.keepNow(THREAD, ID, video()));
        assertEquals(List.of(MOVIE, THUMB), measured);
        assertEquals(List.of(MOVIE), asked);
        MessageLog.Entry kept = MessageLog.entries().get(0);
        assertEquals(MessageLogAttachment.VIDEO, kept.mediaType);
        assertEquals(nameOf(MessageLogAttachment.VIDEO), kept.media);
        assertArrayEquals(CLIP, MessageLogMedia.open(Settings.appContext, kept.media));
        assertNotEquals(nameOf(MessageLogAttachment.PHOTO), kept.media);
        assertTrue(Settings.hookErrors.isEmpty());
    }

    /** Some servers won't answer how big a file is, and then the only way left to tell the two apart is to fetch both. */
    @Test public void bothAreFetchedWhenNothingSaysHowBigTheyAre() throws Exception {
        byte[] movie = new byte[4096];
        MessageLogAttachment.measure = address -> {
            measured.add(address);
            return -1;
        };
        MessageLogAttachment.download = address -> {
            asked.add(address);
            return MOVIE.equals(address) ? movie : CLIP;
        };
        MessageLog.storeNow(null, THREAD, ID);
        assertEquals(nameOf(MessageLogAttachment.VIDEO), MessageLogAttachment.keepNow(THREAD, ID, video()));
        assertEquals(List.of(MOVIE, THUMB), asked);
        assertArrayEquals(movie, MessageLogMedia.open(Settings.appContext, MessageLog.entries().get(0).media));
    }

    /** A video is the largest thing the log keeps, and one past that size leaves its message logged without it. */
    @Test public void aVideoPastItsSizeIsntKept() {
        MessageLogAttachment.download = address -> new byte[MessageLogAttachment.MAX_VIDEO_BYTES + 1];
        MessageLog.storeNow(null, THREAD, ID);
        assertEquals("", MessageLogAttachment.keepNow(THREAD, ID, video()));
        assertTrue(MessageLog.entries().get(0).media.isEmpty());
        assertEquals(MessageLogAttachment.MAX_VIDEO_BYTES, MessageLogMedia.MAX_ANY_BYTES);
        assertTrue(MessageLogAttachment.MAX_VIDEO_BYTES > MessageLogAttachment.MAX_PHOTO_BYTES);
    }

    /** The clip can land while the message is still waiting to be written, and then the one write carries both. */
    @Test public void aClipThatArrivesBeforeTheWriteGoesInWithIt() throws Exception {
        MessageLog.queue(null, THREAD, ID);
        assertEquals(nameOf(MessageLogAttachment.AUDIO), MessageLogAttachment.keepNow(THREAD, ID, audio()));
        MessageLog.drain();
        List<MessageLog.Entry> entries = MessageLog.entries();
        assertEquals(1, entries.size());
        assertEquals(MessageLogAttachment.AUDIO, entries.get(0).mediaType);
        assertArrayEquals(CLIP, MessageLogMedia.open(Settings.appContext, entries.get(0).media));
    }

    /** Messenger builds one message's notification twice, and the second fetch is the one that isn't needed. */
    @Test public void theSameClipIsFetchedOnce() {
        MessageLog.storeNow(null, THREAD, ID);
        assertEquals(nameOf(MessageLogAttachment.AUDIO), MessageLogAttachment.keepNow(THREAD, ID, audio()));
        assertEquals(nameOf(MessageLogAttachment.AUDIO), MessageLogAttachment.keepNow(THREAD, ID, audio()));
        assertEquals(List.of(ADDRESS), asked);
    }

    @Test public void aMessageStaysLoggedWhenItsMediaCantBeFetched() {
        MessageLogAttachment.download = address -> {
            asked.add(address);
            return null;
        };
        MessageLog.storeNow(null, THREAD, ID);
        assertEquals("", MessageLogAttachment.keepNow(THREAD, ID, audio()));
        List<MessageLog.Entry> entries = MessageLog.entries();
        assertEquals(1, entries.size());
        assertTrue(entries.get(0).media.isEmpty());
        assertEquals("", entries.get(0).mediaType);
        assertFalse(new File(Settings.appContext.getFilesDir(), MessageLogMedia.DIR).isDirectory());
    }

    /** A file past the kind's own size isn't kept, so one huge photo can't push the rest of the log out. */
    @Test public void mediaPastItsSizeIsntKept() {
        MessageLogAttachment.download = address -> new byte[MessageLogAttachment.MAX_AUDIO_BYTES + 1];
        MessageLog.storeNow(null, THREAD, ID);
        assertEquals("", MessageLogAttachment.keepNow(THREAD, ID, audio()));
        assertTrue(MessageLog.entries().get(0).media.isEmpty());
        assertTrue(MessageLogAttachment.MAX_PHOTO_BYTES > MessageLogAttachment.MAX_AUDIO_BYTES);
    }

    /** A picture off the notification is what the log already had for this message, so it keeps it. */
    @Test public void aPictureAlreadyKeptIsntReplaced() throws Exception {
        MessageLog.storeNow(null, THREAD, ID);
        String picture = MessageLog.digest(THREAD + '\u0000' + ID);
        File dir = new File(Settings.appContext.getFilesDir(), MessageLogMedia.DIR);
        dir.mkdirs();
        MessageLog.sealInto(dir, picture, "a picture".getBytes(StandardCharsets.UTF_8));
        assertTrue(MessageLog.attachNow(THREAD, ID, picture, ""));
        assertFalse(MessageLog.attachNow(THREAD, ID, nameOf(MessageLogAttachment.AUDIO), MessageLogAttachment.AUDIO));
        List<MessageLog.Entry> entries = MessageLog.entries();
        assertEquals(picture, entries.get(0).media);
        assertEquals("", entries.get(0).mediaType);
    }

    /** A clip whose message isn't in the log has nothing to belong to. */
    @Test public void aClipWithNoMessageIsntKept() {
        assertFalse(MessageLog.attachNow(THREAD, ID, nameOf(MessageLogAttachment.AUDIO), MessageLogAttachment.AUDIO));
    }

    /**
     * #338: a clip that finishes downloading after its message left the log (a Clear, or the switch turned off before the
     * write) is deleted at once. No write may ever come to drop it, so it used to stay in Messenger's files for good.
     */
    @Test public void aClipWhoseMessageLeftTheLogIsntLeftBehind() {
        String clip = nameOf(MessageLogAttachment.AUDIO);
        assertEquals(clip, MessageLogAttachment.keepNow(THREAD, ID, audio()));
        assertEquals(List.of(ADDRESS), asked);
        assertFalse(MessageLogMedia.file(Settings.appContext, clip).exists());
        assertFalse(new File(Settings.appContext.getFilesDir(), MessageLogMedia.DIR).isDirectory());
        assertFalse(logFile().exists());
    }

    /** A message that's still in the log but already has its picture keeps that picture when a clip for it is refused. */
    @Test public void aRefusedClipLeavesTheMessagesOwnPicture() throws Exception {
        MessageLog.storeNow(null, THREAD, ID);
        String picture = MessageLog.digest(THREAD + (char) 0 + ID);
        File dir = new File(Settings.appContext.getFilesDir(), MessageLogMedia.DIR);
        dir.mkdirs();
        MessageLog.sealInto(dir, picture, "a picture".getBytes(StandardCharsets.UTF_8));
        assertTrue(MessageLog.attachNow(THREAD, ID, picture, ""));
        assertEquals(nameOf(MessageLogAttachment.AUDIO), MessageLogAttachment.keepNow(THREAD, ID, audio()));
        assertTrue(MessageLogMedia.file(Settings.appContext, picture).isFile());
        assertEquals(picture, MessageLog.entries().get(0).media);
    }

    /** The kind is a column of its own, and a log written before it still reads the way it did. */
    @Test public void theKindSurvivesAWriteAndAnOlderLogStillReads() throws Exception {
        MessageLog.write(Settings.appContext, List.of(
            new MessageLog.Entry(1_700_000_000_000L, THREAD, "", "Ana", "", ID, false, true, "a".repeat(64), MessageLogAttachment.AUDIO),
            new MessageLog.Entry(1_700_000_001_000L, THREAD, "", "Ana", "", "mid.101", false, true, "b".repeat(64)),
            new MessageLog.Entry(1_700_000_002_000L, THREAD, "", "Ana", "", "mid.102", false, true, "c".repeat(64), MessageLogAttachment.VIDEO)));
        List<MessageLog.Entry> back = MessageLog.read(logFile());
        assertEquals(3, back.size());
        assertEquals(MessageLogAttachment.AUDIO, back.get(0).mediaType);
        assertEquals("a".repeat(64), back.get(0).media);
        assertEquals("", back.get(1).mediaType);
        assertEquals("b".repeat(64), back.get(1).media);
        assertEquals(MessageLogAttachment.VIDEO, back.get(2).mediaType);
        assertEquals("c".repeat(64), back.get(2).media);
    }

    /** A kind the log doesn't know reads as a picture, which is what every entry before this was. */
    @Test public void anUnknownKindReadsAsAPicture() throws Exception {
        MessageLog.sealInto(Settings.appContext.getFilesDir(), MessageLog.FILE,
            ("1700000000000\t" + THREAD + "\t\tAna\t\t" + ID + "\t\t" + "a".repeat(64) + "\tsomething\n").getBytes(StandardCharsets.UTF_8));
        List<MessageLog.Entry> back = MessageLog.read(logFile());
        assertEquals(1, back.size());
        assertEquals("", back.get(0).mediaType);
    }

    /** An unsend marks the clip's message like any other, and the clip stays with it. */
    @Test public void anUnsentVoiceMessageKeepsItsClip() {
        MessageLog.storeNow(null, THREAD, ID);
        assertEquals(nameOf(MessageLogAttachment.AUDIO), MessageLogAttachment.keepNow(THREAD, ID, audio()));
        assertTrue(MessageLog.markNow(ID, THREAD, ""));
        MessageLog.Entry marked = MessageLog.entries().get(0);
        assertTrue(marked.unsent);
        assertEquals(MessageLogAttachment.AUDIO, marked.mediaType);
        assertEquals(nameOf(MessageLogAttachment.AUDIO), marked.media);
    }

    /** Clear takes the files with the messages, and Undo puts both back. */
    @Test public void clearAndUndoTakeTheClipAlong() throws Exception {
        MessageLog.storeNow(null, THREAD, ID);
        assertEquals(nameOf(MessageLogAttachment.AUDIO), MessageLogAttachment.keepNow(THREAD, ID, audio()));
        MessageLog.Cleared cleared = MessageLog.clearForUndo();
        assertTrue(cleared.cleared);
        assertTrue(MessageLog.entries().isEmpty());
        assertTrue(MessageLog.restore(cleared));
        MessageLog.Entry back = MessageLog.entries().get(0);
        assertEquals(MessageLogAttachment.AUDIO, back.mediaType);
        assertArrayEquals(CLIP, MessageLogMedia.open(Settings.appContext, back.media));
    }

    private static byte[] bytesOf(int... values) {
        byte[] bytes = new byte[values.length];
        for (int i = 0; i < values.length; i++) bytes[i] = (byte) values[i];
        return bytes;
    }

    /** An MP4's opening box, then one track handler of [handler]'s kind, with its tag eight bytes before the kind. */
    private static byte[] mp4(String... handlers) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        appendTo(out, bytesOf(0, 0, 0, 16, 'f', 't', 'y', 'p', 'i', 's', 'o', 'm', 0, 0, 2, 0));
        for (String handler : handlers) {
            appendTo(out, bytesOf(0, 0, 0, 33, 'h', 'd', 'l', 'r', 0, 0, 0, 0, 0, 0, 0, 0));
            appendTo(out, handler.getBytes(StandardCharsets.US_ASCII));
            appendTo(out, new byte[13]);
        }
        return out.toByteArray();
    }

    private static void appendTo(ByteArrayOutputStream out, byte[] bytes) {
        out.write(bytes, 0, bytes.length);
    }

    /** Where Messenger puts an encrypted chat's picture: inside the app, the message's token, the preview's, the file's. */
    private static String inAppAddress() {
        return "content://" + Settings.appContext.getPackageName() + ".tam-attachment/" + PK + "/" + PREVIEW_TOKEN + "/"
            + FILE_TOKEN + "?" + QUERY;
    }

    /** The same address the way Messenger writes it on accounts moved to its newer media store (#239). */
    private static String msysAddress() {
        return inAppAddress().replace("content://", "msys://");
    }

    /** The same address with the file's own token alone, which is the one asked first. */
    private static String fileItselfAddress() {
        return "content://" + Settings.appContext.getPackageName() + ".tam-attachment/" + PK + "/" + FILE_TOKEN + "?" + QUERY;
    }

    /** An encrypted chat's photo or video as its notification has it: the in-app address at every size, with no sizes. */
    private static Message encryptedMessage() {
        return Message.with(Attachment.image(encryptedPicture()));
    }

    /** The picture Messenger builds for an encrypted chat's push, the in-app address at every size. */
    private static ImageData encryptedPicture() {
        String address = inAppAddress();
        return ImageData.of(AttachmentImageMap.of(new ImageUrl(0, 0, address)),
            AttachmentImageMap.of(new ImageUrl(0, 0, address), new ImageUrl(0, 0, address)));
    }

    /**
     * A clip through the encrypted chat translator the way the patched one runs it: its attachment noted, the picture
     * question answered, and the picture built for it handed back. Returns what the translator stores.
     */
    private static Object throughTheTranslator(Attachment pushed, int stockAnswer, ImageData built) {
        Settings.encryptedMediaAttachment(pushed);
        int answer = Settings.encryptedMediaAddress(stockAnswer);
        return answer == 0 ? "skipped" : Settings.encryptedMediaImage(built);
    }

    /**
     * An encrypted chat's video push gets no in-app address of its own (#239): the translator builds one only for a
     * picture. The clip is answered as one, its picture goes back as nothing so the attachment stays as Messenger made
     * it, and the address waits for the message, whose copy of the attachment says the same words.
     */
    @Test public void anEncryptedChatsVideoClipGetsThePicturesAddress() throws Exception {
        Attachment pushed = Attachment.pushed(ID, "video/mp4");
        Settings.encryptedMediaAttachment(pushed);
        assertEquals(-1, Settings.encryptedMediaAddress(0));
        assertNull(Settings.encryptedMediaImage(encryptedPicture()));
        assertNull(MessageLogAttachment.found(Message.with(Attachment.pushed("mid.other", "video/mp4"))));
        MessageLogAttachment.Found found = MessageLogAttachment.found(Message.with(Attachment.pushed(ID, "video/mp4")));
        assertNotNull(found);
        assertNull(found.kind);
        assertArrayEquals(new String[] {fileItselfAddress(), inAppAddress()}, found.addresses);
        byte[] movie = mp4("soun", "vide");
        TamServer.files.put(FILE_TOKEN, movie);
        MessageLog.storeNow(null, THREAD, ID);
        assertEquals(nameOf(MessageLogAttachment.VIDEO), MessageLogAttachment.keepNow(THREAD, ID, found));
        MessageLog.Entry kept = MessageLog.entries().get(0);
        assertEquals(MessageLogAttachment.VIDEO, kept.mediaType);
        assertArrayEquals(movie, MessageLogMedia.open(Settings.appContext, kept.media));
        assertTrue(Settings.hookErrors.isEmpty());
    }

    /** A voice clip takes the same road and is kept as voice, on the voice switch. */
    @Test public void anEncryptedChatsVoiceClipIsKeptAsVoice() throws Exception {
        assertNull(throughTheTranslator(Attachment.pushed(ID, "audio/mpeg"), 0, encryptedPicture()));
        MessageLogAttachment.Found found = MessageLogAttachment.found(Message.with(Attachment.pushed(ID, "audio/mpeg")));
        assertNotNull(found);
        TamServer.files.put(FILE_TOKEN, mp4("soun"));
        MessageLog.storeNow(null, THREAD, ID);
        assertEquals(nameOf(MessageLogAttachment.AUDIO), MessageLogAttachment.keepNow(THREAD, ID, found));
        assertEquals(MessageLogAttachment.AUDIO, MessageLog.entries().get(0).mediaType);
        assertTrue(Settings.hookErrors.isEmpty());
    }

    /**
     * #70: an encrypted chat's push comes through Messenger's translator, which gives one message both the notification's
     * words ("Sent a photo") as its text and the in-app picture as its attachment (591's 9wz.A01 on 348119500, the same
     * on every profile). The file read from it is that message's own, so the entry takes the photo at full size and keeps
     * its words. It used to keep the words alone, since only an entry with no words could take a file.
     */
    @Test public void anEncryptedPushPhotoWithTheNotificationsWordsIsKept() throws Exception {
        MessageLogAttachment.fetchOn = Runnable::run;
        TamServer.files.put(PREVIEW_TOKEN, PREVIEW_JPEG);
        TamServer.files.put(FILE_TOKEN, FULL_JPEG);
        Settings.incomingMessageId(ID);
        Settings.incomingMessageMedia(encryptedMessage());
        Settings.recordReceivedMessage("Sent a photo", THREAD);
        MessageLog.drain();
        MessageLog.Entry kept = MessageLog.entries().get(0);
        assertTrue(kept.attachment);
        assertEquals("Sent a photo", kept.text);
        assertEquals("", kept.mediaType);
        assertArrayEquals(FULL_JPEG, MessageLogMedia.open(Settings.appContext, kept.media));
        assertEquals(List.of(fileItselfAddress()), TamServer.opened);
        assertTrue(Settings.hookErrors.isEmpty());
    }

    /**
     * #70: the push's file usually isn't on the phone yet when its message is logged and lands a few seconds later, after
     * the message's words are already written. A later try still turns the saved entry into the photo.
     */
    @Test public void anEncryptedPushPhotoThatLandsLaterStillTakesItsWrittenEntry() throws Exception {
        MessageLogAttachment.fetchOn = Runnable::run;
        Settings.incomingMessageId(ID);
        Settings.incomingMessageMedia(encryptedMessage());
        Settings.recordReceivedMessage("Sent a photo", THREAD);
        MessageLog.drain();
        assertEquals("", MessageLog.entries().get(0).media);
        assertEquals(1, tries.size());
        TamServer.files.put(PREVIEW_TOKEN, PREVIEW_JPEG);
        TamServer.files.put(FILE_TOKEN, FULL_JPEG);
        tries.remove(0).run();
        MessageLog.Entry kept = MessageLog.entries().get(0);
        assertTrue(kept.attachment);
        assertEquals("Sent a photo", kept.text);
        assertArrayEquals(FULL_JPEG, MessageLogMedia.open(Settings.appContext, kept.media));
        assertTrue(Settings.hookErrors.isEmpty());
    }

    /** A clip the translator held an address for goes the same way: its message has the words, and takes the clip. */
    @Test public void anEncryptedPushVoiceClipWithTheNotificationsWordsIsKept() throws Exception {
        MessageLogAttachment.fetchOn = Runnable::run;
        assertNull(throughTheTranslator(Attachment.pushed(ID, "audio/mpeg"), 0, encryptedPicture()));
        TamServer.files.put(FILE_TOKEN, mp4("soun"));
        Settings.incomingMessageId(ID);
        Settings.incomingMessageMedia(Message.with(Attachment.pushed(ID, "audio/mpeg")));
        Settings.recordReceivedMessage("Sent a voice message", THREAD);
        MessageLog.drain();
        MessageLog.Entry kept = MessageLog.entries().get(0);
        assertTrue(kept.attachment);
        assertEquals("Sent a voice message", kept.text);
        assertEquals(MessageLogAttachment.AUDIO, kept.mediaType);
        assertTrue(Settings.hookErrors.isEmpty());
    }

    /** A picture, and anything that isn't a clip, gets Messenger's own answer and keeps the picture it built. */
    @Test public void anEncryptedChatsPictureIsLeftAsMessengerBuiltIt() {
        ImageData built = encryptedPicture();
        Settings.encryptedMediaAttachment(Attachment.pushed(ID, "image/jpeg"));
        assertEquals(1, Settings.encryptedMediaAddress(1));
        assertSame(built, Settings.encryptedMediaImage(built));
        assertEquals("skipped", throughTheTranslator(Attachment.pushed(ID, "application/octet-stream"), 0, built));
        assertEquals("skipped", throughTheTranslator(Attachment.pushed(ID, null), 0, built));
        assertEquals("skipped", throughTheTranslator(null, 0, built));
        assertNull(MessageLogAttachment.found(Message.with(Attachment.pushed(ID, "image/jpeg"))));
        assertTrue(Settings.hookErrors.isEmpty());
    }

    /** Each clip waits on its own switch, and with the log off nothing in the translator changes. */
    @Test public void anEncryptedClipWaitsOnItsOwnSwitch() {
        ImageData built = encryptedPicture();
        Settings.preferences.edit().putBoolean(MessageLog.KEEP_VIDEOS, false).commit();
        assertEquals("skipped", throughTheTranslator(Attachment.pushed(ID, "video/mp4"), 0, built));
        assertSame(built, Settings.encryptedMediaImage(built));
        assertNull(throughTheTranslator(Attachment.pushed(ID, "audio/mpeg"), 0, built));
        Settings.preferences.edit().putBoolean(MessageLog.KEY, false).commit();
        assertEquals("skipped", throughTheTranslator(Attachment.pushed("mid.101", "audio/mpeg"), 0, built));
        assertTrue(Settings.hookErrors.isEmpty());
    }

    /**
     * A clip whose push lacked what the address needs never reaches the picture: the patched translator skips the block.
     * The next attachment's note forgets it, so a later picture keeps the one Messenger built.
     */
    @Test public void aClipWhoseBlockWasSkippedIsForgottenAtTheNextAttachment() {
        Settings.encryptedMediaAttachment(Attachment.pushed(ID, "video/mp4"));
        assertEquals(-1, Settings.encryptedMediaAddress(0));
        ImageData built = encryptedPicture();
        Settings.encryptedMediaAttachment(Attachment.pushed("mid.101", "image/jpeg"));
        assertEquals(1, Settings.encryptedMediaAddress(1));
        assertSame(built, Settings.encryptedMediaImage(built));
        assertNull(MessageLogAttachment.found(Message.with(Attachment.pushed(ID, "video/mp4"))));
        assertTrue(Settings.hookErrors.isEmpty());
    }

    /** Held addresses are capped, the oldest let go first, so clips whose message never logs don't pile up. */
    @Test public void heldClipAddressesAreCapped() {
        for (int i = 0; i <= MessageLogAttachment.MAX_HELD; i++) {
            assertNull(throughTheTranslator(Attachment.pushed("mid." + i, "video/mp4"), 0, encryptedPicture()));
        }
        assertNull(MessageLogAttachment.found(Message.with(Attachment.pushed("mid.0", "video/mp4"))));
        assertNotNull(MessageLogAttachment.found(Message.with(Attachment.pushed("mid.1", "video/mp4"))));
        assertNotNull(MessageLogAttachment.found(Message.with(Attachment.pushed("mid." + MessageLogAttachment.MAX_HELD,
            "video/mp4"))));
    }

    /**
     * An encrypted chat's picture has no server address, only one inside the app, and it's carried with no kind, since
     * only the file says whether it's the photo or a video behind its preview. Nothing is read on Messenger's thread.
     */
    @Test public void anEncryptedChatsPictureIsFoundAtItsInAppAddress() {
        MessageLogAttachment.Found found = MessageLogAttachment.found(encryptedMessage());
        assertNotNull(found);
        assertNull(found.kind);
        assertArrayEquals(new String[] {fileItselfAddress(), inAppAddress()}, found.addresses);
        assertEquals(List.of(), TamServer.opened);
    }

    /** The file itself, not the preview Messenger's address names first, read through Messenger's own server. */
    @Test public void anEncryptedChatsPhotoIsKeptAtFullSize() throws Exception {
        TamServer.files.put(PREVIEW_TOKEN, PREVIEW_JPEG);
        TamServer.files.put(FILE_TOKEN, FULL_JPEG);
        MessageLog.storeNow(null, THREAD, ID);
        assertEquals(nameOf(MessageLogAttachment.PHOTO),
            MessageLogAttachment.keepNow(THREAD, ID, MessageLogAttachment.found(encryptedMessage())));
        assertEquals(List.of(fileItselfAddress()), TamServer.opened);
        MessageLog.Entry kept = MessageLog.entries().get(0);
        assertEquals("", kept.mediaType);
        assertArrayEquals(FULL_JPEG, MessageLogMedia.open(Settings.appContext, kept.media));
        assertEquals(List.of(), asked);
        assertTrue(Settings.hookErrors.isEmpty());
    }

    /**
     * #239: on accounts Messenger has moved to its newer media store, the same picture's address starts msys:// rather
     * than content://, and nothing on the phone opens that. It's read at the content:// address with the same server and
     * tokens, the file itself first, and kept at full size.
     */
    @Test public void anEncryptedChatsPhotoAtItsMsysAddressIsKept() throws Exception {
        TamServer.files.put(PREVIEW_TOKEN, PREVIEW_JPEG);
        TamServer.files.put(FILE_TOKEN, FULL_JPEG);
        ImageData picture = ImageData.of(AttachmentImageMap.of(new ImageUrl(0, 0, msysAddress())),
            AttachmentImageMap.of(new ImageUrl(0, 0, msysAddress())));
        MessageLogAttachment.Found found = MessageLogAttachment.found(Message.with(Attachment.image(picture)));
        assertNotNull(found);
        assertArrayEquals(new String[] {fileItselfAddress(), inAppAddress()}, found.addresses);
        MessageLog.storeNow(null, THREAD, ID);
        assertEquals(nameOf(MessageLogAttachment.PHOTO), MessageLogAttachment.keepNow(THREAD, ID, found));
        assertEquals(List.of(fileItselfAddress()), TamServer.opened);
        assertArrayEquals(FULL_JPEG, MessageLogMedia.open(Settings.appContext, MessageLog.entries().get(0).media));
        assertTrue(Settings.hookErrors.isEmpty());
    }

    /**
     * #239: an encrypted chat's notification comes before Messenger has the file on the phone, so its server can't find
     * it yet. The read is asked again a few seconds later, and the file that's there by then is kept in the entry.
     */
    @Test public void anEncryptedChatsPhotoThatIsntDownloadedYetIsKeptOnALaterTry() throws Exception {
        MessageLog.storeNow(null, THREAD, ID);
        MessageLogAttachment.Found found = MessageLogAttachment.found(encryptedMessage());
        assertEquals("", MessageLogAttachment.keepNow(THREAD, ID, found));
        assertEquals("", MessageLog.entries().get(0).media);
        assertEquals(1, tries.size());
        assertEquals(Long.valueOf(MessageLogAttachment.TRY_AGAIN_MS[0]), waits.get(0));

        // Still not there on the second try, so a third is set up a little later.
        tries.remove(0).run();
        assertEquals(1, tries.size());
        assertEquals(Long.valueOf(MessageLogAttachment.TRY_AGAIN_MS[1]), waits.get(1));
        assertEquals("", MessageLog.entries().get(0).media);

        TamServer.files.put(PREVIEW_TOKEN, PREVIEW_JPEG);
        TamServer.files.put(FILE_TOKEN, FULL_JPEG);
        tries.remove(0).run();
        assertEquals(List.of(), tries);
        assertArrayEquals(FULL_JPEG, MessageLogMedia.open(Settings.appContext, MessageLog.entries().get(0).media));
        assertTrue(Settings.hookErrors.isEmpty());
    }

    /** Media that never turns up stops being asked for once the tries run out, and its entry keeps the words. */
    @Test public void anEncryptedChatsMediaThatNeverTurnsUpStopsBeingAskedFor() throws Exception {
        MessageLog.storeNow(null, THREAD, ID);
        MessageLogAttachment.Found found = MessageLogAttachment.found(encryptedMessage());
        assertEquals("", MessageLogAttachment.keepNow(THREAD, ID, found));
        int ran = 0;
        while (!tries.isEmpty() && ran < 50) {
            tries.remove(0).run();
            ran++;
        }
        assertEquals(MessageLogAttachment.TRY_AGAIN_MS.length, ran);
        assertEquals(List.of(), tries);
        assertEquals("", MessageLog.entries().get(0).media);
        assertTrue(Settings.hookErrors.isEmpty());

        // A later copy of the same message can start asking again, since nothing is waiting for it now.
        assertEquals("", MessageLogAttachment.keepNow(THREAD, ID, found));
        assertEquals(1, tries.size());
    }

    /**
     * #239: a photo or video message nothing can be kept from gets a log line saying what its attachments carry, in
     * words with no address or message text in them.
     */
    @Test public void aMessagesAttachmentsAreDescribedWithoutTheirAddresses() {
        assertEquals("1 attachment(s), the first with picture at an in-app address, video no, voice no, clip held no",
            MessageLogAttachment.shapeOf(encryptedMessage()));
        ImageData msys = ImageData.of(AttachmentImageMap.of(new ImageUrl(0, 0, msysAddress())),
            AttachmentImageMap.of(new ImageUrl(0, 0, msysAddress())));
        assertEquals("1 attachment(s), the first with picture at an msys in-app address, video no, voice no, clip held no",
            MessageLogAttachment.shapeOf(Message.with(Attachment.image(msys))));
        ImageData web = ImageData.of(AttachmentImageMap.of(new ImageUrl(0, 0, "https://example.com/p.jpg?secret=1")),
            AttachmentImageMap.of(new ImageUrl(0, 0, "https://example.com/p.jpg?secret=1")));
        String said = MessageLogAttachment.shapeOf(Message.with(Attachment.image(web), Attachment.pushed("7", "image/jpeg")));
        assertEquals("2 attachment(s), the first with picture at a web address, video no, voice no, clip held no", said);
        assertFalse(said.contains("example") || said.contains("secret"));
        assertEquals(MessageLogAttachment.NO_ATTACHMENT, MessageLogAttachment.shapeOf(Message.with()));
        assertEquals("at a mxc address", MessageLogAttachment.addressKind("mxc://server/id"));
        assertEquals("at an address of no known kind", MessageLogAttachment.addressKind("/sdcard/DCIM/a.jpg"));
        assertEquals("with no address", MessageLogAttachment.addressKind(null));
        assertEquals("19 digits", MessageLogAttachment.wordShape("7532816687293407348"));
        assertEquals("a mid. id", MessageLogAttachment.wordShape("mid.$abc"));
        assertEquals("10 characters", MessageLogAttachment.wordShape("image/jpeg"));
        assertEquals("nothing", MessageLogAttachment.wordShape(null));
    }

    /** The push and the sync copy of one message both miss the file, and one wait covers the two. */
    @Test public void bothCopiesOfAnEncryptedMessageWaitOnce() throws Exception {
        MessageLog.storeNow(null, THREAD, ID);
        MessageLogAttachment.Found found = MessageLogAttachment.found(encryptedMessage());
        assertEquals("", MessageLogAttachment.keepNow(THREAD, ID, found));
        assertEquals("", MessageLogAttachment.keepNow(THREAD, ID, MessageLogAttachment.found(encryptedMessage())));
        assertEquals(1, tries.size());

        TamServer.files.put(FILE_TOKEN, FULL_JPEG);
        tries.remove(0).run();
        assertEquals(List.of(), tries);
        assertArrayEquals(FULL_JPEG, MessageLogMedia.open(Settings.appContext, MessageLog.entries().get(0).media));
    }

    /** A video arrives behind its preview picture's address, and the file read says it's a video, so it plays as one. */
    @Test public void anEncryptedChatsVideoIsKeptAsAVideo() throws Exception {
        byte[] movie = mp4("soun", "vide");
        TamServer.files.put(PREVIEW_TOKEN, PREVIEW_JPEG);
        TamServer.files.put(FILE_TOKEN, movie);
        MessageLog.storeNow(null, THREAD, ID);
        assertEquals(nameOf(MessageLogAttachment.VIDEO),
            MessageLogAttachment.keepNow(THREAD, ID, MessageLogAttachment.found(encryptedMessage())));
        MessageLog.Entry kept = MessageLog.entries().get(0);
        assertEquals(MessageLogAttachment.VIDEO, kept.mediaType);
        assertArrayEquals(movie, MessageLogMedia.open(Settings.appContext, kept.media));
    }

    /** When the file itself can't be had, the address as it came still answers with the preview, and that's kept. */
    @Test public void thePreviewIsKeptWhenTheFileItselfCantBeHad() throws Exception {
        TamServer.files.put(PREVIEW_TOKEN, PREVIEW_JPEG);
        MessageLog.storeNow(null, THREAD, ID);
        assertEquals(nameOf(MessageLogAttachment.PHOTO),
            MessageLogAttachment.keepNow(THREAD, ID, MessageLogAttachment.found(encryptedMessage())));
        assertEquals(List.of(fileItselfAddress(), inAppAddress()), TamServer.opened);
        assertArrayEquals(PREVIEW_JPEG, MessageLogMedia.open(Settings.appContext, MessageLog.entries().get(0).media));
    }

    /**
     * #307: an encrypted chat's photo usually isn't on the phone yet when its message is logged, only its preview is. The
     * preview stands in, and the file itself alone is asked for again, so the entry ends up with the photo at full size.
     */
    @Test public void anEncryptedChatsPreviewGivesWayToTheFileItselfOnALaterTry() throws Exception {
        TamServer.files.put(PREVIEW_TOKEN, PREVIEW_JPEG);
        MessageLog.storeNow(null, THREAD, ID);
        assertEquals(nameOf(MessageLogAttachment.PHOTO),
            MessageLogAttachment.keepNow(THREAD, ID, MessageLogAttachment.found(encryptedMessage())));
        assertArrayEquals(PREVIEW_JPEG, MessageLogMedia.open(Settings.appContext, MessageLog.entries().get(0).media));
        assertEquals(1, tries.size());

        // Still only the preview: the preview isn't read again, only the file itself is asked for.
        TamServer.opened.clear();
        tries.remove(0).run();
        assertEquals(List.of(fileItselfAddress()), TamServer.opened);
        assertEquals(1, tries.size());

        TamServer.files.put(FILE_TOKEN, FULL_JPEG);
        tries.remove(0).run();
        assertEquals(List.of(), tries);
        MessageLog.Entry kept = MessageLog.entries().get(0);
        assertEquals(nameOf(MessageLogAttachment.PHOTO), kept.media);
        assertEquals("", kept.mediaType);
        assertArrayEquals(FULL_JPEG, MessageLogMedia.open(Settings.appContext, kept.media));
        assertTrue(Settings.hookErrors.isEmpty());
    }

    /** A file itself that never turns up leaves the preview in the entry once the tries run out. */
    @Test public void aPreviewWhoseFileNeverTurnsUpStaysInTheEntry() throws Exception {
        TamServer.files.put(PREVIEW_TOKEN, PREVIEW_JPEG);
        MessageLog.storeNow(null, THREAD, ID);
        MessageLogAttachment.keepNow(THREAD, ID, MessageLogAttachment.found(encryptedMessage()));
        int ran = 0;
        while (!tries.isEmpty() && ran < 50) {
            tries.remove(0).run();
            ran++;
        }
        assertEquals(MessageLogAttachment.TRY_AGAIN_MS.length, ran);
        assertArrayEquals(PREVIEW_JPEG, MessageLogMedia.open(Settings.appContext, MessageLog.entries().get(0).media));
        assertTrue(Settings.hookErrors.isEmpty());
    }

    /** A video behind the preview takes the entry over from it when it lands, and the preview's file goes. */
    @Test public void anEncryptedChatsVideoTakesThePlaceOfItsPreview() throws Exception {
        TamServer.files.put(PREVIEW_TOKEN, PREVIEW_JPEG);
        MessageLog.storeNow(null, THREAD, ID);
        MessageLogAttachment.keepNow(THREAD, ID, MessageLogAttachment.found(encryptedMessage()));
        byte[] movie = mp4("soun", "vide");
        TamServer.files.put(FILE_TOKEN, movie);
        tries.remove(0).run();
        MessageLog.Entry kept = MessageLog.entries().get(0);
        assertEquals(MessageLogAttachment.VIDEO, kept.mediaType);
        assertEquals(nameOf(MessageLogAttachment.VIDEO), kept.media);
        assertArrayEquals(movie, MessageLogMedia.open(Settings.appContext, kept.media));
        assertFalse(MessageLogMedia.file(Settings.appContext, nameOf(MessageLogAttachment.PHOTO)).exists());
        assertTrue(Settings.hookErrors.isEmpty());
    }

    /** With only Keep video on, a video's preview isn't kept, and the video itself is still asked for. */
    @Test public void aVideosPreviewWithPhotosOffStillWaitsForTheVideo() throws Exception {
        Settings.preferences.edit().putBoolean(MessageLog.KEEP_PHOTOS, false).commit();
        TamServer.files.put(PREVIEW_TOKEN, PREVIEW_JPEG);
        MessageLog.storeNow(null, THREAD, ID);
        assertEquals("", MessageLogAttachment.keepNow(THREAD, ID, MessageLogAttachment.found(encryptedMessage())));
        assertEquals("", MessageLog.entries().get(0).media);
        assertEquals(1, tries.size());
        byte[] movie = mp4("soun", "vide");
        TamServer.files.put(FILE_TOKEN, movie);
        tries.remove(0).run();
        assertArrayEquals(movie, MessageLogMedia.open(Settings.appContext, MessageLog.entries().get(0).media));
    }

    /** Seals [bytes] under the photo's name and points the entry at it, the way the notification's preview is kept. */
    private String notificationPreview(String bytes) throws Exception {
        String picture = nameOf(MessageLogAttachment.PHOTO);
        File dir = new File(Settings.appContext.getFilesDir(), MessageLogMedia.DIR);
        dir.mkdirs();
        MessageLog.sealInto(dir, picture, bytes.getBytes(StandardCharsets.UTF_8));
        assertTrue(MessageLog.attachNow(THREAD, ID, picture, ""));
        return picture;
    }

    /**
     * #307: the log's write keeps the notification's preview under the photo's name, often before the download is done.
     * The photo at full size replaces it, and a second copy of the message still isn't fetched twice.
     */
    @Test public void aNotificationsPreviewGivesWayToThePhotoAtFullSize() throws Exception {
        MessageLog.storeNow(null, THREAD, ID);
        String picture = notificationPreview("a preview");
        assertEquals(picture, MessageLogAttachment.keepNow(THREAD, ID, photo()));
        assertEquals(List.of(BIG), asked);
        assertEquals(picture, MessageLog.entries().get(0).media);
        assertArrayEquals(CLIP, MessageLogMedia.open(Settings.appContext, picture));
        assertEquals(picture, MessageLogAttachment.keepNow(THREAD, ID, photo()));
        assertEquals(List.of(BIG), asked);
    }

    /** #307 in an encrypted chat: the file itself read from inside the app replaces the notification's preview too. */
    @Test public void anEncryptedChatsFileItselfReplacesTheNotificationsPreview() throws Exception {
        TamServer.files.put(PREVIEW_TOKEN, PREVIEW_JPEG);
        TamServer.files.put(FILE_TOKEN, FULL_JPEG);
        MessageLog.storeNow(null, THREAD, ID);
        String picture = notificationPreview("a preview");
        assertEquals(picture, MessageLogAttachment.keepNow(THREAD, ID, MessageLogAttachment.found(encryptedMessage())));
        assertArrayEquals(FULL_JPEG, MessageLogMedia.open(Settings.appContext, MessageLog.entries().get(0).media));
        assertEquals(List.of(), tries);
    }

    /** With Keep video on, a video takes its entry over from the notification's preview picture. */
    @Test public void aVideoTakesThePlaceOfItsNotificationsPreview() throws Exception {
        MessageLog.storeNow(null, THREAD, ID);
        String picture = notificationPreview("a preview");
        assertEquals(nameOf(MessageLogAttachment.VIDEO), MessageLogAttachment.keepNow(THREAD, ID, video()));
        MessageLog.Entry kept = MessageLog.entries().get(0);
        assertEquals(MessageLogAttachment.VIDEO, kept.mediaType);
        assertEquals(nameOf(MessageLogAttachment.VIDEO), kept.media);
        assertFalse(MessageLogMedia.file(Settings.appContext, picture).exists());
    }

    /** A video in an encrypted chat is kept on the video switch alone, and a photo there waits on the photo switch. */
    @Test public void anEncryptedChatsMediaWaitsOnItsOwnSwitch() throws Exception {
        Settings.preferences.edit().putBoolean(MessageLog.KEEP_PHOTOS, false).commit();
        TamServer.files.put(FILE_TOKEN, FULL_JPEG);
        MessageLog.storeNow(null, THREAD, ID);
        MessageLogAttachment.Found found = MessageLogAttachment.found(encryptedMessage());
        assertNotNull(found);
        assertEquals("", MessageLogAttachment.keepNow(THREAD, ID, found));
        TamServer.files.put(FILE_TOKEN, mp4("vide"));
        assertEquals(nameOf(MessageLogAttachment.VIDEO), MessageLogAttachment.keepNow(THREAD, ID, found));
        Settings.preferences.edit().putBoolean(MessageLog.KEEP_VIDEOS, false).commit();
        assertNull(MessageLogAttachment.found(encryptedMessage()));
    }

    /** Pictures, videos and voice by their opening bytes, and anything else not kept at all. */
    @Test public void theFileSaysWhatItIs() {
        assertEquals(MessageLogAttachment.PHOTO, MessageLogAttachment.kindOf(FULL_JPEG));
        assertEquals(MessageLogAttachment.PHOTO, MessageLogAttachment.kindOf(bytesOf(0x89, 'P', 'N', 'G', 0x0D, 0x0A)));
        assertEquals(MessageLogAttachment.PHOTO, MessageLogAttachment.kindOf(bytesOf('G', 'I', 'F', '8', '9', 'a')));
        assertEquals(MessageLogAttachment.PHOTO,
            MessageLogAttachment.kindOf(bytesOf('R', 'I', 'F', 'F', 0, 0, 0, 0, 'W', 'E', 'B', 'P')));
        assertEquals(MessageLogAttachment.PHOTO,
            MessageLogAttachment.kindOf(bytesOf(0, 0, 0, 24, 'f', 't', 'y', 'p', 'h', 'e', 'i', 'c')));
        assertEquals(MessageLogAttachment.VIDEO, MessageLogAttachment.kindOf(mp4("vide", "soun")));
        assertEquals(MessageLogAttachment.VIDEO, MessageLogAttachment.kindOf(mp4()));
        assertEquals(MessageLogAttachment.AUDIO, MessageLogAttachment.kindOf(mp4("soun")));
        assertEquals(MessageLogAttachment.VIDEO, MessageLogAttachment.kindOf(bytesOf(0x1A, 0x45, 0xDF, 0xA3, 0x9F)));
        assertEquals(MessageLogAttachment.AUDIO, MessageLogAttachment.kindOf(bytesOf('O', 'g', 'g', 'S', 0)));
        assertNull(MessageLogAttachment.kindOf("just some text".getBytes(StandardCharsets.UTF_8)));
        assertNull(MessageLogAttachment.kindOf(new byte[0]));
    }

    /** A row the way Messenger's attachment lookup hands one over: the message's id, the pk and both tokens, and a time. */
    static final class LookupRow {
        final String messageId;
        final Long time = 1_700_000_000_000L;
        final String pk = PK;
        final String preview = PREVIEW_TOKEN;
        final String file = FILE_TOKEN;

        LookupRow(String messageId) {
            this.messageId = messageId;
        }
    }

    /** The address Messenger's lookup builds from a row: the same in-app address its translator builds for a picture. */
    private static Uri lookedUpAddress() {
        return Uri.parse(inAppAddress());
    }

    /**
     * #239 and #70: most accounts get an encrypted chat's notification through Messenger's open sync, whose message holds
     * its words alone ("Sent a photo") and nothing to fetch. Messenger looks the message's media up right after, and the
     * address it builds from that row is kept for the entry the row names, which becomes the photo it was, at full size.
     * A row naming another message changes nothing.
     */
    @Test public void anEncryptedPhotoLookedUpAfterItsMessageIsKeptWithIt() throws Exception {
        MessageLogAttachment.fetchOn = Runnable::run;
        TamServer.files.put(PREVIEW_TOKEN, PREVIEW_JPEG);
        TamServer.files.put(FILE_TOKEN, FULL_JPEG);
        Settings.incomingMessageId(ID);
        Settings.recordReceivedMessage("Sent a photo", THREAD);
        MessageLog.drain();
        assertTrue(MessageLog.entries().get(0).media.isEmpty());
        Settings.encryptedMediaLookedUp(new LookupRow("mid.other"), lookedUpAddress());
        assertEquals(List.of(), TamServer.opened);
        Settings.encryptedMediaLookedUp(new LookupRow(ID), lookedUpAddress());
        List<MessageLog.Entry> entries = MessageLog.entries();
        assertEquals(1, entries.size());
        MessageLog.Entry kept = entries.get(0);
        assertTrue(kept.attachment);
        assertEquals("Sent a photo", kept.text);
        assertEquals("", kept.mediaType);
        assertEquals(nameOf(MessageLogAttachment.PHOTO), kept.media);
        assertArrayEquals(FULL_JPEG, MessageLogMedia.open(Settings.appContext, kept.media));
        assertEquals(List.of(fileItselfAddress()), TamServer.opened);
        assertEquals(List.of(), asked);
        assertTrue(Settings.hookErrors.isEmpty());
    }

    /** The lookup's address on an account moved to Messenger's newer media store starts msys://, and is kept all the same. */
    @Test public void anEncryptedVideoLookedUpAtItsMsysAddressIsKept() throws Exception {
        MessageLogAttachment.fetchOn = Runnable::run;
        byte[] movie = mp4("soun", "vide");
        TamServer.files.put(PREVIEW_TOKEN, PREVIEW_JPEG);
        TamServer.files.put(FILE_TOKEN, movie);
        Settings.incomingMessageId(ID);
        Settings.recordReceivedMessage("Sent a video", THREAD);
        MessageLog.drain();
        Settings.encryptedMediaLookedUp(new LookupRow(ID), Uri.parse(msysAddress()));
        MessageLog.Entry kept = MessageLog.entries().get(0);
        assertTrue(kept.attachment);
        assertEquals(MessageLogAttachment.VIDEO, kept.mediaType);
        assertArrayEquals(movie, MessageLogMedia.open(Settings.appContext, kept.media));
        assertEquals(List.of(fileItselfAddress()), TamServer.opened);
        assertTrue(Settings.hookErrors.isEmpty());
    }

    /** The lookup can finish before the message is logged, and then its address waits for it. A video plays as one. */
    @Test public void anEncryptedVideoLookedUpBeforeItsMessageWaitsForIt() throws Exception {
        MessageLogAttachment.fetchOn = Runnable::run;
        byte[] movie = mp4("soun", "vide");
        TamServer.files.put(PREVIEW_TOKEN, PREVIEW_JPEG);
        TamServer.files.put(FILE_TOKEN, movie);
        Settings.encryptedMediaLookedUp(new LookupRow(ID), lookedUpAddress());
        assertEquals(List.of(), TamServer.opened);
        Settings.incomingMessageId(ID);
        Settings.recordReceivedMessage("Sent a video", THREAD);
        MessageLog.drain();
        MessageLog.Entry kept = MessageLog.entries().get(0);
        assertTrue(kept.attachment);
        assertEquals("Sent a video", kept.text);
        assertEquals(MessageLogAttachment.VIDEO, kept.mediaType);
        assertArrayEquals(movie, MessageLogMedia.open(Settings.appContext, kept.media));
        // Taken once: the same message logged again finds nothing waiting.
        assertNull(MessageLogAttachment.takeLookedUp(ID));
        assertTrue(Settings.hookErrors.isEmpty());
    }

    /**
     * A looked-up file's kind is only known once it's read, so with Keep voice messages the only switch on, an encrypted
     * chat's voice clip is still read from its looked-up address and kept as voice.
     */
    @Test public void anEncryptedVoiceClipLookedUpIsKeptWithOnlyVoiceOn() throws Exception {
        Settings.preferences.edit().putBoolean(MessageLog.KEEP_PHOTOS, false).putBoolean(MessageLog.KEEP_VIDEOS, false).commit();
        MessageLogAttachment.fetchOn = Runnable::run;
        byte[] voice = mp4("soun");
        TamServer.files.put(FILE_TOKEN, voice);
        Settings.incomingMessageId(ID);
        Settings.recordReceivedMessage("Sent an audio message", THREAD);
        MessageLog.drain();
        Settings.encryptedMediaLookedUp(new LookupRow(ID), lookedUpAddress());
        MessageLog.Entry kept = MessageLog.entries().get(0);
        assertTrue(kept.attachment);
        assertEquals(MessageLogAttachment.AUDIO, kept.mediaType);
        assertArrayEquals(voice, MessageLogMedia.open(Settings.appContext, kept.media));
        assertTrue(Settings.hookErrors.isEmpty());
    }

    /** Messenger's notification translator, cut down: the account it translates for, in the field 591 keeps it in. */
    static final class Translator {
        final com.facebook.auth.usersession.FbUserSession A01;

        Translator(com.facebook.auth.usersession.FbUserSession session) {
            A01 = session;
        }
    }

    /** An encrypted chat's notification, cut down to what 591's MsysNotification prints. */
    static final class Notification {
        final String attachment;

        Notification(String attachment) {
            this.attachment = attachment;
        }

        @Override public String toString() {
            return "MsysNotification(messageTimeStampMs=1700000000000, consistentThreadFbid=42, , messagePk=123456, "
                + "senderId=7, attachment=" + attachment + ", viewerLastSentTsMs=0)";
        }
    }

    /**
     * #239: an encrypted voice clip's notification comes with no attachment on it, so the log asks Messenger's prefetcher
     * for that message's attachments with the translator's account, once per message. A notification that brought its
     * attachment, or one while voice messages aren't kept, asks for nothing.
     */
    @Test public void anEncryptedNotificationWithNoAttachmentAsksForTheMessagesFiles() {
        java.util.function.BiPredicate<Object, String> stock = MessageLogAttachment.askForAttachments;
        List<Object[]> asks = new java.util.ArrayList<>();
        MessageLogAttachment.askForAttachments = (session, key) -> asks.add(new Object[] {session, key});
        try {
            com.facebook.auth.usersession.FbUserSession account = new com.facebook.auth.usersession.FbUserSession("7");
            Translator translator = new Translator(account);
            Settings.encryptedNotification(translator, null, new Notification("MsysAttachment(fbid=9)"));
            assertTrue(asks.isEmpty());
            Settings.preferences.edit().putBoolean(MessageLog.KEEP_VOICE, false).commit();
            Settings.encryptedNotification(translator, null, new Notification("null"));
            assertTrue(asks.isEmpty());
            Settings.preferences.edit().putBoolean(MessageLog.KEEP_VOICE, true).commit();
            Settings.encryptedNotification(translator, null, new Notification("null"));
            Settings.encryptedNotification(translator, null, new Notification("null"));
            assertEquals(1, asks.size());
            assertSame(account, asks.get(0)[0]);
            assertEquals("123456", asks.get(0)[1]);
            assertTrue(Settings.hookErrors.isEmpty());
        } finally {
            MessageLogAttachment.askForAttachments = stock;
        }
    }

    /** The base every thread view message model shares, cut down: the message's id behind getId() and when it was sent. */
    abstract static class ThreadMessage {
        final String id;
        final long sent;

        ThreadMessage(String id, long sent) {
            this.id = id;
            this.sent = sent;
        }

        public String getId() {
            return id;
        }
    }

    /** A chat's voice bubble model the way 588 builds it: the clip's length and the clip, on the base's id and time. */
    static final class VoiceBubble extends ThreadMessage {
        final long length = 4_200L;
        final Uri clip;

        VoiceBubble(String id, long sent, Uri clip) {
            super(id, sent);
            this.clip = clip;
        }
    }

    /** A model with two addresses on it, where nothing says which one is the clip. */
    static final class TwoClipBubble extends ThreadMessage {
        final Uri clip = Uri.parse(ADDRESS);
        final Uri cover = Uri.parse(SMALL);

        TwoClipBubble(String id) {
            super(id, SENT);
        }
    }

    private static MessageLog.Entry entryFor(String id) {
        for (MessageLog.Entry entry : MessageLog.entries()) if (id.equals(entry.id)) return entry;
        throw new AssertionError("no entry for " + id);
    }

    /**
     * #239: an encrypted chat's voice message is logged from its words alone, and nothing Messenger does with it after
     * that hands over its clip. Its chat's voice bubble carries the message's id and the clip's in-app address, and the
     * clip goes with the logged entry that has that id. A bubble with another id changes nothing, and the same bubble
     * built again when its chat is shown again isn't read twice.
     */
    @Test public void anEncryptedVoiceBubbleIsKeptWithTheLoggedMessageItNames() throws Exception {
        MessageLogAttachment.fetchOn = Runnable::run;
        byte[] voice = mp4("soun");
        TamServer.files.put(FILE_TOKEN, voice);
        Settings.incomingMessageId(ID);
        Settings.recordReceivedMessage("Sent a voice message", THREAD);
        MessageLog.drain();
        assertTrue(MessageLog.entries().get(0).media.isEmpty());
        Settings.encryptedVoiceBubble(new VoiceBubble("mid.other", SENT, lookedUpAddress()));
        assertEquals(List.of(), TamServer.opened);
        Settings.encryptedVoiceBubble(new VoiceBubble(ID, SENT, lookedUpAddress()));
        MessageLog.Entry kept = entryFor(ID);
        assertTrue(kept.attachment);
        assertEquals("Sent a voice message", kept.text);
        assertEquals(MessageLogAttachment.AUDIO, kept.mediaType);
        assertArrayEquals(voice, MessageLogMedia.open(Settings.appContext, kept.media));
        assertEquals(List.of(fileItselfAddress()), TamServer.opened);
        Settings.encryptedVoiceBubble(new VoiceBubble(ID, SENT, lookedUpAddress()));
        assertEquals(List.of(fileItselfAddress()), TamServer.opened);
        assertEquals(List.of(), asked);
        assertTrue(Settings.hookErrors.isEmpty());
    }

    /**
     * A voice message logged before Messenger last started isn't waiting in memory any more, and its chat may be opened
     * hours later. Its bubble is looked for in the saved log by its id and kept with that entry, once. An entry that
     * already has its clip keeps it.
     */
    @Test public void aVoiceBubbleWhoseMessageWasLoggedEarlierIsFoundInTheSavedLog() throws Exception {
        MessageLogAttachment.fetchOn = Runnable::run;
        Settings.incomingMessageId(ID);
        Settings.recordReceivedMessage("Sent a voice message", THREAD);
        Settings.incomingMessageId("mid.101");
        Settings.recordReceivedMessage("See you at 6", THREAD);
        MessageLog.drain();
        // Messenger started again: nothing waits in memory.
        MessageLogAttachment.forgetHeld();
        Settings.encryptedVoiceBubble(new VoiceBubble(ID, SENT, Uri.parse(ADDRESS)));
        assertEquals(List.of(ADDRESS), asked);
        MessageLog.Entry kept = entryFor(ID);
        assertEquals(MessageLogAttachment.AUDIO, kept.mediaType);
        assertArrayEquals(CLIP, MessageLogMedia.open(Settings.appContext, kept.media));
        assertTrue(entryFor("mid.101").media.isEmpty());
        Settings.encryptedVoiceBubble(new VoiceBubble(ID, SENT, Uri.parse(ADDRESS)));
        assertEquals(List.of(ADDRESS), asked);
        // The same message's bubble after another start finds its entry already has the clip.
        MessageLogAttachment.forgetHeld();
        Settings.encryptedVoiceBubble(new VoiceBubble(ID, SENT, Uri.parse(ADDRESS + "&again=1")));
        assertEquals(List.of(ADDRESS), asked);
        assertTrue(Settings.hookErrors.isEmpty());
    }

    /**
     * On a phone the saved log is read off the thread that builds the chat, and by then Messenger has built the same
     * bubbles again: opening a chat builds each one more than once. The read still keeps the clip with its entry.
     */
    @Test public void aBubbleBuiltAgainBeforeTheSavedLogIsReadIsStillKept() throws Exception {
        List<Runnable> fetches = new java.util.ArrayList<>();
        MessageLogAttachment.fetchOn = fetches::add;
        Settings.incomingMessageId(ID);
        Settings.recordReceivedMessage("Sent a voice message", THREAD);
        MessageLog.drain();
        // Messenger started again: nothing waits in memory.
        MessageLogAttachment.forgetHeld();
        Settings.encryptedVoiceBubble(new VoiceBubble(ID, SENT, Uri.parse(ADDRESS)));
        Settings.encryptedVoiceBubble(new VoiceBubble(ID, SENT, Uri.parse(ADDRESS)));
        assertEquals(1, fetches.size());
        for (int i = 0; i < fetches.size(); i++) fetches.get(i).run();
        assertEquals(List.of(ADDRESS), asked);
        MessageLog.Entry kept = entryFor(ID);
        assertEquals(MessageLogAttachment.AUDIO, kept.mediaType);
        assertArrayEquals(CLIP, MessageLogMedia.open(Settings.appContext, kept.media));
        assertTrue(Settings.hookErrors.isEmpty());
    }

    /**
     * A bubble that names no logged message pairs by the time it was sent, from either side, but only with the one
     * waiting message in reach or one sent at the very same moment: a voice message and a text sent a moment apart are
     * both within reach of either's bubble, and neither takes the other's clip.
     */
    @Test public void aVoiceBubblePairsByItsTimeOnlyWhenThatTimeSettlesIt() throws Exception {
        MessageLogAttachment.fetchOn = Runnable::run;
        long second = SENT + 60_000;
        long third = SENT + 120_000;
        // Shown before its message is logged, then the message comes in a second and a half off.
        Settings.encryptedVoiceBubble(new VoiceBubble("bubble.1", SENT, Uri.parse(ADDRESS + "&n=1")));
        assertEquals(List.of(), asked);
        MessageLogAttachment.noteTimes("mid.201", new long[] {SENT + 1_500});
        Settings.incomingMessageId("mid.201");
        Settings.recordReceivedMessage("Sent a voice message", THREAD);
        assertEquals(List.of(ADDRESS + "&n=1"), asked);
        // Two messages waiting a second apart, and a bubble halfway between them: nothing settles it.
        MessageLogAttachment.noteTimes("mid.301", new long[] {second});
        Settings.incomingMessageId("mid.301");
        Settings.recordReceivedMessage("Sent a voice message", THREAD);
        MessageLogAttachment.noteTimes("mid.302", new long[] {second + 1_000});
        Settings.incomingMessageId("mid.302");
        Settings.recordReceivedMessage("On my way", THREAD);
        Settings.encryptedVoiceBubble(new VoiceBubble("bubble.2", second + 500, Uri.parse(ADDRESS + "&n=2")));
        assertEquals(List.of(ADDRESS + "&n=1"), asked);
        // The bubble sent at the very moment of one of them is that one's.
        Settings.encryptedVoiceBubble(new VoiceBubble("bubble.3", second, Uri.parse(ADDRESS + "&n=3")));
        assertEquals(List.of(ADDRESS + "&n=1", ADDRESS + "&n=3"), asked);
        // From the message's side: two bubbles held a second apart, and a message halfway between them takes neither.
        Settings.encryptedVoiceBubble(new VoiceBubble("bubble.4", third, Uri.parse(ADDRESS + "&n=4")));
        Settings.encryptedVoiceBubble(new VoiceBubble("bubble.5", third + 1_000, Uri.parse(ADDRESS + "&n=5")));
        MessageLogAttachment.noteTimes("mid.401", new long[] {third + 500});
        Settings.incomingMessageId("mid.401");
        Settings.recordReceivedMessage("Sent a voice message", THREAD);
        assertEquals(2, asked.size());
        MessageLogAttachment.noteTimes("mid.402", new long[] {third + 1_000});
        Settings.incomingMessageId("mid.402");
        Settings.recordReceivedMessage("Sent a voice message", THREAD);
        assertEquals(List.of(ADDRESS + "&n=1", ADDRESS + "&n=3", ADDRESS + "&n=5"), asked);
        MessageLog.drain();
        assertEquals(MessageLogAttachment.AUDIO, entryFor("mid.201").mediaType);
        assertEquals(MessageLogAttachment.AUDIO, entryFor("mid.301").mediaType);
        assertEquals(MessageLogAttachment.AUDIO, entryFor("mid.402").mediaType);
        for (String waiting : new String[] {"mid.302", "mid.401"}) assertTrue(waiting, entryFor(waiting).media.isEmpty());
        assertTrue(Settings.hookErrors.isEmpty());
    }

    /**
     * Opening a chat builds every voice bubble it shows, and bubbles whose message never logs are capped apart from the
     * lookups, so a photo lookup waiting for its message is still there after them. The saved log is read once for all
     * of them. A bubble with a clip at an address the log can't read, with no clip or two, or with Keep voice messages
     * off, is left alone.
     */
    @Test public void voiceBubblesAreHeldApartAndOnlyWhenTheLogCanKeepThem() throws Exception {
        List<Runnable> fetches = new java.util.ArrayList<>();
        MessageLogAttachment.fetchOn = fetches::add;
        Settings.encryptedMediaLookedUp(new LookupRow(ID), lookedUpAddress());
        for (int i = 0; i <= MessageLogAttachment.MAX_HELD; i++) {
            Settings.encryptedVoiceBubble(new VoiceBubble("mid.v" + i, SENT + 10_000L * i, Uri.parse(ADDRESS)));
        }
        assertEquals(1, fetches.size());
        assertNull(MessageLogAttachment.takeLookedUp("mid.v0"));
        assertNotNull(MessageLogAttachment.takeLookedUp("mid.v1"));
        assertNotNull(MessageLogAttachment.takeLookedUp(ID));
        MessageLogAttachment.forgetHeld();
        fetches.clear();
        MessageLogAttachment.waitFor(THREAD, ID);
        Settings.encryptedVoiceBubble(new VoiceBubble(ID, SENT, Uri.parse("file:///data/user/0/voice.mp4")));
        Settings.encryptedVoiceBubble(new VoiceBubble(ID, SENT, null));
        Settings.encryptedVoiceBubble(new TwoClipBubble(ID));
        Settings.encryptedVoiceBubble(new Object());
        Settings.encryptedVoiceBubble(null);
        Settings.preferences.edit().putBoolean(MessageLog.KEEP_VOICE, false).commit();
        Settings.encryptedVoiceBubble(new VoiceBubble(ID, SENT, Uri.parse(ADDRESS)));
        assertEquals(0, fetches.size());
        Settings.preferences.edit().putBoolean(MessageLog.KEEP_VOICE, true).commit();
        Settings.encryptedVoiceBubble(new VoiceBubble(ID, SENT, Uri.parse(ADDRESS)));
        assertEquals(1, fetches.size());
        assertTrue(Settings.hookErrors.isEmpty());
    }

    /**
     * #70: Messenger queues an encrypted chat's attachment lookup before the message is in its store, and holds it until
     * it's next in use. With media kept the log runs the task a few times over the next half minute, never right as it's
     * queued; with nothing kept, or the log off, it's left to Messenger's queue.
     */
    @Test public void aQueuedLookupRunsAFewTimesSoonAfterWhileMediaIsKept() {
        List<Runnable> waiting = new java.util.ArrayList<>();
        List<Long> after = new java.util.ArrayList<>();
        MessageLogAttachment.lookUpAfter = (task, delayMs) -> {
            waiting.add(task);
            after.add(delayMs);
        };
        int[] runs = new int[1];
        Runnable lookup = () -> runs[0]++;
        Settings.encryptedMediaPrefetchQueued(lookup);
        assertEquals(List.of(2_000L, 8_000L, 30_000L), after);
        assertEquals(0, runs[0]);
        for (Runnable run : waiting) run.run();
        assertEquals(3, runs[0]);
        waiting.clear();
        after.clear();
        // Voice alone is enough, since a looked-up file's kind is only known once it's read.
        Settings.preferences.edit().putBoolean(MessageLog.KEEP_PHOTOS, false).putBoolean(MessageLog.KEEP_VIDEOS, false).commit();
        Settings.encryptedMediaPrefetchQueued(lookup);
        assertEquals(3, waiting.size());
        waiting.clear();
        Settings.preferences.edit().putBoolean(MessageLog.KEEP_VOICE, false).commit();
        Settings.encryptedMediaPrefetchQueued(lookup);
        Settings.preferences.edit().putBoolean(MessageLog.KEEP_PHOTOS, true).putBoolean(MessageLog.KEY, false).commit();
        Settings.encryptedMediaPrefetchQueued(lookup);
        Settings.preferences.edit().putBoolean(MessageLog.KEY, true).commit();
        Settings.encryptedMediaPrefetchQueued("not a task");
        Settings.encryptedMediaPrefetchQueued(null);
        assertEquals(List.of(), waiting);
        assertEquals(3, runs[0]);
        assertTrue(Settings.hookErrors.isEmpty());
    }

    /**
     * #70 on a phone: the lookup that finds nothing because it ran too early leaves the entry waiting, and a later run that
     * finds the row pairs it by its time. A run after that one finds the same row and keeps nothing twice.
     */
    @Test public void aLaterRunOfAQueuedLookupStillKeepsTheMedia() throws Exception {
        TamServer.files.put(PREVIEW_TOKEN, PREVIEW_JPEG);
        TamServer.files.put(FILE_TOKEN, FULL_JPEG);
        List<Runnable> fetches = new java.util.ArrayList<>();
        MessageLogAttachment.fetchOn = fetches::add;
        List<Runnable> waiting = new java.util.ArrayList<>();
        MessageLogAttachment.lookUpAfter = (task, delayMs) -> waiting.add(task);
        int[] runs = new int[1];
        // Messenger's lookup: nothing in its store on the first run, then the message's row on each run after.
        Settings.encryptedMediaPrefetchQueued((Runnable) () -> {
            if (runs[0]++ > 0) Settings.encryptedMediaLookedUp(new StoreRow("410775001", SENT + 300L), lookedUpAddress());
        });
        waiting.get(0).run();
        Settings.incomingMessageId(PHONE_ID);
        Settings.incomingMessageMedia(Message.at(SENT));
        Settings.recordReceivedMessage("Sent a photo", THREAD);
        MessageLog.drain();
        assertTrue(MessageLog.entries().get(0).media.isEmpty());
        assertTrue(fetches.isEmpty());
        waiting.get(1).run();
        waiting.get(2).run();
        assertEquals(3, runs[0]);
        assertEquals(1, fetches.size());
        fetches.remove(0).run();
        MessageLog.Entry kept = MessageLog.entries().get(0);
        assertTrue(kept.attachment);
        assertEquals(MessageLogAttachment.name(THREAD, PHONE_ID, MessageLogAttachment.PHOTO), kept.media);
        assertArrayEquals(FULL_JPEG, MessageLogMedia.open(Settings.appContext, kept.media));
        assertTrue(Settings.hookErrors.isEmpty());
    }

    /** A lookup that throws is reported privately and goes no further, and the next one still runs. */
    @Test public void aQueuedLookupThatFailsIsReportedPrivately() {
        MessageLogAttachment.lookUpAfter = (task, delayMs) -> task.run();
        int[] tries = new int[1];
        Settings.encryptedMediaPrefetchQueued((Runnable) () -> {
            tries[0]++;
            throw new IllegalStateException("closed");
        });
        assertEquals(3, tries[0]);
        assertTrue(Settings.hookErrors.containsKey(MessageLog.KEY));
        int[] runs = new int[1];
        Settings.encryptedMediaPrefetchQueued((Runnable) () -> runs[0]++);
        assertEquals(3, runs[0]);
    }

    /** Only an address Messenger serves from inside the app is taken, and only while a photo, video or voice switch is on. */
    @Test public void aLookupTakesOnlyInAppMediaOnItsSwitches() throws Exception {
        List<Runnable> fetches = new java.util.ArrayList<>();
        MessageLogAttachment.fetchOn = fetches::add;
        Settings.incomingMessageId(ID);
        Settings.recordReceivedMessage("Sent a photo", THREAD);
        MessageLog.drain();
        Settings.encryptedMediaLookedUp(new LookupRow(ID), Uri.parse(BIG));
        Settings.encryptedMediaLookedUp(new LookupRow(ID), null);
        Settings.encryptedMediaLookedUp(null, lookedUpAddress());
        Settings.preferences.edit().putBoolean(MessageLog.KEEP_PHOTOS, false).putBoolean(MessageLog.KEEP_VIDEOS, false)
            .putBoolean(MessageLog.KEEP_VOICE, false).commit();
        Settings.encryptedMediaLookedUp(new LookupRow(ID), lookedUpAddress());
        assertEquals(List.of(), fetches);
        assertNull(MessageLogAttachment.takeLookedUp(ID));
        Settings.preferences.edit().putBoolean(MessageLog.KEEP_PHOTOS, true).commit();
        TamServer.files.put(FILE_TOKEN, FULL_JPEG);
        MessageLog.Entry entry = MessageLog.entries().get(0);
        assertFalse(entry.attachment);
        assertTrue(entry.media.isEmpty());
        // With the switch back on, the message that was waiting all along takes the next lookup.
        Settings.encryptedMediaLookedUp(new LookupRow(ID), lookedUpAddress());
        assertEquals(1, fetches.size());
        fetches.get(0).run();
        assertEquals(nameOf(MessageLogAttachment.PHOTO), MessageLog.entries().get(0).media);
        assertTrue(Settings.hookErrors.isEmpty());
    }

    /** Lookups whose message never logs are capped, the oldest let go first, and so are messages that never get one. */
    @Test public void lookedUpAddressesAndWaitingMessagesAreCapped() {
        List<Runnable> fetches = new java.util.ArrayList<>();
        MessageLogAttachment.fetchOn = fetches::add;
        for (int i = 0; i <= MessageLogAttachment.MAX_HELD; i++) {
            Settings.encryptedMediaLookedUp(new LookupRow("mid." + i), lookedUpAddress());
        }
        assertNull(MessageLogAttachment.takeLookedUp("mid.0"));
        assertNotNull(MessageLogAttachment.takeLookedUp("mid.1"));
        assertNotNull(MessageLogAttachment.takeLookedUp("mid." + MessageLogAttachment.MAX_HELD));
        MessageLogAttachment.forgetHeld();
        for (int i = 0; i <= MessageLogAttachment.MAX_HELD; i++) MessageLogAttachment.waitFor(THREAD, "mid." + i);
        Settings.encryptedMediaLookedUp(new LookupRow("mid.0"), lookedUpAddress());
        assertEquals(0, fetches.size());
        Settings.encryptedMediaLookedUp(new LookupRow("mid.1"), lookedUpAddress());
        assertEquals(1, fetches.size());
        assertTrue(Settings.hookErrors.isEmpty());
    }

    /** A message id the way a phone's encrypted chat has it, and the time it was sent. */
    private static final String PHONE_ID = "7532830352038041529";
    private static final long SENT = 1_764_400_000_000L;

    /**
     * A row the way a phone's lookup hands one over (#239): its ids are Messenger's own store's, never the message's, and
     * its message's time sits among its sizes and lengths.
     */
    static final class StoreRow {
        final String pk;
        final String preview = PREVIEW_TOKEN;
        final String file = FILE_TOKEN;
        final String type = "image/jpeg";
        final Long size = 52_000L;
        final Long length = 4_000L;
        final Long time;

        StoreRow(String pk, long time) {
            this.pk = pk;
            this.time = time;
        }
    }

    /**
     * #239 on a phone: the row Messenger looks up after an encrypted photo's notification names its store's ids, never the
     * message's, so the photo goes to the entry whose message was sent at the row's time. A row from a minute later is
     * another photo and changes nothing.
     */
    @Test public void anEncryptedPhotoLookedUpAfterItsMessageIsPairedByItsTime() throws Exception {
        MessageLogAttachment.fetchOn = Runnable::run;
        TamServer.files.put(PREVIEW_TOKEN, PREVIEW_JPEG);
        TamServer.files.put(FILE_TOKEN, FULL_JPEG);
        Settings.incomingMessageId(PHONE_ID);
        Settings.incomingMessageMedia(Message.at(SENT));
        Settings.recordReceivedMessage("Sent a photo", THREAD);
        MessageLog.drain();
        assertTrue(MessageLog.entries().get(0).media.isEmpty());
        Settings.encryptedMediaLookedUp(new StoreRow("410775002", SENT + 60_000L), lookedUpAddress());
        assertEquals(List.of(), TamServer.opened);
        Settings.encryptedMediaLookedUp(new StoreRow("410775001", SENT + 300L), lookedUpAddress());
        MessageLog.Entry kept = MessageLog.entries().get(0);
        assertTrue(kept.attachment);
        assertEquals("Sent a photo", kept.text);
        assertEquals(MessageLogAttachment.name(THREAD, PHONE_ID, MessageLogAttachment.PHOTO), kept.media);
        assertArrayEquals(FULL_JPEG, MessageLogMedia.open(Settings.appContext, kept.media));
        assertEquals(List.of(fileItselfAddress()), TamServer.opened);
        assertTrue(Settings.hookErrors.isEmpty());
    }

    /** The lookup can come first, and then its address waits for the message sent at its time. A video plays as one. */
    @Test public void anEncryptedVideoLookedUpBeforeItsMessageIsPairedByItsTime() throws Exception {
        MessageLogAttachment.fetchOn = Runnable::run;
        byte[] movie = mp4("soun", "vide");
        TamServer.files.put(PREVIEW_TOKEN, PREVIEW_JPEG);
        TamServer.files.put(FILE_TOKEN, movie);
        Settings.encryptedMediaLookedUp(new StoreRow("410775001", SENT), Uri.parse(msysAddress()));
        assertEquals(List.of(), TamServer.opened);
        Settings.incomingMessageId(PHONE_ID);
        Settings.incomingMessageMedia(Message.at(SENT + 1_500L));
        Settings.recordReceivedMessage("Sent a video", THREAD);
        MessageLog.drain();
        MessageLog.Entry kept = MessageLog.entries().get(0);
        assertTrue(kept.attachment);
        assertEquals(MessageLogAttachment.VIDEO, kept.mediaType);
        assertArrayEquals(movie, MessageLogMedia.open(Settings.appContext, kept.media));
        assertTrue(Settings.hookErrors.isEmpty());
    }

    /**
     * Messenger looks a row up again each time it draws the notification. Once its photo went with its message, the
     * repeat doesn't wait around for the next photo a second later, which takes its own row. A message with no time to
     * compare never takes a row by time.
     */
    @Test public void aRowLookedUpAgainAfterItsPhotoWasKeptIsNotHeldForTheNext() {
        List<Runnable> fetches = new java.util.ArrayList<>();
        MessageLogAttachment.fetchOn = fetches::add;
        Settings.incomingMessageId(PHONE_ID);
        Settings.incomingMessageMedia(Message.at(SENT));
        Settings.recordReceivedMessage("Sent a photo", THREAD);
        Settings.encryptedMediaLookedUp(new StoreRow("410775001", SENT), lookedUpAddress());
        assertEquals(1, fetches.size());
        Settings.encryptedMediaLookedUp(new StoreRow("410775001", SENT), lookedUpAddress());
        Settings.incomingMessageId("7532830352038041530");
        Settings.incomingMessageMedia(Message.at(SENT + 1_000L));
        Settings.recordReceivedMessage("Sent a photo", THREAD);
        assertEquals(1, fetches.size());
        Settings.encryptedMediaLookedUp(new StoreRow("410775009", SENT + 1_000L), lookedUpAddress());
        assertEquals(2, fetches.size());
        Settings.incomingMessageId("7532830352038041531");
        Settings.recordReceivedMessage("Sent a photo", THREAD);
        Settings.encryptedMediaLookedUp(new StoreRow("410775010", SENT + 1_000L), lookedUpAddress());
        assertEquals(2, fetches.size());
        assertTrue(Settings.hookErrors.isEmpty());
    }

    @Test public void downloadUrlChecksRefuseNonHttpsUserinfoAndLoopbackHosts() throws Exception {
        assertTrue(MessageLogAttachment.allowedDownloadUrl(new java.net.URL("https://scontent.xx.fbcdn.net/v/photo.jpg")));
        assertFalse(MessageLogAttachment.allowedDownloadUrl(new java.net.URL("http://scontent.xx.fbcdn.net/v/photo.jpg")));
        assertFalse(MessageLogAttachment.allowedDownloadUrl(new java.net.URL("https://user:pass@scontent.xx.fbcdn.net/v/photo.jpg")));
        assertFalse(MessageLogAttachment.allowedDownloadUrl(new java.net.URL("https://127.0.0.1/secret")));
        assertFalse(MessageLogAttachment.allowedDownloadUrl(new java.net.URL("https://127.0.0.2/secret")));
        assertFalse(MessageLogAttachment.allowedDownloadUrl(new java.net.URL("https://0.0.0.0/secret")));
        assertFalse(MessageLogAttachment.allowedDownloadUrl(new java.net.URL("https://localhost/secret")));
        assertFalse(MessageLogAttachment.allowedDownloadUrl(new java.net.URL("https://localhost./secret")));
        assertFalse(MessageLogAttachment.allowedDownloadUrl(new java.net.URL("https://[::1]/secret")));
        assertFalse(MessageLogAttachment.allowedDownloadUrl(new java.net.URL("https://[0:0:0:0:0:0:0:1]/secret")));
        assertFalse(MessageLogAttachment.allowedDownloadUrl(new java.net.URL("https://[::]/secret")));
        assertFalse(MessageLogAttachment.allowedDownloadUrl(new java.net.URL("https://[::ffff:127.0.0.1]/secret")));
        assertFalse(MessageLogAttachment.allowedDownloadUrl(new java.net.URL("https://10.0.0.1/secret")));
        assertFalse(MessageLogAttachment.allowedDownloadUrl(new java.net.URL("https://169.254.169.254/latest/meta-data")));
        assertFalse(MessageLogAttachment.allowedDownloadUrl(new java.net.URL("https://192.168.1.1/secret")));
        assertFalse(MessageLogAttachment.allowedDownloadUrl(new java.net.URL("https://[fe80::1]/secret")));
        assertFalse(MessageLogAttachment.allowedDownloadUrl(new java.net.URL("https://[fc00::1]/secret")));
        assertFalse(MessageLogAttachment.allowedDownloadUrl(new java.net.URL("https://[::127.0.0.1]/secret")));
        assertFalse(MessageLogAttachment.allowedDownloadUrl(new java.net.URL("https://[::ffff:0:127.0.0.1]/secret")));
        assertFalse(MessageLogAttachment.allowedDownloadUrl(new java.net.URL("https://0x7f000001/secret")));
        assertFalse(MessageLogAttachment.allowedDownloadUrl(new java.net.URL("https://127.0.0.0x1/secret")));
        assertFalse(MessageLogAttachment.allowedDownloadUrl(new java.net.URL("https://10.0x0.0.1/secret")));
        assertFalse(MessageLogAttachment.allowedRedirectHost("cdn.co.uk", "evil.co.uk"));
        assertTrue(MessageLogAttachment.allowedRedirectHost("scontent.xx.fbcdn.net", "lookaside.fbsbx.com"));
        assertNull(MessageLogAttachment.signed("https://localhost/a.jpg"));
        assertNull(MessageLogAttachment.signed("https://user:pass@scontent.xx.fbcdn.net/a.jpg"));
        assertEquals("https://scontent.xx.fbcdn.net/a.jpg", MessageLogAttachment.signed("https://scontent.xx.fbcdn.net/a.jpg"));
        assertNull(MessageLogAttachment.get("http://127.0.0.1/secret"));
        assertEquals(-1L, MessageLogAttachment.length("https://localhost/secret"));
    }

    @Test public void openCheckedEnforcesRedirects64BitLengthDisconnectAndRuntimeLogging() throws Exception {
        MessageLogAttachment.ConnectionOpener saved = MessageLogAttachment.opener;
        List<String> visited = new java.util.ArrayList<>();
        java.util.concurrent.atomic.AtomicInteger disconnects = new java.util.concurrent.atomic.AtomicInteger();
        try {
            // 1. 307 + relative redirect within fbcdn.net -> 200 with 64-bit Content-Length (> Integer.MAX_VALUE)
            long huge = 3_000_000_000L;
            MessageLogAttachment.opener = url -> {
                visited.add(url.toString());
                return new java.net.HttpURLConnection(url) {
                    @Override public void disconnect() { disconnects.incrementAndGet(); }
                    @Override public boolean usingProxy() { return false; }
                    @Override public void connect() {}
                    @Override public int getResponseCode() {
                        if (url.getPath().equals("/start")) return 307;
                        if (url.getPath().equals("/hop")) return 308;
                        return 200;
                    }
                    @Override public String getHeaderField(String name) {
                        if (!"Location".equalsIgnoreCase(name)) return null;
                        if (url.getPath().equals("/start")) return "/hop";
                        if (url.getPath().equals("/hop")) return "https://video.xx.fbcdn.net/final";
                        return null;
                    }
                    @Override public long getContentLengthLong() { return huge; }
                    @Override public java.io.InputStream getInputStream() {
                        return new java.io.ByteArrayInputStream(new byte[] {1, 2, 3});
                    }
                };
            };
            assertEquals(huge, MessageLogAttachment.length("https://scontent.xx.fbcdn.net/start"));
            assertEquals(3, visited.size());
            assertEquals(3, disconnects.get());
            // get() rejects > MAX_VIDEO_BYTES via 64-bit getContentLengthLong() without wrapping to negative int
            assertNull(MessageLogAttachment.get("https://scontent.xx.fbcdn.net/final"));

            // 2. Cross-host redirect is refused
            MessageLogAttachment.opener = url -> new java.net.HttpURLConnection(url) {
                @Override public void disconnect() { disconnects.incrementAndGet(); }
                @Override public boolean usingProxy() { return false; }
                @Override public void connect() {}
                @Override public int getResponseCode() { return 302; }
                @Override public String getHeaderField(String name) {
                    return "Location".equalsIgnoreCase(name) ? "https://evil.example/payload" : null;
                }
            };
            assertNull(MessageLogAttachment.openChecked("https://scontent.xx.fbcdn.net/photo", "GET"));

            // 3. Exceeding MAX_REDIRECTS is refused
            MessageLogAttachment.opener = url -> new java.net.HttpURLConnection(url) {
                @Override public void disconnect() { disconnects.incrementAndGet(); }
                @Override public boolean usingProxy() { return false; }
                @Override public void connect() {}
                @Override public int getResponseCode() { return 302; }
                @Override public String getHeaderField(String name) {
                    return "Location".equalsIgnoreCase(name) ? "https://scontent.xx.fbcdn.net/loop" : null;
                }
            };
            assertNull(MessageLogAttachment.openChecked("https://scontent.xx.fbcdn.net/loop", "GET"));

            // 4. Connection is disconnected when getResponseCode() throws, and RuntimeException is logged privately
            int beforeDisconnects = disconnects.get();
            Settings.hookErrors.clear();
            MessageLogAttachment.opener = url -> new java.net.HttpURLConnection(url) {
                @Override public void disconnect() { disconnects.incrementAndGet(); }
                @Override public boolean usingProxy() { return false; }
                @Override public void connect() {}
                @Override public int getResponseCode() { throw new IllegalStateException("unexpected"); }
            };
            assertNull(MessageLogAttachment.get("https://scontent.xx.fbcdn.net/boom"));
            assertEquals("connection must be disconnected when getResponseCode throws", beforeDisconnects + 1, disconnects.get());
            assertTrue("unexpected RuntimeException must be recorded in hookErrors", Settings.hookErrors.containsKey(MessageLog.KEY));
        } finally {
            MessageLogAttachment.opener = saved;
            Settings.hookErrors.clear();
        }
    }

    /**
     * Messenger's own server for an encrypted chat's media: it answers a typed open with the first of the address's
     * tokens it holds a file for, and refuses a plain open, the way Messenger's does.
     */
    public static class TamServer extends ContentProvider {
        static final Map<String, byte[]> files = new HashMap<>();
        static final List<String> opened = new java.util.ArrayList<>();

        @Override public boolean onCreate() { return true; }

        @Override public AssetFileDescriptor openTypedAssetFile(Uri uri, String mimeTypeFilter, Bundle opts)
                throws FileNotFoundException {
            opened.add(uri.toString());
            List<String> path = uri.getPathSegments();
            for (int i = 1; i < path.size(); i++) {
                byte[] bytes = files.get(path.get(i));
                if (bytes == null) continue;
                File file = new File(getContext().getCacheDir(), "tam-" + path.get(i));
                try {
                    Files.write(file.toPath(), bytes);
                } catch (IOException unwritable) {
                    throw new FileNotFoundException(unwritable.toString());
                }
                return new AssetFileDescriptor(ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY), 0,
                    AssetFileDescriptor.UNKNOWN_LENGTH);
            }
            throw new FileNotFoundException("Can't locate file when resolving content token");
        }

        @Override public ParcelFileDescriptor openFile(Uri uri, String mode) throws FileNotFoundException {
            throw new FileNotFoundException("No files supported by provider");
        }

        @Override public AssetFileDescriptor openAssetFile(Uri uri, String mode) throws FileNotFoundException {
            throw new FileNotFoundException("No files supported by provider");
        }

        @Override public String getType(Uri uri) { return null; }
        @Override public Cursor query(Uri uri, String[] columns, String selection, String[] arguments, String order) { return null; }
        @Override public Uri insert(Uri uri, ContentValues values) { return null; }
        @Override public int delete(Uri uri, String selection, String[] arguments) { return 0; }
        @Override public int update(Uri uri, ContentValues values, String selection, String[] arguments) { return 0; }
    }
}
