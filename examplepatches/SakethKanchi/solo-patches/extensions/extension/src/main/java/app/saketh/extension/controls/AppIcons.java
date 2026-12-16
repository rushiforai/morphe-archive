package app.saketh.extension.controls;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.drawable.Drawable;
import android.view.Gravity;
import android.view.View;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Launcher icons added by the Custom app icon patch. Each icon is a launcher activity-alias with
 * title and order metadata; exactly one is enabled.
 */
final class AppIcons {
    private static final String TITLE = "saketh.app_icon.title", ORDER = "saketh.app_icon.order";

    static final class Icon {
        final ComponentName component;
        final String title;
        final Drawable image;
        final boolean active;
        final int order;

        Icon(ComponentName component, String title, Drawable image, boolean active, int order) {
            this.component = component;
            this.title = title;
            this.image = image;
            this.active = active;
            this.order = order;
        }
    }

    private AppIcons() {}

    static List<Icon> list(Context context) {
        PackageManager manager = context.getPackageManager();
        Intent launcher = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER).setPackage(context.getPackageName());
        List<Icon> icons = new ArrayList<>();
        for (ResolveInfo resolved : manager.queryIntentActivities(launcher,
                PackageManager.MATCH_DISABLED_COMPONENTS | PackageManager.GET_META_DATA)) {
            ActivityInfo info = resolved.activityInfo;
            String title = info.metaData == null ? null : info.metaData.getString(TITLE);
            if (title == null) continue;
            ComponentName component = new ComponentName(info.packageName, info.name);
            int state = manager.getComponentEnabledSetting(component);
            boolean active = state == PackageManager.COMPONENT_ENABLED_STATE_ENABLED
                    || (state == PackageManager.COMPONENT_ENABLED_STATE_DEFAULT && info.enabled);
            // PackageManager.loadIcon applies the phone's icon theme (Samsung Theme Park, for example), which
            // can draw every entry the same. The app's own resource shows the real artwork.
            icons.add(new Icon(component, title, context.getDrawable(info.getIconResource()), active, info.metaData.getInt(ORDER)));
        }
        icons.sort(Comparator.comparingInt(icon -> icon.order));
        return icons;
    }

    static Icon active(List<Icon> icons) {
        for (Icon icon : icons) if (icon.active) return icon;
        return null;
    }

    /** Enables the chosen launcher entry before disabling the others, so the app never leaves the launcher. */
    static void select(Context context, Icon chosen, List<Icon> icons) {
        PackageManager manager = context.getPackageManager();
        manager.setComponentEnabledSetting(chosen.component, PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
                PackageManager.DONT_KILL_APP);
        for (Icon icon : icons) {
            if (icon != chosen) {
                manager.setComponentEnabledSetting(icon.component, PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                        PackageManager.DONT_KILL_APP);
            }
        }
    }

    /** A grid of every icon. Tapping one switches the launcher icon and calls {@code changed}. */
    static void choose(Activity activity, ControlsUi ui, Runnable changed) {
        List<Icon> icons = list(activity);
        GridLayout grid = new GridLayout(activity);
        grid.setColumnCount(4);
        grid.setPadding(ui.dp(12), ui.dp(8), ui.dp(12), ui.dp(8));
        AlertDialog dialog = new AlertDialog.Builder(activity).setTitle("App icon")
                .setNegativeButton(android.R.string.cancel, null).create();
        for (Icon icon : icons) {
            LinearLayout cell = ui.column();
            cell.setGravity(Gravity.CENTER_HORIZONTAL);
            cell.setPadding(ui.dp(4), ui.dp(8), ui.dp(4), ui.dp(8));
            if (icon.active) cell.setBackground(ui.shape(ui.accentSurface, ui.accent, 14));
            ImageView image = new ImageView(activity);
            image.setImageDrawable(icon.image);
            image.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            cell.addView(image, new LinearLayout.LayoutParams(ui.dp(56), ui.dp(56)));
            TextView label = ui.text(icon.title, 12, icon.active ? ui.accent : ui.text, icon.active);
            label.setGravity(Gravity.CENTER);
            label.setMaxLines(2);
            label.setPadding(0, ui.dp(6), 0, 0);
            cell.addView(label, new LinearLayout.LayoutParams(-1, -2));
            cell.setContentDescription(icon.title + (icon.active ? ", selected" : ""));
            cell.setOnClickListener(view -> {
                dialog.dismiss();
                if (icon.active) return;
                select(activity, icon, icons);
                Toast.makeText(activity, "App icon changed. Your home screen may take a moment to update.",
                        Toast.LENGTH_LONG).show();
                changed.run();
            });
            GridLayout.LayoutParams params = new GridLayout.LayoutParams(GridLayout.spec(GridLayout.UNDEFINED),
                    GridLayout.spec(GridLayout.UNDEFINED, 1f));
            params.width = 0;
            params.setMargins(ui.dp(2), ui.dp(2), ui.dp(2), ui.dp(2));
            grid.addView(cell, params);
        }
        ScrollView scroll = new ScrollView(activity);
        scroll.addView(grid);
        dialog.setView(scroll);
        dialog.show();
    }
}
