/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.settings;

import android.app.AlertDialog;
import android.content.Context;
import android.os.Build;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.KeyEvent;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.window.OnBackInvokedDispatcher;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import app.hushtelegram.extension.shared.L10n;
import app.hushtelegram.extension.shared.Utils;

/** A scrollable dialog body with persistent labels and a readable validation result. */
final class EditorForm extends ScrollView {
    static final String ERROR = "hushtelegram_editor_error";
    static final String INVALID = "hushtelegram_editor_invalid";
    static final String ANSWER = "hushtelegram_editor_answer";
    private final LinearLayout fields;
    private final TextView error;
    private final List<EditText> typed = new ArrayList<>();
    private EditText invalid;
    private TextView answer;

    EditorForm(Context context, String instructions) {
        super(context);
        setFillViewport(false);
        setVerticalScrollBarEnabled(true);
        setScrollbarFadingEnabled(false);
        fields = new LinearLayout(context);
        fields.setOrientation(LinearLayout.VERTICAL);
        fields.setPaddingRelative(dp(20), dp(8), dp(20), dp(12));
        addView(fields, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));
        fields.addView(note(instructions, 0, 16));
        error = new TextView(context);
        error.setTag(ERROR);
        error.setTextColor(ScreenColors.DEFAULT.error);
        error.setTextSize(14);
        error.setPadding(0, dp(8), 0, 0);
        error.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        error.setVisibility(GONE);
        fields.addView(error);
    }

    void add(EditText field, String label) {
        typed.add(field);
        TextView name = new TextView(getContext());
        name.setText(label);
        name.setTextColor(ScreenColors.DEFAULT.summary);
        name.setTextSize(14);
        name.setLabelFor(field.getId());
        name.setPadding(0, dp(8), 0, dp(6));
        int last = fields.getChildCount() - 1;
        fields.addView(name, last);
        fields.addView(field, last + 1, new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));
        field.setAccessibilityDelegate(new View.AccessibilityDelegate() {
            @Override public void onInitializeAccessibilityNodeInfo(View host, android.view.accessibility.AccessibilityNodeInfo info) {
                super.onInitializeAccessibilityNodeInfo(host, info);
                if (invalid == field) {
                    info.setContentInvalid(true);
                    info.setError(error.getText());
                }
            }
        });
        field.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                // An answer about what the fields held no longer speaks for what they hold.
                if (answer != null) answer.setVisibility(GONE);
                if (invalid != field) return;
                field.setTag(null);
                invalid = null;
                error.setText("");
                error.setVisibility(GONE);
                ScreenColors.DEFAULT.paintField(field);
            }
            @Override public void afterTextChanged(Editable s) { }
        });
    }

    /** Puts a few words of explanation under the fields added so far. */
    void add(String words) {
        fields.addView(note(words, 20, 4), fields.getChildCount() - 1);
    }

    private TextView note(String words, int above, int below) {
        TextView note = new TextView(getContext());
        note.setText(words);
        note.setTextColor(ScreenColors.DEFAULT.summary);
        note.setTextSize(14);
        note.setLineSpacing(dp(2), 1);
        note.setPadding(0, dp(above), 0, dp(below));
        return note;
    }

    /** Puts a control under the fields added so far. */
    void add(View control) {
        fields.addView(control, fields.getChildCount() - 1, new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));
    }

    void refuse(EditText field, String reason) {
        if (invalid != null && invalid != field) {
            invalid.setTag(null);
            ScreenColors.DEFAULT.paintField(invalid);
        }
        invalid = field;
        fields.removeView(error);
        fields.addView(error, fields.indexOfChild(field) + 1);
        error.setText(reason);
        error.setVisibility(VISIBLE);
        field.setTag(INVALID);
        field.requestFocus();
        ScreenColors.DEFAULT.paintField(field);
        error.getViewTreeObserver().addOnGlobalLayoutListener(new android.view.ViewTreeObserver.OnGlobalLayoutListener() {
            @Override public void onGlobalLayout() {
                error.getViewTreeObserver().removeOnGlobalLayoutListener(this);
                // The focused field's cursor asks for its line later in this frame, and at large
                // text with the keyboard up there's no room for both, so the reason went straight
                // back out of sight. Scrolled after the frame, it replaces the cursor's scroll.
                post(() -> {
                    if (invalid != field || error.getVisibility() != VISIBLE) return;
                    android.graphics.Rect shown = new android.graphics.Rect(0, 0, error.getWidth(), error.getHeight());
                    offsetDescendantRectToMyCoords(error, shown);
                    smoothScrollBy(0, computeScrollDeltaToGetChildRectOnScreen(shown));
                });
            }
        });
    }

    /**
     * A line under the fields for what trying them found, read out when it changes. It's hidden
     * until there's something to say, and hides again as soon as any field changes.
     */
    TextView answer() {
        answer = new TextView(getContext());
        answer.setTag(ANSWER);
        answer.setTextColor(ScreenColors.DEFAULT.summary);
        answer.setTextSize(14);
        answer.setPadding(0, dp(8), 0, 0);
        answer.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        answer.setVisibility(GONE);
        fields.addView(answer, fields.getChildCount() - 1);
        return answer;
    }

    /**
     * Keeps a tap beside {@code dialog}, or one Back too many, from throwing away what was typed.
     * The tap never closes it. With a field changed since the dialog opened, Back says so and the
     * next Back closes it, unless more was typed in between. Cancel still closes at once. What's in
     * a {@code scratch} field is never saved, so it isn't kept either.
     */
    void keepEdits(AlertDialog dialog, EditText... scratch) {
        List<EditText> kept = new ArrayList<>(typed);
        kept.removeAll(Arrays.asList(scratch));
        List<String> opened = texts(kept);
        List<List<String>> said = new ArrayList<>();
        java.util.function.BooleanSupplier stays = () -> {
            List<String> now = texts(kept);
            if (now.equals(opened) || said.contains(now)) return false;
            said.clear();
            said.add(now);
            Utils.showToastLong(L10n.t("Go back again to drop your changes."));
            return true;
        };
        dialog.setCanceledOnTouchOutside(false);
        dialog.setOnKeyListener((shown, code, event) -> code == KeyEvent.KEYCODE_BACK
                && event.getAction() == KeyEvent.ACTION_UP && !event.isCanceled() && stays.getAsBoolean());
        // Where the app takes Android 13's back callbacks, neither the gesture nor the key reaches the listener.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            dialog.getOnBackInvokedDispatcher().registerOnBackInvokedCallback(OnBackInvokedDispatcher.PRIORITY_DEFAULT, () -> {
                if (!stays.getAsBoolean()) dialog.cancel();
            });
        }
    }

    private static List<String> texts(List<EditText> fields) {
        List<String> texts = new ArrayList<>();
        for (EditText field : fields) texts.add(field.getText().toString());
        return texts;
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
