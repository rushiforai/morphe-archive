package app.template.extension.mydialog;

import android.app.Application;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ShortcutInfo;
import android.content.pm.ShortcutManager;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.drawable.AdaptiveIconDrawable;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.os.Build;

import java.util.Collections;
import java.util.List;

/**
 * The launcher long-press shortcut for Morphe settings.
 *
 * A DYNAMIC shortcut on the app's own icon — no activity-alias, no second
 * home-screen icon (the no-launcher-icon rule). Published at app start from the
 * existing MainApplication.onCreate hook, ranked first so it sits at the top of
 * the shortcut popup. The icon is the host app's own settings drawable, so the
 * shortcut wears MyDialog's theming; publishing never throws (fail open — the
 * app simply keeps its stock shortcut list).
 */
public final class MyDialogShortcut {

    /** Stable id: re-publishes update the same shortcut, never a duplicate. */
    static final String SHORTCUT_ID = "morphe_settings";

    private static final String LABEL = "Morphe settings";
    private static final String ICON_RES_NAME = "app_assets_images_icons_settings";
    private static final String ICON_RES_TYPE = "drawable";

    private MyDialogShortcut() {
    }

    static String shortcutLabel() {
        return LABEL;
    }

    static int shortcutRank() {
        return 0;
    }

    static String iconResourceName() {
        return ICON_RES_NAME;
    }

    static Class<?> targetActivityClass() {
        return MyDialogSettingsActivity.class;
    }

    /** Publish/refresh the shortcut at app start. Never throws. */
    public static void ensure(final Context context) {
        try {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.N_MR1) return;
            if (!(context instanceof Application)) return;
            ShortcutManager manager = (ShortcutManager) context.getSystemService(
                    Context.SHORTCUT_SERVICE);
            if (manager == null) return;

            List<String> existing = new java.util.ArrayList<String>();
            List<ShortcutInfo> current = manager.getDynamicShortcuts();
            if (current != null) {
                for (ShortcutInfo info : current) {
                    existing.add(info.getId());
                }
            }

            if (!needsPublish(existing)) return;

            ShortcutInfo shortcut = build(context);
            if (shortcut == null) return;

            if (existing.isEmpty()) {
                manager.setDynamicShortcuts(Collections.singletonList(shortcut));
            } else {
                // The app's own shortcuts (if any) stay; ours is added/updated.
                manager.addDynamicShortcuts(Collections.singletonList(shortcut));
            }
        } catch (Throwable ignored) {
        }
    }

    private static ShortcutInfo build(final Context context) {
        Intent intent = new Intent(Intent.ACTION_VIEW);
        intent.setClass(context, MyDialogSettingsActivity.class);

        ShortcutInfo.Builder builder = new ShortcutInfo.Builder(context, SHORTCUT_ID)
                .setShortLabel(LABEL)
                .setLongLabel(LABEL)
                .setRank(shortcutRank())
                .setIntent(intent);

        Bitmap icon = loadHostSettingsIcon(context);
        if (icon != null) {
            builder.setIcon(android.graphics.drawable.Icon.createWithBitmap(icon));
        }
        return builder.build();
    }

    /** The host app's own settings drawable, or the app icon as fallback; null never. */
    private static Bitmap loadHostSettingsIcon(final Context context) {
        Drawable drawable = null;
        try {
            int id = context.getResources().getIdentifier(ICON_RES_NAME, ICON_RES_TYPE,
                    context.getPackageName());
            if (id != 0) drawable = context.getDrawable(id);
        } catch (Throwable ignored) {
        }
        if (drawable == null) {
            try {
                drawable = context.getApplicationInfo().loadIcon(context.getPackageManager());
            } catch (Throwable ignored) {
                return null;
            }
        }
        final int size = Math.round(48 * context.getResources().getDisplayMetrics().density);
        drawable.setBounds(0, 0, size, size);
        Bitmap bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        drawable.draw(canvas);
        return bitmap;
    }

    /** Publish when ours is missing (id-insensitive to label/icon changes). */
    static boolean needsPublish(final List<String> existingIds) {
        if (existingIds == null) return true;
        for (String id : existingIds) {
            if (SHORTCUT_ID.equals(id)) return false;
        }
        return true;
    }
}