/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.photos;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class PhotosStorageRescueTest {

    private static final long DAY = 86_400L;
    private static final long NOW = 1_000L * DAY;

    private static PhotosStorageRescue.Item item(String name, long bytes, long ageDays) {
        return new PhotosStorageRescue.Item(name, "Camera", bytes, NOW - ageDays * DAY);
    }

    @Test
    public void picksTheLargestOldItemsUntilTheTargetIsMet() {
        List<PhotosStorageRescue.Item> plan = PhotosStorageRescue.plan(Arrays.asList(
                item("small", 10, 90), item("big", 60, 90), item("mid", 50, 90), item("recent", 900, 5),
                item("unknown size", 0, 90)), 100, NOW);
        assertEquals(2, plan.size());
        assertEquals("big", plan.get(0).name);
        assertEquals("mid", plan.get(1).name);
        String text = PhotosStorageRescue.formatPlan(plan, 100, false);
        assertTrue(text.contains("(2 items)"));
        assertTrue(text.contains("no file was removed"));
    }

    @Test
    public void saysWhenTheTargetCannotBeMet() {
        assertTrue(PhotosStorageRescue.formatPlan(Collections.emptyList(), 100, false).contains("Below the target"));
    }

    @Test
    public void explainsWhyARestoredLibraryGivesAnEmptyPlan() {
        List<PhotosStorageRescue.Item> restored = Arrays.asList(item("a", 10, 3), item("b", 20, 29));
        assertTrue(PhotosStorageRescue.plan(restored, 100, NOW).isEmpty());
        assertTrue(PhotosStorageRescue.formatHeldBack(restored, NOW, false).startsWith("Kept 2 items"));
        assertEquals("", PhotosStorageRescue.formatHeldBack(Arrays.asList(item("old", 10, 90)), NOW, false));
    }

    @Test
    public void refusesALibraryThatCannotProveACloudCopy() {
        Set<String> local = new HashSet<>(Arrays.asList("content_uri", "dedup_key", "state", "trash_timestamp"));
        assertNull(PhotosStorageRescue.verifiedSql(local, new HashSet<>(Arrays.asList("dedup_key", "state"))));
        String sql = PhotosStorageRescue.verifiedSql(local, new HashSet<>(Arrays.asList(
                "dedup_key", "state", "media_key", "remote_media_key", "trash_timestamp")));
        assertTrue(sql.contains("NOT LIKE 'local:%'"));
        assertTrue(sql.contains("r.trash_timestamp"));
        assertTrue(sql.contains("backup_item_status"));
    }
}
