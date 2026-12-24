package fr.josselinonduty.snapchat.tools;

import android.app.Activity;
import android.app.ActivityOptions;
import android.app.KeyguardManager;
import android.app.Presentation;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.Point;
import android.graphics.Rect;
import android.hardware.display.DisplayManager;
import android.hardware.display.VirtualDisplay;
import android.media.Image;
import android.media.ImageReader;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.os.PowerManager;
import android.os.SystemClock;
import android.util.DisplayMetrics;
import android.view.InputDevice;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import fr.josselinonduty.snapchat.ModOverlay;
import fr.josselinonduty.snapchat.Prefs;

/**
 * Native photo-Snap auto-sender. Uses Snapchat's own camera UI inside the Snapchat process:
 * launches the main activity (chat list), taps the recipient's "Camera Reply" button so the camera
 * opens pre-addressed to that friend, selects the STREAK lens, taps Snapchat's capture button and
 * then taps the preview send button labelled with the recipient. All taps are MotionEvents
 * dispatched to the resumed Activity's decor view on the main thread — no WebView, no overlay, no
 * gallery picker, no photo upload pipeline. Background runs need the "Display over other apps"
 * app-op (SYSTEM_ALERT_WINDOW) so Android 15+ allows the activity start from the alarm receiver.
 */
public final class PhotoSnapRunner {
    private static final String TAG = "SnapTweaksPhotoAuto";
    public static final String STREAK_LENS_ID = "63399101121";
    private static final String MAIN_ACTIVITY = "com.snap.mushroom.MainActivity";

    private static volatile boolean running = false;
    private static final Handler main = new Handler(Looper.getMainLooper());

    // Virtual-display engine state (Snapchat's own camera rendered off-screen, no visible app).
    private static volatile VirtualDisplay virtualDisplay;
    private static volatile ImageReader virtualReader;
    private static volatile HandlerThread virtualThread;
    private static volatile Activity virtualActivity;
    private static volatile Presentation virtualPresentation;

    private PhotoSnapRunner() {}

    private static final String STEALTH_ALIAS_CLASS = "fr.josselinonduty.snapchat.ui.StealthMainAlias";

    /** Photo engine: "ui" (visible app + automation), "stealth" (translucent invisible window), "virtual" or "headless". */
    public static String engine() {
        String e = Prefs.getString(Prefs.AUTO_PHOTO_ENGINE, "ui");
        if (e == null) return "ui";
        e = e.trim().toLowerCase(Locale.ROOT);
        if (e.equals("stealth") || e.equals("virtual") || e.equals("headless")) return e;
        return "ui";
    }

    public static String engineLabel() {
        String e = engine();
        if ("stealth".equals(e)) return "Invisible window (real camera, no visible Snapchat UI)";
        if ("virtual".equals(e)) return "Virtual display (blocked on this Android build)";
        if ("headless".equals(e)) return "Headless camera + native upload";
        return "Visible Snapchat UI automation";
    }

    public static boolean isRunning() {
        return running;
    }

    /** Current mode from prefs: "photo" (native camera Snap) or "message" (ConversationManager). */
    public static boolean isPhotoMode() {
        return !"message".equalsIgnoreCase(Prefs.getString(Prefs.AUTO_MODE, "photo"));
    }

    public static String selectedLensId() {
        String id = Prefs.getString(Prefs.AUTO_SNAP_LENS_ID, STREAK_LENS_ID);
        if (id == null) return STREAK_LENS_ID;
        id = id.trim();
        return id.isEmpty() ? STREAK_LENS_ID : id;
    }

    public static String lensLabel() {
        String id = selectedLensId();
        return STREAK_LENS_ID.equals(id) ? "STREAK (Streak A) · " + id : id;
    }

    public static long expectedRuntimeMs() {
        try {
            int sends = AutoSnapRunner.getRepeatCount() * Math.max(1, AutoSnapRunner.parseRecipients(
                    Prefs.getString(Prefs.AUTO_RECIPIENTS, "")).length);
            return Math.min(20L * 60L * 1000L, 30000L + sends * (26000L + AutoSnapRunner.getRepeatDelaySec() * 1000L));
        } catch (Throwable t) {
            return 60000L;
        }
    }

    public static void run(Context context, AutoSnapRunner.Callback callback) {
        if (context == null) return;
        final Context app = context.getApplicationContext();
        Prefs.init(app);
        if ("headless".equals(engine())) {
            HeadlessSnapRunner.run(context, callback);
            return;
        }
        if (running) {
            if (callback != null) callback.onFinished(false, "Photo Snap auto-sender is already running");
            return;
        }
        running = true;
        final String[] recipients = AutoSnapRunner.parseRecipients(Prefs.getString(Prefs.AUTO_RECIPIENTS, ""));
        final int repeat = AutoSnapRunner.getRepeatCount();
        final long delayMs = AutoSnapRunner.getRepeatDelaySec() * 1000L;
        final String lensId = selectedLensId();
        final boolean jitter = Prefs.getBool(Prefs.AUTO_JITTER, false);
        final boolean backgroundStart = ModOverlay.getResumedActivity() == null;
        android.util.Log.i(TAG, "run started captured=" + NativeSender.isReady() + " recipients="
                + recipients.length + " lens=" + lensId + " background=" + backgroundStart);
        new Thread(() -> {
            boolean success = false;
            String status;
            PowerManager.WakeLock wake = null;
            PowerManager.WakeLock screen = null;
            try {
                wake = acquireWake(app, PowerManager.PARTIAL_WAKE_LOCK, "SnapTweaks:PhotoSnap");
                screen = acquireScreenWake(app);
                boolean overlayOk = true;
                try {
                    overlayOk = android.provider.Settings.canDrawOverlays(app);
                } catch (Throwable ignored) {
                }
                if (backgroundStart && !overlayOk) {
                    status = "Error: allow \u201CDisplay over other apps\u201D for Snapchat so background Photo Snap can open the camera";
                } else if (recipients.length == 0) {
                    status = "Error: add at least one recipient (a chat name from your chat list)";
                } else {
                    int sent = 0;
                    int total = recipients.length * repeat;
                    StringBuilder errors = new StringBuilder();
                    String fatal = null;
                    outer:
                    for (int r = 0; r < repeat; r++) {
                        for (int i = 0; i < recipients.length; i++) {
                            String name = recipients[i];
                            String err = sendOnePhoto(app, name, lensId, true);
                            if (isFatal(err)) {
                                fatal = name + ": " + err;
                                break outer;
                            }
                            if (!err.isEmpty()) {
                                android.util.Log.w(TAG, "retry " + name + " after: " + err);
                                sleep(1200);
                                err = sendOnePhoto(app, name, lensId, true);
                                if (isFatal(err)) {
                                    fatal = name + ": " + err;
                                    break outer;
                                }
                            }
                            if (err.isEmpty()) {
                                sent++;
                                android.util.Log.i(TAG, "photo sent to " + name);
                            } else {
                                errors.append(name).append(": ").append(err).append("; ");
                                android.util.Log.w(TAG, "photo failed for " + name + ": " + err);
                            }
                            int done = r * recipients.length + i + 1;
                            if (done < total) {
                                long wait = delayMs;
                                if (jitter) wait = delayMs / 2L + (long) (Math.random() * delayMs);
                                sleep(wait);
                            }
                        }
                    }
                    if (fatal != null) {
                        status = "Error: " + fatal;
                    } else if (sent > 0) {
                        success = true;
                        status = "Done: native camera sent " + sent + "/" + total + " photo Snap(s) with "
                                + lensLabel() + (errors.length() > 0 ? " · failed: " + errors : "");
                    } else {
                        status = "Error: photo Snap failed — " + errors;
                    }
                }
            } catch (Throwable t) {
                success = false;
                status = "Error: " + t.getClass().getSimpleName() + " " + (t.getMessage() == null ? "" : t.getMessage());
            } finally {
                releaseQuietly(screen);
                releaseQuietly(wake);
            }
            final boolean finalSuccess = success;
            final String finalStatus = status;
            main.post(() -> complete(finalSuccess, finalStatus, callback));
        }, "SnapTweaksPhotoAuto").start();
    }

    private static boolean isFatal(String err) {
        return err != null && (err.startsWith("Snapchat main screen did not open")
                || err.startsWith("chat list did not appear")
                || err.startsWith("recipient '"));
    }

    private static void complete(boolean success, String status, AutoSnapRunner.Callback callback) {
        running = false;
        try {
            android.util.Log.i(TAG, "run finished: " + status);
            Prefs.setString(Prefs.AUTO_LAST_STATUS, status);
            Prefs.setString(Prefs.AUTO_LAST_TIME, String.valueOf(System.currentTimeMillis()));
            Prefs.setString(Prefs.AUTO_LAST_RUN_DAY, new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date()));
        } catch (Throwable ignored) {
        }
        ui(() -> {
            Activity a = ModOverlay.getResumedActivity();
            if (a != null) {
                try {
                    a.setShowWhenLocked(false);
                } catch (Throwable ignored) {
                }
            }
            return null;
        });
        cleanupVirtual();
        if (callback != null) {
            try {
                callback.onFinished(success, status);
            } catch (Throwable ignored) {
            }
        }
    }

    // ---------------------------------------------------------------------------------------------
    // One photo Snap: launch chat list -> recipient reply camera -> lens -> capture -> send.
    // ---------------------------------------------------------------------------------------------

    private static String sendOnePhoto(Context app, String recipient, String lensId, boolean allowFreshLaunch) {
        long started = SystemClock.uptimeMillis();
        if (allowFreshLaunch) {
            launchMain(app);
        }
        Activity a = waitForMainActivity(26000L);
        if (a == null) return "Snapchat main screen did not open";
        if (!ensureChatList(16000L)) {
            // One recovery: bring the main task forward again and wait.
            launchMain(app);
            a = waitForMainActivity(15000L);
            if (a == null || !ensureChatList(14000L)) return "chat list did not appear";
        }
        android.util.Log.i(TAG, "chat list ready +" + (SystemClock.uptimeMillis() - started) + "ms");

        Point reply = findReplyButtonWithScroll(recipient);
        if (reply == null) return "recipient '" + recipient + "' not visible in chat list";
        android.util.Log.i(TAG, "reply button at " + reply.x + "," + reply.y);
        tapAt(reply.x, reply.y);

        if (!waitForReplyCamera(recipient, 12000L)) {
            return "Snapchat camera did not open for " + recipient;
        }
        android.util.Log.i(TAG, "reply camera open +" + (SystemClock.uptimeMillis() - started) + "ms");
        sleep(900);

        String lensErr = ensureLensActive(lensId, 16000L);
        if (lensErr != null) return lensErr;
        android.util.Log.i(TAG, "lens active +" + (SystemClock.uptimeMillis() - started) + "ms");
        sleep(1500);

        if (!tapDesc("Camera Capture", 8000L)) return "capture button not found";
        android.util.Log.i(TAG, "capture tapped +" + (SystemClock.uptimeMillis() - started) + "ms");

        if (!waitForPreview(recipient, 14000L)) return "camera preview did not appear";
        android.util.Log.i(TAG, "preview ready +" + (SystemClock.uptimeMillis() - started) + "ms");
        sleep(900);

        if (!tapSendButton(recipient)) return "send button for " + recipient + " not found";
        android.util.Log.i(TAG, "send tapped +" + (SystemClock.uptimeMillis() - started) + "ms");

        String after = waitForSendResult(recipient, 18000L);
        if (!after.isEmpty()) return after;
        android.util.Log.i(TAG, "send finished +" + (SystemClock.uptimeMillis() - started) + "ms");
        return "";
    }

    private static void launchMain(Context app) {
        if ("virtual".equals(engine())) {
            launchMainVirtual(app);
            return;
        }
        if ("stealth".equals(engine())) {
            launchMainStealth(app);
            return;
        }
        try {
            Intent launch = app.getPackageManager().getLaunchIntentForPackage(app.getPackageName());
            if (launch == null) {
                launch = new Intent(Intent.ACTION_MAIN);
                launch.addCategory(Intent.CATEGORY_LAUNCHER);
                launch.setClassName(app.getPackageName(), MAIN_ACTIVITY);
            }
            launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
            app.startActivity(launch);
            android.util.Log.i(TAG, "launch intent fired");
        } catch (Throwable t) {
            android.util.Log.w(TAG, "launch failed: " + t);
        }
    }

    /**
     * Invisible-window engine: launch the translucent MainActivity alias in its own task, then
     * zero the window alpha on resume (see onActivityResumed/applyInvisibleWindow). The activity
     * stays resumed and focused so Snapchat's camera/lens pipeline runs normally, while the
     * previous app remains visible through the transparent window.
     */
    private static void launchMainStealth(Context app) {
        try {
            cleanupVirtual();
            Intent launch = new Intent(Intent.ACTION_MAIN);
            launch.setClassName(app.getPackageName(), STEALTH_ALIAS_CLASS);
            launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK
                    | Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_MULTIPLE_TASK);
            app.startActivity(launch);
            android.util.Log.i(TAG, "stealth alias launch fired");
        } catch (Throwable t) {
            android.util.Log.w(TAG, "stealth launch failed: " + t);
        }
    }

    /** Runs on the main thread. Makes a Snapchat activity window invisible without pausing it. */
    static void applyInvisibleWindow(Activity activity) {
        if (activity == null || activity.getWindow() == null) return;
        try {
            android.view.WindowManager.LayoutParams lp = activity.getWindow().getAttributes();
            if (lp.alpha != 0f) {
                lp.alpha = 0f;
                activity.getWindow().setAttributes(lp);
                android.util.Log.i(TAG, "invisible window applied to " + activity.getClass().getSimpleName());
            }
        } catch (Throwable ignored) {
        }
    }

    /**
     * Virtual-display engine: create a private off-screen display backed by an ImageReader surface
     * and start Snapchat's MainActivity on it with FLAG_ACTIVITY_MULTIPLE_TASK, so Snapchat's own
     * camera UI (camera preview, lens renderer, preview screen, send button) runs off-screen.
     */
    private static void launchMainVirtual(Context app) {
        try {
            cleanupVirtual();
            DisplayManager dm = (DisplayManager) app.getSystemService(Context.DISPLAY_SERVICE);
            if (dm == null) {
                android.util.Log.w(TAG, "virtual display: no DisplayManager");
                return;
            }
            DisplayMetrics dmets = app.getResources().getDisplayMetrics();
            int w = Math.max(720, dmets.widthPixels);
            int h = Math.max(1280, dmets.heightPixels);
            int dpi = Math.max(320, dmets.densityDpi);
            HandlerThread ht = new HandlerThread("SnapTweaksVDisplay");
            ht.start();
            Handler vh = new Handler(ht.getLooper());
            ImageReader reader = ImageReader.newInstance(w, h, PixelFormat.RGBA_8888, 3);
            reader.setOnImageAvailableListener(r -> {
                try {
                    Image img = r.acquireLatestImage();
                    if (img != null) img.close();
                } catch (Throwable ignored) {
                }
            }, vh);
            VirtualDisplay vd = dm.createVirtualDisplay("SnapTweaksCamera", w, h, dpi, reader.getSurface(),
                    DisplayManager.VIRTUAL_DISPLAY_FLAG_OWN_CONTENT_ONLY, null, vh);
            if (vd == null) {
                android.util.Log.w(TAG, "virtual display: createVirtualDisplay returned null");
                try { reader.close(); } catch (Throwable ignored) {}
                ht.quitSafely();
                return;
            }
            virtualDisplay = vd;
            virtualReader = reader;
            virtualThread = ht;
            int displayId = vd.getDisplay().getDisplayId();
            // Put our own window on the virtual display first (Presentation is allowed on a
            // display we own); this makes our UID "present on display" for the launch check.
            Presentation pres = (Presentation) ui(() -> {
                try {
                    Presentation p = new Presentation(app, vd.getDisplay(), android.R.style.Theme_DeviceDefault);
                    View pv = new View(app);
                    pv.setBackgroundColor(Color.BLACK);
                    p.setContentView(pv);
                    p.show();
                    android.util.Log.i(TAG, "virtual presentation shown on display " + displayId);
                    return p;
                } catch (Throwable t) {
                    android.util.Log.w(TAG, "virtual presentation failed: " + t);
                    return null;
                }
            });
            if (pres != null) virtualPresentation = pres;
            ActivityOptions opts = ActivityOptions.makeBasic();
            opts.setLaunchDisplayId(displayId);
            Intent launch = app.getPackageManager().getLaunchIntentForPackage(app.getPackageName());
            if (launch == null) {
                launch = new Intent(Intent.ACTION_MAIN);
                launch.addCategory(Intent.CATEGORY_LAUNCHER);
                launch.setClassName(app.getPackageName(), MAIN_ACTIVITY);
            }
            launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_MULTIPLE_TASK);
            app.startActivity(launch, opts.toBundle());
            android.util.Log.i(TAG, "virtual display launch id=" + displayId + " " + w + "x" + h + "@" + dpi);
        } catch (Throwable t) {
            android.util.Log.w(TAG, "virtual launch failed: " + t);
        }
    }

    private static void cleanupVirtual() {
        try {
            Activity va = virtualActivity;
            virtualActivity = null;
            if (va != null) {
                ui(() -> {
                    try {
                        if (!va.isFinishing() && !va.isDestroyed()) va.finishAndRemoveTask();
                    } catch (Throwable ignored) {
                    }
                    return null;
                });
                sleep(300);
            }
        } catch (Throwable ignored) {
        }
        try {
            Presentation pres = virtualPresentation;
            virtualPresentation = null;
            if (pres != null) {
                ui(() -> {
                    try { pres.dismiss(); } catch (Throwable ignored) {}
                    return null;
                });
            }
        } catch (Throwable ignored) {
        }
        try {
            VirtualDisplay vd = virtualDisplay;
            virtualDisplay = null;
            if (vd != null) vd.release();
        } catch (Throwable ignored) {
        }
        try {
            ImageReader r = virtualReader;
            virtualReader = null;
            if (r != null) r.close();
        } catch (Throwable ignored) {
        }
        try {
            HandlerThread t = virtualThread;
            virtualThread = null;
            if (t != null) t.quitSafely();
        } catch (Throwable ignored) {
        }
    }

    private static Activity waitForMainActivity(long timeoutMs) {
        long deadline = SystemClock.uptimeMillis() + timeoutMs;
        while (SystemClock.uptimeMillis() < deadline) {
            Activity a = (Activity) ui(() -> {
                Activity r = ModOverlay.getResumedActivity();
                if (r == null || r.isFinishing() || r.isDestroyed()) return null;
                String cn = r.getClass().getName();
                if (cn.startsWith("fr.josselinonduty.snapchat.")) return null;
                if ("virtual".equals(engine())) {
                    VirtualDisplay vd = virtualDisplay;
                    if (vd == null) return null;
                    try {
                        int wantId = vd.getDisplay().getDisplayId();
                        if (r.getDisplay() == null || r.getDisplay().getDisplayId() != wantId) return null;
                    } catch (Throwable t) {
                        return null;
                    }
                }
                return r;
            });
            if (a != null) {
                if ("virtual".equals(engine()) || "stealth".equals(engine())) virtualActivity = a;
                if ("stealth".equals(engine())) {
                    final Activity target = a;
                    ui(() -> {
                        applyInvisibleWindow(target);
                        return null;
                    });
                }
                try {
                    a.setShowWhenLocked(true);
                } catch (Throwable ignored) {
                }
                return a;
            }
            sleep(250);
        }
        return null;
    }

    /**
     * Snapchat remembers the last main tab, so a fresh launch can land on Camera / Stories / Map.
     * Wait for the chat list; if a bottom-nav "Chat" item is on screen, tap it to switch back.
     */
    private static boolean ensureChatList(long timeoutMs) {
        long deadline = SystemClock.uptimeMillis() + timeoutMs;
        long lastNavTap = 0L;
        while (SystemClock.uptimeMillis() < deadline) {
            Integer state = (Integer) ui(() -> {
                List<Node> s = snap();
                Activity a = ModOverlay.getResumedActivity();
                int h = a == null ? 3120 : a.getResources().getDisplayMetrics().heightPixels;
                boolean navChat = false;
                for (Node n : s) {
                    if ("Camera Reply".equals(n.desc)) return 1;
                    String dt = norm(n.desc);
                    String tt = norm(n.text);
                    if ((dt.equals("chat") || tt.equals("chat")) && n.rect.top > h * 0.80f) navChat = true;
                }
                return navChat ? 2 : 0;
            });
            int st = state == null ? 0 : state;
            if (st == 1) return true;
            if (st == 2 && SystemClock.uptimeMillis() - lastNavTap > 2500L) {
                lastNavTap = SystemClock.uptimeMillis();
                Point p = (Point) ui(() -> {
                    Activity a = ModOverlay.getResumedActivity();
                    int h = a == null ? 3120 : a.getResources().getDisplayMetrics().heightPixels;
                    for (Node n : snap()) {
                        String dt = norm(n.desc);
                        String tt = norm(n.text);
                        if ((dt.equals("chat") || tt.equals("chat")) && n.rect.top > h * 0.80f) {
                            return new Point(n.rect.centerX(), n.rect.centerY());
                        }
                    }
                    return null;
                });
                if (p != null) {
                    android.util.Log.i(TAG, "tapping bottom Chat tab at " + p.x + "," + p.y);
                    tapAt(p.x, p.y);
                    sleep(1500);
                    continue;
                }
            }
            sleep(300);
        }
        return false;
    }

    private static boolean waitForReplyCamera(String recipient, long timeoutMs) {
        final String rec = norm(recipient);
        long deadline = SystemClock.uptimeMillis() + timeoutMs;
        while (SystemClock.uptimeMillis() < deadline) {
            Object r = ui(() -> {
                List<Node> s = snap();
                boolean camera = false;
                boolean recipientTop = false;
                for (Node n : s) {
                    if ("Camera Capture".equals(n.desc)) camera = true;
                    if (!n.text.isEmpty() && n.rect.top < 620 && nameMatches(norm(n.text), rec)) recipientTop = true;
                }
                return camera && recipientTop;
            });
            if (Boolean.TRUE.equals(r)) return true;
            sleep(300);
        }
        return false;
    }

    // ---------------------------------------------------------------------------------------------
    // Chat list recipient lookup.
    // ---------------------------------------------------------------------------------------------

    private static Point findReplyButtonWithScroll(String recipient) {
        final String rec = norm(recipient);
        // The chat list can resume mid-scroll (filter row hidden, top rows off-screen), so first
        // sweep back toward the top, checking each step, then sweep down through the list.
        for (int i = 0; i < 4; i++) {
            Point p = (Point) ui(() -> findReplyPoint(snap(), rec));
            if (p != null) return p;
            swipe(720f, 950f, 720f, 2380f, 280);
            sleep(650);
        }
        for (int swipes = 0; swipes <= 12; swipes++) {
            Point p = (Point) ui(() -> findReplyPoint(snap(), rec));
            if (p != null) return p;
            if (swipes == 12) break;
            swipe(720f, 2360f, 720f, 880f, 280);
            sleep(750);
        }
        return null;
    }

    private static Point findReplyPoint(List<Node> s, String rec) {
        Node bestReply = null;
        int bestDy = 280;
        for (Node name : s) {
            if (name.text.isEmpty() || !nameMatches(norm(name.text), rec)) continue;
            int ncy = name.rect.centerY();
            for (Node cr : s) {
                if (cr.desc.isEmpty() || !cr.desc.toLowerCase(Locale.ROOT).contains("camera reply")) continue;
                int dy = Math.abs(cr.rect.centerY() - ncy);
                if (dy < bestDy) {
                    bestDy = dy;
                    bestReply = cr;
                }
            }
            if (bestReply != null) break;
        }
        if (bestReply == null) return null;
        return new Point(bestReply.rect.centerX(), bestReply.rect.centerY());
    }

    // ---------------------------------------------------------------------------------------------
    // Lens selection: prefers "Recents" (STREAK stays first because every run uses it), then taps
    // the lens tile matching its content description, with carousel swipes as a fallback.
    // ---------------------------------------------------------------------------------------------

    private static String ensureLensActive(String lensId, long timeoutMs) {
        long deadline = SystemClock.uptimeMillis() + timeoutMs;
        boolean recentsTapped = false;
        long recentsTapAt = 0L;
        int leftSwipes = 0;
        int rightSwipes = 0;
        long lastSwipeAt = 0L;
        int tapCount = 0;
        while (SystemClock.uptimeMillis() < deadline) {
            LensState st = (LensState) ui(() -> inspectLens(lensId));
            if (st.mode == 1) {
                // Enlarged/centred tile = active lens.
                sleep(500);
                LensState confirm = (LensState) ui(() -> inspectLens(lensId));
                if (confirm.mode == 1) return null;
                continue;
            }
            if (st.mode == 2 && st.point != null) {
                if (tapCount < 4) {
                    tapCount++;
                    tapAt(st.point.x, st.point.y);
                    sleep(1800);
                    continue;
                }
            }
            if (!recentsTapped && st.mode == 3 && st.point != null) {
                recentsTapped = true;
                recentsTapAt = SystemClock.uptimeMillis();
                tapAt(st.point.x, st.point.y);
                android.util.Log.i(TAG, "tapped Recents lens category");
                sleep(2200);
                continue;
            }
            long now = SystemClock.uptimeMillis();
            if (recentsTapped && now - recentsTapAt > 2200L && now - lastSwipeAt > 900L) {
                // Sweep the Recents carousel left to reveal more lenses, then sweep back right.
                if (leftSwipes < 3) {
                    leftSwipes++;
                    lastSwipeAt = now;
                    swipe(1240f, 2490f, 360f, 2490f, 260);
                    sleep(700);
                    continue;
                }
                if (rightSwipes < 3 && leftSwipes >= 3) {
                    rightSwipes++;
                    lastSwipeAt = now;
                    swipe(360f, 2490f, 1240f, 2490f, 260);
                    sleep(700);
                    continue;
                }
            }
            sleep(350);
        }
        LensState last = (LensState) ui(() -> inspectLens(lensId));
        return "lens " + lensId + " not active (state=" + (last == null ? -1 : last.mode) + ")";
    }

    private static LensState inspectLens(String lensId) {
        Activity a = ModOverlay.getResumedActivity();
        List<Node> s = snap();
        int screenW = a == null ? 1440 : a.getResources().getDisplayMetrics().widthPixels;
        Node tile = null;
        Node recents = null;
        boolean anyLensTile = false;
        for (Node n : s) {
            if (!n.desc.isEmpty()) {
                if (n.desc.startsWith(lensId)) {
                    if (n.rect.width() >= 250 && Math.abs(n.rect.centerX() - screenW / 2) <= screenW * 0.14f) {
                        return new LensState(1, null);
                    }
                    if (n.rect.width() >= 40 && tile == null) tile = n;
                }
                if (n.desc.contains(":")) anyLensTile = true;
                String dl = n.desc.toLowerCase(Locale.ROOT);
                if ((dl.equals("recent") || dl.equals("recents")) && n.rect.top > 2600) recents = n;
            }
        }
        if (tile != null) return new LensState(2, new Point(tile.rect.centerX(), tile.rect.centerY()));
        if (recents != null) return new LensState(3, new Point(recents.rect.centerX(), recents.rect.centerY()));
        return new LensState(anyLensTile ? 4 : 0, null);
    }

    private static final class LensState {
        final int mode; // 0 none/loading, 1 active, 2 tile, 3 recents tab, 4 carousel tiles but not lens
        final Point point;

        LensState(int mode, Point point) {
            this.mode = mode;
            this.point = point;
        }
    }

    // ---------------------------------------------------------------------------------------------
    // Capture / preview / send.
    // ---------------------------------------------------------------------------------------------

    private static boolean tapDesc(String desc, long timeoutMs) {
        long deadline = SystemClock.uptimeMillis() + timeoutMs;
        while (SystemClock.uptimeMillis() < deadline) {
            Point p = (Point) ui(() -> {
                for (Node n : snap()) {
                    if (desc.equals(n.desc)) return new Point(n.rect.centerX(), n.rect.centerY());
                }
                return null;
            });
            if (p != null) {
                return tapAt(p.x, p.y);
            }
            sleep(250);
        }
        return false;
    }

    private static boolean hasDesc(String desc, long timeoutMs) {
        Object r = ui(() -> {
            for (Node n : snap()) {
                if (desc.equals(n.desc)) return Boolean.TRUE;
            }
            return Boolean.FALSE;
        });
        return Boolean.TRUE.equals(r);
    }

    private static boolean hasTextExact(String text, long timeoutMs) {
        Object r = ui(() -> {
            String want = norm(text);
            for (Node n : snap()) {
                if (!n.text.isEmpty() && norm(n.text).equals(want)) return Boolean.TRUE;
            }
            return Boolean.FALSE;
        });
        return Boolean.TRUE.equals(r);
    }

    private static boolean waitForPreview(String recipient, long timeoutMs) {
        final String rec = norm(recipient);
        long deadline = SystemClock.uptimeMillis() + timeoutMs;
        while (SystemClock.uptimeMillis() < deadline) {
            Object r = ui(() -> {
                List<Node> s = snap();
                boolean discard = false;
                boolean sendLabel = false;
                for (Node n : s) {
                    if ("Discard".equalsIgnoreCase(n.desc)) discard = true;
                    if (!n.text.isEmpty() && isSendLabel(n, rec)) sendLabel = true;
                }
                return discard && sendLabel;
            });
            if (Boolean.TRUE.equals(r)) return true;
            sleep(300);
        }
        return false;
    }

    private static boolean isSendLabel(Node n, String recNorm) {
        String label = norm(n.text);
        if (label.isEmpty()) return false;
        if (label.startsWith("+") || label.contains("friends")) return false;
        if (label.equals("stories") || label.equals("send to") || label.equals("send") || label.equals("save snap")
                || label.equals("discard") || label.equals("original lens")) return false;
        if (!nameMatches(label, recNorm)) return false;
        Activity a = ModOverlay.getResumedActivity();
        int h = a == null ? 3120 : a.getResources().getDisplayMetrics().heightPixels;
        return n.rect.centerY() > h * 0.72f;
    }

    private static boolean tapSendButton(String recipient) {
        final String rec = norm(recipient);
        Point p = (Point) ui(() -> {
            for (Node n : snap()) {
                if (!n.text.isEmpty() && isSendLabel(n, rec)) {
                    return new Point(n.rect.centerX(), n.rect.centerY());
                }
            }
            return null;
        });
        if (p == null) return false;
        return tapAt(p.x, p.y);
    }

    /** Waits for the preview to close and returns "" on success or an error string. */
    private static String waitForSendResult(String recipient, long timeoutMs) {
        final String rec = norm(recipient);
        long deadline = SystemClock.uptimeMillis() + timeoutMs;
        boolean chatBack = false;
        while (SystemClock.uptimeMillis() < deadline) {
            Object r = ui(() -> {
                List<Node> s = snap();
                boolean preview = false;
                boolean chat = false;
                for (Node n : s) {
                    if ("Discard".equalsIgnoreCase(n.desc)) preview = true;
                    if ("Camera Reply".equals(n.desc)) chat = true;
                }
                return preview ? "preview" : (chat ? "chat" : "other");
            });
            if ("chat".equals(r)) {
                chatBack = true;
                break;
            }
            sleep(300);
        }
        if (!chatBack) return "send did not complete (preview still open)";

        // Delivery proof: the recipient's chat row should flip to "Delivered just now" / "Sent just now".
        long proofDeadline = SystemClock.uptimeMillis() + 7000L;
        boolean rowSeen = false;
        while (SystemClock.uptimeMillis() < proofDeadline) {
            Object r = ui(() -> {
                List<Node> s = snap();
                Node nameNode = null;
                for (Node n : s) {
                    if (!n.text.isEmpty() && nameMatches(norm(n.text), rec)) {
                        nameNode = n;
                        break;
                    }
                }
                if (nameNode == null) return "norow";
                int top = nameNode.rect.top;
                for (Node n : s) {
                    if (n.text.isEmpty()) continue;
                    if (n.rect.top < top || n.rect.top > top + 330) continue;
                    String t = norm(n.text);
                    if (t.contains("failed") || t.contains("couldn't send") || t.contains("could not send")) {
                        return "failed:" + t;
                    }
                    if ((t.contains("delivered") || t.contains("sent")) && t.contains("now")) {
                        return "ok";
                    }
                }
                return "waiting";
            });
            if ("ok".equals(r)) {
                android.util.Log.i(TAG, "delivery proof: Delivered/Sent just now");
                return "";
            }
            if (r instanceof String && ((String) r).startsWith("failed:")) {
                return "Snapchat reported send failed";
            }
            if ("waiting".equals(r)) rowSeen = true;
            sleep(350);
        }
        if (rowSeen) {
            android.util.Log.i(TAG, "chat row visible but delivery label not seen; preview closed cleanly");
        }
        // Recipient row scrolled out of view or status label lagging: preview closed cleanly.
        return "";
    }

    // ---------------------------------------------------------------------------------------------
    // View tree snapshot + touch synthesis (all on main thread).
    // ---------------------------------------------------------------------------------------------

    private static final class Node {
        final String text;
        final String desc;
        final Rect rect;
        final boolean clickable;

        Node(String text, String desc, Rect rect, boolean clickable) {
            this.text = text;
            this.desc = desc;
            this.rect = rect;
            this.clickable = clickable;
        }
    }

    private static List<Node> snap() {
        List<Node> out = new ArrayList<>();
        Activity a = ModOverlay.getResumedActivity();
        if (a == null || a.getWindow() == null) return out;
        View decor = a.getWindow().getDecorView();
        collectNodes(decor, out, 0);
        return out;
    }

    private static void collectNodes(View v, List<Node> out, int depth) {
        if (v == null || depth > 90) return;
        if (v.getVisibility() != View.VISIBLE || !v.isShown()) return;
        String text = v instanceof TextView ? String.valueOf(((TextView) v).getText()) : "";
        CharSequence cd = v.getContentDescription();
        String desc = cd == null ? "" : cd.toString();
        if (!text.isEmpty() || !desc.isEmpty()) {
            Rect r = new Rect();
            if (v.getGlobalVisibleRect(r) && r.width() > 4 && r.height() > 4) {
                out.add(new Node(text, desc, r, v.isClickable()));
            }
        }
        if (isStackDrawLayout(v)) {
            collectStackDrawNodes(v, out);
        }
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            int n = Math.min(g.getChildCount(), 1200);
            for (int i = 0; i < n; i++) collectNodes(g.getChildAt(i), out, depth + 1);
        }
    }

    // ---------------------------------------------------------------------------------------------
    // StackDrawLayout introspection: chat-list rows are drawn as a tree of drawables (mp20/sp20/
    // q7r/j321) inside a single custom View, so the regular View tree only sees one big canvas.
    // We walk that drawable tree by reflection to recover the same text/description/bounds that
    // Snapchat's accessibility helper exposes to uiautomator, then tap by screen coordinates.
    // ---------------------------------------------------------------------------------------------

    private static final java.util.Map<Class<?>, Boolean> stackLayoutCache = new java.util.concurrent.ConcurrentHashMap<>();
    private static final java.util.Map<String, java.lang.reflect.Field> fieldCache = new java.util.concurrent.ConcurrentHashMap<>();
    private static final java.util.Map<Class<?>, java.lang.reflect.Method> stackRootMethodCache = new java.util.concurrent.ConcurrentHashMap<>();

    private static boolean isStackDrawLayout(View v) {
        Class<?> c = v.getClass();
        Boolean cached = stackLayoutCache.get(c);
        if (cached != null) return cached;
        boolean found = false;
        for (Class<?> k = c; k != null; k = k.getSuperclass()) {
            if ("com.snap.ui.view.stackdraw.StackDrawLayout".equals(k.getName())) {
                found = true;
                break;
            }
        }
        stackLayoutCache.put(c, found);
        return found;
    }

    private static java.lang.reflect.Field cachedField(Class<?> c, String name) {
        String key = c.getName() + "#" + name;
        java.lang.reflect.Field hit = fieldCache.get(key);
        if (hit != null) return hit;
        for (Class<?> k = c; k != null; k = k.getSuperclass()) {
            try {
                java.lang.reflect.Field f = k.getDeclaredField(name);
                f.setAccessible(true);
                fieldCache.put(key, f);
                return f;
            } catch (NoSuchFieldException ignored) {
            } catch (Throwable ignored) {
                break;
            }
        }
        return null;
    }

    private static void collectStackDrawNodes(View stackView, List<Node> out) {
        try {
            java.lang.reflect.Method vMethod = stackRootMethodCache.get(stackView.getClass());
            if (vMethod == null) {
                vMethod = stackView.getClass().getMethod("v");
                vMethod.setAccessible(true);
                stackRootMethodCache.put(stackView.getClass(), vMethod);
            }
            Object root = vMethod.invoke(stackView);
            if (root == null) return;
            int[] loc = new int[2];
            stackView.getLocationOnScreen(loc);
            int originX = loc[0] + stackView.getPaddingLeft();
            int originY = loc[1] + stackView.getPaddingTop();
            collectDrawable(root, originX, originY, out, 0);
        } catch (Throwable ignored) {
        }
    }

    private static void collectDrawable(Object d, int originX, int originY, List<Node> out, int depth) {
        if (d == null || depth > 14) return;
        try {
            Class<?> c = d.getClass();
            Rect bounds = null;
            java.lang.reflect.Method getBounds = null;
            for (Class<?> k = c; k != null; k = k.getSuperclass()) {
                try {
                    getBounds = k.getDeclaredMethod("getBounds");
                    break;
                } catch (NoSuchMethodException ignored) {
                }
            }
            if (getBounds == null) return;
            getBounds.setAccessible(true);
            Object b = getBounds.invoke(d);
            if (b instanceof Rect) bounds = new Rect((Rect) b);
            if (bounds == null) return;

            java.lang.reflect.Field fDesc = cachedField(c, "n0");
            String desc = "";
            if (fDesc != null) {
                Object o = fDesc.get(d);
                if (o instanceof CharSequence) desc = o.toString();
            }
            if (desc.isEmpty()) {
                // Some drawables only expose contentDescription via the public getter.
                try {
                    java.lang.reflect.Method m = c.getMethod("getContentDescription");
                    Object o = m.invoke(d);
                    if (o instanceof CharSequence) desc = o.toString();
                } catch (Throwable ignored) {
                }
            }
            String text = "";
            java.lang.reflect.Field fText = cachedField(c, "G0");
            if (fText != null) {
                Object o = fText.get(d);
                if (o instanceof CharSequence) text = o.toString();
            }
            if (!text.isEmpty() || !desc.isEmpty()) {
                Rect screen = new Rect(originX + bounds.left, originY + bounds.top,
                        originX + bounds.right, originY + bounds.bottom);
                if (screen.width() > 4 && screen.height() > 4) {
                    out.add(new Node(text, desc, screen, false));
                }
            }
            java.lang.reflect.Field fKids = cachedField(c, "D0");
            if (fKids != null) {
                Object kids = fKids.get(d);
                if (kids instanceof List) {
                    List<?> list = (List<?>) kids;
                    int n = Math.min(list.size(), 400);
                    for (int i = 0; i < n; i++) collectDrawable(list.get(i), originX, originY, out, depth + 1);
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private interface UiCall {
        Object get() throws Throwable;
    }

    private static Object ui(UiCall call) {
        if (Looper.myLooper() == Looper.getMainLooper()) {
            try {
                return call.get();
            } catch (Throwable t) {
                return null;
            }
        }
        final CountDownLatch latch = new CountDownLatch(1);
        final Object[] box = new Object[1];
        main.post(() -> {
            try {
                box[0] = call.get();
            } catch (Throwable ignored) {
            } finally {
                latch.countDown();
            }
        });
        try {
            if (!latch.await(6000L, TimeUnit.MILLISECONDS)) return null;
        } catch (InterruptedException ignored) {
            Thread.currentThread().interrupt();
            return null;
        }
        return box[0];
    }

    private static boolean tapAt(final float screenX, final float screenY) {
        Object r = ui(() -> {
            Activity a = ModOverlay.getResumedActivity();
            if (a == null || a.getWindow() == null) return Boolean.FALSE;
            View decor = a.getWindow().getDecorView();
            int[] loc = new int[2];
            decor.getLocationOnScreen(loc);
            float x = screenX - loc[0];
            float y = screenY - loc[1];
            long downTime = SystemClock.uptimeMillis();
            MotionEvent down = MotionEvent.obtain(downTime, downTime, MotionEvent.ACTION_DOWN, x, y, 0);
            down.setSource(InputDevice.SOURCE_TOUCHSCREEN);
            decor.dispatchTouchEvent(down);
            down.recycle();
            SystemClock.sleep(65);
            long upTime = SystemClock.uptimeMillis();
            MotionEvent up = MotionEvent.obtain(downTime, upTime, MotionEvent.ACTION_UP, x, y, 0);
            up.setSource(InputDevice.SOURCE_TOUCHSCREEN);
            boolean ok = decor.dispatchTouchEvent(up);
            up.recycle();
            return ok;
        });
        return Boolean.TRUE.equals(r);
    }

    private static void swipe(final float x1, final float y1, final float x2, final float y2, final int durationMs) {
        ui(() -> {
            Activity a = ModOverlay.getResumedActivity();
            if (a == null || a.getWindow() == null) return null;
            View decor = a.getWindow().getDecorView();
            int[] loc = new int[2];
            decor.getLocationOnScreen(loc);
            float sx = x1 - loc[0], sy = y1 - loc[1], ex = x2 - loc[0], ey = y2 - loc[1];
            long downTime = SystemClock.uptimeMillis();
            MotionEvent down = MotionEvent.obtain(downTime, downTime, MotionEvent.ACTION_DOWN, sx, sy, 0);
            down.setSource(InputDevice.SOURCE_TOUCHSCREEN);
            decor.dispatchTouchEvent(down);
            down.recycle();
            int steps = 10;
            for (int i = 1; i <= steps; i++) {
                SystemClock.sleep(Math.max(12, durationMs / steps));
                float f = i / (float) steps;
                float x = sx + (ex - sx) * f;
                float y = sy + (ey - sy) * f;
                MotionEvent move = MotionEvent.obtain(downTime, SystemClock.uptimeMillis(), MotionEvent.ACTION_MOVE, x, y, 0);
                move.setSource(InputDevice.SOURCE_TOUCHSCREEN);
                decor.dispatchTouchEvent(move);
                move.recycle();
            }
            MotionEvent up = MotionEvent.obtain(downTime, SystemClock.uptimeMillis(), MotionEvent.ACTION_UP, ex, ey, 0);
            up.setSource(InputDevice.SOURCE_TOUCHSCREEN);
            decor.dispatchTouchEvent(up);
            up.recycle();
            return null;
        });
    }

    private static boolean waitFor(UiCall cond, long timeoutMs, long intervalMs) {
        long deadline = SystemClock.uptimeMillis() + timeoutMs;
        while (SystemClock.uptimeMillis() < deadline) {
            Object r = ui(cond);
            if (Boolean.TRUE.equals(r)) return true;
            sleep(intervalMs);
        }
        return false;
    }

    // ---------------------------------------------------------------------------------------------
    // Text matching / wake locks.
    // ---------------------------------------------------------------------------------------------

    private static String norm(String s) {
        if (s == null) return "";
        StringBuilder b = new StringBuilder(s.length());
        boolean pendingSpace = false;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (Character.isWhitespace(c) || c == '\u00A0') {
                if (b.length() > 0) pendingSpace = true;
            } else {
                if (pendingSpace) {
                    b.append(' ');
                    pendingSpace = false;
                }
                b.append(Character.toLowerCase(c));
            }
        }
        return b.toString();
    }

    /** True when label equals the recipient name or is a leading part of it (e.g. first name). */
    private static boolean nameMatches(String labelNorm, String recNorm) {
        if (labelNorm.isEmpty() || recNorm.isEmpty()) return false;
        if (labelNorm.equals(recNorm)) return true;
        if (labelNorm.length() >= 3 && recNorm.startsWith(labelNorm + " ")) return true;
        // Recipient pref may be a short form ("Ffytr55") while the chat row shows the full name
        // ("Ffytr55 Санько").
        return recNorm.length() >= 3 && labelNorm.startsWith(recNorm + " ");
    }

    private static void sleep(long ms) {
        try {
            Thread.sleep(Math.max(0L, ms));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private static PowerManager.WakeLock acquireWake(Context app, int flags, String tag) {
        try {
            PowerManager pm = (PowerManager) app.getSystemService(Context.POWER_SERVICE);
            if (pm == null) return null;
            PowerManager.WakeLock lock = pm.newWakeLock(flags, tag);
            lock.setReferenceCounted(false);
            lock.acquire(5L * 60L * 1000L);
            return lock;
        } catch (Throwable t) {
            return null;
        }
    }

    @SuppressWarnings("deprecation")
    private static PowerManager.WakeLock acquireScreenWake(Context app) {
        try {
            PowerManager pm = (PowerManager) app.getSystemService(Context.POWER_SERVICE);
            if (pm == null) return null;
            if (pm.isInteractive()) return null;
            PowerManager.WakeLock lock = pm.newWakeLock(
                    PowerManager.FULL_WAKE_LOCK | PowerManager.ACQUIRE_CAUSES_WAKEUP | PowerManager.ON_AFTER_RELEASE,
                    "SnapTweaks:PhotoSnapScreen");
            lock.setReferenceCounted(false);
            lock.acquire(90L * 1000L);
            return lock;
        } catch (Throwable t) {
            return null;
        }
    }

    private static void releaseQuietly(PowerManager.WakeLock lock) {
        try {
            if (lock != null && lock.isHeld()) lock.release();
        } catch (Throwable ignored) {
        }
    }

    /** Hook called from ModOverlay.onActivityResumed while automation runs. */
    public static void onActivityResumed(Activity activity) {
        if (!running || activity == null) return;
        if ("stealth".equals(engine())) {
            applyInvisibleWindow(activity);
        }
        try {
            KeyguardManager km = (KeyguardManager) activity.getSystemService(Context.KEYGUARD_SERVICE);
            if (km != null && km.isKeyguardLocked()) {
                activity.setShowWhenLocked(true);
            }
        } catch (Throwable ignored) {
        }
    }
}
