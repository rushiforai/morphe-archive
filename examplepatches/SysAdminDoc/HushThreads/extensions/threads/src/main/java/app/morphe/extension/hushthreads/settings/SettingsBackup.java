/*
 * Forked from https://github.com/SysAdminDoc/Hushfacebook at c15d4f79 (GPL-3.0),
 * modified for HushThreads (Threads), 2026.
 *
 * Forked from:
 * https://github.com/SysAdminDoc/hushfeed/blob/bcc57ee555f4346c4eb1cbdae9f6ca8a3fa6fef4/extensions/tiktok/src/main/java/app/morphe/extension/tiktok/settings/SettingsBackup.java
 * Copyright 2026 Hushfeed contributors (GPL-3.0).
 *
 * Modified for Hushfacebook (Facebook), 2026: an exact list of the switches in place of every
 * setting, no Feature Gate Lab, reset, undo or journal, an import read into a preview before
 * anything is written, and a refusal of its own for a name given twice.
 */
package app.morphe.extension.hushthreads.settings;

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

import org.json.JSONException;
import org.json.JSONObject;

import app.morphe.extension.hushthreads.ads.RepostSettings;
import app.morphe.extension.hushthreads.comments.CommentSettings;
import app.morphe.extension.hushthreads.download.DownloadQuality;
import app.morphe.extension.hushthreads.download.FileNameTemplate;
import app.morphe.extension.hushthreads.download.SaveFolder;
import app.morphe.extension.hushthreads.download.SaveSettings;
import app.morphe.extension.hushthreads.misc.ShareDomain;
import app.morphe.extension.hushthreads.misc.SimRegions;
import app.morphe.extension.shared.settings.BooleanSetting;
import app.morphe.extension.shared.settings.IntegerSetting;
import app.morphe.extension.shared.settings.Setting;
import app.morphe.extension.shared.settings.SettingsJson;

/**
 * HushThreads's switches as a file, and back.
 *
 * <p>Morphe Manager can export the patches that were picked and the signing key. It can't see the
 * switches, which live in Threads' own data, so a reinstall or a new phone started them all over.
 * This writes them to a JSON file the person chooses and reads one back.
 *
 * <p>Only the switches in {@link #ALLOWLIST} go out or come in. Pause, safe mode, the debug
 * settings, the app language and the counters HushThreads keeps for itself stay out, and so do
 * the log, the diagnostic data and anything about the person or the phone: a file is a format
 * name, a version number and one true or false per switch. An import applies what it read in one
 * preference commit. A file that is too large, isn't JSON, names something twice, holds a value of
 * the wrong type or comes from a newer version changes nothing.
 * <p>The release check stays out of the file: it puts the phone online, so it's switched on
 * from the phone's own screen, never by a file.
 *
 * <p>Call the file and preference work on a worker thread.
 */
public final class SettingsBackup {
    /** Far more than a settings file needs: one is a few hundred bytes, plus any comment filter list. */
    public static final int MAX_BYTES = 64 * 1024;
    /** Longest comment-filter pattern list, or list of accounts, accepted in a settings file, in UTF-8 bytes. */
    static final int MAX_PATTERNS_BYTES = 16 * 1024;
    public static final String FORMAT = "hushthreads-settings";
    /** The file shape this build writes and the newest it reads. A file declaring more is refused. */
    static final int SCHEMA = 2;

    static final String FORMAT_NAME = "format";
    static final String SCHEMA_NAME = "schema";
    static final String SETTINGS_NAME = "settings";

    /**
     * The switches a file carries, and the only settings an import can write: every feature
     * switch, and nothing of HushThreads's own. A switch added to {@link Settings} stays out
     * until someone decides it belongs here, and SettingsBackupTest fails until they do.
     */
    static final List<BooleanSetting> ALLOWLIST = Collections.unmodifiableList(Arrays.asList(
            Settings.HIDE_ADS,
            Settings.HIDE_SUGGESTED_USERS,
            Settings.HIDE_SEARCH_SUGGESTIONS,
            Settings.HIDE_SUGGESTED_THREADS,
            Settings.HIDE_INTEREST_PROMPTS,
            Settings.HIDE_LIVE_CHATS,
            Settings.HIDE_REPOSTS,
            Settings.HIDE_AI_LABELED_POSTS,
            Settings.HIDE_META_AI,
            Settings.HIDE_TRENDS,
            Settings.HIDE_ACTIVITY_SUGGESTIONS,
            Settings.BLOCK_RETURN_REFRESH,
            Settings.RETURN_REFRESH_NO_LIMIT,
            Settings.DISABLE_VIDEO_AUTOPLAY,
            Settings.DISABLE_VIDEO_LOOPING,
            Settings.MAX_IMAGE_QUALITY,
            Settings.DISABLE_SWIPE_TO_SEARCH,
            Settings.SANITIZE_SHARING_LINKS,
            Settings.OPEN_LINKS_EXTERNALLY,
            Settings.DISABLE_ANALYTICS,
            Settings.DISABLE_SCREENSHOT_DETECTION,
            Settings.STRIP_PHOTO_METADATA,
            Settings.SPOOF_SIM_REGION,
            Settings.DONT_SAVE_RECENT_SEARCHES,
            Settings.HIDE_TYPING,
            Settings.HIDE_SEEN,
            Settings.PURE_BLACK,
            Settings.HEADER_LOGO,
            Settings.CUSTOM_FONT,
            Settings.HIDE_INSTAGRAM_BUTTON,
            Settings.HIDE_CREATE_GROUP_BUTTON,
            Settings.HIDE_SHARE_SUGGESTIONS,
            Settings.HIDE_ACTIVITY_BADGE,
            Settings.HIDE_NOTIFICATION_PROMPTS,
            Settings.FLOATING_TAB_BAR,
            Settings.HIDE_GHOST_POST_BUBBLES,
            Settings.FULL_SIZE_PROFILE_PICTURES,
            Settings.EXACT_POST_TIMES,
            Settings.EXACT_POST_TIMES_KEEP_SHORT,
            Settings.HIDE_LIKE_BUTTON,
            Settings.HIDE_REPLY_BUTTON,
            Settings.HIDE_REPOST_BUTTON,
            Settings.HIDE_SHARE_BUTTON,
            Settings.HIDE_SAVE_BUTTON,
            Settings.HOLD_TO_REPOST,
            Settings.FILTER_COMMENTS,
            Settings.HIDE_COMMENT_LINKS,
            Settings.FILTER_FEED_POSTS,
            Settings.SAVE_MEDIA,
            Settings.DOWNLOAD_COMPATIBLE,
            Settings.SAVE_POST_AUTHOR,
            Settings.SAVE_POST_TEXT,
            Settings.SAVE_POST_LIKES,
            Settings.SAVE_POST_REPLIES,
            Settings.COPY_TEXT));

    /**
     * Non-boolean user preferences carried in schema 2 files. ReleaseCheck, Pause, Safe Mode,
     * diagnostics and internal navigation state stay strictly out.
     */
    static final List<Setting<?>> VALUE_ALLOWLIST = Collections.unmodifiableList(Arrays.<Setting<?>>asList(
            CommentSettings.FILTER_COMMENT_PATTERNS,
            RepostSettings.ACCOUNTS,
            SaveSettings.DOWNLOAD_QUALITY,
            SaveSettings.SAVE_FOLDER,
            SaveSettings.FILENAME_TEMPLATE,
            SaveSettings.REPLY_LIMIT,
            SaveSettings.REPLY_DEPTH,
            SimRegions.REGION,
            ShareDomain.DOMAIN));

    /** Every setting a schema 2 file carries, switches first then value preferences. */
    static List<Setting<?>> allAllowlisted() {
        List<Setting<?>> all = new ArrayList<>(ALLOWLIST.size() + VALUE_ALLOWLIST.size());
        all.addAll(ALLOWLIST);
        all.addAll(VALUE_ALLOWLIST);
        return Collections.unmodifiableList(all);
    }

    /**
     * Bounds for the parser, well past anything this class writes, so a file built to be
     * expensive to read is refused before it is. Individual string settings enforce tighter
     * per-setting bounds in {@link #parseValue}.
     */
    private static final SettingsJson.Limits LIMITS = new SettingsJson.Limits(8, 1024, MAX_BYTES, 256, MAX_BYTES);

    /** Written by some editors at the start of a UTF-8 file. It isn't part of the JSON. */
    private static final String BYTE_ORDER_MARK = String.valueOf((char) 0xFEFF);

    private SettingsBackup() {
    }

    /**
     * Why a file was refused. Each one reaches the person as its own sentence: a download that
     * stopped halfway, a file from a newer HushThreads and a photo picked by mistake call for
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
        /** JSON, but not a HushThreads settings file, or one whose version isn't a version. */
        FORMAT,
        /** A settings file from a newer HushThreads, in a shape this build doesn't know. */
        SCHEMA,
        /** A switch whose value isn't true or false. */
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

    /** What a file says: a value for each allowlisted setting it names, and how many other names it holds. */
    public static final class Snapshot {
        private static final String SWITCHES = "switches";
        private static final String PREFERENCES = "preferences";
        private static final String UNKNOWN = "unknown";

        /** In allowlist order, and only the settings the file named. */
        final Map<Setting<?>, Object> values;
        /** Names the file holds that aren't settings this build knows. They're left out. */
        final int unknown;

        Snapshot(Map<Setting<?>, Object> values, int unknown) {
            this.values = Collections.unmodifiableMap(values);
            this.unknown = unknown;
        }

        /**
         * The settings whose saved value this file changes. Saved, not what a paused Threads is
         * answered: a file holds what the person chose.
         */
        Map<Setting<?>, Object> changes() {
            Map<Setting<?>, Object> changes = new LinkedHashMap<>();
            for (Map.Entry<Setting<?>, Object> entry : values.entrySet()) {
                if (!entry.getValue().equals(entry.getKey().savedValue())) {
                    changes.put(entry.getKey(), entry.getValue());
                }
            }
            return changes;
        }

        /** How many settings this file changes, the number the preview and the toast give. */
        int switchChanges() {
            return changes().size();
        }

        /** For the settings page's saved state, so a preview outlives the page being rebuilt. */
        Bundle toBundle() {
            Bundle switches = new Bundle();
            Bundle preferences = new Bundle();
            for (Map.Entry<Setting<?>, Object> entry : values.entrySet()) {
                Setting<?> setting = entry.getKey();
                Object value = entry.getValue();
                if (setting instanceof BooleanSetting) {
                    switches.putBoolean(setting.key, (Boolean) value);
                } else if (value instanceof Integer) {
                    preferences.putInt(setting.key, (Integer) value);
                } else if (value instanceof DownloadQuality) {
                    preferences.putString(setting.key, ((DownloadQuality) value).fileValue);
                } else if (value instanceof String) {
                    preferences.putString(setting.key, (String) value);
                }
            }
            Bundle state = new Bundle();
            state.putBundle(SWITCHES, switches);
            state.putBundle(PREFERENCES, preferences);
            state.putInt(UNKNOWN, unknown);
            return state;
        }

        /**
         * The snapshot a page saved, or null when there's none or it isn't one. Only allowlisted
         * settings with valid values come back, whatever the bundle holds.
         */
        @Nullable
        @SuppressWarnings("deprecation") // Bundle.get is how a value's type is checked below API 33.
        static Snapshot fromBundle(@Nullable Bundle state) {
            if (state == null) return null;
            Bundle switches = state.getBundle(SWITCHES);
            int unknown = state.getInt(UNKNOWN, -1);
            if (switches == null || unknown < 0) return null;
            Map<Setting<?>, Object> values = new LinkedHashMap<>();
            for (BooleanSetting setting : ALLOWLIST) {
                Object value = switches.get(setting.key);
                if (value instanceof Boolean) values.put(setting, value);
            }
            Bundle preferences = state.getBundle(PREFERENCES);
            if (preferences != null) {
                for (Setting<?> setting : VALUE_ALLOWLIST) {
                    if (!preferences.containsKey(setting.key)) continue;
                    Object raw = preferences.get(setting.key);
                    try {
                        values.put(setting, parseValue(setting, raw));
                    } catch (Rejected ignored) {
                        // A tampered saved-state entry is dropped like an unknown one.
                    }
                }
            }
            return new Snapshot(values, unknown);
        }
    }

    /**
     * The file for the allowlisted settings as they're saved now. Saved rather than what a paused
     * Threads is answered, so exporting while paused keeps what the person chose.
     */
    public static String create() throws JSONException {
        JSONObject settings = new JSONObject();
        for (BooleanSetting setting : ALLOWLIST) {
            settings.put(setting.key, setting.savedValue().booleanValue());
        }
        for (Setting<?> setting : VALUE_ALLOWLIST) {
            settings.put(setting.key, encodeValue(setting));
        }
        return new JSONObject()
                .put(FORMAT_NAME, FORMAT)
                .put(SCHEMA_NAME, SCHEMA)
                .put(SETTINGS_NAME, settings)
                .toString(2);
    }

    private static Object encodeValue(Setting<?> setting) {
        Object saved = setting.savedValue();
        if (saved instanceof DownloadQuality) return ((DownloadQuality) saved).fileValue;
        if (isTypedList(setting) && saved instanceof String) {
            return boundPatterns((String) saved);
        }
        if (setting == SaveSettings.SAVE_FOLDER && saved instanceof String) {
            return SaveFolder.isImportable((String) saved) ? saved : SaveFolder.sanitize((String) saved);
        }
        if (setting == SaveSettings.FILENAME_TEMPLATE && saved instanceof String) {
            return FileNameTemplate.isImportable((String) saved) ? saved : FileNameTemplate.sanitize((String) saved);
        }
        if (setting == SimRegions.REGION && saved instanceof String) {
            SimRegions.Region region = SimRegions.find((String) saved);
            return region != null ? region.iso : SimRegions.REGION.defaultValue;
        }
        if (setting == ShareDomain.DOMAIN && saved instanceof String) return ShareDomain.clean((String) saved);
        return saved;
    }

    /** Whether [setting] is a list the person types: the words Filter comments goes by, or whose reposts come out. */
    private static boolean isTypedList(Setting<?> setting) {
        return setting == CommentSettings.FILTER_COMMENT_PATTERNS || setting == RepostSettings.ACCOUNTS;
    }

    /** Removes NULs and truncates [text] to at most {@link #MAX_PATTERNS_BYTES} UTF-8 bytes on a code-point boundary. */
    private static String boundPatterns(String text) {
        if (text.indexOf('\0') >= 0) text = text.replace("\0", "");
        if (text.getBytes(StandardCharsets.UTF_8).length <= MAX_PATTERNS_BYTES) return text;
        int bytes = 0;
        int end = 0;
        for (int i = 0; i < text.length(); ) {
            int cp = text.codePointAt(i);
            int size = cp < 0x80 ? 1 : cp < 0x800 ? 2 : cp < 0x10000 ? 3 : 4;
            if (bytes + size > MAX_PATTERNS_BYTES) break;
            bytes += size;
            i += Character.charCount(cp);
            end = i;
        }
        return text.substring(0, end);
    }

    private static Object parseValue(Setting<?> setting, @Nullable Object raw) throws Rejected {
        if (setting instanceof BooleanSetting) {
            if (!(raw instanceof Boolean)) {
                throw new Rejected(Reason.VALUE, "Not true or false: " + setting.key);
            }
            return raw;
        }
        if (isTypedList(setting)) {
            if (!(raw instanceof String)) {
                throw new Rejected(Reason.VALUE, "Not text: " + setting.key);
            }
            String text = (String) raw;
            if (text.getBytes(StandardCharsets.UTF_8).length > MAX_PATTERNS_BYTES || text.indexOf('\0') >= 0) {
                throw new Rejected(Reason.VALUE, "List too long or invalid: " + setting.key);
            }
            return text;
        }
        if (setting == SaveSettings.DOWNLOAD_QUALITY) {
            DownloadQuality quality = DownloadQuality.fromFile(raw);
            if (quality == null) {
                throw new Rejected(Reason.VALUE, "Unknown download quality: " + setting.key);
            }
            return quality;
        }
        if (setting == SaveSettings.SAVE_FOLDER) {
            if (!(raw instanceof String) || !SaveFolder.isImportable((String) raw)) {
                throw new Rejected(Reason.VALUE, "Invalid save folder: " + setting.key);
            }
            return raw;
        }
        if (setting == SaveSettings.FILENAME_TEMPLATE) {
            if (!(raw instanceof String) || !FileNameTemplate.isImportable((String) raw)) {
                throw new Rejected(Reason.VALUE, "Invalid filename template: " + setting.key);
            }
            return raw;
        }
        if (setting instanceof IntegerSetting) {
            if (!(raw instanceof Integer)) {
                throw new Rejected(Reason.VALUE, "Not an integer: " + setting.key);
            }
            int number = (Integer) raw;
            IntegerSetting intSetting = (IntegerSetting) setting;
            if (number < intSetting.minimum() || number > intSetting.maximum()) {
                throw new Rejected(Reason.VALUE, "Integer out of range: " + setting.key);
            }
            return number;
        }
        if (setting == SimRegions.REGION) {
            if (!(raw instanceof String)) {
                throw new Rejected(Reason.VALUE, "Not a region code: " + setting.key);
            }
            SimRegions.Region region = SimRegions.find((String) raw);
            if (region == null || !region.iso.equals(raw)) {
                throw new Rejected(Reason.VALUE, "Unknown region code: " + setting.key);
            }
            return raw;
        }
        if (setting == ShareDomain.DOMAIN) {
            // Empty is Threads' own address. Anything else has to be the bare host the row keeps.
            if (!(raw instanceof String) || !ShareDomain.clean((String) raw).equals(raw)) {
                throw new Rejected(Reason.VALUE, "Not a website's host: " + setting.key);
            }
            return raw;
        }
        throw new Rejected(Reason.VALUE, "Unsupported setting: " + setting.key);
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
            throw new Rejected(Reason.FORMAT, "Not a HushThreads settings file");
        }
        // A version is a whole number this build wrote or a later one. A later one is refused
        // rather than read field by field, which could land half of a file this build doesn't
        // understand. Anything else in its place was never written by HushThreads.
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

        int schemaVersion = (Integer) schema;
        int unknown = 0;
        for (Iterator<String> names = root.keys(); names.hasNext(); ) {
            String name = names.next();
            if (!FORMAT_NAME.equals(name) && !SCHEMA_NAME.equals(name) && !SETTINGS_NAME.equals(name)) {
                unknown++;
            }
        }
        List<Setting<?>> accepted = schemaVersion >= 2 ? allAllowlisted() : Collections.<Setting<?>>unmodifiableList(ALLOWLIST);
        Map<String, Setting<?>> known = new HashMap<>();
        for (Setting<?> setting : accepted) known.put(setting.key, setting);
        Map<Setting<?>, Object> found = new HashMap<>();
        JSONObject values = (JSONObject) settings;
        for (Iterator<String> names = values.keys(); names.hasNext(); ) {
            String name = names.next();
            Setting<?> setting = known.get(name);
            if (setting == null) {
                // A name this schema/build doesn't know, Pause and the debug settings included:
                // left out and counted, so the preview can say so.
                unknown++;
                continue;
            }
            found.put(setting, parseValue(setting, values.opt(name)));
        }
        Map<Setting<?>, Object> ordered = new LinkedHashMap<>();
        for (Setting<?> setting : accepted) {
            Object value = found.get(setting);
            if (value != null) ordered.put(setting, value);
        }
        return new Snapshot(ordered, unknown);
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
            return changes.size();
        } catch (Setting.BatchFailed failed) {
            throw new ApplyFailed(failed.restored, failed);
        } catch (IOException | RuntimeException refused) {
            // Refused before anything was written.
            throw new ApplyFailed(true, refused);
        }
    }
}
