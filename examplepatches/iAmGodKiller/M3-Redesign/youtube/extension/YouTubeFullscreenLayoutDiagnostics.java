package app.morphe.extension.youtube.patches.fullscreen;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.os.Build;
import android.os.SystemClock;
import android.text.TextUtils;
import android.util.DisplayMetrics;
import android.view.DisplayCutout;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;

import java.lang.ref.WeakReference;
import java.util.Locale;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.youtube.patches.fullscreen.YouTubeFullscreenLayoutModel.ElementId;

/**
 * Lightweight, zero-overhead-when-disabled diagnostics collector for "Fullscreen player layout".
 * Buffers recent lifecycle/layout events in a fixed-size ring buffer and captures a compact
 * indented view tree snapshot of the fullscreen player overlay for one-tap clipboard export.
 */
final class YouTubeFullscreenLayoutDiagnostics {

    static final int HOOK_MAIN_ON_CREATE = 1;
    static final int HOOK_PLAYER_TYPE = 1 << 1;
    static final int HOOK_CONTROLS_VISIBILITY = 1 << 2;
    static final int HOOK_MORPHE_TOP_BUTTONS = 1 << 3;
    static final int HOOK_TOTAL_COUNT = 4;

    private static final int RING_CAPACITY = 200;
    private static final int MAX_TREE_DEPTH = 10;
    private static final int MAX_TREE_NODES = 260;
    private static final int MAX_DESC_CHARS = 36;
    private static final int MAX_CHILDREN_PER_NODE = 24;

    private static volatile int hookFlags;
    private static volatile boolean captureArmed;
    private static volatile boolean lastEnabledState;

    private static final Object LOCK = new Object();
    @Nullable
    private static String[] ringBuffer;
    private static int ringWriteIdx;
    private static int ringCount;
    @Nullable
    private static String lastTreeSnapshot;
    private static long lastSnapshotUptimeMs;
    @Nullable
    private static String lastResolvedSummary;
    @Nullable
    private static String lastIdsSummary;
    @Nullable
    private static String lastPlayerStateSummary;
    private static WeakReference<Activity> lastActivityRef = new WeakReference<>(null);

    private YouTubeFullscreenLayoutDiagnostics() {
    }

    static void setHookFlags(int flags) {
        hookFlags = flags;
    }

    static int getHookFlags() {
        return hookFlags;
    }

    static void setActivity(@Nullable Activity activity) {
        if (activity != null) {
            lastActivityRef = new WeakReference<>(activity);
        }
    }

    static void setEnabled(boolean enabled) {
        lastEnabledState = enabled;
        if (!enabled) {
            // Do not keep allocated ring buffer memory when the feature is turned off.
            clear();
        }
    }

    static boolean isCaptureArmed() {
        return captureArmed;
    }

    static void requestCaptureNextFullscreenFrame() {
        captureArmed = true;
        record("DIAG", "Armed one-shot fullscreen view-tree capture");
    }

    static void clear() {
        synchronized (LOCK) {
            ringBuffer = null;
            ringWriteIdx = 0;
            ringCount = 0;
            lastTreeSnapshot = null;
            lastSnapshotUptimeMs = 0L;
            lastResolvedSummary = null;
            lastIdsSummary = null;
            lastPlayerStateSummary = null;
        }
        captureArmed = false;
    }

    static void setIdsSummary(String summary) {
        synchronized (LOCK) {
            lastIdsSummary = summary;
        }
    }

    static void setPlayerStateSummary(String summary) {
        synchronized (LOCK) {
            lastPlayerStateSummary = summary;
        }
    }

    static void setResolvedSummary(String summary) {
        synchronized (LOCK) {
            lastResolvedSummary = summary;
        }
    }

    static void record(String tag, String message) {
        if (!lastEnabledState && !captureArmed) {
            return;
        }
        final long now = SystemClock.uptimeMillis();
        final String line = now + " [" + tag + "] " + message;
        synchronized (LOCK) {
            if (ringBuffer == null) {
                ringBuffer = new String[RING_CAPACITY];
            }
            ringBuffer[ringWriteIdx] = line;
            ringWriteIdx = (ringWriteIdx + 1) % RING_CAPACITY;
            if (ringCount < RING_CAPACITY) {
                ringCount++;
            }
        }
        Logger.printDebug(() -> "[FullscreenLayout:" + tag + "] " + message);
    }

    static void captureTreeIfNeeded(
            @Nullable ViewGroup controlsRoot,
            @Nullable View decor,
            boolean forceCapture,
            String reason
    ) {
        if (controlsRoot == null) {
            return;
        }
        final boolean shouldCapture;
        synchronized (LOCK) {
            shouldCapture = forceCapture || captureArmed || lastTreeSnapshot == null;
        }
        if (!shouldCapture) {
            return;
        }
        try {
            StringBuilder sb = new StringBuilder(4096);
            sb.append("reason=").append(reason)
                    .append(" root=").append(describeView(controlsRoot));
            if (decor != null) {
                sb.append(" decor=").append(decor.getWidth()).append('x').append(decor.getHeight());
            }
            sb.append('\n');

            int[] count = {0};
            dumpViewTree(controlsRoot, 0, count, sb);
            if (count[0] >= MAX_TREE_NODES) {
                sb.append("... (truncated at ").append(MAX_TREE_NODES).append(" nodes)\n");
            }
            synchronized (LOCK) {
                lastTreeSnapshot = sb.toString();
                lastSnapshotUptimeMs = SystemClock.uptimeMillis();
            }
            captureArmed = false;
            record("SNAP", "Captured fullscreen view tree (" + count[0] + " nodes, reason=" + reason + ")");
        } catch (Exception ex) {
            Logger.printException(() -> "captureTreeIfNeeded failure", ex);
        }
    }

    static String getStatusSummary() {
        int matched = countMatchedHooks();
        int events;
        boolean hasSnap;
        synchronized (LOCK) {
            events = ringCount;
            hasSnap = lastTreeSnapshot != null;
        }
        String snapState = captureArmed ? "Armed" : (hasSnap ? "Captured" : "None");
        return "Hooks: " + matched + "/" + HOOK_TOTAL_COUNT
                + " | Events: " + events
                + " | Snapshot: " + snapState;
    }

    static int countMatchedHooks() {
        int flags = hookFlags;
        int count = 0;
        for (int i = 0; i < HOOK_TOTAL_COUNT; i++) {
            if ((flags & (1 << i)) != 0) {
                count++;
            }
        }
        return count;
    }

    static String buildReport(@Nullable Context context) {
        StringBuilder sb = new StringBuilder(8192);
        sb.append("=== M3-Redesign Fullscreen Player Layout Diagnostics ===\n");
        appendDeviceAndAppInfo(sb, context);
        appendHookInfo(sb);
        appendSettingsInfo(sb);

        String ids;
        String playerState;
        String resolved;
        String snapshot;
        long snapTime;
        String[] events;
        synchronized (LOCK) {
            ids = lastIdsSummary;
            playerState = lastPlayerStateSummary;
            resolved = lastResolvedSummary;
            snapshot = lastTreeSnapshot;
            snapTime = lastSnapshotUptimeMs;

            events = new String[ringCount];
            if (ringBuffer != null && ringCount > 0) {
                int start = (ringWriteIdx - ringCount + RING_CAPACITY) % RING_CAPACITY;
                for (int i = 0; i < ringCount; i++) {
                    events[i] = ringBuffer[(start + i) % RING_CAPACITY];
                }
            }
        }

        sb.append("\n--- Runtime State ---\n");
        sb.append("playerState: ").append(playerState != null ? playerState : "none").append('\n');
        sb.append("resolvedIds: ").append(ids != null ? ids : "not yet resolved").append('\n');
        sb.append("resolvedTargets: ").append(resolved != null ? resolved : "none").append('\n');

        sb.append("\n--- Fullscreen View Tree Snapshot ---\n");
        if (snapshot != null) {
            sb.append("capturedAtUptimeMs: ").append(snapTime).append('\n');
            sb.append(snapshot);
        } else {
            sb.append("(No fullscreen snapshot captured yet. Tap 'Capture next fullscreen frame', open a video in fullscreen, then copy again.)\n");
        }

        sb.append("\n--- Recent Events (").append(events.length).append(") ---\n");
        if (events.length == 0) {
            sb.append("(empty)\n");
        } else {
            for (int i = 0; i < events.length; i++) {
                sb.append(events[i]).append('\n');
            }
        }
        return sb.toString();
    }

    static boolean copyDiagnosticsToClipboard(Context context) {
        try {
            String report = buildReport(context);
            ClipboardManager cm = (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm == null) {
                Toast.makeText(context, "Clipboard unavailable", Toast.LENGTH_SHORT).show();
                return false;
            }
            cm.setPrimaryClip(ClipData.newPlainText("M3-Redesign Fullscreen Diagnostics", report));
            Logger.printDebug(() -> "[FullscreenLayout:DIAG] Copied diagnostics report (" + report.length() + " chars)");
            Toast.makeText(
                    context,
                    "Copied fullscreen diagnostics (" + report.length() + " chars)",
                    Toast.LENGTH_SHORT
            ).show();
            return true;
        } catch (Exception ex) {
            Logger.printException(() -> "copyDiagnosticsToClipboard failure", ex);
            Toast.makeText(context, "Failed to copy diagnostics", Toast.LENGTH_SHORT).show();
            return false;
        }
    }

    private static void appendDeviceAndAppInfo(StringBuilder sb, @Nullable Context context) {
        sb.append("androidApi: ").append(Build.VERSION.SDK_INT).append(" (").append(Build.VERSION.RELEASE).append(")\n");
        sb.append("device: ").append(Build.MANUFACTURER).append(' ').append(Build.MODEL).append('\n');

        Context appCtx = context != null ? context.getApplicationContext() : lastActivityRef.get();
        if (appCtx != null) {
            try {
                PackageManager pm = appCtx.getPackageManager();
                String pkg = appCtx.getPackageName();
                PackageInfo info = pm.getPackageInfo(pkg, 0);
                sb.append("package: ").append(pkg)
                        .append(" version=").append(info.versionName).append('\n');
            } catch (Exception ignored) {
                sb.append("package: ").append(appCtx.getPackageName()).append('\n');
            }
            Resources res = appCtx.getResources();
            if (res != null) {
                Configuration cfg = res.getConfiguration();
                DisplayMetrics dm = res.getDisplayMetrics();
                String orient = cfg.orientation == Configuration.ORIENTATION_LANDSCAPE ? "landscape" : "portrait";
                boolean isTablet = cfg.smallestScreenWidthDp >= 600;
                sb.append("screen: ").append(dm.widthPixels).append('x').append(dm.heightPixels)
                        .append("px density=").append(String.format(Locale.US, "%.2f", dm.density))
                        .append(" sw=").append(cfg.smallestScreenWidthDp).append("dp")
                        .append(" orient=").append(orient)
                        .append(" tablet=").append(isTablet).append('\n');
            }
        }
        Activity act = lastActivityRef.get();
        if (act != null && act.getWindow() != null) {
            View decor = act.getWindow().getDecorView();
            if (decor != null) {
                WindowInsets insets = decor.getRootWindowInsets();
                if (insets != null) {
                    int l = insets.getSystemWindowInsetLeft();
                    int t = insets.getSystemWindowInsetTop();
                    int r = insets.getSystemWindowInsetRight();
                    int b = insets.getSystemWindowInsetBottom();
                    String cutoutInfo = "none";
                    if (Build.VERSION.SDK_INT >= 28) {
                        DisplayCutout cutout = insets.getDisplayCutout();
                        if (cutout != null) {
                            cutoutInfo = cutout.getSafeInsetLeft() + "," + cutout.getSafeInsetTop()
                                    + "," + cutout.getSafeInsetRight() + "," + cutout.getSafeInsetBottom();
                        }
                    }
                    sb.append("insets(ltrb): ").append(l).append(',').append(t)
                            .append(',').append(r).append(',').append(b)
                            .append(" cutout=").append(cutoutInfo).append('\n');
                }
            }
        }
    }

    private static void appendHookInfo(StringBuilder sb) {
        int flags = hookFlags;
        sb.append("hooks: 0x").append(Integer.toHexString(flags))
                .append(" [MainOnCreate=").append((flags & HOOK_MAIN_ON_CREATE) != 0)
                .append(", PlayerType=").append((flags & HOOK_PLAYER_TYPE) != 0)
                .append(", ControlsVis=").append((flags & HOOK_CONTROLS_VISIBILITY) != 0)
                .append(", MorpheTopButtons=").append((flags & HOOK_MORPHE_TOP_BUTTONS) != 0)
                .append("]\n");
    }

    private static void appendSettingsInfo(StringBuilder sb) {
        sb.append("enabled: ").append(YouTubeAddonSettings.FULLSCREEN_LAYOUT_ENABLED.get())
                .append(" fullscreenOnly=").append(YouTubeAddonSettings.FULLSCREEN_LAYOUT_FULLSCREEN_ONLY.get())
                .append(" compactBars=").append(YouTubeAddonSettings.FULLSCREEN_LAYOUT_COMPACT_BAR_ICONS.get())
                .append(" hideChannel=").append(YouTubeAddonSettings.FULLSCREEN_LAYOUT_HIDE_CHANNEL.get())
                .append(" gapDp=").append(YouTubeAddonSettings.FULLSCREEN_LAYOUT_GAP_DP.get()).append('\n');
        sb.append("layoutData: ").append(YouTubeAddonSettings.FULLSCREEN_LAYOUT_DATA.get()).append('\n');
        YouTubeFullscreenLayoutModel model = YouTubeFullscreenLayoutModel.load();
        sb.append("customizedItems: ").append(model.countCustomizedItems())
                .append(" hidden=").append(model.getHiddenElements().size()).append('\n');
        StringBuilder moved = new StringBuilder();
        for (ElementId id : ElementId.values()) {
            if (model.isElementMovedOrReordered(id) || model.isHidden(id)) {
                if (moved.length() > 0) moved.append(", ");
                moved.append(id.code).append("->").append(model.getZoneOf(id).code);
                if (model.isHidden(id)) moved.append("(H)");
            }
        }
        sb.append("overrides: ").append(moved.length() == 0 ? "none" : moved.toString()).append('\n');
    }

    private static void dumpViewTree(View v, int depth, int[] count, StringBuilder sb) {
        if (v == null || depth > MAX_TREE_DEPTH || count[0] >= MAX_TREE_NODES) {
            return;
        }
        count[0]++;
        for (int i = 0; i < depth; i++) {
            sb.append("  ");
        }
        sb.append(describeView(v)).append('\n');
        if (v instanceof ViewGroup vg && depth < MAX_TREE_DEPTH) {
            int n = Math.min(vg.getChildCount(), MAX_CHILDREN_PER_NODE);
            for (int i = 0; i < n; i++) {
                if (count[0] >= MAX_TREE_NODES) break;
                View c = vg.getChildAt(i);
                if (c != null) {
                    dumpViewTree(c, depth + 1, count, sb);
                }
            }
            if (vg.getChildCount() > MAX_CHILDREN_PER_NODE) {
                for (int i = 0; i <= depth; i++) {
                    sb.append("  ");
                }
                sb.append("... +").append(vg.getChildCount() - MAX_CHILDREN_PER_NODE).append(" more children\n");
            }
        }
    }

    static String describeView(View v) {
        StringBuilder sb = new StringBuilder(128);
        String fullName = v.getClass().getName();
        if (fullName.startsWith("app.morphe.")) {
            sb.append(fullName.substring("app.morphe.extension.".length()));
        } else {
            sb.append(v.getClass().getSimpleName());
        }
        sb.append("(id=").append(getIdName(v));
        int vis = v.getVisibility();
        sb.append(" vis=").append(vis == View.VISIBLE ? 'V' : (vis == View.INVISIBLE ? 'I' : 'G'));
        sb.append(" a=").append(String.format(Locale.US, "%.2f", v.getAlpha()));
        sb.append(' ').append(v.getLeft()).append(',').append(v.getTop())
                .append('-').append(v.getRight()).append(',').append(v.getBottom())
                .append(" [").append(v.getWidth()).append('x').append(v.getHeight()).append(']');
        if (Math.abs(v.getTranslationX()) > 0.5f || Math.abs(v.getTranslationY()) > 0.5f) {
            sb.append(" t=").append(Math.round(v.getTranslationX()))
                    .append(',').append(Math.round(v.getTranslationY()));
        }
        if (Math.abs(v.getScaleX() - 1f) > 0.01f || Math.abs(v.getScaleY() - 1f) > 0.01f) {
            sb.append(" s=").append(String.format(Locale.US, "%.2f,%.2f", v.getScaleX(), v.getScaleY()));
        }
        if (v.isClickable()) {
            sb.append(" clk");
        }
        if (v instanceof TextView tv) {
            CharSequence text = tv.getText();
            if (!TextUtils.isEmpty(text)) {
                sb.append(" txt=\"").append(truncate(text.toString())).append('"');
            }
            sb.append(" sp=").append(Math.round(tv.getTextSize()));
        }
        CharSequence cd = v.getContentDescription();
        if (!TextUtils.isEmpty(cd)) {
            sb.append(" cd=\"").append(truncate(cd.toString())).append('"');
        }
        sb.append(')');
        return sb.toString();
    }

    static String getIdName(View v) {
        int id = v.getId();
        if (id == View.NO_ID) {
            return "-";
        }
        try {
            return v.getResources().getResourceEntryName(id);
        } catch (Resources.NotFoundException ignored) {
            return "0x" + Integer.toHexString(id);
        }
    }

    private static String truncate(String s) {
        String clean = s.replace('\n', ' ').replace('\r', ' ');
        if (clean.length() <= MAX_DESC_CHARS) {
            return clean;
        }
        return clean.substring(0, MAX_DESC_CHARS - 3) + "...";
    }
}
