package app.southstar21.extension.instagram.menu;

import android.graphics.Bitmap;
import android.graphics.drawable.Drawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import app.southstar21.extension.instagram.liquidglass.InstagramStyle;
import app.southstar21.extension.instagram.liquidglass.LiquidGlassNavBarPatch;
import app.southstar21.extension.instagram.liquidglass.StyleChips;
import app.southstar21.extension.instagram.liquidglass.StyleIcon;
import app.southstar21.extension.instagram.liquidglass.StylePicture;
import app.southstar21.extension.instagram.liquidglass.StyleStage;
import app.southstar21.extension.instagram.look.LookPatch;
import app.southstar21.extension.instagram.settings.PatchSettings;
import app.southstar21.extension.instagram.settings.Setting;
import app.southstar21.extension.instagram.ui.PatchIcons;
import app.southstar21.extension.instagram.ui.StatusNote;
import app.southstar21.extension.instagram.ui.StoppedNote;
import app.southstar21.extension.shared.settings.Fluid;
import app.southstar21.extension.shared.settings.Motion;
import app.southstar21.extension.shared.settings.Tr;

import java.util.ArrayList;
import java.util.List;

/**
 * Style: solid, Liquid Glass or Material 3 Expressive for all of Instagram, on a page of its own,
 * and the ways to it from the first page and the Navigation bar's. It only picks: every part is
 * still set on its own page. Those of the {@link #patches} that make up the look are led to from
 * here instead of from the first page.
 */
final class StylePages {
    /** What each style is, on the page and at the first start. */
    static final String[] ABOUT = {
            "A plain floating bar and Instagram's own pages. The lightest on your phone, on any Android version.",
            "Blurred, see-through glass on the bar, the header, Reels and menus. Needs Android 12 and works your "
                    + "phone harder.",
            "Bold shapes that spring, in your wallpaper's colors. Nothing is blurred, so it's nearly as light as "
                    + "Solid."};

    private final SettingsMenu menu;
    /** One picture for everything the menu shows. */
    private final StylePicture picture = new StylePicture();

    StylePages(SettingsMenu menu) {
        this.menu = menu;
    }

    static boolean available() {
        return LiquidGlassNavBarPatch.isIncluded();
    }

    /** The patches whose rows are on the Style page and not on the first one; none without it. */
    static List<PatchSettings> patches() {
        List<PatchSettings> here = new ArrayList<>();
        if (!available()) return here;
        for (PatchSettings patch : new PatchSettings[]{LiquidGlassNavBarPatch.SETTINGS, LiquidGlassNavBarPatch.EFFECTS,
                LookPatch.SETTINGS}) {
            if (patch.isIncluded()) here.add(patch);
        }
        return here;
    }

    private int dp(float v) {
        return menu.dp(v);
    }

    private void withPicture(java.util.function.Consumer<Bitmap> then) {
        picture.get(bitmap -> {
            if (!menu.closed()) then.accept(bitmap);
        });
    }

    /** Draws {@code view} again once the picture is there. */
    void redrawWithPicture(View view) {
        withPicture(bitmap -> invalidateAll(view));
    }

    private static void invalidateAll(View view) {
        view.invalidate();
        if (!(view instanceof ViewGroup)) return;
        for (int i = 0; i < ((ViewGroup) view).getChildCount(); i++) invalidateAll(((ViewGroup) view).getChildAt(i));
    }

    void open() {
        Page page = new Page();
        menu.push(page::build, true);
    }

    // region Ways in

    private StyleChips homeChips;
    private int homeChipsFor;

    /** The first page's card: the style in use, and the three as small bars. */
    View homeCard() {
        Fluid.Palette p = menu.pal();
        int style = InstagramStyle.current();
        LinearLayout card = menu.homeCard();
        LinearLayout row = new LinearLayout(menu.activity);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(dp(84));
        row.setPaddingRelative(dp(18), dp(8), dp(14), dp(8));
        LinearLayout labels = new LinearLayout(menu.activity);
        labels.setOrientation(LinearLayout.VERTICAL);
        TextView title = Fluid.text(menu.activity, "Style", 17, p.text, Fluid.REGULAR);
        boolean stopped = false;
        View status = null;
        for (PatchSettings patch : patches()) {
            stopped |= StoppedNote.any(patch.title);
            if (status == null) status = StatusNote.homeLine(menu.activity, p, patch.title);
        }
        labels.addView(stopped ? menu.withStoppedDot(title) : title);
        TextView now = Fluid.value(menu.activity, InstagramStyle.NAMES[style], p);
        now.setMaxLines(2);
        labels.addView(now);
        // What's stopped, or known not to work, of the patches behind this card.
        if (status != null) labels.addView(status);
        row.addView(labels, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        // The bars are drawn once: the page made again (back from another) shows the same ones,
        // unless a setting has changed since.
        int looks = StyleChips.looks();
        if (homeChips == null || homeChipsFor != looks) {
            homeChips = StyleChips.small(menu.activity, p);
            homeChipsFor = looks;
            withPicture(homeChips::setPicture);
        } else {
            detach(homeChips);
            homeChips.setPalette(p);
        }
        homeChips.setChosen(style, false);
        LinearLayout.LayoutParams chipsLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        chipsLp.setMarginStart(dp(8));
        row.addView(homeChips, chipsLp);
        row.setBackground(menu.rowHighlight());
        row.setOnClickListener(v -> {
            if (!menu.animating) open();
        });
        card.addView(row);
        return card;
    }

    /** The style in use with its icon, on the Navigation bar's page and in search. */
    View row() {
        Fluid.Palette p = menu.pal();
        int style = InstagramStyle.current();
        LinearLayout row = new LinearLayout(menu.activity);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(dp(62));
        row.setPaddingRelative(dp(16), dp(10), dp(20), dp(10));
        ImageView icon = new ImageView(menu.activity);
        icon.setImageDrawable(new StyleIcon(menu.activity, style, p, 34));
        row.addView(icon, new LinearLayout.LayoutParams(dp(34), dp(34)));
        LinearLayout.LayoutParams labelsLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        labelsLp.setMarginStart(dp(14));
        row.addView(menu.labels("Style", InstagramStyle.NAMES[style], false), labelsLp);
        TextView change = Fluid.text(menu.activity, "Change", 16, p.accentInk, Fluid.BOLD);
        change.setPaddingRelative(dp(12), 0, 0, 0);
        row.addView(change);
        row.setBackground(menu.rowHighlight());
        row.setOnClickListener(v -> {
            if (!menu.animating) open();
        });
        return row;
    }

    private static void detach(View view) {
        if (view.getParent() instanceof ViewGroup) ((ViewGroup) view.getParent()).removeView(view);
    }

    // endregion

    // region The page

    /** The Style page. Built again it keeps its strip and its bars, so nothing starts over. */
    private final class Page {
        private StyleStage stage;
        private StyleChips chips;
        private int chipsFor;
        private LinearLayout details;

        View build() {
            LinearLayout list = menu.pageList();
            list.addView(menu.bigTitle("Style", "How all of Instagram looks. Tap a style to try it."));

            if (stage == null) {
                stage = new StyleStage(menu.activity, menu.dark);
                withPicture(stage::setPicture);
            } else {
                detach(stage);
                stage.changed();
            }
            LinearLayout.LayoutParams stageLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                    dp(StyleStage.HEIGHT_DP));
            stageLp.topMargin = dp(6);
            list.addView(stage, stageLp);

            int looks = StyleChips.looks();
            if (chips == null || chipsFor != looks) {
                chips = StyleChips.choice(menu.activity, menu.pal(), this::pick);
                chipsFor = looks;
                withPicture(chips::setPicture);
            } else {
                detach(chips);
                chips.setPalette(menu.pal());
            }
            chips.setChosen(InstagramStyle.current(), false);
            LinearLayout card = new LinearLayout(menu.activity);
            card.setBackground(Fluid.card(menu.activity, menu.pal(), Fluid.CARD_RADIUS));
            card.setPadding(dp(6), dp(8), dp(6), dp(10));
            card.addView(chips, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));
            LinearLayout.LayoutParams cardLp = SettingsMenu.matchWrap();
            cardLp.topMargin = dp(12);
            list.addView(card, cardLp);

            details = new LinearLayout(menu.activity);
            details.setOrientation(LinearLayout.VERTICAL);
            fill();
            list.addView(details, SettingsMenu.matchWrap());
            return menu.page("Patches", "Style", list, null);
        }

        private void pick(int style) {
            if (style == InstagramStyle.current() && InstagramStyle.pickedApart().isEmpty() && InstagramStyle.matches()) return;
            change(() -> InstagramStyle.pickStyle(style));
        }

        /** Makes a change: the strip shows it at once, then what's under it follows. */
        private void change(Runnable what) {
            // The switches of the two patches are all called "Enabled".
            for (PatchSettings patch : new PatchSettings[]{LiquidGlassNavBarPatch.SETTINGS, LiquidGlassNavBarPatch.EFFECTS}) {
                menu.restartNames.put(patch.enabled.key, patch.title);
            }
            menu.tracked(InstagramStyle.touched(), what);
            menu.forgetColors();
            chips.setPalette(menu.pal());
            chips.setChosen(InstagramStyle.current(), true);
            chipsFor = StyleChips.looks();
            stage.changed();
            LinearLayout changing = details;
            changing.animate().cancel();
            changing.animate().alpha(0f).setDuration(110).withEndAction(() -> {
                if (changing != details) return;
                fill();
                changing.animate().alpha(1f).setDuration(Motion.SHORT).start();
            }).start();
        }

        private void fill() {
            details.removeAllViews();
            int style = InstagramStyle.current();
            Fluid.Palette p = menu.pal();
            TextView about = menu.footnote(ABOUT[style]);
            about.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 14);
            details.addView(about);
            View note = apartNote(p, style);
            if (note != null) {
                LinearLayout.LayoutParams lp = SettingsMenu.matchWrap();
                lp.topMargin = dp(14);
                details.addView(note, lp);
            }

            details.addView(menu.homeHeading("Parts"));
            LinearLayout parts = menu.homeCard();
            addPatch(parts, LiquidGlassNavBarPatch.SETTINGS, InstagramStyle.barValue(), () -> openBar(null));
            addPart(parts, "header", 0xFF5B606E, InstagramStyle.HEADER);
            add(parts, PatchIcons.topicTile("reels", 0xFFC8478B, menu.density, 34), "Reels",
                    InstagramStyle.reelsValue(), () -> {
                        Setting setting = InstagramStyle.reelsSetting();
                        if (style == InstagramStyle.GLASS) menu.pageBuilders.openStudio(LiquidGlassNavBarPatch.EFFECTS, setting);
                        else openBar(setting);
                    });
            addPart(parts, "send", 0xFF2F6BEB, InstagramStyle.SHARE);
            addPart(parts, "message", 0xFF3E8E57, InstagramStyle.COMMENTS);
            details.addView(parts);

            details.addView(menu.homeHeading("More"));
            LinearLayout more = menu.homeCard();
            PatchSettings glass = LiquidGlassNavBarPatch.EFFECTS, look = LookPatch.SETTINGS;
            addPatch(more, glass, glass.enabled.get() ? "Feel, screen edges and chats" : "Off. Feel, screen edges and chats",
                    () -> menu.pageBuilders.openStudio(glass, null));
            if (look.isIncluded()) {
                addPatch(more, look, look.enabled.get() ? "Colors, fonts and shapes" : "Off. Colors, fonts and shapes",
                        () -> menu.pageBuilders.openStudio(look, null));
            }
            details.addView(more);
        }

        private void addPart(LinearLayout card, String icon, int color, int part) {
            add(card, PatchIcons.topicTile(icon, color, menu.density, 34), InstagramStyle.PART_NAMES[part],
                    InstagramStyle.partValue(part), () -> choosePart(part));
        }

        private void add(LinearLayout card, Drawable tile, String title, String value, Runnable open) {
            if (card.getChildCount() > 0) card.addView(menu.homeDivider(true));
            card.addView(menu.homeRow(tile, true, title, value, null, menu.pal().text, true, open));
        }

        /** A patch's own row, as the first page has them. */
        private void addPatch(LinearLayout card, PatchSettings patch, String value, Runnable open) {
            if (card.getChildCount() > 0) card.addView(menu.homeDivider(true));
            Fluid.Palette p = menu.pal();
            View row = menu.homeRow(PatchIcons.tile(patch, menu.density, 34), true, patch.pageTitle, patch.beta,
                    StoppedNote.any(patch.title), value, null, p.text, true, open);
            View status = StatusNote.homeLine(menu.activity, p, patch.title);
            View words = status != null ? ((ViewGroup) row).getChildAt(1) : null;
            if (words instanceof LinearLayout) ((LinearLayout) words).addView(status);
            card.addView(row);
        }

        private void openBar(Setting reveal) {
            if (reveal != null) menu.pendingReveal = reveal.key;
            menu.push(() -> menu.pageBuilders.buildPatchPage(LiquidGlassNavBarPatch.SETTINGS), true);
        }

        /** Says which parts don't look like the style and why, with the way to change that; null when all do. */
        private View apartNote(Fluid.Palette p, int style) {
            List<Integer> apart = InstagramStyle.pickedApart();
            if (apart.isEmpty() && InstagramStyle.matches()) return null;
            LinearLayout note = new LinearLayout(menu.activity);
            note.setOrientation(LinearLayout.VERTICAL);
            android.graphics.drawable.GradientDrawable shape = new android.graphics.drawable.GradientDrawable();
            shape.setColor(p.accentTint);
            shape.setCornerRadius(dp(Fluid.CARD_RADIUS));
            note.setBackground(shape);
            note.setPadding(dp(18), dp(14), dp(18), dp(4));
            String words;
            if (apart.isEmpty()) {
                words = Tr.f("Not every part looks like %s yet.", InstagramStyle.name(style));
            } else {
                List<String> names = new ArrayList<>();
                for (int part : apart) names.add(Tr.t(InstagramStyle.PART_NAMES[part]));
                words = Tr.f("You picked these on their own, whatever the style: %s.", String.join(", ", names));
            }
            TextView text = Fluid.text(menu.activity, words, 14, p.text, Fluid.REGULAR);
            text.setLineSpacing(0, 1.2f);
            note.addView(text);
            TextView all = Fluid.text(menu.activity, "Follow the style everywhere", 14, p.accentInk, Fluid.BOLD);
            all.setGravity(Gravity.CENTER_VERTICAL);
            all.setMinHeight(dp(44));
            all.setOnClickListener(v -> change(InstagramStyle::followEverywhere));
            Fluid.press(all, 0.98f, 0.98f);
            note.addView(all, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));
            return note;
        }

        /** The sheet of one part: as the style has it, or picked on its own. */
        private void choosePart(int part) {
            Fluid.Palette p = menu.pal();
            LinearLayout sheet = menu.sheets.sheetCard();
            sheet.addView(menu.sheets.sheetTitle(InstagramStyle.PART_NAMES[part]));
            sheet.addView(menu.sheets.sheetText("A part you pick here stays that way when you change the style."));
            int now = InstagramStyle.pick(part), style = InstagramStyle.current();
            int[] picks = {InstagramStyle.FOLLOW, InstagramStyle.SHAPED, InstagramStyle.GLASSY, InstagramStyle.OWN};
            String[] titles = {"Follow the style", "Material 3 Expressive", "Glass", "Instagram's own"};
            String[] about = {Tr.f("Right now that's %s.", Tr.t(style == InstagramStyle.GLASS ? "Glass"
                    : style == InstagramStyle.EXPRESSIVE ? "Material 3 Expressive" : "Instagram's own")),
                    part == InstagramStyle.HEADER ? "Shapes behind the buttons, wavy story rings"
                            : "A flat sheet in the bar's colors, with bold shapes",
                    "Frosted, with the page behind it", "Plain, as it comes"};
            String symbol = part == InstagramStyle.HEADER ? "heart" : part == InstagramStyle.SHARE ? "send" : "message";
            // What the chosen one does, in room for the longest so the sheet keeps its height.
            TextView words = Fluid.text(menu.activity, "", 14, p.sub, Fluid.REGULAR);
            words.setGravity(Gravity.CENTER);
            words.setLineSpacing(0, 1.15f);
            words.setMinHeight(dp(44));
            LinearLayout row = new LinearLayout(menu.activity);
            row.setBaselineAligned(false);
            PartIcon[] icons = new PartIcon[picks.length];
            TextView[] names = new TextView[picks.length];
            int[] chosen = {-1};
            java.util.function.IntConsumer show = to -> {
                int from = chosen[0];
                chosen[0] = to;
                for (int i = 0; i < picks.length; i++) {
                    boolean on = i == to;
                    names[i].setTypeface(on ? Fluid.BOLD : Fluid.REGULAR);
                    names[i].setTextColor(on ? p.text : p.sub);
                    ((View) names[i].getParent()).setContentDescription(
                            Tr.t(titles[i]) + ", " + Tr.t(about[i]) + (on ? Tr.t(", chosen") : ""));
                    PartIcon icon = icons[i];
                    if (from < 0) {
                        icon.setChosen(on ? 1f : 0f);
                    } else if (on || i == from) {
                        android.animation.ValueAnimator ring = android.animation.ValueAnimator.ofFloat(on ? 0f : 1f, on ? 1f : 0f);
                        ring.setDuration(Motion.SHORT);
                        ring.addUpdateListener(a -> icon.setChosen((float) a.getAnimatedValue()));
                        ring.start();
                    }
                }
                words.animate().cancel();
                if (from < 0) {
                    words.setText(Tr.t(about[to]));
                    return;
                }
                words.animate().alpha(0f).setDuration(90).withEndAction(() -> {
                    words.setText(Tr.t(about[to]));
                    words.animate().alpha(1f).setDuration(Motion.SHORT).start();
                }).start();
            };
            int at = 0;
            for (int i = 0; i < picks.length; i++) {
                int index = i;
                if (picks[i] == now) at = i;
                LinearLayout column = new LinearLayout(menu.activity);
                column.setOrientation(LinearLayout.VERTICAL);
                column.setGravity(Gravity.CENTER_HORIZONTAL);
                column.setPadding(dp(2), dp(4), dp(2), dp(4));
                ImageView icon = new ImageView(menu.activity);
                icons[i] = new PartIcon(picks[i], symbol, p, menu.density);
                icon.setImageDrawable(icons[i]);
                column.addView(icon, new LinearLayout.LayoutParams(dp(68), dp(68)));
                TextView name = names[i] = Fluid.text(menu.activity, titles[i], 13, p.text, Fluid.REGULAR);
                name.setGravity(Gravity.CENTER_HORIZONTAL);
                name.setMaxLines(3);
                name.setBreakStrategy(android.text.Layout.BREAK_STRATEGY_BALANCED);
                LinearLayout.LayoutParams nameLp = SettingsMenu.matchWrap();
                nameLp.topMargin = dp(8);
                column.addView(name, nameLp);
                Fluid.press(column, 0.94f, 0.94f);
                column.setOnClickListener(v -> {
                    if (index == chosen[0]) return;
                    show.accept(index);
                    // The page behind the sheet shows it right away, to try another.
                    change(() -> InstagramStyle.pickPart(part, picks[index]));
                });
                row.addView(column, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            }
            show.accept(at);
            LinearLayout.LayoutParams rowLp = SettingsMenu.matchWrap();
            rowLp.setMargins(dp(12), dp(18), dp(12), 0);
            sheet.addView(row, rowLp);
            LinearLayout.LayoutParams wordsLp = SettingsMenu.matchWrap();
            wordsLp.setMargins(dp(24), dp(14), dp(24), 0);
            sheet.addView(words, wordsLp);
            Runnable[] close = new Runnable[1];
            TextView done = menu.sheets.sheetButton("Done", true, () -> close[0].run());
            LinearLayout.LayoutParams doneLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(52));
            doneLp.setMargins(dp(16), dp(10), dp(16), 0);
            sheet.addView(done, doneLp);
            close[0] = menu.sheets.presentSheet(sheet, menu.dark ? 0.45f : 0.3f);
        }
    }

    // endregion
}
