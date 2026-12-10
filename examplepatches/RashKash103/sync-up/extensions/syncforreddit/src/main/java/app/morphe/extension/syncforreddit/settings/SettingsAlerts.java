package app.morphe.extension.syncforreddit.settings;

import android.app.AlertDialog;
import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.preference.Preference;
import androidx.preference.h;

import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.ResourceType;
import app.morphe.extension.shared.ResourceUtils;
import app.morphe.extension.syncforreddit.mirror.MirrorAlerts;
import app.morphe.extension.syncforreddit.redirects.RedirectAlerts;

/**
 * What is wrong, said at the top of the settings.
 *
 * <p>A patch can leave the app in a state nothing on the screen explains. The one this was
 * written for is a client certificate: it is deliberately kept out of Sync's Backup, so a copy
 * restored onto another device comes back with the instance list, the switches and no
 * certificate — and the only sign of it is that something quietly stopped working. An alert
 * says so where it will be seen without going looking, and tapping it opens the very thing that
 * fixes it.
 *
 * <p><b>Shared, not part of any one patch.</b> The rows and this code are put in by a patch of
 * its own that has no name, so it is not offered as a patch to choose; whatever needs alerts
 * depends on it and it is applied once however many of them do. Adding a source of alerts is a
 * line in {@link #whatIsWrong}: each one answers for itself whether its patch is even in this
 * copy, so a build without it simply has nothing to say.
 *
 * @noinspection unused
 */
public final class SettingsAlerts {
    /** The category the rows sit in, written into the front screen by the patch. */
    private static final String CATEGORY = "sync_up_alerts";

    /** Every row of ours is named with this in front, which is how one is recognised. */
    static final String ROW = "sync_up_alert_";

    /**
     * How many rows there are to say it with. The last one says how many more there are where
     * there are more than this, which is better than silently dropping them.
     */
    private static final int ROWS = 4;

    /** The row that opens what has been put away. Only there while something has been. */
    private static final String PUT_AWAY_ROW = "sync_up_alerts_dismissed_row";

    /** Named once, so a row can be given an icon that is actually in this copy. */
    private static final String[] ICONS = {
            "outline_report_24", "outline_report_24", "outline_info_24",
    };

    private SettingsAlerts() {}

    /** @return Whether the patch was applied at all. Overridden by the patch. */
    public static boolean isPatchIncluded() {
        // Overridden by patch.
        return false;
    }

    /**
     * @return Whether the icons named above are really in this copy's resources. Overridden by
     *         the patch, which checks each of them while it runs.
     *
     * <p>Most of the drawables the app names are not there any more — the shrinker left the
     * name and the id and replaced the drawing with a stub whose element names a class that was
     * shrunk away too, so giving a row one takes the whole screen down the moment it is drawn.
     * That is not a thing to find out on a device, and an icon is only a decoration, so where
     * either of them is a stub the rows go without.
     */
    public static boolean iconsAreThere() {
        // Overridden by patch.
        return false;
    }

    /**
     * Called as every settings screen finishes loading its rows. Only the one holding these
     * rows is the front page; every other screen is left exactly as it was.
     */
    public static void settle(pa.d screen) {
        if (screen == null || !isPatchIncluded()) {
            return;
        }
        try {
            Preference category = screen.y(CATEGORY);
            if (category == null) {
                // Some other screen of the settings. Nothing here belongs to it.
                return;
            }
            draw(screen, category);
        } catch (Exception ex) {
            Logger.printInfo(() -> "alerts: could not be put on the screen: " + ex);
        }
    }

    /** Fills the rows, and takes the whole section away where there is nothing to say. */
    private static void draw(pa.d screen, Preference category) {
        List<SettingsAlert> saying = whatIsWrong();
        Collections.sort(saying, new Comparator<SettingsAlert>() {
            @Override
            public int compare(SettingsAlert one, SettingsAlert other) {
                return one.level.ordinal() - other.level.ordinal();
            }
        });

        int putAway = AlertDismissals.listed().size();
        category.H0(!saying.isEmpty() || putAway > 0);

        for (int at = 0; at < ROWS; at++) {
            Preference row = screen.y(ROW + at);
            if (row == null) {
                continue;
            }
            if (at >= saying.size()) {
                row.H0(false);
                continue;
            }
            if (at == ROWS - 1 && saying.size() > ROWS) {
                // More than there is room for. Say how many rather than losing them.
                int more = saying.size() - ROWS + 1;
                show(row, null, SettingsAlert.Level.INFO,
                        more + " more things need attention",
                        "Open the screens below to see them.", null, screen, category);
                continue;
            }
            SettingsAlert alert = saying.get(at);
            show(row, alert.id, alert.level, alert.title, alert.summary, alert.whatToDo,
                    screen, category);
        }

        theOnesPutAway(screen, category, putAway);
    }

    /** The card that opens what has been dismissed, so that it can be brought back. */
    private static void theOnesPutAway(pa.d screen, Preference category, int putAway) {
        Preference row = screen.y(PUT_AWAY_ROW);
        if (row == null) {
            return;
        }
        row.H0(putAway > 0);
        if (putAway == 0 || !(row instanceof AlertCard)) {
            return;
        }
        ((AlertCard) row).say(null, SettingsAlert.Level.INFO, "Dismissed alerts",
                putAway == 1 ? "One is put away. Tap to bring it back."
                        : putAway + " are put away. Tap to bring them back.",
                SettingsAlerts::whatWasPutAway, () -> draw(screen, category));
    }

    private static void show(Preference row, @Nullable String id, SettingsAlert.Level level,
                             String title, String summary, @Nullable SettingsAlert.Tap whatToDo,
                             pa.d screen, Preference category) {
        if (!(row instanceof AlertCard)) {
            return;
        }
        row.H0(true);
        // Drawn again once whatever it opened has changed something, so an alert that has been
        // dealt with goes away without the screen being left and come back to.
        ((AlertCard) row).say(id, level, title, summary, whatToDo, () -> draw(screen, category));
    }

    // region Drawing a card.

    /** Sync's own ids inside {@code view_tooltip}, the layout its callouts are made of. */
    private static final String CARD = "tooltip_card";

    private static final String WORDS = "tooltip_text";

    private static final String ICON = "tooltip_icon";

    private static final String CLOSE = "tooltip_close";

    /** The gap above each card, which is what Sync's own callout asks for in the same place. */
    private static final int ABOVE_DP = 16;

    /**
     * Called as a card is drawn into a view, which happens again every time it scrolls back
     * into sight.
     *
     * <p>Coloured exactly as {@code TooltipView.onFinishInflate} colours Sync's own: the card's
     * background from {@code gb.i.m()}, no outline, and the words, the icon, and the close
     * button all in {@code gb.i.z()}. Both follow the theme and its Monet settings.
     */
    static void dress(AlertCard card, h holder) {
        try {
            View root = holder.itemView;
            View box = root.findViewById(id(CARD));
            TextView words = (TextView) root.findViewById(id(WORDS));
            ImageView icon = (ImageView) root.findViewById(id(ICON));
            ImageView close = (ImageView) root.findViewById(id(CLOSE));
            if (!(box instanceof MaterialCardView) || words == null || icon == null
                    || close == null) {
                Logger.printInfo(() -> "alerts: the card is not the one Sync draws its own in");
                return;
            }
            MaterialCardView drawn = (MaterialCardView) box;

            // As Sync's own callout on the front page asks for: the gap above, none below, so
            // that a run of them is spaced evenly.
            if (drawn.getLayoutParams() instanceof ViewGroup.MarginLayoutParams) {
                ViewGroup.MarginLayoutParams around =
                        (ViewGroup.MarginLayoutParams) drawn.getLayoutParams();
                around.topMargin = t7.f0.c(ABOVE_DP);
                around.bottomMargin = 0;
                drawn.setLayoutParams(around);
            }

            int background = gb.i.m();
            int ink = gb.i.z();
            drawn.y(background);
            drawn.N(0);
            words.setTextColor(ink);
            icon.setColorFilter(ink);
            close.setColorFilter(ink);

            // Written as Sync writes its own: the heading in the same type as the rest, and a
            // blank line between the two rather than any weight or size.
            StringBuilder said = new StringBuilder(card.title);
            if (card.summary.length() > 0) {
                said.append("\n\n").append(card.summary);
            }
            app.morphe.extension.syncforreddit.ui.feedback.record.OnScreen.setText(words, said);

            int drawing = iconsAreThere() ? ResourceUtils.getIdentifier(ResourceType.DRAWABLE,
                    ICONS[card.level.ordinal()]) : 0;
            if (drawing != 0) {
                icon.setImageResource(drawing);
            }

            SettingsAlert.Tap whatToDo = card.whatToDo;
            Runnable afterwards = card.afterwards;
            if (whatToDo != null) {
                drawn.setOnClickListener(tapped -> whatToDo.act(tapped.getContext(), afterwards));
                drawn.setClickable(true);
            } else {
                drawn.setOnClickListener(null);
                drawn.setClickable(false);
            }

            String id = card.id;
            close.setVisibility(id == null ? View.GONE : View.VISIBLE);
            close.setContentDescription("Dismiss");
            close.setOnClickListener(id == null ? null : tapped -> askAboutPuttingAway(
                    tapped.getContext(), id, String.valueOf(card.title), afterwards));
        } catch (Throwable ex) {
            // A decoration on a settings screen must never take the screen down.
            Logger.printInfo(() -> "alerts: could not draw a card: " + ex);
        }
    }

    private static int id(String name) {
        return ResourceUtils.getIdentifier(ResourceType.ID, name);
    }

    // endregion

    // region Putting one away, and getting it back.

    private static void askAboutPuttingAway(Context context, String id, String title,
                                            @Nullable Runnable afterwards) {
        app.morphe.extension.syncforreddit.ui.feedback.record.OnScreen.show(new AlertDialog.Builder(context)
                .setTitle("Dismiss this alert?")
                .setMessage("Just once brings it back the next time Sync starts. Always keeps "
                        + "it away until you bring it back from Dismissed alerts.")
                .setPositiveButton("Always", (dialog, which) -> {
                    AlertDismissals.always(id, title);
                    if (afterwards != null) {
                        afterwards.run();
                    }
                })
                .setNeutralButton("Just once", (dialog, which) -> {
                    AlertDismissals.justOnce(id);
                    if (afterwards != null) {
                        afterwards.run();
                    }
                })
                .setNegativeButton("Cancel", null)
                );
    }

    private static void whatWasPutAway(Context context, Runnable afterwards) {
        List<String[]> listed = AlertDismissals.listed();
        if (listed.isEmpty()) {
            return;
        }
        String[] titles = new String[listed.size()];
        for (int at = 0; at < listed.size(); at++) {
            titles[at] = listed.get(at)[1];
        }

        app.morphe.extension.syncforreddit.ui.feedback.record.OnScreen.show(new AlertDialog.Builder(context)
                .setTitle("Dismissed alerts")
                .setItems(titles, (dialog, which) -> {
                    AlertDismissals.bringBack(listed.get(which)[0]);
                    if (afterwards != null) {
                        afterwards.run();
                    }
                })
                .setNegativeButton("Close", null)
                .setNeutralButton("Bring back all", (dialog, which) -> {
                    for (String[] each : listed) {
                        AlertDismissals.bringBack(each[0]);
                    }
                    if (afterwards != null) {
                        afterwards.run();
                    }
                })
                );
    }

    // endregion

    /**
     * Everything worth saying, from whatever has something to say, less whatever has been put
     * away.
     *
     * <p>Each source answers for itself whether its patch is in this copy at all, so this list
     * is the whole of what adding one costs.
     */
    private static List<SettingsAlert> whatIsWrong() {
        List<SettingsAlert> saying = new ArrayList<>();
        add(saying, RedirectAlerts.whatIsWrong());
        add(saying, MirrorAlerts.whatIsWrong());
        add(saying, S3Backup.whatIsWrong());
        add(saying, RestoredWithout.whatIsWrong());

        List<SettingsAlert> shown = new ArrayList<>();
        for (SettingsAlert alert : saying) {
            if (!AlertDismissals.isDismissed(alert.id)) {
                shown.add(alert);
            }
        }
        return shown;
    }

    private static void add(List<SettingsAlert> saying, List<SettingsAlert> from) {
        try {
            if (from != null) {
                saying.addAll(from);
            }
        } catch (Exception ex) {
            // One source failing must not take the rest of the alerts down with it.
            Logger.printInfo(() -> "alerts: a source could not be asked: " + ex);
        }
    }
}
