/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import android.os.Looper;

import androidx.annotation.Nullable;

import java.lang.reflect.Array;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Telegram's side of a call's video for {@link CallVideo}: which videos are live, and a receiver of
 * our own beside the screen's. A voice chat's or stream's videos are asked for with VoIPService's
 * {@code addExtraRemoteSink}, which Telegram's floating window uses, and a private call's with the
 * same list of extra receivers on its one video. Neither touches what the call screen shows.
 */
final class CallVideoHost implements CallVideo.Host, CallFilm.Frames {
    private static final String SERVICE = "org.telegram.messenger.voip.VoIPService";
    private static final String CAPTURER = "org.telegram.messenger.voip.VideoCapturerDevice";
    private static final String CONTROLLER = "org.telegram.messenger.MessagesController";
    private static final String PARTICIPANT = "org.telegram.tgnet.TLRPC$GroupCallParticipant";
    private static final String SINK = "org.webrtc.VideoSink";
    private static final String FRAME = "org.webrtc.VideoFrame";
    /** VoIPService.VIDEO_STATE_ACTIVE. */
    private static final int ACTIVE = 2;
    /** The key of a private call's video, which has no name of its own. */
    static final String PRIVATE = "private";

    @Nullable private Method retain;
    @Nullable private Method release;
    @Nullable private Method width;
    @Nullable private Method height;

    private static Class<?> type(String name) throws ClassNotFoundException {
        return Class.forName(name, false, CallVideoHost.class.getClassLoader());
    }

    @Override @Nullable public Object service() throws ReflectiveOperationException {
        return HostNames.method(type(SERVICE), "getSharedInstance").invoke(null);
    }

    @Override public List<CallVideo.Source> live(Object service) throws ReflectiveOperationException {
        List<CallVideo.Source> live = new ArrayList<>();
        int account = ((Number) HostNames.method(service.getClass(), "getAccount").invoke(service)).intValue();
        Object group = CallPeer.read(service, "groupCall");
        if (group == null) {
            Object call = CallPeer.read(service, "privateCall");
            int state = ((Number) HostNames.method(service.getClass(), "getRemoteVideoState").invoke(service)).intValue();
            if (call != null && state == ACTIVE) live.add(new CallVideo.Source(PRIVATE, "", false, null));
            return live;
        }
        Object shown = CallPeer.read(group, "visibleVideoParticipants");
        Object none = CallPeer.read(group, "videoNotAvailableParticipant");
        if (shown instanceof List) {
            // Telegram's own list, changed on this same thread.
            for (Object video : (List<?>) shown) if (video != none) add(live, video, account);
        }
        if (Boolean.TRUE.equals(CallPeer.read(service, "isRtmpStream"))) add(live, CallPeer.read(group, "rtmpStreamParticipant"), account);
        return live;
    }

    /** Someone else's camera or screen that's on, once. */
    private static void add(List<CallVideo.Source> live, @Nullable Object video, int account) {
        if (video == null) return;
        Object participant = CallPeer.read(video, "participant");
        if (participant == null || Boolean.TRUE.equals(CallPeer.read(participant, "self"))) return;
        boolean screen = Boolean.TRUE.equals(CallPeer.read(video, "presentation"));
        String key = CallVideo.key(participant, screen);
        if (key == null) return;
        for (CallVideo.Source known : live) if (known.key.equals(key)) return;
        live.add(new CallVideo.Source(key, name(CallPeer.read(participant, "peer"), account), screen, participant));
    }

    /** The person's name, or the group's or channel's for whoever speaks as one. Empty when Telegram hasn't loaded them. */
    private static String name(@Nullable Object peer, int account) {
        try {
            if (peer == null) return "";
            Object controller = HostNames.method(type(CONTROLLER), "getInstance", int.class).invoke(null, account);
            long user = CallPeer.number(CallPeer.read(peer, "user_id"));
            if (user != 0) {
                Object person = HostNames.method(controller.getClass(), "getUser", Long.class).invoke(controller, user);
                String name = person == null ? null : CallPeer.name(person);
                return name == null ? "" : name;
            }
            long chat = CallPeer.number(CallPeer.read(peer, "channel_id"));
            if (chat == 0) chat = CallPeer.number(CallPeer.read(peer, "chat_id"));
            Object group = HostNames.method(controller.getClass(), "getChat", Long.class).invoke(controller, chat);
            String title = group == null ? null : CallPeer.text(CallPeer.read(group, "title"));
            return title == null ? "" : title;
        } catch (ReflectiveOperationException | RuntimeException unnamed) {
            return "";
        }
    }

    @Override public Object sink(Consumer<Object> taker) throws ReflectiveOperationException {
        Class<?> sink = type(SINK);
        InvocationHandler handler = (proxy, method, arguments) -> {
            switch (method.getName()) {
                case "onFrame":
                    taker.accept(arguments[0]);
                    return null;
                case "equals":
                    return proxy == arguments[0];
                case "hashCode":
                    return System.identityHashCode(proxy);
                case "toString":
                    return "HushTelegram call video";
                default:
                    return null;
            }
        };
        return Proxy.newProxyInstance(sink.getClassLoader(), new Class<?>[]{sink}, handler);
    }

    @Override public boolean add(Object service, CallVideo.Source source, Object sink) throws ReflectiveOperationException {
        if (source.participant == null) return extra(service, "addExtra", sink);
        return Boolean.TRUE.equals(HostNames.method(service.getClass(), "addExtraRemoteSink", type(PARTICIPANT), boolean.class, type(SINK))
                .invoke(service, source.participant, source.screen, sink));
    }

    @Override public void remove(Object service, CallVideo.Source source, Object sink) throws ReflectiveOperationException {
        if (source.participant == null) {
            extra(service, "removeExtra", sink);
        } else if (source.key.equals(CallVideo.key(source.participant, source.screen))) {
            // One that's been turned off has no name to be found by, and Telegram drops it with the call.
            HostNames.method(service.getClass(), "removeExtraRemoteSink", type(PARTICIPANT), boolean.class, type(SINK))
                    .invoke(service, source.participant, source.screen, sink);
        }
    }

    /** The private call's one video, the first of VoIPService's two. */
    private static boolean extra(Object service, String change, Object sink) throws ReflectiveOperationException {
        Object remotes = CallPeer.read(service, "remoteSink");
        Object remote = remotes == null || Array.getLength(remotes) == 0 ? null : Array.get(remotes, 0);
        if (remote == null) return false;
        Method method = HostNames.declaredMethod(remote.getClass(), change, type(SINK));
        method.setAccessible(true);
        method.invoke(remote, sink);
        return true;
    }

    /** The graphics context the frames' textures belong to. Telegram makes it on the main thread, the first time it's asked for. */
    @Override public Object graphics() throws ReflectiveOperationException {
        if (Looper.myLooper() != Looper.getMainLooper()) throw new IllegalStateException("Asked off the main thread");
        Object base = HostNames.method(type(CAPTURER), "getEglBase").invoke(null);
        Object context = type("org.webrtc.EglBase").getMethod("getEglBaseContext").invoke(base);
        // WebRTC falls back to the older kind of context only where this one is missing, before Android 4.3.
        return type("org.webrtc.EglBase14$Context").getMethod("getRawContext").invoke(context);
    }

    @Override public void retain(Object frame) throws ReflectiveOperationException {
        if (retain == null) retain = type(FRAME).getMethod("retain");
        retain.invoke(frame);
    }

    @Override public void release(Object frame) throws ReflectiveOperationException {
        if (release == null) release = type(FRAME).getMethod("release");
        release.invoke(frame);
    }

    @Override public int width(Object frame) throws ReflectiveOperationException {
        if (width == null) width = type(FRAME).getMethod("getRotatedWidth");
        return (Integer) width.invoke(frame);
    }

    @Override public int height(Object frame) throws ReflectiveOperationException {
        if (height == null) height = type(FRAME).getMethod("getRotatedHeight");
        return (Integer) height.invoke(frame);
    }
}
