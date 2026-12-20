package app.variablenine.archive.core;

import android.content.Context;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Plays the app's sort menu for tests: entries made the way the app makes them, and the
 * two calls the patch adds to the app.
 */
public final class SortMenuTesting {

    /** The id of the text "Removed" in the app these tests play, and of the picture that goes with it. */
    public static final int REMOVED_LABEL = 7003;
    public static final int REMOVED_ICON = 7004;

    private SortMenuTesting() {
    }

    /** Whether a span of time goes with an order. The app has a class of its own for it. */
    public static final class Span {
        @Override
        public String toString() {
            return "TimeFrameNotRequired";
        }
    }

    /** An entry of the menu, as the app has it: names that mean nothing, and what it says of itself. */
    public static final class Option {
        public final Integer a;
        public final int b;
        public final Object c;
        public final Span d;
        public final Integer e;

        public Option(Integer icon, int label, Object order, Span span, Integer clickAction) {
            this.a = icon;
            this.b = label;
            this.c = order;
            this.d = span;
            this.e = clickAction;
        }

        @Override
        public boolean equals(Object other) {
            if (!(other instanceof Option)) return false;
            Option o = (Option) other;
            return String.valueOf(a).equals(String.valueOf(o.a)) && b == o.b && c.equals(o.c) && d == o.d
                    && String.valueOf(e).equals(String.valueOf(o.e));
        }

        @Override
        public int hashCode() {
            return b;
        }

        @Override
        public String toString() {
            return "SortOption(iconAttrResId=" + a + ", labelResId=" + b + ", sortType=" + c
                    + ", timeFrameContext=" + d + ", clickAction=" + e + ")";
        }
    }

    private static final Span SPAN = new Span();

    public static Option option(String order, int number) {
        return new Option(100 + number, 200 + number, order, SPAN, 300 + number);
    }

    /** The menu of a community: it is the one that offers "Best". */
    public static List<Object> communityMenu() {
        return new ArrayList<Object>(Arrays.asList(option("best", 0), option("hot", 1), option("new", 2),
                option("top", 3), option("controversial", 4), option("rising", 5)));
    }

    /** The menu of a profile's posts. */
    public static List<Object> profileMenu() {
        return new ArrayList<Object>(Arrays.asList(option("hot", 1), option("new", 2), option("top", 3),
                option("controversial", 4)));
    }

    /** As in an app that has the word and the picture. */
    public static void appHasTheWord() {
        SortMenu.names = new SortMenu.Names() {
            @Override
            public int label(Context context, int like) {
                return REMOVED_LABEL;
            }

            @Override
            public Integer icon(Context context, Integer like) {
                return REMOVED_ICON;
            }
        };
    }

    /** Somebody opens a community's sort menu and chooses "Removed". */
    public static void chooseRemoved() {
        appHasTheWord();
        List<Object> menu = communityMenu();
        SortMenu.opened(null, menu);
        if (menu.size() != 7) throw new AssertionError("no entry was added: " + menu);
        SortMenu.chosen(menu.get(3));
    }

    /** Somebody opens it and chooses the order named. */
    public static void choose(String order) {
        appHasTheWord();
        List<Object> menu = communityMenu();
        SortMenu.opened(null, menu);
        for (Object entry : menu) {
            Option option = (Option) entry;
            if (option.c.equals(order) && option.b != REMOVED_LABEL) {
                SortMenu.chosen(option);
                return;
            }
        }
        throw new AssertionError("no entry " + order);
    }

    /** A choice waits this long for its request. */
    public static void choicesStayFresh(long nanos) {
        SortMenu.freshNs = nanos;
    }

    public static void restore() {
        SortMenu.reset();
    }
}
