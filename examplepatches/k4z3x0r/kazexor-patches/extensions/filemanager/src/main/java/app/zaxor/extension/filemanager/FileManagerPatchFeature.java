/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/filemanager/src/main/java/app/zaxor/extension/filemanager/FileManagerPatchFeature.java

package app.zaxor.extension.filemanager;

import app.zaxor.aurora.AuroraI18n;

public enum FileManagerPatchFeature {
    ORGANIZER_MODE_STUDIO(
            "fm_organizer_mode",
            "Organizer Mode (70/30 Split Sorter)",
            "Chế Độ Phân Loại Nhanh (Organizer Mode 70/30)",
            "Adds an asymmetric 70% file grid + 30% pinned folder rail with single-tap multi-select, drag-and-drop move, double-tap preview, silent auto-rename, and permanent top-bar Undo/Redo.",
            "Thêm bố cục 70% lưới tệp + 30% cột thư mục ghim: chạm 1 lần chọn nhiều tệp, kéo thả di chuyển, chạm đúp xem toàn màn hình, tự đổi tên khi trùng & nút Hoàn tác/Làm lại cố định trên cùng.",
            "Organizer Mode studio is hidden; File Manager Plus runs completely stock.",
            "Ẩn Chế Độ Phân Loại Nhanh; File Manager Plus chạy hoàn toàn mặc định.",
            Section.ORGANIZER,
            true,
            true
    ),
    SILENT_CONFLICT_RENAME(
            "fm_silent_rename",
            "Silent Auto-Rename on Conflict",
            "Tự Đổi Tên Khi Trùng Tệp (Không Popup)",
            "When moving files into a folder that already has a file with the same name, silently renames to 'name (1).ext' without interrupting your sorting flow.",
            "Khi di chuyển gặp tệp trùng tên, tự động đổi thành 'tên (1).ext' không bật hộp thoại làm gián đoạn.",
            "Conflicts skip moving instead of auto-renaming.",
            "Bỏ qua tệp trùng tên thay vì tự động đổi tên.",
            Section.ORGANIZER,
            true,
            true
    ),
    REFRESH_120HZ(
            "fm_refresh_120hz",
            "120Hz High Refresh Rate Lock",
            "Khóa Tần Số Quét 120Hz",
            "Requests the highest supported display refresh rate for buttery-smooth thumbnail scrolling.",
            "Ưu tiên tần số quét màn hình cao nhất giúp cuộn lưới ảnh/tệp mượt mà.",
            "Uses Android default refresh rate.",
            "Dùng tần số quét mặc định của Android.",
            Section.DISPLAY,
            false,
            true
    ),
    KEEP_SCREEN_AWAKE(
            "fm_keep_awake",
            "Keep Screen Awake While Sorting",
            "Giữ Màn Hình Luôn Sáng Khi Dọn Tệp",
            "Prevents screen sleep during long photo/download sorting sessions.",
            "Giữ màn hình không tự tắt trong lúc đang phân loại nhiều tệp.",
            "Uses system screen timeout.",
            "Dùng thời gian tắt màn hình mặc định.",
            Section.DISPLAY,
            false,
            true
    ),
    NIGHT_DIMMER(
            "fm_night_dimmer",
            "OLED Night Dimmer Overlay",
            "Lớp Lọc Dịu Mắt Ban Đêm (OLED)",
            "Applies a gentle low-glare dimming veil over File Manager Plus for late-night sorting.",
            "Phủ lớp lọc giảm chói dịu mắt khi dọn tệp vào ban đêm.",
            "No dimmer overlay applied.",
            "Không phủ lớp lọc dịu mắt.",
            Section.DISPLAY,
            false,
            true
    ),
    DOUBLE_BACK_EXIT(
            "fm_double_back_exit",
            "Double-Back to Exit Guard",
            "Nhấn Back 2 Lần Để Thoát",
            "Requires pressing Back twice within 2 seconds on the root screen to avoid accidental exits.",
            "Yêu cầu bấm Back 2 lần trong 2 giây để tránh thoát nhầm ứng dụng.",
            "Single Back press exits immediately.",
            "Bấm Back 1 lần thoát ngay.",
            Section.DISPLAY,
            false,
            true
    ),
    RECENTS_PRIVACY_VEIL(
            "fm_recents_veil",
            "Recents & Screenshot Privacy Shield",
            "Khiên Riêng Tư Đa Nhiệm & Ảnh Chụp",
            "Applies FLAG_SECURE to hide sensitive local files in the Android Recents overview.",
            "Bật FLAG_SECURE ẩn hình thu nhỏ tệp nhạy cảm trong trình Đa nhiệm.",
            "Recents preview and screenshots remain normal.",
            "Xem trước Đa nhiệm và chụp màn hình bình thường.",
            Section.PRIVACY,
            false,
            true
    ),
    CLONE_PACKAGE(
            "fm_clone_package",
            "Side-by-Side Clone Package",
            "Cài Song Song (File Manager X0R)",
            "Installed as an independent package beside the Play Store app.",
            "Được cài đặt song song độc lập với bản File Manager Plus gốc.",
            "Uses original package name.",
            "Dùng tên gói gốc.",
            Section.PRIVACY,
            true,
            false
    );

    public enum Section {
        ORGANIZER("Organizer Mode", "Phân Loại Nhanh"),
        DISPLAY("Display & Comfort", "Hiển Thị & Tiện Ích"),
        PRIVACY("Privacy & Setup", "Riêng Tư & Thiết Lập");

        public final String titleEn;
        public final String titleVi;

        Section(String titleEn, String titleVi) {
            this.titleEn = titleEn;
            this.titleVi = titleVi;
        }

        public String getTitle() {
            return AuroraI18n.localize(titleEn, titleVi);
        }
    }

    public final String id;
    public final String titleEn;
    public final String titleVi;
    public final String descEn;
    public final String descVi;
    public final String offDescEn;
    public final String offDescVi;
    public final Section section;
    public final boolean defaultOn;
    public final boolean liveToggle;

    FileManagerPatchFeature(
            String id,
            String titleEn,
            String titleVi,
            String descEn,
            String descVi,
            String offDescEn,
            String offDescVi,
            Section section,
            boolean defaultOn,
            boolean liveToggle
    ) {
        this.id = id;
        this.titleEn = titleEn;
        this.titleVi = titleVi;
        this.descEn = descEn;
        this.descVi = descVi;
        this.offDescEn = offDescEn;
        this.offDescVi = offDescVi;
        this.section = section;
        this.defaultOn = defaultOn;
        this.liveToggle = liveToggle;
    }

    public String getTitle() {
        return AuroraI18n.localize(titleEn, titleVi);
    }

    public String getWhenOn() {
        return AuroraI18n.localize(descEn, descVi);
    }

    public String getWhenOff() {
        return AuroraI18n.localize(offDescEn, offDescVi);
    }
}
