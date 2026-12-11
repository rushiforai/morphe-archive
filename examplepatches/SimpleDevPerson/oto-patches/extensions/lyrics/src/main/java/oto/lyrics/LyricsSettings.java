package oto.lyrics;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.TypedArray;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.util.Log;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.CompoundButton;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

public final class LyricsSettings {
    private static final String TITLE = "Fonti dei testi";
    private static final String PAGE = "oto_lyrics_sources";
    private static final String SETTINGS_CLASS = "\u0585\u061a";
    private static final int PAGE_HEADER = 0x7f0d00aa;
    private static final int PAGE_TITLE = 0x7f0a0227;
    private static final int PAGE_TAGLINE = 0x7f0a0226;
    private static final int SETTINGS_HEADING = 0x7f0d00ab;
    private static final int SETTINGS_ACTION = 0x7f0d00b3;
    private static final int SETTINGS_TOGGLE = 0x7f0d00b2;
    private static final int SETTINGS_MARGIN = 0x7f070047;
    private static final int CARD_SURFACE = 0x7f04017a;
    private static final int ICON_COLOR = 0x7f040160;
    private static final int ON_SURFACE = 0x7f04015e;
    private static final int ROW_TITLE = 0x7f0a03c5;
    private static final int ROW_SUMMARY = 0x7f0a03c2;
    private static final int ROW_BADGE = 0x7f0a03ad;
    private static final int ROW_TOGGLE = 0x7f0a03c3;
    private static final int ROW_VALUE = 0x7f0a03c7;
    private static final int ROW_VALUE_GROUP = 0x7f0a03c8;
    private static final int REORDER_ICON = 0x7f08023d;
    private static final String ORDER = "enabled_order";

    private LyricsSettings() {}

    static List<LyricsOrder.Source> sources(Context context) {
        return LyricsOrder.read(preferences(context).getString(ORDER, LyricsOrder.DEFAULT));
    }

    public static void attach(LinearLayout page, Object fragment) {
        if (!SETTINGS_CLASS.equals(fragment.getClass().getName())) return;
        LinearLayout group = section(page, "Testi");
        View row = action(group, TITLE, "Scegli e riordina le fonti della ricerca online");
        row.setOnClickListener(view -> openPage(view.getContext(), fragment));
    }

    private static void openPage(Context context, Object fragment) {
        try {
            Class<?> type = fragment.getClass();
            ClassLoader loader = type.getClassLoader();
            Object parent = type.getMethod("requireParentFragment").invoke(fragment);
            Bundle parentArgs = (Bundle) parent.getClass().getMethod("requireArguments").invoke(parent);
            Object feature = parentArgs.getSerializable("subSetting");
            Class<?> directionType = Class.forName("і⃪", false, loader);
            Object direction = directionType.getConstructor(feature.getClass()).newInstance(feature);
            directionType.getMethod("a\u0304", String.class).invoke(direction, PAGE);
            Object activity = type.getMethod("requireActivity").invoke(fragment);
            Object navigator = activity.getClass().getMethod("a\u0328").invoke(activity);
            Object controller = navigator.getClass().getField("a\u0302").get(navigator);
            Method animations = Class.forName("iͣ", false, loader).getMethod("a\u0319");
            Class<?> directionInterface = Class.forName("jⷾ", false, loader);
            controller.getClass().getMethod("a\u030c", directionInterface, animations.getReturnType())
                    .invoke(controller, direction, animations.invoke(null));
        } catch (ReflectiveOperationException | RuntimeException error) {
            Log.w("OtoLyrics", "Unable to open lyrics settings", error);
            Toast.makeText(context, "Impossibile aprire le fonti dei testi", Toast.LENGTH_SHORT).show();
        }
    }

    public static boolean showPage(LinearLayout page, Object fragment) {
        if (!SETTINGS_CLASS.equals(fragment.getClass().getName())) return false;
        Bundle arguments;
        try {
            arguments = (Bundle) fragment.getClass().getMethod("getArguments").invoke(fragment);
        } catch (ReflectiveOperationException error) {
            Log.w("OtoLyrics", "Unable to read lyrics settings arguments", error);
            return false;
        }
        if (arguments == null || !PAGE.equals(arguments.getString("highlightKey"))) return false;

        Context context = page.getContext();
        View header = LayoutInflater.from(context).inflate(PAGE_HEADER, page, false);
        TextView title = header.findViewById(PAGE_TITLE);
        title.setText(TITLE);
        title.setAccessibilityHeading(true);
        TextView tagline = header.findViewById(PAGE_TAGLINE);
        tagline.setText("Oto prova le fonti attive nell’ordine indicato.");
        tagline.setVisibility(View.VISIBLE);
        page.addView(header);

        LinearLayout controls = new LinearLayout(context);
        controls.setOrientation(LinearLayout.VERTICAL);
        controls.setSaveFromParentEnabled(false);
        page.addView(controls, new LinearLayout.LayoutParams(-1, -2));
        render(controls, sources(context));
        return true;
    }

    private static void render(LinearLayout controls, List<LyricsOrder.Source> selected) {
        controls.removeAllViews();
        if (!selected.isEmpty()) {
            LinearLayout active = section(controls, "Fonti attive");
            for (LyricsOrder.Source source : new ArrayList<>(selected)) addRow(controls, active, selected, source);
        }
        if (selected.size() < LyricsOrder.Source.values().length) {
            LinearLayout inactive = section(controls, "Fonti disattivate");
            for (LyricsOrder.Source source : LyricsOrder.Source.values()) {
                if (!selected.contains(source)) addRow(controls, inactive, selected, source);
            }
        }

        LinearLayout priority = section(controls, "Priorità");
        View reset = action(priority, "Ripristina ordine predefinito", "Ripristina anche le fonti attive iniziali");
        reset.findViewById(ROW_VALUE_GROUP).setVisibility(View.GONE);
        reset.setOnClickListener(view -> {
            selected.clear();
            selected.addAll(LyricsOrder.read(LyricsOrder.DEFAULT));
            save(controls, selected);
        });
        reset.setEnabled(!LyricsOrder.DEFAULT.equals(LyricsOrder.write(selected)));
        reset.setAlpha(reset.isEnabled() ? 1f : .55f);
    }

    private static void addRow(LinearLayout controls, LinearLayout group, List<LyricsOrder.Source> selected,
                               LyricsOrder.Source source) {
        int position = selected.indexOf(source);
        LinearLayout row = (LinearLayout) preference(group, SETTINGS_TOGGLE);
        ((TextView) row.findViewById(ROW_TITLE)).setText(source.label);
        TextView badge = row.findViewById(ROW_BADGE);
        if (source.wordTiming) {
            badge.setText("Parola per parola");
            badge.setVisibility(View.VISIBLE);
        }
        if (source == LyricsOrder.Source.BETTER) {
            TextView summary = row.findViewById(ROW_SUMMARY);
            summary.setText("Catalogo in cache");
            summary.setVisibility(View.VISIBLE);
        }
        CompoundButton toggle = row.findViewById(ROW_TOGGLE);
        toggle.setChecked(position >= 0);
        row.setFocusable(true);
        row.setOnClickListener(view -> {
            if (selected.contains(source)) selected.remove(source);
            else selected.add(source);
            save(controls, selected);
        });
        if (position >= 0 && selected.size() > 1) addReorder(controls, group, row, selected, position, source);
    }

    private static void addReorder(LinearLayout controls, LinearLayout group, LinearLayout row, List<LyricsOrder.Source> selected,
                                   int position, LyricsOrder.Source source) {
        Context context = row.getContext();
        ImageButton button = new ImageButton(context, null, android.R.attr.borderlessButtonStyle);
        button.setImageResource(REORDER_ICON);
        button.setColorFilter(themeColor(context, ICON_COLOR));
        button.setContentDescription("Trascina per riordinare " + source.label);
        button.setPadding(dp(context, 12), dp(context, 12), dp(context, 12), dp(context, 12));
        TypedValue ripple = new TypedValue();
        if (context.getTheme().resolveAttribute(android.R.attr.selectableItemBackgroundBorderless, ripple, true)) {
            button.setBackgroundResource(ripple.resourceId);
        }
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(dp(context, 48), dp(context, 48));
        row.addView(button, params);
        LyricsReorder.attach(button, group, row, position, selected.size(), destination -> {
            selected.add(destination, selected.remove(position));
            save(controls, selected);
        });
    }

    private static View action(LinearLayout group, String title, String subtitle) {
        View row = preference(group, SETTINGS_ACTION);
        ((TextView) row.findViewById(ROW_TITLE)).setText(title);
        TextView summary = row.findViewById(ROW_SUMMARY);
        summary.setText(subtitle);
        summary.setVisibility(View.VISIBLE);
        row.findViewById(ROW_VALUE).setVisibility(View.GONE);
        row.setFocusable(true);
        return row;
    }

    private static LinearLayout section(LinearLayout parent, String label) {
        Context context = parent.getContext();
        TextView heading = (TextView) LayoutInflater.from(context).inflate(SETTINGS_HEADING, parent, false);
        heading.setText(label);
        heading.setAccessibilityHeading(true);
        parent.addView(heading);
        LinearLayout group = new LinearLayout(context);
        group.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable surface = new GradientDrawable();
        surface.setCornerRadius(dp(context, 24));
        surface.setColor(themeColor(context, CARD_SURFACE));
        group.setBackground(surface);
        group.setClipToOutline(true);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
        int margin = context.getResources().getDimensionPixelSize(SETTINGS_MARGIN);
        params.setMarginStart(margin);
        params.setMarginEnd(margin);
        parent.addView(group, params);
        return group;
    }

    private static View preference(LinearLayout group, int layout) {
        Context context = group.getContext();
        if (group.getChildCount() != 0) {
            View divider = new View(context);
            divider.setBackgroundColor(themeColor(context, ON_SURFACE));
            divider.setAlpha(.12f);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, 1);
            params.setMarginStart(dp(context, 16));
            params.setMarginEnd(dp(context, 16));
            group.addView(divider, params);
        }
        View row = LayoutInflater.from(context).inflate(layout, group, false);
        group.addView(row);
        return row;
    }

    private static int themeColor(Context context, int attribute) {
        TypedArray colors = context.obtainStyledAttributes(new int[]{attribute});
        try {
            return colors.getColor(0, Color.TRANSPARENT);
        } finally {
            colors.recycle();
        }
    }

    private static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }

    private static void save(LinearLayout controls, List<LyricsOrder.Source> selected) {
        preferences(controls.getContext()).edit().putString(ORDER, LyricsOrder.write(selected)).apply();
        render(controls, selected);
    }

    private static SharedPreferences preferences(Context context) {
        return context.getSharedPreferences("oto_lyrics_providers", Context.MODE_PRIVATE);
    }
}
