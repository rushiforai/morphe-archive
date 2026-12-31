/*
 * Copyright 2026 Morphe.
 * Copyright (C) 2026 lavinhoque33
 * https://github.com/MorpheApp/morphe-patches/pull/5137
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 * Modified by lavinhoque33, 2026-12-05.
 */

package app.morphe.extension.shared.patches;

import static app.morphe.extension.shared.utils.StringRef.str;

import android.content.Context;
import android.view.Window;
import android.widget.ListView;

import androidx.annotation.ColorInt;
import androidx.annotation.Nullable;

import java.util.function.Consumer;

import app.morphe.extension.shared.patches.VideoEffectsPatch.CustomEffect;
import app.morphe.extension.shared.settings.preference.CustomDialogListPreference;
import app.morphe.extension.shared.settings.preference.CustomDialogListPreference.ListPreferenceArrayAdapter;
import app.morphe.extension.shared.settings.preference.VideoEffectEditor;
import app.morphe.extension.shared.ui.Dim;
import app.morphe.extension.shared.ui.SheetBottomDialog;
import app.morphe.extension.shared.utils.BaseThemeUtils;
import app.morphe.extension.shared.utils.Logger;

/**
 * The effects in a list that stays open, so effects can be tried one after another
 * while the video plays. A long press on an effect opens its code.
 */
public final class VideoEffectDialog {

    /**
     * Share of the screen height the list may take up, so the video above it stays visible.
     */
    private static final int MAX_LIST_HEIGHT_PERCENT = 40;

    private VideoEffectDialog() {
    }

    /**
     * @param backgroundColor   Color of the sheet, or null for the default color.
     * @param onVideoNeedsReload Called with the dialog when an effect is selected for a video that
     *                          started without an effect, which shows effects only after it loads again.
     * @return The dialog, which is not shown yet.
     */
    public static SheetBottomDialog.SlideDialog create(Context context,
                                                       @Nullable @ColorInt Integer backgroundColor,
                                                       int animationDuration,
                                                       Consumer<String> selectEffect,
                                                       Consumer<SheetBottomDialog.SlideDialog> onVideoNeedsReload) {
        SheetBottomDialog.DraggableLinearLayout mainLayout =
                SheetBottomDialog.createMainLayout(context, backgroundColor);
        mainLayout.setPadding(Dim.dp16, 0, Dim.dp16, Dim.dp16);
        mainLayout.addView(SheetBottomDialog.createTitle(
                context, str("morphe_video_effect_title"), BaseThemeUtils.getAppForegroundColor()));

        ListView listView = new ListView(context) {
            @Override
            protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
                super.onMeasure(widthMeasureSpec, MeasureSpec.makeMeasureSpec(
                        Dim.getScreenHeight() * MAX_LIST_HEIGHT_PERCENT / 100, MeasureSpec.AT_MOST));
            }
        };
        listView.setDivider(null);
        listView.setAdapter(createAdapter(context));
        mainLayout.addView(listView);

        SheetBottomDialog.SlideDialog dialog = SheetBottomDialog.createSlideDialog(
                context, mainLayout, animationDuration);

        listView.setOnItemClickListener((parent, view, position, id) -> {
            try {
                ListPreferenceArrayAdapter adapter = (ListPreferenceArrayAdapter) parent.getAdapter();
                String value = adapter.getEntryValue(position).toString();
                selectEffect.accept(value);
                adapter.setSelectedValue(value);
                adapter.notifyDataSetChanged();

                if (!value.isEmpty() && !VideoEffectsPatch.isCurrentVideoDrawnWithEffects()) {
                    onVideoNeedsReload.accept(dialog);
                }
            } catch (Exception ex) {
                Logger.printException(() -> "Video effect selection failure", ex);
            }
        });

        // Long press opens the code of the effect, to change it while the video plays.
        listView.setOnItemLongClickListener((parent, view, position, id) -> {
            try {
                ListPreferenceArrayAdapter adapter = (ListPreferenceArrayAdapter) parent.getAdapter();
                CustomEffect effect = VideoEffectsPatch.findCustomEffect(
                        adapter.getEntryValue(position).toString());
                // Off has no code.
                if (effect == null) return false;

                // The name may have changed.
                VideoEffectEditor.show(context, effect, () -> listView.setAdapter(createAdapter(context)));
                return true;
            } catch (Exception ex) {
                Logger.printException(() -> "Video effect long press failure", ex);
                return false;
            }
        });

        // Keep the video visible behind the list, to see the effects while choosing.
        Window window = dialog.getWindow();
        if (window != null) {
            window.setDimAmount(0f);
        }

        return dialog;
    }

    private static ListPreferenceArrayAdapter createAdapter(Context context) {
        return new ListPreferenceArrayAdapter(context,
                CustomDialogListPreference.LAYOUT_REVANCED_CUSTOM_LIST_ITEM_CHECKED,
                VideoEffectsPatch.getEffectEntries(),
                VideoEffectsPatch.getEffectEntryValues(),
                VideoEffectsPatch.activeEffect());
    }
}
