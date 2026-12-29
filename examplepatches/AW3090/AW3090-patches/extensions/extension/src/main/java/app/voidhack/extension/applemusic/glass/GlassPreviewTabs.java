package app.voidhack.extension.applemusic.glass;

import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import app.voidhack.extension.applemusic.appearance.SettingsPage;

import java.util.ArrayList;
import java.util.List;

/** Standalone tablet row. The real top bar's controller measures and animates these local tabs. */
final class GlassPreviewTabs extends FrameLayout implements GlassRowLayout {
    private final List<View> items = new ArrayList<>();
    private final LinearLayout menu;
    private final List<MenuItem> rows = new ArrayList<>();
    private final GlassTopNav controller;
    final FrameLayout drawer;

    GlassPreviewTabs(SettingsPage page, GlassPreview preview, boolean compact) {
        super(page.activity);
        setClipChildren(false);
        View glass = new View(getContext());
        addView(glass, new LayoutParams(-1, -1));
        menu = new LinearLayout(getContext());
        addView(menu, new LayoutParams(-2, -1));
        ViewGroup panel = GlassPreviewNavigation.inflate(page, "drawer");
        drawer = makeDrawer(page, preview, panel);
        controller = new GlassTopNav(glass, menu, preview, preview.backdrop(glass));
        controller.useAsBackground();

        View open = new View(getContext()) {
            private final Paint ink = new Paint(Paint.ANTI_ALIAS_FLAG);
            @Override protected void onDraw(Canvas canvas) {
                ink.setColor(page.primary);
                ink.setStrokeWidth(1.5f * getResources().getDisplayMetrics().density);
                ink.setStrokeCap(Paint.Cap.ROUND);
                for (int i = -1; i <= 1; i++) {
                    float y = getHeight() / 2f + i * page.dp(5);
                    canvas.drawLine(getWidth() / 2f - page.dp(9), y, getWidth() / 2f + page.dp(9), y, ink);
                }
            }
        };
        open.setContentDescription(string("show_navigation_drawer"));
        open.setOnClickListener(v -> drawer.setVisibility(VISIBLE));
        menu.addView(open, new LinearLayout.LayoutParams(page.dp(48), -1));
        items.add(open);

        Menu tabs = GlassPreviewNavigation.configure(panel);
        ColorStateList colors = new ColorStateList(new int[][]{{android.R.attr.state_selected}, {}},
                new int[]{controller.activeColor(), page.primary});
        int selected = 1;
        for (int i = 0; i < tabs.size(); i++) {
            MenuItem item = tabs.getItem(i);
            if (!item.isVisible()) continue;
            String title = item.getTitle().toString();
            int index = items.size();
            View tab;
            if ("search_fragment_deprecated".equals(getResources().getResourceEntryName(item.getItemId()))) {
                ImageView search = new ImageView(getContext());
                search.setContentDescription(title);
                search.setImageDrawable(item.getIcon().getConstantState().newDrawable().mutate());
                search.setImageTintList(colors);
                int padding = page.dp(12);
                search.setPadding(padding, padding, padding, padding);
                menu.addView(search, new LinearLayout.LayoutParams(page.dp(48), -1));
                tab = search;
            } else {
                TextView label = page.text(title, 15, true, page.primary);
                label.setGravity(Gravity.CENTER);
                label.setSingleLine();
                label.setEllipsize(TextUtils.TruncateAt.END);
                label.setTextColor(colors);
                int padding = page.dp(compact ? 9 : 20);
                label.setPadding(padding, 0, padding, 0);
                menu.addView(label, new LinearLayout.LayoutParams(-2, -1, 1));
                tab = label;
            }
            tab.setOnClickListener(v -> select(index));
            items.add(tab);
            item.setCheckable(true).setOnMenuItemClickListener(clicked -> {
                select(index);
                return true;
            });
            rows.add(item);
            if (item.isChecked()) selected = index;
        }
        controller.bindRow(this, items.subList(1, items.size()), tab -> ((View) tab).performClick());
        if (items.size() > 1) select(selected);
    }

    @Override protected void onMeasure(int widthSpec, int heightSpec) {
        // Only the row defines the pill width. Both the glass and the touch overlay fill that span.
        menu.measure(widthSpec, heightSpec);
        super.onMeasure(MeasureSpec.makeMeasureSpec(menu.getMeasuredWidth(), MeasureSpec.EXACTLY), heightSpec);
    }

    private void select(int index) {
        for (int i = 1; i < items.size(); i++) {
            items.get(i).setSelected(i == index);
            rows.get(i - 1).setChecked(i == index);
        }
        controller.selectTab(items.get(index));
        drawer.setVisibility(GONE);
    }

    private FrameLayout makeDrawer(SettingsPage page, GlassPreview preview, ViewGroup panel) {
        FrameLayout overlay = new FrameLayout(getContext());
        overlay.setContentDescription(string("close_drawer"));
        overlay.setOnClickListener(v -> overlay.setVisibility(GONE));
        overlay.setVisibility(GONE);
        GlassDrawable material = new GlassDrawable(panel, preview.backdrop(panel));
        panel.setBackground(material);
        panel.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or, ob) ->
                material.setTransitionShape(new Rect(0, 0, r - l, b - t), page.dp(20)));
        LayoutParams params = new LayoutParams(page.dp(260), -1, Gravity.START);
        params.setMargins(page.dp(8), page.dp(8), page.dp(8), page.dp(8));
        overlay.addView(panel, params);
        return overlay;
    }

    private String string(String name) {
        return getContext().getString(getResources().getIdentifier(name, "string", getContext().getPackageName()));
    }

    @Override public List<?> glassRowChildren() { return items; }

    @Override public long glassChildOffset(Object child) {
        return (long) Float.floatToIntBits(((View) child).getLeft()) << 32;
    }

    @Override public long glassChildSize(Object child) {
        View tab = (View) child;
        return ((long) tab.getWidth() << 32) | tab.getHeight();
    }
}
