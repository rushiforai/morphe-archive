/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/amazonmusic/src/main/java/app/zaxor/extension/amazonmusic/AmazonMusicPatchFeature.java

package app.zaxor.extension.amazonmusic;

public enum AmazonMusicPatchFeature {
    SETTINGS_HUB(
            "am_settings_hub",
            "am_settings_hub_enabled",
            true,
            Section.CORE,
            "Amazon Music Aurora Control Hub",
            "Trung tâm điều khiển Amazon Music Aurora",
            "Installs the flush native k4z3x0r Setting entry, Android 16 safe launcher shortcut, and Aurora v6.0 Control Hub.",
            "Cài đặt mục k4z3x0r Setting trong Cài đặt, lối tắt Android 16 an toàn và Trung tâm điều khiển Aurora v6.0."
    ),
    AD_INTERSTITIAL_BLOCKER(
            "am_ad_blocker",
            "am_ad_blocker_enabled",
            true,
            Section.DECLUTTER,
            "Ad SDK & Upsell Shield",
            "Lá chắn Quảng cáo SDK & Upsell",
            "Hooks Amazon APS/DTB, Google AdMob, and Meta Audience Network interstitial ad activities.",
            "Chặn các màn hình quảng cáo xen kẽ từ Amazon APS/DTB, Google AdMob và Meta Audience Network."
    ),
    UPSELL_DECLUTTER(
            "am_upsell_declutter",
            "am_upsell_declutter_enabled",
            true,
            Section.DECLUTTER,
            "Unlimited Upsell Declutter",
            "Ẩn thẻ mời nâng cấp Unlimited",
            "Hides intrusive Amazon Music Unlimited upgrade banners and promotional cards in the UI.",
            "Ẩn các banner mời nâng cấp Amazon Music Unlimited và thẻ quảng cáo gây rối giao diện."
    ),
    LINK_SANITIZER(
            "am_link_sanitizer",
            "am_link_sanitizer_enabled",
            true,
            Section.PRIVACY,
            "Clean Amazon Share URLs",
            "Làm sạch liên kết chia sẻ Amazon",
            "Strips Amazon tracking parameters (ref, tag, utm_*, qid, fbclid, gclid) from shared links and clipboard.",
            "Gỡ sạch tham số theo dõi Amazon (ref, tag, utm_*, qid, fbclid, gclid) khi chia sẻ hoặc sao chép link."
    ),
    ANTIPHISHING_GUARD(
            "am_antiphishing_guard",
            "am_antiphishing_guard_enabled",
            true,
            Section.PRIVACY,
            "Offline Anti-Phishing Guard",
            "Bảo vệ chống liên kết giả mạo ngoại tuyến",
            "Inspects outbound URLs offline and blocks suspicious Punycode (xn--) or raw-IP links.",
            "Kiểm tra URL ngoại tuyến và chặn các liên kết Punycode (xn--) hoặc IP thô đáng ngờ."
    ),
    TELEMETRY_SHIELD(
            "am_telemetry_shield",
            "am_telemetry_shield_enabled",
            true,
            Section.PRIVACY,
            "Zero Ad-ID & Telemetry Shield",
            "Lá chắn chặn Telemetry & Ad-ID",
            "Suppresses third-party analytics events (Firebase Analytics, AppsFlyer, AdLoader) on device.",
            "Chặn gửi sự kiện theo dõi của bên thứ ba (Firebase Analytics, AppsFlyer, AdLoader) trên thiết bị."
    ),
    RECENTS_PRIVACY_VEIL(
            "am_recents_veil",
            "am_recents_veil_enabled",
            false,
            Section.PRIVACY,
            "Recents Privacy Veil",
            "Màn che riêng tư Đa nhiệm",
            "Applies FLAG_SECURE to blank Amazon Music previews in Android Recents.",
            "Áp dụng FLAG_SECURE để làm trống ảnh xem trước Amazon Music trong màn hình Đa nhiệm."
    ),
    AUDIO_DSP_STUDIO(
            "am_audio_dsp_studio",
            "am_audio_dsp_studio_enabled",
            true,
            Section.AUDIO_UX,
            "Non-Root 5-Band EQ & Bass DSP",
            "Phòng thu EQ 5 dải & Tăng trầm không Root",
            "Applies live non-root 5-band Equalizer, BassBoost, and LoudnessEnhancer presets.",
            "Áp dụng trực tiếp EQ 5 dải, Tăng âm trầm (BassBoost) và Khuếch đại âm lượng không cần Root."
    ),
    EAR_HEALTH_CEILING(
            "am_ear_health_ceiling",
            "am_ear_health_ceiling_enabled",
            false,
            Section.AUDIO_UX,
            "Ear Health Volume Ceiling",
            "Giới hạn âm lượng bảo vệ thính giác",
            "Caps sudden speaker or headphone volume spikes to protect your ears.",
            "Giới hạn mức âm lượng tối đa để bảo vệ thính giác khỏi các cú tăng âm đột ngột."
    ),
    SLEEP_FADEOUT_TIMER(
            "am_sleep_fadeout_timer",
            "am_sleep_fadeout_timer_enabled",
            true,
            Section.AUDIO_UX,
            "Logarithmic Sleep Fade-Out Timer",
            "Hẹn giờ tắt nhạc giảm âm mượt",
            "Smoothly fades out music volume and pauses playback when your sleep timer ends.",
            "Giảm dần âm lượng êm dịu và tự dừng phát nhạc khi hết thời gian hẹn giờ ngủ."
    ),
    OLED_BLACK(
            "am_oled_black",
            "am_oled_black_enabled",
            false,
            Section.AUDIO_UX,
            "True Black OLED Canvas",
            "Nền đen tuyệt đối OLED (#000000)",
            "Applies a pure #000000 OLED black background and system bars to save battery.",
            "Áp dụng nền đen tuyệt đối #000000 và thanh hệ thống đen sâu giúp tiết kiệm pin màn hình OLED."
    ),
    BEDTIME_DIMMER(
            "am_bedtime_dimmer",
            "am_bedtime_dimmer_enabled",
            false,
            Section.AUDIO_UX,
            "Bedtime Warm Screen Dimmer",
            "Màn lọc dịu mắt ban đêm",
            "Applies an adjustable warm night screen overlay inside Amazon Music to reduce eye strain.",
            "Phủ lớp lọc ánh sáng ấm có thể chỉnh độ mờ giúp dịu mắt khi nghe nhạc ban đêm."
    ),
    REFRESH_120HZ(
            "am_refresh_120hz",
            "am_refresh_120hz_enabled",
            true,
            Section.AUDIO_UX,
            "120Hz High Refresh Rate Lock",
            "Khóa tần số quét cao 120Hz",
            "Requests the highest supported display refresh rate while browsing Amazon Music.",
            "Ưu tiên tần số quét màn hình cao nhất (90/120Hz) giúp cuộn danh sách bài hát siêu mượt."
    ),
    KEEP_SCREEN_AWAKE(
            "am_keep_awake",
            "am_keep_awake_enabled",
            false,
            Section.AUDIO_UX,
            "Keep Screen Awake",
            "Giữ sáng màn hình khi nghe nhạc",
            "Keeps the screen on while viewing lyrics or playlists in Amazon Music.",
            "Giữ màn hình luôn sáng khi xem lời bài hát hoặc điều khiển phát nhạc trên xe."
    ),
    DOUBLE_BACK_EXIT(
            "am_double_back_exit",
            "am_double_back_exit_enabled",
            true,
            Section.AUDIO_UX,
            "Double-Back Exit Guard",
            "Nhấn Back 2 lần để thoát",
            "Prevents accidental exits when pressing Back on the home screen.",
            "Chống bấm nhầm nút Quay lại làm thoát ứng dụng đột ngột."
    ),
    CLONE_PACKAGE(
            "am_clone_package",
            "am_clone_package_enabled",
            true,
            Section.SETUP,
            "Side-by-Side Clone Package",
            "Cài song song (com.amazon.mp3.x0r)",
            "Installs Amazon Music X0R alongside the stock Play Store app without conflicts.",
            "Cho phép cài song song Amazon Music X0R bên cạnh bản gốc Play Store mà không xung đột."
    );

    public enum Section {
        CORE("Core Control Hub", "Trung tâm điều khiển"),
        DECLUTTER("Ad-Free & Declutter", "Chặn quảng cáo & Gọn giao diện"),
        PRIVACY("Privacy & Stealth", "Quyền riêng tư & Bảo mật"),
        AUDIO_UX("Audio DSP & Hardware UX", "Phòng thu Âm thanh & Phần cứng"),
        SETUP("Setup & Coexistence", "Cài đặt & Chạy song song");

        public final String titleEn;
        public final String titleVi;

        Section(String titleEn, String titleVi) {
            this.titleEn = titleEn;
            this.titleVi = titleVi;
        }
    }

    public final String id;
    public final String prefKey;
    public final boolean defaultEnabled;
    public final Section section;
    public final String titleEn;
    public final String titleVi;
    public final String summaryEn;
    public final String summaryVi;

    AmazonMusicPatchFeature(
            String id,
            String prefKey,
            boolean defaultEnabled,
            Section section,
            String titleEn,
            String titleVi,
            String summaryEn,
            String summaryVi
    ) {
        this.id = id;
        this.prefKey = prefKey;
        this.defaultEnabled = defaultEnabled;
        this.section = section;
        this.titleEn = titleEn;
        this.titleVi = titleVi;
        this.summaryEn = summaryEn;
        this.summaryVi = summaryVi;
    }

    public String title(boolean vi) {
        return app.zaxor.aurora.AuroraI18n.localize(
                vi ? app.zaxor.aurora.AuroraI18n.LANG_VI : app.zaxor.aurora.AuroraI18n.getActiveLanguageMode(),
                titleEn, titleVi);
    }

    public String description(boolean vi) {
        return app.zaxor.aurora.AuroraI18n.localize(
                vi ? app.zaxor.aurora.AuroraI18n.LANG_VI : app.zaxor.aurora.AuroraI18n.getActiveLanguageMode(),
                summaryEn, summaryVi);
    }
}
