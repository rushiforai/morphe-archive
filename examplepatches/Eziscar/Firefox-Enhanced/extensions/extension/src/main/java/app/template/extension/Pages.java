package app.template.extension;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.view.*;
import android.widget.*;

import java.util.ArrayList;
import java.util.List;

/** Settings screens laid out like Firefox's own: a back arrow, then grouped cards. */
final class Pages {
    private final Activity a;
    private final float dp;
    private final int text, soft, accent;
    final LinearLayout list;
    private final List<View> group = new ArrayList<>();

    Pages(Activity a) {
        this.a = a;
        dp = a.getResources().getDisplayMetrics().density;
        boolean night = Reflect.night(a);
        text = night ? 0xFFE6E1E5 : 0xFF1D1B20;
        soft = night ? 0xFFC6C5D0 : 0xFF46464F;
        accent = accent(a);
        list = new LinearLayout(a);
        list.setOrientation(LinearLayout.VERTICAL);
        list.setPadding(px(12), 0, px(12), px(32));
    }

    static int accent(Context c) {
        boolean night = Reflect.night(c);
        return Reflect.system(c, night ? "system_accent1_200" : "system_accent1_600", 0xFF7B61FF);
    }

    private int px(float value) {
        return (int) (value * dp);
    }

    /** The bar at the top of every page. */
    static View toolbar(Activity a, String title, Runnable back) {
        float dp = a.getResources().getDisplayMetrics().density;
        int color = Reflect.night(a) ? 0xFFE6E1E5 : 0xFF1D1B20;
        LinearLayout bar = new LinearLayout(a);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPadding((int) (4 * dp), 0, (int) (16 * dp), 0);
        bar.setMinimumHeight((int) (64 * dp));
        Knob arrow = new Knob(a, Knob.ARROW, false, color, color);
        arrow.setContentDescription("Back");
        arrow.setOnClickListener(v -> back.run());
        bar.addView(arrow, new LinearLayout.LayoutParams((int) (48 * dp), (int) (48 * dp)));
        TextView name = new TextView(a);
        name.setText(title);
        name.setTextSize(20);
        name.setTextColor(color);
        name.setPadding((int) (12 * dp), 0, 0, 0);
        bar.addView(name);
        return bar;
    }

    /** Shows a toolbar over scrolling content; leaving it closes the activity. */
    static void open(Activity a, String title, View content) {
        boolean night = Reflect.night(a);
        Dialog d = new Dialog(a, night ? android.R.style.Theme_DeviceDefault_NoActionBar
                : android.R.style.Theme_DeviceDefault_Light_NoActionBar);
        LinearLayout all = new LinearLayout(a);
        all.setOrientation(LinearLayout.VERTICAL);
        all.setFitsSystemWindows(true);
        all.setBackgroundColor(FirefoxMods.surfaceOf(a));
        all.addView(toolbar(a, title, d::dismiss));
        ScrollView scroll = new ScrollView(a);
        scroll.addView(content);
        all.addView(scroll);
        d.setContentView(all);
        // Slides in from the side, like Firefox's own settings pages.
        all.setTranslationX(a.getResources().getDisplayMetrics().widthPixels / 4f);
        all.setAlpha(0);
        all.animate().translationX(0).alpha(1).setDuration(250).setInterpolator(Motion.EASE);
        d.setOnDismissListener(x -> a.finish());
        d.show();
        d.getWindow().setLayout(-1, -1);
    }

    static void show(Activity a, String option) {
        if (option.equals("sidebar")) {
            Sidebar.settingsPage(a);
            return;
        }
        Pages p = new Pages(a);
        if (option.equals("shortcuts")) p.shortcuts();
        else if (option.equals("header")) p.header();
        else p.shape();
        p.seal();
        open(a, option.equals("shortcuts") ? "Shortcuts"
                : option.equals("header") ? "Homepage header" : "Navigation shape", p.list);
    }

    /** One setting of the bar or address bar: a preview, then its choices or a slider. */
    static void option(Activity a, String key, String title, String[] names, int[] values,
            int min, int max, int usual, int preview, String thickness, boolean scrolling) {
        Pages p = new Pages(a);
        if (preview >= 0) {
            p.preview(preview, 420);
            ((Mock) p.list.getChildAt(p.list.getChildCount() - 1)).scrolling = scrolling;
        }
        if (names != null) {
            int[] stored = values;
            if (stored == null) {
                stored = new int[names.length];
                for (int i = 0; i < stored.length; i++) stored[i] = i;
            }
            p.section("Options");
            p.choices(key, usual, stored, names, null);
            if (thickness != null) {
                p.section("Thickness (tenths of a dp)");
                p.slider(thickness, 10, 40, 20);
            }
        } else {
            p.section(title);
            p.slider(key, min, max, usual);
        }
        p.seal();
        open(a, title, p.list);
    }

    void section(String name) {
        seal();
        TextView v = new TextView(a);
        v.setText(name);
        v.setTextSize(14);
        v.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        v.setTextColor(text);
        v.setPadding(px(4), px(20), 0, px(12));
        list.addView(v);
    }

    /** Large corners at the ends of a group, small ones inside. */
    void seal() {
        int color = Cards.color(a);
        for (int i = 0; i < group.size(); i++) {
            float t = px(i == 0 ? 16 : 2), b = px(i == group.size() - 1 ? 16 : 2);
            GradientDrawable shape = new GradientDrawable();
            shape.setColor(color);
            shape.setCornerRadii(new float[] {t, t, t, t, b, b, b, b});
            group.get(i).setBackground(new RippleDrawable(
                    ColorStateList.valueOf(0x22888888), shape, null));
        }
        group.clear();
    }

    private void add(View row) {
        LinearLayout.LayoutParams at = new LinearLayout.LayoutParams(-1, -2);
        at.topMargin = px(2);
        list.addView(row, at);
        group.add(row);
    }

    LinearLayout row(View lead, String name, String detail, View end) {
        LinearLayout row = new LinearLayout(a);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(px(22), px(14), px(20), px(14));
        row.setMinimumHeight(px(64));
        if (lead != null) row.addView(lead, new LinearLayout.LayoutParams(px(20), px(20)));
        LinearLayout words = new LinearLayout(a);
        words.setOrientation(LinearLayout.VERTICAL);
        words.setPadding(lead == null ? 0 : px(30), 0, px(12), 0);
        TextView title = new TextView(a);
        title.setText(name);
        title.setTextSize(16);
        title.setTextColor(text);
        words.addView(title);
        if (detail != null) {
            TextView second = new TextView(a);
            second.setText(detail);
            second.setTextSize(14);
            second.setTextColor(soft);
            words.addView(second);
        }
        row.addView(words, new LinearLayout.LayoutParams(0, -2, 1));
        if (end != null) row.addView(end, new LinearLayout.LayoutParams(px(52), px(32)));
        add(row);
        return row;
    }

    void preview(int kind, int height) {
        LinearLayout.LayoutParams at = new LinearLayout.LayoutParams(-1, px(height));
        at.setMargins(0, px(8), 0, px(8));
        list.addView(new Mock(a, kind), at);
    }

    private void choices(String key, int usual, int[] values, String[] names, String[] details) {
        SharedPreferences prefs = a.getSharedPreferences("firefox_mods", 0);
        Knob[] all = new Knob[values.length];
        for (int i = 0; i < values.length; i++) {
            final int value = values[i];
            all[i] = new Knob(a, Knob.RADIO, prefs.getInt(key, usual) == value, accent, text);
            row(all[i], names[i], details == null ? null : details[i], null).setOnClickListener(v -> {
                prefs.edit().putInt(key, value).apply();
                for (int n = 0; n < all.length; n++) all[n].set(values[n] == value);
            });
        }
    }

    private void slider(String key, int min, int max, int usual) {
        slider("firefox_mods", key, null, min, max, usual);
    }

    void slider(String file, String key, String name, int min, int max, int usual) {
        SharedPreferences prefs = a.getSharedPreferences(file, 0);
        String lead = name == null ? "" : name + "   ";
        LinearLayout box = new LinearLayout(a);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(px(8), px(14), px(8), px(14));
        TextView label = new TextView(a);
        label.setTextSize(16);
        label.setTextColor(text);
        label.setPadding(px(14), 0, 0, px(8));
        label.setText(lead + prefs.getInt(key, usual));
        Slider seek = new Slider(a, prefs.getInt(key, usual) - min, max - min, accent, 0, value -> {
            label.setText(lead + (value + min));
            prefs.edit().putInt(key, value + min).apply();
        });
        box.addView(label);
        box.addView(seek);
        add(box);
    }

    private void shape() {
        section("Portrait");
        preview(Mock.PAGE, 420);
        choices("shape", 0, new int[] {0, 2, 3}, new String[] {"Pill", "Soft square", "Default"},
                new String[] {"Fully rounded floating bar", "Gently rounded floating bar",
                        "Firefox's normal bar, in both orientations"});
        section("Landscape");
        preview(Mock.LANDSCAPE, 180);
        choices("landscape", 2, new int[] {0, 1, 2, 3},
                new String[] {"Corner floating pill", "Dual corner pills", "Docked bar",
                        "Unified top bar"},
                new String[] {"One pill at the bottom right", "One pill in each bottom corner",
                        "Full width at the bottom", "Buttons and address in one slim row"});
    }

    /** Firefox keeps a setting in its own file once changed, and the screen's file before. */
    static boolean firefox(Context c, String key, boolean usual) {
        SharedPreferences own = c.getSharedPreferences("fenix_preferences", 0);
        if (own.contains(key)) return own.getBoolean(key, usual);
        return c.getSharedPreferences(c.getPackageName() + "_preferences", 0).getBoolean(key, usual);
    }

    void toggle(String file, String key, boolean usual, String name, String detail) {
        SharedPreferences prefs = a.getSharedPreferences(file, 0);
        boolean on = file.equals("fenix_preferences") ? firefox(a, key, usual)
                : prefs.getBoolean(key, usual);
        Knob knob = new Knob(a, Knob.SWITCH, on, accent, soft);
        row(null, name, detail, knob).setOnClickListener(v -> {
            knob.set(!knob.on);
            prefs.edit().putBoolean(key, knob.on).apply();
        });
    }

    private void header() {
        SharedPreferences prefs = a.getSharedPreferences("firefox_mods", 0);
        preview(Mock.PORTRAIT, 420);
        section("Header");
        toggle("firefox_mods", "header_logo", true, "Firefox icon", "Show the logo beside the name");
        LinearLayout nameRow = row(null, "Name", Header.name(prefs), null);
        TextView current = (TextView) ((LinearLayout) nameRow.getChildAt(0)).getChildAt(1);
        nameRow.setOnClickListener(v -> rename(prefs, current));
        slider("firefox_mods", "header_size", "Icon size", 24, 64, 40);
        slider("firefox_mods", "header_round", "Icon roundness", 0, 50, 0);

        section("Position");
        slider("firefox_mods", "search_offset", "Move up or down", -40, 160, 0);
    }

    /** A Material dialog with one outlined field; empty goes back to "Firefox". */
    private void rename(SharedPreferences prefs, TextView current) {
        Dialog d = new Dialog(a, android.R.style.Theme_DeviceDefault_Dialog_NoActionBar);
        LinearLayout box = new LinearLayout(a);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(px(24), px(24), px(24), px(16));
        GradientDrawable back = new GradientDrawable();
        back.setColor(Cards.color(a));
        back.setCornerRadius(px(28));
        box.setBackground(back);
        TextView title = new TextView(a);
        title.setText("Header name");
        title.setTextSize(22);
        title.setTextColor(text);
        box.addView(title);
        EditText field = new EditText(a);
        field.setSingleLine(true);
        field.setHint("Firefox");
        field.setText(prefs.getString("header_name", ""));
        field.setSelection(field.length());
        field.setTextSize(16);
        field.setTextColor(text);
        field.setHintTextColor(soft);
        field.setFilters(new android.text.InputFilter[] {new android.text.InputFilter.LengthFilter(24)});
        field.setPadding(px(16), px(14), px(16), px(14));
        GradientDrawable outline = new GradientDrawable();
        outline.setStroke(px(2), accent);
        outline.setCornerRadius(px(8));
        field.setBackground(outline);
        LinearLayout.LayoutParams at = new LinearLayout.LayoutParams(-1, -2);
        at.topMargin = px(20);
        box.addView(field, at);
        LinearLayout buttons = new LinearLayout(a);
        buttons.setGravity(Gravity.END);
        for (String name : new String[] {"Cancel", "Save"}) {
            TextView button = new TextView(a);
            button.setText(name);
            button.setTextSize(14);
            button.setTextColor(accent);
            button.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            button.setPadding(px(16), px(14), px(16), px(10));
            button.setOnClickListener(v -> {
                if (name.equals("Save")) {
                    prefs.edit().putString("header_name", field.getText().toString().trim()).apply();
                    current.setText(Header.name(prefs));
                }
                d.dismiss();
            });
            buttons.addView(button);
        }
        LinearLayout.LayoutParams below = new LinearLayout.LayoutParams(-1, -2);
        below.topMargin = px(12);
        box.addView(buttons, below);
        d.setContentView(box);
        d.getWindow().setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(0));
        d.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE);
        d.show();
        d.getWindow().setLayout((int) Math.min(px(340),
                a.getResources().getDisplayMetrics().widthPixels * 0.9f), -2);
        field.requestFocus();
    }

    private void shortcuts() {
        preview(Mock.PORTRAIT, 420);
        section("Shortcuts");
        toggle("fenix_preferences", "pref_key_show_top_sites", true, "Shortcuts",
                "Show site shortcuts on the home page");
        toggle("firefox_mods", "shortcut_labels", true, "Labels", "Show names under icons");
        toggle("firefox_mods", "shortcut_back", true, "Icon background", "A circle behind each icon");
        section("Icon size (dp)");
        slider("shortcut_size", 24, 52, 36);
        section("Icon roundness (%)");
        slider("shortcut_round", 0, 50, 24);
        section("Sites");
        toggle("fenix_preferences", "pref_key_enable_contile", true, "Sponsored shortcuts",
                "Paid shortcuts among your own");
        toggle("fenix_preferences", "pref_key_show_top_frecent_sites", true,
                "Frequently visited sites", "Fill free places with sites you visit often");
    }

    /** Material radio button, switch and back arrow, drawn so phones can't restyle them. */
    static final class Knob extends View {
        static final int RADIO = 0, SWITCH = 1, ARROW = 2;
        boolean on;
        private float at;
        private final int kind, accent, edge;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

        Knob(Context c, int kind, boolean on, int accent, int edge) {
            super(c);
            this.kind = kind;
            this.on = on;
            this.at = on ? 1 : 0;
            this.accent = accent;
            this.edge = edge;
        }

        void set(boolean value) {
            if (on == value) return;
            on = value;
            android.animation.ValueAnimator move =
                    android.animation.ValueAnimator.ofFloat(at, value ? 1 : 0);
            move.setDuration(200).setInterpolator(Motion.EASE);
            move.addUpdateListener(v -> {
                at = (float) v.getAnimatedValue();
                invalidate();
            });
            move.start();
        }

        @Override
        protected void onDraw(Canvas c) {
            float dp = getResources().getDisplayMetrics().density;
            float w = getWidth(), h = getHeight(), x = w / 2, y = h / 2;
            paint.setStrokeWidth(2 * dp);
            paint.setStyle(Paint.Style.STROKE);
            paint.setColor(on ? accent : edge);
            if (kind == RADIO) {
                c.drawCircle(x, y, 9 * dp, paint);
                paint.setStyle(Paint.Style.FILL);
                c.drawCircle(x, y, 5 * dp * Math.max(0, at), paint);
            } else if (kind == SWITCH) {
                RectF track = new RectF(dp, dp, w - dp, h - dp);
                if (on) paint.setStyle(Paint.Style.FILL);
                c.drawRoundRect(track, h / 2, h / 2, paint);
                paint.setStyle(Paint.Style.FILL);
                paint.setColor(on ? 0xFF2A2F55 : edge);
                c.drawCircle(y + (w - 2 * y) * at, y, (8 + 4 * at) * dp, paint);
            } else {
                Path p = new Path();
                p.moveTo(x + 8 * dp, y);
                p.lineTo(x - 8 * dp, y);
                p.moveTo(x - dp, y - 7 * dp);
                p.lineTo(x - 8 * dp, y);
                p.lineTo(x - dp, y + 7 * dp);
                c.drawPath(p, paint);
            }
        }
    }
}
