package app.morphe.extension.instagram.patches.instants;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.util.ArrayList;
import java.util.List;

import app.morphe.extension.instagram.db.PikoInstantsDb.SavedInstant;
import app.morphe.extension.instagram.patches.instants.InstantsVaultActivity.VaultRow;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = {35}, manifest = Config.NONE)
public class InstantsVaultActivityTest {

    private static SavedInstant instant(String id, String userId, String username, boolean video) {
        return new SavedInstant(
                id,
                username,
                "https://example.com/" + id + ".jpg",
                video ? "https://example.com/" + id + ".mp4" : null,
                video ? "1" : "0",
                "1700000000000",
                userId,
                "0",
                "1700000000000",
                null
        );
    }

    @Test
    public void buildRowsGroupsBySenderAndPacksThreePerRow() {
        List<SavedInstant> items = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
            items.add(instant("a" + i, "u1", "alice", i % 2 == 0));
        }
        items.add(instant("b0", "", "bob", false));
        items.add(instant("c0", "u3", "", false));

        List<VaultRow> rows = VaultRow.buildRows(items, "Someone");
        // alice: 1 header + 2 tile rows (3 + 1), bob: 1 header + 1 row (1), unknown: 1 header + 1 row (1)
        assertEquals(7, rows.size());

        assertEquals(VaultRow.TYPE_HEADER, rows.get(0).type);
        assertEquals("alice", rows.get(0).header);

        assertEquals(VaultRow.TYPE_TILES, rows.get(1).type);
        assertEquals(3, rows.get(1).count);
        assertEquals("a0", rows.get(1).cells[0].mediaId);
        assertEquals("a2", rows.get(1).cells[2].mediaId);

        assertEquals(VaultRow.TYPE_TILES, rows.get(2).type);
        assertEquals(1, rows.get(2).count);
        assertEquals("a3", rows.get(2).cells[0].mediaId);
        assertNull(rows.get(2).cells[1]);

        assertEquals(VaultRow.TYPE_HEADER, rows.get(3).type);
        assertEquals("bob", rows.get(3).header);
        assertEquals(1, rows.get(4).count);

        assertEquals(VaultRow.TYPE_HEADER, rows.get(5).type);
        assertEquals("Someone", rows.get(5).header);
        assertEquals(1, rows.get(6).count);
    }

    @Test
    public void filterItemsHandlesLargeVaultAndCaseInsensitivity() {
        List<SavedInstant> items = new ArrayList<>();
        for (int i = 0; i < 1000; i++) {
            String user = i % 10 == 0 ? "Domiz1" : "user_" + (i % 10);
            items.add(instant("id_" + i, "u_" + (i % 10), user, i % 3 == 0));
        }

        List<SavedInstant> filtered = InstantsVaultActivity.filterItems(items, "dom");
        assertEquals(100, filtered.size());
        assertEquals(1000, InstantsVaultActivity.filterItems(items, "").size());
        assertTrue(InstantsVaultActivity.filterItems(items, "nonexistent").isEmpty());
    }

    @Test
    public void findAnchorPositionFollowsItemAcrossRegroupingAndFallsBack() {
        List<SavedInstant> items = new ArrayList<>();
        // First sender has 6 items -> header(0), row(1: a0,a1,a2), row(2: a3,a4,a5)
        for (int i = 0; i < 6; i++) {
            items.add(instant("a" + i, "u1", "alice", false));
        }
        List<VaultRow> afterRemoval = VaultRow.buildRows(items.subList(1, 6), "Someone");
        // Removing a0 shifts a3 from row 2 into row 1; anchor containing a3 must resolve to row 1.
        java.util.Set<String> anchorIds = new java.util.HashSet<>();
        anchorIds.add("a3");
        anchorIds.add("a4");
        anchorIds.add("a5");
        assertEquals(1, VaultRow.findAnchorPosition(afterRemoval, null, anchorIds, 2));

        // Header anchor matches by sender name.
        assertEquals(0, VaultRow.findAnchorPosition(afterRemoval, "alice", null, 2));

        // Removed anchor falls back clamped to list bounds.
        java.util.Set<String> gone = new java.util.HashSet<>();
        gone.add("missing");
        assertEquals(afterRemoval.size() - 1, VaultRow.findAnchorPosition(afterRemoval, null, gone, 99));
    }
}
