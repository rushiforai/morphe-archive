// extensions/snapchat/src/main/java/app/zaxor/extension/snapchat/SnapchatRuntime.java
package app.zaxor.extension.snapchat;

import android.app.Activity;
import android.app.Application;
import android.content.ClipData;
import android.content.ClipDescription;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ShortcutInfo;
import android.content.pm.ShortcutManager;
import android.graphics.drawable.Icon;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.PersistableBundle;

import java.lang.ref.WeakReference;
import java.util.Collections;
import java.util.concurrent.atomic.AtomicBoolean;

@SuppressWarnings("unused")
public final class SnapchatRuntime {
    public static final String SHORTCUT_ID = "zaxor_snapchat_x0r_settings";
    public static final String DEEP_LINK_SCHEME = "zaxor-snapchat";
    public static final String DEEP_LINK_HOST = "settings";
    public static final String EXTRA_OPEN_HUB = "zaxor_open_snapchat_hub";

    private static final AtomicBoolean INIT = new AtomicBoolean(false);
    private static volatile WeakReference<Activity> topAct = new WeakReference<>(null);
    private static volatile WeakReference<Activity> hostAct = new WeakReference<>(null);

    private SnapchatRuntime() {}

    private static boolean isIsolated() {
        try { return Build.VERSION.SDK_INT >= 28 && android.os.Process.isIsolated(); }
        catch (Throwable ignored) { return true; }
    }

    public static void onApplicationCreate(Application app) {
        if (app == null || isIsolated() || !INIT.compareAndSet(false, true)) return;
        try {
            SnapchatSettings.init(app);
            SnapchatLogger.init(app);
            SnapchatLogger.installCrashHandler(app);
            app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
                @Override public void onActivityCreated(Activity a, Bundle b) {
                    SnapchatSettings.init(a);
                    SnapchatWindowController.applyToActivity(a);
                    handleIntent(a, a.getIntent());
                }
                @Override public void onActivityStarted(Activity a) {
                    topAct = new WeakReference<>(a);
                    if (!(a instanceof SnapchatSettingsActivity)) hostAct = new WeakReference<>(a);
                    SnapchatWindowController.applyToActivity(a);
                }
                @Override public void onActivityResumed(Activity a) {
                    topAct = new WeakReference<>(a);
                    if (!(a instanceof SnapchatSettingsActivity)) hostAct = new WeakReference<>(a);
                    SnapchatWindowController.applyToActivity(a);

                    if (!(a instanceof SnapchatSettingsActivity)
                            && SnapchatSettings.isFeatureActive(SnapchatPatchFeature.SHOW_DISCLAIMER)
                            && !SnapchatSettings.isDisclaimerShown()) {
                        SnapchatSettings.markDisclaimerShown();
                        android.widget.Toast.makeText(
                                a,
                                SnapchatI18n.t(
                                        "Snapchat X0R: Signature spoofing is intentionally excluded; use test accounts.",
                                        "Snapchat X0R: Không giả mạo chữ ký Argos; khuyến nghị dùng tài khoản phụ."),
                                android.widget.Toast.LENGTH_LONG
                        ).show();
                    }

                }
                @Override public void onActivityPaused(Activity a) {}
                @Override public void onActivityStopped(Activity a) {}
                @Override public void onActivitySaveInstanceState(Activity a, Bundle b) {}
                @Override public void onActivityDestroyed(Activity a) {
                    if (topAct.get() == a) topAct = new WeakReference<>(null);
                    if (hostAct.get() == a) hostAct = new WeakReference<>(null);
                }
            });
            registerShortcut(app);
            SnapchatLogger.info("Snapchat X0R initialized (applied=" + SnapchatSettings.getAppliedCount() + ")");
        } catch (Throwable ignored) {}
    }

    public static void onActivityCreateBootstrap(Activity a) {
        if (a == null) return;
        Application app = a.getApplication();
        if (app != null) onApplicationCreate(app);
        SnapchatSettings.init(a);
        SnapchatWindowController.applyToActivity(a);
        handleIntent(a, a.getIntent());
    }

    public static void onActivityNewIntent(Activity a, Intent i) {
        if (a != null) handleIntent(a, i);
    }

    private static void handleIntent(Activity a, Intent intent) {
        if (intent == null || a instanceof SnapchatSettingsActivity) return;
        boolean open = intent.getBooleanExtra(EXTRA_OPEN_HUB, false);
        Uri d = intent.getData();
        if (!open && d != null && DEEP_LINK_SCHEME.equalsIgnoreCase(d.getScheme()) && DEEP_LINK_HOST.equalsIgnoreCase(d.getHost())) {
            open = true;
        }
        if (open) {
            intent.removeExtra(EXTRA_OPEN_HUB);
            if (d != null && DEEP_LINK_SCHEME.equalsIgnoreCase(d.getScheme())) intent.setData(null);
            new Handler(Looper.getMainLooper()).post(() -> {
                if (!a.isFinishing() && !a.isDestroyed()) openSettingsHub(a);
            });
        }
    }

    public static void openSettingsHub(Context ctx) {
        if (ctx == null) return;
        try {
            Intent i = new Intent(ctx, SnapchatSettingsActivity.class);
            if (!(ctx instanceof Activity)) i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            ctx.startActivity(i);
        } catch (Throwable e) { SnapchatLogger.warn("Hub launch failed", e); }
    }

    public static void refreshActiveWindow() {
        Activity h = hostAct.get();
        if (h != null && !h.isFinishing() && !h.isDestroyed()) h.runOnUiThread(() -> SnapchatWindowController.applyToActivity(h));
        Activity t = topAct.get();
        if (t != null && t != h && !t.isFinishing() && !t.isDestroyed()) t.runOnUiThread(() -> SnapchatWindowController.applyToActivity(t));
    }

    public static boolean copySensitiveToClipboard(Context ctx, String label, String text) {
        if (ctx == null || text == null) return false;
        try {
            ClipboardManager cm = (ClipboardManager) ctx.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm == null) return false;
            ClipData clip = ClipData.newPlainText(label, text);
            PersistableBundle ex = new PersistableBundle();
            ex.putBoolean("android.content.extra.IS_SENSITIVE", true);
            if (Build.VERSION.SDK_INT >= 33) ex.putBoolean(ClipDescription.EXTRA_IS_SENSITIVE, true);
            clip.getDescription().setExtras(ex);
            cm.setPrimaryClip(clip);
            return true;
        } catch (Throwable ignored) { return false; }
    }

    private static void registerShortcut(Application app) {
        try {
            ShortcutManager sm = app.getSystemService(ShortcutManager.class);
            if (sm == null) return;
            Intent launch = app.getPackageManager().getLaunchIntentForPackage(app.getPackageName());
            if (launch == null) return;
            launch.setAction(Intent.ACTION_VIEW);
            launch.setData(Uri.parse(DEEP_LINK_SCHEME + "://" + DEEP_LINK_HOST));
            launch.putExtra(EXTRA_OPEN_HUB, true);
            launch.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            ShortcutInfo.Builder b = new ShortcutInfo.Builder(app, SHORTCUT_ID)
                    .setShortLabel("Snapchat X0R")
                    .setLongLabel("Snapchat X0R · " + SnapchatI18n.t("Control Hub", "Trung tâm điều khiển"))
                    .setIntent(launch);
            int ic = app.getApplicationInfo().icon;
            if (ic != 0) b.setIcon(Icon.createWithResource(app, ic));
            sm.addDynamicShortcuts(Collections.singletonList(b.build()));
        } catch (Throwable ignored) {}
    }
}
