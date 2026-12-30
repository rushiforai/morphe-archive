package app.template.extension.samsungkeyboard.controls;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.res.ColorStateList;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.LinearLayout;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * The "Text editing buttons and their order" page of Patch settings: every text editing button with a tick to show it and two
 * buttons to move it. Each change is saved at once in the page's own preferences ({@link EditOrder}) and shows the next
 * time the row opens. The Patch settings screen makes the page through {@link #create} (a page row, see
 * docs/heval-controls.md).
 */
@SuppressWarnings("unused")
public final class TextEditingPage extends KeyboardPage {
    private static final String TITLE = "Text editing buttons and their order";
    private static final String INTRO = "Tick the buttons you want and use the arrows to move them. The first one is on the left. "
            + "Close always stays, so you can get back to the toolbar. Undo and Redo work in apps that support them. "
            + "Change case turns selected text into small letters, Capitals At Each Word or ALL CAPITALS.";

    private final LinearLayout list;
    private final Map<EditButton, Row> rows = new EnumMap<>(EditButton.class);
    private EditOrder order;

    /** One button's row and the two views that change when it moves. */
    private static final class Row {
        final LinearLayout view;
        final ImageView up, down;

        Row(LinearLayout view, ImageView up, ImageView down) {
            this.view = view;
            this.up = up;
            this.down = down;
        }
    }

    /** Called by the Patch settings screen, by reflection. */
    public static View create(Activity activity, Runnable close, Runnable restart, int[] colors) {
        return new TextEditingPage(activity, close, colors).build();
    }

    private TextEditingPage(Activity activity, Runnable close, int[] colors) {
        super(activity, close, colors);
        list = card();
    }

    private View build() {
        LinearLayout content = content(INTRO);
        content.addView(list);
        content.addView(resetButton());
        show(EditOrder.read(activity));
        return page(TITLE, content);
    }

    /** Lists [shown] from scratch. */
    private void show(EditOrder shown) {
        order = shown;
        rows.clear();
        list.removeAllViews();
        for (EditButton button : order.all()) {
            Row row = row(button);
            rows.put(button, row);
            list.addView(row.view);
        }
        showEnds();
    }

    private Row row(EditButton button) {
        String name = button.label(activity);
        LinearLayout view = new LinearLayout(activity);
        view.setGravity(Gravity.CENTER_VERTICAL);
        view.setPaddingRelative(dp(16), dp(4), dp(4), dp(4));

        ImageView icon = new ImageView(activity);
        icon.setImageDrawable(glyph(button.glyph, button.mirrors()));
        view.addView(icon);

        CheckBox tick = new CheckBox(activity);
        tick.setText(name);
        tick.setTextSize(16);
        tick.setTextColor(colors[TEXT]);
        tick.setButtonTintList(new ColorStateList(new int[][] {{android.R.attr.state_checked}, {}}, new int[] {colors[ACCENT], colors[SECONDARY]}));
        tick.setMinHeight(dp(48));
        tick.setPaddingRelative(dp(8), 0, dp(8), 0);
        tick.setChecked(order.isShown(button));
        tick.setEnabled(button.canHide());
        if (!button.canHide()) tick.setAlpha(0.6f);
        tick.setOnCheckedChangeListener((changed, on) -> {
            order.show(button, on);
            order.save(activity);
        });
        LinearLayout.LayoutParams wide = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        wide.setMarginStart(dp(12));
        view.addView(tick, wide);

        ImageView up = iconButton(EditGlyph.UP, "Move " + name + " up", false, clicked -> move(button, -1));
        ImageView down = iconButton(EditGlyph.DOWN, "Move " + name + " down", false, clicked -> move(button, 1));
        view.addView(up);
        view.addView(down);
        return new Row(view, up, down);
    }

    private void move(EditButton button, int by) {
        int to = order.all().indexOf(button) + by;
        if (to < 0 || to >= rows.size()) return;
        // The other row jumps over this one, which stays in the window: TalkBack keeps its place on the tapped button.
        EditButton other = order.all().get(to);
        if (!order.move(button, by)) return;
        order.save(activity);
        View passed = rows.get(other).view;
        list.removeView(passed);
        list.addView(passed, order.all().indexOf(other));
        showEnds();
        rows.get(button).view.announceForAccessibility(button.label(activity) + ", " + (to + 1) + " of " + rows.size());
    }

    /** The first button cannot go up and the last one cannot go down. */
    private void showEnds() {
        List<EditButton> all = order.all();
        for (int i = 0; i < all.size(); i++) {
            Row row = rows.get(all.get(i));
            enable(row.up, i > 0);
            enable(row.down, i < all.size() - 1);
        }
    }

    private static void enable(View button, boolean on) {
        button.setEnabled(on);
        button.setAlpha(on ? 1f : 0.3f);
    }

    private View resetButton() {
        return outlineButton("Reset the buttons", view -> new AlertDialog.Builder(activity)
                .setTitle("Reset the buttons?")
                .setMessage("The usual buttons are shown again, in the usual order. Undo, Redo and Change case are hidden again.")
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton("Reset", (dialog, which) -> {
                    show(EditOrder.parse(null));
                    order.save(activity);
                })
                .show());
    }
}
