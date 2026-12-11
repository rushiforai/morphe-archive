package app.template.extension.zalo.folders;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.Arrays;

public class FolderStoreTest {
    @Test
    public void defaultsAreTheBuiltInTabsWithAllFirst() {
        FolderStore store = FolderStore.parse(null);
        assertEquals(FolderStore.BUILT_IN, store.order());
        assertEquals(FolderStore.BUILT_IN, store.visibleTabs());
    }

    @Test
    public void dropsTheRetiredFocusedTabFromOlderData() {
        FolderStore old = FolderStore.parse("v=2\norder=all,focused,groups\nhidden=focused\n");
        assertFalse(old.order().contains("focused"));
        assertEquals(FolderStore.GROUPS, old.order().get(1));
        assertFalse(old.serialize().contains("focused"));
    }

    @Test
    public void roundTripsFoldersMembersOrderAndHidden() {
        FolderStore store = FolderStore.parse("");
        String work = store.create("  Công việc ");
        String family = store.create("Gia đình");
        store.setMember(work, "123", true);
        store.setMember(work, "group_9", true);
        store.setMember(family, "123", true);
        store.setHidden(FolderStore.UNREAD, true);
        store.setOrder(Arrays.asList(family, FolderStore.GROUPS, work));

        FolderStore copy = FolderStore.parse(store.serialize());
        assertEquals("Công việc", copy.name(work));
        assertTrue(copy.contains(work, "group_9"));
        assertTrue(copy.contains(family, "123"));
        assertTrue(copy.isHidden(FolderStore.UNREAD));
        assertEquals(Arrays.asList(FolderStore.ALL, family, FolderStore.GROUPS, work,
            FolderStore.OTHER, FolderStore.UNREAD, FolderStore.PERSONAL), copy.order());
        assertFalse(copy.visibleTabs().contains(FolderStore.UNREAD));
        assertEquals(Arrays.asList(family, work), copy.folders());
    }

    @Test
    public void allStaysFirstAndCannotBeHidden() {
        FolderStore store = FolderStore.parse("order=groups,all\nhidden=all\n");
        assertEquals(FolderStore.ALL, store.order().get(0));
        store.setHidden(FolderStore.ALL, true);
        assertFalse(store.isHidden(FolderStore.ALL));
    }

    @Test
    public void validatesNames() {
        FolderStore store = FolderStore.parse(null);
        String work = store.create("Work");
        assertEquals(FolderStore.NAME_EMPTY, store.validateName(" \n ", null));
        assertEquals(FolderStore.NAME_TAKEN, store.validateName(" work ", null));
        assertNull(store.validateName("WORK", work));
        assertNull(store.validateName("12345678901234567890", null));
        assertEquals(FolderStore.NAME_TOO_LONG, store.validateName("123456789012345678901", null));
        // 20 emoji are 40 chars but 20 code points.
        assertNull(store.validateName(new String(new char[20]).replace("\0", "😀"), null));
        for (int index = 1; index < FolderStore.MAX_FOLDERS; index++) store.create("f" + index);
        assertEquals(FolderStore.TOO_MANY, store.validateName("one more", null));
        assertNull(store.validateName("renamed", work));
    }

    @Test
    public void deleteRemovesTheFolderOnly() {
        FolderStore store = FolderStore.parse(null);
        String a = store.create("A");
        String b = store.create("B");
        store.setMember(a, "1", true);
        store.setMember(b, "1", true);
        store.delete(a);
        assertFalse(store.isFolder(a));
        assertFalse(store.order().contains(a));
        assertTrue(store.contains(b, "1"));
        // Ids are not reused while a later folder exists.
        assertEquals("f3", store.create("C"));
    }

    @Test
    public void ignoresDamagedLinesAndBadMembers() {
        FolderStore store = FolderStore.parse("order=x,,f1\nf1\tName\t1, ,2\nbad line\nf2\t\t3\nzz\tX\t4\n");
        assertTrue(store.isFolder("f1"));
        assertFalse(store.isFolder("f2"));
        assertFalse(store.isFolder("zz"));
        assertTrue(store.contains("f1", "2"));
        store.setMember("f1", "a,b", true);
        assertFalse(store.contains("f1", "a,b"));
        store.rename("f1", "Line\nbreak\tTab");
        assertEquals("LinebreakTab", store.name("f1"));
    }
}
