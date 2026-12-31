package app.morphe.extension.meteofrance;

import android.content.Context;
import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Path;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.widget.LinearLayout;
import android.view.Gravity;
import android.view.View;
import android.widget.TextView;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.lang.ref.ReferenceQueue;
import java.lang.ref.WeakReference;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.Executors;
import java.util.concurrent.ExecutorService;
import javax.net.ssl.HttpsURLConnection;
import kotlin.Unit;
import kotlin.jvm.functions.Function1;
import org.json.JSONArray;
import org.json.JSONObject;

/** Companion to the 8.8.0 forecast card. Only visible cards can initiate a request. */
public final class Humidity {
    private static final String FIELD = "relative_humidity_2m";
    private static final String SERVICE = "https://api.open-meteo.com/v1/meteofrance";
    private static final long CACHE_MS = 15 * 60_000L;
    private static final long RETRY_MS = 60_000L;
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final ExecutorService IO = Executors.newSingleThreadExecutor();
    private static final ReferenceQueue<Object> QUEUE = new ReferenceQueue<>();
    private static final Map<Identity, Reading> MODELS = new HashMap<>();

    // Equal weather in different cities must never cause a humidity match.
    private static final class Identity extends WeakReference<Object> {
        final int hash;
        Identity(Object value) {
            super(value, QUEUE);
            hash = System.identityHashCode(value);
        }
        @Override public int hashCode() { return hash; }
        @Override public boolean equals(Object other) {
            if (other == this) return true;
            Object value = get();
            return value != null && other instanceof Identity && value == ((Identity) other).get();
        }
    }

    private static final class Reading {
        final String point;
        final long time;
        Reading(String point, long time) { this.point = point; this.time = time; }
    }

    private static synchronized void remember(Object model, Reading reading) {
        Object dead;
        while ((dead = QUEUE.poll()) != null) MODELS.remove(dead);
        if (reading != null && model != null) MODELS.put(new Identity(model), reading);
    }

    private static synchronized Reading find(Object model) { return MODELS.get(new Identity(model)); }

    public static void transfer(Object source, Object target) {
        Reading r = find(source);
        remember(target, r);
    }

    // Only the app has these model classes. Their public getters are stable in 8.8.0.
    private static Object get(Object model, String name) throws ReflectiveOperationException {
        return model.getClass().getMethod(name).invoke(model);
    }

    private static String point(Object model) throws ReflectiveOperationException {
        Object c = get(model, "getCoordinates");
        double lat = (Double) get(c, "getLat");
        double lon = (Double) get(c, "getLong");
        if (!(Math.abs(lat) <= 90 && Math.abs(lon) <= 180)) return null;
        return String.format(Locale.ROOT, "latitude=%.2f&longitude=%.2f", lat, lon);
    }

    public static void observation(Object data) {
        try {
            String key = point(data);
            if (key != null) remember(data, new Reading(key, 0));
        } catch (ReflectiveOperationException | RuntimeException ignored) { /* No matching observation. */ }
    }

    public static void forecast(Object data) {
        try {
            String key = point(data);
            if (key == null) return;
            for (Object moment : (List<?>) get(data, "getMoments")) {
                long seconds = (Long) get(moment, "getTime");
                if (seconds > 0) remember(moment, new Reading(key, seconds));
            }
        } catch (ReflectiveOperationException | RuntimeException ignored) { /* No matching forecast. */ }
    }

    private static final class Entries extends ArrayList<Object> {
        final Reading reading;
        float width, gap, spacing;
        Entries(List<?> rows, Reading reading) { super(rows); this.reading = reading; }
    }

    public static float rowGap(List<?> rows, float original) {
        return rows instanceof Entries && rows.size() >= 4 ? -2f : original;
    }

    public static float columns(List<?> rows, float width, float gap, float spacing) {
        if (!(rows instanceof Entries)) return width;
        Entries entries = (Entries) rows;
        // Allow enough space for the icon and the longer humidity label.
        entries.width = Math.max(width, 78);
        entries.gap = gap;
        entries.spacing = spacing;
        return entries.width;
    }

    public static List<?> bindCurrent(Object model, List<?> rows) {
        Reading r = find(model);
        if (r == null) return rows;
        Entries current = new Entries(rows, new Reading(r.point, 0));
        // Reclaim the empty gust slot so the card centers the visible rows.
        if (current.size() == 2 && current.get(1).getClass().getName()
                .endsWith("ForecastInfoEntry$Placeholder")) {
            current.remove(1);
        }
        return current;
    }

    public static List<?> bindForecast(Object model, List<?> rows) {
        Reading r = find(model);
        return r == null || r.time == 0 ? rows : new Entries(rows, r);
    }

    private static final Function1<Context, View> FACTORY = Row::new;
    public static Function1<Context, View> factory() { return FACTORY; }
    public static Function1<View, Unit> update(List<?> rows, boolean first) {
        if (!(rows instanceof Entries)) return null;
        Reading r = ((Entries) rows).reading;
        if (first != (r.time == 0)) return null;
        return view -> {
            ((Row) view).bind((Entries) rows);
            return Unit.INSTANCE;
        };
    }

    private static final class Drop extends View {
        private final Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path outline = new Path();

        Drop(Context context) {
            super(context);
            stroke.setStyle(Paint.Style.STROKE);
            stroke.setColor(Color.WHITE);
            stroke.setStrokeWidth(1.6f);
            stroke.setStrokeJoin(Paint.Join.ROUND);
            outline.moveTo(10, 1.5f);
            outline.cubicTo(8, 4, 3.5f, 8, 3.5f, 12);
            outline.cubicTo(3.5f, 20.5f, 16.5f, 20.5f, 16.5f, 12);
            outline.cubicTo(16.5f, 8, 12, 4, 10, 1.5f);
            outline.close();
        }

        @Override protected void onDraw(Canvas canvas) {
            canvas.save();
            canvas.scale(getWidth() / 20f, getHeight() / 20f);
            canvas.drawPath(outline, stroke);
            canvas.restore();
        }
    }

    private static final class Row extends LinearLayout {
        private final LinearLayout strip;
        private final TextView label, value, link;
        private Reading reading;

        Row(Context context) {
            super(context);
            setOrientation(VERTICAL);
            strip = new LinearLayout(context);
            strip.setGravity(Gravity.CENTER_VERTICAL);
            strip.setBaselineAligned(false);
            addView(strip, LayoutParams.WRAP_CONTENT, dp(25));
            strip.addView(new Drop(context), dp(20), dp(20));
            boolean french = "fr".equals(getResources().getConfiguration().getLocales().get(0).getLanguage());
            label = text(french ? "Humidité" : "Humidity", 12);
            strip.addView(label);
            value = text("", 14);
            value.setTextColor(0xff0c2e7a);
            value.setTypeface(Typeface.DEFAULT_BOLD);
            value.setGravity(Gravity.CENTER);
            GradientDrawable pill = new GradientDrawable();
            pill.setColor(Color.WHITE);
            pill.setCornerRadius(dp(4));
            value.setBackground(pill);
            strip.addView(value, dp(55), dp(25));
            link = text("Open-Meteo", 10);
            link.setContentDescription(french ? "Données d’humidité Open-Meteo" : "Humidity data by Open-Meteo");
            link.setPaintFlags(link.getPaintFlags() | Paint.UNDERLINE_TEXT_FLAG);
            link.setOnClickListener(v -> {
                try {
                    context.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://open-meteo.com/"))
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
                } catch (RuntimeException ignored) { /* No browser available. */ }
            });
            setVisibility(GONE);
        }

        private int dp(float size) {
            return Math.round(size * getResources().getDisplayMetrics().density);
        }

        private TextView text(String content, int size) {
            TextView v = new TextView(getContext());
            v.setTextColor(Color.WHITE);
            v.setTextSize(size);
            v.setIncludeFontPadding(false);
            v.setMaxLines(1);
            v.setText(content);
            v.setGravity(Gravity.CENTER_VERTICAL);
            return v;
        }

        void bind(Entries entries) {
            reading = entries.reading;
            boolean current = reading.time == 0;
            int column = dp(entries.width) + dp(entries.gap + entries.spacing);
            label.setPaddingRelative(dp(entries.spacing), 0, 0, 0);
            label.setWidth(column - dp(20));
            setPadding(0, current ? dp(14) : 0, 0, 0);
            LinearLayout parent = current ? strip : this;
            if (link.getParent() != parent) {
                if (link.getParent() != null) ((LinearLayout) link.getParent()).removeView(link);
                parent.addView(link, LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT);
            }
            link.setPaddingRelative(current ? dp(10) : column, current ? 0 : dp(3), 0, 0);
            display(null);
            if (isAttachedToWindow()) request(this);
        }

        @Override protected void onAttachedToWindow() {
            super.onAttachedToWindow();
            if (reading != null) request(this);
        }

        void display(Integer percent) {
            if (percent == null) { setVisibility(GONE); return; }
            value.setText(percent + " %");
            setVisibility(VISIBLE);
        }
    }

    private static final class Data {
        final Map<Long, Integer> values = new HashMap<>();
        long expiry;
        void add(long t, Object value) {
            if (!(value instanceof Number)) return;
            double n = ((Number) value).doubleValue();
            if (n >= 0 && n <= 100) values.put(t, (int) Math.round(n));
        }
    }

    // The main thread owns the cache and listeners. No Activity is retained.
    private static final android.util.LruCache<String, Data> CACHE = new android.util.LruCache<>(12);
    private static final Map<String, List<WeakReference<Row>>> PENDING = new HashMap<>();

    private static void request(Row row) {
        Reading r = row.reading;
        Data hit = CACHE.get(r.point);
        if (hit != null && hit.expiry > SystemClock.elapsedRealtime()) {
            row.display(hit.values.get(r.time));
            return;
        }
        String point = r.point;
        List<WeakReference<Row>> waiting = PENDING.get(point);
        if (waiting != null) {
            for (WeakReference<Row> ref : waiting) {
                if (ref.get() == row) return;
            }
            waiting.add(new WeakReference<>(row));
            return;
        }
        waiting = new ArrayList<>();
        waiting.add(new WeakReference<>(row));
        PENDING.put(point, waiting);
        IO.execute(() -> {
            Data result = new Data();
            try {
                fetch(point, result);
            } catch (Exception ignored) { /* Weather remains usable offline. */ }
            result.expiry = SystemClock.elapsedRealtime() + (result.values.isEmpty() ? RETRY_MS : CACHE_MS);
            MAIN.post(() -> {
                CACHE.put(point, result);
                for (WeakReference<Row> ref : PENDING.remove(point)) {
                    Row target = ref.get();
                    if (target != null && target.reading.point.equals(point)) {
                        target.display(result.values.get(target.reading.time));
                    }
                }
            });
        });
    }

    private static void fetch(String point, Data result) throws Exception {
        URL url = new URL(SERVICE + "?" + point + "&current=" + FIELD + "&hourly=" + FIELD
                + "&forecast_days=4&timeformat=unixtime");
        HttpsURLConnection c = (HttpsURLConnection) url.openConnection();
        c.setConnectTimeout(5000);
        c.setReadTimeout(5000);
        c.setInstanceFollowRedirects(false);
        try {
            if (c.getResponseCode() != 200) return;
            try (InputStream input = c.getInputStream()) {
                ByteArrayOutputStream b = new ByteArrayOutputStream();
                byte[] buffer = new byte[4096];
                for (int n; (n = input.read(buffer)) != -1;) {
                    if (b.size() + n > 65536) return;
                    b.write(buffer, 0, n);
                }
                JSONObject root = new JSONObject(b.toString("UTF-8"));
                JSONObject now = root.optJSONObject("current");
                if (now != null) result.add(0, now.opt(FIELD));
                JSONObject hourly = root.getJSONObject("hourly");
                JSONArray times = hourly.getJSONArray("time");
                JSONArray values = hourly.getJSONArray(FIELD);
                for (int i = 0; i < times.length(); i++) {
                    long t = times.optLong(i, -1);
                    if (t > 0) result.add(t, values.opt(i));
                }
            }
        } finally { c.disconnect(); }
    }
}
