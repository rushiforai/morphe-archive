package semicoloncolonel.mobilestream.extension.walmart;

import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TimeZone;
import java.util.TreeMap;

import semicoloncolonel.mobilestream.extension.walmart.PriceHistory.Point;

/**
 * The Price history screens: one item's history, and every saved history with
 * search, sorting, favorites, and target prices. Histories can be exported as
 * CSV, backed up as JSON through the share sheet, and restored from a pasted
 * backup, which is checked in full before anything is written.
 *
 * Adapted from Mlkem's Walmart Canada patches (GPL-3.0), HistoryTools,
 * HistoryTransfer, and ToolUi:
 * https://github.com/Mlkem/Morphe/tree/f12eeb8/extensions/canada/src/main/java/app/canada/walmart
 * Changed for Walmart US: US dollars, English only, and the backup format is
 * this project's own.
 */
final class PriceHistoryScreen {
    private static final String TAG = "MSP-Walmart";
    private static final String FORMAT = "msp-walmart-price-history";
    private static final int MAX_BACKUP = 512 * 1024;

    private PriceHistoryScreen() {
    }

    // ── One item ────────────────────────────────────────────────────────────

    static void detail(Context c, String key, Runnable changed) {
        try {
            List<Point> rows = PriceHistory.points(c, key);
            if (rows.isEmpty()) {
                message(c, "No saved prices", "Prices are saved when you see this item in a list or in search.");
                return;
            }
            SharedPreferences meta = PriceHistory.meta(c);
            LinearLayout box = column(c);
            TextView summary = text(box, summary(c, key), 17);
            String seller = meta.getString(key + "_seller", "");
            if (!seller.isEmpty()) text(box, "Sold by " + seller, 14);
            if (rows.size() > 1) box.addView(new Chart(c, rows), new LinearLayout.LayoutParams(-1, dp(c, 150)));

            StringBuilder dated = new StringBuilder();
            DateFormat date = DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT);
            for (int i = rows.size() - 1; i >= 0; i--) {
                dated.append(date.format(new Date(rows.get(i).time)))
                        .append("   ").append(PriceHistory.money(rows.get(i).cents)).append('\n');
            }
            if (rows.size() == 1) dated.append("\nThis is the first price saved. Prices are compared once one changes.");
            text(box, dated.toString().trim(), 14).setTextIsSelectable(true);

            CheckBox favorite = new CheckBox(c);
            favorite.setText("Favorite");
            favorite.setChecked(meta.getBoolean(key + "_favorite", false));
            favorite.setOnCheckedChangeListener((b, on) -> {
                meta.edit().putBoolean(key + "_favorite", on).apply();
                if (changed != null) changed.run();
            });
            box.addView(favorite);

            String name = PriceHistory.name(c, key);
            button(box, "Set a target price", () -> target(c, key, () -> {
                summary.setText(summary(c, key));
                favorite.setChecked(meta.getBoolean(key + "_favorite", false));
                if (changed != null) changed.run();
            }));
            button(box, "Copy this history", () ->
                    copy(c, "price history", name + "\n" + summary(c, key) + "\n\n" + dated.toString().trim()));
            AlertDialog dialog = dialog(c, name, box);
            button(box, "Delete this history", () -> confirm(c, "Delete this history?",
                    "This removes the saved prices, the favorite, and the target price for this item.", () -> {
                        PriceHistory.remove(c, key);
                        dialog.dismiss();
                        if (changed != null) changed.run();
                    }));
            if (changed == null) button(box, "All price history", () -> all(c));
        } catch (Throwable t) {
            Log.w(TAG, "could not show the price history: " + t);
        }
    }

    static String summary(Context c, String key) {
        List<Point> rows = PriceHistory.points(c, key);
        if (rows.isEmpty()) return "No saved prices.";
        long min = Long.MAX_VALUE;
        long max = 0;
        for (Point p : rows) {
            min = Math.min(min, p.cents);
            max = Math.max(max, p.cents);
        }
        long now = rows.get(rows.size() - 1).cents;
        StringBuilder s = new StringBuilder("Latest ").append(PriceHistory.money(now))
                .append("\nLowest ").append(PriceHistory.money(min))
                .append(", highest ").append(PriceHistory.money(max))
                .append('\n').append(rows.size()).append(rows.size() == 1 ? " price saved" : " prices saved");
        Long prior = PriceHistory.previousDifferent(rows);
        if (prior != null) {
            s.append(now < prior ? "\nDown " : "\nUp ").append(PriceHistory.money(Math.abs(now - prior)))
                    .append(" from the price before");
        }
        long target = PriceHistory.meta(c).getLong(key + "_target", -1);
        if (target >= 0) {
            s.append("\nTarget ").append(PriceHistory.money(target))
                    .append(now <= target ? ", reached" : ", not reached yet");
        }
        return s.toString();
    }

    static void target(Context c, String key, Runnable changed) {
        LinearLayout box = column(c);
        text(box, "The latest saved price is checked against your target when you open Price history. "
                + "There are no alerts.", 14);
        EditText input = input(box, "Target price in dollars", true);
        SharedPreferences meta = PriceHistory.meta(c);
        long old = meta.getLong(key + "_target", -1);
        if (old >= 0) input.setText(String.format(Locale.US, "%.2f", old / 100.0));
        AlertDialog d = dialog(c, "Target price", box);
        button(box, "Save the target", () -> {
            try {
                long cents = new BigDecimal(input.getText().toString().replace("$", "").trim())
                        .movePointRight(2).setScale(0, RoundingMode.HALF_UP).longValueExact();
                if (cents < 0 || cents > 100_000_000) throw new NumberFormatException();
                meta.edit().putLong(key + "_target", cents).putBoolean(key + "_favorite", true).apply();
                d.dismiss();
                if (changed != null) changed.run();
            } catch (RuntimeException e) {
                input.setError("Enter an amount in dollars, such as 4.99");
            }
        });
        button(box, "Remove the target", () -> {
            meta.edit().remove(key + "_target").apply();
            d.dismiss();
            if (changed != null) changed.run();
        });
    }

    // ── Every item ──────────────────────────────────────────────────────────

    static void all(Context c) {
        LinearLayout box = column(c);
        text(box, "Prices saved on this phone. Each price was seen in a list or in search.", 14);
        EditText search = input(box, "Search by name or seller", false);
        Spinner sort = new Spinner(c);
        sort.setAdapter(new ArrayAdapter<>(c, android.R.layout.simple_spinner_dropdown_item,
                new String[]{"Most recent", "Name", "Biggest drop", "Lowest price"}));
        box.addView(sort);
        CheckBox favorites = check(box, "Favorites only");
        CheckBox targets = check(box, "Target reached");
        CheckBox drops = check(box, "Price drops only");
        TextView count = text(box, "", 14);
        ListView list = new ListView(c);
        box.addView(list, new LinearLayout.LayoutParams(-1, dp(c, 320)));

        List<String> shown = new ArrayList<>();
        Runnable refresh = () -> {
            shown.clear();
            shown.addAll(filtered(c, search.getText().toString(), sort.getSelectedItemPosition(),
                    favorites.isChecked(), targets.isChecked(), drops.isChecked()));
            List<String> labels = new ArrayList<>();
            SharedPreferences meta = PriceHistory.meta(c);
            for (String k : shown) {
                StringBuilder label = new StringBuilder();
                if (meta.getBoolean(k + "_favorite", false)) label.append("★ ");
                label.append(PriceHistory.name(c, k)).append('\n').append(PriceHistory.money(current(c, k)));
                long delta = drop(c, k);
                if (delta > 0) label.append(", down ").append(PriceHistory.money(delta));
                if (delta < 0) label.append(", up ").append(PriceHistory.money(-delta));
                if (targetReached(c, k)) label.append(", target reached");
                labels.add(label.toString());
            }
            list.setAdapter(new ArrayAdapter<>(c, android.R.layout.simple_list_item_1, labels));
            count.setText(shown.isEmpty() ? "No saved prices match."
                    : shown.size() == 1 ? "1 item" : shown.size() + " items");
        };
        search.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int b, int d) {
            }

            public void onTextChanged(CharSequence s, int a, int b, int d) {
                refresh.run();
            }

            public void afterTextChanged(Editable e) {
            }
        });
        for (CheckBox box2 : new CheckBox[]{favorites, targets, drops}) {
            box2.setOnCheckedChangeListener((b, on) -> refresh.run());
        }
        sort.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            public void onItemSelected(AdapterView<?> p, View v, int pos, long id) {
                refresh.run();
            }

            public void onNothingSelected(AdapterView<?> p) {
            }
        });
        list.setOnItemClickListener((p, v, pos, id) -> detail(c, shown.get(pos), refresh));
        refresh.run();

        button(box, "Back up", () -> {
            try {
                share(c, "Walmart price history backup", backup(c));
            } catch (JSONException e) {
                message(c, "Could not back up", e.getMessage());
            }
        });
        button(box, "Restore a backup", () -> restore(c, refresh));
        button(box, "Export as CSV", () -> share(c, "Walmart price history", csv(c)));
        dialog(c, "Price history", box);
    }

    private static long current(Context c, String k) {
        List<Point> p = PriceHistory.points(c, k);
        return p.isEmpty() ? 0 : p.get(p.size() - 1).cents;
    }

    /** How far the latest price is below the price before it; negative when it went up. */
    private static long drop(Context c, String k) {
        Long old = PriceHistory.previousDifferent(PriceHistory.points(c, k));
        return old == null ? 0 : old - current(c, k);
    }

    private static boolean targetReached(Context c, String k) {
        long t = PriceHistory.meta(c).getLong(k + "_target", -1);
        return t >= 0 && current(c, k) <= t;
    }

    private static List<String> filtered(Context c, String query, int sort,
                                         boolean favorites, boolean targets, boolean drops) {
        List<String> keys = PriceHistory.keys(c);
        String q = query.trim().toLowerCase(Locale.ROOT);
        SharedPreferences m = PriceHistory.meta(c);
        keys.removeIf(k -> (!q.isEmpty() && !(PriceHistory.name(c, k) + " " + m.getString(k + "_seller", ""))
                .toLowerCase(Locale.ROOT).contains(q))
                || (favorites && !m.getBoolean(k + "_favorite", false))
                || (targets && !targetReached(c, k))
                || (drops && drop(c, k) <= 0));
        if (sort == 1) keys.sort((a, b) -> PriceHistory.name(c, a).compareToIgnoreCase(PriceHistory.name(c, b)));
        if (sort == 2) keys.sort((a, b) -> Long.compare(drop(c, b), drop(c, a)));
        if (sort == 3) keys.sort((a, b) -> Long.compare(current(c, a), current(c, b)));
        return keys;
    }

    // ── Backup, restore, and CSV ────────────────────────────────────────────

    static String backup(Context c) throws JSONException {
        JSONArray items = new JSONArray();
        SharedPreferences m = PriceHistory.meta(c);
        for (String k : PriceHistory.keys(c)) {
            JSONArray rows = new JSONArray();
            for (Point p : PriceHistory.points(c, k)) rows.put(new JSONArray().put(p.time).put(p.cents));
            items.put(new JSONObject()
                    .put("key", k)
                    .put("name", PriceHistory.name(c, k))
                    .put("seller", m.getString(k + "_seller", ""))
                    .put("favorite", m.getBoolean(k + "_favorite", false))
                    .put("targetCents", m.getLong(k + "_target", -1))
                    .put("points", rows));
        }
        return new JSONObject().put("format", FORMAT).put("version", 1).put("currency", "USD")
                .put("items", items).toString(2);
    }

    private static void restore(Context c, Runnable changed) {
        LinearLayout box = column(c);
        text(box, "Paste a backup made with Back up. Saved prices are merged with the ones on this phone, "
                + "and your favorites and targets are kept.", 14);
        EditText input = new EditText(c);
        input.setHint("Paste the backup here");
        input.setMinLines(4);
        input.setMaxLines(8);
        input.setGravity(Gravity.TOP);
        box.addView(input, new LinearLayout.LayoutParams(-1, -2));
        AlertDialog d = dialog(c, "Restore a backup", box);
        button(box, "Restore", () -> {
            try {
                int n = merge(c, input.getText().toString());
                d.dismiss();
                if (changed != null) changed.run();
                message(c, "Backup restored", n == 1 ? "1 item was restored." : n + " items were restored.");
            } catch (JSONException e) {
                input.setError(e.getMessage());
            }
        });
    }

    private static String bounded(JSONObject o, String key, String fallback) throws JSONException {
        String s = o.optString(key, fallback);
        if (s.length() > 600) throw new JSONException("A name in the backup is too long.");
        return s;
    }

    private static long whole(Object o) throws JSONException {
        if (!(o instanceof Integer) && !(o instanceof Long)) throw new JSONException("The backup has a value that is not a whole number.");
        return ((Number) o).longValue();
    }

    /** Checks the whole backup, then merges it. Returns how many items it held. */
    static int merge(Context c, String input) throws JSONException {
        if (input.length() > MAX_BACKUP) throw new JSONException("The backup is larger than 512 KB.");
        JSONObject root;
        try {
            root = new JSONObject(input.trim());
        } catch (JSONException e) {
            throw new JSONException("This is not a Price history backup.");
        }
        if (!FORMAT.equals(root.optString("format")) || root.optInt("version") != 1
                || !"USD".equals(root.optString("currency"))) {
            throw new JSONException("This is not a Price history backup.");
        }
        JSONArray items = root.getJSONArray("items");
        Set<String> seen = new HashSet<>();
        List<JSONObject> valid = new ArrayList<>();
        for (int i = 0; i < items.length(); i++) {
            JSONObject item = items.getJSONObject(i);
            String k = item.getString("key");
            if (!k.matches("p_[A-Za-z0-9_]{1,78}") || !seen.add(k)) throw new JSONException("The backup has an item it cannot read.");
            bounded(item, "name", "Saved item");
            bounded(item, "seller", "");
            long target = whole(item.has("targetCents") ? item.get("targetCents") : -1);
            if (target < -1 || target > 100_000_000) throw new JSONException("The backup has a target price it cannot read.");
            JSONArray rows = item.getJSONArray("points");
            if (rows.length() == 0 || rows.length() > PriceHistory.MAX_POINTS) {
                throw new JSONException("Each item needs 1 to 30 prices.");
            }
            for (int j = 0; j < rows.length(); j++) {
                JSONArray p = rows.getJSONArray(j);
                if (p.length() != 2) throw new JSONException("The backup has a price it cannot read.");
                long time = whole(p.get(0));
                long cents = whole(p.get(1));
                if (time <= 0 || time > 4102444800000L || cents < 0 || cents > 100_000_000) {
                    throw new JSONException("The backup has a price it cannot read.");
                }
            }
            valid.add(item);
        }
        // Favorites are never trimmed, so only the other histories count toward
        // the limit. Any backup this phone or another one made fits it.
        SharedPreferences favs = PriceHistory.meta(c);
        Set<String> others = new HashSet<>();
        for (String k : PriceHistory.keys(c)) {
            if (!favs.getBoolean(k + "_favorite", false)) others.add(k);
        }
        for (JSONObject item : valid) {
            String k = item.getString("key");
            boolean existing = !PriceHistory.points(c, k).isEmpty();
            boolean favorite = existing ? favs.getBoolean(k + "_favorite", false) : item.optBoolean("favorite");
            if (!favorite) others.add(k);
        }
        if (others.size() > PriceHistory.MAX_HISTORIES) {
            throw new JSONException("Restoring would keep more than 128 items that are not favorites. Delete some histories first.");
        }

        SharedPreferences.Editor data = PriceHistory.data(c).edit();
        SharedPreferences.Editor meta = PriceHistory.meta(c).edit();
        for (JSONObject item : valid) {
            String k = item.getString("key");
            TreeMap<Long, Long> merged = new TreeMap<>();
            JSONArray rows = item.getJSONArray("points");
            for (int j = 0; j < rows.length(); j++) {
                JSONArray p = rows.getJSONArray(j);
                merged.put(p.getLong(0), p.getLong(1));
            }
            boolean existing = !PriceHistory.points(c, k).isEmpty();
            for (Point p : PriceHistory.points(c, k)) merged.put(p.time, p.cents);
            while (merged.size() > PriceHistory.MAX_POINTS) merged.pollFirstEntry();
            List<Point> out = new ArrayList<>();
            for (Map.Entry<Long, Long> e : merged.entrySet()) out.add(new Point(e.getKey(), e.getValue()));
            data.putString(k, PriceHistory.encode(out));
            meta.putString(k + "_name", bounded(item, "name", "Saved item"))
                    .putString(k + "_seller", bounded(item, "seller", ""));
            // Favorites and targets already on the phone are kept.
            if (!existing) {
                meta.putBoolean(k + "_favorite", item.optBoolean("favorite"));
                long target = item.optLong("targetCents", -1);
                if (target >= 0) meta.putLong(k + "_target", target);
            }
        }
        data.apply();
        meta.apply();
        return valid.size();
    }

    static String csv(Context c) {
        StringBuilder b = new StringBuilder("name,seller,seen_utc,price_usd,favorite,target_usd\r\n");
        SimpleDateFormat f = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.ROOT);
        f.setTimeZone(TimeZone.getTimeZone("UTC"));
        SharedPreferences m = PriceHistory.meta(c);
        for (String k : PriceHistory.keys(c)) {
            long target = m.getLong(k + "_target", -1);
            for (Point p : PriceHistory.points(c, k)) {
                b.append(csvField(PriceHistory.name(c, k))).append(',')
                        .append(csvField(m.getString(k + "_seller", ""))).append(',')
                        .append(f.format(new Date(p.time))).append(',')
                        .append(String.format(Locale.ROOT, "%.2f", p.cents / 100.0)).append(',')
                        .append(m.getBoolean(k + "_favorite", false)).append(',')
                        .append(target < 0 ? "" : String.format(Locale.ROOT, "%.2f", target / 100.0))
                        .append("\r\n");
            }
        }
        return b.toString();
    }

    /** Quotes a CSV field, and stops a spreadsheet from reading it as a formula. */
    private static String csvField(String s) {
        if (!s.isEmpty() && "=+-@".indexOf(s.charAt(0)) >= 0) s = "'" + s;
        return "\"" + s.replace("\"", "\"\"") + "\"";
    }

    // ── Small UI helpers ────────────────────────────────────────────────────

    private static int dp(Context c, int n) {
        return WalmartViews.dp(c, n);
    }

    private static LinearLayout column(Context c) {
        LinearLayout v = new LinearLayout(c);
        v.setOrientation(LinearLayout.VERTICAL);
        int p = dp(c, 20);
        v.setPadding(p, dp(c, 8), p, p);
        return v;
    }

    private static TextView text(LinearLayout parent, String value, int sp) {
        TextView t = new TextView(parent.getContext());
        t.setText(value);
        t.setTextSize(sp);
        t.setPadding(0, dp(t.getContext(), 6), 0, dp(t.getContext(), 6));
        parent.addView(t, new LinearLayout.LayoutParams(-1, -2));
        return t;
    }

    private static CheckBox check(LinearLayout parent, String label) {
        CheckBox box = new CheckBox(parent.getContext());
        box.setText(label);
        parent.addView(box);
        return box;
    }

    private static void button(LinearLayout parent, String label, Runnable action) {
        Button b = new Button(parent.getContext());
        b.setText(label);
        b.setAllCaps(false);
        b.setMinHeight(dp(b.getContext(), 48));
        parent.addView(b, new LinearLayout.LayoutParams(-1, -2));
        b.setOnClickListener(v -> {
            try {
                action.run();
            } catch (Throwable t) {
                Log.w(TAG, "price history: " + label + ": " + t);
            }
        });
    }

    private static EditText input(LinearLayout parent, String hint, boolean number) {
        EditText e = new EditText(parent.getContext());
        e.setHint(hint);
        e.setSingleLine(true);
        if (number) e.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        parent.addView(e, new LinearLayout.LayoutParams(-1, -2));
        return e;
    }

    private static AlertDialog dialog(Context c, String title, LinearLayout body) {
        ScrollView scroll = new ScrollView(c);
        scroll.addView(body);
        return new AlertDialog.Builder(c).setTitle(title).setView(scroll).setNegativeButton("Close", null).show();
    }

    private static void message(Context c, String title, String text) {
        new AlertDialog.Builder(c).setTitle(title).setMessage(text).setPositiveButton("OK", null).show();
    }

    private static void confirm(Context c, String title, String text, Runnable action) {
        new AlertDialog.Builder(c).setTitle(title).setMessage(text)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Delete", (d, w) -> action.run()).show();
    }

    private static void copy(Context c, String label, String text) {
        ClipboardManager clip = (ClipboardManager) c.getSystemService(Context.CLIPBOARD_SERVICE);
        clip.setPrimaryClip(ClipData.newPlainText(label, text));
        Toast.makeText(c, "Copied", Toast.LENGTH_SHORT).show();
    }

    private static void share(Context c, String title, String text) {
        Intent send = new Intent(Intent.ACTION_SEND).setType("text/plain")
                .putExtra(Intent.EXTRA_SUBJECT, title).putExtra(Intent.EXTRA_TEXT, text);
        c.startActivity(Intent.createChooser(send, title));
    }

    /** A line chart of the saved prices. The dated list under it gives the exact amounts. */
    private static final class Chart extends View {
        private final List<Point> points;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

        Chart(Context c, List<Point> points) {
            super(c);
            this.points = points;
            setContentDescription("Chart of the saved prices. The dated prices are listed below it.");
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            Context c = getContext();
            float pad = dp(c, 8);
            float top = dp(c, 24);
            float bottom = getHeight() - dp(c, 26);
            long lo = Long.MAX_VALUE;
            long hi = 0;
            for (Point p : points) {
                lo = Math.min(lo, p.cents);
                hi = Math.max(hi, p.cents);
            }
            long first = points.get(0).time;
            long last = points.get(points.size() - 1).time;
            double range = Math.max(1, hi - lo);
            paint.setColor(0xff0071dc);
            paint.setStrokeWidth(dp(c, 2));
            float px = 0;
            float py = 0;
            for (int i = 0; i < points.size(); i++) {
                Point p = points.get(i);
                float x = pad + (getWidth() - 2 * pad) * (float) ((p.time - first) / (double) Math.max(1, last - first));
                float y = hi == lo ? (top + bottom) / 2 : bottom - (bottom - top) * (float) ((p.cents - lo) / range);
                if (i > 0) canvas.drawLine(px, py, x, y, paint);
                canvas.drawCircle(x, y, dp(c, 3), paint);
                px = x;
                py = y;
            }
            paint.setTextSize(dp(c, 12));
            canvas.drawText(PriceHistory.money(lo) + " to " + PriceHistory.money(hi), pad, top - 6, paint);
            DateFormat f = DateFormat.getDateInstance(DateFormat.SHORT);
            canvas.drawText(f.format(new Date(first)) + " to " + f.format(new Date(last)), pad, getHeight() - pad, paint);
        }
    }
}
