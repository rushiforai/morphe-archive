package io.github.sabopura.violatv.ui;

import io.github.sabopura.violatv.core.Features;

/**
 * The headings a long page of the settings is split under (QA 1.1.0, DESIGN-5: the player's page ran some thirty
 * switches with no heading). Each heading names its part of the page and lists its features in the order they show.
 * A group not here is short enough to read without one. Every feature with a switch in a group here is under exactly
 * one heading (SectionsTest), so a new feature can't go missing from its page.
 */
final class Sections {
    final String ja;
    final String en;
    final int[] features;

    private Sections(String ja, String en, int... features) {
        this.ja = ja;
        this.en = en;
        this.features = features;
    }

    private static final Sections[] PLAYBACK = {
            new Sections("画質と遅延", "Quality and delay", Features.PLAYBACK_DEFAULT_QUALITY, Features.PLAYBACK_AUDIO_ONLY,
                    Features.PLAYBACK_NORMAL_LATENCY, Features.PLAYBACK_KEEP_LATENCY, Features.PLAYBACK_LATENCY, Features.PLAYBACK_WEAK_NETWORK,
                    Features.PLAYBACK_NATIVE_PLAYER),
            new Sections("再生", "Playback", Features.PLAYBACK_BACKGROUND_AUDIO, Features.PLAYBACK_MEDIA_NOTIFICATION, Features.PLAYBACK_RELOAD, Features.PLAYBACK_SPEED,
                    Features.PLAYBACK_SLEEP_TIMER, Features.PLAYBACK_EVEN_SOUND, Features.PLAYBACK_LIVE_CAPTIONS, Features.PLAYBACK_CHANNEL_MEMORY, Features.PLAYBACK_RAIDS,
                    Features.PLAYBACK_FEED_AUTOPLAY),
            new Sections("画面と操作", "Screen and controls", Features.PLAYBACK_HIDE_BUTTONS, Features.PLAYBACK_VIDEO_STATS,
                    Features.PLAYBACK_MUTE_LOCK, Features.PLAYBACK_GESTURES, Features.PLAYBACK_LANDSCAPE,
                    Features.PLAYBACK_IGNORE_CUTOUT, Features.PLAYBACK_FILL_SCREEN, Features.PLAYBACK_BACK_CLOSES_PLAYER, Features.PLAYBACK_STREAM_RHYTHM),
            new Sections("動画とクリップ", "Videos and clips", Features.PLAYBACK_NEXT_VIDEO, Features.PLAYBACK_KEEP_PLACE,
                    Features.PLAYBACK_SKIP_MUTED, Features.PLAYBACK_VOD_CHAPTERS, Features.PLAYBACK_HIDE_LENGTH, Features.PLAYBACK_CLIP_DOWNLOAD),
    };

    private static final Sections[] CHAT = {
            new Sections("表示", "Look", Features.CHAT_LOOK, Features.CHAT_IMAGE_SIZE, Features.CHAT_TIMESTAMPS, Features.CHAT_EMOTES_AS_TEXT,
                    Features.CHAT_HIDE_BADGES, Features.CHAT_THIRD_PARTY_BADGES, Features.CHAT_PRONOUNS, Features.CHAT_IMAGE_INFO,
                    Features.CHAT_LAYERS, Features.CHAT_FULL_REPLIES, Features.CHAT_HIDE_REPLIES),
            new Sections("強調", "Highlights", Features.CHAT_FIRST_MESSAGE, Features.CHAT_MENTIONS, Features.CHAT_STREAMER_NOTES,
                    Features.CHAT_USER_NOTES),
            new Sections("フィルター", "Filters", Features.CHAT_FILTERS, Features.CHAT_HIDE_HIGHLIGHTS, Features.CHAT_HIDE_ALERTS),
            new Sections("履歴と道具", "History and tools", Features.CHAT_RECENT_MESSAGES, Features.CHAT_DELETED_MESSAGES,
                    Features.CHAT_TRANSLATE, Features.CHAT_SEARCH, Features.CHAT_KEEP_KEYBOARD),
    };

    private static final Sections[] PRIVACY = {
            new Sections("解析", "Analytics", Features.PRIVACY_USAGE_REPORTS, Features.PRIVACY_CRASH_REPORTS, Features.PRIVACY_ANR_WATCHDOG,
                    Features.PRIVACY_COMSCORE, Features.PRIVACY_NIELSEN, Features.PRIVACY_EXPERIMENT_REFRESH),
            new Sections("追跡と共有リンク", "Tracking and shared links", Features.PRIVACY_LINK_TRACKING, Features.PRIVACY_ENGAGE,
                    Features.PRIVACY_CLEAN_LINKS),
            new Sections("履歴と案内", "History and prompts", Features.PRIVACY_RECENT_SEARCHES, Features.PRIVACY_SURVEYS,
                    Features.PRIVACY_COOKIE_NOTICE),
    };

    private static final Sections[] INTERFACE = {
            new Sections("ホーム", "Home", Features.INTERFACE_HIDE_HOME_SECTIONS, Features.INTERFACE_HIDE_RECOMMENDED,
                    Features.INTERFACE_FOLLOWING_ORDER, Features.INTERFACE_CONTINUE_WATCHING, Features.INTERFACE_HIDE_CLIPS, Features.INTERFACE_WATCH),
            new Sections("表示", "Display", Features.INTERFACE_UPSELLS, Features.INTERFACE_HIDE_BITS, Features.INTERFACE_HIDE_CHAT_FOLLOW,
                    Features.INTERFACE_HIDE_PAID_PROMOTION, Features.INTERFACE_MATURE_WARNING, Features.INTERFACE_EXACT_COUNTS,
                    Features.INTERFACE_AMOLED, Features.INTERFACE_QUIET_HAPTICS),
            new Sections("起動と移動", "Start and navigation", Features.INTERFACE_START_TAB, Features.INTERFACE_NAV_BAR,
                    Features.INTERFACE_APP_SHORTCUTS, Features.INTERFACE_SIGNED_OUT),
    };

    /** [group]'s headings, or null for a group whose page has none. */
    static Sections[] of(int group) {
        if (group == Features.GROUP[Features.PLAYBACK_HIDE_BUTTONS]) return PLAYBACK;
        if (group == Features.GROUP[Features.CHAT_LOOK]) return CHAT;
        if (group == Features.GROUP[Features.PRIVACY_CLEAN_LINKS]) return PRIVACY;
        return group == Features.GROUP[Features.INTERFACE_AMOLED] ? INTERFACE : null;
    }
}
