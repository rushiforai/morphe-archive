// Ported from euthopiar-patches (GPL-3.0): app.euthopiar.extension.pixelcamera.SfOfflineProbe.java
package app.morphe.extension.pixelcamera;

import android.os.IBinder;
import android.os.Parcel;
import android.util.Log;

import java.io.File;
import java.io.FileOutputStream;
import java.lang.reflect.Method;
import java.util.Arrays;

/**
 * Prima prova del servizio offline dello Snapdragon (vendor.qti.hardware.camera.offlinecamera), quello che l'app
 * OnePlus usa per far elaborare i fotogrammi al chip d'immagine (sessioni R2R, Y2Y, Y2J, QuickJpeg).
 *
 * Interfaccia ricostruita da vendor.qti.hardware.camera.offlinecamera-V3-ndk.so (codici di transazione):
 *   IOfflineCameraService: 1 getSupportedOpModes() -> int[]
 *                          2 registerClient(int, IOfflineCameraCallback)
 *                          3 unRegisterClient(int)
 *                          4 openOfflineSeesion(String, IOfflineCameraCallback) -> IOfflineCameraSession
 *                          5 GetOfflineStaticCaps() -> int, CameraMetadata
 *   IOfflineCameraSession: 1 configureOfflineSession(OfflineSessionConfigureInfo), 3 close, 4 flush(OfflineFlushInfo), 5 dump
 *                          2 processOfflineRequest(OfflineRequestInfo[]) -> int
 *   IOfflineCameraCallback: 1 notify(...[]), 2 processCaptureResult(OfflineCaptureResult[]),
 *                           3 requestStreamBuffers(OfflineBufferRequest[], int), 4 returnStreamBuffers(...[])
 *
 * Qui si chiamano solo le funzioni che leggono (1 e 5), senza aprire sessioni.
 *
 * Da root, fuori dall'app (niente limiti SELinux dell'app):
 *   su -c "CLASSPATH=$(pm path com.google.android.GoogleCameraEng | head -1 | cut -d: -f2) app_process /system/bin \
 *     app.morphe.extension.pixelcamera.SfOfflineProbe /sdcard/Download/offline_probe"
 * Dall'app (per vedere se SELinux lo permette): SfSettingsActivity con --ez offline_probe true.
 */
public final class SfOfflineProbe {
    private SfOfflineProbe() {}

    static final String SERVICE = "vendor.qti.hardware.camera.offlinecamera.IOfflineCameraService/default";
    static final String DESCRIPTOR = "vendor.qti.hardware.camera.offlinecamera.IOfflineCameraService";
    private static final String TAG = "EuthopiarOffline";

    public static void main(String[] args) {
        String dir = args.length > 0 ? args[0] : "/sdcard/Download/offline_probe";
        System.out.println(run(dir));
    }

    /** Esegue la prova e restituisce un resoconto leggibile; salva i dati grezzi nella cartella indicata. */
    public static String run(String dir) {
        StringBuilder out = new StringBuilder();
        try {
            new File(dir).mkdirs();
            Class<?> sm = Class.forName("android.os.ServiceManager");
            Method get = sm.getMethod("checkService", String.class);
            IBinder b = (IBinder) get.invoke(null, SERVICE);
            if (b == null) {
                Method wait = null;
                try {
                    wait = sm.getMethod("waitForDeclaredService", String.class);
                } catch (Throwable ignored) {
                }
                if (wait != null) b = (IBinder) wait.invoke(null, SERVICE);
            }
            line(out, "servizio: " + (b == null ? "NON TROVATO (SELinux o non registrato)" : "trovato"));
            if (b == null) return out.toString();
            final IBinder svc = b;
            line(out, "descrittore: " + safe(() -> svc.getInterfaceDescriptor()));
            line(out, "versione interfaccia: " + safe(() -> String.valueOf(readInt(svc, 0xffffff))));
            line(out, "hash interfaccia: " + safe(() -> readString(svc, 0xfffffe)));

            // 1: getSupportedOpModes -> int[]
            Parcel data = Parcel.obtain(), reply = Parcel.obtain();
            try {
                data.writeInterfaceToken(DESCRIPTOR);
                boolean ok = b.transact(1, data, reply, 0);
                int status = reply.readInt();
                int[] modes = status == 0 ? reply.createIntArray() : null;
                line(out, "getSupportedOpModes: transact=" + ok + " stato=" + status + " modi=" + Arrays.toString(modes)
                        + (modes == null ? "" : " " + hexList(modes)));
                save(dir, "opmodes_reply.bin", reply);
            } finally {
                data.recycle();
                reply.recycle();
            }

            // 5: GetOfflineStaticCaps -> int ret, CameraMetadata { byte[] metadata }
            data = Parcel.obtain();
            reply = Parcel.obtain();
            try {
                data.writeInterfaceToken(DESCRIPTOR);
                boolean ok = b.transact(5, data, reply, 0);
                save(dir, "caps_reply.bin", reply);
                reply.setDataPosition(0);
                int status = reply.readInt();
                line(out, "GetOfflineStaticCaps: transact=" + ok + " stato=" + status + " byte risposta=" + reply.dataSize());
                if (status == 0) {
                    int ret = reply.readInt();
                    int size = reply.readInt();
                    byte[] blob = reply.createByteArray();
                    line(out, "  ritorno=" + ret + " parcelable=" + size + " metadati=" + (blob == null ? "null" : blob.length + " byte"));
                    if (blob != null) {
                        try (FileOutputStream f = new FileOutputStream(new File(dir, "caps_metadata.bin"))) {
                            f.write(blob);
                        }
                    }
                }
            } finally {
                data.recycle();
                reply.recycle();
            }
        } catch (Throwable t) {
            line(out, "errore: " + t);
        }
        Log.i(TAG, out.toString());
        try (FileOutputStream f = new FileOutputStream(new File(dir, "resoconto.txt"))) {
            f.write(out.toString().getBytes("UTF-8"));
        } catch (Throwable ignored) {
        }
        return out.toString();
    }

    private interface Call {
        String get() throws Exception;
    }

    private static String safe(Call c) {
        try {
            return c.get();
        } catch (Throwable t) {
            return "errore " + t;
        }
    }

    private static int readInt(IBinder b, int code) throws Exception {
        Parcel d = Parcel.obtain(), r = Parcel.obtain();
        try {
            d.writeInterfaceToken(DESCRIPTOR);
            b.transact(code, d, r, 0);
            int st = r.readInt();
            if (st != 0) throw new IllegalStateException("stato " + st);
            return r.readInt();
        } finally {
            d.recycle();
            r.recycle();
        }
    }

    private static String readString(IBinder b, int code) throws Exception {
        Parcel d = Parcel.obtain(), r = Parcel.obtain();
        try {
            d.writeInterfaceToken(DESCRIPTOR);
            b.transact(code, d, r, 0);
            int st = r.readInt();
            if (st != 0) throw new IllegalStateException("stato " + st);
            return r.readString();
        } finally {
            d.recycle();
            r.recycle();
        }
    }

    private static void save(String dir, String name, Parcel p) {
        try (FileOutputStream f = new FileOutputStream(new File(dir, name))) {
            f.write(p.marshall());
        } catch (Throwable ignored) {
        }
    }

    private static String hexList(int[] v) {
        StringBuilder s = new StringBuilder("(");
        for (int i = 0; i < v.length; i++) s.append(i == 0 ? "" : ", ").append("0x").append(Integer.toHexString(v[i]));
        return s.append(")").toString();
    }

    private static void line(StringBuilder out, String s) {
        out.append(s).append('\n');
    }
}
