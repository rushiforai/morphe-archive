package app.template.extension.zalo.labels;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.Arrays;
import java.util.List;

public class LegacyFoldersTest {
    @Test
    public void readsCustomFoldersInTabOrderAndSkipsEverythingElse() {
        String raw = "order=all,f2,groups,f1\nhidden=unread\n"
            + "f1\tCông việc\t123,group_9\n"
            + "f2\tGia đình\t123\n"
            + "bad line\n"
            + "f3\t\t5\n"
            + "x4\tNope\t5\n";
        List<LegacyFolder> folders = LegacyFolders.parse(raw);
        assertEquals(2, folders.size());
        assertEquals("Gia đình", folders.get(0).name);
        assertEquals(Arrays.asList("123"), folders.get(0).uids);
        assertEquals("Công việc", folders.get(1).name);
        assertEquals(Arrays.asList("123", "group_9"), folders.get(1).uids);
    }

    @Test
    public void foldersMissingFromTheOrderComeLast() {
        List<LegacyFolder> folders = LegacyFolders.parse("order=f2\nf1\tA\t1\nf2\tB\t\n");
        assertEquals("B", folders.get(0).name);
        assertTrue(folders.get(0).uids.isEmpty());
        assertEquals("A", folders.get(1).name);
    }

    @Test
    public void nothingStoredGivesNoFolders() {
        assertTrue(LegacyFolders.parse(null).isEmpty());
        assertTrue(LegacyFolders.parse("order=all,other\nhidden=\n").isEmpty());
    }
}
