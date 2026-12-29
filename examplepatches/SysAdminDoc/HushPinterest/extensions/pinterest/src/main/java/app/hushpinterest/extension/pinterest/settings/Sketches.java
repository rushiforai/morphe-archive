/*
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 */
package app.hushpinterest.extension.pinterest.settings;

import android.graphics.Color;

import androidx.annotation.Nullable;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

import app.hushpinterest.extension.shared.L10n;
import app.hushpinterest.extension.shared.settings.BooleanSetting;

/**
 * A sketch of what each switch or choice that changes how Pinterest looks does, by its row's key: a
 * plain home feed, pin, search, profile or sheet in quiet shapes, with the part the row changes in
 * the accent. Pins are plain rounded blocks; nothing here is Pinterest's own artwork.
 */
final class Sketches {
    /** Draws one screen of a picture, the switch [on] or off. */
    interface Sketch {
        void draw(PicturePair.Pen pen, boolean on);
    }

    /** A label under one screen of a picture, in the phone's language. */
    interface Label {
        CharSequence get();
    }

    /** The two labels a choice's picture shows in place of Off and On: Pinterest's own, then the one drawn. */
    static final class Labels {
        final Label first;
        final Label second;

        Labels(Label first, Label second) {
            this.first = first;
            this.second = second;
        }
    }

    /** The top of the bottom bar, in fractions of the screen's height. */
    private static final float BAR = 0.915f;
    /** The page, a sheet or bar and the shapes on them in Pinterest's dark mode, for the black switches. */
    private static final int DARK_PAGE = 0xFF141414;
    private static final int DARK_GREY = 0xFF3A3A3A;
    private static final int DARK_SHAPE = 0xFF5A5A5A;
    /** The red of Pinterest's Follow and Done buttons. */
    private static final int PINTEREST_RED = 0xFFE60023;

    /** The labels of the choices' pictures by their rows' keys, filled by build() before BY_KEY is set. */
    private static final Map<String, Labels> CHOICE_LABELS = new LinkedHashMap<>();
    private static final Map<String, Sketch> BY_KEY = build();

    private Sketches() {
    }

    /** The sketch for [key]'s row, or null when it has none. */
    @Nullable
    static Sketch of(@Nullable String key) {
        return key == null ? null : BY_KEY.get(key);
    }

    /** The labels [key]'s picture shows in place of Off and On, or null for a switch's. */
    @Nullable
    static Labels labels(@Nullable String key) {
        return key == null ? null : CHOICE_LABELS.get(key);
    }

    /** Every key with a sketch, in page order. */
    static Iterable<String> keys() {
        return BY_KEY.keySet();
    }

    private static Map<String, Sketch> build() {
        Map<String, Sketch> sketches = new LinkedHashMap<>();
        // Feed
        put(sketches, Settings.HIDE_ADS, Sketches::filtered);
        put(sketches, Settings.HIDE_AI_PINS, Sketches::filtered);
        put(sketches, Settings.HIDE_AI_SELF_DESCRIBED, Sketches::filtered);
        put(sketches, Settings.BLUR_AI_PINS, Sketches::blurred);
        put(sketches, Settings.HIDE_SHOPPING, Sketches::filtered);
        put(sketches, Settings.HIDE_PAID_LINKS, Sketches::filtered);
        put(sketches, Settings.HIDE_VIDEO_PINS, Sketches::filtered);
        put(sketches, Settings.HIDE_SAVED_PINS, Sketches::filtered);
        put(sketches, Settings.HIDE_SAVED_PINS_ELSEWHERE, Sketches::filteredInSearch);
        put(sketches, Settings.HIDE_SEEN_PINS, Sketches::filtered);
        put(sketches, Settings.HIDE_SEEN_PINS_SEARCH, Sketches::filteredInSearch);
        put(sketches, Settings.HIDE_BLOCKED_PEOPLE, Sketches::filtered);
        put(sketches, Settings.HIDE_HOME_SUGGESTIONS, Sketches::homeSuggestions);
        put(sketches, Settings.HIDE_REFINE_SEARCH, Sketches::refineSearch);
        put(sketches, Settings.BLUR_MUTED_PINS, Sketches::blurred);
        put(sketches, Settings.BLUR_BLOCKED_PINS, Sketches::blurred);
        put(sketches, Settings.HIDE_REFRESH_PILL, Sketches::refreshPill);
        choice(sketches, "action_ai_label", () -> L10n.t("Pinterest's label"), () -> L10n.t("AI"), Sketches::aiLabel);
        // Actions
        put(sketches, Settings.DOWNLOAD_PINS, (p, on) -> pinMenu(p, on ? 6 : 5, on ? 1 : -1, 1));
        put(sketches, Settings.DOWNLOAD_BOARD, Sketches::boardMenu);
        put(sketches, Settings.LONG_PRESS_DOWNLOAD, Sketches::longPressAdded);
        put(sketches, Settings.LONG_PRESS_VIEW, Sketches::longPressAdded);
        put(sketches, Settings.LONG_PRESS_COPY, Sketches::longPressAdded);
        put(sketches, Settings.LONG_PRESS_DELETE, Sketches::longPressAdded);
        put(sketches, Settings.SYSTEM_SHARE, Sketches::shareSheet);
        put(sketches, Settings.COPY_IMAGE, (p, on) -> pinMenu(p, on ? 6 : 5, on ? 2 : -1, 1));
        put(sketches, Settings.SHARE_IMAGE, (p, on) -> pinMenu(p, on ? 6 : 5, on ? 3 : -1, 1));
        put(sketches, Settings.VIEWER_ARROWS, Sketches::viewerArrows);
        put(sketches, Settings.LONG_PRESS_HIDE_SAVE, (p, on) -> longPressMenu(p, on, 0));
        put(sketches, Settings.LONG_PRESS_HIDE_SEND, (p, on) -> longPressMenu(p, on, 1));
        put(sketches, Settings.LONG_PRESS_HIDE_SEND_APP, (p, on) -> longPressMenu(p, on, 2));
        put(sketches, Settings.LONG_PRESS_HIDE_SEARCH, (p, on) -> longPressMenu(p, on, 3));
        put(sketches, Settings.LONG_PRESS_HIDE_SEE_MORE, Sketches::longPressSeeMore);
        choice(sketches, "action_long_press_menu", () -> L10n.t("Round menu"),
                () -> L10n.t("List of buttons"), Sketches::longPressList);
        put(sketches, Settings.HIDE_SCREENSHOT_SHARE, Sketches::screenshotShare);
        // Interface: search and the bars
        put(sketches, Settings.HIDE_ASSISTANT, Sketches::assistant);
        put(sketches, Settings.HIDE_AI_TIPS, (p, on) -> pinPage(p, AI_TIP, !on));
        put(sketches, Settings.HIDE_SEARCH_HISTORY, Sketches::searchHistory);
        put(sketches, Settings.BLANK_SEARCH_PAGE, Sketches::blankSearch);
        put(sketches, Settings.HIDE_SEARCH_SUGGESTIONS, Sketches::searchSuggestions);
        put(sketches, Settings.SEARCH_BAR_TOP, Sketches::searchBarTop);
        put(sketches, Settings.SEARCH_TAB_KEYBOARD, Sketches::searchKeyboard);
        put(sketches, Settings.HIDE_NAV_CREATE, (p, on) -> navButton(p, on, 2));
        put(sketches, Settings.HIDE_NAV_NOTIFICATIONS, (p, on) -> navButton(p, on, 3));
        put(sketches, Settings.HIDE_NAV_SEARCH, (p, on) -> navButton(p, on, 1));
        put(sketches, Settings.MESSAGES_TAB, Sketches::messagesTab);
        put(sketches, Settings.HIDE_BAR_NAMES, Sketches::barNames);
        put(sketches, Settings.HIDE_HOME_TABS, Sketches::homeTabs);
        put(sketches, Settings.HIDE_NAV_BADGE, Sketches::navBadge);
        choice(sketches, "action_nav_badge_color", () -> L10n.t("Pinterest's red"), () -> L10n.t("Your color"),
                Sketches::navBadgeColor);
        put(sketches, Settings.HIDE_HEADER_BUTTONS, Sketches::headerButtons);
        put(sketches, Settings.HIDE_CREATOR_HUB, Sketches::creatorHub);
        // Interface: dark mode
        put(sketches, Settings.BLACK_BOTTOM_BAR, (p, on) -> black(p, on, Sketches::bottomBarArea));
        put(sketches, Settings.BLACK_GESTURE_STRIP, (p, on) -> black(p, on, Sketches::gestureStripArea));
        put(sketches, Settings.BLACK_COMMENTS, (p, on) -> black(p, on, Sketches::commentsArea));
        put(sketches, Settings.BLACK_PIN_MENU, (p, on) -> black(p, on, Sketches::pinMenuArea));
        put(sketches, Settings.BLACK_SAVE_SHEET, (p, on) -> black(p, on, Sketches::saveSheetArea));
        put(sketches, Settings.BLACK_SHEETS, (p, on) -> black(p, on, Sketches::createSheetArea));
        put(sketches, Settings.BLACK_BOARDS, (p, on) -> black(p, on, Sketches::boardBarArea));
        put(sketches, Settings.BLACK_TOASTS, (p, on) -> black(p, on, Sketches::toastArea));
        put(sketches, Settings.BLACK_BUTTONS, (p, on) -> black(p, on, Sketches::profileButtonsArea));
        put(sketches, Settings.TRANSPARENT_GESTURE_BAR, Sketches::transparentGestureBar);
        put(sketches, Settings.TRANSPARENT_STATUS_BAR, Sketches::transparentStatusBar);
        // Interface: a pin you open
        put(sketches, Settings.HIDE_CLOSEUP_BACK, (p, on) -> pinPage(p, BACK, !on));
        put(sketches, Settings.HIDE_CLOSEUP_LENS, (p, on) -> pinPage(p, LENS, !on));
        put(sketches, Settings.HIDE_CLOSEUP_SEARCH_LABEL, (p, on) -> pinPage(p, LENS_LABEL, !on));
        put(sketches, Settings.HIDE_CLOSEUP_LIKE, (p, on) -> pinPage(p, LIKE, !on));
        put(sketches, Settings.HIDE_CLOSEUP_COMMENTS, (p, on) -> pinPage(p, COMMENT, !on));
        put(sketches, Settings.HIDE_CLOSEUP_SHARE, (p, on) -> pinPage(p, SHARE, !on));
        put(sketches, Settings.HIDE_CLOSEUP_MORE, (p, on) -> pinPage(p, MORE, !on));
        put(sketches, Settings.HIDE_CLOSEUP_REMIX, (p, on) -> pinPage(p, REMIX, !on));
        put(sketches, Settings.HIDE_CLOSEUP_SHUFFLES, (p, on) -> pinPage(p, SHUFFLES, !on));
        put(sketches, Settings.HIDE_CLOSEUP_REMIXED_FROM, (p, on) -> pinPage(p, REMIXED_FROM, !on));
        put(sketches, Settings.HIDE_CLOSEUP_VISIT_SITE, (p, on) -> pinPage(p, VISIT, !on));
        put(sketches, Settings.SMALLER_SAVE_BUTTON, Sketches::smallerSave);
        choice(sketches, "action_save_button_color", () -> L10n.t("Pinterest's red"), () -> L10n.t("Your color"),
                Sketches::saveButtonColor);
        put(sketches, Settings.SAVE_COLOR_ON_RED_BUTTONS, Sketches::saveColorElsewhere);
        put(sketches, Settings.HIDE_CREATOR_NAME, (p, on) -> pinPage(p, CREATOR_NAME, !on));
        put(sketches, Settings.HIDE_PIN_AUTHOR, (p, on) -> pinPage(p, AUTHOR, !on));
        put(sketches, Settings.HIDE_PIN_DESCRIPTION, (p, on) -> pinPage(p, DESCRIPTION, !on));
        put(sketches, Settings.HIDE_GRID_TITLES, Sketches::gridTitles);
        put(sketches, Settings.HIDE_GRID_MENU_BUTTON, Sketches::gridMenuButton);
        put(sketches, Settings.SHOW_IMAGE_SIZE, (p, on) -> pinPage(p, SIZE, on));
        choice(sketches, "action_image_size_shows", () -> L10n.t("Width and height"),
                () -> L10n.t("Width, height and file size"), Sketches::imageSizeShows);
        put(sketches, Settings.PIN_PAGE_ARROWS, (p, on) -> pinPage(p, ARROWS, on));
        put(sketches, Settings.PLAIN_ARROWS, Sketches::plainArrows);
        put(sketches, Settings.SWIPE_BETWEEN_PINS, Sketches::swipeBetweenPins);
        put(sketches, Settings.PIN_PAGE_FULL_SCREEN, Sketches::pinPageFullScreen);
        put(sketches, Settings.FULL_SIZE_PROFILE_PHOTOS, Sketches::fullSizePhoto);
        put(sketches, Settings.BEST_VIDEO_QUALITY, Sketches::sharper);
        put(sketches, Settings.NO_PIN_VIDEO_AUTOPLAY, Sketches::autoplay);
        put(sketches, Settings.HIDE_HIGHLIGHT_RING, (p, on) -> pinPage(p, RING, !on));
        put(sketches, Settings.HIDE_VISUAL_SEARCH_THUMBNAILS, (p, on) -> pinPage(p, THUMBNAILS, !on));
        put(sketches, Settings.HIDE_RELATED_PINS, (p, on) -> pinPage(p, RELATED, !on));
        put(sketches, Settings.FOLD_RELATED_PINS, (p, on) -> pinPage(p, FOLDED, on));
        // Interface: the look of the whole app
        put(sketches, Settings.CUSTOM_SPLASH_LOGO, Sketches::splashLogo);
        put(sketches, Settings.HIDE_HOLIDAY_ANIMATION, Sketches::holidayAnimation);
        put(sketches, Settings.CUSTOM_FONT, Sketches::font);
        // Interface: board tabs on Home
        put(sketches, Settings.HIDE_BOARD_TAB_BUTTON, (p, on) -> boardTab(p, on, true));
        put(sketches, Settings.HIDE_BOARD_TAB_SUBTITLE, (p, on) -> boardTab(p, on, false));
        put(sketches, Settings.BOARD_TAB_COVERS, Sketches::boardTabCover);
        choice(sketches, "action_board_tab_position", () -> L10n.t("Where Pinterest puts it"),
                () -> L10n.t("Top center"), Sketches::boardNamePosition);
        // Interface: pin menus
        put(sketches, Settings.HIDE_PIN_MENU_COLLAGE, (p, on) -> pinMenu(p, on ? 4 : 6, on ? -1 : 2, 2));
        put(sketches, Settings.HIDE_PIN_MENU_VISUAL_SEARCH, (p, on) -> pinMenu(p, on ? 5 : 6, on ? -1 : 1, 1));
        put(sketches, Settings.HIDE_PIN_MENU_PIN_BOOST, (p, on) -> pinMenu(p, on ? 5 : 6, on ? -1 : 4, 1));
        put(sketches, Settings.HIDE_PIN_MENU_ROWS, (p, on) -> pinMenu(p, on ? 3 : 6, on ? -1 : 3, 3));
        // Interface: comments
        put(sketches, Settings.HIDE_COMMENTS, (p, on) -> pinPage(p, COMMENTS, !on));
        put(sketches, Settings.HIDE_SUGGESTED_REPLIES, Sketches::suggestedReplies);
        put(sketches, Settings.HIDE_COMMENT_PREVIEWS, (p, on) -> pinPage(p, PREVIEWS, !on));
        put(sketches, Settings.HIDE_TOPIC_SUGGESTIONS, (p, on) -> pinPage(p, TOPICS, !on));
        // Interface: pop-ups, tips and toasts
        put(sketches, Settings.QUIET_EMAIL_REMINDER, (p, on) -> promptCard(p, on, 1));
        put(sketches, Settings.HIDE_SURVEY_PROMPTS, (p, on) -> promptCard(p, on, 2));
        put(sketches, Settings.HIDE_POPUP_BANNERS, Sketches::popupBanner);
        put(sketches, Settings.HIDE_OFFLINE_BANNER, Sketches::offlineBanner);
        put(sketches, Settings.HIDE_TIPS, Sketches::tips);
        put(sketches, Settings.HIDE_SAVE_BUTTON_HINT, Sketches::saveButtonHint);
        put(sketches, Settings.HIDE_SAVE_TOASTS, (p, on) -> toast(p, on, false));
        put(sketches, Settings.HIDE_DOWNLOAD_TOASTS, (p, on) -> toast(p, on, true));
        // Interface: saving
        put(sketches, Settings.ORIGINAL_IMAGES, Sketches::sharper);
        put(sketches, Settings.SHOW_POSTED_DATE, (p, on) -> pinPage(p, DATE, on));
        put(sketches, Settings.HIDE_SUGGESTED_BOARDS, Sketches::suggestedBoards);
        put(sketches, Settings.EXPAND_BOARD_LIST, Sketches::boardList);
        choice(sketches, "action_board_sheet_size", () -> L10n.t("Pinterest's own height"),
                () -> L10n.t("Full screen"), Sketches::boardSheetHeight);
        put(sketches, Settings.BOARD_SEARCH, Sketches::boardSearch);
        put(sketches, Settings.BOARD_ORDER_WHEN_SAVING, Sketches::boardOrder);
        // Notifications
        put(sketches, Settings.HIDE_INBOX_UPDATES, Sketches::inboxUpdates);
        // Updates
        put(sketches, Settings.DISABLE_UPDATE_NAG, (p, on) -> promptCard(p, on, 2));
        return Collections.unmodifiableMap(sketches);
    }

    private static void put(Map<String, Sketch> sketches, BooleanSetting setting, Sketch sketch) {
        sketches.put(setting.key, sketch);
    }

    /** A choice row's picture, by its row's key: Pinterest's own as [first], and the one drawn as [second]. */
    private static void choice(Map<String, Sketch> sketches, String key, Label first, Label second, Sketch sketch) {
        sketches.put(key, sketch);
        CHOICE_LABELS.put(key, new Labels(first, second));
    }

    // ---- The pieces every screen is built from ----

    /**
     * The bottom bar: Home, Search, Create, Notifications and your profile, spread across it,
     * leaving out [hidden] (or none for -1), the [marked] one (or none) in the accent.
     */
    private static void bottomBar(PicturePair.Pen p, int hidden, int marked, int barColor) {
        p.box(0, BAR, 1, 1 - BAR, 0, barColor);
        int count = hidden >= 0 ? 4 : 5;
        int slot = 0;
        for (int icon = 0; icon < 5; icon++) {
            if (icon == hidden) continue;
            float x = (slot + 0.5f) / count;
            slot++;
            navIcon(p, icon, x, BAR + 0.042f, icon == marked ? p.palette.changed : p.palette.quiet);
        }
    }

    private static void navIcon(PicturePair.Pen p, int icon, float x, float y, int color) {
        switch (icon) {
            case 0: p.box(x - 0.035f, y - 0.017f, 0.07f, 0.036f, 0.012f, color); break;
            case 1: p.ring(x, y, 0.032f, color); break;
            case 2:
                p.box(x - 0.04f, y - 0.004f, 0.08f, 0.009f, 0.005f, color);
                p.box(x - 0.0045f, y - 0.022f, 0.009f, 0.045f, 0.005f, color);
                break;
            case 3:
                p.box(x - 0.03f, y - 0.018f, 0.06f, 0.034f, 0.025f, color);
                p.dot(x, y + 0.022f, 0.01f, color);
                break;
            default: p.dot(x, y, 0.036f, color);
        }
    }

    /** Pin heights in the grid's two columns, in fractions of the screen's height. */
    private static final float[][] COLUMNS = {{0.2f, 0.15f, 0.24f, 0.18f, 0.2f}, {0.14f, 0.23f, 0.17f, 0.22f, 0.16f}};

    /** Draws one pin of the grid, or leaves it out (false) so the pins under it close up. */
    private interface PinDraw {
        boolean draw(PicturePair.Pen pen, float x, float y, float width, float height);
    }

    /**
     * Home's grid of pins in two columns from [top] down: pin [special] (counting down the left
     * column, then the right, or -1 for none) drawn by [special draw], each pin with a title line
     * under it when [titles] and the three dots at that line's end when [dots].
     */
    private static void grid(PicturePair.Pen p, float top, int special, @Nullable PinDraw draw,
                             int titles, int dots) {
        int index = 0;
        for (int column = 0; column < 2; column++) {
            float x = column == 0 ? 0.035f : 0.52f;
            float width = 0.445f;
            float y = top;
            for (float height : COLUMNS[column]) {
                int at = index++;
                if (y > 1) continue;
                if (at == special && draw != null) {
                    if (!draw.draw(p, x, y, width, height)) continue;
                } else {
                    p.box(x, y, width, height, 0.06f, p.palette.quieter);
                }
                y += height + 0.012f;
                if (titles != 0 || dots != 0) {
                    if (titles != 0) p.text(x + 0.01f, y, 0.27f, titles);
                    if (dots != 0) for (int d = 0; d < 3; d++) p.dot(x + width - 0.08f + d * 0.035f, y + 0.011f, 0.011f, dots);
                    y += 0.035f;
                }
                y += 0.01f;
            }
        }
    }

    private static void grid(PicturePair.Pen p, float top) {
        grid(p, top, -1, null, p.palette.quiet, p.palette.quiet);
    }

    /** Home's row of tabs at the top: All, underlined, and two board names. */
    private static void homeTabsRow(PicturePair.Pen p, int color) {
        p.text(0.06f, 0.035f, 0.09f, color);
        p.box(0.06f, 0.065f, 0.09f, 0.008f, 0.004f, color);
        p.text(0.22f, 0.035f, 0.17f, color);
        p.text(0.46f, 0.035f, 0.15f, color);
    }

    /** The search bar along the top, with the lens at its start. */
    private static void searchBar(PicturePair.Pen p) {
        p.box(0.05f, 0.03f, 0.9f, 0.055f, 0.1f, p.palette.quieter);
        p.ring(0.11f, 0.0575f, 0.022f, p.palette.quiet);
    }

    /** A sheet that slides up from [top], over a page dimmed behind it. */
    private static void sheet(PicturePair.Pen p, float top, int color) {
        p.box(0, 0, 1, 1, 0, Color.argb(110, 0, 0, 0));
        p.box(0, top, 1, 1.05f - top, 0.06f, color);
        p.box(0.42f, top + 0.012f, 0.16f, 0.008f, 0.004f, p.palette.quiet);
    }

    /** A list of rows in a sheet: a small square and a line of text each. */
    private static void sheetRows(PicturePair.Pen p, float top, int count, int color) {
        for (int i = 0; i < count; i++) {
            float y = top + i * 0.065f;
            p.box(0.07f, y, 0.1f, 0.05f, 0.03f, color);
            p.text(0.22f, y + 0.015f, 0.4f, color);
        }
    }

    // ---- Feed ----

    /** A pin the switch takes out of Home: there while off, gone while on, the pins under it closing up. */
    private static void filtered(PicturePair.Pen p, boolean on) {
        homeTabsRow(p, p.palette.quiet);
        grid(p, 0.09f, 1, (pen, x, y, width, height) -> taken(pen, x, y, width, height, on), p.palette.quiet, 0);
        bottomBar(p, -1, -1, p.palette.screen);
    }

    /** The same in search results. */
    private static void filteredInSearch(PicturePair.Pen p, boolean on) {
        searchBar(p);
        grid(p, 0.11f, 1, (pen, x, y, width, height) -> taken(pen, x, y, width, height, on), p.palette.quiet, 0);
        bottomBar(p, -1, 1, p.palette.screen);
    }

    /** The pin a hide switch takes out, in the accent, or nothing (false) once it's on. */
    private static boolean taken(PicturePair.Pen p, float x, float y, float width, float height, boolean on) {
        if (on) return false;
        p.box(x, y, width, height, 0.06f, p.palette.changed);
        return true;
    }

    /** Pins the hide switches above it would take out: gone while off, blurred in place while on. */
    private static void blurred(PicturePair.Pen p, boolean on) {
        homeTabsRow(p, p.palette.quiet);
        grid(p, 0.09f, 6, (pen, x, y, width, height) -> {
            if (!on) return false;
            pen.box(x, y, width, height, 0.06f, pen.palette.mid);
            for (int band = 0; band < 4; band++) {
                pen.box(x, y + band * height / 4f, width, height / 8f, 0, pen.palette.quieter);
            }
            pen.outline(x, y, width, height, 0.06f, pen.palette.changed);
            pen.text(x + 0.08f, y + height / 2f - 0.011f, width - 0.16f, pen.palette.changed);
            return true;
        }, p.palette.quiet, 0);
        bottomBar(p, -1, -1, p.palette.screen);
    }

    /** A row of suggestions across Home between the pins while off. */
    private static void homeSuggestions(PicturePair.Pen p, boolean on) {
        homeTabsRow(p, p.palette.quiet);
        float top = 0.09f;
        if (!on) {
            int accent = p.palette.changed;
            p.text(0.05f, top + 0.005f, 0.5f, accent);
            for (int i = 0; i < 3; i++) p.box(0.035f + i * 0.315f, top + 0.04f, 0.29f, 0.12f, 0.06f, accent);
            top += 0.19f;
        }
        grid(p, top);
        bottomBar(p, -1, -1, p.palette.screen);
    }

    /** Lists of suggested searches inside the search results while off. */
    private static void refineSearch(PicturePair.Pen p, boolean on) {
        searchBar(p);
        float top = 0.11f;
        if (!on) {
            int accent = p.palette.changed;
            p.text(0.05f, top, 0.45f, accent);
            for (int i = 0; i < 4; i++) {
                p.box(0.05f + (i % 2) * 0.46f, top + 0.035f + (i / 2) * 0.06f, 0.43f, 0.048f, 0.1f, accent);
            }
            top += 0.17f;
        }
        grid(p, top);
        bottomBar(p, -1, 1, p.palette.screen);
    }

    /** The pill offering new pins at the top of Home while off. */
    private static void refreshPill(PicturePair.Pen p, boolean on) {
        homeTabsRow(p, p.palette.quiet);
        grid(p, 0.09f);
        if (!on) {
            p.box(0.28f, 0.11f, 0.44f, 0.05f, 0.12f, p.palette.changed);
            p.text(0.36f, 0.124f, 0.28f, p.palette.screen);
        }
        bottomBar(p, -1, -1, p.palette.screen);
    }

    // ---- Actions ----

    /**
     * A pin page's arrows: on their dark circles while off, and only the bare arrow, in the
     * accent, while on.
     */
    private static void plainArrows(PicturePair.Pen p, boolean on) {
        pinPage(p, ARROWS, false);
        int arrow = on ? p.palette.changed : Color.WHITE;
        if (!on) {
            p.dot(0.09f, 0.26f, 0.055f, p.palette.changed);
            p.dot(0.91f, 0.26f, 0.055f, p.palette.changed);
        }
        p.line(0.105f, 0.24f, 0.075f, 0.26f, arrow);
        p.line(0.075f, 0.26f, 0.105f, 0.28f, arrow);
        p.line(0.895f, 0.24f, 0.925f, 0.26f, arrow);
        p.line(0.925f, 0.26f, 0.895f, 0.28f, arrow);
    }

    /** A pin page with its arrows, and under the next one the full screen button, in the accent, while on. */
    private static void pinPageFullScreen(PicturePair.Pen p, boolean on) {
        pinPage(p, ARROWS, false);
        p.dot(0.09f, 0.22f, 0.05f, p.palette.quiet);
        p.dot(0.91f, 0.22f, 0.05f, p.palette.quiet);
        if (!on) return;
        p.dot(0.91f, 0.34f, 0.055f, p.palette.changed);
        for (int across = -1; across <= 1; across += 2) {
            for (int down = -1; down <= 1; down += 2) {
                float x = 0.91f + across * 0.024f, y = 0.34f + down * 0.014f;
                p.line(x, y, x, y - down * 0.009f, Color.WHITE);
                p.line(x, y, x - across * 0.015f, y, Color.WHITE);
            }
        }
    }

    /** A pin page that stays put while off, and halfway to the next pin, in the accent, while on. */
    private static void swipeBetweenPins(PicturePair.Pen p, boolean on) {
        pinCard(p, on ? -0.5f : 0.03f, p.palette.quieter);
        if (on) pinCard(p, 0.5f, p.palette.changed);
    }

    /** A pin's picture, its Save button and its first lines, as one page starting at [x]. */
    private static void pinCard(PicturePair.Pen p, float x, int picture) {
        p.box(x, 0.025f, 0.94f, 0.46f, 0.05f, picture);
        p.ring(x + 0.05f, 0.535f, 0.033f, p.palette.quiet);
        p.box(x + 0.69f, 0.511f, 0.24f, 0.048f, 0.1f, p.palette.mid);
        p.text(x + 0.02f, 0.6f, 0.6f, p.palette.quiet);
        p.text(x + 0.02f, 0.64f, 0.8f, p.palette.quiet);
        p.box(x + 0.005f, 0.7f, 0.445f, 0.3f, 0.06f, p.palette.quieter);
        p.box(x + 0.49f, 0.7f, 0.445f, 0.3f, 0.06f, p.palette.quieter);
    }

    /** View's full-screen picture, with arrows to the pins before and after it while on. */
    private static void viewerArrows(PicturePair.Pen p, boolean on) {
        p.fill(Color.BLACK);
        p.box(0.04f, 0.22f, 0.92f, 0.5f, 0.02f, p.palette.mid);
        p.dot(0.3f, 0.34f, 0.07f, p.palette.quieter);
        if (on) {
            p.dot(0.1f, 0.47f, 0.07f, p.palette.changed);
            p.dot(0.9f, 0.47f, 0.07f, p.palette.changed);
            p.line(0.12f, 0.45f, 0.085f, 0.47f, Color.WHITE);
            p.line(0.085f, 0.47f, 0.12f, 0.49f, Color.WHITE);
            p.line(0.88f, 0.45f, 0.915f, 0.47f, Color.WHITE);
            p.line(0.915f, 0.47f, 0.88f, 0.49f, Color.WHITE);
        }
    }

    // ---- Search and the bars ----

    /** The Assistant's button at the end of the search bar while off. */
    private static void assistant(PicturePair.Pen p, boolean on) {
        searchBar(p);
        if (!on) {
            p.dot(0.87f, 0.0575f, 0.032f, p.palette.changed);
            p.dot(0.87f, 0.0575f, 0.012f, p.palette.quieter);
        }
        ideas(p, 0.12f, p.palette.quieter);
        bottomBar(p, -1, 1, p.palette.screen);
    }

    /** Your recent searches under the search bar while off. */
    private static void searchHistory(PicturePair.Pen p, boolean on) {
        searchBar(p);
        float top = 0.12f;
        if (!on) {
            int accent = p.palette.changed;
            for (int i = 0; i < 3; i++) {
                float y = top + i * 0.055f;
                p.ring(0.1f, y + 0.02f, 0.025f, accent);
                p.text(0.18f, y + 0.009f, 0.42f - i * 0.08f, accent);
            }
            top += 0.18f;
        }
        ideas(p, top, p.palette.quieter);
        bottomBar(p, -1, 1, p.palette.screen);
    }

    /** The Search page's ideas, which go while on, leaving only the bar. */
    private static void blankSearch(PicturePair.Pen p, boolean on) {
        searchBar(p);
        if (!on) ideas(p, 0.12f, p.palette.changed);
        bottomBar(p, -1, 1, p.palette.screen);
    }

    /** The Search page's ideas: a headline and tiles in two columns. */
    private static void ideas(PicturePair.Pen p, float top, int color) {
        p.text(0.05f, top, 0.4f, p.palette.quiet);
        for (int i = 0; i < 6; i++) {
            float y = top + 0.035f + (i / 2) * 0.13f;
            p.box(0.035f + (i % 2) * 0.485f, y, 0.445f, 0.115f, 0.06f, color);
        }
    }

    /** The Search page: its search bar is down by the bottom bar while off and at the top while on. */
    private static void searchBarTop(PicturePair.Pen p, boolean on) {
        float bar = on ? 0.03f : BAR - 0.075f;
        ideas(p, on ? 0.12f : 0.04f, p.palette.quieter);
        if (!on) p.box(0, BAR - 0.09f, 1, 0.09f, 0, p.palette.screen);
        p.box(0.05f, bar, 0.9f, 0.055f, 0.1f, p.palette.changed);
        p.ring(0.11f, bar + 0.0275f, 0.022f, p.palette.screen);
        bottomBar(p, -1, 1, p.palette.screen);
    }

    /** The Search page: a second tap on Search puts the cursor in the bar and opens the keyboard while on. */
    private static void searchKeyboard(PicturePair.Pen p, boolean on) {
        searchBar(p);
        ideas(p, 0.12f, p.palette.quieter);
        if (!on) {
            bottomBar(p, -1, 1, p.palette.screen);
            return;
        }
        int accent = p.palette.changed;
        p.outline(0.05f, 0.03f, 0.9f, 0.055f, 0.1f, accent);
        p.line(0.16f, 0.043f, 0.16f, 0.072f, accent);
        p.box(0, 0.62f, 1, 0.38f, 0, p.palette.quieter);
        for (int row = 0; row < 3; row++) {
            for (int key = 0; key < 8; key++) p.box(0.03f + key * 0.12f, 0.65f + row * 0.08f, 0.1f, 0.06f, 0.15f, accent);
        }
        p.box(0.27f, 0.89f, 0.46f, 0.06f, 0.15f, accent);
    }

    /** The colored searches under the search bar on results while off; the filter button stays. */
    private static void searchSuggestions(PicturePair.Pen p, boolean on) {
        searchBar(p);
        float top = 0.1f;
        p.ring(0.9f, top + 0.025f, 0.035f, p.palette.quiet);
        if (!on) {
            int accent = p.palette.changed;
            for (int i = 0; i < 3; i++) p.box(0.05f + i * 0.26f, top + 0.003f, 0.23f, 0.045f, 0.1f, accent);
        }
        grid(p, top + 0.065f);
        bottomBar(p, -1, 1, p.palette.screen);
    }

    /** The bottom bar with button [icon] in the accent while off, and the other four spread out while on. */
    private static void navButton(PicturePair.Pen p, boolean on, int icon) {
        homeTabsRow(p, p.palette.quiet);
        grid(p, 0.09f);
        bottomBar(p, on ? icon : -1, on ? -1 : icon, p.palette.screen);
    }

    /** The bottom bar's five buttons, closing up while on for a speech bubble after the last. */
    private static void messagesTab(PicturePair.Pen p, boolean on) {
        homeTabsRow(p, p.palette.quiet);
        grid(p, 0.09f);
        if (!on) {
            bottomBar(p, -1, -1, p.palette.screen);
            return;
        }
        p.box(0, BAR, 1, 1 - BAR, 0, p.palette.screen);
        float y = BAR + 0.042f;
        for (int icon = 0; icon < 5; icon++) navIcon(p, icon, (icon + 0.5f) / 6, y, p.palette.quiet);
        float x = 5.5f / 6;
        p.box(x - 0.045f, y - 0.022f, 0.09f, 0.036f, 0.035f, p.palette.changed);
        p.dot(x - 0.025f, y + 0.02f, 0.012f, p.palette.changed);
    }

    /** A taller bar with a name under each button while off, the icon-only bar while on. */
    private static void barNames(PicturePair.Pen p, boolean on) {
        homeTabsRow(p, p.palette.quiet);
        grid(p, 0.09f);
        if (on) {
            bottomBar(p, -1, -1, p.palette.screen);
            return;
        }
        float top = BAR - 0.04f;
        p.box(0, top, 1, 1 - top, 0, p.palette.screen);
        for (int icon = 0; icon < 5; icon++) {
            float x = (icon + 0.5f) / 5;
            navIcon(p, icon, x, top + 0.042f, p.palette.quiet);
            p.text(x - 0.05f, top + 0.078f, 0.1f, p.palette.changed);
        }
    }

    /** Home's tabs at the top while off, the pins moving up into their place while on. */
    private static void homeTabs(PicturePair.Pen p, boolean on) {
        if (!on) homeTabsRow(p, p.palette.changed);
        grid(p, on ? 0.03f : 0.09f);
        bottomBar(p, -1, -1, p.palette.screen);
    }

    /** The red dot on Notifications while off. */
    private static void navBadge(PicturePair.Pen p, boolean on) {
        homeTabsRow(p, p.palette.quiet);
        grid(p, 0.09f);
        bottomBar(p, -1, -1, p.palette.screen);
        if (!on) p.dot(0.7f + 0.035f, BAR + 0.02f, 0.022f, p.palette.changed);
    }

    /** The dot on Notifications in Pinterest's red, then in the color picked. */
    private static void navBadgeColor(PicturePair.Pen p, boolean on) {
        homeTabsRow(p, p.palette.quiet);
        grid(p, 0.09f);
        bottomBar(p, -1, -1, p.palette.screen);
        p.dot(0.7f + 0.035f, BAR + 0.02f, 0.03f, on ? p.palette.changed : PINTEREST_RED);
    }

    /** A board's top bar: the back arrow and its name, with small icon buttons at its end while off. */
    private static void headerButtons(PicturePair.Pen p, boolean on) {
        int quiet = p.palette.quiet;
        p.ring(0.08f, 0.05f, 0.028f, quiet);
        p.text(0.16f, 0.04f, 0.3f, quiet);
        if (!on) {
            for (int i = 0; i < 3; i++) p.ring(0.66f + i * 0.12f, 0.05f, 0.03f, p.palette.changed);
        }
        p.box(0.05f, 0.1f, 0.6f, 0.03f, 0.01f, quiet);
        grid(p, 0.16f);
        bottomBar(p, -1, -1, p.palette.screen);
    }

    /** Your profile: the Creator Hub button and the board suggestions under it while off. */
    private static void creatorHub(PicturePair.Pen p, boolean on) {
        profileTop(p, p.palette.quieter);
        float top = 0.36f;
        if (!on) {
            int accent = p.palette.changed;
            p.box(0.05f, top, 0.9f, 0.055f, 0.08f, accent);
            p.text(0.05f, top + 0.08f, 0.55f, accent);
            for (int i = 0; i < 3; i++) p.box(0.05f + i * 0.31f, top + 0.115f, 0.27f, 0.1f, 0.05f, accent);
            top += 0.25f;
        }
        boards(p, top);
        bottomBar(p, -1, 4, p.palette.screen);
    }

    /** A profile's top: the photo, the name, two buttons in [buttons] and the filter buttons. */
    private static void profileTop(PicturePair.Pen p, int buttons) {
        int quiet = p.palette.quiet;
        p.dot(0.5f, 0.09f, 0.11f, quiet);
        p.text(0.32f, 0.165f, 0.36f, quiet);
        p.text(0.38f, 0.2f, 0.24f, quiet);
        p.box(0.2f, 0.235f, 0.28f, 0.05f, 0.1f, buttons);
        p.box(0.52f, 0.235f, 0.28f, 0.05f, 0.1f, buttons);
        for (int i = 0; i < 3; i++) p.box(0.05f + i * 0.2f, 0.305f, 0.17f, 0.035f, 0.1f, buttons);
    }

    /** A profile's boards in two columns from [top]. */
    private static void boards(PicturePair.Pen p, float top) {
        for (int i = 0; i < 4; i++) {
            float x = 0.035f + (i % 2) * 0.485f;
            float y = top + (i / 2) * 0.2f;
            p.box(x, y, 0.445f, 0.14f, 0.06f, p.palette.quieter);
            p.text(x + 0.01f, y + 0.155f, 0.25f, p.palette.quiet);
        }
    }

    // ---- Dark mode ----

    /** Marks out a part of a dark screen in [color]; returns nothing, drawn over the page. */
    private interface Area {
        void draw(PicturePair.Pen pen, int color);
    }

    /**
     * A screen in Pinterest's dark mode with [area] grey while off and pure black while on, edged
     * in the accent so it's clear which part it is.
     */
    private static void black(PicturePair.Pen p, boolean on, Area area) {
        p.fill(DARK_PAGE);
        for (int i = 0; i < 4; i++) {
            float x = 0.035f + (i % 2) * 0.485f;
            p.box(x, 0.04f + (i / 2) * 0.24f + (i % 2) * 0.05f, 0.445f, 0.21f, 0.06f, DARK_SHAPE);
        }
        area.draw(p, on ? Color.BLACK : DARK_GREY);
    }

    private static void bottomBarArea(PicturePair.Pen p, int color) {
        p.box(0, 0.86f, 1, 0.08f, 0, color);
        p.outline(0, 0.86f, 1, 0.08f, 0, p.palette.changed);
        for (int i = 0; i < 5; i++) p.dot(0.1f + i * 0.2f, 0.9f, 0.03f, DARK_SHAPE);
        p.box(0, 0.94f, 1, 0.06f, 0, DARK_PAGE);
    }

    private static void gestureStripArea(PicturePair.Pen p, int color) {
        p.box(0, 0.86f, 1, 0.08f, 0, DARK_PAGE);
        for (int i = 0; i < 5; i++) p.dot(0.1f + i * 0.2f, 0.9f, 0.03f, DARK_SHAPE);
        p.box(0, 0.94f, 1, 0.06f, 0, color);
        p.outline(0, 0.94f, 1, 0.06f, 0, p.palette.changed);
        p.box(0.35f, 0.965f, 0.3f, 0.008f, 0.004f, DARK_SHAPE);
    }

    private static void commentsArea(PicturePair.Pen p, int color) {
        darkSheet(p, 0.4f, color);
        for (int i = 0; i < 3; i++) {
            float y = 0.47f + i * 0.1f;
            p.dot(0.1f, y + 0.02f, 0.04f, DARK_SHAPE);
            p.text(0.2f, y, 0.5f, DARK_SHAPE);
            p.text(0.2f, y + 0.03f, 0.35f, DARK_SHAPE);
        }
        p.box(0.05f, 0.88f, 0.9f, 0.055f, 0.1f, DARK_SHAPE);
    }

    private static void pinMenuArea(PicturePair.Pen p, int color) {
        darkSheet(p, 0.55f, color);
        for (int i = 0; i < 5; i++) p.text(0.08f, 0.6f + i * 0.07f, 0.45f, DARK_SHAPE);
    }

    private static void saveSheetArea(PicturePair.Pen p, int color) {
        darkSheet(p, 0.45f, color);
        for (int i = 0; i < 5; i++) {
            float y = 0.5f + i * 0.08f;
            p.box(0.07f, y, 0.12f, 0.06f, 0.03f, DARK_SHAPE);
            p.text(0.25f, y + 0.02f, 0.4f, DARK_SHAPE);
        }
    }

    private static void createSheetArea(PicturePair.Pen p, int color) {
        darkSheet(p, 0.62f, color);
        for (int i = 0; i < 3; i++) {
            p.box(0.12f + i * 0.28f, 0.7f, 0.18f, 0.1f, 0.06f, DARK_SHAPE);
            p.text(0.13f + i * 0.28f, 0.83f, 0.16f, DARK_SHAPE);
        }
    }

    private static void boardBarArea(PicturePair.Pen p, int color) {
        p.box(0.2f, 0.78f, 0.6f, 0.07f, 0.12f, color);
        p.outline(0.2f, 0.78f, 0.6f, 0.07f, 0.12f, p.palette.changed);
        for (int i = 0; i < 4; i++) p.dot(0.3f + i * 0.13f, 0.815f, 0.03f, DARK_SHAPE);
    }

    private static void toastArea(PicturePair.Pen p, int color) {
        p.box(0.06f, 0.78f, 0.88f, 0.07f, 0.06f, color);
        p.outline(0.06f, 0.78f, 0.88f, 0.07f, 0.06f, p.palette.changed);
        p.box(0.1f, 0.792f, 0.09f, 0.046f, 0.02f, DARK_SHAPE);
        p.text(0.24f, 0.803f, 0.45f, DARK_SHAPE);
    }

    private static void profileButtonsArea(PicturePair.Pen p, int color) {
        p.box(0, 0, 1, 0.42f, 0, DARK_PAGE);
        p.dot(0.5f, 0.1f, 0.12f, DARK_SHAPE);
        p.text(0.32f, 0.18f, 0.36f, DARK_SHAPE);
        for (int i = 0; i < 2; i++) {
            float x = 0.16f + i * 0.36f;
            p.box(x, 0.25f, 0.32f, 0.06f, 0.1f, color);
            p.outline(x, 0.25f, 0.32f, 0.06f, 0.1f, p.palette.changed);
        }
    }

    private static void darkSheet(PicturePair.Pen p, float top, int color) {
        p.box(0, 0, 1, top, 0, Color.argb(120, 0, 0, 0));
        p.box(0, top, 1, 1.05f - top, 0.06f, color);
        p.outline(0, top, 1, 1.05f - top, 0.06f, p.palette.changed);
        p.box(0.42f, top + 0.015f, 0.16f, 0.008f, 0.004f, DARK_SHAPE);
    }

    /** The strip behind the gesture bar: solid while off, the pins showing through while on. */
    private static void transparentGestureBar(PicturePair.Pen p, boolean on) {
        grid(p, 0.03f);
        p.box(0, 0.85f, 1, 0.08f, 0, p.palette.screen);
        for (int i = 0; i < 5; i++) navIcon(p, i, 0.1f + i * 0.2f, 0.89f, p.palette.quiet);
        if (!on) p.box(0, 0.93f, 1, 0.07f, 0, p.palette.quieter);
        p.box(0.35f, 0.96f, 0.3f, 0.009f, 0.005f, on ? p.palette.changed : p.palette.quiet);
    }

    /** The status bar: solid while off, the pins showing through while on, the clock over them. */
    private static void transparentStatusBar(PicturePair.Pen p, boolean on) {
        grid(p, on ? 0.0f : 0.045f);
        if (!on) p.box(0, 0, 1, 0.04f, 0, p.palette.quieter);
        int clock = on ? p.palette.changed : p.palette.quiet;
        p.box(0.06f, 0.013f, 0.12f, 0.016f, 0.01f, clock);
        p.dot(0.86f, 0.021f, 0.016f, clock);
        p.box(0.9f, 0.013f, 0.05f, 0.016f, 0.005f, clock);
        bottomBar(p, -1, -1, p.palette.screen);
    }

    // ---- A pin you open ----

    private static final int BACK = 0;
    private static final int LENS = 1;
    private static final int LENS_LABEL = 2;
    private static final int LIKE = 3;
    private static final int COMMENT = 4;
    private static final int SHARE = 5;
    private static final int MORE = 6;
    private static final int REMIX = 7;
    private static final int SHUFFLES = 8;
    private static final int REMIXED_FROM = 9;
    private static final int VISIT = 10;
    private static final int CREATOR_NAME = 11;
    private static final int AUTHOR = 12;
    private static final int DESCRIPTION = 13;
    private static final int RING = 14;
    private static final int THUMBNAILS = 15;
    private static final int DATE = 16;
    private static final int SIZE = 17;
    private static final int RELATED = 18;
    private static final int FOLDED = 19;
    private static final int COMMENTS = 20;
    private static final int PREVIEWS = 21;
    private static final int TOPICS = 22;
    private static final int ARROWS = 23;
    private static final int SAVE = 24;
    private static final int AI_TIP = 25;

    /**
     * A pin you opened: its picture, the buttons over and under it, who made it, its title and
     * the pins under it. The [part] a switch changes is in the accent, and drawn only while
     * [shown]. A part only some pins have (Remix, Visit site, the date) shows only in its own
     * sketch, and the rest of the page closes up where a part goes.
     */
    private static void pinPage(PicturePair.Pen p, int part, boolean shown) {
        int quiet = p.palette.quiet;
        int accent = p.palette.changed;
        // The picture: a hill and a sun in plain shapes.
        p.box(0.03f, 0.025f, 0.94f, 0.46f, 0.05f, p.palette.quieter);
        p.dot(0.3f, 0.14f, 0.07f, p.palette.mid);
        p.box(0.03f, 0.36f, 0.94f, 0.125f, 0.05f, p.palette.mid);
        if (has(part, shown, BACK)) {
            p.dot(0.1f, 0.06f, 0.05f, part == BACK ? accent : p.palette.screen);
            p.line(0.115f, 0.048f, 0.088f, 0.06f, quiet);
            p.line(0.088f, 0.06f, 0.115f, 0.072f, quiet);
        }
        if (has(part, shown, REMIX)) p.box(0.7f, 0.04f, 0.22f, 0.04f, 0.1f, part == REMIX ? accent : p.palette.screen);
        if (has(part, shown, SHUFFLES)) p.box(0.07f, 0.44f, 0.32f, 0.024f, 0.04f, part == SHUFFLES ? accent : p.palette.screen);
        if (has(part, shown, LENS_LABEL) && has(part, shown, LENS)) {
            p.box(0.5f, 0.427f, 0.3f, 0.04f, 0.1f, part == LENS_LABEL ? accent : p.palette.screen);
        }
        if (has(part, shown, LENS)) {
            int lens = part == LENS ? accent : p.palette.screen;
            if (has(part, shown, THUMBNAILS)) {
                int stack = part == THUMBNAILS ? accent : quiet;
                p.box(0.77f, 0.405f, 0.06f, 0.035f, 0.01f, stack);
                p.box(0.79f, 0.415f, 0.06f, 0.035f, 0.01f, stack);
            }
            p.dot(0.88f, 0.447f, 0.045f, lens);
            p.ring(0.88f, 0.447f, 0.02f, part == LENS ? p.palette.screen : quiet);
        }
        if (has(part, shown, ARROWS)) {
            p.dot(0.09f, 0.26f, 0.055f, accent);
            p.dot(0.91f, 0.26f, 0.055f, accent);
        }
        // The buttons under the picture, then Save at the end.
        float row = 0.535f;
        float x = 0.08f;
        int[] buttons = {LIKE, COMMENT, SHARE};
        for (int button : buttons) {
            if (has(part, shown, button)) {
                p.ring(x, row, 0.033f, part == button ? accent : quiet);
                x += 0.11f;
            }
        }
        if (has(part, shown, MORE)) {
            for (int d = 0; d < 3; d++) p.dot(x - 0.025f + d * 0.025f, row, 0.009f, part == MORE ? accent : quiet);
        }
        if (has(part, shown, VISIT)) p.box(0.47f, row - 0.022f, 0.22f, 0.044f, 0.1f, part == VISIT ? accent : p.palette.quieter);
        if (has(part, shown, SAVE)) p.box(0.72f, row - 0.024f, 0.24f, 0.048f, 0.1f, p.palette.mid);
        if (has(part, shown, RING)) p.outline(0.705f, row - 0.033f, 0.27f, 0.066f, 0.12f, accent);
        float y = 0.585f;
        if (has(part, shown, AUTHOR)) {
            int color = part == AUTHOR ? accent : quiet;
            p.dot(0.09f, y + 0.02f, 0.045f, color);
            if (has(part, shown, CREATOR_NAME)) {
                p.text(0.18f, y + 0.01f, 0.3f, part == CREATOR_NAME || part == AUTHOR ? accent : quiet);
            }
            p.box(0.72f, y, 0.24f, 0.042f, 0.1f, part == AUTHOR ? accent : p.palette.quieter);
            y += 0.065f;
        }
        if (has(part, shown, DESCRIPTION)) {
            int color = part == DESCRIPTION ? accent : quiet;
            p.box(0.05f, y, 0.62f, 0.026f, 0.02f, color);
            p.text(0.05f, y + 0.04f, 0.88f, color);
            p.text(0.05f, y + 0.068f, 0.55f, color);
            y += 0.1f;
        }
        if (has(part, shown, AI_TIP)) {
            p.box(0.05f, y, 0.9f, 0.085f, 0.04f, accent);
            p.text(0.09f, y + 0.02f, 0.2f, p.palette.screen);
            p.text(0.09f, y + 0.048f, 0.7f, p.palette.screen);
            y += 0.1f;
        }
        boolean date = has(part, shown, DATE);
        boolean size = has(part, shown, SIZE);
        if (date || size) {
            p.text(0.05f, y, date ? 0.24f : 0.2f, accent);
            y += 0.04f;
        }
        if (has(part, shown, REMIXED_FROM)) {
            p.box(0.05f, y, 0.06f, 0.034f, 0.01f, accent);
            p.text(0.14f, y + 0.006f, 0.4f, accent);
            y += 0.05f;
        }
        boolean comments = has(part, shown, COMMENTS);
        boolean previews = part == COMMENTS ? comments : has(part, shown, PREVIEWS);
        if (comments) {
            p.text(0.05f, y, 0.3f, part == COMMENTS ? accent : quiet);
            y += 0.035f;
        }
        if (previews) {
            p.dot(0.08f, y + 0.015f, 0.03f, accent);
            p.text(0.15f, y + 0.004f, 0.6f, accent);
            y += 0.05f;
        }
        if (has(part, shown, TOPICS)) {
            int color = part == TOPICS ? accent : p.palette.quieter;
            for (int i = 0; i < 3; i++) p.box(0.05f + i * 0.3f, y, 0.27f, 0.045f, 0.1f, color);
            y += 0.065f;
        }
        if (part == FOLDED) {
            if (shown) {
                p.dot(0.5f, y + 0.04f, 0.05f, accent);
                p.line(0.47f, y + 0.032f, 0.5f, y + 0.05f, p.palette.screen);
                p.line(0.5f, y + 0.05f, 0.53f, y + 0.032f, p.palette.screen);
                return;
            }
        }
        if (has(part, shown, RELATED)) {
            int color = part == RELATED || part == FOLDED ? accent : p.palette.quieter;
            for (int i = 0; i < 2; i++) p.box(0.035f + i * 0.485f, y + 0.01f, 0.445f, 0.3f, 0.06f, color);
        }
    }

    /**
     * Whether a pin page sketched for [part], [shown] or not, draws [piece]: the part itself only
     * while shown, what every pin has always, and what only some pins have only in its own sketch.
     */
    private static boolean has(int part, boolean shown, int piece) {
        if (piece == part) return shown;
        switch (piece) {
            case BACK: case LENS: case LIKE: case COMMENT: case SHARE: case MORE: case SAVE:
            case AUTHOR: case DESCRIPTION: case RELATED:
                return true;
            case CREATOR_NAME:
                // Without the creator's row there's no name.
                return part != AUTHOR || shown;
            case COMMENTS:
                // Comment previews sit under the comments' heading.
                return part == PREVIEWS;
            default:
                return false;
        }
    }

    /** The Save button at its full size while off, and four fifths of it, at the same end, while on. */
    private static void smallerSave(PicturePair.Pen p, boolean on) {
        pinPage(p, SAVE, false);
        float scale = on ? 0.8f : 1f;
        float width = 0.24f * scale;
        float height = 0.048f * scale;
        p.box(0.96f - width, 0.535f - height / 2f, width, height, 0.1f, p.palette.changed);
    }

    /** Save in its picked color; Follow under it red while off, and in Save's color while on. */
    private static void saveColorElsewhere(PicturePair.Pen p, boolean on) {
        pinPage(p, SAVE, false);
        p.box(0.72f, 0.511f, 0.24f, 0.048f, 0.1f, p.palette.changed);
        p.box(0.72f, 0.585f, 0.24f, 0.042f, 0.1f, on ? p.palette.changed : PINTEREST_RED);
    }

    /** The Save button on a pin you open in Pinterest's red, then in the color picked. */
    private static void saveButtonColor(PicturePair.Pen p, boolean on) {
        pinPage(p, SAVE, false);
        p.box(0.72f, 0.511f, 0.24f, 0.048f, 0.1f, on ? p.palette.changed : PINTEREST_RED);
    }

    /** A pin you opened with nothing marked, under what a switch adds over it. */
    private static void pinPageQuiet(PicturePair.Pen p) {
        pinPage(p, -1, false);
    }

    /** A title under each of the grid's pins while off; on, it goes and the pins close up. */
    private static void gridTitles(PicturePair.Pen p, boolean on) {
        homeTabsRow(p, p.palette.quiet);
        grid(p, 0.09f, -1, null, on ? 0 : p.palette.changed, p.palette.quiet);
        bottomBar(p, -1, -1, p.palette.screen);
    }

    /** The three dots under the grid's pins while off. */
    private static void gridMenuButton(PicturePair.Pen p, boolean on) {
        homeTabsRow(p, p.palette.quiet);
        grid(p, 0.09f, -1, null, p.palette.quiet, on ? 0 : p.palette.changed);
        bottomBar(p, -1, -1, p.palette.screen);
    }

    /** A tap on a profile photo: nothing while off, the photo full size while on. */
    private static void fullSizePhoto(PicturePair.Pen p, boolean on) {
        if (!on) {
            profileTop(p, p.palette.quieter);
            p.ring(0.5f, 0.09f, 0.13f, p.palette.changed);
            boards(p, 0.37f);
            bottomBar(p, -1, -1, p.palette.screen);
            return;
        }
        p.fill(Color.BLACK);
        p.dot(0.5f, 0.45f, 0.42f, p.palette.changed);
        p.dot(0.5f, 0.4f, 0.14f, p.palette.quieter);
        p.box(0.22f, 0.5f, 0.56f, 0.14f, 0.2f, p.palette.quieter);
    }

    /** A pin's picture made coarse from a smaller copy while off, and sharp while on. */
    private static void sharper(PicturePair.Pen p, boolean on) {
        int accent = p.palette.changed;
        if (on) {
            p.box(0.03f, 0.025f, 0.94f, 0.46f, 0.05f, accent);
            p.dot(0.3f, 0.14f, 0.07f, p.palette.screen);
            p.box(0.03f, 0.36f, 0.94f, 0.125f, 0.05f, p.palette.mid);
        } else {
            for (int row = 0; row < 5; row++) {
                for (int column = 0; column < 4; column++) {
                    int shade = (row + column) % 2 == 0 ? accent : p.palette.mid;
                    p.box(0.03f + column * 0.235f, 0.025f + row * 0.092f, 0.235f, 0.092f, 0, shade);
                }
            }
        }
        p.box(0.72f, 0.511f, 0.24f, 0.048f, 0.1f, p.palette.mid);
        for (int i = 0; i < 3; i++) p.ring(0.08f + i * 0.11f, 0.535f, 0.033f, p.palette.quiet);
        p.text(0.05f, 0.6f, 0.62f, p.palette.quiet);
        p.text(0.05f, 0.64f, 0.88f, p.palette.quiet);
        for (int i = 0; i < 2; i++) p.box(0.035f + i * 0.485f, 0.7f, 0.445f, 0.3f, 0.06f, p.palette.quieter);
    }

    /** A pin's video playing on its own, its progress in the accent, while off; waiting on play while on. */
    private static void autoplay(PicturePair.Pen p, boolean on) {
        pinPageQuiet(p);
        int accent = p.palette.changed;
        if (on) {
            p.dot(0.5f, 0.25f, 0.11f, accent);
            p.dot(0.5f, 0.25f, 0.04f, p.palette.quieter);
        } else {
            p.box(0.06f, 0.47f, 0.88f, 0.008f, 0.004f, p.palette.quiet);
            p.box(0.06f, 0.47f, 0.4f, 0.008f, 0.004f, accent);
        }
    }

    // ---- The look of the whole app ----

    /** The screen Pinterest starts on: its round mark while off, the logo picked when patching while on. */
    private static void splashLogo(PicturePair.Pen p, boolean on) {
        if (on) {
            p.box(0.34f, 0.43f, 0.32f, 0.18f, 0.08f, p.palette.changed);
            p.dot(0.5f, 0.52f, 0.07f, p.palette.screen);
        } else {
            p.dot(0.5f, 0.52f, 0.16f, p.palette.mid);
        }
    }

    /** Pinterest opening: a snowflake and falling snow over the whole screen while off, Home while on. */
    private static void holidayAnimation(PicturePair.Pen p, boolean on) {
        if (on) {
            homeTabsRow(p, p.palette.quiet);
            grid(p, 0.09f);
            bottomBar(p, -1, -1, p.palette.screen);
            return;
        }
        int accent = p.palette.changed;
        p.box(0, 0, 1, 1, 0, p.palette.quieter);
        // Three strokes crossing at the middle. The screen is about twice as tall as it's wide.
        p.line(0.5f, 0.41f, 0.5f, 0.63f, accent);
        p.line(0.31f, 0.465f, 0.69f, 0.575f, accent);
        p.line(0.31f, 0.575f, 0.69f, 0.465f, accent);
        for (float[] flake : new float[][] {{0.2f, 0.16f}, {0.66f, 0.1f}, {0.82f, 0.3f}, {0.14f, 0.38f},
                {0.24f, 0.74f}, {0.78f, 0.7f}, {0.5f, 0.86f}}) {
            p.dot(flake[0], flake[1], 0.03f, accent);
        }
    }

    /** Pinterest's text in its own font while off, and in the one picked while on. */
    private static void font(PicturePair.Pen p, boolean on) {
        int text = on ? p.palette.changed : p.palette.quiet;
        float height = on ? 0.03f : 0.022f;
        float round = on ? 0.005f : 0.02f;
        p.box(0.06f, 0.035f, on ? 0.11f : 0.09f, height, round, text);
        p.box(0.22f, 0.035f, on ? 0.19f : 0.17f, height, round, text);
        for (int i = 0; i < 4; i++) {
            float x = 0.035f + (i % 2) * 0.485f;
            float y = 0.1f + (i / 2) * 0.33f;
            p.box(x, y, 0.445f, 0.24f, 0.06f, p.palette.quieter);
            p.box(x + 0.01f, y + 0.255f, on ? 0.3f : 0.27f, height, round, text);
        }
        bottomBar(p, -1, -1, p.palette.screen);
    }

    /**
     * A board's tab on Home: the picture at its top with More ideas for and the board's name, and
     * See board ([button]) or the small text in the accent while off.
     */
    private static void boardTab(PicturePair.Pen p, boolean on, boolean button) {
        homeTabsRow(p, p.palette.quiet);
        p.box(0.03f, 0.09f, 0.94f, 0.27f, 0.05f, p.palette.mid);
        if (button || !on) p.text(0.07f, 0.27f, 0.3f, !button ? p.palette.changed : p.palette.screen);
        p.box(0.07f, 0.3f, 0.45f, 0.03f, 0.02f, p.palette.screen);
        if (!button || !on) p.box(0.66f, 0.29f, 0.26f, 0.045f, 0.1f, button ? p.palette.changed : p.palette.screen);
        grid(p, 0.38f);
        bottomBar(p, -1, -1, p.palette.screen);
    }

    // ---- Comments and saving ----

    /** The comments sheet with suggested replies over its comment box while off. */
    private static void suggestedReplies(PicturePair.Pen p, boolean on) {
        pinPageQuiet(p);
        sheet(p, 0.32f, p.palette.screen);
        int quiet = p.palette.quiet;
        for (int i = 0; i < 4; i++) {
            float y = 0.39f + i * 0.09f;
            p.dot(0.1f, y + 0.02f, 0.04f, quiet);
            p.text(0.2f, y, 0.5f, quiet);
            p.text(0.2f, y + 0.03f, 0.35f, quiet);
        }
        if (!on) {
            for (int i = 0; i < 3; i++) p.box(0.05f + i * 0.3f, 0.82f, 0.27f, 0.045f, 0.1f, p.palette.changed);
        }
        p.box(0.05f, 0.89f, 0.9f, 0.055f, 0.1f, p.palette.quieter);
    }

    /** The Save to sheet: your boards, and a board Pinterest suggests under them while off. */
    private static void suggestedBoards(PicturePair.Pen p, boolean on) {
        grid(p, 0.03f);
        sheet(p, 0.4f, p.palette.screen);
        sheetRows(p, 0.45f, 4, p.palette.quiet);
        if (!on) {
            p.text(0.07f, 0.72f, 0.3f, p.palette.changed);
            sheetRows(p, 0.75f, 1, p.palette.changed);
        }
    }

    /** The Save to sheet halfway up while off, and all the way up with more boards while on. */
    private static void boardList(PicturePair.Pen p, boolean on) {
        grid(p, 0.03f);
        float top = on ? 0.08f : 0.5f;
        sheet(p, top, p.palette.screen);
        sheetRows(p, top + 0.05f, 13, on ? p.palette.changed : p.palette.quiet);
    }

    /** The Inbox: your messages, and the Updates under them while off. */
    private static void inboxUpdates(PicturePair.Pen p, boolean on) {
        int quiet = p.palette.quiet;
        p.box(0.05f, 0.04f, 0.35f, 0.03f, 0.02f, quiet);
        for (int i = 0; i < 3; i++) {
            float y = 0.1f + i * 0.08f;
            p.dot(0.1f, y + 0.025f, 0.045f, quiet);
            p.text(0.2f, y + 0.005f, 0.4f, quiet);
            p.text(0.2f, y + 0.035f, 0.55f, quiet);
        }
        if (!on) {
            int accent = p.palette.changed;
            p.box(0.05f, 0.37f, 0.3f, 0.03f, 0.02f, accent);
            for (int i = 0; i < 4; i++) {
                float y = 0.43f + i * 0.1f;
                p.box(0.05f, y, 0.14f, 0.075f, 0.03f, accent);
                p.text(0.24f, y + 0.012f, 0.5f, accent);
                p.text(0.24f, y + 0.042f, 0.3f, accent);
            }
        }
        bottomBar(p, -1, 3, p.palette.screen);
    }

    // ---- Choices ----

    /** The AI label on a pin you opened: Pinterest's long one, then the short one. */
    private static void aiLabel(PicturePair.Pen p, boolean on) {
        pinPageQuiet(p);
        p.box(0.06f, 0.43f, on ? 0.1f : 0.3f, 0.04f, 0.1f, p.palette.changed);
    }

    /** The image's size under a pin's description: width and height, then the file size after them. */
    private static void imageSizeShows(PicturePair.Pen p, boolean on) {
        pinPage(p, SIZE, true);
        if (on) p.text(0.28f, 0.75f, 0.22f, p.palette.changed);
    }

    /** A board's tab on Home with the board's name where Pinterest puts it, then at the top center. */
    private static void boardNamePosition(PicturePair.Pen p, boolean on) {
        homeTabsRow(p, p.palette.quiet);
        p.box(0.03f, 0.09f, 0.94f, 0.27f, 0.05f, p.palette.mid);
        float x = on ? 0.275f : 0.07f;
        float y = on ? 0.15f : 0.3f;
        p.text(x, y - 0.03f, 0.3f, p.palette.screen);
        p.box(x, y, 0.45f, 0.03f, 0.02f, p.palette.changed);
        if (!on) p.box(0.66f, 0.29f, 0.26f, 0.045f, 0.1f, p.palette.screen);
        grid(p, 0.38f);
        bottomBar(p, -1, -1, p.palette.screen);
    }

    /** The Save to sheet as far as Pinterest opens it, then the whole screen. */
    private static void boardSheetHeight(PicturePair.Pen p, boolean on) {
        grid(p, 0.03f);
        float top = on ? 0.03f : 0.3f;
        sheet(p, top, p.palette.screen);
        p.outline(0, top, 1, 1.05f - top, 0.06f, p.palette.changed);
        p.box(0.42f, top + 0.012f, 0.16f, 0.008f, 0.004f, p.palette.changed);
        sheetRows(p, top + 0.05f, on ? 14 : 10, p.palette.quiet);
    }

    // ---- Pin menus, the long-press menu and saving ----

    /**
     * A pin's menu over the pin: [rows] rows from the bottom up, [count] of them from [marked] (or
     * none for -1) in the accent. Fewer rows make a shorter sheet.
     */
    private static void pinMenu(PicturePair.Pen p, int rows, int marked, int count) {
        pinPageQuiet(p);
        float top = 0.95f - rows * 0.065f - 0.04f;
        sheet(p, top, p.palette.screen);
        for (int i = 0; i < rows; i++) {
            boolean picked = marked >= 0 && i >= marked && i < marked + count;
            p.text(0.08f, top + 0.045f + i * 0.065f, 0.45f, picked ? p.palette.changed : p.palette.quiet);
        }
    }

    /** Where the long-press menu's round buttons sit with four of them, and with three. */
    private static final float[][] FOUR_BUTTONS = {{0.26f, 0.5f}, {0.42f, 0.45f}, {0.58f, 0.45f}, {0.74f, 0.5f}};
    private static final float[][] THREE_BUTTONS = {{0.3f, 0.49f}, {0.5f, 0.45f}, {0.7f, 0.49f}};

    /**
     * A grid pin held down: its round buttons over it, button [hidden] in the accent while off and
     * gone while on, the other three closing up.
     */
    private static void longPressMenu(PicturePair.Pen p, boolean on, int hidden) {
        heldPin(p);
        float[][] spots = on ? THREE_BUTTONS : FOUR_BUTTONS;
        int slot = 0;
        for (int button = 0; button < 4; button++) {
            if (on && button == hidden) continue;
            float[] spot = spots[slot++];
            p.dot(spot[0], spot[1], 0.055f, button == hidden ? p.palette.changed : p.palette.screen);
        }
    }

    /** Where the long-press menu's round buttons sit with a fifth one added. */
    private static final float[][] FIVE_BUTTONS = {{0.2f, 0.52f}, {0.34f, 0.46f}, {0.5f, 0.43f}, {0.66f, 0.46f}, {0.8f, 0.52f}};

    /** A grid pin held down: Pinterest's four round buttons, and a fifth at the end in the accent while on. */
    private static void longPressAdded(PicturePair.Pen p, boolean on) {
        heldPin(p);
        float[][] spots = on ? FIVE_BUTTONS : FOUR_BUTTONS;
        for (int i = 0; i < spots.length; i++) {
            p.dot(spots[i][0], spots[i][1], 0.055f, on && i == 4 ? p.palette.changed : p.palette.screen);
        }
    }

    /** A grid pin held down: the heart and the crossed-out eye over its round buttons while off. */
    private static void longPressSeeMore(PicturePair.Pen p, boolean on) {
        heldPin(p);
        for (float[] spot : FOUR_BUTTONS) p.dot(spot[0], spot[1], 0.055f, p.palette.screen);
        if (on) return;
        p.dot(0.4f, 0.36f, 0.055f, p.palette.changed);
        p.dot(0.6f, 0.36f, 0.055f, p.palette.changed);
        p.line(0.575f, 0.345f, 0.625f, 0.375f, p.palette.screen);
    }

    /** A grid pin held down: its round buttons first, and a sheet of named ones as the second picture. */
    private static void longPressList(PicturePair.Pen p, boolean on) {
        if (!on) {
            heldPin(p);
            for (float[] spot : FOUR_BUTTONS) p.dot(spot[0], spot[1], 0.055f, p.palette.changed);
            return;
        }
        homeTabsRow(p, p.palette.quiet);
        grid(p, 0.09f);
        sheet(p, 0.6f, p.palette.screen);
        sheetRows(p, 0.65f, 5, p.palette.changed);
    }

    /** Home dimmed behind a grid pin held down, before its round buttons go on. */
    private static void heldPin(PicturePair.Pen p) {
        homeTabsRow(p, p.palette.quiet);
        grid(p, 0.09f);
        bottomBar(p, -1, -1, p.palette.screen);
        p.box(0, 0, 1, 1, 0, Color.argb(110, 0, 0, 0));
        p.box(0.3f, 0.55f, 0.4f, 0.28f, 0.06f, p.palette.quieter);
        p.ring(0.5f, 0.7f, 0.05f, p.palette.quiet);
    }

    /** A board's menu over its pins, with Download board at its top in the accent while on. */
    private static void boardMenu(PicturePair.Pen p, boolean on) {
        p.text(0.3f, 0.035f, 0.4f, p.palette.quiet);
        grid(p, 0.09f);
        int rows = on ? 4 : 3;
        float top = 0.95f - rows * 0.065f - 0.04f;
        sheet(p, top, p.palette.screen);
        for (int i = 0; i < rows; i++) {
            p.text(0.08f, top + 0.045f + i * 0.065f, 0.45f, on && i == 0 ? p.palette.changed : p.palette.quiet);
        }
    }

    /**
     * Sharing a pin's link: Pinterest's sheet of people and apps in round icons while off, and
     * Android's own menu, a grid of apps, in the accent while on.
     */
    private static void shareSheet(PicturePair.Pen p, boolean on) {
        pinPageQuiet(p);
        float top = on ? 0.5f : 0.62f;
        sheet(p, top, p.palette.screen);
        if (!on) {
            p.text(0.08f, top + 0.05f, 0.3f, p.palette.quiet);
            for (int i = 0; i < 5; i++) {
                p.dot(0.13f + i * 0.185f, top + 0.15f, 0.05f, p.palette.quieter);
                p.dot(0.13f + i * 0.185f, top + 0.28f, 0.05f, p.palette.mid);
            }
            return;
        }
        int accent = p.palette.changed;
        p.text(0.08f, top + 0.05f, 0.45f, accent);
        for (int i = 0; i < 8; i++) {
            p.box(0.09f + (i % 4) * 0.22f, top + 0.12f + (i / 4) * 0.15f, 0.15f, 0.09f, 0.3f, accent);
        }
    }

    /** The share card Pinterest shows after a screenshot, while off. */
    private static void screenshotShare(PicturePair.Pen p, boolean on) {
        pinPageQuiet(p);
        if (on) return;
        int accent = p.palette.changed;
        p.box(0.05f, 0.76f, 0.9f, 0.16f, 0.06f, accent);
        p.box(0.09f, 0.785f, 0.16f, 0.11f, 0.03f, p.palette.screen);
        p.text(0.3f, 0.8f, 0.5f, p.palette.screen);
        p.text(0.3f, 0.84f, 0.35f, p.palette.screen);
    }

    /** A board's tab on Home with Pinterest's picture at its top, then the one you chose. */
    private static void boardTabCover(PicturePair.Pen p, boolean on) {
        homeTabsRow(p, p.palette.quiet);
        p.box(0.03f, 0.09f, 0.94f, 0.27f, 0.05f, on ? p.palette.changed : p.palette.mid);
        if (on) p.dot(0.25f, 0.17f, 0.05f, p.palette.screen);
        p.text(0.07f, 0.27f, 0.3f, p.palette.screen);
        p.box(0.07f, 0.3f, 0.45f, 0.03f, 0.02f, p.palette.screen);
        p.box(0.66f, 0.29f, 0.26f, 0.045f, 0.1f, p.palette.screen);
        grid(p, 0.38f);
        bottomBar(p, -1, -1, p.palette.screen);
    }

    /** The Save to sheet, with a search box over your boards in the accent while on. */
    private static void boardSearch(PicturePair.Pen p, boolean on) {
        grid(p, 0.03f);
        sheet(p, 0.3f, p.palette.screen);
        if (on) {
            p.box(0.07f, 0.35f, 0.86f, 0.055f, 0.1f, p.palette.changed);
            p.ring(0.13f, 0.3775f, 0.022f, p.palette.screen);
        }
        sheetRows(p, on ? 0.43f : 0.35f, 10, p.palette.quiet);
    }

    /** The Save to sheet with the board your profile lists first down the list while off, and on top while on. */
    private static void boardOrder(PicturePair.Pen p, boolean on) {
        grid(p, 0.03f);
        sheet(p, 0.4f, p.palette.screen);
        int first = on ? 0 : 3;
        for (int i = 0; i < 5; i++) {
            sheetRows(p, 0.45f + i * 0.065f, 1, i == first ? p.palette.changed : p.palette.quiet);
        }
    }

    // ---- Pop-ups, tips and toasts ----

    /** Home with a card over it while off: a heading, two lines and [buttons] buttons. */
    private static void promptCard(PicturePair.Pen p, boolean on, int buttons) {
        homeTabsRow(p, p.palette.quiet);
        grid(p, 0.09f);
        bottomBar(p, -1, -1, p.palette.screen);
        if (on) return;
        int accent = p.palette.changed;
        p.box(0, 0, 1, 1, 0, Color.argb(110, 0, 0, 0));
        p.box(0.1f, 0.33f, 0.8f, 0.3f, 0.06f, p.palette.screen);
        p.outline(0.1f, 0.33f, 0.8f, 0.3f, 0.06f, accent);
        p.text(0.18f, 0.37f, 0.5f, accent);
        p.text(0.18f, 0.415f, 0.64f, p.palette.quiet);
        p.text(0.18f, 0.45f, 0.45f, p.palette.quiet);
        for (int i = 0; i < buttons; i++) {
            p.box(0.18f, 0.5f + i * 0.055f, 0.64f, 0.045f, 0.1f, i == 0 ? accent : p.palette.quieter);
        }
    }

    /** A banner over the pins near the bottom of Home, with its X, while off. */
    private static void popupBanner(PicturePair.Pen p, boolean on) {
        homeTabsRow(p, p.palette.quiet);
        grid(p, 0.09f);
        if (!on) {
            p.box(0.05f, 0.7f, 0.9f, 0.13f, 0.06f, p.palette.changed);
            p.text(0.1f, 0.73f, 0.55f, p.palette.screen);
            p.text(0.1f, 0.77f, 0.4f, p.palette.screen);
            p.dot(0.88f, 0.735f, 0.02f, p.palette.screen);
        }
        bottomBar(p, -1, -1, p.palette.screen);
    }

    /** The bar under Home's tabs that says you're offline, while off. */
    private static void offlineBanner(PicturePair.Pen p, boolean on) {
        homeTabsRow(p, p.palette.quiet);
        grid(p, 0.09f);
        if (!on) {
            p.box(0, 0.085f, 1, 0.05f, 0, p.palette.changed);
            p.text(0.3f, 0.1f, 0.4f, p.palette.screen);
        }
        bottomBar(p, -1, -1, p.palette.screen);
    }

    /** A tip's bubble in the accent, its point on (x, y) and its body over and before it. */
    private static void bubble(PicturePair.Pen p, float x, float y) {
        int accent = p.palette.changed;
        p.box(x - 0.4f, y - 0.13f, 0.5f, 0.1f, 0.08f, accent);
        p.box(x - 0.015f, y - 0.045f, 0.03f, 0.035f, 0.005f, accent);
        p.text(x - 0.36f, y - 0.105f, 0.36f, p.palette.screen);
        p.text(x - 0.36f, y - 0.07f, 0.24f, p.palette.screen);
    }

    /** A how-to tip over Home's pins while off. */
    private static void tips(PicturePair.Pen p, boolean on) {
        homeTabsRow(p, p.palette.quiet);
        grid(p, 0.09f);
        bottomBar(p, -1, -1, p.palette.screen);
        if (!on) bubble(p, 0.62f, 0.45f);
    }

    /** The save-for-later hint over a pin's Save button while off. */
    private static void saveButtonHint(PicturePair.Pen p, boolean on) {
        pinPageQuiet(p);
        if (!on) bubble(p, 0.84f, 0.505f);
    }

    /** The message at the bottom after saving ([download] false) or downloading a pin, while off. */
    private static void toast(PicturePair.Pen p, boolean on, boolean download) {
        homeTabsRow(p, p.palette.quiet);
        grid(p, 0.09f);
        bottomBar(p, -1, -1, p.palette.screen);
        if (on) return;
        p.box(0.06f, 0.8f, 0.88f, 0.08f, 0.06f, p.palette.changed);
        if (download) {
            p.ring(0.13f, 0.84f, 0.025f, p.palette.screen);
        } else {
            p.box(0.1f, 0.812f, 0.08f, 0.056f, 0.02f, p.palette.screen);
            p.box(0.74f, 0.818f, 0.16f, 0.044f, 0.1f, p.palette.screen);
        }
        p.text(0.24f, 0.828f, 0.45f, p.palette.screen);
    }
}
