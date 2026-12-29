package app.ayham.extension.music.features;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.media.audiofx.AudioEffect;
import android.media.audiofx.Equalizer;
import android.media.audiofx.PresetReverb;
import android.os.Build;
import android.util.Log;

import app.ayham.extension.music.automix.AddonDirect;

import java.util.HashMap;
import java.util.Map;

/**
 * The equalizer (the YT extension's presets). YT Music announces each player's audio session
 * with the standard OPEN_AUDIO_EFFECT_CONTROL_SESSION broadcast (one per crossfade player); an
 * Equalizer (for "room" a reverb instead) is attached to every announced session, released on CLOSE.
 * Property eq = flat | bass | vocals | night | room.
 *
 * <p>Our own audio (automix's decks, the stream decks, the addon player) is announced the same way
 * ({@link EffectSessions}), so the system's equalizer (Samsung's SoundAlive and the like) acts on it as
 * on YT's players: OPEN when a deck plays, CLOSE when it stops.
 */
public final class EqPresets {
    private static final String TAG = "AyhamEqualizer";
    private static final Map<Integer, AudioEffect[]> effects = new HashMap<>();
    private static boolean registered;
    /** Our own sessions as announced to the system's equalizers. */
    private static final EffectSessions announced = new EffectSessions();
    /** On our own broadcasts: this receiver leaves them alone. */
    private static final String OURS = "app.ayham.extension.music.EQ_OURS";
    private static Context app;

    private EqPresets() {
    }

    static synchronized void register(Context context) {
        if (registered) return;
        registered = true;
        app = context.getApplicationContext() != null ? context.getApplicationContext() : context;
        IntentFilter filter = new IntentFilter();
        filter.addAction(AudioEffect.ACTION_OPEN_AUDIO_EFFECT_CONTROL_SESSION);
        filter.addAction(AudioEffect.ACTION_CLOSE_AUDIO_EFFECT_CONTROL_SESSION);
        BroadcastReceiver receiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context c, Intent intent) {
                int session = intent.getIntExtra(AudioEffect.EXTRA_AUDIO_SESSION, -1);
                String from = intent.getStringExtra(AudioEffect.EXTRA_PACKAGE_NAME);
                boolean open = AudioEffect.ACTION_OPEN_AUDIO_EFFECT_CONTROL_SESSION.equals(intent.getAction());
                Log.i(TAG, (open ? "open" : "close") + " session " + session + " from " + from);
                if (session <= 0) return;
                // the broadcast is system-wide: another app's player is not ours to change, nor one
                // that doesn't say whose it is (EXTRA_PACKAGE_NAME is required with it)
                if (!fromUs(from, c.getPackageName())) return;
                // our decks' own announcements: their effects come with attachDeck
                if (intent.getBooleanExtra(OURS, false)) return;
                synchronized (EqPresets.class) {
                    if (open && live.contains(session) && !inControl(session)) {
                        // opened again with no close between, and our effects on it lost: made again
                        release(session);
                    }
                    if (open) live.add(session); else live.remove(session);
                }
                if (open) attach(session); else release(session);
            }
        };
        // exported, or Android 14 doesn't deliver YT's own broadcast either; fromUs() keeps other apps out
        if (Build.VERSION.SDK_INT >= 33) context.registerReceiver(receiver, filter, Context.RECEIVER_EXPORTED);
        else context.registerReceiver(receiver, filter);
        // a change in the settings applies at once to every open session
        prefs = context.getSharedPreferences("morphe_prefs", Context.MODE_PRIVATE);
        prefs.registerOnSharedPreferenceChangeListener(prefsListener);
        Log.i(TAG, "listening for audio sessions");
    }

    /** An effect-session broadcast is ours only when it names our package; one naming none is not. */
    static boolean fromUs(String from, String ourPackage) {
        return from != null && from.equals(ourPackage);
    }

    private static android.content.SharedPreferences prefs;
    private static final android.content.SharedPreferences.OnSharedPreferenceChangeListener prefsListener = (sp, key) -> {
        if (key != null && key.startsWith("ayham_")) Features.invalidate();
        if (!"ayham_eq".equals(key) && !"ayham_eq_preset".equals(key)) return;
        new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(EqPresets::changed, 100);
    };

    /**
     * The settings changed (main thread). The addon player's boost goes before an equalizer comes that must
     * be alone, and comes back only after it is gone: never both on one session (equalizerAlone).
     */
    private static void changed() {
        Features.invalidate();
        boolean alone = equalizerAlone();
        if (alone) AddonDirect.dropBoosts();
        reapply();
        // (from Android 15 the equalizer never takes a boost away, so there is none to bring back)
        if (!alone && Build.VERSION.SDK_INT < 35) AddonDirect.restoreBoosts();
    }

    /** The settings changed: every open session (YT's players and automix's decks) takes the new preset. */
    private static synchronized void reapply() {
        Features.invalidate();
        // every session still open, with or without effects now (the switch may have been off)
        java.util.List<Integer> sessions = new java.util.ArrayList<>(live);
        for (Integer s : decks) if (!sessions.contains(s)) sessions.add(s);
        for (Integer s : new java.util.ArrayList<>(effects.keySet())) if (!sessions.contains(s)) sessions.add(s);
        for (Integer s : sessions) {
            boolean deck = decks.contains(s);
            release(s);
            if (deck) decks.add(s);
            attach(s);
        }
        Log.i(TAG, "settings changed: " + sessions.size() + " sessions now on '" + Features.props().getProperty("eq", "off") + "'");
    }

    /** Automix's own deck output: the same preset as YT's players, so a mix doesn't change the sound. */
    private static final java.util.Set<Integer> decks = new java.util.HashSet<>();
    /** YT's sessions announced open and not yet closed, in the order they opened. */
    private static final java.util.Set<Integer> live = new java.util.LinkedHashSet<>();

    /** [owner] (a deck, a player) plays on [session]: the preset on it, announced to the system. */
    public static void attachDeck(Object owner, int session) {
        if (session <= 0) return;
        java.util.List<EffectSessions.Event> events;
        synchronized (EqPresets.class) {
            events = announced.open(owner, session);
            for (EffectSessions.Event e : events) {
                if (e.open) continue;
                // the owner's old session (or this id's old owner): its effects go
                decks.remove(e.session);
                release(e.session);
            }
            decks.add(session);
            attach(session);
        }
        announce(events);
    }

    /** [owner] stopped: its session's preset released, and closed for the system. */
    public static void releaseDeck(Object owner) {
        java.util.List<EffectSessions.Event> events;
        synchronized (EqPresets.class) {
            events = announced.close(owner);
            for (EffectSessions.Event e : events) {
                decks.remove(e.session);
                release(e.session);
            }
        }
        announce(events);
    }

    /** OPEN / CLOSE_AUDIO_EFFECT_CONTROL_SESSION for our sessions, as a music player sends them. */
    private static void announce(java.util.List<EffectSessions.Event> events) {
        Context c = app;
        if (c == null || events.isEmpty()) return;
        for (EffectSessions.Event e : events) {
            try {
                Intent i = new Intent(e.open ? AudioEffect.ACTION_OPEN_AUDIO_EFFECT_CONTROL_SESSION
                        : AudioEffect.ACTION_CLOSE_AUDIO_EFFECT_CONTROL_SESSION);
                i.putExtra(AudioEffect.EXTRA_AUDIO_SESSION, e.session);
                i.putExtra(AudioEffect.EXTRA_PACKAGE_NAME, c.getPackageName());
                i.putExtra(AudioEffect.EXTRA_CONTENT_TYPE, AudioEffect.CONTENT_TYPE_MUSIC);
                i.putExtra(OURS, true);
                c.sendBroadcast(i);
                Log.i(TAG, "announced " + e + " to the system's equalizer");
            } catch (Throwable t) {
                Log.w(TAG, "could not announce " + e, t);
            }
        }
    }

    private static synchronized void attach(int session) {
        if (effects.containsKey(session)) return;
        String preset = Features.props().getProperty("eq", "").trim();
        if (preset.isEmpty()) {
            Log.i(TAG, "session " + session + ": equalizer switched off, not attached");
            return;
        }
        Equalizer eq = null;
        AudioEffect reverb = null;
        try {
            if (reverbOnly(preset)) {
                PresetReverb r = new PresetReverb(0, session);
                reverb = r;
                r.setPreset(PresetReverb.PRESET_MEDIUMROOM);
                r.setEnabled(true);
                effects.put(session, new AudioEffect[]{reverb});
                Log.i(TAG, "session " + session + ": '" + preset + "' on (room reverb, enabled=" + r.getEnabled() + ")");
                return;
            }
            eq = new Equalizer(0, session);
            short bands = eq.getNumberOfBands();
            short[] range = eq.getBandLevelRange();
            StringBuilder levels = new StringBuilder();
            for (short b = 0; b < bands; b++) {
                int hz = eq.getCenterFreq(b) / 1000;
                // The extension's 3 bands (low shelf 200 Hz, mid 1 kHz, high shelf 3.2 kHz), in dB.
                int db = hz < 400 ? low(preset) : hz < 2500 ? mid(preset) : high(preset);
                short mB = (short) Math.max(range[0], Math.min(range[1], db * 100));
                eq.setBandLevel(b, mB);
                levels.append(hz).append("Hz=").append(mB / 100).append("dB ");
            }
            eq.setEnabled(true);
            effects.put(session, new AudioEffect[]{eq});
            Log.i(TAG, "session " + session + ": equalizer '" + preset + "' on (" + bands + " bands, enabled="
                    + eq.getEnabled() + ") " + levels);
        } catch (Throwable t) {
            Log.e(TAG, "equalizer on session " + session + " failed", t);
            // not kept: released, so no unreachable effect stays on the session
            effects.remove(session);
            for (AudioEffect e : new AudioEffect[]{eq, reverb}) {
                if (e == null) continue;
                try {
                    e.setEnabled(false);
                    e.release();
                } catch (Throwable ignored) {
                }
            }
        }
    }

    private static synchronized void release(int session) {
        AudioEffect[] e = effects.remove(session);
        if (e == null) return;
        // each on its own: one that throws must not leave the other held
        for (AudioEffect a : e) {
            if (a == null) continue;
            try {
                a.release();
            } catch (Throwable t) {
                Log.w(TAG, "session " + session + ": effect release failed: " + t);
            }
        }
        Log.i(TAG, "session " + session + ": effects released");
    }

    /** Our effects on [session] still work (none there counts as working: nothing to redo). */
    private static synchronized boolean inControl(int session) {
        AudioEffect[] e = effects.get(session);
        if (e == null) return true;
        try {
            for (AudioEffect a : e) if (a != null && !a.hasControl()) return false;
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

    /**
     * "room" is the reverb by itself: its bands are all flat, and an equalizer next to the reverb on one
     * session plays silent or at half the level on Android 14 and older (both effects apply the volume).
     */
    static boolean reverbOnly(String preset) {
        return preset.equals("room");
    }

    /**
     * Whether the preset's equalizer must be the only volume-controlling effect on a session. On Android 14
     * and older an equalizer that shares its session with a later one (PlayerBoost's) keeps the volume it had
     * when that one came, often 0: the song is silent. Later Android 14 updates and Android 15 set it to full.
     */
    static boolean alone(String preset, int sdk) {
        return !preset.isEmpty() && !reverbOnly(preset) && sdk < 35;
    }

    /** {@link #alone} for the preset set now, on this device. */
    public static boolean equalizerAlone() {
        return alone(Features.props().getProperty("eq", "").trim(), Build.VERSION.SDK_INT);
    }

    // Presets from the extension: Bass Boost +8/-1/+1, Clear Vocals -3/+5/+3, Night Mode -5/+2/-2.
    private static int low(String p) {
        return p.equals("bass") ? 8 : p.equals("vocals") ? -3 : p.equals("night") ? -5 : 0;
    }

    private static int mid(String p) {
        return p.equals("bass") ? -1 : p.equals("vocals") ? 5 : p.equals("night") ? 2 : 0;
    }

    private static int high(String p) {
        return p.equals("bass") ? 1 : p.equals("vocals") ? 3 : p.equals("night") ? -2 : 0;
    }
}
