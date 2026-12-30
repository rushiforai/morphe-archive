package app.southstar21.extension.youtubemusic.settings;

import android.app.Activity;
import android.graphics.Typeface;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import app.southstar21.extension.shared.settings.Fluid;
import app.southstar21.extension.shared.settings.Motion;
import app.southstar21.extension.shared.settings.SpringSwitch;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import app.southstar21.extension.youtubemusic.YouTubeMusicHooks;
import app.southstar21.extension.shared.settings.Tr;

/** A patch's page in the menu, built from its {@link PatchSettings}, and the rows on it kept up to date. */
@SuppressWarnings("deprecation")
final class MenuPatchPages {
    private final SettingsMenu menu;
    private final Activity activity;
    private final float density;

    MenuPatchPages(SettingsMenu menu) {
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

    /**
     * A patch's page, built from its {@link PatchSettings}: its big title and description, its
     * switch (or its status) in a card with its icon, its groups of settings, and Reset to defaults.
     */
    View buildPatchPage(PatchSettings patch) {
        pageRefresh = new ArrayList<>();
        pageOn = patch.master == null || patch.master.get();
        LinearLayout list = menu.pageList();
        // A moving picture of the patch, then its name and what it's for; plain words if it has none.
        View art = Arts.of(activity, patch, null);
        if (art != null) {
            list.addView(ArtHeader.build(activity, art, Art.HEIGHT_DP, patch.title, SettingsMenu.shortDescription(Tr.t(patch.description))));
            menu.watch(art);
        } else {
            list.addView(menu.bigTitle(patch.title, patch.description));
        }

        List<View> dependent = new ArrayList<>();
        ImageView tile = new ImageView(activity);
        tile.setImageDrawable(PatchIcons.tile(patch.glyph, patch.color, density, 34));
        LinearLayout main = menu.cardView();
        TextView offHint = null;
        if (patch.master != null) {
            // While it's off: what that means, under its card.
            boolean more = patch.settings().size() > 1;
            TextView hint = menu.footnote(more
                    ? "While it's off, YouTube Music works as if the patch weren't there. Your settings here are kept."
                    : "While it's off, YouTube Music works as if the patch weren't there.");
            hint.setVisibility(patch.master.get() ? View.GONE : View.VISIBLE);
            offHint = hint;
            // A page with only that switch has the page's own "?" at the top for what the patch does:
            // a second one beside the name would open the same thing.
            boolean soleSwitchHelp = patch.settings().size() > 1 || TextUtils.isEmpty(patch.aboutWhat);
            // The patch's own switch, as the On bar with its colored icon (and its "?"); the rest
            // greys out while it's off. A long press opens its menu, like any other row's.
            BooleanSetting masterSetting = patch.master;
            SpringSwitch toggle = new SpringSwitch(activity, menu.dark, pal().accent);
            toggle.setChecked(masterSetting.get(), false);
            toggle.setContentDescription(Tr.t(patch.title));
            toggle.setListener(enabled -> {
                masterSetting.set(enabled, activity);
                menu.restart.trackChange(masterSetting, !enabled, enabled);
                menu.refreshDots(masterSetting);
                refreshBound();
                pageOn = enabled;
                menu.setEnabled(dependent, enabled);
                if (enabled) Motion.collapse(hint);
                else Motion.expand(hint);
            });
            LinearLayout bar = Fluid.onBar(activity, pal(), toggle, tile, 34);
            if (soleSwitchHelp && !TextUtils.isEmpty(masterSetting.help)) {
                Fluid.onBarExtra(bar, menu.helpButton(patch.title, masterSetting));
            }
            menu.attachLongPress(bar, masterSetting);
            bar.setTag("setting:" + masterSetting.key);
            main = bar;
        } else {
            // No switch of its own: its icon and how much of it is on, kept up to date.
            LinearLayout row = menu.settingRow(tile, 34, 0);
            row.setBackground(null);
            LinearLayout words = menu.labels(patch.title, patch.statusText(), true);
            row.addView(words, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            main.addView(row);
            View sub = words.findViewWithTag("row_sub");
            if (sub instanceof TextView) {
                TextView status = (TextView) sub;
                // How much of it is on, in the accent like every value.
                status.setTextColor(pal().accentInk);
                pageRefresh.add(() -> status.setText(Tr.t(patch.statusText())));
            }
        }
        LinearLayout.LayoutParams mainLp = SettingsMenu.matchWrap();
        mainLp.topMargin = dp(12);
        list.addView(main, mainLp);
        if (offHint != null) list.addView(offHint, SettingsMenu.matchWrap());

        List<Runnable> statusRefresh = new ArrayList<>(pageRefresh);
        addGroups(list, patch::groups, dependent);
        pageRefresh.addAll(statusRefresh);
        if (patch.master != null) {
            menu.setEnabled(dependent, patch.master.get());
            // That took every row's input along; the rows greyed out on their own stay so.
            for (Bound b : bound) {
                View row = b.view.findViewWithTag("setting:" + b.setting.key);
                if (row != null && !b.setting.isUsable()) SettingsMenu.setEnabledRecursive(row, false);
            }
        }

        if (patch.settings().size() > 1 || patch.master == null) {
            list.addView(menu.footnote("A dot marks a setting you changed from its default. Long press a row to reset "
                    + "just that one."));
            View reset = menu.pillButton("Reset to defaults", false, () -> menu.undo.resetWithUndo(patch));
            LinearLayout.LayoutParams resetLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(52));
            resetLp.topMargin = dp(18);
            list.addView(reset, resetLp);
            if (!TextUtils.isEmpty(patch.resetNote)) list.addView(menu.footnote(patch.resetNote));
        }

        View built = TextUtils.isEmpty(patch.aboutWhat)
                ? menu.page("Patches", patch.title, list)
                : menu.page("Patches", patch.title, list, menu.topButton("help", "What " + patch.title + " is",
                () -> menu.push(() -> buildAboutPage(patch), true)));
        return tagged(built, patch.title, tile);
    }

    /** Marks a page and its header icon so the icon can fly to and from the row that opened it. */
    static View tagged(View page, String key, View icon) {
        page.setTag("page:" + key);
        icon.setTag("shared_icon");
        return page;
    }

    /** A setting's row and what decides whether it shows and can be used, to refresh after a change. */
    private static final class Bound {
        final Setting setting;
        final View view;

        Bound(Setting setting, View view) {
            this.setting = setting;
            this.view = view;
        }
    }

    /** The rows on the page last built from groups, refreshed after each change on it. */
    List<Bound> bound = new ArrayList<>();
    /**
     * What else on that page follows its settings: the patch's status, color swatches drawn from
     * other settings. Run after each change, and while a live slider moves.
     */
    List<Runnable> pageRefresh = new ArrayList<>();

    /**
     * Adds {@code groups} to {@code list} as titled cards, collecting their views in
     * {@code dependent} so the patch's switch can grey them out. A setting that only shows while a
     * switch above it in the same card is on sits indented under it, and folds away with it.
     */
    void addGroups(LinearLayout list, java.util.function.Supplier<List<SettingsGroup>> now, List<View> dependent) {
        List<SettingsGroup> groups = now.get();
        List<TextView> footers = new ArrayList<>();
        bound = new ArrayList<>();
        pageRefresh = new ArrayList<>();
        Map<BooleanSetting, List<View>> folds = new HashMap<>();
        for (SettingsGroup group : groups) {
            View headerView = menu.sectionHeader(group.title);
            list.addView(headerView);
            dependent.add(headerView);
            LinearLayout groupCard = menu.cardView();
            if (group.settings.isEmpty() && group.empty != null) {
                TextView none = Fluid.text(activity, group.empty, 15, pal().sub, Typeface.DEFAULT);
                none.setLineSpacing(0, 1.2f);
                none.setPadding(dp(20), dp(14), dp(20), dp(14));
                groupCard.addView(none);
            }
            for (Setting setting : group.settings) {
                boolean child = setting.shownWhen != null && group.settings.contains(setting.shownWhen);
                int indent = child ? CHILD_INDENT : 0;
                View row = settingRow(setting, indent, folds);
                row.setTag("setting:" + setting.key);
                boolean first = groupCard.getChildCount() == 0;
                // The line between rows starts where the words do; a slider has its icon inside.
                View divider = first ? null : menu.dividerView((setting instanceof IntSetting ? 20 : 56) + indent);
                // Divider and row fold together.
                LinearLayout fold = new LinearLayout(activity);
                fold.setOrientation(LinearLayout.VERTICAL);
                if (divider != null) fold.addView(divider);
                fold.addView(row);
                boolean shown = setting.isShown() && (setting.shownWhen == null || setting.shownWhen.get());
                fold.setVisibility(shown ? View.VISIBLE : View.GONE);
                if (setting.shownWhen != null) {
                    List<View> children = folds.get(setting.shownWhen);
                    if (children == null) folds.put(setting.shownWhen, children = new ArrayList<>());
                    children.add(fold);
                }
                groupCard.addView(fold, SettingsMenu.matchWrap());
                bound.add(new Bound(setting, fold));
                // Greyed out from the start, not only after the next change on the page.
                if (!setting.isUsable()) dim(row, true, false);
            }
            list.addView(groupCard);
            dependent.add(groupCard);
            TextView footer = menu.footnote(group.footer);
            footer.setVisibility(TextUtils.isEmpty(group.footer) ? View.GONE : View.VISIBLE);
            list.addView(footer);
            dependent.add(footer);
            footers.add(footer);
        }
        // The small print can depend on a setting: it changes with it.
        onPageChange(() -> {
            List<SettingsGroup> fresh = now.get();
            for (int i = 0; i < fresh.size() && i < footers.size(); i++) {
                String text = fresh.get(i).footer;
                footers.get(i).setVisibility(TextUtils.isEmpty(text) ? View.GONE : View.VISIBLE);
                if (!TextUtils.isEmpty(text)) footers.get(i).setText(Tr.t(text));
            }
        });
    }

    /**
     * After a change: rows that show or can be used only with some other setting follow it, and so
     * does what else on the page is drawn from the settings.
     */
    void refreshBound() {
        refreshPage();
        for (Bound b : bound) {
            Setting s = b.setting;
            boolean shown = s.isShown() && (s.shownWhen == null || s.shownWhen.get());
            if (shown && b.view.getVisibility() != View.VISIBLE) Motion.expand(b.view);
            else if (!shown && b.view.getVisibility() == View.VISIBLE) Motion.collapse(b.view);
            View row = b.view.findViewWithTag("setting:" + s.key);
            if (row != null) dim(row, !s.isUsable(), true);
        }
    }

    /** Whether the patch whose page is on top is switched on: while it's off, nothing on it takes input. */
    private boolean pageOn = true;

    void refreshPage() {
        for (Runnable r : pageRefresh) {
            try {
                r.run();
            } catch (Throwable t) {
                Log.e(YouTubeMusicHooks.TAG, "Page refresh failed", t);
            }
        }
    }

    /** Runs {@code refresh} after each change on the page being built, e.g. to redraw a swatch. */
    void onPageChange(Runnable refresh) {
        pageRefresh.add(refresh);
    }

    /**
     * Notes that a custom row changed {@code setting} from {@code before}: its dot, the restart
     * bar, and the rows and status that follow it.
     */
    void changed(Setting setting, Object before) {
        menu.restart.trackChange(setting, before, setting.value());
        menu.refreshDots(setting);
        refreshBound();
    }

    /**
     * Greys {@code row} out (or back), as for a setting that does nothing with the others as they
     * are: a greyed out row takes no taps, drags or long presses.
     */
    private void dim(View row, boolean dimmed, boolean animate) {
        float alpha = dimmed ? 0.4f : 1f;
        boolean enabled = !dimmed && pageOn;
        if (row.getAlpha() == alpha && row.isEnabled() == enabled) return;
        row.animate().cancel();
        if (animate) row.animate().alpha(alpha).setDuration(Motion.SHORT).setInterpolator(Motion.SPRING).start();
        else row.setAlpha(alpha);
        SettingsMenu.setEnabledRecursive(row, enabled);
    }

    /** How far a setting that only matters with the switch above it sits in, under that switch. */
    private static final int CHILD_INDENT = 14;

    /** The row for a setting, by its kind; its own {@link Setting#row} if it has one. */
    View settingRow(Setting setting, int indent, Map<BooleanSetting, List<View>> folds) {
        if (setting.row != null) {
            try {
                View custom = setting.row.build(menu, setting);
                if (custom != null) return custom;
            } catch (Throwable t) {
                Log.e(YouTubeMusicHooks.TAG, "Row of " + setting.key + " failed", t);
            }
        }
        if (setting instanceof IntSetting) return menu.rows.sliderRow((IntSetting) setting, indent);
        if (setting instanceof ChoiceSetting) return menu.rows.choiceRow((ChoiceSetting) setting, indent);
        if (setting instanceof BooleanSetting) {
            // Switching a setting that others depend on unfolds or folds them away.
            BooleanSetting parent = (BooleanSetting) setting;
            return menu.rows.switchRow(parent, setting.title, setting.summary, checked -> {
                List<View> children = folds != null ? folds.get(parent) : null;
                if (children == null) return;
                for (View child : children) {
                    if (checked) Motion.expand(child);
                    else Motion.collapse(child);
                }
            }, null, 22, indent, true);
        }
        return menu.rows.valueRow(setting, indent);
    }

    /** "What is this?": what a patch does and what it's for, in plain words. */
    View buildAboutPage(PatchSettings patch) {
        LinearLayout list = menu.pageList();
        // The patch's picture at the top here too, as on its page.
        View art = Arts.of(activity, patch, null);
        if (art != null) list.addView(ArtHeader.build(activity, art, Art.HEIGHT_DP, patch.title, "What it does, and what it's for."));
        else list.addView(menu.bigTitle(patch.title, "What it does, and what it's for."));
        addAboutSection(list, "What it does", patch.aboutWhat);
        addAboutSection(list, "What it's for", patch.aboutWhy);
        return menu.page(patch.title, patch.title, list);
    }

    private void addAboutSection(LinearLayout list, String title, String body) {
        if (TextUtils.isEmpty(body)) return;
        list.addView(menu.sectionHeader(title));
        LinearLayout section = menu.cardView();
        TextView text = Fluid.text(activity, body, 15, pal().text, Typeface.DEFAULT);
        text.setLineSpacing(0, 1.3f);
        text.setPadding(dp(20), dp(12), dp(20), dp(12));
        section.addView(text);
        list.addView(section);
    }
}
