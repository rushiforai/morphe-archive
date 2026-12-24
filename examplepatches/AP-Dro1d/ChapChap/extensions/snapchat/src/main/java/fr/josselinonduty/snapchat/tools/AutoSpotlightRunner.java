package fr.josselinonduty.snapchat.tools;

import android.app.Activity;
import android.app.ActivityOptions;
import android.app.Presentation;
import android.graphics.PixelFormat;
import android.hardware.display.DisplayManager;
import android.hardware.display.VirtualDisplay;
import android.media.Image;
import android.media.ImageReader;
import android.media.MediaMetadataRetriever;
import android.media.MediaScannerConnection;
import android.os.HandlerThread;
import android.app.KeyguardManager;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.os.PowerManager;
import android.os.SystemClock;
import android.provider.MediaStore;
import android.provider.Settings;
import android.service.notification.StatusBarNotification;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.InputDevice;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.PixelCopy;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Checkable;
import android.widget.CompoundButton;
import android.widget.TextView;
import android.view.Window;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;

import org.json.JSONArray;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import fr.josselinonduty.snapchat.ModOverlay;
import fr.josselinonduty.snapchat.Prefs;
import fr.josselinonduty.snapchat.vault.MediaVault;

/**
 * Auto Spotlight: background-only loop that reads the public /spotlight trending rail, downloads
 * the newest unseen video + description, writes it into MediaStore Camera Roll, then drives
 * Snapchat's own Spotlight upload UI inside an invisible window:
 *
 * Spotlight tab -> top-right upload -> Camera Roll newest tile -> Next -> Next ->
 * description -> Done -> turn OFF "Share to Story" -> Post -> dismiss share sheet.
 *
 * No WebView, no site upload, no visible Snapchat UI.
 */
public final class AutoSpotlightRunner {
    private static final String TAG = "SnapTweaksAutoSpotlight";
    private static final String STEALTH_ALIAS_CLASS = "fr.josselinonduty.snapchat.ui.StealthMainAlias";
    private static final float BASE_W = 1440f;
    private static final float BASE_H = 3120f;
    private static final int MAX_DESC = 160;
    private static final int MAX_SEEN = 250;
    private static final int MAX_LOG = 24;
    private static final int MAX_VIDEO_BYTES = 80 * 1024 * 1024;

    private static volatile boolean running = false;
    private static volatile boolean keptOpenForReview = false;
    private static volatile boolean stealthLaunched = false;
    private static volatile Activity preLaunchActivity = null;
    private static volatile Activity stealthActivity = null;
    private static volatile VirtualDisplay stealthVd = null;
    private static volatile ImageReader stealthReader = null;
    private static volatile HandlerThread stealthThread = null;
    private static volatile Presentation stealthPresentation = null;
    private static volatile int stealthDisplayId = -1;
    private static volatile boolean stealthOnVirtual = false;
    private static volatile boolean bootstrapMode = false;
    private static final Handler main = new Handler(Looper.getMainLooper());
    private static final Set<String> seenCache = new HashSet<>();

    private AutoSpotlightRunner() {}

    public static boolean isRunning() {
        return running;
    }

    /** Manual / default entry point: foreground guard is left to the caller. */
    public static void run(Context context, AutoSnapRunner.Callback callback) {
        run(context, callback, false);
    }

    /**
     * backgroundOnly=true (alarm loop): skip when Snapchat is actively in the foreground so the
     * loop never launches its invisible window over (or finishes) the user's session. Only a
     * PARTIAL_WAKE_LOCK is held so the CPU finishes the job; the physical display is never woken
     * (the upload runs on a private off-screen VirtualDisplay). The stealth task is only finished
     * when this run actually launched it.
     */
    public static void run(Context context, AutoSnapRunner.Callback callback, boolean backgroundOnly) {
        if (context == null) return;
        final Context app = context.getApplicationContext();
        Prefs.init(app);
        if (running) {
            if (callback != null) callback.onFinished(false, "Auto Spotlight is already running");
            return;
        }
        running = true;
        stealthLaunched = false;
        keptOpenForReview = false;
        preLaunchActivity = null;
        new Thread(() -> {
            boolean success = false;
            String status;
            PowerManager.WakeLock wake = null;
            MediaVault.setAutoSaveSuspended(true);
            try {
                wake = acquireWake(app, PowerManager.PARTIAL_WAKE_LOCK, "SnapTweaks:AutoSpotlight");
                status = runOnce(app, backgroundOnly);
                success = status.startsWith("Done");
            } catch (Throwable t) {
                status = "Error: " + t.getClass().getSimpleName() + " " + (t.getMessage() == null ? "" : t.getMessage());
                Log.w(TAG, "run failed", t);
            } finally {
                MediaVault.setAutoSaveSuspended(false);
                if (stealthLaunched && !keptOpenForReview) finishStealthTask();
                stealthLaunched = false;
                preLaunchActivity = null;
                releaseQuietly(wake);
            }
            record(app, status);
            final boolean fs = success;
            final String st = status;
            main.post(() -> complete(fs, st, callback));
        }, "SnapTweaksAutoSpotlight").start();
    }

    private static void complete(boolean success, String status, AutoSnapRunner.Callback callback) {
        running = false;
        if (callback != null) {
            try {
                callback.onFinished(success, status);
            } catch (Throwable ignored) {
            }
        }
    }

    private static String runOnce(Context app, boolean backgroundOnly) {
        if (backgroundOnly) {
            try {
                PowerManager pm = (PowerManager) app.getSystemService(Context.POWER_SERVICE);
                boolean interactive = pm != null && pm.isInteractive();
                if (!interactive) {
                    if (Build.VERSION.SDK_INT >= 36) {
                        // Android 16+ blocks activity launches onto app-owned VirtualDisplays and
                        // pauses default-display activities while the screen is off; return Idle
                        // so the loop never wakes the screen or shows a black window.
                        return "Idle: screen is off; waiting for next cycle";
                    }
                } else {
                    KeyguardManager km = (KeyguardManager) app.getSystemService(Context.KEYGUARD_SERVICE);
                    if (km != null && km.isKeyguardLocked()) {
                        return "Idle: device locked; waiting for next cycle";
                    }
                    Activity cur = ModOverlay.getResumedActivity();
                    if (cur == null || !cur.getClass().getName().startsWith("fr.josselinonduty.snapchat.")) {
                        return "Idle: Snapchat is in the foreground; waiting for next cycle";
                    }
                    if (Build.VERSION.SDK_INT >= 36) {
                        // Physical fallback would replace the user's display with a blank task;
                        // never do that from the background loop on Android 16+.
                        return "Idle: display in use; background loop skipped on Android 16+";
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        updateStatus("Running: fetching trending Spotlight videos…");
        List<SpotlightTrends.Item> items;
        try {
            items = SpotlightTrends.fetchNewest(40);
        } catch (Throwable t) {
            return "Error: trending fetch failed — " + flatten(t);
        }
        if (items.isEmpty()) return "Error: no trending items parsed from snapchat.com/spotlight";

        Set<String> seen = loadSeen();
        seenCache.clear();
        seenCache.addAll(seen);
        SpotlightTrends.Item candidate = null;
        List<String> skippedNoDesc = new ArrayList<>();
        int filteredOut = 0;
        String filterReason = "";
        String matchReason = "";
        for (SpotlightTrends.Item it : items) {
            if (it.videoUrl.isEmpty() || it.id.isEmpty()) continue;
            if (seen.contains(it.id) || (!it.snapId.isEmpty() && seen.contains(it.snapId))) continue;
            if (!it.hasDescription()) {
                skippedNoDesc.add(it.id);
                continue;
            }
            AutoSpotlightFilter.Evaluation evaluation = AutoSpotlightFilter.evaluate(it);
            if (!evaluation.allowed) {
                filteredOut++;
                if (filterReason.isEmpty()) filterReason = evaluation.reason;
                continue;
            }
            candidate = it;
            matchReason = evaluation.reason;
            break;
        }
        if (candidate == null) {
            for (String id : skippedNoDesc) seenCache.add(id);
            saveSeen(seenCache);
            if (filteredOut > 0) {
                return "Idle: no new trending video matched content filter (" + items.size()
                        + " scanned, " + filteredOut + " filtered out"
                        + (filterReason.isEmpty() ? "" : ", e.g. " + filterReason) + ")";
            }
            return "Idle: no new trending video with a description (" + items.size() + " items scanned)";
        }
        Log.i(TAG, "filter matched " + candidate.id + " (" + matchReason + ")");

        String description = cleanDescription(candidate.caption);
        if (description.isEmpty()) {
            seenCache.add(candidate.id);
            saveSeen(seenCache);
            return "Idle: newest caption was empty";
        }
        updateStatus("Downloading " + candidate.displayName() + "…");
        File outDir = storageDir(app);
        if (!outDir.exists() && !outDir.mkdirs()) {
            return "Error: could not create " + outDir.getAbsolutePath();
        }
        File video = new File(outDir, safeName(candidate.id) + ".mp4");
        boolean gotClean = false;
        String cleanUrl = SpotlightTrends.cleanVideoUrl(candidate.videoUrl);
        if (cleanUrl != null) {
            try {
                downloadToFile(cleanUrl, video);
                if (isMp4(video)) {
                    gotClean = true;
                    Log.i(TAG, "clean variant ok (no watermark) " + cleanUrl.substring(Math.max(0, cleanUrl.length() - 60)));
                } else {
                    Log.w(TAG, "clean variant was not a valid mp4, falling back to original");
                    //noinspection ResultOfMethodCallIgnored
                    video.delete();
                }
            } catch (Throwable t) {
                Log.w(TAG, "clean variant unavailable (" + flatten(t) + "), falling back to original");
                try {
                    //noinspection ResultOfMethodCallIgnored
                    video.delete();
                } catch (Throwable ignored) {
                }
            }
        }
        if (!gotClean) {
            try {
                downloadToFile(candidate.videoUrl, video);
                Log.i(TAG, "using original rendition (may contain Snapchat watermark)");
            } catch (Throwable t) {
                try {
                    //noinspection ResultOfMethodCallIgnored
                    video.delete();
                } catch (Throwable ignored) {
                }
                return "Error: video download failed — " + flatten(t);
            }
        }
        if (video.length() < 1024L) {
            try {
                //noinspection ResultOfMethodCallIgnored
                video.delete();
            } catch (Throwable ignored) {
            }
            return "Error: downloaded video too small (" + video.length() + " B)";
        }
        try {
            writeText(new File(outDir, safeName(candidate.id) + ".txt"), description);
        } catch (Throwable ignored) {
        }

        Uri mediaUri = null;
        boolean cancelled = false;
        try {
            updateStatus("Adding to Camera Roll and opening Spotlight upload…");
            mediaUri = insertIntoCameraRoll(app, video);
            if (mediaUri == null) return "Error: could not insert video into Camera Roll";
            sleep(1500L);
            if (!Settings.canDrawOverlays(app)) {
                // Don't refuse pre-emptively: try the stealth launch, and only report the
                // overlay permission when Android actually blocks the background activity.
                Log.w(TAG, "overlay permission missing; attempting stealth launch anyway");
            }
            String err = uploadViaUi(app, description, !backgroundOnly);
            if ("CANCELLED_AUDIENCE".equals(err)) {
                cancelled = true;
                keptOpenForReview = true;
                return "Cancelled at audience check: post left unsent with the same media in Snapchat";
            }
            if (!err.isEmpty()) return "Error: " + err;
            seenCache.add(candidate.id);
            if (!candidate.snapId.isEmpty()) seenCache.add(candidate.snapId);
            saveSeen(seenCache);
            Prefs.setString(Prefs.AUTO_SPOTLIGHT_LAST_ID, candidate.id);
            Prefs.setString(Prefs.AUTO_SPOTLIGHT_LAST_TITLE, candidate.displayName());
            Prefs.setString(Prefs.AUTO_SPOTLIGHT_LAST_DESC, description);
            Prefs.setInt(Prefs.AUTO_SPOTLIGHT_COUNT, Prefs.getInt(Prefs.AUTO_SPOTLIGHT_COUNT, 0) + 1);
            pruneDir(outDir, 8);
            String shortDesc = description.length() > 48 ? description.substring(0, 48) + "…" : description;
            return "Done: posted " + candidate.displayName() + " — " + shortDesc;
        } catch (Throwable t) {
            return "Error: " + flatten(t);
        } finally {
            if (mediaUri != null && !cancelled) {
                sleep(1200L);
                deleteMedia(app, mediaUri);
            }
        }
    }

    // ---------------------------------------------------------------------------------------------
    // Download + MediaStore
    // ---------------------------------------------------------------------------------------------

    private static File storageDir(Context app) {
        File base = app.getExternalFilesDir(null);
        if (base == null) base = app.getFilesDir();
        return new File(base, "snap_tweaks_spotlight");
    }

    private static void pruneDir(File dir, int keep) {
        try {
            File[] files = dir.listFiles();
            if (files == null || files.length <= keep * 2) return;
            Arrays.sort(files, (a, b) -> Long.compare(b.lastModified(), a.lastModified()));
            int keepFiles = keep * 2;
            for (int i = keepFiles; i < files.length; i++) {
                //noinspection ResultOfMethodCallIgnored
                files[i].delete();
            }
        } catch (Throwable ignored) {
        }
    }

    private static boolean isMp4(File f) {
        try {
            if (f == null || f.length() < 1024L) return false;
            byte[] head = new byte[12];
            try (java.io.FileInputStream in = new java.io.FileInputStream(f)) {
                if (in.read(head) < 12) return false;
            }
            return head[4] == 'f' && head[5] == 't' && head[6] == 'y' && head[7] == 'p';
        } catch (Throwable t) {
            return false;
        }
    }

    private static void downloadToFile(String url, File outFile) throws Exception {
        if (outFile.exists()) {
            //noinspection ResultOfMethodCallIgnored
            outFile.delete();
        }
        URL current = new URL(url);
        HttpURLConnection conn = null;
        for (int redirect = 0; redirect < 6; redirect++) {
            try {
                conn = (HttpURLConnection) current.openConnection();
                conn.setInstanceFollowRedirects(false);
                conn.setConnectTimeout(20000);
                conn.setReadTimeout(30000);
                conn.setRequestProperty("User-Agent", Net.DESKTOP_UA);
                conn.setRequestProperty("Accept", "video/mp4,video/*;q=0.9,*/*;q=0.8");
                conn.setRequestProperty("Accept-Language", "en-US,en;q=0.8");
                int code = conn.getResponseCode();
                if (code == 301 || code == 302 || code == 303 || code == 307 || code == 308) {
                    String loc = conn.getHeaderField("Location");
                    conn.disconnect();
                    conn = null;
                    if (loc == null) throw new java.io.IOException("redirect without Location");
                    current = new URL(current, loc);
                    continue;
                }
                if (code != 200) throw new java.io.IOException("HTTP " + code);
                String ct = conn.getContentType();
                if (ct != null && !ct.toLowerCase(Locale.ROOT).contains("video")
                        && !ct.toLowerCase(Locale.ROOT).contains("octet-stream")) {
                    throw new java.io.IOException("unexpected content-type " + ct);
                }
                long total = 0L;
                try (InputStream in = conn.getInputStream(); FileOutputStream os = new FileOutputStream(outFile)) {
                    byte[] buf = new byte[32768];
                    int n;
                    while ((n = in.read(buf)) > 0) {
                        total += n;
                        if (total > MAX_VIDEO_BYTES) throw new java.io.IOException("video exceeds 80 MB");
                        os.write(buf, 0, n);
                    }
                }
                Log.i(TAG, "downloaded " + url.substring(0, Math.min(80, url.length())) + " bytes=" + total);
                return;
            } finally {
                if (conn != null) {
                    try {
                        conn.disconnect();
                    } catch (Throwable ignored) {
                    }
                }
            }
        }
        throw new java.io.IOException("too many redirects");
    }

    private static Uri insertIntoCameraRoll(Context app, File source) throws Exception {
        ContentResolver resolver = app.getContentResolver();
        long now = System.currentTimeMillis();
        String displayName = "SnapTweaks_Spot_" + now + ".mp4";
        // Read container metadata up front: Snapchat's picker/uploader classifies a Camera Roll
        // item as video only when WIDTH/HEIGHT/DURATION are populated. Inserting raw bytes with
        // MediaStore.IS_PENDING leaves those columns NULL until a scan, so the upload was treated
        // as a still photo (or skipped in favour of an existing photo tile).
        int width = 0, height = 0, rotation = 0;
        long durationMs = 0L;
        boolean hasAudio = false;
        MediaMetadataRetriever mmr = new MediaMetadataRetriever();
        try {
            mmr.setDataSource(source.getAbsolutePath());
            width = intMeta(mmr.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH));
            height = intMeta(mmr.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT));
            rotation = intMeta(mmr.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_ROTATION));
            durationMs = longMeta(mmr.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION));
            hasAudio = "yes".equalsIgnoreCase(mmr.extractMetadata(MediaMetadataRetriever.METADATA_KEY_HAS_AUDIO));
        } catch (Throwable t) {
            Log.w(TAG, "metadata retriever failed: " + flatten(t));
        } finally {
            try {
                mmr.release();
            } catch (Throwable ignored) {
            }
        }
        Log.i(TAG, "video metadata " + width + "x" + height + " durationMs=" + durationMs
                + " rotation=" + rotation + " audio=" + hasAudio);
        ContentValues cv = new ContentValues();
        cv.put(MediaStore.Video.Media.DISPLAY_NAME, displayName);
        cv.put(MediaStore.Video.Media.MIME_TYPE, "video/mp4");
        cv.put(MediaStore.Video.Media.TITLE, displayName);
        cv.put(MediaStore.Video.Media.DATE_ADDED, now / 1000L);
        cv.put(MediaStore.Video.Media.DATE_MODIFIED, now / 1000L);
        cv.put(MediaStore.Video.Media.DATE_TAKEN, now);
        if (durationMs > 0L) cv.put(MediaStore.Video.Media.DURATION, durationMs);
        if (width > 0) cv.put(MediaStore.Video.Media.WIDTH, width);
        if (height > 0) cv.put(MediaStore.Video.Media.HEIGHT, height);
        if (rotation != 0) cv.put(MediaStore.Video.Media.ORIENTATION, rotation);
        if (Build.VERSION.SDK_INT >= 29) {
            cv.put(MediaStore.Video.Media.RELATIVE_PATH, Environment.DIRECTORY_DCIM + "/Camera");
            cv.put(MediaStore.Video.Media.IS_PENDING, 1);
        }
        Uri uri = resolver.insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, cv);
        if (uri == null) return null;
        try (InputStream in = new FileInputStream(source); OutputStream os = resolver.openOutputStream(uri)) {
            if (os == null) throw new java.io.IOException("openOutputStream returned null");
            byte[] buf = new byte[32768];
            int n;
            while ((n = in.read(buf)) > 0) os.write(buf, 0, n);
        }
        if (Build.VERSION.SDK_INT >= 29) {
            ContentValues done = new ContentValues();
            done.put(MediaStore.Video.Media.IS_PENDING, 0);
            resolver.update(uri, done, null, null);
        }
        // Ask the media scanner to index the published file (extracts full video columns), then
        // re-assert the retriever values in case the provider dropped them on insert.
        String publicPath = null;
        try {
            File dcim = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DCIM);
            publicPath = new File(new File(dcim, "Camera"), displayName).getAbsolutePath();
        } catch (Throwable ignored) {
        }
        if (publicPath != null) {
            final CountDownLatch scanned = new CountDownLatch(1);
            try {
                MediaScannerConnection.scanFile(app, new String[]{publicPath}, new String[]{"video/mp4"},
                        (p, u) -> scanned.countDown());
                if (!scanned.await(6L, TimeUnit.SECONDS)) {
                    Log.w(TAG, "media scan timed out for " + publicPath);
                }
            } catch (Throwable t) {
                Log.w(TAG, "media scan failed: " + flatten(t));
            }
        }
        try {
            ContentValues fix = new ContentValues();
            if (width > 0) fix.put(MediaStore.Video.Media.WIDTH, width);
            if (height > 0) fix.put(MediaStore.Video.Media.HEIGHT, height);
            if (durationMs > 0L) fix.put(MediaStore.Video.Media.DURATION, durationMs);
            if (rotation != 0) fix.put(MediaStore.Video.Media.ORIENTATION, rotation);
            if (fix.size() > 0) resolver.update(uri, fix, null, null);
        } catch (Throwable ignored) {
        }
        logCameraRollRow(resolver, uri);
        Log.i(TAG, "Camera Roll insert " + uri + " bytes=" + source.length() + " name=" + displayName);
        return uri;
    }

    private static int intMeta(String v) {
        try {
            return v == null ? 0 : Integer.parseInt(v.trim());
        } catch (Throwable t) {
            return 0;
        }
    }

    private static long longMeta(String v) {
        try {
            return v == null ? 0L : Long.parseLong(v.trim());
        } catch (Throwable t) {
            return 0L;
        }
    }

    private static void logCameraRollRow(ContentResolver resolver, Uri uri) {
        try (android.database.Cursor c = resolver.query(uri, new String[]{
                MediaStore.Video.Media.WIDTH, MediaStore.Video.Media.HEIGHT,
                MediaStore.Video.Media.DURATION, MediaStore.Video.Media.MIME_TYPE,
                MediaStore.Video.Media.RELATIVE_PATH}, null, null, null)) {
            if (c != null && c.moveToFirst()) {
                Log.i(TAG, "Camera Roll row width=" + c.getInt(0) + " height=" + c.getInt(1)
                        + " durationMs=" + c.getLong(2) + " mime=" + c.getString(3)
                        + " path=" + c.getString(4));
            }
        } catch (Throwable t) {
            Log.w(TAG, "query media row failed: " + flatten(t));
        }
    }

    private static void deleteMedia(Context app, Uri uri) {
        try {
            app.getContentResolver().delete(uri, null, null);
            Log.i(TAG, "Camera Roll temp deleted " + uri);
        } catch (Throwable t) {
            Log.w(TAG, "deleteMedia failed: " + t);
        }
    }

    // ---------------------------------------------------------------------------------------------
    // Native Spotify upload UI automation inside the invisible Snapchat window.
    // ---------------------------------------------------------------------------------------------

    private static String uploadViaUi(Context app, String description, boolean interactive) {
        setClipboard(app, description);
        stealthActivity = null;
        stealthOnVirtual = false;
        try {
            cleanupVirtual();
            Intent launch = new Intent(Intent.ACTION_MAIN);
            launch.setClassName(app.getPackageName(), STEALTH_ALIAS_CLASS);
            launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP
                    | Intent.FLAG_ACTIVITY_MULTIPLE_TASK);
            try {
                preLaunchActivity = ModOverlay.getResumedActivity();
            } catch (Throwable ignored) {
                preLaunchActivity = null;
            }
            boolean virtualOk = launchVirtualStealth(app, launch);
            if (virtualOk) {
                stealthOnVirtual = true;
                stealthLaunched = true;
                Log.i(TAG, "stealth virtual launch fired display=" + stealthDisplayId);
            } else {
                cleanupVirtual();
                PowerManager pm = (PowerManager) app.getSystemService(Context.POWER_SERVICE);
                if (pm == null || !pm.isInteractive()) {
                    return "Idle: screen is off; waiting for next cycle";
                }
                // Invisible-window upload on the default display while it is already interactive
                // (including the lock screen via showWhenLocked). Window alpha=0, no turnScreenOn,
                // no full wake lock: the display is never woken by this path.
                launch.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK);
                app.startActivity(launch);
                stealthOnVirtual = false;
                stealthLaunched = true;
                Log.i(TAG, "stealth physical fallback launch fired (no wake)");
            }
        } catch (Throwable t) {
            cleanupVirtual();
            return "could not launch invisible Snapchat window: " + flatten(t);
        }
        if (!waitForActivity(16000L)) {
            if (!Settings.canDrawOverlays(app)) {
                notifyOverlayNeeded(app);
                return "Snapchat main screen did not open (allow “Display over other apps” for background runs)";
            }
            return "Snapchat main screen did not open";
        }
        sleep(5200L); // let the feed / last tab settle

        // Bottom bar -> Spotlight tab (twice is harmless: if already there it only scrolls to top).
        tapBase(1203f, 2935f);
        sleep(1900L);
        tapBase(1203f, 2935f);
        sleep(1900L);

        // Spotlight top-right upload button -> Camera Roll picker.
        tapBase(1324f, 248f);
        sleep(3000L);

        // Newest Camera Roll tile: SnapVault auto-save is suspended during the run and our
        // indexed video carries the newest timestamp, so this selects the downloaded video.
        tapBase(180f, 630f);
        sleep(1800L);

        // Picker Next (bottom right) -> Snapchat editor preview.
        tapBase(1230f, 2864f);
        sleep(5600L);

        // Editor preview Next (bottom centre) -> New Spotlight post sheet.
        tapBase(840f, 2970f);
        sleep(4600L);

        // Description field -> full Description editor sheet.
        tapBase(450f, 1540f);
        sleep(1700L);
        boolean pasted = enterDescription(app, description);
        Log.i(TAG, "description paste attempted ok=" + pasted + " len=" + description.length());
        sleep(1100L);
        tapBase(1225f, 405f); // Done
        sleep(2000L);

        // Turn OFF "Share to Story" (checked by default on the Spotlight upload sheet).
        boolean off = ensureShareToStoryOff(app);
        Log.i(TAG, "share-to-story off=" + off);
        if (!off) {
            return "could not turn off Share to Story toggle";
        }

        // CC04: manual runs show destination, Share-to-Story state and caption before the final Post.
        if (interactive && Prefs.getBool(Prefs.BC_SPOTLIGHT_AUDIENCE_CHECK, true)) {
            updateStatus("Waiting for Spotlight audience check?");
            boolean approved = SpotlightAudience.confirmBeforePost(app, description);
            if (!approved) {
                try {
                    ui(() -> {
                        Activity a = activeStealthActivity();
                        if (a != null) {
                            a.runOnUiThread(() -> {
                                try { a.onBackPressed(); } catch (Throwable ignored) {}
                            });
                            return Boolean.TRUE;
                        }
                        return Boolean.FALSE;
                    });
                } catch (Throwable ignored) {
                }
                return "CANCELLED_AUDIENCE";
            }
        }

        // Post.
        tapBase(720f, 2833f);
        waitForSpotlightUpload(app, 10000L, 45000L);

        // Snapchat shows its "Share your Spotlight post" sheet after a successful post: dismiss X.
        tapBase(1264f, 297f);
        sleep(1500L);
        return "";
    }

    /**
     * Keeps the invisible Snapchat window alive until Snapchat's own "Your Spotlight is uploading?"
     * notification clears (or maxWaitMs elapses). Finishing the stealth task right after tapping
     * Post can abort the upload and leave the post stuck at 0% on the Public Profile grid.
     */
    private static void waitForSpotlightUpload(Context app, long minWaitMs, long maxWaitMs) {
        sleep(minWaitMs);
        try {
            NotificationManager nm = (NotificationManager) app.getSystemService(Context.NOTIFICATION_SERVICE);
            if (nm == null) {
                sleep(4000L);
                return;
            }
            long start = System.currentTimeMillis();
            while (System.currentTimeMillis() - start < maxWaitMs) {
                if (!hasUploadingNotification(nm)) {
                    Log.i(TAG, "Spotlight upload notification cleared after " + (minWaitMs + System.currentTimeMillis() - start) + "ms");
                    sleep(1500L);
                    return;
                }
                sleep(1500L);
            }
            Log.w(TAG, "Spotlight upload still pending after " + (minWaitMs + maxWaitMs) + "ms");
        } catch (Throwable t) {
            Log.w(TAG, "upload wait failed: " + t);
            sleep(4000L);
        }
    }

    private static boolean hasUploadingNotification(NotificationManager nm) {
        try {
            StatusBarNotification[] active = nm.getActiveNotifications();
            if (active == null) return false;
            for (StatusBarNotification sbn : active) {
                if (sbn == null) continue;
                Notification n = sbn.getNotification();
                if (n == null || n.extras == null) continue;
                CharSequence title = n.extras.getCharSequence(Notification.EXTRA_TITLE);
                CharSequence text = n.extras.getCharSequence(Notification.EXTRA_TEXT);
                String all = (title == null ? "" : title.toString()) + " " + (text == null ? "" : text.toString());
                String lower = all.toLowerCase(java.util.Locale.US);
                if (lower.contains("uploading") || lower.contains("y?klen") || lower.contains("yuklen")) return true;
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    private static boolean pastedTextViaInputConnection(Context app, String text) {
        Object res = ui(() -> {
            Activity a = activeStealthActivity();
            if (a == null || a.getWindow() == null) return Boolean.FALSE;
            View decor = a.getWindow().getDecorView();
            View focus = a.getCurrentFocus();
            if (focus == null) focus = decor.findFocus();
            if (focus == null || focus == decor) return Boolean.FALSE;
            try {
                EditorInfo ei = new EditorInfo();
                InputConnection ic = focus.onCreateInputConnection(ei);
                if (ic == null) return Boolean.FALSE;
                ic.commitText(text, 1);
                ic.finishComposingText();
                Log.i(TAG, "commitText via " + focus.getClass().getName());
                return Boolean.TRUE;
            } catch (Throwable t) {
                Log.w(TAG, "commitText failed: " + t);
                return Boolean.FALSE;
            }
        });
        return Boolean.TRUE.equals(res);
    }

    private static boolean enterDescription(Context app, String description) {
        setClipboard(app, description);
        if (pastedTextViaInputConnection(app, description)) return true;
        // Fallback: clipboard paste key events to the focused field.
        Object res = ui(() -> {
            Activity a = activeStealthActivity();
            if (a == null || a.getWindow() == null) return Boolean.FALSE;
            View decor = a.getWindow().getDecorView();
            long now = SystemClock.uptimeMillis();
            KeyEvent down = new KeyEvent(now, now, KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_PASTE, 0);
            KeyEvent up = new KeyEvent(now, now, KeyEvent.ACTION_UP, KeyEvent.KEYCODE_PASTE, 0);
            boolean ok = decor.dispatchKeyEvent(down) || decor.dispatchKeyEvent(up);
            return ok;
        });
        return Boolean.TRUE.equals(res);
    }

    /** Turns OFF the upload sheet's Share to Story toggle and verifies its state. */
    private static boolean ensureShareToStoryOff(Context app) {
        Boolean state = readShareStoryChecked(app);
        Log.i(TAG, "share-to-story hierarchy initial=" + state);
        for (int attempt = 0; attempt < 3; attempt++) {
            if (Boolean.FALSE.equals(state)) return true;
            if (!Boolean.TRUE.equals(state) && attempt > 0) break;
            if (Boolean.TRUE.equals(state) || attempt == 0) {
                boolean clicked = clickShareStoryToggle(app);
                Log.i(TAG, "share-to-story hierarchy click=" + clicked + " attempt=" + attempt);
                if (!clicked) tapBase(1312f, 2308f);
                sleep(1100L);
                state = readShareStoryChecked(app);
                Log.i(TAG, "share-to-story hierarchy after=" + state + " attempt=" + attempt);
                if (Boolean.FALSE.equals(state)) return true;
            }
        }
        // Pixel-probe fallback for builds where the toggle is not exposed as Checkable.
        int[] px = new int[]{(int) (1312f * scaleX(app)), (int) (2308f * scaleY(app))};
        Boolean pixel = readToggleChecked(app, px[0], px[1]);
        Log.i(TAG, "share-to-story pixel initial=" + pixel);
        if (Boolean.FALSE.equals(pixel)) return true;
        for (int i = 0; i < 2; i++) {
            tapBase(1312f, 2308f);
            sleep(1200L);
            pixel = readToggleChecked(app, px[0], px[1]);
            state = readShareStoryChecked(app);
            Log.i(TAG, "share-to-story pixel after tap" + (i + 1) + " pixel=" + pixel + " hierarchy=" + state);
            if (Boolean.FALSE.equals(pixel) || Boolean.FALSE.equals(state)) return true;
        }
        Log.w(TAG, "share-to-story could not be confirmed OFF; refusing to post");
        return false;
    }

    private static boolean isToggleLike(View v) {
        if (v == null) return false;
        if (v instanceof CompoundButton || v instanceof Checkable) return true;
        String cn = v.getClass().getName().toLowerCase(Locale.US);
        if (!(cn.contains("switch") || cn.contains("toggle") || cn.contains("checkbox"))) return false;
        try {
            v.getClass().getMethod("isChecked");
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    /** True when a label text/description names the localized "Share to Story" row. */
    private static boolean isShareStoryLabel(View v) {
        StringBuilder sb = new StringBuilder();
        if (v instanceof TextView) {
            CharSequence cs = ((TextView) v).getText();
            if (cs != null) sb.append(cs).append('\n');
        }
        CharSequence cd = v.getContentDescription();
        if (cd != null) sb.append(cd);
        String raw = sb.toString().trim().toLowerCase(Locale.US);
        if (raw.isEmpty()) return false;
        if (raw.contains("share to story") || raw.contains("share to your story")
                || raw.contains("also share to story") || raw.contains("share to my story")) {
            return true;
        }
        // Localized label: resolve Snapchat's own string resource so Turkish and other locales match.
        try {
            Context ctx = v.getContext();
            if (ctx != null) {
                int id = ctx.getResources().getIdentifier("create_post_share_to_story", "string", ctx.getPackageName());
                if (id != 0) {
                    String base = ctx.getString(id).trim().toLowerCase(Locale.US);
                    if (base.length() >= 3 && !base.contains("%") && raw.contains(base)) return true;
                }
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    /** Finds the unique toggle inside this row/subtree; refuses ambiguous matches (>1 toggle). */
    private static View findUniqueToggle(View v, int depth, int[] count) {
        if (v == null || depth > 16 || count[0] > 1) return null;
        if (isToggleLike(v)) {
            count[0]++;
            return count[0] == 1 ? v : null;
        }
        View found = null;
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            int n = Math.min(g.getChildCount(), 100);
            for (int i = 0; i < n; i++) {
                View hit = findUniqueToggle(g.getChildAt(i), depth + 1, count);
                if (count[0] > 1) return null;
                if (hit != null) found = hit;
            }
        }
        return found;
    }

    private static View findStoryToggleInTree(View v, int depth) {
        if (v == null || depth > 60) return null;
        if (isShareStoryLabel(v)) {
            View cur = v;
            for (int up = 0; up < 8 && cur != null; up++) {
                int[] count = new int[]{0};
                View hit = findUniqueToggle(cur, 0, count);
                if (count[0] == 1 && hit != null) return hit;
                if (count[0] > 1) return null;
                android.view.ViewParent vp = cur.getParent();
                cur = vp instanceof View ? (View) vp : null;
            }
            return null;
        }
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            int n = Math.min(g.getChildCount(), 120);
            for (int i = 0; i < n; i++) {
                View hit = findStoryToggleInTree(g.getChildAt(i), depth + 1);
                if (hit != null) return hit;
            }
        }
        return null;
    }

    private static Boolean readShareStoryChecked(Context app) {
        Object res = ui(() -> {
            Activity a = activeStealthActivity();
            if (a == null || a.getWindow() == null) return null;
            View decor = a.getWindow().getDecorView();
            View toggle = findStoryToggleInTree(decor, 0);
            if (toggle == null) return null;
            if (toggle instanceof Checkable) return ((Checkable) toggle).isChecked();
            try {
                Object v = toggle.getClass().getMethod("isChecked").invoke(toggle);
                if (v instanceof Boolean) return v;
            } catch (Throwable ignored) {
            }
            return null;
        });
        return res instanceof Boolean ? (Boolean) res : null;
    }

    private static boolean clickShareStoryToggle(Context app) {
        Object res = ui(() -> {
            Activity a = activeStealthActivity();
            if (a == null || a.getWindow() == null) return Boolean.FALSE;
            View decor = a.getWindow().getDecorView();
            View toggle = findStoryToggleInTree(decor, 0);
            if (toggle == null) return Boolean.FALSE;
            if (toggle.isClickable() && toggle.performClick()) return Boolean.TRUE;
            View root = toggle;
            for (int up = 0; up < 5 && root != null && !root.isClickable(); up++) {
                android.view.ViewParent vp = root.getParent();
                root = vp instanceof View ? (View) vp : null;
            }
            if (root != null && root.isClickable() && root.performClick()) return Boolean.TRUE;
            int[] loc = new int[2];
            int[] dec = new int[2];
            toggle.getLocationOnScreen(loc);
            decor.getLocationOnScreen(dec);
            float x = loc[0] - dec[0] + toggle.getWidth() / 2f;
            float y = loc[1] - dec[1] + toggle.getHeight() / 2f;
            long now = SystemClock.uptimeMillis();
            MotionEvent down = MotionEvent.obtain(now, now, MotionEvent.ACTION_DOWN, x, y, 0);
            down.setSource(InputDevice.SOURCE_TOUCHSCREEN);
            decor.dispatchTouchEvent(down);
            down.recycle();
            SystemClock.sleep(65);
            MotionEvent up = MotionEvent.obtain(now, SystemClock.uptimeMillis(), MotionEvent.ACTION_UP, x, y, 0);
            up.setSource(InputDevice.SOURCE_TOUCHSCREEN);
            boolean ok = decor.dispatchTouchEvent(up);
            up.recycle();
            return ok;
        });
        return Boolean.TRUE.equals(res);
    }

    private static Boolean readToggleChecked(Context app, int cx, int cy) {
        if (Build.VERSION.SDK_INT < 26) return null;
        try {
            Activity a = activeStealthActivity();
            if (a == null || a.getWindow() == null) return null;
            DisplayMetrics dm = a.getResources().getDisplayMetrics();
            int w = dm.widthPixels, h = dm.heightPixels;
            if (cx < 2 || cy < 2 || cx >= w - 2 || cy >= h - 2) return null;
            Bitmap bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
            final CountDownLatch latch = new CountDownLatch(1);
            final int[] result = new int[]{-1};
            PixelCopy.request(a.getWindow(), bmp,
                    copyResult -> {
                        result[0] = copyResult;
                        latch.countDown();
                    }, main);
            if (!latch.await(2500L, TimeUnit.MILLISECONDS) || result[0] != PixelCopy.SUCCESS) {
                bmp.recycle();
                Log.w(TAG, "pixel probe no data result=" + result[0]);
                return null;
            }
            int colored = 0, tested = 0;
            int[] dx = {0, 22, -22, 0, 0};
            int[] dy = {-22, 0, 0, 22, -14};
            for (int i = 0; i < dx.length; i++) {
                int x = Math.max(0, Math.min(w - 1, cx + dx[i]));
                int y = Math.max(0, Math.min(h - 1, cy + dy[i]));
                int c = bmp.getPixel(x, y);
                int alpha = Color.alpha(c);
                if (alpha < 10) continue;
                tested++;
                int r = Color.red(c), g = Color.green(c), b = Color.blue(c);
                int max = Math.max(r, Math.max(g, b));
                int min = Math.min(r, Math.min(g, b));
                // Enabled Snapchat switches use the accent colour (pink in the 14.37 dark sheet,
                // blue/green in other themes); disabled switches are dark/neutral grey. A blue-only
                // test missed the pink switch and caused Auto Spotlight to post to Story.
                if (max >= 140 && (max - min) >= 55) colored++;
            }
            bmp.recycle();
            if (tested == 0) return null;
            Log.i(TAG, "toggle pixel probe colored=" + colored + "/" + tested);
            return colored >= 2;
        } catch (Throwable t) {
            Log.w(TAG, "pixel probe failed: " + t);
            return null;
        }
    }

    private static void setClipboard(Context app, String text) {
        try {
            ClipboardManager cm = (ClipboardManager) app.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) cm.setPrimaryClip(ClipData.newPlainText("Spotlight description", text == null ? "" : text));
        } catch (Throwable ignored) {
        }
    }

    /** Posts a throttled tap-to-grant notification when Android blocks the background launch. */
    private static void notifyOverlayNeeded(Context app) {
        try {
            long now = System.currentTimeMillis();
            long last = Prefs.getLong("auto_spotlight_overlay_notice_ms", 0L);
            if (now - last < 30L * 60L * 1000L) return;
            Prefs.setLong("auto_spotlight_overlay_notice_ms", now);
            NotificationManager nm = (NotificationManager) app.getSystemService(Context.NOTIFICATION_SERVICE);
            if (nm == null) return;
            String channelId = "snaptweaks_auto_spotlight";
            if (Build.VERSION.SDK_INT >= 26 && nm.getNotificationChannel(channelId) == null) {
                nm.createNotificationChannel(new NotificationChannel(
                        channelId, "Auto Spotlight", NotificationManager.IMPORTANCE_HIGH));
            }
            Intent settings = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:" + app.getPackageName()));
            settings.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            int piFlags = PendingIntent.FLAG_UPDATE_CURRENT;
            if (Build.VERSION.SDK_INT >= 23) piFlags |= PendingIntent.FLAG_IMMUTABLE;
            PendingIntent pi = PendingIntent.getActivity(app, 4211, settings, piFlags);
            Notification.Builder b = Build.VERSION.SDK_INT >= 26
                    ? new Notification.Builder(app, channelId) : new Notification.Builder(app);
            b.setSmallIcon(android.R.drawable.stat_sys_warning)
                    .setContentTitle("Auto Spotlight needs background launch")
                    .setContentText("Tap to allow “Display over other apps” for Snapchat so Auto Spotlight can post.")
                    .setContentIntent(pi)
                    .setAutoCancel(true);
            nm.notify(4210, b.build());
            Log.i(TAG, "posted overlay-permission notification");
        } catch (Throwable t) {
            Log.w(TAG, "overlay notification failed: " + t);
        }
    }

    // ---------------------------------------------------------------------------------------------
    // Window/invisible lifecycle + input synthesis
    // ---------------------------------------------------------------------------------------------

    /** Hooked from ModOverlay.onActivityResumed while Auto Spotlight or the Auto-Snap bootstrap is active. */
    public static void onActivityResumed(Activity activity) {
        if ((!running && !bootstrapMode) || activity == null) return;
        try {
            String cls = activity.getClass().getName();
            if (cls.startsWith("fr.josselinonduty.snapchat.")) return;
            boolean ours = false;
            if (stealthOnVirtual && stealthDisplayId >= 0) {
                try {
                    android.view.Display d = activity.getDisplay();
                    ours = d != null && d.getDisplayId() == stealthDisplayId;
                } catch (Throwable ignored) {
                }
            } else if (!stealthOnVirtual && stealthLaunched) {
                ours = activity != preLaunchActivity;
            }
            if (!ours) return;
            stealthActivity = activity;
            try {
                if (Build.VERSION.SDK_INT >= 27) {
                    activity.setShowWhenLocked(false);
                    activity.setTurnScreenOn(false);
                }
            } catch (Throwable ignored) {
            }
            Window w = activity.getWindow();
            if (w != null) {
                android.view.WindowManager.LayoutParams lp = w.getAttributes();
                if (lp.alpha != 0f) {
                    lp.alpha = 0f;
                    w.setAttributes(lp);
                    Log.i(TAG, "invisible window applied to " + activity.getClass().getSimpleName());
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private static Activity activeStealthActivity() {
        Activity a = stealthActivity;
        if (a != null && !a.isFinishing() && !a.isDestroyed()) return a;
        return ModOverlay.getResumedActivity();
    }

    /**
     * Auto Snap / Auto Snap Streak cold-start bootstrap: launches Snapchat's real main UI in an
     * invisible (alpha 0) window on the default display while it is interactive and unlocked, so
     * Snapchat's DI graph builds its native messaging session (ConversationManager + media package
     * manager + MediaResolver) without the user seeing anything. Returns immediately; callers poll
     * waitBootstrapReady() and always call finishBootstrapWindow().
     */
    public static boolean launchBootstrapWindow(Context context) {
        if (context == null) return false;
        final Context app = context.getApplicationContext();
        if (running || bootstrapMode) return false;
        try {
            PowerManager pm = (PowerManager) app.getSystemService(Context.POWER_SERVICE);
            if (pm == null || !pm.isInteractive()) {
                Log.i(TAG, "bootstrap skipped: screen is off");
                return false;
            }
            KeyguardManager km = (KeyguardManager) app.getSystemService(Context.KEYGUARD_SERVICE);
            if (km != null && km.isKeyguardLocked()) {
                Log.i(TAG, "bootstrap skipped: device locked");
                return false;
            }
            bootstrapMode = true;
            stealthActivity = null;
            stealthOnVirtual = false;
            try {
                preLaunchActivity = ModOverlay.getResumedActivity();
            } catch (Throwable ignored) {
                preLaunchActivity = null;
            }
            final Intent launch = new Intent(Intent.ACTION_MAIN);
            launch.setClassName(app.getPackageName(), STEALTH_ALIAS_CLASS);
            launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP
                    | Intent.FLAG_ACTIVITY_MULTIPLE_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            Boolean started = (Boolean) ui(() -> {
                app.startActivity(launch);
                return Boolean.TRUE;
            });
            if (started == null || !started) {
                Log.w(TAG, "bootstrap stealth launch failed");
                bootstrapMode = false;
                return false;
            }
            stealthLaunched = true;
            Log.i(TAG, "bootstrap stealth launch fired (no wake)");
            if (!waitForActivity(12000L)) {
                Log.w(TAG, "bootstrap stealth window did not resume");
                finishBootstrapWindow();
                return false;
            }
            return true;
        } catch (Throwable t) {
            Log.w(TAG, "bootstrap stealth launch failed: " + t);
            finishBootstrapWindow();
            return false;
        }
    }

    /** Waits until Snapchat's native session (and optionally the media package pipeline) is captured. */
    public static boolean waitBootstrapReady(long timeoutMs, boolean needMedia) {
        long deadline = SystemClock.uptimeMillis() + Math.max(1000L, timeoutMs);
        while (SystemClock.uptimeMillis() < deadline) {
            boolean ok = needMedia ? HeadlessSnapRunner.isMediaReady() : NativeSender.isReady();
            if (ok) return true;
            sleep(250L);
        }
        return needMedia ? HeadlessSnapRunner.isMediaReady() : NativeSender.isReady();
    }

    /** Removes the bootstrap stealth task and restores whatever was in front before it. */
    public static void finishBootstrapWindow() {
        if (!bootstrapMode) return;
        bootstrapMode = false;
        try {
            finishStealthTask();
        } catch (Throwable ignored) {
        }
    }

    /** Creates a private off-screen display and launches the invisible Snapchat upload window on it. */
    private static boolean launchVirtualStealth(Context app, Intent launch) {
        try {
            DisplayManager dm = (DisplayManager) app.getSystemService(Context.DISPLAY_SERVICE);
            if (dm == null) return false;
            DisplayMetrics dmets = app.getResources().getDisplayMetrics();
            int w = Math.max(720, dmets.widthPixels);
            int h = Math.max(1280, dmets.heightPixels);
            int dpi = Math.max(320, dmets.densityDpi);
            HandlerThread ht = new HandlerThread("SnapTweaksSpotlightDisplay");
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
            VirtualDisplay vd = dm.createVirtualDisplay("SnapTweaksSpotlight", w, h, dpi, reader.getSurface(),
                    DisplayManager.VIRTUAL_DISPLAY_FLAG_OWN_CONTENT_ONLY, null, vh);
            if (vd == null) {
                Log.w(TAG, "virtual display: createVirtualDisplay returned null");
                try { reader.close(); } catch (Throwable ignored) {}
                ht.quitSafely();
                return false;
            }
            final int displayId = vd.getDisplay().getDisplayId();
            Presentation pres = (Presentation) ui(() -> {
                try {
                    Presentation p = new Presentation(app, vd.getDisplay(), android.R.style.Theme_DeviceDefault_NoActionBar);
                    android.view.View pv = new android.view.View(app);
                    pv.setBackgroundColor(Color.BLACK);
                    p.setContentView(pv);
                    p.show();
                    return p;
                } catch (Throwable t) {
                    Log.w(TAG, "virtual presentation failed: " + t);
                    return null;
                }
            });
            stealthVd = vd;
            stealthReader = reader;
            stealthThread = ht;
            stealthPresentation = pres;
            stealthDisplayId = displayId;
            // Android 16+/17 denies activity launches from ordinary apps onto private
            // VirtualDisplays (ACTIVITY_EMBEDDING / INTERNAL_SYSTEM_WINDOW required), even when
            // the target has allowEmbedded; check first and skip the exception cleanly.
            try {
                if (Build.VERSION.SDK_INT >= 29) {
                    android.app.ActivityManager am = (android.app.ActivityManager) app.getSystemService(Context.ACTIVITY_SERVICE);
                    if (am != null && !am.isActivityStartAllowedOnDisplay(app, displayId, launch)) {
                        Log.i(TAG, "virtual display launch blocked by Android policy; using invisible fallback");
                        cleanupVirtual();
                        return false;
                    }
                }
            } catch (Throwable ignored) {
            }
            ActivityOptions opts = ActivityOptions.makeBasic();
            opts.setLaunchDisplayId(displayId);
            app.startActivity(launch, opts.toBundle());
            Log.i(TAG, "virtual stealth display id=" + displayId + " " + w + "x" + h + "@" + dpi);
            return true;
        } catch (Throwable t) {
            Log.w(TAG, "virtual stealth launch failed: " + t);
            cleanupVirtual();
            return false;
        }
    }

    private static void cleanupVirtual() {
        try {
            Presentation pres = stealthPresentation;
            stealthPresentation = null;
            if (pres != null) {
                ui(() -> {
                    try { pres.dismiss(); } catch (Throwable ignored) {}
                    return null;
                });
            }
        } catch (Throwable ignored) {
        }
        try {
            VirtualDisplay vd = stealthVd;
            stealthVd = null;
            if (vd != null) vd.release();
        } catch (Throwable ignored) {
        }
        try {
            ImageReader r = stealthReader;
            stealthReader = null;
            if (r != null) r.close();
        } catch (Throwable ignored) {
        }
        try {
            HandlerThread t = stealthThread;
            stealthThread = null;
            if (t != null) t.quitSafely();
        } catch (Throwable ignored) {
        }
        stealthDisplayId = -1;
        stealthOnVirtual = false;
    }

    private static boolean waitForActivity(long timeoutMs) {
        long deadline = SystemClock.uptimeMillis() + timeoutMs;
        while (SystemClock.uptimeMillis() < deadline) {
            Activity a = stealthActivity;
            if (a != null && !a.isFinishing() && !a.isDestroyed()) return true;
            sleep(200L);
        }
        return false;
    }

    private static void finishStealthTask() {
        final Activity a = stealthActivity;
        try {
            if (a != null) {
                ui(() -> {
                    try {
                        a.finishAndRemoveTask();
                    } catch (Throwable t) {
                        try { a.finish(); } catch (Throwable ignored) {
                        }
                    }
                    return null;
                });
            }
        } catch (Throwable ignored) {
        }
        stealthActivity = null;
        try { sleep(250L); } catch (Throwable ignored) {}
        cleanupVirtual();
        stealthLaunched = false;
        preLaunchActivity = null;
    }

    private static float scaleX(Context app) {
        try {
            return app.getResources().getDisplayMetrics().widthPixels / BASE_W;
        } catch (Throwable t) {
            return 1f;
        }
    }

    private static float scaleY(Context app) {
        try {
            return app.getResources().getDisplayMetrics().heightPixels / BASE_H;
        } catch (Throwable t) {
            return 1f;
        }
    }

    private static boolean tapBase(final float baseX, final float baseY) {
        Object r = ui(() -> {
            Activity a = activeStealthActivity();
            if (a == null || a.getWindow() == null) return Boolean.FALSE;
            DisplayMetrics dm = a.getResources().getDisplayMetrics();
            float x = baseX * (dm.widthPixels / BASE_W);
            float y = baseY * (dm.heightPixels / BASE_H);
            View decor = a.getWindow().getDecorView();
            int[] loc = new int[2];
            decor.getLocationOnScreen(loc);
            float lx = x - loc[0];
            float ly = y - loc[1];
            long downTime = SystemClock.uptimeMillis();
            MotionEvent down = MotionEvent.obtain(downTime, downTime, MotionEvent.ACTION_DOWN, lx, ly, 0);
            down.setSource(InputDevice.SOURCE_TOUCHSCREEN);
            decor.dispatchTouchEvent(down);
            down.recycle();
            SystemClock.sleep(65);
            long upTime = SystemClock.uptimeMillis();
            MotionEvent up = MotionEvent.obtain(downTime, upTime, MotionEvent.ACTION_UP, lx, ly, 0);
            up.setSource(InputDevice.SOURCE_TOUCHSCREEN);
            boolean ok = decor.dispatchTouchEvent(up);
            up.recycle();
            return ok;
        });
        return Boolean.TRUE.equals(r);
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
            if (!latch.await(8000L, TimeUnit.MILLISECONDS)) return null;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return null;
        }
        return box[0];
    }

    // ---------------------------------------------------------------------------------------------
    // State, prefs, wake locks, helpers
    // ---------------------------------------------------------------------------------------------

    private static void updateStatus(String status) {
        try {
            Prefs.setString(Prefs.AUTO_SPOTLIGHT_LAST_STATUS, status);
        } catch (Throwable ignored) {
        }
    }

    private static void record(Context app, String status) {
        try {
            long now = System.currentTimeMillis();
            Prefs.setString(Prefs.AUTO_SPOTLIGHT_LAST_STATUS, status);
            Prefs.setString(Prefs.AUTO_SPOTLIGHT_LAST_TIME, String.valueOf(now));
            JSONArray log = new JSONArray();
            String raw = Prefs.getString(Prefs.AUTO_SPOTLIGHT_LOG, "");
            if (raw != null && !raw.isEmpty()) {
                try {
                    JSONArray old = new JSONArray(raw);
                    for (int i = 0; i < old.length(); i++) log.put(old.optString(i));
                } catch (Throwable ignored) {
                }
            }
            String when = new SimpleDateFormat("HH:mm:ss", Locale.US).format(new Date(now));
            log.put(when + "  " + status);
            while (log.length() > MAX_LOG) {
                JSONArray trimmed = new JSONArray();
                for (int i = 1; i < log.length(); i++) trimmed.put(log.optString(i));
                log = trimmed;
            }
            Prefs.setString(Prefs.AUTO_SPOTLIGHT_LOG, log.toString());
            Log.i(TAG, "run finished: " + status);
        } catch (Throwable ignored) {
        }
    }

    private static Set<String> loadSeen() {
        Set<String> out = new HashSet<>();
        try {
            String raw = Prefs.getString(Prefs.AUTO_SPOTLIGHT_SEEN, "");
            if (raw == null || raw.isEmpty()) return out;
            JSONArray arr = new JSONArray(raw);
            for (int i = 0; i < arr.length(); i++) {
                String v = arr.optString(i);
                if (v != null && !v.isEmpty()) out.add(v);
            }
        } catch (Throwable ignored) {
        }
        return out;
    }

    private static void saveSeen(Set<String> seen) {
        try {
            List<String> list = new ArrayList<>(seen);
            if (list.size() > MAX_SEEN) list = list.subList(list.size() - MAX_SEEN, list.size());
            JSONArray arr = new JSONArray();
            for (String s : list) arr.put(s);
            Prefs.setString(Prefs.AUTO_SPOTLIGHT_SEEN, arr.toString());
        } catch (Throwable ignored) {
        }
    }

    public static int seenCount() {
        return loadSeen().size();
    }

    public static List<String> logLines() {
        List<String> out = new ArrayList<>();
        try {
            String raw = Prefs.getString(Prefs.AUTO_SPOTLIGHT_LOG, "");
            if (raw == null || raw.isEmpty()) return out;
            JSONArray arr = new JSONArray(raw);
            for (int i = arr.length() - 1; i >= 0; i--) {
                String v = arr.optString(i);
                if (v != null && !v.isEmpty()) out.add(v);
            }
        } catch (Throwable ignored) {
        }
        return out;
    }

    public static void clearHistory(Context context) {
        try {
            Prefs.remove(Prefs.AUTO_SPOTLIGHT_SEEN);
            Prefs.remove(Prefs.AUTO_SPOTLIGHT_LOG);
            Prefs.remove(Prefs.AUTO_SPOTLIGHT_LAST_STATUS);
            Prefs.remove(Prefs.AUTO_SPOTLIGHT_LAST_TIME);
            Prefs.remove(Prefs.AUTO_SPOTLIGHT_LAST_ID);
            Prefs.remove(Prefs.AUTO_SPOTLIGHT_LAST_TITLE);
            Prefs.remove(Prefs.AUTO_SPOTLIGHT_LAST_DESC);
            Prefs.setInt(Prefs.AUTO_SPOTLIGHT_COUNT, 0);
            seenCache.clear();
        } catch (Throwable ignored) {
        }
    }

    private static String cleanDescription(String raw) {
        if (raw == null) return "";
        String s = raw.replace('\r', ' ').replace('\n', ' ').replace('\t', ' ').trim();
        StringBuilder sb = new StringBuilder(s.length());
        boolean space = false;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (Character.isWhitespace(c)) {
                if (sb.length() > 0) space = true;
            } else {
                if (space && sb.length() < MAX_DESC) sb.append(' ');
                space = false;
                if (sb.length() < MAX_DESC) sb.append(c);
            }
        }
        String out = sb.toString().trim();
        if (out.length() > 1 && Character.isHighSurrogate(out.charAt(out.length() - 1))) {
            out = out.substring(0, out.length() - 1);
        }
        return out;
    }

    private static String safeName(String id) {
        String s = id.replaceAll("[^A-Za-z0-9._-]+", "_");
        if (s.length() > 64) s = s.substring(0, 64);
        return s.isEmpty() ? "spot_" + System.currentTimeMillis() : s;
    }

    private static void writeText(File file, String text) throws Exception {
        try (FileOutputStream os = new FileOutputStream(file)) {
            os.write(text.getBytes(StandardCharsets.UTF_8));
        }
    }

    private static String flatten(Throwable t) {
        Throwable c = t;
        while (c.getCause() != null) c = c.getCause();
        return c.getClass().getSimpleName() + (c.getMessage() == null ? "" : ": " + c.getMessage());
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
            lock.acquire(8L * 60L * 1000L);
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
}
