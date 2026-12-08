package app.zaxor.extension.chess.x0r;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.AssetFileDescriptor;
import android.content.res.AssetManager;
import android.media.AudioAttributes;
import android.media.SoundPool;
import android.os.Handler;
import android.os.Looper;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.ReentrantReadWriteLock;

import app.zaxor.extension.chess.ChessI18n;
import app.zaxor.extension.chess.Features;
import app.zaxor.extension.chess.Utils;

/**
 * Custom Synthesized Acoustic Board Sound Packs (live-switchable, zero restart, zero binary bloat).
 * Intercepts Chess.com's AssetManager.openFd + SoundPool.load inside com/chess/soundandhaptics/
 * to classify each SoundPool soundId by chess event, then plays studio-synthesized 44.1 kHz
 * 16-bit PCM WAV samples when a custom pack is selected.
 */
public final class SoundPacks {
    public static final String PREF_SOUND_PACK = "x0r_sound_pack";

    public static final String PACK_STOCK = "stock";
    public static final String PACK_WOODEN = "wooden";
    public static final String PACK_LICHESS = "lichess";
    public static final String PACK_MARBLE = "marble";
    public static final String PACK_FELT = "felt";
    public static final String PACK_RETRO = "retro";

    public static final String[] PACK_IDS = {
        PACK_STOCK, PACK_WOODEN, PACK_LICHESS, PACK_MARBLE, PACK_FELT, PACK_RETRO
    };

    public static final int EV_NONE = 0;
    public static final int EV_MOVE = 1;
    public static final int EV_CAPTURE = 2;
    public static final int EV_CHECK = 3;
    public static final int EV_CASTLE = 4;
    public static final int EV_PROMOTE = 5;
    public static final int EV_GAME_END = 6;
    public static final int EV_ILLEGAL = 7;

    private static final int SAMPLE_RATE = 44_100;
    private static final ThreadLocal<String> PENDING_ASSET_PATH = new ThreadLocal<>();
    private static final ConcurrentHashMap<Integer, Integer> SOUND_ID_TO_EVENT = new ConcurrentHashMap<>();
    private static final ReentrantReadWriteLock POOL_RW_LOCK = new ReentrantReadWriteLock();
    private static final ExecutorService LOADER = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "X0RSoundPackLoader");
        t.setDaemon(true);
        return t;
    });
    private static final AtomicInteger PREVIEW_GEN = new AtomicInteger(0);
    private static volatile Handler previewHandler;

    private static final class PackState {
        final String packId;
        final SoundPool pool;
        final int[] sampleIds;
        final Set<Integer> readySampleIds = ConcurrentHashMap.newKeySet();

        PackState(String packId, SoundPool pool, int[] sampleIds) {
            this.packId = packId;
            this.pool = pool;
            this.sampleIds = sampleIds;
        }
    }

    private static volatile PackState activePack;
    private static volatile String pendingLoadPackId;

    private SoundPacks() {}

    public static boolean enabled() {
        return Features.soundPacksPatched() && Features.isEnabled(Features.SOUND_PACKS);
    }

    public static String currentPackId() {
        SharedPreferences p = Features.preferences();
        String id = p == null ? PACK_STOCK : p.getString(PREF_SOUND_PACK, PACK_STOCK);
        for (String valid : PACK_IDS) {
            if (valid.equals(id)) return id;
        }
        return PACK_STOCK;
    }

    public static void setPackId(String packId) {
        String clean = PACK_STOCK;
        for (String valid : PACK_IDS) {
            if (valid.equals(packId)) {
                clean = valid;
                break;
            }
        }
        cancelPendingPreview();
        SharedPreferences p = Features.preferences();
        if (p != null) p.edit().putString(PREF_SOUND_PACK, clean).apply();
        if (PACK_STOCK.equals(clean)) {
            releaseActivePackAsync();
        } else {
            Features.setEnabled(Features.SOUND_PACKS, true);
            preloadPackAsync(Utils.context(), clean);
        }
    }

    public static String packLabel(String id) {
        if (PACK_WOODEN.equals(id)) return ChessI18n.t("Gỗ OTB Cổ điển (Wooden)", "Wooden OTB Classic");
        if (PACK_LICHESS.equals(id)) return ChessI18n.t("Lichess Sắc nét (Crisp)", "Lichess Crisp");
        if (PACK_MARBLE.equals(id)) return ChessI18n.t("Đá Cẩm Thạch (Marble)", "Marble Clack");
        if (PACK_FELT.equals(id)) return ChessI18n.t("Nỉ Êm Đêm Khuya (Soft Felt)", "Soft Felt (Quiet)");
        if (PACK_RETRO.equals(id)) return ChessI18n.t("Chiptune 8-bit Cổ điển", "Retro 8-bit Chiptune");
        return ChessI18n.t("Mặc định Chess.com (Stock)", "Stock Chess.com");
    }

    public static String nextPackId(String current) {
        for (int i = 0; i < PACK_IDS.length; i++) {
            if (PACK_IDS[i].equals(current)) return PACK_IDS[(i + 1) % PACK_IDS.length];
        }
        return PACK_WOODEN;
    }

    /** Pure deterministic classifier mapping Chess.com sound asset/file paths to EV_* constants. */
    public static int classifyAssetPath(String path) {
        if (path == null || path.isEmpty()) return EV_NONE;
        String low = path.toLowerCase(Locale.ROOT);
        if (low.contains("capture")) return EV_CAPTURE;
        if (low.contains("check")) return EV_CHECK;
        if (low.contains("castle")) return EV_CASTLE;
        if (low.contains("promote")) return EV_PROMOTE;
        if (low.contains("illegal") || low.contains("fail-blip")) return EV_ILLEGAL;
        if (low.contains("game-end") || low.contains("game-win") || low.contains("game-lose") || low.contains("game-draw")) {
            return EV_GAME_END;
        }
        if (low.contains("move-self") || low.contains("move-opponent") || low.contains("premove") || low.contains("/move")) {
            return EV_MOVE;
        }
        return EV_NONE;
    }

    /** 1-for-1 delegate for AssetManager.openFd(String) inside com/chess/soundandhaptics/. */
    public static AssetFileDescriptor openFd(AssetManager assets, String fileName) throws IOException {
        // Set ThreadLocal AFTER openFd succeeds so IOException never leaves stale path behind.
        AssetFileDescriptor afd = assets.openFd(fileName);
        PENDING_ASSET_PATH.set(fileName);
        return afd;
    }

    /** 1-for-1 delegate for SoundPool.load(AssetFileDescriptor, int) inside com/chess/soundandhaptics/. */
    public static int load(SoundPool pool, AssetFileDescriptor afd, int priority) {
        String path = PENDING_ASSET_PATH.get();
        PENDING_ASSET_PATH.remove();
        int soundId = pool.load(afd, priority);
        recordLoadedSound(soundId, path);
        return soundId;
    }

    /** 1-for-1 delegate for SoundPool.load(String, int) inside com/chess/soundandhaptics/. */
    public static int loadPath(SoundPool pool, String path, int priority) {
        int soundId = pool.load(path, priority);
        recordLoadedSound(soundId, path);
        return soundId;
    }

    private static void recordLoadedSound(int soundId, String path) {
        if (soundId <= 0) return;
        int ev = classifyAssetPath(path);
        if (ev != EV_NONE) {
            SOUND_ID_TO_EVENT.put(soundId, ev);
            // Warm up saved custom pack ahead of move #1 on cold boot.
            if (enabled()) {
                String pack = currentPackId();
                if (!PACK_STOCK.equals(pack)) {
                    PackState cur = activePack;
                    if (cur == null || !pack.equals(cur.packId)) {
                        preloadPackAsync(Utils.context(), pack);
                    }
                }
            }
        } else {
            SOUND_ID_TO_EVENT.remove(soundId);
        }
    }

    /**
     * Attempts to play the custom sound pack sample for a mapped Chess.com soundId.
     * Returns non-zero stream ID if handled, or 0 to fall back cleanly to Stock Chess.com audio.
     */
    public static int tryPlay(int chessSoundId, float leftVolume, float rightVolume) {
        if (!enabled()) return 0;
        String pack = currentPackId();
        if (PACK_STOCK.equals(pack)) return 0;
        Integer ev = SOUND_ID_TO_EVENT.get(chessSoundId);
        if (ev == null || ev == EV_NONE) return 0;
        return playEvent(Utils.context(), pack, ev, leftVolume, rightVolume, true);
    }

    /** Plays a crisp 3-beat Move -> Capture -> Check preview of the selected sound pack in Studio. */
    public static void previewCurrentPack(Context ctx) {
        if (ctx == null) return;
        final String pack = currentPackId();
        if (PACK_STOCK.equals(pack)) {
            Utils.toast(ChessI18n.t("Đang chọn âm mặc định Chess.com — hãy chọn 1 bộ âm để nghe thử!",
                "Stock Chess.com selected — choose a custom pack to preview!"));
            return;
        }
        final int gen = cancelPendingPreview();
        float vol = AudioHapticsControl.scaleVolume(1.0f);
        if (vol <= 0.01f) vol = 0.75f;
        final float previewVol = vol;
        final Context appCtx = ctx.getApplicationContext();

        LOADER.execute(() -> {
            if (PREVIEW_GEN.get() != gen || !pack.equals(currentPackId())) return;
            ensurePackLoaded(appCtx, pack);
            try { Thread.sleep(140); } catch (InterruptedException ignored) {}
            if (PREVIEW_GEN.get() != gen || !pack.equals(currentPackId())) return;
            Handler h = getPreviewHandler();
            if (h == null) return;
            h.post(() -> {
                if (PREVIEW_GEN.get() == gen && pack.equals(currentPackId())) {
                    playEvent(appCtx, pack, EV_MOVE, previewVol, previewVol, false);
                }
            });
            h.postDelayed(() -> {
                if (PREVIEW_GEN.get() == gen && pack.equals(currentPackId())) {
                    playEvent(appCtx, pack, EV_CAPTURE, previewVol, previewVol, false);
                }
            }, 260);
            h.postDelayed(() -> {
                if (PREVIEW_GEN.get() == gen && pack.equals(currentPackId())) {
                    playEvent(appCtx, pack, EV_CHECK, previewVol, previewVol, false);
                }
            }, 540);
        });
    }

    private static int cancelPendingPreview() {
        int next = PREVIEW_GEN.incrementAndGet();
        Handler h = previewHandler;
        if (h != null) {
            try { h.removeCallbacksAndMessages(null); } catch (Throwable ignored) {}
        }
        return next;
    }

    private static Handler getPreviewHandler() {
        if (previewHandler == null) {
            try {
                previewHandler = new Handler(Looper.getMainLooper());
            } catch (Throwable ignored) {}
        }
        return previewHandler;
    }

    private static void preloadPackAsync(Context ctx, String packId) {
        if (ctx == null || PACK_STOCK.equals(packId)) return;
        PackState cur = activePack;
        if (cur != null && packId.equals(cur.packId)) return;
        if (packId.equals(pendingLoadPackId)) return;
        pendingLoadPackId = packId;
        final Context appCtx = ctx.getApplicationContext();
        LOADER.execute(() -> {
            try {
                if (packId.equals(currentPackId())) {
                    ensurePackLoaded(appCtx, packId);
                }
            } finally {
                if (packId.equals(pendingLoadPackId)) {
                    pendingLoadPackId = null;
                }
            }
        });
    }

    private static void releaseActivePackAsync() {
        LOADER.execute(() -> {
            PackState old;
            POOL_RW_LOCK.writeLock().lock();
            try {
                old = activePack;
                activePack = null;
            } finally {
                POOL_RW_LOCK.writeLock().unlock();
            }
            if (old != null) {
                try { old.pool.release(); } catch (Throwable ignored) {}
            }
        });
    }

    private static int playEvent(Context ctx, String packId, int eventKind, float lv, float rv, boolean allowPreload) {
        if (ctx == null || eventKind < EV_MOVE || eventKind > EV_ILLEGAL) return 0;
        POOL_RW_LOCK.readLock().lock();
        try {
            PackState state = activePack;
            if (state == null || !packId.equals(state.packId)) {
                if (allowPreload) preloadPackAsync(ctx, packId);
                return 0;
            }
            if (eventKind >= state.sampleIds.length) return 0;
            int sampleId = state.sampleIds[eventKind];
            if (sampleId <= 0 || !state.readySampleIds.contains(sampleId)) return 0;
            return state.pool.play(sampleId, lv, rv, 1, 0, 1.0f);
        } catch (Throwable ignored) {
            return 0;
        } finally {
            POOL_RW_LOCK.readLock().unlock();
        }
    }

    private static void ensurePackLoaded(Context ctx, String packId) {
        if (ctx == null || PACK_STOCK.equals(packId)) return;
        PackState cur = activePack;
        if (cur != null && packId.equals(cur.packId)) return;

        SoundPool nextPool = new SoundPool.Builder()
            .setMaxStreams(4)
            .setAudioAttributes(new AudioAttributes.Builder()
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .setUsage(AudioAttributes.USAGE_GAME)
                .build())
            .build();
        final int[] ids = new int[EV_ILLEGAL + 1];
        final PackState nextState = new PackState(packId, nextPool, ids);
        nextPool.setOnLoadCompleteListener((sp, sampleId, status) -> {
            if (status == 0 && sampleId > 0) {
                nextState.readySampleIds.add(sampleId);
            }
        });

        File dir = new File(ctx.getCacheDir(), "x0r_soundpacks_" + packId);
        if (!dir.isDirectory()) dir.mkdirs();
        int loadedCount = 0;
        for (int ev = EV_MOVE; ev <= EV_ILLEGAL; ev++) {
            File wav = new File(dir, "ev_" + ev + ".wav");
            try {
                if (!wav.isFile() || wav.length() < 128) {
                    byte[] data = synthesizeWav(packId, ev);
                    File tmp = new File(dir, "ev_" + ev + ".wav.tmp");
                    try (FileOutputStream fos = new FileOutputStream(tmp)) {
                        fos.write(data);
                    }
                    if (!tmp.renameTo(wav)) {
                        try (FileOutputStream fos = new FileOutputStream(wav)) {
                            fos.write(data);
                        }
                        tmp.delete();
                    }
                }
                int id = nextPool.load(wav.getAbsolutePath(), 1);
                ids[ev] = id;
                if (id > 0) loadedCount++;
            } catch (Throwable ignored) {}
        }

        if (loadedCount == 0) {
            try { nextPool.release(); } catch (Throwable ignored) {}
            return;
        }

        PackState old;
        POOL_RW_LOCK.writeLock().lock();
        try {
            old = activePack;
            activePack = nextState;
        } finally {
            POOL_RW_LOCK.writeLock().unlock();
        }
        if (old != null) {
            try { old.pool.release(); } catch (Throwable ignored) {}
        }
    }

    /**
     * Pure deterministic 44.1 kHz 16-bit mono PCM WAV synthesizer for every pack + chess event.
     * Zero external dependencies and 100% testable under JVM JUnit.
     */
    public static byte[] synthesizeWav(String packId, int eventKind) {
        double durSec;
        if (eventKind == EV_CASTLE || eventKind == EV_GAME_END) durSec = 0.16;
        else if (eventKind == EV_CHECK || eventKind == EV_PROMOTE) durSec = 0.14;
        else durSec = 0.085;

        int numSamples = Math.max(256, (int) (SAMPLE_RATE * durSec));
        short[] pcm = new short[numSamples];
        long rng = 0x9E3779B97F4A7C15L ^ (packId.hashCode() * 31L + eventKind);

        for (int i = 0; i < numSamples; i++) {
            double t = i / (double) SAMPLE_RATE;
            rng ^= (rng << 13); rng ^= (rng >>> 7); rng ^= (rng << 17);
            double noise = ((rng & 0xFFFF) / 32768.0) - 1.0;
            double sig = sampleEnvelope(packId, eventKind, t, noise);
            int val = (int) Math.round(Math.max(-1.0, Math.min(1.0, sig)) * 28000.0);
            pcm[i] = (short) val;
        }
        return encodePcm16Wav(pcm, SAMPLE_RATE);
    }

    private static double sampleEnvelope(String packId, int ev, double t, double noise) {
        if (PACK_RETRO.equals(packId)) {
            double f1 = ev == EV_CAPTURE ? 330.0 : ev == EV_CHECK ? 880.0 : ev == EV_PROMOTE ? 660.0
                : ev == EV_ILLEGAL ? 150.0 : ev == EV_GAME_END ? 523.25 : 440.0;
            if (ev == EV_CASTLE && t > 0.065) f1 = 554.37;
            if (ev == EV_PROMOTE && t > 0.065) f1 = 987.77;
            if (ev == EV_GAME_END && t > 0.075) f1 = 659.25;
            double env = Math.exp(-t * (ev == EV_GAME_END ? 18.0 : 28.0));
            double sq = Math.sin(2.0 * Math.PI * f1 * t) >= 0 ? 0.55 : -0.55;
            return sq * env;
        }
        if (PACK_MARBLE.equals(packId)) {
            double base = ev == EV_CAPTURE ? 760.0 : ev == EV_CHECK ? 1320.0 : ev == EV_ILLEGAL ? 240.0 : 940.0;
            double env = Math.exp(-t * 58.0);
            double click = Math.exp(-t * 280.0) * noise * 0.45;
            double body = (0.65 * Math.sin(2.0 * Math.PI * base * t) + 0.35 * Math.sin(2.0 * Math.PI * (base * 2.13) * t)) * env;
            if (ev == EV_CASTLE && t > 0.065) {
                double t2 = t - 0.065;
                body += 0.7 * Math.sin(2.0 * Math.PI * (base * 1.12) * t2) * Math.exp(-t2 * 62.0);
            }
            return body + click;
        }
        if (PACK_FELT.equals(packId)) {
            double base = ev == EV_CAPTURE ? 145.0 : ev == EV_CHECK ? 310.0 : 185.0;
            double env = Math.exp(-t * 42.0);
            double thump = Math.sin(2.0 * Math.PI * base * t) * env * 0.75;
            double softNoise = noise * Math.exp(-t * 140.0) * 0.18;
            return thump + softNoise;
        }
        if (PACK_LICHESS.equals(packId)) {
            double base = ev == EV_CAPTURE ? 290.0 : ev == EV_CHECK ? 620.0 : ev == EV_PROMOTE ? 740.0
                : ev == EV_ILLEGAL ? 180.0 : 390.0;
            double env = Math.exp(-t * 68.0);
            double transientBurst = noise * Math.exp(-t * 320.0) * (ev == EV_CAPTURE ? 0.65 : 0.38);
            double tone = (0.72 * Math.sin(2.0 * Math.PI * base * t) + 0.28 * Math.sin(2.0 * Math.PI * (base * 1.62) * t)) * env;
            if (ev == EV_CASTLE && t > 0.062) {
                double t2 = t - 0.062;
                tone += 0.75 * Math.sin(2.0 * Math.PI * (base * 1.08) * t2) * Math.exp(-t2 * 70.0);
            }
            return tone + transientBurst;
        }
        // Default custom: PACK_WOODEN (warm hollow Staunton wood thock)
        double base = ev == EV_CAPTURE ? 210.0 : ev == EV_CHECK ? 540.0 : ev == EV_PROMOTE ? 640.0
            : ev == EV_ILLEGAL ? 140.0 : ev == EV_GAME_END ? 320.0 : 275.0;
        double env = Math.exp(-t * (ev == EV_CAPTURE ? 45.0 : 54.0));
        double woodHit = noise * Math.exp(-t * 240.0) * (ev == EV_CAPTURE ? 0.7 : 0.35);
        double resonance = (0.68 * Math.sin(2.0 * Math.PI * base * t)
            + 0.32 * Math.sin(2.0 * Math.PI * (base * 2.04) * t)) * env;
        if (ev == EV_CASTLE && t > 0.068) {
            double t2 = t - 0.068;
            resonance += 0.72 * Math.sin(2.0 * Math.PI * (base * 1.15) * t2) * Math.exp(-t2 * 56.0);
        }
        return resonance + woodHit;
    }

    private static byte[] encodePcm16Wav(short[] pcm, int sampleRate) {
        int dataSize = pcm.length * 2;
        ByteArrayOutputStream out = new ByteArrayOutputStream(44 + dataSize);
        writeAscii(out, "RIFF");
        writeIntLE(out, 36 + dataSize);
        writeAscii(out, "WAVE");
        writeAscii(out, "fmt ");
        writeIntLE(out, 16);
        writeShortLE(out, 1); // PCM
        writeShortLE(out, 1); // mono
        writeIntLE(out, sampleRate);
        writeIntLE(out, sampleRate * 2);
        writeShortLE(out, 2);
        writeShortLE(out, 16);
        writeAscii(out, "data");
        writeIntLE(out, dataSize);
        for (short s : pcm) {
            writeShortLE(out, s);
        }
        return out.toByteArray();
    }

    private static void writeAscii(ByteArrayOutputStream out, String s) {
        for (int i = 0; i < s.length(); i++) out.write((byte) s.charAt(i));
    }

    private static void writeIntLE(ByteArrayOutputStream out, int v) {
        out.write(v & 0xFF);
        out.write((v >> 8) & 0xFF);
        out.write((v >> 16) & 0xFF);
        out.write((v >> 24) & 0xFF);
    }

    private static void writeShortLE(ByteArrayOutputStream out, int v) {
        out.write(v & 0xFF);
        out.write((v >> 8) & 0xFF);
    }
}
