package app.morphe.extension.syncforreddit.settings;

import android.app.Activity;
import android.graphics.drawable.Drawable;

import androidx.annotation.Nullable;

import java.util.List;

import app.morphe.extension.shared.Logger;

/**
 * Choosing a set of buttons: which are shown, and in what order.
 *
 * <p>The buttons shown come first, each with a switch and a handle to drag it by, in the order
 * they stand in. Every other button that could be shown is listed beneath them with its switch
 * off. Turning one on puts it at the end of those shown; turning one off takes it down among the
 * rest. Where the set has a limit, the rest cannot be turned on once it is full, and the heading
 * says why. It is drawn as the Customize actions sheet on More actions is, by
 * {@link app.morphe.extension.syncforreddit.ui.expressive.ButtonsSheet}.
 */
public final class ButtonsEditor {
    private ButtonsEditor() {}

    /** One button that could be shown. */
    public static final class Choice {
        final String key;
        final String name;
        @Nullable final Drawable icon;
        @Nullable String note;
        boolean counts = true;

        public Choice(String key, String name, @Nullable Drawable icon) {
            this.key = key;
            this.name = name;
            this.icon = icon;
        }

        public String key() { return key; }
        public String name() { return name; }
        @Nullable public Drawable icon() { return icon; }
        @Nullable public String note() { return note; }
        public boolean counts() { return counts; }

        /** A few words under the name, such as where the button only appears. */
        public Choice note(@Nullable String words) {
            note = words;
            return this;
        }

        /** Shown without counting towards the set's limit. */
        public Choice free() {
            counts = false;
            return this;
        }
    }

    /** What the editor says, and the limits it keeps to. */
    public static final class Spec {
        String title = "Buttons";
        String note = "";
        String first = "First";
        String last = "Last";
        int most = Integer.MAX_VALUE;
        int least = 0;
        String full = "";
        @Nullable String repeatable;
        String adding = "";

        public String title() { return title; }
        public String note() { return note; }
        public String first() { return first; }
        public String last() { return last; }
        public int most() { return most; }
        public int least() { return least; }
        public String full() { return full; }

        public Spec title(String words) { title = words; return this; }
        public Spec note(String words) { note = words; return this; }

        /** What the two ends of the list of buttons shown stand for, such as "Left end". */
        public Spec ends(String first, String last) {
            this.first = first;
            this.last = last;
            return this;
        }

        /**
         * @param most How many buttons that count can be shown at once.
         * @param full Said once that many are shown, such as "The bar holds five buttons".
         */
        public Spec most(int most, String full) {
            this.most = most;
            this.full = full;
            return this;
        }

        /** How many buttons that count must stay shown. */
        public Spec least(int least) { this.least = least; return this; }

        @Nullable public String repeatable() { return repeatable; }
        public String adding() { return adding; }

        /**
         * One entry that may stand in the list any number of times, such as a divider: it is
         * added with a button under the list and taken out with its own ×, rather than turned
         * on and off, and is drawn as a thin row. It must also be among the choices.
         *
         * @param key    Its key, repeated in the list handed back once for each.
         * @param adding The words on the button that adds one, such as "Add a divider".
         */
        public Spec repeatable(String key, String adding) {
            this.repeatable = key;
            this.adding = adding;
            return this;
        }
    }

    /** Hands back the buttons chosen, in order. */
    public interface Saved {
        void save(List<String> shown);
    }

    /**
     * @param all      Every button that could be shown, in the order the rest are listed in.
     * @param shown    The keys of the buttons shown now, in order.
     * @param defaults The keys Reset puts back, in order.
     */
    public static void show(Activity activity, Spec spec, List<Choice> all, List<String> shown,
            List<String> defaults, Saved saved) {
        try {
            app.morphe.extension.syncforreddit.ui.expressive.ButtonsSheet.show(activity, spec,
                    all, shown, defaults, saved);
        } catch (Throwable ex) {
            Logger.printInfo(() -> "buttons: could not open the editor: " + ex);
        }
    }
}
