// Copyright (C) 2026 KazeXor contributors (https://github.com/k4z3x0r/kazexor-patches)
// SPDX-License-Identifier: GPL-3.0-or-later
package app.zaxor.extension.booking;

import app.zaxor.aurora.AuroraI18n;

public enum BookingPatchFeature {
    STAY(BookingHooks.DATES, "Private property links", "Liên kết chỗ nghỉ riêng tư",
            "Omit dates, rooms and guest details from hotel links.", "Bỏ ngày ở, phòng và thông tin khách khỏi liên kết khách sạn."),
    ATTRACTION(BookingHooks.ATTRACTION, "Attraction links", "Liên kết điểm tham quan",
            "Hide the date and time slot when sharing.", "Ẩn ngày và khung giờ khi chia sẻ."),
    RECENT(BookingHooks.CARDS, "Recent searches", "Tìm kiếm gần đây",
            "Card limit when Home reopens", "Số thẻ tối đa khi mở lại trang chủ"),
    REDUCE(BookingHooks.MOTION, "Reduced press motion", "Giảm chuyển động",
            "Skip button scaling on newly opened screens.", "Không co nút khi nhấn trên màn hình mở sau đó."),
    SPACING(BookingHooks.SPACING, "Summary spacing", "Khoảng cách trong tóm tắt",
            "Stay and car rental summaries", "Tóm tắt chỗ nghỉ và thuê xe"),
    LINK(BookingHooks.FLIGHT, "Flight link only", "Chỉ gửi liên kết chuyến bay",
            "Remove the introduction when sharing a flight.", "Bỏ lời giới thiệu khi chia sẻ chuyến bay."),
    LOADING(BookingHooks.LOADING, "Readable loading status", "Trạng thái đang tải dễ đọc",
            "Show a fallback label when a loading message is empty.", "Hiện nhãn dự phòng khi trạng thái tải trống."),
    FLOAT(BookingHooks.PILL, "Floating X0R button", "Nút X0R nổi",
            "Open these controls from the edge of the screen.", "Mở bảng tùy chỉnh từ cạnh màn hình.");

    final int bit;
    private final String title, titleVi, detail, detailVi;
    BookingPatchFeature(int bit, String title, String titleVi, String detail, String detailVi) {
        this.bit = bit;
        this.title = title;
        this.titleVi = titleVi;
        this.detail = detail;
        this.detailVi = detailVi;
    }
    private static String localized(String en, String vi) {
        try {
            String value = AuroraI18n.localize(en, vi);
            return value == null || value.trim().isEmpty() ? en : value;
        } catch (RuntimeException | LinkageError unavailable) { return en; }
    }
    String title() { return localized(title, titleVi); }
    String detail() { return localized(detail, detailVi); }
    String label() { return title() + "\n" + detail(); }
    boolean matches(String query, String localized) {
        if (query == null || query.isEmpty()) return true;
        if (query.length() > 512) return false;
        try {
            return AuroraI18n.matchesCrossLanguage(query, localized == null ? "" : localized,
                    title + " " + detail, titleVi + " " + detailVi, name());
        } catch (RuntimeException | LinkageError unavailable) { return false; }
    }
    static String loadingLabel() { return localized("Loading…", "Đang tải…"); }
    static String subtitle() { return localized("Travel controls", "Tùy chỉnh du lịch"); }
}
