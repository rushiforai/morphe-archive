package app.morphe.extension.syncforreddit.settings;

import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.preference.Preference;
import androidx.preference.h;

import java.util.Map;
import java.util.WeakHashMap;

import app.morphe.extension.shared.Logger;

/**
 * Makes a settings row that cannot be used look like it.
 *
 * <p>Sync draws its own rows, and sets the colour of the title and the line under it every time
 * it does, whatever state the row is in. A row turned off therefore stopped answering a tap and
 * greyed its switch, while its words went on looking like words that could be tapped.
 *
 * <p>Fading the whole row says it once, for every kind of row at once, and leaves the drawing of
 * each kind alone.
 *
 * @noinspection unused
 */
public final class SettingsRows {
    /** How much of a row is left showing when it cannot be used. */
    private static final float FADED = 0.4f;

    private SettingsRows() {}

    /**
     * The rows of ours that sit among Sync's own navigation rows, which have to be lined up
     * with them.
     *
     * <p>Held weakly and by identity rather than by key: a row goes away with the screen it
     * belongs to, and asking a `Preference` its key means naming another member the minifier
     * has renamed. Only the main settings screen has this problem anyway — everywhere else a
     * row of ours is a `SyncPreference` among `SyncPreference`s, which draw their icons alike.
     */
    private static final Map<Preference, Boolean> BESIDE_SYNCS_OWN = new WeakHashMap<>();

    /**
     * Says that this row sits among Sync's own navigation rows, so its icon is placed where
     * theirs are each time it is drawn.
     */
    public static void alignWithSyncsOwn(Preference row) {
        BESIDE_SYNCS_OWN.put(row, Boolean.TRUE);
    }

    /**
     * Where Sync puts the middle of a navigation row's icon, read off `preference_root.xml`:
     * an icon column 56dp wide with 16dp of padding in front of it, so the middle lands at 36dp.
     */
    private static final float SYNCS_OWN_ICON_CENTRE = 36f;

    /** Called as a row is drawn, after it has drawn itself. */
    public static void drawEnabled(Preference row, h holder) {
        try {
            holder.itemView.setAlpha(row.I() ? 1f : FADED);
        } catch (Exception ex) {
            Logger.printInfo(() -> "Could not fade a settings row: " + ex);
        }
        try {
            showTheLock(row, holder.itemView);
        } catch (Exception ex) {
            Logger.printInfo(() -> "Could not show a style's lock on a row: " + ex);
        }
        try {
            if (BESIDE_SYNCS_OWN.containsKey(row)) {
                lineTheIconUp(holder.itemView);
            }
        } catch (Exception ex) {
            Logger.printInfo(() -> "Could not line a settings row's icon up: " + ex);
        }
        // While the screen is being recorded, nothing private is drawn on a row: every kind of
        // row passes through here as it draws, which is what makes this the one place to ask.
        app.morphe.extension.syncforreddit.ui.feedback.record.OnScreen.row(holder.itemView);
    }

    /** The rows a style's lock turned off, so only those are turned on again. */
    private static final Map<Preference, Boolean> LOCKED = new WeakHashMap<>();

    /**
     * Whether a row is one of the settings search's results, which carries the key of the row it
     * leads to and is answered by the search's own listener, {@code pa.o1$c}. A result must go on
     * leading to a row a style holds, where the row says why it cannot be changed.
     */
    private static boolean isSearchResult(Preference row) {
        for (Class<?> type = row.getClass(); type != null; type = type.getSuperclass()) {
            for (java.lang.reflect.Field field : type.getDeclaredFields()) {
                if (field.getType() != Preference.d.class) continue;
                try {
                    field.setAccessible(true);
                    Object listening = field.get(row);
                    if (listening != null && listening.getClass().getName().equals("pa.o1$c")) {
                        return true;
                    }
                } catch (Throwable ignored) {
                    // Not readable; taken as an ordinary row.
                }
            }
        }
        return false;
    }

    /**
     * A row whose setting a style is holding is turned off, drawn faded, and says which style
     * holds it: what it shows is not what is read while the style is chosen.
     */
    private static void showTheLock(Preference row, View itemView) {
        String style = isSearchResult(row) ? null : StyleLocks.holder(row.r());
        if (style == null) {
            if (LOCKED.remove(row) != null) row.q0(true);
            return;
        }
        boolean first = LOCKED.put(row, Boolean.TRUE) == null;
        itemView.setAlpha(FADED);
        // Turning the row off is not enough on its own: a row of ours with a tap handler of its
        // own still had it run, so the font and the icon set both opened their pickers while
        // locked. The tap is taken off the drawn row too, for every row at once; Sync's binding
        // gives it back the next time the row is drawn, which is how lifting the lock restores it.
        // Posted: this runs at the start of the row's binding, and androidx sets the tap after.
        itemView.post(() -> {
            if (!LOCKED.containsKey(row) || StyleLocks.holder(row.r()) == null) return;
            itemView.setOnClickListener(null);
            itemView.setClickable(false);
            showTheValueHeld(row, itemView);
        });
        if (!first && !row.I()) return;
        // Once per row: each of these has the row drawn again, which comes back through here.
        // Some rows write their own summary as their screen loads, so the note is set on the row
        // rather than on what it has drawn. A screen opened afresh after the lock is lifted
        // writes its own again.
        if (first) {
            row.D0("Set by the " + style + " style. Turn off Use the style's choices on its page "
                    + "to change it");
        }
        if (row.I()) row.q0(false);
    }

    /**
     * A locked switch shows what the style holds it at, not what is stored: Menus as dropdowns
     * stored off read as off while Expressive was dropping every menu down. The library's own
     * listener on the switch is taken off first, since it saves on every change, and would have
     * written the style's value into the reader's own setting; the next binding puts it back,
     * which is also how the reader's own value is shown again once the lock is lifted.
     */
    private static void showTheValueHeld(Preference row, View itemView) {
        Object held = StyleLocks.locked(row.r());
        if (!(held instanceof Boolean)) return;
        android.widget.CompoundButton widget = switchIn(itemView);
        if (widget == null || widget.isChecked() == (Boolean) held) return;
        widget.setOnCheckedChangeListener(null);
        widget.setChecked((Boolean) held);
    }

    @androidx.annotation.Nullable
    private static android.widget.CompoundButton switchIn(View view) {
        if (view instanceof android.widget.CompoundButton) {
            return (android.widget.CompoundButton) view;
        }
        if (view instanceof android.view.ViewGroup) {
            android.view.ViewGroup group = (android.view.ViewGroup) view;
            for (int at = 0; at < group.getChildCount(); at++) {
                android.widget.CompoundButton found = switchIn(group.getChildAt(at));
                if (found != null) return found;
            }
        }
        return null;
    }

    /**
     * Moves a row's icon to where Sync's own navigation rows put theirs.
     *
     * <p>Sync's rows are drawn from `preference_root.xml`, which gives the icon a column of its
     * own; a row of ours is an ordinary `SyncPreference` and so is drawn from the preference
     * library's layout, which puts the icon about eight density pixels further left. On the one
     * screen where the two sit together that reads as a row that is not quite straight.
     *
     * <p>Done by moving the icon rather than by changing the layout: nothing here can fail in a
     * way that costs more than a misplaced icon, where a layout of our own could take the whole
     * screen down.
     */
    private static void lineTheIconUp(View itemView) {
        ImageView icon = iconIn(itemView);
        if (icon == null) {
            return;
        }
        // Read after the row has been laid out, since where the icon sits is the whole question.
        icon.post(() -> {
            try {
                if (icon.getWidth() <= 0) {
                    return;
                }
                float wanted = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP,
                        SYNCS_OWN_ICON_CENTRE, icon.getResources().getDisplayMetrics());
                int[] wasAt = new int[2];
                int[] rowAt = new int[2];
                icon.getLocationInWindow(wasAt);
                itemView.getLocationInWindow(rowAt);
                // Taking the move already made back out is what makes this safe to run again,
                // which a recycled row does on every bind.
                float middle = (wasAt[0] - rowAt[0]) - icon.getTranslationX()
                        + icon.getWidth() / 2f;
                icon.setTranslationX(wanted - middle);
                lineTheWordsUp(itemView);
            } catch (Exception ex) {
                Logger.printInfo(() -> "Could not place a settings row's icon: " + ex);
            }
        });
    }

    /**
     * Moves a row's title and summary to where the rows around it start theirs. The library's
     * layout starts its words a little further right than Sync's, which on the two-pane
     * settings left the row's words visibly out of line with the rest. Read off the
     * neighbours rather than written down, since the two layouts differ by a different amount
     * depending on the width the list is given.
     */
    private static void lineTheWordsUp(View itemView) {
        TextView words = wordsIn(itemView);
        if (words == null || !(itemView.getParent() instanceof ViewGroup)) {
            return;
        }
        View block = (View) words.getParent();
        ViewGroup list = (ViewGroup) itemView.getParent();
        Map<Integer, Integer> seen = new java.util.HashMap<>();
        TextView[] like = new TextView[2];
        int[] at = new int[2];
        for (int i = 0; i < list.getChildCount(); i++) {
            View other = list.getChildAt(i);
            if (other == itemView || iconIn(other) == null) {
                continue;
            }
            TextView theirs = wordsIn(other);
            if (theirs == null || theirs.getWidth() <= 0) {
                continue;
            }
            if (like[0] == null) {
                like[0] = theirs;
                like[1] = secondWordsIn(other, theirs);
            }
            // From the row's own left edge, not the window's: rows can be moved in from the
            // sides by margins of their own (the glass look's cards are), and a neighbour
            // measured after its margin against a row measured before its own came out a
            // whole margin off.
            theirs.getLocationInWindow(at);
            int[] rowAt = new int[2];
            other.getLocationInWindow(rowAt);
            int left = at[0] - rowAt[0] - Math.round(theirs.getTranslationX());
            Integer count = seen.get(left);
            seen.put(left, count == null ? 1 : count + 1);
        }
        Integer usual = null;
        for (Map.Entry<Integer, Integer> entry : seen.entrySet()) {
            if (usual == null || entry.getValue() > seen.get(usual)) {
                usual = entry.getKey();
            }
        }
        if (usual == null) {
            return;
        }
        // In the same sizes as theirs, which Sync draws a little larger than the library does.
        TextView summary = secondWordsIn(itemView, words);
        if (words.getTextSize() != like[0].getTextSize()) {
            words.setTextSize(TypedValue.COMPLEX_UNIT_PX, like[0].getTextSize());
        }
        if (summary != null && like[1] != null
                && summary.getTextSize() != like[1].getTextSize()) {
            summary.setTextSize(TypedValue.COMPLEX_UNIT_PX, like[1].getTextSize());
        }
        words.getLocationInWindow(at);
        int[] ownAt = new int[2];
        itemView.getLocationInWindow(ownAt);
        // As with the icon, the move already made is taken out first, so a rebind is safe.
        float mine = at[0] - ownAt[0] - block.getTranslationX();
        float move = usual - mine;
        // Only a small correction: a neighbour laid out some other way is no guide at all.
        if (Math.abs(move) <= TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 24f,
                itemView.getResources().getDisplayMetrics())) {
            block.setTranslationX(move);
        }
    }

    /** @return The words a row draws after its title, its summary. */
    @Nullable
    private static TextView secondWordsIn(View row, TextView title) {
        java.util.List<TextView> all = new java.util.ArrayList<>();
        allWordsIn(row, all);
        int at = all.indexOf(title);
        return at >= 0 && at + 1 < all.size() ? all.get(at + 1) : null;
    }

    private static void allWordsIn(View view, java.util.List<TextView> into) {
        if (view instanceof TextView) {
            into.add((TextView) view);
        } else if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int at = 0; at < group.getChildCount(); at++) {
                allWordsIn(group.getChildAt(at), into);
            }
        }
    }

    /** @return The first words a row draws, its title. */
    @Nullable
    private static TextView wordsIn(View view) {
        if (view instanceof TextView) {
            return (TextView) view;
        }
        if (!(view instanceof ViewGroup)) {
            return null;
        }
        ViewGroup group = (ViewGroup) view;
        for (int at = 0; at < group.getChildCount(); at++) {
            TextView found = wordsIn(group.getChildAt(at));
            if (found != null) {
                return found;
            }
        }
        return null;
    }

    /** @return The row's own icon, found by type rather than by an id the minifier may have. */
    @Nullable
    private static ImageView iconIn(View view) {
        if (view instanceof ImageView) {
            return (ImageView) view;
        }
        if (!(view instanceof ViewGroup)) {
            return null;
        }
        ViewGroup group = (ViewGroup) view;
        for (int at = 0; at < group.getChildCount(); at++) {
            ImageView found = iconIn(group.getChildAt(at));
            if (found != null) {
                return found;
            }
        }
        return null;
    }
}
