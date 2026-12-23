package app.ra1nify.f4t.extension.twitter;

import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;

/**
 * Harpy-styled EditText helper aligned with rby InputDecoration + ClearableTextField:
 * 12dp rounded border, focus-tinted stroke, and optional clear button.
 */
final class HarpyInputs {

    private HarpyInputs() {
    }

    static void styleField(final Context context, final EditText edit, final HarpyTheme theme,
                           final int radiusDp, final boolean dense) {
        if (context == null || edit == null || theme == null) return;
        int padH = HarpySpacing.dp(context, dense ? 12 : 16);
        int padV = HarpySpacing.dp(context, dense ? 8 : 12);
        edit.setPadding(padH, padV, padH, padV);
        edit.setTextColor(theme.text);
        edit.setHintTextColor(theme.subtext);
        edit.setHighlightColor(HarpyTheme.withAlpha(theme.primary, 0x44));
        try {
            GradientDrawable cursor = new GradientDrawable();
            cursor.setShape(GradientDrawable.RECTANGLE);
            cursor.setColor(theme.primary);
            cursor.setSize(Math.max(2, HarpySpacing.dp(context, 2)), -1);
            edit.setTextCursorDrawable(cursor);
        } catch (Throwable ignored) {
        }
        applyBorder(context, edit, theme, radiusDp, edit.hasFocus());
        edit.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                applyBorder(context, edit, theme, radiusDp, hasFocus);
            }
        });
    }

    static void applyBorder(Context context, View target, HarpyTheme theme,
                            int radiusDp, boolean focused) {
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(theme.card);
        bg.setCornerRadius(HarpySpacing.dp(context, radiusDp));
        int strokeW = Math.max(1, HarpySpacing.dp(context, focused ? 1.5f : 1f));
        int strokeColor = focused
                ? theme.primary
                : HarpyTheme.withAlpha(theme.text, 0x4D);
        bg.setStroke(strokeW, strokeColor);
        target.setBackground(bg);
    }

    /** Wraps an EditText with a bordered Harpy container and auto-hiding clear icon. */
    static LinearLayout wrapClearable(final Context context, final EditText edit,
                                      final HarpyTheme theme, final Runnable onClear) {
        final LinearLayout box = new LinearLayout(context);
        box.setOrientation(LinearLayout.HORIZONTAL);
        box.setGravity(Gravity.CENTER_VERTICAL);
        applyBorder(context, box, theme, 12, false);

        edit.setBackground(null);
        int padH = HarpySpacing.dp(context, 14);
        int padV = HarpySpacing.dp(context, 10);
        edit.setPadding(padH, padV, HarpySpacing.dp(context, 4), padV);
        edit.setTextColor(theme.text);
        edit.setHintTextColor(theme.subtext);
        edit.setHighlightColor(HarpyTheme.withAlpha(theme.primary, 0x44));
        box.addView(edit, new LinearLayout.LayoutParams(0, -2, 1f));

        final ImageView clearBtn = HarpyIcons.create(
                context, HarpyIcons.Icon.CLOSE, HarpySpacing.dp(context, 16), theme.subtext);
        int btnSize = HarpySpacing.dp(context, 36);
        int btnPad = HarpySpacing.dp(context, 10);
        clearBtn.setPadding(btnPad, btnPad, btnPad, btnPad);
        clearBtn.setBackground(HarpyButtons.transparentRipple(context, theme, 18));
        clearBtn.setVisibility(edit.getText().length() > 0 ? View.VISIBLE : View.GONE);
        clearBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                edit.setText("");
                if (onClear != null) onClear.run();
            }
        });
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(btnSize, btnSize);
        clp.rightMargin = HarpySpacing.dp(context, 4);
        box.addView(clearBtn, clp);

        edit.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                applyBorder(context, box, theme, 12, hasFocus);
            }
        });
        edit.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                clearBtn.setVisibility(s != null && s.length() > 0 ? View.VISIBLE : View.GONE);
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
        return box;
    }
}
