package fr.josselinonduty.snapchat.tools;

import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ImageFormat;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Typeface;
import android.hardware.camera2.CameraCaptureSession;
import android.hardware.camera2.CameraCharacteristics;
import android.hardware.camera2.CameraDevice;
import android.hardware.camera2.CameraManager;
import android.hardware.camera2.CaptureRequest;
import android.hardware.camera2.params.StreamConfigurationMap;
import android.media.Image;
import android.media.ImageReader;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.os.PowerManager;
import android.os.SystemClock;
import android.util.Log;
import android.util.Size;
import android.view.Surface;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.lang.reflect.Method;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import fr.josselinonduty.snapchat.Prefs;

/**
 * Headless photo Snap engine (experimental). Uses a camera-type foreground service + Camera2 to
 * capture from Snapchat's front camera entirely in the background (no Activity, no UI), renders the
 * STREAK watermark onto the frame, and prepares the media package. Native SNAP upload/send is
 * probed here (media package manager + callsite hooks); until that pipeline is wired the run
 * reports the saved headless capture path instead of pretending the Snap was sent.
 */
public final class HeadlessSnapRunner {
    private static final String TAG = "SnapTweaksHeadless";
    private static volatile boolean running = false;
    private static volatile AutoSnapRunner.Callback pendingCallback;
    private static final PowerManager.WakeLock[] wakeRef = new PowerManager.WakeLock[1];

    // Captured through Hooks (SnapTweaksPatches): media package manager (n1a0) and a valid ak4
    // callsite context + its ek4 constant.
    private static volatile Object mediaPackageManager;
    private static volatile Object callSite;
    private static volatile Object callSiteContext;
    private static volatile Object mediaResolver;
    private static volatile long lastCaptureMs;
    private static volatile int lastRotation;
    private static volatile boolean lensHooksSeen;

    private HeadlessSnapRunner() {}

    public static boolean isRunning() {
        return running;
    }

    /** True once Snapchat's native session, media package manager, callsite and resolver are captured. */
    public static boolean isMediaReady() {
        return NativeSender.isReady() && mediaPackageManager != null && callSite != null && mediaResolver != null;
    }

    public static void captureMediaPackageManager(Object mgr) {
        if (mgr == null || mediaPackageManager != null) return;
        String cn = mgr.getClass().getName();
        if (cn.equals("n1a0") || cn.equals("oaa0")) {
            mediaPackageManager = mgr;
            Log.i(TAG, "media package manager captured (" + cn + ")");
        }
    }

    public static void captureMediaResolver(Object resolver) {
        if (resolver == null || mediaResolver != null) return;
        String cn = resolver.getClass().getName();
        if (cn.equals("yba0") || cn.equals("vla0")) {
            mediaResolver = resolver;
            Log.i(TAG, "media resolver captured (" + cn + ")");
        }
    }

    public static void captureCallSite(Object site, Object ek4) {
        if (site == null || callSite != null) return;
        try {
            String scn = site.getClass().getName();
            if ("c35".equals(scn)) {
                // 14.37.0.56 callsite context (equivalent of 14.33 ak4); no separate ek4 needed.
                callSite = site;
                callSiteContext = site;
                Log.i(TAG, "callsite captured (14.37) site=" + scn);
                return;
            }
            if (ek4 == null) return;
            boolean isEk4 = false;
            for (Class<?> c = ek4.getClass(); c != null; c = c.getSuperclass()) {
                if ("ek4".equals(c.getName())) {
                    isEk4 = true;
                    break;
                }
            }
            if (!isEk4) return;
            callSite = site;
            callSiteContext = ek4;
            Log.i(TAG, "callsite captured site=" + scn + " ek4=" + ek4.getClass().getName());
        } catch (Throwable ignored) {
        }
    }

    public static void logUploadMedia(Object content, Object destinations, Object callback) {
        try {
            StringBuilder sb = new StringBuilder("g051.uploadMedia content=");
            if (content != null) {
                Object type = content.getClass().getMethod("getContentType").invoke(content);
                Object refs = content.getClass().getMethod("getLocalMediaReferences").invoke(content);
                sb.append("type=").append(type).append(" refs=").append(refs == null ? 0 : ((List<?>) refs).size());
            } else {
                sb.append("null");
            }
            sb.append(" destinations=").append(destinations == null ? "null" : destinations.toString());
            String s = sb.toString();
            Log.i(TAG, s.length() > 600 ? s.substring(0, 600) : s);
        } catch (Throwable t) {
            Log.w(TAG, "logUploadMedia failed: " + t);
        }
    }

    public static void logUploadError(Object throwable, Object status) {
        try {
            String msg = throwable == null ? "null" : String.valueOf(throwable);
            Log.w(TAG, "g051 upload error status=" + status + " throwable=" + msg);
            if (throwable instanceof Throwable) {
                Throwable c = (Throwable) throwable;
                StackTraceElement[] st = c.getStackTrace();
                if (st != null) {
                    StringBuilder sb = new StringBuilder();
                    for (int i = 0; i < st.length && i < 6; i++) sb.append("\n  at ").append(st[i]);
                    Log.w(TAG, "upload error trace:" + sb);
                }
                if (c.getCause() != null) Log.w(TAG, "upload error cause=" + c.getCause());
            }
        } catch (Throwable ignored) {
        }
    }

    public static void logUploadAbort(Object content, Object status) {
        try {
            Log.w(TAG, "g051 upload abort status=" + status + " content=" + content);
        } catch (Throwable ignored) {
        }
    }

    /** Logs a real outgoing SNAP LocalMessageContent and saves its bytes for template analysis. */
    public static void onOutgoingContent(Object content) {
        if (content == null) return;
        try {
            Class<?> c = content.getClass();
            Method getType = c.getMethod("getContentType");
            Object type = getType.invoke(content);
            if (type == null || !type.toString().equals("SNAP")) return;
            Method getContent = c.getMethod("getContent");
            Method getRefs = c.getMethod("getLocalMediaReferences");
            byte[] bytes = (byte[]) getContent.invoke(content);
            List<?> refs = (List<?>) getRefs.invoke(content);
            Log.i(TAG, "outgoing SNAP content bytes=" + (bytes == null ? 0 : bytes.length) + " refs=" + (refs == null ? 0 : refs.size()));
            for (Object ref : refs == null ? Collections.emptyList() : refs) {
                try {
                    Object id = ref.getClass().getMethod("getId").invoke(ref);
                    Log.i(TAG, "outgoing SNAP localMediaRef id=" + bytesToHex((byte[]) id));
                } catch (Throwable t) {
                    Log.w(TAG, "ref dump failed: " + t);
                }
            }
            if (bytes != null) {
                try {
                    File dir = new File(HeadlessPaths.externalDirBase(), "snaptweaks");
                    if (dir.exists() || dir.mkdirs()) {
                        File f = new File(dir, "snap_template_" + System.currentTimeMillis() + ".bin");
                        try (FileOutputStream os = new FileOutputStream(f)) {
                            os.write(bytes);
                        }
                        Log.i(TAG, "outgoing SNAP content saved: " + f.getAbsolutePath());
                    }
                } catch (Throwable t) {
                    Log.w(TAG, "template save failed: " + t);
                }
            }
        } catch (Throwable t) {
            Log.w(TAG, "onOutgoingContent failed: " + t);
        }
    }

    private static final class HeadlessPaths {
        static File externalDirBase() {
            Context app = fr.josselinonduty.snapchat.ModOverlay.getAppContext();
            if (app != null) {
                File ext = app.getExternalFilesDir(null);
                if (ext != null) return ext;
                return app.getFilesDir();
            }
            return new File("/sdcard/Android/data/com.snapchat.android/files");
        }
    }

    public static void run(Context context, AutoSnapRunner.Callback callback) {
        if (context == null) return;
        final Context app = context.getApplicationContext();
        Prefs.init(app);
        if (running) {
            if (callback != null) callback.onFinished(false, "Headless camera is already running");
            return;
        }
        running = true;
        pendingCallback = callback;
        try {
            PowerManager pm = (PowerManager) app.getSystemService(Context.POWER_SERVICE);
            if (pm != null) {
                PowerManager.WakeLock lock = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "SnapTweaks:HeadlessSnap");
                lock.setReferenceCounted(false);
                lock.acquire(5L * 60L * 1000L);
                wakeRef[0] = lock;
            }
        } catch (Throwable ignored) {
        }
        try {
            if (HeadlessSnapService.isWarm()) {
                Log.i(TAG, "using warmed camera foreground service");
                HeadlessSnapService.triggerWarmRun();
            } else {
                Intent svc = new Intent(app, HeadlessSnapService.class);
                svc.setAction(HeadlessSnapService.ACTION_RUN);
                app.startForegroundService(svc);
                Log.i(TAG, "foreground camera service requested");
            }
        } catch (Throwable t) {
            running = false;
            pendingCallback = null;
            releaseWake();
            String msg = "Error: could not start camera foreground service — open Snapchat once with Headless engine selected so it can prewarm ("
                    + t.getClass().getSimpleName() + ")";
            Log.w(TAG, msg + ": " + t);
            finishCallback(false, msg);
        }
    }

    /** Keeps the camera-type FGS warm while the headless engine is selected (call from foreground). */
    public static void syncWarmService(Context context) {
        if (context == null) return;
        try {
            if ("headless".equals(PhotoSnapRunner.engine())) ensureWarmService(context);
            else stopWarmService(context);
        } catch (Throwable ignored) {
        }
    }

    public static void ensureWarmService(Context context) {
        try {
            Context app = context.getApplicationContext();
            Prefs.init(app);
            if (HeadlessSnapService.isWarm()) return;
            Intent svc = new Intent(app, HeadlessSnapService.class);
            svc.setAction(HeadlessSnapService.ACTION_KEEPALIVE);
            app.startForegroundService(svc);
            Log.i(TAG, "camera service prewarm requested");
        } catch (Throwable t) {
            Log.w(TAG, "prewarm failed: " + t);
        }
    }

    public static void stopWarmService(Context context) {
        try {
            if (HeadlessSnapService.isWarm()) {
                Context app = context.getApplicationContext();
                app.stopService(new Intent(app, HeadlessSnapService.class));
                Log.i(TAG, "camera service stopped");
            }
        } catch (Throwable ignored) {
        }
    }

    /** Called by the service after execute(); completes the run exactly once. */
    public static void onServiceFinished(boolean ok, String status) {
        if (!running) return;
        running = false;
        releaseWake();
        record(status);
        Log.i(TAG, "run finished: " + status);
        finishCallback(ok, status);
    }

    private static void finishCallback(boolean ok, String status) {
        AutoSnapRunner.Callback cb = pendingCallback;
        pendingCallback = null;
        if (cb != null) {
            try {
                cb.onFinished(ok, status);
            } catch (Throwable ignored) {
            }
        }
    }

    private static void releaseWake() {
        try {
            PowerManager.WakeLock lock = wakeRef[0];
            wakeRef[0] = null;
            if (lock != null && lock.isHeld()) lock.release();
        } catch (Throwable ignored) {
        }
    }

    private static void record(String status) {
        try {
            Prefs.setString(Prefs.AUTO_LAST_STATUS, status);
            Prefs.setString(Prefs.AUTO_LAST_TIME, String.valueOf(System.currentTimeMillis()));
            Prefs.setString(Prefs.AUTO_LAST_RUN_DAY, new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date()));
        } catch (Throwable ignored) {
        }
    }

    // ---------------------------------------------------------------------------------------------
    // Executed on the foreground-service worker thread.
    // ---------------------------------------------------------------------------------------------

    public static String execute(Context app) {
        Prefs.init(app);
        String[] recipients = AutoSnapRunner.parseRecipients(Prefs.getString(Prefs.AUTO_RECIPIENTS, ""));
        int repeat = AutoSnapRunner.getRepeatCount();
        Log.i(TAG, "execute: recipients=" + recipients.length + " repeat=" + repeat
                + " mediaManager=" + (mediaPackageManager != null) + " callsite=" + (callSite != null));
        if (recipients.length == 0) return "Error: add at least one recipient (a chat name from your chat list)";
        int sent = 0;
        int total = recipients.length * repeat;
        StringBuilder errors = new StringBuilder();
        String savedPath = null;
        File outDir = new File(HeadlessPaths.externalDirBase(), "snaptweaks_headless");
        if (!outDir.exists()) outDir.mkdirs();
        for (int r = 0; r < repeat; r++) {
            for (int i = 0; i < recipients.length; i++) {
                String name = recipients[i];
                try {
                    // Keep the real camera frame only in private cache and delete it immediately:
                    // the delivered Snap is a black frame + STREAK watermark, never the camera scene.
                    File raw = new File(app.getCacheDir(), "headless_raw_" + System.currentTimeMillis() + ".jpg");
                    captureJpeg(app, raw);
                    File finalJpg = new File(outDir, "snap_" + System.currentTimeMillis() + ".jpg");
                    applyStreakOverlay(raw, finalJpg);
                    try {
                        //noinspection ResultOfMethodCallIgnored
                        raw.delete();
                    } catch (Throwable ignored) {
                    }
                    savedPath = finalJpg.getAbsolutePath();
                    Log.i(TAG, "headless capture saved: " + savedPath + " bytes=" + finalJpg.length());
                    if (r == 0 && i == 0) probeLensFiles(app);
                    BitmapFactory.Options bounds = new BitmapFactory.Options();
                    bounds.inJustDecodeBounds = true;
                    BitmapFactory.decodeFile(finalJpg.getAbsolutePath(), bounds);
                    int fw = bounds.outWidth > 0 ? bounds.outWidth : 1440;
                    int fh = bounds.outHeight > 0 ? bounds.outHeight : 1920;
                    Object pkg = createMediaPackage(app, finalJpg, fw, fh);
                    if (pkg != null) sleepQuietly(1500L); // let the async media_package DB write land
                    String sessionId = null;
                    if (pkg != null) {
                        try {
                            Object sid = pkg.getClass().getMethod("n").invoke(pkg);
                            sessionId = sid == null ? null : String.valueOf(sid);
                            Object mid = pkg.getClass().getMethod("k").invoke(pkg);
                            Object cid = pkg.getClass().getMethod("d").invoke(pkg);
                            Log.i(TAG, "media package ready session=" + sessionId + " contentId=" + cid + " mediaId=" + mid);
                        } catch (Throwable t) {
                            Log.w(TAG, "package id dump failed: " + t);
                        }
                        probeSession(sessionId);
                    }
                    String err = sendNativeSnap(app, name, finalJpg, sessionId, fw, fh);
                    if (err.isEmpty()) sent++;
                    else errors.append(name).append(": ").append(err).append("; ");
                } catch (Throwable t) {
                    String msg = t.getClass().getSimpleName() + " " + (t.getMessage() == null ? "" : t.getMessage());
                    Log.w(TAG, "headless capture failed: " + t);
                    errors.append(name).append(": ").append(msg).append("; ");
                }
            }
        }
        if (sent > 0) {
            String status = "Done: headless camera sent " + sent + "/" + total + " photo Snap(s)"
                    + (errors.length() > 0 ? " · failed: " + errors : "");
            if (savedPath != null) status += " · last capture: " + savedPath;
            return status;
        }
        return "Error: headless camera captured " + (savedPath == null ? "nothing" : savedPath) + " but did not send — " + errors;
    }

    // ---------------------------------------------------------------------------------------------
    // Camera2 capture (front camera, JPEG, in-process, no Activity).
    // ---------------------------------------------------------------------------------------------

    private static void captureJpeg(Context app, File outFile) throws Exception {
        CameraManager manager = (CameraManager) app.getSystemService(Context.CAMERA_SERVICE);
        if (manager == null) throw new IllegalStateException("no CameraManager");
        String cameraId = null;
        CameraCharacteristics chars = null;
        boolean front = false;
        for (String id : manager.getCameraIdList()) {
            CameraCharacteristics c = manager.getCameraCharacteristics(id);
            Integer facing = c.get(CameraCharacteristics.LENS_FACING);
            if (facing != null && facing == CameraCharacteristics.LENS_FACING_FRONT) {
                cameraId = id;
                chars = c;
                front = true;
                break;
            }
            if (cameraId == null) {
                cameraId = id;
                chars = c;
            }
        }
        if (cameraId == null || chars == null) throw new IllegalStateException("no camera available");
        Integer orient = chars.get(CameraCharacteristics.SENSOR_ORIENTATION);
        final int rotation = orient == null ? 270 : orient;
        StreamConfigurationMap map = chars.get(CameraCharacteristics.SCALER_STREAM_CONFIGURATION_MAP);
        Size chosen = null;
        if (map != null) {
            Size[] sizes = map.getOutputSizes(ImageFormat.JPEG);
            long best = -1;
            if (sizes != null) {
                for (Size s : sizes) {
                    if (Math.max(s.getWidth(), s.getHeight()) > 1920) continue;
                    long area = (long) s.getWidth() * s.getHeight();
                    if (area > best) {
                        best = area;
                        chosen = s;
                    }
                }
                if (chosen == null && sizes.length > 0) chosen = sizes[0];
            }
        }
        if (chosen == null) throw new IllegalStateException("no JPEG output size");
        final int w = chosen.getWidth();
        final int h = chosen.getHeight();
        final boolean isFront = front;
        HandlerThread ht = new HandlerThread("SnapTweaksHeadlessCam");
        ht.start();
        final Handler handler = new Handler(ht.getLooper());
        final ImageReader reader = ImageReader.newInstance(w, h, ImageFormat.JPEG, 2);
        final CountDownLatch latch = new CountDownLatch(1);
        final byte[][] jpeg = new byte[1][];
        final CameraDevice[] deviceRef = new CameraDevice[1];
        final CameraCaptureSession[] sessionRef = new CameraCaptureSession[1];
        reader.setOnImageAvailableListener(r -> {
            Image img = null;
            try {
                img = r.acquireLatestImage();
                if (img != null) {
                    ByteBuffer buf = img.getPlanes()[0].getBuffer();
                    byte[] bytes = new byte[buf.remaining()];
                    buf.get(bytes);
                    jpeg[0] = bytes;
                }
            } catch (Throwable t) {
                Log.w(TAG, "image callback error: " + t);
            } finally {
                if (img != null) {
                    try {
                        img.close();
                    } catch (Throwable ignored) {
                    }
                }
                latch.countDown();
            }
        }, handler);
        CameraDevice.StateCallback deviceCb = new CameraDevice.StateCallback() {
            @Override
            public void onOpened(CameraDevice camera) {
                deviceRef[0] = camera;
                try {
                    camera.createCaptureSession(Collections.singletonList(reader.getSurface()),
                            new CameraCaptureSession.StateCallback() {
                                @Override
                                public void onConfigured(CameraCaptureSession session) {
                                    sessionRef[0] = session;
                                    try {
                                        CaptureRequest.Builder b = camera.createCaptureRequest(CameraDevice.TEMPLATE_STILL_CAPTURE);
                                        b.addTarget(reader.getSurface());
                                        b.set(CaptureRequest.CONTROL_MODE, CaptureRequest.CONTROL_MODE_AUTO);
                                        b.set(CaptureRequest.JPEG_QUALITY, (byte) 92);
                                        b.set(CaptureRequest.JPEG_ORIENTATION, rotation);
                                        session.capture(b.build(), null, handler);
                                    } catch (Throwable t) {
                                        Log.w(TAG, "capture request failed: " + t);
                                        latch.countDown();
                                    }
                                }

                                @Override
                                public void onConfigureFailed(CameraCaptureSession session) {
                                    Log.w(TAG, "capture session configure failed");
                                    latch.countDown();
                                }
                            }, handler);
                } catch (Throwable t) {
                    Log.w(TAG, "createCaptureSession failed: " + t);
                    latch.countDown();
                }
            }

            @Override
            public void onDisconnected(CameraDevice camera) {
                Log.w(TAG, "camera disconnected");
                latch.countDown();
            }

            @Override
            public void onError(CameraDevice camera, int error) {
                Log.w(TAG, "camera error " + error);
                latch.countDown();
            }
        };
        manager.openCamera(cameraId, deviceCb, handler);
        boolean got = false;
        try {
            got = latch.await(12L, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        try {
            if (sessionRef[0] != null) sessionRef[0].close();
        } catch (Throwable ignored) {
        }
        try {
            if (deviceRef[0] != null) deviceRef[0].close();
        } catch (Throwable ignored) {
        }
        try {
            reader.close();
        } catch (Throwable ignored) {
        }
        ht.quitSafely();
        if (!got || jpeg[0] == null) throw new IllegalStateException("camera capture timed out");
        File dir = outFile.getParentFile();
        if (dir != null && !dir.exists()) dir.mkdirs();
        try (FileOutputStream os = new FileOutputStream(outFile)) {
            os.write(jpeg[0]);
        }
        lastRotation = rotation;
        lastCaptureMs = System.currentTimeMillis();
        Log.i(TAG, "captured jpeg " + w + "x" + h + " bytes=" + jpeg[0].length + " rotation=" + rotation + " front=" + isFront + " camera=" + cameraId);
    }

    // ---------------------------------------------------------------------------------------------
    // Dark STREAK frame: the real camera capture is reduced to its upright dimensions and replaced
    // with a solid black canvas (so the camera never leaks the scene/face) carrying the STREAK
    // wordmark + signature swash.
    // ---------------------------------------------------------------------------------------------

    private static void applyStreakOverlay(File rawFile, File outFile) throws Exception {
        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        BitmapFactory.decodeFile(rawFile.getAbsolutePath(), bounds);
        int w = bounds.outWidth;
        int h = bounds.outHeight;
        if (w <= 0 || h <= 0) {
            w = 1440;
            h = 1920;
        }
        int rot = lastRotation % 360;
        if (rot == 90 || rot == 270) {
            int tmp = w;
            w = h;
            h = tmp;
        }
        if (w > h) {
            // Safety: Snap must be portrait.
            int tmp = w;
            w = h;
            h = tmp;
        }
        Bitmap out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(out);
        c.drawColor(Color.BLACK);
        float cx = w * 0.5f;
        float cy = h * 0.50f;
        float textSize = w * 0.155f;

        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setTypeface(Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD));
        p.setTextSize(textSize);
        p.setTextAlign(Paint.Align.CENTER);
        p.setLetterSpacing(0.03f);

        Paint shadow = new Paint(p);
        shadow.setColor(Color.BLACK);
        shadow.setAlpha(80);
        c.drawText("STREAK", cx + w * 0.006f, cy + h * 0.007f, shadow);

        p.setColor(Color.WHITE);
        p.setAlpha(236);
        c.drawText("STREAK", cx, cy, p);

        Paint line = new Paint(Paint.ANTI_ALIAS_FLAG);
        line.setStyle(Paint.Style.STROKE);
        line.setStrokeWidth(Math.max(2f, w * 0.0065f));
        line.setStrokeCap(Paint.Cap.ROUND);
        line.setColor(Color.WHITE);
        line.setAlpha(215);
        Path swash = new Path();
        float top = cy - h * 0.085f;
        swash.moveTo(cx - w * 0.235f, top + h * 0.055f);
        swash.cubicTo(cx - w * 0.21f, top - h * 0.045f, cx - w * 0.115f, top + h * 0.095f, cx - w * 0.06f, top - h * 0.04f);
        swash.cubicTo(cx - w * 0.035f, top - h * 0.085f, cx + w * 0.055f, top + h * 0.085f, cx + w * 0.10f, top - h * 0.005f);
        swash.cubicTo(cx + w * 0.12f, top - h * 0.04f, cx + w * 0.16f, top - h * 0.02f, cx + w * 0.20f, top - h * 0.055f);
        c.drawPath(swash, line);

        Path underline = new Path();
        underline.moveTo(cx - w * 0.16f, cy + h * 0.032f);
        underline.quadTo(cx, cy + h * 0.072f, cx + w * 0.16f, cy + h * 0.03f);
        line.setAlpha(190);
        line.setStrokeWidth(Math.max(2f, w * 0.005f));
        c.drawPath(underline, line);

        try (FileOutputStream os = new FileOutputStream(outFile)) {
            out.compress(Bitmap.CompressFormat.JPEG, 93, os);
        }
        Log.i(TAG, "dark STREAK frame rendered " + out.getWidth() + "x" + out.getHeight() + " -> " + outFile.length() + " bytes (scene discarded)");
        out.recycle();
    }

    // ---------------------------------------------------------------------------------------------
    // Lens cache probe + native media package/upload probe (research instrumentation).
    // ---------------------------------------------------------------------------------------------

    private static void probeLensFiles(Context app) {
        try {
            File dataDir = app.getFilesDir().getParentFile();
            List<String> hits = new ArrayList<>();
            int[] seen = new int[]{0};
            scanLens(dataDir, 0, hits, seen);
            Log.i(TAG, "lens probe: scanned=" + seen[0] + " hits=" + hits.size());
            for (int i = 0; i < hits.size() && i < 10; i++) Log.i(TAG, "lens hit: " + hits.get(i));
            File filesDir = app.getFilesDir();
            String[] top = filesDir.list();
            Log.i(TAG, "filesDir top=" + (top == null ? "null" : java.util.Arrays.toString(top)));
            File cacheDir = app.getCacheDir();
            String[] topC = cacheDir.list();
            Log.i(TAG, "cacheDir top=" + (topC == null ? "null" : java.util.Arrays.toString(topC)));
        } catch (Throwable t) {
            Log.w(TAG, "lens probe failed: " + t);
        }
    }

    private static void scanLens(File dir, int depth, List<String> hits, int[] seen) {
        if (dir == null || depth > 5 || seen[0] > 5000) return;
        File[] kids = dir.listFiles();
        if (kids == null) return;
        for (File f : kids) {
            if (seen[0]++ > 5000) return;
            String name = f.getName();
            if (name.contains("63399101121")) hits.add(f.getAbsolutePath());
            if (f.isDirectory()) scanLens(f, depth + 1, hits, seen);
        }
    }

    /**
     * Builds + persists a Snapchat media package for the JPEG via Snapchat's own builder:
     *   14.33.1.0: k7b1.f(manager, callsite) -> e0a0 (methods j/h/l/o/c)
     *   14.37.0.56: kjd1.e(callsite, manager) -> a9a0 (methods l/j/n/p/c)
     */
    private static Object createMediaPackage(Context app, File jpeg, int width, int height) {
        Object mgr = mediaPackageManager;
        Object site = callSite;
        Log.i(TAG, "media builder: manager=" + (mgr != null) + " callsite=" + (site != null)
                + " managerClass=" + (mgr == null ? "null" : mgr.getClass().getName())
                + " callsiteClass=" + (site == null ? "null" : site.getClass().getName()));
        if (mgr == null || site == null) return null;
        boolean v1437 = "oaa0".equals(mgr.getClass().getName()) || "c35".equals(site.getClass().getName());
        Object builder = null;
        try {
            Object builderObj;
            if (v1437) {
                Class<?> util = Class.forName("kjd1");
                Method e = null;
                for (Method m : util.getDeclaredMethods()) {
                    if (m.getName().equals("e") && m.getParameterCount() == 2 && !m.isSynthetic()) {
                        e = m;
                        break;
                    }
                }
                if (e == null) {
                    Log.w(TAG, "media builder: kjd1.e not found");
                    return null;
                }
                e.setAccessible(true);
                builderObj = e.invoke(null, site, mgr);
            } else {
                Class<?> k7b1 = Class.forName("k7b1");
                Method f = null;
                for (Method m : k7b1.getDeclaredMethods()) {
                    if (m.getName().equals("f") && m.getParameterCount() == 2 && !m.isSynthetic()) {
                        f = m;
                        break;
                    }
                }
                if (f == null) {
                    Log.w(TAG, "media builder: k7b1.f not found");
                    return null;
                }
                f.setAccessible(true);
                builderObj = f.invoke(null, mgr, site);
            }
            if (builderObj == null) {
                Log.w(TAG, "media builder: builder null");
                return null;
            }
            builder = builderObj;
            String builderName = builder.getClass().getName();
            boolean is1437Builder = "a9a0".equals(builderName);
            Log.i(TAG, "media builder: builder class=" + builderName);
            if (is1437Builder) {
                builder.getClass().getMethod("l").invoke(builder); // open
            } else {
                builder.getClass().getMethod("j").invoke(builder); // open
            }
            File dest = (File) builder.getClass().getMethod(is1437Builder ? "j" : "h").invoke(builder);
            if (dest != null) {
                if (dest.getParentFile() != null) dest.getParentFile().mkdirs();
                try (FileInputStream in = new FileInputStream(jpeg); FileOutputStream out = new FileOutputStream(dest)) {
                    byte[] buf = new byte[8192];
                    int n;
                    while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
                }
                Log.i(TAG, "media builder: wrote jpeg bytes=" + dest.length());
            }
            try {
                // Default overlay document: 14.33 t4o.a (e0s), 14.37 s0n.a (fdr).
                Object overlay = Class.forName(is1437Builder ? "s0n" : "t4o").getField("a").get(null);
                String setter = is1437Builder ? "n" : "l";
                for (Method lm : builder.getClass().getMethods()) {
                    if (lm.getName().equals(setter) && lm.getParameterCount() == 1) {
                        lm.invoke(builder, overlay);
                        break;
                    }
                }
            } catch (Throwable t) {
                Log.w(TAG, "media builder: overlay default skipped: " + t);
            }
            Class<?> infoCls = Class.forName(is1437Builder ? "f6c" : "r9b");
            Object info = infoCls.newInstance();
            setField(info, "a", Integer.valueOf(0));
            setField(info, "q", Integer.valueOf(width));
            setField(info, "p", Integer.valueOf(height));
            setField(info, "h", UUID.randomUUID().toString());
            setField(info, "c", Boolean.FALSE);
            setField(info, "i", Long.valueOf(System.currentTimeMillis()));
            setField(info, "o", Long.valueOf(jpeg.length()));
            setField(info, "T", "image/jpeg");
            setField(info, "k", Boolean.TRUE);
            builder.getClass().getMethod(is1437Builder ? "p" : "o", infoCls).invoke(builder, info);
            Object pkg = builder.getClass().getMethod("c").invoke(builder);
            Log.i(TAG, "media builder: package=" + (pkg == null ? "null" : pkg.getClass().getName()));
            try {
                builder.getClass().getMethod("close").invoke(builder);
            } catch (Throwable ignored) {
            }
            return pkg;
        } catch (Throwable t) {
            Throwable cause = t;
            while (cause.getCause() != null) cause = cause.getCause();
            Log.w(TAG, "media builder failed: " + cause.getClass().getSimpleName() + ": " + cause.getMessage());
            return null;
        }
    }

    private static void setField(Object target, String name, Object value) {
        try {
            java.lang.reflect.Field f = null;
            for (Class<?> c = target.getClass(); c != null && f == null; c = c.getSuperclass()) {
                try {
                    f = c.getDeclaredField(name);
                } catch (NoSuchFieldException ignored) {
                }
            }
            if (f != null) {
                f.setAccessible(true);
                f.set(target, value);
            }
        } catch (Throwable ignored) {
        }
    }

    // ---------------------------------------------------------------------------------------------
    // SnapDoc + LocalMediaReference + native send.
    // ---------------------------------------------------------------------------------------------

    private static final String SNAPDOC_TEMPLATE_PREFIX =
            "5a95012a150a0d0a09100060007800d2010030011204280032004a310a2f0a2431633838363962312d633537332d316331362d386430642d336235666131343833646235"
            + "1a0708c1858697ec015a0708c1858697ec016a2422220a20120f620daa010408001000ba0100c801001a0daa010408001000ba0100c80100720208008a010730";
    private static final String SNAPDOC_TEMPLATE_SUFFIX = "b201022005e2010608800310aa05";
    private static final String LOCAL_MEDIA_REF_HEADER = "0c00000008000800000004000800000004000000";

    /** Same 152-byte SnapDoc as a real STREAK photo Snap, with the capture timestamp refreshed. */
    private static byte[] buildSnapDoc() {
        try {
            ByteArrayOutputStream out = new ByteArrayOutputStream(160);
            out.write(hexToBytes(SNAPDOC_TEMPLATE_PREFIX));
            long now = System.currentTimeMillis();
            int count = 0;
            long v = now;
            byte[] tmp = new byte[10];
            while ((v & ~0x7FL) != 0) {
                tmp[count++] = (byte) (((int) v & 0x7F) | 0x80);
                v >>>= 7;
            }
            tmp[count++] = (byte) v;
            if (count != 6) return null;
            out.write(tmp, 0, count);
            out.write(hexToBytes(SNAPDOC_TEMPLATE_SUFFIX));
            return out.toByteArray();
        } catch (Throwable t) {
            Log.w(TAG, "buildSnapDoc failed: " + t);
            return null;
        }
    }

    private static byte[] buildLocalMediaRef(String uri) {
        try {
            byte[] header = hexToBytes(LOCAL_MEDIA_REF_HEADER);
            byte[] u = uri.getBytes(StandardCharsets.UTF_8);
            ByteBuffer bb = ByteBuffer.allocate(header.length + 4 + u.length + 1).order(ByteOrder.LITTLE_ENDIAN);
            bb.put(header);
            bb.putInt(u.length + 1);
            bb.put(u);
            bb.put((byte) 0);
            return bb.array();
        } catch (Throwable t) {
            Log.w(TAG, "buildLocalMediaRef failed: " + t);
            return null;
        }
    }

    private static byte[] hexToBytes(String hex) {
        byte[] out = new byte[hex.length() / 2];
        for (int i = 0; i < out.length; i++) {
            out[i] = (byte) Integer.parseInt(hex.substring(i * 2, i * 2 + 2), 16);
        }
        return out;
    }

    private static String buildMediaSessionUri(String sessionId) {
        return "content://com.snapchat.android.provider/media-session/" + sessionId
                + "?sendSource=FEED_REPLY_BUTTON&forceUpload=false&mergeMediaPackages=false&isFromMemories=false"
                + "&uploadDestination=CHAT&isPreUploadStage=false&hasSpotlightStoryShareLens=false"
                + "&chunkFlowEligibility=INELIGIBLE_SHORT_VIDEO&chunkFlowEnabled=false";
    }

    /**
     * The upload manager (yba0.g -> w090 case 22) first looks up MessageMediaRef by media-session
     * id and fails with "Persisted media reference not found" when the row is missing. Snapchat's
     * own tba0 Function1 performs that INSERT OR REPLACE; run it with the captured MediaResolver.
     */
    private static void persistMediaReference(String uri) {
        try {
            Object resolver = mediaResolver;
            if (resolver == null) {
                Log.w(TAG, "persistMediaReference: media resolver not captured");
                return;
            }
            if ("vla0".equals(resolver.getClass().getName())) {
                persistMediaReference1437(resolver, uri);
                return;
            }
            Class<?> rfa0c = Class.forName("rfa0");
            Object imageType = null;
            for (Object e : rfa0c.getEnumConstants()) {
                if ("IMAGE".equals(String.valueOf(e))) {
                    imageType = e;
                    break;
                }
            }
            if (imageType == null) {
                Log.w(TAG, "persistMediaReference: IMAGE enum not found");
                return;
            }
            Class<?> x9a0c = Class.forName("x9a0");
            Object x9a0 = x9a0c.getConstructor(rfa0c, android.net.Uri.class)
                    .newInstance(imageType, android.net.Uri.parse(uri));
            Class<?> tba0c = Class.forName("tba0");
            Object fn = null;
            for (java.lang.reflect.Constructor<?> ctor : tba0c.getConstructors()) {
                if (ctor.getParameterCount() == 3) {
                    fn = ctor.newInstance(resolver, x9a0, 0);
                    break;
                }
            }
            if (fn == null) {
                Log.w(TAG, "persistMediaReference: tba0 constructor not found");
                return;
            }
            // Snapchat's DB enforces that writes run on its dedicated DatabaseHandlerThread;
            // yba0.i holds the mam database scheduler whose s(name, Function1) returns a Completable.
            java.lang.reflect.Field fi = null;
            for (Class<?> c = resolver.getClass(); c != null && fi == null; c = c.getSuperclass()) {
                try {
                    fi = c.getDeclaredField("i");
                } catch (NoSuchFieldException ignored) {
                }
            }
            if (fi == null) {
                Log.w(TAG, "persistMediaReference: yba0.i not found");
                return;
            }
            fi.setAccessible(true);
            Object lazyDb = fi.get(resolver);
            Object db = lazyDb.getClass().getMethod("getValue").invoke(lazyDb);
            Method schedule = null;
            for (Method m : db.getClass().getMethods()) {
                if (m.getName().equals("s") && m.getParameterCount() == 2) {
                    schedule = m;
                    break;
                }
            }
            if (schedule == null) {
                Log.w(TAG, "persistMediaReference: mam.s not found on " + db.getClass().getName());
                return;
            }
            Object completable = schedule.invoke(db, "MediaResolver:createMediaReference", fn);
            // RxJava terminal operators are renamed in this APK; subscribe with a dynamic
            // CompletableObserver proxy and wait for onComplete/onError instead.
            Class<?> obsClass = Class.forName("io.reactivex.rxjava3.core.CompletableObserver");
            final CountDownLatch done = new CountDownLatch(1);
            final Throwable[] errRef = new Throwable[1];
            Object observer = java.lang.reflect.Proxy.newProxyInstance(obsClass.getClassLoader(),
                    new Class<?>[]{obsClass}, (proxy, method, args) -> {
                        String mn = method.getName();
                        Log.i(TAG, "persistMediaReference observer call: " + mn);
                        if (mn != null && (mn.equals("onComplete") || mn.startsWith("onComplete"))) {
                            done.countDown();
                        } else if (mn != null && mn.startsWith("onError")) {
                            if (args != null && args.length > 0 && args[0] instanceof Throwable) {
                                errRef[0] = (Throwable) args[0];
                            }
                            done.countDown();
                        }
                        Class<?> rt = method.getReturnType();
                        if (rt == boolean.class) return Boolean.FALSE;
                        if (rt.isPrimitive()) return 0;
                        return null;
                    });
            Method subscribe = null;
            for (Method m : completable.getClass().getMethods()) {
                if (m.getParameterCount() == 1 && m.getParameterTypes()[0] == obsClass) {
                    subscribe = m;
                    break;
                }
            }
            if (subscribe == null) {
                for (Method m : completable.getClass().getMethods()) {
                    if (m.getParameterCount() == 1 && m.getName().startsWith("subscribe")
                            && m.getParameterTypes()[0].isAssignableFrom(obsClass)) {
                        subscribe = m;
                        break;
                    }
                }
            }
            if (subscribe == null) {
                Log.w(TAG, "persistMediaReference: Completable.subscribe(observer) not found on " + completable.getClass().getName());
                return;
            }
            Log.i(TAG, "persistMediaReference: subscribing via " + subscribe + " class=" + completable.getClass().getName());
            subscribe.invoke(completable, observer);
            boolean finished = done.await(8L, TimeUnit.SECONDS);
            if (!finished) {
                Log.w(TAG, "persistMediaReference: DB write timed out (latch=" + done.getCount() + ")");
                return;
            }
            if (errRef[0] != null) {
                Log.w(TAG, "persistMediaReference: DB write error: " + flatten(errRef[0]));
                return;
            }
            Log.i(TAG, "persistMediaReference: MessageMediaRef row written for session " + x9a0c.getMethod("e").invoke(x9a0));
        } catch (Throwable t) {
            Log.w(TAG, "persistMediaReference failed: " + flatten(t));
        }
    }

    /**
     * Auto Snap Streak: captures one front-camera frame + STREAK watermark, builds one media
     * package, and sends it to every target conversation in ONE native multi-recipient
     * MessageDestinations request (Snapchat's own multi-select send rail).
     */
    public static String sendOneSnapToConversations(Context app, List<String> convHexes) {
        if (app == null || convHexes == null || convHexes.isEmpty()) return "No target conversations";
        Prefs.init(app);
        File outDir = new File(HeadlessPaths.externalDirBase(), "snaptweaks_headless");
        if (!outDir.exists()) outDir.mkdirs();
        File raw = new File(app.getCacheDir(), "streak_raw_" + System.currentTimeMillis() + ".jpg");
        File finalJpg = new File(outDir, "streak_" + System.currentTimeMillis() + ".jpg");
        try {
            captureJpeg(app, raw);
            applyStreakOverlay(raw, finalJpg);
            try {
                //noinspection ResultOfMethodCallIgnored
                raw.delete();
            } catch (Throwable ignored) {
            }
            Log.i(TAG, "auto-streak capture saved: " + finalJpg + " bytes=" + finalJpg.length());
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            BitmapFactory.decodeFile(finalJpg.getAbsolutePath(), bounds);
            int fw = bounds.outWidth > 0 ? bounds.outWidth : 1440;
            int fh = bounds.outHeight > 0 ? bounds.outHeight : 1920;
            Object pkg = createMediaPackage(app, finalJpg, fw, fh);
            if (pkg != null) sleepQuietly(1500L);
            String sessionId = null;
            if (pkg != null) {
                try {
                    Object sid = pkg.getClass().getMethod("n").invoke(pkg);
                    sessionId = sid == null ? null : String.valueOf(sid);
                } catch (Throwable t) {
                    Log.w(TAG, "auto-streak package id failed: " + t);
                }
            }
            if (sessionId == null) return "no media package session";
            String uri = buildMediaSessionUri(sessionId);
            persistMediaReference(uri);
            byte[] refId = buildLocalMediaRef(uri);
            byte[] snapDoc = buildSnapDoc();
            if (refId == null || snapDoc == null) return "could not encode SnapDoc/media reference";
            Log.i(TAG, "auto-streak native SNAP multi-send: doc=" + snapDoc.length + "B ref=" + refId.length
                    + "B targets=" + convHexes.size());
            final CountDownLatch latch = new CountDownLatch(1);
            final boolean[] ok = {false};
            final String[] info = {""};
            String immediate = NativeSender.sendSnapHexes(convHexes, snapDoc, refId, (s, text) -> {
                ok[0] = s;
                info[0] = text == null ? "" : text;
                latch.countDown();
            });
            if (immediate != null) return immediate;
            boolean done;
            try {
                done = latch.await(30L, TimeUnit.SECONDS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                done = false;
            }
            Log.i(TAG, "auto-streak native SNAP callback done=" + done + " ok=" + ok[0] + " info=" + info[0]);
            if (!done) return "timed out waiting for native SNAP callback";
            if (!ok[0]) return info[0].isEmpty() ? "native SNAP send error" : info[0];
            return "";
        } catch (Throwable t) {
            Log.w(TAG, "sendOneSnapToConversations failed", t);
            String msg = t.getMessage();
            return t.getClass().getSimpleName() + (msg == null ? "" : " " + msg);
        }
    }

    private static String sendNativeSnap(Context app, String recipient, File jpeg, String sessionId, int w, int h) {
        if (sessionId == null) return "no media package session";
        String uri = buildMediaSessionUri(sessionId);
        persistMediaReference(uri);
        byte[] refId = buildLocalMediaRef(uri);
        byte[] snapDoc = buildSnapDoc();
        if (refId == null || snapDoc == null) return "could not encode SnapDoc/media reference";
        try {
            android.database.Cursor cur = app.getContentResolver().query(android.net.Uri.parse(uri), null, null, null, null);
            Log.i(TAG, "media-session content query rows=" + (cur == null ? "null" : cur.getCount()));
            if (cur != null) cur.close();
        } catch (Throwable t) {
            Log.w(TAG, "media-session content query failed: " + t);
        }
        Log.i(TAG, "native SNAP send: doc=" + snapDoc.length + "B ref=" + refId.length + "B uri=" + uri);
        final CountDownLatch latch = new CountDownLatch(1);
        final boolean[] ok = {false};
        final String[] info = {""};
        String immediate;
        try {
            immediate = NativeSender.sendSnap(recipient, snapDoc, refId, (s, text) -> {
                ok[0] = s;
                info[0] = text == null ? "" : text;
                latch.countDown();
            });
        } catch (Throwable t) {
            return "sendSnap threw: " + t;
        }
        if (immediate != null) return immediate;
        boolean done;
        try {
            done = latch.await(30L, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            done = false;
        }
        Log.i(TAG, "native SNAP callback done=" + done + " ok=" + ok[0] + " info=" + info[0]);
        if (!done) return "timed out waiting for native SNAP callback";
        if (!ok[0]) return info[0].isEmpty() ? "native SNAP send error" : info[0];
        return "";
    }

    /**
     * 14.37.0.56 MessageMediaRef persistence: bja0(dqa0.IMAGE, uri) is written by vla0's database
     * scheduler (xtk.t("MediaResolver:createMediaReference", new ola0(vla0, row, 0))), the same
     * call UploadMediaManager makes before resolving the media-session URI.
     */
    private static void persistMediaReference1437(Object resolver, String uri) {
        try {
            Class<?> dqa0c = Class.forName("dqa0");
            Object imageType = null;
            for (Object en : dqa0c.getEnumConstants()) {
                if ("IMAGE".equals(String.valueOf(en))) {
                    imageType = en;
                    break;
                }
            }
            if (imageType == null) {
                Log.w(TAG, "persistMediaReference: dqa0.IMAGE not found");
                return;
            }
            Class<?> bja0c = Class.forName("bja0");
            Object row = bja0c.getConstructor(dqa0c, android.net.Uri.class)
                    .newInstance(imageType, android.net.Uri.parse(uri));
            Class<?> ola0c = Class.forName("ola0");
            java.lang.reflect.Constructor<?> ctor = null;
            for (java.lang.reflect.Constructor<?> c : ola0c.getDeclaredConstructors()) {
                Class<?>[] pt = c.getParameterTypes();
                if (pt.length == 3 && pt[0].isInstance(resolver) && pt[1].isInstance(row) && pt[2] == byte.class) {
                    ctor = c;
                    break;
                }
            }
            if (ctor == null) {
                Log.w(TAG, "persistMediaReference: ola0 constructor not found");
                return;
            }
            ctor.setAccessible(true);
            Object fn = ctor.newInstance(resolver, row, (byte) 0);
            java.lang.reflect.Field fi = null;
            for (Class<?> c = resolver.getClass(); c != null && fi == null; c = c.getSuperclass()) {
                try {
                    fi = c.getDeclaredField("i");
                } catch (NoSuchFieldException ignored) {
                }
            }
            if (fi == null) {
                Log.w(TAG, "persistMediaReference: vla0.i not found");
                return;
            }
            fi.setAccessible(true);
            Object lazyDb = fi.get(resolver);
            Method getValue = null;
            for (Method m : lazyDb.getClass().getMethods()) {
                if (m.getName().equals("getValue") && m.getParameterCount() == 0) {
                    getValue = m;
                    break;
                }
            }
            if (getValue == null) {
                Log.w(TAG, "persistMediaReference: lazy getValue not found on " + lazyDb.getClass().getName());
                return;
            }
            Object db = getValue.invoke(lazyDb);
            Method schedule = null;
            for (Method m : db.getClass().getMethods()) {
                if (m.getName().equals("t") && m.getParameterCount() == 2
                        && m.getParameterTypes()[0] == String.class) {
                    schedule = m;
                    break;
                }
            }
            if (schedule == null) {
                Log.w(TAG, "persistMediaReference: xtk.t not found on " + db.getClass().getName());
                return;
            }
            Object completable = schedule.invoke(db, "MediaResolver:createMediaReference", fn);
            if (!subscribeAndWait(completable)) {
                Log.w(TAG, "persistMediaReference: DB write failed or timed out");
                return;
            }
            Log.i(TAG, "persistMediaReference: MessageMediaRef row written (14.37) for " + uri);
        } catch (Throwable t) {
            Log.w(TAG, "persistMediaReference1437 failed: " + flatten(t));
        }
    }

    /** Subscribes to a Completable via a dynamic observer proxy and waits for completion/error. */
    private static boolean subscribeAndWait(Object completable) {
        try {
            Class<?> obsClass = Class.forName("io.reactivex.rxjava3.core.CompletableObserver");
            final CountDownLatch done = new CountDownLatch(1);
            final Throwable[] errRef = new Throwable[1];
            Object observer = java.lang.reflect.Proxy.newProxyInstance(obsClass.getClassLoader(),
                    new Class<?>[]{obsClass}, (proxy, method, args) -> {
                        String mn = method.getName();
                        Log.i(TAG, "persistMediaReference observer call: " + mn);
                        if (mn != null && (mn.equals("onComplete") || mn.startsWith("onComplete"))) {
                            done.countDown();
                        } else if (mn != null && mn.startsWith("onError")) {
                            if (args != null && args.length > 0 && args[0] instanceof Throwable) {
                                errRef[0] = (Throwable) args[0];
                            }
                            done.countDown();
                        }
                        Class<?> rt = method.getReturnType();
                        if (rt == boolean.class) return Boolean.FALSE;
                        if (rt.isPrimitive()) return 0;
                        return null;
                    });
            Method subscribe = null;
            for (Method m : completable.getClass().getMethods()) {
                if (m.getParameterCount() == 1 && m.getParameterTypes()[0] == obsClass) {
                    subscribe = m;
                    break;
                }
            }
            if (subscribe == null) {
                for (Method m : completable.getClass().getMethods()) {
                    if (m.getParameterCount() == 1 && m.getName().startsWith("subscribe")
                            && m.getParameterTypes()[0].isAssignableFrom(obsClass)) {
                        subscribe = m;
                        break;
                    }
                }
            }
            if (subscribe == null) {
                Log.w(TAG, "subscribeAndWait: subscribe(observer) not found on " + completable.getClass().getName());
                return false;
            }
            Log.i(TAG, "subscribeAndWait: subscribing via " + subscribe + " class=" + completable.getClass().getName());
            subscribe.invoke(completable, observer);
            boolean finished = done.await(8L, TimeUnit.SECONDS);
            if (!finished) {
                Log.w(TAG, "subscribeAndWait: DB write timed out (latch=" + done.getCount() + ")");
                return false;
            }
            if (errRef[0] != null) {
                Log.w(TAG, "subscribeAndWait: DB write error: " + flatten(errRef[0]));
                return false;
            }
            return true;
        } catch (Throwable t) {
            Log.w(TAG, "subscribeAndWait failed: " + flatten(t));
            return false;
        }
    }

    /** Diagnostics: is the freshly built media package session visible to n1a0 lookups? */
    private static void probeSession(String sessionId) {
        try {
            Object mgr = mediaPackageManager;
            if (mgr == null || sessionId == null) return;
            if (!mgr.getClass().getName().equals("n1a0")) return;
            java.lang.reflect.Field fo = null;
            for (Class<?> c = mgr.getClass(); c != null && fo == null; c = c.getSuperclass()) {
                try { fo = c.getDeclaredField("o"); } catch (NoSuchFieldException ignored) {}
            }
            if (fo != null) {
                fo.setAccessible(true);
                Object map = fo.get(mgr);
                Log.i(TAG, "probe: n1a0.o contains session=" + (map instanceof java.util.Map && ((java.util.Map<?, ?>) map).containsKey(sessionId))
                        + " size=" + (map instanceof java.util.Map ? ((java.util.Map<?, ?>) map).size() : -1));
            }
            try {
                Object mm = mgr.getClass().getMethod("m", String.class).invoke(mgr, sessionId);
                Log.i(TAG, "probe: n1a0.m(sessionId)=" + mm);
            } catch (Throwable t) {
                Log.w(TAG, "probe: n1a0.m failed: " + flatten(t));
            }
            try {
                Method pm = mgr.getClass().getMethod("p", Class.forName("ak4"), String.class, boolean.class);
                Object single = pm.invoke(mgr, callSite, sessionId, false);
                Object val = single.getClass().getMethod("blockingGet").invoke(single);
                Log.i(TAG, "probe: n1a0.p(sessionId)=" + String.valueOf(val).substring(0, Math.min(200, String.valueOf(val).length())));
            } catch (Throwable t) {
                Log.w(TAG, "probe: n1a0.p failed: " + flatten(t));
            }
        } catch (Throwable t) {
            Log.w(TAG, "probeSession failed: " + flatten(t));
        }
    }

    private static String flatten(Throwable t) {
        Throwable c = t;
        while (c.getCause() != null) c = c.getCause();
        return c.getClass().getName() + ": " + c.getMessage();
    }

    private static void sleepQuietly(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private static String bytesToHex(byte[] b) {
        if (b == null) return "";
        StringBuilder sb = new StringBuilder(b.length * 2);
        for (byte x : b) sb.append(String.format(Locale.US, "%02x", x & 0xff));
        return sb.toString();
    }
}
