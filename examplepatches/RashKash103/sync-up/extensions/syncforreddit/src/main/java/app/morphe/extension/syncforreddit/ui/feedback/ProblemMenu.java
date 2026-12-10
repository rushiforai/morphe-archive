package app.morphe.extension.syncforreddit.ui.feedback;

import android.app.Activity;

import androidx.annotation.Nullable;

import com.laurencedawson.reddit_sync.ui.fragment_dialogs.bottom.material_dialogs.base.AbstractSelectionDialogBottomSheet;

import java.lang.reflect.Field;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.ResourceType;
import app.morphe.extension.shared.ResourceUtils;
import app.morphe.extension.syncforreddit.settings.SyncUpSettings;

/**
 * The way in to a report from one of Sync's list menus.
 *
 * <p>Unlike the post menu, which is a layout of rows a view can be appended to, these are lists:
 * each entry is an object handed to the sheet, and a tap comes back as that object. So the entry
 * is registered the way Sync registers its own and the tap is answered before Sync sees it,
 * rather than carrying a listener of its own.
 *
 * <p>The entry is appended, so it reads as the last thing in the menu rather than as one of the
 * things the menu is for.
 *
 * @noinspection unused
 */
public final class ProblemMenu {
    /**
     * What the entry says.
     *
     * <p>The same words as the post menu's row, deliberately: it is the same thing in a
     * different menu. It must stay distinct from anything {@link Problems.Area} offers and from
     * Sync's own <i>Report</i>, which sits in these menus and sends a comment to the
     * subreddit's moderators.
     */
    private static final String SAYS = "Report a Sync problem";

    /** Turned off by a reader who would rather the menus stayed as they were. */
    private static final String IN_MENUS = "sync_up_report_in_menus";

    /** A real vector that follows the theme, rather than one the shrinker left as a stub. */
    private static final String ICON = "outline_report_24";

    private static final String FALLBACK_ICON = "outline_info_24";

    /** What Sync itself puts in front of a comment's own address. */
    private static final String REDDIT = "https://www.reddit.com";

    private ProblemMenu() {}

    /**
     * What the sheet now on the screen is about.
     *
     * <p>Held rather than worked out again when the entry is tapped. The sheet's class is what
     * decides, and its name is the minifier's — the patch knows it and the extension cannot, so
     * the patch says which area it is as it adds the entry. One sheet is up at a time, and ours
     * is the only thing that writes these.
     */
    @Nullable
    private static volatile Problems.Area about;

    @Nullable
    private static volatile String link;

    /**
     * Called where one of Sync's list menus has finished putting its own entries together.
     *
     * @param area Which of the lists to offer, named as {@link Problems.Area} names it.
     */
    public static void addToSheet(Object sheet, String area) {
        // A menu missing an entry is a far better outcome than a menu that will not open.
        try {
            if (!(sheet instanceof AbstractSelectionDialogBottomSheet)
                    || !SyncUpSettings.flag(IN_MENUS, true)) {
                return;
            }

            about = Problems.Area.valueOf(area);
            link = linkOf(sheet);

            int icon = ResourceUtils.getIdentifier(ResourceType.DRAWABLE, ICON);
            if (icon == 0) {
                icon = ResourceUtils.getIdentifier(ResourceType.DRAWABLE, FALLBACK_ICON);
            }

            ((AbstractSelectionDialogBottomSheet) sheet).t4(
                    new AbstractSelectionDialogBottomSheet.h(icon, SAYS));
            Logger.printDebug(() -> "problem: added the entry to the " + area + " menu");
        } catch (Throwable ex) {
            Logger.printInfo(() -> "problem: could not add the menu entry: " + ex);
        }
    }

    /**
     * Called where one of those menus is told which of its entries was tapped.
     *
     * @return Whether it was ours, in which case the app must do nothing more with it.
     */
    public static boolean tapped(Object sheet, Object entry) {
        try {
            if (!(entry instanceof AbstractSelectionDialogBottomSheet.h)
                    || !SAYS.equals(((AbstractSelectionDialogBottomSheet.h) entry).b())) {
                return false;
            }

            Problems.Area area = about;
            if (area == null) {
                return false;
            }

            Activity where = Problems.activityOf(sheet);
            if (where == null) {
                Logger.printInfo(() -> "problem: the menu has no activity to ask from");
                return false;
            }

            String pointsAt = link;
            ((AbstractSelectionDialogBottomSheet) sheet).x3();
            Problems.offerHere(where, area, pointsAt);
            return true;
        } catch (Throwable ex) {
            Logger.printInfo(() -> "problem: could not offer the list: " + ex);
            return false;
        }
    }

    /**
     * @return The address of the thing the menu is about, or null where it holds none.
     *
     *         <p>Read off the model by its type: the field's name is the minifier's and changes
     *         with every build of the app. A comment's menu holds one; the subreddit menu holds
     *         nothing of the sort, and is left pointing at nothing rather than at a guess.
     */
    @Nullable
    private static String linkOf(Object sheet) throws Exception {
        for (Field each : sheet.getClass().getDeclaredFields()) {
            if (!xa.d.class.isAssignableFrom(each.getType())) {
                continue;
            }
            each.setAccessible(true);
            xa.d what = (xa.d) each.get(sheet);
            if (what == null) {
                return null;
            }
            String under = what.u0();
            return under == null || under.isEmpty() ? null : REDDIT + under;
        }
        return null;
    }
}
