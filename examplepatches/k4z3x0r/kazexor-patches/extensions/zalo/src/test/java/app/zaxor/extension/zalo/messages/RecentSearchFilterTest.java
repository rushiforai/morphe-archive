/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.messages;

import org.junit.Test;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import static org.junit.Assert.*;

public class RecentSearchFilterTest {
    private final List<String> rows = Arrays.asList("a", "b", "c", null, "a");

    @Test public void disabledDoesNotInspectRows() {
        assertFalse(RecentSearchFilter.active(false, false, Collections.emptySet()));
        assertTrue(RecentSearchFilter.active(false, false, Collections.singleton("b")));
        assertTrue(RecentSearchFilter.active(true, false, Collections.emptySet()));
        assertTrue(RecentSearchFilter.active(false, true, Collections.emptySet()));
    }

    @Test public void rejectsStaleShieldedResultsButOtherwiseKeepsStockOnAccountChange() {
        List<String> filtered = Collections.singletonList("a");
        assertSame(filtered, RecentSearchFilter.finishForAccount(rows, filtered, true, "first", "first"));
        assertTrue(RecentSearchFilter.finishForAccount(rows, filtered, true, "first", "second").isEmpty());
        assertTrue(RecentSearchFilter.finishForAccount(rows, filtered, true, null, "second").isEmpty());
        assertSame(rows, RecentSearchFilter.finishForAccount(rows, filtered, false, "first", "second"));
    }

    @Test public void malformedOptionalOaPrefsAreNotReadAsTypedSets() {
        assertTrue(RecentSearchFilter.stringEntries("old-format").isEmpty());
        assertTrue(RecentSearchFilter.stringEntries(null).isEmpty());
        assertEquals(Collections.singleton("valid"),
            RecentSearchFilter.stringEntries(new HashSet<>(Arrays.asList("valid", 42, null))));
    }

    @Test public void emptyLockBucketsDoNotTurnUnknownResultsIntoHiddenChats() {
        String prefix = ZaxorPrefs.BIOMETRIC_LOCK_CHAT_IDS;
        Map<String, Object> snapshot = new HashMap<>();
        snapshot.put("unrelated", Collections.singleton("a"));
        snapshot.put(prefix + "account-one", Collections.emptySet());
        assertFalse(RecentSearchFilter.hasLockEntries(snapshot));
        assertFalse(RecentSearchFilter.active(false, false, Collections.emptySet()));
        assertTrue(RecentSearchFilter.active(false, false, Collections.singleton("oa")));
        snapshot.put(prefix + "account-two", Collections.singleton("a"));
        assertTrue(RecentSearchFilter.hasLockEntries(snapshot));
        snapshot.put(prefix + "account-two", "unreadable");
        assertTrue(RecentSearchFilter.hasLockEntries(snapshot));
        assertTrue(RecentSearchFilter.hasLockEntries(null));
    }

    @Test public void blockedWinsOverAllowedWithoutChangingStorage() {
        assertEquals(Arrays.asList("a", "a"), RecentSearchFilter.select(rows, false, true,
            (row, uid) -> OfficialAccounts.shouldSuppressOaDecision(true, false, false, uid, null,
                new java.util.HashSet<>(Arrays.asList("a", "b")), Collections.singleton("b"), null), null, x -> (String) x));
        assertEquals(Arrays.asList("a", "b", "c", null, "a"), rows);
    }

    @Test public void shieldExcludesUnreadableAndLockedEvenWhenAllowed() {
        assertEquals(Collections.singletonList("c"), RecentSearchFilter.select(rows, true, true,
            (row, uid) -> "b".equals(uid), "a"::equals, x -> (String) x));
    }

    @Test public void individualBlocksPreserveUnrelatedUnknownRows() {
        assertEquals(Arrays.asList("a", "c", null, "a"), RecentSearchFilter.select(rows, false, false,
            (row, uid) -> "b".equals(uid), null, x -> (String) x));
    }

    private static final class Profile {
        private final String id, display;
        Profile(String id, String display) { this.id = id; this.display = display; }
    }
    private static final class Friend {
        private final Profile contact = new Profile("friend", "Sample contact");
        private final CharSequence subtitle = "Not an OA name";
    }
    private static final class Group {
        private final Profile other = new Profile("group", "Sample group");
    }
    private static final class Ambiguous {
        private final Profile first = new Profile("one", "First"), second = new Profile("two", "Second");
    }

    private static final class StockSearchRow {
        private final Profile contact, alias;
        StockSearchRow(Profile contact, Profile alias) {
            this.contact = contact;
            this.alias = alias;
        }
    }

    @Test public void stockSearchRowWithTwoReferencesKeepsOnlyUnlockedContacts() {
        Profile publicContact = new Profile("friend", "Sample contact");
        Profile lockedContact = new Profile("locked", "Locked contact");
        StockSearchRow visible = new StockSearchRow(publicContact, publicContact);
        StockSearchRow locked = new StockSearchRow(lockedContact, lockedContact);
        StockSearchRow conflicting = new StockSearchRow(publicContact, lockedContact);
        StockSearchRow partial = new StockSearchRow(publicContact, null);
        List<StockSearchRow> rows = Arrays.asList(locked, conflicting, visible, partial);
        RecentSearchFilter.ProfileReader reader = new RecentSearchFilter.ProfileReader(Profile.class.getName(), "id", "display");
        assertEquals(Collections.singletonList(visible), RecentSearchFilter.select(rows, true, false,
            (row, id) -> false, "locked"::equals, reader));
        assertEquals("Sample contact", reader.title(visible));
        assertNull(reader.apply(conflicting));
        assertNull(reader.apply(partial));
        assertEquals(4, rows.size());
    }

    @Test public void mixedSortedResultsResolveEachProfileAndPreserveOrder() {
        RecentSearchFilter.ProfileReader reader = new RecentSearchFilter.ProfileReader(Profile.class.getName(), "id", "display");
        Friend friend = new Friend();
        Group group = new Group();
        List<Object> original = Arrays.asList(friend, group, new Ambiguous(), new Object(), friend, group);
        assertEquals(Arrays.asList(friend, friend), RecentSearchFilter.select(original, true, false,
            (row, id) -> false, "group"::equals, reader));
        assertEquals("Sample contact", reader.title(friend));
        assertEquals("Sample group", reader.title(group));
        assertNull(reader.apply(new Ambiguous()));
        assertEquals("group", reader.apply(group));
        assertEquals(6, original.size());
    }

    @Test public void typedContactsKeepOriginalListWhenNoRuleMatches() {
        RecentSearchFilter.ProfileReader reader = new RecentSearchFilter.ProfileReader(Profile.class.getName(), "id", "display");
        List<Object> rows = Arrays.asList(new Group(), new Friend());
        assertSame(rows, RecentSearchFilter.select(rows, true, false, (row, id) -> false, id -> false, reader));
        assertNull(RecentSearchFilter.typedAccounts(null));
        assertSame(Collections.emptyList(), RecentSearchFilter.typedContacts(Collections.emptyList()));
    }

    @Test public void directProfilesAndWrappersUseTheSameLockCheck() {
        Profile visible = new Profile("visible", "Visible contact");
        Profile locked = new Profile("locked", "Locked contact");
        StockSearchRow wrapped = new StockSearchRow(visible, visible);
        List<Object> rows = Arrays.asList(visible, locked, wrapped, new Object(), visible);
        RecentSearchFilter.ProfileReader reader = new RecentSearchFilter.ProfileReader(Profile.class.getName(), "id", "display");
        assertEquals(Arrays.asList(visible, wrapped, visible), RecentSearchFilter.select(rows, true, false,
            (row, id) -> false, "locked"::equals, reader));
        assertEquals("Visible contact", reader.title(visible));
        assertEquals(5, rows.size());
    }

    private static final class InvalidProfile {
        static final String id = "wrong-account";
        final int display = 1;
    }

    @Test public void staticIdentityAndNonStringTitleAreNotAccepted() {
        RecentSearchFilter.ProfileReader reader = new RecentSearchFilter.ProfileReader(
            InvalidProfile.class.getName(), "id", "display");
        assertNull(reader.apply(new InvalidProfile()));
        assertNull(reader.title(new InvalidProfile()));
    }

    private static final class Snippet { final Data data = new Data(); }
    private static final class Data { final Owner model = new Owner(); }
    private static final class Owner { final String sender = "friend", conversation = "group"; }

    @Test public void compactMessageFollowsOwnerInsteadOfSenderAndRejectsBrokenPaths() {
        String[] path = {"data", "model", "conversation"};
        Snippet row = new Snippet();
        assertEquals("group", RecentSearchFilter.ownerId(row, path));
        assertNull(RecentSearchFilter.ownerId(row, new String[]{"data", "missing", "conversation"}));
        assertNull(RecentSearchFilter.ownerId(row, new String[]{"data"}));
        assertTrue(RecentSearchFilter.select(Arrays.asList(row, new Object()), true, false,
            (item, uid) -> false, "group"::equals, item -> RecentSearchFilter.ownerId(item, path)).isEmpty());
    }
}
