package oto.glow;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.TypedArray;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CompoundButton;
import android.widget.LinearLayout;
import android.widget.TextView;

public final class GlowSettings {
    private static final String NOW_PLAYING_SETTINGS = "\u0585\u061a";
    private static final String WAVE = "squiggly_progress";
    private static final String WAVE_DEFAULT_MIGRATED = "squiggly_default_migrated";
    private static final String ROUNDED_ICONS = "rounded_icons";
    private static final String ICONS_DEFAULT_MIGRATED = "icons_default_migrated";
    private static final int SETTINGS_HEADING = 0x7f0d00ab;
    private static final int SETTINGS_TOGGLE = 0x7f0d00b2;
    private static final int SETTINGS_MARGIN = 0x7f070047;
    private static final int CARD_SURFACE = 0x7f04017a;
    private static final int ROW_TITLE = 0x7f0a03c5;
    private static final int ROW_SUMMARY = 0x7f0a03c2;
    private static final int ROW_TOGGLE = 0x7f0a03c3;
    private static final int PREFERENCE_TAG = 0x7f0a065b;

    private GlowSettings() {}

    static void apply(Context context) {
        SharedPreferences prefs = preferences(context);
        migrateIconDefault(prefs);
        migrateWaveDefault(prefs);
        GlowPlayback.configure(prefs.getBoolean(WAVE, false), prefs.getBoolean(ROUNDED_ICONS, true));
    }

    public static void addSection(LinearLayout page, Object fragment) {
        if (!NOW_PLAYING_SETTINGS.equals(fragment.getClass().getName())) return;
        protectVolumePreference(page);
        Context context = page.getContext();
        LayoutInflater inflater = LayoutInflater.from(context);
        TextView heading = (TextView) inflater.inflate(SETTINGS_HEADING, page, false);
        heading.setText("Personalizzazione tema Glow");
        heading.setAccessibilityHeading(true);
        page.addView(heading);

        LinearLayout group = new LinearLayout(context);
        group.setOrientation(LinearLayout.VERTICAL);
        // Restore the switches from patch preferences instead of Oto's shared view IDs.
        group.setSaveFromParentEnabled(false);
        GradientDrawable surface = new GradientDrawable();
        surface.setCornerRadius(24 * context.getResources().getDisplayMetrics().density);
        TypedArray attributes = context.obtainStyledAttributes(new int[]{CARD_SURFACE});
        try {
            surface.setColor(attributes.getColor(0, Color.TRANSPARENT));
        } finally {
            attributes.recycle();
        }
        group.setBackground(surface);
        group.setClipToOutline(true);
        int margin = context.getResources().getDimensionPixelSize(SETTINGS_MARGIN);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
        params.setMarginStart(margin);
        params.setMarginEnd(margin);
        page.addView(group, params);

        addToggle(inflater, group, WAVE, "Barra di avanzamento ondulata", "Anima la parte già riprodotta mentre il brano suona");
        addToggle(inflater, group, ROUNDED_ICONS, "Icone arrotondate", "Usa icone arrotondate per i comandi e i preferiti del tema Glow");
    }

    private static void protectVolumePreference(View view) {
        if ("pref_show_volume_bar".equals(view.getTag(PREFERENCE_TAG))) {
            View toggle = view.findViewById(ROW_TOGGLE);
            // Oto loads the persisted preference through its settings observer.
            if (toggle instanceof CompoundButton) toggle.setSaveFromParentEnabled(false);
            return;
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) protectVolumePreference(group.getChildAt(i));
        }
    }

    private static void addToggle(LayoutInflater inflater, LinearLayout group, String key, String title, String summary) {
        View row = inflater.inflate(SETTINGS_TOGGLE, group, false);
        ((TextView) row.findViewById(ROW_TITLE)).setText(title);
        ((TextView) row.findViewById(ROW_SUMMARY)).setText(summary);
        CompoundButton toggle = row.findViewById(ROW_TOGGLE);
        Context context = group.getContext();
        SharedPreferences prefs = preferences(context);
        migrateIconDefault(prefs);
        migrateWaveDefault(prefs);
        toggle.setContentDescription(title);
        toggle.setChecked(prefs.getBoolean(key, ROUNDED_ICONS.equals(key)));
        toggle.setOnCheckedChangeListener((button, checked) -> {
            prefs.edit().putBoolean(key, checked).apply();
            apply(context);
        });
        row.setOnClickListener(view -> toggle.toggle());
        group.addView(row);
    }

    private static SharedPreferences preferences(Context context) {
        return context.getSharedPreferences("oto_now_playing_glow", Context.MODE_PRIVATE);
    }

    private static void migrateIconDefault(SharedPreferences prefs) {
        if (prefs.getBoolean(ICONS_DEFAULT_MIGRATED, false)) return;
        prefs.edit()
                .putBoolean(ROUNDED_ICONS, true)
                .putBoolean(ICONS_DEFAULT_MIGRATED, true)
                .apply();
    }

    private static void migrateWaveDefault(SharedPreferences prefs) {
        if (prefs.getBoolean(WAVE_DEFAULT_MIGRATED, false)) return;
        prefs.edit()
                .putBoolean(WAVE, true)
                .putBoolean(WAVE_DEFAULT_MIGRATED, true)
                .apply();
    }
}
