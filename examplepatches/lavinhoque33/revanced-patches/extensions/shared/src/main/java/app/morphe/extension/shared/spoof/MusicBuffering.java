/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavin33, 2026-12-04.
 * Modified by lavin33, 2026-12-04.
 */
package app.morphe.extension.shared.spoof;

import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;

import java.lang.ref.WeakReference;
import java.nio.ByteBuffer;
import java.util.ArrayList;

import app.morphe.extension.shared.patches.MediaHttpRequest;
import app.morphe.extension.shared.utils.Logger;

/** Observes native Music SABR polls. Only the selected player can confirm a stall. */
public final class MusicBuffering {
    public interface Player {
        Object patch_bufferingSource();
        Looper patch_bufferingLooper();
        long patch_bufferingPosition();
        void patch_bufferingError();
    }

    private static final class NativePlayback {
        static final Sessions sessions = SpoofVideoStreamsPatch.isSpoofingEnabled() ? null : new Sessions();
    }

    private MusicBuffering() {}

    public static void link(Object player, Object factory) {
        Sessions sessions = NativePlayback.sessions;
        if (sessions != null && player instanceof Player owner && factory != null) {
            sessions.link(owner, factory, owner.patch_bufferingSource(), SystemClock.elapsedRealtime());
        }
    }

    public static boolean isRecovering(Object source) {
        Sessions sessions = NativePlayback.sessions;
        if (sessions == null || !sessions.isRecovering(source, SystemClock.elapsedRealtime())) return false;
        Logger.printDebug(() -> "Music: preparing native fallback after stalled playback");
        return true;
    }

    public static boolean retryPreparation(Object request, Object source) {
        Sessions sessions = NativePlayback.sessions;
        if (sessions == null || !sessions.retryPreparation(request, source, SystemClock.elapsedRealtime())) {
            return false;
        }

        Logger.printDebug(() -> "Music: framework prepare failed during recovery; retrying once");
        return true;
    }

    public static void finishPreparation(Object request) {
        Sessions sessions = NativePlayback.sessions;
        if (sessions != null) sessions.finishPreparation(request);
    }

    public static void close(Object player) {
        Sessions sessions = NativePlayback.sessions;
        if (sessions != null) sessions.close(player);
    }

    public static void start(Object factory, MediaHttpRequest request, Object callback) {
        Sessions sessions = NativePlayback.sessions;
        if (sessions == null) return;

        String url = request.patch_getUrl();
        if (url == null || !url.contains("/videoplayback?")) return;

        Uri uri = Uri.parse(url);
        if ("/videoplayback".equals(uri.getPath()) && uri.getQueryParameter("sabr") != null) {
            sessions.start(factory, callback);
        }
    }

    public static void http(Object callback, int status) {
        Sessions sessions = NativePlayback.sessions;
        if (sessions == null) return;

        Response response = sessions.find(callback);
        if (response != null) response.http(status);
    }

    public static void body(Object callback, ByteBuffer chunk) {
        Sessions sessions = NativePlayback.sessions;
        if (sessions == null) return;

        Response response = sessions.find(callback);
        if (response != null) response.body(chunk);
    }

    public static void finish(Object callback, Object error, boolean flag) {
        Sessions sessions = NativePlayback.sessions;
        if (sessions == null) return;

        Response poll = sessions.finish(callback, error != null || flag);
        if (poll == null) return;

        long completed = SystemClock.elapsedRealtime();
        Player player = poll.session.player.get();
        Looper looper = player == null ? null : player.patch_bufferingLooper();
        if (looper == null) return;
        poll.session.handler(looper).post(() -> check(poll, completed));
    }

    private static void check(Response poll, long completed) {
        Sessions sessions = NativePlayback.sessions;
        Player player = poll.session.player.get();
        if (player == null || !sessions.pending(poll)) return;

        long position = player.patch_bufferingPosition();
        Object source = player.patch_bufferingSource();
        if (sessions.sample(poll, position, completed, SystemClock.elapsedRealtime(), source)) {
            player.patch_bufferingError();
            Logger.printDebug(() -> "Music: dispatched android.stuck.buffering after repeated native SABR polls");
        }
    }

    static final class Response {
        private static final int SABR_ERROR = 44;
        private static final int RELOAD_PLAYER_RESPONSE = 46;
        // Observed first UMP part on this Music path, not a stall signal.
        private static final int SELECTABLE_FORMATS = 51;

        final Session session;
        final WeakReference<Object> callback;
        private final SabrResponseReader reader = new SabrResponseReader(
                (type, bytes) -> invalid = true, SABR_ERROR, RELOAD_PLAYER_RESPONSE);
        private boolean invalid;
        private boolean success;
        private long bytesRead;

        Response(Session session, Object callback) {
            this.session = session;
            this.callback = new WeakReference<>(callback);
        }

        synchronized void http(int status) {
            if (status != 200 || success) invalid = true;
            success = status == 200;
        }

        synchronized void body(ByteBuffer chunk) {
            if (invalid || chunk == null || !chunk.hasRemaining()) return;

            if (!success || (bytesRead == 0 && chunk.get(chunk.position()) != SELECTABLE_FORMATS)) {
                invalid = true;
                return;
            }
            bytesRead += chunk.remaining();

            try {
                if (reader.read(chunk) >= 0) invalid = true;
            } catch (IllegalStateException oversizedPart) {
                invalid = true;
            }
        }

        synchronized boolean complete() {
            // The two-byte UMP header alone is not a control response.
            return !invalid && success && bytesRead > 2 && reader.isComplete();
        }
    }

    private static final class Session {
        final WeakReference<Player> player;
        final WeakReference<Object> factory;
        final WeakReference<Object> source;
        Recovery inherited;
        private Handler handler;
        int outstanding;
        boolean media;
        boolean fired;
        Response pending;
        long position;
        long first;
        long last;
        long lastCompletion;
        int count;

        Session(Player player, Object factory, Object source) {
            this.player = new WeakReference<>(player);
            this.factory = new WeakReference<>(factory);
            this.source = new WeakReference<>(source);
        }

        synchronized Handler handler(Looper looper) {
            if (handler == null || handler.getLooper() != looper) handler = new Handler(looper);
            return handler;
        }

        void interrupt() {
            pending = null;
            count = 0;
        }
    }

    // onFatalError can close the old controller synchronously. Compare only the identity
    // of the playback session supplied by Music. Never persist or log its value.
    private static final class Recovery extends WeakReference<Object> {
        final long dispatched;
        boolean claimed;

        Recovery(Object source, long now, boolean claimed) {
            super(source);
            dispatched = now;
            this.claimed = claimed;
        }
    }

    // The lists are small (active players and outstanding native requests). Compare by identity,
    // not by potentially shared value keys. Never call into the player while holding this lock.
    static final class Sessions {
        private static final long MAX_GAP_MS = 5_000;
        // Music polls every two seconds and may try another controller before falling back.
        // Require two full intervals of stalled playback, even if the server replies in a burst.
        private static final long MIN_STALL_MS = 4_000;
        private static final int MIN_POLLS = 3;
        private final ArrayList<Session> owners = new ArrayList<>();
        private final ArrayList<Response> requests = new ArrayList<>();

        private static final long HANDOFF_MS = 15_000;
        private static final int MAX_RECOVERIES = 8;
        private final ArrayList<Recovery> recoveries = new ArrayList<>();
        private final ArrayList<WeakReference<Object>> preparing = new ArrayList<>();

        private Recovery recovery(Object source, long now) {
            if (source == null || source instanceof String token && token.isEmpty()) return null;

            for (int i = recoveries.size() - 1; i >= 0; i--) {
                Recovery recovery = recoveries.get(i);
                // A caller can have sampled the clock before a concurrent dispatch acquired this lock.
                if (now < recovery.dispatched) continue;

                Object receiver = recovery.get();
                if (receiver == null || now - recovery.dispatched > HANDOFF_MS) recoveries.remove(i);
                else if (receiver == source) return recovery;
            }
            return null;
        }

        synchronized boolean isRecovering(Object source, long now) {
            return recovery(source, now) != null;
        }

        synchronized boolean retryPreparation(Object request, Object source, long now) {
            if (request == null || !isRecovering(source, now)) return false;

            for (int i = preparing.size() - 1; i >= 0; i--) {
                Object active = preparing.get(i).get();
                if (active == request) return false;
                if (active == null) preparing.remove(i);
            }

            if (preparing.size() >= MAX_RECOVERIES) return false;
            preparing.add(new WeakReference<>(request));
            return true;
        }

        synchronized void finishPreparation(Object request) {
            for (int i = preparing.size() - 1; i >= 0; i--) {
                if (preparing.get(i).get() == request) preparing.remove(i);
            }
        }

        synchronized void link(Player player, Object factory, Object source, long now) {
            boolean fired = false;
            for (int i = owners.size() - 1; i >= 0; i--) {
                Session session = owners.get(i);
                Player owner = session.player.get();
                if (owner == player && session.fired) fired = true;
                if (owner == null || owner == player || session.factory.get() == factory) {
                    detach(session);
                    if (owner == null || !session.fired) owners.remove(i);
                }
            }
            if (fired) return;

            Session next = new Session(player, factory, source);
            Recovery recovery = recovery(source, now);
            if (recovery != null && !recovery.claimed) {
                recovery.claimed = true;
                next.inherited = recovery;
            }
            owners.add(next);
        }

        synchronized void close(Object player) {
            for (int i = owners.size() - 1; i >= 0; i--) {
                Session session = owners.get(i);
                if (session.player.get() != player) continue;

                detach(session);
                if (!session.fired) owners.remove(i);
            }
        }

        private void detach(Session session) {
            session.interrupt();
            session.factory.clear();
            requests.removeIf(request -> request.session == session);
        }

        // A cancelled native fetch can disappear without onDone. Never count polls across that gap.
        private void discardAbandoned() {
            for (int i = requests.size() - 1; i >= 0; i--) {
                Response response = requests.get(i);
                if (response.callback.get() != null) continue;

                requests.remove(i);
                Session session = response.session;
                session.outstanding--;
                session.interrupt();
                session.media = false;
                session.inherited = null;
            }
        }

        synchronized void start(Object factory, Object callback) {
            if (factory == null || callback == null) return;
            discardAbandoned();

            for (Session session : owners) {
                if (session.factory.get() != factory || session.fired) continue;

                if (session.pending != null || session.outstanding > 0) session.interrupt();
                session.outstanding++;
                requests.add(new Response(session, callback));
                return;
            }
        }

        synchronized Response find(Object callback) {
            for (int i = requests.size() - 1; i >= 0; i--) {
                Response response = requests.get(i);
                if (response.callback.get() == callback) return response;
            }
            return null;
        }

        synchronized Response finish(Object callback, boolean failed) {
            discardAbandoned();
            Response response = find(callback);
            if (response == null) return null;

            requests.remove(response);
            Session session = response.session;
            session.outstanding--;
            boolean valid = !failed && response.complete();
            if (!valid || response.reader.sawMedia()) {
                session.interrupt();
                session.media = valid && response.reader.sawMediaPayload();
                session.inherited = null;
                return null;
            }

            if ((!session.media && session.inherited == null) || session.outstanding != 0) return null;
            session.pending = response;
            return response;
        }

        synchronized boolean pending(Response response) {
            Session session = response.session;
            return session.pending == response && session.factory.get() != null;
        }

        synchronized boolean sample(Response response, long position, long completed, long now, Object source) {
            if (!pending(response)) return false;

            Session session = response.session;
            session.pending = null;
            if (source != session.source.get() || (session.inherited != null
                    && (source == null || recovery(source, now) != session.inherited))) {
                session.inherited = null;
                session.count = 0;
                return false;
            }

            if (position <= 0 || now - completed > MAX_GAP_MS) {
                session.count = 0;
                return false;
            }

            if (session.count == 0 || position != session.position || now - session.last > MAX_GAP_MS
                    || completed - session.lastCompletion > MAX_GAP_MS) {
                session.first = now;
                session.position = position;
                session.count = 0;
            }
            session.last = now;
            session.lastCompletion = completed;
            session.count++;
            if (session.count < MIN_POLLS || completed - session.first < MIN_STALL_MS) return false;

            // Publish before dispatch. A controller without new media cannot pass the evidence on again.
            if (source != null && !registerRecovery(source, now, session.media)) return false;
            session.fired = true;
            return true;
        }

        private boolean registerRecovery(Object source, long now, boolean media) {
            for (int i = recoveries.size() - 1; i >= 0; i--) {
                Recovery previous = recoveries.get(i);
                if (previous.get() != source) continue;
                if (previous.dispatched > now) return false;
                recoveries.remove(i);
                break;
            }

            if (recoveries.size() == MAX_RECOVERIES) recoveries.remove(0);
            recoveries.add(new Recovery(source, now, !media));
            return true;
        }
    }
}
