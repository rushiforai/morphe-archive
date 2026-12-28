package app.schweizerle.extension.beeper.settings;

import android.content.Context;
import android.graphics.Rect;
import android.os.Build;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

import app.schweizerle.extension.beeper.InboxFinish;
import app.schweizerle.extension.beeper.Landscape;
import app.schweizerle.extension.beeper.settings.LookStore.Look;
import app.schweizerle.extension.beeper.settings.Variants.Variant;

import static app.schweizerle.extension.beeper.settings.Options.*;

/** Below the stage, one thing at a time: the looks, the parts of a screen, or the options of one part. */
final class ToolPanel extends LinearLayout {
    interface Host {
        Draft draft();

        /** A value moves under the finger. */
        void onLive(Draft next);

        /** The finger let go. One step for undo. */
        void onCommit();

        /** Another card was chosen. */
        void onPick(Draft next);

        /** A part of the shown screen, or null for the list of them. */
        void onOpen(Tool part);

        List<Look> looks();

        void onSaveLook();

        void onRemoveLook(Look look);
    }

    private static final int SIDE = Controls.SIDE, ROW = 52;
    private static final long TURN_MS = 180L;

    private final Host host;
    private final StageArt art;
    private final List<Rail> rails = new ArrayList<>();
    private Tool.Screen screen;
    private Tool part;
    private List<Look> looks;
    private SegmentedControl effects;
    private TextView hint, save;
    private LinearLayout details;
    /** Whether the fine tuning is unfolded. It stays that way from part to part. */
    private boolean fine;

    ToolPanel(Context context, Host host, boolean night) {
        super(context);
        this.host = host;
        art = new StageArt(night);
        setOrientation(VERTICAL);
    }

    void show(Tool.Screen on, Tool tool) {
        screen = on;
        part = tool;
        rails.clear();
        removeAllViews();
        details = null;
        if (screen == Tool.Screen.LOOKS) looksPage();
        else if (part == null) partsPage();
        else partPage();
    }

    /** Follows the draft after a card was chosen or a step was undone. */
    void refresh() {
        if (screen == Tool.Screen.LOOKS) {
            for (Rail rail : rails) rail.refresh(true);
            refreshLooks();
        } else if (part == null) {
            show(screen, null);
        } else if (details != null) {
            // The first rail stays. Everything below it is built again.
            while (rails.size() > (PartOptions.cards(part) == null ? 0 : 1)) rails.remove(rails.size() - 1);
            for (Rail rail : rails) rail.refresh(true);
            hint.setText(PartOptions.hint(part, host.draft()));
            details.removeAllViews();
            fill(host.draft());
        }
    }

    /** Only the pictures and the selection. The control under the finger stays as it is. */
    void refreshPictures() {
        for (Rail rail : rails) rail.refresh(true);
    }

    // region Looks

    private void looksPage() {
        looks = host.looks();
        LinearLayout head = Ui.row(getContext());
        LinearLayout names = Ui.column(getContext());
        TextView title = Ui.label(getContext(), "Look für alles", 16, Palette.INK);
        title.setTypeface(Ui.MEDIUM);
        title.setAccessibilityHeading(true);
        names.addView(title);
        names.addView(Ui.label(getContext(), "Postfach, Chat und Menüs zusammen", 13, Palette.MUTED));
        head.addView(names, Ui.weight());
        save = Ui.label(getContext(), "", 13.5f, Palette.ACCENT);
        save.setTypeface(Ui.MEDIUM);
        save.setGravity(Gravity.CENTER);
        save.setMinimumHeight(Ui.dp(getContext(), 44));
        save.setPadding(Ui.dp(getContext(), 14), 0, Ui.dp(getContext(), 14), 0);
        save.setOnClickListener(v -> host.onSaveLook());
        head.addView(save);
        addView(head, Ui.margins(getContext(), SIDE, 10, 0));
        Rail rail = looksRail();
        addView(rail, Ui.margins(getContext(), 0, 8, 0));
        Controls controls = new Controls(this, host, this::refresh);
        effects = controls.choice("Effekte", Variants.EFFECTS);
        hint = controls.note("");
        hint.setPadding(0, 0, 0, Ui.dp(getContext(), 12));
        rail.refresh(false);
        refreshLooks();
    }

    private Rail looksRail() {
        Rail rail = new Rail(getContext(), art, null, 84, 104, new Rail.Source() {
            @Override
            public Draft draft(int index) {
                return looks.get(index).on(host.draft());
            }

            @Override
            public boolean isSelected(int index) {
                return looks.get(index).isShownBy(host.draft());
            }

            @Override
            public void onPick(int index) {
                host.onPick(looks.get(index).on(host.draft()));
            }
        });
        for (Look look : looks) {
            View card = rail.add(look.name);
            if (!look.isOwn()) continue;
            card.setOnLongClickListener(v -> {
                host.onRemoveLook(look);
                return true;
            });
        }
        rails.add(rail);
        return rail;
    }

    private void refreshLooks() {
        Draft d = host.draft();
        int level = Variants.indexOf(Variants.EFFECTS, d);
        effects.setSelected(level, true);
        hint.setText(!BACKDROP.get(d) && !GLASS_BARS.get(d) ? "Dieser Look zeigt Beeper im Original, ohne Effekte."
                : level < 0 ? "Eigene Abstimmung aus den Feinheiten." : Variants.EFFECTS.get(level).hint);
        boolean saved = looks.stream().anyMatch(look -> look.isOwn() && look.isShownBy(d));
        save.setText(saved ? "Gesichert" : "Sichern");
        save.setContentDescription(saved ? "Dieser Look ist gesichert" : "Diesen Look sichern");
        save.setEnabled(!saved);
        save.setTextColor(saved ? Palette.MUTED : Palette.ACCENT);
        save.setBackground(saved ? null : Ui.rounded(getContext(), Palette.BUTTON, 0, 13));
    }

    // endregion
    // region Parts of a screen

    private void partsPage() {
        for (Tool tool : screen.tools()) addView(entry(tool), Ui.margins(getContext(), 0, getChildCount() == 0 ? 6 : 0, 0));
        Controls controls = new Controls(this, host, this::refresh);
        if (screen == Tool.Screen.MENUS) {
            controls.add(CORNER_SCALE);
            controls.note("Die Ecken gelten auch für Nachrichten und Eingabefeld. 100 % ist das Original.");
        }
        controls.note("Du kannst auch direkt in die Vorschau tippen. Halten zeigt den Stand vor deinen Änderungen.")
                .setPadding(0, 0, 0, Ui.dp(getContext(), 14));
    }

    /** A line with the name of a part and what is chosen there. */
    private View entry(Tool tool) {
        String value = PartOptions.summary(tool, host.draft());
        LinearLayout row = Ui.row(getContext());
        row.setMinimumHeight(Ui.dp(getContext(), ROW));
        row.setPadding(Ui.dp(getContext(), SIDE), 0, Ui.dp(getContext(), 10), 0);
        row.setBackground(Ui.pressable());
        row.addView(new SectionIcon(getContext(), tool.glyph), Ui.dp(getContext(), 26), Ui.dp(getContext(), 26));
        TextView title = Ui.label(getContext(), tool.title, 15.5f, Palette.INK);
        title.setTypeface(Ui.MEDIUM);
        title.setPadding(Ui.dp(getContext(), 14), 0, Ui.dp(getContext(), 12), 0);
        row.addView(title);
        TextView chosen = Ui.label(getContext(), value, 14, Palette.MUTED);
        chosen.setGravity(Gravity.END);
        chosen.setMaxLines(2);
        row.addView(chosen, Ui.weight());
        row.addView(new SectionIcon(getContext(), SectionIcon.Glyph.NEXT), Ui.dp(getContext(), 26), Ui.dp(getContext(), 26));
        row.setContentDescription(tool.title + ": " + value);
        row.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
            host.onOpen(tool);
        });
        return row;
    }

    // endregion
    // region One part

    private void partPage() {
        addView(back());
        if (PartOptions.needsShaders(part) && Build.VERSION.SDK_INT < 33) {
            new Controls(this, host, this::refresh).note("Dieser Bereich benötigt Android 13 oder höher.");
            return;
        }
        List<Variant> cards = PartOptions.cards(part);
        if (cards != null) {
            boolean scene = part == Tool.INBOX_SCENE || part == Tool.CHAT_SCENE;
            addView(rail(part, cards, scene ? 86 : 116, scene ? 104 : 74), Ui.margins(getContext(), 0, 2, 0));
        }
        hint = Ui.label(getContext(), PartOptions.hint(part, host.draft()), 13, Palette.MUTED);
        addView(hint, Ui.margins(getContext(), SIDE, cards == null ? 0 : 8, 0));
        details = Ui.column(getContext());
        addView(details, Ui.margins(getContext(), 0, 0, 14));
        for (Rail rail : rails) rail.refresh(false);
        fill(host.draft());
    }

    private View back() {
        LinearLayout row = Ui.row(getContext());
        row.setMinimumHeight(Ui.dp(getContext(), 48));
        row.setPadding(Ui.dp(getContext(), 8), 0, Ui.dp(getContext(), SIDE), 0);
        row.setBackground(Ui.pressable());
        SectionIcon arrow = new SectionIcon(getContext(), SectionIcon.Glyph.NEXT);
        arrow.setRotation(180);
        row.addView(arrow, Ui.dp(getContext(), 30), Ui.dp(getContext(), 30));
        TextView title = Ui.label(getContext(), part.title, 16, Palette.INK);
        title.setTypeface(Ui.MEDIUM);
        title.setPadding(Ui.dp(getContext(), 4), 0, 0, 0);
        row.addView(title);
        row.setContentDescription(part.title + ", zurück zu " + screen.title);
        row.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
            host.onOpen(null);
        });
        return row;
    }

    private void fill(Draft d) {
        PartOptions.basics(new Controls(details, host, this::refresh), part, d);
        LinearLayout more = Ui.column(getContext());
        PartOptions.fine(new Controls(more, host, this::refresh), part, d);
        if (PartOptions.hasHeaderDecor(part, d)) headerDecor(more, d);
        if (more.getChildCount() == 0) return;
        // A single row needs no fold.
        if (details.getChildCount() > 0 || more.getChildCount() > 1) details.addView(fold(more));
        details.addView(more);
    }

    private void headerDecor(LinearLayout into, Draft d) {
        Controls controls = new Controls(into, host, this::refresh);
        controls.heading("Dekor der Kopfzeile");
        Rail rail = rail(Tool.HEADER, Variants.HEADER_DECORS, 116, 74);
        into.addView(rail, Ui.margins(getContext(), 0, 8, 0));
        rail.refresh(false);
        if (!LINK_FINISH.get(d) && !InboxFinish.NONE.equals(HEADER_FINISH.get(d))) controls.add(HEADER_DETAIL);
    }

    /** The line that shows and hides the fine tuning. */
    private View fold(View inner) {
        LinearLayout row = Ui.row(getContext());
        row.setMinimumHeight(Ui.dp(getContext(), 48));
        row.setPadding(Ui.dp(getContext(), SIDE), 0, Ui.dp(getContext(), 10), 0);
        row.setBackground(Ui.pressable());
        TextView title = Ui.label(getContext(), "Feinheiten", 14, Palette.ACCENT);
        title.setTypeface(Ui.MEDIUM);
        row.addView(title, Ui.weight());
        SectionIcon arrow = new SectionIcon(getContext(), SectionIcon.Glyph.NEXT);
        row.addView(arrow, Ui.dp(getContext(), 26), Ui.dp(getContext(), 26));
        arrow.setRotation(fine ? -90 : 90);
        inner.setVisibility(fine ? VISIBLE : GONE);
        row.setStateDescription(fine ? "Geöffnet" : "Geschlossen");
        row.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
            fine = !fine;
            inner.setVisibility(fine ? VISIBLE : GONE);
            row.setStateDescription(fine ? "Geöffnet" : "Geschlossen");
            arrow.animate().rotation(fine ? -90 : 90).setDuration(Landscape.motion(true) ? TURN_MS : 0).start();
            if (fine) inner.post(() -> inner.requestRectangleOnScreen(new Rect(0, 0, inner.getWidth(), inner.getHeight())));
        });
        return row;
    }

    private Rail rail(Tool window, List<Variant> cards, int width, int height) {
        Rail rail = new Rail(getContext(), art, window, width, height, new Rail.Source() {
            @Override
            public Draft draft(int index) {
                return host.draft().with(cards.get(index).values);
            }

            @Override
            public boolean isSelected(int index) {
                return cards.get(index).isIn(host.draft());
            }

            @Override
            public void onPick(int index) {
                host.onPick(host.draft().with(cards.get(index).values));
            }
        });
        for (Variant card : cards) rail.add(card.label);
        rails.add(rail);
        return rail;
    }

    // endregion
}
