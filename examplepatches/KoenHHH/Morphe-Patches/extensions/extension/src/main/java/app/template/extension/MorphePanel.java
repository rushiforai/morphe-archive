package app.template.extension;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.ClipDrawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.os.Build;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.Gravity;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;

/** The "Morphe" section inside the app's settings. Shows only the applied patches. */
public final class MorphePanel extends LinearLayout {
    private final float dp = getResources().getDisplayMetrics().density;

    public MorphePanel(Context c, AttributeSet attrs) {
        super(c, attrs);
        setOrientation(VERTICAL);
        setGravity(Gravity.CENTER_HORIZONTAL);
        setPadding(px(16), px(16), px(16), px(24));

        TextView heading = text("Morphe", 20);
        heading.getPaint().setFakeBoldText(true);
        addView(heading, -1, -2);

        if (Morphe.res(c, "MorpheAmoled", "style") != 0) addAmoled(c);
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
        return themeColor(Morphe.res(getContext(), "colorPrimary", "attr"), 0xffef5350);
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
            Morphe.prefs(c).edit().putBoolean("amoled", on).apply();
            recreate();
        });
        row.addView(check, -2, -2);
        row.setOnClickListener(v -> check.toggle());
        addView(row, -1, px(56));
    }

    private void addAccent(Context c) {
        boolean supported = Build.VERSION.SDK_INT >= 30;
        TextView title = text(supported ? "Accent color" : "Accent color needs Android 11+", 16);
        title.setPadding(0, px(12), 0, px(14));
        addView(title, -2, -2);
        if (!supported) return;

        ColorWheel wheel = new ColorWheel(c, Morphe.prefs(c).getInt("accent", accentColor()));
        SeekBar bright = new SeekBar(c);
        bright.setMax(80);
        bright.setProgress(Math.round(wheel.hsv[2] * 100) - 20);
        bright.setProgressDrawable(track());
        GradientDrawable thumb = new GradientDrawable();
        thumb.setShape(GradientDrawable.OVAL);
        thumb.setColor(accentColor());
        thumb.setSize(px(16), px(16));
        bright.setThumb(thumb);
        bright.setSplitTrack(false);
        Runnable save = () -> {
            Morphe.prefs(c).edit().putInt("accent", wheel.color()).apply();
            recreate();
        };
        wheel.onPicked = save;
        bright.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar s, int p, boolean user) {
                if (!user) return;
                wheel.hsv[2] = (p + 20) / 100f;
                wheel.invalidate();
            }
            @Override public void onStartTrackingTouch(SeekBar s) {}
            @Override public void onStopTrackingTouch(SeekBar s) { save.run(); }
        });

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

        addView(wheel, px(220), px(220));
        LayoutParams slider = new LayoutParams(px(236), px(32));
        slider.topMargin = px(14);
        addView(bright, slider);
        LayoutParams button = new LayoutParams(-2, px(40));
        button.topMargin = px(14);
        addView(reset, button);
    }

    private LayerDrawable track() {
        GradientDrawable back = new GradientDrawable(), fill = new GradientDrawable();
        back.setColor(0xffeeeeee);
        fill.setColor(accentColor());
        back.setCornerRadius(px(4));
        fill.setCornerRadius(px(4));
        LayerDrawable layers = new LayerDrawable(new android.graphics.drawable.Drawable[]{
                back, new ClipDrawable(fill, Gravity.START, ClipDrawable.HORIZONTAL)});
        layers.setId(0, android.R.id.background);
        layers.setId(1, android.R.id.progress);
        for (int i = 0; i < 2; i++) {
            layers.setLayerHeight(i, px(8));
            layers.setLayerGravity(i, Gravity.CENTER_VERTICAL | Gravity.FILL_HORIZONTAL);
        }
        return layers;
    }
}
