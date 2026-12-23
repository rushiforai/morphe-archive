package app.tikkamasalla.stremio.tuning;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;

import androidx.media3.common.Format;
import androidx.media3.common.MediaItem;
import androidx.media3.common.Player;
import androidx.media3.common.text.Cue;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.lang.reflect.Method;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.regex.Pattern;

import app.tikkamasalla.stremio.diag.PlaybackDiary;
import app.tikkamasalla.stremio.subs.SubOverlap;

/**
 * Shows an addon subtitle that answered after the first frame without touching the player: stock's way
 * replaces the media item, which flushes the codecs and freezes the picture for seconds. The file is
 * fetched and parsed by Media3's own parser on a background thread and its cues go into stock's
 * SubtitleView in step with the player's clock and subtitle delay, so style and size are stock's. Ends
 * when the item is replaced, the viewer decides otherwise, or the player or view goes away.
 */
final class LateSubs {
    private static final String TAG = "SubtitleGate";
    private static final long MAX_LOOK_MS = 250L;
    private static final int MAX_BYTES = 8 * 1024 * 1024;
    private static final int CONNECT_MS = 8000;
    private static final int READ_MS = 15000;
    private static final int MAX_TRIES = 3;
    /** As stock's PlayerEventListener.onCues, which the cues would have passed through. */
    private static final Pattern LINE_START = Pattern.compile("(^)", Pattern.MULTILINE);
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    /** The one drawing; changed on the main thread only. */
    private static volatile LateSubs active;

    private final Player player;
    private final View view;
    private final Method setCues;
    private final String media;
    private final String wanted;
    private final String playVid;
    private long[] times = new long[0];
    private List<List<Cue>> events = new ArrayList<List<Cue>>();
    /** The event on screen: -1 before the first one, -2 nothing put yet. */
    private int shown = -2;
    private volatile boolean stopped;
    private final Runnable tick = new Runnable() {
        @Override
        public void run() {
            look();
        }
    };

    private LateSubs(Player player, View view, Method setCues, String media, String wanted, String playVid) {
        this.player = player;
        this.view = view;
        this.setCues = setCues;
        this.media = media;
        this.wanted = wanted;
        this.playVid = playVid == null ? "" : playVid;
    }

    /** Main thread. Starts drawing the first of these subtitles that loads; already drawing the first of them: stays. */
    static void draw(Player player, Object view, MediaItem item, List<SubtitleGateCore.Sub> order) throws Exception {
        if (order.isEmpty() || !(view instanceof View)) throw new IllegalStateException("nothing to draw on");
        LateSubs now = active;
        if (now != null && now.player == player && now.wanted.equals(order.get(0).id)) return;
        try {
            List<String> learn = new ArrayList<String>();
            for (SubtitleGateCore.Sub s : order) {
                if (s.id != null && s.id.length() > 0) learn.add(s.id);
            }
            if (!learn.isEmpty()) {
                Context ctx = null;
                try {
                    ctx = ((View) view).getContext();
                } catch (Throwable ignored) {
                    // In-memory only.
                }
                app.tikkamasalla.stremio.introskip.SubPrefetch.rememberFromUrls(ctx, learn);
            }
        } catch (Throwable ignored) {
            // Learning is best effort.
        }
        final List<String[]> tries = new ArrayList<String[]>();
        for (SubtitleGateCore.Sub s : order) {
            for (MediaItem.SubtitleConfiguration c : item.localConfiguration.subtitleConfigurations) {
                if (s.id.equals(c.id) && tries.size() < MAX_TRIES) {
                    tries.add(new String[]{String.valueOf(c.uri), c.mimeType, String.valueOf(s.kind), c.language});
                }
            }
        }
        Method set = view.getClass().getMethod("setCues", List.class);
        if (now != null) now.end("other");
        String curVid = "";
        try {
            curVid = app.tikkamasalla.stremio.oneahead.OneAheadTrigger.currentPlayVid();
        } catch (Throwable ignored) { }
        final LateSubs run = new LateSubs(player, (View) view, set, key(item), order.get(0).id, curVid);
        active = run;
        Thread loader = new Thread(new Runnable() {
            @Override
            public void run() {
                run.load(tries);
            }
        }, "LateSubs");
        loader.setPriority(Thread.MIN_PRIORITY);
        loader.start();
    }

    static boolean drawing(Object player) {
        LateSubs run = active;
        return run != null && run.player == player;
    }

    /** Main thread. Ends the drawing on this player; safe when none runs. */
    static void stop(Object player, String why) {
        LateSubs run = active;
        if (run != null && run.player == player) run.end(why);
    }

    private void end(String why) {
        if (stopped) return;
        stopped = true;
        MAIN.removeCallbacks(tick);
        if (active == this) active = null;
        LateSubsCues.drawing = null;
        if (shown >= 0) put(Collections.<Cue>emptyList());
        Log.i(TAG, "sub.late.off why=" + why);
        PlaybackDiary.ev("sub.late.off", "why", why);
    }

    private void load(List<String[]> tries) {
        long t0 = System.currentTimeMillis();
        try {
            List<String> learn = new ArrayList<String>();
            for (int k = 0; k < tries.size(); k++) {
                String u = tries.get(k)[0];
                if (u != null && u.length() > 0) learn.add(u);
            }
            if (!learn.isEmpty()) {
                Context ctx = null;
                try {
                    ctx = view.getContext();
                } catch (Throwable ignored) {
                    // In-memory only.
                }
                app.tikkamasalla.stremio.introskip.SubPrefetch.rememberFromUrls(ctx, learn);
            }
        } catch (Throwable ignored) {
            // Learning is best effort.
        }
        for (int i = 0; i < tries.size() && !stopped; i++) {
            try {
                String url = tries.get(i)[0];
                String mime = tries.get(i)[1];
                byte[] data = app.tikkamasalla.stremio.introskip.SubPrefetch.bodyForUrl(url);
                if (data != null) {
                    // The prefetched body is the direct addon file, not what the proxy would
                    // serve: pick the parser from its content (WEBVTT header), not the request.
                    mime = app.tikkamasalla.stremio.introskip.SubPrefetch.prefetchedMime(data, mime);
                } else {
                    data = fetch(url);
                }
                Object subtitle = parse(data, mime);
                final long[] t = eventTimes(subtitle);
                final List<List<Cue>> e = eventCues(subtitle, t, data, mime);
                if (t.length == 0) throw new IllegalStateException("no cues");
                long[] bS = new long[0];
                long[] bE = new long[0];
                String[] bT = new String[0];
                try {
                    int ne = Math.min(t.length, e.size());
                    String[] textPerEvent = new String[ne];
                    for (int k = 0; k < ne; k++) {
                        List<Cue> cues = e.get(k);
                        StringBuilder sb = new StringBuilder();
                        if (cues != null) {
                            for (int c = 0; c < cues.size(); c++) {
                                Cue cue = cues.get(c);
                                CharSequence cs = cue == null ? null : cue.text;
                                if (cs == null || cs.length() == 0) continue;
                                if (sb.length() > 0) sb.append('\n');
                                sb.append(cs.toString());
                            }
                        }
                        textPerEvent[k] = sb.toString();
                    }
                    app.tikkamasalla.stremio.introskip.SubGapShadow.Lines ln =
                            app.tikkamasalla.stremio.introskip.SubGapShadow.linesFromEvents(t, textPerEvent);
                    bS = ln.startMs;
                    bE = ln.endMs;
                    bT = ln.text;
                    int subKind = app.tikkamasalla.stremio.subs.SdhLabels.KIND_FULL;
                    if (tries.get(i).length > 2) {
                        try { subKind = Integer.parseInt(tries.get(i)[2]); } catch (Throwable ignored) { }
                    }
                    if (!stopped && subKind == app.tikkamasalla.stremio.subs.SdhLabels.KIND_FULL
                            && !playVid.isEmpty() && bT.length > 0) {
                        List<String> sc = new ArrayList<String>(Math.min(200, bT.length));
                        for (int k = 0; k < bT.length && sc.size() < 200; k++) {
                            if (bT[k] != null && !bT[k].trim().isEmpty()) sc.add(bT[k]);
                        }
                        double score = app.tikkamasalla.stremio.subs.SdhLabels.scoreCues(sc);
                        boolean sdh = score >= app.tikkamasalla.stremio.subs.SdhLabels.SDH_THRESHOLD;
                        if (!sdh && !stopped
                                && playVid.equals(app.tikkamasalla.stremio.oneahead.OneAheadTrigger.currentPlayVid())) {
                            app.tikkamasalla.stremio.subs.SubCues.noteTimed(playVid, bS, bE, bT, true);
                            Log.i(TAG, app.tikkamasalla.stremio.subs.SubCues.gapShadowLine(playVid, 0.0, 0.0));
                            String rs = app.tikkamasalla.stremio.subs.SubCues.recapShadowLineIfIntroKnown(playVid);
                            if (rs != null) Log.i(TAG, rs);
                        }
                    }
                } catch (Throwable ignored) {
                }
                final long[] gS = bS;
                final long[] gE = bE;
                final String[] gT = bT;
                final String vKey = media;
                final long ms = System.currentTimeMillis() - t0;
                final int tried = i;
                MAIN.post(new Runnable() {
                    @Override
                    public void run() {
                        if (stopped) return;
                        events = e;
                        times = t;
                        LateSubsCues.drawingEnglish = "en".equals(
                                app.tikkamasalla.stremio.subs.SdhLabels.normLang(tries.get(tried)[3]));
                        LateSubsCues.drawingName = "late:"
                                + app.tikkamasalla.stremio.subs.SdhLabels.redactUrl(tries.get(tried)[0]);
                        try {
                            app.tikkamasalla.stremio.introskip.SubGapShadow.noteLines(vKey, gS, gE, gT);
                        } catch (Throwable ignored) {
                            Log.w(TAG, "subgap suppressed");
                        }
                        Log.i(TAG, "sub.late.on ms=" + ms + " events=" + t.length + " try=" + tried);
                        PlaybackDiary.ev("sub.late.on", "ms", ms, "events", t.length, "try", tried);
                        look();
                    }
                });
                return;
            } catch (Throwable t) {
                Log.w(TAG, "late subtitle " + i + " failed: " + t.getClass().getSimpleName());
            }
        }
        MAIN.post(new Runnable() {
            @Override
            public void run() {
                end("failed"); // the item stays held: the dialog still offers it
            }
        });
    }

    private static byte[] fetch(String url) throws Exception {
        HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
        try {
            c.setConnectTimeout(CONNECT_MS);
            c.setReadTimeout(READ_MS);
            int code = c.getResponseCode();
            if (code / 100 != 2) throw new IllegalStateException("http " + code);
            InputStream in = c.getInputStream();
            ByteArrayOutputStream out = new ByteArrayOutputStream(128 * 1024);
            byte[] buf = new byte[32 * 1024];
            for (int n; (n = in.read(buf)) > 0; ) {
                out.write(buf, 0, n);
                if (out.size() > MAX_BYTES) throw new IllegalStateException("too large");
            }
            return out.toByteArray();
        } finally {
            c.disconnect();
        }
    }

    /** The parser the text renderer itself uses; extractor classes are not on the compile path, so by name. */
    private static Object parse(byte[] data, String mime) throws Exception {
        Object factory = Class.forName("androidx.media3.extractor.text.DefaultSubtitleParserFactory").newInstance();
        Object parser = factory.getClass().getMethod("create", Format.class)
                .invoke(factory, new Format.Builder().setSampleMimeType(mime).build());
        return parser.getClass().getMethod("parseToLegacySubtitle", byte[].class, int.class, int.class)
                .invoke(parser, data, 0, data.length);
    }

    private static long[] eventTimes(Object subtitle) throws Exception {
        int n = (Integer) subtitle.getClass().getMethod("getEventTimeCount").invoke(subtitle);
        Method at = subtitle.getClass().getMethod("getEventTime", int.class);
        long[] out = new long[n];
        for (int i = 0; i < n; i++) out[i] = (Long) at.invoke(subtitle, i);
        return out;
    }

    @SuppressWarnings("unchecked")
    private static List<List<Cue>> eventCues(Object subtitle, long[] times, byte[] data, String mime) throws Exception {
        Method get = subtitle.getClass().getMethod("getCues", long.class);
        List<List<Cue>> out = new ArrayList<List<Cue>>(times.length);
        for (long t : times) {
            List<Cue> cues = (List<Cue>) get.invoke(subtitle, t);
            List<Cue> tweaked = new ArrayList<Cue>(cues.size());
            for (Cue cue : cues) {
                Cue.Builder b = cue.buildUpon();
                if (cue.text != null) b.setText(LINE_START.matcher(cue.text).replaceAll("‎$1"));
                if (cue.line == -1.0f) b.setLine(Cue.DIMEN_UNSET, Cue.TYPE_UNSET);
                tweaked.add(b.build());
            }
            out.add(tweaked);
        }
        // SRT/VTT overlap: Subrip can deliver one cue per event, so rebuild the true
        // active set from the file intervals and add any missing cue for the merge.
        try {
            if (data != null && data.length > 0 && mime != null
                    && (mime.indexOf("subrip") >= 0 || mime.indexOf("vtt") >= 0
                        || mime.indexOf("srt") >= 0)) {
                List<SubOverlap.Timed> timed = SubOverlap.parseSrtBytes(data);
                if (timed != null && !timed.isEmpty()) {
                    for (int i = 0; i < times.length && i < out.size(); i++) {
                        List<String> active = SubOverlap.activeTexts(timed, times[i]);
                        if (active.size() < 2) continue;
                        List<Cue> cur = out.get(i);
                        if (cur.size() >= active.size()) continue;
                        java.util.HashSet<String> have = new java.util.HashSet<String>();
                        for (int c = 0; c < cur.size(); c++) {
                            CharSequence tx = cur.get(c).text;
                            if (tx != null) have.add(SubOverlap.stripped(tx));
                        }
                        boolean changed = false;
                        for (int a = 0; a < active.size(); a++) {
                            String want = SubOverlap.stripped(active.get(a));
                            if (want.length() == 0 || have.contains(want)) continue;
                            CharSequence fixed = LINE_START.matcher(active.get(a)).replaceAll("‎$1");
                            try {
                                cur.add(new Cue.Builder().setText(fixed).build());
                            } catch (Throwable ignored) {
                                // Keep what parsed.
                                break;
                            }
                            have.add(want);
                            changed = true;
                        }
                        if (changed) {
                            Log.i(TAG, "sub.late.overlap fixed t=" + times[i]);
                        }
                    }
                }
            }
        } catch (Throwable ignored) {
            // Parser path stays as stock.
        }
        return out;
    }

    private void look() {
        if (stopped) return;
        try {
            if (player.getPlaybackState() == Player.STATE_IDLE) {
                end("idle");
                return;
            }
            if (!view.isAttachedToWindow()) {
                end("detached");
                return;
            }
            if (!media.equals(key(player.getCurrentMediaItem()))) {
                end("media");
                return;
            }
            long timeUs = (player.getCurrentPosition() - delayMs()) * 1000L;
            int event = SubtitleGateCore.eventAt(times, timeUs);
            if (event != shown) {
                shown = event;
                put(event < 0 ? Collections.<Cue>emptyList() : events.get(event));
            }
            float speed = player.getPlaybackParameters().speed;
            MAIN.postDelayed(tick, SubtitleGateCore.nextLookMs(times, event, timeUs, MAX_LOOK_MS, speed));
        } catch (Throwable t) {
            Log.w(TAG, "late subtitle stopped: " + t.getClass().getSimpleName());
            end("error");
        }
    }

    /** Stock keeps the delay in its text renderer, behind the wrapper's getter. */
    private long delayMs() {
        try {
            return (Long) player.getClass().getMethod("getSubtitlesDelayMs").invoke(player);
        } catch (Throwable t) {
            return 0L;
        }
    }

    private void put(List<Cue> cues) {
        if (!stopped) LateSubsCues.drawing = cues;
        try {
            setCues.invoke(view, cues);
        } catch (Throwable t) {
            Log.w(TAG, "late subtitle draw failed: " + t.getClass().getSimpleName());
        }
    }

    private static String key(MediaItem item) {
        return item == null || item.localConfiguration == null ? "" : String.valueOf(item.localConfiguration.uri);
    }
}
