package app.template.extension.zalo.labels;

import android.content.Context;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.settings.NezumiPrefs;
import app.template.extension.zalo.shared.ZaloEnv;

/**
 * Read-only access to the custom folders of the retired Conversation folders patch, so they can be
 * turned into Zalo labels (see {@link LabelMigration}). The old preferences are never modified or
 * deleted here; only the separate migration state is written.
 *
 * <p>Old format (one account, key {@code conversation_folders_data:<account>}): an {@code order=} line
 * with the tab ids, a {@code hidden=} line, then one line per folder: {@code f<n> TAB name TAB uid,uid,...}.
 */
public final class LegacyFolders {
    private LegacyFolders() { }

    /** Value of the state key once the folders were turned into labels. */
    static final String MIGRATED = "migrated";
    /** Value of the state key once the user said they do not want that. */
    static final String DECLINED = "declined";

    private static String account() {
        String account = ZaloEnv.currentAccount(Patch.CONVERSATION_LABELS);
        return account == null ? "" : account;
    }

    /** The account's custom folders, in their old tab order; empty when there are none. */
    public static List<LegacyFolder> load(Context context) {
        if (context == null) return new ArrayList<>();
        return parse(NezumiPrefs.of(context).getString(NezumiPrefs.CONVERSATION_FOLDERS_DATA + account(), null));
    }

    /**
     * True while the account has custom folders that were not turned into labels: the settings row
     * "Move old folders" shows, even after the user declined the prompt.
     */
    public static boolean hasPending(Context context) {
        if (context == null) return false;
        if (MIGRATED.equals(state(context))) return false;
        return !MigrationRunner.remaining(load(context), doneKeys(context)).isEmpty();
    }

    /** True when the prompt should be shown on its own: pending, not declined, and some folder to do has members. */
    public static boolean shouldPrompt(Context context) {
        if (context == null || state(context) != null) return false;
        for (LegacyFolder folder : MigrationRunner.remaining(load(context), doneKeys(context))) {
            if (!folder.uids.isEmpty()) return true;
        }
        return false;
    }

    private static String state(Context context) {
        return NezumiPrefs.of(context).getString(NezumiPrefs.LEGACY_FOLDERS_STATE + account(), null);
    }

    /** Keys ({@link MigrationRunner#key}) of the folders already turned into labels. */
    static Set<String> doneKeys(Context context) {
        if (context == null) return new LinkedHashSet<>();
        return parseKeys(NezumiPrefs.of(context).getString(NezumiPrefs.LEGACY_FOLDERS_DONE + account(), null));
    }

    static void saveDoneKeys(Context context, Set<String> keys) {
        if (context == null) return;
        NezumiPrefs.of(context).edit().putString(NezumiPrefs.LEGACY_FOLDERS_DONE + account(), formatKeys(keys)).apply();
    }

    static Set<String> parseKeys(String raw) {
        Set<String> keys = new LinkedHashSet<>();
        if (raw == null) return keys;
        for (String key : raw.split("\n")) if (!key.isEmpty()) keys.add(key);
        return keys;
    }

    static String formatKeys(Set<String> keys) {
        StringBuilder out = new StringBuilder();
        for (String key : keys) {
            if (key.isEmpty()) continue;
            if (out.length() > 0) out.append('\n');
            out.append(key);
        }
        return out.toString();
    }

    public static void markMigrated(Context context) {
        setState(context, MIGRATED);
    }

    public static void markDeclined(Context context) {
        setState(context, DECLINED);
    }

    private static void setState(Context context, String state) {
        if (context == null) return;
        NezumiPrefs.of(context).edit().putString(NezumiPrefs.LEGACY_FOLDERS_STATE + account(), state).apply();
    }

    /** Parses the old data; android-free for the unit test. Built-in tabs and damaged lines are skipped. */
    static List<LegacyFolder> parse(String raw) {
        List<LegacyFolder> result = new ArrayList<>();
        if (raw == null) return result;
        Map<String, LegacyFolder> byId = new LinkedHashMap<>();
        List<String> order = new ArrayList<>();
        for (String line : raw.split("\n")) {
            if (line.startsWith("order=")) {
                for (String id : line.substring(6).split(",")) if (!id.trim().isEmpty()) order.add(id.trim());
            } else if (!line.startsWith("hidden=")) {
                String[] parts = line.split("\t", -1);
                if (parts.length < 2 || !isFolderId(parts[0])) continue;
                String name = clean(parts[1]);
                if (name.isEmpty()) continue;
                List<String> uids = new ArrayList<>();
                if (parts.length > 2) {
                    for (String uid : parts[2].split(",")) {
                        String trimmed = uid.trim();
                        if (!trimmed.isEmpty() && !uids.contains(trimmed)) uids.add(trimmed);
                    }
                }
                byId.put(parts[0], new LegacyFolder(name, uids));
            }
        }
        for (String id : order) {
            LegacyFolder folder = byId.remove(id);
            if (folder != null) result.add(folder);
        }
        result.addAll(byId.values());
        return result;
    }

    private static boolean isFolderId(String id) {
        if (id == null || id.length() < 2 || id.charAt(0) != 'f') return false;
        for (int index = 1; index < id.length(); index++) {
            if (!Character.isDigit(id.charAt(index))) return false;
        }
        return true;
    }

    private static String clean(String name) {
        StringBuilder out = new StringBuilder();
        for (int index = 0; index < name.length(); index++) {
            char c = name.charAt(index);
            if (!Character.isISOControl(c)) out.append(c);
        }
        return out.toString().trim();
    }
}
