/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0 or later.
 * Written by lavin33, 2026-12-30
 * Modified by lavin33, 2026-12-04
 */

package app.morphe.extension.youtube.settings.preference;

import static android.view.ViewGroup.LayoutParams.MATCH_PARENT;
import static app.morphe.extension.shared.settings.preference.SeekBarPreference.clampToRange;
import static app.morphe.extension.shared.utils.StringRef.str;
import static app.morphe.extension.youtube.settings.Settings.FULLSCREEN_VIDEO_SCALE_HEIGHT;
import static app.morphe.extension.youtube.settings.Settings.FULLSCREEN_VIDEO_SCALE_WIDTH;

import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.util.AttributeSet;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;

import app.morphe.extension.shared.settings.IntegerSetting;
import app.morphe.extension.shared.settings.preference.SliderPreference;
import app.morphe.extension.shared.ui.CustomDialog;
import app.morphe.extension.shared.ui.Dim;
import app.morphe.extension.youtube.patches.VideoShapePreview;

public final class VideoDimensionPreference extends SliderPreference {
    public VideoDimensionPreference(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    @Override
    protected View sliderPreview(Context context, View recycled) {
        if (recycled instanceof VideoShapePreview) return recycled;

        VideoShapePreview preview = new VideoShapePreview(context, true);
        preview.setLayoutParams(new LinearLayout.LayoutParams(MATCH_PARENT, Dim.dp(88)));
        return preview;
    }

    @Override
    protected void showDialog(Bundle state) {
        boolean width = FULLSCREEN_VIDEO_SCALE_WIDTH.key.equals(getKey());
        IntegerSetting setting = width ? FULLSCREEN_VIDEO_SCALE_WIDTH : FULLSCREEN_VIDEO_SCALE_HEIGHT;
        EditText input = new EditText(getContext());
        input.setInputType(InputType.TYPE_CLASS_NUMBER);
        VideoShapePreview preview = new VideoShapePreview(getContext(), false);
        input.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence text, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence text, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable text) {
                int percent = parsePercent(text);
                preview.setVisibility(percent < 0 ? View.INVISIBLE : View.VISIBLE);
                if (percent >= 0) {
                    input.setError(null);
                    preview.edit(width, percent);
                }
            }
        });
        setInput(input, clampToRange(setting));

        Dialog[] active = new Dialog[1];
        var dialog = CustomDialog.create(getContext(), getTitle().toString(), null, input, null, () -> {
            int percent = parsePercent(input.getText());
            if (percent < 0) {
                input.setError(str("morphe_fullscreen_video_scale_invalid"));
                return;
            }
            String value = Integer.toString(percent);
            if (callChangeListener(value)) {
                setText(value);
                active[0].dismiss();
            }
        }, () -> {}, str("revanced_settings_reset"), () -> setInput(input, setting.defaultValue), false, false);

        active[0] = dialog.first;
        LinearLayout content = (LinearLayout) input.getParent();
        content.addView(preview, 0, new LinearLayout.LayoutParams(MATCH_PARENT, Dim.dp(100)));
        dialog.first.show();
    }

    private static void setInput(EditText input, int value) {
        input.setText(Integer.toString(value));
        input.setSelection(input.length());
    }

    private static int parsePercent(CharSequence text) {
        if (text.length() == 0) return -1;
        int result = 0;
        for (int i = 0; i < text.length(); i++) {
            int digit = Character.digit(text.charAt(i), 10);
            if (digit < 0) return -1;
            result = result * 10 + digit;
            if (result > 100) return -1;
        }
        return result;
    }
}
