/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushpinterest.extension.pinterest.ads;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.annotation.Nullable;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import app.hushpinterest.extension.pinterest.settings.FamilyNames;
import app.hushpinterest.extension.pinterest.settings.PatchFamily;
import app.hushpinterest.extension.pinterest.settings.Settings;
import app.hushpinterest.extension.shared.Utils;
import app.hushpinterest.extension.shared.diagnostics.HookStatus;

/**
 * Hide pins from people you've blocked (#65). Pinterest's Block stops someone following and
 * messaging you, but their pins still came up on Home, in search and under other pins. With the
 * switch on, a pin whose pinner, native creator or origin pinner is someone you've blocked leaves
 * every list Filter feed reads, matched by id or username. Muted words' {@code @username} entries
 * take pins out the same way ({@link MutedWords#accounts}).
 *
 * <p>Who you've blocked is learned on the phone and never asked for: a block or unblock on a
 * profile (the result Pinterest builds once one went through), a block from a pin's report menu
 * once it went through, each page of Pinterest's own Blocked accounts list as it loads, and the
 * {@code blocked_by_me} mark a user in a response may already carry. Nothing is added to any
 * request. The people go in a store of their own, an id and a username each, oldest first and
 * capped at {@link #LIMIT}. Settings backups leave it out, as they leave out everything about the
 * person, and opening the Blocked accounts list again fills it back in.
 *
 * <p>With the switch off or HushPinterest paused nobody is added and no pin leaves. An unblock
 * still takes the person out, so the store never keeps someone you've unblocked.
 *
 * <p>A page whose every pin one of these people saved is their own profile or board, opened on
 * purpose, so it stays ({@link #ownPage}).
 */
public final class BlockedPeople {
    private BlockedPeople() {}

    /** The family token a pin from someone you've blocked is taken out under, counted apart in Filter feed's report. */
    static final String BLOCKED = "blocked account pin";

    static final int LIMIT = 1000;
    static final String STORE = "hushpinterest_blocked_people";
    static final String PEOPLE = "people_v1";

    /** The user fields a pin names who it's from, by JSON name. */
    static final String[] FROM = {YourPins.PINNER, "native_creator", "origin_pinner"};
    static final String ID = "id";
    static final String USERNAME = "username";
    static final String BLOCKED_BY_ME = "blocked_by_me";

    /** A bookmark Pinterest gives the last page of a list. */
    static final String LIST_END = "-end-";
    /** A Blocked accounts list whose last page came longer ago than this is read again from the start. */
    static final long LISTING_GAP_MS = 10 * 60 * 1000L;
    /** The longest id or username kept. Pinterest's usernames run to 30 characters. */
    static final int MAX_NAME = 64;

    /** One person: an id, a username in lowercase, or both. Never both empty. */
    static final class Person {
        final String id;
        final String username;

        Person(String id, String username) {
            this.id = id;
            this.username = username;
        }

        /** True when [other] is the same person by id or by username. */
        boolean same(Person other) {
            return !id.isEmpty() && id.equals(other.id) || !username.isEmpty() && username.equals(other.username);
        }

        /** This person with what [older] knew that this doesn't. */
        Person with(Person older) {
            return new Person(id.isEmpty() ? older.id : id, username.isEmpty() ? older.username : username);
        }

        @Override public String toString() {
            return id + "\t" + username;
        }
    }

    /**
     * Who a pin from some people goes for: the people by id and username, and whether a user marked
     * as blocked by you counts too. [family] is what a pin it takes out is counted as.
     */
    static final class Match {
        final String family;
        final Set<String> ids;
        final Set<String> usernames;
        final boolean marked;

        Match(String family, Set<String> ids, Set<String> usernames, boolean marked) {
            this.family = family;
            this.ids = ids;
            this.usernames = usernames;
            this.marked = marked;
        }

        /** The same people for the same filter, however they were read. */
        @Override public boolean equals(Object other) {
            if (this == other) return true;
            if (!(other instanceof Match)) return false;
            Match match = (Match) other;
            return marked == match.marked && family.equals(match.family) && ids.equals(match.ids)
                    && usernames.equals(match.usernames);
        }

        @Override public int hashCode() {
            return Objects.hash(family, ids, usernames, marked);
        }

        /** True when [user], a user model, is one of these people. */
        boolean is(@Nullable Object user) {
            if (user == null) return false;
            Map<String, Field> fields = ModelFields.of(user.getClass());
            if (marked && ModelFields.isTrue(fields, user, BLOCKED_BY_ME)) return true;
            Object id = ModelFields.read(fields, user, ID);
            if (id instanceof String && ids.contains(id)) return true;
            Object username = ModelFields.read(fields, user, USERNAME);
            return username instanceof String && usernames.contains(PinWords.normalize((String) username));
        }
    }

    private static String readFrom = "";
    private static List<Person> read = Collections.emptyList();
    @Nullable private static Match matchOf;
    /** What the last Forget took, until it's brought back or Pinterest restarts. */
    @Nullable private static List<Person> forgotten;
    /** A Blocked accounts list being read page by page: who it has shown so far, and when its last page came. */
    private static final List<Person> LISTING = new ArrayList<>();
    private static boolean listing;
    private static long listedAt;

    /** Whether the switch is on, its hooks went in and the settings can be read; never throws. */
    static boolean active() {
        try {
            return Utils.settingsReady() && PatchFamily.Capability.FEED_BLOCKED_PEOPLE.installed()
                    && Settings.HIDE_BLOCKED_PEOPLE.get();
        } catch (Throwable t) {
            HookStatus.threw(FamilyNames.FILTER_FEED, "switch read", t);
            return false;
        }
    }

    /**
     * Injected first thing in the result Pinterest builds when a block or an unblock went through,
     * with the user, the user's id and whether they're blocked now (non-zero for yes). Adds them
     * while the switch is on, and takes them out on an unblock whatever the switch says. Never throws.
     */
    public static void changed(Object user, String uid, int blocked) {
        try {
            if (!Utils.settingsReady() || !PatchFamily.Capability.FEED_BLOCKED_PEOPLE.installed()) return;
            HookStatus.invoked(FamilyNames.FILTER_FEED);
            Person fromUser = person(user), fromId = person(uid, "");
            Person person = fromId == null ? fromUser : fromUser == null ? fromId : fromId.with(fromUser);
            if (person == null) return;
            if (blocked == 0) remove(person);
            else if (Settings.HIDE_BLOCKED_PEOPLE.get()) add(Collections.singletonList(person));
        } catch (Throwable t) {
            HookStatus.threw(FamilyNames.FILTER_FEED, "block result", t);
        }
    }

    /**
     * Injected where a block from a pin's report menu went through, with Pinterest's request for it:
     * adds the pin's creator while the switch is on. Never throws.
     */
    public static void reported(Object request) {
        try {
            if (request == null || !active()) return;
            HookStatus.invoked(FamilyNames.FILTER_FEED);
            Person person = person(creatorOf(request), "");
            if (person != null) add(Collections.singletonList(person));
        } catch (Throwable t) {
            HookStatus.threw(FamilyNames.FILTER_FEED, "reported block", t);
        }
    }

    /**
     * Rewritten when you patch to read the creator's id off Pinterest's block request, by its class.
     * Until then a request is taken as the id itself, which only a test hands it.
     */
    private static String creatorOf(Object request) { return request instanceof String ? (String) request : null; }

    /**
     * Injected where Pinterest holds a page of its Blocked accounts list, with the response it came
     * in. While the switch is on, everyone on the page is added, and once a list's last page has
     * come the store holds exactly who the list showed. Never throws.
     */
    public static void listed(Object response) {
        try {
            if (response == null || !active()) return;
            HookStatus.invoked(FamilyNames.FILTER_FEED);
            Page page = page(response);
            if (page != null) listedPage(page.people, page.last, System.currentTimeMillis());
        } catch (Throwable t) {
            HookStatus.threw(FamilyNames.FILTER_FEED, "blocked accounts page", t);
        }
    }

    /** One page of the Blocked accounts list: who's on it, and whether it's the last (null when that can't be told). */
    static final class Page {
        final List<Person> people;
        @Nullable final Boolean last;

        Page(List<Person> people, @Nullable Boolean last) {
            this.people = people;
            this.last = last;
        }
    }

    /**
     * The page in [response]: the response itself, or an object one of its fields holds, with
     * exactly one list among its fields. Its users are the list's entries with an id or a username,
     * and its one text field, when it has just one, is the bookmark for the page after it. Null when
     * neither shape is there, as for a failed request.
     */
    @Nullable
    static Page page(Object response) {
        Page page = pageOf(response);
        if (page != null) return page;
        for (Field field : fields(response.getClass())) {
            Object held = value(field, response);
            if (held == null || held instanceof String || held instanceof Throwable) continue;
            page = pageOf(held);
            if (page != null) return page;
        }
        return null;
    }

    @Nullable
    private static Page pageOf(Object payload) {
        List<Field> lists = new ArrayList<>(), texts = new ArrayList<>();
        for (Field field : fields(payload.getClass())) {
            if (List.class.isAssignableFrom(field.getType())) lists.add(field);
            else if (field.getType() == String.class) texts.add(field);
        }
        if (lists.size() != 1) return null;
        Object rows = value(lists.get(0), payload);
        if (!(rows instanceof List)) return null;
        List<Person> people = new ArrayList<>();
        for (Object row : (List<?>) rows) {
            Person person = person(row);
            if (person != null) people.add(person);
        }
        // A list whose entries aren't users isn't this list.
        if (people.isEmpty() && !((List<?>) rows).isEmpty()) return null;
        Boolean last = null;
        if (texts.size() == 1) {
            Object bookmark = value(texts.get(0), payload);
            last = bookmark == null || ((String) bookmark).isEmpty() || LIST_END.equals(bookmark);
        }
        return new Page(people, last);
    }

    /** Every instance field of [type] and its superclasses, opened for reading; none it can't open. */
    private static List<Field> fields(Class<?> type) {
        List<Field> found = new ArrayList<>();
        for (Class<?> at = type; at != null && at != Object.class; at = at.getSuperclass()) {
            for (Field field : at.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers()) || field.getType().isPrimitive()) continue;
                try {
                    field.setAccessible(true);
                    found.add(field);
                } catch (RuntimeException inaccessible) {
                    // A field the runtime won't open is one this can't read.
                }
            }
        }
        return found;
    }

    @Nullable
    private static Object value(Field field, Object owner) {
        try {
            return field.get(owner);
        } catch (IllegalAccessException | RuntimeException unreadable) {
            return null;
        }
    }

    /** [user], a user model, as a person, or null when it has neither an id nor a username. */
    @Nullable
    static Person person(@Nullable Object user) {
        if (user == null || user instanceof String) return null;
        Map<String, Field> fields = ModelFields.of(user.getClass());
        Object id = ModelFields.read(fields, user, ID);
        Object username = ModelFields.read(fields, user, USERNAME);
        return person(id instanceof String ? (String) id : null, username instanceof String ? (String) username : null);
    }

    /** A person with [id] and [username], cleaned, or null when both are empty. */
    @Nullable
    static Person person(@Nullable String id, @Nullable String username) {
        String cleanId = clean(id);
        String cleanName = PinWords.normalize(clean(username));
        return cleanId.isEmpty() && cleanName.isEmpty() ? null : new Person(cleanId, cleanName);
    }

    /** [text] without line breaks or tabs, trimmed and cut to {@link #MAX_NAME}; empty for null. */
    private static String clean(@Nullable String text) {
        if (text == null) return "";
        String flat = text.replace('\t', ' ').replace('\n', ' ').replace('\r', ' ').trim();
        return flat.length() > MAX_NAME ? flat.substring(0, MAX_NAME) : flat;
    }

    /**
     * Reads one page of the list. A page that starts a list, or comes long after the last one, starts
     * what the list has shown over. Each page's people are added, and the last page makes the store
     * exactly who the list showed, so someone unblocked elsewhere leaves it.
     */
    static synchronized void listedPage(List<Person> people, @Nullable Boolean last, long now) {
        if (!listing || now - listedAt > LISTING_GAP_MS || now < listedAt) LISTING.clear();
        listing = true;
        listedAt = now;
        LISTING.addAll(people);
        if (Boolean.TRUE.equals(last)) {
            replace(LISTING);
            LISTING.clear();
            listing = false;
        } else {
            add(people);
        }
    }

    /** Adds [people] as the newest, each merged with what was known about them, dropping the oldest past the limit. */
    static synchronized void add(Collection<Person> people) {
        SharedPreferences store = store();
        if (store == null || people.isEmpty()) return;
        List<Person> next = new ArrayList<>(people(store));
        for (Person person : people) {
            Person merged = person;
            for (Iterator<Person> known = next.iterator(); known.hasNext(); ) {
                Person old = known.next();
                if (old.same(merged)) {
                    merged = merged.with(old);
                    known.remove();
                }
            }
            next.add(merged);
        }
        write(store, next);
    }

    /** Takes out [person], by id or username, here and from a list being read. */
    static synchronized void remove(Person person) {
        for (Iterator<Person> listed = LISTING.iterator(); listed.hasNext(); ) {
            if (listed.next().same(person)) listed.remove();
        }
        SharedPreferences store = store();
        if (store == null) return;
        List<Person> next = new ArrayList<>(people(store));
        boolean changed = false;
        for (Iterator<Person> known = next.iterator(); known.hasNext(); ) {
            if (known.next().same(person)) {
                known.remove();
                changed = true;
            }
        }
        if (changed) write(store, next);
    }

    /** Makes the store exactly [listed]: who was known keeps their place, and the rest follow. */
    private static void replace(List<Person> listed) {
        SharedPreferences store = store();
        if (store == null) return;
        List<Person> left = new ArrayList<>();
        for (Person person : listed) {
            Person merged = person;
            for (Iterator<Person> seen = left.iterator(); seen.hasNext(); ) {
                Person old = seen.next();
                if (old.same(merged)) {
                    merged = merged.with(old);
                    seen.remove();
                }
            }
            left.add(merged);
        }
        List<Person> next = new ArrayList<>();
        for (Person known : people(store)) {
            for (Iterator<Person> each = left.iterator(); each.hasNext(); ) {
                Person person = each.next();
                if (person.same(known)) {
                    next.add(person.with(known));
                    each.remove();
                    break;
                }
            }
        }
        next.addAll(left);
        write(store, next);
    }

    private static void write(SharedPreferences store, List<Person> people) {
        int over = people.size() - LIMIT;
        List<Person> kept = over > 0 ? people.subList(over, people.size()) : people;
        StringBuilder raw = new StringBuilder();
        for (Person person : kept) {
            if (raw.length() > 0) raw.append('\n');
            raw.append(person);
        }
        store.edit().putString(PEOPLE, raw.toString()).apply();
    }

    private static List<Person> people(SharedPreferences store) {
        String raw = store.getString(PEOPLE, "");
        if (!raw.equals(readFrom)) {
            List<Person> parsed = new ArrayList<>();
            if (!raw.isEmpty()) {
                for (String line : raw.split("\n")) {
                    int tab = line.indexOf('\t');
                    Person person = tab < 0 ? null : person(line.substring(0, tab), line.substring(tab + 1));
                    if (person != null) parsed.add(person);
                }
            }
            readFrom = raw;
            read = Collections.unmodifiableList(parsed);
            matchOf = null;
        }
        return read;
    }

    @Nullable
    private static SharedPreferences store() {
        Context context = Utils.getContext();
        return context == null ? null : context.getSharedPreferences(STORE, Context.MODE_PRIVATE);
    }

    /** Who pins leave for being blocked, or null while the switch is off or paused; never throws. */
    @Nullable
    static synchronized Match match() {
        try {
            if (!active()) return null;
            SharedPreferences store = store();
            if (store == null) return null;
            List<Person> people = people(store);
            if (matchOf == null) {
                Set<String> ids = new HashSet<>(), usernames = new HashSet<>();
                for (Person person : people) {
                    if (!person.id.isEmpty()) ids.add(person.id);
                    if (!person.username.isEmpty()) usernames.add(person.username);
                }
                matchOf = new Match(BLOCKED, ids, usernames, true);
            }
            return matchOf;
        } catch (Throwable t) {
            HookStatus.threw(FamilyNames.FILTER_FEED, "blocked accounts read", t);
            return null;
        }
    }

    /**
     * The family that takes [item] out for who it's from, the first of [matches] that its pinner,
     * native creator or origin pinner is, or null. Only pins are read, and a pin naming none of them
     * stays.
     */
    @Nullable
    static String family(@Nullable Object item, List<Match> matches) {
        if (item == null || matches.isEmpty()) return null;
        Map<String, Field> fields = ModelFields.of(item.getClass());
        if (!PinWords.isPin(fields)) return null;
        for (Match match : matches) {
            for (String from : FROM) {
                if (match.is(ModelFields.read(fields, item, from))) return match.family;
            }
        }
        return null;
    }

    /**
     * True when every pin among [items], one at least, has the same pinner and that pinner is one of
     * [matches]: the person's own profile or board, which you opened yourself. Never throws.
     */
    static boolean ownPage(List<?> items, List<Match> matches) {
        try {
            Object owner = null;
            Person ownerKey = null;
            for (Object item : items) {
                if (item == null) continue;
                Map<String, Field> fields = ModelFields.of(item.getClass());
                if (!PinWords.isPin(fields)) continue;
                Object pinner = ModelFields.read(fields, item, YourPins.PINNER);
                Person person = person(pinner);
                if (person == null) return false;
                if (ownerKey == null) {
                    ownerKey = person;
                    owner = pinner;
                } else if (!ownerKey.same(person)) {
                    return false;
                }
            }
            if (owner == null) return false;
            for (Match match : matches) {
                if (match.is(owner)) return true;
            }
            return false;
        } catch (Throwable t) {
            return false;
        }
    }

    /** How many people are known as blocked. */
    public static synchronized int remembered() {
        SharedPreferences store = store();
        return store == null ? 0 : people(store).size();
    }

    /** Forgets everyone known as blocked, and says how many there were. */
    public static synchronized int forget() {
        SharedPreferences store = store();
        if (store == null) return 0;
        List<Person> gone = people(store);
        if (gone.isEmpty()) return 0;
        forgotten = new ArrayList<>(gone);
        LISTING.clear();
        listing = false;
        store.edit().putString(PEOPLE, "").apply();
        return gone.size();
    }

    /** How many people the last Forget took that can still come back. */
    public static synchronized int forgotten() {
        return forgotten == null ? 0 : forgotten.size();
    }

    /** Puts back who the last Forget took, behind anyone learned since, and says how many came back. */
    public static synchronized int bringBack() {
        List<Person> back = forgotten;
        forgotten = null;
        SharedPreferences store = store();
        if (back == null || store == null) return 0;
        List<Person> since = people(store);
        List<Person> next = new ArrayList<>(back);
        appendMerged(next, since);
        write(store, next);
        return back.size();
    }

    /** Appends [since] to [into], each merged with and in place of anyone it already holds. */
    private static void appendMerged(List<Person> into, List<Person> since) {
        for (Person person : since) {
            Person merged = person;
            for (Iterator<Person> known = into.iterator(); known.hasNext(); ) {
                Person old = known.next();
                if (old.same(merged)) {
                    merged = merged.with(old);
                    known.remove();
                }
            }
            into.add(merged);
        }
    }

    /** Who's known, oldest first, for tests. */
    static synchronized List<Person> peopleForTests() {
        SharedPreferences store = store();
        return store == null ? Collections.emptyList() : people(store);
    }

    static synchronized void clearForTests() {
        SharedPreferences store = store();
        if (store != null) store.edit().clear().commit();
        readFrom = "";
        read = Collections.emptyList();
        matchOf = null;
        forgotten = null;
        LISTING.clear();
        listing = false;
        listedAt = 0;
    }
}
