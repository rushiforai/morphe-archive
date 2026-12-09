// extensions/youtubetvunplugged/src/main/java/app/zaxor/extension/youtubetvunplugged/YouTubeTvUnpluggedWaveVHelpers.java
// Java / Android API 26+ / 6 Wave V OLED Bug Dimmer, D-Pad Surf Debounce, Audio Leveler, EPG A11y, Sleep & Low-RAM Trim Engines

package app.zaxor.extension.youtubetvunplugged;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import android.media.AudioManager;
import android.os.Handler;
import android.os.Looper;
import android.view.KeyEvent;
import android.widget.Toast;

import java.io.File;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicBoolean;

@SuppressWarnings("unused")
public final class YouTubeTvUnpluggedWaveVHelpers {

    private static final String PREFS_NAME = "zaxor_youtubetvunplugged_wavev";
    private static final String KEY_DEBOUNCE_MS = "ytvu_surf_debounce_ms";
    private static final String KEY_CACHE_CAP_MB = "ytvu_cache_cap_mb";

    private static final int DEFAULT_DEBOUNCE_MS = 280;
    private static final int DEFAULT_CACHE_CAP_MB = 36;
    private static final long SLEEP_FADEOUT_MS = 60_000L;
    private static final long SLEEP_TICK_MS = 1_000L;

    private static final AtomicBoolean CACHE_TRIM_RUNNING = new AtomicBoolean(false);
    private static final AtomicBoolean SLEEP_TICKER_ACTIVE = new AtomicBoolean(false);

    private static volatile SharedPreferences prefs;
    private static volatile int lastChannelKey = 0;
    private static volatile long lastChannelKeyMs = 0L;
    private static volatile long sleepDeadlineMs = 0L;
    private static volatile Handler sleepHandler;
    private static volatile Runnable sleepTickRunnable;

    private YouTubeTvUnpluggedWaveVHelpers() {
    }

    public static void init(Context ctx) {
        if (ctx == null) return;
        Context app = ctx.getApplicationContext();
        Context target = app != null ? app : ctx;
        if (prefs == null) {
            synchronized (YouTubeTvUnpluggedWaveVHelpers.class) {
                if (prefs == null) prefs = target.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
            }
        }
    }

    static void initForTests(SharedPreferences p) {
        prefs = p;
    }

    static void clearForTests() {
        stopSleepTimerTicker();
        prefs = null;
        lastChannelKey = 0;
        lastChannelKeyMs = 0L;
        sleepDeadlineMs = 0L;
        CACHE_TRIM_RUNNING.set(false);
    }

    public static void onApplicationCreate(Application app) {
        if (app == null) return;
        init(app);
        if (YouTubeTvUnpluggedCore.isActive(YouTubeTvUnpluggedCore.Feature.LOW_RAM_ATV_CACHE_TRIM)) {
            try {
                File cache = app.getCacheDir();
                if (cache != null) {
                    scheduleBackgroundCacheTrim(cache, getCacheCapMb() * 1024L * 1024L);
                }
            } catch (Throwable ignored) {
            }
        }
    }

    public static void onActivityResumed(Activity a) {
        if (a == null || a instanceof YouTubeTvUnpluggedSettingsActivity) return;
        init(a);
        if (isSleepTimerArmed()) {
            onSleepTimerTick(System.currentTimeMillis());
            if (isSleepTimerArmed()) {
                startSleepTimerTicker();
            }
        }
    }

    public static boolean scheduleBackgroundCacheTrim(final File cacheDir, final long capBytes) {
        if (cacheDir == null || capBytes < 0L || !YouTubeTvUnpluggedCore.isActive(YouTubeTvUnpluggedCore.Feature.LOW_RAM_ATV_CACHE_TRIM)) {
            return false;
        }
        if (!CACHE_TRIM_RUNNING.compareAndSet(false, true)) {
            return false;
        }
        Thread worker = new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    enforceLowRamCacheCapBytes(cacheDir, capBytes);
                } catch (Throwable ignored) {
                } finally {
                    CACHE_TRIM_RUNNING.set(false);
                }
            }
        }, "zaxor-ytvu-cache-trim");
        worker.setDaemon(true);
        worker.setPriority(Thread.MIN_PRIORITY);
        worker.start();
        return true;
    }

    public static boolean isCacheTrimRunning() {
        return CACHE_TRIM_RUNNING.get();
    }

    public static boolean hasActiveCobaltFeatures() {
        return YouTubeTvUnpluggedCore.isActive(YouTubeTvUnpluggedCore.Feature.OLED_BURNIN_CHANNEL_BUG_DIM)
                || YouTubeTvUnpluggedCore.isActive(YouTubeTvUnpluggedCore.Feature.NIGHT_MODE_VOLUME_LEVELER)
                || YouTubeTvUnpluggedCore.isActive(YouTubeTvUnpluggedCore.Feature.HIGH_CONTRAST_EPG_TEXT)
                || isSleepTimerArmed();
    }

    // 1. OLED_BURNIN_CHANNEL_BUG_DIM
    public static float computeChannelBugDimOpacity() {
        if (!YouTubeTvUnpluggedCore.isActive(YouTubeTvUnpluggedCore.Feature.OLED_BURNIN_CHANNEL_BUG_DIM)) {
            return 0.0f;
        }
        YouTubeTvUnpluggedCore.hit(YouTubeTvUnpluggedCore.Feature.OLED_BURNIN_CHANNEL_BUG_DIM.featureId);
        return 0.35f;
    }

    public static String getChannelBugDimCss() {
        if (!YouTubeTvUnpluggedCore.isActive(YouTubeTvUnpluggedCore.Feature.OLED_BURNIN_CHANNEL_BUG_DIM)) {
            return "";
        }
        return "#zaxor-oled-bug-dim{position:fixed;right:0;bottom:0;width:16vw;height:14vh;pointer-events:none;background:radial-gradient(circle at 80% 80%,rgba(0,0,0,0.42),rgba(0,0,0,0));z-index:2147483640;}";
    }

    // 2. DPAD_CHANNEL_SURF_DEBOUNCE
    public static int getSurfDebounceMs() {
        SharedPreferences p = prefs;
        return p == null ? DEFAULT_DEBOUNCE_MS : Math.max(150, Math.min(600, p.getInt(KEY_DEBOUNCE_MS, DEFAULT_DEBOUNCE_MS)));
    }

    public static void setSurfDebounceMs(int ms) {
        SharedPreferences p = prefs;
        if (p != null) p.edit().putInt(KEY_DEBOUNCE_MS, Math.max(150, Math.min(600, ms))).commit();
    }

    public static boolean isChannelSurfKey(int keyCode) {
        return keyCode == KeyEvent.KEYCODE_CHANNEL_UP
                || keyCode == KeyEvent.KEYCODE_CHANNEL_DOWN
                || keyCode == KeyEvent.KEYCODE_DPAD_UP
                || keyCode == KeyEvent.KEYCODE_DPAD_DOWN;
    }

    public static boolean shouldDebounceChannelKey(int keyCode, long nowMs) {
        if (!YouTubeTvUnpluggedCore.isActive(YouTubeTvUnpluggedCore.Feature.DPAD_CHANNEL_SURF_DEBOUNCE)) {
            return false;
        }
        if (!isChannelSurfKey(keyCode)) {
            return false;
        }
        int window = getSurfDebounceMs();
        if (keyCode == lastChannelKey && nowMs >= lastChannelKeyMs && (nowMs - lastChannelKeyMs) < window) {
            YouTubeTvUnpluggedCore.hit(YouTubeTvUnpluggedCore.Feature.DPAD_CHANNEL_SURF_DEBOUNCE.featureId);
            return true;
        }
        lastChannelKey = keyCode;
        lastChannelKeyMs = nowMs;
        return false;
    }

    public static boolean shouldDebounceChannelKeyNow(int keyCode) {
        return shouldDebounceChannelKey(keyCode, System.currentTimeMillis());
    }

    // 3. NIGHT_MODE_VOLUME_LEVELER
    public static float computeLeveledVolume(float rawLevel) {
        if (!YouTubeTvUnpluggedCore.isActive(YouTubeTvUnpluggedCore.Feature.NIGHT_MODE_VOLUME_LEVELER)) {
            return rawLevel;
        }
        float clamped = Math.max(0.0f, Math.min(1.0f, rawLevel));
        float leveled = clamped <= 0.60f ? clamped : (0.60f + (clamped - 0.60f) * 0.30f);
        YouTubeTvUnpluggedCore.hit(YouTubeTvUnpluggedCore.Feature.NIGHT_MODE_VOLUME_LEVELER.featureId);
        return leveled;
    }

    // 4. HIGH_CONTRAST_EPG_TEXT
    public static String getHighContrastEpgCss() {
        if (!YouTubeTvUnpluggedCore.isActive(YouTubeTvUnpluggedCore.Feature.HIGH_CONTRAST_EPG_TEXT)) {
            return "";
        }
        YouTubeTvUnpluggedCore.hit(YouTubeTvUnpluggedCore.Feature.HIGH_CONTRAST_EPG_TEXT.featureId);
        return "[role=\"grid\"] *,[class*=\"epg\"] *,[class*=\"guide\"] *{color:#FFFFFF!important;text-shadow:0 1px 2px #000!important;}[aria-selected=\"true\"],:focus{outline:3px solid #FFEA00!important;}";
    }

    // 5. SLEEP_TIMER_ATV_SHUTDOWN
    public static void armSleepTimerMinutes(int minutes, long nowMs) {
        if (minutes <= 0) {
            cancelSleepTimer();
            return;
        }
        int clamped = Math.max(10, Math.min(240, minutes));
        sleepDeadlineMs = nowMs + clamped * 60_000L;
        if (YouTubeTvUnpluggedCore.isActive(YouTubeTvUnpluggedCore.Feature.SLEEP_TIMER_ATV_SHUTDOWN)) {
            startSleepTimerTicker();
            YouTubeTvUnpluggedCore.syncCobaltDomState();
        }
    }

    public static void cancelSleepTimer() {
        sleepDeadlineMs = 0L;
        stopSleepTimerTicker();
        YouTubeTvUnpluggedCore.syncCobaltDomState();
    }

    public static boolean isSleepTimerArmed() {
        return YouTubeTvUnpluggedCore.isActive(YouTubeTvUnpluggedCore.Feature.SLEEP_TIMER_ATV_SHUTDOWN) && sleepDeadlineMs > 0L;
    }

    public static long getSleepRemainingSeconds(long nowMs) {
        if (!isSleepTimerArmed()) {
            return 0L;
        }
        return Math.max(0L, (sleepDeadlineMs - nowMs) / 1000L);
    }

    public static float computeSleepFadeFactor(long nowMs) {
        if (!YouTubeTvUnpluggedCore.isActive(YouTubeTvUnpluggedCore.Feature.SLEEP_TIMER_ATV_SHUTDOWN) || sleepDeadlineMs <= 0L) {
            return 1.0f;
        }
        long rem = sleepDeadlineMs - nowMs;
        if (rem <= 0L) {
            YouTubeTvUnpluggedCore.hit(YouTubeTvUnpluggedCore.Feature.SLEEP_TIMER_ATV_SHUTDOWN.featureId);
            return 0.0f;
        }
        if (rem < SLEEP_FADEOUT_MS) {
            YouTubeTvUnpluggedCore.hit(YouTubeTvUnpluggedCore.Feature.SLEEP_TIMER_ATV_SHUTDOWN.featureId);
            return Math.max(0.0f, Math.min(1.0f, (float) rem / (float) SLEEP_FADEOUT_MS));
        }
        return 1.0f;
    }

    public static boolean isSleepTimerExpired(long nowMs) {
        if (!YouTubeTvUnpluggedCore.isActive(YouTubeTvUnpluggedCore.Feature.SLEEP_TIMER_ATV_SHUTDOWN) || sleepDeadlineMs <= 0L) {
            return false;
        }
        boolean expired = nowMs >= sleepDeadlineMs;
        if (expired) YouTubeTvUnpluggedCore.hit(YouTubeTvUnpluggedCore.Feature.SLEEP_TIMER_ATV_SHUTDOWN.featureId);
        return expired;
    }

    public static boolean onSleepTimerTick(long nowMs) {
        if (!YouTubeTvUnpluggedCore.isActive(YouTubeTvUnpluggedCore.Feature.SLEEP_TIMER_ATV_SHUTDOWN) || sleepDeadlineMs <= 0L) {
            stopSleepTimerTicker();
            return false;
        }
        float fade = computeSleepFadeFactor(nowMs);
        long remSec = getSleepRemainingSeconds(nowMs);
        boolean expired = isSleepTimerExpired(nowMs);
        YouTubeTvUnpluggedCore.applySleepFadeToCobalt(fade, remSec, expired);
        if (expired) {
            sleepDeadlineMs = 0L;
            stopSleepTimerTicker();
            Activity act = YouTubeTvUnpluggedCore.getActiveActivity();
            if (act != null) {
                dispatchGentleMediaPause(act);
                try {
                    Toast.makeText(act,
                            YouTubeTvUnpluggedCore.t("Android TV sleep timer finished — pausing playback", "Đã hết hẹn giờ ngủ Android TV — đang tạm dừng phát"),
                            Toast.LENGTH_LONG).show();
                } catch (Throwable ignored) {
                }
                try {
                    if (!act.isFinishing() && !act.isDestroyed()) {
                        act.finish();
                    }
                } catch (Throwable ignored) {
                }
            }
            return true;
        }
        return false;
    }

    private static void dispatchGentleMediaPause(Context ctx) {
        if (ctx == null) return;
        try {
            AudioManager am = (AudioManager) ctx.getSystemService(Context.AUDIO_SERVICE);
            if (am != null) {
                am.dispatchMediaKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_MEDIA_PAUSE));
                am.dispatchMediaKeyEvent(new KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_MEDIA_PAUSE));
            }
        } catch (Throwable ignored) {
        }
    }

    private static void startSleepTimerTicker() {
        try {
            Looper main = Looper.getMainLooper();
            if (main == null) return;
            if (!SLEEP_TICKER_ACTIVE.compareAndSet(false, true)) return;
            final Handler h = new Handler(main);
            sleepHandler = h;
            Runnable tick = new Runnable() {
                @Override
                public void run() {
                    if (!SLEEP_TICKER_ACTIVE.get()) return;
                    boolean finished = onSleepTimerTick(System.currentTimeMillis());
                    if (!finished && SLEEP_TICKER_ACTIVE.get() && isSleepTimerArmed()) {
                        h.postDelayed(this, SLEEP_TICK_MS);
                    } else {
                        SLEEP_TICKER_ACTIVE.set(false);
                    }
                }
            };
            sleepTickRunnable = tick;
            h.postDelayed(tick, SLEEP_TICK_MS);
        } catch (Throwable ignored) {
            SLEEP_TICKER_ACTIVE.set(false);
        }
    }

    public static void stopSleepTimerTicker() {
        SLEEP_TICKER_ACTIVE.set(false);
        try {
            Handler h = sleepHandler;
            Runnable r = sleepTickRunnable;
            if (h != null && r != null) h.removeCallbacks(r);
        } catch (Throwable ignored) {
        }
        sleepTickRunnable = null;
    }

    // 6. LOW_RAM_ATV_CACHE_TRIM
    public static int getCacheCapMb() {
        SharedPreferences p = prefs;
        return p == null ? DEFAULT_CACHE_CAP_MB : Math.max(12, Math.min(192, p.getInt(KEY_CACHE_CAP_MB, DEFAULT_CACHE_CAP_MB)));
    }

    public static void setCacheCapMb(int mb) {
        SharedPreferences p = prefs;
        if (p != null) p.edit().putInt(KEY_CACHE_CAP_MB, Math.max(12, Math.min(192, mb))).commit();
    }

    private static final class Entry {
        final Path p;
        final long size;
        final long mtime;
        Entry(Path p, long size, long mtime) { this.p = p; this.size = size; this.mtime = mtime; }
    }

    public static long enforceLowRamCacheCapBytes(File cacheDir, long capBytes) {
        if (cacheDir == null || capBytes < 0L || !YouTubeTvUnpluggedCore.isActive(YouTubeTvUnpluggedCore.Feature.LOW_RAM_ATV_CACHE_TRIM)) {
            return 0L;
        }
        try {
            Path root = cacheDir.toPath();
            if (!Files.exists(root, LinkOption.NOFOLLOW_LINKS) || Files.isSymbolicLink(root)) return 0L;
            Path canon = root.toRealPath();
            List<Entry> list = new ArrayList<>();
            long total = scanFiles(canon, canon, list, 0);
            if (total <= capBytes) return 0L;
            Collections.sort(list, new Comparator<Entry>() {
                @Override public int compare(Entry a, Entry b) { return Long.compare(a.mtime, b.mtime); }
            });
            long freed = 0L;
            long rem = total;
            for (Entry e : list) {
                if (rem <= capBytes) break;
                if (Files.deleteIfExists(e.p)) {
                    freed += e.size;
                    rem -= e.size;
                }
            }
            if (freed > 0L) YouTubeTvUnpluggedCore.hit(YouTubeTvUnpluggedCore.Feature.LOW_RAM_ATV_CACHE_TRIM.featureId);
            return freed;
        } catch (Throwable ignored) {
            return 0L;
        }
    }

    private static long scanFiles(Path canon, Path dir, List<Entry> out, int depth) {
        if (dir == null || depth > 5) return 0L;
        long sum = 0L;
        try {
            if (Files.isSymbolicLink(dir) || !dir.toRealPath().startsWith(canon)) return 0L;
            try (DirectoryStream<Path> ds = Files.newDirectoryStream(dir)) {
                for (Path child : ds) {
                    BasicFileAttributes a = Files.readAttributes(child, BasicFileAttributes.class, LinkOption.NOFOLLOW_LINKS);
                    if (a.isSymbolicLink() || !child.toRealPath(LinkOption.NOFOLLOW_LINKS).startsWith(canon)) continue;
                    if (a.isDirectory()) sum += scanFiles(canon, child, out, depth + 1);
                    else if (a.isRegularFile()) {
                        out.add(new Entry(child, a.size(), a.lastModifiedTime().toMillis()));
                        sum += a.size();
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return sum;
    }

    public static String buildWaveVJsSnippet() {
        boolean bugDim = YouTubeTvUnpluggedCore.isActive(YouTubeTvUnpluggedCore.Feature.OLED_BURNIN_CHANNEL_BUG_DIM);
        boolean nightVol = YouTubeTvUnpluggedCore.isActive(YouTubeTvUnpluggedCore.Feature.NIGHT_MODE_VOLUME_LEVELER);
        boolean hcEpg = YouTubeTvUnpluggedCore.isActive(YouTubeTvUnpluggedCore.Feature.HIGH_CONTRAST_EPG_TEXT);
        boolean sleepActive = isSleepTimerArmed();
        long now = System.currentTimeMillis();
        float sleepFade = sleepActive ? computeSleepFadeFactor(now) : 1.0f;
        long sleepRemSec = sleepActive ? getSleepRemainingSeconds(now) : 0L;
        StringBuilder sb = new StringBuilder();
        sb.append("window.__zaxorTvuV={bugDim:").append(bugDim)
                .append(",nightVol:").append(nightVol)
                .append(",hcEpg:").append(hcEpg)
                .append(",sleepActive:").append(sleepActive)
                .append(",sleepFade:").append(String.format(Locale.US, "%.3f", sleepFade))
                .append(",sleepRemainingSec:").append(sleepRemSec).append("};");
        if (bugDim) {
            sb.append("try{var bs=document.getElementById('zaxor-bug-css')||document.createElement('style');")
                    .append("bs.id='zaxor-bug-css';bs.textContent='").append(getChannelBugDimCss())
                    .append("';if(!bs.parentNode&&document.head)document.head.appendChild(bs);")
                    .append("if(!document.getElementById('zaxor-oled-bug-dim')&&document.body){var d=document.createElement('div');d.id='zaxor-oled-bug-dim';document.body.appendChild(d);}")
                    .append("if(!window.__zaxorTvuOledTimer){var s=0;window.__zaxorTvuOledTimer=setInterval(function(){try{")
                    .append("if(!window.__zaxorTvuV||!window.__zaxorTvuV.bugDim){if(document.body){document.body.style.transform='';document.body.style.transformOrigin='';}return;}")
                    .append("s=(s+1)%4;var x=(s===1||s===2)?2:0;var y=(s===2||s===3)?2:0;")
                    .append("if(document.body){document.body.style.transformOrigin='center center';document.body.style.transform='translate('+x+'px,'+y+'px)';}}catch(e){}},60000);}}catch(e){}");
        } else {
            sb.append("try{if(window.__zaxorTvuOledTimer){clearInterval(window.__zaxorTvuOledTimer);window.__zaxorTvuOledTimer=null;}")
                    .append("var bs=document.getElementById('zaxor-bug-css');if(bs)bs.remove();")
                    .append("var d=document.getElementById('zaxor-oled-bug-dim');if(d)d.remove();")
                    .append("var os=document.getElementById('zaxor-overscan-css');if(os)os.remove();")
                    .append("var clk=document.getElementById('zaxor-clock-hud');if(clk)clk.remove();")
                    .append("if(document.body){document.body.style.transform='';document.body.style.transformOrigin='';}}catch(e){}");
        }
        if (hcEpg) {
            sb.append("try{var es=document.getElementById('zaxor-epg-css')||document.createElement('style');")
                    .append("es.id='zaxor-epg-css';es.textContent='").append(getHighContrastEpgCss())
                    .append("';if(!es.parentNode&&document.head)document.head.appendChild(es);}catch(e){}");
        } else {
            sb.append("try{var es=document.getElementById('zaxor-epg-css');if(es)es.remove();}catch(e){}");
        }
        if (nightVol) {
            sb.append("if(!window.__zaxorTvuCompTimer){window.__zaxorTvuCompTimer=setInterval(function(){try{")
                    .append("var v=document.querySelector('video');if(!v)return;")
                    .append("if(v.__zxLvNode){if(window.__zaxorTvuV&&window.__zaxorTvuV.nightVol){v.__zxLvNode.threshold.value=-26;v.__zxLvNode.ratio.value=10;}return;}")
                    .append("if(window.__zaxorTvuV&&window.__zaxorTvuV.nightVol&&window.AudioContext){")
                    .append("var ac=new window.AudioContext();var src=ac.createMediaElementSource(v);var c=ac.createDynamicsCompressor();")
                    .append("c.threshold.value=-26;c.ratio.value=10;src.connect(c);c.connect(ac.destination);v.__zxLv=true;v.__zxLvNode=c;")
                    .append("}}catch(e){}},3000);}");
        } else {
            sb.append("try{if(window.__zaxorTvuCompTimer){clearInterval(window.__zaxorTvuCompTimer);window.__zaxorTvuCompTimer=null;}")
                    .append("var v=document.querySelector('video');if(v&&v.__zxLvNode){v.__zxLvNode.threshold.value=0;v.__zxLvNode.ratio.value=1;}}catch(e){}");
        }
        if (sleepActive) {
            sb.append("try{var v=document.querySelector('video');if(v){if(typeof v.__zaxorTvuOrigVol!=='number')v.__zaxorTvuOrigVol=v.volume;")
                    .append("var mult=window.__zaxorTvuV.sleepFade;if(mult<=0){v.volume=0;v.pause();}else if(mult<1){v.volume=Math.max(0,Math.min(1,v.__zaxorTvuOrigVol*mult));}}")
                    .append("var sh=document.getElementById('zaxor-tvu-sleep-hud');if(window.__zaxorTvuV.sleepRemainingSec>0&&window.__zaxorTvuV.sleepRemainingSec<=60){")
                    .append("if(!sh&&document.body){sh=document.createElement('div');sh.id='zaxor-tvu-sleep-hud';")
                    .append("sh.style.cssText='position:fixed;top:24px;right:28px;padding:8px 14px;border-radius:12px;background:rgba(0,0,0,0.82);color:#FFF;font:700 16px sans-serif;z-index:2147483645;pointer-events:none;';document.body.appendChild(sh);}")
                    .append("if(sh)sh.textContent='Sleep '+window.__zaxorTvuV.sleepRemainingSec+'s';}else if(sh){sh.remove();}}catch(e){}");
        } else {
            sb.append("try{var sh=document.getElementById('zaxor-tvu-sleep-hud');if(sh)sh.remove();")
                    .append("var v=document.querySelector('video');if(v&&typeof v.__zaxorTvuOrigVol==='number'){v.volume=v.__zaxorTvuOrigVol;delete v.__zaxorTvuOrigVol;}}catch(e){}");
        }
        return sb.toString();
    }
}
