package app.template.extension.zalo.labels;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class MigrationRunnerTest {
    private static final class Fake implements MigrationBackend {
        final List<LabelTag> tags = new ArrayList<>();
        final Map<String, Set<Integer>> conversations = new HashMap<>();
        final List<String> requests = new ArrayList<>();
        final Set<String> failingConversations = new HashSet<>();
        final Set<String> failingNames = new HashSet<>();
        final List<String> created = new ArrayList<>();
        final List<String> colors = new ArrayList<>();
        int limit = 15;
        int nextId = 100;
        /** The server keeps only one label per conversation. */
        boolean oneLabelOnly;

        @Override public List<LabelTag> tags() { return new ArrayList<>(tags); }
        @Override public int tagLimit() { return limit; }
        @Override public List<String> palette() { return Arrays.asList("#111111", "#222222", "#333333"); }

        @Override public int createTag(String name, String color) {
            if (failingNames.contains(name)) return -1;
            int id = nextId++;
            tags.add(new LabelTag(id, name, color));
            created.add(name);
            colors.add(color);
            return id;
        }

        @Override public Set<Integer> tagsOf(String convId) {
            Set<Integer> ids = conversations.get(convId);
            return ids == null ? new HashSet<>() : new HashSet<>(ids);
        }

        @Override public boolean addTags(String convId, List<Integer> tagIds) {
            requests.add(convId + "+" + tagIds);
            if (failingConversations.contains(convId)) return false;
            Set<Integer> ids = conversations.computeIfAbsent(convId, key -> new LinkedHashSet<>());
            if (oneLabelOnly) {
                ids.clear();
                ids.add(tagIds.get(0));
            } else {
                ids.addAll(tagIds);
            }
            return true;
        }

        @Override public void settle() { }
    }

    private static LegacyFolder folder(String name, String... uids) {
        return new LegacyFolder(name, Arrays.asList(uids));
    }

    private static MigrationResult run(Fake fake, Set<String> done, LegacyFolder... folders) {
        return MigrationRunner.run(Arrays.asList(folders), done, fake, (step, total) -> { });
    }

    @Test
    public void nameIsTrimmedCutAndNeverEmpty() {
        assertEquals("Work", MigrationRunner.tagName("  Work ", 0));
        assertEquals("Thư mục 3", MigrationRunner.tagName("   ", 2));
        String cut = MigrationRunner.tagName("a".repeat(45), 0);
        assertEquals(30, cut.length());
    }

    @Test
    public void createsLabelsWithPaletteColoursInFolderOrder() {
        Fake fake = new Fake();
        MigrationResult result = run(fake, new HashSet<>(), folder("A", "1"), folder("B", "2"), folder("C", "3"), folder("D", "4"));
        assertEquals(Arrays.asList("A", "B", "C", "D"), fake.created);
        assertEquals(Arrays.asList("#111111", "#222222", "#333333", "#111111"), fake.colors);
        assertEquals(4, result.foldersDone);
        assertEquals(4, result.conversationsDone);
        assertTrue(result.complete);
    }

    @Test
    public void reusesAnExistingLabelWithTheSameNameIgnoringCase() {
        Fake fake = new Fake();
        fake.tags.add(new LabelTag(7, " công VIỆC ", "#abcdef"));
        MigrationResult result = run(fake, new HashSet<>(), folder("Công việc", "1"));
        assertTrue(fake.created.isEmpty());
        assertEquals(Collections.singletonList("1+[7]"), fake.requests);
        assertEquals(1, result.foldersDone);
    }

    @Test
    public void foldersBeyondTheLimitAreSkippedAndNamed() {
        Fake fake = new Fake();
        fake.limit = 3;
        fake.tags.add(new LabelTag(1, "Old", "#000000"));
        MigrationResult result = run(fake, new HashSet<>(), folder("A", "1"), folder("B", "2"), folder("C", "3"));
        assertEquals(Arrays.asList("A", "B"), fake.created);
        assertEquals(Collections.singletonList("C"), result.skippedFolders);
        assertEquals(2, result.foldersDone);
        assertFalse(result.complete);
        assertTrue(result.summary().contains("C"));
        assertTrue(result.summary().contains("Đã chuyển 2 thư mục, 2 hội thoại."));
    }

    @Test
    public void aConversationInSeveralFoldersGetsOneRequestWithEveryLabel() {
        Fake fake = new Fake();
        MigrationResult result = run(fake, new HashSet<>(), folder("A", "1", "group_9"), folder("B", "1"));
        assertEquals(Arrays.asList("1+[100, 101]", "group_9+[100]"), fake.requests);
        assertEquals(0, result.limitedConversations);
        assertEquals(2, result.conversationsDone);
    }

    @Test
    public void onlyMissingLabelsAreAdded() {
        Fake fake = new Fake();
        fake.tags.add(new LabelTag(5, "A", "#000000"));
        fake.conversations.put("1", new HashSet<>(Collections.singletonList(5)));
        MigrationResult result = run(fake, new HashSet<>(), folder("A", "1", "2"));
        assertEquals(Collections.singletonList("2+[5]"), fake.requests);
        assertEquals(2, result.conversationsDone);
    }

    @Test
    public void countsConversationsTheServerKeptFewerLabelsFor() {
        Fake fake = new Fake();
        fake.oneLabelOnly = true;
        MigrationResult result = run(fake, new HashSet<>(), folder("A", "1", "2"), folder("B", "1"));
        assertEquals(1, result.limitedConversations);
        assertTrue(result.summary().contains("1 thẻ"));
    }

    @Test
    public void failuresKeepFoldersPendingAndARetryOnlyRedoesThem() {
        Fake fake = new Fake();
        fake.failingConversations.add("2");
        MigrationResult first = run(fake, new HashSet<>(), folder("A", "1"), folder("B", "2", "3"));
        assertEquals(1, first.foldersDone);
        assertEquals(Collections.singletonList("B"), first.failedFolders);
        assertEquals(1, first.failedConversations);
        assertFalse(first.complete);
        assertEquals(new LinkedHashSet<>(Collections.singletonList("a")), first.doneKeys);

        fake.failingConversations.clear();
        fake.requests.clear();
        fake.created.clear();
        MigrationResult second = run(fake, first.doneKeys, folder("A", "1"), folder("B", "2", "3"));
        assertTrue(fake.created.isEmpty());
        assertEquals(Collections.singletonList("2+[101]"), fake.requests);
        assertEquals(1, second.foldersDone);
        assertTrue(second.complete);
    }

    @Test
    public void aLabelThatCannotBeCreatedFailsItsFolderOnly() {
        Fake fake = new Fake();
        fake.failingNames.add("A");
        MigrationResult result = run(fake, new HashSet<>(), folder("A", "1"), folder("B", "2"));
        assertEquals(Collections.singletonList("A"), result.failedFolders);
        assertEquals(1, result.foldersDone);
        assertEquals(Collections.singletonList("2+[100]"), fake.requests);
        assertFalse(result.complete);
    }

    @Test
    public void foldersSharingANameShareOneLabel() {
        Fake fake = new Fake();
        MigrationResult result = run(fake, new HashSet<>(), folder("Work", "1"), folder("work ", "2"));
        assertEquals(1, fake.created.size());
        assertEquals(2, result.conversationsDone);
    }

    @Test
    public void remainingSkipsDoneFolders() {
        List<LegacyFolder> folders = Arrays.asList(folder("A", "1"), folder("B", "2"));
        List<LegacyFolder> left = MigrationRunner.remaining(folders, new HashSet<>(Collections.singletonList("a")));
        assertEquals(1, left.size());
        assertEquals("B", left.get(0).name);
    }

    @Test
    public void doneKeysRoundTrip() {
        Set<String> keys = new LinkedHashSet<>(Arrays.asList("a", "công việc"));
        assertEquals(keys, LegacyFolders.parseKeys(LegacyFolders.formatKeys(keys)));
        assertTrue(LegacyFolders.parseKeys(null).isEmpty());
    }
}
