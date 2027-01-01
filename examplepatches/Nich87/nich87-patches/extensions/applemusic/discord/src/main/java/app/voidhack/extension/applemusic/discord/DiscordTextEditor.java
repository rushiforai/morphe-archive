package app.voidhack.extension.applemusic.discord;

import app.voidhack.extension.applemusic.shared.LibraryStrings;
import app.voidhack.extension.applemusic.shared.LibraryUi;

import android.app.Activity;
import android.app.Dialog;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.RelativeSizeSpan;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.ViewFlipper;

import static app.voidhack.extension.applemusic.discord.DiscordSettings.text;

final class DiscordTextEditor {
    private static final String[] TOKENS = {"title", "artist", "album", "duration", "applemusic", "status"};

    private DiscordTextEditor() {}

    static void show(Activity activity, SharedPreferences prefs) {
        if (activity.isFinishing() || activity.isDestroyed()) return;
        float density = activity.getResources().getDisplayMetrics().density;
        int gap = Math.round(4 * density);
        LinearLayout body = new LinearLayout(activity);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(5 * gap, 2 * gap, 5 * gap, gap);

        DiscordLine[] lines = DiscordLine.values();
        Spinner picker = new Spinner(activity, Spinner.MODE_DROPDOWN);
        String[] names = new String[lines.length];
        ViewFlipper edits = new ViewFlipper(activity);
        for (int i = 0; i < lines.length; i++) {
            DiscordLine line = lines[i];
            names[i] = text(activity, line.key);
            EditText edit = new EditText(activity);
            edit.setSingleLine(true);
            edit.setContentDescription(names[i]);
            edit.setHint(line == DiscordLine.NAME ? line.initial : text(activity, "hidden"));
            edit.setText(line.read(prefs));
            edits.addView(edit);
        }
        ArrayAdapter<String> options = new ArrayAdapter<>(activity, android.R.layout.simple_spinner_item, names);
        options.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        picker.setAdapter(options);
        picker.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> parent, View view, int index, long id) {
                edits.setDisplayedChild(index);
                EditText edit = (EditText) edits.getCurrentView();
                edit.requestFocus();
                edit.selectAll();
            }
            @Override public void onNothingSelected(AdapterView<?> parent) {}
        });
        body.addView(picker);
        body.addView(edits);
        TextView insert = new TextView(activity);
        insert.setText(text(activity, "insert_fields"));
        insert.setPadding(0, 2 * gap, 0, gap);
        body.addView(insert);

        for (int i = 0; i < TOKENS.length; i += 2) {
            LinearLayout pair = new LinearLayout(activity);
            for (int j = i; j < Math.min(i + 2, TOKENS.length); j++) {
                String field = TOKENS[j];
                String token = "{" + field + "}";
                Button button = new Button(activity, null, android.R.attr.borderlessButtonStyle);
                button.setAllCaps(false);
                SpannableString label = new SpannableString(token + "\n" + text(activity, "token_" + field));
                label.setSpan(new RelativeSizeSpan(.82f), token.length() + 1, label.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                button.setText(label);
                button.setPadding(gap, gap, gap, gap);
                button.setMinHeight(Math.round(48 * density));
                int rgb = button.getCurrentTextColor() & 0x00ffffff;
                GradientDrawable border = new GradientDrawable();
                border.setColor(0x00000000);
                border.setStroke(Math.max(1, Math.round(density)), 0x40000000 | rgb);
                border.setCornerRadius(2 * gap);
                button.setBackground(new RippleDrawable(ColorStateList.valueOf(0x22000000 | rgb), border, null));
                button.setOnClickListener(v -> {
                    EditText edit = (EditText) edits.getCurrentView();
                    int start = Math.max(0, edit.getSelectionStart());
                    int end = Math.max(0, edit.getSelectionEnd());
                    edit.requestFocus();
                    edit.getText().replace(Math.min(start, end), Math.max(start, end), token);
                    edit.setSelection(Math.min(start, end) + token.length());
                });
                LinearLayout.LayoutParams cell = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1);
                cell.setMargins(gap, gap, gap, gap);
                pair.addView(button, cell);
            }
            body.addView(pair);
        }

        Button reset = new Button(activity, null, android.R.attr.borderlessButtonStyle);
        reset.setAllCaps(false);
        reset.setText(text(activity, "reset_line"));
        reset.setOnClickListener(v -> {
            EditText edit = (EditText) edits.getCurrentView();
            edit.setText(lines[edits.getDisplayedChild()].initial);
            edit.selectAll();
        });
        body.addView(reset);
        TextView hint = new TextView(activity);
        hint.setText(text(activity, "format_hint"));
        body.addView(hint);
        ScrollView scroll = new ScrollView(activity);
        scroll.addView(body);
        Dialog dialog = new LibraryUi(activity, text(activity, "display_text")).view(scroll)
                .negative(activity.getString(android.R.string.cancel), null)
                .positive(activity.getString(LibraryStrings.id(activity, "string", "done")), null).show();
        dialog.findViewById(android.R.id.button1).setOnClickListener(v -> {
            SharedPreferences.Editor changes = prefs.edit();
            for (int i = 0; i < lines.length; i++) {
                EditText edit = (EditText) edits.getChildAt(i);
                String value = edit.getText().toString();
                if (value.codePointCount(0, value.length()) > 128) {
                    picker.setSelection(i);
                    edit.setError(text(activity, "format_too_long"));
                    return;
                }
                lines[i].save(changes, value);
            }
            changes.apply();
            DiscordSettings.changed(activity);
            dialog.dismiss();
        });
    }
}
