// Ported from euthopiar-patches (GPL-3.0): app.euthopiar.extension.pixelcamera.SfOfflineSession.java
package app.morphe.extension.pixelcamera;

import android.os.Binder;
import android.os.IBinder;
import android.os.Parcel;
import android.util.Log;

import java.io.File;
import java.io.FileOutputStream;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

/**
 * Seconda prova del servizio offline Snapdragon: apre una sessione, la configura con un flusso di ingresso e uno
 * di uscita (come le sessioni apsClient_* dell'app OnePlus) e la richiude. Non manda fotogrammi.
 *
 * Da root:
 *   su -c "CLASSPATH=<percorso base.apk> app_process /system/bin app.morphe.extension.pixelcamera.SfOfflineSession \
 *     dir=/data/adb/offline_session camera=2 in=0x20 out=0x23 w=4096 h=3072 modes=0,1,2,3,4,5 proc=com.oplus.camera"
 *
 * Formati (come nei log OnePlus): 0x20 RAW16, 0x25 RAW10, 0x23 YUV_420_888, 0x36 P010, 0x21 JPEG/BLOB.
 * Ogni modalità in "modes" viene provata in una sessione separata; l'esito è nel resoconto e nei log
 * Chi_OfflineAIDLSession del driver.
 */
public final class SfOfflineSession {
    private SfOfflineSession() {}

    private static final String TAG = "EuthopiarOffline";
    private static final String SERVICE_DESC = SfOfflineProbe.DESCRIPTOR;
    private static final String SESSION_DESC = "vendor.qti.hardware.camera.offlinecamera.IOfflineCameraSession";
    private static final String CALLBACK_DESC = "vendor.qti.hardware.camera.offlinecamera.IOfflineCameraCallback";
    private static final String HASH = "d67e971e13a6b0b4af5c00bf84b749b8ddbf498e";
    private static final int VERSION = 3;

    public static void main(String[] args) {
        String dir = "/data/adb/offline_session", proc = "com.oplus.camera", name = "euthopiar_offline";
        int camera = 2, in = 0x20, out = 0x23, w = 4096, h = 3072;
        List<Integer> modes = new ArrayList<>();
        for (String a : args) {
            int eq = a.indexOf('=');
            if (eq < 0) continue;
            String k = a.substring(0, eq), v = a.substring(eq + 1);
            switch (k) {
                case "dir": dir = v; break;
                case "proc": proc = v; break;
                case "name": name = v; break;
                case "camera": camera = num(v); break;
                case "in": in = num(v); break;
                case "out": out = num(v); break;
                case "w": w = num(v); break;
                case "h": h = num(v); break;
                case "modes": for (String m : v.split(",")) modes.add(num(m.trim())); break;
                default: break;
            }
        }
        if (modes.isEmpty()) for (int i = 0; i <= 5; i++) modes.add(i);
        StringBuilder r = new StringBuilder();
        line(r, "camera=" + camera + " in=0x" + Integer.toHexString(in) + " out=0x" + Integer.toHexString(out)
                + " " + w + "x" + h + " proc=" + proc + " modes=" + modes);
        try {
            IBinder svc = service();
            if (svc == null) {
                line(r, "servizio non trovato");
            } else {
                for (int mode : modes) tryMode(r, svc, name + "_m" + mode, proc, camera, mode, in, out, w, h);
            }
        } catch (Throwable t) {
            line(r, "errore: " + t);
        }
        System.out.println(r);
        Log.i(TAG, r.toString());
        try {
            new File(dir).mkdirs();
            String file = "sessione_in" + Integer.toHexString(in) + "_out" + Integer.toHexString(out) + ".txt";
            try (FileOutputStream f = new FileOutputStream(new File(dir, file))) {
                f.write(r.toString().getBytes("UTF-8"));
            }
        } catch (Throwable ignored) {
        }
        // Lascia il tempo ai callback di arrivare prima di uscire.
        try {
            Thread.sleep(1500);
        } catch (InterruptedException ignored) {
        }
        System.exit(0);
    }

    private static void tryMode(StringBuilder r, IBinder svc, String name, String proc, int camera, int mode,
                                int in, int out, int w, int h) {
        Callback cb = new Callback(r, name);
        IBinder session = null;
        try {
            Parcel d = Parcel.obtain(), rep = Parcel.obtain();
            try {
                d.writeInterfaceToken(SERVICE_DESC);
                d.writeString(name);
                d.writeStrongBinder(cb);
                boolean ok = svc.transact(4, d, rep, 0);
                int st = rep.readInt();
                session = st == 0 ? rep.readStrongBinder() : null;
                line(r, "[" + name + "] apertura: transact=" + ok + " stato=" + st + " sessione=" + (session != null));
            } finally {
                d.recycle();
                rep.recycle();
            }
            if (session == null) return;

            Parcel d2 = Parcel.obtain(), rep2 = Parcel.obtain();
            try {
                d2.writeInterfaceToken(SESSION_DESC);
                // configureOfflineSession(OfflineSessionConfigureInfo): un solo argomento, la modalità è dentro.
                d2.writeInt(1); // parcelable non nullo
                writeConfigureInfo(d2, proc, camera, mode, in, out, w, h);
                boolean ok = session.transact(1, d2, rep2, 0);
                int st = rep2.readInt();
                String extra = "";
                if (st != 0 && rep2.dataAvail() >= 4) extra = " dettaglio=" + rep2.readInt();
                line(r, "[" + name + "] configurazione modo " + mode + ": transact=" + ok + " stato=" + st + extra
                        + " (byte inviati " + d2.dataSize() + ")");
            } finally {
                d2.recycle();
                rep2.recycle();
            }
        } catch (Throwable t) {
            // Errori di trasporto del binder: IllegalArgumentException = BAD_TYPE, NullPointerException =
            // UNEXPECTED_NULL (dati non letti dal driver come previsto).
            line(r, "[" + name + "] errore: " + t + " " + android.util.Log.getStackTraceString(t).split("\n", 3)[0]);
            Log.e(TAG, name, t);
        } finally {
            if (session != null) {
                Parcel d3 = Parcel.obtain(), rep3 = Parcel.obtain();
                try {
                    d3.writeInterfaceToken(SESSION_DESC);
                    session.transact(3, d3, rep3, 0);
                    line(r, "[" + name + "] chiusura: stato=" + rep3.readInt());
                } catch (Throwable t) {
                    line(r, "[" + name + "] chiusura non riuscita: " + t);
                } finally {
                    d3.recycle();
                    rep3.recycle();
                }
            }
        }
    }

    /**
     * OfflineSessionConfigureInfo: { String procName, Stream[] streams, int mode, CameraMetadata configureSetting,
     * int cameraId } (ordine ricavato da writeToParcel; i nomi da toString in libAlgoProcess).
     */
    private static void writeConfigureInfo(Parcel p, String proc, int camera, int mode, int in, int out, int w, int h) {
        int start = beginParcelable(p);
        p.writeString(proc);
        p.writeInt(2); // due flussi
        p.writeInt(1);
        writeStream(p, 0, 1 /* INPUT */, w, h, in, String.valueOf(camera));
        p.writeInt(1);
        writeStream(p, 1, 0 /* OUTPUT */, w, h, out, String.valueOf(camera));
        p.writeInt(mode);
        p.writeInt(1); // CameraMetadata non nullo
        writeEmptyMetadata(p);
        p.writeInt(camera);
        endParcelable(p, start);
    }

    /** android.hardware.camera.device.Stream (V3). */
    private static void writeStream(Parcel p, int id, int type, int w, int h, int format, String physicalId) {
        int start = beginParcelable(p);
        p.writeInt(id);
        p.writeInt(type);
        p.writeInt(w);
        p.writeInt(h);
        p.writeInt(format);
        p.writeLong(0x20000L | 0x3L | 0x30L); // usage: CAMERA_OUTPUT/INPUT + CPU read/write
        p.writeInt(0); // dataSpace UNKNOWN
        p.writeInt(0); // rotation 0
        p.writeString(physicalId);
        p.writeInt(0); // bufferSize
        p.writeInt(-1); // groupId
        p.writeIntArray(new int[] {0}); // sensorPixelModesUsed: DEFAULT
        p.writeLong(1L); // dynamicRangeProfile STANDARD
        p.writeLong(0L); // useCase DEFAULT
        p.writeInt(-1); // colorSpace UNSPECIFIED
        endParcelable(p, start);
    }

    /** CameraMetadata { byte[] metadata } con un camera_metadata_t vuoto valido. */
    private static void writeEmptyMetadata(Parcel p) {
        int start = beginParcelable(p);
        byte[] blob = new byte[48];
        java.nio.ByteBuffer b = java.nio.ByteBuffer.wrap(blob).order(java.nio.ByteOrder.LITTLE_ENDIAN);
        b.putInt(48);   // size
        b.putInt(1);    // version
        b.putInt(0);    // flags
        b.putInt(0);    // entry_count
        b.putInt(0);    // entry_capacity
        b.putInt(48);   // entries_start
        b.putInt(0);    // data_count
        b.putInt(0);    // data_capacity
        b.putInt(48);   // data_start
        b.putInt(0);    // padding
        b.putLong(-1L); // vendor_id
        p.writeByteArray(blob);
        endParcelable(p, start);
    }

    private static int beginParcelable(Parcel p) {
        int start = p.dataPosition();
        p.writeInt(0);
        return start;
    }

    private static void endParcelable(Parcel p, int start) {
        int end = p.dataPosition();
        p.setDataPosition(start);
        p.writeInt(end - start);
        p.setDataPosition(end);
    }

    static IBinder service() throws Exception {
        Class<?> sm = Class.forName("android.os.ServiceManager");
        Method get = sm.getMethod("checkService", String.class);
        return (IBinder) get.invoke(null, SfOfflineProbe.SERVICE);
    }

    /** IOfflineCameraCallback: registra le chiamate del servizio. Marcato VINTF, come richiede un servizio vendor. */
    static final class Callback extends Binder {
        private final StringBuilder r;
        private final String name;

        Callback(StringBuilder r, String name) {
            super(CALLBACK_DESC);
            this.r = r;
            this.name = name;
            try {
                Method m = Binder.class.getMethod("markVintfStability");
                m.invoke(this);
            } catch (Throwable t) {
                Log.w(TAG, "markVintfStability non disponibile: " + t);
            }
        }

        @Override
        protected boolean onTransact(int code, Parcel data, Parcel reply, int flags) throws android.os.RemoteException {
            // Transazioni di sistema (descrittore, ping, dump...): le gestisce Binder. Il servizio chiede il
            // descrittore (INTERFACE_TRANSACTION) per riconoscere il callback.
            if (code > 0xffffff || code == INTERFACE_TRANSACTION) {
                return super.onTransact(code, data, reply, flags);
            }
            if (code == 0xffffff) {
                reply.writeInt(0);
                reply.writeInt(VERSION);
                return true;
            }
            if (code == 0xfffffe) {
                reply.writeInt(0);
                reply.writeString(HASH);
                return true;
            }
            synchronized (r) {
                line(r, "[" + name + "] callback dal servizio: codice " + code + " byte " + data.dataSize());
            }
            if (reply != null) {
                reply.writeInt(0);
                if (code == 3) { // requestStreamBuffers -> int stato, array vuoto
                    reply.writeInt(1);
                    reply.writeInt(0);
                }
            }
            return true;
        }
    }

    private static int num(String v) {
        return v.startsWith("0x") ? Integer.parseInt(v.substring(2), 16) : Integer.parseInt(v);
    }

    private static void line(StringBuilder out, String s) {
        out.append(s).append('\n');
    }
}
