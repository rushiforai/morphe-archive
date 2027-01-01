package app.template.extension;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.TextView;

/** The "KH Patches" section inside the app's settings. Shows only the applied patches. */
public final class MorphePanel extends LinearLayout {
    private final float dp = getResources().getDisplayMetrics().density;

    public MorphePanel(Context c, AttributeSet attrs) {
        super(c, attrs);
        setOrientation(VERTICAL);
        setGravity(Gravity.CENTER_HORIZONTAL);
        setPadding(px(16), px(16), px(16), px(24));

        TextView heading = text("KH Patches", 20);
        heading.getPaint().setFakeBoldText(true);
        addView(heading, -1, -2);

        if (Morphe.res(c, "MorpheAmoled", "style") != 0 || AmazeSkin.present(c)) addAmoled(c);
        if (Morphe.res(c, "morphe_accent", "string") != 0) addAccent(c);
    }

    private int px(int value) {
        return (int) (value * dp);
    }

    private int themeColor(int attr, int fallback) {
        TypedValue v = new TypedValue();
        if (attr == 0 || !getContext().getTheme().resolveAttribute(attr, v, true)) return fallback;
        return v.resourceId != 0 ? getContext().getColor(v.resourceId) : v.data;
    }

    private TextView text(String value, int sp) {
        TextView t = new TextView(getContext());
        t.setText(value);
        t.setTextSize(sp);
        t.setTextColor(themeColor(android.R.attr.textColorPrimary, Color.GRAY));
        return t;
    }

    private int accentColor() {
        Context c = getContext();
        if (AmazeSkin.present(c)) return AmazeSkin.accent(c);
        String[] names = Morphe.names(c, "morphe_accent");
        int id = names.length == 0 ? 0 : Morphe.res(c, names[0], "color");
        if (id != 0) return c.getColor(id);
        String attr = Morphe.res(c, "morphe_amoled_colors", "string") != 0 ? "colorAccent" : "colorPrimary";
        return themeColor(Morphe.res(c, attr, "attr"), 0xffef5350);
    }

    private void recreate() {
        Context c = getContext();
        while (!(c instanceof Activity) && c instanceof ContextWrapper) {
            c = ((ContextWrapper) c).getBaseContext();
        }
        if (c instanceof Activity) ((Activity) c).recreate();
    }

    private void addAmoled(Context c) {
        LinearLayout row = new LinearLayout(c);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.addView(text("AMOLED Black Theme", 16), new LayoutParams(0, -2, 1));
        CheckBox check = new CheckBox(c);
        check.setContentDescription("AMOLED Black Theme");
        check.setButtonTintList(ColorStateList.valueOf(accentColor()));
        check.setChecked(Morphe.prefs(c).getBoolean("amoled", true));
        check.setOnCheckedChangeListener((v, on) -> {
            Morphe.prefs(c).edit().putBoolean("amoled", on).commit();
            if (AmazeSkin.present(c)) AmazeSkin.restart(c);
            else recreate();
        });
        row.addView(check, -2, -2);
        row.setOnClickListener(v -> check.toggle());
        addView(row, -1, px(56));
    }

    private void addAccent(Context c) {
        boolean supported = Build.VERSION.SDK_INT >= 30;
        LinearLayout row = new LinearLayout(c);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.addView(text(supported ? "Accent color" : "Accent color needs Android 11+", 16),
                new LayoutParams(0, -2, 1));
        addView(row, -1, px(56));
        if (!supported) return;

        int current = Morphe.prefs(c).getInt("accent", accentColor());
        View dot = new View(c);
        GradientDrawable circle = new GradientDrawable();
        circle.setShape(GradientDrawable.OVAL);
        circle.setColor(current);
        circle.setStroke(px(1), 0xff777777);
        dot.setBackground(circle);
        row.addView(dot, px(32), px(32));
        row.setOnClickListener(v -> ColorPicker.show(getContext(), current, color -> {
            Morphe.prefs(c).edit().putInt("accent", color).apply();
            recreate();
        }));

        Button reset = new Button(c);
        reset.setText("Original color");
        reset.setAllCaps(false);
        reset.setTextColor(themeColor(android.R.attr.textColorPrimary, Color.GRAY));
        GradientDrawable outline = new GradientDrawable();
        outline.setCornerRadius(px(8));
        outline.setStroke(px(1), 0xff777777);
        reset.setBackground(outline);
        reset.setStateListAnimator(null);
        reset.setPadding(px(16), 0, px(16), 0);
        reset.setOnClickListener(v -> {
            Morphe.prefs(c).edit().remove("accent").apply();
            recreate();
        });
        addView(reset, -2, px(40));
    }
}
