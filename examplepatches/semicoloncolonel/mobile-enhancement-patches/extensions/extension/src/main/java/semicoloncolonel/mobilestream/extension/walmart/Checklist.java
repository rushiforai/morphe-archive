package semicoloncolonel.mobilestream.extension.walmart;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Typeface;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.CompoundButton;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * In-store tools for Walmart's Shop in-store checklist: a strip above the list
 * with shopping mode switches, a running total, and a Scan barcode button.
 *
 * Adapted from Mlkem's Walmart Canada patches (GPL-3.0), ShoppingMode,
 * ChecklistBar, and ChecklistTools:
 * https://github.com/Mlkem/Morphe/tree/f12eeb8/extensions/canada/src/main/java/app/canada/walmart
 * Changed for Walmart US: the strip wraps the list instead of rewriting its
 * minified layout constraints, rows are found through the tile's checkbox,
 * the total refreshes when the list lays out instead of on a timer, prices are
 * read from Walmart's own price data by name, and the amounts are in USD.
 * Walmart US already groups the checklist by aisle in natural order, so the
 * Canada pack's aisle sorting is not ported.
 */
@SuppressWarnings("unused")
public final class Checklist {
    private static final String TAG = "MSP-Walmart";
    private static final String PREFS = "msp_walmart_checklist";
    private static final String CHECKLIST_ITEM = "com.walmart.glass.lists.domain.ListItem$ChecklistItem";
    private static final String DETAIL_ITEM = "com.walmart.glass.lists.domain.ListItem$ListDetailItem";
    private static final String PRODUCT = "com.walmart.glass.lists.domain.ListItemProduct";
    private static final String PRICE_INFO = "com.walmart.glass.lists.domain.PriceInfo";
    private static final Pattern CURRENT_PRICE = Pattern.compile("\\bcurrentPrice=([0-9]+(?:\\.[0-9]+)?)");
    private static final Pattern QUANTITY = Pattern.compile("\\brequestedQuantity=([0-9]+)");

    // View tag keys must look like app resource IDs (top byte 0x02 or higher).
    private static final int SESSION = 0x7e4d5310;
    private static final int ROW = 0x7e4d5311;

    private static final int ORDER_TOTAL = 0;
    private static final int ORDER_SWITCHES = 1;
    private static final int ORDER_SCAN = 2;

    private Checklist() {
    }

    /** Injection point: ChecklistFragment.onViewCreated, after its super call. */
    public static void shoppingMode(View root) {
        post(root, session -> session.addShoppingMode());
    }

    /** Injection point: ChecklistFragment.onViewCreated, after its super call. */
    public static void total(View root) {
        post(root, session -> session.addTotal());
    }

    /** Injection point: ChecklistFragment.onViewCreated, after its super call. */
    public static void scan(View root) {
        post(root, session -> session.addScan());
    }

    /**
     * Injection point: the end of ListDetailTileView.setIsItemSelected, the last
     * thing a checklist row's bind sets. Does nothing outside the checklist.
     */
    public static void row(View tile) {
        if (tile == null) return;
        tile.post(() -> {
            try {
                Session session = Session.of(tile);
                if (session == null || !session.shopping) return;
                View row = session.rowOf(tile);
                if (row != null) session.apply(row);
            } catch (Throwable t) {
                Log.w(TAG, "checklist row: " + t);
            }
        });
    }

    private interface Step {
        void run(Session session) throws Exception;
    }

    private static void post(View root, Step step) {
        if (root == null) return;
        root.post(() -> {
            try {
                Session session = Session.get(root);
                if (session != null) step.run(session);
            } catch (Throwable t) {
                Log.w(TAG, "checklist tools: " + t);
            }
        });
    }

    /** One open checklist: its strip, its list, and the shopping mode settings. */
    private static final class Session implements View.OnAttachStateChangeListener,
            ViewTreeObserver.OnGlobalLayoutListener {
        final View root;
        final ViewGroup list;
        final LinearLayout strip;
        final SharedPreferences prefs;
        final boolean wasKeptOn;
        boolean shopping;
        boolean keepOn;
        boolean hideFound;
        TextView totalText;
        boolean listening;

        private Session(View root, ViewGroup list, LinearLayout strip) {
            this.root = root;
            this.list = list;
            this.strip = strip;
            this.prefs = root.getContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
            this.wasKeptOn = root.getKeepScreenOn();
        }

        static Session of(View view) {
            for (View v = view; v != null; v = v.getParent() instanceof View ? (View) v.getParent() : null) {
                Object saved = v.getTag(SESSION);
                if (saved instanceof Session) return (Session) saved;
            }
            return null;
        }

        /**
         * The session for [root], creating the strip on first use. The strip and
         * the list go into a vertical layout that takes the list's place, so the
         * list's own layout constraints are kept as they are.
         */
        static Session get(View root) {
            Object saved = root.getTag(SESSION);
            if (saved instanceof Session) return (Session) saved;
            View found = WalmartViews.byName(root, "list_detail_recycler_view");
            if (!(found instanceof ViewGroup) || !(found.getParent() instanceof ViewGroup)) return null;
            ViewGroup list = (ViewGroup) found;
            ViewGroup parent = (ViewGroup) list.getParent();
            Context context = root.getContext();

            LinearLayout wrap = new LinearLayout(context);
            wrap.setOrientation(LinearLayout.VERTICAL);
            LinearLayout strip = new LinearLayout(context);
            strip.setOrientation(LinearLayout.VERTICAL);
            View title = WalmartViews.byName(root, "list_title");
            int side = title != null && title.getLeft() > 0 ? title.getLeft() : WalmartViews.dp(context, 16);
            strip.setPadding(side, 0, side, WalmartViews.dp(context, 8));

            ViewGroup.LayoutParams listParams = list.getLayoutParams();
            int index = parent.indexOfChild(list);
            parent.removeViewAt(index);
            wrap.addView(strip, new LinearLayout.LayoutParams(-1, -2));
            wrap.addView(list, new LinearLayout.LayoutParams(-1, listParams.height));
            parent.addView(wrap, index, listParams);

            Session session = new Session(root, list, strip);
            root.setTag(SESSION, session);
            root.addOnAttachStateChangeListener(session);
            return session;
        }

        /** Adds [view] to the strip in a fixed order, whichever option runs first. */
        void add(View view, int order) {
            view.setTag(ROW, order);
            int at = 0;
            while (at < strip.getChildCount()) {
                Object other = strip.getChildAt(at).getTag(ROW);
                if (other instanceof Integer && (Integer) other > order) break;
                at++;
            }
            strip.addView(view, at, new LinearLayout.LayoutParams(-1, -2));
        }

        void addShoppingMode() {
            if (shopping) return;
            shopping = true;
            keepOn = prefs.getBoolean("keep_screen_on", true);
            hideFound = prefs.getBoolean("hide_found", false);
            Context context = root.getContext();
            LinearLayout box = new LinearLayout(context);
            box.setOrientation(LinearLayout.VERTICAL);
            Switch screen = toggle(context, "Keep the screen on", keepOn);
            Switch found = toggle(context, "Hide items found", hideFound);
            screen.setOnCheckedChangeListener((b, on) -> {
                keepOn = on;
                prefs.edit().putBoolean("keep_screen_on", on).apply();
                refreshScreen();
            });
            found.setOnCheckedChangeListener((b, on) -> {
                hideFound = on;
                prefs.edit().putBoolean("hide_found", on).apply();
                rebind();
            });
            box.addView(screen, new LinearLayout.LayoutParams(-1, -2));
            box.addView(found, new LinearLayout.LayoutParams(-1, -2));
            add(box, ORDER_SWITCHES);
            refreshScreen();
            refreshRows();
        }

        void addTotal() {
            if (totalText != null) return;
            Context context = root.getContext();
            totalText = new TextView(context);
            totalText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
            totalText.setTextColor(0xff2e2f32);
            totalText.setLineSpacing(0, 1.15f);
            totalText.setPadding(0, WalmartViews.dp(context, 4), 0, WalmartViews.dp(context, 4));
            add(totalText, ORDER_TOTAL);
            listen();
            refreshTotal();
        }

        void addScan() {
            Context context = root.getContext();
            TextView scan = new TextView(context);
            scan.setText("Scan a barcode");
            scan.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
            scan.setTypeface(Typeface.DEFAULT_BOLD);
            scan.setTextColor(0xff0071dc);
            scan.setGravity(Gravity.CENTER_VERTICAL);
            scan.setMinHeight(WalmartViews.dp(context, 48));
            scan.setOnClickListener(v -> openScanner(context));
            add(scan, ORDER_SCAN);
        }

        private static Switch toggle(Context context, String text, boolean on) {
            Switch toggle = new Switch(context);
            toggle.setText(text);
            toggle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
            toggle.setTextColor(0xff2e2f32);
            toggle.setMinHeight(WalmartViews.dp(context, 48));
            toggle.setChecked(on);
            return toggle;
        }

        void listen() {
            if (listening) return;
            listening = true;
            list.getViewTreeObserver().addOnGlobalLayoutListener(this);
        }

        @Override
        public void onGlobalLayout() {
            if (totalText != null) refreshTotal();
        }

        @Override
        public void onViewAttachedToWindow(View v) {
            refreshScreen();
        }

        @Override
        public void onViewDetachedFromWindow(View v) {
            root.setKeepScreenOn(wasKeptOn);
        }

        void refreshScreen() {
            root.setKeepScreenOn(wasKeptOn || (shopping && keepOn));
        }

        /** The direct child of the list that holds [view]. */
        View rowOf(View view) {
            View v = view;
            while (v != null && v.getParent() != list) {
                v = v.getParent() instanceof View ? (View) v.getParent() : null;
            }
            return v;
        }

        /**
         * Sets the list's adapter again, so Walmart binds every row and the row
         * hook applies the new setting. A collapsed row is no longer one of the
         * list's children, so it cannot be reached any other way.
         */
        void rebind() {
            try {
                Object adapter = list.getClass().getMethod("getAdapter").invoke(list);
                for (Method method : list.getClass().getMethods()) {
                    if (method.getName().equals("setAdapter") && method.getParameterTypes().length == 1) {
                        method.invoke(list, adapter);
                        return;
                    }
                }
            } catch (Throwable t) {
                Log.w(TAG, "checklist rebind: " + t);
            }
            refreshRows();
        }

        void refreshRows() {
            for (int i = 0; i < list.getChildCount(); i++) apply(list.getChildAt(i));
        }

        /** Larger checkboxes, and found items collapsed while Hide items found is on. */
        void apply(View row) {
            View box = WalmartViews.byName(row, "lists_item_detail_checkbox");
            if (!(box instanceof CompoundButton)) return;
            box.setScaleX(1.25f);
            box.setScaleY(1.25f);
            if (hideFound && ((CompoundButton) box).isChecked()) {
                WalmartViews.collapse(row);
            } else if (WalmartViews.isCollapsed(row)) {
                WalmartViews.restore(row);
            }
        }

        private String lastTotal;

        void refreshTotal() {
            String text;
            try {
                text = describe(items(list));
            } catch (Throwable t) {
                Log.w(TAG, "checklist total: " + t);
                text = "The total is not available.";
            }
            if (!text.equals(lastTotal)) {
                lastTotal = text;
                totalText.setText(text);
            }
        }
    }

    private static void openScanner(Context context) {
        try {
            Intent intent = new Intent();
            intent.setComponent(new ComponentName(context.getPackageName(),
                    "com.walmart.glass.globalscanner.views.GlobalScannerActivity"));
            context.startActivity(intent);
        } catch (Throwable t) {
            Log.w(TAG, "scanner: " + t);
            Toast.makeText(context, "The scanner could not open.", Toast.LENGTH_SHORT).show();
        }
    }

    /** One checklist item's estimated cost, or null when Walmart sent no price. */
    private static final class Line {
        final Double cost;
        final boolean found;

        Line(Double cost, boolean found) {
            this.cost = cost;
            this.found = found;
        }
    }

    private static String describe(List<Line> lines) {
        if (lines.isEmpty()) return "Total: waiting for the list";
        double left = 0, found = 0;
        int unpriced = 0;
        for (Line line : lines) {
            if (line.cost == null) {
                unpriced++;
            } else if (line.found) {
                found += line.cost;
            } else {
                left += line.cost;
            }
        }
        NumberFormat money = NumberFormat.getCurrencyInstance(Locale.US);
        StringBuilder text = new StringBuilder()
                .append("Estimated total: ").append(money.format(left + found))
                .append("\nStill to find: ").append(money.format(left))
                .append("   Found: ").append(money.format(found))
                .append("\nBefore tax.");
        if (unpriced == 1) text.append(" One item has no price and is left out.");
        if (unpriced > 1) text.append(' ').append(unpriced).append(" items have no price and are left out.");
        return text.toString();
    }

    /** Every checklist item the list's adapters hold, including rows not on screen. */
    private static List<Line> items(ViewGroup list) throws Exception {
        Object adapter = list.getClass().getMethod("getAdapter").invoke(list);
        List<Line> lines = new ArrayList<>();
        if (adapter == null) return lines;
        IdentityHashMap<Object, Boolean> seen = new IdentityHashMap<>();
        for (Object child : children(adapter)) {
            for (Object item : contents(child)) {
                if (item == null || !CHECKLIST_ITEM.equals(item.getClass().getName())) continue;
                Object detail = fieldOfType(item, DETAIL_ITEM);
                if (detail == null || seen.put(detail, Boolean.TRUE) != null) continue;
                lines.add(new Line(cost(detail), booleanField(item)));
            }
        }
        return lines;
    }

    /** The adapters a ConcatAdapter combines, or the adapter itself. */
    private static List<Object> children(Object adapter) throws Exception {
        for (Method method : adapter.getClass().getMethods()) {
            if (method.getParameterTypes().length != 0 || method.getReturnType() != List.class) continue;
            Object value = method.invoke(adapter);
            if (!(value instanceof List)) continue;
            List<?> found = (List<?>) value;
            if (found.isEmpty() || !hasMethod(found.get(0), "getItemCount")) continue;
            return new ArrayList<>(found);
        }
        List<Object> one = new ArrayList<>();
        one.add(adapter);
        return one;
    }

    /** An adapter's items, through its (int) -> item getter or a List field. */
    private static List<Object> contents(Object adapter) throws Exception {
        List<Object> out = new ArrayList<>();
        int count = (Integer) adapter.getClass().getMethod("getItemCount").invoke(adapter);
        for (Class<?> c = adapter.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
            for (Method method : c.getDeclaredMethods()) {
                Class<?>[] params = method.getParameterTypes();
                if (params.length != 1 || params[0] != int.class || method.getReturnType() != Object.class
                        || Modifier.isStatic(method.getModifiers())) continue;
                method.setAccessible(true);
                for (int i = 0; i < count; i++) out.add(method.invoke(adapter, i));
                return out;
            }
        }
        for (Class<?> c = adapter.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
            for (Field field : c.getDeclaredFields()) {
                if (!List.class.isAssignableFrom(field.getType()) || Modifier.isStatic(field.getModifiers())) continue;
                field.setAccessible(true);
                Object value = field.get(adapter);
                if (value instanceof List) out.addAll((List<?>) value);
            }
        }
        return out;
    }

    /** Walmart's current price for the item times the quantity needed. */
    private static Double cost(Object detail) throws IllegalAccessException {
        Object product = fieldOfType(detail, PRODUCT);
        Object price = product == null ? null : fieldOfType(product, PRICE_INFO);
        if (price == null) return null;
        Matcher each = CURRENT_PRICE.matcher(price.toString());
        if (!each.find()) return null;
        int quantity = 1;
        Matcher need = QUANTITY.matcher(detail.toString());
        if (need.find()) quantity = Math.max(1, Integer.parseInt(need.group(1)));
        return Double.parseDouble(each.group(1)) * quantity;
    }

    private static boolean hasMethod(Object target, String name) {
        if (target == null) return false;
        for (Method method : target.getClass().getMethods()) {
            if (method.getName().equals(name) && method.getParameterTypes().length == 0) return true;
        }
        return false;
    }

    private static Object fieldOfType(Object target, String type) throws IllegalAccessException {
        for (Field field : target.getClass().getDeclaredFields()) {
            if (Modifier.isStatic(field.getModifiers()) || !field.getType().getName().equals(type)) continue;
            field.setAccessible(true);
            return field.get(target);
        }
        return null;
    }

    /** A ChecklistItem's only boolean field: whether the item is found. */
    private static boolean booleanField(Object target) throws IllegalAccessException {
        for (Field field : target.getClass().getDeclaredFields()) {
            if (Modifier.isStatic(field.getModifiers()) || field.getType() != boolean.class) continue;
            field.setAccessible(true);
            return field.getBoolean(target);
        }
        return false;
    }
}
