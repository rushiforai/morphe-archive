/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushtumblr.extension.tumblr.settings;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import app.hushtumblr.extension.shared.settings.StringSetting;

/**
 * The settings that hold text rather than on or off. They live apart from {@link Settings}, whose
 * every setting is a switch a settings file carries in its switch section. A file carries these in
 * a text section of their own since version 2 ({@link SettingsBackup#TEXT_ALLOWLIST}), each checked
 * on import by the rule its row saves by. While HushTumblr is paused each answers its default,
 * which leaves Tumblr as it is, or for the long post length goes unread with its switch off.
 */
public final class TextSettings {
    private TextSettings() {}

    /**
     * The words and phrases Hide posts with these words looks for, one a line or split by commas
     * ({@link app.hushtumblr.extension.tumblr.timeline.PostRules}). Read as each page loads.
     */
    public static final StringSetting HIDDEN_WORDS = new StringSetting("hushtumblr_hidden_words", "");
    /** Exceptions use the same whole-word policy and affect only the word filter. */
    public static final StringSetting ALLOWED_WORDS = new StringSetting("hushtumblr_allowed_words", "");

    /**
     * Blog names whose reblogs stay visible when {@link Settings#HIDE_REBLOGS} is on, one a line
     * ({@link app.hushtumblr.extension.tumblr.timeline.PostRules}). Read as each page loads.
     */
    public static final StringSetting REBLOG_ALLOWED_BLOGS = new StringSetting("hushtumblr_reblog_allowed_blogs", "");

    /** The sets {@link Settings#QUICK_TAGS} offers, one a line ({@link TagSets}). Read as the tag screen opens. */
    public static final StringSetting TAG_SETS = new StringSetting("hushtumblr_tag_sets", "");

    /**
     * The name {@link Settings#FILL_READER_NAME} shows for Y/N, one line ({@link
     * app.hushtumblr.extension.tumblr.ui.ReaderName#clean}). Empty leaves Y/N as written.
     */
    public static final StringSetting READER_NAME = new StringSetting("hushtumblr_reader_name", "");

    /**
     * The bottom bar's tabs by their names in Tumblr's tab enum, comma separated, first tab first
     * ({@link app.hushtumblr.extension.tumblr.ui.BottomBarTabs}). Empty keeps Tumblr's order. Read
     * once a run, when Tumblr builds its tab list.
     */
    public static final StringSetting TAB_ORDER = new StringSetting("hushtumblr_tab_order", "", true);

    /**
     * The tab {@link Settings#START_TAB} opens Tumblr on, by its name in Tumblr's tab enum: one of
     * {@link #START_TABS}. Read as the launcher starts Tumblr.
     */
    public static final StringSetting START_TAB_CHOICE = new StringSetting("hushtumblr_start_tab_choice", "Search");
    /** The tabs its row offers, in Tumblr's order. The dashboard is the switch off. */
    public static final List<String> START_TABS = Collections.unmodifiableList(Arrays.asList(
            "Search", "TumblrTV", "Communities", "Notifications", "Account"));

    /**
     * How much of a long post {@link Settings#COLLAPSE_LONG_POSTS} keeps, in lines of post text as
     * {@link app.hushtumblr.extension.tumblr.timeline.LongPosts} estimates them: one of
     * {@link #LONG_POST_SIZES}. Read wherever the switch is.
     */
    public static final StringSetting LONG_POST_SIZE = new StringSetting("hushtumblr_long_post_size", "40");
    /**
     * The lengths its row offers, shortest first: about 5 lines, 10 lines, half a screen, a screen and
     * two screens (#24).
     */
    public static final List<String> LONG_POST_SIZES = Collections.unmodifiableList(Arrays.asList(
            "5", "10", "20", "40", "80"));

    /**
     * The font file chosen for {@link Settings#APP_FONT}, as {@link app.hushtumblr.extension.tumblr.ui.AppFont#install}
     * answered it. Empty means the phone's font. It stays out of a settings file, since the font
     * itself can't travel in one, and an imported switch on the next phone means the phone's font.
     */
    public static final StringSetting APP_FONT_FILE = new StringSetting("hushtumblr_app_font_file", "", true);

    /**
     * The folder saved photos and videos go to, as {@link app.hushtumblr.extension.tumblr.ui.SaveFolder#saved}
     * writes it. Empty means Downloads. It stays out of a settings file, since Android opens a folder
     * to an app on one phone only.
     */
    public static final StringSetting SAVE_FOLDER = new StringSetting("hushtumblr_save_folder", "");

    /**
     * The folder {@link AutoExport} keeps a copy of the settings file in, written the same way as
     * {@link #SAVE_FOLDER}. Empty means auto-export is off. It stays out of a settings file for the
     * same reason: Android opens a folder to an app on one phone only.
     */
    public static final StringSetting AUTO_EXPORT_FOLDER = new StringSetting("hushtumblr_auto_export_folder", "");

    /**
     * How big {@link Settings#TEXT_SIZE} makes Tumblr's text, as a percentage of the phone's font size:
     * one of {@link #TEXT_SIZES}. A change waits for a restart while the switch is on.
     */
    public static final StringSetting TEXT_SIZE_PERCENT = new StringSetting("hushtumblr_text_size_percent", "115", true);
    /** The sizes its row offers, smallest first. 100% is the switch off. */
    public static final List<String> TEXT_SIZES = Collections.unmodifiableList(Arrays.asList(
            "85", "90", "110", "115", "120", "130"));
}
