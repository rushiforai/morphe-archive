package app.hushmessenger.extension;

import android.icu.lang.UCharacter;
import android.icu.lang.UProperty;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.TreeSet;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;

/** Android 12 and later cut a text toast after its second line, so every toast the extension shows has to fit in two. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 36)
public class ToastLengthTest {
    /** About 30 characters fit on a toast line on a Galaxy S22 at the default text size; 28 leaves room for bigger text. */
    private static final int LINE = 28;

    /** Every toast that shows one whole string with nothing filled in. */
    private static final String[] PLAIN = {
        "safe_mode_save_failed", "safe_mode_cleared", "changes_paused", "changes_resumed",
        "font_file_no_picker", "font_file_picker_failed", "font_file_busy", "font_file_finishing", "font_file_unreadable",
        "font_file_not_font", "font_file_wont_load", "font_file_not_saved", "font_file_stopped", "font_file_timeout",
        "font_adjust_failed", "bubble_settings_missing", "export_failed", "choices_file_save_failed", "exported", "choices_file_no_picker",
        "choices_file_saved", "choices_file_changed", "choices_file_timeout", "choices_file_timeout_read",
        "restore_failed", "font_file_set", "font_file_set_off",
        "local_search_open_failed", "call_recording_failed", "copied", "copy_failed", "message_log_set_aside_failed", "message_log_cleared",
        "message_log_clear_failed", "auto_reply_saved_none", "import_empty", "import_invalid", "import_no_choices",
        "import_too_large", "import_zip_too_large", "export_too_large",
        "import_auto_reply_off", "open_help", "no_browser", "page_blocked", "camera_missing", "camera_failed",
        "camera_permission", "gallery_missing", "gallery_failed", "restart_save_failed", "restart_unavailable",
        "text_style_read_only", "text_style_bold_none", "text_style_italic_none", "mark_read_done", "mark_read_nothing",
        "settings_open_failed", "settings_open_instead", "message_log_restored", "message_log_restore_failed",
        "import_same", "save_voice_menu_failed", "copy_transcript_copied", "copy_transcript_failed", "home_header_saved", "home_header_removed", "home_header_remove_failed",
        "home_header_not_picture", "home_header_unreadable", "home_header_not_saved", "home_header_busy", "home_header_timeout",
        "home_header_font_saved", "home_header_font_removed", "home_header_font_remove_failed",
        "special_contacts_tracked", "special_contacts_untracked", "special_contacts_full", "special_contacts_failed", "special_contacts_cleared",
        "chat_preview_taps_gone", StrangerSend.HELD, RemoveContact.DONE, RemoveContact.FAILED, RemoveContact.NOT_SAVED,
        "invisible_buttons_invisible", "invisible_buttons_visible", "invisible_buttons_pick_now", "invisible_buttons_pick_none",
        "theme_accent_saved", "theme_accent_saved_on", "theme_pasted", "theme_pasted_on",
        "own_chat_sounds_saved", "own_chat_sounds_removed", "own_chat_sounds_remove_failed", "own_chat_sounds_not_sound",
        "own_chat_sounds_unreadable", "own_chat_sounds_not_saved", "own_chat_sounds_busy", "own_chat_sounds_timeout",
        "own_chat_sounds_silenced", "own_chat_sounds_silence_failed",
        "app_lock_failed",
        "call_recording_list_deleted", "call_recording_list_gone", "call_recording_list_cant_open", "call_recording_list_cant_delete",
        "emoji_font_saved", "emoji_font_removed", "emoji_font_remove_failed", "emoji_font_no_emoji",
        "scheduled_messages_no_text", "scheduled_messages_too_soon", "scheduled_messages_full", "scheduled_messages_failed",
        "scheduled_messages_cancel_failed", "scheduled_messages_canceled", "scheduled_messages_removed", "scheduled_messages_exact_missing",
        "message_log_space_restored", "message_log_media_delete_failed", "message_log_media_restore_failed",
        "chat_jump_unread_found", "chat_jump_unread_none",
        "page_reset_none",
        "settings_lock_failed", "settings_lock_set", "settings_lock_changed",
        "chat_lock_locked", "chat_lock_unlocked", "chat_lock_failed", "chat_lock_no_screen_lock", "chat_lock_prompt_failed",
        "chat_folders_made", "chat_folders_name_blank", "chat_folders_name_taken", "chat_folders_full", "chat_folders_failed",
        "chat_folders_showing_all",
        "chat_tags_made", "chat_tags_name_blank", "chat_tags_name_taken", "chat_tags_full", "chat_tags_failed",
        "mark_all_read_none", "mark_all_read_failed", "mark_all_read_cleared", "mark_all_read_nothing_counted",
        UnsendPicking.NOTHING, StoryReactions.FAILED, "chats_background_saved", "message_effect_picked_none",
    };

    @Test public void everyToastFitsOnTwoLinesInEveryLanguage() {
        List<String> cut = new ArrayList<>();
        List<String> tags = new ArrayList<>(new TreeSet<>(SettingsTranslations.LOCALES.keySet()));
        tags.add(0, "en-US");
        for (String tag : tags) {
            List<String> here = new ArrayList<>();
            toasts(new SettingsText(Locale.forLanguageTag(tag)), here);
            for (String line : here) cut.add(tag + " " + line);
        }
        assertTrue("Cut after two lines:\n" + String.join("\n", cut), cut.isEmpty());
    }

    private static void toasts(SettingsText words, List<String> cut) {
        for (String key : PLAIN) check(cut, key, words.get(key));
        check(cut, "font_file_too_large", words.get("font_file_too_large", FontFile.MAX_MEGABYTES));
        check(cut, "home_header_too_large", words.get("home_header_too_large", HomeHeaderPicture.MAX_MEGABYTES));
        check(cut, "own_chat_sounds_too_large", words.get("own_chat_sounds_too_large", OwnChatSounds.MAX_MEGABYTES));
        check(cut, "emoji_font_too_large", words.get("emoji_font_too_large", OwnEmojiFont.MAX_MEGABYTES));
        check(cut, "auto_reply_saved", words.get("auto_reply_saved", 12));
        // The longest name a folder can have.
        check(cut, "chat_folders_showing", words.get("chat_folders_showing", "Weekend football friends"));
        check(cut, "chat_folders_deleted", words.get("chat_folders_deleted", "Weekend football friends"));
        // The longest name a tag can have.
        check(cut, "chat_tags_deleted", words.get("chat_tags_deleted", "Weekend football fan"));
        check(cut, "chat_tags_recolored", words.get("chat_tags_recolored", "Weekend football fan"));
        // A chat list loads a few dozen chats at a time, so three figures is more than Mark all as read gets to.
        for (int count : new int[] {1, 3, 148}) {
            check(cut, "mark_all_read_done " + count, words.count("mark_all_read_done", count));
            check(cut, "mark_all_read_here " + count, words.count("mark_all_read_here", count));
        }
        // The log's kept media is held to a few dozen megabytes, so three figures is more than it gets to.
        check(cut, "message_log_space_freed", words.get("message_log_space_freed", words.megabytes(999_900_000L)));
        check(cut, UnsendMore.DONE, words.get(UnsendMore.DONE, 148, 150));
        check(cut, UnsendMore.STOPPED, words.get(UnsendMore.STOPPED, 148, 150));
        check(cut, ForwardSeveral.STEP, words.get(ForwardSeveral.STEP, 148, 150));
        check(cut, ForwardSeveral.STOPPED, words.get(ForwardSeveral.STOPPED, 148, 150));
        check(cut, "call_recording_saved", words.get("call_recording_saved", "Recordings/" + CallRecording.FOLDER));
        check(cut, "save_voice_menu_saved", words.get("save_voice_menu_saved", "Recordings/" + VoiceMessages.FOLDER));
        check(cut, "call_captions_picked", words.get("call_captions_picked", CallCaptions.name("zh-TW")));
        check(cut, "call_captions_picked untranslated", words.get("call_captions_picked", words.get("call_captions_untranslated_choice")));
        check(cut, "call_captions_picked detect", words.get("call_captions_picked", words.get("call_captions_detect")));
        check(cut, "call_captions_downloading_now", words.get("call_captions_downloading_now", CallCaptions.name("zh-TW")));
        check(cut, "invisible_buttons_level", words.get("invisible_buttons_level", words.percent(75)));
        // About the longest day and time the phone writes: weekday, month and day, and a 12-hour time.
        check(cut, "scheduled_messages_saved", words.get("scheduled_messages_saved", "Wed, Dec 31, 11:55 PM"));
        // A restored or lifted pause adds its own sentence to the restore toast.
        for (String paused : new String[] {" " + words.get("changes_paused") + ".", " " + words.get("changes_resumed") + "."}) {
            for (int count : new int[] {1, 12}) check(cut, "imported", words.count("imported", count) + paused);
            check(cut, "imported_partial", words.get("imported_partial", 57, 58) + paused);
            check(cut, "import_none_changed", words.get("import_none_changed") + paused);
        }
        // The choices only match a backup that left the pause as it was, so a match never says the pause lifted.
        check(cut, "import_same", words.get("import_same") + " " + words.get("changes_paused") + ".");
        for (String mode : new String[] {"stock", "chat_heads", "native"})
            check(cut, "bubble_changed " + mode, words.get("bubble_changed", words.base("bubble_" + mode)));
        for (String style : TonePalette.STYLES)
            check(cut, "material_you_style_changed " + style, words.get("material_you_style_changed", words.get("material_you_style_" + style)));
        for (String level : SeeThroughTabBar.LEVELS)
            check(cut, "see_through_tab_bar_picked " + level, words.get("see_through_tab_bar_picked", words.get(SeeThroughTabBar.KEY + "_" + level)));
        for (String mark : NewRowDots.MARKS)
            check(cut, "new_setting_mark_picked " + mark, words.get("new_setting_mark_picked", words.get("new_setting_mark_" + mark)));
        for (String level : StoryRowSize.LEVELS)
            check(cut, "story_row_size_picked " + level, words.get("story_row_size_picked", words.percent(Integer.parseInt(level))));
        for (String name : MessageEffect.NAMES)
            check(cut, "message_effect_picked " + name, words.get("message_effect_picked", words.get(name)));
        for (String level : Settings.THIN_RING_LEVELS)
            check(cut, "thin_story_rings_picked " + level, words.get("thin_story_rings_picked", words.percent(Integer.parseInt(level))));
        for (String wait : AutoReply.WAITS)
            check(cut, "auto_reply_wait_picked " + wait, words.get("auto_reply_wait_picked", words.get(AutoReply.WAIT + "_" + wait)));
        for (String pick : AutoReply.PICKS)
            check(cut, "auto_reply_wait_picked " + pick, words.get("auto_reply_wait_picked", words.get(AutoReply.PICK + "_" + pick)));
        for (String volume : OwnChatSounds.VOLUMES)
            check(cut, "own_chat_sounds_volume_picked " + volume, words.get("own_chat_sounds_volume_picked", words.get(OwnChatSounds.VOLUME + "_" + volume)));
        for (String level : OwnChatSounds.LEVELS)
            check(cut, "own_chat_sounds_level_picked " + level, words.get("own_chat_sounds_level_picked", words.get(OwnChatSounds.LEVEL + "_" + level)));
        for (String bitrate : CallRecordings.BITRATES)
            check(cut, "call_recording_bitrate_picked " + bitrate, words.get("call_recording_bitrate_picked",
                CallRecordings.AUTOMATIC.equals(bitrate) ? words.format("call_recording_bitrate_auto")
                    : words.format("call_recording_bitrate_rate", Integer.parseInt(bitrate))));
        for (String quality : CallRecordings.VIDEO_QUALITIES)
            check(cut, "call_recording_video_quality_picked " + quality, words.get("call_recording_video_quality_picked",
                CallRecordingRow.videoQualityLabel(words, quality)));
        for (String size : TabIcons.SIZES)
            check(cut, "tab_icons_size_picked " + size, words.get("tab_icons_size_picked", words.percent(Integer.parseInt(size))));
        for (String size : BubbleCorners.SIZES)
            check(cut, "square_bubbles_size_picked " + size, words.get("square_bubbles_size_picked", words.format("square_bubbles_size_dp", Integer.parseInt(size))));
        for (String dim : ChatsBackground.DIMS)
            check(cut, "chats_background_dim_picked " + dim, words.get("chats_background_dim_picked", words.percent(Integer.parseInt(dim))));
        // A switch's toast names it the way its row does, so a translated row puts its translated name in the toast.
        for (String[] control : SettingsActivity.CONTROLS) {
            check(cut, "choice_on " + control[0], words.get("choice_on", words.control(control, 1)));
            check(cut, "choice_off " + control[0], words.get("choice_off", words.control(control, 1)));
        }
        // The App tab's own switches toast the same way.
        for (String key : new String[] {SettingsActivity.IN_RECENTS}) {
            check(cut, "choice_on " + key, words.get("choice_on", words.get(key)));
            check(cut, "choice_off " + key, words.get("choice_off", words.get(key)));
        }
    }

    @Test public void theWrapCutsTheToastThePhoneCut() {
        assertEquals(1, lines("Changes paused"));
        assertEquals(2, lines("Hidden. Tap Quick setups section under Your choices."));
        // The S22 showed this one as "Quick setups hidden. Tap Quick / setups section under Your choic...".
        assertEquals(4, lines("Quick setups hidden. Tap Quick setups section under Your choices to show it again."));
        // A word longer than a line breaks inside itself, like a picked font's file name.
        assertEquals(3, lines("Restart Messenger to use NotoSansJP-VariableFont_wght.ttf."));
        assertEquals(2, lines("NotoSansJP-VariableFont_wght.ttf"));
    }

    @Test public void theWrapBreaksThaiAndChineseBetweenLetters() {
        String han = new String(Character.toChars(0x4E00));
        // Chinese puts no spaces between words and each letter takes two places, so 14 fill a line and the 15th starts the next.
        assertEquals(1, lines(repeat(han, 14)));
        assertEquals(2, lines(repeat(han, 15)));
        assertEquals(3, lines(repeat(han, 29)));
        // Thai has no spaces either, and its vowel and tone marks sit on a letter without taking a place of their own.
        String thai = new String(new int[] {0x0E17, 0x0E35, 0x0E48}, 0, 3);
        assertEquals(1, lines(repeat(thai, 28)));
        assertEquals(2, lines(repeat(thai, 29)));
        // A run of them carries on from a Latin word on the same line, and a fullwidth colon is as wide as a letter.
        assertEquals(1, lines("Android " + repeat(han, 10)));
        assertEquals(2, lines("Android " + repeat(han, 11)));
        String colon = new String(Character.toChars(0xFF1A));
        assertEquals(2, lines(repeat(han, 12) + colon + colon + han));
        assertEquals(1, lines(repeat(han, 12) + colon + han));
    }

    private static String repeat(String text, int times) {
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < times; i++) out.append(text);
        return out.toString();
    }

    private static void check(List<String> cut, String key, String message) {
        if (lines(message) > 2) cut.add(key + ": " + message);
    }

    /**
     * Greedy word wrap, the way a toast's text breaks between words, and inside a word too long for a line. Thai and
     * Chinese write words with no space between them, so a run of either breaks between any two letters.
     */
    static int lines(String message) {
        int count = 0, used = 0;
        for (String word : message.trim().split("\\s+")) {
            if (breaksAnywhere(word)) {
                used = used > 0 && used + 1 + width(word.codePointAt(0)) <= LINE ? used + 1 : LINE;
                for (int i = 0; i < word.length(); i += Character.charCount(word.codePointAt(i))) {
                    int w = width(word.codePointAt(i));
                    if (used + w > LINE) {
                        count++;
                        used = 0;
                    }
                    used += w;
                }
                continue;
            }
            int w = width(word);
            if (used > 0 && used + 1 + w <= LINE) used += 1 + w;
            else {
                count += (w - 1) / LINE + 1;
                used = (w - 1) % LINE + 1;
            }
        }
        return count;
    }

    private static boolean breaksAnywhere(String word) {
        for (int i = 0; i < word.length(); i += Character.charCount(word.codePointAt(i))) {
            int c = word.codePointAt(i);
            if (Character.UnicodeScript.of(c) == Character.UnicodeScript.THAI || width(c) == 2) return true;
        }
        return false;
    }

    private static int width(String word) {
        int total = 0;
        for (int i = 0; i < word.length(); i += Character.charCount(word.codePointAt(i))) total += width(word.codePointAt(i));
        return total;
    }

    /** Places a letter takes on a line: none for a mark that sits on the letter before it, two for a wide East Asian one. */
    private static int width(int c) {
        int type = Character.getType(c);
        if (type == Character.NON_SPACING_MARK || type == Character.ENCLOSING_MARK || type == Character.FORMAT) return 0;
        int east = UCharacter.getIntPropertyValue(c, UProperty.EAST_ASIAN_WIDTH);
        return east == UCharacter.EastAsianWidth.WIDE || east == UCharacter.EastAsianWidth.FULLWIDTH ? 2 : 1;
    }
}
