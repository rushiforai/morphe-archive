/*
 * Copyright (C) 2026 toidicakhia
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
package me.toidicakhia.extension.locket.account;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import org.json.JSONObject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

public class LocketAccountFilesTest {
    @TempDir
    File data;
    private LocketAccountFiles files;

    @BeforeEach
    public void setUp() throws Exception {
        files = new LocketAccountFiles(data);
        put("shared_prefs/auth.xml", "first");
        put("shared_prefs/morphe_extra.xml", "settings");
        put("files/datastore/widget.pb", "first-widget");
        put("files/locket_luts/a.cube", "lut");
        put("databases/firestore", "first-db");
        put("cache/image", "cache");
    }

    private void put(String path, String text) throws IOException {
        File file = new File(data, path);
        file.getParentFile().mkdirs();
        Files.write(file.toPath(), text.getBytes(StandardCharsets.UTF_8));
    }

    private String get(String path) throws IOException {
        File file = new File(data, path);
        return file.isFile() ? new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8) : null;
    }

    @Test
    public void addingAnAccountStartsEmptyAndKeepsSharedSettings() throws Exception {
        files.requestSwitch("a1", "a2", "");
        assertTrue(files.applyPending(friends -> {}));
        assertEquals(null, get("shared_prefs/auth.xml"));
        assertEquals(null, get("databases/firestore"));
        assertEquals(null, get("files/datastore/widget.pb"));
        assertEquals("settings", get("shared_prefs/morphe_extra.xml"));
        assertEquals("lut", get("files/locket_luts/a.cube"));
        assertEquals("cache", get("cache/image"));
        assertEquals("a2", files.index().getString("active"));
        assertFalse(files.hasPending());
        assertFalse(files.applyPending(friends -> {}));
    }

    @Test
    public void switchingBackRestoresEachAccount() throws Exception {
        files.requestSwitch("a1", "a2", "");
        files.applyPending(friends -> {});
        put("shared_prefs/auth.xml", "second");
        files.requestSwitch("a2", "a1", "");
        files.applyPending(friends -> {});
        assertEquals("first", get("shared_prefs/auth.xml"));
        assertEquals("first-widget", get("files/datastore/widget.pb"));
        assertEquals("first-db", get("databases/firestore"));
        files.requestSwitch("a1", "a2", "");
        files.applyPending(friends -> {});
        assertEquals("second", get("shared_prefs/auth.xml"));
    }

    @Test
    public void interruptedStoreIsCompleted() throws Exception {
        files.requestSwitch("a1", "a2", "");
        // Process died after moving one file.
        File moved = new File(data, "locket_accounts/a1/shared_prefs/auth.xml");
        moved.getParentFile().mkdirs();
        assertTrue(new File(data, "shared_prefs/auth.xml").renameTo(moved));
        files.applyPending(friends -> {});
        assertEquals("first", get("locket_accounts/a1/shared_prefs/auth.xml"));
        assertEquals("first-db", get("locket_accounts/a1/databases/firestore"));
        assertEquals(null, get("databases/firestore"));
    }

    @Test
    public void interruptedRestoreNeverStoresTheNewAccountUnderTheOldOne() throws Exception {
        put("locket_accounts/a2/shared_prefs/auth.xml", "second");
        put("locket_accounts/a2/databases/firestore", "second-db");
        files.requestSwitch("a1", "a2", "");
        files.applyPending(friends -> {});
        // Replay the state of a crash half way through the second phase.
        new File(data, "locket_accounts/a2/databases").mkdirs();
        assertTrue(new File(data, "databases/firestore")
                .renameTo(new File(data, "locket_accounts/a2/databases/firestore")));
        put("locket_accounts/pending.json",
                new JSONObject().put("from", "a1").put("to", "a2").put("stored", true).toString());
        files.applyPending(friends -> {});
        assertEquals("second", get("shared_prefs/auth.xml"));
        assertEquals("second-db", get("databases/firestore"));
        assertEquals("first", get("locket_accounts/a1/shared_prefs/auth.xml"));
    }

    @Test
    public void refusesUnsafeIdsAndTheActiveAccount() throws Exception {
        assertThrows(IOException.class, () -> files.requestSwitch("a1", "../files", ""));
        assertThrows(IOException.class, () -> files.requestSwitch("a1", "a1", ""));
        assertThrows(IOException.class, () -> files.delete(".."));
        files.requestSwitch("a1", "a2", "");
        files.applyPending(friends -> {});
        assertThrows(IOException.class, () -> files.delete("a2"));
        files.delete("a1");
        assertFalse(new File(data, "locket_accounts/a1").exists());
    }

    @Test
    public void indexAddsUniqueAccountsAndRemovesOne() throws Exception {
        JSONObject index = files.index();
        String first = LocketAccounts.add(index).getString("id");
        String second = LocketAccounts.add(index).getString("id");
        assertFalse(first.equals(second));
        assertTrue(LocketAccountFiles.isId(first));
        LocketAccounts.remove(index, first);
        assertEquals(null, LocketAccounts.find(index, first));
        assertEquals(1, index.getJSONArray("accounts").length());
        JSONObject entry = new JSONObject().put("name", "Khoa").put("username", "dino");
        assertEquals("Khoa  @dino", LocketAccounts.label(entry));
    }

    @Test
    void labelsPreferTheNicknameAndNeverAnUnnamedUsername() throws Exception {
        JSONObject entry = new JSONObject().put("uid", "abc").put("name", "").put("username", "20972315");
        assertEquals("UID:abc", LocketAccounts.label(entry));
        assertEquals("Work", LocketAccounts.label(entry.put("nickname", "Work")));
    }

    @Test
    void onlyOtherSignedInAccountsAreOfferedOnTheWelcomeScreen() throws Exception {
        JSONObject index = files.index();
        JSONObject signedIn = LocketAccounts.add(index).put("uid", "u1");
        LocketAccounts.add(index);
        JSONObject open = LocketAccounts.add(index).put("uid", "u2");
        index.put("active", open.getString("id"));
        assertEquals(java.util.Collections.singletonList(signedIn), LocketAccounts.savedLogins(index));
    }

    @Test
    void addingAnAccountOpensTheChosenFlowOnly() {
        assertEquals("in", LocketAccountWelcome.pick(LocketAccountWelcome.START_LOG_IN, "in", "up"));
        assertEquals("up", LocketAccountWelcome.pick(LocketAccountWelcome.START_REGISTER, "in", "up"));
        assertEquals(null, LocketAccountWelcome.pick(null, "in", "up"));
    }

    @Test
    void aCancelledSignUpIsReusedButASavedLoginNeverIs() throws Exception {
        JSONObject index = files.index();
        JSONObject active = LocketAccounts.add(index);
        JSONObject saved = LocketAccounts.add(index).put("uid", "u1");
        index.put("active", active.getString("id"));
        JSONObject fresh = LocketAccounts.unused(index);
        assertFalse(fresh == active || fresh == saved);
        assertEquals(fresh, LocketAccounts.unused(index));
        assertEquals(3, index.getJSONArray("accounts").length());
    }

    @Test
    void collidingFilesAndDirectoriesMergeCleanlyOnRetry() throws Exception {
        put("locket_accounts/a1/shared_prefs/auth.xml", "stale");
        put("locket_accounts/a1/files/datastore/kept.pb", "kept");
        put("locket_accounts/a1/files/datastore/sub/item.pb", "stale-item");
        put("files/datastore/sub/item.pb", "fresh-item");
        put("files/datastore/new.pb", "new-item");
        put("locket_accounts/a1/databases/firestore/child", "old-dir-entry");

        files.requestSwitch("a1", "a2", "");
        assertTrue(files.applyPending(friends -> {}));

        assertEquals("first", get("locket_accounts/a1/shared_prefs/auth.xml"));
        assertEquals("kept", get("locket_accounts/a1/files/datastore/kept.pb"));
        assertEquals("first-widget", get("locket_accounts/a1/files/datastore/widget.pb"));
        assertEquals("fresh-item", get("locket_accounts/a1/files/datastore/sub/item.pb"));
        assertEquals("new-item", get("locket_accounts/a1/files/datastore/new.pb"));
        assertEquals("first-db", get("locket_accounts/a1/databases/firestore"));
        assertFalse(new File(data, "files/datastore").exists());
        assertFalse(new File(data, "shared_prefs/auth.xml").exists());
        assertFalse(new File(data, "databases/firestore").exists());
        assertEquals("settings", get("shared_prefs/morphe_extra.xml"));
        assertEquals("lut", get("files/locket_luts/a.cube"));
    }

    @Test
    void retryRestoresTargetWidgetFriendsWithoutSwitchingFilesBack() throws Exception {
        files.requestSwitch("a1", "a2", "target-friend");
        assertThrows(IllegalStateException.class,
                () -> files.applyPending(friends -> { throw new IllegalStateException("write failed"); }));
        assertTrue(files.hasPending());
        put("shared_prefs/auth.xml", "second-login");
        assertTrue(files.applyPending(friends -> assertEquals("target-friend", friends)));
        assertEquals("second-login", get("shared_prefs/auth.xml"));
        assertFalse(files.hasPending());
    }

    @Test
    void widgetFriendsStayWithTheirAccount() throws Exception {
        org.json.JSONObject first = new org.json.JSONObject();
        org.json.JSONObject second = new org.json.JSONObject();
        assertEquals("", LocketAccounts.swapWidgetFriends(first, second, "ann,bob"));
        assertEquals("ann,bob", LocketAccounts.swapWidgetFriends(second, first, "cat"));
        assertEquals("cat", LocketAccounts.swapWidgetFriends(first, second, ""));
    }

    @Test
    void collidingDirectoryReplacesExistingFileOnRetry() throws Exception {
        put("locket_accounts/a1/files/datastore", "stale-file");

        files.requestSwitch("a1", "a2", "");
        assertTrue(files.applyPending(friends -> {}));

        assertEquals("first-widget", get("locket_accounts/a1/files/datastore/widget.pb"));
        assertFalse(new File(data, "files/datastore").exists());
    }
}
