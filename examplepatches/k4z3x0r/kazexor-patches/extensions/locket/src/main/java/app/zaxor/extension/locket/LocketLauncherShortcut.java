/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.locket;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ComponentName;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageManager;
import android.content.pm.ShortcutInfo;
import android.content.pm.ShortcutManager;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Shader;
import android.graphics.drawable.Icon;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Toast;
import app.zaxor.aurora.AuroraI18n;
import java.util.Collections;

/** Pins a separate shortcut with original artwork and never changes component enablement. */
final class LocketLauncherShortcut {
    static final String ID = "kazexor_locket_custom_shortcut";
    private static final int SIDE = 108;
    private static final String[] COLORS_EN = {"Coral", "Violet", "Ocean", "Forest", "Amber", "Slate", "Rose"};
    private static final String[] COLORS_VI = {"San hô", "Tím", "Đại dương", "Rừng", "Hổ phách", "Xám đá", "Hồng"};
    private static final String[] SHAPES_EN = {"Heart", "Spark", "Moon", "Lens", "Frame"};
    private static final String[] SHAPES_VI = {"Trái tim", "Tia sáng", "Trăng", "Ống kính", "Khung ảnh"};
    private static final int[][] PALETTES = {
            {0xffa13f34, 0xff632520}, {0xff7252a8, 0xff37274c}, {0xff256b92, 0xff174163},
            {0xff327458, 0xff1d4836}, {0xff976120, 0xff613712}, {0xff556777, 0xff313e4c},
            {0xffa34267, 0xff65253d}
    };

    private LocketLauncherShortcut() {}

    static boolean available(Activity activity) {
        if (!LocketSettings.isApplied(LocketPatchFeature.AURORA_HUB) || LocketSettings.isMasterPaused()
                || android.os.Build.VERSION.SDK_INT < 26) return false;
        try {
            ShortcutManager shortcuts = activity.getSystemService(ShortcutManager.class);
            return shortcuts != null && shortcuts.isRequestPinShortcutSupported() && launchIntent(activity) != null;
        } catch (RuntimeException unsupported) {
            return false;
        }
    }

    static Intent launchIntent(Activity activity) {
        PackageManager packages = activity.getPackageManager();
        String packageName = activity.getPackageName();
        Intent launch = packages.getLaunchIntentForPackage(packageName);
        ComponentName component = launch == null ? null : launch.getComponent();
        if (component == null || !packageName.equals(component.getPackageName())) return null;
        try {
            ActivityInfo alias = packages.getActivityInfo(component, 0);
            if (alias.targetActivity != null) {
                ComponentName target = new ComponentName(packageName, alias.targetActivity);
                ActivityInfo entry = packages.getActivityInfo(target, 0);
                if (entry.enabled && entry.exported) launch.setComponent(target);
            }
        } catch (PackageManager.NameNotFoundException changed) {
            // The existing launcher entry remains the fallback.
        }
        return launch;
    }

    static void show(Activity activity) {
        if (!available(activity)) return;
        LinearLayout rows = new LinearLayout(activity);
        rows.setOrientation(LinearLayout.VERTICAL);
        float density = activity.getResources().getDisplayMetrics().density;
        int touchSize = Math.round(52 * density);
        ScrollView scroll = new ScrollView(activity);
        scroll.addView(rows);
        AlertDialog picker = new AlertDialog.Builder(activity)
                .setTitle(AuroraI18n.localize("Home screen shortcut icon", "Biểu tượng lối tắt màn hình chính"))
                .setView(scroll).setNegativeButton(android.R.string.cancel, null).create();
        for (int color = 0; color < PALETTES.length; color++) {
            LinearLayout row = new LinearLayout(activity);
            rows.addView(row);
            for (int shape = 0; shape < SHAPES_EN.length; shape++) {
                int p = color, glyph = shape;
                ImageButton button = new ImageButton(activity);
                button.setImageBitmap(artwork(p, glyph));
                button.setScaleType(android.widget.ImageView.ScaleType.FIT_CENTER);
                button.setContentDescription(AuroraI18n.localize(SHAPES_EN[glyph], SHAPES_VI[glyph]) + " · "
                        + AuroraI18n.localize(COLORS_EN[p], COLORS_VI[p]));
                row.addView(button, new LinearLayout.LayoutParams(0, touchSize, 1));
                button.setOnClickListener(v -> {
                    if (!available(activity)) { picker.dismiss(); return; }
                    if (pinOrUpdate(activity, p, glyph)) picker.dismiss();
                    else Toast.makeText(activity, AuroraI18n.localize("Launcher did not accept the shortcut",
                            "Trình khởi chạy chưa chấp nhận lối tắt"), Toast.LENGTH_SHORT).show();
                });
            }
        }
        picker.show();
    }

    @android.annotation.TargetApi(26)
    private static boolean pinOrUpdate(Activity activity, int palette, int glyph) {
        try {
            ShortcutManager manager = activity.getSystemService(ShortcutManager.class);
            Intent launch = launchIntent(activity);
            if (manager == null || launch == null) return false;
            ShortcutInfo shortcut = new ShortcutInfo.Builder(activity, ID)
                    .setShortLabel("Locket")
                    .setIcon(Icon.createWithAdaptiveBitmap(artwork(palette, glyph)))
                    .setIntent(launch)
                    .build();
            for (ShortcutInfo existing : manager.getPinnedShortcuts()) {
                if (ID.equals(existing.getId())) {
                    boolean updated = manager.updateShortcuts(Collections.singletonList(shortcut));
                    if (updated) android.util.Log.d("LocketLauncher", "Locket shortcut icon updated");
                    return updated;
                }
            }
            boolean requested = manager.requestPinShortcut(shortcut, null);
            if (requested) android.util.Log.d("LocketLauncher", "Locket shortcut pin requested");
            return requested;
        } catch (RuntimeException unsupported) {
            return false;
        }
    }

    static Bitmap artwork(int palette, int glyph) {
        Bitmap image = Bitmap.createBitmap(SIDE, SIDE, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(image);
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        int[] colors = PALETTES[palette];
        paint.setShader(new LinearGradient(0, 0, SIDE, SIDE, colors, null, Shader.TileMode.CLAMP));
        canvas.drawRect(0, 0, SIDE, SIDE, paint);
        paint.setShader(null);
        paint.setColor(Color.WHITE);
        paint.setStrokeWidth(4f);
        paint.setStrokeCap(Paint.Cap.ROUND);
        Path path = new Path();
        switch (glyph) {
            case 0:
                path.moveTo(54, 72);
                path.cubicTo(20, 49, 39, 28, 54, 45);
                path.cubicTo(69, 28, 88, 49, 54, 72);
                path.close();
                canvas.drawPath(path, paint);
                break;
            case 1:
                path.moveTo(54, 30);
                path.quadTo(56, 51, 78, 54);
                path.quadTo(56, 57, 54, 78);
                path.quadTo(51, 57, 30, 54);
                path.quadTo(51, 51, 54, 30);
                path.close();
                canvas.drawPath(path, paint);
                break;
            case 2:
                path.moveTo(61, 34);
                path.cubicTo(35, 29, 25, 63, 48, 73);
                path.cubicTo(58, 78, 68, 74, 73, 65);
                path.cubicTo(55, 69, 47, 47, 61, 34);
                path.close();
                canvas.drawPath(path, paint);
                break;
            case 3:
                paint.setStyle(Paint.Style.STROKE);
                canvas.drawCircle(54, 54, 19, paint);
                canvas.drawCircle(54, 54, 10, paint);
                canvas.drawLine(64, 38, 69, 46, paint);
                break;
            case 4:
                paint.setStyle(Paint.Style.STROKE);
                canvas.drawRoundRect(35, 36, 73, 72, 6, 6, paint);
                canvas.drawLine(42, 62, 49, 54, paint);
                canvas.drawLine(49, 54, 55, 60, paint);
                canvas.drawLine(55, 60, 64, 50, paint);
                break;
            default: throw new IllegalArgumentException("Unknown shortcut glyph");
        }
        return image;
    }
}
