package app.morphe.extension.syncforreddit.ui.style;

import android.app.Dialog;
import android.view.View;

import androidx.annotation.Nullable;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.syncforreddit.ui.expressive.ExpressiveSheets;
import app.morphe.extension.syncforreddit.ui.expressive.Fab;
import app.morphe.extension.syncforreddit.ui.glass.GlassConfig;
import app.morphe.extension.syncforreddit.ui.glass.GlassDialogs;
import app.morphe.extension.syncforreddit.ui.glass.GlassLook;
import app.morphe.extension.syncforreddit.ui.glass.GlassSheets;
import app.morphe.extension.syncforreddit.ui.glass.GlassVotes;

/**
 * Where the hooks every style shares arrive: each of Sync's sheets, each dialog, the floating
 * button as Sync colors it, and a vote arrow as Sync colors it. Each style is asked in turn, and
 * each answers only where it is in the build and chosen, so a style that is not applied costs a
 * check and nothing else. Expressive is asked first and says whether it took the window, so
 * Glass stands back where it did.
 *
 * @noinspection unused
 */
public final class Styles {
    private Styles() {}

    /**
     * Whether Glass is in the build and chosen. Asked here rather than left to Glass, since some
     * of its parts read only the stored choice, which a build without Glass can still hold.
     */
    private static boolean glass() {
        try {
            return GlassConfig.styled();
        } catch (Throwable ex) {
            return false;
        }
    }

    /** Called as one of Sync's sheets is given its view. */
    public static void sheet(Object fragment, @Nullable View view) {
        try {
            // Whatever the style, and whether the list is a sheet or a dropdown.
            app.morphe.extension.syncforreddit.ui.flair.FlairEmoji.watch(fragment, view);
        } catch (Throwable ex) {
            Logger.printInfo(() -> "style: could not watch a flair list: " + ex);
        }
        try {
            if (ExpressiveSheets.sheet(fragment, view)) return;
        } catch (Throwable ex) {
            Logger.printInfo(() -> "style: Expressive could not take a sheet: " + ex);
        }
        if (glass()) GlassSheets.sheet(fragment, view);
    }

    /** Called as one of Sync's dialogs, or one of ours, is made. */
    public static void dialog(@Nullable Dialog dialog) {
        try {
            if (ExpressiveSheets.dialog(dialog)) return;
        } catch (Throwable ex) {
            Logger.printInfo(() -> "style: Expressive could not take a dialog: " + ex);
        }
        if (glass()) GlassDialogs.dress(dialog);
    }

    /** Called as the preview a picture opens when held in a feed is made. */
    public static void peek(@Nullable Dialog dialog) {
        try {
            app.morphe.extension.syncforreddit.ui.expressive.ExpressiveSheets.peekDialog(dialog);
        } catch (Throwable ex) {
            Logger.printInfo(() -> "style: Expressive could not take a preview: " + ex);
        }
    }

    /** Called as Sync colors its floating button. */
    public static void fab(View button) {
        try {
            if (Fab.colored(button)) return;
        } catch (Throwable ex) {
            Logger.printInfo(() -> "style: Expressive could not color the button: " + ex);
        }
        if (glass()) GlassLook.fab(button);
    }

    /**
     * Called as Sync's coordinator colors, or fades, the band it draws under the status bar and
     * behind the toolbar once the page has scrolled under it.
     */
    public static void statusBand(View coordinator) {
        try {
            app.morphe.extension.syncforreddit.ui.expressive.ExpressiveLook.statusBand(coordinator);
        } catch (Throwable ex) {
            Logger.printInfo(() -> "style: Expressive could not color the status band: " + ex);
        }
    }

    /**
     * Called as one of Sync's writing screens is given its view: a window of its own, which the
     * watching of screens does not reach.
     */
    public static void composer(Object fragment, View view) {
        GlassSheets.composer(fragment, view);
        try {
            app.morphe.extension.syncforreddit.ui.expressive.Composer.window(view);
        } catch (Throwable ex) {
            Logger.printInfo(() -> "style: Expressive could not dress a writing screen: " + ex);
        }
    }

    /**
     * Called as the account switcher, a dialog of its own rather than one of Sync's sheets,
     * builds its view.
     */
    public static void accounts(Object fragment, View view) {
        try {
            if (app.morphe.extension.syncforreddit.ui.expressive.ExpressiveSheets.accounts(view)) {
                return;
            }
        } catch (Throwable ex) {
            Logger.printInfo(() -> "style: Expressive could not dress the accounts: " + ex);
        }
        GlassSheets.dialog(fragment, view);
    }

    /** Called as Sync colors a vote arrow for a vote, or for none. */
    public static void voteColored(View button, boolean on) {
        GlassVotes.colored(button, on);
    }

    /**
     * Whether a comment's own fill is made clear: on glass, which draws a pane per thread behind
     * the comments, and in Expressive, which draws a segment per comment there instead.
     */
    private static boolean clearsComments() {
        try {
            if (GlassLook.clearsComments()) return true;
        } catch (Throwable ex) {
            // Glass is not in the build.
        }
        try {
            return app.morphe.extension.syncforreddit.ui.expressive.Threads.clearsTheFill();
        } catch (Throwable ex) {
            return false;
        }
    }

    /** Stands in for the card color Sync fills a comment with as it draws it. */
    public static int commentFill() {
        int sync = gb.i.f();
        return clearsComments() ? sync & 0x00FFFFFF : sync;
    }

    /** The same for the bands Sync shades a reply's indent with. */
    public static int commentBand(int sync) {
        return clearsComments() ? sync & 0x00FFFFFF : sync;
    }

    /** Called once Sync has padded a comment's row for its depth and its Padding style. */
    public static void commentPadded(View row) {
        try {
            app.morphe.extension.syncforreddit.ui.expressive.Threads.padded(row);
        } catch (Throwable ex) {
            // Expressive is not in the build.
        }
    }

    /** Called as Sync starts drawing a comment's indent, with the comment's row. */
    public static void commentDrawing(android.graphics.Canvas canvas, View row) {
        try {
            app.morphe.extension.syncforreddit.ui.expressive.Threads.drawing(row);
        } catch (Throwable ex) {
            // Expressive is not in the build.
        }
    }

    /** Called as Sync finishes drawing a comment's indent. */
    public static void commentDrawn(android.graphics.Canvas canvas) {
        try {
            app.morphe.extension.syncforreddit.ui.expressive.Threads.drawing(null);
        } catch (Throwable ex) {
            // Expressive is not in the build.
        }
    }

    /**
     * Stands in for the rectangle Sync draws over the whole of a comment that is highlighted,
     * as one is while its actions are open. Expressive draws it in the comment's segment instead,
     * so it does not run square across the group's rounded edges and the gaps between them.
     */
    public static void commentHighlight(android.graphics.Canvas canvas, float left, float top,
                                        float right, float bottom,
                                        android.graphics.Paint paint, View row) {
        try {
            if (app.morphe.extension.syncforreddit.ui.expressive.Threads.highlight(
                    canvas, paint, row)) {
                return;
            }
        } catch (Throwable ex) {
            Logger.printInfo(() -> "style: could not draw a comment's highlight: " + ex);
        }
        canvas.drawRect(left, top, right, bottom, paint);
    }
}
