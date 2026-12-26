/*
 * Forked from https://github.com/SysAdminDoc/HushTelegram at 8c54a1d (GPL-3.0),
 * modified for HushPinterest (Pinterest), 2026.
 *
 * Forked from https://github.com/SysAdminDoc/HushThreads at b141524 (GPL-3.0),
 * modified for HushTelegram (Telegram), 2026.
 *
 * Forked from https://github.com/SysAdminDoc/Hushfacebook at c15d4f79 (GPL-3.0),
 * modified for HushThreads (Threads), 2026.
 *
 * Copyright 2026 Hushfacebook contributors
 * https://github.com/SysAdminDoc/Hushfacebook
 *
 * Built on SysAdminDoc/hushfeed (GPL-3.0).
 */
package app.hushpinterest.extension.pinterest.settings;

import android.app.Activity;
import android.app.Application;
import android.app.FragmentManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.Intent;
import android.content.pm.ShortcutInfo;
import android.content.pm.ShortcutManager;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.drawable.Icon;
import android.os.Build;
import android.os.Bundle;
import android.os.SystemClock;
import android.view.View;

import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;

import java.lang.ref.WeakReference;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

import app.hushpinterest.extension.pinterest.actions.DownloadLedger;
import app.hushpinterest.extension.pinterest.privacy.RecentsPreview;
import app.hushpinterest.extension.pinterest.ui.AmoledBlack;
import app.hushpinterest.extension.pinterest.ui.PinterestToasts;
import app.hushpinterest.extension.pinterest.ui.CustomFont;
import app.hushpinterest.extension.pinterest.ui.LandingTab;
import app.hushpinterest.extension.pinterest.ui.SplashLogo;
import app.hushpinterest.extension.shared.L10n;
import app.hushpinterest.extension.shared.Logger;
import app.hushpinterest.extension.shared.ResourceType;
import app.hushpinterest.extension.shared.ResourceUtils;
import app.hushpinterest.extension.shared.Utils;
import app.hushpinterest.extension.shared.settings.preference.ReopenSettingsAfterRestart;

/**
 * How the HushPinterest screen is reached.
 *
 * <p>Inside Pinterest, a long press on the Pinterest logo at the top of the home feed opens it over
 * that screen (see {@link #onGreetingHeader}).
 *
 * <p>From the home screen, a long-press shortcut on Pinterest's launcher icon opens Pinterest's launcher
 * activity with {@link #EXTRA_OPEN_SETTINGS}. From Android's App info page for Pinterest, "Additional
 * settings in the app" opens it too: the patch adds an activity alias for
 * {@link Intent#ACTION_APPLICATION_PREFERENCES} that points at the same launcher activity. The launcher
 * reports its startup intent here, and both it and the home activity report {@code onNewIntent}. The
 * next Pinterest activity to resume shows the screen as a full screen dialog. The shortcut is kept
 * first among Pinterest's own, because a launcher shows only the first few, and some launchers have no
 * shortcut menu at all.
 */
@SuppressWarnings("unused")
public final class SettingsEntry {
    public static final String EXTRA_OPEN_SETTINGS = "app.hushpinterest.extension.pinterest.OPEN_SETTINGS";
    static final String SHORTCUT_ID = "hushpinterest_settings";

    /**
     * Pinterest's exported launcher activity. The patch's App info alias points at it too, so both
     * ways in arrive at the activity Pinterest itself starts from the icon.
     */
    static final String LAUNCHER_ACTIVITY = "com.pinterest.activity.PinterestActivity";
    static final String DIALOG_TAG = "hushpinterest_settings";

    /** The Pinterest logo in the home feed's greeting header, by its resource name. */
    static final String LOGO_ID = "home_feed_greeting_header_logotype";
    private static final View.OnLongClickListener LOGO_PRESS = SettingsEntry::openFromLogo;
    /** The bottom bar's Home tab, by the id Pinterest gives it. */
    static final String HOME_TAB_ID = "bottom_nav_home_icon";
    /** Logos that already open the screen, so a header bound again doesn't read ours as Pinterest's. */
    private static final Set<View> watchedLogos = Collections.newSetFromMap(new WeakHashMap<>());

    /** A request older than this is dropped rather than opened over some later screen. */
    private static final long REQUEST_LIFETIME_MS = 30_000;

    private static volatile boolean openPending;
    private static volatile long requestedAt;
    /**
     * The page the next open lands on, or null for the first page. Set by a restart from the
     * restart row, kept while the screen is opened again over a later activity, and dropped
     * once the person closes it or asks for it another way.
     */
    private static volatile String requestedPage;
    private static volatile boolean callbacksRegistered;
    /** The activity the screen was last shown over, while the person hasn't closed it. */
    private static WeakReference<Activity> host;
    private static volatile boolean closedByUser;
    /** The long label last pushed, or found already on the shortcut, in this process. */
    private static volatile String publishedLabel;
    /** A check of the shortcut's place is waiting for the background thread. */
    private static final AtomicBoolean keepFirstQueued = new AtomicBoolean();

    private SettingsEntry() {
    }

    /**
     * Injected before each return of the application's {@code onCreate}, after Pinterest's own
     * startup. Watches every Pinterest activity, so a pending open lands on whichever one resumes
     * next: signed out, the launcher hands straight over to the login screen. Also where the
     * release check, when it's on, asks at most once a day, on a worker, and a kept backup file
     * catches up with the settings. From here on HushPinterest's
     * messages use Pinterest's own toasts where they can. A start that the settings screen's
     * restart row asked for opens the screen again, on the page it was on. Hide recent apps preview
     * watches the screens from here too.
     */
    public static void onApplicationCreate(Context context) {
        PinterestToasts.install();
        try {
            if (!Utils.isMainProcess()) return;
            // Before any screen exists, so every text that never asks for a font draws in the picked one.
            CustomFont.onPinterestStart(context);
            if (context instanceof Application && !callbacksRegistered) {
                ((Application) context).registerActivityLifecycleCallbacks(new OpenWhenResumed());
                callbacksRegistered = true;
            }
            ReopenSettingsAfterRestart.reopenIfPending(SettingsEntry::reopenOn);
            SplashLogo.install(context);
            AmoledBlack.install(context);
            RecentsPreview.install(context);
        } catch (Exception ex) {
            Logger.printException(() -> "Settings entry: could not watch activities", ex);
        }
        ReleaseCheck.onPinterestStart();
        BackupFile.onPinterestStart();
        DownloadLedger.onStart(context);
        publishShortcut(context);
    }

    private static void publishShortcut(Context context) {
        final Context app = context.getApplicationContext() != null ? context.getApplicationContext() : context;
        Utils.runOnBackgroundThread(() -> publishShortcutNow(app));
    }

    /**
     * Labels the shortcut again once Pinterest has set its own language. That happens after the
     * application starts, so a label published then is in the phone's language, and it stayed
     * that way next to a screen in Pinterest's. A string compare while the label still matches.
     */
    static void relabelIfStale(Context context) {
        try {
            if (!L10n.t(context, "HushPinterest settings").equals(publishedLabel)) publishShortcut(context);
        } catch (Exception ex) {
            Logger.printException(() -> "Settings entry: could not check the shortcut's label", ex);
        }
    }

    /**
     * Publishes the launcher shortcut, labels it again when Pinterest's language has changed, or puts
     * it back in front when Pinterest's own went ahead of it, on the thread it's called on.
     * Package-visible for tests.
     */
    static void publishShortcutNow(Context app) {
        try {
            ShortcutManager manager = app.getSystemService(ShortcutManager.class);
            if (manager == null) return;
            String longLabel = L10n.t(app, "HushPinterest settings");
            // Set before the attempt, so a shortcut that can't be pushed isn't tried on every screen.
            publishedLabel = longLabel;
            ShortcutInfo existing = ours(manager);
            // One labelled in another language, or behind Pinterest's own, is pushed again below.
            if (existing != null && existing.getRank() == 0
                    && longLabel.contentEquals(existing.getLongLabel())) return;
            push(manager, shortcut(app, longLabel), existing != null);
            Logger.printInfo(() -> "Settings entry: launcher shortcut published");
        } catch (Exception ex) {
            Logger.printException(() -> "Settings entry: could not publish the shortcut", ex);
        }
    }

    /**
     * Puts the shortcut back in front of Pinterest's own, keeping the label it has, or publishes it
     * when Pinterest's call removed it. The label is kept because the process Pinterest pushes from may
     * not have Pinterest's language yet, and the next screen relabels it anyway. Package-visible for
     * tests.
     */
    static void keepFirstNow(Context app) {
        try {
            ShortcutManager manager = app.getSystemService(ShortcutManager.class);
            if (manager == null) return;
            ShortcutInfo existing = ours(manager);
            if (existing == null) {
                publishShortcutNow(app);
                return;
            }
            final int rank = existing.getRank();
            if (rank == 0) return;
            CharSequence label = existing.getLongLabel();
            push(manager, shortcut(app, label != null ? label : L10n.t(app, "HushPinterest settings")), true);
            Logger.printInfo(() -> "Settings entry: launcher shortcut moved back in front from rank " + rank);
        } catch (Exception ex) {
            Logger.printException(() -> "Settings entry: could not put the shortcut back in front", ex);
        }
    }

    /**
     * Publishes [shortcut] at the front. From Android 11 a push evicts the lowest-ranked dynamic
     * shortcut when Pinterest's own fill the limit. Android 10 has no push, so an add does the same:
     * it updates the shortcut in place when [present], and otherwise makes room first by
     * taking off the last one, as a push would, since an add past the limit throws.
     */
    private static void push(ShortcutManager manager, ShortcutInfo shortcut, boolean present) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            manager.pushDynamicShortcut(shortcut);
            return;
        }
        if (!present) {
            List<ShortcutInfo> shown = manager.getDynamicShortcuts();
            if (shown.size() >= manager.getMaxShortcutCountPerActivity()) {
                ShortcutInfo last = null;
                for (ShortcutInfo candidate : shown) {
                    if (last == null || candidate.getRank() >= last.getRank()) last = candidate;
                }
                if (last != null) manager.removeDynamicShortcuts(Collections.singletonList(last.getId()));
            }
        }
        manager.addDynamicShortcuts(Collections.singletonList(shortcut));
    }

    /** The HushPinterest shortcut among the dynamic ones, or null. */
    private static ShortcutInfo ours(ShortcutManager manager) {
        for (ShortcutInfo existing : manager.getDynamicShortcuts()) {
            if (SHORTCUT_ID.equals(existing.getId())) return existing;
        }
        return null;
    }

    private static ShortcutInfo shortcut(Context app, CharSequence longLabel) {
        Intent intent = new Intent(Intent.ACTION_VIEW)
                .setComponent(new ComponentName(app.getPackageName(), LAUNCHER_ACTIVITY))
                .putExtra(EXTRA_OPEN_SETTINGS, true)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        return new ShortcutInfo.Builder(app, SHORTCUT_ID)
                .setShortLabel("HushPinterest")
                .setLongLabel(longLabel)
                .setIcon(Icon.createWithAdaptiveBitmap(shortcutIcon()))
                .setIntent(intent)
                // The platform puts the newest push first among equal ranks.
                .setRank(0)
                .build();
    }

    // Pinterest's own calls that change its dynamic shortcuts come here instead: the patch sends each
    // ShortcutManager call of these names to the method of the same name here, the manager first.
    // Pinterest pushes its own shortcuts at rank 0, and the platform puts the newest push first, so
    // the HushPinterest shortcut sank to the end of the list, where a launcher showing three or four
    // cut it off. Pinterest's call runs as it did, with the same answer and the same exceptions, and
    // then the HushPinterest shortcut goes back in front.

    /**
     * ShortcutManager's push exists from Android 11 only, so Pinterest's own call, which this stands
     * in for, never runs on anything older.
     */
    @RequiresApi(Build.VERSION_CODES.R)
    public static void pushDynamicShortcut(ShortcutManager manager, ShortcutInfo shortcut) {
        manager.pushDynamicShortcut(shortcut);
        keepFirst();
    }

    public static boolean addDynamicShortcuts(ShortcutManager manager, List<ShortcutInfo> shortcuts) {
        boolean added = manager.addDynamicShortcuts(shortcuts);
        keepFirst();
        return added;
    }

    /** Replaces every dynamic shortcut, the HushPinterest one too, which is published again after. */
    public static boolean setDynamicShortcuts(ShortcutManager manager, List<ShortcutInfo> shortcuts) {
        boolean set = manager.setDynamicShortcuts(shortcuts);
        keepFirst();
        return set;
    }

    public static boolean updateShortcuts(ShortcutManager manager, List<ShortcutInfo> shortcuts) {
        boolean updated = manager.updateShortcuts(shortcuts);
        keepFirst();
        return updated;
    }

    public static void removeAllDynamicShortcuts(ShortcutManager manager) {
        manager.removeAllDynamicShortcuts();
        keepFirst();
    }

    /**
     * Checks the shortcut on a background thread, once however many of Pinterest's calls ask. The
     * flag drops as the check starts, so a call that lands during it asks for another.
     */
    private static void keepFirst() {
        try {
            Context context = Utils.getContext();
            if (context == null || !keepFirstQueued.compareAndSet(false, true)) return;
            final Context app = context.getApplicationContext() != null ? context.getApplicationContext() : context;
            boolean queued = Utils.runOnBackgroundThread(() -> {
                keepFirstQueued.set(false);
                keepFirstNow(app);
            });
            if (!queued) keepFirstQueued.set(false);
        } catch (Throwable t) {
            keepFirstQueued.set(false);
            Logger.printException(() -> "Settings entry: could not check the shortcut after Pinterest's own", t);
        }
    }

    /** Injected at the start of Pinterest's launcher activity's {@code onCreate}. */
    public static void onActivityCreate(Activity activity) {
        try {
            noteIntent(activity.getIntent());
            LandingTab.onLauncherCreate(activity, openPending);
        } catch (Exception ex) {
            Logger.printException(() -> "Settings entry: onActivityCreate failure", ex);
        }
    }

    /** Injected at the start of the launcher and home activities' {@code onNewIntent}. */
    public static void onNewIntent(Activity activity, Intent intent) {
        try {
            noteIntent(intent);
        } catch (Exception ex) {
            Logger.printException(() -> "Settings entry: onNewIntent failure", ex);
        }
    }

    /**
     * Injected right after Pinterest finds the home feed's greeting header, with that header, which
     * is null on a home screen without one. The Pinterest logo in it gets a long press that opens
     * the screen. Pinterest gives the logo no tap or long press of its own; in a build where it
     * does, the logo stays Pinterest's. It works while HushPinterest is paused, since it's a way
     * back in.
     */
    public static void onGreetingHeader(View header) {
        try {
            if (header == null) return;
            int id = ResourceUtils.getIdentifier(header.getContext(), ResourceType.ID, LOGO_ID);
            View logo = id == 0 ? null : header.findViewById(id);
            if (logo == null) {
                Logger.printDebug(() -> "Settings entry: the home feed header has no Pinterest logo");
                return;
            }
            watchLogo(logo);
        } catch (Throwable t) {
            Logger.printException(() -> "Settings entry: could not watch the Pinterest logo", t);
        }
    }

    static void watchLogo(View logo) {
        synchronized (watchedLogos) {
            if (watchedLogos.contains(logo)) return;
            if (logo.isLongClickable() || logo.hasOnClickListeners()) {
                Logger.printInfo(() -> "Settings entry: Pinterest handles presses on its logo here, so they stay Pinterest's");
                return;
            }
            logo.setOnLongClickListener(LOGO_PRESS);
            watchedLogos.add(logo);
        }
        Logger.printInfo(() -> "Settings entry: a long press on the Pinterest logo opens the settings");
    }

    /** The logo's long press: the screen over the logo's own activity. False leaves the press as it was. */
    static boolean openFromLogo(View logo) {
        try {
            Activity activity = activityOf(logo.getContext());
            if (activity == null) {
                Logger.printInfo(() -> "Settings entry: the Pinterest logo isn't in an activity");
                return false;
            }
            requestedAt = SystemClock.elapsedRealtime();
            requestedPage = null;
            Logger.printInfo(() -> "Settings requested by a long press on the Pinterest logo");
            return open(activity);
        } catch (Throwable t) {
            Logger.printException(() -> "Settings entry: the long press on the Pinterest logo failed", t);
            return false;
        }
    }

    /**
     * Injected where Pinterest's bottom bar gives each tab its long press, with Pinterest's listener.
     * A long press on the Home tab opens the screen over that tab's activity (#48), since Pinterest's
     * own only logs the press. Every other tab, and Home when the screen can't open, keeps Pinterest's.
     * It works while HushPinterest is paused, like the logo. Never throws.
     */
    public static View.OnLongClickListener onTabLongPress(View.OnLongClickListener pinterests) {
        return tab -> {
            try {
                if (isHomeTab(tab) && openFromHomeTab(tab)) return true;
            } catch (Throwable t) {
                Logger.printException(() -> "Settings entry: the long press on the Home tab failed", t);
            }
            return pinterests != null && pinterests.onLongClick(tab);
        };
    }

    /** The Home tab's id in tests, which have no Pinterest resources; null reads it by name. */
    static volatile Integer homeTabIdForTests;

    /** Whether [tab] is the bottom bar's Home tab, by the id Pinterest gives it. */
    static boolean isHomeTab(View tab) {
        if (tab == null) return false;
        Integer forced = homeTabIdForTests;
        int id = forced != null ? forced : ResourceUtils.getIdentifier(tab.getContext(), ResourceType.ID, HOME_TAB_ID);
        return id != 0 && tab.getId() == id;
    }

    /** The Home tab's long press: the screen over the tab's own activity. False leaves the press to Pinterest. */
    static boolean openFromHomeTab(View tab) {
        Activity activity = activityOf(tab.getContext());
        if (activity == null) {
            Logger.printInfo(() -> "Settings entry: the Home tab isn't in an activity");
            return false;
        }
        requestedAt = SystemClock.elapsedRealtime();
        requestedPage = null;
        Logger.printInfo(() -> "Settings requested by a long press on the Home tab");
        return open(activity);
    }

    static Activity activityOf(Context context) {
        while (context instanceof ContextWrapper) {
            if (context instanceof Activity) return (Activity) context;
            Context base = ((ContextWrapper) context).getBaseContext();
            if (base == context) break;
            context = base;
        }
        return null;
    }

    static final class OpenWhenResumed implements Application.ActivityLifecycleCallbacks {
        /** The Pinterest screen in front right now, if any. */
        private WeakReference<Activity> resumed;

        @Override
        public void onActivityResumed(Activity activity) {
            resumed = new WeakReference<>(activity);
            Utils.setActivity(activity);
            if (openPending) openWhenSettled(activity);
            relabelIfStale(activity);
        }

        @Override
        public void onActivityPaused(Activity activity) {
            if (resumed != null && resumed.get() == activity) resumed = null;
        }

        @Override public void onActivityCreated(Activity activity, Bundle state) { }
        @Override public void onActivityStarted(Activity activity) { }
        @Override public void onActivityStopped(Activity activity) { }
        @Override public void onActivitySaveInstanceState(Activity activity, Bundle state) { }
        @Override
        public void onActivityDestroyed(Activity activity) {
            if (Utils.getActivity() == activity) Utils.setActivity(null);
            // The screen can land on an activity just before it clears itself for the next one.
            // If its host goes away before the person closed it, ask again.
            WeakReference<Activity> shownOver = host;
            if (shownOver == null || shownOver.get() != activity) return;
            host = null;
            if (closedByUser) return;
            if (SystemClock.elapsedRealtime() - requestedAt > REQUEST_LIFETIME_MS) return;
            openPending = true;
            Logger.printInfo(() -> "Settings host " + activity.getClass().getSimpleName()
                    + " went away; opening again over the next screen");
            // Android resumes the next screen before it destroys the one it replaced, so that
            // screen is usually in front already and won't resume again to pick the request up.
            // Signed out, the launcher activity hands over to Pinterest's login screen this way.
            Activity current = resumed == null ? null : resumed.get();
            if (current != null && current != activity) openWhenSettled(current);
        }

        /**
         * Posted, so the activity has finished resuming before a fragment is committed. The
         * request stays pending until a screen is actually shown: signed out, the launcher
         * activity resumes for a moment while it clears itself for the login screen, and a
         * request spent on it would be lost.
         */
        private static void openWhenSettled(Activity activity) {
            Utils.runOnMainThread(() -> {
                if (!openPending) return;
                if (SystemClock.elapsedRealtime() - requestedAt > REQUEST_LIFETIME_MS) {
                    openPending = false;
                    Logger.printInfo(() -> "Settings request expired before a Pinterest screen could show it");
                    return;
                }
                if (open(activity)) openPending = false;
            });
        }
    }

    /** The row's own resource. Native settings resolves it without changing any Pinterest label. */
    public static int nativeTitleId() {
        return app.hushpinterest.extension.shared.ResourceUtils.getIdentifierOrThrow(
                app.hushpinterest.extension.shared.ResourceType.STRING, "hushpinterest_settings_entry");
    }

    /**
     * Shows the screen over the given activity.
     *
     * @return whether the screen is showing (or already was) over this activity.
     */
    public static boolean open(Activity activity) {
        HistoryReturn.forget();
        return openAt(activity, null);
    }

    /**
     * Shows the screen over the given activity where [spot] says it was, or on its usual first page
     * without one. {@link HistoryReturn} opens it this way.
     */
    @SuppressWarnings("deprecation") // Framework fragments are what the shared preference code builds on.
    static boolean openAt(Activity activity, @Nullable Bundle spot) {
        final String name = activity.getClass().getSimpleName();
        try {
            if (activity.isFinishing() || activity.isDestroyed()) {
                Logger.printInfo(() -> "Settings wait: " + name + " is finishing");
                return false;
            }
            FragmentManager fragments = activity.getFragmentManager();
            if (fragments.findFragmentByTag(DIALOG_TAG) != null) return true;
            if (fragments.isStateSaved()) {
                Logger.printInfo(() -> "Settings wait: " + name + " has saved its state");
                return false;
            }
            closedByUser = false;
            SettingsDialog screen = spot == null ? SettingsDialog.onPage(requestedPage) : SettingsDialog.at(spot);
            screen.show(fragments, DIALOG_TAG);
            host = new WeakReference<>(activity);
            Logger.printInfo(() -> "Settings opened over " + name);
            return true;
        } catch (Exception ex) {
            Logger.printException(() -> "Could not open the HushPinterest settings over " + name, ex);
            return false;
        }
    }

    /** Called by the screen when the person closes it, so it isn't reopened. */
    static void onClosedByUser() {
        closedByUser = true;
        host = null;
        requestedPage = null;
    }

    /**
     * Asks for the screen when [intent] came from the launcher shortcut or from App info. Each is
     * spent as it's read: the extra is taken off, and App info's action becomes the launcher's, so
     * an activity recreated with the same intent, after a rotation say, doesn't ask again, and
     * Pinterest goes on as if it had been started from its icon.
     */
    private static void noteIntent(Intent intent) {
        if (intent == null) return;
        if (intent.getBooleanExtra(EXTRA_OPEN_SETTINGS, false)) {
            intent.removeExtra(EXTRA_OPEN_SETTINGS);
            request("the launcher shortcut");
        } else if (Intent.ACTION_APPLICATION_PREFERENCES.equals(intent.getAction())) {
            intent.setAction(Intent.ACTION_MAIN);
            request("Android's App info page");
        }
    }

    private static void request(String from) {
        requestedAt = SystemClock.elapsedRealtime();
        requestedPage = null;
        openPending = true;
        Logger.printInfo(() -> "Settings requested by " + from);
    }

    /**
     * The screen again after the restart row restarted Pinterest, on [page], over the first
     * Pinterest screen to resume: the same open the logo's long press and the shortcut lead to.
     */
    static void reopenOn(String page) {
        request("a restart from the settings screen");
        requestedPage = page;
    }

    /** The page the next open lands on. Package-visible for tests. */
    static String requestedPage() {
        return requestedPage;
    }

    /**
     * A disc in the screen's accent blue with a white "H" on black, drawn so the shortcut needs no
     * resource in Pinterest's APK.
     */
    private static Bitmap shortcutIcon() {
        final int size = 432; // Adaptive icon canvas: 108dp at xxxhdpi.
        Bitmap bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        canvas.drawColor(ScreenColors.DEFAULT.background);
        Paint disc = new Paint(Paint.ANTI_ALIAS_FLAG);
        disc.setColor(ScreenColors.DEFAULT.accent);
        canvas.drawCircle(size / 2f, size / 2f, size * 0.30f, disc);
        Paint text = new Paint(Paint.ANTI_ALIAS_FLAG);
        text.setColor(ScreenColors.DEFAULT.onAccent);
        text.setTextAlign(Paint.Align.CENTER);
        text.setTypeface(Typeface.DEFAULT_BOLD);
        text.setTextSize(size * 0.24f);
        Paint.FontMetrics metrics = text.getFontMetrics();
        canvas.drawText("H", size / 2f, size / 2f - (metrics.ascent + metrics.descent) / 2f, text);
        return bitmap;
    }
}
