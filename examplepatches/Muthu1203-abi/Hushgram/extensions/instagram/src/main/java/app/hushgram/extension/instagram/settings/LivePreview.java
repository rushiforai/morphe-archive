package app.hushgram.extension.instagram.settings;

import android.app.AlertDialog;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.RectF;
import android.preference.ListPreference;
import android.preference.Preference;
import android.preference.TwoStatePreference;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;

import app.hushgram.extension.instagram.misc.RefreshRate;
import app.hushgram.extension.instagram.settings.pictures.PicturePair;
import app.hushgram.extension.instagram.settings.pictures.Sketches;
import app.hushgram.extension.shared.L10n;

/** Detached controls only. Never invoke a setting listener or display saved private text. */
@SuppressWarnings("deprecation")
final class LivePreview {
    private LivePreview() {}

    static AlertDialog show(Context context, Preference row) {
        LinearLayout content = new LinearLayout(context);
        content.setOrientation(LinearLayout.VERTICAL);
        int pad = Math.round(20 * context.getResources().getDisplayMetrics().density);
        content.setPadding(pad, pad, pad, pad);
        TextView label = new TextView(context);
        label.setGravity(Gravity.CENTER);
        label.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        label.setTextSize(18);
        content.addView(label);
        if (row instanceof TwoStatePreference) {
            Switch toggle = new Switch(context);
            toggle.setTag("preview_toggle");
            toggle.setText(row.getTitle());
            toggle.setChecked(((TwoStatePreference) row).isChecked());
            Sketches.Sketch sketch = Sketches.of(row.getKey());
            if (sketch != null) {
                PicturePair.Palette palette = SettingPictures.palette(ScreenColors.current());
                PicturePair.Icons icons = SettingPictures.icons(context);
                View sample = new View(context) {
                    @Override protected void onDraw(Canvas canvas) {
                        float w = Math.min(getWidth(), getHeight() / PicturePair.phoneHeight(1));
                        float x = (getWidth() - w) / 2;
                        PicturePair.drawPhone(canvas, new RectF(x, 0, x + w, PicturePair.phoneHeight(w)),
                                sketch, toggle.isChecked(), palette, icons);
                    }
                };
                content.addView(sample, -1, pad * 10);
                toggle.setOnCheckedChangeListener((button, on) -> {
                    state(label, on);
                    sample.invalidate();
                });
            } else {
                toggle.setOnCheckedChangeListener((button, on) -> state(label, on));
            }
            state(label, toggle.isChecked());
            content.addView(toggle);
            if (Settings.ADAPTIVE_REFRESH.key.equals(row.getKey())
                    || Settings.HIGHEST_REFRESH_RATE.key.equals(row.getKey())) {
                TextView policy = new TextView(context);
                content.addView(policy);
                boolean adaptive = Settings.ADAPTIVE_REFRESH.key.equals(row.getKey());
                java.util.function.IntConsumer simulate = percent -> {
                    boolean request = adaptive ? !toggle.isChecked() || !RefreshRate.conserve(percent, 100, false) : toggle.isChecked();
                    policy.setText((adaptive ? percent + "%  ·  " : "") + (request ? L10n.t("Highest rate requested")
                            : L10n.t("System default")));
                };
                int[] battery = {50};
                toggle.setOnCheckedChangeListener((button, on) -> {
                    state(label, on);
                    simulate.accept(battery[0]);
                });
                if (adaptive) seek(content, 100, 50, percent -> {
                    battery[0] = percent;
                    simulate.accept(percent);
                });
                else simulate.accept(50);
            }
            TextView description = new TextView(context);
            description.setText(row.getSummary());
            content.addView(description);
        } else if (row instanceof HushgramPreferenceFragment.SliderRow) {
            HushgramPreferenceFragment.SliderRow slider = (HushgramPreferenceFragment.SliderRow) row;
            seek(content, slider.progressOf(slider.setting.maximum()),
                    slider.progressOf(slider.valueOf(slider.getText())),
                    i -> label.setText(slider.label(slider.valueAt(i))));
        } else if (row instanceof ListPreference && ((ListPreference) row).getEntries() != null
                && ((ListPreference) row).getEntries().length > 0) {
            ListPreference list = (ListPreference) row;
            CharSequence[] entries = list.getEntries();
            seek(content, entries.length - 1, Math.max(0, list.findIndexOfValue(list.getValue())),
                    i -> label.setText(entries[i]));
        } else {
            label.setText(row.getTitle());
            if (row instanceof android.preference.EditTextPreference) {
                android.widget.EditText sample = new android.widget.EditText(context);
                sample.setSaveEnabled(false);
                sample.setHint(L10n.t("Sample text"));
                sample.addTextChangedListener(new android.text.TextWatcher() {
                    public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
                    public void onTextChanged(CharSequence s, int start, int before, int count) {
                        label.setText(s.length() == 0 ? row.getTitle() : s.toString());
                    }
                    public void afterTextChanged(android.text.Editable text) {}
                });
                content.addView(sample);
            } else {
                label.setText(L10n.t("Preview only. This action will not run."));
            }
        }
        ScrollView scroll = new ScrollView(context);
        scroll.addView(content);
        AlertDialog dialog = new AlertDialog.Builder(context)
                .setTitle(L10n.t("Preview") + " · " + row.getTitle())
                .setView(scroll).setPositiveButton(android.R.string.cancel, null).show();
        return dialog;
    }

    private static void state(TextView label, boolean on) {
        label.setText(on ? L10n.t("On") : L10n.t("Off"));
    }

    private static void seek(LinearLayout content, int max, int current, java.util.function.IntConsumer update) {
        SeekBar bar = new SeekBar(content.getContext());
        bar.setMax(max);
        bar.setProgress(current);
        update.accept(bar.getProgress());
        bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar bar, int value, boolean user) { update.accept(value); }
            @Override public void onStartTrackingTouch(SeekBar bar) {}
            @Override public void onStopTrackingTouch(SeekBar bar) {}
        });
        content.addView(bar);
    }
}
