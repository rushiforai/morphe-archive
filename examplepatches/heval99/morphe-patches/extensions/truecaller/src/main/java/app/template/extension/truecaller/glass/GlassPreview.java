/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, version 3.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 *
 * Additional term under GPLv3 Section 7(b): When conveying this material
 * or modified versions, preserve this notice and credit hxreborn for this
 * material in any Appropriate Legal Notices displayed by works containing it.
 */
/*
 * Modified for Heval's Morphe Patches on 2026-12-17 from hxreborn/morphe-patches (commit 51cd782),
 * extensions/shared/src/main/java/app/hxreborn/extension/shared/glass/GlassPreview.java and the tab
 * row of extensions/outlook/.../navigation/NavigationPreview.java: package renamed; the tabs are
 * copied from the app's live floating bar when one exists (generic ones otherwise) and the bar is
 * built with this port's FloatingNavigationView constructor (ids of the preview row, the preview
 * page as the blur source).
 * 2026-12-18: the preview row carries the live bar's colour (or the theme background) as its
 * background, so on Auto the preview glass is tinted like the real bar (the Solid preset showed a
 * see-through preview); the search button is shown but opens nothing. The tabs take the live bar's
 * selected and other colours, so the preview's tab colours follow the same rules as the real bar.
 */
package app.template.extension.truecaller.glass;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;

import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.TypedArray;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

/** A small live preview of the floating bar over a placeholder page, for the Navigation bar page. */
final class GlassPreview extends FrameLayout {

    private static final int PREVIEW_HEIGHT_DP = 136;

    private static final int PREVIEW_RADIUS_DP = 28;

    private static final int BAR_SIDE_MARGIN_DP = 24;

    private static final int BAR_BOTTOM_MARGIN_DP = 8;

    private static final int BAR_HEIGHT_DP = 64;

    private static final int PAGE_PADDING_DP = 16;

    private static final int TILE_BOTTOM_INSET_DP = 4;

    private static final int TILE_GAP_DP = 12;

    private static final int TILE_RADIUS_DP = 20;

    private static final int ICON_DP = 24;

    private static final int LABEL_SP = 11;

    private static final int LABEL_TOP_MARGIN_DP = 2;

    private static final int[][] TILE_COLORS = { { 0xFF1F6F78, 0xFF3A3F8F }, { 0xFFB7793A, 0xFF8E4A2B } };

    private static final float[] TILE_WEIGHTS = { 3f, 2f };

    private static final String[] FALLBACK_TITLES = { "Home", "Search", "Saved", "More" };

    private static final int[] FALLBACK_ICONS = { android.R.drawable.ic_menu_today, android.R.drawable.ic_menu_search,
            android.R.drawable.ic_menu_save, android.R.drawable.ic_menu_more };

    /** The app's floating bar, remembered at install so the preview can show the real tabs. */
    private static WeakReference<FloatingNavigationView> liveBar = new WeakReference<>(null);

    private final FrameLayout screen;

    private final FrameLayout content;

    private final int iconId = View.generateViewId();

    private final int labelId = View.generateViewId();

    private final int textColor;

    private final GradientDrawable outline = new GradientDrawable();

    private FloatingNavigationView bar;

    /** Selected and other tab colours: the live bar's when known, else the page's text colour. */
    private ColorStateList tabColors;

    static void remember(FloatingNavigationView bar) {
        liveBar = new WeakReference<>(bar);
    }

    GlassPreview(Context context, int surfaceColor, int textColor) {
        super(context);
        this.textColor = textColor;
        this.content = new FrameLayout(context);
        this.content.setId(View.generateViewId());
        this.content.addView(placeholderPage(context));
        this.content.setBackgroundColor(surfaceColor);
        this.screen = new FrameLayout(context);
        this.screen.setPivotX(0);
        this.screen.setPivotY(0);
        this.screen.addView(this.content,
                new LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        addView(this.screen);
        this.outline.setCornerRadius(dp(PREVIEW_RADIUS_DP));
        this.outline.setColor(surfaceColor);
        setBackground(this.outline);
        setClipToOutline(true);
        setContentDescription("Navigation bar preview");
        setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        update();
    }

    /** Builds the bar the first time; afterwards re-reads the saved settings into it. */
    void update() {
        if (this.bar != null) {
            this.bar.reload();
            return;
        }
        final Context context = getContext();
        final List<CharSequence> titles = new ArrayList<>();
        final List<Drawable> icons = new ArrayList<>();
        int selected = collectLiveTabs(titles, icons);
        if (titles.isEmpty()) {
            selected = 0;
            for (int index = 0; index < FALLBACK_TITLES.length; index++) {
                titles.add(FALLBACK_TITLES[index]);
                icons.add(context.getDrawable(FALLBACK_ICONS[index]));
            }
        }
        this.tabColors = liveTabColors(this.textColor);
        this.bar = new FloatingNavigationView(context, this.iconId, this.labelId, this.content.getId());
        this.bar.previewOnly();
        final LinearLayout row = createRow(context, titles, icons, selected);
        // The real bar's glass is tinted with the stock bar colour on Auto (moved from its background);
        // the preview row gets the same colour, so opacity and style look the same as on the real bar.
        row.setBackground(barColor(context));
        this.bar.addView(row, new LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Math.round(dp(BAR_HEIGHT_DP))));
        this.bar.clipNavigation();
        final LayoutParams params = new LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM);
        final int side = Math.round(dp(BAR_SIDE_MARGIN_DP));
        params.setMargins(side, 0, side, Math.round(dp(BAR_BOTTOM_MARGIN_DP)));
        this.screen.addView(this.bar, params);
    }

    /** The live bar's selected and other tab colours, else {@code fallback} for both. */
    private static ColorStateList liveTabColors(int fallback) {
        final FloatingNavigationView live = liveBar.get();
        final int selected = (live != null) ? live.stockSelectedColor() : 0;
        final int other = (live != null) ? live.stockOtherColor() : 0;
        if (selected == 0 || other == 0) {
            return ColorStateList.valueOf(fallback);
        }
        return new ColorStateList(new int[][] { { android.R.attr.state_selected }, {} },
                new int[] { selected, other });
    }

    /** A copy of the live bar's colour, else the theme's background colour. */
    private static Drawable barColor(Context context) {
        final FloatingNavigationView live = liveBar.get();
        try {
            final Drawable copy = (live != null) ? live.tintCopy() : null;
            if (copy != null) {
                return copy;
            }
        } catch (Throwable unavailable) {
            // The theme colour below.
        }
        final TypedArray attributes = context.obtainStyledAttributes(new int[] { android.R.attr.colorBackground });
        try {
            return new ColorDrawable(attributes.getColor(0, Color.WHITE));
        } finally {
            attributes.recycle();
        }
    }

    /** Copies the live bar's visible tabs (title and icon); returns the selected index. */
    private static int collectLiveTabs(List<CharSequence> titles, List<Drawable> icons) {
        final FloatingNavigationView live = liveBar.get();
        if (live == null) {
            return 0;
        }
        int selected = 0;
        try {
            for (View item : live.tabItems()) {
                final View icon = item.findViewById(live.iconId());
                final TextView label = firstText(item.findViewById(live.labelId()));
                if (!(icon instanceof ImageView image) || image.getDrawable() == null || label == null) {
                    continue;
                }
                if (item.isSelected()) {
                    selected = titles.size();
                }
                final Drawable.ConstantState state = image.getDrawable().getConstantState();
                icons.add(state != null ? state.newDrawable(item.getResources()) : image.getDrawable());
                titles.add(label.getText());
            }
        } catch (Throwable failure) {
            titles.clear();
            icons.clear();
            return 0;
        }
        return selected;
    }

    private static TextView firstText(View view) {
        if (view instanceof TextView text && text.getText() != null && text.getText().length() > 0) {
            return text;
        }
        if (view instanceof ViewGroup group) {
            for (int index = 0; index < group.getChildCount(); index++) {
                final TextView found = firstText(group.getChildAt(index));
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    private LinearLayout createRow(Context context, List<CharSequence> titles, List<Drawable> icons, int selected) {
        final LinearLayout row = new LinearLayout(context);
        for (int index = 0; index < titles.size(); index++) {
            final View tab = createTab(context, titles.get(index), icons.get(index));
            tab.setSelected(index == selected);
            tab.setOnClickListener((clicked) -> {
                for (int other = 0; other < row.getChildCount(); other++) {
                    row.getChildAt(other).setSelected(row.getChildAt(other) == clicked);
                }
            });
            row.addView(tab, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));
        }
        return row;
    }

    private View createTab(Context context, CharSequence title, Drawable drawable) {
        final LinearLayout item = new LinearLayout(context);
        item.setOrientation(LinearLayout.VERTICAL);
        item.setGravity(Gravity.CENTER);
        final ImageView icon = new ImageView(context);
        icon.setId(this.iconId);
        icon.setImageDrawable(drawable);
        icon.setImageTintList(this.tabColors);
        final int size = Math.round(dp(ICON_DP));
        item.addView(icon, new LinearLayout.LayoutParams(size, size));
        final TextView label = new TextView(context);
        label.setId(this.labelId);
        label.setText(title);
        label.setTextSize(LABEL_SP);
        label.setTextColor(this.tabColors);
        label.setSingleLine();
        final LinearLayout.LayoutParams labelParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        labelParams.topMargin = Math.round(dp(LABEL_TOP_MARGIN_DP));
        item.addView(label, labelParams);
        return item;
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        final int width = MeasureSpec.getSize(widthMeasureSpec);
        final int height = Math.round(dp(PREVIEW_HEIGHT_DP));
        setMeasuredDimension(width, height);
        final int screenWidth = Math.max(1, getResources().getDisplayMetrics().widthPixels);
        final float scale = Math.max(0.01f, (float) width / screenWidth);
        this.screen.setScaleX(scale);
        this.screen.setScaleY(scale);
        this.screen.measure(MeasureSpec.makeMeasureSpec(screenWidth, MeasureSpec.EXACTLY),
                MeasureSpec.makeMeasureSpec(Math.round(height / scale), MeasureSpec.EXACTLY));
    }

    @Override
    protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
        this.screen.layout(0, 0, this.screen.getMeasuredWidth(), this.screen.getMeasuredHeight());
    }

    private float dp(int value) {
        return value * getResources().getDisplayMetrics().density;
    }

    private LinearLayout placeholderPage(Context context) {
        final LinearLayout page = new LinearLayout(context);
        final int padding = Math.round(dp(PAGE_PADDING_DP));
        page.setPadding(padding, padding, padding, Math.round(dp(TILE_BOTTOM_INSET_DP)));
        for (int index = 0; index < TILE_COLORS.length; index++) {
            final LinearLayout.LayoutParams tileParams = new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.MATCH_PARENT, TILE_WEIGHTS[index]);
            if (index > 0) {
                tileParams.setMarginStart(Math.round(dp(TILE_GAP_DP)));
            }
            final GradientDrawable fill = new GradientDrawable(GradientDrawable.Orientation.TL_BR, TILE_COLORS[index]);
            fill.setCornerRadius(dp(TILE_RADIUS_DP));
            final View tile = new View(context);
            tile.setBackground(fill);
            page.addView(tile, tileParams);
        }
        return page;
    }

}
