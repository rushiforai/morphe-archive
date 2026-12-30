package app.morphe.extension.tiktok.plus;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.View;

import app.morphe.extension.tiktok.plus.comments.CommentTracker;
import app.morphe.extension.tiktok.plus.editor.ThemeEditor;
import app.morphe.extension.tiktok.plus.social.SocialTools;
import app.morphe.extension.tiktok.plus.video.VideoTools;

import java.lang.ref.WeakReference;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

/** Shared entry points. No timers or model inspection until a selected tool is enabled. */
public final class BlueTools implements Application.ActivityLifecycleCallbacks {
    static final String[] KEYS = {"share", "search", "guard", "series", "comments", "editor"};
    static final String[] LABELS = {"Smart share history", "In-video search", "Account guard",
            "Automatic part finder", "Comment update tracker", "Interactive theme editor"};
    private static volatile int installed, active;
    private static volatile SharedPreferences prefs;
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final List<WeakReference<Object>> panels = new ArrayList<>();
    private static final java.util.WeakHashMap<Object, WeakReference<View>> roots = new java.util.WeakHashMap<>();
    private static WeakReference<Activity> foreground = new WeakReference<>(null);
    private static volatile String video = "";
    private static volatile long lastProgress;
    private static volatile String previousAccount = "";
    private static volatile int epoch;
    private static final java.util.ArrayDeque<List<?>> batches = new java.util.ArrayDeque<>();
    private static boolean scanPosted;
    private static boolean framePending;
    private static WeakReference<Object> lastBatch = new WeakReference<>(null);
    private static int lastSize;
    private static long lastBatchTime;
    private static boolean initialized, sessionStarted;
    private static long nextScan;
    private static final Runnable POLL = BlueTools::poll;

    // Selected patches inject calls here, independently of whether Settings has been opened.
    public static void load() {}
    public static void installShare() { installed |= 1; }
    public static void installSearch() { installed |= 2; }
    public static void installGuard() { installed |= 4; }
    public static void installSeries() { installed |= 8; }
    public static void installComments() { installed |= 16; }
    public static void installEditor() { installed |= 32; }
    public static boolean available() { load(); return installed != 0; }

    static int bit(String key) {
        for (int i = 0; i < KEYS.length; i++) if (KEYS[i].equals(key)) return 1 << i;
        return 0;
    }
    static boolean selected(String key) { return (installed & bit(key)) != 0; }
    public static boolean enabled(String key) { return (active & bit(key)) != 0; }
    static SharedPreferences preferences(Context c) {
        return c.getSharedPreferences("blueit.tools.v1", Context.MODE_PRIVATE);
    }

    public static synchronized void boot(Context context) {
        if (initialized || context == null) return;
        try {
            Context application = context.getApplicationContext();
            if (!(application instanceof Application) || !available()) return;
            prefs = preferences(application);
            ((Application) application).registerActivityLifecycleCallbacks(new BlueTools());
            initialized = true;
            refresh();
        } catch (RuntimeException | LinkageError ignored) {}
    }

    static void refresh() {
        int bits = 0;
        if (prefs != null) for (String key : KEYS) {
            if (selected(key) && prefs.getBoolean(key, false)) bits |= bit(key);
        }
        int changed = active ^ bits;
        active = bits;
        if (changed == 0) return;
        boolean searchChanged = (changed & bit("search")) != 0;
        boolean seriesChanged = (changed & bit("series")) != 0;
        if (seriesChanged) cancelBatches();
        MAIN.post(() -> {
            if ((changed & (bit("share") | bit("guard"))) != 0) SocialTools.disable();
            if (seriesChanged) nextScan = 0;
            if (searchChanged || seriesChanged) VideoTools.settingsChanged(searchChanged, seriesChanged);
            if (!enabled("comments")) CommentTracker.disable();
            if (!enabled("editor")) ThemeEditor.disable();
            if (active == 0) { ToolMenu.detach(); resetPlayback(); }
            schedule();
        });
    }

    public static void configure(Activity activity) {
        if (activity == null || activity.isFinishing()) return;
        boot(activity);
        ToolMenu.configure(activity);
    }

    // Replaced with the verified static account-service provider at patch time.
    public static Object nativeAccount() { return null; }

    private static Object invoke(Object object, String method) {
        if (object == null) return null;
        try {
            Method m = object.getClass().getMethod(method);
            m.setAccessible(true);
            return m.invoke(object);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError ignored) { return null; }
    }

    public static String account() {
        try {
            Object value = invoke(nativeAccount(), "getCurUserId");
            if (!(value instanceof String)) return "";
            String id = (String) value;
            if (id.isEmpty() || id.length() > 25 || id.charAt(0) == '0') return "";
            for (int i = 0; i < id.length(); i++) if (id.charAt(i) < '0' || id.charAt(i) > '9') return "";
            return id;
        } catch (RuntimeException | LinkageError ignored) { return ""; }
    }

    public static String handle() {
        try {
            Object value = invoke(invoke(nativeAccount(), "getCurUser"), "getUniqueId");
            return value instanceof String ? (String) value : "";
        } catch (RuntimeException | LinkageError ignored) { return ""; }
    }

    public static String currentVideo() { return video; }
    public static Object panelAweme(Object panel) {
        Object value = invoke(panel, "getCurrentAweme");
        return value != null ? value : invoke(panel, "LJII");
    }

    public static void panelCreated(Object panel, View root) {
        if (panel == null || root == null || Looper.myLooper() != Looper.getMainLooper()) return;
        roots.put(panel, new WeakReference<>(root));
        panel(panel);
    }

    private static Object playerRoot(Object panel) {
        WeakReference<View> bound = roots.get(panel);
        return bound != null ? bound.get() : invoke(panel, "getView");
    }

    public static void panel(Object panel) {
        if (panel == null || Looper.myLooper() != Looper.getMainLooper()) return;
        for (int i = panels.size() - 1; i >= 0; i--) {
            Object found = panels.get(i).get();
            if (found == null || found == panel) panels.remove(i);
        }
        panels.add(0, new WeakReference<>(panel));
        if (panels.size() > 6) panels.remove(panels.size() - 1);
    }

    public static void progress(String id, long at, long length) {
        if (active == 0 || id == null || id.isEmpty() || at < 0 || length <= 0) return;
        video = id;
        lastProgress = SystemClock.elapsedRealtime();
    }

    private static synchronized void cancelBatches() {
        epoch++;
        batches.clear();
        lastBatch.clear();
    }

    private static void drainBatch() {
        List<?> items;
        int session;
        synchronized (BlueTools.class) {
            items = batches.pollFirst();
            session = epoch;
            if (items == null) { scanPosted = false; return; }
        }
        scanPart(items, 0, session);
    }

    private static void scanPart(List<?> items, int from, int session) {
        if (session != epoch || !enabled("series")) { MAIN.post(BlueTools::drainBatch); return; }
        int end = Math.min(from + 8, items.size());
        VideoTools.onBatch(items.subList(from, end));
        if (end < items.size()) MAIN.postDelayed(() -> scanPart(items, end, session), 16);
        else MAIN.post(BlueTools::drainBatch);
    }

    public static synchronized void batch(Object values) {
        if (!enabled("series") || !(values instanceof List)) return;
        try {
            List<?> list = (List<?>) values;
            int size = list.size();
            if (size == 0) return;
            long time = SystemClock.elapsedRealtime();
            if (list == lastBatch.get() && size == lastSize && time - lastBatchTime < 2000) return;
            lastBatch = new WeakReference<>(values);
            lastBatchTime = time;
            lastSize = size;
            List<?> copy = new ArrayList<>(list.subList(Math.max(0, size - 128), size));
            if (batches.size() >= 4) batches.removeFirst();
            batches.addLast(copy);
            if (!scanPosted) { scanPosted = true; MAIN.post(BlueTools::drainBatch); }
        } catch (RuntimeException | LinkageError ignored) {}
    }

    private static void resetPlayback() {
        video = "";
        lastProgress = nextScan = 0;
        VideoTools.disable();
    }

    public static boolean ownsPlayer(Object panel) {
        Activity a = foreground.get();
        if (a == null || panel == null || a.isFinishing() || a.isDestroyed()) return false;
        Object host = invoke(panel, "getActivity");
        if (host != null && host != a) return false;
        Object view = playerRoot(panel);
        if (view instanceof View) {
            View v = (View) view;
            return v.isShown() && v.getRootView() == a.getWindow().peekDecorView()
                    && v.getGlobalVisibleRect(new android.graphics.Rect());
        }
        return host == a || (host == null && !panels.isEmpty() && panels.get(0).get() == panel
                && SystemClock.elapsedRealtime() - lastProgress < 2000);
    }

    private static void syncPlayer() {
        String id = SystemClock.elapsedRealtime() - lastProgress < 2000 ? video : "";
        for (int i = 0; i < panels.size(); i++) {
            Object panel = panels.get(i).get();
            if (!ownsPlayer(panel)) continue;
            Object post = panelAweme(panel);
            Object postId = invoke(post, "getAid");
            if (!(postId instanceof String) || ((String) postId).isEmpty()) continue;
            if (!id.isEmpty() && !id.equals(postId)) continue;
            video = (String) postId;
            VideoTools.onPanel(panel);
            VideoTools.onVideo(post);
            long now = SystemClock.elapsedRealtime();
            if (enabled("series") && now >= nextScan) {
                nextScan = now + 3500;
                batch(invoke(panel, "getAwemeList"));
            }
            return;
        }
        if (!video.isEmpty() && id.isEmpty()) { video = ""; VideoTools.disable(); }
    }

    public static void scheduleScreen() {
        if (framePending || active == 0 || foreground.get() == null) return;
        framePending = true;
        MAIN.postDelayed(() -> { framePending = false; schedule(); }, 16);
    }

    private static void screen(Activity a, View root) {
        if (enabled("share") || enabled("guard")) SocialTools.onScreen(a, root);
        if (enabled("editor")) ThemeEditor.onScreen(a, root);
    }

    private static void poll() {
        Activity a = foreground.get();
        if (active == 0 || a == null || a.isFinishing() || a.isDestroyed()) return;
        try {
            View root = a.getWindow().getDecorView();
            if (!root.isShown()) return;
            String owner = account();
            if (!previousAccount.equals(owner)) {
                cancelBatches();
                if (sessionStarted) {
                    resetPlayback();
                    VideoTools.clear(a);
                    CommentTracker.disable();
                    SocialTools.disable();
                }
                previousAccount = owner;
            }
            sessionStarted = true;
            if (enabled("search") || enabled("series")) syncPlayer();
            if (enabled("comments")) CommentTracker.tick(a);
            screen(a, root);
            View focused = root;
            if (Build.VERSION.SDK_INT >= 29 && !root.hasWindowFocus()) {
                for (View window : android.view.inspector.WindowInspector.getGlobalWindowViews()) {
                    if (window == root || ToolDialog.owns(window) || !window.isShown() || !window.hasWindowFocus() ||
                            !ThemeEditor.ownsWindow(a, window)) continue;
                    screen(a, window);
                    focused = window;
                }
            }
            ToolMenu.update(a, focused);
        } catch (RuntimeException | LinkageError ignored) {
            // A detached window or a changing TikTok model must not end playback.
        } finally { if (foreground.get() == a && active != 0) MAIN.postDelayed(POLL, 450); }
    }

    private static void schedule() {
        MAIN.removeCallbacks(POLL);
        if (active != 0 && foreground.get() != null) MAIN.post(POLL);
    }
    @Override public void onActivityResumed(Activity a) {
        foreground = new WeakReference<>(a);
        schedule();
    }
    @Override public void onActivityPaused(Activity a) {
        if (foreground.get() != a) return;
        foreground.clear();
        MAIN.removeCallbacks(POLL);
        ToolMenu.detach();
        resetPlayback();
    }
    @Override public void onActivityCreated(Activity a, Bundle b) {}
    @Override public void onActivityStarted(Activity a) {}
    @Override public void onActivityStopped(Activity a) {}
    @Override public void onActivityDestroyed(Activity a) {}
    @Override public void onActivitySaveInstanceState(Activity a, Bundle b) {}
}
