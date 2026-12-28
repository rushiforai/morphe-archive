// Ported from euthopiar-patches (GPL-3.0): app.euthopiar.extension.pixelcamera.AiEnhance.java
package app.morphe.extension.pixelcamera;

import android.app.Application;
import android.content.ContentResolver;
import android.content.ContentUris;
import android.content.Context;
import android.database.ContentObserver;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.media.ExifInterface;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.SystemClock;
import android.provider.MediaStore;
import android.util.Log;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Miglioramento AI delle foto: dopo HDR+, la foto viene passata a una rete neurale (Real-ESRGAN compatta,
 * licenza BSD-3) sulla GPU Adreno, che pulisce il rumore residuo e rende più netti i bordi. Il risultato
 * viene mescolato con l'originale (forza regolabile) e sovrascrive la foto nella galleria.
 *
 * Il modello lavora a metà risoluzione e restituisce l'immagine a risoluzione piena (x4 poi /2), a tasselli.
 */
@SuppressWarnings("unused")
public final class AiEnhance {
    private AiEnhance() {}

    private static final String TAG = "EuthopiarAI";
    /** Modalità: modello, lato del tassello in ingresso e fattore (ingresso = foto / fattore, uscita = foto). */
    private static final class Mode {
        final String asset; final int tile; final int scale;
        AiRunner runner;
        Mode(String asset, int tile, int scale) { this.asset = asset; this.tile = tile; this.scale = scale; }
    }
    // Normale: metà risoluzione -> x4 -> /2 (dentro il modello) = risoluzione piena.
    private static final Mode ENHANCE = new Mode("euthopiar/enhance.tflite", 192, 2);
    // Zoom digitale forte: un quarto di risoluzione -> x4 = risoluzione piena, con i dettagli ricostruiti dall'AI.
    private static final Mode ZOOM = new Mode("euthopiar/zoom.tflite", 128, 4);
    private static final double ZOOM_THRESHOLD = 3.0;
    private static final int PAD = 8;             // bordo di sovrapposizione in ingresso
    private static final long RECENT_MS = 30_000;
    private static final long TILE_PAUSE_MS = 6;

    private static final Object LOCK = new Object();
    private static final Set<Long> done = Collections.synchronizedSet(new HashSet<>());
    private static final Set<Long> busy = Collections.synchronizedSet(new HashSet<>());
    private static Handler worker;
    private static ContentObserver observer;
    private static Context context;
    private static boolean broken;
    private static long sessionStartMs;

    /** Forza 0-100. La patch sostituisce il valore. 0 = spento. */
    /** Valore scelto in Morphe (la patch lo sostituisce). */
    static int defaultStrength() {
        return 50;
    }

    /** Forza attuale: dalle impostazioni SF patches, altrimenti quella scelta in Morphe. */
    static int strength() {
        return SfSettings.integer(SfSettings.AI_STRENGTH, defaultStrength());
    }

    /** Miglioramento AI attivo (la rete neurale). */
    static boolean aiEnabled() {
        return SfSettings.bool(SfSettings.AI_ENABLED, true) && strength() > 0 && !broken;
    }

    /** C'è un passaggio dopo HDR+: AI e/o sviluppo sul chip d'immagine. */
    public static boolean enabled() {
        return aiEnabled() || SfIsp.enabled();
    }

    /** C'è almeno una foto recente ancora da migliorare o in elaborazione. */
    public static boolean anyPending() {
        return enabled() && !busy.isEmpty();
    }

    /** La foto con questo id è in coda o in elaborazione AI (ProcessingWait aspetta). */
    public static boolean pending(long id, long modifiedMs) {
        if (!enabled()) return false;
        if (busy.contains(id)) return true;
        if (done.contains(id)) return false;
        // Foto appena salvata non ancora presa in carico: aspetta solo se è recente e c'è l'osservatore.
        return observer != null && modifiedMs >= sessionStartMs - 5_000
                && System.currentTimeMillis() - modifiedMs < RECENT_MS;
    }

    /** Chiamato a ogni scatto (prima di Gcam_StartShotCapture): prepara l'osservatore della galleria. */
    public static void onShot() {
        if (!enabled()) return;
        try {
            synchronized (LOCK) {
                if (observer != null) return;
                context = currentApplication();
                if (context == null) return;
                // Priorità bassa: il mirino deve restare fluido mentre l'AI lavora.
                HandlerThread t = new HandlerThread("EuthopiarAI", android.os.Process.THREAD_PRIORITY_BACKGROUND);
                t.start();
                worker = new Handler(t.getLooper());
                sessionStartMs = System.currentTimeMillis();
                observer = new ContentObserver(worker) {
                    @Override
                    public void onChange(boolean selfChange) {
                        scan();
                    }
                };
                context.getContentResolver().registerContentObserver(
                        MediaStore.Images.Media.EXTERNAL_CONTENT_URI, true, observer);
                if (aiEnabled()) worker.post(AiEnhance::warmUp);
            }
        } catch (Throwable t) {
            Log.e(TAG, "avvio non riuscito: " + t);
        }
    }

    private static Context currentApplication() throws Exception {
        Class<?> at = Class.forName("android.app.ActivityThread");
        return (Application) at.getMethod("currentApplication").invoke(null);
    }

    /** Cerca le foto di questa app pubblicate da poco e non ancora migliorate. */
    private static void scan() {
        try {
            ContentResolver cr = context.getContentResolver();
            Uri images = MediaStore.Images.Media.EXTERNAL_CONTENT_URI;
            Bundle args = new Bundle();
            args.putString(ContentResolver.QUERY_ARG_SQL_SELECTION,
                    MediaStore.MediaColumns.OWNER_PACKAGE_NAME + "=? AND " + MediaStore.MediaColumns.MIME_TYPE + "=?");
            args.putStringArray(ContentResolver.QUERY_ARG_SQL_SELECTION_ARGS,
                    new String[]{context.getPackageName(), "image/jpeg"});
            args.putStringArray(ContentResolver.QUERY_ARG_SORT_COLUMNS, new String[]{MediaStore.MediaColumns.DATE_MODIFIED});
            args.putInt(ContentResolver.QUERY_ARG_SORT_DIRECTION, ContentResolver.QUERY_SORT_DIRECTION_DESCENDING);
            args.putInt(ContentResolver.QUERY_ARG_LIMIT, 5);
            List<long[]> todo = new ArrayList<>();
            try (Cursor c = cr.query(images, new String[]{MediaStore.MediaColumns._ID,
                    MediaStore.MediaColumns.DATE_ADDED, MediaStore.MediaColumns.SIZE,
                    MediaStore.MediaColumns.DISPLAY_NAME}, args, null)) {
                while (c != null && c.moveToNext()) {
                    long id = c.getLong(0);
                    long addedMs = c.getLong(1) * 1000L;
                    if (c.getLong(2) <= 0 || addedMs < sessionStartMs - 5_000) continue;
                    if (done.contains(id) || busy.contains(id)) continue;
                    String name = c.getString(3);
                    // La notifica dell'inserimento può arrivare prima che SfIsp segni l'id: si guarda anche il nome.
                    if (SfIsp.isEarlyCopy(id) || (name != null && name.contains(SfIsp.EARLY_SUFFIX))) {
                        done.add(id);
                        continue;
                    }
                    todo.add(new long[]{id});
                }
            }
            for (long[] t : todo) {
                busy.add(t[0]);
                worker.post(() -> process(t[0]));
            }
        } catch (Throwable t) {
            Log.e(TAG, "scansione non riuscita: " + t);
        }
    }

    private static void warmUp() {
        try {
            runner(ENHANCE);
        } catch (Throwable t) {
            broken = true;
            Log.e(TAG, "modello non disponibile: " + t);
        }
    }

    private static AiRunner runner(Mode mode) throws Exception {
        if (mode.runner == null) mode.runner = AiRunner.create(context, mode.asset);
        return mode.runner;
    }

    private static void process(long id) {
        long t0 = SystemClock.uptimeMillis();
        Uri uri = ContentUris.withAppendedId(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, id);
        File tmp = null;
        try {
            waitUntilStable(uri);
            ContentResolver cr = context.getContentResolver();
            byte[] original;
            try (InputStream in = cr.openInputStream(uri)) {
                original = readAll(in);
            }
            BitmapFactory.Options o = new BitmapFactory.Options();
            o.inPreferredConfig = Bitmap.Config.ARGB_8888;
            Bitmap src = BitmapFactory.decodeByteArray(original, 0, original.length, o);
            if (src == null) throw new IllegalStateException("decodifica JPEG non riuscita");
            // Sviluppo sul chip d'immagine: se riesce, l'immagine dell'ISP prende il posto di quella di HDR+.
            Bitmap isp = SfIsp.develop(context, uri, src.getWidth(), src.getHeight());
            boolean fromIsp = isp != null;
            if (fromIsp) {
                src.recycle();
                src = isp;
            }
            if (!fromIsp && !aiEnabled()) return;

            double zoom = digitalZoom(original);
            boolean zoomMode = SfSettings.bool(SfSettings.ZOOM_AI, true)
                    && zoom >= SfSettings.integer(SfSettings.ZOOM_AI_THRESHOLD, (int) Math.round(ZOOM_THRESHOLD * 10)) / 10.0;
            float s = strength() / 100f;
            // Con lo zoom digitale l'originale è solo un ritaglio ingrandito: il risultato AI vale di più.
            if (zoomMode) s = Math.max(s, 0.8f);
            // Lo zoom AI lavora a metà risoluzione (come il miglioramento normale) ma con più forza: partire da un
            // quarto di risoluzione buttava via dettagli veri e rendeva le scritte "dipinte".
            Bitmap out;
            if (aiEnabled()) {
                out = enhance(src, s, ENHANCE);
                Log.i(TAG, "zoom digitale " + zoom + "x, modalità " + (zoomMode ? "zoom AI" : "miglioramento"));
                src.recycle();
            } else {
                out = src;
            }

            ByteArrayOutputStream jpeg = new ByteArrayOutputStream(original.length);
            out.compress(Bitmap.CompressFormat.JPEG, 98, jpeg);
            out.recycle();

            // Si sostituisce solo l'immagine principale: restano EXIF, dati HDR+, Ultra HDR e Motion Photo.
            byte[] spliced = JpegSplice.splice(original, jpeg.toByteArray());
            if (spliced != null) {
                try (OutputStream os = cr.openOutputStream(uri, "wt")) {
                    if (os == null) throw new IllegalStateException("impossibile scrivere la foto");
                    os.write(spliced);
                }
            } else {
                Log.w(TAG, "struttura JPEG non riconosciuta: salvo senza i dati extra");
                tmp = File.createTempFile("euthopiar_ai", ".jpg", context.getCacheDir());
                try (FileOutputStream fo = new FileOutputStream(tmp)) {
                    jpeg.writeTo(fo);
                }
                copyExif(original, tmp);
                try (OutputStream os = cr.openOutputStream(uri, "wt"); InputStream in = new java.io.FileInputStream(tmp)) {
                    if (os == null) throw new IllegalStateException("impossibile scrivere la foto");
                    byte[] buf = new byte[1 << 16];
                    int n;
                    while ((n = in.read(buf)) > 0) os.write(buf, 0, n);
                }
            }
            Log.i(TAG, "foto " + id + " migliorata in " + (SystemClock.uptimeMillis() - t0) + " ms");
        } catch (Throwable t) {
            Log.e(TAG, "miglioramento della foto " + id + " non riuscito: " + t);
            if (t instanceof OutOfMemoryError || t instanceof UnsatisfiedLinkError) broken = true;
        } finally {
            if (tmp != null) //noinspection ResultOfMethodCallIgnored
                tmp.delete();
            done.add(id);
            busy.remove(id);
        }
    }

    /** La fotocamera può scrivere la foto in più passaggi: aspetta che la dimensione non cambi più. */
    private static void waitUntilStable(Uri uri) throws InterruptedException {
        long last = -1;
        for (int i = 0; i < 20; i++) {
            long size = -1;
            try (Cursor c = context.getContentResolver().query(uri,
                    new String[]{MediaStore.MediaColumns.SIZE, MediaStore.MediaColumns.IS_PENDING}, null, null, null)) {
                if (c != null && c.moveToFirst() && c.getInt(1) == 0) size = c.getLong(0);
            }
            if (size > 0 && size == last) return;
            last = size;
            Thread.sleep(250);
        }
    }

    private static Bitmap enhance(Bitmap src, float strength, Mode mode) throws Exception {
        int w = src.getWidth(), h = src.getHeight();
        int S = mode.scale;
        int hw = w / S, hh = h / S;
        Bitmap small = Bitmap.createScaledBitmap(src, hw, hh, true);
        int[] smallPx = new int[hw * hh];
        small.getPixels(smallPx, 0, hw, 0, 0, hw, hh);
        small.recycle();

        int[] full = new int[w * h];
        src.getPixels(full, 0, w, 0, 0, w, h);

        AiRunner it = runner(mode);
        int tile = mode.tile, core = tile - 2 * PAD;
        float[] in = new float[tile * tile * 3];
        int outSide = tile * S;
        float[] outBuf;
        float s = Math.max(0f, Math.min(1f, strength));
        float k = 1f - s;
        long t0 = SystemClock.uptimeMillis();
        int tiles = 0;

        for (int ty = 0; ty < hh; ty += core) {
            for (int tx = 0; tx < hw; tx += core) {
                int q = 0;
                for (int y = 0; y < tile; y++) {
                    int sy = clamp(ty - PAD + y, 0, hh - 1);
                    int row = sy * hw;
                    for (int x = 0; x < tile; x++) {
                        int p = smallPx[row + clamp(tx - PAD + x, 0, hw - 1)];
                        in[q++] = ((p >> 16) & 0xff) / 255f;
                        in[q++] = ((p >> 8) & 0xff) / 255f;
                        in[q++] = (p & 0xff) / 255f;
                    }
                }
                outBuf = it.run(in);
                tiles++;
                // Sulla GPU, pausa tra un tassello e l'altro: lascia la GPU al mirino (niente scatti nell'anteprima).
                if ("GPU".equals(it.accelerator)) Thread.sleep(TILE_PAUSE_MS);
                // Uscita a risoluzione piena: si copia solo il centro, mescolato con l'originale.
                int coreW = Math.min(core, hw - tx) * S, coreH = Math.min(core, hh - ty) * S;
                // Ultima colonna/riga: copre anche i pixel rimasti per l'arrotondamento di w/S e h/S.
                if (tx + core >= hw) coreW = w - tx * S;
                if (ty + core >= hh) coreH = h - ty * S;
                for (int y = 0; y < coreH; y++) {
                    int fy = ty * S + y;
                    if (fy >= h) break;
                    int oy = Math.min(PAD * S + y, outSide - 1);
                    int frow = fy * w;
                    for (int x = 0; x < coreW; x++) {
                        int fx = tx * S + x;
                        if (fx >= w) break;
                        int o = (oy * outSide + Math.min(PAD * S + x, outSide - 1)) * 3;
                        int p = full[frow + fx];
                        int r = Math.round(((p >> 16) & 0xff) * k + clamp01(outBuf[o]) * 255f * s);
                        int g = Math.round(((p >> 8) & 0xff) * k + clamp01(outBuf[o + 1]) * 255f * s);
                        int b = Math.round((p & 0xff) * k + clamp01(outBuf[o + 2]) * 255f * s);
                        full[frow + fx] = (p & 0xff000000) | (r << 16) | (g << 8) | b;
                    }
                }
            }
        }
        Log.i(TAG, tiles + " tasselli su " + it.accelerator + " in " + (SystemClock.uptimeMillis() - t0) + " ms");
        Bitmap out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        out.setPixels(full, 0, w, 0, 0, w, h);
        return out;
    }

    private static final Set<String> SKIP = new HashSet<>(java.util.Arrays.asList(
            "ThumbnailImageLength", "ThumbnailImageWidth", "JPEGInterchangeFormat", "JPEGInterchangeFormatLength",
            "PixelXDimension", "PixelYDimension", "ImageWidth", "ImageLength"));

    private static void copyExif(byte[] original, File target) {
        try {
            ExifInterface src = new ExifInterface(new java.io.ByteArrayInputStream(original));
            ExifInterface dst = new ExifInterface(target.getAbsolutePath());
            for (Field f : ExifInterface.class.getFields()) {
                if (!Modifier.isStatic(f.getModifiers()) || f.getType() != String.class || !f.getName().startsWith("TAG_")) continue;
                String tag = (String) f.get(null);
                if (tag == null || SKIP.contains(tag)) continue;
                String v = src.getAttribute(tag);
                if (v != null) dst.setAttribute(tag, v);
            }
            dst.setAttribute(ExifInterface.TAG_SOFTWARE, "HDR+ + Euthopiar AI");
            dst.saveAttributes();
        } catch (Throwable t) {
            Log.e(TAG, "copia EXIF non riuscita: " + t);
        }
    }

    private static double digitalZoom(byte[] jpeg) {
        try {
            ExifInterface e = new ExifInterface(new java.io.ByteArrayInputStream(jpeg));
            double z = e.getAttributeDouble(ExifInterface.TAG_DIGITAL_ZOOM_RATIO, 1.0);
            return z > 0 ? z : 1.0;
        } catch (Throwable t) {
            return 1.0;
        }
    }

    private static byte[] readAll(InputStream in) throws java.io.IOException {
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        byte[] buf = new byte[1 << 16];
        int n;
        while ((n = in.read(buf)) > 0) bos.write(buf, 0, n);
        return bos.toByteArray();
    }

    private static int clamp(int v, int lo, int hi) {
        return v < lo ? lo : (v > hi ? hi : v);
    }

    private static float clamp01(float v) {
        return v < 0f ? 0f : (v > 1f ? 1f : v);
    }
}
