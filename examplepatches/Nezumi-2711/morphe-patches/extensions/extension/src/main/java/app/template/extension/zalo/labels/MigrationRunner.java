package app.template.extension.zalo.labels;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Turns the retired folders into Zalo labels: plans which folders get a label (reusing a label of the
 * same name, creating the rest while the account is under its limit), then sets the labels one
 * request at a time. Android-free; Zalo is reached through {@link MigrationBackend}.
 *
 * <p>Re-running is safe and only redoes what is left: folders in {@code doneKeys} are skipped, labels
 * made earlier are found again by name, and a conversation only gets the labels it lacks.
 */
final class MigrationRunner {
    private MigrationRunner() { }

    /** Longest label name Zalo takes. */
    static final int MAX_NAME = 30;
    static final int DEFAULT_LIMIT = 15;

    interface Progress {
        void update(int done, int total);
    }

    /** Label name for the folder at {@code index}: trimmed, cut to {@link #MAX_NAME}, "Thư mục n" when empty. */
    static String tagName(String name, int index) {
        String trimmed = name == null ? "" : name.trim();
        if (trimmed.isEmpty()) return "Thư mục " + (index + 1);
        if (trimmed.length() > MAX_NAME) {
            int end = MAX_NAME;
            if (Character.isHighSurrogate(trimmed.charAt(end - 1))) end--;
            trimmed = trimmed.substring(0, end).trim();
        }
        return trimmed;
    }

    /** What two names must share to be the same label: trimmed, case-insensitive. */
    static String key(String name) {
        return name == null ? "" : name.trim().toLowerCase(Locale.ROOT);
    }

    /** Folders still to do, in order: not done yet. */
    static List<LegacyFolder> remaining(List<LegacyFolder> folders, Set<String> doneKeys) {
        List<LegacyFolder> result = new ArrayList<>();
        for (int index = 0; index < folders.size(); index++) {
            if (!doneKeys.contains(key(tagName(folders.get(index).name, index)))) result.add(folders.get(index));
        }
        return result;
    }

    private static final class Entry {
        final String name;
        final String key;
        final String color;
        final List<String> uids;
        int tagId = -1;
        boolean needsCreate;
        boolean skipped;
        boolean failed;

        Entry(String name, String color, List<String> uids) {
            this.name = name;
            this.key = key(name);
            this.color = color;
            this.uids = uids;
        }
    }

    static MigrationResult run(List<LegacyFolder> folders, Set<String> doneKeys, MigrationBackend backend, Progress progress) {
        MigrationResult result = new MigrationResult();
        result.doneKeys.addAll(doneKeys);
        List<String> palette = backend.palette();
        int limit = backend.tagLimit() > 0 ? backend.tagLimit() : DEFAULT_LIMIT;
        result.tagLimit = limit;

        // 1. Plan: one entry per distinct label name; folders sharing a name share the label.
        List<LabelTag> existing = backend.tags();
        Map<String, Integer> existingByKey = new HashMap<>();
        for (LabelTag tag : existing) {
            String key = key(tag.name);
            if (!existingByKey.containsKey(key)) existingByKey.put(key, tag.id);
        }
        int capacity = limit - existing.size();
        Map<String, Entry> entries = new LinkedHashMap<>();
        for (int index = 0; index < folders.size(); index++) {
            LegacyFolder folder = folders.get(index);
            String name = tagName(folder.name, index);
            String key = key(name);
            if (result.doneKeys.contains(key)) continue;
            Entry entry = entries.get(key);
            if (entry == null) {
                String color = palette.get(index % palette.size());
                entry = new Entry(name, color, new ArrayList<>());
                Integer id = existingByKey.get(key);
                if (id != null) {
                    entry.tagId = id;
                } else if (capacity > 0) {
                    entry.needsCreate = true;
                    capacity--;
                } else {
                    entry.skipped = true;
                    result.skippedFolders.add(name);
                }
                entries.put(key, entry);
            }
            for (String uid : folder.uids) if (!entry.uids.contains(uid)) entry.uids.add(uid);
        }

        // 2. Conversations to touch: every member of a folder that gets a label.
        Map<String, List<Entry>> conversations = new LinkedHashMap<>();
        int total = 0;
        for (Entry entry : entries.values()) {
            if (entry.skipped) continue;
            if (entry.needsCreate) total++;
            for (String uid : entry.uids) {
                List<Entry> owners = conversations.get(uid);
                if (owners == null) {
                    owners = new ArrayList<>();
                    conversations.put(uid, owners);
                    total++;
                }
                owners.add(entry);
            }
        }
        int step = 0;
        progress.update(step, total);

        // 3. Create the missing labels.
        for (Entry entry : entries.values()) {
            if (!entry.needsCreate) continue;
            entry.tagId = backend.createTag(entry.name, entry.color);
            if (entry.tagId < 0) entry.failed = true;
            progress.update(++step, total);
        }

        // 4. One request per conversation with every label it should carry.
        Set<String> failedConversations = new LinkedHashSet<>();
        Map<String, List<Integer>> targets = new HashMap<>();
        for (Map.Entry<String, List<Entry>> conversation : conversations.entrySet()) {
            String convId = conversation.getKey();
            List<Integer> wanted = new ArrayList<>();
            for (Entry owner : conversation.getValue()) {
                if (owner.tagId >= 0 && !wanted.contains(owner.tagId)) wanted.add(owner.tagId);
            }
            targets.put(convId, wanted);
            if (!wanted.isEmpty()) {
                Set<Integer> current = backend.tagsOf(convId);
                List<Integer> add = new ArrayList<>();
                for (Integer id : wanted) if (!current.contains(id)) add.add(id);
                if (!add.isEmpty() && !backend.addTags(convId, add)) {
                    failedConversations.add(convId);
                    for (Entry owner : conversation.getValue()) owner.failed = true;
                }
            }
            progress.update(++step, total);
        }
        backend.settle();

        // 5. What Zalo kept: it may hold fewer labels per conversation than we sent.
        Set<String> okConversations = new LinkedHashSet<>();
        for (Entry entry : entries.values()) {
            if (entry.skipped || entry.failed) continue;
            result.doneKeys.add(entry.key);
            result.foldersDone++;
            okConversations.addAll(entry.uids);
        }
        for (Map.Entry<String, List<Integer>> conversation : targets.entrySet()) {
            String convId = conversation.getKey();
            List<Integer> wanted = conversation.getValue();
            if (failedConversations.contains(convId) || wanted.size() < 2) continue;
            if (!backend.tagsOf(convId).containsAll(wanted)) result.limitedConversations++;
        }
        for (String convId : okConversations) if (!failedConversations.contains(convId)) result.conversationsDone++;
        result.failedConversations = failedConversations.size();
        for (Entry entry : entries.values()) if (entry.failed) result.failedFolders.add(entry.name);

        result.complete = true;
        for (int index = 0; index < folders.size(); index++) {
            if (!result.doneKeys.contains(key(tagName(folders.get(index).name, index)))) result.complete = false;
        }
        return result;
    }
}
