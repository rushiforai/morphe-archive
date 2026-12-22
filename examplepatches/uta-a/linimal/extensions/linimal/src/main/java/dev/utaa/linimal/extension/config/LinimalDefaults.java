package dev.utaa.linimal.extension.config;

/** Linimal の型付き設定における現在のデフォルト値。 */
public final class LinimalDefaults {
    static final ReadReceiptMode READ_RECEIPT_MODE = ReadReceiptMode.NORMAL;
    static final boolean KEEP_UNREAD_AFTER_SEND = false;

    private LinimalDefaults() {
    }

    /**
     * 広告と Agent i・LINE AI の入口の非表示、再署名で失われる push 通知・フォント設定・
     * Google ドライブ連携の復旧、カスタムフォントの入口を既定で有効にします。
     * Google ドライブ連携は MicroG-RE が導入されているときだけ働きます。
     */
    static boolean isEnabled(LinimalFeature feature) {
        switch (feature) {
            case SMART_CHANNEL_ADS:
            case HOME_TOP_AD:
            case SQUARE_ADS:
            case AGENT_I_HOME_HEADER:
            case AGENT_I_CHAT_INFORMATION:
            case AGENT_I_WALLET_HEADER:
            case AGENT_I_SETTINGS:
            case AGENT_I_CHAT_COMPOSER:
            case AGENT_I_CHAT_PLUS_MENU:
            case AGENT_I_CHAT_LIST_SEARCH:
            case LINE_AI_MESSAGE_CONTEXT_MENU:
            case LINE_AI_GALLERY_VIEWER:
            case PUSH_NOTIFICATIONS:
            case OFFICIAL_FONTS:
            case FONT_SETTINGS_ENTRY:
            case GOOGLE_DRIVE_BACKUP:
            // v1 aliases are routed to their v2 replacement keys by LinimalConfigSchema.
            case ADS:
            case LINE_AI:
                return true;
            case PREMIUM:
            case PREMIUM_SETTINGS_ROW:
            case FONT_PREMIUM_PROMOTION:
            case PREMIUM_PREVIEW_PROMOTION:
            case PREVIEW_SCROLL:
            case PREVIEW_DISABLE:
            case AMOLED_THEME:
            case CUSTOM_FONT:
            case SHOPPING:
            case NEWS:
            case WALLET:
            case MINI:
            case HOME_RECOMMENDATIONS:
            case HOME_TRENDING:
            case HOME_FEED_POST_CARDS:
            case HOME_FEATURED_COLLECTIONS:
            case HOME_FEED_LIVE:
            case HOME_RECENT_HISTORY:
            case CHAT_CALENDAR:
            case CHAT_LINE_GIFT:
            case CHAT_LINE_PAY:
            case READ_WITHOUT_RECEIPT:
            case NOTIFICATION_READ_WITHOUT_RECEIPT:
            case READ_RECEIPT_READERS_ICONS:
            case READ_RECEIPT_READERS_TAP:
            case READ_RECEIPT_READERS_OTHERS_COUNT:
            case READ_RECEIPT_READERS_OTHERS_ICONS:
            case READ_RECEIPT_READERS_MENU:
            case READ_RECEIPT_READERS_SERVER_SYNC:
            case CHAT_LIST_HEADER_AI_FRIENDS:
            case CHAT_LIST_HEADER_CALENDAR:
            case CHAT_LIST_HEADER_OPEN_CHAT:
            case EXTERNAL_BROWSER:
            case KEEP_UNSENT_MESSAGES:
                return false;
            default:
                throw new AssertionError("Unhandled feature: " + feature);
        }
    }
}
