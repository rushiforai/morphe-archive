/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import app.hushtelegram.extension.shared.L10n;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

/**
 * Who shows up in a picture with Hide names and photos on (#130), and what each of them is called
 * there: Me for the account, Person 1, Person 2 and so on for everyone else, in the order they're
 * asked for. The same person keeps one number wherever they turn up.
 */
final class ScreenshotPeople {
    /** Fewest letters a name cut short has to keep before it counts, for someone the row isn't about. */
    private static final int SHORTEST_CUT = 3;
    private static final char DOTS = 0x2026;
    /** What a layout puts after the dots, one for every letter it left out. */
    private static final char FILLER = 0xFEFF;

    static final class Person {
        private long id;
        /** 0 for the account. */
        final int number;
        private final List<String> names = new ArrayList<>();

        private Person(long id, int number) {
            this.id = id;
            this.number = number;
        }

        String label() {
            return number == 0 ? L10n.t("Me") : L10n.f("Person %1$d", number);
        }

        void alsoCalled(CharSequence name) {
            String flat = flat(name).trim();
            if (!flat.isEmpty() && !names.contains(flat)) names.add(flat);
        }

        private boolean called(CharSequence name) {
            return names.contains(flat(name).trim());
        }
    }

    /** A place in a text that names someone, and what goes there instead. */
    static final class Edit {
        final int start;
        final int end;
        final Person person;

        Edit(int start, int end, Person person) {
            this.start = start;
            this.end = end;
            this.person = person;
        }
    }

    private final long self;
    private final Person me;
    private final List<Person> everyone = new ArrayList<>();
    private int last;

    ScreenshotPeople(long self) {
        this.self = self;
        me = new Person(self, 0);
        everyone.add(me);
    }

    /**
     * The person with this ID and name, given the next number when they're new. A sender who hides
     * their account in forwards has a name and no ID, and is taken for the person of that name.
     * Null when neither is known.
     */
    Person person(long id, CharSequence name, boolean own) {
        if (own || (id != 0 && id == self)) {
            me.alsoCalled(name);
            return me;
        }
        Person known = known(id, name);
        if (known == null) {
            if (id == 0 && flat(name).trim().isEmpty()) return null;
            known = new Person(id, ++last);
            everyone.add(known);
        }
        if (known.id == 0) known.id = id;
        known.alsoCalled(name);
        return known;
    }

    private Person known(long id, CharSequence name) {
        if (id != 0) for (Person each : everyone) if (each.id == id) return each;
        for (Person each : everyone) if ((id == 0 || each.id == 0) && each.called(name)) return each;
        return null;
    }

    /** Someone the picture names in a way nothing else explains. */
    Person stranger(CharSequence name) {
        Person known = known(0, name);
        return known != null ? known : person(0, name, false);
    }

    /**
     * Where [text], a line the message row lays out itself, names someone. [here] are the people the
     * row is about, whose names count wherever they stand on their own and however short they're
     * cut. Anyone else's count when the name is several words or the whole text. [quoted] is the
     * text of the message this one replies to, whose first line isn't searched here.
     */
    List<Edit> edits(CharSequence text, Collection<Person> here, CharSequence quoted) {
        String flat = flat(text);
        int end = length(flat);
        if (end == 0) return Collections.emptyList();
        List<Named> names = names(here);
        for (Named each : names) {
            if (flat.substring(0, end).trim().equals(each.name)) return Collections.singletonList(new Edit(0, text.length(), each.person));
        }
        if (flat.charAt(end - 1) == DOTS) {
            Named cut = cut(flat, 0, end - 1, names);
            if (cut != null) return Collections.singletonList(new Edit(0, text.length(), cut.person));
        }
        if (quoted != null && flat(quoted).trim().startsWith(flat.substring(0, flat.charAt(end - 1) == DOTS ? end - 1 : end).trim())) {
            return Collections.emptyList();
        }
        List<Edit> found = new ArrayList<>();
        for (Named each : names) {
            if (!each.here && !severalWords(each.name)) continue;
            for (int at = flat.indexOf(each.name); at >= 0; at = flat.indexOf(each.name, at + 1)) {
                int after = at + each.name.length();
                if (free(found, flat, at, after)) found.add(new Edit(at, after, each.person));
            }
        }
        for (int dots = flat.indexOf(DOTS); dots >= 0; dots = flat.indexOf(DOTS, dots + 1)) {
            for (int from = Math.max(0, dots - longest(names)); from < dots; from++) {
                Named cut = cut(flat, from, dots, names);
                if (cut == null || !free(found, flat, from, dots)) continue;
                // The dots go with the name they cut, and so does what stands in for the missing letters.
                int after = dots + 1;
                while (after < flat.length() && flat.charAt(after) == FILLER) after++;
                found.add(new Edit(from, after, cut.person));
                break;
            }
        }
        Collections.sort(found, (a, b) -> Integer.compare(a.start, b.start));
        return found;
    }

    /** Where a message's own text names someone by a name of several words, or is nothing but a name. */
    List<int[]> mentions(CharSequence text) {
        List<int[]> found = new ArrayList<>();
        for (Edit edit : edits(text, Collections.<Person>emptyList(), null)) found.add(new int[] {edit.start, edit.end});
        return found;
    }

    private static boolean free(List<Edit> found, String text, int start, int end) {
        if (!ContactMarks.alone(text, start, end)) return false;
        for (Edit each : found) if (start < each.end && end > each.start) return false;
        return true;
    }

    /** The name [text] holds the start of between [from] and [to], or null. */
    private static Named cut(String text, int from, int to, List<Named> names) {
        String part = text.substring(from, to);
        if (part.trim().isEmpty()) return null;
        for (Named each : names) {
            if (each.name.startsWith(part) && (each.here || part.trim().length() >= SHORTEST_CUT)) return each;
        }
        return null;
    }

    private static int longest(List<Named> names) {
        int longest = 0;
        for (Named each : names) longest = Math.max(longest, each.name.length());
        return longest;
    }

    private static final class Named {
        final String name;
        final Person person;
        final boolean here;

        Named(String name, Person person, boolean here) {
            this.name = name;
            this.person = person;
            this.here = here;
        }
    }

    /** Every name, the row's own people ahead of the rest and longer ones ahead of shorter ones. */
    private List<Named> names(Collection<Person> here) {
        List<Named> names = new ArrayList<>();
        for (Person person : everyone) {
            for (String name : person.names) names.add(new Named(name, person, here.contains(person)));
        }
        Collections.sort(names, (a, b) -> a.here != b.here ? (a.here ? -1 : 1) : Integer.compare(b.name.length(), a.name.length()));
        return names;
    }

    private static boolean severalWords(String name) {
        return name.indexOf(' ') > 0;
    }

    /** [text] letter for letter, with line breaks and direction marks as spaces, the way Telegram writes a name in a row. */
    static String flat(CharSequence text) {
        if (text == null) return "";
        StringBuilder out = new StringBuilder(text.length());
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            out.append(c == '\n' || c == 0x200E || c == 0x200F ? ' ' : c);
        }
        return out.toString();
    }

    /** [flat] without the filler and spaces a layout leaves at its end. */
    private static int length(String flat) {
        int end = flat.length();
        while (end > 0 && (flat.charAt(end - 1) == FILLER || flat.charAt(end - 1) == ' ')) end--;
        return end;
    }
}
