package me.toidicakhia.extension.locket.reactions;

import android.app.Dialog;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/** Fixed reaction choices. Empty means "leave the explicit stock tap unchanged". */
final class ScopedReactionPalette {
    static final String[] REACTIONS = {"❤️", "😂", "😮", "😢", "😡", "👍"};

    interface Callback {
        void chosen(String reaction);
    }

    private ScopedReactionPalette() {}

    /** Names are display-only; empty, overlong and control-containing persisted values are invalid. */
    static boolean isValidOption(String reaction) {
        if (reaction == null || reaction.isEmpty() || reaction.length() > 64) {
            return false;
        }
        for (int i = 0; i < reaction.length(); i++) {
            if (Character.isISOControl(reaction.charAt(i))) {
                return false;
            }
        }
        return !reaction.trim().isEmpty();
    }

    static void show(Dialog owner, String heading, String current, Callback callback) {
        Dialog dialog = new Dialog(owner.getContext());
        dialog.setOwnerActivity(owner.getOwnerActivity());
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout content = new LinearLayout(owner.getContext());
        content.setOrientation(LinearLayout.VERTICAL);
        content.setBackgroundColor(Color.rgb(27, 28, 34));
        int padding = Math.round(16 * owner.getContext().getResources().getDisplayMetrics().density);
        content.setPadding(padding, padding, padding, padding);
        TextView title = new TextView(owner.getContext());
        title.setText(heading);
        title.setTextColor(Color.WHITE);
        title.setTextSize(17);
        title.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        content.addView(title);
        addButton(dialog, content, "Stock choice (disable this scope)", "", "".equals(current), callback);
        for (String reaction : REACTIONS) {
            addButton(dialog, content, reaction, reaction, reaction.equals(current), callback);
        }
        ScrollView scroll = new ScrollView(owner.getContext());
        scroll.addView(content);
        dialog.setContentView(scroll);
        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new GradientDrawable());
            window.setLayout(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
        dialog.show();
    }

    private static void addButton(Dialog dialog, LinearLayout content, String label,
                                 String choice, boolean selected, Callback callback) {
        Button button = new Button(dialog.getContext());
        button.setText((selected ? "✓ " : "") + label);
        button.setAllCaps(false);
        button.setTextSize(choice.isEmpty() ? 14 : 21);
        GradientDrawable background = new GradientDrawable();
        background.setColor(Color.rgb(44, 46, 55));
        background.setCornerRadius(16);
        button.setBackground(background);
        content.addView(button);
        button.setOnClickListener(v -> {
            dialog.dismiss();
            callback.chosen(choice);
        });
    }
}
