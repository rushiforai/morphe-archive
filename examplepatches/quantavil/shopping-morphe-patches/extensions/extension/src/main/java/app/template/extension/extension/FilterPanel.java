package app.template.extension.extension;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.util.List;

import static app.template.extension.extension.OverlayTheme.dp;
import static app.template.extension.extension.OverlayTheme.outlined;
import static app.template.extension.extension.OverlayTheme.round;
import static app.template.extension.extension.OverlayTheme.text;
import static app.template.extension.extension.OverlayTheme.toast;

/**
 * Bottom sheet listing all remembered filters for the current search, grouped by
 * facet with color swatches, individual chip removal, and live reload.
 */
final class FilterPanel {

    private FilterPanel() {}

    private static WeakReference<Dialog> sOpenDialog;

    static void show(final Activity activity, final Runnable onChanged) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        Dialog prev = sOpenDialog != null ? sOpenDialog.get() : null;
        if (prev != null && prev.isShowing()) return;

        final OverlayTheme theme = OverlayTheme.of(activity);
        final LinearLayout sheet = new LinearLayout(activity);
        final Dialog dialog = OverlayTheme.newBottomSheetDialog(activity, theme, sheet);
        sOpenDialog = new WeakReference<>(dialog);
        sheet.setMinimumHeight(dp(activity, 200));

        final String query = FilterMemory.activeSearchTitle();
        final String reloadBaseUrl = FilterMemory.activeBaseUrl();
        final boolean[] dirty = {false};

        TextView title = text(activity, 18, true, theme.onSurface);
        title.setText("Remembered filters");
        final TextView subtitle = text(activity, 12, false, theme.subtle);
        subtitle.setMaxLines(1);
        subtitle.setEllipsize(TextUtils.TruncateAt.END);

        TextView close = OverlayTheme.closeButton(activity, theme, new Runnable() {
            @Override public void run() { dialog.dismiss(); }
        });
        close.setLayoutParams(new LinearLayout.LayoutParams(dp(activity, 44), dp(activity, 48)));

        LinearLayout top = OverlayTheme.sheetHeader(activity, theme, title, subtitle, close);
        OverlayTheme.attachSheetDragDismiss(activity, dialog, sheet, top);
        sheet.addView(top);

        ScrollView scroll = OverlayTheme.cappedScrollView(activity, 430);
        final LinearLayout list = new LinearLayout(activity);
        list.setOrientation(LinearLayout.VERTICAL);
        list.setPadding(dp(activity, 16), dp(activity, 8), dp(activity, 16), dp(activity, 12));
        scroll.addView(list);
        sheet.addView(scroll, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        sheet.addView(OverlayTheme.divider(activity, theme), new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, dp(activity, 1))));

        final LinearLayout footer = new LinearLayout(activity);
        footer.setOrientation(LinearLayout.HORIZONTAL);
        footer.setGravity(Gravity.CENTER_VERTICAL);
        footer.setPadding(dp(activity, 16), dp(activity, 10), dp(activity, 16), dp(activity, 16));
        sheet.addView(footer, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        final Runnable[] render = new Runnable[1];
        render[0] = new Runnable() {
            @Override public void run() {
                list.removeAllViews();
                List<FilterMemory.FilterItem> items = FilterMemory.activeItems();
                int groups = items.size();
                int selected = FilterMemory.activeSelectionCount();
                subtitle.setText(buildSubtitle(query, groups, selected));

                if (items.isEmpty()) {
                    list.addView(buildEmptyState(activity, theme, query, reloadBaseUrl != null));
                } else {
                    for (int i = 0; i < groups; i++) {
                        View card = buildFacetCard(activity, theme, i, items.get(i),
                            onChanged, dirty, render[0]);
                        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                        if (i > 0) clp.topMargin = dp(activity, 8);
                        list.addView(card, clp);
                    }
                }
                renderFooter(activity, theme, dialog, footer, items.isEmpty(), dirty[0],
                    reloadBaseUrl, onChanged, dirty, render[0]);
            }
        };

        render[0].run();
        dialog.setContentView(sheet);
        OverlayTheme.showBottomSheetWindow(activity, dialog, 0f, true);
    }

    private static String buildSubtitle(String query, int groups, int selected) {
        if (groups == 0) {
            return query.isEmpty() ? "All saved filters cleared" : "Cleared for \"" + query + "\"";
        }
        String count = selected > groups
            ? groups + " groups · " + selected + " selected"
            : groups + (groups == 1 ? " filter" : " filters") + " active";
        return query.isEmpty() ? count : count + " · \"" + query + "\"";
    }

    private static View buildFacetCard(final Activity activity, final OverlayTheme theme,
                                       final int itemIdx, final FilterMemory.FilterItem item,
                                       final Runnable onChanged, final boolean[] dirty,
                                       final Runnable rerender) {
        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(outlined(dp(activity, 12), theme.chip, dp(activity, 1), theme.stroke));

        if (item.values.size() <= 1) {
            card.setPadding(dp(activity, 14), dp(activity, 9), dp(activity, 6), dp(activity, 9));
            LinearLayout row = new LinearLayout(activity);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);

            TextView cat = text(activity, 12, true, theme.subtle);
            cat.setText(item.category);
            cat.setSingleLine(true);
            LinearLayout.LayoutParams catLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            catLp.rightMargin = dp(activity, 8);
            row.addView(cat, catLp);

            FilterMemory.FilterValue single = item.values.get(0);
            if (single.swatchColor != null) {
                row.addView(swatchDot(activity, theme, single.swatchColor), swatchLp(activity, 6));
            }
            TextView val = text(activity, 14, true, theme.onSurface);
            val.setText(single.label);
            row.addView(val, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            TextView remove = removeGlyph(activity, theme, "Remove " + item.category, new Runnable() {
                @Override public void run() {
                    FilterMemory.removeActiveItem(itemIdx);
                    dirty[0] = true;
                    if (onChanged != null) onChanged.run();
                    rerender.run();
                }
            });
            row.addView(remove);
            card.addView(row);
            return card;
        }

        card.setPadding(dp(activity, 14), dp(activity, 10), dp(activity, 12), dp(activity, 12));

        LinearLayout header = new LinearLayout(activity);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);

        TextView cat = text(activity, 12, true, theme.subtle);
        cat.setText(item.category);
        cat.setSingleLine(true);
        header.addView(cat);

        TextView countBadge = text(activity, 11, true, theme.subtle);
        countBadge.setText(String.valueOf(item.values.size()));
        int pillBg = theme.dark ? 0x1FFFFFFF : 0x12000000;
        countBadge.setBackground(round(dp(activity, 99), pillBg));
        countBadge.setPadding(dp(activity, 6), dp(activity, 1), dp(activity, 6), dp(activity, 1));
        LinearLayout.LayoutParams badgeLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        badgeLp.leftMargin = dp(activity, 6);
        header.addView(countBadge, badgeLp);

        header.addView(new View(activity), new LinearLayout.LayoutParams(0, 1, 1f));

        TextView clearCat = text(activity, 12, true, theme.accent);
        clearCat.setText("Clear");
        clearCat.setClickable(true);
        clearCat.setContentDescription("Clear " + item.category);
        clearCat.setPadding(dp(activity, 8), dp(activity, 4), dp(activity, 4), dp(activity, 4));
        clearCat.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                FilterMemory.removeActiveItem(itemIdx);
                dirty[0] = true;
                if (onChanged != null) onChanged.run();
                rerender.run();
            }
        });
        header.addView(clearCat);
        card.addView(header);

        FlowLayout flow = new FlowLayout(activity, dp(activity, 6), dp(activity, 6));
        flow.setPadding(0, dp(activity, 8), 0, 0);
        for (int j = 0; j < item.values.size(); j++) {
            final int valIdx = j;
            FilterMemory.FilterValue fv = item.values.get(j);
            flow.addView(buildValueChip(activity, theme, fv, new Runnable() {
                @Override public void run() {
                    FilterMemory.removeActiveValue(itemIdx, valIdx);
                    dirty[0] = true;
                    if (onChanged != null) onChanged.run();
                    rerender.run();
                }
            }));
        }
        card.addView(flow, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return card;
    }

    private static View buildValueChip(Context c, OverlayTheme theme,
                                       FilterMemory.FilterValue fv, final Runnable onRemove) {
        LinearLayout chip = new LinearLayout(c);
        chip.setOrientation(LinearLayout.HORIZONTAL);
        chip.setGravity(Gravity.CENTER_VERTICAL);
        chip.setMinimumHeight(dp(c, 32));
        chip.setPadding(dp(c, 10), dp(c, 5), dp(c, 8), dp(c, 5));
        chip.setBackground(outlined(dp(c, 8), theme.surface, dp(c, 1), theme.stroke));
        chip.setClickable(true);
        chip.setContentDescription("Remove " + fv.label);

        if (fv.swatchColor != null) {
            chip.addView(swatchDot(c, theme, fv.swatchColor), swatchLp(c, 6));
        }

        TextView label = text(c, 12, true, theme.onSurface);
        label.setText(fv.label);
        label.setMaxLines(1);
        label.setEllipsize(TextUtils.TruncateAt.END);
        chip.addView(label);

        TextView x = text(c, 12, true, theme.subtle);
        x.setText("×");
        LinearLayout.LayoutParams xLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        xLp.leftMargin = dp(c, 6);
        chip.addView(x, xLp);

        chip.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { onRemove.run(); }
        });
        return chip;
    }

    private static View swatchDot(Context c, OverlayTheme theme, int argb) {
        View dot = new View(c);
        GradientDrawable d = new GradientDrawable();
        d.setShape(GradientDrawable.OVAL);
        d.setColor(argb);
        d.setStroke(Math.max(1, dp(c, 1)), theme.stroke);
        dot.setBackground(d);
        return dot;
    }

    private static LinearLayout.LayoutParams swatchLp(Context c, int rightMarginDp) {
        int size = dp(c, 10);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(size, size);
        lp.rightMargin = dp(c, rightMarginDp);
        return lp;
    }

    private static TextView removeGlyph(Context c, OverlayTheme theme, String desc, final Runnable onClick) {
        TextView x = text(c, 14, true, theme.subtle);
        x.setText("✕");
        x.setGravity(Gravity.CENTER);
        x.setContentDescription(desc);
        x.setClickable(true);
        x.setMinWidth(dp(c, 36));
        x.setMinHeight(dp(c, 36));
        x.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { onClick.run(); }
        });
        return x;
    }

    private static View buildEmptyState(Context c, OverlayTheme theme, String query, boolean canReload) {
        LinearLayout box = new LinearLayout(c);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setGravity(Gravity.CENTER_HORIZONTAL);
        box.setBackground(outlined(dp(c, 12), theme.chip, dp(c, 1), theme.stroke));
        box.setPadding(dp(c, 20), dp(c, 22), dp(c, 20), dp(c, 22));

        TextView head = text(c, 14, true, theme.onSurface);
        head.setText(query.isEmpty() ? "No active filters" : "No filters saved for \"" + query + "\"");
        head.setGravity(Gravity.CENTER);
        box.addView(head);

        TextView hint = text(c, 12, false, theme.subtle);
        hint.setText(canReload
            ? "Tap Reload results to refresh this page cleanly."
            : "Search again to load unfiltered results.");
        hint.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hlp.topMargin = dp(c, 4);
        box.addView(hint, hlp);
        return box;
    }

    private static void renderFooter(final Activity activity, final OverlayTheme theme,
                                     final Dialog dialog, LinearLayout footer,
                                     boolean empty, boolean isDirty, final String reloadBaseUrl,
                                     final Runnable onChanged, final boolean[] dirtyFlag,
                                     final Runnable rerender) {
        footer.removeAllViews();
        final boolean canReload = reloadBaseUrl != null && !reloadBaseUrl.isEmpty();

        TextView left = actionButton(activity,
            empty ? "Done" : "Clear all",
            outlined(dp(activity, 12), theme.chip, dp(activity, 1), theme.stroke),
            empty ? theme.onSurface : theme.accent);
        left.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                if (empty) {
                    dialog.dismiss();
                    return;
                }
                FilterMemory.clearCurrent();
                dirtyFlag[0] = true;
                if (onChanged != null) onChanged.run();
                if (!canReload) {
                    toast(activity, "Saved filters cleared — search again to reset");
                    dialog.dismiss();
                    return;
                }
                rerender.run();
            }
        });

        if (!isDirty || !canReload) {
            footer.addView(left, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            return;
        }

        LinearLayout.LayoutParams leftLp = new LinearLayout.LayoutParams(
            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        leftLp.rightMargin = dp(activity, 8);
        footer.addView(left, leftLp);

        TextView reload = actionButton(activity,
            "Reload results",
            round(dp(activity, 12), theme.accent),
            theme.onAccent);
        reload.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                String raw = FilterMemory.activeRaw();
                String target = FilterMemory.buildReloadUrl(reloadBaseUrl, FilterMemory.activeApp(), raw);
                dialog.dismiss();
                if (!ListingReturn.launchPackageUrl(activity, target)) {
                    toast(activity, "Search again to apply updated filters");
                }
            }
        });
        footer.addView(reload, new LinearLayout.LayoutParams(
            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.4f));
    }

    private static TextView actionButton(Context c, String label, GradientDrawable bg, int textColor) {
        TextView btn = new TextView(c);
        btn.setText(label);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        btn.setTypeface(null, android.graphics.Typeface.BOLD);
        btn.setGravity(Gravity.CENTER);
        btn.setSingleLine(true);
        btn.setTextColor(textColor);
        btn.setBackground(bg);
        btn.setMinimumHeight(dp(c, 44));
        btn.setPadding(dp(c, 14), dp(c, 10), dp(c, 14), dp(c, 10));
        btn.setClickable(true);
        return btn;
    }

    /** Lightweight single-purpose wrapping row container for filter value chips. */
    private static final class FlowLayout extends ViewGroup {
        private final int hGap;
        private final int vGap;

        FlowLayout(Context context, int hGap, int vGap) {
            super(context);
            this.hGap = hGap;
            this.vGap = vGap;
        }

        @Override protected void onMeasure(int wSpec, int hSpec) {
            int maxW = MeasureSpec.getMode(wSpec) == MeasureSpec.UNSPECIFIED
                ? Integer.MAX_VALUE : MeasureSpec.getSize(wSpec);
            int padL = getPaddingLeft(), padR = getPaddingRight();
            int availW = Math.max(0, maxW - padL - padR);
            int lineW = 0, lineH = 0, maxLineW = 0;
            int totalH = getPaddingTop() + getPaddingBottom();

            int count = getChildCount();
            for (int i = 0; i < count; i++) {
                View child = getChildAt(i);
                if (child.getVisibility() == GONE) continue;
                int cwSpec = availW > 0
                    ? MeasureSpec.makeMeasureSpec(availW, MeasureSpec.AT_MOST)
                    : MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED);
                child.measure(cwSpec, MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED));
                int cw = child.getMeasuredWidth();
                int ch = child.getMeasuredHeight();
                if (lineW > 0 && availW > 0 && lineW + hGap + cw > availW) {
                    maxLineW = Math.max(maxLineW, lineW);
                    totalH += lineH + vGap;
                    lineW = cw;
                    lineH = ch;
                } else {
                    lineW = lineW == 0 ? cw : lineW + hGap + cw;
                    lineH = Math.max(lineH, ch);
                }
            }
            maxLineW = Math.max(maxLineW, lineW);
            totalH += lineH;
            setMeasuredDimension(
                resolveSize(maxLineW + padL + padR, wSpec),
                resolveSize(totalH, hSpec));
        }

        @Override protected void onLayout(boolean changed, int l, int t, int r, int b) {
            int padL = getPaddingLeft();
            int maxRight = (r - l) - getPaddingRight();
            int x = padL, y = getPaddingTop(), lineH = 0;
            int count = getChildCount();
            for (int i = 0; i < count; i++) {
                View child = getChildAt(i);
                if (child.getVisibility() == GONE) continue;
                int cw = child.getMeasuredWidth();
                int ch = child.getMeasuredHeight();
                if (x > padL && x + cw > maxRight) {
                    x = padL;
                    y += lineH + vGap;
                    lineH = 0;
                }
                child.layout(x, y, x + cw, y + ch);
                x += cw + hGap;
                lineH = Math.max(lineH, ch);
            }
        }
    }
}
