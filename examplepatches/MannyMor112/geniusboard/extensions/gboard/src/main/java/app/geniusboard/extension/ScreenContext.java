package app.geniusboard.extension;

import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Rect;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.SystemClock;
import android.util.Log;
import android.util.SparseArray;
import android.view.View;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.accessibility.AccessibilityWindowInfo;
import android.view.inputmethod.EditorInfo;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Holds the text the user can currently see, in memory only. */
final class ScreenContext {
    private static final String TAG = "GeniusBoardScreen";
    private static final int MAX_CURRENT_CHARS = 1000;
    private static final int MAX_RECENT_CHARS = 300;
    private static final int MAX_RECENT_APPS = 2;
    private static final int MAX_NODES = 600;
    private static final long MAX_WALK_MS = 400L;
    private static final long REFRESH_AFTER_MS = 4_000L;
    private static final long RECENT_TTL_MS = 10 * 60_000L;

    private static final class Snapshot {
        final String packageName;
        final String app;
        final String text;
        final long atMs;

        Snapshot(String packageName, String app, String text) {
            this.packageName = packageName;
            this.app = app;
            this.text = text;
            this.atMs = SystemClock.elapsedRealtime();
        }
    }

    private static final Object LOCK = new Object();
    private static final Handler WORKER;

    /** App being typed in, or null when it must not be read. */
    private static volatile String typingPackage;
    private static volatile long lastCaptureMs;
    private static volatile String lastShared = "";
    private static Snapshot current;
    /** Oldest first. */
    private static final Map<String, Snapshot> RECENT = new LinkedHashMap<>();
    private static Runnable pendingAppCapture;

    static {
        HandlerThread thread = new HandlerThread("geniusboard-screen");
        thread.start();
        WORKER = new Handler(thread.getLooper());
    }

    private ScreenContext() {}

    static boolean isServiceOn() {
        return GeniusBoardScreenService.get() != null;
    }

    static void clear() {
        synchronized (LOCK) {
            current = null;
            RECENT.clear();
            lastShared = "";
        }
    }

    static void onTypingStarted(Context ctx, EditorInfo info, boolean sensitive) {
        String pkg = info == null ? null : info.packageName;
        boolean incognito = info != null
                && (info.imeOptions & EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING) != 0;
        if (pkg == null || sensitive || incognito || !GeniusBoardConfig.isScreenContext(ctx)) {
            onTypingStopped();
            return;
        }
        synchronized (LOCK) {
            if (current != null && !current.packageName.equals(pkg)) current = null;
        }
        typingPackage = pkg;
        Context appCtx = ctx.getApplicationContext();
        lastCaptureMs = SystemClock.elapsedRealtime();
        // Let the app finish moving its content above the keyboard first.
        WORKER.postDelayed(() -> captureCurrent(appCtx, pkg), 250L);
    }

    static void onTypingStopped() {
        typingPackage = null;
        synchronized (LOCK) {
            current = null;
        }
    }

    static void onTyping(Context ctx) {
        String pkg = typingPackage;
        long now = SystemClock.elapsedRealtime();
        if (pkg == null || now - lastCaptureMs < REFRESH_AFTER_MS) return;
        lastCaptureMs = now;
        Context appCtx = ctx.getApplicationContext();
        WORKER.post(() -> captureCurrent(appCtx, pkg));
    }

    /** An app came to the front. Only used when the user asked GeniusBoard to follow them between apps. */
    static void onAppShown(Context ctx, String pkg) {
        if (!GeniusBoardConfig.isScreenContext(ctx) || !GeniusBoardConfig.isScreenFollow(ctx)) return;
        if (pkg.equals(ctx.getPackageName()) || "com.android.systemui".equals(pkg)) return;
        WORKER.post(() -> {
            if (pendingAppCapture != null) WORKER.removeCallbacks(pendingAppCapture);
            pendingAppCapture = () -> {
                if (isLauncher(ctx, pkg)) return;
                Snapshot shot = read(ctx, pkg, MAX_CURRENT_CHARS);
                synchronized (LOCK) {
                    RECENT.remove(pkg);
                    if (shot != null) remember(shot);
                }
            };
            WORKER.postDelayed(pendingAppCapture, 1_200L);
        });
    }

    private static void captureCurrent(Context ctx, String pkg) {
        if (!pkg.equals(typingPackage)) return;
        Snapshot shot = read(ctx, pkg, MAX_CURRENT_CHARS);
        synchronized (LOCK) {
            if (!pkg.equals(typingPackage)) return;
            current = shot;
            if (GeniusBoardConfig.isScreenFollow(ctx)) {
                RECENT.remove(pkg);
                if (shot != null) remember(shot);
            }
        }
    }

    /** Caller holds LOCK. Keeps one extra entry because the app being typed in is not repeated in the prompt. */
    private static void remember(Snapshot shot) {
        RECENT.put(shot.packageName, shot);
        Iterator<String> oldest = RECENT.keySet().iterator();
        while (RECENT.size() > MAX_RECENT_APPS + 1 && oldest.hasNext()) {
            oldest.next();
            oldest.remove();
        }
    }

    /** What to send with the next request, or an empty string. */
    static String forPrompt(Context ctx) {
        if (typingPackage == null || !GeniusBoardConfig.isScreenContext(ctx) || !isServiceOn()) return "";
        String text = describe(ctx);
        if (!text.isEmpty()) lastShared = text;
        return text;
    }

    /** The exact text last sent to the AI, shown in settings. */
    static String lastShared() {
        return lastShared;
    }

    private static String describe(Context ctx) {
        StringBuilder sb = new StringBuilder();
        synchronized (LOCK) {
            if (GeniusBoardConfig.isScreenFollow(ctx)) {
                long now = SystemClock.elapsedRealtime();
                RECENT.values().removeIf(s -> now - s.atMs > RECENT_TTL_MS);
                String skip = current == null ? typingPackage : current.packageName;
                List<Snapshot> others = new ArrayList<>();
                for (Snapshot s : RECENT.values()) {
                    if (!s.packageName.equals(skip)) others.add(s);
                }
                for (int i = Math.max(0, others.size() - MAX_RECENT_APPS); i < others.size(); i++) {
                    Snapshot s = others.get(i);
                    String text = s.text.length() > MAX_RECENT_CHARS ? s.text.substring(0, MAX_RECENT_CHARS) + "…" : s.text;
                    sb.append("[Seen earlier in ").append(s.app).append("]\n").append(text).append("\n\n");
                }
            }
            if (current != null) {
                sb.append("[Now typing in ").append(current.app).append("]\n").append(current.text);
            }
        }
        return sb.toString().trim();
    }

    /** Reads this app's own settings screen, so the user can confirm that screen reading works. */
    static String readOwnScreen(Context ctx) {
        String pkg = ctx.getPackageName();
        List<ScreenText.Line> lines = new ArrayList<>();
        Rect screen = new Rect();
        if (!collect(pkg, lines, screen)) return "";
        return ScreenText.format(lines, pkg, screen.left, screen.right, false, 200);
    }

    private static Snapshot read(Context ctx, String pkg, int maxChars) {
        try {
            if (pkg.equals(ctx.getPackageName())) return null;
            String app = appLabel(ctx, pkg);
            if (ScreenText.isPrivateApp(pkg, app, GeniusBoardConfig.getScreenBlockList(ctx))) return null;
            List<ScreenText.Line> lines = new ArrayList<>();
            Rect screen = new Rect();
            if (!collect(pkg, lines, screen)) return null;
            boolean rtl = ctx.getResources().getConfiguration().getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;
            String text = ScreenText.format(lines, pkg, screen.left, screen.right, rtl, maxChars);
            Log.i(TAG, "read lines=" + lines.size() + " chars=" + text.length());
            return text.isEmpty() ? null : new Snapshot(pkg, app, text);
        } catch (Throwable t) {
            Log.w(TAG, "Screen read failed: " + t);
            return null;
        }
    }

    /** Returns false when the app's window is not available or shows a password box. */
    private static boolean collect(String pkg, List<ScreenText.Line> lines, Rect screen) {
        AccessibilityNodeInfo root = findRoot(pkg);
        if (root == null) return false;
        root.getBoundsInScreen(screen);
        long deadline = SystemClock.elapsedRealtime() + MAX_WALK_MS;
        Deque<AccessibilityNodeInfo> stack = new ArrayDeque<>();
        stack.push(root);
        int visited = 0;
        Rect bounds = new Rect();
        while (!stack.isEmpty()) {
            // An unfinished walk may have missed a password box, so it is not used.
            if (++visited > MAX_NODES || SystemClock.elapsedRealtime() > deadline) {
                Log.i(TAG, "screen too large to check, skipped");
                return false;
            }
            AccessibilityNodeInfo node = stack.pop();
            if (!node.isVisibleToUser()) continue;
            if (node.isPassword()) return false;
            if (!node.isEditable()) {
                CharSequence text = node.getText();
                // Some apps draw whole messages themselves and only describe them; short descriptions are button names.
                if (text == null || text.length() == 0) {
                    CharSequence description = node.getContentDescription();
                    if (node.getChildCount() == 0 && description != null && description.length() >= 20) text = description;
                }
                if (text != null && text.length() > 0) {
                    node.getBoundsInScreen(bounds);
                    lines.add(new ScreenText.Line(text.toString(), bounds.left, bounds.top, bounds.right));
                }
            }
            for (int i = node.getChildCount() - 1; i >= 0; i--) {
                AccessibilityNodeInfo child = node.getChild(i);
                if (child != null) stack.push(child);
            }
        }
        return true;
    }

    private static AccessibilityNodeInfo findRoot(String pkg) {
        GeniusBoardScreenService service = GeniusBoardScreenService.get();
        if (service == null) return null;
        AccessibilityNodeInfo active = service.getRootInActiveWindow();
        if (matches(active, pkg)) return active;
        SparseArray<List<AccessibilityWindowInfo>> displays = service.getWindowsOnAllDisplays();
        for (int i = 0; i < displays.size(); i++) {
            for (AccessibilityWindowInfo window : displays.valueAt(i)) {
                if (window.getType() != AccessibilityWindowInfo.TYPE_APPLICATION) continue;
                AccessibilityNodeInfo root = window.getRoot();
                if (matches(root, pkg)) return root;
            }
        }
        return null;
    }

    private static boolean matches(AccessibilityNodeInfo root, String pkg) {
        return root != null && root.getPackageName() != null && pkg.contentEquals(root.getPackageName());
    }

    private static boolean isLauncher(Context ctx, String pkg) {
        ResolveInfo home = ctx.getPackageManager().resolveActivity(
                new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME), PackageManager.MATCH_DEFAULT_ONLY);
        return home != null && home.activityInfo != null && pkg.equals(home.activityInfo.packageName);
    }

    private static String appLabel(Context ctx, String pkg) {
        try {
            PackageManager pm = ctx.getPackageManager();
            return pm.getApplicationLabel(pm.getApplicationInfo(pkg, 0)).toString();
        } catch (PackageManager.NameNotFoundException e) {
            return pkg;
        }
    }
}
