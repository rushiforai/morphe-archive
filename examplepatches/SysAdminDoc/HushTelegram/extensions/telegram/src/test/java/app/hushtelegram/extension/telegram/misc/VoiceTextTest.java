/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import static org.junit.Assert.*;

import android.Manifest;
import android.app.Activity;
import android.app.Dialog;
import android.content.ClipboardManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.media.AudioFormat;
import android.media.MediaFormat;
import android.os.Bundle;
import android.os.Looper;
import android.os.ParcelFileDescriptor;
import android.speech.RecognitionService;
import android.speech.RecognitionSupport;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import app.hushtelegram.extension.shared.SettingsContextRule;
import app.hushtelegram.extension.shared.Utils;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.shared.settings.HushTelegramPause;
import app.hushtelegram.extension.shared.settings.PauseForTests;
import app.hushtelegram.extension.telegram.settings.PatchFamily;
import app.hushtelegram.extension.telegram.settings.PatchFamilyForTests;
import app.hushtelegram.extension.telegram.settings.Settings;
import app.hushtelegram.extension.telegram.settings.SettingsLockForTests;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.Executor;
import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;
import org.robolectric.shadow.api.Shadow;
import org.robolectric.shadows.ShadowDialog;
import org.robolectric.shadows.ShadowMediaCodec;
import org.robolectric.shadows.ShadowMediaExtractor;
import org.robolectric.shadows.ShadowPackageManager;
import org.robolectric.shadows.ShadowSpeechRecognizer;
import org.robolectric.shadows.ShadowToast;
import org.robolectric.shadows.util.DataSource;

/** Read as text (#124): when the menu offers it, what the phone can do, and how a voice message reaches its offline recognizer. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33, shadows = {VoiceTextTest.Menu.class, VoiceTextTest.Kind.class},
        instrumentedPackages = "app.hushtelegram.extension.telegram.misc")
public class VoiceTextTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    private static final int TEXT_ICON = 0x7f010007;
    private static final long CHAT = -1001234567890L;

    /** A message as the open chat holds it. */
    static final class Message {
        int kind = VoiceText.VOICE;
        int id = 41;
        long sound = 5_000_000_001L;
        boolean restricted;
        boolean secret;
        File file;
        /** Read by its name in Telegram's source, like the real one. */
        public Object messageOwner = new Owner();
    }

    public static final class Owner {
        public final Media media = new Media();
    }

    public static final class Media {
        public int ttl_seconds;
        public Object webpage;
    }

    @Implements(value = MessageMenu.class, isInAndroidSdk = false)
    public static class Menu {
        static Message selected;

        @Implementation protected static Object selected(Object chat) { return selected; }
        @Implementation protected static boolean restricted(Object message) { return ((Message) message).restricted; }
        @Implementation protected static boolean blocked(Object message) { return false; }
        @Implementation protected static int id(Object message) { return ((Message) message).id; }
        @Implementation protected static long dialog(Object message) { return CHAT; }
        @Implementation protected static boolean secret(long dialog) { return selected != null && selected.secret; }
        @Implementation protected static String attachPath(Object message) {
            File file = ((Message) message).file;
            return file == null ? null : file.getAbsolutePath();
        }
    }

    @Implements(value = VoiceText.class, isInAndroidSdk = false)
    public static class Kind {
        @Implementation protected static int kind(Object message) { return ((Message) message).kind; }
        @Implementation protected static long sound(Object message) { return ((Message) message).sound; }
        @Implementation protected static int icon() { return TEXT_ICON; }
    }

    /** Our end of the pipe, which takes a little at a time and keeps what it's given. */
    private static final class Taken implements VoiceText.Sink {
        final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        int most = 1500;
        int waits;
        boolean gone;
        boolean closed;

        @Override public int offer(byte[] data, int from, int to) {
            if (gone) return -1;
            // Full now and then, as a real pipe is while the recognizer catches up.
            if (++waits % 3 == 0) return 0;
            int count = Math.min(most, to - from);
            bytes.write(data, from, count);
            return count;
        }

        @Override public void close() { closed = true; }

        short[] samples() {
            short[] samples = new short[bytes.size() / 2];
            ByteBuffer.wrap(bytes.toByteArray()).order(ByteOrder.LITTLE_ENDIAN).asShortBuffer().get(samples);
            return samples;
        }
    }

    private File voice;
    private final List<Taken> sinks = new ArrayList<>();
    private final List<ParcelFileDescriptor> ends = new ArrayList<>();
    private Executor worker;
    private Executor asking;
    private LocalServiceForTests service;

    @Before public void setUp() throws Exception {
        worker = VoiceText.work;
        asking = Assistant.work;
        restore();
        VoiceText.work = Runnable::run;
        PatchFamilyForTests.installed(PatchFamily.Capability.READ_AS_TEXT);
        Settings.MESSAGE_MENU_READ_AS_TEXT.save(true);
        ShadowSpeechRecognizer.setIsOnDeviceRecognitionAvailable(true);
        Shadows.shadowOf(RuntimeEnvironment.getApplication()).grantPermissions(Manifest.permission.RECORD_AUDIO);
        voice = File.createTempFile("voice-", ".ogg", RuntimeEnvironment.getApplication().getCacheDir());
        Files.write(voice.toPath(), new byte[] {1, 2, 3});
        VoiceText.pipes = () -> {
            ParcelFileDescriptor end = ParcelFileDescriptor.open(voice, ParcelFileDescriptor.MODE_READ_ONLY);
            Taken sink = new Taken();
            ends.add(end);
            sinks.add(sink);
            return new VoiceText.Pipe(end, sink);
        };
    }

    @After public void restore() throws Exception {
        VoiceText.clearForTests();
        settle();
        VoiceTextStore.forgetAll(RuntimeEnvironment.getApplication());
        VoiceTextStore.restartForTests();
        VoiceText.work = worker;
        Assistant.work = asking;
        if (service != null) service.close();
        service = null;
        new File(RuntimeEnvironment.getApplication().getNoBackupFilesDir(), AssistantStore.FILE).delete();
        AssistantStore.forgetForTests();
        PauseForTests.resume();
        Settings.READ_AS_TEXT_SERVICE.resetToDefault();
        Settings.MESSAGE_MENU_READ_AS_TEXT.resetToDefault();
        Settings.READ_AS_TEXT_LANGUAGE.resetToDefault();
        SettingsLockForTests.forget();
        Settings.MESSAGE_MENU_COPY_PROTECTED.resetToDefault();
        PatchFamilyForTests.resetCapabilities();
        Menu.selected = null;
        HookStatus.clear();
        ShadowToast.reset();
        ShadowSpeechRecognizer.reset();
        ShadowMediaExtractor.reset();
        ShadowMediaCodec.clearCodecs();
        DataSource.reset();
        ShadowDialog.reset();
        for (ParcelFileDescriptor end : ends) end.close();
        ends.clear();
        sinks.clear();
        if (voice != null) voice.delete();
    }

    private static void settle() throws Exception {
        for (int round = 0; round < 3; round++) {
            Utils.awaitBackgroundTasksForTests();
            Shadows.shadowOf(Looper.getMainLooper()).idle();
        }
    }

    private Message message() {
        Message message = new Message();
        message.file = voice;
        return message;
    }

    private static ShadowSpeechRecognizer recognizer() {
        SpeechRecognizer latest = ShadowSpeechRecognizer.getLatestSpeechRecognizer();
        assertNotNull("a recognizer was made", latest);
        return Shadow.extract(latest);
    }

    private static Bundle heard(String words) {
        Bundle bundle = new Bundle();
        bundle.putStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION, new ArrayList<>(Arrays.asList(words, "a worse guess")));
        return bundle;
    }

    /** A 48 kHz mono voice message whose "decoder" hands back its 16-bit samples as they are. */
    private void voiceFile(int frames) throws Exception {
        ByteBuffer pcm = ByteBuffer.allocate(frames * 2).order(ByteOrder.nativeOrder());
        for (int i = 0; i < frames; i++) pcm.putShort((short) Math.round(8000 * Math.sin(2 * Math.PI * 300 * i / 48000.0)));
        MediaFormat format = MediaFormat.createAudioFormat("audio/opus", 48000, 1);
        ShadowMediaExtractor.addTrack(DataSource.toDataSource(voice.getAbsolutePath()), format, pcm.array());
        ShadowMediaCodec.addDecoder("audio/opus", new ShadowMediaCodec.CodecConfig(4096, 4096, (in, out) -> out.put(in)));
    }

    /** Picks the item for the message, as a tap in the menu does. */
    private static void tap(Message message) throws Exception {
        Menu.selected = message;
        MessageMenu.chosen(new Object(), MessageMenuTools.READ_AS_TEXT);
        settle();
    }

    private static VoiceText.Shown under(Message message) {
        return VoiceText.shown(VoiceText.key(message));
    }

    private static TextView find(View view, String text) {
        if (view instanceof TextView && String.valueOf(((TextView) view).getText()).contains(text)) return (TextView) view;
        if (view instanceof ViewGroup) {
            for (int i = 0; i < ((ViewGroup) view).getChildCount(); i++) {
                TextView found = find(((ViewGroup) view).getChildAt(i), text);
                if (found != null) return found;
            }
        }
        return null;
    }

    private static View dialog() {
        Dialog dialog = ShadowDialog.getLatestDialog();
        assertNotNull("a dialog opened", dialog);
        return dialog.getWindow().getDecorView();
    }

    private static void choose(String row) throws Exception {
        TextView found = find(dialog(), row);
        assertNotNull(row, found);
        found.performClick();
        settle();
    }

    private static boolean open(ParcelFileDescriptor end) {
        try {
            end.getFd();
            return true;
        } catch (IllegalStateException closed) {
            return false;
        }
    }

    private static String report() {
        return String.join("\n", HookStatus.report());
    }

    // ---- The menu's item ----------------------------------------------------------------------

    @Test public void theSwitchStartsOffAndNothingIsOffered() {
        Settings.MESSAGE_MENU_READ_AS_TEXT.resetToDefault();
        assertFalse(Settings.MESSAGE_MENU_READ_AS_TEXT.get());
        assertFalse(VoiceText.offered(message()));
        List<Object> options = new ArrayList<>(Collections.singletonList(MessageMenu.DETAILS));
        MessageMenuTools.offer(new Object(), message(), new ArrayList<>(Collections.singletonList(0)),
                new ArrayList<>(Collections.singletonList("Message details")), options, true);
        assertEquals(Collections.singletonList(MessageMenu.DETAILS), options);
    }

    @Test public void offeredOnlyOnAVoiceMessageOrRoundVideoThatsOnThePhone() {
        assertTrue(VoiceText.offered(message()));
        Message round = message();
        round.kind = VoiceText.ROUND;
        assertTrue("a round video", VoiceText.offered(round));
        Message other = message();
        other.kind = 0;
        assertFalse("music, a file, a view-once voice message", VoiceText.offered(other));
        Message notDownloaded = message();
        notDownloaded.file = new File(voice.getParentFile(), "not-downloaded.ogg");
        assertFalse("not on the phone yet", VoiceText.offered(notDownloaded));
        Message unsent = message();
        unsent.sound = 0;
        assertFalse("not at Telegram yet, so it has no number to keep the text by", VoiceText.offered(unsent));
        PatchFamilyForTests.installed();
        assertFalse("a build without the patch's part", VoiceText.offered(message()));
        PatchFamilyForTests.installed(PatchFamily.Capability.READ_AS_TEXT);
        PauseForTests.pause(HushTelegramPause.Reason.CRASH_LOOP);
        assertFalse("paused", VoiceText.offered(message()));
    }

    @Test public void theMenuOffersReadAsTextBeforeDetails() {
        assertTrue(MessageMenuTools.any());
        List<Object> icons = new ArrayList<>(Collections.singletonList(0));
        List<Object> items = new ArrayList<>(Collections.singletonList("Message details"));
        List<Object> options = new ArrayList<>(Collections.singletonList(MessageMenu.DETAILS));
        MessageMenuTools.offer(new Object(), message(), icons, items, options, false);
        assertEquals("a chat that doesn't allow forwarding still gets it", Arrays.asList(MessageMenuTools.READ_AS_TEXT, MessageMenu.DETAILS), options);
        assertEquals("Read as text", items.get(0));
        assertEquals(TEXT_ICON, icons.get(0));
        assertEquals(Settings.MESSAGE_MENU_READ_AS_TEXT, MessageMenuTools.setting(MessageMenuTools.READ_AS_TEXT));
        assertTrue(MessageMenuTools.owns(MessageMenuTools.READ_AS_TEXT));
    }

    // ---- What the phone can do ----------------------------------------------------------------

    @Test public void onlyAnOfflineRecognizerOnAndroid13OrNewerIsEverUsed() {
        for (boolean any : new boolean[] {false, true}) {
            assertEquals(VoiceText.Ready.YES, VoiceText.ready(33, true, any));
            assertEquals(VoiceText.Ready.YES, VoiceText.ready(36, true, any));
            for (int sdk : new int[] {28, 31, 32}) {
                assertEquals(VoiceText.Ready.OLD_ANDROID, VoiceText.ready(sdk, true, any));
                assertEquals(VoiceText.Ready.OLD_ANDROID, VoiceText.ready(sdk, false, any));
            }
        }
        assertEquals("one that sends the sound away doesn't count", VoiceText.Ready.ONLINE_ONLY, VoiceText.ready(34, false, true));
        assertEquals(VoiceText.Ready.NOTHING, VoiceText.ready(34, false, false));
    }

    @Test @Config(sdk = 30)
    public void beforeAndroid13ATapSaysWhatItNeeds() throws Exception {
        assertTrue(VoiceText.offered(message()));
        tap(message());
        assertEquals("This needs Android 13 or newer.", ShadowToast.getTextOfLatestToast());
        assertNull(under(message()));
    }

    @Test public void aPhoneThatOnlyReadsOnlineIsToldSoAndNothingIsRead() throws Exception {
        ShadowSpeechRecognizer.setIsOnDeviceRecognitionAvailable(false);
        tap(message());
        assertEquals("This phone has no offline speech recognition.", ShadowToast.getTextOfLatestToast());

        ShadowPackageManager packages = Shadows.shadowOf(RuntimeEnvironment.getApplication().getPackageManager());
        ComponentName online = new ComponentName("org.example.online", "org.example.online.Speech");
        packages.addServiceIfNotPresent(online);
        packages.addIntentFilterForService(online, new IntentFilter(RecognitionService.SERVICE_INTERFACE));
        tap(message());
        assertEquals("This phone only reads speech online. Nothing was sent.", ShadowToast.getTextOfLatestToast());
        assertNull("no recognizer is made", ShadowSpeechRecognizer.getLatestSpeechRecognizer());
        assertNull(under(message()));
        assertTrue(sinks.isEmpty());
    }

    @Test public void withoutTheMicrophonePermissionNothingStartsAndAndroidIsAsked() throws Exception {
        Shadows.shadowOf(RuntimeEnvironment.getApplication()).denyPermissions(Manifest.permission.RECORD_AUDIO);
        tap(message());
        assertEquals("Android asks for the microphone first. It stays off here.", ShadowToast.getTextOfLatestToast());
        assertNull(ShadowSpeechRecognizer.getLatestSpeechRecognizer());
        assertNull(under(message()));
    }

    /** On the S22 nothing happened after Allow, and the item had to be picked a second time (2026-12-22). */
    @Test public void onceTheMicrophoneIsAllowedTheMessageIsReadByItself() throws Exception {
        voiceFile(4800);
        for (boolean allowed : new boolean[] {false, true}) {
            Shadows.shadowOf(RuntimeEnvironment.getApplication()).denyPermissions(Manifest.permission.RECORD_AUDIO);
            try (ActivityController<Activity> screen = Robolectric.buildActivity(Activity.class).setup()) {
                Message message = message();
                VoiceTextStore.Key key = VoiceText.key(message);
                // Picked twice before the answer, as an impatient thumb does.
                VoiceText.read(screen.get(), key, voice, false);
                VoiceText.read(screen.get(), key, voice, false);
                assertEquals(VoiceText.PERMISSION_REQUEST, Shadows.shadowOf(screen.get()).getLastRequestedPermission().requestCode);
                screen.pause();
                if (allowed) Shadows.shadowOf(RuntimeEnvironment.getApplication()).grantPermissions(Manifest.permission.RECORD_AUDIO);
                screen.resume();
                settle();
                if (!allowed) {
                    assertNull("no means no", ShadowSpeechRecognizer.getLatestSpeechRecognizer());
                    continue;
                }
                assertNotNull(recognizer().getLastRecognizerIntent());
                assertEquals("read once", 1, sinks.size());
                recognizer().triggerOnSegmentResults(heard("hallo"));
                recognizer().triggerOnEndOfSegmentedSession();
                settle();
                assertEquals("hallo", under(message).body);
                screen.pause().resume();
                settle();
                assertEquals("coming back later starts nothing", 1, sinks.size());
            }
        }
    }

    // ---- The recognizer -----------------------------------------------------------------------

    @Test public void theRecognizerIsAskedToReadThePipeAndNotTheMicrophone() throws Exception {
        voiceFile(4800);
        Settings.READ_AS_TEXT_LANGUAGE.save("de-DE");
        tap(message());
        Intent intent = recognizer().getLastRecognizerIntent();
        assertEquals(RecognizerIntent.ACTION_RECOGNIZE_SPEECH, intent.getAction());
        assertEquals("de-DE", intent.getStringExtra(RecognizerIntent.EXTRA_LANGUAGE));
        assertTrue(intent.getBooleanExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, false));
        assertSame("the pipe, so the microphone stays off", ends.get(0),
                intent.getParcelableExtra(RecognizerIntent.EXTRA_AUDIO_SOURCE, ParcelFileDescriptor.class));
        assertEquals(1, intent.getIntExtra(RecognizerIntent.EXTRA_AUDIO_SOURCE_CHANNEL_COUNT, 0));
        assertEquals(AudioFormat.ENCODING_PCM_16BIT, intent.getIntExtra(RecognizerIntent.EXTRA_AUDIO_SOURCE_ENCODING, 0));
        assertEquals(16000, intent.getIntExtra(RecognizerIntent.EXTRA_AUDIO_SOURCE_SAMPLING_RATE, 0));
        assertEquals("one session through every pause, to the sound's end", RecognizerIntent.EXTRA_AUDIO_SOURCE,
                intent.getStringExtra(RecognizerIntent.EXTRA_SEGMENTED_SESSION));
        // The recognizer copies its end when it gets going. Closed before that, it would hear nothing.
        assertTrue("open until the recognizer is ready", open(ends.get(0)));
        recognizer().triggerOnReadyForSpeech(new Bundle());
        assertFalse("ours is closed once it is", open(ends.get(0)));
    }

    @Test public void theWholeMessageGoesInAs16kHzSamplesWithQuietAfterItAndThenTheEnd() throws Exception {
        voiceFile(48000);
        tap(message());
        Taken sink = sinks.get(0);
        short[] samples = sink.samples();
        int tail = VoiceText.Job.TAIL_BYTES / 2;
        assertEquals("one second of voice, then the quiet", 16000 + tail, samples.length, 8);
        int voiced = samples.length - tail;
        assertEquals("the voice's pitch kept", 300, VoicePcmTest.pitch(samples, voiced, 16000), 5);
        for (int i = voiced; i < samples.length; i++) assertEquals("quiet at " + i, 0, samples[i]);
        assertTrue("the end of the sound reaches the recognizer", sink.closed);
        assertEquals("nothing else is written to the phone", 0,
                RuntimeEnvironment.getApplication().getCacheDir().listFiles((folder, name) -> name.endsWith(".pcm")).length);
    }

    @Test public void thePiecesAreJoinedUnderTheBubbleAndKeptWhenTheMessageEnds() throws Exception {
        voiceFile(4800);
        Message message = message();
        tap(message);
        assertEquals(new VoiceText.Shown("Reading on this phone...", null), under(message));
        assertEquals("Stop reading", VoiceText.label(message));
        recognizer().triggerOnSegmentResults(heard("running late"));
        recognizer().triggerOnSegmentResults(heard(" "));
        recognizer().triggerOnSegmentResults(heard("be there at six "));
        assertEquals(new VoiceText.Shown("Reading on this phone...", "running late be there at six"), under(message));
        assertNull("not kept until it's whole", VoiceTextStore.text(VoiceText.key(message)));
        recognizer().triggerOnEndOfSegmentedSession();
        settle();
        assertEquals(new VoiceText.Shown("Read on this phone", "running late be there at six"), under(message));
        assertEquals("Text options", VoiceText.label(message));
        assertTrue("the recognizer is let go", recognizer().isDestroyed());
        assertTrue(report(), report().contains("read as text done 1"));

        VoiceTextStore.restartForTests();
        assertNull(under(message));
        VoiceTextStore.load(() -> {});
        settle();
        assertEquals("still there after the app restarts", "running late be there at six", under(message).body);
    }

    @Test public void aSecretChatsTextIsNeverWrittenDown() throws Exception {
        voiceFile(4800);
        Message message = message();
        message.secret = true;
        tap(message);
        recognizer().triggerOnSegmentResults(heard("between us"));
        recognizer().triggerOnEndOfSegmentedSession();
        settle();
        assertEquals("between us", under(message).body);
        assertFalse(RuntimeEnvironment.getApplication().getDatabasePath(VoiceTextStore.NAME).exists());
    }

    @Test public void errorsSayWhatHappenedInPlainWords() throws Exception {
        String[][] cases = {
                {String.valueOf(SpeechRecognizer.ERROR_NO_MATCH), "No words found."},
                {String.valueOf(SpeechRecognizer.ERROR_SPEECH_TIMEOUT), "No words found."},
                {String.valueOf(SpeechRecognizer.ERROR_LANGUAGE_NOT_SUPPORTED), "This phone can't read that language offline. Pick another one in Text options."},
                {String.valueOf(SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS), "Android asks for the microphone first. It stays off here."},
                {String.valueOf(SpeechRecognizer.ERROR_SERVER_DISCONNECTED), "Couldn't read this message. Try again."},
        };
        voiceFile(4800);
        Settings.READ_AS_TEXT_LANGUAGE.save("de-DE");
        for (String[] each : cases) {
            Message message = message();
            message.id = 100 + Integer.parseInt(each[0]);
            tap(message);
            ShadowSpeechRecognizer used = recognizer();
            used.triggerOnError(Integer.parseInt(each[0]));
            settle();
            assertEquals(new VoiceText.Shown(null, each[1]), under(message));
            assertEquals("Text options", VoiceText.label(message));
            assertTrue(used.isDestroyed());
            assertNull("an error isn't kept", VoiceTextStore.text(VoiceText.key(message)));
        }
    }

    @Test public void aLanguageThatIsntOnThePhoneIsAskedOfAndroid() throws Exception {
        voiceFile(4800);
        Settings.READ_AS_TEXT_LANGUAGE.save("de-DE");
        Message message = message();
        tap(message);
        ShadowSpeechRecognizer used = recognizer();
        used.triggerOnError(SpeechRecognizer.ERROR_LANGUAGE_UNAVAILABLE);
        settle();
        assertTrue(used.isDestroyed());
        ShadowSpeechRecognizer getter = recognizer();
        assertNotSame(used, getter);
        assertEquals("de-DE", getter.getLatestModelDownloadIntent().getStringExtra(RecognizerIntent.EXTRA_LANGUAGE));
        assertNull("only the download is asked for", getter.getLastRecognizerIntent());
        assertEquals("That language isn't on this phone yet. Android is getting it. Read again in a minute.", under(message).body);
        assertEquals("Android is getting that language. Read again in a minute.", ShadowToast.getTextOfLatestToast());
        assertFalse("given time to take the request", getter.isDestroyed());
        Shadows.shadowOf(Looper.getMainLooper()).idleFor(Duration.ofSeconds(11));
        assertTrue(getter.isDestroyed());
    }

    @Test public void theSoundEndingAsNoMoreSpeechKeepsTheWordsAlreadyHeard() throws Exception {
        voiceFile(4800);
        Message message = message();
        tap(message);
        recognizer().triggerOnSegmentResults(heard("call me back"));
        recognizer().triggerOnError(SpeechRecognizer.ERROR_NO_MATCH);
        settle();
        assertEquals(new VoiceText.Shown("Read on this phone", "call me back"), under(message));
    }

    @Test public void aFileWithNoSoundIsAFailureAndNotAnEndlessRead() throws Exception {
        Message message = message();
        tap(message);
        assertEquals(new VoiceText.Shown(null, "Couldn't read this message. Try again."), under(message));
        assertTrue(sinks.get(0).closed);
        assertTrue(recognizer().isDestroyed());
    }

    @Test public void aRecognizerThatStandsStillIsGivenUpOn() throws Exception {
        voiceFile(4800);
        Message message = message();
        tap(message);
        Shadows.shadowOf(Looper.getMainLooper()).idleFor(Duration.ofSeconds(60));
        recognizer().triggerOnPartialResults(heard("still"));
        Shadows.shadowOf(Looper.getMainLooper()).idleFor(Duration.ofSeconds(60));
        assertEquals("it moved a minute ago", "Reading on this phone...", under(message).head);
        Shadows.shadowOf(Looper.getMainLooper()).idleFor(Duration.ofSeconds(31));
        assertEquals(new VoiceText.Shown(null, "Couldn't read this message. Try again."), under(message));
        assertTrue(recognizer().isDestroyed());
    }

    @Test public void aSecondTapStopsItAndNothingIsShownOrKept() throws Exception {
        voiceFile(4800);
        Message message = message();
        tap(message);
        recognizer().triggerOnSegmentResults(heard("never mind"));
        tap(message);
        assertNull(under(message));
        assertEquals("Read as text", VoiceText.label(message));
        assertTrue(recognizer().isDestroyed());
        recognizer().triggerOnEndOfSegmentedSession();
        settle();
        assertNull("a late answer is dropped", under(message));
        assertFalse(open(ends.get(0)));
    }

    @Test public void messagesAreReadOneAtATimeInTheOrderTheyWereAsked() throws Exception {
        voiceFile(4800);
        Message first = message();
        Message second = message();
        second.id = 42;
        tap(first);
        ShadowSpeechRecognizer one = recognizer();
        tap(second);
        assertSame("the second waits", one, recognizer());
        assertEquals("Reading on this phone...", under(second).head);
        one.triggerOnSegmentResults(heard("first"));
        one.triggerOnEndOfSegmentedSession();
        settle();
        assertNotSame("now it's its turn", one, recognizer());
        recognizer().triggerOnSegmentResults(heard("second"));
        recognizer().triggerOnEndOfSegmentedSession();
        settle();
        assertEquals("first", under(first).body);
        assertEquals("second", under(second).body);
    }

    @Test public void aReadingWhosePipeNobodyReadsStopsDecoding() throws Exception {
        voiceFile(48000);
        VoiceText.Pipes usual = VoiceText.pipes;
        VoiceText.pipes = () -> {
            VoiceText.Pipe pipe = usual.open();
            sinks.get(sinks.size() - 1).gone = true;
            return pipe;
        };
        tap(message());
        assertEquals(0, sinks.get(0).bytes.size());
        assertTrue(sinks.get(0).closed);
    }

    // ---- The options --------------------------------------------------------------------------

    private Message read(String words) throws Exception {
        voiceFile(4800);
        Message message = message();
        tap(message);
        recognizer().triggerOnSegmentResults(heard(words));
        recognizer().triggerOnEndOfSegmentedSession();
        settle();
        return message;
    }

    @Test public void theOptionsCopyAndRemoveTheText() throws Exception {
        Message message = read("see you at five");
        tap(message);
        choose("Copy text");
        ClipboardManager clipboard = (ClipboardManager) RuntimeEnvironment.getApplication().getSystemService(Context.CLIPBOARD_SERVICE);
        assertEquals("see you at five", String.valueOf(clipboard.getPrimaryClip().getItemAt(0).getText()));
        tap(message);
        choose("Open text");
        assertNotNull("the whole text in a dialog", find(dialog(), "see you at five"));
        ShadowDialog.getLatestDialog().dismiss();
        tap(message);
        choose("Remove text");
        assertNull(under(message));
        assertEquals("Read as text", VoiceText.label(message));
        VoiceTextStore.restartForTests();
        VoiceTextStore.load(() -> {});
        settle();
        assertNull("gone from the phone too", under(message));
    }

    @Test public void aChatThatDoesntAllowCopyingGetsNoCopy() throws Exception {
        Message message = read("just for here");
        message.restricted = true;
        tap(message);
        assertNull(find(dialog(), "Copy text"));
        assertNotNull(find(dialog(), "Open text"));
        ShadowDialog.getLatestDialog().dismiss();
        Settings.MESSAGE_MENU_COPY_PROTECTED.save(true);
        tap(message);
        assertNotNull("unless Copy text from protected chats is on", find(dialog(), "Copy text"));
    }

    @Test public void whileSettingsAreLockedTheLanguageStays() throws Exception {
        tap(read("hallo"));
        ShadowSpeechRecognizer before = recognizer();
        ShadowToast.reset();
        assertTrue(SettingsLockForTests.lock());
        choose("Language: ");
        String said = ShadowToast.getTextOfLatestToast();
        assertNotNull("nothing said the settings are locked", said);
        assertTrue(said, said.startsWith("Settings are locked."));
        assertSame("Android was asked for its languages", before, recognizer());
        assertEquals("", Settings.READ_AS_TEXT_LANGUAGE.savedValue());
    }

    @Test public void aPickedLanguageIsSavedAndTheMessageReadAgain() throws Exception {
        Message message = read("hallo");
        tap(message);
        choose("Language: ");
        ShadowSpeechRecognizer asker = recognizer();
        asker.triggerSupportResult(new RecognitionSupport.Builder()
                .setInstalledOnDeviceLanguages(Collections.singletonList("de-DE"))
                .setSupportedOnDeviceLanguages(Arrays.asList("de-DE", "es-ES")).build());
        settle();
        assertTrue(asker.isDestroyed());
        assertNotNull(find(dialog(), "Same as the phone"));
        choose(VoiceText.languageName("de-DE"));
        assertEquals("de-DE", Settings.READ_AS_TEXT_LANGUAGE.get());
        assertEquals("de-DE", recognizer().getLastRecognizerIntent().getStringExtra(RecognizerIntent.EXTRA_LANGUAGE));
        recognizer().triggerOnSegmentResults(heard("guten Tag"));
        recognizer().triggerOnEndOfSegmentedSession();
        settle();
        assertEquals("the new text takes the old one's place", "guten Tag", under(message).body);

        tap(message);
        choose("Language: ");
        recognizer().triggerSupportResult(new RecognitionSupport.Builder()
                .setInstalledOnDeviceLanguages(Collections.singletonList("de-DE"))
                .setSupportedOnDeviceLanguages(Arrays.asList("de-DE", "es-ES")).build());
        settle();
        choose(VoiceText.languageName("es-ES"));
        assertEquals("one that isn't here yet is downloaded by Android first", "es-ES",
                recognizer().getLatestModelDownloadIntent().getStringExtra(RecognizerIntent.EXTRA_LANGUAGE));
        assertEquals("guten Tag", under(message).body);
    }

    /** Telegram makes its own language the default locale. The S22's recognizer turned that plain "en" down (2026-12-22). */
    @Test @Config(qualifiers = "fr-rCA")
    public void theLanguageFollowsThePhoneAndNotTelegramUntilOneIsPicked() {
        Context context = RuntimeEnvironment.getApplication();
        Locale before = Locale.getDefault();
        try {
            Locale.setDefault(new Locale("en"));
            assertEquals("fr-CA", VoiceText.language(context));
            Settings.READ_AS_TEXT_LANGUAGE.save("de-DE");
            assertEquals("de-DE", VoiceText.language(context));
            assertEquals("Same as the phone", VoiceText.languageLabel(""));
        } finally {
            Locale.setDefault(before);
        }
    }

    @Test @Config(qualifiers = "fr-rCA")
    public void aPhoneLanguageTheRecognizerDoesntListIsReadInTheNearestOne() throws Exception {
        voiceFile(4800);
        Message message = message();
        tap(message);
        ShadowSpeechRecognizer first = recognizer();
        assertEquals("fr-CA", first.getLastRecognizerIntent().getStringExtra(RecognizerIntent.EXTRA_LANGUAGE));
        first.triggerOnError(SpeechRecognizer.ERROR_LANGUAGE_NOT_SUPPORTED);
        settle();
        assertTrue(first.isDestroyed());
        ShadowSpeechRecognizer asker = recognizer();
        assertNull("still being read", VoiceTextStore.text(VoiceText.key(message)));
        asker.triggerSupportResult(new RecognitionSupport.Builder()
                .setInstalledOnDeviceLanguages(Arrays.asList("en-US", "fr-FR"))
                .setSupportedOnDeviceLanguages(Arrays.asList("en-US", "fr-BE", "fr-FR")).build());
        settle();
        assertTrue(asker.isDestroyed());
        ShadowSpeechRecognizer second = recognizer();
        assertNotSame(asker, second);
        assertEquals("fr-FR", second.getLastRecognizerIntent().getStringExtra(RecognizerIntent.EXTRA_LANGUAGE));
        assertEquals("the sound goes out again from its start", sinks.get(0).bytes.size(), sinks.get(1).bytes.size());
        second.triggerOnSegmentResults(heard("bonjour"));
        second.triggerOnEndOfSegmentedSession();
        settle();
        assertEquals("bonjour", under(message).body);
        assertEquals("the pick stays the phone's", "", Settings.READ_AS_TEXT_LANGUAGE.savedValue());
    }

    @Test @Config(qualifiers = "fr-rCA")
    public void withNothingNearTheMessageSaysSoAndIsntTriedAgain() throws Exception {
        String said = "This phone can't read that language offline. Pick another one in Text options.";
        voiceFile(4800);
        for (int round = 0; round < 3; round++) {
            Message message = message();
            message.id = 80 + round;
            tap(message);
            recognizer().triggerOnError(SpeechRecognizer.ERROR_LANGUAGE_NOT_SUPPORTED);
            ShadowSpeechRecognizer asker = recognizer();
            if (round == 0) {
                asker.triggerSupportError(SpeechRecognizer.ERROR_CANNOT_CHECK_SUPPORT);
            } else {
                asker.triggerSupportResult(new RecognitionSupport.Builder()
                        .setInstalledOnDeviceLanguages(Collections.singletonList(round == 1 ? "en-US" : "fr-FR")).build());
            }
            settle();
            if (round == 2) {
                // Even the nearest one can be turned down, and that's the end of it.
                assertNotSame(asker, recognizer());
                recognizer().triggerOnError(SpeechRecognizer.ERROR_LANGUAGE_NOT_SUPPORTED);
                settle();
            } else {
                assertSame(asker, recognizer());
            }
            assertEquals(new VoiceText.Shown(null, said), under(message));
        }
    }

    @Test @Config(qualifiers = "fr-rCA")
    public void stoppingWhileItLooksForANearLanguageReadsNothing() throws Exception {
        voiceFile(4800);
        Message message = message();
        tap(message);
        recognizer().triggerOnError(SpeechRecognizer.ERROR_LANGUAGE_NOT_SUPPORTED);
        ShadowSpeechRecognizer asker = recognizer();
        assertTrue(VoiceText.stop(VoiceText.key(message)));
        asker.triggerSupportResult(new RecognitionSupport.Builder()
                .setInstalledOnDeviceLanguages(Collections.singletonList("fr-FR")).build());
        settle();
        assertSame(asker, recognizer());
        assertNull(under(message));
    }

    @Test public void theNearestLanguageKeepsTheWritingThenTheRegionThenWhatsOnThePhone() {
        String[][] cases = {
                // wanted, on the phone, listed, nearest
                {"en", "", "de-DE,en-GB,en-US", "en-US"},
                {"en", "en-GB", "en-GB,en-US", "en-US"},
                {"es-VE", "es-US", "es-ES,es-US", "es-US"},
                {"es-VE", "", "es-ES,es-US", "es-ES"},
                {"zh-TW", "cmn-Hans-CN", "cmn-Hans-CN,cmn-Hant-TW", "cmn-Hant-TW"},
                {"zh-Hans-SG", "", "cmn-Hant-TW,cmn-Hans-CN", "cmn-Hans-CN"},
                {"pt-PT", "pt-BR", "pt-BR", "pt-BR"},
                {"tlh", "en-US", "en-US", null},
        };
        for (String[] each : cases) {
            List<String> installed = each[1].isEmpty() ? Collections.emptyList() : Arrays.asList(each[1].split(","));
            assertEquals(each[0], each[3], VoiceText.nearest(each[0], installed, Arrays.asList(each[2].split(","))));
        }
    }

    @Test public void theLanguageListPutsWhatsOnThePhoneFirst() {
        RecognitionSupport support = new RecognitionSupport.Builder()
                .setInstalledOnDeviceLanguages(Arrays.asList("en-US", "de-DE"))
                .setPendingOnDeviceLanguages(Collections.singletonList("fr-FR"))
                .setSupportedOnDeviceLanguages(Arrays.asList("de-DE", "es-ES", "en-US", "fr-FR"))
                .build();
        assertEquals(Arrays.asList("en-US", "de-DE", "fr-FR", "es-ES"), VoiceText.languages(support));
    }

    @Test public void aSettingsFileCarriesOnlyALanguageTagOrTheDefault() {
        for (String good : new String[] {"", "en", "en-US", "zh-Hans-CN", "fil-PH"}) assertTrue(good, VoiceText.languageAllowed(good));
        for (String bad : new String[] {"e", "englishlanguage", "en_US", "-en", "en-", "en--US", "1en", "en US", "en-US\n", null})
            assertFalse(String.valueOf(bad), VoiceText.languageAllowed(bad));
    }

    // ---- The person's own AI service --------------------------------------------------------------

    /** Has the service on this computer read voice messages, with a voice message's Opus file on the phone. */
    private void byService(String voiceModel, String status, String json) throws Exception {
        service = new LocalServiceForTests((request, out) -> out.write(LocalServiceForTests.answer(status, "application/json", json)));
        PatchFamilyForTests.installed(PatchFamily.Capability.READ_AS_TEXT, PatchFamily.Capability.ASSISTANT);
        Settings.READ_AS_TEXT_SERVICE.save(true);
        Assistant.work = Runnable::run;
        assertTrue(AssistantStore.saveService(-1, new AssistantStore.Service("", service.address(), "model-1", "", voiceModel)));
        Files.write(voice.toPath(), "OggS the voice".getBytes(StandardCharsets.US_ASCII));
    }

    /** As after the first one, so nothing is said again. */
    private void told() {
        assertTrue(AssistantStore.markToldOfSound(AssistantStore.voiceService()));
    }

    @Test public void theFirstOneSaysWhereItGoesAndNothingLeavesBeforeSend() throws Exception {
        byService("hears-1", "200 OK", "{\"text\":\"be there at six\"}");
        Message message = message();
        tap(message);
        assertNotNull("it names the service", find(dialog(), "leave this phone and go to"));
        assertNotNull(find(dialog(), "127.0.0.1"));
        assertEquals("not before Send", 0, service.seen.size());
        assertNull(under(message));
        ShadowDialog.getLatestDialog().dismiss();
        settle();
        assertEquals("closing it sends nothing", 0, service.seen.size());
        tap(message);
        choose("Send");
        assertEquals(1, service.seen.size());
        assertEquals("POST /v1/audio/transcriptions", service.seen.get(0).line);
        assertTrue(service.seen.get(0).body, service.seen.get(0).body.contains("\r\n\r\nOggS the voice\r\n"));
        assertEquals(new VoiceText.Shown("Read by your AI service", "be there at six"), under(message));
        assertNull("the phone's recognizer has no part in it", ShadowSpeechRecognizer.getLatestSpeechRecognizer());

        ShadowDialog.reset();
        Message next = message();
        next.id = 42;
        tap(next);
        assertNull("said once", ShadowDialog.getLatestDialog());
        assertEquals("be there at six", under(next).body);

        VoiceTextStore.restartForTests();
        VoiceTextStore.load(() -> {});
        settle();
        assertEquals("still told apart after a restart", new VoiceText.Shown("Read by your AI service", "be there at six"), under(message));
    }

    @Test @Config(sdk = 30)
    public void theServiceReadsOnAnyAndroidAndNeedsNoMicrophone() throws Exception {
        Shadows.shadowOf(RuntimeEnvironment.getApplication()).denyPermissions(Manifest.permission.RECORD_AUDIO);
        byService("hears-1", "200 OK", "{\"text\":\"hello\"}");
        told();
        tap(message());
        assertEquals("hello", under(message()).body);
    }

    @Test public void aServiceWithoutAVoiceModelSaysWhatsMissingAndTheresNoQuietSwap() throws Exception {
        byService("", "200 OK", "{\"text\":\"hello\"}");
        tap(message());
        assertEquals("Add a voice model to your service in settings", ShadowToast.getTextOfLatestToast());
        assertNull(under(message()));
        assertEquals(0, service.seen.size());
        assertNull(ShadowSpeechRecognizer.getLatestSpeechRecognizer());
    }

    @Test public void whatMayNotLeaveThePhoneIsReadOnIt() throws Exception {
        byService("hears-1", "200 OK", "{\"text\":\"it left\"}");
        told();
        Settings.MESSAGE_MENU_COPY_PROTECTED.save(true);
        voiceFile(4800);
        List<Message> kept = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            Message message = message();
            message.id = 60 + i;
            kept.add(message);
        }
        kept.get(0).secret = true;
        kept.get(1).restricted = true;
        ((Owner) kept.get(2).messageOwner).media.ttl_seconds = Integer.MAX_VALUE;
        kept.get(3).messageOwner = new Object();
        kept.get(4).messageOwner = null;
        for (Message message : kept) {
            tap(message);
            assertEquals(message.id + "", "Reading on this phone...", under(message).head);
            tap(message);
            assertNull(under(message));
        }
        assertEquals(0, service.seen.size());
        assertNull(ShadowDialog.getLatestDialog());
        tap(message());
        assertEquals("any other one goes", "it left", under(message()).body);
    }

    @Test public void withTheSwitchOffPausedOrInABuildWithoutAskAssistantThePhoneReads() throws Exception {
        byService("hears-1", "200 OK", "{\"text\":\"it left\"}");
        told();
        voiceFile(4800);
        Message message = message();
        Settings.READ_AS_TEXT_SERVICE.save(false);
        tap(message);
        assertEquals("Reading on this phone...", under(message).head);
        tap(message);
        Settings.READ_AS_TEXT_SERVICE.save(true);
        PatchFamilyForTests.installed(PatchFamily.Capability.READ_AS_TEXT);
        tap(message);
        assertEquals("Reading on this phone...", under(message).head);
        tap(message);
        PatchFamilyForTests.installed(PatchFamily.Capability.READ_AS_TEXT, PatchFamily.Capability.ASSISTANT);
        PauseForTests.pause(HushTelegramPause.Reason.CRASH_LOOP);
        Menu.selected = message;
        VoiceText.tapped(RuntimeEnvironment.getApplication(), message);
        settle();
        assertEquals(0, service.seen.size());
    }

    @Test public void ofARoundVideoOnlyTheSoundGoes() throws Exception {
        byService("hears-1", "200 OK", "{\"text\":\"look at this\"}");
        told();
        Files.write(voice.toPath(), "the picture and the sound".getBytes(StandardCharsets.US_ASCII));
        voiceFile(48000);
        Message round = message();
        round.kind = VoiceText.ROUND;
        tap(round);
        assertEquals("look at this", under(round).body);
        LocalServiceForTests.Request request = service.seen.get(0);
        assertTrue(request.body.contains("filename=\"voice.wav\"\r\nContent-Type: audio/wav\r\n\r\nRIFF"));
        assertTrue(request.body.contains("WAVEfmt "));
        assertFalse(request.body.contains("the picture"));
        int length = Integer.parseInt(request.header("Content-Length"));
        assertEquals("a second of 16-bit sound at 16 kHz, and the form around it", 32_000, length, 700);
    }

    @Test public void whatTheServiceCouldntReadIsSaidUnderTheMessageAndNotKept() throws Exception {
        String[][] answers = {
                {"400 Bad Request", "{}", "The service answered with error 400. It may not read voice messages."},
                {"200 OK", "{\"text\":\" \"}", "No words found."},
                {"200 OK", "{}", "No answer came back. Try again."},
        };
        for (String[] each : answers) {
            byService("hears-1", each[0], each[1]);
            told();
            tap(message());
            assertEquals(new VoiceText.Shown(null, each[2]), under(message()));
            assertNull(VoiceTextStore.text(VoiceText.key(message())));
            restore();
            setUp();
        }
        byService("hears-1", "200 OK", "{\"text\":\"hello\"}");
        told();
        Files.write(voice.toPath(), new byte[] {1, 2, 3});
        tap(message());
        assertEquals("no sound in the file", "Couldn't read this message. Try again.", under(message()).body);
        assertEquals(0, service.seen.size());
    }

    @Test public void aSecondTapStopsTheServiceToo() throws Exception {
        byService("hears-1", "200 OK", "{\"text\":\"never mind\"}");
        told();
        List<Runnable> held = new ArrayList<>();
        Assistant.work = held::add;
        Message message = message();
        tap(message);
        assertEquals(new VoiceText.Shown("Your AI service is reading...", null), under(message));
        assertEquals("Stop reading", VoiceText.label(message));
        tap(message);
        assertNull(under(message));
        assertEquals(1, held.size());
        held.get(0).run();
        settle();
        assertEquals("stopped before it went", 0, service.seen.size());
        assertNull(under(message));
    }

    @Test public void theOptionsNameTheServiceAndHaveNoLanguage() throws Exception {
        byService("hears-1", "200 OK", "{\"text\":\"hello\"}");
        told();
        Message message = message();
        tap(message);
        tap(message);
        assertNull("the service hears which language it is", find(dialog(), "Language"));
        choose("Read again");
        assertEquals(2, service.seen.size());
        tap(message);
        choose("Open text");
        assertNotNull(find(dialog(), "Read by your AI service"));
        ShadowDialog.getLatestDialog().dismiss();
        Settings.READ_AS_TEXT_SERVICE.save(false);
        assertEquals("a text keeps saying who read it", "Read by your AI service", under(message).head);
        tap(message);
        assertNotNull(find(dialog(), "Language"));
    }
}
