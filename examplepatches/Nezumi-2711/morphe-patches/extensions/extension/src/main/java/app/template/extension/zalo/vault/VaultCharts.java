package app.template.extension.zalo.vault;

import android.content.Context;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.function.IntConsumer;

import app.template.extension.zalo.ui.ZaloUi;

/** Bars made of plain views. A colour means the same kind of file in every chart. */
final class VaultCharts {
    private VaultCharts() { }

    /** By {@link VaultEntry.Kind}; neighbours stay apart for colour-blind eyes, unknown is grey. */
    private static final int[] KINDS = { 0xFF257DE0, 0xFFF47230, 0xFF00B894, 0xFFF2A600, 0xFFEE7FAC, 0xFFA3A8B0 };
    private static final int[] KINDS_DARK = { 0xFF338CED, 0xFFE76624, 0xFF00A888, 0xFFD28E05, 0xFFE24D8B, 0xFF767B83 };
    /** By {@link VaultStatus.Waiting}; none of the kinds' colours, except grey for files about to go. */
    private static final int[] WAITING = { 0xFF008A17, 0xFF6A4CE2, 0xFFEC4647, 0xFFA3A8B0 };
    private static final int[] WAITING_DARK = { 0xFF0AAC23, 0xFF9887EF, 0xFFEB6263, 0xFF767B83 };

    static int[] kindColors(boolean dark) {
        return dark ? KINDS_DARK : KINDS;
    }

    static int[] waitingColors(boolean dark) {
        return dark ? WAITING_DARK : WAITING;
    }

    /** One bar split by {@code values}; {@code onTap} (may be null) gets the index of the tapped part. */
    static LinearLayout split(Context context, long[] values, int[] colors, String[] labels, IntConsumer onTap) {
        LinearLayout bar = parts(context, values, colors, false);
        ZaloUi.clipRounded(bar, ZaloUi.px(context, 6));
        for (int child = 0; child < bar.getChildCount(); child++) {
            View part = bar.getChildAt(child);
            int index = (Integer) part.getTag();
            part.setContentDescription(labels[index]);
            if (onTap != null) part.setOnClickListener(view -> onTap.accept(index));
        }
        return bar;
    }

    /** The parts of a bar, 2dp apart, sized by weight; left to right, or bottom to top. */
    static LinearLayout parts(Context context, long[] values, int[] colors, boolean upwards) {
        LinearLayout bar = new LinearLayout(context);
        bar.setOrientation(upwards ? LinearLayout.VERTICAL : LinearLayout.HORIZONTAL);
        long total = Math.max(1, VaultTotals.sum(values));
        for (int index = 0; index < values.length; index++) {
            if (values[index] <= 0) continue;
            View part = new View(context);
            part.setBackgroundColor(colors[index]);
            part.setTag(index);
            // At least 1%: a small part stays visible.
            float weight = Math.max(0.01f, (float) values[index] / total);
            LinearLayout.LayoutParams params = upwards
                ? new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, weight)
                : new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, weight);
            if (bar.getChildCount() > 0) {
                if (upwards) params.bottomMargin = ZaloUi.px(context, 2);
                else params.leftMargin = ZaloUi.px(context, 2);
            }
            bar.addView(part, upwards ? 0 : bar.getChildCount(), params);
        }
        return bar;
    }

    /** Colour, name and value of each part, two per line. {@code onTap} may be null. */
    static LinearLayout legend(Context context, boolean dark, String[] names, String[] values, int[] colors, IntConsumer onTap) {
        LinearLayout legend = new LinearLayout(context);
        legend.setOrientation(LinearLayout.VERTICAL);
        LinearLayout line = null;
        int shown = 0;
        for (int index = 0; index < names.length; index++) {
            if (values[index] == null) continue;
            boolean left = shown++ % 2 == 0;
            if (left) {
                line = new LinearLayout(context);
                legend.addView(line);
            }
            LinearLayout item = new LinearLayout(context);
            item.setGravity(Gravity.CENTER_VERTICAL);
            item.setMinimumHeight(ZaloUi.px(context, 36));
            VaultViews.addDot(item, colors[index]);
            TextView name = VaultViews.text(context, dark, names[index], 13);
            name.setSingleLine(true);
            name.setEllipsize(TextUtils.TruncateAt.END);
            item.addView(name, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
            item.addView(VaultViews.bold(VaultViews.text(context, dark, values[index], 13)));
            int tapped = index;
            if (onTap != null) item.setOnClickListener(view -> onTap.accept(tapped));
            LinearLayout.LayoutParams half = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1);
            half.leftMargin = left ? 0 : ZaloUi.px(context, 16);
            line.addView(item, half);
        }
        if (shown % 2 == 1) {
            LinearLayout.LayoutParams half = new LinearLayout.LayoutParams(0, 1, 1);
            half.leftMargin = ZaloUi.px(context, 16);
            line.addView(new View(context), half);
        }
        return legend;
    }

    /** One stacked column per row of {@code values}; the {@code selected} one shows its value. */
    static LinearLayout columns(Context context, boolean dark, long[][] values, String[] names, int[] colors, int selected,
            IntConsumer onTap) {
        long max = 1;
        for (long[] column : values) max = Math.max(max, VaultTotals.sum(column));
        int height = ZaloUi.px(context, 96);
        LinearLayout chart = new LinearLayout(context);
        for (int index = 0; index < values.length; index++) {
            long total = VaultTotals.sum(values[index]);
            String size = total == 0 ? "0" : ZVaultSettings.formatSize(total);
            LinearLayout column = new LinearLayout(context);
            column.setOrientation(LinearLayout.VERTICAL);
            column.setGravity(Gravity.CENTER_HORIZONTAL | Gravity.BOTTOM);
            column.setMinimumHeight(height + ZaloUi.px(context, 44));
            TextView value = VaultViews.text(context, dark, size, 12);
            value.setSingleLine(true);
            value.setGravity(Gravity.CENTER);
            value.setVisibility(index == selected ? View.VISIBLE : View.INVISIBLE);
            column.addView(value);
            LinearLayout bar = parts(context, values[index], colors, true);
            ZaloUi.clipRounded(bar, ZaloUi.px(context, 4));
            bar.setAlpha(index == selected ? 1 : 0.5f);
            column.addView(bar, new LinearLayout.LayoutParams(ZaloUi.px(context, 26),
                total == 0 ? 0 : Math.max(ZaloUi.px(context, 2), (int) (height * total / max))));
            View base = new View(context);
            base.setBackgroundColor(ZaloUi.divider(context, dark));
            column.addView(base, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, ZaloUi.px(context, 1))));
            TextView name = ZVaultSettings.small(context, dark, names[index], 12);
            name.setGravity(Gravity.CENTER);
            column.addView(name);
            column.setContentDescription(names[index] + ": " + size);
            int tapped = index;
            column.setOnClickListener(view -> onTap.accept(tapped));
            chart.addView(column, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        }
        return chart;
    }

    /** Name, a bar as long as its share of {@code max}, and the size. */
    static LinearLayout row(Context context, boolean dark, String name, long[] values, long max, int[] colors, Runnable onTap) {
        LinearLayout row = new LinearLayout(context);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(ZaloUi.px(context, 44));
        TextView label = VaultViews.text(context, dark, name, 13);
        label.setSingleLine(true);
        // The end of a file name tells more than its middle.
        label.setEllipsize(TextUtils.TruncateAt.MIDDLE);
        row.addView(label, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 0.36f));
        long total = VaultTotals.sum(values);
        LinearLayout.LayoutParams middle = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 0.42f);
        middle.leftMargin = middle.rightMargin = ZaloUi.px(context, 10);
        row.addView(VaultViews.share(parts(context, values, colors, false), (float) total / Math.max(1, max), 14), middle);
        TextView size = VaultViews.bold(VaultViews.text(context, dark, ZVaultSettings.formatSize(total), 13));
        size.setSingleLine(true);
        size.setGravity(Gravity.END);
        row.addView(size, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 0.22f));
        row.setOnClickListener(view -> onTap.run());
        return row;
    }

}
