package io.github.zhou13.tradingview.local;

import android.content.Context;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

public final class LocalButton extends TextView {
    public LocalButton(Context context, AttributeSet attrs) {
        super(context, attrs);
        setText(LocalList.label(context, "Local", "本机"));
        setContentDescription(LocalList.label(context, "Local watchlist", "本机自选"));
        setTextSize(15);
        setGravity(Gravity.CENTER);
        int pad = Math.round(12 * getResources().getDisplayMetrics().density);
        setPadding(pad, 0, pad, 0);
        setMinHeight(4 * pad);
        TypedValue background = new TypedValue();
        if (context.getTheme().resolveAttribute(android.R.attr.selectableItemBackground, background, true)) {
            setBackgroundResource(background.resourceId);
        }
        setOnClickListener(v -> LocalList.show(context));
    }

    public static void bindSearchPlus(View row, String symbol) {
        int id = row.getResources().getIdentifier("add_symbol_iv", "id", row.getContext().getPackageName());
        View plus = row.findViewById(id);
        if (plus == null) return;
        plus.setOnLongClickListener(v -> {
            Context context = v.getContext();
            if (!LocalList.valid(symbol)) return false;
            boolean added = LocalList.add(context, symbol);
            String message = added ? LocalList.label(context, "Saved locally", "已存到本机自选")
                    : LocalList.label(context, "Already in local watchlist", "已在本机自选中");
            Toast.makeText(context, symbol + " · " + message, Toast.LENGTH_SHORT).show();
            return true;
        });
    }
}
