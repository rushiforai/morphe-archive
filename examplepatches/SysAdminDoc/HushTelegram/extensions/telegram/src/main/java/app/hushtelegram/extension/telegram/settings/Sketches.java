/*
 * Forked from https://github.com/SysAdminDoc/HushThreads at b23e5e6 (GPL-3.0),
 * modified for HushTelegram (Telegram), 2026. HushGram's settings look
 * (https://github.com/SysAdminDoc/HushGram), by way of HushThreads.
 *
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 */
package app.hushtelegram.extension.telegram.settings;

import android.graphics.Color;

import androidx.annotation.Nullable;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

import app.hushtelegram.extension.shared.settings.BooleanSetting;

/**
 * A sketch of what each switch that changes how Telegram looks does, by its setting's key: a plain
 * chat list, chat or profile in quiet shapes, with the part the switch changes in the accent while
 * it's off, and the screen as the switch leaves it while it's on.
 */
final class Sketches {
    /** Draws one screen of a picture, the switch [on] or off. */
    interface Sketch {
        void draw(PicturePair.Pen pen, boolean on);
    }

    private static final Map<String, Sketch> BY_KEY = build();

    private Sketches() {
    }

    /** The sketch for [key]'s row, or null when it has none. */
    @Nullable
    static Sketch of(@Nullable String key) {
        return key == null ? null : BY_KEY.get(key);
    }

    /** Every key with a sketch, in page order. */
    static Iterable<String> keys() {
        return BY_KEY.keySet();
    }

    private static Map<String, Sketch> build() {
        Map<String, Sketch> sketches = new LinkedHashMap<>();
        // Ads
        put(sketches, Settings.HIDE_COMMERCE, Sketches::commerce);
        put(sketches, Settings.HIDE_EMOJI_STATUS, Sketches::emojiStatus);
        put(sketches, Settings.HIDE_PROMOTIONAL_BANNERS, Sketches::promoBanners);
        put(sketches, Settings.HIDE_SPONSORED_PROXY, Sketches::sponsoredProxy);
        put(sketches, Settings.HIDE_POPULAR_APPS, Sketches::popularApps);
        put(sketches, Settings.SEARCH_ONLY_MY_CHATS, Sketches::myChatsSearch);
        // Privacy
        put(sketches, Settings.GHOST_BUTTON, Sketches::ghostButton);
        put(sketches, Settings.GHOST_READS_BUTTON, Sketches::readsButton);
        put(sketches, Settings.RECORD_CALL_BUTTON, Sketches::callRecordButton);
        put(sketches, Settings.ULTRA_LITE, Sketches::ultraLite);
        put(sketches, Settings.ULTRA_LITE_BUTTON, Sketches::ultraLiteButton);
        put(sketches, Settings.HIDE_PHONE_NUMBER, Sketches::phoneNumber);
        // Chat list
        put(sketches, Settings.HIDE_STORIES, Sketches::stories);
        put(sketches, Settings.HIDE_CONTACTS_BLOCK, Sketches::contactsBlock);
        put(sketches, Settings.CHAT_PREVIEW_BUTTONS, Sketches::previewButtons);
        put(sketches, Settings.HIDE_FOLDER_COUNTERS, Sketches::folderCounters);
        put(sketches, Settings.HIDE_ALL_CHATS, Sketches::allChatsTab);
        put(sketches, Settings.FIT_ALL_TABS, Sketches::fitAllTabs);
        put(sketches, Settings.FOLDER_TABS_BOTTOM, Sketches::folderTabsBottom);
        put(sketches, Settings.FOLDER_TAB_ICONS, Sketches::folderTabIcons);
        put(sketches, Settings.CHAT_TYPE_FOLDERS, Sketches::typeFolders);
        put(sketches, Settings.ADMIN_FOLDER, Sketches::adminFolder);
        put(sketches, Settings.HIDE_CONTACTS_TAB, Sketches::contactsTab);
        put(sketches, Settings.HIDE_NEWS_TAB, Sketches::newsTab);
        put(sketches, Settings.COMPACT_TAB_BAR, Sketches::compactTabBar);
        put(sketches, Settings.BAR_OUTLINE, Sketches::barOutline);
        put(sketches, Settings.SIDE_MENU, Sketches::sideMenu);
        put(sketches, Settings.HIDE_NEW_MESSAGE, Sketches::newMessageButton);
        put(sketches, Settings.HIDE_DOWNLOADS_BUTTON, Sketches::downloadsButton);
        put(sketches, Settings.ALWAYS_SHOW_DOWNLOADS_BUTTON, Sketches::alwaysDownloads);
        put(sketches, Settings.CHAT_LIST_AVATAR, Sketches::avatarSize);
        put(sketches, Settings.KEEP_SEARCH_FIELD, Sketches::keepSearchField);
        put(sketches, Settings.ADVANCED_SEARCH, Sketches::searchOperators);
        // Conversations
        put(sketches, Settings.BOT_TOPICS, Sketches::botTopics);
        put(sketches, Settings.HIDE_GREETING_STICKERS, Sketches::greetingSticker);
        put(sketches, Settings.REVEAL_SPOILERS, Sketches::spoilers);
        put(sketches, Settings.HIDE_REACTION_ROWS, Sketches::reactionRows);
        put(sketches, Settings.HIDE_REACTION_PICKER, Sketches::reactionPicker);
        put(sketches, Settings.HIDE_EMOJI_PACK_NOTE, Sketches::emojiPackNote);
        put(sketches, Settings.HIDE_TRANSLATE_BAR, Sketches::translateBar);
        put(sketches, Settings.TRANSLATE_MARK, Sketches::translateMark);
        put(sketches, Settings.HIDE_PINNED_BAR, Sketches::pinnedBar);
        put(sketches, Settings.ALWAYS_SHOW_TRANSLATE_BAR, Sketches::alwaysTranslateBar);
        put(sketches, Settings.REVEAL_TIMED_MEDIA, Sketches::timedMedia);
        put(sketches, Settings.FILTER_ZALGO, Sketches::stackedMarks);
        put(sketches, Settings.HIDE_GALLERY_CAMERA_TILE, Sketches::cameraTile);
        put(sketches, Settings.CHAT_SEARCH_BUTTON, Sketches::searchButton);
        put(sketches, Settings.CHAT_MEDIA_BUTTON, Sketches::mediaButton);
        put(sketches, Settings.KEEP_DELETED_MESSAGES, Sketches::deletedMessages);
        put(sketches, Settings.RED_DELETED_LABEL, Sketches::redDeleted);
        put(sketches, Settings.FADE_DELETED, Sketches::fadedDeleted);
        put(sketches, Settings.HIDE_RECORD_BUTTON, Sketches::recordButton);
        put(sketches, Settings.MESSAGE_MENU_GROUP, Sketches::menuGroup);
        put(sketches, Settings.MESSAGE_MENU_READ_AS_TEXT, Sketches::readAsText);
        put(sketches, Settings.SELECTION_REDACTION, Sketches::namesHidden);
        put(sketches, Settings.LENGTH_COUNTER, Sketches::lengthCounter);
        // Media and storage
        put(sketches, Settings.VIDEO_FILES, Sketches::videoFiles);
        put(sketches, Settings.VIDEO_MUTE_BUTTON, Sketches::videoMuteButton);
        put(sketches, Settings.SONG_DATES, Sketches::songDates);
        put(sketches, Settings.FILE_ICONS, Sketches::fileIcons);
        put(sketches, Settings.FILE_TYPES, Sketches::fileTypes);
        // Look and feel
        put(sketches, Settings.HIDE_RECOMMENDATIONS, Sketches::recommendations);
        put(sketches, Settings.MEMBER_JOIN_DATES, Sketches::memberJoinDates);
        put(sketches, Settings.FORWARD_DATES, Sketches::forwardDates);
        put(sketches, Settings.FORWARD_COUNTS, Sketches::forwardCounts);
        put(sketches, Settings.CHAT_LIST_TITLE, Sketches::chatListTitle);
        put(sketches, Settings.AMOLED_BLACK, Sketches::amoledBlack);
        put(sketches, Settings.DYNAMIC_COLORS, Sketches::dynamicColors);
        put(sketches, Settings.LIST_BACKGROUND, Sketches::listBackground);
        put(sketches, Settings.IGNORE_CHAT_WALLPAPERS, Sketches::chatWallpaper);
        put(sketches, Settings.PLAIN_REPLIES, Sketches::plainReplies);
        put(sketches, Settings.HIDE_CHANNEL_MUTE, Sketches::channelMute);
        put(sketches, Settings.HIDE_CHANNEL_SHARE, Sketches::channelShare);
        put(sketches, Settings.USE_SYSTEM_FONT, Sketches::systemFont);
        put(sketches, Settings.HOLIDAY_LOOK, Sketches::holidayLook);
        put(sketches, Settings.CENTERED_TITLES, Sketches::centeredTitles);
        put(sketches, Settings.MESSAGE_SECONDS, Sketches::messageSeconds);
        put(sketches, Settings.EXACT_NUMBERS, Sketches::exactNumbers);
        put(sketches, Settings.REACTION_EFFECTS_OFF, Sketches::reactionEffects);
        put(sketches, Settings.HIDE_STICKER_TIME, Sketches::stickerTime);
        put(sketches, Settings.CHANGE_STICKER_SIZE, Sketches::stickerSize);
        put(sketches, Settings.SHOW_LOCAL_IDS, Sketches::localIds);
        put(sketches, Settings.MEDIA_SIZES, Sketches::mediaSizes);
        put(sketches, Settings.STICKER_SIZES, Sketches::stickerFileSize);
        put(sketches, Settings.HIDE_CHANNEL_BUTTONS, Sketches::channelButtons);
        put(sketches, Settings.CLASSIC_CHANNEL_BAR, Sketches::classicChannelBar);
        put(sketches, Settings.HIDE_SEND_AS, Sketches::sendAs);
        put(sketches, Settings.HIDE_GIFT_BUTTON, Sketches::giftButton);
        put(sketches, Settings.HIDE_COMMANDS_BUTTON, Sketches::commandsButton);
        put(sketches, Settings.HIDE_SILENT_BELL, Sketches::channelBell);
        put(sketches, Settings.HIDE_AI_BUTTONS, Sketches::aiButton);
        put(sketches, Settings.HIDE_FEATURES_AND_INVITE, Sketches::featuresAndInvite);
        return Collections.unmodifiableMap(sketches);
    }

    private static void put(Map<String, Sketch> sketches, BooleanSetting setting, Sketch sketch) {
        sketches.put(setting.key, sketch);
    }

    /** The chat list's top: the menu's three lines at the start and the title beside them. */
    private static void listTop(PicturePair.Pen p) {
        int quiet = p.palette.quiet;
        for (int i = 0; i < 3; i++) p.box(0.07f, 0.035f + i * 0.02f, 0.09f, 0.008f, 0.004f, quiet);
        p.text(0.24f, 0.045f, 0.34f, quiet);
    }

    /** One chat in the list at [y]: a picture, a name, a line of its last message and a time. */
    private static void chat(PicturePair.Pen p, float y, int color) {
        p.dot(0.12f, y + 0.045f, 0.075f, color);
        p.text(0.26f, y + 0.02f, 0.36f, color);
        p.text(0.26f, y + 0.06f, 0.56f, color);
        p.text(0.82f, y + 0.02f, 0.1f, color);
    }

    /** Chats down the list from [y], [count] of them. */
    private static void chats(PicturePair.Pen p, float y, int count) {
        for (int i = 0; i < count; i++) chat(p, y + i * 0.11f, p.palette.quiet);
    }

    /** A chat's top: back, the chat's picture and name. */
    private static void chatTop(PicturePair.Pen p) {
        int quiet = p.palette.quiet;
        p.box(0, 0, 1, 0.1f, 0, p.palette.quieter);
        p.text(0.06f, 0.045f, 0.06f, quiet);
        p.dot(0.24f, 0.05f, 0.05f, quiet);
        p.text(0.33f, 0.035f, 0.3f, quiet);
        p.text(0.33f, 0.06f, 0.18f, quiet);
    }

    /** The message box along the bottom of a chat. */
    private static void composer(PicturePair.Pen p) {
        p.box(0.04f, 0.9f, 0.92f, 0.07f, 0.06f, p.palette.quieter);
        p.text(0.12f, 0.925f, 0.36f, p.palette.quiet);
    }

    /** A message bubble, someone else's at the start or [mine] at the end, [lines] lines tall. */
    private static void bubble(PicturePair.Pen p, float y, float width, int lines, boolean mine, int color) {
        float x = mine ? 0.96f - width : 0.04f;
        p.box(x, y, width, 0.03f + lines * 0.035f, 0.04f, p.palette.quieter);
        for (int i = 0; i < lines; i++) p.text(x + 0.04f, y + 0.02f + i * 0.035f, width * (i == lines - 1 ? 0.5f : 0.8f), color);
    }

    private static void stories(PicturePair.Pen p, boolean on) {
        listTop(p);
        float y = 0.11f;
        if (!on) {
            int accent = p.palette.changed;
            for (int i = 0; i < 4; i++) {
                float x = 0.13f + i * 0.245f;
                p.ring(x, y + 0.045f, 0.085f, accent);
                p.dot(x, y + 0.045f, 0.06f, accent);
            }
            y += 0.12f;
        }
        chats(p, y, on ? 7 : 6);
    }

    private static void folderCounters(PicturePair.Pen p, boolean on) {
        listTop(p);
        int quiet = p.palette.quiet;
        for (int i = 0; i < 3; i++) {
            float x = 0.06f + i * 0.31f;
            p.text(x, 0.115f, 0.16f, quiet);
            if (!on) p.dot(x + 0.22f, 0.126f, 0.04f, p.palette.changed);
        }
        p.box(0.06f, 0.145f, 0.16f, 0.006f, 0.003f, quiet);
        chats(p, 0.17f, 7);
    }

    private static void contactsTab(PicturePair.Pen p, boolean on) {
        missingTab(p, on, 1);
    }

    /** News is the first tab, so without it Chats is first again. */
    private static void newsTab(PicturePair.Pen p, boolean on) {
        missingTab(p, on, 0);
    }

    /** The chat list over its tab bar, which loses the tab at {@code tab} when the switch is on. */
    private static void missingTab(PicturePair.Pen p, boolean on, int tab) {
        listTop(p);
        chats(p, 0.11f, 6);
        p.box(0, 0.9f, 1, 0.1f, 0, p.palette.quieter);
        int count = on ? 3 : 4;
        for (int i = 0; i < count; i++) {
            float x = (i + 0.5f) / count;
            p.ring(x, 0.95f, 0.04f, !on && i == tab ? p.palette.changed : p.palette.quiet);
        }
    }

    private static void greetingSticker(PicturePair.Pen p, boolean on) {
        chatTop(p);
        int quiet = p.palette.quiet;
        p.box(0.2f, 0.38f, 0.6f, on ? 0.12f : 0.34f, 0.06f, p.palette.quieter);
        p.text(0.32f, 0.41f, 0.36f, quiet);
        p.text(0.26f, 0.45f, 0.48f, quiet);
        if (!on) {
            int accent = p.palette.changed;
            p.dot(0.5f, 0.6f, 0.13f, accent);
            p.box(0.3f, 0.68f, 0.4f, 0.02f, 0.01f, accent);
        }
        composer(p);
    }

    private static void spoilers(PicturePair.Pen p, boolean on) {
        chatTop(p);
        bubble(p, 0.14f, 0.7f, 2, false, p.palette.quiet);
        float x = 0.04f;
        float y = 0.3f;
        p.box(x, y, 0.8f, 0.14f, 0.04f, p.palette.quieter);
        if (on) {
            for (int i = 0; i < 3; i++) p.text(x + 0.04f, y + 0.025f + i * 0.035f, i == 2 ? 0.36f : 0.66f, p.palette.quiet);
        } else {
            int accent = p.palette.changed;
            for (int row = 0; row < 3; row++) {
                for (int dot = 0; dot < 12; dot++) {
                    p.dot(x + 0.06f + dot * 0.058f, y + 0.035f + row * 0.035f, 0.012f, accent);
                }
            }
        }
        bubble(p, 0.5f, 0.5f, 1, true, p.palette.quiet);
        composer(p);
    }

    private static void translateBar(PicturePair.Pen p, boolean on) {
        chatTop(p);
        float y = 0.12f;
        if (!on) {
            int accent = p.palette.changed;
            p.box(0, 0.1f, 1, 0.06f, 0, p.palette.quieter);
            p.ring(0.35f, 0.13f, 0.025f, accent);
            p.text(0.42f, 0.12f, 0.3f, accent);
            y = 0.19f;
        }
        bubble(p, y, 0.7f, 2, false, p.palette.quiet);
        bubble(p, y + 0.15f, 0.6f, 3, false, p.palette.quiet);
        bubble(p, y + 0.34f, 0.5f, 1, true, p.palette.quiet);
        composer(p);
    }

    private static void cameraTile(PicturePair.Pen p, boolean on) {
        chatTop(p);
        bubble(p, 0.14f, 0.6f, 2, false, p.palette.quiet);
        p.box(0, 0.42f, 1, 0.58f, 0.06f, p.palette.quieter);
        int tile = 0;
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 3; column++) {
                float x = 0.04f + column * 0.31f;
                float y = 0.46f + row * 0.17f;
                if (!on && tile == 0) {
                    p.box(x, y, 0.29f, 0.15f, 0.03f, p.palette.changed);
                    p.ring(x + 0.145f, y + 0.075f, 0.05f, p.palette.screen);
                } else {
                    p.box(x, y, 0.29f, 0.15f, 0.03f, p.palette.quiet);
                }
                tile++;
            }
        }
    }

    private static void amoledBlack(PicturePair.Pen p, boolean on) {
        p.fill(on ? Color.BLACK : PicturePair.Palette.blend(Color.WHITE, Color.BLACK, 0.11f));
        listTop(p);
        chats(p, 0.11f, 7);
    }

    /** The parts Telegram colors (its top, the unread counts and the round button) in the phone's own color. */
    private static void dynamicColors(PicturePair.Pen p, boolean on) {
        int colored = on ? p.palette.changed : p.palette.quiet;
        p.box(0, 0, 1, 0.1f, 0, colored);
        p.text(0.24f, 0.045f, 0.34f, p.palette.screen);
        for (int i = 0; i < 7; i++) {
            float y = 0.12f + i * 0.11f;
            chat(p, y, p.palette.quiet);
            if (i < 3) p.dot(0.88f, y + 0.07f, 0.035f, colored);
        }
        p.dot(0.84f, 0.9f, 0.09f, colored);
    }

    private static void systemFont(PicturePair.Pen p, boolean on) {
        listTop(p);
        int text = on ? p.palette.changed : p.palette.quiet;
        float height = on ? 0.03f : 0.022f;
        float round = on ? 0.005f : 0.02f;
        for (int i = 0; i < 7; i++) {
            float y = 0.11f + i * 0.11f;
            p.dot(0.12f, y + 0.045f, 0.075f, p.palette.quiet);
            p.box(0.26f, y + 0.015f, on ? 0.4f : 0.36f, height, round, text);
            p.box(0.26f, y + 0.06f, on ? 0.6f : 0.56f, height, round, text);
        }
    }

    private static void holidayLook(PicturePair.Pen p, boolean on) {
        listTop(p);
        if (on) {
            int accent = p.palette.changed;
            float[] xs = {0.66f, 0.74f, 0.83f, 0.91f};
            float[] ys = {0.03f, 0.07f, 0.04f, 0.08f};
            for (int i = 0; i < xs.length; i++) p.dot(xs[i], ys[i], 0.015f, accent);
            p.ring(0.2f, 0.035f, 0.02f, accent);
        }
        chats(p, 0.11f, 7);
    }

    private static void messageSeconds(PicturePair.Pen p, boolean on) {
        chatTop(p);
        for (int i = 0; i < 3; i++) {
            float y = 0.14f + i * 0.2f;
            boolean mine = i == 1;
            bubble(p, y, 0.6f, 2, mine, p.palette.quiet);
            float end = mine ? 0.92f : 0.6f;
            float width = on ? 0.2f : 0.12f;
            p.text(end - width, y + 0.075f, width, p.palette.changed);
        }
        composer(p);
    }

    private static void exactNumbers(PicturePair.Pen p, boolean on) {
        chatTop(p);
        for (int i = 0; i < 3; i++) {
            float y = 0.14f + i * 0.24f;
            p.box(0.04f, y, 0.8f, 0.2f, 0.04f, p.palette.quieter);
            p.box(0.08f, y + 0.02f, 0.72f, 0.1f, 0.02f, p.palette.quiet);
            p.text(0.08f, y + 0.145f, 0.3f, p.palette.quiet);
            p.ring(0.58f, y + 0.156f, 0.025f, p.palette.quiet);
            p.text(0.62f, y + 0.145f, on ? 0.18f : 0.08f, p.palette.changed);
        }
    }

    private static void reactionEffects(PicturePair.Pen p, boolean on) {
        chatTop(p);
        bubble(p, 0.14f, 0.6f, 2, false, p.palette.quiet);
        bubble(p, 0.34f, 0.6f, 2, true, p.palette.quiet);
        p.box(0.6f, 0.45f, 0.14f, 0.05f, 0.04f, p.palette.quieter);
        p.dot(0.64f, 0.475f, 0.025f, p.palette.quiet);
        if (!on) {
            int accent = p.palette.changed;
            p.dot(0.5f, 0.3f, 0.22f, accent);
            float[][] sparks = {{0.2f, 0.2f}, {0.82f, 0.18f}, {0.25f, 0.42f}, {0.78f, 0.4f}, {0.5f, 0.12f}};
            for (float[] spark : sparks) p.dot(spark[0], spark[1], 0.03f, accent);
        }
        composer(p);
    }

    /** A photo and a voice message, with the size in the photo's top corner and after the voice's length. */
    private static void mediaSizes(PicturePair.Pen p, boolean on) {
        chatTop(p);
        p.box(0.04f, 0.14f, 0.66f, 0.3f, 0.04f, p.palette.quiet);
        if (on) p.box(0.07f, 0.16f, 0.24f, 0.035f, 0.03f, p.palette.changed);
        p.box(0.04f, 0.5f, 0.7f, 0.11f, 0.04f, p.palette.quieter);
        p.dot(0.14f, 0.555f, 0.07f, p.palette.quiet);
        p.text(0.26f, 0.53f, 0.42f, p.palette.quiet);
        p.text(0.26f, 0.565f, 0.1f, p.palette.quiet);
        if (on) p.text(0.39f, 0.565f, 0.16f, p.palette.changed);
        composer(p);
    }

    /** A voice message, and what it says in a box under it. */
    private static void readAsText(PicturePair.Pen p, boolean on) {
        chatTop(p);
        bubble(p, 0.14f, 0.6f, 1, true, p.palette.quiet);
        p.box(0.04f, 0.26f, 0.7f, 0.11f, 0.04f, p.palette.quieter);
        p.dot(0.14f, 0.315f, 0.07f, p.palette.quiet);
        for (int i = 0; i < 9; i++) {
            float tall = 0.012f + (i * 5 % 4) * 0.01f;
            p.box(0.26f + i * 0.045f, 0.325f - tall, 0.02f, tall, 0.01f, p.palette.quiet);
        }
        p.text(0.26f, 0.34f, 0.1f, p.palette.quiet);
        if (on) for (int i = 0; i < 3; i++) p.text(0.08f, 0.395f + i * 0.035f, i == 2 ? 0.3f : 0.6f, p.palette.changed);
        bubble(p, on ? 0.53f : 0.4f, 0.5f, 2, false, p.palette.quiet);
        composer(p);
    }

    private static void stickerFileSize(PicturePair.Pen p, boolean on) {
        chatTop(p);
        bubble(p, 0.14f, 0.6f, 2, false, p.palette.quiet);
        p.dot(0.7f, 0.46f, 0.2f, p.palette.quiet);
        if (on) p.box(0.52f, 0.33f, 0.2f, 0.035f, 0.04f, p.palette.changed);
        composer(p);
    }

    /** A bot opened on its chat, or on the list of its topics. */
    private static void botTopics(PicturePair.Pen p, boolean on) {
        chatTop(p);
        if (!on) {
            bubble(p, 0.14f, 0.7f, 2, false, p.palette.quiet);
            bubble(p, 0.28f, 0.5f, 1, true, p.palette.quiet);
            bubble(p, 0.38f, 0.6f, 3, false, p.palette.quiet);
            composer(p);
            return;
        }
        for (int i = 0; i < 6; i++) {
            float y = 0.13f + i * 0.12f;
            p.box(0.06f, y + 0.015f, 0.1f, 0.055f, 0.03f, p.palette.changed);
            p.text(0.24f, y + 0.015f, 0.36f, p.palette.changed);
            p.text(0.24f, y + 0.055f, 0.56f, p.palette.quiet);
            p.text(0.82f, y + 0.015f, 0.1f, p.palette.quiet);
        }
    }

    /** The short word under a translated message. */
    private static void translateMark(PicturePair.Pen p, boolean on) {
        chatTop(p);
        for (int i = 0; i < 2; i++) {
            float y = 0.14f + i * 0.26f;
            p.box(0.04f, y, 0.74f, on ? 0.2f : 0.15f, 0.04f, p.palette.quieter);
            for (int line = 0; line < 3; line++) p.text(0.08f, y + 0.025f + line * 0.035f, line == 2 ? 0.36f : 0.64f, p.palette.quiet);
            if (on) p.text(0.08f, y + 0.155f, 0.24f, p.palette.changed);
        }
        composer(p);
    }

    /** A message's menu, with the items HushTelegram adds one by one or behind a single row. */
    private static void menuGroup(PicturePair.Pen p, boolean on) {
        chatTop(p);
        bubble(p, 0.14f, 0.7f, 2, false, p.palette.quiet);
        int rows = on ? 6 : 9;
        p.box(0.12f, 0.28f, 0.6f, 0.03f + rows * 0.055f, 0.04f, p.palette.quieter);
        for (int i = 0; i < rows; i++) {
            float y = 0.3f + i * 0.055f;
            boolean added = on ? i == 5 : i >= 5;
            int color = added ? p.palette.changed : p.palette.quiet;
            p.dot(0.19f, y + 0.015f, 0.025f, color);
            p.text(0.27f, y + 0.005f, i % 2 == 0 ? 0.34f : 0.26f, color);
        }
    }

    /** The saved picture of a group's messages, with its names and photos or with plain ones. */
    private static void namesHidden(PicturePair.Pen p, boolean on) {
        int accent = p.palette.changed;
        for (int i = 0; i < 4; i++) {
            float y = 0.08f + i * 0.21f;
            if (on) p.dot(0.1f, y + 0.12f, 0.055f, p.palette.quieter);
            else p.ring(0.1f, y + 0.12f, 0.05f, accent);
            p.box(0.2f, y, 0.68f, 0.15f, 0.04f, p.palette.quieter);
            if (on) p.box(0.24f, y + 0.02f, 0.2f, 0.024f, 0, p.palette.quiet);
            else p.text(0.24f, y + 0.02f, i % 2 == 0 ? 0.36f : 0.28f, accent);
            for (int line = 0; line < 2; line++) p.text(0.24f, y + 0.06f + line * 0.035f, line == 0 ? 0.58f : 0.34f, p.palette.quiet);
        }
    }

    /** A video sent as a file: a file's row, or a video to tap. */
    private static void videoFiles(PicturePair.Pen p, boolean on) {
        chatTop(p);
        bubble(p, 0.14f, 0.6f, 2, false, p.palette.quiet);
        if (on) {
            p.box(0.04f, 0.3f, 0.7f, 0.26f, 0.04f, p.palette.changed);
            p.dot(0.39f, 0.43f, 0.09f, p.palette.screen);
        } else {
            p.box(0.04f, 0.3f, 0.7f, 0.11f, 0.04f, p.palette.quieter);
            p.dot(0.14f, 0.355f, 0.07f, p.palette.changed);
            p.text(0.26f, 0.33f, 0.36f, p.palette.changed);
            p.text(0.26f, 0.365f, 0.2f, p.palette.changed);
        }
        composer(p);
    }

    /**
     * A video playing in the viewer: back and the title at the top, the settings button that shows
     * the speed and quality with the menu after it, and the speaker button before them while the
     * switch is on.
     */
    private static void videoMuteButton(PicturePair.Pen p, boolean on) {
        int quiet = p.palette.quiet;
        p.box(0, 0, 1, 0.1f, 0, p.palette.quieter);
        p.text(0.06f, 0.045f, 0.06f, quiet);
        p.text(0.18f, 0.035f, 0.3f, quiet);
        p.text(0.18f, 0.06f, 0.18f, quiet);
        p.ring(0.79f, 0.05f, 0.035f, quiet);
        p.dot(0.79f, 0.05f, 0.012f, quiet);
        for (int i = 0; i < 3; i++) p.dot(0.92f, 0.03f + i * 0.02f, 0.008f, quiet);
        if (on) {
            int accent = p.palette.changed;
            p.box(0.6f, 0.04f, 0.025f, 0.02f, 0.004f, accent);
            p.box(0.62f, 0.028f, 0.02f, 0.044f, 0.006f, accent);
            p.box(0.655f, 0.038f, 0.008f, 0.024f, 0.004f, accent);
            p.box(0.675f, 0.03f, 0.008f, 0.04f, 0.004f, accent);
        }
        p.box(0, 0.3f, 1, 0.4f, 0, p.palette.quieter);
        p.ring(0.5f, 0.5f, 0.08f, quiet);
        p.box(0.06f, 0.88f, 0.88f, 0.008f, 0.004f, quiet);
        p.dot(0.4f, 0.884f, 0.02f, quiet);
    }

    private static void stickerTime(PicturePair.Pen p, boolean on) {
        chatTop(p);
        bubble(p, 0.14f, 0.6f, 2, false, p.palette.quiet);
        p.dot(0.7f, 0.46f, 0.2f, p.palette.quiet);
        if (!on) {
            p.box(0.72f, 0.54f, 0.2f, 0.035f, 0.04f, p.palette.changed);
        }
        composer(p);
    }

    /** A sticker in a chat at Telegram's size off, and at the size picked (75 percent to start) on. */
    private static void stickerSize(PicturePair.Pen p, boolean on) {
        chatTop(p);
        bubble(p, 0.14f, 0.6f, 2, false, p.palette.quiet);
        float r = on ? 0.15f : 0.2f;
        p.dot(0.92f - r, 0.46f, r, p.palette.changed);
        composer(p);
    }

    /** The chat list's pictures at Telegram's size off, and at the size picked (80 percent to start) on. */
    private static void avatarSize(PicturePair.Pen p, boolean on) {
        listTop(p);
        int quiet = p.palette.quiet;
        float r = on ? 0.06f : 0.075f;
        for (int i = 0; i < 7; i++) {
            float y = 0.11f + i * 0.11f;
            p.dot(0.12f, y + 0.045f, r, p.palette.changed);
            p.text(0.26f, y + 0.02f, 0.36f, quiet);
            p.text(0.26f, y + 0.06f, 0.56f, quiet);
            p.text(0.82f, y + 0.02f, 0.1f, quiet);
        }
    }

    private static void localIds(PicturePair.Pen p, boolean on) {
        int quiet = p.palette.quiet;
        p.box(0, 0, 1, 0.34f, 0, p.palette.quieter);
        p.dot(0.5f, 0.14f, 0.15f, quiet);
        p.text(0.32f, 0.25f, 0.36f, quiet);
        p.text(0.38f, 0.29f, 0.24f, quiet);
        float y = 0.4f;
        for (int i = 0; i < 2; i++) {
            p.text(0.08f, y + i * 0.1f, 0.5f, quiet);
            p.text(0.08f, y + i * 0.1f + 0.035f, 0.24f, quiet);
        }
        if (on) {
            int accent = p.palette.changed;
            p.text(0.08f, y + 0.2f, 0.38f, accent);
            p.text(0.08f, y + 0.235f, 0.12f, accent);
        }
    }

    private static void channelButtons(PicturePair.Pen p, boolean on) {
        chatTop(p);
        for (int i = 0; i < 2; i++) {
            float y = 0.13f + i * 0.33f;
            p.box(0.04f, y, 0.8f, 0.3f, 0.04f, p.palette.quieter);
            p.box(0.08f, y + 0.02f, 0.72f, 0.16f, 0.02f, p.palette.quiet);
            p.text(0.08f, y + 0.21f, 0.6f, p.palette.quiet);
            p.text(0.08f, y + 0.25f, 0.4f, p.palette.quiet);
        }
        p.box(0, 0.9f, 1, 0.1f, 0, p.palette.quieter);
        p.text(0.36f, 0.945f, 0.28f, p.palette.quiet);
        if (!on) {
            int accent = p.palette.changed;
            p.ring(0.1f, 0.95f, 0.035f, accent);
            p.ring(0.9f, 0.95f, 0.035f, accent);
        }
    }

    private static void sendAs(PicturePair.Pen p, boolean on) {
        chatTop(p);
        bubble(p, 0.14f, 0.7f, 2, false, p.palette.quiet);
        bubble(p, 0.32f, 0.6f, 3, false, p.palette.quiet);
        bubble(p, 0.54f, 0.5f, 1, true, p.palette.quiet);
        float start = on ? 0.04f : 0.16f;
        if (!on) p.dot(0.08f, 0.935f, 0.04f, p.palette.changed);
        p.box(start, 0.9f, 0.96f - start, 0.07f, 0.06f, p.palette.quieter);
        p.text(start + 0.08f, 0.925f, 0.32f, p.palette.quiet);
    }

    /** A private chat whose message box ends in a gift box with its ribbon, or doesn't. */
    private static void giftButton(PicturePair.Pen p, boolean on) {
        messageBoxEnd(p);
        if (on) return;
        int accent = p.palette.changed;
        p.box(0.735f, 0.93f, 0.09f, 0.025f, 0.008f, accent);
        p.box(0.725f, 0.917f, 0.11f, 0.01f, 0.004f, accent);
        p.dot(0.768f, 0.91f, 0.012f, accent);
        p.dot(0.792f, 0.91f, 0.012f, accent);
    }

    /** A chat whose message box ends in the slash button's box, or doesn't. */
    private static void commandsButton(PicturePair.Pen p, boolean on) {
        messageBoxEnd(p);
        if (on) return;
        int accent = p.palette.changed;
        p.box(0.735f, 0.91f, 0.09f, 0.05f, 0.02f, accent);
        for (int i = 0; i < 5; i++) p.box(0.768f + i * 0.0045f, 0.945f - i * 0.006f, 0.007f, 0.007f, 0, p.palette.card);
    }

    /** A channel's message box that ends in the bell, or doesn't. */
    private static void channelBell(PicturePair.Pen p, boolean on) {
        messageBoxEnd(p);
        if (on) return;
        int accent = p.palette.changed;
        p.box(0.75f, 0.912f, 0.06f, 0.034f, 0.03f, accent);
        p.box(0.735f, 0.94f, 0.09f, 0.008f, 0.004f, accent);
        p.dot(0.78f, 0.957f, 0.012f, accent);
    }

    /** A long message being written, with the AI star in the corner over the send button, or without it. */
    private static void aiButton(PicturePair.Pen p, boolean on) {
        chatTop(p);
        bubble(p, 0.14f, 0.7f, 2, false, p.palette.quiet);
        bubble(p, 0.32f, 0.6f, 3, false, p.palette.quiet);
        p.box(0.03f, 0.7f, 0.94f, 0.28f, 0.05f, p.palette.quieter);
        for (int i = 0; i < 4; i++) p.text(0.1f, 0.745f + i * 0.055f, i == 3 ? 0.4f : 0.66f, p.palette.quiet);
        p.dot(0.89f, 0.93f, 0.035f, p.palette.quiet);
        if (on) return;
        int accent = p.palette.changed;
        p.box(0.882f, 0.73f, 0.016f, 0.07f, 0.008f, accent);
        p.box(0.845f, 0.76f, 0.09f, 0.011f, 0.005f, accent);
        p.dot(0.89f, 0.765f, 0.02f, accent);
        p.dot(0.935f, 0.735f, 0.008f, accent);
    }

    /** A message being written, with the number of characters used over the send button, or without it. */
    private static void lengthCounter(PicturePair.Pen p, boolean on) {
        chatTop(p);
        bubble(p, 0.14f, 0.7f, 2, false, p.palette.quiet);
        bubble(p, 0.32f, 0.6f, 3, false, p.palette.quiet);
        p.box(0.03f, 0.76f, 0.94f, 0.22f, 0.05f, p.palette.quieter);
        for (int i = 0; i < 3; i++) p.text(0.1f, 0.8f + i * 0.055f, i == 2 ? 0.4f : 0.62f, p.palette.quiet);
        p.dot(0.89f, 0.93f, 0.035f, p.palette.quiet);
        if (on) p.text(0.83f, 0.845f, 0.12f, p.palette.changed);
    }

    /** A chat with its message box, and the attach button that always ends it. */
    private static void messageBoxEnd(PicturePair.Pen p) {
        chatTop(p);
        bubble(p, 0.14f, 0.7f, 2, false, p.palette.quiet);
        bubble(p, 0.32f, 0.6f, 3, false, p.palette.quiet);
        bubble(p, 0.54f, 0.5f, 1, true, p.palette.quiet);
        composer(p);
        p.ring(0.89f, 0.935f, 0.03f, p.palette.quiet);
    }

    private static void featuresAndInvite(PicturePair.Pen p, boolean on) {
        int quiet = p.palette.quiet;
        p.box(0, 0, 0.78f, 1, 0, p.palette.quieter);
        p.dot(0.14f, 0.08f, 0.08f, quiet);
        p.text(0.08f, 0.15f, 0.3f, quiet);
        int rows = 6;
        for (int i = 0; i < rows; i++) {
            float y = 0.24f + i * 0.08f;
            p.ring(0.1f, y + 0.011f, 0.03f, quiet);
            p.text(0.2f, y, 0.36f, quiet);
        }
        if (!on) {
            int accent = p.palette.changed;
            for (int i = 0; i < 2; i++) {
                float y = 0.24f + (rows + i) * 0.08f;
                p.ring(0.1f, y + 0.011f, 0.03f, accent);
                p.text(0.2f, y, 0.4f, accent);
            }
        }
    }

    /** A held chat's preview over the dimmed list, with the menu under it; the switch adds two items. */
    private static void previewButtons(PicturePair.Pen p, boolean on) {
        int quiet = p.palette.quiet;
        p.fill(p.palette.quieter);
        p.box(0.06f, 0.08f, 0.88f, 0.46f, 0.05f, p.palette.screen);
        p.dot(0.15f, 0.12f, 0.04f, quiet);
        p.text(0.22f, 0.11f, 0.3f, quiet);
        p.box(0.1f, 0.18f, 0.5f, 0.1f, 0.04f, p.palette.quieter);
        p.text(0.14f, 0.2f, 0.36f, quiet);
        p.text(0.14f, 0.235f, 0.2f, quiet);
        p.box(0.4f, 0.32f, 0.5f, 0.065f, 0.04f, p.palette.quieter);
        p.text(0.44f, 0.34f, 0.3f, quiet);
        int rows = 3;
        int shown = on ? rows + 2 : rows;
        float top = 0.57f;
        p.box(0.06f, top, 0.6f, 0.02f + shown * 0.06f, 0.04f, p.palette.screen);
        for (int i = 0; i < shown; i++) {
            int color = i >= rows ? p.palette.changed : quiet;
            float y = top + 0.025f + i * 0.06f;
            p.ring(0.12f, y + 0.011f, 0.025f, color);
            p.text(0.19f, y, 0.3f, color);
        }
    }

    /** The folder tabs over the chat list, All Chats first and open; the switch takes it away. */
    private static void allChatsTab(PicturePair.Pen p, boolean on) {
        listTop(p);
        int quiet = p.palette.quiet;
        int tabs = on ? 3 : 4;
        for (int i = 0; i < tabs; i++) {
            p.text(0.06f + i * 0.23f, 0.115f, 0.15f, !on && i == 0 ? p.palette.changed : quiet);
        }
        p.box(0.06f, 0.145f, 0.15f, 0.006f, 0.003f, on ? quiet : p.palette.changed);
        chats(p, 0.17f, 7);
    }

    /** The bar along the bottom of the main screen: full width and tall, or a shorter one just as wide as its tabs. */
    private static void compactTabBar(PicturePair.Pen p, boolean on) {
        listTop(p);
        chats(p, 0.11f, 6);
        int accent = p.palette.changed;
        if (on) {
            p.box(0.2f, 0.915f, 0.6f, 0.065f, 0.08f, p.palette.quieter);
            for (int i = 0; i < 4; i++) p.ring(0.29f + i * 0.14f, 0.9475f, 0.035f, accent);
        } else {
            p.box(0, 0.9f, 1, 0.1f, 0, p.palette.quieter);
            for (int i = 0; i < 4; i++) p.ring((i + 0.5f) / 4, 0.95f, 0.04f, accent);
        }
    }

    /** The bottom bar, with a thin line around it while the switch is on. */
    private static void barOutline(PicturePair.Pen p, boolean on) {
        listTop(p);
        chats(p, 0.11f, 6);
        if (on) p.box(0.025f, 0.886f, 0.95f, 0.093f, 0.06f, p.palette.changed);
        p.box(0.04f, 0.895f, 0.92f, 0.075f, 0.055f, p.palette.quieter);
        for (int i = 0; i < 4; i++) p.ring(0.17f + i * 0.22f, 0.9325f, 0.035f, p.palette.quiet);
    }

    /** The round pencil button at the bottom of the chat list. */
    private static void newMessageButton(PicturePair.Pen p, boolean on) {
        listTop(p);
        chats(p, 0.11f, 7);
        if (!on) {
            p.dot(0.83f, 0.86f, 0.09f, p.palette.changed);
            p.box(0.79f, 0.855f, 0.08f, 0.012f, 0.006f, p.palette.screen);
        }
    }

    /** The pinned message bar under a chat's top bar, with its list button at the end. */
    private static void pinnedBar(PicturePair.Pen p, boolean on) {
        chatTop(p);
        float y = 0.12f;
        if (!on) {
            int accent = p.palette.changed;
            p.box(0, 0.1f, 1, 0.06f, 0, p.palette.quieter);
            p.box(0.05f, 0.11f, 0.012f, 0.04f, 0.006f, accent);
            p.text(0.1f, 0.112f, 0.22f, accent);
            p.text(0.1f, 0.136f, 0.46f, p.palette.quiet);
            p.ring(0.9f, 0.13f, 0.03f, accent);
            y = 0.19f;
        }
        bubble(p, y, 0.7f, 2, false, p.palette.quiet);
        bubble(p, y + 0.15f, 0.6f, 3, false, p.palette.quiet);
        bubble(p, y + 0.34f, 0.5f, 1, true, p.palette.quiet);
        composer(p);
    }

    /** Your own Settings: the profile on top, then rows, with Premium, Stars and Send a Gift among them. */
    private static void commerce(PicturePair.Pen p, boolean on) {
        int quiet = p.palette.quiet;
        p.box(0, 0, 1, 0.26f, 0, p.palette.quieter);
        p.dot(0.5f, 0.1f, 0.12f, quiet);
        p.text(0.34f, 0.19f, 0.32f, quiet);
        float y = 0.31f;
        for (int i = 0; i < 4; i++, y += 0.08f) {
            p.ring(0.1f, y + 0.011f, 0.03f, quiet);
            p.text(0.2f, y, 0.44f, quiet);
        }
        if (!on) {
            int accent = p.palette.changed;
            y += 0.03f;
            for (int i = 0; i < 3; i++, y += 0.08f) {
                p.ring(0.1f, y + 0.011f, 0.03f, accent);
                p.text(0.2f, y, 0.36f, accent);
            }
        }
    }

    /** A banner card above the chat list. */
    private static void promoBanners(PicturePair.Pen p, boolean on) {
        listTop(p);
        float y = 0.11f;
        if (!on) {
            int accent = p.palette.changed;
            p.box(0.04f, y, 0.92f, 0.08f, 0.03f, p.palette.quieter);
            p.dot(0.12f, y + 0.04f, 0.04f, accent);
            p.text(0.2f, y + 0.017f, 0.46f, accent);
            p.text(0.2f, y + 0.045f, 0.3f, p.palette.quiet);
            y += 0.1f;
        }
        chats(p, y, on ? 7 : 6);
    }

    /** The sponsored channel a proxy puts at the top of the chat list. */
    private static void sponsoredProxy(PicturePair.Pen p, boolean on) {
        listTop(p);
        float y = 0.11f;
        if (!on) {
            chat(p, y, p.palette.changed);
            y += 0.11f;
        }
        chats(p, y, on ? 7 : 6);
    }

    /** Search's Apps tab: the apps you've opened, then the Popular apps list. */
    private static void popularApps(PicturePair.Pen p, boolean on) {
        int quiet = p.palette.quiet;
        p.box(0.04f, 0.03f, 0.92f, 0.05f, 0.05f, p.palette.quieter);
        for (int i = 0; i < 4; i++) p.text(0.06f + i * 0.23f, 0.11f, 0.14f, quiet);
        p.box(0.52f, 0.14f, 0.14f, 0.006f, 0.003f, quiet);
        for (int i = 0; i < 4; i++) p.dot(0.16f + i * 0.23f, 0.21f, 0.07f, quiet);
        if (!on) {
            int accent = p.palette.changed;
            p.text(0.06f, 0.29f, 0.36f, accent);
            for (int i = 0; i < 5; i++) {
                float y = 0.33f + i * 0.1f;
                p.box(0.06f, y, 0.12f, 0.065f, 0.03f, accent);
                p.text(0.24f, y + 0.012f, 0.4f, accent);
                p.text(0.24f, y + 0.04f, 0.56f, quiet);
            }
        }
    }

    /** The chat list's top with search at the end, and a ghost beside it while the switch is on. */
    private static void ghostButton(PicturePair.Pen p, boolean on) {
        listTop(p);
        p.ring(0.9f, 0.045f, 0.035f, p.palette.quiet);
        if (on) {
            int accent = p.palette.changed;
            p.dot(0.76f, 0.04f, 0.035f, accent);
            p.box(0.725f, 0.04f, 0.07f, 0.025f, 0.01f, accent);
        }
        chats(p, 0.11f, 7);
    }

    /** The chat list's top with search at the end, and a double check beside it while the switch is on. */
    private static void readsButton(PicturePair.Pen p, boolean on) {
        listTop(p);
        p.ring(0.9f, 0.045f, 0.035f, p.palette.quiet);
        if (on) {
            p.ring(0.73f, 0.045f, 0.03f, p.palette.changed);
            p.ring(0.77f, 0.045f, 0.03f, p.palette.changed);
        }
        chats(p, 0.11f, 7);
    }

    /** The chat list, its profile photos left as empty circles while the switch is on. */
    private static void ultraLite(PicturePair.Pen p, boolean on) {
        listTop(p);
        int quiet = p.palette.quiet;
        for (int i = 0; i < 7; i++) {
            float y = 0.11f + i * 0.11f;
            if (on) p.ring(0.12f, y + 0.045f, 0.07f, p.palette.changed);
            else p.dot(0.12f, y + 0.045f, 0.075f, p.palette.changed);
            p.text(0.26f, y + 0.02f, 0.36f, quiet);
            p.text(0.26f, y + 0.06f, 0.56f, quiet);
            p.text(0.82f, y + 0.02f, 0.1f, quiet);
        }
    }

    /** The chat list's top with search at the end, and a leaf beside it while the switch is on. */
    private static void ultraLiteButton(PicturePair.Pen p, boolean on) {
        listTop(p);
        p.ring(0.9f, 0.045f, 0.035f, p.palette.quiet);
        if (on) {
            int accent = p.palette.changed;
            p.dot(0.76f, 0.045f, 0.035f, accent);
            p.box(0.76f, 0.022f, 0.035f, 0.023f, 0.004f, accent);
            p.box(0.725f, 0.045f, 0.035f, 0.023f, 0.004f, accent);
        }
        chats(p, 0.11f, 7);
    }

    /** A call: the person's picture and name, and the row of round buttons, a record button added at the start. */
    private static void callRecordButton(PicturePair.Pen p, boolean on) {
        int quiet = p.palette.quiet;
        p.fill(p.palette.quieter);
        p.dot(0.5f, 0.3f, 0.17f, quiet);
        p.text(0.32f, 0.44f, 0.36f, quiet);
        p.text(0.4f, 0.48f, 0.2f, quiet);
        int count = on ? 5 : 4;
        for (int i = 0; i < count; i++) {
            float x = (i + 0.5f) / count;
            boolean record = on && i == 0;
            p.dot(x, 0.86f, 0.065f, record ? p.palette.changed : quiet);
            if (record) p.dot(x, 0.86f, 0.025f, p.palette.screen);
        }
    }

    /** Your own profile in Settings: picture, name and phone number, which shows as dots while the switch is on. */
    private static void phoneNumber(PicturePair.Pen p, boolean on) {
        int quiet = p.palette.quiet;
        int accent = p.palette.changed;
        p.box(0, 0, 1, 0.34f, 0, p.palette.quieter);
        p.dot(0.5f, 0.14f, 0.15f, quiet);
        p.text(0.32f, 0.25f, 0.36f, quiet);
        if (on) {
            for (int i = 0; i < 9; i++) p.dot(0.34f + i * 0.04f, 0.3f, 0.01f, accent);
        } else {
            p.text(0.34f, 0.289f, 0.32f, accent);
        }
        for (int i = 0; i < 4; i++) {
            float y = 0.4f + i * 0.1f;
            p.ring(0.1f, y + 0.011f, 0.03f, quiet);
            p.text(0.2f, y, 0.5f, quiet);
        }
    }

    /** Folder tabs over the chat list, [count] of them, from [first] on in the accent. */
    private static void tabs(PicturePair.Pen p, int count, int first, float step, float width) {
        listTop(p);
        for (int i = 0; i < count; i++) p.text(0.06f + i * step, 0.115f, width, i >= first ? p.palette.changed : p.palette.quiet);
        p.box(0.06f, 0.145f, width, 0.006f, 0.003f, p.palette.quiet);
        chats(p, 0.17f, 7);
    }

    /** Two folder tabs, then Private, Groups, Channels and Bots after them while the switch is on. */
    private static void typeFolders(PicturePair.Pen p, boolean on) {
        tabs(p, on ? 6 : 2, 2, 0.155f, 0.13f);
    }

    /** Two folder tabs, then Admin after them while the switch is on. */
    private static void adminFolder(PicturePair.Pen p, boolean on) {
        tabs(p, on ? 3 : 2, 2, 0.23f, 0.16f);
    }

    /** A chat where someone deleted a message: gone, or kept with a deleted mark by its time. */
    private static void deletedMessages(PicturePair.Pen p, boolean on) {
        chatTop(p);
        bubble(p, 0.14f, 0.7f, 2, false, p.palette.quiet);
        float y = 0.32f;
        if (on) {
            bubble(p, y, 0.6f, 2, false, p.palette.quiet);
            p.text(0.4f, y + 0.072f, 0.2f, p.palette.changed);
            y += 0.16f;
        }
        bubble(p, y, 0.5f, 1, true, p.palette.quiet);
        composer(p);
    }

    /** A chat's message box, with the microphone button at its end. */
    private static void recordButton(PicturePair.Pen p, boolean on) {
        chatTop(p);
        bubble(p, 0.14f, 0.7f, 2, false, p.palette.quiet);
        bubble(p, 0.32f, 0.6f, 3, false, p.palette.quiet);
        bubble(p, 0.54f, 0.5f, 1, true, p.palette.quiet);
        float end = on ? 0.96f : 0.84f;
        p.box(0.04f, 0.9f, end - 0.04f, 0.07f, 0.06f, p.palette.quieter);
        p.text(0.12f, 0.925f, 0.36f, p.palette.quiet);
        if (!on) p.dot(0.91f, 0.935f, 0.05f, p.palette.changed);
    }

    /** A group's members, each with last seen, and the day they joined after it while the switch is on. */
    private static void memberJoinDates(PicturePair.Pen p, boolean on) {
        chatTop(p);
        int quiet = p.palette.quiet;
        for (int i = 0; i < 7; i++) {
            float y = 0.13f + i * 0.11f;
            p.dot(0.12f, y + 0.045f, 0.06f, quiet);
            p.text(0.24f, y + 0.02f, 0.36f, quiet);
            p.text(0.24f, y + 0.06f, 0.22f, quiet);
            if (on) p.text(0.5f, y + 0.06f, 0.24f, p.palette.changed);
        }
    }

    /** The chat list's title: Telegram's name, or your own text in its place. */
    /**
     * A screen's top bar with back at the start and the menu at the end: its title and the
     * subtitle under it just past back, or in the middle of the bar while the switch is on.
     */
    private static void centeredTitles(PicturePair.Pen p, boolean on) {
        int quiet = p.palette.quiet;
        int accent = p.palette.changed;
        p.box(0, 0, 1, 0.1f, 0, p.palette.quieter);
        p.text(0.06f, 0.045f, 0.06f, quiet);
        for (int i = 0; i < 3; i++) p.dot(0.92f, 0.03f + i * 0.02f, 0.008f, quiet);
        float title = 0.36f;
        float subtitle = 0.22f;
        p.text(on ? 0.5f - title / 2 : 0.18f, 0.033f, title, accent);
        p.text(on ? 0.5f - subtitle / 2 : 0.18f, 0.064f, subtitle, accent);
        for (int i = 0; i < 6; i++) {
            float y = 0.15f + i * 0.13f;
            p.dot(0.12f, y + 0.02f, 0.045f, quiet);
            p.text(0.24f, y, 0.5f, quiet);
            p.text(0.24f, y + 0.035f, 0.32f, quiet);
        }
    }

    private static void chatListTitle(PicturePair.Pen p, boolean on) {
        int quiet = p.palette.quiet;
        for (int i = 0; i < 3; i++) p.box(0.07f, 0.035f + i * 0.02f, 0.09f, 0.008f, 0.004f, quiet);
        p.text(0.24f, 0.045f, on ? 0.5f : 0.34f, p.palette.changed);
        chats(p, 0.11f, 7);
    }

    /** The chat list over a picture: a sun and two hills behind the rows. */
    private static void listBackground(PicturePair.Pen p, boolean on) {
        if (on) {
            int accent = p.palette.changed;
            p.dot(0.75f, 0.3f, 0.1f, accent);
            p.box(0, 0.62f, 0.62f, 0.38f, 0.3f, accent);
            p.box(0.38f, 0.72f, 0.62f, 0.28f, 0.3f, accent);
        }
        listTop(p);
        chats(p, 0.11f, 7);
    }

    /** A chat over the wallpaper the other person picked, a moon and two hills, or over your own plain one. */
    private static void chatWallpaper(PicturePair.Pen p, boolean on) {
        if (!on) {
            int accent = p.palette.changed;
            p.dot(0.78f, 0.24f, 0.09f, accent);
            p.box(0, 0.66f, 0.6f, 0.34f, 0.3f, accent);
            p.box(0.42f, 0.74f, 0.58f, 0.26f, 0.3f, accent);
        }
        chatTop(p);
        bubble(p, 0.14f, 0.56f, 2, false, p.palette.quiet);
        bubble(p, 0.36f, 0.5f, 1, true, p.palette.quiet);
        bubble(p, 0.5f, 0.6f, 2, false, p.palette.quiet);
        composer(p);
    }

    /** Messages that answer others, the part they answer striped and patterned in the sender's colors, or plain. */
    private static void plainReplies(PicturePair.Pen p, boolean on) {
        chatTop(p);
        int quiet = p.palette.quiet;
        for (int i = 0; i < 3; i++) {
            float y = 0.14f + i * 0.245f;
            float width = i == 1 ? 0.58f : 0.7f;
            p.box(0.04f, y, width, 0.2f, 0.04f, p.palette.quieter);
            p.box(0.08f, y + 0.02f, 0.02f, 0.08f, 0.01f, on ? quiet : p.palette.changed);
            p.text(0.13f, y + 0.03f, width * 0.4f, on ? quiet : p.palette.changed);
            p.text(0.13f, y + 0.065f, width * 0.55f, quiet);
            if (!on) {
                p.box(0.08f, y + 0.045f, 0.02f, 0.03f, 0, p.palette.mid);
                for (int d = 0; d < 4; d++) {
                    p.dot(width - 0.12f + (d % 2) * 0.07f, y + 0.035f + (d / 2) * 0.04f, 0.014f, p.palette.changed);
                }
            }
            p.text(0.08f, y + 0.125f, width * 0.8f, quiet);
            p.text(0.08f, y + 0.16f, width * 0.5f, quiet);
        }
        composer(p);
    }

    /** The chat list with an emoji status after some names, or the Premium star in its place. */
    private static void emojiStatus(PicturePair.Pen p, boolean on) {
        listTop(p);
        chats(p, 0.11f, 7);
        for (int i = 0; i < 7; i += 3) {
            float y = 0.11f + i * 0.11f;
            if (on) p.ring(0.66f, y + 0.031f, 0.018f, p.palette.quiet);
            else p.dot(0.66f, y + 0.031f, 0.026f, p.palette.changed);
        }
    }

    /** Search with its tabs: Chats, then the public Channels, Apps and Posts, then the rest. */
    private static void myChatsSearch(PicturePair.Pen p, boolean on) {
        int quiet = p.palette.quiet;
        p.box(0.04f, 0.03f, 0.92f, 0.05f, 0.05f, p.palette.quieter);
        int count = on ? 3 : 6;
        for (int i = 0; i < count; i++) {
            boolean everyone = !on && i >= 1 && i <= 3;
            p.text(0.06f + i * 0.155f, 0.11f, 0.13f, everyone ? p.palette.changed : quiet);
        }
        p.box(0.06f, 0.14f, 0.13f, 0.006f, 0.003f, quiet);
        chats(p, 0.17f, 7);
    }

    /** The side menu slid in over the chat list: your picture and name, then its rows. */
    private static void sideMenu(PicturePair.Pen p, boolean on) {
        listTop(p);
        chats(p, 0.11f, 7);
        if (on) {
            int accent = p.palette.changed;
            p.box(0, 0, 0.78f, 1, 0, p.palette.quieter);
            p.dot(0.14f, 0.08f, 0.08f, accent);
            p.text(0.08f, 0.15f, 0.3f, accent);
            for (int i = 0; i < 6; i++) {
                float y = 0.24f + i * 0.08f;
                p.ring(0.1f, y + 0.011f, 0.03f, accent);
                p.text(0.2f, y, 0.36f, accent);
            }
        }
    }

    /** The chat list's top with search at the end, and the Downloads button beside it when [shown]. */
    private static void downloadsTop(PicturePair.Pen p, boolean shown) {
        listTop(p);
        p.ring(0.9f, 0.045f, 0.035f, p.palette.quiet);
        if (shown) {
            int accent = p.palette.changed;
            p.ring(0.76f, 0.045f, 0.035f, accent);
            p.box(0.755f, 0.03f, 0.01f, 0.022f, 0.005f, accent);
        }
        chats(p, 0.11f, 7);
    }

    /** The Downloads button while a file downloads, gone while the switch is on. */
    private static void downloadsButton(PicturePair.Pen p, boolean on) {
        downloadsTop(p, !on);
    }

    /** No Downloads button with nothing downloading, and the button kept there while the switch is on. */
    private static void alwaysDownloads(PicturePair.Pen p, boolean on) {
        downloadsTop(p, on);
    }

    /** The chat list scrolled down: the search field and folder tabs gone, or kept at the top. */
    private static void keepSearchField(PicturePair.Pen p, boolean on) {
        listTop(p);
        float y = 0.11f;
        if (on) {
            int accent = p.palette.changed;
            p.box(0.04f, 0.09f, 0.92f, 0.05f, 0.05f, p.palette.quieter);
            p.ring(0.1f, 0.115f, 0.018f, accent);
            p.text(0.15f, 0.104f, 0.3f, accent);
            for (int i = 0; i < 3; i++) p.text(0.06f + i * 0.31f, 0.16f, 0.16f, accent);
            y = 0.2f;
        }
        chats(p, y, on ? 6 : 7);
    }

    /** A chat's search bar with what was typed, and two small buttons at its end while the switch is on. */
    private static void searchOperators(PicturePair.Pen p, boolean on) {
        int quiet = p.palette.quiet;
        p.box(0, 0, 1, 0.1f, 0, p.palette.quieter);
        p.text(0.06f, 0.045f, 0.06f, quiet);
        p.text(0.18f, 0.045f, 0.34f, quiet);
        if (on) {
            p.box(0.62f, 0.03f, 0.12f, 0.04f, 0.02f, p.palette.changed);
            p.box(0.77f, 0.03f, 0.12f, 0.04f, 0.02f, p.palette.changed);
        }
        for (int i = 0; i < 4; i++) bubble(p, 0.16f + i * 0.17f, 0.6f, 3, i % 2 == 1, quiet);
        composer(p);
    }

    /** Messages with a row of reactions under each. */
    private static void reactionRows(PicturePair.Pen p, boolean on) {
        chatTop(p);
        float y = 0.14f;
        for (int i = 0; i < 3; i++) {
            boolean mine = i == 1;
            bubble(p, y, 0.6f, 2, mine, p.palette.quiet);
            y += 0.12f;
            if (!on) {
                float x = mine ? 0.6f : 0.06f;
                for (int r = 0; r < 2; r++) p.box(x + r * 0.16f, y, 0.14f, 0.04f, 0.04f, p.palette.changed);
                y += 0.06f;
            }
            y += 0.03f;
        }
        composer(p);
    }

    /**
     * A held message over the dimmed chat: the reaction row above it when [picker], in [pickerColor],
     * then its menu, ending in the emoji pack line when [note].
     */
    private static void heldMessage(PicturePair.Pen p, boolean picker, int pickerColor, boolean note) {
        int quiet = p.palette.quiet;
        p.fill(p.palette.quieter);
        float y = 0.2f;
        if (picker) {
            p.box(0.06f, y, 0.78f, 0.06f, 0.06f, p.palette.screen);
            for (int i = 0; i < 6; i++) p.dot(0.13f + i * 0.12f, y + 0.03f, 0.035f, pickerColor);
        }
        y += 0.08f;
        p.box(0.06f, y, 0.6f, 0.1f, 0.04f, p.palette.screen);
        p.text(0.1f, y + 0.025f, 0.46f, quiet);
        p.text(0.1f, y + 0.06f, 0.26f, quiet);
        y += 0.13f;
        int rows = 5;
        p.box(0.06f, y, 0.6f, 0.02f + rows * 0.06f + (note ? 0.06f : 0), 0.04f, p.palette.screen);
        for (int i = 0; i < rows; i++) {
            float row = y + 0.025f + i * 0.06f;
            p.ring(0.12f, row + 0.011f, 0.025f, quiet);
            p.text(0.19f, row, 0.3f, quiet);
        }
        if (note) {
            float row = y + 0.025f + rows * 0.06f;
            p.box(0.06f, row - 0.012f, 0.6f, 0.004f, 0, p.palette.quieter);
            p.text(0.1f, row + 0.005f, 0.48f, p.palette.changed);
        }
    }

    /** The reaction row over a held message. */
    private static void reactionPicker(PicturePair.Pen p, boolean on) {
        heldMessage(p, !on, p.palette.changed, false);
    }

    /** The line naming a message's emoji pack at the foot of its held menu. */
    private static void emojiPackNote(PicturePair.Pen p, boolean on) {
        heldMessage(p, true, p.palette.quiet, !on);
    }

    /** No translate bar in a chat in your own language, and the bar there anyway while the switch is on. */
    private static void alwaysTranslateBar(PicturePair.Pen p, boolean on) {
        translateBar(p, !on);
    }

    /** A view-once photo: covered with its timer, or shown clearly. */
    private static void timedMedia(PicturePair.Pen p, boolean on) {
        chatTop(p);
        bubble(p, 0.14f, 0.6f, 2, false, p.palette.quiet);
        float x = 0.04f;
        float y = 0.3f;
        float width = 0.6f;
        float height = 0.3f;
        if (on) {
            p.box(x, y, width, height, 0.04f, p.palette.changed);
            p.dot(x + 0.45f, y + 0.07f, 0.05f, p.palette.screen);
            p.box(x + 0.05f, y + 0.18f, 0.3f, 0.1f, 0.15f, p.palette.screen);
        } else {
            p.box(x, y, width, height, 0.04f, p.palette.quieter);
            p.ring(x + width / 2, y + height / 2, 0.07f, p.palette.quiet);
        }
        composer(p);
    }

    /** A message whose letters carry towers of marks that run over the ones around it, or plain ones. */
    private static void stackedMarks(PicturePair.Pen p, boolean on) {
        chatTop(p);
        bubble(p, 0.16f, 0.7f, 2, false, p.palette.quiet);
        bubble(p, 0.38f, 0.76f, 1, false, p.palette.changed);
        bubble(p, 0.56f, 0.6f, 3, false, p.palette.quiet);
        if (!on) {
            for (int i = 0; i < 11; i++) {
                float up = 0.05f + (i * 7 % 5) * 0.022f;
                float down = 0.04f + (i * 3 % 4) * 0.024f;
                p.box(0.09f + i * 0.054f, 0.4f - up, 0.014f, up + down, 0.007f, p.palette.changed);
            }
        }
        composer(p);
    }

    /** A chat with the small round buttons above its message box, [shown] of them, the last one new. */
    private static void floatingButtons(PicturePair.Pen p, int shown, boolean on) {
        chatTop(p);
        bubble(p, 0.14f, 0.7f, 2, false, p.palette.quiet);
        bubble(p, 0.32f, 0.6f, 3, false, p.palette.quiet);
        bubble(p, 0.54f, 0.5f, 1, true, p.palette.quiet);
        int count = on ? shown : shown - 1;
        for (int i = 0; i < count; i++) {
            float y = 0.84f - i * 0.075f;
            int color = on && i == shown - 1 ? p.palette.changed : p.palette.quiet;
            p.ring(0.9f, y, 0.035f, color);
            p.dot(0.9f, y, 0.012f, color);
        }
        composer(p);
    }

    /** The round Search button above the message box. */
    private static void searchButton(PicturePair.Pen p, boolean on) {
        floatingButtons(p, 1, on);
    }

    /** The round Media button, beside the Search button above the message box. */
    private static void mediaButton(PicturePair.Pen p, boolean on) {
        floatingButtons(p, 2, on);
    }

    /** A kept message's deleted mark by its time, plain or in the accent. */
    private static void redDeleted(PicturePair.Pen p, boolean on) {
        chatTop(p);
        bubble(p, 0.14f, 0.7f, 2, false, p.palette.quiet);
        bubble(p, 0.32f, 0.6f, 2, false, p.palette.quiet);
        p.text(0.4f, 0.392f, 0.2f, on ? p.palette.changed : p.palette.quiet);
        bubble(p, 0.48f, 0.5f, 1, true, p.palette.quiet);
        composer(p);
    }

    /** A kept message with its deleted mark: at full strength like its neighbors, or the whole bubble faded. */
    private static void fadedDeleted(PicturePair.Pen p, boolean on) {
        chatTop(p);
        bubble(p, 0.14f, 0.7f, 2, false, p.palette.quiet);
        bubble(p, 0.32f, 0.6f, 2, false, on ? p.palette.quieter : p.palette.quiet);
        p.text(0.4f, 0.392f, 0.2f, on ? p.palette.quieter : p.palette.changed);
        bubble(p, 0.48f, 0.5f, 1, true, p.palette.quiet);
        composer(p);
    }

    /** Songs on a profile, each with its artist, and the day it was added after the artist while the switch is on. */
    private static void songDates(PicturePair.Pen p, boolean on) {
        int quiet = p.palette.quiet;
        p.box(0, 0, 1, 0.34f, 0, p.palette.quieter);
        p.dot(0.5f, 0.14f, 0.15f, quiet);
        p.text(0.32f, 0.25f, 0.36f, quiet);
        for (int i = 0; i < 4; i++) {
            float y = 0.4f + i * 0.11f;
            p.box(0.06f, y, 0.12f, 0.07f, 0.02f, quiet);
            p.text(0.24f, y + 0.01f, 0.44f, quiet);
            p.text(0.24f, y + 0.045f, 0.2f, quiet);
            if (on) p.text(0.47f, y + 0.045f, 0.18f, p.palette.changed);
        }
    }

    /** Files in a chat: a plain round icon each, or their own icon and a preview of the file. */
    private static void fileIcons(PicturePair.Pen p, boolean on) {
        chatTop(p);
        for (int i = 0; i < 3; i++) {
            float y = 0.14f + i * 0.14f;
            p.box(0.04f, y, 0.7f, 0.11f, 0.04f, p.palette.quieter);
            if (on) p.box(0.07f, y + 0.015f, 0.14f, 0.08f, 0.02f, p.palette.changed);
            else p.dot(0.14f, y + 0.055f, 0.07f, p.palette.quiet);
            p.text(0.26f, y + 0.03f, 0.36f, p.palette.quiet);
            p.text(0.26f, y + 0.065f, 0.2f, p.palette.quiet);
        }
        composer(p);
    }

    /** Shared media's Files tab under its row of tabs: every file, or a search box and the picked type's files. */
    private static void fileTypes(PicturePair.Pen p, boolean on) {
        chatTop(p);
        for (int i = 0; i < 4; i++) p.text(0.06f + i * 0.24f, 0.14f, 0.14f, i == 1 ? p.palette.mid : p.palette.quieter);
        float top = 0.2f;
        if (on) {
            p.box(0.04f, 0.2f, 0.92f, 0.07f, 0.035f, p.palette.quieter);
            p.ring(0.1f, 0.235f, 0.018f, p.palette.changed);
            p.text(0.16f, 0.225f, 0.3f, p.palette.changed);
            for (int i = 0; i < 4; i++) p.box(0.04f + i * 0.235f, 0.29f, 0.215f, 0.05f, 0.025f, i == 1 ? p.palette.changed : p.palette.quieter);
            top = 0.38f;
        }
        // The shapes stand for the kinds of file; with one picked, only its own are left.
        for (int i = 0; i < 4; i++) {
            float y = top + i * 0.13f;
            if (on || i % 2 == 0) p.box(0.06f, y, 0.12f, 0.08f, 0.02f, p.palette.quiet);
            else p.dot(0.12f, y + 0.04f, 0.05f, p.palette.quiet);
            p.text(0.24f, y + 0.015f, 0.4f, p.palette.quiet);
            p.text(0.24f, y + 0.055f, 0.24f, p.palette.quieter);
        }
    }

    /** Two posts in a channel. */
    private static void channelPosts(PicturePair.Pen p) {
        for (int i = 0; i < 2; i++) {
            float y = 0.13f + i * 0.33f;
            p.box(0.04f, y, 0.8f, 0.3f, 0.04f, p.palette.quieter);
            p.box(0.08f, y + 0.02f, 0.72f, 0.16f, 0.02f, p.palette.quiet);
            p.text(0.08f, y + 0.21f, 0.6f, p.palette.quiet);
            p.text(0.08f, y + 0.25f, 0.4f, p.palette.quiet);
        }
    }

    /** A joined channel's bottom bar, Mute in the middle with Search and Info beside it. */
    private static void channelMute(PicturePair.Pen p, boolean on) {
        chatTop(p);
        channelPosts(p);
        if (!on) {
            int accent = p.palette.changed;
            p.box(0, 0.9f, 1, 0.1f, 0, p.palette.quieter);
            p.text(0.36f, 0.945f, 0.28f, accent);
            p.ring(0.1f, 0.95f, 0.035f, accent);
            p.ring(0.9f, 0.95f, 0.035f, accent);
        }
    }

    /** A channel's bottom bar: Telegram's News menu in the middle, or the plain Join and Mute text. */
    private static void classicChannelBar(PicturePair.Pen p, boolean on) {
        chatTop(p);
        channelPosts(p);
        p.box(0, 0.9f, 1, 0.1f, 0, p.palette.quieter);
        int accent = p.palette.changed;
        if (on) {
            p.text(0.38f, 0.945f, 0.24f, accent);
        } else {
            p.box(0.26f, 0.915f, 0.48f, 0.07f, 0.035f, accent);
            p.text(0.34f, 0.945f, 0.24f, p.palette.quieter);
            p.dot(0.66f, 0.95f, 0.015f, p.palette.quieter);
        }
    }

    /** The round share button beside each channel post. */
    private static void channelShare(PicturePair.Pen p, boolean on) {
        chatTop(p);
        channelPosts(p);
        if (!on) {
            for (int i = 0; i < 2; i++) p.dot(0.91f, 0.39f + i * 0.33f, 0.04f, p.palette.changed);
        }
        p.box(0, 0.9f, 1, 0.1f, 0, p.palette.quieter);
        p.text(0.36f, 0.945f, 0.28f, p.palette.quiet);
    }

    /** A short chat list with Telegram's list of contacts under it. */
    private static void contactsBlock(PicturePair.Pen p, boolean on) {
        listTop(p);
        chats(p, 0.11f, 3);
        if (!on) {
            int accent = p.palette.changed;
            p.text(0.06f, 0.47f, 0.4f, accent);
            for (int i = 0; i < 4; i++) {
                float y = 0.52f + i * 0.09f;
                p.dot(0.12f, y + 0.03f, 0.06f, accent);
                p.text(0.24f, y + 0.02f, 0.4f, accent);
            }
        }
    }

    /** Five folder tabs: running off the screen's edge, or shrunk until all of them fit. */
    private static void fitAllTabs(PicturePair.Pen p, boolean on) {
        listTop(p);
        int accent = p.palette.changed;
        float width = on ? 0.12f : 0.18f;
        for (int i = 0; i < (on ? 5 : 4); i++) {
            float x = 0.06f + i * (on ? 0.18f : 0.27f);
            p.text(x, 0.115f, Math.min(width, 0.97f - x), accent);
        }
        p.box(0.06f, 0.145f, width, 0.006f, 0.003f, p.palette.quiet);
        chats(p, 0.17f, 7);
    }

    /** The folder tabs over the chat list, or just above the bar at the bottom. */
    private static void folderTabsBottom(PicturePair.Pen p, boolean on) {
        listTop(p);
        float tabs = on ? 0.855f : 0.115f;
        for (int i = 0; i < 3; i++) p.text(0.06f + i * 0.31f, tabs, 0.16f, p.palette.changed);
        p.box(0.06f, tabs + 0.03f, 0.16f, 0.006f, 0.003f, p.palette.changed);
        chats(p, on ? 0.11f : 0.17f, 6);
        p.box(0, 0.9f, 1, 0.1f, 0, p.palette.quieter);
        for (int i = 0; i < 4; i++) p.ring((i + 0.5f) / 4, 0.95f, 0.04f, p.palette.quiet);
    }

    /** The folder tabs, with a small icon in front of each name while the switch is on. */
    private static void folderTabIcons(PicturePair.Pen p, boolean on) {
        listTop(p);
        int quiet = p.palette.quiet;
        for (int i = 0; i < 3; i++) {
            float x = 0.06f + i * 0.31f;
            if (on) p.ring(x + 0.025f, 0.126f, 0.022f, p.palette.changed);
            p.text(on ? x + 0.07f : x, 0.115f, 0.16f, quiet);
        }
        p.box(0.06f, 0.145f, on ? 0.23f : 0.16f, 0.006f, 0.003f, quiet);
        chats(p, 0.17f, 7);
    }

    /** A forwarded message, with the date it was first sent after its Forwarded from line. */
    private static void forwardDates(PicturePair.Pen p, boolean on) {
        chatTop(p);
        bubble(p, 0.14f, 0.6f, 2, false, p.palette.quiet);
        float y = 0.32f;
        p.box(0.04f, y, 0.8f, 0.17f, 0.04f, p.palette.quieter);
        p.text(0.08f, y + 0.02f, 0.3f, p.palette.quiet);
        if (on) p.text(0.41f, y + 0.02f, 0.3f, p.palette.changed);
        for (int i = 0; i < 3; i++) p.text(0.08f, y + 0.06f + i * 0.035f, i == 2 ? 0.4f : 0.68f, p.palette.quiet);
        bubble(p, 0.56f, 0.5f, 1, true, p.palette.quiet);
        composer(p);
    }

    /** A channel post, with how often it was forwarded after its view count along the bottom. */
    private static void forwardCounts(PicturePair.Pen p, boolean on) {
        chatTop(p);
        int quiet = p.palette.quiet;
        float y = 0.16f;
        p.box(0.04f, y, 0.84f, 0.3f, 0.04f, p.palette.quieter);
        for (int i = 0; i < 5; i++) p.text(0.08f, y + 0.03f + i * 0.04f, i == 4 ? 0.42f : 0.72f, quiet);
        // The eye and the view count shift along to leave room for the arrow and the count.
        float row = y + 0.255f;
        float eye = on ? 0.4f : 0.54f;
        p.ring(eye, row + 0.011f, 0.018f, quiet);
        p.text(eye + 0.035f, row, 0.08f, quiet);
        if (on) {
            p.ring(0.58f, row + 0.011f, 0.018f, p.palette.changed);
            p.text(0.615f, row, 0.06f, p.palette.changed);
        }
        p.text(0.7f, row, 0.12f, quiet);
        bubble(p, 0.52f, 0.84f, 3, false, quiet);
        composer(p);
    }

    /** A channel's profile, with a row of similar channels under its details. */
    private static void recommendations(PicturePair.Pen p, boolean on) {
        int quiet = p.palette.quiet;
        p.box(0, 0, 1, 0.34f, 0, p.palette.quieter);
        p.dot(0.5f, 0.14f, 0.15f, quiet);
        p.text(0.32f, 0.25f, 0.36f, quiet);
        p.text(0.38f, 0.29f, 0.24f, quiet);
        for (int i = 0; i < 2; i++) {
            p.text(0.08f, 0.4f + i * 0.1f, 0.5f, quiet);
            p.text(0.08f, 0.435f + i * 0.1f, 0.24f, quiet);
        }
        if (!on) {
            int accent = p.palette.changed;
            p.text(0.08f, 0.62f, 0.4f, accent);
            for (int i = 0; i < 4; i++) {
                float x = 0.16f + i * 0.23f;
                p.dot(x, 0.7f, 0.08f, accent);
                p.text(x - 0.08f, 0.76f, 0.16f, accent);
            }
        }
    }
}
