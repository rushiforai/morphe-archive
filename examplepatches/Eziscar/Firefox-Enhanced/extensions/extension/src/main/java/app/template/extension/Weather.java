package app.template.extension;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.drawable.*;
import android.view.ContextThemeWrapper;
import android.content.res.Configuration;
import android.graphics.Rect;
import android.os.Build;
import android.view.inputmethod.EditorInfo;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.*;
import android.widget.*;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.lang.ref.WeakReference;
import java.net.URL;
import java.util.Scanner;
import java.util.WeakHashMap;
import java.util.function.IntConsumer;
import org.json.JSONArray;
import org.json.JSONObject;

/** A small weather pill on the home screen. Data from open-meteo.com, no key or location needed. */
final class Weather {
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final String TAG = "fxmods_weather";
    private static long asked;
    private static final WeakHashMap<View, Float> ROUNDED = new WeakHashMap<>();
    private static final WeakHashMap<View, String> FITTED = new WeakHashMap<>();

    private static SharedPreferences prefs(Activity a) {
        return a.getSharedPreferences("firefox_mods_weather", Activity.MODE_PRIVATE);
    }

    private static WeakReference<View> shown = new WeakReference<>(null);

    static void hideNow() {
        View pill = shown.get();
        if (pill != null) pill.post(() -> pill.setVisibility(View.GONE));
    }

    static void update(Activity activity, View root) {
        View home = FirefoxMods.find(activity, root, "homepageView");
        TextView pill = root.findViewWithTag(TAG);
        boolean searching = ShareRow.editing(activity, root);
        boolean enabled = prefs(activity).getBoolean("on", true);
        if (searching || !enabled || home == null || !home.isShown() || typing(root)) {
            if (pill != null && pill.getVisibility() != View.GONE) pill.setVisibility(View.GONE);
            return;
        }
        // Right beside the homepage, so search pages and panels drawn later cover it.
        ViewGroup content = home.getParent() instanceof ViewGroup
                && !(home.getParent() instanceof LinearLayout)
                ? (ViewGroup) home.getParent() : root.findViewById(android.R.id.content);
        if (content == null) return;
        if (pill != null && pill.getParent() != content) {
            ((ViewGroup) pill.getParent()).removeView(pill);
            pill = null;
        }
        float dp = activity.getResources().getDisplayMetrics().density;
        if (pill == null) {
            pill = new TextView(activity);
            pill.setTag(TAG);
            pill.setTextColor(themeColor(activity, "colorOnSurface", 0xFFFBFBFE));
            pill.setTextSize(14);
            pill.setPadding((int) (14 * dp), (int) (8 * dp), (int) (14 * dp), (int) (8 * dp));
            GradientDrawable back = new GradientDrawable();
            back.setColor(themeColor(activity, "colorSurfaceContainerHigh", 0xFF2F2F35));
            back.setCornerRadius(40 * dp);
            pill.setBackground(back);
            pill.setOnClickListener(v -> activity.startActivity(new Intent("weather_city")
                    .setClassName(activity, FirefoxMods.OptionActivity.class.getName())));
            // Same height and edge distance as Firefox's private browsing button.
            pill.setGravity(Gravity.CENTER);
            pill.setPadding((int) (12 * dp), 0, (int) (12 * dp), 0);
            int above = content.indexOfChild(home);
            content.addView(pill, above < 0 ? -1 : above + 1,
                    new ViewGroup.MarginLayoutParams(-2, (int) (34 * dp)));
            shown = new WeakReference<>(pill);
        }
        if (pill.getVisibility() != View.VISIBLE) pill.setVisibility(View.VISIBLE);
        // Fade together with the homepage.
        if (pill.getAlpha() != home.getAlpha()) pill.setAlpha(home.getAlpha());

        // Sit under the status bar, or under the address bar when that is at the top.
        int[] base = new int[2], at = new int[2];
        content.getLocationInWindow(base);
        base[0] += content.getPaddingLeft();
        base[1] += content.getPaddingTop();
        WindowInsets insets = root.getRootWindowInsets();
        int top = insets == null ? 0 : insets.getStableInsetTop();
        View bar = FirefoxMods.find(activity, root, "composable_toolbar");
        if (bar != null && bar.isShown()) {
            bar.getLocationInWindow(at);
            if (at[1] < root.getHeight() / 3) top = Math.max(top, at[1] + bar.getHeight());
        }
        SharedPreferences look = prefs(activity);
        ViewGroup.LayoutParams size = pill.getLayoutParams();
        int high = (int) (look.getInt("height", 34) * dp);
        int wide = (int) (look.getInt("wide", 100) * dp);
        if (size.height != high || size.width != wide) {
            size.height = high;
            size.width = wide;
            pill.setLayoutParams(size);
        }
        float radius = look.getInt("round", 28) * dp;
        GradientDrawable shape = (GradientDrawable) pill.getBackground();
        if (!Float.valueOf(radius).equals(ROUNDED.get(pill))) {
            ROUNDED.put(pill, radius);
            shape.setCornerRadius(radius);
        }
        home.getLocationInWindow(at);
        float y = Math.max(at[1], top) - base[1] + (15 + look.getInt("down", 0)) * dp;
        float room = Math.max(0, home.getWidth() - pill.getWidth() - 16 * dp);
        float x = at[0] - base[0] + 8 * dp + room * look.getInt("across", 0) / 100f;
        if (pill.getTranslationX() != x) pill.setTranslationX(x);
        if (pill.getTranslationY() != y) pill.setTranslationY(y);

        SharedPreferences prefs = prefs(activity);
        String text = prefs.getString("text", "Weather…");
        if (!text.contentEquals(pill.getText())) pill.setText(text);
        fit(pill, text, wide, high, dp);
        long now = System.currentTimeMillis();
        boolean stale = now - prefs.getLong("time", 0) > 30 * 60 * 1000;
        if (stale && now - asked > 60 * 1000) {
            asked = now;
            fetch(activity);
        }
    }

    private static int themeColor(Activity activity, String name, int fallback) {
        int id = activity.getResources().getIdentifier(name, "attr", activity.getPackageName());
        TypedValue value = new TypedValue();
        if (id == 0 || !activity.getTheme().resolveAttribute(id, value, true)) return fallback;
        return value.resourceId != 0 ? activity.getColor(value.resourceId) : value.data;
    }

    private static String get(String address) throws Exception {
        HttpURLConnection c = (HttpURLConnection) new URL(address).openConnection();
        c.setConnectTimeout(10000);
        c.setReadTimeout(10000);
        try (InputStream in = c.getInputStream()) {
            return new Scanner(in, "UTF-8").useDelimiter("\\A").next();
        } finally {
            c.disconnect();
        }
    }

    private static void fetch(Activity activity) {
        SharedPreferences prefs = prefs(activity);
        String lat = prefs.getString("lat", "23.81"), lon = prefs.getString("lon", "90.41");
        new Thread(() -> {
            try {
                JSONObject now = new JSONObject(get("https://api.open-meteo.com/v1/forecast?latitude="
                        + lat + "&longitude=" + lon + "&current=temperature_2m,weather_code,is_day"))
                        .getJSONObject("current");
                int code = now.getInt("weather_code");
                String sky = code == 0 ? (now.getInt("is_day") == 1 ? "☀️" : "🌙")
                        : code <= 3 ? "⛅" : code <= 48 ? "🌫️" : code >= 95 ? "⛈️"
                        : code >= 71 && code <= 77 ? "❄️" : "🌧️";
                // Skip the answer if the city changed while we were asking.
                if (!lat.equals(prefs.getString("lat", "23.81"))
                        || !lon.equals(prefs.getString("lon", "90.41"))) return;
                prefs.edit().putString("text", sky + "  "
                                + Math.round(now.getDouble("temperature_2m")) + "°C")
                        .putLong("time", System.currentTimeMillis()).apply();
            } catch (Exception ignored) {
                // Offline: keep the last reading and try again in a minute.
            }
        }).start();
    }

    static boolean typing(View root) {
        if (Build.VERSION.SDK_INT >= 30) {
            WindowInsets insets = root.getRootWindowInsets();
            return insets != null && insets.isVisible(WindowInsets.Type.ime());
        }
        Rect frame = new Rect();
        root.getWindowVisibleDisplayFrame(frame);
        return root.getHeight() - frame.bottom > root.getHeight() / 5;
    }

    private static GradientDrawable round(int color, float radius) {
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(color);
        shape.setCornerRadius(radius);
        return shape;
    }

    /** A bottom sheet in Firefox's style: type a city, then tap a match. */
    static void choose(Activity activity) {
        float dp = activity.getResources().getDisplayMetrics().density;
        boolean night = (activity.getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
        int surface = night ? 0xFF1F1F24 : 0xFFFBFBFE;
        int card = night ? 0xFF2F2F35 : 0xFFF0EFF5;
        int text = night ? 0xFFFBFBFE : 0xFF15141A;
        int accent = Build.VERSION.SDK_INT >= 31 ? activity.getColor(night
                ? android.R.color.system_accent1_200 : android.R.color.system_accent1_600)
                : night ? 0xFFB6C4FF : 0xFF4355B9;

        LinearLayout sheet = new LinearLayout(activity);
        sheet.setOrientation(LinearLayout.VERTICAL);
        int pad = (int) (20 * dp);
        sheet.setPadding(pad, pad, pad, pad);
        GradientDrawable back = round(surface, 0);
        float r = 28 * dp;
        back.setCornerRadii(new float[] {r, r, r, r, 0, 0, 0, 0});
        sheet.setBackground(back);

        TextView title = new TextView(activity);
        title.setText("Weather city");
        title.setTextColor(text);
        title.setTextSize(20);
        sheet.addView(title);

        EditText input = new EditText(activity);
        input.setHint("Search city");
        input.setSingleLine();
        input.setTextColor(text);
        input.setHintTextColor((text & 0x00FFFFFF) | 0x80000000);
        input.setTextSize(16);
        input.setImeOptions(EditorInfo.IME_ACTION_SEARCH);
        input.setBackground(round(card, 28 * dp));
        input.setPadding(pad, 0, pad, 0);
        LinearLayout.LayoutParams field = new LinearLayout.LayoutParams(-1, (int) (56 * dp));
        field.topMargin = field.bottomMargin = (int) (16 * dp);
        sheet.addView(input, field);

        LinearLayout list = new LinearLayout(activity);
        list.setOrientation(LinearLayout.VERTICAL);
        ScrollView scroll = new ScrollView(activity);
        scroll.addView(list);
        sheet.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));

        Dialog dialog = new Dialog(activity, android.R.style.Theme_DeviceDefault_Dialog_NoActionBar);
        dialog.setContentView(sheet);
        dialog.setOnDismissListener(d -> activity.finish());
        final Runnable[] next = {null};
        input.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                if (next[0] != null) MAIN.removeCallbacks(next[0]);
                String name = s.toString().trim();
                if (name.length() < 2) {
                    list.removeAllViews();
                    list.setTag(null);
                    return;
                }
                // Wait for a short pause, so each letter doesn't send its own request.
                next[0] = () -> search(activity, dialog, list, name, text, card, accent);
                MAIN.postDelayed(next[0], 300);
            }
        });
        input.setOnEditorActionListener((view, action, event) -> {
            String name = input.getText().toString().trim();
            if (!name.isEmpty()) search(activity, dialog, list, name, text, card, accent);
            return true;
        });
        dialog.show();
        Window window = dialog.getWindow();
        window.setBackgroundDrawable(new ColorDrawable(0));
        window.getDecorView().setPadding(0, 0, 0, 0);
        window.setGravity(Gravity.BOTTOM);
        window.setLayout(-1, (int) (activity.getResources().getDisplayMetrics().heightPixels * 0.6f));
        window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        input.requestFocus();
    }

    /** Sizes text and emoji to the pill, whatever its width and height. */
    private static void fit(TextView pill, String text, int width, int height, float dp) {
        String state = text + width + "x" + height;
        if (state.equals(FITTED.get(pill))) return;
        FITTED.put(pill, state);
        int side = (int) Math.min(12 * dp, width / 10f);
        pill.setPadding(side, 0, side, 0);
        pill.setMaxLines(1);
        pill.setIncludeFontPadding(false);
        Paint measure = new Paint(pill.getPaint());
        measure.setTextSize(100);
        float byWidth = (width - 2 * side) * 96f / Math.max(1f, measure.measureText(text));
        pill.setTextSize(TypedValue.COMPLEX_UNIT_PX, Math.min(height * 0.46f, byWidth));
    }

    private static int system(Activity a, String name, int fallback) {
        int id = a.getResources().getIdentifier(name, "color", "android");
        return id == 0 ? fallback : a.getResources().getColor(id);
    }

    /** The weather page, built like the other settings pages. */
    static void options(Activity activity) {
        Pages p = new Pages(activity);
        p.preview(Mock.PORTRAIT, 420);
        p.section("Weather");
        p.toggle("firefox_mods_weather", "on", true, "Show weather",
                "A small weather pill on the home page");
        p.row(null, "City", "Choose where the forecast is for", null)
                .setOnClickListener(v -> choose(activity));
        p.section("Size and shape");
        int screen = (int) (activity.getResources().getDisplayMetrics().widthPixels
                / activity.getResources().getDisplayMetrics().density);
        p.slider("firefox_mods_weather", "wide", "Width", 60, screen - 16, 100);
        p.slider("firefox_mods_weather", "height", "Height", 28, 72, 34);
        p.slider("firefox_mods_weather", "round", "Roundness", 0, 36, 28);
        p.section("Position");
        p.slider("firefox_mods_weather", "across", "Left to right", 0, 100, 0);
        p.slider("firefox_mods_weather", "down", "Top to bottom", 0, 600, 0);
        p.seal();
        Pages.open(activity, "Weather", p.list);
    }

    private static TextView label(Context c, LinearLayout parent, String value, int color, int sp) {
        TextView view = new TextView(c);
        view.setText(value);
        view.setTextColor(color);
        view.setTextSize(sp);
        parent.addView(view);
        return view;
    }

    private static TextView row(Activity activity, LinearLayout list, String label, int color, int card) {
        float dp = activity.getResources().getDisplayMetrics().density;
        TextView row = new TextView(activity);
        row.setText(label);
        row.setTextColor(color);
        row.setTextSize(16);
        row.setPadding((int) (20 * dp), (int) (16 * dp), (int) (20 * dp), (int) (16 * dp));
        row.setBackground(round(card, 16 * dp));
        LinearLayout.LayoutParams place = new LinearLayout.LayoutParams(-1, -2);
        place.bottomMargin = (int) (4 * dp);
        list.addView(row, place);
        return row;
    }

    private static void search(Activity activity, Dialog dialog, LinearLayout list, String name,
            int text, int card, int accent) {
        list.setTag(name);
        if (list.getChildCount() == 0) row(activity, list, "Searching…", accent, card);
        new Thread(() -> {
            JSONArray found = null;
            try {
                found = new JSONObject(get("https://geocoding-api.open-meteo.com/v1/search?count=30&name="
                        + Uri.encode(name))).optJSONArray("results");
            } catch (Exception ignored) {
                // Reported below.
            }
            JSONArray results = found;
            MAIN.post(() -> {
                // Ignore answers for text that has changed since.
                if (!dialog.isShowing() || !name.equals(list.getTag())) return;
                list.removeAllViews();
                if (results == null || results.length() == 0) {
                    row(activity, list, "No city found. Check the name and your connection.", text, card);
                    return;
                }
                for (int i = 0; i < results.length(); i++) {
                    JSONObject r = results.optJSONObject(i);
                    String label = r.optString("name") + "\n" + r.optString("admin1") + ", "
                            + r.optString("country");
                    row(activity, list, label, text, card).setOnClickListener(v -> {
                        prefs(activity).edit().remove("text").remove("time")
                                .putString("lat", r.optString("latitude"))
                                .putString("lon", r.optString("longitude")).apply();
                        asked = 0;
                        dialog.dismiss();
                    });
                }
            });
        }).start();
    }
}
