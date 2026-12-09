// extensions/youtubetv/src/main/java/app/zaxor/extension/youtubetv/YouTubeTvWaveVHelpers.java
// Java / Android API 26+ / 6 Wave V OLED, Audio, D-Pad, Accessibility & Low-RAM Engines for YouTube for Android TV X0R

package app.zaxor.extension.youtubetv;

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
public final class YouTubeTvWaveVHelpers {

    private static final String PREFS_NAME = "zaxor_youtubetv_wavev";
    private static final String KEY_CACHE_CAP_MB = "yttv_cache_cap_mb";
    private static final int DEFAULT_CACHE_CAP_MB = 48;
    private static final long FAST_SEEK_CHAIN_MS = 700L;
    private static final long SLEEP_FADEOUT_MS = 60_000L;
    private static final long SLEEP_TICK_MS = 1_000L;

    private static final AtomicBoolean CACHE_TRIM_RUNNING = new AtomicBoolean(false);
    private static final AtomicBoolean SLEEP_TICKER_ACTIVE = new AtomicBoolean(false);

    private static volatile SharedPreferences prefs;
    private static volatile int lastSeekKey = 0;
    private static volatile long lastSeekTimeMs = 0L;
    private static volatile int seekStreak = 0;
    private static volatile int lastFastSeekSeconds = 10;
    private static volatile long sleepDeadlineMs = 0L;
    private static volatile Handler sleepHandler;
    private static volatile Runnable sleepTickRunnable;

    private YouTubeTvWaveVHelpers() {
    }

    public static void init(Context ctx) {
        if (ctx == null) return;
        Context app = ctx.getApplicationContext();
        Context target = app != null ? app : ctx;
        if (prefs == null) {
            synchronized (YouTubeTvWaveVHelpers.class) {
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
        lastSeekKey = 0;
        lastSeekTimeMs = 0L;
        seekStreak = 0;
        lastFastSeekSeconds = 10;
        sleepDeadlineMs = 0L;
        CACHE_TRIM_RUNNING.set(false);
    }

    public static void onApplicationCreate(Application app) {
        if (app == null) return;
        init(app);
        if (YouTubeTvCore.isActive(YouTubeTvCore.Feature.STARTUP_MEMORY_TRIM_GUARD)) {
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
        if (a == null || a instanceof YouTubeTvSettingsActivity) return;
        init(a);
        if (isSleepTimerArmed()) {
            onSleepTimerTick(System.currentTimeMillis());
            if (isSleepTimerArmed()) {
                startSleepTimerTicker();
            }
        }
    }

    public static boolean scheduleBackgroundCacheTrim(final File cacheDir, final long capBytes) {
        if (cacheDir == null || capBytes < 0L || !YouTubeTvCore.isActive(YouTubeTvCore.Feature.STARTUP_MEMORY_TRIM_GUARD)) {
            return false;
        }
        if (!CACHE_TRIM_RUNNING.compareAndSet(false, true)) {
            return false;
        }
        Thread worker = new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    enforceStartupCacheCapBytes(cacheDir, capBytes);
                } catch (Throwable ignored) {
                } finally {
                    CACHE_TRIM_RUNNING.set(false);
                }
            }
        }, "zaxor-yttv-cache-trim");
        worker.setDaemon(true);
        worker.setPriority(Thread.MIN_PRIORITY);
        worker.start();
        return true;
    }

    public static boolean isCacheTrimRunning() {
        return CACHE_TRIM_RUNNING.get();
    }

    public static boolean hasActiveCobaltFeatures() {
        return YouTubeTvCore.isActive(YouTubeTvCore.Feature.OLED_BURNIN_PIXEL_SHIFT)
                || YouTubeTvCore.isActive(YouTubeTvCore.Feature.NIGHT_AUDIO_DYNAMIC_COMPRESS)
                || YouTubeTvCore.isActive(YouTubeTvCore.Feature.DPAD_FAST_SEEK_MULTIPLIER)
                || YouTubeTvCore.isActive(YouTubeTvCore.Feature.HIGH_CONTRAST_TV_CAPTIONS)
                || isSleepTimerArmed();
    }

    // 1. OLED_BURNIN_PIXEL_SHIFT
    public static int[] computePixelShiftPx(long epochMinutes) {
        if (!YouTubeTvCore.isActive(YouTubeTvCore.Feature.OLED_BURNIN_PIXEL_SHIFT)) {
            return new int[]{0, 0};
        }
        int step = (int) (Math.abs(epochMinutes) % 4L);
        YouTubeTvCore.hit(YouTubeTvCore.Feature.OLED_BURNIN_PIXEL_SHIFT.featureId);
        switch (step) {
            case 1: return new int[]{2, 0};
            case 2: return new int[]{2, 2};
            case 3: return new int[]{0, 2};
            default: return new int[]{0, 0};
        }
    }

    // 2. NIGHT_AUDIO_DYNAMIC_COMPRESS
    public static float computeNightAudioGain(float rawGain) {
        if (!YouTubeTvCore.isActive(YouTubeTvCore.Feature.NIGHT_AUDIO_DYNAMIC_COMPRESS)) {
            return rawGain;
        }
        float clamped = Math.max(0.0f, Math.min(1.0f, rawGain));
        // Soft-knee dynamic range compression keeping quiet speech clear while taming peaks above 0.65
        float out = clamped <= 0.65f ? clamped : (0.65f + (clamped - 0.65f) * 0.35f);
        YouTubeTvCore.hit(YouTubeTvCore.Feature.NIGHT_AUDIO_DYNAMIC_COMPRESS.featureId);
        return out;
    }

    // 3. DPAD_FAST_SEEK_MULTIPLIER
    public static void onRemoteKey(int keyCode) {
        if (keyCode == KeyEvent.KEYCODE_DPAD_LEFT || keyCode == KeyEvent.KEYCODE_DPAD_RIGHT) {
            int seconds = computeFastSeekSeconds(keyCode, System.currentTimeMillis());
            lastFastSeekSeconds = seconds;
            if (YouTubeTvCore.isActive(YouTubeTvCore.Feature.DPAD_FAST_SEEK_MULTIPLIER)) {
                int direction = keyCode == KeyEvent.KEYCODE_DPAD_LEFT ? -1 : 1;
                YouTubeTvCore.dispatchFastSeekToCobalt(seconds, direction);
            }
        }
    }

    public static int getLastFastSeekSeconds() {
        if (!YouTubeTvCore.isActive(YouTubeTvCore.Feature.DPAD_FAST_SEEK_MULTIPLIER)) {
            return 10;
        }
        return lastFastSeekSeconds;
    }

    public static int computeFastSeekSeconds(int keyCode, long nowMs) {
        if (!YouTubeTvCore.isActive(YouTubeTvCore.Feature.DPAD_FAST_SEEK_MULTIPLIER)) {
            lastFastSeekSeconds = 10;
            return 10;
        }
        if (keyCode != KeyEvent.KEYCODE_DPAD_LEFT && keyCode != KeyEvent.KEYCODE_DPAD_RIGHT) {
            return 10;
        }
        if (keyCode == lastSeekKey && nowMs >= lastSeekTimeMs && (nowMs - lastSeekTimeMs) <= FAST_SEEK_CHAIN_MS) {
            seekStreak = Math.min(4, seekStreak + 1);
        } else {
            seekStreak = 1;
        }
        lastSeekKey = keyCode;
        lastSeekTimeMs = nowMs;
        YouTubeTvCore.hit(YouTubeTvCore.Feature.DPAD_FAST_SEEK_MULTIPLIER.featureId);
        int result;
        switch (seekStreak) {
            case 1: result = 10; break;
            case 2: result = 20; break;
            case 3: result = 30; break;
            default: result = 60; break;
        }
        lastFastSeekSeconds = result;
        return result;
    }

    // 4. HIGH_CONTRAST_TV_CAPTIONS
    public static String getHighContrastCaptionCss() {
        if (!YouTubeTvCore.isActive(YouTubeTvCore.Feature.HIGH_CONTRAST_TV_CAPTIONS)) {
            return "";
        }
        YouTubeTvCore.hit(YouTubeTvCore.Feature.HIGH_CONTRAST_TV_CAPTIONS.featureId);
        return ".ytp-caption-segment,.caption-window{color:#FFFFFF!important;background:rgba(0,0,0,0.88)!important;font-weight:700!important;text-shadow:0 2px 4px #000!important;}";
    }

    // 5. SLEEP_TIMER_TV_FADEOUT
    public static void armSleepTimerMinutes(int minutes, long nowMs) {
        if (minutes <= 0) {
            cancelSleepTimer();
            return;
        }
        int clamped = Math.max(5, Math.min(240, minutes));
        sleepDeadlineMs = nowMs + clamped * 60_000L;
        if (YouTubeTvCore.isActive(YouTubeTvCore.Feature.SLEEP_TIMER_TV_FADEOUT)) {
            startSleepTimerTicker();
            YouTubeTvCore.syncCobaltDomState();
        }
    }

    public static void cancelSleepTimer() {
        sleepDeadlineMs = 0L;
        stopSleepTimerTicker();
        YouTubeTvCore.syncCobaltDomState();
    }

    public static boolean isSleepTimerArmed() {
        return YouTubeTvCore.isActive(YouTubeTvCore.Feature.SLEEP_TIMER_TV_FADEOUT) && sleepDeadlineMs > 0L;
    }

    public static long getSleepRemainingSeconds(long nowMs) {
        if (!isSleepTimerArmed()) {
            return 0L;
        }
        return Math.max(0L, (sleepDeadlineMs - nowMs) / 1000L);
    }

    public static float computeSleepFadeMultiplier(long nowMs) {
        if (!YouTubeTvCore.isActive(YouTubeTvCore.Feature.SLEEP_TIMER_TV_FADEOUT) || sleepDeadlineMs <= 0L) {
            return 1.0f;
        }
        long remaining = sleepDeadlineMs - nowMs;
        if (remaining <= 0L) {
            YouTubeTvCore.hit(YouTubeTvCore.Feature.SLEEP_TIMER_TV_FADEOUT.featureId);
            return 0.0f;
        }
        if (remaining < SLEEP_FADEOUT_MS) {
            YouTubeTvCore.hit(YouTubeTvCore.Feature.SLEEP_TIMER_TV_FADEOUT.featureId);
            return Math.max(0.0f, Math.min(1.0f, (float) remaining / (float) SLEEP_FADEOUT_MS));
        }
        return 1.0f;
    }

    public static boolean isSleepTimerExpired(long nowMs) {
        if (!YouTubeTvCore.isActive(YouTubeTvCore.Feature.SLEEP_TIMER_TV_FADEOUT) || sleepDeadlineMs <= 0L) {
            return false;
        }
        boolean expired = nowMs >= sleepDeadlineMs;
        if (expired) YouTubeTvCore.hit(YouTubeTvCore.Feature.SLEEP_TIMER_TV_FADEOUT.featureId);
        return expired;
    }

    public static boolean onSleepTimerTick(long nowMs) {
        if (!YouTubeTvCore.isActive(YouTubeTvCore.Feature.SLEEP_TIMER_TV_FADEOUT) || sleepDeadlineMs <= 0L) {
            stopSleepTimerTicker();
            return false;
        }
        float fade = computeSleepFadeMultiplier(nowMs);
        long remSec = getSleepRemainingSeconds(nowMs);
        boolean expired = isSleepTimerExpired(nowMs);
        YouTubeTvCore.applySleepFadeToCobalt(fade, remSec, expired);
        if (expired) {
            sleepDeadlineMs = 0L;
            stopSleepTimerTicker();
            Activity act = YouTubeTvCore.getActiveActivity();
            if (act != null) {
                dispatchGentleMediaPause(act);
                try {
                    Toast.makeText(act,
                            YouTubeTvCore.t("TV sleep timer finished — playback paused", "Đã hết hẹn giờ ngủ TV — đã tạm dừng phát"),
                            Toast.LENGTH_LONG).show();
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

    // 6. STARTUP_MEMORY_TRIM_GUARD
    public static int getCacheCapMb() {
        SharedPreferences p = prefs;
        return p == null ? DEFAULT_CACHE_CAP_MB : Math.max(16, Math.min(256, p.getInt(KEY_CACHE_CAP_MB, DEFAULT_CACHE_CAP_MB)));
    }

    public static void setCacheCapMb(int mb) {
        SharedPreferences p = prefs;
        if (p != null) p.edit().putInt(KEY_CACHE_CAP_MB, Math.max(16, Math.min(256, mb))).commit();
    }

    public static boolean shouldTrimOnStartup(long availMemBytes, long thresholdBytes) {
        if (!YouTubeTvCore.isActive(YouTubeTvCore.Feature.STARTUP_MEMORY_TRIM_GUARD)) {
            return false;
        }
        return availMemBytes > 0L && availMemBytes <= thresholdBytes;
    }

    private static final class Entry {
        final Path p;
        final long size;
        final long mtime;
        Entry(Path p, long size, long mtime) { this.p = p; this.size = size; this.mtime = mtime; }
    }

    public static long enforceStartupCacheCapBytes(File cacheDir, long capBytes) {
        if (cacheDir == null || capBytes < 0L || !YouTubeTvCore.isActive(YouTubeTvCore.Feature.STARTUP_MEMORY_TRIM_GUARD)) {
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
            if (freed > 0L) YouTubeTvCore.hit(YouTubeTvCore.Feature.STARTUP_MEMORY_TRIM_GUARD.featureId);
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
        boolean oledShift = YouTubeTvCore.isActive(YouTubeTvCore.Feature.OLED_BURNIN_PIXEL_SHIFT);
        boolean nightAudio = YouTubeTvCore.isActive(YouTubeTvCore.Feature.NIGHT_AUDIO_DYNAMIC_COMPRESS);
        boolean fastSeek = YouTubeTvCore.isActive(YouTubeTvCore.Feature.DPAD_FAST_SEEK_MULTIPLIER);
        boolean hcCaptions = YouTubeTvCore.isActive(YouTubeTvCore.Feature.HIGH_CONTRAST_TV_CAPTIONS);
        boolean sleepActive = isSleepTimerArmed();
        long now = System.currentTimeMillis();
        float sleepFade = sleepActive ? computeSleepFadeMultiplier(now) : 1.0f;
        long sleepRemSec = sleepActive ? getSleepRemainingSeconds(now) : 0L;
        int seekSec = getLastFastSeekSeconds();
        StringBuilder sb = new StringBuilder();
        sb.append("window.__zaxorTvV={oled:").append(oledShift)
                .append(",nightAudio:").append(nightAudio)
                .append(",fastSeek:").append(fastSeek)
                .append(",fastSeekSeconds:").append(seekSec)
                .append(",hcCaptions:").append(hcCaptions)
                .append(",sleepActive:").append(sleepActive)
                .append(",sleepFade:").append(String.format(Locale.US, "%.3f", sleepFade))
                .append(",sleepRemainingSec:").append(sleepRemSec).append("};");
        if (hcCaptions) {
            sb.append("try{var st=document.getElementById('zaxor-hc-cap')||document.createElement('style');")
                    .append("st.id='zaxor-hc-cap';st.textContent='")
                    .append(getHighContrastCaptionCss())
                    .append("';if(!st.parentNode&&document.head)document.head.appendChild(st);}catch(e){}");
        } else {
            sb.append("try{var st=document.getElementById('zaxor-hc-cap');if(st)st.remove();}catch(e){}");
        }
        if (oledShift) {
            sb.append("if(!window.__zaxorOledTimer){var s=0;window.__zaxorOledTimer=setInterval(function(){")
                    .append("try{if(!window.__zaxorTvV||!window.__zaxorTvV.oled){if(document.body){document.body.style.transform='';document.body.style.transformOrigin='';}return;}")
                    .append("s=(s+1)%4;var x=(s===1||s===2)?2:0;var y=(s===2||s===3)?2:0;")
                    .append("if(document.body){document.body.style.transformOrigin='center center';document.body.style.transform='translate('+x+'px,'+y+'px)';}}catch(e){}},60000);}");
        } else {
            sb.append("try{if(window.__zaxorOledTimer){clearInterval(window.__zaxorOledTimer);window.__zaxorOledTimer=null;}")
                    .append("if(document.body){document.body.style.transform='';document.body.style.transformOrigin='';}")
                    .append("var os=document.getElementById('zaxor-overscan-css');if(os)os.remove();")
                    .append("var clk=document.getElementById('zaxor-clock-hud');if(clk)clk.remove();}catch(e){}");
        }
        if (nightAudio) {
            sb.append("if(!window.__zaxorNightAudioTimer){window.__zaxorNightAudioTimer=setInterval(function(){try{")
                    .append("var v=document.querySelector('video');if(!v)return;")
                    .append("if(v.__zxCompNode){if(window.__zaxorTvV&&window.__zaxorTvV.nightAudio){v.__zxCompNode.threshold.value=-24;v.__zxCompNode.ratio.value=8;}return;}")
                    .append("if(window.__zaxorTvV&&window.__zaxorTvV.nightAudio&&window.AudioContext){")
                    .append("var ac=new window.AudioContext();var src=ac.createMediaElementSource(v);var c=ac.createDynamicsCompressor();")
                    .append("c.threshold.value=-24;c.ratio.value=8;src.connect(c);c.connect(ac.destination);v.__zxComp=true;v.__zxCompNode=c;")
                    .append("}}catch(e){}},3000);}");
        } else {
            sb.append("try{if(window.__zaxorNightAudioTimer){clearInterval(window.__zaxorNightAudioTimer);window.__zaxorNightAudioTimer=null;}")
                    .append("var v=document.querySelector('video');if(v&&v.__zxCompNode){v.__zxCompNode.threshold.value=0;v.__zxCompNode.ratio.value=1;}}catch(e){}");
        }
        if (fastSeek) {
            sb.append("if(!window.__zaxorFastSeekKeyHandler){window.__zaxorFastSeekLastKey=0;window.__zaxorFastSeekLastTs=0;window.__zaxorFastSeekStreak=0;")
                    .append("window.__zaxorFastSeekKeyHandler=function(e){try{")
                    .append("if(!window.__zaxorTvV||!window.__zaxorTvV.fastSeek)return;")
                    .append("var k=e.keyCode||0;var isLeft=(e.key==='ArrowLeft'||k===37);var isRight=(e.key==='ArrowRight'||k===39);")
                    .append("if(!isLeft&&!isRight)return;")
                    .append("var t=e.target;if(t&&(t.tagName==='INPUT'||t.tagName==='TEXTAREA'||t.isContentEditable))return;")
                    .append("var v=document.querySelector('video');if(!v||isNaN(v.currentTime))return;")
                    .append("var now=Date.now();if(window.__zaxorNativeSeekTs&&(now-window.__zaxorNativeSeekTs)<140)return;")
                    .append("var dir=isRight?1:-1;var cfgStep=window.__zaxorTvV.fastSeekSeconds||10;")
                    .append("if(window.__zaxorFastSeekLastKey===dir&&(now-window.__zaxorFastSeekLastTs)<=700){window.__zaxorFastSeekStreak=Math.min(4,(window.__zaxorFastSeekStreak||1)+1);}else{window.__zaxorFastSeekStreak=1;}")
                    .append("window.__zaxorFastSeekLastKey=dir;window.__zaxorFastSeekLastTs=now;")
                    .append("var sStep=window.__zaxorFastSeekStreak===1?10:(window.__zaxorFastSeekStreak===2?20:(window.__zaxorFastSeekStreak===3?30:60));")
                    .append("var eff=Math.max(cfgStep,sStep);window.__zaxorTvV.fastSeekSeconds=eff;")
                    .append("var dur=(v.duration&&isFinite(v.duration))?v.duration:1e9;")
                    .append("v.currentTime=Math.max(0,Math.min(dur,v.currentTime+dir*eff));")
                    .append("e.preventDefault();e.stopPropagation();")
                    .append("}catch(err){}};window.addEventListener('keydown',window.__zaxorFastSeekKeyHandler,true);}");
        } else {
            sb.append("try{if(window.__zaxorFastSeekKeyHandler){window.removeEventListener('keydown',window.__zaxorFastSeekKeyHandler,true);window.__zaxorFastSeekKeyHandler=null;}}catch(e){}");
        }
        if (sleepActive) {
            sb.append("try{var v=document.querySelector('video');if(v){if(typeof v.__zaxorSleepOrigVol!=='number')v.__zaxorSleepOrigVol=v.volume;")
                    .append("var mult=window.__zaxorTvV.sleepFade;if(mult<=0){v.volume=0;v.pause();}else if(mult<1){v.volume=Math.max(0,Math.min(1,v.__zaxorSleepOrigVol*mult));}}")
                    .append("var sh=document.getElementById('zaxor-sleep-hud');if(window.__zaxorTvV.sleepRemainingSec>0&&window.__zaxorTvV.sleepRemainingSec<=60){")
                    .append("if(!sh&&document.body){sh=document.createElement('div');sh.id='zaxor-sleep-hud';")
                    .append("sh.style.cssText='position:fixed;top:24px;right:28px;padding:8px 14px;border-radius:12px;background:rgba(0,0,0,0.82);color:#FFF;font:700 16px sans-serif;z-index:2147483645;pointer-events:none;';document.body.appendChild(sh);}")
                    .append("if(sh)sh.textContent='Sleep '+window.__zaxorTvV.sleepRemainingSec+'s';}else if(sh){sh.remove();}}catch(e){}");
        } else {
            sb.append("try{var sh=document.getElementById('zaxor-sleep-hud');if(sh)sh.remove();")
                    .append("var v=document.querySelector('video');if(v&&typeof v.__zaxorSleepOrigVol==='number'){v.volume=v.__zaxorSleepOrigVol;delete v.__zaxorSleepOrigVol;}}catch(e){}");
        }
        return sb.toString();
    }
}
