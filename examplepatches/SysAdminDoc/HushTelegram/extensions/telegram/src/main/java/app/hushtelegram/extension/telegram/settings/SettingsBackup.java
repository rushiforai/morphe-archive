/*
 * Forked from https://github.com/SysAdminDoc/HushThreads at b141524 (GPL-3.0),
 * modified for HushTelegram (Telegram), 2026.
 *
 * Forked from https://github.com/SysAdminDoc/Hushfacebook at c15d4f79 (GPL-3.0),
 * modified for HushThreads (Threads), 2026.
 *
 * Forked from:
 * https://github.com/SysAdminDoc/hushfeed/blob/bcc57ee555f4346c4eb1cbdae9f6ca8a3fa6fef4/extensions/tiktok/src/main/java/app/hushtelegram/extension/tiktok/settings/SettingsBackup.java
 * Copyright 2026 Hushfeed contributors (GPL-3.0).
 *
 * Modified for Hushfacebook (Facebook), 2026: an exact list of the switches in place of every
 * setting, no Feature Gate Lab, reset, undo or journal, an import read into a preview before
 * anything is written, and a refusal of its own for a name given twice.
 */
package app.hushtelegram.extension.telegram.settings;

import android.os.Bundle;

import androidx.annotation.Nullable;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import app.hushtelegram.extension.shared.Utils;
import app.hushtelegram.extension.shared.settings.BooleanSetting;
import app.hushtelegram.extension.shared.settings.IntegerSetting;
import app.hushtelegram.extension.shared.settings.Setting;
import app.hushtelegram.extension.shared.settings.SettingsJson;
import app.hushtelegram.extension.shared.settings.StringSetting;
import app.hushtelegram.extension.telegram.misc.AccountGuard;
import app.hushtelegram.extension.telegram.misc.BottomFolderTabs;
import app.hushtelegram.extension.telegram.misc.CallVoice;
import app.hushtelegram.extension.telegram.misc.ChatListAvatar;
import app.hushtelegram.extension.telegram.misc.Bookmarks;
import app.hushtelegram.extension.telegram.misc.DoNotDisturb;
import app.hushtelegram.extension.telegram.misc.HiddenChats;
import app.hushtelegram.extension.telegram.misc.KeepAlive;
import app.hushtelegram.extension.telegram.misc.TabFit;
import app.hushtelegram.extension.telegram.misc.VpnProxy;
import app.hushtelegram.extension.telegram.misc.ChatListBanner;
import app.hushtelegram.extension.telegram.misc.IpFirst;
import app.hushtelegram.extension.telegram.misc.KeepDeleted;
import app.hushtelegram.extension.telegram.misc.KeptLook;
import app.hushtelegram.extension.telegram.misc.KeepEdits;
import app.hushtelegram.extension.telegram.misc.DataSaverDownloads;
import app.hushtelegram.extension.telegram.misc.FolderIcons;
import app.hushtelegram.extension.telegram.misc.GalleryFolder;
import app.hushtelegram.extension.telegram.misc.HiddenPhotos;
import app.hushtelegram.extension.telegram.misc.IgnoredUsers;
import app.hushtelegram.extension.telegram.misc.KeepRemoved;
import app.hushtelegram.extension.telegram.misc.VoiceChanger;
import app.hushtelegram.extension.telegram.misc.VoiceText;
import app.hushtelegram.extension.telegram.misc.LinkPreviewRules;
import app.hushtelegram.extension.telegram.misc.ListBackground;
import app.hushtelegram.extension.telegram.misc.LocalNames;
import app.hushtelegram.extension.telegram.misc.PickedFilters;
import app.hushtelegram.extension.telegram.misc.ReactionChats;
import app.hushtelegram.extension.telegram.misc.SaveDownloads;
import app.hushtelegram.extension.telegram.misc.StorageFolder;
import app.hushtelegram.extension.telegram.misc.TextReplacements;
import app.hushtelegram.extension.telegram.misc.SystemFont;
import app.hushtelegram.extension.telegram.misc.MessageFilters;
import app.hushtelegram.extension.telegram.misc.OutsideTranslate;
import app.hushtelegram.extension.telegram.misc.RecentStickers;
import app.hushtelegram.extension.telegram.misc.CacheLimit;
import app.hushtelegram.extension.telegram.misc.SpeedLimit;
import app.hushtelegram.extension.telegram.misc.StickerPanel;
import app.hushtelegram.extension.telegram.misc.StickerSize;
import app.hushtelegram.extension.telegram.misc.TitleEmoji;
import app.hushtelegram.extension.telegram.misc.TranslateTarget;
import app.hushtelegram.extension.telegram.misc.UltraLite;
import app.hushtelegram.extension.telegram.misc.VideoSeek;

/**
 * HushTelegram's switches as a file, and back.
 *
 * <p>Morphe Manager can export the patches that were picked and the signing key. It can't see the
 * switches, which live in Telegram's own data, so a reinstall or a new phone started them all over.
 * This writes them to a JSON file the person chooses and reads one back.
 *
 * <p>Only the switches in {@link #ALLOWLIST} go out or come in. Pause, safe mode, the debug
 * settings, the app language and the counters HushTelegram keeps for itself stay out, and so do
 * the log, the diagnostic data and anything about the person or the phone: a file is a format
 * name, a version number, one true or false per switch, the sticker size the person picked, the
 * text they put beside the chat list's title and the message filters they wrote, one list of lines
 * for groups and one for channels. An import applies what it read in one
 * preference commit. A file that is too large, isn't JSON, names something twice, holds a value of
 * the wrong type or comes from a newer version changes nothing.
 * <p>The release check stays out of the file: it puts the phone online, so it's switched on
 * from the phone's own screen, never by a file. Free proxies stays out for the same reason, and
 * it connects Telegram through strangers' proxies besides. So does Folders by chat type: flipping it makes or
 * removes folders on your account, and an import would flip it without doing either. The Admin
 * folder's switch stays out the same way.
 * The chats picked under Hide picked chats stay out too, though the switch goes in: they name the
 * account and the chats someone chose to hide, and settings files get passed around to help others.
 * Ghost mode's exception chats stay out the same way, with their switch going in.
 *
 * <p>Call the file and preference work on a worker thread.
 */
public final class SettingsBackup {
    /** Far more than a settings file needs: one is a few hundred bytes. */
    public static final int MAX_BYTES = 64 * 1024;
    public static final String FORMAT = "hushtelegram-settings";
    /** The file shape this build writes and the newest it reads. A file declaring more is refused. */
    static final int SCHEMA = 1;

    static final String FORMAT_NAME = "format";
    static final String SCHEMA_NAME = "schema";
    static final String SETTINGS_NAME = "settings";

    /**
     * The switches a file carries, and the only settings an import can write: the feature
     * switches, apart from the few SettingsBackupTest's STAYS_OUT names with a reason, and nothing
     * of HushTelegram's own. A switch added to {@link Settings} stays out until someone decides it
     * belongs here, and SettingsBackupTest fails until they do.
     */
    static final List<BooleanSetting> ALLOWLIST = Collections.unmodifiableList(Arrays.asList(
            Settings.HIDE_ADS,
            Settings.HIDE_STORIES,
            Settings.STORIES_JOINED_ONLY,
            Settings.HIDE_RECOMMENDATIONS,
            Settings.HIDE_KEYBOARD_FEATURED,
            Settings.HIDE_COMMERCE,
            Settings.HIDE_EMOJI_STATUS,
            Settings.MOVING_EMOJI_STATUS,
            Settings.HIDE_PROMOTIONAL_BANNERS,
            Settings.HIDE_SPONSORED_PROXY,
            Settings.HIDE_POPULAR_APPS,
            Settings.SEARCH_ONLY_MY_CHATS,
            Settings.SEARCH_STYLED_NAMES,
            Settings.BLOCK_NEW_CHATS,
            Settings.DISABLE_SECRET_CHATS,
            Settings.HIDE_CONTACTS_BLOCK,
            Settings.HIDE_GREETING_STICKERS,
            Settings.DISABLE_CHAT_SWIPE,
            Settings.CHAT_PREVIEW_BUTTONS,
            Settings.DISABLE_CHANNEL_PULL,
            Settings.DISABLE_TOPIC_PULL,
            Settings.PINNED_RETURN,
            Settings.NORMAL_PASTE,
            Settings.MENTION_BY_ID,
            Settings.TEXT_REPLACEMENTS,
            Settings.LENGTH_COUNTER,
            Settings.MESSAGE_UNDO,
            Settings.SHOW_LOCAL_IDS,
            Settings.PROFILE_DATA_CENTER,
            Settings.REGISTRATION_DATE,
            Settings.MEMBER_JOIN_DATES,
            Settings.FORWARD_DATES,
            Settings.FORWARD_COUNTS,
            Settings.MEDIA_SIZES,
            Settings.STICKER_SIZES,
            Settings.SPECIAL_CONTACTS,
            Settings.LOCAL_NAMES,
            Settings.HIDE_PROFILE_PICTURES,
            Settings.COPY_PROFILE_NAME,
            Settings.ADMIN_LIST,
            Settings.SHOW_PACK_CREATOR,
            Settings.DISABLE_DOUBLE_TAP_REACTIONS,
            Settings.HIDE_REACTION_ROWS,
            Settings.HIDE_REACTION_PICKER,
            Settings.HIDE_EMOJI_PACK_NOTE,
            Settings.QUIET_CONTACTS_NAG,
            Settings.HOLIDAY_LOOK,
            Settings.CHAT_LIST_TITLE,
            Settings.CENTERED_TITLES,
            Settings.USE_SYSTEM_FONT,
            Settings.USE_SYSTEM_EMOJI,
            Settings.AMOLED_BLACK,
            Settings.LIST_BACKGROUND,
            Settings.IGNORE_CHAT_WALLPAPERS,
            Settings.PLAIN_REPLIES,
            Settings.DYNAMIC_COLORS,
            Settings.HIDE_TRANSLATE_BAR,
            Settings.HIDE_PINNED_BAR,
            Settings.ALWAYS_SHOW_TRANSLATE_BAR,
            Settings.EXACT_NUMBERS,
            Settings.REVEAL_SPOILERS,
            Settings.REVEAL_MENU,
            Settings.SEARCH_OPENS_QUOTES,
            Settings.REVEAL_TIMED_MEDIA,
            Settings.FILTER_ZALGO,
            Settings.HIDE_KEYBOARD_ON_SCROLL,
            Settings.KEEP_VIDEOS_MUTED,
            Settings.VIDEO_EITHER_LANDSCAPE,
            Settings.VIDEO_ONLY_FROM_BUTTON,
            Settings.VIDEO_STARTS_SILENT,
            Settings.VIDEO_TRACKS,
            Settings.VIDEO_MUTE_BUTTON,
            Settings.EXTERNAL_PLAYER,
            Settings.VIDEO_FILES,
            Settings.PAUSE_BACKGROUND_VIDEO,
            Settings.STOP_VIDEO_DOWNLOADS,
            Settings.SWIPE_BACK_ON_PROFILES,
            Settings.HIDE_PHONE_NUMBER,
            Settings.SHARE_NUMBER_UNTICKED,
            Settings.MESSAGE_SECONDS,
            Settings.ALLOW_CHAT_BLUR,
            Settings.SLOWER_PHONE,
            Settings.LIMIT_60_HZ,
            Settings.PHONE_LAYOUT,
            Settings.VOICE_ONE_AT_A_TIME,
            Settings.LOCKED_VOICE_GUARD,
            Settings.PROFILE_MUSIC_KEEPS_PLAYING,
            Settings.NO_HAPTICS,
            Settings.REACTION_EFFECTS_OFF,
            Settings.HIDE_FOLDER_COUNTERS,
            Settings.LAUNCH_FOLDER,
            Settings.HIDE_ALL_CHATS,
            Settings.HIDDEN_CHATS,
            Settings.SORT_BY_DATE,
            Settings.SORT_OLDEST_FIRST,
            Settings.HIDDEN_CHATS_PASSCODE,
            Settings.CHAT_LOCK,
            Settings.ADMIN_CHATS,
            Settings.HIDE_ACCOUNTS,
            Settings.HIDDEN_ACCOUNTS_LOCK,
            Settings.FIT_ALL_TABS,
            Settings.FOLDER_TABS_BOTTOM,
            Settings.FOLDER_TAB_ICONS,
            Settings.CHAT_LIST_AVATAR,
            Settings.SAVED_MEDIA_FIRST,
            Settings.FORWARD_HIDE_SENDER,
            Settings.VOICE_MUSIC_PLAYER,
            Settings.PLAYBACK_POSITION,
            Settings.VOICE_SKIP,
            Settings.LYRICS,
            Settings.SONG_DATES,
            Settings.SLEEP_TIMER,
            Settings.SELECT_BETWEEN,
            Settings.SELECTION_SCREENSHOT,
            Settings.SELECTION_REDACTION,
            Settings.SELECT_ALL,
            Settings.SELECTION_HIDE,
            Settings.SILENCE_NON_CONTACTS,
            Settings.READ_NOTICES,
            Settings.READ_NOTICES_GROUPS,
            Settings.READ_NOTICES_PICKED,
            Settings.REACTION_ALERTS,
            Settings.REACTION_SOUND,
            Settings.DISABLE_ARCHIVE_PULL,
            Settings.REAR_CAMERA_FIRST,
            Settings.MUTE_CAMERA_SHUTTER,
            Settings.HIDE_GALLERY_CAMERA_TILE,
            Settings.HIDE_STICKER_TIME,
            Settings.CHANGE_STICKER_SIZE,
            Settings.KEEP_STICKER_CACHE,
            Settings.IGNORE_MUTED_MENTIONS,
            Settings.HIDE_BLOCKED_IN_GROUPS,
            Settings.IGNORE_LIST,
            Settings.HIDE_BLOCKED_REPLIES,
            Settings.UNBLOCK_ALL,
            Settings.HIDE_BY_KEYWORD,
            Settings.HIDE_FEATURES_AND_INVITE,
            Settings.MESSAGE_MENU_REPEAT,
            Settings.KEEP_DELETED_MESSAGES,
            Settings.RED_DELETED_LABEL,
            Settings.FADE_DELETED,
            Settings.KEEP_OWN_DELETED,
            Settings.KEEP_DELETED_SKIP_BOTS,
            Settings.KEEP_EDIT_HISTORY,
            Settings.KEEP_TIMED_MEDIA,
            Settings.KEEP_TIMED_OPENED,
            Settings.KEEP_SECRET_TIMED,
            Settings.KEEP_REMOVED_CHATS,
            Settings.ASK_BEFORE_STICKER,
            Settings.OUTSIDE_TRANSLATE,
            Settings.TRANSLATE_MARK,
            Settings.TRANSLATE_TYPED,
            Settings.HIDE_CHANNEL_BUTTONS,
            Settings.HIDE_CHANNEL_MUTE,
            Settings.HIDE_CHANNEL_SHARE,
            Settings.CLASSIC_CHANNEL_BAR,
            Settings.HIDE_SEND_AS,
            Settings.HIDE_GIFT_BUTTON,
            Settings.HIDE_COMMANDS_BUTTON,
            Settings.HIDE_SILENT_BELL,
            Settings.HIDE_AI_BUTTONS,
            Settings.HIDE_CONTACTS_TAB,
            Settings.HIDE_NEWS_TAB,
            Settings.COMPACT_TAB_BAR,
            Settings.SIDE_MENU,
            Settings.HIDE_NEW_MESSAGE,
            Settings.BAR_OUTLINE,
            Settings.HIDE_DOWNLOADS_BUTTON,
            Settings.ALWAYS_SHOW_DOWNLOADS_BUTTON,
            Settings.KEEP_SEARCH_FIELD,
            Settings.TEST_SERVER_SIGN_IN,
            Settings.BOT_TOKEN_SIGN_IN,
            SettingsRoutes.SETTINGS_ROW,
            SettingsRoutes.TITLE_PRESS,
            SettingsRoutes.SIDE_MENU_ROW,
            SettingsRoutes.SHORTCUT,
            Settings.FASTER_DOWNLOADS,
            Settings.DATA_SAVER_DOWNLOADS,
            Settings.FASTER_UPLOADS,
            Settings.DOWNLOAD_MANAGER,
            Settings.BEST_QUALITY_MEDIA,
            Settings.BEST_QUALITY_STORIES,
            Settings.BEST_QUALITY_STORY_POSTS,
            Settings.ULTRA_LITE,
            Settings.ULTRA_LITE_BUTTON,
            Settings.SAVE_DOWNLOADS,
            Settings.SAVE_RESTRICTED_DOWNLOADS,
            Settings.SAVE_TIMED_MEDIA,
            Settings.SAVE_SECRET_CHATS,
            Settings.STORAGE_FOLDER,
            Settings.PLUS_STORAGE_ROWS,
            Settings.FILE_ICONS,
            Settings.FILE_TYPES,
            Settings.KNOWN_FILES,
            Settings.SAME_NAME_FILES,
            Settings.ASK_BEFORE_GIF,
            Settings.ASK_BEFORE_VOICE_VIDEO,
            Settings.ASK_BEFORE_ROUND_VIDEO,
            Settings.ASK_BEFORE_MESSAGE,
            Settings.ASK_BEFORE_CALL,
            Settings.ASK_BEFORE_JOIN,
            Settings.HIDE_RECORD_BUTTON,
            Settings.RECORD_VOICE_ONLY,
            Settings.RECORD_ROUND_ONLY,
            Settings.SEND_SILENTLY,
            Settings.ASK_BEFORE_COMMAND,
            Settings.MESSAGE_MENU_COPY_PHOTO,
            Settings.MESSAGE_MENU_DETAILS,
            Settings.MESSAGE_MENU_QUICK_FORWARD,
            Settings.MESSAGE_MENU_COPY_PROTECTED,
            Settings.MESSAGE_MENU_SAVE_PROTECTED,
            Settings.MESSAGE_MENU_FORWARD_COPY,
            Settings.ALLOW_SCREENSHOTS,
            Settings.SECRET_CHAT_SCREENSHOTS,
            Settings.TIMED_MEDIA_SCREENSHOTS,
            Settings.MESSAGE_MENU_FAST_FORWARD,
            Settings.MESSAGE_MENU_FORWARD_SAVED,
            Settings.MESSAGE_MENU_SAVE_COVER,
            Settings.MESSAGE_MENU_SAVE_ART,
            Settings.MESSAGE_MENU_CLEAR_CACHE,
            Settings.MESSAGE_MENU_HIDE,
            Settings.MESSAGE_MENU_PLAIN_FORWARD,
            Settings.MESSAGE_MENU_DELETE_FOR_THEM,
            Settings.MESSAGE_MENU_BOOKMARKS,
            Settings.MESSAGE_MENU_REMIND,
            Settings.MESSAGE_MENU_HISTORY,
            Settings.MESSAGE_MENU_EDIT_COPY,
            Settings.MESSAGE_MENU_READ_AS_TEXT,
            Settings.READ_AS_TEXT_SERVICE,
            Settings.LINK_PREVIEW_PHOTO,
            Settings.VIEW_JSON,
            Settings.MESSAGE_MENU_ASSISTANT,
            Settings.MESSAGE_MENU_ASSISTANT_FILES,
            Settings.MESSAGE_MENU_ASSISTANT_UNREAD,
            Settings.MESSAGE_COMBINE,
            Settings.HIDE_PICKED,
            Settings.MESSAGE_MENU_ADD_FILTER,
            Settings.MESSAGE_MENU_RELOAD,
            Settings.MESSAGE_MENU_VIEW_THREAD,
            Settings.CHAT_SEARCH_BUTTON,
            Settings.CHAT_MEDIA_BUTTON,
            Settings.MESSAGE_MENU_GROUP,
            Settings.ALSO_DELETE_CHECKED,
            Settings.DISABLE_ANALYTICS,
            Settings.GHOST_MODE,
            Settings.GHOST_READS,
            Settings.GHOST_STORIES,
            Settings.GHOST_TYPING,
            Settings.GHOST_ONLINE,
            Settings.GHOST_BUTTON,
            Settings.GHOST_READ_AFTER_SEND,
            Settings.GHOST_READS_BUTTON,
            Settings.GHOST_CHATS,
            Settings.FAKE_TYPING,
            Settings.RECEIVE_ONLY,
            Settings.POWER_OFF_ACCOUNTS,
            Settings.INSTANT_LOCK,
            Settings.QUIET_SIGN_UP,
            Settings.CLEAN_SENT_PHOTOS,
            Settings.DISABLE_CALL_DEBUG,
            Settings.RECORD_CALLS,
            Settings.RECORD_CALL_BUTTON,
            Settings.RECORD_CALLS_NOTIFY,
            Settings.CALL_VOICE_CHANGER,
            Settings.RECORD_CALLS_OPUS,
            Settings.RECORD_CALLS_VIDEO,
            Settings.DISABLE_DRAFT_PREVIEWS,
            Settings.LOCAL_DRAFTS,
            Settings.LOCAL_SEARCH,
            Settings.ADVANCED_SEARCH,
            Settings.LINK_PREVIEW_RULES,
            Settings.GALLERY_CAMERA_ON_TAP,
            Settings.OPEN_EXTERNAL_LINKS,
            Settings.MINI_APP_LOCATION_OFF,
            Settings.SKIP_LINK_CONFIRM,
            Settings.INSTANT_VIEW_LINKS,
            Settings.STRIP_LINK_TRACKING,
            Settings.SKIP_AUTOLOGIN,
            Settings.STRIP_LINK_COPY_PASTE,
            Settings.CLEAN_SENT_LINKS,
            Settings.CLEARURLS_RULES,
            Settings.UNWRAP_REDIRECTS,
            Settings.DISABLE_UPDATE_CHECKS,
            Settings.REPAIR_FIREBASE_PUSH,
            Settings.KEEP_ALIVE_RUNNING,
            Settings.SUPPRESS_SCREENSHOT_NOTIFICATION,
            Settings.HIDE_FROM_SCREENSHOTS,
            Settings.BYPASS_CHANNEL_RESTRICTIONS,
            Settings.OPEN_RESTRICTED_CHATS,
            Settings.BYPASS_INTEGRITY_CHECK,
            Settings.AUTO_FORWARDING,
            Settings.CROP_GUARD,
            Settings.CAPTION_ORDER,
            Settings.PROXY_MENU,
            Settings.DND_MENU,
            Settings.SIGN_IN_PROXY,
            Settings.VPN_PROXY_OFF,
            Settings.PROXY_CHECK_ALL,
            Settings.MY_MESSAGES,
            Settings.ADMIN_TOOLS,
            Settings.BOT_TOPICS,
            Settings.FIRST_MESSAGE,
            Settings.DELETE_MY_MESSAGES,
            Settings.TEXT_DIRECTION));

    /**
     * The text a file carries besides the switches: the message filters, each list as a JSON array
     * of its lines. A build from before them counts these names as unknown and leaves them out.
     */
    static final List<StringSetting> FILTER_LISTS = Collections.unmodifiableList(Arrays.asList(
            Settings.MESSAGE_FILTERS_GROUPS,
            Settings.MESSAGE_FILTERS_CHANNELS));

    /**
     * The numbers a file carries, each one of a few choices: the sticker size, how many days call
     * recordings stay, the chat list's avatar size, how much the picture behind the lists is
     * dimmed, how many days kept deleted messages stay, the sticker panel's size, the chat list
     * banner's opacity and picture zoom, how far a double tap skips a video, how many recent
     * stickers the panel shows, the cache size limit, both download speed limits and the pitch in calls. A build from before
     * them counts the name as unknown and leaves it out.
     */
    static final List<IntegerSetting> NUMBERS = Arrays.asList(Settings.STICKER_SIZE, Settings.RECORD_CALLS_KEEP_DAYS,
            Settings.CHAT_LIST_AVATAR_SIZE, Settings.LIST_BACKGROUND_DIM, Settings.KEEP_DELETED_DAYS, Settings.STICKER_PANEL_SIZE,
            Settings.CHAT_LIST_BANNER_OPACITY, Settings.CHAT_LIST_BANNER_ZOOM, Settings.VIDEO_SEEK_SECONDS, Settings.RECENT_STICKERS,
            Settings.CACHE_SIZE_LIMIT, Settings.CALL_VOICE_PITCH, Settings.KEEP_EDIT_FILES_MB,
            Settings.KEEP_EDIT_HOURS, Settings.DOWNLOAD_LIMIT_WIFI, Settings.DOWNLOAD_LIMIT_MOBILE);

    /**
     * The short texts a file carries as they're saved: the emoji beside the chat list's title, the
     * gallery folder choice, the translation language, the folder icon pack, the name of Telegram's
     * own folder, the kinds What to copy and Where to keep edits leave out, which calls Record calls saves,
     * whether Telegram connects over IPv4 or IPv6 first,
     * the voice in calls, the font for code, the text shown in place of Telegram's name, the link preview rules, the chats kept after you were removed
     * from them, the chat list banner's choice (never its picture) and the names given on this
     * phone, the ignore list and the stickers and sources picked to hide. A build from before them
     * counts the name as unknown and leaves it out.
     */
    static final List<StringSetting> TEXTS = Arrays.asList(Settings.TITLE_EMOJI, Settings.GALLERY_FOLDER,
            Settings.TRANSLATE_TARGET, Settings.TRANSLATE_TYPED_TARGET, Settings.FOLDER_ICON_PACK, Settings.STORAGE_FOLDER_NAME, Settings.SAVE_KINDS_LEFT_OUT,
            Settings.RECORD_CALLS_WHICH, Settings.CHAT_LIST_TITLE_TEXT, Settings.LINK_PREVIEW_RULE_LIST, Settings.TEXT_REPLACEMENT_LIST,
            Settings.KEPT_REMOVED_CHATS,
            Settings.CHAT_LIST_BANNER, Settings.VOICE_CHANGER, Settings.LOCAL_NAME_LIST, Settings.IGNORED_USERS,
            Settings.PICKED_FILTERS, Settings.IGNORED_IN_GROUPS, Settings.HIDDEN_VOICES, Settings.HIDDEN_PROFILE_PICTURES, Settings.STORAGE_KINDS_LEFT_OUT,
            Settings.REACTION_CHATS_LEFT_OUT,
            Settings.READ_AS_TEXT_LANGUAGE, Settings.CALL_VOICE, Settings.CODE_FONT, Settings.KEEP_EDIT_KINDS_LEFT_OUT,
            Settings.DELETED_MARK, Settings.EDITED_MARK, Settings.IP_FIRST);

    /**
     * The longest text a file may hold. The longest this class writes is a full ignore list for
     * groups: 200 group:person pairs of supergroup and person IDs, about 5,200 characters.
     */
    static final int MAX_TEXT_CHARS = 8 * 1024;

    /**
     * Bounds for the parser, well past anything this class writes, so a file built to be
     * expensive to read is refused before it is.
     */
    private static final SettingsJson.Limits LIMITS = new SettingsJson.Limits(8, 1024, MAX_TEXT_CHARS, 256, MAX_BYTES);

    /** Written by some editors at the start of a UTF-8 file. It isn't part of the JSON. */
    private static final String BYTE_ORDER_MARK = String.valueOf((char) 0xFEFF);

    private SettingsBackup() {
    }

    /**
     * Why a file was refused. Each one reaches the person as its own sentence: a download that
     * stopped halfway, a file from a newer HushTelegram and a photo picked by mistake call for
     * different things.
     */
    public enum Reason {
        /** Larger than any settings file. */
        SIZE,
        /** Not UTF-8 text at all. */
        ENCODING,
        /** Text that isn't one JSON object, which is what a part-finished download is. */
        DAMAGED,
        /** A name given twice in one object, so which of its values was meant can't be told. */
        DUPLICATE,
        /** JSON, but not a HushTelegram settings file, or one whose version isn't a version. */
        FORMAT,
        /** A settings file from a newer HushTelegram, in a shape this build doesn't know. */
        SCHEMA,
        /**
         * A switch whose value isn't true or false, a size that isn't one of its choices, a
         * filter list that isn't a short list of short lines, or title text the title can't show.
         */
        VALUE,
        /** The file couldn't be opened or read to the end. */
        UNREADABLE
    }

    /** A file refused before anything was written. */
    public static final class Rejected extends Exception {
        public final Reason reason;

        Rejected(Reason reason, String message) {
            super(message);
            this.reason = reason;
        }
    }

    /** A write that failed. Whether the switches are all back as they were is known and said. */
    public static final class ApplyFailed extends Exception {
        public final boolean rolledBack;

        ApplyFailed(boolean rolledBack, Throwable cause) {
            super(cause.getClass().getSimpleName(), cause);
            this.rolledBack = rolledBack;
        }
    }

    /** What a file says: a value for each switch and list it names, and how many other names it holds. */
    public static final class Snapshot {
        private static final String SWITCHES = "switches";
        private static final String LISTS = "lists";
        private static final String NUMBER_VALUES = "numbers";
        private static final String TEXT_VALUES = "texts";
        private static final String UNKNOWN = "unknown";
        private static final String BOOKMARK_VALUES = "bookmarks";

        /** In {@link #ALLOWLIST} order, and only the switches the file named. */
        final Map<BooleanSetting, Boolean> values;
        /** In {@link #FILTER_LISTS} order, each one's lines as they're saved, and only the lists the file named. */
        final Map<StringSetting, String> lists;
        /** In {@link #NUMBERS} order, and only the numbers the file named. */
        final Map<IntegerSetting, Integer> numbers;
        /** In {@link #TEXTS} order, and only the texts the file named. */
        final Map<StringSetting, String> texts;
        /** Names the file holds that aren't settings this build knows. They're left out. */
        final int unknown;
        /** The file's bookmarks as the list saves them, or null when it carries none. They join the phone's own. */
        @Nullable final String bookmarks;

        Snapshot(Map<BooleanSetting, Boolean> values, Map<StringSetting, String> lists,
                 Map<IntegerSetting, Integer> numbers, Map<StringSetting, String> texts, int unknown) {
            this(values, lists, numbers, texts, unknown, null);
        }

        Snapshot(Map<BooleanSetting, Boolean> values, Map<StringSetting, String> lists,
                 Map<IntegerSetting, Integer> numbers, Map<StringSetting, String> texts, int unknown,
                 @Nullable String bookmarks) {
            this.values = Collections.unmodifiableMap(values);
            this.lists = Collections.unmodifiableMap(lists);
            this.numbers = Collections.unmodifiableMap(numbers);
            this.texts = Collections.unmodifiableMap(texts);
            this.unknown = unknown;
            this.bookmarks = bookmarks;
        }

        /**
         * The switches whose saved value this file changes. Saved, not what a paused Telegram is
         * answered: a file holds what the person chose.
         */
        Map<Setting<?>, Object> changes() {
            Map<Setting<?>, Object> changes = new LinkedHashMap<>();
            for (Map.Entry<BooleanSetting, Boolean> entry : values.entrySet()) {
                if (!entry.getValue().equals(entry.getKey().savedValue())) {
                    changes.put(entry.getKey(), entry.getValue());
                }
            }
            for (Map.Entry<StringSetting, String> entry : lists.entrySet()) {
                if (!entry.getValue().equals(entry.getKey().savedValue())) {
                    changes.put(entry.getKey(), entry.getValue());
                }
            }
            for (Map.Entry<IntegerSetting, Integer> entry : numbers.entrySet()) {
                if (!entry.getValue().equals(entry.getKey().savedValue())) {
                    changes.put(entry.getKey(), entry.getValue());
                }
            }
            for (Map.Entry<StringSetting, String> entry : texts.entrySet()) {
                if (!entry.getValue().equals(entry.getKey().savedValue())) {
                    changes.put(entry.getKey(), entry.getValue());
                }
            }
            if (bookmarks != null) {
                // Added to the phone's bookmarks, never in place of them.
                String saved = Settings.BOOKMARKS.savedValue();
                String merged = Bookmarks.merged(saved, bookmarks);
                if (!merged.equals(saved)) changes.put(Settings.BOOKMARKS, merged);
            }
            keepAWayIn(changes);
            return changes;
        }

        /**
         * A file can't turn every way into these settings off, the same as the screen can't (#29).
         * When it would, the row on Telegram's Settings page stays on, so its switch shows what the
         * app does.
         */
        private static void keepAWayIn(Map<Setting<?>, Object> changes) {
            for (BooleanSetting way : SettingsRoutes.all()) {
                Object value = changes.containsKey(way) ? changes.get(way) : way.savedValue();
                if (Boolean.TRUE.equals(value)) return;
            }
            if (SettingsRoutes.SETTINGS_ROW.savedValue()) changes.remove(SettingsRoutes.SETTINGS_ROW);
            else changes.put(SettingsRoutes.SETTINGS_ROW, Boolean.TRUE);
        }

        /** How many switches this file changes, the number the preview and the toast give. */
        int switchChanges() {
            int count = 0;
            for (Setting<?> setting : changes().keySet()) if (setting instanceof BooleanSetting) count++;
            return count;
        }

        /** How many filter lists this file changes. */
        int listChanges() {
            int count = 0;
            for (Setting<?> setting : changes().keySet()) if (FILTER_LISTS.contains(setting)) count++;
            return count;
        }

        /** Whether this file changes the sticker size. */
        boolean sizeChanges() {
            return changes().containsKey(Settings.STICKER_SIZE);
        }

        /** Whether this file changes the text beside the chat list's title. */
        boolean titleEmojiChanges() {
            return changes().containsKey(Settings.TITLE_EMOJI);
        }

        /** Whether this file changes where Save to gallery puts photos and videos. */
        boolean galleryFolderChanges() {
            return changes().containsKey(Settings.GALLERY_FOLDER);
        }

        /** Whether this file changes the folder Telegram's own files move to. */
        boolean storageFolderNameChanges() {
            return changes().containsKey(Settings.STORAGE_FOLDER_NAME);
        }

        /** Whether this file changes the language the outside translate writes in. */
        boolean translateTargetChanges() {
            return changes().containsKey(Settings.TRANSLATE_TARGET);
        }

        /** For the settings page's saved state, so a preview outlives the page being rebuilt. */
        Bundle toBundle() {
            Bundle switches = new Bundle();
            for (Map.Entry<BooleanSetting, Boolean> entry : values.entrySet()) {
                switches.putBoolean(entry.getKey().key, entry.getValue());
            }
            Bundle texts = new Bundle();
            for (Map.Entry<StringSetting, String> entry : lists.entrySet()) {
                texts.putString(entry.getKey().key, entry.getValue());
            }
            Bundle sizes = new Bundle();
            for (Map.Entry<IntegerSetting, Integer> entry : numbers.entrySet()) {
                sizes.putInt(entry.getKey().key, entry.getValue());
            }
            Bundle shortTexts = new Bundle();
            for (Map.Entry<StringSetting, String> entry : this.texts.entrySet()) {
                shortTexts.putString(entry.getKey().key, entry.getValue());
            }
            Bundle state = new Bundle();
            state.putBundle(SWITCHES, switches);
            state.putBundle(LISTS, texts);
            state.putBundle(NUMBER_VALUES, sizes);
            state.putBundle(TEXT_VALUES, shortTexts);
            state.putInt(UNKNOWN, unknown);
            if (bookmarks != null) state.putString(BOOKMARK_VALUES, bookmarks);
            return state;
        }

        /**
         * The snapshot a page saved, or null when there's none or it isn't one. Only switches on
         * the list come back, whatever the bundle holds.
         */
        @Nullable
        @SuppressWarnings("deprecation") // Bundle.get is how a value's type is checked below API 33.
        static Snapshot fromBundle(@Nullable Bundle state) {
            if (state == null) return null;
            Bundle switches = state.getBundle(SWITCHES);
            int unknown = state.getInt(UNKNOWN, -1);
            if (switches == null || unknown < 0) return null;
            Map<BooleanSetting, Boolean> values = new LinkedHashMap<>();
            for (BooleanSetting setting : ALLOWLIST) {
                Object value = switches.get(setting.key);
                if (value instanceof Boolean) values.put(setting, (Boolean) value);
            }
            Map<StringSetting, String> lists = new LinkedHashMap<>();
            Bundle texts = state.getBundle(LISTS);
            if (texts != null) {
                for (StringSetting setting : FILTER_LISTS) {
                    Object value = texts.get(setting.key);
                    if (!(value instanceof String)) continue;
                    List<String> lines = MessageFilters.lines((String) value);
                    if (usable(lines)) lists.put(setting, MessageFilters.join(lines));
                }
            }
            Map<IntegerSetting, Integer> numbers = new LinkedHashMap<>();
            Bundle sizes = state.getBundle(NUMBER_VALUES);
            if (sizes != null) {
                for (IntegerSetting setting : NUMBERS) {
                    Object value = sizes.get(setting.key);
                    if (value instanceof Integer && allowed(setting, (Integer) value)) numbers.put(setting, (Integer) value);
                }
            }
            Map<StringSetting, String> written = new LinkedHashMap<>();
            Bundle shortTexts = state.getBundle(TEXT_VALUES);
            if (shortTexts != null) {
                for (StringSetting setting : TEXTS) {
                    Object value = shortTexts.get(setting.key);
                    if (value instanceof String && allowed(setting, (String) value)) written.put(setting, (String) value);
                }
            }
            Object marks = state.get(BOOKMARK_VALUES);
            String bookmarks = marks instanceof String ? Bookmarks.fromLines(Bookmarks.lines((String) marks)) : null;
            return new Snapshot(values, lists, numbers, written, unknown, bookmarks);
        }
    }

    /**
     * The file for the switches as they're saved now. Saved rather than what a paused Telegram is
     * answered, so exporting while paused keeps what the person chose. A filter list the import
     * would refuse is left out, so the file is always one this build can read back.
     */
    public static String create() throws JSONException {
        JSONObject switches = new JSONObject();
        for (BooleanSetting setting : ALLOWLIST) {
            switches.put(setting.key, setting.savedValue().booleanValue());
        }
        for (IntegerSetting setting : NUMBERS) {
            switches.put(setting.key, setting.savedValue().intValue());
        }
        for (StringSetting setting : TEXTS) {
            if (!allowed(setting, setting.savedValue())) continue;
            if (setting == Settings.LOCAL_NAME_LIST) switches.put(setting.key, nameLines(setting.savedValue()));
            else switches.put(setting.key, setting.savedValue());
        }
        for (StringSetting setting : FILTER_LISTS) {
            List<String> lines = MessageFilters.lines(setting.savedValue());
            if (usable(lines)) switches.put(setting.key, new JSONArray(lines));
        }
        JSONObject root = new JSONObject()
                .put(FORMAT_NAME, FORMAT)
                .put(SCHEMA_NAME, SCHEMA)
                .put(SETTINGS_NAME, switches);
        String file = root.toString(2);
        List<String> marks = Bookmarks.lines(Settings.BOOKMARKS.savedValue());
        while (!marks.isEmpty()) {
            switches.put(Settings.BOOKMARKS.key, new JSONArray(marks));
            String withMarks = root.toString(2);
            // The oldest bookmarks stay behind before the file grows past what the import reads.
            if (withMarks.getBytes(StandardCharsets.UTF_8).length <= MAX_BYTES) return withMarks;
            marks = marks.subList(0, marks.size() - 1);
        }
        return file;
    }

    /**
     * A file as text, read no further than {@link #MAX_BYTES}, so a huge file or a stream that
     * never ends is refused without being held in memory.
     */
    static String read(@Nullable InputStream input) throws Rejected {
        if (input == null) throw new Rejected(Reason.UNREADABLE, "No stream to read");
        byte[] bytes;
        try (InputStream stream = input; ByteArrayOutputStream buffered = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[8192];
            int count;
            while ((count = stream.read(buffer)) != -1) {
                if (buffered.size() + count > MAX_BYTES) {
                    throw new Rejected(Reason.SIZE, "Larger than " + MAX_BYTES + " bytes");
                }
                buffered.write(buffer, 0, count);
            }
            bytes = buffered.toByteArray();
        } catch (IOException | RuntimeException error) {
            // A provider's stream can fail with a runtime exception as readily as an IOException.
            // The class only: a provider's message can carry the document's name or address.
            throw new Rejected(Reason.UNREADABLE, error.getClass().getSimpleName());
        }
        try {
            return StandardCharsets.UTF_8.newDecoder()
                    .onMalformedInput(CodingErrorAction.REPORT)
                    .onUnmappableCharacter(CodingErrorAction.REPORT)
                    .decode(ByteBuffer.wrap(bytes)).toString();
        } catch (CharacterCodingException error) {
            throw new Rejected(Reason.ENCODING, "Not UTF-8");
        }
    }

    /** What a file's text says, or why it's refused. Nothing is written here. */
    static Snapshot parse(@Nullable String text) throws Rejected {
        if (text == null) throw new Rejected(Reason.UNREADABLE, "No text");
        if (text.getBytes(StandardCharsets.UTF_8).length > MAX_BYTES) {
            throw new Rejected(Reason.SIZE, "Larger than " + MAX_BYTES + " bytes");
        }
        if (text.startsWith(BYTE_ORDER_MARK)) text = text.substring(1);
        JSONObject root;
        try {
            root = SettingsJson.parseObject(text, LIMITS);
        } catch (SettingsJson.DuplicateNameException duplicate) {
            throw new Rejected(Reason.DUPLICATE, "A name appears twice");
        } catch (IOException | JSONException error) {
            // The parser reports a document that simply stops as an IOException, not a
            // JSONException, and a download cut off halfway is exactly that.
            throw new Rejected(Reason.DAMAGED, "Not one JSON object");
        }
        if (!FORMAT.equals(root.opt(FORMAT_NAME))) {
            throw new Rejected(Reason.FORMAT, "Not a HushTelegram settings file");
        }
        // A version is a whole number this build wrote or a later one. A later one is refused
        // rather than read field by field, which could land half of a file this build doesn't
        // understand. Anything else in its place was never written by HushTelegram.
        Object schema = root.opt(SCHEMA_NAME);
        if (!(schema instanceof Integer) || (Integer) schema < 1) {
            throw new Rejected(Reason.FORMAT, "No version number");
        }
        if ((Integer) schema > SCHEMA) {
            throw new Rejected(Reason.SCHEMA, "Version " + schema + " is newer than " + SCHEMA);
        }
        Object settings = root.opt(SETTINGS_NAME);
        if (!(settings instanceof JSONObject)) {
            throw new Rejected(Reason.FORMAT, "No settings");
        }

        int unknown = 0;
        for (Iterator<String> names = root.keys(); names.hasNext(); ) {
            String name = names.next();
            if (!FORMAT_NAME.equals(name) && !SCHEMA_NAME.equals(name) && !SETTINGS_NAME.equals(name)) {
                unknown++;
            }
        }
        Map<String, BooleanSetting> known = new HashMap<>();
        for (BooleanSetting setting : ALLOWLIST) known.put(setting.key, setting);
        Map<String, StringSetting> knownLists = new HashMap<>();
        for (StringSetting setting : FILTER_LISTS) knownLists.put(setting.key, setting);
        Map<String, IntegerSetting> knownNumbers = new HashMap<>();
        for (IntegerSetting setting : NUMBERS) knownNumbers.put(setting.key, setting);
        Map<String, StringSetting> knownTexts = new HashMap<>();
        for (StringSetting setting : TEXTS) knownTexts.put(setting.key, setting);
        Map<BooleanSetting, Boolean> found = new HashMap<>();
        Map<StringSetting, String> foundLists = new HashMap<>();
        Map<IntegerSetting, Integer> foundNumbers = new HashMap<>();
        Map<StringSetting, String> foundTexts = new HashMap<>();
        String bookmarks = null;
        JSONObject values = (JSONObject) settings;
        for (Iterator<String> names = values.keys(); names.hasNext(); ) {
            String name = names.next();
            if (Settings.BOOKMARKS.key.equals(name)) {
                bookmarks = bookmarkList(values.opt(name));
                continue;
            }
            StringSetting list = knownLists.get(name);
            if (list != null) {
                foundLists.put(list, filterList(name, values.opt(name)));
                continue;
            }
            IntegerSetting number = knownNumbers.get(name);
            if (number != null) {
                Object value = values.opt(name);
                if (!(value instanceof Integer) || !allowed(number, (Integer) value)) {
                    throw new Rejected(Reason.VALUE, "Not one of its choices: " + name);
                }
                foundNumbers.put(number, (Integer) value);
                continue;
            }
            StringSetting shortText = knownTexts.get(name);
            if (shortText == Settings.LOCAL_NAME_LIST) {
                foundTexts.put(shortText, nameList(values.opt(name)));
                continue;
            }
            if (shortText != null) {
                Object value = values.opt(name);
                if (!(value instanceof String) || !allowed(shortText, (String) value)) {
                    throw new Rejected(Reason.VALUE, "Not a value its row would save: " + name);
                }
                foundTexts.put(shortText, (String) value);
                continue;
            }
            BooleanSetting setting = known.get(name);
            if (setting == null) {
                // A name this build doesn't know, Pause and the debug settings included: left
                // out and counted, so the preview can say so.
                unknown++;
                continue;
            }
            Object value = values.opt(name);
            if (!(value instanceof Boolean)) {
                throw new Rejected(Reason.VALUE, "Not true or false: " + name);
            }
            found.put(setting, (Boolean) value);
        }
        Map<BooleanSetting, Boolean> ordered = new LinkedHashMap<>();
        for (BooleanSetting setting : ALLOWLIST) {
            Boolean value = found.get(setting);
            if (value != null) ordered.put(setting, value);
        }
        Map<StringSetting, String> orderedLists = new LinkedHashMap<>();
        for (StringSetting setting : FILTER_LISTS) {
            String value = foundLists.get(setting);
            if (value != null) orderedLists.put(setting, value);
        }
        Map<IntegerSetting, Integer> orderedNumbers = new LinkedHashMap<>();
        for (IntegerSetting setting : NUMBERS) {
            Integer value = foundNumbers.get(setting);
            if (value != null) orderedNumbers.put(setting, value);
        }
        Map<StringSetting, String> orderedTexts = new LinkedHashMap<>();
        for (StringSetting setting : TEXTS) {
            String value = foundTexts.get(setting);
            if (value != null) orderedTexts.put(setting, value);
        }
        return new Snapshot(ordered, orderedLists, orderedNumbers, orderedTexts, unknown, bookmarks);
    }

    /** A file's bookmarks as the list saves them, from its array of lines; anything else is refused. */
    private static String bookmarkList(Object value) throws Rejected {
        if (!(value instanceof JSONArray) || ((JSONArray) value).length() > Bookmarks.MAX) {
            throw new Rejected(Reason.VALUE, "Not a list of bookmarks");
        }
        JSONArray array = (JSONArray) value;
        List<String> lines = new ArrayList<>();
        for (int i = 0; i < array.length(); i++) {
            Object line = array.opt(i);
            if (!(line instanceof String)) throw new Rejected(Reason.VALUE, "Not a list of bookmarks");
            lines.add((String) line);
        }
        String saved = Bookmarks.fromLines(lines);
        if (saved == null) throw new Rejected(Reason.VALUE, "Not a list of bookmarks");
        return saved;
    }

    /**
     * The names given on this phone as a file holds them: one string a line, since the whole list
     * can run past the longest string {@link #LIMITS} lets a file hold (#104).
     */
    private static JSONArray nameLines(String text) {
        JSONArray lines = new JSONArray();
        if (!text.isEmpty()) {
            for (String line : text.split("\n", -1)) lines.put(line);
        }
        return lines;
    }

    /** A file's names as Rename on this phone saves them, from its array of lines; anything else is refused. */
    private static String nameList(Object value) throws Rejected {
        if (!(value instanceof JSONArray) || ((JSONArray) value).length() > LocalNames.MAX_NAMES) {
            throw new Rejected(Reason.VALUE, "Not a list of names");
        }
        JSONArray array = (JSONArray) value;
        StringBuilder text = new StringBuilder();
        for (int i = 0; i < array.length(); i++) {
            Object line = array.opt(i);
            if (!(line instanceof String) || ((String) line).indexOf('\n') >= 0) {
                throw new Rejected(Reason.VALUE, "Not a list of names");
            }
            if (i > 0) text.append('\n');
            text.append((String) line);
        }
        String saved = text.toString();
        if (!LocalNames.allowed(saved)) throw new Rejected(Reason.VALUE, "Not a list of names");
        return saved;
    }

    /** Whether a number is one of its setting's choices. */
    static boolean allowed(IntegerSetting setting, int value) {
        if (setting == Settings.RECORD_CALLS_KEEP_DAYS) return HushTelegramPreferenceFragment.RECORD_KEEP_DAYS.contains(value);
        if (setting == Settings.KEEP_DELETED_DAYS) return KeepDeleted.DAYS.contains(value);
        if (setting == Settings.KEEP_EDIT_FILES_MB) return KeepEdits.FILES_MB.contains(value);
        if (setting == Settings.KEEP_EDIT_HOURS) return KeepEdits.HOURS.contains(value);
        if (setting == Settings.CHAT_LIST_AVATAR_SIZE) return ChatListAvatar.percent(value) == value;
        if (setting == Settings.LIST_BACKGROUND_DIM) return ListBackground.dimOffered(value);
        if (setting == Settings.STICKER_PANEL_SIZE) return StickerPanel.choice(value) == value;
        if (setting == Settings.RECENT_STICKERS) return RecentStickers.choice(value) == value;
        if (setting == Settings.CACHE_SIZE_LIMIT) return CacheLimit.choice(value) == value;
        if (setting == Settings.DOWNLOAD_LIMIT_WIFI || setting == Settings.DOWNLOAD_LIMIT_MOBILE) return SpeedLimit.choice(value) == value;
        if (setting == Settings.CHAT_LIST_BANNER_OPACITY) return ChatListBanner.opacityOffered(value);
        if (setting == Settings.CHAT_LIST_BANNER_ZOOM) return ChatListBanner.zoomOffered(value);
        if (setting == Settings.VIDEO_SEEK_SECONDS) return VideoSeek.CHOICES.contains(value);
        if (setting == Settings.CALL_VOICE_PITCH) return value >= CallVoice.LOWEST && value <= CallVoice.HIGHEST;
        return setting == Settings.STICKER_SIZE && StickerSize.percent(value) == value;
    }

    /** Whether a short text is one its setting's row would save: clean and short enough, or one of the choices. */
    static boolean allowed(StringSetting setting, String value) {
        if (setting == Settings.GALLERY_FOLDER) return GalleryFolder.allowed(value);
        if (setting == Settings.TRANSLATE_TARGET || setting == Settings.TRANSLATE_TYPED_TARGET) return TranslateTarget.allowed(value);
        if (setting == Settings.READ_AS_TEXT_LANGUAGE) return VoiceText.languageAllowed(value);
        if (setting == Settings.STORAGE_FOLDER_NAME) return StorageFolder.allowedName(value);
        if (setting == Settings.FOLDER_ICON_PACK) return FolderIcons.allowed(value);
        if (setting == Settings.CODE_FONT) return SystemFont.CODE_FONTS.contains(value);
        if (setting == Settings.SAVE_KINDS_LEFT_OUT) return SaveDownloads.allowedLeftOut(value);
        if (setting == Settings.KEEP_EDIT_KINDS_LEFT_OUT) return KeepEdits.allowedLeftOut(value);
        if (setting == Settings.STORAGE_KINDS_LEFT_OUT) return StorageFolder.allowedKindsLeftOut(value);
        if (setting == Settings.REACTION_CHATS_LEFT_OUT) return ReactionChats.allowedLeftOut(value);
        if (setting == Settings.RECORD_CALLS_WHICH) return HushTelegramPreferenceFragment.recordScopes().contains(value);
        if (setting == Settings.IP_FIRST) return IpFirst.CHOICES.contains(value);
        if (setting == Settings.CHAT_LIST_TITLE_TEXT) return TitleEmoji.titleAllowed(value);
        if (setting == Settings.DELETED_MARK || setting == Settings.EDITED_MARK) return KeptLook.allowed(value);
        if (setting == Settings.LINK_PREVIEW_RULE_LIST) return LinkPreviewRules.allowed(value);
        if (setting == Settings.TEXT_REPLACEMENT_LIST) return TextReplacements.allowed(value);
        if (setting == Settings.KEPT_REMOVED_CHATS) return KeepRemoved.allowed(value);
        if (setting == Settings.CHAT_LIST_BANNER) return ChatListBanner.allowed(value);
        if (setting == Settings.VOICE_CHANGER) return VoiceChanger.PRESETS.contains(value);
        if (setting == Settings.CALL_VOICE) return CallVoice.voices().contains(value);
        if (setting == Settings.LOCAL_NAME_LIST) return LocalNames.allowed(value);
        if (setting == Settings.IGNORED_USERS) return IgnoredUsers.allowed(value);
        if (setting == Settings.IGNORED_IN_GROUPS) return IgnoredUsers.allowedInGroups(value);
        if (setting == Settings.HIDDEN_VOICES) return IgnoredUsers.allowedInGroups(value);
        if (setting == Settings.HIDDEN_PROFILE_PICTURES) return HiddenPhotos.allowed(value);
        if (setting == Settings.PICKED_FILTERS) return PickedFilters.allowed(value);
        return setting == Settings.TITLE_EMOJI && TitleEmoji.allowed(value);
    }

    /**
     * A filter list as it's saved, from its array of lines. Anything but an array of at most
     * {@link MessageFilters#MAX_FILTERS} strings, each one line of at most
     * {@link MessageFilters#MAX_FILTER_CHARS} characters, and no larger written out than
     * {@link MessageFilters#MAX_LIST_BYTES}, is refused. A line that isn't a filter that works,
     * such as an expression edited by hand, is kept: the editor shows it and the chat leaves it out.
     */
    private static String filterList(String name, Object value) throws Rejected {
        if (!(value instanceof JSONArray) || ((JSONArray) value).length() > MessageFilters.MAX_FILTERS) {
            throw new Rejected(Reason.VALUE, "Not a list of filters: " + name);
        }
        JSONArray array = (JSONArray) value;
        List<String> lines = new ArrayList<>();
        for (int i = 0; i < array.length(); i++) {
            Object line = array.opt(i);
            if (!(line instanceof String) || ((String) line).indexOf('\n') >= 0 || ((String) line).indexOf('\r') >= 0) {
                throw new Rejected(Reason.VALUE, "Not a list of filters: " + name);
            }
            lines.add((String) line);
        }
        List<String> saved = MessageFilters.lines(MessageFilters.join(lines));
        if (!usable(saved)) throw new Rejected(Reason.VALUE, "Not a list of filters: " + name);
        return MessageFilters.join(saved);
    }

    /**
     * Lines a list can hold: not too many, none too long or holding a line break, and small enough
     * written out that a file carrying it is one the import takes.
     */
    static boolean usable(List<String> lines) {
        if (lines.size() > MessageFilters.MAX_FILTERS) return false;
        for (String line : lines) {
            if (line.length() > MessageFilters.MAX_FILTER_CHARS || line.indexOf('\r') >= 0) return false;
        }
        return MessageFilters.fits(lines);
    }

    /**
     * Writes the switches a file changes, all of them in one preference commit. A switch the file
     * doesn't name is left as it is.
     *
     * @return how many switches changed.
     * @throws ApplyFailed when the commit failed. {@link Setting#saveAll} puts the switches
     *                     back, live and stored; {@link ApplyFailed#rolledBack} says whether that
     *                     worked for every one of them.
     */
    static int apply(Snapshot snapshot) throws ApplyFailed {
        Map<Setting<?>, Object> changes = snapshot.changes();
        if (changes.isEmpty()) return 0;
        try {
            Setting.saveAll(changes);
            // What the switch's row does as it goes off. A file skips the row, and the translator
            // would otherwise only notice at the next message drawn, after a second file might
            // have turned it back on.
            if (Boolean.FALSE.equals(changes.get(Settings.OUTSIDE_TRANSLATE))) OutsideTranslate.forgetChats();
            // What the Data Saver row does once saved, so Telegram's download queue follows now.
            if (changes.containsKey(Settings.DATA_SAVER_DOWNLOADS)) DataSaverDownloads.switched();
            if (changes.containsKey(Settings.ULTRA_LITE)) UltraLite.switched();
            followRows(changes);
            return changes.size();
        } catch (Setting.BatchFailed failed) {
            throw new ApplyFailed(failed.restored, failed);
        } catch (IOException | RuntimeException refused) {
            // Refused before anything was written.
            throw new ApplyFailed(true, refused);
        }
    }

    /**
     * What each switch's own row sets off once it's saved, for the ones a file changed: the chat
     * list sorted and counted again, the folder tabs and chat pictures drawn again, Do Not Disturb
     * starting off, and the VPN proxy switch, Keep-Alive Service, powered off accounts, the home
     * screen shortcut and the IPv4 or IPv6 choice followed now rather than at the next restart.
     * Each is handed to the main thread, where the row runs it, so nothing here can throw after
     * the write.
     */
    private static void followRows(Map<Setting<?>, Object> changes) {
        if (changes.containsKey(Settings.HIDE_SPONSORED_PROXY) || changes.containsKey(Settings.HIDE_FOLDER_COUNTERS)
                || changes.containsKey(Settings.HIDDEN_CHATS) || changes.containsKey(Settings.SORT_BY_DATE)
                || changes.containsKey(Settings.SORT_OLDEST_FIRST)) {
            Utils.runOnMainThread(HiddenChats::refreshAll);
        }
        if (changes.containsKey(Settings.FIT_ALL_TABS)) Utils.runOnMainThread(TabFit::refreshAll);
        if (changes.containsKey(Settings.FOLDER_TABS_BOTTOM)) Utils.runOnMainThread(BottomFolderTabs::refreshAll);
        if (changes.containsKey(Settings.CHAT_LIST_AVATAR) || changes.containsKey(Settings.CHAT_LIST_AVATAR_SIZE)) {
            Utils.runOnMainThread(ChatListAvatar::resizeAll);
        }
        if (changes.containsKey(Settings.DND_MENU)) Utils.runOnMainThread(DoNotDisturb::switched);
        if (changes.containsKey(Settings.VPN_PROXY_OFF)) Utils.runOnMainThread(VpnProxy::switched);
        if (changes.containsKey(Settings.KEEP_ALIVE_RUNNING)) Utils.runOnMainThread(KeepAlive::switched);
        if (changes.containsKey(Settings.POWER_OFF_ACCOUNTS)) {
            boolean on = Boolean.TRUE.equals(changes.get(Settings.POWER_OFF_ACCOUNTS));
            Utils.runOnMainThread(() -> AccountGuard.masterChanged(on));
        }
        if (changes.containsKey(SettingsRoutes.SHORTCUT)) {
            Utils.runOnMainThread(() -> SettingsEntry.syncShortcut(Utils.getContext()));
        }
        if (changes.containsKey(Settings.IP_FIRST)) IpFirst.changed();
    }
}
