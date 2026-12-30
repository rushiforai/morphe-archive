package app.southstar21.extension.shared.bar;

import android.text.TextUtils;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import app.southstar21.extension.shared.community.Pages;
import app.southstar21.extension.shared.settings.Fluid;
import app.southstar21.extension.shared.settings.Tr;

/** A garage's looks as pictures: the ready-made ones and the user's own, and the five Expressive bars. */
final class GarageLooks {
    private static final int TILE_DP = 104;
    private final Garage garage;
    /** The last look loaded from a code, so it keeps its name while nothing about it changes. */
    private String loadedCode, loadedName;

    GarageLooks(Garage garage) {
        this.garage = garage;
    }

    // region Pages

    View page() {
        LinearLayout page = new LinearLayout(garage.activity);
        page.setOrientation(LinearLayout.VERTICAL);
        // The tiles' rings reach out of them: with that, they line up with the stage.
        page.setPadding(dp(Garage.SIDE_DP - GarageTile.ROOM_DP), dp(4), dp(Garage.SIDE_DP - GarageTile.ROOM_DP), 0);
        String note = garage.kind.note();
        if (note != null) page.addView(note(note));
        Grid ready = new Grid();
        for (String name : garage.kind.looks().keySet()) {
            Map<String, Integer> values = garage.kind.look(name);
            ready.add(tile(Tr.t(name), values, () -> load(Tr.t(name), garage.loadable(values)), null));
        }
        page.addView(ready);

        page.addView(heading("Your looks"));
        Grid mine = new Grid();
        for (SavedLooks.Build build : SavedLooks.all(garage.kind.codes())) {
            Map<String, Integer> values;
            try {
                values = garage.loadable(garage.kind.codes().read(build.code));
            } catch (LookCode.BadCode e) {
                continue;
            }
            mine.add(tile(build.name, values, () -> load(build.name, values), () -> menu(build)));
        }
        mine.add(saveTile());
        page.addView(mine);
        TextView code = Fluid.button(garage.activity, garage.pal, "Load a code", false,
                () -> garage.sheets.load(this::loadCode));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(52));
        lp.setMargins(dp(GarageTile.ROOM_DP), dp(16), dp(GarageTile.ROOM_DP), 0);
        page.addView(code, lp);
        return page;
    }

    /** The five Expressive bars, in the draft's own colors and shapes. */
    View bars() {
        Grid grid = new Grid();
        String[] names = BarSettings.EXPRESSIVE_BAR.labels;
        for (int i = 0; i < names.length; i++) {
            int index = i;
            Map<String, Integer> values = new HashMap<>(garage.draft);
            values.put(BarSettings.EXPRESSIVE_BAR.key, i);
            grid.add(tile(Tr.t(names[i]), values, () -> garage.set(BarSettings.EXPRESSIVE_BAR, index), null,
                    () -> garage.value(BarSettings.EXPRESSIVE_BAR) == index));
        }
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(-dp(GarageTile.ROOM_DP), -dp(4), -dp(GarageTile.ROOM_DP), dp(10));
        grid.setLayoutParams(lp);
        return grid;
    }

    View note(String text) {
        TextView note = Fluid.text(garage.activity, text, 14, garage.pal.text, Fluid.REGULAR);
        note.setLineSpacing(0, 1.15f);
        note.setBackground(Garage.round(garage.pal.accentTint, dp(18)));
        note.setPadding(dp(16), dp(12), dp(16), dp(12));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(dp(GarageTile.ROOM_DP), dp(4), dp(GarageTile.ROOM_DP), dp(12));
        note.setLayoutParams(lp);
        return note;
    }

    private View heading(String text) {
        TextView t = Fluid.text(garage.activity, text, 17, garage.pal.text, Fluid.BOLD);
        t.setPaddingRelative(dp(GarageTile.ROOM_DP + 4), dp(20), dp(16), dp(6));
        return t;
    }

    /** Two to a row. */
    private final class Grid extends LinearLayout {
        private LinearLayout row;
        private int count;

        Grid() {
            super(garage.activity);
            setOrientation(VERTICAL);
        }

        void add(View tile) {
            if (count++ % 2 == 0) {
                row = new LinearLayout(garage.activity);
                row.addView(tile, new LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                row.addView(new View(garage.activity), new LayoutParams(0, 1, 1f));
                addView(row);
            } else {
                row.removeViewAt(1);
                row.addView(tile, new LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            }
        }
    }

    // endregion

    // region Tiles

    private View tile(String name, Map<String, Integer> values, Runnable pick, Runnable more) {
        return tile(name, values, pick, more, () -> garage.kind.changes(withDraftColor(values), garage.draft) == 0);
    }

    /** A ready-made look leaves the Custom color alone. */
    private Map<String, Integer> withDraftColor(Map<String, Integer> values) {
        String key = garage.kind.customKey();
        if (key == null || values.containsKey(key) || !garage.draft.containsKey(key)) return values;
        Map<String, Integer> all = new HashMap<>(values);
        all.put(key, garage.draft.get(key));
        return all;
    }

    private View tile(String name, Map<String, Integer> values, Runnable pick, Runnable more,
                      java.util.function.BooleanSupplier chosen) {
        LinearLayout box = new LinearLayout(garage.activity);
        box.setOrientation(LinearLayout.VERTICAL);
        GarageTile picture = new GarageTile(garage.activity, garage.pal, garage.kind, values);
        garage.kind.picture(picture::setPicture);
        box.addView(picture, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(TILE_DP)));
        LinearLayout foot = new LinearLayout(garage.activity);
        foot.setGravity(Gravity.CENTER_VERTICAL);
        TextView label = Fluid.text(garage.activity, name, 14, garage.pal.text, Fluid.REGULAR);
        label.setSingleLine(true);
        label.setEllipsize(TextUtils.TruncateAt.END);
        label.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams labelLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        // As much room before the name as the dots take after it, so it stays under the middle.
        if (more != null) labelLp.setMarginStart(dp(40));
        foot.addView(label, labelLp);
        if (more != null) {
            FrameLayout dots = new FrameLayout(garage.activity);
            dots.addView(new GarageGlyph(garage.activity, "dots", garage.pal.sub), new FrameLayout.LayoutParams(dp(20), dp(20), Gravity.CENTER));
            dots.setContentDescription(Tr.f("More for %s", name));
            dots.setOnClickListener(v -> more.run());
            Fluid.press(dots, 0.9f, 0.84f);
            foot.addView(dots, new LinearLayout.LayoutParams(dp(40), dp(36)));
        }
        LinearLayout.LayoutParams footLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(36));
        box.addView(foot, footLp);
        box.setOnClickListener(v -> {
            Garage.tick(v);
            pick.run();
        });
        if (more != null) {
            box.setOnLongClickListener(v -> {
                v.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
                more.run();
                return true;
            });
        }
        Fluid.press(box, 0.97f, 0.97f);
        garage.refreshers.add(() -> {
            boolean on = chosen.getAsBoolean();
            picture.ring(on);
            label.setTypeface(on ? Fluid.BOLD : Fluid.REGULAR);
            label.setTextColor(on ? garage.pal.accentInk : garage.pal.text);
            box.setContentDescription(name + (on ? Tr.t(", chosen") : ""));
        });
        return box;
    }

    /** The place for one more: saves the look on the stage. Gone while that's saved already. */
    private View saveTile() {
        LinearLayout box = new LinearLayout(garage.activity);
        box.setOrientation(LinearLayout.VERTICAL);
        FrameLayout well = new FrameLayout(garage.activity);
        well.setBackground(Garage.round(garage.pal.card, dp(20)));
        well.addView(new GarageGlyph(garage.activity, "plus", garage.pal.accentInk),
                new FrameLayout.LayoutParams(dp(28), dp(28), Gravity.CENTER));
        LinearLayout.LayoutParams wellLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                dp(TILE_DP - 2 * GarageTile.ROOM_DP));
        wellLp.setMargins(dp(GarageTile.ROOM_DP), dp(GarageTile.ROOM_DP), dp(GarageTile.ROOM_DP), dp(GarageTile.ROOM_DP));
        box.addView(well, wellLp);
        TextView label = Fluid.text(garage.activity, "Save this look", 14, garage.pal.text, Fluid.REGULAR);
        label.setGravity(Gravity.CENTER);
        box.addView(label, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(36)));
        box.setOnClickListener(v -> save());
        Fluid.press(box, 0.97f, 0.97f);
        garage.refreshers.add(() -> {
            boolean has = savedAs(garage.draft) != null;
            box.setAlpha(has ? 0.45f : 1f);
            box.setEnabled(!has);
            label.setText(Tr.t(has ? "Saved" : "Save this look"));
        });
        return box;
    }

    // endregion

    // region Loading, saving and sharing

    private SavedLooks.Build savedAs(Map<String, Integer> values) {
        String code = garage.kind.codes().write(values);
        for (SavedLooks.Build b : SavedLooks.all(garage.kind.codes())) if (b.code.equals(code)) return b;
        return null;
    }

    /** The draft's name: a saved look's, a ready-made one's or a loaded one's; null for a mix of one's own. */
    private String draftName() {
        SavedLooks.Build build = savedAs(garage.draft);
        if (build != null) return build.name;
        String look = garage.kind.lookMatching(garage.draft);
        if (look != null) return Tr.t(look);
        return loadedCode != null && loadedCode.equals(garage.kind.codes().write(garage.draft)) ? loadedName : null;
    }

    /** Puts a look on the stage. If that takes away changes saved nowhere, they can come back. */
    void load(String name, Map<String, Integer> values) {
        boolean lost = garage.changes() > 0 && draftName() == null;
        Map<String, Integer> before = new HashMap<>(garage.draft);
        garage.setAll(values);
        if (lost) garage.toast(Tr.f("Now trying “%s”", name), () -> garage.setAll(before));
    }

    void loadCode(String name, Map<String, Integer> values) {
        Map<String, Integer> all = garage.loadable(values);
        SavedLooks.Build mine = savedAs(all);
        String look = garage.kind.lookMatching(all);
        loadedCode = garage.kind.codes().write(all);
        loadedName = mine != null ? mine.name : look != null ? Tr.t(look) : name != null ? name : Tr.t("Shared look");
        load(loadedName, all);
    }

    private String unique(String name, String exceptCode) {
        Set<String> taken = new HashSet<>();
        for (SavedLooks.Build b : SavedLooks.all(garage.kind.codes())) if (!b.code.equals(exceptCode)) taken.add(b.name);
        String free = name;
        for (int n = 2; taken.contains(free); n++) free = name + " " + n;
        return free;
    }

    private void save() {
        String name = draftName();
        garage.sheets.name("Save this look", unique(name != null ? name : Tr.t("My look"), null), "Save", typed -> {
            List<SavedLooks.Build> added = SavedLooks.add(unique(typed, null), garage.kind.codes().write(garage.draft));
            garage.rebuild(false);
            // At 40 the oldest makes room: say so, with a few seconds to take it back.
            if (added.size() > 1) {
                garage.toast(Tr.f("Saved. “%s” made room (40 at most)", added.get(added.size() - 1).name), () -> {
                    SavedLooks.undoAdd(added);
                    rebuild();
                });
            }
        });
    }

    private void rebuild() {
        if (garage.onLooks()) garage.rebuild(false);
    }

    private void menu(SavedLooks.Build build) {
        boolean community = Pages.sharesBuilds(build.code);
        String[] items = community ? new String[]{"Share to Community", "Share", "Rename", "Delete"}
                : new String[]{"Share", "Rename", "Delete"};
        String[] glyphs = community ? new String[]{"send", "share", "pencil", "trash"} : new String[]{"share", "pencil", "trash"};
        garage.sheets.menu(build.name, items, glyphs, picked -> {
            int i = community ? picked - 1 : picked;
            if (i < 0) {
                garage.sheets.close();
                Pages.shareBuild(garage.activity, build.name, build.code);
            } else if (i == 0) {
                share(build.name, build.code);
            } else if (i == 1) {
                garage.sheets.name("Rename", build.name, "Rename", typed -> {
                    SavedLooks.rename(build.code, unique(typed, build.code));
                    rebuild();
                });
            } else {
                garage.sheets.close();
                int at = 0;
                List<SavedLooks.Build> all = SavedLooks.all();
                for (int k = 0; k < all.size(); k++) if (all.get(k).code.equals(build.code)) at = k;
                int index = at;
                SavedLooks.remove(build.code);
                rebuild();
                garage.toast(Tr.f("Deleted “%s”", build.name), () -> {
                    SavedLooks.restore(index, build);
                    rebuild();
                });
            }
        });
    }

    void shareDraft() {
        String name = draftName();
        share(name != null ? name : Tr.t("My look"), garage.kind.codes().write(garage.draft));
    }

    private void share(String name, String code) {
        garage.sheets.share(name, code);
    }

    // endregion

    private int dp(float value) {
        return garage.dp(value);
    }
}
