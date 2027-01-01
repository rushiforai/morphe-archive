package app.laftel.extension.settings;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.widget.Toast;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.lang.ref.WeakReference;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

import app.laftel.extension.BuildConfig;
import app.laftel.extension.player.PlayerOverlay;
import app.laftel.extension.shared.Utils;

/**
 * Popups at the app's start (Patch settings patch): the change log of a stable release of the patches
 * that is newer than the ones in this app, and an announcement.
 *
 * <p>Both come from files on the main branch of the patches' repository, read once per start without
 * sending anything but the request itself. {@code patches-bundle.json} is what Morphe Manager reads
 * too: it changes when a release is out. Right after a merge from dev it holds a pre-release for some
 * minutes, which is ignored. The announcement is a Markdown file that exists only while there is
 * something to say (docs/announcement.md).
 */
public final class StartupNotices {

    /** Must match the patch name, which registers itself as applied. */
    private static final String PATCH_NAME = "Patch settings";

    private static final String FILES = "https://raw.githubusercontent.com/hanabi-flex/laftel-patches/main/";
    private static final String RELEASE_FILE = "patches-bundle.json";
    private static final String ANNOUNCEMENT_FILE = "ANNOUNCEMENT.md";

    private static final String PREF_UPDATES = "notice.updates";
    private static final String PREF_ANNOUNCEMENTS = "notice.announcements";
    /** The version, and the hash of the announcement, not to be shown again. */
    private static final String PREF_HIDDEN_VERSION = "notice.hidden_version";
    private static final String PREF_HIDDEN_ANNOUNCEMENT = "notice.hidden_announcement";

    private static final String PLAYER_VIEW = "net.laftel.player.LaftelPlayerView";

    private static final String MANAGER_PACKAGE = "app.morphe.manager";
    /** Since Manager 1.7.0. */
    private static final String MANAGER_ACTIVITY = "app.morphe.manager.MainActivity";
    private static final String MANAGER_WEB = "https://morphe.software/";

    /** The app's own splash, drawn in the activity, takes a few seconds; no popup over it. */
    private static final long SPLASH_MS = 5000;
    /** Started by a link or a notification, the app opens the page (often an episode) well after its splash. */
    private static final long LINK_MS = 20_000;
    private static final int TIMEOUT_MS = 10_000;
    private static final int MAX_BYTES = 256 * 1024;
    private static final long RETRY_MS = 1000;
    /** After so many tries the next ones are further apart. */
    private static final int QUICK_RETRIES = 60;
    private static final long SLOW_RETRY_MS = 5000;

    private static final Handler handler = new Handler(Looper.getMainLooper());
    private static final Runnable next = StartupNotices::showNext;
    private static final Runnable watch = StartupNotices::watchPlayer;

    // Main thread only.
    private static WeakReference<Activity> checkedFor = new WeakReference<>(null);
    private static WeakReference<Activity> resumed = new WeakReference<>(null);
    private static Release release;
    private static Announcement announcement;
    private static NoticePopup showing;
    private static Activity showingOn;
    private static int retries;
    private static boolean wasReady;
    /** When the activity that {@link #checkedFor} holds first resumed. */
    private static long startedAt;
    /** The activity is being created again for a changed font size or language: not a new start. */
    private static boolean recreating;

    private static final class Release {
        final String version;
        final String notes;

        Release(String version, String notes) {
            this.version = version;
            this.notes = notes;
        }
    }

    private static final class Announcement {
        final String text;
        final String hash;

        Announcement(String text, String hash) {
            this.text = text;
            this.hash = hash;
        }
    }

    private StartupNotices() {
    }

    // ---- settings ----

    /** Whether the Patch settings patch was applied, which is described as having this. */
    static boolean isAvailable() {
        return PatchSettings.getAppliedPatchList().contains(PATCH_NAME);
    }

    static boolean isUpdatesOn() {
        return get(PREF_UPDATES);
    }

    static boolean setUpdatesOn(boolean on) {
        return set(PREF_UPDATES, on);
    }

    static boolean isAnnouncementsOn() {
        return get(PREF_ANNOUNCEMENTS);
    }

    static boolean setAnnouncementsOn(boolean on) {
        return set(PREF_ANNOUNCEMENTS, on);
    }

    private static boolean get(String key) {
        SharedPreferences prefs = PatchSettings.prefs();
        return prefs == null || prefs.getBoolean(key, true);
    }

    private static boolean set(String key, boolean on) {
        SharedPreferences prefs = PatchSettings.prefs();
        if (prefs == null) return false;
        boolean previous = get(key);
        if (prefs.edit().putBoolean(key, on).commit()) return true;
        // commit() changes the in-memory value even when the write fails; keep the old one.
        prefs.edit().putBoolean(key, previous).apply();
        return false;
    }

    private static boolean isHidden(String key, String value) {
        SharedPreferences prefs = PatchSettings.prefs();
        return prefs != null && value.equals(prefs.getString(key, null));
    }

    private static void hide(String key, String value) {
        SharedPreferences prefs = PatchSettings.prefs();
        if (prefs != null) prefs.edit().putString(key, value).apply();
        Utils.logInfo("Startup notices: not again " + value);
    }

    // ---- start ----

    /** Called by ActivityTracker on every activity resume. */
    public static void onActivityResumed(Activity activity) {
        try {
            if (!activity.getClass().getName().startsWith("laftel.net.") || !isAvailable()) return;
            resumed = new WeakReference<>(activity);
            // A new activity is a new start of the app, also when its process was still there.
            if (checkedFor.get() != activity) {
                checkedFor = new WeakReference<>(activity);
                startedAt = SystemClock.uptimeMillis();
                if (!recreating) check();
                recreating = false;
            }
            retries = 0;
            schedule(RETRY_MS);
            if (showing != null) handler.postDelayed(watch, RETRY_MS);
        } catch (Throwable ex) {
            Utils.logException("Startup notices: resume failure", ex);
        }
    }

    public static void onActivityPaused(Activity activity) {
        if (resumed.get() == activity) resumed = new WeakReference<>(null);
        handler.removeCallbacks(watch);
    }

    /** A popup must not outlive its activity. It was not answered, so it is shown again. */
    public static void onActivityDestroyed(Activity activity) {
        if (checkedFor.get() == activity) recreating = activity.isChangingConfigurations();
        if (showingOn == activity && showing != null) takeDown();
    }

    private static void check() {
        boolean updates = isUpdatesOn();
        boolean announcements = isAnnouncementsOn();
        if (!updates && !announcements) return;
        Thread thread = new Thread(() -> {
            Announcement foundAnnouncement = null;
            Release foundRelease = null;
            try {
                if (announcements) foundAnnouncement = loadAnnouncement();
            } catch (Throwable ex) {
                logFailure("announcement", ex);
            }
            try {
                if (updates) foundRelease = loadRelease();
            } catch (Throwable ex) {
                logFailure("release", ex);
            }
            Announcement a = foundAnnouncement;
            Release r = foundRelease;
            handler.post(() -> {
                if (a != null) announcement = a;
                if (r != null) release = r;
                retries = 0;
                schedule(0);
            });
        }, "laftel-patches-notices");
        thread.setPriority(Thread.MIN_PRIORITY);
        thread.start();
    }

    /** Without a network every start fails: one line for that, a stack trace only for the unexpected. */
    private static void logFailure(String what, Throwable ex) {
        if (ex instanceof IOException) {
            Utils.logDebug("Startup notices: " + what + " not read: " + ex);
        } else {
            Utils.logException("Startup notices: " + what + " failure", ex);
        }
    }

    // ---- files ----

    private static Release loadRelease() throws Exception {
        String json = read(RELEASE_FILE);
        if (json == null) return null;
        JSONObject root = new JSONObject(json);
        String version = root.getString("version").trim();
        boolean newer = isNewer(version, BuildConfig.PATCHES_VERSION);
        Utils.logDebug("Startup notices: latest release " + version + ", this app has "
                + BuildConfig.PATCHES_VERSION + (newer ? "" : ", nothing to show"));
        return newer ? new Release(version, Markdown.clean(root.optString("description"))) : null;
    }

    private static Announcement loadAnnouncement() throws Exception {
        String file = read(ANNOUNCEMENT_FILE);
        String text = file == null ? "" : Markdown.clean(file);
        Utils.logDebug("Startup notices: " + (text.isEmpty() ? "no announcement" : "announcement found"));
        return text.isEmpty() ? null : new Announcement(text, hash(text));
    }

    /** The file's text, or null when there is none. */
    private static String read(String file) throws IOException {
        HttpURLConnection connection = (HttpURLConnection) new URL(FILES + file).openConnection();
        try {
            connection.setConnectTimeout(TIMEOUT_MS);
            connection.setReadTimeout(TIMEOUT_MS);
            connection.setUseCaches(false);
            // The default one names the device's model and Android version.
            connection.setRequestProperty("User-Agent", "laftel-patches");
            int status = connection.getResponseCode();
            if (status == HttpURLConnection.HTTP_NOT_FOUND) return null;
            if (status != HttpURLConnection.HTTP_OK) throw new IOException("HTTP " + status);
            try (InputStream in = connection.getInputStream()) {
                ByteArrayOutputStream out = new ByteArrayOutputStream();
                byte[] buffer = new byte[8192];
                int count;
                while ((count = in.read(buffer)) > 0) {
                    out.write(buffer, 0, count);
                    if (out.size() > MAX_BYTES) throw new IOException("File is too large");
                }
                return new String(out.toByteArray(), StandardCharsets.UTF_8);
            }
        } finally {
            connection.disconnect();
        }
    }

    private static String hash(String text) throws Exception {
        byte[] digest = MessageDigest.getInstance("SHA-256").digest(text.getBytes(StandardCharsets.UTF_8));
        StringBuilder out = new StringBuilder();
        for (byte b : digest) out.append(Character.forDigit((b >> 4) & 15, 16)).append(Character.forDigit(b & 15, 16));
        return out.toString();
    }

    /**
     * Whether {@code latest} is a stable version above {@code installed}. A stable version is above its
     * own pre-releases (1.7.0 above 1.7.0-dev.6).
     */
    static boolean isNewer(String latest, String installed) {
        if (!latest.matches("\\d+(\\.\\d+)*") || !installed.matches("\\d+(\\.\\d+)*(-.+)?")) return false;
        int dash = installed.indexOf('-');
        String[] a = latest.split("\\.");
        String[] b = (dash < 0 ? installed : installed.substring(0, dash)).split("\\.");
        for (int i = 0; i < Math.max(a.length, b.length); i++) {
            long x = i < a.length ? Long.parseLong(a[i]) : 0;
            long y = i < b.length ? Long.parseLong(b[i]) : 0;
            if (x != y) return x > y;
        }
        return dash >= 0;
    }

    // ---- popups ----

    private static void schedule(long delay) {
        handler.removeCallbacks(next);
        if (release != null || announcement != null) handler.postDelayed(next, delay);
    }

    /** Shows the next popup, or tries again shortly while the screen is not one for it. */
    private static void showNext() {
        try {
            if (showing != null) return;
            if (announcement != null && (!isAnnouncementsOn()
                    || isHidden(PREF_HIDDEN_ANNOUNCEMENT, announcement.hash))) announcement = null;
            if (release != null && (!isUpdatesOn() || isHidden(PREF_HIDDEN_VERSION, release.version))) release = null;
            if (announcement == null && release == null) return;
            Activity activity = resumed.get();
            if (activity == null || activity.isFinishing() || activity.isDestroyed()) return; // Until the next resume.
            // Ready twice in a row: a screen that is just opening is not caught halfway.
            boolean ready = isReady(activity);
            boolean settled = ready && wasReady;
            wasReady = ready;
            if (!settled) {
                schedule(++retries <= QUICK_RETRIES ? RETRY_MS : SLOW_RETRY_MS);
                return;
            }
            if (announcement != null) showAnnouncement(activity, announcement);
            else showRelease(activity, release);
        } catch (Throwable ex) {
            // Not again in this start.
            showing = null;
            showingOn = null;
            announcement = null;
            release = null;
            Utils.logException("Startup notices: popup failure", ex);
        }
    }

    /** The app is past its splash, its own window has the focus (no dialog, no patch settings) and no video is open. */
    private static boolean isReady(Activity activity) {
        Window window = activity.getWindow();
        View root = window == null ? null : window.peekDecorView();
        if (root == null || !root.hasWindowFocus()) return false;
        Intent intent = activity.getIntent();
        boolean plain = intent == null || Intent.ACTION_MAIN.equals(intent.getAction());
        if (SystemClock.uptimeMillis() - startedAt < (plain ? SPLASH_MS : LINK_MS)) return false;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N && activity.isInPictureInPictureMode()) return false;
        if (isKeyboardShown(root)) return false;
        return !isWatching(root);
    }

    private static boolean isWatching(View root) {
        return PlayerOverlay.isPlayerOpen(root) || hasPlayerView(root);
    }

    /** A link may still open an episode under a popup: the popup goes and comes back after the video. */
    private static void watchPlayer() {
        try {
            if (showing == null || showingOn == null || resumed.get() != showingOn) return;
            Window window = showingOn.getWindow();
            View root = window == null ? null : window.peekDecorView();
            if (root != null && isWatching(root)) {
                Utils.logDebug("Startup notices: popup put off, a video opened");
                takeDown();
                wasReady = false;
                schedule(RETRY_MS);
            } else {
                handler.postDelayed(watch, RETRY_MS);
            }
        } catch (Throwable ex) {
            Utils.logException("Startup notices: player check failure", ex);
        }
    }

    /** Closes the popup without an answer: its notice stays due. */
    private static void takeDown() {
        handler.removeCallbacks(watch);
        NoticePopup popup = showing;
        popup.dialog.setOnDismissListener(null);
        showing = null;
        showingOn = null;
        popup.dismiss();
    }

    /** While the user types, a popup would take the taps meant for the keys. */
    @SuppressWarnings("deprecation")
    private static boolean isKeyboardShown(View root) {
        WindowInsets insets = root.getRootWindowInsets();
        if (insets == null) return false;
        if (Build.VERSION.SDK_INT >= 30) return insets.isVisible(WindowInsets.Type.ime());
        return insets.getSystemWindowInsetBottom() > insets.getStableInsetBottom();
    }

    /** Without a patch that hooks the player, {@link PlayerOverlay} knows none: look for a large one by its class. */
    private static boolean hasPlayerView(View view) {
        if (view.getVisibility() != View.VISIBLE) return false;
        if (PLAYER_VIEW.equals(view.getClass().getName())) {
            View root = view.getRootView();
            return view.isShown() && view.getWidth() * 2 >= root.getWidth();
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) if (hasPlayerView(group.getChildAt(i))) return true;
        }
        return false;
    }

    private static void showAnnouncement(Activity activity, Announcement notice) {
        String title = Markdown.title(notice.text);
        String body = title == null ? notice.text : Markdown.withoutFirstLine(notice.text);
        NoticePopup popup = new NoticePopup(activity, title == null ? "공지" : title,
                title == null ? null : "Laftel Patches 공지", render(activity, body))
                .buttonRow()
                .button("다시 보지 않기", false, () -> hide(PREF_HIDDEN_ANNOUNCEMENT, notice.hash))
                .button("닫기", true, null);
        show(activity, popup, () -> announcement = null);
        Utils.logInfo("Startup notices: announcement shown");
    }

    private static void showRelease(Activity activity, Release latest) {
        // The first line is the version and its date.
        String notes = Markdown.title(latest.notes) == null ? latest.notes : Markdown.withoutFirstLine(latest.notes);
        NoticePopup popup = new NoticePopup(activity, "패치 " + latest.version + " 업데이트",
                "현재 버전 " + BuildConfig.PATCHES_VERSION, render(activity, notes))
                .buttonRow()
                .button("Morphe Manager 열기", true, () -> openManager(activity))
                .buttonRow()
                .button("다시 보지 않기", false, () -> hide(PREF_HIDDEN_VERSION, latest.version))
                .button("닫기", false, null);
        show(activity, popup, () -> release = null);
        Utils.logInfo("Startup notices: release " + latest.version + " shown");
    }

    private static CharSequence render(Activity activity, String text) {
        return Markdown.render(text, activity.getResources().getDisplayMetrics().density, url -> browse(activity, url));
    }

    private static void show(Activity activity, NoticePopup popup, Runnable answered) {
        popup.dialog.setOnDismissListener(d -> {
            showing = null;
            showingOn = null;
            answered.run();
            retries = 0;
            schedule(300);
        });
        popup.show();
        showing = popup;
        showingOn = activity;
        handler.removeCallbacks(watch);
        handler.postDelayed(watch, RETRY_MS);
    }

    private static void browse(Activity activity, String url) {
        if (!start(activity, new Intent(Intent.ACTION_VIEW, Uri.parse(url)))) {
            Toast.makeText(activity, "링크를 열 수 없습니다.", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Opens Morphe Manager, or its web page. Starting it needs no visibility of its package (Android 11),
     * while asking whether it is installed would. Without the LAUNCHER category: Manager's launcher
     * entries have no DEFAULT category, so startActivity() does not find them.
     */
    private static void openManager(Activity activity) {
        if (start(activity, new Intent(Intent.ACTION_MAIN).setClassName(MANAGER_PACKAGE, MANAGER_ACTIVITY))) return;
        // Survives a rename of the class.
        if (start(activity, new Intent(Intent.ACTION_MAIN).setPackage(MANAGER_PACKAGE))) return;
        if (start(activity, new Intent(Intent.ACTION_VIEW, Uri.parse(MANAGER_WEB)))) return;
        Toast.makeText(activity, "Morphe Manager를 열 수 없습니다.", Toast.LENGTH_SHORT).show();
    }

    private static boolean start(Activity activity, Intent intent) {
        try {
            activity.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
            Utils.logDebug("Startup notices: opened " + intent);
            return true;
        } catch (ActivityNotFoundException | SecurityException ex) {
            Utils.logDebug("Startup notices: nothing to open " + intent);
            return false;
        }
    }
}
