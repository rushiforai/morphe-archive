package app.geminipatch.extension;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/** Tiny picker schema fixtures. No Android process or account needed. */
public final class VerifyVideoGroups {
    public static class Message {
        static List<?> mutableCopy(List<?> list) { return new ArrayList<>(list); }
    }
    public static final class Builder {
        private final Object instance;
        Builder(Object item) { instance = item; }
        public Object buildPartial() { return instance; }
    }
    public static final class Card {
        final String c;
        final List<String> k;
        Card(String id, String... tags) { c = id; k = Arrays.asList(tags); }
    }
    public static final class Catalog extends Message {
        int d = 1;
        final List<Card> c;
        List<Group> j = Collections.emptyList();
        Catalog(Card... cards) { c = Arrays.asList(cards); }
        public Builder toBuilder() { return new Builder(new Catalog(c.toArray(new Card[0]))); }
    }
    public static final class Group extends Message {
        static final Group a = new Group();
        String b, d;
        List<String> c = Collections.emptyList();
        public Builder toBuilder() { return new Builder(new Group()); }
    }
    private static void check(boolean ok) {
        if (!ok) throw new AssertionError("Unexpected video group result");
    }
    public static void main(String[] args) throws Exception {
        VideoText ja = new VideoText(Locale.JAPANESE);
        VideoText en = new VideoText(Locale.ENGLISH);
        Catalog original = new Catalog(new Card("a", "style", "gif", "style"),
                new Card("b", "style"), new Card("c"), new Card("d", "unknown"));
        Catalog copy = (Catalog) VideoGroups.withGroups(original, Group.class, ja);
        check(copy != original && original.j.isEmpty() && Group.a.c.isEmpty());
        check(copy.c.equals(original.c) && copy.j.size() == 3);
        check(copy.j.get(0).d.equals("all") && copy.j.get(0).b.equals("すべて"));
        check(copy.j.get(1).b.equals("スタイル") && copy.j.get(1).c.equals(Arrays.asList("a", "b")));
        check(copy.j.get(2).c.equals(Collections.singletonList("a")));
        check(VideoGroups.withGroups(copy, Group.class, en) == copy);
        original.d = 2;
        check(VideoGroups.withGroups(original, Group.class, en) == original);
        for (Catalog other : new Catalog[]{new Catalog(), new Catalog(new Card("z", "unknown")),
                new Catalog(new Card("z")), new Catalog(new Card("", "gif"))}) {
            check(VideoGroups.withGroups(other, Group.class, en) == other);
        }
        System.out.println("Video picker fallback verified");
    }
}
