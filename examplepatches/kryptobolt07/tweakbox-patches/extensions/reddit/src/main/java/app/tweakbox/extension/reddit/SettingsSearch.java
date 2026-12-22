package app.tweakbox.extension.reddit;

import static app.tweakbox.extension.reddit.ChatSearchUi.color;
import static app.tweakbox.extension.reddit.ChatSearchUi.dp;
import static app.tweakbox.extension.reddit.ChatSearchUi.icon;

import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.function.Consumer;

/** The search field at the top of "Extra features", in the look of Reddit's own search fields. */
final class SettingsSearch {
    private SettingsSearch() {}

    /** @param onFocus runs when the field is tapped, before the first letter */
    static View bar(Context context, Runnable onFocus, Consumer<String> onQuery) {
        int meta = color(context, "rdt_ds_color_tone2");
        LinearLayout bar = new LinearLayout(context);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        GradientDrawable field = new GradientDrawable();
        field.setColor(color(context, "rdt_field_color"));
        field.setCornerRadius(dp(context, 20));
        bar.setBackground(field);
        bar.setPaddingRelative(dp(context, 12), 0, 0, 0);

        ImageView lens = new ImageView(context);
        lens.setImageResource(icon(context, "icon_search"));
        lens.setColorFilter(meta);
        bar.addView(lens, dp(context, 20), dp(context, 20));

        EditText input = new EditText(context);
        input.setBackground(null);
        input.setSingleLine();
        input.setTextSize(15);
        input.setImeOptions(EditorInfo.IME_ACTION_SEARCH);
        input.setTextColor(color(context, "rdt_ds_color_tone1"));
        input.setHintTextColor(meta);
        input.setHint(SettingsPage.string(context, "search"));
        input.setPaddingRelative(dp(context, 8), 0, dp(context, 8), 0);
        if (Diagnostics.RECORDING) Diagnostics.watch(input, "settings.editor");
        input.setOnEditorActionListener((view, action, event) -> {
            InputMethodManager keyboard = context.getSystemService(InputMethodManager.class);
            if (keyboard != null) keyboard.hideSoftInputFromWindow(view.getWindowToken(), 0);
            view.clearFocus();
            return true;
        });
        input.setOnFocusChangeListener((view, focused) -> { if (focused) onFocus.run(); });
        bar.addView(input, new LinearLayout.LayoutParams(0, -1, 1));

        ImageView clear = new ImageView(context);
        clear.setImageResource(icon(context, "icon_close"));
        clear.setContentDescription(context.getString(SettingsPage.string(context, "search_clear")));
        clear.setColorFilter(meta);
        clear.setScaleType(ImageView.ScaleType.CENTER);
        clear.setBackgroundResource(ChatSearchUi.attribute(context, android.R.attr.selectableItemBackgroundBorderless));
        clear.setVisibility(View.GONE);
        if (Diagnostics.RECORDING) Diagnostics.watch(clear, "settings.clear");
        clear.setOnClickListener(v -> input.getText().clear());
        bar.addView(clear, dp(context, 40), -1);

        input.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            public void onTextChanged(CharSequence s, int start, int before, int count) {}
            public void afterTextChanged(Editable s) {
                clear.setVisibility(s.length() == 0 ? View.GONE : View.VISIBLE);
                onQuery.accept(s.toString());
            }
        });
        return bar;
    }

    static LinearLayout.LayoutParams params(Context context) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, dp(context, 40));
        int margin = dp(context, 16);
        params.setMargins(margin, dp(context, 4), margin, dp(context, 8));
        return params;
    }

    static View empty(Context context) {
        TextView empty = ChatSearchUi.text(context, "Body");
        empty.setText(SettingsPage.string(context, "search_empty"));
        empty.setTextColor(color(context, "rdt_ds_color_tone2"));
        empty.setGravity(Gravity.CENTER);
        empty.setPadding(0, dp(context, 32), 0, dp(context, 32));
        return empty;
    }
}
