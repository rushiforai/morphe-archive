package app.morphe.extension.mfp.settings.preference;

import android.app.AlertDialog;
import android.content.Context;
import android.preference.Preference;
import android.preference.PreferenceCategory;
import android.preference.PreferenceScreen;
import android.preference.SwitchPreference;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

import app.morphe.extension.mfp.patches.TodayLayoutPatch;
import app.morphe.extension.mfp.settings.MorpheSettingsActivity;

/**
 * "Customize Today tab" sub screen: a switch per section and a reorder dialog.
 */
@SuppressWarnings("deprecation")
final class TodayLayoutPreferences {

    /**
     * Entry in the main settings screen that opens the Today layout screen.
     */
    static Preference createLink(Context context) {
        Preference link = new Preference(context);
        link.setTitle("Customize Today tab");
        link.setSummary("Show, hide and reorder Today sections");
        link.setOnPreferenceClickListener(pref -> {
            MorpheSettingsActivity.openScreen(context, MorpheSettingsActivity.SCREEN_TODAY_LAYOUT);
            return true;
        });
        return link;
    }

    static void addTo(Context context, PreferenceScreen screen) {
        PreferenceCategory order = new PreferenceCategory(context);
        order.setTitle("Order");
        screen.addPreference(order);

        Preference reorder = new Preference(context);
        reorder.setTitle("Reorder sections");
        reorder.setSummary(orderSummary());
        reorder.setOnPreferenceClickListener(pref -> {
            showReorderDialog(context, () -> pref.setSummary(orderSummary()));
            return true;
        });
        order.addPreference(reorder);

        Preference reset = new Preference(context);
        reset.setTitle("Reset to default");
        reset.setSummary("Show all sections in the app's default order");
        order.addPreference(reset);

        PreferenceCategory visible = new PreferenceCategory(context);
        visible.setTitle("Show sections");
        screen.addPreference(visible);

        List<SwitchPreference> switches = new ArrayList<>();
        Set<String> hidden = TodayLayoutPatch.getHiddenSections();
        for (Map.Entry<String, String> entry : TodayLayoutPatch.SECTIONS.entrySet()) {
            String id = entry.getKey();
            SwitchPreference pref = new SwitchPreference(context);
            pref.setPersistent(false);
            pref.setTitle(entry.getValue());
            pref.setChecked(!hidden.contains(id));
            pref.setOnPreferenceChangeListener((p, value) -> {
                TodayLayoutPatch.setSectionHidden(id, !(Boolean) value);
                return true;
            });
            visible.addPreference(pref);
            switches.add(pref);
        }

        reset.setOnPreferenceClickListener(pref -> {
            TodayLayoutPatch.resetLayout();
            for (SwitchPreference s : switches) s.setChecked(true);
            reorder.setSummary(orderSummary());
            return true;
        });
    }

    private static String orderSummary() {
        List<String> names = new ArrayList<>();
        for (String id : TodayLayoutPatch.getSectionOrder()) {
            names.add(TodayLayoutPatch.SECTIONS.get(id));
        }
        return String.join(", ", names);
    }

    private static void showReorderDialog(Context context, Runnable onSaved) {
        List<String> order = new ArrayList<>(TodayLayoutPatch.getSectionOrder());

        LinearLayout list = new LinearLayout(context);
        list.setOrientation(LinearLayout.VERTICAL);
        int padding = dp(context, 16);
        list.setPadding(padding, dp(context, 8), padding, 0);

        Runnable[] render = new Runnable[1];
        render[0] = () -> {
            list.removeAllViews();
            for (int i = 0; i < order.size(); i++) {
                final int index = i;
                LinearLayout row = new LinearLayout(context);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setGravity(Gravity.CENTER_VERTICAL);

                TextView name = new TextView(context);
                name.setText(TodayLayoutPatch.SECTIONS.get(order.get(i)));
                name.setTextSize(16);
                row.addView(name, new LinearLayout.LayoutParams(0, -2, 1f));

                Button up = new Button(context);
                up.setText("▲");
                up.setEnabled(i > 0);
                up.setOnClickListener(v -> {
                    order.add(index - 1, order.remove(index));
                    render[0].run();
                });
                row.addView(up, new LinearLayout.LayoutParams(dp(context, 56), -2));

                Button down = new Button(context);
                down.setText("▼");
                down.setEnabled(i < order.size() - 1);
                down.setOnClickListener(v -> {
                    order.add(index + 1, order.remove(index));
                    render[0].run();
                });
                row.addView(down, new LinearLayout.LayoutParams(dp(context, 56), -2));

                list.addView(row);
            }
        };
        render[0].run();

        ScrollView scroll = new ScrollView(context);
        scroll.addView(list);

        new AlertDialog.Builder(context)
                .setTitle("Reorder Today sections")
                .setView(scroll)
                .setPositiveButton(android.R.string.ok, (d, w) -> {
                    TodayLayoutPatch.setSectionOrder(order);
                    onSaved.run();
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }
}
