/*
 * Copyright © 2026 Arvind Ji (Jigar Morphe)
 * https://github.com/official-Arvind/Jigar-Morphe
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, version 3.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to
 * this code.
 */

package app.jigar.extension;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.Intent;
import android.content.pm.ShortcutInfo;
import android.content.pm.ShortcutManager;
import android.database.Cursor;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Icon;
import android.net.Uri;
import android.os.Build;

import java.util.Collections;

/**
 * Starts with the app and puts "Jigar Morphe" on the launcher's long-press menu. Declared by the menu patch;
 * the extension itself ships no manifest entries.
 */
public final class MenuProvider extends ContentProvider {
    @Override
    public boolean onCreate() {
        JigarLog.attach(getContext());
        // Written on purpose at every start: a report that arrives empty cannot be diagnosed, and this line alone
        // says whether the patched code ran at all.
        // audit: keep
        /* audit: keep */ JigarLog.note("jigar: extension started in " + (getContext() == null ? "?" : getContext().getPackageName())
                + " (SDK " + Build.VERSION.SDK_INT + ")");
        // Splitwise's AMOLED switch layers its theme overlay onto every screen; registered before any activity.
        JigarLog.recordCrashes();
        JigarSwitches.installAmoled(getContext());
        JigarSwitches.installMaterialYou(getContext());
        // The menu takes the app's own light or dark, read from the app's screens as they open.
        HostTheme.install(getContext());
        // A provider is created while the app is still in the background, and Android drops or throttles
        // dynamic shortcuts pushed from a background app: setDynamicShortcuts() returns without error and
        // nothing is stored. Republish a few seconds later, by which time the launcher activity is on screen.
        android.os.Handler handler = new android.os.Handler(android.os.Looper.getMainLooper());
        handler.postDelayed(this::publish, 5000);
        // The app's own crash SDKs install their handler after this provider starts; wrap theirs too.
        handler.postDelayed(JigarLog::recordCrashes, 8000);
        handler.postDelayed(this::publish, 20000);
        return true;
    }

    private void publish() {
        try {
            if (Build.VERSION.SDK_INT < 25 || getContext() == null) return;
            ShortcutManager shortcuts = getContext().getSystemService(ShortcutManager.class);
            if (shortcuts == null) return;
            Intent open = new Intent(getContext(), MenuActivity.class).setAction(Intent.ACTION_VIEW);
            ShortcutInfo shortcut = new ShortcutInfo.Builder(getContext(), "jigar-morphe")
                    .setShortLabel(MenuInfo.BRAND)
                    .setLongLabel(MenuInfo.BRAND)
                    .setIcon(brandIcon())
                    .setIntent(open)
                    .build();
            boolean pushed = shortcuts.setDynamicShortcuts(Collections.singletonList(shortcut));
            android.util.Log.i("Jigar", "shortcut: pushed=" + pushed
                    + " stored=" + shortcuts.getDynamicShortcuts().size()
                    + " pinned=" + shortcuts.getPinnedShortcuts().size());
        } catch (Throwable error) {
            // A shortcut is a convenience. Failing to add one must not stop the app, but it must be visible in logcat.
            android.util.Log.e("Jigar", "shortcut: failed", error);
        }
    }

    /** The long-press icon: the same accent tile with the puzzle piece every app uses. */
    private Icon brandIcon() {
        android.graphics.Bitmap bitmap = ((BitmapDrawable) JigarArt.tile(getContext())).getBitmap();
        return Build.VERSION.SDK_INT >= 26 ? Icon.createWithAdaptiveBitmap(bitmap) : Icon.createWithBitmap(bitmap);
    }

    @Override public Cursor query(Uri uri, String[] p, String s, String[] a, String o) { return null; }
    @Override public String getType(Uri uri) { return null; }
    @Override public Uri insert(Uri uri, ContentValues v) { return null; }
    @Override public int delete(Uri uri, String s, String[] a) { return 0; }
    @Override public int update(Uri uri, ContentValues v, String s, String[] a) { return 0; }
}
