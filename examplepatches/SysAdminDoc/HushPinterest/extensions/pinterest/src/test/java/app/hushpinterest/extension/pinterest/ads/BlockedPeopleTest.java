/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushpinterest.extension.pinterest.ads;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;

import app.hushpinterest.extension.pinterest.settings.FamilyNames;
import app.hushpinterest.extension.pinterest.settings.PatchFamily;
import app.hushpinterest.extension.pinterest.settings.PatchFamilyForTests;
import app.hushpinterest.extension.pinterest.settings.Settings;
import app.hushpinterest.extension.shared.SettingsContextRule;
import app.hushpinterest.extension.shared.diagnostics.HookStatus;
import app.hushpinterest.extension.shared.settings.HushPinterestPause;
import app.hushpinterest.extension.shared.settings.PauseForTests;

/**
 * Hide pins from people you've blocked (#65), against stand-ins shaped like 14.46.0's pin, its user
 * (dke0: id, username, blocked_by_me) and the Blocked accounts list's page (sse0: the users and a
 * bookmark) inside Pinterest's network response. Who's blocked comes from the three hooks as the
 * patched app calls them; the unpatched stub takes a block request to be the creator's id.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class BlockedPeopleTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.FIELD)
    @interface Json {
        String value();

        String[] alternate() default {};
    }

    static final class User {
        @Json("id") String id;
        @Json("username") String username;
        @Json("blocked_by_me") Boolean blockedByMe;

        User(String id, String username) {
            this.id = id;
            this.username = username;
        }
    }

    static final class Pin {
        @Json("id") String id;
        @Json("grid_title") String gridTitle = "";
        @Json("title") String title = "";
        @Json("pinner") User pinner;
        @Json("native_creator") User nativeCreator;
        @Json("origin_pinner") User originPinner;

        Pin(String id, User pinner) {
            this.id = id;
            this.pinner = pinner;
        }

        @Override public String toString() {
            return id;
        }
    }

    /** A board: an owner, but no grid title, so it isn't a pin. */
    static final class Board {
        @Json("id") String id = "board";
        @Json("owner") User owner;

        Board(User owner) {
            this.owner = owner;
        }

        @Override public String toString() {
            return id;
        }
    }

    /** A page of the Blocked accounts list: its users, and the bookmark for the page after it. */
    static final class ListPage {
        final List<Object> users;
        final String bookmark;

        ListPage(String bookmark, Object... users) {
            this.users = Arrays.asList(users);
            this.bookmark = bookmark;
        }
    }

    /** Pinterest's network response, holding what came back. */
    static final class Response {
        final Object value;

        Response(Object value) {
            this.value = value;
        }
    }

    /** A request that failed: no page, only the error. */
    static final class Failed {
        final Throwable error = new IllegalStateException("offline");
    }

    private final User spam = new User("9", "SpamBot");
    private final User friend = new User("100", "friend");

    @Before
    public void installed() {
        BlockedPeople.clearForTests();
        PatchFamilyForTests.capabilities(EnumSet.of(PatchFamily.Capability.FEED_BLOCKED_PEOPLE, PatchFamily.Capability.FEED_MUTED_WORDS));
    }

    @After
    public void restore() {
        PatchFamilyForTests.capabilities(null);
        PauseForTests.resume();
        Settings.HIDE_BLOCKED_PEOPLE.resetToDefault();
        Settings.MUTED_WORDS.resetToDefault();
        BlockedPeople.clearForTests();
        ModelFields.clearForTests();
        ModuleItems.clearForTests();
        HookStatus.clear();
    }

    private static List<Object> page(Object... items) {
        return new ArrayList<>(Arrays.asList(items));
    }

    private static String known() {
        return BlockedPeople.peopleForTests().toString();
    }

    private static String report() {
        return String.join("\n", HookStatus.report());
    }

    private static String line(String family) {
        for (String line : HookStatus.report()) {
            if (line.startsWith(family + ":")) return line;
        }
        return "";
    }

    @Test
    public void itStartsOffLearnsNobodyAndTakesNothing() {
        assertFalse(Settings.HIDE_BLOCKED_PEOPLE.get());
        BlockedPeople.changed(spam, "9", 1);
        BlockedPeople.reported("10");
        BlockedPeople.listed(new Response(new ListPage("-end-", spam)));
        assertEquals(0, BlockedPeople.remembered());
        List<Object> items = page(new Pin("spam", spam), new Pin("friend", friend));
        assertSame(items, FeedFilter.filter(items));
        assertEquals(2, items.size());
    }

    /**
     * A block on a profile adds the person, and a pin they saved, made or first pinned leaves, matched
     * by id or by username whatever its case. A pin from someone else and a board they own stay.
     */
    @Test
    public void aBlockTakesOutTheirPinsByPinnerNativeCreatorOrOriginPinner() {
        Settings.HIDE_BLOCKED_PEOPLE.save(true);
        BlockedPeople.changed(spam, "9", 1);
        assertEquals("[9\tspambot]", known());
        Pin saved = new Pin("saved", new User("9", null));
        Pin made = new Pin("made", friend);
        made.nativeCreator = new User(null, "spambot");
        Pin first = new Pin("first", friend);
        first.originPinner = new User("77", "SPAMBOT");
        Pin kept = new Pin("kept", friend);
        kept.nativeCreator = new User("2", "spambot2");
        List<Object> items = page(saved, made, first, kept, new Board(spam));
        assertEquals("[kept, board]", FeedFilter.filter(items).toString());
        assertTrue(report(), line(FamilyNames.FILTER_FEED).contains("blocked account pin removed 3"));
    }

    /** Pinterest may already mark a user as blocked by you, which counts before the store knows them. */
    @Test
    public void aUserMarkedBlockedByYouCountsWithTheSwitchOn() {
        User marked = new User("50", "marked");
        marked.blockedByMe = true;
        List<Object> off = page(new Pin("marked", marked), new Pin("friend", friend));
        assertEquals("[marked, friend]", FeedFilter.filter(off).toString());
        Settings.HIDE_BLOCKED_PEOPLE.save(true);
        List<Object> on = page(new Pin("marked", marked), new Pin("friend", friend));
        assertEquals("[friend]", FeedFilter.filter(on).toString());
        assertEquals(0, BlockedPeople.remembered());
    }

    /** An unblock takes the person out even with the switch off, so the store never keeps them. */
    @Test
    public void anUnblockTakesThemOutWhateverTheSwitchSays() {
        Settings.HIDE_BLOCKED_PEOPLE.save(true);
        BlockedPeople.changed(spam, "9", 1);
        BlockedPeople.changed(new User("8", "other"), "8", 1);
        Settings.HIDE_BLOCKED_PEOPLE.save(false);
        BlockedPeople.changed(new User(null, "SPAMBOT"), null, 0);
        assertEquals("[8\tother]", known());
        BlockedPeople.changed(null, "8", 0);
        assertEquals("[]", known());
    }

    /** A block from a pin's report menu adds the pin's creator by id; anything but a request adds nobody. */
    @Test
    public void aBlockFromAPinsReportMenuAddsItsCreator() {
        Settings.HIDE_BLOCKED_PEOPLE.save(true);
        BlockedPeople.reported("42");
        BlockedPeople.reported(new Object());
        BlockedPeople.reported(null);
        assertEquals("[42\t]", known());
        List<Object> items = page(new Pin("from42", new User("42", "maker")), new Pin("friend", friend));
        assertEquals("[friend]", FeedFilter.filter(items).toString());
    }

    /**
     * Each page of the Blocked accounts list adds who's on it, and its last page makes the store
     * exactly who the list showed: someone unblocked elsewhere leaves, and who was known keeps their place.
     */
    @Test
    public void theBlockedAccountsListFillsTheStoreAndItsLastPageSettlesIt() {
        Settings.HIDE_BLOCKED_PEOPLE.save(true);
        BlockedPeople.changed(new User("5", "elsewhere"), "5", 1);
        BlockedPeople.changed(new User("2", null), "2", 1);
        BlockedPeople.listed(new Response(new ListPage("bookmark-1", new User("1", "a"), new User("2", "b"))));
        assertEquals("[5\telsewhere, 1\ta, 2\tb]", known());
        BlockedPeople.listed(new Response(new ListPage("-end-", new User("3", "c"))));
        assertEquals("[1\ta, 2\tb, 3\tc]", known());
        // An empty list is a last page too: nobody's blocked any more.
        BlockedPeople.listed(new Response(new ListPage(null)));
        assertEquals("[]", known());
    }

    /** A failed request, or a list whose entries aren't users, changes nothing. */
    @Test
    public void aPageThatIsntTheListChangesNothing() {
        Settings.HIDE_BLOCKED_PEOPLE.save(true);
        BlockedPeople.changed(spam, "9", 1);
        BlockedPeople.listed(new Failed());
        BlockedPeople.listed(new Response(new Failed()));
        BlockedPeople.listed(new Response(new ListPage("-end-", "not a user", 7)));
        assertNull(BlockedPeople.page(new Failed()));
        assertEquals("[9\tspambot]", known());
    }

    /** A list read again long after its last page starts over, so its pages from before don't count. */
    @Test
    public void aListReadLongAfterStartsOver() {
        Settings.HIDE_BLOCKED_PEOPLE.save(true);
        BlockedPeople.listedPage(Collections.singletonList(BlockedPeople.person("1", "a")), false, 1_000L);
        BlockedPeople.listedPage(Collections.singletonList(BlockedPeople.person("2", "b")), false, 2_000L);
        BlockedPeople.listedPage(Collections.singletonList(BlockedPeople.person("3", "c")), true,
                2_000L + BlockedPeople.LISTING_GAP_MS + 1);
        assertEquals("[3\tc]", known());
        BlockedPeople.listedPage(Collections.singletonList(BlockedPeople.person("4", "d")), false, 10_000_000L);
        BlockedPeople.listedPage(Collections.singletonList(BlockedPeople.person("5", "e")), true, 10_001_000L);
        assertEquals("[4\td, 5\te]", known());
    }

    /** The store keeps the newest {@link BlockedPeople#LIMIT}, and blocking someone again makes them the newest. */
    @Test
    public void theStoreKeepsTheNewestThousand() {
        List<BlockedPeople.Person> many = new ArrayList<>();
        for (int i = 0; i < BlockedPeople.LIMIT + 5; i++) many.add(BlockedPeople.person("id" + i, "user" + i));
        BlockedPeople.add(many);
        List<BlockedPeople.Person> kept = BlockedPeople.peopleForTests();
        assertEquals(BlockedPeople.LIMIT, kept.size());
        assertEquals("id5\tuser5", kept.get(0).toString());
        BlockedPeople.add(Collections.singletonList(BlockedPeople.person("id5", null)));
        kept = BlockedPeople.peopleForTests();
        assertEquals("id5\tuser5", kept.get(kept.size() - 1).toString());
        assertEquals("id6\tuser6", kept.get(0).toString());
    }

    /** Tabs and line breaks in a name can't split the store, and a name past {@link BlockedPeople#MAX_NAME} is cut. */
    @Test
    public void namesAreCleanedBeforeTheyAreKept() {
        Settings.HIDE_BLOCKED_PEOPLE.save(true);
        StringBuilder longName = new StringBuilder();
        for (int i = 0; i < 100; i++) longName.append('x');
        BlockedPeople.changed(new User("1\t2", "Two\nLines"), null, 1);
        BlockedPeople.changed(new User("3", longName.toString()), null, 1);
        List<BlockedPeople.Person> kept = BlockedPeople.peopleForTests();
        assertEquals(2, kept.size());
        assertEquals("1 2", kept.get(0).id);
        assertEquals("two lines", kept.get(0).username);
        assertEquals(BlockedPeople.MAX_NAME, kept.get(1).username.length());
    }

    /** A page whose every pin one of them saved is their own profile or board, opened on purpose, so it stays. */
    @Test
    public void theirOwnProfileOrBoardStays() {
        Settings.HIDE_BLOCKED_PEOPLE.save(true);
        BlockedPeople.changed(spam, "9", 1);
        List<Object> theirs = page(new Pin("a", spam), new Pin("b", new User(null, "spambot")), new Board(friend));
        assertSame(theirs, FeedFilter.filter(theirs));
        assertEquals(3, theirs.size());
        List<Object> mixed = page(new Pin("a", spam), new Pin("friend", friend));
        assertEquals("[friend]", FeedFilter.filter(mixed).toString());
    }

    /** Pause, or a build without the hooks, learns nobody and takes nothing out. */
    @Test
    public void pauseAndAMissingHookTakeNothing() {
        Settings.HIDE_BLOCKED_PEOPLE.save(true);
        BlockedPeople.changed(spam, "9", 1);
        PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
        BlockedPeople.changed(new User("8", "other"), "8", 1);
        List<Object> paused = page(new Pin("spam", spam), new Pin("friend", friend));
        assertSame(paused, FeedFilter.filter(paused));
        assertEquals(2, paused.size());
        PauseForTests.resume();
        assertEquals("[9\tspambot]", known());

        PatchFamilyForTests.capabilities(EnumSet.of(PatchFamily.Capability.FEED_MUTED_WORDS));
        BlockedPeople.changed(new User("8", "other"), "8", 1);
        BlockedPeople.reported("8");
        assertEquals("[9\tspambot]", known());
        List<Object> unhooked = page(new Pin("spam", spam), new Pin("friend", friend));
        assertSame(unhooked, FeedFilter.filter(unhooked));
        assertEquals(2, unhooked.size());
    }

    /** Forget takes everyone and says how many; the next tap brings them back behind anyone learned since. */
    @Test
    public void forgetAndBringBack() {
        Settings.HIDE_BLOCKED_PEOPLE.save(true);
        assertEquals(0, BlockedPeople.forget());
        assertEquals(0, BlockedPeople.forgotten());
        BlockedPeople.changed(new User("1", "a"), "1", 1);
        BlockedPeople.changed(new User("2", "b"), "2", 1);
        assertEquals(2, BlockedPeople.forget());
        assertEquals(0, BlockedPeople.remembered());
        assertEquals(2, BlockedPeople.forgotten());
        List<Object> forgot = page(new Pin("a", new User("1", "a")), new Pin("friend", friend));
        assertEquals("[a, friend]", FeedFilter.filter(forgot).toString());
        BlockedPeople.changed(new User("3", "c"), "3", 1);
        BlockedPeople.changed(new User("1", null), "1", 1);
        assertEquals(2, BlockedPeople.bringBack());
        assertEquals(0, BlockedPeople.forgotten());
        assertEquals("[2\tb, 3\tc, 1\ta]", known());
    }

    /**
     * A muted word counts first, earlier in the order, and a muted {@code @username} entry takes a
     * pin out the same way a block does, counted as a muted word.
     */
    @Test
    public void mutedWordsComeFirstAndAnAtUsernameCountsAsOne() {
        Settings.HIDE_BLOCKED_PEOPLE.save(true);
        Settings.MUTED_WORDS.save("cake\n@Muted_Maker");
        BlockedPeople.changed(spam, "9", 1);
        Pin cake = new Pin("cake", spam);
        cake.title = "Lemon cake";
        Pin muted = new Pin("muted", friend);
        muted.originPinner = new User("60", "MUTED_MAKER");
        List<Object> items = page(cake, new Pin("spam", spam), muted, new Pin("friend", friend));
        assertEquals("[friend]", FeedFilter.filter(items).toString());
        String filterFeed = line(FamilyNames.FILTER_FEED);
        assertTrue(report(), filterFeed.contains("muted word pin removed 2"));
        assertTrue(report(), filterFeed.contains("blocked account pin removed 1"));
    }
}
