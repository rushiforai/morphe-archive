/*
 * Copyright (C) 2026 toidicakhia
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
package me.toidicakhia.extension.azota;

import java.util.Locale;

/**
 * Immutable Vietnamese and English copy table and Credits metadata for Azota Patches Settings.
 * Primary titles intentionally avoid "Morphe" per NOTICE §7c branding guidelines.
 */
public final class AzotaStrings {

    public static final String AUTHOR = "toidicakhia";
    public static final String REPO_LABEL = "toidicakhia/morphe-app-patches";
    public static final String REPO_URL = "https://github.com/toidicakhia/morphe-app-patches";
    public static final String ISSUES_URL = "https://github.com/toidicakhia/morphe-app-patches/issues";
    public static final String DISCORD_URL = "https://discord.gg/evvcz7Muyj";
    public static final String KOFI_URL = "https://ko-fi.com/toidicakhia";
    public static final String LICENSE = "GPL-3.0";

    private static final AzotaStrings EN = new AzotaStrings(
            "Patches Settings",
            "Patches Settings",
            "Close",
            "Display Language",
            "Auto",
            "Tiếng Việt",
            "English",
            "Runtime Patches",
            "Immediate",
            "Next page load",
            "Remove app-leave watcher",
            "Prevent app switches and blur events from being reported",
            "Keep app resumed",
            "Skip paused/stopped lifecycle callbacks",
            "Keep WebView visible",
            "Block onPause and hidden visibility events in WebView",
            "Web anti-watcher JS shim",
            "Spoof visibilityState, focus, and fullscreen APIs in pages",
            "Reload page",
            "Reload the active page to apply the updated JS shim.",
            "Clear exam logs on startup",
            "Delete saved exam logs when the app starts",
            "Clear exam logs now",
            "Cleared %d exam log entries.",
            "No saved exam logs found.",
            "Allow screenshots",
            "Enable screenshots and suppress capture detection",
            "Bypass FLAG_SECURE",
            "Allow screenshots and screen recording on protected windows",
            "Suppress capture callbacks",
            "Block Android 14+/15+ screenshot and recording detection",
            "Build-Time Patches",
            "Active",
            "Not applied",
            "PairIP license stub",
            "Spoof Firebase signing certificate",
            "MicroG-RE support",
            "Credits & About",
            "Author",
            "Repository",
            "Bundle version",
            "Host app",
            "License",
            "GitHub",
            "Issues",
            "Discord",
            "Ko-fi",
            "Copied to clipboard",
            "If you paid for this build, or got it from anywhere other than the owner's official repository above, you are using a fake or replica version.",
            "Turn on “%s”?",
            "Use these patches only with permission. Using them during an exam may violate your school’s rules. You’re responsible for how you use them.",
            "Choose at least one option below for this patch to take effect.",
            "Cancel",
            "Turn on"
    );

    private static final AzotaStrings VI = new AzotaStrings(
            "Cài đặt bản vá",
            "Cài đặt bản vá",
            "Đóng",
            "Ngôn ngữ hiển thị",
            "Tự động",
            "Tiếng Việt",
            "English",
            "Bản vá khi chạy",
            "Tức thì",
            "Lần tải trang kế",
            "Gỡ theo dõi rời ứng dụng",
            "Ngăn báo cáo khi chuyển ứng dụng hoặc mất tiêu điểm",
            "Giữ ứng dụng hoạt động",
            "Bỏ qua callback vòng đời paused/stopped",
            "Giữ WebView hiển thị",
            "Chặn sự kiện onPause và ẩn trong WebView",
            "Lớp JS chống theo dõi",
            "Giả lập visibilityState, focus và toàn màn hình trên trang",
            "Tải lại trang",
            "Tải lại trang hiện tại để áp dụng thay đổi lớp JS.",
            "Xóa nhật ký thi khi mở ứng dụng",
            "Xóa các nhật ký thi đã lưu khi khởi động",
            "Xóa nhật ký thi ngay",
            "Đã xóa %d mục nhật ký thi.",
            "Không tìm thấy nhật ký thi nào.",
            "Cho phép chụp màn hình",
            "Cho phép chụp màn hình và tắt phát hiện quay/chụp",
            "Bỏ qua FLAG_SECURE",
            "Cho phép chụp và quay màn hình trên cửa sổ được bảo vệ",
            "Chặn callback phát hiện chụp",
            "Chặn phát hiện chụp/quay màn hình trên Android 14+/15+",
            "Bản vá lúc dựng APK",
            "Đang bật",
            "Chưa áp dụng",
            "Gỡ kiểm tra bản quyền PairIP",
            "Giả mạo chứng chỉ ký Firebase",
            "Hỗ trợ MicroG-RE",
            "Thông tin & Tác giả",
            "Tác giả",
            "Kho lưu trữ",
            "Phiên bản gói vá",
            "Ứng dụng gốc",
            "Giấy phép",
            "GitHub",
            "Báo lỗi",
            "Discord",
            "Ko-fi",
            "Đã sao chép liên kết",
            "Nếu bạn trả tiền cho bản dựng này, hoặc tải từ nơi khác ngoài kho lưu trữ chính thức của tác giả ở trên, bạn đang sử dụng bản giả mạo hoặc sao chép.",
            "Bật “%s”?",
            "Chỉ sử dụng các bản vá này khi được phép. Việc sử dụng chúng trong kỳ thi có thể vi phạm quy định của nhà trường. Bạn chịu trách nhiệm về cách mình sử dụng các bản vá này.",
            "Chọn ít nhất một tùy chọn bên dưới để bản vá này có hiệu lực.",
            "Hủy",
            "Bật"
    );

    public final String entryTitle;
    public final String sheetTitle;
    public final String closeLabel;
    public final String languageTitle;
    public final String langAuto;
    public final String langVi;
    public final String langEn;
    public final String runtimeSection;
    public final String badgeImmediate;
    public final String badgeNextLoad;
    public final String appLeaveTitle;
    public final String appLeaveSubtitle;
    public final String keepAppResumedTitle;
    public final String keepAppResumedSubtitle;
    public final String keepWebViewVisibleTitle;
    public final String keepWebViewVisibleSubtitle;
    public final String webAntiWatcherTitle;
    public final String webAntiWatcherSubtitle;
    public final String reloadPageAction;
    public final String reloadPageBanner;
    public final String clearExamLogsStartupTitle;
    public final String clearExamLogsStartupSubtitle;
    public final String clearExamLogsNowAction;
    public final String clearedLogsFormat;
    public final String noLogsFound;
    public final String allowScreenshotsTitle;
    public final String allowScreenshotsSubtitle;
    public final String bypassFlagSecureTitle;
    public final String bypassFlagSecureSubtitle;
    public final String suppressCaptureTitle;
    public final String suppressCaptureSubtitle;
    public final String buildSection;
    public final String statusActive;
    public final String statusNotApplied;
    public final String buildPairIp;
    public final String buildFirebaseCert;
    public final String buildMicroG;
    public final String creditsSection;
    public final String labelAuthor;
    public final String labelRepo;
    public final String labelBundleVersion;
    public final String labelHostApp;
    public final String labelLicense;
    public final String linkGitHub;
    public final String linkIssues;
    public final String linkDiscord;
    public final String linkKofi;
    public final String copiedToast;
    public final String disclaimer;
    final String enableTitle;
    private final String examDisclaimer;
    private final String enableOptionHint;
    final String cancelLabel;
    final String enableLabel;

    private AzotaStrings(
            String entryTitle,
            String sheetTitle,
            String closeLabel,
            String languageTitle,
            String langAuto,
            String langVi,
            String langEn,
            String runtimeSection,
            String badgeImmediate,
            String badgeNextLoad,
            String appLeaveTitle,
            String appLeaveSubtitle,
            String keepAppResumedTitle,
            String keepAppResumedSubtitle,
            String keepWebViewVisibleTitle,
            String keepWebViewVisibleSubtitle,
            String webAntiWatcherTitle,
            String webAntiWatcherSubtitle,
            String reloadPageAction,
            String reloadPageBanner,
            String clearExamLogsStartupTitle,
            String clearExamLogsStartupSubtitle,
            String clearExamLogsNowAction,
            String clearedLogsFormat,
            String noLogsFound,
            String allowScreenshotsTitle,
            String allowScreenshotsSubtitle,
            String bypassFlagSecureTitle,
            String bypassFlagSecureSubtitle,
            String suppressCaptureTitle,
            String suppressCaptureSubtitle,
            String buildSection,
            String statusActive,
            String statusNotApplied,
            String buildPairIp,
            String buildFirebaseCert,
            String buildMicroG,
            String creditsSection,
            String labelAuthor,
            String labelRepo,
            String labelBundleVersion,
            String labelHostApp,
            String labelLicense,
            String linkGitHub,
            String linkIssues,
            String linkDiscord,
            String linkKofi,
            String copiedToast,
            String disclaimer,
            String enableTitle,
            String examDisclaimer,
            String enableOptionHint,
            String cancelLabel,
            String enableLabel) {
        this.entryTitle = entryTitle;
        this.sheetTitle = sheetTitle;
        this.closeLabel = closeLabel;
        this.languageTitle = languageTitle;
        this.langAuto = langAuto;
        this.langVi = langVi;
        this.langEn = langEn;
        this.runtimeSection = runtimeSection;
        this.badgeImmediate = badgeImmediate;
        this.badgeNextLoad = badgeNextLoad;
        this.appLeaveTitle = appLeaveTitle;
        this.appLeaveSubtitle = appLeaveSubtitle;
        this.keepAppResumedTitle = keepAppResumedTitle;
        this.keepAppResumedSubtitle = keepAppResumedSubtitle;
        this.keepWebViewVisibleTitle = keepWebViewVisibleTitle;
        this.keepWebViewVisibleSubtitle = keepWebViewVisibleSubtitle;
        this.webAntiWatcherTitle = webAntiWatcherTitle;
        this.webAntiWatcherSubtitle = webAntiWatcherSubtitle;
        this.reloadPageAction = reloadPageAction;
        this.reloadPageBanner = reloadPageBanner;
        this.clearExamLogsStartupTitle = clearExamLogsStartupTitle;
        this.clearExamLogsStartupSubtitle = clearExamLogsStartupSubtitle;
        this.clearExamLogsNowAction = clearExamLogsNowAction;
        this.clearedLogsFormat = clearedLogsFormat;
        this.noLogsFound = noLogsFound;
        this.allowScreenshotsTitle = allowScreenshotsTitle;
        this.allowScreenshotsSubtitle = allowScreenshotsSubtitle;
        this.bypassFlagSecureTitle = bypassFlagSecureTitle;
        this.bypassFlagSecureSubtitle = bypassFlagSecureSubtitle;
        this.suppressCaptureTitle = suppressCaptureTitle;
        this.suppressCaptureSubtitle = suppressCaptureSubtitle;
        this.buildSection = buildSection;
        this.statusActive = statusActive;
        this.statusNotApplied = statusNotApplied;
        this.buildPairIp = buildPairIp;
        this.buildFirebaseCert = buildFirebaseCert;
        this.buildMicroG = buildMicroG;
        this.creditsSection = creditsSection;
        this.labelAuthor = labelAuthor;
        this.labelRepo = labelRepo;
        this.labelBundleVersion = labelBundleVersion;
        this.labelHostApp = labelHostApp;
        this.labelLicense = labelLicense;
        this.linkGitHub = linkGitHub;
        this.linkIssues = linkIssues;
        this.linkDiscord = linkDiscord;
        this.linkKofi = linkKofi;
        this.copiedToast = copiedToast;
        this.disclaimer = disclaimer;
        this.enableTitle = enableTitle;
        this.examDisclaimer = examDisclaimer;
        this.enableOptionHint = enableOptionHint;
        this.cancelLabel = cancelLabel;
        this.enableLabel = enableLabel;
    }

    String enableMessage(boolean hasSelection) {
        return hasSelection ? examDisclaimer : examDisclaimer + "\n\n" + enableOptionHint;
    }

    public static AzotaStrings forLanguage(String lang) {
        return lang != null && lang.trim().toLowerCase(Locale.ROOT).startsWith("en") ? EN : VI;
    }

    public static AzotaStrings current() {
        return forLanguage(AzotaSettings.resolveEffectiveLanguage());
    }
}
