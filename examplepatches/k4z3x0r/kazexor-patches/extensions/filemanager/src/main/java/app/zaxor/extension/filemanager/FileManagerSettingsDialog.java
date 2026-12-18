/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/filemanager/src/main/java/app/zaxor/extension/filemanager/FileManagerSettingsDialog.java

package app.zaxor.extension.filemanager;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;

import app.zaxor.aurora.AuroraComponents;
import app.zaxor.aurora.AuroraConfig;
import app.zaxor.aurora.AuroraGraphics;
import app.zaxor.aurora.AuroraHubChrome;
import app.zaxor.aurora.AuroraI18n;
import app.zaxor.aurora.AuroraMotion;
import app.zaxor.aurora.AuroraTokens;

public final class FileManagerSettingsDialog {

    private FileManagerSettingsDialog() {}

    static AuroraTokens.BrandSpec brandSpec(Context context) {
        boolean vi = FileManagerSettings.isVietnamese();
        String hostVer = AuroraHubChrome.resolveHostVersion(context);
        String[] changelog = vi
                ? new String[]{
                        "Chế Độ Phân Loại Nhanh (Organizer Mode 70/30): lưới ảnh trái + cột thư mục ghim phải",
                        "Chạm 1 lần chọn nhiều tệp, kéo thả di chuyển, chạm đúp xem toàn màn hình & tự đổi tên khi trùng",
                        "Nút Hoàn tác (Undo) & Làm lại (Redo) cố định vĩnh viễn trên thanh trên cùng",
                        "100% tính năng năng suất sạch — không can thiệp quảng cáo hay IAP"
                }
                : new String[]{
                        "Asymmetric 70/30 Organizer Mode: wide thumbnail grid + slim pinned folder rail",
                        "Single-tap multi-select, drag-and-drop move, double-tap preview & silent auto-rename",
                        "Permanent top-bar Undo & Redo with atomic batch history",
                        "100% pure productivity features — zero ad or IAP bypass"
                };
        return new AuroraTokens.BrandSpec(
                "File Manager X0R",
                vi ? "Trung tâm Organizer Mode & Aurora v6.0" : "Organizer Mode & Aurora v6.0 Hub",
                BuildConfig.BUNDLE_VERSION,
                hostVer,
                0xFF6366F1,
                0xFF10B981,
                0xFF38BDF8,
                "https://github.com/k4z3x0r/kazexor-patches",
                changelog
        );
    }

    public static void show(Activity activity) {
        show(activity, null);
    }

    public static void show(final Activity activity, final Runnable onDismiss) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        FileManagerSettings.init(activity);

        final AuroraTokens.BrandSpec brand = brandSpec(activity);
        final AuroraConfig cfg = AuroraConfig.load(activity);
        final AuroraTokens.AuroraPalette p = AuroraTokens.resolve(activity, cfg, brand);
        final boolean vi = FileManagerSettings.isVietnamese();

        final Dialog dialog = AuroraComponents.createFullscreenDialog(activity, p, cfg);
        final FrameLayout host = new FrameLayout(activity);
        host.setBackground(AuroraGraphics.makeCanvasBackground(p));
        AuroraI18n.applyLayoutDirection(host, AuroraI18n.getActiveLanguageMode());
        dialog.setContentView(host);

        ScrollView scroll = new ScrollView(activity);
        scroll.setFillViewport(true);
        LinearLayout content = new LinearLayout(activity);
        content.setOrientation(LinearLayout.VERTICAL);
        int pad = AuroraMotion.dp(activity, 16);
        content.setPadding(pad, pad, pad, pad * 2);
        scroll.addView(content, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        host.addView(scroll, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        View hero = AuroraHubChrome.buildHeroDashboard(
                activity, brand, cfg, p,
                FileManagerSettings.getActiveCount(),
                FileManagerSettings.getAppliedCount(),
                vi,
                () -> {
                    dialog.dismiss();
                    show(activity, onDismiss);
                },
                dialog::dismiss
        );
        content.addView(hero);

        // Hero 1-Tap Organizer Mode Launcher Button
        if (FileManagerSettings.isApplied(FileManagerPatchFeature.ORGANIZER_MODE_STUDIO)) {
            content.addView(AuroraComponents.makeButton(
                    activity, p,
                    AuroraI18n.localize("✦ Open Organizer Mode (70/30 Split Sorter)", "✦ Mở Chế Độ Phân Loại Nhanh (70/30)"),
                    0,
                    v -> FileManagerOrganizerStudio.open(activity)
            ));
        }

        // Master Pause + Optional Floating Pill (Default OFF)
        content.addView(AuroraComponents.makeSwitchRow(
                activity, p,
                AuroraI18n.localize("Master Pause (Safe Stock Mode)", "Tạm Dừng Toàn Bộ (Chế Độ Gốc)"),
                AuroraI18n.localize("Temporarily disables all File Manager X0R features without unpatching.",
                        "Tạm tắt toàn bộ tính năng File Manager X0R mà không cần gỡ bản vá."),
                FileManagerSettings.isMasterPaused(),
                (sw, checked) -> {
                    FileManagerSettings.setMasterPaused(checked);
                    FileManagerRuntime.applyWindowTweaks(activity);
                    FileManagerRuntime.syncFloatingPill(activity);
                }
        ));

        content.addView(AuroraComponents.makeSwitchRow(
                activity, p,
                AuroraI18n.localize("Floating X0R Quick Pill (Optional)", "Nút Nổi X0R Nhanh (Tùy Chọn)"),
                AuroraI18n.localize("OFF by default. Turn ON for a draggable floating X0R shortcut.",
                        "Tắt mặc định. Bật nếu muốn có nút nổi X0R mở nhanh Organizer Mode."),
                FileManagerSettings.isFloatingPillEnabled(),
                (sw, checked) -> {
                    FileManagerSettings.setFloatingPillEnabled(checked);
                    FileManagerRuntime.syncFloatingPill(activity);
                }
        ));

        for (FileManagerPatchFeature.Section sec : FileManagerPatchFeature.Section.values()) {
            boolean headerAdded = false;
            for (final FileManagerPatchFeature f : FileManagerPatchFeature.values()) {
                if (f.section != sec || !FileManagerSettings.isApplied(f)) continue;
                if (!headerAdded) {
                    content.addView(AuroraComponents.makeSectionHeading(activity, p, sec.getTitle()));
                    headerAdded = true;
                }
                content.addView(AuroraComponents.makeSwitchRow(
                        activity, p,
                        f.getTitle(),
                        FileManagerSettings.isFeatureToggledOn(f) ? f.getWhenOn() : f.getWhenOff(),
                        FileManagerSettings.isFeatureToggledOn(f),
                        (sw, checked) -> {
                            FileManagerSettings.setFeatureToggledOn(f, checked);
                            FileManagerRuntime.applyWindowTweaks(activity);
                        }
                ));
            }
        }

        dialog.setOnDismissListener(d -> {
            if (onDismiss != null) onDismiss.run();
        });
        dialog.show();
    }
}
