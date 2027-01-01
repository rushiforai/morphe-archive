/*
 * [INPUT]: 語言選單 Window、App 設定與播放偏好
 * [OUTPUT]: 雙字幕入口、零軌診斷、當前軌與預設語言共用的設定視窗
 * [POS]: 選單 UI 與控制器之間的事件橋接
 * [PROTOCOL]: 变更时更新此头部，然后检查 CLAUDE.md
 */
package io.github.nekoouo.extension.netflix.dualsubs;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.SeekBar;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/**
 * AlertDialog builders for track selection and overlay settings using a device-default
 * dialog theme safe inside Netflix's fullscreen landscape player.
 */
final class DualSubsDialogs {

    interface TrackPickerListener {
        void onSelect(TrackSelector.TrackInfo track);
        void onEnabledChanged();
    }

    private static final String ENTRY_TAG = "neko_dual_subs_entry";
    private static final int ROW_HEIGHT_DP = 48;
    private AlertDialog current;
    private WeakReference<Button> menu = new WeakReference<Button>(null);

    void showLoadError() {
        Button entry = menu.get();
        if (entry != null && entry.isShown()) {
            entry.setText("雙字幕載入失敗，請重新選軌");
        }
    }

    void dismiss() {
        if (current != null) {
            current.dismiss();
            current = null;
        }
    }

    static Button makeEntry(Context context, String tag, String title) {
        Button button = new Button(context);
        button.setTag(tag);
        button.setAllCaps(false);
        button.setText(title);
        button.setTextColor(Color.WHITE);
        button.setBackground(new ColorDrawable(0xFF242424));
        button.setMinHeight(dp(context, ROW_HEIGHT_DP));
        return button;
    }

    void addEntry(Window window, View.OnClickListener listener) {
        View content = window.findViewById(android.R.id.content);
        if (!(content instanceof FrameLayout) || content.findViewWithTag(ENTRY_TAG) != null) {
            return;
        }
        final FrameLayout root = (FrameLayout) content;
        if (root.getChildCount() == 0) {
            DualSubsLog.w("Missing language dialog content");
            return;
        }
        final Button entry = makeEntry(root.getContext(), ENTRY_TAG, "雙字幕");
        entry.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View view) {
                entry.setText("雙字幕");
                listener.onClick(view);
            }
        });
        final int height = dp(root.getContext(), ROW_HEIGHT_DP);
        final FrameLayout.LayoutParams row = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, height, Gravity.BOTTOM);
        // Reserve the footer outside the Compose hit area without reparenting the fragment view.
        final View screen = root.getChildAt(0);
        final FrameLayout.LayoutParams bounds = (FrameLayout.LayoutParams) screen.getLayoutParams();
        final int originalBottom = bounds.bottomMargin;
        root.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
            @Override public void onLayoutChange(View view, int l, int t, int r, int b,
                    int oldL, int oldT, int oldR, int oldB) {
                int[] safe = DualSubsOverlayViews.readSafeInsets(root);
                if (row.bottomMargin != safe[3] || row.leftMargin != safe[0] || row.rightMargin != safe[2]) {
                    row.bottomMargin = safe[3];
                    row.leftMargin = safe[0];
                    row.rightMargin = safe[2];
                    entry.setLayoutParams(row);
                    bounds.bottomMargin = originalBottom + height + safe[3];
                    screen.setLayoutParams(bounds);
                }
            }
        });
        entry.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override public void onViewAttachedToWindow(View view) {
                menu = new WeakReference<Button>(entry);
            }
            @Override public void onViewDetachedFromWindow(View view) {
                if (menu.get() == view) {
                    menu.clear();
                    dismiss();
                }
            }
        });
        bounds.bottomMargin = originalBottom + height;
        screen.setLayoutParams(bounds);
        root.addView(entry, row);
    }

    private void remember(final AlertDialog dialog) {
        current = dialog;
        dialog.setOnDismissListener(new DialogInterface.OnDismissListener() {
            @Override public void onDismiss(DialogInterface dismissed) {
                if (current == dismissed) {
                    current = null;
                }
            }
        });
    }

    void showSettings(Context ctx, DualSubsPrefs prefs, Runnable onChange) {
        showSettings(ctx, prefs, onChange, null, null, null, null);
    }

    void showSettings(Context ctx, DualSubsPrefs prefs, Runnable onChange,
            List<TrackSelector.TrackInfo> tracks, String activeId, String diagnostic, TrackPickerListener player) {
        if (prefs == null) {
            return;
        }
        dismiss();
        AlertDialog.Builder builder = new AlertDialog.Builder(ctx, android.R.style.Theme_DeviceDefault_Dialog_Alert);
        ctx = builder.getContext();
        ScrollView scroll = new ScrollView(ctx);
        LinearLayout layout = new LinearLayout(ctx);
        scroll.addView(layout);
        layout.setOrientation(LinearLayout.VERTICAL);
        int pad = dp(ctx, 16);
        layout.setPadding(pad, pad, pad, pad);

        CheckBox enabled = new CheckBox(ctx);
        enabled.setText("啟用雙官方字幕");
        enabled.setTextColor(Color.WHITE);
        enabled.setChecked(prefs.isEnabled());
        layout.addView(enabled);
        if (player == null) {
            enabled.setOnCheckedChangeListener((button, checked) -> {
                prefs.setEnabled(checked);
                onChange.run();
            });
            addDefaults(layout, prefs, onChange);
        } else {
            addTracks(layout, prefs, enabled, tracks, activeId, diagnostic, player);
        }
        final TextView posBtn = makeOption(ctx, "位置: " + positionLabel(prefs.getPositionMode()));
        posBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int next = prefs.nextPosition();
                prefs.setPositionMode(next);
                posBtn.setText("位置: " + positionLabel(next));
                onChange.run();
            }
        });
        layout.addView(posBtn);

        addStepper(layout, "字幕間距: ", "dp", "dp", DualSubsPrefs.MIN_GAP, DualSubsPrefs.MAX_GAP,
                DualSubsPrefs.DEFAULT_GAP, "預設", prefs::getGapDp, prefs::setGapDp, onChange);
        addStepper(layout, "字體大小: ", "%（相對於主字幕）", "%", DualSubsPrefs.MIN_SCALE, DualSubsPrefs.MAX_SCALE,
                DualSubsPrefs.DEFAULT_SCALE, "100%", prefs::getScalePercent, prefs::setScalePercent, onChange);
        layout.addView(makeOption(ctx, "主副字幕字型"));
        List<String> fonts = new ArrayList<>();
        for (DualSubsPrefs.Font font : DualSubsPrefs.Font.values()) fonts.add(font.label);
        addSpinner(layout, fonts, prefs.getFont().ordinal(), 0, index -> {
            prefs.setFont(DualSubsPrefs.Font.values()[index]);
            onChange.run();
        });

        TextView opacity = makeOption(ctx, opacityLabel(prefs));
        opacity.setOnClickListener(view -> {
            int current = prefs.getOpacity();
            int next = current >= 100 ? 0 : (current / 25 + 1) * 25;
            prefs.setOpacity(next);
            opacity.setText(opacityLabel(prefs));
            onChange.run();
        });
        layout.addView(opacity);

        final TextView offsetLabel = makeOption(ctx, "時間微調: " + formatOffset(prefs.getOffsetMs()));
        layout.addView(offsetLabel);
        long fine = DualSubsPrefs.OFFSET_FINE_MS;
        long fast = DualSubsPrefs.OFFSET_STEP_MS;
        addOffsetRow(layout, prefs, offsetLabel, onChange, -fine, 0, fine);
        addOffsetRow(layout, prefs, offsetLabel, onChange, -fast, fast);

        try {
            remember(builder.setTitle("雙官方字幕設定")
                    .setView(scroll)
                    .setPositiveButton("完成", null)
                    .show());
        } catch (Throwable t) {
            DualSubsLog.w("showSettings failed", t);
        }
    }

    private static String opacityLabel(DualSubsPrefs prefs) {
        return "底色不透明度: " + prefs.getOpacity() + "%";
    }

    private static void addDefaults(LinearLayout layout, DualSubsPrefs prefs, Runnable onChange) {
        Context ctx = layout.getContext();
        layout.addView(makeOption(ctx, "預設第二語言"));
        List<String> codes = new ArrayList<>(Arrays.asList(
                DualSubsPrefs.DEFAULT_LANGUAGE, "zh-Hant", "zh-Hans", "ja", "ko", "es", "fr", "de",
                "it", "pt-BR", "pt-PT", "nl", "pl", "tr", "ar", "hi", "th", "vi", "id", "ms",
                "da", "sv", "no", "fi", "cs", "el", "he", "hu", "ro", "uk", "ru", "fil"));
        String saved = prefs.getPreferredLanguage();
        if (!saved.isEmpty() && !codes.contains(saved)) {
            codes.add(saved);
        }
        List<String> names = new ArrayList<>();
        for (String code : codes) {
            names.add(Locale.forLanguageTag(code.replace('_', '-')).getDisplayName(Locale.TAIWAN));
        }
        addSpinner(layout, names, Math.max(0, codes.indexOf(saved)), 0, index -> {
            prefs.setDefaultLanguage(codes.get(index));
            onChange.run();
        });
    }

    private static void addTracks(LinearLayout layout, DualSubsPrefs prefs, CheckBox enabled,
            List<TrackSelector.TrackInfo> tracks, String activeId, String diagnostic, TrackPickerListener player) {
        Context ctx = layout.getContext();
        layout.addView(makeOption(ctx, "第二字幕語言"));
        TrackSelector.TrackInfo preferred = TrackSelector.selectPreferredTrack(tracks,
                prefs.getPreferredLanguage(), prefs.isPreferSdh());
        int selected = tracks.indexOf(preferred);
        for (int i = 0; i < tracks.size(); i++) {
            if (tracks.get(i).newTrackId.equals(activeId)) selected = i;
        }
        List<String> names = TrackSelector.labels(tracks);
        int offset = selected < 0 ? 1 : 0;
        if (offset > 0) names.add(0, "請選擇字幕軌");
        Spinner spinner = addSpinner(layout, names, selected + offset, offset, index -> {
            if (index < offset) return;
            if (enabled.isChecked()) player.onSelect(tracks.get(index - offset));
            else enabled.setChecked(true);
        });
        enabled.setOnCheckedChangeListener((button, checked) -> {
            int index = spinner.getSelectedItemPosition() - offset;
            if (checked && index >= 0) {
                player.onSelect(tracks.get(index));
            } else {
                prefs.setEnabled(checked);
                player.onEnabledChanged();
            }
        });
        if (tracks.isEmpty()) {
            spinner.setVisibility(View.GONE);
            DualSubsLog.w(diagnostic);
            TextView status = makeOption(ctx, diagnostic.substring(diagnostic.lastIndexOf('·') + 1).trim());
            status.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            layout.addView(status);
        }
    }

    private interface ReadValue { int get(); }
    private interface WriteValue { void set(int value); }

    private static void addStepper(LinearLayout layout, String title, String suffix, String unit,
            int min, int max, int reset, String resetLabel, ReadValue read, WriteValue write, Runnable onChange) {
        Context ctx = layout.getContext();
        TextView label = makeOption(ctx, title + read.get() + suffix);
        layout.addView(label);
        SeekBar slider = new SeekBar(ctx);
        slider.setContentDescription(title);
        slider.setMax(max - min);
        slider.setProgress(read.get() - min);
        slider.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar bar, int progress, boolean fromUser) {
                write.set(min + progress);
                label.setText(title + read.get() + suffix);
                onChange.run();
            }

            @Override public void onStartTrackingTouch(SeekBar bar) {}
            @Override public void onStopTrackingTouch(SeekBar bar) {}
        });
        layout.addView(slider);
        LinearLayout row = new LinearLayout(ctx);
        for (int delta : new int[]{-1, 0, 1}) {
            String caption = delta == 0 ? resetLabel : (delta > 0 ? "+" : "") + delta + unit;
            addButton(row, caption, view -> slider.setProgress((delta == 0 ? reset : read.get() + delta) - min));
        }
        layout.addView(row);
    }

    private static Spinner addSpinner(LinearLayout layout, List<String> names, int initial, int firstSelectable, WriteValue select) {
        Context ctx = layout.getContext();
        Spinner languages = new Spinner(ctx, Spinner.MODE_DROPDOWN);
        ArrayAdapter<String> adapter = new ArrayAdapter<String>(ctx, android.R.layout.simple_spinner_item, names) {
            @Override public boolean areAllItemsEnabled() { return firstSelectable == 0; }
            @Override public boolean isEnabled(int position) { return position >= firstSelectable; }
        };
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        languages.setAdapter(adapter);
        languages.setSelection(initial);
        languages.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            private int previous = initial;

            @Override public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (previous != position) {
                    previous = position;
                    select.set(position);
                }
            }

            @Override public void onNothingSelected(AdapterView<?> parent) {}
        });
        layout.addView(languages);
        return languages;
    }

    private static void addButton(LinearLayout row, String caption, View.OnClickListener listener) {
        Context ctx = row.getContext();
        TextView button = makeOption(ctx, caption);
        button.setGravity(Gravity.CENTER);
        button.setMinHeight(dp(ctx, ROW_HEIGHT_DP));
        button.setPadding(0, 0, 0, 0);
        button.setOnClickListener(listener);
        row.addView(button, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
    }

    private static void addOffsetRow(LinearLayout layout, DualSubsPrefs prefs, TextView label,
            Runnable onChange, long... deltas) {
        LinearLayout row = new LinearLayout(layout.getContext());
        for (long delta : deltas) {
            String caption = delta == 0 ? "0ms" : formatOffset(delta);
            addButton(row, caption, view -> {
                prefs.setOffsetMs(delta == 0 ? 0 : prefs.getOffsetMs() + delta);
                label.setText("時間微調: " + formatOffset(prefs.getOffsetMs()));
                onChange.run();
            });
        }
        layout.addView(row);
    }

    private static TextView makeOption(Context ctx, String text) {
        TextView tv = new TextView(ctx);
        tv.setText(text);
        tv.setTextColor(Color.WHITE);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
        int p = dp(ctx, 10);
        tv.setPadding(p, p, p, p);
        return tv;
    }

    private static String positionLabel(int mode) {
        switch (mode) {
            case DualSubsPrefs.POS_BOTTOM_ABOVE_PRIMARY: return "主字幕上方";
            case DualSubsPrefs.POS_BOTTOM_BELOW_PRIMARY: return "主字幕下方";
            default: return "頂部";
        }
    }

    private static String formatOffset(long offsetMs) {
        return (offsetMs >= 0 ? "+" : "") + offsetMs + "ms";
    }

    static int dp(Context ctx, int value) {
        return Math.round(value * ctx.getResources().getDisplayMetrics().density);
    }
}
