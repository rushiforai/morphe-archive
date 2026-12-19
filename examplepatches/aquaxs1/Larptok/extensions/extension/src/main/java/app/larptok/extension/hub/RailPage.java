package app.larptok.extension.hub;

import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.Arrays;
import java.util.List;

import app.larptok.extension.custom.RailOrder;

/** The feed buttons' order: move each one up or down. Applies to the feed at once. */
final class RailPage extends HubPage {
    static final String TITLE = "Feed-Knöpfe";

    private LinearLayout rows;

    RailPage(LarptokHubActivity activity, Ui ui) {
        super(activity, ui);
    }

    @Override
    String title() {
        return TITLE;
    }

    @Override
    View content() {
        LinearLayout list = new LinearLayout(activity);
        list.setOrientation(LinearLayout.VERTICAL);
        list.addView(ui.paragraph("Die Knöpfe rechts im Feed, von oben nach unten. Mit den Pfeilen "
                + "verschieben; der Feed zeigt die neue Reihenfolge sofort."));
        rows = new LinearLayout(activity);
        rows.setOrientation(LinearLayout.VERTICAL);
        list.addView(rows);
        fill();
        ScrollView scroll = new ScrollView(activity);
        scroll.addView(list);
        return scroll;
    }

    private void fill() {
        rows.removeAllViews();
        final List<String> order = RailOrder.order();
        for (int i = 0; i < order.size(); i++) {
            final int index = i;
            String label = RailOrder.LABELS[Arrays.asList(RailOrder.DEFAULT).indexOf(order.get(i))];
            LinearLayout row = new LinearLayout(activity);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(ui.dp(16), ui.dp(6), ui.dp(8), ui.dp(6));
            TextView number = ui.text((i + 1) + ".", 16, ui.secondary);
            number.setMinWidth(ui.dp(28));
            row.addView(number);
            TextView name = ui.text(label, 16, ui.primary);
            row.addView(name, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            row.addView(arrow("▲", i > 0, new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    move(order, index, index - 1);
                }
            }));
            row.addView(arrow("▼", i < order.size() - 1, new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    move(order, index, index + 1);
                }
            }));
            rows.addView(row);
        }
    }

    private View arrow(String glyph, boolean enabled, View.OnClickListener onClick) {
        TextView button = ui.button(glyph, onClick);
        button.setEnabled(enabled);
        button.setAlpha(enabled ? 1f : 0.3f);
        button.setTypeface(Typeface.DEFAULT);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ui.dp(48), ui.dp(40));
        params.setMargins(ui.dp(4), 0, ui.dp(4), 0);
        button.setLayoutParams(params);
        return button;
    }

    private void move(List<String> order, int from, int to) {
        String item = order.remove(from);
        order.add(to, item);
        RailOrder.setOrder(order);
        fill();
    }

    @Override
    View actions() {
        LinearLayout bar = new LinearLayout(activity);
        bar.setPadding(ui.dp(16), ui.dp(8), ui.dp(16), ui.dp(12));
        bar.addView(ui.button("Wie bei TikTok", new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                RailOrder.setOrder(Arrays.asList(RailOrder.DEFAULT));
                fill();
            }
        }), new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return bar;
    }
}
