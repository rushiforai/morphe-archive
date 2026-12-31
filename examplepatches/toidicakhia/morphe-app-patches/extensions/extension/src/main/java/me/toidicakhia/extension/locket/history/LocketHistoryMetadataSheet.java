/*
 * Copyright (C) 2026 toidicakhia, RyuuseiAkira
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
package me.toidicakhia.extension.locket.history;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.text.format.Formatter;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.text.DateFormat;
import java.util.Date;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import me.toidicakhia.extension.locket.LocketStrings;
import me.toidicakhia.extension.locket.ui.LocketBottomSheetChrome;
import me.toidicakhia.extension.locket.ui.LocketTheme;
import me.toidicakhia.extension.locket.ui.LocketUiKit;

final class LocketHistoryMetadataSheet extends Dialog {
    private static final ExecutorService READER = Executors.newSingleThreadExecutor();
    private static final int MATCH = ViewGroup.LayoutParams.MATCH_PARENT;
    private static final int WRAP = ViewGroup.LayoutParams.WRAP_CONTENT;

    private final float density;
    private LinearLayout mediaCard;

    private LocketHistoryMetadataSheet(Activity activity) {
        super(activity, android.R.style.Theme_Translucent_NoTitleBar);
        density = activity.getResources().getDisplayMetrics().density;
    }

    static void show(Activity activity, LocketHistoryMoment moment) {
        if (moment == null || activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        LocketHistoryMetadataSheet dialog = new LocketHistoryMetadataSheet(activity);
        dialog.build(moment);
        dialog.show();
        dialog.load(activity.getApplicationContext(), moment);
    }

    private void build(LocketHistoryMoment moment) {
        Context context = getContext();
        FrameLayout backdrop = new FrameLayout(context);
        backdrop.setBackgroundColor(LocketTheme.COLOR_BACKDROP);
        backdrop.setOnClickListener(view -> dismiss());

        LinearLayout sheet = new LinearLayout(context);
        sheet.setOrientation(LinearLayout.VERTICAL);
        sheet.setClickable(true);
        sheet.setPadding(dp(18), 0, dp(18), dp(20));
        sheet.setBackground(LocketBottomSheetChrome.buildSheetBackground(
                density, LocketTheme.COLOR_SHEET_BG, LocketTheme.COLOR_WHITE_08));
        FrameLayout.LayoutParams sheetParams = new FrameLayout.LayoutParams(MATCH, WRAP, Gravity.BOTTOM);
        sheetParams.topMargin = dp(32);
        backdrop.addView(sheet, sheetParams);

        sheet.addView(LocketBottomSheetChrome.buildGrabber(
                context, density, LocketTheme.COLOR_WHITE_20, sheet, this::dismiss));
        LinearLayout header = new LinearLayout(context);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.addView(LocketUiKit.createModalTitle(context, "locket.metadata_inspector"),
                new LinearLayout.LayoutParams(0, WRAP, 1f));
        header.addView(LocketBottomSheetChrome.buildCloseButton(context, density,
                LocketTheme.COLOR_WHITE_88, LocketTheme.COLOR_WHITE_08, t("close"), this::dismiss));
        sheet.addView(header);

        ScrollView scroll = new ScrollView(context);
        sheet.addView(scroll, new LinearLayout.LayoutParams(MATCH, WRAP, 1f));
        LinearLayout content = new LinearLayout(context);
        content.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(content, new ScrollView.LayoutParams(MATCH, WRAP));

        LinearLayout snapCard = addCard(content);
        addRow(snapCard, "metadata_type", moment.isVideo ? t("video") : t("photo"));
        addRow(snapCard, "metadata_sender", moment.resolvedDisplayName());
        if (moment.timestampMs() > 0) {
            addRow(snapCard, "metadata_sent",
                    DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT)
                            .format(new Date(moment.timestampMs())));
        }
        addRow(snapCard, "metadata_caption", moment.caption);
        if (!moment.overlayText.equals(moment.caption)) {
            addRow(snapCard, "metadata_overlay", moment.overlayText);
        }
        mediaCard = addCard(content);
        mediaCard.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        addText(mediaCard, t("metadata_loading"), 14, LocketTheme.COLOR_WHITE_88);

        setContentView(backdrop);
        setOnShowListener(ignored -> {
            LocketBottomSheetChrome.configureWindow(getWindow(), backdrop, sheet, dp(32), dp(20), false);
            LocketBottomSheetChrome.animateEntrance(sheet, density);
        });
    }

    private void load(Context context, LocketHistoryMoment moment) {
        WeakReference<LocketHistoryMetadataSheet> reference = new WeakReference<>(this);
        Handler main = new Handler(Looper.getMainLooper());
        Future<?> pending = READER.submit(() -> {
            LocketHistoryMetadata.Media metadata;
            try {
                metadata = LocketHistoryMetadata.read(context, moment);
            } catch (RuntimeException ignored) {
                metadata = null;
            }
            if (!Thread.currentThread().isInterrupted()) {
                LocketHistoryMetadata.Media result = metadata;
                main.post(() -> {
                    LocketHistoryMetadataSheet dialog = reference.get();
                    if (dialog != null && dialog.isShowing()) {
                        dialog.render(result);
                    }
                });
            }
        });
        setOnDismissListener(ignored -> pending.cancel(true));
    }

    private void render(LocketHistoryMetadata.Media media) {
        mediaCard.removeAllViews();
        if (media == null) {
            addText(mediaCard, t("metadata_unavailable"), 14, LocketTheme.COLOR_WHITE_88);
            return;
        }

        String title = media.kind == LocketHistoryMetadata.Kind.PREVIEW ? "metadata_video_preview" : "metadata_file";
        addText(mediaCard, t(title), 16, LocketTheme.COLOR_WHITE);
        media.details.forEach((key, value) -> addRow(mediaCard, key, value));
        addRow(mediaCard, "metadata_file_size", Formatter.formatFileSize(getContext(), media.fileSizeBytes));

        if (media.kind != LocketHistoryMetadata.Kind.VIDEO) {
            if (media.exif.isEmpty()) {
                addHeading("metadata_no_exif", 14, LocketTheme.COLOR_WHITE_88);
            } else {
                addHeading("metadata_exif", 16, LocketTheme.COLOR_WHITE);
                media.exif.forEach((key, value) -> addRow(mediaCard, key, value));
            }
        }
    }

    private void addHeading(String key, int size, int color) {
        TextView heading = addText(mediaCard, t(key), size, color);
        heading.setPadding(0, dp(12), 0, 0);
    }

    private LinearLayout addCard(LinearLayout parent) {
        LinearLayout card = LocketBottomSheetChrome.buildCard(
                getContext(), density, LocketTheme.COLOR_CARD_BG, LocketTheme.COLOR_WHITE_08);
        card.setPadding(dp(14), dp(10), dp(14), dp(12));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(MATCH, WRAP);
        params.topMargin = dp(8);
        parent.addView(card, params);
        return card;
    }

    private void addRow(LinearLayout card, String key, String value) {
        if (value.isEmpty()) {
            return;
        }
        TextView label = addText(card, t(key), 13, LocketTheme.COLOR_WHITE_60);
        label.setPadding(0, dp(6), 0, 0);
        addText(card, value, 15, LocketTheme.COLOR_WHITE);
    }

    private TextView addText(LinearLayout parent, String value, int size, int color) {
        TextView text = new TextView(getContext());
        text.setText(value);
        text.setTextSize(size);
        text.setTextColor(color);
        parent.addView(text, new LinearLayout.LayoutParams(MATCH, WRAP));
        return text;
    }

    private int dp(float value) {
        return LocketUiKit.dp(density, value);
    }

    private static String t(String key) {
        String id = "locket." + key;
        return LocketStrings.t(id);
    }
}
