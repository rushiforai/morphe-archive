package app.morphe.extension.sabp.read;

import android.app.Service;
import android.content.Context;
import android.content.SharedPreferences;
import android.media.AudioAttributes;
import android.media.AudioFocusRequest;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.media.PlaybackParams;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.provider.DocumentsContract;

import java.io.File;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import app.morphe.extension.sabp.EppyBook;
import app.morphe.extension.sabp.EppyBridge;
import app.morphe.extension.sabp.EppyDiag;
import app.morphe.extension.sabp.EppyPlayer;

/**
 * Filled passages on the phone (the Narrator voice repo's GLOSSARY.md and docs/adr/0001): "Narrate skipped
 * passages" and "Play narration". SABP pauses at the cut-out, the clip plays in a MediaPlayer of eppy's own (kept
 * going by {@link NarrationService}), then SABP is moved to the pick-up and plays on. SABP's position stays at the
 * cut-out meanwhile. Needs the "exactPosition" hook: whole seconds would cut mid-word.
 */
public final class Narration {
    /** One playable Filled passage of the playing book. */
    public static final class Clip {
        public final String file;              // the audio file it belongs to
        public final FilledPassages.Fill fill; // cut-out, pick-up and words, in that file's own time
        final Uri uri;

        Clip(String file, FilledPassages.Fill fill, Uri uri) {
            this.file = file;
            this.fill = fill;
            this.uri = uri;
        }
    }

    /** What the watcher does at a playback position, given the next Confirmed clip's cut-out and pick-up (ms). */
    static final int NONE = 0, ARM = 1, START = 2;

    /**
     * Pure: start now (playing from inside the gap between cut-out and pick-up), arm (the cut-out is close: the fine
     * watch cuts there), or nothing. Exactly at a pick-up is never a start: many clips pick up where they cut out.
     */
    static int decide(long pos, long stop, long resume, float speed) {
        if (pos >= stop && pos < resume - 500) return START;
        if (pos < stop && stop - pos <= 2500 * Math.max(0.5f, speed)) return ARM;
        return NONE;
    }

    /**
     * Pure: a crossing from here (the file's own ms) of the passage whose clip just ended is SABP picking up after it,
     * not playback running into it. Under the clip SABP sits at the cut-out in whole seconds, so a second before counts.
     */
    static boolean afterCut(long fromMs, long stop) {
        return fromMs >= stop - 1000;
    }

    private static Narration instance;

    public static synchronized Narration get(Context c) {
        if (instance == null) instance = new Narration(c.getApplicationContext());
        return instance;
    }

    private final Context app;
    private final Handler main = new Handler(Looper.getMainLooper());
    private final ExecutorService worker = Executors.newSingleThreadExecutor();
    private final List<Runnable> listeners = new ArrayList<>();

    // the playing book's Filled passages
    private String folder, loadedKey, loadingKey;
    private List<Clip> clips = new ArrayList<>();
    private final Set<Clip> failed = new HashSet<>();
    private String voice = "";
    private int published, publishedConfirmed, unusable;

    // the clip playing
    private Clip current;
    private MediaPlayer mp;
    private boolean prepared, pausedByFocus;
    private long startedAt, cutAtMs;
    private String cutFile;
    private AudioFocusRequest focus;
    private long[][] words;

    // the next cut-out, prepared ahead
    private Clip armed;
    private MediaPlayer ready;
    private boolean readyPrepared;
    private boolean ticking;
    private Clip lastClip;     // the clip that just ended: SABP may rewind into it as it resumes
    private long lastClipEnd;

    private Narration(Context app) {
        this.app = app;
    }

    // ---- the switch -----------------------------------------------------------------------------

    private SharedPreferences prefs() {
        return app.getSharedPreferences("eppy_readalong", Context.MODE_PRIVATE);
    }

    /** SABP's exact position and seek were found (Diagnostics' hook report). */
    public static boolean exact() {
        return EppyBridge.has("exactPosition");
    }

    /** "Narrate skipped passages": per device, off at first. */
    public boolean on() {
        return exact() && prefs().getBoolean("narrate", false);
    }

    public void setOn(boolean on) {
        prefs().edit().putBoolean("narrate", on).apply();
        start();
        changed();
    }

    public void addListener(Runnable r) {
        if (!listeners.contains(r)) listeners.add(r);
    }

    public void removeListener(Runnable r) {
        listeners.remove(r);
    }

    private void changed() {
        for (Runnable r : new ArrayList<>(listeners)) r.run();
    }

    // ---- the book's Filled passages -----------------------------------------------------------

    /** The playable Filled passages of the book, once loaded (it loads them in the background as needed). */
    public List<Clip> clips(EppyBook b) {
        ensure(b);
        return b != null && b.folderUri.equals(folder) ? clips : new ArrayList<>();
    }

    /** The playable Filled passage of a skipped passage {first, last word}, or null. */
    public Clip clipFor(EppyBook b, int[] sk) {
        if (!exact() || sk == null) return null;
        for (Clip c : clips(b)) if (c.fill.first == sk[0] && !failed.contains(c)) return c;
        return null;
    }

    /**
     * The crossing of sk from fromBookSeconds is the pick-up after its clip: there the narration's pause still reads
     * as the word before the passage, then the word after it, so it looks like playback ran into the passage again.
     */
    public boolean pickingUp(EppyBook b, int[] sk, double fromBookSeconds) {
        Clip c = lastClip;
        EppyBook.FileItem f = c != null && b != null && sk != null && c.fill.first == sk[0] ? b.file(c.file) : null;
        return f != null && f.start >= 0 && afterCut(Math.round((fromBookSeconds - f.start) * 1000), c.fill.stopMs);
    }

    /** Read tab status: " · 240 narrated", or "". */
    public String statusPart(EppyBook b) {
        int n = exact() ? clips(b).size() - failed.size() : 0;
        return n > 0 ? " · " + n + " narrated" : "";
    }

    /** Diagnostics: what the book's index holds and how much of it plays here; null when it has none. */
    public String describe(EppyBook b) {
        ensure(b);
        if (b == null || !b.folderUri.equals(folder) || published == 0) return null;
        String v = voice.contains(":") ? voice.substring(0, voice.indexOf(':')) + " voice" : voice;
        String s = "Filled passages: " + published + " (" + publishedConfirmed + " Confirmed)" + (v.isEmpty() ? "" : " · " + v);
        if (!exact()) return s + " · can't play: needs SABP 11.7.8 (exact position hook missing)";
        return unusable == 0 ? s : s + " · " + unusable + (unusable == 1 ? " doesn't" : " don't") + " match the text or transcript";
    }

    private void ensure(EppyBook b) {
        if (b == null || b.folderUri == null) return;
        ReadAlong ra = ReadAlong.get(app);
        BookText text = ra.text();
        if (text == null || text.pagesOnly) return;
        List<int[]> skipped = ra.skipped();
        // A new match replaces the skipped list, and the cuts are found again.
        String key = b.folderUri + "|" + System.identityHashCode(text) + "|" + System.identityHashCode(skipped);
        if (key.equals(loadedKey) || key.equals(loadingKey)) return;
        loadingKey = key;
        List<EppyBook.FileItem> files = new ArrayList<>(b.files);
        worker.execute(() -> {
            List<Clip> out = new ArrayList<>();
            int[] counts = new int[3];
            String[] v = {""};
            try {
                load(b.folderUri, files, text, skipped, ra, out, counts, v);
            } catch (Throwable e) {
                EppyDiag.log("narration", "can't read the Filled passages: " + e.getClass().getSimpleName() + " " + e.getMessage());
            }
            main.post(() -> {
                if (!key.equals(loadingKey)) return;
                loadingKey = null;
                loadedKey = key;
                if (!b.folderUri.equals(folder)) failed.clear();
                folder = b.folderUri;
                clips = out;
                published = counts[0];
                publishedConfirmed = counts[1];
                unusable = counts[2];
                voice = v[0];
                changed();
            });
        });
    }

    private void load(String folderUri, List<EppyBook.FileItem> files, BookText text, List<int[]> skipped, ReadAlong ra,
                      List<Clip> out, int[] counts, String[] voice) throws Exception {
        Map<String, Object> top = children(folderUri, null);
        for (EppyBook.FileItem f : files) {
            if (f.name == null) continue;
            int dot = f.name.lastIndexOf('.');
            Object dir = top.get((dot > 0 ? f.name.substring(0, dot) : f.name) + ".narration");
            if (dir == null) continue;
            Map<String, Object> inside = children(folderUri, dir);
            Object index = inside.get("index.json");
            FileTranscript ft = Transcriber.get(app).transcript(folderUri, f.name);
            if (index == null || ft == null || f.start < 0) {
                EppyDiag.log("narration", f.name + ": Filled passages not used (" + (index == null ? "no index.json" : ft == null ? "no transcript"
                        : "the file's place in the book isn't known yet") + ")");
                continue;
            }
            final double start = f.start, end = f.duration > 0 ? f.start + f.duration : Double.MAX_VALUE;
            FilledPassages fp = FilledPassages.read(readText(index), text, skipped, ft.words(), sk -> {
                double t = ra.timeOfUnit(sk[0]);
                return t >= start && t <= end ? Math.round((t - start) * 1000) : -1;
            });
            counts[0] += fp.published;
            counts[1] += fp.publishedConfirmed;
            if (!fp.voice.isEmpty()) voice[0] = fp.voice;
            int playable = 0;
            for (FilledPassages.Fill x : fp.fills) {
                Object clip = inside.get(x.clip);
                if (clip == null) continue;
                out.add(new Clip(f.name, x, uriOf(clip)));
                playable++;
            }
            counts[2] += fp.published - playable;
            EppyDiag.log("narration", f.name + ": " + playable + " of " + fp.published + " Filled passages can play ("
                    + fp.fills.size() + " match the text and transcript, " + skipped.size() + " skipped passages)");
        }
    }

    /** Names in the book folder (or a subfolder of it) to a File or a document Uri. */
    private Map<String, Object> children(String folderUri, Object sub) {
        Map<String, Object> out = new HashMap<>();
        Uri folder = Uri.parse(folderUri);
        if ("file".equals(folder.getScheme()) || folderUri.startsWith("/")) {
            File dir = sub instanceof File ? (File) sub : new File(folder.getPath() != null ? folder.getPath() : folderUri);
            File[] fs = dir.listFiles();
            if (fs != null) for (File f : fs) out.put(f.getName(), f);
            return out;
        }
        // The book folder is a document inside the library's tree: list it, not the tree's root (as Transcriber does).
        String parent = DocumentsContract.getDocumentId(sub instanceof Uri ? (Uri) sub : folder);
        Uri list = DocumentsContract.buildChildDocumentsUriUsingTree(folder, parent);
        try (android.database.Cursor cur = app.getContentResolver().query(list, new String[]{
                DocumentsContract.Document.COLUMN_DOCUMENT_ID, DocumentsContract.Document.COLUMN_DISPLAY_NAME}, null, null, null)) {
            while (cur != null && cur.moveToNext()) {
                String name = cur.getString(1);
                if (name != null) out.put(name, DocumentsContract.buildDocumentUriUsingTree(folder, cur.getString(0)));
            }
        }
        return out;
    }

    private static Uri uriOf(Object o) {
        return o instanceof File ? Uri.fromFile((File) o) : (Uri) o;
    }

    private String readText(Object o) throws Exception {
        try (InputStream in = app.getContentResolver().openInputStream(uriOf(o))) {
            if (in == null) throw new java.io.IOException("can't open " + o);
            java.io.ByteArrayOutputStream b = new java.io.ByteArrayOutputStream();
            byte[] buf = new byte[65536];
            int r;
            while ((r = in.read(buf)) > 0) b.write(buf, 0, r);
            return new String(b.toByteArray(), StandardCharsets.UTF_8);
        }
    }

    // ---- watching for cut-outs ----------------------------------------------------------------

    /** Watches every half second while SABP's service runs and the switch is on (idempotent). */
    public void start() {
        if (ticking) return;
        ticking = true;
        main.post(this::tick);
    }

    private void tick() {
        Service s = EppyBridge.getPlayerService();
        if (s == null || (!on() && current == null)) {
            ticking = false;
            disarm();
            return;
        }
        main.postDelayed(this::tick, current != null ? 250 : 500);
        EppyPlayer p = EppyPlayer.get(app);
        if (!p.keepSession()) return;
        if (current != null) {
            guard(p, s);
            return;
        }
        if (!p.isPlaying() || armed != null) return;
        EppyBook b = p.book();
        if (b == null || b.currentFile == null) return;
        int pos = position(s);
        if (pos < 0) return;
        for (Clip c : clips(b)) {
            if (!c.fill.confirmed || failed.contains(c) || !c.file.equals(b.currentFile)) continue;
            if (c == lastClip && SystemClock.elapsedRealtime() - lastClipEnd < 5000) continue;
            int d = decide(pos, c.fill.stopMs, c.fill.resumeMs, p.speed());
            if (d == START) {
                play(c, 0);
                return;
            }
            if (d == ARM) {
                arm(c, p, s);
                return;
            }
        }
    }

    private static int position(Service s) {
        try {
            return EppyBridge.filePositionMs(s);
        } catch (Throwable t) {
            return -1;
        }
    }

    /** Close to a cut-out: the clip is prepared, and the position read every 10 ms until it's reached. */
    private void arm(Clip c, EppyPlayer p, Service s) {
        armed = c;
        ready = newPlayer(c, () -> readyPrepared = true);
        readyPrepared = false;
        Runnable fine = new Runnable() {
            @Override
            public void run() {
                if (armed != c) return;
                int pos = position(s);
                EppyBook b = p.book();
                if (!on() || pos < 0 || !p.isPlaying() || b == null || !c.file.equals(b.currentFile)
                        || pos < c.fill.stopMs - 5000 * Math.max(1f, p.speed())) {
                    disarm();
                    return;
                }
                if (pos < c.fill.stopMs) {
                    main.postDelayed(this, 10);
                    return;
                }
                boolean reached = pos < c.fill.stopMs + 1500; // further on: a seek, not playback reaching it
                if (reached) play(c, 0);
                else disarm();
            }
        };
        main.post(fine);
    }

    private void disarm() {
        armed = null;
        if (ready != null) {
            ready.release();
            ready = null;
        }
    }

    // ---- playing a clip -----------------------------------------------------------------------

    /** The clip playing (or paused), or null. */
    public Clip current() {
        return current;
    }

    public boolean active() {
        return current != null;
    }

    public boolean clipPlaying() {
        return mp != null && prepared && mp.isPlaying();
    }

    public long clipPositionMs() {
        try {
            return mp != null && prepared ? mp.getCurrentPosition() : 0;
        } catch (Throwable t) {
            return 0;
        }
    }

    /** The document word being heard in the clip: {start ms, end ms, word}, or null. */
    public long[] wordNow() {
        Clip c = current;
        if (c == null) return null;
        if (words == null) words = c.fill.words(ReadAlong.get(app).text());
        long ms = clipPositionMs();
        long[] w = null;
        for (long[] x : words) {
            if (x[0] > ms) break;
            w = x;
        }
        return w != null ? w : words.length > 0 ? words[0] : null;
    }

    /** The clip time where a document word is heard (for "Play narration from here"), or 0. */
    public long msOfWord(Clip c, int word) {
        for (long[] x : c.fill.words(ReadAlong.get(app).text())) if (x[2] >= word) return x[0];
        return 0;
    }

    /**
     * Plays a Filled passage from fromMs: SABP pauses where it is, then the clip, then SABP from the pick-up. The
     * service starts first, while SABP's own foreground service still lets eppy start one.
     */
    public void play(Clip c, long fromMs) {
        Service s = EppyBridge.getPlayerService();
        if (c == null || s == null || !exact()) return;
        finish(false);
        MediaPlayer m = armed == c && ready != null ? ready : null;
        boolean wasReady = m != null && readyPrepared;
        if (m != null) ready = null;
        armed = null;
        disarm();
        current = c;
        words = null;
        startedAt = SystemClock.elapsedRealtime();
        EppyBook b = EppyPlayer.get(app).book();
        cutFile = b != null ? b.currentFile : null;
        NarrationService.show(app);
        EppyBridge.send(app, EppyBridge.ACTION_PAUSE);
        cutAtMs = Math.max(0, position(s));
        if (m == null) {
            mp = newPlayer(c, () -> begin(c, fromMs));
            prepared = false;
        } else {
            mp = m;
            prepared = wasReady;
            if (wasReady) begin(c, fromMs);
            else m.setOnPreparedListener(x -> begin(c, fromMs));
        }
        start();
        changed();
    }

    private MediaPlayer newPlayer(Clip c, Runnable onPrepared) {
        MediaPlayer m = new MediaPlayer();
        m.setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH).build());
        m.setOnPreparedListener(x -> onPrepared.run());
        m.setOnErrorListener((x, what, extra) -> {
            if (current == c) fail(c, "error " + what + "/" + extra);
            return true;
        });
        try {
            m.setDataSource(app, c.uri);
            m.prepareAsync();
        } catch (Throwable e) {
            main.post(() -> {
                if (current == c) fail(c, e.getClass().getSimpleName());
            });
        }
        return m;
    }

    private void begin(Clip c, long fromMs) {
        if (current != c || mp == null) return;
        prepared = true;
        try {
            if (fromMs > 0) mp.seekTo((int) fromMs);
            float speed = EppyPlayer.get(app).speed();
            if (Math.abs(speed - 1f) > 0.01f) mp.setPlaybackParams(new PlaybackParams().setSpeed(speed));
            mp.setOnCompletionListener(x -> {
                if (current == c) finish(true);
            });
            if (requestFocus()) mp.start();
        } catch (Throwable e) {
            fail(c, e.getClass().getSimpleName());
            return;
        }
        changed();
    }

    /** It can't play: from now on that passage pauses or offers as before, and the audiobook carries on. */
    private void fail(Clip c, String why) {
        EppyDiag.log("narration", "a Filled passage can't play (" + why + ")");
        failed.add(c);
        finish(false);
        EppyBridge.send(app, EppyBridge.ACTION_PLAY);
    }

    /** Pause or resume the clip (eppy's play button, the notification, SABP's own play during a clip). */
    public void toggle() {
        if (mp == null || !prepared) return;
        try {
            if (mp.isPlaying()) mp.pause();
            else if (requestFocus()) mp.start();
        } catch (Throwable ignored) {
        }
        pausedByFocus = false;
        changed();
    }

    /** Stop: ends the clip; with resume, the audiobook picks up after the passage. */
    public void finish(boolean resume) {
        Clip c = current;
        if (c == null) return;
        current = null;
        words = null;
        lastClip = c;
        lastClipEnd = SystemClock.elapsedRealtime();
        if (mp != null) {
            try {
                mp.release();
            } catch (Throwable ignored) {
            }
            mp = null;
        }
        prepared = false;
        abandonFocus();
        NarrationService.hide(app);
        if (resume) pickUp(c);
        changed();
    }

    private void pickUp(Clip c) {
        EppyPlayer p = EppyPlayer.get(app);
        EppyBook b = p.book();
        Runnable go = () -> {
            Service s = EppyBridge.getPlayerService();
            if (s == null) return;
            EppyBridge.seekToMs(s, (int) c.fill.resumeMs);
            EppyBridge.send(app, EppyBridge.ACTION_PLAY);
            // SABP may rewind a little when it resumes after a pause (its own setting): put it back once.
            main.postDelayed(() -> {
                int pos = position(s);
                if (pos >= 0 && Math.abs(pos - c.fill.resumeMs) > 600 && pos < c.fill.resumeMs + 2000) EppyBridge.seekToMs(s, (int) c.fill.resumeMs);
            }, 400);
        };
        if (b != null && c.file.equals(b.currentFile)) go.run();
        else if (p.jumpTo(c.file, (int) (c.fill.resumeMs / 1000), false)) main.postDelayed(go, 500);
    }

    /** While a clip plays: SABP started playing (a headset button) means toggle; SABP moved means end it there. */
    private void guard(EppyPlayer p, Service s) {
        Clip c = current;
        if (c == null) return;
        EppyBook b = p.book();
        int pos = position(s);
        boolean moved = (b != null && cutFile != null && !cutFile.equals(b.currentFile)) || (pos >= 0 && Math.abs(pos - cutAtMs) > 1500);
        if (moved) {
            finish(false);
            if (!p.isPlaying()) EppyBridge.send(app, EppyBridge.ACTION_PLAY);
            return;
        }
        if (p.isPlaying() && SystemClock.elapsedRealtime() - startedAt > 700) {
            EppyBridge.send(app, EppyBridge.ACTION_PAUSE);
            toggle();
        }
        if (mp != null && prepared) {
            float speed = p.speed();
            try {
                if (mp.isPlaying() && Math.abs(mp.getPlaybackParams().getSpeed() - speed) > 0.01f) mp.setPlaybackParams(new PlaybackParams().setSpeed(speed));
            } catch (Throwable ignored) {
            }
        }
        NarrationService.update(app);
    }

    // ---- audio focus: a call or another app pauses the clip ------------------------------------------

    private boolean requestFocus() {
        AudioManager am = app.getSystemService(AudioManager.class);
        if (am == null) return true;
        if (focus == null) {
            focus = new AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
                    .setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH).build())
                    .setOnAudioFocusChangeListener(this::onFocus, main).build();
        }
        return am.requestAudioFocus(focus) == AudioManager.AUDIOFOCUS_REQUEST_GRANTED;
    }

    private void abandonFocus() {
        AudioManager am = app.getSystemService(AudioManager.class);
        if (am != null && focus != null) am.abandonAudioFocusRequest(focus);
    }

    private void onFocus(int change) {
        if (mp == null || !prepared) return;
        try {
            if (change == AudioManager.AUDIOFOCUS_GAIN) {
                if (pausedByFocus) mp.start();
                pausedByFocus = false;
            } else if (mp.isPlaying()) {
                mp.pause();
                pausedByFocus = change != AudioManager.AUDIOFOCUS_LOSS;
            }
        } catch (Throwable ignored) {
        }
        changed();
    }

    /** "0:42 / 2:13" for the strip and the notification. */
    public String progressText() {
        Clip c = current;
        return c == null ? "" : clock(clipPositionMs()) + " / " + clock(c.fill.clipMs);
    }

    public static String clock(long ms) {
        long s = ms / 1000;
        return s / 60 + ":" + String.format(java.util.Locale.ROOT, "%02d", s % 60);
    }
}
