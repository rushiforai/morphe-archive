package dev.syrup.tekelsilen.extension;

import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.drawable.Drawable;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import app.reseam.runtime.Export;

/** Our own section in the account menu, which opens the settings. It is added to the layout of the menu. */
@SuppressWarnings("unused")
@Export
public final class SettingsSection extends LinearLayout {
    public SettingsSection(Context context, AttributeSet attributes) {
        super(context, attributes);
        setOrientation(VERTICAL);
        // The language of the app. The default one can be that of the phone.
        boolean turkish = getResources().getConfiguration().getLocales().get(0).getLanguage().equals("tr");

        // The same sizes as in the other sections.
        TextView title = new TextView(context);
        title.setText(turkish ? "Yamalar" : "Patches");
        title.setTextSize(14);
        title.setTextColor(context.getColor(id("dusty_gray", "color")));
        title.setTypeface(getResources().getFont(id("vodafone_rg", "font")));
        title.setPadding(dp(16), 0, dp(16), 0);
        addView(title);

        FrameLayout card = new FrameLayout(context);
        card.setBackgroundResource(id("item_tab_border", "drawable"));
        card.setPadding(dp(12), 0, dp(12), dp(12));
        LayoutParams params = new LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.setMargins(dp(14), dp(4), dp(14), 0);
        addView(card, params);

        View row = LayoutInflater.from(context).inflate(id("item_my_settings_tab", "layout"), card, false);
        // The app finds its own views by these tags, and would mistake ours for them.
        removeTags(row);
        ((ImageView) row.findViewById(id("iconImageView", "id"))).setImageBitmap(icon());
        row.findViewById(id("rightIconImageView", "id")).setBackgroundResource(id("ic_chevron_right", "drawable"));
        ((TextView) row.findViewById(id("titleTextView", "id"))).setText("Tekel Silen");
        ((TextView) row.findViewById(id("descriptionTV", "id"))).setText(
                turkish ? "Reklam, görünüm ve bildirim ayarları" : "Ads, appearance and notifications");
        row.findViewById(id("divider", "id")).setVisibility(GONE);
        row.setOnClickListener(view -> context.startActivity(
                new Intent(context, SettingsActivity.class).putExtra(SettingsActivity.TURKISH, turkish)));
        card.addView(row);
    }

    private static void removeTags(View view) {
        view.setTag(null);
        if (!(view instanceof ViewGroup)) return;
        ViewGroup group = (ViewGroup) view;
        for (int i = 0; i < group.getChildCount(); i++) removeTags(group.getChildAt(i));
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private int id(String name, String type) {
        return getResources().getIdentifier(name, type, getContext().getPackageName());
    }

    /** Drawn into a bitmap, because Android only makes those light in dark mode. */
    private Bitmap icon() {
        int size = dp(28);
        Bitmap bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Drawable picture = getContext().getDrawable(id("tekel_silen", "xml"));
        picture.setBounds(0, 0, size, size);
        picture.draw(new Canvas(bitmap));
        return bitmap;
    }
}
