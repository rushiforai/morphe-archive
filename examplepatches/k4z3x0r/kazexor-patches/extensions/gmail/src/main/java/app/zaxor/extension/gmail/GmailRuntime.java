/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// extensions/gmail/src/main/java/app/zaxor/extension/gmail/GmailRuntime.java
// Java / Android API 26+ / Lifecycle coordinator, Dynamic Shortcut, Deep-Link, Settings Menu, Avatar Long-Press, Bottom Tab & App Lock for Gmail X0R

package app.zaxor.extension.gmail;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Application;
import android.content.ClipData;
import android.content.ClipDescription;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.ContextWrapper;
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
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;

import java.lang.ref.WeakReference;
import java.util.Collections;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

@SuppressWarnings("unused")
public final class GmailRuntime {

    public static final String SHORTCUT_ID = "zaxor_gmail_x0r_settings";
    public static final String DEEP_LINK_SCHEME = "zaxor-gmail";
    public static final String DEEP_LINK_HOST = "settings";
    public static final String EXTRA_OPEN_HUB = "zaxor_open_gmail_x0r_hub";
    private static final int MENU_ID_SETTINGS_HUB = 0x5A0A6D01;
    private static final int TAG_MEET_CHAT_HIDDEN = 0x5A0A6D02;
    private static final int TAG_CONFIRM_GUARD = 0x5A584722;

    private static final AtomicBoolean INITIALIZED = new AtomicBoolean(false);
    private static final AtomicInteger STARTED_ACTIVITIES = new AtomicInteger(0);
    private static volatile WeakReference<Activity> topActivity = new WeakReference<>(null);
    private static volatile WeakReference<Activity> lastHostActivity = new WeakReference<>(null);

    private GmailRuntime() {
    }

    private static boolean isIsolatedProcess() {
        try {
            return Build.VERSION.SDK_INT >= 28 && android.os.Process.isIsolated();
        } catch (Throwable ignored) {
            return true;
        }
    }

    public static void onApplicationCreate(Application app) {
        if (app == null || isIsolatedProcess() || !INITIALIZED.compareAndSet(false, true)) return;
        try {
            GmailSettings.init(app);
            GmailLogger.init(app);
            GmailLogger.installCrashHandler(app);
            registerActivityLifecycleCallbacks(app);
            registerDynamicShortcut(app);
            GmailLogger.info("Gmail X0R initialized (version=" + BuildConfig.BUNDLE_VERSION
                    + ", applied=" + GmailSettings.getAppliedCount()
                    + ", safeMode=" + GmailLogger.isSafeModeActive()
                    + ", pkg=" + app.getPackageName() + ")");
        } catch (Throwable ignored) {
        }
    }

    public static void onActivityNewIntent(Activity activity, Intent intent) {
        if (activity == null) return;
        handleHubLaunchIntentIfPresent(activity, intent);
    }

    public static void onPrepareSettingsMenu(Menu menu) {
        if (menu == null) return;
        try {
            if (menu.findItem(MENU_ID_SETTINGS_HUB) == null) {
                MenuItem item = menu.add(
                        Menu.NONE,
                        MENU_ID_SETTINGS_HUB,
                        Menu.NONE,
                        GmailI18n.t("Gmail X0R Settings", "Cài đặt Gmail X0R")
                );
                item.setShowAsAction(MenuItem.SHOW_AS_ACTION_NEVER);
            }
        } catch (Throwable ignored) {
        }
    }

    public static boolean onSettingsMenuSelected(Activity activity, MenuItem item) {
        if (activity == null || item == null || item.getItemId() != MENU_ID_SETTINGS_HUB) {
            return false;
        }
        openSettingsHub(activity);
        return true;
    }

    public static void attachAvatarLongPress(View discView) {
        if (discView == null) return;
        try {
            discView.setLongClickable(true);
            discView.setOnLongClickListener(v -> {
                Activity act = resolveActivity(v.getContext());
                if (act != null && !act.isFinishing() && !act.isDestroyed()) {
                    openSettingsHub(act);
                    return true;
                }
                return false;
            });
        } catch (Throwable ignored) {
        }
    }

    public static void applyMeetChatTabVisibility(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        if (activity instanceof GmailSettingsActivity || activity instanceof GmailNeedsMicrogActivity) return;
        try {
            View decor = activity.getWindow() != null ? activity.getWindow().getDecorView() : null;
            if (!(decor instanceof ViewGroup)) return;
            boolean hide = GmailSettings.isFeatureActive(GmailPatchFeature.HIDE_MEET_CHAT_TABS);
            syncBottomNavTabs((ViewGroup) decor, hide, 0);
        } catch (Throwable ignored) {
        }
    }

    private static void syncBottomNavTabs(ViewGroup group, boolean hide, int depth) {
        if (group == null || depth > 10) return;
        int count = group.getChildCount();
        for (int i = 0; i < count; i++) {
            View child = group.getChildAt(i);
            if (child == null) continue;
            String cls = child.getClass().getName().toLowerCase(Locale.ROOT);
            boolean isBottomBar = cls.contains("bottomnavigationview") || cls.contains("navigationbarview");
            if (isBottomBar) {
                if (hide) {
                    if (child.getVisibility() != View.GONE) {
                        child.setTag(TAG_MEET_CHAT_HIDDEN, Boolean.TRUE);
                        child.setVisibility(View.GONE);
                    }
                } else if (Boolean.TRUE.equals(child.getTag(TAG_MEET_CHAT_HIDDEN))) {
                    child.setTag(TAG_MEET_CHAT_HIDDEN, null);
                    child.setVisibility(View.VISIBLE);
                }
                continue;
            }
            if (child instanceof ViewGroup) {
                syncBottomNavTabs((ViewGroup) child, hide, depth + 1);
            }
        }
    }

    public static Activity resolveActivity(Context ctx) {
        Context cur = ctx;
        for (int depth = 0; cur != null && depth < 10; depth++) {
            if (cur instanceof Activity) return (Activity) cur;
            if (cur instanceof ContextWrapper) cur = ((ContextWrapper) cur).getBaseContext();
            else break;
        }
        return topActivity.get();
    }

    private static void handleHubLaunchIntentIfPresent(Activity activity, Intent intent) {
        if (intent == null || activity instanceof GmailSettingsActivity) return;
        boolean shouldOpen = intent.getBooleanExtra(EXTRA_OPEN_HUB, false);
        Uri data = intent.getData();
        if (!shouldOpen && data != null
                && DEEP_LINK_SCHEME.equalsIgnoreCase(data.getScheme())
                && DEEP_LINK_HOST.equalsIgnoreCase(data.getHost())) {
            shouldOpen = true;
        }
        if (shouldOpen) {
            intent.removeExtra(EXTRA_OPEN_HUB);
            if (data != null && DEEP_LINK_SCHEME.equalsIgnoreCase(data.getScheme())) {
                intent.setData(null);
            }
            new Handler(Looper.getMainLooper()).post(() -> {
                if (!activity.isFinishing() && !activity.isDestroyed()) {
                    openSettingsHub(activity);
                }
            });
        }
    }

    public static void openSettingsHub(Context context) {
        if (context == null) return;
        try {
            Intent intent = new Intent(context, GmailSettingsActivity.class);
            if (!(context instanceof Activity)) intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
        } catch (Throwable e) {
            GmailLogger.warn("Failed to open GmailSettingsActivity", e);
        }
    }

    public static void refreshActiveWindow() {
        Activity host = lastHostActivity.get();
        if (host != null && !host.isFinishing() && !host.isDestroyed()) {
            host.runOnUiThread(() -> GmailWindowController.applyToActivity(host));
        }
        Activity top = topActivity.get();
        if (top != null && top != host && !top.isFinishing() && !top.isDestroyed()) {
            top.runOnUiThread(() -> GmailWindowController.applyToActivity(top));
        }
    }

    public static boolean copySensitiveToClipboard(Context ctx, String label, String text) {
        if (ctx == null || text == null) return false;
        try {
            ClipboardManager cm = (ClipboardManager) ctx.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm == null) return false;
            ClipData clip = ClipData.newPlainText(label != null ? label : "Gmail X0R", text);
            PersistableBundle extras = new PersistableBundle();
            extras.putBoolean("android.content.extra.IS_SENSITIVE", true);
            if (Build.VERSION.SDK_INT >= 33) {
                extras.putBoolean(ClipDescription.EXTRA_IS_SENSITIVE, true);
            }
            clip.getDescription().setExtras(extras);
            cm.setPrimaryClip(clip);
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static void registerActivityLifecycleCallbacks(Application app) {
        app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override
            public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
                GmailSettings.init(activity);
                GmailWindowController.applyToActivity(activity);
                handleHubLaunchIntentIfPresent(activity, activity.getIntent());
            }

            @Override
            public void onActivityStarted(Activity activity) {
                STARTED_ACTIVITIES.incrementAndGet();
                topActivity = new WeakReference<>(activity);
                if (!(activity instanceof GmailSettingsActivity)) lastHostActivity = new WeakReference<>(activity);
                GmailWindowController.applyToActivity(activity);
            }

            @Override
            public void onActivityResumed(Activity activity) {
                topActivity = new WeakReference<>(activity);
                if (!(activity instanceof GmailSettingsActivity)) lastHostActivity = new WeakReference<>(activity);
                GmailWindowController.applyToActivity(activity);
                scheduleActionConfirmSync(activity);
                GmailAppLock.enforceIfNeeded(activity);
            }

            @Override
            public void onActivityPaused(Activity activity) {
            }

            @Override
            public void onActivityStopped(Activity activity) {
                int remaining = STARTED_ACTIVITIES.decrementAndGet();
                if (remaining <= 0) {
                    STARTED_ACTIVITIES.set(0);
                    if (!activity.isChangingConfigurations()) {
                        GmailAppLock.onAppBackgrounded();
                    }
                }
            }

            @Override
            public void onActivitySaveInstanceState(Activity activity, Bundle outState) {
            }

            @Override
            public void onActivityDestroyed(Activity activity) {
                GmailAppLock.onActivityDestroyed(activity);
                if (topActivity.get() == activity) topActivity = new WeakReference<>(null);
                if (lastHostActivity.get() == activity) lastHostActivity = new WeakReference<>(null);
            }
        });
    }

    private static void registerDynamicShortcut(Application app) {
        try {
            ShortcutManager sm = app.getSystemService(ShortcutManager.class);
            if (sm == null) return;
            Intent launch = app.getPackageManager().getLaunchIntentForPackage(app.getPackageName());
            if (launch == null) return;
            launch.setAction(Intent.ACTION_VIEW);
            launch.setData(Uri.parse(DEEP_LINK_SCHEME + "://" + DEEP_LINK_HOST));
            launch.putExtra(EXTRA_OPEN_HUB, true);
            launch.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);

            int iconRes = app.getApplicationInfo().icon;
            ShortcutInfo.Builder b = new ShortcutInfo.Builder(app, SHORTCUT_ID)
                    .setShortLabel("Gmail X0R")
                    .setLongLabel("Gmail X0R · " + GmailI18n.t("Control Hub", "Trung tâm điều khiển"))
                    .setIntent(launch);
            if (iconRes != 0) b.setIcon(Icon.createWithResource(app, iconRes));
            sm.addDynamicShortcuts(Collections.singletonList(b.build()));
        } catch (Throwable ignored) {
        }
    }

    private static void scheduleActionConfirmSync(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        if (activity instanceof GmailSettingsActivity || activity instanceof GmailNeedsMicrogActivity) return;
        if (!GmailSettings.isFeatureActive(GmailPatchFeature.CONFIRM_SEND_DELETE)) return;
        View decor = activity.getWindow() != null ? activity.getWindow().getDecorView() : null;
        if (!(decor instanceof ViewGroup)) return;
        decor.post(() -> {
            if (activity.isFinishing() || activity.isDestroyed()) return;
            if (GmailSettings.isFeatureActive(GmailPatchFeature.CONFIRM_SEND_DELETE)) {
                installActionConfirmGuards(activity, (ViewGroup) decor, 0);
            }
        });
    }

    private static void installActionConfirmGuards(Activity activity, ViewGroup group, int depth) {
        if (group == null || depth > 10) return;
        int count = group.getChildCount();
        for (int i = 0; i < count; i++) {
            View v = group.getChildAt(i);
            if (v == null) continue;
            if (v.isClickable() && !Boolean.TRUE.equals(v.getTag(TAG_CONFIRM_GUARD))) {
                String idName = resolveViewIdName(v);
                if ("send".equals(idName) || "delete".equals(idName)) {
                    final View.OnClickListener original = extractOnClickListener(v);
                    if (original != null) {
                        v.setTag(TAG_CONFIRM_GUARD, Boolean.TRUE);
                        final boolean isSend = "send".equals(idName);
                        v.setOnClickListener(clicked -> {
                            if (!GmailSettings.isFeatureActive(GmailPatchFeature.CONFIRM_SEND_DELETE)
                                    || activity.isFinishing() || activity.isDestroyed()) {
                                original.onClick(clicked);
                                return;
                            }
                            new AlertDialog.Builder(activity)
                                    .setTitle(isSend
                                            ? GmailI18n.t("Confirm send email?", "Xác nhận gửi thư?")
                                            : GmailI18n.t("Confirm delete?", "Xác nhận xóa thư?"))
                                    .setMessage(isSend
                                            ? GmailI18n.t("Double-check recipients and attachments before sending.",
                                                    "Kiểm tra lại người nhận và tệp đính kèm trước khi gửi.")
                                            : GmailI18n.t("This conversation will be moved to Trash.",
                                                    "Thư sẽ được chuyển vào Thùng rác."))
                                    .setNegativeButton(android.R.string.cancel, null)
                                    .setPositiveButton(isSend
                                            ? GmailI18n.t("Send", "Gửi ngay")
                                            : GmailI18n.t("Delete", "Xóa"), (d, w) -> original.onClick(clicked))
                                    .show();
                        });
                    }
                }
            }
            if (v instanceof ViewGroup) {
                installActionConfirmGuards(activity, (ViewGroup) v, depth + 1);
            }
        }
    }

    private static String resolveViewIdName(View v) {
        int id = v.getId();
        if (id == View.NO_ID) return "";
        try {
            return v.getResources().getResourceEntryName(id);
        } catch (Throwable ignored) {
            return "";
        }
    }

    private static View.OnClickListener extractOnClickListener(View v) {
        try {
            java.lang.reflect.Field infoField = View.class.getDeclaredField("mListenerInfo");
            infoField.setAccessible(true);
            Object info = infoField.get(v);
            if (info == null) return null;
            java.lang.reflect.Field clickField = info.getClass().getDeclaredField("mOnClickListener");
            clickField.setAccessible(true);
            Object listener = clickField.get(info);
            return listener instanceof View.OnClickListener ? (View.OnClickListener) listener : null;
        } catch (Throwable ignored) {
            return null;
        }
    }
}
