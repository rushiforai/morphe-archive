package app.southstar21.extension.youtubemusic.settings;

import android.app.Activity;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import app.southstar21.extension.shared.settings.Fluid;
import app.southstar21.extension.shared.settings.SystemColors;
import java.util.List;

import app.southstar21.extension.youtubemusic.compat.Compatibility;
import app.southstar21.extension.shared.settings.Tr;

/**
 * The Compatibility page: Morphe Patches' settings known to break these patches. A status card
 * at the top (green while nothing clashes, orange with Turn all off while something does), then
 * every known clash, on or not: which of their settings, which of our patches, and what goes
 * wrong. One that's on gets a Turn off.
 */
final class CompatibilityPage {
    static final String TITLE = "Compatibility";
    static final int GREEN = SystemColors.GREEN;
    static final int ORANGE = SystemColors.ORANGE;

    private CompatibilityPage() {
    }

    /** The home's line under "Compatibility". */
    static String summary(List<Compatibility.Clash> active) {
        if (active.isEmpty()) return Tr.t("Nothing clashes right now");
        return Tr.n(active.size(), "1 Morphe Patches setting clashes", "%s Morphe Patches settings clash");
    }

    /** The home's icon: a green shield, or an orange warning while something clashes. */
    static android.graphics.drawable.Drawable icon(List<Compatibility.Clash> active, float density, float sizeDp) {
        boolean clear = active.isEmpty();
        return PatchIcons.line(clear ? "shield" : "warning", clear ? GREEN : ORANGE, density, sizeDp);
    }

    static View build(SettingsMenu menu) {
        Activity activity = menu.activity();
        float density = activity.getResources().getDisplayMetrics().density;
        List<Compatibility.Clash> all = Compatibility.all();
        List<Compatibility.Clash> active = Compatibility.active();
        boolean clear = active.isEmpty();
        // A setting turned back on in Morphe Patches' own screen needs no restart for us any more.
        for (Compatibility.Clash clash : all) if (clash.theirsOn()) menu.restart.forgetRestartNeeded("morphe:" + clash.setting);

        LinearLayout list = menu.pageList();
        list.addView(ArtHeader.build(activity, Arts.compatibility(activity, active.size()), Art.HEIGHT_DP, TITLE,
                "Settings of Morphe Patches' own YouTube Music patches that break these patches while both are on, "
                        + "found by patching YouTube Music with both and trying each one."));

        // Where things stand: green, or orange with a way out.
        LinearLayout status = menu.cardView();
        ImageView statusIcon = new ImageView(activity);
        statusIcon.setImageDrawable(icon(active, density, 22));
        LinearLayout statusRow = menu.settingRow(statusIcon, 22, 0);
        statusRow.setBackground(null);
        String statusLine;
        if (!clear) {
            statusLine = active.size() == 1 ? "Turn it off here, or in Morphe Patches' settings."
                    : "Turn them off here, or in Morphe Patches' settings.";
        } else if (Compatibility.morpheInstalled()) {
            statusLine = "None of the settings below is on.";
        } else {
            statusLine = "Morphe Patches' settings aren't in this YouTube Music.";
        }
        statusRow.addView(menu.labels(clear ? "Nothing clashes right now" : summary(active), statusLine, false),
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        status.addView(statusRow);
        LinearLayout.LayoutParams statusLp = SettingsMenu.matchWrap();
        statusLp.topMargin = menu.dp(12);
        list.addView(status, statusLp);
        if (!clear) {
            View turnAllOff = menu.pillButton("Turn all off", true, () -> {
                for (Compatibility.Clash clash : active) {
                    if (Compatibility.turnOff(clash)) menu.restart.markRestartNeeded("morphe:" + clash.setting, clash.setting);
                }
                menu.replaceTop();
            });
            LinearLayout.LayoutParams allLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                    menu.dp(52));
            allLp.topMargin = menu.dp(14);
            list.addView(turnAllOff, allLp);
        }

        list.addView(menu.sectionHeader("Known clashes"));
        LinearLayout card = menu.cardView();
        for (int i = 0; i < all.size(); i++) {
            if (i > 0) card.addView(menu.dividerView(56));
            card.addView(clashRow(menu, all.get(i), density));
        }
        list.addView(card);
        list.addView(menu.footnote("Turning one off here turns it off in Morphe Patches' settings too. Those that need "
                + "YouTube Music restarted add to the bar at the bottom. Checked with Morphe Patches 2.5.0 and 2.6.0-dev.4."));

        return menu.page("Patches", TITLE, list);
    }

    /** One clash: their setting, where it is, our patch, what goes wrong, and its state. */
    private static View clashRow(SettingsMenu menu, Compatibility.Clash clash, float density) {
        Activity activity = menu.activity();
        Fluid.Palette p = menu.pal();
        boolean on = clash.active();

        ImageView icon = new ImageView(activity);
        icon.setImageDrawable(PatchIcons.line(on ? "warning" : "shield", on ? ORANGE : p.icon, density, 22));
        LinearLayout row = menu.settingRow(icon, 22, 0);
        row.setGravity(Gravity.TOP);
        row.setBackground(null);
        row.setPaddingRelative(row.getPaddingStart(), menu.dp(14), row.getPaddingEnd(), menu.dp(14));

        LinearLayout words = new LinearLayout(activity);
        words.setOrientation(LinearLayout.VERTICAL);
        TextView name = Fluid.text(activity, clash.setting, 17, p.text, Fluid.REGULAR);
        words.addView(name);
        words.addView(line(activity, clash.path(), 13, p.sub, 4));
        words.addView(line(activity, Tr.f("With %s", Tr.t(clash.ours)), 13, p.sub, 2));
        words.addView(line(activity, clash.problem, 14, p.text, 8));

        String state;
        int stateColor = p.sub;
        if (on) {
            state = "On, clashing now";
            stateColor = ORANGE;
        } else if (!clash.oursInBuild()) {
            state = Tr.f("%s isn't in this build", Tr.t(clash.ours));
        } else if (!clash.theirsInBuild()) {
            state = "Morphe Patches' patch for it isn't in this build";
        } else if (clash.theirsOn()) {
            state = "On, not clashing right now";
        } else {
            state = "Off";
        }
        TextView stateView = line(activity, state, 13, stateColor, 8);
        stateView.setTypeface(on ? Fluid.BOLD : Typeface.DEFAULT);
        words.addView(stateView);

        if (on) {
            TextView turnOff = Fluid.button(activity, p, "Turn off", false, () -> {
                if (Compatibility.turnOff(clash)) menu.restart.markRestartNeeded("morphe:" + clash.setting, clash.setting);
                menu.replaceTop();
            });
            turnOff.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 15);
            turnOff.setBackground(Fluid.pill(p.idle));
            turnOff.setPadding(menu.dp(20), 0, menu.dp(20), 0);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                    menu.dp(46));
            lp.topMargin = menu.dp(12);
            words.addView(turnOff, lp);
        }
        row.addView(words, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        return row;
    }

    private static TextView line(Activity activity, String text, float sp, int color, int topDp) {
        TextView t = Fluid.text(activity, text, sp, color, Typeface.DEFAULT);
        t.setLineSpacing(0, 1.15f);
        t.setPadding(0, Math.round(topDp * activity.getResources().getDisplayMetrics().density), 0, 0);
        return t;
    }
}
