package app.hushmessenger.extension;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.media.AudioFormat;
import android.media.AudioManager;
import android.media.AudioTrack;
import android.os.Looper;
import android.widget.FrameLayout;
import android.widget.TextView;
import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.channels.FileChannel;
import java.nio.file.StandardOpenOption;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BooleanSupplier;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.android.controller.ServiceController;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowActivity;
import org.robolectric.shadows.ShadowSystemClock;
import org.robolectric.shadows.ShadowToast;
import static org.junit.Assert.*;
import static org.robolectric.Shadows.shadowOf;

/** #411: Record the screen too, the picture half of Record calls, and how every way it can go leaves the call's sound. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 36)
public class CallVideoTest {
    /** Every file a recording opens, by name, and whether it was kept. */
    private final class Files implements CallRecording.Store {
        final List<String> opened = Collections.synchronizedList(new ArrayList<>());
        final Map<String, Boolean> kept = new ConcurrentHashMap<>();

        @Override public CallRecording.Target open(Context context, String name) throws IOException {
            opened.add(name);
            File file = File.createTempFile("call", name.substring(name.lastIndexOf('.')));
            made.add(file);
            FileChannel channel = FileChannel.open(file.toPath(), StandardOpenOption.READ, StandardOpenOption.WRITE);
            return new CallRecording.Target() {
                @Override public FileChannel channel() {
                    return channel;
                }

                @Override public void close(boolean keep) throws IOException {
                    channel.close();
                    kept.put(name, keep);
                }
            };
        }

        String named(String extension) {
            synchronized (opened) {
                for (String name : opened) if (name.endsWith("." + extension)) return name;
            }
            return null;
        }
    }

    /** Stands in for Android's encoders, muxer and screen capture, none of which run here. */
    private static final class Pipeline implements CallVideo.Pipeline {
        final List<Boolean> holds = Collections.synchronizedList(new ArrayList<>());
        volatile long soundBytes;
        volatile int pictures;
        volatile int result;
        volatile Intent consent;
        volatile CallRecording.Target file;
        volatile CallVideo.Owner owner;
        volatile boolean finished;
        volatile boolean released;
        volatile RuntimeException refusePicture;
        volatile IOException refuseFinish;

        @Override public void sound(long at, ByteBuffer samples) {
            soundBytes += samples.remaining();
        }

        @Override public void picture(Context service, int result, Intent consent, CallRecording.Target file, CallVideo.Owner owner) {
            if (refusePicture != null) throw refusePicture;
            pictures++;
            this.result = result;
            this.consent = consent;
            this.file = file;
            this.owner = owner;
        }

        @Override public void hold(boolean held) {
            holds.add(held);
        }

        @Override public void finish() throws IOException {
            if (refuseFinish != null) throw refuseFinish;
            finished = true;
        }

        @Override public void release() {
            released = true;
        }
    }

    private final List<File> made = new ArrayList<>();
    private Files files;
    private Pipeline pipeline;
    private int pipelinesMade;
    private AudioTrack speaker;
    private ActivityController<Activity> screen;
    private ActivityController<CallVideoConsent> consent;
    private ServiceController<CallVideoService> service;

    @Before public void reset() {
        Settings.initialize(RuntimeEnvironment.getApplication());
        Settings.preferences.edit().clear().commit();
        Settings.activeAt.clear();
        Settings.hookErrors.clear();
        CrashGuard.resetForTests();
        CallRecording.resetForTests();
        files = new Files();
        CallRecording.store = files;
        pipeline = new Pipeline();
        CallVideo.pipelines = channels -> {
            pipelinesMade++;
            return pipeline;
        };
        shadowOf(RuntimeEnvironment.getApplication()).grantPermissions(Manifest.permission.POST_NOTIFICATIONS);
        speaker = new AudioTrack(AudioManager.STREAM_VOICE_CALL, 16000, AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_16BIT, 640, AudioTrack.MODE_STREAM);
        CallRecording.register(RuntimeEnvironment.getApplication());
    }

    @After public void tidy() {
        if (consent != null && !consent.get().isDestroyed()) consent.pause().stop().destroy();
        if (service != null) service.destroy();
        if (screen != null) screen.pause().stop().destroy();
        idle();
        CallRecording.resetForTests();
        for (File file : made) file.delete();
    }

    private static void idle() {
        shadowOf(Looper.getMainLooper()).idle();
    }

    private static void waitFor(BooleanSupplier condition) throws InterruptedException {
        for (int tries = 0; tries < 500 && !condition.getAsBoolean(); tries++) Thread.sleep(10);
        assertTrue(condition.getAsBoolean());
    }

    private void on(boolean video) {
        Settings.preferences.edit().putBoolean(CallRecording.KEY, true).putBoolean(CallRecordings.VIDEO, video).commit();
    }

    private void open() {
        screen = Robolectric.buildActivity(Activity.class).setup();
        idle();
    }

    private void callStarts() {
        CallRecording.playoutStarted();
        idle();
    }

    private void callEnds() {
        CallRecording.playoutStopped();
        idle();
    }

    private TextView byTag(String tag) {
        FrameLayout content = screen.get().findViewById(android.R.id.content);
        return content.findViewWithTag(tag);
    }

    private void record() throws InterruptedException {
        byTag("call_recording_pill").performClick();
        waitFor(CallRecording::listening);
    }

    private static ByteBuffer frame(short value) {
        ByteBuffer buffer = ByteBuffer.allocateDirect(320).order(ByteOrder.nativeOrder());
        for (int i = 0; i < 160; i++) buffer.putShort(i * 2, value);
        return buffer;
    }

    /** A second of the far side, so the sound file has something in it. */
    private void theySpeak() {
        ShadowSystemClock.advanceBy(Duration.ofSeconds(1));
        CallRecording.heard(speaker, frame((short) 500), 320);
    }

    /** Waits until every file the recording opened is closed and Messenger's screen has heard about it. */
    private void finished() throws InterruptedException {
        waitFor(() -> !files.opened.isEmpty() && files.kept.size() == files.opened.size());
        for (int tries = 0; tries < 50; tries++) {
            Thread.sleep(10);
            idle();
        }
    }

    /** The screen Record calls started to ask Android, or null. */
    private Intent asked() {
        Intent started = shadowOf(RuntimeEnvironment.getApplication()).getNextStartedActivity();
        while (started != null && (started.getComponent() == null
            || !CallVideoConsent.class.getName().equals(started.getComponent().getClassName())))
            started = shadowOf(RuntimeEnvironment.getApplication()).getNextStartedActivity();
        return started;
    }

    /** Opens the question screen Record calls started, and answers Android's own question with [result]. */
    private void answer(int result, Intent token) {
        Intent ask = asked();
        assertNotNull("Record calls asked to record the screen", ask);
        consent = Robolectric.buildActivity(CallVideoConsent.class, ask).setup();
        ShadowActivity.IntentForResult question = shadowOf(consent.get()).getNextStartedActivityForResult();
        assertNotNull("The question screen asked Android", question);
        shadowOf(consent.get()).receiveResult(question.intent, result, token);
        idle();
        assertTrue("It goes once it has its answer", consent.get().isFinishing());
    }

    /** Starts the screen capture service the way Android would, once it's been asked for. */
    private void serviceStarts() {
        Intent started = shadowOf(RuntimeEnvironment.getApplication()).getNextStartedService();
        assertNotNull("The capture service was started", started);
        assertEquals(CallVideoService.class.getName(), started.getComponent().getClassName());
        service = Robolectric.buildService(CallVideoService.class, started).create().startCommand(0, 1);
        idle();
    }

    @Test public void withTheChoiceOffNothingIsAskedAndTheCallIsSoundAsBefore() throws Exception {
        on(false);
        open();
        callStarts();
        record();
        assertNull(asked());
        assertEquals(0, pipelinesMade);
        theySpeak();
        callEnds();
        finished();
        assertEquals(1, files.opened.size());
        assertTrue(files.named("wav") != null && files.kept.get(files.named("wav")));
    }

    @Test public void theChoiceIsOffToStartWithAndFollowsPauseAndSafeMode() {
        assertFalse(CallVideo.wanted());
        on(true);
        assertTrue(CallVideo.wanted());
        Settings.preferences.edit().putBoolean("paused", true).commit();
        assertFalse("Paused, nothing is asked", CallVideo.wanted());
        Settings.preferences.edit().putBoolean("paused", false).putBoolean(CallRecording.KEY, false).commit();
        assertFalse("Record calls off takes the screen with it", CallVideo.wanted());
        on(true);
        Settings.preferences.edit().putBoolean("safe_mode", true).commit();
        CrashGuard.resetForTests();
        CrashGuard.onProcessStart(RuntimeEnvironment.getApplication());
        assertFalse("Safe mode asks nothing either", CallVideo.wanted());
        CrashGuard.resetForTests();
    }

    @Test public void sayingYesPutsTheCallIntoOneVideoAndTheSoundFileGoes() throws Exception {
        on(true);
        open();
        callStarts();
        record();
        Intent token = new Intent("capture.token");
        answer(Activity.RESULT_OK, token);
        serviceStarts();
        assertEquals(ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION, service.get().getForegroundServiceType());
        assertNotNull(shadowOf(service.get()).getLastForegroundNotification());
        assertEquals("The picture starts from Android's answer", 1, pipeline.pictures);
        assertEquals(Activity.RESULT_OK, pipeline.result);
        assertSame(token, pipeline.consent);
        String sound = files.named("wav");
        assertEquals("The video has the sound file's name", sound.replace(".wav", ".mp4"), files.named("mp4"));

        theySpeak();
        callEnds();
        finished();
        assertTrue("The same mix went into the video", pipeline.soundBytes > 0);
        assertTrue(pipeline.finished);
        assertTrue(pipeline.released);
        assertTrue("The video is kept", files.kept.get(files.named("mp4")));
        assertFalse("The sound file is in the video, so it goes", files.kept.get(sound));
        assertTrue("The capture service stops with the recording", shadowOf(service.get()).isStoppedBySelf());
        assertEquals("Call saved to " + CallRecording.SharedVideo.folder(), ShadowToast.getTextOfLatestToast());
        assertTrue(Settings.hookErrors.isEmpty());
    }

    @Test public void sayingNoRecordsSoundOnlyAndIsNoFailure() throws Exception {
        on(true);
        open();
        callStarts();
        record();
        answer(Activity.RESULT_CANCELED, null);
        assertNull("Nothing is started to capture", shadowOf(RuntimeEnvironment.getApplication()).getNextStartedService());
        assertTrue(pipeline.released);
        theySpeak();
        callEnds();
        finished();
        assertNull("No video file is made", files.named("mp4"));
        assertTrue(files.kept.get(files.named("wav")));
        assertEquals("Call saved to " + CallRecording.SharedAudio.folder(), ShadowToast.getTextOfLatestToast());
        assertTrue("A no is the person's call, not a failure", Settings.hookErrors.isEmpty());
    }

    @Test public void closingTheQuestionUnansweredIsANoToo() throws Exception {
        on(true);
        open();
        callStarts();
        record();
        consent = Robolectric.buildActivity(CallVideoConsent.class, asked()).setup();
        consent.pause().stop().destroy();
        idle();
        assertNull(shadowOf(RuntimeEnvironment.getApplication()).getNextStartedService());
        assertTrue(pipeline.released);
        theySpeak();
        callEnds();
        finished();
        assertTrue(files.kept.get(files.named("wav")));
    }

    @Test public void aPictureThatWontStartFallsBackToTheSoundFileAndSaysWhy() throws Exception {
        on(true);
        open();
        callStarts();
        record();
        pipeline.refusePicture = new IllegalStateException("no encoder");
        answer(Activity.RESULT_OK, new Intent("capture.token"));
        serviceStarts();
        assertTrue("The failure is written down", Settings.hookErrors.containsKey(CallRecording.KEY));
        assertTrue(shadowOf(service.get()).isStoppedBySelf());
        assertTrue(pipeline.released);
        theySpeak();
        callEnds();
        finished();
        String video = files.named("mp4");
        assertTrue("A video that was opened is taken away again", video == null || !files.kept.get(video));
        assertTrue(files.kept.get(files.named("wav")));
        assertEquals("Call saved to " + CallRecording.SharedAudio.folder(), ShadowToast.getTextOfLatestToast());
    }

    @Test public void aVideoThatWontFinishFallsBackToTheSoundFileAndSaysWhy() throws Exception {
        on(true);
        open();
        callStarts();
        record();
        answer(Activity.RESULT_OK, new Intent("capture.token"));
        serviceStarts();
        pipeline.refuseFinish = new IOException("no picture came");
        theySpeak();
        callEnds();
        finished();
        assertTrue(Settings.hookErrors.containsKey(CallRecording.KEY));
        assertFalse(files.kept.get(files.named("mp4")));
        assertTrue(files.kept.get(files.named("wav")));
        assertTrue(shadowOf(service.get()).isStoppedBySelf());
        assertTrue(pipeline.released);
    }

    @Test public void aPictureThatBreaksDuringTheCallFallsBackStraightAway() throws Exception {
        on(true);
        open();
        callStarts();
        record();
        answer(Activity.RESULT_OK, new Intent("capture.token"));
        serviceStarts();
        pipeline.owner.broke("Couldn't record the call's screen", new IllegalStateException("encoder died"));
        idle();
        assertTrue(Settings.hookErrors.containsKey(CallRecording.KEY));
        assertTrue("The capture stops then and there", shadowOf(service.get()).isStoppedBySelf());
        assertTrue(pipeline.released);
        assertTrue("The sound carries on", CallRecording.listening());
        theySpeak();
        callEnds();
        finished();
        assertFalse(pipeline.finished);
        assertFalse(files.kept.get(files.named("mp4")));
        assertTrue(files.kept.get(files.named("wav")));
    }

    @Test public void stoppingTheRecordingByHandStopsTheScreenToo() throws Exception {
        on(true);
        open();
        callStarts();
        record();
        answer(Activity.RESULT_OK, new Intent("capture.token"));
        serviceStarts();
        theySpeak();
        byTag("call_recording_pill").performClick();
        finished();
        assertTrue(pipeline.finished);
        assertTrue(files.kept.get(files.named("mp4")));
        assertTrue(shadowOf(service.get()).isStoppedBySelf());
        assertTrue("The call is still up", CallRecording.listening() || byTag("call_recording_pill") != null);
    }

    @Test public void anAnswerAfterTheRecordingEndedStartsNothing() throws Exception {
        on(true);
        open();
        callStarts();
        record();
        Intent ask = asked();
        theySpeak();
        callEnds();
        finished();
        consent = Robolectric.buildActivity(CallVideoConsent.class, ask).setup();
        ShadowActivity.IntentForResult question = shadowOf(consent.get()).getNextStartedActivityForResult();
        if (question != null) shadowOf(consent.get()).receiveResult(question.intent, Activity.RESULT_OK, new Intent("late"));
        idle();
        Intent started = shadowOf(RuntimeEnvironment.getApplication()).getNextStartedService();
        if (started != null) {
            service = Robolectric.buildService(CallVideoService.class, started).create().startCommand(0, 1);
            idle();
            assertTrue("A late answer lets go straight away", shadowOf(service.get()).isStoppedBySelf());
        }
        assertEquals(0, pipeline.pictures);
        assertNull(files.named("mp4"));
    }

    @Test public void holdingTheRecordingHoldsThePicture() throws Exception {
        on(true);
        open();
        callStarts();
        record();
        answer(Activity.RESULT_OK, new Intent("capture.token"));
        serviceStarts();
        idle();
        byTag("call_recording_pause").performClick();
        idle();
        byTag("call_recording_pause").performClick();
        idle();
        assertEquals(java.util.Arrays.asList(true, false), pipeline.holds);
        callEnds();
        finished();
    }

    @Test public void everyCallAsksOnItsOwnAsItStarts() throws Exception {
        on(true);
        Settings.preferences.edit().putString(CallRecordings.SCOPE, CallRecordings.ALL).commit();
        open();
        callStarts();
        waitFor(CallRecording::listening);
        answer(Activity.RESULT_OK, new Intent("capture.token"));
        serviceStarts();
        assertEquals(1, pipeline.pictures);
        theySpeak();
        callEnds();
        finished();
        assertTrue(files.kept.get(files.named("mp4")));
    }

    @Test public void withNoScreenInFrontToAskFromACallThatStartsItselfIsSoundOnly() throws Exception {
        on(true);
        Settings.preferences.edit().putString(CallRecordings.SCOPE, CallRecordings.ALL).commit();
        callStarts();
        waitFor(CallRecording::listening);
        assertNull(asked());
        assertEquals(0, pipelinesMade);
        theySpeak();
        callEnds();
        finished();
        assertTrue(files.kept.get(files.named("wav")));
        assertTrue(Settings.hookErrors.isEmpty());
    }

    @Test public void theQuestionScreenGetsNoRecordButtonOfItsOwn() throws Exception {
        on(true);
        open();
        callStarts();
        record();
        consent = Robolectric.buildActivity(CallVideoConsent.class, asked()).setup();
        FrameLayout content = consent.get().findViewById(android.R.id.content);
        assertNull(content.findViewWithTag("call_recording_bar"));
        shadowOf(consent.get()).receiveResult(shadowOf(consent.get()).getNextStartedActivityForResult().intent, Activity.RESULT_CANCELED, null);
        idle();
        callEnds();
        finished();
    }

    @Test public void androidIsAskedForTheWholeScreenNotOneApp() throws Exception {
        on(true);
        open();
        callStarts();
        record();
        consent = Robolectric.buildActivity(CallVideoConsent.class, asked()).setup();
        ShadowActivity.IntentForResult question = shadowOf(consent.get()).getNextStartedActivityForResult();
        assertNotNull("The question screen asked Android", question);
        // One app's recording is black while its window is behind the call screen's (#426).
        android.os.Bundle extras = question.intent.getExtras();
        Object config = null;
        if (extras != null)
            for (String key : extras.keySet())
                if (extras.get(key) instanceof android.media.projection.MediaProjectionConfig) config = extras.get(key);
        assertEquals("Android's question offers only the whole screen",
            android.media.projection.MediaProjectionConfig.createConfigForDefaultDisplay(), config);
        shadowOf(consent.get()).receiveResult(question.intent, Activity.RESULT_CANCELED, null);
        idle();
        callEnds();
        finished();
    }

    @Test public void aVideoIsNamedLikeTheSoundFileAndSavedWithItsOwnType() {
        java.util.Date when = new java.util.Date(1793455533000L);
        String sound = CallRecording.name(when, "Alex Kim");
        String video = CallRecording.name(when, "Alex Kim", CallVideo.EXTENSION);
        assertTrue(video.startsWith(CallRecordings.PREFIX + "with Alex Kim "));
        assertEquals(sound.substring(0, sound.lastIndexOf('.')) + ".mp4", video);
        assertEquals("video/mp4", CallRecordings.mimeOf(video));
        assertEquals(CallRecordings.format().mime, CallRecordings.mimeOf(sound));
        assertEquals("Movies/" + CallRecording.FOLDER, CallRecording.SharedVideo.folder());
    }

    @Test public void soundAndPictureShareOneClockThatLeavesHoldsOut() {
        long[] none = {};
        assertEquals(0, CallVideo.into(500, 1000, none));
        assertEquals(0, CallVideo.into(1000, 1000, none));
        assertEquals(2500, CallVideo.into(3500, 1000, none));
        // Held from 2000 to 5000: a moment inside sits where the hold began, and later ones lose the three it took.
        long[] once = {2000, 5000};
        assertEquals(500, CallVideo.into(1500, 1000, once));
        assertEquals(1000, CallVideo.into(2000, 1000, once));
        assertEquals(1000, CallVideo.into(4000, 1000, once));
        assertEquals(1000, CallVideo.into(5000, 1000, once));
        assertEquals(1500, CallVideo.into(5500, 1000, once));
        // A hold still going ends nowhere yet.
        long[] going = {2000, 5000, 6000, Long.MAX_VALUE};
        assertEquals(2000, CallVideo.into(6000, 1000, going));
        assertEquals(2000, CallVideo.into(90_000, 1000, going));
        // The sound counts frames at 16 kHz, so frame 16000 is a second in.
        assertEquals(1_000_000, CallVideo.soundMicros(CallMix.RATE));
        assertEquals(20_000, CallVideo.soundMicros(320));
    }

    @Test public void theRecordingsClockAgreesWithTheOneTheSoundIsWrittenAgainst() {
        CallRecording.Session session = new CallRecording.Session(RuntimeEnvironment.getApplication(), null);
        ShadowSystemClock.advanceBy(Duration.ofSeconds(2));
        session.pause(true);
        ShadowSystemClock.advanceBy(Duration.ofSeconds(3));
        session.pause(false);
        ShadowSystemClock.advanceBy(Duration.ofSeconds(1));
        long now = android.os.SystemClock.elapsedRealtime();
        assertEquals(3000, session.elapsed());
        assertEquals(3_000_000, session.micros(now * 1000));
        assertEquals("Inside the hold, where it began", 2_000_000, session.micros((now - 2500) * 1000));
    }

    @Test public void eachTrackOnlyEverMovesForward() {
        assertEquals(10, CallVideo.after(10, 5));
        assertEquals(6, CallVideo.after(5, 5));
        assertEquals(6, CallVideo.after(3, 5));
        assertEquals(0, CallVideo.after(0, -1));
    }

    @Test public void thePictureIsTheScreenMadeSmallEnoughToEncode() {
        assertArrayEquals(new int[] {576, 1280}, CallVideo.size(1080, 2340));
        assertArrayEquals(new int[] {1280, 576}, CallVideo.size(2340, 1080));
        assertArrayEquals(new int[] {720, 1280}, CallVideo.size(720, 1280));
        assertArrayEquals("A small screen stays its size, in whole blocks", new int[] {96, 48}, CallVideo.size(100, 50));
        assertArrayEquals(new int[] {16, 16}, CallVideo.size(3, 3));
    }

    /**
     * A picked quality (#432) is the screen's short side, never bigger than the screen, at its own frames a second, and
     * H.265 only on a phone with an encoder for it. Automatic is the picture and the bits it always had.
     */
    @Test public void aPickedQualityTakesTheShortSideAndFramesAndH265OnlyWhereThePhoneCan() {
        assertEquals(0, CallRecordings.videoShortSide());
        assertEquals(30, CallRecordings.videoFramesPerSecond());
        assertArrayEquals(CallVideo.size(1080, 2340), CallVideo.size(1080, 2340, CallRecordings.videoShortSide()));
        assertEquals(CallVideo.bitRate(576, 1280), CallVideo.bitRate(576, 1280, 30, false));
        assertEquals(android.media.MediaFormat.MIMETYPE_VIDEO_AVC, CallVideo.codec());

        Settings.preferences.edit().putString(CallRecordings.VIDEO_QUALITY, "1080_60").putBoolean(CallRecordings.HEVC, true).commit();
        assertEquals(1080, CallRecordings.videoShortSide());
        assertEquals(60, CallRecordings.videoFramesPerSecond());
        assertArrayEquals(new int[] {720, 1552}, CallVideo.size(1080, 2340, 720));
        assertArrayEquals("Never bigger than the screen", new int[] {720, 1552}, CallVideo.size(720, 1560, 1080));
        assertEquals(2 * CallVideo.bitRate(576, 1280), CallVideo.bitRate(576, 1280, 60, false));
        assertEquals(CallVideo.bitRate(576, 1280) * 3 / 5, CallVideo.bitRate(576, 1280, 30, true));
        assertEquals("No H.265 encoder, so H.264", android.media.MediaFormat.MIMETYPE_VIDEO_AVC, CallVideo.codec());

        Settings.preferences.edit().putString(CallRecordings.VIDEO_QUALITY, "4320_120").commit();
        assertEquals("A quality nobody could have picked reads as Automatic", 0, CallRecordings.videoShortSide());
    }

    /** With an H.265 encoder on the phone, the switch picks it, and with the switch off the video stays H.264 (#432). */
    @Test public void withAnH265EncoderTheSwitchRecordsTheScreenAsH265() {
        // Android reads its list of encoders once, so the encoder goes in before anything asks for it.
        // Android works out the sizes an encoder takes from its levels, so it needs one: Main at 4.1 takes 1080p.
        android.media.MediaCodecInfo.CodecProfileLevel main = new android.media.MediaCodecInfo.CodecProfileLevel();
        main.profile = android.media.MediaCodecInfo.CodecProfileLevel.HEVCProfileMain;
        main.level = android.media.MediaCodecInfo.CodecProfileLevel.HEVCMainTierLevel41;
        org.robolectric.shadows.ShadowMediaCodecList.addCodec(org.robolectric.shadows.MediaCodecInfoBuilder.newBuilder()
            .setName("test.hevc.encoder").setIsEncoder(true)
            .setCapabilities(org.robolectric.shadows.MediaCodecInfoBuilder.CodecCapabilitiesBuilder.newBuilder()
                .setMediaFormat(android.media.MediaFormat.createVideoFormat(android.media.MediaFormat.MIMETYPE_VIDEO_HEVC, 1920, 1080))
                .setIsEncoder(true).setProfileLevels(new android.media.MediaCodecInfo.CodecProfileLevel[] {main})
                .setColorFormats(new int[] {android.media.MediaCodecInfo.CodecCapabilities.COLOR_FormatSurface}).build())
            .build());
        assertEquals(android.media.MediaFormat.MIMETYPE_VIDEO_AVC, CallVideo.codec());
        Settings.preferences.edit().putBoolean(CallRecordings.HEVC, true).commit();
        assertEquals(android.media.MediaFormat.MIMETYPE_VIDEO_HEVC, CallVideo.codec());
    }
}
