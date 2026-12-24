package semicoloncolonel.mobilestream.extension.walmart;

import android.content.res.Resources;
import android.content.res.XmlResourceParser;
import android.graphics.Typeface;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.text.style.RelativeSizeSpan;
import android.util.TypedValue;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import org.xmlpull.v1.XmlPullParser;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Entry points for Shopping list tools. Each option has its own method.
 *
 * Built on R2bEEaton's walmart-morphe (GPL-3.0):
 * https://github.com/R2bEEaton/walmart-morphe/tree/25ea2dd/extensions/extension/src/main/java/app/template/extension/extension
 * and Mlkem's Walmart Canada patches (GPL-3.0):
 * https://github.com/Mlkem/Morphe/tree/f12eeb8/extensions/canada/src/main/java/app/canada/walmart
 */
@SuppressWarnings("unused")
public final class ListRows {
    private static final String TAG = "MSP-Walmart";
    private static final String VIEW_PAGER = "androidx.viewpager2.widget.ViewPager2";
    private static final long[] TAB_RETRY_DELAYS = {0, 150, 350, 600, 1000};

    private ListRows() {
    }

    // ── Open Lists first ────────────────────────────────────────────────────

    /**
     * Injection point: the end of MyItemsFragment.onViewCreated. The tabs are
     * added after the view is created, so the Lists tab is tried a few times.
     * It is selected once, and only while the pager still shows its first page,
     * so a tab the user picks is never overridden.
     * Adapted from R2bEEaton's onMyItemsViewCreated and Mlkem's selectLists.
     */
    public static void selectListsTab(View root) {
        if (root == null) return;
        final boolean[] done = {false};
        Runnable attempt = () -> {
            if (done[0]) return;
            try {
                View pager = findByClass(root, VIEW_PAGER);
                if (pager == null) return;
                int current = (Integer) pager.getClass().getMethod("getCurrentItem").invoke(pager);
                if (current != 0) {
                    done[0] = true;
                    return;
                }
                View listsTab = WalmartViews.byName(root, "myitems_tab_lists");
                if (listsTab == null || !listsTab.isShown()) return;
                done[0] = true;
                listsTab.performClick();
            } catch (Throwable t) {
                done[0] = true;
                Log.w(TAG, "could not open the Lists tab: " + t);
            }
        };
        for (long delay : TAB_RETRY_DELAYS) root.postDelayed(attempt, delay);
    }

    // ── Find item on linked items ───────────────────────────────────────────

    private static final String ANDROID_NS = "http://schemas.android.com/apk/res/android";
    private static final String[] ACTION_ANCHORS = {
            "lists_item_detail_add_cart_button", "lists_item_detail_shop_button",
            "lists_item_detail_shop_similar_button", "lists_item_detail_see_options_button",
            "lists_item_detail_deals_cta_button"};
    // A View tag key must look like an app resource ID (top byte 0x02 or higher).
    private static final int MOVED = 0x7e4d5302;

    /** ConstraintLayout.LayoutParams fields, learned at run time because their names are minified. */
    private static Field topToBottom;
    private static Field bottomToBottom;
    private static Field bottomToTop;
    private static boolean learned;

    /** The anchor and the constraint values a tile had before Find item was moved under it. */
    private static final class Moved {
        View anchor;
        int anchorBottomToBottom;
        int anchorBottomToTop;
        int findTopToBottom;
    }

    /**
     * Injection point: every return of ListDetailTileView.setActionButton. A linked
     * item hides the Find item button; this shows it under the item's action button
     * so a different product can be linked. A recycled tile gets its original
     * constraints back first; the app's own visibility and click listener stay.
     * Adapted from R2bEEaton's WalmartFindItemButton. Changed: the constraint fields
     * are learned from the tile's own layout instead of hard-coded minified names.
     */
    public static void findItem(View tile) {
        try {
            // setActionButton reuses its parameter register, so the action is read
            // back from the tile, which stores it first.
            Object action = tile.getClass().getMethod("getActionButton").invoke(tile);
            View find = WalmartViews.byName(tile, "lists_item_detail_find_item_button");
            if (find == null) return;
            putBack(tile, find);
            String name = action instanceof Enum ? ((Enum<?>) action).name() : null;
            if (name == null || "FIND_ITEM".equals(name)) return;

            View anchor = null;
            for (String anchorName : ACTION_ANCHORS) {
                View candidate = WalmartViews.byName(tile, anchorName);
                if (candidate != null && candidate.getVisibility() == View.VISIBLE) {
                    anchor = candidate;
                    break;
                }
            }
            if (anchor == null || !learnFields(tile)) {
                find.setVisibility(View.GONE);
                return;
            }

            ViewGroup.LayoutParams anchorLp = anchor.getLayoutParams();
            ViewGroup.LayoutParams findLp = find.getLayoutParams();
            Moved moved = new Moved();
            moved.anchor = anchor;
            moved.anchorBottomToBottom = bottomToBottom.getInt(anchorLp);
            moved.anchorBottomToTop = bottomToTop.getInt(anchorLp);
            moved.findTopToBottom = topToBottom.getInt(findLp);
            tile.setTag(MOVED, moved);

            bottomToBottom.setInt(anchorLp, -1);
            bottomToTop.setInt(anchorLp, find.getId());
            topToBottom.setInt(findLp, anchor.getId());
            anchor.setLayoutParams(anchorLp);
            find.setLayoutParams(findLp);
            find.setVisibility(View.VISIBLE);
            find.setOnClickListener(v -> askFindItem(tile, action));
        } catch (Throwable t) {
            Log.w(TAG, "could not show Find item: " + t);
        }
    }

    private static void putBack(View tile, View find) throws IllegalAccessException {
        Object saved = tile.getTag(MOVED);
        if (!(saved instanceof Moved)) return;
        tile.setTag(MOVED, null);
        Moved moved = (Moved) saved;
        ViewGroup.LayoutParams anchorLp = moved.anchor.getLayoutParams();
        ViewGroup.LayoutParams findLp = find.getLayoutParams();
        bottomToBottom.setInt(anchorLp, moved.anchorBottomToBottom);
        bottomToTop.setInt(anchorLp, moved.anchorBottomToTop);
        topToBottom.setInt(findLp, moved.findTopToBottom);
        moved.anchor.setLayoutParams(anchorLp);
        find.setLayoutParams(findLp);
        // setActionButton has already set the button's visibility and click
        // listener for the new action, so only the constraints are restored.
    }

    /** Sends FIND_ITEM to the tile's action callback, as the app's own Find item button does. */
    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void askFindItem(View tile, Object action) {
        try {
            Object callback = tile.getClass().getMethod("getOnActionButtonClicked").invoke(tile);
            Object findItem = Enum.valueOf((Class<? extends Enum>) action.getClass(), "FIND_ITEM");
            for (Method m : callback.getClass().getMethods()) {
                if (m.getName().equals("invoke") && m.getParameterTypes().length == 1) {
                    m.invoke(callback, findItem);
                    return;
                }
            }
        } catch (Throwable t) {
            Log.w(TAG, "could not open Find item: " + t);
        }
    }

    /**
     * Finds which int fields of ConstraintLayout.LayoutParams hold topToBottom,
     * bottomToBottom, and bottomToTop. The tile's own layout file is parsed into
     * layout params, and each field is the one that holds the ID the XML names.
     */
    private static synchronized boolean learnFields(View tile) {
        if (learned) return topToBottom != null && bottomToBottom != null && bottomToTop != null;
        learned = true;
        try {
            Resources res = tile.getResources();
            int layout = res.getIdentifier("lists_tile_detail_view", "layout", tile.getContext().getPackageName());
            int find = WalmartViews.id(tile.getContext(), "lists_item_detail_find_item_button");
            int margin = WalmartViews.id(tile.getContext(), "lists_rewards_margin_view");
            int barrier = WalmartViews.id(tile.getContext(), "barrier_unit_of_measure");
            int selector = WalmartViews.id(tile.getContext(), "unit_of_measure_selector");
            if (layout == 0 || find == 0 || margin == 0 || barrier == 0 || selector == 0) return false;
            ViewGroup.LayoutParams findLp = parsedParams((ViewGroup) tile, res, layout, find);
            ViewGroup.LayoutParams barrierLp = parsedParams((ViewGroup) tile, res, layout, barrier);
            if (findLp == null || barrierLp == null) return false;
            topToBottom = intFieldHolding(findLp, margin);
            bottomToBottom = intFieldHolding(findLp, barrier);
            bottomToTop = intFieldHolding(barrierLp, selector);
        } catch (Throwable t) {
            Log.w(TAG, "could not read the list tile layout: " + t);
        }
        return topToBottom != null && bottomToBottom != null && bottomToTop != null;
    }

    static ViewGroup.LayoutParams parsedParams(ViewGroup parent, Resources res, int layout, int viewId)
            throws Exception {
        XmlResourceParser parser = res.getLayout(layout);
        try {
            for (int event = parser.next(); event != XmlPullParser.END_DOCUMENT; event = parser.next()) {
                if (event == XmlPullParser.START_TAG
                        && parser.getAttributeResourceValue(ANDROID_NS, "id", 0) == viewId) {
                    return parent.generateLayoutParams(parser);
                }
            }
        } finally {
            parser.close();
        }
        return null;
    }

    /** The one instance int field of [params] whose value is [value], or null. */
    static Field intFieldHolding(Object params, int value) throws IllegalAccessException {
        Field match = null;
        for (Class<?> c = params.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
            for (Field field : c.getDeclaredFields()) {
                if (field.getType() != int.class || java.lang.reflect.Modifier.isStatic(field.getModifiers())) continue;
                field.setAccessible(true);
                if (field.getInt(params) != value) continue;
                if (match != null) return null;
                match = field;
            }
        }
        return match;
    }

    // ── Stock status and Sale end dates ─────────────────────────────────────

    private static final String STOCK_SEPARATOR = "\n";

    /**
     * Injection point: every return of the list row binder, (ListDetailItem, mode).
     * Adds Walmart's own availability status for the item under its name. Only
     * the status is shown, never a count. When Walmart already shows its
     * out-of-stock label on the row, nothing is added.
     * Adapted from Mlkem's CanadaHooks.stock. Changed: the status field is found by
     * the values its enum holds, since its getter is minified.
     */
    public static void stock(Object holder, Object item) {
        try {
            View row = WalmartViews.itemView(holder);
            View nameView = WalmartViews.byName(row, "lists_item_detail_name");
            if (!(nameView instanceof TextView)) return;
            TextView name = (TextView) nameView;
            CharSequence current = name.getText();
            int prior = current == null ? -1 : current.toString().indexOf(STOCK_SEPARATOR);
            SpannableStringBuilder text = new SpannableStringBuilder(
                    current == null ? "" : prior < 0 ? current : current.subSequence(0, prior));

            String status = availability(item);
            View walmartLabel = WalmartViews.byName(row, "lists_item_detail_ooo");
            boolean walmartShowsIt = walmartLabel != null && walmartLabel.getVisibility() == View.VISIBLE;
            if (text.length() == 0 || ("OUT_OF_STOCK".equals(status) && walmartShowsIt)) {
                if (prior >= 0) name.setText(text);
                return;
            }

            String label;
            int colour;
            switch (status) {
                case "IN_STOCK": label = "In stock"; colour = 0xff2a8703; break;
                case "OUT_OF_STOCK": label = "Out of stock"; colour = 0xffde1c24; break;
                case "NOT_AVAILABLE": label = "Not available"; colour = 0xffde1c24; break;
                case "BUY_IN_STORE": label = "In store only"; colour = 0xff74767c; break;
                default: label = "Stock unknown"; colour = 0xff74767c; break;
            }
            int start = text.length();
            text.append(STOCK_SEPARATOR).append(label);
            text.setSpan(new ForegroundColorSpan(colour), start, text.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            text.setSpan(new RelativeSizeSpan(0.85f), start, text.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            if (name.getMaxLines() < 4) name.setMaxLines(4);
            name.setText(text);
        } catch (Throwable t) {
            Log.w(TAG, "could not show stock status: " + t);
        }
    }

    /** The name of the item's availability status enum, or "" when there is none. */
    private static String availability(Object item) {
        try {
            Object product = null;
            for (Method m : item.getClass().getMethods()) {
                if (m.getParameterTypes().length == 0
                        && m.getReturnType().getName().endsWith(".ListItemProduct")) {
                    product = m.invoke(item);
                    break;
                }
            }
            if (product == null) return "";
            // The getter is minified, so the field is found by the values its enum holds.
            for (Field field : product.getClass().getDeclaredFields()) {
                Class<?> type = field.getType();
                if (!type.isEnum() || !holdsValue(type, "OUT_OF_STOCK")) continue;
                field.setAccessible(true);
                Object status = field.get(product);
                return status == null ? "" : enumValue(status);
            }
            return "";
        } catch (Throwable t) {
            return "";
        }
    }

    /**
     * The server's string for a Walmart enum constant, such as "IN_STOCK". The
     * constant names are minified, but each constant keeps that string in its
     * one String field.
     */
    private static boolean holdsValue(Class<?> enumType, String value) throws IllegalAccessException {
        for (Object constant : enumType.getEnumConstants()) {
            if (value.equals(enumValue(constant))) return true;
        }
        return false;
    }

    private static String enumValue(Object constant) throws IllegalAccessException {
        for (Field field : constant.getClass().getDeclaredFields()) {
            if (field.getType() != String.class || java.lang.reflect.Modifier.isStatic(field.getModifiers())) continue;
            field.setAccessible(true);
            Object value = field.get(constant);
            if (value instanceof String) return (String) value;
        }
        return constant instanceof Enum ? ((Enum<?>) constant).name() : "";
    }

    /**
     * Injection point: every return of the list row binder. Makes the sale end
     * message Walmart already shows larger and bold. Nothing is added when there
     * is no message, and no date is ever made up.
     * Adapted from Mlkem's ChecklistTools.bindExpiry. Changed: Walmart US already
     * sets the message, so only its style changes.
     */
    public static void saleEnds(Object holder) {
        try {
            View row = WalmartViews.itemView(holder);
            View view = WalmartViews.byName(row, "lists_item_promotion_expiration_message");
            if (!(view instanceof TextView)) return;
            TextView text = (TextView) view;
            text.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
            text.setTypeface(Typeface.create(text.getTypeface(), Typeface.BOLD));
        } catch (Throwable t) {
            Log.w(TAG, "could not style the sale end date: " + t);
        }
    }

    // ── Larger unit prices ──────────────────────────────────────────────────

    /**
     * Injection point: every return of ListDetailTileView.setListDetailPerEachPrice.
     * Makes the unit price (for example, "12.5 ¢/oz") larger and bold. Walmart
     * still decides when it is shown, so a row with no unit price keeps no space.
     * Adapted from Mlkem's ListEnhancements.unitPrice. Changed: the app's own
     * colour and visibility are kept.
     */
    public static void unitPrice(View tile) {
        try {
            View view = WalmartViews.byName(tile, "lists_item_detail_per_each_price");
            if (!(view instanceof TextView)) return;
            TextView text = (TextView) view;
            text.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
            text.setTypeface(Typeface.create(text.getTypeface(), Typeface.BOLD));
        } catch (Throwable t) {
            Log.w(TAG, "could not style the unit price: " + t);
        }
    }

    private static View findByClass(View view, String name) {
        if (view.getClass().getName().equals(name)) return view;
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                View match = findByClass(group.getChildAt(i), name);
                if (match != null) return match;
            }
        }
        return null;
    }
}
