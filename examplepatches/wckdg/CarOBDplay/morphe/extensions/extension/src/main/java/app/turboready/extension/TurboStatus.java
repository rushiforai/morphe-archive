package app.turboready.extension;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.media.MediaMetadata;
import android.media.session.MediaSession;
import android.media.session.PlaybackState;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;

import java.lang.ref.WeakReference;

/**
 * Runtime part of the "TurboReady engine status" patch, merged into YouTube Music.
 *
 * The patch calls, right before the app's framework MediaSession calls:
 *     setMetadata(m)        ->  TurboStatus.onSession(session); m = TurboStatus.decorate(m);
 *     setPlaybackState(s)   ->  TurboStatus.onSession(session); s = TurboStatus.decoratePlayback(s);
 *     setCallback(cb, ...)  ->  cb = TurboStatus.wrapCallback(cb);
 *
 * What it does with them:
 *  - artist line: "🟢 85 °C PUSH · Artist" (engine text first, so long artist lists are cut, not it);
 *  - song picture: replaced by the engine panel (TurboPanel) while it is shown. Automatically during
 *    warm-up and turbo cooldown, the song picture when the engine is warm;
 *  - a button in the media controls (Android Auto, notification) switches picture <-> panel by hand.
 *    The choice holds until the automatic choice changes (engine warm, cooldown starts...).
 * New states from TurboReady re-apply the last original metadata on the same session, so the card
 * updates while the song plays. No data or old data: everything original, no button.
 *
 * No Bluetooth, no network, no audio focus: it only listens to TurboReady's local broadcast.
 */
@SuppressWarnings("unused")
public final class TurboStatus {
    private static final String TAG = "TurboStatus";

    /** Custom action of the picture/panel button. */
    static final String ACTION_TOGGLE = "app.turboready.TOGGLE_PANEL";

    /** Test mode text, shown without TurboReady when the patch option "Test mode" is on. */
    private static final String TEST_TEXT = "TurboReady TEST \u2713";

    /** Text changes that are not a state or countdown change (temperature) wait at least this long. */
    private static final long MIN_TEXT_UPDATE_MS = 15_000L;
    /** Panel-only changes (boost, the other temperature) wait at least this long. */
    private static final long MIN_PANEL_UPDATE_MS = 5_000L;

    private static final Object LOCK = new Object();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private static boolean started;
    private static WeakReference<MediaSession> session = new WeakReference<>(null);
    private static MediaMetadata original;       // last metadata the app set
    private static MediaMetadata produced;       // last metadata we made (never decorate it twice)
    private static PlaybackState originalState;  // last playback state the app set
    private static PlaybackState producedState;
    private static TurboText.Payload payload;    // last state from TurboReady

    /** Hand choice from the button: null = automatic, true = panel, false = song picture. */
    private static Boolean manual;
    /** The automatic choice when the button was pressed; the hand choice ends when it changes. */
    private static boolean manualFor;

    // What the metadata shows now.
    private static String appliedEngine;         // engine text (null = none)
    private static String appliedState;
    private static Integer appliedCooldown;
    private static boolean appliedPanel;
    private static String appliedPanelKey;
    private static long appliedAt;               // elapsedRealtime of the last change
    private static boolean appliedButton;        // button in the playback state now
    private static boolean appliedButtonPanel;   // which icon it has

    private static Bitmap panelBitmap;
    private static String panelBitmapKey;

    private TurboStatus() {
    }

    /** Replaced by the patch to return true when the "Test mode" option is on. */
    public static boolean isTestMode() {
        return false;
    }

    /** Replaced by the patch to return true when the option "Engine text after the artist" is on. */
    public static boolean isEngineAfterArtist() {
        return false;
    }

    /** Replaced by the patch to return false when the option "Engine panel automatically" is off. */
    public static boolean isAutoPanel() {
        return true;
    }

    // ============================================================================ injection points

    /** Start of the app (Application.onCreate): the in-app player part needs the activities. */
    public static void onApplication(android.app.Application app) {
        try {
            TurboPlayerUi.install(app);
        } catch (Throwable t) {
            Log.e(TAG, "player UI install failed", t);
        }
    }

    /** The session the app is about to change. */
    public static void onSession(MediaSession s) {
        if (s == null) return;
        synchronized (LOCK) {
            if (session.get() != s) session = new WeakReference<>(s);
        }
        start();
    }

    /** Returns the metadata to set instead of [metadata]. Never throws. */
    public static MediaMetadata decorate(MediaMetadata metadata) {
        if (metadata == null) return null;
        try {
            synchronized (LOCK) {
                if (metadata == produced) return metadata;
                original = metadata;
                return produced = build(metadata, snapshot(true));
            }
        } catch (Throwable t) {
            Log.e(TAG, "decorate failed", t);
            return metadata;
        }
    }

    /** Returns the playback state to set instead of [state]: ours has the picture/panel button. */
    public static PlaybackState decoratePlayback(PlaybackState state) {
        if (state == null) return null;
        try {
            synchronized (LOCK) {
                if (state == producedState) return state;
                originalState = state;
                return producedState = withButton(state);
            }
        } catch (Throwable t) {
            Log.e(TAG, "decoratePlayback failed", t);
            return state;
        }
    }

    /** Returns the callback to set instead of [callback]: ours handles the button. */
    public static MediaSession.Callback wrapCallback(MediaSession.Callback callback) {
        if (callback == null || callback instanceof TurboCallback) return callback;
        return new TurboCallback(callback);
    }

    // ============================================================================ what to show

    /** The state to show, or null. Test mode: fixed sample data, so the panel can be checked too. */
    private static TurboText.Payload current() {
        if (isTestMode()) return testPayload();
        TurboText.Payload p = payload;
        return p != null && TurboText.usable(p, System.currentTimeMillis()) ? p : null;
    }

    /** Automatic choice: panel while the engine is not warm yet, or during the turbo cooldown. */
    private static boolean autoPanel(TurboText.Payload p) {
        if (p == null || !isAutoPanel()) return false;
        return "COLD".equals(p.state) || "WARM".equals(p.state)
                || "COOLDOWN".equals(p.state) || "DONE".equals(p.state);
    }

    /** What the card shows now. [remember] = this becomes the applied state. */
    private static View snapshot(boolean remember) {
        TurboText.Payload p = current();
        View v = new View();
        v.payload = p;
        v.engine = isTestMode() ? TEST_TEXT : TurboText.engine(p, System.currentTimeMillis());
        boolean auto = autoPanel(p);
        if (manual != null && manualFor != auto) manual = null;   // the situation changed: automatic again
        v.panel = p != null && (manual != null ? manual : auto);
        v.panelKey = v.panel ? panelKey(p) : null;
        if (remember) apply(v);
        return v;
    }

    private static void apply(View v) {
        appliedEngine = v.engine;
        appliedState = v.payload == null ? null : v.payload.state;
        appliedCooldown = v.payload == null ? null : v.payload.cooldownSec;
        appliedPanel = v.panel;
        appliedPanelKey = v.panelKey;
        appliedAt = SystemClock.elapsedRealtime();
    }

    /** Everything the panel draws: a new bitmap only when it changes. */
    private static String panelKey(TurboText.Payload p) {
        return p.state + '|' + p.color + '|' + p.temp + '|' + p.source + '|' + p.label + '|' + p.cooldownSec + '|'
                + p.cooldownTotal + '|' + p.oil + '|' + p.coolant + '|' + p.boostCbar + '|' + p.boostPeakCbar + '|' + p.readyAt;
    }

    private static final class View {
        TurboText.Payload payload;
        String engine;
        boolean panel;
        String panelKey;
    }

    // ============================================================================ building

    /** Copy of [m] with the engine text in the artist line and, if shown, the panel as picture. */
    private static MediaMetadata build(MediaMetadata m, View v) {
        if (v.engine == null && !v.panel) return m;
        MediaMetadata.Builder b = new MediaMetadata.Builder(m);
        if (v.engine != null) {
            boolean first = !isEngineAfterArtist();
            CharSequence artist = m.getText(MediaMetadata.METADATA_KEY_ARTIST);
            b.putText(MediaMetadata.METADATA_KEY_ARTIST, TurboText.withArtist(artist, v.engine, first));
            CharSequence subtitle = m.getText(MediaMetadata.METADATA_KEY_DISPLAY_SUBTITLE);
            if (subtitle != null) {
                b.putText(MediaMetadata.METADATA_KEY_DISPLAY_SUBTITLE, TurboText.withArtist(subtitle, v.engine, first));
            }
        }
        if (v.panel) {
            Bitmap panel = panel(v);
            // The panel goes where the app put its picture (one copy per key the app used, so the
            // metadata is never bigger than the app's own), and the picture links are removed,
            // otherwise Android Auto would load the song picture from them.
            boolean any = false;
            for (String key : BITMAP_KEYS) {
                if (m.getBitmap(key) != null) {
                    b.putBitmap(key, panel);
                    any = true;
                }
            }
            if (!any) b.putBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART, panel);
            for (String key : URI_KEYS) {
                if (m.getString(key) != null) b.putString(key, null);
            }
        }
        return b.build();
    }

    private static final String[] BITMAP_KEYS = {
            MediaMetadata.METADATA_KEY_ALBUM_ART, MediaMetadata.METADATA_KEY_ART, MediaMetadata.METADATA_KEY_DISPLAY_ICON};
    private static final String[] URI_KEYS = {
            MediaMetadata.METADATA_KEY_ALBUM_ART_URI, MediaMetadata.METADATA_KEY_ART_URI, MediaMetadata.METADATA_KEY_DISPLAY_ICON_URI};

    private static Bitmap panel(View v) {
        if (panelBitmap == null || !v.panelKey.equals(panelBitmapKey)) {
            panelBitmap = TurboPanel.render(v.payload);
            panelBitmapKey = v.panelKey;
        }
        return panelBitmap;
    }

    /**
     * Copy of [s] with our button first among the custom actions (so it gets a visible slot),
     * or [s] itself when there is no data. The icon shows what a press switches to.
     */
    private static PlaybackState withButton(PlaybackState s) {
        TurboText.Payload p = current();
        appliedButton = p != null;
        appliedButtonPanel = appliedPanel;
        if (p == null) return s;
        Context ctx = appContext();
        if (ctx == null) return s;

        boolean toPicture = appliedPanel;
        String name = toPicture ? "Song picture" : "Engine panel";
        int icon = icon(ctx, toPicture ? "turboready_ic_music" : "turboready_ic_gauge",
                toPicture ? android.R.drawable.ic_media_play : android.R.drawable.ic_menu_info_details);

        PlaybackState.Builder b = new PlaybackState.Builder()
                .setState(s.getState(), s.getPosition(), s.getPlaybackSpeed(), s.getLastPositionUpdateTime())
                .setBufferedPosition(s.getBufferedPosition())
                .setActions(s.getActions())
                .setErrorMessage(s.getErrorMessage())
                .setActiveQueueItemId(s.getActiveQueueItemId())
                .setExtras(s.getExtras());
        b.addCustomAction(new PlaybackState.CustomAction.Builder(ACTION_TOGGLE, name, icon).build());
        for (PlaybackState.CustomAction a : s.getCustomActions()) {
            if (!ACTION_TOGGLE.equals(a.getAction())) b.addCustomAction(a);
        }
        return b.build();
    }

    /** Icon added by the patch, or a system icon if the patch could not add resources. */
    private static int icon(Context ctx, String name, int fallback) {
        try {
            int id = ctx.getResources().getIdentifier(name, "drawable", ctx.getPackageName());
            return id != 0 ? id : fallback;
        } catch (Throwable t) {
            return fallback;
        }
    }

    // ============================================================================ updates

    /** New state from TurboReady (main thread). */
    private static void onPayload(TurboText.Payload p) {
        synchronized (LOCK) {
            payload = p;
        }
        refresh(false);
        TurboPlayerUi.changed();
    }

    /** The button was pressed (any thread): switch picture <-> panel. */
    static void onToggle() {
        MAIN.post(new Runnable() {
            @Override
            public void run() {
                select(null);
            }
        });
    }

    /** Main thread. [panel] null = the other one, else show the panel (true) or the picture (false). */
    static void select(Boolean panel) {
        synchronized (LOCK) {
            TurboText.Payload p = current();
            if (p == null) return;
            boolean shown = snapshot(false).panel;
            boolean want = panel == null ? !shown : panel;
            if (want == shown) return;
            manual = want;
            manualFor = autoPanel(p);
        }
        refresh(true);
    }

    /** For the in-app player: the state to show (null = nothing) and whether the panel is chosen. */
    static TurboText.Payload uiPayload() {
        synchronized (LOCK) {
            return current();
        }
    }

    static boolean uiPanel() {
        synchronized (LOCK) {
            return snapshot(false).panel;
        }
    }

    /**
     * Sets the metadata (and playback state, for the button) again when what they show changed.
     * State, countdown and picture/panel changes go out at once. Temperature-only text changes at
     * most every 15 s and panel-only changes every 5 s, so Android Auto does not redraw the card
     * for every 1 °C or 0.1 bar. [force] skips the throttle.
     */
    private static void refresh(boolean force) {
        MediaSession s;
        MediaMetadata outMeta = null;
        PlaybackState outState = null;
        synchronized (LOCK) {
            s = session.get();
            View v = snapshot(false);
            if (s == null) return;

            if (original != null) {
                boolean textChanged = !equal(v.engine, appliedEngine);
                boolean panelChanged = v.panel != appliedPanel || !equal(v.panelKey, appliedPanelKey);
                if (textChanged || panelChanged) {
                    String state = v.payload == null ? null : v.payload.state;
                    Integer cooldown = v.payload == null ? null : v.payload.cooldownSec;
                    boolean important = v.engine == null || appliedEngine == null || v.panel != appliedPanel
                            || !equal(state, appliedState) || !equal(cooldown, appliedCooldown);
                    long wait = textChanged ? MIN_TEXT_UPDATE_MS : MIN_PANEL_UPDATE_MS;
                    if (force || important || SystemClock.elapsedRealtime() - appliedAt >= wait) {
                        apply(v);
                        outMeta = produced = build(original, v);
                    }
                }
            }
            boolean button = v.payload != null;
            if (originalState != null && (button != appliedButton || (button && appliedPanel != appliedButtonPanel))) {
                outState = producedState = withButton(originalState);
            }
        }
        try {
            if (outMeta != null) s.setMetadata(outMeta);
            if (outState != null) s.setPlaybackState(outState);
        } catch (Throwable t) {
            Log.w(TAG, "session update failed", t);
        }
        scheduleStaleCheck();
        TurboPlayerUi.changed();
    }

    /** If TurboReady goes silent (killed, phone left the car), go back to the original after MAX_AGE_MS. */
    private static final Runnable STALE_CHECK = new Runnable() {
        @Override
        public void run() {
            refresh(true);
        }
    };

    private static void scheduleStaleCheck() {
        MAIN.removeCallbacks(STALE_CHECK);
        MAIN.postDelayed(STALE_CHECK, TurboText.MAX_AGE_MS + 1_000L);
    }

    /** Sample data for test mode: warming up, so the panel shows by itself. */
    private static TurboText.Payload testPayload() {
        TurboText.Payload p = new TurboText.Payload("WARM", 0xFFE0A030, 68, "OIL", "ALMOST", null,
                System.currentTimeMillis(), true);
        p.oil = 68;
        p.coolant = 81;
        p.boostCbar = 40;
        p.boostPeakCbar = 120;
        p.readyAt = 80;
        return p;
    }

    // ============================================================================ TurboReady link

    /** Registers the TurboReady receiver once, and reads the current state from its provider. */
    static void start() {
        synchronized (LOCK) {
            if (started) return;
            started = true;
        }
        final Context ctx = appContext();
        if (ctx == null) {
            Log.w(TAG, "no application context");
            return;
        }
        MAIN.post(new Runnable() {
            @Override
            public void run() {
                register(ctx);
                if (isTestMode()) refresh(true);   // the button, without TurboReady
            }
        });
        new Thread(new Runnable() {
            @Override
            public void run() {
                TurboText.Payload p = query(ctx);
                if (p != null) {
                    MAIN.post(new PayloadTask(p));
                }
            }
        }, "TurboStatus-query").start();
    }

    private static void register(Context ctx) {
        BroadcastReceiver receiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context c, Intent intent) {
                final Bundle extras = intent.getExtras();
                if (extras == null) return;
                TurboText.Payload p = TurboText.read(new TurboText.Getter() {
                    @Override
                    public Object get(String key) {
                        return extras.get(key);
                    }
                });
                if (p != null) onPayload(p);
            }
        };
        IntentFilter filter = new IntentFilter(TurboText.ACTION);
        try {
            // Only senders holding TurboReady's permission (TurboReady itself) are accepted.
            if (Build.VERSION.SDK_INT >= 33) {
                ctx.registerReceiver(receiver, filter, TurboText.PERMISSION, MAIN, Context.RECEIVER_EXPORTED);
            } else {
                ctx.registerReceiver(receiver, filter, TurboText.PERMISSION, MAIN);
            }
            Log.i(TAG, "listening for TurboReady" + (isTestMode() ? " (test mode)" : ""));
        } catch (Throwable t) {
            Log.e(TAG, "registerReceiver failed", t);
        }
    }

    /** One row from TurboReady's provider. SecurityException = TurboReady was installed after this app. */
    private static TurboText.Payload query(Context ctx) {
        try (Cursor c = ctx.getContentResolver().query(Uri.parse(TurboText.URI), null, null, null, null)) {
            if (c == null || !c.moveToFirst()) return null;
            final Cursor row = c;
            return TurboText.read(new TurboText.Getter() {
                @Override
                public Object get(String key) {
                    int i = row.getColumnIndex(key);
                    if (i < 0 || row.isNull(i)) return null;
                    return row.getType(i) == Cursor.FIELD_TYPE_INTEGER ? (Object) row.getLong(i) : row.getString(i);
                }
            });
        } catch (SecurityException e) {
            Log.w(TAG, "no permission: install TurboReady first, then patch/install YouTube Music again");
        } catch (Throwable t) {
            Log.i(TAG, "TurboReady not available: " + t);
        }
        return null;
    }

    /** Application context without needing a context from the app's code. */
    private static Context appContext() {
        try {
            Object app = Class.forName("android.app.ActivityThread")
                    .getMethod("currentApplication").invoke(null);
            return app instanceof Context ? (Context) app : null;
        } catch (Throwable t) {
            return null;
        }
    }

    private static boolean equal(Object a, Object b) {
        return a == null ? b == null : a.equals(b);
    }

    private static final class PayloadTask implements Runnable {
        private final TurboText.Payload p;

        PayloadTask(TurboText.Payload p) {
            this.p = p;
        }

        @Override
        public void run() {
            onPayload(p);
        }
    }
}
