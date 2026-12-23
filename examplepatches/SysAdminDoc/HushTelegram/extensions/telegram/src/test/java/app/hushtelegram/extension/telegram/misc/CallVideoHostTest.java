/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.telegram.tgnet.TLRPC;
import org.webrtc.VideoFrame;
import org.webrtc.VideoSink;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import app.hushtelegram.extension.shared.SettingsContextRule;

/** The part of Telegram's call a recording reads its videos from, on stand-ins with Telegram's names. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class CallVideoHostTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    public static final class Video {
        public TLRPC.GroupCallParticipant participant;
        public boolean presentation;

        Video(TLRPC.GroupCallParticipant participant, boolean presentation) {
            this.participant = participant;
            this.presentation = presentation;
        }
    }

    public static final class Group {
        public final ArrayList<Video> visibleVideoParticipants = new ArrayList<>();
        public Video rtmpStreamParticipant;
        public Video videoNotAvailableParticipant;
    }

    public static final class Remote {
        final List<VideoSink> extras = new ArrayList<>();

        void addExtra(VideoSink sink) {
            extras.add(sink);
        }

        void removeExtra(VideoSink sink) {
            extras.remove(sink);
        }
    }

    public static final class Service {
        public Group groupCall;
        public Object privateCall;
        public boolean isRtmpStream;
        private final Remote[] remoteSink = {new Remote(), new Remote()};
        int videoState;
        final List<String> asked = new ArrayList<>();
        VideoSink added;

        public int getAccount() {
            return 0;
        }

        public int getRemoteVideoState() {
            return videoState;
        }

        public boolean addExtraRemoteSink(TLRPC.GroupCallParticipant participant, boolean presentation, VideoSink sink) {
            asked.add("add " + participant.videoEndpoint + " " + presentation);
            added = sink;
            return participant.videoEndpoint != null;
        }

        public void removeExtraRemoteSink(TLRPC.GroupCallParticipant participant, boolean presentation, VideoSink sink) {
            assertSame(added, sink);
            asked.add("remove " + participant.videoEndpoint + " " + presentation);
        }
    }

    private final CallVideoHost host = new CallVideoHost();
    private final Service service = new Service();

    private static TLRPC.GroupCallParticipant someone(String camera, String screen) {
        TLRPC.GroupCallParticipant someone = new TLRPC.GroupCallParticipant();
        someone.videoEndpoint = camera;
        someone.presentationEndpoint = screen;
        return someone;
    }

    private String live() throws Exception {
        List<String> all = new ArrayList<>();
        for (CallVideo.Source source : host.live(service)) all.add(source.key + (source.screen ? " screen" : ""));
        return String.join(", ", all);
    }

    @Test public void aVoiceChatsVideosAreEveryoneElsesCamerasAndScreensOnce() throws Exception {
        service.groupCall = new Group();
        assertEquals("", live());
        TLRPC.GroupCallParticipant alex = someone("alex", "alex slides");
        TLRPC.GroupCallParticipant me = someone("me", "my slides");
        me.self = true;
        Video full = new Video(someone("full", null), false);
        service.groupCall.videoNotAvailableParticipant = full;
        Collections.addAll(service.groupCall.visibleVideoParticipants, new Video(alex, true), new Video(alex, false), new Video(me, false),
                new Video(me, true), full, new Video(someone(null, "screen only"), false), new Video(alex, false));
        assertEquals("alex slides screen, alex", live());
        assertSame(alex, host.live(service).get(0).participant);
    }

    @Test public void aStreamsPictureIsItsOneVideo() throws Exception {
        service.groupCall = new Group();
        service.groupCall.rtmpStreamParticipant = new Video(someone("unified", null), false);
        assertEquals("not a stream", "", live());
        service.isRtmpStream = true;
        assertEquals("unified", live());
        service.groupCall.visibleVideoParticipants.add(service.groupCall.rtmpStreamParticipant);
        assertEquals("unified", live());
    }

    @Test public void aPrivateCallsVideoIsTheOtherPersonsWhileItsOn() throws Exception {
        assertEquals("no call yet", "", live());
        service.privateCall = new Object();
        for (int state = 0; state < 2; state++) {
            service.videoState = state;
            assertEquals("off or paused", "", live());
        }
        service.videoState = 2;
        assertEquals(CallVideoHost.PRIVATE, live());
        CallVideo.Source source = host.live(service).get(0);
        Object sink = host.sink(frame -> { });
        assertTrue(host.add(service, source, sink));
        assertEquals(Collections.singletonList(sink), service.remoteSink[0].extras);
        assertTrue("the screen this phone shares isn't touched", service.remoteSink[1].extras.isEmpty());
        host.remove(service, source, sink);
        assertTrue(service.remoteSink[0].extras.isEmpty());
        assertTrue(service.asked.isEmpty());
    }

    @Test public void aVideoIsAskedForAndGivenBackTheWayTelegramsFloatingWindowDoes() throws Exception {
        TLRPC.GroupCallParticipant alex = someone("alex", null);
        CallVideo.Source source = new CallVideo.Source("alex", "", false, alex);
        Object sink = host.sink(frame -> { });
        assertTrue(host.add(service, source, sink));
        host.remove(service, source, sink);
        assertEquals(java.util.Arrays.asList("add alex false", "remove alex false"), service.asked);
        // Turned off since: Telegram has nothing left to find it by, so it isn't asked.
        alex.videoEndpoint = null;
        assertFalse(host.add(service, source, sink));
        service.asked.clear();
        host.remove(service, source, sink);
        assertTrue(service.asked.isEmpty());
    }

    @Test public void theReceiverHandsOnEveryFrameAndIsOnlyEqualToItself() throws Exception {
        List<Object> frames = new ArrayList<>();
        VideoSink sink = (VideoSink) host.sink(frames::add);
        VideoFrame frame = new VideoFrame(640, 360);
        sink.onFrame(frame);
        assertEquals(Collections.singletonList(frame), frames);
        assertEquals(sink, sink);
        assertNotEquals(sink, host.sink(frames::add));
        assertEquals(System.identityHashCode(sink), sink.hashCode());
        assertTrue(new ArrayList<>(Collections.singletonList(sink)).contains(sink));
        assertEquals("HushTelegram call video", String.valueOf(sink));
        host.retain(frame);
        assertEquals(2, frame.holds);
        host.release(frame);
        assertEquals(1, frame.holds);
        assertEquals(640, host.width(frame));
        assertEquals(360, host.height(frame));
    }
}
