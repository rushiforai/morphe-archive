package semicoloncolonel.mobilestream.extension.walmart;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Resources;
import android.graphics.Paint;
import android.util.Log;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Price history: saves the prices Walmart shows on list items and on search
 * and browse tiles, on the phone only, and keeps up to 30 prices for each of
 * up to 128 products, plus any favorites. A price that has not changed is saved once a day.
 *
 * Adapted from Mlkem's Walmart Canada patches (GPL-3.0), HistoryStore,
 * HistoryValue, PriceLedger, and ListEnhancements.bindHistory and bindBrowse:
 * https://github.com/Mlkem/Morphe/tree/f12eeb8/extensions/canada/src/main/java/app/canada/walmart
 * Changed for Walmart US:
 * - Prices are read from the models' toString(), which keeps the real field
 *   names, because the getters and fields are minified differently in each
 *   build. A price range, a hidden price, or a missing ID saves nothing.
 * - One history per product (its usItemId), shared by lists and search.
 * - A search or browse price is saved only when the tile shows that exact
 *   amount, so a "from" price or a price in the cart is never saved.
 * - The list row shows a Price history link in its left column, laid out from
 *   the row's own layout file so that a row without a price keeps no gap.
 */
@SuppressWarnings("unused")
public final class PriceHistory {
    private static final String TAG = "MSP-Walmart";

    static final String DATA = "msp_walmart_price_history";
    static final String META = "msp_walmart_price_history_meta";
    static final int MAX_HISTORIES = 128;
    static final int MAX_POINTS = 30;

    // A View tag key must look like an app resource ID (top byte 0x02 or higher).
    private static final int LINK = 0x7e4d5320;
    private static final int BIND = 0x7e4d5321;

    private static final Pattern LIST_ITEM_ID = Pattern.compile(", usItemId=([A-Za-z0-9_]{1,78}), weightIncrement=");
    private static final Pattern LIST_SELLER = Pattern.compile(", sellerName=(.*?), sellerType=");
    private static final Pattern CURRENT_PRICE = Pattern.compile("\\bcurrentPrice=([0-9]+(?:\\.[0-9]+)?), currentPriceString=");
    private static final Pattern PRICE_RANGE_NONE = Pattern.compile("[(, ]priceRange=null[,)]");
    private static final Pattern TILE_ITEM_ID = Pattern.compile(", usItemId=([A-Za-z0-9_]{1,78}), productId=");
    private static final Pattern TILE_PRICE = Pattern.compile(", itemPrice=\\$?([0-9][0-9,]*(?:\\.[0-9]+)?), itemUnitPrice=");
    private static final Pattern TILE_SELLER = Pattern.compile(", sellerName=(.*?), sellerType=");
    private static final Pattern AMOUNT = Pattern.compile("\\$\\s?([0-9]{1,3}(?:,[0-9]{3})*(?:\\.[0-9]{2})?)(?![0-9])");

    private PriceHistory() {
    }

    // ── List rows ───────────────────────────────────────────────────────────

    /**
     * Injection point: every return of the list row binder, (ListDetailItem, mode),
     * when list prices are saved. Saves the item's price and shows the row's
     * Price history link.
     */
    public static void listRow(Object holder, Object item) {
        bindRow(holder, item, true);
    }

    /**
     * Injection point: every return of the list row binder when list prices are
     * not saved. Shows the row's Price history link for a history already saved.
     */
    public static void listRowView(Object holder, Object item) {
        bindRow(holder, item, false);
    }

    private static void bindRow(Object holder, Object item, boolean save) {
        try {
            View row = WalmartViews.itemView(holder);
            TextView link = link(row);
            if (link == null) return;
            Observation price = fromListItem(item);
            if (price == null) {
                link.setVisibility(View.GONE);
                link.setOnClickListener(null);
                return;
            }
            Context context = row.getContext();
            if (price.name.isEmpty()) price.name = baseName(row);
            List<Point> points = save
                    ? record(context, price)
                    : points(context, price.key);
            if (points.isEmpty()) {
                link.setVisibility(View.GONE);
                return;
            }
            link.setText(linkLabel(points));
            link.setVisibility(View.VISIBLE);
            final String key = price.key;
            link.setOnClickListener(v -> PriceHistoryScreen.detail(v.getContext(), key, null));
        } catch (Throwable t) {
            Log.w(TAG, "could not show price history: " + t);
        }
    }

    static String linkLabel(List<Point> points) {
        int n = points.size();
        StringBuilder label = new StringBuilder("Price history: ")
                .append(n).append(n == 1 ? " price saved" : " prices saved");
        Long previous = previousDifferent(points);
        if (previous != null) {
            long now = points.get(n - 1).cents;
            label.append(now < previous ? ", down " : ", up ").append(money(Math.abs(now - previous)));
        }
        return label.toString();
    }

    /** The row's name without the lines other patches add under it. */
    private static String baseName(View row) {
        View name = WalmartViews.byName(row, "lists_item_detail_name");
        if (!(name instanceof TextView)) return "";
        CharSequence text = ((TextView) name).getText();
        if (text == null) return "";
        String s = text.toString();
        int line = s.indexOf('\n');
        return (line < 0 ? s : s.substring(0, line)).trim();
    }

    /**
     * The row's Price history link, added once per row. It takes the place of
     * the cost-by-weight line in the left column, with that line's constraints
     * from the row's own layout file, and the cost-by-weight line moves under it.
     * Returns null when the layout does not match, and then nothing is added.
     */
    private static TextView link(View row) throws Exception {
        View cost = WalmartViews.byName(row, "lists_item_detail_cost_by_weight");
        if (cost == null || !(cost.getParent() instanceof ViewGroup)) return null;
        ViewGroup tile = (ViewGroup) cost.getParent();
        Object saved = tile.getTag(LINK);
        if (saved instanceof TextView) return (TextView) saved;
        if (saved != null) return null; // The layout did not match before.
        tile.setTag(LINK, Boolean.FALSE);

        Context context = tile.getContext();
        Resources res = tile.getResources();
        int layout = res.getIdentifier("lists_tile_detail_view", "layout", context.getPackageName());
        int above = WalmartViews.id(context, "lists_item_detail_in_store_purchase");
        if (layout == 0 || above == 0 || cost.getId() == View.NO_ID) return null;
        ViewGroup.LayoutParams linkLp = ListRows.parsedParams(tile, res, layout, cost.getId());
        ViewGroup.LayoutParams costLp = cost.getLayoutParams();
        if (linkLp == null || costLp == null) return null;
        Field top = ListRows.intFieldHolding(costLp, above);
        if (top == null) return null;

        TextView link = new TextView(context);
        link.setId(View.generateViewId());
        link.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        link.setPaintFlags(link.getPaintFlags() | Paint.UNDERLINE_TEXT_FLAG);
        View aisle = WalmartViews.byName(row, "lists_item_detail_aisle_button_description");
        if (aisle instanceof TextView) {
            link.setTextColor(((TextView) aisle).getTextColors());
        }
        int pad = WalmartViews.dp(context, 6);
        link.setPadding(0, pad, 0, pad);
        link.setVisibility(View.GONE);
        tile.addView(link, linkLp);

        top.setInt(costLp, link.getId());
        cost.setLayoutParams(costLp);
        tile.setTag(LINK, link);
        return link;
    }

    // ── List settings sheet ─────────────────────────────────────────────────

    /**
     * Injection point: the start of ListsSettingsFragment.onViewCreated.
     * Adds a Price history row under Manage items, styled from the Share row,
     * that opens every saved history. The rows under Manage items move down.
     */
    public static void settingsSheet(View root) {
        try {
            if (!(root instanceof ViewGroup)) return;
            ViewGroup sheet = (ViewGroup) root;
            Context context = sheet.getContext();
            View share = WalmartViews.byName(sheet, "lists_settings_share_layout");
            View manage = WalmartViews.byName(sheet, "lists_settings_manage_layout");
            View shareTitle = WalmartViews.byName(sheet, "lists_settings_share_title");
            View shareDescription = WalmartViews.byName(sheet, "lists_settings_share_description");
            View shareIcon = WalmartViews.byName(sheet, "lists_settings_share_icon");
            View shareNext = WalmartViews.byName(sheet, "lists_settings_share_next_icon");
            View shareDivider = WalmartViews.byName(sheet, "lists_settings_share_line_divider");
            View titleRow = WalmartViews.byName(sheet, "lists_settings_share_title_container");
            if (share == null || manage == null || manage.getParent() != sheet
                    || !(shareTitle instanceof TextView) || !(shareDescription instanceof TextView)
                    || titleRow == null) {
                return;
            }
            Resources res = sheet.getResources();
            int layout = res.getIdentifier("lists_settings_fragment", "layout", context.getPackageName());
            if (layout == 0) return;
            ViewGroup.LayoutParams rowLp = ListRows.parsedParams(sheet, res, layout, manage.getId());
            if (rowLp == null) return;
            Field rowTop = ListRows.intFieldHolding(rowLp, share.getId());
            if (rowTop == null) return;

            // Every view placed under Manage items moves under the new row.
            List<View> below = new ArrayList<>();
            List<Field> belowTop = new ArrayList<>();
            for (int i = 0; i < sheet.getChildCount(); i++) {
                View child = sheet.getChildAt(i);
                if (child == manage) continue;
                Field f = ListRows.intFieldHolding(child.getLayoutParams(), manage.getId());
                if (f != null) {
                    below.add(child);
                    belowTop.add(f);
                }
            }
            if (below.isEmpty()) return;

            LinearLayout row = new LinearLayout(context);
            row.setId(View.generateViewId());
            row.setOrientation(LinearLayout.VERTICAL);
            row.setPadding(share.getPaddingLeft(), share.getPaddingTop(), share.getPaddingRight(), share.getPaddingBottom());
            row.setBackground(copy(share.getBackground()));
            row.setClickable(true);
            row.setFocusable(true);

            LinearLayout heading = new LinearLayout(context);
            heading.setOrientation(LinearLayout.HORIZONTAL);
            heading.setGravity(android.view.Gravity.CENTER_VERTICAL);
            heading.setPadding(titleRow.getPaddingLeft(), titleRow.getPaddingTop(), titleRow.getPaddingRight(), titleRow.getPaddingBottom());
            if (shareIcon instanceof ImageView) {
                ImageView icon = new ImageView(context);
                int clock = res.getIdentifier("ic_clock_black_24dp", "drawable", context.getPackageName());
                if (clock != 0) icon.setImageResource(clock);
                else icon.setImageDrawable(copy(((ImageView) shareIcon).getDrawable()));
                icon.setImageTintList(((TextView) shareTitle).getTextColors());
                heading.addView(icon, marginCopy(shareIcon));
            }
            TextView title = styled(new TextView(context), (TextView) shareTitle);
            title.setText("Price history");
            heading.addView(title, marginCopy(shareTitle));
            if (shareNext instanceof ImageView) {
                ImageView next = new ImageView(context);
                next.setImageDrawable(copy(((ImageView) shareNext).getDrawable()));
                next.setImageTintList(((ImageView) shareNext).getImageTintList());
                heading.addView(next, marginCopy(shareNext));
            }
            row.addView(heading, new LinearLayout.LayoutParams(-1, -2));

            TextView description = styled(new TextView(context), (TextView) shareDescription);
            description.setText("Prices you have seen, saved on this phone.");
            row.addView(description, marginCopy(shareDescription));
            if (shareDivider != null) {
                View divider = new View(context);
                divider.setBackground(copy(shareDivider.getBackground()));
                LinearLayout.LayoutParams lp = marginCopy(shareDivider);
                lp.width = -1;
                row.addView(divider, lp);
            }
            row.setOnClickListener(v -> PriceHistoryScreen.all(v.getContext()));

            rowTop.setInt(rowLp, manage.getId());
            sheet.addView(row, rowLp);
            for (int i = 0; i < below.size(); i++) {
                View child = below.get(i);
                ViewGroup.LayoutParams lp = child.getLayoutParams();
                belowTop.get(i).setInt(lp, row.getId());
                child.setLayoutParams(lp);
            }
        } catch (Throwable t) {
            Log.w(TAG, "could not add Price history to the list settings: " + t);
        }
    }

    private static android.graphics.drawable.Drawable copy(android.graphics.drawable.Drawable d) {
        if (d == null) return null;
        android.graphics.drawable.Drawable.ConstantState state = d.getConstantState();
        return state == null ? null : state.newDrawable().mutate();
    }

    private static TextView styled(TextView view, TextView like) {
        view.setTextSize(TypedValue.COMPLEX_UNIT_PX, like.getTextSize());
        view.setTextColor(like.getTextColors());
        view.setTypeface(like.getTypeface());
        view.setLineSpacing(like.getLineSpacingExtra(), like.getLineSpacingMultiplier());
        view.setPadding(like.getPaddingLeft(), like.getPaddingTop(), like.getPaddingRight(), like.getPaddingBottom());
        return view;
    }

    /** Layout params with the same size and margins as [like], for a LinearLayout child. */
    private static LinearLayout.LayoutParams marginCopy(View like) {
        ViewGroup.LayoutParams src = like.getLayoutParams();
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                src == null ? -2 : src.width, src == null ? -2 : src.height);
        if (src instanceof LinearLayout.LayoutParams) lp.weight = ((LinearLayout.LayoutParams) src).weight;
        if (lp.width == 0 && lp.weight == 0) lp.width = -1;
        if (src instanceof ViewGroup.MarginLayoutParams) {
            ViewGroup.MarginLayoutParams m = (ViewGroup.MarginLayoutParams) src;
            lp.setMargins(m.leftMargin, m.topMargin, m.rightMargin, m.bottomMargin);
            lp.setMarginStart(m.getMarginStart());
            lp.setMarginEnd(m.getMarginEnd());
        }
        return lp;
    }

    // ── Search and browse tiles ─────────────────────────────────────────────

    /**
     * Injection point: the start of the grid and list product tile binders.
     * After the tile is drawn, saves the price if the tile shows that exact amount.
     */
    public static void browseTile(View tile, Object model) {
        if (tile == null || model == null) return;
        try {
            final Object token = new Object();
            tile.setTag(BIND, token);
            final Observation price = fromTile(model);
            if (price == null) return;
            tile.post(() -> {
                try {
                    if (tile.getTag(BIND) != token || !tile.isShown()) return;
                    if (!showsExactly(tile, price.cents)) return;
                    View title = WalmartViews.byName(tile, "product_tile_title");
                    if (title instanceof TextView) price.name = ((TextView) title).getText().toString().trim();
                    if (price.name.isEmpty()) return;
                    record(tile.getContext(), price);
                } catch (Throwable t) {
                    Log.w(TAG, "could not save a search price: " + t);
                }
            });
        } catch (Throwable t) {
            Log.w(TAG, "could not read a search price: " + t);
        }
    }

    /**
     * Whether the tile's spoken price text names exactly this amount, and no
     * range of prices. The spoken text is used because the drawn price splits
     * dollars and cents into separate styles.
     */
    private static boolean showsExactly(View tile, long cents) {
        StringBuilder spoken = new StringBuilder();
        collectDescriptions(tile, spoken);
        String text = spoken.toString();
        if (text.contains("Options from") || text.matches("(?s).*\\$[0-9.,]+\\s*(-|to)\\s*\\$.*")) return false;
        String want = money(cents).replace("$", "");
        Matcher m = AMOUNT.matcher(text);
        while (m.find()) {
            if (m.group(1).equals(want)) return true;
        }
        return false;
    }

    private static void collectDescriptions(View view, StringBuilder out) {
        CharSequence d = view.getContentDescription();
        if (d != null) out.append(d).append('\n');
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) collectDescriptions(group.getChildAt(i), out);
        }
    }

    // ── Reading prices from Walmart's models ────────────────────────────────

    static final class Observation {
        final String key;
        String name;
        final String seller;
        final long cents;

        Observation(String id, String name, String seller, long cents) {
            this.key = "p_" + id;
            this.name = name;
            this.seller = seller;
            this.cents = cents;
        }
    }

    /** The list item's own price, or null for a price range, a hidden price, or no price. */
    static Observation fromListItem(Object item) throws Exception {
        Object product = null;
        for (Method m : item.getClass().getMethods()) {
            if (m.getParameterTypes().length == 0 && m.getReturnType().getName().endsWith(".ListItemProduct")) {
                product = m.invoke(item);
                break;
            }
        }
        if (product == null) return null;
        String text = product.toString();
        if (text.contains(", hasPriceRange=true,") || text.contains("buyBoxSuppression=true,")) return null;
        String id = group(LIST_ITEM_ID, text);
        if (id == null) return null;

        Object info = null;
        for (Field field : product.getClass().getDeclaredFields()) {
            if (!field.getType().getName().endsWith(".PriceInfo")) continue;
            field.setAccessible(true);
            info = field.get(product);
            break;
        }
        if (info == null) return null;
        String infoText = info.toString();
        if (!PRICE_RANGE_NONE.matcher(infoText).find()) return null;
        Long cents = cents(group(CURRENT_PRICE, infoText));
        if (cents == null) return null;

        // The name follows classType, so a name= inside the category is skipped.
        String name = "";
        int from = text.indexOf(", classType=");
        int start = from < 0 ? -1 : text.indexOf(", name=", from);
        int end = start < 0 ? -1 : text.indexOf(", offerId=", start);
        if (end > start) name = text.substring(start + 7, end).trim();
        if (name.equals("null")) name = "";
        return new Observation(id, name, seller(group(LIST_SELLER, text)), cents);
    }

    /** The search or browse tile's price, or null when it has none. */
    static Observation fromTile(Object model) throws Exception {
        Method getData = model.getClass().getMethod("getData");
        Object data = getData.invoke(model);
        if (data == null) return null;
        String text = data.toString();
        String id = group(TILE_ITEM_ID, text);
        String amount = group(TILE_PRICE, text);
        Long cents = cents(amount == null ? null : amount.replace(",", ""));
        if (id == null || cents == null || cents == 0) return null;
        return new Observation(id, "", seller(group(TILE_SELLER, text)), cents);
    }

    private static String group(Pattern pattern, String text) {
        Matcher m = pattern.matcher(text);
        if (!m.find()) return null;
        String value = m.group(1);
        return value == null || value.equals("null") ? null : value;
    }

    private static String seller(String name) {
        return name == null ? "" : name.trim();
    }

    static Long cents(String dollars) {
        if (dollars == null) return null;
        try {
            BigDecimal value = new BigDecimal(dollars);
            if (value.signum() < 0 || value.compareTo(BigDecimal.valueOf(1_000_000)) > 0) return null;
            return value.movePointRight(2).setScale(0, RoundingMode.HALF_UP).longValueExact();
        } catch (RuntimeException e) {
            return null;
        }
    }

    static String money(long cents) {
        return NumberFormat.getCurrencyInstance(Locale.US).format(cents / 100.0);
    }

    // ── Storage ─────────────────────────────────────────────────────────────

    static final class Point {
        final long time;
        final long cents;

        Point(long time, long cents) {
            this.time = time;
            this.cents = cents;
        }
    }

    static SharedPreferences data(Context c) {
        return c.getSharedPreferences(DATA, Context.MODE_PRIVATE);
    }

    static SharedPreferences meta(Context c) {
        return c.getSharedPreferences(META, Context.MODE_PRIVATE);
    }

    static List<Point> points(Context c, String key) {
        return decode(data(c).getString(key, ""));
    }

    /** Every saved history, the most recently seen first. */
    static List<String> keys(Context c) {
        List<String> keys = new ArrayList<>();
        for (String key : data(c).getAll().keySet()) {
            if (key.startsWith("p_") && !points(c, key).isEmpty()) keys.add(key);
        }
        keys.sort((a, b) -> Long.compare(lastSeen(c, b), lastSeen(c, a)));
        return keys;
    }

    static long lastSeen(Context c, String key) {
        List<Point> p = points(c, key);
        return p.isEmpty() ? 0 : p.get(p.size() - 1).time;
    }

    static String name(Context c, String key) {
        return meta(c).getString(key + "_name", "Saved item");
    }

    /** Saves one price, and returns the item's history. */
    static synchronized List<Point> record(Context c, Observation price) {
        SharedPreferences data = data(c);
        String old = data.getString(price.key, "");
        List<Point> rows = observe(decode(old), System.currentTimeMillis(), price.cents);
        String encoded = encode(rows);
        if (!old.equals(encoded)) data.edit().putString(price.key, encoded).apply();
        SharedPreferences.Editor meta = meta(c).edit();
        if (!price.name.isEmpty()) meta.putString(price.key + "_name", price.name);
        if (!price.seller.isEmpty()) meta.putString(price.key + "_seller", price.seller);
        meta.apply();
        if (old.isEmpty()) trim(c, price.key);
        return rows;
    }

    /** Keeps at most 128 histories that are not favorites, removing the ones seen longest ago. */
    private static void trim(Context c, String keep) {
        SharedPreferences meta = meta(c);
        List<String> others = new ArrayList<>();
        for (String key : keys(c)) {
            if (!meta.getBoolean(key + "_favorite", false)) others.add(key);
        }
        for (String key : excess(others, keep)) remove(c, key);
    }

    /** The histories over the limit, from a list sorted by most recently seen. Never the one to keep. */
    static List<String> excess(List<String> others, String keep) {
        List<String> excess = new ArrayList<>();
        for (int i = others.size() - 1; i >= 0 && others.size() - excess.size() > MAX_HISTORIES; i--) {
            if (!others.get(i).equals(keep)) excess.add(others.get(i));
        }
        return excess;
    }

    static void remove(Context c, String key) {
        data(c).edit().remove(key).apply();
        SharedPreferences.Editor m = meta(c).edit();
        for (String suffix : new String[]{"_name", "_seller", "_favorite", "_target"}) m.remove(key + suffix);
        m.apply();
    }

    static List<Point> decode(String stored) {
        List<Point> points = new ArrayList<>();
        if (stored == null) return points;
        for (String row : stored.split(";")) {
            String[] parts = row.split(",");
            if (parts.length != 2) continue;
            try {
                long t = Long.parseLong(parts[0]);
                long c = Long.parseLong(parts[1]);
                if (t > 0 && c >= 0) points.add(new Point(t, c));
            } catch (NumberFormatException ignored) {
            }
        }
        return points;
    }

    static String encode(List<Point> points) {
        StringBuilder s = new StringBuilder();
        for (Point p : points) s.append(p.time).append(',').append(p.cents).append(';');
        return s.toString();
    }

    /**
     * Adds a price to a history. The same price on the same day is not saved
     * again, and a clock set back in time cannot add an earlier price.
     */
    static List<Point> observe(List<Point> prior, long now, long cents) {
        List<Point> next = new ArrayList<>(prior);
        if (!next.isEmpty()) {
            Point last = next.get(next.size() - 1);
            if (now < last.time) return next;
            if (last.cents == cents && sameDay(last.time, now)) return next;
        }
        next.add(new Point(now, cents));
        while (next.size() > MAX_POINTS) next.remove(0);
        return next;
    }

    private static boolean sameDay(long a, long b) {
        Calendar x = Calendar.getInstance();
        Calendar y = Calendar.getInstance();
        x.setTimeInMillis(a);
        y.setTimeInMillis(b);
        return x.get(Calendar.YEAR) == y.get(Calendar.YEAR)
                && x.get(Calendar.DAY_OF_YEAR) == y.get(Calendar.DAY_OF_YEAR);
    }

    /** The last price that differs from the latest one, or null. */
    static Long previousDifferent(List<Point> points) {
        if (points.size() < 2) return null;
        long current = points.get(points.size() - 1).cents;
        for (int i = points.size() - 2; i >= 0; i--) {
            if (points.get(i).cents != current) return points.get(i).cents;
        }
        return null;
    }
}
