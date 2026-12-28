// Ported from euthopiar-patches (GPL-3.0): app.euthopiar.extension.pixelcamera.SfIsp.java
package app.morphe.extension.pixelcamera;

import android.content.ContentResolver;
import android.content.ContentUris;
import android.content.Context;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.ImageFormat;
import android.graphics.Matrix;
import android.graphics.Rect;
import android.graphics.YuvImage;
import android.hardware.camera2.CaptureResult;
import android.hardware.camera2.TotalCaptureResult;
import android.net.Uri;
import android.os.Bundle;
import android.os.SystemClock;
import android.provider.MediaStore;
import android.util.Log;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * Sviluppo del RAW sul chip d'immagine Snapdragon (Spectra ISP, servizio offline Qualcomm, sessione Bayer2Yuv).
 *
 * HDR+ fonde gli scatti come sempre e salva il RAW fuso (DNG non compresso, chiesto qui con save_merged_dng);
 * il RAW fuso va all'ISP insieme ai metadati dello scatto, che lo sviluppa con la taratura OnePlus; l'immagine
 * prende il posto di quella di HDR+ nella foto (EXIF e dati restano).
 *
 * Il lavoro sull'ISP lo fa offline_isp (tools/offline-native, ricavato dal programma di prova che ha funzionato),
 * eseguito come root: il servizio offline è riservato alla fotocamera OnePlus da SELinux.
 * Camera principale a piena risoluzione (4096x3072) e, dalla v1.55.7, tele e ultragrandangolo: il loro RAW fuso
 * è più piccolo e ha i filtri BGGR (il DNG dichiara RGGB, quello della camera logica: è il motivo della tele blu
 * di HDR+). Spostato di un pixel diventa RGGB e l'ISP lo sviluppa con i colori giusti.
 */
public final class SfIsp {
    private SfIsp() {}

    private static final String TAG = "EuthopiarISP";
    private static final String DIR = "/data/adb/euthopiar_isp";
    private static final int W = 4096, H = 3072;
    private static final long DNG_WAIT_MS = 10_000;

    private static volatile CaptureResult last;
    private static volatile boolean loggedMiss;
    private static final HashMap<Class<?>, List<Field>> RESULT_FIELDS = new HashMap<>();
    private static boolean installed;
    private static Map<Integer, Integer> vendorTypes;

    public static boolean enabled() {
        return SfSettings.bool(SfSettings.ISP_ENABLED, false);
    }

    /**
     * Sopra questo ISO (luce scarsa) resta la foto di HDR+: l'ISP sviluppa un RAW con la taratura della camera 2
     * e al buio il risultato è più rumoroso e impastato di quello di HDR+, oltre a costare 1,5 s in più.
     */
    static final int DEFAULT_MAX_ISO = 800;

    /** C'è abbastanza luce per lo sviluppo sull'ISP (dall'ultimo risultato dell'anteprima). */
    static boolean enoughLight(CaptureResult r) {
        int max = SfSettings.integer(SfSettings.ISP_MAX_ISO, DEFAULT_MAX_ISO);
        if (max <= 0) return true;
        try {
            Integer iso = r == null ? null : r.get(CaptureResult.SENSOR_SENSITIVITY);
            Integer boost = r == null ? null : r.get(CaptureResult.CONTROL_POST_RAW_SENSITIVITY_BOOST);
            if (iso == null) return true;
            int eff = boost != null && boost > 100 ? iso * boost / 100 : iso;
            return eff <= max;
        } catch (Throwable t) {
            return true;
        }
    }

    private static volatile boolean shotUsesIsp = true;

    /** Dai risultati che HDR+ usa per lo scatto (hook in LogicalCamera): si tiene l'ultimo TotalCaptureResult. */
    static void remember(Object result) {
        if (result == null || !enabled()) return;
        try {
            CaptureResult r = findResult(result, 0);
            if (r != null) {
                last = r;
                return;
            }
            if (!loggedMiss) {
                loggedMiss = true;
                Log.w(TAG, "nessun risultato di scatto dentro " + result.getClass().getName() + " (cercato fino a "
                        + MAX_DEPTH + " livelli)");
            }
        } catch (Throwable t) {
            Log.w(TAG, "risultato non letto: " + t);
        }
    }

    private static final int MAX_DEPTH = 3;

    /**
     * Cerca un CaptureResult dentro l'oggetto, seguendo i valori reali dei campi (i tipi dichiarati sono spesso
     * classi base o interfacce offuscate: es. vaj -> qm/adtc -> sottoclasse con il CaptureResult).
     */
    private static CaptureResult findResult(Object o, int depth) throws IllegalAccessException {
        if (o instanceof CaptureResult) return (CaptureResult) o;
        if (o == null || depth >= MAX_DEPTH) return null;
        Class<?> cls = o.getClass();
        if (cls.isPrimitive() || cls.isArray() || cls.getName().startsWith("java.")
                || cls.getName().startsWith("android.") || cls.getName().startsWith("kotlin.")) return null;
        for (Field x : fieldsOf(cls)) {
            CaptureResult r = findResult(x.get(o), depth + 1);
            if (r != null) return r;
        }
        return null;
    }

    private static List<Field> fieldsOf(Class<?> cls) {
        synchronized (RESULT_FIELDS) {
            List<Field> fs = RESULT_FIELDS.get(cls);
            if (fs != null) return fs;
            fs = new ArrayList<>();
            for (Class<?> c = cls; c != null && c != Object.class; c = c.getSuperclass()) {
                for (Field x : c.getDeclaredFields()) {
                    if (java.lang.reflect.Modifier.isStatic(x.getModifiers()) || x.getType().isPrimitive()) continue;
                    try {
                        x.setAccessible(true);
                        fs.add(x);
                    } catch (Throwable ignored) {
                    }
                }
            }
            RESULT_FIELDS.put(cls, fs);
            return fs;
        }
    }

    /** Prima dello scatto: HDR+ salva anche il RAW fuso, non compresso. */
    static void prepareShot(Object shotParams) {
        if (shotParams == null || !enabled()) return;
        CaptureResult r = last;
        // Tele e ultragrandangolo: la foto di HDR+ esce blu (filtri BGGR letti come RGGB), quindi l'ISP sempre.
        String active = LogicalCamera.lastActive();
        boolean otherLens = "3".equals(active) || "4".equals(active);
        shotUsesIsp = otherLens || enoughLight(r);
        fastShot = false;
        synchronized (EARLY) {
            fastCache = null;
        }
        // Nuovo scatto: la foto subito precedente non è più quella da aprire.
        savedPhoto = null;
        if (!shotUsesIsp) {
            // Al buio niente RAW fuso: HDR+ non perde tempo a scriverlo e la foto resta quella di HDR+.
            Log.i(TAG, "poca luce (ISO " + iso(r) + "): resta la foto di HDR+");
            return;
        }
        // Sviluppo veloce a 1x: il RAW arriva dall'uscita fisica allo scatto, HDR+ non deve scrivere il DNG.
        fastShot = !otherLens && SfTele.fastEnabled() && SfTele.MAIN.configured() && "2".equals(active);
        if (fastShot) {
            Log.i(TAG, "sviluppo veloce: RAW dal sensore allo scatto, nessun DNG");
            return;
        }
        try {
            Class<?> jni = Class.forName("com.google.googlex.gcam.GcamModuleJNI", true, shotParams.getClass().getClassLoader());
            long ptr = WhiteBalance.pointer(shotParams);
            jni.getMethod("ShotParams_save_merged_dng_set", long.class, shotParams.getClass(), boolean.class)
                    .invoke(null, ptr, shotParams, true);
            jni.getMethod("ShotParams_compress_merged_dng_set", long.class, shotParams.getClass(), boolean.class)
                    .invoke(null, ptr, shotParams, false);
        } catch (Throwable t) {
            Log.w(TAG, "RAW fuso non richiesto: " + t);
        }
    }

    /**
     * Sviluppa con l'ISP la foto appena salvata: cerca il DNG gemello, lo manda all'ISP e restituisce l'immagine
     * già ruotata come la foto originale, oppure null (in quel caso resta l'immagine di HDR+).
     */
    static Bitmap develop(Context ctx, Uri jpegUri, int origW, int origH) {
        if (!enabled()) return null;
        long t0 = SystemClock.uptimeMillis();
        ContentResolver cr = ctx.getContentResolver();
        Uri dng = null;
        try {
            CaptureResult result = last;
            if (result == null) {
                Log.w(TAG, "nessun risultato di scatto disponibile");
                return null;
            }
            Log.i(TAG, "risultato di scatto: frame " + result.getFrameNumber() + ", ISO " + iso(result));
            if (!shotUsesIsp) {
                Log.i(TAG, "poca luce: sviluppo sull'ISP saltato");
                return null;
            }
            String shotName = displayName(cr, jpegUri);
            Log.i(TAG, "foto da sviluppare: " + shotName + " (" + jpegUri + ")");
            if (shotName != null && shotName.contains(EARLY_SUFFIX)) return null;
            // Foto subito: la copia di HDR+ di uno scatto veloce viene tolta (qui e non in AiEnhance, che nell'APK
            // può stare in un altro dex e restare alla versione precedente).
            if (dropHdrPhoto(ctx, jpegUri)) return null;
            // HDR+ può scrivere più file per lo stesso scatto: per 30 s dopo lo scatto veloce ognuno prende la stessa
            // immagine dello sviluppo veloce.
            byte[] again = reuseFast();
            if (again != null) {
                Bitmap bmp = finish(toBitmap(again, W, H), null, W, H, origW, origH);
                Log.i(TAG, "sviluppo veloce: stessa immagine messa anche in " + shotName);
                return bmp;
            }
            if (fastShot) {
                fastShot = false;
                byte[] nv = waitEarly(6_000);
                if (nv == null) {
                    Log.w(TAG, "sviluppo veloce: nessun fotogramma sviluppato, resta la foto di HDR+");
                    return null;
                }
                synchronized (EARLY) {
                    fastCache = nv.clone();
                    fastCacheAt = SystemClock.uptimeMillis();
                }
                Bitmap bmp = finish(toBitmap(nv, W, H), null, W, H, origW, origH);
                Log.i(TAG, "foto dal sensore sviluppata dall'ISP, pronta " + (SystemClock.uptimeMillis() - t0)
                        + " ms dopo il JPEG di HDR+ (" + (SystemClock.uptimeMillis() - fastRequestedAt) + " ms dallo scatto)");
                return bmp;
            }
            String name = displayName(cr, jpegUri);
            if (name == null) return null;
            String base = name.contains(".") ? name.substring(0, name.indexOf('.')) : name;
            // Tele a piena risoluzione: il fotogramma dello stream fisico al posto del RAW fuso da circa 1 MP.
            boolean teleShot = SfTele.PHYS.equals(LogicalCamera.lastActive()) && SfTele.enabled();
            byte[] teleFrame = teleShot ? SfTele.take(10_000) : null;
            if (teleShot && teleFrame == null) Log.w(TAG, "tele: nessun fotogramma a piena risoluzione, uso il DNG");
            Rect teleCrop = null;
            Dng.Raw dr;
            if (teleFrame != null) {
                dr = new Dng.Raw(teleFrame, SfTele.W, SfTele.H);
                teleCrop = SfTele.crop(result);
                Log.i(TAG, "tele a piena risoluzione: fotogramma " + SfTele.W + "x" + SfTele.H + ", ritaglio " + teleCrop);
            } else {
                dng = waitForDng(cr, ctx.getPackageName(), base);
                if (dng == null) {
                    Log.w(TAG, "DNG di " + base + " non trovato");
                    return null;
                }
                byte[] dngBytes;
                try (InputStream in = cr.openInputStream(dng)) {
                    dngBytes = readAll(in);
                }
                dr = Dng.toRaw10(dngBytes);
                if (dr == null) return null;
            }
            int w = W, h = H;
            byte[] raw = dr.data;
            int cw = dr.w, ch = dr.h;
            if (teleFrame != null) {
                raw = Dng.reframe(dr, w, h, true);
                cw--;
                ch--;
            } else if (dr.w != W || dr.h != H) {
                // RAW più piccolo: tele o ultragrandangolo. Serve l'ordine dei filtri vero dell'obiettivo attivo.
                String active = LogicalCamera.lastActive();
                Integer cfa = active == null ? null : SfColor.physicalCfa(active);
                if (cfa == null || (cfa != 0 && cfa != 3)) {
                    Log.w(TAG, "DNG non usato: " + dr.w + "x" + dr.h + ", obiettivo " + active + ", filtri " + cfa);
                    return null;
                }
                w = (dr.w + 31) / 32 * 32;
                h = (dr.h + 31) / 32 * 32;
                raw = Dng.reframe(dr, w, h, cfa == 3);
                if (cfa == 3) {
                    cw--;
                    ch--;
                }
                Log.i(TAG, "RAW " + dr.w + "x" + dr.h + " dell'obiettivo " + active + (cfa == 3 ? " (BGGR, spostato di un pixel)" : "")
                        + " -> " + w + "x" + h);
            }
            byte[] nv12 = runIsp(ctx, result, raw, w, h);
            if (nv12 == null) return null;
            Bitmap bmp = finish(toBitmap(nv12, w, h), teleCrop, cw, ch, origW, origH);
            Log.i(TAG, "foto sviluppata dall'ISP in " + (SystemClock.uptimeMillis() - t0) + " ms");
            return bmp;
        } catch (Throwable t) {
            Log.e(TAG, "sviluppo ISP non riuscito: " + t);
            return null;
        } finally {
            if (dng != null && !SfSettings.bool(SfSettings.ISP_KEEP_DNG, false)) {
                try {
                    cr.delete(dng, null, null);
                } catch (Throwable ignored) {
                }
            }
        }
    }

    /** Ritaglio (tele, o bordo aggiunto per l'allineamento), rotazione e dimensioni della foto di HDR+. */
    private static Bitmap finish(Bitmap bmp, Rect teleCrop, int cw, int ch, int origW, int origH) {
        int w = bmp.getWidth(), h = bmp.getHeight();
        if (teleCrop != null) {
            Rect r = new Rect(teleCrop);
            r.intersect(0, 0, cw, ch);
            Bitmap c = Bitmap.createBitmap(bmp, r.left, r.top, r.width(), r.height());
            if (c != bmp) bmp.recycle();
            bmp = c;
        } else if (cw != w || ch != h) {
            Bitmap c = Bitmap.createBitmap(bmp, 0, 0, cw, ch);
            if (c != bmp) bmp.recycle();
            bmp = c;
        }
        if ((origW > origH) != (bmp.getWidth() > bmp.getHeight())) {
            Matrix m = new Matrix();
            m.postRotate(90);
            Bitmap r = Bitmap.createBitmap(bmp, 0, 0, bmp.getWidth(), bmp.getHeight(), m, true);
            bmp.recycle();
            bmp = r;
        }
        if (bmp.getWidth() != origW || bmp.getHeight() != origH) {
            // Stesse dimensioni della foto di HDR+ (EXIF, gain map e miniature restano coerenti).
            Bitmap sc = Bitmap.createScaledBitmap(bmp, origW, origH, true);
            if (sc != bmp) bmp.recycle();
            bmp = sc;
        }
        return bmp;
    }

    /** RAW16 10 bit -> ISP (offline_isp come root) -> NV12, oppure null. Un solo sviluppo per volta. */
    private static synchronized byte[] runIsp(Context ctx, CaptureResult result, byte[] raw, int w, int h) throws Exception {
        byte[] meta = dumpResult(ctx, result);
        install(ctx);
        suWrite(DIR + "/in.raw16", raw);
        suWrite(DIR + "/result_meta.bin", meta);
        String cmd = "LD_LIBRARY_PATH=/system/lib64 " + DIR + "/offline_isp mode=0 camera=2 w=" + w + " h=" + h
                + " in=" + DIR + "/in.raw16 resultmeta=" + DIR + "/result_meta.bin vtypes=" + DIR + "/vendor_tags.txt"
                + " meta=1 settings=4 reqframe=-1 keys=1 intent=2 scene=0 nr=1 bpsmode=37 " + OPLUS_TAGS
                + " cfgtags=1 addzero=0x80600002:24808 bpsgain=1.0 waitms=150 out=" + DIR + " outfile=" + DIR + "/out.nv";
        String log = su(cmd, null, 20);
        Log.i(TAG, "offline_isp:\n" + log);
        byte[] nv12 = suRead(DIR + "/out.nv");
        if (nv12 == null || nv12.length < w * h * 3 / 2 || !hasContent(nv12, w, h)) {
            Log.w(TAG, "uscita ISP vuota");
            return null;
        }
        return nv12;
    }

    // ---- Sviluppo veloce: il RAW dello scatto va all'ISP appena arriva, mentre HDR+ lavora ancora. ----

    private static volatile boolean fastShot;
    private static volatile long fastRequestedAt;
    private static final Object EARLY = new Object();
    private static byte[] earlyNv;
    private static boolean earlyRunning;
    private static long earlyAt;
    private static android.os.Handler earlyWorker;

    /** Un solo fotogramma per richiesta di scatto (l'app può riusare la richiesta: arrivava un secondo fotogramma). */
    private static volatile boolean frameTaken;

    /** La richiesta di scatto ha l'uscita RAW del sensore principale (da SfTele.onBuilder). */
    static void onFastRequest() {
        frameTaken = false;
        fastRequestedAt = SystemClock.uptimeMillis();
        synchronized (EARLY) {
            earlyNv = null;
            earlyRunning = true;
            earlyAt = fastRequestedAt;
        }
        SfTele.MAIN.onFrame = SfIsp::onFastFrame;
    }

    private static void onFastFrame(byte[] raw) {
        SfTele.MAIN.drop();
        if (frameTaken) {
            Log.i(TAG, "sviluppo veloce: secondo fotogramma della stessa richiesta ignorato");
            return;
        }
        frameTaken = true;
        if (!fastShot) {
            // Scatto senza sviluppo veloce (poca luce, altro obiettivo): niente lavoro inutile sull'ISP.
            synchronized (EARLY) {
                earlyRunning = false;
                EARLY.notifyAll();
            }
            return;
        }
        final CaptureResult result = last;
        synchronized (EARLY) {
            if (earlyWorker == null) {
                android.os.HandlerThread t = new android.os.HandlerThread("EuthopiarIspFast");
                t.start();
                earlyWorker = new android.os.Handler(t.getLooper());
            }
        }
        earlyWorker.post(() -> {
            byte[] nv = null;
            long t0 = SystemClock.uptimeMillis();
            try {
                Context ctx = (Context) Class.forName("android.app.ActivityThread").getMethod("currentApplication").invoke(null);
                if (ctx != null && result != null) nv = runIsp(ctx, result, raw, W, H);
                else Log.w(TAG, "sviluppo veloce: manca " + (ctx == null ? "il contesto" : "il risultato di scatto"));
            } catch (Throwable t) {
                Log.e(TAG, "sviluppo veloce non riuscito: " + t);
            }
            Log.i(TAG, "sviluppo veloce: ISP " + (SystemClock.uptimeMillis() - t0) + " ms, "
                    + (SystemClock.uptimeMillis() - fastRequestedAt) + " ms dallo scatto" + (nv == null ? " (fallito)" : ""));
            if (nv != null && SfSettings.bool(SfSettings.ISP_SAVE_NOW, false)) saveNow(nv.clone());
            synchronized (EARLY) {
                earlyNv = nv;
                earlyRunning = false;
                EARLY.notifyAll();
            }
        });
    }

    /** Parte del nome delle copie salvate da "foto subito". */
    static final String EARLY_SUFFIX = "_SUBITO";
    private static final java.util.Set<Long> EARLY_IDS = java.util.Collections.synchronizedSet(new java.util.HashSet<>());

    /** Copia salvata da "foto subito": il miglioramento dopo HDR+ non la deve prendere come una nuova foto. */
    static boolean isEarlyCopy(long id) {
        return EARLY_IDS.contains(id);
    }

    private static byte[] fastCache;
    private static long fastCacheAt;

    /** L'immagine dello sviluppo veloce dell'ultimo scatto, se di meno di 30 s fa. */
    private static byte[] reuseFast() {
        synchronized (EARLY) {
            if (fastCache == null || SystemClock.uptimeMillis() - fastCacheAt > 30_000) return null;
            return fastCache.clone();
        }
    }

    /** Foto salvata da "foto subito" per l'ultimo scatto (resta: è la foto dello scatto). */
    private static volatile Uri savedPhoto;
    private static volatile long savedPhotoAt;

    /** La foto subito dell'ultimo scatto, se salvata negli ultimi 20 s (per aprirla senza aspettare HDR+). */
    static Uri readyFastPhoto() {
        Uri u = savedPhoto;
        return u != null && SystemClock.uptimeMillis() - savedPhotoAt < 20_000 ? u : null;
    }

    /**
     * La foto di HDR+ di uno scatto con "foto subito": la foto dello scatto è già quella dell'ISP, quindi la copia di
     * HDR+ viene cancellata. Restituisce true se l'ha cancellata.
     */
    static boolean dropHdrPhoto(Context ctx, Uri uri) {
        if (uri == null || SAVED_TIMES.isEmpty()) return false;
        try {
            String name = displayName(ctx.getContentResolver(), uri);
            if (name == null || name.contains(EARLY_SUFFIX)) return false;
            // Il nome della foto di HDR+ porta l'ora dello scatto (UTC): PXL_aaaammgg_hhmmssmmm...
            long shot = nameTime(name);
            long match = -1;
            synchronized (SAVED_TIMES) {
                for (long t : SAVED_TIMES) if (shot > 0 && Math.abs(t - shot) <= 2_000) match = t;
            }
            if (match < 0) {
                Log.i(TAG, "foto subito: " + name + " non è di uno scatto veloce, resta");
                return false;
            }
            int n = ctx.getContentResolver().delete(uri, null, null);
            Log.i(TAG, "foto subito: foto di HDR+ " + name + " tolta (" + n + ")");
            return n > 0;
        } catch (Throwable t) {
            Log.w(TAG, "foto di HDR+ non tolta: " + t);
            return false;
        }
    }

    /** Ore degli scatti con foto subito (ms, ora del telefono), le ultime 20. */
    private static final java.util.ArrayDeque<Long> SAVED_TIMES = new java.util.ArrayDeque<>();

    /** Ora dello scatto dal nome della foto (PXL_aaaammgg_hhmmssmmm, UTC), o -1. */
    static long nameTime(String name) {
        try {
            java.util.regex.Matcher m = java.util.regex.Pattern.compile("PXL_(\\d{8}_\\d{9})").matcher(name);
            if (!m.find()) return -1;
            java.text.SimpleDateFormat f = new java.text.SimpleDateFormat("yyyyMMdd_HHmmssSSS", java.util.Locale.US);
            f.setTimeZone(java.util.TimeZone.getTimeZone("UTC"));
            return f.parse(m.group(1)).getTime();
        } catch (Throwable t) {
            return -1;
        }
    }

    /** Dati essenziali della foto: data, telefono, esposizione (l'immagine è già ruotata). */
    private static void writeExif(java.io.File f, long takenMs, CaptureResult r) {
        try {
            android.media.ExifInterface e = new android.media.ExifInterface(f.getAbsolutePath());
            java.text.SimpleDateFormat df = new java.text.SimpleDateFormat("yyyy:MM:dd HH:mm:ss", java.util.Locale.US);
            String d = df.format(new java.util.Date(takenMs));
            e.setAttribute(android.media.ExifInterface.TAG_DATETIME, d);
            e.setAttribute(android.media.ExifInterface.TAG_DATETIME_ORIGINAL, d);
            e.setAttribute(android.media.ExifInterface.TAG_DATETIME_DIGITIZED, d);
            String off = new java.text.SimpleDateFormat("XXX", java.util.Locale.US).format(new java.util.Date(takenMs));
            e.setAttribute(android.media.ExifInterface.TAG_OFFSET_TIME_ORIGINAL, off);
            e.setAttribute(android.media.ExifInterface.TAG_MAKE, android.os.Build.MANUFACTURER);
            e.setAttribute(android.media.ExifInterface.TAG_MODEL, android.os.Build.MODEL);
            e.setAttribute(android.media.ExifInterface.TAG_ORIENTATION, "1");
            if (r != null) {
                Integer iso = r.get(CaptureResult.SENSOR_SENSITIVITY);
                Long exp = r.get(CaptureResult.SENSOR_EXPOSURE_TIME);
                Float fn = r.get(CaptureResult.LENS_APERTURE);
                Float fl = r.get(CaptureResult.LENS_FOCAL_LENGTH);
                if (iso != null) e.setAttribute(android.media.ExifInterface.TAG_ISO_SPEED_RATINGS, String.valueOf(iso));
                if (exp != null) e.setAttribute(android.media.ExifInterface.TAG_EXPOSURE_TIME, String.valueOf(exp / 1e9));
                if (fn != null) e.setAttribute(android.media.ExifInterface.TAG_F_NUMBER, String.valueOf(fn));
                if (fl != null) e.setAttribute(android.media.ExifInterface.TAG_FOCAL_LENGTH, Math.round(fl * 1000) + "/1000");
            }
            e.saveAttributes();
        } catch (Throwable t) {
            Log.w(TAG, "dati EXIF della foto subito non scritti: " + t);
        }
    }

    /** Foto subito: JPEG dell'immagine dell'ISP in galleria, ruotato come chiesto dall'app. */
    private static void saveNow(byte[] nv) {
        long t0 = SystemClock.uptimeMillis();
        try {
            Context ctx = (Context) Class.forName("android.app.ActivityThread").getMethod("currentApplication").invoke(null);
            Bitmap bmp = toBitmap(nv, W, H);
            int rot = SfTele.MAIN.jpegOrientation;
            if (rot % 360 != 0) {
                Matrix m = new Matrix();
                m.postRotate(rot);
                Bitmap r = Bitmap.createBitmap(bmp, 0, 0, bmp.getWidth(), bmp.getHeight(), m, true);
                bmp.recycle();
                bmp = r;
            }
            long takenMs = System.currentTimeMillis() - (SystemClock.uptimeMillis() - fastRequestedAt);
            String name = "PXL_" + new java.text.SimpleDateFormat("yyyyMMdd_HHmmssSSS", java.util.Locale.US)
                    .format(new java.util.Date(takenMs)) + EARLY_SUFFIX + ".jpg";
            java.io.File tmp = java.io.File.createTempFile("euthopiar_subito", ".jpg", ctx.getCacheDir());
            try (OutputStream os = new java.io.FileOutputStream(tmp)) {
                bmp.compress(Bitmap.CompressFormat.JPEG, 95, os);
            }
            bmp.recycle();
            writeExif(tmp, takenMs, last);
            android.content.ContentValues v = new android.content.ContentValues();
            v.put(MediaStore.MediaColumns.DISPLAY_NAME, name);
            v.put(MediaStore.MediaColumns.MIME_TYPE, "image/jpeg");
            v.put(MediaStore.MediaColumns.RELATIVE_PATH, "DCIM/Camera");
            v.put(MediaStore.MediaColumns.IS_PENDING, 1);
            v.put(MediaStore.MediaColumns.DATE_TAKEN, takenMs);
            ContentResolver cr = ctx.getContentResolver();
            Uri u = cr.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, v);
            if (u == null) throw new IllegalStateException("inserimento non riuscito");
            EARLY_IDS.add(ContentUris.parseId(u));
            try (OutputStream os = cr.openOutputStream(u); InputStream in = new java.io.FileInputStream(tmp)) {
                byte[] buf = new byte[1 << 16];
                int k;
                while ((k = in.read(buf)) > 0) os.write(buf, 0, k);
            }
            //noinspection ResultOfMethodCallIgnored
            tmp.delete();
            v.clear();
            v.put(MediaStore.MediaColumns.IS_PENDING, 0);
            cr.update(u, v, null, null);
            savedPhoto = u;
            savedPhotoAt = SystemClock.uptimeMillis();
            synchronized (SAVED_TIMES) {
                SAVED_TIMES.addLast(takenMs);
                while (SAVED_TIMES.size() > 20) SAVED_TIMES.removeFirst();
            }
            Log.i(TAG, "foto subito: " + name + " salvata in " + (SystemClock.uptimeMillis() - t0) + " ms, "
                    + (SystemClock.uptimeMillis() - fastRequestedAt) + " ms dallo scatto");
        } catch (Throwable t) {
            Log.e(TAG, "foto subito non salvata: " + t);
        }
    }

    /** L'immagine dello sviluppo veloce di questo scatto: aspetta se è ancora in corso (poi viene consumata). */
    private static byte[] waitEarly(long maxWaitMs) throws InterruptedException {
        long until = SystemClock.uptimeMillis() + maxWaitMs;
        synchronized (EARLY) {
            if (SystemClock.uptimeMillis() - earlyAt > 30_000) return null;
            while (earlyNv == null && earlyRunning) {
                long left = until - SystemClock.uptimeMillis();
                if (left <= 0) break;
                EARLY.wait(left);
            }
            byte[] nv = earlyNv;
            earlyNv = null;
            earlyRunning = false;
            return nv;
        }
    }

    private static String iso(CaptureResult r) {
        try {
            Integer v = r == null ? null : r.get(CaptureResult.SENSOR_SENSITIVITY);
            return v == null ? "?" : String.valueOf(v);
        } catch (Throwable t) {
            return "?";
        }
    }

    /** Tag OnePlus che il nodo OPLUS dell'OFE richiede (valori dal programma di prova riuscito). */
    private static final String OPLUS_TAGS = "addtag=0x81180188:1:10 addtag=0x8118018c:0:0 addtag=0x811801b3:1:0 "
            + "addtag=0x811801e6:1:0 addtag=0x81180153:1:87 addtag=0x80c20031:2:0 addtag=0x81180100:2:0 "
            + "addtag=0x80c2002f:1:28/0/0/0/-1082130432/0/0/0/0/0/1065353216/0/2/1078249779/1078249779/1099956224/0/"
            + "1065353216/1078249779/1065353216/-1041030003/0/1062417544/1093433250/1/0/0/0/0/0/0/0/0/0/0/0/0/0/0/0/0/"
            + "0/0/0/0/0/0/0/0/0/0/0/0/40/0/0/0/0/0/0/0/0/0/0/0/0/0/0/0/0/0/0/1/1/3581/154/452/488/28/513/1155859602/"
            + "1053591993/1053052688/1099956224/0/0/409362058/896/0/0/0/0/0/0/0/0/0/0/0/0/0/0/0/0/0/0/0/0/0/0/0/0/0/0/0/0/"
            + "0/0/0/0/0/0/0/0/0/0/0/0/0/0/0/0/0/0/0/0/0/0/0/0";

    private static String displayName(ContentResolver cr, Uri uri) {
        try (Cursor c = cr.query(uri, new String[]{MediaStore.MediaColumns.DISPLAY_NAME}, null, null, null)) {
            return c != null && c.moveToFirst() ? c.getString(0) : null;
        }
    }

    private static Uri waitForDng(ContentResolver cr, String pkg, String base) throws InterruptedException {
        Uri files = MediaStore.Files.getContentUri("external");
        long until = SystemClock.uptimeMillis() + DNG_WAIT_MS;
        while (SystemClock.uptimeMillis() < until) {
            Bundle args = new Bundle();
            args.putString(ContentResolver.QUERY_ARG_SQL_SELECTION, MediaStore.MediaColumns.OWNER_PACKAGE_NAME
                    + "=? AND " + MediaStore.MediaColumns.DISPLAY_NAME + " LIKE ? AND " + MediaStore.MediaColumns.SIZE + ">0");
            args.putStringArray(ContentResolver.QUERY_ARG_SQL_SELECTION_ARGS, new String[]{pkg, base + "%.dng"});
            try (Cursor c = cr.query(files, new String[]{MediaStore.MediaColumns._ID}, args, null)) {
                if (c != null && c.moveToFirst()) return ContentUris.withAppendedId(files, c.getLong(0));
            }
            Thread.sleep(300);
        }
        return null;
    }

    /** Tutti i tag del risultato (standard e vendor) nel formato letto da offline_isp: tag, tipo, numero, dati. */
    private static byte[] dumpResult(Context ctx, CaptureResult r) throws Exception {
        Field fr = CaptureResult.class.getDeclaredField("mResults");
        fr.setAccessible(true);
        Object nat = fr.get(r);
        Class<?> cn = nat.getClass();
        Method rv = cn.getMethod("readValues", int.class);
        Method nt = cn.getMethod("getNativeType", int.class, long.class);
        Map<Integer, Integer> vt = vendorTypes(ctx);
        List<Integer> tags = new ArrayList<>();
        for (int s = 0; s < 0x40; s++) for (int i = 0; i < 0x80; i++) tags.add((s << 16) | i);
        tags.addAll(vt.keySet());
        int[] tsize = {1, 4, 4, 8, 8, 8};
        ByteArrayOutputStream bo = new ByteArrayOutputStream(64 * 1024);
        DataOutputStream o = new DataOutputStream(bo);
        int n = 0;
        for (int tag : tags) {
            byte[] v;
            try {
                v = (byte[]) rv.invoke(nat, tag);
            } catch (Throwable t) {
                continue;
            }
            if (v == null) continue;
            int type;
            Integer known = vt.get(tag);
            if (known != null) type = known;
            else try {
                type = (Integer) nt.invoke(null, tag, -1L);
            } catch (Throwable t) {
                continue;
            }
            if (type < 0 || type > 5) continue;
            int count = v.length / tsize[type];
            o.writeInt(Integer.reverseBytes(tag));
            o.writeByte(type);
            o.writeInt(Integer.reverseBytes(count));
            o.write(v, 0, count * tsize[type]);
            n++;
        }
        o.flush();
        Log.i(TAG, "metadati dello scatto: " + n + " voci");
        return bo.toByteArray();
    }

    private static synchronized Map<Integer, Integer> vendorTypes(Context ctx) throws Exception {
        if (vendorTypes != null) return vendorTypes;
        Map<Integer, Integer> m = new HashMap<>();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(ctx.getAssets().open("euthopiar/isp/vendor_tags.txt")))) {
            for (String l; (l = br.readLine()) != null; ) {
                l = l.trim();
                if (!l.startsWith("0x")) continue;
                String[] p = l.split("\\s+");
                if (p.length >= 3) m.put((int) Long.parseLong(p[0].substring(2), 16), Integer.parseInt(p[2]));
            }
        }
        vendorTypes = m;
        return m;
    }

    /** Copia programma e tipi dei tag in /data/adb (da root: il servizio offline non è accessibile all'app). */
    private static synchronized void install(Context ctx) throws Exception {
        if (installed) return;
        byte[] bin;
        try (InputStream in = ctx.getAssets().open("euthopiar/isp/offline_isp")) {
            bin = readAll(in);
        }
        byte[] types;
        try (InputStream in = ctx.getAssets().open("euthopiar/isp/vendor_tags.txt")) {
            types = readAll(in);
        }
        su("mkdir -p " + DIR + " && chmod 700 " + DIR, null, 10);
        suWrite(DIR + "/offline_isp", bin);
        suWrite(DIR + "/vendor_tags.txt", types);
        su("chmod 755 " + DIR + "/offline_isp", null, 10);
        installed = true;
    }

    private static void suWrite(String path, byte[] data) throws Exception {
        su("cat > " + path, data, 30);
    }

    private static byte[] suRead(String path) throws Exception {
        Process p = new ProcessBuilder("su", "-c", "cat " + path).redirectErrorStream(false).start();
        byte[] out;
        try (InputStream in = p.getInputStream()) {
            out = readAll(in);
        }
        p.waitFor(20, TimeUnit.SECONDS);
        return out;
    }

    /** Esegue un comando come root; scrive "input" sullo standard input; restituisce l'uscita (testo). */
    private static String su(String cmd, byte[] input, int timeoutS) throws Exception {
        Process p = new ProcessBuilder("su", "-c", cmd).redirectErrorStream(true).start();
        if (input != null) {
            try (OutputStream os = p.getOutputStream()) {
                os.write(input);
            }
        } else {
            p.getOutputStream().close();
        }
        byte[] out;
        try (InputStream in = p.getInputStream()) {
            out = readAll(in);
        }
        if (!p.waitFor(timeoutS, TimeUnit.SECONDS)) {
            p.destroy();
            throw new IllegalStateException("comando root scaduto: " + cmd.split(" ")[0]);
        }
        if (p.exitValue() != 0) throw new IllegalStateException("comando root fallito (" + p.exitValue() + "): "
                + new String(out, "UTF-8").trim());
        return new String(out, "UTF-8");
    }

    private static boolean hasContent(byte[] nv12, int w, int h) {
        int nonzero = 0, step = Math.max(1, w * h / 3072);
        for (int i = 0; i < w * h; i += step) if (nv12[i] != 0) nonzero++;
        return nonzero > (w * h / step) / 4;
    }

    /** NV12 (Y, poi UV) -> NV21 -> JPEG (qualità alta) -> Bitmap. */
    private static Bitmap toBitmap(byte[] nv12, int w, int h) {
        int ySize = w * h;
        for (int i = ySize; i + 1 < ySize + ySize / 2; i += 2) {
            byte u = nv12[i];
            nv12[i] = nv12[i + 1];
            nv12[i + 1] = u;
        }
        YuvImage yuv = new YuvImage(nv12, ImageFormat.NV21, w, h, null);
        ByteArrayOutputStream jpeg = new ByteArrayOutputStream(ySize / 2);
        yuv.compressToJpeg(new Rect(0, 0, w, h), 100, jpeg);
        BitmapFactory.Options o = new BitmapFactory.Options();
        o.inPreferredConfig = Bitmap.Config.ARGB_8888;
        return BitmapFactory.decodeByteArray(jpeg.toByteArray(), 0, jpeg.size(), o);
    }

    private static byte[] readAll(InputStream in) throws java.io.IOException {
        ByteArrayOutputStream b = new ByteArrayOutputStream(1 << 20);
        byte[] buf = new byte[1 << 16];
        int n;
        while ((n = in.read(buf)) > 0) b.write(buf, 0, n);
        return b.toByteArray();
    }

    /** Lettura minima di un DNG non compresso: immagine CFA a 16 bit -> RAW16 10 bit (nero 64, bianco 1023). */
    static final class Dng {
        private Dng() {}

        /** RAW16 10 bit con le sue dimensioni. */
        static final class Raw {
            final byte[] data;
            final int w, h;

            Raw(byte[] data, int w, int h) {
                this.data = data;
                this.w = w;
                this.h = h;
            }
        }

        /**
         * Ingrandisce il RAW a w x h (bordi ripetuti a passo 2, così l'ordine dei filtri resta) e, con shift, lo
         * sposta di un pixel in diagonale: BGGR diventa RGGB.
         */
        static byte[] reframe(Raw r, int w, int h, boolean shift) {
            int o = shift ? 1 : 0;
            byte[] out = new byte[w * h * 2];
            int sw = r.w - o, sh = r.h - o;
            for (int y = 0; y < h; y++) {
                int sy = y < sh ? y : sh - 2 + ((y - sh) & 1);
                sy = Math.max(0, sy) + o;
                for (int x = 0; x < w; x++) {
                    int sx = x < sw ? x : sw - 2 + ((x - sw) & 1);
                    sx = Math.max(0, sx) + o;
                    int si = (sy * r.w + sx) * 2, di = (y * w + x) * 2;
                    out[di] = r.data[si];
                    out[di + 1] = r.data[si + 1];
                }
            }
            return out;
        }

        static Raw toRaw10(byte[] d) {
            ByteBuffer b = ByteBuffer.wrap(d);
            if (d[0] == 'I' && d[1] == 'I') b.order(ByteOrder.LITTLE_ENDIAN);
            else if (d[0] == 'M' && d[1] == 'M') b.order(ByteOrder.BIG_ENDIAN);
            else return fail("non è un DNG");
            List<Integer> ifds = new ArrayList<>();
            ifds.add(b.getInt(4));
            for (int k = 0; k < ifds.size() && k < 16; k++) {
                Map<Integer, long[]> t = readIfd(b, ifds.get(k));
                long[] sub = t.get(330);
                if (sub != null) for (long s : sub) ifds.add((int) s);
                long[] photometric = t.get(262), width = t.get(256), height = t.get(257);
                if (photometric == null || photometric[0] != 32803 || width == null || height == null) continue;
                int w = (int) width[0], h = (int) height[0];
                if (w < 64 || h < 64 || w > 8192 || h > 8192) return fail("dimensione RAW " + w + "x" + h);
                long[] comp = t.get(259), bits = t.get(258), offs = t.get(273), counts = t.get(279), cfa = t.get(33422);
                if (comp != null && comp[0] != 1) return fail("DNG compresso (" + comp[0] + ")");
                if (bits == null || bits[0] != 16 || offs == null || counts == null) return fail("formato RAW non supportato");
                if (cfa != null && cfa.length == 4 && !(cfa[0] == 0 && cfa[1] == 1 && cfa[2] == 1 && cfa[3] == 2)) {
                    return fail("ordine dei colori del DNG diverso da RGGB");
                }
                double black = avg(t.get(50714), 0), white = avg(t.get(50717), 65535);
                byte[] out = new byte[w * h * 2];
                ByteBuffer ob = ByteBuffer.wrap(out).order(ByteOrder.LITTLE_ENDIAN);
                double scale = (1023 - 64) / Math.max(1, white - black);
                int px = 0;
                for (int s = 0; s < offs.length && px < w * h; s++) {
                    int pos = (int) offs[s], end = pos + (int) counts[s];
                    for (; pos + 1 < end && px < w * h; pos += 2, px++) {
                        int v = b.getShort(pos) & 0xffff;
                        int o = (int) Math.round(64 + (v - black) * scale);
                        ob.putShort(px * 2, (short) Math.max(0, Math.min(1023, o)));
                    }
                }
                if (px < w * h) return fail("dati RAW incompleti");
                Log.i(TAG, "DNG " + w + "x" + h + ": nero " + black + ", bianco " + white);
                return new Raw(out, w, h);
            }
            return fail("nessuna immagine CFA nel DNG");
        }

        private static Raw fail(String why) {
            Log.w(TAG, "DNG non usato: " + why);
            return null;
        }

        private static double avg(long[] v, double def) {
            if (v == null || v.length == 0) return def;
            double s = 0;
            for (long x : v) s += asNumber(x);
            return s / v.length;
        }

        /** Valori razionali salvati come double (bit) da readIfd; interi come numero. */
        private static double asNumber(long x) {
            return (x & RATIONAL_FLAG) != 0 ? Double.longBitsToDouble(x & ~RATIONAL_FLAG) : x;
        }

        private static final long RATIONAL_FLAG = 1L << 63;

        private static Map<Integer, long[]> readIfd(ByteBuffer b, int off) {
            Map<Integer, long[]> t = new HashMap<>();
            int n = b.getShort(off) & 0xffff;
            for (int i = 0; i < n; i++) {
                int e = off + 2 + i * 12;
                int tag = b.getShort(e) & 0xffff, type = b.getShort(e + 2) & 0xffff, count = b.getInt(e + 4);
                int size = type == 3 ? 2 : type == 4 ? 4 : (type == 5 || type == 10) ? 8 : type == 1 || type == 7 ? 1 : 0;
                if (size == 0 || count <= 0 || count > 1 << 20) continue;
                int p = size * count <= 4 ? e + 8 : b.getInt(e + 8);
                long[] v = new long[count];
                for (int k = 0; k < count; k++) {
                    switch (type) {
                        case 1: case 7: v[k] = b.get(p + k) & 0xff; break;
                        case 3: v[k] = b.getShort(p + k * 2) & 0xffff; break;
                        case 4: v[k] = b.getInt(p + k * 4) & 0xffffffffL; break;
                        default: {
                            long num = type == 5 ? b.getInt(p + k * 8) & 0xffffffffL : b.getInt(p + k * 8);
                            long den = type == 5 ? b.getInt(p + k * 8 + 4) & 0xffffffffL : b.getInt(p + k * 8 + 4);
                            v[k] = Double.doubleToLongBits(den == 0 ? 0 : (double) num / den) | RATIONAL_FLAG;
                        }
                    }
                }
                t.put(tag, v);
            }
            return t;
        }
    }
}
