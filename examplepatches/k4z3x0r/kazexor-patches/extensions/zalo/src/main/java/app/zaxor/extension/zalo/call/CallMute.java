/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.call;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.SystemClock;
import app.zaxor.extension.zalo.buglog.Hits;
import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.settings.Wave901;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import app.zaxor.extension.zalo.shared.ZaloEnv;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.LinkedHashSet;
import java.util.Set;

/** One request after connection. Never change the system mic, click a toggle or initiate recording. */
public final class CallMute {
    private CallMute() {}
    public static String binding() { return ""; }
    private static final String[] route = binding().split(",", -1);
    private static final Ticket ticket = new Ticket();
    public static final int VOICE = 1, VIDEO = 2;
    static final long WINDOW_MS = 1500;

    public static boolean available() {
        return (route.length == 14 || route.length == 16) && Wave901.installed("call-automation") && Wave901.installed("call-recording");
    }

    public static String account() { return ZaloEnv.currentAccount(Patch.CALL_AUTOMATION); }
    public static String key(String account) {
        return account != null && account.matches("[1-9][0-9]{0,18}") ? "call_mute_rule:" + account : null;
    }
    public static String contacts(String csv) {
        if (csv == null || csv.length() > 2100) return null;
        Set<String> ids = new LinkedHashSet<>();
        for (String part : csv.split(",", -1)) {
            String id = part.trim();
            if (!id.matches("[1-9][0-9]{0,18}")) return null;
            try { Long.parseLong(id); } catch (NumberFormatException invalid) { return null; }
            ids.add(id);
            if (ids.size() > 100) return null;
        }
        return String.join(",", ids);
    }
    static boolean matches(int types, String csv, long uid, Boolean video) {
        if (types < 1 || types > 3 || uid <= 0 || video == null || (types & (video ? VIDEO : VOICE)) == 0) return false;
        String ids = contacts(csv);
        return ids != null && ("," + ids + ",").contains("," + uid + ",");
    }
    public static boolean configured(Context context) {
        if (!available() || context == null) return false;
        String key = key(account());
        if (key == null) return false;
        try {
            SharedPreferences prefs = ZaxorPrefs.of(context);
            int types = prefs.getInt(key, 0);
            return types > 0 && types <= 3 && contacts(prefs.getString(key + ":ids", "")) != null;
        } catch (RuntimeException invalid) { return false; }
    }

    static final class Ticket {
        private long generation;
        private boolean armed;
        synchronized void reset(boolean arm) { generation++; armed = arm; }
        synchronized long claim() {
            if (!armed) return -1;
            armed = false;
            return generation;
        }
        synchronized boolean current(long token, long age) {
            return token > 0 && token == generation && age >= 0 && age <= WINDOW_MS;
        }
    }

    public static void manualChoice() { ticket.reset(false); }
    static void reset(boolean arm) { ticket.reset(arm); }
    static void connected(Handler main) {
        long token = ticket.claim();
        if (token < 0 || !available()) return;
        long start = SystemClock.elapsedRealtime();
        main.postDelayed(() -> prepare(token, start), 150);
    }

    private static boolean eligible(Activity screen, String owner, long uid, Boolean video, long token, long start) {
        if (!ticket.current(token, SystemClock.elapsedRealtime() - start) || screen == null
                || !CallScreen.IN_CALL_ACTIVITY.equals(screen.getClass().getName()) || !CallScreen.resumedOwner(screen)
                || owner == null || !owner.equals(key(account())) || ZaxorPrefs.isMasterPaused(screen)
                || !CallRecorder.connectedStrict() || uid != CallRecorder.currentPeerUidSafe()
                || video == null || !video.equals(CallRecorder.isVideoCall())) return false;
        SharedPreferences prefs = ZaxorPrefs.of(screen);
        return matches(prefs.getInt(owner, 0), prefs.getString(owner + ":ids", ""), uid, video);
    }

    private static void prepare(long token, long start) {
        try {
            Activity screen = CallScreen.currentActivity();
            if (screen == null || !CallScreen.isForeground(screen) || screen.isDestroyed() || !screen.hasWindowFocus()
                    || !configured(screen)) return;
            String owner = key(account());
            long uid = CallRecorder.currentPeerUidSafe();
            Boolean video = CallRecorder.isVideoCall();
            if (!eligible(screen, owner, uid, video, token, start)) return;
            Object model = CallRecorder.callModel();
            Object peer = CallRecorder.peerHandle();
            if (model == null || peer == null) return;
            long pointer = field(peer.getClass(), route[10]).getLong(peer);
            if (pointer <= 0 || field(model.getClass(), route[13]).getBoolean(model)) return;
            Runnable guarded = () -> {
                try {
                    if (!eligible(screen, owner, uid, video, token, start) || model != CallRecorder.callModel()
                            || peer != CallRecorder.peerHandle()) return;
                    if (execute(route, model, peer, pointer, () -> eligible(screen, owner, uid, video, token, start)
                            && peer == CallRecorder.peerHandle())) Hits.callAutomation();
                } catch (ReflectiveOperationException | RuntimeException | LinkageError ignored) { /* Skip stale bindings. */ }
            };
            submit(route, guarded);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError ignored) {
            // The original call must remain usable if an optional binding is unavailable.
        }
    }

    /** Routes of 16 fields submit through send(Enum, Runnable, int); 14 through send(Runnable). */
    static void submit(String[] path, Runnable command) throws ReflectiveOperationException {
        Class<?> queue = Class.forName(path[4]);
        if (path.length == 14) {
            method(queue, path[5], Runnable.class).invoke(null, command);
            return;
        }
        Class<?> type = Class.forName(path[14]);
        method(queue, path[5], type, Runnable.class, int.class).invoke(null, field(type, path[15]).get(null), command, 0);
    }

    static boolean execute(String[] path, Object model, Object peer, long pointer,
            java.util.function.BooleanSupplier current) throws ReflectiveOperationException {
        Class<?> audio = Class.forName(path[0]);
        Object controller = method(audio, path[1]).invoke(null);
        Field muted = field(audio, path[2]);
        Field modelMuted = field(model.getClass(), path[13]);
        Field group = field(Class.forName(path[11]), path[12]);
        Class<?> holderType = Class.forName(path[6]);
        Object holder = method(holderType, path[7]).invoke(null);
        Method active = method(holderType, path[8]);
        Constructor<?> ctor = Class.forName(path[3]).getDeclaredConstructor(Object.class, boolean.class, int.class);
        ctor.setAccessible(true);
        Runnable command = (Runnable) ctor.newInstance(controller, true, 0);
        if (pointer <= 0 || group.getBoolean(null) || muted.getBoolean(controller) || modelMuted.getBoolean(model)
                || field(holderType, path[9]).get(holder) != peer || field(peer.getClass(), path[10]).getLong(peer) != pointer
                || !current.getAsBoolean() || !Boolean.TRUE.equals(active.invoke(holder)) || group.getBoolean(null)) return false;
        command.run();
        if (!muted.getBoolean(controller) || !current.getAsBoolean() || group.getBoolean(null)
                || field(holderType, path[9]).get(holder) != peer || field(peer.getClass(), path[10]).getLong(peer) != pointer)
            return false;
        modelMuted.setBoolean(model, true);
        return true;
    }
    private static Method method(Class<?> type, String name, Class<?>... args) throws NoSuchMethodException {
        Method method = type.getDeclaredMethod(name, args);
        method.setAccessible(true);
        return method;
    }
    private static Field field(Class<?> type, String name) throws NoSuchFieldException {
        Field field = type.getDeclaredField(name);
        field.setAccessible(true);
        return field;
    }
}
