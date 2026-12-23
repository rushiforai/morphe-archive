package dev.syrup.tekelsilen.extension;

import static dev.syrup.tekelsilen.extension.AppResources.dp;
import static dev.syrup.tekelsilen.extension.AppResources.id;

import android.content.Context;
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
import app.reseam.runtime.Reseam;

/** Our own section in the account menu, which opens the settings. It is added to the layout of the menu. */
@SuppressWarnings("unused")
@Export
public final class SettingsSection extends LinearLayout {
    static final String BUNDLE = "tekel-silen";

    public SettingsSection(Context context, AttributeSet attributes) {
        super(context, attributes);
        setOrientation(VERTICAL);
        // The language of the app. The default one can be that of the phone.
        boolean turkish = getResources().getConfiguration().getLocales().get(0).getLanguage().equals("tr");

        // The same sizes as in the other sections.
        TextView title = new TextView(context);
        title.setText(turkish ? "Yamalar" : "Patches");
        title.setTextSize(14);
        title.setTextColor(context.getColor(id(context, "color", "dusty_gray")));
        title.setTypeface(getResources().getFont(id(context, "font", "vodafone_rg")));
        title.setPadding(dp(context, 16), 0, dp(context, 16), 0);
        addView(title);

        FrameLayout card = new FrameLayout(context);
        card.setBackgroundResource(id(context, "drawable", "item_tab_border"));
        card.setPadding(dp(context, 12), 0, dp(context, 12), dp(context, 12));
        LayoutParams params = new LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.setMargins(dp(context, 14), dp(context, 4), dp(context, 14), 0);
        addView(card, params);

        View row = LayoutInflater.from(context).inflate(id(context, "layout", "item_my_settings_tab"), card, false);
        // The app finds its own views by these tags, and would mistake ours for them.
        removeTags(row);
        ((ImageView) row.findViewById(id(context, "id", "iconImageView"))).setImageBitmap(icon());
        row.findViewById(id(context, "id", "rightIconImageView")).setBackgroundResource(id(context, "drawable", "ic_chevron_right"));
        ((TextView) row.findViewById(id(context, "id", "titleTextView"))).setText("Tekel Silen");
        ((TextView) row.findViewById(id(context, "id", "descriptionTV"))).setText(
                turkish ? "Reklam, görünüm ve bildirim ayarları" : "Ads, appearance and notifications");
        row.findViewById(id(context, "id", "divider")).setVisibility(GONE);
        row.setOnClickListener(view -> Reseam.openSettings(BUNDLE));
        card.addView(row);
    }

    private static void removeTags(View view) {
        view.setTag(null);
        if (!(view instanceof ViewGroup)) return;
        ViewGroup group = (ViewGroup) view;
        for (int i = 0; i < group.getChildCount(); i++) removeTags(group.getChildAt(i));
    }

    /** Drawn into a bitmap, because Android only makes those light in dark mode. */
    private Bitmap icon() {
        int size = dp(getContext(), 28);
        Bitmap bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Drawable picture = getContext().getDrawable(id(getContext(), "xml", "tekel_silen"));
        picture.setBounds(0, 0, size, size);
        picture.draw(new Canvas(bitmap));
        return bitmap;
    }
}
