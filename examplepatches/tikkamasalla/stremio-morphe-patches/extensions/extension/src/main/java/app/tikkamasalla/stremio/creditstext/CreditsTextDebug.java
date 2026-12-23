package app.tikkamasalla.stremio.creditstext;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Process;
import android.util.Log;

import app.tikkamasalla.stremio.oneahead.demux.ByteBudget;
import app.tikkamasalla.stremio.oneahead.demux.DemuxLog;
import app.tikkamasalla.stremio.oneahead.demux.Demuxer;
import app.tikkamasalla.stremio.oneahead.demux.PlaybackGuard;

import java.io.File;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;

/**
 * D. Log-only run the coordinator triggers on the TV without any skip integration: playback
 * with the playing-intent boolean extra {@code creditstext_debug=true} (copies the forcedsrt
 * {@code getStringExtra} pattern in IntroSkip.java). Without the extra this returns immediately,
 * so normal playback is untouched and no skip behaviour changes.
 *
 * <p>With the extra: background thread, model files verified (CreditsModels pins) or the run
 * logs {@code credits-text start models=missing}; per picked keyframe a ranged read through the
 * paced HttpRangeSource, one MediaCodec decode (DemuxVideoEyes), detection + recognition
 * through the in-app text models, feeding the step-1 rule; then the mandated lines via pure
 * format builders (unit-proven): {@code credits-text start dur=<s> frames=<n>}, per-frame
 * {@code credits-text f t=<s> det=<n> ms=<..>}, {@code credits-text done start=<s|none>
 * frames= bytes= secs= peakMB=}. The stream URL and model URLs are used here and never logged.
 */
public final class CreditsTextDebug {
    public static final String EXTRA = "creditstext_debug";
    static final String TAG = "credits-text";

    private CreditsTextDebug() {
    }

    /** Entry from the player hook: returns at once unless the playing intent carries the extra. */
    public static void maybeRun(Activity activity) {
        Intent intent = null;
        try {
            intent = activity == null ? null : activity.getIntent();
        } catch (Throwable ignored) {
            return;
        }
        if (intent == null) {
            return;
        }
        boolean on = false;
        try {
            on = intent.getBooleanExtra(EXTRA, false);
        } catch (Throwable ignored) {
            return;
        }
        if (!on) {
            return;
        }
        String url = null;
        try {
            url = intent.getDataString();
            if (url == null) {
                url = intent.getStringExtra("url");
            }
        } catch (Throwable ignored) {
            return;
        }
        if (url == null || !(url.startsWith("http://") || url.startsWith("https://"))) {
            Log.i(TAG, "credits-text start url=none");
            return;
        }
        final String u = url;
        final Context ctx;
        try {
            ctx = activity.getApplicationContext();
        } catch (Throwable ignored) {
            return;
        }
        Thread t = new Thread(new Runnable() {
            @Override
            public void run() {
                Process.setThreadPriority(Process.THREAD_PRIORITY_BACKGROUND);
                runOne(ctx, u);
            }
        });
        t.setDaemon(true);
        t.start();
    }

    /** One log-only pass over the tail window. Fail-soft: every failure is one log line. */
    static void runOne(Context ctx, String url) {
        final long wall0 = System.currentTimeMillis();
        DemuxLog log = new DemuxLog() {
            @Override
            public void log(String message) {
                Log.i(TAG, message);
            }
        };
        File modelsDir;
        try {
            File internal = new File(ctx.getFilesDir(), CreditsModels.DIR);
            File extRoot = null;
            try {
                File ext = ctx.getExternalFilesDir(null);
                if (ext != null) {
                    extRoot = new File(ext, CreditsModels.DIR);
                }
            } catch (Throwable ignored) {
                extRoot = null;
            }
            CreditsModels.Selection sel = CreditsModels.ensureModels(internal, extRoot);
            Log.i(TAG, CreditsModels.srcLine(sel.src, sel.files, sel.bytes));
            for (CreditsModels.Bad b : sel.bad) {
                Log.i(TAG, CreditsModels.badLine(b.name, b.why));
            }
            if (!sel.rec.isEmpty()) {
                Log.i(TAG, CreditsModels.recLine(sel.rec));
            }
            Log.i(TAG, CreditsModels.recChLine(sel.recWhy));
            if ("missing".equals(sel.src)) {
                Log.i(TAG, "credits-text start models=missing");
                return;
            }
            modelsDir = internal;
        } catch (Throwable e) {
            Log.i(TAG, "credits-text start files=missing");
            return;
        }
        ByteBudget budget = new ByteBudget(CreditsTextScan.MAX_BYTES);
        DemuxVideoEyes eyes = null;
        try {
            eyes = DemuxVideoEyes.open(url, "Stremio", modelsDir, budget,
                    PlaybackGuard.NONE, log);
        } catch (Throwable e) {
            Log.i(TAG, "credits-text start fail=" + e.getClass().getSimpleName());
            return;
        }
        try {
            double dur = eyes.durationSec();
            Demuxer demuxer = eyes.demuxer();
            List<Double> times = CreditsTextScan.pickTimes(demuxer.keyframes().fromIndex(), dur);
            Collections.sort(times, Collections.<Double>reverseOrder());
            Log.i(TAG, startLine(dur, times.size()));
            final DemuxVideoEyes e = eyes;
            CreditsTextScan.Eyes logging = new CreditsTextScan.Eyes() {
                @Override
                public CreditsTextScan.Det detect(double tSec) throws Exception {
                    CreditsTextScan.Det d = e.detect(tSec);
                    Log.i(TAG, frameLine(d.t, d.boxes.size(), d.detMs + d.decodeMs));
                    return d;
                }

                @Override
                public long recognize(CreditsTextScan.Det d, CreditsRule.RecFrame out)
                        throws Exception {
                    return e.recognize(d, out);
                }

                @Override
                public long bytesRead() {
                    return e.bytesRead();
                }

                @Override
                public boolean cancelled() {
                    return e.cancelled();
                }

                @Override
                public long peakNativeBytes() {
                    return e.peakNativeBytes();
                }
            };
            CreditsTextScan.Result r = CreditsTextScan.scan(times, dur, "",
                    new HashMap<String, Double>(), logging, new CreditsTextScan.Limits(), log);
            Log.i(TAG, doneLine(r.found ? String.valueOf(r.startSec) : "none", r.frames,
                    r.bytes, (System.currentTimeMillis() - wall0) / 1000.0, r.peakNativeMB));
        } catch (Throwable e) {
            Log.i(TAG, "credits-text start fail=" + e.getClass().getSimpleName());
        } finally {
            try {
                eyes.close();
            } catch (Exception ignored) {
            }
        }
    }

    static String startLine(double durSec, int frames) {
        return "credits-text start dur=" + String.format(java.util.Locale.ROOT, "%.1f", durSec)
                + " frames=" + frames;
    }

    static String frameLine(double tSec, int det, long ms) {
        return "credits-text f t=" + String.format(java.util.Locale.ROOT, "%.2f", tSec)
                + " det=" + det + " ms=" + ms;
    }

    static String doneLine(String start, int frames, long bytes, double secs, long peakMB) {
        return "credits-text done start=" + start + " frames=" + frames + " bytes=" + bytes
                + " secs=" + String.format(java.util.Locale.ROOT, "%.1f", secs) + " peakMB=" + peakMB;
    }
}
