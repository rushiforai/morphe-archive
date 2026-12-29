/*
 * Forked from https://github.com/SysAdminDoc/HushTelegram at 8c54a1d (GPL-3.0),
 * modified for HushPinterest (Pinterest), 2026.
 *
 * Forked from https://github.com/SysAdminDoc/HushThreads at b141524 (GPL-3.0),
 * modified for HushTelegram (Telegram), 2026.
 *
 * Forked from https://github.com/SysAdminDoc/Hushfacebook at c15d4f79 (GPL-3.0),
 * modified for HushThreads (Threads), 2026.
 *
 * Forked from:
 * https://github.com/SysAdminDoc/hushfeed/blob/bcc57ee555f4346c4eb1cbdae9f6ca8a3fa6fef4/extensions/tiktok/src/main/java/app/hushpinterest/extension/tiktok/settings/SettingsBackup.java
 * Copyright 2026 Hushfeed contributors (GPL-3.0).
 *
 * Modified for Hushfacebook (Facebook), 2026: an exact list of the switches in place of every
 * setting, no Feature Gate Lab, reset, undo or journal, an import read into a preview before
 * anything is written, and a refusal of its own for a name given twice.
 * Modified for HushPinterest (Pinterest), 2026: one-step import undo that keeps only the current
 * allowlisted switches and refuses to overwrite a later edit.
 */
package app.hushpinterest.extension.pinterest.settings;

import android.os.Bundle;
import android.content.SharedPreferences;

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
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import app.hushpinterest.extension.pinterest.ads.AiPins;
import app.hushpinterest.extension.pinterest.ads.SeenPins;
import app.hushpinterest.extension.pinterest.ui.BoardSheet;
import app.hushpinterest.extension.pinterest.ui.BoardTabCovers;
import app.hushpinterest.extension.pinterest.ui.BoardTabs;
import app.hushpinterest.extension.pinterest.ui.LandingTab;
import app.hushpinterest.extension.pinterest.ui.LoadAhead;
import app.hushpinterest.extension.pinterest.ui.PinMenuRows;
import app.hushpinterest.extension.pinterest.ui.PinPageArrows;
import app.hushpinterest.extension.pinterest.ui.PostedDate;
import app.hushpinterest.extension.pinterest.ui.SaveSound;
import app.hushpinterest.extension.shared.settings.BooleanSetting;
import app.hushpinterest.extension.shared.settings.Setting;
import app.hushpinterest.extension.shared.settings.SettingsJson;
import app.hushpinterest.extension.shared.settings.StringSetting;

/**
 * HushPinterest's switches as a file, and back.
 *
 * <p>Morphe Manager can export the patches that were picked and the signing key. It can't see the
 * switches, which live in Pinterest's own data, so a reinstall or a new phone started them all over.
 * This writes them to a JSON file the person chooses and reads one back.
 *
 * <p>Only the switches in {@link #ALLOWLIST} go out or come in. Pause, safe mode, the debug
 * settings, the app language and the counters HushPinterest keeps for itself stay out, and so do
 * the log, the diagnostic data and anything about the person or the phone: a file is a format
 * name, a version number, one true or false per switch and the settings in {@link #TEXTS}, the
 * muted words as an array of strings, and the colors and the list choices as one string each. An
 * import applies what it read in one preference commit. A file that is too
 * large, isn't JSON, names something twice, holds a value of the wrong type or comes from a newer
 * version changes nothing.
 * <p>The release check stays out of the file: it puts the phone online, so it's switched on
 * from the phone's own screen, never by a file. Keep a backup file stays out as well: it's only on
 * where a file was picked on this phone.
 *
 * <p>Call the file and preference work on a worker thread.
 */
public final class SettingsBackup {
    /** Far more than a settings file needs: one is a few hundred bytes. */
    public static final int MAX_BYTES = 64 * 1024;
    public static final String FORMAT = "hushpinterest-settings";
    /** The file shape this build writes and the newest it reads. A file declaring more is refused. */
    static final int SCHEMA = 1;

    static final String FORMAT_NAME = "format";
    static final String SCHEMA_NAME = "schema";
    static final String SETTINGS_NAME = "settings";

    /**
     * The switches a file carries, and the only settings an import can write: every feature
     * switch, and nothing of HushPinterest's own. A switch added to {@link Settings} stays out
     * until someone decides it belongs here, and SettingsBackupTest fails until they do.
     */
    static final List<BooleanSetting> ALLOWLIST = Collections.unmodifiableList(Arrays.asList(
            Settings.HIDE_ADS,
            Settings.HIDE_AI_PINS, Settings.HIDE_AI_SELF_DESCRIBED, Settings.AI_LABEL_FIRST, Settings.BLUR_AI_PINS,
            Settings.HIDE_SHOPPING, Settings.HIDE_PAID_LINKS, Settings.HIDE_VIDEO_PINS, Settings.HIDE_SAVED_PINS,
            Settings.HIDE_SAVED_PINS_ELSEWHERE,
            Settings.HIDE_SEEN_PINS, Settings.HIDE_SEEN_PINS_SEARCH,
            Settings.HIDE_HOME_SUGGESTIONS, Settings.HIDE_REFINE_SEARCH, Settings.HIDE_BLOCKED_PEOPLE,
            Settings.BOARDS_OPEN_ON_SAVES,
            Settings.BLUR_MUTED_PINS, Settings.BLUR_BLOCKED_PINS,
            Settings.KEEP_HOME_FEED, Settings.BACK_LEAVES_HOME, Settings.HIDE_REFRESH_PILL,
            Settings.DISABLE_ANALYTICS, Settings.STRIP_LINK_TRACKING, Settings.PLAIN_PIN_LINKS,
            Settings.HIDE_ADVERTISING_ID, Settings.HIDE_RECENTS_PREVIEW, Settings.LIKE_COMMENT_HISTORY, Settings.DOWNLOAD_PINS, Settings.SAVE_IN_PINTEREST_FOLDER,
            Settings.DOWNLOAD_UNMETERED_ONLY, Settings.DOWNLOAD_NO_ROAMING, Settings.COPY_IMAGE, Settings.SHARE_IMAGE, Settings.SAVE_DOWNLOADED_PINS, Settings.DOWNLOAD_SAVED_PINS, Settings.DOWNLOAD_BOARD, Settings.BOARD_FOLDERS, Settings.SHUFFLE_BOARDS, Settings.LONG_PRESS_DOWNLOAD, Settings.LONG_PRESS_VIEW, Settings.VIEWER_ARROWS, Settings.LONG_PRESS_COPY, Settings.LONG_PRESS_DELETE, Settings.LONG_PRESS_STAYS,
            Settings.LONG_PRESS_HIDE_SAVE, Settings.LONG_PRESS_HIDE_SEND, Settings.LONG_PRESS_HIDE_SEARCH,
            Settings.LONG_PRESS_HIDE_SEND_APP, Settings.LONG_PRESS_HIDE_SEE_MORE,
            Settings.EXTERNAL_BROWSER, Settings.SYSTEM_SHARE,
            Settings.HIDE_SCREENSHOT_SHARE, Settings.HIDE_ASSISTANT, Settings.HIDE_AI_TIPS, Settings.HIDE_SEARCH_HISTORY,
            Settings.BLANK_SEARCH_PAGE,
            Settings.HIDE_SEARCH_SUGGESTIONS,
            Settings.HIDE_NAV_CREATE, Settings.HIDE_NAV_NOTIFICATIONS, Settings.HIDE_NAV_SEARCH, Settings.HIDE_HEADER_BUTTONS,
            Settings.HIDE_CREATOR_HUB, Settings.HIDE_HOME_TABS, Settings.SEARCH_BAR_TOP, Settings.SEARCH_TAB_KEYBOARD, Settings.HIDE_NAV_BADGE,
            Settings.MESSAGES_TAB, Settings.HIDE_BAR_NAMES,
            Settings.BLACK_BOTTOM_BAR, Settings.BLACK_GESTURE_STRIP, Settings.BLACK_COMMENTS, Settings.BLACK_PIN_MENU,
            Settings.BLACK_SAVE_SHEET, Settings.BLACK_SHEETS, Settings.BLACK_BOARDS, Settings.BLACK_TOASTS, Settings.BLACK_BUTTONS, Settings.TRANSPARENT_GESTURE_BAR,
            Settings.TRANSPARENT_STATUS_BAR, Settings.HIDE_CLOSEUP_BACK, Settings.HIDE_CLOSEUP_LENS, Settings.HIDE_CLOSEUP_SEARCH_LABEL,
            Settings.HIDE_CLOSEUP_LIKE, Settings.HIDE_CLOSEUP_COMMENTS, Settings.HIDE_CLOSEUP_SHARE,
            Settings.HIDE_CLOSEUP_MORE, Settings.HIDE_CLOSEUP_REMIX, Settings.HIDE_CLOSEUP_SHUFFLES,
            Settings.HIDE_CLOSEUP_REMIXED_FROM, Settings.HIDE_CLOSEUP_VISIT_SITE, Settings.SMALLER_SAVE_BUTTON,
            Settings.SAVE_COLOR_ON_RED_BUTTONS,
            Settings.HIDE_PIN_MENU_COLLAGE, Settings.HIDE_PIN_MENU_VISUAL_SEARCH, Settings.HIDE_PIN_MENU_PIN_BOOST,
            Settings.HIDE_PIN_MENU_ROWS,
            Settings.HIDE_COMMENTS, Settings.HIDE_SUGGESTED_REPLIES, Settings.HIDE_COMMENT_PREVIEWS,
            Settings.HIDE_TOPIC_SUGGESTIONS, Settings.HIDE_INBOX_UPDATES,
            Settings.QUIET_EMAIL_REMINDER, Settings.HIDE_SURVEY_PROMPTS, Settings.HIDE_POPUP_BANNERS, Settings.HIDE_OFFLINE_BANNER, Settings.HIDE_TIPS, Settings.HIDE_SAVE_BUTTON_HINT,
            Settings.HIDE_RELATED_PINS, Settings.HIDE_CREATOR_NAME, Settings.HIDE_PIN_AUTHOR, Settings.HIDE_PIN_DESCRIPTION, Settings.HIDE_GRID_TITLES, Settings.HIDE_GRID_MENU_BUTTON, Settings.SHOW_IMAGE_SIZE, Settings.SWIPE_TO_CLOSE_PINS, Settings.PIN_PAGE_ARROWS, Settings.PLAIN_ARROWS, Settings.VOLUME_KEYS_CHANGE_PINS, Settings.LOAD_PINS_AHEAD, Settings.SWIPE_BETWEEN_PINS, Settings.PIN_PAGE_FULL_SCREEN, Settings.FULL_SIZE_PROFILE_PHOTOS, Settings.BEST_VIDEO_QUALITY, Settings.HIDE_HIGHLIGHT_RING, Settings.HIDE_VISUAL_SEARCH_THUMBNAILS, Settings.FOLD_RELATED_PINS, Settings.LET_SCREEN_SLEEP, Settings.CUSTOM_SAVE_SOUND, Settings.SILENT_SAVE_TAPS, Settings.CUSTOM_SPLASH_LOGO, Settings.HIDE_HOLIDAY_ANIMATION, Settings.CUSTOM_FONT,
            Settings.HIDE_BOARD_TAB_BUTTON, Settings.HIDE_BOARD_TAB_SUBTITLE, Settings.BOARD_TAB_COVERS,
            Settings.HIDE_SAVE_TOASTS, Settings.HIDE_DOWNLOAD_TOASTS, Settings.ORIGINAL_IMAGES, Settings.SHOW_POSTED_DATE,
            Settings.HIDE_SUGGESTED_BOARDS, Settings.EXPAND_BOARD_LIST, Settings.SAVE_RIGHT_AWAY, Settings.BOARD_SEARCH, Settings.BOARD_ORDER_WHEN_SAVING, Settings.ALWAYS_ASK_FOR_BOARD,
            Settings.NO_PIN_VIDEO_AUTOPLAY, Settings.START_PIN_VIDEOS_MUTED, Settings.PINCH_TO_ZOOM_ONLY, Settings.DISABLE_UPDATE_NAG,
            Settings.FIX_PUSH_NOTIFICATIONS));

    /**
     * The list choices a file carries, each as the string its row saves, in the order the settings
     * pages show them. Still schema 1: a build from before choices were carried counts each one as
     * a name it doesn't know and leaves it out, and a file from that build names none of them, so
     * an import leaves them as they are. A value its row couldn't save refuses the whole file.
     *
     * <p>The two arrow spots are carried: each is a share of the pin page's width and height, not
     * a pixel position, so a spot dragged on one phone lands in the same place on another.
     *
     * <p>Every other StringSetting stays out, and SettingsBackupTest fails on a new one until
     * someone decides: the download folder, both save sounds with their names and the board tab
     * covers name things picked on one phone (a folder grant, sound files and pictures) that
     * another phone can't open, as does the custom font, a copied file rather than a setting; the
     * release check's results come from the network on each phone, like the check itself; and the
     * debug log filters and the experimental target confirmation are HushPinterest's own state.
     */
    static final List<StringSetting> CHOICES = Collections.unmodifiableList(Arrays.asList(
            AiPins.LABEL, SeenPins.FOR, SeenPins.KEEP, LandingTab.TAB, PostedDate.SIZE_SHOWS,
            PinPageArrows.PREVIOUS_SPOT, PinPageArrows.NEXT_SPOT, LoadAhead.PINS_AHEAD, SaveSound.VOLUME, SaveSound.STREAM,
            BoardTabs.POSITION, BoardTabCovers.DIMMING, PinMenuRows.PICKED, BoardSheet.SIZE,
            LongPressMenuSetting.PICKED));

    /**
     * The text settings a file carries beside the switches, in the same settings object: the muted
     * words as an array of strings, the Save button and Notifications dot colors as "#RRGGBB", or
     * empty for Pinterest's red, and then the {@link #CHOICES}. What a file holds is cleaned the way
     * the setting's own dialog cleans what's typed, so a file can't save anything the dialog
     * couldn't, and a color or a choice the dialog would turn down makes the whole file refused. A
     * file from before a setting was carried doesn't name it, and an import leaves that setting as
     * it is.
     */
    static final List<StringSetting> TEXTS;

    static {
        List<StringSetting> texts = new ArrayList<>(Arrays.asList(Settings.MUTED_WORDS,
                SaveButtonColorSetting.SAVE_BUTTON_COLOR, SaveButtonColorSetting.NAV_BADGE_COLOR));
        texts.addAll(CHOICES);
        TEXTS = Collections.unmodifiableList(texts);
    }

    /**
     * Bounds for the parser, well past anything this class writes, so a file built to be
     * expensive to read is refused before it is.
     */
    private static final SettingsJson.Limits LIMITS = new SettingsJson.Limits(8, 1024, 1024, 256, MAX_BYTES);

    /** Written by some editors at the start of a UTF-8 file. It isn't part of the JSON. */
    private static final String BYTE_ORDER_MARK = String.valueOf((char) 0xFEFF);

    private SettingsBackup() {
    }

    /**
     * Why a file was refused. Each one reaches the person as its own sentence: a download that
     * stopped halfway, a file from a newer HushPinterest and a photo picked by mistake call for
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
        /** JSON, but not a HushPinterest settings file, or one whose version isn't a version. */
        FORMAT,
        /** A settings file from a newer HushPinterest, in a shape this build doesn't know. */
        SCHEMA,
        /**
         * A switch that isn't true or false, a list that isn't strings, a color that isn't one or a
         * choice its row doesn't offer.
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

    /** What a file says: a value for each switch and text setting it names, and how many other names it holds. */
    public static final class Snapshot {
        private static final String SWITCHES = "switches";
        private static final String LISTS = "lists";
        private static final String UNKNOWN = "unknown";

        /** In {@link #ALLOWLIST} order, and only the switches the file named. */
        final Map<BooleanSetting, Boolean> values;
        /** In {@link #TEXTS} order, cleaned, and only the text settings the file named. */
        final Map<StringSetting, String> texts;
        /** Names the file holds that aren't settings this build knows. They're left out. */
        final int unknown;

        Snapshot(Map<BooleanSetting, Boolean> values, Map<StringSetting, String> texts, int unknown) {
            this(values, texts, unknown, true);
        }

        /**
         * [clean] false keeps each text as the phone stores it: what an import replaces, put back
         * exactly by Undo, even a value an older build saved that its row no longer offers.
         */
        private Snapshot(Map<BooleanSetting, Boolean> values, Map<StringSetting, String> texts, int unknown,
                         boolean clean) {
            if (unknown < 0 || !ALLOWLIST.containsAll(values.keySet()) || values.containsValue(null)
                    || !TEXTS.containsAll(texts.keySet()) || texts.containsValue(null)) {
                throw new IllegalArgumentException("Invalid settings snapshot");
            }
            Map<BooleanSetting, Boolean> ordered = new LinkedHashMap<>();
            for (BooleanSetting setting : ALLOWLIST) {
                if (values.containsKey(setting)) ordered.put(setting, values.get(setting));
            }
            Map<StringSetting, String> strings = new LinkedHashMap<>();
            for (StringSetting setting : TEXTS) {
                if (!texts.containsKey(setting)) continue;
                String saved = clean ? cleaned(setting, texts.get(setting)) : texts.get(setting);
                if (saved == null) throw new IllegalArgumentException("Invalid settings snapshot");
                strings.put(setting, saved);
            }
            this.values = Collections.unmodifiableMap(ordered);
            this.texts = Collections.unmodifiableMap(strings);
            this.unknown = unknown;
        }

        /**
         * The switches and text settings whose saved value this file changes, switches first.
         * Saved, not what a paused Pinterest is answered: a file holds what the person chose.
         */
        Map<Setting<?>, Object> changes() {
            Map<Setting<?>, Object> changes = new LinkedHashMap<>();
            for (Map.Entry<BooleanSetting, Boolean> entry : values.entrySet()) {
                if (!entry.getValue().equals(entry.getKey().persistedValue())) {
                    changes.put(entry.getKey(), entry.getValue());
                }
            }
            for (Map.Entry<StringSetting, String> entry : texts.entrySet()) {
                if (!entry.getValue().equals(entry.getKey().persistedValue())) {
                    changes.put(entry.getKey(), entry.getValue());
                }
            }
            return changes;
        }

        /**
         * How many switches this file changes, the number the preview and the toast give. The
         * muted words, the colors and the choices aren't counted.
         */
        int switchChanges() {
            return switchesIn(changes());
        }

        /** For the settings page's saved state, so a preview outlives the page being rebuilt. */
        Bundle toBundle() {
            Bundle switches = new Bundle();
            for (Map.Entry<BooleanSetting, Boolean> entry : values.entrySet()) {
                switches.putBoolean(entry.getKey().key, entry.getValue());
            }
            Bundle lists = new Bundle();
            for (Map.Entry<StringSetting, String> entry : texts.entrySet()) {
                lists.putString(entry.getKey().key, entry.getValue());
            }
            Bundle state = new Bundle();
            state.putBundle(SWITCHES, switches);
            state.putBundle(LISTS, lists);
            state.putInt(UNKNOWN, unknown);
            return state;
        }

        /**
         * The snapshot a page saved, or null when there's none or it isn't one. Only the switches
         * and text settings a file can carry come back, whatever the bundle holds.
         */
        @Nullable
        @SuppressWarnings("deprecation") // Bundle.get is how a value's type is checked below API 33.
        static Snapshot fromBundle(@Nullable Bundle state) {
            if (state == null) return null;
            try {
                Object switchState = state.get(SWITCHES);
                Object unknownState = state.get(UNKNOWN);
                if (!(switchState instanceof Bundle) || !(unknownState instanceof Integer)
                        || (Integer) unknownState < 0) return null;
                Bundle switches = (Bundle) switchState;
                int unknown = (Integer) unknownState;
                Map<BooleanSetting, Boolean> values = new LinkedHashMap<>();
                for (BooleanSetting setting : ALLOWLIST) {
                    if (!switches.containsKey(setting.key)) continue;
                    Object value = switches.get(setting.key);
                    if (!(value instanceof Boolean)) return null;
                    values.put(setting, (Boolean) value);
                }
                // A page saved before lists were carried has none, which is a file that names none.
                Object listState = state.get(LISTS);
                if (listState != null && !(listState instanceof Bundle)) return null;
                Map<StringSetting, String> texts = new LinkedHashMap<>();
                for (StringSetting setting : TEXTS) {
                    if (listState == null || !((Bundle) listState).containsKey(setting.key)) continue;
                    Object value = ((Bundle) listState).get(setting.key);
                    if (!(value instanceof String)) return null;
                    texts.put(setting, (String) value);
                }
                return new Snapshot(values, texts, unknown);
            } catch (RuntimeException unreadable) {
                // A saved Bundle may fail to unmarshal. Never apply the readable portion of it.
                return null;
            }
        }
    }

    enum UndoState { NONE, AVAILABLE, EXPIRED }
    enum UndoResult { UNDONE, NOTHING, EXPIRED }

    /** Temporary process state. Neither snapshot is written to a file or a preference. */
    private static final class Undo {
        final Snapshot before;
        final Snapshot after;
        final SharedPreferences store;
        final Map<Setting<?>, Long> savedRevisions = new LinkedHashMap<>();

        Undo(Snapshot before, Snapshot after) {
            this.before = before;
            this.after = after;
            store = Setting.preferences.preferences;
            for (BooleanSetting setting : ALLOWLIST) savedRevisions.put(setting, setting.savedWriteRevision());
            for (StringSetting setting : TEXTS) savedRevisions.put(setting, setting.savedWriteRevision());
        }
    }

    // Read and written under the same lock as Setting.save/saveAll.
    @Nullable private static Undo pendingUndo;
    private static boolean undoExpired;

    private static Snapshot current() {
        Map<BooleanSetting, Boolean> values = new LinkedHashMap<>();
        for (BooleanSetting setting : ALLOWLIST) values.put(setting, setting.persistedValue());
        Map<StringSetting, String> texts = new LinkedHashMap<>();
        for (StringSetting setting : TEXTS) texts.put(setting, setting.persistedValue());
        return new Snapshot(values, texts, 0, false);
    }

    /**
     * [value] the way [setting]'s own dialog or list saves it, or null for a color that dialog
     * turns down or a choice its list doesn't offer.
     */
    @Nullable
    static String cleaned(StringSetting setting, String value) {
        if (setting instanceof MutedWordsSetting) return MutedWordsSetting.clean(value).saved;
        if (setting instanceof SaveButtonColorSetting) return SaveButtonColorSetting.clean(value);
        if (setting == SeenPins.KEEP) return limit(value);
        if (setting == PinMenuRows.PICKED) return rows(value, true);
        if (setting == PinPageArrows.PREVIOUS_SPOT || setting == PinPageArrows.NEXT_SPOT) return spot(value);
        String[] offered = offered(setting);
        return offered != null && Arrays.asList(offered).contains(value) ? value : null;
    }

    /** The values a choice's list offers, for the choices that are one of a list, else null. */
    @Nullable
    private static String[] offered(StringSetting setting) {
        if (setting == AiPins.LABEL) return AiPins.LABELS;
        if (setting == SeenPins.FOR) return SeenPins.DURATIONS;
        if (setting == LandingTab.TAB) return LandingTab.TABS;
        if (setting == PostedDate.SIZE_SHOWS) return PostedDate.SHOWS;
        if (setting == LoadAhead.PINS_AHEAD) return LoadAhead.CHOICES;
        if (setting == SaveSound.VOLUME) return SaveSound.VOLUMES;
        if (setting == SaveSound.STREAM) return SaveSound.STREAMS;
        if (setting == BoardTabs.POSITION) return BoardTabs.POSITIONS;
        if (setting == BoardTabCovers.DIMMING) return BoardTabCovers.DIMMINGS;
        if (setting == BoardSheet.SIZE) return BoardSheet.SIZES;
        if (setting == LongPressMenuSetting.PICKED) return LongPressMenuSetting.MENUS;
        return null;
    }

    /**
     * Seen pins to remember as its row saves it: unlimited, or a whole number in the range the
     * number box takes, written without separators or leading zeros.
     */
    @Nullable
    private static String limit(String value) {
        if (SeenPins.UNLIMITED.equals(value)) return value;
        if (value.isEmpty() || value.length() > 10) return null;
        long count = 0;
        for (int at = 0; at < value.length(); at++) {
            char digit = value.charAt(at);
            if (digit < '0' || digit > '9') return null;
            count = count * 10 + (digit - '0');
        }
        return count >= SeenPins.MIN_LIMIT && count <= SeenPins.MAX_LIMIT ? String.valueOf(count) : null;
    }

    /**
     * The hidden pin menu rows as the list saves them: row keys, each once, comma separated.
     * [strict] refuses a key no row has, the way an import does; otherwise it's dropped, the way the
     * menu passes over it.
     */
    @Nullable
    private static String rows(String value, boolean strict) {
        Set<String> keys = new LinkedHashSet<>();
        for (String key : value.split(",")) {
            String trimmed = key.trim();
            if (trimmed.isEmpty()) continue;
            if (PinMenuRows.isRow(trimmed)) keys.add(trimmed);
            else if (strict) return null;
        }
        return String.join(",", keys);
    }

    /** An arrow's spot as a drag saves it, or empty for the side of the pin. */
    @Nullable
    private static String spot(String value) {
        if (value.isEmpty()) return value;
        float[] spot = PinPageArrows.spot(value);
        return spot == null ? null : PinPageArrows.spot(spot[0], spot[1]);
    }

    /**
     * [saved] the way a file carries it. A value its row couldn't have saved, left by an older
     * build, goes out as what the feature makes of it, so the file still imports: the pin menu rows
     * it knows, the limit Seen pins to remember reads, or the default.
     */
    private static String exported(StringSetting setting, String saved) {
        String clean = cleaned(setting, saved);
        if (clean != null) return clean;
        if (setting == PinMenuRows.PICKED) return rows(saved, false);
        if (setting == SeenPins.KEEP) {
            int limit = SeenPins.limitOf(saved);
            return limit == Integer.MAX_VALUE ? SeenPins.UNLIMITED : String.valueOf(limit);
        }
        return setting.defaultValue;
    }

    /** How many of [changes] are switches: the number the preview and the toast give. */
    static int switchesIn(Map<Setting<?>, Object> changes) {
        int switches = 0;
        for (Setting<?> setting : changes.keySet()) {
            if (setting instanceof BooleanSetting) switches++;
        }
        return switches;
    }

    /** Later changes to excluded state, such as Pause or Debug, never invalidate this snapshot. */
    static UndoState undoState() {
        synchronized (Setting.class) {
            if (pendingUndo != null) {
                if (pendingUndo.store != Setting.preferences.preferences) {
                    discardUndo();
                } else if (!matches(pendingUndo)) {
                    pendingUndo = null;
                    undoExpired = true;
                }
            }
            return pendingUndo != null ? UndoState.AVAILABLE
                    : undoExpired ? UndoState.EXPIRED : UndoState.NONE;
        }
    }

    private static boolean matches(Undo undo) {
        try {
            for (Map.Entry<BooleanSetting, Boolean> entry : undo.after.values.entrySet()) {
                BooleanSetting setting = entry.getKey();
                if (setting.savedWriteRevision() != undo.savedRevisions.get(setting)) return false;
                boolean stored = Setting.preferences.preferences.getBoolean(setting.key, setting.defaultValue);
                if (stored != entry.getValue() || !entry.getValue().equals(setting.savedValue())) return false;
            }
            for (Map.Entry<StringSetting, String> entry : undo.after.texts.entrySet()) {
                StringSetting setting = entry.getKey();
                if (setting.savedWriteRevision() != undo.savedRevisions.get(setting)) return false;
                if (!entry.getValue().equals(setting.persistedValue()) || !entry.getValue().equals(setting.savedValue())) {
                    return false;
                }
            }
            return true;
        } catch (RuntimeException unreadable) {
            return false;
        }
    }

    static void discardUndo() {
        synchronized (Setting.class) {
            pendingUndo = null;
            undoExpired = false;
        }
    }

    /** Restores one import, provided no subsequent saved-switch edit would be overwritten. */
    static UndoResult undo() throws ApplyFailed {
        synchronized (Setting.class) {
            UndoState state = undoState();
            if (state != UndoState.AVAILABLE) {
                return state == UndoState.EXPIRED ? UndoResult.EXPIRED : UndoResult.NOTHING;
            }
            try {
                write(pendingUndo.before.changes());
            } catch (ApplyFailed failed) {
                // A recovered failure can be retried. A partial recovery can't safely be undone.
                undoState();
                throw failed;
            }
            discardUndo();
            return UndoResult.UNDONE;
        }
    }

    /** Whether a file carries the setting under [key]. Null stands for all of them, as a cleared store reports it. */
    static boolean carries(@Nullable String key) {
        return key == null || ALLOWLIST.stream().anyMatch(setting -> setting.key.equals(key))
                || TEXTS.stream().anyMatch(setting -> setting.key.equals(key));
    }

    /**
     * The file for the switches and text settings as they're saved now. Saved rather than what a
     * paused Pinterest is answered, so exporting while paused keeps what the person chose.
     */
    public static String create() throws JSONException {
        JSONObject switches = new JSONObject();
        for (BooleanSetting setting : ALLOWLIST) {
            switches.put(setting.key, setting.persistedValue().booleanValue());
        }
        for (StringSetting setting : TEXTS) {
            String saved = setting.persistedValue();
            switches.put(setting.key, setting instanceof MutedWordsSetting
                    ? new JSONArray(MutedWordsSetting.entries(saved)) : exported(setting, saved));
        }
        return new JSONObject()
                .put(FORMAT_NAME, FORMAT)
                .put(SCHEMA_NAME, SCHEMA)
                .put(SETTINGS_NAME, switches)
                .toString(2);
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
            throw new Rejected(Reason.FORMAT, "Not a HushPinterest settings file");
        }
        // A version is a whole number this build wrote or a later one. A later one is refused
        // rather than read field by field, which could land half of a file this build doesn't
        // understand. Anything else in its place was never written by HushPinterest.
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
        Map<String, StringSetting> strings = new HashMap<>();
        for (StringSetting setting : TEXTS) strings.put(setting.key, setting);
        Map<BooleanSetting, Boolean> found = new HashMap<>();
        Map<StringSetting, String> texts = new LinkedHashMap<>();
        JSONObject values = (JSONObject) settings;
        for (Iterator<String> names = values.keys(); names.hasNext(); ) {
            String name = names.next();
            StringSetting string = strings.get(name);
            if (string != null) {
                texts.put(string, string instanceof MutedWordsSetting ? listFrom(values.opt(name), name)
                        : string instanceof SaveButtonColorSetting ? colorFrom(values.opt(name), name)
                        : choiceFrom(string, values.opt(name), name));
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
        return new Snapshot(ordered, texts, unknown);
    }

    /** A list as a file holds it, an array of strings, read back the way its dialog saves it. */
    private static String listFrom(@Nullable Object value, String name) throws Rejected {
        if (!(value instanceof JSONArray)) throw new Rejected(Reason.VALUE, "Not a list of words: " + name);
        JSONArray array = (JSONArray) value;
        List<String> entries = new ArrayList<>(array.length());
        for (int i = 0; i < array.length(); i++) {
            Object entry = array.opt(i);
            if (!(entry instanceof String)) throw new Rejected(Reason.VALUE, "Not a list of words: " + name);
            entries.add((String) entry);
        }
        return MutedWordsSetting.clean(String.join("\n", entries)).saved;
    }

    /**
     * A color as a file holds it, "#RRGGBB" or empty for Pinterest's red, read back the way its
     * dialog saves it. Anything the dialog would turn down refuses the file.
     */
    private static String colorFrom(@Nullable Object value, String name) throws Rejected {
        String color = value instanceof String ? SaveButtonColorSetting.clean((String) value) : null;
        if (color == null) throw new Rejected(Reason.VALUE, "Not a color: " + name);
        return color;
    }

    /**
     * A choice as a file holds it, the string its row saves. A value the row doesn't offer, or one
     * that isn't a string, refuses the file. The long-press menu was a switch before it was a
     * choice, so a file from then holds true or false for it, which reads as the choice it meant.
     */
    private static String choiceFrom(StringSetting setting, @Nullable Object value, String name) throws Rejected {
        if (setting == LongPressMenuSetting.PICKED && value instanceof Boolean) {
            return LongPressMenuSetting.fromSwitch((Boolean) value);
        }
        String choice = value instanceof String ? cleaned(setting, (String) value) : null;
        if (choice == null) throw new Rejected(Reason.VALUE, "Not a choice its row offers: " + name);
        return choice;
    }

    /**
     * Writes the switches and text settings a file changes, all of them in one preference commit.
     * A setting the file doesn't name is left as it is.
     *
     * @return how many switches changed. A changed list, color or choice isn't counted.
     * @throws ApplyFailed when the commit failed. {@link Setting#saveAll} puts the switches
     *                     back, live and stored; {@link ApplyFailed#rolledBack} says whether that
     *                     worked for every one of them.
     */
    static int apply(Snapshot snapshot) throws ApplyFailed {
        synchronized (Setting.class) {
            Map<Setting<?>, Object> changes = snapshot.changes();
            if (changes.isEmpty()) return 0;
            Snapshot before = current();
            write(changes);
            pendingUndo = new Undo(before, current());
            undoExpired = false;
            return switchesIn(changes);
        }
    }

    private static void write(Map<Setting<?>, Object> changes) throws ApplyFailed {
        try {
            Setting.saveAll(changes);
        } catch (Setting.BatchFailed failed) {
            throw new ApplyFailed(failed.restored, failed);
        } catch (IOException | RuntimeException refused) {
            // Refused before anything was written.
            throw new ApplyFailed(true, refused);
        }
    }
}
