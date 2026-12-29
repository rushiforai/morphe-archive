package app.voidhack.extension.applemusic.tablet;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.os.Bundle;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;

import java.text.NumberFormat;
import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

/** The patch binds this view to Apple Music's CustomTextView before XML inflation. */
public final class TabletLyricTextView extends TextView {
    private static final String PREFS = "voidhack_tablet_lyrics";
    private static final String SIZE = "size_percent";
    private static final int MIN = 75;
    private static final int MAX = 150;
    private static final int STEP = 5;
    private static final Set<TabletLyricTextView> views = Collections.newSetFromMap(new WeakHashMap<>());
    private static final Set<Host> hosts = Collections.newSetFromMap(new WeakHashMap<>());
    private final float baseSizePx;

    public interface Host {
        View getView();
        void voidhackRebuildLyrics();
    }

    public static void registerHost(Host host) {
        hosts.add(host);
    }

    public TabletLyricTextView(Context context, AttributeSet attrs) {
        super(context, attrs);
        baseSizePx = getTextSize();
        views.add(this);
        resize(percent(context));
    }

    private void resize(int percent) {
        float size = baseSizePx * percent / 100f;
        if (getTextSize() != size) setTextSize(TypedValue.COMPLEX_UNIT_PX, size);
    }

    private static SharedPreferences preferences(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    static int percent(Context context) {
        return Math.max(MIN, Math.min(MAX, preferences(context).getInt(SIZE, 100)));
    }

    public static View withSizeSlider(View options, Bundle args) {
        Context context = options.getContext();
        if (args == null || !"key_player_lyrics_larger_text_option_int".equals(args.getString("preference_key"))) return options;

        FrameLayout root = new FrameLayout(context);
        LinearLayout page = new LinearLayout(context);
        page.setOrientation(LinearLayout.VERTICAL);
        root.addView(page, -1, -2);
        page.addView(options, new LinearLayout.LayoutParams(-1, -2, 1f));

        LinearLayout panel = new LinearLayout(context);
        panel.setOrientation(LinearLayout.VERTICAL);
        float density = context.getResources().getDisplayMetrics().density;
        int margin = Math.round(16 * density);
        int inset = Math.round(50 * density);
        panel.setPadding(inset, margin, inset, margin);
        page.addView(panel, -1, -2);
        addSizeSlider(panel, color(context, "system_blue"));
        return root;
    }

    public static void addSizeSlider(LinearLayout panel, int accentColor) {
        Context context = panel.getContext();
        LinearLayout heading = new LinearLayout(context);
        heading.setGravity(Gravity.CENTER_VERTICAL);
        panel.addView(heading, -1, -2);
        TextView label = new TextView(context);
        int title = context.getResources().getIdentifier("voidhack_tablet_lyric_size", "string", context.getPackageName());
        label.setText(title);
        label.setTextSize(16);
        label.setTextColor(color(context, "label_color"));
        heading.addView(label, new LinearLayout.LayoutParams(0, -2, 1f));
        TextView value = new TextView(context);
        value.setTextColor(color(context, "secondary_label_color"));
        heading.addView(value, -2, -2);

        SeekBar slider = new SeekBar(context);
        slider.setId(View.generateViewId());
        label.setLabelFor(slider.getId());
        slider.setMax((MAX - MIN) / STEP);
        slider.setKeyProgressIncrement(1);
        ColorStateList accent = ColorStateList.valueOf(accentColor);
        slider.setProgressTintList(accent);
        slider.setThumbTintList(accent);
        int current = percent(context);
        slider.setProgress((current - MIN) / STEP);
        NumberFormat format = NumberFormat.getPercentInstance(context.getResources().getConfiguration().getLocales().get(0));
        value.setText(format.format(current / 100.0));
        slider.setStateDescription(value.getText());
        panel.addView(slider, -1, Math.round(48 * context.getResources().getDisplayMetrics().density));
        slider.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar bar, int progress, boolean fromUser) {
                int selected = MIN + progress * STEP;
                value.setText(format.format(selected / 100.0));
                bar.setStateDescription(value.getText());
                if (fromUser) {
                    preferences(context).edit().putInt(SIZE, selected).apply();
                    for (TabletLyricTextView view : views) view.resize(selected);
                    // Native word masks and animation geometry are computed when a row is bound.
                    for (Host host : hosts) {
                        View root = host.getView();
                        if (root != null && root.getResources().getConfiguration().orientation
                                == Configuration.ORIENTATION_LANDSCAPE) {
                            host.voidhackRebuildLyrics();
                        }
                    }
                }
            }

            @Override public void onStartTrackingTouch(SeekBar bar) {}
            @Override public void onStopTrackingTouch(SeekBar bar) {}
        });
    }

    private static int color(Context context, String name) {
        return context.getColor(context.getResources().getIdentifier(name, "color", context.getPackageName()));
    }
}
