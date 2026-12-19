package app.euthopiar.extension.pixelcamera;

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
 * Per ora solo foto della camera principale a piena risoluzione (4096x3072).
 */
public final class SfIsp {
    private SfIsp() {}

    private static final String TAG = "EuthopiarISP";
    private static final String DIR = "/data/adb/euthopiar_isp";
    private static final int W = 4096, H = 3072;
    private static final long DNG_WAIT_MS = 10_000;

    private static volatile TotalCaptureResult last;
    private static final Map<Class<?>, Field> RESULT_FIELD = new HashMap<>();
    private static boolean installed;
    private static Map<Integer, Integer> vendorTypes;

    public static boolean enabled() {
        return SfSettings.bool(SfSettings.ISP_ENABLED, false);
    }

    /** Dai risultati che HDR+ usa per lo scatto (hook in LogicalCamera): si tiene l'ultimo TotalCaptureResult. */
    static void remember(Object result) {
        if (result == null || !enabled()) return;
        try {
            if (result instanceof TotalCaptureResult) {
                last = (TotalCaptureResult) result;
                return;
            }
            Field f;
            synchronized (RESULT_FIELD) {
                f = RESULT_FIELD.get(result.getClass());
                if (f == null && !RESULT_FIELD.containsKey(result.getClass())) {
                    for (Class<?> c = result.getClass(); c != null && f == null; c = c.getSuperclass()) {
                        for (Field x : c.getDeclaredFields()) {
                            if (CaptureResult.class.isAssignableFrom(x.getType())) {
                                x.setAccessible(true);
                                f = x;
                                break;
                            }
                        }
                    }
                    RESULT_FIELD.put(result.getClass(), f);
                }
            }
            if (f != null) {
                Object r = f.get(result);
                if (r instanceof TotalCaptureResult) last = (TotalCaptureResult) r;
            }
        } catch (Throwable t) {
            Log.w(TAG, "risultato non letto: " + t);
        }
    }

    /** Prima dello scatto: HDR+ salva anche il RAW fuso, non compresso. */
    static void prepareShot(Object shotParams) {
        if (shotParams == null || !enabled()) return;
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
            TotalCaptureResult result = last;
            if (result == null) {
                Log.w(TAG, "nessun risultato di scatto disponibile");
                return null;
            }
            String name = displayName(cr, jpegUri);
            if (name == null) return null;
            String base = name.contains(".") ? name.substring(0, name.indexOf('.')) : name;
            dng = waitForDng(cr, ctx.getPackageName(), base);
            if (dng == null) {
                Log.w(TAG, "DNG di " + base + " non trovato");
                return null;
            }
            byte[] dngBytes;
            try (InputStream in = cr.openInputStream(dng)) {
                dngBytes = readAll(in);
            }
            byte[] raw = Dng.toRaw10(dngBytes, W, H);
            if (raw == null) return null;
            byte[] meta = dumpResult(ctx, result);
            install(ctx);
            suWrite(DIR + "/in.raw16", raw);
            suWrite(DIR + "/result_meta.bin", meta);
            String cmd = "LD_LIBRARY_PATH=/system/lib64 " + DIR + "/offline_isp mode=0 camera=2 w=" + W + " h=" + H
                    + " in=" + DIR + "/in.raw16 resultmeta=" + DIR + "/result_meta.bin vtypes=" + DIR + "/vendor_tags.txt"
                    + " meta=1 settings=4 reqframe=-1 keys=1 intent=2 scene=0 nr=1 bpsmode=37 " + OPLUS_TAGS
                    + " cfgtags=1 addzero=0x80600002:24808 bpsgain=1.0 waitms=1500 out=" + DIR + " outfile=" + DIR + "/out.nv";
            String log = su(cmd, null, 20);
            Log.i(TAG, "offline_isp:\n" + log);
            byte[] nv12 = suRead(DIR + "/out.nv");
            if (nv12 == null || nv12.length < W * H * 3 / 2 || !hasContent(nv12)) {
                Log.w(TAG, "uscita ISP vuota");
                return null;
            }
            Bitmap bmp = toBitmap(nv12, W, H);
            if ((origW > origH) != (W > H)) {
                Matrix m = new Matrix();
                m.postRotate(90);
                Bitmap r = Bitmap.createBitmap(bmp, 0, 0, bmp.getWidth(), bmp.getHeight(), m, true);
                bmp.recycle();
                bmp = r;
            }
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
    private static byte[] dumpResult(Context ctx, TotalCaptureResult r) throws Exception {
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

    private static boolean hasContent(byte[] nv12) {
        int nonzero = 0;
        for (int i = 0; i < W * H; i += 4096) if (nv12[i] != 0) nonzero++;
        return nonzero > (W * H / 4096) / 4;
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

        static byte[] toRaw10(byte[] d, int w, int h) {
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
                if (width[0] != w || height[0] != h) return fail("dimensione RAW " + width[0] + "x" + height[0] + " (servono " + w + "x" + h + ")");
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
                Log.i(TAG, "DNG: nero " + black + ", bianco " + white);
                return out;
            }
            return fail("nessuna immagine CFA nel DNG");
        }

        private static byte[] fail(String why) {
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
