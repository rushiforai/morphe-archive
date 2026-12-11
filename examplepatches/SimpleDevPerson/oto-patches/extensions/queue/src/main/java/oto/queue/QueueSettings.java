package oto.queue;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.TypedArray;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.CompoundButton;
import android.widget.LinearLayout;
import android.widget.TextView;

public final class QueueSettings {
    private static final String AUDIO_SETTINGS = "\u0585\u05b9";
    private static final String INCLUDE_EARLIER = "include_earlier_autoplay";
    private static final int SETTINGS_HEADING = 0x7f0d00ab;
    private static final int SETTINGS_TOGGLE = 0x7f0d00b2;
    private static final int SETTINGS_MARGIN = 0x7f070047;
    private static final int CARD_SURFACE = 0x7f04017a;
    private static final int ROW_TITLE = 0x7f0a03c5;
    private static final int ROW_SUMMARY = 0x7f0a03c2;
    private static final int ROW_TOGGLE = 0x7f0a03c3;

    private QueueSettings() {}

    static boolean includeEarlier(Context context) {
        return preferences(context).getBoolean(INCLUDE_EARLIER, true);
    }

    public static void addSection(LinearLayout page, Object fragment) {
        if (!AUDIO_SETTINGS.equals(fragment.getClass().getName())) return;
        Context context = page.getContext();
        LayoutInflater inflater = LayoutInflater.from(context);
        TextView heading = (TextView) inflater.inflate(SETTINGS_HEADING, page, false);
        heading.setText("Riproduzione automatica");
        heading.setAccessibilityHeading(true);
        page.addView(heading);

        LinearLayout group = new LinearLayout(context);
        group.setSaveFromParentEnabled(false);
        group.setOrientation(LinearLayout.VERTICAL);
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

        View row = inflater.inflate(SETTINGS_TOGGLE, group, false);
        String title = "Accoda anche i brani precedenti";
        ((TextView) row.findViewById(ROW_TITLE)).setText(title);
        ((TextView) row.findViewById(ROW_SUMMARY)).setText(
                "Quando tocchi un brano in Riproduzione automatica, sposta in Coda anche quelli sopra di lui");
        CompoundButton toggle = row.findViewById(ROW_TOGGLE);
        toggle.setContentDescription(title);
        toggle.setChecked(includeEarlier(context));
        toggle.setOnCheckedChangeListener((button, checked) ->
                preferences(context).edit().putBoolean(INCLUDE_EARLIER, checked).apply());
        row.setOnClickListener(view -> toggle.toggle());
        group.addView(row);
    }

    private static SharedPreferences preferences(Context context) {
        return context.getSharedPreferences("oto_priority_queue", Context.MODE_PRIVATE);
    }
}
