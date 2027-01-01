/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0 or later.
 * Written by lavin33, 2026-12-30
 * Modified by lavin33, 2026-12-04
 */

package app.morphe.extension.youtube.settings.preference;

import static android.view.ViewGroup.LayoutParams.MATCH_PARENT;
import static app.morphe.extension.shared.utils.StringRef.str;
import static app.morphe.extension.youtube.settings.Settings.FULLSCREEN_VIDEO_SCALE_CUSTOM_TARGET;

import android.content.Context;
import android.os.Bundle;
import android.util.AttributeSet;
import android.widget.LinearLayout;
import android.widget.ListView;

import java.util.function.IntConsumer;

import app.morphe.extension.shared.settings.preference.CustomDialogListPreference;
import app.morphe.extension.shared.settings.preference.NewSettingsIndicator;
import app.morphe.extension.shared.ui.CustomDialog;
import app.morphe.extension.shared.ui.Dim;
import app.morphe.extension.youtube.patches.FullscreenVideoScalePatch.CustomScaleTarget;
import app.morphe.extension.youtube.patches.VideoShapePreview;

/** Keep the selection local so different targets can be compared before applying one. */
public final class VideoShapePreference extends CustomDialogListPreference {
    public VideoShapePreference(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    @Override
    protected void showDialog(Bundle state) {
        Context context = getContext();
        CharSequence[] entries = getEntriesForDialog();
        CharSequence[] values = getEntryValues();
        String current = FULLSCREEN_VIDEO_SCALE_CUSTOM_TARGET.get().name();
        VideoShapePreview preview = new VideoShapePreview(context, false);
        ListView list = new ListView(context);
        list.setId(android.R.id.list);
        list.setChoiceMode(ListView.CHOICE_MODE_SINGLE);
        var adapter = new ListPreferenceArrayAdapter(context, LAYOUT_REVANCED_CUSTOM_LIST_ITEM_CHECKED,
                entries, values, current);
        list.setAdapter(adapter);
        list.setItemChecked(findIndexOfValue(current), true);
        IntConsumer select = position -> {
            String value = values[position].toString();
            list.setItemChecked(position, true);
            adapter.setSelectedValue(value);
            adapter.notifyDataSetChanged();
            preview.select(CustomScaleTarget.valueOf(value));
        };
        list.setOnItemClickListener((parent, row, position, id) -> select.accept(position));

        var dialog = CustomDialog.create(context, getTitle().toString(), null, null, null, () -> {
            int index = list.getCheckedItemPosition();
            String value = values[index].toString();
            if (callChangeListener(value)) {
                setValue(value);
                setSummary(getEntries()[index]);
            }
        }, () -> {}, str("revanced_settings_reset"), () -> {
            int index = findIndexOfValue(FULLSCREEN_VIDEO_SCALE_CUSTOM_TARGET.defaultValue.name());
            select.accept(index);
            list.setSelection(index);
        }, false);

        LinearLayout layout = dialog.second;
        int height = Math.min(Dim.dp(112), context.getResources().getDisplayMetrics().heightPixels / 5);
        layout.addView(preview, 1, new LinearLayout.LayoutParams(MATCH_PARENT, height));
        layout.addView(list, 2, new LinearLayout.LayoutParams(MATCH_PARENT, 0, 1f));
        dialog.first.show();
        NewSettingsIndicator.watchVisibleEntries(list, this, entries, values);
    }
}
