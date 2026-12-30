package app.template.extension;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.TextView;

/** Firefox's toolbar preview with every button selectable, and one list for the selected one. */
public final class ToolbarPreview extends LinearLayout {
    /** Names of Firefox's ToolbarAction values. */
    private static final String[] ACTIONS = {"Bookmark", "Translate", "Homepage", "Back",
            "Forward", "Share", "NewTab", "TabCounter", "None"};
    private static final String[] LABELS = {"Add bookmark", "Translate", "Homepage", "Back",
            "Forward", "Share", "New tab", "Tabs", "None"};
    private static final String[] ICONS = {"mozac_ic_bookmark_24", "mozac_ic_translate_24",
            "mozac_ic_home_24", "mozac_ic_back_24", "mozac_ic_forward_24",
            "mozac_ic_share_android_24", "mozac_ic_plus_24", "", ""};
    /** The values Firefox itself stores for the first button. */
    private static final String[][] FIREFOX = {{"Bookmark", "bookmark"},
            {"Translate", "translate"}, {"Homepage", "homepage"}, {"Back", "back"},
            {"Share", "share"}, {"NewTab", "new_tab"}, {"None", "none"}};

    /** Kept across redraws of the settings row. */
    private static int selected;

    public ToolbarPreview(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    @Override
    protected void onFinishInflate() {
        super.onFinishInflate();
        setOrientation(VERTICAL);
        // Firefox looks its own icon view up on every redraw, so it stays, unseen.
        if (getChildCount() > 0) getChildAt(0).setVisibility(View.GONE);
        render();
    }

    private boolean expanded() {
        return "expanded".equals(getTag());
    }

    private SharedPreferences slots() {
        return getContext().getSharedPreferences(ToolbarSlots.PREFS, Context.MODE_PRIVATE);
    }

    private SharedPreferences firefox() {
        return getContext().getSharedPreferences("fenix_preferences", Context.MODE_PRIVATE);
    }

    private String firstKey() {
        return expanded() ? "pref_key_toolbar_expanded_shortcut" : "pref_key_toolbar_simple_shortcut";
    }

    private String[] places() {
        return expanded() ? new String[] {"nav_0", "nav_1", "nav_2", "nav_3"}
                : new String[] {"bar_0", "bar_1"};
    }

    /** What the button does before the user changes it; "" for the first button. */
    private static String usual(String place) {
        switch (place) {
            case "nav_1": return "Share";
            case "nav_2": return "NewTab";
            case "nav_3":
            case "bar_1": return "TabCounter";
            default: return "";
        }
    }

    private String current(String place) {
        String own = slots().getString(place, "");
        if (!own.isEmpty()) return own;
        if (!usual(place).isEmpty()) return usual(place);
        String stored = firefox().getString(firstKey(), expanded() ? "bookmark" : "new_tab");
        for (String[] pair : FIREFOX) if (pair[1].equals(stored)) return pair[0];
        return "None";
    }

    private void choose(String place, String action) {
        SharedPreferences.Editor own = slots().edit();
        if (!usual(place).isEmpty()) {
            if (action.equals(usual(place))) own.remove(place);
            else own.putString(place, action);
        } else {
            String stored = null;
            for (String[] pair : FIREFOX) {
                // The expanded bar's own list has no share, new tab or none.
                if (pair[0].equals(action) && (!expanded() || !(action.equals("Share")
                        || action.equals("NewTab") || action.equals("None")))) stored = pair[1];
            }
            if (stored != null) {
                own.remove(place);
                firefox().edit().putString(firstKey(), stored).apply();
            } else {
                own.putString(place, action);
                // Firefox only draws the first button if its own choice isn't "none".
                if ("none".equals(firefox().getString(firstKey(), ""))) {
                    firefox().edit().putString(firstKey(), "back").apply();
                }
            }
        }
        own.apply();
        render();
    }

    private int px(float dp) {
        return (int) (dp * getResources().getDisplayMetrics().density);
    }

    /** A color from Firefox's theme, by name. */
    private int color(String name, int fallback) {
        int attr = getResources().getIdentifier(name, "attr", getContext().getPackageName());
        TypedValue value = new TypedValue();
        if (attr == 0 || !getContext().getTheme().resolveAttribute(attr, value, true)) return fallback;
        return value.resourceId != 0 ? getContext().getColor(value.resourceId) : value.data;
    }

    private int text() {
        TypedValue value = new TypedValue();
        getContext().getTheme().resolveAttribute(android.R.attr.textColorPrimary, value, true);
        return value.resourceId != 0 ? getContext().getColor(value.resourceId) : value.data;
    }

    private static GradientDrawable shape(int fill, float radius) {
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(fill);
        shape.setCornerRadius(radius);
        return shape;
    }

    private void render() {
        // Keep Firefox's icon view, which is the only image directly inside this one.
        while (getChildCount() > 0 && !(getChildAt(getChildCount() - 1) instanceof ImageView)) {
            removeViewAt(getChildCount() - 1);
        }
        String[] places = places();
        if (selected >= places.length) selected = 0;
        int accent = color("colorPrimary", 0xFF7B61FF);

        LinearLayout bar = new LinearLayout(getContext());
        bar.setGravity(Gravity.CENTER_VERTICAL);
        GradientDrawable outline = shape(0, px(8));
        outline.setStroke(px(2), 0x55888888);
        bar.setBackground(outline);
        bar.setPadding(px(8), px(8), px(8), px(8));
        for (int i = 0; i <= places.length; i++) {
            boolean menu = i == places.length;
            boolean active = !menu && i == selected;
            FrameLayout cell = new FrameLayout(getContext());
            FrameLayout button = new FrameLayout(getContext());
            if (active) {
                GradientDrawable mark = shape((accent & 0x00FFFFFF) | 0x22000000, px(6));
                mark.setStroke(px(1), accent);
                button.setBackground(mark);
            }
            int tint = active ? accent : (text() & 0x00FFFFFF) | 0x99000000;
            View icon = menu ? image("mozac_ic_ellipsis_vertical_24", tint)
                    : icon(current(places[i]), tint);
            button.addView(icon, new FrameLayout.LayoutParams(px(24), px(24), Gravity.CENTER));
            if (!menu) {
                int index = i;
                button.setContentDescription("Button " + (i + 1));
                button.setOnClickListener(v -> {
                    selected = index;
                    render();
                });
            }
            cell.addView(button, new FrameLayout.LayoutParams(px(44), px(44), Gravity.CENTER));
            bar.addView(cell, new LayoutParams(0, px(48), 1));
        }
        LayoutParams barSize = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        barSize.bottomMargin = px(16);
        addView(bar, barSize);

        String place = places[selected];
        java.util.List<Integer> options = new java.util.ArrayList<>();
        for (int i = 0; i < ACTIONS.length; i++) {
            if (!ACTIONS[i].equals("None") || place.equals("bar_0")) options.add(i);
        }
        String current = current(place);
        int fill = color("colorSurfaceContainerHigh", 0x22888888);
        for (int row = 0; row < options.size(); row++) {
            final int i = options.get(row);
            float top = px(row == 0 ? 24 : 4), bottom = px(row == options.size() - 1 ? 24 : 4);
            GradientDrawable card = shape(fill, 0);
            card.setCornerRadii(new float[] {top, top, top, top, bottom, bottom, bottom, bottom});

            LinearLayout line = new LinearLayout(getContext());
            line.setGravity(Gravity.CENTER_VERTICAL);
            line.setMinimumHeight(px(56));
            line.setPadding(px(16), 0, px(16), 0);
            line.setBackground(new RippleDrawable(ColorStateList.valueOf(0x33888888), card, null));
            RadioButton radio = new RadioButton(getContext());
            radio.setClickable(false);
            radio.setFocusable(false);
            radio.setChecked(ACTIONS[i].equals(current));
            radio.setButtonTintList(ColorStateList.valueOf(
                    ACTIONS[i].equals(current) ? accent : text()));
            line.addView(radio);
            TextView label = new TextView(getContext());
            label.setText(LABELS[i]);
            label.setTextSize(16);
            label.setTextColor(text());
            label.setPadding(px(20), 0, 0, 0);
            line.addView(label);
            line.setSelected(ACTIONS[i].equals(current));
            line.setOnClickListener(v -> choose(place, ACTIONS[i]));
            LayoutParams size = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
            size.bottomMargin = px(2);
            addView(line, size);
        }
    }

    private ImageView image(String name, int tint) {
        ImageView image = new ImageView(getContext());
        int id = name.isEmpty() ? 0 : getResources()
                .getIdentifier(name, "drawable", getContext().getPackageName());
        if (id != 0) image.setImageResource(id);
        image.setImageTintList(ColorStateList.valueOf(tint));
        return image;
    }

    private View icon(String action, int tint) {
        if (!action.equals("TabCounter") && !action.equals("None")) {
            for (int i = 0; i < ACTIONS.length; i++) {
                if (ACTIONS[i].equals(action)) return image(ICONS[i], tint);
            }
        }
        TextView box = new TextView(getContext());
        box.setText(action.equals("None") ? "–" : "1");
        box.setTextColor(tint);
        box.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12);
        box.setGravity(Gravity.CENTER);
        if (!action.equals("None")) {
            GradientDrawable square = shape(0, px(3));
            square.setStroke(px(2), tint);
            box.setBackground(square);
        }
        return box;
    }
}
