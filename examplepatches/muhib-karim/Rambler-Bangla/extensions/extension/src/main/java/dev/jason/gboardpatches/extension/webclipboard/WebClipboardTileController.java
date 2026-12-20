package dev.jason.gboardpatches.extension.webclipboard;

import android.app.ActivityManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;
import android.service.quicksettings.TileService;
import android.util.Log;

import java.util.List;
import java.util.function.Consumer;

public final class WebClipboardTileController {
    private static final String TAG = "GboardWebClipboard";

    private WebClipboardTileController() {}

    public static boolean isEnabled(SharedPreferences p) { return WebClipboardPreferences.isEnabled(p); }
    public static void setEnabled(SharedPreferences p, boolean v) { WebClipboardPreferences.setEnabled(p, v); }
    public static boolean isRuntimeActive(SharedPreferences p) { return WebClipboardPreferences.isRuntimeActive(p); }
    public static void setRuntimeActive(SharedPreferences p, boolean v) { WebClipboardPreferences.setRuntimeActive(p, v); }
    public static boolean isPairingRequired(SharedPreferences p) { return WebClipboardPreferences.isPairingRequired(p); }
    public static String getPairingCode(SharedPreferences p) { return WebClipboardPreferences.getPairingCode(p); }

    public static boolean toggle(SharedPreferences prefs) { boolean n = !isEnabled(prefs); setEnabled(prefs, n); return n; }

    public static boolean applyEnabled(Context ctx, boolean enabled) {
        if (ctx == null) return enabled;
        if (enabled && !WebClipboardLocalNetworkPermission.isGranted(ctx)) return false;
        withApp(ctx, "apply enabled state", (app, prefs) -> {
            setEnabled(prefs, enabled); setRuntimeActive(prefs, false);
            if (enabled) ClipboardSyncService.startOrUpdate(app); else ClipboardSyncService.requestStop(app);
            requestTileRefresh(app);
        });
        return enabled;
    }

    public static boolean toggle(Context ctx) { return ctx != null && applyEnabled(ctx, !isEnabled(WebClipboardPreferences.preferences(ctx))); }
    public static void applyPort(Context ctx, int port) { syncUpdate(ctx, "apply port", false, p -> WebClipboardPreferences.setPort(p, port)); }
    public static void applyPairingCode(Context ctx, String code) { syncUpdate(ctx, "apply pairing code", false, p -> WebClipboardPreferences.setPairingCode(p, code)); }

    public static void applyPairingRequired(Context ctx, boolean req) {
        syncUpdate(ctx, "apply pairing-required state", true, p -> {
            WebClipboardPreferences.setPairingRequired(p, req);
            if (req && WebClipboardPreferences.DEFAULT_PAIRING_CODE.equals(WebClipboardPreferences.getPairingCode(p))) {
                WebClipboardPreferences.regeneratePairingCode(p);
            }
        });
    }

    public static String regeneratePairingCode(Context ctx) {
        String[] res = {WebClipboardPreferences.DEFAULT_PAIRING_CODE};
        syncUpdate(ctx, "regenerate pairing code", false, p -> res[0] = WebClipboardPreferences.regeneratePairingCode(p));
        return res[0];
    }

    public static boolean isTileActive(SharedPreferences p, boolean running) { return isEnabled(p) && isRuntimeActive(p); }
    public static boolean shouldRestoreService(SharedPreferences p, boolean running) { return isEnabled(p) && !running; }
    public static boolean shouldStopService(SharedPreferences p) { return !isEnabled(p); }

    static String buildStatusSubtitle(List<String> urls) {
        if (urls != null) {
            for (String u : urls) if (u != null && u.startsWith("http://")) return u;
            for (String u : urls) if (u != null && !u.trim().isEmpty()) return u;
        }
        return "http://<phone LAN IP>:" + WebClipboardPreferences.DEFAULT_PORT + "/";
    }

    static String buildStateDescription(boolean enabled, List<String> urls) {
        return "Web Clipboard " + (enabled ? "enabled at " : "disabled. Endpoint ") + buildStatusSubtitle(urls);
    }

    public static boolean isServiceRunning(Context ctx) {
        Context app = ctx == null ? null : (ctx.getApplicationContext() != null ? ctx.getApplicationContext() : ctx);
        ActivityManager am = app == null ? null : app.getSystemService(ActivityManager.class);
        if (am == null) return false;
        try {
            List<ActivityManager.RunningServiceInfo> list = am.getRunningServices(Integer.MAX_VALUE);
            String cls = ClipboardSyncService.class.getName();
            if (list != null) for (ActivityManager.RunningServiceInfo info : list) {
                if (info != null && info.service != null && cls.equals(info.service.getClassName())) return true;
            }
        } catch (Throwable ignored) {}
        return false;
    }

    public static void markRuntimeActive(Context ctx, boolean active) {
        withApp(ctx, "mark runtime active state", (app, prefs) -> { setRuntimeActive(prefs, active); requestTileRefresh(app); });
    }

    public static void reconcileAfterPackageReplace(Context ctx) {
        withApp(ctx, "reconcile after replace", (app, prefs) -> {
            setRuntimeActive(prefs, false); if (isEnabled(prefs)) ClipboardSyncService.startOrUpdate(app); requestTileRefresh(app);
        });
    }

    public static void requestTileRefresh(Context ctx) {
        if (ctx != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            try { TileService.requestListeningState(ctx, new ComponentName(ctx, WebClipboardTileService.class)); }
            catch (Throwable t) { Log.w(TAG, "Failed to request Web Clipboard tile refresh", t); }
        }
    }

    private interface AppAction { void run(Context app, SharedPreferences prefs); }

    private static void withApp(Context ctx, String op, AppAction action) {
        if (ctx == null) return;
        Context app = ctx.getApplicationContext() != null ? ctx.getApplicationContext() : ctx;
        try { action.run(app, WebClipboardPreferences.preferences(app)); }
        catch (Throwable t) { Log.w(TAG, "Failed to " + op, t); }
    }

    private static void syncUpdate(Context ctx, String op, boolean refreshTile, Consumer<SharedPreferences> mut) {
        withApp(ctx, op, (app, prefs) -> {
            mut.accept(prefs);
            if (isEnabled(prefs)) ClipboardSyncService.startOrUpdate(app);
            if (refreshTile) requestTileRefresh(app);
        });
    }
}
