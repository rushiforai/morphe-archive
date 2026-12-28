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
    public static final String MICROG_ALT_PACKAGE = "app.revanced.android.gms";
    public static final String MICROG_DOWNLOAD_URL = "https://github.com/MorpheApp/MicroG-RE/releases/latest";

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
        if (isPackageInstalled(context, MICROG_ALT_PACKAGE)) return MICROG_ALT_PACKAGE;
        return preferred;
    }

    public static boolean isMicroGInstalled(Context context) {
        if (context == null) return false;
        return isPackageInstalled(context, MICROG_RE_PACKAGE)
                || isPackageInstalled(context, MICROG_ALT_PACKAGE);
    }

    public static String buildGuidanceText(Context context) {
        boolean patchedMicroG = PhotosSettings.isApplied(PhotosPatchFeature.GMSCORE_SUPPORT);
        String targetPkg = getConfiguredMicroGPackage();
        boolean targetInstalled = isPackageInstalled(context, targetPkg);
        boolean anyMicrogInstalled = isMicroGInstalled(context);
        boolean variantMismatch = patchedMicroG && !targetInstalled && anyMicrogInstalled
                && (MICROG_RE_PACKAGE.equals(targetPkg) || MICROG_ALT_PACKAGE.equals(targetPkg));

        if (PhotosI18n.isVietnamese()) {
            String mismatchNote = variantMismatch
                    ? "\n⚠️ Lệch gói GmsCore: Bản vá đang trỏ tới " + targetPkg
                    + " nhưng máy đang cài gói GmsCore khác. Hãy chọn đúng 'MicroG runtime variant' khi vá lại.\n"
                    : "";
            return "Trạng thái GmsCore / MicroG-RE:\n"
                    + "• Gói vá GmsCore: " + (patchedMicroG ? "Đã tích hợp (" + targetPkg + ")" : "Chưa bật (đang dùng Play Services gốc)") + "\n"
                    + "• Trạng thái cài đặt (" + targetPkg + "): " + (targetInstalled ? "Đã cài đặt" : "Chưa cài trên máy") + "\n"
                    + mismatchNote + "\n"
                    + "Khắc phục nếu không thấy tài khoản Google (MicroG-RE 8.0+):\n"
                    + "1. Mở ứng dụng MicroG-RE.\n"
                    + "2. Vào Tài khoản → Quyền riêng tư → bật 'Cho phép ứng dụng tìm tài khoản'.\n"
                    + "3. Tắt tối ưu pin cho MicroG-RE và mở lại Photos Aurora.\n\n"
                    + "Lưu ý minh bạch: Các tính năng tải mô hình theo yêu cầu (như Làm mờ nền chân dung) phụ thuộc đồng bộ Phenotype/MDD từ MicroG-RE 8.0+; Photos Aurora chạy hoàn toàn không cần root và không can thiệp xác thực thanh toán Google Play.";
        }
        String mismatchNote = variantMismatch
                ? "\n⚠️ GmsCore package mismatch: This build targets " + targetPkg
                + " while a different GmsCore variant is installed. Select the matching 'MicroG runtime variant' when patching.\n"
                : "";
        return "GmsCore / MicroG-RE Status:\n"
                + "• GmsCore patch: " + (patchedMicroG ? "Integrated (" + targetPkg + ")" : "Not selected (using stock Play Services)") + "\n"
                + "• Package status (" + targetPkg + "): " + (targetInstalled ? "Installed" : "Not installed") + "\n"
                + mismatchNote + "\n"
                + "If your Google account is hidden (MicroG-RE 8.0+):\n"
                + "1. Open MicroG-RE.\n"
                + "2. Go to Accounts → Privacy → enable 'Allow apps to find accounts'.\n"
                + "3. Disable battery optimization for MicroG-RE and reopen Photos Aurora.\n\n"
                + "Honest boundary: On-demand editor models (such as Portrait blur) depend on Phenotype/MDD sync via MicroG-RE 8.0+; Photos Aurora operates strictly non-root without bypassing Google Play Billing.";
    }

    public static void openMicroGSettingsOrDownload(Activity activity) {
        if (activity == null) return;
        try {
            PackageManager pm = activity.getPackageManager();
            String preferred = getConfiguredMicroGPackage();
            for (String pkg : new String[]{preferred, MICROG_RE_PACKAGE, MICROG_ALT_PACKAGE}) {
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
                    PhotosI18n.t("Unable to open MicroG-RE", "Không thể mở MicroG-RE"),
                    Toast.LENGTH_SHORT).show();
        }
    }
}
