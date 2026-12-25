/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.settings;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Looper;
import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.shared.ZaloReflectCache;
import java.lang.ref.WeakReference;
import java.lang.reflect.Method;
import java.util.WeakHashMap;
import static app.zaxor.extension.zalo.settings.ConversationTools.label;

/** Only the movable viewer owns this preference. Never change a shared player constructor. */
public final class ViewerSpeed {
    private ViewerSpeed() {}
    static final String KEY = "lab901e_video", RATE = "lab901e_video_percent";
    static final String VIEWER = "com.zing.zalo.ui.zviews.MinimizableVideoPlayerView";
    static final String PLAYER = "com.zing.zalo.zmedia.player.ZMediaPlayer";
    private static final int[] RATES = {50, 75, 100, 125, 150, 175, 200};
    private static final String[] LABELS = {"0.5×", "0.75×", "1×", "1.25×", "1.5×", "1.75×", "2×"};
    public static String binding() { return ""; }
    private static final String[] fields = binding().split(",", -1);
    static boolean available() { return fields.length == 2 && !fields[0].isEmpty() && !fields[1].isEmpty(); }
    static int index(int value) {
        for (int i = 0; i < RATES.length; i++) if (RATES[i] == value) return i;
        return -1;
    }
    static int rate(int stored) { return index(stored) < 0 ? 100 : stored; }
    static void choose(Activity a) {
        if (!Wave901.available(KEY)) return;
        SharedPreferences prefs = ZaxorPrefs.of(a);
        new AlertDialog.Builder(a).setTitle(label(a, "Viewer playback speed", "Tốc độ xem video"))
            .setSingleChoiceItems(LABELS, index(rate(prefs.getInt(RATE, 125))), (d, i) -> {
                d.dismiss();
                if (Wave901.available(KEY)) prefs.edit().putInt(RATE, RATES[i]).apply();
            }).setNegativeButton(android.R.string.cancel, null).show();
    }

    static boolean eligible(String owner, String backend, int state) {
        return state == 3 && VIEWER.equals(owner) && PLAYER.equals(backend);
    }
    static final class Session {
        private float original, applied;
        boolean update(Object player, int percent, boolean enabled) throws ReflectiveOperationException {
            Method read = player.getClass().getMethod("getSpeed", float.class);
            float current = (Float) read.invoke(player, 0f);
            if (!(current > 0 && current <= 4)) return false;
            if (current != applied) { original = current; applied = 0; }
            if (!enabled && applied == 0) return false;
            float desired = enabled ? rate(percent) / 100f : original;
            if (desired != current) player.getClass().getMethod("setSpeed", float.class).invoke(player, desired);
            applied = enabled && desired != original ? desired : 0;
            return enabled && (Float) read.invoke(player, 0f) == desired;
        }
    }
    private static final WeakHashMap<Object, WeakReference<Object>> owners = new WeakHashMap<>();
    private static final WeakHashMap<Object, Session> sessions = new WeakHashMap<>();
    private static SharedPreferences observed;
    private static final SharedPreferences.OnSharedPreferenceChangeListener listener = (prefs, key) -> {
        if (key != null && !KEY.equals(key) && !RATE.equals(key) && !ZaxorPrefs.MASTER_PAUSE.equals(key)) return;
        for (Object owner : owners.keySet().toArray()) {
            WeakReference<Object> ref = owners.get(owner);
            if (ref != null && ref.get() != null) apply(owner, ref.get());
        }
    };
    public static void state(Object owner, int state) {
        try {
            if (owner == null || !available() || !VIEWER.equals(owner.getClass().getName()) || Looper.myLooper() != Looper.getMainLooper()) return;
            if (state != 3) { owners.remove(owner); return; }
            Object view = ZaloReflectCache.readField(owner, fields[0]);
            if (view == null) return;
            Object player = ZaloReflectCache.readField(view, fields[1]);
            if (player == null || !eligible(owner.getClass().getName(), player.getClass().getName(), state)) return;
            owners.put(owner, new WeakReference<>(player));
            apply(owner, player);
        } catch (RuntimeException | LinkageError ignored) { }
    }
    private static void apply(Object owner, Object player) {
        try {
            if (owner == null || player == null) return;
            Object surface = ZaloReflectCache.readField(owner, fields[0]);
            if (surface == null || ZaloReflectCache.readField(surface, fields[1]) != player) return;
            Context context = Wave901.ctx();
            if (context == null) return;
            SharedPreferences prefs = ZaxorPrefs.of(context);
            if (observed != prefs) {
                if (observed != null) observed.unregisterOnSharedPreferenceChangeListener(listener);
                observed = prefs;
                prefs.registerOnSharedPreferenceChangeListener(listener);
            }
            boolean enabled = Wave901.on(context, KEY);
            Session session = sessions.get(player);
            if (session == null && !enabled) return;
            if (session == null) { session = new Session(); sessions.put(player, session); }
            if (session.update(player, prefs.getInt(RATE, 125), enabled) && Transparency.seen.add("video")) {
                ZaxorLog.i(Patch.HIDDEN_ZALO_FEATURES, "Video", "viewer speed requested and read back");
            }
            if (!enabled) sessions.remove(player);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError ignored) { }
    }
}
