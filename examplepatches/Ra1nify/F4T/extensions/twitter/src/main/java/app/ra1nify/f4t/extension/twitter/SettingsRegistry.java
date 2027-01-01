package app.ra1nify.f4t.extension.twitter;

import java.util.ArrayList;
import java.util.List;

/** Settings hub rows, search entries, and anchors. */
final class SettingsRegistry {

    enum Group {
        NONE, MEDIA, APPEARANCE, BEHAVIOR, LANGUAGE, ACCOUNT, DATA
    }

    enum Action {
        SECTION,
        CLEAR_CACHE,
        NOTIFICATIONS,
        ACCESSIBILITY,
        SHARE_SCREENSHOT,
        TAB_CUSTOMIZATION,
        SETUP_GUIDE,
        PRIVACY_CENTER,
        MUTE_BLOCK,
        FOLLOW_REQUESTS,
        OFFLINE_CENTER,
        ABOUT,
        TRANSLATE_LANGUAGE,
        TRANSLATION_BACKEND,
        APP_LANGUAGE
    }

    static final class Entry {
        final String id;
        final Group group;
        final boolean hubVisible;
        final HarpyIcons.Icon icon;
        final String label;
        final String subtitle;
        final String keywords;
        final SettingsPage.Section section;
        final Action action;
        final String anchor;

        Entry(String id, Group group, boolean hubVisible, HarpyIcons.Icon icon,
              String label, String subtitle, String keywords,
              SettingsPage.Section section, Action action, String anchor) {
            this.id = id;
            this.group = group;
            this.hubVisible = hubVisible;
            this.icon = icon;
            this.label = label != null ? label : "";
            this.subtitle = subtitle != null ? subtitle : "";
            this.keywords = keywords != null ? keywords : "";
            this.section = section != null ? section : SettingsPage.Section.HUB;
            this.action = action != null ? action : Action.SECTION;
            this.anchor = anchor;
        }
    }

    private SettingsRegistry() {
    }

    private static Entry hub(String id, Group group, HarpyIcons.Icon icon,
                             String label, String subtitle, SettingsPage.Section section,
                             Action action) {
        return new Entry(id, group, true, icon, label, subtitle, hubKeywords(id),
                section, action, null);
    }

    private static String hubKeywords(String id) {
        if ("media".equals(id)) {
            return "media tweet videos images gifs 媒体 视频 图片 画质 自动播";
        }
        if ("theme".equals(id)) {
            return "theme appearance dark light 主题 外观 深色 浅色";
        }
        if ("display".equals(id)) {
            return "display appearance font layout 显示 外观 字体 布局";
        }
        if ("accessibility".equals(id)) {
            return "accessibility a11y font contrast motion 无障碍 辅助功能 字体 对比度 动效";
        }
        if ("customize_tabs".equals(id)) {
            return "tabs customize navigation 标签页 自定义";
        }
        if ("setup_guide".equals(id)) {
            return "setup guide onboarding 引导 向导";
        }
        if ("notifications".equals(id)) {
            return "notifications alerts push filter 通知 提醒 推送 过滤 横幅";
        }
        if ("privacy_center".equals(id)) {
            return "privacy safety security data protection 隐私 安全 数据 保护";
        }
        if ("mute_block".equals(id)) {
            return "blocked muted accounts privacy keywords muted words 屏蔽 静音 账号 关键词 静音关键词 屏蔽词";
        }
        if ("follow_requests".equals(id)) {
            return "follow requests privacy 关注请求 隐私";
        }
        if ("general".equals(id)) {
            return "general behavior timeline 通用 行为 时间线";
        }
        if ("translate_language".equals(id)) {
            return "language translation translate locale 语言 翻译";
        }
        if ("translation_backend".equals(id)) {
            return "translation provider backend google microsoft bing edge lingva twitter system 翻译 引擎 后端 微软 必应 系统";
        }
        if ("app_language".equals(id)) {
            return "app language locale system 应用 语言 界面";
        }
        if ("account".equals(id)) {
            return "account security privacy 账号 安全 隐私";
        }
        if ("clear_cache".equals(id)) {
            return "clear cache storage data 缓存 清理 存储 数据";
        }
        if ("offline_center".equals(id)) {
            return "offline center cache 离线中心 离线 缓存";
        }
        if ("version_updates".equals(id)) {
            return "about version update updates changelog 关于 版本 更新 版本与更新 更新日志";
        }
        if ("share_screenshot".equals(id)) {
            return "screenshot share capture 截图 分享 截屏";
        }
        return "";
    }

    private static Entry search(String id, HarpyIcons.Icon icon, String label,
                                String subtitle, String keywords,
                                SettingsPage.Section section, String anchor) {
        return new Entry(id, Group.NONE, false, icon, label, subtitle,
                keywords != null ? keywords : label + " " + subtitle,
                section, Action.SECTION, anchor);
    }

    private static Entry action(String id, HarpyIcons.Icon icon, String label,
                                String subtitle, String keywords, Action action) {
        return new Entry(id, Group.NONE, false, icon, label, subtitle,
                keywords != null ? keywords : label + " " + subtitle,
                SettingsPage.Section.HUB, action, null);
    }

    static List<Entry> all() {
        List<Entry> list = new ArrayList<>();
        // ---- Hub-visible rows ----
        list.add(hub("media", Group.MEDIA, HarpyIcons.Icon.PHOTO,
                HarpyI18n.t("settings.media", "media"),
                HarpyI18n.t("settings.media_desc",
                        "settings for tweet videos, images and gifs"),
                SettingsPage.Section.MEDIA, Action.SECTION));
        list.add(hub("theme", Group.APPEARANCE, HarpyIcons.Icon.PALETTE,
                HarpyI18n.t("settings.theme", "theme"),
                HarpyI18n.t("settings.theme_desc", "select your theme"),
                SettingsPage.Section.THEME, Action.SECTION));
        list.add(hub("display", Group.APPEARANCE, HarpyIcons.Icon.LAYOUT,
                HarpyI18n.t("settings.display", "display"),
                HarpyI18n.t("settings.display_desc", "change the look of harpy"),
                SettingsPage.Section.DISPLAY, Action.SECTION));
        list.add(hub("accessibility", Group.APPEARANCE, HarpyIcons.Icon.TEXTFORMAT_SIZE,
                HarpyI18n.t("settings.accessibility", "accessibility"),
                HarpyI18n.t("settings.accessibility_desc", "text size, contrast & motion"),
                SettingsPage.Section.HUB, Action.ACCESSIBILITY));
        list.add(hub("general", Group.BEHAVIOR, HarpyIcons.Icon.SLIDERS,
                HarpyI18n.t("settings.general", "general"),
                "",
                SettingsPage.Section.GENERAL, Action.SECTION));
        list.add(hub("notifications", Group.BEHAVIOR, HarpyIcons.Icon.INFO,
                HarpyI18n.t("settings.notifications", "notifications"),
                HarpyI18n.t("settings.notifications_desc",
                        "in-app alerts, channels & filters"),
                SettingsPage.Section.HUB, Action.NOTIFICATIONS));
        list.add(hub("customize_tabs", Group.BEHAVIOR, HarpyIcons.Icon.LIST_BULLET,
                HarpyI18n.t("settings.customize_tabs", "customize tabs"),
                "",
                SettingsPage.Section.HUB, Action.TAB_CUSTOMIZATION));
        list.add(hub("setup_guide", Group.BEHAVIOR, HarpyIcons.Icon.PLAY_CIRCLE,
                HarpyI18n.t("settings.setup_guide", "setup guide"),
                "",
                SettingsPage.Section.HUB, Action.SETUP_GUIDE));
        list.add(hub("translate_language", Group.LANGUAGE, HarpyIcons.Icon.TRANSLATE,
                HarpyI18n.t("settings.translate_language", "translate language"),
                "",
                SettingsPage.Section.HUB, Action.TRANSLATE_LANGUAGE));
        list.add(hub("translation_backend", Group.LANGUAGE, HarpyIcons.Icon.TRANSLATE,
                HarpyI18n.t("settings.translate_provider", "translation backend"),
                "",
                SettingsPage.Section.HUB, Action.TRANSLATION_BACKEND));
        list.add(hub("app_language", Group.LANGUAGE, HarpyIcons.Icon.TRANSLATE,
                HarpyI18n.t("settings.app_language", "app language"),
                "",
                SettingsPage.Section.HUB, Action.APP_LANGUAGE));
        list.add(hub("account", Group.ACCOUNT, HarpyIcons.Icon.SHIELD,
                HarpyI18n.t("settings.account", "account & security"),
                HarpyI18n.t("settings.account_desc", "managed directly by X"),
                SettingsPage.Section.ACCOUNT, Action.SECTION));
        list.add(hub("privacy_center", Group.ACCOUNT, HarpyIcons.Icon.LOCK,
                HarpyI18n.t("drawer.privacy_safety", "privacy & safety"),
                "",
                SettingsPage.Section.HUB, Action.PRIVACY_CENTER));
        list.add(hub("mute_block", Group.ACCOUNT, HarpyIcons.Icon.SHIELD,
                HarpyI18n.t("settings.mute_block", "blocked, muted & keywords"),
                "",
                SettingsPage.Section.HUB, Action.MUTE_BLOCK));
        list.add(hub("follow_requests", Group.ACCOUNT, HarpyIcons.Icon.PERSON,
                HarpyI18n.t("settings.follow_requests", "Follow requests"),
                "",
                SettingsPage.Section.HUB, Action.FOLLOW_REQUESTS));
        list.add(hub("clear_cache", Group.DATA, HarpyIcons.Icon.DELETE,
                HarpyI18n.t("settings.clear_cache", "clear cached media"),
                "",
                SettingsPage.Section.HUB, Action.CLEAR_CACHE));
        list.add(hub("offline_center", Group.DATA, HarpyIcons.Icon.DOWNLOAD,
                HarpyI18n.t("offline.title", "offline center"),
                "",
                SettingsPage.Section.HUB, Action.OFFLINE_CENTER));
        list.add(hub("version_updates", Group.DATA, HarpyIcons.Icon.INFO,
                HarpyI18n.t("settings.about", "about"),
                HarpyI18n.t("about.version_desc", "Harpy for X - F4T Morphe patch bundle"),
                SettingsPage.Section.HUB, Action.ABOUT));
        list.add(hub("share_screenshot", Group.BEHAVIOR, HarpyIcons.Icon.SHARE,
                HarpyI18n.t("system.share_screenshot", "share screenshot"),
                HarpyI18n.t("system.share_screenshot_desc",
                        "capture current screen to share"),
                SettingsPage.Section.HUB, Action.SHARE_SCREENSHOT));

        // ---- Searchable subpage rows ----
        list.add(search("layout_mode", HarpyIcons.Icon.LAYOUT,
                HarpyI18n.t("settings.layout_mode", "layout mode"),
                HarpyI18n.t("settings.layout_mode_desc", "auto, mobile or tablet layout"),
                "layout mode tablet phone mobile auto 平板 布局 模式 手机 大屏 横屏",
                SettingsPage.Section.DISPLAY, "display_layout_mode"));
        list.add(search("side_column", HarpyIcons.Icon.RECT_DOCK,
                HarpyI18n.t("settings.side_column", "right side column"),
                HarpyI18n.t("settings.side_column_desc",
                        "show trends, who to follow and shortcuts on wide tablet windows (>=1200dp)"),
                "side column trends who to follow explore tablet wide 1200 右侧 内容栏 趋势 推荐 宽屏",
                SettingsPage.Section.DISPLAY, "display_side_column"));
        list.add(search("font", HarpyIcons.Icon.TEXTFORMAT, HarpyI18n.t("settings.font", "font"),
                HarpyI18n.t("settings.font_size", "font size"),
                "font typography size body display 字体 字号",
                SettingsPage.Section.DISPLAY, "display_font"));
        list.add(search("body_font", HarpyIcons.Icon.TEXTFORMAT,
                HarpyI18n.t("settings.body_font", "body font"), "",
                "body font typography 正文 字体",
                SettingsPage.Section.DISPLAY, "display_font"));
        list.add(search("display_font", HarpyIcons.Icon.TEXTFORMAT,
                HarpyI18n.t("settings.display_font", "display font"), "",
                "display font typography 标题 字体",
                SettingsPage.Section.DISPLAY, "display_font"));
        list.add(search("compact_layout", HarpyIcons.Icon.COMPACT,
                HarpyI18n.t("settings.compact_layout", "compact layout"),
                HarpyI18n.t("settings.compact_layout_desc", "use a visually dense layout"),
                "compact dense spacing 紧凑 布局",
                SettingsPage.Section.DISPLAY, "display_compact"));
        list.add(search("absolute_time", HarpyIcons.Icon.CALENDAR,
                HarpyI18n.t("settings.show_absolute_time", "show absolute tweet time"), "",
                "absolute time date 绝对 时间",
                SettingsPage.Section.DISPLAY, "display_absolute_time"));
        list.add(search("swipe_right", HarpyIcons.Icon.SEEK_FWD,
                HarpyI18n.t("settings.swipe_right", "swipe right on a tweet"), "",
                "swipe right gesture like reply 时间线 手势 右滑",
                SettingsPage.Section.DISPLAY, "display_swipe_right"));
        list.add(search("swipe_left", HarpyIcons.Icon.SEEK_BACK,
                HarpyI18n.t("settings.swipe_left", "swipe left on a tweet"), "",
                "swipe left gesture like reply 时间线 手势 左滑",
                SettingsPage.Section.DISPLAY, "display_swipe_left"));
        list.add(search("pinned_timelines", HarpyIcons.Icon.PIN,
                HarpyI18n.t("settings.pinned_timelines", "pinned timelines"), "",
                "pinned timelines pin tabs 时间线 置顶",
                SettingsPage.Section.DISPLAY, "display_pinned_timelines"));
        list.add(search("image_quality", HarpyIcons.Icon.PHOTO,
                HarpyI18n.t("settings.tweet_image_quality", "tweet image quality"), "",
                "image quality media 图片 画质",
                SettingsPage.Section.MEDIA, "media_quality"));
        list.add(search("autoplay", HarpyIcons.Icon.PLAY_CIRCLE,
                HarpyI18n.t("settings.autoplay", "autoplay"), "gif video",
                "autoplay gif video media 自动播放 视频",
                SettingsPage.Section.MEDIA, "media_autoplay"));
        list.add(search("autoplay_gifs", HarpyIcons.Icon.GIF,
                HarpyI18n.t("settings.autoplay_gifs", "autoplay gifs"), "",
                "autoplay gif 自动播放",
                SettingsPage.Section.MEDIA, "media_autoplay"));
        list.add(search("autoplay_videos", HarpyIcons.Icon.VIDEO,
                HarpyI18n.t("settings.autoplay_videos", "autoplay videos"), "",
                "autoplay video 自动播放",
                SettingsPage.Section.MEDIA, "media_autoplay"));
        list.add(search("start_muted", HarpyIcons.Icon.VOLUME_OFF,
                HarpyI18n.t("settings.start_muted", "start video playback muted"), "",
                "muted sound volume video 静音",
                SettingsPage.Section.MEDIA, "media_autoplay"));
        list.add(search("crop_image", HarpyIcons.Icon.CROP,
                HarpyI18n.t("settings.crop_image", "crop tweet image"),
                HarpyI18n.t("settings.crop_image_desc", "reduces height"),
                "crop image height 裁剪 图片",
                SettingsPage.Section.MEDIA, "media_crop"));
        list.add(search("data_saver", HarpyIcons.Icon.GAUGE,
                HarpyI18n.t("settings.data_saver", "data saver"),
                HarpyI18n.t("settings.data_saver_desc", "reduces image quality and stops autoplay"),
                "data saver media 省流量",
                SettingsPage.Section.MEDIA, "media_data_saver"));
        list.add(search("hide_sensitive", HarpyIcons.Icon.EYE_SLASH,
                HarpyI18n.t("settings.hide_sensitive", "hide possibly sensitive media"), "",
                "sensitive hide media 敏感",
                SettingsPage.Section.MEDIA, "media_hide_sensitive"));
        list.add(search("open_links_externally", HarpyIcons.Icon.LINK,
                HarpyI18n.t("settings.open_links_externally", "open links externally"), "",
                "links external browser 外部 链接",
                SettingsPage.Section.MEDIA, "media_open_links"));
        list.add(search("default_links", HarpyIcons.Icon.LINK,
                HarpyI18n.t("settings.default_links", "open X links in Harpy"),
                HarpyI18n.t("settings.default_links_desc",
                        "enable x.com, twitter.com & t.co in system default link settings"),
                "default links browser deep link x.com twitter.com t.co app links 默认打开 外部浏览器 跳转 链接",
                SettingsPage.Section.MEDIA, "media_default_links"));
        list.add(search("download", HarpyIcons.Icon.DOWNLOAD,
                HarpyI18n.t("settings.download", "download"), "",
                "download dialog path image gif video 下载 路径",
                SettingsPage.Section.MEDIA, "media_download"));
        list.add(search("show_download_dialog", HarpyIcons.Icon.DOWNLOAD,
                HarpyI18n.t("settings.show_download_dialog", "show download dialog"), "",
                "download dialog 下载 对话框",
                SettingsPage.Section.MEDIA, "media_download"));
        list.add(search("download_paths", HarpyIcons.Icon.DOWNLOAD,
                HarpyI18n.t("settings.download_paths", "download save paths"), "",
                "download path folder image gif video 下载 路径 文件夹",
                SettingsPage.Section.MEDIA, "media_download"));
        list.add(search("performance_mode", HarpyIcons.Icon.GAUGE,
                HarpyI18n.t("settings.performance_mode", "performance mode"),
                HarpyI18n.t("settings.performance_desc", "reduces animations and effects"),
                "performance motion animation reduce 性能 动效",
                SettingsPage.Section.GENERAL, "general_performance"));
        list.add(search("use_24h", HarpyIcons.Icon.CLOCK,
                HarpyI18n.t("settings.use_24h", "always use 24-hour time format"), "",
                "24 hour time clock 24小时",
                SettingsPage.Section.GENERAL, "general_24h"));
        list.add(search("function_button_position", HarpyIcons.Icon.SLIDERS,
                HarpyI18n.t("settings.function_button_position", "function button position"), "",
                "function button floating fab top bar 按钮 悬浮",
                SettingsPage.Section.GENERAL, "general_function_button"));
        list.add(search("home_app_bar", HarpyIcons.Icon.RECT_DOCK,
                HarpyI18n.t("settings.home_app_bar", "home app bar"), "",
                "app bar top bottom hide 导航栏 顶栏 底栏",
                SettingsPage.Section.GENERAL, "general_home_app_bar"));
        list.add(search("auto_hide_app_bar", HarpyIcons.Icon.EYE,
                HarpyI18n.t("settings.auto_hide_bar", "automatically hide app bar"), "",
                "auto hide app bar top 自动隐藏 顶栏",
                SettingsPage.Section.GENERAL, "general_home_app_bar"));
        list.add(search("bottom_app_bar", HarpyIcons.Icon.RECT_DOCK,
                HarpyI18n.t("settings.bottom_bar", "bottom app bar"), "",
                "bottom app bar navigation 底栏 底部",
                SettingsPage.Section.GENERAL, "general_home_app_bar"));
        list.add(search("hide_promoted", HarpyIcons.Icon.EYE,
                HarpyI18n.t("settings.hide_promoted", "hide promoted posts"), "",
                "promoted ads hide 推广 隐藏",
                SettingsPage.Section.GENERAL, "general_hide_promoted"));
        list.add(search("protect_posts", HarpyIcons.Icon.LOCK,
                HarpyI18n.t("settings.protect_posts", "protect your posts"), "",
                "protect posts private account 保护 推文 隐私",
                SettingsPage.Section.ACCOUNT, "account_live"));
        list.add(search("sensitive_media", HarpyIcons.Icon.EYE,
                HarpyI18n.t("settings.sensitive_media", "display sensitive media"), "",
                "sensitive media account 敏感 媒体",
                SettingsPage.Section.ACCOUNT, "account_live"));
        list.add(search("discover_email", HarpyIcons.Icon.PERSON,
                HarpyI18n.t("settings.discover_email", "discoverable by email"), "",
                "discover email contacts 邮箱 发现",
                SettingsPage.Section.ACCOUNT, "account_live"));
        list.add(search("discover_phone", HarpyIcons.Icon.PHONE,
                HarpyI18n.t("settings.discover_phone", "discoverable by phone"), "",
                "discover phone contacts 手机号 发现",
                SettingsPage.Section.ACCOUNT, "account_live"));
        list.add(search("ads_personalization", HarpyIcons.Icon.SHIELD,
                HarpyI18n.t("settings.ads_personalization", "personalized ads"), "",
                "ads personalization 广告",
                SettingsPage.Section.ACCOUNT, "account_live"));
        list.add(search("location_history", HarpyIcons.Icon.PHONE,
                HarpyI18n.t("settings.account_location_history",
                        "location history personalization"), "",
                "location history personalization 位置历史 个性化",
                SettingsPage.Section.ACCOUNT, "account_live"));
        list.add(search("dm_from", HarpyIcons.Icon.PERSON_2,
                HarpyI18n.t("settings.account_dms_from", "direct messages from"), "",
                "direct messages privacy 私信 来源",
                SettingsPage.Section.ACCOUNT, "account_live"));
        list.add(search("dm_receipt", HarpyIcons.Icon.CHECK,
                HarpyI18n.t("settings.account_dm_receipt", "read receipts"), "",
                "read receipts direct messages 已读回执 私信",
                SettingsPage.Section.ACCOUNT, "account_live"));
        list.add(search("media_tagging", HarpyIcons.Icon.PERSON_2,
                HarpyI18n.t("settings.account_media_tagging", "who can tag you"), "",
                "media tagging mention 标记 标签",
                SettingsPage.Section.ACCOUNT, "account_live"));
        return list;
    }

    static List<Entry> inGroup(Group group) {
        List<Entry> out = new ArrayList<>();
        if (group == null || group == Group.NONE) return out;
        for (Entry entry : all()) {
            if (entry.hubVisible && entry.group == group) out.add(entry);
        }
        return out;
    }
}
