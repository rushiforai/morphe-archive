/*
 * Copyright (C) 2026 Lokesh Sparrow
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package app.loki.extension;

import android.content.ContentProvider;
import android.app.Activity;
import android.app.Application;
import android.content.ContentValues;
import android.content.Intent;
import android.content.pm.ShortcutInfo;
import android.content.pm.ShortcutManager;
import android.database.Cursor;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Icon;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;

import java.util.Collections;

/**
 * Starts with the app and puts "Loki Patches" on the launcher's long-press menu. Declared by the menu patch;
 * the extension itself ships no manifest entries.
 */
public final class MenuProvider extends ContentProvider {
    private static final String ID = "loki-patches";

    @Override
    public boolean onCreate() {
        LokiLog.attach(getContext());
        // Written on purpose at every start: a report that arrives empty cannot be diagnosed, and this line alone
        // says whether the patched code ran at all.
        // audit: keep
        /* audit: keep */ LokiLog.note("loki: extension started in " + (getContext() == null ? "?" : getContext().getPackageName())
                + " (SDK " + Build.VERSION.SDK_INT + ")");
        // Splitwise's AMOLED switch layers its theme overlay onto every screen; registered before any activity.
        LokiLog.recordCrashes();
        LokiSwitches.installAmoled(getContext());
        LokiSwitches.installMaterialYou(getContext());
        LokiGlass.install(getContext());
        // The menu takes the app's own light or dark, read from the app's screens as they open.
        HostTheme.install(getContext());
        MicroG.install(getContext());
        // A provider is created while the app is still in the background, and Android drops or throttles
        // dynamic shortcuts pushed from a background app: setDynamicShortcuts() returns without error and
        // nothing is stored. Republish a few seconds later, by which time the launcher activity is on screen.
        android.os.Handler handler = new android.os.Handler(android.os.Looper.getMainLooper());
        handler.postDelayed(this::publish, 5000);
        // The app's own crash SDKs install their handler after this provider starts; wrap theirs too.
        handler.postDelayed(LokiLog::recordCrashes, 8000);
        handler.postDelayed(this::publish, 20000);
        keepFirst();
        return true;
    }

    /**
     * Chat apps (IMO) add a shortcut for every recent chat. Each new one goes in front, the launcher shows only the first
     * few and Android drops the last one once the list is full, so ours has to move back up. Checked when the user
     * leaves a screen, at most every 10 seconds.
     */
    private void keepFirst() {
        if (Build.VERSION.SDK_INT < 25 || getContext() == null
                || !(getContext().getApplicationContext() instanceof Application)) return;
        final long[] last = {0};
        ((Application) getContext().getApplicationContext()).registerActivityLifecycleCallbacks(
                new Application.ActivityLifecycleCallbacks() {
                    @Override
                    public void onActivityPaused(Activity activity) {
                        long now = android.os.SystemClock.uptimeMillis();
                        if (now < 30_000 + started || now - last[0] < 10_000) return;
                        last[0] = now;
                        new Thread(() -> {
                            if (!isFirst()) publish();
                        }, "loki-shortcut").start();
                    }

                    @Override public void onActivityCreated(Activity activity, Bundle state) { }
                    @Override public void onActivityStarted(Activity activity) { }
                    @Override public void onActivityResumed(Activity activity) { }
                    @Override public void onActivityStopped(Activity activity) { }
                    @Override public void onActivitySaveInstanceState(Activity activity, Bundle state) { }
                    @Override public void onActivityDestroyed(Activity activity) { }
                });
    }

    private final long started = android.os.SystemClock.uptimeMillis();

    private boolean isFirst() {
        try {
            for (ShortcutInfo shortcut : getContext().getSystemService(ShortcutManager.class).getDynamicShortcuts()) {
                if (ID.equals(shortcut.getId())) return shortcut.getRank() == 0;
            }
        } catch (Throwable error) {
            android.util.Log.e("Loki", "shortcut: not read", error);
        }
        return false;
    }

    private void publish() {
        try {
            if (Build.VERSION.SDK_INT < 25 || getContext() == null) return;
            ShortcutManager shortcuts = getContext().getSystemService(ShortcutManager.class);
            if (shortcuts == null) return;
            Intent open = new Intent(getContext(), MenuActivity.class).setAction(Intent.ACTION_VIEW);
            ShortcutInfo shortcut = new ShortcutInfo.Builder(getContext(), ID)
                    .setShortLabel(MenuInfo.BRAND)
                    .setLongLabel(MenuInfo.BRAND)
                    .setIcon(brandIcon())
                    .setIntent(open)
                    .setRank(0)
                    .build();
            // Added next to the app's own shortcuts, never instead of them (#36).
            boolean pushed;
            try {
                pushed = shortcuts.addDynamicShortcuts(Collections.singletonList(shortcut));
            } catch (IllegalArgumentException full) {
                // Every place is taken (15 or so; launchers show about 4): the app's last one makes room.
                if (Build.VERSION.SDK_INT < 30) throw full;
                shortcuts.pushDynamicShortcut(shortcut);
                pushed = true;
            }
            android.util.Log.i("Loki", "shortcut: pushed=" + pushed
                    + " stored=" + shortcuts.getDynamicShortcuts().size()
                    + " pinned=" + shortcuts.getPinnedShortcuts().size());
        } catch (Throwable error) {
            // A shortcut is a convenience. Failing to add one must not stop the app, but it must be visible in logcat.
            android.util.Log.e("Loki", "shortcut: failed", error);
        }
    }

    /** The long-press icon: the same accent tile with the puzzle piece every app uses. */
    private Icon brandIcon() {
        android.graphics.Bitmap bitmap = ((BitmapDrawable) LokiArt.tile(getContext())).getBitmap();
        return Build.VERSION.SDK_INT >= 26 ? Icon.createWithAdaptiveBitmap(bitmap) : Icon.createWithBitmap(bitmap);
    }

    @Override public Cursor query(Uri uri, String[] p, String s, String[] a, String o) { return null; }
    @Override public String getType(Uri uri) { return null; }
    @Override public Uri insert(Uri uri, ContentValues v) { return null; }
    @Override public int delete(Uri uri, String s, String[] a) { return 0; }
    @Override public int update(Uri uri, ContentValues v, String s, String[] a) { return 0; }
}
