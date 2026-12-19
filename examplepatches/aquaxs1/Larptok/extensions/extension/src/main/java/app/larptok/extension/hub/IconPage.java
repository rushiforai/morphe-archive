package app.larptok.extension.hub;

import app.larptok.extension.i18n.Tr;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import app.larptok.extension.custom.IconSwitcher;

/** The launcher icon: tap one of the icons. */
final class IconPage extends HubPage {
    static final String TITLE = "App-Icon";
    private static final int COLUMNS = 4;

    private GridLayout grid;

    IconPage(LarptokHubActivity activity, Ui ui) {
        super(activity, ui);
    }

    @Override
    String title() {
        return TITLE;
    }

    @Override
    View content() {
        LinearLayout list = new LinearLayout(activity);
        list.setOrientation(LinearLayout.VERTICAL);
        if (!IconSwitcher.available(activity)) {
            list.addView(ui.paragraph("Diese TikTok-Version wurde ohne die Larptok-Icons gepatcht."));
            return list;
        }
        list.addView(ui.paragraph("Antippen zum Wechseln. Der Startbildschirm zeigt das neue Icon nach "
                + "ein paar Sekunden; manche Launcher brauchen einen Moment länger."));
        grid = new GridLayout(activity);
        grid.setColumnCount(COLUMNS);
        grid.setPadding(ui.dp(8), ui.dp(8), ui.dp(8), ui.dp(8));
        list.addView(grid, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        fill();
        ScrollView scroll = new ScrollView(activity);
        scroll.addView(list);
        return scroll;
    }

    private void fill() {
        grid.removeAllViews();
        String current = IconSwitcher.current(activity);
        int cell = (activity.getResources().getDisplayMetrics().widthPixels - ui.dp(16)) / COLUMNS;
        for (int i = 0; i < IconSwitcher.KEYS.length; i++) {
            final String key = IconSwitcher.KEYS[i];
            LinearLayout item = new LinearLayout(activity);
            item.setOrientation(LinearLayout.VERTICAL);
            item.setGravity(Gravity.CENTER_HORIZONTAL);
            item.setPadding(ui.dp(4), ui.dp(8), ui.dp(4), ui.dp(8));
            ImageView image = new ImageView(activity);
            Drawable icon = IconSwitcher.preview(activity, key);
            if (icon != null) image.setImageDrawable(icon);
            int size = ui.dp(60);
            image.setPadding(ui.dp(4), ui.dp(4), ui.dp(4), ui.dp(4));
            if (key.equals(current)) {
                GradientDrawable ring = new GradientDrawable();
                ring.setShape(GradientDrawable.OVAL);
                ring.setStroke(ui.dp(3), 0xFF25F4EE);
                image.setBackground(ring);
            }
            item.addView(image, new LinearLayout.LayoutParams(size + ui.dp(8), size + ui.dp(8)));
            TextView label = ui.text(IconSwitcher.LABELS[i], 13, key.equals(current) ? ui.primary : ui.secondary);
            label.setGravity(Gravity.CENTER);
            item.addView(label);
            item.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    IconSwitcher.select(activity, key);
                    Toast.makeText(activity, Tr.t("Icon geändert"), Toast.LENGTH_SHORT).show();
                    fill();
                }
            });
            GridLayout.LayoutParams params = new GridLayout.LayoutParams();
            params.width = cell;
            grid.addView(item, params);
        }
    }
}
