package app.morphe.extension.syncforreddit.ui.expressive;

import app.morphe.extension.syncforreddit.ui.Ids;
import android.app.Activity;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.LayerDrawable;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * The bottom bar, the side bar, and the floating button in the Expressive style.
 *
 * <p>The bar is 64dp tall rather than Material's older 80dp, with each item's pill and label
 * centered in it; the chosen item's label is in the secondary color. On a wide screen, where
 * chosen, an item's label sits beside its icon in a pill around both. The floating bar's own
 * height and colors are asked of this by the floating bar, and the floating button's colors by
 * the floating bar and the glass look's hook on Sync's button.
 */
public final class Bars {
    private Bars() {}

    private static final String ICON_CONTAINER = "navigation_bar_item_icon_container";
    private static final String LABELS = "navigation_bar_item_labels_group";
    private static final String INDICATOR = "navigation_bar_item_active_indicator_view";
    private static final String LARGE_LABEL = "navigation_bar_item_large_label_view";
    private static final String SMALL_LABEL = "navigation_bar_item_small_label_view";
    private static final String RAIL = "navigation_rail";

    /** Each item part moved, so it can be put back. */
    private static final Map<View, Float> movedY = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();
    private static final Map<View, Float> movedX = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();
    /** Each label recolored, with the colors it had. */
    private static final Map<TextView, ColorStateList> inks = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();
    /** Each item given a pill of its own on a wide screen, with what it wore. */
    private static final Map<View, Drawable> wideBackgrounds = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();
    private static final Map<View, Float> indicatorAlpha = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    /** Each bar's own minimum height, given back where the style is off. */
    private static final Map<View, Integer> minimums = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    static boolean nothingWorn() {
        return minimums.isEmpty() && movedY.isEmpty() && movedX.isEmpty() && inks.isEmpty() && wideBackgrounds.isEmpty();
    }

    /** @return Whether the bars are drawn in the style. */
    static boolean on() {
        return ExpressiveConfig.styled() && ExpressiveConfig.bar;
    }

    /**
     * Asked by the floating bar as it sizes its row.
     *
     * @return The height the bar's row is to be, 64dp, or 0 where the style leaves it be.
     */
    public static int rowHeight(View row) {
        if (!on()) return 0;
        return Math.round(64 * row.getResources().getDisplayMetrics().density);
    }

    /** @return The floating button's fill where the style colors it, or 0. */
    public static int fabFill() {
        if (!ExpressiveConfig.styled() || !ExpressiveConfig.fab) return 0;
        boolean dark = ExpressiveLook.dark();
        switch (ExpressiveConfig.fabColor) {
            case "secondary": return Colors.secondaryContainer(dark);
            case "tertiary": return Colors.tertiaryContainer(dark);
            default: return Colors.primaryContainer(dark);
        }
    }

    /** @return The floating button's icon color where the style colors it, or 0. */
    public static int fabInk() {
        if (!ExpressiveConfig.styled() || !ExpressiveConfig.fab) return 0;
        boolean dark = ExpressiveLook.dark();
        switch (ExpressiveConfig.fabColor) {
            case "secondary": return Colors.onSecondaryContainer(dark);
            case "tertiary": return Colors.onTertiaryContainer(dark);
            default: return Colors.onPrimaryContainer(dark);
        }
    }

    /** @return The floating bar's fill where the style colors it, or 0. */
    public static int toolbarFill() {
        if (!on()) return 0;
        boolean dark = ExpressiveLook.dark();
        return ExpressiveConfig.vibrant ? Colors.primaryContainer(dark) : Colors.container(dark);
    }

    /** @return Whether the handle between two panes is drawn as Material's. */
    public static boolean paneHandle() {
        return ExpressiveConfig.styled() && ExpressiveConfig.panes;
    }

    /** The pane handle's color: the outline at rest, the text's color while it is held. */
    public static int handleColor(float held) {
        boolean dark = ExpressiveLook.dark();
        return Colors.blend(Colors.outline(dark), Colors.onSurface(dark), held) | 0xFF000000;
    }

    static void dress(Activity activity, View root, boolean on, boolean dark, float density) {
        boolean bars = on && ExpressiveConfig.bar;
        java.util.List<ViewGroup> found = new java.util.ArrayList<>();
        navigationOf(root, 12, found);
        float widthDp = root.getWidth() / density;
        for (ViewGroup bar : found) {
            boolean rail = bar.getId() == ExpressiveLook.id(RAIL);
            // Material holds its bar at least 80dp tall, which left a band above the 64dp row.
            if (!rail) {
                if (bars) {
                    if (!minimums.containsKey(bar)) minimums.put(bar, bar.getMinimumHeight());
                    if (bar.getMinimumHeight() != 0) bar.setMinimumHeight(0);
                } else if (minimums.containsKey(bar)) {
                    bar.setMinimumHeight(minimums.remove(bar));
                }
            }
            boolean wide = bars && !rail && ExpressiveConfig.wideItems && widthDp >= 600;
            ViewGroup row = menuOf(bar);
            if (row == null) continue;
            for (int at = 0; at < row.getChildCount(); at++) {
                View item = row.getChildAt(at);
                if (!(item instanceof ViewGroup)) continue;
                item((ViewGroup) item, bars, rail, wide, dark, density);
            }
        }
    }

    /** Sync's bottom bars and side bars under this view, found by the names their classes keep. */
    private static void navigationOf(View view, int depth, java.util.List<ViewGroup> into) {
        if (!(view instanceof ViewGroup) || depth == 0) return;
        String name = Ids.className(view);
        if (name.equals("SyncBottomNavigationView") || name.equals("SyncNavigationRailView")) {
            into.add((ViewGroup) view);
            return;
        }
        ViewGroup group = (ViewGroup) view;
        for (int at = 0; at < group.getChildCount(); at++) {
            navigationOf(group.getChildAt(at), depth - 1, into);
        }
    }

    /** Material's row of items in a bar: the child holding the items. */
    @Nullable
    private static ViewGroup menuOf(ViewGroup bar) {
        for (int at = 0; at < bar.getChildCount(); at++) {
            View child = bar.getChildAt(at);
            if (child instanceof ViewGroup
                    && child.findViewById(ExpressiveLook.id(ICON_CONTAINER)) != null) {
                return (ViewGroup) child;
            }
        }
        return null;
    }

    private static void item(ViewGroup item, boolean on, boolean rail, boolean wide, boolean dark,
            float density) {
        View icon = item.findViewById(ExpressiveLook.id(ICON_CONTAINER));
        View labels = item.findViewById(ExpressiveLook.id(LABELS));
        View indicator = item.findViewById(ExpressiveLook.id(INDICATOR));
        TextView large = (TextView) item.findViewById(ExpressiveLook.id(LARGE_LABEL));
        TextView small = (TextView) item.findViewById(ExpressiveLook.id(SMALL_LABEL));
        if (icon == null) return;
        boolean chosen = large != null && large.getVisibility() == View.VISIBLE
                && (small == null || small.getVisibility() != View.VISIBLE || item.isSelected());
        chosen = chosen || item.isSelected();
        if (app.morphe.extension.syncforreddit.ui.nav.BottomNavigationItems.markedWrongly(item)) {
            chosen = false;
        }
        // The chosen item's label in the secondary color, as Expressive has it.
        for (TextView label : new TextView[] {large, small}) {
            if (label == null) continue;
            if (on && chosen && label == large) {
                if (!inks.containsKey(label)) inks.put(label, label.getTextColors());
                int secondary = Colors.secondary(dark);
                if (label.getCurrentTextColor() != secondary) label.setTextColor(secondary);
            } else {
                ColorStateList had = inks.remove(label);
                if (had != null) label.setTextColor(had);
            }
        }
        if (rail) return;
        TextView shown = large != null && large.getVisibility() == View.VISIBLE ? large
                : small != null && small.getVisibility() == View.VISIBLE ? small : null;
        boolean labelled = shown != null && labels != null && labels.getVisibility() == View.VISIBLE
                && shown.getAlpha() > 0.01f && shown.getText() != null
                && shown.getText().length() > 0;
        if (!on) {
            put(icon, 0f, 0f);
            if (labels != null) put(labels, 0f, 0f);
            unwide(item, indicator);
            return;
        }
        int height = item.getHeight();
        float pill = indicator != null && indicator.getHeight() > 0 ? indicator.getHeight()
                : 32 * density;
        float indicatorTop = icon.getTop() + (indicator != null && indicator.getParent() == icon
                ? indicator.getTop() : (icon.getHeight() - pill) / 2f);
        if (wide && labelled) {
            // Icon and label side by side, centered in the item, in a pill 40dp tall around both.
            float gap = 8 * density;
            float iconWide = 24 * density;
            float words = shown.getPaint().measureText(shown.getText().toString());
            float across = iconWide + gap + words;
            float left = (item.getWidth() - across) / 2f;
            float iconLeft = icon.getLeft() + (icon.getWidth() - iconWide) / 2f;
            float wordsLeft = labels.getLeft() + shown.getLeft()
                    + (shown.getWidth() - words) / 2f;
            float middle = height / 2f;
            put(icon, left - iconLeft, middle - (indicatorTop + pill / 2f));
            float wordsTop = labels.getTop() + shown.getTop();
            put(labels, left + iconWide + gap - wordsLeft,
                    middle - (wordsTop + shown.getHeight() / 2f));
            wide(item, indicator, chosen, across + 32 * density, 40 * density, dark);
            return;
        }
        unwide(item, indicator);
        if (!labelled) {
            put(icon, 0f, (height - pill) / 2f - indicatorTop);
            if (labels != null) put(labels, 0f, 0f);
            return;
        }
        // Material's pill, 4dp, then the label, centered down the item together.
        float wordsTop = labels.getTop() + shown.getTop();
        float words = shown.getHeight();
        float content = pill + 4 * density + words;
        float top = (height - content) / 2f;
        put(icon, 0f, top - indicatorTop);
        put(labels, 0f, top + pill + 4 * density - wordsTop);
    }

    /** Moves a part of an item, remembering it was moved, or puts it back at 0. */
    private static void put(View view, float x, float y) {
        if (x == 0f && y == 0f) {
            if (movedY.remove(view) != null) view.setTranslationY(0f);
            if (movedX.remove(view) != null) view.setTranslationX(0f);
            return;
        }
        movedY.put(view, y);
        movedX.put(view, x);
        if (Math.abs(view.getTranslationY() - y) > 0.5f) view.setTranslationY(y);
        if (Math.abs(view.getTranslationX() - x) > 0.5f) view.setTranslationX(x);
    }

    /** An item drawn with a wide pill of its own behind the icon and label, Material's hidden. */
    private static void wide(View item, @Nullable View indicator, boolean chosen, float across,
            float tall, boolean dark) {
        if (indicator != null) {
            if (!indicatorAlpha.containsKey(indicator)) {
                indicatorAlpha.put(indicator, indicator.getAlpha());
            }
            if (indicator.getAlpha() != 0f) indicator.setAlpha(0f);
        }
        Drawable now = item.getBackground();
        WidePill pill = null;
        if (now instanceof LayerDrawable && ((LayerDrawable) now).getNumberOfLayers() > 0
                && ((LayerDrawable) now).getDrawable(0) instanceof WidePill) {
            pill = (WidePill) ((LayerDrawable) now).getDrawable(0);
        }
        if (pill == null) {
            if (!wideBackgrounds.containsKey(item)) wideBackgrounds.put(item, now);
            pill = new WidePill();
            Drawable had = wideBackgrounds.get(item);
            item.setBackground(had == null ? new LayerDrawable(new Drawable[] {pill})
                    : new LayerDrawable(new Drawable[] {pill, had}));
        }
        pill.set(across, tall, Colors.secondaryContainer(dark), chosen);
    }

    private static void unwide(View item, @Nullable View indicator) {
        if (indicator != null) {
            Float had = indicatorAlpha.remove(indicator);
            if (had != null) indicator.setAlpha(had);
        }
        if (wideBackgrounds.containsKey(item)) {
            item.setBackground(wideBackgrounds.remove(item));
        }
    }

    /** A pill of a given size centered in its bounds, shown while its item is chosen. */
    private static final class WidePill extends Drawable {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF rect = new RectF();
        private float across;
        private float tall;
        private boolean shown;

        void set(float across, float tall, int color, boolean shown) {
            if (this.across == across && this.tall == tall && paint.getColor() == color
                    && this.shown == shown) {
                return;
            }
            this.across = across;
            this.tall = tall;
            this.shown = shown;
            paint.setColor(color);
            invalidateSelf();
        }

        @Override
        public void draw(@NonNull Canvas canvas) {
            if (!shown) return;
            android.graphics.Rect bounds = getBounds();
            float cx = bounds.exactCenterX();
            float cy = bounds.exactCenterY();
            rect.set(cx - across / 2f, cy - tall / 2f, cx + across / 2f, cy + tall / 2f);
            canvas.drawRoundRect(rect, tall / 2f, tall / 2f, paint);
        }

        @Override
        public void setAlpha(int alpha) {}

        @Override
        public void setColorFilter(@Nullable ColorFilter filter) {}

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }

    /** @return Whether an image is one of the floating button's, for its icon color. */
    static boolean isImage(View view) {
        return view instanceof ImageView;
    }
}
