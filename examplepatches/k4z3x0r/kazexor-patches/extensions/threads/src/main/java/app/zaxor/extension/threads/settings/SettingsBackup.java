/*
 * Ported and adapted for KazeXor Patches (Threads X0R) from
 * https://github.com/SysAdminDoc/HushThreads (GPL-3.0).
 * Original upstream copyright and license notices preserved below.
 */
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
package app.zaxor.extension.threads.settings;

import android.os.Bundle;

import androidx.annotation.Nullable;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.json.JSONException;
import org.json.JSONObject;

import app.zaxor.extension.threads.shared.settings.BooleanSetting;
import app.zaxor.extension.threads.shared.settings.Setting;
import app.zaxor.extension.threads.shared.settings.SettingsJson;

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
    /** Far more than a settings file needs: one is a few hundred bytes. */
    public static final int MAX_BYTES = 64 * 1024;
    public static final String FORMAT = "hushthreads-settings";
    /** The file shape this build writes and the newest it reads. A file declaring more is refused. */
    static final int SCHEMA = 1;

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
            Settings.BLOCK_RETURN_REFRESH,
            Settings.RETURN_REFRESH_NO_LIMIT,
            Settings.DISABLE_VIDEO_AUTOPLAY,
            Settings.MAX_IMAGE_QUALITY,
            Settings.DISABLE_SWIPE_TO_SEARCH,
            Settings.SANITIZE_SHARING_LINKS,
            Settings.OPEN_LINKS_EXTERNALLY,
            Settings.DISABLE_ANALYTICS,
            Settings.DISABLE_SCREENSHOT_DETECTION,
            Settings.SPOOF_SIM_REGION,
            Settings.PURE_BLACK,
            Settings.HEADER_LOGO,
            Settings.CUSTOM_FONT,
            Settings.HIDE_INSTAGRAM_BUTTON,
            Settings.HIDE_CREATE_GROUP_BUTTON,
            Settings.HIDE_ACTIVITY_BADGE,
            Settings.FLOATING_TAB_BAR,
            Settings.HIDE_GHOST_POST_BUBBLES,
            Settings.FULL_SIZE_PROFILE_PICTURES,
            Settings.EXACT_POST_TIMES,
            Settings.HIDE_LIKE_BUTTON,
            Settings.HIDE_REPLY_BUTTON,
            Settings.HIDE_REPOST_BUTTON,
            Settings.HIDE_SHARE_BUTTON,
            Settings.HIDE_SAVE_BUTTON,
            Settings.FILTER_COMMENTS,
            Settings.HIDE_COMMENT_LINKS,
            Settings.SAVE_MEDIA,
            Settings.DOWNLOAD_COMPATIBLE,
            Settings.COPY_TEXT,
            Settings.HIDE_FEED_TRENDS,
            Settings.HIDE_FEED_COMMUNITIES,
            Settings.HIDE_FEED_UPSELLS,
            Settings.HIDE_FEED_CROSS_APP,
            Settings.FILTER_FEED_POSTS,
            Settings.HIDE_FEED_REPOSTS,
            Settings.HIDE_FEED_QUOTES,
            Settings.HIDE_FEED_LINKS,
            Settings.HIDE_AI_LABELED_POSTS,
            Settings.HIDE_GHOST_FEED_POSTS,
            Settings.HIDE_VERIFIED_POSTS,
            Settings.HIDE_META_AI_PROMPTS,
            Settings.AUTO_REVEAL_SPOILERS,
            Settings.DISABLE_VIDEO_LOOPING,
            Settings.CUSTOM_SHARE_DOMAIN,
            Settings.DM_HIDE_TYPING,
            Settings.DM_HIDE_READ_RECEIPTS,
            Settings.HIDE_VERIFIED_BADGES,
            Settings.CUSTOM_ACCENT_COLOR,
            Settings.HIGH_REFRESH_RATE,
            Settings.DISABLE_HDR_BOOST,
            Settings.OLED_NIGHT_DIMMER,
            Settings.CUSTOM_UI_FONT_SCALE,
            Settings.KEEP_SCREEN_AWAKE,
            Settings.DISABLE_HAPTIC_FEEDBACK,
            Settings.ALLOW_LANDSCAPE_SPLIT_SCREEN,
            Settings.DOUBLE_BACK_TO_EXIT,
            Settings.VIDEO_PLAYBACK_SPEED,
            Settings.DEFAULT_VIDEO_AUDIO,
            Settings.DEFAULT_HOME_FEED,
            Settings.HIGH_QUALITY_UPLOADS,
            Settings.STRIP_UPLOAD_EXIF_GPS,
            Settings.HIDE_TAB_SEARCH,
            Settings.HIDE_TAB_CREATE,
            Settings.HIDE_TAB_ACTIVITY,
            Settings.HIDE_TAB_INBOX,
            Settings.HIDE_ENGAGEMENT_COUNTS,
            Settings.CONFIRM_LIKE,
            Settings.CONFIRM_REPOST,
            Settings.CONSCIOUS_USAGE_GATE,
            Settings.GRAYSCALE_READING_MODE,
            Settings.LOCAL_NOTES_VAULT,
            Settings.THREADS_ANTI_DOOMSCROLL_TIMER,
            Settings.THREADS_OFFLINE_POST_VAULT,
            Settings.THREADS_HIGH_CONTRAST_TIMESTAMPS,
            Settings.THREADS_METERED_MEDIA_GUARD,
            Settings.THREADS_PRE_UPLOAD_EXIF_STRIP));

    /**
     * Hard security-boundary keys that must NEVER be exported or overwritten by an imported JSON
     * backup (credentials, App Lock state, screenshot/Recents security controls, proxy config).
     */
    static final java.util.Set<String> SENSITIVE_KEYS = Collections.unmodifiableSet(new java.util.HashSet<>(Arrays.asList(
            "zaxor_threads_app_lock",
            "zaxor_threads_app_lock_pin_hash",
            "zaxor_threads_app_lock_grace",
            "zaxor_threads_app_lock_failed_attempts",
            "zaxor_threads_app_lock_lockout_until",
            "zaxor_threads_recents_privacy_shield",
            "zaxor_threads_allow_screenshots",
            "zaxor_threads_per_app_proxy",
            "zaxor_threads_proxy_type",
            "zaxor_threads_proxy_host",
            "zaxor_threads_proxy_port",
            "zaxor_threads_proxy_user",
            "zaxor_threads_offline_post_vault_json",
            "zaxor_threads_proxy_pass")));

    static {
        for (BooleanSetting setting : ALLOWLIST) {
            if (SENSITIVE_KEYS.contains(setting.key)) {
                throw new ExceptionInInitializerError("Sensitive setting leaked into SettingsBackup.ALLOWLIST: " + setting.key);
            }
        }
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

    /** What a file says: a value for each switch it names, and how many other names it holds. */
    public static final class Snapshot {
        private static final String SWITCHES = "switches";
        private static final String UNKNOWN = "unknown";

        /** In {@link #ALLOWLIST} order, and only the switches the file named. */
        final Map<BooleanSetting, Boolean> values;
        /** Names the file holds that aren't settings this build knows. They're left out. */
        final int unknown;

        Snapshot(Map<BooleanSetting, Boolean> values, int unknown) {
            this.values = Collections.unmodifiableMap(values);
            this.unknown = unknown;
        }

        /**
         * The switches whose saved value this file changes. Saved, not what a paused Threads is
         * answered: a file holds what the person chose.
         */
        Map<Setting<?>, Object> changes() {
            Map<Setting<?>, Object> changes = new LinkedHashMap<>();
            for (Map.Entry<BooleanSetting, Boolean> entry : values.entrySet()) {
                if (!entry.getValue().equals(entry.getKey().savedValue())) {
                    changes.put(entry.getKey(), entry.getValue());
                }
            }
            return changes;
        }

        /** How many switches this file changes, the number the preview and the toast give. */
        int switchChanges() {
            return changes().size();
        }

        /** For the settings page's saved state, so a preview outlives the page being rebuilt. */
        Bundle toBundle() {
            Bundle switches = new Bundle();
            for (Map.Entry<BooleanSetting, Boolean> entry : values.entrySet()) {
                switches.putBoolean(entry.getKey().key, entry.getValue());
            }
            Bundle state = new Bundle();
            state.putBundle(SWITCHES, switches);
            state.putInt(UNKNOWN, unknown);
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
            return new Snapshot(values, unknown);
        }
    }

    /**
     * The file for the switches as they're saved now. Saved rather than what a paused Threads is
     * answered, so exporting while paused keeps what the person chose.
     */
    public static String create() throws JSONException {
        JSONObject switches = new JSONObject();
        for (BooleanSetting setting : ALLOWLIST) {
            switches.put(setting.key, setting.savedValue().booleanValue());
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

        int unknown = 0;
        for (Iterator<String> names = root.keys(); names.hasNext(); ) {
            String name = names.next();
            if (!FORMAT_NAME.equals(name) && !SCHEMA_NAME.equals(name) && !SETTINGS_NAME.equals(name)) {
                unknown++;
            }
        }
        Map<String, BooleanSetting> known = new HashMap<>();
        for (BooleanSetting setting : ALLOWLIST) known.put(setting.key, setting);
        Map<BooleanSetting, Boolean> found = new HashMap<>();
        JSONObject values = (JSONObject) settings;
        for (Iterator<String> names = values.keys(); names.hasNext(); ) {
            String name = names.next();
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
