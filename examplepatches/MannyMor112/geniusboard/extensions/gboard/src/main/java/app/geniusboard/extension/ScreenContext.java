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
import java.util.List;

/** Collects what the user can see and what they send into {@link ChatMemory}, in memory only. */
final class ScreenContext {
    private static final String TAG = "GeniusBoardScreen";
    private static final int MAX_CURRENT_CHARS = 2400;
    private static final int MAX_RECENT_CHARS = 300;
    private static final int MAX_RECENT_APPS = 2;
    private static final int MAX_NODES = 600;
    private static final long MAX_WALK_MS = 400L;
    private static final long REFRESH_AFTER_MS = 4_000L;
    /** Until the screen has been read, the last chat of this app may be a different one than the chat now open. */
    private static final long FIRST_READ_MS = 1_200L;

    private static final Object LOCK = new Object();
    private static final Handler WORKER;

    /** App being typed in, or null when it must not be read. */
    private static volatile String typingPackage;
    private static volatile long lastCaptureMs;
    private static volatile long waitForReadUntilMs;
    /** Guarded by LOCK. */
    private static final ChatMemory MEMORY = new ChatMemory();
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

    /** Whether the app now being typed in may be read. */
    static boolean isReading(Context ctx) {
        return typingPackage != null && GeniusBoardConfig.isScreenContext(ctx) && isServiceOn();
    }

    /** The user switched the AI off: stop reading and forget the chat that is open now. */
    static void onSwitchedOff() {
        String pkg = typingPackage;
        typingPackage = null;
        synchronized (LOCK) {
            if (pkg != null) MEMORY.forgetLatest(pkg);
        }
    }

    /** Forgets everything seen or typed so far. */
    static void clear() {
        synchronized (LOCK) {
            MEMORY.clear();
        }
    }

    static void onTypingStarted(Context ctx, EditorInfo info, boolean sensitive) {
        String pkg = info == null ? null : info.packageName;
        boolean incognito = info != null
                && (info.imeOptions & EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING) != 0;
        if (pkg == null || sensitive || incognito || !GeniusBoardConfig.isEnabled(ctx)) {
            onTypingStopped(ctx);
            return;
        }
        typingPackage = pkg;
        if (!GeniusBoardConfig.isScreenContext(ctx)) return;
        Context appCtx = ctx.getApplicationContext();
        lastCaptureMs = SystemClock.elapsedRealtime();
        waitForReadUntilMs = lastCaptureMs + FIRST_READ_MS;
        // Let the app finish moving its content above the keyboard first.
        WORKER.postDelayed(() -> captureCurrent(appCtx, pkg), 250L);
    }

    static void onTypingStopped(Context ctx) {
        typingPackage = null;
        if (GeniusBoardConfig.getMemoryMinutes(ctx) == 0 && !GeniusBoardConfig.isScreenFollow(ctx)) clear();
    }

    static void onTyping(Context ctx) {
        String pkg = typingPackage;
        long now = SystemClock.elapsedRealtime();
        if (pkg == null || !GeniusBoardConfig.isScreenContext(ctx) || now - lastCaptureMs < REFRESH_AFTER_MS) return;
        lastCaptureMs = now;
        Context appCtx = ctx.getApplicationContext();
        WORKER.post(() -> captureCurrent(appCtx, pkg));
    }

    /** The user sent {@code text}, so later messages in the same app can build on it. */
    static void onSent(Context ctx, String text) {
        String pkg = typingPackage;
        if (pkg == null || GeniusBoardConfig.getMemoryMinutes(ctx) == 0) return;
        Context appCtx = ctx.getApplicationContext();
        WORKER.post(() -> {
            String app = appLabel(appCtx, pkg);
            if (ScreenText.isPrivateApp(pkg, app, GeniusBoardConfig.getScreenBlockList(appCtx))) return;
            String clean = SecretFilter.clean(text);
            synchronized (LOCK) {
                if (GeniusBoardConfig.isEnabled(appCtx)) MEMORY.sent(pkg, app, clean, SystemClock.elapsedRealtime());
            }
        });
    }

    /** An app came to the front. Only used when the user asked GeniusBoard to follow them between apps. */
    static void onAppShown(Context ctx, String pkg) {
        if (!GeniusBoardConfig.isEnabled(ctx) || !GeniusBoardConfig.isScreenContext(ctx)
                || !GeniusBoardConfig.isScreenFollow(ctx)) return;
        if (pkg.equals(ctx.getPackageName()) || "com.android.systemui".equals(pkg)) return;
        WORKER.post(() -> {
            if (pendingAppCapture != null) WORKER.removeCallbacks(pendingAppCapture);
            pendingAppCapture = () -> {
                if (!isLauncher(ctx, pkg)) read(ctx, pkg);
            };
            WORKER.postDelayed(pendingAppCapture, 1_200L);
        });
    }

    private static void captureCurrent(Context ctx, String pkg) {
        if (pkg.equals(typingPackage)) read(ctx, pkg);
    }

    /** What to send with the next request, or an empty string. */
    static String forPrompt(Context ctx) {
        String pkg = typingPackage;
        if (pkg == null) return "";
        int minutes = GeniusBoardConfig.getMemoryMinutes(ctx);
        boolean follow = GeniusBoardConfig.isScreenContext(ctx) && GeniusBoardConfig.isScreenFollow(ctx);
        long now = SystemClock.elapsedRealtime();
        boolean reading = isReading(ctx) && now < waitForReadUntilMs;
        synchronized (LOCK) {
            MEMORY.expire(now, Math.max(10, minutes) * 60_000L);
            return MEMORY.describe(pkg, follow ? MAX_RECENT_APPS : 0, MAX_RECENT_CHARS, reading ? 0 : MAX_CURRENT_CHARS);
        }
    }

    /** Reads this app's own settings screen, so the user can confirm that screen reading works. */
    static String readOwnScreen(Context ctx) {
        String pkg = ctx.getPackageName();
        List<ScreenText.Line> lines = new ArrayList<>();
        Rect screen = new Rect();
        if (!collect(pkg, lines, screen)) return "";
        String text = String.join("\n", ScreenText.clean(lines, pkg, screen.left, screen.right, false));
        return text.length() > 200 ? text.substring(0, 200) + "…" : text;
    }

    /** Adds what {@code pkg} shows now to the memory. */
    private static void read(Context ctx, String pkg) {
        try {
            if (pkg.equals(ctx.getPackageName())) return;
            String app = appLabel(ctx, pkg);
            if (ScreenText.isPrivateApp(pkg, app, GeniusBoardConfig.getScreenBlockList(ctx))) return;
            List<ScreenText.Line> raw = new ArrayList<>();
            Rect screen = new Rect();
            if (!collect(pkg, raw, screen)) return;
            boolean rtl = ctx.getResources().getConfiguration().getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;
            List<String> lines = ScreenText.clean(raw, pkg, screen.left, screen.right, rtl);
            synchronized (LOCK) {
                // Switched off while this was being read.
                if (!GeniusBoardConfig.isEnabled(ctx) || !GeniusBoardConfig.isScreenContext(ctx)) return;
                MEMORY.see(pkg, app, ScreenText.title(lines), lines, SystemClock.elapsedRealtime());
                if (pkg.equals(typingPackage)) waitForReadUntilMs = 0L;
            }
            Log.i(TAG, "read lines=" + lines.size());
        } catch (Throwable t) {
            Log.w(TAG, "Screen read failed: " + t);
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
