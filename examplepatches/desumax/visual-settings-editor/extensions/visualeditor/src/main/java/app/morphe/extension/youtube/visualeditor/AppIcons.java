/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.morphe.extension.youtube.visualeditor;

import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.LayerDrawable;
import android.util.Base64;

import androidx.annotation.Nullable;

import java.io.ByteArrayOutputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Map;

/**
 * The icons of the App icon and Notification icon choices, for the page's stories. Resolved the way
 * Morphe's own pickers do (IconListPreference, NotificationIconListPreference): Morphe's adaptive
 * background and foreground layers, the launcher icons YouTube ships (Original and its variants, whose
 * resource names Morphe registers at startup), the app's original notification glyph, or Morphe's
 * notification glyphs. Drawn square and unclipped: the page rounds the corners itself.
 */
final class AppIcons {
    private static final int SIZE = 144;

    private AppIcons() {
    }

    static String dataUrl(Context context, boolean notification, String value) throws Exception {
        Bitmap bmp = notification ? notificationIcon(context, value) : appIcon(context, value);
        if (bmp == null) return "";
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        bmp.compress(Bitmap.CompressFormat.PNG, 100, out);
        return "data:image/png;base64," + Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP);
    }

    private static int resId(Context context, String name) {
        if (name == null || name.isEmpty()) return 0;
        String pkg = context.getPackageName();
        int id = context.getResources().getIdentifier(name, "drawable", pkg);
        if (id == 0) id = context.getResources().getIdentifier(name, "mipmap", pkg);
        return id;
    }

    @Nullable
    private static Drawable drawable(Context context, String name) {
        int id = resId(context, name);
        return id == 0 ? null : context.getDrawable(id);
    }

    /** Morphe's picker classes keep the names of YouTube's launcher icons (set at app startup). */
    @Nullable
    private static String launcherName(String value) {
        try {
            Class<?> c = Class.forName("app.morphe.extension.shared.settings.preference.IconListPreference");
            Field f = c.getDeclaredField("appLauncherIconNames");
            f.setAccessible(true);
            Object map = f.get(null);
            if (map instanceof Map) {
                Object name = ((Map<?, ?>) map).get(value);
                if (name != null) return name.toString();
            }
        } catch (Throwable ignored) {
            // an older Morphe: guess from YouTube's names below
        }
        if (value.startsWith("youtube_icon")) return "ic_launcher_icon" + value.substring("youtube_icon".length());
        return null;
    }

    @Nullable
    private static Bitmap appIcon(Context context, String value) {
        Drawable bg = drawable(context, "morphe_adaptive_background_" + value);
        Drawable fg = drawable(context, "morphe_adaptive_foreground_" + value);
        Bitmap bmp = Bitmap.createBitmap(SIZE, SIZE, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bmp);
        if (bg != null || fg != null) {
            // adaptive layers: a 108 dp canvas whose middle 72 dp is the icon, as Morphe's picker scales it
            Drawable src = bg != null && fg != null ? new LayerDrawable(new Drawable[]{bg, fg}) : (fg != null ? fg : bg);
            int scaled = Math.round(SIZE * (108f / 72f)), off = (scaled - SIZE) / 2;
            src.setBounds(-off, -off, SIZE + off, SIZE + off);
            src.draw(canvas);
            return bmp;
        }
        Drawable launcher = drawable(context, launcherName(value));
        if (launcher == null && "original".equals(value)) {
            launcher = drawable(context, "ic_launcher");
            if (launcher == null) launcher = drawable(context, "ringo2_ic_launcher");
        }
        if (launcher == null) return null;
        launcher.setBounds(0, 0, SIZE, SIZE);
        launcher.draw(canvas);
        return bmp;
    }

    @Nullable
    private static Bitmap notificationIcon(Context context, String value) {
        Drawable glyph;
        if ("original".equals(value)) {
            String name = null;
            try {
                Class<?> c = Class.forName("app.morphe.extension.shared.settings.preference.IconListPreference");
                Method m = c.getDeclaredMethod("getOriginalNotificationIconName");
                m.setAccessible(true);
                Object n = m.invoke(null);
                if (n != null) name = n.toString();
            } catch (Throwable ignored) {
                // an older Morphe: YouTube's own name
            }
            glyph = drawable(context, name != null ? name : "ic_stat_yt_notification_logo");
        } else {
            glyph = drawable(context, "morphe_notification_icon_" + value);
        }
        if (glyph == null) return null;
        Bitmap bmp = Bitmap.createBitmap(SIZE, SIZE, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bmp);
        glyph = glyph.mutate();
        glyph.setColorFilter(new PorterDuffColorFilter(0xFFFFFFFF, PorterDuff.Mode.SRC_IN));
        glyph.setBounds(0, 0, SIZE, SIZE);
        glyph.draw(canvas);
        return bmp;
    }

    /**
     * The launcher name of App name choice {@code index}: the label of Morphe's launcher alias for that
     * index (CustomBrandingPatch: ".morphe_<style>_<index>"). For Custom (the last index) that is the
     * name typed into the "App name" patch option while patching; Morphe has no in-app field for it.
     */
    static String label(Context context, String index) {
        PackageManager pm = context.getPackageManager();
        Intent launcher = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER).setPackage(context.getPackageName());
        List<ResolveInfo> all = pm.queryIntentActivities(launcher, PackageManager.MATCH_DISABLED_COMPONENTS);
        String suffix = "_" + index;
        for (ResolveInfo info : all) {
            if (info.activityInfo == null || !info.activityInfo.name.contains(".morphe_") || !info.activityInfo.name.endsWith(suffix)) continue;
            CharSequence name = info.activityInfo.loadLabel(pm);
            if (name != null && name.length() > 0) return name.toString();
        }
        return "";
    }
}
