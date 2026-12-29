package community.prism.extension;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;

/** Only framework UI and private app preferences. No activity is retained statically. */
public final class Prism {
    private static final int[] TABS = {0x7f0802a1, 0x7f0802a7, 0x7f08029e};
    private static final String[] TAB_NAMES = {"Photo", "Video", "GIF"};
    private static final int[] COLORS = {0, 0xff352955, 0xff101523, 0xff008080, 0xff652e55};
    private static final String[] COLOR_NAMES = {"Animated", "Twilight", "Midnight", "Teal", "Plum"};
    private static final String TAG = "community.prism.settings";
    private static final int INK = 0xff241e40, MUTED = 0xff5e5870, ACCENT = 0xff5236ab;
    private static final int MATCH = -1, WRAP = -2;

    private Prism() {}

    // Morphe supplies the selected patches' defaults at build time.
    public static int menuEnabled() { return 0; }
    public static int defaultTab() { return 0x7f0802a1; }
    public static int defaultColor() { return 0; }
    public static int defaultRating() { return 0; }
    public static int defaultReminder() { return 0; }

    private static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences(TAG, Context.MODE_PRIVATE);
    }

    private static int read(Context c, String key, int fallback) {
        return menuEnabled() == 0 ? fallback : prefs(c).getInt(key, fallback);
    }

    private static int index(int[] choices, int value) {
        for (int i = 0; i < choices.length; i++) if (choices[i] == value) return i;
        return 0;
    }

    public static int tab(Context c) {
        return TABS[index(TABS, read(c, "tab", defaultTab()))];
    }

    public static boolean background(Activity a) {
        View image = a.findViewById(0x7f080062);
        if (image == null) return false;
        int color = COLORS[index(COLORS, read(a, "color", defaultColor()))];
        image.setBackgroundColor(color);
        return color != 0;
    }

    public static boolean schedule(Context c, Handler handler, Runnable action, long delay) {
        return read(c, "rating", defaultRating()) == 0 && handler.postDelayed(action, delay);
    }

    public static void reminder(View banner, int original) {
        banner.setVisibility(read(banner.getContext(), "reminder", defaultReminder()) == 1
            ? View.GONE : original);
    }

    private static int dp(Context c, int n) {
        return Math.round(n * c.getResources().getDisplayMetrics().density);
    }

    private static GradientDrawable surface(Context c, int color, int radius) {
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(color);
        shape.setCornerRadius(dp(c, radius));
        return shape;
    }

    private static void updateEntry(TextView entry) {
        Context c = entry.getContext();
        entry.setText(TAB_NAMES[index(TABS, tab(c))] + " on launch   •   " +
            COLOR_NAMES[index(COLORS, read(c, "color", defaultColor()))] + " background");
    }

    public static void install(Activity a) {
        View scroll = a.findViewById(0x7f080246);
        if (!(scroll instanceof ScrollView)) return;
        View content = ((ScrollView) scroll).getChildAt(0);
        if (!(content instanceof LinearLayout) || content.findViewWithTag(TAG) != null) return;
        LinearLayout parent = (LinearLayout) content;
        LinearLayout entry = column(a);
        entry.setTag(TAG);
        entry.setFocusable(true);
        entry.setBackground(surface(a, 0xff352955, 8));
        int pad = dp(a, 14);
        entry.setPadding(pad, pad, pad, pad);
        text(entry, "Prism settings   ›", 17, 0xffffffff, true);
        TextView detail = text(entry, "", 13, 0xffdfd6ff, false);
        updateEntry(detail);
        entry.setOnClickListener(v -> new Menu(a, detail).show());
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(MATCH, WRAP);
        lp.bottomMargin = dp(a, 10);
        parent.addView(entry, 0, lp);
    }

    private static LinearLayout column(Context c) {
        LinearLayout layout = new LinearLayout(c);
        layout.setOrientation(LinearLayout.VERTICAL);
        return layout;
    }

    private static TextView text(LinearLayout parent, String label, int size, int color, boolean bold) {
        TextView t = new TextView(parent.getContext());
        t.setText(label);
        t.setTextSize(size);
        t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT_BOLD);
        parent.addView(t, MATCH, WRAP);
        return t;
    }

    private static final class Menu {
        final Activity activity;
        final TextView summary;
        final Dialog dialog;
        final LinearLayout body;
        final Button[] tabs = new Button[TABS.length];
        final Button[] colors = new Button[COLORS.length];
        final Switch rating, reminder;
        int tabIndex, colorIndex;

        Menu(Activity a, TextView detail) {
            activity = a;
            summary = detail;
            dialog = new Dialog(a, android.R.style.Theme_Material_Light_Dialog_NoActionBar);
            dialog.setOwnerActivity(a);
            dialog.setCanceledOnTouchOutside(true);
            ScrollView scroll = new ScrollView(a);
            body = column(a);
            int pad = dp(a, 18);
            body.setPadding(pad, pad, pad, dp(a, 12));
            body.setBackgroundColor(0xfffaf8ff);
            scroll.addView(body, MATCH, WRAP);
            dialog.setContentView(scroll);
            text(body, "Prism settings", 23, INK, true);
            section("Startup tab");
            text(body, "Used on the next fresh launch.", 13, MUTED, false);
            LinearLayout row = row();
            for (int i = 0; i < tabs.length; i++) {
                final int choice = i;
                tabs[i] = button(row, TAB_NAMES[i], v -> { tabIndex = choice; refresh(); });
            }
            section("Home background");
            text(body, "Applies when you return home.", 13, MUTED, false);
            for (int i = 0; i < colors.length; i++) {
                if (i == 0 || i == 3) row = row();
                final int choice = i;
                colors[i] = button(row, COLOR_NAMES[i], v -> { colorIndex = choice; refresh(); });
            }
            section("After export");
            rating = toggle("Hide rating popup");
            reminder = toggle("Hide share reminder");
            tabIndex = index(TABS, tab(a));
            colorIndex = index(COLORS, read(a, "color", defaultColor()));
            rating.setChecked(read(a, "rating", defaultRating()) != 0);
            reminder.setChecked(read(a, "reminder", defaultReminder()) != 0);
            Button reset = button(row(), "Restore patch defaults", v -> {
                tabIndex = index(TABS, defaultTab());
                colorIndex = index(COLORS, defaultColor());
                rating.setChecked(defaultRating() != 0);
                reminder.setChecked(defaultReminder() != 0);
                refresh();
            });
            style(reset, 0xffeee9fc, ACCENT);
            LinearLayout actions = row();
            style(button(actions, "Cancel", v -> dialog.dismiss()), 0xffe8e4f0, INK);
            style(button(actions, "Save", v -> save()), ACCENT, 0xffffffff);
            refresh();
        }

        void section(String title) {
            text(body, title, 16, INK, true).setPadding(0, dp(activity, 14), 0, dp(activity, 2));
        }

        LinearLayout row() {
            LinearLayout row = new LinearLayout(activity);
            body.addView(row, MATCH, WRAP);
            return row;
        }

        Button button(LinearLayout row, String label, View.OnClickListener listener) {
            Button b = new Button(activity, null, android.R.attr.borderlessButtonStyle);
            b.setAllCaps(false);
            b.setText(label);
            b.setTextSize(13);
            b.setTypeface(Typeface.DEFAULT_BOLD);
            b.setPadding(0, dp(activity, 6), 0, dp(activity, 6));
            b.setMinWidth(0);
            b.setMinimumWidth(0);
            b.setMinHeight(dp(activity, 48));
            b.setOnClickListener(listener);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, WRAP, 1);
            int gap = dp(activity, 3);
            lp.setMargins(gap, gap, gap, gap);
            row.addView(b, lp);
            return b;
        }

        void style(Button button, int color, int foreground) {
            button.setBackgroundTintList(null);
            button.setBackground(surface(activity, color, 9));
            button.setTextColor(foreground);
        }

        Switch toggle(String title) {
            Switch s = new Switch(activity);
            s.setText(title);
            s.setTextSize(15);
            s.setTextColor(INK);
            s.setGravity(Gravity.CENTER_VERTICAL);
            s.setMinHeight(dp(activity, 48));
            s.setSwitchPadding(dp(activity, 10));
            s.setThumbTintList(new android.content.res.ColorStateList(
                new int[][] {{android.R.attr.state_checked}, {}}, new int[] {ACCENT, 0xff706b7d}));
            s.setTrackTintList(new android.content.res.ColorStateList(
                new int[][] {{android.R.attr.state_checked}, {}}, new int[] {0xffb7a3ff, 0xffd7d4de}));
            body.addView(s, MATCH, WRAP);
            return s;
        }

        void refresh() {
            for (int i = 0; i < tabs.length; i++) {
                boolean on = tabIndex == i;
                style(tabs[i], on ? ACCENT : 0xffebe6f7, on ? 0xffffffff : INK);
                tabs[i].setSelected(on);
            }
            for (int i = 0; i < colors.length; i++) {
                boolean on = colorIndex == i;
                Button b = colors[i];
                style(b, i == 0 ? 0xffe5dff8 : COLORS[i], i == 0 ? INK : 0xffffffff);
                b.setSelected(on);
                b.setText((on ? "✓ " : "") + COLOR_NAMES[i]);
            }
        }

        void save() {
            prefs(activity).edit().putInt("tab", TABS[tabIndex]).putInt("color", COLORS[colorIndex])
                .putInt("rating", rating.isChecked() ? 1 : 0)
                .putInt("reminder", reminder.isChecked() ? 1 : 0).apply();
            updateEntry(summary);
            dialog.dismiss();
        }

        void show() {
            dialog.show();
            Window window = dialog.getWindow();
            if (window != null) {
                int width = Math.min(dp(activity, 430),
                    activity.getResources().getDisplayMetrics().widthPixels - dp(activity, 24));
                window.setLayout(width, WRAP);
            }
        }
    }
}
