package app.morphe.extension.syncforreddit.ui.feedback;

import android.app.Activity;

import androidx.annotation.Nullable;
import androidx.fragment.app.FragmentManager;

import com.laurencedawson.reddit_sync.ui.fragment_dialogs.bottom.material_dialogs.base.AbstractInputDialogBottomSheet;

import app.morphe.extension.shared.Logger;

/**
 * Asking the reader to describe a problem in their own words, in Sync's own sheet.
 *
 * <p>Sync has a bottom sheet for typing one thing in — a heading, a labelled field and a button —
 * and its own <i>Report</i> box is nothing more than a subclass of it that answers four
 * questions. So this is that subclass, which means the box a reader meets here is drawn by the
 * app rather than by us: the same panel, the same field, the same button, the same keyboard
 * behaviour. A dialog of our own was what this used to be, and it looked like what it was.
 *
 * <p><b>It must stay public with a public no-argument constructor.</b> Sync's sheet helper
 * reaches a sheet by {@code Class.newInstance()}, and androidx rebuilds a fragment from its
 * class name after the process has been away, so both of those are load bearing rather than
 * stylistic. {@code reportProblemPatch} checks them before it injects anything.
 *
 * @noinspection unused
 */
public final class ProblemInput extends AbstractInputDialogBottomSheet {
    /**
     * What the sheet is told, as one string, because that is all Sync's helper carries.
     *
     * <p>Kept in the sheet's own arguments rather than in a static of ours on purpose: the
     * arguments survive the process being rebuilt underneath an open sheet, and a static does
     * not. A reader who is sent away by a telephone call halfway through typing comes back to a
     * sheet that still knows what it is about.
     */
    private static final String APART = "\n";

    /** Required: a public no-argument constructor is how Sync's helper builds a sheet. */
    public ProblemInput() {}

    /** Shows it, the way Sync shows every one of its own sheets. */
    public static void show(FragmentManager manager, Problems.Area area, @Nullable String link) {
        // The helper refuses an empty string, so the area — which is never empty — leads.
        s9.g.g(ProblemInput.class, manager, area.name() + APART + (link == null ? "" : link));
    }

    /** The sheet's heading. */
    public String getTitle() {
        return "Report a Sync problem";
    }

    /** The button. It goes on to ask before anything leaves the app, so it is not *Send*. */
    public String b() {
        return "Next";
    }

    /** The field's own label. */
    public String c() {
        return "What went wrong?";
    }

    @Override
    public void F4(String typed) {
        try {
            String told = V3();
            int apart = told == null ? -1 : told.indexOf(APART);
            if (apart < 0) {
                Logger.printInfo(() -> "problem: the sheet was told nothing it could read");
                x3();
                return;
            }
            Problems.Area area = Problems.Area.valueOf(told.substring(0, apart));
            String link = told.substring(apart + APART.length());
            Activity where = Problems.activityOf(this);

            // Closed first, so that what is asked next is not put up behind it.
            x3();

            if (where == null) {
                Logger.printInfo(() -> "problem: the sheet has no activity to ask from");
                return;
            }
            Problems.inTheirOwnWords(where, area, link.isEmpty() ? null : link, typed);
        } catch (Throwable ex) {
            Logger.printInfo(() -> "problem: could not read what was typed: " + ex);
            try {
                x3();
            } catch (Throwable ignored) {
                // Already gone, which is the outcome wanted anyway.
            }
        }
    }
}
