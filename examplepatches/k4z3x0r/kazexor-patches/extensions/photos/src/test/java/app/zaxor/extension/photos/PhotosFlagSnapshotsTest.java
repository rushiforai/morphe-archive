/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.photos;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.json.JSONException;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.IOException;
import java.util.Arrays;

import app.zaxor.aurora.AuroraFlagLabStore.FlagEntry;
import app.zaxor.aurora.AuroraFlagLabStore.ValueKind;

public final class PhotosFlagSnapshotsTest {

    @Rule
    public final TemporaryFolder folder = new TemporaryFolder();

    @Test
    public void savedFileKeepsValuesAndOnlyTheUsersOverrides() throws JSONException {
        PhotosFlagSnapshots.Snapshot s = PhotosFlagSnapshots.fromJson(PhotosFlagSnapshots.toJson(PhotosFlagSnapshots.of(Arrays.asList(
                new FlagEntry("a", "false", "true", "phenotype", ValueKind.BOOL, true),
                new FlagEntry("b", "7", null, "phenotype", ValueKind.LONG, false)))));
        assertEquals("true", s.values.get("a"));
        assertEquals("7", s.values.get("b"));
        assertEquals(1, s.overrides.size());
        assertArrayEquals(new String[]{"true", "phenotype", "BOOL"}, s.overrides.get("a"));
    }

    @Test
    public void diffNamesAddedRemovedAndChangedFlags() {
        PhotosFlagSnapshots.Snapshot before = new PhotosFlagSnapshots.Snapshot();
        before.values.put("changed", "false");
        before.values.put("gone", "1");
        before.values.put("same", "x");
        PhotosFlagSnapshots.Snapshot after = new PhotosFlagSnapshots.Snapshot();
        after.values.put("changed", "true");
        after.values.put("a new one", "2");
        after.values.put("same", "x");
        assertEquals(Arrays.asList("~ changed: false \u2192 true", "- gone = 1", "+ a new one = 2"),
                PhotosFlagSnapshots.diff(before.values, after.values));
    }

    @Test(expected = JSONException.class)
    public void anUnknownFileIsRefusedBeforeAnythingChanges() throws JSONException {
        PhotosFlagSnapshots.fromJson("{\"version\":2}");
    }

    @Test
    public void listIsNewestFirstAndIgnoresOtherFiles() throws IOException {
        for (String name : new String[]{"1700000000001.json", "1700000000003.json", "1700000000002.json.new", "x.json"}) {
            assertTrue(folder.newFile(name).exists());
        }
        assertEquals("1700000000003.json", PhotosFlagSnapshots.list(folder.getRoot()).get(0).getName());
        assertEquals(2, PhotosFlagSnapshots.list(folder.getRoot()).size());
    }
}
