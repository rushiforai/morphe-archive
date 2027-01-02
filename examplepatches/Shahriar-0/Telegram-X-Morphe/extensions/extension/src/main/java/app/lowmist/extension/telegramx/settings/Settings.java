package app.lowmist.extension.telegramx.settings;

import static java.lang.Boolean.FALSE;
import static java.lang.Boolean.TRUE;

import static app.morphe.extension.shared.settings.Setting.parent;

import app.morphe.extension.shared.settings.BooleanSetting;
import app.morphe.extension.shared.settings.IntegerSetting;
import app.morphe.extension.shared.settings.StringSetting;

/**
 * The settings of all patches. The texts are declared by the patch that uses the setting.
 * <p>
 * A setting is on by default if it fixes or removes something that nobody wants. It is off by default if it
 * changes how Telegram X looks or works, or what others see.
 * <p>
 * The last parameter is if the app must restart. That is needed if the app only asks for something once.
 */
public final class Settings {
    // Chats
    public static final BooleanSetting HIDE_SPONSORED_MESSAGES = new BooleanSetting("lowmist_hide_sponsored_messages", TRUE);
    public static final BooleanSetting HIDE_PROXY_SPONSOR = new BooleanSetting("lowmist_hide_proxy_sponsor", TRUE, true);
    public static final BooleanSetting HIDE_BIRTHDAY_SUGGESTION = new BooleanSetting("lowmist_hide_birthday_suggestion", TRUE, true);
    public static final BooleanSetting HIDE_SIMILAR_CHATS = new BooleanSetting("lowmist_hide_similar_chats", FALSE);
    public static final BooleanSetting HIDE_PINNED_MESSAGES = new BooleanSetting("lowmist_hide_pinned_messages", FALSE);
    public static final BooleanSetting HIDE_FOLDER_COUNTERS = new BooleanSetting("lowmist_hide_folder_counters", FALSE, true);
    public static final BooleanSetting KEEP_DELETED_MESSAGES = new BooleanSetting("lowmist_keep_deleted_messages", FALSE);
    public static final BooleanSetting REVEAL_SPOILERS = new BooleanSetting("lowmist_reveal_spoilers", FALSE, true);
    public static final BooleanSetting PLAY_ONE_VOICE_MESSAGE = new BooleanSetting("lowmist_play_one_voice_message", FALSE);
    public static final BooleanSetting HIDE_REACTION_EFFECTS = new BooleanSetting("lowmist_hide_reaction_effects", FALSE);
    public static final BooleanSetting HIDE_SEND_AS = new BooleanSetting("lowmist_hide_send_as", FALSE, true);
    public static final BooleanSetting HIDE_CHANNEL_BUTTON = new BooleanSetting("lowmist_hide_channel_button", FALSE);
    public static final BooleanSetting MESSAGE_SECONDS = new BooleanSetting("lowmist_message_seconds", FALSE, true);
    public static final IntegerSetting STICKER_SIZE = new IntegerSetting("lowmist_sticker_size", 100, true);
    public static final BooleanSetting HIDE_STICKER_TIME = new BooleanSetting("lowmist_hide_sticker_time", FALSE);

    // Archive
    public static final BooleanSetting HIDE_ARCHIVE_ROW = new BooleanSetting("lowmist_hide_archive_row", FALSE, true);
    public static final BooleanSetting KEEP_ARCHIVED = new BooleanSetting("lowmist_keep_archived", FALSE, true);
    public static final BooleanSetting ARCHIVE_CONTACTS = new BooleanSetting("lowmist_archive_contacts", FALSE);
    public static final BooleanSetting ARCHIVE_NON_CONTACTS = new BooleanSetting("lowmist_archive_non_contacts", FALSE);
    public static final BooleanSetting ARCHIVE_BOTS = new BooleanSetting("lowmist_archive_bots", FALSE);
    public static final BooleanSetting ARCHIVE_GROUPS = new BooleanSetting("lowmist_archive_groups", FALSE);
    public static final BooleanSetting ARCHIVE_CHANNELS = new BooleanSetting("lowmist_archive_channels", FALSE);

    // Hiding
    public static final BooleanSetting HIDE_BLOCKED_PEOPLE = new BooleanSetting("lowmist_hide_blocked_people", TRUE, true);

    // Sending
    public static final BooleanSetting CONFIRM_STICKERS = new BooleanSetting("lowmist_confirm_stickers", FALSE);
    public static final BooleanSetting CONFIRM_RECORDINGS = new BooleanSetting("lowmist_confirm_recordings", FALSE);

    // Saving
    public static final BooleanSetting UNLOCK_RESTRICTED_CONTENT = new BooleanSetting("lowmist_unlock_restricted_content", TRUE, true);
    public static final BooleanSetting RELIABLE_FILE_SAVING = new BooleanSetting("lowmist_reliable_file_saving", TRUE);

    // Privacy
    public static final BooleanSetting HIDE_READ_RECEIPTS = new BooleanSetting("lowmist_hide_read_receipts", FALSE);
    public static final BooleanSetting HIDE_TYPING = new BooleanSetting("lowmist_hide_typing", FALSE);
    public static final BooleanSetting STAY_OFFLINE = new BooleanSetting("lowmist_stay_offline", FALSE, true);
    public static final BooleanSetting HIDE_SCREENSHOT_NOTICE = new BooleanSetting("lowmist_hide_screenshot_notice", FALSE);
    public static final BooleanSetting HIDE_LINK_LOOKUPS = new BooleanSetting("lowmist_hide_link_lookups", FALSE);
    public static final BooleanSetting REMOVE_LINK_TRACKING = new BooleanSetting("lowmist_remove_link_tracking", TRUE);
    public static final BooleanSetting HIDE_PHONE_NUMBER = new BooleanSetting("lowmist_hide_phone_number", FALSE, true);

    // Notifications
    public static final BooleanSetting IGNORE_MUTED_MENTIONS = new BooleanSetting("lowmist_ignore_muted_mentions", FALSE);

    // Appearance
    public static final BooleanSetting MONET_THEME = new BooleanSetting("lowmist_monet_theme", FALSE, true);
    public static final BooleanSetting MONET_BLACK_BACKGROUND = new BooleanSetting("lowmist_monet_black_background", FALSE, true, parent(MONET_THEME));

    // App
    public static final BooleanSetting DISABLE_UPDATE_CHECKS = new BooleanSetting("lowmist_disable_update_checks", TRUE, true);
    public static final BooleanSetting DISABLE_HAPTIC_FEEDBACK = new BooleanSetting("lowmist_disable_haptic_feedback", FALSE, true);

    // Not shown as a switch.
    public static final StringSetting CUSTOM_NAMES = new StringSetting("lowmist_custom_names", "");
    public static final StringSetting ARCHIVE_CHOICES = new StringSetting("lowmist_archive_choices", "");
    public static final StringSetting HIDDEN_PEOPLE = new StringSetting("lowmist_hidden_people", "");
    public static final StringSetting HIDDEN_WORDS = new StringSetting("lowmist_hidden_words", "");

    // What the app saves for itself, and is not part of an export.
    public static final StringSetting BLOCKED_PEOPLE = new StringSetting("lowmist_blocked_people", "", false, false);
    public static final StringSetting OPENED_PINNED_MESSAGES = new StringSetting("lowmist_opened_pinned_messages", "", false, false);

    private Settings() {
    }
}
