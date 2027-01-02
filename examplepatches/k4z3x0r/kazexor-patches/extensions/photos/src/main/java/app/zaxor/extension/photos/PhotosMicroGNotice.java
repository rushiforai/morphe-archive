/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// extensions/photos/src/main/java/app/zaxor/extension/photos/PhotosMicroGNotice.java
// Java / Android API 26+ / MicroG-RE 7.5 non-root setup & hidden-account diagnostic guidance

package app.zaxor.extension.photos;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.widget.Toast;

@SuppressWarnings("unused")
public final class PhotosMicroGNotice {

    public static final String MICROG_RE_PACKAGE = "app.morphe.android.gms";
    public static final String MICROG_DOWNLOAD_URL = "https://morphe.software/microg";

    private PhotosMicroGNotice() {
    }

    public static String getConfiguredMicroGPackage() {
        String pkg = PhotosSettings.getBuildDefault("photos_microg_pkg");
        return (pkg != null && !pkg.isEmpty()) ? pkg : MICROG_RE_PACKAGE;
    }

    public static boolean isPackageInstalled(Context context, String pkg) {
        if (context == null || pkg == null || pkg.isEmpty()) return false;
        try {
            context.getPackageManager().getPackageInfo(pkg, 0);
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    static String installedPackage(Context context) {
        String preferred = getConfiguredMicroGPackage();
        if (isPackageInstalled(context, preferred)) return preferred;
        if (isPackageInstalled(context, MICROG_RE_PACKAGE)) return MICROG_RE_PACKAGE;
        return preferred;
    }

    public static boolean isMicroGInstalled(Context context) {
        if (context == null) return false;
        return isPackageInstalled(context, MICROG_RE_PACKAGE);
    }

    public static String buildGuidanceText(Context context) {
        boolean patchedMicroG = PhotosSettings.isApplied(PhotosPatchFeature.GMSCORE_SUPPORT);
        String targetPkg = getConfiguredMicroGPackage();
        boolean targetInstalled = isPackageInstalled(context, targetPkg);
        boolean legacyInstalled = isPackageInstalled(context, "app.revanced.android.gms");

        if (PhotosI18n.isVietnamese()) {
            String updateNote = !targetInstalled
                    ? "\n⚠️ " + (legacyInstalled
                        ? "Máy đang dùng MicroG cũ (app.revanced.android.gms) không còn được hỗ trợ. Vui lòng cập nhật lên Morphe MicroG bản mới nhất tại " + MICROG_DOWNLOAD_URL
                        : "Chưa cài Morphe MicroG. Vui lòng tải và cài đặt Morphe MicroG bản mới nhất tại " + MICROG_DOWNLOAD_URL) + "\n"
                    : "";
            return "Trạng thái Morphe MicroG:\n"
                    + "• Gói vá MicroG: " + (patchedMicroG ? "Đã tích hợp (" + targetPkg + ")" : "Chưa bật (đang dùng Play Services gốc)") + "\n"
                    + "• Trạng thái cài đặt (" + targetPkg + "): " + (targetInstalled ? "Đã cài đặt" : "Chưa cài trên máy") + "\n"
                    + updateNote + "\n"
                    + "Khắc phục nếu không thấy tài khoản Google (Morphe MicroG):\n"
                    + "1. Cập nhật Morphe MicroG bản mới nhất tại " + MICROG_DOWNLOAD_URL + ".\n"
                    + "2. Mở Morphe MicroG → Tài khoản → Quyền riêng tư → bật 'Cho phép ứng dụng tìm tài khoản'.\n"
                    + "3. Tắt tối ưu pin cho Morphe MicroG và mở lại Photos Aurora.\n\n"
                    + "Lưu ý minh bạch: Các tính năng tải mô hình theo yêu cầu (như Làm mờ nền chân dung) phụ thuộc đồng bộ Phenotype/MDD từ Morphe MicroG; Photos Aurora chạy hoàn toàn không cần root và không can thiệp xác thực thanh toán Google Play.";
        }
        String updateNote = !targetInstalled
                ? "\n⚠️ " + (legacyInstalled
                    ? "Legacy MicroG (app.revanced.android.gms) is no longer supported. Please update to the latest Morphe MicroG at " + MICROG_DOWNLOAD_URL
                    : "Morphe MicroG is not installed. Please install the latest Morphe MicroG from " + MICROG_DOWNLOAD_URL) + "\n"
                : "";
        return "Morphe MicroG Status:\n"
                + "• MicroG patch: " + (patchedMicroG ? "Integrated (" + targetPkg + ")" : "Not selected (using stock Play Services)") + "\n"
                + "• Package status (" + targetPkg + "): " + (targetInstalled ? "Installed" : "Not installed") + "\n"
                + updateNote + "\n"
                + "If your Google account is hidden (Morphe MicroG):\n"
                + "1. Update to the latest Morphe MicroG at " + MICROG_DOWNLOAD_URL + ".\n"
                + "2. Open Morphe MicroG → Accounts → Privacy → enable 'Allow apps to find accounts'.\n"
                + "3. Disable battery optimization for Morphe MicroG and reopen Photos Aurora.\n\n"
                + "Honest boundary: On-demand editor models (such as Portrait blur) depend on Phenotype/MDD sync via Morphe MicroG; Photos Aurora operates strictly non-root without bypassing Google Play Billing.";
    }

    public static void openMicroGSettingsOrDownload(Activity activity) {
        if (activity == null) return;
        try {
            PackageManager pm = activity.getPackageManager();
            String preferred = getConfiguredMicroGPackage();
            for (String pkg : new String[]{preferred, MICROG_RE_PACKAGE}) {
                if (pkg == null || pkg.isEmpty() || "com.google.android.gms".equals(pkg)) continue;
                Intent launch = pm.getLaunchIntentForPackage(pkg);
                if (launch != null) {
                    activity.startActivity(launch);
                    return;
                }
            }
            Intent web = new Intent(Intent.ACTION_VIEW, Uri.parse(MICROG_DOWNLOAD_URL));
            web.addCategory(Intent.CATEGORY_BROWSABLE);
            activity.startActivity(web);
        } catch (Throwable e) {
            Toast.makeText(activity,
                    PhotosI18n.t("Unable to open Morphe MicroG", "Không thể mở Morphe MicroG"),
                    Toast.LENGTH_SHORT).show();
        }
    }
}
