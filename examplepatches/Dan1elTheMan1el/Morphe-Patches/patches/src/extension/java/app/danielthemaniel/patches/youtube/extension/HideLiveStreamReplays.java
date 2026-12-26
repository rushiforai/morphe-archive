package app.danielthemaniel.patches.youtube.extension;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.nio.charset.StandardCharsets;

/**
 * Hides live stream replays (past streams, "Streamed 19h ago") from the Subscriptions feed.
 * <p>
 * Called from Morphe's element hook, which hands every parsed element to its hooks before the
 * feed draws it. Returning empty bytes hides the element, and Morphe then removes its item from
 * the list, so no blank card is left behind.
 * <p>
 * The switch is a plain preference in Morphe's settings (Feed > Hide live stream replays), stored
 * in Morphe's own SharedPreferences. Morphe classes are reached through reflection only, since this
 * extension is compiled against android.jar alone.
 */
@SuppressWarnings("unused")
public final class HideLiveStreamReplays {

    private static final String TAG = "HideStreamReplays";

    /** Key of the switch, declared in morphe_addon_prefs.xml by the patch. */
    static final String KEY = "danielthemaniel_hide_live_stream_replays";

    /** Morphe's settings file (Setting.preferences in the Morphe extension library). */
    private static final String MORPHE_PREFS = "morphe_prefs";

    /** Morphe's page tracking: the screen the feed elements belong to. */
    private static final String WATCHED_VIDEO_FILTER =
            "app.morphe.extension.youtube.patches.components.WatchedVideoFilter";
    private static final String SUBSCRIPTIONS_SCREEN = "SUBSCRIPTIONS";

    private static final byte[] EMPTY_ELEMENT = new byte[0];

    // Field numbers of the element root, from Morphe's watch_progress.proto.
    private static final int ELEMENT_TYPE = 1;
    private static final int COMPONENT_TYPE = 168777401;
    private static final int COMPONENT_MODEL = 5;
    /**
     * Models of a single video: video_lockup_with_attachment.e, lockup.e, compact_video.e and
     * grid_video_wrapper.e. Shelves are never matched, so a whole row is never hidden.
     */
    private static final int[] VIDEO_MODELS = {232954548, 413471385, 232971250, 234662488};

    /**
     * The publish label of a replay, such as "Streamed 19h ago". It is written by the server in the
     * account language, so only English is matched for now.
     */
    private static final byte[] LABEL_WORD = "Streamed".getBytes(StandardCharsets.UTF_8);
    private static final byte[] LABEL_AGO = "ago".getBytes(StandardCharsets.UTF_8);
    /** Bytes from "Streamed " to "ago": "11 months " is the longest. */
    private static final int MAX_AGO_DISTANCE = 24;

    /**
     * Logs what the hook sees, to find out why a replay is not hidden. Turn off for release.
     */
    private static final boolean DEBUG = false;
    private static final int DEBUG_MAX_VIDEO_LOGS = 25;
    private static volatile boolean debugFirstCallLogged;
    private static int debugVideoLogs;

    private static volatile boolean enabled;
    private static volatile boolean prefsLoaded;
    /** Kept strongly, as SharedPreferences only holds its listeners weakly. */
    private static SharedPreferences.OnSharedPreferenceChangeListener prefsListener;

    private static volatile Method currentScreenMethod;
    private static volatile boolean currentScreenMissing;

    private HideLiveStreamReplays() {
    }

    /**
     * Injection point, in Morphe's element hook.
     *
     * @return Empty bytes to hide a replay of the Subscriptions feed, otherwise the element.
     */
    public static byte[] onElementLoaded(byte[] bytes) {
        try {
            if (DEBUG && !debugFirstCallLogged) {
                debugFirstCallLogged = true;
                Log.i(TAG, "Element hook active, setting on: " + isEnabled());
            }

            if (bytes == null || bytes.length == 0 || !isEnabled()) {
                return bytes;
            }

            final boolean hasWord = indexOf(bytes, LABEL_WORD, 0, bytes.length) >= 0;
            if (DEBUG) {
                debugElement(bytes, hasWord);
            }
            if (!hasWord) {
                return bytes;
            }

            long model = findVideoModel(bytes);
            if (model < 0 || !hasReplayLabel(bytes, (int) (model >>> 32), (int) model)) {
                return bytes;
            }

            if (!isSubscriptionsFeed()) {
                return bytes;
            }

            Log.i(TAG, "Hiding live stream replay");
            return EMPTY_ELEMENT;
        } catch (Throwable ex) {
            Log.e(TAG, "onElementLoaded failure", ex);
            return bytes;
        }
    }

    /**
     * Logs the elements that mention "Streamed", and the first videos of the Subscriptions feed,
     * with each step of the check and the texts of the element.
     */
    private static void debugElement(byte[] bytes, boolean hasWord) {
        long model = findVideoModel(bytes);
        String screen = currentScreenName();
        if (!hasWord) {
            if (model < 0 || !SUBSCRIPTIONS_SCREEN.equals(screen)) return;
            synchronized (HideLiveStreamReplays.class) {
                if (debugVideoLogs >= DEBUG_MAX_VIDEO_LOGS) return;
                debugVideoLogs++;
            }
        }

        boolean label = model >= 0 && hasReplayLabel(bytes, (int) (model >>> 32), (int) model);
        String text = printableText(bytes);
        Log.i(TAG, "Element: streamed=" + hasWord + " videoModel=" + (model >= 0)
                + " label=" + label + " screen=" + screen + " size=" + bytes.length
                + " root=" + rootModelFields(bytes)
                + " text=" + (text.length() > 1500 ? text.substring(0, 1500) + "…" : text));
    }

    /** Field numbers of the root model, to see which kind of element it is. */
    private static String rootModelFields(byte[] bytes) {
        long range = findField(bytes, 0, bytes.length, ELEMENT_TYPE);
        if (range < 0) return "noType";
        range = findField(bytes, (int) (range >>> 32), (int) range, COMPONENT_TYPE);
        if (range < 0) return "noComponent";
        range = findField(bytes, (int) (range >>> 32), (int) range, COMPONENT_MODEL);
        if (range < 0) return "noModel";
        StringBuilder fields = new StringBuilder();
        int position = (int) (range >>> 32);
        final int end = (int) range;
        while (position < end && fields.length() < 120) {
            long tag = readVarint(bytes, position, end);
            if (tag < 0) break;
            position = (int) (tag >>> 40);
            final long key = tag & 0xFFFFFFFFFFL;
            fields.append(key >>> 3).append(',');
            final int wireType = (int) (key & 7);
            if (wireType == 0) {
                position = skipVarint(bytes, position, end);
                if (position < 0) break;
            } else if (wireType == 1) {
                position += 8;
            } else if (wireType == 5) {
                position += 4;
            } else if (wireType == 2) {
                long length = readVarint(bytes, position, end);
                if (length < 0) break;
                position = (int) (length >>> 40) + (int) (length & 0xFFFFFFFFFFL);
            } else {
                break;
            }
        }
        return fields.toString();
    }

    private static String currentScreenName() {
        Method method = currentScreenMethod;
        if (method == null) {
            method = findCurrentScreenMethod();
            if (method == null) return "noTracking";
            currentScreenMethod = method;
        }
        try {
            Object screen = method.invoke(null, (Object) null);
            return screen instanceof Enum ? ((Enum<?>) screen).name() : String.valueOf(screen);
        } catch (ReflectiveOperationException ex) {
            return "error:" + ex;
        }
    }

    /** The readable runs of the element, joined with '|'. */
    private static String printableText(byte[] bytes) {
        String decoded = new String(bytes, StandardCharsets.UTF_8);
        StringBuilder out = new StringBuilder();
        StringBuilder run = new StringBuilder();
        for (int i = 0; i < decoded.length(); i++) {
            char c = decoded.charAt(i);
            if (c >= 0x20 && c != 0x7F && c != '\uFFFD') {
                run.append(c);
            } else {
                if (run.length() >= 4) out.append(run).append('|');
                run.setLength(0);
            }
        }
        if (run.length() >= 4) out.append(run);
        return out.toString();
    }

    // -----------------------------------------------------------------------------------------
    // Setting
    // -----------------------------------------------------------------------------------------

    private static boolean isEnabled() {
        if (!prefsLoaded) {
            loadPrefs();
        }
        return enabled;
    }

    private static synchronized void loadPrefs() {
        if (prefsLoaded) {
            return;
        }
        Context context = findApplicationContext();
        if (context == null) {
            if (DEBUG) Log.i(TAG, "No application context yet");
            return; // Too early, try again with the next element.
        }

        SharedPreferences prefs = context.getSharedPreferences(MORPHE_PREFS, Context.MODE_PRIVATE);
        enabled = prefs.getBoolean(KEY, false);
        prefsListener = (sharedPreferences, key) -> {
            if (KEY.equals(key)) {
                enabled = sharedPreferences.getBoolean(KEY, false);
                if (DEBUG) Log.i(TAG, "Setting changed, on: " + enabled);
            }
        };
        prefs.registerOnSharedPreferenceChangeListener(prefsListener);
        prefsLoaded = true;
        if (DEBUG) Log.i(TAG, "Setting loaded, on: " + enabled + ", saved keys: " + prefs.getAll().size());
    }

    private static Context findApplicationContext() {
        try {
            return (Context) Class.forName("android.app.ActivityThread")
                    .getMethod("currentApplication").invoke(null);
        } catch (ReflectiveOperationException | RuntimeException ex) {
            return null;
        }
    }

    // -----------------------------------------------------------------------------------------
    // Page
    // -----------------------------------------------------------------------------------------

    /**
     * Uses Morphe's own page tracking, which "Hide watched videos" uses for the same purpose:
     * Subscriptions only, and not the related videos while the player is open, a channel opened
     * from Subscriptions, or the search results.
     */
    private static boolean isSubscriptionsFeed() {
        Method method = currentScreenMethod;
        if (method == null) {
            if (currentScreenMissing) {
                return false;
            }
            method = findCurrentScreenMethod();
            if (method == null) {
                currentScreenMissing = true;
                Log.w(TAG, "Morphe's page tracking was not found, nothing is hidden");
                return false;
            }
            currentScreenMethod = method;
        }

        try {
            Object screen = method.invoke(null, (Object) null);
            return screen instanceof Enum && SUBSCRIPTIONS_SCREEN.equals(((Enum<?>) screen).name());
        } catch (ReflectiveOperationException ex) {
            Log.e(TAG, "getCurrentScreen failure", ex);
            return false;
        }
    }

    private static Method findCurrentScreenMethod() {
        try {
            Class<?> filter = Class.forName(WATCHED_VIDEO_FILTER);
            for (Method method : filter.getMethods()) {
                if ("getCurrentScreen".equals(method.getName())
                        && Modifier.isStatic(method.getModifiers())
                        && method.getParameterTypes().length == 1
                        && !method.getParameterTypes()[0].isPrimitive()
                        && method.getReturnType().isEnum()) {
                    return method;
                }
            }
        } catch (ReflectiveOperationException | LinkageError ex) {
            Log.e(TAG, "findCurrentScreenMethod failure", ex);
        }
        return null;
    }

    // -----------------------------------------------------------------------------------------
    // Element bytes
    // -----------------------------------------------------------------------------------------

    /**
     * @return The bounds of the video model of the element root, packed as (start << 32 | end),
     *         or -1 if the element is not a single video.
     */
    private static long findVideoModel(byte[] bytes) {
        long range = findField(bytes, 0, bytes.length, ELEMENT_TYPE);
        if (range < 0) return -1;
        range = findField(bytes, (int) (range >>> 32), (int) range, COMPONENT_TYPE);
        if (range < 0) return -1;
        range = findField(bytes, (int) (range >>> 32), (int) range, COMPONENT_MODEL);
        if (range < 0) return -1;

        final int start = (int) (range >>> 32);
        final int end = (int) range;
        for (int field : VIDEO_MODELS) {
            long model = findField(bytes, start, end, field);
            if (model >= 0) {
                return model;
            }
        }
        return -1;
    }

    /**
     * A replay has a text that ends with its publish label: "Streamed", a space, a number, and
     * "ago" a few words later. On the feed it is the end of the metadata line
     * ("Ludwig  293K  Streamed 20h ago"), and of its accessibility label
     * ("Ludwig, 293 thousand views, Streamed 20 hours ago"). The texts are found by reading the
     * element as protobuf messages, so a title that only contains the words in the middle does
     * not match.
     */
    private static boolean hasReplayLabel(byte[] bytes, int start, int end) {
        return hasReplayLabel(bytes, start, end, 0);
    }

    private static boolean hasReplayLabel(byte[] bytes, int start, int end, int depth) {
        int position = start;
        while (position < end) {
            long tag = readVarint(bytes, position, end);
            if (tag < 0) return false;
            position = (int) (tag >>> 40);
            final int wireType = (int) (tag & 7);

            if (wireType == 0) {
                position = skipVarint(bytes, position, end);
                if (position < 0) return false;
            } else if (wireType == 1) {
                position += 8;
            } else if (wireType == 5) {
                position += 4;
            } else if (wireType == 2) {
                long length = readVarint(bytes, position, end);
                if (length < 0) return false;
                final int dataStart = (int) (length >>> 40);
                final long size = length & 0xFFFFFFFFFFL;
                if (size > end - dataStart) return false;
                final int dataEnd = dataStart + (int) size;

                if (endsWithReplayLabel(bytes, dataStart, dataEnd)
                        || (depth < MAX_MESSAGE_DEPTH && hasReplayLabel(bytes, dataStart, dataEnd, depth + 1))) {
                    return true;
                }
                position = dataEnd;
            } else {
                return false; // Not a message.
            }
        }
        return false;
    }

    private static final int MAX_MESSAGE_DEPTH = 16;

    /**
     * @return If the text ends with "Streamed <number> … ago", and "Streamed" starts the text or
     *         follows a space or punctuation.
     */
    private static boolean endsWithReplayLabel(byte[] bytes, int start, int end) {
        final int ago = end - LABEL_AGO.length;
        if (ago - start < LABEL_WORD.length + 3 || !regionMatches(bytes, ago, LABEL_AGO)) {
            return false;
        }
        // The space before "ago": ' ' or a multi-byte space such as U+00A0.
        if (bytes[ago - 1] != ' ' && (bytes[ago - 1] & 0x80) == 0) {
            return false;
        }

        final int searchFrom = Math.max(start, ago - MAX_AGO_DISTANCE - LABEL_WORD.length - 3);
        int word = indexOf(bytes, LABEL_WORD, searchFrom, ago);
        while (word >= 0) {
            final int number = skipSpace(bytes, word + LABEL_WORD.length, ago);
            final boolean wordStart = word == start || !isAsciiLetterOrDigit(bytes[word - 1]);
            if (wordStart && number >= 0 && number < ago && bytes[number] >= '0' && bytes[number] <= '9') {
                return true;
            }
            word = indexOf(bytes, LABEL_WORD, word + 1, ago);
        }
        return false;
    }

    /** @return The position after one space (' ', U+00A0, U+202F, U+2009), or -1. */
    private static int skipSpace(byte[] bytes, int position, int end) {
        if (position < end && bytes[position] == ' ') return position + 1;
        if (position + 1 < end && bytes[position] == (byte) 0xC2 && bytes[position + 1] == (byte) 0xA0) {
            return position + 2;
        }
        if (position + 2 < end && bytes[position] == (byte) 0xE2 && bytes[position + 1] == (byte) 0x80
                && (bytes[position + 2] == (byte) 0xAF || bytes[position + 2] == (byte) 0x89)) {
            return position + 3;
        }
        return -1;
    }

    private static boolean isAsciiLetterOrDigit(byte b) {
        return isAsciiLetter(b) || (b >= '0' && b <= '9');
    }

    private static boolean isAsciiLetter(byte b) {
        return (b >= 'a' && b <= 'z') || (b >= 'A' && b <= 'Z');
    }

    /**
     * @return The bounds of the first length-delimited field with this number in [start, end),
     *         packed as (start << 32 | end), or -1 if there is none or the bytes are not a message.
     */
    private static long findField(byte[] bytes, int start, int end, int fieldNumber) {
        int position = start;
        while (position < end) {
            long tag = readVarint(bytes, position, end);
            if (tag < 0) return -1;
            position = (int) (tag >>> 40);
            final long key = tag & 0xFFFFFFFFFFL;
            final int wireType = (int) (key & 7);
            final long number = key >>> 3;

            switch (wireType) {
                case 0: // Varint, up to 10 bytes for negative numbers.
                    position = skipVarint(bytes, position, end);
                    if (position < 0) return -1;
                    break;
                case 1: // 64-bit
                    position += 8;
                    break;
                case 2: { // Length-delimited
                    long length = readVarint(bytes, position, end);
                    if (length < 0) return -1;
                    final int dataStart = (int) (length >>> 40);
                    final long size = length & 0xFFFFFFFFFFL;
                    if (size > end - dataStart) return -1;
                    final int dataEnd = dataStart + (int) size;
                    if (number == fieldNumber) {
                        return ((long) dataStart << 32) | dataEnd;
                    }
                    position = dataEnd;
                    break;
                }
                case 5: // 32-bit
                    position += 4;
                    break;
                default: // Groups are not used by these messages.
                    return -1;
            }
        }
        return -1;
    }

    /**
     * @return The value in the low 40 bits and the position after it in the high bits,
     *         or -1 if the varint is malformed or too large.
     */
    private static long readVarint(byte[] bytes, int position, int end) {
        long value = 0;
        int shift = 0;
        while (position < end && shift < 40) {
            final byte b = bytes[position++];
            value |= (long) (b & 0x7F) << shift;
            if ((b & 0x80) == 0) {
                return ((long) position << 40) | (value & 0xFFFFFFFFFFL);
            }
            shift += 7;
        }
        return -1;
    }

    /**
     * @return The position after the varint, or -1 if it is malformed.
     */
    private static int skipVarint(byte[] bytes, int position, int end) {
        for (int i = 0; i < 10 && position < end; i++) {
            if ((bytes[position++] & 0x80) == 0) {
                return position;
            }
        }
        return -1;
    }

    private static int indexOf(byte[] bytes, byte[] pattern, int from, int end) {
        final int last = end - pattern.length;
        final byte first = pattern[0];
        for (int i = from; i <= last; i++) {
            if (bytes[i] == first && regionMatches(bytes, i, pattern)) {
                return i;
            }
        }
        return -1;
    }

    private static boolean regionMatches(byte[] bytes, int offset, byte[] pattern) {
        if (offset < 0 || offset + pattern.length > bytes.length) return false;
        for (int i = 0; i < pattern.length; i++) {
            if (bytes[offset + i] != pattern[i]) return false;
        }
        return true;
    }
}
