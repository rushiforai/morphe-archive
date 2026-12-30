package app.template.extension.hevalcontrols.ui;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.TextView;

import java.util.List;

import app.template.extension.hevalcontrols.Feature;

/**
 * Icons in front of the options of a checklist or a choice (2026-12-23), for example each sport's own icon.
 *
 * <p>An option names an icon of the app itself as {@code app:<drawable name>}; it is looked up by name, drawn in one
 * colour, and replaced by the generic icon when an app version no longer has it. An option without one shows this
 * screen's own icon ({@link Icons}). Purely visual: the rows are announced by their text.
 */
final class OptionIcons {
    static final String APP = "app:";
    private static final int SIZE_DP = 24, GAP_DP = 16;

    private OptionIcons() { }

    /** Whether any option names an icon of the app; otherwise the dialog keeps its plain rows. */
    static boolean wanted(List<Feature> options) {
        for (Feature option : options) if (option.icon.startsWith(APP)) return true;
        return false;
    }

    /**
     * Puts the icons in front of the rows of an open dialog and moves the tick to the end. {@code blankRows} rows
     * before the options ("Normal") get an empty space, so the names stay in one line.
     */
    static void addTo(ListView list, Views views, int color, List<Feature> options, int blankRows, int checked) {
        ListAdapter rows = list.getAdapter();
        if (rows == null) return;
        Drawable[] icons = new Drawable[blankRows + options.size()];
        for (int i = 0; i < icons.length; i++) {
            icons[i] = i < blankRows ? new ColorDrawable(0) : of(list.getContext(), options.get(i - blankRows).icon, color, views.dp(SIZE_DP));
            fit(icons[i], views.dp(SIZE_DP));
        }
        list.setAdapter(new Rows(rows, icons, views.dp(GAP_DP)));
        // A new adapter clears the list's marks. A checklist marks its rows itself while it draws them.
        if (checked >= 0) {
            list.setItemChecked(checked, true);
            list.setSelection(checked);
        }
    }

    static Drawable of(Context context, String key, int color, int size) {
        if (!key.startsWith(APP)) return Icons.of(key.isEmpty() ? null : key, color, size);
        try {
            Resources resources = context.getResources();
            int appIcon = context.getApplicationInfo().icon;
            // The resource table keeps the app's own package name when a patch changes the installed one.
            String table = appIcon == 0 ? context.getPackageName() : resources.getResourcePackageName(appIcon);
            int id = resources.getIdentifier(key.substring(APP.length()), "drawable", table);
            Drawable drawable = id == 0 ? null : context.getDrawable(id);
            if (drawable != null) {
                drawable = drawable.mutate();
                drawable.setTint(color);
                return drawable;
            }
        } catch (Throwable unreadable) {
            // The generic icon below.
        }
        return Icons.of(null, color, size);
    }

    /** Centres the icon in a square, keeping its shape. */
    private static void fit(Drawable icon, int size) {
        int width = icon.getIntrinsicWidth(), height = icon.getIntrinsicHeight();
        if (width <= 0 || height <= 0) width = height = size;
        float scale = Math.min((float) size / width, (float) size / height);
        icon.setBounds(0, 0, Math.round(width * scale), Math.round(height * scale));
    }

    /** The dialog's own rows with an icon at the start and the tick or dot at the end. */
    private static final class Rows extends BaseAdapter {
        private final ListAdapter rows;
        private final Drawable[] icons;
        private final int gap;

        Rows(ListAdapter rows, Drawable[] icons, int gap) {
            this.rows = rows;
            this.icons = icons;
            this.gap = gap;
        }

        @Override
        public int getCount() {
            return rows.getCount();
        }

        @Override
        public Object getItem(int position) {
            return rows.getItem(position);
        }

        @Override
        public long getItemId(int position) {
            return rows.getItemId(position);
        }

        @Override
        public boolean hasStableIds() {
            return rows.hasStableIds();
        }

        @Override
        public View getView(int position, View recycled, ViewGroup parent) {
            View row = rows.getView(position, recycled, parent);
            View label = row.findViewById(android.R.id.text1);
            if (!(label instanceof TextView) || position >= icons.length) return row;
            TextView text = (TextView) label;
            Drawable[] around = text.getCompoundDrawablesRelative();
            // A fresh row has the mark at the start; a recycled one already has it at the end.
            Drawable mark = row == recycled ? around[2] : around[0];
            text.setCompoundDrawablesRelative(icons[position], null, mark, null);
            text.setCompoundDrawablePadding(gap);
            return row;
        }
    }
}
