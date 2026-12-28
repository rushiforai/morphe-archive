/*
 * Portions derived from https://github.com/RyuuseiAkira/locket-patches (GPL-3.0)
 * Modified by https://github.com/k4z3x0r/kazexor-patches
 * Copyright (C) 2026 RyuuseiAkira
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * 2026-12-18 đến 2026-12-20: thay danh mục, nhóm tính năng và cách tra bản dịch.
 * SPDX-License-Identifier: GPL-3.0-only
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketPatchFeature.java
// Java / Android API 26+ / 81 Native 2.6.x Locket feature descriptors & 55+ AuroraI18n localization

package app.zaxor.extension.locket;

import java.util.Collections;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import app.zaxor.aurora.AuroraI18n;

public enum LocketPatchFeature {

    // 01 · Settings & Core Hub (5)
    AURORA_HUB(
            "lk_kx_hub",
            Section.CORE_HUB,
            "Aurora Control Hub",
            "Trung tâm điều khiển Aurora",
            "Exclusive native Settings entry, dynamic shortcut, Safe Mode, and opt-in floating pill (default OFF).",
            "Nút cài đặt riêng, phím tắt Launcher, Safe Mode và nút nổi X0R (mặc định TẮT).",
            true
    ),
    UPDATE_BYPASS(
            "lk_kx_update_bypass",
            Section.CORE_HUB,
            "Forced-Update Bypass",
            "Bỏ qua ép cập nhật",
            "Dismisses mandatory update walls on patched builds so Locket keeps launching smoothly.",
            "Bỏ qua màn hình bắt buộc cập nhật trên bản đã vá để Locket mở mượt mà.",
            true
    ),
    EMAIL_LOGIN(
            "lk_kx_email_login",
            Section.CORE_HUB,
            "Email Sign-In Unlocker",
            "Mở khóa đăng nhập Email",
            "Always exposes direct Email sign-in alongside phone authentication.",
            "Luôn hiển thị tùy chọn đăng nhập trực tiếp bằng Email song song với số điện thoại.",
            true
    ),
    FLAG_LAB(
            "lk_kx_flag_lab",
            Section.CORE_HUB,
            "Live Flag Lab",
            "Phòng thí nghiệm cờ cấu hình",
            "Choose app defaults or override nine display settings when Locket reloads them.",
            "Chọn mặc định hoặc điều chỉnh 9 tùy chọn giao diện khi Locket đọc lại cấu hình.",
            true
    ),
    MULTI_WINDOW(
            "lk_kx_multi_window",
            Section.CORE_HUB,
            "Multi-Window & Foldable Mode",
            "Đa cửa sổ & màn hình gập",
            "Enables split-screen, freeform windows, and compact foldable layouts across Locket activities.",
            "Bật chia đôi màn hình, cửa sổ tự do và bố cục màn hình gập trên toàn bộ Locket.",
            true
    ),

    // 02 · Camera & Capture Studio (12)
    FAST_SHUTTER(
            "lk_kx_fast_shutter",
            Section.CAMERA_CAPTURE,
            "Skip camera settling delay",
            "Bỏ thời gian chờ camera",
            "Skip the optional wait before capture. Focus can be less stable.",
            "Bỏ bước chờ trước khi chụp. Ảnh có thể kém nét.",
            true
    ),
    SILENT_SHUTTER(
            "lk_kx_silent_shutter",
            Section.CAMERA_CAPTURE,
            "Mute shutter sounds",
            "Tắt tiếng màn trập",
            "Mute camera sounds played through Android media sound controls.",
            "Tắt âm thanh máy ảnh phát qua bộ điều khiển âm thanh của Android.",
            false
    ),
    REAR_UNMIRROR(
            "lk_kx_rear_unmirror",
            Section.CAMERA_CAPTURE,
            "Flip a photo",
            "Lật ảnh",
            "Mirror the selected photo horizontally in the studio.",
            "Lật ngang ảnh đã chọn trong phòng ảnh.",
            false
    ),
    ZOOM_BAR(
            "lk_kx_zoom_bar",
            Section.CAMERA_CAPTURE,
            "Ultra-wide camera",
            "Camera góc siêu rộng",
            "Request the separate ultra-wide lens on supported devices.",
            "Hiện lựa chọn ống kính góc siêu rộng nếu máy hỗ trợ.",
            true
    ),
    ZOOM_TAP_STOPS(
            "lk_kx_zoom_tap_stops",
            Section.CAMERA_CAPTURE,
            "Camera zoom stops",
            "Các mức thu phóng camera",
            "Cycle through available zoom ratios when tapping the zoom button.",
            "Bấm nút thu phóng để chuyển qua các mức camera hỗ trợ.",
            true
    ),
    EXPOSURE_FOCUS(
            "lk_kx_exposure_focus",
            Section.CAMERA_CAPTURE,
            "Photo brightness",
            "Độ sáng ảnh",
            "Lighten or darken a copy of a photo in the studio.",
            "Tăng hoặc giảm độ sáng bản sao trong phòng ảnh.",
            false
    ),
    GRID_HORIZON(
            "lk_kx_grid_horizon",
            Section.CAMERA_CAPTURE,
            "Camera grid and level",
            "Lưới và thước cân bằng",
            "Show a rule-of-thirds grid and a tilt indicator.",
            "Hiện lưới một phần ba và thanh chỉ độ nghiêng.",
            true
    ),
    SELFIE_FLASH(
            "lk_kx_selfie_flash",
            Section.CAMERA_CAPTURE,
            "Screen fill light",
            "Ánh sáng viền màn hình",
            "Draw a warm light around the edges of the screen.",
            "Hiện viền sáng tông ấm quanh màn hình.",
            false
    ),
    VOLUME_TIMER(
            "lk_kx_volume_timer",
            Section.CAMERA_CAPTURE,
            "Volume Key Countdown",
            "Đếm ngược bằng phím âm lượng",
            "Uses either volume key in Locket to display a 3-second countdown without taking a photo.",
            "Nhấn phím âm lượng trong Locket để đếm ngược 3 giây. Ứng dụng không tự chụp ảnh.",
            false
    ),
    LANDSCAPE_POCKET(
            "lk_kx_landscape_pocket",
            Section.CAMERA_CAPTURE,
            "Camera rotation",
            "Xoay camera",
            "Allow the viewfinder to follow screen rotation.",
            "Cho phép khung ngắm xoay theo màn hình.",
            false
    ),
    HQ_MEDIA(
            "lk_kx_hq_media",
            Section.CAMERA_CAPTURE,
            "JPEG quality",
            "Chất lượng JPEG",
            "Use the JPEG compression quality selected in advanced settings.",
            "Dùng mức chất lượng nén JPEG đã chọn trong phần tinh chỉnh.",
            true
    ),
    PHOTO_UPLOAD_SIZE(
            "lk_kx_photo_upload_size",
            Section.CAMERA_CAPTURE,
            "Photo Upload Size",
            "Dung lượng ảnh tải lên",
            "Show the local photo size in bytes before a new upload.",
            "Hiển thị số byte của ảnh trên máy trước lượt tải lên mới.",
            true
    ),
    VIDEO_UPLOAD_SIZE(
            "lk_kx_video_upload_size",
            Section.CAMERA_CAPTURE,
            "Video Upload Size",
            "Dung lượng video tải lên",
            "Show the local video size in bytes before a new upload.",
            "Hiển thị số byte của video trên máy trước lượt tải lên mới.",
            true
    ),
    POCKET_SHUTTER(
            "lk_kx_pocket_shutter",
            Section.CAMERA_CAPTURE,
            "Pocket Shutter Protection",
            "Chống chạm nhầm nút chụp",
            "Block camera taps when the proximity sensor detects a cover.",
            "Chặn thao tác chạm nút chụp khi cảm biến tiệm cận phát hiện vật che.",
            false
    ),
    CAMERA_JPEG_LIMIT(
            "lk_kx_camera_jpeg_limit",
            Section.CAMERA_CAPTURE,
            "Camera JPEG Size Limit",
            "Giới hạn kích thước JPEG chụp",
            "Limit camera JPEGs to 1600 pixels on the longest side.",
            "Giới hạn cạnh dài nhất của ảnh JPEG chụp ở 1600 pixel.",
            false
    ),
    GALLERY_IMPORT(
            "lk_kx_gallery_import",
            Section.CAMERA_CAPTURE,
            "Gallery studio",
            "Phòng ảnh thư viện",
            "Preview a gallery photo and save a JPEG copy up to 2048 px. No automatic posting.",
            "Xem ảnh thư viện và lưu bản sao JPEG tối đa 2048 px. Không tự đăng ảnh.",
            false
    ),

    // 03 · Creative FX & Film Lab (9)
    FILM_FILTERS(
            "lk_kx_film_filters",
            Section.CREATIVE_LAB,
            "Film tones",
            "Tông màu phim",
            "Apply warm film or monochrome tones to a photo copy.",
            "Áp tông phim ấm hoặc đen trắng lên bản sao ảnh.",
            false
    ),
    LUT_GRADING(
            "lk_kx_lut_grading",
            Section.CREATIVE_LAB,
            "Photo LUT",
            "Bảng màu ảnh",
            "Apply a local 3D .cube file with a standard input range and a grid of up to 33 points per axis.",
            "Áp tệp .cube 3D cục bộ có dải đầu vào chuẩn và tối đa 33 điểm mỗi trục.",
            false
    ),
    DUAL_PHOTOBOOTH(
            "lk_kx_dual_photobooth",
            Section.CREATIVE_LAB,
            "Two-photo collage",
            "Ghép hai ảnh",
            "Place a second photo beside the first in the studio.",
            "Ghép ảnh thứ hai cạnh ảnh đầu trong phòng ảnh.",
            false
    ),
    FILM_STRIP(
            "lk_kx_film_strip",
            Section.CREATIVE_LAB,
            "Film Strip Poster",
            "Dải ảnh phim",
            "Arrange 2 to 4 selected photos in a vertical film strip.",
            "Xếp từ 2 đến 4 ảnh đã chọn thành dải phim dọc.",
            false
    ),
    LOCAL_JPEG_MODEL(
            "lk_kx_local_jpeg_model",
            Section.CAMERA_CAPTURE,
            "Camera Model for JPEG Copies",
            "Model máy ảnh cho bản sao JPEG",
            "Add a camera model label to a new JPEG copy from Studio.",
            "Thêm nhãn model máy ảnh vào bản sao JPEG mới từ Studio.",
            true
    ),
    STUDIO_SHARE(
            "lk_kx_studio_share",
            Section.CREATIVE_LAB,
            "Studio Share Sheet",
            "Bảng chia sẻ phòng ảnh",
            "Save a JPEG copy and open the Android share sheet.",
            "Lưu bản sao JPEG và mở bảng chia sẻ Android.",
            false
    ),
    DATE_STAMP(
            "lk_kx_date_stamp",
            Section.CREATIVE_LAB,
            "Today’s date stamp",
            "Đóng dấu ngày hôm nay",
            "Add the current local date to the photo copy.",
            "Thêm ngày hiện tại trên máy vào bản sao ảnh.",
            false
    ),
    DOODLE_STICKER(
            "lk_kx_doodle_sticker",
            Section.CREATIVE_LAB,
            "Draw on a photo",
            "Vẽ lên ảnh",
            "Draw with your finger on a photo copy in the studio.",
            "Dùng ngón tay vẽ lên bản sao trong phòng ảnh.",
            false
    ),
    PRIVATE_UPLOAD(
            "lk_kx_private_upload",
            Section.PRIVACY_SECURITY,
            "Private upload",
            "G\u1eedi ri\u00eang cho t\u00f4i",
            "While on, new photos and videos are sent only to you, even when friends are selected.",
            "Khi b\u1eadt, \u1ea3nh v\u00e0 video m\u1edbi ch\u1ec9 g\u1eedi cho b\u1ea1n, k\u1ec3 c\u1ea3 khi \u0111ang ch\u1ecdn b\u1ea1n b\u00e8.",
            false
    ),
    KEEP_FLASH(
            "lk_kx_keep_flash",
            Section.CAMERA_CAPTURE,
            "Camera Torch Hold",
            "Giữ đèn flash",
            "Keep the torch on while the camera is visible.",
            "Giữ đèn sáng khi camera đang hiển thị.",
            true
    ),
    VIEWFINDER_TOOLS(
            "lk_kx_viewfinder_tools",
            Section.CAMERA_CAPTURE,
            "Viewfinder Tools",
            "Ngăn công cụ camera",
            "Open camera controls from the viewfinder.",
            "Mở các công cụ ngay trên kính ngắm.",
            false
    ),
    SKIP_CROP(
            "lk_kx_skip_crop",
            Section.CAMERA_CAPTURE,
            "Square Video Import",
            "Nhập video vuông",
            "With Gallery Video on, skip encoding compatible square videos.",
            "Khi bật Video từ thư viện, bỏ qua mã hóa lại video vuông tương thích.",
            true
    ),
    MOTION_STILL(
            "lk_kx_motion_still",
            Section.CAMERA_CAPTURE,
            "Motion Photo Still",
            "Ảnh tĩnh từ Motion Photo",
            "With Gallery Video on, import only the still frame of a Motion Photo.",
            "Khi bật Video từ thư viện, chỉ lấy ảnh tĩnh của Motion Photo.",
            false
    ),
    FEED_LIKE(
            "lk_kx_feed_like",
            Section.FEED_GOLD,
            "Double Tap Like",
            "Chạm hai lần để thích",
            "Double tap a History photo to send a heart.",
            "Chạm hai lần vào ảnh trong Lịch sử để gửi tim.",
            false
    ),
    HISTORY_LIBRARY(
            "lk_kx_history_library",
            Section.FEED_GOLD,
            "History Search and Bookmarks",
            "Tìm và đánh dấu Lịch sử",
            "Search loaded moments by friend or date and bookmark them.",
            "Tìm khoảnh khắc đã tải theo bạn bè hoặc ngày và đánh dấu.",
            true
    ),
    WIDGET_LIKE(
            "lk_kx_widget_like",
            Section.WIDGET_PACKAGING,
            "Widget Double Tap Like",
            "Chạm hai lần trên widget",
            "Double tap a widget to send a heart for that moment.",
            "Chạm hai lần lên widget để thả tim cho khoảnh khắc đó.",
            true
    ),
    WIDGET_FRIENDS(
            "lk_kx_widget_friends",
            Section.WIDGET_PACKAGING,
            "Widget Friend Filter",
            "Lọc bạn bè trên widget",
            "Show only selected friends on the widget.",
            "Chỉ hiện bạn bè đã chọn trên widget.",
            true
    ),
    DEFAULT_BACK_CAMERA(
            "lk_kx_default_back_camera",
            Section.CAMERA_CAPTURE,
            "Start on back camera",
            "M\u1edf b\u1eb1ng camera sau",
            "Open the camera facing away from you.",
            "M\u1edf camera quay ra ph\u00eda tr\u01b0\u1edbc m\u1eb7t b\u1ea1n.",
            false
    ),
    BATTERY_CAPTION(
            "lk_kx_battery_caption",
            Section.FEED_GOLD,
            "Battery in time caption",
            "Pin trong ch\u00fa th\u00edch gi\u1edd",
            "Add the battery level to the time caption.",
            "Th\u00eam m\u1ee9c pin v\u00e0o ch\u00fa th\u00edch gi\u1edd.",
            true
    ),
    TIME_OFFSET(
            "lk_kx_time_offset",
            Section.FEED_GOLD,
            "Time caption offset",
            "L\u1ec7ch gi\u1edd ch\u00fa th\u00edch",
            "Shift the time caption by the minutes you set.",
            "D\u1eddi gi\u1edd tr\u00ean ch\u00fa th\u00edch theo s\u1ed1 ph\u00fat b\u1ea1n \u0111\u1eb7t.",
            false
    ),
    WEATHER_LOCATION(
            "lk_kx_weather_location",
            Section.FEED_GOLD,
            "Weather location",
            "V\u1ecb tr\u00ed th\u1eddi ti\u1ebft",
            "Use the coordinates you set for weather captions.",
            "D\u00f9ng to\u1ea1 \u0111\u1ed9 b\u1ea1n \u0111\u1eb7t cho ch\u00fa th\u00edch th\u1eddi ti\u1ebft.",
            false
    ),
    UPLOAD_NOTICE(
            "lk_kx_upload_notice",
            Section.PRIVACY_SECURITY,
            "Upload failure notice",
            "B\u00e1o khi t\u1ea3i l\u00ean l\u1ed7i",
            "Show a notification when a send fails.",
            "Hi\u1ec7n th\u00f4ng b\u00e1o khi g\u1eedi th\u1ea5t b\u1ea1i.",
            true
    ),
    GOLD_ACCENT(
            "lk_kx_gold_accent",
            Section.PRIVACY_SECURITY,
            "Accent colour",
            "Màu nhấn",
            "Replace the yellow accent with your colour.",
            "Thay màu nhấn vàng bằng màu bạn chọn.",
            false
    ),
    STREAK_DISPLAY(
            "lk_kx_streak_display",
            Section.PRIVACY_SECURITY,
            "Streak number on this device",
            "Số streak trên máy này",
            "Change the streak shown on your send screen only.",
            "Chỉ đổi số streak trên màn hình gửi của bạn.",
            false
    ),
    HISTORY_REACTION_FIX(
            "lk_kx_history_reaction_fix",
            Section.FEED_GOLD,
            "Fix reactions in History",
            "Sửa thả cảm xúc trong Lịch sử",
            "Include the from_memory flag on reactions sent from History so recipients receive them.",
            "Gửi kèm cờ from_memory khi thả cảm xúc từ Lịch sử để người nhận nhận được.",
            true
    ),
    HISTORY_SWIPE_FIX(
            "lk_kx_history_swipe_fix",
            Section.APPEARANCE_PERF,
            "Fix history swipe stall",
            "Sửa khựng vuốt Lịch sử",
            "Disable overscroll stretch on History pagers and scroll containers so rapid swipes stay smooth.",
            "Tắt co giãn quá cuộn ở trang Lịch sử để vuốt nhanh không bị khựng.",
            false
    ),
    STREAK_SILENCER(
            "lk_kx_streak_silencer",
            Section.PRIVACY_SECURITY,
            "Streak & nudge silencer",
            "Tắt nhắc nhở chuỗi Streak",
            "Silence daily streak reminder nudges and streak notification prompts.",
            "Tắt thông báo nhắc nhở giữ chuỗi Streak hằng ngày.",
            true
    ),
    HISTORY_SOUND(
            "lk_kx_history_sound",
            Section.APPEARANCE_PERF,
            "History video sound",
            "\u00C2m thanh video l\u1ECBch s\u1EED",
            "Play videos in history with sound instead of muted.",
            "Ph\u00E1t video trong l\u1ECBch s\u1EED c\u00F3 ti\u1EBFng thay v\u00EC t\u1EAFt ti\u1EBFng.",
            true
    ),
    VOLUME_ZOOM(
            "lk_kx_volume_zoom",
            Section.CAMERA_CAPTURE,
            "Volume key zoom",
            "Zoom b\u1EB1ng ph\u00EDm \u00E2m l\u01B0\u1EE3ng",
            "Use the volume keys to zoom while the camera is open.",
            "D\u00F9ng ph\u00EDm \u00E2m l\u01B0\u1EE3ng \u0111\u1EC3 zoom khi camera \u0111ang m\u1EDF.",
            true
    ),
    VIDEO_FX(
            "lk_kx_video_fx",
            Section.CREATIVE_LAB,
            "Silent video copy",
            "Bản sao video tắt tiếng",
            "Save an MP4 copy of a selected video without its audio track.",
            "Lưu bản sao MP4 của video đã chọn và bỏ phần âm thanh.",
            false
    ),
    DRAFTS_VAULT(
            "lk_kx_drafts_vault",
            Section.CREATIVE_LAB,
            "Private photo draft",
            "Ảnh nháp riêng",
            "Save one photo draft on this device. Saving again replaces it.",
            "Lưu một ảnh nháp trên thiết bị. Lần lưu tiếp theo sẽ thay bản nháp trước.",
            false
    ),

    // 04 · Feed, Captions & Gold Suite (10)
    GOLD_SUITE(
            "lk_kx_gold_suite",
            Section.FEED_GOLD,
            "Local Gold & Upsell Blocker",
            "Mở khóa Gold cục bộ & ẩn mời nâng cấp",
            "Enables local Gold UI perks and celebrity star badge while hiding subscription upsell prompts.",
            "Bật tiện ích giao diện Gold cục bộ cùng huy hiệu sao và ẩn biểu ngữ mời mua gói.",
            true
    ),
    AD_SHIELD(
            "lk_kx_ad_shield",
            Section.FEED_GOLD,
            "Limit Nimbus ads",
            "Hạn chế quảng cáo Nimbus",
            "Prevent the Nimbus advertising service from starting.",
            "Ngăn dịch vụ quảng cáo Nimbus khởi động.",
            false
    ),
    CAPTIONS_OVERLAYS(
            "lk_kx_captions_overlays",
            Section.FEED_GOLD,
            "Music captions",
            "Chú thích nhạc",
            "Show the music option in the native caption editor.",
            "Hiện tùy chọn nhạc trong trình soạn chú thích của Locket.",
            true
    ),
    PHOTO_FIT(
            "lk_kx_photo_fit",
            Section.CAMERA_CAPTURE,
            "Full photo fit",
            "Giữ trọn ảnh thư viện",
            "Place a gallery photo on a blurred square instead of cropping it.",
            "Đặt ảnh từ thư viện lên nền vuông làm mờ thay vì cắt ảnh.",
            true
    ),
    LONG_CAPTIONS(
            "lk_kx_long_captions",
            Section.FEED_GOLD,
            "Extended captions",
            "Chú thích mở rộng",
            "Raise the caption limit to 1000 characters and 100 lines. The server may still reject it.",
            "Tăng giới hạn chú thích lên 1000 ký tự và 100 dòng. Máy chủ vẫn có thể từ chối.",
            true
    ),
    CAPTION_PACKS(
            "lk_kx_caption_packs",
            Section.FEED_GOLD,
            "Caption templates",
            "Mẫu chú thích",
            "Choose a preset caption to copy to the clipboard.",
            "Chọn một mẫu chú thích để sao chép vào bộ nhớ tạm.",
            true
    ),
    CAPTION_PHRASES(
            "lk_kx_caption_phrases",
            Section.FEED_GOLD,
            "Offline Caption Phrases",
            "Dịch cụm từ chú thích ngoại tuyến",
            "Translate common captions between English and Vietnamese.",
            "Dịch chú thích thông dụng giữa tiếng Anh và tiếng Việt.",
            true
    ),
    TIMESTAMPS_COPY(
            "lk_kx_timestamps_copy",
            Section.FEED_GOLD,
            "Copy the current time",
            "Sao chép giờ hiện tại",
            "Add the current time with seconds to the caption menu.",
            "Thêm giờ hiện tại kèm số giây vào trình đơn chú thích.",
            true
    ),
    QUICK_REACTIONS(
            "lk_kx_quick_reactions",
            Section.FEED_GOLD,
            "Quick reactions",
            "Biểu cảm nhanh",
            "Edit the default emoji list in the reaction menu. Reopen Locket to reload.",
            "Sửa danh sách emoji mặc định trong mục Biểu cảm. Mở lại Locket để tải lại.",
            false
    ),
    CLEAN_SAVE(
            "lk_kx_clean_save",
            Section.FEED_GOLD,
            "Request an account archive",
            "Yêu cầu bản lưu tài khoản",
            "Show the export option in Locket settings. Locket controls delivery and contents.",
            "Hiện mục yêu cầu xuất dữ liệu trong cài đặt Locket. Locket quyết định nội dung và thời điểm gửi.",
            true
    ),
    GALLERY_VIDEO(
            "lk_kx_gallery_video",
            Section.FEED_GOLD,
            "Library video and Motion Photo",
            "Tải video, Motion Photo từ thư viện",
            "Pick a video or Motion Photo from the library and send it as a Locket video of up to 10 seconds.",
            "Chọn video hoặc Motion Photo trong thư viện và gửi thành video Locket tối đa 10 giây.",
            true
    ),
    AUTO_SAVE(
            "lk_kx_auto_save",
            Section.FEED_GOLD,
            "Auto-save new moments",
            "Tự lưu khoảnh khắc mới",
            "Save new photos and videos from friends to the gallery, once each, while Locket loads them.",
            "Lưu ảnh và video mới của bạn bè vào thư viện, mỗi cái một lần, khi Locket tải chúng.",
            false
    ),
    MONTHLY_ZIP(
            "lk_kx_monthly_zip",
            Section.FEED_GOLD,
            "Monthly Media ZIP",
            "ZIP ảnh và video theo tháng",
            "Archive local photos and videos by month.",
            "Lưu ảnh và video trên máy vào ZIP theo tháng.",
            true
    ),
    RECALL_VAULT(
            "lk_kx_recall_vault",
            Section.FEED_GOLD,
            "Moment Recall & Deleted Vault",
            "Kho chống thu hồi khoảnh khắc",
            "Archives deleted lockets and unsent chat messages locally so nothing vanishes unexpectedly.",
            "Lưu trữ cục bộ các khoảnh khắc đã xóa và tin nhắn bị thu hồi.",
            true
    ),
    CATCHUP_REWIND(
            "lk_kx_catchup_rewind",
            Section.FEED_GOLD,
            "Catch Up in history",
            "Xem nhanh lịch sử",
            "Use the native Catch Up viewer when available.",
            "Dùng chế độ xem nhanh của Locket khi có sẵn.",
            true
    ),

    // 05 · Privacy & Security Shields (8)
    TELEMETRY_SHIELD(
            "lk_kx_telemetry_shield",
            Section.PRIVACY_SECURITY,
            "Limit analytics",
            "Hạn chế phân tích dữ liệu",
            "Block selected analytics services at startup.",
            "Chặn một số dịch vụ phân tích khi khởi động.",
            true
    ),
    TLS_INTEGRITY(
            "lk_kx_tls_integrity",
            Section.PRIVACY_SECURITY,
            "TLS Pinning & Integrity Guard",
            "Bỏ qua TLS Pinning & Play Integrity",
            "Optionally bypasses OkHttp CertificatePinner and Play Integrity checks for local diagnostics.",
            "Tùy chọn bỏ qua CertificatePinner của OkHttp và kiểm tra Play Integrity khi phân tích.",
            true
    ),
    GHOST_MODE(
            "lk_kx_ghost_mode",
            Section.PRIVACY_SECURITY,
            "Stealth Moment & Chat Ghost",
            "Chế độ ẩn thân khoảnh khắc & tin nhắn",
            "Stops moment view reports and chat read receipts.",
            "Không gửi lượt xem khoảnh khắc và trạng thái đã đọc tin nhắn.",
            false
    ),
    APP_LOCK(
            "lk_kx_app_lock",
            Section.PRIVACY_SECURITY,
            "Local PIN prompt",
            "Yêu cầu mã PIN cục bộ",
            "Ask for the configured PIN when returning to Locket.",
            "Hỏi mã PIN đã đặt khi quay lại Locket.",
            false
    ),
    RECENTS_PUSH(
            "lk_kx_recents_push",
            Section.PRIVACY_SECURITY,
            "Screen and notification privacy",
            "Riêng tư màn hình và thông báo",
            "Restrict screenshots and mark public notifications as private.",
            "Hạn chế chụp màn hình và chuyển thông báo công khai sang riêng tư.",
            false
    ),
    CONTACT_MASK(
            "lk_kx_contact_mask",
            Section.PRIVACY_SECURITY,
            "Profile Contact Mask",
            "Che liên hệ trên hồ sơ",
            "Hide phone and email on the profile screen.",
            "Che số điện thoại và email trên màn hình hồ sơ.",
            false
    ),
    EXIF_SCRUBBER(
            "lk_kx_exif_scrubber",
            Section.PRIVACY_SECURITY,
            "Remove JPEG metadata",
            "Xóa siêu dữ liệu JPEG",
            "Remove EXIF data and comments when encoding JPEG images.",
            "Xóa dữ liệu EXIF và chú thích khi mã hóa ảnh JPEG.",
            true
    ),
    CHAT_PEEK(
            "lk_kx_chat_peek",
            Section.PRIVACY_SECURITY,
            "Chat peek",
            "Xem trộm tin nhắn",
            "Hold a message to preview it and suppress chat read receipts.",
            "Giữ tin nhắn để xem trước và chặn báo đã đọc trong chat.",
            false
    ),
    FRIEND_DND(
            "lk_kx_friend_dnd",
            Section.PRIVACY_SECURITY,
            "Quiet hours",
            "Giờ yên lặng",
            "Suppress notifications during the hours set in advanced settings.",
            "Chặn thông báo trong khoảng giờ đã đặt ở phần tinh chỉnh.",
            false
    ),

    // 06 · Appearance & Performance (5)
    AMOLED_THEME(
            "lk_kx_amoled_theme",
            Section.APPEARANCE_PERF,
            "Black system bars",
            "Thanh hệ thống màu đen",
            "Request black status and navigation bars where Android allows it.",
            "Đặt thanh trạng thái và điều hướng thành màu đen nếu Android hỗ trợ.",
            true
    ),
    CUSTOM_FONT(
            "lk_kx_custom_font",
            Section.APPEARANCE_PERF,
            "Text size",
            "Cỡ chữ",
            "Apply the text scale selected in advanced settings.",
            "Áp dụng tỷ lệ cỡ chữ đã chọn trong phần tinh chỉnh.",
            true
    ),
    REFRESH_AWAKE(
            "lk_kx_refresh_awake",
            Section.APPEARANCE_PERF,
            "Refresh rate and screen awake",
            "Tần số quét và giữ sáng",
            "Request the selected refresh rate, keep the screen on and mute touch feedback.",
            "Yêu cầu tần số quét đã chọn, giữ sáng màn hình và tắt rung phản hồi.",
            true
    ),
    AUTOPLAY_STORAGE(
            "lk_kx_autoplay_storage",
            Section.APPEARANCE_PERF,
            "Wi-Fi Autoplay & Storage Guard",
            "Chỉ tải HD trên Wi-Fi & dọn cache",
            "Defers heavy HD uploads/autoplay to Wi-Fi and trims Coil 3 disk cache automatically.",
            "Chỉ tự phát video/tải HD trên Wi-Fi và tự động dọn bộ nhớ đệm Coil 3.",
            false
    ),
    CUSTOM_LABEL(
            "lk_kx_custom_label",
            Section.APPEARANCE_PERF,
            "Custom Launcher Label",
            "Đổi tên hiển thị ứng dụng",
            "Replaces Locket's launcher label at patch time.",
            "Đổi tên hiển thị của Locket trên màn hình chính khi vá APK.",
            false
    ),

    // 07 · Home Widget & Packaging (4)
    WIDGET_BATTERY(
            "lk_kx_widget_battery",
            Section.WIDGET_PACKAGING,
            "Widget Refresh & Battery Guard",
            "Giãn cập nhật tiện ích",
            "Limit repeated widget updates in battery saver mode.",
            "Giãn cách cập nhật từng tiện ích khi máy bật tiết kiệm pin.",
            false
    ),
    WIDGET_IMAGE_STYLE(
            "lk_kx_widget_image_style",
            Section.WIDGET_PACKAGING,
            "Widget Image Styling",
            "Kiểu ảnh tiện ích",
            "Round the widget photo corners and reduce brightness at night on the next update.",
            "Bo góc và giảm sáng ảnh tiện ích vào ban đêm ở lần cập nhật tiếp theo.",
            true
    ),
    WIDGET_PRIVACY(
            "lk_kx_widget_privacy",
            Section.WIDGET_PACKAGING,
            "Hide widget photos",
            "Ẩn ảnh trên tiện ích",
            "Hide photos and captions on the next widget update.",
            "Từ lần cập nhật tiếp theo, tiện ích chỉ hiện chữ Locket. Tắt rồi làm mới để xem lại ảnh.",
            false
    ),
    QUICK_TILE(
            "lk_kx_quick_tile",
            Section.WIDGET_PACKAGING,
            "Quick Tile & Shortcut Launcher",
            "Ô cài đặt nhanh & phím tắt chụp",
            "Registers Quick Settings tiles and dynamic launcher shortcuts for 1-tap camera or Hub access.",
            "Thêm ô cài đặt nhanh trên thanh trạng thái và phím tắt mở nhanh camera hoặc Hub.",
            true
    ),
    PLAY_SHIELD(
            "lk_kx_play_shield",
            Section.WIDGET_PACKAGING,
            "Play Store Update Shield",
            "Chống Play Store tự cập nhật",
            "Prevents Google Play from overwriting your patched Locket installation.",
            "Ngăn Google Play tự động cập nhật ghi đè bản Locket đã vá.",
            false
    ),
    FLAG_CAM_QUALITY(
            "lk_kx_flag_cam_quality",
            Section.FEED_GOLD,
            "Camera quality setting",
            "Tùy chọn chất lượng ảnh",
            "Expose the native camera quality setting in Locket.",
            "Hiện tùy chọn chất lượng camera gốc trong Locket.",
            true
    ),
    FLAG_SELFIE_SETTING(
            "lk_kx_flag_selfie_setting",
            Section.CAMERA_CAPTURE,
            "Selfie camera setting",
            "Tùy chọn camera trước",
            "Expose the native selfie camera configuration toggle.",
            "Hiện tùy chọn cấu hình camera trước gốc.",
            true
    ),
    FLAG_HAPTICS(
            "lk_kx_flag_haptics",
            Section.APPEARANCE_PERF,
            "Haptic feedback flag",
            "Cờ phản hồi rung",
            "Control the RemoteConfig haptic feedback flag independently.",
            "Điều khiển riêng cờ phản hồi rung từ RemoteConfig.",
            true
    ),
    FLAG_FRIEND_CARD(
            "lk_kx_flag_friend_card",
            Section.FEED_GOLD,
            "Hide History friend cards",
            "Ẩn thẻ bạn bè trong Lịch sử",
            "Hide promotional friend suggestion cards inside History.",
            "Ẩn thẻ gợi ý kết bạn trong trang Lịch sử.",
            true
    ),
    FLAG_QR_TIPS(
            "lk_kx_flag_qr_tips",
            Section.PRIVACY_SECURITY,
            "QR discovery tooltips",
            "Gợi ý quét mã QR",
            "Control QR code discovery tooltips in the profile view.",
            "Điều khiển gợi ý khám phá mã QR trong hồ sơ.",
            true
    ),
    FLAG_WIDGET_FRAME(
            "lk_kx_flag_widget_frame",
            Section.WIDGET_PACKAGING,
            "Seasonal widget frame",
            "Khung tiện ích theo mùa",
            "Unlock seasonal widget frame events.",
            "Mở khóa khung tiện ích sự kiện theo mùa.",
            true
    ),
    FLAG_HORSE_ICON(
            "lk_kx_flag_horse_icon",
            Section.APPEARANCE_PERF,
            "Year of the Horse icon",
            "Biểu tượng năm Ngọ",
            "Unlock the Year of the Horse app icon option.",
            "Mở khóa tùy chọn biểu tượng năm Ngọ.",
            true
    ),
    FLAG_PRIVACY_CHOICES(
            "lk_kx_flag_privacy_choices",
            Section.PRIVACY_SECURITY,
            "Show Privacy Choices",
            "Hiện mục lựa chọn riêng tư",
            "Show the Privacy Choices menu inside native settings.",
            "Hiện mục Lựa chọn quyền riêng tư trong cài đặt gốc.",
            true
    ),
    FLAG_USERNAME_SUGGESTIONS(
            "lk_kx_flag_username_suggestions",
            Section.FEED_GOLD,
            "Username suggestions",
            "Gợi ý tên người dùng",
            "Enable username suggestions when claiming or searching handles.",
            "Bật gợi ý tên người dùng khi tìm hoặc đặt ID.",
            true
    ),
    FLAG_USERNAME_TIP(
            "lk_kx_flag_username_tip",
            Section.FEED_GOLD,
            "Username tip banner",
            "Biểu ngữ mẹo đặt ID",
            "Control the username tip banner in profile setup.",
            "Điều khiển biểu ngữ mẹo đặt tên người dùng.",
            true
    ),
    FLAG_HISTORY_ADS(
            "lk_kx_flag_history_ads",
            Section.FEED_GOLD,
            "Hide History ads",
            "Ẩn quảng cáo Lịch sử",
            "Disable advertisement cards in the History feed.",
            "Tắt các thẻ quảng cáo trong luồng Lịch sử.",
            true
    ),
    FLAG_HIDE_GOLD_BTN(
            "lk_kx_flag_hide_gold_btn",
            Section.FEED_GOLD,
            "Hide Gold subscribe button",
            "Ẩn nút đăng ký Gold",
            "Hide the Gold subscription upsell button on the home screen.",
            "Ẩn nút mời đăng ký gói Gold trên màn hình chính.",
            true
    ),
    FLAG_POPUPS_OFF(
            "lk_kx_flag_popups_off",
            Section.PRIVACY_SECURITY,
            "Block promotional popups",
            "Chặn popup quảng bá",
            "Suppress promotional and referral popups on startup.",
            "Chặn các popup quảng bá và giới thiệu khi mở app.",
            true
    ),
    FLAG_REVIEW_OFF(
            "lk_kx_flag_review_off",
            Section.PRIVACY_SECURITY,
            "Block store review prompts",
            "Chặn nhắc đánh giá cửa hàng",
            "Disable Play Store rating prompts after sending moments.",
            "Tắt lời nhắc đánh giá Play Store sau khi gửi ảnh.",
            true
    ),
    FLAG_FRESH_CACHE(
            "lk_kx_flag_fresh_cache",
            Section.APPEARANCE_PERF,
            "Fresher friend cache",
            "Làm mới bộ nhớ đệm bạn bè",
            "Keep friend list cache fresh with a 1-hour threshold.",
            "Giữ bộ nhớ đệm danh sách bạn bè tươi mới trong 1 giờ.",
            true
    ),
    FLAG_HISTORY_SIZE(
            "lk_kx_flag_history_size",
            Section.FEED_GOLD,
            "Larger History pages",
            "Tăng kích thước trang Lịch sử",
            "Increase History v4 page fetch size to 36 items.",
            "Tăng số lượng tải mỗi trang Lịch sử lên 36 mục.",
            true
    ),
    FLAG_THUMBNAIL_QUALITY(
            "lk_kx_flag_thumbnail_quality",
            Section.CAMERA_CAPTURE,
            "95% JPEG thumbnails",
            "Ảnh thu nhỏ JPEG 95%",
            "Force upload thumbnail quality to at least 95%.",
            "Ép chất lượng ảnh thu nhỏ tải lên tối thiểu 95%.",
            true
    ),
    FLAG_GROUPS_HEARTBEAT(
            "lk_kx_flag_groups_heartbeat",
            Section.APPEARANCE_PERF,
            "Groups heartbeat data saver",
            "Giãn nhịp kết nối nhóm",
            "Slow group websocket heartbeat checks to 5 minutes to save data.",
            "Giãn kiểm tra kết nối nhóm lên 5 phút để tiết kiệm mạng.",
            true
    ),
    FLAG_QR_SCANNER(
            "lk_kx_flag_qr_scanner",
            Section.CORE_HUB,
            "Profile QR & scanner",
            "Mã QR & trình quét hồ sơ",
            "Enable profile QR code display and native QR scanning.",
            "Bật mã QR hồ sơ và trình quét mã QR gốc.",
            true
    ),
    FLAG_ALL_SHARE(
            "lk_kx_flag_all_share",
            Section.FEED_GOLD,
            "All History share targets",
            "Đủ đích chia sẻ Lịch sử",
            "Unlock every share sheet destination from History.",
            "Mở khóa đầy đủ các ứng dụng đích khi chia sẻ từ Lịch sử.",
            true
    ),
    FLAG_SCREEN_BRIGHT(
            "lk_kx_flag_screen_bright",
            Section.CAMERA_CAPTURE,
            "Full screen brightness",
            "Sáng màn hình tối đa",
            "Boost display brightness while Locket is active.",
            "Tăng độ sáng màn hình tối đa khi đang mở Locket.",
            false
    ),
    FLAG_KEEP_SENT(
            "lk_kx_flag_keep_sent",
            Section.CAMERA_CAPTURE,
            "Save sent photos locally",
            "Tự lưu ảnh đã gửi",
            "Save outgoing photos to Pictures/Locket automatically.",
            "Tự động lưu ảnh vừa gửi vào thư mục Pictures/Locket.",
            false
    ),
    FLAG_HIDE_BIRTHDAY(
            "lk_kx_flag_hide_birthday",
            Section.PRIVACY_SECURITY,
            "Hide birthday prompt",
            "Ẩn nhắc nhở sinh nhật",
            "Suppress the birthday feature popup prompt.",
            "Ẩn popup nhắc nhở tính năng sinh nhật.",
            true
    ),
    FLAG_HIDE_CAPTION_TIPS(
            "lk_kx_flag_hide_caption_tips",
            Section.FEED_GOLD,
            "Hide caption tips",
            "Ẩn mẹo chú thích",
            "Hide caption interaction tooltips in the editor.",
            "Ẩn các mẹo hướng dẫn tương tác chú thích.",
            true
    ),
    GOLD_BADGE(
            "lk_kx_gold_badge",
            Section.FEED_GOLD,
            "Show Locket Gold badge",
            "Hiện huy hiệu Locket Gold",
            "Force the local Locket Gold star badge state to active.",
            "Bật trạng thái huy hiệu ngôi sao Locket Gold cục bộ.",
            true
    ),
    GOLD_ENTITLEMENTS(
            "lk_kx_gold_entitlements",
            Section.FEED_GOLD,
            "Unlock Gold entitlements",
            "Mở khóa quyền lợi Gold",
            "Return true for local Gold entitlement checks.",
            "Trả về hợp lệ cho các kiểm tra quyền lợi Gold cục bộ.",
            true
    ),
    GOLD_UPSELL_BLOCK(
            "lk_kx_gold_upsell_block",
            Section.FEED_GOLD,
            "Block Gold upsell banners",
            "Chặn biểu ngữ mời nâng cấp",
            "Clear the remote upsell feature map.",
            "Xóa danh sách biểu ngữ mời nâng cấp Gold từ xa.",
            true
    ),
    GOLD_PAYWALL_BLOCK(
            "lk_kx_gold_paywall_block",
            Section.FEED_GOLD,
            "Block Paywall v2",
            "Chặn màn hình Paywall v2",
            "Disable the subscription paywall v2 prompt.",
            "Tắt màn hình chào mời đăng ký Paywall v2.",
            true
    ),
    GOLD_OVERLAY_ITEMS(
            "lk_kx_gold_overlay_items",
            Section.FEED_GOLD,
            "Unlock caption overlays",
            "Mở khóa nhãn phủ chú thích",
            "Unlock gated caption overlay items locally.",
            "Mở khóa toàn bộ nhãn phủ chú thích cục bộ.",
            true
    ),
    GOLD_ROLLCALL(
            "lk_kx_gold_rollcall",
            Section.FEED_GOLD,
            "Unlock Rollcall & Groups",
            "Mở khóa Rollcall & Nhóm",
            "Enable Rollcall and Groups features via RemoteConfig.",
            "Bật tính năng Rollcall và Nhóm qua RemoteConfig.",
            true
    ),
    GOLD_LONGER_VIDEO(
            "lk_kx_gold_longer_video",
            Section.CAMERA_CAPTURE,
            "Longer video recording",
            "Quay video dài hơn",
            "Extend camera video recording duration limits.",
            "Mở rộng giới hạn thời lượng quay video của camera.",
            true
    ),
    GOLD_FRIEND_LIMIT(
            "lk_kx_gold_friend_limit",
            Section.FEED_GOLD,
            "Raise friend limit",
            "Nâng giới hạn bạn bè",
            "Disable invite-link friend cap checks.",
            "Tắt giới hạn số bạn bè qua liên kết mời.",
            true
    ),
    GOLD_DAILY_REMINDERS(
            "lk_kx_gold_daily_reminders",
            Section.PRIVACY_SECURITY,
            "Disable daily reminders",
            "Tắt nhắc nhở hằng ngày",
            "Skip daily reminder check-in prompts.",
            "Bỏ qua thông báo nhắc điểm danh hằng ngày.",
            true
    ),
    AD_EARLY_HISTORY(
            "lk_kx_ad_early_history",
            Section.FEED_GOLD,
            "Block early History ads",
            "Chặn tải sớm quảng cáo Lịch sử",
            "Prevent early rendering of History feed ads.",
            "Ngăn hiển thị sớm quảng cáo trong Lịch sử.",
            true
    ),
    AD_REPORTING_BLOCK(
            "lk_kx_ad_reporting_block",
            Section.PRIVACY_SECURITY,
            "Disable ad reporting",
            "Tắt báo cáo quảng cáo",
            "Disable ad impression reporting endpoints.",
            "Tắt gửi báo cáo lượt hiển thị quảng cáo.",
            true
    ),
    AD_REFERRAL_POPUP(
            "lk_kx_ad_referral_popup",
            Section.PRIVACY_SECURITY,
            "Block referral popups",
            "Chặn popup giới thiệu bạn",
            "Hide rewarded referral popup dialogs.",
            "Ẩn hộp thoại mời giới thiệu nhận thưởng.",
            true
    ),
    DISPLAY_120HZ(
            "lk_kx_display_120hz",
            Section.APPEARANCE_PERF,
            "Force 120Hz refresh rate",
            "Ép tần số quét 120Hz",
            "Prefer the highest display refresh rate mode.",
            "Ưu tiên chế độ tần số quét màn hình cao nhất.",
            true
    ),
    DISPLAY_KEEP_AWAKE(
            "lk_kx_display_keep_awake",
            Section.APPEARANCE_PERF,
            "Keep screen awake",
            "Giữ màn hình luôn sáng",
            "Keep the screen awake while viewing Locket.",
            "Giữ màn hình không tắt khi đang xem Locket.",
            true
    ),
    DISPLAY_MUTE_HAPTICS(
            "lk_kx_display_mute_haptics",
            Section.APPEARANCE_PERF,
            "Mute touch haptics",
            "Tắt rung chạm giao diện",
            "Silence UI haptic feedback across Locket.",
            "Tắt phản hồi rung khi chạm trên toàn bộ ứng dụng.",
            false
    ),
    PRIVACY_SCREENSHOT(
            "lk_kx_privacy_screenshot",
            Section.PRIVACY_SECURITY,
            "Block screenshots & recents",
            "Chặn chụp màn hình & đa nhiệm",
            "Apply FLAG_SECURE to hide previews and block screenshots.",
            "Bật FLAG_SECURE để ẩn xem trước và chặn chụp màn hình.",
            false
    ),
    PRIVACY_NOTIF_SHIELD(
            "lk_kx_privacy_notif_shield",
            Section.PRIVACY_SECURITY,
            "Hide notification content",
            "Ẩn nội dung thông báo",
            "Redact lockscreen notification details to private visibility.",
            "Ẩn chi tiết thông báo ngoài màn hình khóa.",
            false
    ),
    GHOST_MOMENT_VIEWS(
            "lk_kx_ghost_moment_views",
            Section.PRIVACY_SECURITY,
            "Ghost mode for moments",
            "Ẩn lượt xem khoảnh khắc",
            "Prevent automatic moment view receipts from being sent.",
            "Chặn tự động gửi báo cáo đã xem khoảnh khắc.",
            false
    ),
    GHOST_CHAT_RECEIPTS(
            "lk_kx_ghost_chat_receipts",
            Section.PRIVACY_SECURITY,
            "Ghost mode for chat",
            "Ẩn đã xem trong tin nhắn",
            "Strip read receipt flags from outgoing chat requests.",
            "Gỡ cờ báo đã đọc khỏi các yêu cầu trò chuyện gửi đi.",
            false
    ),
    CAM_GRID_OVERLAY(
            "lk_kx_cam_grid_overlay",
            Section.CAMERA_CAPTURE,
            "Camera grid overlay",
            "Lưới căn khung camera",
            "Display a rule-of-thirds grid on the viewfinder.",
            "Hiện lưới chia khung 3x3 trên kính ngắm.",
            false
    ),
    CAM_LEVEL_LINE(
            "lk_kx_cam_level_line",
            Section.CAMERA_CAPTURE,
            "Camera level line",
            "Thước cân bằng camera",
            "Display a live horizon level indicator on the viewfinder.",
            "Hiện đường cân bằng chân trời trên kính ngắm.",
            true
    ),
    TELEMETRY_APPSFLYER(
            "lk_kx_telemetry_appsflyer",
            Section.PRIVACY_SECURITY,
            "Block AppsFlyer tracking",
            "Chặn theo dõi AppsFlyer",
            "Prevent AppsFlyer attribution SDK from starting.",
            "Ngăn SDK theo dõi AppsFlyer khởi chạy.",
            true
    ),
    TELEMETRY_SENTRY(
            "lk_kx_telemetry_sentry",
            Section.PRIVACY_SECURITY,
            "Block Sentry telemetry",
            "Chặn báo cáo Sentry",
            "Prevent Sentry crash telemetry initialization.",
            "Ngăn khởi tạo thu thập dữ liệu Sentry.",
            true
    ),
    TLS_SSL_PINNING(
            "lk_kx_tls_ssl_pinning",
            Section.PRIVACY_SECURITY,
            "Bypass SSL pinning",
            "Bỏ qua SSL Pinning",
            "Bypass OkHttp CertificatePinner verification checks.",
            "Bỏ qua kiểm tra ghim chứng chỉ OkHttp.",
            true
    ),
    TLS_RECAPTCHA_BYPASS(
            "lk_kx_tls_recaptcha_bypass",
            Section.PRIVACY_SECURITY,
            "Bypass reCAPTCHA gates",
            "Bỏ qua xác thực reCAPTCHA",
            "Disable reCAPTCHA enforcement across auth and social actions.",
            "Tắt yêu cầu reCAPTCHA khi đăng nhập và kết bạn.",
            true
    ),
    AMOLED_STATUS_BAR(
            "lk_kx_amoled_status_bar",
            Section.APPEARANCE_PERF,
            "Pure black status bar",
            "Thanh trạng thái đen tuyền",
            "Force pure black status bar on OLED screens.",
            "Đổi thanh trạng thái sang đen tuyền cho màn OLED.",
            true
    ),
    AMOLED_NAV_BAR(
            "lk_kx_amoled_nav_bar",
            Section.APPEARANCE_PERF,
            "Pure black navigation bar",
            "Thanh điều hướng đen tuyền",
            "Force pure black navigation bar on OLED screens.",
            "Đổi thanh điều hướng sang đen tuyền cho màn OLED.",
            true
    ),
    TIMER_VOLUME_UP(
            "lk_kx_timer_volume_up",
            Section.CAMERA_CAPTURE,
            "Volume Up 3s timer",
            "Hẹn giờ 3s nút Tăng âm",
            "Trigger a 3-second shutter countdown with Volume Up.",
            "Bắt đầu đếm ngược 3 giây bằng nút Tăng âm lượng.",
            false
    ),
    TIMER_VOLUME_DOWN(
            "lk_kx_timer_volume_down",
            Section.CAMERA_CAPTURE,
            "Volume Down 3s timer",
            "Hẹn giờ 3s nút Giảm âm",
            "Trigger a 3-second shutter countdown with Volume Down.",
            "Bắt đầu đếm ngược 3 giây bằng nút Giảm âm lượng.",
            false
    ),
    POCKET_TOUCH_LOCK(
            "lk_kx_pocket_touch_lock",
            Section.CAMERA_CAPTURE,
            "Pocket touch lock",
            "Khóa cảm ứng bỏ túi",
            "Block accidental viewfinder touches when pocket lock is active.",
            "Chặn chạm nhầm trên kính ngắm khi khóa bỏ túi bật.",
            false
    ),
    CAM_ROTATE_LOCK(
            "lk_kx_cam_rotate_lock",
            Section.CAMERA_CAPTURE,
            "Landscape camera rotation",
            "Xoay ngang camera",
            "Allow camera orientation rotation for landscape capture.",
            "Cho phép xoay ngang giao diện chụp ảnh.",
            false
    ),
    WIDGET_REFRESH_GUARD(
            "lk_kx_widget_refresh_guard",
            Section.WIDGET_PACKAGING,
            "Widget refresh interval guard",
            "Giới hạn tần suất làm mới Widget",
            "Throttle frequent home-screen widget refresh calls.",
            "Giới hạn tần suất cập nhật widget ngoài màn hình chính.",
            false
    ),
    WIDGET_BATTERY_GUARD(
            "lk_kx_widget_battery_guard",
            Section.WIDGET_PACKAGING,
            "Widget low-battery guard",
            "Bảo vệ pin cho Widget",
            "Pause widget updates automatically when battery saver is active.",
            "Tạm dừng cập nhật widget khi bật tiết kiệm pin.",
            false
    ),
    WIDGET_CORNER_STYLE(
            "lk_kx_widget_corner_style",
            Section.WIDGET_PACKAGING,
            "Custom widget corner radius",
            "Bo góc ảnh Widget",
            "Apply custom rounded corners to home-screen widget photos.",
            "Tùy chỉnh độ bo góc cho ảnh trên widget.",
            false
    ),
    WIDGET_NIGHT_DIM(
            "lk_kx_widget_night_dim",
            Section.WIDGET_PACKAGING,
            "Widget night dimmer",
            "Giảm sáng Widget ban đêm",
            "Dim widget photos automatically during night hours.",
            "Tự động giảm độ sáng ảnh widget vào ban đêm.",
            false
    ),
    SYS_QUICK_TILE(
            "lk_kx_sys_quick_tile",
            Section.WIDGET_PACKAGING,
            "Quick Settings tile",
            "Ô Cài đặt nhanh",
            "Provide a Quick Settings tile to jump straight to Locket X0R.",
            "Thêm ô Cài đặt nhanh để mở thẳng Locket X0R.",
            true
    ),
    SYS_LAUNCHER_SHORTCUT(
            "lk_kx_sys_launcher_shortcut",
            Section.WIDGET_PACKAGING,
            "Launcher X0R shortcut",
            "Lối tắt X0R màn hình chính",
            "Expose a launcher shortcut for opening Aurora Hub.",
            "Thêm lối tắt mở nhanh Aurora Hub trên màn hình chính.",
            true
    ),
    FLAG_DISCOVERY_POPUP(
            "lk_kx_flag_discovery_popup",
            Section.PRIVACY_SECURITY,
            "Block discovery popups",
            "Chặn popup khám phá",
            "Suppress feature discovery popup prompts.",
            "Tắt các hộp thoại giới thiệu tính năng mới.",
            true
    ),
    FLAG_HISTORY_WINDOW(
            "lk_kx_flag_history_window",
            Section.FEED_GOLD,
            "History 750-item cache",
            "Đệm 750 mục Lịch sử",
            "Raise the History manager maximum cache window to 750 items.",
            "Nâng cửa sổ bộ nhớ đệm Lịch sử lên 750 mục.",
            true
    ),
    FLAG_PROFILE_CACHE(
            "lk_kx_flag_profile_cache",
            Section.APPEARANCE_PERF,
            "6-hour profile cache",
            "Đệm hồ sơ 6 giờ",
            "Keep profile cache valid up to 6 hours before refetching.",
            "Giữ bộ nhớ đệm hồ sơ tối đa 6 giờ trước khi tải lại.",
            true
    );

    public enum Section {
        CORE_HUB("Core & Hub", "Lõi & Trung tâm"),
        CAMERA_CAPTURE("Camera & Capture", "Camera & Chụp ảnh"),
        CREATIVE_LAB("Creative & Film Lab", "Sáng tạo & Phim"),
        FEED_GOLD("Feed & Gold", "Bảng tin & Gold"),
        PRIVACY_SECURITY("Privacy & Security", "Riêng tư & Bảo mật"),
        APPEARANCE_PERF("Appearance & Speed", "Giao diện & Tốc độ"),
        WIDGET_PACKAGING("Widget & System", "Widget & Hệ thống");

        public final String titleEn;
        public final String titleVi;

        Section(String titleEn, String titleVi) {
            this.titleEn = titleEn;
            this.titleVi = titleVi;
        }

        public String getLocalizedTitle() {
            return AuroraI18n.localize(titleEn, titleVi);
        }
    }

    public final String id;
    public final Section section;
    public final String titleEn;
    public final String titleVi;
    public final String descEn;
    public final String descVi;
    public final boolean defaultEnabled;

    private static final Map<String, LocketPatchFeature> BY_ID;

    static {
        Map<String, LocketPatchFeature> map = new HashMap<>();
        for (LocketPatchFeature f : values()) {
            map.put(f.id, f);
        }
        BY_ID = Collections.unmodifiableMap(map);
    }

    LocketPatchFeature(
            String id,
            Section section,
            String titleEn,
            String titleVi,
            String descEn,
            String descVi,
            boolean defaultEnabled
    ) {
        this.id = id;
        this.section = section;
        this.titleEn = titleEn;
        this.titleVi = titleVi;
        this.descEn = descEn;
        this.descVi = descVi;
        this.defaultEnabled = defaultEnabled;
    }

    public static LocketPatchFeature fromId(String id) {
        return id == null ? null : BY_ID.get(id);
    }

    public String getTitle() {
        return AuroraI18n.localize(titleEn, titleVi);
    }

    public String getDescription() {
        return AuroraI18n.localize(descEn, descVi);
    }

    public String getWhenOnDescription() { return getDescription(); }

    public String getWhenOffDescription() {
        switch (this) {
            case DEFAULT_BACK_CAMERA: return AuroraI18n.localize("Use the original camera direction.", "Dùng hướng camera gốc.");
            case TIME_OFFSET: return AuroraI18n.localize("Use the original capture time.", "Dùng giờ chụp gốc.");
            case WEATHER_LOCATION: return AuroraI18n.localize("Use the original weather location.", "Dùng vị trí thời tiết gốc.");
            case UPLOAD_NOTICE: return AuroraI18n.localize("Keep the original upload alerts.", "Giữ thông báo tải lên gốc.");
            case BATTERY_CAPTION: return AuroraI18n.localize("Leave the battery level out of captions.", "Không thêm mức pin vào chú thích.");
            case CHAT_PEEK: return AuroraI18n.localize("Keep the original chat gestures and receipt settings.", "Giữ cử chỉ và thiết lập báo đã đọc gốc.");
            case KEEP_FLASH: return AuroraI18n.localize("Let the camera control the torch.", "Để camera điều khiển đèn.");
            case VIEWFINDER_TOOLS: return AuroraI18n.localize("Hide the camera tools button.", "Ẩn nút công cụ trên kính ngắm.");
            case SKIP_CROP: return AuroraI18n.localize("Encode every imported video.", "Mã hóa lại mọi video nhập vào.");
            case MOTION_STILL: return AuroraI18n.localize("Import the motion clip when available.", "Lấy đoạn video chuyển động nếu có.");
            case FEED_LIKE: return AuroraI18n.localize("Keep the original photo gestures.", "Giữ cử chỉ xem ảnh gốc.");
            case HISTORY_LIBRARY: return AuroraI18n.localize("Hide History search and retain bookmarks.", "Ẩn tìm kiếm và giữ lại dấu trang.");
            case WIDGET_LIKE: return AuroraI18n.localize("Open the widget with one tap.", "Mở widget bằng một lần chạm.");
            case WIDGET_FRIENDS: return AuroraI18n.localize("Show all eligible widget updates.", "Hiện mọi cập nhật widget hợp lệ.");
            default: return AuroraI18n.localize("Use the original app behavior.", "Dùng hành vi gốc của ứng dụng.");
        }
    }

    public boolean matchesQuery(String query) {
        if (query == null || query.trim().isEmpty()) return true;
        String q = query.trim().toLowerCase(Locale.ROOT);
        if (id.toLowerCase(Locale.ROOT).contains(q) || getWhenOffDescription().toLowerCase(Locale.ROOT).contains(q)) return true;
        return AuroraI18n.matchesCrossLanguage(q, getTitle(), titleEn, titleVi, id)
                || AuroraI18n.matchesCrossLanguage(q, getDescription(), descEn, descVi, id)
                || AuroraI18n.matchesCrossLanguage(q, section.getLocalizedTitle(), section.titleEn, section.titleVi, section.name());
    }
}
