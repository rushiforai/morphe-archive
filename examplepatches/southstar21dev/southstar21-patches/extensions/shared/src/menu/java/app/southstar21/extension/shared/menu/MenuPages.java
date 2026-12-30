package app.southstar21.extension.shared.menu;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Build;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;

import app.southstar21.extension.shared.bar.BarMenu;
import app.southstar21.extension.shared.bar.BarSettings;
import app.southstar21.extension.shared.bar.Setting;
import app.southstar21.extension.shared.community.Community;
import app.southstar21.extension.shared.community.Reports;
import app.southstar21.extension.shared.settings.Fluid;
import app.southstar21.extension.shared.settings.Motion;
import app.southstar21.extension.shared.settings.SpringSwitch;
import app.southstar21.extension.shared.settings.SystemColors;
import app.southstar21.extension.shared.settings.Tr;

/** The menu's pages behind the first one: Navigation bar, Compatibility and About. */
@SuppressWarnings("deprecation")
final class MenuPages {
    static final String BAR = "Navigation bar", COMPATIBILITY = "Compatibility", ABOUT = "About";
    private static final String REPO = "https://github.com/southstar21dev/southstar21-patches";

    private final PatchesMenu menu;
    private final Activity activity;
    private final float density;

    MenuPages(PatchesMenu menu) {
        this.menu = menu;
        this.activity = menu.activity;
        this.density = menu.density;
    }

    private int dp(float value) {
        return menu.dp(value);
    }

    private Fluid.Palette pal() {
        return menu.pal();
    }

    // region Rows that follow each other

    /** A row on a page now in view, which other settings show, hide or grey out. */
    private static final class Bound {
        final Setting setting;
        final View view;
        boolean shown, applies;

        Bound(Setting setting, View view) {
            this.setting = setting;
            this.view = view;
        }
    }

    private final List<Bound> bound = new ArrayList<>();

    /** The warning under a row on the page now in view. */
    private static final class Warning {
        final Setting setting;
        final View line;
        final TextView words;
        String text;

        Warning(Setting setting, View line, TextView words) {
            this.setting = setting;
            this.line = line;
            this.words = words;
        }
    }

    private final List<Warning> warnings = new ArrayList<>();

    void bindWarning(Setting setting, View line, TextView words) {
        Warning one = new Warning(setting, line, words);
        one.text = menu.app.warning(activity, setting);
        if (one.text != null) words.setText(Tr.t(one.text));
        line.setVisibility(one.text != null ? View.VISIBLE : View.GONE);
        warnings.add(one);
    }

    /** Each page starts with rows of its own: those of the one before are gone, or built again when it's back. */
    void newPage() {
        bound.clear();
        warnings.clear();
    }

    void bind(Setting setting, View view) {
        if (setting.shownWhen == null && setting.appliesWhen == null) return;
        Bound one = new Bound(setting, view);
        one.shown = Values.shown(setting);
        one.applies = Values.applies(setting);
        view.setVisibility(one.shown ? View.VISIBLE : View.GONE);
        view.setAlpha(one.applies ? 1f : 0.4f);
        if (!one.applies) PatchesMenu.setEnabledRecursive(view, false);
        bound.add(one);
    }

    /** {@code setting} was changed on the page: its dot follows, and the rows that depend on it. */
    void changed(Setting setting) {
        menu.refreshDots(setting);
        refresh();
    }

    void refresh() {
        for (Warning one : warnings) {
            String now = menu.app.warning(activity, one.setting);
            if (java.util.Objects.equals(now, one.text)) continue;
            if (now != null) one.words.setText(Tr.t(now));
            if (one.text == null) Motion.expand(one.line);
            else if (now == null) Motion.collapse(one.line);
            one.text = now;
        }
        for (Bound one : bound) {
            boolean shown = Values.shown(one.setting), applies = Values.applies(one.setting);
            if (shown != one.shown) {
                one.shown = shown;
                if (shown) Motion.expand(one.view);
                else Motion.collapse(one.view);
            }
            if (applies != one.applies) {
                one.applies = applies;
                one.view.animate().alpha(applies ? 1f : 0.4f).setDuration(Motion.SHORT).setInterpolator(Motion.EASE).start();
                PatchesMenu.setEnabledRecursive(one.view, applies);
            }
        }
    }

    // endregion

    // region The bar

    /** Navigation bar: its own switch, the garages for how it looks, and what it does. */
    View bar() {
        newPage();
        LinearLayout list = menu.pageList();
        list.addView(menu.bigTitle(BAR, Tr.f("A floating bar in place of the one %s has.", menu.app.name())));

        SpringSwitch toggle = new SpringSwitch(activity, menu.dark, pal().accent);
        toggle.setChecked(BarSettings.ON.get(), false);
        toggle.setContentDescription(Tr.t(BAR));
        View[] does = new View[1];
        toggle.setListener(on -> {
            BarSettings.ON.set(on);
            menu.restart.trackChange(BarSettings.ON, !on, on);
            if (does[0] != null) fade(does[0], on);
            refresh();
        });
        LinearLayout master = Fluid.onBar(activity, pal(), toggle);
        master.setTag("setting:" + BarSettings.ON.key);
        LinearLayout.LayoutParams masterLp = PatchesMenu.matchWrap();
        masterLp.topMargin = dp(8);
        list.addView(menu.rows.withWarning(BarSettings.ON, master), masterLp);
        list.addView(menu.footnote(Tr.f("Off, %s's own bar is back after a restart.", menu.app.name())));

        addGarages(list);

        List<Setting> settings = menu.home.shown(BarSettings.behavior());
        if (!settings.isEmpty()) {
            list.addView(menu.sectionHeader("What it does"));
            does[0] = menu.rows.card(settings);
            if (!BarSettings.ON.get()) {
                does[0].setAlpha(0.4f);
                PatchesMenu.setEnabledRecursive(does[0], false);
            }
            list.addView(does[0]);
            list.addView(reset(BAR, settings));
        }
        return menu.page(null, BAR, list);
    }

    /** The picked style's garage as a card with the bar on it, the other looks' as rows: shared codes say to look here. */
    private void addGarages(LinearLayout list) {
        int style = BarMenu.style();
        list.addView(menu.sectionHeader("How it looks"));
        list.addView(Garages.card(activity, style, menu.home::afterGarage));
        LinearLayout others = menu.cardView();
        for (int other : new int[]{BarMenu.GLASS, BarMenu.EXPRESSIVE}) {
            if (other == style) continue;
            if (others.getChildCount() > 0) others.addView(menu.home.divider());
            others.addView(menu.home.garageRow(other, () -> null));
        }
        LinearLayout.LayoutParams lp = PatchesMenu.matchWrap();
        lp.topMargin = dp(12);
        list.addView(others, lp);
    }

    private void fade(View view, boolean on) {
        view.animate().alpha(on ? 1f : 0.4f).setDuration(Motion.SHORT).setInterpolator(Motion.EASE).start();
        PatchesMenu.setEnabledRecursive(view, on);
        // Those greyed out for a reason of their own stay so.
        if (on) for (Bound one : bound) if (!one.applies) PatchesMenu.setEnabledRecursive(one.view, false);
    }

    /** The way back to the defaults, under a page's settings. */
    private View reset(String title, List<Setting> settings) {
        TextView button = menu.pillButton("Reset to defaults", false,
                () -> menu.undo.resetWithUndo(Tr.t(title), settings));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(52));
        lp.topMargin = dp(20);
        button.setLayoutParams(lp);
        return button;
    }

    // endregion

    // region Compatibility

    static int tone(boolean clear, boolean dark) {
        return clear ? dark ? SystemColors.GREEN : SystemColors.GREEN_LIGHT
                : dark ? SystemColors.ORANGE : SystemColors.ORANGE_LIGHT;
    }

    /** A green shield, or an orange warning while something clashes. */
    Drawable compatibilityIcon(int clashing, float sizeDp) {
        return MenuIcons.line(clashing == 0 ? "shield" : "warning", tone(clashing == 0, menu.dark), density, sizeDp);
    }

    static String compatibilityLine(int clashing) {
        return clashing == 0 ? Tr.t("Nothing clashes right now")
                : Tr.n(clashing, "1 setting clashes", "%s settings clash");
    }

    /** Compatibility: how things stand, and every known overlap with other bundles, on or not. */
    View compatibility() {
        newPage();
        List<Overlap> all = menu.app.overlaps(activity);
        if (all == null) all = new ArrayList<>();
        int clashing = Overlap.clashing(all);
        LinearLayout list = menu.pageList();
        list.addView(menu.bigTitle(COMPATIBILITY, Tr.f("What other patches for %s do that these do too, and which of "
                + "the two gives way.", menu.app.name())));

        LinearLayout status = menu.cardView();
        ImageView shield = new ImageView(activity);
        shield.setImageDrawable(compatibilityIcon(clashing, 22));
        LinearLayout row = menu.settingRow(shield, 22, 0);
        row.setBackground(null);
        String line = clashing > 0 ? Tr.t(clashing == 1 ? "Turn it off here, or in the other patches' own settings."
                : "Turn them off here, or in the other patches' own settings.")
                : Tr.t(all.isEmpty() ? "No other patches were found in this app." : "None of the below is in the way.");
        row.addView(menu.labels(compatibilityLine(clashing), line, false),
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        status.addView(row);
        LinearLayout.LayoutParams statusLp = PatchesMenu.matchWrap();
        statusLp.topMargin = dp(8);
        list.addView(status, statusLp);
        if (clashing > 1 && Overlap.allHaveAction(all)) {
            List<Overlap> now = all;
            View every = menu.pillButton("Turn all off", true, () -> {
                for (Overlap one : now) if (one.clashing()) settle(one);
                menu.replaceTop();
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(52));
            lp.topMargin = dp(14);
            list.addView(every, lp);
        }

        if (!all.isEmpty()) {
            list.addView(menu.sectionHeader("Known overlaps"));
            LinearLayout card = menu.cardView();
            for (int i = 0; i < all.size(); i++) {
                if (i > 0) card.addView(menu.dividerView(56));
                card.addView(overlap(all.get(i)));
            }
            list.addView(card);
            if (menu.app.checkedWith() != null) list.addView(menu.footnote(menu.app.checkedWith()));
        }
        return menu.page(null, COMPATIBILITY, list);
    }

    private void settle(Overlap one) {
        if (one.action == null) return;
        one.action.run();
        if (one.restarts) menu.restart.markRestartNeeded(one.key(), one.name);
    }

    /** One overlap: the other's name, where it is, what it's about, how it stands, and its button while it clashes. */
    private View overlap(Overlap one) {
        Fluid.Palette p = pal();
        ImageView icon = new ImageView(activity);
        icon.setImageDrawable(MenuIcons.line(one.clashing() ? "warning" : "shield",
                one.clashing() ? tone(false, menu.dark) : p.icon, density, 22));
        LinearLayout row = menu.settingRow(icon, 22, 0);
        row.setGravity(Gravity.TOP);
        row.setBackground(null);
        row.setPaddingRelative(row.getPaddingStart(), dp(14), row.getPaddingEnd(), dp(14));
        row.setTag("setting:" + one.key());

        LinearLayout words = new LinearLayout(activity);
        words.setOrientation(LinearLayout.VERTICAL);
        words.addView(Fluid.text(activity, one.name, 17, p.text, Fluid.REGULAR));
        if (one.where != null) words.addView(line(one.where, 13, p.sub, 4));
        words.addView(line(one.what, 14, p.text, 8));
        TextView state = line(one.stateLine, 13, one.clashing() ? tone(false, menu.dark) : p.sub, 8);
        if (one.clashing()) state.setTypeface(Fluid.BOLD);
        words.addView(state);
        if (one.clashing() && one.action != null) {
            TextView button = Fluid.cardButton(activity, p, one.actionLabel, false, () -> {
                settle(one);
                menu.replaceTop();
            });
            button.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 15);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(46));
            lp.topMargin = dp(12);
            words.addView(button, lp);
        }
        row.addView(words, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        return row;
    }

    private TextView line(String text, float sp, int color, int topDp) {
        TextView t = Fluid.text(activity, text, sp, color, Typeface.DEFAULT);
        t.setLineSpacing(0, 1.15f);
        t.setPadding(0, dp(topDp), 0, 0);
        return t;
    }

    // endregion

    // region About

    /** About: which patches in which app, and where they come from. */
    View about() {
        newPage();
        Fluid.Palette p = pal();
        LinearLayout list = menu.pageList();
        Drawable icon = menu.app.icon(activity);
        if (icon != null) {
            ImageView picture = new ImageView(activity);
            picture.setImageDrawable(icon);
            picture.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(72), dp(72));
            lp.gravity = Gravity.CENTER_HORIZONTAL;
            lp.topMargin = dp(16);
            list.addView(picture, lp);
        }
        TextView name = Fluid.text(activity, Tr.f("southstar21 Patches for %s", menu.app.name()), 22, p.text, Fluid.BOLD);
        name.setTag("bar_anchor");
        name.setGravity(Gravity.CENTER);
        name.setPadding(dp(12), dp(14), dp(12), 0);
        list.addView(name, PatchesMenu.matchWrap());
        TextView version = Fluid.text(activity, versions(), 14, p.sub, Typeface.DEFAULT);
        version.setGravity(Gravity.CENTER);
        version.setLineSpacing(0, 1.2f);
        version.setPadding(dp(12), dp(6), dp(12), 0);
        list.addView(version, PatchesMenu.matchWrap());

        list.addView(menu.sectionHeader(null));
        LinearLayout card = menu.cardView();
        card.addView(menu.home.row("code", "Source code", "On GitHub, free and open source", null, p.text, () -> browse(REPO)));
        card.addView(menu.home.divider());
        Reports reports = menu.reports();
        card.addView(menu.home.row("send", MenuHome.BUG,
                reports != null ? "No account needed. You can follow it here once it's on GitHub." : "Opens a form on GitHub",
                null, p.text, reports != null ? reports::open : () -> Community.openNewIssue(activity)));
        if (reports == null) {
            card.addView(menu.home.divider());
            card.addView(menu.home.row("light", MenuHome.SUGGEST, "Opens a form on GitHub", null, p.text,
                    () -> Community.openNewSuggestion(activity)));
        }
        card.addView(menu.home.divider());
        card.addView(menu.home.row("copy", "Copy the versions", "To paste in a bug report", null, p.text, this::copyVersions));
        list.addView(card);

        list.addView(menu.footnote(Tr.f(reports != null
                ? "Not made by %1$s, nor connected to it. Your settings stay on this phone, except what you share in "
                + "Community or send in a bug report."
                : "Not made by %1$s, nor connected to it. Your settings stay on this phone.", menu.app.name())));
        return menu.page(null, ABOUT, list);
    }

    /** The patches', the app's and Android's versions, a line each. */
    private String versions() {
        String app = "";
        try {
            PackageInfo info = activity.getPackageManager().getPackageInfo(activity.getPackageName(), 0);
            app = info.versionName;
        } catch (Exception ignored) {
            // Without it.
        }
        return Tr.f("Patches %s", menu.app.version) + "\n" + menu.app.name() + " " + app + "\nAndroid " + Build.VERSION.RELEASE;
    }

    private void copyVersions() {
        ClipboardManager clipboard = (ClipboardManager) activity.getSystemService(Context.CLIPBOARD_SERVICE);
        if (clipboard == null) return;
        clipboard.setPrimaryClip(ClipData.newPlainText("southstar21 Patches", versions() + "\n" + Build.MANUFACTURER + " " + Build.MODEL)); // i18n: skip
        // Android 13 and newer say so themselves.
        if (Build.VERSION.SDK_INT < 33) Toast.makeText(activity, Tr.t("Copied"), Toast.LENGTH_SHORT).show();
    }

    private void browse(String url) {
        try {
            activity.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        } catch (RuntimeException e) {
            Toast.makeText(activity, Tr.t("There's no browser to open it in."), Toast.LENGTH_SHORT).show();
        }
    }

    // endregion
}
