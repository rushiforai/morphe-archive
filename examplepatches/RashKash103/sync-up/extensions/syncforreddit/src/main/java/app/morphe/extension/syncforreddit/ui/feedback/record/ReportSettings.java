package app.morphe.extension.syncforreddit.ui.feedback.record;

import java.util.Arrays;
import java.util.Collection;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.regex.Pattern;

/**
 * The settings, as they may go into a report: what is configured, and nothing that is not.
 *
 * <p>A backup is written to be restored, so it carries everything that can be. A report is read
 * by strangers, so it carries only what reproduces a bug: the switches, the view types, the sizes.
 * What is left of the rest is said rather than shown:
 *
 * <ul>
 *   <li><b>Secrets are left out.</b> Anything registered as private, and anything named like a
 *       key, a token, a password, a salt, or a certificate, unless it is a plain switch.
 *   <li><b>Lists about people and reading are counted.</b> Tags, paints, filters, friends,
 *       subreddits opened, drafts: a filter being in use is often the cause of a bug, and the
 *       count says so without saying who or what is filtered.
 *   <li><b>Places are said to be set.</b> A file path, a folder, an address, and the country.
 *   <li><b>Long text is said to be set.</b> It is somebody's words, not a setting.
 * </ul>
 *
 * <p>Plain Java on purpose, so the offline tests run it exactly as the app does.
 */
public final class ReportSettings {
    /** Asked of the registry of this bundle's secrets, which is Android's to answer. */
    public interface Private {
        boolean is(String key);
    }

    /** Lists about other people, or about what the reader reads, which are counted. */
    private static final Set<String> COUNTED = new HashSet<>(Arrays.asList(
            "user_tags", "user_tags_ultra", "user_paint_ultra", "user_paints",
            "filter_user", "filter_subreddit", "filter_keyword", "filter_domain", "filter_flair",
            "friends", "user_favourites", "visited", "editor_drafts", "top_subreddits",
            "per_sub_sorts", "per_sub_views", "per_sub_views_", "watched_subreddits",
            "user_moderated"));

    /** Anything beginning with one of these is counted the same way. */
    private static final String[] COUNTED_PREFIXES = {"per_sub_", "filter_", "user_tags"};

    /** Places, and where the reader is. */
    private static final Set<String> SAID_TO_BE_SET = new HashSet<>(Arrays.asList(
            "header_image", "backup_dir", "directory_backup", "country", "lat", "lon", "acc",
            "username", "account", "sync_up_translate_deepl_instructions"));

    /** The feeds a reader can open on without saying anything about themselves. */
    private static final Set<String> ORDINARY_FEEDS = new HashSet<>(Arrays.asList(
            "", "frontpage", "all", "popular"));

    /** Named like something that must not be shared. */
    private static final Pattern LOOKS_SECRET = Pattern.compile(
            "(?i)(key|token|secret|password|passphrase|salt|cert|certificate|auth|cookie"
                    + "|_pin|credential|signature)$|^(piracy-salt|salty-salt)$");

    /** Sync names its theme colours `primary_color_key` and the like, and they are settings. */
    private static final Pattern COLOUR = Pattern.compile("#[0-9A-Fa-f]{3,8}");

    /** A value that is a place rather than a setting. */
    private static final Pattern LOOKS_LIKE_A_PLACE = Pattern.compile(
            "(?i)^\\s*([a-z][a-z0-9+.-]*://|/|content:|file:)");

    /** Longer than any setting's own value, so it is somebody's words. */
    private static final int LONGEST_SETTING = 120;

    private ReportSettings() {}

    /** @return The settings as a report may carry them, sorted by name. */
    public static Map<String, Object> clean(Map<String, ?> settings, Private isPrivate) {
        Map<String, Object> kept = new TreeMap<>();
        if (settings == null) {
            return kept;
        }
        for (Map.Entry<String, ?> each : settings.entrySet()) {
            String key = each.getKey();
            Object value = each.getValue();
            if (key == null || value == null) {
                continue;
            }
            if (isPrivate != null && isPrivate.is(key)) {
                continue;
            }
            // A switch says only whether something is wanted, which is what a report is for.
            if (LOOKS_SECRET.matcher(key).find() && !(value instanceof Boolean)
                    && !COLOUR.matcher(String.valueOf(value)).matches()) {
                continue;
            }
            if (isCounted(key)) {
                kept.put(key, count(value));
                continue;
            }
            if (SAID_TO_BE_SET.contains(key)) {
                kept.put(key, isEmpty(value) ? "not set" : "set");
                continue;
            }
            if (key.equals("default_sub")) {
                String feed = String.valueOf(value).trim().toLowerCase(Locale.ROOT);
                kept.put(key, ORDINARY_FEEDS.contains(feed) ? value : "a subreddit");
                continue;
            }
            if (value instanceof String) {
                String text = (String) value;
                if (LOOKS_LIKE_A_PLACE.matcher(text).find()) {
                    kept.put(key, "set");
                    continue;
                }
                if (text.length() > LONGEST_SETTING) {
                    kept.put(key, "set, " + text.length() + " characters");
                    continue;
                }
            }
            if (value instanceof Collection) {
                // A set of strings that is not one of the lists above: its size says enough.
                kept.put(key, count(value));
                continue;
            }
            kept.put(key, value);
        }
        return kept;
    }

    private static boolean isCounted(String key) {
        if (COUNTED.contains(key)) {
            return true;
        }
        for (String prefix : COUNTED_PREFIXES) {
            if (key.startsWith(prefix) && !key.startsWith("filters_content")
                    && !key.startsWith("filter_content")) {
                return true;
            }
        }
        return false;
    }

    private static String count(Object value) {
        int entries;
        if (value instanceof Collection) {
            entries = ((Collection<?>) value).size();
        } else if (value instanceof Boolean || value instanceof Number) {
            // A switch or a number among the counted names says nothing about anybody.
            return String.valueOf(value);
        } else {
            String text = String.valueOf(value).trim();
            if (text.isEmpty()) {
                entries = 0;
            } else {
                String[] parts = text.split("[,\\n]");
                entries = 0;
                for (String part : parts) {
                    if (!part.trim().isEmpty()) {
                        entries++;
                    }
                }
            }
        }
        return entries == 1 ? "1 entry" : entries + " entries";
    }

    private static boolean isEmpty(Object value) {
        if (value instanceof Collection) {
            return ((Collection<?>) value).isEmpty();
        }
        return String.valueOf(value).trim().isEmpty();
    }
}
