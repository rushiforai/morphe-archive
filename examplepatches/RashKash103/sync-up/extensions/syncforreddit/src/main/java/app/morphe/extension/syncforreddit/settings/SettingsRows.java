package app.morphe.extension.syncforreddit.settings;

import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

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
            } catch (Exception ex) {
                Logger.printInfo(() -> "Could not place a settings row's icon: " + ex);
            }
        });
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
