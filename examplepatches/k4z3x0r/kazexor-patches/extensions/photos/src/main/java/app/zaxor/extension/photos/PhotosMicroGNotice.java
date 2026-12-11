/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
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

    public static final String MICROG_RE_PACKAGE = "app.revanced.android.gms";
    public static final String MICROG_ALT_PACKAGE = "app.morphe.android.gms";
    public static final String MICROG_DOWNLOAD_URL = "https://github.com/MorpheApp/MicroG-RE/releases/latest";

    private PhotosMicroGNotice() {
    }

    public static boolean isMicroGInstalled(Context context) {
        if (context == null) return false;
        PackageManager pm = context.getPackageManager();
        for (String pkg : new String[]{MICROG_RE_PACKAGE, MICROG_ALT_PACKAGE}) {
            try {
                pm.getPackageInfo(pkg, 0);
                return true;
            } catch (Throwable ignored) {
            }
        }
        return false;
    }

    public static String buildGuidanceText(Context context) {
        boolean installed = isMicroGInstalled(context);
        boolean patchedMicroG = PhotosSettings.isApplied(PhotosPatchFeature.GMSCORE_SUPPORT);
        if (PhotosI18n.isVietnamese()) {
            return "Trạng thái GmsCore / MicroG-RE:\n"
                    + "• Gói vá GmsCore: " + (patchedMicroG ? "Đã tích hợp" : "Chưa bật (đang dùng Play Services gốc)") + "\n"
                    + "• MicroG-RE (" + MICROG_RE_PACKAGE + "): " + (installed ? "Đã cài đặt" : "Chưa cài trên máy") + "\n\n"
                    + "Khắc phục nếu không thấy tài khoản Google (MicroG-RE 7.5+):\n"
                    + "1. Mở ứng dụng MicroG-RE.\n"
                    + "2. Vào Tài khoản → Quyền riêng tư → bật 'Cho phép ứng dụng tìm tài khoản'.\n"
                    + "3. Tắt tối ưu pin cho MicroG-RE và mở lại Photos X0R.\n\n"
                    + "Lưu ý minh bạch: Các tính năng tải mô hình theo yêu cầu (như Làm mờ nền chân dung) phụ thuộc đồng bộ Phenotype/MDD từ MicroG-RE 7.5+; Photos X0R chạy hoàn toàn không cần root và không can thiệp xác thực thanh toán Google Play.";
        }
        return "GmsCore / MicroG-RE Status:\n"
                + "• GmsCore patch: " + (patchedMicroG ? "Integrated" : "Not selected (using stock Play Services)") + "\n"
                + "• MicroG-RE (" + MICROG_RE_PACKAGE + "): " + (installed ? "Installed" : "Not installed") + "\n\n"
                + "If your Google account is hidden (MicroG-RE 7.5+):\n"
                + "1. Open MicroG-RE.\n"
                + "2. Go to Accounts → Privacy → enable 'Allow apps to find accounts'.\n"
                + "3. Disable battery optimization for MicroG-RE and reopen Photos X0R.\n\n"
                + "Honest boundary: On-demand editor models (such as Portrait blur) depend on Phenotype/MDD sync via MicroG-RE 7.5+; Photos X0R operates strictly non-root without bypassing Google Play Billing.";
    }

    public static void openMicroGSettingsOrDownload(Activity activity) {
        if (activity == null) return;
        try {
            PackageManager pm = activity.getPackageManager();
            for (String pkg : new String[]{MICROG_RE_PACKAGE, MICROG_ALT_PACKAGE}) {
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
