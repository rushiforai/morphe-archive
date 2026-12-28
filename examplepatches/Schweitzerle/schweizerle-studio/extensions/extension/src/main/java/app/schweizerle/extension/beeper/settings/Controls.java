package app.schweizerle.extension.beeper.settings;

import android.content.Context;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.List;

import app.schweizerle.extension.beeper.settings.Variants.Variant;

import static app.schweizerle.extension.beeper.settings.Options.*;

/** Writes sliders, switches and short choices into a column. */
final class Controls {
    static final int SIDE = 16;
    private static final int TITLE = 92, GAP = 9, COLUMNS_MAX_FONT_SCALE = 130;

    private final Context context;
    private final LinearLayout into;
    private final ToolPanel.Host host;
    private final Runnable rebuild;

    /** @param rebuild called after a switch that decides which other controls make sense */
    Controls(LinearLayout into, ToolPanel.Host host, Runnable rebuild) {
        this.context = into.getContext();
        this.into = into;
        this.host = host;
        this.rebuild = rebuild;
    }

    /** Sliders and switches in two columns. With large text they stand below each other. */
    void add(Object... options) {
        int columns = options.length > 1 && !hasLargeText() ? 2 : 1;
        LinearLayout row = null;
        for (int i = 0; i < options.length; i++) {
            if (i % columns == 0) {
                row = Ui.row(context);
                into.addView(row, Ui.margins(context, SIDE, GAP, 0));
            }
            LinearLayout.LayoutParams size = Ui.weight();
            if (i % columns != 0) size.leftMargin = Ui.dp(context, GAP);
            row.addView(options[i] instanceof Range ? slider((Range) options[i]) : toggle((Toggle) options[i]), size);
        }
        if (columns == 2 && options.length % 2 == 1) {
            LinearLayout.LayoutParams gap = Ui.weight();
            gap.leftMargin = Ui.dp(context, GAP);
            row.addView(new View(context), gap);
        }
    }

    /** A few words next to each other, for choices the stage shows better than a card could. */
    SegmentedControl choice(String title, List<Variant> choices) {
        SegmentedControl control = segments(choices);
        if (hasLargeText()) {
            heading(title);
            into.addView(control, Ui.margins(context, SIDE, 6, 0));
            return control;
        }
        // The title in front, so several choices line up below each other.
        LinearLayout row = Ui.row(context);
        TextView view = Ui.label(context, title, 13, Palette.INK);
        view.setTypeface(Ui.MEDIUM);
        view.setAccessibilityHeading(true);
        row.addView(view, Ui.dp(context, TITLE), Ui.WRAP);
        row.addView(control, Ui.weight());
        into.addView(row, Ui.margins(context, SIDE, 8, 0));
        return control;
    }

    void heading(String title) {
        TextView view = Ui.label(context, title, 13, Palette.INK);
        view.setTypeface(Ui.MEDIUM);
        view.setAccessibilityHeading(true);
        into.addView(view, Ui.margins(context, SIDE, 14, 0));
    }

    TextView note(String message) {
        TextView view = Ui.label(context, message, 13, Palette.MUTED);
        into.addView(view, Ui.margins(context, SIDE, 9, 0));
        return view;
    }

    private boolean hasLargeText() {
        return context.getResources().getConfiguration().fontScale * 100 > COLUMNS_MAX_FONT_SCALE;
    }

    private SegmentedControl segments(List<Variant> choices) {
        SegmentedControl control = new SegmentedControl(context,
                choices.stream().map(choice -> choice.label).toArray(String[]::new));
        control.setSelected(Variants.indexOf(choices, host.draft()), false);
        control.setListener(index -> host.onPick(host.draft().with(choices.get(index).values)));
        return control;
    }

    private View slider(Range option) {
        LevelSlider slider = new LevelSlider(context, option);
        slider.setFraction((option.get(host.draft()) - option.min) / (option.max - option.min));
        slider.onCommit(host::onCommit);
        slider.setListener(fraction -> {
            float value = Math.round(100 * (option.min + (option.max - option.min) * fraction)) / 100f;
            if (option.get(host.draft()) != value) host.onLive(host.draft().with(values(option.key, value)));
        });
        return slider;
    }

    private View toggle(Toggle option) {
        LinearLayout tile = Ui.row(context);
        tile.setBackground(Ui.rounded(context, Palette.FIELD, 0, 13));
        tile.setPadding(Ui.dp(context, 13), 0, Ui.dp(context, 3), 0);
        tile.setMinimumHeight(Ui.dp(context, LevelSlider.HEIGHT_DP));
        TextView title = Ui.label(context, option.title, 13.5f, Palette.INK);
        title.setTypeface(Ui.MEDIUM);
        tile.addView(title, Ui.weight());
        LampToggle lamp = new LampToggle(context);
        lamp.setOn(option.get(host.draft()));
        tile.setStateDescription(lamp.isOn() ? "An" : "Aus");
        tile.addView(lamp, Ui.dp(context, 54), Ui.dp(context, 44));
        tile.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
            lamp.setOn(!lamp.isOn(), true);
            tile.setStateDescription(lamp.isOn() ? "An" : "Aus");
            host.onLive(host.draft().with(values(option.key, lamp.isOn())));
            host.onCommit();
            if (option == PARTICLES) rebuild.run();
        });
        return tile;
    }
}
